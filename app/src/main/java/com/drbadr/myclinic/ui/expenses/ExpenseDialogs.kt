package com.drbadr.myclinic.ui.expenses

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.dialogButtonShape
import com.drbadr.myclinic.ui.dialogChipShape
import com.drbadr.myclinic.ui.dialogFieldShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.ExpenseCats
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.ReadOnlyWriteRefused
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.rememberWriteAttemptFor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import com.drbadr.myclinic.ui.UnsavedChangesDialog
import com.drbadr.myclinic.ui.rememberDirtyGuard

/** رقم المبلغ زي ما بيتكتب في الخانة: 350 مش «350 ج.م» و350.5 مش «350.50». */
internal fun plainAmount(v: Double): String =
    if (v == Math.floor(v)) Math.round(v).toString() else String.format(java.util.Locale.US, "%.2f", v)

/**
 * تحويل التاريخ المكتوب — نفس `parseDMY` في الصفحة: يوم/شهر/سنة بأي فاصل،
 * والسنة 2000..2100، والشهر واليوم لازم يكونوا تاريخ حقيقي.
 */
internal fun parseDayText(text: String): LocalDate? {
    // الأرقام بتتقرا عربي أو لاتيني: لوحة المفاتيح العربية بتبعت ٠-٩، والتحويل في Fmt مرة واحدة.
    val m = Regex("^(\\d{1,2})\\s*[/\\-.]\\s*(\\d{1,2})\\s*[/\\-.]\\s*(\\d{4})$")
        .find(Fmt.latinDigits(text.trim())) ?: return null
    val d = m.groupValues[1].toIntOrNull() ?: return null
    val mo = m.groupValues[2].toIntOrNull() ?: return null
    val y = m.groupValues[3].toIntOrNull() ?: return null
    if (y < 2000 || y > 2100) return null
    return try {
        LocalDate.of(y, mo, d)
    } catch (e: java.time.DateTimeException) {
        null
    }
}

/**
 * حوار «مصروف جديد» / «تعديل المصروف» — نفس حقول الصفحة (`expenseModal`، app.js:4018):
 * النوع (وجنبه «+» تضيف نوع من نفس النافذة)، المبلغ، التاريخ، ملاحظات.
 * المبلغ لازم أكبر من صفر، والتاريخ بيتكتب بالأرقام زي كل التطبيق.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExpenseDialog(
    state: AppState,
    cats: List<String>,
    editing: Expense?,
    /** نوع اتضاف للتو من نفس الحوار — بيتعلّم على طول. */
    pick: String? = null,
    onClose: () -> Unit,
    onAddCat: () -> Unit,
    onSaved: (String) -> Unit
) {
    // الأنواع اللي بتتعرض: القايمة + نوع المصروف نفسه لو النوع ده اتشال منها بعد ما
    // اتسجل (المصروفات القديمة مابتتغيّرش، والدكتور لازم يشوف نوعها متعَلِّم).
    val chips = ExpenseCats.forEditing(cats, editing?.type.orEmpty())
    var cat by androidx.compose.runtime.saveable.rememberSaveable(pick) {
        mutableStateOf(
            pick?.takeIf { it.isNotBlank() }
                ?: if (editing == null) (cats.firstOrNull() ?: ExpenseCats.OTHER)
                // نوع فاضي = «أخرى»، مش أول نوع في القايمة (زي الصفحة بالحرف).
                else ExpenseCats.forSaving(editing.type)
        )
    }
    var amount by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(editing?.let { plainAmount(it.amount) } ?: "") }
    var dateText by androidx.compose.runtime.saveable.rememberSaveable {
        mutableStateOf(Fmt.date(editing?.at ?: Instant.now()))
    }
    var note by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(editing?.note ?: "") }
    var line by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    // المصروف فلوس خارجة: معرّف واحد للمحاولة + حارس، بيتحفظوا مع الدوران.
    val attempt = rememberWriteAttemptFor(editing?.id, "ex")
    var saving by remember { mutableStateOf(false) }

    val guard = rememberDirtyGuard(
        (editing?.type?.takeIf { it.isNotBlank() } ?: cats.firstOrNull() ?: "أخرى") to cat,
        (editing?.let { plainAmount(it.amount) } ?: "") to amount,
        Fmt.date(editing?.at ?: Instant.now()) to dateText,
        (editing?.note ?: "") to note,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text(if (editing == null) "مصروف جديد" else "تعديل المصروف") },
        text = {
            Column {
                Text("النوع", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chips.forEach { c ->
                        val selected = c == cat
                        Surface(
                            shape = dialogChipShape(),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = { cat = c }
                            )
                        ) {
                            Text(
                                c,
                                Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        shape = dialogChipShape(),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.clickable { onAddCat() }
                    ) {
                        Text(
                            "+ نوع",
                            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("المبلغ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Ltr
                ) {
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = dateText,
                        onValueChange = { dateText = it },
                        label = { Text("التاريخ") },
                        singleLine = true,
                        placeholder = { Text("16/12/2026") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ملاحظات") },
                    singleLine = true,
                    placeholder = { Text("اختياري") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "علامة + جنب النوع بتضيف نوع من عندك، ويفضل محفوظ بعد كده.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                line?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // المصروف فلوس خارجة: معرّف واحد للمحاولة، ودوسة مزدوجة مش مصروفين.
                if (!attempt.begin()) return@TextButton
                saving = true
                val v = Fmt.amount(amount)
                val day = parseDayText(dateText)
                when {
                    v == null || v <= 0.0 -> { attempt.end(); saving = false; line = "المبلغ لازم يبقى رقم أكبر من صفر" }
                    day == null -> { attempt.end(); saving = false; line = "التاريخ بالشكل ده: يوم/شهر/سنة مثال 16/12/2026" }
                    else -> {
                        val at = day.atStartOfDay(ZoneId.systemDefault()).toInstant()
                        val rec = Expense(
                            id = editing?.id ?: attempt.id,
                            type = cat,
                            amount = v,
                            at = at,
                            note = note.trim()
                        )
                        val ok = try {
                            state.repo.addExpense(rec)
                            state.bumpRevision()
                            true
                        } catch (e: ReadOnlyWriteRefused) {
                            line = "البناء ده قراءة فقط — مفيش حفظ"
                            false
                        }
                        if (ok) onSaved(if (editing == null) "المصروف اتسجل" else "المصروف اتعدّل")
                    }
                }
            }, enabled = !saving) { Text(if (editing == null) "حفظ" else "حفظ التعديل") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

/**
 * «نوع مصروف جديد» — نفس نافذة الصفحة (`expenseCatModal`، app.js:4051). النوع بيتحفظ
 * على مستند العيادة (`expenseCats`) فبيوصل لكل الأجهزة، ومابيتكررش.
 */
@Composable
internal fun ExpenseCatDialog(
    state: AppState,
    existing: List<String>,
    onClose: () -> Unit,
    /** (اسم النوع اللي اتضاف، سطر الحالة) */
    onSaved: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var line by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    GlassAlertDialog(
        onDismissRequest = onClose,
        title = { Text("نوع مصروف جديد") },
        text = {
            Column {
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم النوع") },
                    singleLine = true,
                    placeholder = { Text("مثال: أدوات تعقيم") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "النوع بيتحفظ مع بيانات العيادة، وبيفضل موجود في القايمة بعد كده.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                line?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val clean = name.trim()
                when {
                    clean.isBlank() -> line = "اكتب اسم النوع"
                    existing.any { it.trim() == clean } -> line = "النوع ده موجود بالفعل"
                    else -> {
                        val ok = try {
                            state.repo.addExpenseCat(clean)
                            state.bumpRevision()
                            true
                        } catch (e: ReadOnlyWriteRefused) {
                            line = "البناء ده قراءة فقط — مفيش حفظ"
                            false
                        }
                        if (ok) onSaved(clean, "النوع اتضاف: $clean")
                    }
                }
            }) { Text("إضافة النوع") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("رجوع") } }
    )
}

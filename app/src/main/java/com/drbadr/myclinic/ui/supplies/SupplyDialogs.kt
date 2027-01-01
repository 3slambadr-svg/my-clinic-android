package com.drbadr.myclinic.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.drbadr.myclinic.core.ReadOnlyWriteRefused
import com.drbadr.myclinic.core.Supply

/**
 * «نقص جديد» / «تعديل الصنف» — نفس `supplyModal` في الصفحة (app.js:4554):
 * اسم الصنف، الكمية، الاستور، والحد الأدنى (اللي بيخلي التطبيق ينبّه في الرئيسية).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupplyItemDialog(
    state: AppState,
    local: SuppliesLocal,
    existing: Supply?,
    defaultStoreId: String,
    onClose: () -> Unit,
    onSaved: (String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var qty by remember { mutableStateOf((existing?.qty ?: 1).toString()) }
    var minQty by remember { mutableStateOf((existing?.minQty ?: 0).toString()) }
    // الملاحظة اللي الصفحة بتكتبها على الصنف (app.js:5635). كانت بتضيع قبل كده.
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var storeId by remember {
        mutableStateOf(existing?.storeId ?: defaultStoreId.ifBlank { local.stores.firstOrNull()?.id ?: "" })
    }
    var line by remember { mutableStateOf<String?>(null) }
    // معرّف الصنف الجديد + حارس الحفظ: دوسة تانية على «حفظ» مش صنف تاني.
    val attempt = rememberWriteAttempt("sup")

    val guard = rememberDirtyGuard(
        (existing?.name ?: "") to name,
        ((existing?.qty ?: 1).toString()) to qty,
        ((existing?.minQty ?: 0).toString()) to minQty,
        (existing?.note ?: "") to note,
        (existing?.storeId ?: defaultStoreId.ifBlank { local.stores.firstOrNull()?.id ?: "" }) to storeId,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text(if (existing == null) "نقص جديد" else "تعديل الصنف") },
        text = {
            Column {
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الصنف") },
                    singleLine = true,
                    placeholder = { Text("مثال: قفازات مقاس M") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = qty,
                    onValueChange = { qty = it },
                    label = { Text("الكمية") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = minQty,
                    onValueChange = { minQty = it },
                    label = { Text("الحد الأدنى (يظهر في نواقص الرئيسية)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ملاحظات") },
                    singleLine = true,
                    placeholder = { Text("اختياري") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("الاستور", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    local.stores.forEach { s ->
                        val selected = s.id == storeId
                        Surface(
                            shape = dialogChipShape(),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = { storeId = s.id }
                            )
                        ) {
                            Text(
                                s.name,
                                Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    val noneSelected = storeId.isBlank()
                    Surface(
                        shape = dialogChipShape(),
                        color = if (noneSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.selectable(
                            selected = noneSelected,
                            role = Role.RadioButton,
                            onClick = { storeId = "" }
                        )
                    ) {
                        Text(
                            "من غير استور",
                            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (noneSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                line?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // دوسة واحدة = صنف واحد: المعرّف من المحاولة، والحارس بيمنع التانية.
                if (!attempt.begin()) return@TextButton
                val clean = name.trim()
                if (clean.isBlank()) {
                    attempt.end()
                    line = "اكتب اسم الصنف"
                } else {
                    // الأرقام العربية بتتحوّل قبل القراءة — نفس `Fmt.latinDigits` اللي الشاشات التانية بتستخدمه.
                    val q = (com.drbadr.myclinic.core.Fmt.latinDigits(qty).trim().toIntOrNull() ?: 1)
                        .coerceAtLeast(1)
                    val min = (com.drbadr.myclinic.core.Fmt.latinDigits(minQty).trim().toIntOrNull() ?: 0)
                        .coerceAtLeast(0)
                    val rec = Supply(
                        id = existing?.id ?: attempt.id,
                        name = clean,
                        qty = q,
                        minQty = min,
                        storeId = storeId,
                        status = existing?.status ?: "need",
                        orderedAt = existing?.orderedAt ?: "",
                        note = note.trim()
                    )
                    // الإيصال هو الحكم: `saveItem` بيرجع `FAILED` لما المستودع يرفض
                    // (وبيرمي في نسخة القراءة فقط). «اتضاف للنواقص» بعد كتابة اترفضت
                    // كذبة بسيطة، وثمنها إنه يفكر الصنف اتحفظ.
                    val r = runCatching { local.saveItem(rec) }.getOrNull()
                    if (saveFailed(r)) {
                        attempt.end()
                        line = if (r == null) "البناء ده قراءة فقط — مفيش حفظ"
                        else "الصنف ماتحفظش — جرّب تاني"
                    } else {
                        onSaved(if (existing == null) "اتضاف للنواقص" else "الصنف اتعدّل")
                    }
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

/**
 * نص رسالة طلب المستلزمات — نفس `supplySettingsModal` في الصفحة (app.js:4617)، اللي
 * كان خلف ترس «إعدادات القسم». ده كلام العيادة لاستوراتها، فمحدش يغيّره غير الدكتور:
 * الترس مايظهرش لمساعد أصلاً، والكتابة بترجع `FAILED` في نسخة القراءة فقط.
 */
@Composable
fun SupplyTemplateDialog(
    local: SuppliesLocal,
    onClose: () -> Unit,
    onSaved: (String) -> Unit
) {
    var text by remember { mutableStateOf(local.template()) }
    var line by remember { mutableStateOf<String?>(null) }

    val guard = rememberDirtyGuard(
        local.template() to text,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text("نص رسالة الطلب") },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("نص الرسالة") },
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                )
                line?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (text.trim().isBlank()) {
                    line = "اكتب نص الرسالة"
                } else {
                    val ok = try {
                        val r = local.saveTemplate(text)
                        r.state != com.drbadr.myclinic.core.WriteState.FAILED
                    } catch (e: ReadOnlyWriteRefused) {
                        false
                    }
                    if (ok) onSaved("نص الرسالة اتحفظ") else line = "الرسالة ماتحفظتش"
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

/**
 * «استور جديد» / «تعديل الاستور» — نفس `storeModal` (app.js:4568): الاسم، رقم الواتساب،
 * و«كان عليا كام». «كان عليا» هو الرصيد القديم عند الاستور، وأي دفعة بتتحسب مصروف لوحدها.
 */
@Composable
fun StoreDialog(
    state: AppState,
    local: SuppliesLocal,
    existing: StoreDoc?,
    // «كان عليا» فلوس: بيتغير بـ«الحسابات» بس. اللي مش عنده الصلاحية بيفضل يقدر
    // يعدّل الاسم والرقم، والخانة مش موجودة أصلن — ومفيش حفظ بقيمة مختلفة ورا ضهره.
    canSetOpening: Boolean = true,
    onClose: () -> Unit,
    onSaved: (String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.whatsapp ?: "") }
    var opening by remember {
        mutableStateOf(if (existing == null) "" else com.drbadr.myclinic.ui.expenses.plainAmount(existing.opening))
    }
    var line by remember { mutableStateOf<String?>(null) }
    // معرّف الاستور الجديد + حارس الحفظ، نفس قاعدة الصنف.
    val attempt = rememberWriteAttempt("store")

    val guard = rememberDirtyGuard(
        (existing?.name ?: "") to name,
        (existing?.whatsapp ?: "") to phone,
        (if (existing == null) "" else com.drbadr.myclinic.ui.expenses.plainAmount(existing.opening)) to opening,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text(if (existing == null) "استور جديد" else "تعديل الاستور") },
        text = {
            Column {
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الاستور") },
                    singleLine = true,
                    placeholder = { Text("مثال: ديب دينت") },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Ltr
                ) {
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("رقم الواتساب") },
                        singleLine = true,
                        placeholder = { Text("01xxxxxxxxx") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (canSetOpening) {
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = opening,
                        onValueChange = { opening = it },
                        label = { Text("كان عليا كام") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        "«كان عليا» بيتحدد من حساب الدكتور — محتاج صلاحية الحسابات.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    "«كان عليا» هو رصيدك القديم عند الاستور. أي دفعة بتسجلها من القسم ده بتتحسب في المصروفات لوحدها.",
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
                if (!attempt.begin()) return@TextButton
                val clean = name.trim()
                if (clean.isBlank()) {
                    attempt.end()
                    line = "اكتب اسم الاستور"
                } else {
                    val amount = com.drbadr.myclinic.core.Fmt.amount(opening) ?: 0.0
                    val r = runCatching {
                        local.saveStore(
                            existing?.id ?: attempt.id,
                            clean,
                            phone.filter { !it.isWhitespace() },
                            amount
                        )
                    }.getOrNull()
                    if (saveFailed(r)) {
                        attempt.end()
                        line = if (r == null) "البناء ده قراءة فقط — مفيش حفظ"
                        else "الاستور ماتحفظش — جرّب تاني"
                    } else {
                        onSaved(if (existing == null) "الاستور اتضاف" else "الاستور اتعدّل")
                    }
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

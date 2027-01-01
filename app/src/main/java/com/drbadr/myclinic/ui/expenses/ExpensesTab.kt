package com.drbadr.myclinic.ui.expenses

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.core.coversRange
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.Route
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import com.drbadr.myclinic.ui.rememberKeptScroll

/**
 * أنواع المصروفات الثمانية الثابتة — نفس الترتيب اللي في الصفحة (`EXPENSE_CATS`،
 * app.js:2437) وSPEC 4.7. الثابتة دي مابتتشالش؛ اللي بيتشال هو اللي الدكتور ضافه.
 * القواعد نفسها في [com.drbadr.myclinic.core.ExpenseCats] عشان تتقاس بتست.
 */
internal val FIXED_EXPENSE_CATS = com.drbadr.myclinic.core.ExpenseCats.FIXED

/** «12/2026» زي `myOf` في الصفحة (app.js:93): شهر/سنة، مش سنة/شهر. */
internal fun monthTextOf(m: YearMonth): String {
    val mm = if (m.monthValue < 10) "0" + m.monthValue else m.monthValue.toString()
    return "$mm/${m.year}"
}

/**
 * تحويل اللي مكتوب في خانة الشهر — نفس `parseMY` (app.js:94): شهر/سنة بأي فاصل،
 * شهر 1..12 وسنة 2000..2100، وأي حاجة تانية بترجع null.
 */
internal fun parseMonthText(text: String): YearMonth? {
    val m = Regex("^(\\d{1,2})\\s*[/\\-.]\\s*(\\d{4})$")
        .find(com.drbadr.myclinic.core.Fmt.latinDigits(text.trim())) ?: return null
    val mo = m.groupValues[1].toIntOrNull() ?: return null
    val y = m.groupValues[2].toIntOrNull() ?: return null
    if (mo < 1 || mo > 12 || y < 2000 || y > 2100) return null
    return YearMonth.of(y, mo)
}

/**
 * «المصروفات» — SPEC 4.7 وبالشكل اللي في التطبيق القديم (1.2.84، `viewExpenses`
 * app.js:2384).
 *
 * الترتيب من فوق لتحت زي الصفحة: «+ مصروف جديد» · كارت الشهر (شهر/سنة + إجمالي الشهر)
 * · كارت «أنواع المصروفات» بالقوايم والـ«+ نوع» · «حسب النوع» (كل نوع وإجماليه ونسبته)
 * · «آخر المصروفات» (النوع، التاريخ، الملاحظة، المبلغ، تعديل، مسح).
 *
 * كل الأرقام من `Expense.amount` ومجموع الشهر منها — مفيش جمع في الشاشة غير ده،
 * والمصروف بيفضل في التقارير تحت المصروفات (ممنوع يتخصم من قيمة الخدمات).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpensesTab(state: AppState) {
    // الحارس كان `can("expenses")` لوحده، فاللي مفتاحه «المصروفات» بس (من غير «الحسابات»
    // ولا «شوف الأسعار والأرصدة») كان بيشوف كل مصروف وكل إجمالي شهر — والشاشة دي أرقام
    // فلوس من أول سطر لآخره. الاتنين مطلوبين: «المصروفات» بتفتح الشاشة، و«الفلوس» بتفتح
    // أرقامها. الشرط ده **بيضيّق** مش بيوسّع: صاحب «شوف الأسعار» لوحده مكانش بيدخلها قبل
    // كده ومش هيدخلها بعد كده.
    if (!state.identity.can("expenses") || !state.identity.canSeeMoney()) {
        ExpensesRefusal(state)
        return
    }
    val canDelete = state.identity.can("delete")
    val today = LocalDate.now()
    var month by remember { mutableStateOf(YearMonth.of(today.year, today.monthValue)) }
    var monthText by remember { mutableStateOf(monthTextOf(month)) }
    var monthBad by remember { mutableStateOf(false) }
    // **الدوران مايقفلش الحوار**: `remember` كان بيضيّع «مفتوح» مع إعادة إنشاء الشاشة،
    // فيرجع الدكتور لصفحة المصروفات والحوار اختفى وكل اللي كتبه معاه.
    var addOpen by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Expense?>(null) }
    var catOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<Expense?>(null) }
    var confirmDeleteCat by remember { mutableStateOf<String?>(null) }
    // النوع اللي الدكتور لسه ضافه من جوه الحوار — بيتعلّم على طول، زي الصفحة.
    var newCat by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    // الأنواع: الثمانية الثابتة + اللي الدكتور ضافه على مستند العيادة (`expenseCats`).
    val custom = remember(state.revision) {
        com.drbadr.myclinic.core.ExpenseCats.stored(state.repo.expenseCats())
    }
    val cats = com.drbadr.myclinic.core.ExpenseCats.shown(custom)

    // **الشهر المختار بيتقري بالطلب.** الفتح العادي بيقرا الشهر الحالي بس، والشاشة
    // دي بتتنقّل بين الشهور — فشهر قديم بيتجاب لحظة اختياره، وقبل ما يوصل الشاشة
    // بتقول «بيتحمّل» بدل ما تطبع إجمالي صفر (صفر معناها «مفيش مصروفات»، مش «مقرتش»).
    LaunchedEffect(state.repo, month) {
        (state.repo as? com.drbadr.myclinic.core.FirestoreRepo)
            ?.ensureRange(month.atDay(1), month.atEndOfMonth()) { state.bumpRevision() }
    }
    val monthLoaded = remember(state.repo, state.revision, month) {
        state.repo.coversRange(month.atDay(1), month.atEndOfMonth())
    }
    val all = remember(state.revision) { state.repo.expenses() }
    val inMonth = remember(all, month) {
        all.filter { YearMonth.from(it.at.atZone(ZoneId.systemDefault())) == month }
            .sortedByDescending { it.at }
    }
    // المبالغ بتتجمع بالقروش زي أي رقم فلوس في التطبيق (SPEC 5.1): جمع الـDouble
    // بيجمّع أخطاء التقريب، و«إجمالي الشهر» لازم يطابق مجموع اللي تحته بالظبط.
    val total = inMonth.sumOf { Money.piastersOf(it.amount) }
    val byCat = remember(inMonth) {
        inMonth.groupBy { it.type.ifBlank { "أخرى" } }
            .map { (k, v) -> k to v.sumOf { Money.piastersOf(it.amount) } }
            .sortedByDescending { it.second }
    }

    // **حالة الكتابة لكل سطر بنداء واحد** (٢/١): `writeState` بتفك تشفير الطابور مرتين
    // في كل نداء (Keystore)، وكانت بتتنادى مرة لكل مصروف جوه الرسم. الخريطة بتتحسب
    // مرة واحدة لكل تغيير، والسطور بتقرا منها.
    val writes = remember(state.revision, inMonth) {
        state.repo.writeStatesOf("expenses", inMonth.map { it.id })
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("expensestab:1")).padding(bottom = 16.dp)) {
        message?.let { line ->
            ExpenseCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(line, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    TextButton(onClick = { message = null }) { Text("تمام") }
                }
            }
        }

        // «+ مصروف جديد» فوق، زي الصفحة.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Button(onClick = { addOpen = true }) { Text("+ مصروف جديد") }
        }

        // كارت الشهر: خانة شهر/سنة + إجمالي الشهر.
        ExpenseCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("الشهر", style = MaterialTheme.typography.bodyMedium)
                    CompositionLocalProvider(
                        LocalLayoutDirection provides LayoutDirection.Ltr
                    ) {
                        OutlinedTextField(
                            value = monthText,
                            onValueChange = { text ->
                                monthText = text
                                val parsed = parseMonthText(text)
                                if (parsed != null) {
                                    month = parsed
                                    monthBad = false
                                } else {
                                    monthBad = text.isNotBlank()
                                }
                            },
                            singleLine = true,
                            placeholder = { Text("12/2026") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (monthBad) {
                        Text(
                            "الشهر بالشكل ده: شهر/سنة مثال 12/2026",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("إجمالي الشهر", style = MaterialTheme.typography.bodyMedium)
                    if (!monthLoaded) Text(
                        "بيتحمّل…",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ) else Text(
                        Money.textOf(total),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // أنواع المصروفات + «+ نوع».
        ExpenseCard {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("أنواع المصروفات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = { catOpen = true }) { Text("+ نوع") }
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                cats.forEach { c ->
                    val isCustom = c !in FIXED_EXPENSE_CATS
                    CategoryPill(
                        label = c,
                        custom = isCustom,
                        onRemove = if (isCustom) ({ confirmDeleteCat = c }) else null
                    )
                }
            }
        }

        // حسب النوع.
        ExpenseCard {
            Text("حسب النوع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            if (byCat.isEmpty()) {
                Text("مفيش مصروفات الشهر ده.", style = MaterialTheme.typography.bodyMedium)
            } else {
                byCat.forEach { (cat, value) ->
                    val pct = if (total > 0L) Math.round(value.toDouble() / total.toDouble() * 100).toInt() else 0
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(cat, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text(Money.textOf(value), style = MaterialTheme.typography.bodyMedium)
                    }
                    Box(
                        Modifier.fillMaxWidth().padding(top = 4.dp).height(6.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(99.dp))
                    ) {
                        Box(
                            Modifier.fillMaxWidth(pct / 100f).height(6.dp)
                                .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(99.dp))
                        )
                    }
                }
            }
        }

        // آخر المصروفات.
        ExpenseCard {
            Text("آخر المصروفات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (inMonth.isEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text("مفيش مصروفات مسجلة.", style = MaterialTheme.typography.bodyMedium)
            } else {
                // الصفحة بتعرض مصروفات الشهر كلها؛ التطبيق كان بيقف عند 12 في صمت،
                // فقايمة مش بتجمع لـ«إجمالي الشهر» اللي فوقها. الاتنين بيتقروا مع بعض.
                inMonth.forEach { e ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                e.type.ifBlank { "أخرى" },
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                Fmt.date(e.at) + if (e.note.isBlank()) "" else " · " + e.note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ExpenseWriteLine(
                                state = state,
                                expenseId = e.id,
                                write = writes[e.id] ?: state.repo.writeState("expenses", e.id)
                            )
                        }
                        Text(Fmt.money(e.amount), style = MaterialTheme.typography.bodyLarge)
                        IconButton(onClick = { editing = e }) {
                            Icon(Icons.Filled.Edit, contentDescription = "تعديل المصروف")
                        }
                        if (canDelete) {
                            IconButton(onClick = { confirmDelete = e }) {
                                Icon(Icons.Filled.Delete, contentDescription = "مسح المصروف")
                            }
                        }
                    }
                }
            }
        }
    }

    if (addOpen) {
        ExpenseDialog(
            state = state,
            cats = cats,
            editing = null,
            pick = newCat,
            onClose = { addOpen = false; newCat = null },
            onAddCat = { catOpen = true },
            onSaved = { line -> message = line; addOpen = false; newCat = null }
        )
    }
    editing?.let { rec ->
        ExpenseDialog(
            state = state,
            cats = cats,
            editing = rec,
            pick = newCat,
            onClose = { editing = null; newCat = null },
            onAddCat = { catOpen = true },
            onSaved = { line -> message = line; editing = null; newCat = null }
        )
    }
    if (catOpen) {
        ExpenseCatDialog(
            state = state,
            existing = cats,
            onClose = { catOpen = false },
            // النوع الجديد بيتعلّم في الحوار اللي تحته بدل ما الدكتور يدوّر عليه تاني.
            onSaved = { name, line -> message = line; catOpen = false; newCat = name }
        )
    }

    confirmDelete?.let { rec ->
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { confirmDelete = null },
            title = { Text("حذف المصروف") },
            text = { Text("تحذف المصروف ده؟") },
            confirmButton = {
                TextButton(onClick = {
                    val r = runCatching { state.repo.deleteExpense(rec.id) }.getOrNull()
                    state.bumpRevision()
                    message = when {
                        r == null -> "البناء ده قراءة فقط — مفيش مسح"
                        r.state == WriteState.FAILED -> "المصروف ماتمسحش — جرّب تاني"
                        else -> "المصروف اتمسح"
                    }
                    confirmDelete = null
                }) { Text("امسح") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("إلغاء") } }
        )
    }

    confirmDeleteCat?.let { name ->
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { confirmDeleteCat = null },
            title = { Text("شيل النوع") },
            text = { Text("تشيل نوع «$name» من القايمة؟ المصروفات المسجلة بيه مش هتتأثر.") },
            confirmButton = {
                TextButton(onClick = {
                    val r = runCatching { state.repo.removeExpenseCat(name) }.getOrNull()
                    state.bumpRevision()
                    message = if (r == null) "البناء ده قراءة فقط — مفيش حفظ" else "النوع اتشال من القايمة"
                    confirmDeleteCat = null
                }) { Text("شيله") }
            },
            dismissButton = { TextButton(onClick = { confirmDeleteCat = null }) { Text("إلغاء") } }
        )
    }
}

/**
 * حالة كتابة المصروف على السطره — نفس قاعدة الدفعات: ممنوع السطر يقول «اتحفظ» قبل
 * تأكيد السحابة، وممنوع يختفي وهو لسه في الطابور (SPEC 4.7).
 */
@Composable
private fun ExpenseWriteLine(state: AppState, expenseId: String, write: WriteState) {
    if (write != WriteState.ACKED) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            if (write == WriteState.FAILED) "متحفظش، جرّب تاني" else com.drbadr.myclinic.core.queuedLabel(com.drbadr.myclinic.core.Outbox.lastFailureCode),
            style = MaterialTheme.typography.bodyMedium,
            color = if (write == WriteState.FAILED) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
        if (write == WriteState.FAILED) {
            TextButton(onClick = {
                state.repo.retryWrite("expenses", expenseId)
                state.bumpRevision()
            }) { Text("جرّب تاني", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

/** نوع مصروف كـ«pill» زي الصفحة؛ اللي الدكتور ضافه جنبه «×» بيسأل قبل ما يشيله. */
@Composable
private fun CategoryPill(label: String, custom: Boolean, onRemove: (() -> Unit)?) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = if (custom) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            Modifier.padding(start = 10.dp, end = if (onRemove == null) 10.dp else 2.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (custom) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
            if (onRemove != null) {
                Box(
                    Modifier.clickable { onRemove() }.padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "×",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/** كارت الشاشة — نفس شكل كروت الحسابات (حواف 16، إطار، ظل خفيف). */
@Composable
internal fun ExpenseCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp
    ) { Column(Modifier.padding(16.dp)) { content() } }
}

/**
 * الشاشة لغير المسموح له: سبب حقيقي + فعل + زرار، والشاشة بتفضل مفتوحة (SPEC 3.2).
 * صلاحية «المصروفات» هي نفسها اللي بتفتح «مستلزمات العيادة» (SPEC 3.2 / القسم 4.7).
 */
@Composable
private fun ExpensesRefusal(state: AppState) {
    val refusal = remember {
        refuse(
            Guards.PERMISSION,
            "الحساب ده مش مسموح له بشاشة المصروفات. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
            "روح للرئيسية",
            state.diag
        )
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("expensestab:2")).padding(16.dp)) {
        ExpenseCard {
            Text("مش مسموح", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
            Text(refusal.cause, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { state.open(Route.Home) }) { Text(refusal.fixLabel) }
        }
    }
}

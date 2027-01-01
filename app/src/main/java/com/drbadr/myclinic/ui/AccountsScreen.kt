package com.drbadr.myclinic.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.AccountRow
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Wa
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.loadError
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.core.refuse
import java.time.LocalDate

/**
 * الحسابات والمديونيات — SPEC 4.5، وبالشكل اللي في التطبيق القديم (1.2.79).
 *
 * الترتيب من فوق لتحت: «+ تسجيل دفعة» · كارت «مدفوعات النهاردة» بـ«عرض الكل» و«إجمالي
 * النهاردة» · التلات أرقام في صف واحد (مديونيات / متأخرين / محصّل الشهر) · بلوك
 * «تنبيه المتأخرين» بإطار أحمر وجملة القاعدة · فلاتر · «كل الأرصدة».
 *
 * كل رقم بيتحسب من `Money`، ومفيش جمع مبالغ هنا. والألوان من الثيم، مش مكتوبة في الشاشة.
 */
internal enum class AccountsFilter(val label: String) {
    ALL("الكل"),
    OVERDUE("متأخرين"),
    FOLLOW_UP("في المتابعة"),
    CREDIT("لهم رصيد")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountsScreen(state: AppState, todayMode: Boolean = false) {
    if (!state.identity.can("accounts")) {
        MoneyRefusal(state, "الحسابات والمديونيات")
        return
    }

    val money = Money(state.repo)
    val today = rememberToday()
    val context = LocalContext.current
    var filter by remember { mutableStateOf(AccountsFilter.ALL) }
    var payingFor by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }
    var allToday by remember { mutableStateOf(false) }

    val ready = state.repo.isReady()
    val failed = state.repo.loadError()
    val couldNotRead = state.repo.couldNotRead()
    var deleteToday by remember { mutableStateOf<String?>(null) }
    // **كل الأرقام من الملخص الواحد** (٢/١): `rows(today)` كانت بتلف على كل مريض وكل
    // حركة لكل واحد جوه الرسمة، و`totalDebt` و`debtInFollowUp` بيعيدوا نفس اللفة كلها.
    val summary = state.moneySummary
    val rows = remember(summary, ready) { if (ready) summary?.rows ?: emptyList() else emptyList() }
    val debts = remember(rows) { rows.filter { it.debt > 0L } }
    val overdue = remember(rows) { rows.filter { it.debt > 0L && it.overdueDays >= money.overdueThreshold() } }
    val inFollowUp = summary?.debtInFollowUp ?: 0L
    val totalDebtText = summary?.let { amountPart(money, it.totalDebt) } ?: "…"
    val todayCollectedText = summary?.let { amountPart(money, it.today.collected) } ?: "…"
    val todayPaymentsText = summary?.let { Ar.payments(it.today.payments) } ?: "…"
    val todaysPayments = remember(state.revision, refresh) {
        state.repo.patients()
            .flatMap { p -> state.repo.paymentsOf(p.id).map { p to it } }
            .filter { (_, pay) -> Fmt.date(pay.at) == Fmt.date(today) }
            .sortedByDescending { (_, pay) -> pay.at }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("accountsscreen:1")).screenBottomInset().padding(bottom = 16.dp)) {
        if (message != null) {
            AccountsCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(message ?: "", style = MaterialTheme.typography.bodyLarge)
                    TextButton(onClick = { message = null }) { Text("تمام") }
                }
            }
        }

        // «+ تسجيل دفعة» فوق، زي التطبيق القديم.
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), horizontalArrangement = Arrangement.End) {
            Button(onClick = { payingFor = "" }) { Text("+ تسجيل دفعة") }
        }

        if (todayMode) {
        // مدفوعات النهاردة
        AccountsCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مدفوعات النهاردة", style = MaterialTheme.typography.titleMedium)
                if (todaysPayments.size > 3) {
                    TextButton(onClick = { allToday = !allToday }) { Text(if (allToday) "اعرض أقل" else "عرض الكل") }
                }
            }
            when {
                (!ready && failed != null) || couldNotRead -> {
                    Text("ما اتحمّلتش من السحابة.", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = { refresh++ }) { Text("جرّب تاني") }
                }
                !ready -> Text("بيتم التحميل…", style = MaterialTheme.typography.bodyMedium)
                todaysPayments.isEmpty() -> Text("مفيش مدفوعات النهاردة.", style = MaterialTheme.typography.bodyMedium)
                else -> {
                    val shown = if (allToday) todaysPayments else todaysPayments.take(3)
                    shown.forEach { (patient, pay) ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 3.dp).semantics(mergeDescendants = true) {}) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(patient.name, style = MaterialTheme.typography.bodyLarge)
                                MoneyText(money, money.piasters(pay.amount), MaterialTheme.colorScheme.onSurface)
                            }
                            Text(
                                "${pay.method.label} · سجّلها: ${pay.recordedBy.ifBlank { "—" }}" +
                                    (if (pay.note.isBlank()) "" else " · ${pay.note}") +
                                    // الملغاة سطر ظاهر ومعلّم، ومش داخل في «إجمالي النهاردة»
                                    // اللي تحت القايمة (طلب ٢٩/١٢).
                                    (if (pay.isVoided) " · ملغاة" else ""),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                PaymentWriteLine(state, pay.id, onRetry = { state.bumpRevision(); refresh++ })
                                if (state.identity.can("delete")) {
                                    TextButton(onClick = { deleteToday = pay.id }) {
                                        Text("احذف الدفعة", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("إجمالي النهاردة:", style = MaterialTheme.typography.titleMedium)
                        if (summary != null) MoneyText(money, summary.today.collected, MaterialTheme.colorScheme.primary) else Text("…", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        }

        // التلات أرقام في صف واحد، كل واحد بلونه ومعناه.
        //
        // **على خط 2.0 التلاتة جنب بعض مش بيسعوا الشرح.** عرض التلة الواحدة
        // (393 - 28 هامش - 20 فواصل) / 3 = 115dp، وجوّاها 95dp بعد هامش 10dp من
        // الناحيتين. سطر الشرح «مفيش مرضى · 200 ج.م في المتابعة» عند 20sp عرضه
        // 266dp — يعني 2.8 سطر في صندوق مسموح له بسطرين، والكومبوزر بيقصّه
        // (`overflowH`، رن 52323860183 · measure/font-x2 · f92969e · api34-font2).
        // على سطر كامل (345dp) نفس السطر بياخد 0.77 سطر.
        //
        // فالشكل بيتغيّر مع مقاس الخط مش مع العرض — نفس اللي اتعمل في
        // `StoreMoneyBlock` (SupplyRow.kt:218) لنفس العيب في خلايا الفلوس: على 1.0
        // تلاتة في صف **زي ما هما بالحرف** (وعلى 1.3 الشرح 1.8 سطر وبيدخل)، ومن
        // 1.4 وفوق كل رقم سطر كامل. الحد عند 1.4 مش 1.5 لأن على 1.5 الشرح بيكسر
        // 2.1 سطر في التوزيع الجانبي، يعني كان هيفضل مقصوص.
        val stacked = LocalDensity.current.fontScale >= 1.4f
        if (ready) {
            if (stacked) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatTile(
                        label = "إجمالي المديونيات",
                        value = totalDebtText,
                        unit = " ج.م",
                        hint = Ar.debtors(debts.size) + (if (inFollowUp > 0L) " · ${money.text(inFollowUp)} في المتابعة" else ""),
                        tint = MaterialTheme.colorScheme.errorContainer,
                        ink = MaterialTheme.colorScheme.onErrorContainer,
                        border = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StatTile(
                        label = "متأخرين ${Ar.days(money.overdueThreshold().toInt())}+",
                        value = overdue.size.toString(),
                        unit = null,
                        hint = if (overdue.isEmpty()) "" else "${overdue.size} محتاجين تنبيه",
                        tint = MaterialTheme.colorScheme.tertiaryContainer,
                        ink = MaterialTheme.colorScheme.onTertiaryContainer,
                        border = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StatTile(
                        label = "المحصل النهاردة",
                        value = todayCollectedText,
                        unit = " ج.م",
                        hint = todayPaymentsText,
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        ink = MaterialTheme.colorScheme.onPrimaryContainer,
                        border = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "إجمالي المديونيات",
                        value = totalDebtText,
                        unit = " ج.م",
                        hint = Ar.debtors(debts.size) + (if (inFollowUp > 0L) " · ${money.text(inFollowUp)} في المتابعة" else ""),
                        tint = MaterialTheme.colorScheme.errorContainer,
                        ink = MaterialTheme.colorScheme.onErrorContainer,
                        border = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "متأخرين ${Ar.days(money.overdueThreshold().toInt())}+",
                        value = overdue.size.toString(),
                        unit = null,
                        // الشرح بيتكتب لما يبقى فيه متأخرين فعلًا: رقم صفر وتحته تحذير = إنذار فاضي.
                        hint = if (overdue.isEmpty()) "" else "${overdue.size} محتاجين تنبيه",
                        tint = MaterialTheme.colorScheme.tertiaryContainer,
                        ink = MaterialTheme.colorScheme.onTertiaryContainer,
                        border = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        // الصفحة القديمة بتحط «المحصل النهاردة» مش الشهر (app.js:2358):
                        // الرقم اللي الدكتور بيقراه كل يوم هو اللي اتقبض النهاردة، وشهر
                        // لسه في أوله بيقرا رقم غير اللي هو شايفه في إيده.
                        label = "المحصل النهاردة",
                        value = todayCollectedText,
                        unit = " ج.م",
                        hint = todayPaymentsText,
                        tint = MaterialTheme.colorScheme.primaryContainer,
                        ink = MaterialTheme.colorScheme.onPrimaryContainer,
                        border = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            AccountsCard { Text("بيتم التحميل…", style = MaterialTheme.typography.bodyLarge) }
        }

        // تنبيه المتأخرين: إطار أحمر، جملة القاعدة، وسطر لكل مديون.
        if (ready && overdue.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("تنبيه المتأخرين", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(Modifier.height(6.dp))
                    overdue.forEach { row ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp).semantics(mergeDescendants = true) {},
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Avatar(row.patient.name)
                            Column(Modifier.weight(1f)) {
                                Text(row.patient.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "عليه ${money.text(row.balance)} · ${Ar.overdueByDays(row.overdueDays.toInt())}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Button(onClick = { payingFor = row.patient.id }) { Text("سداد") }
                            WhatsAppButton(onClick = {
                                val text = reminderText(row.patient.name, money.text(row.balance))
                                message = if (openClinicWhatsApp(context, row.patient.phone, text)) {
                                    "فتحنا واتساب بيزنس العيادة على شات ${row.patient.name}"
                                } else {
                                    "واتساب بيزنس مش متسطب — مفيش رسالة اتبعتت"
                                }
                            })
                        }
                    }
                }
            }
        }

        if (todayMode) {
        // الفلاتر — حاجة جديدة في التطبيق، وسايبينها بقراره.
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AccountsFilter.entries.forEach { f ->
                if (f == filter) Button(onClick = { filter = f }) {
                    Text(f.label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                }
                else OutlinedButton(onClick = { filter = f }) {
                    Text(f.label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                }
            }
        }

        }

        val shown = when (filter) {
            AccountsFilter.ALL -> rows.filter { it.hasActivity && it.balance != 0L }
                .sortedWith(compareByDescending<AccountRow> { it.balance })
            AccountsFilter.OVERDUE -> overdue
            AccountsFilter.FOLLOW_UP -> rows.filter { it.openFollowUp }
                .sortedWith(compareByDescending<AccountRow> { it.balance })
            AccountsFilter.CREDIT -> rows.filter { it.balance < 0L }
                .sortedWith(compareBy<AccountRow> { it.balance })
        }

        AccountsCard {
            Text("كل الأرصدة", style = MaterialTheme.typography.titleMedium)
            if (!ready || couldNotRead) {
                Text(
                    when {
                        failed != null -> "الأرصدة ما اتحمّلتش من السحابة."
                        couldNotRead -> "مفيش نت ومفيش حاجة محفوظة على التليفون."
                        else -> "بيتم التحميل…"
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
                if (failed != null || couldNotRead) TextButton(onClick = { refresh++ }) { Text("جرّب تاني") }
            } else if (shown.isEmpty()) {
                Text(
                    if (filter == AccountsFilter.ALL) "مفيش أرصدة مفتوحة. كل المرضى مسددين."
                    else "مفيش حد في الحالة دي",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                shown.forEach { row ->
                    BalanceLine(state, money, row, context, onPay = { payingFor = row.patient.id }, onMessage = { message = it })
                }
            }
        }

        if (!ready) {
            Text(
                "بيتم التحميل…",
                Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    val pendingDelete = deleteToday
    if (pendingDelete != null) {
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { deleteToday = null },
            title = { Text("احذف الدفعة") },
            text = { Text("الدفعة هتتشال من الحساب. متأكد؟", style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                Button(
                    shape = dialogButtonShape(), onClick = {
                    val receipt = state.repo.deletePayment(pendingDelete)
                    deleteToday = null
                    state.bumpRevision()
                    refresh++
                    val stillThere = state.repo.patients().any { p ->
                        state.repo.paymentsOf(p.id).any { it.id == pendingDelete }
                    }
                    message = when {
                        stillThere -> "الدفعة ماتمسحتش — المستودع مارجعش تأكيد المسح"
                        receipt.state == com.drbadr.myclinic.core.WriteState.ACKED -> "الدفعة اتمسحت"
                        else -> "اتمسحت من الجهاز — والمسح مستني يتبعت"
                    }
                }) { Text("احذف") }
            },
            dismissButton = { TextButton(onClick = { deleteToday = null }) { Text("إلغاء") } }
        )
    }

    val target = payingFor
    if (target != null) {
        PaymentDialog(
            state = state,
            presetPatientId = target.ifBlank { null },
            onDismiss = { payingFor = null },
            onSaved = { msg ->
                payingFor = null
                refresh++
                message = msg
            }
        )
    }
}

/** سطر رصيد: أفاتار، الاسم، شارة الرصيد، آخر حركة، والأزرار التلاتة. */
@Composable
private fun BalanceLine(
    state: AppState,
    money: Money,
    row: AccountRow,
    context: Context,
    onPay: () -> Unit,
    onMessage: (String) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Avatar(row.patient.name)
        Column(Modifier.weight(1f)) {
            Text(row.patient.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(
                "آخر حركة " + (row.lastMovement?.let { Fmt.date(it) } ?: "—") +
                    if (row.openFollowUp) " · بيتابع — مش مديونية" else "",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            money.owed(row.balance),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            // **اللي بيتبع مش مديون، فالرقم مايتلوّنش أحمر** (طلبه ٢٩/١٢ 19:21): السطر
            // اللي فوق بيقول «بيتابع — مش مديونية» والرقم جنبه كان أحمر زي الدين،
            // ومجموع المديونيات فوق مابيشملهوش. لون واحد للاتنين مش موجود: الرقم
            // بيفضل ظاهر (هو فلوسه)، بس بحبر عادي — والحمرا للدين الحقيقي بس.
            // `debt` في الكور بترجّع صفر للمتابعة، فصف المتأخرين (فوق) مايتشملهمش أصلاً.
            color = when {
                row.balance > 0L && !row.openFollowUp -> MaterialTheme.colorScheme.error
                row.balance < 0L -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(onClick = onPay) { Text("دفعة", style = MaterialTheme.typography.bodyMedium) }
        OutlinedButton(onClick = { state.open(Route.PatientFile(row.patient.id)) }) {
            Text("ملف", style = MaterialTheme.typography.bodyMedium)
        }
        // التذكير للمديون بس: اللي له رصيد أو مسدد مابنبعتلوش مطالبة بمبلغ.
        if (row.balance > 0L) {
            OutlinedButton(onClick = {
                val text = reminderText(row.patient.name, money.text(row.balance))
                onMessage(
                    if (openClinicWhatsApp(context, row.patient.phone, text)) {
                        "فتحنا واتساب بيزنس العيادة على شات ${row.patient.name}"
                    } else {
                        "واتساب بيزنس مش متسطب — مفيش رسالة اتبعتت"
                    }
                )
            }) { Text("تذكير واتساب", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

/** رقم إحصائي في صف: عنوان صغير، قيمة كبيرة، وسطر شرح. */
@Composable
private fun StatTile(
    label: String,
    value: String,
    unit: String?,
    hint: String,
    tint: Color,
    ink: Color,
    border: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = tint,
        border = BorderStroke(1.dp, border)
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp), color = ink, maxLines = 2)
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, style = MaterialTheme.typography.titleMedium, color = ink)
                if (unit != null) {
                    Text(unit, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp), color = ink)
                }
            }
            if (hint.isNotBlank()) {
                Text(hint, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp), color = ink, maxLines = 2)
            }
        }
    }
}

/** المبلغ من غير وحدة «ج.م»، عشان الوحدة تتعرض أصغر جنبه. */
private fun amountPart(money: Money, piasters: Long): String {
    val text = money.text(piasters)
    return if (text.endsWith(" ج.م")) text.dropLast(4) else text
}

/** المبلغ بالجنيه والوحدة أصغر جنبه، عشان الرقم يبان والوحدة تفضل في مكانها. */
@Composable
internal fun MoneyText(money: Money, piasters: Long, color: Color?) {
    val text = money.text(piasters)
    val unit = " ج.م"
    val amount = if (text.endsWith(unit)) text.dropLast(unit.length) else text
    Row(verticalAlignment = Alignment.Bottom) {
        Text(amount, style = MaterialTheme.typography.titleMedium, color = color ?: MaterialTheme.colorScheme.onSurface)
        Text(" ج.م", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** أفاتار دايرة بحرف الاسم الأول. */
@Composable
internal fun Avatar(name: String) {
    Box(
        Modifier.size(34.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.trim().take(1),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun WhatsAppButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) { Text("تذكير واتساب") }
}

@Composable
private fun AccountsCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp
    ) { Column(Modifier.padding(16.dp)) { content() } }
}

/** شاشة الرفض: سبب حقيقي + فعل + زرار. الشاشة بتفضل مفتوحة ومابتقفلش نفسها (SPEC 3.2). */
@Composable
internal fun MoneyRefusal(state: AppState, screenName: String) {
    val refusal = remember(screenName) {
        refuse(
            Guards.PERMISSION,
            "الحساب ده مش مسموح له بـ $screenName. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
            "روح للرئيسية",
            state.diag
        )
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("accountsscreen:2")).screenBottomInset().padding(16.dp)) {
        AccountsCard {
            Text("مش مسموح", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
            Text(refusal.cause, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            Text("أرقام الفلوس بتظهر لصاحب صلاحية «الحسابات» بس.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Button(onClick = { state.open(Route.Home) }) { Text(refusal.fixLabel) }
        }
    }
}

/** نص التذكير بنفس صياغة التطبيق القديم. */
internal fun reminderText(name: String, amount: String): String =
    "أهلاً $name، تذكير من عيادة دكتور محمود سعيد بدر: فيه مبلغ $amount متبقي. " +
        "لو حابب تحجز أو تسدد كلمنا. شكراً 🙏"

/**
 * واتساب بزنس العيادة بس، على شات المريض مباشرة — ممنوع شيت مشاركة وممنوع
 * الرجوع لواتساب الشخصي (SPEC 4.5). لو مش متسطب، بترجع false والشاشة بتقول السبب.
 */
internal fun openClinicWhatsApp(context: Context, phone: String, text: String): Boolean {
    // دالة واحدة للتطبيع وللرابط ([Wa.intent]): كان هنا نسخة تانية بتطبّع لوحدها
    // (`else -> "20" + digits` بتخرّب أي رقم جاي بصيغة دولية أصلاً)، وكانت بتجرب
    // `whatsapp://` وبعده `https://wa.me`. الاتنين بقوا في `Wa`.
    val i = Wa.intent(phone, text, business = true) ?: return false
    return try {
        context.startActivity(i)
        true
    } catch (e: android.content.ActivityNotFoundException) {
        false
    }
}

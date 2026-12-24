package com.drbadr.myclinic.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.AccountRow
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.refuse
import java.time.LocalDate

/**
 * الحسابات — SPEC 4.5.
 *
 * الشاشة دي فلوس كلها، فبصلاحية `accounts` أو للدكتور. اللي مش مسموح له: الشاشة بتفتح
 * وبتقول السبب وجنبه زرار «روح للرئيسية» — ممنوع تختفي وممنوع تقفل نفسها (SPEC 3.2).
 *
 * كل رقم هنا بيتحسب من `Money`، ومفيش جمع مبالغ في الشاشة. والرقم في الكارت هو نفسه
 * الرقم اللي في القايمة اللي بيفتحها.
 */
private enum class AccountsFilter(val label: String) {
    ALL("الكل"),
    OVERDUE("متأخرين"),
    FOLLOW_UP("في المتابعة"),
    CREDIT("لهم رصيد")
}

private val CreditGreen = Color(0xFF1B7F3B)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountsScreen(state: AppState) {
    if (!state.identity.can("accounts")) {
        MoneyRefusal(state, "الحسابات")
        return
    }

    val money = Money(state.repo)
    val today = LocalDate.now()
    val context = LocalContext.current
    var filter by remember { mutableStateOf(AccountsFilter.ALL) }
    var payingFor by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }

    val ready = state.repo.isReady()
    val rows = remember(state.revision, refresh, ready) { if (ready) money.rows(today) else emptyList() }
    val debts = remember(rows) { rows.filter { it.debt > 0L } }
    val overdue = remember(rows) { rows.filter { it.debt > 0L && it.overdueDays >= money.overdueThreshold() } }
    val totalDebt = remember(rows) { money.totalDebt(today) }
    val inFollowUp = remember(rows) { money.debtInFollowUp(today) }
    val month = remember(rows) { money.collectedThisMonth(today) }
    val todayTotal = remember(rows) { money.collectedOn(today) }
    val todaysPayments = remember(state.revision, refresh) {
        state.repo.patients()
            .flatMap { p -> state.repo.paymentsOf(p.id).map { p to it } }
            .filter { (_, pay) -> Fmt.date(pay.at) == Fmt.date(today) }
            .sortedByDescending { (_, pay) -> pay.at }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 12.dp)) {
        if (message != null) {
            AccountsBox {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(message ?: "", style = MaterialTheme.typography.bodyLarge)
                    TextButton(onClick = { message = null }) { Text("تمام") }
                }
            }
        }

        // 3 كروت فوق: إجمالي المديونيات، متأخرين، محصّل الشهر ده.
        AccountsBox {
            Text("إجمالي المديونيات", style = MaterialTheme.typography.titleMedium)
            Text(
                if (ready) money.text(totalDebt) else "بيتحمّل",
                style = MaterialTheme.typography.titleLarge,
                color = if (ready && totalDebt > 0L) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Text(
                if (ready) "${debts.size} مريض" else "بيتحمّل",
                style = MaterialTheme.typography.bodyMedium
            )
            if (ready && inFollowUp > 0L) {
                Text("ومنهم ${money.text(inFollowUp)} في المتابعة", style = MaterialTheme.typography.bodyMedium)
            }
        }
        AccountsBox {
            Text("متأخرين ${money.overdueThreshold()} يوم+", style = MaterialTheme.typography.titleMedium)
            Text(
                if (ready) "${overdue.size}" else "بيتحمّل",
                style = MaterialTheme.typography.titleLarge
            )
            Text("العدّاد من آخر حركة، والمتابعة المفتوحة مش مديونية", style = MaterialTheme.typography.bodyMedium)
        }
        AccountsBox {
            Text("محصّل الشهر ده", style = MaterialTheme.typography.titleMedium)
            Text(
                if (ready) money.text(month.collected) else "بيتحمّل",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(if (ready) "${month.payments} دفعة" else "بيتحمّل", style = MaterialTheme.typography.bodyMedium)
        }

        // مدفوعات النهاردة: الاسم والطريقة والملاحظة ومين سجّلها، والإجمالي تحت.
        AccountsBox {
            Text("مدفوعات النهاردة", style = MaterialTheme.typography.titleMedium)
            if (!ready) {
                Text("بيتحمّل", style = MaterialTheme.typography.bodyMedium)
            } else if (todaysPayments.isEmpty()) {
                Text("مفيش دفعات النهاردة", style = MaterialTheme.typography.bodyMedium)
            } else {
                todaysPayments.forEach { (patient, pay) ->
                    // السطر كله عقدة واحدة للقارئ الصوتي: الاسم والمبلغ والطريقة بيتقروا
                    // كسطر واحد، ومش بيتقروا كأجزاء متفرقة.
                    Column(Modifier.fillMaxWidth().padding(vertical = 3.dp).semantics(mergeDescendants = true) {}) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(patient.name, style = MaterialTheme.typography.bodyLarge)
                            Text(money.text(money.piasters(pay.amount)), style = MaterialTheme.typography.bodyLarge)
                        }
                        Text(
                            "${pay.method.label} • سجّلها: ${pay.recordedBy.ifBlank { "—" }}" +
                                if (pay.note.isBlank()) "" else " • ${pay.note}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        PaymentWriteLine(state, pay.id, onRetry = { state.bumpRevision(); refresh++ })
                    }
                    HorizontalDivider()
                }
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("الإجمالي", style = MaterialTheme.typography.titleMedium)
                    Text(money.text(todayTotal.collected), style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        // تنبيه المتأخرين — كارت أحمر، كل واحد وفيه تذكير واتساب وسداد.
        if (ready && overdue.isNotEmpty()) {
            Card(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("متأخرين", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                    overdue.forEach { row ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(row.patient.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text(money.owed(row.balance), style = MaterialTheme.typography.bodyLarge)
                            }
                            Text(
                                "متأخر ${row.overdueDays} يوم" + sinceText(row.lastMovement?.let { Fmt.date(it) } ?: "—"),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    val text = reminderText(row.patient.name, money.text(row.balance))
                                    message = if (openClinicWhatsApp(context, row.patient.phone, text)) {
                                        "فتحنا واتساب بيزنس العيادة على شات ${row.patient.name}"
                                    } else {
                                        "واتساب بيزنس مش متسطّب — مفيش رسالة اتبعتت"
                                    }
                                }) { Text("تذكير واتساب", style = MaterialTheme.typography.bodyMedium) }
                                Button(onClick = { payingFor = row.patient.id }) { Text("سداد") }
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }

        // الفلاتر: الكل / متأخرين / في المتابعة / لهم رصيد — وكل واحد بيغيّر القايمة.
        // فلاتر بحجم كلامها وبتنزل سطر جديد لما تخلص المساحة: ممنوع تتقسم الكلمة نصين
        // («لهم رص» + «يد») — الدكتور بيقرا كل واحدة منهم.
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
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

        val shown = when (filter) {
            AccountsFilter.ALL -> rows.filter { it.hasActivity && it.balance != 0L }
                .sortedWith(compareByDescending<AccountRow> { it.balance })
            AccountsFilter.OVERDUE -> overdue
            AccountsFilter.FOLLOW_UP -> rows.filter { it.openFollowUp }
                .sortedWith(compareByDescending<AccountRow> { it.balance })
            AccountsFilter.CREDIT -> rows.filter { it.balance < 0L }
                .sortedWith(compareBy<AccountRow> { it.balance })
        }

        AccountsBox {
            Text("كل الأرصدة", style = MaterialTheme.typography.titleMedium)
            if (!ready) {
                Text("بيتحمّل", style = MaterialTheme.typography.bodyLarge)
            } else if (shown.isEmpty()) {
                Text(
                    if (filter == AccountsFilter.ALL) "مفيش أرصدة مفتوحة. كل المرضى مسددين."
                    else "مفيش حد في الحالة دي",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                shown.forEach { row ->
                    AccountLine(state, money, row, context, onPay = { payingFor = row.patient.id }, onMessage = { message = it })
                }
            }
        }

        if (!ready) {
            Text(
                "الأرقام هتظهر لما الزيارات والدفعات تنزل. مش بنكتب صفر مكان بيانات لسه ماجتش.",
                Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    val target = payingFor
    if (target != null) {
        PaymentDialog(
            state = state,
            presetPatientId = target,
            onDismiss = { payingFor = null },
            onSaved = { msg ->
                payingFor = null
                refresh++
                message = msg
            }
        )
    }
}

@Composable
private fun AccountLine(
    state: AppState,
    money: Money,
    row: AccountRow,
    context: Context,
    onPay: () -> Unit,
    onMessage: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(row.patient.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(
                money.owed(row.balance),
                style = MaterialTheme.typography.bodyLarge,
                color = when {
                    row.balance > 0L -> MaterialTheme.colorScheme.error
                    row.balance < 0L -> CreditGreen
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }
        Text(
            (if (row.patient.phone.isBlank()) "" else row.patient.phone + " • ") +
                "آخر حركة " + (row.lastMovement?.let { Fmt.date(it) } ?: "—"),
            style = MaterialTheme.typography.bodyMedium
        )
        if (row.openFollowUp) {
            Text("بيتابع، مش مديونية", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
            // التذكير للمديون بس: اللي له رصيد أو مسدد مابنبعتلوش مطالبة بمبلغ.
            if (row.balance > 0L) {
                OutlinedButton(onClick = {
                    val text = reminderText(row.patient.name, money.text(row.balance))
                    onMessage(
                        if (openClinicWhatsApp(context, row.patient.phone, text)) {
                            "فتحنا واتساب بيزنس العيادة على شات ${row.patient.name}"
                        } else {
                            "واتساب بيزنس مش متسطّب — مفيش رسالة اتبعتت"
                        }
                    )
                }) { Text("تذكير واتساب", style = MaterialTheme.typography.bodyMedium) }
            }
            OutlinedButton(onClick = onPay) { Text("دفعة", style = MaterialTheme.typography.bodyMedium) }
            OutlinedButton(onClick = { state.open(Route.PatientFile(row.patient.id)) }) {
                Text("ملف", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    HorizontalDivider()
}

/** شاشة الرفض: سبب حقيقي + فعل + زرار. الشاشة بتفضل مفتوحة ومابتقفلش نفسها (SPEC 3.2). */
@Composable
internal fun MoneyRefusal(state: AppState, screenName: String) {
    val refusal = remember(screenName) {
        refuse(
            Guards.PERMISSION,
            "الحساب ده مش مسموح له بشاشة $screenName. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
            "روح للرئيسية",
            state.diag
        )
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        AccountsBox {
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

@Composable
private fun AccountsBox(content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) { Column(Modifier.padding(14.dp)) { content() } }
}

private fun sinceText(date: String): String = " • من $date"

/** نص تذكير واتساب: الاسم والمبلغ واسم العيادة وطلب الحجز أو السداد (SPEC 5.6). */
private fun reminderText(name: String, amount: String): String =
    "أهلاً $name، عليك $amount في عيادة دكتور محمود سعيد بدر. " +
        "لو محتاج تحجز أو تسدد، كلّمنا."

/**
 * واتساب بزنس العيادة بس، على شات المريض مباشرة — ممنوع شيت مشاركة وممنوع
 * الرجوع لواتساب الشخصي (SPEC 4.5). لو مش متسطّب، بترجع false والشاشة بتقول السبب.
 */
private fun openClinicWhatsApp(context: Context, phone: String, text: String): Boolean {
    val digits = phone.filter { it.isDigit() }
    if (digits.isBlank()) return false
    val normalized = when {
        digits.startsWith("0020") -> digits.substring(2)
        digits.startsWith("20") && digits.length >= 12 -> digits
        digits.startsWith("0") -> "20" + digits.substring(1)
        else -> "20" + digits
    }
    val encoded = Uri.encode(text)
    val links = listOf(
        "whatsapp://send?phone=" + normalized + "&text=" + encoded,
        "https://wa.me/" + normalized + "?text=" + encoded
    )
    for (link in links) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).setPackage("com.whatsapp.w4b"))
            return true
        } catch (e: android.content.ActivityNotFoundException) {
            // نجرب الشكل التاني، وبعدهم نقول للمستخدم إن بيزنس مش متسطّب
        }
    }
    return false
}

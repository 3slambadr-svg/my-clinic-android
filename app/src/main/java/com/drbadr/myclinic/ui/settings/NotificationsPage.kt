package com.drbadr.myclinic.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.AlertLog
import com.drbadr.myclinic.core.ClinicLiveService
import com.drbadr.myclinic.core.Cloud
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.WeightBold
import java.time.Instant
import java.time.LocalDate

/**
 * شاشة «الإشعارات» — نسخة الشاشة القديمة (`NotificationsTab.java`) بالحرف:
 *
 *   كارت واحد فوق: الصفوف اللي لسه محتاجة انتباه (إشعارات لسه ما اتقريتش + متأخرات
 *   الديون للمدير بس)، ورقم العنوان = عدد الصفوف. الحدث اللي بيتقرا بيخرج من القايمة.
 *   وتحته زرار مطوي «حالة الإشعارات والإعدادات ‹» بيفتح كارت الحالة (الإذن، آخر إشعار
 *   وصل، «جرّب إشعار»، «زامن دلوقتي»).
 *
 * ومفيش قسم إشعارات جوه الإعدادات — اتشال بقراره 23/12.
 */
@Composable
fun NotificationsPage(state: AppState) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    var showStatus by remember { mutableStateOf(false) }
    var rev by remember { mutableStateOf(0) }

    val alerts = remember(rev) { AlertLog.all(ctx) }
    val unread = alerts.filter { !it.read }
    val overdue = remember(rev, state.revision) { overdueRows(state) }
    // مفتاحين مش قايمة واحدة مخلوطة: الدكتور بيسأل سؤالين مختلفين — «مين عليه فلوس؟»
    // و«إيه اللي حصل النهاردة؟». خلطهم في قايمة واحدة كان بيخلي الاسم اللي عليه دين
    // يقعد جنب حدث الساعة ٣، واللي بيقرا مابيعرفش هو بيبص على أنهي حاجة.
    var view by remember { mutableStateOf(0) }
    val debtors = remember(rev, state.revision) { debtorsByName(overdue) }
    val events = remember(rev) { todaysEvents(alerts, LocalDate.now()) }
    // العنوان بيعد اللي بيتعرض فعلاً في المفتاحين. قبل كده كان بيعد «غير مقروء + متأخرات»،
    // وبعد الفصل كان ممكن يقول ٣ واللي قدام الدكتور ٢ — رقم مش بيطابق اللي تحته.
    val total = debtors.size + events.size
    // إشعار أقدم من النهاردة ولسه مقروءش: مش في مفتاح اليوم، ومش من حقنا نخبّيه.
    val olderUnread = remember(rev) { unread.filter { a -> Instant.ofEpochMilli(a.at).atZone(java.time.ZoneId.systemDefault()).toLocalDate() != LocalDate.now() } }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).screenBottomInset()) {

        SettingsCard {
            HeadRow("الإشعارات" + if (total > 0) " ($total)" else "") {
                if (unread.isNotEmpty()) {
                    GhostBtn("علّم الكل مقروء") {
                        AlertLog.markAllRead(ctx)
                        rev++
                        state.bumpRevision()
                    }
                }
            }

            if (total == 0) {
                CardHint("مفيش إشعارات دلوقتي — كل حاجة ماشية تمام.")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SegBtn("المديونيات" + if (debtors.isNotEmpty()) " (${debtors.size})" else "", view == 0) { view = 0 }
                SegBtn("أحداث اليوم" + if (events.isNotEmpty()) " (${events.size})" else "", view == 1) { view = 1 }
            }

            if (view == 0 && debtors.isEmpty()) {
                CardHint("مفيش مديونيات متأخرة — كله مسدد أو لسه في المدة.")
            }
            if (view == 1 && events.isEmpty()) {
                CardHint("مفيش أحداث النهاردة — أول ما يحصل حجز أو دفعة هيظهر هنا.")
            }
            if (view == 1 && olderUnread.isNotEmpty()) {
                CardHint("فيه ${olderUnread.size} إشعار من أيام فاتت لسه ما اتقراش — «علّم الكل مقروء» بيشيلهم.")
            }

            if (view == 1) events.forEach { a ->
                RowDivider()
                Row(
                    Modifier.fillMaxWidth()
                        .clickable {
                            AlertLog.markRead(ctx, a.id)
                            rev++
                            state.bumpRevision()
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(a.title, style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text))
                        CardHint(a.body)
                    }
                    Text(
                        Fmt.date(Instant.ofEpochMilli(a.at)) + " · " + Fmt.time(Instant.ofEpochMilli(a.at)),
                        style = TextStyle(fontSize = TS.meta, color = p.muted)
                    )
                }
            }

            if (view == 0) debtors.forEach { o ->
                RowDivider()
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(o.name, style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text))
                        CardHint(
                            Fmt.money(o.balance) + " · متأخر " + o.days + " يوم" +
                                if (o.lastActivity != null) " · آخر حركة " + o.lastActivity else ""
                        )
                    }
                    GhostBtn("افتح") { state.open(Route.PatientFile(o.patientId)) }
                }
            }
        }

        // زرار الحالة المطوي — مش بياخد مكان الإشعارات نفسها.
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
            GhostBtn(if (showStatus) "إخفاء حالة الإشعارات ‹" else "حالة الإشعارات والإعدادات ‹") {
                showStatus = !showStatus
            }
        }

        if (showStatus) StatusCard(state, rev) { rev++ }
    }
}

@Composable
private fun StatusCard(state: AppState, rev: Int, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }

    val perm = remember(rev) { AlertLog.permissionState(ctx) }
    val lastAt = remember(rev) { AlertLog.lastAt(ctx) }
    val lastTitle = remember(rev) { AlertLog.lastTitle(ctx) }
    val pending = remember(rev, state.revision) { com.drbadr.myclinic.core.Outbox.size() }

    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        note = if (granted) "اتسمح — جرّب إشعار" else "الإذن مقفول من إعدادات الموبايل"
        onChanged()
        state.bumpRevision()
    }

    SettingsCard {
        SectionTitle("حالة الإشعارات والإعدادات")

        // مفتاحين، كل واحد لطريق مختلف — الدكتور طلب الاتنين وكل واحد يتشغّل لوحده.
        RowDivider()
        var liveOn by remember(rev) { mutableStateOf(ClinicLiveService.enabled(ctx)) }
        Row(
            Modifier.fillMaxWidth().clickable {
                liveOn = !liveOn
                ClinicLiveService.setEnabled(ctx, liveOn)
                note = if (liveOn) "الخدمة الدايمة شغالة — إشعار «العيادة شغالة» هيفضل في الشريط"
                else "الخدمة الدايمة وقفت — الإشعارات بترجع كل ربع ساعة"
                onChanged(); state.bumpRevision()
            }.padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("فوري طول ما التطبيق مقفول", style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text))
                CardHint(
                    if (liveOn) "شغال. إشعار دايم في الشريط مكتوب فيه «العيادة شغالة» وبس. أندرويد بيديه ٦ ساعات، وكل مرة تفتح التطبيق العدّاد يرجع."
                    else "مقفول. الإشعارات بتوصل كل ربع ساعة."
                )
            }
            Switch(checked = liveOn, onCheckedChange = { v ->
                liveOn = v
                ClinicLiveService.setEnabled(ctx, v)
                onChanged(); state.bumpRevision()
            })
        }
        RowDivider()
        // السيرفر: بيتبني لما السكربت يتظبط. المفتاح بيقول الحقيقة بدل ما يبان شغال.
        Row(
            Modifier.fillMaxWidth().padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("إشعارات السيرفر", style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text))
                CardHint("محتاج إعداد: السكربت لازم يبعت لجهازك (مفتاح خدمة في جوجل كلاود). مش متظبط دلوقتي.")
            }
            Text("محتاج إعداد", style = TextStyle(fontSize = TS.meta, color = p.muted))
        }

        if (perm == 1) {
            CardBody("الإشعارات شغالة على الجهاز ده. هتوصلك لوحدها: حجز جديد ودفعة جديدة، ويوم المستلزمات، وتذكير الديون، وتقرير اليوم.")
        } else {
            CardBody("دوسة واحدة بس على الزرار اللي تحت، وبعدها كل التنبيهات بتيجي لوحدها على شاشة الموبايل حتى لو التطبيق مقفول.")
            CardHint("كل واحد بيفعّلها على جهازه هو — المدير والمساعدين كلهم.")
            PrimaryBtn("اسمح بالإشعارات") {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ask.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    note = "الإشعارات مقفولة من إعدادات الموبايل — افتحها من هناك"
                }
            }
        }

        Line("الإذن على الجهاز", if (perm == 1) "مسموح ✅" else "مقفول ⛔")
        Line(
            "آخر إشعار وصل الجهاز",
            if (lastAt == 0L) "ماوصلش أي إشعار للجهاز لسه"
            else Fmt.dateTime(Instant.ofEpochMilli(lastAt)) + " · " + lastTitle
        )

        if (perm != 1) {
            CardHint("الإذن مقفول من إعدادات الموبايل. افتح إعدادات الموبايل ← التطبيقات ← التطبيق ده ← الإشعارات ← سماح.")
        }
        CardHint("«جرّب إشعار» بيطلع إشعار من التطبيق نفسه من غير إنترنت — لو ظهر يبقى الشاشة والإذن تمام، ولو مش ظهر يبقى المانع من الموبايل.")

        note?.let { CardHint(it) }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn("جرّب إشعار") {
                val ok = AlertLog.postTest(ctx)
                note = if (ok) "طلع إشعار تجريبي — شوف شريط الموبايل"
                else "مش قادر أطلع إشعار: الإذن مقفول من إعدادات الموبايل"
                onChanged()
            }
            GhostBtn(if (busy) "بيزامن…" else "زامن دلوقتي", enabled = !busy && Cloud.isReady()) {
                busy = true
                val repo = state.repo as? FirestoreRepo
                if (repo == null) {
                    busy = false
                    note = "مفيش مستودع سحابي في النسخة دي"
                } else {
                    repo.loadAll { ok, err ->
                        busy = false
                        note = if (ok) "اتزامن — الطابور فيه $pending تعديل" else ("المزامنة فشلت: " + (err ?: "سبب غير معروف"))
                        onChanged()
                        state.bumpRevision()
                    }
                }
            }
            GhostBtn("حدّث الحالة") { onChanged() }
        }

        if (!Cloud.isReady()) {
            CardHint("السحابة مش مربوطة في النسخة دي، فالمزامنة مش شغالة.")
        }
    }
}

/**
 * المديونيات بالاسم — طلب الدكتور: «الجرس فيه حاجتين، واحدة بأسماء اللي عليهم فلوس».
 *
 * الاسم أولاً عشان اللي بيدوّر على «أحمد» يلاقيه في مكانه، واللي بعده الأيام تنازليًا
 * عشان اللي متأخر أكتر يبان قبل اللي متأخر أقل لو الاسمين واحد. الترتيب هنا مش في
 * الشاشة: دالة خالصة تتحاكم باختبار من غير جهاز.
 */
internal fun debtorsByName(rows: List<OverdueRow>): List<OverdueRow> =
    rows.sortedWith(compareBy({ it.name }, { -it.days }))

/**
 * أحداث النهاردة بس — من سجل التنبيهات، الأحدث الأول.
 *
 * «يوم» هنا بتوقيت الجهاز زي كل التطبيق، و`today` بتتبعت من الكولر عشان الاختبار
 * يحدد اليوم بدل ما يبقى مربوط بساعة الجهاز.
 */
internal fun todaysEvents(
    alerts: List<AlertLog.Alert>,
    today: LocalDate,
    zone: java.time.ZoneId = java.time.ZoneId.systemDefault()
): List<AlertLog.Alert> =
    alerts
        .filter { Instant.ofEpochMilli(it.at).atZone(zone).toLocalDate() == today }
        .sortedByDescending { it.at }

/** صف مديونية متأخرة — نفس اللي في شاشة الإشعارات القديمة (للمدير/الحسابات بس). */
internal data class OverdueRow(
    val patientId: String,
    val name: String,
    val balance: Double,
    val days: Long,
    val lastActivity: String?
)

private fun overdueRows(state: AppState): List<OverdueRow> {
    if (!state.identity.can("accounts")) return emptyList()
    val win = state.repo.clinicOverdueDays()
    val today = LocalDate.now()
    val out = mutableListOf<OverdueRow>()
    // نفس الدالة اللي الحسابات والرئيسية بيستخدموها: الدين والعدّاد من `Money`.
    // قبل كده كانت بتحسب لوحدها من `repo.balance`، فمريض في متابعة كان ممكن يوصله تنبيه
    // مديونية، والعدّاد كان بيبدأ من الزيارة مش من يوم قفل المتابعة.
    val money = Money(state.repo)
    for (patient in state.repo.patients()) {
        val debt = money.debt(patient.id, today)
        if (debt <= 0L) continue
        val days = money.overdueDays(patient.id, today)
        if (days < win) continue
        val last = (state.repo.visitsOf(patient.id).map { it.at } +
            state.repo.paymentsOf(patient.id).map { it.at }).maxOrNull()
        val lastDate = last?.atZone(java.time.ZoneId.systemDefault())?.toLocalDate()
        out.add(
            OverdueRow(
                patientId = patient.id,
                name = patient.name,
                balance = debt / 100.0,
                days = days,
                lastActivity = lastDate?.let { Fmt.date(it) }
            )
        )
    }
    return out.sortedByDescending { it.days }
}

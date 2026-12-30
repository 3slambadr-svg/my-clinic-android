package com.drbadr.myclinic.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.AlertLog
import com.drbadr.myclinic.core.ClinicLiveService
import com.drbadr.myclinic.core.Cloud
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.NotifyAsk
import com.drbadr.myclinic.core.NotifyHealth
import com.drbadr.myclinic.core.NotifyReport
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.ui.rememberToday
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.WeightBold
import java.time.Instant
import java.time.LocalDate
import com.drbadr.myclinic.ui.rememberKeptScroll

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
    val today = rememberToday()
    val overdue = remember(rev, state.revision, today) { overdueRows(state, today) }
    val total = unread.size + overdue.size

    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("notificationspage:1")).screenBottomInset()) {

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

            unread.forEach { a ->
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
                        // الصفوف اللي اتكتبت قبل الإصلاح جوّاها «16:30» — التحويل وقت
                        // العرض بيصلّحها هي كمان، مش الجداد بس.
                        CardHint(Fmt.timeInText(a.body))
                    }
                    Text(
                        Fmt.date(Instant.ofEpochMilli(a.at)) + " · " + Fmt.time(Instant.ofEpochMilli(a.at)),
                        style = TextStyle(fontSize = TS.meta, color = p.muted)
                    )
                }
            }

            overdue.forEach { o ->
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

        if (showStatus) ScheduleCard(state, rev) { rev++ }
        if (showStatus) StatusCard(state, rev) { rev++ }
    }
}

/**
 * **جدولة التذكيرات كما هي عند النظام.** الدكتور ٣١/١٢ ٠٠:٠٦: «التطبيق مبعتش حاجة
 * خالص» — والفرق بين «متسجل عند النظام» و«مفروض يتسجل» هو اللي محدش كان شايفه.
 *
 * كل رقم هنا مقروء من `WorkManager` نفسه (`ReminderSchedule.status`)، مش محسوب من
 * الكود على الورق. والسطر الأحمر بيقول ليه `ensure()` ماسجّلتش، لو ماسجّلتش.
 */
@Composable
private fun ScheduleCard(state: AppState, rev: Int, onChanged: () -> Unit) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    var slots by remember(rev) { mutableStateOf<List<com.drbadr.myclinic.core.ReminderSchedule.Slot>?>(null) }
    var skip by remember(rev) { mutableStateOf(com.drbadr.myclinic.core.ReminderSchedule.lastSkip) }

    androidx.compose.runtime.LaunchedEffect(rev) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val got = runCatching { com.drbadr.myclinic.core.ReminderSchedule.status(ctx) }.getOrDefault(emptyList())
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                slots = got
                skip = com.drbadr.myclinic.core.ReminderSchedule.lastSkip
            }
        }
    }

    SettingsCard {
        SectionTitle("مواعيد التذكيرات")
        skip?.let {
            Text(
                it,
                style = TextStyle(fontSize = TS.body, color = p.danger)
            )
            CardHint("طول ما السطر ده موجود، مفيش تذكير هيتسجل — ده سبب إن الإشعار ماوصلش.")
        }
        val list = slots
        if (list == null) {
            CardHint("بيسأل النظام…")
        } else {
            list.forEach { s ->
                RowDivider()
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.label, style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text))
                        CardHint("الجاي: " + s.next)
                    }
                    Text(
                        if (s.registered) "متسجل" else "مش متسجل",
                        style = TextStyle(fontSize = TS.secondary, color = if (s.registered) p.ok else p.danger)
                    )
                }
            }
            CardHint("«متسجل» = WorkManager شايل الشغل ده فعلًا. «مش متسجل» = التطبيق ماجدولوش (افتح التطبيق تاني، ولو فضل كده قوللي).")
        }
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
    // الحقيقة اللي الشاشة بتعرضها: قراءة وصلت ولا لأ، مش إذن مفتوح.
    val checkAt = remember(rev) { NotifyHealth.lastCheckAt(ctx) }
    val checkSrc = remember(rev) { NotifyHealth.lastCheckSource(ctx) }
    val stale = remember(rev) { NotifyHealth.stale(ctx) }
    val deliveredAt = remember(rev) { maxOf(NotifyHealth.lastDeliveredAt(ctx), AlertLog.lastAt(ctx)) }
    val pending = remember(rev, state.revision) { com.drbadr.myclinic.core.Outbox.size() }

    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        note = if (granted) "اتسمح — جرّب إشعار" else "الإذن مقفول من إعدادات الموبايل"
        onChanged()
        state.bumpRevision()
    }

    SettingsCard(
        // ضغطة طويلة على الكارت = تقرير الإشعارات كملف واحد. مخفية عن قصد: مفيش زرار
        // جديد على شاشة هو بيعتمد عليها، ومفيش حاجة تتزود عليه من غير ما يعرفها.
        modifier = Modifier.pointerInput(Unit) {
            detectTapGestures(onLongPress = { NotifyReport.share(ctx) })
        }
    ) {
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
            // الجملة القديمة كانت: «الإشعارات شغالة على الجهاز ده» — وده استنتاج من الإذن
            // وحده. الإذن معناه إن النظام هيسمح لو حاجة بعتت. اللي تحت هو اللي يقول
            // إذا كانت فعلاً بتبعت.
            if (stale) {
                CardBody("الإذن مفتوح، بس مفيش قراءة من السحابة من أكتر من ٢٥ دقيقة — يعني التنبيهات مش بتبعت دلوقتي.")
            } else {
                CardBody("الإذن مفتوح، وفيه قراءة من السحابة حصلت. اللي تحت بيقول آخر مرة إشعار خرج فعلاً.")
            }
            // **vivo بيقتل الخدمة الأمامية حتى لو كل حاجة مظبوطة.** من غير الاستثناء
            // ده، الشاشة تقول «شغال» والتنبيه مايجيش — وده اللي بيحصل. فبنقوله الحقيقة
            // وبنديله الزرار اللي بيفتح الشاشة اللي بيسمح بيها.
            val pm = ctx.getSystemService(android.os.PowerManager::class.java)
            val free = pm?.isIgnoringBatteryOptimizations(ctx.packageName) == true
            if (!free) {
                CardHint("التليفون لسه بيقدر يوقّف التنبيهات وهو مقفول. دوسة واحدة تسمح للتطبيق يشتغل في الخلفية.")
                PrimaryBtn("اسمح بالتشغيل في الخلفية") {
                    runCatching {
                        ctx.startActivity(
                            android.content.Intent(
                                android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                android.net.Uri.parse("package:" + ctx.packageName)
                            ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
            }
        } else {
            CardBody("دوسة واحدة بس على الزرار اللي تحت، وبعدها كل التنبيهات بتيجي لوحدها على شاشة الموبايل حتى لو التطبيق مقفول.")
            CardHint("كل واحد بيفعّلها على جهازه هو — المدير والمساعدين كلهم.")
            PrimaryBtn("اسمح بالإشعارات") {
                val asked = NotifyAsk.askedBefore(ctx)
                val rationale = NotifyAsk.canShowRationale(ctx as? android.app.Activity)
                when {
                    // اترفض مرتين: مفيش حوار تاني، فالزرار بيفتح إعدادات النظام.
                    NotifyAsk.openSettingsInsteadOfAsking(Build.VERSION.SDK_INT, false, asked, rationale) -> {
                        NotifyAsk.openAppNotificationSettings(ctx)
                        note = "الإذن ممنوع نهائيًا — فتحت إعدادات التطبيق"
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                        NotifyAsk.markAsked(ctx)
                        ask.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    else -> {
                        NotifyAsk.openAppNotificationSettings(ctx)
                        note = "الإشعارات مقفولة من إعدادات الموبايل — افتحها من هناك"
                    }
                }
            }
        }

        Line("الإذن على الجهاز", if (perm == 1) "مسموح ✅" else "مقفول ⛔")
        Line(
            "الخدمة الدايمة",
            if (liveOn) "شغالة — إشعار «العيادة شغالة» في الشريط" else "مقفولة"
        )
        Line(
            "آخر قراءة من السحابة",
            if (checkAt == 0L) "لسه مفيش قراءة"
            else Fmt.dateTime(Instant.ofEpochMilli(checkAt)) + (if (checkSrc.isBlank()) "" else " · " + checkSrc)
        )
        Line(
            "آخر إشعار خرج فعلاً",
            if (deliveredAt == 0L) "ماوصلش أي إشعار للجهاز لسه"
            else Fmt.dateTime(Instant.ofEpochMilli(deliveredAt)) + (if (lastAt > 0L) " · " + lastTitle else "")
        )
        if (perm == 1 && stale) {
            CardHint("القراءة واقفة: جرّب «زامن دلوقتي»، ولو فضلت واقفة ابعتلي صورة الكارت ده — السطرين اللي فوق هو اللي بيقول المشكلة فين.")
        }

        if (perm != 1) {
            CardHint("الإذن مقفول من إعدادات الموبايل. افتح إعدادات الموبايل ← التطبيقات ← التطبيق ده ← الإشعارات ← سماح.")
        }
        CardHint("«جرّب إشعار» بيطلع إشعار من التطبيق نفسه من غير إنترنت — لو ظهر يبقى الشاشة والإذن تمام، ولو مش ظهر يبقى المانع من الموبايل.")

        note?.let { CardHint(it) }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn("جرّب إشعار") {
                val ok = AlertLog.postTest(ctx)
                if (ok) {
                    note = "طلع إشعار تجريبي — شوف شريط الموبايل"
                } else {
                    // **الإذن مقفول = بنفتح إعدادات التطبيق على طول** بدل ما نقول له
                    // «افتح الإعدادات ولفّ بنفسك» (طلب الدكتور ٣١/١٢ ٠٠:٠٦).
                    note = "الإشعارات مقفولة — افتح إعدادات الموبايل واسمح"
                    runCatching {
                        ctx.startActivity(
                            android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, ctx.packageName)
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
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
                        state.noteRead(ok)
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

/** صف مديونية متأخرة — نفس اللي في شاشة الإشعارات القديمة (للمدير/الحسابات بس). */
private data class OverdueRow(
    val patientId: String,
    val name: String,
    val balance: Double,
    val days: Long,
    val lastActivity: String?
)

private fun overdueRows(state: AppState, today: LocalDate): List<OverdueRow> {
    if (!state.identity.can("accounts")) return emptyList()
    val win = state.repo.clinicOverdueDays()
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

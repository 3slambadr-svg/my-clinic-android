package com.drbadr.myclinic.core

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.drbadr.myclinic.BuildConfig
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/**
 * تذكيرات اليوم: متابعات الصبح، ومستلزمات/مديونيات/تقرير 9 بالليل.
 *
 * ليه الشغل هنا مش في السحابة: التذكيرات دي **حسابات على بيانات العيادة**، ومفيش
 * سيرفر بيحسبها. التطبيق القديم كان بيعملها بمنبّه يومي 9 بالليل (`AlarmManager`)
 * وبيلقط اللي فات أول ما يتفتح؛ هنا نفس الفكرة بـ WorkManager.
 *
 * والقراءة: التذكير بيقرا البيانات كلها مرة واحدة في كل جولة (مرتين في اليوم)،
 * ومابيقراش حاجة وهو مش محتاج. الفشل بيرجع retry، مش بينجح وهو مابعتش.
 */
class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        if (BuildConfig.READ_ONLY) return Result.success()
        val ok = ReminderSchedule.tick(applicationContext)
        return if (ok) Result.success() else Result.retry()
    }
}

object ReminderSchedule {

    const val MORNING = "clinic-reminders-morning"
    /** متابعات اليوم — 00:02، جدول مستقل عن الصبح والمسائي. */
    const val FOLLOWUPS = "clinic-reminders-followups"
    const val EVENING = "clinic-reminders-evening"
    const val NIGHT = "clinic-reminders-night"

    /**
     * جدولتين يوميتين ثابتتين، كل واحدة بأول تأخير لحد ميعادها. مفيش سلسلة
     * بتعيد جدولة نفسها: جدولة داخل الشغل بتلغي نفسها في WorkManager.
     */
    /**
     * **ليه مفيش جدولة** — بيتعرض على شاشة الإشعارات بدل ما `ensure()` تسكت.
     * الدكتور ٣١/١٢ ٠٠:٠٦: «التطبيق مبعتش حاجة خالص» — والسكوت هو اللي خلّى ده
     * يوصل متأخر: `ensure()` كانت بترجع من غير ما تسجّل حاجة ومحدش عارف.
     */
    @Volatile
    var lastSkip: String? = null
        private set

    fun ensure(ctx: Context) {
        lastSkip = when {
            BuildConfig.READ_ONLY -> "النسخة دي قراءة فقط — التذكيرات مابتتسجلش فيها"
            !Cloud.configured -> "إعدادات السحابة مش موجودة في النسخة دي — مفيش قراية ولا تذكير"
            else -> null
        }
        if (lastSkip != null) return
        if (BuildConfig.READ_ONLY) return
        if (!Cloud.configured) return
        daily(ctx, MORNING, Reminders.MORNING_HOUR)
        daily(ctx, EVENING, Reminders.EVENING_HOUR)
        daily(ctx, FOLLOWUPS, Reminders.FOLLOWUP_HOUR, Reminders.FOLLOWUP_MINUTE)
        // **جدولة رابعة لمنتصف الليل** (قراره ٢٩/١٢): تقرير اليوم مكانه ٠٠:٠٠ مش ٩ بالليل.
        daily(ctx, NIGHT, Reminders.REPORT_HOUR)
    }

    /** موعد واحد في الشاشة: اسمه، الميعاد الجاي، وهل النظام شايله فعلًا. */
    data class Slot(val label: String, val next: String, val registered: Boolean)

    /**
     * حالة الجدولة كما هي عند النظام — مش كما يُفترض أن تكون.
     *
     * `getWorkInfosForUniqueWork(...).get()` بيسأل WorkManager نفسه؛ **بيتنادى من
     * خيط خلفي** (الشاشة بتنده من `Dispatchers.IO`)، لأن النداء المتزامن على الخيط
     * الرئيسي بيوقف الواجهة.
     */
    suspend fun status(ctx: Context): List<Slot> {
        val now = ZonedDateTime.now()
        fun next(hour: Int, minute: Int = 0): String {
            var t = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
            if (!t.isAfter(now)) t = t.plusDays(1)
            return Fmt.date(t.toInstant()) + " · " + Fmt.time(t.toInstant())
        }
        return listOf(
            Slot("تقرير اليوم", next(Reminders.REPORT_HOUR), registered(ctx, NIGHT)),
            Slot("متابعات اليوم", next(Reminders.FOLLOWUP_HOUR, Reminders.FOLLOWUP_MINUTE), registered(ctx, FOLLOWUPS)),
            Slot("تذكير الصبح", next(Reminders.MORNING_HOUR), registered(ctx, MORNING)),
            Slot("التذكير المسائي", next(Reminders.EVENING_HOUR), registered(ctx, EVENING))
        )
    }

    /**
     * هل WorkManager شايل الشغل ده فعلًا؟
     *
     * `getWorkInfosForUniqueWork` بترجع `ListenableFuture` (Guava) — مش على الـclasspath
     * هنا، والبناء وقف عليها (`Unresolved reference 'get'`). فبنقرا من الـLiveData،
     * و`observeForever` لازم يتنادى من الخيط الرئيسي.
     */
    private suspend fun registered(ctx: Context, name: String): Boolean =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
            kotlinx.coroutines.suspendCancellableCoroutine { cont ->
                val live = runCatching {
                    WorkManager.getInstance(ctx).getWorkInfosForUniqueWorkLiveData(name)
                }.getOrNull()
                if (live == null) {
                    if (cont.isActive) cont.resume(false)
                } else {
                    val obs = object : androidx.lifecycle.Observer<List<WorkInfo>> {
                        override fun onChanged(v: List<WorkInfo>?) {
                            if (v == null) return
                            live.removeObserver(this)
                            if (cont.isActive) cont.resume(
                                v.any { it.state != WorkInfo.State.CANCELLED && it.state != WorkInfo.State.FAILED }
                            )
                        }
                    }
                    live.observeForever(obs)
                    cont.invokeOnCancellation { runCatching { live.removeObserver(obs) } }
                }
            }
        }

    fun cancel(ctx: Context) {
        // نفس الحارس اللي في SyncSchedule.cancel: في الديمو/القراءة-فقط مفيش
        // WorkManager متظبط، والنداء عليه بيرمي IllegalStateException جوه
        // الاختبار — ده كان سبب فشل SettingsLogicTest.signOutClearsSessionAndIdentity.
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        WorkManager.getInstance(ctx).cancelUniqueWork(MORNING)
        WorkManager.getInstance(ctx).cancelUniqueWork(EVENING)
        WorkManager.getInstance(ctx).cancelUniqueWork(FOLLOWUPS)
        WorkManager.getInstance(ctx).cancelUniqueWork(NIGHT)
    }

    private fun daily(ctx: Context, name: String, hour: Int, minute: Int = 0) {
        val now = ZonedDateTime.now()
        var next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val delay = Duration.between(now, next).toMinutes().coerceAtLeast(1L)
        val req = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(name, ExistingPeriodicWorkPolicy.UPDATE, req)
    }

    /** جولة كاملة: بتحمّل البيانات بنفسها. للشغل في الخلفية. */
    suspend fun tick(ctx: Context): Boolean {
        val now = ZonedDateTime.now()
        val repo = loadRepo(ctx)
        if (repo == null) {
            // الشبكة مقطوعة (أو الجلسة مش جاهزة): التذكير مش بيتأخر، هو بيضيع — الشغل
            // ده كل ٢٤ ساعة على ميعاد ثابت، فالمحاولة اللي بعدها بكرة نفس الميعاد.
            // فبنبعت آخر حاجة اتحسبت، معلّمة إنها من آخر تحديث، بدل ما اليوم يعدي فاضي.
            val sent = ReminderFallback.replay(ctx, now)
            if (sent == 0) {
                ReminderFallback.recordFailure(
                    ctx,
                    "مقدرتش أقرا بيانات العيادة، ومفيش تذكير محسوب حديث أتبعت بدله."
                )
            }
            return false
        }
        return tickWith(ctx, repo, now)
    }

    /** الميعاد الجاي اللي المفروض يتخزن له تذكير. */
    private fun nextSlot(now: ZonedDateTime): ZonedDateTime {
        fun at(hour: Int, minute: Int = 0) = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        val night = at(Reminders.REPORT_HOUR)
        val followUps = at(Reminders.FOLLOWUP_HOUR, Reminders.FOLLOWUP_MINUTE)
        val morning = at(Reminders.MORNING_HOUR)
        val evening = at(Reminders.EVENING_HOUR)
        return when {
            now.isBefore(night) -> night
            now.isBefore(followUps) -> followUps
            now.isBefore(morning) -> morning
            now.isBefore(evening) -> evening
            else -> night.plusDays(1)
        }
    }

    /** جولة على مستودع جاهز — التطبيق بيستخدمها وهو مفتوح، من غير قراية زيادة. */
    suspend fun tickWith(ctx: Context, repo: ClinicRepo, now: ZonedDateTime): Boolean = try {
        // الترحيل هنا كمان (مش بس في الـWorker): التطبيق بيفتح والبيانات متحمّلة، فمفيش
        // قراية زيادة. القاعدة واحدة في الاتنين — [rolloverWith].
        rolloverWith(ctx, repo, now)
        for (r in dueReminders(ctx, repo, now)) {
            if (ReminderLog.wasSent(ctx, r.key)) continue
            NotificationCenter.reminder(ctx, r.key, r.title, r.body, r.route, r.details)
            ReminderLog.markSent(ctx, r.key, now)
        }
        // وبعد ما بعتنا، بنحسب اللي هيحتاجه الميعاد الجاي ونخزنه — عشان لو النت قطع
        // وقتها، الجولة اللي بعدها تلاقي حاجة تبعتها بدل ما تفشل بصمت.
        runCatching { ReminderFallback.remember(ctx, dueReminders(ctx, repo, nextSlot(now)), now) }
        true
    } catch (e: Exception) {
        false
    }

    /**
     * جولة ترحيل لوحدها، للشغل في الخلفية: بتحمّل البيانات بنفسها وبترحّل.
     *
     * بيرجّع `false` بس لما البيانات ماتحمّلتش (نت أو جلسة) — عشان [RolloverWorker]
     * يعيد المحاولة. «مفيش حاجة فايتة» و«مالوش صلاحية» خلصوا، مش فشل.
     */
    suspend fun rolloverTick(ctx: Context): Boolean {
        val now = ZonedDateTime.now()
        val repo = loadRepo(ctx) ?: return false
        return rolloverWith(ctx, repo, now)
    }

    /**
     * الترحيل: الحجز اللي فضل «محجوز» ومحدش علّمه بيتحوّل للنهاردة — **الحجوزات بس**
     * (قراره 28/12)، ومن غير غياب ومن غير فلوس. نفس الدالة اللي الشاشة بتستخدمها.
     *
     * **صلاحية «حجز»:** الشاشة بتمنع اللي مالوش الصلاحية (`identity.can("book")`)،
     * والشغل الخلفي مالهوش هوية في الذاكرة — فالمفتاح بيتقري من مستند العضوية بنفس
     * طريقة [Identity.canBrowsePatients]. أي فشل في القراية = منع.
     *
     * والكتابة اللي السحابة رفضتها مابتتحسبش في الإشعار (`applyRollover` بيرجّع
     * اللي اتحوّل فعلًا)، فالإشعار مايقولش حاجة ماحصلتش.
     */
    suspend fun rolloverWith(ctx: Context, repo: ClinicRepo, now: ZonedDateTime): Boolean {
        val uid = (AuthGate.current() as? CloudAuth.SignedIn)?.uid ?: return false
        if (!canBook(uid)) return true
        val roll = runCatching {
            rolloverDue(repo.bookings(), repo.followUps(), now.toLocalDate(), now.toInstant())
        }.getOrElse { return false }
        if (roll.isEmpty) return true
        // الشاشة ممكن تكون مسكت نفس الحدث في نفس الثانية — سطر واحد في السجل، إشعار واحد.
        if (!RolloverOnce.begin(roll)) return true
        val moved = runCatching { applyRollover(repo, roll) }.getOrElse { return false }
        RolloverNotify.show(ctx, moved)
        // كله اتحوّل = خلصنا. اللي السحابة رفضته لسه فايت، فبنرجّع `false` عشان
        // [RolloverWorker] تعيد المحاولة بدل ما تستنى بكرة.
        return moved.count == roll.count
    }

    /** مفتاح «الحجز» من مستند العضوية — لنفس سبب [Identity.canBrowsePatients]. */
    private suspend fun canBook(uid: String): Boolean = try {
        val snap = Cloud.db().document(Cloud.CLINIC_PATH)
            .collection("users").document(uid).get().await()
        val perms = snap.get("perms") as? Map<*, *>
        snap.exists() && (snap.getString("role") == "admin" || perms?.get("book") == true)
    } catch (e: Exception) {
        false
    }

    private fun dueReminders(ctx: Context, repo: ClinicRepo, now: ZonedDateTime): List<Reminder> {
        val money = Money(repo)
        val today = now.toLocalDate()
        val accounts = DeviceRegistry.canSeeAccounts(ctx)

        val supplies = repo.supplies().filter { Reminders.supplyNeeded(it) }.map { it.name }

        val overdue = if (accounts) {
            money.overdueRows(today).map { row ->
                OverduePatient(
                    id = row.patient.id,
                    name = row.patient.name,
                    owed = Fmt.money(row.debt / 100.0),
                    days = row.overdueDays,
                    lastActivity = row.lastMovement?.atZone(ZoneId.systemDefault())?.toLocalDate()
                )
            }
        } else emptyList()

        // **التقرير بيحكي عن اليوم اللي خلص، وبيتبعت من منتصف الليل للنص الضهر بس.**
        // الجولة اللي بتحصل ١٢ أو ٩ بالليل مالهاش تقرير يوم خالص (`day = null`) — من
        // غير الحارس ده التقرير كان هيتبعت تاني ٩ بالليل، وهو نفس اللي اتشال.
        // والنافذة ٠–١٢ مش ٠ بس: جولة منتصف الليل بتتأخر في Doze، والتقرير اللي بيوصل
        // ٢ أو ٣ الفجر لسه بيحكي عن امبارح. المفتاح `day-<التاريخ>` بيمنع التكرار.
        val nightWindow = now.hour < Reminders.MORNING_HOUR
        val reportDay = if (nightWindow) today.minusDays(1) else today
        val day: DayNumbers? = if (!nightWindow) null else {
            val reportBookings = repo.bookingsOn(reportDay)
            DayNumbers(
                collected = Fmt.money(money.collectedOn(reportDay).collected / 100.0),
                bookings = reportBookings.size,
                waiting = reportBookings.count { BookingStatus.waiting(it.status) }
            )
        }

        val week = if (now.dayOfWeek == DayOfWeek.SATURDAY) period(money, today.minusDays(6), today) else null
        val month = if (now.dayOfMonth == 1) {
            val last = today.minusDays(1)
            period(money, money.monthStart(last), last)
        } else null

        // السنة: أول يناير، عن السنة اللي خلصت.
        val year = if (today.monthValue == 1 && today.dayOfMonth == 1) {
            period(money, LocalDate.of(today.year - 1, 1, 1), today.minusDays(1))
        } else null

        val followUps = repo.followUps()
            .filter { !it.done && !it.cancelled && it.due == today }
            // **إشعار لكل واحد** (طلبه ٣٠/١٢): المعرّف بيدخل مفتاح الإشعار، والاسم في
            // العنوان، وسطر واحد في التفاصيل. قبل كده كان قايمة أزواج والتذكير بيجمعهم
            // في إشعار واحد.
            .map {
                DueFollowUp(
                    id = it.id,
                    name = it.patientName,
                    line = "مستحقة " + Fmt.date(it.due) + if (it.note.isBlank()) "" else " · " + it.note
                )
            }

        return Reminders.morning(now, followUps) +
            Reminders.evening(now, supplies, overdue, accounts, week, month, year) +
            Reminders.night(accounts, reportDay, day)
    }

    private fun period(money: Money, from: LocalDate, to: LocalDate): PeriodNumbers {
        val t = money.periodTotals(from, to)
        return PeriodNumbers(
            from = from,
            to = to,
            collected = Fmt.money(t.collected / 100.0),
            spent = Fmt.money(t.expenses / 100.0),
            // الصافي بالكلام («زيادة» / «عجز» / «متصفّي»): `Fmt.money` بياخد abs،
            // فالشهر اللي خسران كان بيطلع في الإشعار «الصافي 800 ج.م» كأنه مكسب.
            net = Money.netText(t.netCash)
        )
    }

    private suspend fun loadRepo(ctx: Context): ClinicRepo? {
        if (BuildConfig.DEMO_MODE) return DemoRepo(canBrowsePatients = true)
        if (!Cloud.configured) return null
        Cloud.init(ctx)
        val signedIn = AuthGate.current() as? CloudAuth.SignedIn ?: return null
        // التذكيرات بتقرا المرضى والفلوس، فبتحتاج عضوية مفعّلة زي المزامنة والباكب.
        if (!MembershipGate.active(signedIn.uid)) return null
        val fs = FirestoreRepo(
            signedIn.uid,
            canBrowsePatients = MembershipGate.canBrowsePatients(signedIn.uid)
        )
        val loaded = suspendCancellableCoroutine { cont ->
            fs.loadAll { ok, _ -> if (cont.isActive) cont.resume(ok) }
        }
        return if (loaded) fs else null
    }
}

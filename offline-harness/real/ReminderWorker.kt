package com.drbadr.myclinic.core

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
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

    /** كام يوم بعد أول الشهر/السنة لسه التقرير بيتعاد فيه لو الجولة اللي عليهم فاتت. */
    private const val CATCH_UP_DAYS = 3

    const val MORNING = "clinic-reminders-morning"
    /** متابعات اليوم — 00:02، جدول مستقل عن الصبح والمسائي. */
    const val FOLLOWUPS = "clinic-reminders-followups"
    const val EVENING = "clinic-reminders-evening"
    const val NIGHT = "clinic-reminders-night"

    /**
     * جدولتين يوميتين ثابتتين، كل واحدة بأول تأخير لحد ميعادها. مفيش سلسلة
     * بتعيد جدولة نفسها: جدولة داخل الشغل بتلغي نفسها في WorkManager.
     */
    fun ensure(ctx: Context) {
        if (BuildConfig.READ_ONLY) return
        if (!Cloud.configured) return
        daily(ctx, MORNING, Reminders.MORNING_HOUR)
        daily(ctx, EVENING, Reminders.EVENING_HOUR)
        daily(ctx, FOLLOWUPS, Reminders.FOLLOWUP_HOUR, Reminders.FOLLOWUP_MINUTE)
        // **جدولة رابعة لمنتصف الليل** (قراره ٢٩/١٢): تقرير اليوم مكانه ٠٠:٠٠ مش ٩ بالليل.
        daily(ctx, NIGHT, Reminders.REPORT_HOUR)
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
        // الترحيل من السيرفر: الشغل الخلفي بيسيب النقلة للسكريبت (نفس حارس الشاشة في
        // `AppState.rolloverNow`). `true` = «مفيش شغل»، مش فشل، فمفيش إعادة محاولة.
        if (repo.clinicRolloverOnServer()) return true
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

        // **تقرير الشهر والسنة مايتفوتوش لو الجولة اللي عليهم اتأخرت.**
        //
        // كان الشرط `dayOfMonth == 1` بس: لو جولة الـWorkManager على يوم ١ وصلت ٢٠:٥٩
        // (flex أو Doze) بدل ٢١:٠٠، التقرير بيتخطى، والمفتاح `month-…` مايتعلّمش،
        // و`ReminderFallback` بيرجّع بس لما الجولة **تفشل** مش لما تفوت — فالتقرير كان
        // بيضيع خالص (المدقق، ٣١/١٢). دلوقتي: أول جولة بعد ٢١:٠٠ في أول [CATCH_UP_DAYS]
        // أيام، وطالما المفتاح لسه مفتوح، التقرير بيتبعت. لو اتبعت خلاص، المفتاح بيقفله
        // ومفيش تكرار.
        val lastDay = today.minusDays(1)
        val monthKey = "month-" + lastDay.year + "-" + lastDay.monthValue
        val monthDue = now.dayOfMonth == 1 ||
            (now.dayOfMonth <= CATCH_UP_DAYS && !ReminderLog.wasSent(ctx, monthKey))
        val month = if (monthDue) {
            period(money, money.monthStart(lastDay), lastDay)
        } else null

        // السنة: عن السنة اللي خلصت — بنفس قاعدة الشهر (أول يناير، أو أول جولة بعدها
        // والمفتاح لسه مفتوح).
        val yearKey = "year-" + (today.year - 1)
        val yearDue = (today.monthValue == 1 && today.dayOfMonth == 1) ||
            (today.monthValue == 1 && today.dayOfMonth <= CATCH_UP_DAYS &&
                !ReminderLog.wasSent(ctx, yearKey))
        val year = if (yearDue) {
            period(money, LocalDate.of(today.year - 1, 1, 1), lastDay)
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
            canBrowsePatients = MembershipGate.canBrowsePatients(signedIn.uid),
            // **الفلوس من مستند العضوية، مش من غياب هوية.** العامل ده بيشتغل على تليفون
            // المساعد كمان، و`loadFull` بتقرا كل اللي المستودع شايفه — من غير السطر ده
            // كان بينزّل المدفوعات والمصروفات والخصومات في الكاش على جهاز مساعد مالوش
            // «الحسابات». الإشعار نفسه كان بيتحرس ([DeviceRegistry.canSeeAccounts])،
            // بس القراءة كانت بتعدّي — والحد الحقيقي هو اللي بيتقرا.
            canSeeMoney = MembershipGate.canSeeMoney(signedIn.uid)
        )
        // **قراية كاملة بالقصد**: المديونية = كل الزيارات − كل الدفعات − كل الخصومات،
        // ومحسوبة من الشهر الحالي بس بتطلع رقم أقل من الحقيقة في صمت — وإشعار «عليه
        // كذا» بيتبعت للمريض الغلط.
        val loaded = suspendCancellableCoroutine { cont ->
            fs.loadFull { ok, _ -> if (cont.isActive) cont.resume(ok) }
        }
        return if (loaded) fs else null
    }
}

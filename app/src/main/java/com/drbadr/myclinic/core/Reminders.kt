package com.drbadr.myclinic.core

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZonedDateTime

/** تذكير جاهز: نص الإشعار المسموح + سطور السجل المحلي (أسماء ومبالغ، ورا القفل). */
data class Reminder(
    val key: String,
    val title: String,
    val body: String,
    val route: String,
    val details: List<Pair<String, String>> = emptyList()
)

/** مريض عدّى مدة التأخير — الأرقام جاهزة كنص من [Money]، مفيش حساب هنا. */
data class OverduePatient(
    val id: String,
    val name: String,
    val owed: String,
    val days: Long,
    val lastActivity: LocalDate?
)

/**
 * متابعة مستحقة النهاردة: معرّفها (مفتاح الإشعار)، واسم صاحبها، وسطرها.
 *
 * **ليه معرّف:** الدكتور طلب **إشعار لكل واحد** (٣٠/١٢)، والإشعار بيتخزن بمفتاح
 * ثابت عشان الجولة اللي بعدها ما تعيدوش ([ReminderLog]). من غير المعرّف، مفتاح
 * الإشعار كان هيبقى اليوم بس، فأول متابعة تمنع الباقي.
 */
data class DueFollowUp(val id: String, val name: String, val line: String)

/** أرقام النهاردة لتقرير اليوم — نفس اللي الصفحة بتحسبه. */
data class DayNumbers(val collected: String, val bookings: Int, val waiting: Int)

/** مجاميع فترة (أسبوع/شهر) — من [Money.periodTotals]، مش من الشاشة. */
data class PeriodNumbers(
    val from: LocalDate,
    val to: LocalDate,
    val collected: String,
    val spent: String,
    val net: String
)

/**
 * قرار التذكيرات — دوال نقية، من غير أندرويد ومن غير ساعة حقيقية: الوقت بيدخل
 * كوسيط، فكل الحالات (أربع 9 بالليل، سبت، أول الشهر، آخر الشهر) بتتفحص باختبار وحدة.
 *
 * المواعيد، ومن فين جت:
 *  - **21:00** = الوقت الوحيد اللي الصفحة والتطبيق القديم بيسمّوه («9 بالليل»)،
 *    وفيه: يوم المستلزمات (أربع وسبت)، تذكير المديونيات، تقرير اليوم/الأسبوع/الشهر.
 *  - **12:00** = متابعات النهاردة. الصفحة كانت بتبعتهم 00:02 وهو نايم؛ التطبيق
 *    بيبعته 12:00 لأنه وقت صحيانه المعتاد، فالتنبيه يلاقيه صاحي.
 *
 * ونصوص الإشعارات هنا **مافيهاش اسم مريض ولا مبلغ** (SPEC 12.3، ك9): المديونيات
 * عدد بس، والمستلزمات أصناف (مش مرضى)، والتقارير أرقام مجمّعة. الأسماء والمبالغ
 * بتروح لسطور [details] اللي بتتسجل في السجل المحلي ورا القفل.
 */
object Reminders {

    const val MORNING_HOUR = 12

    /**
     * **المتابعات 00:02، مش 12 الظهر** (قرار الدكتور ٣٠/١٢: «اه ظبطهم» على الرسالة اللي
     * بتقول إنها مجدولة ١٢ الظهر). الصفحة القديمة كانت بتبعت متابعات اليوم بعد نص الليل،
     * وهو عايز نفس الشيء. الرقمين دول للمتابعات بس — الصبح (١٢) والمسائي (٢١) زي ما هما.
     */
    const val FOLLOWUP_HOUR = 0
    const val FOLLOWUP_MINUTE = 2
    const val EVENING_HOUR = 21
    /**
     * منتصف الليل: تقرير اليوم. قراره ٢٩/١٢: «التقرير اليومي بيتبعت الساعة ١٢ مش دلوقتي»
     * و«نفس الوقت في إشعار التطبيق». العيادة بتقفل ١٢، فالتقرير بيحكي عن اليوم اللي
     * خلص — مش عن اليوم الجديد اللي لسه مبدأش.
     */
    const val REPORT_HOUR = 0
    private const val NAMES_SHOWN = 4

    /** علامات تذكير الدين: 7 ثم 15 ثم 30، وبعد كده كل 15 يوم (زي التطبيق القديم). */
    fun debtMark(days: Long): Long {
        val d = if (days < 0L) 0L else days
        return when {
            d < 7L -> 0L
            d < 15L -> 7L
            d < 30L -> 15L
            else -> 30L + 15L * ((d - 30L) / 15L)
        }
    }

    /**
     * صنف محتاج يتطلب. القاعدة واحدة للشارة والتذكير:
     *  - «اتطلب» (`ordered`) → خلاص، مش محتاج.
     *  - «مطلوب» (`need`) → محتاج. وده افتراضي الصفحة لأي صنف من غير `status`.
     *  - تحت الحد الأدنى اللي **التطبيق** حدده (`minQty > 0` والكمية ≤ الحد) → محتاج،
     *    حتى لو حالته «وصل»: الصفحة مالهاش `minQty` خالص، والحد الأدنى حاجة التطبيق
     *    اللي بتقول «الكمية نزلت تاني، اطلبه».
     */
    fun supplyNeeded(s: Supply): Boolean {
        // «اتطلب» خلاص → مش محتاج. غير كده: «مطلوب» (زي الصفحة)، أو تحت الحد الأدنى
        // اللي التطبيق حدده — وده بيفضل شغال حتى لو الصفحة كاتبة «وصل»، لأن الحد الأدنى
        // حاجة التطبيق اللي بتقول «الكمية نزلت، اطلبه تاني».
        if (s.status == "ordered") return false
        if (s.status == "need") return true
        return s.minQty > 0 && s.low
    }

    /**
     * حالة الصنف زي ما الصفحة بتقراها: من غير `status` = «مطلوب» (`(it.status || 'need')`)،
     * و`pending` كانت حالة اخترعها التطبيق وماحدش بيكتبها — بتتقري «مطلوب» زي الصفحة.
     */
    fun supplyStatusOf(raw: String): String = when (raw.trim()) {
        "", "pending", "need" -> "need"
        else -> raw.trim()
    }

    fun isSuppliesDay(day: DayOfWeek): Boolean =
        day == DayOfWeek.WEDNESDAY || day == DayOfWeek.SATURDAY

    /**
     * النهاردة يوم طلب والوقت عدّى ٩ بالليل — نفس `supplyDueNow` في الصفحة (app.js:4398).
     * الشاشة بتقراها لكارت «النهاردة يوم طلب المستلزمات»، والقايمة بتقراها للشارة،
     * فالشرط واحد في مكان واحد.
     */
    fun suppliesDayNow(now: ZonedDateTime = ZonedDateTime.now()): Boolean =
        isSuppliesDay(now.dayOfWeek) && now.hour >= EVENING_HOUR

    /**
     * تذكير الصبح: متابعات النهاردة — **إشعار لكل واحد باسمه** (طلبه ٣٠/١٢:
     * «المتابعات كل شخص اشعار»).
     *
     * قبل كده كان إشعار واحد مجمّع («٣ متابعة: منى، أحمد…») والمفتاح يوم واحد،
     * فالتفاصيل كانت بتتكدس في سطر واحد. دلوقتي كل متابعة ليها إشعارها ومفتاحها،
     * والمفتاح فيه معرّف المتابعة فإعادة الجولة ما بتكررش الإشعار. مفيش متابعات =
     * مفيش إشعار، وعنوان الإشعار فيه اسم صاحبها زي باقي نصوص التطبيق.
     */
    fun morning(now: ZonedDateTime, followUps: List<DueFollowUp>): List<Reminder> {
        // **الشرط بقى ميعاد المتابعات (00:02) مش 12 الظهر.** و«بعد الميعاد» مش «عند
        // الميعاد»: لو التطبيق اتفتح الساعة ١٠ الصبح ومتابعات النهاردة ماتبعتتش، الجولة
        // بتبعتهم — الـcatch-up بيمشي على المفتاح (`fu-<التاريخ>:<المعرّف>`) مش على الساعة،
        // فمفيش إشعار بيتكرر.
        val slot = now.toLocalDate().atTime(FOLLOWUP_HOUR, FOLLOWUP_MINUTE).atZone(now.zone)
        if (now.isBefore(slot) || followUps.isEmpty()) return emptyList()
        val today = now.toLocalDate()
        return followUps.map { f ->
            val name = f.name.ifBlank { "من غير اسم" }
            Reminder(
                key = "fu-" + today + ":" + f.id,
                title = "متابعة — " + name,
                body = f.line.ifBlank { "متابعة مستحقة النهاردة" },
                route = "home",
                details = listOf(name to f.line)
            )
        }
    }

    /** تذكيرات 9 بالليل. */
    fun evening(
        now: ZonedDateTime,
        supplies: List<String>,
        overdue: List<OverduePatient>,
        accountsAllowed: Boolean,
        week: PeriodNumbers?,
        month: PeriodNumbers?,
        year: PeriodNumbers? = null
    ): List<Reminder> {
        if (now.hour < EVENING_HOUR) return emptyList()
        val today = now.toLocalDate()
        val out = mutableListOf<Reminder>()
        if (isSuppliesDay(now.dayOfWeek)) out.add(suppliesReminder(today, supplies))
        // **الفلوس تخص اللي مسموح له بالفلوس.** التلات تذكيرات اللي تحت كلهم أرقام: تقرير
        // اليوم فيه المحصّل، والأسبوع والشهر فيهم الإجماليات والصافي. الحارس كان على
        // المديونية بس، فمساعد مفتاحه «الحسابات» مقفول كان بيوصله الساعة ٩ بالليل
        // «محصّل النهاردة 1,250 ج.م» — رقم مالوش شغل عنده أصلاً.
        if (accountsAllowed) {
            debtsReminder(overdue)?.let { out.add(it) }
            // **تقرير اليوم مش هنا.** مكانه [night] الساعة ٠٠:٠٠؛ اللي فضل هنا الأسبوع
            // والشهر والسنة زي ما هم ٩ بالليل.
            if (week != null && now.dayOfWeek == DayOfWeek.SATURDAY) out.add(weekReminder(week))
            // الشرط بقى «الشهر جاهز» مش «النهاردة يوم ١»: الـworker هو اللي بيقرر
            // نافذة التقاط التقرير لو الجولة اللي على أول الشهر فاتت.
            if (month != null) out.add(monthReminder(month))
            // التقرير السنوي زي الشهري بالحرف (طلبه 28/12 23:32): أول يوم في السنة.
            if (year != null) out.add(yearReminder(year))
        }
        return out
    }

    /**
     * تقرير اليوم — **منتصف الليل**، مش ٩ بالليل.
     *
     * [reportDay] هو اليوم اللي خلص: الساعة ٠٠:٠٠ يوم ٣٠، التقرير عن ٢٩. الحساب في
     * [ReminderWorker] لأن الدالة دي نضيفة من غير ساعة حقيقية.
     *
     * والمفتاح `"day-" + reportDay` زي ما هو، فلو WorkManager اتأخر (Doze) وشاف
     * التقرير مرتين، [ReminderLog] بيمنع التكرار.
     */
    fun night(accountsAllowed: Boolean, reportDay: LocalDate, day: DayNumbers?): List<Reminder> {
        if (!accountsAllowed || day == null) return emptyList()
        return listOf(dayReminder(reportDay, day))
    }

    private fun suppliesReminder(today: LocalDate, supplies: List<String>): Reminder {
        val body = if (supplies.isEmpty()) {
            "مفيش نواقص مسجلة — افتح المستلزمات وأضف اللي محتاجه"
        } else {
            val shown = supplies.take(NAMES_SHOWN).joinToString("، ")
            val more = if (supplies.size > NAMES_SHOWN) " وكمان " + (supplies.size - NAMES_SHOWN) + " تاني" else ""
            supplies.size.toString() + " صنف ناقص: " + shown + more
        }
        return Reminder("sup-" + today, "النهاردة يوم المستلزمات", body, "supplies")
    }

    private fun debtsReminder(overdue: List<OverduePatient>): Reminder? {
        val due = overdue.filter { debtMark(it.days) > 0L }
        if (due.isEmpty()) return null
        // المفتاح بيتغيّر بس لما مجموعة المستحقين أو علامة التأخير تتغيّر — مش كل يوم.
        val key = "debt-" + due
            .map { it.id + ":" + debtMark(it.days) + ":" + (it.lastActivity ?: "") }
            .sorted()
            .joinToString("|")
        // **«مديونية — الاسم / المبلغ · متأخر N يوم»** (طلبه 28/12 23:34). مريض
        // واحد: اسمه في العنوان وسطر واحد تحته. أكتر من واحد: سطر لكل واحد (أول
        // [NAMES_SHOWN])، والباقي بيتعدّ — وإشعار واحد بمفتاح ثابت، مش إشعار لكل
        // مريض، عشان الساعة 9 بالليل ماتبقاش 30 إشعار.
        val shown = due.take(NAMES_SHOWN)
        val more = if (due.size > NAMES_SHOWN) "وكمان " + (due.size - NAMES_SHOWN) + " تاني" else ""
        val title = if (due.size == 1) {
            "مديونية — " + due[0].name
        } else {
            "مديونية — " + Ar.count(due.size, "", "مريض واحد", "مريضين", "مرضى", "مريض")
        }
        val body = if (due.size == 1) {
            due[0].owed + " · " + Ar.overdueByDays(due[0].days.toInt())
        } else {
            (shown.map { it.name + " · " + it.owed + " · " + Ar.overdueByDays(it.days.toInt()) } +
                listOfNotNull(more.ifBlank { null })).joinToString("\n")
        }
        return Reminder(
            key = key,
            title = title,
            body = body,
            route = "accounts",
            details = due.map { it.name to (it.owed + " · " + Ar.overdueByDays(it.days.toInt())) }
        )
    }

    private fun dayReminder(today: LocalDate, day: DayNumbers): Reminder = Reminder(
        key = "day-" + today,
        // التاريخ بأرقام في العنوان (طلبه ٢٩/١٢): الساعة ٠٠:٠٠ «النهاردة» غلط — الإشعار
        // بيوصل بعد ما اليوم اللي بيحكي عنه خلص.
        title = "تقرير اليوم · " + Fmt.date(today),
        body = "محصّل " + Fmt.date(today) + " " + day.collected + " · حجوزات " + day.bookings +
            " · مستنيين الدكتور " + day.waiting,
        route = "reports"
    )

    private fun weekReminder(week: PeriodNumbers): Reminder = Reminder(
        key = "week-" + week.to,
        title = "تقرير الأسبوع",
        body = "من " + Fmt.date(week.from) + " لـ " + Fmt.date(week.to) + ": محصّل " +
            week.collected + " · مصروفات " + week.spent + " · الصافي " + week.net,
        route = "reports"
    )

    private fun yearReminder(year: PeriodNumbers): Reminder = Reminder(
        key = "year-" + year.from.year,
        title = "تقرير السنة",
        body = "من " + Fmt.date(year.from) + " لـ " + Fmt.date(year.to) + ": محصّل " +
            year.collected + " · مصروفات " + year.spent + " · الصافي " + year.net,
        route = "reports"
    )

    private fun monthReminder(month: PeriodNumbers): Reminder = Reminder(
        key = "month-" + month.from.year + "-" + month.from.monthValue,
        title = "تقرير الشهر",
        body = "من " + Fmt.date(month.from) + " لـ " + Fmt.date(month.to) + ": محصّل " +
            month.collected + " · مصروفات " + month.spent + " · الصافي " + month.net,
        route = "reports"
    )
}

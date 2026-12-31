package com.drbadr.myclinic

import com.drbadr.myclinic.core.DayNumbers
import com.drbadr.myclinic.core.DueFollowUp
import com.drbadr.myclinic.core.EventDetails
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.NotifyText
import com.drbadr.myclinic.core.OverduePatient
import com.drbadr.myclinic.core.PeriodNumbers
import com.drbadr.myclinic.core.Reminders
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Supply
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * قرار التذكيرات ونصوص الإشعارات — من غير أندرويد ومن غير شبكة.
 *
 * اللي بيتفحص هنا هو الحاجات اللي بتتقال على شاشة مقفولة: مين بياخد إشعار، إمتى،
 * ونصه فيه إيه. أي اسم مريض أو مبلغ بيدخل نص إشعار = فشل هنا، مش بعد ما يوصل موبايله.
 */
class RemindersTest {

    private val cairo: ZoneId = ZoneId.of("Africa/Cairo")

    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int = 0): ZonedDateTime =
        LocalDateTime.of(y, m, d, h, min).atZone(cairo)

    // 24/12/2026 خميس · 23/12 أربع · 26/12 سبت
    private val wednesday = at(2026, 12, 23, 21)
    private val thursday = at(2026, 12, 24, 21)
    private val saturday = at(2026, 12, 26, 21)

    private fun patient(name: String, owed: String, days: Long, last: LocalDate? = null) =
        OverduePatient(id = "p-" + name, name = name, owed = owed, days = days, lastActivity = last)

    private fun day() = DayNumbers(collected = "1,250 ج.م", bookings = 8, waiting = 2)

    // ---------- علامات التأخير ----------

    @Test
    fun debtMark_follows_7_15_30_then_every_15() {
        assertEquals(0L, Reminders.debtMark(0))
        assertEquals(0L, Reminders.debtMark(6))
        assertEquals(7L, Reminders.debtMark(7))
        assertEquals(7L, Reminders.debtMark(14))
        assertEquals(15L, Reminders.debtMark(15))
        assertEquals(15L, Reminders.debtMark(29))
        assertEquals(30L, Reminders.debtMark(30))
        assertEquals(30L, Reminders.debtMark(44))
        assertEquals(45L, Reminders.debtMark(45))
        assertEquals(60L, Reminders.debtMark(60))
    }

    // ---------- المستلزمات ----------

    /**
     * القاعدة: الحالة «need» = مطلوب، أو تحت الحد الأدنى اللي **التطبيق** حدده.
     *
     * الاختبار ده كان بيعتمد على إن الحالة الافتراضية «مش مطلوب» — والافتراضي بقى «need»
     * بقصد (الصفحة بتقرا الصنف من غير `status` على إنه مطلوب، `Model.kt:216-223`).
     * فالحالتين اللي بيقيسوا فرع `minQty > 0 && low` لازم يدّوا حالة **مش** «need»،
     * وإلا الاختبار يبقى بيعيد الافتراضي بدل ما يقيس الفرع.
     */
    @Test
    fun supply_needed_covers_both_statuses() {
        assertTrue(Reminders.supplyNeeded(Supply("s1", "مؤقت", 1, 2)))
        assertFalse(Reminders.supplyNeeded(Supply("s2", "مؤقت", 1, 2, status = "ordered")))
        assertTrue(Reminders.supplyNeeded(Supply("s3", "كولجن", 10, 2, status = "need")))
        // تحت الحد ومحدد: مطلوب — والفرق هنا إن الحالة مش «need».
        assertTrue(Reminders.supplyNeeded(Supply("s4", "كولجن", 1, 2, status = "stocked")))
        // فوق الحد: مش مطلوب، وده اللي بيمنع الشارة من إنها تنور على كل صنف.
        assertFalse(Reminders.supplyNeeded(Supply("s5", "كولجن", 10, 2, status = "stocked")))
        // ومفيش حد أدنى محدد (صنف جاي من الصفحة): الحالة وحدها هي اللي بتحكم.
        assertFalse(Reminders.supplyNeeded(Supply("s6", "كولجن", 1, 0, status = "stocked")))
    }

    /**
     * «وصل» مش نهاية الحكاية: لو الكمية نزلت تحت الحد الأدنى اللي الدكتور حدده،
     * الصنف محتاج يتطلب تاني. قبل كده `status != "arrived"` كان بيمنع الحكم ده
     * نهائيًا — يعني الحد الأدنى كان ميّت بالظبط للأصناف اللي اتعمل عشانها.
     */
    @Test
    fun anArrivedItemBelowItsMinimumIsNeededAgain() {
        assertTrue(
            "وصل وتحت الحد: لازم يتطلب تاني",
            Reminders.supplyNeeded(Supply("s7", "كولجن", 1, 2, status = "arrived"))
        )
        assertFalse(
            "وصل وفوق الحد: مش محتاج",
            Reminders.supplyNeeded(Supply("s8", "كولجن", 10, 2, status = "arrived"))
        )
        assertFalse(
            "«اتطلب» بيقفل الحكاية حتى لو تحت الحد",
            Reminders.supplyNeeded(Supply("s9", "كولجن", 1, 2, status = "ordered"))
        )
    }

    @Test
    fun supplies_day_is_wednesday_and_saturday() {
        assertTrue(Reminders.isSuppliesDay(wednesday.dayOfWeek))
        assertTrue(Reminders.isSuppliesDay(saturday.dayOfWeek))
        assertFalse(Reminders.isSuppliesDay(thursday.dayOfWeek))
    }

    // ---------- الصبح: المتابعات ----------

    /**
     * المتابعات بقى ميعادها **00:02** مش 12 الظهر (طلبه ٣٠/١٢ ٠٥:٤٣: «المتابعات تتنقل
     * لجدول 00:02»)، والشرط «بعد الميعاد» عشان الـcatch-up: التطبيق اللي بيتفتح ١٠
     * الصبح ولسه مابعتش متابعات النهاردة بيبعتها، والمفتاح هو اللي يمنع التكرار.
     */
    @Test
    fun follow_ups_fire_after_their_own_slot() {
        val list = listOf(due("f1", "منى"))
        assertTrue(Reminders.morning(at(2026, 12, 24, 0, 1), list).isEmpty())
        val sent = Reminders.morning(at(2026, 12, 24, 0, 2), list)
        assertEquals(1, sent.size)
        assertEquals("متابعة — منى", sent[0].title)
        assertEquals("مستحقة 24/12/2026", sent[0].body)
        assertEquals("منى", sent[0].details[0].first)
        // والـcatch-up: نفس اليوم بعد الضهر لسه بيبعت اللي مابعتش.
        assertEquals(1, Reminders.morning(at(2026, 12, 24, 10), list).size)
    }

    /** «المتابعات كل شخص اشعار» — إشعار لكل متابعة باسمها ومفتاحها، مش إشعار مجمّع. */
    @Test
    fun every_follow_up_gets_its_own_notification() {
        val sent = Reminders.morning(
            at(2026, 12, 24, 12),
            listOf(due("f1", "منى"), due("f2", "أحمد"), due("f3", "سارة"))
        )
        assertEquals(3, sent.size)
        assertEquals(listOf("متابعة — منى", "متابعة — أحمد", "متابعة — سارة"), sent.map { it.title })
        assertEquals("كل إشعار ليه مفتاحه: " + sent.map { it.key }, 3, sent.map { it.key }.toSet().size)
        for (r in sent) {
            assertFalse("إشعار فيه اسم حد تاني: " + r.body, r.body.contains("،"))
            assertEquals(1, r.details.size)
        }
    }

    @Test
    fun the_same_follow_up_on_the_same_day_keeps_one_key() {
        val first = Reminders.morning(at(2026, 12, 24, 0, 2), listOf(due("f1", "منى")))
        val later = Reminders.morning(at(2026, 12, 24, 15), listOf(due("f1", "منى")))
        assertEquals(first[0].key, later[0].key)
        assertTrue("المفتاح فيه التاريخ والمعرّف: " + first[0].key, first[0].key == "fu-2026-12-24:f1")
    }

    @Test
    fun a_follow_up_without_a_name_still_reads() {
        val sent = Reminders.morning(at(2026, 12, 24, 12), listOf(due("f9", "")))
        assertEquals("متابعة — من غير اسم", sent[0].title)
        assertTrue(sent[0].body.isNotBlank())
    }

    private fun due(id: String, name: String, line: String = "مستحقة 24/12/2026") =
        DueFollowUp(id = id, name = name, line = line)

    @Test
    fun no_follow_ups_no_notification() {
        assertTrue(Reminders.morning(at(2026, 12, 24, 12), emptyList()).isEmpty())
    }

    // ---------- 9 بالليل ----------

    @Test
    fun nothing_before_nine() {
        assertTrue(
            Reminders.evening(
                wednesday.withHour(20).withMinute(59), listOf("مؤقت"), emptyList(), true, null, null
            ).isEmpty()
        )
    }

    @Test
    fun supplies_evening_names_the_items_and_counts_the_rest() {
        val items = listOf("مؤقت", "كولجن", "دين فيل", "بيبر بوينت", "جوانتي", "سرنجة")
        val due = Reminders.evening(wednesday, items, emptyList(), false, null, null)
        assertEquals(1, due.size)
        val body = due[0].body
        assertTrue(body.contains("6 صنف ناقص"))
        assertTrue(body.contains("مؤقت"))
        assertTrue(body.contains("وكمان 2 تاني"))
        assertEquals("sup-2026-12-23", due[0].key)
    }

    @Test
    fun supplies_evening_on_an_ordinary_day_is_silent() {
        val due = Reminders.evening(thursday, listOf("مؤقت"), emptyList(), false, null, null)
        assertTrue(due.none { it.route == "supplies" })
    }

    /**
     * **بقى بالاسم والمبلغ** (قراره 28/12 23:34: «مديونية ← الاسم + المبلغ + كام يوم»).
     * قبل كده كان «عندك N مريض متأخر — افتح الحسابات» والأسماء في السجل بس؛ والقرار ده
     * هو نفسه اللي خلّى فحص S12 يسمح بالاسم والمبلغ في نص الإشعار.
     *
     * اللي لسه ممنوع ومايتغيّرش: **رقم موبايل** في نص الإشعار.
     */
    @Test
    fun debts_notification_names_them_with_the_amount_and_the_days() {
        val overdue = listOf(patient("منى", "400 ج.م", 8), patient("أحمد", "250 ج.م", 40))
        val due = Reminders.evening(thursday, emptyList(), overdue, true, null, null)
        val debt = due.first { it.title.startsWith("مديونية") }
        // «مديونية — الاسم / المبلغ · متأخر N يوم» (قراره 28/12 23:34).
        assertEquals("مديونية — مريضين", debt.title)
        assertEquals("منى · 400 ج.م · متأخر 8 أيام\nأحمد · 250 ج.م · متأخر 40 يوم", debt.body)
        assertFalse("مفيش رقم موبايل: " + debt.body, debt.body.contains("010"))
        assertFalse("مفيش سطر بيوعد بتفاصيل: " + debt.body, debt.body.contains("افتح"))
        assertEquals(2, debt.details.size)
    }

    @Test
    fun a_single_debtor_is_named_in_the_title() {
        val due = Reminders.evening(thursday, emptyList(), listOf(patient("منى", "400 ج.م", 8)), true, null, null)
        val debt = due.first { it.title.startsWith("مديونية") }
        assertEquals("مديونية — منى", debt.title)
        assertEquals("400 ج.م · متأخر 8 أيام", debt.body)
    }

    /** الأسماء بتتقص على أربعة والباقي بيتعدّ — الإشعار مايبقاش أطول من الشاشة. */
    @Test
    fun debts_notification_names_four_and_counts_the_rest() {
        val overdue = (1..6).map { patient("م$it", "100 ج.م", 8) }
        val due = Reminders.evening(thursday, emptyList(), overdue, true, null, null)
        val debt = due.first { it.title.startsWith("مديونية") }
        assertEquals("مديونية — 6 مرضى", debt.title)
        assertEquals(
            "م1 · 100 ج.م · متأخر 8 أيام\nم2 · 100 ج.م · متأخر 8 أيام\n" +
                "م3 · 100 ج.م · متأخر 8 أيام\nم4 · 100 ج.م · متأخر 8 أيام\nوكمان 2 تاني",
            debt.body
        )
        assertEquals(6, debt.details.size)
    }

    @Test
    fun debts_below_the_mark_are_not_reminded() {
        val overdue = listOf(patient("منى", "400 ج.م", 6))
        val due = Reminders.evening(thursday, emptyList(), overdue, true, null, null)
        assertTrue(due.none { it.title.startsWith("مديونية") })
    }

    @Test
    fun debts_are_not_reminded_without_accounts_permission() {
        val overdue = listOf(patient("منى", "400 ج.م", 8))
        val due = Reminders.evening(thursday, emptyList(), overdue, false, null, null)
        assertTrue(due.none { it.title.startsWith("مديونية") })
    }

    @Test
    fun debt_key_is_stable_inside_one_mark_and_changes_with_it() {
        val a = Reminders.evening(thursday, emptyList(), listOf(patient("منى", "400 ج.م", 8)), true, null, null)
        val b = Reminders.evening(thursday.plusDays(1), emptyList(), listOf(patient("منى", "400 ج.م", 9)), true, null, null)
        val c = Reminders.evening(thursday, emptyList(), listOf(patient("منى", "400 ج.م", 16)), true, null, null)
        val keyA = a.first { it.title.startsWith("مديونية") }.key
        assertEquals(keyA, b.first { it.title.startsWith("مديونية") }.key)
        assertFalse(keyA == c.first { it.title.startsWith("مديونية") }.key)
    }

    /**
     * **الاتجاه التاني، وهو اللي كان ناقص:** مساعد من غير «الحسابات» مايوصلهوش ولا رقم.
     *
     * التستات اللي فوق بتقيس **نص** التقرير، وهي بتتنادى بـ`accountsAllowed=true` لأن
     * ده اللي بتوصفه. ده ساب الحالة الممنوعة من غير أي فحص: قبل الإصلاح كانت التلات
     * تقارير (اليوم/الأسبوع/الشهر) بتتبني **بعد** شرط الحسابات من غير ما تسأله، فمساعد
     * مالوش «الحسابات» كان بيوصله الساعة ٩ «محصّل النهاردة 1,250 ج.م».
     *
     * التست ده بيسأل السؤالين في نفس الوقت: الممنوع **مش موجود خالص** (مش مخفي ورا
     * صفر)، والمسموح **لسه موجود** — عشان لو حد قفل الحاجة على الكل مايعدّيش.
     */
    @Test
    fun withoutAccounts_noMoneyReminderIsBuiltAtAll() {
        val money = listOf("مديونية", "تقرير اليوم", "تقرير الأسبوع", "تقرير الشهر")
        val week = PeriodNumbers(
            LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 26),
            "9,000 ج.م", "2,000 ج.م", "7,000 ج.م"
        )
        val month = PeriodNumbers(
            LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
            "40,000 ج.م", "9,000 ج.م", "31,000 ج.م"
        )
        val owed = listOf(patient("منى", "400 ج.م", 8))
        val denied = mapOf(
            "خميس بمديونية ويوم" to (Reminders.evening(thursday, emptyList(), owed, false, null, null) +
                Reminders.night(false, thursday.toLocalDate(), day())),
            "سبت بأسبوع" to Reminders.evening(saturday, emptyList(), emptyList(), false, week, null),
            "أول الشهر بشهر" to Reminders.evening(at(2027, 1, 1, 21), emptyList(), emptyList(), false, null, month)
        )
        for ((what, out) in denied) {
            val found = out.map { it.title }.filter { t -> money.any { t.startsWith(it) } }
            assertTrue("$what: من غير «الحسابات» وصل $found", found.isEmpty())
            val withAmount = out.filter { it.body.contains("ج.م") }
            assertTrue(
                "$what: إشعار لمستخدم ممنوع فيه مبلغ: " + withAmount.joinToString { it.title + "=" + it.body },
                withAmount.isEmpty()
            )
        }
        // والاتجاه التاني في نفس التست: نفس المدخلات بالسماح بترجّع الاتنين
        val allowed = Reminders.evening(thursday, emptyList(), owed, true, null, null) +
            Reminders.night(true, thursday.toLocalDate(), day())
        // تقرير اليوم بقى عنوانه فيه التاريخ (٢٩/١٢)، فالمقارنة على البادئة.
        val allowedTitles = allowed.map { it.title }.filter { t -> money.any { t.startsWith(it) } }
        assertEquals(2, allowedTitles.size)
        assertTrue(allowedTitles.any { it == "مديونية — منى" })
        assertTrue(allowedTitles.any { it.startsWith("تقرير اليوم") })
    }

    /**
     * تقرير اليوم بقى **منتصف الليل** (قراره ٢٩/١٢)، والتاريخ بأرقام في العنوان.
     *
     * «محصّل النهاردة» كانت غلط: الإشعار بيوصل ٠٠:٠٠ يوم ٣٠ وهو بيحكي عن ٢٩. فالعنوان
     * بقى «تقرير اليوم · 24/12/2026» والجسم بيسمّي نفس اليوم. المفتاح زي ما هو
     * (`day-2026-12-24`) عشان التكرار يتفلتر لو WorkManager اتأخر.
     */
    @Test
    fun daily_report_is_numbers_only() {
        val reportDay = LocalDate.of(2026, 12, 24)
        val due = Reminders.night(true, reportDay, day())
        val report = due.first { it.title.startsWith("تقرير اليوم") }
        assertEquals("تقرير اليوم · " + com.drbadr.myclinic.core.Fmt.date(reportDay), report.title)
        assertEquals(
            "محصّل " + com.drbadr.myclinic.core.Fmt.date(reportDay) +
                " 1,250 ج.م · حجوزات 8 · مستنيين الدكتور 2",
            report.body
        )
        assertEquals("day-2026-12-24", report.key)
        assertTrue(report.details.isEmpty())
    }

    /** المستلزمات والمديونيات **مايتلمسوش**: لسه ٩ بالليل، ومش جزء من تقرير الليل. */
    @Test
    fun the_night_reminder_is_the_daily_report_only() {
        val out = Reminders.night(true, LocalDate.of(2026, 12, 24), day())
        assertEquals(1, out.size)
        assertTrue(out.none { it.route == "supplies" })
        assertTrue(out.none { it.title.startsWith("مديونية") })
        // ومن غير «الحسابات» مفيش تقرير خالص (زي ما كان).
        assertTrue(Reminders.night(false, LocalDate.of(2026, 12, 24), day()).isEmpty())
    }

    /** ٩ بالليل بقى مستلزمات ومديونيات بس — تقرير اليوم مش في الجولة دي خلاص. */
    @Test
    fun the_evening_bundle_has_no_daily_report_any_more() {
        // الأربع = يوم المستلزمات؛ على الخميس مفيش مستلزمات أصلاً فالفحص التاني مالوش معنى.
        val out = Reminders.evening(wednesday, listOf("مؤقت"), emptyList(), true, null, null)
        assertTrue(
            "تقرير اليوم لسه بيطلع ٩ بالليل: " + out.map { it.title },
            out.none { it.title.startsWith("تقرير اليوم") }
        )
        // والمستلزمات لسه في مكانها.
        assertTrue(out.any { it.route == "supplies" })
    }

    @Test
    fun weekly_report_only_on_saturday_and_the_month_is_whatever_the_worker_asks_for() {
        val week = PeriodNumbers(
            LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 26),
            "9,000 ج.م", "2,000 ج.م", "7,000 ج.م"
        )
        assertTrue(Reminders.evening(thursday, emptyList(), emptyList(), true, week, null)
            .none { it.title == "تقرير الأسبوع" })
        assertTrue(Reminders.evening(saturday, emptyList(), emptyList(), true, week, null)
            .any { it.title == "تقرير الأسبوع" })

        val month = PeriodNumbers(
            LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
            "40,000 ج.م", "9,000 ج.م", "31,000 ج.م"
        )
        // **القاعدة اتغيّرت ٣١/١٢ (بلاغ المدقق، وأمر الدكتور):** تقرير الشهر والسنة
        // مابقوش مربوطين بيوم جوه `Reminders.evening` — الـworker هو اللي بيقرر النافذة
        // (يوم ١، أو أول ٣ أيام والمفتاح لسه مفتوح) عشان التقرير مايتفوتش لو جولة
        // الـWorkManager وصلت قبل ٢١:٠٠. فـ`evening` بيبعت اللي جاله، ومابيخترعش.
        assertTrue("الشهر جاي ومش بيتبعت",
            Reminders.evening(thursday, emptyList(), emptyList(), true, null, month)
                .any { it.title == "تقرير الشهر" })
        assertTrue("مفيش شهر جاي وفيه تقرير شهر",
            Reminders.evening(thursday, emptyList(), emptyList(), true, null, null)
                .none { it.title == "تقرير الشهر" })
        assertTrue("السنة جاية ومش بتبعت",
            Reminders.evening(at(2027, 1, 2, 21), emptyList(), emptyList(), true, null, null, month)
                .any { it.title == "تقرير السنة" })
    }

    /**
     * الصافي في تذكير الأسبوع/الشهر: بالكلام مش بإشارة سالب.
     * قبل كده `Fmt.money` كان بياخد abs، فتذكير شهر خسران كان بيقول «الصافي 800 ج.م»
     * — رقم غلط مش رقم بإشارة. والكلمة هي اللي بتحمل المعنى.
     */
    @Test
    fun a_loss_reaches_the_reminder_as_عجز_not_as_a_bare_number() {
        val week = PeriodNumbers(
            LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 26),
            "2,000 ج.م", "2,800 ج.م", Money.netText(-80000L)
        )
        val body = Reminders.evening(saturday, emptyList(), emptyList(), true, week, null)
            .first { it.title == "تقرير الأسبوع" }.body
        assertTrue(body, body.contains("عجز 800 ج.م"))
        assertFalse("ممنوع إشارة سالب في نص بيتشبع: $body", body.contains("-") || body.contains("−"))
    }

    @Test
    fun net_text_speaks_the_three_cases() {
        assertEquals("متصفّي", Money.netText(0L))
        assertEquals("زيادة 7,000 ج.م", Money.netText(700000L))
        assertEquals("عجز 800 ج.م", Money.netText(-80000L))
    }

    // ---------- نصوص الإشعارات ----------

    @Test
    fun event_text_carries_the_recorder_and_nothing_else() {
        val booking = NotifyText.forKind(NotifyText.KIND_BOOKING, "منى")
        assertEquals("حجز جديد", booking.first)
        assertTrue(booking.second.contains("منى"))
        assertFalse(booking.second.contains("ج.م"))

        val payment = NotifyText.forKind(NotifyText.KIND_PAYMENT, "أحمد")
        assertEquals("دفعة جديدة", payment.first)
        assertTrue(payment.second.startsWith("سجّلها: أحمد"))

        // النص العام اتشال بقراره 28/12: مفيش «افتح التطبيق للتفاصيل» في أي مسار.
        val anonymous = NotifyText.forKind(NotifyText.KIND_PAYMENT, "")
        assertEquals("سجّله: حد تاني", anonymous.second)
    }

    @Test
    fun payment_log_gives_the_doctor_details_and_the_assistant_name_and_amount() {
        val doctor = EventDetails.payment(true, "منى", "400 ج.م", "كاش", "أحمد")
        assertTrue(doctor.second.contains("كاش"))
        assertTrue(doctor.second.contains("سجّلها أحمد"))

        val assistant = EventDetails.payment(false, "منى", "400 ج.م", "كاش", "أحمد")
        assertEquals("دفعة جديدة — منى", assistant.first)
        // المساعد مابيشوفش مبلغ ولا طريقة — لا في إشعار ولا في السجل (`8da4775`).
        // التوقع القديم هنا كان `assertEquals("400 ج.م", assistant.second)`، يعني كان
        // بيثبّت التسريب نفسه كسلوك مطلوب ويحوّل إصلاحه لأحمر.
        assertFalse(assistant.second.contains("ج.م"))
        assertFalse(assistant.second.contains("كاش"))
        assertEquals("سجّلها أحمد", assistant.second)
    }

    @Test
    fun booking_log_names_the_patient_the_day_and_the_recorder() {
        val line = EventDetails.booking(true, "منى", "24/12/2026", "10:30", "حشو", "أحمد")
        assertEquals("حجز جديد — منى", line.first)
        assertTrue(line.second.contains("24/12/2026"))
        assertTrue(line.second.contains("10:30"))
        assertTrue(line.second.contains("حشو"))
        assertTrue(line.second.contains("سجّله أحمد"))
    }
}

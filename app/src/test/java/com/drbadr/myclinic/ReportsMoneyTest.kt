package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * أرقام التقارير الجديدة في `Money` — مرضى الفترة، الشارت اليومي، جدول الشهور،
 * عدد الحركات، وجدول المرضى. على مستودع في الذاكرة، من غير Firebase ولا شاشة.
 *
 * اللي بيتقاس هنا هو SPEC 5.7 و4.10 وM9: مين بيتعدّ، وإمتى الرقم يبقى «صفر» وإمتى
 * «مفيش بيانات»، والشارت بيقف عند 63 يوم، والشهور آخرهم الشهر الحالي.
 */
class ReportsMoneyTest {

    private class MemRepo : ClinicRepo {
        val patients = mutableListOf<Patient>()
        val visits = mutableListOf<Visit>()
        val payments = mutableListOf<Payment>()
        val discounts = mutableListOf<Discount>()
        val followUps = mutableListOf<FollowUp>()
        val expenses = mutableListOf<Expense>()
        val bookings = mutableListOf<Booking>()

        override fun patients(): List<Patient> = patients.toList()
        override fun patient(id: String): Patient? = patients.firstOrNull { it.id == id }
        override fun bookingsOn(date: LocalDate) = bookings.filter { it.date == date }
        override fun followUps(): List<FollowUp> = followUps.toList()
        override fun visitsOf(patientId: String) = visits.filter { it.patientId == patientId }
        override fun paymentsOf(patientId: String) = payments.filter { it.patientId == patientId }
        override fun services() = emptyList<com.drbadr.myclinic.core.Service>()
        override fun expenses() = expenses.toList()
        override fun supplies() = emptyList<com.drbadr.myclinic.core.Supply>()
        override fun prescriptions() = emptyList<com.drbadr.myclinic.core.Prescription>()
        override fun discountsOf(patientId: String) =
            discounts.filter { it.patientId == patientId }.sortedWith(compareBy({ it.date }, { it.createdAt }))
        override fun balance(patientId: String): Double =
            visits.filter { it.patientId == patientId }.sumOf { it.total } -
                payments.filter { it.patientId == patientId }.sumOf { it.amount } -
                discounts.filter { it.patientId == patientId }.sumOf { it.amount }
        override fun addPatient(p: Patient): Patient { patients.add(p); return p }
        override fun addBooking(b: Booking) { bookings.add(b) }
        override fun addPayment(p: Payment): WriteReceipt {
            payments.removeAll { it.id == p.id }; payments.add(p)
            return WriteReceipt("payments", p.id, WriteState.ACKED)
        }
        override fun addVisit(v: Visit) { visits.add(v) }
        override fun deletePatient(id: String) {
            patients.removeAll { it.id == id }; visits.removeAll { it.patientId == id }
            payments.removeAll { it.patientId == id }; discounts.removeAll { it.patientId == id }
        }
    }

    private val zone: ZoneId = ZoneId.systemDefault()

    private fun at(d: Int, hour: Int = 12) =
        LocalDate.of(2026, 12, d).atTime(hour, 0).atZone(zone).toInstant()

    private fun instant(d: Int, hour: Int = 12) =
        LocalDate.of(2026, 12, d).atTime(hour, 0).atZone(zone).toInstant()

    private fun repo(vararg ids: String) =
        MemRepo().apply { ids.forEach { addPatient(Patient(it, "مريض $it")) } }

    private fun MemRepo.visit(id: String, pid: String, d: Int, gross: Double) =
        apply { addVisit(Visit(id, pid, at(d), listOf(VisitLine("s1", "حشو", gross)))) }

    private fun MemRepo.pay(id: String, pid: String, amount: Double, d: Int) =
        apply { addPayment(Payment(id, pid, amount, PayMethod.CASH, at(d), "د. محمود", "")) }

    private fun MemRepo.expense(id: String, amount: Double, d: Int) =
        apply { expenses.add(Expense(id, "خامات", amount, at(d), "")) }

    private fun MemRepo.discount(id: String, pid: String, amount: Double, d: Int) =
        apply { discounts.add(Discount(id, pid, amount, LocalDate.of(2026, 12, d).toString(), "", "")) }

    // ------------------------------------------------------------------ M9

    /**
     * M9: زيارة ومتابعة حضرت وخصم لنفس المريض في نفس اليوم، وحجز من غير زيارة —
     * المريض بيتعدّ واحد، والحجز لوحده مش بيتعدّ.
     */
    @Test
    fun one_patient_with_a_visit_a_followup_and_a_discount_counts_once() {
        val r = repo("p1", "p2")
        r.visit("v1", "p1", 20, 400.0)
        r.discount("d1", "p1", 50.0, 20)
        r.followUps.add(
            FollowUp(
                id = "f1", patientId = "p1", patientName = "مريض p1",
                due = LocalDate.of(2027, 1, 3),
                lastAction = FollowUp.ATTENDED, lastActionAt = instant(20)
            )
        )
        // حجز لوحده: مش زيارة، ومش داخل في العدّاد.
        r.addBooking(
            Booking(
                id = "b1", patientId = "p2", patientName = "مريض p2",
                date = LocalDate.of(2026, 12, 20), at = at(20),
                status = BookingStatus.BOOKED
            )
        )
        val m = Money(r)
        val got = m.periodPatients(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20))
        assertEquals("مريض واحد بس (p1)", 1, got.patients)
        assertEquals("زيارة واحدة", 1, got.visits)
    }

    /**
     * `closedAt` مش ختم الحضور: بيتكتب وقت القفل أو الإلغاء (`addFollowUp`).
     * متابعة اتقفلت في الفترة من غير `lastAction` مش «حضرت»، ومتابعة حضرت
     * من غير `closedAt` هي اللي بتتعدّ. الاختبار ده بيثبّت الفرق عشان محدش
     * يرجّع العدّاد لـ`closedAt` تاني.
     */
    @Test
    fun attendance_is_lastAction_not_closedAt() {
        val r = repo("p1", "p2")
        // p1: متابعة اتقفلت (done) في الفترة — مش حضور.
        r.followUps.add(
            FollowUp(
                id = "f1", patientId = "p1", patientName = "مريض p1",
                due = LocalDate.of(2026, 12, 20), done = true,
                closedAt = instant(20).toString()
            )
        )
        // p2: متابعة حضرت في الفترة — مفيش `closedAt` خالص.
        r.followUps.add(
            FollowUp(
                id = "f2", patientId = "p2", patientName = "مريض p2",
                due = LocalDate.of(2027, 1, 3),
                lastAction = FollowUp.ATTENDED, lastActionAt = instant(21)
            )
        )
        val m = Money(r)
        val got = m.periodPatients(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 21))
        assertEquals("p2 بس — p1 اتقفلت مش حضرت", 1, got.patients)
        assertEquals(0, got.visits)
        val p2 = m.periodPatientTable(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 21))
        assertEquals(1, p2.rows.size)
        assertEquals("p2", p2.rows[0].patientId)
    }

    @Test
    fun a_patient_with_a_visit_but_no_file_is_not_counted() {
        val r = repo("p1").visit("v1", "p1", 20, 400.0)
        // زيارة لمريض اتمسح ملفه — مش في `patients()`، فمش بتتعدّ ولا بتترسم (SPEC 5.7).
        r.visits.add(Visit("v2", "ghost", at(20), listOf(VisitLine("s1", "حشو", 900.0))))
        val got = Money(r).periodPatients(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20))
        assertEquals(1, got.patients)
        assertEquals(1, got.visits)
    }

    @Test
    fun the_summary_cell_and_the_patient_table_count_the_same_people() {
        val r = repo("p1", "p2", "p3")
        r.visit("v1", "p1", 20, 400.0).pay("pay1", "p1", 200.0, 20)
        r.discount("d1", "p2", 30.0, 21)
        r.followUps.add(
            FollowUp(
                id = "f1", patientId = "p3", patientName = "مريض p3",
                due = LocalDate.of(2027, 1, 3),
                lastAction = FollowUp.ATTENDED, lastActionAt = instant(22)
            )
        )
        val m = Money(r)
        val from = LocalDate.of(2026, 12, 20)
        val to = LocalDate.of(2026, 12, 22)
        assertEquals(
            "الخلية اللي فوق لازم تطابق عدد صفوف الجدول اللي تحتها",
            m.periodPatients(from, to).patients,
            m.periodPatientTable(from, to).rows.size
        )
    }

    // ------------------------------------------------------------------ الشارت

    @Test
    fun the_daily_chart_has_one_row_per_day_and_sums_each_day() {
        val r = repo("p1")
        r.pay("pay1", "p1", 600.0, 20)
        r.pay("pay2", "p1", 100.0, 20)
        r.expense("e1", 200.0, 21)
        val series = Money(r).dailySeries(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 26))
        assertEquals("7 أيام شاملة الطرفين", 7, series.days.size)
        assertFalse(series.clipped)
        assertEquals("يوم 20", 70000L, series.days[0].collected)
        assertEquals(0L, series.days[0].expenses)
        assertEquals("يوم 21", 20000L, series.days[1].expenses)
        assertEquals(0L, series.days[1].collected)
        assertEquals(0L, series.days[6].collected)
    }

    @Test
    fun a_period_longer_than_63_days_is_clipped_and_says_so() {
        val r = repo("p1")
        val m = Money(r)
        val long = m.dailySeries(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 29))
        assertEquals("أول 63 يوم بس", 63, long.days.size)
        assertTrue("الفترة أطول من الرسم", long.clipped)
        assertEquals(LocalDate.of(2026, 10, 1), long.days.first().day)
        assertEquals(LocalDate.of(2026, 12, 2), long.days.last().day)

        val exact = m.dailySeries(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 2))
        assertEquals(63, exact.days.size)
        assertFalse("63 يوم بالظبط مش مقصوصة", exact.clipped)

        val shorter = m.dailySeries(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 1))
        assertEquals(62, shorter.days.size)
        assertFalse(shorter.clipped)
    }

    // ------------------------------------------------------------------ الشهور

    @Test
    fun the_month_table_is_ten_months_and_ends_with_the_current_one() {
        val r = repo("p1")
        r.pay("pay1", "p1", 500.0, 20)
        val rows = Money(r).monthSeries(10, LocalDate.of(2026, 12, 23))
        assertEquals(10, rows.size)
        assertEquals("أول شهر في الجدول", YearMonth.of(2026, 3), rows.first().month)
        assertEquals("آخر شهر هو الحالي", YearMonth.of(2026, 12), rows.last().month)
        assertEquals("إيراد الشهر الحالي", 50000L, rows.last().collected)
    }

    /**
     * «شهر» = الشهر الميلادي كامل في كل مكان: صف الشهر الحالي في الجدول بياخد
     * دفعة/مصروف بتاريخ لسه جاي في نفس الشهر، زي «إجمالي الشهر» في المصروفات.
     * قبل التوحيد كان بيقف عند النهاردة، فدفعة 24/12 تظهر في المصروفات ومش هنا.
     */
    @Test
    fun the_current_month_is_the_whole_month_like_the_expenses_tab() {
        val r = repo("p1")
        r.pay("pay1", "p1", 500.0, 20)
        r.pay("pay2", "p1", 300.0, 24)
        val rows = Money(r).monthSeries(10, LocalDate.of(2026, 12, 23))
        assertEquals("الشهر كامل = 500 + 300", 80000L, rows.last().collected)
    }

    @Test
    fun a_loss_month_shows_a_negative_profit() {
        val r = repo("p1")
        r.pay("pay1", "p1", 200.0, 20)
        r.expense("e1", 500.0, 21)
        val dec = Money(r).monthSeries(1, LocalDate.of(2026, 12, 23)).single()
        assertEquals(20000L, dec.collected)
        assertEquals(50000L, dec.expenses)
        assertEquals("الربح سالب", -30000L, dec.profit)
    }

    // ------------------------------------------------------------------ الحالة الفاضية

    @Test
    fun movements_tell_zero_apart_from_nothing() {
        val empty = repo("p1")
        assertEquals(0, Money(empty).periodMovements(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20)).total)

        // دفعة بمبلغ صفر مش حركة (زي `periodTotals`: المبلغ السالب أو الصفر مش دفعة).
        val zeroPay = repo("p1").pay("pay0", "p1", 0.0, 20)
        assertEquals(0, Money(zeroPay).periodMovements(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20)).total)

        val busy = repo("p1")
        busy.visit("v1", "p1", 20, 400.0).pay("pay1", "p1", 400.0, 20)
        busy.expense("e1", 100.0, 20).discount("d1", "p1", 10.0, 20)
        val m = Money(busy).periodMovements(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20))
        assertEquals(1, m.visits)
        assertEquals(1, m.payments)
        assertEquals(1, m.expenses)
        assertEquals(1, m.discounts)
        assertEquals(4, m.total)
    }

    // ------------------------------------------------------------------ جدول المرضى

    @Test
    fun the_remaining_column_is_the_file_balance_not_the_period() {
        val r = repo("p1")
        // زيارة قديمة برة الفترة: 1000 لسه ما اتدفعتش
        r.visit("vOld", "p1", 1, 1000.0)
        // زيارة في الفترة: 500، ودفعة في الفترة: 200
        r.visit("vNew", "p1", 20, 500.0)
        r.pay("pay1", "p1", 200.0, 20)
        val row = Money(r)
            .periodPatientTable(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20))
            .rows
            .single()
        assertEquals(1, row.visits)
        assertEquals("قيمة الخدمات في الفترة بس", 50000L, row.charged)
        assertEquals(20000L, row.paid)
        assertEquals("الباقي = رصيد الملف (1000 + 500 − 200)", 130000L, row.balance)
    }

    @Test
    fun the_patient_table_is_sorted_by_value_then_name() {
        val r = repo("p1", "p2", "p3")
        r.visit("v1", "p1", 20, 300.0)
        r.visit("v2", "p2", 20, 900.0)
        r.visit("v3", "p3", 20, 300.0)
        val rows = Money(r).periodPatientTable(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20)).rows
        assertEquals("الأعلى قيمة الأول", "p2", rows[0].patientId)
        assertEquals(listOf("p1", "p3"), rows.drop(1).map { it.patientId }.sorted())
    }

    @Test
    fun a_negative_balance_in_the_table_is_clamped_to_zero() {
        val r = repo("p1")
        // دفعة أكبر من الخدمات: الرصيد سالب (له فلوس)، والعمود بيتقص عند صفر
        // زي الصفحة (`Math.max(0, patientBalance)`).
        r.visit("v1", "p1", 20, 100.0)
        r.pay("pay1", "p1", 300.0, 20)
        val row = Money(r).periodPatientTable(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20)).rows.single()
        assertEquals(0L, row.balance)
    }

    // ------------------------------------------------------------------ M8 / الكارت

    /**
     * M8: كاش 300 + فودافون 200 + إنستاباي 100 + تحويل 50 + «بطاقة» 50 →
     * كاش 300، محافظ 200، إنستاباي 100، بنك 50، والبطاقة سطر لوحدها، والإجمالي 700.
     */
    @Test
    fun method_totals_group_the_ways_like_the_page() {
        val r = repo("p1")
        fun payWith(id: String, method: PayMethod, amount: Double) {
            r.addPayment(Payment(id, "p1", amount, method, at(20), "د. محمود", ""))
        }
        payWith("a", PayMethod.CASH, 300.0)
        payWith("b", PayMethod.VODAFONE_CASH, 200.0)
        payWith("c", PayMethod.INSTAPAY, 100.0)
        payWith("d", PayMethod.BANK, 50.0)
        payWith("e", PayMethod.CARD, 50.0)
        val got = Money(r).methodTotals(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20))
        val byLabel = got.rows.associateBy { it.label }
        assertEquals(30000L, byLabel["كاش"]!!.amount)
        assertEquals(20000L, byLabel["محافظ"]!!.amount)
        assertEquals(10000L, byLabel["إنستاباي"]!!.amount)
        assertEquals(5000L, byLabel["تحويل بنكي"]!!.amount)
        assertEquals("البطاقة سطر لوحدها", 5000L, byLabel["بطاقة"]!!.amount)
        assertEquals(1, byLabel["كاش"]!!.count)
        assertEquals("الإجمالي", 70000L, got.amount)
        assertEquals(5, got.count)
    }

    @Test
    fun the_bank_row_hides_when_it_has_nothing_but_cash_instapay_and_wallets_stay() {
        val r = repo("p1").pay("pay1", "p1", 500.0, 20)
        val got = Money(r).methodTotals(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20))
        assertEquals(listOf("كاش", "إنستاباي", "محافظ"), got.rows.map { it.label })
        assertEquals(50000L, got.amount)
    }

    @Test
    fun payers_group_by_patient_newest_total_first() {
        val r = repo("p1", "p2")
        r.pay("a", "p1", 200.0, 20).pay("b", "p1", 100.0, 20).pay("c", "p2", 400.0, 20)
        val rows = Money(r).payers(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20))
        assertEquals(2, rows.size)
        assertEquals("p2", rows[0].patientId)
        assertEquals(40000L, rows[0].amount)
        assertEquals(1, rows[0].count)
        assertEquals("p1", rows[1].patientId)
        assertEquals(2, rows[1].count)
        assertEquals(30000L, rows[1].amount)
    }

    @Test
    fun the_month_table_patients_column_counts_visits_only_like_the_page() {
        val r = repo("p1", "p2")
        r.visit("v1", "p1", 5, 100.0)
        // خصم ومتابعة من غير زيارة: بيزوّدوا «مريض مختلف» ومش بيزوّدوا عمود الجدول.
        r.discount("d1", "p2", 20.0, 6)
        r.followUps.add(
            FollowUp(
                id = "f1", patientId = "p2", patientName = "مريض p2",
                due = LocalDate.of(2027, 1, 3),
                lastAction = FollowUp.ATTENDED, lastActionAt = instant(6)
            )
        )
        val dec = Money(r).monthSeries(1, LocalDate.of(2026, 12, 23)).single()
        assertEquals("مرضى الجدول = زيارات بس", 1, dec.patients)
        assertEquals(
            "عدّاد مريض مختلف = زيارة أو خصم أو متابعة",
            2,
            Money(r).periodPatients(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 23)).patients
        )
    }

    // ------------------------------------------------------------------ M7 (ما اتغيّرش)

    @Test
    fun the_period_totals_still_match_m7() {
        val r = repo("p1")
        r.visit("v1", "p1", 20, 1000.0).pay("pay1", "p1", 600.0, 20).expense("e1", 200.0, 20)
        val t = Money(r).periodTotals(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 20))
        assertEquals(100000L, t.charged)
        assertEquals(60000L, t.collected)
        assertEquals(20000L, t.expenses)
        assertEquals(40000L, t.netCash)
    }
}

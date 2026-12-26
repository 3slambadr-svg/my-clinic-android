package com.drbadr.myclinic

import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.SummaryTone
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.periodSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * «ملخص الفترة» في التقارير — العناوين والقيم وصافي الكاش على JVM.
 *
 * الشاشة بترسم اللي `periodSummary` بترجّعه، فالتست ده هو الحارس: لو خلية اتشالت،
 * أو رقم اتغيّر، أو «مفيش بيانات في الفترة دي» اتمسحت من الحالة الفاضية، بيبان هنا.
 * (اختبار Compose في المشروع على الجهاز بس، عشان كده القيم والعناوين في الكور.)
 *
 * المرجع: SPEC §4.10 سطر 501 (أربع خلايا + صافي الكاش) و§5.7 (صافي الكاش ممكن يبقى
 * سالب)، والصفحة `app.js:2807-2820`.
 */
class ReportSummaryTest {

    /** مستودع في الذاكرة، نفس نمط `MoneyRulesTest`. */
    private class MemRepo : ClinicRepo {
        val patients = mutableListOf<Patient>()
        val visits = mutableListOf<Visit>()
        val payments = mutableListOf<Payment>()
        val discounts = mutableListOf<Discount>()
        val followUps = mutableListOf<FollowUp>()
        val expenses = mutableListOf<com.drbadr.myclinic.core.Expense>()

        override fun patients(): List<Patient> = patients.toList()
        override fun patient(id: String): Patient? = patients.firstOrNull { it.id == id }
        override fun bookingsOn(date: LocalDate) = emptyList<com.drbadr.myclinic.core.Booking>()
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
        override fun addBooking(b: com.drbadr.myclinic.core.Booking) {}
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

    private fun at(d: Int) = LocalDate.of(2026, 12, d).atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant()

    private fun repo(vararg ids: String) = MemRepo().apply { ids.forEach { addPatient(Patient(it, "مريض $it")) } }

    private fun MemRepo.visit(id: String, pid: String, d: Int, gross: Double) =
        apply { addVisit(Visit(id, pid, at(d), listOf(VisitLine("s1", "حشو", gross)))) }

    private fun MemRepo.pay(id: String, pid: String, amount: Double, d: Int) =
        apply { addPayment(Payment(id, pid, amount, PayMethod.CASH, at(d), "د. محمود", "", "")) }

    private fun MemRepo.expense(id: String, amount: Double, d: Int) =
        apply { expenses.add(com.drbadr.myclinic.core.Expense(id, "كهربا", amount, at(d), "")) }

    private val from = LocalDate.of(2026, 12, 1)
    private val to = LocalDate.of(2026, 12, 31)

    @Test
    fun the_four_cells_are_the_page_s_cells_with_their_numbers_and_hints() {
        val r = repo("p1", "p2")
            .visit("v1", "p1", 2, 300.0)
            .visit("v2", "p1", 9, 200.0)
            .visit("v3", "p2", 15, 100.0)
            .pay("pay1", "p1", 400.0, 3)
            .expense("e1", 50.0, 4)
        val s = Money(r).periodSummary(from, to)

        assertEquals("أربع خلايا زي الصفحة", 4, s.cells.size)
        assertEquals("مريض مختلف", s.cells[0].label)
        assertEquals("مريضين مختلفين في الفترة", "2", s.cells[0].value)
        assertEquals("3 زيارات", s.cells[0].hint)

        assertEquals("قيمة الخدمات", s.cells[1].label)
        assertEquals("300 + 200 + 100", "600 ج.م", s.cells[1].value)
        assertEquals("إجمالي الأسعار", s.cells[1].hint)

        assertEquals("المحصّل", s.cells[2].label)
        assertEquals("الدفعة الوحيدة", "400 ج.م", s.cells[2].value)
        assertEquals("دفعة واحدة", s.cells[2].hint)
        assertEquals(SummaryTone.OK, s.cells[2].tone)

        assertEquals("المصروفات", s.cells[3].label)
        assertEquals("50 ج.م", s.cells[3].value)
        assertEquals("مصروف واحد", s.cells[3].hint)

        assertEquals("صافي الكاش", s.net.label)
        assertEquals("400 − 50", "350 ج.م", s.net.value)
        assertEquals("المحصّل − المصروفات", s.net.hint)
        assertEquals(SummaryTone.OK, s.net.tone)

        assertEquals(3, s.visits)
        assertEquals(2, s.patients)
        assertEquals(1, s.payments)
        assertFalse("فيها حركة، مش فاضية", s.empty)
    }

    @Test
    fun a_month_that_lost_money_shows_a_minus_sign_and_red() {
        val r = repo("p1").visit("v1", "p1", 2, 100.0).pay("pay1", "p1", 400.0, 3).expense("e1", 1000.0, 4)
        val s = Money(r).periodSummary(from, to)
        assertEquals("الاستثناء الوحيد لقاعدة مفيش سالب (SPEC §5.7)", "−600 ج.م", s.net.value)
        assertEquals(SummaryTone.DANGER, s.net.tone)
        assertEquals("الصافي = 400 − 1000", -60000L, Money(r).periodTotals(from, to).netCash)
    }

    @Test
    fun an_empty_period_says_there_is_no_data_instead_of_zero_rows() {
        val r = repo("p1", "p2")
        val s = Money(r).periodSummary(from, to)
        assertTrue("مفيش زيارة ولا دفعة ولا مصروف", s.empty)
        assertEquals(0, s.visits)
        assertEquals(0, s.patients)
        assertEquals("0 ج.م", s.net.value)
        assertEquals("مفيش زيارات", s.cells[0].hint)
    }

    @Test
    fun a_patient_with_two_visits_is_one_patient_and_two_visits() {
        val r = repo("p1").visit("v1", "p1", 2, 100.0).visit("v2", "p1", 20, 100.0)
        val s = Money(r).periodSummary(from, to)
        assertEquals("زيارتين", 2, s.visits)
        assertEquals("ومريض واحد (SPEC ي6)", 1, s.patients)
        assertEquals("2 زيارات", s.cells[0].hint)
    }

    @Test
    fun a_discount_and_an_attended_follow_up_count_the_patient_but_not_a_visit() {
        val r = repo("p1", "p2")
        r.discounts.add(Discount("d1", "p2", 50.0, "2026-12-10", "", "2026-12-10T10:00:00Z"))
        r.followUps.add(
            FollowUp("f1", "p2", "مريض p2", LocalDate.of(2026, 12, 5), "", true, closedAt = "2026-12-11T09:00:00Z")
        )
        val s = Money(r).periodSummary(from, to)
        assertEquals("مفيش زيارة", 0, s.visits)
        assertEquals("بس المريض اتحسب مرة واحدة (SPEC §5.7)", 1, s.patients)
        assertFalse("فيها حركة، مش فاضية", s.empty)
    }

    @Test
    fun a_patient_outside_the_period_is_not_counted() {
        val r = repo("p1").visit("v1", "p1", 2, 100.0)
        val s = Money(r).periodSummary(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31))
        assertTrue(s.empty)
        assertEquals(0, s.visits)
    }
}

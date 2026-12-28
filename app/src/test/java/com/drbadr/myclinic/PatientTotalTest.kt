package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.patients.hintText
import com.drbadr.myclinic.ui.patients.patientMoney
import com.drbadr.myclinic.ui.patients.totalValueText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * خانة «إجمالي المبلغ على المريض» في ملف المريض: الاسم والرقم بس، من غير سطر تحته.
 *
 * الرقم اللي الدكتور طلبه هو اللي على المريض من **الزيارة الحالية والقديمة مع بعض** —
 * يعني رصيد الملف كله، مش الزيارة الحالية لوحدها. الاختبارات دي بتقيس الرقم ده على
 * الحالات اللي بتفرّق: زيارة ودفعة، قديم + جديد، مريض ماعليهوش حاجة، ودافع زيادة.
 */
class PatientTotalTest {

    private class MemRepo : ClinicRepo {
        val patients = mutableListOf<Patient>()
        val visits = mutableListOf<Visit>()
        val payments = mutableListOf<Payment>()
        val discounts = mutableListOf<Discount>()

        override fun patients(): List<Patient> = patients.toList()
        override fun patient(id: String): Patient? = patients.firstOrNull { it.id == id }
        override fun bookingsOn(date: LocalDate) = emptyList<Booking>()
        override fun followUps() = emptyList<FollowUp>()
        override fun visitsOf(patientId: String) = visits.filter { it.patientId == patientId }
        override fun paymentsOf(patientId: String) = payments.filter { it.patientId == patientId }
        override fun services() = emptyList<Service>()
        override fun expenses() = emptyList<Expense>()
        override fun supplies() = emptyList<Supply>()
        override fun prescriptions() = emptyList<Prescription>()
        override fun discountsOf(patientId: String) = discounts.filter { it.patientId == patientId }
        override fun balance(patientId: String): Double =
            visits.filter { it.patientId == patientId }.sumOf { it.total } -
                payments.filter { it.patientId == patientId }.sumOf { it.amount } -
                discounts.filter { it.patientId == patientId }.sumOf { it.amount }
        override fun addPatient(p: Patient): Patient { patients.add(p); return p }
        override fun addBooking(b: Booking) {}
        override fun addPayment(p: Payment): WriteReceipt {
            payments.add(p)
            return WriteReceipt("payments", p.id, WriteState.ACKED)
        }
        override fun addVisit(v: Visit) { visits.add(v) }
        override fun deletePatient(id: String) {}
    }

    private fun at(day: String): Instant =
        LocalDate.parse(day).atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant()

    private fun visit(pid: String, id: String, day: String, name: String, price: Double) =
        Visit(
            id = id, patientId = pid, at = at(day),
            services = listOf(VisitLine(serviceId = "", name = name, price = price, qty = 1))
        )

    private fun repo(pid: String): MemRepo {
        val r = MemRepo()
        r.patients.add(Patient(pid, "مريض"))
        return r
    }

    /** زيارة ٨٠٠ ودفعة ١٠٠ على الحساب: الإجمالي ٧٠٠. */
    @Test
    fun visitAndPayment_theTotalIsWhatIsLeft() {
        val r = repo("p1")
        r.addVisit(visit("p1", "v1", "2026-12-27", "حشو", 800.0))
        r.addPayment(Payment(id = "pay1", patientId = "p1", amount = 100.0, method = PayMethod.CASH, at = at("2026-12-27"), recordedBy = "dr"))
        val m = patientMoney(r, "p1")
        assertEquals(70000L, m.totalDuePiasters)
        assertEquals("700 ج.م", totalValueText(m))
    }

    /** زيارة قديمة ٥٠٠ وجديدة ٨٠٠: الإجمالي ١٣٠٠ — القديم داخل مع الجديد. */
    @Test
    fun oldVisitAndNewVisit_theTotalAddsThemBoth() {
        val r = repo("p2")
        r.addVisit(visit("p2", "v1", "2026-11-01", "كشف", 500.0))
        r.addVisit(visit("p2", "v2", "2026-12-27", "حشو", 800.0))
        val m = patientMoney(r, "p2")
        assertEquals(50000L, m.carriedPiasters)
        assertEquals(130000L, m.totalDuePiasters)
        assertEquals("1,300 ج.م", totalValueText(m))
    }

    /** مريض من غير أي حساب: الخانة بتقول «مفيش» مش «0». */
    @Test
    fun nothingOwed_saysNothing() {
        val r = repo("p3")
        val m = patientMoney(r, "p3")
        assertEquals(0L, m.totalDuePiasters)
        assertEquals("مفيش", totalValueText(m))
    }

    /** مريض دفع زيادة: ماعليهوش حاجة، والفرق يبقى «رصيد له» زي ما كان. */
    @Test
    fun overpaid_owesNothing() {
        val r = repo("p4")
        r.addVisit(visit("p4", "v1", "2026-12-27", "كشف", 200.0))
        r.addPayment(Payment(id = "pay1", patientId = "p4", amount = 500.0, method = PayMethod.CASH, at = at("2026-12-27"), recordedBy = "dr"))
        val m = patientMoney(r, "p4")
        assertEquals(0L, m.totalDuePiasters)
        assertTrue(m.balancePiasters < 0L)
        assertEquals("300 ج.م", totalValueText(m))
    }

    /**
     * القاعدة الواحدة في `MoneyTile`: القيمة «مفيش» مابيتكتبش تحتها كلام، والرقم
     * بيفضل سطره اللي بيشرحه. نفس الدالة بتخدم التلات كروت، فمافيش كارت بيتنسى.
     */
    @Test
    fun nothingValueHidesTheHint() {
        assertEquals("", hintText("مفيش", "مفيش زيارة"))
        assertEquals("", hintText("مفيش", "القديم كله متسدد"))
        assertEquals("", hintText("مفيش", ""))
        assertEquals("27/12/2026", hintText("800 ج.م", "27/12/2026"))
        assertEquals("باقي من زيارات قديمة", hintText("500 ج.م", "باقي من زيارات قديمة"))
    }

    /** الإجمالي هو رصيد الملف نفسه — مش جمع تاني في الشاشة (SPEC 5.1). */
    @Test
    fun totalIsTheFileBalance() {
        val r = repo("p5")
        r.addVisit(visit("p5", "v1", "2026-11-01", "كشف", 500.0))
        r.addVisit(visit("p5", "v2", "2026-12-27", "حشو", 800.0))
        r.addPayment(Payment(id = "pay1", patientId = "p5", amount = 600.0, method = PayMethod.CASH, at = at("2026-12-27"), recordedBy = "dr"))
        val m = patientMoney(r, "p5")
        assertEquals(Money(r).balance("p5"), m.totalDuePiasters)
        assertEquals(70000L, m.totalDuePiasters)
    }
}

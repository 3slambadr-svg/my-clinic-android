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
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.patients.statementRows
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * الدفعة الملغاة: **مش فلوس في أي رقم**، والسطر بيفضل في السجل بالسطر بتاعه.
 *
 * الجزء التاني من الطلب (السطر يفضل في كشف الحساب معلّم «ملغاة») لسه محتاج قرار:
 * `cd58fa9` على `main` قرر إنها تخرج من الكشوف كلها. الفحص ده بيقيس اللي متقرر
 * ومطبّق: الكشف مابيحسبهاش، والكارت والكشف بيقولوا نفس الرقم، والمستند نفسه
 * محتفظ بالمبلغ ومين ألغى.
 */
class VoidedPaymentVisibilityTest {

    /** مستودع بيحفظ اللي اتحفظ بالحرف: من غير قص ومن غير أي منطق متابعة. */
    private class MemRepo : ClinicRepo {
        val patients = mutableListOf<Patient>()
        val visits = mutableListOf<Visit>()
        val payments = mutableListOf<Payment>()
        val discounts = mutableListOf<Discount>()
        val followUps = mutableListOf<FollowUp>()

        override fun patients(): List<Patient> = patients.toList()
        override fun patient(id: String): Patient? = patients.firstOrNull { it.id == id }
        override fun bookingsOn(date: LocalDate) = emptyList<Booking>()
        override fun followUps(): List<FollowUp> = followUps.toList()
        override fun visitsOf(patientId: String) = visits.filter { it.patientId == patientId }
        override fun paymentsOf(patientId: String) = payments.filter { it.patientId == patientId }
        override fun services() = emptyList<Service>()
        override fun expenses() = emptyList<Expense>()
        override fun supplies() = emptyList<Supply>()
        override fun prescriptions() = emptyList<Prescription>()
        override fun discountsOf(patientId: String) =
            discounts.filter { it.patientId == patientId }.sortedWith(compareBy({ it.date }, { it.createdAt }))

        override fun balance(patientId: String): Double =
            visits.filter { it.patientId == patientId }.sumOf { it.total } -
                payments.filter { it.patientId == patientId && it.voidedAt == null }.sumOf { it.amount } -
                discounts.filter { it.patientId == patientId }.sumOf { it.amount }

        override fun addPatient(p: Patient): Patient {
            patients.add(p)
            return p
        }

        override fun addBooking(b: Booking) {}
        override fun addPayment(p: Payment): WriteReceipt {
            payments.removeAll { it.id == p.id }
            payments.add(p)
            return WriteReceipt("payments", p.id, WriteState.ACKED)
        }

        override fun addVisit(v: Visit) { visits.add(v) }
        override fun deletePatient(id: String) {
            patients.removeAll { it.id == id }
            visits.removeAll { it.patientId == id }
            payments.removeAll { it.patientId == id }
            discounts.removeAll { it.patientId == id }
        }
    }

    private val pid = "p1"

    private fun at(day: String): Instant =
        LocalDate.parse(day).atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant()

    /** زيارة ٥٠٠، دفعة ٢٠٠ سليمة، ودفعة ٥٠٠ اتلغت بقرار تعارض. الصح: عليه ٣٠٠. */
    private fun repo(): MemRepo {
        val repo = MemRepo()
        repo.patients.add(Patient(pid, "مريض"))
        repo.visits.add(Visit("v1", pid, at("2026-12-20"), priceOverride = 500.0))
        repo.payments.add(Payment("pay1", pid, 200.0, PayMethod.CASH, at("2026-12-20"), "د. محمود"))
        repo.payments.add(
            Payment(
                "pay2", pid, 500.0, PayMethod.CASH, at("2026-12-21"), "د. محمود",
                voidedAt = at("2026-12-22"), voidedBy = "د. محمود"
            )
        )
        return repo
    }

    @Test
    fun `a voided payment is not money in the balance`() {
        val m = Money(repo())
        assertEquals("المدفوع = ٢٠٠ بس", 20000L, m.paid(pid))
        assertEquals("عليه ٣٠٠", 30000L, m.balance(pid))
    }

    @Test
    fun `the document keeps the amount and the voider`() {
        val voided = repo().payments.single { it.id == "pay2" }
        assertEquals(500.0, voided.amount, 0.001)
        assertEquals("د. محمود", voided.voidedBy)
        assertTrue(voided.isVoided)
    }

    @Test
    fun `neither statement counts it and both end on the card balance`() {
        val repo = repo()
        val m = Money(repo)
        val lines = m.statement(pid)
        assertTrue(
            "مفيش سطر دفعة ملغاة في الكشف",
            lines.none { it.text.startsWith("دفعة") && it.amount == 50000L }
        )
        assertEquals("آخر سطر = رصيد الكارت", m.balance(pid), lines.last().after)

        val rows = statementRows(repo, pid)
        assertTrue(
            "ومفيش سطر ملغاة في كشف ملف المريض",
            rows.none { it.label.startsWith("دفعة") && it.amount == 500.0 }
        )
        assertEquals(m.balance(pid) / 100.0, rows.last().after, 0.001)
    }

    @Test
    fun `a live payment still shows in the statement`() {
        val m = Money(repo())
        assertTrue(m.statement(pid).any { it.text.startsWith("دفعة") && it.amount == 20000L })
    }
}

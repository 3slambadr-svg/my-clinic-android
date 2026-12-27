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
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * سطر الخصم القديم — الخصم اللي الصفحة سجّلته **زيارة بسعر سالب** واسم «خصم» (`v_disc_…`).
 *
 * في بيانات العيادة ١٩ سطر زي ده بإجمالي ٩٢٥٠ ج.م. الصفحة بتحسبهم صح: `patientCharges`
 * بيجمع `price` بالسالب زي ما هو (`app.js:1637`). التطبيق كان بيقص صافي الزيارة عند صفر
 * (`netOf`)، فالسطر كان بيتحوّل لصفر بدل خصم — الرصيد يطلع أعلى بمقدار الخصم، والمديونية
 * والمطالبة اللي بتتبعت للمريض تطلب المبلغ كله.
 *
 * الحالة اللي الدكتور شافها: هاني السوساني ٤٤٠٠ في «مديونيات متأخرة» والمطلوب ٣٤٠٠.
 */
class CreditLineBalanceTest {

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
                payments.filter { it.patientId == patientId }.sumOf { it.amount } -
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

    private val today = LocalDate.of(2026, 12, 27)
    private fun at(day: String): Instant =
        LocalDate.parse(day).atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant()

    /**
     * حساب هاني السوساني بالحرف من بيانات العيادة (باكب ٢٠٢٦-١٢-٢٧ ١٥:٣٥):
     * ٤ خدمات × ٨٠٠ + حشو عصب ١٢٠٠ = ٤٤٠٠، وسطر خصم ١٠٠٠ بتاريخ ٢٠٢٦-١١-٢١،
     * ومفيش ولا دفعة مسجلة عليه.
     */
    private fun hani(withPayment: Boolean = false, withCreditLine: Boolean = true): Pair<MemRepo, String> {
        val repo = MemRepo()
        val pid = "pat_201063188522"
        repo.patients.add(Patient(pid, "هاني السيد السوساني"))
        if (withCreditLine) {
            repo.visits.add(Visit("v_disc", pid, at("2026-11-21"), priceOverride = -1000.0))
        }
        repo.visits.add(Visit("v1", pid, at("2026-12-04"), priceOverride = 800.0))
        repo.visits.add(Visit("v2", pid, at("2026-12-04"), priceOverride = 800.0))
        repo.visits.add(Visit("v3", pid, at("2026-12-04"), priceOverride = 800.0))
        repo.visits.add(Visit("v4", pid, at("2026-12-04"), priceOverride = 800.0))
        repo.visits.add(Visit("v5", pid, at("2026-12-04"), priceOverride = 1200.0))
        if (withPayment) {
            repo.payments.add(
                Payment("p1", pid, 1000.0, PayMethod.CASH, at("2026-11-21"), "د اسلام سعيد بدر")
            )
        }
        return repo to pid
    }

    @Test
    fun thePagesDiscountLineLowersTheBalance() {
        val (repo, pid) = hani()
        val m = Money(repo)
        assertEquals("قيمة الخدمات زي الصفحة: ٤٤٠٠ − ١٠٠٠ = ٣٤٠٠", 340_000L, m.charges(pid))
        assertEquals("الرصيد اللي في كارت الملف", 340_000L, m.balance(pid))
        assertEquals("المديونية اللي بتظهر في «مديونيات متأخرة»", 340_000L, m.debt(pid, today))
        assertEquals("المبلغ اللي بيتكتب في المطالبة", "3,400 ج.م", m.text(m.balance(pid)))
    }

    @Test
    fun aThousandPaidOnFortyFourHundredLeavesThirtyFourHundred() {
        // ٤٤٠٠ خدمات، ١٠٠٠ دفعة مسجلة — من غير سطر الخصم. الحالة اللي الدكتور قالها بالنص.
        val (repo, pid) = hani(withPayment = true, withCreditLine = false)
        val m = Money(repo)
        assertEquals(340_000L, m.balance(pid))
        assertEquals(340_000L, m.debt(pid, today))
    }

    @Test
    fun theStatementEndsOnTheCardBalance() {
        val (repo, pid) = hani()
        val m = Money(repo)
        val bal = m.balance(pid)
        assertEquals("آخر سطر في كشف الحساب", bal, m.statement(pid, 50).last().after)
        assertEquals("آخر سطر في كشف ملف المريض", bal, Money.piastersOf(statementRows(repo, pid).last().after))
    }

    @Test
    fun theDiscountLineReadsAsADiscountNotUnpaid() {
        val (repo, pid) = hani()
        val m = Money(repo)
        val line = repo.visitsOf(pid).first { it.id == "v_disc" }
        assertEquals("بالخصم", m.visitStateText(line))
    }
}

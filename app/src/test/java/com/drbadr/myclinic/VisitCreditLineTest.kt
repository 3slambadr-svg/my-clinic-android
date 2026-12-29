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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * سطر «زيادة مدفوعة على زيارة» — **بيظهر بس لما الحساب فعلًا في رصيد زيادة**.
 *
 * طلب الدكتور ٢٩/١٢ بعد ما شاف كشف ساندي سمير لبيب بدر: «شيل الكلمة دي، وفي حد تاني
 * عنده نفس الحاجة شيلها». الحالة: زيارة ٩٠٠ اتدفع منها ٢٠٠ (عليها ٧٠٠)، ومتابعة
 * صافيها صفر مربوطة بدفعة ٦٠٠ — فـ`visitCreditLines` كانت بتحسب ٦٠٠ − ٠ = «زيادة
 * ٦٠٠» وهي لسه عليها ١٠٠. الدفعة سدّدت دين، ماعملتش زيادة.
 *
 * **مفيش مجموع بيتغيّر:** الرصيد والمدفوع والمتبقي بيتقاسوا هنا كمان عشان يتأكدوا
 * إن اللي اتغيّر هو السطر بس.
 */
class VisitCreditLineTest {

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

        override fun addPatient(p: Patient): Patient { patients.add(p); return p }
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

    /** مستندات ساندي بالحرف من نسخة ٢٩/١٢ ١٢:٢٢. */
    private fun sandi(): MemRepo {
        val r = MemRepo()
        r.patients.add(Patient(pid, "ساندي سمير لبيب بدر"))
        r.visits.add(Visit("v1", pid, at("2026-12-17"), priceOverride = 900.0))
        r.visits.add(Visit("v2", pid, at("2026-12-21"), priceOverride = 0.0))
        r.payments.add(Payment("pay1", pid, 200.0, PayMethod.CASH, at("2026-12-17"), "د. محمود"))
        r.payments.add(
            Payment("pay2", pid, 600.0, PayMethod.CASH, at("2026-12-21"), "د. محمود", visitId = "v2")
        )
        return r
    }

    @Test
    fun `the line disappears while the account still owes money`() {
        val m = Money(sandi())
        assertEquals("عليها ١٠٠", 10000L, m.balance(pid))
        assertTrue(
            "مفيش سطر «زيادة مدفوعة» وهي مدينة — " + m.visitCreditLines(pid),
            m.visitCreditLines(pid).isEmpty()
        )
    }

    @Test
    fun `no total moved — the money reads exactly as before`() {
        val m = Money(sandi())
        assertEquals(90000L, m.charges(pid))
        assertEquals(80000L, m.paid(pid))
        assertEquals(10000L, m.balance(pid))
        assertEquals("عليه 100 ج.م", m.owed(m.balance(pid)))
    }

    @Test
    fun `a real credit still shows, and it is the credit the account actually has`() {
        val r = MemRepo()
        r.patients.add(Patient(pid, "مريض"))
        r.visits.add(Visit("v1", pid, at("2026-12-20"), priceOverride = 100.0))
        r.payments.add(Payment("pay1", pid, 250.0, PayMethod.CASH, at("2026-12-20"), "د. محمود", visitId = "v1"))
        val m = Money(r)
        assertEquals(-15000L, m.balance(pid))
        val lines = m.visitCreditLines(pid)
        assertEquals(1, lines.size)
        assertEquals(15000L, lines.single().excess)
        assertEquals("له 150 ج.م", m.owed(m.balance(pid)))
    }

    @Test
    fun `the line never claims more than the account's credit`() {
        val r = MemRepo()
        r.patients.add(Patient(pid, "مريض"))
        // زيارة صفرية بدفعة ١٠٠ زيادة، وزيارة ٣٠ لسه عليها ٣٠ → صافي الزيادة ٧٠.
        r.visits.add(Visit("v1", pid, at("2026-12-19"), priceOverride = 0.0))
        r.payments.add(Payment("pay1", pid, 100.0, PayMethod.CASH, at("2026-12-19"), "د. محمود", visitId = "v1"))
        r.visits.add(Visit("v2", pid, at("2026-12-20"), priceOverride = 30.0))
        val m = Money(r)
        assertEquals(-7000L, m.balance(pid))
        assertEquals(7000L, m.visitCreditLines(pid).sumOf { it.excess })
    }

    @Test
    fun `two excess visits on a debtor account show nothing`() {
        val r = MemRepo()
        r.patients.add(Patient(pid, "مريض"))
        r.visits.add(Visit("v1", pid, at("2026-12-18"), priceOverride = 0.0))
        r.payments.add(Payment("pay1", pid, 200.0, PayMethod.CASH, at("2026-12-18"), "د. محمود", visitId = "v1"))
        r.visits.add(Visit("v2", pid, at("2026-12-19"), priceOverride = 0.0))
        r.payments.add(Payment("pay2", pid, 300.0, PayMethod.CASH, at("2026-12-19"), "د. محمود", visitId = "v2"))
        r.visits.add(Visit("v3", pid, at("2026-12-20"), priceOverride = 900.0))
        val m = Money(r)
        assertEquals("عليه ٤٠٠", 40000L, m.balance(pid))
        assertTrue(m.visitCreditLines(pid).isEmpty())
    }

    /**
     * الفريم اللي بيتعرض للدكتور: **قبل / بعد** على نفس مستندات ساندي.
     *
     * «قبل» محسوب بالمعادلة القديمة بالحرف (`paid − net` لكل زيارة، من غير بصّ على
     * الحساب) — مش بكود قديم مشغّل. «بعد» هو `visitCreditLines` الجديد. والسطر الأخير
     * بيقيس إن الرصيد ما اتغيّرش.
     */
    @Test
    fun `the before and after frames for the same documents`() {
        val r = sandi()
        val m = Money(r)
        // قبل: نفس معادلة `visitCreditLines` القديمة، سطر لكل زيارة اتدفع عليها أكتر من صافيها.
        val before = r.visitsOf(pid).mapNotNull { v ->
            val paid = m.visitPaid(v)
            val net = m.visitNet(v)
            if (paid - net <= 0L) null else Triple(v, paid, net)
        }
        val beforeTotal = before.sumOf { (it.second - it.third).coerceAtLeast(0L) }
        println("=== قبل ===")
        if (beforeTotal > 0L) println("زيادة مدفوعة على زيارة: " + com.drbadr.myclinic.core.Fmt.money(beforeTotal / 100.0))
        before.forEach { (v, paid, net) ->
            println(
                com.drbadr.myclinic.core.Fmt.date(v.at) + " · اتدفع " +
                    com.drbadr.myclinic.core.Fmt.money(paid / 100.0) + " وصافيها " +
                    com.drbadr.myclinic.core.Fmt.money(net / 100.0)
            )
        }
        println("=== بعد ===")
        val after = m.visitCreditLines(pid)
        if (after.isEmpty()) println("(مفيش سطر زيادة مدفوعة)") else after.forEach { println(it) }
        println("الرصيد: " + m.owed(m.balance(pid)))

        assertTrue("قبل: السطر كان بيطلع ٦٠٠", beforeTotal == 60000L)
        assertTrue("بعد: مفيش سطر", after.isEmpty())
        assertEquals("والحساب زي ما هو", "عليه 100 ج.م", m.owed(m.balance(pid)))
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.ConflictResolve
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.PaymentConflict
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * قرار التعارض: اللي بيتقاس هو **اللي في المستودع بعد الضغطة**، مش إن الكولباك اتنادى.
 *
 * القاعدة اللي بيتحكم عليها الملف ده: دفعة اتسجلت فعلًا ماتختفيش — لا مبلغها، ولا إنها
 * اتسجلت، ولا مين سجّلها. «احتفظ بالتاني» معناها التاني هو الصح، مش إن الأول ماحصلش.
 */
class ConflictResolveTest {

    private val day = LocalDate.of(2026, 12, 28)
    private val at = day.atTime(10, 0).toInstant(java.time.ZoneOffset.UTC)

    /** مستودع في الذاكرة: بيسجّل اللي اتعمل فعلًا، مش النداءات. */
    private class FakeRepo(val pays: MutableList<Payment> = mutableListOf()) : ClinicRepo {
        override fun patients(): List<Patient> = emptyList()
        override fun patient(id: String): Patient? = null
        override fun bookingsOn(date: LocalDate): List<Booking> = emptyList()
        override fun followUps(): List<FollowUp> = emptyList()
        override fun visitsOf(patientId: String): List<Visit> = emptyList()
        override fun paymentsOf(patientId: String): List<Payment> =
            pays.filter { it.patientId == patientId }
        override fun discountsOf(patientId: String): List<Discount> = emptyList()
        override fun services(): List<Service> = emptyList()
        override fun expenses(): List<Expense> = emptyList()
        override fun supplies(): List<Supply> = emptyList()
        override fun prescriptions(): List<Prescription> = emptyList()
        override fun balance(patientId: String): Double = 0.0
        override fun addPatient(p: Patient): Patient = p
        override fun addBooking(b: Booking) {}
        override fun addPayment(p: Payment): WriteReceipt {
            pays.removeAll { it.id == p.id }
            pays.add(p)
            return WriteReceipt("payments", p.id, WriteState.ACKED)
        }
        override fun editPayment(id: String, amount: Double, method: PayMethod): WriteReceipt {
            val i = pays.indexOfFirst { it.id == id }
            if (i < 0) return WriteReceipt("payments", id, WriteState.FAILED)
            pays[i] = pays[i].copy(amount = amount, method = method)
            return WriteReceipt("payments", id, WriteState.ACKED)
        }
        override fun voidPayment(id: String, by: String): WriteReceipt {
            val i = pays.indexOfFirst { it.id == id }
            if (i < 0) return WriteReceipt("payments", id, WriteState.FAILED)
            pays[i] = pays[i].copy(voidedAt = Instant.now(), voidedBy = by)
            return WriteReceipt("payments", id, WriteState.ACKED)
        }
        override fun addVisit(v: Visit) {}
        override fun deletePatient(id: String) {}
    }

    private fun conflict(a: Double, b: Double) = PaymentConflict(
        conflictDocId = "pay1-conflict-1",
        paymentId = "pay1",
        patientId = "p1",
        patientName = "منى",
        bookingId = "b1",
        visitId = "v1",
        amountA = (a * 100).toLong(),
        byA = "د. محمود",
        atA = at.toEpochMilli(),
        amountB = (b * 100).toLong(),
        byB = "المساعد",
        atB = at.plusSeconds(30).toEpochMilli()
    )

    private fun repoWithA() = FakeRepo(
        mutableListOf(
            Payment(
                id = "pay1", patientId = "p1", amount = 200.0, method = PayMethod.INSTAPAY,
                at = at, recordedBy = "د. محمود", visitId = "v1"
            )
        )
    )

    /** «الدفعتين صح»: مستندين، والإجمالي شايل الاتنين. */
    @Test
    fun bothAreRight_keepsTwoDocumentsAndTheTotalHoldsBoth() {
        val repo = repoWithA()
        assertTrue(ConflictResolve.bothAreRight(repo, conflict(200.0, 300.0), "د. محمود"))

        assertEquals("مستندين مش واحد", 2, repo.pays.size)
        assertEquals("الإجمالي شايل الاتنين", 50000L, Money(repo).paid("p1"))
        assertEquals("الطريقة متاخدة من الأصل مش مخمّنة", PayMethod.INSTAPAY,
            repo.pays.first { it.id == "pay1-b" }.method)
        assertNull("مفيش إلغاء في القرار ده", repo.pays.first { it.id == "pay1" }.voidedAt)
    }

    /** «احتفظ بالأول»: المسجّل = A، ومفيش أثر لـB على المستند. */
    @Test
    fun keepFirst_leavesTheStoredStateEqualToA() {
        val repo = FakeRepo(
            mutableListOf(
                Payment(
                    id = "pay1", patientId = "p1", amount = 300.0, method = PayMethod.CASH,
                    at = at, recordedBy = "المساعد", visitId = "v1"
                )
            )
        )
        assertTrue(ConflictResolve.keepFirst(repo, conflict(200.0, 300.0), "د. محمود"))

        assertEquals("مستند واحد بس", 1, repo.pays.size)
        assertEquals("المبلغ اللي في المستودع = A", 20000L, Money(repo).paid("p1"))
        assertNull("مفيش إلغاء", repo.pays.single().voidedAt)
    }

    /** «احتفظ بالتاني»: إجمالي الزيارة = B، وA لسه موجودة وملغاة بمين وإمتى، ومفيش تالتة. */
    @Test
    fun keepSecond_voidsAAndLeavesBWithoutLosingTheRecord() {
        val repo = repoWithA()
        assertTrue(ConflictResolve.keepSecond(repo, conflict(200.0, 300.0), "د. محمود"))

        assertEquals("مستندين: الأصل والتانية — مفيش تالتة", 2, repo.pays.size)
        val a = repo.pays.first { it.id == "pay1" }
        assertNotNull("A لسه في السجل", a)
        assertNotNull("A ملغاة بوقت", a.voidedAt)
        assertEquals("ومين ألغاها", "د. محمود", a.voidedBy)
        assertEquals("ومبلغها زي ما كان", 200.0, a.amount, 0.0)
        assertEquals("B موجودة بمبلغها", 300.0,
            repo.pays.first { it.id == "pay1-b" }.amount, 0.0)
        assertEquals("الإجمالي = B بس", 30000L, Money(repo).paid("p1"))
    }
}

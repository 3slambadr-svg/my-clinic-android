package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.WriteAttempt
import com.drbadr.myclinic.core.newId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * الضغطة التانية = نفس السجل (SPEC 4.3.1 / 5.9).
 *
 * الطبقة اللي بتكتب هي المستودع: `addPayment` / `addBooking` بيكتبوا `set(merge)` على
 * معرّف المستند، والطابور بيعيد نفس المعرّف. يعني التكرار مش ممكن يحصل إلا لو اتنين
 * معرّفين اتولدوا لسجل واحد — وده اللي كان بيحصل لما المعرّف يتولد جوه الضغطة.
 *
 * الاختبار ده بيقيس الاتنين: العطل (معرّف لكل دوسة = دفعتين) والحل (معرّف المحاولة =
 * دفعة واحدة)، من غير إيميولاتور ومن غير UI.
 */
class DuplicateCommitTest {

    private fun repo() = DemoRepo(LocalDate.of(2026, 12, 25))

    private fun pay(id: String, amount: Double = 57.0, patient: String = "p1") =
        Payment(id, patient, amount, PayMethod.CASH, Instant.parse("2026-12-25T10:00:00Z"), "د. محمود")

    @Test
    fun perTapIdsWriteTwoPayments() {
        val repo = repo()
        val before = repo.paymentsOf("p1").size
        // الشكل القديم: معرّف جديد في كل دوسة.
        repo.addPayment(pay(newId("pay")))
        repo.addPayment(pay(newId("pay")))
        assertEquals(
            "المعرّف اللي بيتولد جوه الضغطة بيكتب دفعتين — ده العطل اللي بنقفله.",
            before + 2,
            repo.paymentsOf("p1").size
        )
    }

    @Test
    fun oneAttemptWritesOnePaymentEvenWhenCommittedTwice() {
        val repo = repo()
        val before = repo.paymentsOf("p1").size
        val attempt = WriteAttempt.fresh("pay")

        assertTrue("أول كوميت لازم يمشي", attempt.begin())
        repo.addPayment(pay(attempt.id))
        assertFalse("تاني كوميت لنفس المحاولة لازم يترفض", attempt.begin())

        assertEquals(
            "محاولة واحدة = دفعة واحدة، مهما اتداس على «حفظ».",
            before + 1,
            repo.paymentsOf("p1").size
        )
        assertEquals(1, repo.paymentsOf("p1").count { it.id == attempt.id })
    }

    @Test
    fun oneAttemptWritesOneBookingEvenWhenCommittedTwice() {
        val repo = repo()
        val day = LocalDate.of(2026, 12, 25)
        val before = repo.bookingsOn(day).size
        val attempt = WriteAttempt.fresh("bk")

        assertTrue(attempt.begin())
        repo.addBooking(booking(attempt.id, day))
        if (attempt.begin()) repo.addBooking(booking(attempt.id, day))

        assertEquals("محاولة واحدة = حجز واحد", before + 1, repo.bookingsOn(day).size)
        assertEquals(1, repo.bookingsOn(day).count { it.id == attempt.id })
    }

    @Test
    fun aFailedWriteCanBeRetried() {
        val attempt = WriteAttempt.fresh("pay")
        assertTrue(attempt.begin())
        attempt.end()
        assertTrue("بعد الفشل لازم الدكتور يقدر يجرّب تاني", attempt.begin())
    }

    @Test
    fun theAttemptSurvivesRotation() {
        val attempt = WriteAttempt.fresh("pay")
        attempt.begin()
        val restored = WriteAttempt.restore(attempt.saveState())
        assertEquals("الدوران مابيغيّرش معرّف السجل", attempt.id, restored.id)
        assertTrue("والحارس بيفضل مقفول بعد الدوران", restored.isBusy())
    }

    @Test
    fun oneAttemptWritesOneStorePaymentAndOneExpense() {
        val repo = repo()
        val paysBefore = repo.storePaysOf("st1").size
        val expBefore = repo.expenses().size
        val attempt = WriteAttempt.fresh("sp")

        assertTrue(attempt.begin())
        repo.addStorePay("st1", 300.0, "2026-12-25", "قفازات", attempt.id)
        if (attempt.begin()) repo.addStorePay("st1", 300.0, "2026-12-25", "قفازات", attempt.id)

        assertEquals("محاولة واحدة = دفعة استور واحدة", paysBefore + 1, repo.storePaysOf("st1").size)
        assertEquals("ومصروفها واحد كمان", expBefore + 1, repo.expenses().size)
        assertEquals(1, repo.storePaysOf("st1").count { it.id == attempt.id })
    }

    @Test
    fun aStorePaymentWithoutAnAttemptStillWrites() {
        // المنادين القدام بيبعتوا أربعة أرچيومنتس، ولازم يفضلوا شغالين.
        val repo = repo()
        val before = repo.storePaysOf("st1").size
        repo.addStorePay("st1", 120.0, "2026-12-25", "")
        assertEquals(before + 1, repo.storePaysOf("st1").size)
    }

    private fun booking(id: String, day: LocalDate) = Booking(
        id = id,
        patientId = "p1",
        patientName = "أحمد محمود",
        date = day,
        at = Instant.parse("2026-12-25T14:00:00Z")
    )
}

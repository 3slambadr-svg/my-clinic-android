package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Store
import com.drbadr.myclinic.core.ReadOnlyWriteRefused
import com.drbadr.myclinic.core.Visit
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * نسخة القراءة فقط: كل كتابة بترمي، والرسالة بتسمّي البناء.
 *
 * الاختبار بيبني المستودع من غير Firebase ولا مفتاح ولا مشروع: حقل السحابة بيتفتح عند
 * أول استخدام بس، والرفض بيحصل قبله. يعني الرفض ده بيتثبت في CI من غير ما يقرب من
 * بيانات العيادة الحقيقية، ومن غير جهاز.
 *
 * المغطى هنا: set/merge (كل كتابة عدّت من write)، الحذف المباشر (دفعة)، الدفعة اللي
 * بتمسح مريض وكل مجموعاته، وإعادة الإرسال اللي بتفتح الطابور. اللي مش مغطى هنا:
 * حارس OutboxWorker نفسه، لأنه سطر واحد بيقرا BuildConfig.READ_ONLY، والبناء التجريبي
 * اللي الاختبارات بتشتغل عليه علمه false. الحارس ده بيتأكد بالتجميع مش بالاختبار.
 */
class ReadOnlyTest {

    private fun refuses(what: String, block: () -> Unit) {
        try {
            block()
            fail("«$what» كتب في نسخة القراءة فقط — ده ممنوع")
        } catch (e: ReadOnlyWriteRefused) {
            val msg = e.message ?: ""
            assertTrue("the refusal must name the build: $msg", msg.contains("readonly"))
            assertTrue("the refusal must say it in his language: $msg", msg.contains("قراءة فقط"))
        }
    }

    @Test
    fun everyWritePathRefuses() {
        val repo = FirestoreRepo("test-uid", readOnly = true, canBrowsePatients = true)
        val at = Instant.now()
        val today = LocalDate.now()

        refuses("addPatient") { repo.addPatient(Patient("p1", "اسم تجريبي", "01000000000")) }
        refuses("addBooking") { repo.addBooking(Booking("b1", "p1", "اسم تجريبي", today, at)) }
        refuses("addVisit") { repo.addVisit(Visit("v1", "p1", at)) }
        refuses("addPayment") {
            repo.addPayment(Payment("pay1", "p1", 50.0, PayMethod.entries.first(), at, "test"))
        }
        refuses("deletePayment") { repo.deletePayment("pay1") }
        refuses("deletePatient") { repo.deletePatient("p1") }
        // الكتابات الجديدة: خصم، مسح خصم، متابعة، وتعديل فلوس زيارة — كلها لازم ترفض
        // في نسخة القراءة فقط قبل ما تلمس المرآة أو الطابور، زي اللي قبلها بالظبط.
        refuses("addDiscount") {
            repo.addDiscount(Discount("d1", "p1", 50.0, "2026-12-24", "", ""))
        }
        refuses("deleteDiscount") { repo.deleteDiscount("d1") }
        refuses("addFollowUp") {
            repo.addFollowUp(FollowUp("f1", "p1", "اسم تجريبي", today, everyDays = 7))
        }
        refuses("setVisitPrice") { repo.setVisitPrice("v1", 100.0, 0.0) }
        // المستلزمات: استور، دفعة استور (بمصروفها)، مسحها، طلب البند، ونقله.
        refuses("setBookingStatus") { repo.setBookingStatus("b1", "arrived") }
        refuses("addExpense") { repo.addExpense(com.drbadr.myclinic.core.Expense("e1", "كهربا", 100.0, at)) }
        refuses("updatePatient") { repo.updatePatient(Patient("p1", "اسم تاني", "01000000000")) }
        refuses("addStore") { repo.addStore(Store("st1", "استور تجريبي", "01000000000", 0.0)) }
        refuses("addStorePay") { repo.addStorePay("st1", 100.0, "2026-12-24", "") }
        // نص رسالة المستلزمات: كتابة على مستند العيادة، فلازم ترفض زي أي كتابة تانية.
        refuses("saveSupplyTemplate") { repo.saveSupplyTemplate("نص تجريبي") }
        refuses("deleteStorePay") { repo.deleteStorePay("sp1") }
        refuses("markSupplyOrdered") { repo.markSupplyOrdered("sup1", Instant.now()) }
        refuses("setSupplyStore") { repo.setSupplyStore("sup1", "st1") }
        refuses("retryWrite") { repo.retryWrite("payments", "pay1") }
    }

    @Test
    fun theRefusalLeavesTheMirrorAlone() {
        val repo = FirestoreRepo("test-uid", readOnly = true, canBrowsePatients = true)
        runCatching { repo.addPatient(Patient("p1", "اسم تجريبي", "01000000000")) }
        assertTrue("a refused write must not appear in the mirror", repo.patients().isEmpty())
    }

    @Test
    fun readsStillWorkInTheReadOnlyBuild() {
        val repo = FirestoreRepo("test-uid", readOnly = true, canBrowsePatients = true)
        assertTrue(repo.patients().isEmpty())
        assertTrue(repo.paymentsOf("p1").isEmpty())
        assertTrue(repo.balance("p1") == 0.0)
    }
}

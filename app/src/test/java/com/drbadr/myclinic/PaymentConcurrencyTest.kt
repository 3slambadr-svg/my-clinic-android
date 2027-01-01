package com.drbadr.myclinic

import com.drbadr.myclinic.core.PAYMENT_CONFLICT_KIND
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.PaymentOutcome
import com.drbadr.myclinic.core.RowFields
import com.drbadr.myclinic.core.paymentStep
import com.drbadr.myclinic.core.rowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الدفعة المتزامنة: نفس المستند بيتكتب من جهازين في نفس اللحظة.
 *
 * القاعدة ([paymentStep]) هي نفسها اللي `paymentTransaction` بتنفّذها جوه الـtransaction
 * الحقيقي، واللي الطابور بيستعملها وهو بيفرّغ (`OutboxWorker` → `writePaymentOnce`).
 * الملف ده بيحكم على القاعدة نفسها؛ الحارس على Firestore الحقيقي بيتقاس في
 * `offline-harness` (سيناريو P1/P2) على `FirestoreRepo.addPayment` بنسختين من المستودع
 * = جهازين.
 *
 * اللي ممنوع يحصل، وكل تست هنا بيثبّت واحد منه:
 * - مبلغ يتكتب فوق مبلغ تاني في صمت (فلوس تختفي).
 * - نفس الدفعة تتسجل مرتين (فلوس تتضاعف).
 * - تعارض يعدّي من غير سجل (محدش يسأل الدكتور).
 */
class PaymentConcurrencyTest {

    @Test
    fun `an empty document is written`() {
        assertEquals(
            PaymentOutcome.WROTE,
            paymentStep(exists = false, storedAmount = 0.0, storedBy = "", incomingAmount = 200.0, incomingBy = "د/إسلام")
        )
    }

    @Test
    fun `the same payment arriving twice is written once`() {
        // إعادة محاولة من نفس الجهاز، أو نفس الدفعة من نفس اللي سجّلها.
        assertEquals(
            PaymentOutcome.ALREADY,
            paymentStep(exists = true, storedAmount = 200.0, storedBy = "د/إسلام", incomingAmount = 200.0, incomingBy = "د/إسلام")
        )
    }

    @Test
    fun `a second amount on the same document is a conflict, never an overwrite`() {
        assertEquals(
            PaymentOutcome.CONFLICT,
            paymentStep(exists = true, storedAmount = 200.0, storedBy = "د/إسلام", incomingAmount = 300.0, incomingBy = "د/إسلام")
        )
    }

    @Test
    fun `the same amount from a different recorder is still a conflict`() {
        // مفيش «قريب كفاية»: المبلغ واحد بس اللي سجّله مختلف — القرار للدكتور، مش للتطبيق.
        assertEquals(
            PaymentOutcome.CONFLICT,
            paymentStep(exists = true, storedAmount = 200.0, storedBy = "د/إسلام", incomingAmount = 200.0, incomingBy = "مساعد")
        )
    }

    @Test
    fun `an amount coming back as a different number of piasters is a conflict`() {
        assertEquals(
            PaymentOutcome.CONFLICT,
            paymentStep(exists = true, storedAmount = 200.0, storedBy = "د/إسلام", incomingAmount = 200.5, incomingBy = "د/إسلام")
        )
    }

    @Test
    fun `nothing in the guard can write over an existing amount`() {
        // كل الحالات اللي المستند فيها موجود: مفيش ولا واحدة اسمها «اكتب المبلغ الجديد».
        val existing = listOf(
            paymentStep(exists = true, storedAmount = 200.0, storedBy = "أ", incomingAmount = 200.0, incomingBy = "أ"),
            paymentStep(exists = true, storedAmount = 200.0, storedBy = "أ", incomingAmount = 300.0, incomingBy = "أ"),
            paymentStep(exists = true, storedAmount = 200.0, storedBy = "أ", incomingAmount = 200.0, incomingBy = "ب"),
            paymentStep(exists = true, storedAmount = 0.0, storedBy = "", incomingAmount = 200.0, incomingBy = "أ")
        )
        assertEquals(
            "الحالات كلها لازم تكون ALREADY أو CONFLICT",
            listOf(PaymentOutcome.ALREADY, PaymentOutcome.CONFLICT, PaymentOutcome.CONFLICT, PaymentOutcome.CONFLICT),
            existing
        )
    }

    // ---------------------------------------------------------------- مستند التعارض

    /** مستند زي ما السحابة بترجّعه: خريطة حقول، من غير Firebase. */
    private class Doc(private val fields: Map<String, Any?>) : RowFields {
        override fun any(k: String): Any? = fields[k]
        override fun has(k: String): Boolean = fields.containsKey(k)
    }

    @Test
    fun `a conflict document is not a payment row`() {
        // مستند التعارض بيتكتب جوّه مجموعة `payments`، ومالوش amount ولا date. من غير
        // الفلتر كان بيتقرا صف دفعة بصفر جنيه وتاريخ ١٩٧٠ على أي جهاز بيفتح بعد التعارض.
        val conflict = Doc(
            mapOf(
                "kind" to PAYMENT_CONFLICT_KIND,
                "paymentId" to "pay-1",
                "patientId" to "p1",
                "existingAmount" to 200.0,
                "incomingAmount" to 300.0,
                "resolved" to false
            )
        )
        assertNull("مستند التعارض مايتقراش دفعة", rowOf("payments", "pay-1-conflict-x", conflict))
    }

    @Test
    fun `a real payment document still parses`() {
        val payment = Doc(
            mapOf(
                "patientId" to "p1",
                "amount" to 200.0,
                "method" to "كاش",
                "date" to "2026-12-29",
                "by" to "د/إسلام",
                "visitId" to "v1"
            )
        )
        val row = rowOf("payments", "pay-1", payment)
        assertNotNull("الدفعة الحقيقية لازم تفضل صف", row)
        assertTrue(row is Payment)
        assertEquals(200.0, (row as Payment).amount, 0.001)
        assertEquals("v1", row.visitId)
    }
}

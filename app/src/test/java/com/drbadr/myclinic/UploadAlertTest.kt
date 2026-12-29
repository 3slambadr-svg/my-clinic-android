package com.drbadr.myclinic

import com.drbadr.myclinic.core.Audit
import com.drbadr.myclinic.core.UploadAlert
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * حدث «بيانات لسه ماطلعتش للسحابة» اللي بيتكتب في Firestore.
 *
 * اللي بيتقاس هنا هو القواعد اللي بتخلي التنبيه مفيد مش مزعج: **مفيش كتابة قبل ما
 * الطابور يبقى واقف فعلًا**، و**واحدة لكل حلقة** مش واحدة لكل محاولة، والمستند في
 * نفس مكان أحداث [Audit] وبشكلها، والسطر مافيهوش غير عدّ وعمر.
 *
 * اللي مش بيتقاس هنا (ومحتاج جهاز): إن الكتابة نفسها بتوصل للسحابة، وإن قواعد
 * Firestore بتسمح بيها. ده بيبان من سجل الأخطاء على التليفون.
 */
class UploadAlertTest {

    @Test
    fun nothingIsWrittenBeforeTheQueueIsActuallyStuck() {
        // طابور فاضي: مفيش حدث ومفيش علامة.
        assertFalse(UploadAlert.shouldWrite(0, UploadAlert.STUCK_MS * 2, ""))
        // محاولة فشلت ولسه بتتعاد: مش مشكلة لسه.
        assertFalse(UploadAlert.shouldWrite(3, UploadAlert.STUCK_MS - 1, ""))
        // عدّى الـ١٥ دقيقة ومفيش حلقة مفتوحة: يتكتب.
        assertTrue(UploadAlert.shouldWrite(3, UploadAlert.STUCK_MS, ""))
    }

    @Test
    fun oneEventPerEpisodeNotOnePerAttempt() {
        // الحلقة مفتوحة: كل محاولة بعد كده في نفس الحلقة مابتكتبش حاجة، مهما طال الوقت
        // ومهما اتغيّر عدد البنود.
        assertFalse(UploadAlert.shouldWrite(3, UploadAlert.STUCK_MS * 4, "ep-1"))
        assertFalse(UploadAlert.shouldWrite(9, UploadAlert.STUCK_MS * 40, "ep-1"))
    }

    @Test
    fun theLineCarriesACountAndAnAgeAndNothingElse() {
        assertEquals(
            "3 تسجيل لسه على التليفون · أقدمهم من 25 دقيقة",
            UploadAlert.line(3, 25)
        )
        // ولا مبلغ ولا اسم: نفس قاعدة نص التنبيه المحلي.
        assertFalse(UploadAlert.line(3, 25).contains("ج.م"))
        assertEquals("1 تسجيل لسه على التليفون · أقدمهم من 0 دقيقة", UploadAlert.line(1, 0))
    }

    @Test
    fun theEventLandsWhereTheOtherEventsLand() {
        // نفس مجموعة Audit بالحرف. لو حد غيّر واحدة منهم، التست ده بيفشل قبل
        // ما سكريبت تلجرام يبقى أعمى.
        assertEquals(Audit.COLLECTION, UploadAlert.COLLECTION)
    }

    @Test
    fun theKindCannotBeMistakenForAnotherEvent() {
        val others = listOf(
            Audit.KIND_SCREEN,
            Audit.KIND_DELETE,
            Audit.KIND_BOOKING_DELETE,
            Audit.KIND_PAYMENT_DELETE
        )
        assertFalse(others.contains(UploadAlert.KIND))
    }

    @Test
    fun theDocumentIdIsStablePerEpisode() {
        // نفس الحلقة = نفس المستند، فإعادة الكتابة بتستبدل مش بتكرر.
        assertEquals(UploadAlert.docId("u1", "ep1"), UploadAlert.docId("u1", "ep1"))
        assertTrue(UploadAlert.docId("u1", "ep1").startsWith("u1_up_"))
        // حلقتين مختلفتين = مستندين مختلفين.
        assertFalse(UploadAlert.docId("u1", "ep1") == UploadAlert.docId("u1", "ep2"))
    }
}

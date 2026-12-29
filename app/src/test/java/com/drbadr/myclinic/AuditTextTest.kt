package com.drbadr.myclinic

import com.drbadr.myclinic.core.Audit
import com.drbadr.myclinic.core.AuditText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * نص إشعار المسح: إيه اللي بيبان على الشاشة، وإيه اللي بيتسجل في السجل.
 *
 * الدكتور طلب ٢٨/١٢ إن مسح الحجز ومسح الدفعة يوصلوه، وطلب كمان (28/12 23:34) إن
 * كل إشعار يقول هو إيه ومين عمل إيه: **«مسح ملف — منى» / «مسحه سارة»**. الاسم كان
 * محبوس في السجل، والسطر كان بيقول «افتح التنبيهات للتفاصيل».
 *
 * والمبلغ بيفضل في سطر السجل المحلي بس — رقم فلوس مش لازم يعدّي في نص إشعار.
 */
class AuditTextTest {

    @Test
    fun everyDeleteNamesWhatWasDeletedAndWhose() {
        assertEquals("مسح ملف — منى", AuditText.title(Audit.KIND_DELETE, "منى"))
        assertEquals("مسح حجز — منى", AuditText.title(Audit.KIND_BOOKING_DELETE, "منى"))
        assertEquals("مسح دفعة — منى", AuditText.title(Audit.KIND_PAYMENT_DELETE, "منى"))
    }

    @Test
    fun aMissingNameIsSaidNotLeftBlank() {
        assertEquals("مسح ملف — من غير اسم", AuditText.title(Audit.KIND_DELETE, ""))
    }

    @Test
    fun theVisibleBodyNamesWhoDeletedIt() {
        assertEquals("مسحه سارة", AuditText.body("سارة"))
        // مفيش «افتح التنبيهات للتفاصيل» في أي مسار: اللي مش معروف بيتشال.
        assertEquals("", AuditText.body(""))
    }

    @Test
    fun theLogLineCarriesWhatWasDeleted() {
        val (title, body) = AuditText.detail(Audit.KIND_BOOKING_DELETE, "منى", "سارة", "")
        assertEquals("حجز اتمسح: منى", title)
        assertEquals("مسحه: سارة", body)
    }

    @Test
    fun aDeletedPaymentCarriesTheAmountInTheLogOnly() {
        val (title, body) = AuditText.detail(Audit.KIND_PAYMENT_DELETE, "منى", "سارة", "1,250 ج.م")
        assertEquals("دفعة اتمسحت: منى", title)
        assertTrue("المبلغ في السجل", body.contains("1,250 ج.م"))
        assertTrue("ومين مسحها", body.contains("سارة"))
        assertFalse(
            "ونص الإشعار اللي بيبان على الشاشة مافيهوش المبلغ",
            AuditText.body("سارة").contains("1,250")
        )
    }
}

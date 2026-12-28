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
 * الدكتور طلب ٢٨/١٢ إن مسح الحجز ومسح الدفعة يوصلوه. القاعدة زي باقي الإشعارات:
 * الشاشة المقفولة مافيهاش اسم مريض ولا مبلغ، والاسم والمبلغ في سطر السجل المحلي
 * على جهاز المدير — والسجل ده للمدير بس.
 */
class AuditTextTest {

    @Test
    fun everyDeleteHasItsOwnTitle() {
        assertEquals("ملف مريض اتمسح", AuditText.title(Audit.KIND_DELETE))
        assertEquals("حجز اتمسح", AuditText.title(Audit.KIND_BOOKING_DELETE))
        assertEquals("دفعة اتمسحت", AuditText.title(Audit.KIND_PAYMENT_DELETE))
    }

    @Test
    fun theVisibleBodyNamesTheAssistantAndNothingElse() {
        val body = AuditText.body("سارة")
        assertTrue(body.contains("سارة"))
        assertFalse("مفيش رقم في نص الإشعار: $body", body.any { it.isDigit() })
        assertFalse("مفيش كلمة فلوس: $body", body.contains("ج.م"))
        // ومفيش اسم مريض: الدالة مابتديهاش اسم مريض أصلاً.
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

    @Test
    fun aMissingNameIsSaidNotLeftBlank() {
        val (title, _) = AuditText.detail(Audit.KIND_DELETE, "", "سارة", "")
        assertEquals("ملف مريض اتمسح: من غير اسم", title)
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.EventDetails
import com.drbadr.myclinic.core.Role
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * **قرار الدكتور 28/12: «مش بيشوف المبالغ».**
 *
 * ده بيلغي القاعدة القديمة من 21/12 اللي كانت بتدي المساعد المبلغ في إشعار الدفعة.
 * السطر اللي كان بيعمل كده هو `return title to paid` في `EventDetails.payment` — يعني
 * نص الإشعار عند المساعد كان **المبلغ لوحده**، من غير كلمة حواليه.
 *
 * والتست ده بيقيس النص المخزّن نفسه، مش الشاشة: `NotificationsPage` بتقرا اللي اتخزن،
 * فلو الرقم اتخزن، إخفاؤه في الشاشة مايمنعش إنه على الجهاز.
 */
class EventDetailsMoneyTest {

    private fun body(role: Role) =
        EventDetails.payment(role, "منى", "1,250 ج.م", "كاش", "سارة").second

    @Test
    fun anAssistantGetsNoAmountAtAll() {
        val b = body(Role.ASSISTANT)
        assertFalse("نص الإشعار عند المساعد فيه مبلغ: $b", b.contains("ج.م"))
        assertFalse("نص الإشعار عند المساعد فيه رقم: $b", b.any { it.isDigit() })
        assertTrue("المساعد لازم يعرف مين سجّلها", b.contains("سارة"))
    }

    @Test
    fun theDoctorStillSeesTheWholeLine() {
        val b = body(Role.ADMIN)
        assertTrue("الدكتور لازم يشوف المبلغ: $b", b.contains("1,250 ج.م"))
        assertTrue("والطريقة: $b", b.contains("كاش"))
        assertTrue("ومين سجّلها: $b", b.contains("سارة"))
    }

    @Test
    fun theTitleStillNamesThePatientForBoth() {
        val t = EventDetails.payment(Role.ASSISTANT, "منى", "1,250 ج.م", "كاش", "").first
        assertTrue("اسم المريض في العنوان: $t", t.contains("منى"))
    }
}

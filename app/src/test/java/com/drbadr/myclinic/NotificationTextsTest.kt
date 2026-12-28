package com.drbadr.myclinic

import com.drbadr.myclinic.core.EventDetails
import com.drbadr.myclinic.core.NotifyText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * **الستة اللي طلبهم الدكتور 28/12 23:34، بالنص:**
 *
 * ```
 * حجز جديد — الاسم      / الخدمة · المبلغ · الوقت · سجّله فلان
 * دفعة جديدة — الاسم    / المبلغ · الطريقة · سجّلها فلان
 * خصم — الاسم           / المبلغ · سجّله فلان
 * تعديل ملف — الاسم     / عدّله فلان
 * مسح ملف — الاسم       / مسحه فلان
 * مديونية — الاسم       / المبلغ · متأخر N يوم
 * ```
 *
 * والقواعد اللي معاهم: معلومة مش موجودة بتتشال من السطر (مش «null» ولا فاصل فاضي)،
 * ومفيش «افتح التطبيق للتفاصيل» في أي مسار، والأرقام بصيغة التطبيق (`Fmt.money`).
 *
 * التستات دي بتقيس **النص المخزّن** نفسه — يعني اللي بيتسجل في السجل واللي بيروح
 * للإشعار، لأنهم بقوا سطر واحد (`f67abfa`).
 */
class NotificationTextsTest {

    /** أي نص إشعار: مفيش null، مفيش وعد بتفاصيل، مفيش فاصل فاضي أو معلّق. */
    private fun clean(text: String) {
        assertFalse("فيه null: $text", text.contains("null"))
        assertFalse("فيه وعد بتفاصيل: $text", text.contains("افتح التطبيق"))
        assertFalse("فيه وعد بتفاصيل: $text", text.contains("افتح التنبيهات"))
        assertFalse("فاصل فاضي: $text", text.contains("·  ·"))
        assertFalse("فاصل معلّق في الأول: $text", text.startsWith("·"))
        assertFalse("فاصل معلّق في الآخر: $text", text.endsWith("·"))
    }

    @Test
    fun a_booking_says_the_service_the_amount_the_time_and_who() {
        val (title, body) = EventDetails.booking(true, "منى", "29/12/2026", "16:30", "حشو", "أحمد", "400 ج.م")
        assertEquals("حجز جديد — منى", title)
        clean(title)
        clean(body)
        // الترتيب اللي طلبه: الخدمة، المبلغ، الوقت، ومين سجّله (والتاريخ في الأول).
        val service = body.indexOf("حشو")
        val amount = body.indexOf("400 ج.م")
        val time = body.indexOf("4:30")
        val who = body.indexOf("سجّله أحمد")
        assertTrue("الخدمة قبل المبلغ: $body", service in 0 until amount)
        assertTrue("المبلغ قبل الوقت: $body", amount < time)
        assertTrue("الوقت قبل الاسم: $body", time < who)
    }

    @Test
    fun the_assistant_gets_the_service_and_the_time_but_no_money() {
        val body = EventDetails.booking(false, "منى", "29/12/2026", "16:30", "حشو", "أحمد", "400 ج.م").second
        clean(body)
        assertFalse("مفيش مبلغ عند المساعد: $body", body.contains("ج.م"))
        assertTrue("والخدمة موجودة: $body", body.contains("حشو"))
    }

    @Test
    fun a_booking_without_a_price_says_nothing_about_money() {
        val body = EventDetails.booking(true, "منى", "29/12/2026", "16:30", "حشو", "أحمد", "").second
        clean(body)
        assertFalse("مفيش «0 ج.م» في حجز من غير سعر: $body", body.contains("ج.م"))
    }

    @Test
    fun a_booking_with_nothing_but_a_name_still_reads() {
        val (title, body) = EventDetails.booking(true, "منى", "", "", "", "")
        assertEquals("حجز جديد — منى", title)
        assertEquals("", body)
        val anonymous = EventDetails.booking(true, "", "", "", "", "")
        assertEquals("حجز جديد — حجز من غير اسم", anonymous.first)
        clean(anonymous.first)
    }

    @Test
    fun a_payment_says_the_amount_the_method_and_who() {
        val (title, body) = EventDetails.payment(true, "منى", "1,250 ج.م", "كاش", "سارة")
        assertEquals("دفعة جديدة — منى", title)
        assertEquals("1,250 ج.م · كاش · سجّلها سارة", body)
        clean(body)
    }

    @Test
    fun a_payment_with_no_method_leaves_it_out() {
        val body = EventDetails.payment(true, "منى", "400 ج.م", "", "سارة").second
        assertEquals("400 ج.م · سجّلها سارة", body)
        clean(body)
    }

    @Test
    fun the_push_path_never_promises_details_it_does_not_have() {
        for (kind in listOf(NotifyText.KIND_BOOKING, NotifyText.KIND_PAYMENT, NotifyText.KIND_EVENT, "")) {
            val (title, body) = NotifyText.forKind(kind, "منى")
            clean(title)
            clean(body)
            assertTrue("السطر بيقول مين: $title / $body", body.contains("منى"))
        }
        assertEquals("سجّلها: أحمد", NotifyText.forKind(NotifyText.KIND_PAYMENT, "أحمد").second)
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.AlertText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * نص التنبيه اللي بيروح تلجرام — **نفس صيغة السكريبت** اللي الدكتور بعتها ٣٠/١٢.
 *
 * التست ده هو العقد: لو حد غيّر ترتيب الأجزاء أو ساب ` · ` زيادة، الجروب هتشوف شكل
 * مختلف من المسارين وده اللي بنمنعه.
 */
class AlertTextTest {

    @Test
    fun a_booking_reads_like_the_script() {
        val text = AlertText.booking(
            name = "مريم", service = "حشو", price = 1200.0, discount = 100.0,
            time = "19:40", date = "2026-12-30", by = "منى"
        )
        assertEquals(
            "<b>حجز جديد</b>\n" +
                "مريم · حشو · <b>1,200</b> ج.م · خصم <b>100</b> ج.م · 7:40 م · 30/12\n" +
                "سجّله منى",
            text
        )
    }

    @Test
    fun empty_parts_are_dropped_and_no_separator_is_left_behind() {
        val text = AlertText.booking(
            name = "مريم", service = "", price = null, discount = null,
            time = "", date = "2026-12-30", by = ""
        )
        assertEquals("<b>حجز جديد</b>\nمريم · 30/12", text)
        assertFalse("مفيش « · » زيادة: $text", text.contains("·  ·"))
        assertFalse("مفيش سطر فاضي", text.contains("\n\n"))
    }

    @Test
    fun a_payment_reads_like_the_script() {
        assertEquals(
            "<b>دفعة جديدة</b>\nمريم · <b>500</b> ج.م · كاش · 30/12\nسجّلها منى",
            AlertText.payment("مريم", 500.0, "كاش", "2026-12-30", "منى")
        )
    }

    @Test
    fun a_discount_reads_like_the_script() {
        assertEquals(
            "<b>خصم</b>\nمريم · <b>150.50</b> ج.م · 30/12",
            AlertText.discount("مريم", 150.5, "2026-12-30")
        )
    }

    @Test
    fun patient_lines_match_the_script() {
        assertEquals("<b>ملف مريض جديد</b>\nسارة", AlertText.patientNew("سارة"))
        assertEquals("<b>تعديل في ملف مريض</b>\nسارة", AlertText.patientEdit("سارة"))
    }

    @Test
    fun markup_characters_become_entities() {
        val text = AlertText.patientNew("A & B <script>")
        assertTrue("الشرطة والزاوية متعمول لهم escape: $text", text.contains("A &amp; B &lt;script&gt;"))
    }

    @Test
    fun money_has_thousands_separators_and_no_decimals_when_whole() {
        assertEquals("1,200", AlertText.money(1200.0))
        assertEquals("1,200.50", AlertText.money(1200.5))
        assertEquals("", AlertText.money(0.0))
        assertEquals("", AlertText.money(null))
        assertEquals("", AlertText.money(Double.NaN))
    }

    @Test
    fun the_clock_is_twelve_hour_with_arabic_meridiem() {
        assertEquals("7:40 م", AlertText.time12("19:40"))
        assertEquals("12:05 ص", AlertText.time12("00:05"))
        assertEquals("12:00 م", AlertText.time12("12:00"))
        assertEquals("9:30 ص", AlertText.time12("09:30"))
        assertEquals("", AlertText.time12(""))
        // موبايل عربي بيكتب أرقام عربية في حقل الوقت — لازم تتقرا صح مش تطلع صفر.
        assertEquals("7:40 م", AlertText.time12("١٩:٤٠"))
    }
}

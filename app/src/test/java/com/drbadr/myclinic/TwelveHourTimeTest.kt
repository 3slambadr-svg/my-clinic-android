package com.drbadr.myclinic

import com.drbadr.myclinic.core.EventDetails
import com.drbadr.myclinic.core.Fmt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.Locale

/**
 * الوقت 12 ساعة بص/م في كل حاجة — الفحص اللي كان ناقص.
 *
 * **ليه مش بحث في الكود:** البحث عن «24» أو regex بيقبل «16» مايمسكش وقت 24 ساعة
 * أبدًا، فالنتيجة الفاضية منه مابتثبتش حاجة. اللي هنا بيشغّل **دالة التنسيق
 * الحقيقية** ([Fmt]) على كل دقيقة في اليوم، والحكم **مطابقة كاملة** لشكل
 * 12 ساعة: ساعة 1..12 + «:» + دقيقتين + مسافة غير قابلة للكسر + ص/م.
 *
 * وأي شاشة بتطبع وقت لازم تعدّي من هنا: `Fmt.time` · `Fmt.dateTime` ·
 * `Fmt.timeInText` (نص «HH:mm» جاي من مستند الصفحة) · `Fmt.stamp` (نص ISO من درايف).
 * الشاشات اللي بتطبع تاريخ بس (ملف المريض، كشف الحساب، التقارير، ورقة الروشتة)
 * مالهاش ساعة أصلًا — ودي حالتها في `gate/check_12h.py`.
 */
class TwelveHourTimeTest {

    /** 4:30 م · 12:05 ص — المسافة قبل ص/م غير قابلة للكسر (SPEC 107). */
    private val twelve = Regex("^(1[0-2]|[1-9]):[0-5][0-9]\\u00A0[صم]$")

    private fun at(hour: Int, minute: Int): Instant =
        LocalDate.of(2026, 12, 29).atTime(hour, minute).atZone(ZoneId.systemDefault()).toInstant()

    private fun want(hour: Int, minute: Int): String {
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val mm = if (minute < 10) "0$minute" else minute.toString()
        return "$h12:$mm\u00A0" + if (hour < 12) "ص" else "م"
    }

    @Test
    fun everyMinuteOfTheDayPrintsTwelveHourTime() {
        for (h in 0..23) for (m in 0..59) {
            val t = at(h, m)
            val clock = Fmt.time(t)
            assertTrue("Fmt.time($h:$m) = «$clock» — مش ساعة 12 بص/م", twelve.matches(clock))
            assertEquals("Fmt.time($h:$m)", want(h, m), clock)
            if (h >= 13) {
                assertTrue("Fmt.time($h:$m) = «$clock» — فيه ساعة 24", !clock.contains("$h:"))
            }
            assertTrue(
                "Fmt.dateTime($h:$m) = «${Fmt.dateTime(t)}» — الوقت جوه التاريخ مش 12 ساعة",
                Fmt.dateTime(t).endsWith(" " + want(h, m))
            )
        }
    }

    @Test
    fun aClockWrittenByThePageIsReadBackAsTwelveHour() {
        // حقل `time` في مستند الحجز بيتكتب «HH:mm» (الصفحة بتقراه كده) — واللي
        // بيتعرض للدكتور لازم يكون 12 ساعة.
        for (h in 0..23) for (m in intArrayOf(0, 5, 9, 30, 59)) {
            val raw = String.format(Locale.US, "%02d:%02d", h, m)
            val got = Fmt.timeInText(raw)
            assertTrue("Fmt.timeInText($raw) = «$got» — مش 12 ساعة", twelve.matches(got))
            assertEquals("Fmt.timeInText($raw)", want(h, m), got)
        }
        // التواريخ والفلوس مابتدخلش على الخط.
        assertEquals("16/12/2026", Fmt.timeInText("16/12/2026"))
        assertEquals("1,250", Fmt.timeInText("1,250"))
        assertEquals("24:00", Fmt.timeInText("24:00"))
    }

    @Test
    fun aDriveTimestampIsReadAsTwelveHour() {
        for (h in 0..23) {
            val iso = String.format(Locale.US, "2026-12-29T%02d:42:11+02:00", h)
            val inst = OffsetDateTime.parse(iso).toInstant()
            assertEquals("Fmt.stamp($iso)", Fmt.date(inst) + " " + Fmt.time(inst), Fmt.stamp(iso))
        }
    }

    @Test
    fun theBookingLineInTheLogAndTheNotificationIsTwelveHour() {
        for (raw in listOf("16:30", "00:05", "12:00", "23:59", "09:05")) {
            val h = raw.substring(0, 2).toInt()
            val m = raw.substring(3, 5).toInt()
            val (_, line) = EventDetails.booking(
                canSeeMoney = true, name = "أحمد محمود", day = "29/12/2026",
                time = raw, service = "حشو", by = "سارة", price = "500 ج.م"
            )
            assertTrue("سطر الحجز ($raw) = «$line» — الوقت مش 12 ساعة", line.contains(want(h, m)))
            // «12:00» و«09:05» شكلهم واحد في 12 و24 ساعة، فالحكم عليهم بالساعة
            // اللي لازم تتقلب بس: 16:30 و00:05 و23:59.
            if (h >= 13 || h == 0) {
                assertTrue("سطر الحجز ($raw) = «$line» — الوقت الخام 24 ساعة ظاهر", !line.contains(raw))
            }
        }
    }
}

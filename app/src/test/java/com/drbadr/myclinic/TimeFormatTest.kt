package com.drbadr.myclinic

import com.drbadr.myclinic.core.Fmt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * وقت 12 ساعة بـ ص/م — الشرط اللي الدكتور طلبه على الصفحة والتطبيق (SPEC 107، 21/12).
 *
 * الاختبار ده موجود عشان اختبار الجهاز `BidiAndFormatTest` كان بيرفض «4:00 م» وهو 12 ساعة:
 * المسافة اللي قبل ص/م في `Fmt.time` غير قابلة للكسر (U+00A0)، والصفحة بتكتب نفس الحرف
 * في `fmtTime` — يعني الوقتين متطابقين، والنمط هو اللي كان غلط. والشرط نفسه (مفيش ساعة
 * فوق 12) ماكانش متقاس أصلاً: `\d{1,2}` بتقبل «16:00».
 *
 * فالتثبيت هنا: كل ساعة في اليوم بتطلع 1..12، واللاحقة ص/م على حسب قبل/بعد الظهر،
 * والفاصل قبلها U+00A0 — نفس الصفحة بالحرف.
 */
class TimeFormatTest {

    private val day: LocalDate = LocalDate.of(2026, 12, 26)

    private fun at(hour: Int, minute: Int): Instant =
        day.atTime(hour, minute).atZone(ZoneId.systemDefault()).toInstant()

    @Test
    fun everyHourOfTheDayReadsOnATwelveHourClock() {
        for (h in 0..23) {
            val shown = Fmt.time(at(h, 0))
            val hour = shown.substringBefore(':').toIntOrNull()
            assertTrue("$h:00 shows as «$shown» — the hour is not 1..12", hour != null && hour in 1..12)
            val suffix = shown.substringAfterLast('\u00A0')
            assertEquals("$h:00 shows as «$shown»", if (h < 12) "ص" else "م", suffix)
        }
    }

    @Test
    fun theAfternoonIsNotShownAsTwentyFourHour() {
        assertEquals("4:00\u00A0م", Fmt.time(at(16, 0)))
        assertEquals("11:59\u00A0م", Fmt.time(at(23, 59)))
        assertEquals("1:00\u00A0م", Fmt.time(at(13, 0)))
    }

    @Test
    fun midnightAndNoonAreTwelve() {
        assertEquals("12:30\u00A0ص", Fmt.time(at(0, 30)))
        assertEquals("12:15\u00A0م", Fmt.time(at(12, 15)))
        assertEquals("11:05\u00A0ص", Fmt.time(at(11, 5)))
    }

    @Test
    fun theSuffixIsSeparatedByTheSameNonBreakingSpaceTheWebPageUses() {
        // clinic-app/app.js fmtTime: h12 + ':' + m[2] + '\u00A0' + (ص|م) — نفس الحرف.
        val shown = Fmt.time(at(16, 0))
        assertTrue("«$shown» has no U+00A0 before the suffix", shown.contains('\u00A0'))
        assertFalse("«$shown» separates the suffix with a plain space", shown.contains(" م"))
    }
}

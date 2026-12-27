package com.drbadr.myclinic

import com.drbadr.myclinic.core.EventDetails
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Role
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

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

    /**
     * حقل `time` في مستند الحجز «HH:mm» — والحقل ده كان بيتحط في سطر التنبيه زي ما هو،
     * فالإشعار بيقول «16:30» والتطبيق كله بيقول «4:30 م». التحويل من مكان واحد.
     */
    @Test
    fun `a raw clock string from the cloud reads on a twelve hour clock`() {
        assertEquals("4:30\u00A0م", Fmt.timeInText("16:30"))
        assertEquals("9:05\u00A0ص", Fmt.timeInText("09:05"))
        assertEquals("12:05\u00A0ص", Fmt.timeInText("00:05"))
        assertEquals("12:15\u00A0م", Fmt.timeInText("12:15"))
        assertEquals("11:59\u00A0م", Fmt.timeInText("23:59"))
    }

    /** التاريخ والفلوس مايتلمسوش: النمط بيطلب `H:mm` بنقطتين ورقمين على الآخر. */
    @Test
    fun `a date or an amount in the same line is left alone`() {
        assertEquals("16/12/2026 · 4:30\u00A0م", Fmt.timeInText("16/12/2026 · 16:30"))
        assertEquals("1,250 ج.م", Fmt.timeInText("1,250 ج.م"))
        assertEquals("الساعة 16 مش وقت", Fmt.timeInText("الساعة 16 مش وقت"))
        assertEquals("99:99 مش وقت", Fmt.timeInText("99:99 مش وقت"))
    }

    /**
     * المسار الحقيقي: سطر السجل اللي بيتعرض في «الإشعارات» بيتبني في `EventDetails`.
     * الاختبار بيمسك المخرج اللي الدكتور بيقراه، مش دالة التنسيق لوحدها.
     */
    @Test
    fun `the booking log line shows the time in twelve hour form`() {
        val (_, body) = EventDetails.booking(
            name = "منى سعيد",
            day = "16/12/2026",
            time = "16:30",
            service = "حشو",
            by = "منى"
        )
        assertTrue("السطر لازم يقول «4:30 م»: $body", body.contains("4:30\u00A0م"))
        assertFalse("وممنوع يقول «16:30»: $body", body.contains("16:30"))
    }

    /** الدفعة مالهاش وقت، فالسطر مايتغيّرش — التحويل مابيضيفش حاجة مش موجودة. */
    @Test
    fun `a payment line has no time to convert`() {
        val (_, body) = EventDetails.payment(Role.ADMIN, "منى سعيد", "250 ج.م", "كاش", "منى")
        assertEquals("250 ج.م · كاش · سجّلها منى", body)
    }

    // ---- إثبات إن الشكل نفسه 12 ساعة، مش بس إن مفيش «24» في النص ----

    /**
     * كاشف الساعة 24: ساعة مستحيل تكون 12 ساعة (13..23، أو 0 متبوعة برقم).
     *
     * ده عكس اللي كان في الباتش القديم: نمط بيقبل «16» مابيثبتش حاجة. الكاشف ده
     * بيقبل «4:30» و«12:30» و«9:05»، وبيصطاد «16:30» و«00:05» و«23:59».
     */
    private val twentyFour = Regex("""(?<![0-9])(?:1[3-9]|2[0-3]|0[0-9]):[0-5][0-9](?![0-9])""")

    /** منسّق مستقل جوه الاختبار: نفس القاعدة مكتوبة تاني. لو الاتنين اتفقوا يبقى ده إثبات. */
    private fun expected12(t: Instant): String {
        val z = t.atZone(ZoneId.systemDefault())
        val h12 = if (z.hour % 12 == 0) 12 else z.hour % 12
        val ap = if (z.hour < 12) "ص" else "م"
        return String.format(Locale.US, "%d:%02d\u00A0%s", h12, z.minute, ap)
    }

    @Test
    fun `the detector itself catches a twenty four hour clock and leaves a twelve hour one alone`() {
        // النص اللي كان بيتعرض في قايمة النسخ قبل الإصلاح: أول 16 حرف من ISO.
        val oldRender = "2026-12-27T18:42:11.000Z".take(16).replace("T", " ")
        assertTrue("الكاشف لازم يصطاد «$oldRender»", twentyFour.containsMatchIn(oldRender))
        assertFalse(twentyFour.containsMatchIn("27/12/2026 6:42\u00A0م"))
        assertFalse(twentyFour.containsMatchIn("4:30\u00A0م"))
        assertFalse(twentyFour.containsMatchIn("12:30\u00A0ص"))
    }

    @Test
    fun `every hour of the day matches an independently written twelve hour formatter`() {
        for (h in 0..23) {
            for (m in listOf(0, 5, 30, 59)) {
                val t = at(h, m)
                val shown = Fmt.time(t)
                assertEquals("$h:$m", expected12(t), shown)
                assertFalse("$h:$m shows as «$shown»", twentyFour.containsMatchIn(shown))
            }
        }
    }

    /**
     * قايمة نسخ درايف: `modifiedTime` جاي من جوجل نص ISO، وكان بيتقص ويطلع
     * «2026-12-27 18:42» — 24 ساعة وتاريخ مش dd/MM/yyyy، في الشاشة اللي بتسأل
     * «أسترجع أنهي نسخة؟».
     */
    @Test
    fun `a drive backup timestamp reads on a twelve hour clock`() {
        for (h in 0..23) {
            val t = at(h, 30)
            val shown = Fmt.stamp(t.toString())
            assertEquals("$h:30", Fmt.date(t) + " " + expected12(t), shown)
            assertFalse("$h:30 shows as «$shown»", twentyFour.containsMatchIn(shown))
        }
        // نفس اللحظة مكتوبة بإزاحة بدل Z
        val withOffset = at(18, 42).atZone(ZoneId.systemDefault()).toOffsetDateTime().toString()
        assertEquals(Fmt.date(at(18, 42)) + " " + expected12(at(18, 42)), Fmt.stamp(withOffset))
    }

    @Test
    fun `a string that is not a time is never shown as it is`() {
        assertEquals("", Fmt.stamp(""))
        assertEquals("", Fmt.stamp("مش وقت"))
        assertEquals("", Fmt.stamp("2026-12-27"))
    }
}

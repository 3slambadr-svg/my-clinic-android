package com.drbadr.myclinic

import com.drbadr.myclinic.core.EventDetails
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Role
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.TimeZone

/**
 * **12 ساعة في كل وقت في التطبيق — دليل، مش بحث.**
 *
 * طلب إسلام (21/12): الوقت يتكتب 12 ساعة بـ ص/م في كل حاجة. والقاعدة اللي اتفقنا عليها:
 * الدليل تست بيفشل، مش grep مالقيش حاجة — لأن البحث بالـregex بيعدّي «16:30» ويسيب
 * «٢٤:٠٠» أو «00:30».
 *
 * التست بيشتغل على السلوك: بياخد **كل ساعة في اليوم** (٠..٢٣) وكل حالة على حدة وبيقرا
 * اللي `Fmt` بيرجّعه فعلًا، وبعدها بيدوّر في النص الناتج على ساعة 24. وبيغطي المداخل
 * اللي الوقت بيدخل منها للتطبيق: `Instant` (من الداتابيز)، نص «HH:mm» (زي ما الصفحة
 * بتكتبه في مستند الحجز)، ونص ISO (زي وقت ملف على درايف).
 *
 * وفيه حارس في الآخر: أي كود جديد بيبني ساعة 24 بنفسه بيسقّط التست، إلا المواضع
 * المكتوبة في [ALLOWED] — كل واحد منها بسبب مكتوب (مش «سيبها كده»).
 */
class TwelveHourProofTest {

    private lateinit var was: TimeZone

    @Before
    fun cairo() {
        was = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("Africa/Cairo"))
    }

    @After
    fun restore() {
        TimeZone.setDefault(was)
    }

    /** ساعة:دقيقة — الرقمين على الأقل. */
    private val clock = Regex("(?<![0-9])([0-9]{1,2}):([0-9]{2})(?![0-9])")

    /**
     * ص/م بعد الوقت. المسافة قبلها **non-breaking** في التطبيق (SPEC 107)، و`\s` في
     * جافا **مابيغطيهاش** — فلو اتسابت `\s` بس، كل وقت مظبوط كان هيتقري 24 ساعة.
     */
    private val suffix = Regex("^[ \t\u00A0]*(ص|م)")

    private fun at(hour: Int, minute: Int): Instant =
        LocalDate.of(2026, 12, 27).atTime(hour, minute)
            .atZone(ZoneId.of("Africa/Cairo")).toInstant()

    private fun two(v: Int): String = if (v < 10) "0$v" else v.toString()

    /** كل ساعة ظاهرة في [text] لازم تكون 12 ساعة ووراها ص/م. */
    private fun assertNoTwentyFour(text: String, where: String) {
        clock.findAll(text).forEach { m ->
            val h = m.groupValues[1].toIntOrNull()
            val after = text.substring(m.range.last + 1)
            assertTrue(
                "$where: «${m.value}» في «$text» — الساعة 24 ممنوعة، لازم 12 ساعة بـ ص/م",
                h != null && h in 1..12 && suffix.containsMatchIn(after)
            )
        }
    }

    @Test
    fun everyHourAndMinuteComesOutTwelveHour() {
        val minutes = listOf(0, 5, 9, 12, 30, 45, 59)
        for (h in 0..23) {
            for (m in minutes) {
                val out = Fmt.time(at(h, m))
                val hour12 = when {
                    h == 0 -> 12
                    h > 12 -> h - 12
                    else -> h
                }
                val expected = "$hour12:${two(m)}\u00A0" + if (h < 12) "ص" else "م"
                assertEquals("الساعة $h:$m", expected, out)
                assertNoTwentyFour(out, "Fmt.time($h:$m)")
            }
        }
    }

    @Test
    fun dateTimeIsTheDateThenATwelveHourClock() {
        val out = Fmt.dateTime(at(18, 42))
        assertEquals("27/12/2026 6:42\u00A0م", out)
        assertNoTwentyFour(out, "Fmt.dateTime(18:42)")
        assertNoTwentyFour(Fmt.dateTime(at(0, 5)), "Fmt.dateTime(00:05)")
        assertNoTwentyFour(Fmt.dateTime(at(12, 0)), "Fmt.dateTime(12:00)")
    }

    @Test
    fun aTimeWrittenByThePageComesOutTwelveHour() {
        // الصفحة بتكتب حقل `time` في مستند الحجز «HH:mm» — والتطبيق بيعرضه للدكتور.
        assertEquals("4:30\u00A0م", Fmt.timeInText("16:30"))
        assertEquals("حجز الساعة 4:30\u00A0م", Fmt.timeInText("حجز الساعة 16:30"))
        assertEquals("12:05\u00A0ص", Fmt.timeInText("00:05"))
        assertEquals("12:00\u00A0م", Fmt.timeInText("12:00"))
        // أرقام عربية: إسلام بيكتب ١٦:٣٠ على تليفونه.
        assertEquals("4:30\u00A0م", Fmt.timeInText("١٦:٣٠"))
        assertNoTwentyFour(Fmt.timeInText("23:59"), "Fmt.timeInText(23:59)")
    }

    @Test
    fun aDateIsNotMistakenForAClock() {
        assertEquals("16/12/2026", Fmt.timeInText("16/12/2026"))
        assertEquals("27/12/2026 6:42\u00A0م", Fmt.dateTime(at(18, 42)))
        // مبلغ فيه نقطتين مش ساعة، ومفيش نقطتين أصلًا.
        assertEquals("1,250.00 ج.م", Fmt.timeInText("1,250.00 ج.م"))
    }

    @Test
    fun anIsoStampFromDriveComesOutTwelveHour() {
        // 18:42 UTC = 20:42 في القاهرة (شتا، +2).
        val out = Fmt.stamp("2026-12-27T18:42:11.000Z")
        assertEquals("27/12/2026 8:42\u00A0م", out)
        assertNoTwentyFour(out, "Fmt.stamp")
        assertNoTwentyFour(Fmt.stamp("2026-12-27T21:05:00+02:00"), "Fmt.stamp(+02:00)")
    }

    @Test
    fun theBookingLogLineShowsTwelveHour() {
        val (title, detail) = EventDetails.booking(true, "منى", "27/12/2026", "16:30", "كشف", "المساعد")
        assertTrue("العنوان: $title", title.contains("منى"))
        assertTrue("السطر لازم يقول «4:30 م» مش «16:30»: $detail", detail.contains("4:30"))
        assertNoTwentyFour(detail, "EventDetails.booking")
        // والصفقة اللي جاية على 12 بالظبط: 12:00 م، مش 00:00.
        val (_, noon) = EventDetails.booking(true, "منى", "27/12/2026", "12:00", "كشف", "")
        assertNoTwentyFour(noon, "EventDetails.booking(true, 12:00)")
    }

    // ------------------------------------------------------------------ الحارس

    /**
     * مواضع **مسموح** بيها، وكل واحد بسبب مكتوب. المفتاح: المسار من `src/main/java`.
     * لو الكود اتنقل، التست بيسقّط ويقولك — عشان السبب يتراجع، مش يعدّي بالسكوت.
     */
    private val ALLOWED = mapOf(
        "com/drbadr/myclinic/core/FirestoreRepo.kt" to
            "حقل `time` في مستند الحجز بيتكتب «HH:mm» لأن الصفحة بتقراه بـ\\d — " +
            "بيتحوّل لـ12 ساعة عند العرض بـFmt.timeInText",
        "com/drbadr/myclinic/core/BackupWorker.kt" to
            "اسم ملف النسخة على درايف (`clinic-backup-yyyy-MM-dd-HHmm`) — اسم مش وقت معروض",
        "com/drbadr/myclinic/ui/settings/BackupPage.kt" to
            "اسم ملف النسخة (`yyyyMMddHH`) — الشاشة بتعرض Fmt.stamp مش الاسم",
        "com/drbadr/myclinic/core/BackupContract.kt" to
            "اسم ملف النسخة المتحققة (`yyyyMMdd-HHmmss` بـUTC) — الاسم بيتكوّن بس " +
            "ومابيتقراش ولا بيتعرض؛ الترتيب والقايمة بيعتمدوا على modifiedTime والمانيفست"
    )

    private val patterns = listOf(
        Regex("""%02d:%02d""") to "تنسيق ساعة 24 بـ String.format",
        Regex("""ofPattern\("[^"]*HH""") to "نمط تاريخ فيه HH",
        Regex("""SimpleDateFormat""") to "SimpleDateFormat (تنسيق محلي مش Fmt)"
    )

    @Test
    fun noSourceBuildsATwentyFourHourClockOfItsOwn() {
        val dir = listOf(File("src/main/java"), File("app/src/main/java"))
            .firstOrNull { it.isDirectory }
        if (dir == null) {
            fail(
                "مش لاقي `src/main/java` من «${File(".").absolutePath}» — التست لازم يتشغّل " +
                    "من موديول `app`. من غير السورس الحارس ده مالوش معنى، والفشل هنا مقصود."
            )
            return
        }
        val hits = mutableListOf<String>()
        val used = mutableSetOf<String>()
        dir.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { f ->
            val rel = f.relativeTo(dir).invariantSeparatorsPath
            val lines = f.readLines()
            lines.forEachIndexed { i, line ->
                // سطر كومنت مش كود: الكومنتات بتشرح الـHH:mm ومش بتنفّذه.
                val code = line.trim()
                if (code.startsWith("//") || code.startsWith("*") || code.startsWith("/*")) return@forEachIndexed
                patterns.forEach { (re, why) ->
                    if (re.containsMatchIn(line)) {
                        if (rel in ALLOWED) used.add(rel)
                        else hits.add("$rel:${i + 1} — $why: ${code.take(100)}")
                    }
                }
            }
        }
        assertTrue(
            "كود بيبني ساعة 24 برّه Fmt:\n" + hits.joinToString("\n") +
                "\n\nالوقت في التطبيق كله 12 ساعة من `Fmt.time` / `Fmt.timeInText` / `Fmt.stamp`.",
            hits.isEmpty()
        )
        // الاستثناءات اللي بقت مش مستخدمة بتتشال — قايمة استثناءات قديمة بتحمي كود مش موجود.
        val stale = ALLOWED.keys - used
        assertTrue(
            "الاستثناءات دي مابقاش ليها أثر في الكود: $stale — شيلها من ALLOWED.",
            stale.isEmpty()
        )
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.bookingFields
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * مستند الحجز بيتحاسب على الصفحة صح — بالحساب بتاع الصفحة نفسها.
 *
 * الحجز اللي بيتعمل في التطبيق كان بيتكتب من غير `items`. الصفحة بتحسب الإجمالي من
 * `items` (`recGross`)، وبعدين بتخصم `discount` تاني (`recNet`). والتطبيق بيخزّن `price`
 * صافي بعد الخصم — فخدمة بـ500 وخصم 100 كانت بتتحصّل **300** على الصفحة بدل 400.
 *
 * الاختبار ده مش بيعدّ حقول: بياخد المستند اللي التطبيق كتبه، يوديه لـ`app.js` نفسه
 * (`offline-harness/cross/web-oracle.js` بيحمّله من الكوميت المثبّت ويتحقق من الـsha)،
 * ويقرا اللي الصفحة هتقوله. لو node مش موجود أو الصفحة ماتحمّلتش، الاختبار بيفشل —
 * فحص ما اشتغلش مش نجاح.
 */
class BookingDocOracleTest {

    private val zone: ZoneId = ZoneId.of("Africa/Cairo")
    private val day: LocalDate = LocalDate.of(2026, 12, 26)

    private fun booking(
        id: String = "b1",
        price: Double = 400.0,
        discount: Double = 0.0,
        gross: Double = 0.0,
        service: String = "حشو",
        serviceId: String = "s1",
        isFollowUp: Boolean = false,
    ) = Booking(
        id = id,
        patientId = "p1",
        patientName = "أحمد محمود",
        date = day,
        at = day.atTime(LocalTime.of(17, 30)).atZone(zone).toInstant(),
        isFollowUp = isFollowUp,
        note = "",
        serviceName = service,
        serviceId = serviceId,
        price = price,
        discount = discount,
        serviceGross = gross,
        status = BookingStatus.BOOKED,
    )

    /** المستند زي ما التطبيق كتبه، والصفحة بتحسب منه. */
    private fun pageSays(vararg docs: Pair<String, Booking>): Map<String, String> {
        val fixture = mapOf(
            "pid" to "p1",
            "collections" to mapOf(
                "patients" to listOf(mapOf("id" to "p1", "name" to "أحمد محمود", "phone" to "01000000001")),
                // المعرّف مش جوّه المستند (هو اسم المستند)، والـoracle بيرتّب النتيجة عليه.
                "bookings" to docs.map { (id, b) ->
                    mapOf("id" to id) + bookingFields(b, "01000000001", "17:30", "uid-test", Instant.parse("2026-12-26T15:30:00Z"))
                },
            ),
        )
        val json = Json.write(fixture)
        val tmp = File.createTempFile("booking-doc", ".json").apply { writeText(json) }
        val script = oracleScript()
        // **`web-oracle.js` بيجيب `app.js` من جيت هاب في كل تشغيل.** يعني فشل شبكة
        // عابر بيبان زي فشل حساب، والاتنين بيتسمّوا بنفس السطر — حصل في #666 وفي
        // 27/12 04:49، والاتنين طلعوا شبكة مش حساب (الـfixture نفسه بيرجع 500/400
        // من غير مشكلة على نسخة محلية). فبنجرب تاني، ولو فشل برضه بنقول **إيه**
        // اللي فشل: العملية ما اشتغلتش، ولا اشتغلت ورجّعت كود غلط، ولا علّقت.
        var out = ""
        var err = ""
        var exit = -1
        var timedOut = false
        for (attempt in 1..3) {
            val proc = ProcessBuilder("node", script.absolutePath, tmp.absolutePath)
                .redirectErrorStream(false)
                .start()
            out = proc.inputStream.bufferedReader().readText()
            err = proc.errorStream.bufferedReader().readText()
            timedOut = !proc.waitFor(120, TimeUnit.SECONDS)
            exit = if (timedOut) -1 else proc.exitValue()
            if (!timedOut && exit == 0) break
            if (attempt < 3) Thread.sleep(2_000)
        }
        assertTrue(
            when {
                timedOut -> "الصفحة علّقت ١٢٠ ثانية في تلات محاولات — الفحص مش نجاح. " +
                    "stdout: ${out.take(200)} stderr: ${err.take(200)}"
                exit != 0 -> "الصفحة خرجت بكود $exit في تلات محاولات (غالباً جلب app.js من " +
                    "جيت هاب، مش الحساب) — الفحص مش نجاح. stderr: ${err.take(400)}"
                else -> "الصفحة اشتغلت"
            },
            !timedOut && exit == 0
        )
        val map = mutableMapOf<String, String>()
        for (line in out.lineSequence()) {
            if (!line.startsWith("WEB|")) continue
            val parts = line.split("|")
            if (parts.size >= 3) map[parts[1]] = parts[2]
        }
        assertTrue("الصفحة ما رجّعتش أي حساب للحجز — الفحص مش نجاح. out: ${out.take(300)}", map.isNotEmpty())
        return map
    }

    /** ملف الـoracle في الشجرة — من مكان تشغيل الاختبار لفوق. */
    private fun oracleScript(): File {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            val f = File(dir, "offline-harness/cross/web-oracle.js")
            if (f.isFile) return f
            dir = dir.parentFile
        }
        throw AssertionError("web-oracle.js مش موجود فوق ${System.getProperty("user.dir")} — الفحص مش نجاح")
    }

    @Test
    fun `a discounted booking is settled at 500 gross and 400 net by the page`() {
        val said = pageSays("b1" to booking(price = 400.0, discount = 100.0, gross = 500.0))
        assertEquals("الإجمالي قبل الخصم زي ما الصفحة بتحسبه", "500.00", said["booking.b1.gross"])
        assertEquals("والصافي اللي هيتحصل 400، مش 300", "400.00", said["booking.b1.price"])
    }

    @Test
    fun `a booking without a discount is unchanged`() {
        val said = pageSays("b1" to booking(price = 500.0, discount = 0.0, gross = 500.0))
        assertEquals("500.00", said["booking.b1.gross"])
        assertEquals("500.00", said["booking.b1.price"])
    }

    @Test
    fun `a follow-up booking with no price does not invent money`() {
        val said = pageSays("b1" to booking(price = 0.0, discount = 0.0, gross = 0.0, service = "متابعة", isFollowUp = true))
        assertEquals("0.00", said["booking.b1.gross"])
        assertEquals("0.00", said["booking.b1.price"])
    }

    @Test
    fun `a booking whose gross was not stored still settles right`() {
        // حجز قديم من غير `serviceGross`: الإجمالي = price + discount.
        val said = pageSays("b1" to booking(price = 400.0, discount = 100.0, gross = 0.0))
        assertEquals("500.00", said["booking.b1.gross"])
        assertEquals("400.00", said["booking.b1.price"])
    }

    /** JSON صغير للأنواع اللي في المستند بس — مفيش مكتبات في الاختبارات. */
    private object Json {
        fun write(v: Any?): String = when (v) {
            null -> "null"
            is String -> quote(v)
            is Boolean, is Int, is Long -> v.toString()
            is Double -> if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
            is Map<*, *> -> v.entries.joinToString(",", "{", "}") { quote(it.key.toString()) + ":" + write(it.value) }
            is List<*> -> v.joinToString(",", "[", "]") { write(it) }
            else -> throw IllegalArgumentException("نوع مش متوقع في المستند: ${v::class}")
        }

        private fun quote(s: String): String {
            val sb = StringBuilder("\"")
            for (ch in s) {
                when (ch) {
                    '"' -> sb.append("\\\"")
                    '\\' -> sb.append("\\\\")
                    '\n' -> sb.append("\\n")
                    '\r' -> sb.append("\\r")
                    '\t' -> sb.append("\\t")
                    else -> if (ch < ' ') sb.append("\\u%04x".format(ch.code)) else sb.append(ch)
                }
            }
            return sb.append('"').toString()
        }
    }
}

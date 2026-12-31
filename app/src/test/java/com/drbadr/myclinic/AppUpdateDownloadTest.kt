package com.drbadr.myclinic

import com.drbadr.myclinic.core.AppUpdateCheck
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * الاستكمال والوقف على **شبكة حقيقية**، مش بالكود بس.
 *
 * سؤال الدكتور: «إزاي متأكدين؟» — فالتست ده بيقوم سيرفر HTTP صغير جوه التست نفسه
 * (`ServerSocket` من `java.net`، لأن `com.sun.net.httpserver` مش على كلاس باث
 * اختبارات أندرويد) وبيتحكم في ردّه بالحرف:
 *  - **٢٠٦:** بيرد بالجزء الباقي بس → الملف النهائي كامل والـmd5 مطابق.
 *  - **٢٠٠:** بيتجاهل `Range` ويرد الملف كله → لازم يبدأ من الأول، مش يلزق جسمين.
 *  - **٤١٦:** بيرد «المدى مش موجود» → يمسح `.part` ويعيد مرة من صفر وينجح.
 *  - **الوقف:** `cancelled` بترجع true في النص → التنزيل يقف، بيرجع «اتلغى»، والـ`.part`
 *    بيفضل على القرص عشان الاستئناف.
 *
 * `download` بياخد `allowCheck` عشان السيرفر المحلي (http://127.0.0.1) يعدّي من غير ما
 * نوسّع قايمة الأصول بتاعة الإنتاج.
 */
class AppUpdateDownloadTest {

    private val allowAll: (String) -> Boolean = { true }
    private var mini: MiniHttp? = null
    private val dir: File = File(System.getProperty("java.io.tmpdir"), "clinic-dl-test-" + System.nanoTime())

    /** ملف اختباري ١٢٠ كيلو — كبير كفاية إن الجزء يبان، وصغير إن التست يخلص بسرعة. */
    private val payload: ByteArray = ByteArray(120 * 1024) { (it * 7 % 251).toByte() }.also {
        // **أول بايتين "PK"**: التنزيل بيرفض أي ملف مش بتوقيع ZIP («الملف مش APK»)،
        // ورن 52882790183 وقع على التلاتة (٢٠٦/٢٠٠/٤١٦) بسبب السطر ده بالظبط —
        // الـmd5 والحجم كانوا مظبوطين والملف نفسه مش APK.
        it[0] = 'P'.code.toByte()
        it[1] = 'K'.code.toByte()
    }
    private val md5: String = AppUpdateCheck.md5Of(payload)

    @After
    fun stop() {
        mini?.stop()
        runCatching { dir.deleteRecursively() }
    }

    private fun dest(): File = File(dir, "my-clinic.apk").apply { parentFile?.mkdirs() }

    private fun part(dest: File): File = AppUpdateCheck.partFile(dest, md5)

    private fun serve(handler: (String) -> Reply): String {
        val m = MiniHttp(handler)
        mini = m
        return "http://127.0.0.1:" + m.port + "/apk"
    }

    private fun rangeStart(range: String): Int =
        if (range.startsWith("bytes=")) range.removePrefix("bytes=").removeSuffix("-").toIntOrNull() ?: 0 else 0

    // ------------------------------------------------------------------ ٢٠٦

    @Test
    fun a206ContinuesFromTheSavedBytes() {
        val ranged = AtomicBoolean(false)
        val url = serve { range ->
            val start = rangeStart(range)
            if (start > 0) {
                ranged.set(true)
                Reply(
                    206,
                    mapOf("Content-Range" to "bytes $start-${payload.size - 1}/${payload.size}"),
                    payload.copyOfRange(start, payload.size)
                )
            } else Reply(200, emptyMap(), payload)
        }

        val d = dest()
        // جزء محفوظ: أول ٤٠ كيلو من نفس البايتات.
        part(d).writeBytes(payload.copyOfRange(0, 40 * 1024))

        val why = AppUpdateCheck.download(url, md5, payload.size.toLong(), d, allowCheck = allowAll)

        assertNull("التنزيل فشل: $why", why)
        assertTrue("الطلب مطلبش Range", ranged.get())
        assertEquals("الحجم النهائي", payload.size.toLong(), d.length())
        assertEquals("الـmd5 النهائي", md5, AppUpdateCheck.md5OfFile(d))
        assertTrue("الجزء المؤقت اتمسح بعد النجاح", !part(d).exists())
    }

    // ------------------------------------------------------------------ ٢٠٠

    @Test
    fun a200AnswerStartsOverInsteadOfGluingTwoBodies() {
        val ranged = AtomicBoolean(false)
        val url = serve { range ->
            // **بيتجاهل Range بالقصد** — زي سيرفر مابيدعمش الاستكمال.
            if (range.isNotEmpty()) ranged.set(true)
            Reply(200, emptyMap(), payload)
        }

        val d = dest()
        // جزء موجود، لكن السيرفر هيرد الملف كله: لو التطبيق لزق الاتنين الملف هيبقى تالف.
        part(d).writeBytes(ByteArray(40 * 1024) { 9 })

        val why = AppUpdateCheck.download(url, md5, payload.size.toLong(), d, allowCheck = allowAll)

        assertNull("التنزيل فشل: $why", why)
        assertTrue("الطلب كان فيه Range", ranged.get())
        assertEquals("الحجم النهائي", payload.size.toLong(), d.length())
        assertEquals("الـmd5 مطابق — مفيش لزق جسمين", md5, AppUpdateCheck.md5OfFile(d))
    }

    // ------------------------------------------------------------------ ٤١٦

    @Test
    fun a416DropsThePartAndRetriesFromZero() {
        val attempts = AtomicInteger(0)
        val url = serve { range ->
            attempts.incrementAndGet()
            if (range.isNotEmpty()) Reply(416, emptyMap(), ByteArray(0))
            else Reply(200, emptyMap(), payload)
        }

        val d = dest()
        part(d).writeBytes(ByteArray(64 * 1024) { 5 })

        val why = AppUpdateCheck.download(url, md5, payload.size.toLong(), d, allowCheck = allowAll)

        assertNull("التنزيل فشل: $why", why)
        assertTrue("عمل محاولتين على الأقل (٤١٦ بعدها من صفر)", attempts.get() >= 2)
        assertEquals("الحجم النهائي", payload.size.toLong(), d.length())
        assertEquals("الـmd5 مطابق", md5, AppUpdateCheck.md5OfFile(d))
    }

    // ------------------------------------------------------------------ الوقف

    @Test
    fun stoppingKeepsThePartialFileForNextTime() {
        val url = serve { _ -> Reply(200, emptyMap(), payload, chunkDelayMs = 40) }

        val d = dest()
        val stop = AtomicBoolean(false)
        // **الوقف من برّه اللوب** بعد ١٥٠ مللي: التنزيل بياخد ~٦٠٠ مللي (دفعات ٨ كيلو
        // كل ٤٠ مللي)، فالوقف بييجي في النص بالظبط — مش معتمد على توقيت نداء التقدّم.
        val stopper = Thread { runCatching { Thread.sleep(150) }; stop.set(true) }
        stopper.isDaemon = true
        stopper.start()
        val why = AppUpdateCheck.download(
            url = url,
            expectMd5 = md5,
            expectSize = payload.size.toLong(),
            dest = d,
            cancelled = { stop.get() },
            allowCheck = allowAll
        )

        assertEquals("لازم يرجع «اتلغى»", "التنزيل اتلغى", why)
        assertTrue("مفيش APK كامل بعد الوقف", !d.exists())
        assertTrue("الجزء اتحفظ عشان الاستئناف", part(d).exists() && part(d).length() > 0L)
        assertTrue("اللي اتحفظ أقل من الملف كله", part(d).length() < payload.size)
    }

    // ------------------------------------------------------------------ الأمان

    @Test
    fun anUnknownOriginIsStillRefusedByDefault() {
        val d = dest()
        // الافتراضي (من غير allowCheck) هو حارس الإنتاج: أي هوست مش في القايمة بيترفض
        // قبل أي اتصال — السيرفر المحلي نفسه بيترفض.
        val why = AppUpdateCheck.download("http://127.0.0.1:9/apk", md5, payload.size.toLong(), d)
        assertNotNull("رابط مش مسموح لازم يترفض", why)
        assertTrue("وبرسالة الأصل: $why", why!!.contains("أصل"))
    }
}

/** رد واحد من السيرفر الصغير. */
data class Reply(
    val code: Int,
    val headers: Map<String, String>,
    val body: ByteArray,
    /** كتابة على دفعات بفاصل — عشان «الوقف في النص» يبقى حقيقي. */
    val chunkDelayMs: Long = 0
)

/**
 * سيرفر HTTP بأقل قدر ممكن: بيقرا الهيدرز ويرد مرة واحدة لكل اتصال.
 *
 * ليه مكتوب بالإيد: `com.sun.net.httpserver` مش على كلاس باث اختبارات أندرويد
 * (الكومبايلر شافه `Unresolved reference` في رن 52881751771)، و`ServerSocket` من
 * `java.net` متاح في كل مكان.
 */
class MiniHttp(private val handler: (String) -> Reply) {

    private val socket = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
    val port: Int get() = socket.localPort

    private val thread = Thread {
        while (!socket.isClosed) {
            runCatching {
                socket.accept().use { c ->
                    val input = c.getInputStream().bufferedReader(Charsets.ISO_8859_1)
                    input.readLine() ?: return@use
                    var range = ""
                    while (true) {
                        val line = input.readLine() ?: break
                        if (line.isEmpty()) break
                        val i = line.indexOf(':')
                        if (i > 0 && line.substring(0, i).trim().equals("Range", ignoreCase = true)) {
                            range = line.substring(i + 1).trim()
                        }
                    }
                    val reply = handler(range)
                    val head = StringBuilder("HTTP/1.1 " + reply.code + " X\r\n")
                    head.append("Content-Length: ").append(reply.body.size).append("\r\n")
                    head.append("Connection: close\r\n")
                    for ((k, v) in reply.headers) head.append(k).append(": ").append(v).append("\r\n")
                    head.append("\r\n")
                    val out = c.getOutputStream()
                    out.write(head.toString().toByteArray(Charsets.ISO_8859_1))
                    if (reply.chunkDelayMs <= 0L) {
                        out.write(reply.body)
                    } else {
                        var sent = 0
                        while (sent < reply.body.size) {
                            val n = minOf(8 * 1024, reply.body.size - sent)
                            out.write(reply.body, sent, n)
                            out.flush()
                            sent += n
                            Thread.sleep(reply.chunkDelayMs)
                        }
                    }
                    out.flush()
                }
            }
        }
    }.apply { isDaemon = true; start() }

    fun stop() {
        runCatching { socket.close() }
    }
}

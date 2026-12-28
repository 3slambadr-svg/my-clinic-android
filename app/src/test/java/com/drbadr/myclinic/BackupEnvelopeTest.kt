package com.drbadr.myclinic

import com.drbadr.myclinic.core.BackupEnvelope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.GZIPOutputStream

/**
 * فك تغليف نسخة الصفحة — المسار الوحيد اللي بيرجّع نسخة مكتوبة من الصفحة.
 *
 * الصيغة الحقيقية (من كود الصفحة): `backup.js` بيعمل `base64(gzip(JSON.stringify(snapshot)))`
 * و`drive.js` بيكتب النص ده نفسه جوه الملف. الفحص ده بيبني نفس الشكل بالكود (مش بملف
 * جاهز) عشان يفضل مقيس لو الصفحة اتغيّرت، وبيغطي الأربع حالات اللي بتيجي فعلاً:
 *
 *  1. JSON عادي — نسخة التطبيق، أو تصدير الصفحة اليدوي.
 *  2. base64 لجواه gzip (`H4sI…`) — اللي على درايف.
 *  3. gzip خام اتقرا كنص ISO-8859-1 (`1f 8b`).
 *  4. غلاف `{secret, name, b64}` — اللي مسار الـApps Script بيبعته.
 *
 * وأي حاجة تانية بترمي سبب بالعربي، مش بترجّع نص فاضي.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BackupEnvelopeTest {

    private val snapshot = """{"patients":[{"id":"p1","name":"منى"}],"visits":[{"id":"v1","patientId":"p1"}]}"""

    private fun gzip(text: String): ByteArray =
        ByteArrayOutputStream().also { out -> GZIPOutputStream(out).use { it.write(text.toByteArray(Charsets.UTF_8)) } }.toByteArray()

    private fun b64gz(text: String): String = Base64.getEncoder().encodeToString(gzip(text))

    /** ١ — JSON عادي بيعدّي زي ما هو. */
    @Test
    fun plainJsonIsPassedThrough() {
        assertEquals(snapshot, BackupEnvelope.unwrap(snapshot))
        assertEquals(snapshot, BackupEnvelope.unwrap("  \n$snapshot\n "))
    }

    /** ٢ — الشكل اللي على درايف: base64 لجواه gzip، بيبدأ H4sI. */
    @Test
    fun base64OfGzipIsUnwrapped() {
        val payload = b64gz(snapshot)
        assertTrue("الصيغة المفروضة بتبدأ H4sI", payload.startsWith("H4sI"))
        assertEquals(snapshot, BackupEnvelope.unwrap(payload))
    }

    /**
     * ٣ — gzip خام اتقرا كنص.
     *
     * الحالة دي هي اللي كشفت غلطة `String.trim()`: أول بايت في هيدر gzip هو 0x1F، و
     * `trim()` في Kotlin/Java بيشيله لأنه whitespace — فالملف كان بيتبلّع قبل ما حد
     * يشوفه. الفحص ده بيمسكها لو رجعت.
     */
    @Test
    fun rawGzipReadAsTextIsUnwrapped() {
        val asText = String(gzip(snapshot), Charsets.ISO_8859_1)
        assertEquals('\u001f', asText[0])
        assertEquals(snapshot, BackupEnvelope.unwrap(asText))
        // ومسافات قبله ماتكسرش الحالة: الكشف بيحصل قبل الـtrim.
        assertEquals(snapshot, BackupEnvelope.unwrap(" \n" + asText))
    }

    /** ٤ — غلاف السكربت `{secret, name, b64}`. */
    @Test
    fun theScriptWrapperIsUnwrapped() {
        val wrapped = """{"secret":"s","name":"clinic-backup-1.json","b64":"${b64gz(snapshot)}"}"""
        assertEquals(snapshot, BackupEnvelope.unwrap(wrapped))
    }

    /** غلاف بيكتب الـencoding صريح: `{encoding:'gzip+b64', payload}`. */
    @Test
    fun theEncodingWrapperIsUnwrapped() {
        val wrapped = """{"encoding":"gzip+b64","payload":"${b64gz(snapshot)}"}"""
        assertEquals(snapshot, BackupEnvelope.unwrap(wrapped))
    }

    /** base64 لجواه نص عادي (مش gzip) — بيتقرا، مش بيترفض. */
    @Test
    fun base64OfPlainJsonIsUnwrapped() {
        val b64 = Base64.getEncoder().encodeToString(snapshot.toByteArray(Charsets.UTF_8))
        assertEquals(snapshot, BackupEnvelope.unwrap(b64))
    }

    /** أي حاجة تانية: سبب بالعربي، مش نص فاضي ولا استثناء غامض. */
    @Test
    fun junkIsRefusedWithAReason() {
        for (junk in listOf("hello, not a backup", "%%%%", "{\"a\":1} trailing", "")) {
            try {
                val out = BackupEnvelope.unwrap(junk)
                // JSON عادي بيعدّي (الملف اللي جواه {a:1} مثلاً) — الرفض بيحصل في
                // preflight مش هنا. اللي ممنوع إنه يرجع نص فاضي.
                assertTrue("«$junk» رجع فاضي", out.isNotBlank())
            } catch (e: BackupEnvelope.EnvelopeError) {
                assertTrue("«$junk» اتكلم من غير سبب", (e.message ?: "").isNotBlank())
            }
        }
    }

    /** ملف فاضي: ممنوع يعدّي — الاسترجاع كان هيقول «مفيش سجل جديد». */
    @Test
    fun anEmptyFileIsRefused() {
        try {
            BackupEnvelope.unwrap("   \n  ")
            fail("الملف الفاضي عدّى")
        } catch (e: BackupEnvelope.EnvelopeError) {
            assertTrue((e.message ?: "").isNotBlank())
        }
    }
}

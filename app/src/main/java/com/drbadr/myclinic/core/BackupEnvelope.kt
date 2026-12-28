package com.drbadr.myclinic.core

import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.util.Base64
import java.util.zip.GZIPInputStream

/**
 * فك تغليف نسخة الصفحة.
 *
 * **المشكلة اللي الفايل ده بيحلها:** الصفحة بتحفظ نسختها على درايف **مش** JSON، ده
 * `JSON.stringify(snapshot)` مضغوط بـgzip ومتشفّر base64 — شوف `BackupCore.encodePayload`
 * في `backup.js`: بيرجّع `{encoding: 'gzip+b64', payload: <base64>}`، و`drive.js` بيكتب
 * `enc.payload` نفسه جوه الملف (مفيش غلاف، والـ`description` بس هو اللي بيقول
 * `enc=gzip+b64`). يعني الملف اللي على درايف نصّه base64 بيبدأ بـ`H4sI`.
 *
 * `BackupRestore` كان بيبدأ بـ`JSONObject(json)` على طول، فالملف ده كان بيترفض قبل أي
 * mapping — **ونسخة الصفحة مابترجعش خالص**. ولو التليفون ضاع والنسخ الأحدث اللي على
 * درايف مكتوبة من الصفحة، مفيش طريق يرجّعها من التطبيق. ده اللي الفايل ده بيقفله.
 *
 * بيتعامل مع:
 *  - JSON عادي (نسخة التطبيق، أو تصدير الصفحة اليدوي `exportJSON`)
 *  - base64 لجواه gzip (`H4sI…`) — اللي الصفحة بتكتبه
 *  - gzip خام (`1f 8b`) لو الملف اتقرا بايت-بايت بحروف ISO-8859-1
 *  - غلاف JSON فيه `b64` أو `payload` (اللي `scriptBackupNow` بيبعته للسكربت)
 *
 * وأي حاجة تانية بترمي [EnvelopeError] برسالة بالعربي — مش بترجع نص فاضي وتخلّي
 * الاسترجاع يقول «مفيش سجل جديد».
 */
object BackupEnvelope {

    class EnvelopeError(message: String) : Exception(message)

    /** بيرجّع JSON نص صالح، أو بيرمي [EnvelopeError] بالسبب. */
    fun unwrap(raw: String): String {
        // **قبل أي trim:** `String.trim()` بيشيل U+001F لأنه whitespace في Java، وأول
        // بايت في gzip الخام هو 0x1F. لو قصّيناه الأول، الملف الخام بيتحوّل لـ«مش
        // JSON ومش base64» — وده اللي حصل في أول تشغيل للفحص.
        // المسافات اللي قبل الملف بتتشال **من غير** `trim()`: `trim()` بيشيل U+001F
        // كمان (whitespace في Java) وهو أول بايت في هيدر gzip.
        val head = raw.trimStart(' ', '\n', '\r', '\t')
        if (looksLikeRawGzip(head)) return gunzip(head.toByteArray(Charsets.ISO_8859_1))
        val text = raw.trim()
        if (text.isEmpty()) throw EnvelopeError("الملف فاضي")
        if (text.startsWith("{") || text.startsWith("[")) {
            val wrapper = runCatching { JSONObject(text) }.getOrNull()
            // غلاف السكربت: {secret, name, b64}. ولو الملف نفسه هو الـmeta بتاع النسخة
            // (encoding=json) فجواه مفيش b64، وبنرجّعه زي ما هو.
            val b64 = wrapper?.optString("b64")?.trim()?.takeIf { it.isNotEmpty() }
            if (b64 != null) return fromBase64(b64)
            val payload = wrapper?.optString("payload")?.trim()?.takeIf { it.isNotEmpty() }
            if (payload != null && wrapper?.optString("encoding").orEmpty().startsWith("gzip")) {
                return fromBase64(payload)
            }
            return text
        }
        return fromBase64(text)
    }

    private fun looksLikeRawGzip(text: String): Boolean =
        text.length > 2 && text[0] == '\u001f' && (text[1] == '\u008b' || text[1] == '\u009f')

    private fun fromBase64(b64: String): String {
        val clean = b64.filterNot { it.isWhitespace() }
        val bytes = try {
            Base64.getDecoder().decode(clean)
        } catch (e: IllegalArgumentException) {
            throw EnvelopeError("الملف مش JSON ومش base64 صالح — مش قادر أقراه")
        }
        if (bytes.size >= 2 && bytes[0] == 0x1f.toByte() && bytes[1] == 0x8b.toByte()) {
            return gunzip(bytes)
        }
        // base64 لجواه نص عادي (مش gzip) — بنجرّبه، ولو مش JSON بنقول السبب.
        val asText = String(bytes, Charsets.UTF_8).trim()
        if (asText.startsWith("{") || asText.startsWith("[")) return asText
        throw EnvelopeError("الملف base64 بس اللي جواه مش JSON ولا gzip")
    }

    private fun gunzip(bytes: ByteArray): String {
        val out = try {
            GZIPInputStream(ByteArrayInputStream(bytes)).use { it.readBytes() }
        } catch (e: Exception) {
            throw EnvelopeError("الملف gzip بس مش مقروء: " + (e.message ?: "سبب غير معروف"))
        }
        val text = String(out, Charsets.UTF_8).trim()
        if (!text.startsWith("{") && !text.startsWith("[")) {
            throw EnvelopeError("الملف gzip واتفك، بس اللي جواه مش JSON")
        }
        return text
    }
}

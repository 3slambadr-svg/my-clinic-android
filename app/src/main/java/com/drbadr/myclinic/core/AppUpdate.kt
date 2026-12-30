package com.drbadr.myclinic.core

import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * تحديث التطبيق من جوّه التطبيق (طلب الدكتور ٣٠/١٢ ١٩:٥١: «أول ما يفتح المساعد أو المدير
 * يلاقي التطبيق بيقول له إنه يتحدث وينزل التحديث»).
 *
 * مصدر الحقيقة ملف واحد على نفس أصل `/dl`: `download/app-version.json`. بيتكتب **من
 * `ship-apk.sh` في نفس الخطوة اللي بترفع الـAPK**، فمستحيل يقول نسخة والملف المنزّل
 * نسخة تانية. لو التسليم ما كملش، الملف ما بيتغيّرش.
 *
 * كل حاجة هنا صامتة عند الفشل: مفيش نت، الملف مش راجع، الـJSON باظ — التطبيق بيكمّل
 * شغله من غير أي رسالة. الإزعاج الوحيد المسموح هو «فيه نسخة جديدة».
 */
data class AppUpdate(
    val versionCode: Int,
    val versionName: String,
    val url: String,
    val md5: String,
    val size: Long = 0L
)

object AppUpdateCheck {

    /** نفس أصل الصفحة اللي `/dl` بيقرا منها — ملف جنب الـAPK، مش `version.json` بتاع الصفحة. */
    const val MANIFEST_URL = "https://3slambadr-svg.github.io/clinic-app/download/app-version.json"

    /** الأحدث = رقم أعلى. الأرقام بتزيد مع كل تسليم (`ship-apk.sh` بيرفض الرجوع لتحت). */
    fun isNewer(current: Int, remote: Int): Boolean = remote > current

    /**
     * قراية الملف. مكتوبة بالإيد مش `org.json` عشان تتفحص على الـJVM من غير جهاز —
     * والملف مفلطح (مفاتيح وقيم بس) فمفيش داعي لمحلّل كامل.
     */
    fun parse(text: String): AppUpdate? {
        fun field(name: String): String? {
            val m = Regex("\"" + Regex.escape(name) + "\"\\s*:\\s*\"([^\"]*)\"|\\\"" +
                Regex.escape(name) + "\"\\s*:\\s*([-0-9]+)").find(text) ?: return null
            return m.groupValues[1].ifEmpty { m.groupValues[2] }
        }
        val code = field("versionCode")?.toIntOrNull() ?: return null
        val url = field("url")?.trim().orEmpty()
        val md5 = field("md5")?.trim()?.lowercase().orEmpty()
        if (code <= 0 || url.isBlank() || md5.length != 32) return null
        if (!md5.all { it in '0'..'9' || it in 'a'..'f' }) return null
        return AppUpdate(
            versionCode = code,
            versionName = field("versionName").orEmpty(),
            url = url,
            md5 = md5,
            size = field("size")?.toLongOrNull() ?: 0L
        )
    }

    fun md5Of(bytes: ByteArray): String =
        MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format(it) }

    /** مفيش استثناء بيطلع من هنا: أي فشل = `null` = التطبيق ساكت. */
    fun fetch(url: String = MANIFEST_URL, timeoutMs: Int = 6000): AppUpdate? = try {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            requestMethod = "GET"
            setRequestProperty("Cache-Control", "no-cache")
        }
        try {
            if (conn.responseCode in 200..299) parse(conn.inputStream.bufferedReader().readText()) else null
        } finally {
            conn.disconnect()
        }
    } catch (t: Throwable) {
        null
    }

    /**
     * ينزّل الملف ويتحقق من الـmd5 **قبل** أي تثبيت. البايتات الغلط بتتمسح، ومفيش
     * ملف ناقص بيوصل للمستخدم.
     */
    fun download(url: String, expectMd5: String, dest: File, timeoutMs: Int = 60000): Boolean {
        try {
            dest.parentFile?.mkdirs()
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                instanceFollowRedirects = true
            }
            try {
                if (conn.responseCode !in 200..299) return false
                conn.inputStream.use { input -> dest.outputStream().use { out -> input.copyTo(out) } }
            } finally {
                conn.disconnect()
            }
        } catch (t: Throwable) {
            runCatching { dest.delete() }
            return false
        }
        val ok = md5Of(dest.readBytes()) == expectMd5.lowercase()
        if (!ok) dest.delete()
        return ok
    }
}

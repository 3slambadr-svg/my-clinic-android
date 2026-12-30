package com.drbadr.myclinic.core

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

/**
 * تحديث التطبيق من جوّه التطبيق (طلب الدكتور ٣٠/١٢ ١٩:٥١).
 *
 * مصدر الحقيقة ملف واحد على نفس أصل `/dl`: `download/app-version.json`، بيتكتب من
 * `ship-apk.sh` في نفس التشغيل اللي بيرفع الـAPK.
 *
 * **الأمان هنا مش تكميلي:** الـmd5 والرابط في نفس الملف، فأي وصول للمستودع يقدر
 * يوجّه التطبيق على ملف تاني. عشان كده قبل ما المثبّت يتفتح:
 *   - الرابط لازم يكون على أصل معروف (قايمة مسموحة، مش أي هوست)،
 *   - الحجم لازم يطابق اللي في الملف،
 *   - الملف لازم يبقى APK فعلاً (توقيع ZIP)،
 *   - الحزمة لازم تكون **نفس حزمة التطبيق**، وتوقيعها نفس توقيع التطبيق الشغّال،
 *   - ورقم النسخة لازم يكون **أعلى** من اللي شغّال.
 * أي واحدة تفشل: الملف بيتمسح ورسالة «مش سليم» — مفيش مثبّت بيتفتح على ملف مش متحقق.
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
    // المسار بييجي من البيلد: الافتراضي هو ملف `/dl` نفسه، ونسخة الاختبار بس بتغيّره
    // (`-PupdateManifest=...`). قبل كده كان ثابت في الكود، فالسايكل التجريبي كان بيقرا
    // ملف الدكتور الحقيقي وينزّل نسخته — رن 52827985817: «النسخة الجديدة 5c1736c8».
    val MANIFEST_URL: String = com.drbadr.myclinic.BuildConfig.UPDATE_MANIFEST

    /** الأصل الوحيد اللي بنقبل منه تحديث. أي هوست تاني = رفض، مهما كان الملف شكله. */
    val ALLOWED_PREFIXES = listOf(
        "https://3slambadr-svg.github.io/clinic-app/download/",
        "https://clinic-bot.3slambadr.workers.dev/"
    )

    fun urlAllowed(url: String): Boolean =
        url.startsWith("https://") && ALLOWED_PREFIXES.any { url.startsWith(it) }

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
        val code = Fmt.latinDigits(field("versionCode").orEmpty()).toIntOrNull() ?: return null
        val url = field("url")?.trim().orEmpty()
        val md5 = field("md5")?.trim()?.lowercase().orEmpty()
        if (code <= 0 || url.isBlank() || md5.length != 32) return null
        if (!md5.all { it in '0'..'9' || it in 'a'..'f' }) return null
        if (!urlAllowed(url)) return null
        return AppUpdate(
            versionCode = code,
            versionName = field("versionName").orEmpty(),
            url = url,
            md5 = md5,
            size = field("size")?.toLongOrNull() ?: 0L
        )
    }

    fun md5Of(bytes: ByteArray): String =
        MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { String.format(Locale.ROOT, "%02x", it) }

    /** مفيش استثناء بيطلع من هنا: أي فشل = `null` = التطبيق ساكت. */
    fun fetch(url: String = MANIFEST_URL, timeoutMs: Int = 6000): AppUpdate? = try {
        if (!urlAllowed(url)) null else {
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
        }
    } catch (t: Throwable) {
        null
    }

    /**
     * ينزّل ويتحقق. بيرجع `null` لو الملف سليم، أو سبب الفشل.
     *
     * الهاش بيتحسب **تدفّق** (٣٢ كيلو في المرة) جوّه الـtry: قراية الـAPK كله في الرام
     * كانت بتوقّع التطبيق على ملف ١٤ ميجا (OOM)، والاستثناء كان بيهرب من `Thread` خام.
     */
    fun download(url: String, expectMd5: String, expectSize: Long, dest: File, timeoutMs: Int = 90000): String? {
        if (!urlAllowed(url)) return "الرابط مش من أصل معروف"
        var conn: HttpURLConnection? = null
        return try {
            dest.parentFile?.mkdirs()
            if (dest.exists()) dest.delete()
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                instanceFollowRedirects = true
            }
            if (conn.responseCode !in 200..299) return "الخادم رفض التحميل"
            val digest = MessageDigest.getInstance("MD5")
            var written = 0L
            var firstTwo = ByteArray(0)
            conn.inputStream.use { input ->
                dest.outputStream().use { out ->
                    val buf = ByteArray(32 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        if (firstTwo.size < 2) firstTwo = (String(firstTwo) + String(buf, 0, n)).take(2).toByteArray()
                        digest.update(buf, 0, n)
                        out.write(buf, 0, n)
                        written += n
                    }
                }
            }
            if (expectSize > 0 && written != expectSize) {
                dest.delete(); return "الحجم مش زي المنشور"
            }
            // توقيع ZIP: أي APK بيبدأ بـ"PK". ملف نصّي أو HTML مش هيتسطّب.
            if (firstTwo.size < 2 || firstTwo[0] != 'P'.code.toByte() || firstTwo[1] != 'K'.code.toByte()) {
                dest.delete(); return "الملف مش APK"
            }
            val got = digest.digest().joinToString("") { String.format(Locale.ROOT, "%02x", it) }
            if (got != expectMd5.lowercase()) {
                dest.delete(); return "التحميل مش سليم، جرّب تاني"
            }
            null
        } catch (t: Throwable) {
            runCatching { dest.delete() }
            "التحميل مش سليم، جرّب تاني"
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    /**
     * الملف ده فعلاً تحديث **للتطبيق ده**؟ بيترجع سبب الرفض، أو `null` لو سليم.
     *
     * الحزمة والتوقيع من الجهاز نفسه (`PackageManager`)، مش من الملف اللي نزّلناه —
     * APK بحزمة تانية بيتسطّب كتطبيق جديد بدوسة واحدة، وده اللي بنمنعه هنا.
     */
    fun verifyApk(context: Context, file: File, currentVersionCode: Int): String? {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
            PackageManager.GET_SIGNING_CERTIFICATES else @Suppress("DEPRECATION") PackageManager.GET_SIGNATURES
        val archive = pm.getPackageArchiveInfo(file.absolutePath, flags)
            ?: return "الملف مش تطبيق"
        if (archive.packageName != context.packageName) return "الملف بتاع تطبيق تاني"
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
            archive.longVersionCode else @Suppress("DEPRECATION") archive.versionCode.toLong()
        if (code <= currentVersionCode) return "الملف مش أحدث من اللي عندك"
        val mine = runCatching { ownCertSha256(context) }.getOrNull() ?: return "مش قادر أقرا توقيع التطبيق"
        val theirs = runCatching { certSha256Of(archive, Build.VERSION.SDK_INT) }.getOrNull() ?: return "الملف مش موقّع"
        if (!mine.equals(theirs, ignoreCase = true)) return "توقيع الملف مش توقيع التطبيق"
        return null
    }

    private fun ownCertSha256(context: Context): String? {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        else @Suppress("DEPRECATION") pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
        return certSha256Of(info, Build.VERSION.SDK_INT)
    }

    private fun certSha256Of(info: android.content.pm.PackageInfo, sdk: Int): String? {
        val bytes = if (sdk >= Build.VERSION_CODES.P) {
            info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
        } else @Suppress("DEPRECATION") info.signatures?.firstOrNull()?.toByteArray()
        return bytes?.let { MessageDigest.getInstance("SHA-256").digest(it).joinToString(":") { b -> String.format(Locale.ROOT, "%02X", b) } }
    }
}

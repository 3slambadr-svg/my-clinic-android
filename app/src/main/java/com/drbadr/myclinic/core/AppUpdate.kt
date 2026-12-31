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

/** تقدّم تنزيل واحد: اللي اتنزّل، الإجمالي، والسرعة اللحظية بالبايت/ثانية. */
data class DownloadProgress(val done: Long, val total: Long, val bytesPerSec: Long)

/**
 * نص التقدّم اللي الدكتور بيشوفه (طلبه ٣١/١٢ ٣:٤٠): **نسبة مئوية + ميجا من ميجا + سرعة**.
 *
 * دالة عادية مش composable، عشان تتقاس على الـJVM من غير جهاز (`AppUpdateTest`).
 * و`Locale.ROOT` صريح: الأرقام في الواجهة لاتينية، و`String.format` من غير لوكيل
 * بيقرا لغة الجهاز — على موبايل عربي ممكن تطلع أرقام عربية وتكسر القراية.
 */
object DownloadText {

    fun percent(p: DownloadProgress): Int =
        if (p.total <= 0L) 0 else ((p.done * 100L) / p.total).toInt().coerceIn(0, 100)

    fun mega(bytes: Long): String = String.format(Locale.ROOT, "%.1f", bytes / (1024.0 * 1024.0))

    fun line(p: DownloadProgress): String {
        val head = percent(p).toString() + "% · " + mega(p.done) + " من " + mega(p.total) + " ميجا"
        return if (p.bytesPerSec > 0L) head + " · " + mega(p.bytesPerSec) + " ميجا/ث" else head
    }
}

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
     * ينزّل ويتحقق، وبيكمّل من حيث وقف. بيرجع `null` لو الملف سليم، أو سبب الفشل.
     *
     * طلب الدكتور ٣١/١٢ ٣:٤٠، وأربع حاجات طلعت من مراجعة الكود:
     *  - **تقدّم:** النسبة والميجا والسرعة بتطلع من [onProgress] كل ~٢٠٠ مللي.
     *  - **استكمال:** اللي اتنزّل بيتحفظ في `<dest>.<md5 أول ٨>.part`، والمرة الجاية
     *    الطلب بيروح بـ`Range: bytes=<have>-`. لو السيرفر رد ٢٠٠ (ماعملش Range)
     *    بنبدأ من الأول بدل ما نلزق جسمين مختلفين. و**اسم الملف فيه الـmd5** عشان
     *    نسخة جديدة ماتكمّلش على بايتات نسخة قديمة.
     *  - **ملف كامل من مرة فاتت:** لو `dest` موجود وحجمه وmd5 بتوعه مطابقين، مفيش
     *    تنزيل خالص — بيرجع `null` على طول.
     *  - **الإلغاء بينفّذ فعلًا:** [cancelled] بيتسأل كل ٣٢ كيلو، ولو بقى `true`
     *    الاتصال بيتقطع والملف الناقص بيفضل للاستكمال. `job.cancel()` لوحده مابيوقفش
     *    `input.read` — كانت «إلغاء» كذبة والداتا بتتصرف.
     *
     * والـmd5 بيتحسب على الملف كله **قبل** ما يتسمّى `dest`، يعني مفيش مثبّت بيتفتح على
     * ملف ناقص: الناقص بيفضل `.part` ومابيتسمّاش APK.
     */
    fun download(
        url: String,
        expectMd5: String,
        expectSize: Long,
        dest: File,
        timeoutMs: Int = 90000,
        cancelled: () -> Boolean = { false },
        /**
         * حارس الأصل. الافتراضي هو [urlAllowed] بتاع الإنتاج؛ التست بس بيوسّعه لسيرفر
         * محلي عشان يقيس ٢٠٦/٢٠٠/٤١٦/الإلغاء على شبكة حقيقية من غير ما يخرج للإنترنت.
         */
        allowCheck: (String) -> Boolean = { urlAllowed(it) },
        onProgress: (DownloadProgress) -> Unit = {}
    ): String? {
        if (!allowCheck(url)) return "الرابط مش من أصل معروف"
        val want = expectMd5.lowercase()
        dest.parentFile?.mkdirs()

        // (١) ملف كامل وسليم من مرة فاتت: مفيش تنزيل.
        if (dest.exists() && expectSize > 0 && dest.length() == expectSize && md5OfFile(dest) == want) {
            onProgress(DownloadProgress(expectSize, expectSize, 0))
            return null
        }
        if (dest.exists()) dest.delete()

        // **اسم الجزء مربوط بالنسخة**: نسخة تانية = بايتات تانية، والاستكمال عليها
        // بيدّي ملف مستحيل يطابق الـmd5 (ملاحظة المراجع ٣١/١٢).
        val part = partFile(dest, want)
        // أجزاء نسخ قديمة في نفس المجلد مالها لازمة — بتتشال أول ما نبدأ تنزيل جديد.
        dest.parentFile?.listFiles()?.forEach { f ->
            if (f.name.startsWith(dest.name + ".") && f.name.endsWith(".part") && f.name != part.name) {
                runCatching { f.delete() }
            }
        }
        var start = resumeFrom(if (part.exists()) part.length() else 0L, expectSize)
        if (start == 0L && part.exists()) part.delete()

        var conn: HttpURLConnection? = null
        return try {
            // محاولتين كتير: التانية بس لو السيرفر رد ٤١٦ (المدى المطلوب مش موجود
            // عنده — يعني الجزء اللي عندنا مالوش لازمة). من غير كده كان بيقفل للأبد.
            var attempt = 0
            while (true) {
                if (cancelled()) return "التنزيل اتلغى"
                conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = timeoutMs
                    readTimeout = timeoutMs
                    instanceFollowRedirects = true
                    if (start > 0L) setRequestProperty("Range", "bytes=" + start + "-")
                }
                val code = conn!!.responseCode
                if (code == 416 && start > 0L && attempt == 0) {
                    attempt++
                    runCatching { conn!!.disconnect() }
                    part.delete()
                    start = 0L
                    continue
                }
                if (code !in 200..299) return "الخادم رفض التحميل"
                // ٢٠٦ = كمّل من حيث وقفنا. أي حاجة تانية = السيرفر ماعملش Range.
                if (start > 0L && code != HttpURLConnection.HTTP_PARTIAL) {
                    start = 0L
                    part.delete()
                }
                break
            }
            val live = conn!!
            val total = if (expectSize > 0) expectSize
            else (start + live.contentLength.toLong()).coerceAtLeast(0L)
            var written = start
            var lastAt = System.currentTimeMillis()
            var lastDone = start
            onProgress(DownloadProgress(written, total, 0))
            live.inputStream.use { input ->
                java.io.FileOutputStream(part, start > 0L).use { out ->
                    val buf = ByteArray(32 * 1024)
                    while (true) {
                        // **الإلغاء بيتسأل جوّه اللوب** — `job.cancel()` لوحده مابيقطعش
                        // قراية على الشبكة.
                        if (cancelled()) {
                            runCatching { live.disconnect() }
                            return "التنزيل اتلغى"
                        }
                        val n = input.read(buf)
                        if (n <= 0) break
                        out.write(buf, 0, n)
                        written += n
                        val now = System.currentTimeMillis()
                        if (now - lastAt >= 200L) {
                            val bps = ((written - lastDone) * 1000L) / (now - lastAt).coerceAtLeast(1L)
                            onProgress(DownloadProgress(written, total, bps))
                            lastAt = now
                            lastDone = written
                        }
                    }
                }
            }
            onProgress(DownloadProgress(written, total, 0))

            if (expectSize > 0 && written != expectSize) {
                // **`.part` مابيتمسحش**: ده اللي المرة الجاية بتكمّل منه.
                if (written > expectSize) {
                    part.delete()
                    return "الحجم أكبر من المنشور"
                }
                return "التنزيل وقف قبل الآخر — المرة الجاية يكمّل من نفس المكان"
            }
            // توقيع ZIP على الملف الكامل: ملف نصّي أو HTML مش هيتسطّب.
            if (!startsWithPk(part)) {
                part.delete()
                return "الملف مش APK"
            }
            val got = md5OfFile(part)
            if (got == null || got != want) {
                // بايتات غلط: الاستكمال عليها هيبني ملف غلط للأبد، فبتتمسح.
                part.delete()
                return "التحميل مش سليم، جرّب تاني"
            }
            if (!part.renameTo(dest)) {
                part.copyTo(dest, overwrite = true)
                part.delete()
            }
            null
        } catch (t: Throwable) {
            // الشبكة وقعت في النص: `.part` بيفضل زي ما هو، والمرة الجاية بتكمّل.
            "التنزيل وقف — المرة الجاية يكمّل من نفس المكان"
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    /**
     * نبدأ من الأول ولا نكمّل؟ `have` = اللي عندنا في `.part`.
     *
     * صفر أو سالب = من الأول. ولو عندنا أكتر من الحجم المنشور (ملف قديم/تالف) =
     * من الأول كمان، لأن الاستكمال عليه بيدّي ملف مستحيل يطابق.
     */
    /**
     * ملف الجزء: **اسمه فيه أول ٨ حروف من الـmd5**. نسخة جديدة = اسم جديد، فالاستكمال
     * مابيختلطش ببايتات نسخة قديمة (ملاحظة المراجع ٣١/١٢ ٣:٤٤). والحوار بيستخدم نفس
     * الدالة عشان يعرف فيه جزء محفوظ ولا لأ.
     */
    fun partFile(dest: File, md5: String): File = File(dest.path + "." + md5.lowercase().take(8) + ".part")

    fun resumeFrom(have: Long, expectSize: Long): Long = when {
        have <= 0L -> 0L
        expectSize > 0L && have >= expectSize -> 0L
        else -> have
    }

    /** تدفّق على الملف كله — الـAPK ١٤ ميجا، فقرايته في الرام بتوقّع التطبيق. */
    fun md5OfFile(f: File): String? = try {
        val digest = MessageDigest.getInstance("MD5")
        f.inputStream().use { input ->
            val buf = ByteArray(32 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n <= 0) break
                digest.update(buf, 0, n)
            }
        }
        digest.digest().joinToString("") { String.format(Locale.ROOT, "%02x", it) }
    } catch (t: Throwable) {
        null
    }

    private fun startsWithPk(f: File): Boolean = try {
        val head = ByteArray(2)
        val n = f.inputStream().use { it.read(head) }
        n == 2 && head[0] == 'P'.code.toByte() && head[1] == 'K'.code.toByte()
    } catch (t: Throwable) {
        false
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

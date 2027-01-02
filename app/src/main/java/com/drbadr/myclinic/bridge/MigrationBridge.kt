package com.drbadr.myclinic.bridge

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.drbadr.myclinic.core.AppUpdateCheck
import com.drbadr.myclinic.core.DownloadProgress
import com.drbadr.myclinic.core.Fmt
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * الجسر للحزمة الجديدة `com.drbadr.myclinic.app`.
 *
 * **ليه مسار لوحده مش `AppUpdate`:** `AppUpdateCheck.verifyApk` بيرفض أي ملف حزمته
 * مش حزمة التطبيق الشغّال، و`UpdateInstaller` بينادي
 * `params.setAppPackageName(context.packageName)`. الاتنين صح للتحديث الذاتي، ومستحيل
 * يشتغلوا مع حزمة تانية — توثيق أندرويد على `setAppPackageName`: «لو الـAPK مش مطابق
 * للاسم ده التثبيت بيفشل». فالجسر مالوش أي علاقة بيهم، لا في القراية ولا في التحقق
 * ولا في التثبيت.
 *
 * **ليه جلسة `PackageInstaller` مش `Intent`:** مسار `ACTION_VIEW` + `FileProvider`
 * فشل في المستودع ده أربع رنّات على api30 وapi33 («There was a problem parsing the
 * package» والملف نفسه سليم — التفاصيل في `UpdateInstaller.kt`). فالأساس هنا جلسة،
 * والـ`Intent` خطة تانية بس لو الجلسة نفسها مااتفتحتش.
 *
 * **مفيش صلاحية جديدة:** الجلسة العادية بتخلي أندرويد يعرض شاشة التأكيد بتاعته.
 * `USER_ACTION_NOT_REQUIRED` (اللي بيتخطاها) محتاج `UPDATE_PACKAGES_WITHOUT_USER_ACTION`
 * وده **مش مضاف** بقصد.
 *
 * مصدر الحقيقة ملف واحد على نفس أصل `/dl`: `download/app-version-app.json`، شكله:
 * `{"versionCode":12,"versionName":"1.0.0 (12)-app","url":"https://…/my-clinic-app.apk",
 *   "md5":"…32 hex…","size":15046012,"package":"com.drbadr.myclinic.app"}`
 * و`package` اختياري — لو موجود ولقيته مش الحزمة الجديدة، الملف بيترفض.
 */
data class BridgeRelease(
    val versionCode: Int,
    val versionName: String,
    val url: String,
    val md5: String,
    val size: Long,
    val packageName: String = MigrationBridge.NEW_PACKAGE
)

object MigrationBridge {

    /** الحزمة الجديدة المسجّلة عند جوجل. */
    const val NEW_PACKAGE = "com.drbadr.myclinic.app"

    /** ملف نسخة التطبيق الجديد — جنب `app-version.json` بالحرف. */
    const val MANIFEST_URL = "https://3slambadr-svg.github.io/clinic-app/download/app-version-app.json"

    /**
     * نفس أصلين `AppUpdateCheck` بالحرف (ومفيش أي هوست تاني). القايمة مكتوبة هنا
     * مستقلة عن `AppUpdate` بقصد — المسارين منفصلين — و`MigrationBridgeTest` بيتأكد
     * إن القايمتين لسه متطابقتين، فأي تعديل في واحدة بيبان فورًا.
     */
    val ALLOWED_PREFIXES = listOf(
        "https://3slambadr-svg.github.io/clinic-app/download/",
        "https://clinic-bot.3slambadr.workers.dev/"
    )

    private const val PREFS = "migration_bridge"
    private const val K_SEEN = "seen_version"

    /** اسم ملف التطبيق الجديد — جوّه `updates/` عشان `update_paths.xml` تشاركه. */
    private const val APK_NAME = "my-clinic-app.apk"

    fun urlAllowed(url: String): Boolean =
        url.startsWith("https://") && ALLOWED_PREFIXES.any { url.startsWith(it) }

    /**
     * قراية الملف. مكتوبة بالإيد (زي `AppUpdateCheck.parse`) عشان تتفحص على الـJVM
     * من غير جهاز، والملف مفلطح.
     *
     * بترفض: رقم نسخة مش موجب، رابط مش على أصل معروف، md5 مش ٣٢ حرف hex، حجم مش موجب،
     * أو `package` موجود ومش الحزمة الجديدة.
     */
    fun parse(text: String, expectPackage: String = NEW_PACKAGE): BridgeRelease? {
        fun field(name: String): String? {
            val m = Regex(
                "\"" + Regex.escape(name) + "\"\\s*:\\s*\"([^\"]*)\"|\\\"" +
                    Regex.escape(name) + "\"\\s*:\\s*([-0-9]+)"
            ).find(text) ?: return null
            return m.groupValues[1].ifEmpty { m.groupValues[2] }
        }
        val code = Fmt.latinDigits(field("versionCode").orEmpty()).toIntOrNull() ?: return null
        val url = field("url")?.trim().orEmpty()
        val md5 = field("md5")?.trim()?.lowercase().orEmpty()
        val size = Fmt.latinDigits(field("size").orEmpty()).toLongOrNull() ?: 0L
        val pkg = field("package")?.trim()?.ifEmpty { null } ?: expectPackage
        if (code <= 0) return null
        if (url.isBlank() || !urlAllowed(url)) return null
        if (md5.length != 32 || !md5.all { it in '0'..'9' || it in 'a'..'f' }) return null
        if (size <= 0L) return null
        if (pkg != expectPackage) return null
        return BridgeRelease(
            versionCode = code,
            versionName = field("versionName").orEmpty(),
            url = url,
            md5 = md5,
            size = size,
            packageName = pkg
        )
    }

    /** مفيش استثناء بيطلع من هنا: أي فشل = `null` = التطبيق ساكت. */
    fun fetch(
        url: String = MANIFEST_URL,
        timeoutMs: Int = 6000,
        expectPackage: String = NEW_PACKAGE
    ): BridgeRelease? = try {
        if (!urlAllowed(url)) null else {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                requestMethod = "GET"
                setRequestProperty("Cache-Control", "no-cache")
            }
            try {
                if (conn.responseCode in 200..299) {
                    parse(conn.inputStream.bufferedReader().readText(), expectPackage)
                } else null
            } finally {
                conn.disconnect()
            }
        }
    } catch (t: Throwable) {
        null
    }

    /**
     * البانر يظهر إمتى؟ مرة واحدة لكل نسخة، ومابيرجعش غير لنسخة أحدث، ومابيظهرش خالص
     * لو الحزمة الجديدة مركّبة فعلًا (ساعتها مفيش حاجة ينقلّه لها).
     */
    fun shouldShow(seenVersion: Int, releaseVersionCode: Int, installed: Boolean): Boolean =
        !installed && releaseVersionCode > seenVersion

    fun seenVersion(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(K_SEEN, 0)

    fun markSeen(context: Context, versionCode: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(K_SEEN, versionCode).apply()
    }

    fun isInstalled(context: Context, pkg: String = NEW_PACKAGE): Boolean = try {
        context.packageManager.getPackageInfo(pkg, 0)
        true
    } catch (t: Throwable) {
        false
    }

    /** مكان الـAPK: `filesDir/updates` — نفس مسار `update_paths.xml`، فمفيش provider جديد. */
    fun apkFile(context: Context): File = File(File(context.filesDir, "updates"), APK_NAME)

    /**
     * تنزيل بيتحقق من الحجم والـmd5. بيعيد استخدام دالة التنزيل بتاعة التحديث
     * (استكمال + إلغاء حقيقي + فحص توقيع ZIP) لأنها **مش** بتفترض أي حزمة —
     * اللي بيفترض الحزمة هو `verifyApk` بتاع التحديث، وده اللي بنستبدله هنا.
     */
    fun download(
        context: Context,
        release: BridgeRelease,
        dest: File = apkFile(context),
        cancelled: () -> Boolean = { false },
        onProgress: (DownloadProgress) -> Unit = {}
    ): String? = AppUpdateCheck.download(
        url = release.url,
        expectMd5 = release.md5,
        expectSize = release.size,
        dest = dest,
        cancelled = cancelled,
        allowCheck = { urlAllowed(it) },
        onProgress = onProgress
    )

    /**
     * الملف ده فعلاً الحزمة الجديدة؟ بيرجع سبب الرفض أو `null`.
     *
     * الحزمة والرقم بيتقروا من **الـAPK نفسه** (`getPackageArchiveInfo`)، مش من الملف
     * اللي نزّلناه: ملف اسمه `.apk` مش دليل إنه التطبيق اللي احنا عايزينه.
     */
    fun verifyApk(
        context: Context,
        file: File,
        targetPackage: String = NEW_PACKAGE,
        minVersionCode: Long = 0L
    ): String? {
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
            PackageManager.GET_SIGNING_CERTIFICATES else @Suppress("DEPRECATION") PackageManager.GET_SIGNATURES
        val archive = context.packageManager.getPackageArchiveInfo(file.absolutePath, flags)
            ?: return "الملف مش تطبيق"
        if (archive.packageName != targetPackage) return "الملف مش للحزمة الجديدة"
        val code = archiveCode(archive)
        if (code < minVersionCode) return "الملف أقدم من المنشور"
        return null
    }

    /** اسم الحزمة اللي جوه الـAPK — للتشخيص والتستات. */
    fun archivePackage(context: Context, file: File): String? = try {
        context.packageManager.getPackageArchiveInfo(file.absolutePath, 0)?.packageName
    } catch (t: Throwable) {
        null
    }

    /** رقم النسخة اللي جوه الـAPK. */
    fun archiveVersionCode(context: Context, file: File): Long = try {
        val info = context.packageManager.getPackageArchiveInfo(file.absolutePath, 0)
        if (info == null) -1L else archiveCode(info)
    } catch (t: Throwable) {
        -1L
    }

    private fun archiveCode(info: android.content.pm.PackageInfo): Long =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode
        else @Suppress("DEPRECATION") info.versionCode.toLong()

    /** يقدر يفتح المثبّت أصلًا؟ (أندرويد ٨+ محتاج إذن «مصادر غير معروفة» للتطبيق ده) */
    fun canInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    /** شاشة السماح للتطبيق ده بالتثبيت — بنفس حزمة التطبيق، مش شاشة عامة. */
    fun unknownSourcesIntent(context: Context): Intent =
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, android.net.Uri.parse("package:" + context.packageName))

    /**
     * فتح جلسة تثبيت للحزمة [targetPackage] وكتابة الملف فيها و`commit`.
     *
     * `setAppPackageName(targetPackage)` — **مش** `context.packageName`؛ ده الفرق
     * الوحيد عن `UpdateInstaller` اللي بيخلي التثبيت لحزمة تانية ممكن أصلًا.
     *
     * بترجع `true` لو الجلسة اتفتحت واتكتب فيها واتعمل commit (النظام بعدها بيعرض
     * تأكيده ويبعت النتيجة على [BridgeInstallReceiver]).
     */
    fun install(context: Context, apk: File, targetPackage: String = NEW_PACKAGE): Boolean = try {
        if (!apk.exists() || apk.length() <= 0L) {
            lastResult = "الملف مش موجود"
            false
        } else {
            val pi = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            params.setAppPackageName(targetPackage)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
            }
            val id = pi.createSession(params)
            lastSessionId = id
            val session = pi.openSession(id)
            apk.inputStream().use { input ->
                session.openWrite("apk", 0L, apk.length()).use { out ->
                    input.copyTo(out, 64 * 1024)
                    session.fsync(out)
                }
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            else PendingIntent.FLAG_UPDATE_CURRENT
            val done = PendingIntent.getBroadcast(
                context, id, Intent(context, BridgeInstallReceiver::class.java), flags
            )
            lastStatus = -999
            lastPendingIntent = null
            session.commit(done.intentSender)
            lastResult = "الجلسة اتفتحت ($id) للحزمة $targetPackage"
            true
        }
    } catch (t: Throwable) {
        lastResult = t.javaClass.simpleName + ": " + (t.message ?: "")
        false
    }

    /**
     * الخطة التانية بس: `Intent` للمثبّت. مسار فشل قبل كده في المستودع ده أربع مرات،
     * فمش بيتنادى غير لو الجلسة نفسها مااتفتحتش.
     */
    fun openInstaller(context: Context, apk: File): Boolean = try {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".updates", apk)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        lastResult = "اتفتح بمثبّت النظام (Intent)"
        true
    } catch (t: Throwable) {
        lastResult = "المثبّت مافتحش: " + t.javaClass.simpleName
        false
    }

    // ---- حالة آخر محاولة: للسجل والتستات، مش للشاشة ----
    @Volatile var lastResult: String = ""
    @Volatile var lastSessionId: Int = -1
    @Volatile var lastStatus: Int = -999
    @Volatile var lastPendingIntent: Intent? = null
}

/**
 * نتيجة جلسة التثبيت من النظام.
 *
 * **`-1` مش فشل — ده `STATUS_PENDING_USER_ACTION`**: النظام بيقول «عندي شاشة تأكيد
 * جاهزة، اعرضها». لو سيبتها من غير `startActivity` التثبيت مايكملش أبدًا.
 */
class BridgeInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, -999)
        val why = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
        MigrationBridge.lastStatus = status
        MigrationBridge.lastResult = "status=$status $why"
        android.util.Log.i("MigrationBridge", "install result status=$status msg=$why")
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            @Suppress("DEPRECATION")
            val ui = intent.getParcelableExtra(Intent.EXTRA_INTENT) as? Intent
            MigrationBridge.lastPendingIntent = ui
            if (ui != null) {
                val go = Intent(ui)
                if (context !is Activity) go.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(go) }
            }
            return
        }
        if (status == PackageInstaller.STATUS_SUCCESS) {
            runCatching { MigrationBridge.apkFile(context).delete() }
        }
    }
}

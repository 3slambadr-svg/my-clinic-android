package com.drbadr.myclinic.core

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import java.io.File

/**
 * تثبيت التحديث عن طريق **جلسة `PackageInstaller`**، مش بشاشة المثبّت القديمة.
 *
 * ليه: مسار `ACTION_VIEW` + `FileProvider` فشل على api30 وapi33 أربع مرات متتالية
 * (52838698766، 52840820902، 52843966520): المثبّت بيفتح ويقول «There was a problem
 * parsing the package» بينما التطبيق نفسه قرا نفس الملف بـ`PackageManager` وقارن
 * الحزمة والتوقيع والرقم وعدّى. يعني الملف سليم واللي مكسور هو توصيل الملف للمثبّت.
 *
 * الجلسة بتاخد البايتات من التطبيق مباشرة للنظام — مفيش URI، مفيش تطبيق وسيط،
 * ومفيش إذن قراءة ممكن يضيع. أندرويد هو اللي بيعرض شاشة التأكيد بتاعته.
 */
object UpdateInstaller {

    /** علامة السجل: `adb logcat -s UpdateInstaller` بيقول رأي النظام بالحرف. */
    const val TAG = "UpdateInstaller"

    /** نتيجة آخر محاولة — للسجل والتشخيص، مش للشاشة. */
    @Volatile
    var lastResult: String = ""

    /**
     * بترجع `true` لو الجلسة اتفتحت واتكتب فيها الملف واتعمل commit.
     * `false` = مفيش تثبيت، والسبب في [lastResult].
     */
    fun install(context: Context, apk: File): Boolean = try {
        if (!apk.exists() || apk.length() <= 0L) {
            lastResult = "الملف مش موجود"
            false
        } else {
            val pi = context.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(
                PackageInstaller.SessionParams.MODE_FULL_INSTALL
            )
            params.setAppPackageName(context.packageName)
            // **شاشة تأكيد النظام مطلوبة.** رن 52849275027: الجلسة اتكتبت (14,082,115
            // بايت) و`commit` رجع في ٤٦ مللي بـ`status=-1 msg=` فاضي — يعني النظام رفض
            // الجلسة قبل أي شاشة. `USER_ACTION_REQUIRED` بيخلي أندرويد يعرض تأكيده
            // (وده المسار الطبيعي لتطبيق عادي بيحدّث نفسه)، بدل رفض صامت.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
            }
            val id = pi.createSession(params)
            // **الجلسة مابتتقفلش هنا.** `openSession(id).use { }` بينادي `close()` بعد
            // `commit` مباشرة، و`close()` بيُلغي الجلسة قبل ما النظام يعالجها — والنتيجة
            // `status=-1 msg=` في أقل من ١٠٠ مللي (رن 52856025174). `commit` هو اللي
            // بيقفل الجلسة لما يخلص، حسب توثيق `PackageInstaller`.
            val session = pi.openSession(id)
            run {
                apk.inputStream().use { input ->
                    session.openWrite("apk", 0L, apk.length()).use { out ->
                        input.copyTo(out, 64 * 1024)
                        session.fsync(out)
                    }
                }
                // `FLAG_MUTABLE`: النظام بيحط نتيجته في الـIntent ده. من غيرها الـcommit
                // بيرمي على أندرويد ١٢+.
                val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                else PendingIntent.FLAG_UPDATE_CURRENT
                val done = PendingIntent.getBroadcast(
                    context, id, Intent(context, UpdateInstallReceiver::class.java), flags
                )
                session.commit(done.intentSender)
                android.util.Log.i(TAG, "committed session=$id size=${apk.length()}")
            }
            lastResult = "الجلسة اتفتحت ($id)"
            true
        }
    } catch (t: Throwable) {
        lastResult = t.javaClass.simpleName + ": " + (t.message ?: "")
        android.util.Log.w(TAG, "session failed: " + lastResult)
        false
    }
}

/** نتيجة التثبيت من النظام: بنسجّلها، والتطبيق نفسه بيتمسح/بيتبدّل وقتها. */
class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, -999)
        val why = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
        UpdateInstaller.lastResult = "status=$status $why"
        android.util.Log.i(UpdateInstaller.TAG, "result status=$status msg=$why")
        // **`-1` مش فشل — ده `STATUS_PENDING_USER_ACTION`.** النظام بيقول «عندي شاشة
        // تأكيد جاهزة، اعرضها». كنا بنعدّه فشل ونسيبه، فالتثبيت ماكانش بيكمل أبدًا
        // (أربع رنّات: status=-1 msg= في أقل من ١٥٠ مللي، ونفس الملف بيتسطّب بـadb).
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            // **الشكل القديم مش المطوّر.** النسخة اللي بتاخد `Class` اتولدت في API 33،
            // وبوابة S15 بترفضها على minSdk 26 (`the typed getParcelableExtra is API 33`).
            @Suppress("DEPRECATION")
            val ui = intent.getParcelableExtra(Intent.EXTRA_INTENT) as? Intent
            if (ui != null) {
                runCatching {
                    context.startActivity(ui.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            return
        }
        if (status == PackageInstaller.STATUS_SUCCESS) {
            // التطبيق الجديد بقى هو التطبيق؛ الملف اللي نزّلناه مابقاش له لزمة.
            runCatching { java.io.File(context.filesDir, "updates/my-clinic.apk").delete() }
        }
    }
}

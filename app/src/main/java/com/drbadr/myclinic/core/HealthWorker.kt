package com.drbadr.myclinic.core

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.drbadr.myclinic.BuildConfig
import java.util.concurrent.TimeUnit

/**
 * فحص الأعطال كل نص ساعة — «السحابة بتتقرا؟ النسخة الاحتياطية بتتعمل؟ فيه خطأ؟».
 *
 * ليه موجود: الدكتور طلبه ٢٠-٢١/١٢ (فحص للسحابة ودرايف وأخطاء التطبيق كل نص ساعة،
 * ليل ونهار)، وماكانش موجود خالص. اللي كان موجود إشعارات **على مسار الفشل نفسه**:
 * المزامنة بتقول لما قراية تفشل، والباكب بيقول لما يرفض، و`Diag` بيقول لما خطأ
 * يستاهل. وكلهم ليهم نفس الثغرة: **الحاجة اللي مااتشغلتش أصلاً مابتبلّغش عن نفسها**.
 * مزامنة ماتت، أو باكب مابقاش بيتجدول، أو حساب خرج — كلها صمت.
 *
 * والفرق عن الجيران، عشان مايتعارضوش:
 *  - [SyncWorker] بيقول «قراية فشلت» (مسار الحدث). الفحص هنا بيقول «مفيش قراية من
 *    ٢٥ دقيقة» — الحالة اللي مفيش حد بيلاحظها.
 *  - [QueueWatch] بيسأل عن الطابور بس. الفحص هنا مابيلمسش الطابور.
 *  - [BackupWorker] بيقول لما الرفع نفسه يفشل. الفحص هنا بيقول لما **مفيش نجاح**
 *    من أكتر من ٢٦ ساعة، يعني لما العامل مااتشغلش من الأصل.
 *  - مفيش قراية من السحابة هنا ولا كتابة: كل اللي بيتقرا علامات محلية على الجهاز
 *    ([NotifyHealth]، [HealthState]) وحالة الشبكة. تكلفته صفر على حصة فايربيز.
 *
 * و`no constraint` مقصود: لو حطّينا `CONNECTED` زي باقي العمال، الفحص مايشتغلش في
 * الحالة اللي بيوجد عشانها (نت واقف من ساعتين).
 */
class HealthWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return Result.success()
        val ctx = applicationContext
        // المدير بس: ده شغل جهاز الدكتور، زي كل تنبيهات الحالة.
        if (!NotifyGate.isManager(ctx)) return Result.success()
        val now = System.currentTimeMillis()
        val signedIn = AuthGate.current() is CloudAuth.SignedIn
        val online = NetWatch.online(ctx)
        val errorAt = HealthState.lastErrorAt(ctx)
        // خطأ لسه مااتقالش، وأحدث من ساعة: القديم اتحل أو بقى تاريخ.
        val fresh = errorAt > 0L && errorAt > HealthState.errorSeenAt(ctx) &&
            now - errorAt <= HealthCheck.ERROR_FRESH_MS
        val problems = HealthCheck.problems(
            now = now,
            signedIn = signedIn,
            online = online,
            lastCloudReadAt = NotifyHealth.lastCheckAt(ctx),
            lastBackupOkAt = HealthState.lastBackupOkAt(ctx),
            errorFresh = fresh,
            lastErrorLabel = HealthState.lastErrorLabel(ctx)
        )
        for (p in problems) {
            NotifyGate.once(ctx, KEY + p.key, p.gapMs, p.title, p.body, "diagnostics")
        }
        // الحالة رجعت طبيعية: أول عطل بعدها يتبلّغ من جديد (نفس قاعدة المزامنة).
        for (key in listOf(HealthCheck.CLOUD, HealthCheck.BACKUP)) {
            if (problems.none { it.key == key }) NotifyGate.clear(ctx, KEY + key)
        }
        if (fresh) HealthState.markErrorSeen(ctx, errorAt)
        return Result.success()
    }

    companion object {
        /** البادئة اللي بتفصل مفاتيح الفحص عن مفاتيح المزامنة والباكب في [NotifyGate]. */
        private const val KEY = "health:"
    }
}

/** القرار النقي: علامات محلية داخلة، مشاكل خارجة. بيتفحص باختبار وحدة. */
object HealthCheck {

    const val CLOUD = "cloud"
    const val BACKUP = "backup"
    const val ERRORS = "errors"

    /** نفس حد [NotifyHealth.STALE_MS]: المزامنة كل ١٥ دقيقة، فـ٢٥ دقيقة = مفيش قراية. */
    const val CLOUD_STALE_MS = 25L * 60L * 1000L

    /** الباكب كل ١٢ ساعة؛ ٢٦ ساعة معناها إن جولة كاملة فاتت من غير نجاح. */
    const val BACKUP_SILENT_MS = 26L * 60L * 60L * 1000L

    /** خطأ أحدث من ساعة يستاهل تنبيه؛ الأقدم اتحل أو بقى تاريخ. */
    const val ERROR_FRESH_MS = 60L * 60L * 1000L

    const val CLOUD_GAP_MS = 3L * 60L * 60L * 1000L
    const val BACKUP_GAP_MS = 12L * 60L * 60L * 1000L
    const val ERROR_GAP_MS = 6L * 60L * 60L * 1000L

    data class Problem(val key: String, val title: String, val body: String, val gapMs: Long)

    /**
     * [signedIn] الأول: من غير حساب مفيش حاجة تتفحص، وتنبيه «السحابة واقفة» على جهاز
     * مسجّل خروج كذب.
     *
     * [online] بيمنع كذبة واحدة بالتحديد: النت مقطوع = مفيش قراية = «السحابة واقفة»
     * وهي شغالة. من غير النت مابنقولهاش.
     */
    fun problems(
        now: Long,
        signedIn: Boolean,
        online: Boolean,
        lastCloudReadAt: Long,
        lastBackupOkAt: Long,
        errorFresh: Boolean,
        lastErrorLabel: String
    ): List<Problem> {
        if (!signedIn) return emptyList()
        val out = mutableListOf<Problem>()
        // 0 = لسه مفيش قراءة ولا نجاح: تثبيت جديد مش عطل.
        if (online && lastCloudReadAt > 0L && now - lastCloudReadAt > CLOUD_STALE_MS) {
            out.add(
                Problem(
                    CLOUD,
                    "السحابة مش بتتقرا",
                    "مفيش قراية من " + minutes(now - lastCloudReadAt) + " دقيقة — " +
                        "الحجوزات والدفعات مش بتوصل",
                    CLOUD_GAP_MS
                )
            )
        }
        if (lastBackupOkAt > 0L && now - lastBackupOkAt > BACKUP_SILENT_MS) {
            out.add(
                Problem(
                    BACKUP,
                    "النسخة الاحتياطية واقفة",
                    "آخر نسخة نجحت من " + hours(now - lastBackupOkAt) + " ساعة",
                    BACKUP_GAP_MS
                )
            )
        }
        if (errorFresh) {
            val what = lastErrorLabel.ifBlank { "التطبيق" }
            out.add(
                Problem(
                    ERRORS,
                    "خطأ في التطبيق",
                    "آخر خطأ في " + what + " — افتح سجل الأخطاء",
                    ERROR_GAP_MS
                )
            )
        }
        return out
    }

    private fun minutes(ms: Long): Long = ms / 60_000L
    private fun hours(ms: Long): Long = ms / 3_600_000L
}

/**
 * علامات الفحص على الجهاز: آخر نجاح للباكب، وآخر خطأ اتسجل.
 *
 * ليه محلية ومش في السحابة: الفحص بيرصد **الجهاز ده**، والكتابة في السحابة عشان
 * نعرف إن السحابة واقفة هي الدائرة المفرغة نفسها.
 */
object HealthState {

    private const val PREFS = "clinic_health"
    private const val K_BACKUP_OK = "backup_ok_at"
    private const val K_ERROR_AT = "error_at"
    private const val K_ERROR_LABEL = "error_label"
    private const val K_ERROR_SEEN = "error_seen_at"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun lastBackupOkAt(ctx: Context): Long = prefs(ctx).getLong(K_BACKUP_OK, 0L)

    fun backupOk(ctx: Context) {
        prefs(ctx).edit().putLong(K_BACKUP_OK, System.currentTimeMillis()).apply()
    }

    fun lastErrorAt(ctx: Context): Long = prefs(ctx).getLong(K_ERROR_AT, 0L)

    fun lastErrorLabel(ctx: Context): String = prefs(ctx).getString(K_ERROR_LABEL, "") ?: ""

    /** بيتنادى من [Diag.record] لما الخطأ يستاهل تنبيه (`alert = true`). */
    fun noteError(ctx: Context, label: String) {
        prefs(ctx).edit()
            .putLong(K_ERROR_AT, System.currentTimeMillis())
            .putString(K_ERROR_LABEL, label)
            .apply()
    }

    fun errorSeenAt(ctx: Context): Long = prefs(ctx).getLong(K_ERROR_SEEN, 0L)

    fun markErrorSeen(ctx: Context, at: Long) {
        prefs(ctx).edit().putLong(K_ERROR_SEEN, at).apply()
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().clear().apply()
    }
}

/** الجدولة: كل ٣٠ دقيقة، من غير شرط شبكة، ومش بتتكرر مرتين. */
object HealthSchedule {

    const val NAME = "clinic-health-30m"

    fun ensure(ctx: Context) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        val req = PeriodicWorkRequestBuilder<HealthWorker>(30, TimeUnit.MINUTES)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun cancel(ctx: Context) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        WorkManager.getInstance(ctx).cancelUniqueWork(NAME)
    }
}

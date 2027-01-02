package com.drbadr.myclinic.core

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.platform.PrefsStore
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit

/**
 * النسخة الاحتياطية كل 12 ساعة: يبني نفس الحمولة اللي الصفحة بتقراها،
 * يرفعها على درايف في فولدر «Clinic App Backups»، ويحتفظ بآخر 15.
 *
 * القاعدة: مفيش توكن يعني مفيش رفع. الباكب مابيدّعيش إنه اشتغل —
 * بيسجّل السبب ويرجع retry، وWorkManager بيحاول تاني بفاصل متزايد.
 */
/** `srv=bookings:92,payments:121` من وصف النسخة السابقة. */
internal fun parseSrvCounts(description: String?): Map<String, Int> {
    if (description.isNullOrBlank()) return emptyMap()
    val part = description.split("·").map { it.trim() }.firstOrNull { it.startsWith("srv=") } ?: return emptyMap()
    return part.removePrefix("srv=").split(",").mapNotNull { kv ->
        val i = kv.lastIndexOf(':')
        // **أرقام عربية على تليفون عربي** (S15): الوصف ممكن يرجع بأرقام عربية-هندية،
        // و`toIntOrNull` بيرفضها — فالحارس كان بيشوف الوصف كأنه فاضي ويسمح بنسخة ناقصة.
        if (i <= 0) null else kv.substring(0, i) to (latinDigits(kv.substring(i + 1)).toIntOrNull() ?: return@mapNotNull null)
    }.toMap()
}

/**
 * المجموعات اللي عددها **قلّ** عن النسخة السابقة: الاسم → (الجديد، القديم).
 *
 * دالة نقية عشان تتختبر من غير جهاز ومن غير فايربيج: القرار ده هو اللي بيمنع
 * نسخة ناقصة ترفع وتتحسب كاملة. مجموعة مش موجودة في الوصف القديم مابتتحسبش
 * «قلّت» (أول نسخة بتشيلها، مفيش مقارنة).
 */
/**
 * أرقام عربية-هندية (٠-٩) لأرقام ASCII.
 *
 * على تليفون لغته `ar-EG`، أي رقم جاي من نص برّه (وصف نسخة، ملف، لصق) ممكن يكون
 * بالأرقام العربية. `toIntOrNull` بيرفضها، والقارئ بيعتبر القيمة غلط في صمت.
 */
internal fun latinDigits(s: String): String = buildString(s.length) {
    for (c in s) {
        val i = ARABIC_DIGITS.indexOf(c)
        append(if (i >= 0) ('0' + i) else c)
    }
}

private const val ARABIC_DIGITS = "\u0660\u0661\u0662\u0663\u0664\u0665\u0666\u0667\u0668\u0669"

internal fun droppedCounts(
    prev: Map<String, Int>,
    now: Map<String, Int>
): Map<String, Pair<Int, Int>> = now.mapNotNull { (c, n) ->
    val before = prev[c] ?: return@mapNotNull null
    if (n < before) c to (n to before) else null
}.toMap()

class BackupWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    /**
     * النسخة بقت تمر على [BackupRun]: قراية من السيرفر بس، ومانيفست، ورفع على مرحلتين.
     *
     * اللي اتشال من هنا: بناء الحمولة من مرآة الجهاز بعد `loadFullFromServer`. السبب
     * إن المرآة بتتقص عند سقف (`FULL_READ_LIMIT`) وبتحتاج قراية كل حاجة الأول —
     * والقراية بقت بتتم في [BackupReader] من السيرفر صفحة صفحة، والعدد بيتأكد قبل
     * وبعد، فأي مجموعة ناقصة بتفشل النسخة بدل ما تتكتب ناقصة.
     */
    override suspend fun doWork(): Result {
        // نسخة القراءة فقط: الباكب بيرفع على درايف، وده كتابة برضه.
        if (BuildConfig.READ_ONLY) return Result.success()
        // النسخة التجريبية مالهاش سحابة حقيقية ولا درايف: مفيش نسخة تتقال عليها.
        if (BuildConfig.DEMO_MODE) return Result.success()
        val diag = Diag

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            diag.record("BACKUP", "مفيش حساب مسجّل", "مفيش نسخة احتياطية — الباكب مستني دخول")
            return Result.retry()
        }
        // عضوية مفعّلة شرط للنسخة: حساب اتوقف مابيرفعش بيانات العيادة على درايف.
        if (!MembershipGate.active(uid)) {
            diag.record("BACKUP", "الحساب مش عضو مفعّل", "مفيش نسخة احتياطية — الحساب مش مفعّل")
            return Result.success()
        }
        // النسخة الاحتياطية بتطلع من الجهاز: تليفون مساعد بيرفع العيادة على درايف
        // بتاعه = تسريب. الدكتور بس هو اللي بينسخ.
        if (!MembershipGate.isAdmin(uid)) {
            diag.record("BACKUP", "الحساب مش المدير", "مفيش نسخة احتياطية — النسخ من تليفون الدكتور بس")
            return Result.success()
        }

        // **توكن صالح، وإلا تجديد هادي، وإلا السبب الحقيقي.**
        if (DriveAuth.ensure(applicationContext) == null) {
            val why = when (DriveAuth.state(applicationContext)) {
                DriveAuth.State.EXPIRED -> "صلاحية درايف انتهت — بتتجدد لما التطبيق يتفتح"
                DriveAuth.State.BLOCKED -> "درايف مش متاح في النسخة دي — إعداد جوجل ناقص"
                else -> "درايف مش متوصل"
            }
            diag.record("BACKUP", why, "مفيش نسخة احتياطية — النسخ التلقائي بيستنى الربط")
            NotifyGate.once(
                applicationContext, DriveAuth.KEY_DRIVE, DriveAuth.DRIVE_GAP_MS,
                "النسخة الاحتياطية مش بتترفع",
                why,
                "settings"
            )
            return Result.success()
        }

        // كل حاجة أندرويد بتتبني هنا وبتتحقن في `BackupRun`: السياق، التفضيلات،
        // معلومات البناء. العقل في `core/` مابيشوفش `Context` ولا `BuildConfig`.
        val store = PrefsStore(applicationContext, BackupSyncState.PREFS_NAME)
        val env = BackupRun.Env(
            appVersion = BuildConfig.VERSION_NAME,
            projectId = BuildConfig.FB_PROJECT_ID,
            clinicId = BuildConfig.CLINIC_PATH
        )
        val refresher = BackupRun.TokenRefresher {
            DriveAuth.invalidate(applicationContext)
            DriveAuth.renew(applicationContext)
        }
        if (!Cloud.configured) {
            diag.record("BACKUP", "السحابة مش متظبطة", "مفيش نسخة احتياطية — مفاتيح السحابة مش في البناء")
            return Result.success()
        }
        val run = BackupRun.once(
            db = Cloud.db(),
            store = store,
            cacheDir = applicationContext.cacheDir,
            env = env,
            tokens = DriveAuth(applicationContext),
            refresher = refresher,
            uid = uid
        )
        return when (run) {
            is BackupRun.Outcome.Ok -> {
                // **ممنوع اسم الملف في السطر ده:** الاسم فيه الساعة 24 واللي بيتعرض
                // للدكتور لازم يكون بنفس دالة الوقت بتاعة التطبيق.
                val whenText = Fmt.stamp(run.file.modifiedTime)
                    .ifBlank { Fmt.dateTime(java.time.Instant.now()) }
                diag.record(
                    "BACKUP", "تم",
                    "نسخة احتياطية متحققة: $whenText (${run.file.size} بايت · ${run.manifest.totalDocs} سجل)"
                )
                // علامة الفحص الدوري: «آخر نجاح» مش «آخر محاولة».
                HealthState.backupOk(applicationContext)
                // نجحت: أول فشل بعدها يبلّغ من جديد بدل ما يفضل صامت لآخر اليوم.
                NotifyGate.clear(applicationContext, DriveAuth.KEY_DRIVE)
                Result.success()
            }
            is BackupRun.Outcome.Err -> {
                diag.record("BACKUP", run.cause, "مفيش نسخة احتياطية — الباكب بيحاول تاني")
                NotifyGate.once(
                    applicationContext, DriveAuth.KEY_DRIVE, DriveAuth.DRIVE_GAP_MS,
                    "النسخة الاحتياطية مش بتترفع",
                    run.cause,
                    "settings"
                )
                if (run.retry) Result.retry() else Result.success()
            }
        }
    }
}

/** الجدولة: كل 12 ساعة، بشبكة، ومش بتتكرر مرتين. */
object BackupSchedule {

    const val NAME = "clinic-backup-12h"

    fun ensure(ctx: Context) {
        // النسخة التجريبية مالهاش درايف حقيقي، ونسخة القراءة فقط مابترفعش حاجة.
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        val req = PeriodicWorkRequestBuilder<BackupWorker>(12, TimeUnit.HOURS)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        WorkManager.getInstance(ctx)
            .enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    /** الخروج بيلغي الباكب: مفيش حساب مفيش رفع لبيانات عيادة. */
    fun cancel(ctx: Context) {
        // نفس حارس SyncSchedule.cancel — راجع التعليق هناك.
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        WorkManager.getInstance(ctx).cancelUniqueWork(NAME)
    }
}

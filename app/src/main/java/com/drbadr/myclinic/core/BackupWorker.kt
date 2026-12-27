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
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.suspendCancellableCoroutine
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/**
 * النسخة الاحتياطية كل 12 ساعة: يبني نفس الحمولة اللي الصفحة بتقراها،
 * يرفعها على درايف في فولدر «Clinic App Backups»، ويحتفظ بآخر 15.
 *
 * القاعدة: مفيش توكن يعني مفيش رفع. الباكب مابيدّعيش إنه اشتغل —
 * بيسجّل السبب ويرجع retry، وWorkManager بيحاول تاني بفاصل متزايد.
 */
class BackupWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        // نسخة القراءة فقط: الباكب بيرفع على درايف، وده كتابة برضه.
        if (BuildConfig.READ_ONLY) return Result.success()
        val diag = Diag
        val repo: ClinicRepo = when {
            BuildConfig.DEMO_MODE -> DemoRepo(canBrowsePatients = true)
            else -> {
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
                // النسخة الاحتياطية بتطلع من الجهاز: تليفون مساعد بيرفع العيادة
                // على درايف بتاعه = تسريب. الدكتور بس هو اللي بينسخ.
                if (!MembershipGate.isAdmin(uid)) {
                    diag.record("BACKUP", "الحساب مش المدير", "مفيش نسخة احتياطية — النسخ من تليفون الدكتور بس")
                    return Result.success()
                }
                val fs = FirestoreRepo(uid, canBrowsePatients = true)
                val loaded = suspendCancellableCoroutine { cont ->
                    fs.loadAll { ok, _ -> if (cont.isActive) cont.resume(ok) }
                }
                if (!loaded) {
                    diag.record("BACKUP", "قراية السحابة فشلت", "مفيش نسخة احتياطية — الباكب بيحاول تاني")
                    return Result.retry()
                }
                fs
            }
        }

        val tokens = DriveAuth(applicationContext)
        if (tokens.accessToken() == null) {
            // مش متوصل، أو الصلاحية انتهت. مفيش رفع ومفيش ادعاء.
            val why = if (DriveAuth.expired(applicationContext))
                "صلاحية Drive انتهت" else "درايف مش متوصل"
            diag.record("BACKUP", why, "مفيش نسخة احتياطية — الباكب بيحاول تاني بعد الربط")
            return Result.retry()
        }

        val now = ZonedDateTime.now(ZoneId.of("Africa/Cairo"))
        val stamp = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm"))
        val json = BackupPayload.build(repo, now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
        return when (val r = DriveBackup(tokens, applicationContext).backupNow(json, "clinic-backup-$stamp.json")) {
            is DriveBackup.Result.Ok<BackupFile> -> {
                diag.record("BACKUP", "تم", "نسخة احتياطية: ${r.value.name} (${r.value.size} بايت)")
                Result.success()
            }
            is DriveBackup.Result.Err -> {
                diag.record("BACKUP", r.cause, "مفيش نسخة احتياطية — الباكب بيحاول تاني")
                Result.retry()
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

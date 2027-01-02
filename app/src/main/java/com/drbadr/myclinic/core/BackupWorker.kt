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
                val fs = FirestoreRepo(uid, canBrowsePatients = true, canSeeMoney = true)
                // **قراية كاملة بالقصد** (`loadFull` مش `loadAll`): الفتح العادي بقى
                // بيقرا الشهر الحالي، ونسخة احتياطية من شهر واحد بتمسح تاريخ العيادة
                // عند الاسترجاع — الاسترجاع بيمسح كل مجموعة النسخة فيها. نسخة ناقصة
                // في صمت أسوأ من مفيش نسخة.
                val loaded = suspendCancellableCoroutine { cont ->
                    fs.loadFullFromServer { ok, _ -> if (cont.isActive) cont.resume(ok) }
                }
                if (!loaded) {
                    diag.record("BACKUP", "قراية السحابة فشلت", "مفيش نسخة احتياطية — الباكب بيحاول تاني")
                    // النسخة نفسها مش بتتعمل: الدكتور لازم يعرف إن آخر نسخة عنده قديمة.
                    NotifyGate.once(
                        applicationContext, DriveAuth.KEY_DRIVE, DriveAuth.DRIVE_GAP_MS,
                        "النسخة الاحتياطية مش بتتعمل",
                        "قراية السحابة فشلت — مفيش نسخة جديدة على درايف",
                        "settings"
                    )
                    return Result.retry()
                }
                // **الاستورات ودفعاتها مش جزء من `loadAll`** — بتتقري عند فتح شاشة
                // المستلزمات بس (`loadStores`)، وتوفيرًا لحصة فايربيز. والنسخة بتحمل
                // المجموعتين دول، والاسترجاع عند الصفحة بيمسح أي مجموعة النسخة فاضية
                // منها — فنسخة من غير السطر ده كانت بتمسح استورات العيادة ودفعاتها.
                // فشل القراية مايوقفش النسخة: اللي اتقري بيتنسخ، والسبب بيتسجل.
                val storesLoaded = suspendCancellableCoroutine { cont ->
                    fs.loadStores { ok -> if (cont.isActive) cont.resume(ok) }
                }
                if (!storesLoaded) {
                    diag.record("BACKUP", "قراية الاستورات فشلت", "النسخة اتعملت من غير استورات")
                }
                fs
            }
        }

        val tokens = DriveAuth(applicationContext)
        // **توكن صالح، وإلا تجديد هادي، وإلا السبب الحقيقي.**
        // `ensure` بتسأل جوجل لو اللي متخزن منتهي — قبل كده `renew` كانت بترجّع
        // «تم» على توكن منتهي من غير ما تطلب حاجة، فالباكب كان بيقول «درايف مش
        // متوصل» كل ١٢ ساعة والنسخة مابتتعملش خالص.
        if (DriveAuth.ensure(applicationContext) == null) {
            // مفيش ربط، أو التجديد محتاج شاشة، أو جوجل رافضة إعداد التطبيق.
            // مفيش رفع ومفيش ادعاء — وبرضه مفيش retry: مفيش حاجة هتتغير
            // غير لما حد يفتح التطبيق، والـretry كان بيملا السجل بنفس السطر.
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

        val now = ZonedDateTime.now(ZoneId.of("Africa/Cairo"))
        val stamp = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm"))
        val json = BackupPayload.build(repo, now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))

        val drive = DriveBackup(tokens, applicationContext)

        // ---------- حارس «عدد المستندات مايقلّش» (قرار الدكتور ١/١) ----------
        //
        // **للمجموعات الخمسة اللي الحذف الناعم شغال عليها بس.** الباقي لسه بيتحذف
        // نهائي، فعدده بيقل بشكل مشروع والحارس عليهم كان هيوقف النسخ.
        //
        // المقارنة **بعدد السيرفر** (تجميع رخيص) مش بعدد المرآة: الحذف الناعم
        // بيسيب المستند موجود، فعدد السيرفر مايقلّش أبدًا — أي نقص معناه مستند
        // ضاع فعلًا، والنسخة دي مش أساس يتسترجع منه.
        val softColls = listOf("bookings", "payments", "patients", "discounts", "followups")
        val srvCounts = linkedMapOf<String, Int>()
        val fsRepo = repo as? FirestoreRepo
        softColls.forEach { c -> fsRepo?.serverCount(c)?.let { srvCounts[c] = it } }
        val previous = runCatching { drive.newestDescription() }.getOrNull()
        val prevSrv = parseSrvCounts(previous)
        val dropped = droppedCounts(prevSrv, srvCounts)
        if (dropped.isNotEmpty()) {
            // مفيش نسخة، والسبب بيتسجل — نسخة ناقصة بتمسح تاريخ عند الاسترجاع.
            diag.record(
                "BACKUP",
                "العدد قلّ: " + dropped.entries.joinToString(",") { "${it.key} ${it.value.first}<${it.value.second}" },
                "النسخة الاحتياطية اتأجلت — عدد المستندات قلّ عن النسخة السابقة"
            )
            NotifyGate.once(
                applicationContext, DriveAuth.KEY_DRIVE, DriveAuth.DRIVE_GAP_MS,
                "النسخة الاحتياطية اتأجلت",
                "عدد المستندات قلّ عن النسخة السابقة — مش هنسخ نسخة ناقصة",
                "settings"
            )
            return Result.retry()
        }

        val perColl = runCatching {
            mapOf(
                "patients" to repo.patients().size,
                "bookings" to repo.bookings().size,
                "payments" to repo.payments().size,
                "visits" to repo.visits().size,
                "followups" to repo.followUps().size,
                "discounts" to repo.discounts().size
            )
        }.getOrDefault(emptyMap())

        return when (val r = upload(tokens, json, "clinic-backup-$stamp.json", perColl, srvCounts)) {

            is DriveBackup.Result.Ok<BackupFile> -> {
                // **ممنوع اسم الملف في السطر ده.** الاسم فيه الساعة 24
                // («clinic-backup-2026-12-29-1842.json») وده سطر بيتعرض للدكتور في
                // «سجل الأخطاء» زي ما هو — فالتطبيق اللي كله بيقول «6:42 م» كان
                // بيقول «1842» في المكان اللي بيدوّر فيه على سبب عطل.
                // السطر بيقول الوقت بنفس دالة التطبيق (`Fmt.stamp`، 12 ساعة بص/م) —
                // نفس اللي قايمة الاسترجاع بتعرض بيه النسخة. والاسم نفسه مابتلمسش:
                // الاسترجاع بيتعرف على الملف بالـ`id` مش بالاسم.
                val whenText = Fmt.stamp(r.value.modifiedTime)
                    .ifBlank { Fmt.dateTime(java.time.Instant.now()) }
                diag.record("BACKUP", "تم", "نسخة احتياطية: $whenText (${r.value.size} بايت)")
                // علامة الفحص الدوري: «آخر نجاح» مش «آخر محاولة». من غيرها الفحص
                // مايعرفش يفرّق بين باكب بيفشل (وبيقول) وباكب مابقاش بيتشغّل أصلاً.
                HealthState.backupOk(applicationContext)
                // نجحت: أول فشل بعدها يبلّغ من جديد بدل ما يفضل صامت لآخر اليوم.
                NotifyGate.clear(applicationContext, DriveAuth.KEY_DRIVE)
                Result.success()
            }
            is DriveBackup.Result.Err -> {
                diag.record("BACKUP", r.cause, "مفيش نسخة احتياطية — الباكب بيحاول تاني")
                NotifyGate.once(
                    applicationContext, DriveAuth.KEY_DRIVE, DriveAuth.DRIVE_GAP_MS,
                    "النسخة الاحتياطية مش بتترفع",
                    r.cause,
                    "settings"
                )
                Result.retry()
            }
        }
    }
    /**
     * يرفع النسخة، ولو جوجل رفضت التوكن (401) بيجيب توكن جديد ويحاول **مرة واحدة**.
     *
     * ليه: التوكن ممكن يكون مرفوض قبل الـ٥٥ دقيقة — جوجل بتلغيه لو الباسورد اتغيّر
     * أو الموافقة اتسحبت من جهاز تاني. قبل كده ده كان بيطلع «الرفع فشل» ومحاولة
     * تانية بنفس التوكن المرفوض، يعني فشل مستمر لحد ضغطة يد الدكتور.
     * السياسة نفسها (`مرة واحدة، وبتوكن جديد`) في [DriveTokenLife].
     */
    private suspend fun upload(
        tokens: DriveAuth,
        json: String,
        name: String,
        perCollection: Map<String, Int> = emptyMap(),
        serverCounts: Map<String, Int> = emptyMap()
    ): DriveBackup.Result<BackupFile> {
        var tries = 0
        while (true) {
            val r = DriveBackup(tokens, applicationContext).backupNow(json, name, perCollection, serverCounts)
            if (r !is DriveBackup.Result.Err || !DriveTokenLife.retryAfterAuthFailure(r.authFailed, tries)) {
                return r
            }
            tries++
            // التوكن نفسه هو المرفوض: نشيله ونجيب واحد جديد، والموافقة بتفضل.
            DriveAuth.invalidate(applicationContext)
            if (!DriveAuth.renew(applicationContext)) return r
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

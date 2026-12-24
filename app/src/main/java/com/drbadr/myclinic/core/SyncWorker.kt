package com.drbadr.myclinic.core

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.MainActivity
import com.drbadr.myclinic.R
import com.google.firebase.firestore.Query
import java.time.Instant
import java.util.concurrent.TimeUnit

/**
 * المزامنة في الخلفية — «التطبيق حي حتى وهو مقفول» (كلامه، 24/12 04:46).
 *
 * القواعد، وكلها من كلامه هو:
 *  - **مفيش تحميل كامل.** كل مجموعة بتتقرأ **بالجديد بس**: مستندات `updatedAt` أحدث من
 *    آخر مزامنة محفوظة للمجموعة دي. تحميل تسع مجموعات كل ربع ساعة كان هيحرق حصة القراءة
 *    اليومية، وده اللي طلب صراحة إنه مايتكررش.
 *  - **آخر مزامنة مابيتقدمش لو الجولة فشلت.** جولة فاشلة بتقدّم العلامة = سجلات بتضيع
 *    بصمت، وده أسوأ من إشعار متأخر.
 *  - **مابيشتغلش والتطبيق مفتوح** — الشاشة بتقرأ بنفسها، ومفيش داعي لقراءة تانية.
 *  - **ساكت لو مفيش جديد**، ولما يبقى فيه جديد بيقول إيه اللي حصل: «حجز جديد من الصفحة»
 *    أو «دفعة اتسجلت» — مش «تحديث في العيادة».
 *  - **مفيش اسم مريض ولا مبلغ** في أي نص إشعار، زي مسار FCM بالظبط.
 *
 * التكلفة: كل جولة = استعلام واحد لكل مجموعة (9 استعلامات). المجموعة اللي ملهاش جديد
 * بتتحسب قراءة واحدة. يعني الأرضية حوالي 9 قراءات كل ربع ساعة ≈ 860 قراءة في اليوم،
 * plus مستند لكل جديد. ده أقل من 2% من حصة اليوم المجانية.
 */
class SyncWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    companion object {
        /** المجموعات اللي بنتابعها — نفس مجموعات الصفحة. */
        val COLLECTIONS = listOf(
            "bookings", "payments", "patients", "visits", "expenses",
            "supplies", "followups", "discounts", "prescriptions"
        )
        private const val PREFS = "sync"
        private const val KEY = "last:"

        // العلامة مختومة بـ uid: علامات حساب ممنوع تحكم على حساب تاني.
        private fun key(uid: String, collection: String) = KEY + uid + ":" + collection

        fun lastSync(ctx: Context, uid: String, collection: String): String? =
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key(uid, collection), null)

        fun setLastSync(ctx: Context, uid: String, collection: String, at: String) {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(key(uid, collection), at).apply()
        }

        /** كل العلامات بتتصفّر لما الحساب يتغيّر — حساب تاني مالوش علامات حساب قبله. */
        fun clear(ctx: Context) {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        }
    }

    override suspend fun doWork(): Result {
        // نسخة القراءة فقط مالهاش مزامنة: الفحص الدوري ده قراءات على حسابه، ومالوش لازمة
        // في بناء بيقرا بس.
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return Result.success()
        if (!Cloud.configured) return Result.success()
        Cloud.init(applicationContext)
        // مفيش جلسة = مفيش قراءة. العملية بتترجع تاني لما يفتح التطبيق ويسجل دخول.
        val signedIn = AuthGate.current() as? CloudAuth.SignedIn ?: return Result.retry()
        // التطبيق مفتوح: الشاشة بتقرأ بنفسها، ومفيش قراءة تانية من غير داعي.
        if (Foreground.active) return Result.success()

        val clinic = Cloud.db().document(Cloud.CLINIC_PATH)
        val runAt = Instant.now().toString()
        var failed: String? = null
        val found = mutableMapOf<String, Int>()

        for (name in COLLECTIONS) {
            val since = lastSync(applicationContext, signedIn.uid, name) ?: continue   // أول جولة: بتثبت العلامة بس
            val snap = try {
                clinic.collection(name)
                    .whereGreaterThan("updatedAt", since)
                    .orderBy("updatedAt", Query.Direction.ASCENDING)
                    .limit(50)
                    .get()
                    .await()
            } catch (e: Exception) {
                failed = "$name: ${e.message}"
                break
            }
            if (snap.size() > 0) found[name] = snap.size()
        }

        if (failed != null) {
            // ممنوع نقدّم العلامة. الجولة الجاية بتحاول من نفس النقطة.
            Diagnostics().record("SYNC", "مزامنة فشلت", failed)
            return Result.retry()
        }

        // العلامة بتتقدم **بعد** ما كل الاستعلامات نجحت، مش قبلها.
        for (name in COLLECTIONS) setLastSync(applicationContext, signedIn.uid, name, runAt)

        if (found.isEmpty()) return Result.success()   // مفيش جديد: مفيش إشعار

        post(found)
        return Result.success()
    }

    /**
     * نص الإشعار: نوع الحدث بس — مفيش اسم مريض ولا مبلغ.
     * النص كله بيتولد هنا، والشاشة بتاخده جاهز: الباني مابيدخلش فيه أي حقل بيانات.
     */
    private fun textFor(found: Map<String, Int>): Pair<String, String> {
        val lines = mutableListOf<String>()
        found["bookings"]?.let { n ->
            lines.add(if (n == 1) "حجز جديد من الصفحة" else n.toString() + " حجوزات جديدة من الصفحة")
        }
        found["payments"]?.let { n ->
            lines.add(if (n == 1) "دفعة اتسجلت" else n.toString() + " دفعات اتسجلت")
        }
        val others = found.filterKeys { it != "bookings" && it != "payments" }.values.sum()
        if (others > 0) lines.add("تحديثات في ملفات العيادة")
        if (lines.isEmpty()) return "" to ""
        return "عيادة" to lines.joinToString(" · ")
    }

    private fun post(found: Map<String, Int>) {
        val (title, body) = textFor(found)
        if (title.isEmpty() || body.isEmpty()) return

        val ctx = applicationContext
        ensureChannel(ctx)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Diagnostics().record("SYNC", "مفيش إذن إشعارات", "الإشعار ماتعرضش")
            return
        }
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_tooth)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(open)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()
        NotificationManagerCompat.from(ctx).notify(9000, n)
    }

    private fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (mgr.getNotificationChannel(CHANNEL_ID) != null) return
        mgr.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "أحداث العيادة", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "حجز أو دفعة جديدة — من غير أي بيانات مريض" }
        )
    }
}

/** هل التطبيق في المقدمة؟ المزامنة مابتحصلش وهو مفتوح. */
object Foreground {
    @Volatile
    var active: Boolean = false
}

/**
 * جدولة المزامنة: كل 15 دقيقة، وده أقل فاصل بيسمح بيه أندرويد.
 *
 * المقايضة مكتوبة هنا بالكلام الصريح: «التطبيق حي وهو مقفول» معناها فحص دوري، وأندرويد
 * مابيسمحش بيه أسرع من كل ربع ساعة. كل جولة = 10 استعلامات (استعلام فاضي بيتحسب قراءة
 * واحدة)، يعني أقل حاجة حوالي 960 قراءة في اليوم لو الشغل شغال على طول. الجدولة بتتحط
 * بس لما يبقى فيه حساب مسجّل (MainActivity)، وبتتشال عند الخروج.
 */
object SyncSchedule {

    const val NAME = "clinic-sync-15m"

    fun ensure(ctx: Context) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        val req = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun cancel(ctx: Context) {
        WorkManager.getInstance(ctx).cancelUniqueWork(NAME)
    }
}

private const val CHANNEL_ID = "clinic-events"

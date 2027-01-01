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
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/**
 * الترحيل التلقائي من غير ما التطبيق يتفتح — صحوة **كل ساعة**.
 *
 * ليه موجودة: الترحيل كان بيتنادى من الشاشة بس (`AppState.rolloverNow`)، فالحجز اللي
 * فضل «محجوز» ومحدش علّمه مابيتحوّلش غير لما الدكتور يفتح التطبيق. لو مفتحش، القايمة
 * بتفضل على حجوزات إمبارح ويوم شغل بيضيع.
 *
 * **التكلفة:** جولة الترحيل بتقرا العيادة كلها (نفس `loadRepo` بتاع التذكيرات)، فالساعة
 * كلها كانت هتبقى 24 قراية كاملة في اليوم على كل جهاز — وده اللي حرق الحصة المجانية
 * قبل كده (23/12). عشان كده الجولة بتحرسها علامة محلية: أول ما اليوم يترحّل (أو يتأكد
 * إن مفيش حاجة فايتة) العلامة بتتكتب، وباقي ساعات اليوم مابتعملش أي قراية خالص.
 *
 * والقاعدة نفسها مش مكررة هنا: [ReminderSchedule.rolloverWith] هي اللي بترحّل، بنفس
 * `rolloverDue` و`applyRollover` و`RolloverNotify` اللي الشاشة بتستخدمهم — **الحجوزات
 * بس**، والمتابعات مابتترحلش (قراره 28/12).
 */
class RolloverWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        // نسخة القراءة فقط مالهاش كتابة أصلاً.
        if (BuildConfig.READ_ONLY) return Result.success()
        if (!Cloud.configured) return Result.success()
        val today = LocalDate.now().toString()
        // اترحّل النهاردة خلاص: مفيش شغل، ومفيش قراية.
        if (RolloverSchedule.doneToday(applicationContext, today)) return Result.success()
        val ok = ReminderSchedule.rolloverTick(applicationContext)
        if (ok) RolloverSchedule.markDone(applicationContext, today)
        // مش قادر يقرا (النت أو الجلسة): المحاولة الجاية بعد ربع ساعة بدل ما اليوم يعدي.
        return if (ok) Result.success() else Result.retry()
    }
}

object RolloverSchedule {

    const val NAME = "clinic-rollover-hourly"

    private const val PREFS = "clinic_rollover"
    private const val K_DONE = "done_on"

    fun ensure(ctx: Context) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        if (!Cloud.configured) return
        // بشرط الشبكة: الترحيل كتابة في السحابة، والجولة بلا نت بتفشل وتعيد على الفاضي.
        val req = PeriodicWorkRequestBuilder<RolloverWorker>(1, TimeUnit.HOURS)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        // KEEP زي `QueueWatch`: إعادة الجدولة مع كل فتحة كانت هتأجّل أول جولة كل مرة.
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun cancel(ctx: Context) {
        // نفس حارس `ReminderSchedule.cancel`: من غير WorkManager متظبط النداء بيرمي.
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        WorkManager.getInstance(ctx).cancelUniqueWork(NAME)
        prefs(ctx).edit().remove(K_DONE).apply()
    }

    /**
     * العلامة: اليوم ده اترحّل على الجهاز ده (أو اتأكد إن مفيش حاجة فايتة).
     *
     * محلية مش في السحابة بقصد: كل جهاز بيدفع التكلفة بتاعته، والعلامة بتوفر القراية
     * الكاملة اللي مالهاش لازمة — مش بتشيل مسؤولية عن جهاز تاني.
     */
    fun doneToday(ctx: Context, today: String): Boolean =
        prefs(ctx).getString(K_DONE, "") == today

    fun markDone(ctx: Context, today: String) {
        prefs(ctx).edit().putString(K_DONE, today).apply()
    }

    /**
     * الكتابة فشلت بعد ما العلامة اتكتبت: العلامة بتتشال، والجولة الجاية (كل ساعة)
     * بتحسب من جديد من السحابة.
     *
     * من غيرها الفشل (نت واقف وقت فتحة واحدة) كان بيقفل اليوم كله على الجهاز ده:
     * `rolloverNow` بتحسب الكتابة ناجحة وهي لسه مابعتتش، فتعلّم اليوم «اترحّل» —
     * والحجز يفضل على تاريخ إمبارح لحد بكرة.
     */
    fun clearDone(ctx: Context) {
        prefs(ctx).edit().remove(K_DONE).apply()
    }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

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
 * صحوة محلية كل ربع ساعة: تقول للدكتور إن فيه شغل لسه على التليفون، حتى والتطبيق مقفول
 * والنت واقف.
 *
 * ليه موجودة: كل الشغل الدوري التاني بشرط `NetworkType.CONNECTED` — الطابور نفسه
 * (`Outbox.schedule`)، والمزامنة كل ربع ساعة (`SyncSchedule`)، والتذكيرات اليومية
 * (`ReminderSchedule`). يعني بالظبط في الحالة اللي الدكتور محتاج يعرف فيها (سجّل
 * أوفلاين وقفل التطبيق والنت لسه واقف) مفيش حاجة بتشتغل خالص، و`checkStuck` مابيتنادىش
 * غير لما يفتح التطبيق أو الشبكة ترجع.
 *
 * **مابتعملش حاجة غير الإشعار.** مفيش محاولة رفع — `OutboxWorker` فاضل بشرط الشبكة
 * زي ما هو — ومفيش قراية من السحابة، والطابور نفسه مابيتلمسش. صحوة بتقرا تفضيلات
 * محلية وتقرر. الإشعار نفسه هو نفسه: `Outbox.checkStuck` بنصّه، بحد الـ١٥ دقيقة،
 * ومرة في الساعة، وللمدير بس.
 */
class QueueWatchWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        // نسخة القراءة فقط مالهاش طابور أصلاً.
        if (BuildConfig.READ_ONLY) return Result.success()
        Outbox.checkStuck(applicationContext)
        return Result.success()
    }
}

object QueueWatch {

    const val NAME = "clinic-queue-watch-15m"

    /**
     * بيسجّل الصحوة **من غير** `setConstraints`. ده الفرق الوحيد بينها وبين أي شغل
     * تاني في التطبيق، وهو سبب وجودها: الشغل التاني مابيشتغلش والشبكة مقطوعة.
     */
    fun ensure(ctx: Context) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        val req = PeriodicWorkRequestBuilder<QueueWatchWorker>(15, TimeUnit.MINUTES)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun cancel(ctx: Context) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        WorkManager.getInstance(ctx).cancelUniqueWork(NAME)
    }
}

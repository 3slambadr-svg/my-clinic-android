package com.drbadr.myclinic.core

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.drbadr.myclinic.BuildConfig

/**
 * الجولة اللي كل ساعة: «فيه نسخة أحدث؟» — والتطبيق مقفول.
 *
 * الشغل كله في [UpdateWatch.checkOnce]؛ الملف ده غلاف رفيع عشان Worker مايبقاش فيه
 * منطق (نفس تقسيم [HealthWorker] و[RolloverWorker]).
 *
 * **`Result.success()` دايمًا، حتى لو الشبكة وقعت:** الجولة الجاية بعد ساعة، و
 * `retry` هنا معناه طابور إعادات على نت واقع — و`AppUpdateCheck.fetch` أصلاً
 * مابيرميش استثناء (أي فشل = `null`).
 */
class UpdateWatchWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return Result.success()
        runCatching { UpdateWatch.checkOnce(applicationContext) }
        return Result.success()
    }
}

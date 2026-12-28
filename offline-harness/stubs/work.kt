package androidx.work

import android.content.Context

enum class NetworkType { CONNECTED, NOT_REQUIRED }
enum class BackoffPolicy { EXPONENTIAL, LINEAR }
enum class ExistingWorkPolicy { KEEP, REPLACE, APPEND, APPEND_OR_REPLACE }

class Constraints(val networkType: NetworkType = NetworkType.NOT_REQUIRED) {
    class Builder {
        private var t: NetworkType = NetworkType.NOT_REQUIRED
        fun setRequiredNetworkType(t: NetworkType): Builder { this.t = t; return this }
        fun build() = Constraints(t)
    }
}

class WorkerParameters

abstract class CoroutineWorker(val appContext: Context, val params: WorkerParameters) {
    val applicationContext: Context get() = appContext
    abstract suspend fun doWork(): Result
    class Result private constructor(val wantsRetry: Boolean) {
        companion object {
            fun success() = Result(false)
            fun retry() = Result(true)
        }
    }
}

/**
 * الطلب بيشيل اسم العامل وشرط الشبكة، مش الاسم بس.
 *
 * قبل كده الستب كان بيرمي الاتنين، فأي فحص لـ«الطابور بيتطلب يتبعت لما الشبكة ترجع»
 * ماكانش يقدر يقول حاجة: الاسم بيبان، والشرط — وهو اللي بيفرق — كان بيضيع.
 */
class OneTimeWorkRequest(val network: NetworkType = NetworkType.NOT_REQUIRED, val delayMs: Long = 0)
class OneTimeWorkRequestBuilder<T : CoroutineWorker> {
    private var c = Constraints()
    // `setInitialDelay` كانت ناقصة هنا، والستب كان بيرمي الميعاد. والفرق مش شكلي:
    // القفل على الحصة بيحجز **طلب واحد** بميعاد فك القفل، فأي فحص عن «مفيش محاولة
    // قبل الميعاد» كان بيتحوّل لفحص عن وجود الطلب بس. بقت بتتسجّل زي الشرط.
    private var delayMs: Long = 0
    fun setConstraints(c: Constraints): OneTimeWorkRequestBuilder<T> { this.c = c; return this }
    fun setBackoffCriteria(p: BackoffPolicy, d: Long, u: java.util.concurrent.TimeUnit) = this
    fun setInitialDelay(d: Long, u: java.util.concurrent.TimeUnit): OneTimeWorkRequestBuilder<T> {
        delayMs = when (u) {
            java.util.concurrent.TimeUnit.MINUTES -> d * 60_000
            java.util.concurrent.TimeUnit.HOURS -> d * 3_600_000
            java.util.concurrent.TimeUnit.SECONDS -> d * 1_000
            else -> d
        }
        return this
    }
    fun build() = OneTimeWorkRequest(c.networkType, delayMs)
}

enum class ExistingPeriodicWorkPolicy { KEEP, REPLACE, UPDATE }

class PeriodicWorkRequest(
    val network: NetworkType = NetworkType.NOT_REQUIRED,
    val repeatMinutes: Long = 0
)
class PeriodicWorkRequestBuilder<T : CoroutineWorker>(repeat: Long, unit: java.util.concurrent.TimeUnit) {
    private var c = Constraints()
    private val minutes = when (unit) { java.util.concurrent.TimeUnit.MINUTES -> repeat; java.util.concurrent.TimeUnit.HOURS -> repeat * 60; else -> repeat }
    fun setConstraints(c: Constraints): PeriodicWorkRequestBuilder<T> { this.c = c; return this }
    fun setBackoffCriteria(p: BackoffPolicy, d: Long, u: java.util.concurrent.TimeUnit) = this
    fun setInitialDelay(d: Long, u: java.util.concurrent.TimeUnit) = this
    fun build() = PeriodicWorkRequest(c.networkType, minutes)
}

class WorkManager {
    val enqueued = mutableListOf<String>()
    /** ميعاد كل طلب محجوز، منفصل عن سطر `enqueued` عشان الفحوصات القديمة ماتتكسرش. */
    val delays = mutableListOf<String>()
    fun enqueueUniqueWork(name: String, policy: ExistingWorkPolicy, req: OneTimeWorkRequest): Any {
        enqueued.add("$name/$policy/${req.network}")
        delays.add("$name=${req.delayMs}")
        return Any()
    }
    val periodic = mutableListOf<String>()
    fun enqueueUniquePeriodicWork(name: String, policy: ExistingPeriodicWorkPolicy, req: PeriodicWorkRequest): Any {
        periodic.add("$name/$policy/${req.network}/${req.repeatMinutes}m"); return Any()
    }
    fun cancelUniqueWork(name: String) { periodic.add("cancel:$name") }
    companion object {
        private val I = WorkManager()
        fun getInstance(c: Context): WorkManager = I
    }
}

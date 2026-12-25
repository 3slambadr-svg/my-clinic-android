package androidx.work

import android.content.Context

enum class NetworkType { CONNECTED, NOT_REQUIRED }
enum class BackoffPolicy { EXPONENTIAL, LINEAR }
enum class ExistingWorkPolicy { KEEP, REPLACE, APPEND, APPEND_OR_REPLACE }

class Constraints {
    class Builder {
        fun setRequiredNetworkType(t: NetworkType) = this
        fun build() = Constraints()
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

class OneTimeWorkRequest
class OneTimeWorkRequestBuilder<T : CoroutineWorker> {
    fun setConstraints(c: Constraints) = this
    fun setBackoffCriteria(p: BackoffPolicy, d: Long, u: java.util.concurrent.TimeUnit) = this
    fun build() = OneTimeWorkRequest()
}

enum class ExistingPeriodicWorkPolicy { KEEP, REPLACE, UPDATE }

class PeriodicWorkRequest
class PeriodicWorkRequestBuilder<T : CoroutineWorker>(repeat: Long, unit: java.util.concurrent.TimeUnit) {
    fun setConstraints(c: Constraints) = this
    fun setBackoffCriteria(p: BackoffPolicy, d: Long, u: java.util.concurrent.TimeUnit) = this
    fun setInitialDelay(d: Long, u: java.util.concurrent.TimeUnit) = this
    fun build() = PeriodicWorkRequest()
}

class WorkManager {
    val enqueued = mutableListOf<String>()
    fun enqueueUniqueWork(name: String, policy: ExistingWorkPolicy, req: OneTimeWorkRequest): Any {
        enqueued.add("$name/$policy"); return Any()
    }
    val periodic = mutableListOf<String>()
    fun enqueueUniquePeriodicWork(name: String, policy: ExistingPeriodicWorkPolicy, req: PeriodicWorkRequest): Any {
        periodic.add("$name/$policy"); return Any()
    }
    fun cancelUniqueWork(name: String) { periodic.add("cancel:$name") }
    companion object {
        private val I = WorkManager()
        fun getInstance(c: Context): WorkManager = I
    }
}

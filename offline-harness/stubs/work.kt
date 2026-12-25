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

class WorkManager {
    val enqueued = mutableListOf<String>()
    fun enqueueUniqueWork(name: String, policy: ExistingWorkPolicy, req: OneTimeWorkRequest): Any {
        enqueued.add("$name/$policy"); return Any()
    }
    companion object {
        private val I = WorkManager()
        fun getInstance(c: Context): WorkManager = I
    }
}

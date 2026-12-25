package com.drbadr.myclinic.core

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * طابور الكتابات الدائم.
 *
 * كل كتابة ما اتأكدتش من السحابة بتتخزن هنا على الجهاز، وبتتعاد لما النت يرجع،
 * حتى لو التطبيق اتقفل أو الموبايل اتقفل. الطابور **مختوم بـ uid**: كتابة اتحفظت
 * لحساب ممنوع تتبعت لحساب تاني، و`Identity.reset()` بيمسحه.
 *
 * مفيش أي قراءة من السحابة هنا — الطابور بيبعت بس.
 */
object Outbox {

    private const val PREFS = "outbox"
    private const val KEY = "queue"
    private const val WORK = "outbox"

    private var ctx: Context? = null

    fun init(context: Context) {
        ctx = context.applicationContext
    }

    private fun prefs(): android.content.SharedPreferences? =
        ctx?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** بيضيف كتابة، وبيشيل أي نسخة قديمة لنفس السجل — سجل واحد في الطابور لكل مستند. */
    @Synchronized
    fun enqueue(collection: String, id: String, fields: Map<String, Any?>, uid: String) {
        // نسخة القراءة فقط: مفيش طابور ومفيش إرسال، حتى لو حد نادى هنا.
        if (BuildConfig.READ_ONLY) return
        val p = prefs() ?: return
        val old = JSONArray(p.getString(KEY, "[]"))
        val out = JSONArray()
        for (i in 0 until old.length()) {
            val o = old.optJSONObject(i) ?: continue
            if (o.optString("collection") == collection && o.optString("id") == id) continue
            out.put(o)
        }
        val obj = JSONObject()
        obj.put("collection", collection)
        obj.put("id", id)
        obj.put("uid", uid)
        obj.put("fields", JSONObject(fields.filterValues { it != null } as Map<*, *>))
        out.put(obj)
        p.edit().putString(KEY, out.toString()).apply()
    }

    @Synchronized
    fun remove(collection: String, id: String) {
        val p = prefs() ?: return
        val old = JSONArray(p.getString(KEY, "[]"))
        val out = JSONArray()
        for (i in 0 until old.length()) {
            val o = old.optJSONObject(i) ?: continue
            if (o.optString("collection") == collection && o.optString("id") == id) continue
            out.put(o)
        }
        p.edit().putString(KEY, out.toString()).apply()
    }

    @Synchronized
    fun all(): List<JSONObject> {
        val p = prefs() ?: return emptyList()
        val arr = JSONArray(p.getString(KEY, "[]"))
        val out = mutableListOf<JSONObject>()
        for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { out.add(it) }
        return out
    }

    fun size(): Int = all().size

    @Synchronized
    fun clear() {
        prefs()?.edit()?.remove(KEY)?.apply()
    }

    /** بيطلب من النظام محاولة إرسال الطابور لما يبقى فيه نت. */
    fun schedule() {
        if (BuildConfig.READ_ONLY) return
        val c = ctx ?: return
        val req = OneTimeWorkRequestBuilder<OutboxWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(c).enqueueUniqueWork(WORK, ExistingWorkPolicy.KEEP, req)
    }
}

/** بيفرّغ الطابور على السحابة. اللي بيفشل بيفضل في الطابور — مفيش ضياع. */
class OutboxWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        // في نسخة القراءة فقط الشغل ده مالوش وجود: مفيش كتابة تتبعت.
        if (BuildConfig.READ_ONLY) return Result.success()
        if (!Cloud.configured) return Result.success()
        val uid = try {
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        } catch (e: Exception) {
            null
        }
        if (uid == null) return Result.retry()

        var failed = 0
        for (item in Outbox.all()) {
            val collection = item.optString("collection")
            val id = item.optString("id")
            if (collection.isBlank() || id.isBlank()) {
                Outbox.remove(collection, id)
                continue
            }
            // سجل اتحفظ لحساب تاني: ممنوع يتبعت دلوقتي.
            if (item.optString("uid") != uid) continue
            val fields = item.optJSONObject("fields") ?: JSONObject()
            val map = mutableMapOf<String, Any?>()
            for (k in fields.keys()) map[k] = fields.get(k)
            try {
                Cloud.db().document(Cloud.CLINIC_PATH).collection(collection).document(id)
                    .set(map, SetOptions.merge()).await()
                Outbox.remove(collection, id)
            } catch (e: Exception) {
                failed++
            }
        }
        return if (failed > 0) Result.retry() else Result.success()
    }
}

/** بيستنى مهمة Firebase ويرجع نتيجتها، أو يرمي الاستثناء. */
internal suspend fun <T> com.google.android.gms.tasks.Task<T>.await(): T =
    suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resumeWithException(it) }
    }

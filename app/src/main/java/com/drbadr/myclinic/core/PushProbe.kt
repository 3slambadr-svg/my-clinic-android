package com.drbadr.myclinic.core

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.atomic.AtomicInteger

/**
 * «جرّب إشعار حقيقي»: أقصر طريق يثبت إن التنبيه بيوصل للتليفون ده والتطبيق مقفول.
 *
 * ## ليه مش مجرد «آخر إشعار وصل»
 *
 * [NotifyHealth] بيقول آخر push وصل، لكن ده مش اختبار: ممكن يكون وصل قبل أسبوع،
 * وممكن يكون وصله وهو التطبيق مفتوح (يعني من غير ما يعدّي على FCM). الدكتور سأل
 * «شغال ولا لأ» على تليفونه هو، والإجابة محتاجة تجربة بتوقيت معروف.
 *
 * ## التسلسل (عقد الـWorker المنشور)
 *
 * 1. التطبيق بيولّد `probeId` عشوائي.
 * 2. `POST /test-push` بهيدر `Authorization: Bearer <ID token>` وجسم `{"probeId": …}`.
 *    الـWorker بيرد `200 {"ok":true,"sent":N,…}` أو `400`/`401`/`403`/`502`.
 * 3. الـWorker بيكتب `clinics/main2/pushProbes/{probeId}` فيه `at` و`delivered:false` و`uid`.
 * 4. الرسالة توصل بـ`data.kind == "test"` و`data.probeId`.
 * 5. التطبيق بيكتب `delivered = true` على نفس المستند ([noteDelivered]).
 * 6. الشاشة بتقول «وصل» **بس** لما `delivered == true` لنفس المعرّف. أي حالة تانية
 *    «مش متأكد» — مش «وصل» ولا «واقف».
 */
object PushProbe {

    internal const val URL_TEST = "https://clinic-push.3slambadr.workers.dev/test-push"
    private const val COLLECTION = "pushProbes"
    private const val PREFS = "clinic_push_probe"
    private const val K_ID = "id"
    private const val K_AT = "at"
    private const val K_DELIVERED = "delivered"
    private const val K_ERROR = "error"

    /** قد إيه نستنى قبل ما نقول «مش متأكد». الدكتور قال دقيقتين. */
    internal const val WAIT_MS = 120_000L

    private val seq = AtomicInteger(0)

    /** حالة الاختبار زي ما الشاشة بتعرضها. */
    sealed interface State {
        /** مفيش اختبار اتعمل. */
        object Idle : State

        /** اتعمل ومستنيين — [at] وقت البدء. */
        data class Waiting(val id: String, val at: Long) : State

        /** وصل، ومكتوب على السحابة. */
        data class Delivered(val id: String) : State

        /** عدّت المدة ومفيش تأكيد. **مش دليل إنه واقف** — دليل إننا مش عارفين. */
        data class Unsure(val id: String) : State
    }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** الحالة من غير شبكة — الشاشة بتقراها في كل رسم. */
    fun state(ctx: Context, now: Long = System.currentTimeMillis()): State {
        val p = prefs(ctx)
        val id = p.getString(K_ID, "").orEmpty()
        if (id.isBlank()) return State.Idle
        if (p.getBoolean(K_DELIVERED, false)) return State.Delivered(id)
        val at = p.getLong(K_AT, 0L)
        return if (now - at < WAIT_MS) State.Waiting(id, at) else State.Unsure(id)
    }

    /**
     * يبدأ اختبار. بيرجّع `null` لو الطلب نجح، أو سبب مقروء لو فشل.
     *
     * النص اللي بيرجع بيتقال للمستخدم بالحرف — مفيش «حصل خطأ» مبهم.
     */
    suspend fun start(ctx: Context): String? {
        if (!Cloud.isReady()) return "الإشعارات مش متظبطة على الجهاز ده"
        val user = FirebaseAuth.getInstance().currentUser ?: return "مفيش حساب داخل"
        val token = runCatching { user.getIdToken(false).await().token.orEmpty() }
            .getOrDefault("")
        if (token.isBlank()) return "مفيش جلسة صالحة — سجّل خروج وادخل تاني"
        val id = newId()
        val status = runCatching { PushAlert.post(URL_TEST, token, body(id)) }.getOrDefault(-1)
        if (!PushAlert.accepted(status)) {
            val why = when (status) {
                -1 -> "مفيش نت"
                401 -> "الجلسة مرفوضة — سجّل خروج وادخل تاني"
                403 -> "الاختبار للدكتور بس"
                in 500..599 -> "السيرفر مش راضي يبعت دلوقتي"
                else -> "الطلب اترفض ($status)"
            }
            prefs(ctx).edit().putString(K_ERROR, why).apply()
            return why
        }
        prefs(ctx).edit()
            .putString(K_ID, id)
            .putLong(K_AT, System.currentTimeMillis())
            .putBoolean(K_DELIVERED, false)
            .remove(K_ERROR)
            .apply()
        return null
    }

    /**
     * الإشعار وصل الجهاز ده. بيتنادى من [Notify] قبل أي قرار عرض: «وصل» معناها إن
     * الرسالة عدّت على FCM، مش إنها اتعرضت.
     *
     * الكتابة على السحابة على `Dispatchers.IO` ومش بتوقف الخدمة؛ ولو فشلت، العلامة
     * المحلية بتفضل — والشاشة بتقول «وصل» من الجهاز.
     */
    fun noteDelivered(ctx: Context, probeId: String) {
        val p = prefs(ctx)
        // اختبار جهاز تاني: المعرّف اللي في الرسالة مش بتاعنا، فمش بنكتب عليه.
        if (p.getString(K_ID, "").orEmpty() != probeId) return
        p.edit().putBoolean(K_DELIVERED, true).apply()
        if (!Cloud.isReady()) return
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                Cloud.db().document(Cloud.CLINIC_PATH).collection(COLLECTION)
                    .document(probeId).update("delivered", true).await()
            }
        }
    }

    /**
     * قراية المستند من السحابة — للاختبار اللي الإشعار فيه وصل والتطبيق مقفول.
     * بترجّع `true` لو الحالة اتغيّرت (الشاشة بتحتاج تعيد الرسم).
     */
    suspend fun refresh(ctx: Context): Boolean {
        val p = prefs(ctx)
        val id = p.getString(K_ID, "").orEmpty()
        if (id.isBlank() || p.getBoolean(K_DELIVERED, false)) return false
        if (!Cloud.isReady()) return false
        val snap = runCatching {
            Cloud.db().document(Cloud.CLINIC_PATH).collection(COLLECTION)
                .document(id).get().await()
        }.getOrNull() ?: return false
        if (snap.getBoolean("delivered") == true) {
            p.edit().putBoolean(K_DELIVERED, true).apply()
            return true
        }
        return false
    }

    /** آخر سبب فشل لآخر محاولة — فاضي يعني مفيش فشل. الشاشة بتعرضه زي ما هو. */
    fun lastError(ctx: Context): String = prefs(ctx).getString(K_ERROR, "").orEmpty()

    /** خروج الحساب: الاختبار اللي كان شغال بيتشال معاه. */
    fun clear(ctx: Context) {
        prefs(ctx).edit().clear().apply()
    }

    /**
     * معرّف الاختبار: `^[A-Za-z0-9_-]{6,64}$` — نفس شرط الـWorker. البادئة `pr`
     * بتخليه مايتلخبطش مع معرّفات الـoutbox، والطابع الزمني بيخلي كل اختبار مميز.
     */
    internal fun newId(now: Long = System.currentTimeMillis(), n: Int = 0): String {
        val stamp = java.lang.Long.toString(now, 36).padStart(6, '0')
        val tail = Integer.toString(if (n > 0) n else seq.incrementAndGet(), 36)
        return "pr" + stamp + "_" + tail
    }

    internal fun body(id: String): String = "{\"probeId\":\"" + id + "\"}"

    /** نفس شرط الـWorker بالحرف — الفحص بيقيسها من غير جهاز. */
    internal fun validId(id: String): Boolean =
        id.length in 6..64 && id.all { it.isLetterOrDigit() && it.code < 128 || it == '_' || it == '-' }
}

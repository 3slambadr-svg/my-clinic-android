package com.drbadr.myclinic.core

import com.drbadr.myclinic.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * التنبيه اللحظي عن طريق سيرفر الإشعارات الجديد (`clinic-push`) — مسار تاني غير
 * [InstantPoll] (السكريبت) و[WorkerPost] (تلجرام).
 *
 * ## المسار كامل، زي ما الـWorker المنشور بيشتغل
 *
 * 1. التطبيق بيكتب مستند في `clinics/main2/outbox/{id}` فيه
 *    `id, title, body, kind, money, notified:false`.
 * 2. بينادي `POST /alert` بهيدر `Authorization: Bearer <Firebase ID token>`
 *    وجسم `{"id": "<معرّف المستند>"}`.
 * 3. الـWorker بيتحقق من التوكن (RS256، `aud` و`iss` بتوع مشروع العيادة، `exp`،
 *    و`clinics/main2/users/{sub}` لازم يكون `active`)، بيقرا مستند الـoutbox،
 *    وبيبعت FCM للأجهزة المسجلة.
 *
 * **الترتيب مش تفصيلة:** النداء على مستند لسه مش مكتوب بيرجع `502 not found`،
 * والكتابة من غير نداء بتستنى الـcron (كل دقيقة). فالكتابة الأول، وبعد نجاحها النداء.
 *
 * ## القواعد
 *
 * - **الحفظ مابيستناش النداء.** [alert] بتعمل `launch` وبترجع. الكتابة والنداء
 *   والتوكن كله على `Dispatchers.IO`، فدالة الحفظ مابتعرفش إن النداء موجود.
 * - **مفيش بيانات مريض.** النص اللي بيسافر في الإشعار مبني من **نوع الحدث بس**
 *   ([PushText]) — مفيش اسم ولا مبلغ ولا تليفون. ده شرط SPEC 12.3 مش تفضيل.
 * - **مفيش إعادة محاولة.** فشل واحد = خلاص؛ الـcron بيسحب `notified:false` كل دقيقة،
 *   والسكريبت وتلجرام شغالين زي ما هما. النداء ده بيقصّر الوقت مش بيحمل المسؤولية.
 * - **مفيش سر في اللوج.** النتيجة بتتسجل كنوع بس (`ok` / `http` / `outbox` / …).
 * - **نسخة القياس (`probe`) مابتبعتش.** زي [WorkerPost]: نسخة القياس بتكتب على عيادة
 *   منفصلة، ونداءها كان هيولّع تنبيهات العيادة الحقيقية.
 */
object PushAlert {

    /** العنوان المنشور للسيرفر — عنوان الخدمة نفسها، مش إعداد في مستند. */
    internal const val URL_ALERT = "https://clinic-push.3slambadr.workers.dev/alert"

    /** مجموعة المستندات اللي الـWorker بيقرا منها. */
    internal const val OUTBOX = "outbox"

    /** مهلة الطلب الكاملة — نفس مهلة [WorkerPost]. */
    internal const val TIMEOUT_MS = 3000

    /**
     * أقصى مدة للرحلة كلها (كتابة + توكن + نداء).
     *
     * الكتابة على Firestore ممكن تقعد مستنية الشبكة، ومن غير السقف ده كوروتين واحد
     * بيفضل ماسك. عدّى السقف = الحدث بيتساب للـcron.
     */
    internal const val TOTAL_MS = 8000L

    /**
     * أقل مسافة بين نداءين لنوع `audit` (فتح شاشة، مسح، خطأ).
     *
     * سجل النشاط بيتكتب مع كل انتقال شاشة، فتنقّل سريع بين تلات شاشات كان هيبعت تلات
     * تنبيهات في ثانية. المطلوب «دخل التطبيق» مرة، مش تقرير تنقّل.
     */
    internal const val AUDIT_GAP_MS = 60_000L

    private val allowedHere: Boolean
        get() = BuildConfig.BUILD_TYPE != "probe"

    /**
     * الأسباب اللي بتستاهل نداء — نفس قايمة «الكتابات المهمة» في الطلب: حجز، دفعة،
     * خصم، تعديل ملف مريض، ودخول/نشاط المساعد (سجل النشاط).
     *
     * **مش داخل:** الترحيل التلقائي (`rollover-*`) — مش كتابة من حد. و`worker-fallback`
     * — ده سبب داخلي لـ[WorkerPost]، ونداؤه هنا كان هيبقى حلقة.
     */
    internal fun wants(reason: String): Boolean {
        val r = reason.trim()
        if (r.isEmpty() || r == "worker-fallback") return false
        if (r.startsWith("rollover")) return false
        return r.startsWith("booking") || r.startsWith("payment") ||
            r.startsWith("discount") || r.startsWith("patient") || r.startsWith("audit")
    }

    /**
     * هل الرد نجاح؟ **٢٠٠–٢٩٩** بس، مش ٢٠٠ بالحرف: الـWorker بيرجّع ٢٠٠ في حالتين
     * (`sent` و`already`)، وممكن يرجّع ٢٠٤ من غير جسم. الحكم على الكود مش على الجسم.
     */
    internal fun accepted(status: Int): Boolean = status in 200..299

    /**
     * معرّف مستند الـoutbox. القاعدة بترفض أي معرّف مش مطابق لـ`^[A-Za-z0-9_-]{1,80}$`،
     * فالمعرّف بيتكوّن من حروف وأرقام وشرطة سفلية بس: طابع زمني بالستة والثلاثين + عدّاد.
     */
    internal fun docId(now: Long, seq: Int): String =
        "a" + java.lang.Long.toString(now, 36) + "_" + Integer.toString(seq, 36)

    /** جسم النداء: معرّف مستند الـoutbox وبس. أي حقل تاني الـWorker بيتجاهله. */
    internal fun body(id: String): String = "{\"id\":\"" + escape(id) + "\"}"

    /** مستند الـoutbox — الحقول اللي الـWorker بيقراها، بنفس الأسماء. */
    internal fun doc(id: String, note: PushNote): Map<String, Any> = mapOf(
        "id" to id,
        "title" to note.title,
        "body" to note.body,
        "kind" to note.kind,
        "money" to note.money,
        "notified" to false
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * الطلب نفسه: (العنوان، التوكن، الجسم) → كود الرد، أو `-1` لو الطلب مخرجش.
     * الافتراضي طلب HTTP حقيقي، والفحص بيحط دالة بتسجّل من غير ما تخرج من الجهاز.
     */
    internal var transport: (String, String, String) -> Int = ::httpPost

    /** آخر نتيجة — للفحص والتشخيص بس، مابتتكتبش في مكان ومابتتبعتش. */
    @Volatile internal var lastResult: String = ""

    private val seq = AtomicInteger(0)
    private val lastAt = ConcurrentHashMap<String, Long>()

    /**
     * «فيه كتابة مهمة» — السطر ده هو كل اللي بيحصل على خيط الواجهة: فحص سبب و`launch`.
     */
    fun alert(reason: String) {
        if (!allowedHere) return
        if (!wants(reason)) return
        if (reason.startsWith("audit")) {
            val now = System.currentTimeMillis()
            val prev = lastAt.put(reason, now)
            if (prev != null && now - prev < AUDIT_GAP_MS) return
        }
        scope.launch { send(reason) }
    }

    private suspend fun send(reason: String) {
        val note = PushText.forReason(reason) ?: return
        val done = withTimeoutOrNull(TOTAL_MS) { deliver(note) }
        if (done == null) lastResult = "timeout"
    }

    private suspend fun deliver(note: PushNote) {
        if (!Cloud.isReady()) return
        // مفيش جلسة = مفيش توكن = الـWorker هيرفض. مش بنكتب مستند على الفاضي.
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val id = docId(System.currentTimeMillis(), seq.incrementAndGet())

        // ١) المستند الأول — النداء على مستند مش موجود بيرجع 502.
        val wrote = runCatching {
            Cloud.db().document(Cloud.CLINIC_PATH).collection(OUTBOX)
                .document(id).set(doc(id, note)).await()
        }.isSuccess
        if (!wrote) {
            lastResult = "outbox"
            return
        }

        // ٢) التوكن: `false` = المخزّن لو لسه صالح، وفايربيز بتجدده لو محتاج.
        val token = runCatching { user.getIdToken(false).await().token.orEmpty() }
            .getOrDefault("")
        if (token.isBlank()) {
            lastResult = "no-token"
            return
        }

        // ٣) النداء.
        val status = runCatching { transport(URL_ALERT, token, body(id)) }.getOrDefault(-1)
        lastResult = when {
            status < 0 -> "net"
            accepted(status) -> "ok"
            else -> "http"
        }
    }

    /**
     * `POST` واحد بنفس الشكل اللي `/alert` بيستخدمه — بيستعمله [PushProbe] على
     * `/test-push`. مكان واحد للطلب والهيدر والتوكن، فمفيش نسخة تانية تنسى الـBearer.
     */
    internal fun post(url: String, token: String, body: String): Int = httpPost(url, token, body)

    /** نفس هروب [WorkerPost]: الجسم بيتبني بالإيد، فممنوع معرّف يكسر الـJSON. */
    private fun escape(s: String): String {
        val sb = StringBuilder(s.length + 8)
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (c < ' ') sb.append(String.format(Locale.US, "\\u%04x", c.code))
                else sb.append(c)
            }
        }
        return sb.toString()
    }

    /**
     * طلب `POST` واحد. بيرجّع كود الرد، و`-1` لو الشبكة رفضت الطلب من أصله.
     * الجسم بيتقري في الحالتين: `HttpURLConnection` مابيعتبرش الطلب خلص غير لما يتقري،
     * ومن غير كده الـWorker ممكن مايشتغلش أصلاً.
     */
    private fun httpPost(url: String, token: String, payload: String): Int {
        val bytes = payload.toByteArray(Charsets.UTF_8)
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            doOutput = true
            instanceFollowRedirects = false
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Content-Length", bytes.size.toString())
            // **المصادقة في الهيدر، مش في الجسم** — عقد الـWorker المنشور.
            setRequestProperty("Authorization", "Bearer " + token)
            setRequestProperty("User-Agent", "MyClinic")
        }
        return try {
            conn.outputStream.use { (it as OutputStream).write(bytes) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            runCatching { stream?.use { it.readBytes() } }
            code
        } finally {
            conn.disconnect()
        }
    }
}

/**
 * نص التنبيه اللي بيسافر للسيرفر — **من نوع الحدث بس**.
 *
 * مفيش اسم مريض ومفيش مبلغ ومفيش تليفون: الرسالة بتعدي على جوجل (FCM) وبتتعرض على
 * شاشة القفل، وSPEC 12.3 بيمنع بيانات المرضى في المسار ده. التفاصيل الكاملة بتفضل
 * على الجهاز ([EventDetails] و[AlertLog]) زي ما هي.
 *
 * دالة نقية بره أي كود أندرويد عشان تتفحص باختبار وحدة.
 */
data class PushNote(
    val kind: String,
    val title: String,
    val body: String,
    val money: Boolean
)

object PushText {

    /** نوع الحدث اللي التطبيق بيفهمه في [NotifyText] — `booking` و`payment` موجودين. */
    const val KIND_BOOKING = "booking"
    const val KIND_PAYMENT = "payment"
    const val KIND_DISCOUNT = "discount"
    const val KIND_PATIENT = "patient"
    const val KIND_AUDIT = "audit"

    /** سبب [InstantPoll.ping] → النص اللي بيسافر. سبب مش مهم = `null` (مفيش تنبيه). */
    fun forReason(reason: String): PushNote? {
        val r = reason.trim()
        return when {
            r.startsWith("booking") -> PushNote(KIND_BOOKING, "حجز جديد", "فيه حجز جديد في العيادة", false)
            r.startsWith("payment") -> PushNote(KIND_PAYMENT, "دفعة جديدة", "فيه دفعة جديدة في العيادة", true)
            r.startsWith("discount") -> PushNote(KIND_DISCOUNT, "خصم جديد", "فيه خصم جديد في العيادة", true)
            r.startsWith("patient") -> PushNote(KIND_PATIENT, "ملف مريض", "فيه تعديل في ملف مريض", false)
            r.startsWith("audit") -> PushNote(KIND_AUDIT, "تحديث في العيادة", "فيه حركة جديدة في التطبيق", false)
            else -> null
        }
    }
}

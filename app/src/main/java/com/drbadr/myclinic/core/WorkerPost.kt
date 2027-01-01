package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * التنبيه اللحظي عن طريق الـWorker (`/alert`) بدل ما نستنى السكريبت يعدّي.
 *
 * الدكتور ٣٠/١٢: التنبيه بيوصل في ٠٫٣ ثانية بدل ٦–٣١ ثانية. المسار:
 * التطبيق → `POST {wkUrl}` بهيدر `x-clinic-key` وجسم `{"text": "...", "mark": {...}}`
 * → الـWorker بيبعت تلجرام للجروب والخاص → وبعد ما تلجرام يقبل، **هو** اللي بيعلم
 * المستند (`?mark=1&coll=..&id=..`). التطبيق مايعلّمش `alerted` بنفسه أبدًا.
 *
 * ## القواعد اللي الكود مبني عليها
 *
 * - **الحفظ مابيستناش.** [post] بتعمل `launch` وترجع فورًا، كل حاجة بعدها على
 *   `Dispatchers.IO`، فدالة الحفظ في `FirestoreRepo` مابتعرفش إن النداء موجود.
 * - **٣ ثواني وبس.** المهلة على الاتصال والقراية. عدّت أو فشلت = `false`، والحفظ
 *   يكمّل عادي والتنبيه يروح للسكريبت زي الأول ([InstantPoll.ping]) — التنبيه
 *   مايضيعش أبدًا.
 * - **مفيش سر في اللوج.** أي خطأ بيتسجّل بنوعه بس (`timeout` / `http` / `net`)،
 *   مش بالعنوان ولا المفتاح ولا الرد.
 * - **الإعداد من السحابة، مش من الكود:** `clinics/main2` حقول `wkUrl` و`wkKey`.
 *   مش موجودين = التطبيق شغال عادي على الطريق القديم من غير أي خطأ.
 */
object WorkerPost {

    /** مستند العيادة اللي فيه `wkUrl` و`wkKey` (بيكتبهم وكيل البوت). */
    private const val CLINIC_DOC = "clinics/main2"

    /**
     * هل النسخة دي مسموح لها تبعت تنبيه؟
     *
     * **`probe` لأ.** نسخة القياس بتتكتب على عيادة منفصلة، والتنبيه فيها بيقرا إعداد
     * `clinics/main2` — فتشغيلها كان بيبعت أحداث تجريبية لتنبيهات العيادة الحقيقية.
     * الباقي (clinic / readonly / demo) زي ما هو.
     */
    private val allowedHere: Boolean
        get() = BuildConfig.BUILD_TYPE != "probe"

    /** المهلة الكاملة للطلب. الدكتور طلب ٣ ثواني بالحرف. */
    internal const val TIMEOUT_MS = 3000

    internal data class Config(val url: String, val key: String)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val loading = AtomicBoolean(false)

    @Volatile private var app: Context? = null
    @Volatile private var config: Config? = null

    /** «فيه نت؟» — الافتراضي من النظام، والفحص بيحط دالة بتتحكم في الإجابة. */
    internal var online: (Context) -> Boolean = { NetWatch.online(it) }

    /**
     * الطلب نفسه: (العنوان، المفتاح، الجسم) → نجح؟ الافتراضي طلب HTTP حقيقي،
     * والفحص بيحط دالة بتسجّل من غير ما تخرج من الجهاز.
     */
    internal var transport: (String, String, String) -> Boolean = ::httpPost

    /** آخر نتيجة — للفحص بس، مابيتكتبش في أي مكان ولا بيتبعت. */
    @Volatile internal var lastResult: String = ""

    fun attach(ctx: Context) {
        app = ctx.applicationContext
    }

    /** خروج الحساب: الإعداد اللي في الذاكرة يمشي معاه. */
    fun forget() {
        config = null
    }

    /**
     * تنبيه واحد. السطر ده هو كل اللي بيحصل على خيط الواجهة: قراية و`launch`.
     *
     * [coll] و[id] هما اللي الـWorker بيعلم بيهم المستند بعد نجاح تلجرام.
     */
    fun post(text: String, coll: String, id: String) {
        // **نسخة القياس مابتبعتش أي تنبيه للعيادة الحقيقية.**
        //
        // `probe` بتقرا وتكتب على `clinics/probe` (عيادة فاضية)، بس `wkUrl` و`wkKey`
        // بيتقروا من `clinics/main2` — يعني حدث تجريبي كان هيوصل لجروب تنبيهات
        // العيادة الحقيقية. الفحص الأمني لقى ده، والقفل هنا مش في المستدعي: أي حد
        // بينادي [post] (EventPoster وغيره) بيتقفل من مكان واحد.
        if (!allowedHere) return
        val ctx = app ?: return
        if (text.isBlank()) return
        scope.launch { send(ctx, text, coll, id) }
    }

    private suspend fun send(ctx: Context, text: String, coll: String, id: String) {
        val c = config ?: loadConfig() ?: return
        if (!onlineNow(ctx)) return
        val body = json(text, coll, id)
        val ok = runCatching { transport(c.url, c.key, body) }.getOrDefault(false)
        lastResult = if (ok) "ok" else "failed"
        // فشل أو مهلة: التنبيه بيروح للسكريبت زي الأول. الحفظ خلص من زمان أصلاً.
        if (!ok) InstantPoll.ping("worker-fallback")
    }

    private fun onlineNow(ctx: Context): Boolean = runCatching { online(ctx) }.getOrDefault(false)

    /** الجسم: النص جاهز زي ما هو، ومعاه مكان المستند اللي الـWorker هيعلمه. */
    internal fun json(text: String, coll: String, id: String): String {
        val sb = StringBuilder(text.length + 64)
        sb.append("{\"text\":\"").append(escape(text)).append('"')
        if (coll.isNotBlank() && id.isNotBlank()) {
            sb.append(",\"mark\":{\"coll\":\"").append(escape(coll))
                .append("\",\"id\":\"").append(escape(id)).append("\"}")
        }
        sb.append('}')
        return sb.toString()
    }

    /** JSON سليم من غير مكتبة: الاقتباس والشرطة المائلة والتحكم بيتعملوا escape. */
    private fun escape(s: String): String {
        val sb = StringBuilder(s.length + 8)
        for (ch in s) {
            when {
                ch == '"' -> sb.append("\\\"")
                ch == '\\' -> sb.append("\\\\")
                ch == '\n' -> sb.append("\\n")
                ch == '\r' -> sb.append("\\r")
                ch == '\t' -> sb.append("\\t")
                ch.code < 0x20 -> sb.append(String.format(java.util.Locale.US, "\\u%04x", ch.code))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * قراية `wkUrl`/`wkKey` مرة واحدة وتخزينها في الذاكرة (مش على القرص).
     * العنوان لازم `https` — المفتاح بيسافر في هيدر، والـ`http` معناه إن أي حد على
     * نفس الواي فاي يقراه.
     */
    private fun loadConfig(): Config? {
        if (!loading.compareAndSet(false, true)) return null
        try {
            var out: Config? = null
            val latch = CountDownLatch(1)
            Cloud.db().document(CLINIC_DOC).get()
                .addOnSuccessListener { doc ->
                    out = parse(doc.getString("wkUrl"), doc.getString("wkKey"))
                    latch.countDown()
                }
                .addOnFailureListener { e ->
                    // الرفض بالقواعد ≠ نت مقطوع: الأول نهائي، والتاني بيتصلح لوحده.
                    if (e is FirebaseFirestoreException) lastResult = "denied"
                    latch.countDown()
                }
            latch.await(8, TimeUnit.SECONDS)
            if (out != null) config = out
            return out
        } catch (e: Exception) {
            return null
        } finally {
            loading.set(false)
        }
    }

    private fun parse(url: String?, key: String?): Config? {
        val u = url?.trim().orEmpty()
        val k = key?.trim().orEmpty()
        if (u.isEmpty() || k.isEmpty()) return null
        if (!u.startsWith("https://")) return null
        return Config(u, k)
    }

    /**
     * `POST` واحد بمهلة ٣ ثواني. بيرجّع `true` لو الـWorker رد `2xx` (يعني قبل
     * التنبيه). الرد بيتقري وبيترمي: من غير قراية الاتصال مابيتقفلش.
     */
    private fun httpPost(url: String, key: String, body: String): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("x-clinic-key", key)
            }
            val bytes = body.toByteArray(Charsets.UTF_8)
            conn.setFixedLengthStreamingMode(bytes.size)
            val out: OutputStream = conn.outputStream
            out.use { it.write(bytes) }
            val code = conn.responseCode
            runCatching {
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                stream?.use { it.readBytes() }
            }
            code in 200..299
        } catch (e: Exception) {
            // نوع الخطأ بس — مفيش عنوان ولا مفتاح ولا رد في اللوج.
            lastResult = if (e is java.net.SocketTimeoutException) "timeout" else "net"
            false
        } finally {
            runCatching { conn?.disconnect() }
        }
    }
}

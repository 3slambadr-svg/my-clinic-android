package com.drbadr.myclinic.core

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * «النبضة»: نداء واحد على سكريبت تلجرام لحظة ما حاجة تتسجل، عشان التنبيه يوصل في ثواني
 * بدل ما يستنى مؤقت الدقيقة.
 *
 * السكريبت في جوجل بيعدّي على `clinics/main2` كل دقيقة ويبعت اللي جديد. المؤقت ده هو
 * الأمان — مش بيتشال. اللي هنا بيقصّر الوقت بس: `GET` على عنوان السكريبت بيسأله
 * «عدّي دلوقتي»، والسكريبت هو اللي بيقرر يبعت إيه زي ما هو.
 *
 * **الطلب مابيشيلش أي بيانات.** العنوان والتوكن بس، مفيش اسم مريض ولا مبلغ ولا معرّف.
 * السكريبت مش محتاج يعرف إيه اللي حصل عشان يعدّي — هو بيقرا السحابة بنفسه.
 *
 * ## القواعد اللي الكود ده مبني عليها
 *
 * - **الكتابة مابتستناش النداء.** `ping` بتعمل `launch` وبس وترجع؛ كل حاجة بعدها
 *   (السؤال عن الشبكة، قراية الإعداد، الطلب نفسه) بتحصل على `Dispatchers.IO`.
 *   الدالة اللي في `FirestoreRepo` مابتعرفش إن النداء ده موجود أصلاً من ناحية التوقيت.
 * - **نداء واحد لكل حدث محفوظ**، مش لكل حقل بيتكتب: النداءات مربوطة بدوال الحفظ
 *   (`addPayment`, `addBooking`, …) مش بدالة الكتابة اللي كل حفظ بيعملها عشر مرات.
 * - **مفيش إعادة محاولة ومفيش طابور.** فشل واحد = خلاص. المؤقت بيلقط الحدث بعد كده.
 * - **مفيش نت = مفيش نداء.** مش بيتحفظ للبعدين: الحدث موجود في السحابة (أو في الطابور)
 *   والمؤقت بيشوفه لما النت يرجع. طابور نداءات كان هيبقى طابور تنبيهات تاني، والسكريبت
 *   أصلاً بيعمل ده أحسن.
 * - **مفيش رسالة خطأ للمستخدم.** النداء ده رفاهية؛ فشله مش مشكلة المستخدم.
 *
 * ## الإعداد
 *
 * العنوان والتوكن في مستند `clinics/main2/backups/_script` (`{url, secret}`) اللي السكريبت
 * بيكتبه بنفسه. مفيش توكن في الكود ولا في الـAPK — الريبو عام، والتوكن اللي جوه APK
 * بيتفكّ في دقايق. بيتقرا مرة عند أول حدث ويتخزن في الذاكرة (مش على القرص).
 */
object InstantPoll {

    /** مستند الإعداد اللي السكريبت بيحطه: `{url, secret}`. */
    private const val DOC = "backups/_script"

    /** قد إيه نستنى قراية الإعداد قبل ما نسيب النداء ده. على خيط الخلفية بس. */
    private const val CONFIG_WAIT_SECONDS = 8L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** قراية إعداد واحدة في الوقت الواحد. نداء تاني أثناءها بيعدّي: اللي جاي هيكفي. */
    private val loadingConfig = AtomicBoolean(false)

    @Volatile private var app: Context? = null
    @Volatile private var config: Config? = null

    /**
     * السيرفر رفض قراية الإعداد (قواعد فايرستور: `backups` للمدير بس). يعني الجهاز ده
     * (تليفون مساعد) ماهو داخل على النبضة أصلاً، مش إن النت اتقطع — فمفيش فايدة نعيد
     * السؤال مع كل حفظ. الطابور والمؤقت بيغطوا الحالة دي.
     */
    @Volatile private var denied = false

    internal data class Config(val url: String, val secret: String)

    /**
     * «فيه نت دلوقتي؟» — من النظام، مش من آخر مزامنة. الافتراضي [NetWatch]، والفحص
     * بيحط هنا دالة بتتحكم في الإجابة من غير شبكة.
     */
    internal var online: (Context) -> Boolean = { NetWatch.online(it) }

    /**
     * الطلب نفسه: بياخد العنوان الكامل (بالسر جوّاه) ومالوش قيمة راجعة. الافتراضي طلب
     * `GET` حقيقي؛ الفحص بيحط هنا دالة بتسجّل ومابتخرجش من الجهاز.
     */
    internal var transport: (String) -> Unit = ::httpGet

    /** آخر سبب نداء — للفحص بس، مابيتكتبش في أي مكان ولا بيتبعت. */
    @Volatile internal var lastReason: String = ""

    /** مرة واحدة عند الإقلاع. من غيرها `ping` مابتتعملش حاجة (زي الاختبارات). */
    fun attach(ctx: Context) {
        app = ctx.applicationContext
    }

    /** خروج الحساب: التوكن اللي في الذاكرة يمشي معاه. */
    fun forget() {
        config = null
        denied = false
    }

    /**
     * «حاجة اتسجلت» — نداء واحد على السكريبت بعد شوية.
     *
     * السطر ده هو كل اللي بيحصل على خيط الواجهة: قراية حقل و`launch`. مفيش شبكة،
     * ومفيش انتظار، ومفيش استثناء بيطلع منه — اللي جوه الكوروتين بيتلقط كله.
     */
    fun ping(reason: String, event: PingEvent? = null) {
        if (app == null) return
        lastReason = reason
        // **سيرفر الإشعارات الجديد كمان** ([PushAlert]): النداء ده بيحصل على نفس
        // الكتابات المهمة بالحرف (حجز، دفعة، خصم، تعديل ملف، دخول مساعد)، فمكانه هنا
        // مش في كل دالة حفظ. `PushAlert` بتعمل `launch` وبترجع، فمفيش شبكة على خيط
        // المستدعي — نفس قاعدة S30.
        PushAlert.alert(reason)
        scope.launch { send(event) }
    }

    private suspend fun send(event: PingEvent? = null) {
        val ctx = app ?: return
        if (denied) return
        if (!Cloud.isReady()) return
        if (!onlineNow(ctx)) return
        val c = config ?: loadConfig() ?: return
        runCatching { transport(endpoint(c, event)) }
    }

    private fun onlineNow(ctx: Context): Boolean = runCatching { online(ctx) }.getOrDefault(false)

    private fun endpoint(c: Config, event: PingEvent? = null): String {
        val sep = if (c.url.contains('?')) "&" else "?"
        val head = c.url + sep + "k=" + URLEncoder.encode(c.secret, "UTF-8")
        // **الحدث بيتضاف، والشكل القديم مابيتغيّرش.** النداء اللي مالوش حدث (خصم، تعديل،
        // مسح) بيروح بنفس الـ`?k=` بالحرف زي الأول، فالسيرفر القديم والجديد بيفهموه.
        if (event == null) return head
        val sb = StringBuilder(head)
        for ((k, v) in event.params()) {
            sb.append('&').append(k).append('=')
            sb.append(URLEncoder.encode(v, "UTF-8"))
        }
        return sb.toString()
    }

    /**
     * قراية مستند واحد بانتظار محدود. بترجّع (مرفوض بالقواعد؟, الإعداد).
     *
     * الرفض بيتسجّل لوحده لأنه معناه «الجهاز ده مش مسموح له بالمستند»، وده مش زي نت
     * مقطوع: الأول نهائي على الجهاز ده، والتاني بيتصلح لوحده.
     */
    private fun readDoc(path: String, urlField: String, keyField: String): Pair<Boolean, Config?> {
        var out: Config? = null
        var refused = false
        val latch = CountDownLatch(1)
        Cloud.db().document(path).get()
            .addOnSuccessListener { doc ->
                out = parse(doc.getString(urlField), doc.getString(keyField))
                latch.countDown()
            }
            .addOnFailureListener { e ->
                refused = e is FirebaseFirestoreException &&
                    e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                latch.countDown()
            }
        latch.await(CONFIG_WAIT_SECONDS, TimeUnit.SECONDS)
        return refused to out
    }

    /**
     * قراية الإعداد من السحابة مرة واحدة. بتستنى على خيط الخلفية (مش خيط الواجهة)،
     * وبتتخزن في الذاكرة. فشل القراية مابيتخزنش — أول حدث بعد كده بيحاول تاني، لأن
     * السبب الغالب إن النت كان مقطوع.
     *
     * **مكانين، بالترتيب** (٣٠/١٢ — الدكتور طلب التنبيه اللحظي على موبايلات المساعدين كمان):
     *  ١) `backups/_script` — قواعده `isAdmin`، فده للمدير بس زي ما هو. مالمسناهوش.
     *  ٢) `clinics/main2` — **مستند العيادة نفسه**، وده كل جهاز بيقراه عند الفتح
     *     (`FirestoreRepo.loadAll` → `clinic.get()`)، وده اللي بيخلي المساعد يقدر
     *     ينبض من غير أي تغيير في القواعد: نفس المستند اللي بيقرا منه اسم العيادة.
     *     الحقول: `tgUrl` و`tgKey`، بيكتبهم السكريبت.
     * لو الاتنين رفضوا بالقواعد بس، بنسجّل `denied` — مش لو واحد منهم ناقص.
     */
    private fun loadConfig(): Config? {
        if (!loadingConfig.compareAndSet(false, true)) return null
        try {
            val (adminRefused, adminCfg) = readDoc(Cloud.CLINIC_PATH + "/" + DOC, "url", "secret")
            if (adminCfg != null) {
                config = adminCfg
                return adminCfg
            }
            val (clinicRefused, clinicCfg) = readDoc(Cloud.CLINIC_PATH, "tgUrl", "tgKey")
            if (clinicCfg != null) {
                config = clinicCfg
                return clinicCfg
            }
            if (adminRefused && clinicRefused) denied = true
            return null
        } catch (e: Exception) {
            return null
        } finally {
            loadingConfig.set(false)
        }
    }

    /**
     * الإعداد مقبول لو العنوان `https` والتوكن مش فاضي. `http` مرفوض: السر بيسافر في
     * العنوان نفسه، والنص المكشوف معناه إن أي حد على نفس الواي فاي يقراه.
     */
    private fun parse(url: String?, secret: String?): Config? {
        val u = url?.trim().orEmpty()
        val s = secret?.trim().orEmpty()
        if (u.isEmpty() || s.isEmpty()) return null
        if (!u.startsWith("https://")) return null
        return Config(u, s)
    }

    /**
     * طلب `GET` واحد. مابيرجعش حاجة، ومابيرميش حاجة للبرّه ([send] بيلقط كل حاجة).
     *
     * الرد بيتقري وبيترمي: `HttpURLConnection` مابيعتبرش الطلب خلص غير لما يتقري، ومن
     * غير كده ممكن السكريبت مايشتغلش أصلاً. المحتوى نفسه مالوش أي معنى هنا.
     */
    private fun httpGet(url: String) {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            // قصير بقصد: النداء ده مش مستعجل على حاجة، والمؤقت شغال. خيط واحد مشغول
            // عشرة ثواني أحسن من خيط مستني للأبد.
            connectTimeout = 4_000
            readTimeout = 6_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "MyClinic")
        }
        try {
            conn.inputStream.use { it.read() }
        } finally {
            conn.disconnect()
        }
    }
}

/** بناء حدث الحجز والدفعة — نفس الحقول اللي في العقد، وكل واحد في مكانه. */
object InstantPollEvent {
    fun booking(
        id: String, at: String, by: String, patient: String,
        service: String, amount: Double, time: String
    ): PingEvent = PingEvent(
        ev = "booking", id = id, at = at, by = by, patient = patient,
        service = service, amount = if (amount > 0.0) amount.toString() else "", time = time
    )

    fun payment(
        id: String, at: String, by: String, patient: String, amount: Double, method: String
    ): PingEvent = PingEvent(
        ev = "payment", id = id, at = at, by = by, patient = patient,
        amount = amount.toString(), method = method
    )
}

/**
 * بيانات الحدث اللي بتتبعت مع نفس الـping (نفس الـURL ونفس السر — بارامترات زيادة بس).
 *
 * **اللي مش متاح بيتبعت فاضي**، مش بيتشال: السيرفر بيفرّق بين «الحقل مش موجود» و«الحقل
 * فاضي»، وممنوع نخترع قيمة. `ev` فاضي = الحدث مش من النوعين، والسيرفر بيرجع للاستعلام.
 */
data class PingEvent(
    val ev: String,
    val id: String = "",
    val at: String = "",
    val by: String = "",
    val patient: String = "",
    val service: String = "",
    val amount: String = "",
    val time: String = "",
    val method: String = "",
) {
    /** الترتيب هو ترتيب العقد: ev · id · at · by · patient · service · amount · time · method. */
    fun params(): List<Pair<String, String>> = listOf(
        "ev" to ev, "id" to id, "at" to at, "by" to by, "patient" to patient,
        "service" to service, "amount" to amount, "time" to time, "method" to method
    )
}

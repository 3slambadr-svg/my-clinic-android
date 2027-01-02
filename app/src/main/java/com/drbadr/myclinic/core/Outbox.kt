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
 * لحساب ممنوع تتبعت لحساب تاني.
 *
 * والخروج من الحساب **مابيمسحهوش**: [parkForSignOut] بتشيله بس وهو فاضي. قبل كده
 * `clear()` كانت بتتندى من الخروج ومن `reset()`، فدفعة اتسجلت والسحابة مقفولة كانت
 * بتضيع بمجرد ما حد يخرج — وده كان أسوأ من إنها تتأخر.
 *
 * مفيش أي قراءة من السحابة هنا — الطابور بيبعت بس.
 */
object Outbox {

    /**
     * بيتنادى لما الطابور يتغيّر: بند دخل، بند السحابة خدته، أو الطابور اتفضّى.
     *
     * الشاشة بتعرض عدّاد «فيه N سجل لسه ماطلعش»، والطابور مش observable — من غير
     * التنبيه ده الشريط بيفضل على رقمه القديم بعد ما الشغل يطلع، أو مايظهرش أصلاً
     * بعد ما الدكتور يسجّل والنت واقع.
     */
    @Volatile
    var onChange: (() -> Unit)? = null

    private fun changed() {
        val cb = onChange ?: return
        runCatching { cb() }
    }

    private const val PREFS = "outbox"
    private const val KEY = "queue"
    private const val WORK = "outbox"
    private const val KEY_LAST = "last_failure_code"

    /**
     * الشغل اللي بيستنى القفل يخلص. اسم لوحده بقصد.
     *
     * لو استخدمنا نفس اسم [WORK] بـ`REPLACE` والعامل هو اللي بيجدول، الشغل الحالي
     * بيتلغي في نصه. اسم تاني = سلسلة مستقلة، والعامل اللي لقي القفل بيخلص دوره
     * بسلام واللفة الجاية محجوزة.
     */
    private const val WORK_PAUSED = "outbox-paused"
    private const val KEY_PAUSED = "paused_until"

    /**
     * آخر لحظة مسموح فيها بمحاولة، بعد ما السحابة تقفل بالحصة اليومية. صفر = مفيش قفل.
     *
     * ليه على القرص: القفل اللي في الذاكرة بس بيروح مع موت العملية، وأول كتابة بعد
     * كده بترجع تضرب على حساب مقفول كأن حاجة محصلتش. نفس سبب [lastFailureCode].
     */
    @Volatile
    var pausedUntil: Long = 0L
        private set

    /** السحابة رجّعت «الحصة خلصت»: مفيش محاولة قبل [QUOTA_PAUSE_MS] من دلوقتي. */
    internal fun pauseForQuota(now: Long = System.currentTimeMillis()): Long {
        val until = quotaPauseFrom(now)
        pausedUntil = until
        runCatching { prefs()?.edit()?.putLong(KEY_PAUSED, until)?.apply() }
        return until
    }

    internal fun clearPause() {
        if (pausedUntil == 0L) return
        pausedUntil = 0L
        runCatching { prefs()?.edit()?.remove(KEY_PAUSED)?.apply() }
    }

    /** علامة قديمة على القرص وقتها عدّى: بتتشال، مش تفضل تمنع محاولة. */
    internal fun clearExpiredPause(now: Long = System.currentTimeMillis()) {
        if (pausedUntil != 0L && pausedUntil <= now) clearPause()
    }

    /** كام مللي ثانية فاضلين قبل المحاولة الجاية. صفر = مفيش قفل. */
    internal fun pauseRemaining(now: Long = System.currentTimeMillis()): Long =
        quotaPauseLeft(pausedUntil, now)

    internal fun loadPause() {
        pausedUntil = runCatching { prefs()?.getLong(KEY_PAUSED, 0L) }.getOrNull() ?: 0L
    }

    /**
     * آخر سبب فشل للطابور، بكود فايربيز نفسه.
     *
     * ليه ده موجود: الشاشة كانت بتقول «هيتبعت لما النت يرجع» على كل كتابة مستنية.
     * ولما السحابة تقفل بالحصة اليومية، النت **سليم** — فالجملة دي بتقول للدكتور
     * حاجة غلط، وهو يدوّر في الراوتر بدل ما يستنى. الكود بيتحفظ مع الطابور، فالجملة
     * بتتبع السبب الحقيقي مش السبب المفترض.
     */
    @Volatile
    var lastFailureCode: String? = null
        private set

    internal fun noteFailure(e: Exception) {
        val code = refusalCode(e)
        lastFailureCode = code
        runCatching { prefs()?.edit()?.putString(KEY_LAST, code)?.apply() }
    }

    internal fun noteSent() {
        // كتابة عدّت معناها السحابة مفتوحة: القفل مالوش لازمة بعد كده، ولو سيبناها
        // كانت هتمنع أول كتابة جاية من غير سبب.
        clearPause()
        if (lastFailureCode == null) return
        lastFailureCode = null
        runCatching { prefs()?.edit()?.remove(KEY_LAST)?.apply() }
    }

    internal fun loadLastFailure() {
        lastFailureCode = runCatching { prefs()?.getString(KEY_LAST, null) }.getOrNull()
    }

    private var ctx: Context? = null

    fun init(context: Context) {
        ctx = context.applicationContext
        // المفتاح بيتركّب مع أول لمسة للتخزين: الطابور والكاش بيتشفروا بنفس المفتاح.
        EncryptedPrefs.KeystoreSealer.install(context.applicationContext)
        // السبب بيتقرا من القرص مع الإقلاع: التطبيق اللي اتقفل والسحابة مقفولة لازم
        // يقول الحقيقة لما يفتح تاني، مش يرجع لـ«النت واقف» لمجرد إن العملية جديدة.
        loadLastFailure()
        // ونفس الكلام للقفل: الطابور اللي اتقفل امبارح بالحصة ممنوع يضرب تاني بمجرد
        // إن التطبيق فتح، قبل ما وقته يخلص.
        loadPause()
    }

    /** علامة على بند في الطابور معناه «امسح المستند ده من السحابة». */
    const val DELETE = "__delete"

    /**
     * المجموعة الوحيدة اللي كتابتها لازم تكون على القرص قبل ما الشاشة تعلن النجاح.
     * الكاش مابيتعوّضش؛ الحجز بيتكتب تاني.
     */
    private const val MONEY = "payments"

    private fun prefs(): android.content.SharedPreferences? =
        ctx?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /**
     * اللي بيمثل فلوس لازم يكون على القرص قبل ما الشاشة تقول «اتسجلت».
     *
     * `apply()` بترجع فورًا والكتابة بتحصل بعدين؛ الخروج العادي بيستنّى الكتابة،
     * لكن `am force-stop` وموت العملية من نظام الذاكرة مابيستنّوش. يعني دفعة اتاخدت
     * من مريض في عيادة من غير شبكة كانت ممكن تضيع لو التليفون قفل في الثانية اللي
     * بعديها — والسجل الوحيد اللي بيمثل كاش مابيتعوّضش، فبنسجّله بـ`commit()`.
     *
     * الحجز والمريض والتعديلات بيفضلوا `apply()`: أسرع، واللي يضيع منهم بيتكتب تاني.
     * المفتاح هنا هو **المجموعة**: دفعات بس.
     */
    private fun persist(p: android.content.SharedPreferences, json: String, sync: Boolean): Boolean {
        val e = EncryptedPrefs.editFor(p, KEY, json, sealer)
        // **النتيجة مش بتترمي** (٢٩/١٢): commit() بيرجّع false لما القرص يرفض (ذاكرة
        // مليانة). قبل كده النتيجة كانت بتتشال، فاللي بينادي مايعرفش إن الكتابة
        // ماحصلتش، والشاشة تقول «مستني يتبعت» والدنيا فاضية.
        lastPersistSync = sync
        return if (sync) e.commit() else {
            e.apply()
            true
        }
    }

    /**
     * قراءة الطابور من القرص — **بتفك التشفير وبترحّل النص القديم**.
     *
     * كل مكان كان بيقرا `p.getString(KEY, "[]")` بقى يمر من هنا. لو المفتاح
     * مش بيفك المشفر، [EncryptedPrefs] بتحتفط بنسخة جانبية **وماتمسحش الأصل**،
     * وبترجّع النص العادي لو موجود.
     */
    /**
     * **طابور مشفّر مفتاحه راح مابيتكتبش فوقه ولا بيتمسح أبدًا** (٢/١).
     *
     * أول كتابة جديدة بتنقل الأصل لخانة لوحده (`queue.unreadable`, `.2`, …) بـ`commit()`،
     * وبعدها تبدأ طابور جديد. كل ما المفتاح يرجع يفك خانة، بنودها بتترجع للطابور،
     * والمشفّر نفسه بيتنقل لـ`queue.restored` بدل ما يتمسح.
     */
    private const val SIDE = KEY + EncryptedPrefs.SIDE_SUFFIX
    private const val RESTORED = "queue.restored"
    private const val RETRY_MS = 30_000L

    /**
     * المُشفّر — التست بيحط واحد مزيّف.
     *
     * **تغييره بيصفّر كل الكاش** (٢/١): الكاش بيفترض إن نفس النص المشفّر بيدّي نفس
     * النتيجة، وده بيبقى غلط لما المفتاح يتغيّر. التست بيحاكي ضياع المفتاح بتغيير
     * المُشفّر، ومن غير التصفير كان الكاش بيرد «مقروء» على نص مش بيفك.
     */
    internal var sealer: EncryptedPrefs.Sealer = EncryptedPrefs.KeystoreSealer
        set(value) {
            field = value
            failed = null
            cachedRaw = null
            cachedText = "[]"
            unreadableKnown = null
        }

    /** آخر مشفّر ماتفكش ووقتها: المحاولة بتتعاد كل [RETRY_MS]، مش مع كل نداء. */
    private var failed: Pair<String, Long>? = null
    private var lastRestoreAt = 0L

    /** الطابور الحالي. `null` = موجود بس مابيتقراش — **مش «فاضي»**. */
    private fun liveQueue(p: android.content.SharedPreferences): String? {
        // **الكاش هنا، مش في الشاشة** (٢/١): مفتاحه النص المشفّر المخزّن نفسه. لو هو
        // هو، مفيش Keystore خالص — لا `Cipher.getInstance` ولا `init` ولا `doFinal`.
        // أي كتابة (`enqueue`، `enqueueDelete`، `remove`، `clear`) بتغيّر النص، فأول
        // قراية بعدها بتفك من جديد لوحدها؛ مفيش مكان تاني ممكن ينسى يبلّغ.
        //
        // وكل قارئ للطابور بيمر من هنا: `all()` (ومنها `pendingIds`/`pendingDeletes`)،
        // و`overlayPending` في المستودع، و`refreshQueue` في الحالة — فالتلاتة بياخدوا
        // نفس الكاش بدل ما كل واحد يفك لوحده.
        val raw = runCatching { p.getString(KEY, null) }.getOrNull() ?: return "[]"
        if (raw == cachedRaw) return cachedText
        val now = System.currentTimeMillis()
        failed?.let { if (it.first == raw && now - it.second < RETRY_MS) return null }
        reads.incrementAndGet()
        val plain = EncryptedPrefs.read(ctx, p, KEY, sealer)
        if (plain == null || runCatching { JSONArray(plain) }.isFailure) {
            // **مش فاضي**: فيه حاجة على القرص مابنقدرش نقراها. بنقولها في السجل
            // والشاشة بتعرض «بيانات مش مقروءة» بدل ما تقول «مفيش حاجة مستنية».
            if (failed?.first != raw) report("الطابور مابيتفكش")
            failed = raw to now
            cachedRaw = null
            cachedText = "[]"
            return null
        }
        failed = null
        cachedRaw = raw
        cachedText = plain
        return plain
    }

    private fun slots(p: android.content.SharedPreferences): List<String> =
        runCatching { p.all.keys.filter { it == SIDE || it.startsWith("$SIDE.") } }
            .getOrDefault(emptyList())
            // **أرقام لاتينية قبل التحويل** (٢/١): على تليفون عربي `toIntOrNull` على
            // نص بأرقام عربية بيرجّع null، فالترتيب بيقع على ١ لكل الخانات.
            .sortedBy { Fmt.latinDigits(it.removePrefix(SIDE).removePrefix(".")).toIntOrNull() ?: 1 }

    private fun freeName(p: android.content.SharedPreferences, base: String): String {
        var name = base
        var n = 2
        while (p.contains(name)) name = base + "." + n++
        return name
    }

    /**
     * فيه شغل محفوظ على التليفون ومش قادرين نقراه؟
     *
     * **مكاش** (٢/١): `SyncBadge` بينده في كل إعادة رسم، والفحص بيمر على `p.all` وفك
     * تشفير. القيمة بتتحسب مرة، وبتتصفّر مع أي كتابة أو استرجاع أو مسح.
     */
    @Volatile
    private var unreadableKnown: Boolean? = null

    @Synchronized
    fun hasUnreadable(): Boolean {
        unreadableKnown?.let { return it }
        val p = prefs() ?: return false
        val v = liveQueue(p) == null || slots(p).isNotEmpty()
        unreadableKnown = v
        return v
    }

    /** أسماء الخانات الجانبية اللي لسه فيها حاجة (للعرض والقرار). */
    fun unreadableSlots(): List<String> {
        val p = prefs() ?: return emptyList()
        return slots(p)
    }

    /**
     * **مخرج من غير مسح التطبيق** (٢/١): بعد ما الدكتور يشوف البنود، بيقرر يمسحها.
     * بيمسح الخانات الجانبية بس — `queue.restored` (الأصل اللي رجع للطابور) مابيتلمسش.
     */
    @Synchronized
    fun clearUnreadable(): Boolean {
        val p = prefs() ?: return false
        val names = slots(p)
        if (names.isEmpty()) return false
        var ok = true
        names.forEach { ok = p.edit().remove(it).commit() && ok }
        unreadableKnown = null
        changed()
        return ok
    }

    private fun invalidateUnreadable() { unreadableKnown = null }

    /** قبل أي كتابة. `false` = ماقدرناش نأمّن الأصل، فممنوع نكتب. */
    private fun secureOriginal(p: android.content.SharedPreferences): Boolean {
        if (liveQueue(p) != null) return true
        val raw = runCatching { p.getString(KEY, null) }.getOrNull() ?: return true
        val e = p.edit().remove(KEY)
        if (slots(p).none { p.getString(it, null) == raw }) e.putString(freeName(p, SIDE), raw)
        val ok = e.commit()
        if (ok) {
            cachedRaw = null
            cachedText = "[]"
            invalidateUnreadable()
        }
        return ok
    }

    /**
     * المفتاح رجع؟ بنود الخانات الجانبية بترجع للطابور.
     *
     * **البوابة بتتقفل بعد استرجاع ناجح بس** (٢/١): قبل كده كانت بتتحط قبل المحاولة،
     * فمحاولة فاشلة كانت بتقفل الاسترجاع ٣٠ ثانية كاملة — والمفتاح لما يرجع لازم
     * البنود ترجع في نفس القراية، مش بعد نص دقيقة.
     */
    private fun restore(p: android.content.SharedPreferences) {
        if (BuildConfig.READ_ONLY) return
        val names = slots(p)
        if (names.isEmpty()) return
        val now = System.currentTimeMillis()
        if (now - lastRestoreAt < RETRY_MS) return
        var live = liveQueue(p) ?: return
        var restored = false
        for (name in names) {
            val raw = p.getString(name, null) ?: continue
            val old = runCatching { p.getString(name, null) }.getOrNull() ?: continue
            val plainOld = if (old.startsWith(EncryptedPrefs.PREFIX)) sealer.open(old.removePrefix(EncryptedPrefs.PREFIX)) else old
            if (plainOld == null || runCatching { JSONArray(plainOld) }.isFailure) continue
            val merged = merge(JSONArray(plainOld), JSONArray(live)).toString()
            val ok = EncryptedPrefs.editFor(p, KEY, merged, sealer)
                .remove(name)
                .putString(freeName(p, RESTORED), raw)
                .commit()
            if (ok) {
                live = merged
                restored = true
            }
        }
        if (restored) {
            lastRestoreAt = now
            cachedRaw = null
            cachedText = "[]"
            invalidateUnreadable()
            runCatching { schedule() }
            changed()
        }
    }

    /** القديم الأول، والأحدث يكسب لو نفس المستند لنفس الحساب. */
    private fun merge(old: JSONArray, live: JSONArray): JSONArray {
        fun keyOf(o: JSONObject) =
            Triple(o.optString("collection"), o.optString("id"), o.optString("uid"))
        val all = LinkedHashMap<Triple<String, String, String>, JSONObject>()
        for (i in 0 until old.length()) old.optJSONObject(i)?.let { all[keyOf(it)] = it }
        for (i in 0 until live.length()) {
            val new = live.optJSONObject(i) ?: continue
            val prev = all[keyOf(new)]
            if (prev != null && !prev.optBoolean(DELETE) && !new.optBoolean(DELETE)) {
                val fields = JSONObject((prev.optJSONObject("fields") ?: JSONObject()).toString())
                new.optJSONObject("fields")?.let { f -> for (k in f.keys()) fields.put(k, f.get(k)) }
                new.put("fields", fields)
                if (!prev.optBoolean("patch")) new.remove("patch")
                if (prev.has("at")) new.put("at", prev.optLong("at"))
            }
            all[keyOf(new)] = new
        }
        return JSONArray(all.values.toList())
    }

    private fun report(cause: String) {
        runCatching {
            Diag.record(
                guard = "outbox-unreadable",
                cause = cause,
                action = "الأصل محفوظ على التليفون — ماتمسحش التطبيق ولا بياناته"
            )
        }
    }

    /** للقراءة بس. اللي هيكتب لازم يعدّي على [secureOriginal] أو يتأكد من [liveQueue]. */
    private fun readQueue(p: android.content.SharedPreferences): String {
        restore(p)
        return liveQueue(p) ?: "[]"
    }

    /** آخر نص مشفّر مقروء، وآخر نتيجة مفكوكة — كاش [readQueue]. */
    private var cachedRaw: String? = null
    private var cachedText: String = "[]"

    /**
     * عدّاد القرايات — كل قراية من القرص، وكل واحدة فيهم فك تشفير لما الطابور مشفّر.
     *
     * **[all] بتكاش**، فالرقم ده هو اللي بيقول التكلفة الحقيقية لفتح شاشة: قبل الكاش
     * كان ٢ × عدد السطور (نداء لكل صف، وكل نداء بيقرا مرتين)، وبعده ١ لكل تغيير.
     */
    val reads = java.util.concurrent.atomic.AtomicLong(0)

    /** آخر كتابة للطابور: متزامنة ولا لأ. للتست بس — الحقل نفسه مش بيأثر على حاجة. */
    @Volatile
    internal var lastPersistSync: Boolean = false
        private set

    /**
     * آخر كتابة للطابور رفضها القرص — الشاشة بتقراها عشان تقول الحقيقة.
     *
     * **ولازم الشاشة تعرف إنها اتغيّرت.** الحقل لوحده `var` عادي، وCompose مابتعرّفش
     * إنه اتغيّر؛ على الجهاز كان العلم `true` والصفوف لسه بتقول «هيتبعت لما النت يرجع».
     * فاللي بيحصل هنا بينادي [onPersistFailed]، والتطبيق بيوصّله `bumpRevision()` —
     * نفس الطريق اللي كل تغيير تاني في الشاشة بيمشي عليه.
     */
    @Volatile
    var lastPersistFailed: Boolean = false
        private set

    /** بيتنادى لما الكتابة تفشل. التطبيق بيحطه على `bumpRevision`. */
    @Volatile
    var onPersistFailed: (() -> Unit)? = null

    /** بيضيف كتابة، وبيشيل أي نسخة قديمة لنفس السجل — سجل واحد في الطابور لكل مستند. */
    @Synchronized
    fun enqueue(collection: String, id: String, fields: Map<String, Any?>, uid: String, patch: Boolean = false): Boolean {
        // نسخة القراءة فقط: مفيش طابور ومفيش إرسال، حتى لو حد نادى هنا.
        if (BuildConfig.READ_ONLY) return false
        // **قاعدة المفتاح الواحد** ([MigrateHandoff]): بعد «اتنقل» الجهاز ده مابيكتبش.
        // الرفض قبل أي لمس للطابور، فاللي عليه بيفضل زي ما هو — مفيش بند بيتشال.
        if (ctx?.let { MigrateHandoff.moved(it) } == true) return false
        val p = prefs() ?: return false
        // **ممنوع نكتب فوق أصل مش قادرين نقراه.** لو تأمينه فشل، الكتابة بترجع false
        // والشاشة بتعرف إن الحاجة ماتسجلتش (بدل ما تمسح اللي قبلها وتقول تم).
        if (!secureOriginal(p)) {
            lastPersistFailed = true
            onPersistFailed?.invoke()
            return false
        }
        val old = JSONArray(readQueue(p))
        val out = JSONArray()
        // بند موجود لنفس المستند: الحقول الجديدة بتتضم فوق القديمة، مش بتحلّ محلها.
        // قبل كده الكتابة التانية كانت بتمسح الأولى، فالطابور كان ممكن يبعت حالة بلا
        // ميعاد (حجز «وصل» من غير اسم ولا سعر) أو دفعة بلا مريض.
        var carried = JSONObject()
        var hadPrior = false
        var carriedPatch = false
        // أول لحظة دخل فيها المستند ده الطابور. بتفضل مع البند لو اتكتب تاني، وإلا
        // «بقاله قد إيه مستني» بيبدأ من الصفر مع كل تعديل والإنذار مايجيش أبدًا.
        var carriedAt = 0L
        for (i in 0 until old.length()) {
            val o = old.optJSONObject(i) ?: continue
            if (o.optString("collection") == collection && o.optString("id") == id) {
                // بند اتحفظ لحساب تاني لنفس المستند: مابيتدمجش ومابيتشالش. الدمج كان
                // بياخد حقول حساب ويبعتها بحساب تاني بعد تسجيل دخول مختلف — والطابور
                // مختوم بالـ uid، وده كان المكان الوحيد اللي الختم بيتكسر فيه.
                if (o.optString("uid") != uid) { out.put(o); continue }
                // التومبستون بيتقري من مكانين: العَلم بقى على البند نفسه، والبنود القديمة
                // لسه شايلاه جوّه fields. قبل كده الفحص كان على البند بس، فالبند القديم
                // كان بيتحسب كتابة عادية، وحقوله بتتدمج فوق المسح — والكتابة الجديدة
                // تتشال مع المسح من غير ما حد يعرف.
                val wasDelete = o.optBoolean(DELETE) || o.optJSONObject("fields")?.optBoolean(DELETE) == true
                if (!wasDelete) {
                    hadPrior = true
                    carried = o.optJSONObject("fields") ?: JSONObject()
                    // العَلم بيمشي مع البند: «تعديل» جزء من معناه، مش خاصية إن الخريطة فاضية.
                    // قبل كده تعديلين ورا بعض والشبكة واقعة كانوا بيسقطوا العَلم، والبند
                    // يرجع `set(merge)` — فسجل اتمسح على جهاز تاني كان بيتخلق من جديد
                    // بحقول ناقصة. الشبح اللي اتشال، رجع من الباب ده.
                    carriedPatch = o.optBoolean("patch")
                    carriedAt = o.optLong("at", 0L)
                } else {
                    // مسح في الطابور وبعده كتابة: الأحدث هو الكتابة، فالبند يتحول لإنشاء
                    // بالحقول الجديدة بدل ما يفضل تومبستون ويبلع الكتابة.
                    hadPrior = true
                    carried = JSONObject()
                    carriedPatch = false
                    carriedAt = 0L
                }
                continue
            }
            out.put(o)
        }
        val merged = JSONObject(carried.toString())
        fields.forEach { (k, v) -> if (v != null) merged.put(k, v) }
        val obj = JSONObject()
        obj.put("collection", collection)
        obj.put("id", id)
        obj.put("uid", uid)
        obj.put("rev", nextRev(p))
        obj.put("at", if (carriedAt > 0L) carriedAt else System.currentTimeMillis())
        // «تعديل على سجل موجود» مش «إنشاء»: لما يتبعت لازم `update()` — `set(merge)`
        // بيعمل المستند لو اتمسح، فسجل اتمسح على الصفحة كان بيرجع من الطابور كسجل ناقص.
        // البند يفضل تعديل لو **كل** اللي اندمج كان تعديل. لو فيه إنشاء واحد في النص،
        // البند يفضل إنشاء — عشان السجل اللي لسه مااتعملش مايتسابش على `update()`.
        val isPatch = if (hadPrior) carriedPatch && patch else patch
        if (isPatch) obj.put("patch", true)
        obj.put("fields", merged)
        out.put(obj)
        val ok = persist(p, out.toString(), sync = collection == MONEY)
        changed()
        // القرص رفض: البند مش على الجهاز، واللي نادى لازم يقولها للدكتور بدل ما
        // الشاشة تقول «مستني يتبعت» وهو مش مستني حاجة.
        if (!ok) {
            lastPersistFailed = true
            onPersistFailed?.invoke()
        }
        return ok
    }

    /**
     * مسح بيتسجل في الطابور بدل ما يختفي.
     *
     * قبل كده المسح كان بيشيل الكتابة من الطابور وخلاص: الشاشة تقول «اتمسحت» والسحابة
     * زي ما هي، والسجل يرجع في أول تحميل. ده كان معناه إن دفعة غلط اتمسحت عشان
     * ماتتحسبش مرتين... وترجع تتحسب.
     */
    @Synchronized
    fun enqueueDelete(collection: String, id: String, uid: String) {
        if (BuildConfig.READ_ONLY) return
        // نفس قاعدة [enqueue]: جهاز اتنقل مابيسجّلش مسح جديد.
        if (ctx?.let { MigrateHandoff.moved(it) } == true) return
        val p = prefs() ?: return
        if (!secureOriginal(p)) {
            lastPersistFailed = true
            onPersistFailed?.invoke()
            return
        }
        val old = JSONArray(readQueue(p))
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
        obj.put("rev", nextRev(p))
        obj.put("at", System.currentTimeMillis())
        // العَلم على البند نفسه. التحقق اللي بيقرا البند لازم يشوف نفس المكان اللي
        // الكاتب كتب فيه — والا المسح يتحسب كتابة عادية.
        obj.put(DELETE, true)
        obj.put("fields", JSONObject())
        out.put(obj)
        if (!persist(p, out.toString(), sync = collection == MONEY)) {
            lastPersistFailed = true
            onPersistFailed?.invoke()
        }
        changed()
    }

    /** آخر الرفوضات: السيرفر رفض الكتابة، والبند اتشال من الطابور بدل ما يفضل للأبد. */
    private const val K_REFUSED = "refused"

    @Synchronized
    fun recordRefusal(collection: String, id: String, uid: String, code: String) {
        val p = prefs() ?: return
        val old = JSONArray(p.getString(K_REFUSED, "[]"))
        val out = JSONArray()
        val obj = JSONObject()
        obj.put("collection", collection)
        obj.put("id", id)
        obj.put("uid", uid)
        obj.put("code", code)
        obj.put("at", System.currentTimeMillis())
        out.put(obj)
        // عشرين آخر رفض: ده اللي بيتقال للمستخدم، مش دفتر أرشيف.
        for (i in 0 until old.length()) {
            if (out.length() >= 20) break
            old.optJSONObject(i)?.let { out.put(it) }
        }
        p.edit().putString(K_REFUSED, out.toString()).apply()
        // السيرفر رفض الكتابة: دي مش «مستنية الشبكة»، دي ضايعة. الشاشة بتقول
        // «مستنية تتبعت» والمستند عمره ما هيوصل، فلازم تتبلّغ — والمدير بس.
        val c = ctx ?: return
        NotifyGate.once(
            c, "refused", HOUR_MS,
            "السيرفر رفض حفظ بيانات",
            "كتابة في «" + arabic(collection) + "» اترفضت — افتح سجل الأخطاء",
            "diagnostics"
        )
    }

    /** ساعة: الرفض بيتكرر مع كل محاولة، والإشعار مرة في الساعة كفاية. */
    private const val HOUR_MS = 60L * 60L * 1000L

    /** اسم المجموعة بالعربي — الإشعار بيتكلم عربي، مش بأسماء المجموعات في الكود. */
    private fun arabic(collection: String): String = when (collection) {
        "patients" -> "المرضى"
        "bookings" -> "الحجوزات"
        "payments" -> "الدفعات"
        "visits" -> "الزيارات"
        "discounts" -> "الخصومات"
        "prescriptions" -> "الروشتات"
        "supplies" -> "المستلزمات"
        "expenses" -> "المصروفات"
        else -> "بيانات العيادة"
    }

    /** الرفوضات المسجّلة — بالحساب لو اتحدد، زي الطابور نفسه. */
    fun refused(uid: String? = null): List<JSONObject> {
        val p = prefs() ?: return emptyList()
        val arr = JSONArray(p.getString(K_REFUSED, "[]"))
        val out = mutableListOf<JSONObject>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (uid == null || o.optString("uid") == uid) out.add(o)
        }
        return out
    }

    fun refusedCount(uid: String? = null): Int = refused(uid).size

    /** المستندات اللي لسه ليها كتابة في الطابور — دي اللي ممنوع تختفي من الشاشة. */
    fun pendingIds(collection: String): Set<String> = idsWhere(collection, delete = false)

    /** المستندات اللي لسه ليها مسح في الطابور — دي اللي ممنوع ترجع. */
    fun pendingDeletes(collection: String): Set<String> = idsWhere(collection, delete = true)

    private fun idsWhere(collection: String, delete: Boolean): Set<String> {
        val out = mutableSetOf<String>()
        for (o in all()) {
            if (o.optString("collection") != collection) continue
            // العَلم من المكانين: البنود الجديدة شايلاه على البند نفسه، والقديمة اللي
            // لسه على أجهزة الدكتور شايلاه جوّه fields. قارئ بيعرف الجديد بس كان
            // بيصنّف كل مسح قديم كأنه كتابة — فالسجل الممسوح يرجع في الليستة.
            val isDel = o.optBoolean(DELETE) || o.optJSONObject("fields")?.optBoolean(DELETE) == true
            if (isDel == delete) out.add(o.optString("id"))
        }
        return out
    }

    /**
     * نسخة البند: رقم بيزيد مع كل كتابة على نفس المستند.
     *
     * الهوية كانت (collection, id) وبس — فالبند اللي اتبعت والعامل بيمسحه بعد النجاح
     * مابيفرقش بينه وبين بند أحدث دخل في نفس اللحظة. النتيجة: تعديل أحدث يضيع، أو
     * تومبستون مسح يتشال والسجل يفضل في السحابة. الرقم ده هو اللي بيخلي «امسح اللي
     * بعتّه» مختلف عن «امسح اللي موجود».
     */
    private const val K_REV = "rev_counter"

    private fun nextRev(p: android.content.SharedPreferences): Long {
        val v = p.getLong(K_REV, 0L) + 1L
        p.edit().putLong(K_REV, v).apply()
        return v
    }

    /** رقم نسخة البند الحالي، أو -1 لو مفيش بند. */
    fun revOf(collection: String, id: String): Long {
        for (o in all()) {
            if (o.optString("collection") == collection && o.optString("id") == id) return o.optLong("rev", -1L)
        }
        return -1L
    }

    /** بيمسح البند بس لو لسه هو نفسه اللي اتبعت. لو اتغيّر، بيسيبه للدورة الجاية. */
    @Synchronized
    fun removeIfUnchanged(collection: String, id: String, rev: Long) {
        val p = prefs() ?: return
        // طابور مش مقروء: ممنوع نكتب فوقه — حتى الحذف.
        if (liveQueue(p) == null) return
        val old = JSONArray(readQueue(p))
        val out = JSONArray()
        for (i in 0 until old.length()) {
            val o = old.optJSONObject(i) ?: continue
            if (o.optString("collection") == collection && o.optString("id") == id &&
                o.optLong("rev", -1L) == rev
            ) continue
            out.put(o)
        }
        val before = old.length()
        EncryptedPrefs.write(ctx, p, KEY, out.toString(), sealer, false)
        // الشريط بيقفل لما آخر بند يطلع، فلازم يعرف. التنبيه على التغيير الفعلي بس:
        // نداء من غير ما حاجة تتشال بيخلّي الشاشة تعيد الرسم على الفاضي.
        if (out.length() != before) changed()
    }

    /**
     * خروج أو مسح محلي: الطابور بيتحفظ، مش بيتشال.
     *
     * قبل كده `clear()` كانت بتتندى من خمس شاشات ومن `reset()` ومن `clearLocal()`،
     * فدفعة اتسجلت والشبكة واقعة كانت بتضيع بالكامل عند الخروج — السيرفر مابيعرفش
     * حاجة، والشاشة مابتقولش حاجة. البنود معلمة بالـ uid أصلاً، فاللي بيتحفظ بيتعاد
     * إرساله أول ما نفس الحساب يدخل تاني، واللي لحساب تاني بيتخطى في العامل.
     */
    @Synchronized
    fun parkForSignOut() {
        if (pendingCount() == 0) clear()
    }

    /**
     * عدد الكتابات اللي لسه مابعتتش — بيتقال للدكتور قبل أي مسح.
     *
     * بالـ uid لما يتبعت: العامل بيسيب بند حساب تاني مكانه (عشان يلاقيه صاحبه)، ولو
     * حسبناه في «فيه شغل لسه» كل دورة كانت هتجدول دورة جديدة — سلسلة إعادة تشغيل
     * على تليفونه طول اليوم عشان بند مش بتاعه.
     */
    fun pendingCount(uid: String? = null): Int =
        all().count { uid == null || it.optString("uid") == uid }

    @Synchronized
    fun remove(collection: String, id: String) {
        val p = prefs() ?: return
        if (liveQueue(p) == null) return
        val old = JSONArray(readQueue(p))
        val out = JSONArray()
        for (i in 0 until old.length()) {
            val o = old.optJSONObject(i) ?: continue
            if (o.optString("collection") == collection && o.optString("id") == id) continue
            out.put(o)
        }
        EncryptedPrefs.write(ctx, p, KEY, out.toString(), sealer, false)
    }

    /** كاش التحليل: النص المفكوك اللي اتبنى منه، والقايمة الناتجة. */
    private var cachedParsedFrom: String? = null
    private var cachedQueue: List<JSONObject> = emptyList()

    /**
     * الطابور كله — **وفك التشفير مرة واحدة لكل نص**.
     *
     * القراءة من التفضيلات رخيصة (نسخة في الذاكرة)، لكن [readQueue] بتفك تشفير
     * (Keystore: `Cipher.getInstance` + `init` بمفتاح الـKeystore + `doFinal`)، وكان
     * ده بيتعمل في **كل** نداء. الشاشة اللي بترسم سطر لكل دفعة بتسأل عن حالة كل سطر،
     * وكل سؤال كان بيفك الطابور مرتين (`pendingIds` + `pendingDeletes`) — ١٢٠ دفعة =
     * ~٤٨٠ فك تشفير وانت بتفتح الشاشة، على الـmain thread.
     *
     * الكاش مفتاحه **النص المخزّن نفسه**: أي كتابة (`enqueue`، `enqueueDelete`،
     * `remove`، `clear`) بتغيّر النص، فأول قراية بعدها بتفك من جديد لوحدها. مفيش
     * مكان تاني ممكن ينسى يقول «اتغيّر» — وده أهم من إن الكاش يتصفّر بإيد.
     */
    @Synchronized
    fun all(): List<JSONObject> {
        val p = prefs() ?: return emptyList()
        val text = readQueue(p)
        if (text == cachedParsedFrom) return cachedQueue
        val arr = JSONArray(text)
        val out = mutableListOf<JSONObject>()
        for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { out.add(it) }
        cachedParsedFrom = text
        cachedQueue = out.toList()
        return cachedQueue
    }

    fun size(): Int = all().size

    /**
     * أقدم كتابة لسه في الطابور (مللي ثانية). البنود اللي اتكتبت قبل ما الحقل
     * `at` يتولد مالهاش وقت، وبتتحسب «دلوقتي» — تخمين متأخر أهون من إنذار كدب.
     */
    fun oldestQueuedAt(): Long {
        val now = System.currentTimeMillis()
        var oldest = now
        for (o in all()) {
            val at = o.optLong("at", 0L)
            if (at in 1L until now && at < oldest) oldest = at
        }
        return oldest
    }

    /** بعد كده بنقول للدكتور إن فيه بيانات مستنية: ربع ساعة. */
    private const val STUCK_MS = 15L * 60L * 1000L

    /** وإشعار واحد كل ساعة على الأكثر. */
    private const val STUCK_GAP_MS = 60L * 60L * 1000L
    private const val KEY_STUCK = "outbox"

    /**
     * فيه كتابات قاعدة على التليفون بقالها أطول من [STUCK_MS]؟ إشعار للمدير.
     *
     * الفحص مابيقراش من السحابة ولا محتاج شبكة: بيعدّ الطابور اللي على القرص. بيتنادى
     * من [OutboxWorker] بعد كل جولة، ومن رجوع التطبيق للمقدمة — لأن السبب الغالب إن
     * النت مقطوع، وساعتها العامل نفسه مابيشتغلش (شرطه إن فيه شبكة)، فالصمت هو اللي
     * بيحصل بالظبط لما المشكلة تكون حقيقية.
     */
    fun checkStuck(ctx: Context) {
        if (BuildConfig.READ_ONLY) return
        val pending = pendingCount()
        if (pending == 0) {
            NotifyGate.clear(ctx, KEY_STUCK)
            // الحلقة خلصت: الحدث اللي في السحابة بيتمسح من الذاكرة، فالفشل اللي بعدها
            // بيتقال من جديد. من غير السطر ده التنبيه كان بيتقال مرة في عمر التليفون.
            UploadAlert.reset(ctx)
            return
        }
        val age = System.currentTimeMillis() - oldestQueuedAt()
        if (age < STUCK_MS) return
        val minutes = age / 60_000L
        NotifyGate.once(
            ctx,
            KEY_STUCK,
            STUCK_GAP_MS,
            "فيه بيانات لسه ماطلعتش للسحابة",
            pending.toString() + " تسجيل لسه على التليفون — أقدمهم من " + minutes + " دقيقة",
            "notifications"
        )
        // نفس اللحظة ونفس الشرط، ونسخة في السحابة عشان سكريبت تلجرام يبعتها.
        // الكتابة على Firestore مباشرة، مش عن طريق الطابور: الطابور وعمّاله
        // مابيتغيّروش، والحدث بيتكتب مرة واحدة لكل حلقة ([UploadAlert]).
        UploadAlert.onStuck(ctx, pending, age)
    }

    @Synchronized
    fun clear() {
        val p = prefs() ?: return
        // المسح بيتمسح: طابور مش مقروء مايتمسحش بالغلط.
        if (liveQueue(p) == null) return
        val had = JSONArray(readQueue(p)).length() > 0
        p.edit().remove(KEY).apply()
        // الكاش بيتصفّر مع المسح — مش اعتمادًا على تغيّر النص، بالتصريح.
        cachedRaw = null
        cachedText = "[]"
        invalidateUnreadable()
        if (had) changed()
    }

    /**
     * بيطلب من النظام محاولة إرسال الطابور لما يبقى فيه نت.
     *
     * السحابة مقفولة بالحصة؟ مفيش طلب دلوقتي: الطلب بيتحجز بمعاده ([pauseRemaining]).
     * من غير الفحص ده كل كتابة الدكتور بيسجلها كانت بتضيف طلب جديد بـbackoff من 30
     * ثانية، يعني محاولة كل نص دقيقة على حساب مقفول — اللي بيطوّل القفل نفسه.
     */
    fun schedule() {
        if (BuildConfig.READ_ONLY) return
        val c = ctx ?: return
        clearExpiredPause()
        val left = pauseRemaining()
        if (left > 0L) {
            val paused = OneTimeWorkRequestBuilder<OutboxWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setInitialDelay(left, TimeUnit.MILLISECONDS)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(c)
                .enqueueUniqueWork(WORK_PAUSED, ExistingWorkPolicy.REPLACE, paused)
            return
        }
        val req = OneTimeWorkRequestBuilder<OutboxWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(c).enqueueUniqueWork(WORK, ExistingWorkPolicy.APPEND_OR_REPLACE, req)
    }
}

/** كل قد إيه يتقال إن فيه دفعة متعارضة على نفس الحجز. */
private const val CONFLICT_GAP_MS = 6L * 60L * 60L * 1000L

/**
 * كتابة دفعة **مرة واحدة** من الطابور.
 *
 * القاعدة والتفاصيل في `paymentTransaction` (`PaymentWrite.kt`) — والمسار المباشر
 * (`FirestoreRepo.addPayment`) بينادي نفس الدالة، فالحارس واحد على الاتنين.
 */
private suspend fun flushPayment(
    ref: com.google.firebase.firestore.DocumentReference,
    id: String,
    map: Map<String, Any?>
): Pair<PaymentOutcome, PaymentConflict?> =
    writePaymentOnce(Cloud.db(), ref, id, map).await()

class OutboxWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        // في نسخة القراءة فقط الشغل ده مالوش وجود: مفيش كتابة تتبعت.
        if (BuildConfig.READ_ONLY) return Result.success()
        if (!Cloud.configured) return Result.success()
        // السحابة مقفولة بالحصة: مفيش ولا بند بيتبعت في اللفة دي. الفحص قبل أي حاجة
        // تانية، فاللفة اللي بتوصل والقفل شغال بتخرج من غير ما تلمس الشبكة — بدل ما
        // تضرب على حساب مقفول وتعيد نفس الرفض.
        Outbox.clearExpiredPause()
        when (outboxStart(Outbox.pausedUntil, System.currentTimeMillis())) {
            is OutboxStart.Locked -> {
                // لو اللفة دي نفسها هي المحجوزة اللي فتحت بدري، الجدولة دي بتستبدلها
                // بواحدة على المعاد الصح؛ الطابور مابيتغيّرش في الحالتين.
                Outbox.schedule()
                return Result.success()
            }
            OutboxStart.Send -> Unit
        }
        val uid = try {
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
        } catch (e: Exception) {
            null
        }
        if (uid == null) return Result.retry()

        var failed = 0
        // السحابة قفلت في نص اللفة: مفيش فايدة من باقي البنود، كلهم هيرجعوا نفس الرفض.
        var locked = false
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
            // النسخة اللي بنبعتها. أي كتابة أحدث دخلت في الطابور في نفس اللحظة
            // بتزوّد الرقم، فمابنمسحهاش مع النجاح بتاع النسخة القديمة.
            val sentRev = item.optLong("rev", -1L)
            try {
                if (item.optBoolean(Outbox.DELETE) || fields.optBoolean(Outbox.DELETE)) {
                    // مسح مؤجّل: بيتنفذ على السحابة، وبعدها بس بيتشال من الطابور.
                    Cloud.db().document(Cloud.CLINIC_PATH).collection(collection).document(id)
                        .delete().await()
                    Outbox.removeIfUnchanged(collection, id, sentRev)
                    continue
                }
                // القيم بترجع من التخزين كـ JSONArray/JSONObject، وFirestore بيرفضهم:
                // زيارة ببنود كانت بتترفض للأبد والطابور بيعيد المحاولة بلا نهاية،
                // والتطبيق يقول «مستني يتبعت» والصفحة تشوف حاجة تانية. بنحوّلهم لنوع
                // Firestore بيفهمه (List/Map) قبل الإرسال.
                val map = mutableMapOf<String, Any?>()
                for (k in fields.keys()) map[k] = plain(fields.get(k))
                // نفس مستند العيادة اللي SettingsStore.write بيكتبه، عشان بند
                // إعدادات العيادة يتنفذ بدل ما يترفض كمعرّف فاضي.
                val doc = if (collection == "clinics" && id == "main2") {
                    Cloud.db().document(Cloud.CLINIC_PATH)
                } else Cloud.db().document(Cloud.CLINIC_PATH).collection(collection).document(id)
                if (item.optBoolean("patch")) {
                    @Suppress("UNCHECKED_CAST")
                    val upd = map.filterValues { it != null } as Map<String, Any>
                    try {
                        doc.update(upd).await()
                        Outbox.removeIfUnchanged(collection, id, sentRev)
                    } catch (e: Exception) {
                        // السجل اتمسح من مكان تاني (NOT_FOUND)، أو السيرفر رفض التعديل رد
                        // نهائي: البند بيتشال من الطابور بدل ما يعيد المحاولة للأبد أو
                        // يخلق السجل من جديد بحقول ناقصة.
                        if (terminalRefusal(e)) {
                            Outbox.removeIfUnchanged(collection, id, sentRev)
                            Outbox.recordRefusal(collection, id, item.optString("uid"), refusalCode(e))
                        } else {
                            // السبب بيتحفظ هنا كمان: الشاشة بتقرا آخر كود، ولو التعديل هو
                            // اللي ضرب بالقفل لازم تقول «الحد اليومي» مش سبب قديم.
                            Outbox.noteFailure(e)
                            if (quotaExhausted(refusalCode(e))) {
                                locked = true
                                break
                            }
                            failed++
                        }
                    }
                    continue
                }
                // **الدفعة مش كتابة عمياء** (مراجعة 29/12، فلوسه): جهازين على نفس
                // الحجز بيكتبوا نفس المستند، فالتاني كان بيمسح الأول من غير ما حد
                // يعرف. الكتابة بقت في transaction: موجود بنفس المبلغ ونفس اللي
                // سجّله = خلص خلاص؛ موجود بمبلغ تاني = المستند الأصلي مايتلمسش
                // وبيتكتب تعارض جنبه، والاتنين بيفضلوا في السجل.
                if (collection == "payments") {
                    val (outcome, conflict) = flushPayment(doc, id, map)
                    when (outcome) {
                        PaymentOutcome.WROTE, PaymentOutcome.ALREADY ->
                            Outbox.removeIfUnchanged(collection, id, sentRev)
                        PaymentOutcome.CONFLICT -> {
                            Outbox.removeIfUnchanged(collection, id, sentRev)
                            // **السؤال بيتسجل قبل ما الطابور يتفضّ.** لو السجل ده كان
                            // بيتشال مع البند، الدكتور كان بيخسر السؤال أول ما الطابور
                            // يخلص — وده بالظبط اللي طلبه مايحصلش.
                            conflict?.let { PaymentConflicts.add(applicationContext, it) }
                            Outbox.recordRefusal(collection, id, item.optString("uid"), "CONFLICT")
                            // ممنوع يكون صامت: الدكتور يعرف من جهازه إن فيه دفعة
                            // متعارضة مستنية قراره. من غير مبالغ — القرار في الشاشة.
                            NotifyGate.once(
                                applicationContext,
                                "conflict:" + id,
                                CONFLICT_GAP_MS,
                                "دفعة متعارضة",
                                "دفعة اتسجلت على نفس الحجز بمبلغ مختلف من جهاز تاني — راجع الحسابات",
                                "accounts"
                            )
                        }
                    }
                    continue
                }
                doc.set(map, SetOptions.merge()).await()
                Outbox.removeIfUnchanged(collection, id, sentRev)
            } catch (e: Exception) {
                // رفض نهائي: البند بيتشال ويتسجل مرفوض، مش يفضل يعيد المحاولة للأبد.
                if (terminalRefusal(e)) {
                    Outbox.removeIfUnchanged(collection, id, sentRev)
                    Outbox.recordRefusal(collection, id, item.optString("uid"), refusalCode(e))
                } else {
                    // السبب بيتحفظ عشان الشاشة تقول الحقيقة: قفل حصة ≠ نت واقف.
                    Outbox.noteFailure(e)
                    if (quotaExhausted(refusalCode(e))) {
                        locked = true
                        break
                    }
                    failed++
                }
            }
        }
        // السحابة مقفولة: القفل بيتسجل، واللفة الجاية بعد ما يخلص — مش كل ٣٠ ثانية
        // لحد ٥ ساعات. الطابور زي ما هو والكتابة تفضل QUEUED: مفيش حاجة بتتشال عشان
        // القفل، والجملة اللي على الشاشة هي جملة الحصة ([queuedLabel]).
        if (locked) {
            Outbox.pauseForQuota()
            Outbox.checkStuck(applicationContext)
            Outbox.schedule()
            return Result.success()
        }
        // بند دخل الطابور والشغل شغال: من غير المسحة دي بيفضل مستني حاجة تانية تصحّيه.
        // Outbox. صريحة: العامل كلاس لوحده، ودوال الـ object مش في نطاقه.
        if (failed == 0) Outbox.noteSent()
        if (failed == 0 && Outbox.pendingCount(uid) > 0) Outbox.schedule()
        // اللي فضل مستني: الدكتور يعرف، مش الشاشة تقول «مستنية تتبعت» للأبد.
        Outbox.checkStuck(applicationContext)
        return if (failed > 0) Result.retry() else Result.success()
    }
}

/** JSON من التخزين → نوع Firestore بيفهمه (Map/List)، وباقي القيم زي ما هي. */
internal fun plain(v: Any?): Any? = when (v) {
    null, JSONObject.NULL -> null
    is JSONObject -> {
        val m = mutableMapOf<String, Any?>()
        for (k in v.keys()) m[k] = plain(v.get(k))
        m
    }
    is JSONArray -> (0 until v.length()).map { plain(v.get(it)) }
    else -> v
}

/** بيستنى مهمة Firebase ويرجع نتيجتها، أو يرمي الاستثناء. */
internal suspend fun <T> com.google.android.gms.tasks.Task<T>.await(): T =
    suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) }
        addOnFailureListener { cont.resumeWithException(it) }
    }

/**
 * جملة الكتابة المستنية، من كود آخر فشل — دالة نقية عشان تتقاس من غير جهاز.
 *
 * «الحد اليومي خلص» و«النت واقف» حالتين مختلفتين، واللي بيشوفهم الدكتور واحد. النص
 * القديم كان بيقول «هيتبعت لما النت يرجع» في الحالتين، وده بيدوّره على عطل مش موجود.
 */
internal fun queuedLabel(code: String?): String = when (code) {
    QUOTA_EXHAUSTED_CODE -> "مستني السحابة تفتح — الحد اليومي خلص"
    else -> "هيتبعت لما النت يرجع"
}

package com.drbadr.myclinic.core

/**
 * الـpush بعد ما اتقصّر على الحقول المسموحة — دالة واحدة، بره أي كود أندرويد عشان
 * تتفحص باختبار وحدة من غير محاكي (زي [NotifyText]).
 *
 * **ليه الملف ده موجود:** قبل كده القرار كله كان جوه [Notify]، و[Notify] ملف بيلمس
 * `FirebaseMessagingService`، فمفيش اختبار وحدة بيقدر يشغّله. الحاجات اللي بتتقرر
 * هنا هي اللي بتحدد إشعار بيوصل ولا لأ، وهي بالظبط الحاجات اللي لازم تتفحص:
 *
 *  1. **الجهاز ده بتاع مين.** رسالة اتبعتت لحساب تاني ممنوع تظهر على الجهاز ده —
 *     وإلا اللي داخل بحساب مساعد بيشوف «حجز جديد» بتاع شغل الدكتور (SPEC 12.6،
 *     الحماية المزدوجة: المُرسل بيستثني، والجهاز كمان بيرفض).
 *  2. **نفس الحدث مرتين.** FCM بيبعت تاني، والشبكة بتعيد — والحدث الواحد ليه
 *     `eventId` ثابت، فالتاني بيتشال (SPEC 12.1: آخر ٢٠٠ معرّف).
 *  3. **مين يشوف النص التفصيلي.** النص الجاي في الـpayload بيتعرض بس على جهاز
 *     بيشوف فلوس؛ غير كده النص بيتبني على الجهاز من [NotifyText] بنفس مسار الحدث
 *     المحلي، فمبلغ في الـpayload مايقدرش يوصل لجهاز مساعد.
 *
 * ومفيش مفتاح تاني بيتقرا: القايمة البيضا هي اللي تحت، وأي حقل زيادة في الـpayload
 * بيتشال قبل أي قرار (فحص S12 في `gate/static_checks.py` بيقرا الملف ده).
 */
data class Push(
    val kind: String,
    val by: String,
    val eventId: String,
    val uid: String,
    val title: String,
    val body: String,
    /** رقم نسخة التطبيق اللي الرسالة اتبعتت له. `0` = الرسالة مالهاش نسخة. */
    val ver: Int,
    /** رابط تنبيه «فيه تحديث» — `https` بس، وطويل أو مش https = فاضي. */
    val url: String = "",
    /** معرّف اختبار الإشعار — فاضي في كل الرسايل العادية. */
    val probeId: String = ""
)

/** نتيجة القرار: تتعرض، ولا تتشال بسبب مكتوب. */
sealed interface PushDecision {
    data class Show(val title: String, val body: String) : PushDecision
    data class Drop(val reason: String) : PushDecision
}

object PushPayload {

    // **القايمة البيضا** — نفس الحقول اللي `gate/static_checks.py` بيسيبها.
    const val KEY_KIND = "kind"
    const val KEY_BY = "by"
    const val KEY_EVENT_ID = "eventId"
    const val KEY_UID = "uid"
    const val KEY_TITLE = "title"
    const val KEY_BODY = "body"

    /** معرّف الحدث في رسالة الـWorker المنشور (`data.id` = معرّف مستند الـoutbox). */
    const val KEY_ID = "id"

    /**
     * رقم النسخة اللي الرسالة اتبعتت لها — `versionCode` بتاع التطبيق.
     *
     * ليه: الرسالة ممكن توصل متأخرة (الجهاز كان مقفول، أو الرسالة اتعادت بعد تحديث).
     * لو التطبيق المثبّت أحدث من النسخة اللي الرسالة اتبعتت لها، التنبيه بيوصف
     * شاشة مش موجودة — والحدث نفسه اتعرض خلاص على النسخة الجديدة. بيتشال.
     *
     * **غيابه مش سبب شيل** (قرار ٢/١): رسالة من غير رقم نسخة بتتعرض عادي. الشيل
     * بيحتاج دليل، وغياب الحقل مش دليل على نسخة قديمة.
     */
    const val KEY_VER = "ver"

    /**
     * الاسم اللي الـWorker المنشور بيستخدمه (`data.versionCode`) — نص رقمي، وبيتحط
     * بس لو `^\d{1,10}$` والرقم ≤ ٢٬٠٠٠٬٠٠٠٬٠٠٠. [KEY_VER] فاضل كاسم قديم.
     */
    const val KEY_VERSION_CODE = "versionCode"

    /** رابط تنبيه التحديث (`https`، ≤ ٥٠٠ حرف). غير كده بيتشال. */
    const val KEY_URL = "url"

    /** معرّف اختبار الإشعار ([PushProbe]) — بيجي مع `kind == "test"` وبس. */
    const val KEY_PROBE_ID = "probeId"

    /** نوع تنبيه «فيه تحديث» — العلامة الأساسية، والرابط بيتبعت معاه. */
    const val KIND_UPDATE = "update"

    // أسباب الشيل — بتتكتب في سجل الحالة ([NotifyHealth]) عشان الشاشة تقول الحقيقة
    // بدل ما تفترض إن الإشعارات شغالة.
    const val DROP_NOT_SIGNED_IN = "not-signed-in"
    const val DROP_OTHER_ACCOUNT = "other-account"
    const val DROP_DUPLICATE = "duplicate"
    const val DROP_EMPTY = "empty"
    const val DROP_NEWER_INSTALLED = "newer-installed"

    /**
     * الـpayload كله بيتحول لهنا؛ الحقول اللي مش في القايمة البيضا مش موجودة أصلاً.
     *
     * [noteTitle] و[noteBody] هما `notification.title` و`notification.body` من الرسالة.
     * الـWorker المنشور بيبعت **notification + data**: النص في الـnotification،
     * والمعرّفات في الـdata. لو الرسالة data-only (زي مُرسل السكريبت القديم) النص
     * بييجي في الـdata زي الأول، والاتنين بيقروا بنفس الترتيب.
     */
    fun parse(
        data: Map<String, String>,
        noteTitle: String = "",
        noteBody: String = ""
    ): Push {
        // `ifBlank`/`orEmpty` مع بعض بيسيبوا نوع `String?` على بعض نسخ الكومبايلر،
        // والفروع الصريحة دي مالهاش تفسيرين.
        val rawId = data[KEY_EVENT_ID].orEmpty().trim()
        val eventId = if (rawId.isNotEmpty()) rawId else data[KEY_ID].orEmpty().trim()
        val rawTitle = data[KEY_TITLE].orEmpty().trim()
        val title = if (rawTitle.isNotEmpty()) rawTitle else noteTitle.trim()
        val rawBody = data[KEY_BODY].orEmpty().trim()
        val body = if (rawBody.isNotEmpty()) rawBody else noteBody.trim()
        val rawVer = data[KEY_VERSION_CODE].orEmpty()
        val verText = if (rawVer.isNotBlank()) rawVer else data[KEY_VER].orEmpty()
        return Push(
            kind = data[KEY_KIND].orEmpty().trim(),
            by = data[KEY_BY].orEmpty().trim(),
            // الـWorker بيسمّي معرّف الحدث `id`، والمُرسل القديم `eventId`. الاتنين
            // معناهم واحد: مفتاح منع التكرار.
            eventId = eventId,
            uid = data[KEY_UID].orEmpty().trim(),
            title = title,
            body = body,
            // مش رقم = صفر: الرسالة بتتعامل كأن مالهاش نسخة، وده «اعرض» مش «شيل».
            ver = version(verText),
            url = link(data[KEY_URL].orEmpty()),
            probeId = data[KEY_PROBE_ID].orEmpty().trim()
        )
    }

    /**
     * رقم النسخة: أرقام لاتينية الأول (على موبايل عربي الرقم ممكن يوصل «٢٣٨٩»)،
     * وبعدين شرطين زي الـWorker بالحرف: `^\d{1,10}$` والرقم ≤ ٢٬٠٠٠٬٠٠٠٬٠٠٠.
     * أي حاجة تانية = صفر = «مفيش نسخة» = الرسالة بتتعرض.
     */
    internal fun version(raw: String): Int {
        val t = Fmt.latinDigits(raw).trim()
        if (t.isEmpty() || t.length > 10 || !t.all { it in '0'..'9' }) return 0
        val v = t.toLongOrNull() ?: return 0
        return if (v in 0..2_000_000_000L) v.toInt() else 0
    }

    /**
     * رابط من الرسالة. **`https` بس، و≤ ٥٠٠ حرف** — نفس شرط الـWorker.
     *
     * ليه الشرط هنا كمان: الرابط ده بيتفتح على ضغطة المستخدم، والرسالة جاية من
     * برّه. `http` أو `intent:` أو `javascript:` في إشعار معناه إن أي حد يمسك مفتاح
     * الإرسال يقدر يفتح أي حاجة على تليفونه. مش https = مفيش رابط، والتطبيق بيرجع
     * لرابط التحميل المعتاد.
     */
    internal fun link(raw: String): String {
        val u = raw.trim()
        if (u.isEmpty() || u.length > 500) return ""
        if (!u.startsWith("https://")) return ""
        // `https://` لوحدها أو `https:///x` مش رابط.
        val host = u.removePrefix("https://").substringBefore('/')
        if (host.isBlank() || !host.contains('.')) return ""
        return u
    }

    /**
     * القرار.
     *
     * [deviceUid] حساب الجلسة على الجهاز ده (من [DeviceRegistry.cachedUid]) — فاضي
     * يعني مفيش حساب داخل، والجهاز ده ممنوع ياخد إشعار.
     * [canSeeMoney] نفس شرط [EventPoster]: المدير دايمًا، والمساعد لو معاه «الحسابات».
     * [seen] بيسأل [EventLog] إذا كان الـ`eventId` ده اتقال قبل كده.
     * [installedVersionCode] هو `versionCode` بتاع التطبيق المثبّت دلوقتي — بيتقارن
     * برقم النسخة في الرسالة ([Push.ver])، و`0` معناه «مالهاش نسخة» فمفيش مقارنة.
     */
    fun decide(
        push: Push,
        deviceUid: String,
        canSeeMoney: Boolean,
        seen: (String) -> Boolean,
        installedVersionCode: Int = 0
    ): PushDecision {
        if (deviceUid.isBlank()) return PushDecision.Drop(DROP_NOT_SIGNED_IN)
        // `uid` فاضي = المُرسل ماقالش لمين الرسالة. مش بنرميها: الإصدار القديم من
        // المُرسل مابيبعتهاش، والرمي كان معناه إن كل التنبيهات تقف بعد التحديث ده.
        if (push.uid.isNotBlank() && push.uid != deviceUid) {
            return PushDecision.Drop(DROP_OTHER_ACCOUNT)
        }
        if (push.eventId.isNotBlank() && seen(push.eventId)) {
            return PushDecision.Drop(DROP_DUPLICATE)
        }
        // **النسخة المثبّتة أحدث من الرسالة.** الرسالة بقت بتوصف شاشة عدّت.
        if (push.ver > 0 && installedVersionCode > push.ver) {
            return PushDecision.Drop(DROP_NEWER_INSTALLED)
        }
        val (fallbackTitle, fallbackBody) = NotifyText.forKind(push.kind, push.by)
        val (title, body) = if (canSeeMoney && push.title.isNotBlank() && push.body.isNotBlank()) {
            push.title to push.body
        } else {
            fallbackTitle to fallbackBody
        }
        if (body.isBlank()) return PushDecision.Drop(DROP_EMPTY)
        return PushDecision.Show(title, body)
    }
}

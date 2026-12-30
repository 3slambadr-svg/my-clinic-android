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
    val body: String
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

    // أسباب الشيل — بتتكتب في سجل الحالة ([NotifyHealth]) عشان الشاشة تقول الحقيقة
    // بدل ما تفترض إن الإشعارات شغالة.
    const val DROP_NOT_SIGNED_IN = "not-signed-in"
    const val DROP_OTHER_ACCOUNT = "other-account"
    const val DROP_DUPLICATE = "duplicate"
    const val DROP_EMPTY = "empty"

    /** الـpayload كله بيتحول لهنا؛ الحقول اللي مش في القايمة البيضا مش موجودة أصلاً. */
    fun parse(data: Map<String, String>): Push = Push(
        kind = data[KEY_KIND].orEmpty().trim(),
        by = data[KEY_BY].orEmpty().trim(),
        eventId = data[KEY_EVENT_ID].orEmpty().trim(),
        uid = data[KEY_UID].orEmpty().trim(),
        title = data[KEY_TITLE].orEmpty().trim(),
        body = data[KEY_BODY].orEmpty().trim()
    )

    /**
     * القرار.
     *
     * [deviceUid] حساب الجلسة على الجهاز ده (من [DeviceRegistry.cachedUid]) — فاضي
     * يعني مفيش حساب داخل، والجهاز ده ممنوع ياخد إشعار.
     * [canSeeMoney] نفس شرط [EventPoster]: المدير دايمًا، والمساعد لو معاه «الحسابات».
     * [seen] بيسأل [EventLog] إذا كان الـ`eventId` ده اتقال قبل كده.
     */
    fun decide(
        push: Push,
        deviceUid: String,
        canSeeMoney: Boolean,
        seen: (String) -> Boolean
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

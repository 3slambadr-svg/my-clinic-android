package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * استقبال push من المُرسل (Apps Script في حساب الدكتور — SPEC 12.9).
 *
 * الرسالة **data-only**: القايمة البيضا في [PushPayload] بس هي اللي بتتقرا، وأي حقل
 * تاني بيتم تجاهله حتى لو اللي بعت حطّه.
 *
 * **الملف ده مابيقررش أي حاجة من السحابة ومابيستناش الهوية ولا الموديل** — ده شرط
 * SPEC 12.2: الإشعار لازم يطلع والتطبيق مقفول، فكل اللي محتاجه موجود على الجهاز
 * (دور الحساب من [DeviceRegistry]، والحساب من الـprefs).
 *
 * القرارات (مين يستاهل، ومين يشوف تفاصيل) في [PushPayload] عشان تتفحص باختبار وحدة.
 * النص من [NotifyText]، والعرض في [NotificationCenter] — المكان الوحيد اللي بيطلع
 * إشعار. والحدث بيتسجل في [AlertLog] قبل العرض، عشان إذن مقفول ما يبقاش حدث ضاع.
 */
class Notify : FirebaseMessagingService() {

    companion object {
        /** نفس [NotificationCenter.CHANNEL_SYSTEM] بالمرجع مش بالنص — معرّف مكتوب
         *  بالإيد هنا بيفضل بيبعت على القناة القديمة بعد أي تغيير في المعرّف
         *  (`AlertLog` بيبني إشعاره بالثابت ده). */
        const val CHANNEL_ID = NotificationCenter.CHANNEL_SYSTEM
        const val CHANNEL_NAME = "أحداث العيادة"

        fun ensureChannel(ctx: Context) = NotificationCenter.ensureChannels(ctx)

        /** النص المسموح — دالة واحدة، عشان الفحص الثابت يقدر يقراها. */
        fun textFor(kind: String, by: String): Pair<String, String> = NotifyText.forKind(kind, by)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // نسخة القراءة فقط مابتنبّهش: التطبيق اللي على تليفونه هو اللي بيبعت التنبيهات،
        // ولو النسختين نبّهوا هو هيشوف نفس التنبيه مرتين على نفس الحجز.
        if (BuildConfig.READ_ONLY) return
        val push = PushPayload.parse(message.data)
        val canSeeMoney = DeviceRegistry.role(this) == Role.ADMIN || DeviceRegistry.canSeeAccounts(this)
        val verdict = PushPayload.decide(
            push = push,
            deviceUid = DeviceRegistry.cachedUid(this),
            canSeeMoney = canSeeMoney,
            seen = { EventLog.wasSeen(this, it) }
        )
        when (verdict) {
            is PushDecision.Drop -> {
                // **الشيل بيتسجل.** إشعار ضاع من غير أثر هو اللي خلى الشاشة تقول
                // «شغال» والتنبيهات واقفة. الشاشة بتعرض آخر سبب بالحرف.
                NotifyHealth.pushDropped(this, verdict.reason)
            }
            is PushDecision.Show -> {
                // الـ`eventId` بيتقفل قبل العرض: FCM بيبعت تاني، والحدث الواحد بيتقال
                // مرة واحدة (SPEC 12.1). المفتاح نفسه اللي [EventFeed] بيستعمله.
                if (push.eventId.isNotBlank()) EventLog.markSeen(this, push.eventId)
                NotifyHealth.pushReceived(this)
                NotificationCenter.event(this, push.kind, push.by, verdict.title to verdict.body)
            }
        }
    }

    /**
     * توكن جديد: بيتسجل في السحابة على طول، من غير انتظار فتح التطبيق.
     * FCM بيغيّر التوكن لوحده (إعادة تركيب، مسح بيانات، استعادة نسخة) — ولو ده حصل
     * والتوكن القديم فضل في السحابة، التنبيه بيروح لجهاز مش موجود.
     */
    override fun onNewToken(token: String) {
        if (BuildConfig.READ_ONLY) return
        DeviceRegistry.onToken(this, token)
    }

    /**
     * FCM نفسه بيقول إن فيه رسايل بُعتت وماتوصلتش (الجهاز كان مقفول أو مقطوع أكتر
     * من الـTTL). مفيش نص ضاع نعرضه، بس الحقيقة دي بتتسجل: من غيرها الشاشة بتفضل
     * تقول «آخر إشعار» والحدث الحقيقي عدّى.
     */
    override fun onDeletedMessages() {
        NotifyHealth.pushDropped(this, "lost")
    }
}

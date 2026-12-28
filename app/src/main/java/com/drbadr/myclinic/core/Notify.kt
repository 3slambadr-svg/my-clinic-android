package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * استقبال push من المُرسل (Apps Script في حساب الدكتور — SPEC 12.9).
 *
 * الرسالة **data-only**: مفيش فيها اسم مريض ولا مبلغ، وده مش تفضيل — ده شرط.
 * الحقول المسموحة: `kind` (booking | payment | event) و`by` (اسم اللي سجّل).
 * أي حقل تاني بيتم تجاهله، حتى لو اللي بعت حطّه.
 *
 * النص بيتبني في [NotifyText]، والعرض في [NotificationCenter] — المكان الوحيد اللي
 * بيطلع إشعار. والحدث بيتسجل في [AlertLog] قبل العرض، عشان إذن مقفول ما يبقاش
 * حدث ضاع.
 */
class Notify : FirebaseMessagingService() {

    companion object {
        /** لازم يطابق [NotificationCenter.CHANNEL_SYSTEM] — القناة اللي الشاشة بتختبرها. */
        const val CHANNEL_ID = "system"
        const val CHANNEL_NAME = "أحداث العيادة"

        fun ensureChannel(ctx: Context) = NotificationCenter.ensureChannels(ctx)

        /** النص المسموح — دالة واحدة، عشان الفحص الثابت يقدر يقراها. */
        fun textFor(kind: String, by: String): Pair<String, String> = NotifyText.forKind(kind, by)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // نسخة القراءة فقط مابتنبّهش: التطبيق اللي على تليفونه هو اللي بيبعت التنبيهات،
        // ولو النسختين نبّهوا هو هيشوف نفس التنبيه مرتين على نفس الحجز.
        if (BuildConfig.READ_ONLY) return
        val kind = message.data["kind"].orEmpty()
        val by = message.data["by"].orEmpty()
        // **الـpush بيقول التفاصيل اللي جواه** — مش نص عام بيحيل للتطبيق
        // (قراره 28/12 23:34). الحقول اختيارية: اللي جاي بيتقال، واللي مش جاي
        // بيتخطى — مفيش نص عام بدل المعلومة.
        //
        // **الفلتر (مراجعة 29/12):** النص الجاي في الـpayload مش بتاعنا — اللي ماسك
        // مفتاح FCM يقدر يحط أي جملة على كل موبايل في العيادة. والجهاز اللي مابيشوفش
        // فلوس (مساعد من غير «الحسابات») مايتعرضلهوش نص جاي من بره خالص: بيتبني له
        // النص على الجهاز من [NotifyText] بنفس مسار الحدث المحلي. النتيجة إن أي
        // مبلغ في الـpayload مابيوصلش لجهاز مساعد، حتى لو حد بعته.
        val canSeeMoney = DeviceRegistry.role(this) == Role.ADMIN || DeviceRegistry.canSeeAccounts(this)
        val title = message.data["title"].orEmpty()
        val body = message.data["body"].orEmpty()
        val log = if (canSeeMoney && body.isNotBlank()) {
            title.ifBlank { "تحديث في العيادة" } to body
        } else null
        NotificationCenter.event(this, kind, by, log)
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
}

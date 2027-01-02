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
        // **«فيه تحديث» قبل أي معالجة** (عقد الـWorker: `kind == "update"`): القرار
        // كله هناك — هل النسخة أحدث، والتطبيق في المقدمة ولا لأ، والإذن مقفول ولا
        // لأ. بترجّع `false` لأي نوع تاني، فالسطر آمن في الأول.
        if (UpdateWatch.onPush(applicationContext, message.data)) return
        // الـWorker بيبعت `notification` (النص) + `data` (المعرّفات). النص بيتاخد من
        // الـnotification، والمعرّف من الـdata — والرسالة اللي كلها في الـdata
        // (المُرسل القديم) بتشتغل زي الأول.
        val push = PushPayload.parse(
            message.data,
            noteTitle = message.notification?.title.orEmpty(),
            noteBody = message.notification?.body.orEmpty()
        )
        // **اختبار الإشعار:** «وصل» معناها إن الرسالة عدّت على FCM ووصلت الجهاز،
        // مش إنها اتعرضت — فالتأكيد قبل أي قرار عرض أو شيل.
        if (push.kind == NotifyText.KIND_TEST && push.probeId.isNotBlank()) {
            // **اختبار:** بيثبت إن الرسالة وصلت وخلاص. مفيش إشعار بيتعرض ومفيش حدث
            // بيتسجل في سجل التنبيهات — الدكتور بيسأل «وصلت؟»، مش عايز تنبيه تجريبي
            // على تليفونه كل ما يدوس «جرّب».
            PushProbe.noteDelivered(this, push.probeId)
            NotifyHealth.pushReceived(this)
            return
        }
        val canSeeMoney = DeviceRegistry.role(this) == Role.ADMIN || DeviceRegistry.canSeeAccounts(this)
        val verdict = PushPayload.decide(
            push = push,
            deviceUid = DeviceRegistry.cachedUid(this),
            canSeeMoney = canSeeMoney,
            seen = { EventLog.wasSeen(this, it) },
            // نسخة التطبيق المثبّت على الجهاز ده: رسالة اتبعتت لنسخة أقدم بقت
            // بتوصف شاشة عدّت، وبتتشال. والرسالة اللي مالهاش رقم نسخة بتتعرض.
            installedVersionCode = BuildConfig.VERSION_CODE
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
                // الوسم = معرّف الحدث (`data.id` من الـWorker): نفس الحدث اللي الخدمة
                // الحية عرضته بيتستبدل بدل ما يظهر مرتين.
                NotificationCenter.event(
                    this, push.kind, push.by, verdict.title to verdict.body,
                    tag = push.eventId,
                    // تنبيه «فيه تحديث»: الضغطة بتفتح الرابط اللي في الرسالة (لو
                    // موجود وhttps)، وإلا مسار التطبيق المعتاد.
                    openUrl = if (push.kind == PushPayload.KIND_UPDATE) push.url else ""
                )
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
        // **«فيه تحديث» قبل أي معالجة** (عقد الـWorker: `kind == "update"`): القرار
        // كله هناك — هل النسخة أحدث، والتطبيق في المقدمة ولا لأ، والإذن مقفول ولا
        // لأ. بترجّع `false` لأي نوع تاني، فالسطر آمن في الأول.
        // `onNewToken` مالوش رسالة — مفيش `data` يتفحص هنا. تنبيه «فيه تحديث»
        // بيتقرر في `onMessageReceived` بس، اللي عنده الرسالة فعلًا.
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

package com.drbadr.myclinic.core

/**
 * سجل الأخطاء واحد لكل العملية، مش واحد لكل اللي بيكتب فيه.
 *
 * [Diagnostics] كانت بتتعمل من جديد في `SyncWorker` و `BackupWorker`، وكل واحدة
 * بتكتب في قايمة خاصة بيها وترميها بعد الشغل. يعني كل فشل من ناحية الخدمة —
 * مزامنة وقعت، نسخة درايف فشلت، فحص الأعطال الدوري — كان بيتكتب في حاجة
 * مالهاش قارئ، وشاشة «سجل الأخطاء» تفضل نضيفة والدكتور يفتكر إن مفيش مشكلة.
 *
 * من غير Compose هنا عن قصد: الخدمات بتوصل للسجل ده من غير واجهة.
 */
object Diag {

    /** نفس الخطأ مابيتقالش تاني قبل ٦ ساعات: عطل واحد مش خمسين إشعار. */
    private const val ALERT_GAP_MS = 6L * 60L * 60L * 1000L

    val instance = Diagnostics()

    /** السياق اللي الإشعار بيطلع منه — بيتحدد مرة عند الإقلاع ([com.drbadr.myclinic.MyClinicApp]). */
    @Volatile
    private var app: android.content.Context? = null

    fun attach(context: android.content.Context) {
        app = context.applicationContext ?: context
    }

    /**
     * سطر في سجل الأخطاء، و— لما [alert] — إشعار للمدير كمان.
     *
     * ليه [alert] اختياري مش لكل سطر: السجل بيشيل أحداث عادية (قفل تلقائي، بصمة
     * اتشغلت، «مفيش حساب مسجّل»). اللي يستاهل إشعار هو **عطل**: قراية فشلت، كتابة
     * اترفضت، الشاشة وقعت. اللي بيقول إنه عطل هو اللي بيكتب `alert = true`، مش
     * تخمين من نص الرسالة.
     *
     * والمفتاح بالبوابة مش بالنص: عشر رسائل من نفس البوابة = إشعار واحد.
     */
    fun record(
        guard: String,
        cause: String,
        action: String,
        account: String = "—",
        alert: Boolean = false
    ) {
        instance.record(guard, cause, action, account)
        if (!alert) return
        val ctx = app ?: return
        // علامة للفحص الدوري: التنبيه اللي فوق بيتبعت ساعتها، لكن لو الإذن كان مقفول
        // (أو العملية اتقتلت قبل العرض) الحدث كان بيضيع. الفحص كل نص ساعة بيقوله تاني.
        HealthState.noteError(ctx, Guards.label(guard))
        NotifyGate.once(
            ctx,
            "err:" + guard,
            ALERT_GAP_MS,
            "خطأ في التطبيق",
            "حصل خطأ في " + Guards.label(guard) + " — افتح سجل الأخطاء",
            "diagnostics"
        )
    }
}

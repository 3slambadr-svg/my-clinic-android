package com.drbadr.myclinic.core

import com.drbadr.myclinic.BuildConfig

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

    /** علامة حاجز الكتابة في السحابة — منفصلة عن علامة الإشعار. */
    private const val PREFS_CLOUD = "clinic_diag_cloud"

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
        // ونفس العطل في سجل التنبيهات اللي في السحابة، عشان تلجرام يبعته زي باقي التنبيهات.
        cloudError(ctx, guard)
    }

    /**
     * العطل في سجل التنبيهات اللي في السحابة كمان ([Audit]).
     *
     * ليه: سكريبت تلجرام بيقرا أحداث السجل من السحابة، والخطأ كان بيتكتب على التليفون
     * وبس — فالدكتور مايعرفش إن فيه عطل غير لو فتح التطبيق بنفسه.
     *
     * **كل حاجة هنا ملفوفة ومابتطلعش استثناء:** السجل المحلي والإشعار كتبوا خلاص فوق،
     * والكتابة دي **زيادة** عليهم. مفيش حساب داخل، أو مفيش نت، أو السحابة مش متظبطة؟
     * بنسكت — الخطأ نفسه مابيتأثرش.
     */
    private fun cloudError(ctx: android.content.Context, guard: String) {
        try {
            if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
            // الخدمات بتبدأ العملية من غير Activity، فمفيش حاجة بتتأكد إن السحابة
            // اتهيّأت. `Cloud.init` آمنة للنداء المتكرر.
            if (!Cloud.isReady() && !Cloud.init(ctx)) return
            val uid = when (val a = AuthGate.current()) {
                is CloudAuth.SignedIn -> a.uid
                else -> ""
            }
            if (uid.isBlank()) return
            // نفس قاعدة الإشعار المحلي: عطل واحد مش خمسين. من غير الحاجز ده كل جولة
            // مزامنة فاشلة كانت هتكتب حدث وتبعت رسالة على تلجرام.
            if (!dueForCloud(ctx, guard)) return
            // الاسم من الهوية المحفوظة على الجهاز — من غير قراية سحابة على مسار خطأ.
            // فاضي مسموح: الحدث بيتكتب من غير اسم بدل ما يتبلع.
            val by = IdentityCache.load(ctx, uid)
                ?.let { it.name.ifBlank { it.email } }
                .orEmpty()
            Audit.writeError(uid, by, guard, Guards.label(guard))
        } catch (e: Exception) {
            // ممنوع: الكتابة في السحابة توقف التطبيق أو ترمي على مسار الخطأ.
        }
    }

    /**
     * مرة كل [ALERT_GAP_MS] لكل بوابة — والعلامة بتتكتب قبل المحاولة، زي [NotifyGate.once].
     *
     * ليه حاجز تاني غير حاجز الإشعار: ده بيحكم على الكتابة في السحابة، والإشعار محصور
     * على جهاز المدير ([NotifyGate.once] بترجع قبل أي حاجة لو الجهاز مش بتاعه). تليفون
     * المساعد لازم يبلّغ بعطله هو كمان.
     */
    private fun dueForCloud(ctx: android.content.Context, guard: String): Boolean {
        val p = ctx.getSharedPreferences(PREFS_CLOUD, android.content.Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val last = p.getLong(guard, 0L)
        if (last > 0L && now - last < ALERT_GAP_MS) return false
        p.edit().putLong(guard, now).apply()
        return true
    }
}

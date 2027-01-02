package com.drbadr.myclinic.core

// **الملف ده نضيف من أندرويد بالكامل** (قاعدة الدكتور ٢/١ ١٦:٢١): مفيش `import android.*`
// ولا `Context` ولا `BuildConfig`. القرار كله دوال نقية بتاخد [FirstRunEvidence] وترجّع
// حالة — فبيتفحص باختبار وحدة من غير جهاز، والقراءة من النظام نفسها في
// `ui/FirstRunDevice.kt` (طبقة الشاشة).


/**
 * «أول مرة» — الخطوات، وحالتها، واللي بيتحفظ منها.
 *
 * **القاعدة اللي الملف ده كله متبني عليها: الحالة بتتقري من النظام، مش من علامة
 * محفوظة.** العلامة المحفوظة معناها «الدكتور داس الزرار»، ومش معناها «الصلاحية
 * شغالة». الفرق مش نظري: إذن الإشعارات بيتقفل من إعدادات الموبايل بعد ما يتاخد،
 * وقناة من التلاتة بتتقفل لوحدها، ودرايف بيرجّع «مش متوصل» لما الموافقة تنتهي،
 * والبطارية بترجع تقتل الخدمة لما التحديث يمسح الاستثناء.
 *
 * **وكل فحص بيرجّع تلات احتمالات، مش `true/false`** ([Probe]):
 *   - [Probe.OK]: اتأكدنا إنه مفتوح.
 *   - [Probe.BLOCKED]: اتأكدنا إنه مقفول.
 *   - [Probe.UNKNOWN]: **مش قادرين نعرف** — ودي بتتقال بالحرف، مش بتتحسب «تم» ومش
 *     بتتحسب «ناقص». التشغيل التلقائي بتاع الشركات هو الحالة اللي مالهاش API عام
 *     خالص، فحالته `UNKNOWN` **دايمًا**؛ اللي بنعمله إننا بنفتح شاشته.
 *
 * واللي بيتحفظ هنا تلات حاجات بس:
 *   - `seen`: الشاشة ظهرت مرة، فما تتفتحش لوحدها تاني.
 *   - `skip_<step>`: الدكتور قال «مش دلوقتي» — الخطوة تفضل ظاهرة، بس مابنفتحش
 *     الشاشة على وشه تاني بسببها.
 *   - `opened_<step>`: إن شاشة الخطوة اللي مالهاش تأكيد اتفتحت (للعرض بس، مش حكم).
 *
 * والخطوة اللي حالتها [StepStatus.DONE] مابتتسألش تاني، واللي اتقفلت بعد كده بترجع
 * [StepStatus.MISSING] لوحدها من غير ما حد يمسح حاجة.
 */
enum class FirstRunStep(val id: String, val title: String, val why: String) {
    NOTIFICATIONS(
        "notifications",
        "إذن الإشعارات",
        "عشان التنبيهات توصل والتطبيق مقفول."
    ),
    CHANNEL(
        "channel",
        "الإشعارات مش مكتومة",
        "عشان ما يبقاش الإذن مفتوح والقناة مقفولة."
    ),
    DELIVERY(
        "delivery",
        "اختبار التوصيل",
        "إشعار حقيقي بيتبعت ويرجع — الشاشة بتقول «وصل» لما يوصل فعلًا."
    ),
    BATTERY(
        "battery",
        "استثناء البطارية",
        "عشان النظام ما يوقّفش التطبيق في الخلفية."
    ),
    BACKGROUND(
        "background",
        "القيود في الخلفية",
        "عشان أندرويد ما يمنعش التطبيق من الشغل وهو مقفول."
    ),
    AUTOSTART(
        "autostart",
        "التشغيل التلقائي",
        "شاشة الموبايل اللي بتسمح للتطبيق يقوم لوحده بعد القفل."
    ),
    LOCK(
        "lock",
        "القفل والبصمة",
        "عشان محدش يفتح بيانات المرضى غيرك."
    ),
    DRIVE(
        "drive",
        "ربط درايف",
        "عشان يبقى فيه نسخة احتياطية بره الموبايل."
    ),
    THEME(
        "theme",
        "الثيم",
        "نهار ولا ليل — زي ما يريحك."
    );

    companion object {
        fun of(id: String): FirstRunStep? = values().firstOrNull { it.id == id }
    }
}

/** نتيجة فحص واحدة: اتأكدنا إنه مفتوح، اتأكدنا إنه مقفول، أو مش قادرين نعرف. */
enum class Probe { OK, BLOCKED, UNKNOWN }

/**
 * حالة الخطوة زي ما الشاشة وصف الإعدادات بيعرضوها.
 *
 * [UNAVAILABLE] مش [MISSING]: موبايل من غير بصمة مش «ناقص» — ده «مش موجود على
 * الجهاز»، وماينفعش يفضل يقول للدكتور إن عليه حاجة يعملها وهو مش قادر.
 *
 * [UNKNOWN] مش «تم» ومش «ناقص»: مفيش طريقة نتأكد، والحكم عند الدكتور.
 */
enum class StepStatus { DONE, MISSING, SKIPPED, UNAVAILABLE, UNKNOWN }

/**
 * اللي النظام بيقوله دلوقتي. كل حقل مقروء من الجهاز في نفس اللحظة، ومفيش حقل معناه
 * «الدكتور داس قبل كده».
 */
data class FirstRunEvidence(
    /** `POST_NOTIFICATIONS` (أندرويد ١٣+) و`areNotificationsEnabled`. */
    val notifications: Probe = Probe.UNKNOWN,
    /** `getNotificationChannel(id).importance >= IMPORTANCE_DEFAULT` للتلات قنوات. */
    val channel: Probe = Probe.UNKNOWN,
    /**
     * اختبار التوصيل: `OK` لما آخر اختبار حقيقي رجع `delivered = true`، و`BLOCKED`
     * لما الاختبار فشل أو لسه ماتعملش. **ده الحقل الوحيد اللي مصدره قياس مسجّل مش
     * قراءة حيّة** — التوصيل مفيش API بيقيسه من غير ما نبعت إشعار ونستناه.
     */
    val delivery: Probe = Probe.UNKNOWN,
    /** `PowerManager.isIgnoringBatteryOptimizations`. */
    val battery: Probe = Probe.UNKNOWN,
    /** `ActivityManager.isBackgroundRestricted` (أندرويد ٩+؛ قبله مفيش قيود). */
    val background: Probe = Probe.UNKNOWN,
    /** التشغيل التلقائي: مفيش API عام — بيفضل [Probe.UNKNOWN] دايمًا. */
    val autostart: Probe = Probe.UNKNOWN,
    val biometricUsable: Boolean = false,
    val biometricHardware: Boolean = false,
    /** القفل بالبصمة مفعّل في التطبيق للحساب اللي داخل. */
    val lock: Boolean = false,
    val drive: Probe = Probe.UNKNOWN,
    val theme: Probe = Probe.UNKNOWN
)

/**
 * القرار كله دوال نقية: بتاخد [FirstRunEvidence] وترجّع حالة. مفيش `Context` هنا،
 * فالقرار بيتفحص باختبار وحدة من غير جهاز — وده اللي بيخلي «اتقفلت الصلاحية بعد ما
 * كانت مفتوحة» سطر بيتقاس، مش كلام في تعليق.
 */
object FirstRunPlan {

    val STEPS: List<FirstRunStep> = FirstRunStep.values().toList()

    private fun tri(p: Probe, skipped: Boolean): StepStatus = when (p) {
        Probe.OK -> StepStatus.DONE
        Probe.UNKNOWN -> if (skipped) StepStatus.SKIPPED else StepStatus.UNKNOWN
        Probe.BLOCKED -> if (skipped) StepStatus.SKIPPED else StepStatus.MISSING
    }

    fun status(step: FirstRunStep, ev: FirstRunEvidence, skipped: Boolean): StepStatus = when (step) {
        FirstRunStep.NOTIFICATIONS -> tri(ev.notifications, skipped)
        FirstRunStep.CHANNEL -> tri(ev.channel, skipped)
        FirstRunStep.DELIVERY -> tri(ev.delivery, skipped)
        FirstRunStep.BATTERY -> tri(ev.battery, skipped)
        FirstRunStep.BACKGROUND -> tri(ev.background, skipped)
        // مفيش فحص ممكن: الشاشة بتتفتح، والحكم عند الدكتور.
        FirstRunStep.AUTOSTART -> if (skipped) StepStatus.SKIPPED else StepStatus.UNKNOWN
        FirstRunStep.LOCK -> when {
            ev.lock && ev.biometricUsable -> StepStatus.DONE
            !ev.biometricHardware -> StepStatus.UNAVAILABLE
            skipped -> StepStatus.SKIPPED
            else -> StepStatus.MISSING
        }
        FirstRunStep.DRIVE -> tri(ev.drive, skipped)
        FirstRunStep.THEME -> tri(ev.theme, skipped)
    }

    fun statuses(ev: FirstRunEvidence, skipped: (FirstRunStep) -> Boolean): Map<FirstRunStep, StepStatus> =
        STEPS.associateWith { status(it, ev, skipped(it)) }

    /** اللي لسه ناقص فعلًا — هو اللي العداد بيقوله والصف في الإعدادات بيفضل ظاهر بسببه. */
    fun missing(ev: FirstRunEvidence, skipped: (FirstRunStep) -> Boolean): List<FirstRunStep> =
        STEPS.filter { status(it, ev, skipped(it)) == StepStatus.MISSING }

    /** اللي مفيش طريقة نتأكد منه — بيتقال في العداد، ومابيتحسبش ناقص ولا تم. */
    fun unverified(ev: FirstRunEvidence, skipped: (FirstRunStep) -> Boolean): List<FirstRunStep> =
        STEPS.filter { status(it, ev, skipped(it)) == StepStatus.UNKNOWN }

    fun doneCount(ev: FirstRunEvidence, skipped: (FirstRunStep) -> Boolean): Int =
        STEPS.count { status(it, ev, skipped(it)) == StepStatus.DONE }

    /**
     * الشاشة تتفتح لوحدها أول فتح؟ — الدكتور ٢ يناير ٢٠٢٧: «أول ما التطبيق يفتح يطلب ده».
     *
     * لأ في تلات حالات، وكل واحدة ليها سبب:
     *   - ظهرت قبل كده: «مرة واحدة عند أول فتح وبعدها صف في الإعدادات».
     *   - مفيش ناقص: شاشة بتفتح على «كله تمام» بتعلّم الدكتور يتخطاها. والخطوة اللي
     *     مفيش تأكيد ليها (التشغيل التلقائي) **مابتفتحش الشاشة لوحدها** — بنفتحها
     *     لما يكون فيه حاجة ناقصة فعلًا، مش عشان حاجة مش عارفينها.
     *   - البناء التجريبي: نفس سبب `NotifyAsk.shouldAsk` — اللينز بتشغّل بناء demo
     *     وبتفتح التطبيق عشرات المرات، وشاشة أول مرة كانت هتقلب كل خطوة في البوابة
     *     لشاشة تانية. البناء اللي بيتسلّم هو اللي بيشوفها.
     * والقفل: مش بنفتحها ورا شاشة القفل — بتستنى أول ما الدكتور يفتح بنفسه.
     */
    fun shouldOpenOnLaunch(
        ev: FirstRunEvidence,
        skipped: (FirstRunStep) -> Boolean,
        seen: Boolean,
        demo: Boolean,
        locked: Boolean
    ): Boolean = !seen && !demo && !locked && missing(ev, skipped).isNotEmpty()

    /** سطر الصف في الإعدادات: كام خلص وكام لسه، واللي مش قادر أتأكد منه. */
    fun rowHint(ev: FirstRunEvidence, skipped: (FirstRunStep) -> Boolean): String {
        val miss = missing(ev, skipped).size
        val done = doneCount(ev, skipped)
        val unsure = unverified(ev, skipped).size
        return when {
            miss == 0 && unsure == 0 -> "خلصت ${STEPS.size} خطوات. مفيش حاجة ناقصة."
            miss == 0 -> "خلصت $done من ${STEPS.size} — وفيه $unsure مش قادر أتأكد منه."
            unsure == 0 -> "خلصت $done من ${STEPS.size} — فاضل $miss."
            else -> "خلصت $done من ${STEPS.size} — فاضل $miss، و$unsure مش قادر أتأكد منه."
        }
    }

    /** اللي مش هيشتغل لو الخطوة دي لسه ناقصة. بالحرف، من غير تهويل. */
    fun consequence(step: FirstRunStep): String = when (step) {
        FirstRunStep.NOTIFICATIONS ->
            "الإشعارات مش هتوصل خالص — التنبيهات هتفضل جوه التطبيق بس."
        FirstRunStep.CHANNEL ->
            "الإذن مفتوح، بس الإشعارات مكتومة — مش هتسمعها."
        FirstRunStep.DELIVERY ->
            "مش عارفين إن الإشعارات بتوصل على التليفون ده — لسه ماتجربتش."
        FirstRunStep.BATTERY ->
            "التنبيهات ممكن تتأخر أو تقف لما التطبيق يبقى مقفول."
        FirstRunStep.BACKGROUND ->
            "أندرويد ممكن يمنع التطبيق من الشغل في الخلفية، فالمزامنة والتنبيهات يقفوا."
        FirstRunStep.AUTOSTART ->
            "التطبيق ممكن ما يقومش لوحده بعد ما الموبايل يتقفل."
        FirstRunStep.LOCK ->
            "التطبيق هيفتح من غير بصمة — أي حد ماسك الموبايل يشوف المرضى."
        FirstRunStep.DRIVE ->
            "النسخ الاحتياطي على درايف مش هيشتغل. النسخ على الموبايل شغال."
        FirstRunStep.THEME ->
            "التطبيق هيمشي على وضع الموبايل (نهار/ليل) زي ما هو."
    }

    /** نص الحالة اللي بيتطبع جنب العنوان. */
    fun statusText(status: StepStatus): String = when (status) {
        StepStatus.DONE -> "تم ✓"
        StepStatus.MISSING -> "ناقص"
        StepStatus.SKIPPED -> "متخطّى"
        StepStatus.UNAVAILABLE -> "مش متاح على الجهاز"
        StepStatus.UNKNOWN -> "مش متأكد"
    }
}

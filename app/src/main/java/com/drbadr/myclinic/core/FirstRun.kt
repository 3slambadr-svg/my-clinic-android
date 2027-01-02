package com.drbadr.myclinic.core

import android.app.ActivityManager
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.biometric.BiometricManager
import androidx.core.app.NotificationManagerCompat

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

/**
 * اللي بيتحفظ: ظهرت، ومين اتخطى، ومين اتفتحت شاشته. مفيش «خلصت» — خلاصتها بتتقري
 * من [FirstRunSystem] كل مرة.
 */
object FirstRunStore {

    private const val PREFS = "clinic_first_run"
    private const val K_SEEN = "seen"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun seen(ctx: Context): Boolean = prefs(ctx).getBoolean(K_SEEN, false)

    fun markSeen(ctx: Context) {
        prefs(ctx).edit().putBoolean(K_SEEN, true).apply()
    }

    private fun kSkip(step: FirstRunStep) = "skip_" + step.id

    fun skipped(ctx: Context, step: FirstRunStep): Boolean = prefs(ctx).getBoolean(kSkip(step), false)

    fun setSkipped(ctx: Context, step: FirstRunStep, on: Boolean) {
        prefs(ctx).edit().putBoolean(kSkip(step), on).apply()
    }

    /** الخطوة اللي مفيش تأكيد ليها: «شاشتها اتفتحت». */
    private fun kOpened(step: FirstRunStep) = "opened_" + step.id

    fun opened(ctx: Context, step: FirstRunStep): Boolean = prefs(ctx).getBoolean(kOpened(step), false)

    fun markOpened(ctx: Context, step: FirstRunStep) {
        prefs(ctx).edit().putBoolean(kOpened(step), true).apply()
    }

    /** مسح كل حاجة — للفحص ولإعادة العرض من الأول. */
    fun clear(ctx: Context) {
        prefs(ctx).edit().clear().apply()
    }
}

/**
 * قراءة الحقيقة من النظام، وفتح شاشاته. كل حاجة هنا ليها مقابل في أندرويد، ومفيش
 * استنتاج: `isIgnoringBatteryOptimizations` بتقول الحقيقة، و`isBackgroundRestricted`
 * بتقول الحقيقة، و`canAuthenticate` بتقول الحقيقة، و`DriveAuth.connected` بتقول
 * الحقيقة. واللي مالهاش مقابل — زي التشغيل التلقائي — بترجع [Probe.UNKNOWN].
 */
object FirstRunSystem {

    /** إعدادات التطبيق المخزّنة على الجهاز (`clinic` زي باقي التطبيق). */
    private const val APP_PREFS = "clinic"

    private val CHANNELS = listOf(
        NotificationCenter.CHANNEL_BOOKINGS,
        NotificationCenter.CHANNEL_PAYMENTS,
        NotificationCenter.CHANNEL_SYSTEM
    )

    /**
     * الإشعارات: الإذن **و** إن التطبيق مش مقفول من إعدادات النظام.
     *
     * الاتنين مقروئين دايمًا، فمفيش حالة «مش عارف» هنا.
     */
    fun notifications(ctx: Context): Probe {
        val granted = NotifyAsk.granted(ctx)
        val enabled = runCatching { NotificationManagerCompat.from(ctx).areNotificationsEnabled() }
            .getOrDefault(false)
        return if (granted && enabled) Probe.OK else Probe.BLOCKED
    }

    /**
     * القنوات التلاتة: مقفولة، مفتوحة، ولا لسه ماتعملتش.
     *
     * القناة اللي مش موجودة بترجع `UNKNOWN` — مش «مقفولة». ده مش تفصيلة: القنوات
     * بتتعمل أول ما التطبيق يبعت أول إشعار، وقبل كده `getNotificationChannel` بترجع
     * `null`، وقراءتها «مقفولة» كانت هتطلع إنذار كدب.
     */
    fun channels(ctx: Context): Probe {
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return Probe.UNKNOWN
        var unknown = false
        for (id in CHANNELS) {
            val ch = runCatching { mgr.getNotificationChannel(id) }.getOrNull()
            if (ch == null) {
                unknown = true
                continue
            }
            if (ch.importance < NotificationManager.IMPORTANCE_DEFAULT) return Probe.BLOCKED
        }
        return if (unknown) Probe.UNKNOWN else Probe.OK
    }

    /**
     * آخر اختبار توصيل: نجح امتى، ولا فشل وليه.
     *
     * النجاح **مسجّل بوقته** ومابيتحسبش «حالة حيّة»: لو التليفون اتظبط النهاردة
     * وبطّل يوصله إشعار بكرة، ده مش هيبان من هنا — ولذلك الشاشة بتقول تاريخ آخر
     * اختبار مع «تم»، مش «الإشعارات شغالة دلوقتي».
     */
    fun delivery(ctx: Context): Probe = when (PushProbe.state(ctx)) {
        is PushProbe.State.Delivered -> Probe.OK
        // مستني الإشعار: مش «تم» ومش «ناقص» — الحكم لسه ماجاش.
        is PushProbe.State.Waiting -> Probe.UNKNOWN
        is PushProbe.State.Unsure -> Probe.BLOCKED
        else -> Probe.BLOCKED
    }

    /** سبب آخر فشل، أو فراغ لو آخر اختبار نجح أو مفيش اختبار. */
    fun deliveryNote(ctx: Context): String {
        val err = runCatching { PushProbe.lastError(ctx) }.getOrDefault("")
        if (err.isNotBlank()) return err
        return when (PushProbe.state(ctx)) {
            is PushProbe.State.Delivered -> ""
            is PushProbe.State.Waiting -> "مستني الإشعار — اقفل التطبيق واسحب الشاشة."
            is PushProbe.State.Unsure -> "الإشعار ماجاش في دقيقتين — التليفون ده محتاج إعداد زيادة."
            else -> "لسه ماتجربش."
        }
    }

    fun battery(ctx: Context): Probe {
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return Probe.UNKNOWN
        return if (runCatching { pm.isIgnoringBatteryOptimizations(ctx.packageName) }
                .getOrDefault(false)) Probe.OK else Probe.BLOCKED
    }

    /** قيود الخلفية: أندرويد ٩+ ليها API، وقبلها مفيش قيد أصلاً. */
    fun background(ctx: Context): Probe {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return Probe.OK
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return Probe.UNKNOWN
        return runCatching { am.isBackgroundRestricted }
            .map { if (it) Probe.BLOCKED else Probe.OK }
            .getOrDefault(Probe.UNKNOWN)
    }

    /**
     * (متاح دلوقتي، فيه بصمة على الجهاز أصلاً).
     *
     * `BIOMETRIC_ERROR_NONE_ENROLLED` معناه «فيه قارئ ومالوش بصمة متسجلة» — ده مش
     * «مفيش بصمة»، وليه زرار بيفتح شاشة تسجيل البصمة في النظام.
     */
    fun biometric(ctx: Context): Pair<Boolean, Boolean> {
        val m = BiometricManager.from(ctx)
        val code = runCatching {
            m.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        }.getOrDefault(BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE)
        val usable = code == BiometricManager.BIOMETRIC_SUCCESS
        val hardware = usable || code == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED
        return usable to hardware
    }

    /** الدكتور اختار ثيم بنفسه؟ (المفتاح بيتكتب في `AppState.themeMode`.) */
    fun themeChosen(ctx: Context): Probe =
        if (ctx.getSharedPreferences(APP_PREFS, Context.MODE_PRIVATE).contains("theme_mode")) Probe.OK
        else Probe.BLOCKED

    fun evidence(ctx: Context, lockOn: Boolean): FirstRunEvidence {
        val (usable, hardware) = biometric(ctx)
        return FirstRunEvidence(
            notifications = notifications(ctx),
            channel = channels(ctx),
            delivery = delivery(ctx),
            battery = battery(ctx),
            background = background(ctx),
            autostart = Probe.UNKNOWN,
            biometricUsable = usable,
            biometricHardware = hardware,
            lock = lockOn,
            drive = if (DriveAuth.connected(ctx)) Probe.OK else Probe.BLOCKED,
            theme = themeChosen(ctx)
        )
    }

    /** شاشة استثناء البطارية للتطبيق ده. */
    fun batteryIntent(ctx: Context): Intent =
        Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:" + ctx.packageName)
        )

    /**
     * شاشة الإشعارات: القناة المقفولة بعينها لو فيه واحدة، وإلا شاشة إشعارات التطبيق.
     * القناة أهم من الشاشة العامة، لأن الدكتور ممكن يكون فاتح الإذن وقافل «الحجوزات»
     * لوحدها — والشاشة العامة مش بتوريه ده.
     */
    fun notificationIntent(ctx: Context): Intent {
        val blocked = blockedChannel(ctx)
        return if (blocked != null) {
            Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
                .putExtra(Settings.EXTRA_CHANNEL_ID, blocked)
        } else {
            Intent(
                Settings.ACTION_APP_NOTIFICATION_SETTINGS,
                Uri.parse("package:" + ctx.packageName)
            )
        }
    }

    private fun blockedChannel(ctx: Context): String? {
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return null
        return CHANNELS.firstOrNull { id ->
            val ch = runCatching { mgr.getNotificationChannel(id) }.getOrNull()
            ch != null && ch.importance < NotificationManager.IMPORTANCE_DEFAULT
        }
    }

    /** شاشة تفاصيل التطبيق في إعدادات النظام — الملجأ الأخير لما شاشة الشركة ترفض. */
    fun appDetailsIntent(ctx: Context): Intent =
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:" + ctx.packageName)
        )

    /**
     * شاشات «التشغيل التلقائي» عند الشركات اللي بتخفيها. الأسماء دي معروفة من
     * المجتمع ومش مضمونة في ٢٠٢٧ — عشان كده [openAutostart] بيمشي عليها بالترتيب،
     * ولو كلها رفضت بيفتح شاشة تفاصيل التطبيق زي ما هو.
     */
    fun autostartCandidates(): List<Intent> = listOf(
        ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
        ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
        ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"),
        ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
        ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity"),
        ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity")
    ).map { Intent().setComponent(it) }

    /** شاشة تسجيل البصمة في النظام (أندرويد ١١+ ليها شاشة مخصوصة). */
    fun enrollIntent(): Intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Intent(Settings.ACTION_BIOMETRIC_ENROLL)
        else Intent(Settings.ACTION_SECURITY_SETTINGS)

    /**
     * يفتح الشاشة، ويرجّع `true` لو فتحت فعلًا.
     *
     * `runCatching` هنا مش بلع غلط: الشاشة اللي مش موجودة على الجهاز ده بترمي
     * `ActivityNotFoundException`، والرد الصح عليها إن الشاشة تقول للدكتور «مقدرتش
     * أفتحها» بدل ما التطبيق يقع.
     */
    fun open(ctx: Context, intent: Intent): Boolean = runCatching {
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)

    /**
     * شاشة التشغيل التلقائي: كل الأسماء المعروفة بالترتيب، وأول واحد بيفتح، ولو
     * كلهم رفضوا → شاشة تفاصيل التطبيق (عشان الدكتور يلاقي الإعداد بنفسه).
     * النتيجة بتقول الحقيقة: `true` معناه «فيه شاشة اتفتحت»، مش «التشغيل التلقائي
     * اتفعّل» — دي حاجة مفيش API بيقولها.
     */
    fun openAutostart(ctx: Context): Boolean =
        autostartCandidates().any { open(ctx, it) } || open(ctx, appDetailsIntent(ctx))
}

package com.drbadr.myclinic.ui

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
import com.drbadr.myclinic.core.DriveAuth
import com.drbadr.myclinic.core.FirstRunEvidence
import com.drbadr.myclinic.core.FirstRunStep
import com.drbadr.myclinic.core.NotifyAsk
import com.drbadr.myclinic.core.NotificationCenter
import com.drbadr.myclinic.core.Probe
import com.drbadr.myclinic.core.PushProbe

/**
 * **طبقة أندرويد بتاعة شاشة «أول مرة»** — كل `Context` و`Intent` وقراءة من النظام
 * موجودة هنا، و`core/FirstRun.kt` فاضي منها بالكامل (قاعدة الدكتور ٢/١ ١٦:٢١:
 * «العقل» نضيف، والشاشات هي اللي أندرويد).
 *
 * [FirstRunStore]: اللي بيتحفظ على الجهاز — ظهرت، ومين اتخطى.
 * [FirstRunSystem]: الحقيقة من النظام، وفتح شاشاته.
 */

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

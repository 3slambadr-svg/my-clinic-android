package com.drbadr.myclinic.core

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.drbadr.myclinic.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZonedDateTime
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * «فيه نسخة جديدة» **والتطبيق مقفول** — إشعار محلي، والضغط عليه بيفتح التطبيق.
 *
 * ليه موجود: حوار التحديث ([com.drbadr.myclinic.ui.AppUpdateHost]) بيقرا
 * `app-version.json` عند الإقلاع وعند كل رجوع للمقدمة — يعني **بيشتغل لما التطبيق
 * يتفتح بس**. لو الدكتور قعد يومين مش فاتح التطبيق، النسخة الجديدة قاعدة مستنية
 * ومحدش قاله. الفحص هنا هو نفس القراية، بس من غير ما حد يفتح حاجة.
 *
 * **مش بديل عن الحوار ولا بيعمل تحديث لوحده:** هو بيقول، والحوار هو اللي بينزّل
 * ويتحقق ويفتح المثبّت. مفيش تنزيل في الخلفية بالتصميم — ١٤ ميجا من نت الدكتور
 * من غير ما يدوس حاجة مش حاجة تتعمل في صمت.
 *
 * القواعد اللي طلبها الأب (٢/١) وكلها في [UpdateNoticePolicy] عشان تتقاس من غير جهاز:
 *  - إشعار واحد لكل `versionCode` (مش كل جولة كل ساعة).
 *  - تذكير **أقصى مرة في اليوم** بعد كده.
 *  - رقم أعلى بس هو اللي يستاهل إشعار: مساوي أو أقل = سكوت.
 */
object UpdateNoticePolicy {

    /** لسه مفيش نسخة اتقال عنها حاجة. */
    const val NO_VERSION = 0

    /**
     * نطلّع إشعار دلوقتي؟
     *
     * - [remoteVersionCode] مش أحدث من [currentVersionCode] → لأ (نسخة قديمة على
     *   السيرفر ما تعملش «فيه تحديث» وهمي).
     * - نسخة **مااتقالش عنها حاجة قبل كده** → أيوه، أول مرة على طول.
     * - نفس النسخة اتقالت قبل كده → تذكير واحد في اليوم: [lastNotifiedDay] مختلف
     *   عن [today] بس.
     */
    fun shouldNotify(
        currentVersionCode: Int,
        remoteVersionCode: Int,
        lastNotifiedVersion: Int,
        lastNotifiedDay: String,
        today: String
    ): Boolean {
        if (!AppUpdateCheck.isNewer(currentVersionCode, remoteVersionCode)) return false
        if (remoteVersionCode != lastNotifiedVersion) return true
        return lastNotifiedDay != today
    }

    /**
     * مفتاح اليوم اللي التذكير بيتحسب عليه: تاريخ محلي `yyyy-MM-dd`، مش توقيت UTC.
     *
     * مش `DateTimeFormatter` بالقصد: القاعدة S25 بتمنع بناء أي وقت بره `Fmt`، والده
     * مفتاح تخزين مش وقت بيتعرض — فبيتبني من الحقول نفسها بـ`Locale.ROOT` (نفس سبب
     * `DownloadText`: أرقام لاتينية مهما كانت لغة الجهاز).
     */
    fun dayKey(now: ZonedDateTime): String =
        String.format(Locale.ROOT, "%04d-%02d-%02d", now.year, now.monthValue, now.dayOfMonth)

    /**
     * نص النسخة اللي الدكتور بيقراه في الإشعار.
     *
     * نفس قاعدة الحوار بالحرف: الاسم لو جواه الرقم (`1.0.0 (2390)`) مانكرّرهوش، ولو
     * الاسم فاضي نعرض الرقم لوحده. نسختين بنصين مختلفين للحاجة نفسها بيلخبطوا.
     */
    fun versionLabel(versionCode: Int, versionName: String): String {
        val name = versionName.trim()
        val code = versionCode.toString()
        return when {
            name.isEmpty() -> code
            name.contains(code) -> name
            else -> String.format(Locale.ROOT, "%s (%s)", name, code)
        }
    }
}

/**
 * الفحص الدوري (كل ساعة) والإشعار.
 *
 * **الفحص بيتنادى من مكانين:** [UpdateWatchWorker] والتطبيق مقفول، ومفيش تنزيل هنا
 * خالص. والتطبيق مفتوح، الحوار هو اللي بيعمل الشغل — عشان كده [consider] بيسكت لو
 * [Foreground.active] (مفيش داعي لإشعار فوق حوار ظاهر أصلاً).
 */
object UpdateWatch {

    /** اسم الشغل الوحيد في WorkManager — `KEEP` معناها إعادة النداء مابتزودش جولة. */
    const val NAME = "clinic-update-1h"

    private const val PREFS = "clinic_update_notice"
    private const val K_VERSION = "version"
    private const val K_DAY = "day"

    /**
     * الجدولة: كل ساعة، بشرط شبكة، و`KEEP`.
     *
     * الساعة مش رقم اعتباطي: أندرويد بيسمح بحد أدنى ١٥ دقيقة، وكل جولة = طلب HTTP
     * واحد على ملف صغير على GitHub Pages. كل ساعة يعني ٢٤ طلب في اليوم — رخيص على
     * النت والبطارية، وقريب كفاية إن النسخة الجديدة تتعرف في نفس اليوم.
     *
     * `runCatching` مش تكميلي: في التستات والبناء التجريبي `WorkManager` ممكن مايكونش
     * متظبط، والنداء من غير حارس بيرمي `IllegalStateException` — نفس الحارس اللي في
     * [SyncSchedule] و[HealthSchedule] بالحرف.
     */
    fun ensure(ctx: Context) {
        if (BuildConfig.DEMO_MODE) return
        runCatching {
            val req = PeriodicWorkRequestBuilder<UpdateWatchWorker>(1, TimeUnit.HOURS)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .build()
            WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }

    fun cancel(ctx: Context) {
        if (BuildConfig.DEMO_MODE) return
        runCatching { WorkManager.getInstance(ctx).cancelUniqueWork(NAME) }
    }

    /**
     * جولة فحص كاملة: قراية الملف، القرار، والإشعار. بترجع `true` لو إشعار خرج فعلًا.
     *
     * مفيش استثناء بيطلع من هنا: الفحص اللي كل ساعة مالوش لازمة يبان كأنه عطل.
     */
    suspend fun checkOnce(ctx: Context, now: ZonedDateTime = ZonedDateTime.now()): Boolean {
        if (BuildConfig.DEMO_MODE) return false
        val info = withContext(Dispatchers.IO) { AppUpdateCheck.fetch() } ?: return false
        return consider(ctx, info, now)
    }

    /**
     * القرار والإشعار على [info] جاهزة — مفصولة عن الشبكة عشان تتجرّب على جهاز
     * بملف مصطنع من غير ما تخرج للإنترنت (زي `UpdateResumeTest`).
     */
    fun consider(ctx: Context, info: AppUpdate, now: ZonedDateTime = ZonedDateTime.now()): Boolean {
        if (!AppUpdateCheck.isNewer(BuildConfig.VERSION_CODE, info.versionCode)) return false

        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today = UpdateNoticePolicy.dayKey(now)
        val lastVersion = prefs.getInt(K_VERSION, UpdateNoticePolicy.NO_VERSION)
        val lastDay = prefs.getString(K_DAY, "").orEmpty()
        if (!UpdateNoticePolicy.shouldNotify(
                BuildConfig.VERSION_CODE, info.versionCode, lastVersion, lastDay, today
            )
        ) return false

        // التطبيق مفتوح: الحوار ظاهر أو هيظهر في نفس اللحظة. إشعار فوقه ضوضاء،
        // **ومابنكتبش العلامة** — عشان لو الحوار ماتعرضش، الإشعار يطلع بعدين.
        if (Foreground.active) return false

        // إذن مقفول = مفيش إشعار ممكن. مانسجّلش حاجة عشان لما الإذن يتفتح ييجي.
        if (AlertLog.permissionState(ctx) != 1) return false

        NotificationCenter.update(ctx, UpdateNoticePolicy.versionLabel(info.versionCode, info.versionName), info.url)
        prefs.edit()
            .putInt(K_VERSION, info.versionCode)
            .putString(K_DAY, today)
            .apply()
        return true
    }

    /**
     * تنبيه «فيه تحديث» جاي من الـWorker (FCM data-only) — من `Notify.onMessageReceived`.
     *
     * العقد (٢/١): `data = {id, kind, versionCode?, url?}`.
     *  - `kind == "update"` هي العلامة الأساسية؛ أي kind تاني = `false` (مش شغلي).
     *  - `versionCode` نص رقمي **لو موجود**: أقدم أو مساوي للمثبّت = سكوت.
     *    **مش موجود = اعرض** (قرار الأب: متطنّش).
     *  - `url` https → الضغط بيفتحه. مش موجود أو مش https → الإشعار بيفتح التطبيق
     *    زي المعتاد، والحوار بياخد باقي الشغل.
     *
     * ولو الرقم كان معروف، العلامة بتتكتب: الفحص المحلي (كل ساعة) مايعيدش نفس الخبر
     * في نفس اليوم. لو الرقم مش موجود مانكتبش حاجة — ممكن الفحص المحلي يقولها كمان
     * مرة، وأهون من إن التنبيه يضيع.
     */
    fun onPush(ctx: Context, data: Map<String, String>): Boolean {
        if (data["kind"] != "update") return false
        val pushed = Fmt.latinDigits(data["versionCode"].orEmpty()).trim().toIntOrNull()
        if (pushed != null && !AppUpdateCheck.isNewer(BuildConfig.VERSION_CODE, pushed)) return false
        if (Foreground.active) return false
        if (AlertLog.permissionState(ctx) != 1) return false

        val label = pushed?.let { UpdateNoticePolicy.versionLabel(it, "") }
        NotificationCenter.update(ctx, label, data["url"])
        if (pushed != null) {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putInt(K_VERSION, pushed)
                .putString(K_DAY, UpdateNoticePolicy.dayKey(ZonedDateTime.now()))
                .apply()
        }
        return true
    }

    /** للاختبارات وللتشخيص: آخر نسخة اتقال عنها حاجة، وآخر يوم. */
    fun lastNotified(ctx: Context): Pair<Int, String> {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getInt(K_VERSION, UpdateNoticePolicy.NO_VERSION) to
            prefs.getString(K_DAY, "").orEmpty()
    }
}

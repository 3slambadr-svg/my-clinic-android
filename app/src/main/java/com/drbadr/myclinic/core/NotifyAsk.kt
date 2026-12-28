package com.drbadr.myclinic.core

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * إذن الإشعارات: إمتى نسأل، وإمتى الزرار يفتح إعدادات النظام بدل ما يسأل.
 *
 * ليه الملف ده موجود: الطلب كان من مكانين بس (كارت الرئيسية وكارت الحالة)، ولو الدكتور
 * ما داسش على واحد منهم، الإذن بيفضل مقفول و**مفيش أي بانر بيظهر لأي نوع** — والسجل
 * جوه التطبيق بيتكتب عادي، فالصمت كان بيبان كأن التطبيق «مش بيبعت» مش «مش مسموح له».
 * وSPEC 12.7 بيقول الطلب بعد أول دخول ناجح، مش لما حد يلاقي زرار.
 *
 * والتاني: بعد رفضين، أندرويد مابيسألش تاني. الزرار كان بينادي `launch()` فيقف
 * من غير حوار ومن غير حاجة تحصل. هنا القرار بيقول «افتح الإعدادات» في الحالة دي.
 *
 * القرار كله دوال نقية (ماعدا القراءة/الكتابة/فتح الإعدادات)، عشان يتفحص باختبار
 * وحدة من غير جهاز ولا حوار نظام.
 */
object NotifyAsk {

    const val PERMISSION = android.Manifest.permission.POST_NOTIFICATIONS

    /** أول إصدار الإذن ده إلزامي فيه. */
    const val MIN_SDK = 33

    private const val PREFS = "clinic_notify_ask"
    private const val K_ASKED = "asked"

    /**
     * نسأل تلقائي؟ أندرويد 13+، ولسه مش ممنوح، ولسه ما سألناش، ومش بناء تجريبي
     * (البناء التجريبي هو اللي اللينز بتشغّله، وحوار نظام فوق الشاشة بيكسر قياسها).
     */
    fun shouldAsk(sdk: Int, granted: Boolean, askedBefore: Boolean, demo: Boolean): Boolean =
        sdk >= MIN_SDK && !granted && !askedBefore && !demo

    /**
     * الزرار يفتح إعدادات النظام بدل ما ينادي طلب؟
     *
     * شرط «اتسأل قبل كده» مش تفصيلة: قبل أول طلب `shouldShowRequestPermissionRationale`
     * بترجع false برضه، فمن غيرها أول ضغطة كانت هتفتح الإعدادات بدل الحوار.
     */
    fun openSettingsInsteadOfAsking(
        sdk: Int,
        granted: Boolean,
        askedBefore: Boolean,
        canShowRationale: Boolean
    ): Boolean = sdk >= MIN_SDK && !granted && askedBefore && !canShowRationale

    /** الإذن نفسه (مش قناة مقفولة، ومش إشعارات التطبيق مطفية من الإعدادات). */
    fun granted(ctx: Context): Boolean =
        android.os.Build.VERSION.SDK_INT < MIN_SDK ||
            ContextCompat.checkSelfPermission(ctx, PERMISSION) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED

    fun askedBefore(ctx: Context): Boolean = prefs(ctx).getBoolean(K_ASKED, false)

    fun markAsked(ctx: Context) {
        prefs(ctx).edit().putBoolean(K_ASKED, true).apply()
    }

    fun canShowRationale(activity: Activity?): Boolean =
        activity != null && ActivityCompat.shouldShowRequestPermissionRationale(activity, PERMISSION)

    /** شاشة إشعارات التطبيق في إعدادات أندرويد — نفس اللي الكارت كان بيفتحها. */
    fun openAppNotificationSettings(ctx: Context) {
        runCatching {
            ctx.startActivity(
                Intent(
                    Settings.ACTION_APP_NOTIFICATION_SETTINGS,
                    Uri.parse("package:" + ctx.packageName)
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

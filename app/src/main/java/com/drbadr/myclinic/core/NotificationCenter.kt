package com.drbadr.myclinic.core

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.MainActivity
import com.drbadr.myclinic.R

/**
 * المكان الوحيد اللي بيطلع إشعار نظام.
 *
 * ليه مكان واحد: التطبيق كان بيطلع إشعارات من تلات أماكن (خدمة FCM، مزامنة الخلفية،
 * والزرار التجريبي)، وكل واحد بيبني النص بنفسه — فأي تفصيلة خصوصية أو تجميع كانت
 * بتتصلّح في واحد وتنسى في التاني. دلوقتي كلهم بيمروا من هنا.
 *
 * القواعد:
 *  - **النص من [NotifyText] بس.** مفيش حقل بيانات بيتبني في الإشعار، والتفاصيل
 *    بتتسجل في السجل المحلي ([AlertLog]) اللي ورا القفل.
 *  - **قناة لكل نوع** (SPEC 12.7): الحجوزات والدفعات أهمية عالية، وتنبيهات النظام
 *    متوسطة. القناة بتتعمل في `MyClinicApp.onCreate` قبل أي push.
 *  - **مجموعة صريحة + ملخص** (SPEC 12.5): أندرويد 16 بيعمل تجميع تلقائي وبيخلي
 *    التاني صامت، والحجوزات بتيجي ورا بعض في العيادة — فالتجميع بيتكتب هنا.
 *  - **الحدث بيتسجل قبل ما يتحاول يتعرض.** إذن مقفول = الإشعار ماتعرضش، بس الحدث
 *    مايضيعش من السجل.
 *  - نسخة القراءة فقط مابتنبّهش (زي [Notify])، عشان النسختين ما يزعّجوش مرتين.
 */
object NotificationCenter {

    const val CHANNEL_BOOKINGS = "bookings"
    const val CHANNEL_PAYMENTS = "payments"
    const val CHANNEL_SYSTEM = "system"

    /** المسار اللي الشاشة بتقراه لما الإشعار يتضغط (SPEC 12.8). */
    const val EXTRA_ROUTE = "clinic.route"

    private const val GROUP_EVENTS = "clinic-events"
    private const val GROUP_SYSTEM = "clinic-system"
    private const val PREFS = "clinic_notif_ids"
    private const val K_SEQ = "seq"

    fun channelFor(kind: String): String = when (kind) {
        NotifyText.KIND_BOOKING -> CHANNEL_BOOKINGS
        NotifyText.KIND_PAYMENT -> CHANNEL_PAYMENTS
        else -> CHANNEL_SYSTEM
    }

    fun routeFor(kind: String): String = when (kind) {
        NotifyText.KIND_BOOKING -> "bookings"
        NotifyText.KIND_PAYMENT -> "accounts"
        else -> "notifications"
    }

    /** القنوات بتتعمل مرة واحدة، وقبل أي push — الاسم والأهمية مقفولين بعد الإنشاء. */
    fun ensureChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        channel(mgr, CHANNEL_BOOKINGS, "الحجوزات", "حجز جديد — من غير بيانات مريض")
        channel(mgr, CHANNEL_PAYMENTS, "الدفعات", "دفعة جديدة — من غير بيانات مريض")
        channel(mgr, CHANNEL_SYSTEM, "تنبيهات العيادة", "مستلزمات، مديونيات، تقرير اليوم، وحالة النسخ الاحتياطي")
    }

    private fun channel(mgr: NotificationManager, id: String, name: String, about: String) {
        if (mgr.getNotificationChannel(id) != null) return
        val importance = if (id == CHANNEL_SYSTEM) NotificationManager.IMPORTANCE_DEFAULT
        else NotificationManager.IMPORTANCE_HIGH
        mgr.createNotificationChannel(NotificationChannel(id, name, importance).apply { description = about })
    }

    /**
     * حدث حجز أو دفعة. [log] هي سطور السجل المحلي (اسم ومبلغ)، ولو مش موجودة
     * بيتسجل نفس النص المسموح.
     */
    fun event(ctx: Context, kind: String, by: String, log: Pair<String, String>? = null, route: String = "") {
        // **الإشعار بيقول إيه اللي حصل ومين ومتى** (قرار الدكتور 28/12 23:34:
        // «كل الاشعارات عوزها تتعرف»). قبل كده كان `NotifyText.forKind` بيبعت
        // «افتح التطبيق للتفاصيل» والاسم والمبلغ محبوسين في السجل المحلي بس.
        // النص التفصيلي هو نفسه اللي `EventDetails` بتبنيه للسجل — مصدر واحد،
        // فالإشعار والسجل مابيفترقوش.
        val (title, body) = log ?: NotifyText.forKind(kind, by)
        AlertLog.record(ctx, log?.first ?: title, log?.second ?: body)
        // مفيش حاجة تتقال = مفيش إشعار. إشعار فاضي أسوأ من مفيش إشعار.
        if (body.isBlank()) return
        deliver(ctx, channelFor(kind), title, body, route.ifBlank { routeFor(kind) }, nextId(ctx))
    }

    /**
     * تذكير (مستلزمات، مديونية، تقرير، متابعات). [details] سطور السجل المحلي بس،
     * ومابتدخلش في الإشعار. المفتاح [key] ثابت، فإعادة نفس التذكير بتحل محل نفسه.
     */
    fun reminder(ctx: Context, key: String, title: String, body: String, route: String, details: List<Pair<String, String>> = emptyList()) {
        if (details.isEmpty()) {
            AlertLog.record(ctx, title, body)
        } else {
            for (line in details) AlertLog.record(ctx, line.first, line.second)
        }
        deliver(ctx, CHANNEL_SYSTEM, title, body, route, stableId(key))
    }

    private fun deliver(ctx: Context, channel: String, title: String, body: String, route: String, id: Int) {
        if (BuildConfig.READ_ONLY) return
        ensureChannels(ctx)
        if (AlertLog.permissionState(ctx) != 1) return
        val open = PendingIntent.getActivity(
            ctx, id, intentFor(ctx, route),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat_tooth)
            // أيقونة التطبيق الكبيرة (SPEC 12.4، وطلبه 28/12 23:32): نفس الأصل اللي
            // على اللانشر — السنة الدهبي على الأسود — مش مربع أبيض.
            .setLargeIcon(largeIcon(ctx))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setGroup(groupFor(channel))
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
            .build()
        NotificationManagerCompat.from(ctx).notify(id, n)
        // الحقيقة اللي الشاشة بتعرضها: إشعار خرج فعلاً.
        NotifyHealth.delivered(ctx)
        summary(ctx, channel, title, body)
    }

    /** ملخص المجموعة: من غيره أندرويد 16 ممكن يخرّس التاني (SPEC 12.5). */
    private fun summary(ctx: Context, channel: String, title: String, body: String) {
        val group = groupFor(channel)
        val s = NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_stat_tooth)
            .setLargeIcon(largeIcon(ctx))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.InboxStyle().addLine(body))
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setGroup(group)
            .setGroupSummary(true)
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
            .build()
        NotificationManagerCompat.from(ctx).notify(stableId("summary:" + group), s)
    }

    /** أيقونة اللانشر نفسها كصورة كبيرة — مرة واحدة وبتتحفظ. */
    private var iconCache: android.graphics.Bitmap? = null

    private fun largeIcon(ctx: Context): android.graphics.Bitmap? {
        iconCache?.let { return it }
        val bmp = runCatching {
            android.graphics.BitmapFactory.decodeResource(ctx.resources, R.mipmap.ic_fg)
        }.getOrNull() ?: return null
        iconCache = bmp
        return bmp
    }

    private fun groupFor(channel: String): String =
        if (channel == CHANNEL_SYSTEM) GROUP_SYSTEM else GROUP_EVENTS

    private fun intentFor(ctx: Context, route: String): Intent {
        val open = Intent(ctx, MainActivity::class.java)
        open.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or
            Intent.FLAG_ACTIVITY_CLEAR_TOP
        open.putExtra(EXTRA_ROUTE, route)
        return open
    }

    /** معرّف متزايد ومحفوظ: حدثين ورا بعض ما يمسحوش بعض. */
    private fun nextId(ctx: Context): Int {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val seq = (prefs.getInt(K_SEQ, 1000) + 1) % 100000
        prefs.edit().putInt(K_SEQ, seq).apply()
        return 1000 + seq
    }

    /** معرّف ثابت للمفتاح: نفس التذكير بيحل محل نفسه بدل ما يتكرر في الشريط. */
    fun stableId(key: String): Int = 200000 + (key.hashCode() and 0xFFFFF)

    /** قفل الشاشة والشارة: الإشعارات بتتشال لما الحساب يخرج (SPEC 12.6). */
    fun cancelAll(ctx: Context) {
        NotificationManagerCompat.from(ctx).cancelAll()
    }
}

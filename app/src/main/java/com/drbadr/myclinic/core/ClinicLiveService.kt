package com.drbadr.myclinic.core

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.drbadr.myclinic.BuildConfig

/**
 * خدمة في المقدمة بتخلّي التطبيق عايش، فالـ`addSnapshotListener` بتاع `EventFeed`
 * مابيقطعش — يعني حجز من جهاز تاني يوصل **فوراً** وهو مش فاتح الشاشة، من غير
 * سيرفر ولا Apps Script.
 *
 * النوع `dataSync` هو الصح هنا: التطبيق بيزامن سجلات عيادته بين أجهزته. وده كمان
 * النوع اللي أندرويد ١٥ بيحدّه: **٦ ساعات في أي ٢٤ ساعة، لكل التطبيق**، والعدّاد
 * بيرجع من الأول كل مرة التطبيق يرجع للمقدمة — يعني طول ما الدكتور بيستخدم التطبيق
 * الفوري شغال، ولو سابه مقفول أكتر من ٦ ساعات بيرجع للمزامنة كل ربع ساعة.
 *
 * الإشعار الدايم: «العيادة شغالة» وبس. مفيش اسم مريض ولا مبلغ ولا عدد — الإشعار ده
 * بيتشاف على شاشة القفل، وأي حد بيشيل الموبايل بيقراه.
 */
class ClinicLiveService : Service() {

    companion object {
        const val CHANNEL = "clinic-live"
        const val NOTIF_ID = 7001
        // **نص مفيد، مش وصف عام** (طلبه 28/12 23:32: «نصّه لازم يقول حاجة مفيدة»).
        // الشريط بيفضل في مكانه، والسطر بيقول هو بيعمل إيه فعلًا دلوقتي.
        private const val TEXT = "متصل بالسحابة · بيستقبل حجوزات ودفعات"

        private const val PREFS = "clinic_live"
        private const val K_ON = "enabled"

        /** المفتاح في صفحة الإشعارات. مفتوح افتراضياً لأنه هو اللي وافق عليه. */
        fun enabled(ctx: Context): Boolean =
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(K_ON, true)

        /** من صفحة الإشعارات: بيشغّل أو بيوقف الخدمة، وبيحفظ الاختيار. */
        fun setEnabled(ctx: Context, on: Boolean) {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(K_ON, on).apply()
            if (on) start(ctx) else stop(ctx)
        }

        /** تبدأ من التطبيق نفسه لما الحساب يبقى جاهز. */
        fun start(ctx: Context) {
            if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
            if (!enabled(ctx)) return
            runCatching {
                val i = Intent(ctx, ClinicLiveService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ctx.startForegroundService(i)
                else ctx.startService(i)
            }
        }

        fun stop(ctx: Context) {
            runCatching { ctx.stopService(Intent(ctx, ClinicLiveService::class.java)) }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notif = build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID, notif)
        }
        // الخدمة هي اللي بتحمي العملية، ودي حاجة تانية خالص عن إن فيه مستمع مربوط.
        // العملية لما تترجع بعد ما النظام قتلها مفيش فيها `Activity`، ومفيش `onResume`
        // هيتنادى — فالمستمع كان بيفضل مقطوع والشريط يقول «العيادة شغالة».
        NotifyHealth.serviceStarted(this)
        EventFeed.startFromService(this)
        // START_STICKY: لو النظام قتلها، بيرجّعها. ولو مارجعهاش، فتح التطبيق بيبدأها
        // تاني — واللي بيحصل في الحالتين إن الفوري يتأخر، مش إن حاجة تضيع.
        return START_STICKY
    }

    /**
     * أندرويد ١٥ بينده هنا لما الـ٦ ساعات يخلصوا. لازم نقفل بهدوء في ثواني، وإلا
     * النظام بيرمي استثناء. بنقفل ونسجّل، وفتح التطبيق بيبدأها من جديد والعدّاد
     * بيرجع من الأول.
     */
    override fun onTimeout(startId: Int, fgsType: Int) {
        AlertLog.record(
            this,
            "الخدمة الدايمة وقفت",
            "أندرويد وقّف خدمة المزامنة بعد حد الست ساعات. الإشعارات بترجع كل ربع ساعة " +
                "لحد ما التطبيق يتفتح تاني، وساعتها الفوري يرجع."
        )
        stopSelf(startId)
    }

    override fun onDestroy() {
        // الخدمة هي اللي بخلّي العملية عايشة. وقفت = العملية هتتقفل، فمستمع فاضل مربوط
        // على عملية ميتة مالوش لازمة. والتطبيق مفتوح = المستمع بتاعه، مش بتاع الخدمة.
        if (!Foreground.active) EventFeed.stop()
        super.onDestroy()
    }

    private fun build(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (mgr.getNotificationChannel(CHANNEL) == null) {
                mgr.createNotificationChannel(
                    NotificationChannel(CHANNEL, "العيادة شغالة", NotificationManager.IMPORTANCE_LOW)
                        .apply { description = "إشعار دايم إن التطبيق بيستقبل حجوزات ودفعات" }
                )
            }
        }
        val open = packageManager.getLaunchIntentForPackage(packageName)
        val pi = PendingIntent.getActivity(
            this, 0, open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val b = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            Notification.Builder(this, CHANNEL) else @Suppress("DEPRECATION") Notification.Builder(this)
        return b.setContentTitle(TEXT)
            .setContentText("بيستقبل حجوزات ودفعات")
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
    }
}

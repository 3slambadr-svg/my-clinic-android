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
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.R
import android.util.Log
import java.time.Instant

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
 * الإشعار الدايم: «العيادة شغالة» وسطر بيقول آخر مزامنة كانت إمتى. مفيش اسم مريض
 * ولا مبلغ ولا عدد — الإشعار ده بيتشاف على شاشة القفل، وأي حد بيشيل الموبايل بيقراه.
 */
class ClinicLiveService : Service() {

    companion object {
        const val CHANNEL = "clinic-live"
        const val NOTIF_ID = 7001

        /** عنوان الشريط: قصير وثابت — اللي بيتغيّر هو السطر اللي تحته. */
        private const val TITLE = "العيادة شغالة"

        /** كل قد إيه الشريط يسأل «فيه مزامنة جديدة؟» — قراية من التفضيلات، من غير شبكة. */
        private const val EVERY_MS = 60_000L

        private const val PREFS = "clinic_live"
        private const val K_ON = "enabled"

        /**
         * السطر بيقول هو بيعمل إيه **وآخر مزامنة كانت إمتى** (طلبه 28/12 23:32)، بدل
         * وصف عام. الوقت من [NotifyHealth] — نفس المصدر اللي صفحة الإشعارات بتعرضه،
         * فالسطر والشاشة مابيقولوش حاجتين مختلفين. مفيش وقت = بنقول كده، مش بنخمّن.
         */
        fun line(ctx: Context): String {
            val at = NotifyHealth.lastCheckAt(ctx)
            val whenText = if (at <= 0L) "لسه ما زامنش" else Fmt.time(Instant.ofEpochMilli(at))
            // **الحقيقة مش الشعار.** «متصل بالسحابة» كانت بتتقال والنت واقف؛
            // `NetWatch.online` عارف الشبكة، و`NotifyHealth.stale` عارف لو آخر
            // مزامنة بقالها كتير.
            val state = when {
                !NetWatch.online(ctx) -> "مفيش نت"
                NotifyHealth.stale(ctx) -> "آخر مزامنة قديمة"
                else -> "متصل"
            }
            return state + " · آخر مزامنة " + whenText + " · بيستقبل حجوزات ودفعات"
        }

        /** المفتاح في صفحة الإشعارات. مفتوح افتراضياً لأنه هو اللي وافق عليه. */
        fun enabled(ctx: Context): Boolean =
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(K_ON, true)

        /** من صفحة الإشعارات: بيشغّل أو بيوقف الخدمة، وبيحفظ الاختيار. */
        fun setEnabled(ctx: Context, on: Boolean) {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(K_ON, on).apply()
            if (on) start(ctx) else stop(ctx)
        }

        /** تبدأ من التطبيق نفسه لما الحساب يبقى جاهز. */
        /**
         * نوع الخدمة اللي بنشتغل بيه.
         *
         * `dataSync` له سقف **٦ ساعات في ٢٤** على أندرويد ١٥+ (targetSdk 35)، وبعدها
         * النظام بينادي `onTimeout` وبيرفض أي `dataSync` جديدة لحد ما التطبيق يبقى في
         * المقدمة — يعني المستمع بيموت والإشعارات ترجع كل ربع ساعة. `specialUse` مالوش
         * سقف (السقف على `dataSync` و`mediaProcessing` بس حسب مرجع أندرويد)، وهو كمان
         * **مسموح** يتشغّل من `BOOT_COMPLETED` (الممنوع: camera · dataSync ·
         * mediaPlayback · mediaProjection · microphone · phoneCall).
         */
        fun typeFor(sdk: Int): Int = when {
            sdk >= 34 -> ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            sdk >= Build.VERSION_CODES.Q -> ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            else -> 0
        }

        /**
         * تشغيل الخدمة. بترجّع `false` لو النظام رفض، و**بتسجّل السبب** بدل ما تبلعه.
         *
         * قبل كده كانت `runCatching` بتلقط `ForegroundServiceStartNotAllowedException`
         * (سقف الست ساعات، أو تشغيل من `BOOT_COMPLETED`) وتسكت: مفيش شريط، ومفيش مستمع،
         * ومفيش أي أثر يقول ليه.
         */
        fun start(ctx: Context, why: String = ""): Boolean {
            if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return false
            if (!enabled(ctx)) return false
            return try {
                val i = Intent(ctx, ClinicLiveService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ctx.startForegroundService(i)
                else ctx.startService(i)
                true
            } catch (e: Exception) {
                refused(ctx, "start" + (if (why.isBlank()) "" else " (" + why + ")") + ": " + e.javaClass.simpleName)
                false
            }
        }

        /** أي رفض من النظام بيتسجل — في السجل المحلي وفي حالة الإشعارات، مش في اللوج بس. */
        internal fun refused(ctx: Context, why: String) {
            Log.w("ClinicLive", why)
            runCatching { AlertLog.record(ctx, "الخدمة الدايمة ما اشتغلتش", why) }
            NotifyHealth.serviceRefused(ctx, why)
        }

        fun stop(ctx: Context) {
            runCatching { ctx.stopService(Intent(ctx, ClinicLiveService::class.java)) }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private val handler = Handler(Looper.getMainLooper())
    private var painted = ""

    /** كل دقيقة: لو آخر مزامنة اتغيّرت، السطر يتغيّر معاها. */
    private val tick = object : Runnable {
        override fun run() {
            paint()
            handler.postDelayed(this, EVERY_MS)
        }
    }

    /** الشريط بيتحدّث لما السطر يتغيّر بس — مش كل دقيقة إشعار زي ما هو. */
    private fun paint() {
        val text = line(this)
        if (text == painted) return
        painted = text
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching { mgr.notify(NOTIF_ID, build()) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notif = build()
        startWithType(notif, typeFor(Build.VERSION.SDK_INT))
        // الخدمة هي اللي بتحمي العملية، ودي حاجة تانية خالص عن إن فيه مستمع مربوط.
        // العملية لما تترجع بعد ما النظام قتلها مفيش فيها `Activity`، ومفيش `onResume`
        // هيتنادى — فالمستمع كان بيفضل مقطوع والشريط يقول «العيادة شغالة».
        painted = line(this)
        NotifyHealth.serviceStarted(this)
        EventFeed.startFromService(this)
        // من هنا الشريط بيتحدّث لوحده لما المزامنة تحصل — من غير ما حد ينادي الخدمة.
        handler.removeCallbacks(tick)
        handler.postDelayed(tick, EVERY_MS)
        // START_STICKY: لو النظام قتلها، بيرجّعها. ولو مارجعهاش، فتح التطبيق بيبدأها
        // تاني — واللي بيحصل في الحالتين إن الفوري يتأخر، مش إن حاجة تضيع.
        return START_STICKY
    }

    /**
     * `startForeground` بالنوع المطلوب، ولو النظام رفضه بنرجع للنوع القديم بدل ما الخدمة
     * تقع — الرفض بيتسجل بالحرف في الحالتين.
     */
    private fun startWithType(notif: Notification, type: Int) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIF_ID, notif, type)
            } else {
                startForeground(NOTIF_ID, notif)
            }
        } catch (e: Exception) {
            if (type != ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC) {
                refused(this, "specialUse اترفض: " + e.javaClass.simpleName)
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
                    } else {
                        startForeground(NOTIF_ID, notif)
                    }
                }.onFailure { refused(this, "dataSync اترفض كمان: " + it.javaClass.simpleName) }
            } else {
                refused(this, "startForeground: " + e.javaClass.simpleName)
            }
        }
    }

    /**
     * أندرويد ١٥ بينده هنا لما الـ٦ ساعات يخلصوا. لازم نقفل بهدوء في ثواني، وإلا
     * النظام بيرمي استثناء. بنقفل ونسجّل، وفتح التطبيق بيبدأها من جديد والعدّاد
     * بيرجع من الأول.
     *
     * **على أندرويد ١٤+ مش المفروض يوصل هنا خالص** — الخدمة بتشتغل `specialUse`
     * اللي مالوش سقف. السطر ده باقي للحالة اللي النظام يرفض فيها `specialUse`
     * ونرجع لـ`dataSync`.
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
        handler.removeCallbacks(tick)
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
        return b.setContentTitle(TITLE)
            .setContentText(line(this))
            // **أيقونة التطبيق، مش `stat_notify_sync`** (طلبه 28/12 23:32): الضرس
            // الصغير الأبيض في الشريط، والأيقونة الكبيرة اللي على اللانشر في الظلة.
            .setSmallIcon(R.drawable.ic_stat_tooth)
            .setLargeIcon(NotificationCenter.largeIconBitmap(this))
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
    }
}

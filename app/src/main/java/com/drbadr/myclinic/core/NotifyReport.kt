package com.drbadr.myclinic.core

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import androidx.core.content.FileProvider
import com.drbadr.myclinic.BuildConfig
import java.io.File
import java.time.Instant

/**
 * تقرير حالة الإشعارات — ملف واحد يطلع من التليفونه لما الإشعار مابيجيش.
 *
 * ليه موجود: كل مرة التنبيهات توقف، السؤال الأول هو «فين وقفت؟» — الإذن؟ القناة؟
 * الخدمة؟ القراءة؟ البطارية؟ وكل سؤال منهم بيتسأل في رسالة، وكل رسالة بتضيّع ليلة.
 * الملف ده بيجاوب على كلهم في مرة واحدة، من غير ما الدكتور يكتب حاجة.
 *
 * **مفيش زرار ومفيش شاشة.** النداء بيجي من ضغطة طويلة على كارت «حالة الإشعارات»
 * اللي موجود أصلاً — حاجة هو مايشوفهاش غير لو حد قاله عليها.
 *
 * ومفيش اسم مريض ولا مبلغ جوه الملف: عناوين السجل بس، وسجل الأخطاء بيتنضّف من
 * الأسماء زي ما هو بينضّف وهو بيتكتب ([Diagnostics.sanitize]).
 */
object NotifyReport {

    private const val FILE_NAME = "notify-report.txt"

    /** لازم يطابق `android:authorities` في المانيفست بالحرف. */
    fun authority(ctx: Context): String = ctx.packageName + ".notifyreport"

    fun build(ctx: Context): String {
        val sb = StringBuilder()
        fun line(text: String) = sb.append(text).append('\n')

        line("تقرير الإشعارات — My clinic")
        line("=====================")
        line("الإصدار: " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")")
        line("الجهاز: " + Build.MANUFACTURER + " " + Build.MODEL +
            " · أندرويد " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")")
        line("الوقت: " + Fmt.dateTime(Instant.now()))
        line("")

        val perm = AlertLog.permissionState(ctx)
        line("الإذن: " + when (perm) {
            1 -> "مسموح"
            2 -> "مقفول"
            else -> "لسه ما اتسألناش"
        })
        line("")

        line("القنوات:")
        channel(ctx, NotificationCenter.CHANNEL_BOOKINGS, "الحجوزات", ::line)
        channel(ctx, NotificationCenter.CHANNEL_PAYMENTS, "الدفعات", ::line)
        channel(ctx, NotificationCenter.CHANNEL_SYSTEM, "تنبيهات العيادة", ::line)
        channel(ctx, ClinicLiveService.CHANNEL, "العيادة شغالة", ::line)
        line("")

        line("الخدمة الدايمة: " + (if (ClinicLiveService.enabled(ctx)) "مفتوحة" else "مقفولة"))
        val started = NotifyHealth.serviceStartedAt(ctx)
        line("  آخر مرة بدأت: " + if (started == 0L) "لسه ما بدأتش" else Fmt.dateTime(Instant.ofEpochMilli(started)))
        line("")

        val checkAt = NotifyHealth.lastCheckAt(ctx)
        val src = NotifyHealth.lastCheckSource(ctx)
        line("آخر قراءة من السحابة: " + if (checkAt == 0L) "مفيش" else
            Fmt.dateTime(Instant.ofEpochMilli(checkAt)) + (if (src.isBlank()) "" else " · " + src))
        line("القراءة واقفة: " + if (NotifyHealth.stale(ctx)) "أيوه (أكتر من ٢٥ دقيقة)" else "لأ")
        val delivered = NotifyHealth.lastDeliveredAt(ctx)
        line("آخر إشعار خرج فعلاً: " + if (delivered == 0L) "مفيش" else Fmt.dateTime(Instant.ofEpochMilli(delivered)))
        line("")

        // **الـpush من السيرفر** (١/١/٢٠٢٧): التقرير مكانش فيه ولا سطر عن إشعارات
        // السيرفر، والشاشة كانت بتقول «محتاج إعداد» بالثابت — فالعطل كان مستحيل
        // يتشاف من التطبيق. نفس الدالة اللي الشاشة بتقراها، فالرقمين مايختلفوش.
        val pushAt = NotifyHealth.lastPushAt(ctx)
        val pushDrop = NotifyHealth.lastPushDrop(ctx)
        val pushDropAt = NotifyHealth.lastPushDropAt(ctx)
        line("إشعارات السيرفر: " + NotifyHealth.serverLine(pushAt, pushDrop, pushDropAt, System.currentTimeMillis()))
        line("  آخر push اتعرض: " + if (pushAt == 0L) "مفيش" else Fmt.dateTime(Instant.ofEpochMilli(pushAt)))
        line("  آخر push اتشال: " + if (pushDropAt == 0L) "مفيش" else
            Fmt.dateTime(Instant.ofEpochMilli(pushDropAt)) + (if (pushDrop.isBlank()) "" else " · " + pushDrop))
        line("")

        line("استثناء البطارية: " + battery(ctx))
        line("")

        line("علامات المزامنة (آخر جولة لكل مجموعة):")
        val uid = (AuthGate.current() as? CloudAuth.SignedIn)?.uid.orEmpty()
        if (uid.isBlank()) {
            line("  مفيش حساب مسجّل دخول")
        } else {
            for (name in SyncWorker.COLLECTIONS) {
                val mark = SyncWorker.lastSync(ctx, uid, name)
                line("  " + name + ": " + (mark ?: "لسه"))
            }
        }
        line("")

        line("آخر إشعارات وصلت (عنوان + وقت):")
        val alerts = AlertLog.all(ctx).take(20)
        if (alerts.isEmpty()) line("  مفيش") else
            for (a in alerts) line("  " + Fmt.dateTime(Instant.ofEpochMilli(a.at)) + " · " + a.title)
        line("")

        line("آخر أخطاء:")
        val diag = Diag.instance.export().lines().take(30)
        if (diag.isEmpty() || diag.first().isBlank()) line("  مفيش") else
            for (d in diag) line("  " + d)
        return sb.toString()
    }

    private fun channel(ctx: Context, id: String, name: String, line: (String) -> Unit) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            line("  " + name + ": (أندرويد قديم — مفيش قنوات)")
            return
        }
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val ch = try {
            mgr?.getNotificationChannel(id)
        } catch (e: Exception) {
            null
        }
        if (ch == null) {
            line("  " + name + ": مش موجودة")
            return
        }
        val state = if (ch.importance == NotificationManager.IMPORTANCE_NONE) "مقفولة من إعدادات الموبايل"
        else "أهمية " + ch.importance
        line("  " + name + ": " + state)
    }

    /**
     * الفيبريشن على قناة معيّنة زي ما **النظام** شايفها دلوقتي. `null` = مش معروف.
     *
     * ليه من النظام مش من الكود: الكود بيطلب `enableVibration(true)`، والنظام هو اللي
     * بيحكم — المستخدم ممكن يقفلها من إعدادات الموبايل، والقناة بتتقفل بعد إنشائها.
     * الدكتور طلب (٣١/١٢ ٣:٣٧) يعرف لو هو قافلها.
     */
    fun vibration(ctx: Context, id: String): Boolean? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return null
        val ch = try {
            mgr.getNotificationChannel(id)
        } catch (e: Exception) {
            null
        } ?: return null
        return ch.shouldVibrate()
    }

    private fun battery(ctx: Context): String {
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return "مش معروف"
        return try {
            if (pm.isIgnoringBatteryOptimizations(ctx.packageName)) "مستثنى (تمام)" else "مش مستثنى — الموبايل ممكن يوقف الشغل"
        } catch (e: Exception) {
            "مش معروف"
        }
    }

    /**
     * بيكتب الملف ويطلعه في شيت المشاركة. أي فشل بيرجع `false` — الشاشة اللي بتنادي
     * بتقول للمستخدم إن التقرير ماتعملش، مفيش سكوت.
     */
    fun share(ctx: Context): Boolean = try {
        val file = File(ctx.cacheDir, FILE_NAME)
        file.writeText(build(ctx))
        val uri = FileProvider.getUriForFile(ctx, authority(ctx), file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "تقرير الإشعارات — My clinic")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, "ابعت تقرير الإشعارات").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(chooser)
        true
    } catch (e: Exception) {
        false
    }
}

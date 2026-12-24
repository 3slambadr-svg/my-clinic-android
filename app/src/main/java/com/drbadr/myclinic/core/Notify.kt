package com.drbadr.myclinic.core

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.MainActivity
import com.drbadr.myclinic.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * التنبيهات: مسار مستقل عن البيانات.
 *
 * الرسالة **data-only**: مفيش فيها اسم مريض ولا مبلغ، وده مش تفضيل — ده شرط.
 * التطبيق بيبني نص الإشعار من الحقول اللي مسموح بيها بس:
 *   kind  = booking | payment | event
 *   by    = اسم المساعد اللي سجّل الحاجة (اسم موظف، مش اسم مريض)
 * أي حقل تاني بيتم تجاهله، حتى لو اللي بعت حطّه. الإشعار بيقول «حجز جديد —
 * سجّله: …» والتفاصيل بعد فك القفل، من جوه التطبيق.
 *
 * الاختبار (S12) بيدوّر على أي نص إشعار مبني من حقل مريض — ولو اتضاف يوم،
 * الفحص بيفشل قبل ما يوصل للموبايل.
 */
class Notify : FirebaseMessagingService() {

    companion object {
        const val CHANNEL_ID = "clinic-events"
        const val CHANNEL_NAME = "أحداث العيادة"

        fun ensureChannel(ctx: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (mgr.getNotificationChannel(CHANNEL_ID) != null) return
            mgr.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "حجز أو دفعة جديدة — من غير أي بيانات مريض" }
            )
        }

        /** النص المسموح — دالة واحدة، عشان الفحص الثابت يقدر يقراها. */
        fun textFor(kind: String, by: String): Pair<String, String> {
            val title = when (kind) {
                "booking" -> "حجز جديد"
                "payment" -> "دفعة جديدة"
                // «جرّب إشعار» من شاشة التنبيهات: نفس الباني، عشان مفيش نص إشعار
                // بيتكتب بره الدالة دي (شرط الفحص S12).
                "test" -> "إشعار تجريبي"
                else -> "تحديث في العيادة"
            }
            val body = when {
                kind == "test" -> "لو شفت ده على شاشة الموبايل يبقى الإشعارات شغالة تمام"
                by.isBlank() -> "افتح التطبيق للتفاصيل"
                else -> "سجّله: $by — افتح التطبيق للتفاصيل"
            }
            return title to body
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // نسخة القراءة فقط مابتنبّهش: التطبيق اللي على تليفونه هو اللي بيبعت التنبيهات،
        // ولو النسختين نبّهوا هو هيشوف نفس التنبيه مرتين على نفس الحجز.
        if (BuildConfig.READ_ONLY) return
        // data-only. لو وصل notification payload، مش بنقراه — بنبني نصنا بنفسنا.
        val kind = message.data["kind"].orEmpty()
        val by = message.data["by"].orEmpty()
        val (title, body) = textFor(kind, by)
        // السجل المحلي لشاشة الإشعارات: نفس النص المسموح بالحرف، من غير أي بيانات مريض.
        // التسجيل بيحصل حتى لو الإذن مقفول — الحدث وصل الجهاز، واللي اتعرض مش هو اللي اتسجل.
        AlertLog.record(this, title, body)
        post(title, body)
    }

    private fun post(title: String, body: String) {
        ensureChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Diagnostics().record("NOTIFY", "مفيش إذن إشعارات", "الإشعار ماتعرضش")
            return
        }
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_tooth)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(open)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()
        NotificationManagerCompat.from(this).notify(System.currentTimeMillis().toInt(), n)
    }
}

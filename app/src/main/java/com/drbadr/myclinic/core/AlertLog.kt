package com.drbadr.myclinic.core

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
import org.json.JSONArray
import org.json.JSONObject

/**
 * سجل التنبيهات اللي وصلت الجهاز ده.
 *
 * في التطبيق القديم كان اسمه `EventWatch`: كل إشعار بيوصل بيتكتب في سجل محلي،
 * والشاشة بتعرض اللي لسه ما اتقراش بس. الرقم اللي على الجرس = نفس عدد الصفوف هنا،
 * عشان الاتنين ما يختلفوش أبدًا.
 *
 * الخصوصية: اللي بيتخزن هو نص الإشعار المسموح بس — «حجز جديد» و«سجّله: [اسم]».
 * مفيش اسم مريض ولا مبلغ، لأن الإشعار نفسه مابيحملهمش (Notify.textFor).
 */
object AlertLog {

    private const val PREFS = "clinic_alerts"
    private const val K_LIST = "list"
    private const val MAX = 60

    data class Alert(
        val id: String,
        val at: Long,
        val title: String,
        val body: String,
        val read: Boolean
    )

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun all(ctx: Context): List<Alert> {
        val raw = prefs(ctx).getString(K_LIST, "[]") ?: "[]"
        val arr = try { JSONArray(raw) } catch (e: Exception) { return emptyList() }
        val out = mutableListOf<Alert>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                Alert(
                    id = o.optString("id"),
                    at = o.optLong("at"),
                    title = o.optString("title"),
                    body = o.optString("body"),
                    read = o.optBoolean("read", false)
                )
            )
        }
        return out.sortedByDescending { it.at }
    }

    fun unread(ctx: Context): List<Alert> = all(ctx).filter { !it.read }

    /** وقت آخر إشعار وصل فعلاً، و0 = مفيش. الشاشة بتعرضه بالحرف. */
    fun lastAt(ctx: Context): Long = all(ctx).firstOrNull()?.at ?: 0L

    fun lastTitle(ctx: Context): String = all(ctx).firstOrNull()?.title ?: ""

    fun record(ctx: Context, title: String, body: String) {
        val list = all(ctx).toMutableList()
        list.add(0, Alert("al-" + System.currentTimeMillis(), System.currentTimeMillis(), title, body, false))
        save(ctx, list.take(MAX))
    }

    fun markRead(ctx: Context, id: String) {
        save(ctx, all(ctx).map { if (it.id == id) it.copy(read = true) else it })
    }

    fun markAllRead(ctx: Context) {
        save(ctx, all(ctx).map { it.copy(read = true) })
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().remove(K_LIST).apply()
        onChange?.invoke()
    }

    /**
     * اللي في الواجهة بيسجّل نفسه هنا. السجل بيتكتب من خدمة الإشعارات كمان،
     * ومفيش AppState هناك — فمن غير الإشارة دي الشارة بتفضل ناقصة إشعار:
     * الإشعار بيوصل والدرج لسه عارف الرقم القديم.
     */
    @Volatile
    var onChange: (() -> Unit)? = null

    private fun save(ctx: Context, list: List<Alert>) {
        // الإشارة بعد الكتابة، مش قبلها: اللي بيقرا لازم يلاقي الرقم الجديد
        // وإحنا بنبلّغه، وإلا الشارة تتحسب على الليستة القديمة.

        val arr = JSONArray()
        for (a in list) {
            arr.put(
                JSONObject()
                    .put("id", a.id)
                    .put("at", a.at)
                    .put("title", a.title)
                    .put("body", a.body)
                    .put("read", a.read)
            )
        }
        prefs(ctx).edit().putString(K_LIST, arr.toString()).apply()
        onChange?.invoke()
    }

    /** إذن الإشعارات على الجهاز: 0 لسه ما اتسألناش · 1 مسموح · 2 مقفول. */
    fun permissionState(ctx: Context): Int {
        val on = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else true
        if (!on) return 2
        return if (NotificationManagerCompat.from(ctx).areNotificationsEnabled()) 1 else 2
    }

    /**
     * «جرّب إشعار»: إشعار من التطبيق نفسه، من غير إنترنت.
     * بيرجع false لو الإذن مقفول — واللي حصل بيتكتب في السجل، ممنوع تسكيت.
     */
    fun postTest(ctx: Context): Boolean {
        Notify.ensureChannel(ctx)
        if (permissionState(ctx) != 1) return false
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // النص من نفس باني الإشعارات (Notify.textFor) — مفيش نص إشعار بيتكتب هنا.
        val (title, body) = Notify.textFor("test", "")
        val n = NotificationCompat.Builder(ctx, Notify.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_tooth)
            // زرار «جرّب إشعار» كان الوحيد من غير الأيقونة الكبيرة.
            .setLargeIcon(NotificationCenter.largeIconBitmap(ctx))
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(open)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()
        // **معرّف في نطاق لوحده.** `currentTimeMillis() % 100000` كان بيقع جوه نطاق
        // `nextId()` (1000..101000)، فإشعار «جرّب» كان ممكن يمسح بانر حقيقي.
        NotificationManagerCompat.from(ctx).notify(900000 + (System.currentTimeMillis() % 90000).toInt(), n)
        record(ctx, title, body)
        return true
    }

    /** نسخة القراءة فقط مابتنبّهش — نفس قاعدة Notify. */
    fun notificationsAllowedHere(): Boolean = !BuildConfig.READ_ONLY
}

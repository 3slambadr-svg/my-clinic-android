package com.drbadr.myclinic.core

import android.content.Context

/**
 * حالة مسار التنبيهات — الحقيقة اللي شاشة الإشعارات بتعرضها، مش استنتاج من الإذن.
 *
 * ليه الملف ده موجود: الشاشة كانت بتقول «الإشعارات شغالة على الجهاز ده» لمجرد إن
 * إذن النظام مفتوح، وكانت بتعدّد خمس تنبيهات. الإذن المفتوح معناه إن النظام **هيسمح**
 * لو حاجة بعتت؛ مش معناه إن فيه حاجة بتبعت. الدكتور قرا الجملة دي وصدّقها، ومفيش
 * تنبيه وصل — والجملة هي اللي كذبت، مش الإذن.
 *
 * فاللي بيتسجل هنا حاجتين بيتقاسوا: آخر مرة اتقرأت السحابة فعلاً ([check])، وآخر مرة
 * إشعار خرج فعلاً ([delivered]). الشاشة بتعرضهم بالتاريخ، ولو القراءة وقفت بتقول إنها
 * وقفت. مفيش استنتاج.
 */
object NotifyHealth {

    private const val PREFS = "clinic_notify_health"
    private const val K_CHECK = "last_check_at"
    private const val K_CHECK_SRC = "last_check_src"
    private const val K_DELIVERED = "last_delivered_at"
    private const val K_SERVICE = "service_started_at"

    /**
     * آخر قراءة أقدم من كده = المسار واقف. ٢٥ دقيقة: المزامنة بتلف كل ١٥، فلو عدّت
     * ٢٥ دقيقة من غير قراءة يبقى مفيش حاجة بتقرا — مش إن الجولة لسه ما جاتش.
     */
    const val STALE_MS = 25L * 60L * 1000L

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** جولة قراءة نجحت — من المستمع أو من المزامنة. [source] بيتعرض في الشاشة بالحرف. */
    fun check(ctx: Context, source: String) {
        prefs(ctx).edit()
            .putLong(K_CHECK, System.currentTimeMillis())
            .putString(K_CHECK_SRC, source)
            .apply()
    }

    /** إشعار خرج فعلاً (بعد ما الإذن اتأكد). */
    fun delivered(ctx: Context) {
        prefs(ctx).edit().putLong(K_DELIVERED, System.currentTimeMillis()).apply()
    }

    fun serviceStarted(ctx: Context) {
        prefs(ctx).edit().putLong(K_SERVICE, System.currentTimeMillis()).apply()
    }

    fun lastCheckAt(ctx: Context): Long = prefs(ctx).getLong(K_CHECK, 0L)

    fun lastCheckSource(ctx: Context): String = prefs(ctx).getString(K_CHECK_SRC, "") ?: ""

    fun lastDeliveredAt(ctx: Context): Long = prefs(ctx).getLong(K_DELIVERED, 0L)

    fun serviceStartedAt(ctx: Context): Long = prefs(ctx).getLong(K_SERVICE, 0L)

    /** مفيش قراءة خالص، أو آخر قراءة أقدم من [STALE_MS]. */
    fun stale(ctx: Context): Boolean {
        val at = lastCheckAt(ctx)
        return at == 0L || System.currentTimeMillis() - at > STALE_MS
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().clear().apply()
    }
}

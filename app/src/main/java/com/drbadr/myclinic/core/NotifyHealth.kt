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
    private const val K_SERVICE_REFUSED = "service_refused"
    private const val K_SERVICE_REFUSED_AT = "service_refused_at"
    private const val K_LATENCY = "latency_ms"
    private const val K_LISTENER_ERR = "listener_error"
    private const val K_LISTENER_ERR_AT = "listener_error_at"
    private const val K_PUSH = "last_push_at"
    private const val K_PUSH_DROP = "last_push_drop"
    private const val K_PUSH_DROP_AT = "last_push_drop_at"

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

    /**
     * النظام رفض تشغيل الخدمة الدايمة (سقف، أو منع من البوت، أو نوع مش مقبول).
     *
     * بيتسجل بالسبب بالحرف: قبل كده كان الرفض متبلوع، فالشريط غايب والمستمع ميت
     * ومفيش أي أثر يقول ليه.
     */
    fun serviceRefused(ctx: Context, why: String) {
        prefs(ctx).edit()
            .putString(K_SERVICE_REFUSED, why)
            .putLong(K_SERVICE_REFUSED_AT, System.currentTimeMillis())
            .apply()
    }

    fun lastServiceRefusal(ctx: Context): String = prefs(ctx).getString(K_SERVICE_REFUSED, "") ?: ""

    fun lastServiceRefusalAt(ctx: Context): Long = prefs(ctx).getLong(K_SERVICE_REFUSED_AT, 0L)

    fun lastListenerError(ctx: Context): String = prefs(ctx).getString(K_LISTENER_ERR, "") ?: ""

    fun lastListenerErrorAt(ctx: Context): Long = prefs(ctx).getLong(K_LISTENER_ERR_AT, 0L)

    /**
     * خطأ في المستمع اللحظي (أو العضوية اللي مانعاه يتربط).
     *
     * بيتسجل بالحرف عشان شاشة الإشعارات تقول السبب بدل «شغال» وهي واقفة — نفس
     * الدرس اللي خلى الملف ده موجود أصلًا.
     */
    fun listenerError(ctx: Context, what: String) {
        prefs(ctx).edit()
            .putString(K_LISTENER_ERR, what)
            .putLong(K_LISTENER_ERR_AT, System.currentTimeMillis())
            .apply()
    }

    /**
     * قياس «الكتابة → الإشعار ظهر»، لآخر ٣ مرات (طلب الدكتور ١/١: أرقام مش كلام).
     *
     * الرقم بيتحسب من `createdAt` بتاع المستند نفسه لحد لحظة العرض — فلو الحجز
     * اتسجل على نفس التليفون، الرقم ده هو المسافة الحقيقية من الحفظ للتنبيه، من
     * غير أي تخمين ولا ساعة تانية. القيمة اللي بره المعقول (سالبة أو أكبر من
     * عشر دقايق) مش قياس، فمابتتسجلش.
     */
    fun recordLatency(ctx: Context, ms: Long) {
        if (ms < 0L || ms > 10L * 60L * 1000L) return
        val all = (latencies(ctx) + ms).takeLast(3)
        prefs(ctx).edit().putString(K_LATENCY, all.joinToString(",")).apply()
    }

    fun latencies(ctx: Context): List<Long> =
        (prefs(ctx).getString(K_LATENCY, "") ?: "")
            .split(',')
            .mapNotNull { it.trim().toLongOrNull() }
            .takeLast(3)

    fun lastCheckAt(ctx: Context): Long = prefs(ctx).getLong(K_CHECK, 0L)

    fun lastCheckSource(ctx: Context): String = prefs(ctx).getString(K_CHECK_SRC, "") ?: ""

    fun lastDeliveredAt(ctx: Context): Long = prefs(ctx).getLong(K_DELIVERED, 0L)

    fun serviceStartedAt(ctx: Context): Long = prefs(ctx).getLong(K_SERVICE, 0L)

    /**
     * push وصل من المُرسل واتعرض — ده الدليل الوحيد إن مسار السيرفر شغال على الجهاز
     * ده. مش استنتاج من التوكن ولا من الإذن: التوكن ممكن يتصدر والسكربت مابيبعتش.
     */
    fun pushReceived(ctx: Context) {
        prefs(ctx).edit().putLong(K_PUSH, System.currentTimeMillis()).apply()
    }

    fun lastPushAt(ctx: Context): Long = prefs(ctx).getLong(K_PUSH, 0L)

    /**
     * push وصل واتشال قبل العرض، والسبب [reason] (ثابت من [PushPayload]).
     *
     * بيتسجل **آخر** سبب ووقته، مش عدّاد: الشاشة بتحتاج تقول «آخر push اتشال لأنه
     * لحساب تاني» بدل رقم مالوش معنى.
     */
    fun pushDropped(ctx: Context, reason: String) {
        prefs(ctx).edit()
            .putString(K_PUSH_DROP, reason)
            .putLong(K_PUSH_DROP_AT, System.currentTimeMillis())
            .apply()
    }

    fun lastPushDrop(ctx: Context): String = prefs(ctx).getString(K_PUSH_DROP, "") ?: ""

    fun lastPushDropAt(ctx: Context): Long = prefs(ctx).getLong(K_PUSH_DROP_AT, 0L)

    /** مفيش قراءة خالص، أو آخر قراءة أقدم من [STALE_MS]. */
    fun stale(ctx: Context): Boolean {
        val at = lastCheckAt(ctx)
        return at == 0L || System.currentTimeMillis() - at > STALE_MS
    }

    /**
     * نص حالة الـpush في سطر واحد — **دالة نقية**، بتتفحص باختبار وحدة.
     *
     * ليه موجودة: التطبيق كان بيسجّل [pushReceived] و[pushDropped] و**محدش بيقراهم** —
     * لا الشاشة ولا [NotifyReport]. والسطر اللي اسمه «إشعارات السيرفر» في الشاشة كان
     * نص ثابت («محتاج إعداد») مابيتغيّرش أبدًا، فالدكتور قرا كدبة على شاشته والتنبيهات
     * واقفة من أسابيع (١/١/٢٠٢٧). القرار هنا، والعرض في الشاشة والتقرير — مصدر واحد.
     *
     * الحالتين ممكن يكونوا موجودين (وصل push، وبعده اتشال واحد): الأحدث هو اللي بيتقال،
     * والتاني بيتسجل بتوقيته في التقرير.
     */
    fun serverLine(lastPushAt: Long, drop: String, dropAt: Long, now: Long): String {
        if (serverOk(lastPushAt, dropAt)) return "واصل · آخر مرة " + ago(now - lastPushAt)
        if (drop.isNotBlank() && dropAt > 0L) {
            return "آخر push اتشال: " + dropText(drop) + " · " + ago(now - dropAt)
        }
        if (lastPushAt > 0L) return "واصل · آخر مرة " + ago(now - lastPushAt)
        return "لسه ما وصلش أي push"
    }

    /** آخر إشارة: وصل ولا اتشال؟ نفس ترتيب [serverLine] عشان اللون مايخالفش النص. */
    fun serverOk(lastPushAt: Long, dropAt: Long): Boolean =
        lastPushAt > 0L && (dropAt == 0L || lastPushAt >= dropAt)

    /** سبب الشيل بعربي مفهوم. السبب اللي مش معروف بيتقال بالحرف — مش بيتخبى. */
    fun dropText(reason: String): String = when (reason) {
        PushPayload.DROP_NOT_SIGNED_IN -> "مفيش حساب داخل على الجهاز"
        PushPayload.DROP_OTHER_ACCOUNT -> "الرسالة كانت لحساب تاني"
        PushPayload.DROP_DUPLICATE -> "الحدث كان اتقال قبل كده"
        PushPayload.DROP_EMPTY -> "الرسالة جت من غير نص"
        "lost" -> "فايربيز قال إن رسايل ضاعت"
        else -> reason
    }

    /** «دلوقتي / قبل 3 دقايق / قبل ساعتين / قبل 3 أيام» — من [now] اللي بيدخل، مش من ساعة الجهاز. */
    private fun ago(ms: Long): String {
        if (ms < 60_000L) return "دلوقتي"
        val minutes = ms / 60_000L
        if (minutes < 60L) return "قبل " + Ar.minutes(minutes.toInt())
        val hours = minutes / 60L
        if (hours < 24L) {
            return "قبل " + Ar.count(hours.toInt(), "ساعة", "ساعة", "ساعتين", "ساعات", "ساعة")
        }
        return "قبل " + Ar.days((hours / 24L).toInt())
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().clear().apply()
    }
}

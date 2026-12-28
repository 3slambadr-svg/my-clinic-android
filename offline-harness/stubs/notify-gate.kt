package com.drbadr.myclinic.core

import android.content.Context

/**
 * بديل بوابة إشعارات المدير في الهارنس.
 *
 * الهارنس بيقيس مسار البيانات والطابور، مش الإشعارات؛ والبديل هنا موجود عشان الملفات
 * الحقيقية اللي بتنده عليه (`EventFeed`, `SyncWorker`, `Outbox`, `Diag`) تتجمّع.
 * كل دالة بترجّع «ماحصلش» — يعني الهارنس مايدّعيش إن إشعار خرج.
 */
object NotifyGate {
    /**
     * كل نداء بيتسجّل: (المفتاح، العنوان، النص).
     *
     * قبل كده الستب كان بيرجّع false وما بيسجّلش حاجة، فأي فحص لـ«فيه إشعار قال للدكتور
     * إن في شغل مستني» ماكانش يقدر يشوف النداء أصلاً — الستب كان بيبلعه. اللي بيتقاس
     * هنا إن التطبيق **طلب** الإشعار بالكلام الصح؛ عرضه في شريط النظام حاجة تانية
     * (اختبارات `androidTest/notify`).
     */
    val calls = mutableListOf<Triple<String, String, String>>()
    val cleared = mutableListOf<String>()
    /**
     * افتراضي «مش مدير» — نفس اللي كان، عشان مسارات تانية في الهارنس (EventFeed,
     * SyncWorker, Diag) ماتتغيّرش من تحت رجليها. الفحص اللي بيقيس إشعار بيقول إنه
     * على جهاز مدير بنفسه، وبيرجّعه زي ما كان.
     */
    @Volatile
    var manager = false

    fun isManager(ctx: Context): Boolean = manager

    fun once(
        ctx: Context,
        key: String,
        gapMs: Long,
        title: String,
        body: String,
        route: String,
        details: List<Pair<String, String>> = emptyList()
    ): Boolean {
        if (!manager) return false
        calls += Triple(key, title, body)
        return true
    }

    fun clear(ctx: Context, key: String) { cleared += key }

    fun reset() { calls.clear(); cleared.clear(); manager = false }
}

/**
 * بديل سجل الأحداث ([Audit]) في الهارنس: مابيكتبش حاجة.
 *
 * السجل ده على السحابة، والهارنس بيشتغل على FakeServer بدون مستمعين حقيقيين —
 * فالتأكيد هنا إن النداء بيحصل مش إن المستند اتكتب.
 */
object Audit {
    const val COLLECTION = "audit"
    const val KIND_SCREEN = "screen"
    const val KIND_DELETE = "patient_delete"
    const val KIND_BOOKING_DELETE = "booking_delete"
    const val KIND_PAYMENT_DELETE = "payment_delete"
    private var seq = 0
    fun sessionId(): String = "harness"
    fun nextSeq(): Int = ++seq
    fun write(
        kind: String,
        who: IdentityState.Ready?,
        targetId: String = "",
        targetName: String = "",
        screen: String = "",
        note: String = ""
    ): String? = null

    /**
     * حدث «خطأ في التطبيق» (باتش ٢٩/١٢). الستب بيرجّع معرّف ثابت بدل ما يكتب:
     * الهارنس بيقيس إن النداء بيحصل، مش إن المستند اتكتب على سيرفر حقيقي.
     */
    fun writeError(uid: String, by: String, guard: String, label: String): String? =
        if (uid.isBlank()) null else "harness-error-" + nextSeq()
}

/** بديل قارئ السجل ([AuditFeed]) في الهارنس: مابيربطش مستمع. */
object AuditFeed {
    fun start(ctx: Context, uid: String) {}
    fun stop() {}
}

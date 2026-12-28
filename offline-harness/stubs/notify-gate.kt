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
    fun isManager(ctx: Context): Boolean = false
    fun once(
        ctx: Context,
        key: String,
        gapMs: Long,
        title: String,
        body: String,
        route: String,
        details: List<Pair<String, String>> = emptyList()
    ): Boolean = false
    fun clear(ctx: Context, key: String) {}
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
    fun sessionId(): String = "harness"
    fun write(
        kind: String,
        who: IdentityState.Ready?,
        targetId: String = "",
        targetName: String = "",
        screen: String = ""
    ): String? = null
}

/** بديل قارئ السجل ([AuditFeed]) في الهارنس: مابيربطش مستمع. */
object AuditFeed {
    fun start(ctx: Context, uid: String) {}
    fun stop() {}
}

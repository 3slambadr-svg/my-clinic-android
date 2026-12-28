package com.drbadr.myclinic.core

/**
 * قفل السحابة بالحصة اليومية: إمتى نجرّب تاني.
 *
 * لما الحد المجاني يخلص، فايربيز بترفض كل كتابة بـ`RESOURCE_EXHAUSTED` والنت سليم.
 * إعادة المحاولة على حساب مقفول مش بتحاول تنجح — بتضرب على نفس الحساب المقفول،
 * وبتطوّل القفل، والشاشة تقول «مستني» على الفاضي.
 *
 * **ليه نافذة ثابتة ومش «لحد نص الليل»؟** الحصة اليومية بترجع «حوالين نص الليل بتوقيت
 * المحيط الهادي» (وثيقة فايربيز نفسها بتقول around، مش وقت محدد)، و`RESOURCE_EXHAUSTED`
 * مش دايمًا الحصة اليومية: حد اللحظة الواحدة بيرجع نفس الكود. لو حسبناها «لحد نص الليل»
 * والسبب كان لحظي، بيانات الدكتور تقعد على التليفون ساعات بعد ما السحابة تكون فتحت.
 * النافذة الثابتة أطول من أي حد لحظي، وأقصر من إنها تسيب الطابور واقف ساعات لو السبب
 * كان لحظي: أسوأ حالة إن الكتابة تطلع بعد ما السحابة تفتح بأقل من 45 دقيقة.
 */
internal const val QUOTA_PAUSE_MS = 45L * 60L * 1000L

/** كود فايربيز اللي معناه «الحصة خلصت» — نفس الكود اللي [queuedLabel] بتفهمه. */
internal const val QUOTA_EXHAUSTED_CODE = "RESOURCE_EXHAUSTED"

internal fun quotaExhausted(code: String?): Boolean = code == QUOTA_EXHAUSTED_CODE

/** اللحظة اللي بعدها مسموح نجرّب تاني. */
internal fun quotaPauseFrom(now: Long): Long = now + QUOTA_PAUSE_MS

/** كام مللي ثانية فاضلين قبل المحاولة الجاية: صفر معناها مفيش قفل. */
internal fun quotaPauseLeft(pausedUntil: Long, now: Long): Long {
    val left = pausedUntil - now
    return if (left > 0L) left else 0L
}

/** أول حاجة العامل بيسألها قبل ما يبعت أي حاجة. */
internal sealed interface OutboxStart {
    /** السحابة مقفولة: مفيش محاولة دلوقتي، واللفة الجاية بعد [left] مللي ثانية. */
    data class Locked(val left: Long) : OutboxStart

    /** مفيش قفل: ابعت. */
    data object Send : OutboxStart
}

internal fun outboxStart(pausedUntil: Long, now: Long): OutboxStart {
    val left = quotaPauseLeft(pausedUntil, now)
    return if (left > 0L) OutboxStart.Locked(left) else OutboxStart.Send
}

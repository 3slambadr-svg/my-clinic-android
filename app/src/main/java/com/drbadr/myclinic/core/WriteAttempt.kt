package com.drbadr.myclinic.core

/**
 * محاولة كتابة واحدة = سجل واحد.
 *
 * الضغطة التانية على «حفظ» مش محاولة تانية، هي نفس المحاولة. عشان كده معرّف السجل
 * بيتقرر لما المحاولة تبدأ (الحوار بيتفتح)، مش جوه الضغطة: كل كوميت للمحاولة بيكتب
 * **نفس المستند**، والمستودع أصلاً بيكتب `set(merge)` على المعرّف، والطابور بيعيد نفس
 * المعرّف. يعني دوسة تانية، أو حوار اتبنى من جديد بعد الدوران، أو كتابة اتعادت من
 * الطابور — كلهم نفس السجل، مش سجل جديد.
 *
 * قبل كده المعرّف كان بيتولد جوه `onClick` (`newId("bk")` / `newId("pay")`)، فكل ضغطة
 * كانت بتاخد معرّف جديد — وحارس الـUI هو اللي كان بيمنع التانية. أي طريق تاني للكوميت
 * (حوار ملف المريض، أو الدوران اللي بيرجّع العلم، أو شاشة اتبنت تاني) كان بيكتب سجل
 * تاني، والفلوس بتتحسب مرتين.
 *
 * و[begin] هو الحارس نفسه: أول كوميت بيمشي، والتاني لنفس المحاولة بيرجع فوراً.
 * [end] مقصودة: الكتابة اللي فشلت لازم تتصلّح وتتجرّب تاني — حارس بيقفل الزرار نهائياً
 * عيب جديد مش إصلاح.
 */
class WriteAttempt private constructor(
    /** معرّف السجل اللي المحاولة دي بتكتبه. */
    val id: String,
    private var busy: Boolean
) {

    /** أول كوميت للمحاولة: `true`. التاني وهي شغالة: `false` (ومفيش كتابة). */
    @Synchronized
    fun begin(): Boolean {
        if (busy) return false
        busy = true
        return true
    }

    /** فتح الباب تاني بعد رفض أو فشل، عشان الدكتور يصلّح ويجرّب. */
    @Synchronized
    fun end() {
        busy = false
    }

    @Synchronized
    fun isBusy(): Boolean = busy

    /** اللي بيتحفظ مع الدوران: المعرّف والحارس — مش المعرّف لوحده. */
    fun saveState(): List<Any> = listOf(id, busy)

    companion object {

        /** محاولة جديدة: معرّف جديد لسجل جديد. */
        fun fresh(prefix: String): WriteAttempt = WriteAttempt(newId(prefix), false)

        /** محاولة على سجل موجود (تعديل): المعرّف هو معرّف السجل. */
        fun existing(id: String): WriteAttempt = WriteAttempt(id, false)

        fun restore(state: List<Any>): WriteAttempt =
            WriteAttempt(state[0] as String, state.getOrElse(1) { false } as Boolean)
    }
}

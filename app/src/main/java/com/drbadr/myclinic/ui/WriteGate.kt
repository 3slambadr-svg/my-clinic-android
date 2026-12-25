package com.drbadr.myclinic.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable

/**
 * بوابة كتابة واحدة لكل حوار بيكتب: الضغطة التانية على «احفظ» وهي الأولى شغالة بتترفض.
 *
 * الحاجة المهمة هنا إن العلم نفسه [rememberSaveable] مش remember عادي: الدوران بيعيد
 * بناء الحوار، وremember عادي بيتمسح مع نفس الدوران — فالحارس يتبخر في نص الكتابة
 * والضغطة التانية تدخل على كتابة لسه مخلصتش. ده بالظبط السيناريو اللي البوابة اتعملت له.
 *
 * والقاعدة التانية: البوابة **مابتتسدش للأبد**. أي استثناء بيخرج من البلوك بيفتحها تاني
 * قبل ما يرمي الاستثناء، والفشل العادي بيتفتح بـ [release] — لأن بوابة بتقفل زرار
 * الحفظ نهائياً عيب جديد لابس هدوم الإصلاح.
 */
class WriteGate internal constructor(private val flag: MutableState<Boolean>) {

    val saving: Boolean get() = flag.value

    /** شغّل الكتابة مرة واحدة. لو فيه كتابة شغالة، الضغطة بتترمي بعيد. */
    fun run(block: () -> Unit) {
        if (flag.value) return
        flag.value = true
        try {
            block()
        } catch (t: Throwable) {
            flag.value = false
            throw t
        }
    }

    /** فتح البوابة بعد رفض أو فشل، عشان الدكتور يقدر يصلّح ويجرّب تاني. */
    fun release() {
        flag.value = false
    }
}

@Composable
fun rememberWriteGate(): WriteGate {
    val flag = rememberSaveable { mutableStateOf(false) }
    return remember(flag) { WriteGate(flag) }
}

package com.drbadr.myclinic.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import com.drbadr.myclinic.core.WriteAttempt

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

/**
 * محاولة الكتابة بتاعت حوار: معرّف السجل والحارس، الاتنين بيتحفظوا مع الدوران.
 *
 * [rememberSaveable] مش `remember`: الدوران بيعيد بناء الحوار، و`remember` بيتمسح معاه —
 * فالمعرّف كان بيتغير والحارس يتبخر في نص الكتابة، والدوسة التانية تكتب سجل تاني.
 */
@Composable
fun rememberWriteAttempt(prefix: String): WriteAttempt =
    rememberSaveable(saver = WriteAttemptSaver) { WriteAttempt.fresh(prefix) }

/**
 * محاولة بتتجدّد بعد كل كتابة ناجحة.
 *
 * للحوار اللي بيفضل مفتوح بعد الحفظ — دفعة استور: الدكتور بيسجّل ٤٠٠ وبعدين ٢٠٠ في نفس
 * الحوار. [rememberWriteAttempt] بيمسك معرّف واحد وحارس واحد لعمر الحوار، فالحفظ التاني
 * بيلاقي الحارس مقفول فمايكتبش، ولو كتب بيكتب على **نفس** المستند. هنا كل كتابة ناجحة
 * بتاخد محاولة جديدة: معرّف جديد (سجل جديد) وحارس مفتوح.
 */
@Composable
fun rememberRenewableWriteAttempt(prefix: String): MutableState<WriteAttempt> =
    rememberSaveable(stateSaver = WriteAttemptSaver) { mutableStateOf(WriteAttempt.fresh(prefix)) }

/** نفس الحاجة لحوار بيعدّل سجل موجود: المعرّف هو معرّف السجل. */
@Composable
fun rememberWriteAttemptFor(existingId: String?, prefix: String): WriteAttempt =
    rememberSaveable(existingId, saver = WriteAttemptSaver) {
        existingId?.let { WriteAttempt.existing(it) } ?: WriteAttempt.fresh(prefix)
    }

private val WriteAttemptSaver: Saver<WriteAttempt, Any> = listSaver(
    save = { it.saveState() },
    restore = { WriteAttempt.restore(it) }
)

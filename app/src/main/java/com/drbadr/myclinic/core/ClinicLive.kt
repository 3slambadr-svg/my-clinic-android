package com.drbadr.myclinic.core

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * نوافذ المستمع اللحظي كـ`Flow` مربوط بدورة حياة الشاشة، مش بالعملية.
 *
 * **المشكلة:** كل `ON_START` كان بيعيد فتح ١١ استعلام — يعني قراية كاملة لكل
 * نافذة (٣٠٩ مستند على تليفون الدكتور). عدّاد فايربيج: ٣٥٠٠ قراية في الساعة بين
 * ١٢ و٤ بالليل، ومفيش كتابة واحدة في نفس الوقت (٥٦٠ كتابة في اليوم كله) — يعني
 * إعادة اشتراك، مش استخدام.
 *
 * **الحل:** المستمع بيتفتح أول ما حد يجمع الـflow، ويتقفل في `awaitClose` لما آخر
 * جامع يمشي. الواجهة بتجمعه بـ`repeatOnLifecycle(STARTED)` + `WhileSubscribed(5s)`.
 */
object ClinicLive {

    /** كل تغيير في المرآة بيطلع `Unit`؛ الشاشة بتعيد الرسم بنفسها. */
    fun windows(repo: FirestoreRepo): Flow<Unit> = callbackFlow {
        val close = repo.openLive { trySend(Unit) }
        awaitClose { close() }
    }
}

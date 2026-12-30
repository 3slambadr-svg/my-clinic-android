package com.drbadr.myclinic.core

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.Transaction

/**
 * كتابة متابعة **بحقول محددة**، ومن غير ما ترجّع حالة قديمة على السحابة.
 *
 * العيب اللي الدالة دي بتقفله (الدكتور ٣٠/١٢): `addFollowUp` كان بيبني خريطة فيها
 * **كل** الحقول من نسخة الجهاز — `date` و`rollCount` و`rolledAt` و`prevDate` و`done`.
 * يعني جهاز بنسخة قديمة بيكتب التاريخ القديم و`done = false` فوق اللي على السحابة.
 * ده اللي رجّع سجل «ايه سعد» لـ18/12، وهو نفس نوع العيب اللي خلّى الدكتور يقول
 * «كل ما حاجة تتصلح حاجة تبوظ».
 *
 * القاعدة دلوقتي:
 *  - **الإنشاء** بيكتب كل الحقول (مفيش نسخة قبلها).
 *  - **التعديل** بيكتب الحقول اللي **اتغيّرت فعلاً** عن النسخة اللي الجهاز شافها بس.
 *  - وقبل ما يكتب، **معاملة (transaction)** بتقرا المستند من السحابة: لو حقل من
 *    الحقول اللي إحنا بنكتبها اتغيّر على السحابة بعد ما الجهاز قراه، الكتابة
 *    **بترفض** — مش بتكتب فوق شغل جهاز تاني. (`followUpTransaction`.)
 *
 * اللي **مش** هنا: دمج تلقائي بين نسختين. زي الدفعات: الدمج قرار الدكتور مش قرار
 * التطبيق، فالحالة الغلط بتقول سببها ومحدش بيخسر كتابة في صمت.
 */
internal enum class FollowUpOutcome { WROTE, NOTHING, CONFLICT, MISSING }

internal object FollowUpWrite {

    /** كل حقول المستند — للإنشاء، وللمقارنة. */
    fun fields(f: FollowUp, uid: String, now: String): Map<String, Any?> = mapOf(
        "patientId" to f.patientId, "patientName" to f.patientName,
        "date" to f.due.toString(), "note" to f.note,
        "everyDays" to f.everyDays, "done" to f.done, "cancelled" to f.cancelled,
        "missedCount" to f.missedCount, "rollCount" to f.rollCount,
        "origDate" to (f.origDate?.toString() ?: ""),
        "rollFrom" to (f.rollFrom?.toString() ?: ""),
        "rolledAt" to (f.rolledAt?.toString() ?: ""),
        "bookingId" to f.bookingId, "closedAt" to f.closedAt,
        "lastAction" to f.lastAction,
        "lastActionAt" to (f.lastActionAt?.toString() ?: ""),
        "missedOn" to (f.missedOn?.toString() ?: ""),
        "prevDate" to (f.prevDate?.toString() ?: ""),
        "updatedBy" to uid, "updatedAt" to now
    )

    /** الحقول اللي اتغيّرت فعلاً. مفيش تغيير = `updatedBy`/`updatedAt` بس. */
    fun changed(base: FollowUp, next: FollowUp, uid: String, now: String): Map<String, Any?> {
        val nextAll = fields(next, uid, now)
        val baseAll = fields(base, "", "")
        return nextAll.filter { (k, v) ->
            k == "updatedBy" || k == "updatedAt" || baseAll[k] != v
        }
    }

    /** القيم اللي الجهاز كان شايفها في نفس الحقول — أساس المقارنة مع السحابة. */
    fun baseOf(base: FollowUp, keys: Set<String>): Map<String, Any?> =
        fields(base, "", "").filterKeys { it in keys }

    /** تغيير حقيقي ولا مجرد `updatedAt`؟ */
    fun hasRealChange(intended: Map<String, Any?>): Boolean =
        intended.keys.any { it != "updatedBy" && it != "updatedAt" }
}

/**
 * حارس الكتابة: بيقرا المستند جوه معاملة، وبيرفض لو حقل من اللي بنكتبه اتغيّر على
 * السحابة بعد آخر قراية للجهاز. بيرجّع (النتيجة، أسماء الحقول المتعارضة).
 */
internal fun followUpTransaction(
    tx: Transaction,
    ref: DocumentReference,
    intended: Map<String, Any?>,
    baseValues: Map<String, Any?>
): Pair<FollowUpOutcome, String> {
    val snap = tx.get(ref)
    if (!snap.exists()) return FollowUpOutcome.MISSING to ""
    val server = snap.getData().orEmpty()
    val moved = intended.keys.filter { k ->
        k != "updatedBy" && k != "updatedAt" && server[k] != baseValues[k]
    }
    if (moved.isNotEmpty()) return FollowUpOutcome.CONFLICT to moved.joinToString(",")
    tx.update(ref, intended)
    return FollowUpOutcome.WROTE to ""
}

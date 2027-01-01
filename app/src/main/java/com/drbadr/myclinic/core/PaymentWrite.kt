package com.drbadr.myclinic.core

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Transaction

/**
 * كتابة دفعة **مرة واحدة**، ومن غير ما تمسح دفعة تانية.
 *
 * ليه transaction مش `set(merge)`: المستند اللي بيتكتب مرتين بمبلغين مختلفين (نفس
 * المعرّف) كان التاني بيمسح الأول في صمت — فلوس بتضيع بلا أثر. القاعدة:
 * **دفعة اتسجلت ماتضيعش وماتتضاعفش**.
 *
 * - المستند مش موجود → بيتكتب.
 * - موجود بنفس المبلغ ونفس اللي سجّله → خلص خلاص (بالظبط مرة).
 * - موجود بمبلغ أو مسجّل مختلف → **مفيش أي مبلغ بيتغيّر**: بيتكتب مستند تعارض جنبه
 *   فيه المبلغين والاتنين اللي سجّلوا والوقتين، والأصلي بيفضل زي ما هو. الدمج
 *   التلقائي مش قرار التطبيق — ده قرار الدكتور.
 *
 * **الدالة دي هي الحارس الوحيد**، وبتتنادى من المسارين: `OutboxWorker` لما بيفرّغ
 * الطابور، و`FirestoreRepo.addPayment` لما بيكتب وهو أونلاين. قبل كده كانت في
 * الطابور بس، فالكتابة الأونلاين كانت `set(merge)` بيعدّي من غير أي فحص.
 */
internal enum class PaymentOutcome { WROTE, ALREADY, CONFLICT }

/**
 * نوع مستند التعارض (`kind`). مستند التعارض بيتكتب **جوّه مجموعة `payments`** جنب
 * الدفعة الأصلية (القرار في [paymentTransaction])، والماركر ده هو اللي بيخلّي قارئ
 * الدفعات يعرف إنه مش دفعة: `rowOf("payments")` بيرجّع `null` عليه، وإلا جهاز بيفتح
 * بعد تعارض كان يشوف صف دفعة بصفر جنيه وتاريخ ١٩٧٠.
 */
internal const val PAYMENT_CONFLICT_KIND = "payment_conflict"

/**
 * قرار الحارس على مستند دفعة واحد — **قاعدة بس، من غير Firebase**.
 *
 * ليه دالة لوحدها: القاعدة اللي بتمنع دفعتين متزامنتين هي السطور التلاتة اللي تحت،
 * ولازم تتحاكم في تست عادي من غير جهاز ولا سحابة. [paymentTransaction] بتقرا المستند
 * وتنادي الدالة دي وتنفّذ اللي ترجّعه، فاللي بيتقاس هنا هو اللي بيشتغل فعلًا.
 *
 * - المستند مش موجود → كتابة.
 * - موجود بنفس المبلغ ونفس اللي سجّله → خلص خلاص (إعادة محاولة، مش دفعة تانية).
 * - غير كده → **تعارض**: مفيش أي مبلغ بيتغيّر في المستند الأصلي.
 *
 * ومفيش حالة رابعة بتكتب فوق مبلغ موجود — ده اللي كان بيخلي ٣٠٠ جنيه تختفي.
 */
internal fun paymentStep(
    exists: Boolean,
    storedAmount: Double,
    storedBy: String,
    incomingAmount: Double,
    incomingBy: String
): PaymentOutcome = when {
    !exists -> PaymentOutcome.WROTE
    storedAmount == incomingAmount && storedBy == incomingBy -> PaymentOutcome.ALREADY
    else -> PaymentOutcome.CONFLICT
}

/** المبلغ بالقرش: التطبيق بيحسب بالقرش، والسحابة بتخزّن بالجنيه. */
internal fun piasters(amount: Double): Long = Math.round(amount * 100.0)

internal fun paymentTransaction(
    tx: Transaction,
    ref: DocumentReference,
    id: String,
    map: Map<String, Any?>
): Pair<PaymentOutcome, PaymentConflict?> {
    val incoming = (map["amount"] as? Number)?.toDouble() ?: 0.0
    val incomingBy = map["by"] as? String ?: ""

    val snap = tx.get(ref)
    val stored = (snap.get("amount") as? Number)?.toDouble() ?: 0.0
    val storedBy = snap.getString("by") ?: ""
    when (paymentStep(snap.exists(), stored, storedBy, incoming, incomingBy)) {
        PaymentOutcome.WROTE -> {
            tx.set(ref, map)
            return PaymentOutcome.WROTE to null
        }
        PaymentOutcome.ALREADY -> return PaymentOutcome.ALREADY to null
        PaymentOutcome.CONFLICT -> Unit
    }
    // المعرّف فيه جزء عشوائي مش الوقت بس: جهازين بيسجّلوا تعارضين على نفس الدفعة في نفس
    // المللي ثانية كانوا بيكتبوا نفس المستند، وواحد منهم كان بيمسح التاني — يعني سؤال
    // ضايع من غير ما حد يعرف. (نفس سبب `newId` في `Ids.kt`.)
    val conflictId = id + "-conflict-" + System.currentTimeMillis().toString(36) + "-" +
        java.util.UUID.randomUUID().toString().replace("-", "").take(8)
    tx.set(
        ref.parent.document(conflictId),
        mapOf(
            "kind" to PAYMENT_CONFLICT_KIND,
            "paymentId" to id,
            "patientId" to (map["patientId"] ?: ""),
            "visitId" to (map["visitId"] ?: ""),
            // اللي في السحابة
            "existingAmount" to stored,
            "existingBy" to storedBy,
            "existingUid" to (snap.getString("updatedBy") ?: ""),
            "existingAt" to (snap.getString("createdAt") ?: ""),
            // اللي جاي من الجهاز التاني
            "incomingAmount" to incoming,
            "incomingBy" to incomingBy,
            "incomingUid" to (map["updatedBy"] ?: ""),
            "incomingAt" to (map["createdAt"] ?: ""),
            "resolved" to false,
            "at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )
    )
    return PaymentOutcome.CONFLICT to PaymentConflict(
        conflictDocId = conflictId,
        paymentId = id,
        patientId = map["patientId"] as? String ?: "",
        patientName = map["patientName"] as? String ?: "",
        // معرّف الحجز: الـcheckout بيسمّي الدفعة `pay` + معرّف الحجز، فبنعرفه من
        // المعرّف نفسه لو الحقل مش موجود.
        bookingId = (map["bookingId"] as? String)
            ?: id.removePrefix("pay").takeIf { id.startsWith("pay") && it.isNotBlank() } ?: "",
        visitId = map["visitId"] as? String ?: "",
        amountA = piasters(stored),
        byA = storedBy,
        atA = (snap.getString("createdAt") ?: "").let { runCatching { java.time.Instant.parse(it).toEpochMilli() }.getOrDefault(0L) },
        amountB = piasters(incoming),
        byB = incomingBy,
        atB = System.currentTimeMillis(),
        bookingLabel = map["bookingLabel"] as? String ?: ""
    )
}

/** نفس الحارس، على شكل `Task` — للـworker (بـawait) وللمسار المباشر (بمستمعين). */
internal fun writePaymentOnce(
    db: FirebaseFirestore,
    ref: DocumentReference,
    id: String,
    map: Map<String, Any?>
): Task<Pair<PaymentOutcome, PaymentConflict?>> =
    db.runTransaction { tx -> paymentTransaction(tx, ref, id, map) }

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
    if (!snap.exists()) {
        tx.set(ref, map)
        return PaymentOutcome.WROTE to null
    }
    val stored = (snap.get("amount") as? Number)?.toDouble() ?: 0.0
    val storedBy = snap.getString("by") ?: ""
    if (stored == incoming && storedBy == incomingBy) return PaymentOutcome.ALREADY to null
    val conflictId = id + "-conflict-" + System.currentTimeMillis()
    tx.set(
        ref.parent.document(conflictId),
        mapOf(
            "kind" to "payment_conflict",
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

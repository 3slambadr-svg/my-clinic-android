package com.drbadr.myclinic.core

/**
 * نتيجة كتابة سجل واحد بشرط الوقت.
 *
 * **الملف ده مؤقت.** التعريف الأصلي بيتولد في `FirestoreRepo.kt` على كوميت الليد
 * (`upsertRecord`)، والنسخة دي موجودة هنا بس عشان الفرع ده يكومپايل لوحده لحد ما
 * الكوميت ده يوصل `main`. **أول ما يوصل: امسح الملف ده** (أو امسح تعريفاته هو —
 * واحد منهم بس يفضل، تعريفين لنفس الاسم في نفس الباكدج = كومپايل فاشل).
 *
 * الشكل هنا مطابق للي في `FirestoreRepo.kt` بالحرف.
 */
enum class UpsertOutcome { CREATED, UPDATED, CONFLICT, SKIPPED, FAILED }

/**
 * [currentUpdatedAt] = اللي في السحابة دلوقتي (ملي ثانية)، أو `null` لو المستند
 * مالوش `updatedAt` أو مش موجود.
 */
data class UpsertResult(
    val outcome: UpsertOutcome,
    val currentUpdatedAt: Long?,
    val message: String = ""
) {
    /** اتكتب فعلًا؟ (إنشاء أو تعديل) — الباقي كله «مفيش كتابة». */
    val wrote: Boolean get() = outcome == UpsertOutcome.CREATED || outcome == UpsertOutcome.UPDATED
}

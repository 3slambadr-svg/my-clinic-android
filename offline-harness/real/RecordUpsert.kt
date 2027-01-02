package com.drbadr.myclinic.core

/**
 * **الواجهة اللي الاسترجاع بيكتب من خلالها — تعريف واحد للاسم، مش اتنين.**
 *
 * `UpsertResult` و`UpsertOutcome` معرّفين في `FirestoreRepo.kt` (جنب الدالة اللي
 * بترجّعهم). `core/RestoreMerge.kt` كان بيعرّفهم تاني، واتنين بنفس الاسم في نفس
 * الحزمة = كومبايل فاشل. القرار: تعريف `FirestoreRepo.kt` هو الأصل، والاسترجاع
 * بيمر من هنا.
 *
 * التوقيع هنا **مطابق حرفيًا** لتوقيع `FirestoreRepo.upsertRecord` — أي فرق بينهم
 * بيتحول لخطأ كومبايل، وده مقصود: الواجهة دي عقد، مش نسخة.
 */
interface RecordUpsert {
    /**
     * رفع سجل واحد بشرط:
     *  - مش موجود → `CREATED`.
     *  - موجود و`expectUpdatedAtBefore` = وقت آخر تعديل في السحابة → `UPDATED`.
     *  - موجود والوقت مختلف → `CONFLICT` (مفيش كتابة).
     *  - موجود و`expectUpdatedAtBefore == null` → `SKIPPED` (مفيش كتابة).
     *  - فشل شبكة/قواعد → `FAILED` مع الرسالة (مابيرميش).
     */
    suspend fun upsertRecord(
        collection: String,
        id: String,
        fields: Map<String, Any?>,
        expectUpdatedAtBefore: Long?
    ): UpsertResult
}

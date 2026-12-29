package com.drbadr.myclinic.core

/**
 * أثر نقل الصنف من استور لاستور — نفس اللي الصفحة بتكتبه في `supplyMoveTo`
 * (`app.js:5461`): الاستور الجديد، الحالة «مطلوب»، تاريخ الإرسال بيتفضّى،
 * والاستور اللي اتساب بيتسجل في `movedFrom` مع وقت النقل.
 *
 * ليه في مكان واحد: النقل بيحصل من مكانين (حوار الصنف الواحد، و«نقل الباقي»)،
 * وكان كل واحد بيكتب اللي يفتكره. تاريخ إرسال قديم بيفضل معروض على الصنف
 * («اتبعت 29/12») وهو رجع «مطلوب» عند استور تاني — والجملة دي بتتقرا غلط.
 */
object SupplyMove {

    /** نسخة الصنف بعد النقل — للحفظ، وللعرض في نفس اللحظة من غير قراءة تانية. */
    fun applied(item: Supply, targetStoreId: String, at: String): Supply = item.copy(
        storeId = targetStoreId,
        status = "need",
        orderedAt = "",
        movedFrom = item.storeId,
        movedAt = at
    )

    /** نفس الحقول كخريطة كتابة، لمسار التعديل الجزئي (`patchExisting`). */
    fun fields(targetStoreId: String, from: String, at: String): Map<String, Any?> = mapOf(
        "storeId" to targetStoreId,
        "status" to "need",
        "orderedAt" to "",
        "movedFrom" to from,
        "movedAt" to at
    )
}

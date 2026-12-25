package com.drbadr.myclinic.core

/**
 * سجل الأخطاء واحد لكل العملية، مش واحد لكل اللي بيكتب فيه.
 *
 * [Diagnostics] كانت بتتعمل من جديد في `SyncWorker` و `BackupWorker`، وكل واحدة
 * بتكتب في قايمة خاصة بيها وترميها بعد الشغل. يعني كل فشل من ناحية الخدمة —
 * مزامنة وقعت، نسخة درايف فشلت، فحص الأعطال الدوري — كان بيتكتب في حاجة
 * مالهاش قارئ، وشاشة «سجل الأخطاء» تفضل نضيفة والدكتور يفتكر إن مفيش مشكلة.
 *
 * من غير Compose هنا عن قصد: الخدمات بتوصل للسجل ده من غير واجهة.
 */
object Diag {
    val instance = Diagnostics()

    fun record(guard: String, cause: String, action: String, account: String = "—") =
        instance.record(guard, cause, action, account)
}

package com.drbadr.myclinic.core

/**
 * نص الإشعار المسموح — دالة واحدة، بره أي كود أندرويد عشان تتفحص باختبار وحدة
 * من غير محاكي.
 *
 * اللي بيدخل هنا: نوع الحدث (`kind`) واسم اللي سجّله (`by`). اللي مابيدخلش أبدًا:
 * اسم مريض، مبلغ، خدمة، تليفون. ده مش تفضيل — ده شرط (SPEC 12.3)، والفحص الساكن
 * S12 بيدوّر على أي نص إشعار مبني من حقل بيانات.
 *
 * التفاصيل (الاسم والمبلغ) بتتسجل في السجل المحلي ورا القفل، وبتتبني في
 * [EventDetails] — ملف تاني خالص، عشان النص اللي بيروح لشاشة الموبايل يفضل نضيف
 * بحكم التركيب مش بحكم المراجعة.
 */
object NotifyText {

    const val KIND_BOOKING = "booking"
    const val KIND_PAYMENT = "payment"
    const val KIND_TEST = "test"
    const val KIND_EVENT = "event"

    fun forKind(kind: String, by: String): Pair<String, String> {
        val title = when (kind) {
            KIND_BOOKING -> "حجز جديد"
            KIND_PAYMENT -> "دفعة جديدة"
            KIND_TEST -> "إشعار تجريبي"
            else -> "تحديث في العيادة"
        }
        // **مفيش «افتح التطبيق للتفاصيل» خلاص** (قراره 28/12 23:34: كل إشعار يعرّف نفسه).
        // ولو اللي سجّل مش معروف، بنقولها بصراحة بدل نص عام مالوش معلومة.
        val body = when {
            kind == KIND_TEST -> "لو شفت ده على شاشة الموبايل يبقى الإشعارات شغالة تمام"
            by.isBlank() -> "سجّله: حد تاني"
            kind == KIND_PAYMENT -> "سجّلها: $by"
            else -> "سجّله: $by"
        }
        return title to body
    }
}

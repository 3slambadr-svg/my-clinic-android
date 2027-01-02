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

    /**
     * نص الإشعار النهائي.
     *
     * [details] هو سطر `EventDetails` (اسم · مبلغ · مين). لو جاي ونضيف، **هو** النص —
     * مفيش نص عام بدله (قراره 28/12 23:34). لو مش جاي أو فاضي، بنبني نص من النوع
     * واللي سجّل، وأي نص بيطلع فاضي بياخد [safeBody] بدل ما يتبعت فراغ.
     */
    fun forKind(kind: String, by: String, details: Pair<String, String>? = null): Pair<String, String> {
        val title = when (kind) {
            KIND_BOOKING -> "حجز جديد"
            KIND_PAYMENT -> "دفعة جديدة"
            KIND_TEST -> "إشعار تجريبي"
            else -> "تحديث في العيادة"
        }
        val fromDetails = details?.takeIf {
            it.first.isNotBlank() && it.second.isNotBlank() && it.second != "افتح التطبيق للتفاصيل"
        }
        if (fromDetails != null) return fromDetails.first to fromDetails.second
        val body = when {
            kind == KIND_TEST -> "لو شفت ده على شاشة الموبايل يبقى الإشعارات شغالة تمام"
            by.isBlank() -> "سجّله: حد تاني"
            kind == KIND_PAYMENT -> "سجّلها: $by"
            else -> "سجّله: $by"
        }
        val safeBody = body.ifBlank { "تحديث في العيادة" }
        return title to safeBody
    }
}

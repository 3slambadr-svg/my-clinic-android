package com.drbadr.myclinic.core

/**
 * حقول مستند العيادة (`clinics/main2`) اللي الشاشات بتقراها — من غير `ownerUid`.
 *
 * ليه ملف لوحده: نفس القراية بتستخدمها `loadAll` (مرة عند الفتح) والمستمع اللحظي
 * (`watchClinic`). قبل كده المستند كان بيتقرا مرة واحدة بس، فحقل زي `expenseCats`
 * اللي بيتغيّر من جهاز تاني (الدكتور يضيف نوع أو يشيله) ماكانش يوصل غير لما التطبيق
 * يتقفل ويتفتح — نفس عائلة عيب «الدوا بيتمسح ومابيوصلش»، بس على مستند مش مجموعة.
 *
 * والدالة هنا **خالصة**: بتاخد `d.data` وترجّع القيم، فبتتقاس بتست من غير فايربيز.
 */
data class ClinicSettings(
    val name: String = "",
    val subtitle: String = "",
    val phone: String = "",
    val address: String = "",
    val hours: String = "",
    /** `null` = المستند مافيهوش قيمة صالحة، فاللي عنده قيمة قديمة يسي بها. */
    val overdueDays: Long? = null,
    val expenseCats: List<String> = emptyList(),
    val supplyTemplate: String = "",
    /**
     * **الترحيل من السيرفر** (١/١): لو مفتوح، العميل مابيحسبش «النهاردة» من ساعة
     * التليفون خالص — الحجوزات والمتابعات بينقلها سكريبت السيرفر مرة في اليوم بتاريخ
     * السيرفر، والتطبيق بيقرا بس.
     *
     * ليه في مستند العيادة مش في الكود: يتفتح ويتقفل من غير بناء جديد، وكل الأجهزة
     * بتاخده في نفس اللحظة (نفس سبب `overdueDays`). **الافتراضي مقفول**: لينا مايتفتحش
     * إلا بعد ما السكريبت يشتغل فعلًا، وإلا مفيش حاجة هتترحّل.
     */
    val rolloverOnServer: Boolean = false
) {
    companion object {
        fun from(data: Map<String, Any?>?): ClinicSettings {
            if (data == null) return ClinicSettings()
            fun text(k: String): String = (data[k] as? String) ?: ""
            // `overdueDays` جوه `settings` في مستند العيادة، مش على المستوى الأول.
            val settings = data["settings"] as? Map<*, *>
            val days = ((settings?.get("overdueDays") as? Number) ?: (data["overdueDays"] as? Number))
                ?.toLong()?.takeIf { it > 0L }
            val onServer = ((settings?.get("rolloverOnServer") as? Boolean)
                ?: (data["rolloverOnServer"] as? Boolean)) == true
            val cats = (data["expenseCats"] as? List<*>)
                ?.mapNotNull { it as? String } ?: emptyList()
            return ClinicSettings(
                name = text("name"),
                subtitle = text("subtitle"),
                phone = text("phone"),
                address = text("address"),
                hours = text("hours"),
                overdueDays = days,
                expenseCats = ExpenseCats.stored(cats),
                rolloverOnServer = onServer,
                supplyTemplate = text("supplyTemplate").ifBlank {
                    (settings?.get("supplyTemplate") as? String) ?: ""
                }
            )
        }
    }
}

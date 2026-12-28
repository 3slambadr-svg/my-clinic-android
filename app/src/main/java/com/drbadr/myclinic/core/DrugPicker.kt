package com.drbadr.myclinic.core

/**
 * اللي قايمة الأدوية في الروشتة بتعرضه للسؤال اللي مكتوب في خانة الدوا — في دالة
 * واحدة بره الشاشة عشان تتقاس بتست.
 *
 * **ليه دالة مش سطور جوّه الكومبوزابل:** القايمة كانت بتتقري من المستودع من غير أي
 * حالة Compose بتتقرا معاها، فإضافة دوا أو مسحه مابيعملوش إعادة رسم: سطر
 * «+ إضافة «...» لقائمة الأدوية» بيفضل معروض والدوا الجديد ما بيظهرش (P27). القرار
 * «نعرض السطر ولا لأ» و«إيه اللي مطابق» بقى هنا، والشاشة بتقراه وتعيد الرسم على
 * عدّاد الكتابات — والحكم نفسه ليه تست.
 *
 * [offerAdd] بيستخدم `arabicKey` مش `equals`: «أوجمنتين» و«اوجمنتين» دوا واحد،
 * وسطر الإضافة كان بيظهر جنب الدوا الموجود لو الفرق همزة.
 */
data class DrugPickerView(
    val found: List<Drug>,
    val offerAdd: Boolean,
    val typed: String
)

/** الأدوية المطابقة لما الدكتور كتبه، وهل يتعرض سطر الإضافة. */
fun drugPickerView(all: List<Drug>, query: String): DrugPickerView {
    val q = query.trim()
    val found = if (q.isEmpty()) all else all.filter { nameMatches(q, it.name) }
    val typed = arabicKey(q)
    val offerAdd = q.isNotEmpty() && all.none { arabicKey(it.name) == typed }
    return DrugPickerView(found, offerAdd, q)
}

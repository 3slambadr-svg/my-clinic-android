package com.drbadr.myclinic.ui.skins

import com.drbadr.myclinic.R

/**
 * خريطة الأيقونة الأساسية لنسخها التلاتة (`ic_out_*` / `ic_fill_*` / `ic_two_*`).
 *
 * التطبيق بيرسم الأيقونات بـ`R.drawable.ic_x`، والثيم بيقول [IconSet] بس — التحويل
 * هنا، في مكان واحد، فمفيش شاشة بتعرف اسم مجموعة.
 *
 * الأيقونة اللي مالهاش نسخ (زي `ic_stat_tooth`) بترجع زي ما هي: **النسخة الأصلية
 * مش بتتشال**، والمجموعة بتغطي اللي ليها بديل.
 */
private val VARIANTS: Map<Int, Triple<Int, Int, Int>> = mapOf(
    R.drawable.ic_alert to Triple(R.drawable.ic_out_alert, R.drawable.ic_fill_alert, R.drawable.ic_two_alert),
    R.drawable.ic_bell to Triple(R.drawable.ic_out_bell, R.drawable.ic_fill_bell, R.drawable.ic_two_bell),
    R.drawable.ic_bookings to Triple(R.drawable.ic_out_bookings, R.drawable.ic_fill_bookings, R.drawable.ic_two_bookings),
    R.drawable.ic_box to Triple(R.drawable.ic_out_box, R.drawable.ic_fill_box, R.drawable.ic_two_box),
    R.drawable.ic_chart to Triple(R.drawable.ic_out_chart, R.drawable.ic_fill_chart, R.drawable.ic_two_chart),
    R.drawable.ic_chat to Triple(R.drawable.ic_out_chat, R.drawable.ic_fill_chat, R.drawable.ic_two_chat),
    R.drawable.ic_home to Triple(R.drawable.ic_out_home, R.drawable.ic_fill_home, R.drawable.ic_two_home),
    R.drawable.ic_logout to Triple(R.drawable.ic_out_logout, R.drawable.ic_fill_logout, R.drawable.ic_two_logout),
    R.drawable.ic_menu to Triple(R.drawable.ic_out_menu, R.drawable.ic_fill_menu, R.drawable.ic_two_menu),
    R.drawable.ic_moon to Triple(R.drawable.ic_out_moon, R.drawable.ic_fill_moon, R.drawable.ic_two_moon),
    R.drawable.ic_patients to Triple(R.drawable.ic_out_patients, R.drawable.ic_fill_patients, R.drawable.ic_two_patients),
    R.drawable.ic_payments to Triple(R.drawable.ic_out_payments, R.drawable.ic_fill_payments, R.drawable.ic_two_payments),
    R.drawable.ic_receipt to Triple(R.drawable.ic_out_receipt, R.drawable.ic_fill_receipt, R.drawable.ic_two_receipt),
    R.drawable.ic_rx to Triple(R.drawable.ic_out_rx, R.drawable.ic_fill_rx, R.drawable.ic_two_rx),
    R.drawable.ic_search to Triple(R.drawable.ic_out_search, R.drawable.ic_fill_search, R.drawable.ic_two_search),
    R.drawable.ic_settings to Triple(R.drawable.ic_out_settings, R.drawable.ic_fill_settings, R.drawable.ic_two_settings),
    R.drawable.ic_trash to Triple(R.drawable.ic_out_trash, R.drawable.ic_fill_trash, R.drawable.ic_two_trash),
    R.drawable.ic_wallet to Triple(R.drawable.ic_out_wallet, R.drawable.ic_fill_wallet, R.drawable.ic_two_wallet),
)

/**
 * أيقونة الثيم: النسخة المطلوبة لو موجودة، وإلا الأصلية.
 *
 * [fillWhenSelected] بيخصّ المجموعة المفرّغة: النموذج في مينيمال بيفتح تعبئة
 * `.ic-fill` للتاب المفتوح بس (`.t-minimal .tab.is-on .ic-fill`). باقي المجموعات
 * مابتتغيّرش بالاختيار.
 */
fun iconFor(base: Int, set: IconSet, selected: Boolean = false, fillWhenSelected: Boolean = false): Int {
    val v = VARIANTS[base] ?: return base
    return when (set) {
        IconSet.OUTLINE -> if (selected && fillWhenSelected) v.second else v.first
        IconSet.FILLED -> v.second
        IconSet.TWO_TONE -> v.third
    }
}

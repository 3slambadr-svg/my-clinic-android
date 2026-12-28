package com.drbadr.myclinic.ui

import android.content.Intent
import com.drbadr.myclinic.core.Wa

/**
 * إرسال الروشتة على واتساب بيزنس.
 *
 * الشكل بقى في مكان واحد: [Wa.chatLink] / [Wa.intent] — `intent://send?phone=…&text=…`
 * بـ`scheme=whatsapp` و`package=com.whatsapp.w4b` (نفس `waLink` في الصفحة، app.js:185).
 * كل زرار واتساب في التطبيق بيمشي على نفس الدالة، فمفيش نسخة تانية تتصلّح لوحدها.
 *
 * قبل كده كان `https://wa.me/<رقم>` مع `setPackage(com.whatsapp.w4b)`. لو واتساب
 * بيزنس مابيعرّفش فلتر VIEW على `https://wa.me`، `startActivity` بيرمي
 * `ActivityNotFoundException` والتطبيق يقول «واتساب بيزنس مش متسطب» على تليفون
 * متسطب عليه وفيه شغل بيتبعت.
 */
object RxShare {
    fun intent(phone: String, text: String): Intent? = Wa.intent(phone, text, business = true)
}

/**
 * رقم مصري للصيغة الدولية: 01000000001 -> 201000000001. أقل من ٩ أرقام = مش رقم.
 *
 * على المستوى الأعلى مش جوّه `RxShare`: `PatientScreen` بيستوردها بالاسم
 * (`import com.drbadr.myclinic.ui.international`) وبينادي عليها من زرار واتساب،
 * فلما كانت جوّه الأوبجكت البناء وقع بـ`Unresolved reference` في acceptance#645.
 *
 * القاعدة نفسها في `Wa.number` (مكان واحد للتطبيق كله، زي الصفحة): «00» في الأول
 * بتتشال و«01…» بتبقى «201…». الدالة دي بس بترفض اللي أقصر من رقم.
 */
fun international(phone: String): String? = Wa.number(phone).takeIf { it.length >= 9 }

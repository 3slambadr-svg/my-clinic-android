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

    /**
     * **يفتح شات المريض في واتساب بيزنس. وبس** (قراره 28/12 23:40: «زر واتس ده يفتح
     * شات المريض بس، والنسخ ده انا هنسخ قبل ما ادخل»).
     *
     * مفيش صورة بتتبعت، ومفيش نص بيتحط في الشات، ومفيش نسخ تلقائي. اللي اتعمل قبل كده
     * (PNG + FileProvider + ACTION_SEND) **اترجع** — الدكتور عايز الشات نفسه، والنسخ
     * بيعمله بإيده من زرار «انسخ الروشتة» قبل ما يدخل.
     */
    fun chatIntent(phone: String): Intent? = Wa.intent(phone, "", business = true)
}

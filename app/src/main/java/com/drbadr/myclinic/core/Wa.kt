package com.drbadr.myclinic.core

import android.content.Intent
import android.net.Uri

/**
 * كل أزرار واتساب في التطبيق بتمشي من هنا — نفس قاعدة الصفحة (`app.js:121-165`):
 * الرقم بيتطبّع الأول، ورسايل المرضى بتروح على واتساب **بزنس** (`com.whatsapp.w4b`)،
 * وطلب المستلزمات هو الاستثناء الوحيد اللي بيروح على الواتساب العادي (`com.whatsapp`).
 *
 * الحاجة الوحيدة اللي بتتغير هي اسم الحزمة؛ التطبيع والرابط في مكان واحد، عشان
 * مايبقاش في التطبيق تلات نسخ من نفس القاعدة وواحدة منهم تتصلّح لوحدها.
 */
object Wa {

    const val BUSINESS = "com.whatsapp.w4b"
    const val REGULAR = "com.whatsapp"

    /**
     * `waNumber` في الصفحة: أرقام بس، و«00» في الأول بتتشال، و«01xxxxxxxxx» المصرية
     * تبقى «20xxxxxxxxx». فاضي = مفيش رقم، ومفيش زرار.
     */
    fun number(phone: String): String {
        var d = phone.filter { it.isDigit() }
        if (d.isEmpty()) return ""
        if (d.startsWith("00")) d = d.substring(2)
        if (d.startsWith("0")) d = "20" + d.substring(1)
        else if (d.length == 10 && d.startsWith("1")) d = "20" + d
        return d
    }

    /** رابط `wa.me` بالنص المتعبّى — نفس `waLink` في الصفحة. */
    fun link(phone: String, text: String): String {
        val n = number(phone)
        if (n.isEmpty()) return ""
        val q = if (text.isBlank()) "" else "?text=" + Uri.encode(text)
        return "https://wa.me/$n$q"
    }

    /**
     * الـ intent اللي بيفتح واتساب على الرقم بالنص. `null` لما مفيش رقم.
     * لو الحزمة المطلوبة مش متسطبة، أندرويد بيروح للرابط اللي في نفس الـ URI.
     */
    fun intent(phone: String, text: String, business: Boolean = true): Intent? {
        val url = link(phone, text)
        if (url.isEmpty()) return null
        return Intent(Intent.ACTION_VIEW, Uri.parse(url))
            .setPackage(if (business) BUSINESS else REGULAR)
    }
}

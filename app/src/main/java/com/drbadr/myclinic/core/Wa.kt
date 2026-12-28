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
     *
     * الرقم بيتكتب على لوحة مفاتيح عربية بـ٠١٢٣٤٥٦٧٨٩ كتير (نفس الحالة اللي [Fmt.latinDigits]
     * مكتوبة عشانها)، و`isDigit` بتقبلها زي ما هي — فكان الرابط بيطلع فيه حروف مش أرقام
     * والشات مايفتحش على المريض. التحويل بيحصل هنا مرة واحدة، قبل أي تطبيع.
     *
     * وأي حاجة أقل من 9 أرقام أو أكتر من 15 مش رقم تليفون: بترجع فاضي، فالزرار مايظهرش
     * بدل ما يفتح شات على رقم ناقص (يعني على حد تاني).
     */
    fun number(phone: String): String {
        var d = Fmt.latinDigits(phone).filter { it.isDigit() }
        if (d.isEmpty()) return ""
        if (d.startsWith("00")) d = d.substring(2)
        if (d.startsWith("0")) d = "20" + d.substring(1)
        else if (d.length == 10 && d.startsWith("1")) d = "20" + d
        return if (d.length in 9..15) d else ""
    }

    /** رابط `wa.me` بالنص المتعبّى — نفس `waLink` في الصفحة. */
    fun link(phone: String, text: String): String {
        val n = number(phone)
        if (n.isEmpty()) return ""
        val q = if (text.isBlank()) "" else "?text=" + Uri.encode(text)
        return "https://wa.me/$n$q"
    }

    /**
     * رابط الإرسال اللي بيروح لـ`startActivity` — نفس شكل الصفحة (`waLink`، app.js:185):
     * `intent://send?phone=…&text=…` بـ`scheme=whatsapp` و`package=` الحزمة،
     * و`S.browser_fallback_url` هو نفس احتياطي الصفحة.
     *
     * ليه مش `https://wa.me` على طول: لو التطبيق المستهدف مابيعرّفش فلتر VIEW على
     * `wa.me`، `startActivity` بيرمي `ActivityNotFoundException` — والزرار يقول
     * «واتساب بيزنس مش متسطب» على تليفون متسطب عليه. الـ`intent://` بيخاطب سكيمة
     * `whatsapp://` اللي التطبيقين بيعرّفوها.
     *
     * `null` = مفيش رقم.
     */
    fun chatLink(phone: String, text: String, business: Boolean = true): String? {
        val n = number(phone)
        if (n.isEmpty()) return null
        val pkg = if (business) BUSINESS else REGULAR
        val web = "https://wa.me/$n" + if (text.isBlank()) "" else "?text=" + Uri.encode(text)
        val q = "?phone=$n" + if (text.isBlank()) "" else "&text=" + Uri.encode(text)
        return "intent://send$q#Intent;scheme=whatsapp;package=$pkg;S.browser_fallback_url=" +
            Uri.encode(web) + ";end"
    }

    /**
     * الـ intent اللي بيفتح واتساب على الرقم بالنص. `null` لما مفيش رقم.
     *
     * رسايل المرضى على [BUSINESS] دايمًا. الاستثناء الوحيد `business = false`
     * (طلب المستلزمات من المتجر) — ده بيروح على الواتساب الشخصي بقرار الدكتور.
     */
    fun intent(phone: String, text: String, business: Boolean = true): Intent? {
        val link = chatLink(phone, text, business) ?: return null
        return runCatching { Intent.parseUri(link, Intent.URI_INTENT_SCHEME) }.getOrNull()
    }
}

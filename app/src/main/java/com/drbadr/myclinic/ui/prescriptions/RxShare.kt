package com.drbadr.myclinic.ui

import android.content.Intent
import android.net.Uri
import com.drbadr.myclinic.core.Wa

/**
 * إرسال الروشتة على واتساب بيزنس — بنفس شكل الرابط اللي الصفحة بتستعمله (`waLink`،
 * `app.js:186`)، لأنه هو اللي مُجرَّب على أندرويد:
 *
 * `intent://send?phone=…&text=…` بـ`scheme=whatsapp` و`package=com.whatsapp.w4b`.
 *
 * قبل كده كان `https://wa.me/<رقم>` مع `setPackage(com.whatsapp.w4b)`. لو واتساب
 * بيزنس مابيعرّفش فلتر VIEW على `https://wa.me`، `startActivity` بيرمي
 * `ActivityNotFoundException` والتطبيق يقول «واتساب بيزنس مش متسطب» على تليفون
 * متسطب عليه وفيه شغل بيتبعت. الـ`intent://` بيخاطب سكيمة `whatsapp://` اللي
 * التطبيقين بيعرّفوها.
 *
 * و`S.browser_fallback_url` هو نفس احتياطي الصفحة: لو الحزمة مش موجودة، أندرويد
 * بيفتح الرابط العادي بدل ما يفشل. في التطبيق الحالة دي بترجع `null`/استثناء
 * والشاشة بتقول السبب، زي ما هي.
 */
object RxShare {
    fun intent(phone: String, text: String): Intent? {
        val n = international(phone) ?: return null
        val web = "https://wa.me/$n" + if (text.isBlank()) "" else "?text=" + Uri.encode(text)
        val q = "?phone=$n" + if (text.isBlank()) "" else "&text=" + Uri.encode(text)
        val link = "intent://send$q#Intent;scheme=whatsapp;package=" + Wa.BUSINESS +
            ";S.browser_fallback_url=" + Uri.encode(web) + ";end"
        return runCatching { Intent.parseUri(link, Intent.URI_INTENT_SCHEME) }.getOrNull()
    }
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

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

    /** واتساب بيزنس الأول، وبعده واتساب العادي — بأمره 28/12 23:38. */
    private const val BIZ = "com.whatsapp.w4b"
    private const val NORMAL = "com.whatsapp"

    /**
     * **الروشتة تتبعت صورة، مش نص** (قراره 28/12 23:38: «أضغط واتساب تتبعت علطول
     * بشكل صورة مش كتابة»).
     *
     * الصورة هي **نفس الورقة اللي على الشاشة** — `RxPaper.pages` بيرسمها مرة واحدة،
     * والشاشة والواتساب والطباعة كلهم بياخدوا منها. مفيش رسمة تانية للتصميم.
     *
     * واتساب **مابيسمحش بالإرسال الأوتوماتيك**: الشير بيفتح والمريض بيتاختار
     * والإرسال بيده. اللي اتوعد بيه الدكتور هو ده بالظبط.
     *
     * لو مفيش واتساب خالص بيرجع null، واللي بينادي بيقول للمستخدم.
     */
    fun imageIntent(ctx: android.content.Context, pages: List<android.graphics.Bitmap>): Intent? {
        if (pages.isEmpty()) return null
        val files = runCatching {
            val dir = java.io.File(ctx.cacheDir, "rx-share").apply { mkdirs() }
            pages.mapIndexed { i, bmp ->
                val f = java.io.File(dir, "rx-" + System.currentTimeMillis() + "-" + i + ".png")
                java.io.FileOutputStream(f).use { out -> bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out) }
                f
            }
        }.getOrNull() ?: return null
        // نفس الـ FileProvider اللي التطبيق بيستخدمه لتقرير الإشعارات: مجلد الكاش
        // كله مكشوف منه (`notify_report_paths.xml`)، فمفيش حاجة زيادة في المانيفست.
        val authority = ctx.packageName + ".notifyreport"
        val uris = files.mapNotNull { f ->
            runCatching { androidx.core.content.FileProvider.getUriForFile(ctx, authority, f) }.getOrNull()
        }
        if (uris.isEmpty()) return null
        val send = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uris.first())
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/png"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            }
        }
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        // واتساب بيزنس لو متسطب، وإلا العادي.
        for (pkg in listOf(BIZ, NORMAL)) {
            val targeted = Intent(send).setPackage(pkg)
            if (targeted.resolveActivity(ctx.packageManager) != null) return targeted
        }
        return null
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

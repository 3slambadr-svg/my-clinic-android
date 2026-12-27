package com.drbadr.myclinic.layout

/**
 * نص الشاشة بعد ما نشيل منه اللي مش حرف: علامات الاتجاه والمسافات الغريبة.
 *
 * ليه: `Fmt.time` بيحط **مسافة غير قابلة للكسر** قبل ص/م (SPEC 107) عشان «4:30 م»
 * مايتقسمش على سطرين و«م» مايبقاش لوحده في أول السطر اللي بعده. أي فحص بيدوّر على
 * مسافة عادية بيطلع أحمر على شاشة سليمة — والفحص اللي بيفشل على الصح أسوأ من مفيش فحص.
 *
 * والقاعدة نفسها بتفضل متفحوصة: [hasNoBreakBeforeMeridiem] بيتأكد إن اللي قبل ص/م
 * مسافة غير قابلة للكسر فعلاً، فلو حد رجّع مسافة عادية الفحص بيحمر.
 */
object TextNorm {

    private val BIDI = charArrayOf(
        '\u200E', '\u200F', '\u061C',
        '\u202A', '\u202B', '\u202C', '\u202D', '\u202E'
    )

    /** للمقارنة: المسافة غير القابلة للكسر تبقى مسافة عادية، وعلامات الاتجاه تتشال. */
    fun normalise(s: String): String {
        val out = StringBuilder(s.length)
        for (c in s) {
            when {
                c in BIDI -> {}
                c == '\u00A0' -> out.append(' ')
                else -> out.append(c)
            }
        }
        return out.toString().trim().replace(Regex(" {2,}"), " ")
    }

    /** القاعدة نفسها: المسافة اللي قبل ص/م لازم تكون غير قابلة للكسر. */
    fun hasNoBreakBeforeMeridiem(s: String): Boolean =
        Regex("\\d:\\d{2}\u00A0(ص|م)").containsMatchIn(s)

    /** تاريخ بالأرقام: 26/12/2026 — مفيش اسم شهر ولا رقم عربي. */
    fun isNumericDate(s: String): Boolean =
        Regex("^\\d{2}/\\d{2}/\\d{4}$").matches(s.trim())
}

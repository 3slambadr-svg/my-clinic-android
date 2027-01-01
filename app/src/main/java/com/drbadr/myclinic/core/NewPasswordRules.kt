package com.drbadr.myclinic.core

/**
 * شروط الباسورد الجديد (طلب الدكتور ١/١ ٥:٠٢ ص): «٨ حروف على الأقل · حروف وأرقام ·
 * ميكونش نفس القديم · تأكيد الباسورد».
 *
 * القواعد هنا مش في الشاشة: الشاشة بتنادي الدالة دي، والتست بيقيسها من غير جهاز.
 * كل نص راجع هو اللي بيتعرض للمستخدم بالحرف.
 */
object NewPasswordRules {

    const val MIN_LENGTH = 8

    /** أول مشكلة في الباسورد الجديد، أو `null` لو سليم. */
    fun problem(old: String, fresh: String, confirm: String): String? {
        if (fresh.isBlank()) return "اكتب الباسورد الجديد"
        if (fresh.length < MIN_LENGTH) return "الباسورد الجديد لازم $MIN_LENGTH حروف على الأقل"
        if (fresh.none { it.isLetter() } || fresh.none { it.isDigit() }) {
            return "لازم حروف وأرقام مع بعض"
        }
        if (old.isNotBlank() && fresh == old) return "الجديد لازم يختلف عن القديم"
        if (confirm != fresh) return "التأكيد مش زي الباسورد"
        return null
    }
}

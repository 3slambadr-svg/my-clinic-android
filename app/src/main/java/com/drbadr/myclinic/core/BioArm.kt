package com.drbadr.myclinic.core

import android.content.Context

/**
 * مين مسموح له يفتح بالبصمة على الجهاز ده.
 *
 * SPEC 239: «الخروج بيمسح كل حاجة … والقفل بالبصمة بيتوقف لحد ما الحساب اللي بعده
 * يدخل بالباسورد مرة — ممنوع حساب يورث فتح بصمة حساب قبله». وSPEC 249: أول دخول
 * على الجهاز باسورد، وبعد كده البصمة هي الطريق الأساسي.
 *
 * التنفيذ: مستخدم واحد بس مسجّل في المفتاح، وهو اللي كتب باسورده آخر مرة. أي حساب
 * تاني — حتى لو البصمة متسجلة على الموبايل — `bioMode` بيرجع `null` والشاشة بتطلب
 * باسورد. الفتح بالبصمة بيتوقف كمان على `signOut`.
 */
object BioArm {

    private const val PREFS = "clinic_bio"
    private const val K_ARMED = "armed_uid"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** الحساب ده كتب باسوره صح: البصمة بقت طريقه من المرة الجاية. */
    fun arm(ctx: Context, uid: String) {
        if (uid.isBlank()) return
        prefs(ctx).edit().putString(K_ARMED, uid).apply()
    }

    /** البصمة مفتوحة للحساب ده بس. */
    fun armedFor(ctx: Context?, uid: String?): Boolean {
        if (ctx == null || uid.isNullOrBlank()) return false
        return prefs(ctx).getString(K_ARMED, "") == uid
    }

    /** الخروج: مفيش بصمة لحد ما حساب يدخل باسوره. */
    fun disarm(ctx: Context?) {
        ctx ?: return
        prefs(ctx).edit().remove(K_ARMED).apply()
    }
}

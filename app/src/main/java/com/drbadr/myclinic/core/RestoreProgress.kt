package com.drbadr.myclinic.core

import android.content.Context

/**
 * تقدّم الاسترجاع، محفوظ كل ٤٠٠ سجل.
 *
 * **ليه:** استرجاع عيادة كاملة ممكن يكون آلاف السجلات. لو العملية اتقتلت في النص
 * (مكالمة، النظام قتل التطبيق، البطارية)، اللي اتكتب بيفضل مكتوب — بس الدكتور
 * كان بيشوف «الاسترجاع ماحصلش» من غير ما يعرف إن نص البيانات رجعت، فيعيد من الأول
 * أو يفتكر إن حاجة ضاعت. الختم ده بيخلّي الاسترجاع يقول «وصلت لكذا سجل».
 *
 * **والأمان:** إعادة التشغيل آمنة لأن كل سجل بيتكتب بمعرّفه والموجود بيتخطى — فالسجل
 * اللي اتكتب قبل القتل مش بيتكتب تاني ولا بيتضاعف.
 */
object RestoreProgress {

    private const val PREFS = "restore_progress"
    private const val STEP = 400

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** مفتاح التشغيلة: النسخة نفسها (بصمتها) — مش الوقت. */
    fun keyOf(raw: String): String = BackupCanon.sha256(raw).take(16)

    fun records(ctx: Context?, key: String): Int =
        ctx?.let { prefs(it).getInt(key, 0) } ?: 0

    /** بيتنادى مع كل سجل؛ بيتكتب على القرص كل [STEP] سجل بس (مش ٤٠٠ كتابة). */
    fun tick(ctx: Context?, key: String, written: Int) {
        if (ctx == null || written % STEP != 0) return
        prefs(ctx).edit().putInt(key, written).apply()
    }

    fun finish(ctx: Context?, key: String, written: Int) {
        ctx ?: return
        prefs(ctx).edit().putInt(key, written).apply()
    }

    fun clear(ctx: Context?, key: String) {
        ctx ?: return
        prefs(ctx).edit().remove(key).apply()
    }

    /** سطر للدكتور: «اتكتب قبل كده في محاولة سابقة». */
    fun resumeLine(ctx: Context?, key: String): String? {
        val n = records(ctx, key)
        return if (n > 0) "المحاولة اللي قبل كده كتبت $n سجل — اللي موجود بيتخطى ومابيتكتبش مرتين" else null
    }
}

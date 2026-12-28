package com.drbadr.myclinic.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * دفعة اتكتبت من جهازين بنفس المعرّف وبمبلغين مختلفين.
 *
 * الـtransaction في [Outbox] بيمنع إن مبلغ يمسح التاني: المستند الأصلي مايتلمسش، وبيتكتب
 * مستند تعارض جنبه. السجل ده هو نسخة الجهاز من التعارض — عشان الدكتور يشوفه ويقرر،
 * ويعيش بعد ما التطبيق يتقفل.
 *
 * **مش بديل عن مستند التعارض في السحابة.** السحابة فيها الحقيقة اللي الصفحة والسكريبت
 * بيقروا منها؛ ده هنا عشان الشاشة تلاقي حاجة تعرضها وهي أوفلاين كمان.
 */
data class PaymentConflict(
    val paymentId: String,
    val patientId: String,
    val visitId: String,
    /** اللي في السحابة (اللي اتكتب الأول). */
    val existingAmount: Double,
    val existingBy: String,
    /** اللي جاي من الجهاز التاني. */
    val incomingAmount: Double,
    val incomingBy: String,
    /** وقت ما الجهاز ده عرف بالتعارض. */
    val at: Long
)

object PaymentConflicts {

    private const val PREFS = "clinic_payment_conflicts"
    private const val KEY = "conflicts"
    /** سقف صغير: التعارض نادر، ولو وصل ٥٠ يبقى فيه مشكلة أكبر من السجل ده. */
    private const val KEEP = 50

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun load(ctx: Context): MutableList<PaymentConflict> {
        val raw = prefs(ctx).getString(KEY, "") ?: ""
        if (raw.isBlank()) return mutableListOf()
        val out = mutableListOf<PaymentConflict>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out.add(
                    PaymentConflict(
                        paymentId = o.optString("paymentId"),
                        patientId = o.optString("patientId"),
                        visitId = o.optString("visitId"),
                        existingAmount = o.optDouble("existingAmount", 0.0),
                        existingBy = o.optString("existingBy"),
                        incomingAmount = o.optDouble("incomingAmount", 0.0),
                        incomingBy = o.optString("incomingBy"),
                        at = o.optLong("at", 0L)
                    )
                )
            }
        } catch (e: Exception) {
            // سجل اتخرب (نسخة قديمة/كتابة اتقطعت): بنسيبه فاضي بدل ما الشاشة تقع.
            return mutableListOf()
        }
        return out
    }

    private fun save(ctx: Context, list: List<PaymentConflict>) {
        val arr = JSONArray()
        for (c in list.takeLast(KEEP)) {
            arr.put(
                JSONObject().apply {
                    put("paymentId", c.paymentId)
                    put("patientId", c.patientId)
                    put("visitId", c.visitId)
                    put("existingAmount", c.existingAmount)
                    put("existingBy", c.existingBy)
                    put("incomingAmount", c.incomingAmount)
                    put("incomingBy", c.incomingBy)
                    put("at", c.at)
                }
            )
        }
        prefs(ctx).edit().putString(KEY, arr.toString()).apply()
    }

    /** بيتنادى من الـoutbox لحظة ما مستند التعارض بيتكتب في السحابة. */
    fun record(ctx: Context, c: PaymentConflict) {
        if (c.paymentId.isBlank()) return
        val all = load(ctx)
        // نفس الدفعة مرتين = تعارض واحد. الأحدث بيحل محل الأقدم.
        all.removeAll { it.paymentId == c.paymentId }
        all.add(c)
        save(ctx, all)
    }

    fun list(ctx: Context): List<PaymentConflict> = load(ctx).sortedByDescending { it.at }

    fun has(ctx: Context, paymentId: String): Boolean =
        load(ctx).any { it.paymentId == paymentId }

    /** الدكتور قرر: التعارض بيتشال من السجل، والصف بيرجع لحالته الطبيعية. */
    fun resolve(ctx: Context, paymentId: String) {
        val all = load(ctx)
        all.removeAll { it.paymentId == paymentId }
        save(ctx, all)
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().remove(KEY).apply()
    }
}

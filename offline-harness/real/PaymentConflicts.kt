package com.drbadr.myclinic.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * دفعة اتكتبت من جهازين على نفس المستند بمبلغين مختلفين — سؤال مستني قرار الدكتور.
 *
 * الـtransaction في [Outbox] بيمنع إن مبلغ يمسح التاني: المستند الأصلي مايتلمسش، وبيتكتب
 * مستند تعارض جنبه. السجل ده هو نسخة الجهاز من التعارض، عشان الشاشة تلاقي حاجة تعرضها
 * وهي أوفلاين كمان، ويعيش بعد ما التطبيق يتقفل.
 *
 * **مش بديل عن مستند التعارض في السحابة.** السحابة فيها الحقيقة اللي الصفحة والسكريبت
 * بيقروا منها.
 *
 * **الاسم والفورم هنا متفقين مع الشغل المتوازي** (٣٠ دقيقة قبل الفجر، ٢٩/١٢): أي حد
 * بيبني شاشة القرار أو تست بيمشي على [PaymentConflict] و[PaymentConflicts] زي ما هما.
 *
 * المبالغ **بالقرش** (Long) زي باقي حساب الفلوس في التطبيق، مش Double.
 */
data class PaymentConflict(
    /** `<id>-conflict-<rev>` — نفس معرّف المستند في السحابة. */
    val conflictDocId: String,
    /** مستند الدفعة الأصلي. */
    val paymentId: String,
    val patientId: String,
    val patientName: String,
    val bookingId: String,
    val visitId: String,
    /** اللي في السحابة (اتكتب الأول). */
    val amountA: Long,
    val byA: String,
    val atA: Long,
    /** اللي جاي من الجهاز التاني. */
    val amountB: Long,
    val byB: String,
    val atB: Long,
    /**
     * «28/12 3:00 م — حشو» بدل معرّف الحجز الخام.
     *
     * الحجز مش دايماً متاح وقت الكتابة (الدفعة ممكن تكون على الحساب)، فبيتسجّل لو معانا
     * وقتها، والشاشة بتعرضه لو موجود وإلا بتقول «زيارة من غير حجز».
     */
    val bookingLabel: String = ""
)

object PaymentConflicts {

    private const val PREFS = "clinic_payment_conflicts"
    private const val KEY = "conflicts"
    /** التعارض نادر؛ لو وصل ٥٠ يبقى فيه مشكلة أكبر من السجل ده. */
    private const val KEEP = 50

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun all(ctx: Context): List<PaymentConflict> {
        val raw = prefs(ctx).getString(KEY, "") ?: ""
        if (raw.isBlank()) return emptyList()
        val out = mutableListOf<PaymentConflict>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("conflictDocId")
                if (id.isBlank()) continue
                out.add(
                    PaymentConflict(
                        conflictDocId = id,
                        paymentId = o.optString("paymentId"),
                        patientId = o.optString("patientId"),
                        patientName = o.optString("patientName"),
                        bookingId = o.optString("bookingId"),
                        visitId = o.optString("visitId"),
                        amountA = o.optLong("amountA", 0L),
                        byA = o.optString("byA"),
                        atA = o.optLong("atA", 0L),
                        amountB = o.optLong("amountB", 0L),
                        byB = o.optString("byB"),
                        atB = o.optLong("atB", 0L),
                        bookingLabel = o.optString("bookingLabel")
                    )
                )
            }
        } catch (e: Exception) {
            // سجل اتخرب (كتابة اتقطعت): بنسيبه فاضي بدل ما الشاشة تقع.
            return emptyList()
        }
        return out.sortedByDescending { it.atB }
    }

    private fun save(ctx: Context, list: List<PaymentConflict>) {
        val arr = JSONArray()
        for (c in list.takeLast(KEEP)) {
            arr.put(
                JSONObject().apply {
                    put("conflictDocId", c.conflictDocId)
                    put("paymentId", c.paymentId)
                    put("patientId", c.patientId)
                    put("patientName", c.patientName)
                    put("bookingId", c.bookingId)
                    put("visitId", c.visitId)
                    put("amountA", c.amountA)
                    put("byA", c.byA)
                    put("atA", c.atA)
                    put("amountB", c.amountB)
                    put("byB", c.byB)
                    put("atB", c.atB)
                    put("bookingLabel", c.bookingLabel)
                }
            )
        }
        prefs(ctx).edit().putString(KEY, arr.toString()).apply()
    }

    /** بيتنادى من الـoutbox لحظة ما مستند التعارض بيتكتب في السحابة. */
    fun add(ctx: Context, c: PaymentConflict) {
        if (c.conflictDocId.isBlank()) return
        val list = all(ctx).toMutableList()
        // نفس المستند مرتين = تعارض واحد.
        list.removeAll { it.conflictDocId == c.conflictDocId }
        list.add(c)
        save(ctx, list)
    }

    /** الدكتور قرر — التعارض بيتشال، والصف بيرجع لحالته الطبيعية. */
    fun remove(ctx: Context, conflictDocId: String) {
        val list = all(ctx).toMutableList()
        list.removeAll { it.conflictDocId == conflictDocId }
        save(ctx, list)
    }

    fun pendingForVisit(ctx: Context, visitId: String): PaymentConflict? =
        if (visitId.isBlank()) null else all(ctx).firstOrNull { it.visitId == visitId }

    fun pendingVisitIds(ctx: Context): Set<String> =
        all(ctx).mapNotNull { it.visitId.takeIf { v -> v.isNotBlank() } }.toSet()

    /**
     * الفلوس المتنازع عليها اللي **لسه ماحدش قرر فيها** — بتتشال من إجمالي المديونية
     * لحد ما يجاوب، عشان الصفر الصامت مايبلعش دفعة.
     *
     * المبلغ اللي بيتشال هو [PaymentConflict.amountB] — اللي الجهاز ده سجّله وطلع عليه
     * تعارض — لأن ده الرقم اللي التطبيق بيحسبه في الرصيد دلوقتي.
     */
    fun pendingAmount(ctx: Context): Long = all(ctx).sumOf { it.amountB }

    fun clear(ctx: Context) {
        prefs(ctx).edit().remove(KEY).apply()
    }
}

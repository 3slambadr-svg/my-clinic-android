package com.drbadr.myclinic.core

import java.time.LocalDate
import java.time.ZoneId

/** لون الخلية: عادي، أو أخضر (المحصّل)، أو أحمر (صافي كاش سالب — SPEC 4.10). */
enum class SummaryTone { PLAIN, OK, DANGER }

/** خلية في ملخص الفترة: عنوان، رقم، وسطر صغير تحته. */
data class SummaryCell(
    val label: String,
    val value: String,
    val hint: String,
    val tone: SummaryTone = SummaryTone.PLAIN
)

/**
 * ملخص الفترة كامل — الأرقام والعناوين من مكان واحد.
 *
 * الشاشة بترسم اللي هنا ومابتقررش رقم ولا عنوان لوحدها، عشان الاختبار يقدر يقيس
 * العناوين والقيم على JVM من غير جهاز (اختبار Compose هنا على الجهاز بس).
 */
data class PeriodSummary(
    val cells: List<SummaryCell>,
    val net: SummaryCell,
    val visits: Int,
    val patients: Int,
    val payments: Int,
    /** مفيش حركة في الفترة: الشاشة بتقول «مفيش بيانات في الفترة دي» بدل صفوف أصفار. */
    val empty: Boolean
)

/**
 * «ملخص الفترة» زي الصفحة بالحرف (SPEC §4.10 و`app.js:2807-2820`): أربع خلايا
 * (مريض مختلف، قيمة الخدمات، المحصّل، المصروفات) وتحتها **صافي الكاش**.
 *
 * - **قيمة الخدمات ≠ المحصّل:** الأولى اللي اتعمل في الفترة، والتانية اللي اتقبض فيها
 *   (SPEC §5.7). ممنوع يتجمعوا.
 * - **صافي الكاش ممكن يبقى سالب** وبيتعرض بالسالب وبالأحمر — ده الاستثناء الوحيد لقاعدة
 *   «مفيش سالب» (SPEC §5.7)، عشان `Money.text` بيشيل الإشارة، فبنكتبها هنا.
 * - **مريض مختلف:** بيتعد مرة واحدة في الفترة، سواء عنده زيارة، أو خصم، أو متابعة
 *   اتعلّمت «حضر» (`periodActivity` في الصفحة، `app.js:2607-2624`). صف مريضه اتمسح
 *   مابيدخلش، زي الصفحة بالحرف.
 * - **الخصومات مش خلية** في الصفحة (الخلية الرابعة هي المصروفات). SPEC سطر 501
 *   (4 خلايا) وسطر 1215 (ي5، خمسة وفيها الخصومات) متعارضين، والقرار للدكتور.
 */
fun ClinicRepo.periodSummary(from: LocalDate, to: LocalDate): PeriodSummary {
    val money = Money(this)
    val totals = money.periodTotals(from, to)
    val fromIso = from.toString()
    val toIso = to.toString()
    val zone = ZoneId.systemDefault()

    var visits = 0
    var expenseCount = 0
    val patientIds = linkedSetOf<String>()

    for (p in patients()) {
        for (v in visitsOf(p.id)) {
            val d = v.at.atZone(zone).toLocalDate()
            if (!d.isBefore(from) && !d.isAfter(to)) {
                visits++
                patientIds += p.id
            }
        }
        for (d0 in discountsOf(p.id)) {
            val day = d0.date.take(10)
            if (day.length == 10 && day >= fromIso && day <= toIso) patientIds += p.id
        }
    }
    for (e in expenses()) {
        val d = e.at.atZone(zone).toLocalDate()
        if (!d.isBefore(from) && !d.isAfter(to)) expenseCount++
    }
    // المتابعة اللي اتحضرت: الحقل في التطبيق `done` + `closedAt` (الصفحة بتقرا
    // `lastAction === 'attended'` و`lastActionAt`) — نفس المعنى، والحقل اللي موجود.
    for (f in followUps()) {
        if (!f.done || f.cancelled) continue
        val day = f.closedAt.take(10)
        if (day.length == 10 && day >= fromIso && day <= toIso) patientIds += f.patientId
    }

    val net = totals.netCash
    val netText = if (net < 0L) "−" + money.text(-net) else money.text(net)

    return PeriodSummary(
        cells = listOf(
            SummaryCell("مريض مختلف", patientIds.size.toString(), Ar.visits(visits)),
            SummaryCell("قيمة الخدمات", money.text(totals.charged), "إجمالي الأسعار"),
            SummaryCell("المحصّل", money.text(totals.collected), Ar.payments(totals.payments), SummaryTone.OK),
            SummaryCell("المصروفات", money.text(totals.expenses), Ar.expenses(expenseCount))
        ),
        net = SummaryCell(
            "صافي الكاش", netText, "المحصّل − المصروفات",
            if (net < 0L) SummaryTone.DANGER else SummaryTone.OK
        ),
        visits = visits,
        patients = patientIds.size,
        payments = totals.payments,
        empty = visits == 0 && patientIds.isEmpty() && expenseCount == 0 &&
            totals.charged == 0L && totals.collected == 0L && totals.expenses == 0L
    )
}

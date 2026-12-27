package com.drbadr.myclinic.ui.patients

import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Visit

/*
 * أرقام ملف المريض: الحساب بس، من غير أي Compose.
 *
 * الملف ده منفصل عن الشاشة عشان الحساب يتشغّل ويتقاس على JVM لوحده. الحساب اللي
 * جوه ملف فيه Compose مابيتشغّلش غير على جهاز، والفرق بين رقمين كان بيوصل للدكتور
 * قبل ما حد يقدر يقيسه.
 */


/**
 * أرقام ملف المريض — نفس تعريفات الصفحة (`app.js` 1552-1562، 2171-2193) حرفيًا،
 * مش استنتاج من عندنا. الفرق بين تعريف و«اللي يشبهه» هو إن رقمه يختلف عن ورقه.
 */
class PatientMoney(
    val currentVisitNet: Double,
    val currentVisitDate: java.time.Instant?,
    val carried: Double,
    val balance: Double,
    /** false لما القراءة لسه ناقصة — بنعرض فراغ مش رقم من نصف بيانات. */
    val ready: Boolean
) {
    val hasVisits: Boolean get() = currentVisitDate != null
}

/** مجموع بنود الزيارة قبل خصمها (recGross). */
private fun recGross(v: Visit): Double = v.services.sumOf { it.price * it.qty }

/** خصم الزيارة: خصمها المسجّل، أو الفرق بين بنودها وسعرها المخزّن (recDiscount). */
private fun recDiscount(v: Visit): Double {
    if (v.discount > 0.0) return v.discount
    val gross = recGross(v)
    val price = v.priceOverride ?: (gross - v.discount)
    val diff = gross - price
    return if (diff > 0.001) diff else 0.0
}

private fun r2(v: Double): Double = Math.round(v * 100.0) / 100.0

/**
 * بنود الزيارة زي `recItems` في الصفحة (app.js:3490): الاسم وسعره، من غير أي جمع.
 * الاسم الفاضي بيطلع «خدمة» — نفس اللي `recItemsHTML` بيعمله.
 */
fun visitItems(v: Visit): List<Pair<String, Double>> =
    v.services.map { (it.name.trim().ifBlank { "خدمة" }) to it.price }

/** مجموع بنود الزيارة قبل خصمها — `recGross`. */
fun visitGross(v: Visit): Double = recGross(v)

/** خصم الزيارة — `recDiscount`: المسجّل، أو الفرق بين بنودها وسعرها المخزّن. */
fun visitDiscount(v: Visit): Double = recDiscount(v)

/**
 * charges = مجموع `price` المخزّن على كل زيارة (مش مجموع بنودها).
 * paid = مجموع المدفوعات. fileDisc = خصومات الملف (خصم الزيارة مش منها).
 * bal = charges − paid − fileDisc.
 * curNet = بنود آخر زيارة − خصمها، والمدفوعات مش داخلة فيها.
 * olderNet = charges − curNet، والمدفوعات بتتخصم من الأقدم للأحدث،
 * فاللي بيفضل من القديم هو carried، محصور بين صفر والرصيد الكلي.
 */
fun patientMoney(repo: ClinicRepo, patientId: String): PatientMoney {
    val visits = repo.visitsOf(patientId).sortedBy { it.at }
    val charges = r2(visits.sumOf { it.priceOverride ?: it.total })
    val paid = r2(repo.paymentsOf(patientId).sumOf { it.amount })
    val fileDisc = r2(repo.discountsOf(patientId).sumOf { it.amount })
    val bal = r2(charges - paid - fileDisc)
    val cur = visits.lastOrNull()
    val curNet = if (cur == null) 0.0 else r2(recGross(cur) - recDiscount(cur))
    val olderNet = r2(charges - curNet)
    val carried = maxOf(0.0, minOf(bal, r2(olderNet - paid)))
    return PatientMoney(
        currentVisitNet = curNet,
        currentVisitDate = cur?.at,
        carried = carried,
        balance = bal,
        ready = true
    )
}


/**
 * حركة في كشف الحساب: التاريخ، البيان، المبلغ، والرصيد بعدها.
 *
 * [gross] و[discount] للزيارة بس: الصفحة بتحط تحت البيان سطر «الخدمات X − خصم Y»
 * (`led-sub` في app.js:2234) لما الزيارة عليها خصم، عشان تعرف الصافي ده جاي من إيه.
 */
class StatementRow(
    val at: java.time.Instant,
    val label: String,
    val amount: Double,
    val charge: Boolean,
    val after: Double,
    val gross: Double = 0.0,
    val discount: Double = 0.0
)

/**
 * كشف الحساب زي الصفحة: الزيارات بتحمّل، والمدفوعات والخصومات بتنزل، والرصيد
 * بيتحسب بعد كل سطر — «بيوريك فاضل كام بعد كل سطر». آخر ١٥ حركة بس هي اللي بتتعرض،
 * والأقدم بيتقال إنه موجود.
 */
fun statementRows(repo: ClinicRepo, patientId: String): List<StatementRow> {
    val moves = mutableListOf<Triple<java.time.Instant, Pair<String, Boolean>, Double>>()
    val visitExtra = HashMap<java.time.Instant, Pair<Double, Double>>()
    repo.visitsOf(patientId).forEach { v ->
        // بيان الزيارة في كشف الحساب = `recNames`: الأسماء بـ « + » (مش « · »)،
        // والتفصيل بالسعر تحتيه في سطر الخصم.
        val label = v.services.joinToString(" + ") { it.name }.ifBlank { "زيارة" }
        moves.add(Triple(v.at, label to true, v.priceOverride ?: v.total))
        visitExtra[v.at] = visitGross(v) to visitDiscount(v)
    }
    repo.paymentsOf(patientId).forEach { p ->
        val label = "دفعة · " + p.method.label
        moves.add(Triple(p.at, label to false, p.amount))
    }
    // الخصومات داخلة الحركات بتاريتها، بترتيب المستودع نفسه (تاريخ ثم createdAt) —
    // نفس ترتيب الصفحة، عشان «الرصيد بعدها» يطلع زي ورقه.
    // خصم تاريخه مش مفهوم مابيتشالش: `balance()` بيطرحه، فشيله كان بيخلّي آخر «الرصيد
    // بعدها» هنا مش هو رصيد الكارت. بيتحط ١٩٧٠ والسطر بيقول إن تاريخه مش مفهوم.
    repo.discountsOf(patientId).forEach { d ->
        val at = runCatching { java.time.Instant.parse(d.date) }.getOrNull()
            ?: runCatching { java.time.LocalDate.parse(d.date.take(10)).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant() }.getOrNull()
        val label = "خصم" + (if (d.note.isBlank()) "" else " · " + d.note)
        moves.add(Triple(
            at ?: java.time.Instant.EPOCH,
            (if (at == null) "$label · تاريخ مش مفهوم" else label) to false,
            d.amount
        ))
    }
    var running = 0.0
    return moves.sortedWith(compareBy({ it.first })).map { (at, pair, amount) ->
        running = Math.round((running + if (pair.second) amount else -amount) * 100.0) / 100.0
        val extra = if (pair.second) visitExtra[at] else null
        StatementRow(
            at, pair.first, amount, pair.second, running,
            gross = extra?.first ?: 0.0,
            discount = extra?.second ?: 0.0
        )
    }
}

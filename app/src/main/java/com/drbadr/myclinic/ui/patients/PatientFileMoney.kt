package com.drbadr.myclinic.ui.patients

import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Money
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
 *
 * **كل رقم هنا بيتحسب بـ`Money`** (SPEC 5.1: مصدر واحد). كان فيه محرّك تاني جوه
 * الملف ده بيحسب من `Double` بتعريفه: الزيارة الحالية = البنود − الخصم المسجّل،
 * بينما `Money.visitNet` بيقرا السعر المخزّن. الرقمين كانوا بيفترقوا بفرق الخصم
 * بالظبط لما «تعديل الفلوس» يغيّر السعر ويسيب الخصم — المربع يقول 400 والحساب 350.
 */
class PatientMoney(
    /** صافي آخر زيارة بالقروش. */
    val currentVisitNetPiasters: Long,
    val currentVisitDate: java.time.Instant?,
    /** المتأخر من قبل بالقروش. */
    val carriedPiasters: Long,
    /** رصيد الملف كله بالقروش — ده «إجمالي المبلغ على المريض». */
    val balancePiasters: Long,
    /** false لما القراءة لسه ناقصة — بنعرض فراغ مش رقم من نصف بيانات. */
    val ready: Boolean
) {
    val currentVisitNet: Double get() = currentVisitNetPiasters / 100.0
    val carried: Double get() = carriedPiasters / 100.0
    val balance: Double get() = balancePiasters / 100.0
    val hasVisits: Boolean get() = currentVisitDate != null

    /**
     * إجمالي المبلغ على المريض: كل اللي اتحسب عليه — الزيارة الحالية واللي متأخر من
     * قبل — ناقص اللي اتحصّل واتخصم. صفر لما يبقى ماعليهوش حاجة أو ليه رصيد.
     */
    val totalDuePiasters: Long get() = if (balancePiasters > 0L) balancePiasters else 0L
}

/**
 * نص خانة الإجمالي: الرقم اللي عليه، أو رصيده لو دافع زيادة، و«مفيش» لو ماعليهوش
 * حاجة — «مفيش» مش «0». الخانة اسم ورقم بس، من غير سطر تفكيك تحتها.
 */
fun totalValueText(money: PatientMoney): String = when {
    money.totalDuePiasters > 0L -> Money.textOf(money.totalDuePiasters)
    money.balancePiasters < 0L -> Money.textOf(-money.balancePiasters)
    else -> "مفيش"
}

/**
 * بنود الزيارة زي `recItems` في الصفحة (app.js:3490): الاسم وسعره، من غير أي جمع.
 * الاسم الفاضي بيطلع «خدمة» — نفس اللي `recItemsHTML` بيعمله.
 */
fun visitItems(v: Visit): List<Pair<String, Double>> =
    v.services.map { (it.name.trim().ifBlank { "خدمة" }) to it.price }

/** مجموع بنود الزيارة قبل خصمها — من `Money.grossOf`، مش جمع تاني هنا. */
fun visitGross(v: Visit): Double = Money.grossOf(v) / 100.0

/** خصم الزيارة — من `Money.discountOf` (السعر المخزّن هو الصافي، والخصم الفرق). */
fun visitDiscount(v: Visit): Double = Money.discountOf(v) / 100.0

/**
 * المربعات التلاتة كلها من `Money`، مش من جمع خاص بالشاشة (SPEC 5.1).
 *
 * charges = مجموع صافي الزيارات (`Money.charges`)، مش مجموع بنودها.
 * paid = مجموع المدفوعات. fileDisc = خصومات الملف (خصم الزيارة مش منها).
 * bal = charges − paid − fileDisc = `Money.balance`.
 * curNet = صافي آخر زيارة (`Money.visitNet`) — اللي الحساب نفسه بيستخدمه.
 * olderNet = charges − curNet، والمدفوعات بتتخصم من الأقدم للأحدث،
 * فاللي بيفضل من القديم هو carried، محصور بين صفر والرصيد الكلي.
 */
fun patientMoney(repo: ClinicRepo, patientId: String, disputedPiasters: Long = 0L): PatientMoney {
    val m = Money(repo)
    val visits = repo.visitsOf(patientId).sortedBy { it.at }
    val charges = m.charges(patientId)
    val paid = m.paid(patientId)
    val bal = m.balance(patientId)
    val cur = visits.lastOrNull()
    val curNet = if (cur == null) 0L else m.visitNet(cur)
    val olderNet = charges - curNet
    val carried = maxOf(0L, minOf(bal, olderNet - paid))
    return PatientMoney(
        currentVisitNetPiasters = curNet,
        currentVisitDate = cur?.at,
        carriedPiasters = carried,
        // **المبلغ المتنازع عليه مابيدخلش الإجمالي** لحد ما الدكتور يقرر (٢٩/١٢):
        // الجهاز ده سجّل رقم، والسحابة فيها رقم تاني، والصفر الصامت هو اللي بيبلع دفعة.
        // **من غير `coerceAtLeast(0)`:** الرصيد السالب معناه «رصيد له»، وهو اللي بيخلي
        // `totalDuePiasters` صفر لمريض دفع زيادة. قصّه على صفر كان بيحوّل الرصيد لصفر
        // ويضيّع الفرق — ده اللي وقّع `overpaid_owesNothing`.
        balancePiasters = bal - disputedPiasters,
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
 *
 * المبالغ كلها من `Money` (بالقروش) والجمع بالقروش، مش `Double` (SPEC 5.1):
 * صافي الزيارة من `Money.visitNet`، وإجماليها وخصمها من `Money.grossOf/discountOf`.
 * قبل كده كان الملف ده بيجمع بنفسه، فالسطر الأخير في الكشف كان بيطلع رقم
 * والكارت في نفس الشاشة رقم تاني.
 */
/**
 * رتبة السطر **جوه اليوم الواحد** — قراره ٢٩/١٢: الخدمات مع بعض، بعدهم المدفوعات،
 * بعدهم الخصومات. الترتيب بالوقت لوحده كان بيحط الخصم (اللي تاريخه ٠٠:٠٠) قبل
 * خدمات نفس اليوم، والشاشة كانت بتقرا كأنه حصل قبل الزيارة.
 */
private const val RANK_SERVICE = 0
private const val RANK_PAYMENT = 1
private const val RANK_DISCOUNT = 2

private class StatementMove(
    val at: java.time.Instant,
    val label: String,
    val charge: Boolean,
    val amount: Long,
    val rank: Int
)

fun statementRows(repo: ClinicRepo, patientId: String): List<StatementRow> {
    val m = Money(repo)
    val moves = mutableListOf<StatementMove>()
    val visitExtra = HashMap<java.time.Instant, Pair<Long, Long>>()
    repo.visitsOf(patientId).forEach { v ->
        // سطر خصم قديم (زيارة بسعر سالب): خصم في الكشف، مش زيارة بصفر — نفس
        // `Money.statement`، وإلا آخر «الرصيد بعدها» مش هو رصيد الكارت.
        if (Money.isCreditLine(v)) {
            moves.add(StatementMove(v.at, "خصم", false, -Money.chargeOf(v), RANK_DISCOUNT))
            return@forEach
        }
        // بيان الزيارة في كشف الحساب = `recNames`: الأسماء بـ « + » (مش « · »)،
        // والتفصيل بالسعر تحتيه في سطر الخصم.
        val label = v.services.joinToString(" + ") { it.name }.ifBlank { "زيارة" }
        moves.add(StatementMove(v.at, label, true, m.visitNet(v), RANK_SERVICE))
        visitExtra[v.at] = m.visitGross(v) to m.visitDiscount(v)
    }
    repo.paymentsOf(patientId).forEach { p ->
        // **الملغاة مش دفعة** (٢٩/١٢): المبلغ لسه في المستند والسجل، بس مابيدخلش الكشف
        // ولا «الرصيد بعدها». من غير السطر ده، آخر سطر هنا كان بيطلع أقل من رصيد الكارت
        // فوقه بقيمة الدفعة الملغاة بالظبط — `Money.statement` و`Money.paid`
        // و«محصّل النهاردة» كلهم بيستثنوها، والملف ده كان الوحيد اللي لسه بيحسبها.
        if (p.isVoided) return@forEach
        val label = "دفعة · " + p.method.label
        moves.add(StatementMove(p.at, label, false, m.piasters(p.amount), RANK_PAYMENT))
    }
    // الخصومات داخلة الحركات بتاريتها، بترتيب المستودع نفسه (تاريخ ثم createdAt) —
    // نفس ترتيب الصفحة، عشان «الرصيد بعدها» يطلع زي ورقه.
    // خصم تاريخه مش مفهوم مابيتشالش: `balance()` بيطرحه، فشيله كان بيخلّي آخر «الرصيد
    // بعدها» هنا مش هو رصيد الكارت. بيتحط ١٩٧٠ والسطر بيقول إن تاريخه مش مفهوم.
    repo.discountsOf(patientId).forEach { d ->
        // نفس قارئ الكور (`discountInstant`) — بيفهم ISO وdd/MM/yyyy، فالخصم القديم
        // اللي اتكتب بالتنسيق المعروض مابقاش ينزل ١٩٧٠.
        val at = com.drbadr.myclinic.core.discountInstant(d)
        val label = "خصم" + (if (d.note.isBlank()) "" else " · " + d.note)
        moves.add(StatementMove(
            at ?: java.time.Instant.EPOCH,
            if (at == null) "$label · تاريخ مش مفهوم" else label,
            false,
            m.piasters(d.amount),
            RANK_DISCOUNT
        ))
    }
    var running = 0L
    val zone = java.time.ZoneId.systemDefault()
    return moves.sortedWith(
        // اليوم أولًا، وبعده الرتبة (خدمات · مدفوعات · خصومات)، وبعدهم الوقت نفسه.
        compareBy({ it.at.atZone(zone).toLocalDate() }, { it.rank }, { it.at })
    ).map { move ->
        running += if (move.charge) move.amount else -move.amount
        val extra = if (move.charge) visitExtra[move.at] else null
        StatementRow(
            move.at, move.label, move.amount / 100.0, move.charge, running / 100.0,
            gross = (extra?.first ?: 0L) / 100.0,
            discount = (extra?.second ?: 0L) / 100.0
        )
    }
}

package com.drbadr.myclinic.core

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * المسارات المالية — SPEC 5.1: دالة واحدة للحساب، وهي المصدر الوحيد لأي رقم فلوس في التطبيق.
 *
 * القاعدة: كل مبلغ بيتحوّل لقروش صحيحة (×100 بتقريب HALF_UP)، والجمع والطرح بالقروش،
 * والتقريب بيحصل مرة واحدة وقت التحويل. ممنوع `Double` في مقارنة مالية، وممنوع `==` على مبلغ:
 * المقارنة بفارق صفر (أقل من قرش = صفر).
 *
 * ممنوع أي شاشة تجمع مبالغ بنفسها. الشاشة بتعرض، والحساب هنا.
 */
enum class VisitState { PAID, REMAINING, BY_DISCOUNT, UNPAID }

/** خانة تجميع طريقة الدفع في التقارير — SPEC 4.6: كاش، إنستاباي، محافظ، تحويل بنكي. */
enum class PayBucket(val label: String) {
    CASH("كاش"),
    INSTAPAY("إنستاباي"),
    WALLETS("محافظ"),
    BANK("تحويل بنكي"),
    OTHER("أخرى")
}

/** حساب زيارة واحدة بالقروش. `paid` هو نصيبها من الدفعات بالتوزيع على الأقدم أول. */
data class VisitMoney(
    val gross: Long,
    val discount: Long,
    val net: Long,
    val paid: Long,
    val state: VisitState
) {
    val remaining: Long get() = if (state == VisitState.REMAINING) net - paid else 0L
}

/** مجاميع فترة: قيمة الخدمات ≠ المحصّل، وصافي الكاش ممكن يبقى سالب (SPEC 5.7). */
data class PeriodTotals(
    val charged: Long,
    val collected: Long,
    val expenses: Long,
    val payments: Int
) {
    val netCash: Long get() = collected - expenses
}

/**
 * سطر كشف حساب. `amount` دايمًا موجب، و`charge` هو اللي بيقول الاتجاه
 * (+ زيارة، − دفعة). الرصيد اللي بعد السطر بيتعرض «عليه / له / مسدد»، مش بسالب.
 */
data class StatementLine(
    val at: Instant,
    val text: String,
    val amount: Long,
    val charge: Boolean,
    val after: Long
)

/** صف واحد في شاشة الحسابات. */
data class AccountRow(
    val patient: Patient,
    val balance: Long,
    val debt: Long,
    val openFollowUp: Boolean,
    val lastMovement: Instant?,
    val hasActivity: Boolean,
    val overdueDays: Long
)

class Money(private val repo: ClinicRepo) {

    private val zone: ZoneId get() = ZoneId.systemDefault()

    // ---------- التحويل والعرض ----------

    fun piasters(value: Double): Long = piastersOf(value)

    /** مبلغ بالجنيه، أرقام إنجليزية بفاصل آلاف، من غير كسور لو الكسر صفر (SPEC 5.1). */
    fun text(piasters: Long): String = textOf(piasters)

    /** نفس المبلغ من غير «ج.م» — للحقول اللي بتتكتب (زي خانة الدفعة). */
    fun plainText(piasters: Long): String = plainOf(piasters)

    /** «عليه X» / «له X» / «مسدد» — ممنوع «−X» في أي شاشة (SPEC 5.2). */
    fun owed(piasters: Long): String = owedOf(piasters)

    // ---------- الزيارة ----------

    /** إجمالي الزيارة — من `grossOf`، نفس الحساب لأي حد بيقرا زيارة. */
    fun visitGross(v: Visit): Long = grossOf(v)

    /** خصم الزيارة — من `discountOf`. */
    fun visitDiscount(v: Visit): Long = discountOf(v)

    /** صافي الزيارة — من `netOf`. */
    fun visitNet(v: Visit): Long = netOf(v)

    /**
     * نصيب الزيارة من الدفعات: الدفعة المربوطة بالزيارة دي بس (`visitId`) — زي `visitPaid`
     * في الصفحة (`app.js:1589`) وعمود «اتدفع» في جدول الزيارات (`app.js:2250`).
     *
     * الدفعة اللي على الحساب (من غير `visitId`) **مش** بتتوزّع على الزيارات. كان فيه توزيع
     * من الأقدم للأحدث هنا، وكان معناه إن زيارة بـ400 تقول «الباقي 200» لأن دفعة على الحساب
     * اتوزّعت عليها — رقم الدكتور بيقراه من شهور على الصفحة مايقولهوش. «الباقي» في التاب
     * معناها اللي لسه على الزيارة دي، وخلاص.
     */
    fun visitPaid(v: Visit): Long {
        var sum = 0L
        for (p in repo.paymentsOf(v.patientId)) {
            if (p.visitId != v.id) continue
            val amount = piasters(p.amount)
            if (amount > 0L) sum += amount
        }
        return sum
    }

    /** الباقي على الزيارة نفسها = صافي الزيارة − المدفوع عليها. الدفع الزيادة بيبقى صفر. */
    fun visitRemaining(v: Visit): Long = (visitNet(v) - visitPaid(v)).coerceAtLeast(0L)

    /**
     * الفلوس اللي على الحساب من غير زيارة ظاهرة: كل المدفوع ناقص اللي مربوط بزيارة موجودة.
     * ده الفرق اللي بيخلي «فاضل» الزيارات مايساويش الرصيد، وبيتعرض في تاب الزيارات عشان
     * الرقمين يتفقوا على نفس الشاشة.
     */
    fun accountPaid(patientId: String): Long =
        paid(patientId) - repo.visitsOf(patientId).sumOf { visitPaid(it) }

    /**
     * الزيادة المدفوعة: اللي اتدفع على زيارة أكتر من صافيها. `visitRemaining` بيقف عند صفر
     * (ممنوع «فاضل −100»)، فالزيادة دي بتظهر في الرصيد كcredit ومش في عمود الزيارات —
     * السطر في تاب الزيارات بيسميها عشان المعادلة تفضل صح في كل الحالات.
     */
    fun visitCredit(patientId: String): Long =
        repo.visitsOf(patientId).sumOf { (visitPaid(it) - visitNet(it)).coerceAtLeast(0L) }

    /**
     * الزيارات اللي لسه عليها فلوس، الأحدث الأول — دي اللي حوار الدفعة بيعرضها كافتراضي
     * (`PaymentsScreen`). الدفعة اللي على الحساب مابتشيلهاش من القايمة: الفلوس لسه على
     * الزيارة دي، والحساب حاجة تانية. نفس الفلتر اللي كان مكتوب في الشاشة، بس في مكان
     * واحد فيه تيست.
     */
    fun unpaidVisits(patientId: String): List<Visit> =
        repo.visitsOf(patientId)
            .filter { visitState(it) == VisitState.REMAINING }
            .sortedByDescending { it.at }

    fun visitState(v: Visit): VisitState =
        stateOf(visitNet(v), visitDiscount(v), visitPaid(v))

    fun visitMoney(v: Visit): VisitMoney =
        VisitMoney(visitGross(v), visitDiscount(v), visitNet(v), visitPaid(v), visitState(v))

    /** «فاضل X» / «مسدد» / «بالخصم» / «مدفعش» — ممنوع «مسدد» على زيارة من غير فلوس. */
    fun visitStateText(v: Visit): String {
        val m = visitMoney(v)
        return when (m.state) {
            VisitState.PAID -> "مسدد"
            VisitState.REMAINING -> "فاضل " + text(m.net - m.paid)
            VisitState.BY_DISCOUNT -> "بالخصم"
            VisitState.UNPAID -> "مدفعش"
        }
    }

    private fun stateOf(net: Long, discount: Long, paid: Long): VisitState = when {
        net > 0L && paid >= net -> VisitState.PAID
        net > 0L -> VisitState.REMAINING
        paid > 0L -> VisitState.PAID
        discount > 0L -> VisitState.BY_DISCOUNT
        else -> VisitState.UNPAID
    }

    // ---------- الحساب ----------

    /** مجموع صافي الزيارات. */
    fun charges(patientId: String): Long {
        var sum = 0L
        for (v in repo.visitsOf(patientId)) sum += visitNet(v)
        return sum
    }

    fun paid(patientId: String): Long {
        var sum = 0L
        // المبلغ السالب مش دفعة: بيتجاهل في الحساب، والكتابة بترفضه (`isValidAmount`).
        for (p in repo.paymentsOf(patientId)) {
            val amount = piasters(p.amount)
            if (amount > 0L) sum += amount
        }
        return sum
    }

    /**
     * خصومات على حساب المريض (مش على زيارة): الجزء اللي فوق سعر الزيارة لما الخصم أكبر
     * من الخدمات (SPEC 5.3). خصم الزيارة نفسه داخل في صافي الزيارة، فمابيتخصمش تاني.
     */
    fun discountTotal(patientId: String): Long {
        // ١) سطور الخصم المسجلة على الحساب (`discounts`).
        var sum = 0L
        for (d in repo.discountsOf(patientId)) sum += piasters(d.amount)
        // ٢) الجزء اللي فوق سعر الزيارة في زيارة اتكتب عليها خصم أكبر من خدماتها.
        // الكتابة الصح بتقص خصم الزيارة عند قيمة الخدمات وتحط الزيادة في `discounts`
        // (`checkoutWrite`)، فالزيادة هنا = صفر ومفيش عدّ مرتين. لكن زيارة قديمة أو
        // مكتوبة من بره ممكن تكون خصمها مش مقصوص — وده اللي بيتحسب هنا.
        for (v in repo.visitsOf(patientId)) {
            if (v.services.isEmpty() || v.priceOverride != null) continue
            if (v.discount <= 0.0) continue
            val over = piasters(v.discount) - visitGross(v)
            if (over > 0L) sum += over
        }
        return sum
    }

    /** الرصيد = الزيارات − المدفوعات − خصومات الحساب. موجب عليه، سالب له، صفر مسدد. */
    fun balance(patientId: String): Long = charges(patientId) - paid(patientId) - discountTotal(patientId)

    /**
     * الدين: الرصيد الموجب، إلا لو المريض في متابعة مفتوحة — ده «بيتابع، مش مديونية» (SPEC 5.2).
     * النموذج مابيسجّلش حالة للمتابعة، فالمتابعة بتتحسب مفتوحة لحد يوم استحقاقها.
     */
    fun debt(patientId: String, today: LocalDate = LocalDate.now()): Long {
        if (openFollowUp(patientId)) return 0L
        val bal = balance(patientId)
        return if (bal > 0L) bal else 0L
    }

    /**
     * «متابعة مفتوحة» = مش خلصت ومش ملغية — **ميعادها مابيفرقش** (SPEC 5.2).
     * التعريف ده واحد للاتنين: `Money` والمستودع (`ClinicRepo.isInFollowUp`)، لأن
     * التعريفين المختلفين كانوا بيخلوا المريض مديون في شاشة ومش مديون في التانية.
     */
    fun openFollowUp(patientId: String, today: LocalDate = LocalDate.now()): Boolean =
        repo.isInFollowUp(patientId)

    fun lastMovement(patientId: String): Instant? {
        var last: Instant? = null
        for (v in repo.visitsOf(patientId)) if (last == null || v.at.isAfter(last)) last = v.at
        for (p in repo.paymentsOf(patientId)) if (last == null || p.at.isAfter(last)) last = p.at
        return last
    }

    /** عدد الأيام من آخر حركة لحد النهاردة (SPEC 5.6). */
    fun overdueDays(patientId: String, today: LocalDate = LocalDate.now()): Long {
        // SPEC 5.6: العدّاد من آخر حركة، أو من يوم قفل المتابعة لو ده بعدها.
        val last = lastMovement(patientId)
        val closed = repo.followUps()
            .filter { it.patientId == patientId && it.closedAt.isNotBlank() }
            .mapNotNull { runCatching { Instant.parse(it.closedAt) }.getOrNull() }
            .maxOrNull()
        val start: LocalDate = when {
            last == null && closed == null -> return 0L
            last == null -> closed!!.atZone(zone).toLocalDate()
            closed == null -> last.atZone(zone).toLocalDate()
            else -> (if (last.isAfter(closed)) last else closed).atZone(zone).toLocalDate()
        }
        val days = ChronoUnit.DAYS.between(start, today)
        return if (days < 0L) 0L else days
    }

    /** `overdueDays` في مستند العيادة، والافتراضي 7 (SPEC 4.5). */
    fun overdueThreshold(): Long = repo.clinicOverdueDays()

    // ---------- الشاشات ----------

    /** صف لكل مريض عنده حركة فلوس. المريض اللي لسه محصلش عليه حساب مش بيظهر. */
    fun rows(today: LocalDate = LocalDate.now()): List<AccountRow> {
        val out = mutableListOf<AccountRow>()
        for (p in repo.patients()) {
            val visits = repo.visitsOf(p.id)
            val payments = repo.paymentsOf(p.id)
            out.add(
                AccountRow(
                    patient = p,
                    balance = balance(p.id),
                    debt = debt(p.id, today),
                    openFollowUp = openFollowUp(p.id),
                    lastMovement = lastMovement(p.id),
                    hasActivity = visits.isNotEmpty() || payments.isNotEmpty(),
                    overdueDays = overdueDays(p.id, today)
                )
            )
        }
        return out
    }

    fun totalDebt(today: LocalDate = LocalDate.now()): Long {
        var sum = 0L
        for (r in rows(today)) sum += r.debt
        return sum
    }

    /** «ومنهم X في المتابعة» — فلوس على ناس لسه بتتابع، مش مديونية. */
    fun debtInFollowUp(today: LocalDate = LocalDate.now()): Long {
        var sum = 0L
        for (r in rows(today)) if (r.openFollowUp && r.balance > 0L) sum += r.balance
        return sum
    }

    fun overdueRows(today: LocalDate = LocalDate.now()): List<AccountRow> =
        rows(today).filter { it.debt > 0L && it.overdueDays >= overdueThreshold() }
            .sortedWith(compareByDescending<AccountRow> { it.debt }.thenBy { it.overdueDays })

    // ---------- التقارير ----------

    /** التقرير بيجمّع الطرق في 4 خانات، وأي طريقة تانية بتفضل باسمها في سطر لوحدها. */
    fun methodBucket(method: PayMethod): PayBucket = when (method) {
        PayMethod.CASH -> PayBucket.CASH
        PayMethod.INSTAPAY -> PayBucket.INSTAPAY
        PayMethod.WALLET -> PayBucket.WALLETS
        PayMethod.BANK -> PayBucket.BANK
        // المحافظ الأربعة بتتجمع في خانة «محافظ» زي ما SPEC 4.6 بيقسم التقارير.
        PayMethod.VODAFONE_CASH, PayMethod.ETISALAT_CASH, PayMethod.ORANGE_CASH, PayMethod.WE_PAY -> PayBucket.WALLETS
        // البطاقة: الصفحة مالهاش خانة ليها — `payMethodBucket` بترجّع `other:بطاقة`،
        // يعني سطر باسمها في «أخرى». التطبيق كان بيحطها «تحويل بنكي»، فتقارير الفيزا
        // كانت بتظهر في خانة البنك هنا ولوحدها على الصفحة — نفس اليوم، تقريرين.
        // الصفحة هي اللي كتبت السجلات القديمة والتقارير اللي الدكتور بيقراها، فالتطبيق
        // هو اللي بيتظبط. خانة «بطاقة» حقيقية = ترحيل للطرفين مرة واحدة، مش من طرف واحد.
        PayMethod.CARD -> PayBucket.OTHER
    }

    /** مجاميع فترة شاملة الطرفين. الزيارة في تاريخها، والدفعة في تاريخها، والمصروف في تاريخه. */
    fun periodTotals(from: LocalDate, to: LocalDate): PeriodTotals {
        var charged = 0L
        var collected = 0L
        var expenses = 0L
        var count = 0
        for (v in repo.visitsOfEveryPatient()) {
            val d = v.at.atZone(zone).toLocalDate()
            if (!d.isBefore(from) && !d.isAfter(to)) charged += visitNet(v)
        }
        for (p in repo.paymentsOfEveryPatient()) {
            val d = p.at.atZone(zone).toLocalDate()
            if (!d.isBefore(from) && !d.isAfter(to)) {
                val amount = piasters(p.amount)
                if (amount > 0L) {
                    collected += amount
                    count++
                }
            }
        }
        for (e in repo.expenses()) {
            val d = e.at.atZone(zone).toLocalDate()
            if (!d.isBefore(from) && !d.isAfter(to)) expenses += piasters(e.amount)
        }
        return PeriodTotals(charged, collected, expenses, count)
    }

    fun monthStart(today: LocalDate = LocalDate.now()): LocalDate = today.withDayOfMonth(1)

    fun collectedOn(day: LocalDate): PeriodTotals = periodTotals(day, day)

    fun collectedThisMonth(today: LocalDate = LocalDate.now()): PeriodTotals =
        periodTotals(monthStart(today), today)

    // ---------- كشف الحساب ----------

    /**
     * كشف الحساب: كل الحركات بالترتيب الزمني، ومجموعها = آخر رصيد = الرصيد في الكارت
     * (SPEC M12). بترجع آخر `limit` سطر، والرصيد اللي بعد كل سطر محسوب من أول التاريخ.
     */
    fun statement(patientId: String, limit: Int = 15): List<StatementLine> {
        val events = mutableListOf<Triple<Instant, String, Pair<Long, Boolean>>>()
        for (v in repo.visitsOf(patientId)) {
            val label = if (v.services.isEmpty()) "زيارة" else "زيارة: " + v.services.joinToString(" + ") { it.name }
            events.add(Triple(v.at, label, visitNet(v) to true))
        }
        for (p in repo.paymentsOf(patientId)) {
            events.add(Triple(p.at, "دفعة " + p.method.label, piasters(p.amount) to false))
        }
        // الخصومات سطور في الكشف كمان، وإلا آخر «الرصيد بعدها» مش هو رصيد الكارت (SPEC M12).
        // خصم تاريخه مش مفهوم **مابيتشالش** من الكشف: `balance()` بيطرحه
        // (`discountTotal` مابيفلترش بالتاريخ)، فشيله كان بيخلّي آخر «الرصيد بعدها»
        // في الكشف حاجة والرصيد اللي في الكارت حاجة تانية — نفس الغلطة اللي السطر
        // اللي فوق بيمنعها. بيتحط بتاريخ ١٩٧٠ والسطر بيقول إن تاريخه مش مفهوم.
        for (d in repo.discountsOf(patientId)) {
            val at = discountInstant(d)
            val label = "خصم" + if (d.note.isBlank()) "" else " · " + d.note
            events.add(Triple(
                at ?: unknownTime,
                if (at == null) "$label · تاريخ مش مفهوم" else label,
                piasters(d.amount) to false
            ))
        }
        events.sortWith(compareBy({ it.first }, { if (it.third.second) 0 else 1 }))
        var running = 0L
        val lines = mutableListOf<StatementLine>()
        for (e in events) {
            val (amount, isCharge) = e.third
            running += if (isCharge) amount else -amount
            lines.add(StatementLine(e.first, e.second, amount, isCharge, running))
        }
        return if (lines.size <= limit) lines else lines.subList(lines.size - limit, lines.size)
    }

    companion object {
        const val DEFAULT_OVERDUE_DAYS = 7L

        /**
         * التلاتة دول **حساب الزيارة الوحيد** في التطبيق، وبره المستودع كمان.
         *
         * كانوا member functions على `Money`، فأي مكان مالوش مستودع (ملف المريض،
         * كشف الحساب) كان بيعيد كتابتهم بـDouble بتعريف قريب مش مطابق. `Money`
         * بتستخدمهم دلوقتي، وملف المريض بيستخدمهم، فالرقم واحد من نفس السطور.
         */

        /** إجمالي الزيارة = مجموع بنودها قبل الخصم. زيارة قديمة مالهاش بنود: سعرها المخزّن. */
        fun grossOf(v: Visit): Long {
            if (v.services.isEmpty()) return netOf(v)
            var sum = 0L
            for (line in v.services) sum += piastersOf(line.price) * line.qty
            return sum
        }

        /**
         * خصم الزيارة. `price` المخزّن هو الصافي بعد الخصم (SPEC 5.3)، فلو السعر المخزّن
         * موجود الخصم هو الفرق بين الإجمالي والصافي، وإلا فهو حقل الخصم.
         */
        fun discountOf(v: Visit): Long {
            if (v.services.isEmpty()) return 0L
            val gross = grossOf(v)
            val override = v.priceOverride
            val raw = if (override != null) {
                val diff = gross - piastersOf(override)
                if (diff > 0L) diff else 0L
            } else if (v.discount > 0.0) piastersOf(v.discount) else 0L
            // SPEC 5.3: الزيارة تتسجل بخصم قد خدماتها — الزيادة مكانها `discounts` على الحساب.
            return if (raw > gross) gross else raw
        }

        /** صافي الزيارة = اللي على المريض منها، وممنوع يبقى سالب. */
        fun netOf(v: Visit): Long {
            val override = v.priceOverride
            if (override != null) {
                val p = piastersOf(override)
                return if (p > 0L) p else 0L
            }
            if (v.services.isEmpty()) return 0L
            val net = grossOf(v) - discountOf(v)
            return if (net > 0L) net else 0L
        }

        /**
         * سقف أي مبلغ في العيادة: **مليون جنيه**.
         * أكبر بند في القايمة ١٥٠٠ ج.م، وأغلى علاج كامل في العيادة بيفضل آلاف مش ملايين،
         * فمليون هو السقف اللي أي رقم فوقه أكيد غلطة إدخال (صفر زيادة، أو رقم في الخانة
         * الغلط) مش فلوس حقيقية. السقف ده هو اللي بيمنع الـoverflow كمان: مليون جنيه =
         * ١٠٠ مليون قرش، بعيد جدًا عن حد الـLong (٩٫٢ مليار مليار).
         */
        const val MAX_PIAASTERS: Long = 100_000_000L
        const val MAX_POUNDS: Double = 1_000_000.0

        /**
         * جنيه → قروش، بتقريب HALF_UP مرة واحدة. مبلغ أكبر من السقف بيتقصّ عنده بدل ما
         * يلفّ على Long سالب: `piasters(1e17)` كان بيرجّع −٨٫٤×١٠^١٨ ويقلب الرصيد (M-04).
         */
        fun piastersOf(value: Double): Long {
            if (value.isNaN() || value.isInfinite()) return 0L
            val moved: BigDecimal = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).movePointRight(2)
            val cap = BigDecimal.valueOf(MAX_PIAASTERS)
            if (moved > cap) return MAX_PIAASTERS
            if (moved < cap.negate()) return -MAX_PIAASTERS
            return moved.toLong()
        }

        /** هل المبلغ ده دفعة/سعر مقبول؟ (أكبر من صفر، رقم حقيقي، وتحت السقف) */
        fun isValidAmount(value: Double): Boolean =
            !value.isNaN() && !value.isInfinite() && value > 0.0 && value <= MAX_POUNDS

        /** عرض مبلغ — نفس الشكل في كل شاشة، ومن غير سالب. */
        fun textOf(piasters: Long): String {
            val abs = if (piasters < 0L) -piasters else piasters
            val pounds = String.format(Locale.US, "%,d", abs / 100L)
            val cents = (abs % 100L).toInt()
            return if (cents == 0) "$pounds ج.م" else String.format(Locale.US, "%s.%02d ج.م", pounds, cents)
        }

        /**
         * «عليه X» / «له X» / «مسدد» — القاعدة نفسها لأي شاشة، حتى اللي مامعهاش
         * مستودع (زي كارت كشف الحساب اللي بياخد صفوف جاهزة). `Fmt.money` بياخد abs،
         * فالشاشة اللي بتحط رصيد سالب فيه بتطبع 50 لنفس الرقم اللي بيقوله لمريض عليه 50.
         */
        fun owedOf(piasters: Long): String = when {
            piasters > 0L -> "عليه " + textOf(piasters)
            piasters < 0L -> "له " + textOf(-piasters)
            else -> "مسدد"
        }

        /** نفس المبلغ من غير «ج.م» — للحقول اللي بتتكتب. */
        fun plainOf(piasters: Long): String {
            val abs = if (piasters < 0L) -piasters else piasters
            val pounds = (abs / 100L).toString()
            val cents = (abs % 100L).toInt()
            return if (cents == 0) pounds else String.format(Locale.US, "%s.%02d", pounds, cents)
        }
    }
}

/**
 * هل بيانات المستودع نزلت كلها؟ الرقم ممنوع يظهر قبل الزيارات والدفعات والخصومات
 * (SPEC 4.5 و5.7): الصفر بيقول «مفيش فلوس» والحقيقة إنها لسه ماجتش.
 */
fun ClinicRepo.isReady(): Boolean = when (this) {
    is FirestoreRepo -> isLoaded()
    else -> true
}

fun ClinicRepo.loadError(): String? = (this as? FirestoreRepo)?.lastError

/**
 * «مش قادر أقرا» — وده مش نفس «مفيش بيانات».
 *
 * لما كل القراية تيجي من الكاش المحلي **ومافيش ولا صف**، الشاشة اللي بتعرض قايمة
 * فاضية بتقول للدكتور إن عيادته فاضية. الحقيقة إنها ماقرأتش. الحالة دي بس هي اللي
 * بتحتاج سطر؛ كاش فيه صفوف حالة سليمة وبتتعرض زي ما هي.
 */
fun ClinicRepo.couldNotRead(): Boolean =
    this is FirestoreRepo && fromCacheOnly && readRows == 0

/** عدد السجلات اللي تاريخها مش مفهوم — الشاشات بتعرضه، مش بتصلّحه. */
fun ClinicRepo.unreadableDates(): Int = (this as? FirestoreRepo)?.unreadableDates ?: 0

/** تاريخ سطر الخصم: `date` نص ISO يوم أو وقت كامل، زي اللي الصفحة بتكتبه. */
private fun discountInstant(d: Discount): Instant? {
    if (d.date.isBlank()) return null
    runCatching { Instant.parse(d.date) }.getOrNull()?.let { return it }
    return runCatching {
        LocalDate.parse(d.date.take(10)).atStartOfDay(ZoneId.systemDefault()).toInstant()
    }.getOrNull()
}

private fun ClinicRepo.visitsOfEveryPatient(): List<Visit> {
    val out = mutableListOf<Visit>()
    for (p in patients()) out.addAll(visitsOf(p.id))
    return out
}

private fun ClinicRepo.paymentsOfEveryPatient(): List<Payment> {
    val out = mutableListOf<Payment>()
    for (p in patients()) out.addAll(paymentsOf(p.id))
    return out
}

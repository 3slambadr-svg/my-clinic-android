package com.drbadr.myclinic.core

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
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
/**
 * زيادة مدفوعة على زيارة: اتدفع عليها أكتر من صافيها.
 *
 * [payments] هي الدفعات اللي على الزيارة دي (المبلغ واسم اللي سجّله) — السطر اللي
 * بيتعرض بيسمّيهم، عشان الزيادة تبقى ليها هوية مش رقم سايب.
 */
data class VisitCredit(
    val visitId: String,
    val at: java.time.Instant,
    val paid: Long,
    val net: Long,
    val excess: Long,
    val payments: List<Pair<Double, String>>
)

data class VisitMoney(
    val gross: Long,
    val discount: Long,
    val net: Long,
    val paid: Long,
    val state: VisitState
) {
    val remaining: Long get() = if (state == VisitState.REMAINING) net - paid else 0L
}

/**
 * كارت «الفواتير»: إجمالي فواتير النهاردة، وكل اللي لسه على مرضى النهاردة.
 *
 * **الباقي مش `charged − collected`**: ده فرق بين حاجتين مختلفين (زيارات اليوم، وكل فلوس
 * اليوم)، فدفعة على الحساب أو على زيارة قديمة بتخليه صفر والصفوف لسه عليها فلوس (٢/١).
 * [due] هو مجموع [Money.dueOf] لمرضى النهاردة — يعني بيشمل الدين القديم.
 */
data class InvoiceDayTotals(val total: Long, val due: Long)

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

/**
 * المرضى والزيارات في فترة التقرير (SPEC 5.7 / M9). المريض بيتعدّ مرة واحدة،
 * والزيارات بتتعد كلها، فالاتنين مش نفس الرقم.
 */
data class PeriodPatients(val patients: Int, val visits: Int)

/**
 * عدد الحركات في الفترة — بيفرّق «فترة مجموعها صفر» عن «مفيش بيانات في الفترة دي»
 * (SPEC 4.10). الأصفار لوحدها مابتقولش الفرق.
 */
data class PeriodMovements(val visits: Int, val payments: Int, val expenses: Int, val discounts: Int) {
    val total: Int get() = visits + payments + expenses + discounts
}

/** حركة يوم واحد في الشارت: تحصيل ومصروف (SPEC 5.7). */
data class DayMovement(val day: LocalDate, val collected: Long, val expenses: Long)

/**
 * سلسلة الشارت: أول [days] يوم في الفترة، و[clipped] بتقول إن الفترة أطول من
 * اللي ات رسم — الشاشة لازم تكتب السطر ده تحت الشارت (SPEC 5.7).
 */
data class DailySeries(val days: List<DayMovement>, val clipped: Boolean)

/** صف شهر في جدول آخر 10 شهور. الربح ممكن يبقى سالب (SPEC 5.7). */
data class MonthMovement(
    val month: YearMonth,
    val collected: Long,
    val expenses: Long,
    val patients: Int,
    /**
     * بيانات الشهر دي محمّلة؟ `false` معناها «بيتحمّل» — والرقم اللي في السطور
     * التانية أصفار مش لأن الشهر مافيهوش فلوس، لأن الشهر ماتقراش.
     */
    val loaded: Boolean = true
) {
    val profit: Long get() = collected - expenses
}

/**
 * صف مريض في جدول «كل المرضى في الفترة». [balance] هو رصيد ملف المريض الحالي،
 * **مش** حساب الفترة — الصفحة بتعمله `Math.max(0, patientBalance(pid))` والجدول
 * بيقول ده في سطر تحت (SPEC 4.10).
 */
data class PeriodPatientRow(
    val patientId: String,
    val name: String,
    val visits: Int,
    val charged: Long,
    val paid: Long,
    val discount: Long,
    val balance: Long,
    /** متابعات اتعلّمت «حضر» في الفترة — بتبني سطر «متابعة» في كارت مرضى اليوم. */
    val followups: Int = 0
)

/** صف «اللي دفعوا النهاردة»: كل مريض دفع في الفترة، بعدد دفعاته ومجموعها. */
data class PayerRow(
    val patientId: String,
    val name: String,
    val count: Int,
    val amount: Long
)

/**
 * سطر طريقة دفع في «الفلوس اللي دخلت العيادة» (SPEC 4.10): الخانة، وعدد الدفعات،
 * والمبلغ. العدد والمبلغ بيتجمعوا هنا مش في الشاشة.
 */
data class MethodTotal(val bucket: PayBucket, val label: String, val count: Int, val amount: Long)

/** كارت طرق الدفع كامل: صفوفه وإجماليه — صف «الإجمالي» في الآخر (SPEC 4.10). */
data class MethodTotals(val rows: List<MethodTotal>, val count: Int, val amount: Long)

/**
 * الجدول كامل: الصفوف ومعاها صف الإجمالي. الإجمالي بيتجمع هنا مش في الشاشة —
 * «ممنوع أي شاشة تجمع مبالغ بنفسها» (SPEC 5.1 / M13)، وصف الإجمالي لازم يطابق
 * خلايا الملخص فوقه.
 */
data class PeriodPatientTable(
    val rows: List<PeriodPatientRow>,
    val visits: Int,
    val charged: Long,
    val paid: Long,
    val balance: Long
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
            if (p.isVoided) continue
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
    /**
     * الزيادة المدفوعة **زيارة زيارة**، ومعاها الدفعات اللي عملتها.
     *
     * [visitCredit] بترجّع الرقم الكلي، وكان الرقم ده بيتحسب ومحدش بيعرضه — يعني الزيادة
     * كانت بتختفي في الرصيد كـcredit من غير سطر يقول منين. القرار (٢٩/١٢): الزيادة
     * بتتعرض كسطر مستقل باسمها، والدفعات اللي عملوها بيتقالوا، ومايتخصموش من مديونية
     * زيارة تانية.
     */
    fun visitCreditLines(patientId: String): List<VisitCredit> {
        // **الزيادة الحقيقية بس** (طلبه ٢٩/١٢: «شيل الكلمة دي… وفي حد تاني عنده نفس
        // الحاجة شيلها»). السطر ده معناه «دفع أكتر من اللي اتحمل عليه»، والحساب اللي
        // لسه عليه فلوس مابقاش فيه زيادة: الدفعة المربوطة بمتابعة صافيها صفر بتسدّد
        // دين قديم. ساندي مثالها: ٩٠٠ اتحملوا، ٨٠٠ اتدفعوا، **عليها ١٠٠** — والدفعة
        // ٦٠٠ كانت مربوطة بمتابعة صفر، فالسطر كان بيقول «زيادة ٦٠٠» وهي مدينة.
        //
        // الرقم اللي بيتوزّع هو رصيد الزيادة الفعلي (`-balance`) مش مجموع فروق
        // الزيارات: لو الحساب في زيادة ٧٠ وفروق الزيارات ١٠٠، السطر بيقول ٧٠ —
        // اللي هو اللي عنده فعلًا. **مفيش أي مجموع بيتغيّر هنا:** دي شاشة عرض،
        // والرصيد والمديونية بيتحسبوا من `balance` زي ما هما.
        var room = (-balance(patientId)).coerceAtLeast(0L)
        if (room <= 0L) return emptyList()
        val pays = repo.paymentsOf(patientId)
        // الأقدم الأول: الفلوس الزيادة بتسدّد أقدم زيادة الأول، والباقي هو اللي بيتعرض.
        val excesses = repo.visitsOf(patientId).mapNotNull { v ->
            val paid = visitPaid(v)
            val net = visitNet(v)
            val excess = (paid - net).coerceAtLeast(0L)
            if (excess <= 0L) return@mapNotNull null
            VisitCredit(
                visitId = v.id,
                at = v.at,
                paid = paid,
                net = net,
                excess = excess,
                payments = pays.filter { it.visitId == v.id && it.amount > 0.0 && !it.isVoided }
                    .sortedBy { it.at }
                    .map { p -> p.amount to p.recordedBy }
            )
        }.sortedBy { it.at }
        val out = mutableListOf<VisitCredit>()
        for (c in excesses) {
            if (room <= 0L) break
            val take = minOf(c.excess, room)
            room -= take
            out.add(if (take == c.excess) c else c.copy(excess = take))
        }
        return out.sortedByDescending { it.at }
    }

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
        if (isCreditLine(v)) VisitState.BY_DISCOUNT
        else stateOf(visitNet(v), visitDiscount(v), visitPaid(v))

    fun visitMoney(v: Visit): VisitMoney =
        VisitMoney(visitGross(v), visitDiscount(v), visitNet(v), visitPaid(v), visitState(v))

    /**
     * «فاضل X» / «مسدد» / **«زايد X»** / «بالخصم» / «مدفعش» — ممنوع «مسدد» على زيارة من
     * غير فلوس.
     *
     * **«زايد X» قراره ٢٩/١٢**، بنفس صيغة عمود «الباقي» في الصفحة: «لو زاد عن حقي يكتب
     * زايد كزا، إنما لو مش زايد يكتب مسدد». قبل كده الزيادة كانت بتتقري «مسدد» — نفس
     * كلمة اللي دفع بالظبط، فالفرق بين ٥٠٠ و٨٠٠ كان بيختفي في الكلمة.
     */
    fun visitStateText(v: Visit): String {
        val m = visitMoney(v)
        return when (m.state) {
            VisitState.PAID -> if (m.paid > m.net) "زايد " + text(m.paid - m.net) else "مسدد"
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

    /**
     * مجموع اللي الزيارات بتحمّله على الحساب: صافي كل زيارة، وسطور الخصم القديمة
     * بالسالب (`chargeOf`). كان `visitNet` لوحده، وسطر الخصم بيتقص عند صفر — فالرصيد
     * بيطلع أعلى من الصفحة بمقدار الخصم، والمطالبة اللي بتتبعت للمريض بتطلب المبلغ كله.
     */
    fun charges(patientId: String): Long {
        var sum = 0L
        for (v in repo.visitsOf(patientId)) sum += chargeOf(v)
        return sum
    }

    fun paid(patientId: String): Long {
        var sum = 0L
        // المبلغ السالب مش دفعة: بيتجاهل في الحساب، والكتابة بترفضه (`isValidAmount`).
        for (p in repo.paymentsOf(patientId)) {
            // **الملغاة مش داخلة** (٢٩/١٢): المبلغ لسه في المستند والسجل، بس مش فلوس.
            if (p.isVoided) continue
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
    // **الكاش اتشال** (٢/١): `MoneyRulesTest` أثبت إنه بيرجّع بيانات قديمة. الاختبار
    // بيعدّل متابعة على نفس المستودع وبيسأل نفس نسخة `Money` تاني — والكاش رجّع
    // الليستة القديمة. الكاش جوه نسخة عمرها رسمة واحدة **مش مضمون** لأن المستودع
    // ممكن يتغيّر في نفس الرسمة (كتابة، تحديث من السحابة). الأداء بيتحسّن من مكان
    // تاني (خريطة المرضى في الشاشات)، مش من كاش على بيانات بتتغيّر.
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
            if (!d.isBefore(from) && !d.isAfter(to)) charged += chargeOf(v)
        }
        for (p in repo.paymentsOfEveryPatient()) {
            // الملغاة مش فلوس: المبلغ لسه في المستند والسجل، ومابيدخلش المجاميع (٢٩/١٢).
            if (p.isVoided) continue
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

    /**
     * كارت «الفواتير» ليوم واحد: إجمالي فواتير النهاردة، وكل اللي لسه على مرضى النهاردة.
     * مفيش جمع في الشاشة (SPEC 5.1 / M13).
     *
     * **مش `charged − collected`:** `charged` زيارات اليوم و`collected` **كل** فلوس اليوم.
     * دفعة على الحساب أو على زيارة قديمة كانت بتخلي الفرق صفر والصفوف لسه عليها فلوس —
     * الدكتور شافها كده (٢/١): «فاتورة واحدة مستحقة» و«مستحق ٠» في نفس الكارت.
     */
    fun invoiceDayTotals(day: LocalDate): InvoiceDayTotals {
        var total = 0L
        var due = 0L
        for (p in repo.patients()) {
            var seen = false
            for (v in repo.visitsOf(p.id)) {
                if (v.at.atZone(zone).toLocalDate() != day) continue
                seen = true
                total += visitNet(v)
            }
            if (seen) due += dueOf(p.id)
        }
        return InvoiceDayTotals(total, due)
    }

    /** مجموع صافي زيارات يوم واحد لمريض — «فاتورة النهاردة» في سطره. */
    fun dayNet(patientId: String, day: LocalDate): Long {
        var sum = 0L
        for (v in repo.visitsOf(patientId)) {
            if (v.at.atZone(zone).toLocalDate() != day) continue
            sum += visitNet(v)
        }
        return sum
    }

    /**
     * اللي لسه على المريض في **حسابه كله** (فواتيره − مدفوعاته − خصومات حسابه، وبالحد
     * الأدنى صفر). ده رقم سطر «الفواتير»: الدكتور بيحصّل على أساسه، مش على صافي الزيارة
     * لوحدها — «عليه ٧٠٠ قديم + ٩٠٠ جديد − دفع ٧٠٠ = ٩٠٠» (٢/١). صفر = «مدفوع».
     */
    fun dueOf(patientId: String): Long = balance(patientId).coerceAtLeast(0L)

    fun monthStart(today: LocalDate = LocalDate.now()): LocalDate = today.withDayOfMonth(1)

    /**
     * المرضى اللي دخلوا العيادة في الفترة (SPEC 5.7 / M9): مريض عنده زيارة في الفترة،
     * أو خصم اتسجل في الفترة، أو متابعة اتعلّمت «حضر» في اليوم ده. الحجز لوحده مش داخل،
     * والمريض بيتعدّ مرة واحدة، والزيارات بتتعد كلها، والمريض الممسوح مش بيتعدّ.
     *
     * **«حضر» مش `closedAt`.** `closedAt` بيتكتب وقت القفل أو الإلغاء بس (`addFollowUp`)،
     * والمتابعة اللي حضرت مابتتقفلش — الميعاد بيتقدّم وهي بتفضل مفتوحة. اللي بيقول إن
     * المريض حضر هو `lastAction = "attended"` و`lastActionAt`، وهما الحقلين اللي الصفحة
     * بتكتبهم وبتعدّ بيهم (`periodActivity`, app.js:2667). الاعتماد على `closedAt` كان
     * هيعتبر كل متابعة ملغية «حضور» وكل متابعة حضرت «مش موجودة».
     */
    fun periodPatients(from: LocalDate, to: LocalDate): PeriodPatients {
        val attended = attendedPatients(from, to)
        var visits = 0
        val seen = HashSet<String>()
        for (v in repo.visits()) {
            val d = v.at.atZone(zone).toLocalDate()
            if (d.isBefore(from) || d.isAfter(to)) continue
            visits++
            seen.add(v.patientId)
        }
        for (d in repo.discounts()) {
            val day = discountDay(d) ?: continue
            if (day.isBefore(from) || day.isAfter(to)) continue
            seen.add(d.patientId)
        }
        for (id in attended) seen.add(id)
        return PeriodPatients(seen.size, visits)
    }

    /**
     * حركة الفترة يوم بيوم للشارت: تحصيل ومصروف لكل يوم من `from` لـ`to`.
     * الفترة الأطول من [maxDays] بترسم أول [maxDays] يوم بس و`clipped` بتقول كده —
     * نفس الـ63 يوم اللي في SPEC 5.7، والأرقام فوق بتفضل للفترة كلها.
     */
    fun dailySeries(from: LocalDate, to: LocalDate, maxDays: Int = CHART_MAX_DAYS): DailySeries {
        val days = ArrayList<LocalDate>()
        var day = from
        var clipped = false
        while (!day.isAfter(to)) {
            if (days.size >= maxDays) { clipped = true; break }
            days.add(day)
            day = day.plusDays(1)
        }
        if (days.isEmpty()) return DailySeries(emptyList(), false)
        val slot = HashMap<LocalDate, Int>(days.size * 2)
        days.forEachIndexed { i, d -> slot[d] = i }
        val collected = LongArray(days.size)
        val expenses = LongArray(days.size)
        for (p in repo.paymentsOfEveryPatient()) {
            if (p.isVoided) continue
            val amount = piasters(p.amount)
            if (amount <= 0L) continue
            val i = slot[p.at.atZone(zone).toLocalDate()] ?: continue
            collected[i] += amount
        }
        for (e in repo.expenses()) {
            val i = slot[e.at.atZone(zone).toLocalDate()] ?: continue
            expenses[i] += piasters(e.amount)
        }
        val out = ArrayList<DayMovement>(days.size)
        days.forEachIndexed { i, d -> out.add(DayMovement(d, collected[i], expenses[i])) }
        return DailySeries(out, clipped)
    }

    /**
     * آخر [count] شهر، آخرهم الشهر الحالي (SPEC 5.7). **كل الشهور كاملة** — الشهر
     * الحالي كمان، من أوله لآخره: نفس تعريف فترة «شهر» في الشاشة ونفس تعريف
     * «إجمالي الشهر» في تبويب المصروفات. كان الشهر الحالي بيتحسب لحد النهاردة،
     * فمصروف بتاريخ لسه جاي في نفس الشهر كان بيظهر في المصروفات ومش هنا.
     */
    fun monthSeries(count: Int = MONTHS_IN_TABLE, today: LocalDate = LocalDate.now()): List<MonthMovement> {
        if (count <= 0) return emptyList()
        val current = YearMonth.from(today)
        val out = ArrayList<MonthMovement>(count)
        for (i in count - 1 downTo 0) {
            val ym = current.minusMonths(i.toLong())
            val start = ym.atDay(1)
            val end = ym.atEndOfMonth()
            val t = periodTotals(start, end)
            // عمود «مرضى» في جدول الصفحة = مرضى عندهم زيارة في الشهر، مش عدّاد
            // «مريض مختلف» (اللي بيزوّد الخصومات والمتابعات). الصفحة بتعرض الرقمين
            // في نفس الشاشة (77 فوق و78 في الجدول لشهر واحد)، والتطبيق بيطابق
            // كل رقم بتعريفه بدل ما يوحّدهم ويخالف الصفحة.
            // الشهر اللي بياناته مش محمّلة بيتعلّم كده بدل ما يطلع صفر: الجدول
            // بيعرض «بيتحمّل» في سطره، والشهر بيتقري لما الدكتور يطلبه بالمنتقي.
            out.add(
                MonthMovement(
                    ym, t.collected, t.expenses, visitPatients(start, end),
                    loaded = repo.coversRange(start, end)
                )
            )
        }
        return out
    }

    /**
     * عدد الحركات في الفترة — للفرق بين «صفر» و«مفيش بيانات» (SPEC 4.10).
     * «حركة» = زيارة، أو دفعة موجبة، أو مصروف، أو خصم مسجل. الحجز مش حركة فلوس.
     */
    fun periodMovements(from: LocalDate, to: LocalDate): PeriodMovements {
        var visits = 0
        var payments = 0
        var expenses = 0
        var discounts = 0
        for (v in repo.visitsOfEveryPatient()) {
            val d = v.at.atZone(zone).toLocalDate()
            if (!d.isBefore(from) && !d.isAfter(to)) visits++
        }
        for (p in repo.paymentsOfEveryPatient()) {
            if (p.isVoided) continue
            if (piasters(p.amount) <= 0L) continue
            val d = p.at.atZone(zone).toLocalDate()
            if (!d.isBefore(from) && !d.isAfter(to)) payments++
        }
        for (e in repo.expenses()) {
            val d = e.at.atZone(zone).toLocalDate()
            if (!d.isBefore(from) && !d.isAfter(to)) expenses++
        }
        for (d in repo.discounts()) {
            val day = discountDay(d) ?: continue
            if (!day.isBefore(from) && !day.isAfter(to)) discounts++
        }
        return PeriodMovements(visits, payments, expenses, discounts)
    }

    /**
     * «اللي دفعوا النهاردة» (SPEC 4.10): كل مريض دفع في الفترة، بعدد دفعاته ومجموعها،
     * الأعلى مجموعًا الأول زي الصفحة. الدفعات السالبة أو الصفر مش دفعة.
     */
    fun payers(from: LocalDate, to: LocalDate): List<PayerRow> {
        val out = ArrayList<PayerRow>()
        for (p in repo.patients()) {
            var count = 0
            var sum = 0L
            for (pay in repo.paymentsOf(p.id)) {
                if (pay.isVoided) continue
                val amount = piasters(pay.amount)
                if (amount <= 0L) continue
                val d = pay.at.atZone(zone).toLocalDate()
                if (d.isBefore(from) || d.isAfter(to)) continue
                count++
                sum += amount
            }
            if (count > 0) out.add(PayerRow(p.id, p.name, count, sum))
        }
        return out.sortedWith(compareByDescending<PayerRow> { it.amount }.thenBy { it.name })
    }

    /**
     * «الفلوس اللي دخلت العيادة» في الفترة (SPEC 4.10): كل طريقة دفع في سطر بعدد
     * دفعاتها ومبلغها، والإجمالي في الآخر. نفس تقسيم `methodBucket`، فمجموع الصفوف
     * = `periodTotals().collected` وميبقاش رقمين لنفس الحاجة.
     *
     * كاش وإنستاباي ومحافظ دايمًا بيظهروا (الصفحة بتعرضهم أصفار)، وتحويل بنكي
     * وأي طريقة تانية بيظهروا بس لما يكون لهم مبلغ — نفس `pmKeys` في الصفحة.
     */
    fun methodTotals(from: LocalDate, to: LocalDate): MethodTotals {
        // الجمع بطريقة الدفع الأول (زي `pmTotals` في الصفحة: خانة «أخرى» بتفضل
        // سطر لكل طريقة باسمها)، وبعدين الخانات الأربعة بتتجمع من الطرق.
        val perMethodAmount = HashMap<PayMethod, Long>()
        val perMethodCount = HashMap<PayMethod, Int>()
        var totalCount = 0
        var totalAmount = 0L
        for (p in repo.paymentsOfEveryPatient()) {
            if (p.isVoided) continue
            val amount = piasters(p.amount)
            if (amount <= 0L) continue
            val d = p.at.atZone(zone).toLocalDate()
            if (d.isBefore(from) || d.isAfter(to)) continue
            perMethodAmount[p.method] = (perMethodAmount[p.method] ?: 0L) + amount
            perMethodCount[p.method] = (perMethodCount[p.method] ?: 0) + 1
            totalCount++
            totalAmount += amount
        }
        fun bucketRows(bucket: PayBucket): MethodTotal {
            var amount = 0L
            var count = 0
            for ((method, value) in perMethodAmount) {
                if (methodBucket(method) != bucket) continue
                amount += value
                count += perMethodCount[method] ?: 0
            }
            return MethodTotal(bucket, bucket.label, count, amount)
        }
        val rows = ArrayList<MethodTotal>()
        for (bucket in listOf(PayBucket.CASH, PayBucket.INSTAPAY, PayBucket.WALLETS)) rows.add(bucketRows(bucket))
        val bank = bucketRows(PayBucket.BANK)
        if (bank.count > 0) rows.add(bank)
        // «أخرى»: سطر لكل طريقة باسمها (زي البطاقة)، وبس اللي ليه دفعات.
        for (method in PayMethod.entries) {
            if (methodBucket(method) != PayBucket.OTHER) continue
            val count = perMethodCount[method] ?: 0
            if (count == 0) continue
            rows.add(MethodTotal(PayBucket.OTHER, method.label, count, perMethodAmount[method] ?: 0L))
        }
        return MethodTotals(rows, totalCount, totalAmount)
    }

    /** عدد المرضى اللي عندهم زيارة في الفترة — عمود «مرضى» في جدول الشهور. */
    private fun visitPatients(from: LocalDate, to: LocalDate): Int {
        val seen = HashSet<String>()
        for (v in repo.visits()) {
            val d = v.at.atZone(zone).toLocalDate()
            if (d.isBefore(from) || d.isAfter(to)) continue
            seen.add(v.patientId)
        }
        return seen.size
    }

    /**
     * جدول «كل المرضى في الفترة» (SPEC 4.10): الأعلى قيمة الأول زي الصفحة.
     * [PeriodPatientRow.balance] رصيد الملف الحالي، مش حساب الفترة، وصف الإجمالي
     * بيتجمع هنا — الشاشة بتعرض ومابتجمعش.
     */
    fun periodPatientTable(from: LocalDate, to: LocalDate): PeriodPatientTable {
        val attended = attendedPatients(from, to)
        val followupCount = HashMap<String, Int>()
        for (f in repo.followUps()) {
            if (f.lastAction != FollowUp.ATTENDED) continue
            val at = f.lastActionAt ?: continue
            val day = at.atZone(zone).toLocalDate()
            if (day.isBefore(from) || day.isAfter(to)) continue
            followupCount[f.patientId] = (followupCount[f.patientId] ?: 0) + 1
        }
        val out = ArrayList<PeriodPatientRow>()
        for (p in repo.patients()) {
            var visits = 0
            var charged = 0L
            var paid = 0L
            var disc = 0L
            for (v in repo.visitsOf(p.id)) {
                val d = v.at.atZone(zone).toLocalDate()
                if (d.isBefore(from) || d.isAfter(to)) continue
                visits++
                charged += visitNet(v)
            }
            for (pay in repo.paymentsOf(p.id)) {
                // نفس قاعدة `periodTotals`: عمود «اتدفع» في الجدول لازم يساوي هيدر التقرير.
                if (pay.isVoided) continue
                val amount = piasters(pay.amount)
                if (amount <= 0L) continue
                val d = pay.at.atZone(zone).toLocalDate()
                if (d.isBefore(from) || d.isAfter(to)) continue
                paid += amount
            }
            for (d in repo.discountsOf(p.id)) {
                val day = discountDay(d) ?: continue
                if (day.isBefore(from) || day.isAfter(to)) continue
                disc += piasters(d.amount)
            }
            if (visits == 0 && disc == 0L && p.id !in attended) continue
            out.add(
                PeriodPatientRow(
                    patientId = p.id,
                    name = p.name,
                    visits = visits,
                    charged = charged,
                    paid = paid,
                    discount = disc,
                    // رصيد الملف مش حساب الفترة، وممنوع يبقى سالب في عمود «الباقي».
                    balance = balance(p.id).coerceAtLeast(0L),
                    followups = followupCount[p.id] ?: 0
                )
            )
        }
        val rows = out.sortedWith(compareByDescending<PeriodPatientRow> { it.charged }.thenBy { it.name })
        var visits = 0
        var charged = 0L
        var paid = 0L
        var balance = 0L
        for (r in rows) {
            visits += r.visits
            charged += r.charged
            paid += r.paid
            balance += r.balance
        }
        return PeriodPatientTable(rows, visits, charged, paid, balance)
    }

    /** المرضى اللي عندهم متابعة اتعلّمت «حضر» في الفترة — نفس شرط الصفحة بالحرف. */
    private fun attendedPatients(from: LocalDate, to: LocalDate): Set<String> {
        val out = HashSet<String>()
        for (f in repo.followUps()) {
            if (f.lastAction != FollowUp.ATTENDED) continue
            val at = f.lastActionAt ?: continue
            val day = at.atZone(zone).toLocalDate()
            if (day.isBefore(from) || day.isAfter(to)) continue
            out.add(f.patientId)
        }
        return out
    }

    fun collectedOn(day: LocalDate): PeriodTotals = periodTotals(day, day)

    /**
     * محصّل النهاردة — **المصدر الوحيد** للرقم ده في الواجهة.
     *
     * كارت «محصّل النهاردة» في الرئيسية وشارة المحفظة في الهيدر لازم يقراوا من هنا،
     * مش كل واحد يحسب بنفسه: لو اتنين حسبوا، أي فرق بينهم بيبان للدكتور كتناقض بين
     * الهيدر والرئيسية في نفس اللحظة.
     */
    fun collectedToday(today: LocalDate = LocalDate.now()): Long = collectedOn(today).collected

    fun collectedThisMonth(today: LocalDate = LocalDate.now()): PeriodTotals =
        periodTotals(monthStart(today), today)

    /**
     * مجاميع النهاردة والشهر في **لفة واحدة** على قوائم جاهزة (٢/١).
     *
     * شاشة المدفوعات كانت بتنادي `collectedOn` و`collectedThisMonth` ورا بعض جوه الرسمة:
     * مرتين على كل الزيارات وكل الدفعات وكل المصروفات من أول تاريخ العيادة، و`piasters`
     * بتعمل `BigDecimal` لكل مبلغ — على الـmain thread. الدالة دي بتقرا قوائم بتوصلها
     * (نسخة اتاخدت على الـmain، رخيصة) فتقدر تشتغل على `Dispatchers.Default`.
     *
     * نفس قواعد [periodTotals] بالحرف: الملغاة مش فلوس، والصفر مش دفعة، والزيارة في
     * تاريخها والدفعة في تاريخها والمصروف في تاريخه.
     */
    /**
     * **ملخص واحد لكل أرقام الفلوس** (٢/١): صفوف الحسابات + إجمالي المديونيات +
     * مديونيات المتابعات + تحصيل النهاردة والشهر + المتأخرين، في **لفة واحدة** على
     * المرضى والزيارات والدفعات والمصروفات. كل حقل متساوي بالحرف مع الدالة القديمة
     * اللي كان بيستخدمها (`rows` · `totalDebt` · `debtInFollowUp` · `collectedOn` ·
     * `collectedThisMonth` · `overdueRows`) — و`MoneySummaryTest` بيقيس ده.
     *
     * بيتنادى على [SnapshotRepo] من `Dispatchers.Default`، مش على المستودع الحقيقي.
     */
    fun summary(today: LocalDate = LocalDate.now()): MoneySummary {
        val rows = rows(today)
        var debt = 0L
        var inFollowUp = 0L
        for (r in rows) {
            debt += r.debt
            if (r.openFollowUp && r.balance > 0L) inFollowUp += r.balance
        }
        val (day, month) = dayAndMonthTotals(
            repo.visits(), repo.payments(), repo.expenses(), today
        )
        val limit = overdueThreshold()
        val overdue = rows.filter { it.debt > 0L && it.overdueDays >= limit }
            .sortedWith(compareByDescending<AccountRow> { it.debt }.thenBy { it.overdueDays })
        return MoneySummary(rows, debt, inFollowUp, day, month, overdue)
    }

    fun dayAndMonthTotals(
        visits: List<Visit>,
        payments: List<Payment>,
        expenses: List<Expense>,
        today: LocalDate = LocalDate.now()
    ): Pair<PeriodTotals, PeriodTotals> {
        val from = monthStart(today)
        var dayCharged = 0L
        var dayCollected = 0L
        var dayExpenses = 0L
        var dayCount = 0
        var monthCharged = 0L
        var monthCollected = 0L
        var monthExpenses = 0L
        var monthCount = 0
        for (v in visits) {
            val d = v.at.atZone(zone).toLocalDate()
            if (d.isBefore(from) || d.isAfter(today)) continue
            val c = chargeOf(v)
            monthCharged += c
            if (d == today) dayCharged += c
        }
        for (p in payments) {
            if (p.isVoided) continue
            val d = p.at.atZone(zone).toLocalDate()
            if (d.isBefore(from) || d.isAfter(today)) continue
            val amount = piasters(p.amount)
            if (amount <= 0L) continue
            monthCollected += amount
            monthCount++
            if (d == today) {
                dayCollected += amount
                dayCount++
            }
        }
        for (e in expenses) {
            val d = e.at.atZone(zone).toLocalDate()
            if (d.isBefore(from) || d.isAfter(today)) continue
            val amount = piasters(e.amount)
            monthExpenses += amount
            if (d == today) dayExpenses += amount
        }
        return PeriodTotals(dayCharged, dayCollected, dayExpenses, dayCount) to
            PeriodTotals(monthCharged, monthCollected, monthExpenses, monthCount)
    }

    // ---------- كشف الحساب ----------

    /**
     * كشف الحساب: كل الحركات بالترتيب الزمني، ومجموعها = آخر رصيد = الرصيد في الكارت
     * (SPEC M12). بترجع آخر `limit` سطر، والرصيد اللي بعد كل سطر محسوب من أول التاريخ.
     */
    fun statement(patientId: String, limit: Int = 15): List<StatementLine> {
        val events = mutableListOf<Triple<Instant, String, Pair<Long, Boolean>>>()
        for (v in repo.visitsOf(patientId)) {
            // سطر خصم قديم: بيتعرض خصم في الكشف، مش زيارة بصفر — وإلا آخر «الرصيد بعدها»
            // يطلع أعلى من رصيد الكارت (SPEC M12).
            if (isCreditLine(v)) {
                events.add(Triple(v.at, "خصم", -chargeOf(v) to false))
                continue
            }
            val label = if (v.services.isEmpty()) "زيارة" else "زيارة: " + v.services.joinToString(" + ") { it.name }
            events.add(Triple(v.at, label, visitNet(v) to true))
        }
        for (p in repo.paymentsOf(patientId)) {
            // الملغاة مابتتحسبش في «الرصيد بعدها» — ولو اتحسبت، آخر سطر في الكشف كان
            // بيطلع رقم غير رصيد الكارت اللي فوقه، وهو نفس الشرط اللي الكشف معرّف بيه.
            if (p.isVoided) continue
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

        /** نفس [collectedToday] للي معاه `ClinicRepo` بس (زي الهيدر). */
        fun collectedToday(repo: ClinicRepo, today: LocalDate = LocalDate.now()): Long =
            Money(repo).collectedToday(today)

        const val DEFAULT_OVERDUE_DAYS = 7L

        /** عدد أيام الشارت (SPEC 5.7: أول 63 يوم في الفترة). */
        const val CHART_MAX_DAYS = 63

        /** عدد شهور جدول التقرير الشهري (SPEC 5.7). */
        const val MONTHS_IN_TABLE = 10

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
         * سطر خصم قديم — الصفحة سجّلت الخصم **زيارة بسعر سالب** واسم «خصم» (`v_disc_…`)
         * قبل ما تبقى للخصومات مجموعتها (`discounts`). في بيانات العيادة ١٩ سطر زي ده.
         * الزيارة دي مابتحمّلش فلوس، بتخصم: `patientCharges` عند الصفحة بيجمع `price`
         * بالسالب زي ما هو، فحساب هاني السوساني عندها ٣٤٠٠ وعندنا ٤٤٠٠.
         */
        fun isCreditLine(v: Visit): Boolean = (v.priceOverride ?: 0.0) < 0.0

        /** اللي الزيارة بتحمّله على الحساب: صافيها، أو السالب لو هي سطر خصم قديم. */
        fun chargeOf(v: Visit): Long =
            if (isCreditLine(v)) piastersOf(v.priceOverride ?: 0.0) else netOf(v)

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

        /**
         * «زيادة X» / «عجز X» / «متصفّي» — صافي الفلوس بالكلام، من غير إشارة سالب.
         * نفس صياغة التقارير، والقاعدة: الفلوس بتتكتب بالكلام مش بالإشارة.
         *
         * ليه: `textOf` بياخد abs، فالصافي السالب كان بيتكتب «800 ج.م» من غير إشارة —
         * تذكير الأسبوع والشهر كانوا بيقولوا «الصافي 800 ج.م» والشهر خسران 800. الكلمة
         * هي اللي بتشيل المعنى، مش الإشارة.
         */
        fun netText(piasters: Long): String = when {
            piasters > 0L -> "زيادة " + textOf(piasters)
            piasters < 0L -> "عجز " + textOf(-piasters)
            else -> "متصفّي"
        }

        /**
         * صافي زيارة للعرض: السالب مش سعر — ده سطر خصم قديم (زيارة بسعر سالب)،
         * وبيتكتب «خصم 1,000 ج.م». من غير الكلمة دي كان بيطلع «1,000 ج.م» كأنه خدمة.
         */
        fun visitNetText(piasters: Long): String =
            if (piasters < 0L) "خصم " + textOf(-piasters) else textOf(piasters)

        /**
         * حساب الاستور: «يتبقى X» أو «دفعت زيادة X» — **العنوان** بيتغيّر مع الرقم.
         * قبل كده كان العنوان «يتبقى» والرقم موجب والملاحظة الصغيرة «دفعت زيادة»،
         * فالخلية كانت بتقول حاجتين متضادتين.
         */
        fun storeLeftText(piasters: Long): Pair<String, String> =
            if (piasters < 0L) "دفعت زيادة" to textOf(-piasters)
            else "يتبقى" to textOf(piasters)

        /** نفس المبلغ من غير «ج.م» — للحقول اللي بتتكتب. */
        fun plainOf(piasters: Long): String {
            val abs = if (piasters < 0L) -piasters else piasters
            val pounds = (abs / 100L).toString()
            val cents = (abs % 100L).toInt()
            return if (cents == 0) pounds else String.format(Locale.US, "%s.%02d", pounds, cents)
        }

        /**
         * رقم للعرض في الجداول: فواصل آلاف، من غير «ج.م» (SPEC 553).
         *
         * ليه مش `plainOf`: ده بيملا خانة إدخال («دفع السعر كله» في شاشة الدفع)،
         * والفاصلة جوه خانة رقم بتتقرا وتتكسر بالمسح. العرض له دالة، والإدخال له دالة،
         * والاتنين من نفس الحساب بالقروش — الفرق في الشكل بس.
         */
        fun numOf(piasters: Long): String {
            val abs = if (piasters < 0L) -piasters else piasters
            val pounds = String.format(Locale.US, "%,d", abs / 100L)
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
 * الفترة دي محمّلة من السحابة؟ (`false` = «بيتحمّل»، مش صفر).
 *
 * المستودعات اللي مش Firestore (التستات والنسخة التجريبية) كلها محمّلة.
 */
fun ClinicRepo.coversRange(from: LocalDate, to: LocalDate): Boolean =
    (this as? FirestoreRepo)?.coversRange(from, to) ?: true

/** فيه قراية تاريخ شغالة دلوقتي — الشاشة بتقول «بيتحمّل» وهي مش فاضية. */
fun ClinicRepo.historyLoading(): Boolean = (this as? FirestoreRepo)?.historyLoading() ?: false

/** آخر سبب فشل في قراية تاريخ بالطلب. */
fun ClinicRepo.historyError(): String? = (this as? FirestoreRepo)?.historyError

/** ملف المريض ده اتقري كامل (زياراته ودفعاته القديمة كمان)؟ */
fun ClinicRepo.patientHistoryReady(patientId: String): Boolean =
    (this as? FirestoreRepo)?.patientHistoryReady(patientId) ?: true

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

/**
 * تاريخ سطر الخصم. بيفهم **تلات** صيغ: وقت ISO كامل، ويوم ISO (`yyyy-MM-dd`) زي اللي
 * الصفحة و`EditMoneyDialog` بيكتبوا، و**`dd/MM/yyyy`** — الصيغة اللي `AddDiscountDialog`
 * كان بيكتب بيها لحد ٢٩/١٢.
 *
 * القارئ ده كان ISO بس، فالخصم اللي بيتسجل من التطبيق كان تاريخه «مش مفهوم»:
 * بيتحط ١٩٧٠ في الكشف (سطر «خصم · تاريخ مش مفهوم»)، و`discountDay` بترجّع null
 * فبيغيب من تقارير الفترة كمان. الإصلاح من الطرفين: الكاتب بقى يكتب ISO، والقارئ
 * بقى يفهم القديم اللي اتكتب.
 */
internal fun discountInstant(d: Discount): Instant? {
    if (d.date.isBlank()) return null
    runCatching { Instant.parse(d.date) }.getOrNull()?.let { return it }
    runCatching {
        LocalDate.parse(d.date.take(10)).atStartOfDay(ZoneId.systemDefault()).toInstant()
    }.getOrNull()?.let { return it }
    val parts = d.date.trim().split('/')
    if (parts.size == 3) {
        runCatching {
            LocalDate.of(parts[2].trim().toInt(), parts[1].trim().toInt(), parts[0].trim().toInt())
                .atStartOfDay(ZoneId.systemDefault()).toInstant()
        }.getOrNull()?.let { return it }
    }
    return null
}

/** تاريخ الخصم جاهز للعرض بـ`dd/MM/yyyy` مهما كانت الصيغة اللي اتخزن بيها. */
fun discountDateText(d: Discount): String = discountInstant(d)?.let { Fmt.date(it) } ?: d.date

/**
 * كل الزيارات — من قايمة الزيارات نفسها، **مش** من قايمة المرضى.
 *
 * `patients().flatMap { visitsOf(it.id) }` كان بيسيب زيارة مريض مش في القايمة بره
 * كل مجموع في التطبيق، من غير ما حد يعرف. دلوقتي المصدر هو اللي محمّل فعلًا،
 * والفترة اللي مش محمّلة الشاشة بتقول عليها «بيتحمّل» بدل ما تطبع صفر.
 */
private fun ClinicRepo.visitsOfEveryPatient(): List<Visit> = visits()

/** يوم سطر الخصم — نفس قراية `discountInstant`، بس لليوم اللي بيتفلتر بيه. */
private fun discountDay(d: Discount): LocalDate? =
    discountInstant(d)?.atZone(ZoneId.systemDefault())?.toLocalDate()

private fun ClinicRepo.paymentsOfEveryPatient(): List<Payment> = payments()

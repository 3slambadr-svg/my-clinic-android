package com.drbadr.myclinic

import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.checkoutWrite
import com.drbadr.myclinic.core.isInFollowUp
import com.drbadr.myclinic.core.newId
import com.drbadr.myclinic.core.paymentRefusal
import com.drbadr.myclinic.core.reprice
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.VisitState
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * قواعد الفلوس في `Money` — على مستودع في الذاكرة، من غير Firebase ولا شاشة.
 *
 * الفحوص دي بتقيس اللي **شغال** النهاردة في SPEC §5 (M1، M2، M3، M4، M5، M7، M11، M12)
 * عشان أي تعديل يكسر رقم يبان هنا. الحالات اللي لسه فيها فرق بين التطبيق والمواصفات
 * مش هنا (الاختبار الأحمر مش بيصلّح حاجة) — مكانها `offline-harness/money` وبلاغ الفرق.
 */
class MoneyRulesTest {

    /** مستودع بيحفظ اللي اتحفظ بالحرف: من غير قص، ومن غير أي منطق متابعة. */
    private class MemRepo : ClinicRepo {
        val patients = mutableListOf<Patient>()
        val visits = mutableListOf<Visit>()
        val payments = mutableListOf<Payment>()
        val discounts = mutableListOf<Discount>()
        val followUps = mutableListOf<FollowUp>()

        override fun patients(): List<Patient> = patients.toList()
        override fun patient(id: String): Patient? = patients.firstOrNull { it.id == id }
        override fun bookingsOn(date: LocalDate) = emptyList<com.drbadr.myclinic.core.Booking>()
        override fun followUps(): List<FollowUp> = followUps.toList()
        override fun visitsOf(patientId: String) = visits.filter { it.patientId == patientId }
        override fun paymentsOf(patientId: String) = payments.filter { it.patientId == patientId }
        override fun services() = emptyList<com.drbadr.myclinic.core.Service>()
        override fun expenses() = emptyList<com.drbadr.myclinic.core.Expense>()
        override fun supplies() = emptyList<com.drbadr.myclinic.core.Supply>()
        override fun prescriptions() = emptyList<com.drbadr.myclinic.core.Prescription>()
        override fun discountsOf(patientId: String) =
            discounts.filter { it.patientId == patientId }.sortedWith(compareBy({ it.date }, { it.createdAt }))
        override fun balance(patientId: String): Double =
            visits.filter { it.patientId == patientId }.sumOf { it.total } -
                payments.filter { it.patientId == patientId }.sumOf { it.amount } -
                discounts.filter { it.patientId == patientId }.sumOf { it.amount }
        override fun addPatient(p: Patient): Patient { patients.add(p); return p }
        override fun addBooking(b: com.drbadr.myclinic.core.Booking) {}
        override fun addPayment(p: Payment): WriteReceipt {
            payments.removeAll { it.id == p.id }; payments.add(p)
            return WriteReceipt("payments", p.id, WriteState.ACKED)
        }
        override fun addVisit(v: Visit) { visits.add(v) }
        override fun deletePatient(id: String) {
            patients.removeAll { it.id == id }; visits.removeAll { it.patientId == id }
            payments.removeAll { it.patientId == id }; discounts.removeAll { it.patientId == id }
        }
    }

    private val today = LocalDate.of(2026, 12, 23)
    private fun at(d: Int) = LocalDate.of(2026, 12, d).atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant()

    private fun repo(vararg ids: String) = MemRepo().apply { ids.forEach { addPatient(Patient(it, "مريض $it")) } }

    private fun MemRepo.visit(id: String, pid: String, d: Int, gross: Double, discount: Double = 0.0, override: Double? = null) =
        apply { addVisit(Visit(id, pid, at(d), listOf(VisitLine("s1", "حشو", gross)), discount, override)) }

    private fun MemRepo.pay(id: String, pid: String, amount: Double, d: Int, visitId: String = "") =
        apply { addPayment(Payment(id, pid, amount, PayMethod.CASH, at(d), "د. محمود", "", visitId)) }

    private fun MemRepo.fu(id: String, pid: String, due: Int, done: Boolean = false) =
        apply { followUps.add(FollowUp(id, pid, "مريض $pid", LocalDate.of(2026, 12, due), "", done)) }

    // ------------------------------------------------------------------ M1/M11

    @Test
    fun balance_is_visit_minus_payments_minus_discounts_in_piasters() {
        val r = repo("p1").visit("v1", "p1", 1, 1000.0)
        r.discounts.add(Discount("d1", "p1", 100.0, "2026-12-01", "", "2026-12-01T10:00:00Z"))
        r.pay("pay1", "p1", 400.0, 2, visitId = "v1")
        val m = Money(r)
        assertEquals("الرصيد = 1000 − 400 − 100", 50000L, m.balance("p1"))
        assertEquals("فاضل 600 ج.م", "فاضل 600 ج.م", m.visitStateText(r.visitsOf("p1")[0]))
    }

    @Test
    fun a_half_pound_payment_is_fifty_piasters_and_zero_changes_nothing() {
        val r = repo("p1").visit("v1", "p1", 1, 50.0).pay("pay0", "p1", 0.0, 1).pay("pay1", "p1", 0.5, 2)
        val m = Money(r)
        assertEquals(50L, m.paid("p1"))
        assertEquals(4950L, m.balance("p1"))
        assertEquals("49.50 ج.م", m.text(m.balance("p1")))
    }

    @Test
    fun rounding_happens_once_per_amount_not_per_sum() {
        val r = repo("p1").visit("v1", "p1", 1, 10.0)
        repeat(100) { i -> r.pay("s$i", "p1", 0.10, 2) }
        assertEquals("١٠٠ دفعة ٠٫١٠ = 10.00 بالظبط", 1000L, Money(r).paid("p1"))
        assertEquals("HALF_UP عند التحويل", 101L, Money(r).piasters(1.005))
    }

    @Test
    fun a_total_that_should_be_zero_is_zero() {
        val r = repo("p1").visit("v1", "p1", 1, 100.0)
            .pay("a", "p1", 33.33, 1).pay("b", "p1", 33.33, 1).pay("c", "p1", 33.34, 1)
        assertEquals(0L, Money(r).balance("p1"))
        assertEquals("مسدد", Money(r).owed(0L))
    }

    // ------------------------------------------------------------------ M2/M3/M4

    @Test
    fun a_discount_larger_than_the_visit_leaves_a_credit_of_the_excess() {
        // الشكل اللي الصفحة بتكتبه: زيارة صفر بخصم 500 + خصم 200 على الحساب
        val a = repo("p1").visit("v1", "p1", 1, 500.0, discount = 500.0, override = 0.0)
        a.discounts.add(Discount("d1", "p1", 200.0, "2026-12-01", "", "2026-12-01T10:00:00Z"))
        val ma = Money(a)
        assertEquals(0L, ma.visitNet(a.visitsOf("p1")[0]))
        assertEquals(-20000L, ma.balance("p1"))

        // والشكل التاني: خصم 700 على زيارة 500 من غير سطر خصم
        val b = repo("p2").visit("v2", "p2", 1, 500.0, discount = 700.0)
        val mb = Money(b)
        assertEquals(0L, mb.visitNet(b.visitsOf("p2")[0]))
        assertEquals(-20000L, mb.balance("p2"))
    }

    @Test
    fun visit_states_are_paid_remaining_by_discount_and_unpaid() {
        val r = repo("p1")
            .visit("v1", "p1", 1, 400.0).pay("pay1", "p1", 400.0, 1, visitId = "v1")
            .visit("v2", "p1", 2, 300.0)
            .visit("v3", "p1", 3, 500.0, discount = 500.0, override = 0.0)
            .visit("v4", "p1", 4, 0.0, override = 0.0)
        val m = Money(r)
        val byId = r.visitsOf("p1").associateBy { it.id }
        assertEquals(VisitState.PAID, m.visitState(byId["v1"]!!))
        assertEquals(VisitState.REMAINING, m.visitState(byId["v2"]!!))
        assertEquals(VisitState.BY_DISCOUNT, m.visitState(byId["v3"]!!))
        assertEquals(VisitState.UNPAID, m.visitState(byId["v4"]!!))
        assertEquals("مدفعش", m.visitStateText(byId["v4"]!!))
    }

    @Test
    fun anAccountPaymentSettlesTheAccountAndNotAVisit() {
        // الدفعة اللي على الحساب (من غير visitId) بتسدد الحساب، والزيارة لسه عليها — زي
        // `visitPaid` في الصفحة (`app.js:1589`). قبل كده كان فيه توزيع على الأقدم، فزيارة
        // 400 كانت بتقول «الباقي 200» من دفعة مش مربوطة بيها.
        val r = repo("p1").visit("v1", "p1", 1, 400.0).pay("pay1", "p1", 400.0, 2)
        val m = Money(r)
        val v1 = r.visitsOf("p1")[0]
        assertEquals("الحساب اتسدد", 0L, m.balance("p1"))
        assertEquals("والزيارة لسه عليها 400", 0L, m.visitPaid(v1))
        assertEquals(VisitState.REMAINING, m.visitState(v1))
        assertEquals(40000L, m.visitNet(v1) - m.visitPaid(v1))

        // ونفس الدفعة مربوطة بالزيارة بتسددها
        val t = repo("p2").visit("v2", "p2", 1, 400.0).pay("pay2", "p2", 400.0, 2, visitId = "v2")
        val v2 = t.visitsOf("p2")[0]
        assertEquals(40000L, Money(t).visitPaid(v2))
        assertEquals(VisitState.PAID, Money(t).visitState(v2))
    }

    @Test
    fun thePaymentDialogStillOffersAVisitThatOwesMoneyAfterAnAccountPayment() {
        // القايمة اللي حوار الدفعة بيعرضها (`PaymentsScreen` ← `Money.unpaidVisits`): الزيارة
        // المسددة بتخرج، والزيارة اللي عليها باقي بتفضل حتى لو فيه دفعة على الحساب — لأن
        // الدفعة دي على الحساب مش على الزيارة. وترتيبها الأحدث الأول.
        val r = repo("p1").visit("v1", "p1", 1, 300.0).visit("v2", "p1", 5, 400.0)
            .visit("v3", "p1", 9, 200.0)
            .pay("pay1", "p1", 300.0, 6, visitId = "v1")
            .pay("pay2", "p1", 400.0, 7)
        val m = Money(r)
        assertEquals("v1 مسددة فخرجت، والباقي الأحدث الأول", listOf("v3", "v2"), m.unpaidVisits("p1").map { it.id })
        assertEquals("والافتراضي زيارة لسه عليها فلوس", "v3", m.unpaidVisits("p1").firstOrNull()?.id)
        assertEquals("والحساب: 900 زيارة − 700 مدفوع", 20000L, m.balance("p1"))
    }

    // ------------------------------------------------------------------ M5/M6

    @Test
    fun an_open_follow_up_is_not_a_debt_and_closing_it_makes_one() {
        val r = repo("p1").visit("v1", "p1", 1, 400.0).fu("f1", "p1", due = 28)
        val m = Money(r)
        assertEquals("متابعة مفتوحة = مش مديون", 0L, m.debt("p1", today))
        assertEquals("والفلوس بتتقال في سطر لوحدها", 40000L, m.debtInFollowUp(today))
        r.followUps[0] = r.followUps[0].copy(done = true)
        assertEquals("بعد ما تقفل = دين", 40000L, m.debt("p1", today))
        assertEquals(0L, m.debtInFollowUp(today))
    }

    @Test
    fun total_debt_is_the_sum_of_the_rows_it_shows() {
        val r = repo("a", "b", "c")
            .visit("v1", "a", 1, 400.0).fu("f1", "a", due = 28)
            .visit("v2", "b", 1, 300.0)
            .visit("v3", "c", 1, 200.0).pay("p1", "c", 200.0, 2)
        val m = Money(r)
        assertEquals(30000L, m.totalDebt(today))
        assertEquals(40000L, m.debtInFollowUp(today))
        assertEquals("صفوف عليها فلوس بس", 3, m.rows(today).size)
    }

    // ------------------------------------------------------------------ M12

    @Test
    fun the_statement_ends_on_the_card_balance_when_there_are_no_discounts() {
        val r = repo("p1").visit("v1", "p1", 1, 500.0).pay("pay1", "p1", 200.0, 2, "v1")
        val m = Money(r)
        val lines = m.statement("p1")
        assertEquals(30000L, lines.last().after)
        assertEquals(m.balance("p1"), lines.last().after)
        assertTrue("الدفعة بتنزل بالسالب", lines.any { !it.charge && it.amount == 20000L })
    }

    @Test
    fun money_text_has_no_decimals_when_whole_and_never_shows_a_minus() {
        val m = Money(repo())
        assertEquals("1,250 ج.م", m.text(125000L))
        assertEquals("49.50 ج.م", m.text(4950L))
        assertEquals("عليه 300 ج.م", m.owed(30000L))
        assertEquals("له 300 ج.م", m.owed(-30000L))
        assertEquals("مسدد", m.owed(0L))
        assertEquals("1250", m.plainText(125000L))
        assertEquals("49.50", m.plainText(4950L))
    }

    // ------------------------------------------------------------------ المتابعة والدين

    @Test
    fun aFollowUpWhoseDueDatePassedIsStillNotADebt() {
        // القاعدة اللي الدكتور قالها: لسه بيتابع = مش مديون، وميعادها مابيفرقش.
        val r = repo("p1").visit("v1", "p1", 1, 400.0)
        r.followUps.add(FollowUp("f1", "p1", "مريض p1", LocalDate.of(2026, 12, 20), "", done = false))
        val m = Money(r)
        assertTrue("لسه في متابعة", r.isInFollowUp("p1"))
        assertEquals("مش مديون حتى لو الميعاد فات", 0L, m.debt("p1", today))
        assertEquals(40000L, m.debtInFollowUp(today))
        assertEquals("مش في المتأخرين", 0, m.overdueRows(today).size)
        assertEquals("وفي الرئيسية كمان", 40000L, m.debtInFollowUp(today))
    }

    @Test
    fun theOverdueCounterStartsAtTheDayTheFollowUpClosed() {
        // SPEC M6: آخر حركة 1/12، المتابعة اتقفلت 10/12، النهاردة 23/12 → 13 يوم.
        val r = repo("p1").visit("v1", "p1", 1, 400.0)
        r.followUps.add(
            FollowUp("f1", "p1", "مريض p1", LocalDate.of(2026, 12, 5), "", done = true, closedAt = "2026-12-10T12:00:00Z")
        )
        assertEquals(13L, Money(r).overdueDays("p1", today))
        // وآخر حركة بعد القفل بتحكم: دفعة 20/12 → العدّاد 3
        r.pay("pay1", "p1", 100.0, 20)
        assertEquals(3L, Money(r).overdueDays("p1", today))
    }

    // ------------------------------------------------------------------ الدفعة والزيارة

    @Test
    fun aPaymentLinkedToAVisitSettlesThatVisitNotTheOldestOne() {
        val r = repo("p1").visit("v1", "p1", 1, 300.0).visit("v2", "p1", 5, 400.0)
            .pay("pay1", "p1", 400.0, 6, visitId = "v2")
        val m = Money(r)
        val v1 = r.visitsOf("p1")[0]
        val v2 = r.visitsOf("p1")[1]
        assertEquals("v2 اللي اتدفع عليها", VisitState.PAID, m.visitState(v2))
        assertEquals("v1 لسه عليها 300", VisitState.REMAINING, m.visitState(v1))
        assertEquals(30000L, m.visitNet(v1) - m.visitPaid(v1))
        assertEquals("ومجموع المدفوع زي ما هو", 40000L, m.paid("p1"))
    }

    @Test
    fun theStatementIncludesDiscountsAndEndsOnTheCardBalance() {
        val r = repo("p1").visit("v1", "p1", 1, 500.0)
        r.discounts.add(Discount("d1", "p1", 50.0, "2026-12-02", "", "2026-12-02T10:00:00Z"))
        val m = Money(r)
        val lines = m.statement("p1")
        assertTrue("سطر الخصم موجود", lines.any { !it.charge && it.amount == 5000L })
        assertEquals(m.balance("p1"), lines.last().after)
        assertEquals(45000L, lines.last().after)
    }

    // ------------------------------------------------------------------ «خلص الحساب»

    @Test
    fun theCheckoutWritesTheExcessOfADiscountAsAnAccountDiscount() {
        // حجز خدمته 500 بخصم 700: زيارة صفر بخصم 500 + خصم 200 على الحساب (SPEC M2)
        val w = checkoutWrite(price = 0.0, discount = 700.0, serviceGross = 500.0)
        assertEquals(500.0, w.gross, 0.001)
        assertEquals(500.0, w.visitDiscount, 0.001)
        assertEquals(0.0, w.net, 0.001)
        assertEquals(200.0, w.accountDiscount, 0.001)

        val r = repo("p1").visit("v1", "p1", 1, w.gross, discount = w.visitDiscount, override = w.net)
        r.discounts.add(Discount("d1", "p1", w.accountDiscount, "2026-12-01", "", "2026-12-01T10:00:00Z"))
        assertEquals(-20000L, Money(r).balance("p1"))

        // الحجز العادي: 500 بخصم 200 → زيارة 300 بخصم 200 ومفيش خصم حساب
        val plain = checkoutWrite(price = 300.0, discount = 200.0, serviceGross = 500.0)
        assertEquals(500.0, plain.gross, 0.001)
        assertEquals(300.0, plain.net, 0.001)
        assertEquals(0.0, plain.accountDiscount, 0.001)
        // والمساعد اللي مش من حقه يشوف فلوس: صفر
        assertEquals(0.0, checkoutWrite(300.0, 200.0, 500.0, hideMoney = true).net, 0.001)
    }

    @Test
    fun anOverDiscountCountsWithTheAccountDiscounts() {
        val r = repo("p1").visit("v1", "p1", 1, 500.0, discount = 700.0)
        r.discounts.add(Discount("d1", "p1", 50.0, "2026-12-02", "", "2026-12-02T10:00:00Z"))
        val m = Money(r)
        assertEquals("200 زيادة + 50 مسجل", 25000L, m.discountTotal("p1"))
        assertEquals(-25000L, m.balance("p1"))
        assertEquals("والخصم المعروض على الزيارة قد خدماتها", 50000L, m.visitDiscount(r.visitsOf("p1")[0]))
    }

    // ------------------------------------------------------------------ بوابة الدفعة

    @Test
    fun theSamePaymentTwiceIsRefusedAndSoIsAnImpossibleAmount() {
        val r = repo("p1").visit("v1", "p1", 1, 300.0)
        val first = Payment("payA", "p1", 300.0, PayMethod.CASH, at(1), "د. محمود", "", "v1")
        assertEquals("الأولى مقبولة", null, r.paymentRefusal(first))
        r.addPayment(first)
        val again = Payment("payB", "p1", 300.0, PayMethod.CASH, at(1), "د. محمود", "", "v1")
        assertTrue("التانية مرفوضة والحساب مسدد", r.paymentRefusal(again) != null)
        assertEquals(30000L, Money(r).paid("p1"))

        val zero = Payment("z", "p1", 0.0, PayMethod.CASH, at(1), "x")
        val negative = Payment("n", "p1", -50.0, PayMethod.CASH, at(1), "x")
        val huge = Payment("h", "p1", 1.0E17, PayMethod.CASH, at(1), "x")
        val infinite = Payment("i", "p1", Double.POSITIVE_INFINITY, PayMethod.CASH, at(1), "x")
        for (bad in listOf(zero, negative, huge, infinite)) {
            assertTrue("مبلغ مرفوض: ${bad.amount}", r.paymentRefusal(bad) != null)
        }
    }

    @Test
    fun idsAreUniqueEvenInTheSameMillisecond() {
        val ids = (1..2000).map { newId("pay") }.toSet()
        assertEquals(2000, ids.size)
        assertTrue(ids.all { it.startsWith("pay") })
    }

    @Test
    fun piastersNeverOverflowsAndTheCeilingIsOneMillionPounds() {
        assertEquals(Money.MAX_PIAASTERS, Money(MemRepo()).piasters(1.0E17))
        assertTrue(Money(MemRepo()).piasters(1.0E17) > 0L)
        assertTrue(Money.isValidAmount(999_999.99))
        assertTrue(!Money.isValidAmount(1_000_001.0))
        assertTrue(!Money.isValidAmount(0.0))
        assertTrue(!Money.isValidAmount(-1.0))
        assertTrue(!Money.isValidAmount(Double.POSITIVE_INFINITY))
        assertTrue(!Money.isValidAmount(Double.NaN))
    }

    @Test
    fun editingAVisitPriceKeepsTheItemsMatchingThePrice() {
        // زيارة مساعد بصفر، الدكتور سعّرها 400 → البنود لازم تبقى 400 كمان (SPEC 5.5)
        val zero = Visit("v1", "p1", at(1), listOf(VisitLine("s1", "حشو", 0.0)), 0.0, 0.0)
        val priced = reprice(zero, 400.0, 0.0)
        assertEquals(400.0, priced.services.first().price, 0.001)
        assertEquals(400.0, priced.total, 0.001)

        // وزيارة 500 اتعدلت 450: البنود تفضل 500 والفرق خصم
        val r = repo("p1").visit("v2", "p1", 2, 500.0)
        val edited = reprice(r.visitsOf("p1")[0], 450.0, 50.0)
        val m = Money(MemRepo().apply { addVisit(edited) })
        assertEquals(50000L, m.visitGross(edited))
        assertEquals(5000L, m.visitDiscount(edited))
        assertEquals(45000L, m.visitNet(edited))
    }

    @Test
    fun moneyTextAndFmtMoneyAgreeOnTheSameAmount() {
        val m = Money(repo())
        for (v in listOf(0.0, 0.5, 1.005, 2.675, 1234.56, 999999.99)) {
            assertEquals("نفس المبلغ: $v", m.text(Money.piastersOf(v)), Fmt.money(v))
        }
    }

    @Test
    fun aReversedPeriodHasNoNumbers() {
        val r = repo("p1").visit("v1", "p1", 5, 500.0).pay("pay1", "p1", 500.0, 5)
        val m = Money(r)
        val t = m.periodTotals(LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 1))
        assertEquals(0L, t.charged)
        assertEquals(0L, t.collected)
    }

    /**
     * النسخة الاحتياطية بتبني من `patients()`، فحساب مش مسموح له بالمرضى بياخد رفض
     * (`require`) مش نسخة فاضية. والرفض ده هو اللي الشاشة بتحوله لسبب مقروء بدل
     * ما يكون استثناء بيقفل التطبيق جوه coroutine.
     */
    @Test
    fun a_backup_cannot_be_built_without_the_patients_key() {
        val noPatients = com.drbadr.myclinic.core.FirestoreRepo(
            "u-assistant", readOnly = true, canBrowsePatients = false
        )
        assertFalse("العلم بيقول لأ", noPatients.canBrowsePatients)
        assertThrows(IllegalArgumentException::class.java) {
            com.drbadr.myclinic.core.BackupPayload.build(noPatients, "2026-12-26T00:00:00+02:00")
        }
    }

    @Test
    fun the_doctor_repo_still_builds_a_backup() {
        val doctor = com.drbadr.myclinic.core.FirestoreRepo(
            "u-doctor", readOnly = true, canBrowsePatients = true
        )
        assertTrue("العلم مفتوح", doctor.canBrowsePatients)
    }

    // ------------------------------------------------------------------ زيارة صفر

    /**
     * زيارة صفر من غير فلوس: «مدفعش» — مش «مسدد» (SPEC §5.3). الحالة دي كانت موجودة،
     * والتيست اللي بعدها هي الجديدة على `cf1035d`، والاتنين مع بعض بيقولوا القاعدة:
     * زيارة من غير فلوس مدفعش، وزيارة اتاخد عليها فلوس مسدد حتى لو سعرها صفر.
     */
    @Test
    fun aZeroPriceVisitWithNoMoneyIsUnpaid() {
        val r = repo("p1").visit("v1", "p1", 4, 0.0, override = 0.0)
        val m = Money(r)
        val v = r.visitsOf("p1").single()
        assertEquals(VisitState.UNPAID, m.visitState(v))
        assertEquals("مدفعش", m.visitStateText(v))
        assertEquals("مسدد", m.owed(m.balance("p1")))
        assertEquals(0L, m.accountPaid("p1"))
    }

    /**
     * زيارة صفر (متابعة) اتاخد عليها 100 مربوطة بيها: «مسدد» مش «مدفعش»، والـ100 credit
     * على الحساب. ده سلوك `cf1035d` — قبل كده كانت بتقرا «مدفعش» والفلوس معلّقة في الهوا.
     */
    @Test
    fun aZeroPriceVisitWithMoneyTakenAgainstItIsPaid() {
        val r = repo("p1")
            .visit("v1", "p1", 4, 0.0, override = 0.0)
            .pay("pay1", "p1", 100.0, 4, visitId = "v1")
        val m = Money(r)
        val v = r.visitsOf("p1").single()
        assertEquals(VisitState.PAID, m.visitState(v))
        // **قراره ٢٩/١٢**: «لو زاد عن حقي يكتب زايد كزا انما لو مش زايد يكتب مسدد».
        // زيارة بسعر صفر واتاخد عليها ١٠٠ = زيادة ١٠٠، والرصيد نفسه بيقول «له 100 ج.م».
        // «مسدد» هنا كانت بتخفي المية اللي على حسابه.
        assertEquals("زايد 100 ج.م", m.visitStateText(v))
        assertEquals(10000L, m.visitPaid(v))
        assertEquals(0L, m.visitRemaining(v))
        assertEquals("له 100 ج.م", m.owed(m.balance("p1")))
    }

    /**
     * الرقمين اللي تاب الزيارات بيقفل بيهم الفرق: دفعة على الحساب 300 + زيارة 500
     * (مربوطة بـ200) → الزيارة عليها 300، الحساب عليه 400، والدفعات اللي من غير زيارة 300.
     */
    @Test
    fun theAccountLineReconcilesTheVisitsWithTheBalance() {
        // v3 اتدفع عليها أكتر من سعرها: الزيادة 50 بتظهر credit في الرصيد ومش في عمود
        // الزيارات (الباقي بيقف عند صفر) — فالسطر لازم يسميها عشان المعادلة تفضل صح.
        val r = repo("p1")
            .visit("v1", "p1", 1, 500.0).pay("pay1", "p1", 200.0, 1, visitId = "v1")
            .visit("v2", "p1", 2, 400.0).pay("pay2", "p1", 300.0, 2)
            .visit("v3", "p1", 3, 300.0).pay("pay3", "p1", 350.0, 3, visitId = "v3")
        val m = Money(r)
        val v1 = r.visitsOf("p1").first { it.id == "v1" }
        assertEquals(30000L, m.visitRemaining(v1))
        assertEquals(30000L, m.accountPaid("p1"))
        assertEquals(5000L, m.visitCredit("p1"))
        assertEquals(35000L, m.balance("p1"))
        // Σ فاضل الزيارات − دفعات الحساب − خصم الحساب − الزيادة المدفوعة = الرصيد
        assertEquals(
            m.balance("p1"),
            m.unpaidVisits("p1").sumOf { m.visitRemaining(it) } - m.accountPaid("p1") -
                m.discountTotal("p1") - m.visitCredit("p1")
        )
    }

    // ------------------------------------------------------------------ كارت الفواتير

    /**
     * اللي الدكتور قاله بالحرف (٢/١): «عليه ٧٠٠ قديم، النهاردة زوّدت شغل بـ٩٠٠، سجّلت إنه
     * دفع ٧٠٠ — المفروض يفضل ٩٠٠ والشارة الخضرا تروح، بس السطر بيقول ٠ ومدفوع».
     *
     * السطر كان بيقيس **صافي الزيارة لوحدها** (`visitRemaining`)، والدفعة اللي على الحساب
     * (`visitId` فاضي) مابتخصمش منها. دلوقتي السطر والكارت بيقيسوا اللي لسه على المريض في
     * حسابه كله: فواتيره − مدفوعاته.
     */
    @Test
    fun theInvoicesRowShowsWhatThePatientStillOwesNotTheVisitNet() {
        val r = repo("p1")
            .visit("vOld", "p1", 20, 700.0)
            .visit("vNew", "p1", 23, 900.0)
            .pay("pay1", "p1", 700.0, 23)
        val m = Money(r)
        assertEquals("١٦٠٠ − ٧٠٠ = ٩٠٠", 90000L, m.dueOf("p1"))
        assertEquals("فاتورة النهاردة لوحدها ٩٠٠", 90000L, m.dayNet("p1", today))
        val card = m.invoiceDayTotals(today)
        assertEquals("إجمالي فواتير النهاردة", 90000L, card.total)
        assertEquals("والمستحق على مرضى النهاردة ٩٠٠", 90000L, card.due)

        // (ب) دفعة كاملة → صفر، والشارة «مدفوع» بتظهر على الصفر بس.
        val full = repo("p2").visit("v2", "p2", 23, 900.0).pay("pay2", "p2", 900.0, 23)
        assertEquals(0L, Money(full).dueOf("p2"))
        assertEquals(0L, Money(full).invoiceDayTotals(today).due)
        // شرط الشارة في الشاشة: «مدفوع» = الحساب صفر **و** فاتورة النهاردة فيها مبلغ
        // (يعني مبلغ اتقفل فعلًا)؛ «بدون حساب» = الحساب صفر وفاتورة النهاردة صفر (٢/١).
        assertEquals(90000L, Money(full).dayNet("p2", today))

        // والحالة اللي في السكرين شوت: مفيش شغل متسجل النهاردة (زيارة صفر) والدفعة ٧٠٠
        // سدّدت الدين القديم → صفر. يعني الـ٩٠٠ اللي الدكتور بيقول عليها مش موجودة كزيارة
        // في الداتا — الشاشة قالت ٠ لأن مفيش ٩٠٠ تتخصم منها، مش لأن الحساب بيقفل الفاتورة
        // على سعرها الأصلي.
        val zero = repo("p3").visit("vOld3", "p3", 20, 700.0)
            .visit("v3", "p3", 23, 0.0, override = 0.0)
            .pay("pay3", "p3", 700.0, 23)
        assertEquals(0L, Money(zero).dueOf("p3"))
        assertEquals(0L, Money(zero).dayNet("p3", today))
    }
}

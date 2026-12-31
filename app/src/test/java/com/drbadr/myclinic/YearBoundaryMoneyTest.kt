package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Reminders
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Store
import com.drbadr.myclinic.core.StorePay
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.SuppliesLocal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * حدود السنة على **الفلوس**: حساب الاستور، عمر الدين، والترحيل عبر 31/12 → 1/1.
 *
 * كل الأرقام من `Money` و`SuppliesLocal` على مستودع في الذاكرة — مفيش Firebase ولا
 * شاشة. الوقت بيدخل كوسيط في كل نداء، فالتست بيقيس اليوم اللي بيتحسب، مش اليوم اللي
 * بيتشغل فيه.
 *
 * **الحساب اللي بيتقاس:** الاستور بيفضل حساب واحد عبر السنتين — «كان عليا» مابيتصفّرش
 * في 1/1، والدفعة اللي اتسجلت 31/12 الساعة 23:50 مصروفها في 31/12، واللي اتسجلت 1/1
 * الساعة 00:10 مصروفها في 1/1 — ومفيش دفعة بتتحسب في اليومين.
 */
class YearBoundaryMoneyTest {

    private class MemRepo : ClinicRepo {
        val patients = mutableListOf<Patient>()
        val visits = mutableListOf<Visit>()
        val payments = mutableListOf<Payment>()
        val discounts = mutableListOf<Discount>()
        val followUps = mutableListOf<FollowUp>()
        val expenses = mutableListOf<Expense>()
        val stores = mutableListOf<Store>()
        val storePays = mutableListOf<StorePay>()
        val bookings = mutableListOf<Booking>()

        override fun patients(): List<Patient> = patients.toList()
        override fun patient(id: String): Patient? = patients.firstOrNull { it.id == id }
        override fun bookingsOn(date: LocalDate) = bookings.filter { it.date == date }
        override fun followUps(): List<FollowUp> = followUps.toList()
        override fun visitsOf(patientId: String) = visits.filter { it.patientId == patientId }
        override fun paymentsOf(patientId: String) = payments.filter { it.patientId == patientId }
        override fun services() = emptyList<Service>()
        override fun expenses() = expenses.toList()
        override fun supplies() = emptyList<Supply>()
        override fun prescriptions() = emptyList<Prescription>()
        override fun stores() = stores.toList()
        override fun storePaysOf(storeId: String) = storePays.filter { it.storeId == storeId }
        override fun allStorePays() = storePays.toList()
        override fun discountsOf(patientId: String) =
            discounts.filter { it.patientId == patientId }.sortedWith(compareBy({ it.date }, { it.createdAt }))
        override fun balance(patientId: String): Double =
            visits.filter { it.patientId == patientId }.sumOf { it.total } -
                payments.filter { it.patientId == patientId }.sumOf { it.amount } -
                discounts.filter { it.patientId == patientId }.sumOf { it.amount }
        override fun addPatient(p: Patient): Patient { patients.add(p); return p }
        override fun addBooking(b: Booking) { bookings.add(b) }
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

    private val zone: ZoneId = ZoneId.systemDefault()

    private val newYearsEve: LocalDate = LocalDate.of(2026, 12, 31)
    private val newYear: LocalDate = LocalDate.of(2027, 1, 1)

    private fun at(day: LocalDate, hour: Int, minute: Int = 0): Instant =
        day.atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant()

    private fun repo(vararg ids: String) =
        MemRepo().apply { ids.forEach { addPatient(Patient(it, "مريض $it")) } }

    /** زيارة بالسعر اللي اتقال، في اللحظة اللي اتقالت. */
    private fun MemRepo.visit(id: String, pid: String, whenAt: Instant, gross: Double) =
        apply { addVisit(Visit(id, pid, whenAt, listOf(VisitLine("s1", "حشو", gross)))) }

    private fun MemRepo.pay(id: String, pid: String, amount: Double, whenAt: Instant) =
        apply { addPayment(Payment(id, pid, amount, PayMethod.CASH, whenAt, "د. محمود", "")) }

    // ------------------------------------------------ الاستور

    /**
     * حساب الاستور بيعيش عبر الحد: «كان عليا» هو هو، و«دفعت» بيجمع اللي في السنتين،
     * و«يتبقى» = كان عليا − دفعت. مفيش تصفير ومفيش دفعة بتضيع لما السنة تتقلب.
     */
    @Test
    fun theStoreAccountCarriesAcrossTheYearInsteadOfResetting() {
        val r = MemRepo().apply {
            stores.add(Store("s1", "ديب دنت", "01005493199", 5000.0))
            // دفعة آخر ليلة السنة، ودفعة أول يوم في السنة الجديدة.
            storePays.add(StorePay("sp1", "s1", 2000.0, at(newYearsEve, 23, 50), "", "ex1"))
            storePays.add(StorePay("sp2", "s1", 3000.0, at(newYear, 0, 10), "", "ex2"))
            expenses.add(Expense("ex1", "خامات ومستلزمات", 2000.0, at(newYearsEve, 23, 50)))
            expenses.add(Expense("ex2", "خامات ومستلزمات", 3000.0, at(newYear, 0, 10)))
        }
        val local = SuppliesLocal(r)

        assertEquals("«كان عليا» زي ما هو — مابيتصفّرش مع السنة", 5000.0, local.stores.single().opening, 0.001)
        assertEquals("«دفعت» = 2000 (31/12) + 3000 (1/1)", 5000.0, local.paid("s1"), 0.001)
        assertEquals("«يتبقى» = صفر", 0.0, local.left("s1"), 0.001)
    }

    /** دفع زيادة عبر الحد بيتعرض «دفعت زيادة» (سالب في الحساب) — مش بيتقص عند صفر. */
    @Test
    fun overpayingAStoreAcrossTheBoundaryStaysANegativeLeftNotZero() {
        val r = MemRepo().apply {
            stores.add(Store("s1", "السواحلي", "", 1000.0))
            storePays.add(StorePay("sp1", "s1", 1500.0, at(newYear, 0, 10), "", "ex1"))
            expenses.add(Expense("ex1", "خامات ومستلزمات", 1500.0, at(newYear, 0, 10)))
        }
        val local = SuppliesLocal(r)

        assertEquals(1500.0, local.paid("s1"), 0.001)
        assertEquals("دفع زيادة 500 — الحساب بيقولها بالسالب", -500.0, local.left("s1"), 0.001)
    }

    /**
     * «مصروف اليوم»: مصروف دفعة الاستور بيتحسب في **يوم الدفعة**. اللي اتسجل 31/12
     * الساعة 23:50 في 31/12، واللي اتسجل 1/1 الساعة 00:10 في 1/1 — ومفيش واحد منهم
     * بيبان في اليوم التاني.
     */
    @Test
    fun todaysStoreExpenseStaysOnTheDayItWasPaidAcrossTheBoundary() {
        val r = MemRepo().apply {
            expenses.add(Expense("ex1", "خامات ومستلزمات", 2000.0, at(newYearsEve, 23, 50)))
            expenses.add(Expense("ex2", "خامات ومستلزمات", 3000.0, at(newYear, 0, 10)))
        }
        val money = Money(r)

        assertEquals(
            "مصروف 31/12 = 2000 ج.م بس",
            200_000L,
            money.collectedOn(newYearsEve).expenses
        )
        assertEquals(
            "مصروف 1/1 = 3000 ج.م بس",
            300_000L,
            money.collectedOn(newYear).expenses
        )
    }

    // ------------------------------------------------ عمر الدين

    /**
     * عمر الدين بيتحسب **بالأيام** عبر الحد: آخر حركة 31/12 → 1/1 = يوم واحد، و7/1 = 7
     * أيام. العدّاد مابيتصفّرش ومابيقفزش لما السنة تتقلب.
     */
    @Test
    fun theDebtAgeCountsDaysStraightThroughTheYearBoundary() {
        val r = repo("p1")
        r.visit("v1", "p1", at(newYearsEve, 23, 59), 400.0)
        val money = Money(r)

        assertEquals("الرصيد = 400 ج.م", 40_000L, money.debt("p1", newYear))
        assertEquals("31/12 لسه النهاردة: صفر أيام", 0L, money.overdueDays("p1", newYearsEve))
        assertEquals("1/1 = يوم واحد متأخر", 1L, money.overdueDays("p1", newYear))
        assertEquals("7/1 = 7 أيام", 7L, money.overdueDays("p1", LocalDate.of(2027, 1, 7)))
        assertEquals("14/2 = 45 يوم", 45L, money.overdueDays("p1", LocalDate.of(2027, 2, 14)))
    }

    /**
     * علامات التذكير 7 / 15 / 30 (وبعدها كل 15) على نفس المريض عبر الحد:
     * 1/1 (يوم) = مفيش تذكير، 7/1 = 7، 15/1 = 15، 30/1 = 30، 14/2 = 45.
     */
    @Test
    fun theDebtReminderMarksFallOnTheRightDaysAfterTheYearTurns() {
        val r = repo("p1")
        r.visit("v1", "p1", at(newYearsEve, 23, 59), 400.0)
        val money = Money(r)

        fun markOn(day: LocalDate): Long = Reminders.debtMark(money.overdueDays("p1", day))

        assertEquals("1/1 — لسه بدري", 0L, markOn(newYear))
        assertEquals("7/1 — أول علامة", 7L, markOn(LocalDate.of(2027, 1, 7)))
        assertEquals("15/1 — التانية", 15L, markOn(LocalDate.of(2027, 1, 15)))
        assertEquals("30/1 — التالتة", 30L, markOn(LocalDate.of(2027, 1, 30)))
        assertEquals("14/2 — كل 15 يوم بعد الـ30", 45L, markOn(LocalDate.of(2027, 2, 14)))
    }

    /**
     * حارس «7 أيام» في شاشة المديونيات: على 1/1، مريض آخر حركة عنده 25/12 بقى متأخر
     * 7 أيام → بيظهر. واللي حركته 26/12 متأخر 6 → لسه مابيظهرش.
     */
    @Test
    fun theOverdueListCrossesTheYearBoundaryWithTheClinicThreshold() {
        val r = repo("old", "new")
        r.visit("v-old", "old", at(LocalDate.of(2026, 12, 25), 12), 400.0)
        r.visit("v-new", "new", at(LocalDate.of(2026, 12, 26), 12), 400.0)
        val money = Money(r)

        assertEquals("حد العيادة الافتراضي 7 أيام", 7L, money.overdueThreshold())

        val rows = money.overdueRows(newYear)
        assertEquals("مريض واحد بس عدّى الحد", 1, rows.size)
        assertEquals("واللي عدّى هو اللي حركته 25/12", "old", rows.single().patient.id)
        assertEquals(7L, rows.single().overdueDays)
    }

    /**
     * المريض اللي في متابعة **مش مديون** (قاعدة 21/12) — والقاعدة دي مابتنكسرش عند رأس
     * السنة: متابعة مفتوحة ميعادها 1/1 بتفضل مفتوحة في 1/1، فالرصيد بيبان في «مديونيات
     * المتابعات» مش في الدين.
     */
    @Test
    fun aPatientStillInFollowUpOnNewYearsDayIsNotDebt() {
        val r = repo("p1")
        r.visit("v1", "p1", at(newYearsEve, 12), 400.0)
        r.followUps.add(
            FollowUp(
                id = "f1",
                patientId = "p1",
                patientName = "مريض p1",
                due = newYear,
                everyDays = 7,
            )
        )
        val money = Money(r)

        assertEquals("الرصيد موجود", 40_000L, money.balance("p1"))
        assertEquals("بس مش دين — لسه بيتابع", 0L, money.debt("p1", newYear))
        assertTrue("ومتابعة مفتوحة عبر الحد", money.openFollowUp("p1", newYear))
        assertEquals("وبيتحسب في مديونيات المتابعات", 40_000L, money.debtInFollowUp(newYear))
        assertTrue("ومش في قايمة المتأخرين", money.overdueRows(newYear).none { it.patient.id == "p1" })
    }

    /** المريض اللي متابعته اتقفلت 31/12 بقى مديون 1/1 — من يوم القفل مش من يوم الزيارة. */
    @Test
    fun aFollowUpClosedOnNewYearsEveMakesTheBalanceDebtOnNewYearsDay() {
        val r = repo("p1")
        r.visit("v1", "p1", at(LocalDate.of(2026, 12, 10), 12), 400.0)
        r.followUps.add(
            FollowUp(
                id = "f1",
                patientId = "p1",
                patientName = "مريض p1",
                due = newYearsEve,
                done = true,
                closedAt = at(newYearsEve, 23, 30).toString(),
            )
        )
        val money = Money(r)

        assertEquals("بقى دين", 40_000L, money.debt("p1", newYear))
        assertEquals("والعدّاد من يوم القفل: 31/12 → 1/1 = يوم", 1L, money.overdueDays("p1", newYear))
        assertFalse("مش في متابعة خلاص", money.openFollowUp("p1", newYear))
    }
}

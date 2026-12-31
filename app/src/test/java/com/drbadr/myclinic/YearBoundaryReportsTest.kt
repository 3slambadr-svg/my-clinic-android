package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.PeriodNumbers
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Reminders
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

/**
 * حدود السنة على **التقارير**: شهر ديسمبر مقابل شهر يناير، تقرير السنة اللي خلصت،
 * والشهور القديمة اللي بيتنقل لها بالخانة (3/2026).
 *
 * اللي بيتقاس هو الأرقام نفسها من `Money` على مستودع في الذاكرة: اليوم اللي الحركة
 * بتتحسب فيه، والفترة اللي بتلمّها. الحركة اللي 31/12 الساعة 23:59 مابتدخلش يناير،
 * واللي 1/1 الساعة 00:01 مابتدخلش ديسمبر — ومفيش حركة بتتحسب في الاتنين.
 */
class YearBoundaryReportsTest {

    private class MemRepo : ClinicRepo {
        val patients = mutableListOf<Patient>()
        val visits = mutableListOf<Visit>()
        val payments = mutableListOf<Payment>()
        val discounts = mutableListOf<Discount>()
        val followUps = mutableListOf<FollowUp>()
        val expenses = mutableListOf<Expense>()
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

    private fun MemRepo.visit(id: String, pid: String, whenAt: Instant, gross: Double) =
        apply { addVisit(Visit(id, pid, whenAt, listOf(VisitLine("s1", "حشو", gross)))) }

    private fun MemRepo.pay(id: String, pid: String, amount: Double, whenAt: Instant) =
        apply { addPayment(Payment(id, pid, amount, PayMethod.CASH, whenAt, "د. محمود", "")) }

    /**
     * عيادة بتشتغل لآخر ليلة السنة: زيارة ودفعة 500 الساعة 23:59 يوم 31/12، ومصروف 100
     * الساعة 00:01 يوم 1/1، وزيارة ودفعة 700 الساعة 00:20 يوم 1/1.
     */
    private fun clinicAcrossNewYear(): MemRepo = repo("p1", "p2").apply {
        visit("v-dec", "p1", at(newYearsEve, 23, 59), 500.0)
        pay("pay-dec", "p1", 500.0, at(newYearsEve, 23, 59))
        expenses.add(Expense("ex-jan", "خامات", 100.0, at(newYear, 0, 1)))
        visit("v-jan", "p2", at(newYear, 0, 20), 700.0)
        pay("pay-jan", "p2", 700.0, at(newYear, 0, 20))
    }

    /**
     * تقرير الشهر: ديسمبر فيه 31/12 بس، ويناير فيه 1/1 بس. الحركة اللي قبل نص الليل
     * مابتدخلش الشهر الجديد، واللي بعده مابتدخلش الشهر اللي خلص.
     */
    @Test
    fun decemberAndJanuaryDoNotShareTheNightBetweenThem() {
        val money = Money(clinicAcrossNewYear())

        val dec = money.periodTotals(LocalDate.of(2026, 12, 1), newYearsEve)
        assertEquals("قيمة خدمات ديسمبر = 500 ج.م", 50_000L, dec.charged)
        assertEquals("محصّل ديسمبر = 500 ج.م", 50_000L, dec.collected)
        assertEquals("مفيش مصروفات في ديسمبر", 0L, dec.expenses)
        assertEquals("دفعة واحدة", 1, dec.payments)

        val jan = money.periodTotals(newYear, LocalDate.of(2027, 1, 31))
        assertEquals("قيمة خدمات يناير = 700 ج.م", 70_000L, jan.charged)
        assertEquals("محصّل يناير = 700 ج.م", 70_000L, jan.collected)
        assertEquals("ومصروف يناير = 100 ج.م", 10_000L, jan.expenses)
        assertEquals("دفعة واحدة", 1, jan.payments)
    }

    /**
     * تقرير السنة: 2026 بيمسك 31/12، و2027 مابيمسكوش. ومجموع الاتنين = مجموع الحركتين
     * بالظبط — مفيش حركة ضاعت في الحد ولا اتعدّت مرتين.
     */
    @Test
    fun theTwentyTwentySixReportEndsOnNewYearsEveAndTwentyTwentySevenStartsFresh() {
        val money = Money(clinicAcrossNewYear())

        val y2026 = money.periodTotals(LocalDate.of(2026, 1, 1), newYearsEve)
        assertEquals("خدمات 2026 = 500", 50_000L, y2026.charged)
        assertEquals("محصّل 2026 = 500", 50_000L, y2026.collected)
        assertEquals("مصروف 2026 = صفر", 0L, y2026.expenses)

        val y2027 = money.periodTotals(newYear, LocalDate.of(2027, 12, 31))
        assertEquals("خدمات 2027 = 700", 70_000L, y2027.charged)
        assertEquals("محصّل 2027 = 700", 70_000L, y2027.collected)
        assertEquals("مصروف 2027 = 100", 10_000L, y2027.expenses)

        assertEquals(
            "مجموع السنتين = مجموع الحركتين، مفيش حاجة ضاعت",
            120_000L,
            y2026.collected + y2027.collected
        )
    }

    /**
     * تقرير الشهر اللي بيتفتح أول يوم في السنة: «الشهر اللي خلص» = ديسمبر 2026.
     * الحساب اللي في `ReminderWorker` بياخد `monthStart(today − 1 يوم)` — وده اللي
     * بيتقاس هنا: أول يوم في 2027 بيفتح على 1/12/2026، مش على 1/1/2027.
     */
    @Test
    fun theMonthReportOpenedOnNewYearsDayCoversDecember() {
        val money = Money(clinicAcrossNewYear())

        val lastDay = newYear.minusDays(1)
        assertEquals("آخر يوم في السنة اللي خلصت", newYearsEve, lastDay)

        val from = money.monthStart(lastDay)
        assertEquals("أول الشهر = 1/12/2026", LocalDate.of(2026, 12, 1), from)
        assertEquals("وآخر الشهر = 31/12/2026", newYearsEve, YearMonth.from(from).atEndOfMonth())

        val month = money.periodTotals(from, lastDay)
        assertEquals("تقرير الشهر عن ديسمبر: محصّل 500", 50_000L, month.collected)
        assertEquals("ومصروفاته صفر", 0L, month.expenses)

        assertEquals(
            "و«النهاردة» بيفتح على يناير",
            LocalDate.of(2027, 1, 1),
            money.monthStart(newYear)
        )
    }

    /**
     * جدول الشهور (آخر 10 شهور) بيعبر الحد صح: آخرهم الشهر الحالي، واللي قبله ديسمبر
     * 2026، وكل شهر بأرقامه. مفيش شهر بيتكرر ولا شهر بيختفي عند الحد.
     */
    @Test
    fun theMonthTableStepsFromDecemberIntoJanuaryWithEachMonthsOwnNumbers() {
        val money = Money(clinicAcrossNewYear())

        val rows = money.monthSeries(count = 3, today = newYear)
        assertEquals(3, rows.size)
        assertEquals(
            "الترتيب: نوفمبر، ديسمبر، يناير",
            listOf(YearMonth.of(2026, 11), YearMonth.of(2026, 12), YearMonth.of(2027, 1)),
            rows.map { it.month }
        )
        assertEquals("ديسمبر: محصّل 500", 50_000L, rows[1].collected)
        assertEquals("ديسمبر: مصروفات صفر", 0L, rows[1].expenses)
        assertEquals("يناير: محصّل 700", 70_000L, rows[2].collected)
        assertEquals("يناير: مصروفات 100", 10_000L, rows[2].expenses)
        assertEquals("نوفمبر: فاضي", 0L, rows[0].collected)
    }

    /**
     * **اختيار شهر قديم (3/2026)**: الفترة بتترسم على الشهر اللي اتختار بالظبط —
     * من 1/3 لـ 31/3 — وأرقامه هي أرقامه، مش أرقام الشهر الحالي ولا صفر.
     */
    @Test
    fun anOldMonthLikeMarchTwentyTwentySixKeepsItsOwnNumbers() {
        val r = repo("p1").apply {
            visit("v-mar", "p1", at(LocalDate.of(2026, 3, 15), 13), 300.0)
            pay("pay-mar", "p1", 300.0, at(LocalDate.of(2026, 3, 15), 13))
            expenses.add(Expense("ex-mar", "إيجار", 1000.0, at(LocalDate.of(2026, 3, 2), 10)))
        }
        val money = Money(r)

        val march = YearMonth.of(2026, 3)
        val t = money.periodTotals(march.atDay(1), march.atEndOfMonth())
        assertEquals("خدمات مارس = 300", 30_000L, t.charged)
        assertEquals("محصّل مارس = 300", 30_000L, t.collected)
        assertEquals("مصروف مارس = 1000", 100_000L, t.expenses)
        assertEquals("الصافي = 300 − 1000", -70_000L, t.netCash)

        val row = money.monthSeries(count = 12, today = newYear).firstOrNull { it.month == march }
        assertTrue("مارس 2026 لازم يكون في جدول الـ12 شهر", row != null)
        assertEquals("ونفس أرقامه في الجدول", 30_000L, row!!.collected)
        assertEquals(100_000L, row.expenses)
        assertEquals("والربح بالسالب مسموح", -70_000L, row.profit)

        val january = money.periodTotals(newYear, LocalDate.of(2027, 1, 31))
        assertEquals("ويناير فاضي — مارس مابيسرّبش عليه", 0L, january.collected)
        assertEquals(0L, january.expenses)
    }

    /**
     * إشعار **تقرير السنة**: بينطق أول يوم في السنة بس، وبيحكي عن السنة اللي خلصت
     * (1/1/2026 → 31/12/2026) — مش عن الشهر الجديد ولا عن نص سنة.
     */
    @Test
    fun theYearReportRingsOnlyWhenTheYearTurnsAndCoversTheClosedYear() {
        val closedYear = PeriodNumbers(
            from = LocalDate.of(2026, 1, 1),
            to = newYearsEve,
            collected = Fmt.money(500.0),
            spent = Fmt.money(100.0),
            net = "400 ج.م"
        )
        val atNine = newYear.atTime(21, 0).atZone(zone)

        val onNewYear = Reminders.evening(
            now = atNine,
            supplies = emptyList(),
            overdue = emptyList(),
            accountsAllowed = true,
            week = null,
            month = null,
            year = closedYear
        )
        val yearReport = onNewYear.filter { it.title == "تقرير السنة" }
        assertEquals("إشعار واحد للسنة", 1, yearReport.size)
        val body = yearReport.single().body
        assertTrue(
            "الإشعار بيقول الفترة كلها: من " + Fmt.date(LocalDate.of(2026, 1, 1)) + " لـ " + Fmt.date(newYearsEve),
            body.contains(Fmt.date(LocalDate.of(2026, 1, 1))) && body.contains(Fmt.date(newYearsEve))
        )
        assertEquals("والمفتاح سنة اللي خلصت", "year-2026", yearReport.single().key)

        val onNewYearsEve = Reminders.evening(
            now = newYearsEve.atTime(21, 0).atZone(zone),
            supplies = emptyList(),
            overdue = emptyList(),
            accountsAllowed = true,
            week = null,
            month = null,
            year = closedYear
        )
        assertTrue(
            "31/12 مفيش تقرير سنة — السنة لسه ماخلصتش",
            onNewYearsEve.none { it.title == "تقرير السنة" }
        )
    }
}

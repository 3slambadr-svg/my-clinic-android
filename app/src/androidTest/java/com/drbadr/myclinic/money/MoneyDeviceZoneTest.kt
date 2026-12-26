package com.drbadr.myclinic.money

import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/**
 * الفلوس على الجهاز نفسه — نفس قواعد `MoneyRulesTest` اللي بتشتغل على الـJVM في الـCI،
 * بس هنا على أندرويد حقيقي، لأن اللي بيفرق فعلاً بين الجهاز والـJVM هو **التوقيت**:
 * `Money` بيحوّل الـInstant لتاريخ محلي بـ`ZoneId.systemDefault()`، وده اللي بيحدد
 * دفعة الساعة ١٢:١٠ بالليل بتتحسب في أنهي يوم، والعدّاد بيبدأ من أنهي تاريخ.
 *
 * مفيش هنا أي واجهة: دي أرقام، مش لمس. مسارات الشاشات مكانها فحوص اللمس.
 *
 * من غير @RunWith: AndroidJUnitRunner (المعلن في build.gradle) بيشغّل JUnit4 العادي،
 * فالملف محتاج junit وبس — مش محتاج androidx.test.ext عشان يتربط.
 *
 * **الاسم:** كان `MoneyOnDeviceTest` وده كان بيوعد بأكتر من اللي بيعمله. اللي بيثبته
 * هنا إن `Money` بيحسب بالمنطقة الزمنية بتاعة الجهاز — مفيش ولا شاشة بتتلمس، ومفيش
 * رقم بيتقرا من شاشة. اللي بيقرا الأرقام من الشاشة بعد الحفظ هو الفحص P22 (دفعة
 * استور) وP23 (مصروف) في `gate/probe_se.py` على نفس الأجهزة.
 */
class MoneyDeviceZoneTest {

    private class MemRepo : ClinicRepo {
        val patients = mutableListOf<Patient>()
        val visits = mutableListOf<Visit>()
        val payments = mutableListOf<Payment>()

        override fun patients(): List<Patient> = patients.toList()
        override fun patient(id: String): Patient? = patients.firstOrNull { it.id == id }
        override fun bookingsOn(date: LocalDate) = emptyList<com.drbadr.myclinic.core.Booking>()
        override fun followUps() = emptyList<com.drbadr.myclinic.core.FollowUp>()
        override fun visitsOf(patientId: String) = visits.filter { it.patientId == patientId }
        override fun paymentsOf(patientId: String) = payments.filter { it.patientId == patientId }
        override fun services() = emptyList<com.drbadr.myclinic.core.Service>()
        override fun expenses() = emptyList<com.drbadr.myclinic.core.Expense>()
        override fun supplies() = emptyList<com.drbadr.myclinic.core.Supply>()
        override fun prescriptions() = emptyList<com.drbadr.myclinic.core.Prescription>()
        override fun balance(patientId: String): Double =
            visits.filter { it.patientId == patientId }.sumOf { it.total } -
                payments.filter { it.patientId == patientId }.sumOf { it.amount }
        override fun addPatient(p: Patient): Patient { patients.add(p); return p }
        override fun addBooking(b: com.drbadr.myclinic.core.Booking) {}
        override fun addPayment(p: Payment): com.drbadr.myclinic.core.WriteReceipt {
            payments.add(p)
            return com.drbadr.myclinic.core.WriteReceipt("payments", p.id, com.drbadr.myclinic.core.WriteState.ACKED)
        }
        override fun addVisit(v: Visit) { visits.add(v) }
        override fun deletePatient(id: String) {
            patients.removeAll { it.id == id }
            visits.removeAll { it.patientId == id }
            payments.removeAll { it.patientId == id }
        }
    }

    private val zone: ZoneId get() = ZoneId.systemDefault()
    private fun local(d: Int, hour: Int, min: Int) =
        LocalDate.of(2026, 12, d).atTime(hour, min).atZone(zone).toInstant()

    private fun repo() = MemRepo().apply { addPatient(Patient("p1", "مريض تجريبي")) }

    /** دفعة ١٢:١٠ بعد نص الليل بتتحسب في يومها المحلي، والزيارة ١١:٥٠ ليلًا في اليوم اللي قبله. */
    @Test
    fun aPaymentJustAfterMidnightBelongsToItsOwnLocalDay() {
        val r = repo()
        r.addVisit(Visit("v1", "p1", local(20, 23, 50), listOf(VisitLine("s1", "حشو", 400.0))))
        r.addPayment(Payment("pay1", "p1", 400.0, PayMethod.CASH, local(21, 0, 10), "د. محمود"))
        val m = Money(r)

        assertEquals("الزيارة في يوم 20", 40000L, m.collectedOn(LocalDate.of(2026, 12, 20)).charged)
        assertEquals("مفيش تحصيل في يوم 20", 0L, m.collectedOn(LocalDate.of(2026, 12, 20)).collected)
        assertEquals("التحصيل في يوم 21", 40000L, m.collectedOn(LocalDate.of(2026, 12, 21)).collected)
        assertEquals("زيارة 21 صفر", 0L, m.collectedOn(LocalDate.of(2026, 12, 21)).charged)
    }

    /** العدّاد بيتقاس بتواريخ محلية: زيارة ١١:٥٥ ليلًا امبارح = يوم واحد، مش صفر ولا اتنين. */
    @Test
    fun theOverdueCounterUsesLocalDates() {
        val r = repo()
        val today = LocalDate.of(2026, 12, 21)
        r.addVisit(Visit("v1", "p1", local(20, 23, 55), listOf(VisitLine("s1", "حشو", 400.0))))
        assertEquals(1L, Money(r).overdueDays("p1", today))
        assertEquals(0L, Money(r).overdueDays("p1", LocalDate.of(2026, 12, 20)))
    }

    /** الرصيد بالقروش على الجهاز كمان: 0.1 + 0.2 = 0.30 بالظبط، مش 0.30000000000000004. */
    @Test
    fun smallPaymentsAddUpToTheExactPiasterOnDevice() {
        val r = repo()
        r.addVisit(Visit("v1", "p1", local(1, 12, 0), listOf(VisitLine("s1", "حشو", 100.0))))
        r.addPayment(Payment("a", "p1", 0.1, PayMethod.CASH, local(2, 12, 0), "x"))
        r.addPayment(Payment("b", "p1", 0.2, PayMethod.CASH, local(2, 12, 1), "x"))
        val m = Money(r)
        assertEquals(30L, m.paid("p1"))
        assertEquals("0.30 ج.م", m.text(m.paid("p1")))
        assertEquals(9970L, m.balance("p1"))
        assertTrue("الرصيد مش كسر عشري", m.balance("p1") is Long)
    }

    /** «عليه / له / مسدد» — ممنوع سالب على الشاشة، على أي إصدار أندرويد. */
    @Test
    fun owedTextNeverShowsAMinus() {
        val m = Money(repo())
        assertEquals("عليه 300 ج.م", m.owed(30000L))
        assertEquals("له 300 ج.م", m.owed(-30000L))
        assertEquals("مسدد", m.owed(0L))
        assertTrue(m.owed(-30000L).none { it == '-' || it == '−' })
    }

    /** التاريخ والفلوس بالشكل اللي الدكتور بيقراه: أرقام إنجليزية، 12 ساعة، من غير كسور صفر. */
    @Test
    fun moneyAndDateTextKeepTheClinicShape() {
        val m = Money(repo())
        assertEquals("1,250 ج.م", m.text(125000L))
        assertEquals("49.50 ج.م", m.text(4950L))
        assertEquals("16/12/2026", Fmt.date(LocalDate.of(2026, 12, 16)))
        assertTrue("12 ساعة بص/م", Fmt.time(local(16, 15, 5)).contains("م"))
    }
}

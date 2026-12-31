package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.ui.reports.monthLabel
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/**
 * نافذة الشهور في التقارير بتتحرك بالشهر اللي بيتطلب، والسنة بتتغيّر لوحدها.
 *
 * السبب: الشاشة كانت بتستدعي `monthSeries()` بالافتراضي (النهاردة) ومكانش فيه أي تنقّل،
 * فأول ما جهاز الدكتور يبقى ٢٠٢٧ كانت النافذة هتتحرك لوحدها ومكانش فيه طريق يرجّع لشهر
 * في ٢٠٢٦ (طلب الدكتور ٣١/١٢ ١١:٣٦ م). التست بينادي الدالة الحقيقية مش نسخة من الحساب.
 */
class MonthWindowTest {

    private class EmptyRepo : ClinicRepo {
        override fun patients(): List<Patient> = emptyList()
        override fun patient(id: String): Patient? = null
        override fun bookingsOn(date: LocalDate): List<Booking> = emptyList()
        override fun followUps(): List<FollowUp> = emptyList()
        override fun visitsOf(patientId: String): List<Visit> = emptyList()
        override fun paymentsOf(patientId: String): List<Payment> = emptyList()
        override fun services(): List<Service> = emptyList()
        override fun expenses(): List<Expense> = emptyList()
        override fun supplies(): List<Supply> = emptyList()
        override fun prescriptions(): List<Prescription> = emptyList()
        override fun balance(patientId: String): Double = 0.0
        override fun addPatient(p: Patient): Patient = p
        override fun addBooking(b: Booking) {}
        override fun addPayment(p: Payment): WriteReceipt = WriteReceipt("payments", p.id, WriteState.ACKED)
        override fun addVisit(v: Visit) {}
        override fun deletePatient(id: String) {}
    }

    private fun window(end: YearMonth) =
        Money(EmptyRepo()).monthSeries(today = end.atDay(1))

    @Test
    fun the_window_ends_at_the_month_that_was_asked_for() {
        val w = window(YearMonth.of(2026, 3))
        assertEquals(10, w.size)
        assertEquals(YearMonth.of(2025, 6), w.first().month)
        assertEquals(YearMonth.of(2026, 3), w.last().month)
        assertEquals("3/2026", monthLabel(w.last().month))
    }

    @Test
    fun the_window_crosses_the_new_year() {
        val w = window(YearMonth.of(2027, 1))
        assertEquals(YearMonth.of(2026, 4), w.first().month)
        assertEquals(YearMonth.of(2027, 1), w.last().month)
        assertEquals("4/2026", monthLabel(w.first().month))
        assertEquals("1/2027", monthLabel(w.last().month))
    }

    @Test
    fun the_default_is_the_current_month_on_the_device() {
        val today = LocalDate.now()
        assertEquals(YearMonth.from(today), Money(EmptyRepo()).monthSeries().last().month)
    }
}

package com.drbadr.myclinic

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.HomeScreen
import com.drbadr.myclinic.ui.MyClinicTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

/**
 * «لم يحضر» على ميعاد لسه ما جاءش.
 *
 * الصفحة بترفض تسجّل غياب قبل يوم الميعاد وبتقول الميعاد امتى (`app.js:5046-5056`)، والتطبيق
 * كان بينقل الميعاد لبكره — يعني بيقدّمه. الفحص ده مكتوب عشان الفحص اللي جنبه كان بيعدّي من
 * غير ما يدوس: كارت المتابعات تحت الشاشة، والضغطة كانت بتقع بره الشاشة، فالفحص كان بيقيس
 * «مفيش حاجة حصلت» ويسميها نجاح. كل ضغطة هنا بتتزحلق للعنصر الأول.
 */
class FollowUpMissedProbeTest {

    @get:Rule
    val rule = createComposeRule()

    private val today: LocalDate = LocalDate.now()

    @Test
    fun aFutureFollowUpIsNotDraggedEarlierByMissed() {
        val repo = ProbeRepo()
        repo.addPatient(Patient("p1", "هدى", "01000000004"))
        val due = today.plusDays(5)
        repo.addFollowUp(FollowUp("fu1", "p1", "هدى", due, note = "", everyDays = 7))
        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready("uid-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn("uid-doctor")
        rule.setContent { MyClinicTheme(dark = false) { HomeScreen(state) } }
        rule.waitForIdle()

        rule.onNodeWithText("لم يحضر").performScrollTo().performClick()
        rule.waitForIdle()

        val after = repo.followUps().first { it.id == "fu1" }
        assertEquals("الميعاد مايتحركش قبل يومه (app.js:5093)", due, after.due)
        assertEquals("والغياب مايتسجلش قبل يوم الميعاد", 0, after.missedCount)
        rule.onNodeWithText("الغياب بيتسجل يوم الميعاد", substring = true).assertIsDisplayed()
    }
}

private class ProbeRepo : ClinicRepo {
    private val patientList = mutableListOf<Patient>()
    private val bookingList = mutableListOf<Booking>()
    private val visitList = mutableListOf<Visit>()
    private val paymentList = mutableListOf<Payment>()
    private val followUpList = mutableListOf<FollowUp>()

    override fun patients(): List<Patient> = patientList.toList()
    override fun patient(id: String): Patient? = patientList.firstOrNull { it.id == id }
    override fun bookingsOn(date: LocalDate): List<Booking> = bookingList.filter { it.date == date }
    override fun bookings(): List<Booking> = bookingList.toList()
    override fun followUps(): List<FollowUp> = followUpList.toList()
    override fun visitsOf(patientId: String): List<Visit> = visitList.filter { it.patientId == patientId }
    override fun paymentsOf(patientId: String): List<Payment> = paymentList.filter { it.patientId == patientId }
    override fun services(): List<Service> = emptyList()
    override fun expenses(): List<Expense> = emptyList()
    override fun supplies(): List<Supply> = emptyList()
    override fun prescriptions(): List<Prescription> = emptyList()

    override fun addPatient(p: Patient): Patient {
        patientList.removeAll { it.id == p.id }
        patientList.add(p)
        return p
    }

    override fun addBooking(b: Booking) {
        bookingList.removeAll { it.id == b.id }
        bookingList.add(b)
    }

    override fun addVisit(v: Visit) {
        visitList.removeAll { it.id == v.id }
        visitList.add(v)
    }

    override fun addPayment(p: Payment): WriteReceipt {
        paymentList.removeAll { it.id == p.id }
        paymentList.add(p)
        return WriteReceipt("payments", p.id, WriteState.ACKED)
    }

    override fun addFollowUp(f: FollowUp): WriteReceipt {
        followUpList.removeAll { it.id == f.id }
        followUpList.add(f)
        return WriteReceipt("followups", f.id, WriteState.ACKED)
    }

    override fun setBookingStatus(id: String, status: String, cancelKind: String): WriteReceipt {
        val idx = bookingList.indexOfFirst { it.id == id }
        if (idx < 0) return WriteReceipt("bookings", id, WriteState.FAILED)
        bookingList[idx] = bookingList[idx].copy(status = status, cancelKind = cancelKind)
        return WriteReceipt("bookings", id, WriteState.ACKED)
    }

    /** The plain arithmetic the web page uses: visits − payments − account discounts. */
    override fun balance(patientId: String): Double {
        val charges = visitList.filter { it.patientId == patientId }.sumOf { it.priceOverride ?: it.total }
        val paid = paymentList.filter { it.patientId == patientId }.sumOf { it.amount }
        val disc = discountsOf(patientId).sumOf { it.amount }
        return Math.round((charges - paid - disc) * 100.0) / 100.0
    }

    override fun deletePatient(id: String) {
        patientList.removeAll { it.id == id }
        bookingList.removeAll { it.patientId == id }
        visitList.removeAll { it.patientId == id }
        paymentList.removeAll { it.patientId == id }
        followUpList.removeAll { it.patientId == id }
    }
}

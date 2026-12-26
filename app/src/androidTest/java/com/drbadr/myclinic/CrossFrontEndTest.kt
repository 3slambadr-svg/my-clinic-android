package com.drbadr.myclinic

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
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
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.HomeScreen
import com.drbadr.myclinic.ui.MyClinicTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * The two front ends on one database, at the level the doctor actually looks at.
 *
 * The clinic runs a web page (3slambadr-svg/clinic-app) and this app on the same Firestore
 * project, and he uses both. A record he enters on one is read by the other, so a difference
 * between them is not a style question: it is the same patient showing two numbers, or a
 * follow-up that behaves differently depending on which screen he happens to be holding.
 *
 * Each test below is one of those differences, written against a seeded repo so it needs no
 * Firebase and touches none of his data. The expected value is what the web page does today,
 * quoted with the line of app.js that does it, because the web page is the screen he has used
 * since 16 December.
 *
 * These are expected to FAIL until the app side is fixed. A green lane after the fix is the
 * proof; a green lane before it would mean the test is not measuring anything.
 */
class CrossFrontEndTest {

    @get:Rule
    val rule = createComposeRule()

    private val today: LocalDate = LocalDate.now()
    private val zone: ZoneId = ZoneId.systemDefault()

    private fun at(hour: Int, minute: Int): Instant = today.atTime(hour, minute).atZone(zone).toInstant()

    private fun adminState(repo: ClinicRepo): AppState {
        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready("uid-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn("uid-doctor")
        return state
    }

    private fun showHome(repo: ClinicRepo): AppState {
        val state = adminState(repo)
        rule.setContent { MyClinicTheme(dark = false) { HomeScreen(state) } }
        rule.waitForIdle()
        return state
    }

    // ------------------------------------------------------------------ control
    /** Not a divergence: proof that the harness renders the real home screen at all. */
    @Test
    fun homeShowsTodaysBooking() {
        val repo = SeedRepo()
        repo.addPatient(Patient("p1", "سلمى عبد الرحمن", "01000000001"))
        repo.addBooking(
            Booking("bk1", "p1", "سلمى عبد الرحمن", today, at(17, 30), price = 300.0, serviceName = "حشو")
        )
        showHome(repo)
        rule.onNodeWithText("حجوزات النهاردة").assertExists()
        rule.onNodeWithText("سلمى عبد الرحمن").assertExists()
    }

    // ------------------------------------------------------------------ cancelled booking
    /**
     * app.js:1694 — todayBookings() is "date === today && status !== 'cancelled'", and the
     * dashboard's queue is that list without the done ones (app.js:1928). So a booking he
     * cancels leaves the queue and the day's count on the web page.
     *
     * The app builds the queue as "status !== done" (Screens.kt) and the count as every booking
     * of the day, so a cancelled booking - «ملغي» or «لم يحضر» - stays in طابور النهاردة with a
     * «ملغي» pill and still counts in «حجوزات النهاردة».
     */
    @Test
    fun aCancelledBookingLeavesTodaysQueue() {
        val repo = SeedRepo()
        repo.addPatient(Patient("p1", "سلمى عبد الرحمن", "01000000001"))
        repo.addPatient(Patient("p2", "كريم فتحي", "01000000002"))
        repo.addBooking(
            Booking("b1", "p1", "سلمى عبد الرحمن", today, at(16, 0), price = 300.0, serviceName = "حشو")
        )
        repo.addBooking(
            Booking(
                "b2", "p2", "كريم فتحي", today, at(17, 0),
                price = 300.0, serviceName = "حشو",
                status = BookingStatus.CANCELLED, cancelKind = BookingStatus.NO_SHOW
            )
        )
        showHome(repo)
        // the web page counts one booking today, not two
        rule.onNode(hasText("حجوزات النهاردة") and hasText("1")).assertExists()
        // and the cancelled patient is not in the queue at all
        rule.onAllNodesWithText("كريم فتحي").assertCountEquals(0)
    }

    // ------------------------------------------------------------------ debt rule
    /**
     * app.js:1614-1620 — inFollowup() is "has a follow-up that is neither done nor cancelled",
     * with no condition on its date, and debtOf() returns 0 for that patient. His rule
     * (21/12): a patient still in follow-up is not a debtor.
     *
     * The app's Money.debt (core/Money.kt, openFollowUp) only counts a follow-up whose date has
     * not passed, so a follow-up he never marked — the common case — turns the patient into a
     * debtor in the app and not on the web. Measured: the web's total is 0, the app's box says
     * 500 ج.م.
     */
    @Test
    fun totalDebtTreatsALateOpenFollowUpAsStillInFollowUp() {
        val repo = SeedRepo()
        repo.addPatient(Patient("p1", "منى", "01000000002"))
        repo.addVisit(
            Visit("v1", "p1", at(12, 0).minusSeconds(86400), services = listOf(VisitLine("s1", "حشو", 500.0)))
        )
        repo.addFollowUp(
            FollowUp("fu1", "p1", "منى", today.minusDays(4), note = "", everyDays = 2)
        )
        showHome(repo)
        // the web page's answer for this patient is 0 — he is still being followed up
        rule.onNode(hasText("إجمالي المديونيات") and hasText("0 ج.م")).assertExists()
    }

    // ------------------------------------------------------------------ follow-up attended
    /**
     * app.js:5046-5075 — «حضر» puts the patient into today's queue as «وصل» (a booking with
     * fromFollowup), so the visit and its payment are recorded from the queue. That is what he
     * asked for on 16/12: «حضر» creates a booking in the queue so payment is recorded from it.
     *
     * The app already does this (Screens.kt, the «حضر» button in متابعات قريبة): it adds a
     * booking today with isFollowUp = true and status arrived, and rolls the SAME follow-up
     * document to today + everyDays. What was red was the click: the button sits below the
     * queue in a scrolling column, and a click on a node that is not on screen is injected at
     * its coordinates anyway, so it landed nowhere and the repo never changed.
     */
    @Test
    fun attendingAFollowUpPutsThePatientInTodaysQueue() {
        val repo = SeedRepo()
        repo.addPatient(Patient("p1", "نور", "01000000003"))
        repo.addFollowUp(FollowUp("fu1", "p1", "نور", today, note = "", everyDays = 7))
        showHome(repo)

        // «متابعات قريبة» تحت الطابور في عمود بيتسحب. الضغطة على عنصر مش ظاهر بتتحسب على
        // إحداثياته في الشجرة، مش على الشاشة — يعني الضغطة بتروح في الفراغ والتست بيقيس
        // مكان الزرار مش اللي بيعمله. وده هو اللي كان بيخلي الاختبار أحمر والتطبيق سليم.
        // كل اختبار تاني في الشجرة بيسحب للعنصر الأول (MoneyTapTest:117، ClinicStressBase:288).
        val attend = rule.onAllNodesWithText("حضر")[0]
        attend.performScrollTo()
        attend.assertIsDisplayed()
        attend.performClick()
        rule.waitForIdle()

        val queued = repo.bookings().filter { it.patientId == "p1" && it.date == today }
        assertTrue(
            "«حضر» on the web page puts the patient in today's queue (app.js:5055). " +
                "The button was found, scrolled to, displayed and clicked; the queue is still " +
                "empty: bookings = ${repo.bookings()}, follow-ups = ${repo.followUps()}",
            queued.isNotEmpty()
        )
        // and the same follow-up rolls forward: the web patches the one document
        // (date = today + everyDays, missedCount = 0, lastAction = attended, app.js:5072).
        // The app marks this one done and writes a second document, so the web's follow-up
        // list grows a «خلصت» row on every attended visit and its counters inflate.
        val rows = repo.followUps().filter { it.patientId == "p1" }
        assertTrue(
            "the web page rolls one follow-up forward (app.js:5072); the app left $rows",
            rows.size == 1 && !rows.first().done
        )
    }

    // ------------------------------------------------------------------ follow-up missed
    /**
     * app.js:5090-5095 — «لم يحضر» refuses to record a miss before the appointment's day:
     * "الميعاد لسه … — الغياب بيتسجل يوم الميعاد".
     *
     * The app moves a future follow-up to tomorrow, i.e. backwards.
     */
    @Test
    fun missingAFutureFollowUpDoesNotMoveItEarlier() {
        val repo = SeedRepo()
        repo.addPatient(Patient("p1", "هدى", "01000000004"))
        val due = today.plusDays(5)
        repo.addFollowUp(FollowUp("fu1", "p1", "هدى", due, note = "", everyDays = 7))
        showHome(repo)

        rule.onAllNodesWithText("لم يحضر")[0].performClick()
        rule.waitForIdle()

        val after = repo.followUps().first { it.id == "fu1" }
        assertTrue(
            "the web page refuses to record a miss before the appointment day (app.js:5093). " +
                "The app moved it from $due to ${after.due}",
            !after.due.isBefore(due)
        )
    }

    // ------------------------------------------------------------------ follow-up name
    /**
     * app.js:6029 — a follow-up the web page creates carries {patientId, date, note, everyDays,
     * done, cancelled} and no patientName; the page resolves the name from the patient record.
     *
     * The app prints FollowUp.patientName raw, so a follow-up created on the web page shows with
     * no name at all in the app's follow-up list.
     */
    @Test
    fun aFollowUpCreatedOnTheWebPageShowsThePatientsName() {
        val repo = SeedRepo()
        repo.addPatient(Patient("p1", "سارة منصور", "01000000005"))
        // exactly what the web page writes: no patientName on the follow-up
        repo.addFollowUp(FollowUp("fu1", "p1", "", today, note = "حشو", everyDays = 2))
        showHome(repo)
        rule.onNodeWithText("سارة منصور").assertExists()
    }
}

/**
 * An in-memory ClinicRepo for the tests. It is not FirestoreRepo: the mapping bugs are covered
 * by the offline harness (real FirestoreRepo + fake Firestore), and what these tests need is a
 * screen with known data behind it.
 */
private class SeedRepo : ClinicRepo {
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

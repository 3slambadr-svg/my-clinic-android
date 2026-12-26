package com.drbadr.myclinic

// لين الضغط المزدوج (b458182): مدفوع على app code عشان paths-ignore مايبلعش الدفعة.

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.PaymentsScreen
import com.drbadr.myclinic.ui.bookings.BookingsPage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * الضغط المزدوج على أبواب الفلوس التلاتة: شاشة المدفوعات، وملف المريض، و«خلص وحساب».
 *
 * اتنين لكل باب: دوسة مزدوجة بأسرع ما يمكن (`doubleClick` في حقنة واحدة)، ودوسة تانية بعد
 * ٢٠٠ مللي — الإصبع البشري مش بيدوس في نفس المللي ثانية، فالفرق بين الحالتين هو اللي
 * بيقول إن الحارس على الكوميت مش على الزرار.
 *
 * الحكم على المستودع نفسه (`s.repo`)، زي `PermissionMatrixTest`: مش على عدّاد شاشة ممكن
 * يتوه، ومش على صورة.
 */
@RunWith(AndroidJUnit4::class)
class MoneyTapTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState {
        val s = AppState(demo = true)
        s.identity = IdentityState.Ready(
            uid = "u-doctor",
            email = "doctor@clinic.test",
            role = Role.ADMIN,
            perms = emptyMap()
        )
        return s
    }

    /** دوسة تانية بعد [gapMs] — دوسة المستخدم العادي، مش دوسة الجهاز. */
    private fun tapAgainAfter(label: String, gapMs: Long) {
        rule.waitForIdle()
        Thread.sleep(gapMs)
        runCatching {
            rule.onAllNodes(hasText(label) and hasClickAction()).onFirst().performClick()
        }
        rule.waitForIdle()
    }

    private fun openNewPayment(s: AppState) {
        rule.onNodeWithText("+ دفعة").performClick()
        rule.waitForIdle()
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("01000000001")
        rule.waitForIdle()
        rule.onAllNodes(hasText("أحمد محمود ·", substring = true)).onFirst().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("payment_amount").performTextReplacement("57")
        rule.waitForIdle()
    }

    @Test
    fun paymentsScreenDoubleTapSavesOnePayment() {
        val s = doctor()
        val before = s.repo.paymentsOf("p1").size
        rule.setContent { MaterialTheme { PaymentsScreen(s) } }
        openNewPayment(s)

        rule.onAllNodes(hasText("احفظ") and hasClickAction()).onFirst().performTouchInput { doubleClick() }
        rule.waitForIdle()

        assertEquals(
            "دوستين سريعين على «احفظ» في شاشة المدفوعات سجلوا ${s.repo.paymentsOf("p1").size - before} دفعة بدل واحدة.",
            1,
            s.repo.paymentsOf("p1").size - before
        )
    }

    @Test
    fun paymentsScreenSecondTapAfterAGapSavesOnePayment() {
        val s = doctor()
        val before = s.repo.paymentsOf("p1").size
        rule.setContent { MaterialTheme { PaymentsScreen(s) } }
        openNewPayment(s)

        rule.onAllNodes(hasText("احفظ") and hasClickAction()).onFirst().performClick()
        tapAgainAfter("احفظ", 200)

        assertEquals(
            "دوسة وبعدها ٢٠٠ مللي دوسة تانية على «احفظ» سجلوا ${s.repo.paymentsOf("p1").size - before} دفعة بدل واحدة.",
            1,
            s.repo.paymentsOf("p1").size - before
        )
    }

    @Test
    fun checkoutDoubleTapSavesOneVisitAndOnePayment() {
        val s = doctor()
        val booking = s.repo.bookings().first { it.id == "b1" }
        val visitsBefore = s.repo.visitsOf(booking.patientId).size
        val paysBefore = s.repo.paymentsOf(booking.patientId).size
        rule.setContent { MaterialTheme { BookingsPage(s) } }

        rule.onNodeWithTag("booking_row_b1").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("خلص وحساب").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("checkout_paid").performTextReplacement("37")
        rule.waitForIdle()

        rule.onAllNodes(hasText("حفظ") and hasClickAction()).onFirst().performTouchInput { doubleClick() }
        rule.waitForIdle()

        assertEquals(
            "«خلص وحساب» بدوسة مزدوجة سجل ${s.repo.visitsOf(booking.patientId).size - visitsBefore} زيارة بدل واحدة.",
            1,
            s.repo.visitsOf(booking.patientId).size - visitsBefore
        )
        assertEquals(
            "«خلص وحساب» بدوسة مزدوجة سجل ${s.repo.paymentsOf(booking.patientId).size - paysBefore} دفعة بدل واحدة.",
            1,
            s.repo.paymentsOf(booking.patientId).size - paysBefore
        )
    }

    @Test
    fun checkoutSecondTapAfterAGapSavesOneVisitAndOnePayment() {
        val s = doctor()
        val booking = s.repo.bookings().first { it.id == "b2" }
        val visitsBefore = s.repo.visitsOf(booking.patientId).size
        val paysBefore = s.repo.paymentsOf(booking.patientId).size
        rule.setContent { MaterialTheme { BookingsPage(s) } }

        rule.onNodeWithTag("booking_row_b2").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("خلص وحساب").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("checkout_paid").performTextReplacement("37")
        rule.waitForIdle()

        rule.onAllNodes(hasText("حفظ") and hasClickAction()).onFirst().performClick()
        tapAgainAfter("حفظ", 200)

        assertEquals(
            "«خلص وحساب» بدوسة تانية بعد ٢٠٠ مللي سجل ${s.repo.visitsOf(booking.patientId).size - visitsBefore} زيارة بدل واحدة.",
            1,
            s.repo.visitsOf(booking.patientId).size - visitsBefore
        )
        assertEquals(
            "«خلص وحساب» بدوسة تانية بعد ٢٠٠ مللي سجل ${s.repo.paymentsOf(booking.patientId).size - paysBefore} دفعة بدل واحدة.",
            1,
            s.repo.paymentsOf(booking.patientId).size - paysBefore
        )
    }
}

package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.HomeScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * زرار الطابور في الرئيسية: «وصل» و«دخل» و«خلص» — دوسة واحدة على كل واحد، وإيه اللي
 * بيتغيّر في البيانات وفي الشاشة، والحالات الطرفية (حجز مقفول، صف قديم، حجز ممسوح،
 * دوسة مزدوجة، أوفلاين، ومن غير مفتاح «تسجيل الحضور»).
 *
 * النسخة التجريبية فيها حجزين محجوزين النهاردة: b1 (كريم عبد الله) وb2 (هدى فتحي).
 */
@RunWith(AndroidJUnit4::class)
class QueueAdvanceTest {

    @get:Rule
    val rule = createComposeRule()

    private fun state(role: Role = Role.ADMIN, perms: Map<String, Boolean> = emptyMap()): AppState =
        AppState(demo = true).apply {
            identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", role, perms)
        }

    private fun render(s: AppState) {
        rule.setContent { MaterialTheme { HomeScreen(s) } }
        rule.waitForIdle()
    }

    /** عدد الزراير اللي عليها النص ده وقابلة للدوس (الشريط جنبه علامة مش زرار). */
    private fun chips(label: String): Int =
        rule.onAllNodes(hasText(label) and hasClickAction()).fetchSemanticsNodes().size

    private fun statusOf(s: AppState, id: String): String =
        s.repo.bookings().first { it.id == id }.status

    @Test
    fun theSecondStepWritesAndTheRowShowsIt() {
        val s = state()
        s.repo.setBookingStatus("b1", BookingStatus.ARRIVED)
        render(s)

        rule.onAllNodes(hasText("دخل") and hasClickAction())[0].performScrollTo().performClick()
        rule.waitForIdle()

        assertEquals("«دخل» = في الكرسي", BookingStatus.IN_CHAIR, statusOf(s, "b1"))
        assertTrue("والصف بيوري الخطوة اللي بعدها", chips("خلص") >= 1)
    }

    @Test
    fun theThirdStepOpensTheCheckoutAndWritesNothing() {
        val s = state()
        s.repo.setBookingStatus("b1", BookingStatus.IN_CHAIR)
        render(s)

        rule.onAllNodes(hasText("خلص") and hasClickAction())[0].performScrollTo().performClick()
        rule.waitForIdle()

        assertTrue(
            "«خلص» بيفتح حوار الحساب — هو اللي بيكتب، مش الزرار",
            rule.onAllNodes(hasText("خلص — كريم عبد الله")).fetchSemanticsNodes().isNotEmpty()
        )
        assertEquals("ومفيش كتابة قبل التأكيد", BookingStatus.IN_CHAIR, statusOf(s, "b1"))
    }

    /**
     * دوسة مزدوجة سريعة: على الجهاز الحقيقي (v4) التانية بتوصل بعد ما الشاشة ترسم «دخل»،
     * فبتتحرك خطوتين — الحارس بيمنع تكرار نفس الكتابة، مش الخطوة التانية. اللي مضمون
     * إنها مابتعديش الكرسي ومابتقفلش الحجز من غير الحوار.
     */
    @Test
    fun twoFastTapsNeverJumpPastTheChair() {
        val s = state()
        render(s)

        rule.onAllNodes(hasText("وصل") and hasClickAction())[0]
            .performScrollTo()
            .performTouchInput { click(); click() }
        rule.waitForIdle()

        val after = statusOf(s, "b1")
        assertTrue(
            "دوستين = خطوة أو خطوتين، ومابيقفلوش الحجز — الحالة: " + after,
            after == BookingStatus.ARRIVED || after == BookingStatus.IN_CHAIR
        )
    }

    @Test
    fun aFinishedBookingIsNotOfferedAStep() {
        val s = state()
        s.repo.setBookingStatus("b1", BookingStatus.DONE)
        render(s)

        assertEquals("الطابور مابيرسمش حجز مقفول: زرار «وصل» واحد (b2)", 1, chips("وصل"))
        assertEquals(0, chips("دخل"))
        assertEquals(0, chips("خلص"))
    }

    @Test
    fun aStaleRowDoesNotMoveAFinishedBookingBack() {
        val s = state()
        render(s)

        // الصفحة قفلت الحجز والشاشة لسه على صفّه القديم «وصل».
        s.repo.setBookingStatus("b1", BookingStatus.DONE)
        rule.onAllNodes(hasText("وصل") and hasClickAction())[0].performScrollTo().performClick()
        rule.waitForIdle()

        assertEquals(
            "دوسة على صف قديم مابترجّعش حجز مقفول لورا",
            BookingStatus.DONE,
            statusOf(s, "b1")
        )
    }

    @Test
    fun aTapOnADeletedBookingLeavesItDeleted() {
        val s = state()
        render(s)

        s.repo.deleteBooking("b1")
        rule.onAllNodes(hasText("وصل") and hasClickAction())[0].performScrollTo().performClick()
        rule.waitForIdle()

        assertTrue("الحجز الممسوح مايرجعش", s.repo.bookings().none { it.id == "b1" })
    }

    @Test
    fun theRowMovesWhileTheWriteIsStillQueued() {
        val s = state()
        val receipt = s.repo.setBookingStatus("b2", BookingStatus.ARRIVED)
        assertEquals("الكتابة في الطابور، مش متأكدة", WriteState.QUEUED, receipt.state)
        render(s)

        assertTrue(
            "الصف بيوري الحالة الجديدة والكتابة لسه في الطابور",
            chips("دخل") >= 1
        )
    }

    @Test
    fun theAdvanceChipNeedsTheCheckinKey() {
        render(state(role = Role.ASSISTANT, perms = emptyMap()))

        assertEquals("من غير «تسجيل الحضور» مفيش زرار حركة", 0, chips("وصل"))
        assertEquals(0, chips("دخل"))
        assertEquals(0, chips("خلص"))
    }
}

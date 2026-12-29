package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.patients.PatientFileScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * خانة «أو تاريخ» في حوار «متابعة» (طلبه ٢٩/١٢ 18:34 وتوضيحه بعده).
 *
 * الشاشة كانت بتوري تاريخين في نفس الوقت: «الميعاد: 05/01/2027» من المدة المختارة،
 * والخانة لسه كاتبة 16/12/2026 — قيمة قديمة. القاعدة اللي بيطلبها:
 *
 * - الحوار بيفتح والخانة فيها **تاريخ اليوم**.
 * - أول ما يدوس أي مدة، الخانة تتغيّر للتاريخ اللي هيطلع، والميعاد تحتها يوافقه.
 * - لو كتب تاريخ بإيده، يفضل زي ما كتبه لحد ما يدوس مدة تانية.
 */
@RunWith(AndroidJUnit4::class)
class FollowUpDateFieldTest {

    @get:Rule
    val rule = createComposeRule()

    private val today: LocalDate = LocalDate.now()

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

    private fun openDialog(s: AppState) {
        rule.setContent { MaterialTheme { PatientFileScreen(s, "p1") } }
        rule.onNodeWithText("+ متابعة").performScrollTo().performClick()
        rule.waitForIdle()
    }

    @Test
    fun theFieldOpensOnToday() {
        openDialog(doctor())
        rule.onNodeWithTag("followup_date").assertTextContains(Fmt.date(today))
        rule.onNodeWithText("الميعاد: " + Fmt.date(today)).assertExists()
    }

    @Test
    fun everyDurationWritesItsOwnDateIntoTheField() {
        openDialog(doctor())

        rule.onNodeWithText("أسبوع").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("followup_date").assertTextContains(Fmt.date(today.plusDays(7)))
        rule.onNodeWithText("الميعاد: " + Fmt.date(today.plusDays(7))).assertExists()

        rule.onNodeWithText("شهر").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("followup_date").assertTextContains(Fmt.date(today.plusDays(30)))
        rule.onNodeWithText("الميعاد: " + Fmt.date(today.plusDays(30))).assertExists()

        rule.onNodeWithText("يومين").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("followup_date").assertTextContains(Fmt.date(today.plusDays(2)))
    }

    @Test
    fun aTypedDateStaysUntilADurationIsPickedAgain() {
        openDialog(doctor())

        rule.onNodeWithTag("followup_date").performScrollTo().performTextClearance()
        rule.onNodeWithTag("followup_date").performTextInput("01/02/2027")
        rule.waitForIdle()
        rule.onNodeWithTag("followup_date").assertTextContains("01/02/2027")
        // الميعاد اللي تحتها بيوافق اللي هو كتبه، مش المدة القديمة.
        rule.onNodeWithText("الميعاد: " + Fmt.date(LocalDate.of(2027, 2, 1))).assertExists()

        // ودوسة على مدة بترجّع الخانة للتاريخ المحسوب.
        rule.onNodeWithText("أسبوع").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("followup_date").assertTextContains(Fmt.date(today.plusDays(7)))
    }

    @Test
    fun thePickedDurationIsWhatGetsSaved() {
        val s = doctor()
        val before = s.repo.followUps().map { it.id }.toSet()
        openDialog(s)

        rule.onNodeWithText("شهر").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("حفظ").performClick()
        rule.waitForIdle()

        val saved = s.repo.followUps().firstOrNull { it.id !in before }
        assertTrue("المتابعة اتسجلت", saved != null)
        assertEquals("بالميعاد اللي كان في الخانة", today.plusDays(30), saved!!.due)
        assertEquals("والتكرار زي ما هو", 30, saved.everyDays)
    }
}

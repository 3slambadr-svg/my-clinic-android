package com.drbadr.myclinic.layout

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ResumingSession
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * الجلسة المحفوظة وهي بتتحل: **مفيش شاشة دخول**.
 *
 * صورة المساعد ٢٠:٠١: «كل ما يدخل يطلب يدخل اسمه». السبب إن الحالة عند الإقلاع
 * `Unknown` (جلسة محفوظة، القراءة لسه شغالة) وكانت الشاشة بتتحوّل لشاشة الإيميل
 * والباسورد في الوقت ده. الشاشة دي بتقف مكانها لحد ما الجلسة تتحل.
 */
@RunWith(AndroidJUnit4::class)
class SessionResumeTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun whileTheSavedSessionResolvesThereIsNoSignInScreen() {
        val s = AppState(demo = true)
        s.identity = IdentityState.Unknown
        rule.setContent { ResumingSession() }
        rule.onNodeWithTag("resuming_session").assertIsDisplayed()
        assertEquals(
            "مفيش خانة إيميل ولا باسورد في شاشة الانتظار",
            0,
            rule.onAllNodesWithText("الإيميل").fetchSemanticsNodes().size
        )
        assertEquals(0, rule.onAllNodesWithText("الباسورد").fetchSemanticsNodes().size)
    }

    /** واللي مش داخل خالص (SignedOut) لازم يفضل يشوف شاشة الدخول — مش انتظار أبدي. */
    @Test
    fun aSignedOutSessionStillGetsTheSignInScreen() {
        assertEquals(false, com.drbadr.myclinic.core.shouldStartSession(IdentityState.SignedOut))
        assertEquals(true, com.drbadr.myclinic.core.shouldStartSession(IdentityState.Unknown).not())
    }
}

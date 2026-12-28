package com.drbadr.myclinic

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicHeader
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * SPEC 4.4.2: «الخروج من البحث (رجوع، أو ضغط بره، أو مسح الكلام) بيرجّع الخانة أيقونة
 * تاني — ممنوع تفضل مفتوحة».
 *
 * قبل الإصلاح كان الشرط `hadFocus && q.isBlank()`، فاللي بيكتب «احمد» ويسيب الخانة
 * كانت تفضل مفتوحة فوق الشاشة الجديدة. الفحص ده بيقيس السلوك من الشجرة المرسومة،
 * مش من الكود: الخانة «مفتوحة» معناها فيه عقدة `SetText` في الشجرة، و«مقفولة»
 * معناها مفيش، والأيقونة رجعت.
 *
 * اللي مش مقيس هنا: ضغط بره الخانة (فقدان الفوكس) — محتاج دوسة على حاجة مش قابلة
 * للفوكس، والفحص بيدوس على حاجات ليها أفعال. الحالتين اللي في الملف دول اللي
 * المستخدم بيشوفهم فعلًا: الرجوع، وتغيير الشاشة.
 */
@RunWith(AndroidJUnit4::class)
class SearchCloseTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var state: AppState

    private fun header() {
        state = AppState(demo = true)
        state.identity = IdentityState.Ready(
            uid = "u-search",
            email = "search@clinic.test",
            role = Role.ADMIN,
            perms = mapOf("patients" to true, "accounts" to true),
            name = "إسلام سعيد بدر"
        )
        rule.setContent { MyClinicTheme(dark = false) { ClinicHeader(state, onMenu = {}) } }
        rule.waitForIdle()
    }

    private fun openSearchWith(text: String) {
        rule.onAllNodesWithContentDescription("بحث").onFirst().performClick()
        rule.waitForIdle()
        assertTrue(
            "الخانة مافتحتش: مفيش عقدة SetText بعد الدوسة على أيقونة البحث",
            rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
        )
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(text)
        rule.waitForIdle()
    }

    private fun fieldIsOpen(): Boolean = rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()

    private fun closeMark(): Boolean = rule.onAllNodesWithText("✕").fetchSemanticsNodes().isNotEmpty()

    @Test
    fun backClosesTheSearchAndLeavesTheText() {
        header()
        openSearchWith("احمد")
        assertTrue("الخانة مفتوحة والكلام مكتوب — الشرط اللي قبل الفحص", fieldIsOpen() && closeMark())

        rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()

        assertTrue("الرجوع ماقفلش البحث: الخانة لسه في الشجرة", !fieldIsOpen())
        assertTrue("الرجوع ماقفلش البحث: علامة ✕ لسه موجودة", !closeMark())
        assertTrue(
            "الرجوع قفل البحث بس، ماخرجش من الشاشة — الشاشة لسه هي هي",
            state.route == Route.Home
        )
    }

    @Test
    fun changingTheScreenClosesTheSearch() {
        header()
        openSearchWith("احمد")
        assertTrue("الخانة مفتوحة والكلام مكتوب — الشرط اللي قبل الفحص", fieldIsOpen())

        rule.runOnIdle { state.open(Route.Patients) }
        rule.waitForIdle()

        assertEquals("الشاشة اتغيرت فعلًا", Route.Patients, state.route)
        assertTrue(
            "الخانة فضلت مفتوحة فوق الشاشة الجديدة — دي الحالة اللي الباتش بيمنعها",
            !fieldIsOpen()
        )
        assertTrue("علامة ✕ فضلت موجودة بعد تغيير الشاشة", !closeMark())
    }
}

package com.drbadr.myclinic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicHeader
import com.drbadr.myclinic.ui.MyClinicTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * التوب بار من الشجرة المرسومة، مش من الكود: القمر والجرس والمحفظة مع بعض على
 * الشمال، والبحث في النص، واسم اللي داخل ظاهر، ومفيش زرار تحديث.
 *
 * **الأحمر قبل الإصلاح:** التلات أزرار مكانوش موجودين في الهيدر خالص (كانوا نازلين
 * في الدرج)، فـ`theThreeActionsAreInTheHeader` و`theThreeSitTogetherAtTheLeftOfTheBar`
 * كانوا بيفشلوا على `84d30ae` قبل الباتش. `thereIsNoRefreshButton` أخضر على الاتنين —
 * ده حارس على قرار ٢٥/١٢ («علامة الريفريش دي شيلها خالص»)، مش إصلاح.
 *
 * المواضع بتتقاس بـ`boundsInRoot` (بكسل الشاشة) مش بالترتيب في الكود، والتجمّع
 * بيتقاس بمسافة أصغر من نص عرض الزرار — مش بـ«موجود في نفس الـRow».
 */
@RunWith(AndroidJUnit4::class)
class HeaderBarTest {

    @get:Rule
    val rule = createComposeRule()

    private val name = "إسلام سعيد بدر"

    private fun header() {
        val s = AppState(demo = true)
        s.identity = IdentityState.Ready(
            uid = "u-head",
            email = "head@clinic.test",
            role = Role.ADMIN,
            perms = mapOf("patients" to true, "accounts" to true),
            name = name
        )
        rule.setContent { MyClinicTheme(dark = false) { ClinicHeader(s, onMenu = {}) } }
        rule.waitForIdle()
    }

    private fun nodes(desc: String) =
        rule.onAllNodesWithContentDescription(desc).fetchSemanticsNodes()

    @Test
    fun theThreeActionsAreInTheHeader() {
        header()
        listOf("الوضع الليلي", "الإشعارات", "الحسابات").forEach { d ->
            assertEquals("«$d» لازم يبقى في الهيدر", 1, nodes(d).size)
        }
    }

    @Test
    fun theThreeSitTogetherAtTheLeftOfTheBar() {
        header()
        val moon = nodes("الوضع الليلي").first().boundsInRoot
        val bell = nodes("الإشعارات").first().boundsInRoot
        val wallet = nodes("الحسابات").first().boundsInRoot
        val search = nodes("بحث").first().boundsInRoot
        // RTL: الشمال = x أصغر. القمر أقرب للبحث، والمحفظة على حرف الشاشة.
        assertTrue("القمر لازم يبقى على يمين الجرس (RTL): moon=$moon bell=$bell", moon.left > bell.left)
        assertTrue("الجرس لازم يبقى على يمين المحفظة: bell=$bell wallet=$wallet", bell.left > wallet.left)
        assertTrue("التلاتة لازم يكونوا على شمال البحث: wallet=$wallet search=$search", wallet.right <= search.left)
        val gap1 = bell.left - moon.right
        val gap2 = wallet.left - bell.right
        assertTrue("قمر وجرس مش مع بعض: فاصل=$gap1", gap1 <= moon.width / 2f)
        assertTrue("جرس ومحفظة مش مع بعض: فاصل=$gap2", gap2 <= bell.width / 2f)
    }

    @Test
    fun thereIsNoRefreshButton() {
        header()
        assertEquals("زرار التحديث اتشال بقراره — ممنوع يرجع", 0, nodes("تحديث").size)
        assertEquals(0, nodes("تحديث البيانات").size)
    }

    /**
     * «بحث كبير في النص»: الخانة وقت الكتابة بتاخد معظم عرض البار.
     *
     * القياس من الشجرة المرسومة: عرض خانة النص الفعلي (`hasSetTextAction`) مقابل عرض
     * الجذر، مش من الكود. وبيتأكد كمان إن الأزرار التلاتة مالهاش وجود على الشاشة
     * وقت الكتابة — لو رجعت، الخانة بتضيق 124dp على 384dp وده اللي بيتقاس هنا.
     */
    @Test
    fun openingTheSearchGivesTheFieldMostOfTheBar() {
        header()
        rule.onAllNodesWithContentDescription("بحث").onFirst().performClick()
        rule.waitForIdle()
        val field = rule.onAllNodes(hasSetTextAction()).onFirst().fetchSemanticsNode().boundsInRoot
        val bar = rule.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue(
            "خانة البحث بتاخد ${field.width.toInt()}px من ${bar.width.toInt()}px — " +
                "المطلوب معظم عرض البار",
            field.width >= bar.width * 0.7f
        )
        assertEquals(
            "الأزرار لسه على الشاشة وقت الكتابة، وده اللي بيحشر الخانة",
            0,
            nodes("الوضع الليلي").size + nodes("الإشعارات").size + nodes("الحسابات").size
        )
    }

    @Test
    fun theSignedInNameIsShown() {
        header()
        assertTrue(
            "اسم اللي داخل لازم يظهر في الهيدر",
            rule.onAllNodesWithText(name).fetchSemanticsNodes().isNotEmpty()
        )
    }
}

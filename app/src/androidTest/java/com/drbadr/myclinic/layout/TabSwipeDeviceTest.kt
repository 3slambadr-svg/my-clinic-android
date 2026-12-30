package com.drbadr.myclinic.layout

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * C33 — السحب بين التابات.
 *
 * الحكم من بره كود التطبيق: عنوان الشاشة اللي التطبيق بيرسمه في الهيدر.
 * عنوان المسار بيظهر مرة في الهيدر ومرة في الشريط السفلي، فالعدّ بيفرّق:
 * ١ = إحنا في تاب تاني، ٢ = إحنا واقفين على الشاشة دي.
 *
 * الفحص بيقيس تلات حاجات:
 *  ١) سحب أفقي ٨٠٪ → ٢٠٪ بينقل من الرئيسية للحجوزات (والعنوان بقى «الحجوزات» مرتين).
 *  ٢) سحب رأسي في قايمة المرضى **مابيغيّرش** الشاشة.
 *  ٣) السحب الرجوع (٢٠٪ → ٨٠٪) بيرجّع للحجوزات من المرضى.
 */
@RunWith(AndroidJUnit4::class)
class TabSwipeDeviceTest : LayoutTestBase() {

    private fun countText(label: String): Int = runCatching {
        rule.onAllNodesWithText(label, useUnmergedTree = true).fetchSemanticsNodes().size
    }.getOrDefault(-1)

    private fun headerSays(label: String): Boolean = countText(label) >= 2

    @Test
    fun swipeBetweenTabs() {
        if (!waitIdentityReady()) {
            skippedStep("identity ready", "the app never left the identity gate")
            finish("C33")
            return
        }
        if (!waitForText("الرئيسية")) {
            skippedStep("home screen", "the home title never appeared")
            finish("C33")
            return
        }
        log("C33 start: الرئيسية count=${countText("الرئيسية")} الحجوزات count=${countText("الحجوزات")}")
        shot("tab-swipe-before")

        // ١) أفقي لليسار: الرئيسية → الحجوزات.
        rule.onRoot().performTouchInput {
            swipeLeft(startX = width * 0.8f, endX = width * 0.2f, durationMillis = 220)
        }
        rule.waitForIdle()
        Thread.sleep(700)
        val toBookings = headerSays("الحجوزات")
        log("C33 after swipe-left: الحجوزات count=${countText("الحجوزات")} header=$toBookings")
        if (!toBookings) problem("C33 swipe left did not move home → bookings (الحجوزات count=${countText("الحجوزات")})")
        shot("tab-swipe-bookings")

        // ٢) سحب رأسي على قايمة: مابيغيّرش الشاشة.
        val beforeVertical = countText("الحجوزات")
        rule.onRoot().performTouchInput {
            swipeUp(startY = height * 0.75f, endY = height * 0.35f, durationMillis = 220)
        }
        rule.waitForIdle()
        Thread.sleep(500)
        val afterVertical = countText("الحجوزات")
        log("C33 vertical: الحجوزات count $beforeVertical → $afterVertical (لازم يفضل زي ما هو)")
        if (afterVertical != beforeVertical) {
            problem("C33 a vertical swipe changed the screen ($beforeVertical → $afterVertical)")
        }

        // ٣) أفقي لليمين: الحجوزات → الرئيسية.
        rule.onRoot().performTouchInput {
            swipeRight(startX = width * 0.2f, endX = width * 0.8f, durationMillis = 220)
        }
        rule.waitForIdle()
        Thread.sleep(700)
        // **الرجوع للرئيسية بيتقاس بغياب عنوان «الحجوزات»، مش بحضور «الرئيسية» مرتين.**
        // الرئيسية مالهاش عنوان صفحة زيادة فوق (القياس في أول الفحص: الرئيسية count=1
        // وهي الشاشة المفتوحة)، فشرط «مرتين» كان مستحيل يتحقق وهو شغال. الشرط الصح:
        // عنوان الحجوزات اللي كان ٢ يرجع ١، والرئيسية تفضل موجودة.
        val backHome = countText("الحجوزات") == 1 && countText("الرئيسية") >= 1
        log(
            "C33 after swipe-right: الرئيسية count=${countText("الرئيسية")} " +
                "الحجوزات count=${countText("الحجوزات")} backHome=$backHome"
        )
        if (!backHome) {
            problem(
                "C33 swipe right did not move bookings → home " +
                    "(الرئيسية=${countText("الرئيسية")}, الحجوزات=${countText("الحجوزات")})"
            )
        }
        shot("tab-swipe-back-home")

        finish("C33")
    }
}

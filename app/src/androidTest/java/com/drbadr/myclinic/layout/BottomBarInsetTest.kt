package com.drbadr.myclinic.layout

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * الشريط السفلي بقى طبقة فوق المحتوى (1748a42) والشاشات لسه بتحجز 20–24dp بس،
 * فآخر سطر في الإعدادات والإشعارات وسجل الأخطاء بيقعد تحت الحباية.
 *
 * الاختبار ده بينزل لآخر الليستة وينادي: آخر سطر لازم يخلص **فوق** أول حرف في الشريط.
 * الحباية نفسها مش في شجرة الواجهة (خلفية مرسومة)، فالمقاس هنا هو أعلى حرف/أيقونة
 * من الخمس تابات — أقل من حدّها الأعلى بشوية، يعني الحكم متسامح في اتجاه واحد بس.
 */
@RunWith(AndroidJUnit4::class)
class BottomBarInsetTest : LayoutTestBase() {

    private val tabs = listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد")

    /** أعلى نقطة في الشريط: أيقونة أو تسمية لأي تاب. */
    private fun pillTopPx(): Float? {
        val hits = flatten().filter { n ->
            textOf(n) in tabs ||
                n.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it in tabs } == true
        }
        return hits.minOfOrNull { it.boundsInRoot.top }
    }

    private fun scrollToBottom(times: Int = 14) {
        repeat(times) {
            runCatching { rule.onAllNodes(isRoot())[0].performTouchInput { swipeUp() } }
            rule.waitForIdle()
            Thread.sleep(120)
        }
    }

    private fun lastRowAboveTheBar(screen: String, open: () -> Boolean) {
        if (!open()) {
            skippedStep(screen, "the screen never opened")
            return
        }
        rule.waitForIdle()
        scrollToBottom()
        val pillTop = pillTopPx()
        if (pillTop == null) {
            skippedStep(screen, "there is no bottom bar on this screen")
            return
        }
        val density = config().densityDpi / 160f
        val content = flatten().filter { textOf(it).isNotBlank() && textOf(it) !in tabs }
        val last = content.maxByOrNull { it.boundsInRoot.bottom }
        if (last == null) {
            skippedStep(screen, "no rows at all")
            return
        }
        val b = last.boundsInRoot
        log(
            "INSET $screen font=${config().fontScale} lastRow=«${textOf(last)}» " +
                "lastBottom=${b.bottom / density}dp pillTop=${pillTop / density}dp " +
                "window=${windowPx().second / density}dp"
        )
        if (b.bottom > pillTop) {
            problem(
                "$screen at font ${config().fontScale}: the last row «${textOf(last)}» ends at " +
                    "${b.bottom / density}dp and the bottom bar starts at ${pillTop / density}dp — " +
                    "the row is under the bar and cannot be read or tapped"
            )
        }
        shot("inset-" + screen.replace(' ', '_'))
    }

    @Test
    fun settingsLastRowIsNotUnderTheBarAtFont1() {
        setFontScale(1.0f)
        lastRowAboveTheBar("settings") { fromDrawer("الإعدادات") }
        finish("settings, font 1.0")
    }

    @Test
    fun settingsLastRowIsNotUnderTheBarAtFont2() {
        setFontScale(2.0f)
        lastRowAboveTheBar("settings") { fromDrawer("الإعدادات") }
        finish("settings, font 2.0")
    }

    @Test
    fun notificationsLastRowIsNotUnderTheBarAtFont2() {
        setFontScale(2.0f)
        lastRowAboveTheBar("notifications") { fromDrawer("الإشعارات") }
        finish("notifications, font 2.0")
    }

    @Test
    fun errorLogLastRowIsNotUnderTheBarAtFont2() {
        setFontScale(2.0f)
        lastRowAboveTheBar("error log") { fromDrawer("سجل الأخطاء") }
        finish("error log, font 2.0")
    }
}

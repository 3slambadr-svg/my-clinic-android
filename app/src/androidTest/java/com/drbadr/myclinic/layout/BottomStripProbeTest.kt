package com.drbadr.myclinic.layout

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith

/**
 * مين بيرسم الشريط اللي تحت الحباية؟ الفحص ده **مابيحكمش**، بيسأل.
 *
 * بياخد لقطة، بيلاقي المستطيل الفاتح اللي تحت الحباية بالبكسل (نفس الطريقة اللي
 * `BottomBarBandTest` بيحكم بيها)، وبعدها بيطبع كل عقدة في شجرة الـsemantics
 * بتتقاطع مع المستطيل ده — بحدودها ونوعها والـtag بتاعها. من غير السؤال ده كنا
 * هنصلح الحاجة الغلط: الشريط بيتقيس بالبكسل، والبكسل مابيقولش مين رسمه.
 */
@RunWith(AndroidJUnit4::class)
class BottomStripProbeTest : LayoutTestBase() {

    private fun lum(c: Int): Int {
        val r = (c shr 16) and 0xFF
        val g = (c shr 8) and 0xFF
        val b = c and 0xFF
        return (r * 299 + g * 587 + b * 114) / 1000
    }

    @Test
    fun whoPaintsTheStripUnderTheCapsule() {
        if (!waitIdentityReady()) { skippedStep("identity", "not ready"); finish("PROBE"); return }
        val toDay = rule.onAllNodesWithContentDescription("الوضع النهاري")
        if (toDay.fetchSemanticsNodes().isNotEmpty()) { toDay[0].performClick(); Thread.sleep(400) }
        rule.waitForIdle()
        Thread.sleep(800)

        val bmp = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) { problem("PROBE: no screenshot"); finish("PROBE"); return }

        // المستطيل الفاتح: أفتح من خلفية التطبيق بأكتر من ١٢ وحدة، تحت نص الشاشة.
        var minX = bmp.width; var maxX = -1; var minY = bmp.height; var maxY = -1
        val base = lum(bmp.getPixel(2, bmp.height - 3))
        for (y in (bmp.height / 2) until bmp.height) {
            for (x in 0 until bmp.width step 3) {
                if (lum(bmp.getPixel(x, y)) > base + 12) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        log("PROBE base=$base rect=$minX,$minY..$maxX,$maxY screen=${bmp.width}x${bmp.height}")
        if (maxX < 0) { log("PROBE no lighter rect found"); finish("PROBE"); return }

        val px = androidx.compose.ui.geometry.Rect(
            minX.toFloat(), minY.toFloat(), maxX.toFloat(), maxY.toFloat()
        )
        flatten().forEach { n ->
            val b = n.boundsInWindow
            val hit = b.overlaps(px)
            if (hit) {
                val tag = n.config.getOrNull(SemanticsProperties.TestTag) ?: "-"
                val text = textOf(n).ifBlank { "-" }
                val role = n.config.getOrNull(SemanticsProperties.Role)?.toString() ?: "-"
                log(
                    "PROBE node tag=$tag role=$role text=${text.take(20)} " +
                        "bounds=${b.left.toInt()},${b.top.toInt()}..${b.right.toInt()},${b.bottom.toInt()}"
                )
            }
        }
        val pill = runCatching { rule.onNodeWithTag("bottom-bar-pill").fetchSemanticsNode().boundsInWindow }.getOrNull()
        log("PROBE pill=$pill")
        shot("bottom-strip-probe")
        finish("PROBE")
    }
}

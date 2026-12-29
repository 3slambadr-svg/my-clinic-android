package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.ui.PillTuning
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * حرف الحباية السفلي: **قبل وبعد من نفس الكوميت**، بأرقام من البكسل.
 *
 * المقاس على d09f5a1 (384×592dp): خط ٢px عند حرف الحباية السفلي إضاءته ٢٣٧،
 * والخلفية اللي تحته ٢١١ — فرق ٢٦. الخط ده مش جديد (كان موجود على 0ccf95f بنفس
 * الذروة ٢٣٧)، اللي اتغيّر إن الخلفية تحته بقت خلفية التطبيق بعد ما شريط النظام
 * بقى شفاف، فالخط بقى يبان.
 *
 * الفحص بيعمل الحالتين في نفس التشغيل، نفس الجهاز، نفس الخط، نفس الكوميت:
 *   after  = الإنتاج (`PillTuning.bottomEdgeAlpha = 0.10f` — الحرف السفلي خفيف)
 *   before = الشكل القديم (`0.28f` — الحافة كلها لامعة)
 * وبيكتب لكل حالة صورة في `layout-shots` وسطر `STRIP-SHOT` فيه ذروة الحرف
 * والخلفية اللي تحته والفرق بينهم.
 *
 * الحكم: «بعد» فرق ≤ ٦، و«قبل» فرق ≥ ١٥ — وإلا يبقى الحرف مش هو مصدر الخط.
 */
@RunWith(AndroidJUnit4::class)
class PillEdgeTest : LayoutTestBase() {

    private fun lum(c: Int): Int {
        val r = (c shr 16) and 0xFF
        val g = (c shr 8) and 0xFF
        val b = c and 0xFF
        return (r * 299 + g * 587 + b * 114) / 1000
    }

    /** الوسيط مش المتوسط: الحروف والأيقونات مش بتحرّك الرقم. */
    private fun medianLine(bmp: Bitmap, y: Int, x0: Int, x1: Int): Int {
        val ys = (x0..x1 step 3)
            .filter { it in 0 until bmp.width }
            .map { lum(bmp.getPixel(it, y.coerceIn(0, bmp.height - 1))) }
            .sorted()
        return if (ys.isEmpty()) -1 else ys[ys.size / 2]
    }

    /** الثيم جزء من الرقم: قياس على بار فاتح مش زي قياس على بار غامق. */
    private fun pinDayMode(): String {
        val toDay = rule.onAllNodesWithContentDescription("الوضع النهاري").fetchSemanticsNodes()
        val was = if (toDay.isNotEmpty()) "night" else "day"
        if (toDay.isNotEmpty()) {
            rule.onAllNodesWithContentDescription("الوضع النهاري")[0].performClick()
            settleScreen("day mode")
        }
        return was
    }

    private fun frameAndNumbers(label: String, themeWas: String): Triple<Int, Int, Int>? {
        runCatching { rule.waitForIdle() }
        Thread.sleep(400)
        val bmp = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) {
            problem("pill edge $label: takeScreenshot returned null — no frame, no number")
            return null
        }
        val pill = rule.onNodeWithTag("bottom-bar-pill").fetchSemanticsNode().boundsInWindow
        val left = pill.left.toInt() + 8
        val right = pill.right.toInt() - 8
        val bottom = pill.bottom.toInt()
        // الذروة: أسطع صف في آخر ٦px من الحباية وأول ٦px بعدها.
        var peakY = bottom - 6
        var peak = -1
        for (y in (bottom - 6)..(bottom + 6)) {
            val m = medianLine(bmp, y, left, right)
            if (m > peak) { peak = m; peakY = y }
        }
        // الخلفية اللي تحت الحرف: ٨px تحت آخر الحباية، جوّه خلفية التطبيق.
        val bgY = bottom + 8
        val bg = medianLine(bmp, bgY, left, right)

        val name = "pill-edge-$label-f" + config().fontScale + "-" + screenDp()
        val dir = File(
            InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "layout-evidence/layout-shots"
        )
        dir.mkdirs()
        FileOutputStream(File(dir, "$name.png")).use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        log(
            "STRIP-SHOT $name strip=" + (if (peak - bg > 6) "found" else "none") +
                " pillBottomY=${bottom}px peakY=${peakY}px peak=$peak" +
                " bgY=${bgY}px bg=$bg contrastUp=${peak - bg}" +
                " pill=${pill.left.toInt()}..${pill.right.toInt()}x${pill.top.toInt()}..${bottom}" +
                " themeWas=$themeWas size=${bmp.width}x${bmp.height}px"
        )
        return Triple(peak, bg, peak - bg)
    }

    @Test
    fun thePillBottomEdgeIsNotAPaleLine() {
        setFontScale(1.0f)
        val themeWas = pinDayMode()
        if (!tapTab("الرئيسية")) {
            problem("pill edge: the home tab did not open")
            finish("pill bottom edge")
            return
        }
        settleScreen("pill edge")

        // after: الإنتاج — الحرف السفلي ٠٫١٠
        PillTuning.bottomEdgeAlpha = 0.10f
        rule.waitForIdle()
        val after = frameAndNumbers("after", themeWas)
        if (after != null && after.third > 6) {
            problem(
                "pill edge at font 1.0: the bottom edge is still ${after.third} units above the " +
                    "background under it (peak ${after.first}, background ${after.second}, allowed 6)"
            )
        }

        // before: نفس الكوميت، نفس الجهاز، نفس الخط — الحافة الموحّدة ٠٫٢٨
        PillTuning.bottomEdgeAlpha = 0.28f
        rule.waitForIdle()
        val before = frameAndNumbers("before", themeWas)
        if (before != null && before.third < 15) {
            problem(
                "pill edge at font 1.0: the old uniform edge did NOT reproduce the pale line " +
                    "(only ${before.third} units above the background, needed 15) — so the edge is not the cause"
            )
        }

        PillTuning.bottomEdgeAlpha = 0.10f
        rule.waitForIdle()
        finish("pill bottom edge")
    }
}

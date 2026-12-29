package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.ui.BarTuning
import androidx.compose.ui.unit.dp
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * الشريط الفاتح اللي تحت البار: **قبل وبعد من نفس الكوميت**، بأرقام `strip_probe`.
 *
 * العيب: صف بعرض الشاشة، ٨dp ارتفاعًا، إضاءته ٢٣٧ — أفتح من الصف اللي فوقه بـ١٧
 * واللي تحته بـ١٦، وبنفس الارتفاع على خط ١.٠ و٢.٠.
 *
 * التشخيص: الحباية قاعدها في `Column` بـ`padding(bottom = 8.dp)`، فالفتحة بين آخر
 * الحباية وأول منطقة شريط التنقل بتفضل فاضية وبيبان فيها **المحتوى زي ما هو** —
 * أفتح من زجاج الحباية (بيغمّق) ومن سكرم شريط التنقل. ٨dp ثابتة بالـdp، فالشريط
 * بيبان بنفس الارتفاع على أي خط.
 *
 * الفحص ده بيعمل الحالتين في **نفس التشغيل، نفس الجهاز، نفس الخط، نفس الكوميت**:
 *   after  = الافتراضي في الإنتاج (`BarTuning.bottomGap = 0.dp`)
 *   before = نفس الكود بـ٨dp (اللي كان في الإنتاج قبل الصلح)
 * وبيكتب لكل حالة: صورة في `layout-shots` + سطر `STRIP-SHOT` فيه نفس الأرقام اللي
 * `gate/strip_probe.py` بيطبعها (top/bottom/heightDp/lumaAbove/lumaInside/lumaBelow/peak).
 *
 * الحكم: على «بعد» ممنوع يطلع شريط ساطع. وجوده على «قبل» هو إثبات إن الفتحة هي
 * السبب — من غير ما نقول «غالبًا».
 */
@RunWith(AndroidJUnit4::class)
class BarStripTest : LayoutTestBase() {

    private fun density(): Float = config().densityDpi / 160f

    /** متوسط الإضاءة لكل صف، على نفس نافذة `strip_probe` (١٠٪..٩٠٪ من العرض، كل ٤ بكسل). */
    private fun lumaRows(bmp: Bitmap): DoubleArray {
        val x0 = (bmp.width * 0.10).toInt()
        val x1 = (bmp.width * 0.90).toInt()
        val out = DoubleArray(bmp.height)
        for (y in 0 until bmp.height) {
            var sum = 0.0
            var n = 0
            var x = x0
            while (x < x1) {
                val px = bmp.getPixel(x, y)
                val r = (px shr 16) and 0xFF
                val g = (px shr 8) and 0xFF
                val b = px and 0xFF
                sum += 0.2126 * r + 0.7152 * g + 0.0722 * b
                n++
                x += 4
            }
            out[y] = if (n == 0) 0.0 else sum / n
        }
        return out
    }

    /**
     * نفس قاعدة `strip_probe`: ذروة **محلية** (أسطع من اللي فوقه وتحته بـ٨ وحدات)
     * في آخر ١٥٪ من الشاشة، وأطول مقطع متصل = الشريط.
     */
    private fun stripOf(lum: DoubleArray): IntArray? {
        val h = lum.size
        val lo = (h * 0.85).toInt()
        val cands = ArrayList<Int>()
        for (y in lo until h - 4) {
            val up = lum[maxOf(0, y - 3)]
            val down = lum[minOf(h - 1, y + 3)]
            if (lum[y] > 200 && lum[y] - maxOf(up, down) > 8) cands.add(y)
        }
        if (cands.isEmpty()) return null
        var best = ArrayList<Int>()
        var cur = ArrayList<Int>()
        cur.add(cands[0])
        for (i in 1 until cands.size) {
            if (cands[i] - cur[cur.size - 1] <= 2) cur.add(cands[i]) else {
                if (cur.size > best.size) best = cur
                cur = ArrayList()
                cur.add(cands[i])
            }
        }
        if (cur.size > best.size) best = cur
        return intArrayOf(best[0], best[best.size - 1])
    }

    private fun brightest(lum: DoubleArray): Int {
        val lo = (lum.size * 0.85).toInt()
        var best = lo
        for (y in lo until lum.size) if (lum[y] > lum[best]) best = y
        return best
    }

    /** صورة + أرقام من **نفس** البِتماب. */
    private fun frameAndNumbers(label: String): Boolean {
        runCatching { rule.waitForIdle() }
        Thread.sleep(350)
        val bmp = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) {
            problem("bar strip $label: takeScreenshot returned null — no frame, no number")
            return false
        }
        val lum = lumaRows(bmp)
        val d = density()
        val name = "bar-strip-$label-f" + config().fontScale + "-" + screenDp()
        val dir = File(
            InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "layout-evidence/layout-shots"
        )
        dir.mkdirs()
        FileOutputStream(File(dir, "$name.png")).use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        val run = stripOf(lum)
        if (run == null) {
            val y = brightest(lum)
            log(
                "STRIP-SHOT $name strip=none brightestY=${y}px brightestLuma=" +
                    String.format("%.1f", lum[y]) + " heightDp=0.0"
            )
        } else {
            val top = run[0]
            val bot = run[1]
            val mid = (top + bot) / 2
            var peak = top
            for (y in top..bot) if (lum[y] > lum[peak]) peak = y
            val above = lum[maxOf(0, top - 3)]
            val inside = lum[mid]
            val below = lum[minOf(lum.size - 1, bot + 3)]
            log(
                "STRIP-SHOT $name strip=found top=${top}px bottom=${bot}px height=${bot - top + 1}px " +
                    "heightDp=" + String.format("%.1f", (bot - top + 1) / d) +
                    " lumaAbove=" + String.format("%.1f", above) +
                    " lumaInside=" + String.format("%.1f", inside) +
                    " lumaBelow=" + String.format("%.1f", below) +
                    " peak=" + String.format("%.1f", lum[peak]) + " peakY=${peak}px " +
                    "contrastUp=" + String.format("%.1f", inside - above) +
                    " contrastDown=" + String.format("%.1f", inside - below)
            )
        }
        return run != null
    }

    @Test
    fun theStripUnderTheBarIsTheBarOwnGap() {
        listOf(1.0f, 2.0f).forEach { scale ->
            setFontScale(scale)
            if (!tapTab("الرئيسية")) {
                skippedStep("home at $scale", "the home tab did not open")
                return@forEach
            }
            settleScreen("home at $scale")

            // after: الافتراضي في الإنتاج
            BarTuning.bottomGap = 0.dp
            rule.waitForIdle()
            val afterHasStrip = frameAndNumbers("after")
            if (afterHasStrip) {
                problem("bar strip at font $scale: a bright strip is still there with the gap at 0dp")
            }

            // before: نفس الكوميت، نفس الجهاز، نفس الخط — الفتحة ٨dp اللي كانت في الإنتاج
            BarTuning.bottomGap = 8.dp
            rule.waitForIdle()
            val beforeHasStrip = frameAndNumbers("before")
            if (!beforeHasStrip) {
                problem("bar strip at font $scale: the 8dp gap did NOT reproduce the strip, so the gap is not the cause")
            }

            // مانسيبش البار مفتوح لحد الاختبار اللي بعده
            BarTuning.bottomGap = 0.dp
            rule.waitForIdle()
        }
        finish("the strip under the bar")
    }
}

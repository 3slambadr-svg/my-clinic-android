package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith

/**
 * الشريط الفاتح اللي بيعدّي ورا صف أسماء التابات.
 *
 * اتشاف في إطارات كتير على مدى تلات ليالي ومحدش مسكه: مستطيل أفتح من الحباية،
 * بعرض الحباية كلها، على ارتفاع صف الأسماء بالظبط. الفحص ده بيقيسه بالأرقام بدل
 * ما يوصفه: بياخد خط بكسل فوق الحروف مباشرة (مكان الشريط) وخط تاني في صف
 * الأيقونات (مكان الحباية نفسها)، وبيقارن الوسيط — الوسيط مش المتوسط عشان
 * الحروف نفسها مش بتحرّك النتيجة.
 *
 * لو الفحص نجح، يعني الشريط مش موجود أو مش أفتح من الحباية، والفرق الحقيقي
 * بيبقى في اللوج عشان اللي بعدنا يشوف الرقم مش الحكم.
 */
@RunWith(AndroidJUnit4::class)
class BottomBarBandTest : LayoutTestBase() {

    private val five = setOf("الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد")

    private fun lum(c: Int): Int {
        val r = (c shr 16) and 0xFF
        val g = (c shr 8) and 0xFF
        val b = c and 0xFF
        return (r * 299 + g * 587 + b * 114) / 1000
    }

    private fun medianLine(bmp: Bitmap, y: Int, x0: Int, x1: Int): Int {
        val ys = (x0..x1 step 3)
            .filter { it in 0 until bmp.width }
            .map { lum(bmp.getPixel(it, y.coerceIn(0, bmp.height - 1))) }
            .sorted()
        return if (ys.isEmpty()) -1 else ys[ys.size / 2]
    }

    @Test
    fun theLabelRowIsNotALighterBandThanThePill() {
        val screen = "bottom bar band"
        setFontScale(1.0f)
        if (!tapTab("الرئيسية")) {
            problem("$screen: the home tab was not on screen, so the bar was never measured")
            finish(screen)
            return
        }
        rule.waitForIdle()
        Thread.sleep(400)
        val labels = flatten().filter { textOf(it) in five }
        if (labels.size < 5) {
            problem("$screen: found ${labels.size} of the five tab labels, so the row was not measured")
            finish(screen)
            return
        }
        val bmp = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) {
            problem("$screen: the screen could not be captured, so nothing about the band was measured")
            finish(screen)
            return
        }
        val top = labels.minOf { it.boundsInRoot.top }.toInt()
        val left = labels.minOf { it.boundsInRoot.left }.toInt()
        val right = labels.maxOf { it.boundsInRoot.right }.toInt()
        // فوق الحروف مباشرة = مكان الشريط. صف الأيقونات فوقه = الحباية نفسها.
        val yBand = top - 4
        val yPill = top - 26
        val band = medianLine(bmp, yBand, left, right)
        val pill = medianLine(bmp, yPill, left, right)
        log("BAND labelRow=$band pill=$pill delta=${band - pill} yBand=$yBand yPill=$yPill x=$left..$right")
        shot("bottom-bar-band")
        if (band < 0 || pill < 0) {
            problem("$screen: a sample line fell outside the frame, so the band was not measured")
        } else if (band - pill > 6) {
            problem(
                "$screen: the row behind the tab labels is ${band - pill} luminance units lighter " +
                    "than the pill above it — that is the pale band, and it is not the indicator's edge"
            )
        }
        finish(screen)
    }

    /**
     * **هل المؤشر موجود أصلاً؟** ده سؤال تاني غير «الزجاج مش باين».
     *
     * commitين غيّروا تعبئة الكبسولة وصفر بكسل اتغيّر في الشريط. الفحص ده بيقارن
     * سطوع خلية التاب المفتوح بخلية جنبه على نفس السطر: لو متساويين، البلاطة
     * مش مرسومة خالص — واللي بيتشاف على إنه «زجاج» هو شريط صف التسميات نفسه.
     */
    @Test
    fun theOpenTabHasAnIndicatorOfItsOwn() {
        val screen = "bottom bar indicator"
        setFontScale(1.0f)
        if (!tapTab("الرئيسية")) {
            problem("$screen: the home tab was not on screen, so the bar was never measured")
            finish(screen)
            return
        }
        rule.waitForIdle()
        Thread.sleep(400)
        val labels = flatten().filter { textOf(it) in five }
        if (labels.size < 5) {
            problem("$screen: found ${labels.size} of the five tab labels, so the row was not measured")
            finish(screen)
            return
        }
        val active = labels.firstOrNull { textOf(it) == "الرئيسية" }
        val other = labels.firstOrNull { textOf(it) == "الحجوزات" }
        if (active == null || other == null) {
            problem("$screen: «الرئيسية» or «الحجوزات» is not on the bar, so the two cells were not compared")
            finish(screen)
            return
        }
        val bmp = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) {
            problem("$screen: the screen could not be captured, so the indicator was not measured")
            finish(screen)
            return
        }
        val y = active.boundsInRoot.top.toInt() - 26
        val a = medianLine(bmp, y, active.boundsInRoot.left.toInt(), active.boundsInRoot.right.toInt())
        val b = medianLine(bmp, y, other.boundsInRoot.left.toInt(), other.boundsInRoot.right.toInt())
        log("INDICATOR y=$y active=«الرئيسية»:$a neighbour=«الحجوزات»:$b delta=${a - b}")
        shot("bottom-bar-indicator")
        if (a < 0 || b < 0) {
            problem("$screen: a sample line fell outside the frame, so the indicator was not measured")
        } else if (Math.abs(a - b) < 6) {
            problem(
                "$screen: the active cell and the cell next to it are the same luminance at the pill's row " +
                    "($a vs $b) — the indicator is not drawn, so what reads as «the glass» is the label " +
                    "row's own band and not a pill"
            )
        }
        finish(screen)
    }
}

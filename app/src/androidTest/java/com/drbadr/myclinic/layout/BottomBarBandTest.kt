package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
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

    /**
     * الثيم جزء من الرقم: قياس على بار فاتح مش زي قياس على بار غامق.
     * الاختبار بيثبّت الثيم بنفسه بدل ما يورث ثيم اختبار سبقه في نفس اللانة،
     * وبيرجّع الثيم اللي كان فيه عشان يتكتب مع الرقم في اللوج وفي اسم الحكم.
     */
    private fun pinDayMode(): String {
        if (!openDrawer()) return "unknown (the drawer did not open)"
        val offersDay = rule.onAllNodesWithText("الوضع النهاري").fetchSemanticsNodes().isNotEmpty()
        val was = if (offersDay) "night" else "day"
        if (offersDay) {
            tapDrawerRow("الوضع النهاري")
            rule.waitForIdle()
            Thread.sleep(600)
        }
        // الدرج لازم يتقفل قبل أي قياس على البار. صف «اقفل الآن» ممكن يكون بره الشاشة
        // عند 2.0 فالدوسة عليه بتضيع، والدرج بيفضل مفتوح — وساعتها البار مش على الشاشة
        // والحكم بيطلع «التاب مش موجود»، وده كلام عن المكان الغلط. فبنقفل، ولو الدرج
        // لسه مفتوح بنضغط «رجوع» (هو طبقة فوق الشاشة)، وبنتأكد قبل ما نكمل.
        for (attempt in 1..3) {
            tapDrawerRow("اقفل الآن")
            rule.waitForIdle()
            Thread.sleep(300)
            if (rule.onAllNodesWithText("خروج").fetchSemanticsNodes().isEmpty()) break
            pressBack()
            rule.waitForIdle()
            Thread.sleep(300)
        }
        return was
    }

    /**
     * البار على الشاشة فعلًا؟ ده الشرط الحقيقي، مش «الدرج مقفول»: «خروج» و«اقفل الآن»
     * موجودين كمان في شاشة الإعدادات والإشعارات، فالسؤال بيهم بيغلط. التاب النشط
     * بمساحة على الشاشة هو الدليل إن البار مرسوم ومش مغطّى.
     */
    private fun barIsVisible(): Boolean {
        val byText = rule.onAllNodesWithText("الرئيسية").fetchSemanticsNodes()
            .any { it.boundsInRoot.width > 1f && it.boundsInRoot.height > 1f }
        if (byText) return true
        return rule.onAllNodesWithContentDescription("الرئيسية").fetchSemanticsNodes()
            .any { it.boundsInRoot.width > 1f }
    }

    @Test
    fun theLabelRowIsNotALighterBandThanThePill() {
        val screen = "bottom bar band"
        setFontScale(1.0f)
        val themeWas = pinDayMode()
        if (!barIsVisible()) {
            problem("$screen: the bar is not on the screen after three attempts to close the drawer — nothing about the band was measured")
            finish("$screen [theme=day, was=$themeWas]")
            return
        }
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
        // الإحداثيات: boundsInWindow هي اللي الصورة بتتكلم بيها. boundsInRoot ناقصة
        // شريط الحالة، فكل قياس كان بيطلع شريط كامل فوق مكانه (اتقاس: ٤٨ بكسل
        // على ٣٢٠dpi، وهو نفسه ارتفاع شريط الحالة).
        val top = labels.minOf { it.boundsInWindow.top }.toInt()
        val bottom = labels.maxOf { it.boundsInWindow.bottom }.toInt()
        val left = labels.minOf { it.boundsInWindow.left }.toInt()
        val right = labels.maxOf { it.boundsInWindow.right }.toInt()
        // الشريط هو أسطع امتداد أفقي جوه البار. بنلاقيه بدل ما نفترض صفّه، وبنسجّل
        // صفّه وسُمكه بالبكسل وفرقه عن الصف اللي فوقه واللي تحته — عشان يتفرّق
        // شريط ٢٣ بكسل بحواف حادة من خط حد ٤ بكسل من غير ما حد يفتح الصورة.
        // الشريط بيدور حوالين صف الأسماء نفسه. البحث في الشريط كله بيلقط خط حد
        // ٣ بكسل فوق الحباية ويسمّيه شريط — وده اللي حصل على 2.0 في #297.
        // فالبحث الأساسي في صف الأسماء ± ٨، والأوسع بيتسجل جنبه للمقارنة.
        var bestY = -1
        var best = -1
        for (y in (top - 8)..(bottom + 8)) {
            val m = medianLine(bmp, y, left, right)
            if (m > best) { best = m; bestY = y }
        }
        var wideY = -1
        var wide = -1
        for (y in (top - 60)..(bottom + 24)) {
            val m = medianLine(bmp, y, left, right)
            if (m > wide) { wide = m; wideY = y }
        }
        var runTop = bestY
        var runBottom = bestY
        if (bestY >= 0) {
            while (runTop - 1 >= top - 60 && medianLine(bmp, runTop - 1, left, right) >= best - 2) runTop--
            while (runBottom + 1 <= bottom + 24 && medianLine(bmp, runBottom + 1, left, right) >= best - 2) runBottom++
        }
        val above = medianLine(bmp, runTop - 3, left, right)
        val below = medianLine(bmp, runBottom + 3, left, right)
        log(
            "BAND screen theme=day was=$themeWas run=${runTop}..${runBottom} height=${runBottom - runTop + 1}px " +
                "peak=$best above=$above below=$below deltaAbove=${best - above} deltaBelow=${best - below} " +
                "labels=${top}..${bottom} x=$left..$right widePeak=$wide@y=$wideY"
        )
        shot("bottom-bar-band")
        if (best < 0 || above < 0 || below < 0) {
            problem("$screen: a sample row fell outside the frame, so the band was not measured")
        } else if (best - above > 6 && best - below > 6) {
            problem(
                "$screen: a ${runBottom - runTop + 1}px band at y=$runTop..$runBottom is ${best - above} " +
                    "units lighter than the row above it and ${best - below} lighter than the row below it — " +
                    "that is the pale band, and it is not the indicator's edge"
            )
        }
        finish("$screen [theme=day, was=$themeWas]")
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
        val themeWas = pinDayMode()
        if (!barIsVisible()) {
            problem("$screen: the bar is not on the screen after three attempts to close the drawer — nothing about the band was measured")
            finish("$screen [theme=day, was=$themeWas]")
            return
        }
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
        val y = active.boundsInWindow.top.toInt() - 26
        val a = medianLine(bmp, y, active.boundsInWindow.left.toInt(), active.boundsInWindow.right.toInt())
        val b = medianLine(bmp, y, other.boundsInWindow.left.toInt(), other.boundsInWindow.right.toInt())
        log("INDICATOR screen theme=day was=$themeWas y=$y active=«الرئيسية»:$a neighbour=«الحجوزات»:$b delta=${a - b}")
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

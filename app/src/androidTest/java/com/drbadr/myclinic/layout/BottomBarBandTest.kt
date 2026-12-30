package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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
        // الثيم بيتثبّت من زرار البار العلوي، والدرج ما بيتفتحش خالص.
        //
        // قبل كده: الدرج بيتفتح، وبعد ما يظبّط الوضع النهاري بيدوس «اقفل الآن» —
        // والتطبيق بيتقفل. والشريط السفلي مابيترسمش والتطبيق مقفول (App.kt:1420:
        // `if (!state.locked) ClinicBottomBar`)، فالفحصين قاسوا شاشة قفل مافيهاش
        // تابات وقالوا «found 0 of the five tabs» (رن 52251680244، api34-font2).
        // الزرار العلوي بيعمل نفس الحاجة من غير قفل: وصفه بيسمّي الوضع اللي هيروح
        // له، فوجود «الوضع النهاري» معناه إن التطبيق في الوضع الليلي دلوقتي.
        val toDay = rule.onAllNodesWithContentDescription("الوضع النهاري").fetchSemanticsNodes()
        val was = if (toDay.isNotEmpty()) "night" else "day"
        if (toDay.isNotEmpty()) {
            rule.onAllNodesWithContentDescription("الوضع النهاري")[0].performClick()
            settleScreen("day mode")
        }
        return was
    }

    @Test
    fun theLabelRowIsNotALighterBandThanThePill() {
        val screen = "bottom bar band"
        setFontScale(1.0f)
        val themeWas = pinDayMode()
        if (!tapTab("الرئيسية")) {
            problem("$screen: the home tab was not on screen, so the bar was never measured")
            finish(screen)
            return
        }
        settleScreen(screen)
        // **خمس تابات، مش خمس تسميات.** على مقاسات الخط الكبيرة التصميم بيرسم تسمية
        // التاب النشط بس والباقي أيقونات — ده تصميم إسلام مش نقص، والفحص كان بيسقط
        // قبله ويقول «الشريط ماتقاسش» بدل ما يقيس. فالبوابة بقت على الخمس تابات
        // (كل واحدة contentDescription بتاعها اسمها)، والتسميات بتتسجل زي ما هي.
        val tabs = flatten().filter { n ->
            n.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it in five } == true
        }
        if (tabs.size < 5) {
            problem("$screen: found ${tabs.size} of the five tabs, so the row was not measured")
            finish(screen)
            return
        }
        val labels = flatten().filter { textOf(it) in five }
        if (labels.size < 5) {
            log(
                "BAND note: ${labels.size} of the five labels drawn — at a font scale above 1 the design " +
                    "draws the active label only, so the row is measured on the tabs"
            )
        }
        val row = labels.ifEmpty { tabs }
        // الثيم بيتغيّر بكسلات مش نصوص: `settleScreen` بتشوف الشجرة ساكنة والشفافية لسه
        // بتتحرك، وصورة في وسط التلاشي بتقيس لون مش موجود بعد ما التلاشي يخلص. الرقم
        // بيستنى البكسلات تسكن فعليًا، ولو ماسكنتش بيقول «ماتقاسش» بدل ما يحكم على الشريط
        // بلون نص الطريق.
        if (!awaitSteadyFrame(screen)) {
            problem(
                "$screen: the pixels were still changing when the band was measured — a capture " +
                    "taken mid-fade is not a colour verdict"
            )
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
        val top = row.minOf { it.boundsInWindow.top }.toInt()
        val bottom = row.maxOf { it.boundsInWindow.bottom }.toInt()
        // **بره الحباية أفقيًا** (قرار إسلام ٣٠/١٢، وكلامه ٢٢:١٥: «الكبسولة اللي فيها
        // الأيقونات تفضل زي ما هي من غير تعديل»). الحرف اللي كان بيتقاس هنا هو حرف
        // الحباية نفسه (١٫٢dp عند ٠٫٢٨) — تصميم مقبول، مش شريط. القياس جوه عرض الحباية
        // كان بيحسبه «شريط فاتح» بعد ما اللي تحته بقى خلفية التطبيق بدل شريط النظام
        // الفاتح. الشريط الحقيقي (لو رجع) بيعدّي بعرض الشاشة، فقياسه بره الحباية بيمسكه
        // وبيسيب حرف الحباية في حاله.
        val pill = rule.onNodeWithTag("bottom-bar-pill").fetchSemanticsNode().boundsInWindow
        val pillL = pill.left.toInt()
        val pillR = pill.right.toInt()
        val leftStrip = 2 to (pillL - 8)
        val rightStrip = (pillR + 8) to (bmp.width - 3)
        val left: Int
        val right: Int
        if ((leftStrip.second - leftStrip.first) >= (rightStrip.second - rightStrip.first)) {
            left = leftStrip.first; right = leftStrip.second
        } else {
            left = rightStrip.first; right = rightStrip.second
        }
        log("BAND note: measuring outside the pill, x=$left..$right (pill x=$pillL..$pillR)")
        // الشريط هو أسطع امتداد أفقي جوه البار. بنلاقيه بدل ما نفترض صفّه، وبنسجّل
        // صفّه وسُمكه بالبكسل وفرقه عن الصف اللي فوقه واللي تحته — عشان يتفرّق
        // شريط ٢٣ بكسل بحواف حادة من خط حد ٤ بكسل من غير ما حد يفتح الصورة.
        var bestY = -1
        var best = -1
        for (y in (top - 60)..(bottom + 24)) {
            val m = medianLine(bmp, y, left, right)
            if (m > best) { best = m; bestY = y }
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
                "labels=${top}..${bottom} x=$left..$right"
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
        if (!tapTab("الرئيسية")) {
            problem("$screen: the home tab was not on screen, so the bar was never measured")
            finish(screen)
            return
        }
        settleScreen(screen)
        // نفس القاعدة هنا: خمس تابات مطلوبة، والتسميات لو ظاهرة بتتقاس، ولو التصميم
        // مخبّيها على المقاس الكبير بنقيس الخليتين من التابات نفسها.
        val tabs = flatten().filter { n ->
            n.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it in five } == true
        }
        if (tabs.size < 5) {
            problem("$screen: found ${tabs.size} of the five tabs, so the row was not measured")
            finish(screen)
            return
        }
        val labels = flatten().filter { textOf(it) in five }
        fun cell(name: String) = labels.firstOrNull { textOf(it) == name }
            ?: tabs.firstOrNull { n ->
                n.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it == name } == true
            }
        val active = cell("الرئيسية")
        val other = cell("الحجوزات")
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

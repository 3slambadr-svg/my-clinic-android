package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.ui.LightPalette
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
        // ---- **من تحت الحباية لآخر الشاشة، من غير فراغ** (قرار إسلام ٣٠/١٢).
        // النافذة القديمة كانت بتقف عند أسفل التسميات + ٢٤px (≈١٢١٤)، وفحص الشريطين
        // بيبدأ عند ١٢٣٢ — يعني ١٢١٥–١٢٣١ ماكانش بيغطيها أي فحص، وهي بالظبط اللي تحت
        // الحباية. المدى هنا متصل: أول صف تحت الحباية، لآخر صف في الصورة.
        if (!awaitSteadyFrame(screen)) {
            problem(
                "$screen: the pixels were still changing when the strip was measured — a capture " +
                    "taken mid-fade is not a colour verdict"
            )
            finish(screen)
            return
        }
        val bmp = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) {
            problem("$screen: the screen could not be captured, so nothing under the capsule was measured")
            finish(screen)
            return
        }
        // **بره الحباية أفقيًا**: حرف الحباية (١٫٢dp عند ٠٫٢٨) تصميم مقبول، مش شريط،
        // فمابيتقاسش. الشريط الحقيقي بيعدّي بعرض الشاشة فبيبان بره الحباية عادي.
        val pill = rule.onNodeWithTag("bottom-bar-pill").fetchSemanticsNode().boundsInWindow
        val pillL = pill.left.toInt()
        val pillR = pill.right.toInt()
        val leftStrip = 2 to (pillL - 10)
        val rightStrip = (pillR + 10) to (bmp.width - 3)
        val left: Int
        val right: Int
        if ((leftStrip.second - leftStrip.first) >= (rightStrip.second - rightStrip.first)) {
            left = leftStrip.first; right = leftStrip.second
        } else {
            left = rightStrip.first; right = rightStrip.second
        }
        val firstY = (pill.bottom.toInt() + 1).coerceIn(0, bmp.height - 1)
        val lastY = bmp.height - 1
        val rowLuma = IntArray(lastY - firstY + 1) { medianLine(bmp, firstY + it, left, right) }
        // ---- **المقارنة بخلفية المحتوى اللي تحت الحباية، مش بخلفية الصفحة** (قرار ٣٠/١٢).
        // المحتوى بيعدّي تحت الشريط العايم بطلب الدكتور نفسه (٢٩/١٢)، فالصف اللي تحت
        // الحباية بيلوّنه الكارت اللي تحته — قياسه على خلفية الصفحة كان بيعتبر أي محتوى
        // «شريط فاتح». المسبار أثبت ده: المستطيل (39,2316..1041,2336) أعرض من الحباية
        // (94..987)، يعني مش حاجة الشريط بترسمها.
        // فالحكم بقى: الصف اللي تحت الحباية مايبقاش أفتح من الصف اللي تحته هو نفسه
        // (المحتوى) بأكتر من ٦ — أي «شريط» بيبان ليه لون مش موجود في المحتوى اللي تحته.
        // المحتوى اللي **فوق** الحباية هو نفس الكارت اللي بيعدّي تحتها — فده الأساس الصح.
        // (الصفوف تحت الشريط هي شريط النظام نفسه، فمقارنة الشريط بيها كانت بتقيس حاجة تانية.)
        val aboveFrom = (pill.top.toInt() - 90).coerceAtLeast(0)
        val aboveTo = (pill.top.toInt() - 8).coerceAtLeast(aboveFrom)
        val aboveRows = if (aboveTo > aboveFrom) (aboveFrom..aboveTo).map { medianLine(bmp, it, left, right) } else emptyList()
        val contentSorted = aboveRows.sorted()
        val bg = if (contentSorted.isEmpty()) -1 else contentSorted[contentSorted.size / 2]
        var maxL = -1
        var maxY = -1
        for (i in rowLuma.indices) {
            if (rowLuma[i] > maxL) { maxL = rowLuma[i]; maxY = firstY + i }
        }
        // **لون p.bg نفسه**: الشريط اللي الدكتور شافه كان (244,246,248) بالظبط — لون اللوحة.
        val pbg = LightPalette.bg
        val pbgR = (pbg.red * 255).toInt()
        val pbgG = (pbg.green * 255).toInt()
        val pbgB = (pbg.blue * 255).toInt()
        val sampleX = ((left + right) / 2).coerceIn(0, bmp.width - 1)
        var pbgRow = -1
        for (y in firstY..lastY) {
            val px = bmp.getPixel(sampleX, y)
            val r = (px shr 16) and 0xFF
            val g = (px shr 8) and 0xFF
            val b = px and 0xFF
            if (Math.abs(r - pbgR) <= 2 && Math.abs(g - pbgG) <= 2 && Math.abs(b - pbgB) <= 2) {
                pbgRow = y
                break
            }
        }
        log(
            "BAND under-pill theme=day was=$themeWas y=$firstY..$lastY rows=${lastY - firstY + 1} " +
                "max=$maxL at=${maxY}px contentBase=$bg delta=${maxL - bg} " +
                "pbg=$pbgR,$pbgG,$pbgB pbgRow=$pbgRow pillBottom=${pill.bottom.toInt()} x=$left..$right"
        )
        shot("bottom-bar-band")
        if (bg < 0 || maxL < 0) {
            problem("$screen: a sample row fell outside the frame, so the strip under the capsule was not measured")
        } else if (maxL - bg > 6) {
            problem(
                "$screen: row y=$maxY inside $firstY..$lastY is ${maxL - bg} units lighter than the " +
                    "content under it ($maxL vs $bg) — that is a pale strip under the capsule"
            )
        } else if (pbgRow >= 0) {
            problem(
                "$screen: row y=$pbgRow inside $firstY..$lastY is painted exactly with p.bg " +
                    "($pbgR,$pbgG,$pbgB) — a system bar band is showing through under the capsule"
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

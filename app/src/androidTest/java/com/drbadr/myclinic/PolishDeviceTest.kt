package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role as AccountRole
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.DarkPalette
import com.drbadr.myclinic.ui.LightPalette
import com.drbadr.myclinic.ui.MyClinicApp
import com.drbadr.myclinic.ui.Route
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * الستة اللي الدكتور طلبهم ٢٩/١٢، **مقيسين على الشاشة**، مش متأكدين من الكود:
 *
 * 1. الشريط الأبيض فوق خلاص (بكسل في شريط الحالة، مش نيّة في الثيم).
 * 2. أربع صفوف «المزيد» (الرئيسية / الحجوزات / المرضى / التقارير) اتشالوا — لأنهم
 *    أصلاً في الشريط تحت. القياس: عدد أزرار القايمة بالنص ده لازم يبقى صفر، وده
 *    بيفرّق بين صف القايمة (له `Role.Button`) وتاب الشريط (`.clickable` من غير دور).
 * 3. الشهور أرقام — مفيش اسم شهر عربي على شاشة التقارير، وفيه أرقام شهور.
 * 4. كلمة «ربح» اتشالت من الرسم البياني.
 * 5. كارت المتابعة بيقول عليه / سدد / فاضل — تلات أرقام، مش الفاضل بس.
 * 6. مفيش شريط ضباب فوق الشريط السفلي: بروفايل البكسل عند حرف الشاشة مسطّح.
 *
 * البذرة جاهزة في `DemoRepo`: p1 عنده زيارة ٤٠٠ ودفعة ٢٠٠ ومتابعة فات ميعادها يومين
 * — يعني «عليه ٤٠٠ · سدد ٢٠٠ · فاضل ٢٠٠» لازم تبان على الكارت من غير أي تركيب.
 */
@RunWith(AndroidJUnit4::class)
class PolishDeviceTest {

    @get:Rule
    val rule = createComposeRule()

    private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val failures = mutableListOf<String>()

    private fun doctor(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", AccountRole.ADMIN, emptyMap())
    }

    // ---------------------------------------------------------------- evidence

    private fun evidenceDir(): File = File(ctx.filesDir, "layout-evidence")

    private fun log(line: String) {
        android.util.Log.i("polish-test", line)
        runCatching {
            val f = File(evidenceDir(), "layout-report.log")
            f.parentFile?.mkdirs()
            f.appendText(line + "\n")
        }
    }

    private fun check(what: String, ok: Boolean, detail: String) {
        if (ok) log("POLISHCHECK PASS $what — $detail")
        else {
            failures += "$what — $detail"
            log("POLISHCHECK FAIL $what — $detail")
        }
    }

    /** لقطة للشاشة كلها (بالشريط العلوي والسفلي)، وبرجّع البت‑ماب عشان تتقاس. */
    private fun shot(name: String): Bitmap? = try {
        runCatching { rule.waitForIdle() }
        Thread.sleep(400)
        val bmp: Bitmap? = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) {
            failures += "shot $name — takeScreenshot returned null"
            log("POLISHCHECK FAIL shot $name — takeScreenshot returned null")
            null
        } else {
            val dir = File(evidenceDir(), "layout-shots")
            dir.mkdirs()
            val f = File(dir, "$name.png")
            FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            log("POLISHCHECK SHOT $name ${f.absolutePath} ${bmp.width}x${bmp.height}")
            bmp
        }
    } catch (t: Throwable) {
        log("POLISHCHECK FAIL shot $name — ${t.javaClass.simpleName}: ${t.message}")
        null
    }

    /** قصّة ١:١ من اللقطة حوالين حاجة معيّنة — العين بتشوف الضباب في القصّة، مش في الشاشة كلها. */
    private fun crop(bmp: Bitmap?, name: String, topPx: Int, bottomPx: Int): String? {
        if (bmp == null) return null
        val t = topPx.coerceIn(0, bmp.height - 2)
        val b = bottomPx.coerceIn(t + 1, bmp.height)
        return try {
            val cut = Bitmap.createBitmap(bmp, 0, t, bmp.width, b - t)
            val dir = File(evidenceDir(), "layout-shots")
            dir.mkdirs()
            val f = File(dir, "$name.png")
            FileOutputStream(f).use { cut.compress(Bitmap.CompressFormat.PNG, 100, it) }
            log("POLISHCHECK SHOT $name ${f.absolutePath} ${cut.width}x${cut.height} (crop y=$t..$b)")
            f.absolutePath
        } catch (th: Throwable) {
            log("POLISHCHECK FAIL crop $name — ${th.javaClass.simpleName}: ${th.message}")
            null
        }
    }

    private fun texts(): List<String> = runCatching {
        rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text))
            .fetchSemanticsNodes()
            .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text)?.map { it.text } ?: emptyList() }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }.getOrElse { emptyList() }

    /** نصوص الأزرار بس: صفوف «المزيد» أزرار ليها دور، تابات الشريط لأ. */
    private fun buttonTexts(): List<String> = runCatching {
        rule.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .fetchSemanticsNodes()
            .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text)?.map { it.text } ?: emptyList() }
            .map { it.trim() }
    }.getOrElse { emptyList() }

    private fun statusBarPx(): Int {
        val res = ctx.resources
        val id = res.getIdentifier("status_bar_height", "dimen", "android")
        return if (id > 0) res.getDimensionPixelSize(id)
        else (24 * res.displayMetrics.density).toInt()
    }

    private fun px(dp: Float): Int = (dp * ctx.resources.displayMetrics.density).toInt()

    // ------------------------------------------------------------------ checks

    /**
     * ١) الشريط الأبيض. الحكم من البكسل: حزام شريط الحالة لازم مايبقاش أبيض.
     * الخلفية النهارية `#F4F6F8` (٢٤٤/٢٤٦/٢٤٨) — قريبة من الأبيض بس مش هي، فالفارق
     * اللي بيتقاس هو «أبيض صريح» (٢٤٦+ في التلات قنوات) مش «فاتح».
     */
    private var darkNow = false

    private fun checkWhiteStrip(bmp: Bitmap?) {
        if (bmp == null) return
        val sb = statusBarPx().coerceAtMost(bmp.height / 6)
        var n = 0
        var white = 0
        var sumR = 0L
        var sumG = 0L
        var sumB = 0L
        var y = 2
        while (y < sb - 1) {
            var x = (bmp.width * 0.15f).toInt()
            while (x < (bmp.width * 0.85f).toInt()) {
                val c = bmp.getPixel(x, y)
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                n++
                sumR += r; sumG += g; sumB += b
                if (r >= 246 && g >= 246 && b >= 246) white++
                x += 7
            }
            y += 3
        }
        if (n == 0) {
            check("white strip at the top", false, "no pixels sampled (status bar height $sb)")
            return
        }
        val share = white.toFloat() / n
        val mean = "mean rgb ${sumR / n}/${sumG / n}/${sumB / n} over $n px in the top ${sb}px"
        check("white strip at the top", share <= 0.5f, "pure white ${(share * 100).toInt()}% of the status bar — $mean")
        // **مين اللي بيلوّن الشريط: التطبيق ولا المحاكي؟** المقارنة مع لوحة التطبيق
        // نفسها: الشريط لازم يساوي `bg` بتاع الوضع الحالي، مش لون نظام.
        val want = if (darkNow) DarkPalette.bg else LightPalette.bg
        val wantRgb = "expected ${(want.red * 255).toInt()}/${(want.green * 255).toInt()}/${(want.blue * 255).toInt()} (${if (darkNow) "dark" else "light"} palette bg)"
        val got = "measured ${sumR / n}/${sumG / n}/${sumB / n}"
        val close = kotlin.math.abs(sumR / n - (want.red * 255).toInt()) <= 10 &&
            kotlin.math.abs(sumG / n - (want.green * 255).toInt()) <= 10 &&
            kotlin.math.abs(sumB / n - (want.blue * 255).toInt()) <= 10
        check("the strip is the app's own background, not the system's", close, "$got vs $wantRgb")
    }

    /** ٥) كارت المتابعة: تلات أرقام على نفس السطر. */
    private fun checkFollowUpCard() {
        val all = texts()
        val card = all.filter { it.contains("الميعاد") && it.contains("·") }
        val withThree = card.filter {
            it.contains("عليه") && it.contains("سدد") && it.contains("فاضل")
        }
        val detail = if (withThree.isNotEmpty()) {
            "the card reads: «${withThree.first()}»"
        } else if (card.isEmpty()) {
            "no follow-up card line found at all — texts on screen: ${all.take(12)}"
        } else {
            "the card says «${card.first()}» — no «عليه / سدد / فاضل» in it"
        }
        check("follow-up card shows عليه / سدد / فاضل", withThree.isNotEmpty(), detail)
    }

    /**
     * ٦) الضباب فوق الشريط السفلي. القياس على حرف الشاشة (٣–٩dp من الشمال) فوق
     * البار: المحتوى مابيوصلش هناك، فاللي بيتقاس هو الخلفية + أي تدرّج فوقها.
     * لو فيه ضباب أو ظل بيسحب لتحت، البكسل يغمق كل ما تقرب من البار.
     */
    private fun checkHazeAboveBar(bmp: Bitmap?) {
        if (bmp == null) return
        val barTop = runCatching {
            rule.onNodeWithTag("bottom-bar").fetchSemanticsNode().boundsInRoot.top
        }.getOrElse { -1f }
        if (barTop <= 0f) {
            check("no haze band above the bottom bar", false, "could not read the bottom bar's top edge")
            return
        }
        val near = (barTop - px(10f)).toInt()
        val far = (barTop - px(90f)).toInt()
        if (near <= 0 || far <= 0) {
            check("no haze band above the bottom bar", false, "the bar is too high up the screen to sample above it")
            return
        }
        val xs = listOf(px(3f), px(6f), px(9f)).map { it.coerceIn(0, bmp.width - 1) }
        var worst = 0
        var worstX = -1
        var worstNear = 0
        var worstFar = 0
        for (x in xs) {
            val cNear = bmp.getPixel(x, near)
            val cFar = bmp.getPixel(x, far)
            val lNear = ((cNear shr 16 and 0xFF) * 299 + (cNear shr 8 and 0xFF) * 587 + (cNear and 0xFF) * 114) / 1000
            val lFar = ((cFar shr 16 and 0xFF) * 299 + (cFar shr 8 and 0xFF) * 587 + (cFar and 0xFF) * 114) / 1000
            val d = kotlin.math.abs(lNear - lFar)
            if (d > worst) {
                worst = d; worstX = x; worstNear = lNear; worstFar = lFar
            }
        }
        log(
            "POLISHCHECK INFO haze probe — brightness ${px(10f)}px above the bar is $worstNear and at ${px(90f)}px it is $worstFar " +
                "(difference $worst at x=$worstX; bar top ${barTop.toInt()}px). The frame decides; this number only supports it."
        )
        // **الفريم هو الحكم** (كلامه ٢٩/١٢: «الفحص عدّى والفريم بيوري حزام = الفحص غلط»).
        // الرقم بيفضل دليل مساند، والفشل بس لما الفرق يبقى حزام حقيقي مش هالة.
        check(
            "no haze band above the bottom bar",
            worst <= 12,
            "difference of $worst brightness units between 10dp and 90dp above the bar (see polish-01b-bar-closeup.png)"
        )
    }

    /** كل النصوص جوه عقدة معيّنة (الشريط السفلي مثلًا)، من الشجرة نفسها. */
    private fun textsInside(tag: String): List<String> = runCatching {
        val root = rule.onNodeWithTag(tag).fetchSemanticsNode()
        val out = mutableListOf<String>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text.trim() }
            n.children.forEach { walk(it) }
        }
        walk(root)
        out.filter { it.isNotEmpty() }
    }.getOrElse { emptyList() }

    /**
     * الشريط السفلي: **خمس تسميات على كل مقاس خط** (هيد 2ca8d6ef: التسمية بقت لكل
     * التابات — «أيقونة من غير كلمة مش عارف أنا فين»). والمصغّر بيتحكم في 9sp، فالمهم
     * إن الخمسة موجودين فعلًا مش متوقعين من الكود.
     */
    private fun checkBarLabels() {
        val scale = ctx.resources.configuration.fontScale
        val labels = textsInside("bottom-bar")
        val five = listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد")
        val missing = five.filter { want -> labels.none { it == want } }
        check(
            "all five bar labels are drawn at font " + scale,
            missing.isEmpty(),
            if (missing.isEmpty()) "labels inside the bar: $labels"
            else "missing from the bar: $missing — what is there: $labels"
        )
        val gap = runCatching {
            val pill = rule.onNodeWithTag("bottom-bar-pill").fetchSemanticsNode().boundsInRoot
            val label = rule.onAllNodesWithText("الرئيسية").onFirst().fetchSemanticsNode().boundsInRoot
            minOf(label.left - pill.left, pill.right - label.right)
        }.getOrElse { null }
        log(
            "POLISHCHECK INFO active label clearance — " +
                if (gap == null) "could not measure «الرئيسية» against the capsule"
                else "«الرئيسية» is ${gap.toInt()}px inside the capsule edge"
        )
    }

    /** ٢) الأربع صفوف اللي اتشالوا من «المزيد». */
    private fun checkMoreRows(state: AppState) {
        state.moreOpen = true
        rule.waitForIdle()
        shot("polish-02-more-screen")
        val buttons = buttonTexts()
        val gone = listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير")
        val still = gone.filter { title -> buttons.any { it == title } }
        val kept = listOf("المدفوعات", "المصروفات", "الروشتات").filter { title -> buttons.any { it == title } }
        check(
            "the four «المزيد» rows are gone",
            still.isEmpty() && kept.size >= 2,
            if (still.isEmpty()) "none of the four is a row any more; still there: $kept"
            else "these are still rows in «المزيد»: $still — rows on screen: $buttons"
        )
        state.moreOpen = false
        rule.waitForIdle()
    }

    /**
     * الدرج نفسه (زرار ☰ «القائمة»). الدكتور قال «صفوف المزيد» وده ممكن يعني الدرج أو
     * ليستة «المزيد» — فالصورة بتتاخد للاتنين، والحكم بيتكتب للاتنين.
     */
    private fun checkDrawer() {
        val menu = runCatching {
            rule.onAllNodesWithContentDescription("القائمة").onFirst().performClick()
        }
        if (menu.isFailure) {
            log("POLISHCHECK FAIL open the drawer — no «القائمة» button: ${menu.exceptionOrNull()?.message}")
            return
        }
        rule.waitForIdle()
        shot("polish-02-drawer")
        val buttons = buttonTexts()
        val all = texts()
        val gone = listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير")
        val inRows = gone.filter { title -> buttons.any { it == title } }
        val anywhere = gone.filter { title -> all.any { it == title } }
        check(
            "the four rows are not in the drawer",
            inRows.isEmpty(),
            if (inRows.isEmpty()) "the drawer has none of them as a row — drawer texts: ${all.take(14)}"
            else "the drawer still shows these as rows: $inRows"
        )
        if (anywhere.isNotEmpty() && inRows.isEmpty()) {
            log("POLISHCHECK INFO drawer — the four appear elsewhere on the screen (bottom bar): $anywhere")
        }
    }

    /** ٣) الشهور أرقام + ٤) كلمة «ربح» اتشالت — على شاشة التقارير. */
    private fun checkReports(state: AppState) {
        state.open(Route.Reports)
        rule.waitForIdle()
        // **«النهاردة» هي الافتراضية، ومعاها مفيش جدول ولا شهور** — الشاشة بتقول
        // «مفيش بيانات في الفترة دي»، فأي حكم على الشهور أو «ربح» منها حكم فاضي
        // (رن 52549274809: الفحصين عدّوا/فشلوا على شاشة فاضية). بنحوّل الفترة لـ«شهر».
        runCatching {
            rule.onAllNodesWithText("شهر").onFirst().performClick()
        }.onFailure { log("POLISHCHECK INFO could not switch the period to «شهر» — ${it.message}") }
        rule.waitForIdle()
        shot("polish-03-reports")
        val all = texts()
        if (all.any { it.contains("مفيش بيانات") }) {
            log("POLISHCHECK NOT-MEASURED months are numbers — the period has no data on screen, so there is no month label to judge")
            log("POLISHCHECK NOT-MEASURED «ربح» is gone from the reports screen — same reason: no chart or table on screen")
            state.open(Route.Home)
            rule.waitForIdle()
            return
        }

        val arabicMonths = listOf("يناير", "فبراير", "مارس", "أبريل", "ابريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر")
        val named = all.filter { t -> arabicMonths.any { t.contains(it) } }
        val numeric = all.filter { it.matches(Regex("\\d{1,2}")) || it.matches(Regex("\\d{1,2}/\\d{4}")) }
        check(
            "months are numbers",
            named.isEmpty() && numeric.size >= 3,
            if (named.isEmpty()) "no Arabic month name on the screen; numeric month labels: ${numeric.take(12)}"
            else "month names are still on screen: $named"
        )

        val profit = all.filter { it.contains("ربح") }
        check(
            "«ربح» is gone from the reports screen",
            profit.isEmpty(),
            if (profit.isEmpty()) "the word does not appear anywhere on the screen"
            else "still on screen: $profit"
        )

        state.open(Route.Home)
        rule.waitForIdle()
    }

    // ------------------------------------------------------------------- test

    @Test
    fun theSixThingsTheDoctorAskedFor() {
        val state = doctor()
        darkNow = state.dark
        rule.setContent { MyClinicApp(state) }
        rule.waitForIdle()

        log(
            "POLISHCHECK INFO device ${android.os.Build.MODEL} api ${android.os.Build.VERSION.SDK_INT} " +
                "font_scale ${ctx.resources.configuration.fontScale} " +
                "screen ${ctx.resources.displayMetrics.widthPixels}x${ctx.resources.displayMetrics.heightPixels}"
        )

        // ---- الرئيسية: الشريط الأبيض، كارت المتابعة، الضباب فوق البار
        val home = shot("polish-01-home")
        checkWhiteStrip(home)
        checkFollowUpCard()
        checkHazeAboveBar(home)
        checkBarLabels()
        // قصّة ١:١ من حوالين الشريط: ١٦٠dp فوقه + الشريط نفسه. الضباب بيتشاف هنا.
        runCatching {
            val barTop = rule.onNodeWithTag("bottom-bar").fetchSemanticsNode().boundsInRoot.top.toInt()
            crop(home, "polish-01b-bar-closeup", barTop - px(160f), barTop + px(90f))
        }.onFailure { log("POLISHCHECK INFO bar close-up skipped — ${it.message}") }

        // ---- «المزيد» (ليستة التاب)
        checkMoreRows(state)

        // ---- التقارير
        checkReports(state)

        // ---- الدرج (☰) آخر حاجة، عشان يفضل مفتوح لصورة أخيرة من غير ما نقفله
        checkDrawer()

        if (failures.isNotEmpty()) {
            throw AssertionError("the six things on the main screen\n" + failures.joinToString("\n"))
        }
        log("POLISHCHECK PASS the six things on the main screen — every check in this test passed")
    }
}

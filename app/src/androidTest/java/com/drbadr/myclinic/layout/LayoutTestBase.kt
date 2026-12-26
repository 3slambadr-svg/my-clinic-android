package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.MainActivity
import com.drbadr.myclinic.TapInWindow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import java.io.File
import java.io.FileOutputStream

/**
 * Plumbing for the Arabic / extreme-layout tests.
 *
 * Every judgement comes from outside the app's own code: the semantics tree it
 * published (bounds, text, and the TextLayoutResult the app actually drew) plus a
 * screenshot at the moment of the claim.
 *
 * - "clipped" means the paragraph did not fit the box it was given
 *   (`didOverflowWidth` / `didOverflowHeight` / a line ellipsized), not that a
 *   node looks narrow.
 * - "off the screen" means the node's bounds leave the app window.
 * - text is read from the UNMERGED tree, because a merged row keeps the texts of
 *   its children but only one layout result, and a check that silently reads no
 *   layout is a check that always passes. Clicks use the merged tree, because
 *   that is where the click action lives.
 *
 * Device configuration (font scale, screen size) is set with `settings` / `wm`
 * from the instrumentation shell and put back in [restoreDevice]: a test that
 * leaves a lane at font scale 2.0 poisons every test after it.
 */
private const val TAG = "layout-test"

abstract class LayoutTestBase {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val problems = mutableListOf<String>()
    private val skips = mutableListOf<String>()
    private var touchedDevice = false

    protected fun log(line: String) {
        Log.i(TAG, line)
        runCatching {
            val f = logFile()
            f.parentFile?.mkdirs()
            f.appendText(line + "\n")
        }.onFailure {
            // آخر خط دفاع: لو الملف نفسه مااتكتبش، اللوجكات لازم تقول ليه وفين.
            Log.e(TAG, "cannot write ${logFile().absolutePath}: ${it.message}")
        }
    }

    /**
     * فين اللوج والصور: جوه مجلد التطبيق **الداخلي**، مش الخارجي.
     *
     * ليه: أول تشغيل وصّل الصور أخيراً (run 51739407978) وسحب `adb pull` رجع
     * «failed to stat remote object .../files/layout-shots: No such file or directory»
     * — المجلد الخارجي مكانش موجود أصلاً، فالتشغيل كله رجع بأسماء حمرا من غير رقم واحد.
     * المجلد الداخلي موجود دايماً في نسخة debuggable، و`adb exec-out run-as` بيقدر يقراه.
     */
    private fun evidenceDir(): File = File(
        InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "layout-evidence"
    )

    private fun logFile(): File = File(evidenceDir(), "layout-report.log")

    private fun shotsDir(): File = File(evidenceDir(), "layout-shots")

    protected fun problem(what: String) {
        problems += what
        log("LAYOUTCHECK FAIL $what")
    }

    /**
     * خطوة ماتمتّش. الافتراضي إنها **لازمة**: لو ماكانتش حصلت، مفيش قياس، و«مفيش قياس»
     * مش أخضر. قبل كده كل تخطي كان بيتكتب في [skips] و`finish` بتعدّي طول ما مفيش
     * problems — فلانة بتفشل في إعداد الجهاز كانت بتخلّي السويت كله أخضر من غير قياس واحد.
     * `required = false` للخطوات الاختيارية بس (خط أساس لمقارنة، أو خطوة المتصل بيقول
     * حكمها بنفسه).
     */
    protected fun skippedStep(what: String, why: String, required: Boolean = true) {
        if (required) {
            problems += "prerequisite not met: $what — $why"
            log("LAYOUTCHECK FAIL (prerequisite) $what — $why")
        } else {
            skips += "$what — $why"
            log("LAYOUTCHECK SKIP $what — $why")
        }
    }

    /** Every @Test ends here: the failures are collected, then thrown together. */
    protected fun finish(what: String) {
        if (problems.isEmpty()) {
            log("LAYOUTCHECK PASS $what" + if (skips.isEmpty()) "" else " (skipped: ${skips.joinToString("; ")})")
        } else {
            throw AssertionError(
                what + "\n" + problems.joinToString("\n") +
                    if (skips.isEmpty()) "" else "\nskipped: " + skips.joinToString("; ")
            )
        }
    }

    // ------------------------------------------------------------------ device

    /** أمر شل: الفشل مش سترينج فاضي — المتصل لازم يقرر يعني إيه. */
    protected fun shell(cmd: String): Result<String> = try {
        val pfd = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(cmd)
        Result.success(ParcelFileDescriptor.AutoCloseInputStream(pfd).use { it.readBytes().toString(Charsets.UTF_8) })
    } catch (t: Throwable) {
        log("shell failed: $cmd -> ${t.message}")
        Result.failure(t)
    }

    protected fun config() = rule.activity.resources.configuration

    protected fun screenDp(): String = "${config().screenWidthDp}x${config().screenHeightDp}dp"

    /** نتيجة قراءة نافذة التطبيق: مقاسة، أو لسه ماتحطّتش، أو القراءة نفسها فشلت. */
    sealed interface WindowRead {
        data class Measured(val w: Int, val h: Int) : WindowRead
        data object NotLaidOut : WindowRead
        data class ReadFailed(val why: String) : WindowRead
    }

    /**
     * نافذة التطبيق بالبكسل — اللي «على الشاشة» بيتقاس عليها.
     *
     * قبل كده: `runCatching { decorView.width }.getOrDefault(0)`، ولو طلع صفر بترجع
     * `displayMetrics` — يعني الشاشة كلها بدل النافذة، من غير أي علامة في اللوج. وده
     * بيغيّر موضوع القياس في السر: `offscreen()` تعتبر اللي تحت شريط التنقل «جوّه»،
     * و`reachRow()` تعد صف الدرج تحت الشريط «ظاهر» فتتخطى السحب وتقيس على ارتفاع أكبر.
     * دلوقتي: صفر = لسه ماتحطّتش (بنستنى ٥ ثواني)، والاستثناء = فشل بيتقال، ومفيش بديل
     * بياخد مكان القياس.
     */
    protected fun window(): WindowRead {
        var failure: String? = null
        fun read(): Pair<Int, Int>? = try {
            rule.activity.window.decorView.width to rule.activity.window.decorView.height
        } catch (t: Throwable) {
            failure = t.message ?: t.javaClass.simpleName
            null
        }
        val first = read()
        val firstFailure = failure
        if (firstFailure != null) return WindowRead.ReadFailed(firstFailure)
        if (first != null && first.first > 0 && first.second > 0) {
            return WindowRead.Measured(first.first, first.second)
        }
        val deadline = System.currentTimeMillis() + 5_000
        while (System.currentTimeMillis() < deadline) {
            Thread.sleep(100)
            runCatching { rule.waitForIdle() }
            val again = read()
            val againFailure = failure
            if (againFailure != null) return WindowRead.ReadFailed(againFailure)
            if (again != null && again.first > 0 && again.second > 0) {
                return WindowRead.Measured(again.first, again.second)
            }
        }
        val dm = rule.activity.resources.displayMetrics
        log(
            "WINDOW NOT LAID OUT after 5s: decorView is still 0x0. displayMetrics=" +
                "${dm.widthPixels}x${dm.heightPixels}px was NOT used in its place — anything " +
                "measured against the window on this screen has no verdict."
        )
        return WindowRead.NotLaidOut
    }

    /** النافذة، أو null مع فشل صريح. اللي بيقيس لازم يتعامل مع الـnull. */
    protected fun windowPxOrFail(what: String): Pair<Int, Int>? = when (val w = window()) {
        is WindowRead.Measured -> w.w to w.h
        WindowRead.NotLaidOut -> {
            problem("$what: the app window was never laid out (decorView 0x0 for 5s), so nothing here was measured")
            null
        }
        is WindowRead.ReadFailed -> {
            problem("$what: reading the app window failed (${w.why}), so nothing here was measured")
            null
        }
    }

    protected fun setFontScale(scale: Float): Boolean {
        touchedDevice = true
        shell("settings put system font_scale $scale").onFailure {
            problem("font scale $scale: the shell command failed (${it.message})")
        }
        Thread.sleep(1200)
        runCatching { rule.activityRule.scenario.recreate() }
        rule.waitForIdle()
        val applied = config().fontScale
        log("FONT requested=$scale applied=$applied screen=${screenDp()} window=${window()}")
        if (kotlin.math.abs(applied - scale) > 0.05f) {
            skippedStep("font scale $scale", "the device reports $applied")
            return false
        }
        return true
    }

    /** A screen size in dp, forced with `wm size` + `wm density`, so the check does
     *  not depend on which device profile the lane happens to boot. */
    protected fun setScreenDp(widthDp: Int, heightDp: Int, densityDpi: Int = 320): Boolean {
        touchedDevice = true
        shell("wm size ${widthDp * densityDpi / 160}x${heightDp * densityDpi / 160}").onFailure {
            problem("screen ${widthDp}x${heightDp}dp: `wm size` failed (${it.message})")
        }
        shell("wm density $densityDpi").onFailure {
            problem("screen ${widthDp}x${heightDp}dp: `wm density` failed (${it.message})")
        }
        Thread.sleep(2500)
        runCatching { rule.activityRule.scenario.recreate() }
        rule.waitForIdle()
        log("SCREEN requested=${widthDp}x${heightDp}dp@${densityDpi} applied=${screenDp()} density=${config().densityDpi} font=${config().fontScale} window=${window()}")
        if (config().screenWidthDp != widthDp || config().screenHeightDp != heightDp) {
            skippedStep("screen ${widthDp}x${heightDp}dp", "the device reports ${screenDp()}")
            return false
        }
        return true
    }

    @Before
    fun waitForHome() {
        if (waitForText("طابور النهاردة", 25_000)) return
        // لان شغّل اختبارات القفل الأول بيسيب التطبيق على شاشة القفل، وساعتها كل
        // اختبار تخطيط بيتخطى — والتخطي بيتقارا أخضر. الباسورد بتاع نسخة العرض
        // موثّق (docs/ACCEPTANCE.md، test1234) ومالوش علاقة بحساب الدكتور.
        unlockIfNeeded()
        if (!waitForText("طابور النهاردة", 10_000)) {
            // من غير الشاشة الرئيسية مفيش قياس — وده كان بيتكتب في اللوج وبس.
            problem("the home screen never appeared, so nothing on it was measured; the screen reads: " + allTexts().take(20))
        }
    }

    private fun unlockIfNeeded() {
        if (allTexts().none { it.contains("مقفول") }) return
        log("LOCK the app is locked; going through the password route")
        clickText("دخول بالباسورد")
        runCatching {
            val fields = rule.onAllNodes(hasSetTextAction())
            if (fields.fetchSemanticsNodes().isNotEmpty()) {
                fields[0].performClick()
                fields[0].performTextInput("test1234")
                rule.waitForIdle()
            }
        }
        for (label in listOf("دخول", "تأكيد", "فتح", "متابعة")) {
            if (clickText(label)) break
        }
        rule.waitForIdle()
    }

    @After
    fun restoreDevice() {
        if (!touchedDevice) return
        shell("settings put system font_scale 1.0").onFailure { log("restore font_scale failed: ${it.message}") }
        shell("wm size reset").onFailure { log("restore wm size failed: ${it.message}") }
        shell("wm density reset").onFailure { log("restore wm density failed: ${it.message}") }
        Thread.sleep(1500)
        runCatching { rule.activityRule.scenario.recreate() }
    }

    // ------------------------------------------------------------------ shots

    /**
     * A screenshot plus what is drawn on it.
     *
     * The name carries the font scale and the screen size, so two lanes can never
     * hand the same filename to two different pictures, and a sidecar `.json` next
     * to the PNG lists every text with its pixel bounds. That is what lets the
     * readability review measure contrast on THESE pictures instead of rendering
     * its own: the box of each word is known, and so is the background it sits on.
     */
    protected fun shot(name: String): String? = try {
        val bmp: Bitmap? = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) {
            log("SHOT $name FAILED: takeScreenshot returned null")
            null
        } else {
            val dir = shotsDir()
            dir.mkdirs()
            val full = name + "-f" + config().fontScale + "-" + screenDp()
            val f = File(dir, full + ".png")
            FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            writeSidecar(File(dir, full + ".json"), full, bmp.width, bmp.height)
            log("SHOT $full ${f.absolutePath} ${bmp.width}x${bmp.height}")
            f.absolutePath
        }
    } catch (t: Throwable) {
        log("SHOT $name FAILED: ${t.message}")
        null
    }

    private fun writeSidecar(target: File, name: String, w: Int, h: Int) {
        val nodes = flatten().filter { textOf(it).isNotBlank() }
        val texts = nodes.joinToString(",") { n ->
            val b = n.boundsInRoot
            "{\"text\":\"" + jsonEscape(textOf(n)) + "\",\"bounds\":[" +
                "${b.left.toInt()},${b.top.toInt()},${b.right.toInt()},${b.bottom.toInt()}]}"
        }
        val body = "{\"shot\":\"" + jsonEscape(name) + "\",\"screen\":\"" + screenDp() +
            "\",\"font\":" + config().fontScale + ",\"density\":" + config().densityDpi +
            ",\"window\":[$w,$h],\"texts\":[" + texts + "]}"
        runCatching { target.writeText(body) }
        log("SHOTSIDECAR $name ${target.absolutePath} texts=${nodes.size}")
    }

    private fun jsonEscape(s: String): String =
        s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ")

    // ------------------------------------------------------------ the screen

    /** All roots: the app window and any dialog on top of it. */
    protected fun roots(unmerged: Boolean = true): List<SemanticsNode> = runCatching {
        rule.onAllNodes(isRoot(), useUnmergedTree = unmerged).fetchSemanticsNodes()
    }.getOrDefault(emptyList())

    protected fun flatten(unmerged: Boolean = true): List<SemanticsNode> {
        val out = mutableListOf<SemanticsNode>()
        fun walk(n: SemanticsNode) {
            out.add(n)
            n.children.forEach { walk(it) }
        }
        roots(unmerged).forEach { walk(it) }
        return out
    }

    protected fun textOf(n: SemanticsNode): String =
        n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()

    protected fun allTexts(): List<String> =
        flatten().map { textOf(it) }.filter { it.isNotBlank() }

    protected fun waitForText(label: String, timeoutMs: Long = 10_000): Boolean = runCatching {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithText(label, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
    }.isSuccess

    protected fun waitForTag(tag: String, timeoutMs: Long = 10_000): Boolean = runCatching {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }.isSuccess

    protected fun clickText(label: String): Boolean {
        val all = rule.onAllNodesWithText(label)
        if (all.fetchSemanticsNodes().isEmpty()) {
            skippedStep("tap «$label»", "not on this screen", required = false)
            return false
        }
        return runCatching {
            // اللي بندوس عليه ممكن يكون صف في الدرج، والدرج بيتسحب (Shell.kt:581). الحارس
            // المشترك بيسحب الأول ويتأكد إن نقطة الدوس جوه روت قبل ما يدوس.
            TapInWindow.tap(rule, "tap «$label»", all[0])
            true
        }.getOrElse {
            // a label behind the keyboard or behind another window is not a click
            log("TAP «$label» failed: ${it.message}")
            false
        }
    }

    /**
     * A bottom-bar tab. The bar sits lowest on the screen, and the drawer (which
     * carries the same words) only composes its labels while it is open, so "the
     * lowest node with this text" is the tab.
     */
    protected fun tapTab(label: String): Boolean {
        val all = rule.onAllNodesWithText(label)
        val nodes = all.fetchSemanticsNodes()
        if (nodes.isEmpty()) {
            skippedStep("tab «$label»", "no node with that text", required = false)
            return false
        }
        val i = nodes.indices.maxByOrNull { nodes[it].boundsInRoot.bottom }!!
        log("TAP tab «$label» #$i/${nodes.size} bounds=${nodes[i].boundsInRoot}")
        all[i].performClick()
        rule.waitForIdle()
        return true
    }

    /** The drawer opens from the hamburger; in RTL it hangs off the right edge. */
    protected fun openDrawer(): Boolean {
        val ok = runCatching {
            rule.onNodeWithContentDescription("القائمة").performClick()
            true
        }.getOrDefault(false)
        if (!ok) {
            skippedStep("open the drawer", "no «القائمة» button", required = false)
            return false
        }
        rule.waitForIdle()
        Thread.sleep(800) // the sheet widens, then the labels fade in
        rule.waitForIdle()
        return waitForText("خروج", 6_000)
    }

    protected fun tapDrawerRow(label: String): Boolean {
        val all = rule.onAllNodesWithText(label)
        val nodes = all.fetchSemanticsNodes()
        if (nodes.isEmpty()) {
            skippedStep("drawer row «$label»", "not in the drawer", required = false)
            return false
        }
        val i = nodes.indices.maxByOrNull { nodes[it].boundsInRoot.left }!!
        log("TAP drawer «$label» #$i/${nodes.size} bounds=${nodes[i].boundsInRoot}")
        // الصف ممكن يكون تحت الشاشة في درج بيتزحلق. الدوسة على عقدة برّه الشاشة بتضيع
        // بصمت، والاختبار يفتكر إنه داس — وده بالظبط اللي حصل مع «الوضع الليلي»:
        // الصف اتلقى، والدوسة مشيت، والثيم مابدّلش.
        runCatching { all[i].performScrollTo() }
        rule.waitForIdle()
        // الحارس بقى في `TapInWindow`: بيسحب، وبيتأكد إن نقطة الدوس جوه روت، وبعدها
        // بيدوس. الحارس هنا مش للصف ده بس: أي صف درج يقع تحت الشاشة كان هيعدّي بصمت،
        // والاختبار يفتكر إنه داس ووصل.
        return runCatching {
            TapInWindow.tap(rule, "drawer row «$label»", all[i])
            true
        }.getOrElse {
            problem(it.message ?: "drawer row «$label»: the tap did not land")
            false
        }
    }

    protected fun fromDrawer(row: String): Boolean {
        if (!openDrawer()) return false
        if (!tapDrawerRow(row)) return false
        rule.waitForIdle()
        return true
    }

    protected fun clickTextContains(part: String): Boolean {
        val all = rule.onAllNodesWithText(part, substring = true)
        val nodes = all.fetchSemanticsNodes()
        // the search field now holds the same text; it is not the row to tap
        val candidates = nodes.indices.filter { !nodes[it].config.contains(SemanticsActions.SetText) }
        if (candidates.isEmpty()) {
            skippedStep("tap the row containing «$part»", "not on the screen", required = false)
            return false
        }
        val i = candidates.minByOrNull { nodes[it].boundsInRoot.height }!!
        // نفس السبب: الصف ممكن يكون جوه حاجة بتتسحب.
        return runCatching {
            TapInWindow.tap(rule, "tap the row containing «$part»", all[i])
            true
        }.getOrElse {
            log("TAP row «$part» failed: ${it.message}")
            false
        }
    }

    protected fun pressBack() {
        runCatching { rule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() } }
        rule.waitForIdle()
    }

    // ------------------------------------------------------- text judgement

    protected fun layoutOfNode(n: SemanticsNode): TextLayoutResult? = runCatching {
        val action = n.config.getOrNull(SemanticsActions.GetTextLayoutResult) ?: return null
        val out = mutableListOf<TextLayoutResult>()
        action.action?.invoke(out)
        out.firstOrNull()
    }.getOrNull()

    /**
     * Did the app have to cut this text? `didOverflowWidth` / `didOverflowHeight`
     * are set when the paragraph did not fit the box it was given, and
     * `isLineEllipsized` when a line ends in an ellipsis. Either is a clipped
     * label, whatever the node's own bounds say.
     */
    protected fun clipped(n: SemanticsNode): String? {
        // العقدة اللي مش متحطّة (0x0) مالها ليّاوت يتقيّم: الصف تحت الشريط أو تحت
        // الطية، مش مكسور. من غير السطرين دول تشغيل واحد طلّع 644 «مقطوع» فيهم
        // «0» و«3»، وده اللي بيخلّي رقم أي مسح كلام فاضي.
        val nb = n.boundsInRoot
        if (nb.width < 1f || nb.height < 1f) return null
        val layout = layoutOfNode(n) ?: return null
        // صندوق بعرض صفر معناه إن الليّاوت اتقرا قبل ما يتقاس: برضه مالوش حكم.
        if (layout.size.width <= 0) return null
        val text = textOf(n)
        val ellipsized = (0 until layout.lineCount).any { layout.isLineEllipsized(it) }
        // مفيش مقارنة بين paragraphW و boxW في الحكم، والأرقام بتتطبع كدليل.
        // الأرقام اللي اترصدت فعلاً:
        //  - على 393x777dp عند 2.0: «الرئيسية» 181px في صندوق 178px (٣ بكسل زيادة)
        //    و«الحجوزات» 180px في صندوق 179px (١ بكسل زيادة) — مش متساويين، ودول
        //    الاتنين اللي اتقصّوا فعلاً، والزيادة بكام بكسل (حالة التصغير).
        //  - على 384x592dp: «المرضى» و«التقارير» و«المزيد» عقدهم 119 و111 و90
        //    وparagraphW = 131 للثلاثة — يعني paragraphW هو القيد اللي الفقرة
        //    اتحطت فيه مش عرض النص. علشان كده المقارنة كانت بتعدّ التلاتة دول
        //    مقطوعين وهما فاضل فيهم مكان.
        // الحكم على الأعلام اللي الكومبوزر بيرفعها، والرسالة بتطبعها كلها عشان
        // أي حد يشوف بنفسه أي علم اللي رفع — مش يستنتج من مقارنة من عندنا.
        // didOverflowWidth بيتطبع في $flags كدليل، بس مش داخل في الحكم: بيتقفل من
        // أول قياس قبل ما الحجم يستقر، فبقى true على تسمية بتسع خليتها — «المزيد»
        // 90px في خلية 131 رجّعت true وهي فاضل فيها 41px، وعدّاد TRUNCATED كان
        // 229 كلهم الفلاج ده. اللي بيحكم: ellipsized (تقطيع حقيقي) وdidOverflowHeight.
        val flags = "flags overflowW=${layout.didOverflowWidth} overflowH=${layout.didOverflowHeight} " +
            "lines=${layout.lineCount} ellipsized=$ellipsized " +
            "paragraph=${layout.multiParagraph.width.toInt()}x${layout.multiParagraph.height.toInt()} " +
            "box=${layout.size.width}x${layout.size.height} " +
            "node=${nb.width.toInt()}x${nb.height.toInt()}"
        return when {
            ellipsized -> "ends in an ellipsis ($flags): «$text»"
            layout.didOverflowHeight -> "overflows its height ($flags): «$text»"
            else -> null
        }
    }

    protected fun offscreen(n: SemanticsNode, win: Pair<Int, Int>): String? {
        val (w, h) = win
        val b = n.boundsInRoot
        return if (b.left < -1f || b.top < -1f || b.right > w + 1f || b.bottom > h + 1f)
            "is off the window (${b.left.toInt()},${b.top.toInt()}..${b.right.toInt()},${b.bottom.toInt()} in ${w}x$h): «${textOf(n)}»"
        else null
    }

    /**
     * Records a label's pixel bounds whether it passes or not.
     *
     * The sidecar JSON next to each shot carries the same numbers, but the report log
     * is what survives a run whose evidence never gets pulled. D2 needs the name and
     * the amount measured in the same row, and a pass with no numbers on it is not
     * evidence of anything.
     */
    protected fun logBounds(screen: String, label: String, contains: Boolean = false) {
        val hits = flatten().filter {
            val t = textOf(it)
            if (contains) t.contains(label) else t == label
        }
        if (hits.isEmpty()) {
            log("BOUNDS $screen \u00ab$label\u00bb at font ${config().fontScale} ${screenDp()}: NOT ON THE SCREEN")
            return
        }
        hits.forEach { n ->
            val b = n.boundsInRoot
            log(
                "BOUNDS $screen \u00ab${textOf(n)}\u00bb at font ${config().fontScale} ${screenDp()}: " +
                    "${b.left.toInt()},${b.top.toInt()}..${b.right.toInt()},${b.bottom.toInt()}px " +
                    "w=${b.width.toInt()} h=${b.height.toInt()}"
            )
        }
    }

    /**
     * The three numbers the bar argument needed and nobody had: the node's own
     * bounds, the box the text was laid out in, and the width the paragraph
     * actually wanted.
     *
     * `181x82` came back at font 1.0 and at font 2.0, and a label that scales with
     * the font cannot have the same bounds at both. Either the node we read is the
     * box, or the text is clamped before it is measured — and this line is what
     * tells those two apart instead of guessing again.
     */
    protected fun labelBox(screen: String, n: SemanticsNode) {
        val b = n.boundsInRoot
        val layout = layoutOfNode(n)
        val boxW = layout?.size?.width ?: -1
        val boxH = layout?.size?.height ?: -1
        val wantW = layout?.multiParagraph?.width?.toInt() ?: -1
        val wantH = layout?.multiParagraph?.height?.toInt() ?: -1
        val lines = layout?.lineCount ?: -1
        val relation = when {
            layout == null -> "no-layout"
            b.width.toInt() == boxW && b.height.toInt() == boxH -> "node-eq-box"
            else -> "node-ne-box"
        }
        log(
            "LABELBOX screen=$screen font=${config().fontScale} ${screenDp()} \u00ab${textOf(n)}\u00bb " +
                "node=${b.width.toInt()}x${b.height.toInt()} box=${boxW}x${boxH} " +
                "wants=${wantW}x${wantH} lines=$lines $relation"
        )
    }

    /** A label drawn whole, inside the window. The label must be on this screen. */
    protected fun checkLabel(screen: String, label: String) {
        val hits = flatten().filter { textOf(it) == label }
        if (hits.isEmpty()) {
            // التسمية مش على الشاشة: checkLabelStrict هي اللي بتعتبرها فشل.
            skippedStep("«$label» on $screen", "not on the screen", required = false)
            return
        }
        val win = windowPxOrFail("«$label» on $screen") ?: return
        hits.forEach { n ->
            // الإحداثيات في الرسالة: «الرئيسية» اللي في البار و«الرئيسية» اللي عنوان
            // صفحة بيطبعوا نفس السطر، والرقم اللي ورا «أطول من صندوقها» مالوش معنى
            // غير للتسمية اللي الدكتور بيقراها.
            val b = n.boundsInRoot
            val where = "at ${b.left.toInt()},${b.top.toInt()}..${b.right.toInt()},${b.bottom.toInt()}px"
            labelBox(screen, n)
            clipped(n)?.let { problem("$screen at ${screenDp()} font ${config().fontScale}: «$label» $where $it") }
            offscreen(n, win)?.let { problem("$screen at ${screenDp()} font ${config().fontScale}: «$label» $where $it") }
        }
        log("LABEL ok-checked $screen «$label» at font ${config().fontScale}")
    }

    /**
     * Like [checkLabel], but a label that is nowhere on the screen is a failure.
     * On the patient's own file the name and the phone have to be somewhere: a
     * label the lookup missed is a gap in the test, not a clean screen, and the
     * first run showed how quietly that reads as a pass.
     */
    protected fun checkLabelStrict(screen: String, label: String) {
        if (flatten().none { textOf(it) == label }) {
            problem("$screen at ${screenDp()} font ${config().fontScale}: «$label» is nowhere on the screen")
            return
        }
        checkLabel(screen, label)
    }

    /**
     * Every text on this screen, judged. The counts used to be logged only — a screen
     * where every text was cut printed `truncated=40` and passed. The count is now the
     * verdict.
     */
    protected fun checkEveryText(screen: String) {
        val win = windowPxOrFail("every text on $screen")
        val texts = flatten().filter { textOf(it).isNotBlank() }
        var cut = 0
        var off = 0
        var listed = 0
        fun report(text: String) {
            // أول ٢٠ نص بالاسم، والباقي مجموع في سطر واحد: القائمة كلها بتطبع في رسالة الفشل.
            if (listed++ < 20) problem(text)
        }
        texts.forEach { n ->
            clipped(n)?.let { cut++; report("$screen at ${screenDp()} font ${config().fontScale}: «${textOf(n)}» $it") }
            if (win != null) offscreen(n, win)?.let { off++; report("$screen at ${screenDp()} font ${config().fontScale}: «${textOf(n)}» $it") }
        }
        val total = cut + off
        if (total > 20) problem("$screen at ${screenDp()} font ${config().fontScale}: ${total - 20} more cut/off-window texts are not listed above (truncated=$cut offscreen=$off)")
        log("TEXTS screen=$screen font=${config().fontScale} size=${screenDp()} texts=${texts.size} truncated=$cut offscreen=$off")
    }

    /** Two different labels drawn on top of each other.
     *
     *  The header and the bottom bar are overlays in this skin: content really does
     *  pass underneath them, so a text that meets either band is left out of the
     *  comparison — otherwise every long list reports the same false overlap. */
    protected fun checkOverlap(screen: String) {
        val (_, winH) = windowPxOrFail("overlap on $screen") ?: return
        val topBand = winH * 0.09f
        val bottomBand = winH * 0.86f
        val leaves = flatten().filter {
            textOf(it).isNotBlank() && it.children.none { c -> textOf(c).isNotBlank() }
        }.filter {
            val b = it.boundsInRoot
            b.width > 1f && b.height > 1f && b.bottom < bottomBand && b.top > topBand
        }
        var overlaps = 0
        for (i in leaves.indices) {
            for (j in i + 1 until leaves.size) {
                val a = leaves[i].boundsInRoot
                val b = leaves[j].boundsInRoot
                val ix = minOf(a.right, b.right) - maxOf(a.left, b.left)
                val iy = minOf(a.bottom, b.bottom) - maxOf(a.top, b.top)
                if (ix > 2f && iy > 2f) {
                    overlaps++
                    problem(
                        "$screen at ${screenDp()} font ${config().fontScale}: «${textOf(leaves[i])}» overlaps " +
                            "«${textOf(leaves[j])}» by ${ix.toInt()}x${iy.toInt()}px"
                    )
                }
            }
        }
        log("OVERLAP screen=$screen font=${config().fontScale} textNodes=${leaves.size} overlaps=$overlaps")
    }

    /** The invariants that hold on every screen, at every scale. */
    protected fun sweepScreen(screen: String, overlap: Boolean = true) {
        checkEveryText(screen)
        if (overlap) checkOverlap(screen)
        shot("sweep-" + screen.replace(' ', '_'))
    }

    /**
     * «1,234,567 ج.م» in a right-to-left line: the currency must sit to the LEFT
     * of the digits, and the digits themselves must stay left-to-right. Both are
     * read off the drawn paragraph's per-character boxes.
     */
    protected fun checkCurrencyLeftOfNumber(screen: String, amount: String) {
        val hits = flatten().filter { textOf(it) == amount }
        if (hits.isEmpty()) {
            skippedStep("«$amount» on $screen", "not on the screen")
            return
        }
        val node = hits[0]
        val layout = layoutOfNode(node)
        if (layout == null) {
            skippedStep("«$amount» on $screen", "no text layout to read")
            return
        }
        val text = textOf(node)
        val cur = text.indexOf('ج')
        val firstDigit = text.indexOfFirst { it.isDigit() }
        val lastDigit = text.indexOfLast { it.isDigit() }
        if (cur < 0 || firstDigit < 0) {
            skippedStep("«$amount» on $screen", "no currency mark or digit to place")
            return
        }
        val cx = layout.getBoundingBox(cur).center.x
        val dx = layout.getBoundingBox(firstDigit).center.x
        log("BIDI $screen «$text» currencyX=$cx firstDigitX=$dx")
        if (cx >= dx) {
            problem("$screen: the currency sits to the right of the amount (ج.م x=$cx, first digit x=$dx); in RTL it belongs on the left")
        }
        var prev = -1f
        for (i in firstDigit..lastDigit) {
            if (!text[i].isDigit()) continue
            val x = layout.getBoundingBox(i).center.x
            if (prev >= 0f && x <= prev) {
                problem("$screen: the digits of «$text» are not left-to-right (index $i at x=$x, after $prev)")
                break
            }
            prev = x
        }
    }

    // ------------------------------------------------------------- app flows

    /** «+ حجز جديد» with a brand-new patient: the only way extreme data gets into
     *  the demo build without editing it. */
    protected fun newBooking(name: String, phone: String): Boolean {
        if (!tapTab("الحجوزات")) return false
        if (!waitForTag("bookings_new", 8_000)) {
            skippedStep("new booking", "«+ حجز جديد» never appeared")
            return false
        }
        rule.onNodeWithTag("bookings_new").performClick()
        rule.waitForIdle()
        if (!waitForTag("booking_new_name", 8_000)) {
            skippedStep("new booking", "the booking dialog never opened")
            return false
        }
        runCatching {
            rule.onNodeWithTag("booking_new_name").performClick()
            rule.onNodeWithTag("booking_new_name").performTextInput(name)
        }.onFailure { skippedStep("type the name", it.message ?: "failed") }
        rule.waitForIdle()
        if (phone.isNotEmpty()) typeIntoFieldBelow("booking_new_name", phone)
        val saved = clickText("حفظ الحجز")
        if (!saved) skippedStep("save the booking", "«حفظ الحجز» was not on the dialog")
        rule.waitForIdle()
        return saved
    }

    /** Types into the first text field below an anchor field: the phone sits right
     *  under the name in the booking dialog and carries no test tag of its own. */
    protected fun typeIntoFieldBelow(anchorTag: String, value: String): Boolean {
        val anchor = runCatching { rule.onNodeWithTag(anchorTag).fetchSemanticsNode() }.getOrNull()
            ?: return false
        val all = rule.onAllNodes(hasSetTextAction())
        val nodes = all.fetchSemanticsNodes()
        val below = nodes.indices
            .filter { nodes[it].boundsInRoot.top >= anchor.boundsInRoot.bottom - 2f }
            .minByOrNull { nodes[it].boundsInRoot.top }
        if (below == null) {
            skippedStep("type into the field under $anchorTag", "no field below it")
            return false
        }
        return runCatching {
            runCatching { all[below].performScrollTo() }
            all[below].performClick()
            all[below].performTextInput(value)
            rule.waitForIdle()
            true
        }.getOrElse {
            skippedStep("type into the field under $anchorTag", it.message ?: "failed")
            false
        }
    }

    /** «+ دفعة» from the payments screen for an existing patient. */
    protected fun addPayment(patientName: String, amount: String): Boolean {
        if (!tapTab("المزيد")) return false
        if (!clickText("المدفوعات")) return false
        if (!waitForTag("payment_amount", 8_000) && !waitForText("تحصيل النهاردة", 8_000)) {
            skippedStep("open payments", "the screen never came up")
            return false
        }
        if (!clickText("+ دفعة")) return false
        if (!waitForTag("payment_patient", 8_000)) {
            skippedStep("new payment", "the dialog never opened")
            return false
        }
        runCatching {
            rule.onNodeWithTag("payment_patient").performClick()
            rule.onNodeWithTag("payment_patient").performTextInput(patientName)
        }.onFailure { skippedStep("search the patient", it.message ?: "failed") }
        rule.waitForIdle()
        if (!clickTextContains(patientName)) {
            skippedStep("pick the patient", "no match row for «$patientName»")
            return false
        }
        if (!waitForTag("payment_amount", 8_000)) {
            skippedStep("new payment", "the amount field never appeared")
            return false
        }
        runCatching {
            rule.onNodeWithTag("payment_amount").performClick()
            rule.onNodeWithTag("payment_amount").performTextInput(amount)
        }.onFailure { skippedStep("type the amount", it.message ?: "failed") }
        rule.waitForIdle()
        val saved = clickText("احفظ")
        if (!saved) skippedStep("save the payment", "«احفظ» was not on the dialog")
        rule.waitForIdle()
        return saved
    }

    /** Scrolls a drawer row into view, or says it cannot be reached. */
    protected fun reachRow(label: String): Boolean {
        val all = rule.onAllNodesWithText(label)
        val nodes = all.fetchSemanticsNodes()
        if (nodes.isEmpty()) {
            problem("the drawer has no «$label» at all")
            return false
        }
        val (w, h) = windowPxOrFail("drawer row «$label»") ?: return false
        val b = nodes[0].boundsInRoot
        val visibleBefore = b.top >= 0f && b.bottom <= h && b.height > 1f
        log("DRAWERROW «$label» before scroll bounds=${b} window=${w}x$h visible=$visibleBefore")
        if (visibleBefore) return true
        val scrolled = runCatching { all[0].performScrollTo(); true }.getOrElse {
            log("DRAWERROW «$label» cannot scroll: ${it.message}")
            false
        }
        rule.waitForIdle()
        if (!scrolled) {
            problem("the drawer cannot scroll, so «$label» is unreachable at ${screenDp()} font ${config().fontScale}")
            return false
        }
        val after = all[0].fetchSemanticsNode().boundsInRoot
        val ok = after.top >= 0f && after.bottom <= h && after.height > 1f
        log("DRAWERROW «$label» after scroll bounds=$after visible=$ok")
        if (!ok) problem("«$label» is still outside the window after scrolling: $after in ${w}x$h")
        return ok
    }
}

/** The extreme records the clinic will eventually have: a long Arabic name, a name
 *  with Latin and an emoji in it, a 15-digit phone, a seven-figure amount. */
object Extreme {
    /** 44 Arabic letters — longer than any row in the app was designed for. */
    const val LONG_AR = "أحمد محمود عبد الرحمن السيد إبراهيم عبد الله حسن الشافعي بدر الدين الطويل"
    const val MIXED = "Mariam Ali مريم علي حسن 2026 😀"
    const val PHONE15 = "010123456789012"
    const val SEVEN_DIGITS = "1234567"
    const val SEVEN_DIGITS_MONEY = "1,234,567 ج.م"
}

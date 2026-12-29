package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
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
            // «الحوار مافتحش» بتقول إن حاجة غايبة ومابتقولش إيه اللي موجود.
            // اللقطة دي بتخلي الفشل يقول اللي على الشاشة بدل ما يخلينا نخمّن.
            dumpScreen(what)
        } else {
            skips += "$what — $why"
            log("LAYOUTCHECK SKIP $what — $why")
        }
    }

    /**
     * لقطة من اللي على الشاشة فعلاً: النصوص الظاهرة وعدد الجذور وشجرة الـsemantics.
     *
     * اتكتبت بعد device-tests#258: عشر شاشات قالوا «the booking dialog never opened»،
     * ومفيش حاجة في اللوج بتقول إيه اللي كان مفتوح بدلها. الفشل من غير اللقطة دي
     * بيخلّي التخمين يبان زي القراية.
     */
    private fun dumpScreen(what: String) {
        runCatching {
            val roots = runCatching {
                rule.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().size
            }.getOrDefault(-1)
            val texts = runCatching {
                rule.onAllNodes(
                    SemanticsMatcher.keyIsDefined(SemanticsProperties.Text),
                    useUnmergedTree = true
                ).fetchSemanticsNodes().mapNotNull { n ->
                    n.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }
                }.filter { it.isNotBlank() }
            }.getOrDefault(emptyList())
            log(
                "LAYOUTCHECK DUMP $what | roots=$roots | text(${texts.size})=" +
                    texts.joinToString(" | ").take(1200)
            )
            val tree = runCatching {
                rule.onRoot(useUnmergedTree = true).printToString(maxDepth = 6)
            }.getOrDefault("")
            log("LAYOUTCHECK TREE $what | " + tree.replace("\n", " / ").take(2500))
        }.onFailure { log("LAYOUTCHECK DUMP $what failed: ${it.message}") }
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
        // **`recreate()` الفاشلة كانت بتتبلع.** بعدها الـActivity ميت، وكل فحص بيقيس
        // شجرة فاضية ويطلع حكم على الشاشة: «مفيش بار سفلي»، «الصف مش في القايمة»،
        // وصورة «could not write the frame (Cannot run onActivity since Activity has
        // been destroyed already)». ده مش عيب في التطبيق ولا في الفحص — ده الهارنس.
        val recreated = runCatching { rule.activityRule.scenario.recreate() }
        if (recreated.isFailure) {
            skippedStep(
                "font scale $scale",
                "the Activity could not be recreated (${recreated.exceptionOrNull()?.message}) — " +
                    "nothing after this point can be measured, so nothing here is a layout verdict"
            )
            return false
        }
        rule.waitForIdle()
        val alive = runCatching { rule.activityRule.scenario.onActivity { } }.isSuccess
        if (!alive) {
            skippedStep(
                "font scale $scale",
                "the Activity is destroyed after recreate — every check that follows would measure " +
                    "an empty tree and call it a layout defect"
            )
            return false
        }
        val applied = config().fontScale
        log("FONT requested=$scale applied=$applied screen=${screenDp()} window=${window()}")
        // إعادة الإنشاء بتعمل AppState جديد، والهوية بترجع Ready بعدها بلحظة. الزرع اللي
        // بيمشي على طول بعدها بياخد can("book") = false ويدخل على حوار الرفض.
        waitIdentityReady()
        if (kotlin.math.abs(applied - scale) > 0.05f) {
            skippedStep("font scale $scale", "the device reports $applied")
            return false
        }
        return true
    }

    /**
     * Waits until the demo identity is Ready again.
     *
     * `setFontScale` recreates the Activity, and the recreate builds a new AppState whose
     * identity resolves asynchronously. `state.identity.can("book")` and `can("accounts")` are
     * false while it is unresolved, so a seed that runs straight after a recreate does not hit
     * a layout defect: it hits the refusal dialog. That is how «+ حجز جديد» produced
     * "the booking dialog never opened" (BookingsScreen.kt:292) and the payments screen produced
     * "«1,234,567 ج.م» is not on the list" (PaymentsScreen.kt:78) on every run tonight.
     *
     * The header's role line («مدير» / «مساعد», Shell.kt:213) is drawn only when the identity
     * is Ready, so it is the signal: it is on screen when the app knows who is using it.
     */
    protected fun waitIdentityReady(timeoutMs: Long = 15_000): Boolean {
        val t0 = System.currentTimeMillis()
        while (System.currentTimeMillis() - t0 < timeoutMs) {
            if (allTexts().any { it == "مدير" || it == "مساعد" }) {
                log("IDENTITY ready after ${System.currentTimeMillis() - t0} ms")
                return true
            }
            Thread.sleep(250)
            rule.waitForIdle()
        }
        problem(
            "the identity never came back Ready in $timeoutMs ms after the activity was " +
                "recreated, so nothing seeded after this point says anything about the layout. " +
                "The screen reads: " + dialogReads()
        )
        return false
    }

    /**
     * Forces an app area of [widthDp] x [heightDp] dp, and says plainly whether it
     * was applied.
     *
     * `wm size` sets the DISPLAY; `Configuration.screenHeightDp` is the area left
     * to the app after the status and navigation bars. Asking for 384x640dp used
     * to mean "a 640dp display", and the lane answered 384x592dp — the 48dp of
     * system bars — so the check failed with a number that read like a layout
     * defect. The bars are measured first (display height minus the app area,
     * both in the current configuration) and added to the request, so 640dp here
     * means 640dp of app area. A request the device will not take is reported as
     * exactly that, not as a broken screen.
     */
    protected fun setScreenDp(widthDp: Int, heightDp: Int, densityDpi: Int = 320): Boolean {
        touchedDevice = true
        val dm = rule.activity.resources.displayMetrics
        val target = densityDpi / 160f
        // **الشريط اللي بيتحسب بالعين كان بيضيّع شريط.**
        // `wm size` بيقول حجم الشاشة الفيزيائي، و`displayMetrics.heightPixels` بيقول المساحة
        // اللي التطبيق واخدها فعلاً. الفرق بينهم هو **مجموع** الأشرطة زي ما الجهاز بيحسبهم —
        // الحالة والملاحة مع بعض. الكود القديم كان بيحسب شريط واحد بس، فكان بيطلب 640dp
        // ويقيس 616dp ويقول «الشاشة اتحطت» وهو بيقيس حاجة تانية غير اللي طلبها.
        val physicalH = shell("wm size").getOrNull()
            ?.let { Regex("(\\d+)x(\\d+)").find(it) }
            ?.groupValues?.getOrNull(2)?.toIntOrNull()
            ?: dm.heightPixels
        val barsPx = (physicalH - dm.heightPixels).coerceAtLeast(0)
        var wantWpx = Math.round(widthDp * target)
        var wantHpx = Math.round(heightDp * target) + barsPx

        fun apply() {
            shell("wm size ${wantWpx}x${wantHpx}").onFailure {
                problem("screen ${widthDp}x${heightDp}dp: `wm size` failed (${it.message})")
            }
            shell("wm density $densityDpi").onFailure {
                problem("screen ${widthDp}x${heightDp}dp: `wm density` failed (${it.message})")
            }
            Thread.sleep(2500)
            // نفس السبب: recreate فاشلة = Activity ميت = قياس لا شيء.
            val r = runCatching { rule.activityRule.scenario.recreate() }
            if (r.isFailure) {
                problem("screen ${widthDp}x${heightDp}dp: recreate failed (${r.exceptionOrNull()?.message})")
            }
            rule.waitForIdle()
        }

        apply()
        var gotW = config().screenWidthDp
        var gotH = config().screenHeightDp
        // **القراية بعد التغيير هي الحكم، مش الحساب اللي قبله.** لو الجهاز أخد أقل من
        // المطلوب، الفرق بيتقاس ويتصلّح مرة واحدة — مش بيتضاف شريط تاني باليد.
        if (gotW != widthDp || gotH != heightDp) {
            val shortW = widthDp - gotW
            val shortH = heightDp - gotH
            if (shortW != 0 || shortH != 0) {
                wantWpx += Math.round(shortW * target)
                wantHpx += Math.round(shortH * target)
                apply()
                gotW = config().screenWidthDp
                gotH = config().screenHeightDp
            }
        }
        log(
            "SCREEN requested=${widthDp}x${heightDp}dp app area @${densityDpi}dpi " +
                "display=${wantWpx}x${wantHpx}px physical=${physicalH}px bars=${barsPx}px " +
                "applied=${gotW}x${gotH}dp density=${config().densityDpi} " +
                "font=${config().fontScale} window=${window()}"
        )
        if (gotW != widthDp || gotH != heightDp) {
            skippedStep(
                "screen ${widthDp}x${heightDp}dp",
                "the size was never applied: the device reports ${gotW}x${gotH}dp of app area for a " +
                    "${wantWpx}x${wantHpx}px display at $densityDpi dpi (${barsPx}px of system bars " +
                    "measured as physical ${physicalH}px minus app area), so nothing on this screen has a verdict"
            )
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
        // A reset nobody read back is a reset nobody knows happened. If the device keeps the
        // big font or the overridden size, the NEXT class in the same lane measures a screen
        // that is not the one its name says — and that shows up as a mystery layout defect,
        // not as a harness fault. So read the values back and say whether they came home.
        val font = shell("settings get system font_scale").getOrNull()?.trim()
        val size = shell("wm size").getOrNull()?.trim()?.lines()?.joinToString(" ")?.trim()
        val density = shell("wm density").getOrNull()?.trim()?.lines()?.joinToString(" ")?.trim()
        val applied = runCatching { config().fontScale }.getOrNull()
        val fontHome = font?.toFloatOrNull()?.let { kotlin.math.abs(it - 1.0f) <= 0.05f } == true
        val sizeHome = size != null && !size.contains("Override")
        val densityHome = density != null && !density.contains("Override")
        log(
            "RESTORE font=$font applied=$applied size=[$size] density=[$density] " +
                "ok=${fontHome && sizeHome && densityHome}"
        )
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
        // الصورة بتتاخد بعد ما الشاشة تسكن: أثر اللمسة (ripple) بيفضل شغال ~300ms
        // بعد الضغطة، وصورة أثناءه بتوريك مربع رمادي مش الشاشة. إطار بيوصف حاجة
        // مؤقتة أسوأ من مفيش إطار، لأن اللي بيشوفه بيفتكر إنه عيب ثابت.
        runCatching { rule.waitForIdle() }
        Thread.sleep(350)
        val bmp: Bitmap? = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) {
            log("SHOT $name FAILED: takeScreenshot returned null")
            problem("shot $name: takeScreenshot returned null — there is no frame for this screen")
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
        // صورة فشلت كتابتها = فحص مافيهوش دليل. `null` بصمت خلّى الشوتس تطلع خضرا
        // وأربع تشغيلات تدوّر على ملف مش موجود. الفشل بقى فشل.
        log("SHOT $name FAILED: ${t.message} (dir=${evidenceDir().absolutePath})")
        problem("shot $name: could not write the frame (${t.message}) in ${evidenceDir().absolutePath}")
        null
    }

    private fun writeSidecar(target: File, name: String, w: Int, h: Int) {
        val nodes = flatten().filter { textOf(it).isNotBlank() }
        // الصورة screen space والـboundsInRoot window space (من غير شريط الحالة).
        // الفرق بينهم هو شريط الحالة، وأي حد بيحط رقم من الـsidecar على البكسل
        // بيتحرك بقده — ده اللي خلّى قياس الشريط يطلع صف كامل فوق مكانه.
        // الـsidecar بقى يكتب اللي الصورة بتتكلم بيه، ويقول الفرق بصوت عالي.
        val shift = nodes.firstOrNull { it.boundsInWindow.top != it.boundsInRoot.top }
            ?.let { (it.boundsInWindow.top - it.boundsInRoot.top).toInt() } ?: 0
        val texts = nodes.joinToString(",") { n ->
            val b = n.boundsInWindow
            "{\"text\":\"" + jsonEscape(textOf(n)) + "\",\"bounds\":[" +
                "${b.left.toInt()},${b.top.toInt()},${b.right.toInt()},${b.bottom.toInt()}]}"
        }
        val body = "{\"shot\":\"" + jsonEscape(name) + "\",\"screen\":\"" + screenDp() +
            "\",\"font\":" + config().fontScale + ",\"density\":" + config().densityDpi +
            ",\"window\":[$w,$h],\"boundsSpace\":\"screen\",\"statusBarPx\":" + shift +
            ",\"texts\":[" + texts + "]}"
        runCatching { target.writeText(body) }
        log("SHOTSIDECAR $name ${target.absolutePath} texts=${nodes.size} statusBarPx=$shift")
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

    /**
     * نفس [flatten] بس مقسومة على الجذور: نافذة التطبيق لوحدها، ونافذة الحوار لوحدها.
     *
     * ليه: `boundsInRoot` بيتقاس على جذر النافذة اللي العقدة فيها. نافذة الحوار
     * جذرها بيبدأ من حالها، مش من حال الشاشة، فمقارنة عقدة في الحوار بعقدة في
     * الشاشة اللي وراه بتقارن إحداثيات من مكانين مختلفين — والحوار مغطّي الشاشة
     * أصلاً. أي «تراكب» بين الاتنين مش عيب على الشاشة.
     */
    protected fun flattenPerRoot(unmerged: Boolean = true): List<List<SemanticsNode>> =
        roots(unmerged).map { root ->
            val out = mutableListOf<SemanticsNode>()
            fun walk(n: SemanticsNode) {
                out.add(n)
                n.children.forEach { walk(it) }
            }
            walk(root)
            out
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

    /**
     * الشاشة وقفت تتغيّر — شرط، مش تخمين زمني.
     *
     * **ليه:** الجهاز بيفتح أول شاشة في ٢٧ ثانية (`C08 OPENED in 27421 ms`)، فأي
     * `Thread.sleep(400)` بعد انتقال هو تخمين إن الانتقال خلص. نفس الشجرة، نفس الجهاز،
     * أخضر مرة وأحمر مرة — وده بالظبط اللي التستات دي كانت بتعمله.
     *
     * الشرط هنا هو اللي التست بيقيسه فعلًا: النصوص على الشاشة مابقيتش بتتغيّر. بنستنى
     * `waitForIdle` الأول (عشان حركات الـcompose تخلص)، وبعدين نشوف بصمة النصوص:
     * لو زي اللي قبلها ٣ مرات ورا بعض، الشاشة سكنت. مفيش رقم سحري بيقول «خلاص».
     *
     * بيرجّع `false` لو الشاشة فضلت تتغيّر لحد المهلة (ساعة بتعدّ، أو تحميل لسه شغال):
     * بيتكتب في اللوج **ومابيفشلش التست** — القياس اللي بعده هو اللي يحكم، مش الانتظار.
     */
    protected fun settleScreen(what: String, timeoutMs: Long = 20_000): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        var previous = ""
        var stable = 0
        while (System.currentTimeMillis() < deadline) {
            runCatching { rule.waitForIdle() }
            val now = allTexts().sorted().joinToString("\u0001")
            stable = if (now.isNotEmpty() && now == previous) stable + 1 else 0
            if (stable >= 2) {
                log("SETTLE $what after ${timeoutMs - (deadline - System.currentTimeMillis())} ms")
                return true
            }
            previous = now
            // استنى دورة قصيرة وبص تاني: ده استطلاع بمهلة، مش انتظار ثابت بيقول «خلص».
            Thread.sleep(150)
        }
        log("SETTLE $what: still changing after ${timeoutMs}ms — measuring anyway")
        return false
    }

    /**
     * Waits until the PIXELS stop moving, not until the text stops changing.
     *
     * [settleScreen] polls the semantics tree, and a theme switch (day/night) keeps every
     * text identical while the window is still cross-fading. A capture taken in that gap
     * measures a colour that no longer exists once the fade lands — which is how the same
     * band can read 1 on one capture and 17 on the next and nobody knows which is real.
     *
     * The fingerprint is a coarse grid of luminance samples, so a still ripple or a
     * blinking caret on a two-pixel line does not keep this waiting until the timeout.
     */
    protected fun awaitSteadyFrame(what: String, timeoutMs: Long = 3_000): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        var previous = -1L
        var stable = 0
        var tries = 0
        while (System.currentTimeMillis() < deadline) {
            tries++
            val bmp = runCatching {
                InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            }.getOrNull()
            if (bmp == null) {
                log("FRAME $what: the screen could not be captured on try $tries")
                return false
            }
            var sum = 0L
            var n = 0
            var y = 0
            while (y < bmp.height) {
                var x = 0
                while (x < bmp.width) {
                    val c = bmp.getPixel(x, y)
                    sum += ((c shr 16 and 0xFF) * 299 + (c shr 8 and 0xFF) * 587 + (c and 0xFF) * 114) / 1000
                    n++
                    x += 17
                }
                y += 23
            }
            val fp = if (n == 0) -1L else sum / n
            stable = if (fp == previous) stable + 1 else 0
            if (stable >= 2) {
                log("FRAME $what steady after $tries captures")
                return true
            }
            previous = fp
            Thread.sleep(120)
        }
        log("FRAME $what: still changing after ${timeoutMs}ms and $tries captures")
        return false
    }

    /**
     * Scrolls the label into the visible area, and says whether it got there.
     *
     * A node below the fold — in a `LazyColumn`, or in a `Column(verticalScroll)`
     * that has not been scrolled — is still in the semantics tree, but
     * `boundsInRoot` is clipped to the viewport, so it comes back as 0x0. Reading
     * that as "the label is on screen and fine" is how a whole queue row passed
     * without being looked at once. This scrolls first; the caller measures after.
     */
    protected fun revealText(label: String): Boolean {
        val all = rule.onAllNodesWithText(label)
        val n = all.fetchSemanticsNodes().size
        if (n == 0) return false
        for (i in 0 until n) bringOnScreen(all[i], hasText(label))
        rule.waitForIdle()
        val visible = all.fetchSemanticsNodes().any { it.boundsInRoot.width > 1f && it.boundsInRoot.height > 1f }
        log("REVEAL «$label» nodes=$n visible=$visible")
        return visible
    }

    /** Does the node have area on the screen right now? */
    protected fun hasArea(node: SemanticsNodeInteraction): Boolean = runCatching {
        val b = node.fetchSemanticsNode().boundsInRoot
        b.width > 1f && b.height > 1f
    }.getOrDefault(false)

    /**
     * Scrolls until the node has area on the screen.
     *
     * `performScrollTo` asks the closest scrollable parent; when that leaves the
     * node at 0x0 (a lazy list that has not composed the row yet, a drawer taller
     * than the window) every scrollable container is asked directly with
     * `performScrollToNode`. The difference matters: without it the caller either
     * measures a node with no area or taps at (0,0).
     */
    protected fun bringOnScreen(node: SemanticsNodeInteraction, matcher: SemanticsMatcher): Boolean {
        runCatching { node.performScrollTo() }
        rule.waitForIdle()
        if (hasArea(node)) return true
        val scrollers = rule.onAllNodes(hasScrollAction())
        val count = scrollers.fetchSemanticsNodes().size
        for (k in 0 until count) {
            runCatching { scrollers[k].performScrollToNode(matcher) }
            rule.waitForIdle()
            if (hasArea(node)) return true
        }
        return hasArea(node)
    }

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
     * A bottom-bar tab.
     *
     * At 1.0 and 1.3 the bar draws all five words, so the lowest node with the
     * text is the tab (the drawer, which carries the same words, only composes
     * its labels while it is open).
     *
     * At 2.0 on a narrow screen the bar goes to its degraded shape and only the
     * active item keeps its word; the other four are icons with the word as their
     * `contentDescription` (Shell.kt: `LineIcon(..., label)`). That description is
     * the only handle a screen reader has, and it is the handle used here. Before
     * this, every seeding step at 2.0 died on "no node with that text" and the
     * test reported it as a prerequisite failure — i.e. as nothing at all.
     */
    protected fun tapTab(label: String): Boolean {
        val all = rule.onAllNodesWithText(label)
        val nodes = all.fetchSemanticsNodes()
        if (nodes.isNotEmpty()) {
            val i = nodes.indices.maxByOrNull { nodes[it].boundsInRoot.bottom }!!
            log("TAP tab «$label» #$i/${nodes.size} bounds=${nodes[i].boundsInRoot}")
            all[i].performClick()
            rule.waitForIdle()
            return true
        }
        val byDesc = rule.onAllNodesWithContentDescription(label)
        val desc = byDesc.fetchSemanticsNodes()
        if (desc.isNotEmpty()) {
            val i = desc.indices.maxByOrNull { desc[it].boundsInRoot.bottom }!!
            log("TAP tab «$label» by contentDescription #$i/${desc.size} bounds=${desc[i].boundsInRoot}")
            val ok = runCatching { byDesc[i].performClick() }.isSuccess
            rule.waitForIdle()
            if (ok) return true
            problem("tab «$label» is drawn as an icon only and the tap on it did not land")
            return false
        }
        skippedStep("tab «$label»", "no node with that text or content description", required = false)
        return false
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
        // التسميات بتظهر بعد الشيت (labelsDelayMs)، والانتظار عليها بقى في [tapDrawerRow]
        // نفسه: بيستنى الصف المطلوب يبقى على الشاشة قبل ما يدوّر عليه. الـ`sleep` اللي
        // كان هنا (800ms) كان تخمين لوقت ظهور التسميات على جهاز بيفتح شاشته في ٢٧ ثانية.
        return waitForText("خروج", 6_000)
    }

    protected fun tapDrawerRow(label: String): Boolean {
        val all = rule.onAllNodesWithText(label)
        // الصف بيتكوّن بعد الشيت (التسميات بتظهر بـ`labelsAlpha`)، فالسؤال «موجود؟»
        // بيتسأل بمهلة، مش بعد `sleep` واحد. `onCanvas` أفقي بس: صف تحت الطية لسه
        // «على الشاشة» بالنسبة للسؤال ده، واللي بيتعامل مع الطية هو [bringOnScreen].
        val appeared = runCatching {
            rule.waitUntil(6_000) { all.fetchSemanticsNodes().any { onCanvas(it) } }
        }.isSuccess
        if (!appeared) {
            skippedStep("drawer row «$label»", "it never appeared in the open drawer")
            return false
        }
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
        bringOnScreen(all[i], hasText(label))
        rule.waitForIdle()
        // وبعد السحب فيه قياس. صف فضل 0x0 (برّه الڤيوبورت، أو درج مش بيتسحب) مش «صف
        // اتلقى»: الدوسة عليه بتضيع، والاختبار بيقيس الشاشة اللي قبله ويطبع أرقامها
        // على إنها عيب في الشاشة اللي بعديه — وده اللي طلع «🌙 بره النافذة» على
        // شاشة الإشعارات وهي أصلًا مافتحتش.
        val b = all[i].fetchSemanticsNode().boundsInRoot
        if (b.width < 1f || b.height < 1f) {
            problem(
                "drawer row «$label» is outside the window at ${screenDp()} font ${config().fontScale} " +
                    "and the drawer does not scroll it in (bounds $b) — the row cannot be reached, " +
                    "so nothing behind it was measured"
            )
            return false
        }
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
     * العقدة على الشاشة أفقيًا — مش كلها برّه النافذة.
     *
     * الدرج المقفول بيرسم صفوفه بنفس كلمات التابات برّه الشاشة على اليمين (RTL)،
     * و`boundsInRoot` مش بيتقصّ على النافذة. من غير الفلتر ده «الرئيسية» بتاعة الدرج
     * بتتقرا كأنها تاب البار: تشغيل 381 طلّع أربع تسميات «بره النافذة» وهي صفوف درج،
     * والبار نفسه مااتقاسش خالص.
     */
    protected fun onCanvas(n: SemanticsNode): Boolean {
        val (w, _) = windowPxOrFail("on canvas") ?: return true
        val b = n.boundsInRoot
        return b.right > 0f && b.left < w.toFloat()
    }

    /**
     * تسميات البار السفلي: اللي ليها مساحة، واللي على الشاشة، والأوطى بالنص.
     *
     * المساحة > 0 شرط مش تفصيلة: عند 2.0 التابات الغير نشطة عقد 0x0 في الشجرة
     * (التطبيق مابيرسمش كلماتهم)، وعدّهم «كلمات مرسومة» هو اللي طلّع
     * «found 4: [الرئيسية, الحجوزات, المرضى, التقارير]».
     */
    protected fun barLabelNodes(label: String): List<SemanticsNode> = flatten()
        .filter { textOf(it) == label }
        .filter { it.boundsInRoot.width >= 1f && it.boundsInRoot.height >= 1f }
        .filter { onCanvas(it) }
        .sortedByDescending { it.boundsInRoot.top }

    /**
     * الحباية: أصغر عقدة بتحتوي أيقونات التابات كلها.
     *
     * `offscreen()` بتحكم على النافذة بس، و«الكلمة خرجت من الحباية» حكم تاني. من غير
     * الحباية مفيش حكم عليه — وبيرجع null وبقولها بصوت عالي، لأن هندسة مخترعة أسوأ من
     * مفيش قياس.
     */
    protected fun pillBounds(labels: List<String>): androidx.compose.ui.geometry.Rect? {
        val icons = labels.mapNotNull { l ->
            runCatching {
                rule.onAllNodesWithContentDescription(l, useUnmergedTree = true)
                    .fetchSemanticsNodes().firstOrNull { onCanvas(it) }
            }.getOrNull()
        }
        if (icons.size < 2) return null
        var node: SemanticsNode? = icons.first().parent
        var hops = 0
        while (node != null && hops++ < 24) {
            val b = node.boundsInRoot
            val holds = icons.all {
                val ib = it.boundsInRoot
                b.left <= ib.left + 1f && b.top <= ib.top + 1f &&
                    b.right >= ib.right - 1f && b.bottom >= ib.bottom - 1f
            }
            if (holds) {
                // الحباية مش النافذة. لو المرشح هو النافذة كلها، المشي وصل للجذر و«الكلمة
                // جوّه الحباية» بقت «جوّه النافذة» — حكم فاضي. تشغيل 384 طلّع
                // pill=0,0..1080,2138px على نافذة 1080x2340 وسجّله على إنه حباية.
                val (ww, wh) = windowPxOrFail("the pill") ?: return null
                val coversWindow = b.width >= ww * 0.95f || b.height >= wh * 0.95f
                if (!coversWindow) return b
            }
            node = node.parent
        }
        return null
    }

    private fun rectText(r: androidx.compose.ui.geometry.Rect?): String =
        if (r == null) "UNKNOWN"
        else "${r.left.toInt()},${r.top.toInt()}..${r.right.toInt()},${r.bottom.toInt()}"

    /**
     * تسمية في البار: مرسومة؟ ليها مساحة؟ مقصوصة؟ برّه النافذة؟ برّه الحباية؟
     * الغياب هنا فشل، مش تخطي — ده اللي كان بيخلّي «المزيد» مش موجود ويعدّي.
     */
    protected fun checkBarLabel(label: String, pill: androidx.compose.ui.geometry.Rect?, where: String = "bottom bar"): Boolean {
        val hits = barLabelNodes(label)
        if (hits.isEmpty()) {
            problem("$where at ${screenDp()} font ${config().fontScale}: «$label» is not drawn in the bar")
            return false
        }
        val n = hits.first()
        val b = n.boundsInRoot
        val at = "at ${b.left.toInt()},${b.top.toInt()}..${b.right.toInt()},${b.bottom.toInt()}px"
        clipped(n)?.let { problem("$where at ${screenDp()} font ${config().fontScale}: «$label» $at $it") }
        windowPxOrFail("«$label» in the bar")?.let { win ->
            offscreen(n, win)?.let { problem("$where at ${screenDp()} font ${config().fontScale}: «$label» $at $it") }
        }
        if (pill != null) {
            val inside = b.left >= pill.left - 1f && b.top >= pill.top - 1f &&
                b.right <= pill.right + 1f && b.bottom <= pill.bottom + 1f
            if (!inside) {
                problem(
                    "$where at ${screenDp()} font ${config().fontScale}: «$label» $at leaves the pill " +
                        "(${rectText(pill)}) — the word is drawn outside the surface it belongs to"
                )
            }
        }
        log("BARLABEL $where font=${config().fontScale} ${screenDp()} «$label» $at pill=${rectText(pill)}")
        return true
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
            log("BOUNDS $screen «$label» at font ${config().fontScale} ${screenDp()}: NOT ON THE SCREEN")
            return
        }
        hits.forEach { n ->
            val b = n.boundsInRoot
            log(
                "BOUNDS $screen «${textOf(n)}» at font ${config().fontScale} ${screenDp()}: " +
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
            "LABELBOX screen=$screen font=${config().fontScale} ${screenDp()} «${textOf(n)}» " +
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
        var judged = 0
        hits.forEach { n ->
            // الإحداثيات في الرسالة: «الرئيسية» اللي في البار و«الرئيسية» اللي عنوان
            // صفحة بيطبعوا نفس السطر، والرقم اللي ورا «أطول من صندوقها» مالوش معنى
            // غير للتسمية اللي الدكتور بيقراها.
            val b = n.boundsInRoot
            val where = "at ${b.left.toInt()},${b.top.toInt()}..${b.right.toInt()},${b.bottom.toInt()}px"
            // عقدة مساحتها صفر = النص في الشجرة ومش ظاهر: `boundsInRoot` بتتقصّ على
            // حدود الـclip، فاللي تحت الطية أو برّه الڤيوبورت بيرجع 0x0. قبل كده
            // `clipped` و`offscreen` كانوا بيرجعوا null عليها، والسطر كان بيقول
            // «ok-checked» من غير ما يقيس حاجة — وصف المريض الطويل في طابور النهاردة
            // عدّى كده وهو مش على الشاشة أصلًا.
            if (b.width < 1f || b.height < 1f) {
                problem(
                    "$screen at ${screenDp()} font ${config().fontScale}: «$label» $where has no " +
                        "area on screen (scrolled out of view or clipped), so nothing about it was measured"
                )
                return@forEach
            }
            judged++
            labelBox(screen, n)
            clipped(n)?.let { problem("$screen at ${screenDp()} font ${config().fontScale}: «$label» $where $it") }
            offscreen(n, win)?.let { problem("$screen at ${screenDp()} font ${config().fontScale}: «$label» $where $it") }
        }
        if (judged > 0) log("LABEL ok-checked $screen «$label» at font ${config().fontScale}")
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
        var offCanvas = 0
        texts.forEach { n ->
            // **درج مقفول مش عيب.** صفوف الدرج بتترسم خارج الشاشة بالتصميم (RTL: على
            // اليمين)، فـ`offscreen()` كانت بتعدّهم ٢٤ شاشة مكسورة على #15. اللي بره
            // الشاشة **أفقيًا بالكامل** بيتخطى، والعدد بيتقال في اللوج عشان مايبقاش إخفاء.
            val b = n.boundsInRoot
            if (win != null && (b.right <= 0f || b.left >= win.first.toFloat())) { offCanvas++; return@forEach }
            clipped(n)?.let { cut++; report("$screen at ${screenDp()} font ${config().fontScale}: «${textOf(n)}» $it") }
            if (win != null) offscreen(n, win)?.let { off++; report("$screen at ${screenDp()} font ${config().fontScale}: «${textOf(n)}» $it") }
        }
        val total = cut + off
        if (total > 20) problem("$screen at ${screenDp()} font ${config().fontScale}: ${total - 20} more cut/off-window texts are not listed above (truncated=$cut offscreen=$off)")
        log("TEXTS screen=$screen font=${config().fontScale} size=${screenDp()} texts=${texts.size} truncated=$cut offscreen=$off offCanvas(closed drawer)=$offCanvas")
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
     * «1,000,000 ج.م» in a right-to-left line: the currency must sit to the LEFT
     * of the digits, and the digits themselves must stay left-to-right. Both are
     * read off the drawn layout, not off the string.
     *
     * The app draws money in one of two shapes, and both are judged:
     *  - one node holding the number and «ج.م» (a single `Text` with
     *    `money.text(...)`): the per-character boxes of that paragraph are read;
     *  - two nodes, `Text(amount)` + `Text(" ج.م")` (`MoneyText`,
     *    AccountsScreen.kt:456): the currency node has to sit entirely to the left
     *    of the digits node on the same line, and the digits' own boxes still have
     *    to increase left to right.
     * Only the first shape was handled, so on the payments list — which uses the
     * second — the check found no «ج» inside the amount node and reported it as a
     * missing prerequisite instead of measuring anything.
     */
    protected fun checkCurrencyLeftOfNumber(screen: String, amount: String) {
        val hits = flatten().filter { textOf(it) == amount }
        if (hits.isEmpty()) {
            skippedStep("«$amount» on $screen", "not on the screen")
            return
        }
        var node = hits[0]
        // الصف اللي تحت الطية: بنسحبه مرة قبل أي حكم. العقدة اللي في الشجرة بمساحة صفر
        // مش «مش موجودة» — دي صف لسه ماتسحبش. #283 قالها حرفيًا: «the node is in the
        // tree with no area on screen (scrolled out or clipped)».
        if (node.boundsInRoot.width < 1f || node.boundsInRoot.height < 1f) {
            val all = rule.onAllNodesWithText(amount)
            val n = runCatching { all.fetchSemanticsNodes().size }.getOrDefault(0)
            for (i in 0 until n) {
                runCatching { bringOnScreen(all[i], hasText(amount)) }
                rule.waitForIdle()
            }
            Thread.sleep(300)
            node = flatten().filter { textOf(it) == amount }
                .maxByOrNull { it.boundsInRoot.width * it.boundsInRoot.height } ?: node
        }
        // عقدة مساحتها صفر: `boundsInRoot` بتتقصّ على حدود الـclip، فالنص في الشجرة ومش على
        // الشاشة، و`layoutOfNode` بيرجّع كل x = 0. الحكم اللي طلع من كده في #270:
        // «the digits of «1,000,000» are not left-to-right (index 2 at x=9.0, after 9.0)»
        // — رقمين في نفس الإحداثي، وهو ماقاسش حاجة. الحكم الصح: متقاسش.
        val nb = node.boundsInRoot
        if (nb.width < 1f || nb.height < 1f) {
            skippedStep(
                "«$amount» on $screen",
                "the node is in the tree with no area on screen (scrolled out or clipped), so " +
                    "neither the digit order nor the currency position was measured"
            )
            return
        }
        val text = textOf(node)
        val firstDigit = text.indexOfFirst { it.isDigit() }
        val lastDigit = text.indexOfLast { it.isDigit() }
        if (firstDigit < 0) {
            skippedStep("«$amount» on $screen", "no digit in that label")
            return
        }
        val layout = layoutOfNode(node)
        if (layout == null) {
            skippedStep("«$amount» on $screen", "no text layout to read")
            return
        }
        // ١) الأرقام نفسها من الشمال لليمين — في الحالتين.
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
        // ٢) العملة شمال الأرقام.
        val cur = text.indexOf('ج')
        if (cur >= 0) {
            val cx = layout.getBoundingBox(cur).center.x
            val dx = layout.getBoundingBox(firstDigit).center.x
            log("BIDI $screen «$text» one-node currencyX=$cx firstDigitX=$dx")
            if (cx >= dx) {
                problem("$screen: the currency sits to the right of the amount (ج.م x=$cx, first digit x=$dx); in RTL it belongs on the left")
            }
            return
        }
        // ٣) العملة عقدة تانية على نفس السطر.
        val band = node.boundsInRoot
        if (band.width < 1f || band.height < 1f) {
            problem("$screen: «$amount» has no area on screen, so the currency has no position to judge")
            return
        }
        val currency = flatten()
            .filter {
                val b = it.boundsInRoot
                b.width > 1f && textOf(it).contains("ج.م") && b.bottom > band.top && b.top < band.bottom
            }
            .minByOrNull { kotlin.math.abs(it.boundsInRoot.left - band.left) }
        if (currency == null) {
            problem("$screen: «$amount» is drawn without its «ج.م» on the same line, so the currency has no position to judge")
            return
        }
        val c = currency.boundsInRoot
        log(
            "BIDI $screen «$text» two-node currency=${c.left.toInt()}..${c.right.toInt()} " +
                "digits=${band.left.toInt()}..${band.right.toInt()}"
        )
        if (c.right > band.left + 1f) {
            problem(
                "$screen: the currency is not to the left of the amount — currency " +
                    "x=${c.left.toInt()}..${c.right.toInt()}px, amount x=${band.left.toInt()}..${band.right.toInt()}px"
            )
        }
    }

    // ------------------------------------------------------------- app flows

    /**
     * «+ حجز جديد» with a brand-new patient: the only way extreme data gets into
     * the demo build without editing it.
     *
     * Two things that are not the form can block the dialog: the message card a
     * previous save leaves at the top of the screen («الحجز اتسجل» + «تمام») sits
     * over the «+ حجز جديد» button and eats the tap, and a form left open by a
     * refused save swallows the next tap as well. Both are cleared, the tap is
     * retried once, and a dialog that still does not open is reported with what
     * the screen actually reads — instead of an eight-second wait that ends in
     * "prerequisite not met".
     */
    protected fun newBooking(name: String, phone: String): Boolean {
        if (!tapTab("الحجوزات")) return false
        if (!openBookingForm()) return false
        runCatching {
            rule.onNodeWithTag("booking_new_name").performClick()
            rule.onNodeWithTag("booking_new_name").performTextInput(name)
        }.onFailure { skippedStep("type the name", it.message ?: "failed") }
        rule.waitForIdle()
        if (phone.isNotEmpty()) typeIntoFieldBelow("booking_new_name", phone)
        if (!clickText("حفظ الحجز")) {
            skippedStep("save the booking", "«حفظ الحجز» was not on the dialog")
            return false
        }
        rule.waitForIdle()
        // الحوار بيقفل نفسه لما الحفظ ينجح (BookingsScreen: onSaved). لو فضل مفتوح
        // يبقى التطبيق رفض الحفظ، وسبب الرفض — بنص التطبيق — بيتكتب هنا بدل ما
        // الاختبار يقول «الحجز مااتسجلش» من غير سبب.
        if (!waitGone("booking_new_name", 6_000)) {
            problem("the booking was not saved: the dialog stayed open and reads: " + dialogReads())
            return false
        }
        return true
    }

    /** The booking form, opened from a clean screen. One retry, then the reason. */
    private fun openBookingForm(): Boolean {
        repeat(2) { attempt ->
            // كارت الرسالة اللي حفظ قبله بيسيبه فوق زرار «+ حجز جديد» بياكل الدوسة،
            // فبيتشال قبل كل محاولة (ومابيعملش حاجة لو مش موجود).
            if (dismissMessageCard() || attempt > 0) {
                Thread.sleep(300)
                rule.waitForIdle()
            }
            if (!waitForTag("bookings_new", 8_000)) {
                skippedStep("new booking", "«+ حجز جديد» never appeared")
                return false
            }
            runCatching { rule.onNodeWithTag("bookings_new").performClick() }
                .onFailure {
                    skippedStep("new booking", "the tap on «+ حجز جديد» failed (${it.message})")
                    return false
                }
            rule.waitForIdle()
            if (waitForTag("booking_new_name", 5_000)) return true
            // الرفض مش «الحوار مافتحش»: التطبيق بيرفض يفتح الفورم أصلًا لغير المدير
            // (BookingsScreen.kt:292 «مش ضمن صلاحياتك — الحجز صلاحية المدير»). الرسالتين
            // كانوا بيتكتبوا بنفس الجملة، فحكم على الشاشة اللي ورا الرفض مااتشافتش.
            val refusal = allTexts().firstOrNull { it.contains("مش ضمن صلاحياتك") }
            if (refusal != null) {
                skippedStep(
                    "new booking",
                    "the app refused the form: «$refusal» — this identity cannot book, so the " +
                        "screen behind the refusal was never measured"
                )
                return false
            }
            log("SEED the booking dialog did not open (attempt ${attempt + 1}); the screen reads: " + allTexts().take(25))
        }
        problem("the booking dialog never opened on «+ حجز جديد», and the screen reads: " + dialogReads())
        return false
    }

    /** The «تمام» card a save leaves over the top of the screen, where the buttons are. */
    protected fun dismissMessageCard(): Boolean {
        if (rule.onAllNodesWithText("تمام").fetchSemanticsNodes().isEmpty()) return false
        val ok = clickText("تمام")
        rule.waitForIdle()
        log("DISMISS the message card («تمام») tapped=$ok")
        return ok
    }

    /** Waits for a tagged node to leave the tree: a dialog that closed itself. */
    protected fun waitGone(tag: String, timeoutMs: Long): Boolean = runCatching {
        rule.waitUntil(timeoutMs) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty() }
    }.isSuccess

    private fun dialogReads(): String = allTexts().take(25).joinToString(" | ")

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
        if (!waitForText("تحصيل النهاردة", 8_000)) {
            // PaymentsScreen.kt:78: من غير can("accounts") الشاشة بترسم «الفلوس دي صلاحية
            // المدير» وبترجع، فالحقول مش موجودة. ده مش عيب في الشاشة، ده الهوية.
            val gate = allTexts().firstOrNull { it.contains("صلاحية المدير") }
            if (gate != null) {
                skippedStep(
                    "open payments",
                    "the app refuses the screen for this identity: «$gate» — no amount field " +
                        "exists on it, so nothing about a payment row was measured"
                )
                return false
            }
            skippedStep("open payments", "the screen never came up")
            return false
        }
        if (!openPaymentDialog()) return false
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
        if (!clickText("احفظ")) {
            skippedStep("save the payment", "«احفظ» was not on the dialog")
            return false
        }
        rule.waitForIdle()
        // نفس قاعدة الحجز: الحوار بيقفل لما الحفظ ينجح. لو فضل مفتوح، سبب الرفض
        // (سقف المبلغ مثلًا) هو اللي بيتكتب — مش «الدفعة مش في الليستة».
        if (!waitGone("payment_amount", 6_000)) {
            problem("the payment was not saved: the dialog stayed open and reads: " + dialogReads())
            return false
        }
        return true
    }

    /** The payment dialog, opened from a clean screen. One retry, then the reason. */
    private fun openPaymentDialog(): Boolean {
        repeat(2) { attempt ->
            // كارت الرسالة اللي حفظ قبله بيسيبه فوق زرار «+ حجز جديد» بياكل الدوسة،
            // فبيتشال قبل كل محاولة (ومابيعملش حاجة لو مش موجود).
            if (dismissMessageCard() || attempt > 0) {
                Thread.sleep(300)
                rule.waitForIdle()
            }
            if (!clickText("+ دفعة")) {
                skippedStep("new payment", "«+ دفعة» is not on the payments screen")
                return false
            }
            rule.waitForIdle()
            if (waitForTag("payment_patient", 5_000)) return true
            log("SEED the payment dialog did not open (attempt ${attempt + 1}); the screen reads: " + allTexts().take(25))
        }
        problem("the payment dialog never opened on «+ دفعة», and the screen reads: " + dialogReads())
        return false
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
    /** مبلغ من سبع خانات، **وسقف التطبيق نفسه**: `Money.MAX_POUNDS` = 1,000,000،
     *  وأي مبلغ أكبر بيرجع «المبلغ لازم يكون أكبر من صفر وأقل من 1,000,000 ج.م»
     *  (PaymentsScreen.recordPayment ← Money.isValidAmount). الرقم القديم
     *  1,234,567 كان فوق السقف، فالدفعة كانت بتترفض والدليل كان سطر
     *  «المبلغ مش في الليستة» — أي إن الاختبار كان بيطالب التطبيق بحاجة
     *  التطبيق بيمنعها بنصّها. */
    const val SEVEN_DIGITS = "1000000"

    /** المبلغ زي ما التطبيق بيرسمه. `MoneyText` بيرسم الرقم و«ج.م» عقدتين
     *  منفصلتين (AccountsScreen.kt:456)، فالمكتوب هنا هو عقدة الرقم، والعملة
     *  بتتدوّر في نفس السطر في `checkCurrencyLeftOfNumber`. */
    const val SEVEN_DIGITS_MONEY = "1,000,000"
}

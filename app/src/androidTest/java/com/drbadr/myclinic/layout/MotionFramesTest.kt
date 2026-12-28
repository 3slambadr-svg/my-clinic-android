package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * فريمات في وسط الحركة، مش بعد ما الشاشة تسكن.
 *
 * إسلام بيحكم على بند «الأنيميشن والانتقالات» بعينه، وصورة بعد الاستقرار مابتوريش
 * الحركة أصلاً: كل الفحوص التانية بتصوّر بعد `waitForIdle` + 350ms، وده بالظبط اللي
 * بيخفي العطل. هنا الساعة بتتقفل (`autoAdvance = false`) والساعة بتتقدم بإيدينا،
 * فالفريم بيتاخد عند زمن معروف.
 *
 * الدرج هو السؤال الأول: «بيصغّر ولا بيقفل؟» والعيب المحتمل فريم واحد — اللوح بيتقصّ
 * لـ٣٠٪ لحظة ما الحالة تبقى `Closed`، ولو ده حصل قبل ما اللوح يخرج بفريم، هيبان شريط
 * ٣٠٪ لفريم. عشان كده التصفير ده بيتصوّر كل ~٣٠ms (٠/٣٠/٦٠/٩٠/١٢٠) مش عند ٠ و١٢٠
 * وبس، وبيتكرر ٣ مرات (العيب ده بيبان مرة ويغيب مرة).
 *
 * كل فريم بيتطبع بسطرين:
 *   `DRAWER r=<دورة> t=<ms>ms width=<px> textX=<l>..<r> file=…`
 *   `MOTION frame=<tag> t=<ms>ms file=… money=… texts=…`
 * والعرض الرقمي اللي في السطر ده هو حدود الصف في الـsemantics (المحتوى)، مش عرض
 * اللوح الظاهر بالبكسل — الاتنين بيتقارنوا بعدين: لو اللوح بيتزحلق، العرض الظاهر
 * بينقص بمقدار ما المحتوى بيتحرك؛ ولو بيتصغّر، العرض بينقص والمحتوى واقف.
 */
@RunWith(AndroidJUnit4::class)
class MotionFramesTest : LayoutTestBase() {

    private fun shotDir(): File = File(
        InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
        "layout-evidence/layout-shots"
    )

    private fun frame(tag: String, ms: Long) {
        // الساعة مقفولة: لازم نسيب الرسم الحالي يوصل للسطح قبل ما نصوره.
        runCatching { InstrumentationRegistry.getInstrumentation().waitForIdleSync() }
        val bmp: Bitmap? = runCatching {
            InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        }.getOrNull()
        if (bmp == null) {
            log("MOTION-FRAME-FAILED tag=$tag t=${ms}ms: takeScreenshot returned null")
            problem("motion frame $tag at ${ms}ms: no frame — there is no picture of this moment")
            return
        }
        val dir = shotDir()
        dir.mkdirs()
        val name = "motion-$tag-f${config().fontScale}-${screenDp()}"
        runCatching {
            FileOutputStream(File(dir, name + ".png")).use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
        val texts = runCatching {
            flatten().map { textOf(it).trim() }.filter { it.isNotEmpty() }.distinct().take(14)
        }.getOrDefault(emptyList())
        val money = runCatching { moneyBounds() }.getOrDefault("none")
        log("MOTION frame=$tag t=${ms}ms file=$name.png ${bmp.width}x${bmp.height} money=$money texts=${texts.joinToString(" | ")}")
    }

    /** حدود أول نص فلوس على الشاشة — بيفضل هو هو لو الرقم مابيتحركش. */
    private fun moneyBounds(): String {
        val n = flatten().firstOrNull { textOf(it).contains("ج.م") } ?: return "none"
        val b = n.boundsInRoot
        return "«${textOf(n)}» ${b.left.toInt()},${b.top.toInt()}..${b.right.toInt()},${b.bottom.toInt()}"
    }

    /** أوسع صف نص في الدرج — مقاسه الطبيعي، وموضعه هو اللي بيتحرك مع الزحلقة. */
    private fun drawerRow(): androidx.compose.ui.semantics.SemanticsNode? =
        flatten().filter { onCanvas(it) && textOf(it).trim().isNotEmpty() }
            .maxByOrNull { it.boundsInRoot.width }

    private fun drawerWidth(): String {
        val widest = drawerRow() ?: return "none"
        val b = widest.boundsInRoot
        return "w=${b.width.toInt()}px"
    }

    private fun drawerTextX(): String {
        val widest = drawerRow() ?: return "none"
        val b = widest.boundsInRoot
        return "${b.left.toInt()}..${b.right.toInt()} «${textOf(widest).trim()}»"
    }

    /**
     * الدرج وهو بيتقفل: عرض صفوفه وموضعها في كل فريم من أول ١٢٠ms، ٣ مرات.
     *
     * الفحص مش بيفشل لوحده على رقم: بيطبع الأرقام والصور، والحكم على «صغّر ولا قفل»
     * بيتقال من المقارنة بين عرض المحتوى وحركته. الفشل هنا لغياب الدليل بس
     * (مفيش صورة، أو الدرج مافتحش) — مش لرقم مش عاجبنا.
     */
    @Test
    fun theDrawerKeepsItsContentWhileItCloses() {
        val steps = longArrayOf(0, 30, 60, 90, 120)
        var rounds = 0
        for (round in 1..3) {
            rule.mainClock.autoAdvance = true
            if (!openDrawer()) {
                log("MOTION round $round: the drawer did not open")
                skippedStep("motion drawer close", "the drawer did not open from «القائمة»")
                break
            }
            rule.mainClock.autoAdvance = false
            rule.mainClock.advanceTimeBy(50)
            frame("drawer-r$round-open", 600)
            log("DRAWER r=$round open ${drawerWidth()} textX=${drawerTextX()}")

            // القفل من مسار المستخدم: BACK، وبيعدي على نفس أنيميشن الدرج.
            pressBack()
            var at = 0L
            for (t in steps) {
                if (t > at) {
                    rule.mainClock.advanceTimeBy(t - at)
                    at = t
                }
                frame("drawer-r$round-t$t", t)
                log("DRAWER r=$round t=${t}ms ${drawerWidth()} textX=${drawerTextX()}")
            }
            // الساعة لسه مقفولة: الفريم اللي بعد الاستقرار بيتاخد بنفس الطريقة.
            rule.mainClock.advanceTimeBy(700)
            frame("drawer-r$round-settled", 720)
            log("DRAWER r=$round t=720ms ${drawerWidth()} textX=${drawerTextX()}")
            // **وبالوقت الحقيقي.** ساعة الاختبار بتتحكم في الأنيميشن اللي جوه الـcomposition،
            // وممكن تكون مش هي نفس الساعة اللي بتقفل الدرج. الفريم ده بيتاخد بعد ثانية
            // حقيقية من دوسة الإغلاق: لو الدرج لسه على الشاشة هنا، العيب مش في ساعة الاختبار.
            rule.mainClock.autoAdvance = true
            Thread.sleep(1000)
            frame("drawer-r$round-realtime", 1000)
            log("DRAWER r=$round t=realtime1s ${drawerWidth()} textX=${drawerTextX()}")
            rounds++
        }
        log("DRAWER rounds=$rounds")
        if (rounds == 0) {
            finish("motion drawer close")
            return
        }
        finish("motion drawer close")
    }

    @Test
    fun theMoneyTotalNeverSlidesIn() {
        rule.mainClock.autoAdvance = true
        rule.mainClock.advanceTimeBy(50)
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(500)
        frame("money-00-before", 0)

        val opened = clickText("المصروفات") || clickText("الحسابات") || clickText("المدفوعات")
        if (!opened) {
            log("MOTION none of «المصروفات»/«الحسابات»/«المدفوعات» is on the screen")
            skippedStep("motion money", "no money screen could be opened from this screen")
            finish("motion money")
            return
        }
        frame("money-01-open-t0", 0)
        rule.mainClock.advanceTimeBy(120)
        frame("money-02-open-t120", 120)
        rule.mainClock.advanceTimeBy(700)
        frame("money-03-settled", 820)
        rule.mainClock.autoAdvance = true
        finish("motion money")
    }

    @Test
    fun aBackPressMidTransitionDrawsTheNextScreenWhole() {
        rule.mainClock.autoAdvance = true
        rule.mainClock.advanceTimeBy(50)
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(500)
        val opened = clickText("المصروفات") || clickText("الحسابات")
        if (!opened) {
            log("MOTION no screen to come back from")
            skippedStep("motion back", "no screen could be opened from this screen")
            rule.mainClock.autoAdvance = true
            finish("motion back")
            return
        }
        rule.mainClock.advanceTimeBy(700)
        frame("back-00-on-screen", 0)

        // الرجوع وسط ما الشاشة لسه بتتفتح: بنرجع قبل ما الساعة توصل للاستقرار.
        rule.mainClock.advanceTimeBy(60)
        pressBack()
        frame("back-01-mid-t0", 0)
        rule.mainClock.advanceTimeBy(120)
        frame("back-02-mid-t120", 120)
        rule.mainClock.advanceTimeBy(700)
        frame("back-03-settled", 820)
        rule.mainClock.autoAdvance = true
        finish("motion back")
    }
}

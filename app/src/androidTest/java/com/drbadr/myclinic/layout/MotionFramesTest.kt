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
 * فالفريم بيتاخد عند زمن معروف: 0ms، 120ms، وبعد الاستقرار.
 *
 * التلاتة اللي بيتقاسوا:
 *  1. الدرج وهو بيتقفل — بيصغّر ولا بيقفل بعرضه؟ (عرض صفوف الدرج في كل فريم)
 *  2. شاشة فيها رقم فلوس وهي بتفتح — الرقم ثابت من أول فريم؟ (حدود نص الفلوس)
 *  3. دوسة رجوع وسط انتقال — الشاشة اللي ورا كاملة ولا نصها؟
 *
 * كل فريم بيتطبع بسطر `MOTION frame=<tag> t=<ms>ms file=… texts=…` وبيتكتب في
 * `layout-evidence/layout-shots`، فالصورة والدليل بيوصلوا مع الشجرة.
 */
@RunWith(AndroidJUnit4::class)
class MotionFramesTest : LayoutTestBase() {

    private fun frame(tag: String, ms: Long) {
        val bmp: Bitmap? = runCatching {
            InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        }.getOrNull()
        if (bmp == null) {
            log("MOTION-FRAME-FAILED tag=$tag t=${ms}ms: takeScreenshot returned null")
            problem("motion frame $tag at ${ms}ms: no frame — there is no picture of this moment")
            return
        }
        val dir = File(
            InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "layout-evidence/layout-shots"
        )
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

    /** عرض أوسع صف في الدرج — بيقول إذا كان الدرج بيصغّر وهو بيتقفل. */
    private fun drawerWidth(): String {
        val rows = flatten().filter { onCanvas(it) && textOf(it).trim().isNotEmpty() }
        val widest = rows.maxByOrNull { it.boundsInRoot.width } ?: return "none"
        val b = widest.boundsInRoot
        return "w=${b.width.toInt()}px «${textOf(widest)}» ${b.left.toInt()}..${b.right.toInt()}"
    }

    @Test
    fun theDrawerShowsItsRowsFromTheFirstFrame() {
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(500)
        frame("drawer-00-before", 0)

        if (!clickText("القائمة")) {
            log("MOTION the drawer opener «القائمة» was not on the screen")
            skippedStep("motion drawer", "the drawer opener «القائمة» is not on this screen")
            finish("motion drawer")
            return
        }
        rule.mainClock.advanceTimeBy(600)
        frame("drawer-01-open", 600)
        log("MOTION drawer open ${drawerWidth()}")

        // القفل: BACK هو نفس مسار «رجوع» اللي المستخدم بيدوسه، وبيمر بالأنيميشن نفسه.
        pressBack()
        frame("drawer-02-close-t0", 0)
        log("MOTION drawer closing at 0ms ${drawerWidth()}")
        rule.mainClock.advanceTimeBy(120)
        frame("drawer-03-close-t120", 120)
        log("MOTION drawer closing at 120ms ${drawerWidth()}")
        rule.mainClock.advanceTimeBy(600)
        frame("drawer-04-close-settled", 720)
        log("MOTION drawer closed ${drawerWidth()}")
        finish("motion drawer")
    }

    @Test
    fun theMoneyTotalNeverSlidesIn() {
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
        finish("motion money")
    }

    @Test
    fun aBackPressMidTransitionDrawsTheNextScreenWhole() {
        rule.mainClock.autoAdvance = false
        rule.mainClock.advanceTimeBy(500)
        val opened = clickText("المصروفات") || clickText("الحسابات")
        if (!opened) {
            log("MOTION no screen to come back from")
            skippedStep("motion back", "no screen could be opened from this screen")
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
        finish("motion back")
    }
}

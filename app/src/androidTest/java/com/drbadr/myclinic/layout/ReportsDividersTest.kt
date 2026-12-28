package com.drbadr.myclinic.layout

import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.hasScrollAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * التقارير وفيها أرقام، والصورة اللي بتورّي السطور وخط الفاصل بينها.
 *
 * خط الفواصل (b78b549e) مالوش فحص بيقيسه، والفحص الوحيد اللي بيقرب من الشاشة
 * (`doctor_opens_reports_with_numbers`) كان بيفتح على «النهاردة» — يوم فاضي في
 * الفيكستشر — فكان بيقول «مفيش أرقام» على شاشة صح. الصورة دي هي الدليل: الشاشة
 * بفترة فيها حركة، والسطور اللي بينها الخط.
 */
@RunWith(AndroidJUnit4::class)
class ReportsDividersTest : LayoutTestBase() {

    /** مسار الصورة اللي `shot()` بيكتبها، عشان نقدر نشيلها لو مالهاش دليل. */
    private fun windowW(): Float =
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
            .targetContext.resources.displayMetrics.widthPixels.toFloat()

    private fun shotDirFor(name: String): String =
        java.io.File(
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
                .targetContext.filesDir, "layout-evidence/layout-shots/$name-f" + config().fontScale +
                "-" + screenDp() + ".png"
        ).absolutePath

    @Test
    fun reportsWithMovementShowTheRows() {
        if (!waitIdentityReady(20_000)) {
            skippedStep("identity ready", "the app never reached a ready identity")
            finish("reports with movement")
            return
        }
        if (!tapTab("التقارير")) {
            skippedStep("the reports tab", "tapping «التقارير» did not open the screen")
            finish("reports with movement")
            return
        }
        rule.waitForIdle()
        // «النهاردة» فاضية في بيانات النسخة التجريبية (الدفعات قبل يومين و٩ أيام)،
        // و«أسبوع» فيها ٢٠٠ و٢٥٠ — الفترة اللي ليها سطور أصلاً.
        if (!clickText("أسبوع")) log("REPORTS «أسبوع» was not found — measuring the period the screen opened on")
        rule.waitForIdle()
        Thread.sleep(400)
        val money = flatten().count { textOf(it).contains("ج.م") }
        log("REPORTS money-nodes=$money at ${screenDp()} font ${config().fontScale}")
        if (money == 0) problem("reports: no money on the screen, so there is nothing to photograph")
        checkEveryText("reports with movement")
        shot("reports-with-movement")
        // الفواصل بين سطور القوايم (`if (i != rows.lastIndex) HorizontalDivider`)، ومفيش خط
        // تحت آخر سطر — فالشاشة اللي كل قوايمها سطر واحد مابتوريش خط فاصل أصلاً. السحب
        // بيوصل جدول المرضى/المدفوعات اللي فيه أكتر من سطر.
        // الفواصل بين سطور القوايم، ومفيش خط تحت آخر سطر: الشاشة اللي كل قوايمها سطر واحد
        // مابتوريش خط فاصل أصلاً. السحب بيوصل جدول المرضى/المدفوعات اللي فيه أكتر من سطر.
        //
        // الصفوف: مساحة > 0 وجوّه الشاشة. `money-nodes` كان بيعدّ عقد 0×0 برّه الشاشة،
        // وده اللي خلّى صورة مالهاش سطر جديد تبان دليل.
        fun moneyRows(): List<androidx.compose.ui.semantics.SemanticsNode> = flatten().filter {
            textOf(it).contains("ج.م") &&
                it.boundsInRoot.width >= 1f && it.boundsInRoot.height >= 1f && onCanvas(it)
        }
        fun rowsLine(tag: String): Triple<Int, Float, Float> {
            val rows = moneyRows()
            val first = rows.firstOrNull()
            val last = rows.lastOrNull()
            fun at(n: androidx.compose.ui.semantics.SemanticsNode?) = if (n == null) "none"
            else "«${textOf(n)}» at ${n.boundsInRoot.left.toInt()},${n.boundsInRoot.top.toInt()}" +
                "..${n.boundsInRoot.right.toInt()},${n.boundsInRoot.bottom.toInt()}"
            log("REPORTS rows-$tag=${rows.size} first=${at(first)} last=${at(last)}")
            return Triple(rows.size, first?.boundsInRoot?.top ?: -1f, last?.boundsInRoot?.bottom ?: -1f)
        }
        val before = rowsLine("before")
        val beforeRows = before.first
        val scrollables = runCatching {
            rule.onAllNodes(androidx.compose.ui.test.hasScrollAction(), useUnmergedTree = true)
                .fetchSemanticsNodes()
        }.getOrDefault(emptyList())
        if (scrollables.isEmpty()) {
            // مفيش عقدة بتتزحلق: مفيش دليل على الفواصل، فالصورة بتتشال بدل ما تفضل دليل كدّاب.
            log("NO-SCROLLABLE on the reports screen at ${screenDp()}: the list cannot be reached " +
                "from the semantics tree, so the rows below the fold were never measured")
            val stale = java.io.File(shotDirFor("reports-with-movement-rows"))
            if (stale.exists()) stale.delete()
        } else run {
            // أطول عقدة قابلة للسحب = منطقة المحتوى، مش الجذر ومش الشريط.
            // أطول عقدة قابلة للسحب كانت **درج مقفول** برّه الشاشة: تشغيل 392 طلّع
            // scrollable[2] at 1080,0..1960,2138 على نافذة 1080 — يعني x بيبدأ عند حافة
            // الشاشة. الفلتر: العقدة لازم تكون على الشاشة، وبعدها الأطول.
            val onScreen = scrollables.indices.filter { i ->
                val b = scrollables[i].boundsInRoot
                b.width >= 1f && b.height >= 1f && b.right > 0f && b.left < windowW()
            }
            if (onScreen.isEmpty()) {
                log("NO-SCROLLABLE on the reports screen at ${screenDp()}: every scrollable node " +
                    "is off the window (the closed drawer), so the rows below the fold were never measured")
                val stale = java.io.File(shotDirFor("reports-with-movement-rows"))
                if (stale.exists()) stale.delete()
                return@run
            }
            val idx = onScreen.maxByOrNull { scrollables[it].boundsInRoot.height }!!
            val box = scrollables[idx].boundsInRoot
            log("REPORTS scrollable[${idx}] at ${box.left.toInt()},${box.top.toInt()}" +
                "..${box.right.toInt()},${box.bottom.toInt()} h=${box.height.toInt()}")
            repeat(3) {
                runCatching {
                    rule.onAllNodes(androidx.compose.ui.test.hasScrollAction(), useUnmergedTree = true)[idx]
                        .performTouchInput { swipeUp() }
                }
                rule.waitForIdle()
                Thread.sleep(250)
            }
            val after = rowsLine("after")
            val afterRows = after.first
            // **الحركة مش عدد.** «العدد لازم يزيد» شرط غلط: تشغيل #399 على font2 حرّك القايمة
            // فعلاً (أول صف من y=905 لـy=177) والعدد قل 6→5 لأن صف خرج من الشاشة — فالصورة
            // اللي فيها فاصل المدفوعات اتشالت. الحركة = طرف من طرفي القايمة اتحرك أكتر من 24dp.
            val movedFirst = Math.abs(after.second - before.second)
            val movedLast = Math.abs(after.third - before.third)
            val moved = movedFirst > 24f || movedLast > 24f
            log("REPORTS movement firstTop=${before.second.toInt()}->${after.second.toInt()} " +
                "lastBottom=${before.third.toInt()}->${after.third.toInt()} " +
                "rows=${beforeRows}->${afterRows} moved=$moved " +
                "(a move is >24dp on either end; the row count is information, not a gate)")
            if (!moved) {
                // مفيش حركة على أي طرف: الصورة مش دليل، فبتتشال بدل ما تفضل على إنها دليل.
                log("REPORTS the scroll moved neither end by more than 24dp, so the rows below " +
                    "the fold were never reached and the shot is not kept")
                val stale = java.io.File(shotDirFor("reports-with-movement-rows"))
                if (stale.exists()) stale.delete()
            } else {
                shot("reports-with-movement-rows")
            }
        }
        finish("reports with movement")
    }
}

package com.drbadr.myclinic.layout

import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Every screen the doctor opens, at font scale 2.0 — the accessibility setting a
 * user with poor eyesight turns on, and the one nothing in the gate has ever
 * measured.
 *
 * Each screen is judged by the same three invariants: no text was cut off
 * (overflow or ellipsis), no text sits outside the window, and no two labels are
 * drawn on top of each other. Truncations are logged for every screen so the
 * report can name them; the bottom-bar labels are asserted, because a tab whose
 * word is cut is a tab the doctor cannot read.
 */
@RunWith(AndroidJUnit4::class)
class FontScaleSweepTest : LayoutTestBase() {

    @Test
    fun everyTabAtFontScale2() {
        setFontScale(2.0f)
        listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد").forEach { tab ->
            if (!tapTab(tab)) return@forEach
            // الشاشة سكنت فعلًا قبل ما تتقاس — مش ٤٠٠ms وخلاص.
            settleScreen("tab $tab")
            sweepScreen("tab $tab")
        }
        finish("every bottom tab at font 2.0")
    }

    @Test
    fun everyDrawerScreenAtFontScale2() {
        setFontScale(2.0f)
        listOf(
            "الحسابات", "المصروفات", "مستلزمات العيادة", "الروشتات",
            "الإشعارات", "الإعدادات", "سجل الأخطاء"
        ).forEach { row ->
            if (!fromDrawer(row)) return@forEach
            settleScreen("drawer $row")
            sweepScreen("drawer $row")
        }
        finish("every drawer screen at font 2.0")
    }

    @Test
    fun theDrawerItselfAtFontScale2() {
        setFontScale(2.0f)
        if (!openDrawer()) {
            skippedStep("the drawer at font 2.0", "it never opened")
            finish("the drawer at font 2.0")
            return
        }
        sweepScreen("drawer open at font 2.0", overlap = false)
        finish("the drawer at font 2.0")
    }

    /**
     * عند 2.0: كلمة واحدة (النشطة) كاملة جوّه الحباية، وخمس أيقونات ليها وصف.
     *
     * قبل كده الفحص ده كان بيطلب الخمس كلمات، وكان بيدّي كل واحدة لـ`checkLabel`،
     * اللي بتحكم على **كل** عقدة بالنص في الشجرة — فصفوف الدرج المقفول (برّه الشاشة
     * على اليمين) اتقرت تابات وطلعت «بره النافذة» على 244/444/644/1644، والبار نفسه
     * مااتقاسش. التطبيق (Shell.kt: `degraded = !allFit`) بيرسم كلمة واحدة عند 2.0،
     * فالطلب القديم كان بيطلب حاجة التطبيق مابيعملهاش.
     */
    @Test
    fun bottomBarLabelsAreWholeAtFontScale2() {
        setFontScale(2.0f)
        tapTab("الرئيسية")
        rule.waitForIdle()
        val labels = listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد")
        val pill = pillBounds(labels)
        if (pill == null) log("PILL-UNKNOWN font 2.0: no common ancestor for the five icons — window only")
        val drawn = labels.filter { barLabelNodes(it).isNotEmpty() }
        log("BARF2.0 ${screenDp()} drawn=${drawn.size} $drawn")
        if (drawn.size != 1) {
            problem("at 2.0 exactly one tab label is drawn; found ${drawn.size}: $drawn")
        }
        drawn.forEach { checkBarLabel(it, pill) }
        labels.filter { it !in drawn }.forEach { l ->
            val icon = runCatching {
                rule.onAllNodesWithContentDescription(l, useUnmergedTree = true).fetchSemanticsNodes()
            }.getOrDefault(emptyList())
            if (icon.isEmpty()) {
                problem("at 2.0 «$l» has neither a word nor an icon a screen reader can name — the tab is unreachable")
            }
        }
        shot("bottom-bar-f2.0")
        finish("the bar at font 2.0: one whole label and five reachable icons")
    }
}

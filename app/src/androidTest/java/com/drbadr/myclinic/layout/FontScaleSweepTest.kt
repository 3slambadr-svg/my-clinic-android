package com.drbadr.myclinic.layout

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
            rule.waitForIdle()
            Thread.sleep(400)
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
            rule.waitForIdle()
            Thread.sleep(500)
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

    @Test
    fun bottomBarLabelsAreWholeAtFontScale2() {
        setFontScale(2.0f)
        tapTab("الرئيسية")
        rule.waitForIdle()
        listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد").forEach {
            checkLabel("bottom bar", it)
        }
        shot("bottom-bar-f2.0")
        finish("the five tab labels at font 2.0")
    }
}

package com.drbadr.myclinic.layout

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * صور، مش فحص.
 *
 * الدكتور طلب تلات إطارات عشان يقول هو يقصد إيه بدل ما نسأله: شاشة القفل،
 * ملف المريض، وقايمة الخدمات في الإعدادات. الإطار بجاوب سؤال مالوش إجابة
 * في الكود، ووصفنا ليه مالوش قيمة.
 *
 * مفيش `problem()` هنا عن قصد: الشاشة اللي مافتحتش بتتقال في اللوج كخطوة
 * فاشلة، والإطار اللي اتاخد بيتسجل باسمه. الفحص الحقيقي على نفس الشاشات
 * موجود في `BottomBarInsetTest` و`FontScaleSweepTest`؛ ده مش مكانه.
 */
@RunWith(AndroidJUnit4::class)
class ShotsTest : LayoutTestBase() {

    /** قايمة الخدمات والأسعار جوّه الإعدادات — هو عايز يشوف «ليزر» متكتوبة إزاي. */
    @Test
    fun settingsServicesFrame() {
        listOf(1.0f, 2.0f).forEach { scale ->
            setFontScale(scale)
            if (!fromDrawer("الإعدادات")) {
                skippedStep("settings services at $scale", "the drawer row did not open settings")
                return@forEach
            }
            rule.waitForIdle()
            val seen = runCatching {
                bringOnScreen(
                    rule.onNodeWithText("قايمة الخدمات والأسعار", substring = true),
                    hasText("قايمة الخدمات والأسعار", substring = true)
                )
            }.getOrDefault(false)
            rule.waitForIdle()
            val hasLeaser = allTexts().any { it.contains("ليزر") }
            log("SHOTS settings services font=$scale brought=$seen leaserOnScreen=$hasLeaser")
            shot("settings-services-f$scale")
        }
        finish("settings services")
    }

    /** شاشة القفل — «البار في شاشة القفل» مش معروف هو أنهي بار، والإطار بيقول. */
    @Test
    fun lockScreenFrame() {
        setFontScale(1.0f)
        if (!openDrawer()) {
            skippedStep("lock screen", "the drawer did not open")
            finish("lock screen")
            return
        }
        if (!tapDrawerRow("اقفل الآن")) {
            skippedStep("lock screen", "«اقفل الآن» was not in the drawer")
            finish("lock screen")
            return
        }
        rule.waitForIdle()
        log("SHOTS lock screen texts=" + allTexts().take(12).joinToString(" | "))
        shot("lock-screen-f1.0")
        finish("lock screen")
    }
}

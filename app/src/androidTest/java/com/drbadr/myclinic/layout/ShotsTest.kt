package com.drbadr.myclinic.layout

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
            // **الكارت مش في صفحة الإعدادات.** «عرض الخدمات والأسعار» صف في الإعدادات
            // بيفتح **شاشة** الخدمات (`Screens.kt:987`)، واللي في الإعدادات هو الصف بس.
            // الفحص كان بيدوّر على عنوان الشاشة جوّه الإعدادات، فمالقاهوش (`brought=false`)
            // وصوّر أول الإعدادات — فالإطار اللي وصله مكانش فيه ولا خدمة واحدة.
            val row = rule.onNodeWithText("عرض الخدمات والأسعار", substring = true)
            val opened = runCatching {
                bringOnScreen(row, hasText("عرض الخدمات والأسعار", substring = true))
                row.performClick()
                rule.waitForIdle()
                allTexts().any { it.contains("قايمة الخدمات") }
            }.getOrDefault(false)
            rule.waitForIdle()
            // «ليزر» مش في بيانات العرض المخترعة — هي خدمة في عيادته هو. اللي بنقيسه
            // هنا إن الشاشة فتحت وفيه خدمات مكتوبة، عشان الصورة تجاوب سؤاله.
            val services = allTexts().filter { it.isNotBlank() }
            log("SHOTS settings services font=$scale opened=$opened texts=${services.size}")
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

    /**
     * صفحة «المزيد» — الصورة اللي الدكتور طلبها بنفسه (٢٩/١٢) بعد ما قال إن الأربعة
     * (الرئيسية · الحجوزات · المرضى · التقارير) لسه فيها. الاختبار بيفتحها من تاب
     * «المزيد» في الشريط السفلي — نفس الطريق اللي هو بيسلكه — وبيطبع اللي عليها.
     */
    @Test
    fun moreScreenFrame() {
        if (!tapTab("الرئيسية")) {
            skippedStep("more screen", "the home tab was not on screen")
            return
        }
        settleScreen("home before more")
        if (!tapTab("المزيد")) {
            skippedStep("more screen", "the more tab was not on screen")
            return
        }
        settleScreen("more screen")
        log("SHOTS more texts=" + allTexts().joinToString(" | "))
        shot("more-screen")
        finish("more screen")
    }

    /** الشريط في آخر شاشة حقيقية، على 1.0 و2.0 — الإطار اللي بيتحكم على «الزجاج» والشريط. */
    @Test
    fun bottomBarFrame() {
        listOf(1.0f, 2.0f).forEach { scale ->
            setFontScale(scale)
            if (!tapTab("الرئيسية")) {
                skippedStep("bottom bar at $scale", "the home tab was not on screen")
                return@forEach
            }
            settleScreen("bottom bar at $scale")
            shot("bottom-bar-f$scale")
        }
        finish("bottom bar")
    }
}

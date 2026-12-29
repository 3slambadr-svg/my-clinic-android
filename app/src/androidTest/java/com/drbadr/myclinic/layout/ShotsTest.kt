package com.drbadr.myclinic.layout

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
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
     * شاشة «خلص» بعد ما يختار خدمة ويكتب خصم — الإطار اللي بيوري خانة الخصم وخانة السعر
     * بعينهم (طلبه 29/12 18:24). الإطار مش فحص: الفحص على نفس الخانتين في
     * `CheckoutDiscountTest`؛ ده عشان الدكتور يشوف الشكل قبل أي رفع.
     */
    @Test
    fun checkoutDiscountFrame() {
        setFontScale(1.0f)
        if (!tapTab("الحجوزات")) {
            skippedStep("checkout frame", "the bookings tab was not on screen")
            finish("checkout frame")
            return
        }
        settleScreen("checkout frame: bookings")
        val opened = runCatching {
            rule.onNodeWithTag("booking_row_b1").performScrollTo().performClick()
            rule.waitForIdle()
            rule.onNodeWithText("خلص وحساب").performClick()
            rule.waitForIdle()
            true
        }.getOrDefault(false)
        if (!opened) {
            skippedStep("checkout frame", "the checkout dialog did not open")
            finish("checkout frame")
            return
        }
        // خدمة من القايمة، وخصم مكتوب — عشان الإطار يوري الخانتين بمحتواهم.
        runCatching {
            rule.onNodeWithTag("checkout_pick_s1").performScrollTo().performClick()
            rule.waitForIdle()
        }
        runCatching {
            rule.onNodeWithTag("checkout_discount").performScrollTo().performTextInput("20")
            rule.waitForIdle()
        }
        settleScreen("checkout frame: dialog")
        log("SHOTS checkout texts=" + allTexts().take(16).joinToString(" | "))
        shot("checkout-discount-f1.0")
        finish("checkout frame")
    }

    /**
     * حوار «متابعة» بعد ما يدوس «شهر» — الإطار اللي بيوري إن خانة «أو تاريخ» بقت
     * بتتكتب لوحدها (طلبه ٢٩/١٢ 18:34). الفحص في `FollowUpDateFieldTest`.
     */
    @Test
    fun followUpDialogFrame() {
        setFontScale(1.0f)
        if (!tapTab("المرضى")) {
            skippedStep("follow-up frame", "the patients tab was not on screen")
            finish("follow-up frame")
            return
        }
        settleScreen("follow-up frame: patients")
        val opened = runCatching {
            rule.onNodeWithText("أحمد محمود").performScrollTo().performClick()
            rule.waitForIdle()
            rule.onNodeWithText("+ متابعة").performScrollTo().performClick()
            rule.waitForIdle()
            true
        }.getOrDefault(false)
        if (!opened) {
            skippedStep("follow-up frame", "the patient file or the follow-up dialog did not open")
            finish("follow-up frame")
            return
        }
        runCatching {
            rule.onNodeWithText("شهر").performScrollTo().performClick()
            rule.waitForIdle()
        }
        settleScreen("follow-up frame: dialog")
        log("SHOTS follow-up texts=" + allTexts().take(16).joinToString(" | "))
        shot("followup-dialog-f1.0")
        finish("follow-up frame")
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

    /**
     * **نفس الشريط بالليل** — الدكتور طلب ٢٩/١٢: قصّة ١:١ نهار وليل من نفس كوميت الـAPK.
     * الإطار النهاري لوحده مابيوريش إن الحباية مسطّحة بالليل كمان، واللون اللي فيها
     * (1C2126) بيتحكم عليه من صورة مش من الكود.
     *
     * الطريق حقيقي: «حسب النظام» في الإعدادات + `cmd uimode night yes` + إعادة إنشاء،
     * يعني نفس اللي بيحصل لما الموبايل يقلب لوحده (`ThemeFollowTest` بيقيس اللوحة،
     * ده بياخد الصورة). وفي الآخر بيرجّع النهار عشان باقي الإطارات في نفس التشغيل
     * ماتطلعش ليلية.
     */
    @Test
    fun bottomBarNightFrame() {
        setFontScale(2.0f)
        if (fromDrawer("الإعدادات")) clickTextContains("حسب النظام")
        rule.waitForIdle()
        shell("cmd uimode night yes").onFailure {
            skippedStep("bottom bar night", "the shell command for night mode failed (${it.message})")
            return
        }
        Thread.sleep(1500)
        val recreated = runCatching { rule.activityRule.scenario.recreate() }
        if (recreated.isFailure) {
            skippedStep(
                "bottom bar night",
                "the Activity could not be recreated after the night switch " +
                    "(${recreated.exceptionOrNull()?.message})"
            )
            shell("cmd uimode night no")
            return
        }
        rule.waitForIdle()
        val mask = android.content.res.Configuration.UI_MODE_NIGHT_MASK
        val night = (config().uiMode and mask) == android.content.res.Configuration.UI_MODE_NIGHT_YES
        log("SHOTS night applied=$night screen=${screenDp()}")
        if (!night) skippedStep("bottom bar night", "the device did not report night mode")
        if (!tapTab("الرئيسية")) skippedStep("bottom bar night", "the home tab was not on screen")
        settleScreen("bottom bar night")
        shot("bottom-bar-night-f2.0")
        // رجّع النهار
        shell("cmd uimode night no")
        Thread.sleep(800)
        runCatching { rule.activityRule.scenario.recreate() }
        rule.waitForIdle()
        finish("bottom bar night")
    }
}

package com.drbadr.myclinic.layout

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription

import androidx.compose.ui.test.onFirst

import androidx.compose.ui.test.click

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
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
     * **نفس الشريط نهار وليل، صريح مش حسب الجهاز** — الدكتور طلب ٢٩/١٢: قصّة ١:١
     * نهار وليل من نفس كوميت الـAPK، قبل/بعد.
     *
     * الإطار النهاري كان موجود والميللي لأ، وأسوأ من كده: الجهازين في نفس التشغيل
     * طلعوا بثيمين مختلفين (`pixel_7` ليلي و`pixel_6` نهاري في تشغيل f4376629e)،
     * فمينفعش «الإطار اللي على الجهاز» يتسمّى نهار أو ليل. الاختبار ده بيثبّت الثيم
     * من شيبس الإعدادات نفسها («فاتح» / «ليلي») وبعدين بيصوّر — فالاسم في الصورة
     * مطابق للثيم اللي اترسم.
     *
     * مفيش توقّع اتغيّر ومفيش فحص اتشال: تصوير بس. وفي الآخر بيرجّع «حسب النظام»
     * (الافتراضي) عشان باقي إطارات نفس التشغيل ماتطلعش بثيم متسيّب.
     */
    @Test
    fun bottomBarDayNightFrames() {
        setFontScale(2.0f)
        val day = themeFrame("فاتح", "bottom-bar-day-f2.0")
        // **نفس الشاشة بعد سكرول**: الدكتور عايز يشوف الكارت وهو تحت البار وبيتحرك
        // وراه (٢٩/١٢ ٢٢:١٤: «أول ما اسكرول يبان من تحتها إن الحاجات بتتحرك»).
        val dayScrolled = scrollFrame("bottom-bar-day-scrolled-f2.0")
        val night = themeFrame("ليلي", "bottom-bar-night-f2.0")
        val nightScrolled = scrollFrame("bottom-bar-night-scrolled-f2.0")
        // رجّع الافتراضي
        if (fromDrawer("الإعدادات")) clickTextContains("حسب النظام")
        rule.waitForIdle()
        log("SHOTS themes day=$day dayScrolled=$dayScrolled night=$night nightScrolled=$nightScrolled")
        finish("bottom bar day/night")
    }

    /**
     * **خانة البحث بتتقفل بلمسة بره الهيدر** (طلبه ٢٩/١٢ ٢٣:٢٥).
     *
     * كانت بتتقفل بـ«رجوع» وبتغيير الشاشة بس؛ لمسة في أي حتة تانية مالاتش بتشيل
     * التركيز فماكانتش بتتقفل. الإطارين هنا: خانة مفتوحة، وبعدها نفس الشاشة بعد لمسة
     * تحت الهيدر — الحكم في `HeaderSearchTest`، والصور دي للدكتور.
     */
    @Test
    fun searchOutsideTapFrames() {
        setFontScale(1.0f)
        if (!tapTab("الرئيسية")) {
            skippedStep("search outside tap", "the home tab was not on screen")
            finish("search outside tap")
            return
        }
        settleScreen("search: home")
        val opened = runCatching {
            rule.onAllNodesWithContentDescription("بحث").onFirst().performClick()
            rule.waitForIdle()
            rule.waitUntil(5_000) {
                rule.onAllNodes(androidx.compose.ui.test.hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
            }
            true
        }.getOrDefault(false)
        if (!opened) {
            skippedStep("search outside tap", "the search field did not open")
            finish("search outside tap")
            return
        }
        shot("search-open-f1.0")
        // لمسة في نص الشاشة تحت الهيدر — مش على الخانة ومش على الكارت.
        runCatching {
            rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput {
                click(Offset(centerX, centerY + 350f))
            }
        }.onFailure { log("SHOTS outside tap failed: ${it.message}") }
        rule.waitForIdle()
        Thread.sleep(500)
        shot("search-closed-f1.0")
        finish("search outside tap")
    }

    /**
     * **حوار «اختار الخدمة» في فورم الحجز** — نفس تركيب حوار الصلاحيات اللي الدكتور
     * قال إنه بيقفل التطبيق (٢٩/١٢ ٢٢:٥٠): `verticalScroll` جوه حوار `GlassDialog`
     * اللي بيلف جسمه في `verticalScroll` تاني (`Glass.kt:453`).
     *
     * الاختبار ده **بيحاول يوقّع الكراش**: لو الحوار قفل التطبيق، الـjob بيرجع أحمر
     * بالـtrace الحقيقي؛ ولو فتح عادي، يبقى التركيب ده مش هو السبب وأدوّر في حوار
     * الصلاحيات نفسه.
     */
    @Test
    fun servicePickerDialogFrame() {
        setFontScale(1.0f)
        if (!tapTab("الحجوزات")) {
            skippedStep("service picker", "the bookings tab was not on screen")
            finish("service picker")
            return
        }
        settleScreen("service picker: bookings")
        val opened = runCatching {
            rule.onNodeWithText("+ حجز جديد").performClick()
            rule.waitForIdle()
            rule.onNodeWithText("+ ضيف خدمة", substring = true).performScrollTo().performClick()
            rule.waitForIdle()
            true
        }.getOrDefault(false)
        log("SHOTS service picker opened=$opened texts=" + allTexts().take(20).joinToString(" | "))
        if (opened) {
            settleScreen("service picker: dialog")
            shot("service-picker-dialog")
        }
        finish("service picker")
    }

    /**
     * إطار السبلاش — لحظة فتح التطبيق، جوه الـ٩٠٠ms.
     *
     * الـ`rule` بيفتح النشاط قبل جسم الاختبار، فالسبلاش بيكون خلص. عشان كده بنفتح
     * **نسخة تانية** من النشاط بـ`MULTIPLE_TASK` (نسخة جديدة = كومبوزيشن جديد =
     * السبلاش بيظهر من أول وجديد)، وب نصوّر من غير `waitForIdle` — أي انتظار
     * هنا بيخلّص الـ٩٠٠ms والسبلاش يختفي قبل الصورة.
     */
    @Test
    fun splashFrame() {
        val ctx = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val i = android.content.Intent(ctx, com.drbadr.myclinic.MainActivity::class.java)
            .addFlags(
                android.content.Intent.FLAG_ACTIVITY_NEW_TASK or
                    android.content.Intent.FLAG_ACTIVITY_MULTIPLE_TASK
            )
        ctx.startActivity(i)
        Thread.sleep(300)
        log("SHOTS splash frame at +300ms after a fresh activity")
        rawShot("splash")
    }

    /**
     * إطار التوست العائم — الرسالة القصيرة اللي بتطلع بدل توست النظام.
     */
    @Test
    fun toastFrame() {
        rule.activity.runOnUiThread {
            com.drbadr.myclinic.ui.FloatToast.show(rule.activity, "اتنسخ")
        }
        Thread.sleep(500)
        log("SHOTS toast frame texts=" + allTexts().take(10).joinToString(" | "))
        rawShot("toast")
    }

    /** صورة من الجهاز نفسه، من غير أي انتظار لسكون الكومبوزيشن. */
    private fun rawShot(name: String) {
        val inst = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
        val bmp = inst.uiAutomation.takeScreenshot()
        val dir = java.io.File(inst.targetContext.filesDir, "layout-evidence/layout-shots")
        dir.mkdirs()
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use {
            bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
        log("SHOTS raw $name ${bmp.width}x${bmp.height}")
    }

    /**
     * يسحب القايمة لفوق ويصوّر — الإطار اللي بيوري المحتوى وهو بيعدّي **تحت** البار.
     *
     * السحب من نص الشاشة مش من تحت: لمسة في آخر ١٠٠px كانت هتقع على الكبسولة نفسها
     * والتاب يتفتح، والصورة تبقى لشاشة تانية.
     */
    private fun scrollFrame(name: String): Boolean {
        runCatching {
            rule.onAllNodes(androidx.compose.ui.test.isRoot())[0].performTouchInput {
                swipeUp(startY = centerY + 250f, endY = centerY - 450f, durationMillis = 450)
            }
        }.onFailure { log("SCROLL failed: ${it.message}") }
        rule.waitForIdle()
        Thread.sleep(500)
        settleScreen(name)
        return shot(name) != null
    }

    /** يفتح الإعدادات، يدوس شيبس الثيم، يرجع للرئيسية، ويصوّر الشريط. */
    private fun themeFrame(themeRow: String, name: String): Boolean {
        if (!fromDrawer("الإعدادات")) {
            skippedStep(name, "the drawer row did not open settings")
            return false
        }
        val chip = rule.onAllNodesWithText(themeRow, substring = true)
        if (chip.fetchSemanticsNodes().isEmpty()) {
            skippedStep(name, "the «$themeRow» chip was not on the settings screen")
            return false
        }
        runCatching { bringOnScreen(chip[0], hasText(themeRow, substring = true)) }
        if (!clickTextContains(themeRow)) {
            skippedStep(name, "the «$themeRow» chip did not take the tap")
            return false
        }
        rule.waitForIdle()
        if (!tapTab("الرئيسية")) {
            skippedStep(name, "the home tab was not on screen after the theme switch")
            return false
        }
        settleScreen(name)
        return shot(name) != null
    }
}

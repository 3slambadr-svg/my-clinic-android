package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.RxLine
import com.drbadr.myclinic.ui.RxPaper
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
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

    /**
     * **ورقة الروشتة كما تطبع، مش كما تظهر على الشاشة.**
     *
     * الدكتور عنده روشتة ورقية بيشتغل بيها، والسؤال «التطبيق بيطبع زيها؟» مالوش إجابة
     * إلا صورة للورق نفسه. اللي بيتقاس هنا هو نفس الكود اللي الطباعة بتناديه
     * (`RxPaper.a4Page`) — نفس البكسلات اللي هتطلع على الطابعة، من غير شاشة في النص.
     *
     * الترويسة في نسخة العرض بيانات مخترعة (اسم العيادة والعنوان من الإعدادات
     * الافتراضية)، فالصورة بتجاوب على الشكل والترتيب، مش على نص الترويسة.
     */
    @Test
    fun prescriptionPrintSheet() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val rx = Prescription(
            id = "rx-shot",
            patientId = "p-shot",
            patientName = "منى عبد الرحمن",
            at = Instant.now(),
            lines = listOf(
                RxLine("Augmentin 1g", "قرص كل ١٢ ساعة", 21),
                RxLine("Brufen 600mg", "قرص عند اللزوم", 10),
                RxLine("Chlorhexidine mouthwash", "غرغرة ٣ مرات يوميًا", 1)
            )
        )
        val bmp = runCatching { RxPaper.a4Page(ctx, rx, age = "٣٢", notes = "", index = 0, dpi = 120) }
            .onFailure { log("SHOTS rx print sheet FAILED: " + it) }
            .getOrNull()
        if (bmp == null) {
            problem("rx print sheet: the page did not render")
            return
        }
        val dir = File(ctx.filesDir, "layout-evidence/layout-shots").apply { mkdirs() }
        val f = File(dir, "rx-print-sheet.png")
        FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        log("SHOTS rx print sheet ${bmp.width}x${bmp.height} pages=" + RxPaper.pageCount(ctx, rx) + " -> " + f.absolutePath)
        bmp.recycle()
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

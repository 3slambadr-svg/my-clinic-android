package com.drbadr.myclinic.layout

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * لفة واحدة على الشاشات اللي الدكتور بيشوفها في أول دقيقة، بتصوّر كل واحدة وبتسجّل
 * اللي عليها. الغرض إن الشاشات اللي محدش شافها تشتغل تتشاف مرة واحدة في رن واحد،
 * بدل ما كل شاشة تاخد لين لوحدها.
 *
 * القاعدة: خطوة تفشل ماتوقفش اللفة. بتتكتب problem وبنكمل — عشان رن واحد يقول
 * أكبر عدد من الحقائق، مش أول واحدة.
 */
@RunWith(AndroidJUnit4::class)
class VisibleProofTest : LayoutTestBase() {

    private fun drawerOpen(): Boolean =
        allTexts().any { it == "خروج" } || allTexts().any { it == "اقفل الآن" }

    /** خطوة: بتصوّر، وبتسجّل النصوص اللي على الشاشة، وبتقول لو حاجة متوقعة مش موجودة. */
    private fun step(name: String, vararg expect: String) {
        rule.waitForIdle()
        Thread.sleep(350)
        rule.waitForIdle()
        shot(name)
        val texts = allTexts()
        log("VISIBLE|$name|${texts.joinToString(" · ").take(600)}")
        for (e in expect) {
            if (texts.none { it.contains(e) }) problem("«$name»: «$e» is not on this screen")
        }
    }

    private fun go(label: String): Boolean {
        if (clickText(label)) { rule.waitForIdle(); Thread.sleep(400); return true }
        problem("could not reach «$label»")
        return false
    }

    @Test
    fun theScreensHeSeesFirst() {
        if (!setFontScale(1.0f)) { finish("visible screens"); return }
        if (!waitForText("طابور النهاردة", 25_000)) {
            skippedStep("home", "the home screen never appeared")
            finish("visible screens")
            return
        }

        // 1) الرئيسية: البار العلوي والاسم
        step("home", "طابور النهاردة")

        // 2) الدرج: ترتيب الصفوف، والإعدادات الأخيرة قبل صف الوضع الليلي
        if (openDrawer()) {
            step("drawer", "الرئيسية", "الإعدادات", "الوضع الليلي")
            // 3) الوضع الليلي من الدرج — الحاجة اللي الدكتور هيدوسها
            val tapped = runCatching { fromDrawer("الوضع الليلي") }.getOrDefault(false)
            if (!tapped) {
                problem("the drawer has no «الوضع الليلي» row to tap")
            } else {
                if (drawerOpen()) pressBack()
                rule.waitForIdle()
                Thread.sleep(700)
                val night = allTexts()
                shot("home-night")
                if (night.isEmpty()) problem("after the dark toggle the screen read as empty")
                // نرجع النهاري عشان باقي اللفة تتصور على نفس الحالة
                if (openDrawer()) {
                    if (!runCatching { fromDrawer("الوضع النهاري") }.getOrDefault(false)) {
                        problem("could not switch back to the day theme")
                    }
                    if (drawerOpen()) pressBack()
                }
            }
        } else {
            problem("the drawer did not open")
        }

        // 4) الإشعارات: الشاشتين (المديونين + أحداث اليوم)
        if (go("الإشعارات")) {
            step("bell")
        }
        if (!waitForText("طابور النهاردة", 8_000)) pressBack()

        // 5) الإعدادات: «منطقة خطر» آخر حاجة
        if (openDrawer()) {
            if (runCatching { fromDrawer("الإعدادات") }.getOrDefault(false)) {
                rule.waitForIdle(); Thread.sleep(400)
                step("settings", "منطقة خطر")
                pressBack()
            } else {
                problem("could not open الإعدادات from the drawer")
            }
        }

        // 6) الروشتات: شاشة الطباعة
        if (!waitForText("طابور النهاردة", 8_000)) pressBack()
        if (openDrawer()) {
            if (runCatching { fromDrawer("الروشتات") }.getOrDefault(false)) {
                rule.waitForIdle(); Thread.sleep(400)
                step("prescriptions")
                pressBack()
            } else {
                problem("could not open الروشتات from the drawer")
            }
        }

        finish("visible screens")
    }
}

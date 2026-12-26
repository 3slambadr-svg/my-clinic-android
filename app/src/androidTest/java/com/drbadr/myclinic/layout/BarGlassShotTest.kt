package com.drbadr.myclinic.layout

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * صورة للشريط السفلي في الوضعين: النهاري والليلي، على نفس الشاشة ونفس الخط.
 *
 * الدكتور قال إن الزجاج بيبان في النهار ومابيبانش في الليل. الفحص ده بياخد الصورتين
 * من نفس المكان بالظبط عشان المقارنة تبقى بين حاجتين متساويتين في كل حاجة إلا الثيم.
 *
 * مفيش حكم لوني هنا: الصور هي الدليل، والحكم البصري بيتاخد عليها.
 */
@RunWith(AndroidJUnit4::class)
class BarGlassShotTest : LayoutTestBase() {

    private fun nightMode(row: String): Boolean {
        if (!fromDrawer(row)) return false
        rule.waitForIdle()
        Thread.sleep(900)
        rule.waitForIdle()
        return true
    }

    @Test
    fun theBarInBothThemesAtFontOne() {
        if (!setFontScale(1.0f)) {
            finish("bar glass, both themes")
            return
        }
        if (!waitForText("طابور النهاردة", 25_000)) {
            skippedStep("home", "the home screen never appeared")
            finish("bar glass, both themes")
            return
        }
        rule.waitForIdle()
        Thread.sleep(400)
        shot("bar-glass-day")

        if (!nightMode("الوضع الليلي")) {
            skippedStep("night mode", "«الوضع الليلي» was not in the drawer")
        } else {
            shot("bar-glass-night")
            // رجّع النهاري عشان مايسمّمش اللين لباقي الاختبارات
            if (!nightMode("الوضع النهاري")) {
                log("could not switch back to the day theme")
            }
        }
        finish("bar glass, both themes")
    }
}

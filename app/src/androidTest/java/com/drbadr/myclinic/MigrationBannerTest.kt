package com.drbadr.myclinic

import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.bridge.BridgeRelease
import com.drbadr.myclinic.ui.MigrationBannerHost
import com.drbadr.myclinic.ui.MyClinicTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * حارس على نص البانر وعلى إنه بيتقفل.
 *
 * النص بالحرف مهم: الدكتور لازم يفهم إن التطبيق الجديد **مابيستبدلش** القديم، وإلا
 * مايدوسش. وأي تعديل في النص بيبان هنا كفشل، مش كسكوت.
 */
@RunWith(AndroidJUnit4::class)
class MigrationBannerTest {

    @get:Rule
    val rule = createComposeRule()

    private val release = BridgeRelease(
        versionCode = 12,
        versionName = "1.0.0 (12)-app",
        url = "https://3slambadr-svg.github.io/clinic-app/download/my-clinic-app.apk",
        md5 = "0123456789abcdef0123456789abcdef",
        size = 15046012L
    )

    @Test
    fun theBannerSaysTheNewAppSitsBesideTheOldOne() {
        rule.setContent {
            MyClinicTheme(dark = true) { MigrationBannerHost(overrideRelease = release) }
        }
        rule.onNodeWithTag("migration_banner").assertIsDisplayed()
        rule.onNodeWithText(
            "التطبيق الجديد هيتثبّت جنب القديم. بعد ما تتطمن إن كل حاجة وصلت، امسح القديم."
        ).assertIsDisplayed()
        rule.onNodeWithText("تنزيل وتثبيت").assertIsDisplayed()
    }

    @Test
    fun laterClosesTheBanner() {
        rule.setContent {
            MyClinicTheme(dark = true) { MigrationBannerHost(overrideRelease = release) }
        }
        rule.onNodeWithTag("migration_later").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("migration_banner").assertDoesNotExist()
    }
}

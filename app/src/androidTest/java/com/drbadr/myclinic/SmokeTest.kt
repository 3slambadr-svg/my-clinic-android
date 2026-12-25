package com.drbadr.myclinic

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import org.junit.Rule
import org.junit.Test

/**
 * أصغر اختبار بيقدر يفشل.
 *
 * مش بيوصف التطبيق ولا بيقيس سلوك: بيفتح MainActivity ويستنى اسم التاب الأول
 * («الرئيسية» في Shell.kt) يظهر على الشاشة. لو التطبيق وقع وهو بيفتح، أو الشاشة
 * طلعت فاضية، الاختبار ده بيفشل والـ lane بيبقى أحمر — وده كل المطلوب منه.
 */
class SmokeTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun theAppOpensAndShowsTheFirstTab() {
        val label = "الرئيسية"
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onAllNodesWithText(label).onFirst().assertIsDisplayed()
    }
}

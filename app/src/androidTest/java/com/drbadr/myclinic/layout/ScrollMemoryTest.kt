package com.drbadr.myclinic.layout

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.ui.rememberKeptScroll
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * مكان التمرير بيعيش القفل وإعادة إنشاء العملية — «نفس الشاشة ونفس مكان التمرير».
 *
 * حالتين، وكل واحدة بتقيس حاجة مختلفة عن قصد:
 *
 *  1. **القفل**: `App.kt:1235` بيبدّل الشاشة بـ`LockScreen`، يعني الشاشة **بتخرج من
 *     الـComposition**. `rememberSaveable` لوحدها مابتغطيش الحالة دي (هي بتغطي إعادة
 *     إنشاء النشاط)، فالإزاحة بتيجي من `ScrollMemory` اللي بيتكتب في `onDispose`.
 *  2. **إعادة إنشاء العملية**: `StateRestorationTester` بيعمل نفس اللي أندرويد بيعمله
 *     لما يقتل العملية ويرجّعها — ودي حالة `rememberSaveable`.
 *
 * اللي مش هنا: قتل العملية على تليفون حقيقي — ده في مسار الأجهزة.
 */
@RunWith(AndroidJUnit4::class)
class ScrollMemoryTest {

    @get:Rule
    val rule = createComposeRule()

    @Composable
    private fun list(key: String) {
        MaterialTheme {
            Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll(key))) {
                repeat(200) { i -> Text("سطر رقم $i", Modifier.padding(8.dp)) }
            }
        }
    }

    /** القفل: الشاشة بتخرج من التركيب، وبعد الفتح الإزاحة بترجع. */
    @Test
    fun theScrollPositionComesBackAfterTheLock() {
        val locked = mutableStateOf(false)
        rule.setContent {
            if (locked.value) {
                Text("الشاشة مقفولة")
            } else {
                list("test-lock:1")
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("سطر رقم 80").performScrollTo()
        rule.waitForIdle()
        rule.onNodeWithText("سطر رقم 80").assertIsDisplayed()

        // القفل: نفس اللي بيحصل في `App.kt` — الشاشة بتتشال من التركيب.
        rule.runOnIdle { locked.value = true }
        rule.waitForIdle()
        rule.onNodeWithText("الشاشة مقفولة").assertIsDisplayed()

        // الفتح: الشاشة بترجع، ولازم ترجع على نفس المكان.
        rule.runOnIdle { locked.value = false }
        rule.waitForIdle()
        rule.onNodeWithText("سطر رقم 80").assertIsDisplayed()
        rule.onNodeWithText("سطر رقم 0").assertIsNotDisplayed()
    }

    /** إعادة إنشاء العملية: `rememberSaveable` هي اللي بترجّع الإزاحة. */
    @Test
    fun theScrollPositionSurvivesAProcessDeath() {
        val tester = StateRestorationTester(rule)
        tester.setContent { list("test-process:1") }
        rule.waitForIdle()
        rule.onNodeWithText("سطر رقم 80").performScrollTo()
        rule.waitForIdle()

        tester.emulateSavedInstanceStateRestore()
        rule.waitForIdle()

        rule.onNodeWithText("سطر رقم 80").assertIsDisplayed()
        rule.onNodeWithText("سطر رقم 0").assertIsNotDisplayed()
    }
}

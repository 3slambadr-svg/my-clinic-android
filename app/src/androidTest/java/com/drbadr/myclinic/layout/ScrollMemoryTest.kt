package com.drbadr.myclinic.layout

import android.content.Context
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
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.ui.ScrollMemory
import com.drbadr.myclinic.ui.rememberKeptScroll
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    // ---- الفجوة: التطبيق يتقفل خالص من الـrecents ويتفتح من اللانشر ----

    private fun ctx(): Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun prefs() = ctx().getSharedPreferences("clinic", Context.MODE_PRIVATE)

    /** بداية نضيفة: مفيش حساب مربوط ولا إزاحة في الذاكرة، ومفاتيح الاختبار متشالة. */
    private fun fresh(key: String) {
        ScrollMemory.bind(ctx(), null)
        ScrollMemory.forgetInProcessState()
        prefs().edit().remove("scroll:" + key).commit()
    }

    private fun shown(text: String): Boolean = runCatching {
        rule.onNodeWithText(text).assertIsDisplayed()
    }.isSuccess

    /**
     * **الفجوة اللي كانت**: التطبيق بيتقفل خالص من الـrecents (مفيش ذاكرة ومفيش
     * saved state) وبيتفتح من اللانشر. الشاشة بترجع من الـprefs، والإزاحة كانت
     * بتبدأ من الأول.
     *
     * الاختبار بيمشي نفس التتابع: تمرير ← الشاشة بتخرج من التركيب (الإزاحة بتتحفظ
     * على الجهاز) ← العملية «بتتقتل» (الذاكرة بتضيع) ← فتحة جديدة والمحتوى بيتأخر
     * (فاضي الأول وبعدها ٢٠٠ سطر) ← الإزاحة بترجع بعد ما المحتوى يظهر، مش صفر.
     *
     * اللي مش هنا: قتل العملية من نظام أندرويد نفسه — ده مسار الأجهزة. اللي هنا هو
     * اللي بيفرق: الإزاحة بتيجي من الملف بعد ما الذاكرة تضيع.
     */
    @Test
    fun theScrollPositionComesBackAfterAFullRestart() {
        val key = "cold:1"
        fresh(key)
        ScrollMemory.bind(ctx(), "test-cold-start")

        // 0 = الشاشة، 1 = اتقفلت، 2 = فتحة جديدة
        val phase = mutableStateOf(0)
        val loaded = mutableStateOf(true)

        rule.setContent {
            MaterialTheme {
                when (phase.value) {
                    1 -> Text("التطبيق اتقفل")
                    0 -> Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll(key))) {
                        repeat(200) { i -> Text("سطر رقم $i", Modifier.padding(8.dp)) }
                    }
                    else -> Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll(key))) {
                        if (loaded.value) {
                            repeat(200) { i -> Text("سطر رقم $i", Modifier.padding(8.dp)) }
                        } else {
                            Text("بتحمّل…", Modifier.padding(8.dp))
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("سطر رقم 80").performScrollTo()
        rule.waitForIdle()
        rule.onNodeWithText("سطر رقم 80").assertIsDisplayed()

        // الشاشة بتخرج من التركيب (زي القفل أو الخروج) — الإزاحة بتتحفظ
        rule.runOnIdle { phase.value = 1 }
        rule.waitForIdle()
        assertTrue("الإزاحة اتكتبت على الجهاز", ScrollMemory.saved(key) > 0)

        // العملية اتقتلت: اللي في الذاكرة بيضيع، واللي على الجهاز بيفضل
        ScrollMemory.forgetInProcessState()
        assertEquals(0, ScrollMemory.of(key))

        // فتحة جديدة: الشاشة بترجع والمحتوى لسه ماجاش
        rule.runOnIdle {
            loaded.value = false
            phase.value = 2
        }
        rule.waitForIdle()
        rule.onNodeWithText("بتحمّل…").assertIsDisplayed()

        // المحتوى وصل — الإزاحة لازم ترجع عليه
        rule.runOnIdle { loaded.value = true }
        rule.waitUntil(5_000) { shown("سطر رقم 80") }
        rule.onNodeWithText("سطر رقم 80").assertIsDisplayed()
        rule.onNodeWithText("سطر رقم 0").assertIsNotDisplayed()
    }

    /**
     * محتوى أقصر من الإزاحة المحفوظة (المرضى اتقلّوا، أو فلتر اتغيّر): بنقف عند آخر
     * المحتوى — مش كراش ومش شاشة فاضية.
     */
    @Test
    fun aShorterScreenStopsAtItsEndInsteadOfCrashing() {
        val key = "cold:2"
        fresh(key)
        ScrollMemory.bind(ctx(), "test-cold-start")
        ScrollMemory.put(key, 100_000)
        // فتحة جديدة: اللي في الذاكرة بيضيع
        ScrollMemory.forgetInProcessState()

        rule.setContent {
            MaterialTheme {
                Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll(key))) {
                    repeat(5) { i -> Text("سطر قصير $i", Modifier.padding(8.dp)) }
                }
            }
        }
        rule.waitUntil(5_000) { shown("سطر قصير 4") }
        rule.onNodeWithText("سطر قصير 4").assertIsDisplayed()
        rule.onNodeWithText("سطر قصير 0").assertIsNotDisplayed()
    }
}

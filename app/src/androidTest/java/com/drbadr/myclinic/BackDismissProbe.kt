package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.bookings.BookingsPage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.FileInputStream

/**
 * قياس واحد بس: مفتاح الرجوع والفورم نصّه مكتوب — **مين اللي بياكل الدوسة**؟
 *
 * `InterruptionTest#backOnHalfFilledFormLeavesNoGhost` أحمر في run 51953874912 (لان
 * api34-small، هيد 6c862e1)، واللوجكات بتاعة نفس التشغيل بتقول إن دوسة الرجوع **الأولى
 * والتانية** وصلوا للكيبورد (`GoogleInputMethodService.onKeyDown(): Received KEYCODE_BACK`
 * مرتين، وبينهم `HIDE_SOFT_INPUT_BY_BACK_KEY`)، والكيبورد ماسجّل `onHidden` بعد ما
 * الاختبار خلص دوساته. يعني الحوار نفسه ماجالوش دوسة رجوع أصلاً — والاختبار قاس الكيبورد،
 * مش الحوار.
 *
 * الملف ده مابيغيّرش اختبار ولا تطبيق: بيقيس الحالتين اللي بيفرّقوا بين «التطبيق مابيقفلش
 * الفورم» و«الكيبورد بياكل الدوسات»:
 *   1. الكيبورد مقفول فعلاً (مش بالرجوع، وبعد التأكد من `dumpsys input_method`)، وبعدها
 *      دوسة رجوع واحدة.
 *   2. الكيبورد ظاهر، وبعدها دوسات رجوع واحدة ورا التانية، وكل دوسة بتتسجل معاها حالة
 *      الكيبورد وحالة الفورم.
 *
 * الحكم من برّه: وجود `booking_new_name` أو `booking_patient_search` في الشجرة.
 */
@RunWith(AndroidJUnit4::class)
class BackDismissProbe {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState {
        val s = AppState(demo = true)
        s.identity = IdentityState.Ready(
            uid = "u-doctor",
            email = "doctor@clinic.test",
            role = Role.ADMIN,
            perms = emptyMap()
        )
        return s
    }

    /** فورم حجز جديد، مريض مختار، ونص مكتوب في خانة الاسم — الكيبورد ظاهر في الآخر. */
    private fun openFormWithText(s: AppState) {
        rule.setContent { MaterialTheme { BookingsPage(s) } }
        rule.onNodeWithTag("bookings_new").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("booking_patient_search").performTextInput("01000000001")
        rule.waitForIdle()
        rule.onAllNodes(hasText("أحمد محمود ·", substring = true)).onFirst().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("booking_new_name").performTextInput("777")
        rule.waitForIdle()
    }

    private fun exists(tag: String): Boolean =
        runCatching { rule.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)

    private fun formOpen(): Boolean = exists("booking_new_name") || exists("booking_patient_search")

    /** حالة الكيبورد من النظام نفسه. null معناها إن الـdumpsys ماقلش حاجة — مش «مقفول». */
    private fun imeShown(): Boolean? {
        val dump = runCatching {
            InstrumentationRegistry.getInstrumentation().uiAutomation
                .executeShellCommand("dumpsys input_method")
                .use { FileInputStream(it.fileDescriptor).readBytes().decodeToString() }
        }.getOrNull() ?: return null
        val m = Regex("mInputShown=(true|false)").find(dump) ?: return null
        return m.groupValues[1] == "true"
    }

    private fun pressBack() {
        InstrumentationRegistry.getInstrumentation()
            .sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        rule.waitForIdle()
    }

    /** استنى لحد ما النظام يقول إن الكيبورد نزل. بيرجّع آخر حالة شافها. */
    private fun waitImeDown(timeoutMs: Long): Boolean? {
        val deadline = System.currentTimeMillis() + timeoutMs
        var last = imeShown()
        while (System.currentTimeMillis() < deadline) {
            if (last == false) return false
            Thread.sleep(200)
            last = imeShown()
        }
        return last
    }

    private fun waitClosed(timeoutMs: Long): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (!formOpen()) return true
            Thread.sleep(200)
            rule.waitForIdle()
        }
        return false
    }

    @Test
    fun backClosesTheFormWhenTheKeyboardIsDown() {
        val s = doctor()
        openFormWithText(s)
        val imeBefore = imeShown()

        // دوسة أولى عشان الكيبورد ينزل، وبعدها نتأكد إنه نزل فعلاً قبل ما نقيس الحوار.
        pressBack()
        val imeAfterFirst = waitImeDown(5_000)
        val openBefore = formOpen()

        pressBack()
        val closed = waitClosed(5_000)

        assertTrue(
            "القياس ده مش صالح: الكيبورد مالنزلش بعد دوسة رجوع، فالدوسة اللي بعدها هتتاكل هي كمان. " +
                "الكيبورد قبل=$imeBefore بعد الدوسة الأولى=$imeAfterFirst، الفورم مفتوح=$openBefore",
            imeAfterFirst == false && openBefore
        )
        assertTrue(
            "الرجوع والكيبورد مقفول **ماقفلش** فورم الحجز: الفورم فضل مفتوح ٥ ثواني بعد دوسة واحدة " +
                "(الكيبورد قبل=$imeBefore، بعده=$imeAfterFirst). ده عيب في التطبيق: حوار بياخد " +
                "onDismissRequest ومابيتقفلش بالرجوع.",
            closed
        )
    }

    @Test
    fun howManyBackPressesCloseTheFormWithTheKeyboardUp() {
        val s = doctor()
        openFormWithText(s)
        val trace = StringBuilder()
        var presses = 0
        while (presses < 3 && formOpen()) {
            pressBack()
            presses++
            trace.append("دوسة $presses: الكيبورد=${imeShown()} الفورم=${if (formOpen()) "مفتوح" else "اتقفل"}\n")
        }
        assertTrue(
            "تلات دوسات رجوع والفورم لسه مفتوح والكيبورد كان ظاهر. التتبع:\n$trace",
            !formOpen()
        )
    }
}

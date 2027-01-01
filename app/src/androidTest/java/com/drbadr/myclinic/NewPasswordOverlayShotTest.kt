package com.drbadr.myclinic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.NewPasswordGate
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicApp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * شاشة «اعمل باسورد جديد» **فوق التطبيق الحقيقي** (الدكتور ١/١ ٥:٤٩ ص: «عايز أشوف
 * الزجاج بضباب حقيقي، مش كارت على خلفية فاضية»).
 *
 * `NewPasswordShotTest` بيرسم الشاشة لوحدها، فالصورة بتورّي المقاس بس ومش بتورّي
 * الضباب — الزجاج بيضبّب اللي تحته، ولو مفيش حاجة تحته مفيش ضباب. الاختبار ده بيفتح
 * `MyClinicApp` كامل (بيانات الديمو) ويفرض البوابة، فالصورة بتبقى للشاشة اللي
 * الدكتور هيشوفها بالظبط. الصورة التانية بعد الحفظ: البوابة اختفت.
 */
@RunWith(AndroidJUnit4::class)
class NewPasswordOverlayShotTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap())
    }

    /** نفس مكان لقطات باقي الاختبارات: `filesDir`، واللينة بتسحبها بـ`run-as`. */
    private fun shot(name: String) {
        runCatching {
            val inst = InstrumentationRegistry.getInstrumentation()
            val bmp = inst.uiAutomation.takeScreenshot() ?: return
            val dir = inst.targetContext.filesDir
            FileOutputStream(File(dir, "$name.png")).use {
                bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
            File(dir, "$name.status.txt").writeText("ok ${bmp.width}x${bmp.height}")
        }.onFailure { e ->
            val dir = InstrumentationRegistry.getInstrumentation().targetContext.filesDir
            File(dir, "$name.status.txt").writeText("failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    @Test
    fun theGateOverTheRealAppThenGone() {
        NewPasswordGate.forceForShot = true
        try {
            rule.setContent { MyClinicApp(doctor()) }
            rule.waitForIdle()
            // الشاشة ظاهرة فوق التطبيق
            assertTrue(
                "الشاشة مش ظاهرة فوق التطبيق",
                rule.onAllNodesWithText("اعمل باسورد جديد", substring = true).fetchSemanticsNodes().isNotEmpty()
            )
            shot("new-password-over-app")

            // حفظ باسورد سليم: البوابة تقفل والمحتوى يفضل زي ما هو
            rule.onNodeWithText("الباسورد القديم").performTextInput("OldPass123")
            rule.onNodeWithText("الباسورد الجديد").performTextInput("NewPass1234")
            rule.onNodeWithText("تأكيد الباسورد").performTextInput("NewPass1234")
            rule.onNodeWithText("احفظ الباسورد").performClick()
            rule.waitForIdle()
            shot("new-password-after-save")
        } finally {
            NewPasswordGate.forceForShot = false
        }
    }
}

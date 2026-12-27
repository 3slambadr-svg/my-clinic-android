package com.drbadr.myclinic

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicApp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * البحث في **التطبيق كامل**، مش الهيدر لوحده.
 *
 * `HeaderSearchTest` بيرسم `ClinicHeader` معزول، وصورته طلعت بخلفية سودا — يعني
 * الصورة كانت بتقول «مفيش خانة» ومش قادرة تفرّق بين عطل في التطبيق وعطل في الرسم
 * المعزول. الاختبار ده بيفتح `MyClinicApp` نفسه (الدرج + الهيدر + الشاشات) وبيدوس
 * على «بحث» زي الإصبع، وبيسأل الشجرة، وبيسيب صورة للشاشة كلها.
 *
 * اللي بيقيسه: الخانة بتفتح وتسيب نفسها مفتوحة. قبل الإصلاح كانت بتفتح وتقفل في
 * نفس الفريم (الفوكس بيتطلب بعد ١٢٠ مللي، و`onFocusChanged` بيرجّع الإغلاق قبلها)،
 * فمفيش عقدة `SetText` توصلها اليد ولا الاختبار.
 */
@RunWith(AndroidJUnit4::class)
class FullAppSearchTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap())
    }

    /** لقطة للشاشة كلها — نفس مكان لقطات باقي الاختبارات عشان اللينة تسحبها. */
    private fun shot(name: String) {
        runCatching {
            val inst = InstrumentationRegistry.getInstrumentation()
            val bmp = inst.uiAutomation.takeScreenshot() ?: return
            val dir = File(inst.targetContext.filesDir, "layout-evidence/layout-shots")
            dir.mkdirs()
            FileOutputStream(File(dir, "$name.png")).use {
                bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    @Test
    fun theSearchFieldOpensInTheWholeApp() {
        rule.setContent { MyClinicApp(doctor()) }
        rule.waitForIdle()

        rule.onAllNodesWithContentDescription("بحث").onFirst().performClick()
        shot("fullapp-search-after-tap")

        val opened = try {
            rule.waitUntil(timeoutMillis = 5_000) {
                rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
            }
            true
        } catch (t: androidx.compose.ui.test.ComposeTimeoutException) {
            false
        }
        if (!opened) {
            throw AssertionError(
                "في التطبيق الكامل، الدوسة على «بحث» مافتحتش خانة كتابة بعد خمس ثواني. " +
                    "اللقطة: layout-shots/fullapp-search-after-tap.png"
            )
        }
        shot("fullapp-search-field")

        // ومش كفاية إنها ظهرت: لازم تقبل كتابة فعلًا، وده اللي كان بيفشل بـ
        // «Failed to perform text input».
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("احمد")
        rule.waitForIdle()
        shot("fullapp-search-typed")
    }
}

package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.auth.NewPasswordScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * شاشة «اعمل باسورد جديد» الإجبارية (طلب الدكتور ١/١ ٥:٠٢ ص) — ثلاث لقطات:
 * فاضية، وبعد باسورد ضعيف (رسالة الخطأ)، وبعد باسورد سليم.
 *
 * الشاشة بتترسم هنا على طول بمحتوى تجريبي: النسخة التجريبية مابتدخلش Firebase،
 * فالحفظ الفعلي بيتقاس على الجهاز الحقيقي؛ اللي بيتصوّر هو الشكل والرسائل.
 */
@RunWith(AndroidJUnit4::class)
class NewPasswordShotTest {

    @get:Rule
    val rule = createComposeRule()

    private fun shot(name: String) {
        val dir = InstrumentationRegistry.getInstrumentation().targetContext.filesDir
        runCatching {
            val bmp: Bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
            FileOutputStream(File(dir, "$name.png")).use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            File(dir, "$name.status.txt").writeText("ok ${bmp.width}x${bmp.height}")
        }.onFailure { e ->
            File(dir, "$name.status.txt").writeText("failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    private fun render() {
        rule.setContent {
            MyClinicTheme(dark = false) {
                Box(Modifier.fillMaxSize()) {
                    NewPasswordScreen(email = "doctor@clinic.test", uid = "u-shot", onDone = {})
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun the_forced_new_password_screen() {
        render()
        listOf("اعمل باسورد جديد", "مفيش تخطّي", "الباسورد القديم", "الباسورد الجديد", "تأكيد الباسورد", "احفظ الباسورد")
            .forEach { label ->
                val n = rule.onAllNodesWithText(label, substring = true).fetchSemanticsNodes()
                assertTrue("«$label» مش على الشاشة", n.isNotEmpty())
            }
        shot("new-password-empty")

        // باسورد ضعيف: الرسالة لازم تطلع بالحرف اللي في القواعد
        rule.onNodeWithText("الباسورد القديم").performTextInput("OldPass123")
        rule.onNodeWithText("الباسورد الجديد").performTextInput("abc")
        rule.onNodeWithText("تأكيد الباسورد").performTextInput("abc")
        rule.onNodeWithText("احفظ الباسورد").performClick()
        rule.waitForIdle()
        assertTrue(
            "رسالة الباسورد القصير مش ظاهرة",
            rule.onAllNodesWithText("8 حروف على الأقل", substring = true).fetchSemanticsNodes().isNotEmpty()
        )
        shot("new-password-weak")
    }
}

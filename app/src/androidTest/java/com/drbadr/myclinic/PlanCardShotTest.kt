package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.skins.Skins
import com.drbadr.myclinic.ui.themed.ThemedPatientFileScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * كارت «خطة العلاج» في ملف المريض — لقطتين: فاضي، وفيه خطوات.
 *
 * الكارت ده كان ميت: الشاشة كانت بتحط قايمة فاضية بالإيد، فكل مريض كان بيطلع
 * «مفيش خطة علاج مسجلة» و٠٪. اللقطتين هما الدليل البصري إن الكارت بقى بيقرا من ملف
 * المريض: خطوات بسنها وتاريخها ونسبتها، وزر «+ أضف للخطة».
 *
 * بيترسم على بيانات العرض (`DemoRepo`): p1 عليه ٤ خطوات (واحدة تمت = ٢٥٪)، وp2 مالهوش
 * خطة. الثيم royal_gold لأنه اللي الدكتور شاف عليه العيب الأول.
 */
@RunWith(AndroidJUnit4::class)
class PlanCardShotTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready(
            "u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap(), name = "د/ إسلام"
        )
    }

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

    /**
     * الكارت تحت خريطة الأسنان، فلازم يتزحلق لجوه قبل اللقطة — وإلا الصورة تطلع فوقه.
     *
     * **الساعة بإيدنا** (`autoAdvance = false`): ملف فيه فلوس وزيارات بيرسم أنيميشن
     * مابيسكنش في المهلة الافتراضية، و`captureToImage` كان بيرمي
     * `ComposeTimeoutException` (رن 53296227702: الصورة الفاضية طلعت واللي فيها خطوات لأ).
     * بنقدّم الساعة بمقدار ثابت، بنزحلق، وبنقدّم تاني — واللقطة بتطلع من فريم معروف.
     */
    private fun render(patientId: String) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            MyClinicTheme(dark = true, skin = Skins.byId("royal_gold")) {
                ThemedPatientFileScreen(doctor(), patientId)
            }
        }
        rule.mainClock.advanceTimeBy(900)
        runCatching { rule.onNodeWithText("خطة العلاج").performScrollTo() }
        rule.mainClock.advanceTimeBy(900)
        rule.waitForIdle()
    }

    @Test
    fun planCardWithSteps() {
        render("p1")
        shot("plan-with-steps")
    }

    @Test
    fun planCardEmpty() {
        render("p2")
        shot("plan-empty")
    }
}

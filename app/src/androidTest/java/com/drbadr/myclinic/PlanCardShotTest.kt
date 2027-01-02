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
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.PlanStep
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
import java.time.Instant

/**
 * كارت «خطة العلاج» في ملف المريض — لقطتين: فاضي، وفيه خطوات.
 *
 * الكارت ده كان ميت: الشاشة كانت بتحط قايمة فاضية بالإيد، فكل مريض كان بيطلع
 * «مفيش خطة علاج مسجلة» و٠٪. اللقطتين هما الدليل البصري إن الكارت بقى بيقرا من ملف
 * المريض: خطوات بسنها وتاريخها ونسبتها، وزر «+ أضف للخطة».
 *
 * بيترسم على بيانات العرض (`DemoRepo`) وعلى **نفس المريض في اللقطتين** (منى سعيد):
 * مرة بخطة فاضية ومرة بأربع خطوات (واحدة تمت = ٢٥٪). كده الفرق بين الصورتين هو
 * كارت الخطة نفسه، مش مريض تاني. الثيم royal_gold لأنه اللي الدكتور شاف عليه العيب الأول.
 *
 * **مش ملف كامل بفلوس:** تجربة تصوير ملف فيه زيارات ومدفوعات وقعت على الجهازين
 * (`ComposeTimeoutException` مرة و«No compose hierarchies» مرة). اللقطة محتاجة شاشة
 * مستقرة، فالخطة بتتحط على نفس المريض اللي الشاشة بتترسم عليه في الحالتين.
 */
@RunWith(AndroidJUnit4::class)
class PlanCardShotTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(repo: ClinicRepo): AppState = AppState(demo = true, initialRepo = repo).apply {
        identity = IdentityState.Ready(
            "u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap(), name = "د/ إسلام"
        )
    }

    /** منى سعيد (p2) بخطة علاج حقيقية: تلات خطوات لسه وواحدة تمت = ٢٥٪. */
    private fun repoWithPlan(): ClinicRepo {
        val r = DemoRepo(canBrowsePatients = true)
        val t = Instant.now()
        r.addPlanStep(PlanStep("shot1", "p2", 36, "s2", "حشو", false, t.minusSeconds(86400 * 4)))
        r.addPlanStep(PlanStep("shot2", "p2", 46, "s5", "إعادة معالجة", false, t.minusSeconds(86400 * 3)))
        r.addPlanStep(
            PlanStep(
                "shot3", "p2", 11, "s3", "تنظيف جير", false, t.minusSeconds(86400 * 2),
                note = "بعد ما يخلص الحشو"
            )
        )
        r.addPlanStep(PlanStep("shot4", "p2", 26, "s1", "كشف", true, t.minusSeconds(86400 * 5), t.minusSeconds(86400 * 5)))
        return r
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
    private fun render(patientId: String, repo: ClinicRepo) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            MyClinicTheme(dark = true, skin = Skins.byId("royal_gold")) {
                ThemedPatientFileScreen(doctor(repo), patientId)
            }
        }
        rule.mainClock.advanceTimeBy(900)
        runCatching { rule.onNodeWithText("خطة العلاج").performScrollTo() }
        rule.mainClock.advanceTimeBy(900)
        rule.waitForIdle()
    }

    @Test
    fun planCardWithSteps() {
        render("p2", repoWithPlan())
        shot("plan-with-steps")
    }

    @Test
    fun planCardEmpty() {
        render("p2", DemoRepo(canBrowsePatients = true))
        shot("plan-empty")
    }
}

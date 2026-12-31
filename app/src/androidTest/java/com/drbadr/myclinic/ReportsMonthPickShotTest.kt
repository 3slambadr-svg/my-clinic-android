package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.ReportsScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * شاشة التقارير زي ما الدكتور هيشوفها: يدوس «شهر» فيطلع **منتقي الشهر والسنة جنب
 * الفلاتر**، وكل الكروت والرسمة والجدول على الشهر اللي يختاره.
 *
 * طلبه ١/١ ١٢:٠٧ ص: «عاوز اقدر اغير السنه من هنا من الشهر عشان أشوف تقارير السنة اللي
 * قبلها». التست بيصوّر الشاشة الحقيقية (`reports-month.png`) مش تجميع من الكومبوزابلز.
 */
@RunWith(AndroidJUnit4::class)
class ReportsMonthPickShotTest {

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

    @Test
    fun the_month_filter_carries_a_year() {
        val state = AppState(demo = true).apply {
            identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap())
        }
        rule.setContent {
            MyClinicTheme(dark = false) {
                Box(androidx.compose.ui.Modifier.fillMaxSize()) { ReportsScreen(state) }
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("شهر").performClick()
        rule.waitForIdle()
        Thread.sleep(600)

        // المنتقي جنب الفلاتر: «السابق» و«التالي» والشهر في النص
        listOf("السابق", "التالي").forEach { label ->
            val n = rule.onAllNodesWithText(label, substring = false).fetchSemanticsNodes()
            assertTrue("«$label» مش في صف الفلاتر", n.isNotEmpty())
        }
        shot("reports-month")
    }
}

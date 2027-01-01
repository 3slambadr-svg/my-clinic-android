package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.DownloadLink
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.DrawerBody
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.settings.QrDownloadPage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * رمز التحميل للمساعد: صف في الدرج تحت «خروج»، بصلاحية `qr` **بس**.
 *
 * الدكتور ٣٠/١٢ ١:١٨: «هو مش بيفتح الإعدادات للمساعدين خالص، فكارت الرمز اللي في
 * آخر الإعدادات مش هيتشاف». فالحساب اللي بيتقاس عليه هو حساب محمود بالحرف:
 * ١٢ مفتاح، `qr = true`، و`settings = false`.
 *
 * اللي بيتقاس:
 *  - الصف ظاهر في الدرج للحساب ده (مش مشروط بـ`settings`)،
 *  - «الإعدادات» نفسها مش في درجه أصلاً (الحساب مقفول عنها)،
 *  - الضغط على الصف بيروح على [Route.QrDownload] مباشرة،
 *  - وشاشة الرمز بتترسم وتقول اللينك من غير أي صلاحية تانية،
 *  - ولما `qr` يبقى false الصف مايظهرش — الشرط على `qr` مش على حاجة تانية.
 *
 * والصورة بتتكتب في نفس مجلد باقي الإطارات (`files/layout-evidence/layout-shots`)
 * عشان الوركفلو يسحبها زي ما بيسحب الباقي.
 */
@RunWith(AndroidJUnit4::class)
class AssistantQrDrawerTest {

    @get:Rule
    val rule = createComposeRule()

    /**
     * مفاتيح محمود زي ما هي على السيرفر ٣٠/١٢ ١٣:١٨:١٥ — مكتوبة كلها صريحة،
     * عشان لو حد ضاف مفتاح بعدين الاختبار يبان إنه اتغيّر بدل ما يورّث سلطة.
     */
    private val mahmoud = mapOf(
        "book" to true,
        "checkin" to true,
        "patients" to true,
        "accounts" to false,
        "money_view" to false,
        "expenses" to false,
        "reports" to false,
        "settings" to false,
        "prescribe" to false,
        "qr" to true,
        "backup" to false,
        "users" to false
    )

    private fun assistant(perms: Map<String, Boolean>): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready(
            uid = "u-mahmoud",
            email = "mahmoud@clinic.test",
            role = Role.ASSISTANT,
            perms = perms,
            name = "محمود"
        )
    }

    @Test
    fun the_qr_row_is_in_the_drawer_for_an_assistant_with_qr_and_no_settings() {
        var picked: Route? = null
        val state = assistant(mahmoud)
        rule.setContent { MyClinicTheme(dark = false) { DrawerSheet(state, onPick = { picked = it }) } }
        rule.waitForIdle()
        shot("drawer-assistant-qr-on")

        rule.onNodeWithText("رمز التحميل").assertIsDisplayed()
        // الحساب ده `settings = false`، فالإعدادات مش في درجه — ومع كده الصف موجود.
        rule.onAllNodesWithText("الإعدادات").assertCountEquals(0)

        rule.onNodeWithText("رمز التحميل").performClick()
        rule.waitForIdle()
        assertEquals("الصف بيفتح شاشة الرمز مباشرة", Route.QrDownload, picked)
    }

    @Test
    fun the_qr_screen_draws_for_an_assistant_without_settings() {
        val state = assistant(mahmoud)
        rule.setContent { MyClinicTheme(dark = false) { QrDownloadPage(state) } }
        rule.waitForIdle()
        shot("qr-page-assistant")
        rule.onNodeWithText(DownloadLink.CAPTION).assertIsDisplayed()
        rule.onNodeWithText(DownloadLink.URL, substring = true).assertIsDisplayed()
    }

    @Test
    fun the_row_is_gone_when_qr_is_off() {
        val state = assistant(mahmoud + ("qr" to false))
        rule.setContent { MyClinicTheme(dark = false) { DrawerSheet(state, onPick = { }) } }
        rule.waitForIdle()
        shot("drawer-assistant-qr-off")
        rule.onAllNodesWithText("رمز التحميل").assertCountEquals(0)
    }

    /**
     * الدرج بعرضه الحقيقي (270dp) على سطح الورقة، مش عريض الشاشة على خلفية سودا.
     * الإطار الأول كان بيحسب `DrawerBody` لوحده، فطلع نصه رمادي على أسود — مش
     * اللي الدكتور هيشوفه، ومش دليل على حاجة.
     */
    @androidx.compose.runtime.Composable
    private fun DrawerSheet(state: AppState, onPick: (Route) -> Unit) {
        Surface(
            color = LocalPalette.current.bg,
            modifier = Modifier.width(270.dp).fillMaxHeight()
        ) {
            DrawerBody(state, onPick = onPick)
        }
    }

    /** إطار PNG في نفس مجلد باقي الصور — الوركفلو بيسحب المجلد كله. */
    private fun shot(name: String) {
        val dir = File(
            InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "layout-evidence/layout-shots"
        )
        dir.mkdirs()
        val bmp = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(dir, "$name.png")).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }
}

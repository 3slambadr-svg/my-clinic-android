package com.drbadr.myclinic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicApp
import com.drbadr.myclinic.ui.skins.Skins
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * **صورة لكل ثيم** (الدكتور ١/١ ٦:٢٨ ص): الرئيسية + الإعدادات وكارت الثيم، ستة ثيمات،
 * على نفس الجهاز ونفس الإعدادات عشان الفرق بينهم يبان حقيقي مش صور متطابقة.
 *
 * بيترسم `MyClinicApp` كامل (ديمو + بيانات) — مش كارت الثيم لوحده — لأن المطلوب
 * «الشكل اللي الدكتور هيشوفه»، ومكتوب في `filesDir` عشان اللينة تسحبها بـ`run-as`.
 */
@RunWith(AndroidJUnit4::class)
class SkinShotTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap())
    }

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
    fun everySkinShootsHomeAndSettings() {
        val skins = Skins.ALL
        assertTrue("مفيش ثيمات", skins.isNotEmpty())
        // **`setContent` مرة واحدة لكل تست.** النسخة القديمة كانت بتناديها جوه الحلقة
        // (و`setContent { }` في الآخر)، وCompose بيرمي `IllegalStateException: Cannot call
        // setContent twice per test!` — وده اللي وقّع `one-probe` (17 تست، 1 فاشل) وخلّى
        // صور الثيمات متنزلش خالص.
        //
        // `state.skinId` نفسه `mutableStateOf` جوه `AppState`، فتغييره بيعيد الرسم من غير
        // ما نبني المحتوى تاني.
        // **امسح صور التشغيلات القديمة الأول.** الجهاز بييجي بلقطة فيها ملفات من رَنات
        // سابقة، والسحب بياخد كل PNG في `filesDir` — فالآرتيفاكت كان فيه صور بأسماء
        // ثيمات قديمة (clinical_blue/daylight/…) وصورة اسمها «royal_gold-home» وهي
        // شاشة الإعدادات. الصور كانت بتوصل غلط مش ناقصة.
        runCatching {
            InstrumentationRegistry.getInstrumentation().targetContext.filesDir
                .listFiles()
                ?.filter { it.name.endsWith(".png") || it.name.endsWith(".status.txt") }
                ?.forEach { it.delete() }
        }
        val state = doctor()
        rule.setContent { MyClinicApp(state) }
        rule.waitForIdle()
        for (skin in skins) {
            state.skinId = skin.id
            state.open(com.drbadr.myclinic.ui.Route.Home)
            rule.waitForIdle()
            shot("skin-" + skin.id + "-home")
            // الإعدادات: فيها كارت الثيم
            state.open(com.drbadr.myclinic.ui.Route.Settings)
            rule.waitForIdle()
            shot("skin-" + skin.id + "-settings")
        }
    }

}

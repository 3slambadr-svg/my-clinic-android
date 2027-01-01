package com.drbadr.myclinic.layout

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.AppUpdateCheck
import com.drbadr.myclinic.ui.AppUpdateHost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * التحديث من جوّه التطبيق، على جهاز حقيقي — بالشبكة الحقيقية والملف المنشور.
 *
 * الدكتور ٣٠/١٢ ١٩:٥٢: «يجيب لي إشعار … اضغط للتحميل، وبعدها اضغط للتثبيت».
 *
 * الحكم مش على الكود: التطبيق بيقرا `download/app-version.json` من نفس أصل `/dl`،
 * وبيقارن. التست بيدّي `currentVersionCode = 1` — أي نسخة أقدم من أي نسخة منشورة —
 * فلو الحوار ظهر، يبقى القراية والمقارنة شغالين فعلًا. ولو الملف مش منشور أو الشبكة
 * وقعت، الحوار مايظهرش والتست يقع: السكوت مقصود في التطبيق، بس مش في التست ده.
 */
@RunWith(AndroidJUnit4::class)
class UpdateDialogTest {

    @get:Rule
    val rule = createComposeRule()

    /** إطار للدكتور: نفس فكرة `LayoutTestBase.shot` على نشاط الحوار. */
    private fun shot(name: String) {
        Thread.sleep(350)
        // `uiAutomation.takeScreenshot()` رجّع null على api30 (رن `52807389631`: «no frames
        // on the device»)، والاختبار كان بيعدّي عادي. الصورة بتتاخد من شجرة الكومبوز نفسها.
        // الحوار نافذة لوحده = جذرين (`isRoot` بيرجع ٢)، فبناخد **الجذر اللي فيه الحوار**.
        val bmp = rule.onAllNodes(androidx.compose.ui.test.isRoot())
            .onLast().captureToImage().asAndroidBitmap()
        val inst = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
        val dir = java.io.File(inst.targetContext.filesDir, "update-shots")
        dir.mkdirs()
        val out = java.io.File(dir, name + ".png")
        java.io.FileOutputStream(out).use {
            bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
        // صورة مش موجودة = رن فاشل، مش رن أخضر من غير صورة. (رن `52812694014`: التست
        // عدّى والملف ماكانش على الجهاز، والرن بان أخضر.)
        org.junit.Assert.assertTrue(
            "الصورة مااتكتبتش: " + out.absolutePath + " (" + out.length() + " بايت)",
            out.exists() && out.length() > 1_000
        )
    }

    /**
     * صورة الحوار بقيم ثابتة — من غير شبكة، عشان الدكتور يشوف الشكل بسرعة.
     *
     * **جوه الثيم** (`MyClinicTheme`) وبالدارك واللايت: الحوار قبل كده كان بيتصوّر بره
     * الثيم، فالصورة مكانتش بتمثّل اللي بيشوفه. الدكتور شغّال دارك (٢٠:٥٨).
     */
    private fun shotTheDialog(dark: Boolean, name: String) {
        rule.setContent {
            com.drbadr.myclinic.ui.MyClinicTheme(dark = dark) {
                AppUpdateHost(
                    currentVersionCode = 1685,
                    overrideInfo = com.drbadr.myclinic.core.AppUpdate(
                        versionCode = 1686,
                        versionName = "1.0.0 (1686)",
                        url = "https://example.test/my-clinic.apk",
                        md5 = "7e3e518774a679dd5cc40d7282d2194d",
                        size = 14065282L
                    )
                )
            }
        }
        rule.waitUntil(10_000) {
            rule.onAllNodesWithText("فيه نسخة جديدة من التطبيق").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("فيه نسخة جديدة من التطبيق").assertIsDisplayed()
        rule.onNodeWithTag("update_download").assertIsDisplayed()
        rule.onNodeWithText("بعدين").assertIsDisplayed()
        shot(name)
    }

    @Test
    fun theDialogAsHeWillSeeIt() = shotTheDialog(dark = true, name = "update-dialog")

    @Test
    fun theDialogInLight() = shotTheDialog(dark = false, name = "update-dialog-light")

    /**
     * **قبل أي مثبّت**: الملف لازم يكون نفس الحزمة، بنفس التوقيع، وبرقم أعلى.
     * APK بحزمة تانية بيتسطّب كتطبيق جديد بدوسة واحدة — ده اللي بنمنعه.
     */
    @Test
    fun aDownloadedFileIsCheckedBeforeTheInstallerOpens() {
        val ctx = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val junk = java.io.File(ctx.filesDir, "not-an-apk.apk")
        junk.writeText("this is not an apk")
        val reason = AppUpdateCheck.verifyApk(ctx, junk, currentVersionCode = 1)
        assertNotNull("ملف مش تطبيق لازم يترفض", reason)
        junk.delete()

        val published = AppUpdateCheck.fetch()
        assertNotNull("مفيش app-version.json منشور", published)
        val apk = java.io.File(ctx.filesDir, "published.apk")
        val why = AppUpdateCheck.download(published!!.url, published.md5, published.size, apk)
        assertNull("الملف المنشور لازم ينزل سليم: " + why, why)
        val verify = AppUpdateCheck.verifyApk(ctx, apk, currentVersionCode = 1)
        assertNull("الملف المنشور لازم يعدّي التحقق: " + verify, verify)
        apk.delete()
    }

    @Test
    fun anOlderBuildSeesTheUpdateAndTheButtonWalksTheTwoSteps() {
        val published = AppUpdateCheck.fetch()
        assertNotNull("مفيش app-version.json منشور على أصل /dl — التحديث مش هيشتغل", published)
        assertEquals(
            "الملف المنشور لازم يقول نسخة أحدث من 1",
            true,
            AppUpdateCheck.isNewer(1, published!!.versionCode)
        )

        rule.setContent { AppUpdateHost(currentVersionCode = 1) }
        rule.waitUntil(20_000) {
            rule.onAllNodesWithText("فيه نسخة جديدة من التطبيق").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("فيه نسخة جديدة من التطبيق").assertIsDisplayed()
        rule.onNodeWithTag("update_download").assertIsDisplayed()
        rule.onNodeWithText("بعدين").assertIsDisplayed()

        // الخطوة الأولى: تحميل حقيقي ١٤ ميجا + تحقق md5 → الزرار بيبقى «تثبيت».
        rule.onNodeWithTag("update_download").performClick()
        rule.waitUntil(120_000) {
            rule.onAllNodesWithText("تثبيت").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("update_install").assertIsDisplayed()
    }
}

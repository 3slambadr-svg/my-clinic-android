package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.AppUpdate
import com.drbadr.myclinic.ui.AppUpdateHost
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * **حوار التحديث**: صورة + نص، للدكتور اللي مش مقتنع إن اسم النسخة الجديدة مكتوب.
 *
 * بيترسم `AppUpdateHost` بـ`overrideInfo` (نفس المدخل اللي في الكود للصور والتستات:
 * قيم ثابتة، **صفر شبكة، صفر تنزيل**)، والحوار بيتصوّر ويتكتب في `filesDir` باسم
 * `update-dialog.png` عشان ينزل مع آرتيفاكت الرن زي باقي اللقطات.
 *
 * التست بيقيس النص كمان، مش بس بيصوّر: الصيغة المطلوبة (١/١) هي
 * «النسخة الجديدة: 1.0.0 (2212)» · «عندك دلوقتي: 2211» · «حجم التحديث: X ميجا».
 */
@RunWith(AndroidJUnit4::class)
class UpdateDialogShotTest {

    @get:Rule
    val rule = createComposeRule()

    private val newVersion = AppUpdate(
        versionCode = 2212,
        versionName = "1.0.0 (2212)",
        url = "https://3slambadr-svg.github.io/clinic-app/download/my-clinic.apk",
        md5 = "00000000000000000000000000000000",
        size = 15_400_000L
    )

    private fun render() {
        rule.setContent {
            MaterialTheme {
                AppUpdateHost(currentVersionCode = 2211, overrideInfo = newVersion)
            }
        }
        rule.waitForIdle()
    }

    private fun nodesWith(text: String): Int =
        rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    @Test
    fun dialog_shows_new_version_name_and_number() {
        render()
        assertEquals(
            "سطر «النسخة الجديدة» لازم يكتب الاسم والرقم",
            1,
            nodesWith("النسخة الجديدة: 1.0.0 (2212)")
        )
        assertEquals(
            "سطر «عندك دلوقتي» لازم يكتب رقم النسخة الشغالة",
            1,
            nodesWith("عندك دلوقتي: 2211")
        )
        assertEquals(
            "سطر الحجم لازم يكون موجود قبل التنزيل",
            1,
            nodesWith("حجم التحديث:")
        )
    }

    @Test
    fun dialog_shot_for_the_doctor() {
        render()
        rule.waitForIdle()
        val inst = InstrumentationRegistry.getInstrumentation()
        inst.waitForIdleSync()
        Thread.sleep(700)
        var previous: ByteArray? = null
        var settled: ByteArray? = null
        for (attempt in 0 until 12) {
            val b = inst.uiAutomation.takeScreenshot() ?: break
            val out = java.io.ByteArrayOutputStream()
            b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
            val bytes = out.toByteArray()
            if (previous != null && bytes.contentEquals(previous)) {
                settled = bytes; break
            }
            previous = bytes
            Thread.sleep(150)
        }
        val bytes = settled ?: previous ?: error("takeScreenshot returned nothing")
        val dir = inst.targetContext.filesDir
        File(dir, "update-dialog.png").writeBytes(bytes)
        val md5 = java.security.MessageDigest.getInstance("MD5").digest(bytes)
            .joinToString("") { "%02x".format(it) }
        File(dir, "update-dialog.status.txt").writeText("ok md5=$md5")
    }
}

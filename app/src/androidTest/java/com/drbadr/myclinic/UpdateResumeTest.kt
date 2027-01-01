package com.drbadr.myclinic

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.AppUpdate
import com.drbadr.myclinic.core.AppUpdateCheck
import com.drbadr.myclinic.ui.AppUpdateHost
import com.drbadr.myclinic.ui.MyClinicTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * حارس على «الملف الكامل يثبت على طول من غير تنزيل» (طلب الدكتور ٣١/١٢ ٣:٤٠).
 *
 * الفكرة فيها خطر: لو الحوار لقى ملف في `filesDir` اسمه `my-clinic.apk` وبنى القرار
 * على الحجم والـmd5 بس، ملف مش سليم بنفس الحجم والهاش (أو ملف من نسخة تانية) بيتعرض
 * للتثبيت. فالفحص هنا هو **الحالة السلبية**: ملف مطابق في الحجم والهاش لكنه مش APK
 * سليم → لازم الشاشة تعرض «تحميل» مش «تثبيت».
 *
 * والحالة الموجبة (APK سليم ورقمه أعلى → «تثبيت» على طول) بتتقاس في `UpdateDialogTest`
 * على الملف المنشور الحقيقي؛ مفيش APK حقيقي في الـtest APK نفسه نبنى منه حالة موجبة هنا.
 */
@RunWith(AndroidJUnit4::class)
class UpdateResumeTest {

    @get:Rule
    val rule = createComposeRule()

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext
    private val dir = File(ctx.filesDir, "updates")
    private val apk = File(dir, "my-clinic.apk")

    @After
    fun cleanUp() {
        runCatching { apk.delete() }
    }

    private fun infoFor(bytes: ByteArray) = AppUpdate(
        versionCode = 999_999,
        versionName = "test",
        url = "https://3slambadr-svg.github.io/clinic-app/download/my-clinic.apk",
        md5 = AppUpdateCheck.md5Of(bytes),
        size = bytes.size.toLong()
    )

    private fun tagCount(tag: String): Int =
        rule.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().size

    @Test
    fun a_matching_file_that_is_not_a_real_apk_is_not_offered_for_install() {
        dir.mkdirs()
        // الحجم والـmd5 مطابقين للمعلن — وكل حاجة تانية لأ.
        val fake = ByteArray(64 * 1024) { (it % 251).toByte() }
        apk.writeBytes(fake)

        rule.setContent {
            MyClinicTheme(dark = true) {
                AppUpdateHost(currentVersionCode = 1, overrideInfo = infoFor(fake))
            }
        }
        rule.waitForIdle()

        // الفحص بيجري على الـIO؛ بنستنى لحد ما الزرار يظهر، وبعدها بنشوف هو أنهي زرار.
        rule.waitUntil(20_000L) { tagCount("update_download") + tagCount("update_install") > 0 }
        assertEquals("ملف مش APK اتعرض للتثبيت — الفحص الناقص", 0, tagCount("update_install"))
        assertTrue("لازم يفضل «تحميل»", tagCount("update_download") > 0)
    }

    /**
     * جزء محفوظ من مرة فاتت: الحوار بيفتح على **«استئناف»** (قرار الدكتور ٣١/١٢ ٣:٤٦)،
     * ومابيعرضش تثبيت على ملف ناقص. والجزء مربوط بالنسخة: اسمه فيه أول ٨ من الـmd5.
     */
    @Test
    fun a_saved_partial_opens_on_resume_and_is_not_an_install() {
        dir.mkdirs()
        runCatching { apk.delete() }
        val published = ByteArray(4096) { 3 }
        val info = infoFor(published)
        val part = AppUpdateCheck.partFile(apk, info.md5)
        part.parentFile?.mkdirs()
        part.writeBytes(ByteArray(1024) { 7 })
        try {
            rule.setContent {
                MyClinicTheme(dark = true) {
                    AppUpdateHost(currentVersionCode = 1, overrideInfo = info)
                }
            }
            rule.waitForIdle()
            rule.waitUntil(20_000L) {
                rule.onAllNodesWithText("استئناف", substring = false).fetchSemanticsNodes().isNotEmpty()
            }
            assertEquals("ملف ناقص اتعرض للتثبيت", 0, tagCount("update_install"))
            assertEquals("الجزء اتحسب ملف كامل", 0, tagCount("update_install"))
        } finally {
            runCatching { part.delete() }
        }
    }

    /** اسم الجزء فيه بصمة النسخة — نسختين مختلفتين مابيختلطوش. */
    @Test
    fun the_partial_name_carries_the_version_fingerprint() {
        val a = AppUpdateCheck.partFile(File(dir, "my-clinic.apk"), "aaaaaaaa1111111111111111111111111")
        val b = AppUpdateCheck.partFile(File(dir, "my-clinic.apk"), "bbbbbbbb2222222222222222222222222")
        assertTrue("اسم الجزء الأول: " + a.name, a.name.contains("aaaaaaaa"))
        assertTrue("اسم الجزء التاني: " + b.name, b.name.contains("bbbbbbbb"))
        assertTrue("الاسمين مختلفين", a.name != b.name)
    }
}

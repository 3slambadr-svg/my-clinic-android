package com.drbadr.myclinic

import com.drbadr.myclinic.core.AppUpdateCheck
import com.drbadr.myclinic.bridge.MigrationBridge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * حارس على قراية `app-version-app.json` وقرار ظهور البانر.
 *
 * أخطر حاجة في الجسر إنه **بينزّل ويشغّل مثبّت لحزمة تانية**. فكل حقل في الملف ده
 * بيتحكم في إيه اللي بيتسطّب: رابط من أصل تاني، أو md5 مش ٣٢ حرف، أو حزمة مكتوبة غلط
 * — كلها لازم ترفض الملف كله، مش تتحايل عليه.
 */
@RunWith(RobolectricTestRunner::class)
class MigrationBridgeTest {

    private val json = """
        {
          "versionCode": 12,
          "versionName": "1.0.0 (12)-app",
          "url": "https://3slambadr-svg.github.io/clinic-app/download/my-clinic-app.apk",
          "md5": "0123456789abcdef0123456789abcdef",
          "size": 15046012,
          "package": "com.drbadr.myclinic.app"
        }
    """.trimIndent()

    @Test
    fun theManifestIsReadAsWritten() {
        val r = MigrationBridge.parse(json)!!
        assertEquals(12, r.versionCode)
        assertEquals("1.0.0 (12)-app", r.versionName)
        assertEquals("https://3slambadr-svg.github.io/clinic-app/download/my-clinic-app.apk", r.url)
        assertEquals("0123456789abcdef0123456789abcdef", r.md5)
        assertEquals(15046012L, r.size)
        assertEquals(MigrationBridge.NEW_PACKAGE, r.packageName)
    }

    @Test
    fun thePackageFieldIsOptionalAndDefaultsToTheNewOne() {
        // الحقل في `json` بعد `trimIndent()` بقى قدامه مسافتين، مش عشرة.
        // لو الـreplace مالقاش السطر بيرجع النص زي ما هو، والتست ساعتها بيختبر
        // النسخة اللي فيها الحقل — عشان كده بنأكد إن الشيل حصل فعلًا قبل أي حكم.
        val packageLine = ",\n  \"package\": \"com.drbadr.myclinic.app\""
        assertTrue("السطر اللي بيتشال لازم يكون موجود في json", json.contains(packageLine))
        val noPackage = json.replace(packageLine, "")
        assertNotEquals("الـreplace لازم يغيّر النص فعلًا", json, noPackage)
        assertFalse("الملف لازم يتقري من غير حقل package", noPackage.contains("package"))
        val r = MigrationBridge.parse(noPackage)!!
        assertEquals(MigrationBridge.NEW_PACKAGE, r.packageName)
    }

    @Test
    fun aManifestNamingAnotherPackageIsRefused() {
        val other = json.replace("com.drbadr.myclinic.app", "com.drbadr.myclinic.clinic")
        assertNull("ملف بيقول حزمة تانية لازم يترفض بالكامل", MigrationBridge.parse(other))
    }

    @Test
    fun aForeignHostIsRefused() {
        val evil = json.replace(
            "https://3slambadr-svg.github.io/clinic-app/download/my-clinic-app.apk",
            "https://example.com/my-clinic-app.apk"
        )
        assertNull(MigrationBridge.parse(evil))
        assertFalse(MigrationBridge.urlAllowed("https://example.com/x.apk"))
        assertFalse(MigrationBridge.urlAllowed("http://3slambadr-svg.github.io/clinic-app/download/x.apk"))
    }

    @Test
    fun aBrokenMd5OrSizeIsRefused() {
        assertNull(MigrationBridge.parse(json.replace("0123456789abcdef0123456789abcdef", "xyz")))
        // ٣٣ حرف — أطول من الصح بحرف واحد، وبرضه مرفوض.
        assertNull(
            MigrationBridge.parse(
                json.replace(
                    "0123456789abcdef0123456789abcdef",
                    "0123456789abcdef0123456789abcdef0"
                )
            )
        )
        // ٣٢ حرف بس فيهم حرف مش hex — الطول صح والمحتوى غلط.
        assertNull(
            MigrationBridge.parse(
                json.replace(
                    "0123456789abcdef0123456789abcdef",
                    "0123456789abcdef0123456789abcdeZ"
                )
            )
        )
        assertNull(MigrationBridge.parse(json.replace("\"size\": 15046012", "\"size\": 0")))
        assertNull(MigrationBridge.parse(json.replace("\"size\": 15046012", "")))
        assertNull(MigrationBridge.parse(json.replace("\"versionCode\": 12", "\"versionCode\": 0")))
    }

    @Test
    fun theTwoBridgesAcceptExactlyTheSameOrigins() {
        // المسارين منفصلين في الكود بقصد، بس الأمان لازم يكون واحد: أي أصل مسموح
        // للتحديث الذاتي لازم يكون مسموح للجسر والعكس.
        assertEquals(AppUpdateCheck.ALLOWED_PREFIXES, MigrationBridge.ALLOWED_PREFIXES)
    }

    @Test
    fun theBannerShowsOnceAndOnlyForANewerBuild() {
        // أول مرة: مفيش نسخة متسجّلة، والمنشور ١٢.
        assertTrue(MigrationBridge.shouldShow(seenVersion = 0, releaseVersionCode = 12, installed = false))
        // اتقفل على ١٢ → مايرجعش لنفس الرقم.
        assertFalse(MigrationBridge.shouldShow(seenVersion = 12, releaseVersionCode = 12, installed = false))
        // ولا لنسخة أقدم (السيرفر رجع لتحت بالغلط).
        assertFalse(MigrationBridge.shouldShow(seenVersion = 12, releaseVersionCode = 11, installed = false))
        // بس يرجع لو فيه أحدث.
        assertTrue(MigrationBridge.shouldShow(seenVersion = 12, releaseVersionCode = 13, installed = false))
        // والحزمة الجديدة مركّبة = مفيش بانر خالص، مهما كان الرقم.
        assertFalse(MigrationBridge.shouldShow(seenVersion = 0, releaseVersionCode = 99, installed = true))
    }

    @Test
    fun theApkLivesWhereTheFileProviderCanShareIt() {
        // مسار الـAPK لازم يبقى جوّه `filesDir/updates` — ده المسار الوحيد اللي
        // `update_paths.xml` بيفتحه. لو اتغيّر، خطة الـIntent التانية بتفشل صامتة.
        val ctx = org.robolectric.RuntimeEnvironment.getApplication()
        val f = MigrationBridge.apkFile(ctx)
        assertEquals("updates", f.parentFile!!.name)
        assertTrue(f.absolutePath.startsWith(ctx.filesDir.absolutePath))
    }
}

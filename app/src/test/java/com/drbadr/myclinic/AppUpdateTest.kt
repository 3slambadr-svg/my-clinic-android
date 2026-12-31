package com.drbadr.myclinic

import com.drbadr.myclinic.core.AppUpdateCheck
import com.drbadr.myclinic.core.DownloadProgress
import com.drbadr.myclinic.core.DownloadText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * مقارنة النسخ اللي الحوار بيبني عليها قراره.
 *
 * الدكتور ٣٠/١٢: «أول ما يفتح المساعد أو المدير يلاقي التطبيق بيقول له إنه يتحدث».
 * الحوار مايظهرش إلا لو الرقم المنشور **أكبر** — مساوي أو أصغر = سكوت، عشان نسخة
 * أقدم على السيرفر ما تعملش «فيه تحديث» وهمي.
 */
class AppUpdateTest {

    private val json = """
        {
          "versionCode": 1684,
          "versionName": "1.0.0",
          "url": "https://3slambadr-svg.github.io/clinic-app/download/my-clinic.apk",
          "md5": "7e3e518774a679dd5cc40d7282d2194d",
          "size": 14065282
        }
    """.trimIndent()

    @Test
    fun theManifestIsReadAsWritten() {
        val u = AppUpdateCheck.parse(json)!!
        assertEquals(1684, u.versionCode)
        assertEquals("1.0.0", u.versionName)
        assertEquals("https://3slambadr-svg.github.io/clinic-app/download/my-clinic.apk", u.url)
        assertEquals("7e3e518774a679dd5cc40d7282d2194d", u.md5)
        assertEquals(14065282L, u.size)
    }

    @Test
    fun anOlderBuildSeesTheUpdate() {
        assertTrue("المنشور أحدث → الحوار يظهر", AppUpdateCheck.isNewer(current = 1683, remote = 1684))
    }

    @Test
    fun theSameOrOlderBuildStaysQuiet() {
        assertFalse("نفس الرقم = مفيش تحديث", AppUpdateCheck.isNewer(1684, 1684))
        assertFalse("نسخة أقدم على السيرفر ما تعملش تحديث", AppUpdateCheck.isNewer(1685, 1684))
    }

    @Test
    fun aBrokenManifestIsIgnoredNotGuessed() {
        assertNull(AppUpdateCheck.parse("not json at all"))
        assertNull("بدون md5 سليم مفيش تنزيل", AppUpdateCheck.parse(json.replace("7e3e518774a679dd5cc40d7282d2194d", "abc")))
        assertNull("بدون رابط مفيش تنزيل", AppUpdateCheck.parse(json.replace("https://3slambadr-svg.github.io/clinic-app/download/my-clinic.apk", "")))
    }

    @Test
    fun aManifestFromAnyOtherHostIsRefused() {
        // الـurl والـmd5 في نفس الملف: أي وصول للمستودع يقدر يوجّه التطبيق على ملف تاني.
        val foreign = json.replace(
            "https://3slambadr-svg.github.io/clinic-app/download/my-clinic.apk",
            "https://evil.example/my-clinic.apk"
        )
        assertNull("رابط من هوست تاني مرفوض", AppUpdateCheck.parse(foreign))
        assertTrue(AppUpdateCheck.urlAllowed("https://3slambadr-svg.github.io/clinic-app/download/my-clinic.apk"))
        assertTrue(AppUpdateCheck.urlAllowed("https://clinic-bot.3slambadr.workers.dev/dl"))
        assertFalse(AppUpdateCheck.urlAllowed("http://3slambadr-svg.github.io/clinic-app/download/my-clinic.apk"))
        assertFalse(AppUpdateCheck.urlAllowed("https://3slambadr-svg.github.io.evil.test/x.apk"))
    }

    @Test
    fun theChecksumIsTheSameOneShipApkWrites() {
        // نفس البايتات اللي في التقرير: md5 بيتحسب بالطريقة اللي السكريبت بيقارن بيها.
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", AppUpdateCheck.md5Of(ByteArray(0)))
        assertEquals("900150983cd24fb0d6963f7d28e17f72", AppUpdateCheck.md5Of("abc".toByteArray()))
    }

    // ---------------------------------------------------------------- الاستكمال والتقدّم
    // طلب الدكتور ٣١/١٢ ٣:٤٠: «الملف الناقص يتحفظ ويكمّل من حيث وقف».

    @Test
    fun aPartialFileIsResumedFromWhereItStopped() {
        assertEquals("نص الملف محفوظ → نكمّل من ٣ ميجا", 3L * 1024 * 1024, AppUpdateCheck.resumeFrom(3L * 1024 * 1024, 14L * 1024 * 1024))
        assertEquals("مفيش ملف → من الأول", 0L, AppUpdateCheck.resumeFrom(0L, 14L * 1024 * 1024))
        assertEquals("طول سالب (قراية بايظة) → من الأول", 0L, AppUpdateCheck.resumeFrom(-5L, 14L * 1024 * 1024))
    }

    @Test
    fun aPartialFileAsBigAsThePublishedOneStartsOver() {
        // ملف بحجم المنشور ومش مطابق = تالف. الاستكمال عليه بيدّي ملف مستحيل يطابق.
        assertEquals(0L, AppUpdateCheck.resumeFrom(14L * 1024 * 1024, 14L * 1024 * 1024))
        assertEquals(0L, AppUpdateCheck.resumeFrom(20L * 1024 * 1024, 14L * 1024 * 1024))
    }

    @Test
    fun theProgressLineShowsPercentMegabytesAndSpeed() {
        val half = DownloadProgress(done = 7L * 1024 * 1024, total = 14L * 1024 * 1024, bytesPerSec = 2L * 1024 * 1024)
        assertEquals(50, DownloadText.percent(half))
        val line = DownloadText.line(half)
        assertTrue("فيها النسبة: $line", line.contains("50%"))
        assertTrue("وفيها ميجا من ميجا: $line", line.contains("7.0 من 14.0 ميجا"))
        assertTrue("وفيها السرعة: $line", line.contains("2.0 ميجا/ث"))
        // أول لحظة: مفيش سرعة لسه، والسطر مايقولش «٠.٠ ميجا/ث» كداب.
        val start = DownloadText.line(DownloadProgress(0, 14L * 1024 * 1024, 0))
        assertTrue("من غير سرعة في الأول: $start", !start.contains("ميجا/ث"))
        assertTrue(start.contains("0%"))
        // الحجم المجهول مايعملش قسمة على صفر.
        assertEquals(0, DownloadText.percent(DownloadProgress(100, 0, 0)))
    }
}

package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * المظهر: نهار / ليل / حسب النظام — من غير إيميوليتور، لأن ده **منطق** مش بكسل:
 * إيه اللي بيتحفظ، وإيه اللي بيقراه التطبيق بعد ما يتقفل ويتفتح، وإيه اللي بيحصل
 * لما الموبايل يقلب لوحده.
 *
 * اللي مش مقاس هنا ومكتوب صريح: إن الشاشة بترسم اللوحة الغامقة فعلاً — ده محتاج
 * إطار من جهاز، والاختبار ده مابيدّعيش إنه بيقيسه.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ThemeModeTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    private fun prefs() = ctx().getSharedPreferences("clinic", Context.MODE_PRIVATE)

    private fun freshInstall() {
        prefs().edit().clear().commit()
    }

    /** تنصيب جديد: مفيش اختيار محفوظ، فالتطبيق بيمشي على الموبايل. */
    @Test
    fun `a fresh install follows the phone`() {
        freshInstall()
        val s = AppState(demo = true, appContext = ctx())

        assertEquals("التنصيب الجديد بيمشي على الموبايل", ThemeMode.SYSTEM, s.themeMode)
        assertTrue("موبايل ليلي = تطبيق ليلي", s.darkFor(true))
        assertFalse("موبايل نهاري = تطبيق نهاري", s.darkFor(false))
    }

    /** اللي اختار «ليلي» قبل التحديث بيفضل على اختياره — مش بيتحوّل لـ«حسب النظام». */
    @Test
    fun `a user who chose dark before the update keeps it`() {
        freshInstall()
        prefs().edit().putBoolean("theme_dark", true).commit()

        val s = AppState(demo = true, appContext = ctx())

        assertEquals("الاختيار القديم بيتقرا ليل", ThemeMode.DARK, s.themeMode)
        assertTrue("ومايتغيّرش لما الموبايل يبقى نهاري", s.darkFor(false))
    }

    /** ونفس الحكاية للنهاري: اختيار صريح مش بيتحوّل لـ«حسب النظام» بالغلط. */
    @Test
    fun `a user who chose light before the update keeps it`() {
        freshInstall()
        prefs().edit().putBoolean("theme_dark", false).commit()

        val s = AppState(demo = true, appContext = ctx())

        assertEquals("الاختيار القديم بيتقرا نهار", ThemeMode.LIGHT, s.themeMode)
        assertFalse("ومايتغيّرش لما الموبايل يبقى ليلي", s.darkFor(true))
    }

    /** «حسب النظام» بيتحفظ زي أي اختيار تاني، وبيفضل بعد إعادة التشغيل. */
    @Test
    fun `following the phone survives a restart`() {
        freshInstall()
        val first = AppState(demo = true, appContext = ctx())
        first.themeMode = ThemeMode.DARK
        first.themeMode = ThemeMode.SYSTEM

        assertEquals("system", prefs().getString("theme_mode", null))
        assertFalse("والمفتاح القديم بيتكتب كمان (ليل؟ لأ)", prefs().getBoolean("theme_dark", true))

        val second = AppState(demo = true, appContext = ctx())
        assertEquals("فضل «حسب النظام» بعد إعادة التشغيل", ThemeMode.SYSTEM, second.themeMode)
        assertTrue(second.darkFor(true))
        assertFalse(second.darkFor(false))
    }

    /** صف الوضع الليلي في الدرج: بيقلب لاختيار صريح، وبيتحفظ زي الأول. */
    @Test
    fun `the drawer toggle makes an explicit choice`() {
        freshInstall()
        val s = AppState(demo = true, appContext = ctx())
        assertFalse("البداية نهار (الموبايل نهاري في الاختبار)", s.dark)

        s.toggleDark()
        assertEquals(ThemeMode.DARK, s.themeMode)
        assertTrue(s.dark)
        assertTrue("المفتاح القديم بيتكتب كمان", prefs().getBoolean("theme_dark", false))

        s.toggleDark()
        assertEquals(ThemeMode.LIGHT, s.themeMode)
        assertFalse(s.dark)
        assertFalse(prefs().getBoolean("theme_dark", true))
    }

    /** قيمة الموبايل اللي جذر الواجهة بيحدّثها هي اللي «حسب النظام» بيقراها. */
    @Test
    fun `the system value reaches the app only through the follow mode`() {
        freshInstall()
        val s = AppState(demo = true, appContext = ctx())
        s.systemDark = true
        assertTrue("حسب النظام + موبايل ليلي = ليلي", s.dark)

        s.themeMode = ThemeMode.LIGHT
        assertFalse("اختيار النهار مابيتحركش مع الموبايل", s.dark)

        s.themeMode = ThemeMode.DARK
        s.systemDark = false
        assertTrue("واختيار الليل كمان", s.dark)
    }
}

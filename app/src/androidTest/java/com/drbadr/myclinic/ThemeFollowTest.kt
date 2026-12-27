package com.drbadr.myclinic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.DarkPalette
import com.drbadr.myclinic.ui.LightPalette
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.ThemeMode
import com.drbadr.myclinic.ui.settings.SettingsPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * «حسب النظام» على جهاز: الخيار موجود في الإعدادات، واللوحة بتتغيّر مع الموبايل
 * والتطبيق مفتوح — من غير ما يتقفل ويتفتح.
 *
 * اللي بيقاس هنا هو المسار الحقيقي: `AppState.darkFor` ← `MyClinicTheme` ←
 * `LocalPalette` اللي كل شاشة بتقرا منه. القيمة اللي بتتحط في `darkFor` هي نفسها اللي
 * جذر التطبيق بياخدها من `isSystemInDarkTheme()` في `MyClinicApp` — والنص اللي فوق
 * اللوحة (إطار الجهاز) هو اللي بيوري الشكل، والاختبار ده بيوري إن اللوحة بتتبدّل.
 */
@RunWith(AndroidJUnit4::class)
class ThemeFollowTest {

    @get:Rule
    val rule = createComposeRule()

    private fun state(): AppState {
        val s = AppState(demo = true)
        s.identity = IdentityState.Ready(
            uid = "u-theme",
            email = "theme@clinic.test",
            role = Role.ADMIN,
            perms = emptyMap()
        )
        return s
    }

    /** موبايل بيقلب نهار/ليل والتطبيق مفتوح: نفس الشاشة، لوحة تانية. */
    @Test
    fun followingThePhoneChangesTheScreenWhileTheAppIsOpen() {
        val s = state()
        s.themeMode = ThemeMode.SYSTEM
        val phoneIsDark = mutableStateOf(false)
        var seen: Palette? = null

        rule.setContent {
            MyClinicTheme(dark = s.darkFor(phoneIsDark.value)) {
                seen = LocalPalette.current
                Box(Modifier.fillMaxSize().background(LocalPalette.current.bg))
            }
        }
        rule.waitForIdle()
        assertEquals("موبايل نهاري → لوحة النهار", LightPalette.bg, seen!!.bg)

        phoneIsDark.value = true
        rule.waitForIdle()
        assertEquals(
            "نفس الشاشة، الموبايل بقى ليلي → لوحة الليل، من غير إعادة تشغيل",
            DarkPalette.bg,
            seen!!.bg
        )

        phoneIsDark.value = false
        rule.waitForIdle()
        assertEquals("ورجوع الموبايل للنهار بيرجّع لوحة النهار", LightPalette.bg, seen!!.bg)
    }

    /** اللي اختار نهار أو ليل بنفسه مايتحركش مع الموبايل. */
    @Test
    fun anExplicitChoiceDoesNotMoveWhenThePhoneMoves() {
        val s = state()
        s.themeMode = ThemeMode.LIGHT
        val phoneIsDark = mutableStateOf(false)
        var seen: Palette? = null

        rule.setContent {
            MyClinicTheme(dark = s.darkFor(phoneIsDark.value)) {
                seen = LocalPalette.current
                Box(Modifier.fillMaxSize().background(LocalPalette.current.bg))
            }
        }
        rule.waitForIdle()

        phoneIsDark.value = true
        rule.waitForIdle()
        assertEquals("اختيار النهار ثابت مهما عمل الموبايل", LightPalette.bg, seen!!.bg)
    }

    /** الخيار التالت موجود في شاشة الإعدادات الحقيقية، والدوسة عليه بتختاره. */
    @Test
    fun theSettingsScreenOffersFollowingThePhone() {
        val s = state()
        s.themeMode = ThemeMode.LIGHT
        rule.setContent { MyClinicTheme(dark = false) { SettingsPage(s) } }
        rule.waitForIdle()

        val chips = rule.onAllNodesWithText("حسب النظام", substring = true).fetchSemanticsNodes()
        assertTrue("شيبس «حسب النظام» لازم يكون في كارت المظهر", chips.isNotEmpty())

        TapInWindow.tap(
            rule,
            "شيبس «حسب النظام»",
            rule.onAllNodesWithText("حسب النظام", substring = true).onFirst()
        )

        assertEquals("الدوسة اختارت «حسب النظام»", ThemeMode.SYSTEM, s.themeMode)
    }
}

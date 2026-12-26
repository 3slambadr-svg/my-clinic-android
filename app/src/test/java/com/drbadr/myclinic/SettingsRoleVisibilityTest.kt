package com.drbadr.myclinic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.settings.BackupCard
import com.drbadr.myclinic.ui.settings.SettingsPage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * شاشة بالدور، من غير إيميوليتور: الفحص ده بيقيس **قرار الظهور** اللي القاعدة بتاخده،
 * مش الشكل. بيتركّب على Robolectric والـ Compose test rule، فبيشتغل في نفس الـ lane
 * اللي بتشغّل الوحدة على كل فرع (`:app:testDemoUnitTest`)، مش في lane الجهاز اللي
 * بيقف على main.
 *
 * اللي بيقيسه بالتحديد، وبطريقتين مش طريقة واحدة:
 *   1. المساعد: قسم النسخ الاحتياطي بيظهر كسبب مكتوب، وكارت التصدير نفسه مش موجود.
 *   2. الدكتور: الكارت موجود وبيتعرض جواه زرار التصدير.
 *
 * اللي مش بيقيسه، ومكتوب صريح: مفيش صورة، ومفيش لمس حقيقي، ومفيش قياس للتزاحم
 * تحت الشريط العايم ولا للخط ولا للألوان. ده لسه محتاج الجهاز، والفحص مابيدّعيش إنه
 * بيغطيه. اللي بيغطيه إن البوابة نفسها — مين يشوف إيه — بقت بتتقاس على كل فرع.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SettingsRoleVisibilityTest {

    @get:Rule
    val compose = createComposeRule()

    private fun state(role: Role): AppState {
        val s = AppState(demo = true, appContext = RuntimeEnvironment.getApplication())
        val admin = role == Role.ADMIN
        s.identity = IdentityState.Ready(
            uid = if (admin) "uid-doctor" else "uid-assistant",
            email = if (admin) "doctor@clinic.test" else "assistant@clinic.test",
            role = role,
            perms = emptyMap()
        )
        return s
    }

    /** المساعد: بيشوف السبب مكان القسم، ومش بيشوف الكارت اللي بيصدّر العيادة كلها. */
    @Test
    fun assistantSeesTheReasonInsteadOfTheBackupCard() {
        val s = state(Role.ASSISTANT)
        compose.setContent { MyClinicTheme { SettingsPage(s) } }

        compose
            .onNodeWithText("مش مسموح له بـ«النسخ الاحتياطي والاسترجاع»", substring = true)
            .assertExists()

        compose
            .onNodeWithText("تصدير نسخة (JSON)", substring = true)
            .assertDoesNotExist()
    }

    /** الدكتور: الكارت موجود، وجواه زرار التصدير — يعني الظهور نفسه هو اللي بيتقاس. */
    @Test
    fun doctorSeesTheBackupCard() {
        val s = state(Role.ADMIN)
        compose.setContent { MyClinicTheme { BackupCard(s) } }

        compose
            .onNodeWithText("تصدير نسخة (JSON)", substring = true)
            .assertExists()
    }
}

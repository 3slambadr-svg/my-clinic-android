package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * سياسة الباسورد **واحدة** لكل الأبواب.
 *
 * العيب (مراجعة أمان ١/١): الدكتور طلب ٨ حروف + حروف وأرقام، والحاجة اتظبّطت في الشاشة
 * الإجبارية بس ([com.drbadr.myclinic.core.NewPasswordRules]). حوار «مساعد جديد؟ اعمل
 * حساب» كان بيقبل ٦ حروف، وبطاقة «كلمة السر» في الإعدادات كمان — يعني أي حد يقدر
 * يحطّ باسورد أضعف من اللي الدكتور ظبّطه، من غير ما حد ياخد باله.
 *
 * الملف ده بيقيس البابين التانيين على نفس الدالة اللي الشاشة الإجبارية بتستخدمها.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class PasswordPolicyTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    @Test
    fun theSettingsCardRefusesSixCharacters() {
        // اللي كان بيعدّي قبل كده: ٦ حروف.
        assertEquals(
            "الباسورد الجديد لازم 8 حروف على الأقل",
            SettingsStore.changeProblem("OldPass123", "Abc123", "Abc123")
        )
    }

    @Test
    fun theSettingsCardRefusesLettersOnly() {
        assertEquals(
            "لازم حروف وأرقام مع بعض",
            SettingsStore.changeProblem("OldPass123", "abcdefgh", "abcdefgh")
        )
    }

    @Test
    fun theSettingsCardWantsTheSamePasswordTwice() {
        assertEquals(
            "التأكيد مش زي الباسورد",
            SettingsStore.changeProblem("OldPass123", "NewClinic2027", "NewClinic2026")
        )
    }

    @Test
    fun theSettingsCardTakesAGoodPassword() {
        assertNull(SettingsStore.changeProblem("OldPass123", "NewClinic2027", "NewClinic2027"))
    }

    @Test
    fun theSignUpDialogUsesTheSameRule() {
        // حوار التسجيل بينادي `NewPasswordRules.problem("", pass, confirm)` — نفس الدالة
        // اللي الشاشة الإجبارية بتستخدمها، فمفيش نسخة تالتة من السياسة.
        assertEquals(
            "الباسورد الجديد لازم 8 حروف على الأقل",
            com.drbadr.myclinic.core.NewPasswordRules.problem("", "Abc123", "Abc123")
        )
    }
}

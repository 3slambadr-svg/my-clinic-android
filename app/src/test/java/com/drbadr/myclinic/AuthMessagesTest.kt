package com.drbadr.myclinic

import com.drbadr.myclinic.core.AuthMessages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * رسائل الدخول والباسورد — القاعدة الواحدة اللي الملف ده بيحرسها:
 *
 * **مفيش رسالة بتقول إن إيميل معيّن له حساب.** قبل كده شاشة الدخول كانت بتقول
 * «الإيميل ده مش مسجل»، وشاشة «نسيت كلمة السر» كمان (الاتنين كانوا بيمرّوا على نفس
 * `SettingsStore.passwordError`). يعني أي حد معاه التطبيق كان يقدر يسأل: الإيميل ده
 * له حساب في العيادة؟ وياخد جواب — وده تسريب بيانات حسابات مش كلمات سر.
 *
 * اللي بيتقاس هنا القرار بس (نص فايربيز → رسالة عربية)، مش الشاشة ومش فايربيز.
 */
class AuthMessagesTest {

    /** نصوص فايربيز الحقيقية اللي بتوصل في الاستثناءات. */
    private val unknownAccountTexts = listOf(
        "There is no user record corresponding to this identifier. The user may have been deleted.",
        "no user record",
        "The password is invalid or the user does not have a password.",
        "password is invalid",
        "INVALID_LOGIN_CREDENTIALS",
        "ERROR_INVALID_CREDENTIAL",
        "ERROR_USER_NOT_FOUND",
        "The email address is badly formatted." // إيميل غلط شكلاً، لسه مفيش تأكيد وجود
    )

    @Test
    fun aMissingAccountAndAWrongPasswordSayTheSameThing() {
        // **الجملة واحدة للاتنين**: اللي بيغلط في الباسورد واللي بيسأل عن إيميل
        // مش موجود لازم يشوفوا نفس النص، وإلا النص نفسه بقى أداة استعلام.
        for (raw in unknownAccountTexts) {
            val msg = AuthMessages.signIn(raw)
            assertFalse(
                "رسالة الدخول بتفضح وجود الحساب: «$msg» جاية من «$raw»",
                msg.contains("مش مسجل") || msg.contains("مفيش حساب") || msg.contains("مش موجود")
            )
        }
        assertEquals(AuthMessages.WRONG, AuthMessages.signIn("no user record"))
        assertEquals(AuthMessages.WRONG, AuthMessages.signIn("password is invalid"))
    }

    @Test
    fun aWrongEmailShapeIsStillNamed() {
        // الإيميل الغلط شكلاً مفيش فيه أي معلومة عن حساب، والمستخدم محتاج يعرف.
        assertEquals(AuthMessages.BAD_EMAIL, AuthMessages.signIn("The email address is badly formatted."))
    }

    @Test
    fun theNetworkAndTheRateLimitHaveTheirOwnSentences() {
        assertEquals(AuthMessages.NO_NET, AuthMessages.signIn("network-request-failed"))
        // **بالشرطة زي ما فايربيز بتبعت الكود:** أول نسخة من الدالة كانت بتقارن
        // بالشرطة السفلية بس، والكود ده كان بيقع على «خطأ غير معروف» — اتلقط بتشغيل
        // الدالة نفسها على الأكواد الحقيقية مش بقراية الكود.
        assertEquals(AuthMessages.TOO_MANY, AuthMessages.signIn("too-many-requests"))
        assertEquals(AuthMessages.TOO_MANY, AuthMessages.signIn("We have blocked all requests from this device (too many requests)"))
        assertEquals(AuthMessages.TOO_MANY, AuthMessages.signIn("TOO_MANY_ATTEMPTS_TRY_LATER"))
    }

    @Test
    fun aCredentialCodeWithACapitalUnderscoreFormIsStillTheGenericSentence() {
        // فايربيز بترجّع `ERROR_INVALID_CREDENTIAL` كمان، مش `invalid-credential` بس.
        assertEquals(AuthMessages.WRONG, AuthMessages.signIn("ERROR_INVALID_CREDENTIAL"))
    }

    @Test
    fun noRawFirebaseTextReachesTheUser() {
        // النص الإنجليزي الخام كان بيوصل للشاشة في الحالة الأخيرة.
        val msg = AuthMessages.signIn("INTERNAL_ERROR: something odd happened")
        assertEquals(AuthMessages.GENERIC, msg)
        assertFalse(msg.contains("INTERNAL_ERROR"))
    }

    @Test
    fun aResetLinkForAnUnknownEmailIsTreatedAsSent() {
        // الشاشة بتوعد بـ«لو الإيميل مسجل، اللينك هيوصلك» — فالمسجل وغير المسجل
        // لازم ياخدوا نفس الرد. `null` = اتعامل كإنه اتبعت.
        assertNull(AuthMessages.resetLink("There is no user record corresponding to this identifier."))
        assertNull(AuthMessages.resetLink("INVALID_LOGIN_CREDENTIALS"))
    }

    @Test
    fun aResetLinkThatFailedForARealReasonSaysSo() {
        // هنا الخطأ حقيقي ومالوش علاقة بوجود الحساب: النت أو المحاولات الكتير.
        assertEquals(AuthMessages.NO_NET, AuthMessages.resetLink("network-request-failed"))
        assertEquals(AuthMessages.TOO_MANY, AuthMessages.resetLink("too-many-requests"))
    }

    @Test
    fun changingAPasswordMaySayTheOldOneIsWrong() {
        // اللي بيغيّر الباسورد داخل أصلاً على حسابه — مفيش تسريب في الجملة دي.
        assertEquals("كلمة السر الحالية غلط", AuthMessages.change("wrong-password"))
        assertEquals("كلمة السر الحالية غلط", AuthMessages.change("ERROR_WRONG_PASSWORD"))
    }

    @Test
    fun theWeakPasswordSentenceIsTheAppsPolicyNotFirebases() {
        // فايربيز بتقبل ٦ حروف؛ التطبيق بيطلب ٨ + حروف وأرقام. النص القديم كان
        // بيوعد بقاعدة أضعف من اللي بنفرضها.
        assertEquals(AuthMessages.WEAK, AuthMessages.change("weak-password"))
        assertTrue("رسالة الباسورد الضعيف لازم تقول ٨", AuthMessages.WEAK.contains("٨"))
    }
}

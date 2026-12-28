package com.drbadr.myclinic

import com.drbadr.myclinic.core.DriveFailure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ليه «اربط درايف» فشل — والجواب لازم يكون مفهوم.
 *
 * العيب اللي الاختبار ده بيحميه: الشاشة كانت بتعرض `ApiException.message` من جوجل
 * زي ما هي، ورسالة الكود 10 بتبقى «10: » وبس. يعني زرار مابيعملش حاجة ولا بيقول
 * ليه. الاختبار بيفشل لو رجعنا لرسالة فاضية أو لكود من غير تفسير.
 */
class DriveFailureTest {

    private val codes = listOf(
        DriveFailure.NETWORK_ERROR,
        DriveFailure.INTERNAL_ERROR,
        DriveFailure.DEVELOPER_ERROR,
        DriveFailure.ERROR,
        DriveFailure.TIMEOUT,
        DriveFailure.CANCELED,
        DriveFailure.API_NOT_CONNECTED,
        DriveFailure.SIGN_IN_REQUIRED,
        DriveFailure.INVALID_ACCOUNT,
        DriveFailure.SIGN_IN_FAILED,
        DriveFailure.CANCELLED_BY_USER
    )

    @Test
    fun everyCodeSaysSomethingUseful() {
        for (code in codes) {
            val text = DriveFailure.explain(code)
            assertTrue("code $code has no explanation", text.length > 20)
            assertFalse("code $code leaked a null", text.contains("null"))
            assertFalse("code $code is only a number", text.trim() == "$code:")
        }
    }

    @Test
    fun developerErrorSaysItIsTheBuildNotHisPhone() {
        val text = DriveFailure.explain(DriveFailure.DEVELOPER_ERROR)
        assertTrue("the code must stay visible: $text", text.contains("10"))
        assertTrue("it must say the app's Google setup is missing: $text", text.contains("إعداد جوجل"))
        assertTrue("it must not blame his phone: $text", text.contains("مش عيب في الموبايل"))
        assertTrue(DriveFailure.isConfigProblem(DriveFailure.DEVELOPER_ERROR))
    }

    @Test
    fun onlyConfigCodesAreCalledConfigProblems() {
        assertTrue(DriveFailure.isConfigProblem(DriveFailure.SIGN_IN_FAILED))
        for (code in codes - DriveFailure.DEVELOPER_ERROR - DriveFailure.SIGN_IN_FAILED) {
            assertFalse("code $code is not a configuration problem", DriveFailure.isConfigProblem(code))
        }
        assertFalse(DriveFailure.isConfigProblem(null))
    }

    @Test
    fun cancellingTheConsentIsNotABug() {
        val text = DriveFailure.explain(DriveFailure.CANCELLED_BY_USER)
        assertTrue(text, text.contains("الموافقة"))
        assertFalse("a cancel is not a failure of the app", text.contains("خطأ"))
    }

    @Test
    fun networkAndTimeoutSayTryAgain() {
        assertTrue(DriveFailure.explain(DriveFailure.NETWORK_ERROR).contains("النت"))
        assertTrue(DriveFailure.explain(DriveFailure.TIMEOUT).contains("جرّب تاني"))
    }

    @Test
    fun unknownCodeKeepsTheNumberSoItCanBeReported() {
        val text = DriveFailure.explain(1234)
        assertTrue(text, text.contains("1234"))
    }

    @Test
    fun noCodeFallsBackToWhatGoogleSaid() {
        assertTrue(DriveFailure.explain(null, "boom").contains("boom"))
        assertTrue(DriveFailure.explain(null, null).contains("الربط ماحصلش"))
        assertFalse(DriveFailure.explain(null, "  ").contains("null"))
    }

    /** السجل بيشيل الأرقام قبل ما يكتب، فسطر السجل لازم يبقى مفهوم من غيرها. */
    @Test
    fun diaryLinesHaveNoDigits() {
        val digit = Regex("[0-9]")
        for (code in codes + listOf(null, 1234)) {
            val line = DriveFailure.diary(code)
            assertTrue("code $code: $line", line.length > 10)
            assertFalse("code $code kept a digit: $line", digit.containsMatchIn(line))
        }
    }

    @Test
    fun diaryKeepsTheReasonApart() {
        assertEquals(
            "إعداد جوجل للتطبيق ناقص — درايف مش متاح في النسخة دي",
            DriveFailure.diary(DriveFailure.DEVELOPER_ERROR)
        )
    }

    /**
     * خدمات جوجل بلاي متقفلة أو محتاجة تحديث مش «جوجل اتعثرت».
     *
     * قبل كده الحالة دي كانت بتتقال بكود جوجل 17 ومعاها «جرّب تاني بعد شوية» — نصيحة
     * على باب مقفول: إعادة المحاولة عمرها ما هتصلحها، والكود 17 نفسه مش من جوجل هنا.
     */
    @Test
    fun playServicesProblemsAreNotTemporaryAndSayWhatToDo() {
        val disabled = DriveFailure.playServicesText(3)
        assertTrue(disabled, disabled.contains("متقفلة"))
        assertFalse("retrying cannot fix this: $disabled", disabled.contains("جرّب تاني بعد شوية"))
        assertTrue("it is a configuration problem, not a hiccup", DriveFailure.isConfigProblem(DriveFailure.PLAY_SERVICES))
        assertTrue(DriveFailure.explain(DriveFailure.PLAY_SERVICES, disabled).contains("متقفلة"))

        // من غير رسالة محددة، الدكتور مايشوفش «كود 101» — رقم مالوش معنى عنده.
        val generic = DriveFailure.explain(DriveFailure.PLAY_SERVICES)
        assertTrue(generic, generic.length > 20)
        assertFalse(generic, generic.contains("101"))

        val line = DriveFailure.diary(DriveFailure.PLAY_SERVICES)
        assertFalse("diary must stay digit-free: $line", Regex("[0-9]").containsMatchIn(line))
    }
}

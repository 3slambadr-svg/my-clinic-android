package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.doubleClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.patients.PatientFileScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * الضغطة المزدوجة على «حفظ» في حوارات **ملف المريض**.
 *
 * الحوارين دول هما اللي ماكانش عليهم أي حارس: `AddPaymentDialog` و`AddDiscountDialog`
 * كانوا بيولّدوا المعرّف جوه الضغطة نفسها، فدوسة مزدوجة كانت بتسجّل دفعتين (أو خصمين)
 * على حساب المريض. الاختبارات الستة بتاعة الضغط السريع مابتلمسش الحوارين دول خالص —
 * دول على شاشة المدفوعات و«خلص وحساب».
 *
 * القياس من برّه الشاشة: دوسة حقيقية مزدوجة على الزرار، والحكم على المستودع نفسه
 * (نفس اللي `PermissionMatrixTest` بيعمله)، مش على عدّاد على الشاشة ممكن يتوه.
 */
@RunWith(AndroidJUnit4::class)
class PatientFileTapTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState {
        val s = AppState(demo = true)
        s.identity = IdentityState.Ready(
            uid = "u-doctor",
            email = "doctor@clinic.test",
            role = Role.ADMIN,
            perms = emptyMap()
        )
        return s
    }

    @Test
    fun doubleTapOnPatientFilePaymentSavesOnePayment() {
        val s = doctor()
        val before = s.repo.paymentsOf("p1").size
        rule.setContent { MaterialTheme { PatientFileScreen(s, "p1") } }

        rule.onNodeWithText("+ دفعة").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("50")
        rule.waitForIdle()
        rule.onNodeWithText("حفظ").performTouchInput { doubleClick() }
        rule.waitForIdle()

        assertEquals(
            "دوستين على «حفظ» في حوار دفعة ملف المريض سجلوا ${s.repo.paymentsOf("p1").size - before} " +
                "دفعة بدل واحدة — فلوس اتكتبت مرتين.",
            1,
            s.repo.paymentsOf("p1").size - before
        )
    }

    @Test
    fun doubleTapOnPatientFileVisitSavesOneVisit() {
        val s = doctor()
        val before = s.repo.visitsOf("p1").size
        rule.setContent { MaterialTheme { PatientFileScreen(s, "p1") } }

        rule.onNodeWithText("+ زيارة / خدمة").performScrollTo().performClick()
        rule.waitForIdle()
        // أول خدمة في قايمة الأسعار — الضغط عليها بيختارها.
        rule.onAllNodes(hasText("كشف", substring = true) and hasClickAction()).onFirst().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("حفظ").performTouchInput { doubleClick() }
        rule.waitForIdle()

        assertEquals(
            "دوستين على «حفظ» في حوار الزيارة سجلوا ${s.repo.visitsOf("p1").size - before} زيارة " +
                "بدل واحدة — الزيارة بتتحسب على المريض، فاللي عليه بيتضاعف.",
            1,
            s.repo.visitsOf("p1").size - before
        )
    }

    @Test
    fun doubleTapOnPatientFileDiscountSavesOneDiscount() {
        val s = doctor()
        val before = s.repo.discountsOf("p1").size
        rule.setContent { MaterialTheme { PatientFileScreen(s, "p1") } }

        rule.onNodeWithText("+ خصم").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("25")
        rule.waitForIdle()
        rule.onNodeWithText("حفظ").performTouchInput { doubleClick() }
        rule.waitForIdle()

        assertEquals(
            "دوستين على «حفظ» في حوار الخصم سجلوا ${s.repo.discountsOf("p1").size - before} " +
                "خصم بدل واحد — رصيد المريض اتغيّر مرتين.",
            1,
            s.repo.discountsOf("p1").size - before
        )
    }
}

package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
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
 * الضغطة المزدوجة على «حفظ» في إنشاء سجل — الأماكن اللي مالهاش تست لحد دلوقتي.
 *
 * `PatientFileTapTest` بيغطي زيارة/دفعة/خصم في ملف المريض، و`RapidInputTest` بيغطي
 * الحجز والدفعة و«خلص». اللي كان ناقص هو **المتابعة**: `AddFollowUpDialog` كان
 * بيولّد `newId("fu")` جوه الضغطة نفسها، فدوسة مزدوجة كانت بتسجّل متابعتين بمعرّفين
 * مختلفين — وده اللي بيخلي الطابور كمان يشيل الاتنين ويكتبهم لما النت يرجع.
 *
 * الحكم على المستودع نفسه، مش على عدّاد على الشاشة.
 */
@RunWith(AndroidJUnit4::class)
class CreationTapTest {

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

    private fun followUpsOf(s: AppState, patientId: String): Int =
        s.repo.followUps().count { it.patientId == patientId }

    @Test
    fun doubleTapOnPatientFileFollowUpSavesOneFollowUp() {
        val s = doctor()
        val before = followUpsOf(s, "p1")
        rule.setContent { MaterialTheme { PatientFileScreen(s, "p1") } }

        rule.onNodeWithText("+ متابعة").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("حفظ").performTouchInput { doubleClick() }
        rule.waitForIdle()

        assertEquals(
            "دوستين على «حفظ» في حوار المتابعة سجّلوا ${followUpsOf(s, "p1") - before} متابعة " +
                "بدل واحدة. كل واحدة بمعرّف مختلف، فالمريض هياخد متابعتين على نفس اليوم — " +
                "ولو الجهاز أوفلاين، الاتنين في الطابور وهيتكتبوا لما النت يرجع.",
            1,
            followUpsOf(s, "p1") - before
        )
    }
}

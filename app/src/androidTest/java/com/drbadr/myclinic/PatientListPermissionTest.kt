package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.PatientsScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * الدليل على أن مفتاح `patients` مش بيتحقق منه، مكتوب كاختبار مش ككلام.
 *
 * الحالتين دول **بيفشلوا** على الكود الحالي وبيعدّوا بعد الإصلاح:
 *   1. مساعد من غير «عرض المرضى» بيفتح تاب المرضى وبيلاقي كل المرضى بأسمائهم وأرقامهم.
 *   2. مساعد عنده «عرض المرضى» ومن غير «الحسابات» بيشوف رصيد كل مريض في نفس الليستة.
 *
 * الحالة التانية بتدّي المفتاح عمدًا: من غيره الشاشة كلها بتترفض بعد الإصلاح،
 * والاختبار هيعدّي من غير ما يقيس حاجة. كده كل حالة بتقيس حاجة واحدة بس.
 */
@RunWith(AndroidJUnit4::class)
class PatientListPermissionTest {

    @get:Rule
    val rule = createComposeRule()

    /** المساعد الحقيقي ناقص مفتاح «عرض المرضى». */
    private fun assistant(extra: Map<String, Boolean> = emptyMap()): AppState {
        val s = AppState(demo = true)
        s.identity = IdentityState.Ready(
            uid = "u-assistant",
            email = "assistant@clinic.test",
            role = Role.ASSISTANT,
            perms = mapOf("book" to true, "checkin" to true, "prescribe" to true) + extra
        )
        return s
    }

    private fun nodesWith(text: String): Int =
        rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    @Test
    fun assistant_without_patients_cannot_browse_the_patient_list() {
        val s = assistant()
        rule.setContent { MaterialTheme { PatientsScreen(s) } }
        rule.waitForIdle()
        assertEquals(
            "من غير «عرض المرضى» الليستة لازم ترفض بالسبب — مش تعرض أحمد محمود",
            0,
            nodesWith("أحمد محمود")
        )
        // الغياب لوحده مش دليل: شاشة فاضية أو مكسورة كمان مافيهاش «أحمد محمود».
        assertTrue("لازم يبان رفض بالسبب", nodesWith("مش مسموح") > 0)
    }

    @Test
    fun assistant_with_patients_but_no_accounts_sees_no_balances_in_the_list() {
        val s = assistant(mapOf("patients" to true))
        rule.setContent { MaterialTheme { PatientsScreen(s) } }
        rule.waitForIdle()
        // الليستة نفسها لازم تكون ظاهرة، وإلا الاختبار بيعدّي على شاشة فاضية.
        assertTrue("الليستة لازم تبان للي عنده «عرض المرضى»", nodesWith("أحمد محمود") > 0)
        assertEquals(
            "رصيد المريض فلوس: ممنوع يظهر للي مش عنده «الحسابات»",
            0,
            nodesWith("ج.م")
        )
    }
}

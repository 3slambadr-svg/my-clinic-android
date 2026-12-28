package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.expenses.ExpensesTab
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * المبالغ على الشاشة لمساعد **من غير صلاحية «الحسابات»**.
 *
 * `PermissionMatrixTest` بيقيس مساعد من غير أي صلاحية فلوس (`accounts` و
 * `expenses` و`money_view` كلهم false)، والمساعد الحقيقي اللي عنده `accounts`
 * و`expenses` مع بعض. الحالة اللي بينهم — مساعد الدكتور فعّله **«المصروفات» بس**
 * ومادّاهوش «الحسابات» — مش مقيسة في أي تست، وهي اللي بتسرّب.
 *
 * شاشة المصروفات بتتقفل على `can("expenses")` بس، وبعدها بترسم إجمالي الشهر
 * وكل نوع وإجماليه ونسبته ومبلغ كل مصروف — من غير أي سؤال عن
 * `canSeeMoney()`. يعني المساعد ده بيشوف فلوس الدكتور.
 *
 * التست ده بيفشل على الشجرة الحالية، وده المقصود منه.
 */
@RunWith(AndroidJUnit4::class)
class MoneyLeakScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun assistant(perms: Map<String, Boolean>): AppState {
        val s = AppState(demo = true)
        s.identity = IdentityState.Ready(
            uid = "u-assistant",
            email = "assistant@clinic.test",
            role = Role.ASSISTANT,
            perms = perms
        )
        return s
    }

    /** كل نص فيه «ج.م» على الشاشة. صفر = مفيش رقم فلوس ظاهر. */
    private fun moneyOnScreen(): Int =
        rule.onAllNodesWithText("ج.م", substring = true).fetchSemanticsNodes().size

    @Test
    fun expenses_without_accounts_show_no_amounts() {
        rule.setContent { MaterialTheme { ExpensesTab(assistant(mapOf("expenses" to true))) } }
        rule.waitForIdle()
        assertEquals(
            "مساعد عنده «المصروفات» بس مابيشوفش مبالغ — «الحسابات» هي اللي بتفتح الفلوس",
            0,
            moneyOnScreen()
        )
    }
}

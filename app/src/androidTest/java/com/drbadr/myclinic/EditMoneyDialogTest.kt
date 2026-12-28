package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.patients.EditMoneyDialog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * «تعديل الفلوس» زي صفحة الويب: شاشة كاملة فيها الزيارات والخصومات والمدفوعات،
 * ومبلغ قابل للتعديل جنب كل سطر، والحفظ بيطبّق كل اللي في الشاشة مرة واحدة.
 *
 * العيب اللي لقاه الدكتور: الحوار كان بيفتح على آخر زيارة بس — مريض عنده ٣٠٠ ج.م
 * في الهيدر وآخر زيارة بصفر كان الحوار بيقوله «0 ج.م»، ومفيش رصيد ولا مدفوع ولا
 * كشف حساب. وطلب بالحرف: «انا عاوزه زي صفحة الويب في الشكل».
 */
@RunWith(AndroidJUnit4::class)
class EditMoneyDialogTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState = AppState(demo = true)

    private fun show(s: AppState, done: (String) -> Unit = {}, closed: () -> Unit = {}) {
        rule.setContent {
            MaterialTheme {
                EditMoneyDialog(
                    repo = s.repo,
                    patient = s.repo.patients().first { it.id == "p1" },
                    onDone = done,
                    onClose = closed
                )
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun theScreenShowsTheAccountWithEveryVisitAndItsAmount() {
        val s = doctor()
        show(s)

        // سطر الشرح زي الصفحة، والرصيد جواه.
        rule.onNodeWithText("الرصيد دلوقتي", substring = true).assertExists()
        // الزيارات كلها، مش آخر زيارة بس، وكل واحدة بمبلغها.
        rule.onNodeWithText("الزيارات (1)").assertExists()
        rule.onNodeWithTag("money_visit_v1").assertTextContains("400")
        // الخصومات والمدفوعات موجودين كأقسام.
        rule.onNodeWithText("الخصومات (0)").assertExists()
        rule.onNodeWithText("المدفوعات (0)").assertExists()
        // وسطر الجُمَل.
        rule.onNodeWithText("الخدمات", substring = true).assertExists()
    }

    @Test
    fun changingAVisitAmountAndSavingWritesIt() {
        val s = doctor()
        var said = ""
        var closed = false
        show(s, done = { said = it }, closed = { closed = true })

        rule.onNodeWithTag("money_visit_v1").performTextReplacement("500")
        rule.waitForIdle()
        rule.onNodeWithTag("money_save").performClick()
        rule.waitForIdle()

        assertTrue("الحفظ مارجعش إيصال: «$said»", said.isNotBlank())
        assertTrue("الشاشة ماقفلتش بعد الحفظ", closed)
        val v = s.repo.visitsOf("p1").first { it.id == "v1" }
        assertEquals("مبلغ الزيارة ماتحفظش", 500.0, (v.priceOverride ?: v.total), 0.001)
    }

    @Test
    fun aNewDiscountIsSavedWithTheRestOfTheScreen() {
        val s = doctor()
        show(s)

        rule.onNodeWithTag("money_new_discount").performTextReplacement("150")
        rule.waitForIdle()
        rule.onNodeWithTag("money_save").performClick()
        rule.waitForIdle()

        val discounts = s.repo.discountsOf("p1")
        assertEquals("الخصم الجديد ماتحفظش", 1, discounts.size)
        assertEquals("مبلغ الخصم غلط", 150.0, discounts.first().amount, 0.001)
    }
}

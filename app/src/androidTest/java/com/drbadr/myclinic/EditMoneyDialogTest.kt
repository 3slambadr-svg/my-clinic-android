package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.patients.EditMoneyDialog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

/**
 * «تعديل الفلوس»: الحساب كله بيتعرض، والتعديل على الزيارة اللي هو شايفها.
 *
 * العيب اللي لقاه الدكتور: الحوار كان بيفتح على آخر زيارة وبس — مريض عنده ٣٠٠ ج.م
 * في الهيدر وآخر زيارة بصفر كان الحوار بيقوله «0 ج.م» ومفيش رصيد ولا مدفوع ولا كشف
 * حساب. وكان بيكتب خصم على زيارة من غير بنود، `reprice` بيرجّعه صفر، ومفيش رسالة.
 */
@RunWith(AndroidJUnit4::class)
class EditMoneyDialogTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState = AppState(demo = true)

    @Test
    fun theDialogShowsThePatientsAccountAndHisVisits() {
        val s = doctor()
        var closed = false
        rule.setContent {
            MaterialTheme {
                EditMoneyDialog(
                    repo = s.repo,
                    patient = s.repo.patients().first { it.id == "p1" },
                    onDone = {},
                    onClose = { closed = true }
                )
            }
        }
        rule.waitForIdle()

        // الحساب ظاهر: عليه / اتحسب / اتدفع / خصومات — مش حقلين وخلاص.
        rule.onNodeWithText("عليه:", substring = true).assertExists()
        rule.onNodeWithText("اتحسب:", substring = true).assertExists()
        rule.onNodeWithText("اتدفع:", substring = true).assertExists()
        rule.onNodeWithText("خصومات:", substring = true).assertExists()
        // وزياراته بتتاختار، مش «آخر زيارة» بس.
        rule.onNodeWithTag("money_visit_v1").assertExists()
        // والسعر بيوصل من الزيارة نفسها، مش صفر من أول رسم.
        rule.onNodeWithTag("money_price").assertTextContains("400 ج.م")
        assertEquals("الحوار ماقفلش لوحده", false, closed)
    }

    @Test
    fun aDiscountOnAVisitWithoutItemsIsRefusedOutLoud() {
        val s = doctor()
        // زيارة جديدة من غير بنود — زي «الاسلام» اللي الدكتور فتح عليه.
        s.repo.addVisit(Visit("v-empty", "p1", Instant.now(), emptyList()))
        val before = s.repo.visitsOf("p1").first { it.id == "v-empty" }.let { it.priceOverride ?: it.total }
        var said = ""
        rule.setContent {
            MaterialTheme {
                EditMoneyDialog(
                    repo = s.repo,
                    patient = s.repo.patients().first { it.id == "p1" },
                    onDone = { said = it },
                    onClose = {}
                )
            }
        }
        rule.waitForIdle()

        rule.onNodeWithTag("money_discount").performTextReplacement("50")
        rule.waitForIdle()
        rule.onNodeWithText("حفظ").performClick()
        rule.waitForIdle()

        assertTrue("مفيش كلمة تقول إن الخصم مش هيتطبق: «$said»", said.contains("من غير بنود"))
        val after = s.repo.visitsOf("p1").first { it.id == "v-empty" }.let { it.priceOverride ?: it.total }
        assertEquals("الزيارة اتغيّرت والخصم كان المفروض يترفض", before, after, 0.001)
    }

    @Test
    fun aDiscountOnAVisitWithItemsIsSaved() {
        val s = doctor()
        var said = ""
        var closed = false
        rule.setContent {
            MaterialTheme {
                EditMoneyDialog(
                    repo = s.repo,
                    patient = s.repo.patients().first { it.id == "p1" },
                    onDone = { said = it },
                    onClose = { closed = true }
                )
            }
        }
        rule.waitForIdle()

        rule.onNodeWithTag("money_visit_v1").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("money_discount").performTextReplacement("50")
        rule.waitForIdle()
        rule.onNodeWithText("حفظ").performClick()
        rule.waitForIdle()

        assertTrue("الحفظ مارجعش إيصال نجاح: «$said»", said.contains("الفلوس"))
        assertTrue("الحوار ماقفلش بعد الحفظ", closed)
        val v = s.repo.visitsOf("p1").first { it.id == "v1" }
        assertEquals("الخصم ماتحفظش على الزيارة", 50.0, v.discount, 0.001)
    }
}

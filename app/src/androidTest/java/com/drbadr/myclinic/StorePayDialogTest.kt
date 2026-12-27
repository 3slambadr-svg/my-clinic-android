package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Store
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.StoreDoc
import com.drbadr.myclinic.ui.StorePayDialog
import com.drbadr.myclinic.ui.SuppliesLocal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * حوار دفع الاستور: الرقم اللي على الشاشة لازم يبقى هو الرقم اللي في المستودع.
 *
 * الحوار بيحسب `paid`/`left` فوق، والـ`text` slot بيرسمهم. يعني الرقم اللي الدكتور
 * شايفه مش بيتغيّر لما المستودع يتغيّر — بيتغيّر بس لما حاجة تانية في نفس
 * الـcomposable تعمل recomposition. الاختبار بيقيس الحالتين اللي بيبان فيهم الفرق:
 *
 * ١) يقفل الحوار ويفتحه تاني بعد ما دفع ٣٠٠ — إعادة التركيب بتقرا المستودع من
 *    جديد، فالمفروض الأرقام تبقى صح.
 * ٢) يمسح الدفعة من جوّه الحوار وهو مفتوح — مفيش أي state بيتغيّر في المسار ده،
 *    فلو الأرقام فضلت زي ما هي، دي «قراية قديمة» في نفس الملف اللي طلّع عيب
 *    الحوار القديم.
 *
 * الأرقام بتتقارن بـ`Fmt.money` نفسه، مش بنص مكتوب هنا. والمقارنة **كاملة** مش
 * جزئية: «دفعت: 30» مش هتعدّي على «دفعت: 300».
 */
@RunWith(AndroidJUnit4::class)
class StorePayDialogTest {

    @get:Rule
    val rule = createComposeRule()

    private val storeId = "st-test-1"
    private val opening = 1000.0
    private val paidAmount = 300.0

    private fun stateWithStore(): AppState = AppState(demo = true).apply {
        repo.addStore(Store(storeId, "استور النور", "01000000000", opening))
    }

    /** مطابقة كاملة — عشان «دفعت: 30» ماعدّيش على «دفعت: 300». */
    private fun shownExactly(text: String): Boolean =
        rule.onAllNodesWithText(text, substring = false).fetchSemanticsNodes().isNotEmpty()

    private fun labelsOnScreen(): String =
        "«دفعت:» x" + rule.onAllNodesWithText("دفعت:", substring = true).fetchSemanticsNodes().size +
            " · «يتبقى:» x" + rule.onAllNodesWithText("يتبقى:", substring = true).fetchSemanticsNodes().size

    private fun pay(local: SuppliesLocal) {
        rule.waitForIdle()
        val fields = rule.onAllNodes(hasSetTextAction())
        fields[0].performClick()
        fields[0].performTextInput(paidAmount.toInt().toString())
        rule.waitForIdle()
        rule.onNodeWithText("سجّل دفعة").performClick()
        rule.waitForIdle()
    }

    @Test
    fun theNumbersAreRightAfterClosingAndReopeningTheDialog() {
        val s = stateWithStore()
        val local = SuppliesLocal(s.repo)
        val store = StoreDoc(storeId, "استور النور", "01000000000", opening)
        var open by mutableStateOf(true)
        rule.setContent {
            MaterialTheme {
                if (open) StorePayDialog(local, store, true, canPay = true, canDelete = true, onClose = { open = false })
            }
        }
        rule.waitForIdle()

        assertTrue(
            "قبل الدفع «دفعت: " + Fmt.money(0.0) + "» مش على الشاشة (" + labelsOnScreen() + ")",
            shownExactly("دفعت: " + Fmt.money(0.0))
        )
        assertTrue(
            "قبل الدفع «يتبقى: " + Fmt.money(opening) + "» مش على الشاشة (" + labelsOnScreen() + ")",
            shownExactly("يتبقى: " + Fmt.money(opening))
        )

        pay(local)
        assertTrue(
            "الدفعة ماتسجلتش — مفيش سطر النجاح (" + labelsOnScreen() + ")",
            rule.onAllNodesWithText("الدفعة اتسجلت في المصروفات", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        )

        // قفل، وافتح تاني.
        rule.onNodeWithText("إغلاق").performClick()
        rule.waitForIdle()
        open = true
        rule.waitForIdle()

        assertTrue(
            "بعد ما دفع " + paidAmount.toInt() + " وقفل وفتح، «دفعت: " + Fmt.money(paidAmount) +
                "» مش على الشاشة (" + labelsOnScreen() + ")",
            shownExactly("دفعت: " + Fmt.money(paidAmount))
        )
        assertTrue(
            "و«يتبقى: " + Fmt.money(opening - paidAmount) + "» مش على الشاشة (" + labelsOnScreen() + ")",
            shownExactly("يتبقى: " + Fmt.money(opening - paidAmount))
        )
    }

    /**
     * الحوار بيفضل مفتوح بعد الحفظ عشان يسجّل أكتر من دفعة. الدفعة التانية لازم تتكتب
     * **وتظهر**: قبل الإصلاح الحارس كان بيفضل مقفول بعد أول حفظ، فالدوسة التانية كانت
     * بتتبلع في صمت وسطر «الدفعة اتسجلت» بتاع الأولى بيفضل على الشاشة — الرقم التاني يضيع.
     */
    @Test
    fun aSecondPaymentInTheSameOpenDialogIsRecordedToo() {
        val s = stateWithStore()
        val local = SuppliesLocal(s.repo)
        val store = StoreDoc(storeId, "استور النور", "01000000000", opening)
        rule.setContent {
            MaterialTheme { StorePayDialog(local, store, true, canPay = true, canDelete = true, onClose = { }) }
        }
        rule.waitForIdle()
        pay(local)
        assertTrue(
            "أول دفعة ماتسجلتش (" + labelsOnScreen() + ")",
            shownExactly("دفعت: " + Fmt.money(paidAmount))
        )
        pay(local)
        assertTrue(
            "تاني دفعة في نفس الحوار ماتسجلتش: «دفعت: " + Fmt.money(paidAmount * 2) +
                "» مش على الشاشة (" + labelsOnScreen() + ")",
            shownExactly("دفعت: " + Fmt.money(paidAmount * 2))
        )
        assertEquals(
            "المستودع فيه " + local.paysOf(storeId).size + " دفعة بدل ٢ — الدفعة التانية اتبلعت",
            2, local.paysOf(storeId).size
        )
    }

    /**
     * الصلاحية بتحكم اللي **بيتكتب**، مش اللي بيظهر بس. قبل كده: أي حد عنده
     * «المصروفات» كان بيلاقي خانة مبلغ وزرار دفع وعلامة مسح، والثلاثة شغالين.
     * الدكتور بيفعّل «الحسابات» لكل مساعد لوحده، ومن غيرها مايُكتبش فلوس.
     */
    @Test
    fun withoutTheAccountsPermissionTheDialogCannotTakeMoney() {
        val s = stateWithStore()
        val local = SuppliesLocal(s.repo)
        val store = StoreDoc(storeId, "استور النور", "01000000000", opening)
        // دفعة موجودة أصلن، عشان غياب علامة المسح يبقى قياس مش فراغ.
        s.repo.addStorePay(storeId, 150.0, "2026-12-27", "قفازات")
        rule.setContent {
            MaterialTheme {
                StorePayDialog(
                    local, store, false,
                    canPay = false, canDelete = false, onClose = { }
                )
            }
        }
        rule.waitForIdle()
        assertTrue(
            "الرسالة اللي بتقول إن الصلاحية ناقصة مش على الشاشة",
            rule.onAllNodesWithText("تسجيل الدفعات محتاج صلاحية الحسابات", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        )
        assertEquals(
            "زرار «سجّل دفعة» لسه على الشاشة من غير صلاحية",
            0, rule.onAllNodesWithText("سجّل دفعة").fetchSemanticsNodes().size
        )
        assertEquals(
            "خانة المبلغ لسه على الشاشة من غير صلاحية",
            0, rule.onAllNodesWithText("مبلغ الدفعة").fetchSemanticsNodes().size
        )
        assertEquals(
            "علامة مسح الدفعة لسه على الشاشة من غير صلاحية حذف — والدفعة موجودة",
            0, rule.onAllNodesWithContentDescription("مسح الدفعة").fetchSemanticsNodes().size
        )
    }

    @Test
    fun deletingAPaymentWhileTheDialogIsOpenMovesTheNumbers() {
        val s = stateWithStore()
        val local = SuppliesLocal(s.repo)
        val store = StoreDoc(storeId, "استور النور", "01000000000", opening)
        rule.setContent {
            MaterialTheme {
                StorePayDialog(local, store, true, canPay = true, canDelete = true, onClose = { })
            }
        }
        rule.waitForIdle()
        pay(local)
        assertTrue(
            "الدفعة ماتسجلتش (" + labelsOnScreen() + ")",
            shownExactly("دفعت: " + Fmt.money(paidAmount))
        )

        // امسح الدفعة من جوّه الحوار، وهو مفتوح. المسح بيعدّي على تأكيد،
        // والدوسة الأولى على الأيقونة مش مسح.
        rule.onNodeWithContentDescription("مسح الدفعة").performClick()
        rule.waitForIdle()
        assertTrue(
            "المسح حصل من غير تأكيد: «دفعت: " + Fmt.money(paidAmount) + "» اختفت بعد دوسة واحدة",
            shownExactly("دفعت: " + Fmt.money(paidAmount))
        )
        rule.onNodeWithText("امسح").performClick()
        rule.waitForIdle()

        assertTrue(
            "بعد مسح الدفعة والحوار مفتوح، «دفعت:» لسه " + Fmt.money(paidAmount) +
                " — قراية قديمة فوق الـdialog (" + labelsOnScreen() + ")",
            shownExactly("دفعت: " + Fmt.money(0.0))
        )
        assertTrue(
            "و«يتبقى: " + Fmt.money(opening) + "» مرجعش على الشاشة (" + labelsOnScreen() + ")",
            shownExactly("يتبقى: " + Fmt.money(opening))
        )
    }
}

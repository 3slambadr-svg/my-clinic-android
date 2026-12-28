package com.drbadr.myclinic.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.ui.prescriptions.RxDrugRow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * سطر الدوا في الروشتة: الاسم الإنجليزي على الشمال، **والجرعة العربي بتتقري من اليمين**.
 *
 * الصف كله متفرض LTR عشان الاسم يفضل على الشمال زي الورقة المطبوعة. الجرعة العربي
 * جواه كانت بتاخد اتجاه الصف — قاعدة LTR — واللي بيبان معاها هو أول ما الجرعة تبدأ
 * برقم، وده الشكل الغالب: «1 قرص كل 8 ساعات». الرقم بيتقذف على أقصى الشمال (آخر
 * السطر) والقارئ بيقراها «ساعات 8 كل قرص 1».
 *
 * جملة عربي كلها عربي بتترسم زي ما هي في الحالتين (قِسها بـ`java.text.Bidi` وهتلاقيها
 * متطابقة) — فاختبار بجرعة من غير رقم في أولها **مابيقيسش العطل**. الجرعة هنا بتبدأ
 * برقم بالقصد.
 *
 * الفحص بيقرا الرسم نفسه مش النص: `TextLayoutResult.getBoundingBox`. في العربي أول
 * حرف منطقي بيتقعد على اليمين، فـ`x` بتاعه لازم يبقى أكبر من `x` بتاع آخر حرف.
 */
@RunWith(AndroidJUnit4::class)
class RxDoseDirectionTest {

    @get:Rule
    val rule = createComposeRule()

    private val drugName = "Augmentin 1g"

    /** جرعة واقعية: بتبدأ برقم وفيها رقم تاني في النص. */
    private val dose = "1 قرص كل 8 ساعات"

    private fun nodeWith(text: String): SemanticsNode? =
        rule.onAllNodesWithText(text, substring = false).fetchSemanticsNodes().firstOrNull()

    private fun layoutOf(n: SemanticsNode): TextLayoutResult? = runCatching {
        val action = n.config.getOrNull(SemanticsActions.GetTextLayoutResult) ?: return null
        val out = mutableListOf<TextLayoutResult>()
        action.action?.invoke(out)
        out.firstOrNull()
    }.getOrNull()

    @Test
    fun theArabicDoseReadsRightToLeftInsideThePaperRow() {
        // صندوق أوسع من الشاشة عشان الجرعة تفضل سطر واحد والقياس يبقى على سطر واحد.
        rule.setContent {
            MaterialTheme {
                Box(Modifier.width(400.dp)) {
                    RxDrugRow(number = 1, name = drugName, dose = dose)
                }
            }
        }
        rule.waitForIdle()

        val doseNode = nodeWith(dose)
        if (doseNode == null) {
            assertTrue("«$dose» مش على الشاشة أصلاً", false)
            return
        }
        val nameNode = nodeWith("1. $drugName")
        if (nameNode == null) {
            assertTrue("اسم الدوا «1. $drugName» مش على الشاشة", false)
            return
        }
        val l = layoutOf(doseNode)
        if (l == null) {
            assertTrue("الجرعة مفيش لها text layout — مش مقيسة", false)
            return
        }
        assertTrue("الجرعة اتكسرت على ${l.lineCount} سطر — القياس محتاج سطر واحد", l.lineCount == 1)

        val firstCharX = l.getBoundingBox(0).left
        val lastCharX = l.getBoundingBox(dose.length - 1).left
        assertTrue(
            "الجرعة بتتقري مقلوبة: أول حرف (الرقم «1») عند x=$firstCharX وآخر حرف عند " +
                "x=$lastCharX — في العربي أول حرف لازم يبقى على اليمين (x أكبر)",
            firstCharX > lastCharX
        )

        // والصف نفسه لسه زي الورقة: الاسم على الشمال والجرعة على اليمين — الإصلاح
        // مش المفروض يقلب ترتيب العمودين.
        assertTrue(
            "ترتيب الصف اتقلب: الاسم بينتهي عند ${nameNode.boundsInRoot.right} " +
                "والجرعة بتبدأ عند ${doseNode.boundsInRoot.left}",
            nameNode.boundsInRoot.right <= doseNode.boundsInRoot.left + 1f
        )
    }
}

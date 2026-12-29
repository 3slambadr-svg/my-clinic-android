package com.drbadr.myclinic.states

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «تعديل الفلوس»: الحفظ لازم يحفظ فعلًا — السعر، والخصم، والإيصال اللي بيرجع.
 *
 * ده اللي بيقوله الفرع دلوقتي إنه مكسور: الخصم مابيتحفظش، والحفظ بيرجّع إيصال فاضي.
 * الاختبار بيقيس التلاتة من الشاشة: بيدوس «حفظ» (`money_save`) وبعدها بيقرا الحوار
 * تاني — لو الرقم اللي كتبه مش هناك، الحفظ ماحصلش، ولو النص اللي رجع فاضي، الدكتور
 * اتحفظ له وهو مش عارف حصل إيه.
 *
 * الرسالة في الفشل فيها الأرقام اللي اتكتبت، والـbounds بتاع الزرار اللي اتضغط،
 * واللي على الشاشة — عشان يبان ده تطبيق ولا هارنس من غير جولة تانية.
 */
class EditMoneySaveTest : StatesBase() {

    private fun anyTagStartingWith(prefix: String) = SemanticsMatcher("tag يبدأ بـ$prefix") { n ->
        n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(prefix) == true
    }

    private fun textsOfTagPrefix(prefix: String): List<String> = runCatching {
        rule.onAllNodes(anyTagStartingWith(prefix)).fetchSemanticsNodes().mapNotNull { n ->
            n.config.getOrNull(SemanticsProperties.EditableText)?.text
                ?: n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ")
        }
    }.getOrDefault(emptyList())

    private fun openMoneyEditor() {
        openHome()
        val beforeTab = signature()
        tapTab("المرضى")
        awaitScreenChanged("تاب «المرضى»", beforeTab)
        val beforeFile = signature()
        rule.onAllNodesWithText("أحمد محمود").onFirst().performScrollTo().performClick()
        awaitScreenChanged("ملف المريض «أحمد محمود»", beforeFile)
        rule.onAllNodesWithText("تعديل الفلوس").onFirst().performScrollTo().performClick()
        val opened = awaitCondition(15_000) { exists(hasTestTag("money_save")) }
        assertTrue(
            "حوار «تعديل الفلوس» مافتحش (مفيش `money_save`) — مفيش حاجة تتقاس. " +
                "اللي على الشاشة: " + texts().take(30),
            opened
        )
    }

    @Test
    fun savingANewVisitPriceActuallyChangesIt() {
        openMoneyEditor()
        val visits = textsOfTagPrefix("money_visit_")
        assertTrue(
            "مفيش خانة زيارة في الحوار (tag يبدأ بـ`money_visit_`) — اللي على الشاشة: " +
                texts().take(30),
            visits.isNotEmpty()
        )
        val before = visits.first()
        val field = rule.onAllNodes(anyTagStartingWith("money_visit_")).onFirst()
        val fieldBounds = runCatching { field.fetchSemanticsNode().boundsInRoot.toString() }.getOrDefault("?")
        field.performTextReplacement("321")
        rule.waitForIdle()

        val save = rule.onAllNodes(hasTestTag("money_save")).onFirst()
        // **`performScrollTo` مش تزيين**: في التشغيل اللي فات زرار «حفظ» كان مقاسه
        // `Rect(0,0,0,0)` — العقدة في الشجرة وبرّه الشاشة تحت الطية، فالدوسة راحت
        // على (0,0) والحوار ماقفلش. الدكتور بيسحب لحد الزرار؛ الاختبار بيسحب كمان.
        runCatching { save.performScrollTo() }
        rule.waitForIdle()
        val saveBounds = runCatching { save.fetchSemanticsNode().boundsInRoot.toString() }.getOrDefault("?")
        save.performClick()
        rule.waitForIdle()

        // الحوار بيقفل بعد الحفظ الصح. لو فضل مفتوح، الحفظ مالقاش اللي يحفظه.
        val closed = awaitCondition(15_000) { !exists(hasTestTag("money_save")) }
        val after = if (closed) {
            openMoneyEditor()
            textsOfTagPrefix("money_visit_").firstOrNull()
        } else null
        shot("edit-money-save-price")
        assertTrue(
            "الحفظ ماقفلش الحوار (الزرار في $saveBounds، الخانة كانت في $fieldBounds). " +
                "قبل: «$before»، اللي على الشاشة: " + texts().take(30),
            closed
        )
        assertTrue(
            "السعر ماتغيّرش بعد الحفظ: كتبت 321 والقيمة بعد إعادة الفتح «$after» (كانت «$before»). " +
                "اللي على الشاشة: " + texts().take(30),
            after != null && after.replace(",", "").contains("321")
        )
    }

    @Test
    fun savingANewDiscountActuallyRecordsIt() {
        openMoneyEditor()
        val before = textsOfTagPrefix("money_discount_")
        val newDiscount = rule.onAllNodes(hasTestTag("money_new_discount")).onFirst()
        newDiscount.performScrollTo().performTextReplacement("50")
        rule.waitForIdle()
        val saveNode = rule.onAllNodes(hasTestTag("money_save")).onFirst()
        runCatching { saveNode.performScrollTo() }
        rule.waitForIdle()
        val saveBounds = runCatching { saveNode.fetchSemanticsNode().boundsInRoot.toString() }.getOrDefault("?")
        saveNode.performClick()
        rule.waitForIdle()

        val closed = awaitCondition(15_000) { !exists(hasTestTag("money_save")) }
        val after = if (closed) {
            openMoneyEditor()
            textsOfTagPrefix("money_discount_")
        } else emptyList()
        shot("edit-money-save-discount")
        assertTrue(
            "الحفظ ماقفلش الحوار (الزرار في $saveBounds) — اللي على الشاشة: " + texts().take(30),
            closed
        )
        assertTrue(
            "خصم 50 ماتسجّلش: خانات الخصم قبل=$before وبعد إعادة الفتح=$after. " +
                "اللي على الشاشة: " + texts().take(30),
            after.size > before.size
        )
    }

    @Test
    fun savingShowsAReceiptThatIsNotEmpty() {
        openMoneyEditor()
        rule.onAllNodes(anyTagStartingWith("money_visit_")).onFirst().performTextReplacement("123")
        rule.waitForIdle()
        val saveNode = rule.onAllNodes(hasTestTag("money_save")).onFirst()
        runCatching { saveNode.performScrollTo() }
        rule.waitForIdle()
        saveNode.performClick()
        rule.waitForIdle()
        val closed = awaitCondition(15_000) { !exists(hasTestTag("money_save")) }
        // الإيصال بيظهر كسطر/توست على الشاشة اللي ورا الحوار.
        // **مش «الفلوس» لوحدها**: زرار «تعديل الفلوس» على الشاشة فيه الكلمة دي،
        // فالمطابقة القديمة كانت بتعدّي من غير أي إيصال. الإيصال بيبدأ بـ«الفلوس:».
        val notice = texts().firstOrNull {
            it.startsWith("الفلوس:") || it.contains("اتحفظ") || it.contains("اتعدل") ||
                it.contains("اتسجل") || it.contains("ماحفظتش")
        }
        shot("edit-money-receipt")
        assertTrue(
            "بعد «حفظ» مفيش أي إيصال على الشاشة (مفيش سطر بيبدأ بـ«الفلوس:» ولا فيه «اتحفظ»/«اتعدل»/«اتسجل»). " +
                "قفل الحوار=$closed. اللي على الشاشة: " + texts().take(30),
            notice != null
        )
        assertTrue(
            "الإيصال فاضي أو مش بيقول حاجة: «$notice»",
            notice != null && notice.length > 6
        )
    }
}

package com.drbadr.myclinic.states

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الدوران في نص الكتابة — في الحوارات **التانية** غير الحجز والدفعة.
 *
 * `InterruptionTest` بيغطي فورم الحجز وحوار الدفعة. الحوارات دي ليها حالة خاصة بها
 * (`remember` جوه الحوار نفسه)، فنجاة الاتنين مش دليل على نجاة الباقي. اللي بيتقاس:
 * الحوار يفضل مفتوح، واللي اتكتب يفضل مكانه.
 *
 * الحكم بعد ما الدوران نفسه يخلص (`rotateTo` بترجع بعد الاتجاه والمقاس والشجرة)، ولو
 * الدوران ماحصلش الاختبار بيرمي «عيب في اللانة» مش «عيب في التطبيق».
 */
class RotationInDialogsTest : StatesBase() {

    @Test
    fun rotationKeepsTheNewPatientDialogAndItsName() {
        openHome()
        val tile = rule.onAllNodes(hasText("مريض جديد") and hasClickAction()).onLast()
        tile.performClick()
        awaitCondition(15_000) { exists(hasTestTag("new_patient_name")) }
        assertTrue(
            "حوار «مريض جديد» مافتحش — مفيش حاجة تتقاس. اللي على الشاشة: " + texts().take(25),
            exists(hasTestTag("new_patient_name"))
        )
        rule.onAllNodes(hasTestTag("new_patient_name")).onFirst().performTextInput("سلمى")
        rule.waitForIdle()

        var openLandscape = false
        var textLandscape: String? = null
        try {
            rotateTo(landscape = true)
            openLandscape = exists(hasTestTag("new_patient_name"))
            textLandscape = textOfTag("new_patient_name")
            shot("rotate-patient-landscape")
        } finally {
            restoreRotation()
        }
        val openPortrait = exists(hasTestTag("new_patient_name"))
        val textPortrait = textOfTag("new_patient_name")
        assertTrue(
            "حوار «مريض جديد» قفل مع الدوران: في الأفقي=$openLandscape، وبعد الرجوع=$openPortrait. " +
                "اللي على الشاشة: " + texts().take(25),
            openLandscape && openPortrait
        )
        assertEquals(
            "اسم المريض ضاع مع الدوران: في الأفقي «$textLandscape» وبعد الرجوع «$textPortrait»",
            "سلمى", textPortrait
        )
    }

    @Test
    fun rotationKeepsTheExpenseDialogAndItsAmount() {
        openHome()
        val before = signature()
        openMoreRow("المصروفات")
        awaitScreenChanged("«المصروفات»", before)
        // «آخر واحد» مش «أول واحد»: نفس النص ممكن يكون عنوان كارت وفوقه زرار.
        // **أصغر عقدة، مش آخر واحدة.** الرن ٥٢٤٣٤١٩٤٨٣٧ طبع حدود اللي اتلمس:
        // Rect.fromLTRB(39, 336, 408, 446) — ٣٦٩×١١٠، يعني أب مدمج بيلفّ التاب
        // وحامل نص الزرار، مش الزرار نفسه. الدوس في نص الأب مش دوسة على الزرار،
        // فالحوار مافتحش ٥ رنات على ٣ كوميتات وكان شكلها عيب تطبيق. الزرار الحقيقي
        // أصغر عقدة بنفس النص.
        val candidates = rule.onAllNodes(hasText("+ مصروف جديد") and hasClickAction())
        val found = candidates.fetchSemanticsNodes()
        val idx = found.indices.minByOrNull {
            found[it].boundsInRoot.width * found[it].boundsInRoot.height
        } ?: 0
        val clicked = candidates[idx]
        // **كل المرشحين بحدودهم.** الرن اللي طبع حد واحد ساب السؤال مفتوح: هو ده
        // الزرار ولا حاوية؟ الطباعة كلها بتخلي الجواب في اللوج، مش استنتاج.
        val all = found.mapIndexed { i, n ->
            "$i:${n.boundsInRoot.left.toInt()},${n.boundsInRoot.top.toInt()}→" +
                "${n.boundsInRoot.right.toInt()},${n.boundsInRoot.bottom.toInt()}"
        }.joinToString(" | ")
        val bounds = "المرشحين(${found.size}) = [$all] · دوستا على #$idx"
        clicked.performScrollTo().performClick()
        rule.waitForIdle()
        shot("rotate-expense-clicked")
        // **لمسة ولا إجراء الـ`onClick`؟** الاتنين بيتقاسوا منفصلين، والفرق بينهم هو
        // اللي بيقول مين المسؤول. `performClick` بتحقن لمسة حقيقية في نص العقدة، فلو
        // اللمسة مامرّتش وإجراء الـonClick فتح الحوار، اللي واقع هو التوصيل مش الزرار.
        // ولو الاتنين مافتحوش، يبقى الحوار نفسه هو اللي مش بيترسم.
        val byTouch = awaitCondition(8_000) { exists(hasText("حفظ") and hasClickAction()) }
        var bySemantics = false
        if (!byTouch) {
            runCatching { clicked.performSemanticsAction(SemanticsActions.OnClick) }
            bySemantics = awaitCondition(8_000) { exists(hasText("حفظ") and hasClickAction()) }
            rule.waitForIdle()
            shot("rotate-expense-semantics")
        }
        // **مش «مصروف جديد»**: النص ده على زرار الشاشة نفسها، فالفحص بيه كان بيعدّي
        // والحوار مقفول — والدليل إن الشاشة في الفشل كانت ليستة المصروفات. الحوار
        // بيعرف بحاجة مالهاش وجود في الليستة: زرار «حفظ».
        // **الشرط اللي بيعدّي هو زرار «حفظ» بس.** «إجمالي الشهر» ماينفعش يكون شرط:
        // الحوار طبقة فوق الشاشة، والشاشة اللي تحته بتفضل في الشجرة (اختبار حوار
        // «مريض جديد» اللي عدّى بيقيس بالظبط كده — الليستة تحت الحوار موجودة).
        // الرن ٥٢٤٣٩٥٧٢٧٧٥ فشل وحد واحد من غير ما يقول أي شرط اللي وقع.
        // فبقى الاتنين بيتطبعوا، والحكم على «حفظ».
        val bgGone = texts().none { it.contains("إجمالي الشهر") }
        assertTrue(
            "حوار «مصروف جديد» مافتحش: باللمسة=$byTouch، بإجراء الـonClick=$bySemantics، " +
                "«إجمالي الشهر» اختفى=$bgGone. اللي دوسنا عليه: $bounds. " +
                "اللي على الشاشة: " + texts().take(40),
            byTouch || bySemantics
        )
        shot("rotate-expense-open")
        // مين فتح الحوار: لمسة ولا إجراء الـonClick — في اللوج مش في الرسالة بس.
        println("EXPENSE-OPEN byTouch=$byTouch bySemantics=$bySemantics bgGone=$bgGone")

        // **«المبلغ» بالنص، مش «آخر خانة».** آخر خانة في الحوار هي «ملاحظات»، فالكتابة
        // كانت بتروح هناك والفحص بيدوّر على «75» في «المبلغ» — فشل من الهارنس مش من
        // التطبيق. الخانات بتتقرا من `EditableText` مش من `texts()`: النص اللي الدكتور
        // كتبه مالوش وجود في `Text`، فـ`texts()` مش هتشوفه حتى لو الحوار محتفظ بيه.
        fun fieldsDump(): String = rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes()
            .mapIndexed { i, n ->
                val label = n.config.getOrNull(SemanticsProperties.Text)?.joinToString("/") { it.text } ?: ""
                val value = n.config.getOrNull(SemanticsProperties.EditableText)?.text ?: ""
                "#$i[$label]='$value'"
            }.joinToString(" | ")

        fun editableOf(sub: String): String = rule.onAllNodes(
            hasSetTextAction() and hasText(sub, substring = true)
        ).fetchSemanticsNodes()
            .map { it.config.getOrNull(SemanticsProperties.EditableText)?.text ?: "" }
            .joinToString("|")

        val amountMatcher = hasSetTextAction() and hasText("المبلغ", substring = true)
        val amountFound = rule.onAllNodes(amountMatcher).fetchSemanticsNodes().size
        rule.onAllNodes(amountMatcher).onFirst().performTextInput("75")
        rule.waitForIdle()
        val typed = editableOf("المبلغ")
        println("EXPENSE-FIELDS amountFound=$amountFound afterType=$typed all=" + fieldsDump())

        var openLandscape = false
        var keptLandscape = false
        try {
            rotateTo(landscape = true)
            openLandscape = exists(hasText("حفظ") and hasClickAction())
            keptLandscape = editableOf("المبلغ").contains("75")
            println("EXPENSE-LANDSCAPE kept=$keptLandscape all=" + fieldsDump())
            shot("rotate-expense-landscape")
        } finally {
            restoreRotation()
        }
        val openPortrait = exists(hasText("حفظ") and hasClickAction())
        val keptPortrait = editableOf("المبلغ").contains("75")
        println("EXPENSE-PORTRAIT kept=$keptPortrait all=" + fieldsDump())
        assertTrue(
            "حوار «مصروف جديد» قفل مع الدوران: في الأفقي=$openLandscape، وبعد الرجوع=$openPortrait. " +
                "اللي على الشاشة: " + texts().take(25),
            openLandscape && openPortrait
        )
        assertTrue(
            "المبلغ اللي اتكتب في المصروف ضاع مع الدوران: اللي اتكتب بعد الكتابة=\"$typed\"، " +
                "في الأفقي=$keptLandscape، وبعد الرجوع=$keptPortrait. " +
                "الخانات: " + fieldsDump() + ". اللي على الشاشة: " + texts().take(25),
            keptLandscape && keptPortrait
        )
    }
}

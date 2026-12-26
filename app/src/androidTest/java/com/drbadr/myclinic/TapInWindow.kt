package com.drbadr.myclinic

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo

/**
 * دوسة على عقدة اتختارت في وقت التشغيل: سحب لو ينفع، وتأكيد إن نقطة الدوس جوه روت،
 * وبعدها الدوسة.
 *
 * ليه: `performClick()` بترمي الحدث على إحداثيات العقدة. لو العقدة تحت الشاشة أو بره
 * الروت، الحدث بيروح على حاجة تانية أو على ولا حاجة، والدالة بترجع نجاح — يعني اختبار
 * «مفيش حاجة اتكتبت» بيعدّي وهو ماداسش. و`onRoot()` لوحدها مش كفاية: مع حوار مفتوح
 * فيه أكتر من روت، و`onRoot()` بترمي.
 *
 * مش مقصود إن كل دوسة تعدي من هنا: العقدة اللي بتتختار بالاسم في سطر واحد (زرار في
 * بار ثابت، خانة في حوار) مش محتاجة الحارس، وحشو الحارس في كل مكان بيبقى ضوضاء. اللي
 * محتاجه هو العقدة اللي بتتختار في وقت التشغيل: صف درج، نص بيدور عليه، أي حاجة جوه
 * حاجة بتتسحب.
 */
object TapInWindow {

    fun tap(rule: ComposeTestRule, what: String, node: SemanticsNodeInteraction) {
        runCatching { node.performScrollTo() }
        rule.waitForIdle()
        val b = runCatching { node.fetchSemanticsNode().boundsInRoot }.getOrNull()
            ?: throw AssertionError("$what: العقدة مش موجودة قبل الدوسة، فمفيش حاجة تتقاس")
        // عقدة 0x0 = النص في الشجرة ومش على الشاشة (اتقصّ على الـclip): اللي تحت
        // الطية، أو صف في درج مش بيتسحب. نقطة دوسها بتبقى (0,0) — فوق الشمال —
        // فالدوسة بتروح لحتة تانية خالص، والاختبار يفتكر إنه داس الصف ووصل.
        // ده اللي خلّى «الإشعارات» تفتح شاشة تانية والقياس يتطبع على الشاشة اللي قبلها.
        if (b.width < 1f || b.height < 1f) {
            throw AssertionError(
                "$what: العقدة في الشجرة بس مساحتها على الشاشة صفر ($b) — " +
                    "اتسحبت وفضلت برّه الڤيوبورت، فالدوسة عليها مش هتوصل لحاجة"
            )
        }
        // مش `getOrDefault(emptyList())` عن قصد: لو الاستعلام نفسه فشل أو رجع صفر روتس،
        // الحارس بيتخطى و`performClick` بترجع نجاح — يعني الدوسة اللي مش دايسة تعدي
        // خضراء. الحارس اللي بيفشل مفتوح مش حارس.
        val roots = rule.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
        if (roots.isEmpty()) {
            throw AssertionError("$what: مفيش روت في الشجرة، فمش ممكن نتأكد إن الدوسة هتوصل")
        }
        if (roots.isNotEmpty()) {
            val cx = (b.left + b.right) / 2f
            val cy = (b.top + b.bottom) / 2f
            val reachable = roots.any { r ->
                val rb = r.boundsInRoot
                cx >= rb.left - 0.5f && cx <= rb.right + 0.5f && cy >= rb.top - 0.5f && cy <= rb.bottom + 0.5f
            }
            if (!reachable) {
                throw AssertionError(
                    "$what: نقطة الدوس (${cx.toInt()},${cy.toInt()}) بره كل الروتس " +
                        "(حدود العقدة $b) — الدوسة بترجع نجاح وهي مش دايسة حاجة"
                )
            }
        }
        node.performClick()
        rule.waitForIdle()
    }
}

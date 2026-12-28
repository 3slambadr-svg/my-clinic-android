package com.drbadr.myclinic.layout

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult

/**
 * قياس نص واحد، والأرقام اللي بيحكم عليها مطبوعة مع بعض في سطر واحد.
 *
 * **ليه ده موجود:** فحصين في الليل ده حمرّوا على «النص تجاوز عرض الصندوق» وفي نفس الوقت
 * النص على سطر واحد والمساحة اللي اترسم فيها جوه الصندوق. الرقمين دول مايقدروش يكونوا
 * صح مع بعض على قياس واحد — يعني واحد منهم مش من الرسم النهائي. السبب المرجّح إن
 * `GetTextLayoutResult` بيرجّع **آخر** نتيجة قياس، و`FlowRow` بيقيس الطفل على الفاضي
 * اللي فاضل في السطر (ممكن يبقى صفر) قبل ما يحطه في سطر جديد. فالشرط اللي على
 * `didOverflowWidth` بيقيس قياس وسيط، مش الشاشة.
 *
 * عشان كده الأرقام كلها بتتطبع مع بعض: القيد اللي النص اتقاس عليه، عرض النص نفسه،
 * عرض المساحة المرسومة، عدد السطور، وهل اتقصّ. أي حكم بعد كده بيتقال على الأرقام دي،
 * مش على اسم الفحص.
 */
internal fun measureText(node: SemanticsNode, tag: String, fontScale: Float): TextLayoutResult? {
    val action = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)
    if (action == null) {
        println("MEASURE|$tag|fontScale=$fontScale|no GetTextLayoutResult action")
        return null
    }
    val out = mutableListOf<TextLayoutResult>()
    action.action?.invoke(out)
    val l = out.firstOrNull()
    if (l == null) {
        println("MEASURE|$tag|fontScale=$fontScale|action returned no layout")
        return null
    }
    val b = node.boundsInRoot
    println(
        "MEASURE|$tag|fontScale=$fontScale" +
            "|constraintMinW=${l.layoutInput.constraints.minWidth}|constraintMaxW=${l.layoutInput.constraints.maxWidth}" +
            "|textW=${l.multiParagraph.width}|layoutW=${l.size.width}" +
            "|lineCount=${l.lineCount}" +
            "|bounds=(${b.left},${b.top},${b.right},${b.bottom})|boundsW=${b.width}" +
            "|hasVisualOverflow=${l.hasVisualOverflow}|didOverflowWidth=${l.didOverflowWidth}" +
            "|sameAsBounds=${kotlin.math.abs(l.size.width - b.width) < 1f}"
    )
    return l
}

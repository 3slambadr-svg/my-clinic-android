package com.drbadr.myclinic.ui.themed

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.skins.ButtonShadowKind
import com.drbadr.myclinic.ui.skins.SkinButton

/**
 * ظل الزرار من الثيم — **الشكل مش اللون بس**.
 *
 * `SkinButton.shadowKind` كان مكتوب ومحدش بيقراه، وكل الشاشات كانت بترسم `shadow(8.dp)`
 * بلون الظل. يعني «جريء» (`3px 3px 0` إزاحة صلبة) كان بيطلع ظل مموّه ٨dp، وتوهج
 * «ذهبي»/«نيون» كان بيطلع نفس الحكاية. البروتوتايب بيفرّق بينهم في `.btn` نفسه:
 * - `GLOW`   → `0 0 22px -10px` ذهبي · `0 0 16px -6px` نيون: ظل مموّه بلون الزرار.
 * - `LIP`    → `0 4px 0 -1px` بابلّي: شفة صلبة لتحت.
 * - `OFFSET` → `3px 3px 0` جريء: مستطيل صلب بإزاحة.
 *
 * بيرجع `this` لو الثيم مالوش ظل (`null` أو `NONE`)، فالافتراضي مايتغيّرش.
 */
internal fun Modifier.skinButtonShadow(btn: SkinButton?, shape: Shape): Modifier {
    val color = btn?.shadow ?: return this
    return when (btn.shadowKind) {
        ButtonShadowKind.NONE -> this
        ButtonShadowKind.GLOW -> shadow(
            elevation = btn.shadowDp.dp,
            shape = shape,
            clip = false,
            ambientColor = color,
            spotColor = color
        )
        ButtonShadowKind.LIP -> solidOffset(shape, color, 0f, btn.shadowDp.toFloat())
        ButtonShadowKind.OFFSET -> solidOffset(
            shape, color, btn.shadowDp.toFloat(), btn.shadowDp.toFloat()
        )
    }
}

/** مستطيل صلب بشكل الزرار، بإزاحة — الظل «الصلب» في النموذج، من غير أي تمويه. */
private fun Modifier.solidOffset(shape: Shape, color: Color, dx: Float, dy: Float): Modifier = drawBehind {
    translate(dx.dp.toPx(), dy.dp.toPx()) {
        drawOutline(
            outline = shape.createOutline(size, layoutDirection, this@drawBehind),
            color = color
        )
    }
}

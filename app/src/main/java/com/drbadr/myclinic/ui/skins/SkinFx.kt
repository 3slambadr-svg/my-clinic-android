package com.drbadr.myclinic.ui.skins

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.LocalMotionOn

/**
 * ضغطة بإحساس الثيم.
 *
 * نفس `clickable` بالظبط (نفس الـindication، نفس الأثر)، وبس بيتزوّد عليه إزاحة
 * أو تصغير على `graphicsLayer` — transform، مش إعادة قياس، فمفيش شغل تخطيط.
 *
 * **«تقليل الحركة»:** لما [LocalMotionOn] يبقى false (الجهاز قافل الحركة، أو
 * `ValueAnimator.areAnimatorsEnabled() == false`) الضغطة بترجع للحالة الطبيعية
 * فورًا — صفر حركة، والزرار بيفتح عادي. نفس بوابة `App.kt` اللي الشاشات بتقراها.
 */
@Composable
fun Modifier.skinClickable(
    motion: SkinMotion = LocalMotion.current,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val on = LocalMotionOn.current
    // **الثيم الافتراضي مابيتغيّرش** (الدكتور ١/١ ٦:٣٥ ص): قبل الثيمات مكنش فيه أي
    // تصغير عند الدوس. تأثيرات الضغط بتشتغل بس لما يكون فيه ثيم غير الافتراضي مختار —
    // الشكل الافتراضي يفضل زي ما هو بالحرف.
    val isDefault = LocalSkin.current.id == Skins.DEFAULT_ID
    val active = pressed && on && enabled && !isDefault
    val scale by animateFloatAsState(
        targetValue = if (active && motion.press == PressStyle.SCALE) motion.pressScale else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "skin-press-scale"
    )
    val dip by animateDpAsState(
        targetValue = if (active && motion.press == PressStyle.DIP) motion.dipDp.dp else 0.dp,
        animationSpec = tween(110),
        label = "skin-press-dip"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            // **النزول لتحت، مش مايل.** كان بيحط `dipDp` على المحورين مع بعض،
            // فالضغطة بتنزل بزاوية ٤٥° بدل ما تدوس لتحت.
            if (motion.press == PressStyle.DIP) {
                translationY = dip.toPx()
            }
        }
        .clickable(
            interactionSource = source,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

/** نابض التاب النشط — نفس منحنى الشريط الحالي، بأرقام الثيم. */
fun tabSpring(motion: SkinMotion) = spring<Float>(
    dampingRatio = motion.tabSpringDamping,
    stiffness = motion.tabSpringStiffness
)

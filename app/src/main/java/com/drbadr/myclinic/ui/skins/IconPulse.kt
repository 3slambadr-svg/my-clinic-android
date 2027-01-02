package com.drbadr.myclinic.ui.skins

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.LocalMotionOn
import com.drbadr.myclinic.ui.LocalPalette
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * حركة الأيقونة لما تتختار (`.ic.is-pulse` في الكَتلوج): لكل ثيم حركته.
 * شكل بس. الأساسي ومعاه «تقليل الحركة» = مفيش أي حركة.
 */
@Composable
fun Modifier.iconPulse(selected: Boolean): Modifier {
    val id = LocalSkin.current.id
    val on = LocalMotionOn.current
    val accent = LocalPalette.current.primary
    val progress = remember { Animatable(1f) }
    // أول رسم مش «اختيار»: الحركة بتشتغل بس لما العنصر يتحول لمختار.
    val was = remember { mutableStateOf(selected) }

    LaunchedEffect(selected) {
        val becameSelected = selected && !was.value
        was.value = selected
        if (becameSelected && on && id != Skins.DEFAULT_ID) {
            progress.snapTo(0f)
            val ms = when (id) {
                "royal_gold", "glass" -> 440
                "bubbly" -> 460
                "neon" -> 400
                "minimal", "brutal" -> 320
                else -> 360
            }
            progress.animateTo(1f, tween(ms, easing = LinearEasing))
        } else {
            progress.snapTo(1f)
        }
    }

    if (id == Skins.DEFAULT_ID) return this

    return this
        .drawBehind {
            // توهج الذهبي والنيون ورا الأيقونة (بديل `drop-shadow`).
            val t = progress.value
            if (t < 1f && (id == "royal_gold" || id == "neon")) {
                val r = size.maxDimension * 0.95f
                val a = 0.55f * sin(t * PI).toFloat()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = a), Color.Transparent),
                        center = center,
                        radius = r
                    ),
                    radius = r
                )
            }
        }
        .graphicsLayer {
            val t = progress.value
            if (t >= 1f) return@graphicsLayer
            val wave = sin(t * PI).toFloat()
            when (id) {
                "royal_gold" -> { scaleX = 1f + 0.08f * wave; scaleY = scaleX }
                "glass" -> translationY = -4.dp.toPx() * wave
                "bubbly" -> {
                    // icoSquish: عريض وقصير، وبعدين طويل، وبعدين طبيعي.
                    val s = sin(t * 2f * PI).toFloat()
                    scaleX = 1f + (if (s > 0f) 0.26f else 0.08f) * s
                    scaleY = 1f - (if (s > 0f) 0.20f else 0.08f) * s
                }
                "neon" -> alpha = 0.55f + 0.45f * t
                "minimal" -> {
                    alpha = 0.35f + 0.65f * t
                    scaleX = 0.88f + 0.12f * t
                    scaleY = scaleX
                }
                "brutal" -> {
                    // steps(3): قفزات مش انسياب.
                    val step = floor(t * 3f).toInt()
                    translationX = (if (step == 1) -2 else if (step == 2) 2 else 0).dp.toPx()
                    translationY = (if (step == 1) 2 else if (step == 2) -1 else 0).dp.toPx()
                }
                else -> { scaleX = 1f + 0.22f * wave; scaleY = scaleX }
            }
        }
}

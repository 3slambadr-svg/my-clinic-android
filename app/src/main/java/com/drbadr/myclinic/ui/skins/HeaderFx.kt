package com.drbadr.myclinic.ui.skins

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.AlertLog
import com.drbadr.myclinic.ui.AlertSignal
import com.drbadr.myclinic.ui.LocalMotionOn

/*
 * حركة الهيدر. **مرة واحدة لما الحالة تتغيّر، ومفيش أي حلقة** — بعد ما تخلص
 * مفيش فريم بيترسم. «تقليل الحركة» بيلغيها. الأساسي مالوش دعوة بالملف ده.
 *
 * آخر حالة اتشافت متسجلة على مستوى العملية: الهيدر بيتشال ويرجع (قفل، بحث)،
 * ورجوعه مش «جديد».
 */

/** `bellShake` و`badgeBounce` في الكَتلوج ٤٦٠ms؛ هنا مضغوطين لسقف التطبيق. */
private const val HEADER_MOTION_MS = 350

private val EASE = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

private var seenAlertAt: Long? = null
private var seenBadge: String? = null

private fun ms(fraction: Float) = (HEADER_MOTION_MS * fraction).toInt()

/** الجرس بيتهز لما يوصل إشعار أحدث من اللي اتشاف. مش عند فتح التطبيق. */
@Composable
internal fun shakingBell(bell: Painter): Painter {
    val ctx = LocalContext.current
    val motionOn = LocalMotionOn.current
    val unread = remember(AlertSignal.version) { AlertLog.unread(ctx) }
    val newest = unread.firstOrNull()?.at ?: 0L
    val angle = remember { Animatable(0f) }
    LaunchedEffect(newest) {
        // العدّاد بيختفي عند الصفر، فالصفر بيتسجل من هنا عشان أول رقم بعده ينط.
        if (unread.isEmpty()) seenBadge = "0"
        val seen = seenAlertAt
        seenAlertAt = maxOf(seen ?: 0L, newest)
        angle.snapTo(0f)
        if (motionOn && seen != null && newest > seen) {
            angle.animateTo(-16f, tween(ms(0.18f), easing = EASE))
            angle.animateTo(13f, tween(ms(0.20f), easing = EASE))
            angle.animateTo(-9f, tween(ms(0.20f), easing = EASE))
            angle.animateTo(5f, tween(ms(0.20f), easing = EASE))
            angle.animateTo(0f, tween(ms(0.22f), easing = EASE))
        }
    }
    return remember(bell) { RotatingPainter(bell) { angle.value } }
}

/** الزاوية بتتقرا وقت الرسم بس، فمفيش إعادة تركيب مع كل فريم. */
private class RotatingPainter(
    private val inner: Painter,
    private val degrees: () -> Float
) : Painter() {
    private var filter: ColorFilter? = null

    override val intrinsicSize: Size get() = inner.intrinsicSize

    override fun applyColorFilter(colorFilter: ColorFilter?): Boolean {
        filter = colorFilter
        return true
    }

    override fun DrawScope.onDraw() {
        // `transform-origin: 50% 18%` — من عند العلّاقة.
        rotate(degrees(), Offset(size.width * 0.5f, size.height * 0.18f)) {
            with(inner) { draw(size, colorFilter = filter) }
        }
    }
}

/**
 * عدّاد الجرس بينط لما الرقم يتغيّر. **محتاج سطر واحد في `Shell.kt`** على
 * `NumberBadge` بتاع الجرس.
 */
@Composable
fun Modifier.bellBadgeBounce(count: String): Modifier {
    if (LocalSkin.current.id == Skins.DEFAULT_ID) return this
    val motionOn = LocalMotionOn.current
    val scale = remember { Animatable(1f) }
    LaunchedEffect(count) {
        val seen = seenBadge
        seenBadge = count
        scale.snapTo(1f)
        if (motionOn && seen != null && seen != count) {
            scale.animateTo(1.45f, tween(ms(0.40f), easing = EASE))
            scale.animateTo(0.92f, tween(ms(0.35f), easing = EASE))
            scale.animateTo(1f, tween(ms(0.25f), easing = EASE))
        }
    }
    return this.graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
        // `translateY(-2px)` عند القمة (١٫٤٥)، محسوبة من نفس التكبير.
        translationY = (-2f * ((scale.value - 1f) / 0.45f).coerceAtLeast(0f)).dp.toPx()
    }
}

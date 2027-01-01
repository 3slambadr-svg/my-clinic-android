package com.drbadr.myclinic.ui.skins

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.ui.LocalMotionOn
import kotlin.math.floor

/**
 * نبضة الأيقونة — `.ic.is-pulse` في النموذج، ثيم ثيم.
 *
 * المصدر: `prototype-full-spec.css`:
 *
 * ```
 * .ic.is-pulse              { will-change: transform }
 * .t-base   .ic.is-pulse    { animation: icoPop        360ms var(--ease) }
 * .t-gold   .ic.is-pulse    { animation: icoGlow       440ms var(--ease) }
 * .t-glass  .ic.is-pulse    { animation: icoFloat      440ms var(--ease) }
 * .t-bubbly .ic.is-pulse    { animation: icoSquish     460ms cubic-bezier(0.34,1.56,0.64,1) }
 * .t-neon   .ic.is-pulse    { animation: icoGlowPulse  400ms ease-out }
 * .t-minimal .ic.is-pulse   { animation: icoFade       320ms ease-out }
 * .t-brutal .ic.is-pulse    { animation: icoJolt       320ms steps(3, end) }
 * .bell-btn .ic.is-pulse    { animation: bellShake     460ms var(--ease); transform-origin: 50% 18% }
 * .ic-calendar.is-pulse .ic-fill { animation: pageFlip 420ms var(--ease); transform-origin: 50% 15% }
 * ```
 *
 * و`var(--ease)` في النموذج = `cubic-bezier(0.33, 1, 0.68, 1)`.
 *
 * **اللي النموذج بيعمله ومش هنا، وبعنيه:**
 * - ظل النبضة (`drop-shadow`) في `icoGlow`/`icoGlowPulse`: مفيش مقابل لـdrop-shadow
 *   بتاع الشكل في Compose، فالنبضة بتتنفّذ بالتحجيم والشفافية بس.
 * - `icoDraw` (نيون): بترسم مسار الأيقونة بـ`stroke-dashoffset` وقت التشغيل. الفيكتور
 *   في أندرويد مسار ثابت، مفيش API يحرّك `stroke-dashoffset` وقت الرسم.
 * - `smileStretch` (الوش) و`sparkIn` (السنّة): بيستهدفوا **مسار جوه الأيقونة**
 *   (`.mouth-smile` و`.ic-spark`)؛ أيقونات التطبيق مش فيها المسارين دول، فتحريك
 *   الأيقونة كلها مكانهم كان هيبقى حركة تانية مش اللي في النموذج.
 * - `badgeBounce`: على شارة الجرس (`.badge`)، والشارة في التطبيق `NumberBadge` في
 *   الهيدر مش أيقونة — مش من ملف الأيقونات.
 */
enum class IconPulse {
    POP, GLOW, FLOAT, SQUISH, GLOW_PULSE, FADE, JOLT, BELL_SHAKE, PAGE_FLIP
}

/** نبضة واحدة: نوعها ومدتها ومنحناها. */
data class IconPulseSpec(
    val kind: IconPulse,
    val durationMs: Int,
    val easing: Easing
)

/** `var(--ease)` بتاع النموذج. */
val ProtoEase: Easing = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

/** النبضة بتاعة الثيم. `null` = الثيم ده مالوش نبضة. */
fun iconPulseFor(skin: Skin): IconPulseSpec? = when (skin.id) {
    // **الثيم الافتراضي مالوش نبضة** — نفس قراره ١/١ ٦:٣٥ ص اللي `skinClickable` ماشية
    // بيه: الشكل الافتراضي مايتغيّرش بالحرف، وتأثيرات الثيمات بتشتغل على غير الافتراضي بس.
    Skins.DEFAULT_ID -> null
    // .t-base
    "base" -> IconPulseSpec(IconPulse.POP, 360, ProtoEase)
    // .t-gold
    "royal_gold" -> IconPulseSpec(IconPulse.GLOW, 440, ProtoEase)
    // .t-glass
    "glass" -> IconPulseSpec(IconPulse.FLOAT, 440, ProtoEase)
    // .t-bubbly
    "bubbly" -> IconPulseSpec(IconPulse.SQUISH, 460, CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f))
    // .t-neon
    "neon" -> IconPulseSpec(IconPulse.GLOW_PULSE, 400, CubicBezierEasing(0f, 0f, 0.58f, 1f))
    // .t-minimal
    "minimal" -> IconPulseSpec(IconPulse.FADE, 320, CubicBezierEasing(0f, 0f, 0.58f, 1f))
    // .t-brutal — steps(3, end)
    "brutal" -> IconPulseSpec(IconPulse.JOLT, 320, Easing { f -> floor(f * 3f) / 3f })
    else -> null
}

/**
 * النبضة الفعلية لأيقونة جوه ثيم: استثناءات النموذج بتيجي قبل نبضة الثيم.
 *
 * `.bell-btn .ic.is-pulse` و`.ic-calendar.is-pulse` بيغيّروا النبضة لأيقونة معيّنة
 * مهما كان الثيم — الجرس بيرجّ، والتقويم بيتقلب.
 */
fun iconPulseFor(skin: Skin, icon: Int): IconPulseSpec? = when (icon) {
    R.drawable.ic_bell -> IconPulseSpec(IconPulse.BELL_SHAKE, 460, ProtoEase)
    R.drawable.ic_bookings -> IconPulseSpec(IconPulse.PAGE_FLIP, 420, ProtoEase)
    else -> iconPulseFor(skin)
}

/**
 * عدّاد النبضات — نفس `usePulse()` في النموذج.
 *
 * ```
 * function usePulse() { const [pulses, setPulses] = useState({});
 *   const fire = (key) => setPulses(prev => ({ ...prev, [key]: (prev[key] ?? 0) + 1 })); }
 * ```
 *
 * الرقم بيزيد كل ما الحدث يحصل، والمفتاح في `key` في [Modifier.iconPulse] بيخلي
 * الحركة تعيد من أولها. صفر = الأيقونة ساكنة.
 */
class IconPulses {
    private val counts = mutableStateMapOf<Int, Int>()

    fun fire(icon: Int) {
        counts[icon] = (counts[icon] ?: 0) + 1
    }

    operator fun get(icon: Int): Int = counts[icon] ?: 0
}

@Composable
fun rememberIconPulses(): IconPulses = remember { IconPulses() }

/**
 * النبضة على الأيقونة.
 *
 * [pulseKey] بيتغيّر → الحركة بتعيد من الأول. صفر أو «تقليل الحركة» = مفيش حركة،
 * ومفيش ولا تعديل على الأيقونة.
 */
@Composable
fun Modifier.iconPulse(pulseKey: Int, spec: IconPulseSpec?): Modifier {
    val motionOn = LocalMotionOn.current
    val run = spec != null && pulseKey > 0 && motionOn
    val progress = remember { Animatable(0f) }
    LaunchedEffect(pulseKey, run) {
        if (!run || spec == null) {
            progress.snapTo(0f)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = spec.durationMs, easing = spec.easing))
    }
    if (!run || spec == null) return this
    return graphicsLayer {
        val f = progress.value
        when (spec.kind) {
            // 0% 1 · 45% 1.22 · 100% 1
            IconPulse.POP -> {
                val s = stop(f, 0f to 1f, 0.45f to 1.22f, 1f to 1f)
                scaleX = s
                scaleY = s
            }
            // 0% 1 · 40% 1.08 · 100% 1  (الظل مش متاح — شوف تعليق الملف)
            IconPulse.GLOW -> {
                val s = stop(f, 0f to 1f, 0.4f to 1.08f, 1f to 1f)
                scaleX = s
                scaleY = s
            }
            // 0% 0 · 50% -4px · 100% 0
            IconPulse.FLOAT -> {
                translationY = stop(f, 0f to 0f, 0.5f to -4f, 1f to 0f).dp.toPx()
            }
            // 0% (1,1) · 35% (1.26,0.8) −2px · 70% (0.92,1.08) · 100% (1,1)
            IconPulse.SQUISH -> {
                scaleX = stop(f, 0f to 1f, 0.35f to 1.26f, 0.7f to 0.92f, 1f to 1f)
                scaleY = stop(f, 0f to 1f, 0.35f to 0.8f, 0.7f to 1.08f, 1f to 1f)
                translationY = stop(f, 0f to 0f, 0.35f to -2f, 0.7f to 0f, 1f to 0f).dp.toPx()
            }
            // 0% 0.55 · 55% 1 · 100% 1
            IconPulse.GLOW_PULSE -> {
                alpha = stop(f, 0f to 0.55f, 0.55f to 1f, 1f to 1f)
            }
            // 0% 0.35 · 100% 1، و0% 0.88 · 100% 1
            IconPulse.FADE -> {
                alpha = stop(f, 0f to 0.35f, 1f to 1f)
                val s = stop(f, 0f to 0.88f, 1f to 1f)
                scaleX = s
                scaleY = s
            }
            // 0% (0,0) · 33% (-2,2) · 66% (2,-1) · 100% (0,0)
            IconPulse.JOLT -> {
                translationX = stop(f, 0f to 0f, 0.33f to -2f, 0.66f to 2f, 1f to 0f).dp.toPx()
                translationY = stop(f, 0f to 0f, 0.33f to 2f, 0.66f to -1f, 1f to 0f).dp.toPx()
            }
            // bellShake: 0 · 18% -16° · 38% 13° · 58% -9° · 78% 5° · 100% 0
            IconPulse.BELL_SHAKE -> {
                transformOrigin = TransformOrigin(0.5f, 0.18f)
                rotationZ = stop(
                    f,
                    0f to 0f, 0.18f to -16f, 0.38f to 13f, 0.58f to -9f, 0.78f to 5f, 1f to 0f
                )
            }
            // pageFlip: 0 · 45% -42° · 100% 0
            IconPulse.PAGE_FLIP -> {
                transformOrigin = TransformOrigin(0.5f, 0.15f)
                rotationX = stop(f, 0f to 0f, 0.45f to -42f, 1f to 0f)
            }
        }
    }
}

/** القيمة عند [f] بين محطات `keyframes`، بخط مستقيم بين كل محطتين. */
private fun stop(f: Float, vararg points: Pair<Float, Float>): Float {
    val x = f.coerceIn(0f, 1f)
    if (x <= points.first().first) return points.first().second
    for (i in 1 until points.size) {
        val (x1, y1) = points[i - 1]
        val (x2, y2) = points[i]
        if (x <= x2) {
            val span = (x2 - x1)
            val t = if (span <= 0f) 1f else (x - x1) / span
            return y1 + (y2 - y1) * t
        }
    }
    return points.last().second
}

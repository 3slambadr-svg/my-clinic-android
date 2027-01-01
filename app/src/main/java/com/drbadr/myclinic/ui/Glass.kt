package com.drbadr.myclinic.ui

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Dialog
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.SkinGlass
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * أرقام الزجاج في مكان واحد.
 *
 * ليه object مش أرقام مرمية في الـcomposable: نفس الأرقام بيتقاس عليها الاختبار
 * (`GlassSpecTest`)، وبوابة الفحص الساكن (`S29` في `gate/static_checks.py`)، وصور
 * المعاينة (`gate/glass_preview.py`). رقم بيتكرر في تلات ملفات بيفترقوا مع الوقت،
 * وده بالظبط اللي خلّى «الزجاج» يطلع لوح شفاف ومحدش واخد باله.
 */
object GlassSpec {

    /** مقاس اللقطة: ربع عرض النافذة. ربع المساحة = ربع شغل الضباب. */
    const val CAPTURE_SCALE = 0.25f

    /** نصف قطر صندوق الضباب على صورة الربع (≈ ٣٦px على المقاس الكامل ≈ ١٣dp). */
    const val BLUR_RADIUS = 9

    /** تلوين اللوح ليلًا: `glassVeil` مرفوع، أفتح من الخلفية عمدًا. */
    const val VEIL_DARK = 0.76f

    /** وتلوينه نهارًا. الاتنين جوه المدى المطلوب ٠٫٧٢–٠٫٨٠. */
    const val VEIL_LIGHT = 0.78f

    /** فرق التلوين بين فوق وتحت: ٠٫٠٦ بس، عشان اللوح مايبقاش تدرّج مصمت. */
    const val VEIL_STEP = 0.06f

    /** غشاء أبيض خفيف على السطح العلوي — الإضاءة اللي بتقول «سطح». */
    const val TOP_OVERLAY = 0.10f

    /** ظل اللوح: ٢٢dp بـ٢٨٪ أسود. من غيره اللوح بيبان مرسوم على الليسته مش فوقها. */
    const val SHADOW_DP = 22
    const val SHADOW_ALPHA = 0.28f

    /** لمعة الفتح: ١٨٠ms، أطول من ١٥٠ وأقصر من ٢٠٠. */
    const val SHEEN_MS = 180
    const val SHEEN_ALPHA = 0.16f

    // ---- كارت الزجاج (ClinicCard) ----
    //
    // الليل مابياخدش الأرقام دي: مساره في `ClinicCard` زي ما هو بالحرف. الأرقام دي
    // للنهار، واللي كان غلط فيها إن التعبئة ٠٫٣٠ كانت شفافة كفاية إن ظل ٤dp أسود
    // يبان من وراها كحلقة جوه الكارت، فالوسط الفاتح بقى مستطيل سايب إطار فاضي.

    /** تلوين الكارت نهارًا: أقوى من ٠٫٣٠، فالكارت بياخد حرفه كامل ومفيش ظل بيبان من جواه. */
    const val CARD_VEIL_LIGHT = 0.62f

    /** ظل الكارت نهارًا: ٢dp بعشرة في المية بدل ٤dp أسود تقيل على خلفية فاتحة. */
    const val CARD_SHADOW_DP = 2
    const val CARD_SHADOW_ALPHA = 0.10f

    /** حد الكارت نهارًا: خط مرسوم فوق التلوين على نفس نصف القطر. */
    const val CARD_EDGE_LIGHT = 0.55f

    /** وحد الكارت الملوّن (دهبي/تحذير/نجاح) أوضح شوية: اللون هو اللي بيقول الحالة. */
    const val CARD_EDGE_TINTED = 0.70f

    /** حد علوي/بداية خفيف — مش حلقة بيضا حوالين اللوح. */
    const val EDGE_ALPHA_LIGHT = 0.45f
    const val EDGE_ALPHA_DARK = 0.28f

    /** خط داخلي غامق ١dp في القاع: بيدي «سُمك» للوح. */
    const val FOOT_ALPHA = 0.16f

    fun veil(dark: Boolean, strength: Float = 1f): Float =
        ((if (dark) VEIL_DARK else VEIL_LIGHT) * strength).coerceIn(0.60f, 0.86f)

    /**
     * قرار اللوح الواحد.
     *
     * `instant` = الحركة مقفولة («تقليل الحركة» على الجهاز، أو فتحة وسط انتقال).
     * السقوط لـ**لوح مصمت** مقصود: التلوين بيبقى ١ (لون السطح كامل)، مفيش لقطة
     * ومفيش لمعة. مفيش حالة تالتة — مش لوح نصّه ضباب ونصّه شفاف.
     */
    fun plan(dark: Boolean, instant: Boolean, glass: SkinGlass = SkinGlass()): GlassPlan =
        if (instant) GlassPlan(frost = false, veil = 1f, shadowDp = glass.shadowDp, sheenMs = 0)
        else GlassPlan(frost = true, veil = veil(dark, glass.strength), shadowDp = glass.shadowDp, sheenMs = glass.sheenMs)
}

/** اللوح في حالة واحدة: ضباب ولا مصمت، تلوين كام، ظل قد إيه، ولمعة ولا لأ. */
data class GlassPlan(
    val frost: Boolean,
    val veil: Float,
    val shadowDp: Int,
    val sheenMs: Int
)

/** «تقليل الحركة»: بيتزوّد من `App.kt` بنفس `motionOn` اللي الشاشات بتقراه. */
val LocalMotionOn = staticCompositionLocalOf { true }

/** اللقطة اللي الزجاج بيضبّبها. بتتزوّد مرة واحدة عند جذر التطبيق. */
val LocalFrost = staticCompositionLocalOf<FrostCapture?> { null }

/**
 * الزجاج: طبقة مظهر، مش إعادة بناء.
 *
 * الترتيب اللي بيقرا كزجاج من غير ما نلمس ترتيب الشاشات ولا محتواها:
 *   1. خلفية ناعمة (تدرّج + بقعتين لونيتين) — الضباب الحقيقي عليها.
 *   2. الألواح فوقها شفافة بحد شعري رفيع.
 *
 * الضباب الحقيقي على أندرويد ١٢+ موجود جاهز في النظام، وتحته لأ — فالضباب هنا
 * **مش** `Modifier.blur` ومش `RenderEffect`: لقطة من محتوى النافذة بمقاس الربع،
 * صندوق ضباب واحد، واللقطة بترسم جوه اللوح ([FrostCapture]). نفس الطريق على
 * أندرويد ١١ و١٢ و١٤ — مفيش نسختين من الشكل، ومفيش تكلفة في الفريم.
 */
@Composable
fun GlassBackdrop(content: @Composable BoxScope.() -> Unit) {
    val p = LocalPalette.current
    // الخلفية مش لون فاتح: لوحة بيضاء على خلفية بيضاء = أبيض، والزجاج مش بيبان.
    // التدرّج ده دافي وغامق من فوق وبارد من تحت، عشان لوح بـ ٦٠٪ أبيض يبان مختلف
    // عن لوح معتم على شاشة ١٠٨٠ في متناول الإيد — مش في منتقي الألوان.
    val darkNow = p.bg.luminance() < 0.35f
    // **التوهج من الثيم** (`Skin.bgGlow`): لون نهار وليل ومركز وإشعاع. `null` = نفس
    // الألوان الثابتة اللي تحت بالحرف، فالأساسي مايتغيّرش.
    val skinNow = com.drbadr.myclinic.ui.skins.LocalSkin.current
    val glow = skinNow.bgGlow
    // **السقوط لثيم من غير توهج = خلفيته هو، مش ألوان الزجاج.** «هادي» و«جريء» مالهمش
    // توهج، ولو رجعوا لـ`D9CFC0`/`070C11` هيبقى لون مش بتاعهم.
    // **الاستثناء الوحيد: الأساسي** — ليه نفس ألوان الزجاج القديمة بالحرف، عشان
    // يفضل زي ما هو بالبكسل (قرار الدكتور المتكرر).
    val isDefault = skinNow.id == com.drbadr.myclinic.ui.skins.Skins.DEFAULT_ID
    val ownBg = if (isDefault) null else p.bg
    // **التوهج طبقة فوق الخلفية، مش متدموج في التدرّج.** البروتوتايب بيعمل كده:
    // `--bg` تدرّج، وبعده `--bg-glow` طبقة `radial-gradient` فوقه. الخلط القديم كان
    // بيدوّب التوهج في التدرّج الرأسي، فمكانه وشكله (قطع ناقص) كانوا ضايعين.
    val top = ownBg?.let { com.drbadr.myclinic.ui.skins.mixToward(it, p.surface, 0.35f) }
        ?: (if (darkNow) Color(0xFF070C11) else Color(0xFFD9CFC0))
    val mid = ownBg?.let { com.drbadr.myclinic.ui.skins.mixToward(it, p.surface, 0.18f) }
        ?: (if (darkNow) Color(0xFF141E27) else Color(0xFFF0E8DC))
    val bot = ownBg
        ?: (if (darkNow) Color(0xFF0A1218) else Color(0xFFC9DCD8))
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, mid, bot)))
    ) {
        // التوهج (أو التوهجين) — نسب المركز والأنصاف من البروتوتايب بالحرف.
        if (!isDefault) glow?.let { g ->
            val first = if (darkNow) g.colorDark else g.colorLight
            val second = if (darkNow) (g.secondDark ?: g.secondLight) else (g.secondLight ?: g.secondDark)
            Box(
                Modifier.fillMaxSize().drawBehind {
                    drawGlow(first, g.centerXPct, g.centerYPct, g.radiusPct, g.radiusYPct, g.stopPct)
                    second?.let {
                        drawGlow(it, g.secondXPct, g.secondYPct, g.secondRadiusPct, g.secondRadiusYPct, g.stopPct)
                    }
                }
            )
        }
        // البقعتين: بيدّوا اللوح الشفاف حاجة يبان من وراها. من غيرهم الشفافية بتقرا
        // كلون مسطح ومش زجاج.
        // الليل مش نهار مقلوب: على الغامق البقع بتبقى دخانية دافية (عنبري) وعلى الفاتح
        // بيضاء بلمسة تركواز — نفس اللي في الفيديوين، والفرق في الإضاءة مش في الشكل.
        val dark = darkNow
        val soft = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(72.dp) else Modifier
        Box(Modifier.fillMaxSize().then(soft)) {
            // **البقعتين للثيم الأساسي بس.** البروتوتايب (`clinic-themes-prototype`) مالوش
            // بقع خالص في الستة: كل ثيم عنده `--bg-glow` واحد (تدرّج واحد لكل وضع)، والبقع
            // دي من التصميم القديم. في ثيم غير الأساسي كانت بتترسم بلون البالِت فوق توهج
            // الثيم — يعني لون زيادة مش في النموذج. الأساسي زي ما هو بالبكسل.
            if (isDefault) {
                Box(
                    Modifier.fillMaxWidth(0.95f).height(300.dp).offset(y = 40.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(p.primary.copy(alpha = if (dark) 0.20f else 0.42f), Color.Transparent)
                            ), RoundedCornerShape(50)
                        )
                )
                Box(
                    Modifier.fillMaxWidth(0.85f).height(260.dp).align(Alignment.BottomEnd)
                        .offset(y = (-60).dp)
                        .background(
                            Brush.radialGradient(
                                listOf(p.accent.copy(alpha = if (dark) 0.30f else 0.55f), Color.Transparent)
                            ), RoundedCornerShape(50)
                        )
                )
            }
            // بركة ظل: من غيرها الزجاج الفاتح بيفضل معلّق على نور مسطح
            Box(
                Modifier.fillMaxWidth(0.9f).height(240.dp).align(Alignment.BottomStart)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                (if (darkNow) Color(0xFF000000) else Color(0xFF6B5B47))
                                    .copy(alpha = if (darkNow) 0.38f else 0.28f),
                                Color.Transparent
                            )
                        ), RoundedCornerShape(50)
                    )
            )
        }
        content()
    }
}

/** لوح زجاج: تدرّج شفاف + حد شعري. نصف القطر والحد بيتحكموا من برّه. */
/**
 * طبقة توهج واحدة، بنسب CSS: `radial-gradient(<rx> <ry> at <x> <y>, color, transparent)`.
 *
 * `Brush.radialGradient` بيرسم دايرة، والـCSS بيرسم قطع ناقص — فبنمدّ المحور الرأسي
 * بالنسبة بين النصفين حوالين نفس المركز. من غير كده توهج البروتوتايب (`60% 40%`)
 * بيطلع دايرة كبيرة بتغطي الشاشة.
 */
private fun DrawScope.drawGlow(
    color: Color,
    cxPct: Float,
    cyPct: Float,
    rxPct: Float,
    ryPct: Float,
    /** وقفة الخفوت: النموذج بيقف عند ٦٠–٦٢٪، والافتراضي ١ = خفوت على طول القطر. */
    stopPct: Float = 1f
) {
    val cx = size.width * cxPct
    val cy = size.height * cyPct
    val rx = size.width * rxPct
    val ry = size.height * ryPct
    if (rx <= 0f || ry <= 0f) return
    scale(scaleX = 1f, scaleY = ry / rx, pivot = Offset(cx, cy)) {
        drawRect(
            // **الوقفة (`stop`) مش رفاهية.** من غيرها الألفا بتنزل لصفر عند ١٠٠٪ من
            // القطر — فالتوهج بيفضل شغال لغاية آخر بكسل ويقرا «غسيل لون» على
            // الشاشة كلها. النموذج بيقف عند ٦٠–٦٢٪ (ذهبي ٦٢٪، زجاجي/مرح ٦٠٪).
            // القياس: ذهبي غامق في نص الشاشة — النموذج ألفا ٠، التطبيق ٠٫٠٨٢.
            //
            // **`Pair<Float, Color>` مش `stops = floatArray`**: مفيش overload في
            // `Brush.radialGradient` بياخد `stops` كـFloatArray — الكومبايل رجّع
            // «None of the following candidates is applicable» على السطر ده.
            brush = Brush.radialGradient(
                0f to color,
                stopPct.coerceIn(0.05f, 1f) to Color.Transparent,
                center = Offset(cx, cy),
                radius = rx
            ),
            topLeft = Offset(cx - rx, cy - rx),
            size = Size(rx * 2f, rx * 2f)
        )
    }
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    tint: Color? = null,
    borderColor: Color? = null,
    topAlpha: Float = 0.46f,
    bottomAlpha: Float = 0.30f,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val base = tint ?: p.surface
    Box(
        modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(base.copy(alpha = topAlpha), base.copy(alpha = bottomAlpha))
                )
            )
            .border(0.8.dp, borderColor ?: p.line.copy(alpha = 0.55f), shape),
        content = content
    )
}

/**
 * اللوح الزجاجي — **ضباب حقيقي** على اللي وراه، مش شفافية على لوح فاضي.
 *
 * اللي كان غلط: التعبئة ٠٫٤٦ على لون السطح. الألواح كانت بتبان زجاج في صورة، وعلى
 * شاشة الدكتور أسماء المرضى والخدمات والأسعار اللي وراها بتتقرا من جوه بنود
 * القائمة. الزجاج اللي بيتقرا منه اللي وراه مش زجاج، ده شباك.
 *
 * اللي بقى بيحصل عند الفتح (مرة واحدة، مش كل فريم):
 *   1. اللقطة المضبّبة من [FrostCapture] بترسم جوه اللوح، مقصوصة على شكله وفي
 *      مكانها من الخلفية — فاللي ورا بيبان ضباب بلونه، مش بقعة من نص الشاشة.
 *   2. تلوين `glassVeil` فوقها (٠٫٧٦ ليلًا / ٠٫٧٨ نهارًا) + غشاء أبيض خفيف فوق.
 *   3. ظل ٢٢dp بـ٢٨٪، وحد علوي/بداية خفيف، وخط غامق ١dp في القاع، ولمعة ١٨٠ms
 *      بتعدّي على السطح وقت الفتح.
 *
 * «تقليل الحركة» مقفول؟ [GlassSpec.plan] بيرجّع لوح مصمت: تلوين كامل، مفيش لقطة،
 * مفيش لمعة. أبدًا لوح نصّه ضباب ونصّه شفاف.
 */
@Composable
fun FrostedPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    tint: Color? = null,
    strength: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val dark = p.bg.luminance() < 0.35f
    val motion = LocalMotionOn.current
    // الزجاج من الثيم: قوة التلوين، مدة اللمعة وقوتها، ألمع الحرف، والظل.
    // الافتراضي = أرقام `GlassSpec` بالحرف، فالثيم الحالي مابيتغيّرش ولا بكسل.
    val glass = LocalSkin.current.glass
    val plan = GlassSpec.plan(dark = dark, instant = !motion, glass = glass)
    val base = tint ?: p.glassVeil
    val frost = LocalFrost.current
    val view = LocalView.current
    // **مرة واحدة لكل فتحة.** `remember` مش `LaunchedEffect`: اللقطة لازم تاخد
    // الخلفية قبل ما اللوح يترسم، وإلا بقت بتصوّر نفسها. واللقطة اللي بتفشل
    // (نافذة مقفولة، مقاس صفر، FLAG_SECURE) بترجّع null واللوح بيقع على المصمت.
    val shot = remember(frost, plan.frost) {
        if (plan.frost) frost?.capture() else null
    }
    // **اللوح اللي مالوش لقطة بيبقى مصمت، مش نص شفاف.** الكومنت فوق بيقول «اللقطة اللي
    // بتفشل بترجّع null واللوح بيقع على المصمت» — والكود ماكانش بيعمل كده: كان بيحسب
    // التلوين من `plan.frost` (نية الضباب) مش من `shot` (اللقطة اللي في الإيد). والنافذة
    // اللي جوه حوار مابتقدرش تلقط اللي وراها، فكل حوار كان بيطلع بلا ضباب وبتلوين
    // ٠٫٧٨ — يعني ٢٢٪ من النص الحاد اللي وراه بيبان جوه الكلام (شاشة التعارض وحوار
    // «محتاج صلاحية الحسابات»، صور ٣٠/١٢ ٠٢:٣٢). دلوقتي: مفيش لقطة = مصمت.
    val veil = if (shot == null) 1f else (if (plan.frost) GlassSpec.veil(dark, strength * glass.strength) else 1f)
    // مكان اللوح بالنسبة للنافذة اللي اتلقطت، عشان اللقطة تتحاذى مع اللي وراه.
    var at by remember { mutableStateOf(Offset.Zero) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val sweep = remember { Animatable(if (plan.sheenMs > 0) 0f else 1f) }
    LaunchedEffect(plan.sheenMs) {
        if (plan.sheenMs > 0) {
            sweep.snapTo(0f)
            sweep.animateTo(1f, tween(plan.sheenMs, easing = LinearEasing))
        }
    }
    val shadowColor = p.glassShadow.copy(alpha = glass.shadowAlpha)
    Box(
        modifier
            .shadow(
                elevation = plan.shadowDp.dp,
                shape = shape,
                clip = false,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .onGloballyPositioned { coords ->
                val here = coords.boundsInWindow().topLeft
                val mine = IntArray(2)
                view.getLocationOnScreen(mine)
                val shotView = frost?.view ?: view
                val base = IntArray(2)
                shotView.getLocationOnScreen(base)
                at = Offset(here.x + (mine[0] - base[0]), here.y + (mine[1] - base[1]))
            }
            .drawBehind {
                // ١) الضباب: اللقطة في مكانها من الخلفية.
                val src = shot
                if (src != null) {
                    val scale = GlassSpec.CAPTURE_SCALE
                    val sx = (at.x * scale).toInt().coerceIn(0, maxOf(0, src.width - 1))
                    val sy = (at.y * scale).toInt().coerceIn(0, maxOf(0, src.height - 1))
                    val sw = (size.width * scale).toInt().coerceIn(1, src.width - sx)
                    val sh = (size.height * scale).toInt().coerceIn(1, src.height - sy)
                    drawImage(
                        image = src,
                        srcOffset = IntOffset(sx, sy),
                        srcSize = IntSize(sw, sh),
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                        filterQuality = FilterQuality.Low
                    )
                }
                // ٢) التلوين: سطح التطبيق فوق الضباب. ليلًا `glassVeil` مرفوع
                // عمدًا — أسود على صفحة سودا بيبان خرم مش لوح.
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(base.copy(alpha = veil), base.copy(alpha = veil - GlassSpec.VEIL_STEP))
                    ),
                    size = size
                )
                // ٣) غشاء أبيض على النص العلوي: الإضاءة اللي بتقول «سطح».
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            p.glassSheen.copy(
                                alpha = if (dark) GlassSpec.TOP_OVERLAY * 0.8f else GlassSpec.TOP_OVERLAY
                            ),
                            Color.Transparent
                        )
                    ),
                    size = Size(size.width, size.height * 0.45f)
                )
                // ٤) اللمعة: شريط بيعبر السطح مرة واحدة وقت الفتح.
                if (plan.sheenMs > 0) {
                    val t = sweep.value
                    if (t < 1f) {
                        val band = sin(PI * t).toFloat() * glass.sheenAlpha
                        if (band > 0.001f) {
                            val x = (-0.35f + 1.7f * t) * size.width
                            drawRect(
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color.Transparent,
                                        p.glassSheen.copy(alpha = if (dark) band * 0.85f else band),
                                        Color.Transparent
                                    ),
                                    start = Offset(x - size.width * 0.30f, 0f),
                                    end = Offset(x + size.width * 0.30f, size.height)
                                ),
                                size = size
                            )
                        }
                    }
                }
                // ٤ب) ليكويد جلاس: لمعة حرف (سبيكولار) في الركن العلوي. الثيم السادس
                // بس، وبتترسم مرة واحدة مع اللوح — مفيش أي حركة مستمرة، فمفيش تكلفة
                // على الفريم في أي جهاز.
                if (glass.liquid) {
                    drawRect(
                        brush = Brush.radialGradient(
                            listOf(
                                p.glassSheen.copy(alpha = if (dark) 0.22f else 0.34f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.28f, 0f),
                            radius = size.width * 0.55f
                        ),
                        size = Size(size.width, size.height * 0.62f)
                    )
                }
                // ٥) خط داخلي غامق في القاع: السُمك.
                drawLine(
                    color = p.glassFoot.copy(
                        alpha = if (dark) GlassSpec.FOOT_ALPHA * 0.5f else GlassSpec.FOOT_ALPHA
                    ),
                    start = Offset(0f, size.height - 1.dp.toPx()),
                    end = Offset(size.width, size.height - 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .drawWithContent {
                drawContent()
                // الحد فوق المحتوى: علوي وبداية بس، وبيخفت للطرف التاني. الحد الأبيض
                // اللي كان حوالين اللوح كله هو اللي كان بيخليه يبان إطار مش حرف.
                val edge = if (dark) glass.edgeAlphaDark else glass.edgeAlphaLight
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0f to p.glassEdge.copy(alpha = edge),
                            0.62f to Color.Transparent,
                            1f to Color.Transparent
                        ),
                        start = if (rtl) Offset(size.width, 0f) else Offset.Zero,
                        end = if (rtl) Offset(0f, size.height) else Offset(size.width, size.height)
                    ),
                    style = Stroke(width = 1.dp.toPx())
                )
            },
        content = content
    )
}

/**
 * حوار زجاجي — نفس الزجاج اللي في الهيكل، مش ستايل تاني (طلبه 28/12 23:43).
 *
 * `AlertDialog` بتاعت Material بتفرش سطح مصمت بلون الثيم، فالحوارات كانت بتبان
 * «أسود مصمت» وسط تطبيق زجاجي. ده بيستخدم [FrostedPanel] نفسه اللي الشريط السفلي
 * والقوائم شغالين بيه.
 *
 * **الحوارات اللي فيها خطر** (مسح ملف، حذف، تأكيد مبلغ) مابتستخدمهوش: الزجاج
 * بيقلل التباين، والقرار الغلط في الحوارات دي بيكلّف. اللي بيستخدمه هو حوارات
 * الاختيار العادية (فتح ملف، إغلاق، بنود الشيت).
 *
 * الحوار نافذة لوحدها، فشجرة التطبيق اللي بيتلقط منها الضباب مافهاش الحوار —
 * يعني اللقطة بتاخد الليسته اللي وراه بالظبط، ومفيش تصوير للحوار نفسه.
 */
@Composable
fun GlassDialog(
    onDismiss: () -> Unit,
    title: @Composable () -> Unit,
    body: @Composable ColumnScope.() -> Unit,
    confirm: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    /**
     * الحوار بيمسح/يحذف/يلغي حاجة. زرار الفعل بياخد لون الخطر بدل الأكسنت —
     * ده اللي بيفرّق بين «كمّل» و«ده بيشيل حاجة». الافتراضي `false`.
     */
    destructive: Boolean = false
) {
    Dialog(onDismissRequest = onDismiss) {
        // `Surface` شفاف بره الزجاج: بوابة S27 بتتأكد إن كل حوار بيفتح على `Surface`
        // بلون اللوحة، والزجاج نفسه هو اللي بيرسم.
        androidx.compose.material3.Surface(
            color = androidx.compose.ui.graphics.Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
        // **الشكل من الثيم.** الأرقام دي هي أرقام الأساسي بالحرف (`dialogChrome()`
        // بترجّعها من غير ما تقرا الثيم)، وأي ثيم تاني بياخد نصف قطره وحشوه وحد
        // الشعرية بتاعه من `SkinShapes` — فالحوار مابيبقاش بشكل قديم فوق شاشة بشكل
        // جديد. الهامش بره الصندوق اللي بيرسم الحد، عشان الحد يقع على حرف اللوح مش
        // على الهامش.
        val chrome = dialogChrome()
        val panelShape = remember(chrome.panelRadius) { RoundedCornerShape(chrome.panelRadius) }
        Box(
            Modifier.fillMaxWidth()
                .padding(horizontal = chrome.outerHorizontal, vertical = chrome.outerVertical)
        ) {
        Box(
            Modifier.fillMaxWidth().drawWithContent {
                drawContent()
                // حد الشعرة فوق اللوح وعلى نفس نصف قطره — نفس مسار الكارت في
                // `ClinicCard`. الأساسي مالوش حد هنا (`hairline = null`)، فمايتغيّرش.
                val hair = chrome.hairline
                if (hair != null) {
                    drawOutline(
                        outline = panelShape.createOutline(size, layoutDirection, this),
                        color = hair,
                        style = Stroke(width = chrome.hairlineWidth.toPx())
                    )
                }
            }
        ) {
        FrostedPanel(
            // **سقف واحد للوح كله، والأزرار برة التمرير.** قبل كده كان السقف على جسم
            // الحوار لوحده بـ٥٥٪ من الشاشة: على خط ٢.٠ نافذة الحوار بتضغط الابن،
            // فالكروت بتتقصّ من فوق و«بعدين» بتقرب من الحرف. اللوح هو اللي بيتحدّد،
            // والجسم بياخد اللي فاضل ويتزحلق جواه.
            modifier.fillMaxWidth()
                .heightIn(max = (LocalConfiguration.current.screenHeightDp * chrome.maxHeightFraction).dp),
            shape = panelShape
        ) {
            Column(Modifier.padding(horizontal = chrome.innerHorizontal, vertical = chrome.innerVertical)) {
                // **العنوان من الثيم.** الوزن والمقاس من خط الثيم والحبر من اللوحة؛
                // في الأساسي `dialogTitleStyle()` بترجّع null فمفيش ستايل بيتفرض.
                val titleStyle = dialogTitleStyle()
                if (titleStyle != null) {
                    CompositionLocalProvider(LocalTextStyle provides titleStyle) { title() }
                } else {
                    title()
                }
                Spacer(Modifier.height(chrome.titleGap))
                // **الجسم بيتحرّك، والأزرار ثابتة.** على خط ٢.٠ حوار «دفعة متعارضة»
                // كان بيطلع برة الشاشة من تحت و«بعدين» ماكانش موجود خالص — مفتاح
                // الخروج من الحوار كان أول اللي بيتقصّ. السقف هنا بيضمن إن الأزرار
                // توصلها دايمًا، والباقي بيتزحلق.
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                ) {
                    body()
                }
                Row(Modifier.fillMaxWidth().padding(top = chrome.buttonGap), horizontalArrangement = Arrangement.End) {
                    // **زرار الفعل بلون أكسنت الثيم.** بنلوّن `primary` جوه الصف ده بس،
                    // فزرار Material اللي جوه الحوار بياخد أكسنت الثيم بدل أكسنت Material،
                    // وحبره أقرا لون من اللوحة عليه. الأساسي: `dialogAccent()` بترجّع null
                    // فالصف زي ما هو بالحرف.
                    val accent = dialogAccent(destructive)
                    if (accent != null) {
                        MaterialTheme(
                            colorScheme = MaterialTheme.colorScheme.copy(
                                primary = accent.fill,
                                onPrimary = accent.ink
                            )
                        ) { confirm() }
                    } else {
                        confirm()
                    }
                }
            }
        }
        }
        }
        }
    }
}

/**
 * بوابة واحدة للحوارات اللي شكلها زي `AlertDialog` بالظبط (`title` / `text` /
 * `confirmButton` / `dismissButton`)، وبترسم بالزجاج.
 *
 * ليه مش تحويل كل حوار لـ[GlassDialog] بإيده: كل حوار في التطبيق مكتوب على شكل
 * `title` / `text` / `confirmButton` / `dismissButton`، وده اللي بيتقرا في كل ملف.
 * لو كل موقع اتعاد كتابته بالمعاملات التانية، كل موقع بيبقى فرصة إن زرار «إلغاء»
 * يضيع أو يتنقل — والحوارات دي فيها مسح ودفع. الشكل واحد هنا ([GlassDialog] هو
 * اللي بيرسم)، واللي بيتغيّر في الموقع سطر واحد: اسم الدالة.
 *
 * `dismissButton` و`confirmButton` بيقعدوا في نفس الصف زي ما ماتيريال بتحطهم:
 * الإلغاء الأول وبعده الفعل.
 */
@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    /**
     * الحوار هدّام (مسح/حذف/إلغاء). بيتحدد في مواقع الحذف بس — مش علامة على كل حوار.
     */
    destructive: Boolean = false
) {
    GlassDialog(
        onDismiss = onDismissRequest,
        title = { title?.invoke() },
        body = { text?.invoke() },
        confirm = {
            dismissButton?.invoke()
            confirmButton()
        },
        modifier = modifier,
        destructive = destructive
    )
}

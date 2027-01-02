package com.drbadr.myclinic.ui

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.drbadr.myclinic.ui.LocalMotionOn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.ui.skins.Bar
import com.drbadr.myclinic.ui.skins.BarLook
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.lookOf
import com.drbadr.myclinic.ui.skins.skinClickable

/*
 * الشريط السفلي للسبعة اللي من الكَتلوج. **الثيم الأساسي مابيعديش من هنا** —
 * شريطه لسه `ClinicBottomBar` بالحرف. شكل بس: نفس التابات ونفس الدوس.
 */

class BarTab(
    val label: String,
    val icon: Int,
    val active: Boolean,
    val onClick: () -> Unit
)

/** `box-shadow: x y blur spread color` — بيترسم برّه الشكل بس، زي CSS. */
private fun DrawScope.boxShadow(
    color: Color,
    radius: Dp,
    x: Dp = 0.dp,
    y: Dp = 0.dp,
    blur: Dp = 0.dp,
    spread: Dp = 0.dp
) {
    // أندرويد ٨ مابيرسمش التمويه على الرسم المسرّع — الوهج يتشال بدل ما يطلع مستطيل مصمت.
    if (blur.value > 0f && Build.VERSION.SDK_INT < 28) return
    val r = minOf(radius.toPx(), size.height / 2f, size.width / 2f)
    val own = Path().apply {
        addRoundRect(
            androidx.compose.ui.geometry.RoundRect(
                0f, 0f, size.width, size.height, androidx.compose.ui.geometry.CornerRadius(r, r)
            )
        )
    }
    val s = spread.toPx()
    val sr = (r + s).coerceAtLeast(0f)
    clipPath(own, ClipOp.Difference) {
        drawIntoCanvas { canvas ->
            val paint = Paint()
            paint.color = color
            if (blur.value > 0f) {
                paint.asFrameworkPaint().maskFilter =
                    BlurMaskFilter(blur.toPx() / 2f, BlurMaskFilter.Blur.NORMAL)
            }
            val left = x.toPx() - s
            val top = y.toPx() - s
            val right = size.width + x.toPx() + s
            val bottom = size.height + y.toPx() + s
            if (right > left && bottom > top) {
                canvas.drawRoundRect(left, top, right, bottom, sr, sr, paint)
            }
        }
    }
}

@Composable
fun ThemedBottomBar(tabs: List<BarTab>, modifier: Modifier = Modifier) {
    val skin = LocalSkin.current
    val id = skin.id
    val p = LocalPalette.current
    val dark = p.bg.luminance() < 0.35f
    val look = lookOf(id, dark)
    // مفيش blur خلف الشريط في أندرويد، فاللون بيتركّب معتم فوق الصفحة
    // عشان الصفوف اللي تحته ماتبانش من خلاله.
    val navBg = look.navBg.compositeOver(p.bg)
    val floating = id == "royal_gold" || id == "glass" || id == "bubbly"

    val radius: Dp = when (id) {
        "royal_gold", "bubbly" -> 99.dp
        "glass" -> 22.dp
        else -> 0.dp
    }
    val shape = when {
        floating -> RoundedCornerShape(radius)
        id == "neon" -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
        else -> RoundedCornerShape(0.dp)
    }
    val swallowTaps = Modifier.pointerInput(Unit) { detectTapGestures { } }

    val surface = when {
        floating -> {
            val side = if (id == "bubbly") 10.dp else 12.dp
            val top = if (id == "bubbly") 4.dp else 6.dp
            val edge = if (id == "glass") Bar.GLASS_EDGE else look.line
            Modifier
                .navigationBarsPadding()
                .padding(start = side, end = side, top = top, bottom = 12.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .testTag("bottom-bar-pill")
                .drawBehind {
                    when (id) {
                        "royal_gold" -> boxShadow(Bar.GOLD_BAR_SHADOW, radius, y = 20.dp, blur = 40.dp, spread = (-30).dp)
                        "glass" -> boxShadow(Bar.GLASS_BAR_SHADOW, radius, y = 20.dp, blur = 40.dp, spread = (-30).dp)
                        else -> boxShadow(Bar.BUBBLY_BAR_SHADOW, radius, y = 6.dp, spread = (-2).dp)
                    }
                }
                .clip(shape)
                .background(navBg)
                .border(1.dp, edge, shape)
                .then(swallowTaps)
                .padding(
                    horizontal = if (id == "bubbly") 11.dp else 9.dp,
                    vertical = if (id == "bubbly") 8.dp else 7.dp
                )
        }
        else -> Modifier
            .fillMaxWidth()
            // الثيمات الملزوقة: الشريط ياخد المساحة المحفوظة (١٠٤dp) كلها. قبل كده
            // كان بياخد ارتفاع محتواه بس (~٦٤dp) والفرق كان فراغ فوقه.
            .fillMaxHeight()
            .testTag("bottom-bar-pill")
            .drawBehind {
                if (id == "neon") {
                    boxShadow(Bar.NEON_BAR_SHADOW, 6.dp, y = (-1).dp, blur = 24.dp, spread = (-8).dp)
                }
            }
            .clip(shape)
            .background(navBg)
            .drawBehind {
                val w = (if (id == "brutal") 2.dp else 1.dp).toPx()
                val c = when (id) {
                    "neon" -> Bar.NEON_BAR_LINE
                    else -> look.line
                }
                if (id == "neon") {
                    clipRect(bottom = 6.dp.toPx()) {
                        val r = 6.dp.toPx()
                        drawRoundRect(
                            c,
                            topLeft = Offset(w / 2f, w / 2f),
                            size = Size(size.width - w, size.height),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
                            style = Stroke(w)
                        )
                    }
                } else {
                    drawLine(c, Offset(0f, w / 2f), Offset(size.width, w / 2f), w)
                }
            }
            .then(swallowTaps)
            .navigationBarsPadding()
            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 10.dp)
    }

    Box(modifier.fillMaxWidth().height(104.dp)) {
        // نفس المساحة اللي الشريط القديم كان بياخدها، فمفيش حجز محتوى اتغيّر.
        Box(Modifier.fillMaxWidth().navigationBarsPadding().height(104.dp))
        Box(surface.align(Alignment.BottomCenter)) {
            TabsRow(tabs, id, look, dark)
        }
    }
}

@Composable
private fun TabsRow(tabs: List<BarTab>, id: String, look: BarLook, dark: Boolean) {
    val size = LocalSkin.current.bar.labelSp.sp
    BoxWithConstraints(Modifier.fillMaxWidth().testTag("bottom-bar")) {
        // مع الخط الكبير: لو أي كلمة مابتدخلش في خليتها، المختار بس بيفضل بكلمته.
        val measurer = rememberTextMeasurer()
        val cellPx = with(LocalDensity.current) { ((maxWidth - 2.dp * (tabs.size - 1)) / tabs.size).toPx() }
        // بنقيس بخط الثيم نفسه.
        val measureStyle = androidx.compose.material3.LocalTextStyle.current
            .copy(fontSize = size, fontWeight = FontWeight.Bold)
        val allFit = tabs.all {
            measurer.measure(
                AnnotatedString(it.label),
                measureStyle,
                maxLines = 1, softWrap = false
            ).size.width <= cellPx
        }
        // **مؤشر واحد بيتحرك بين التابات** (طلب الدكتور ٢/١: «الزجاج بيتحرك مش بيختفي
        // ويظهر»). الخلفية كانت بتترسم جوه كل تاب (`selectedShape`)، فبتقطع. دلوقتي
        // بتترسم مرة واحدة ورا الصف وبتتزحزح بالـoffset، بنفس شكل الثيم بالحرف —
        // التصميم ماتغيّرش، الحركة بس.
        //
        // في حالة الخط الكبير (التاب المختار بياخد وزن ٢ والكلام بيبان) الخلايا مش
        // متساوية، فالزحزحة مش هتبقى صح — بنرجع لرسم الخلفية جوه التاب زي الأول.
        val motionOn = LocalMotionOn.current
        var cellH by remember { mutableStateOf(0) }
        val idx = tabs.indexOfFirst { it.active }.coerceAtLeast(0)
        // **القيمة مابتتقراش في الـbody** (٢/١): `animateFloatAsState` كانت بتتقرا أثناء
        // الـcomposition، فكل فريم بيعمل recomposition للشريط كله ويعيد قياس اللابلات —
        // ده تقطيع حقيقي. دلوقتي `Animatable` + `graphicsLayer` بترجمها لـtranslationX
        // جوه طبقة الرسم، فمفيش أي قراية في الـbody.
        val pos = remember { Animatable(idx.toFloat()) }
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        LaunchedEffect(idx, tabs.size, motionOn) {
            if (motionOn) pos.animateTo(idx.toFloat(), tween(durationMillis = 260))
            else pos.snapTo(idx.toFloat())
        }
        val uniformCell = if (tabs.isEmpty()) 0.dp else (maxWidth - 2.dp * (tabs.size - 1)) / tabs.size
        val useSlider = allFit && cellH > 0 && tabs.size > 1
        if (useSlider) {
            val cornerSlider: Dp = when (id) {
                "royal_gold", "bubbly" -> 99.dp
                "glass" -> 16.dp
                "brutal" -> 2.dp
                "minimal" -> 10.dp
                "neon" -> 6.dp
                else -> 14.dp
            }
            // المؤشر بعرض خلية واحدة، وبيتحرك بمقدار عرضه هو: مركزه بيطابق مركز أي
            // تاب مهما كان طول اللابل. الإزاحة جوه `graphicsLayer` — طبقة الرسم بس.
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .width(uniformCell)
                    .height(with(LocalDensity.current) { cellH.toDp() })
                    .graphicsLayer {
                        val dir = if (rtl) -1f else 1f
                        translationX = dir * pos.value * (size.width + with(density) { 2.dp.toPx() })
                    }
                    .then(selectedShape(id, cornerSlider, dark))
                    .clip(RoundedCornerShape(if (id == "neon") 0.dp else cornerSlider))
            )
        }
        Row(
            Modifier.fillMaxWidth().align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val showLabel = allFit || tab.active
                val weight = if (!allFit && tab.active) 2f else 1f
                val on = tab.active
                val ink = if (on) look.selected else look.ink
                val corner: Dp = when (id) {
                    "royal_gold", "bubbly" -> 99.dp
                    "glass" -> 16.dp
                    "brutal" -> 2.dp
                    "minimal" -> 10.dp
                    "neon" -> 6.dp
                    else -> 14.dp
                }
                Box(
                    Modifier
                        .weight(weight)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .onSizeChanged { if (cellH == 0) cellH = it.height }
                            .then(if (on && !useSlider) selectedShape(id, corner, dark) else Modifier)
                            .clip(RoundedCornerShape(if (id == "neon") 0.dp else corner))
                            .skinClickable { tab.onClick() }
                            .padding(start = 2.dp, end = 2.dp, top = 6.dp, bottom = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        LineIcon(
                            tab.icon, LocalSkin.current.icons.sizeDp, ink,
                            if (showLabel) null else tab.label, selected = on
                        )
                        if (showLabel) {
                            Text(
                                tab.label,
                                color = ink,
                                fontSize = size,
                                lineHeight = size * 1.4f,
                                fontWeight = if (on) FontWeight.Bold else FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = androidx.compose.material3.LocalTextStyle.current.copy(
                                    shadow = if (on && id == "neon")
                                        Shadow(Bar.NEON_LABEL_GLOW, Offset.Zero, 10f * LocalDensity.current.density)
                                    else null
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/** خلفية التاب المختار لكل ثيم. الأساسي والهادي: لون الحبر بس، من غير خلفية. */
private fun selectedShape(id: String, corner: Dp, dark: Boolean): Modifier = when (id) {
    // دايرة/حباية مرجاني مصمتة حوالين الأيقونة والاسم، بشفة `0 4px 0 -1px`.
    "bubbly" -> Modifier
        .drawBehind { boxShadow(Bar.BUBBLY_LIP, corner, y = 4.dp, spread = (-1).dp) }
        .background(Bar.BUBBLY_ACCENT, RoundedCornerShape(corner))
    // مربع أصفر بحد وظل.
    "brutal" -> {
        val line = lookOf("brutal", dark).line
        Modifier
            // `translate(-1px, -1px)` في الكَتلوج.
            .absoluteOffset(x = (-1).dp, y = (-1).dp)
            .drawBehind { boxShadow(line, corner, x = 2.dp, y = 2.dp) }
            .background(Bar.BRUTAL_YELLOW, RoundedCornerShape(corner))
            .border(2.dp, line, RoundedCornerShape(corner))
    }
    // خط تحت وتوهج.
    "neon" -> Modifier.drawBehind {
        val accent = Bar.NEON_ACCENT
        val h = 2.dp.toPx()
        val left = size.width * 0.22f
        val top = size.height
        val w = size.width * 0.56f
        if (Build.VERSION.SDK_INT >= 28) {
            drawIntoCanvas { canvas ->
                val glow = Paint()
                glow.color = accent
                glow.asFrameworkPaint().maskFilter = BlurMaskFilter(5.dp.toPx(), BlurMaskFilter.Blur.NORMAL)
                val s = 1.dp.toPx()
                canvas.drawRect(left - s, top - s, left + w + s, top + h + s, glow)
            }
        }
        drawRect(accent, Offset(left, top), Size(w, h))
    }
    // هالة من فوق + حلقة جوه + وهج برّه.
    "royal_gold" -> Modifier
        .drawBehind {
            val accent = Bar.GOLD_ACCENT
            boxShadow(accent, corner, blur = 22.dp, spread = (-8).dp)
            val r = minOf(size.height / 2f, size.width / 2f)
            val pill = Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        0f, 0f, size.width, size.height, androidx.compose.ui.geometry.CornerRadius(r, r)
                    )
                )
            }
            clipPath(pill) {
                // `radial-gradient(120% 100% at 50% 0%, …)` = بيضاوي: دايرة متمدودة أفقيًا.
                val sx = size.width * 1.2f / size.height
                val center = Offset(size.width / 2f, 0f)
                withTransform({ scale(sx, 1f, center) }) {
                    drawRect(
                        brush = Brush.radialGradient(
                            0f to accent.copy(alpha = 0.26f),
                            0.75f to Color.Transparent,
                            center = center,
                            radius = size.height
                        ),
                        topLeft = Offset(center.x - size.width / (2f * sx), 0f),
                        size = Size(size.width / sx, size.height)
                    )
                }
            }
        }
        .border(1.dp, Bar.GOLD_RING, RoundedCornerShape(corner))
    "glass" -> Modifier
        .background(Bar.GLASS_ON, RoundedCornerShape(corner))
        .border(1.dp, Bar.GLASS_RING, RoundedCornerShape(corner))
    else -> Modifier
}

package com.drbadr.myclinic.ui.themed

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.LineIcon
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.Skins
import com.drbadr.myclinic.ui.skins.skinClickable
import kotlin.math.max

/**
 * شاشة «الثيمات» — نسخة مثيمة، ملف جديد لوحده.
 *
 * كل رقم هنا من مواصفة الثيمات (`theme-design-spec`) أو من CSS النموذج
 * (`clinic-themes-prototype.html`: `.theme-card` / `.proto.mini` / `.body`)، والمرجع
 * البصري هو الصور الاثنتا عشرة (٦ ثيمات × داكن/فاتح). **مفيش رقم من الدماغ.**
 *
 * - **ستة ثيمات بس**: `Skins.ALL` ناقص `default`. «أساسي» بيفضل على شكله الحالي
 *   ومابيتعرضش هنا (قرار الدكتور).
 * - **الوظيفة زي ما هي**: دوسة على كارت = `state.skinId = item.id`، نفس اللي
 *   `ThemeCard` بيعمله بالحرف. الشكل بس هو اللي اتغيّر.
 * - **البيانات من التطبيق**: `Skins.ALL` و`state.skinId`. مفيش ثيم مكتوب بالإيد هنا.
 * - **الخطوط بـdp**: [fs] بتحوّل dp لـsp بنسبة الجهاز، فتكبير خط النظام مايكسرش الكروت.
 * - **مفيش `Color(0x…)`**: كل لون من `LocalPalette` أو من بالِت الثيم اللي في المعاينة.
 * - **الشكل من عقد التوكنات** (نفس شغل الرئيسية المثيمة، `96082ebb` و`b60031fb`):
 *   حافة الكارت من `SkinShapes.card`، سُمكه من `borderWidth`، لونه من `hairline`،
 *   ظله من `Skin.cardShadow` (+`CardStyle.HARD` للظل الصلب)، وخط الإضاءة من
 *   `SkinGlass.cardTopLine`. المعاينة المصغّرة بتاخد حافة زرها من `SkinShapes.button`.
 *
 * ## اللي اتصمّم من النموذج نفسه
 * الكارت: حشو 9، مسافة 11 بين المعاينة والنص، معاينة 92×92، ظل الكارت من
 * `cardStyle` (زجاج = ظل ناعم، مسطح = مفيش، جريء = ظل صلب بإزاحة 5)، وحلقة
 * `accent@45%` حوالين الكارت المختار + علامة صح 18 في الركن.
 * المعاينة المصغّرة: `.proto.mini` بالحرف — شريط 9/5/9، كارت داخلي بحشو 5،
 * شريط سفلي 16 بأربع نقط ونقطة مختارة بلون الأكسنت.
 */
@Composable
fun ThemedThemePickerScreen(
    state: AppState,
    skin: Skin = LocalSkin.current,
    onBack: () -> Unit = { state.back() }
) {
    val p = LocalPalette.current
    // نفس قياس الليل اللي في `Shell.kt` و`Glass.kt`: خلفية أقل من ٠٫٣٥ سطوع = وضع ليلي.
    val dark = p.bg.luminance() < 0.35f
    // الستة: كل القايمة ناقص الافتراضي. مفيش عدد مكتوب ومفيش معرّف مكتوب.
    val themes = remember { Skins.ALL.filter { it.id != Skins.DEFAULT_ID } }

    // جسم الشاشة من التوكن (`SkinShapes.body*`): 12/14/20 ومسافة 12، و«هادي» 16/16/22
    // ومسافة 16 — جوه السكين نفسه، فمفيش شرط على اسم الثيم ولا على `cardStyle` هنا.
    val side = skin.shapes.bodySide
    val top = skin.shapes.bodyTop
    val bottom = skin.shapes.bodyBottom
    val gap = skin.shapes.bodyGap

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberKeptScroll("themed:themes:1"))
            // حجز الشريط السفلي العائم: من غيره آخر كارت بيتقصّ تحته.
            .screenBottomInset()
            .padding(start = side, end = side, top = top, bottom = bottom),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        ThemeHead(themes.size, onBack)
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            themes.forEach { item ->
                ThemeCardRow(
                    item = item,
                    current = skin,
                    dark = dark,
                    selected = item.id == state.skinId
                ) {
                    // نفس سطر الشاشة الحالية بالحرف (`ThemeCard` → `SkinChoice`).
                    state.skinId = item.id
                }
            }
        }
    }
}

/** رأس الشاشة: زر رجوع دايرة 34، والعنوان 19/700، وسطر «٦ ثيمات · معاينة حية» 11.5. */
@Composable
private fun ThemeHead(count: Int, onBack: () -> Unit) {
    val p = LocalPalette.current
    val shapes = LocalSkin.current.shapes
    Row(
        Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // `.screen-head .icon-btn`: دايرة 34 بحد الكارت وخلفية السطح.
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(p.surface)
                .border(shapes.borderWidth, p.line, CircleShape)
                .skinClickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            LineIcon(R.drawable.ic_back, 20, p.muted, desc = "رجوع")
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "الثيمات",
                style = TextStyle(fontSize = fs(19f), fontWeight = FontWeight.Bold, color = p.text)
            )
            Text(
                "$count ثيمات · معاينة حية",
                style = TextStyle(fontSize = fs(11.5f), color = p.muted)
            )
        }
    }
}

/**
 * كارت ثيم واحد.
 *
 * الشكل (`.theme-card`): حشو 9، مسافة 11، نصف القطر من الثيم الحالي، خلفية `surface`،
 * حد الثيم، والظل من مادة الثيم (`cardStyle`). المختار: حد بلون الأكسنت + حلقة
 * `accent@45%` عرض 2 **برّه** الحد + علامة صح 18 في الركن العلوي.
 */
@Composable
private fun ThemeCardRow(
    item: Skin,
    current: Skin,
    dark: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    val shapes = current.shapes
    val radius = shapes.card
    val shape = RoundedCornerShape(radius)
    val hair = if (dark) (shapes.hairlineDark ?: shapes.hairline) else shapes.hairline
    val borderColor = if (selected) p.accent else (hair ?: p.line)
    // الظل كله من `Skin.cardShadow`: ارتفاعه ولونه. `null` = مفيش ظل (هادي)،
    // و`CardStyle.HARD` = ظل صلب بإزاحة من غير تمويه (جريء).
    val cardShadow = current.cardShadow
    val hard = cardShadow != null && current.cardStyle == CardStyle.HARD
    val soft = cardShadow != null && !hard
    val shadowColor = cardShadow?.color ?: p.glassShadow
    val hardShadow = cardShadow?.color ?: p.line
    val hardOffY = (cardShadow?.offsetY ?: 0).dp
    val hardOffX = (cardShadow?.offsetX ?: 0).dp

    Box(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                // ظل صلب بإزاحة (جريء): مستطيل مدوّر بلون الحد، من غير أي تمويه.
                if (hard) {
                    val offX = hardOffX.toPx()
                    val offY = hardOffY.toPx()
                    drawRoundRect(
                        color = hardShadow,
                        topLeft = Offset(offX, offY),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(radius.toPx(), radius.toPx())
                    )
                }
                // حلقة المختار: 2dp **كلها برّه** الحد، زي `box-shadow: 0 0 0 2px`.
                if (selected) {
                    val w = 2.dp.toPx()
                    drawRoundRect(
                        color = p.accent.copy(alpha = 0.45f),
                        topLeft = Offset(-w / 2f, -w / 2f),
                        size = Size(size.width + w, size.height + w),
                        cornerRadius = CornerRadius(radius.toPx() + w / 2f, radius.toPx() + w / 2f),
                        style = Stroke(width = w)
                    )
                }
            }
            .then(
                if (soft && cardShadow != null) Modifier.shadow(
                    elevation = cardShadow.blur.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = shadowColor,
                    spotColor = shadowColor
                ) else Modifier
            )
            .clip(shape)
            // شفافية سطح الكارت من الثيم (`Skin.cardFillAlpha`) — ٠٫٣٠ للأساسي.
            .background(if (dark) p.surface.copy(alpha = p.surface.alpha * current.cardFillAlpha) else p.surface)
            // خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`) — زي الرئيسية.
            .then(
                current.glass.cardTopLine?.let { ink ->
                    Modifier.drawBehind {
                        drawRect(ink, topLeft = Offset.Zero, size = Size(size.width, 1.dp.toPx()))
                    }
                } ?: Modifier
            )
            // الحد ما بيتغيّرش سُمكه مع الاختيار — النموذج بيغيّر لونه بس وبيزيد الحلقة.
            .border(shapes.borderWidth, borderColor, shape)
            .skinClickable(onClick = onClick)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            ThemeMini(item, dark)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    item.label,
                    style = TextStyle(fontSize = fs(13f), fontWeight = FontWeight.Bold, color = p.text),
                    maxLines = 1
                )
                Text(
                    latinOf(item).uppercase(),
                    style = TextStyle(
                        fontSize = fs(9.5f),
                        letterSpacing = 0.4.sp,
                        color = p.accent
                    ),
                    maxLines = 1
                )
                Text(
                    noteOf(item),
                    style = TextStyle(fontSize = fs(10.5f), lineHeight = fs(14.2f), color = p.muted),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        if (selected) {
            // `.theme-check`: دايرة 18 بلون الأكسنت، حواليها حلقة 2 بلون سطح الكارت،
            // في الركن العلوي (٥ من الحد، والحلقة بتطلع ٢ برّه فالمسافة ٣).
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(p.surface),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.size(18.dp).clip(CircleShape).background(p.accent),
                    contentAlignment = Alignment.Center
                ) {
                    LineIcon(R.drawable.ic_check, 14, p.onFill, desc = "مختار")
                }
            }
        }
    }
}

/**
 * المعاينة الحية المصغّرة — `.proto.mini` بالنموذج نفسه.
 *
 * 92×92، حشو 7، نصف قطر 10، خلفية الثيم وتوهّجه، وحد `line`. جواها بالترتيب:
 * شريط علوي (نقطة/خط/نقطة)، كارت (عنوان/سطر/زر أكسنت)، وشريط سفلي بأربع نقط
 * واحدة منهم مختارة. كل الألوان من بالِت **الثيم اللي بتعاينه**، والشكل من أشكاله.
 */
@Composable
private fun ThemeMini(target: Skin, dark: Boolean) {
    val tp: Palette = if (dark) target.dark else target.light
    val glow = target.bgGlow
    val glowColor = if (dark) glow?.colorDark else glow?.colorLight
    val cardRadius = target.shapes.card * 0.45f
    // نصف قطر الزر من توكنه (`SkinShapes.button`) — الحقل بقى موجود في العقد (85a0a54fe)،
    // فمفيش داعي نستعير `chip` زي الأول. المقاس × 0.4 لأنه معاينة 92dp مش زر حقيقي.
    val btnRadius = target.shapes.button * 0.4f
    val navBg = (if (dark) (target.barBgDark ?: target.barBg) else target.barBg) ?: tp.surface2
    // إطار المعاينة 10dp: مقاس `.proto.mini` في النموذج نفسه، ومفيش له توكن في
    // `SkinShapes` — سايبه بالرقم بدل ما أخترع واحد (وقرار «أساسي» ميتلمسش).
    // ونفس الكلام على حدود المعاينة جوه (1dp): دي رسمة مصغّرة مش كارت حقيقي، وسُمك
    // حدودها من النموذج (`.proto.mini` بيحدد 1px لكل حاجة جواه).
    val miniShape = RoundedCornerShape(10.dp)
    val ink = tp.text

    Box(
        Modifier
            .size(92.dp)
            .clip(miniShape)
            .background(tp.bg)
            .drawBehind {
                // توهّج الخلفية (radial-gradient) — من `SkinGlow`، ومفيش لو الثيم مابيقولهوش.
                if (glow != null && glowColor != null) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor, Color.Transparent),
                            center = Offset(
                                size.width * glow.centerXPct,
                                size.height * glow.centerYPct
                            ),
                            radius = (glow.radiusPct * max(size.width, size.height)).coerceAtLeast(1f)
                        )
                    )
                }
            }
            .border(1.dp, tp.line, miniShape)
    ) {
        Column(
            Modifier.fillMaxSize().padding(7.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // الشريط العلوي: نقطة 9 · خط 5 · نقطة 9
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MiniDot(tp)
                Box(
                    Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(ink.copy(alpha = 0.25f))
                )
                MiniDot(tp)
            }
            // الكارت: عنوان 60٪ · سطر 85٪ · زر 42٪
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(cardRadius))
                    .background(tp.surface)
                    .border(1.dp, tp.line, RoundedCornerShape(cardRadius))
                    .padding(5.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    Modifier.fillMaxWidth(0.6f).height(5.dp)
                        .clip(RoundedCornerShape(2.dp)).background(ink.copy(alpha = 0.55f))
                )
                Box(
                    Modifier.fillMaxWidth(0.85f).height(4.dp)
                        .clip(RoundedCornerShape(2.dp)).background(ink.copy(alpha = 0.2f))
                )
                Box(
                    Modifier.padding(top = 2.dp).fillMaxWidth(0.42f).height(9.dp)
                        .clip(RoundedCornerShape(btnRadius)).background(tp.accent)
                )
            }
            // الشريط السفلي: 16 ارتفاع، أربع نقط، التانية مختارة.
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .clip(RoundedCornerShape(btnRadius))
                    .background(navBg)
                    .border(1.dp, tp.line, RoundedCornerShape(btnRadius))
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                repeat(4) { i ->
                    val on = i == 1
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(if (on) CircleShape else RoundedCornerShape(2.dp))
                            .background(if (on) tp.accent else tp.muted.copy(alpha = 0.45f))
                    )
                }
            }
        }
    }
}

/** نقطة الشريط العلوي في المعاينة: 9×9 بلون السطح ٣ وحد `line`. */
@Composable
private fun MiniDot(p: Palette) {
    // السطح ٣ مش موجود في `Palette`، فأقرب توكن ليه هو `surface2`.
    Box(Modifier.size(9.dp).clip(CircleShape).background(p.surface2).border(1.dp, p.line, CircleShape))
}

/**
 * مقاس خط بالـdp — مش sp.
 *
 * `dp.toSp()` بيرجع sp بنسبة خط الجهاز، فالنتيجة على الشاشة هي نفس الـdp بالظبط،
 * وتكبير خط النظام مايكبّرش الكارت ولا يقطع الاسم (قاعدة العقد).
 */
@Composable
private fun fs(dp: Float): TextUnit = with(LocalDensity.current) { dp.dp.toSp() }

/**
 * الاسم اللاتيني تحت اسم الثيم — من النموذج (`THEMES[].latin`) بالحرف.
 * `Skin` مافيهوش حقل لاتيني، فأي ثيم جديد بياخد معرّفه بحروف كبيرة.
 */
private fun latinOf(skin: Skin): String = when (skin.id) {
    "royal_gold" -> "Royal Gold"
    "glass" -> "Glass"
    "bubbly" -> "Bubbly"
    "neon" -> "Neon"
    "minimal" -> "Minimal"
    "brutal" -> "Neo-Brutalism"
    else -> skin.id.replace('_', ' ').uppercase()
}

/**
 * سطر الوصف تحت الاسم — من النموذج (`THEMES[].note`) بالحرف.
 * `Skin` مافيهوش حقل وصف، وأي ثيم جديد بيطلع من غير سطر وصف بدل ما نخترع واحد.
 */
private fun noteOf(skin: Skin): String = when (skin.id) {
    "royal_gold" -> "أسود ولمعة ذهبية، كبسولات وحواف مضيئة"
    "glass" -> "كروت شفافة بتدرّج أزرق وبنفسجي"
    "bubbly" -> "كبسولات مرجاني وأصفر ونعناعي"
    "neon" -> "أسود مع سماوي وفوشيا، زوايا حادة"
    "minimal" -> "بيج وزيتوني، مساحات واسعة وخطوط رفيعة"
    "brutal" -> "ألوان صريحة وحدود سوداء وظلال صلبة"
    else -> ""
}

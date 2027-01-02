package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «ذهبي ملكي» (royal_gold).
 *
 * **مولّد من مواصفة التصميم** (`theme-design-spec.md`، الملحق JSON) — مش مكتوب بالإيد.
 * كل قيمة هنا مأخوذة من التوكن اللي نفس الاسم؛ اللي مش في المواصفة (أخضر التحذير،
 * سطح الزجاج) متحسوب من توكن موجود، ومكتوب جنبه إنه محسوب.
 */
val RoyalGoldSkin = Skin(
    id = "royal_gold",
    label = "ذهبي ملكي",
    light = Palette(
        bg = Color(0xFFF6F1E7), surface = Color(0xFFFFFDF7), surface2 = Color(0xFFF6F1E7),
        text = Color(0xFF201C12), muted = Color(0xFF6B6355), line = Color(0x3DA67C1F),
        primary = Color(0xFFE0B85C), primaryDark = Color(0xFFB8974B), primaryWeak = Color(0xFFF3E9D4),
        accent = Color(0xFFE0B85C), accentWeak = Color(0xFFF4EBD9), accentLine = Color(0x94C0973A),
        danger = Color(0xFFD9534F), dangerWeak = Color(0xFFF2DBD2),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFFF6E9D1),
        ok = Color(0xFF2FA36B), okWeak = Color(0xFFDAE6D6),
        info = Color(0xFFC79A3F), infoWeak = Color(0xFFEFE5CF),
        onFill = Color(0xFF14120C), onHeader = Color(0xFFF6F1E7), glassVeil = Color(0xFFFFFDF7), iconInk = Color(0xFF201C12),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    dark = Palette(
        bg = Color(0xFF0A0A0C), surface = Color(0xFF1B1A22), surface2 = Color(0xFF25242C),
        text = Color(0xFFF6F1E7), muted = Color(0xFFB3ACA1), line = Color(0x38E0B85C),
        primary = Color(0xFFE0B85C), primaryDark = Color(0xFFB8974B), primaryWeak = Color(0xFF282217),
        accent = Color(0xFFE0B85C), accentWeak = Color(0xFF1F1B14), accentLine = Color(0x92E0B85C),
        danger = Color(0xFFD9534F), dangerWeak = Color(0xFF271415),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFF2B2215),
        ok = Color(0xFF2FA36B), okWeak = Color(0xFF0F1F19),
        info = Color(0xFFC79A3F), infoWeak = Color(0xFF241E13),
        onFill = Color(0xFF14120C), onHeader = Color(0xFFF6F1E7), glassVeil = Color(0xFF121116), iconInk = Color(0xFFF6F1E7),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    shapes = SkinShapes(
        card = 22.dp, button = 99.dp, chip = 999.dp,
        bar = 999.dp, barItem = 499.dp,
        borderWidth = 1.dp, cardPadding = 13.dp,
        bodyTop = 12.dp, bodySide = 14.dp, bodyBottom = 84.dp, bodyGap = 12.dp,
        // النموذج ٢٢–٢٤٪ — كان ٥٧٪.
        hairline = Color(0x3BE0B85C)
    ),
    cardStyle = CardStyle.GLASS,
    motion = SkinMotion(
        screenMs = 320, slideDp = 30, cardScale = 0.94f,
        press = PressStyle.SCALE, pressScale = 0.97f, dipDp = 0,
        tabSpringDamping = 0.72f, tabSpringStiffness = 1100f
    ),
    glass = SkinGlass(
        strength = 1f, sheenMs = 200, sheenAlpha = 0.16f,
        edgeAlphaLight = 0.45f, edgeAlphaDark = 0.28f,
        shadowDp = 22, shadowAlpha = 0.26f, cardTopLine = Color(0x0FFFFFFF)
    ),
    bar = SkinBarColors(
        labelSp = 9.5f,
        // هالة التاب النشط من النموذج (`.t-gold .tab.is-on`)، بلون الأكسنت الذهبي
        // `E0B85C` — نفس اللون اللي في `--accent` بتاع الثيم.
        halo = Color(0xFFE0B85C),
        pill = Color(0xFF8F6F20), footLine = Color(0xFF7A5C15),
        iconInkLight = Color(0xFFA67C1F), labelInkLight = Color(0xFF7F6119),
        activePill = Color(0xFF1F1B14), activePillInk = Color(0xFFE0B85C),
        activePillBorder = Color(0xFFE0B85C), pillFill = Color(0xF0F6F1E7), pillFillDark = Color(0xFF121116)
    ),
    hero = SkinHero(
        start = Color(0xFFF3E3B8), mid = Color(0xFFE0B85C), end = Color(0xFFC79A3F),
        onHero = Color(0xFF14120C),
        dateInk = Color(0xFF14120C),
        angleDeg = 120.0f, border = Color(0x47FFFFFF), borderWidthDp = 1f, sheenAlpha = 0.18f, radiusDp = 22,
        shadow = Color(0x0FE0B85C)
    ),
    heroDark = SkinHero(
        start = Color(0xFFF3E3B8), mid = Color(0xFFE0B85C), end = Color(0xFFC79A3F),
        onHero = Color(0xFF14120C),
        dateInk = Color(0xFF14120C),
        angleDeg = 120.0f, border = Color(0x47FFFFFF), borderWidthDp = 1f, sheenAlpha = 0.18f, radiusDp = 22,
        shadow = Color(0x0FE0B85C)
    ),
    heroButton = SkinButton(
        bg = Color(0xFF121116),
        ink = Color(0xFFE0B85C),
        border = null, shadow = Color(0x0FE0B85C)
    ),
    // النموذج: `--card-shadow` للنهار و`[data-mode=dark]` لليل — الأرقام منقولة بالحرف.
    cardShadow = SkinShadow(0, 12, 30, -26, Color(0xB3A67C1F)),
    cardShadowDark = SkinShadow(0, 22, 40, -30, Color(0x80E0B85C), ring = Color(0x0FE0B85C)),
    button = SkinButton(bg = Color(0xFFE0B85C), ink = Color(0xFF14120C), border = null, shadow = Color(0x59E0B85C), shadowKind = ButtonShadowKind.GLOW, shadowDp = 22),
    cardFillAlpha = 1f,
    // `.t-gold[data-mode=dark] .chip-ok/.chip-wait`: شفاف بحد ذهبي ٤٥٪ وحبر ذهبي.
    chips = SkinChips(
        okFill = Color.Transparent, okLine = Color(0x73E0B85C), okInk = Color(0xFFE0B85C),
        waitFill = Color.Transparent, waitLine = Color(0x73E0B85C), waitInk = Color(0xFFE0B85C)
    ),
    ghostButton = SkinButton(bg = Color(0x1FE0B85C), ink = Color(0xFFE0B85C), border = Color(0x4DE0B85C), shadow = null),
    // النموذج: `at 50% -20%`, rx 120% ry 60%, وقفة ٦٢٪. كان `at 50% 12%` بنسبة
    // ٧٠٪/٧٠٪ وخفوت ١٠٠٪ — يعني توهج دايرة في وسط الشاشة مش موجود في النموذج.
    bgGlow = SkinGlow(
        colorLight = Color(0x59E0B85C), colorDark = Color(0x2EE0B85C),
        centerXPct = 0.50f, centerYPct = -0.20f,
        radiusPct = 1.20f, radiusYPct = 0.60f, stopPct = 0.62f
    ),
    barBg = Color(0xE60A0A0C), barBgDark = Color(0xF0121116),
    easing = SkinEasing(0.33f, 1f, 0.68f, 1f),
    icons = SkinIcons(sizeDp = 22, set = IconSet.OUTLINE, selectedRotationDeg = 6f),
    fontKey = "readexpro"
)


package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «مرح» (bubbly).
 *
 * **مولّد من مواصفة التصميم** (`theme-design-spec.md`، الملحق JSON) — مش مكتوب بالإيد.
 * كل قيمة هنا مأخوذة من التوكن اللي نفس الاسم؛ اللي مش في المواصفة (أخضر التحذير،
 * سطح الزجاج) متحسوب من توكن موجود، ومكتوب جنبه إنه محسوب.
 */
val BubblySkin = Skin(
    id = "bubbly",
    label = "مرح",
    light = Palette(
        bg = Color(0xFFFFF7F0), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFFFF3E9),
        text = Color(0xFF3A231D), muted = Color(0xFF8A6A5F), line = Color(0x29FF6B57),
        primary = Color(0xFFFF6B57), primaryDark = Color(0xFFD15847), primaryWeak = Color(0xFFFFE3DB),
        accent = Color(0xFFFF6B57), accentWeak = Color(0xFFFFE9E1), accentLine = Color(0x89FF6B57),
        danger = Color(0xFFFF5A5A), dangerWeak = Color(0xFFFFE1DB),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFFFEEED9),
        ok = Color(0xFF2FBF71), okWeak = Color(0xFFE2EFDE),
        info = Color(0xFF4FD1B5), infoWeak = Color(0xFFE6F2E8),
        onFill = Color(0xFFFFFFFF), onHeader = Color(0xFFFFF3F0), glassVeil = Color(0xFFFFFFFF), iconInk = Color(0xFF3A231D),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    dark = Palette(
        bg = Color(0xFF221627), surface = Color(0xFF392742), surface2 = Color(0xFF382540),
        text = Color(0xFFFFF3F0), muted = Color(0xFFC3A9BD), line = Color(0x2EFFC94A),
        primary = Color(0xFFFF6B57), primaryDark = Color(0xFFD15847), primaryWeak = Color(0xFF41222E),
        accent = Color(0xFFFF6B57), accentWeak = Color(0xFF381E2C), accentLine = Color(0x8CFF9F50),
        danger = Color(0xFFFF5A5A), dangerWeak = Color(0xFF41202E),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFF402C2C),
        ok = Color(0xFF2FBF71), okWeak = Color(0xFF242E31),
        info = Color(0xFF4FD1B5), infoWeak = Color(0xFF28303B),
        onFill = Color(0xFFFFFFFF), onHeader = Color(0xFFFFF3F0), glassVeil = Color(0xFF2E1F35), iconInk = Color(0xFFFFF3F0),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    shapes = SkinShapes(
        card = 26.dp, button = 999.dp, chip = 999.dp,
        bar = 999.dp, barItem = 499.dp,
        borderWidth = 1.dp, cardPadding = 13.dp,
        bodyTop = 12.dp, bodySide = 14.dp, bodyBottom = 84.dp, bodyGap = 12.dp,
        // النموذج `rgba(255,107,87,.16)` — كان ٥٥٪ فالكروت كانت بتقرا «إطار» مش «شعرة».
        hairline = Color(0x29FF6B57)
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
        shadowDp = 4, shadowAlpha = 0.26f
    ),
    bar = SkinBarColors(
        labelSp = 9.5f,
        // النموذج: التاب المفتوح **تعبئة أكسنت وأيقونة بيضا** — كان معكوس
        // (خلفية غامقة وأيقونة أكسنت).
        pill = Color(0x33FF6B57), footLine = Color(0x29FF6B57),
        iconInkLight = Color(0xFF3A231D), labelInkLight = Color(0xFF3A231D),
        activePill = Color(0xFFFF6B57), activePillInk = Color(0xFFFFFFFF),
        activePillBorder = Color(0xFFFF6B57),
        pillFill = Color(0xFFFFFFFF), pillFillDark = Color(0xFF2E1F35)
    ),
    hero = SkinHero(
        start = Color(0xFFFF8A6B), mid = null, end = Color(0xFFFF5B8A),
        onHero = Color(0xFFFFFFFF),
        dateInk = Color(0xFFFFFFFF),
        angleDeg = 120.0f, sheenAlpha = 0.18f, radiusDp = 26,
        shadow = Color(0x40000000)
    ),
    heroDark = SkinHero(
        start = Color(0xFFFF8A6B), mid = null, end = Color(0xFFFF5B8A),
        onHero = Color(0xFFFFFFFF),
        dateInk = Color(0xFFFFFFFF),
        angleDeg = 120.0f, sheenAlpha = 0.18f, radiusDp = 26,
        shadow = Color(0x40000000)
    ),
    heroButton = SkinButton(
        bg = Color(0xFFFFC94A),
        ink = Color(0xFF402B00),
        border = null, shadow = Color(0x40000000)
    ),
    // النموذج: `--card-shadow` للنهار و`[data-mode=dark]` لليل — الأرقام منقولة بالحرف.
    cardShadow = SkinShadow(
        0, 14, 24, -22, Color(0x80783C28),
        // النموذج بيكتب الطبقة المسطحة الأول: `0 6px 0 -2px rgba(255,107,87,.12)`.
        over = SkinShadow(0, 6, 0, -2, Color(0x1FFF6B57)),
    ),
    cardShadowDark = SkinShadow(0, 6, 0, -2, Color(0x40000000)),
    button = SkinButton(bg = Color(0xFFFF6B57), ink = Color(0xFFFFFFFF), border = null, shadow = Color(0x99B33C30), shadowKind = ButtonShadowKind.LIP, shadowDp = 4),
    cardFillAlpha = 1f,
    ghostButton = SkinButton(bg = Color(0x1FFF6B57), ink = Color(0xFFFF6B57), border = Color(0x4DFF6B57), shadow = null),
    // النموذج: `at 90% 0%`, rx 70% ry 40%, وقفة ٦٠٪ (كان at 50% 12% بنسبة ٧٠٪).
    bgGlow = SkinGlow(
        colorLight = Color(0x66FFC94A), colorDark = Color(0x2EFFC94A),
        centerXPct = 0.90f, centerYPct = 0.00f,
        radiusPct = 0.70f, radiusYPct = 0.40f, stopPct = 0.60f
    ),
    barBg = Color(0xEB221627), barBgDark = Color(0xFF2B1C32),
    easing = SkinEasing(0.34f, 1.56f, 0.64f, 1f),
    icons = SkinIcons(sizeDp = 22, set = IconSet.OUTLINE, selectedRotationDeg = 10f),
    fontKey = "baloobhaijaan2"
)


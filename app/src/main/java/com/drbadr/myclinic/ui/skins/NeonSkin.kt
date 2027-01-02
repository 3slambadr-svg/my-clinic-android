package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «نيون» (neon).
 *
 * **مولّد من مواصفة التصميم** (`theme-design-spec.md`، الملحق JSON) — مش مكتوب بالإيد.
 * كل قيمة هنا مأخوذة من التوكن اللي نفس الاسم؛ اللي مش في المواصفة (أخضر التحذير،
 * سطح الزجاج) متحسوب من توكن موجود، ومكتوب جنبه إنه محسوب.
 */
val NeonSkin = Skin(
    id = "neon",
    label = "نيون",
    light = Palette(
        bg = Color(0xFFF4F6FF), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFF2F5FF),
        text = Color(0xFF0A0D1C), muted = Color(0xFF4C5A7A), line = Color(0x471478C8),
        primary = Color(0xFF22E1FF), primaryDark = Color(0xFF1CB8D1), primaryWeak = Color(0xFFD7F3FF),
        accent = Color(0xFF22E1FF), accentWeak = Color(0xFFDFF4FF), accentLine = Color(0x9A1AA7E1),
        danger = Color(0xFFFF4D6D), dangerWeak = Color(0xFFF6DEEB),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFFF4EDE6),
        ok = Color(0xFF2BFF9E), okWeak = Color(0xFFD8F7F1),
        info = Color(0xFFFF3DCB), infoWeak = Color(0xFFF6DCF8),
        onFill = Color(0xFF04121A), onHeader = Color(0xFFEAFBFF), glassVeil = Color(0xFFFFFFFF), iconInk = Color(0xFF0A0D1C),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    dark = Palette(
        bg = Color(0xFF06060A), surface = Color(0xFF151520), surface2 = Color(0xFF141424),
        text = Color(0xFFEAFBFF), muted = Color(0xFF9FB4C4), line = Color(0x4722E1FF),
        primary = Color(0xFF22E1FF), primaryDark = Color(0xFF1CB8D1), primaryWeak = Color(0xFF0A252C),
        accent = Color(0xFF22E1FF), accentWeak = Color(0xFF091C22), accentLine = Color(0x9A22E1FF),
        danger = Color(0xFFFF4D6D), dangerWeak = Color(0xFF291018),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFF271F13),
        ok = Color(0xFF2BFF9E), okWeak = Color(0xFF0B291F),
        info = Color(0xFFFF3DCB), infoWeak = Color(0xFF290E25),
        onFill = Color(0xFF04121A), onHeader = Color(0xFFEAFBFF), glassVeil = Color(0xFF0D0D14), iconInk = Color(0xFFEAFBFF),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    shapes = SkinShapes(
        card = 6.dp, button = 6.dp, chip = 4.dp,
        bar = 6.dp, barItem = 6.dp,
        borderWidth = 1.dp, cardPadding = 13.dp,
        bodyTop = 12.dp, bodySide = 14.dp, bodyBottom = 84.dp, bodyGap = 12.dp,
        hairline = Color(0x9A22E1FF)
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
        shadowDp = 30, shadowAlpha = 0.26f
    ),
    bar = SkinBarColors(
        labelSp = 9.5f,
        // النموذج مالوش ذهبي: الحبر سماوي `#0093C4` نهارًا، والخط تحت سماوي.
        pill = Color(0x3322E1FF), footLine = Color(0x3322E1FF),
        iconInkLight = Color(0xFF0093C4), labelInkLight = Color(0xFF0093C4),
        activePill = Color(0x3322E1FF), activePillInk = Color(0xFF0093C4),
        activePillBorder = Color(0x7322E1FF),
        pillFill = Color(0xFFFFFFFF), pillFillDark = Color(0xFF0D0D14)
    ),
    hero = SkinHero(
        start = Color(0xFF000000), mid = null, end = Color(0xFF000000),
        onHero = Color(0xFFEAFBFF),
        dateInk = Color(0xFFEAFBFF),
        angleDeg = 120.0f, sheenAlpha = 0.18f, radiusDp = 6,
        shadow = Color(0x2422E1FF)
    ),
    heroDark = SkinHero(
        start = Color(0xFF000000), mid = null, end = Color(0xFF000000),
        onHero = Color(0xFFEAFBFF),
        dateInk = Color(0xFFEAFBFF),
        angleDeg = 120.0f, sheenAlpha = 0.18f, radiusDp = 6,
        shadow = Color(0x2422E1FF)
    ),
    heroButton = SkinButton(
        bg = Color(0x1F22E1FF),
        ink = Color(0xFF22E1FF),
        border = null, shadow = Color(0x2422E1FF)
    ),
    // النموذج: `--card-shadow` للنهار و`[data-mode=dark]` لليل — الأرقام منقولة بالحرف.
    cardShadow = SkinShadow(0, 12, 26, -24, Color(0x99143C8C), ring = Color(0x241478C8)),
    cardShadowDark = SkinShadow(0, 0, 30, -18, Color(0x99FF3DCB), ring = Color(0x2422E1FF)),
    button = SkinButton(bg = Color(0xFF22E1FF), ink = Color(0xFF04121A), border = Color(0xFF22E1FF), shadow = Color(0x9922E1FF), shadowKind = ButtonShadowKind.GLOW, shadowDp = 16),
    cardFillAlpha = 1f, cardFillMixAccent = 0.08f,
    ghostButton = SkinButton(bg = Color(0x1F22E1FF), ink = Color(0xFF22E1FF), border = Color(0x4D22E1FF), shadow = null),
    // التوهج التاني من البروتوتايب (نيون غامق بس): `50% 35% at 10% 100%` بمبي `#FF3DCB`
    // بشفافية ٠٫١٤. الفاتح عنده توهج واحد، فـ`secondLight` فاضي.
    bgGlow = SkinGlow(
        colorLight = Color(0x3822BEFF), colorDark = Color(0x2922E1FF),
        centerXPct = 0.80f, centerYPct = 0.00f, radiusPct = 0.60f, radiusYPct = 0.40f, stopPct = 0.60f,
        secondDark = Color(0x24FF3DCB),
        secondXPct = 0.10f, secondYPct = 1.00f,
        secondRadiusPct = 0.50f, secondRadiusYPct = 0.35f
    ),
    barBg = Color(0xE606060A), barBgDark = Color(0xF0090910),
    easing = SkinEasing(0.33f, 1f, 0.68f, 1f),
    icons = SkinIcons(sizeDp = 22, set = IconSet.OUTLINE, selectedRotationDeg = 12f),
    fontKey = "ibmplexsansarabic"
)


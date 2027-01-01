package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «زجاجي» (glass).
 *
 * **مولّد من مواصفة التصميم** (`theme-design-spec.md`، الملحق JSON) — مش مكتوب بالإيد.
 * كل قيمة هنا مأخوذة من التوكن اللي نفس الاسم؛ اللي مش في المواصفة (أخضر التحذير،
 * سطح الزجاج) متحسوب من توكن موجود، ومكتوب جنبه إنه محسوب.
 */
val GlassSkin = Skin(
    id = "glass",
    label = "زجاجي",
    light = Palette(
        bg = Color(0xFFEEF2FF), surface = Color(0x9EFFFFFF), surface2 = Color(0x66FFFFFF),
        text = Color(0xFF1B1F3B), muted = Color(0xFF555C86), line = Color(0x385A6EC8),
        primary = Color(0xFF8FA8FF), primaryDark = Color(0xFF758AD1), primaryWeak = Color(0xFFE1E8FF),
        accent = Color(0xFF8FA8FF), accentWeak = Color(0xFFE5EBFF), accentLine = Color(0x927288E1),
        danger = Color(0xFFFB7185), dangerWeak = Color(0xFFF0E0EE),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFFEFE9E6),
        ok = Color(0xFF34D399), okWeak = Color(0xFFD4EEF1),
        info = Color(0xFFB07CFF), infoWeak = Color(0xFFE5E1FF),
        onFill = Color(0xF2FFFFFF), glassVeil = Color(0x9EFFFFFF), iconInk = Color(0xFF1B1F3B),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    dark = Palette(
        bg = Color(0xFF101A3A), surface = Color(0x17FFFFFF), surface2 = Color(0x0DFFFFFF),
        text = Color(0xFFF2F5FF), muted = Color(0xFFB9C1E6), line = Color(0x38FFFFFF),
        primary = Color(0xFF8FA8FF), primaryDark = Color(0xFF758AD1), primaryWeak = Color(0xFF222E56),
        accent = Color(0xFF8FA8FF), accentWeak = Color(0xFF1D284E), accentLine = Color(0x92CDD8FF),
        danger = Color(0xFFFB7185), dangerWeak = Color(0xFF312644),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFF30303C),
        ok = Color(0xFF34D399), okWeak = Color(0xFF153447),
        info = Color(0xFFB07CFF), infoWeak = Color(0xFF262856),
        onFill = Color(0xE6FFFFFF), glassVeil = Color(0x17FFFFFF), iconInk = Color(0xFFF2F5FF),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    shapes = SkinShapes(
        card = 24.dp, button = 18.dp, chip = 14.dp,
        bar = 14.dp, barItem = 7.dp,
        borderWidth = 1.dp, cardPadding = 13.dp,
        bodyTop = 12.dp, bodySide = 14.dp, bodyBottom = 20.dp, bodyGap = 12.dp,
        hairline = Color(0x92CDD8FF)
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
        shadowDp = 20, shadowAlpha = 0.26f, cardTopLine = Color(0x40FFFFFF)
    ),
    bar = SkinBarColors(
        activePill = Color(0xFF1D284E), activePillInk = Color(0xFF8FA8FF),
        activePillBorder = Color(0xFF8FA8FF), pillFill = Color(0x17FFFFFF), pillFillDark = Color(0x17FFFFFF)
    ),
    hero = SkinHero(
        start = Color(0xFF000000), mid = null, end = Color(0xFF000000),
        onHero = Color(0xFFFFFFFF),
        dateInk = Color(0xFFFFFFFF),
        angleDeg = 120.0f, sheenAlpha = 0.18f, radiusDp = 24,
        shadow = Color(0xE6080A28)
    ),
    heroDark = SkinHero(
        start = Color(0xFF000000), mid = null, end = Color(0xFF000000),
        onHero = Color(0xFFFFFFFF),
        dateInk = Color(0xFFFFFFFF),
        angleDeg = 120.0f, sheenAlpha = 0.18f, radiusDp = 24,
        shadow = Color(0xE6080A28)
    ),
    heroButton = SkinButton(
        bg = Color(0xE6FFFFFF),
        ink = Color(0xFF1A1B3A),
        border = null, shadow = Color(0xE6080A28)
    ),
    // النموذج: `--card-shadow` للنهار و`[data-mode=dark]` لليل — الأرقام منقولة بالحرف.
    cardShadow = SkinShadow(0, 18, 34, -30, Color(0xB33C468C)),
    cardShadowDark = SkinShadow(0, 20, 40, -32, Color(0xE6080A28)),
    button = SkinButton(bg = Color(0xFF8FA8FF), ink = Color(0xFF161A3C), border = Color(0x73FFFFFF), shadow = null, shadowKind = ButtonShadowKind.NONE, shadowDp = 0),
    cardFillAlpha = 1f,
    ghostButton = SkinButton(bg = Color(0x1F8FA8FF), ink = Color(0xFF161A3C), border = Color(0x4D8FA8FF), shadow = null),
    bgGlow = SkinGlow(colorLight = Color(0x407896FF), colorDark = Color(0x597896FF)),
    barBg = Color(0x0FFFFFFF), barBgDark = Color(0x1AFFFFFF),
    easing = SkinEasing(0.33f, 1f, 0.68f, 1f),
    icons = SkinIcons(set = IconSet.OUTLINE, selectedRotationDeg = -8f),
    fontKey = "tajawal"
)


package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «جريء» (brutal).
 *
 * **مولّد من مواصفة التصميم** (`theme-design-spec.md`، الملحق JSON) — مش مكتوب بالإيد.
 * كل قيمة هنا مأخوذة من التوكن اللي نفس الاسم؛ اللي مش في المواصفة (أخضر التحذير،
 * سطح الزجاج) متحسوب من توكن موجود، ومكتوب جنبه إنه محسوب.
 */
val BrutalSkin = Skin(
    id = "brutal",
    label = "جريء",
    light = Palette(
        bg = Color(0xFFFFFDF5), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFF4F1E4),
        text = Color(0xFF0F0F0F), muted = Color(0xFF3D3D3D), line = Color(0xFF0F0F0F),
        primary = Color(0xFFFF4D2E), primaryDark = Color(0xFFD13F26), primaryWeak = Color(0xFFFFE4D9),
        accent = Color(0xFFFF4D2E), accentWeak = Color(0xFFFFEBE1), accentLine = Color(0xFF7B2B1D),
        danger = Color(0xFFE11D48), dangerWeak = Color(0xFFFBDEDD),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFFFEF3DD),
        ok = Color(0xFF16A34A), okWeak = Color(0xFFDEF0DD),
        info = Color(0xFF2D5BFF), infoWeak = Color(0xFFE2E6F6),
        onFill = Color(0xFFFFFFFF), onHeader = Color(0xFFF7F5EC), glassVeil = Color(0xFFFFFFFF), iconInk = Color(0xFF0F0F0F),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    dark = Palette(
        bg = Color(0xFF141414), surface = Color(0xFF292929), surface2 = Color(0xFF262626),
        text = Color(0xFFF7F5EC), muted = Color(0xFFC9C6BA), line = Color(0xFFF7F5EC),
        primary = Color(0xFFFF4D2E), primaryDark = Color(0xFFD13F26), primaryWeak = Color(0xFF351C18),
        accent = Color(0xFFFF4D2E), accentWeak = Color(0xFF2C1A17), accentLine = Color(0xFFFBA996),
        danger = Color(0xFFE11D48), dangerWeak = Color(0xFF31151B),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFF342B1C),
        ok = Color(0xFF16A34A), okWeak = Color(0xFF14281C),
        info = Color(0xFF2D5BFF), infoWeak = Color(0xFF181E35),
        onFill = Color(0xFFFFFFFF), onHeader = Color(0xFFF7F5EC), glassVeil = Color(0xFF1C1C1C), iconInk = Color(0xFFF7F5EC),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    shapes = SkinShapes(
        card = 4.dp, button = 2.dp, chip = 2.dp,
        bar = 2.dp, barItem = 4.dp,
        borderWidth = 2.dp, cardPadding = 13.dp,
        bodyTop = 12.dp, bodySide = 14.dp, bodyBottom = 84.dp, bodyGap = 12.dp,
        hairline = Color(0xFF0F0F0F)
    ),
    cardStyle = CardStyle.HARD,
    motion = SkinMotion(
        screenMs = 320, slideDp = 30, cardScale = 0.94f,
        press = PressStyle.SCALE, pressScale = 0.97f, dipDp = 0,
        tabSpringDamping = 0.72f, tabSpringStiffness = 1100f
    ),
    glass = SkinGlass(
        strength = 1f, sheenMs = 200, sheenAlpha = 0.16f,
        edgeAlphaLight = 0.45f, edgeAlphaDark = 0.28f,
        shadowDp = 5, shadowAlpha = 0.26f
    ),
    bar = SkinBarColors(
        labelSp = 9.5f,
        // النموذج: صندوق أصفر `#FFD400` بحبر أسود وحد ٢px، والشريط أبيض نهارًا.
        pill = Color(0xFFFFD400), footLine = Color(0xFF0F0F0F),
        iconInkLight = Color(0xFF0F0F0F), labelInkLight = Color(0xFF0F0F0F),
        activePill = Color(0xFFFFD400), activePillInk = Color(0xFF0F0F0F),
        activePillBorder = Color(0xFF0F0F0F),
        pillFill = Color(0xFFFFFFFF), pillFillDark = Color(0xFF141414)
    ),
    hero = SkinHero(
        start = Color(0xFFFFD400), mid = null, end = Color(0xFFFFD400),
        onHero = Color(0xFF0F0F0F),
        dateInk = Color(0xFF0F0F0F),
        angleDeg = 135.0f, border = Color(0xFF0F0F0F), borderWidthDp = 2f, sheenAlpha = 0.18f, radiusDp = 4,
        shadow = Color(0xD9000000)
    ),
    heroDark = SkinHero(
        start = Color(0xFFFFD400), mid = null, end = Color(0xFFFFD400),
        onHero = Color(0xFF0F0F0F),
        dateInk = Color(0xFF0F0F0F),
        angleDeg = 135.0f, border = Color(0xFF0F0F0F), borderWidthDp = 2f, sheenAlpha = 0.18f, radiusDp = 4,
        shadow = Color(0xD9000000)
    ),
    heroButton = SkinButton(
        bg = Color(0xFF0F0F0F),
        ink = Color(0xFFFFD400),
        border = null, shadow = Color(0xD9000000)
    ),
    // النموذج: `--card-shadow` للنهار و`[data-mode=dark]` لليل — الأرقام منقولة بالحرف.
    cardShadow = SkinShadow(5, 5, 0, 0, Color(0xFF0F0F0F)),
    cardShadowDark = SkinShadow(5, 5, 0, 0, Color(0xD9000000)),
    button = SkinButton(bg = Color(0xFFFF4D2E), ink = Color(0xFFFFFFFF), border = Color(0xFF0F0F0F), shadow = Color(0xFF0F0F0F), shadowKind = ButtonShadowKind.OFFSET, shadowDp = 3),
    cardFillAlpha = 1f,
    ghostButton = SkinButton(bg = Color(0xFFFFFFFF), ink = Color(0xFF0F0F0F), border = Color(0xFF0F0F0F), shadow = null),
    bgGlow = null,
    barBg = Color(0xFF141414), barBgDark = Color(0xFF1C1C1C),
    easing = SkinEasing(0.33f, 1f, 0.68f, 1f),
    icons = SkinIcons(sizeDp = 22, set = IconSet.OUTLINE, selectedRotationDeg = -4f),
    fontKey = "changa"
)


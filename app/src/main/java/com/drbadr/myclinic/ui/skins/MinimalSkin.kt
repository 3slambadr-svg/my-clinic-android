package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «هادي» (minimal).
 *
 * **مولّد من مواصفة التصميم** (`theme-design-spec.md`، الملحق JSON) — مش مكتوب بالإيد.
 * كل قيمة هنا مأخوذة من التوكن اللي نفس الاسم؛ اللي مش في المواصفة (أخضر التحذير،
 * سطح الزجاج) متحسوب من توكن موجود، ومكتوب جنبه إنه محسوب.
 */
val MinimalSkin = Skin(
    id = "minimal",
    label = "هادي",
    light = Palette(
        bg = Color(0xFFF6F3EC), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFF9F7F1),
        text = Color(0xFF2B2A26), muted = Color(0xFF6F6B60), line = Color(0x1F2B2A26),
        primary = Color(0xFF7A8B4F), primaryDark = Color(0xFF647241), primaryWeak = Color(0xFFE5E4D6),
        accent = Color(0xFF7A8B4F), accentWeak = Color(0xFFEAE9DC), accentLine = Color(0x844F5638),
        danger = Color(0xFFA8574C), dangerWeak = Color(0xFFEBDDD6),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFFF6EAD5),
        ok = Color(0xFF5D7F57), okWeak = Color(0xFFE1E3D7),
        info = Color(0xFFB8A67D), infoWeak = Color(0xFFEDE8DC),
        onFill = Color(0xFFFFFFFF), glassVeil = Color(0xFFFFFFFF), iconInk = Color(0xFF2B2A26),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    dark = Palette(
        bg = Color(0xFF17170F), surface = Color(0xFF1E1E16), surface2 = Color(0xFF1A1A13),
        text = Color(0xFFEFECE2), muted = Color(0xFFA9A598), line = Color(0x24EFECE2),
        primary = Color(0xFF7A8B4F), primaryDark = Color(0xFF647241), primaryWeak = Color(0xFF252718),
        accent = Color(0xFF7A8B4F), accentWeak = Color(0xFF212315), accentLine = Color(0x86BAC0A0),
        danger = Color(0xFFA8574C), dangerWeak = Color(0xFF2B2018),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFF362D17),
        ok = Color(0xFF5D7F57), okWeak = Color(0xFF212619),
        info = Color(0xFFB8A67D), infoWeak = Color(0xFF2E2B1E),
        onFill = Color(0xFFFFFFFF), glassVeil = Color(0xFF1E1E16), iconInk = Color(0xFFEFECE2),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    shapes = SkinShapes(
        card = 12.dp, button = 10.dp, chip = 8.dp,
        // كان صفر: `shapesArePositive` بترفض الصفر، وشريط بحواف حادة تمامًا بيبان
        // ملزوق في الشاشة. ٦dp أصغر حد بيبان فيه الشكل ومابيخليش الشريط «كارت».
        bar = 6.dp, barItem = 4.dp,
        borderWidth = 1.dp, cardPadding = 13.dp,
        bodyTop = 16.dp, bodySide = 16.dp, bodyBottom = 84.dp, bodyGap = 16.dp,
        hairline = Color(0x1F2B2A26)
    ),
    cardStyle = CardStyle.FLAT,
    motion = SkinMotion(
        screenMs = 320, slideDp = 30, cardScale = 0.94f,
        press = PressStyle.SCALE, pressScale = 0.97f, dipDp = 0,
        tabSpringDamping = 0.72f, tabSpringStiffness = 1100f
    ),
    glass = SkinGlass(
        strength = 1f, sheenMs = 200, sheenAlpha = 0.16f,
        edgeAlphaLight = 0.45f, edgeAlphaDark = 0.28f,
        shadowDp = 18, shadowAlpha = 0.26f
    ),
    bar = SkinBarColors(
        labelSp = 9.5f,
        // النموذج: `background: none; box-shadow: none` — أيقونة زيتونية بلون بس،
        // ومفيش خط قاع ومفيش ذهبي.
        pill = Color(0x00000000), footLine = Color(0x00000000),
        iconInkLight = Color(0xFF7A8B4F), labelInkLight = Color(0xFF2B2A26),
        activePill = Color(0x00000000), activePillInk = Color(0xFF7A8B4F),
        activePillBorder = null,
        pillFill = Color(0xFFFFFFFF), pillFillDark = Color(0xFF1E1E16)
    ),
    // **النموذج: هيرو أبيض `#FFFFFF` بحبر `#2B2A26`** — كان غامق في النهار.
    // ولمعة الهيرو مش في النموذج في هادي: صفر.
    hero = SkinHero(
        start = Color(0xFFFFFFFF), mid = null, end = Color(0xFFFFFFFF),
        onHero = Color(0xFF2B2A26),
        dateInk = Color(0xFF2B2A26),
        angleDeg = 135.0f, sheenAlpha = 0.0f, radiusDp = 12,
        shadow = null
    ),
    heroDark = SkinHero(
        start = Color(0xFF1E1E16), mid = null, end = Color(0xFF1E1E16),
        onHero = Color(0xFFEFECE2),
        dateInk = Color(0xFFEFECE2),
        angleDeg = 135.0f, sheenAlpha = 0.18f, radiusDp = 12,
        shadow = null
    ),
    heroButton = SkinButton(
        bg = Color(0xFFB3C47A),
        ink = Color(0xFF1A1A10),
        border = null, shadow = null
    ),
    cardShadow = null,
    button = SkinButton(bg = Color(0xFF7A8B4F), ink = Color(0xFFFFFFFF), border = null, shadow = null, shadowKind = ButtonShadowKind.NONE, shadowDp = 0),
    cardFillAlpha = 1f,
    ghostButton = SkinButton(bg = Color(0x1F7A8B4F), ink = Color(0xFF7A8B4F), border = Color(0x4D7A8B4F), shadow = null),
    bgGlow = null,
    barBg = Color(0xF517170F), barBgDark = Color(0xFF1E1E16),
    easing = SkinEasing(0.33f, 1f, 0.68f, 1f),
    icons = SkinIcons(sizeDp = 22, set = IconSet.OUTLINE, selectedRotationDeg = 0f),
    fontKey = "alexandria"
)


package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «ذهبي ملكي» (royal_gold).
 *
 * الملف ده لوحده كفاية لإضافة الثيم: بالِت نهار وبالِت ليل + الشكل + الحركة + الزجاج.
 * مفيش أي تعديل في شاشة ولا في مكان تاني. التسجيل سطر واحد في `Skins.ALL`.
 */
val RoyalGoldSkin = Skin(
    id = "royal_gold",
    label = "ذهبي ملكي",
    light = Palette(
    bg = Color(0xFFFBF8F2),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF3EDE1),
    text = Color(0xFF1B1710),
    muted = Color(0xFF6B6152),
    line = Color(0xFFE6DCC8),
    primary = Color(0xFFA67C1F),
    primaryDark = Color(0xFF8A6416),
    primaryWeak = Color(0xFFF6ECD5),
    accent = Color(0xFFC19A3E),
    accentWeak = Color(0xFFFBF4E3),
    accentLine = Color(0xFFE7D7AC),
    danger = Color(0xFFB42318),
    dangerWeak = Color(0xFFFDECEA),
    warn = Color(0xFF8F4207),
    warnWeak = Color(0xFFFEF3C7),
    ok = Color(0xFF0F6B32),
    okWeak = Color(0xFFE8F6EE),
    info = Color(0xFF2563A8),
    infoWeak = Color(0xFFE9F1FB),
    onFill = Color(0xFFFFFFFF),
    glassVeil = Color(0xFFFFFFFF),
    iconInk = Color(0xFF3A3228),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    glassFoot = Color(0xFF3A3228),
    glassShadow = Color(0xFF000000)
),
    dark = Palette(
    bg = Color(0xFF0A0A0C),
    surface = Color(0xFF121116),
    surface2 = Color(0xFF1B1920),
    text = Color(0xFFF6F1E7),
    muted = Color(0xFFA79C8A),
    line = Color(0xFF2B2720),
    primary = Color(0xFFE0B85C),
    primaryDark = Color(0xFFC79A3F),
    primaryWeak = Color(0xFF2A2114),
    accent = Color(0xFFF3E3B8),
    accentWeak = Color(0xFF241E12),
    accentLine = Color(0xFF4D3F1D),
    danger = Color(0xFFFF7A6B),
    dangerWeak = Color(0xFF331A18),
    warn = Color(0xFFF5B54A),
    warnWeak = Color(0xFF2F2513),
    ok = Color(0xFF7FD8A0),
    okWeak = Color(0xFF12261A),
    info = Color(0xFF9CC4F0),
    infoWeak = Color(0xFF13202E),
    onFill = Color(0xFF1A1408),
    glassVeil = Color(0xFF1C1915),
    iconInk = Color(0xFFFFFFFF),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    glassFoot = Color(0xFFFFFFFF),
    glassShadow = Color(0xFF000000)
),
    shapes = SkinShapes(card = 22.dp, chip = 99.dp, bar = 30.dp, barItem = 22.dp, borderWidth = 1.dp, hairline = Color(0xFFA67F1F), hairlineDark = Color(0xFFC79A3F)),
    motion = SkinMotion(screenMs = 300, slideDp = 22, cardScale = 0.94f, pressScale = 0.96f, tabSpringDamping = 0.70f, tabSpringStiffness = 900f),
    glass = SkinGlass(strength = 1f, sheenMs = 320, sheenAlpha = 0.24f, edgeAlphaLight = 0.62f, edgeAlphaDark = 0.40f, shadowDp = 26, shadowAlpha = 0.34f, cardSheen = true),
    cardStyle = CardStyle.GLASS,
    bar = SkinBarColors(activePill = Color(0xFF2A2114), activePillInk = Color(0xFFE0B85C), activePillBorder = Color(0xFFE0B85C)),
    hero = SkinHero(start = Color(0xFFE5C472), end = Color(0xFFAB8124), onHero = Color(0xFF1A1408), dateInk = Color(0xFF1A1408), sheenAlpha = 0.20f, sheenCenterPct = 0.52f, sheenWidthDp = 120, radiusDp = 22, shadow = Color(0xFF2C2518)),
    heroDark = SkinHero(start = Color(0xFFC79A3F), end = Color(0xFFA67C1F), onHero = Color(0xFF1B1710), dateInk = Color(0xFF3A2E12)),
    icons = SkinIcons(set = IconSet.TWO_TONE, selectedRotationDeg = 6f)
)

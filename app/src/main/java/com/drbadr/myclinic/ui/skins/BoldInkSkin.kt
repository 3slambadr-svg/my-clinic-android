package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «جريء» (bold_ink).
 *
 * الملف ده لوحده كفاية لإضافة الثيم: بالِت نهار وبالِت ليل + الشكل + الحركة + الزجاج.
 * مفيش أي تعديل في شاشة ولا في مكان تاني. التسجيل سطر واحد في `Skins.ALL`.
 */
val BoldInkSkin = Skin(
    id = "bold_ink",
    label = "جريء",
    light = Palette(
    bg = Color(0xFFF2F2EC),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFEDEDE4),
    text = Color(0xFF0B0B0B),
    muted = Color(0xFF4A4A44),
    line = Color(0xFF0B0B0B),
    primary = Color(0xFF0B0B0B),
    primaryDark = Color(0xFF0B0B0B),
    primaryWeak = Color(0xFFC6F432),
    accent = Color(0xFF4C3BFF),
    accentWeak = Color(0xFFE7E4FF),
    accentLine = Color(0xFFC6C0FF),
    danger = Color(0xFFE5231B),
    dangerWeak = Color(0xFFFDE8E7),
    warn = Color(0xFFB26A00),
    warnWeak = Color(0xFFFFF2D6),
    ok = Color(0xFF0E8A3C),
    okWeak = Color(0xFFE4F7E8),
    info = Color(0xFF4C3BFF),
    infoWeak = Color(0xFFE7E4FF),
    onFill = Color(0xFFC6F432),
    glassVeil = Color(0xFFFFFFFF),
    iconInk = Color(0xFF0B0B0B),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFF0B0B0B),
    glassFoot = Color(0xFF0B0B0B),
    glassShadow = Color(0xFF0B0B0B)
),
    dark = Palette(
    bg = Color(0xFF0B0B0C),
    surface = Color(0xFF16161A),
    surface2 = Color(0xFF1F1F24),
    text = Color(0xFFF5F5F0),
    muted = Color(0xFFA9A9A0),
    line = Color(0xFFF5F5F0),
    primary = Color(0xFFC6F432),
    primaryDark = Color(0xFFC6F432),
    primaryWeak = Color(0xFF232A12),
    accent = Color(0xFF9A8CFF),
    accentWeak = Color(0xFF1B1830),
    accentLine = Color(0xFF3A3468),
    danger = Color(0xFFFF5A4E),
    dangerWeak = Color(0xFF331A18),
    warn = Color(0xFFFFB000),
    warnWeak = Color(0xFF2F2513),
    ok = Color(0xFF4ADE80),
    okWeak = Color(0xFF12281A),
    info = Color(0xFF9A8CFF),
    infoWeak = Color(0xFF1B1830),
    onFill = Color(0xFF0B0B0B),
    glassVeil = Color(0xFF16161A),
    iconInk = Color(0xFF0B0B0B),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    glassFoot = Color(0xFFFFFFFF),
    glassShadow = Color(0xFF000000)
),
    shapes = SkinShapes(card = 12.dp, button = 10.dp, chip = 8.dp, icon = 8.dp, sheet = 14.dp, bar = 16.dp, barItem = 10.dp, borderWidth = 2.dp),
    motion = SkinMotion(screenMs = 120, slideDp = 0, cardScale = 0.99f, press = PressStyle.DIP, pressScale = 1f, dipDp = 3, tab = TabStyle.SNAP, tabSpringDamping = 1f, tabSpringStiffness = 10000f, sheenMs = 0),
    glass = SkinGlass(strength = 1f, sheenMs = 0, sheenAlpha = 0f),
    cardStyle = CardStyle.HARD
)

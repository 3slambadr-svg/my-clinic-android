package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «ليكويد جلاس» (liquid_glass).
 *
 * الملف ده لوحده كفاية لإضافة الثيم: بالِت نهار وبالِت ليل + الشكل + الحركة + الزجاج.
 * مفيش أي تعديل في شاشة ولا في مكان تاني. التسجيل سطر واحد في `Skins.ALL`.
 */
val LiquidGlassSkin = Skin(
    id = "liquid_glass",
    label = "ليكويد جلاس",
    light = Palette(
    bg = Color(0xFFE8F1F4),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFDCEAEF),
    text = Color(0xFF0A1A22),
    muted = Color(0xFF4E6470),
    line = Color(0xFFBFDBE4),
    primary = Color(0xFF0B7FA6),
    primaryDark = Color(0xFF06617F),
    primaryWeak = Color(0xFFDCF1F8),
    accent = Color(0xFF7C5CFF),
    accentWeak = Color(0xFFEAE5FF),
    accentLine = Color(0xFFC9BEFF),
    danger = Color(0xFFC0281F),
    dangerWeak = Color(0xFFFDECEA),
    warn = Color(0xFF8A5308),
    warnWeak = Color(0xFFFEF3C7),
    ok = Color(0xFF0F7A45),
    okWeak = Color(0xFFE3F6EC),
    info = Color(0xFF2563A8),
    infoWeak = Color(0xFFE9F1FB),
    onFill = Color(0xFFFFFFFF),
    glassVeil = Color(0xFFFFFFFF),
    iconInk = Color(0xFF26414D),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    glassFoot = Color(0xFF5C7E8C),
    glassShadow = Color(0xFF0B2B3A)
),
    dark = Palette(
    bg = Color(0xFF061318),
    surface = Color(0xFF0C1E26),
    surface2 = Color(0xFF122B36),
    text = Color(0xFFEAF6FA),
    muted = Color(0xFF9DB9C6),
    line = Color(0xFF1C3B49),
    primary = Color(0xFF5FD4F0),
    primaryDark = Color(0xFF8AE4F7),
    primaryWeak = Color(0xFF0F2E3A),
    accent = Color(0xFFA28CFF),
    accentWeak = Color(0xFF1B1640),
    accentLine = Color(0xFF3B3470),
    danger = Color(0xFFFF7A6B),
    dangerWeak = Color(0xFF331A18),
    warn = Color(0xFFF5B54A),
    warnWeak = Color(0xFF2F2513),
    ok = Color(0xFF4ADE80),
    okWeak = Color(0xFF12281A),
    info = Color(0xFF8AB6E8),
    infoWeak = Color(0xFF13202E),
    onFill = Color(0xFF061318),
    glassVeil = Color(0xFF0E2731),
    iconInk = Color(0xFFFFFFFF),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    glassFoot = Color(0xFFFFFFFF),
    glassShadow = Color(0xFF000000)
),
    shapes = SkinShapes(card = 26.dp, chip = 99.dp, bar = 30.dp, barItem = 24.dp, borderWidth = 1.dp, hairline = Color(0xFF0B7FA6)),
    motion = SkinMotion(screenMs = 320, slideDp = 26, cardScale = 0.90f, pressScale = 0.95f, tabSpringDamping = 0.58f, tabSpringStiffness = 700f),
    glass = SkinGlass(strength = 0.95f, sheenMs = 260, sheenAlpha = 0.28f, edgeAlphaLight = 0.72f, edgeAlphaDark = 0.52f, shadowDp = 28, shadowAlpha = 0.32f, liquid = true, cardSheen = true),
    cardStyle = CardStyle.GLASS,
    bar = SkinBarColors(activePill = Color(0xFF0B7FA6), activePillInk = Color.White),
    hero = SkinHero(start = Color(0xFF0B7FA6), end = Color(0xFF06617F), onHero = Color.White, dateInk = Color(0xFFD3EEF7))
)

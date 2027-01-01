package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «أزرق سريري» (clinical_blue).
 *
 * الملف ده لوحده كفاية لإضافة الثيم: بالِت نهار وبالِت ليل + الشكل + الحركة + الزجاج.
 * مفيش أي تعديل في شاشة ولا في مكان تاني. التسجيل سطر واحد في `Skins.ALL`.
 */
val ClinicalBlueSkin = Skin(
    id = "clinical_blue",
    label = "أزرق سريري",
    light = Palette(
    bg = Color(0xFFF4F7FB),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFE9EFF7),
    text = Color(0xFF0D1B2A),
    muted = Color(0xFF5B6B7C),
    line = Color(0xFFDCE5F0),
    primary = Color(0xFF1D5FA8),
    primaryDark = Color(0xFF164A85),
    primaryWeak = Color(0xFFE7F0FA),
    accent = Color(0xFF0E9488),
    accentWeak = Color(0xFFE3F5F2),
    accentLine = Color(0xFFB7DED8),
    danger = Color(0xFFB3261E),
    dangerWeak = Color(0xFFFDECEA),
    warn = Color(0xFF8A5308),
    warnWeak = Color(0xFFFEF3C7),
    ok = Color(0xFF167C3C),
    okWeak = Color(0xFFE6F4EC),
    info = Color(0xFF1D5FA8),
    infoWeak = Color(0xFFE7F0FA),
    onFill = Color(0xFFFFFFFF),
    glassVeil = Color(0xFFFFFFFF),
    iconInk = Color(0xFF33404B),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    glassFoot = Color(0xFF2B3946),
    glassShadow = Color(0xFF000000)
),
    dark = Palette(
    bg = Color(0xFF0A1220),
    surface = Color(0xFF111C2C),
    surface2 = Color(0xFF172536),
    text = Color(0xFFE6EEF8),
    muted = Color(0xFF96A7BA),
    line = Color(0xFF22303F),
    primary = Color(0xFF7FB3F0),
    primaryDark = Color(0xFFA8CBF7),
    primaryWeak = Color(0xFF14263C),
    accent = Color(0xFF4FC3B8),
    accentWeak = Color(0xFF122A2A),
    accentLine = Color(0xFF1F3B44),
    danger = Color(0xFFF97066),
    dangerWeak = Color(0xFF331A18),
    warn = Color(0xFFF5B54A),
    warnWeak = Color(0xFF2F2513),
    ok = Color(0xFF4ADE80),
    okWeak = Color(0xFF12281A),
    info = Color(0xFF8AB6E8),
    infoWeak = Color(0xFF13202E),
    onFill = Color(0xFF0A1220),
    glassVeil = Color(0xFF1A2433),
    iconInk = Color(0xFFFFFFFF),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    glassFoot = Color(0xFFFFFFFF),
    glassShadow = Color(0xFF000000)
),
    shapes = SkinShapes(card = 16.dp, chip = 10.dp, bar = 20.dp, barItem = 14.dp, borderWidth = 1.dp, hairline = Color(0xFF1D5FA8)),
    motion = SkinMotion(screenMs = 240, slideDp = 8, cardScale = 0.98f, pressScale = 0.98f, tabSpringDamping = 0.90f, tabSpringStiffness = 1500f),
    glass = SkinGlass(strength = 1f, sheenMs = 140, sheenAlpha = 0.10f, edgeAlphaLight = 0.40f, edgeAlphaDark = 0.26f, cardSheen = true),
    cardStyle = CardStyle.FLAT,
    bar = SkinBarColors(activePill = Color(0xFF1D5FA8), activePillInk = Color.White),
    hero = SkinHero(start = Color(0xFF1D5FA8), end = Color(0xFF164A85), onHero = Color.White, dateInk = Color(0xFFD6E6F8))
)

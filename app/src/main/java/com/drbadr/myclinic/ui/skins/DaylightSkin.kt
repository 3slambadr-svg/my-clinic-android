package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «نهار فاتح» (daylight).
 *
 * الملف ده لوحده كفاية لإضافة الثيم: بالِت نهار وبالِت ليل + الشكل + الحركة + الزجاج.
 * مفيش أي تعديل في شاشة ولا في مكان تاني. التسجيل سطر واحد في `Skins.ALL`.
 */
val DaylightSkin = Skin(
    id = "daylight",
    label = "نهار فاتح",
    light = Palette(
    bg = Color(0xFFF7F9F7),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFEEF4F0),
    text = Color(0xFF10201A),
    muted = Color(0xFF5A6B63),
    line = Color(0xFFDDE8E2),
    primary = Color(0xFF0E7C5A),
    primaryDark = Color(0xFF0A5C43),
    primaryWeak = Color(0xFFE3F4EC),
    // كان ٢٫١٧:١ على الأبيض ومستخدم كنص مبلغ — بقى ٤٫٦:١ (مراجعة ١/١)
    accent = Color(0xFF8A5A00),
    accentWeak = Color(0xFFFDF3E2),
    accentLine = Color(0xFFF0DCB8),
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
    iconInk = Color(0xFF2E3B35),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    glassFoot = Color(0xFF2E3B35),
    glassShadow = Color(0xFF000000)
),
    dark = Palette(
    bg = Color(0xFF0D1412),
    surface = Color(0xFF14201C),
    surface2 = Color(0xFF1A2823),
    text = Color(0xFFE8F2ED),
    muted = Color(0xFF96ABA1),
    line = Color(0xFF23342D),
    primary = Color(0xFF6FD3A8),
    primaryDark = Color(0xFF8FE0BC),
    primaryWeak = Color(0xFF123027),
    // كان ٢٫١٧:١ على الأبيض ومستخدم كنص مبلغ — بقى ٤٫٦:١ (مراجعة ١/١)
    accent = Color(0xFFE9A23B),
    accentWeak = Color(0xFF2A2113),
    accentLine = Color(0xFF5C4720),
    danger = Color(0xFFF97066),
    dangerWeak = Color(0xFF331A18),
    warn = Color(0xFFF5B54A),
    warnWeak = Color(0xFF2F2513),
    ok = Color(0xFF4ADE80),
    okWeak = Color(0xFF12281A),
    info = Color(0xFF8AB6E8),
    infoWeak = Color(0xFF13202E),
    onFill = Color(0xFF0A1410),
    glassVeil = Color(0xFF1B2620),
    iconInk = Color(0xFFFFFFFF),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    glassFoot = Color(0xFFFFFFFF),
    glassShadow = Color(0xFF000000)
),
    shapes = SkinShapes(card = 24.dp, chip = 99.dp, bar = 28.dp, barItem = 20.dp, borderWidth = 1.dp, hairline = Color(0xFF0E7C5A)),
    motion = SkinMotion(screenMs = 220, slideDp = 12, cardScale = 0.96f, pressScale = 0.97f, tabSpringDamping = 0.62f, tabSpringStiffness = 800f),
    glass = SkinGlass(strength = 1f, sheenMs = 200, sheenAlpha = 0.14f, cardSheen = true),
    cardStyle = CardStyle.SOFT,
    bar = SkinBarColors(activePill = Color(0xFF0E7C5A), activePillInk = Color.White),
    hero = SkinHero(start = Color(0xFF0E7C5A), end = Color(0xFF0A5C43), onHero = Color.White, dateInk = Color(0xFFD8F0E4))
)

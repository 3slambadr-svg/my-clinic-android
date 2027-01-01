package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «جريء» (brutal) — نيو-بروتاليزم.
 *
 * الفكرة: ورق فاتح، حدود سودا تقيلة، ظل صلب بإزاحة (مش تمويه)، وزوايا حادة.
 * الكارت هنا `CardStyle.HARD` — الشل بيرسم وراه مستطيل بلون `p.line` بإزاحة 4dp
 * من غير أي blur، فحد الكارت وظلّه بيجوا من نفس اللون: أسود نهارًا، أبيض ليلًا.
 *
 * نهار: ورق كريمي + حبر أسود + برتقالي محروق (primary) + أزرق كهربي (accent).
 * ليل: أسود + حبر كريمي + برتقالي فاتح + أزرق فاتح، والنص فوق أي تعبئة **أسود**
 * (`onFill`) لأن كل تعبئات الليل فاتحة — ودي علامة الستايل نفسه.
 *
 * الحركة: الضغط بينزل لتحت 4dp (DIP مش SCALE)، والشاشة بتظهر في 200ms من غير
 * انزلاق (slideDp = 0)، ونابض التاب damping 0.34/stiffness 1600 عشان المؤشر
 * يتردّد (اهتزاز) بدل ما يستقر بهدوء.
 *
 * **الزجاج اتقفل**: sheenMs = 0 وshadowDp = 0 وcardSheen = false — أي لمعة أو
 * ظل ناعم بيكسر الشكل الجريء. الـFrostedPanel بيفضل مقروء لأن `strength = 1.35`
 * بيرفع الـveil لأقصاه (0.86) فيبقى سطح مصمت تقريبًا.
 *
 * التباين: كل أزواج S22 محسوبة على البالِتين (نص/خلفية ≥ 4.5، أيقونة/كبسولة ≥ 3).
 * أقل رقم نهارًا 4.77:1 (primary على primaryWeak)، وأقل رقم ليلًا 6.32:1
 * (danger على surface2). تفاصيل الأرقام في تقرير المهمة.
 */
val BrutalSkin = Skin(
    id = "brutal",
    label = "جريء",
    light = Palette(
        bg = Color(0xFFF2EFE6),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFE7E2D4),
        text = Color(0xFF0A0A0A),
        muted = Color(0xFF4A4437),
        line = Color(0xFF0A0A0A),
        primary = Color(0xFFBC330A),
        primaryDark = Color(0xFF8A2405),
        primaryWeak = Color(0xFFFFE3D8),
        accent = Color(0xFF1F3BD8),
        accentWeak = Color(0xFFE2E7FF),
        accentLine = Color(0xFF0A0A0A),
        danger = Color(0xFFB42318),
        dangerWeak = Color(0xFFFFE1DE),
        warn = Color(0xFF8A4B00),
        warnWeak = Color(0xFFFFF0C2),
        ok = Color(0xFF12663A),
        okWeak = Color(0xFFDDF5E4),
        info = Color(0xFF1D4ED8),
        infoWeak = Color(0xFFE0EBFF),
        onFill = Color(0xFFFFFFFF),
        glassVeil = Color(0xFFFFFFFF),
        iconInk = Color(0xFF0A0A0A),
        glassSheen = Color(0xFFFFFFFF),
        glassEdge = Color(0xFF0A0A0A),
        glassFoot = Color(0xFF0A0A0A),
        glassShadow = Color(0xFF0A0A0A)
    ),
    dark = Palette(
        bg = Color(0xFF0B0B0B),
        surface = Color(0xFF161616),
        surface2 = Color(0xFF212121),
        text = Color(0xFFF6F2E7),
        muted = Color(0xFFADA697),
        line = Color(0xFFEDE6D3),
        primary = Color(0xFFFFB020),
        primaryDark = Color(0xFFFFC96B),
        primaryWeak = Color(0xFF33220A),
        accent = Color(0xFF93ACFF),
        accentWeak = Color(0xFF101A38),
        accentLine = Color(0xFF2E4A8F),
        danger = Color(0xFFFF7A6B),
        dangerWeak = Color(0xFF331A18),
        warn = Color(0xFFFFC53D),
        warnWeak = Color(0xFF2F2513),
        ok = Color(0xFF4ADE80),
        okWeak = Color(0xFF12261A),
        info = Color(0xFF8AB6E8),
        infoWeak = Color(0xFF13202E),
        onFill = Color(0xFF0B0B0B),
        glassVeil = Color(0xFF1C1C1C),
        iconInk = Color(0xFFF6F2E7),
        glassSheen = Color(0xFFFFFFFF),
        glassEdge = Color(0xFFEDE6D3),
        glassFoot = Color(0xFFEDE6D3),
        glassShadow = Color(0xFF000000)
    ),
    shapes = SkinShapes(
        // حاد مش صفر: التست بيشترط نصف قطر موجب، والشكل الحاد بيتحقق بـ2dp.
        card = 2.dp,
        chip = 4.dp,
        bar = 4.dp,
        barItem = 4.dp,
        borderWidth = 2.dp,
        cardPadding = 14.dp,
        hairline = Color(0xFF0A0A0A),
        hairlineDark = Color(0xFFEDE6D3)
    ),
    cardStyle = CardStyle.HARD,
    motion = SkinMotion(
        screenMs = 200,
        slideDp = 0,
        cardScale = 0.98f,
        press = PressStyle.DIP,
        pressScale = 0.98f,
        dipDp = 4,
        tabSpringDamping = 0.34f,
        tabSpringStiffness = 1600f
    ),
    glass = SkinGlass(
        strength = 1.2f,
        sheenMs = 0,
        sheenAlpha = 0f,
        edgeAlphaLight = 0.90f,
        edgeAlphaDark = 0.55f,
        shadowDp = 0,
        shadowAlpha = 0f,
        liquid = false,
        cardSheen = false
    ),
    bar = SkinBarColors(
        pill = Color(0xFF0A0A0A),
        iconInkLight = Color(0xFF0A0A0A),
        iconInkDark = Color(0xFFF6F2E7),
        labelInkLight = Color(0xFF0A0A0A),
        labelInkDark = Color(0xFF0A0A0A),
        activePill = Color(0xFFFFC400),
        activePillInk = Color(0xFF0A0A0A),
        activePillBorder = Color(0xFF0A0A0A),
        activePillBorderDark = Color(0xFF0A0A0A),
        activePillDark = Color(0xFFFFC400),
        activePillInkDark = Color(0xFF0A0A0A)
    ),
    hero = SkinHero(
        start = Color(0xFFFFC400),
        end = Color(0xFFFF8A00),
        onHero = Color(0xFF0A0A0A),
        dateInk = Color(0xFF0A0A0A),
        sheenAlpha = 0f,
        sheenCenterPct = 0.52f,
        sheenWidthDp = 0,
        radiusDp = 0,
        shadow = Color(0xFF0A0A0A)
    ),
    heroDark = SkinHero(
        start = Color(0xFFFFB020),
        end = Color(0xFFFF7A00),
        onHero = Color(0xFF0A0A0A),
        dateInk = Color(0xFF0A0A0A),
        sheenAlpha = 0f,
        sheenCenterPct = 0.52f,
        sheenWidthDp = 0,
        radiusDp = 0,
        shadow = Color(0xFF000000)
    ),
    // المجموعة الوحيدة اللي ليها فيكترول فعلي في `res/drawable` هي الخط
    // (`ic_*.xml`، stroke 1.7-1.8 وfill فاضي) — مفيش نسخة FILLED ولا TWO_TONE.
    // فالمختار OUTLINE، والمقاس أكبر شوية (22) عشان الشكل الجريء.
    icons = SkinIcons(
        set = IconSet.FILLED,
        sizeDp = 22,
        strokeScale = 2.0f,
        selectedRotationDeg = -4f
    ),
    fontKey = "default"
)

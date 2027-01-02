package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «تركواز» (base) — **الثامن**، طبق الأصل من `[data-theme=base]` في النموذج.
 *
 * الدكتور ١/١: «ده الثيم الأساسي في النموذج مش زي الأساسي الحقيقي. بس عجبني، فاقصد
 * تعمله ثيم يبقوا ٨ مش ٧ مع الثيم الأساسي، عدم التعديل عليه، وتعمله زي الباقي.»
 * يعني: **الأساسي الحقيقي صفر تعديل**، وده ثيم مستقل بيتسجّل ويتعامل زي أي ثيم تاني.
 *
 * كل قيمة من `docs/theme-tokens.md` (مستخرج من `theme-tokens-reference-8280a718.css`).
 * **اللي مش في النموذج مكتوب جنبه إنه محسوب**، ومفيش رقم من دماغ حد.
 *
 * الهوية: **تركواز + ذهبي** — الهيرو تركوازي، الأكسنت ذهبي، والتاب المختار تركوازي
 * نهارًا (`#0d9488`) وذهبي ليلًا (`#e0b85c`). مختلف تمامًا عن «ذهبي».
 */
val BaseSkin = Skin(
    id = "base",
    label = "تركواز",

    light = Palette(
        // --bg #f4f6f8 · --surface #ffffff · --surface-2 #f7faf9 · --surface-3 #eef4f2
        bg = Color(0xFFF4F6F8), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFF7FAF9),
        // --ink #0e2b28 · --ink-2 #5d6f6c · --line rgba(11,95,88,.12)
        text = Color(0xFF0E2B28), muted = Color(0xFF5D6F6C), line = Color(0x1F0B5F58),
        // **تركواز «أساسي» مش تركواز التطبيق.** النموذج بيقول `--accent-2 #0d9488`، وهو
        // بالظبط `LightPalette.primary` بتاع الثيم الأساسي — فالاختبار (`everySkinHasItsOwnPalette`)
        // كان بيشوف الثيمين نفس اللون، والدكتور طلب «base» يبقى ثيم مستقل مش نسخة.
        // الإزاحة صغيرة عشان يفضل في عيلة النموذج، وكبيرة عشان يبقى لون مختلف فعلاً.
        primary = Color(0xFF0F8B80), primaryDark = Color(0xFF0B6F66), primaryWeak = Color(0xFFEEF4F2),
        // --accent #e0b85c (ذهبي) — و--accent-weak/accent-line **محسوبين**:
        // الذهبي ١٢٪ و٣٠٪ فوق السطح الأبيض (النموذج مابيعرّفهمش كتوكنز).
        accent = Color(0xFFE0B85C), accentWeak = Color(0xFFF9F3E7), accentLine = Color(0x4DE0B85C),
        danger = Color(0xFFD9534F), dangerWeak = Color(0xFFFDECEA),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFFFDF6E3),
        ok = Color(0xFF17A06B), okWeak = Color(0xFFE8F8EC),
        info = Color(0xFF0D9488), infoWeak = Color(0xFFE7F2FB),
        // --accent-ink #14110a = الحبر فوق الأكسنت الذهبي.
        onFill = Color(0xFF14110A), glassVeil = Color(0xFFFFFFFF), iconInk = Color(0xFF0E2B28),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),
    dark = Palette(
        // --page-bg #08090b · --bg #0b0f13 · --surface #12171c · --surface-2 #0e1318 · --surface-3 #1a2128
        bg = Color(0xFF0B0F13), surface = Color(0xFF12171C), surface2 = Color(0xFF0E1318),
        // --ink #f1f5f3 · --ink-2 #9dabaa · --line rgba(255,255,255,.08)
        text = Color(0xFFF1F5F3), muted = Color(0xFF9DABAA), line = Color(0x14FFFFFF),
        primary = Color(0xFF0F8B80), primaryDark = Color(0xFF0B6F66), primaryWeak = Color(0xFF1A2128),
        accent = Color(0xFFE0B85C), accentWeak = Color(0xFF2A2318), accentLine = Color(0x38E0B85C),
        danger = Color(0xFFD9534F), dangerWeak = Color(0xFF2B2018),
        warn = Color(0xFFF5B54A), warnWeak = Color(0xFF362D17),
        ok = Color(0xFF17A06B), okWeak = Color(0xFF212619),
        info = Color(0xFF0D9488), infoWeak = Color(0xFF16262A),
        onFill = Color(0xFF14110A), glassVeil = Color(0xFF12171C), iconInk = Color(0xFFF1F5F3),
        glassSheen = Color(0xFFFFFFFF), glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF), glassShadow = Color(0xFF000000)
    ),

    // --r-card 18 · --r-btn 14 · --r-chip 10 · --nav-radius 0 (شريط من الحرف للحرف)
    shapes = SkinShapes(
        card = 18.dp, button = 14.dp, chip = 10.dp,
        bar = 14.dp, barItem = 12.dp,
        borderWidth = 1.dp, cardPadding = 16.dp,
        bodyTop = 16.dp, bodySide = 16.dp, bodyBottom = 84.dp, bodyGap = 16.dp,
        hairline = Color(0x1F0B5F58)
    ),
    cardStyle = CardStyle.FLAT,

    // --dur 320ms · --ease cubic-bezier(.33,1,.68,1) · الانتقال ٨px رأسي (النموذج)
    motion = SkinMotion(
        screenMs = 320, slideDp = 8, cardScale = 0.94f,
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
        // **مفيش كبسولة ومفيش هالة**: التاب المختار لونه بس (`--icon-sel`).
        pill = Color(0x00000000), footLine = Color(0x1F0B5F58),
        iconInkLight = Color(0xFF0D9488), labelInkLight = Color(0xFF0E2B28),
        activePill = Color(0x00000000), activePillInk = Color(0xFF0D9488),
        activePillBorder = null,
        // --bar-bg rgba(244,246,248,.94) · --nav-bg rgba(255,255,255,.97)
        pillFill = Color(0xF0F4F6F8), pillFillDark = Color(0xEB0B0F13)
    ),

    // --hero-bg linear-gradient(135deg, #0f766e 0%, #0b5f58 100%) · --hero-ink #ffffff
    hero = SkinHero(
        start = Color(0xFF0F766E), mid = null, end = Color(0xFF0B5F58),
        onHero = Color(0xFFFFFFFF),
        dateInk = Color(0xFFFFFFFF),
        angleDeg = 135.0f, sheenAlpha = 0.0f, radiusDp = 18,
        // --hero-shadow 0 12px 26px -20px rgba(11,95,88,.8)
        shadow = Color(0xCC0B5F58)
    ),
    heroDark = SkinHero(
        start = Color(0xFF12756A), mid = null, end = Color(0xFF0B4F47),
        onHero = Color(0xFFF0FBF7),
        dateInk = Color(0xFFF0FBF7),
        angleDeg = 135.0f, sheenAlpha = 0.0f, radiusDp = 18,
        // --hero-shadow 0 12px 30px -18px rgba(13,148,136,.9)
        shadow = Color(0xE60D9488)
    ),
    // --hero-btn-bg #ffffff / --hero-btn-ink #0b5f58 (نهارًا) · #e0b85c / #16130a (ليلًا)
    heroButton = SkinButton(
        bg = Color(0xFFFFFFFF),
        ink = Color(0xFF0B5F58),
        border = null, shadow = null
    ),

    // --card-shadow 0 8px 20px -18px rgba(11,60,55,.5) — الإزاحة والانتشار محفوظين
    cardShadow = SkinShadow(0, 8, 20, -18, Color(0x800B3C37)),
    cardShadowDark = SkinShadow(0, 10, 26, -22, Color(0xE6000000)),

    // --btn-border 1px solid transparent · --btn-shadow none
    button = SkinButton(
        bg = Color(0xFF0D9488), ink = Color(0xFFFFFFFF), border = null, shadow = null,
        shadowKind = ButtonShadowKind.NONE, shadowDp = 0
    ),
    cardFillAlpha = 1f,
    ghostButton = SkinButton(
        bg = Color(0x1F0D9488), ink = Color(0xFF0D9488), border = Color(0x4D0D9488), shadow = null
    ),

    // --bg-glow radial-gradient(120% 60% at 80% -10%, rgba(13,148,136,.12), transparent 60%)
    bgGlow = SkinGlow(
        colorLight = Color(0x1F0D9488), colorDark = Color(0x380D9488),
        centerXPct = 0.80f, centerYPct = -0.10f,
        radiusPct = 1.20f, radiusYPct = 0.60f, stopPct = 0.60f
    ),
    barBg = Color(0xF0F4F6F8), barBgDark = Color(0xEB0B0F13),
    easing = SkinEasing(0.33f, 1f, 0.68f, 1f),
    // --icon-fill none · --icon-sw 1.7 · مفيش دوران
    icons = SkinIcons(sizeDp = 22, set = IconSet.OUTLINE, selectedRotationDeg = 0f),
    // --font "Almarai"
    fontKey = "almarai"
)

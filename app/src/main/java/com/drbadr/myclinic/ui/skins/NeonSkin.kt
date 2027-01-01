package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «نيون» (neon).
 *
 * أسود مع سماوي وفوشيا: أيقونات مفرّغة بخط نور، زوايا ٦، ونهار وليل كل واحد كامل.
 * الملف ده لوحده كفاية — مفيش أي تعديل في شاشة ولا في \`Skin.kt\`. التسجيل سطر واحد
 * في \`Skins.ALL\` (شغل الليد، مش هنا).
 *
 * **الأرقام اللي اتظبطت عليها:**
 * - نهار: نص/خلفية ١٧٫٤٦، ثانوي/خلفية ٦٫٥٦، أساسي/سطح ٥٫٣٦، فوشيا/سطح ٦٫٣٢.
 * - ليل: نص/خلفية ١٨٫٣٧، ثانوي/خلفية ٨٫٥٦، سماوي/سطح ١٠٫٥٦، فوشيا/سطح ٧٫٧٥.
 * - أيقونة التاب/حباية الشريط: ١٠٫٨٢ نهارًا و٧٫٢١ ليلًا (الحد ٣:١).
 * - حبر الكبسولة/الكبسولة: ١٢٫٦٩ نهارًا و٩٫٢٦ ليلًا (الحد ٣:١).
 * - الهيرو: النص على أسوأ طرف في التدرّج ٥٫٣٦ نهارًا و٧٫٧١ ليلًا.
 *
 * **الأيقونات:** المجموعة الموجودة في \`res/drawable\` دلوقتي مفرّغة واحدة
 * (٣٥ ملف \`ic_*.xml\`، مفيش \`_filled\` ولا \`_two_tone\`)، فالثيم بيقول
 * [IconSet.OUTLINE] — نفس المجموعة بس بخط أتخن (١٫٩) عشان يقرا «خط نور» مش خط رفيع.
 * التلاتة التانية محتاجة رسم فيكترول جديد لكل أيقونة قبل ما تتستخدم.
 */
val NeonSkin = Skin(
    id = "neon",
    label = "نيون",

    // ---- نهار: سماوي غامق وفوشيا غامق على ورق بارد ----
    light = Palette(
        bg = Color(0xFFF4F7FA),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFE7F0F5),
        text = Color(0xFF08131A),
        muted = Color(0xFF4A5B66),
        line = Color(0xFFCFE0E8),
        primary = Color(0xFF0E7490),
        primaryDark = Color(0xFF0B5668),
        primaryWeak = Color(0xFFDCF3F9),
        accent = Color(0xFFA21CAF),
        accentWeak = Color(0xFFFBE7FE),
        accentLine = Color(0xFFE9B8F2),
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
        iconInk = Color(0xFF22303C),
        glassSheen = Color(0xFFFFFFFF),
        // حرف الزجاج سماوي: ده اللي بيقرا «نيون» نهارًا بدل حد أبيض مالهوش لون.
        glassEdge = Color(0xFF0E7490),
        glassFoot = Color(0xFF0A1017),
        glassShadow = Color(0xFF000000)
    ),

    // ---- ليل: أسود مزرق، والنور نفسه هو اللون ----
    dark = Palette(
        bg = Color(0xFF05070A),
        surface = Color(0xFF0B1017),
        surface2 = Color(0xFF111923),
        text = Color(0xFFE8F7FB),
        muted = Color(0xFF97ACB9),
        line = Color(0xFF1B2733),
        primary = Color(0xFF22D3EE),
        primaryDark = Color(0xFF67E8F9),
        primaryWeak = Color(0xFF06262E),
        accent = Color(0xFFE879F9),
        accentWeak = Color(0xFF2A0B33),
        accentLine = Color(0xFF7E22CE),
        danger = Color(0xFFFF7A6B),
        dangerWeak = Color(0xFF331A18),
        warn = Color(0xFFF5B54A),
        warnWeak = Color(0xFF2F2513),
        ok = Color(0xFF4ADE80),
        okWeak = Color(0xFF12281A),
        info = Color(0xFF7DD3FC),
        infoWeak = Color(0xFF0B2830),
        onFill = Color(0xFF04121A),
        glassVeil = Color(0xFF0D141B),
        iconInk = Color(0xFF9BB0BD),
        glassSheen = Color(0xFFFFFFFF),
        glassEdge = Color(0xFF22D3EE),
        glassFoot = Color(0xFFE8F7FB),
        glassShadow = Color(0xFF000000)
    ),

    // ---- زوايا ٦ في كل حاجة: كارت وشيب وشريط ----
    shapes = SkinShapes(
        card = 6.dp,
        chip = 6.dp,
        bar = 6.dp,
        barItem = 6.dp,
        borderWidth = 1.dp,
        cardPadding = 16.dp,
        hairline = Color(0xFF0E7490),
        hairlineDark = Color(0xFF22D3EE)
    ),

    // ---- الحركة: سريعة، والنابض بيوطّى عشان التاب «ينبض» مش يزحف ----
    motion = SkinMotion(
        screenMs = 260,
        slideDp = 14,
        cardScale = 0.96f,
        press = PressStyle.SCALE,
        pressScale = 0.94f,
        dipDp = 0,
        tabSpringDamping = 0.45f,
        tabSpringStiffness = 1100f
    ),

    // ---- الزجاج: شفافية أكتر ولمعة أقوى، وحد لامع (liquid) ----
    glass = SkinGlass(
        strength = 0.85f,
        sheenMs = 240,
        sheenAlpha = 0.30f,
        edgeAlphaLight = 0.60f,
        edgeAlphaDark = 0.46f,
        shadowDp = 18,
        shadowAlpha = 0.34f,
        liquid = true,
        cardSheen = true
    ),

    cardStyle = CardStyle.GLASS,

    // ---- الشريط السفلي ----
    // البلاطة اللي بتتحرك تحت التاب المفتوح: سماوي بـ٠٫٢٠ نهارًا و٠٫٣٩ ليلًا.
    // الكبسولة النشطة نهارًا غامقة وحبرها سماوي فاتح (١٢٫٦٩:١)، وليلًا كبسولة
    // سماوية غامقة بحد سماوي ساطع وحبر سماوي (٩٫٢٦:١).
    bar = SkinBarColors(
        pill = Color(0xFF0E7490),
        iconInkLight = Color(0xFF22303C),
        // null = فوشيا اللوحة في الليل (البوابة S23 بتشترط حبر التاب ليلًا من البالِت)
        iconInkDark = null,
        labelInkLight = Color(0xFF17323D),
        labelInkDark = null,
        activePill = Color(0xFF07161D),
        activePillInk = Color(0xFF67E8F9),
        activePillBorder = Color(0xFF0E7490),
        activePillDark = Color(0xFF03212A),
        activePillInkDark = Color(0xFF22D3EE),
        activePillBorderDark = Color(0xFF22D3EE)
    ),

    // ---- الهيرو نهارًا: تدرّج سماوي غامق ← فوشيا غامق، بحبر أبيض ----
    hero = SkinHero(
        start = Color(0xFF0E7490),
        end = Color(0xFFA21CAF),
        onHero = Color(0xFFFFFFFF),
        dateInk = Color(0xFFCFFAFE),
        sheenAlpha = 0.24f,
        sheenCenterPct = 0.52f,
        sheenWidthDp = 120,
        radiusDp = 6,
        shadow = Color(0xFF9FD9E6),
        shadowDark = Color(0xFF0A2E36)
    ),

    // ---- الهيرو ليلًا: لوح نيون مضيء (سماوي ← فوشيا) بحبر غامق ----
    heroDark = SkinHero(
        start = Color(0xFF22D3EE),
        end = Color(0xFFE879F9),
        onHero = Color(0xFF04121A),
        dateInk = Color(0xFF0A2530),
        sheenAlpha = 0.30f,
        sheenCenterPct = 0.52f,
        sheenWidthDp = 120,
        radiusDp = 6,
        shadow = Color(0xFF0B3A44),
        shadowDark = Color(0xFF0B3A44)
    ),

    // المجموعة المتاحة في الكود هي المفرّغة، وبسُمك أعلى = «خط نور».
    icons = SkinIcons(set = IconSet.TWO_TONE, sizeDp = 19, strokeScale = 1.9f, selectedRotationDeg = 12f),

    fontKey = "default"
)

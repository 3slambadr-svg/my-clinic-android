package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «مرح» (bubbly).
 *
 * عيلة الألوان: مرجاني (primary/الهيرو/كبسولة التاب النشط) + أصفر (accent/شيبس
 * التحذير وطرف الهيرو) + نعناعي (ok/لون الشريط السفلي). الشكل كبسولات: كارت ٣٤،
 * شيبس ٩٩ (كبسولة كاملة)، شريط ٣٤، حد ١٫٥.
 *
 * **الحركة:** نابض التاب ٠٫٤٢ (زنبرك واضح، فوق الأوفرشوت)، والضغط SCALE لـ٠٫٩٠ —
 * الأيقونة تنط وتتمط تحت الصباع. سقف التطبيق ٣٥٠ms والثيم كله تحته (٣٠٠).
 *
 * **الأرقام اللي اتظبطت عليها البالِتات** (نفس أزواج S22 اللي البوابة بتقيسها،
 * والقياس محسوب على الهيكس اللي تحت بالحرف):
 *   نهار: text/bg 16.34 · text/surface 17.29 · muted/surface 7.83 · muted/bg 7.39 ·
 *        primaryDark/primaryWeak 5.68 · accent/surface 5.93 · accent/accentWeak 5.28 ·
 *        onFill/primary 4.78 · onFill/accent 5.93 · ok/okWeak 4.72 · danger/dangerWeak 5.49 ·
 *        warn/warnWeak 6.00 · info/infoWeak 5.59 · primary/surface 4.78 · iconInk/glassVeil 12.26 ·
 *        accent/glassVeil 5.93.
 *   ليل:  text/bg 17.13 · text/surface 16.01 · muted/surface 8.03 · muted/bg 8.59 ·
 *        primaryDark/primaryWeak 8.87 · accent/surface 12.17 · accent/accentWeak 10.00 ·
 *        onFill/primary 7.63 · onFill/accent 12.21 · ok/okWeak 8.68 · danger/dangerWeak 6.85 ·
 *        warn/warnWeak 9.38 · info/infoWeak 8.86 · primary/surface 7.60 · iconInk/glassVeil 17.30 ·
 *        accent/glassVeil 12.00.
 *   الشريط: أيقونة نشطة/كبسولة نهارًا 4.78 وليلًا 7.63 · أيقونة مقفولة/كبسولة 12.26 و١٧٫٣٠ ·
 *        تسمية نشطة/كبسولة 5.84 (نهار) و٥٫٣٣ على صبغة الشريط (ليل).
 *
 * **اللي الثيم ده مابيقدرش يقوله:** `IconSet` مفيش غير `OUTLINE` ليه فيكترول في
 * `res/drawable` (٣٥ أيقونة كلها خط)، ومفيش أي كود بيقرا `SkinIcons` أصلًا — فالسُمك
 * والمقاس هنا تعريف للعقد، والرسم المليان محتاج فيكترول جديدة.
 *
 * ملف واحد + سطر في `Skins.ALL` — مفيش أي تعديل تاني.
 */
val BubblySkin = Skin(
    id = "bubbly",
    label = "مرح",

    // ---- نهار ----
    light = Palette(
        // خلفية دافية وردي-كريمي، كروت بيضة، وشيبس مشمشي فاتح.
        bg = Color(0xFFFFF7F2),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFFFEDE4),
        text = Color(0xFF2A1512),
        muted = Color(0xFF6B4A42),
        line = Color(0xFFF6D8CB),
        // المرجاني. ٤٫٧٨ على الأبيض، وأبيض فوقه ٤٫٧٨ — فوق حد ٤٫٥ للاتنين.
        primary = Color(0xFFD23B23),
        primaryDark = Color(0xFFA82C1B),
        primaryWeak = Color(0xFFFFE3DB),
        // الأصفر كلون حبر: عنبري غامق. الأصفر الفاتح (FFD166) مش بيوصل ٤٫٥ كحبر
        // على كارت أبيض — فالأصفر الفاتح مكانه الهيرو والكبسولة، والحبر عنبري.
        accent = Color(0xFF8A5A00),
        accentWeak = Color(0xFFFFF1CC),
        accentLine = Color(0xFFF2D48A),
        danger = Color(0xFFB42318),
        dangerWeak = Color(0xFFFFE5E1),
        warn = Color(0xFF8A4B00),
        warnWeak = Color(0xFFFFEFD1),
        // النعناعي: أخضر غامق مقروء، والنعناعي الفاتح في خلفيته.
        ok = Color(0xFF0B7A57),
        okWeak = Color(0xFFDDF7EC),
        info = Color(0xFF1B5FA8),
        infoWeak = Color(0xFFE4F0FB),
        onFill = Color(0xFFFFFFFF),
        glassVeil = Color(0xFFFFFFFF),
        iconInk = Color(0xFF4A2E28),
        glassSheen = Color(0xFFFFFFFF),
        glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFF3A2018),
        glassShadow = Color(0xFF000000)
    ),

    // ---- ليل ----
    dark = Palette(
        // ليل دافي بلمسة مشمشية، مش أسود بارد.
        bg = Color(0xFF171011),
        surface = Color(0xFF221619),
        surface2 = Color(0xFF2C1D20),
        text = Color(0xFFFFF2EC),
        muted = Color(0xFFC7A9A0),
        line = Color(0xFF3B282B),
        // نفس المرجاني مرفوع للوضع الليلي، والحبر فوقه غامق.
        primary = Color(0xFFFF8A6B),
        primaryDark = Color(0xFFFFB39C),
        primaryWeak = Color(0xFF3B1D16),
        accent = Color(0xFFFFD166),
        accentWeak = Color(0xFF34280E),
        accentLine = Color(0xFF6B5320),
        danger = Color(0xFFFF8A7A),
        dangerWeak = Color(0xFF3A1A16),
        warn = Color(0xFFFFC46B),
        warnWeak = Color(0xFF33260F),
        ok = Color(0xFF6FE3B0),
        okWeak = Color(0xFF123329),
        info = Color(0xFF9CC8F5),
        infoWeak = Color(0xFF13253A),
        onFill = Color(0xFF2A1210),
        glassVeil = Color(0xFF22181A),
        iconInk = Color(0xFFFFFFFF),
        glassSheen = Color(0xFFFFFFFF),
        glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF),
        glassShadow = Color(0xFF000000)
    ),

    // ---- الشكل: كبسولات ----
    shapes = SkinShapes(
        card = 34.dp,
        chip = 99.dp,
        bar = 34.dp,
        barItem = 26.dp,
        borderWidth = 1.5.dp,
        cardPadding = 18.dp,
        hairline = Color(0xFFF2B6A3),
        hairlineDark = Color(0xFF5A3A32)
    ),
    cardStyle = CardStyle.GLASS,

    // ---- الحركة: زنبرك واضح ----
    motion = SkinMotion(
        screenMs = 300,
        slideDp = 26,
        cardScale = 0.90f,
        press = PressStyle.SCALE,
        // ٠٫٩٠ = تمطيط باين عند الدوس، جوه مدى العقد (٠٫٨…١).
        pressScale = 0.90f,
        dipDp = 0,
        // ٠٫٤٢ تخميد منخفض = أوفرشوت: الأيقونة تعدّي مكانها وترجع.
        tabSpringDamping = 0.42f,
        tabSpringStiffness = 700f
    ),

    // ---- الزجاج: ألمع وأسخن من الافتراضي ----
    glass = SkinGlass(
        strength = 1.05f,
        sheenMs = 300,
        sheenAlpha = 0.26f,
        edgeAlphaLight = 0.70f,
        edgeAlphaDark = 0.45f,
        shadowDp = 24,
        shadowAlpha = 0.26f,
        liquid = true,
        cardSheen = true
    ),

    // ---- الشريط السفلي ----
    // صبغة الشريط نعناعية (٢٠٪ نهارًا / ٣٩٪ ليلًا جوه Shell.kt)، والكبسولة النشطة
    // مرجاني مليان: مرجاني على نعناعي فاتح = أوضح تباين في الشريط.
    bar = SkinBarColors(
        pill = Color(0xFF35C08A),
        iconInkLight = Color(0xFFA82C1B),
        iconInkDark = Color(0xFFFFC7B6),
        labelInkLight = Color(0xFFA82C1B),
        labelInkDark = Color(0xFFFFC7B6),
        activePill = Color(0xFFD23B23),
        activePillInk = Color(0xFFFFFFFF),
        activePillBorder = Color(0xFF8A2214),
        activePillDark = Color(0xFFFF8A6B),
        activePillInkDark = Color(0xFF2A1210),
        activePillBorderDark = Color(0xFF7A1F0E)
    ),

    // ---- الهيرو: مرجاني → أصفر ----
    hero = SkinHero(
        start = Color(0xFFFF8F6B),
        end = Color(0xFFFFC94D),
        onHero = Color(0xFF3B1408),
        dateInk = Color(0xFF4A2010),
        sheenAlpha = 0.24f,
        sheenCenterPct = 0.55f,
        sheenWidthDp = 130,
        radiusDp = 30,
        shadow = Color(0xFFE9A48F),
        shadowDark = Color(0xFF0B0503)
    ),
    heroDark = SkinHero(
        start = Color(0xFF9C3A24),
        end = Color(0xFF7E5C10),
        onHero = Color(0xFFFFF2EC),
        dateInk = Color(0xFFFFE8D8),
        sheenAlpha = 0.22f,
        sheenCenterPct = 0.55f,
        sheenWidthDp = 130,
        radiusDp = 30,
        shadow = Color(0xFF0B0503)
    ),

    // ---- الأيقونات ----
    // المجموعة المتاحة دلوقتي هي OUTLINE بس (كل الـ٣٥ فيكترول في res/drawable خطوط)،
    // فالثيم بيطلبها أتخن وأكبر بدل ما يطلب FILLED اللي ملوش رسم.
    icons = SkinIcons(
        set = IconSet.FILLED,
        sizeDp = 22,
        strokeScale = 2.2f,
        selectedRotationDeg = 10f
    ),
    fontKey = "default"
)

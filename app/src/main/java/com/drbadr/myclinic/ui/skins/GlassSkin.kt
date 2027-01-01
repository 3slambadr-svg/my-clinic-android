package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «زجاجي» (glass).
 *
 * زجاج حقيقي بضباب: كروت شفافة، حواف ٢٤، تدرّج أزرق ← بنفسجي، وأيقونات مفرغة بخط رفيع.
 * الأيقونة المختارة بتلمع على كبسولة فاتحة بحد أزرق، والحركة هادية (نابض أبطأ من الافتراضي)
 * عشان «تعوم» بدل ما تنقز.
 *
 * الملف ده لوحده كفاية: بالِت نهار وبالِت ليل + الشكل + الحركة + الزجاج + الهيرو نهار وليل.
 * مفيش أي تعديل في شاشة ولا في مكان تاني. التسجيل سطر واحد في `Skins.ALL`.
 *
 * التباين محسوب لكل زوج لوني الشاشات فعلاً بترسمه (نفس قايمة البوابة S22) على الوضعين،
 * والنص/الخلفية ≥ 4.5 والأيقونة/الكبسولة ≥ 3. الأرقام في تقرير التسليم.
 */
val GlassSkin = Skin(
    id = "glass",
    label = "زجاجي",
    light = Palette(
        // نهار: أزرق باهت جداً، والكارت أبيض ٠٫٦٢ فوقه فبيبان زجاج مش لوح.
        bg = Color(0xFFEDF1FE),
        surface = Color(0xFFFFFFFF),
        surface2 = Color(0xFFE7ECFF),
        text = Color(0xFF0E1330),
        muted = Color(0xFF4A5478),
        line = Color(0xFFD5DDF7),
        primary = Color(0xFF3B5BDB),
        primaryDark = Color(0xFF2946B4),
        primaryWeak = Color(0xFFE4E9FF),
        accent = Color(0xFF6D45E8),
        accentWeak = Color(0xFFF1ECFF),
        accentLine = Color(0xFFD8CBFF),
        danger = Color(0xFFB42318),
        dangerWeak = Color(0xFFFDECEA),
        warn = Color(0xFF8A5A08),
        warnWeak = Color(0xFFFEF6E4),
        ok = Color(0xFF0B6B3A),
        okWeak = Color(0xFFE6F7EE),
        info = Color(0xFF1B5FAE),
        infoWeak = Color(0xFFE6F0FB),
        onFill = Color(0xFFFFFFFF),
        glassVeil = Color(0xFFFFFFFF),
        iconInk = Color(0xFF2A3358),
        glassSheen = Color(0xFFFFFFFF),
        glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFF46527A),
        glassShadow = Color(0xFF0A1030)
    ),
    dark = Palette(
        // ليل: كحلي غامق بتدرّج بنفسجي في الهيرو، والزجاج أفتح من الخلفية عمداً.
        bg = Color(0xFF070A18),
        surface = Color(0xFF0E1430),
        surface2 = Color(0xFF151D3E),
        text = Color(0xFFE9EDFB),
        muted = Color(0xFFA0AAD0),
        line = Color(0xFF232D52),
        primary = Color(0xFF8CA0FF),
        primaryDark = Color(0xFFA5B4FF),
        primaryWeak = Color(0xFF141B3C),
        accent = Color(0xFFC3ADFF),
        accentWeak = Color(0xFF1B1546),
        accentLine = Color(0xFF3A3272),
        danger = Color(0xFFFF8A7A),
        dangerWeak = Color(0xFF331A18),
        warn = Color(0xFFF5B54A),
        warnWeak = Color(0xFF2F2513),
        ok = Color(0xFF5BD99B),
        okWeak = Color(0xFF102A1D),
        info = Color(0xFF9CC0F5),
        infoWeak = Color(0xFF12203A),
        onFill = Color(0xFF0A0F26),
        glassVeil = Color(0xFF131A36),
        iconInk = Color(0xFFFFFFFF),
        glassSheen = Color(0xFFFFFFFF),
        glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF),
        glassShadow = Color(0xFF000000)
    ),
    shapes = SkinShapes(
        card = 24.dp,
        chip = 99.dp,
        bar = 30.dp,
        barItem = 22.dp,
        borderWidth = 1.dp,
        cardPadding = 16.dp,
        hairline = Color(0xFFC2CFF4),
        hairlineDark = Color(0xFF2E3C6B)
    ),
    motion = SkinMotion(
        screenMs = 300,
        slideDp = 20,
        cardScale = 0.94f,
        press = PressStyle.SCALE,
        pressScale = 0.97f,
        dipDp = 0,
        // نابض أبطأ وأطرى من الافتراضي: الكبسولة «بتعوم» بين التابات بدل ما تقفز.
        tabSpringDamping = 0.62f,
        tabSpringStiffness = 800f
    ),
    glass = SkinGlass(
        // أقل من ١ = شفافية أكتر، ولسه فوق الحد الآمن (GlassSpec.veil بيقصّ عند ٠٫٦٠).
        strength = 0.92f,
        sheenMs = 260,
        sheenAlpha = 0.26f,
        edgeAlphaLight = 0.66f,
        edgeAlphaDark = 0.44f,
        shadowDp = 28,
        shadowAlpha = 0.30f,
        liquid = true,
        cardSheen = true
    ),
    cardStyle = CardStyle.GLASS,
    bar = SkinBarColors(
        // بلاطة الشريط: صبغة أزرق في الوضعين (٠٫٢٠ نهاراً و٠٫٣٩ ليلاً) — أغمق من الحباية
        // الفاتحة، فالشريط بيقرا زجاج.
        pill = Color(0xFF4C6EF5),
        iconInkLight = Color(0xFF2946B4),
        iconInkDark = Color(0xFFA9BCFF),
        labelInkLight = Color(0xFF2946B4),
        labelInkDark = Color(0xFFA9BCFF),
        // الكبسولة الفاتحة: حبر أزرق ٦٫٢٧:١ عليها، و٧٫٠٨:١ على الصفحة لو التسمية طلعت برّاها.
        activePill = Color(0xFFDCE3FF),
        activePillInk = Color(0xFF2946B4),
        activePillBorder = Color(0xFF4C6EF5),
        activePillBorderDark = Color(0xFF6E86FF),
        activePillDark = Color(0xFF1D2650),
        activePillInkDark = Color(0xFFA9BCFF)
    ),
    hero = SkinHero(
        start = Color(0xFF3B5BDB),
        end = Color(0xFF6D45E8),
        onHero = Color(0xFFFFFFFF),
        dateInk = Color(0xFFE8EDFF),
        sheenAlpha = 0.22f,
        sheenCenterPct = 0.52f,
        sheenWidthDp = 120,
        radiusDp = 24,
        shadow = Color(0xFFC7D2FE),
        shadowDark = Color(0xFF141A3C)
    ),
    heroDark = SkinHero(
        start = Color(0xFF3D4FD8),
        end = Color(0xFF6A3FE0),
        onHero = Color(0xFFFFFFFF),
        dateInk = Color(0xFFE2E6FF),
        sheenAlpha = 0.18f,
        sheenCenterPct = 0.52f,
        sheenWidthDp = 120,
        radiusDp = 24,
        shadow = Color(0xFF141A3C),
        shadowDark = Color(0xFF05070F)
    ),
    // الخط الرفيع هو اللي بيدّي إحساس الزجاج. مجموعة الأيقونات الوحيدة الموجودة في الكود
    // هي المفرغة (`ic_*.xml`) — مفيش نسخة مليانة ولا خطين، فالتنويع محتاج رسم.
    icons = SkinIcons(set = IconSet.OUTLINE, sizeDp = 19, strokeScale = 1.3f, selectedRotationDeg = -8f),
    fontKey = "default"
)

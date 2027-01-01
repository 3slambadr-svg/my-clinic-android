package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

/**
 * ثيم «هادي» (minimal).
 *
 * الملف ده لوحده كفاية: بالِت نهار وبالِت ليل + الشكل + الحركة + الزجاج + الشريط.
 * مفيش أي تعديل في شاشة ولا في `Skin.kt` ولا في `Skins.ALL` من هنا — التسجيل سطر
 * واحد في `Skins.ALL`.
 *
 * **الوصف:** بيج دافي وأخضر زيتوني، مساحات واسعة، حواف ١٢، وأيقونات خطية رفيعة.
 * الكارت مصمت بحد رفيع ([CardStyle.FLAT]) مش زجاج: «هادي» يعني سطح مقروء من أول
 * نظرة، والتباين محسوب على السطح المصمت مش على كارت شفاف.
 *
 * **التباين المقيس** (نفس أزواج البوابة S22، نص ≥ ٤٫٥ وأيقونة ≥ ٣):
 * نهار — نص/خلفية 13.90، نص/كارت 15.16، ثانوي/كارت 6.09، ثانوي/خلفية 5.58،
 * ذهبي/كارت 5.36، حبر الزر/تعبئة الزيتوني 6.15، حبر الزر/التعبئة الرملية 5.45،
 * أيقونة الشريط/الكبسولة 7.81، حبر التاب المفتوح جوه الكبسولة 8.29.
 * ليل — نص/خلفية 15.41، نص/كارت 14.15، ثانوي/كارت 7.17، رمل/كارت 9.60،
 * حبر الزر/تعبئة الزيتوني 8.70، أيقونة الشريط/الكبسولة 13.57،
 * أيقونة التاب المفتوح جوه كبسولة الليل 9.64، حبر التاب المفتوح ليلًا (accent) 9.21.
 *
 * **اللي مش موجود هنا:** ألوان رمز التحميل (`qrPaper`/`qrInk`) سايبها على
 * الافتراضي أبيض/أسود بقصد — ده أوضح تباين للماسح، والثيم مابيغيّرهوش.
 */
val MinimalSkin = Skin(
    id = "minimal",
    label = "هادي",

    // ---- البالِت: نهار وليل، كل واحد كامل ----
    light = Palette(
        bg = Color(0xFFF6F3EA),
        surface = Color(0xFFFFFDF7),
        surface2 = Color(0xFFEFEADC),
        text = Color(0xFF22261C),
        muted = Color(0xFF5E6355),
        line = Color(0xFFE1DBCB),
        primary = Color(0xFF56682F),
        primaryDark = Color(0xFF3F4D20),
        primaryWeak = Color(0xFFEBEFDC),
        accent = Color(0xFF7F6634),
        accentWeak = Color(0xFFF6EEDA),
        accentLine = Color(0xFFE4D5B0),
        danger = Color(0xFFB3261E),
        dangerWeak = Color(0xFFFAE9E6),
        warn = Color(0xFF8A5A05),
        warnWeak = Color(0xFFFBF1DC),
        ok = Color(0xFF3E6B34),
        okWeak = Color(0xFFE9F0E0),
        info = Color(0xFF2F5C7A),
        infoWeak = Color(0xFFE7EEF3),
        onFill = Color(0xFFFFFFFF),
        glassVeil = Color(0xFFFDFBF4),
        iconInk = Color(0xFF4C5244),
        glassSheen = Color(0xFFFFFFFF),
        glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFF3B3A30),
        glassShadow = Color(0xFF000000)
    ),
    dark = Palette(
        bg = Color(0xFF12140E),
        surface = Color(0xFF1B1D15),
        surface2 = Color(0xFF24271C),
        text = Color(0xFFEDEAE0),
        muted = Color(0xFFA7AA97),
        line = Color(0xFF2E3126),
        primary = Color(0xFFA9BA7E),
        primaryDark = Color(0xFFC2D19B),
        primaryWeak = Color(0xFF262C1A),
        accent = Color(0xFFD8C08C),
        accentWeak = Color(0xFF2C2718),
        accentLine = Color(0xFF4A4229),
        danger = Color(0xFFE89284),
        dangerWeak = Color(0xFF331B18),
        warn = Color(0xFFE5C07A),
        warnWeak = Color(0xFF2E2712),
        ok = Color(0xFF9BCE85),
        okWeak = Color(0xFF16250F),
        info = Color(0xFF9AC0D6),
        infoWeak = Color(0xFF15222A),
        onFill = Color(0xFF14160F),
        glassVeil = Color(0xFF1E2118),
        iconInk = Color(0xFFEDEAE0),
        glassSheen = Color(0xFFFFFFFF),
        glassEdge = Color(0xFFFFFFFF),
        glassFoot = Color(0xFFFFFFFF),
        glassShadow = Color(0xFF000000)
    ),

    // ---- الشكل: حواف ١٢ وحشو واسع ----
    // الشريط السفلي سايبه كبسولة زي ما الدكتور وافق عليها (٢٥)، مش ١٢: الحواف
    // الصغيرة للكروت والشيبس، والكبسولة الطايرة شكل اتوافق عليه لوحده.
    shapes = SkinShapes(
        card = 12.dp,
        chip = 12.dp,
        bar = 25.dp,
        barItem = 12.dp,
        borderWidth = 1.dp,
        cardPadding = 18.dp,
        hairline = Color(0xFFDCD5C3),
        hairlineDark = Color(0xFF34382B)
    ),

    // كارت مصمت بحد رفيع، من غير لمعة.
    cardStyle = CardStyle.FLAT,

    // ---- الحركة: تلاشي وتكبير خفيف ----
    // صفر انزلاق = الشاشة بتظهر في مكانها بألفا (Motion.plan بيرجّع FADE/بلا حركة
    // انزلاق)، والتكبير ٠٫٩٧ خفيف على ملف المريض اللي بيفتح من الكارت.
    motion = SkinMotion(
        screenMs = 240,
        slideDp = 0,
        cardScale = 0.97f,
        press = PressStyle.SCALE,
        pressScale = 0.985f,
        dipDp = 0,
        tabSpringDamping = 0.90f,
        tabSpringStiffness = 700f
    ),

    // زجاج أهدى من الافتراضي: لمعة أقصر وأخف، وظل أخف. القوة ١ عشان اللوح
    // يفضل مقروء (veil مش بينزل تحت ٠٫٧٢).
    glass = SkinGlass(
        strength = 1f,
        sheenMs = 160,
        sheenAlpha = 0.10f,
        edgeAlphaLight = 0.35f,
        edgeAlphaDark = 0.25f,
        shadowDp = 16,
        shadowAlpha = 0.18f,
        liquid = false,
        cardSheen = false
    ),

    // ---- الشريط السفلي ----
    // `iconInkDark`/`labelInkDark` سايبهم `null` = حبر التاب المفتوح ليلًا هو
    // `p.accent` الرملي (٩٫٢:١ على كبسولة الليل)، زي ما البوابة S23 بتشترط.
    bar = SkinBarColors(
        pill = Color(0xFF6E7A4E),
        iconInkLight = Color(0xFF4A5730),
        labelInkLight = Color(0xFF3C4726),
        activePill = Color(0xFFDFE5CB),
        activePillInk = Color(0xFF3C4726),
        activePillBorder = Color(0xFF9FAE74),
        activePillDark = Color(0xFF2A3220),
        activePillInkDark = Color(0xFFD6E0B4),
        activePillBorderDark = Color(0xFF6F7F4C)
    ),

    // ---- الهيرو: تدرّج زيتوني هادي، من غير لمعة ولا ظل ----
    hero = SkinHero(
        start = Color(0xFF57673A),
        end = Color(0xFF45532E),
        onHero = Color(0xFFF7F4ED),
        dateInk = Color(0xFFE6EBD6),
        sheenAlpha = 0f,
        sheenCenterPct = 0.5f,
        sheenWidthDp = 100,
        radiusDp = 12,
        shadow = null
    ),
    heroDark = SkinHero(
        start = Color(0xFF3A452A),
        end = Color(0xFF2C3520),
        onHero = Color(0xFFEDEAE0),
        dateInk = Color(0xFFBFCB9E),
        sheenAlpha = 0f,
        sheenCenterPct = 0.5f,
        sheenWidthDp = 100,
        radiusDp = 12,
        shadow = null
    ),

    // أيقونات خطية رفيعة (١٫٤ سُمك). المجموعة المفرّغة هي الوحيدة اللي ليها
    // فيكترول في التطبيق دلوقتي — «تتملي عند الاختيار» محتاجة رسم FILLED،
    // وده شغل رَسْم مش ثيم.
    icons = SkinIcons(
        set = IconSet.OUTLINE,
        sizeDp = 19,
        strokeScale = 1.4f,
        selectedRotationDeg = 0f
    ),

    fontKey = "default"
)

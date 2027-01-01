# عقد الثيم — نسخة واحدة لكل ثيم

كل ثيم = **ملف واحد** في `app/src/main/java/com/drbadr/myclinic/ui/skins/`،
اسمه `<Name>Skin.kt`، وبيرجّع `val <Name>Skin = Skin(...)`.
التسجيل سطر واحد في `Skins.ALL` جوه `Skin.kt` — **مفيش مكان تالت، ومفيش وكيلين في نفس الملف**.

## النموذج مليان (انسخه وبدّل القيم)

```kotlin
package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.Palette

val GlassSkin = Skin(
    id = "glass",
    label = "زجاجي",

    // ---- البالِت: نهار وليل، كل واحد كامل (نفس حقول Palette كلها) ----
    light = Palette(
        bg = Color(0xFFF4F7FF), surface = Color(0xFFFFFFFF), surface2 = Color(0xFFE9EFFF),
        text = Color(0xFF11162B), muted = Color(0xFF5B6480), line = Color(0xFFD5DDF2),
        primary = Color(0xFF3B5BDB), primaryDark = Color(0xFF2B46B0), primaryWeak = Color(0xFFE3E9FF),
        accent = Color(0xFF7048E8), accentWeak = Color(0xFFF0EBFF), accentLine = Color(0xFFD9CEFF),
        danger = Color(0xFFB42318), dangerWeak = Color(0xFFFDECEA),
        warn = Color(0xFFB7791F), warnWeak = Color(0xFFFDF6E3),
        ok = Color(0xFF2F9E44), okWeak = Color(0xFFE8F8EC),
        info = Color(0xFF1971C2), infoWeak = Color(0xFFE7F2FB),
        onFill = Color(0xFFFFFFFF), glassVeil = Color(0xFFFFFFFF),
        iconInk = Color(0xFF11162B), glassSheen = Color(0xFFFFFFFF),
        glassEdge = Color(0xFFFFFFFF), glassFoot = Color(0xFFFFFFFF),
        glassShadow = Color(0xFF000000)
    ),
    dark = Palette(/* نفس الحقول، ألوان الليل */),

    // ---- الشكل ----
    shapes = SkinShapes(
        card = 24.dp, chip = 99.dp, bar = 30.dp, barItem = 22.dp,
        borderWidth = 1.dp, cardPadding = 16.dp,
        hairline = Color(0xFF3B5BDB), hairlineDark = Color(0xFF748FFC)
    ),
    cardStyle = CardStyle.GLASS,

    // ---- الحركة ----
    motion = SkinMotion(
        screenMs = 280, slideDp = 18, cardScale = 0.94f,
        press = PressStyle.SCALE, pressScale = 0.96f, dipDp = 0,
        tabSpringDamping = 0.65f, tabSpringStiffness = 900f
    ),

    // ---- الزجاج ----
    glass = SkinGlass(
        strength = 0.95f, sheenMs = 260, sheenAlpha = 0.22f,
        edgeAlphaLight = 0.55f, edgeAlphaDark = 0.35f,
        shadowDp = 26, shadowAlpha = 0.30f, liquid = true, cardTopLine = Color(0x40FFFFFF)
    ),

    // ---- الشريط السفلي ----
    bar = SkinBarColors(
        activePill = Color(0xFFE3E9FF), activePillInk = Color(0xFF3B5BDB),
        activePillBorder = Color(0xFF3B5BDB),
        activePillDark = Color(0xFF1B2140), activePillInkDark = Color(0xFF9BB0FF),
        activePillBorderDark = Color(0xFF748FFC)
    ),

    // ---- الهيرو ----
    hero = SkinHero(
        start = Color(0xFF4C6EF5), end = Color(0xFF7048E8),
        onHero = Color(0xFFFFFFFF), dateInk = Color(0xFFE3E9FF),
        sheenAlpha = 0.20f, sheenCenterPct = 0.52f, sheenWidthDp = 120,
        radiusDp = 24, shadow = Color(0xFFCBD5F5)
    ),
    heroDark = SkinHero(/* نفس الحقول، ألوان الليل */),

    // ---- الأيقونات والخط ----
    icons = SkinIcons(set = IconSet.OUTLINE, sizeDp = 19, strokeScale = 1.4f, selectedRotationDeg = 0f),
    fontKey = "default"
)
```

## قواعد ثابتة

1. **الأساسي (`default`) مايتلمسش.** أي تغيير في `DefaultSkin` مرفوض.
2. **`null` معناها «زي الافتراضي»**، مش «مفيش». لو الثيم مايقولش `heroDark`، بياخد `hero`.
3. **التباين:** أي نص على خلفية ≥ 4.5:1، وأي أيقونة ≥ 3:1. اللي تحت ده بيتبلّغ عنه برقمه، مش بيتظبط بالساهل.
4. **مفيش ألوان مكتوبة في الشاشات.** كل لون من `Palette` أو من حقول `Skin`.
5. **الحركة ≤ ٤٠٠ms**، وعلى `transform`/`opacity` بس، وأرقام الفلوس مابتتحركش.
6. **التبديل بين الثيمات** انتقال ٢٠٠–٤٠٠ms، ومحترم لـ«تقليل الحركة».

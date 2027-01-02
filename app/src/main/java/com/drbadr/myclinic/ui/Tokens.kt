package com.drbadr.myclinic.ui

import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** تباين WCAG بين لونين: من ١ (متطابقين) لـ٢١ (أسود على أبيض). */
fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}

/**
 * حبر مقروء فوق لون خلفية، ومضمون رياضيًا: بيقارن تباين الغامق والفاتح وياخد الأعلى.
 * بديل عن اختيار حبر بالإيد لكل ثيم — الاختيار بالإيد هو اللي ساب رقم اليوم مش باين.
 */
fun inkOn(bg: Color): Color {
    val dark = Color(0xFF14120C)
    val light = Color(0xFFFFFFFF)
    return if (contrastRatio(bg, dark) >= contrastRatio(bg, light)) dark else light
}

/**
 * لوحة التطبيق القديم (Skin.java) بالهيكس، نهار وليل.
 *
 * كل دور في الشاشة بياخد لونه من هنا، ومافيش دور سايب على بالِت Material الافتراضي:
 * البنفسجي اللي كان بيسرّب في الكروت والشيبس كان من الأدوار اللي محدّدناهاش.
 */
data class Palette(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val text: Color,
    val muted: Color,
    val line: Color,
    val primary: Color,
    val primaryDark: Color,
    val primaryWeak: Color,
    val accent: Color,
    /**
     * حبر الأكسنت — النص/الأيقونة اللي بيتكتبوا **فوق** لون الأكسنت.
     *
     * الافتراضي = الأكسنت نفسه (يعني «مفيش حبر مخصوص») عشان البالِتات القديمة ماتتغيّرش؛
     * الثيمات المولّدة بتحطه صريح من توكن `accentInk` في المواصفة. الحقل ده موجود عشان
     * محدش يحسبه بلمعان اللون — الحساب ده بيدّي حبرين مختلفين في شاشتين.
     */
    /**
     * حبر الهيدر — الاسم والدور اللي فوق شريط الهيدر.
     *
     * **مش [text]** (٢ يناير ٢٠٢٧): في ثيمات شريطها غامق في الوضع النهاري (رويال جولد،
     * بروتال، مينيمال، نيون، بابلّي) كان `text` حبر غامق على شريط غامق — الاسم والدور
     * كانوا مش مقروئين في اللقطات. الافتراضي = [text] عشان أي بالِت مابيحددهوش يفضل
     * زي ما هو بالحرف.
     */
    val onHeader: Color = text,
    /**
     * حبر الأكسنت — **مشتق من لون الأكسنت بالأرقام**، مش لون مختار بالإيد.
     *
     * ٢ يناير ٢٠٢٧: كان الافتراضي `= accent`، يعني النص فوق الأكسنت بنفس لون
     * الخلفية — رقم اليوم المختار في شريط الأيام كان ذهبي على ذهبي في royal_gold
     * ومش باين خالص. والأسوأ: **مفيش ثيم واحد بيحدد `accentInk`**، فالعيب كان في
     * الثمانية كلهم. دلوقتي بيتحسب بالتباين (WCAG) فمستحيل يتساوى مع الخلفية.
     */
    val accentInk: Color = inkOn(accent),
    val accentWeak: Color,
    val accentLine: Color,
    val danger: Color,
    val dangerWeak: Color,
    val warn: Color,
    val warnWeak: Color,
    val ok: Color,
    val okWeak: Color,
    val info: Color,
    val infoWeak: Color,
    /** الحبر فوق تعبئة تركوازي أو أحمر: أبيض نهارًا، #131C24 ليلًا. */
    val onFill: Color,
    /** الزجاج المحايد: أبيض نهارًا وأسود مرفوع ليلًا — من غير أي صبغة. */
    val glassVeil: Color,
    /** حبر الأيقونات غير النشطة جوه الشريط. */
    val iconInk: Color,
    /**
     * الزجاج: لمعة السطح وحرفه وسُمكه وظلّه.
     *
     * الأربعة دول في اللوحة مش أرقام في `Glass.kt` — البوابة بتقرا أي لون ثابت
     * مش متبوّب على اللوحة على إنه نسيان للوضع الليلي، وأبيض ٠٫١ وأسود ٠٫١٦ في
     * نص الـcomposable هو بالظبط اللون اللي بيتنسى.
     */
    val glassSheen: Color,
    val glassEdge: Color,
    val glassFoot: Color,
    val glassShadow: Color,
    /**
     * ورق وحبر رمز التحميل — **أبيض وأسود في الوضعين، مش من ألوان الصفحة**.
     *
     * الماسح بيقرا التباين مش الجمال: رمز بألوان الوضع الليلي (سطح غامق وحبر فاتح)
     * بيترفض أو بيتقراش غلط على كاميرات كتير. فاللونين ثابتين بقرار، ومكانهم هنا
     * عشان البوابة S21 تقراهم من اللوحة مش أرقام في نص الشاشة.
     */
    // **بـdefault مقصود**: الثيمات اللي بتتضاف بعد كده (skins/*.kt) مش لازم تعرف
    // ألوان الـQR — الأبيض/الأسود هو أوضح تباين لمسح الكود، وأي ثيم عايز يغيّرهم بيقولهم.
    val qrPaper: Color = Color(0xFFFFFFFF),
    val qrInk: Color = Color(0xFF000000)
)

val LightPalette = Palette(
    bg = Color(0xFFF4F6F8),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFEEF2F5),
    text = Color(0xFF0F1B24),
    muted = Color(0xFF4A5866),
    line = Color(0xFFDDE5EA),
    primary = Color(0xFF0D9488),
    // أغمق شوية: على كارت الزجاج ٣٠٪ كان 3.77:1 للنص 12sp («عرض الكل»)
    primaryDark = Color(0xFF0B5F58),
    primaryWeak = Color(0xFFE2F5F2),
    accent = Color(0xFFC19A3E),
    accentWeak = Color(0xFFFBF4E3),
    accentLine = Color(0xFFE7D7AC),
    danger = Color(0xFFB42318),
    dangerWeak = Color(0xFFFDECEA),
    // نفس السبب: 3.48 على كارت الزجاج، وأغمق = 5.52.
    warn = Color(0xFF8F4207),
    warnWeak = Color(0xFFFEF3C7),
    // أغمق شوية: على كارت الزجاج ٣٠٪ كان 3.47 («محصّل النهاردة») — أغمق = 5.14 على أسوأ كارت.
    ok = Color(0xFF0F6B32),
    okWeak = Color(0xFFE8F6EE),
    info = Color(0xFF2563A8),
    infoWeak = Color(0xFFE9F1FB),
    onFill = Color(0xFFFFFFFF),
    glassVeil = Color(0xFFFFFFFF),
    iconInk = Color(0xFF33404B),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    // سُمك نهارًا: خط دافي غامق، مش أسود صريح — أسود على لوح لبن بيبان حبر.
    glassFoot = Color(0xFF3A3228),
    glassShadow = Color(0xFF000000),
    qrPaper = Color(0xFFFFFFFF),
    qrInk = Color(0xFF000000)
)

val DarkPalette = Palette(
    bg = Color(0xFF0B1117),
    surface = Color(0xFF131C24),
    surface2 = Color(0xFF1A2530),
    text = Color(0xFFE9EFF3),
    muted = Color(0xFF9AABB8),
    line = Color(0xFF25333F),
    primary = Color(0xFF2DD4BF),
    primaryDark = Color(0xFF14B8A6),
    primaryWeak = Color(0xFF10312E),
    accent = Color(0xFFD9B25C),
    accentWeak = Color(0xFF2A2413),
    accentLine = Color(0xFF4D3F1D),
    danger = Color(0xFFF97066),
    dangerWeak = Color(0xFF331A18),
    warn = Color(0xFFF5B54A),
    warnWeak = Color(0xFF2F2513),
    ok = Color(0xFF4ADE80),
    okWeak = Color(0xFF12281A),
    info = Color(0xFF8AB6E8),
    infoWeak = Color(0xFF13202E),
    onFill = Color(0xFF131C24),
    glassVeil = Color(0xFF1C2126),
    iconInk = Color(0xFFFFFFFF),
    glassSheen = Color(0xFFFFFFFF),
    glassEdge = Color(0xFFFFFFFF),
    // وسُمكه ليلًا: خط أبيض خافت — أسود على لوح غامق مابيبانش أصلاً.
    glassFoot = Color(0xFFFFFFFF),
    glassShadow = Color(0xFF000000),
    qrPaper = Color(0xFFFFFFFF),
    qrInk = Color(0xFF000000)
)

val LocalPalette = staticCompositionLocalOf { LightPalette }

/**
 * مقاسات الخط من التطبيق القديم بالحرف: العنوان 17.6، المتن 14، الثانوي 12،
 * الميتا 11. SPEC §2.3 كان بيقول «مفيش حاجة تحت 16» — ده اتغيّر بقراره: الشكل
 * القديم هو المرجع.
 */
object TS {
    /**
     * `true` لما فيه ثيم غير الأساسي: المقاسات بتيجي من الكَتلوج. الأساسي زي ما هو.
     * `MyClinicTheme` هو الوحيد اللي بيكتبها.
     */
    var catalog by mutableStateOf(false)

    val pageTitle get() = if (catalog) 19.sp else 17.6.sp
    val h2 get() = if (catalog) 13.5.sp else 16.sp
    val cardHeading get() = if (catalog) 13.5.sp else 16.sp
    val hero = 19.sp
    val heroDate = 12.5.sp
    val statValue = 16.sp
    val bigMoney = 20.sp
    val statLabel = 10.5.sp
    val body get() = if (catalog) 13.5.sp else 14.sp
    val secondary = 12.sp
    val meta = 11.sp
    val fieldLabel = 12.5.sp
    val input get() = if (catalog) 13.5.sp else 15.sp
    val button get() = if (catalog) 12.5.sp else 14.5.sp
    val pill = 12.sp
    val navLabel = 10.2.sp
    val brand get() = if (catalog) 15.sp else 15.6.sp
    val brandFloor = 11.5.sp
    val drawerItem get() = if (catalog) 13.sp else 16.5.sp
}

val WeightBold = FontWeight.Bold
val WeightSemi = FontWeight.SemiBold
val WeightExtra = FontWeight.ExtraBold

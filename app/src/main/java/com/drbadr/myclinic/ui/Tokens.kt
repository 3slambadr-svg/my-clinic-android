package com.drbadr.myclinic.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.ui.skins.ProtoType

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
    val accentInk: Color = accent,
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
 * مقاسات الخط اللي الشاشات بتقراها — **الأرقام من النموذج، مش من التطبيق القديم**.
 *
 * كانت 17.6 / 16 / 14 / 12 / 11 (التطبيق القديم). النموذج بيقول أرقام تانية، وكل
 * رقم ومصدره (اسم الـselector) في [ProtoType]. الاسم هنا للشاشة، والرقم هناك.
 *
 * **[fieldLabel] مالهاش مقابل في النموذج** — النموذج مفيهوش فورمات ولا labels خالص،
 * ففضلت على رقمها القديم 12.5 بدل ما نخترع لها selector.
 */
object TS {
    val pageTitle = ProtoType.pageTitle
    /** عنوان قسم جوه كارت — `.card-head h2` في النموذج. */
    val h2 = ProtoType.cardHeading
    val cardHeading = ProtoType.cardHeading
    val hero = ProtoType.hero
    val heroDate = ProtoType.heroDate
    val statValue = ProtoType.statValue
    val bigMoney = ProtoType.bigMoney
    val statLabel = ProtoType.statLabel
    val body = ProtoType.body
    val secondary = ProtoType.secondary
    val meta = ProtoType.meta
    val fieldLabel = 12.5.sp
    val input = ProtoType.input
    val button = ProtoType.button
    val pill = ProtoType.pill
    val navLabel = ProtoType.navLabel
    val brand = ProtoType.brand
    val brandFloor = ProtoType.brandFloor
    val drawerItem = ProtoType.drawerItem
}

val WeightBold = FontWeight.Bold
val WeightSemi = FontWeight.SemiBold
/**
 * أقصى وزن في النموذج ٧٠٠ — مفيش أي selector بيطلب ٨٠٠. الاسم فضل زي ما هو عشان
 * مايتغيّرش استخدامه، والقيمة بقت ٧٠٠.
 */
val WeightExtra = FontWeight.Bold

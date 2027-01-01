package com.drbadr.myclinic.ui.skins

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.DarkPalette
import com.drbadr.myclinic.ui.LightPalette
import com.drbadr.myclinic.ui.Palette

/**
 * الثيم = عقد واحد.
 *
 * كل حاجة الثيم بيتحكم فيها في الكلاس ده: بالِت نهار وبالِت ليل (من [Palette] اللي
 * الشاشات بتقراه أصلاً)، الشكل ([SkinShapes])، الحركة ([SkinMotion])، والزجاج
 * ([SkinGlass])، وطريقة رسم الكارت ([CardStyle]).
 *
 * إضافة ثيم جديد = **ملف واحد** فيه `val X = Skin(...)` + سطر واحد في `Skins.ALL`.
 * مفيش أي تعديل في شاشة ولا في `Theme.kt` ولا في الإعدادات: الشاشات كلها بتقرا
 * `LocalPalette` و`LocalShapes` و`LocalMotion`، والمنتقي بيتبني من `Skins.ALL` لوحده.
 *
 * الثيم الافتراضي (`default`) بياخد [LightPalette] و[DarkPalette] بالحرف، وشكله
 * وحركته وزجاجه نفس أرقام التطبيق الحالية — فمين ما يختارش ثيم مابيشوفش أي فرق.
 */
data class Skin(
    val id: String,
    val label: String,
    val light: Palette,
    val dark: Palette,
    val shapes: SkinShapes = SkinShapes(),
    val motion: SkinMotion = SkinMotion(),
    val glass: SkinGlass = SkinGlass(),
    val cardStyle: CardStyle = CardStyle.GLASS,
    val bar: SkinBarColors = SkinBarColors()
)

/**
 * ألوان الشريط السفلي. كانت مكتوبة أرقام في `Shell.kt` (٩٢٤، ٩٨٠، ١٠٠٦)، فكل الثيمات
 * الجديدة كانت بترث ذهبي واحد. **الافتراضي هنا هو نفس الرقم القديم بالحرف** — يعني
 * الثيم الافتراضي مابيتغيّرش ولا بكسل، وأي ثيم تاني بيقول ألوانه.
 */
data class SkinBarColors(
    val pill: Color = Color(0xFF8F6F20),
    val iconInkLight: Color = Color(0xFFA67F26),
    val iconInkDark: Color = Color(0xFFD9B25C),
    val labelInkLight: Color = Color(0xFF7F6119),
    val labelInkDark: Color = Color(0xFFD9B25C)
)

/** الحواف والحدود. أرقام الافتراضي هي نفس أرقام التطبيق الحالية بالحرف. */
data class SkinShapes(
    val card: Dp = 16.dp,
    val button: Dp = 12.dp,
    val chip: Dp = 10.dp,
    val icon: Dp = 10.dp,
    val sheet: Dp = 22.dp,
    val bar: Dp = 25.dp,
    val barItem: Dp = 22.dp,
    val borderWidth: Dp = 1.dp,
    val cardPadding: Dp = 16.dp
)

/**
 * طريقة رسم الكارت.
 *
 * GLASS = اللي التطبيق بيعمله دلوقتي بالحرف (سطح ٣٠٪ ليلًا، وتلوين + حد + لمعة نهارًا).
 * FLAT = سطح مصمت بحد رفيع، من غير لمعة ولا خط سُمك.
 * SOFT = سطح مصمت بظل ناعم بدون حد.
 * HARD = سطح مصمت بحد تقيل وظل صلب بإزاحة (بدون تمويه).
 */
enum class CardStyle { GLASS, FLAT, SOFT, HARD }

/** إحساس الضغط على أي زرار/تاب. */
enum class PressStyle { SCALE, DIP, GLOW }

/** شكل مؤشر التاب النشط في الشريط السفلي. */
enum class TabStyle { PILL_SLIDE, UNDERLINE, SNAP, GLOW }

/**
 * الحركة. كل الأرقام جوّه سقف التطبيق: مفيش مدة أطول من [com.drbadr.myclinic.ui.Motion.MAX_MS]
 * (٣٥٠ms)، والحركة على transform وopacity بس، وأرقام الفلوس مابتتحركش من مكانها
 * (القرار في `Motion.plan`، مش هنا).
 */
data class SkinMotion(
    /** مدة انتقال الشاشة. */
    val screenMs: Int = 320,
    /** مسافة الانزلاق. صفر = ظهور بدون انزلاق (ثيم «جريء»). */
    val slideDp: Int = 30,
    /** مقاس أول فريم لملف المريض اللي بيفتح من الكارت. */
    val cardScale: Float = 0.92f,
    val press: PressStyle = PressStyle.SCALE,
    /** ١ = مفيش تصغير. */
    val pressScale: Float = 0.97f,
    /** إزاحة الضغط للثيم اللي بيحس «بيدوس» (جريء). */
    val dipDp: Int = 3,
    val tab: TabStyle = TabStyle.PILL_SLIDE,
    val tabSpringDamping: Float = 0.82f,
    val tabSpringStiffness: Float = 1500f,
    /** مدة لمعة الزجاج عند الفتح. صفر = مفيش لمعة. */
    val sheenMs: Int = 180
)

/**
 * الزجاج. الافتراضي = أرقام [com.drbadr.myclinic.ui.GlassSpec] بالحرف.
 * `liquid = true` بيضيف لمعة أقوى وحرف ألمع (الثيم السادس).
 */
data class SkinGlass(
    /** مضاعف التلوين: أقل = شفافية أكتر (بحد أدنى آمن للقراية في GlassSpec.veil). */
    val strength: Float = 1f,
    val sheenMs: Int = 180,
    val sheenAlpha: Float = 0.16f,
    val edgeAlphaLight: Float = 0.45f,
    val edgeAlphaDark: Float = 0.28f,
    val shadowDp: Int = 22,
    val shadowAlpha: Float = 0.28f,
    val liquid: Boolean = false
)

/** معرّف الثيم الافتراضي. نص واحد، ومكان واحد. */
const val DEFAULT_SKIN_ID = "default"

/** الثيم الافتراضي: التطبيق زي ما هو بالحرف. */
val DefaultSkin = Skin(
    id = DEFAULT_SKIN_ID,
    label = "أساسي",
    light = LightPalette,
    dark = DarkPalette
)

object Skins {
    const val DEFAULT_ID = DEFAULT_SKIN_ID

    /**
     * القايمة اللي المنتقي بيتبني منها. ترتيبها هو ترتيب العرض في الإعدادات.
     * **إضافة ثيم = ملف جديد + سطر هنا.** مفيش مكان تالت.
     */
    val ALL: List<Skin> = listOf(
        DefaultSkin,
        RoyalGoldSkin,
        ClinicalBlueSkin,
        DaylightSkin,
        BoldInkSkin,
        LiquidGlassSkin
    )

    /** أي معرّف مش معروف بيرجع للافتراضي — مش شاشة فاضية ولا كراش. */
    fun byId(id: String?): Skin = ALL.firstOrNull { it.id == id } ?: DefaultSkin
}

/** الثيم الحالي في الشجرة. الشاشات اللي محتاجة الشكل/الحركة بتقرا من هنا. */
val LocalSkin = staticCompositionLocalOf { DefaultSkin }
val LocalShapes = staticCompositionLocalOf { DefaultSkin.shapes }
val LocalMotion = staticCompositionLocalOf { DefaultSkin.motion }

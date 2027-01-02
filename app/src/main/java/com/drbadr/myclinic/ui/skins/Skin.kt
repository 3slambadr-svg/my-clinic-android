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
    val bar: SkinBarColors = SkinBarColors(),
    val hero: SkinHero = SkinHero(),
    /**
     * هيرو الليل. `null` = نفس هيرو النهار — وده الافتراضي، فالثيم اللي مابيقولش
     * نسخة ليلية بيفضل زي ما هو. الدكتور طلب نسخة نهارية ونسخة ليلية لكل ثيم.
     */
    val heroDark: SkinHero? = null,
    /** الأيقونات: الحالة والمقاس والسُمك والاتجاه. */
    val icons: SkinIcons = SkinIcons(),
    /** الخط العربي. مفتاح نصي بيحلّ في `SkinFonts`؛ مجهول = خط التطبيق الحالي. */
    val fontKey: String = "default",
    // **مفيش حقل خط تاني للعناوين.** السبعة كلهم ما حددوهوش، والمواصفة بتدي خط واحد
    // لكل ثيم — فحقل ميت بيوهم بإن فيه خطين. لو ثيم احتاج عناوين بخط تاني، يتضاف ساعتها
    // مع اللي بيقراه في نفس الكوميت.
    /** توهج الخلفية (تدرّج فوق `bg`). `null` = مفيش — زي التطبيق الحالي. */
    val bgGlow: SkinGlow? = null,
    /** زرار الهيرو: تعبئته وحبره وحده وظله. `null` = زي التطبيق الحالي. */
    val heroButton: SkinButton? = null,
    /**
     * ظل الكارت. **`null` = مفيش ظل** — مش «ظل الزجاج الحالي».
     *
     * التعليق القديم كان بيقول العكس، والرئيسية كانت بتقراها «مفيش ظل»، فالصح هو اللي
     * الكود بيعمله: اللي عايز ظل يحطه، واللي سايبه `null` مابياخدش ظل من الثيم.
     */
    val cardShadow: SkinShadow? = null,
    /**
     * ظل الكارت في الوضع الليلي لما يختلف عن النهاري — النموذج بيدّي رقمين لكل ثيم.
     * `null` = نفس [cardShadow].
     */
    val cardShadowDark: SkinShadow? = null,
    /**
     * زرار الشاشات العادي — البروتوتايب `.btn`: `--accent` + `--accent-ink` +
     * `--btn-border` + `--btn-shadow`. `null` = لون التطبيق الحالي (`p.accent` وحبره).
     *
     * **`heroButton` مش بديله**: زرار الهيرو ليه لون مختلف (أبيض بحبر غامق في الزجاجي)،
     * وده زرار عادي في أي شاشة.
     */
    val button: SkinButton? = null,
    /**
     * الزرار الشبح — `.btn-ghost` قاعدة تانية في البروتوتايب: تعبئة `accent 12%`،
     * حد `accent 30%`، حبر أكسنت. `null` = البالِت زي اليوم.
     */
    val ghostButton: SkinButton? = null,
    /**
     * شيبس الحالة لما الثيم بيغيّرها عن حساب البالِت. `null` = الحساب القديم
     * (`.chip-ok` = good ١٦٪، `.chip-wait` = accent ١٤٪).
     *
     * البروتوتايب: `.t-gold[data-mode=dark]` بيعمل الشيبسين **شفافين بحد ذهبي ٤٥٪** —
     * ده كان مكتوب في الشاشة كفرع على `skin.id == "royal_gold"`، والتوكن ده بيشيله.
     */
    val chips: SkinChips? = null,
    /**
     * شفافية سطح الكارت في الوضع الليلي — ٠٫٣٠ = شكل التطبيق الحالي بالبكسل.
     * الستة بيحطوا ١ (سطح صريح) عشان كروت الليل عندهم متبقاش أشف من كروت النهار.
     */
    val cardFillAlpha: Float = 0.30f,
    /**
     * نسبة أكسنت بتتدموج في سطح الكارت. البروتوتايب: `.t-neon .card` =
     * `color-mix(in srgb, var(--surface) 92%, var(--accent))` — يعني ٠٫٠٨ لنيون،
     * وصفر للباقي (سطح صريح).
     */
    val cardFillMixAccent: Float = 0f,
    /** خلفية الشريط وخطه السفلي. `null` = زي التطبيق الحالي. */
    val barBg: Color? = null,
    val barBgDark: Color? = null,
    /** منحنى الحركة لكل الثيم. `null` = المنحنى الحالي. */
    val easing: SkinEasing? = null
)

/** توهج خلفية: مركزه وإشعاعه ولونه، نهارًا وليلًا. */
data class SkinGlow(
    val colorLight: Color,
    val colorDark: Color,
    /** مركز التوهج كنسبة من العرض/الارتفاع. */
    val centerXPct: Float = 0.5f,
    val centerYPct: Float = 0.12f,
    /** نصف قطر التوهج كنسبة من العرض (`rx`) والارتفاع (`ry`) — CSS بياخد الاتنين. */
    val radiusPct: Float = 0.7f,
    /**
     * وقفة خفوت التوهج (النموذج: ٦٠–٦٢٪). `1f` = خفوت على طول القطر، وده اللي
     * كان بيعمل «غسيل لون» على الشاشة كلها.
     */
    val stopPct: Float = 1f,
    val radiusYPct: Float = radiusPct,
    /**
     * التوهج التاني. البروتوتايب فيه اتنين في **نيون غامق بس**:
     * `60% 40% at 80% 0%` سماوي و`50% 35% at 10% 100%` بمبي.
     * `null` = مفيش طبقة تانية، وده حال الخمسة التانية ونيون فاتح.
     */
    val secondLight: Color? = null,
    val secondDark: Color? = null,
    val secondXPct: Float = 0.10f,
    val secondYPct: Float = 1.00f,
    val secondRadiusPct: Float = 0.50f,
    val secondRadiusYPct: Float = 0.35f
)

/**
 * شيبس الحالة (`chip-ok` / `chip-wait`) لما الثيم بيغيّرها. كل حقل `null` = الحساب
 * القديم من البالِت.
 */
data class SkinChips(
    val okFill: Color? = null,
    val okLine: Color? = null,
    val okInk: Color? = null,
    val waitFill: Color? = null,
    val waitLine: Color? = null,
    val waitInk: Color? = null
)

/** شكل ظل الزرار — البروتوتايب بيفرّق بينهم في `.btn` نفسه. */
enum class ButtonShadowKind {
    /** مفيش ظل. */
    NONE,
    /** توهج بلون الزرار: ذهبي `0 0 22px -10px`، نيون `0 0 16px -6px`. */
    GLOW,
    /** شفة صلبة لتحت: بابلّي `0 4px 0 -1px`. */
    LIP,
    /** إزاحة صلبة: جريء `3px 3px 0`. */
    OFFSET
}

/** زرار: تعبئة وحبر وحد وظل. */
data class SkinButton(
    val bg: Color,
    val ink: Color,
    val border: Color? = null,
    val shadow: Color? = null,
    /** **هندسة الظل** — اللون لوحده مايوصفهاش: ٣px إزاحة مش زي توهج ٢٢. */
    val shadowKind: ButtonShadowKind = ButtonShadowKind.NONE,
    val shadowDp: Int = 0
)

/**
 * ظل الكارت بالأرقام الأربعة اللي في النموذج: `x y blur spread color` (النموذج بيستخدم
 * نفس الرقم للـx والـy، فالتوكن بيحتفظ بـ`offsetY` وبس).
 *
 * **مفيش رقم هنا من دماغي**: كل قيمة في `*Skin.kt` منقولة من `--card-shadow` بتاع
 * البروتوتايب (`clinic-themes-prototype-145d7769.html`)، نهارًا وليلًا.
 *
 * [ring] هي الطبقة الأولى `0 0 0 1px` اللي النموذج بيحطها قبل الظل في الذهبي الغامق
 * والنيون (الاتنين)، ومَرِح بيحط بدالها طبقة مسطحة `0 6px 0 -2px`.
 */
data class SkinShadow(
    /** الإزاحة الأفقية — النموذج `5px 5px 0` للجريء، وصفر في الباقي. من النموذج، مش مشتق. */
    val offsetX: Int,
    val offsetY: Int,
    val blur: Int,
    val spread: Int,
    val color: Color,
    /** طبقة الحد `0 0 0 1px` — `null` = مفيش. */
    val ring: Color? = null,
    /**
     * الطبقة التانية اللي **فوق** الظل (النموذج بيكتبها الأول: مَرِح نهارًا
     * `0 6px 0 -2px rgba(255,107,87,.12)` قبل ظل `0 14px 24px -22px`). `null` = مفيش.
     */
    val over: SkinShadow? = null,
)

/**
 * منحنى الحركة. القيم هي اللي في المواصفة (cubic-bezier)، وبتتحوّل لـ
 * `CubicBezierEasing(x1, y1, x2, y2)` في مكان واحد.
 */
data class SkinEasing(
    val x1: Float = 0.2f, val y1: Float = 0f,
    val x2: Float = 0.2f, val y2: Float = 1f
)

/** شكل الأيقونة في الثيم: أي حالة ومقاس وسُمك. */
enum class IconSet { OUTLINE, FILLED, TWO_TONE }

/**
 * الأيقونات. الحالة والمقاس والسُمك والاتجاه — **مش رسم جديد**.
 *
 * التطبيق بيستخدم `drawable` فيكترول (`ic_*.xml`) مش خط أيقونات، فالتنويع هنا
 * هو: أي مجموعة من التلاتة (مفرّغة/مليانة/خطين)، ومقاسها، وسُمكها، وهل بتلف.
 * المجموعات التلاتة لازم يكون لها فيكترول لكل أيقونة مستخدمة قبل ما الثيم يشتغل.
 */
data class SkinIcons(
    val set: IconSet = IconSet.OUTLINE,
    /** مقاس أيقونة التاب. ١٩ = اللي التطبيق عليه. */
    val sizeDp: Int = 19,
    // **مفيش حقل سُمك، بالقصد.** السُمك مرسوم جوه مسار الفيكتور، ومفيش في أندرويد API
    // يغيّره وقت التشغيل. الحقل كان موجود وقيمته مش بتعمل حاجة — إعداد ميت بيوهم إنه
    // شغال أسوأ من مفيش إعداد. اللي بيغيّر الإحساس: المجموعة (٥٤ فيكتور) + المقاس + الزاوية.
    /** دوران ثابت للأيقونة المختارة بالدرجات (صفر = مفيش). */
    val selectedRotationDeg: Float = 0f
)

/**
 * الهيرو (كارت الترحيب): التدرّج وحبره.
 *
 * الافتراضي = **نفس الأرقام المكتوبة بالإيد في `Screens.kt` بالحرف** (0F766E → 0B6B63،
 * أبيض، وتاريخ D7F4F0) — فمين ما يختارش ثيم مابيشوفش أي فرق.
 *
 * [onHero] هو اللي بيحل حجّة التباين القديمة بدل ما يلغيها: في الموك-أب الذهبي النص
 * غامق على الذهبي، فالثيم بيقول حبره بدل ما نفترض أبيض.
 */
data class SkinHero(
    /** تدرّج 135° — من أعلى يسار (فاتح) لأسفل يمين (غامق). أرقام الموك-أب بالبكسل. */
    val start: Color = Color(0xFF0F766E),
    val end: Color = Color(0xFF0B6B63),
    val onHero: Color = Color.White,
    val dateInk: Color = Color(0xFFD7F4F0),
    /** شريط لمعة أبيض قطري عبر الكارت — ده اللي بيدّي إحساس الزجاج. */
    val sheenAlpha: Float = 0f,
    /** مركز اللمعة كنسبة من عرض الكارت (الموك-أب: ٥٢٪). */
    val sheenCenterPct: Float = 0.52f,
    /** عرض شريط اللمعة بوحدات التصميم. */
    val sheenWidthDp: Int = 120,
    /** نصف قطر زوايا الهيرو. ٢٠ = اللي التطبيق كان عليه قبل الثيمات. */
    val radiusDp: Int = 20,
    /**
     * حد الهيرو — البروتوتايب: `--hero-border`.
     * الأساسي `1px solid transparent` (يعني مفيش)، ذهبي `1px rgba(255,255,255,0.28)`،
     * جريء `2px var(--ink)`. `null` = مفيش حد، وده حال الباقي.
     */
    val border: Color? = null,
    val borderWidthDp: Float = 1f,
    /**
     * التدرّج من الركن للركن (`(0,0) → (w,h)`) بدل زاوية ثابتة. الأساسي كان كده
     * قبل الثيمات، والزاوية الثابتة ٤٥° على هيرو ٣٨٠×١٥٠ بتطلع ~٢١٫٥° — يعني
     * التدرّج مش هو هو.
     */
    val cornerToCorner: Boolean = false,
    /** محطة وسطى في التدرّج. `null` = تدرّج من محطتين زي التطبيق الحالي. */
    val mid: Color? = null,
    /** زاوية التدرّج بالدرجات: 120 في أربعة ثيمات و135 في الباقي (المواصفة). */
    val angleDeg: Float = 135f,
    /** لون شريط اللمعة. أبيض افتراضيًا؛ الثيم يقدر يغيّره. */
    val sheen: Color = Color.White,
    /** ظل/وهج تحت الهيرو. `null` = مفيش ظل — وده الافتراضي (التطبيق القديم). */
    val shadow: Color? = null,
    val shadowDark: Color? = null
)

/**
 * ألوان الشريط السفلي. كانت مكتوبة أرقام في `Shell.kt` (٩٢٤، ٩٨٠، ١٠٠٦)، فكل الثيمات
 * الجديدة كانت بترث ذهبي واحد. **الافتراضي هنا هو نفس الرقم القديم بالحرف** — يعني
 * الثيم الافتراضي مابيتغيّرش ولا بكسل، وأي ثيم تاني بيقول ألوانه.
 */
data class SkinBarColors(
    val pill: Color = Color(0xFF8F6F20),
    val iconInkLight: Color = Color(0xFFA67F26),
    // `null` = ذهبي اللوحة (`p.accent`) — نفس قيمة الافتراضي بالحرف، والبوابة S23
    // بتشترط إن حبر التاب في الليل ييجي من البالِت.
    val iconInkDark: Color? = null,
    val labelInkLight: Color = Color(0xFF7F6119),
    val labelInkDark: Color? = null,
    /**
     * كبسولة مليانة حوالين أيقونة التاب النشط. `null` = **زي دلوقتي بالحرف**:
     * الأيقونة بس بتتلوّن ومفيش كبسولة.
     */
    val activePill: Color? = null,
    /** حبر الأيقونة جوه الكبسولة المليانة. `null` = نفس حبر التاب النشط الحالي. */
    val activePillInk: Color? = null,
    /** تعبئة حباية الشريط. `null` = `E4E7E3` نهارًا و`1C2126` ليلًا بالحرف. */
    val pillFill: Color? = null,
    val pillFillDark: Color? = null,
    /** خط قاع الشريط. `null` = الذهبي القديم `7A5C15` بالحرف. */
    val footLine: Color? = null,
    /** حد الكبسولة (1px من الموك-أب). `null` = مفيش حد. */
    val activePillBorder: Color? = null,
    val activePillBorderDark: Color? = null,
    /**
     * **هالة التاب النشط.** لون التوهج اللي بيتدرّج من فوق الأيقونة لتحت، من النموذج:
     * `.t-gold .tab.is-on { background: radial-gradient(120% 100% at 50% 0%,
     * color-mix(in srgb, var(--accent) 26%, transparent), transparent 75%) }`.
     *
     * `null` = **مفيش هالة**، وده الافتراضي — فالأساسي مابيتغيّرش ولا بيكسل.
     * الدكتور ١/١ ٢٢:٢٤: «الأيقونات تحت منوّرة إزاي حواليها، هنا مضلّمة في التطبيق».
     * القياس على صورتيه: النموذج عمود رأسي ٤٣→١٨ (تدرّج)، والتطبيق ٢٦ ثابت (لون واحد).
     */
    val halo: Color? = null,
    /** شفافية الهالة فوق الحد (النموذج: ٢٦٪ من الأكسنت). */
    val haloAlpha: Float = 0.26f,
    /** مقاس تسمية التاب. النموذج ٩٫٥px، والافتراضي ١١ (الأساسي زي ما هو). */
    val labelSp: Float = 11f,
    /** كبسولة الليل. `null` = نفس كبسولة النهار. */
    val activePillDark: Color? = null,
    val activePillInkDark: Color? = null
)

/** الحواف والحدود. أرقام الافتراضي هي نفس أرقام التطبيق الحالية بالحرف. */
data class SkinShapes(
    val card: Dp = 16.dp,
    val chip: Dp = 10.dp,
    val bar: Dp = 25.dp,
    val barItem: Dp = 22.dp,
    val borderWidth: Dp = 1.dp,
    val cardPadding: Dp = 16.dp,
    /**
     * حشو جسم الشاشة — البروتوتايب: `.body { padding: 12px 14px 20px; gap: 12px }`،
     * و`.t-minimal .body { padding: 16px 16px 22px; gap: 16px }`.
     */
    val bodyTop: Dp = 12.dp,
    val bodySide: Dp = 14.dp,
    val bodyBottom: Dp = 20.dp,
    val bodyGap: Dp = 12.dp,
    /** حافة التوست — ٩٩ في البروتوتايب. */
    val toast: Dp = 99.dp,
    /**
     * كبسولة التاب النشط. ٦٠×٣٦ = أرقام الموك-أب بعد تقصيرها على شريطنا (الموك-أب
     * ٦٠×٥٧ في شريط أطول). كانت مثبّتة في الشريط، فأي ثيم عايز كبسولة تانية ماكانش يقدر.
     */
    /**
     * حد الشريط السفلي. `null` = نفس `bar`. الأساسي حدّه ٢٦ وقصّه ٢٥ (زي ما كان
     * بالبكسل قبل التوكنات)، والستة الاتنين عندهم نفس الرقم.
     */
    val barBorder: Dp? = null,
    val tabPillWidthDp: Int = 60,
    val tabPillHeightDp: Int = 36,
    /** نصف قطر الأزرار — رقم مستقل عن الكارت والشريحة (المواصفة بتفرّق بينهم). */
    val button: Dp = 14.dp,
    /**
     * مقاسات شاشة «أول مرة» (٢ يناير ٢٠٢٧): شارة رقم الخطوة، والمسافات بين السطور،
     * وحشو الشيبس. **موجودة هنا مش في الشاشة** لأن `gate/static_checks.py` S38
     * بيمنع رقم مقاس مكتوب بالإيد في أي شاشة — والتصميم يتبع الكتالوج.
     */
    val badge: Dp = 24.dp,
    val gap: Dp = 8.dp,
    val tightGap: Dp = 6.dp,
    val chipPadX: Dp = 12.dp,
    val chipPadY: Dp = 8.dp,
    /**
     * لون حد الشعرة على الكروت — **ومسار الزجاج كمان**. `null` = مفيش حد من الثيم،
     * ومسار الزجاج بيرجع لحده القديم بالحرف.
     */
    val hairline: Color? = null,
    /** حد الليل. `null` = نفس حد النهار. */
    val hairlineDark: Color? = null,
    // ---- سلّم مسافات ثابت (٢/١): نفس القيمة في كل السكينات، عشان الشاشة ماتكتبش
    // رقم مقاس بإيدها (بوابة S38). أسماء رقمية عن قصد: دي سلّم مقاسات مش توكن دلالي.
    val space0: Dp = 0.dp,
    val space2: Dp = 2.dp,
    val space3: Dp = 3.dp,
    val space4: Dp = 4.dp,
    val space5: Dp = 5.dp,
    val space6: Dp = 6.dp,
    val space8: Dp = 8.dp,
    val space9: Dp = 9.dp,
    val space11: Dp = 11.dp,
    // ---- هندسة خريطة الأسنان (النموذج بالحرف: السن ٢٦، بين الصفين ١٨، الحلقة ١٫٥).
    val toothHeight: Dp = 26.dp,
    val archGap: Dp = 18.dp,
    val toothRingWidth: Dp = 1.5.dp,
    val toothRingInsetX: Dp = 2.dp,
    val toothRingInsetY: Dp = 3.dp,
    val toothNumberBox: Dp = 24.dp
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
enum class PressStyle { SCALE, DIP }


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
    val tabSpringDamping: Float = 0.82f,
    val tabSpringStiffness: Float = 1500f,
    /**
     * رجّة على **إدخال الباسورد الغلط في شاشة القفل بس** — مش على أي زر ولا أي خطأ
     * تاني. مقفول افتراضيًا: البروتوتايب مالوش رجّة خالص، والثيم اللي بيطلبها بيفتحها.
     */
    val shakeOnError: Boolean = false,
)

/**
 * الزجاج. الافتراضي = أرقام [com.drbadr.myclinic.ui.GlassSpec] بالحرف.
 * `liquid = true` بيضيف لمعة أقوى وحرف ألمع (الثيم السادس).
 */
data class SkinGlass(
    /** مضاعف التلوين: أقل = شفافية أكتر (بحد أدنى آمن للقراية في GlassSpec.veil). */
    val strength: Float = 1f,
    /**
     * مدة لمعة الزجاج عند الفتح. صفر = مفيش لمعة.
     *
     * **ده مش حقل ميت**: `Glass.kt:137` بيحطه في `GlassPlan`، و`Glass.kt:298-302`
     * بيحرّك اللمعة بالمدة دي. (كان فيه `SkinMotion.sheenMs` جنبه وهو اللي اتشال —
     * هو اللي مكانش مقروء.) الافتراضي ١٨٠ = `GlassSpec.SHEEN_MS` بالحرف.
     */
    val sheenMs: Int = 180,
    val sheenAlpha: Float = 0.16f,
    val edgeAlphaLight: Float = 0.45f,
    val edgeAlphaDark: Float = 0.28f,
    val shadowDp: Int = 22,
    val shadowAlpha: Float = 0.28f,
    val liquid: Boolean = false,
    /**
     * خط الإضاءة الثابت أعلى الكارت — البروتوتايب بيرسمه كـ`inset 0 1px 0`:
     * `.t-glass .card` عنده `rgba(255,255,255,0.25)` و`.t-gold .card` عنده `0.06`،
     * والباقي مالوش خط خالص. `null` = مفيش خط، وده حال الثيم الافتراضي.
     *
     * **مش حركة.** كان فيه هنا `cardSheen` بولياني رسم لمعة قطرية، والبروتوتايب مافيهوش
     * أي لمعان متحرك على الكارت — الحركة كانت زيادة من عندنا.
     */
    val cardTopLine: Color? = null
)

/** تعبئة حباية الشريط الافتراضية — نفس اللونين اللي التطبيق عليه، في مكان واحد. */
val DEFAULT_PILL_FILL = Color(0xFFE4E7E3)
val DEFAULT_PILL_FILL_DARK = Color(0xFF1C2126)

/** خلط لونين بنسبة — للخلفية اللي بتتلوّن بتوهج الثيم. */
fun mixToward(base: Color, tint: Color, t: Float): Color = Color(
    red = base.red * (1 - t) + tint.red * t,
    green = base.green * (1 - t) + tint.green * t,
    blue = base.blue * (1 - t) + tint.blue * t,
    alpha = 1f
)

/** معرّف الثيم الافتراضي. نص واحد، ومكان واحد. */
const val DEFAULT_SKIN_ID = "default"

/** الثيم الافتراضي: التطبيق زي ما هو بالحرف. */
val DefaultSkin = Skin(
    id = DEFAULT_SKIN_ID,
    label = "أساسي",
    light = LightPalette,
    dark = DarkPalette,
    // **الأساسي بالبكسل زي ما كان** (قرار الدكتور المتكرر): حد الشريط ٢٦ وقصّه ٢٥،
    // والهيرو تدرّج من الركن للركن. الستة بياخدوا القيم الجديدة من توكناتهم.
    shapes = SkinShapes(barBorder = 26.dp),
    hero = SkinHero(cornerToCorner = true)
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
        GlassSkin,
        BubblySkin,
        NeonSkin,
        MinimalSkin,
        BrutalSkin,
        // **الثامن** — `[data-theme=base]` من النموذج، ثيم مستقل (الأساسي فوقه
        // مايتغيّرش). الدكتور ١/١: «يبقوا ٨ مش ٧ مع الثيم الأساسي».
        BaseSkin
    )

    /** أي معرّف مش معروف بيرجع للافتراضي — مش شاشة فاضية ولا كراش. */
    fun byId(id: String?): Skin = ALL.firstOrNull { it.id == id } ?: DefaultSkin
}

/** الثيم الحالي في الشجرة. الشاشات اللي محتاجة الشكل/الحركة بتقرا من هنا. */
val LocalSkin = staticCompositionLocalOf { DefaultSkin }
val LocalShapes = staticCompositionLocalOf { DefaultSkin.shapes }
val LocalMotion = staticCompositionLocalOf { DefaultSkin.motion }

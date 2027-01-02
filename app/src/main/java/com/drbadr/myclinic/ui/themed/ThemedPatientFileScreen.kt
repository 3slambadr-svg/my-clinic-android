package com.drbadr.myclinic.ui.themed

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.ConflictResolve
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PlanStep
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.PaymentConflicts
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.Wa
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.discountDateText
import com.drbadr.myclinic.core.displayNameOf
import com.drbadr.myclinic.core.planRatioOf
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ConflictScreenGuarded
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.GlassBackdrop
import com.drbadr.myclinic.ui.LocalMotionOn
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.PrescriptionView
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.RxPdf
import com.drbadr.myclinic.ui.patients.AddPlanStepDialog
import com.drbadr.myclinic.ui.patients.receiptLine
import com.drbadr.myclinic.ui.ScrollMemory
import com.drbadr.myclinic.ui.patients.AddDiscountDialog
import com.drbadr.myclinic.ui.patients.AddFollowUpDialog
import com.drbadr.myclinic.ui.patients.AddPaymentDialog
import com.drbadr.myclinic.ui.patients.AddVisitDialog
import com.drbadr.myclinic.ui.patients.EditDiscountDialog
import com.drbadr.myclinic.ui.patients.EditMoneyDialog
import com.drbadr.myclinic.ui.patients.EditPatientDialog
import com.drbadr.myclinic.ui.patients.EditPaymentDialog
import com.drbadr.myclinic.ui.patients.patientMoney
import com.drbadr.myclinic.ui.patients.statementRows
import com.drbadr.myclinic.ui.patients.totalValueText
import com.drbadr.myclinic.ui.patients.visitDiscount
import com.drbadr.myclinic.ui.patients.visitGross
import com.drbadr.myclinic.ui.patients.visitItems
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.screenEdgeInset
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.skinClickable
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/*
 * ملف المريض بالثيمات — ملف واحد، ومفيش أي تعديل في ملف حد تاني.
 *
 * الأرقام كلها من `clinic-themes-prototype.html` (الـCSS بتاع النموذج) و`theme-design-spec.md`،
 * والصور المرجعية (مجموعة `ref-patient`) هي الحكم. 1 CSS px = 1 dp.
 *
 * الألوان **كلها** من `Skin`/`Palette` — مفيش `Color(0x…)` هنا (بوابة S21).
 * المقاسات بـdp مش sp: النظام لما يكبّر الخط مش المفروض يكسر الكروت.
 */

/**
 * المقاسات المشتركة — من `.body` و`.card` و`.screen-head` في النموذج.
 *
 * حشو جسم الشاشة **مش هنا**: `SkinShapes.bodyTop/bodySide/bodyBottom/bodyGap`
 * (12/14/20 وفاصل 12، و«هادي» 16/16/22 وفاصل 16).
 */
private val HEAD_GAP = 10.dp
private val CARD_HEAD_GAP = 9.dp
private val TOOTH_H = 26.dp
private val ARCH_GAP = 1.dp

/**
 * توكنز الشاشة: كل دور في النموذج مربوط بدور في `Palette` أو بحقل في `Skin`.
 *
 * النموذج بيسمّي الأكسنت `--accent`، والتطبيق بيسمّي نفس اللون `primary` في السكنات
 * (ذهبي = `E0B85C`، نيون = سماوي…). و`--accent-2` (التاني في تدرّج شريط التقدّم) هو
 * `accent` في السكن. الربط هنا مرة واحدة، والشاشة مابتشوفش ثيم بالاسم.
 */
private class Tf(val p: Palette, val skin: Skin, val dark: Boolean) {
    val accent: Color get() = p.primary
    val accent2: Color get() = p.accent
    val good: Color get() = p.ok
    val bad: Color get() = p.danger
    val surface: Color get() = p.surface
    val surface2: Color get() = p.surface2
    // `Palette` مالهاش دور تالت للأسطح: النموذج بيستخدم `--surface-3` للشرايط والخلفيات
    // الخفيفة، وأقرب دور ليه في التطبيق هو `surface2`.
    val surface3: Color get() = p.surface2
    val ink: Color get() = p.text
    val ink2: Color get() = p.muted
    val ink3: Color get() = p.muted
    val line: Color get() = p.line
    val accentInk: Color get() = p.onFill
    val card: Dp get() = skin.shapes.card
    val chip: Dp get() = skin.shapes.chip
    /** حد الشعرة: من الثيم لو قاله، وإلا خط اللوحة. */
    val hair: Color
        get() = (if (dark) skin.shapes.hairlineDark else skin.shapes.hairline) ?: p.line
    /**
     * الحبر فوق تعبئة ملوّنة (رمز الحالة جوه السنة، وعلامة الصح جوه المربع الأخضر).
     *
     * النموذج بيستخدم `#fff` في الوضعين، و`onFill` في اللوحة بيقلب غامق ليلًا.
     * أبيض اللوحة في الوضعين هو دور الزجاج (`glassSheen`)، فده اللي بيتقرا هنا —
     * مفيش لون ثابت في الشاشة (بوابة S21).
     */
    val solidInk: Color get() = p.glassSheen

    /**
     * سطح الكارت: لون اللوحة بشفافيته مضروب في `Skin.cardFillAlpha` (١ للستة = اللوحة
     * بالحرف زي مرجع الرئيسية، و٠٫٣٠ للأساسي = شكل التطبيق الحالي).
     */
    fun cardFill(): Color = surface.copy(alpha = surface.alpha * skin.cardFillAlpha)
}

/** مقاس خط بالـdp (مش sp) — تكبير خط النظام مايكسرش الكروت. */
@Composable
private fun tfSize(px: Float) = with(LocalDensity.current) { px.dp.toSp() }

@Composable
private fun tfStyle(px: Float, weight: FontWeight = FontWeight.Normal, color: Color): TextStyle =
    TextStyle(fontSize = tfSize(px), fontWeight = weight, color = color)

@Composable
private fun tf() : Tf {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val dark = p.bg.luminance() < 0.35f
    return remember(p, skin, dark) { Tf(p, skin, dark) }
}

/**
 * منحنى الثيم: `SkinEasing` (cubic-bezier من المواصفة) → `Easing`.
 * الثيم اللي مابيقولش منحنى بياخد منحنى النموذج `cubic-bezier(0.33, 1, 0.68, 1)`.
 */
private fun tfEase(skin: Skin): Easing {
    val e = skin.easing ?: return CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
    return CubicBezierEasing(e.x1, e.y1, e.x2, e.y2)
}

/**
 * الكارت: حشو `SkinShapes.cardPadding`، نصف قطر الثيم (`SkinShapes.card`)، حد الثيم،
 * وظلّه (`Skin.cardShadow`).
 *
 * `CardStyle` هو اللي بيقول المادة: زجاج (سطح + حد)، مسطح (سطح + حد بلا ظل)،
 * ناعم (سطح بلا حد)، جريء (حد `borderWidth` + ظل صلب بإزاحة الثيم). الظل نفسه مش
 * رقم هنا — `null` في الثيم معناه مفيش ظل.
 */
@Composable
private fun TfCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val t = tf()
    val skin = t.skin
    val shape = RoundedCornerShape(t.card)
    val hard = skin.cardStyle == CardStyle.HARD
    val soft = skin.cardStyle == CardStyle.SOFT
    val shadow = skin.cardShadow
    Box(
        modifier
            .fillMaxWidth()
            .then(
                if (hard && shadow != null) Modifier.drawBehind {
                    // ظل صلب بإزاحة الثيم زي `.t-brutal .card` — من غير أي تمويه.
                    val offX = shadow.offsetX.dp.toPx()
                        val offY = shadow.offsetY.dp.toPx()
                    drawRoundRect(
                        color = shadow.color,
                        topLeft = Offset(offX, offY),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(t.card.toPx(), t.card.toPx())
                    )
                } else Modifier
            )
            .then(
                if (hard || shadow == null) Modifier else Modifier.shadow(
                    elevation = shadow.blur.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = shadow.color,
                    spotColor = shadow.color
                )
            )
            .clip(shape)
            .background(t.cardFill())
            .tfTopLine(skin)
            .border(if (soft) 0.dp else skin.shapes.borderWidth, t.hair, shape)
    ) {
        Column(Modifier.padding(skin.shapes.cardPadding), content = content)
    }
}

/**
 * خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`).
 *
 * النموذج بيرسمه `inset 0 1px 0` — **خط ثابت، مش لمعة بتتحرك**: الزجاجي أبيض ٢٥٪،
 * والذهبي ٦٪، والباقي `null` = مفيش خط.
 */
private fun Modifier.tfTopLine(skin: Skin): Modifier {
    val ink = skin.glass.cardTopLine ?: return this
    return drawBehind {
        drawRect(color = ink, topLeft = Offset.Zero, size = Size(size.width, 1.dp.toPx()))
    }
}

/** `.card-head`: العنوان يمين، والحباية/الزر شمال، وبينهم 9 تحت. */
@Composable
private fun TfCardHead(title: String, trailing: (@Composable () -> Unit)? = null) {
    val t = tf()
    Row(
        Modifier.fillMaxWidth().padding(bottom = CARD_HEAD_GAP),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = tfStyle(13.5f, FontWeight.Bold, t.ink))
        trailing?.invoke()
    }
}

/** `.pill-soft`: أكسنت 14%، نص أكسنت، 10.5/700، نصف قطر الحباية. */
@Composable
private fun TfPill(text: String, tone: Color? = null) {
    val t = tf()
    val c = tone ?: t.accent
    Text(
        text,
        Modifier
            .clip(RoundedCornerShape(t.chip))
            .background(c.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 3.dp),
        style = tfStyle(10.5f, FontWeight.Bold, c)
    )
}

/** `.chip`: 4/8، 10/700، حد 1. */
@Composable
private fun TfChip(text: String, tone: ChipTone) {
    val t = tf()
    val c = when (tone) {
        ChipTone.DUE -> t.bad
        ChipTone.OK -> t.good
        ChipTone.WAIT -> t.accent
    }
    Text(
        text,
        Modifier
            .clip(RoundedCornerShape(t.chip))
            .background(c.copy(alpha = 0.14f))
            .border(t.skin.shapes.borderWidth, c.copy(alpha = 0.32f), RoundedCornerShape(t.chip))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        style = tfStyle(10f, FontWeight.Bold, c)
    )
}

private enum class ChipTone { DUE, OK, WAIT }

/** `.stat`: عنوان 10.5، رقم 19/700، حشو 11/12. */
@Composable
private fun TfStat(label: String, value: String, tone: Color, modifier: Modifier = Modifier) {
    val t = tf()
    Column(
        modifier
            .clip(RoundedCornerShape(t.card))
            .background(t.cardFill())
            .tfTopLine(t.skin)
            .border(t.skin.shapes.borderWidth, t.hair, RoundedCornerShape(t.card))
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) {
        Text(label, style = tfStyle(10.5f, FontWeight.Normal, t.ink3), maxLines = 1)
        Text(
            value,
            Modifier.padding(top = 2.dp),
            style = tfStyle(19f, FontWeight.Bold, tone),
            maxLines = 1
        )
    }
}

/**
 * زر شفاف بحجم صغير (`.btn-ghost`): أكسنت 12% وحد 30%.
 *
 * نصف القطر `SkinShapes.button` مش `chip`: `.btn-ghost` بياخد شكله من `.btn` في
 * النموذج (`border-radius: var(--r-btn)`)، والحد من `borderWidth` بتاع الثيم.
 */
@Composable
private fun TfAction(text: String, danger: Boolean = false, onClick: () -> Unit) {
    val t = tf()
    val c = if (danger) t.bad else t.accent
    Text(
        text,
        Modifier
            .clip(RoundedCornerShape(t.skin.shapes.button))
            .background(c.copy(alpha = 0.12f))
            .border(t.skin.shapes.borderWidth, c.copy(alpha = 0.30f), RoundedCornerShape(t.skin.shapes.button))
            .skinClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        style = tfStyle(11f, FontWeight.Bold, c),
        maxLines = 1
    )
}

/** زر أيقونة دائري 34 (`.icon-btn` + `.screen-head .icon-btn`). */
@Composable
private fun TfIconButton(icon: Int, flip: Boolean = false, onClick: () -> Unit) {
    val t = tf()
    val shape = RoundedCornerShape(percent = 50)
    Box(
        Modifier
            .size(34.dp)
            .clip(shape)
            .background(t.surface)
            .border(t.skin.shapes.borderWidth, t.hair, shape)
            .skinClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer { if (flip) scaleX = -1f },
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(t.ink2)
        )
    }
}

/** `.bar`: ارتفاع 8 (bar-lg)، مسار `surface-3`، وتعبئة تدرّج accent-2 → accent. */
@Composable
private fun TfBar(ratio: Float, modifier: Modifier = Modifier) {
    val t = tf()
    val motion = LocalMotionOn.current
    val target = ratio.coerceIn(0f, 1f)
    val shown by animateFloatAsState(
        targetValue = target,
        // منحنى الثيم (`Skin.easing`) — نفس اللي في الدرج وانتقال الشاشات.
        animationSpec = if (motion) tween(380, easing = tfEase(t.skin)) else tween(1),
        label = "tf-plan-bar"
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(t.surface3)
    ) {
        Box(
            Modifier
                .fillMaxWidth(shown)
                .height(8.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(Brush.horizontalGradient(listOf(t.accent2, t.accent)))
        )
    }
}

// ---- خريطة الأسنان -------------------------------------------------------------

/** حالة السنة: اللون والرمز من النموذج، واللون من اللوحة (مفيش لون ثابت في الشاشة). */
private enum class ToothCondition(val label: String, val shape: ToothShape) {
    HEALTHY("سليمة", ToothShape.CIRCLE),
    CARIES("تسوس", ToothShape.TRIANGLE),
    FILLING("حشو", ToothShape.SQUARE),
    ROOT("عصب", ToothShape.DIAMOND),
    CROWN("تركيبة", ToothShape.STAR);

    /**
     * النموذج بيثبّت خمسة ألوان للحالات (`#1FA97A` / `#F08A00` / `#2F7DF6` / `#9B51E0` /
     * `#C9A227`) في كل الثيمات. الشاشة ممنوع فيها لون ثابت (بوابة S21)، فكل حالة بتاخد
     * أقرب دور ليها في لوحة الثيم: سليمة=أخضر، تسوس=تحذير، حشو=معلومات، عصب=أكسنت-٢،
     * تركيبة=أكسنت. الرمز (دايرة/مثلث/مربع/معيّن/نجمة) بيفرّق بينهم لو اللونين اتقاربوا.
     */
    fun color(t: Tf): Color = when (this) {
        HEALTHY -> t.good
        CARIES -> t.p.warn
        FILLING -> t.p.info
        ROOT -> t.accent2
        CROWN -> t.accent
    }
}

/** مسارات الرمز زي `SHAPES` في النموذج (viewBox 24×24). */
private enum class ToothShape(val d: String) {
    CIRCLE("M12 4.6a7.4 7.4 0 1 1 0 14.8 7.4 7.4 0 0 1 0-14.8Z"),
    TRIANGLE("M12 4.2 20.2 19H3.8Z"),
    SQUARE("M5.2 5.2h13.6v13.6H5.2Z"),
    DIAMOND("M12 3.4 20.6 12 12 20.6 3.4 12Z"),
    STAR("M12 3.2l2.6 5.6 6.1.8-4.5 4.3 1.1 6.1L12 17.1 6.7 20l1.1-6.1-4.5-4.3 6.1-.8Z")
}

/** شكل السنة نفسه (viewBox 24×26) زي `<path>` في `Tooth`. */
private const val TOOTH_D =
    "M12 1.6c-1.8 0-2.6.7-4.1.7-1.5 0-2.5-.4-3.3 1-1 1.6-.9 4.2-.3 6.7.5 2.1.8 3.6 1 5.6" +
        ".2 2.1.7 4.7 2.2 4.7 1.6 0 1.6-2.9 2-4.9.2-1.2 1-2 2.5-2s2.3.8 2.5 2c.4 2 .4 4.9 2 4.9" +
        " 1.5 0 2-2.6 2.2-4.7.2-2 .5-3.5 1-5.6.6-2.5.7-5.1-.3-6.7-.8-1.4-1.8-1-3.3-1-1.5 0-2.3-.7-4.1-.7Z"

/** شكل السنة في صفوف الخطة (viewBox 24×24) زي `PlanTooth`. */
private const val PLAN_TOOTH_D =
    "M12 2.9c-1.7 0-2.5.7-3.9.7-1.4 0-2.4-.4-3.2.9-1 1.5-.8 4-.2 6.4.5 2 .7 3.4.9 5.3" +
        ".2 2 .7 4.4 2.1 4.4 1.5 0 1.5-2.7 1.9-4.6.2-1.1 1-1.9 2.4-1.9s2.2.8 2.4 1.9c.4 1.9.4 4.6 1.9 4.6" +
        " 1.4 0 1.9-2.4 2.1-4.4.2-1.9.4-3.3.9-5.3.6-2.4.8-4.9-.2-6.4-.8-1.3-1.8-.9-3.2-.9-1.4 0-2.2-.7-3.9-.7Z"

/** ترتيب الأسنان FDI زي `UPPER`/`LOWER` في النموذج. */
private val UPPER = listOf(18, 17, 16, 15, 14, 13, 12, 11, 21, 22, 23, 24, 25, 26, 27, 28)
private val LOWER = listOf(48, 47, 46, 45, 44, 43, 42, 41, 31, 32, 33, 34, 35, 36, 37, 38)

@Composable
private fun rememberPath(d: String): Path = remember(d) { PathParser().parsePathString(d).toPath() }

/**
 * سنة واحدة: الشكل بلون حالتها، والرمز جواها، والانحناء `translateY(--curve)`،
 * والمختارة بتكبر 1.5 وحواليها حلقة — نفس `.tooth.is-sel`.
 *
 * العرض من `weight` مش 21dp ثابت: في النموذج `flex` بيضغط 16 سنة في عرض الكارت،
 * ولو حطينا 21dp ثابتة الستة عشر سنة هتخرج بره الكارت.
 */
@Composable
private fun TfTooth(
    number: Int,
    condition: ToothCondition,
    selected: Boolean,
    curve: Int,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = tf()
    val toothPath = rememberPath(TOOTH_D)
    val symbol = rememberPath(condition.shape.d)
    val fill = condition.color(t)
    Box(
        modifier
            .height(TOOTH_H)
            .zIndex(if (selected) 1f else 0f)
            // السن بتتقرا في شجرة الشاشة باسمها وحالتها — نفس `aria-label` في النموذج،
            // واختبارات الجهاز بتلاقيها بيه بدل ما تدوّر على بكسلات.
            .semantics { contentDescription = "سنة $number ${condition.label}" }
            .graphicsLayer {
                translationY = curve.dp.toPx()
                val s = if (selected) 1.5f else 1f
                scaleX = s
                scaleY = s
            }
            .clickable(onClick = onSelect)
    ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val sx = size.width / 24f
            val sy = size.height / 26f
            if (selected) {
                // `.tooth.is-sel::after`: inset -3 -2، نصف قطر 6، حد 1.5.
                val ix = 2.dp.toPx()
                val iy = 3.dp.toPx()
                drawRoundRect(
                    color = t.accent.copy(alpha = 0.9f),
                    topLeft = Offset(-ix, -iy),
                    size = Size(size.width + ix * 2f, size.height + iy * 2f),
                    cornerRadius = CornerRadius(6.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            scale(sx, sy, pivot = Offset.Zero) {
                drawPath(toothPath, color = fill)
                drawPath(toothPath, color = t.solidInk.copy(alpha = 0.45f), style = Stroke(width = 0.7f))
                translate(6f, 7f) {
                    scale(0.5f, 0.5f, pivot = Offset.Zero) {
                        drawPath(symbol, color = t.solidInk)
                    }
                }
            }
        }
    }
}

/** `.arch` / `.arch-lower`: 16 سنة بترتيب FDI من الشمال لليمين (ltr) وانحناء 0→9. */
@Composable
private fun TfArch(
    teeth: Map<Int, ToothCondition>,
    selected: Int?,
    upper: Boolean,
    onSelect: (Int) -> Unit
) {
    val numbers = if (upper) UPPER else LOWER
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = if (upper) 6.dp else 2.dp, bottom = if (upper) 2.dp else 6.dp),
            horizontalArrangement = Arrangement.spacedBy(ARCH_GAP)
        ) {
            numbers.forEachIndexed { index, number ->
                val curve = ((index - 7.5f) / 7.5f).let { it * it * 9f }.roundToInt()
                TfTooth(
                    number = number,
                    condition = teeth[number] ?: ToothCondition.HEALTHY,
                    selected = selected == number,
                    curve = if (upper) curve else -curve,
                    onSelect = { onSelect(number) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** `.legend-item`: رمز 11 ولونه، وتحته اسم الحالة. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TfLegend() {
    val t = tf()
    FlowRow(
        Modifier.fillMaxWidth().padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ToothCondition.entries.forEach { c ->
            val path = rememberPath(c.shape.d)
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.foundation.Canvas(Modifier.size(11.dp)) {
                    val s = size.minDimension / 24f
                    scale(s, s, pivot = Offset.Zero) { drawPath(path, color = c.color(t)) }
                }
                Spacer(Modifier.width(4.dp))
                Text(c.label, style = tfStyle(10f, FontWeight.Normal, t.ink2))
            }
        }
    }
}

/** `.tooth-detail`: إطار متقطّع، رقم السنة وحالتها، والملاحظة، وتاريخ العلاج. */
@Composable
private fun TfToothDetail(selected: Int?, condition: ToothCondition?, history: List<Triple<String, String, ToothCondition>>) {
    val t = tf()
    val shape = RoundedCornerShape(t.chip)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(shape)
            .background(t.surface2)
            .drawBehind {
                drawRoundRect(
                    color = t.line,
                    cornerRadius = CornerRadius(t.chip.toPx()),
                    style = Stroke(
                        width = t.skin.shapes.borderWidth.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
                    )
                )
            }
            .padding(horizontal = 11.dp, vertical = 10.dp)
    ) {
        if (selected == null || condition == null) {
            Text("اختار سنة من الخريطة تشوف حالتها وتاريخ علاجها", style = tfStyle(11f, FontWeight.Normal, t.ink3))
            return@Column
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            // الترتيب زي `.td-top`: رقم السنة أول (يمين في RTL) وبعده الحالة.
            Box(
                Modifier.size(24.dp).clip(RoundedCornerShape(percent = 50)).background(t.surface3),
                contentAlignment = Alignment.Center
            ) {
                Text(selected.toString(), style = tfStyle(11f, FontWeight.Bold, t.ink))
            }
            Spacer(Modifier.width(8.dp))
            val mark = rememberPath(condition.shape.d)
            androidx.compose.foundation.Canvas(Modifier.size(12.dp)) {
                val s = size.minDimension / 24f
                scale(s, s, pivot = Offset.Zero) { drawPath(mark, color = condition.color(t)) }
            }
            Spacer(Modifier.width(5.dp))
            Text(condition.label, style = tfStyle(11.5f, FontWeight.Bold, condition.color(t)))
        }
        Text(
            "مفيش علاج مسجل على السنة دي",
            Modifier.padding(top = 4.dp),
            style = tfStyle(11f, FontWeight.Normal, t.ink2)
        )
        if (history.isNotEmpty()) {
            Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                history.forEach { (date, note, _) ->
                    Row {
                        Text(date, style = tfStyle(10f, FontWeight.Bold, t.accent))
                        Spacer(Modifier.width(8.dp))
                        Text(note, style = tfStyle(10f, FontWeight.Normal, t.ink3))
                    }
                }
            }
        }
    }
}

// ---- خطة العلاج ----------------------------------------------------------------

/** «سن 36» أو «عامة» — الخطوة العامة على الفم كله مش على سن. */
private fun planToothLabel(tooth: Int?): String =
    if (tooth == null) "عامة" else "سن " + tooth

/** سطر التاريخ: تاريخ الإضافة، وتاريخ التنفيذ لو الخطوة تمت. */
private fun planDateLine(step: PlanStep): String {
    val added = "أضيفت " + Fmt.date(step.addedAt)
    val done = step.doneAt?.let { " · تمت " + Fmt.date(it) }
    return if (done == null) added else added + done
}

/** `PlanTooth`: شكل السنة، وتعبئته من تحت بنسبة الإنجاز. */
@Composable
private fun TfPlanTooth(ratio: Float) {
    val t = tf()
    val path = rememberPath(PLAN_TOOTH_D)
    androidx.compose.foundation.Canvas(Modifier.size(26.dp)) {
        val s = size.minDimension / 24f
        scale(s, s, pivot = Offset.Zero) {
            drawPath(path, color = t.accent.copy(alpha = 0.55f), style = Stroke(width = 1.5f))
            clipPath(path) {
                val h = 24f * ratio.coerceIn(0f, 1f)
                drawRect(
                    color = t.accent,
                    topLeft = Offset(0f, 24f - h),
                    size = Size(24f, h)
                )
            }
        }
    }
}

/** صف خطوة: مربع الصح، العنوان والتاريخ، وسنة الخطة. */
@Composable
private fun TfStepRow(step: PlanStep, onToggle: () -> Unit) {
    val t = tf()
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(t.chip))
            .background(t.surface2)
            .border(t.skin.shapes.borderWidth, t.line, RoundedCornerShape(t.chip))
            .skinClickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (step.done) t.good else Color.Transparent)
                .border(1.5.dp, if (step.done) t.good else t.ink3.copy(alpha = 0.6f), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (step.done) {
                Image(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(t.solidInk)
                )
            }
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                step.serviceName.ifBlank { "خطوة" } + " · " + planToothLabel(step.tooth),
                style = tfStyle(12f, FontWeight.SemiBold, if (step.done) t.ink2 else t.ink),
                textDecoration = if (step.done) TextDecoration.LineThrough else null
            )
            Text(planDateLine(step), style = tfStyle(10f, FontWeight.Normal, t.ink3))
            if (step.note.isNotBlank()) {
                Text(step.note, style = tfStyle(10f, FontWeight.Normal, t.ink2), maxLines = 2)
            }
        }
        Spacer(Modifier.width(9.dp))
        TfPlanTooth(if (step.done) 1f else 0.15f)
    }
}

// ---- الشاشة ---------------------------------------------------------------------

/**
 * ملف المريض بشكل النموذج، للثيمات الستة (الثيم الأساسي بيفضل على شاشته القديمة).
 *
 * نفس الـ`state` ونفس `patientId` ونفس كل إجراء في `PatientFileScreen`: مفيش حذف
 * وظيفة ولا منطق جديد — الشكل بس اللي بيتغيّر.
 */
@Composable
fun ThemedPatientFileScreen(
    state: AppState,
    patientId: String,
    skin: Skin = LocalSkin.current
) {
    CompositionLocalProvider(LocalSkin provides skin) {
        PatientFileBody(state, patientId)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatientFileBody(state: AppState, patientId: String) {
    val t = tf()
    val ctx = LocalContext.current
    if (!state.identity.can("patients")) {
        val refusal = refuse(
            Guards.PERMISSION,
            "الحساب ده مش مسموح له بملف المريض. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
            "روح للرئيسية",
            state.diag
        )
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("themedpatientscreen:1"))
                .screenBottomInset().padding(horizontal = t.skin.shapes.bodySide, vertical = t.skin.shapes.bodyTop)
        ) {
            TfCard {
                Text("مش مسموح", style = tfStyle(13.5f, FontWeight.Bold, t.ink))
                Text(refusal.cause, Modifier.padding(top = 8.dp), style = tfStyle(13.5f, FontWeight.Normal, t.ink2))
                TfAction(refusal.fixLabel) { state.open(Route.Home) }
            }
        }
        return
    }
    val p = state.repo.patient(patientId)
    if (p == null) {
        val waiting = !state.loadedOnce && !state.readFailed
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("themedpatientscreen:2"))
                .screenBottomInset().padding(horizontal = t.skin.shapes.bodySide, vertical = t.skin.shapes.bodyTop)
        ) {
            TfCard {
                Text(
                    if (waiting) "بنجيب ملف المريض…" else "المريض مش موجود",
                    style = tfStyle(13.5f, FontWeight.Bold, t.ink)
                )
                Text(
                    when {
                        waiting -> "البيانات لسه بتوصل من السحابة."
                        state.readFailed -> "مقدرتش أقرا المرضى من السحابة — جرّب تاني بعد شوية."
                        else -> "السجل ده مش موجود في العيادة دلوقتي. لو اتمسح وهو مقفول، مفيش حاجة تتعرض."
                    },
                    Modifier.padding(top = 8.dp),
                    style = tfStyle(13.5f, FontWeight.Normal, t.ink2)
                )
                TfAction("قايمة المرضى") { state.open(Route.Patients) }
            }
        }
        return
    }

    val ready = state.identity as? IdentityState.Ready
    val canMoney = ready != null && ready.can("accounts")
    val canSeeMoney = ready != null && ready.canSeeMoney()
    val canDelete = ready != null && ready.can("delete")
    val refuseMoney = {
        state.refusal = refuse(
            Guards.PERMISSION,
            "الفلوس دي صلاحية المدير — الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
            "تمام",
            state.diag
        )
        Unit
    }
    val money = remember(state.revision, patientId) {
        patientMoney(state.repo, patientId, PaymentConflicts.pendingAmount(ctx))
    }
    val rows = remember(state.revision, patientId) { statementRows(state.repo, patientId) }
    val visits = remember(state.revision, patientId) {
        state.repo.visitsOf(patientId).sortedByDescending { it.at }
    }
    var dialog by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf("visits") }
    var editPay by remember { mutableStateOf<Payment?>(null) }
    var editDisc by remember { mutableStateOf<Discount?>(null) }
    var tooth by remember { mutableStateOf<Int?>(null) }

    // **تعارض دفعة** — نفس اللي في الشاشة الحالية: السؤال على ملف صاحب الرقم، والقرار
    // بيكتب عبر `ConflictResolve` (اللي بيمرّ على نفس حارس التعارض).
    val actor = (state.identity as? IdentityState.Ready)
        ?.let { displayNameOf(it).ifBlank { "—" } } ?: "—"
    val pendingConflict = remember(state.revision) {
        PaymentConflicts.all(ctx).firstOrNull { it.patientId == patientId }
    }
    var conflictLater by remember { mutableStateOf<String?>(null) }
    if (pendingConflict != null && conflictLater != pendingConflict.conflictDocId) {
        val c = pendingConflict
        ConflictScreenGuarded(
            state = state,
            conflict = c,
            onBothAreRight = {
                if (ConflictResolve.bothAreRight(state.repo, c, actor)) {
                    PaymentConflicts.remove(ctx, c.conflictDocId)
                }
                state.bumpRevision()
            },
            onKeepFirst = {
                if (ConflictResolve.keepFirst(state.repo, c, actor)) {
                    PaymentConflicts.remove(ctx, c.conflictDocId)
                }
                state.bumpRevision()
            },
            onKeepSecond = {
                if (ConflictResolve.keepSecond(state.repo, c, actor)) {
                    PaymentConflicts.remove(ctx, c.conflictDocId)
                }
                state.bumpRevision()
            },
            onLater = { conflictLater = c.conflictDocId }
        )
    }

    val lastVisit = visits.firstOrNull()?.at
    val meta = listOfNotNull(
        p.age.trim().takeIf { it.isNotBlank() }?.let { it + " سنة" },
        lastVisit?.let { "آخر زيارة " + Fmt.date(it) }
    ).joinToString(" · ")
    val onCopyPhone = {
        if (p.phone.isNotBlank()) {
            val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("رقم المريض", p.phone))
                com.drbadr.myclinic.ui.FloatToast.show(ctx, "اتنسخ")
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberKeptScroll(ScrollMemory.keyFor("themedpatientscreen:3", patientId)))
            .screenBottomInset()
            .padding(
                start = t.skin.shapes.bodySide,
                end = t.skin.shapes.bodySide,
                top = t.skin.shapes.bodyTop,
                bottom = t.skin.shapes.bodyBottom
            ),
        verticalArrangement = Arrangement.spacedBy(t.skin.shapes.bodyGap)
    ) {
        // ---- رأس الملف ----
        Row(verticalAlignment = Alignment.CenterVertically) {
            TfIconButton(R.drawable.ic_back, flip = true) { state.back() }
            Spacer(Modifier.width(HEAD_GAP))
            Column(Modifier.weight(1f)) {
                Text(p.name, style = tfStyle(19f, FontWeight.Bold, t.ink))
                if (meta.isNotBlank()) {
                    Text(meta, Modifier.padding(top = 2.dp), style = tfStyle(11.5f, FontWeight.Normal, t.ink3))
                }
                if (p.phone.isNotBlank()) {
                    Text(
                        p.phone,
                        Modifier.padding(top = 2.dp).clickable { onCopyPhone() },
                        style = tfStyle(11.5f, FontWeight.Normal, t.ink3)
                    )
                }
            }
            if (canSeeMoney && money.balance > 0.001) {
                Spacer(Modifier.width(8.dp))
                TfChip(Fmt.money(money.balance), ChipTone.DUE)
            }
        }

        // ---- خريطة الأسنان ----
        // **الحالات فاضية عن قصد**: موديل التطبيق مافيهوش حقل سن، فكل الـ32 سنة
        // «سليمة» والتفاصيل بتقول «مفيش علاج مسجل». مفيش حالة مخترعة على شاشة طبية.
        val teeth: Map<Int, ToothCondition> = emptyMap()
        TfCard {
            TfCardHead("خريطة الأسنان") { TfPill("اضغط على سنة") }
            TfLegend()
            TfArch(teeth = teeth, selected = tooth, upper = true, onSelect = { tooth = it })
            TfArch(teeth = teeth, selected = tooth, upper = false, onSelect = { tooth = it })
            TfToothDetail(
                selected = tooth,
                condition = tooth?.let { teeth[it] ?: ToothCondition.HEALTHY },
                history = emptyList()
            )
        }

        // ---- خطة العلاج ----
        // **الخطوات من ملف المريض نفسه** (`dental.plan`) — قبل كده كانت القايمة هنا
        // مكتوبة بالإيد كـ`emptyList()` ثابتة، فالكارت كان بيقول «مفيش خطة» و٠٪ لكل
        // مريض للأبد مهما حصل.
        val plan = remember(state.revision, patientId) { state.repo.planStepsOf(patientId) }
        val planRatio = planRatioOf(plan)
        // الكتابة في `dental` محتاجة مفتاح `dentalEdit` (قواعد السحابة) — الدكتور
        // دايمًا معاه، والمساعد بيشوف الخطة ومابيعدلهاش.
        val canPlan = ready != null && ready.can("dentalEdit")
        TfCard {
            TfCardHead("خطة العلاج") { TfPill((planRatio * 100f).toInt().toString() + "%") }
            TfBar(planRatio)
            if (plan.isEmpty()) {
                Text(
                    "مفيش خطة علاج مسجلة للمريض ده",
                    Modifier.padding(top = 12.dp),
                    style = tfStyle(11f, FontWeight.Normal, t.ink3)
                )
            } else {
                Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    plan.forEach { step ->
                        TfStepRow(step) {
                            if (!canPlan) {
                                notice = "الخطة دي صلاحية الدكتور — المساعد بيشوفها ومابيعدلهاش"
                            } else {
                                val r = state.repo.setPlanStepDone(
                                    step.id, !step.done, java.time.Instant.now()
                                )
                                notice = if (r.state == com.drbadr.myclinic.core.WriteState.FAILED)
                                    "الخطوة ماتعدلتش — جرّب تاني"
                                else "الخطوة: " + receiptLine(r)
                                state.bumpRevision()
                            }
                        }
                    }
                    if (planRatio >= 1f) {
                        Text(
                            "الخطة خلصت",
                            Modifier.fillMaxWidth().padding(top = HEAD_GAP),
                            style = tfStyle(11f, FontWeight.Bold, t.good),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            if (canPlan) {
                Row(Modifier.fillMaxWidth().padding(top = HEAD_GAP)) {
                    TfAction("+ أضف للخطة") { dialog = "plan" }
                }
            } else {
                Text(
                    "التعديل على الخطة من حساب الدكتور",
                    Modifier.padding(top = HEAD_GAP),
                    style = tfStyle(10f, FontWeight.Normal, t.ink3)
                )
            }
        }

        // ---- الفلوس (نفس أرقام الشاشة الحالية) ----
        if (canSeeMoney) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TfStat(
                    "صافي الزيارة الحالية",
                    if (money.hasVisits) Fmt.money(money.currentVisitNet) else "مفيش",
                    t.ink,
                    Modifier.weight(1f)
                )
                TfStat(
                    "متأخر من قبل",
                    if (money.carried > 0.001) Fmt.money(money.carried) else "مفيش",
                    if (money.carried > 0.001) t.p.warn else t.good,
                    Modifier.weight(1f)
                )
            }
            TfStat(
                if (money.balancePiasters >= 0L) "إجمالي المبلغ على المريض" else "رصيد له",
                totalValueText(money),
                if (money.balance > 0.001) t.bad else t.ink,
                Modifier.fillMaxWidth()
            )
        }

        // ---- الإجراءات: كل زر في الشاشة الحالية موجود بنفس النداء ----
        TfCard {
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TfAction("+ زيارة / خدمة") { if (canMoney) dialog = "visit" else refuseMoney() }
                TfAction("+ دفعة") { if (canMoney) dialog = "pay" else refuseMoney() }
                TfAction("+ خصم") { if (canMoney) dialog = "disc" else refuseMoney() }
                TfAction("تعديل الفلوس") { if (canMoney) dialog = "money" else refuseMoney() }
                TfAction("+ متابعة") { dialog = "fu" }
                TfAction("+ روشتة") { state.open(Route.PrescriptionsFor(p.id)) }
                TfAction("تعديل البيانات") { dialog = "data" }
                TfAction("واتساب") {
                    val i = Wa.intent(p.phone, "")
                    if (i == null) {
                        notice = "المريض ملوش رقم مسجّل"
                    } else {
                        try {
                            ctx.startActivity(i)
                        } catch (e: ActivityNotFoundException) {
                            notice = "واتساب بيزنس مش متسطب على التليفون"
                        }
                    }
                }
                if (canDelete) {
                    TfAction("مسح الملف بالكامل", danger = true) { dialog = "delete" }
                }
            }
            if (p.address.isNotBlank()) {
                Text("📍 " + p.address, Modifier.padding(top = 8.dp), style = tfStyle(12.5f, FontWeight.Normal, t.ink2))
            }
            if (p.note.isNotBlank()) {
                Text("📝 " + p.note, Modifier.padding(top = 2.dp), style = tfStyle(12.5f, FontWeight.Normal, t.ink2))
            }
        }

        // ---- كشف الحساب ----
        if (canMoney) {
            TfCard {
                TfCardHead("كشف الحساب") {
                    TfChip(
                        Money.owedOf(Money.piastersOf(money.balance)),
                        if (money.balance > 0.001) ChipTone.DUE else ChipTone.OK
                    )
                }
                if (rows.isEmpty()) {
                    Text("مفيش حركة على الحساب لسه", style = tfStyle(12f, FontWeight.Normal, t.ink3))
                } else {
                    StatementRows(rows)
                }
            }
        }

        TfTabsCard(
            state = state,
            patient = p,
            tab = tab,
            onTab = { tab = it },
            visits = visits,
            canMoney = canMoney,
            canSeeMoney = canSeeMoney,
            canDelete = canDelete,
            onEditPayment = { editPay = it },
            onEditDiscount = { editDisc = it }
        )

        notice?.let {
            Text(it, style = tfStyle(11.5f, FontWeight.Normal, t.ink3))
        }
    }

    editDisc?.let { d ->
        EditDiscountDialog(
            state.repo, d,
            onDone = { notice = it; state.bumpRevision() },
            onClose = { editDisc = null },
            allowed = canMoney
        )
    }
    editPay?.let { pay ->
        EditPaymentDialog(
            state.repo, pay,
            onDone = { notice = it; state.bumpRevision() },
            onClose = { editPay = null },
            allowed = canMoney
        )
    }

    when (dialog) {
        "visit" -> AddVisitDialog(state.repo, p, onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null }, allowed = canMoney)
        "pay" -> AddPaymentDialog(
            state.repo, p, (ready?.email ?: "").ifBlank { "—" },
            onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null },
            allowed = canMoney
        )
        "disc" -> AddDiscountDialog(state.repo, p, onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null }, allowed = canMoney)
        "fu" -> AddFollowUpDialog(state.repo, p, onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null })
        // السن اللي متحدد في الخريطة فوق بيتاخد معاه، ولو مفيش سن متحدد تبقى خطوة عامة.
        "plan" -> AddPlanStepDialog(
            state.repo, p, initialTooth = tooth,
            onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null }
        )
        "money" -> EditMoneyDialog(state.repo, p, onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null }, allowed = canMoney)
        "data" -> EditPatientDialog(state.repo, p, onDone = { notice = it; state.bumpRevision() }, onClose = { dialog = null })
        "delete" -> GlassAlertDialog(
            onDismissRequest = { dialog = null },
            // مسح الملف هدّام — الحوار بيتلوّن أحمر.
            destructive = true,
            title = { Text("مسح الملف بالكامل؟") },
            text = { Text("ملف ${p.name} وكل زياراته ومدفوعاته هيتشالوا. مش هينفع يرجعوا.") },
            confirmButton = {
                TextButton(onClick = {
                    state.repo.deletePatient(p.id)
                    dialog = null
                    state.open(Route.Patients)
                }) { Text("امسح") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("إلغاء") } }
        )
    }

    state.refusal?.let { r ->
        GlassAlertDialog(
            onDismissRequest = { state.refusal = null },
            title = { Text("محتاج حاجة كمان") },
            text = { Text(r.cause, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = { TextButton(onClick = { state.refusal = null }) { Text(r.fixLabel) } }
        )
    }
}

/** كشف الحساب: عنوان اليوم مرة واحدة، وتحته حركاته — نفس ترتيب الشاشة الحالية. */
@Composable
private fun StatementRows(rows: List<com.drbadr.myclinic.ui.patients.StatementRow>) {
    val t = tf()
    val shown = rows.takeLast(15)
    Row(
        Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("البيان", Modifier.weight(2.6f), style = tfStyle(10f, FontWeight.Normal, t.ink3))
        Text("المبلغ", Modifier.weight(1f), style = tfStyle(10f, FontWeight.Normal, t.ink3), textAlign = TextAlign.End)
        Text("الباقي", Modifier.weight(1f), style = tfStyle(10f, FontWeight.Normal, t.ink3), textAlign = TextAlign.End)
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(t.line))
    shown.groupBy { Fmt.date(it.at) }.forEach { (day, dayRows) ->
        val date = dayRows.first().at.atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        Text(
            day + " · " + Fmt.weekday(date),
            Modifier.padding(top = 10.dp, bottom = 2.dp),
            style = tfStyle(11f, FontWeight.Bold, t.ink)
        )
        dayRows.forEach { r ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(2.6f)) {
                    Text(r.label, style = tfStyle(12.5f, FontWeight.Normal, t.ink), maxLines = 2)
                    if (r.discount > 0.0) {
                        Text(
                            "الخدمات " + Fmt.money(r.gross) + " بعد خصم " + Fmt.money(r.discount),
                            style = tfStyle(10f, FontWeight.Normal, t.ink3)
                        )
                    }
                }
                Text(
                    Fmt.money(r.amount),
                    Modifier.weight(1f),
                    style = tfStyle(12.5f, FontWeight.SemiBold, if (r.charge) t.ink else t.good),
                    textAlign = TextAlign.End
                )
                Text(
                    Fmt.money(r.after),
                    Modifier.weight(1f),
                    style = tfStyle(12.5f, FontWeight.Normal, t.ink3),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

/** تاب: الشكل المختار كبسولة أكسنت، وغيره سطح 2 بحد. */
@Composable
private fun TfTabChip(label: String, count: String, on: Boolean, onClick: () -> Unit) {
    val t = tf()
    val shape = RoundedCornerShape(t.chip)
    Text(
        "$label ($count)",
        Modifier
            .clip(shape)
            .background(if (on) t.accent else t.surface2)
            .border(t.skin.shapes.borderWidth, if (on) t.accent else t.line, shape)
            .skinClickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        style = tfStyle(10.5f, FontWeight.Bold, if (on) t.accentInk else t.ink2),
        maxLines = 1
    )
}

/** سطر في تاب: التاريخ، البيان، والمبلغ، وأزراره. */
@Composable
private fun TfLine(
    left: String,
    mid: String,
    right: String = "",
    action: String? = null,
    onAction: (() -> Unit)? = null,
    action2: String? = null,
    onAction2: (() -> Unit)? = null
) {
    val t = tf()
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(left, style = tfStyle(10f, FontWeight.Normal, t.ink3))
        Text(mid, Modifier.weight(1f), style = tfStyle(12.5f, FontWeight.Normal, t.ink), maxLines = 2)
        if (right.isNotBlank()) Text(right, style = tfStyle(12.5f, FontWeight.SemiBold, t.ink))
        if (action != null && onAction != null) TfAction(action, onClick = onAction)
        if (action2 != null && onAction2 != null) TfAction(action2, onClick = onAction2)
    }
}

@Composable
private fun TfTabsCard(
    state: AppState,
    patient: Patient,
    tab: String,
    onTab: (String) -> Unit,
    visits: List<Visit>,
    canMoney: Boolean,
    canSeeMoney: Boolean,
    canDelete: Boolean,
    onEditPayment: (Payment) -> Unit,
    onEditDiscount: (Discount) -> Unit
) {
    val t = tf()
    val repo = state.repo
    val pays = remember(state.revision, patient.id) { repo.paymentsOf(patient.id).sortedByDescending { it.at } }
    val discs = remember(state.revision, patient.id) { repo.discountsOf(patient.id) }
    val fus = remember(state.revision, patient.id) { repo.followUps().filter { it.patientId == patient.id } }
    val rxs = remember(state.revision, patient.id) { repo.prescriptions().filter { it.patientId == patient.id } }
    // الروشتات بتتقرا من السحابة: قايمة فاضية قبل القراية معناها «لسه ماجتش».
    val rxsLoaded = repo !is com.drbadr.myclinic.core.FirestoreRepo || repo.isLoaded()
    val canEditPay = canMoney && (repo !is com.drbadr.myclinic.core.FirestoreRepo || repo.isLoaded())
    val visitDiscs = visits.filter { com.drbadr.myclinic.core.Money.discountOf(it) > 0 }

    TfCard {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TfTabChip("الزيارات", visits.size.toString(), tab == "visits") { onTab("visits") }
            TfTabChip("المدفوعات", if (canMoney) pays.count { !it.isVoided }.toString() else "—", tab == "payments") { onTab("payments") }
            TfTabChip("الخصومات", if (canMoney) (discs.size + visitDiscs.size).toString() else "—", tab == "discounts") { onTab("discounts") }
            TfTabChip("المتابعات", fus.size.toString(), tab == "followups") { onTab("followups") }
            TfTabChip("الروشتات", rxs.size.toString(), tab == "rx") { onTab("rx") }
        }
        Column(Modifier.padding(top = 6.dp)) {
            when (tab) {
                "visits" -> {
                    val creditVisits = if (canSeeMoney) {
                        com.drbadr.myclinic.core.Money(repo).visitCreditLines(patient.id).map { it.visitId }.toSet()
                    } else emptySet()
                    visits.forEach { v -> TfVisitRow(v, canSeeMoney, repo, creditVisits) }
                }
                "payments" -> if (!canMoney) {
                    Text(
                        "المدفوعات محتاجة صلاحية الحسابات — الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                        style = tfStyle(12f, FontWeight.Normal, t.ink3)
                    )
                } else pays.forEach { pay ->
                    TfLine(
                        left = Fmt.date(pay.at),
                        mid = "دفعة · " + pay.method.label + if (pay.isVoided) " · ملغاة" else "",
                        right = Fmt.money(pay.amount),
                        action = if (canEditPay) "تعديل" else null,
                        onAction = { onEditPayment(pay) }
                    )
                }
                "discounts" -> if (!canMoney) {
                    Text(
                        "الخصومات محتاجة صلاحية الحسابات — الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                        style = tfStyle(12f, FontWeight.Normal, t.ink3)
                    )
                } else {
                    var askDelete by remember { mutableStateOf<String?>(null) }
                    visitDiscs.forEach { v ->
                        TfLine(
                            left = Fmt.date(v.at),
                            mid = "خصم على زيارة",
                            right = Fmt.money(com.drbadr.myclinic.core.Money.discountOf(v) / 100.0)
                        )
                    }
                    discs.forEach { d ->
                        TfLine(
                            left = discountDateText(d),
                            mid = if (d.note.isBlank()) "خصم" else "خصم · " + d.note,
                            right = Fmt.money(d.amount),
                            action = if (canDelete) "مسح" else null,
                            onAction = { askDelete = d.id },
                            action2 = if (canEditPay) "تعديل" else null,
                            onAction2 = { onEditDiscount(d) }
                        )
                    }
                    askDelete?.let { id ->
                        GlassAlertDialog(
                            onDismissRequest = { askDelete = null },
                            // مسح الخصم هدّام — الحوار بيتلوّن أحمر.
                            destructive = true,
                            title = { Text("تحذف الخصم؟") },
                            text = { Text("الخصم هيتشال من كشف الحساب والرصيد هيرجع زي ما كان.") },
                            confirmButton = {
                                TextButton(onClick = {
                                    repo.deleteDiscount(id)
                                    askDelete = null
                                }) { Text("مسح") }
                            },
                            dismissButton = { TextButton(onClick = { askDelete = null }) { Text("إلغاء") } }
                        )
                    }
                }
                "followups" -> fus.forEach { f ->
                    TfLine(
                        left = Fmt.date(f.due),
                        mid = when {
                            f.cancelled -> "ملغية"
                            f.done -> "خلصت"
                            f.everyDays > 0 -> Ar.every(f.everyDays)
                            else -> "متابعة"
                        },
                        right = f.note
                    )
                }
                "rx" -> TfRxTab(state, patient, rxs, rxsLoaded)
            }
            val locked = (tab == "payments" || tab == "discounts") && !canMoney
            val isEmpty = when (tab) {
                "visits" -> visits.isEmpty()
                "payments" -> pays.isEmpty()
                "discounts" -> discs.isEmpty() && visitDiscs.isEmpty()
                "followups" -> fus.isEmpty()
                else -> rxs.isEmpty()
            }
            if (!locked && isEmpty && !(tab == "rx" && !rxsLoaded)) {
                Text("مفيش حاجة في التاب ده لسه", Modifier.padding(top = 8.dp), style = tfStyle(11f, FontWeight.Normal, t.ink3))
            }
        }
    }
}

/** صف زيارة: التاريخ والصافي، وتحتهم بنود الخدمة، وسطر الخصم آخر حاجة. */
@Composable
private fun TfVisitRow(
    v: Visit,
    showPrices: Boolean,
    repo: com.drbadr.myclinic.core.ClinicRepo,
    creditVisits: Set<String>
) {
    val t = tf()
    val items = visitItems(v)
    val disc = visitDiscount(v)
    val net = v.priceOverride ?: v.total
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(Fmt.date(v.at), Modifier.weight(1f), style = tfStyle(10f, FontWeight.Normal, t.ink3))
            if (showPrices) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        Money.visitNetText(Money.piastersOf(net)),
                        style = tfStyle(12.5f, FontWeight.SemiBold, t.ink)
                    )
                    if (disc > 0.0) {
                        Text("الخدمات " + Fmt.money(visitGross(v)), style = tfStyle(10f, FontWeight.Normal, t.ink3))
                    }
                    if (v.id in creditVisits) {
                        Text(
                            Money(repo).visitStateText(v),
                            style = tfStyle(10f, FontWeight.Bold, t.p.warn)
                        )
                    }
                }
            }
        }
        items.forEach { (name, price) ->
            Row(Modifier.fillMaxWidth().padding(top = 3.dp), verticalAlignment = Alignment.Top) {
                Text(name, Modifier.weight(1f), style = tfStyle(12.5f, FontWeight.Normal, t.ink))
                if (showPrices && price != 0.0) {
                    Text(Fmt.money(price), style = tfStyle(12.5f, FontWeight.Normal, t.ink3), textAlign = TextAlign.End)
                }
            }
        }
        if (showPrices && disc > 0.0) {
            Text(
                "خصم " + Fmt.money(disc),
                Modifier.padding(top = 3.dp),
                style = tfStyle(12.5f, FontWeight.Bold, t.accent)
            )
        }
    }
}

/** تاب الروشتات: فتح وطباعة زي الشاشة الحالية، والورقة بتفتح فوق الشاشة. */
@Composable
private fun TfRxTab(state: AppState, patient: Patient, rxs: List<Prescription>, loaded: Boolean) {
    val t = tf()
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var viewing by remember { mutableStateOf<Prescription?>(null) }
    var rxNotice by remember { mutableStateOf<String?>(null) }
    if (!loaded) {
        Text("الروشتات بتتحمّل…", style = tfStyle(12f, FontWeight.Normal, t.ink3))
    } else rxs.forEach { r ->
        Row(
            Modifier.fillMaxWidth().padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(Fmt.date(r.at), style = tfStyle(10f, FontWeight.Normal, t.ink3))
            Text(
                "${r.lines.count { it.drugEn.isNotBlank() }} دواء",
                Modifier.weight(1f),
                style = tfStyle(12.5f, FontWeight.Normal, t.ink)
            )
            TfAction("فتح") { viewing = r }
            TfAction("طباعة") {
                RxPdf.printRx(
                    ctx = ctx,
                    rx = r,
                    age = patient.age,
                    notes = r.notes,
                    onResult = { ok, why ->
                        scope.launch { if (!ok) rxNotice = "الطباعة ماحصلتش: " + (why ?: "سبب غير معروف") }
                    }
                )
            }
        }
    }
    rxNotice?.let { Text(it, Modifier.padding(top = 6.dp), style = tfStyle(11f, FontWeight.Normal, t.ink3)) }
    viewing?.let { rx ->
        Dialog(
            onDismissRequest = { viewing = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(Modifier.fillMaxSize().imePadding().screenEdgeInset(), color = Color.Transparent) {
                GlassBackdrop {
                    PrescriptionView(state, rx, onClose = { viewing = null })
                }
            }
        }
    }
}

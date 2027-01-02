package com.drbadr.myclinic.ui.themed

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Wa
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.core.visitIdOf
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.LineIcon
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.bookings.BookingActionSheet
import com.drbadr.myclinic.ui.bookings.BookingFormDialog
import com.drbadr.myclinic.ui.bookings.CancelBookingDialog
import com.drbadr.myclinic.ui.bookings.CheckoutDialog
import com.drbadr.myclinic.ui.bookings.DeleteBookingDialog
import com.drbadr.myclinic.ui.patients.AddPaymentDialog
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.rememberShownDay
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.skins.ButtonShadowKind
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.SkinButton
import com.drbadr.myclinic.ui.skins.SkinShadow
import com.drbadr.myclinic.ui.skins.mixToward
import com.drbadr.myclinic.ui.skins.skinClickable
import java.time.LocalDate
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs

/**
 * شاشة «الحجوزات» المثيمة — نسخة واحدة ترسم ستة ثيمات.
 *
 * **الوظيفة هي وظيفة [com.drbadr.myclinic.ui.bookings.BookingsPage] بالحرف**: نفس اليوم
 * المعروض (`rememberShownDay`)، نفس البحث في كل الأيام بـ`patientMatches`، نفس العدّادات
 * الخمسة، نفس صف الحجز اللي بيفتح قائمة الأفعال، ونفس الحوارات — `BookingFormDialog`،
 * `BookingActionSheet`، `CancelBookingDialog`، `DeleteBookingDialog`، `CheckoutDialog`،
 * `AddPaymentDialog`، و`GlassAlertDialog` بتاع الرفض. **مفيش نسخة تانية من أي حوار**،
 * ومفيش منطق كتابة أو حساب جديد: الشاشة بتنده على نفس `AppState`/`repo` اللي الشاشة
 * الحالية بتنده عليها.
 *
 * **مصدر كل رقم:**
 * - `clinic-themes-prototype-145d7769.html` (CSS النموذج نفسه):
 *   `.screen-head` فرق 10 · `h1` 19/700 · `.screen-head p` 11.5 · `.icon-btn` 34 دائرة ·
 *   `.card` حشو 13 و`--r-card` · `.card-head` فراغ 9 · `.card-head h2` 13.5/700 ·
 *   `.link` 11/700 · `.chip` حشو 4/8، 10/700، `--r-chip` · `.btn` حشو 10/14، 12.5/700،
 *   `--r-btn` · `.btn-mini` حشو 6/10، 11/700 · `.btn-ghost` تعبئة أكسنت ١٢٪ وحد ٣٠٪ ·
 *   `.search` حشو 10/12، فرق 8، `--r-btn` · `.day` حشو 7/6، 9.5/700، `--r-chip` ·
 *   `.appt-face` حشو 10/12، فرق 10، `--r-card` · `.appt-time` عرض 58، تعبئة أكسنت ١٢٪ ·
 *   `.q-num` 26 دائرة، أكسنت ١٨٪، 11/700 · `.empty` حشو 20، 12، سنتر.
 * - `theme-spec-b89058e0.json`: مقاسات الموك-أب (الحواف والمسافات) — النموذج هو الحكم.
 *
 * **التوكنز، مفيش رقم مكتوب بدالها:**
 * جسم الشاشة `SkinShapes.bodyTop/bodySide/bodyBottom/bodyGap` · حشو الكارت
 * `cardPadding` · تعبئة الكارت `mixToward(p.surface, p.accent, cardFillMixAccent)` بشفافية
 * `Skin.cardFillAlpha` (نفس اللي `ClinicCard` بيعمله) · الخط العلوي `SkinGlass.cardTopLine`
 * · الظل `Skin.cardShadow` (`null` = مفيش) · حافة الكارت `borderWidth` + `hairline` ·
 * زرار الأكسنت `Skin.button` (تعبئته وحبره وحدّه وظلّه بهندسته `shadowKind`) · الزرار
 * الشبح `Skin.ghostButton` · نصف القطر `card`/`chip`/`button`.
 *
 * **مفيش `skin.id ==` في الملف**، ومفيش لون ثابت: كل لون من `Palette` أو من `Skin`،
 * وكل فرق بين الثيمات بيخرج من الحقول نفسها (زي `CardStyle.HARD` = ظل صلب بإزاحة).
 *
 * **اللي مش هنا بالقصد:**
 * - الشاشة **شفافة**: الشل بيرسم الخلفية والتوهج (`GlassBackdrop`)، فمفيش لون صفحة هنا.
 * - حركة دخول الشاشة في `App.kt` (`Motion.plan` + `SkinMotion.slideDp`) — تكرارها هنا
 *   كان هيبقى حركتين على نفس الشاشة.
 * - `backdrop-filter` مالهاش مقابل على أندرويد ١١: السطح + الحد + الظل هو البديل
 *   اللي المواصفة §7.1 بتقوله.
 */

// ============================================================
// ١) التوكنز
// ============================================================

/**
 * مقاسات الخط — **dp مش sp** (قاعدة العقد + §7.10): الرقم بيتقسم على `fontScale` عشان
 * تكبير خط النظام مايكبّرش الكروت. الأرقام من CSS النموذج نفسه.
 */
// `private val` مش باراميتر عادي: الباراميتر من غير `val` بيتقرا في مهيّئات الخصائص بس،
// مش جوه الدوال — فـ`s()` كانت بتشوف `fontScale` مجهول وترجع نوع ملتبس.
private class BkType(private val fontScale: Float) {
    private fun s(dp: Float): TextUnit = (dp / fontScale).sp
    val screenTitle = s(19f)
    val screenSub = s(11.5f)
    val cardTitle = s(13.5f)
    val rowTitle = s(12.5f)
    val name = s(13f)
    val time = s(12f)
    val dayWord = s(9.5f)
    val dayNum = s(11f)
    val weekNum = s(12.5f)
    val label = s(10.5f)
    val caption = s(10.5f)
    val chip = s(10f)
    val pill = s(10.5f)
    val button = s(12.5f)
    val mini = s(11f)
    val money = s(12f)
    val num = s(11f)
}

/** دور اللون في الشاشة — كل دور بياخد تعبئته وحده من الثيم. */
private enum class BkTone { NEUTRAL, GOOD, BAD, WARN, ACCENT }

/**
 * الثيم المحلول. كل لون وحافة وحشو في الشاشة بيخرج من هنا، فمفيش رقم ولا لون ثابت
 * في المكوّنات.
 *
 * خريطة رموز المواصفة على البالِت: page/bg ← `p.bg` · surface ← `p.surface` ·
 * surface-2 ← `p.surface2` · ink ← `p.text` · ink-2 ← `p.muted` · ink-3 ← `p.muted`
 * بشفافية · line ← حد الشعر في `SkinShapes` وإلا `p.line` · accent ← `p.primary` ·
 * accent-2 ← `p.primaryDark` · good ← `p.ok` · bad ← `p.danger` · warn ← `p.warn`.
 */
private class Bk(val skin: Skin, val p: Palette, val dark: Boolean) {
    // جسم الشاشة من الثيم — «هادي» 16/16/22 وفرق 16، والباقي 12/14/20 وفرق 12.
    val bodyTop: Dp = skin.shapes.bodyTop
    val bodySide: Dp = skin.shapes.bodySide
    val bodyBottom: Dp = skin.shapes.bodyBottom
    val bodyGap: Dp = skin.shapes.bodyGap
    // الكارت: حشوه وحافته وظلّه من الثيم نفسه.
    val cardPadding: Dp = skin.shapes.cardPadding
    val cardRadius: Dp = skin.shapes.card
    val chipRadius: Dp = skin.shapes.chip
    val btnRadius: Dp = skin.shapes.button
    val borderWidth: Dp = skin.shapes.borderWidth

    val ink: Color = p.text
    val ink2: Color = p.muted
    val ink3: Color = p.muted.copy(alpha = 0.72f)
    val line: Color = (if (dark) skin.shapes.hairlineDark ?: skin.shapes.hairline
    else skin.shapes.hairline) ?: p.line
    val accent: Color = p.primary
    val accent2: Color = p.primaryDark
    val accentInk: Color = p.accentInk

    /**
     * تعبئة الكارت: سطح الثيم مدموج فيه الأكسنت بنسبة `cardFillMixAccent` (نيون ٨٪،
     * والباقي صفر = سطح صريح)، وشفافيتها `cardFillAlpha` (١ للستة، ٠٫٣٠ للافتراضي).
     * نفس المعادلة اللي `ClinicCard` بيعملها — مكان واحد للقرار.
     */
    val cardFill: Color =
        mixToward(p.surface, p.accent, skin.cardFillMixAccent)
            .copy(alpha = p.surface.alpha * skin.cardFillAlpha)

    /** ظل الكارت من الثيم (`Skin.cardShadow`)، مش جدول هنا. `null` = مفيش ظل. */
    val cardShadow: SkinShadow? = skin.cardShadow
    /** `CardStyle.HARD` (جريء) = ظل صلب بإزاحة من غير تمويه. */
    val hardShadow: Boolean = skin.cardStyle == CardStyle.HARD

    fun role(tone: BkTone): Color = when (tone) {
        BkTone.NEUTRAL -> p.text
        BkTone.GOOD -> p.ok
        BkTone.BAD -> p.danger
        BkTone.WARN -> p.warn
        BkTone.ACCENT -> p.primary
    }

    /** الشيبس: تعبئة ١٥٪، حد ٣٤٪، ونص الدور ممزوج بالحبر (`.chip-*`). */
    fun chipFill(tone: BkTone): Color =
        if (tone == BkTone.NEUTRAL) p.surface2 else lerp(p.surface, role(tone), 0.15f)

    fun chipLine(tone: BkTone): Color =
        if (tone == BkTone.NEUTRAL) line.copy(alpha = 0.6f) else role(tone).copy(alpha = 0.34f)

    fun chipInk(tone: BkTone): Color =
        if (tone == BkTone.NEUTRAL) ink2 else lerp(role(tone), ink, 0.15f)
}

// ============================================================
// ٢) المكوّنات
// ============================================================

/**
 * ظل الكارت: جريء مستطيل صلب بإزاحة (`.card-shadow: 5px 5px 0`)، والباقي ظل الثيم
 * المموّه. `null` (هادي) = مفيش ظل خالص.
 */
private fun Modifier.bkCardShadow(bk: Bk, shape: Shape): Modifier {
    val sh = bk.cardShadow ?: return this
    if (bk.hardShadow) return drawBehind {
        val offX = sh.offsetX.dp.toPx()
        val offY = sh.offsetY.dp.toPx()
        drawRoundRect(
            color = sh.color,
            topLeft = Offset(offX, offY),
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(bk.cardRadius.toPx(), bk.cardRadius.toPx())
        )
    }
    return shadow(
        elevation = sh.blur.dp,
        shape = shape,
        clip = false,
        ambientColor = sh.color,
        spotColor = sh.color
    )
}

/**
 * ظل الزرار من الثيم — **اللون لوحده مايوصفش الظل** (`SkinButton.shadowKind`):
 * ذهبي توهج ٢٢ · نيون توهج ١٦ · بابلّي شفة ٤ لتحت · جريء إزاحة ٣.
 */
private fun Modifier.bkButtonShadow(btn: SkinButton?, shape: Shape, radius: Dp): Modifier {
    val sh = btn?.shadow ?: return this
    if (btn.shadowKind == ButtonShadowKind.NONE || btn.shadowDp <= 0) return this
    return when (btn.shadowKind) {
        ButtonShadowKind.GLOW -> shadow(
            elevation = btn.shadowDp.dp,
            shape = shape,
            clip = false,
            ambientColor = sh,
            spotColor = sh
        )
        ButtonShadowKind.LIP -> drawBehind {
            val off = btn.shadowDp.dp.toPx()
            drawRoundRect(
                color = sh,
                topLeft = Offset(0f, off),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(radius.toPx(), radius.toPx())
            )
        }
        ButtonShadowKind.OFFSET -> drawBehind {
            val off = btn.shadowDp.dp.toPx()
            drawRoundRect(
                color = sh,
                topLeft = Offset(off, off),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(radius.toPx(), radius.toPx())
            )
        }
        ButtonShadowKind.NONE -> this
    }
}

/**
 * خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`).
 *
 * النموذج بيرسمه `inset 0 1px 0` — **خط ثابت، مش لمعة بتتحرك**: الزجاجي أبيض ٢٥٪،
 * والذهبي ٦٪، والباقي `null` = مفيش خط.
 */
private fun Modifier.bkTopLine(bk: Bk): Modifier {
    val ink = bk.skin.glass.cardTopLine ?: return this
    return drawBehind {
        drawRect(color = ink, topLeft = Offset.Zero, size = Size(size.width, 1.dp.toPx()))
    }
}

/** كارت: حشو الثيم (`cardPadding`)، حافة `--r-card`، حد وظل الثيم (`.card`). */
@Composable
private fun BkCard(
    bk: Bk,
    modifier: Modifier = Modifier,
    fill: Color = bk.cardFill,
    borderColor: Color = bk.line,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(bk.cardRadius)
    Box(
        modifier
            .fillMaxWidth()
            .bkCardShadow(bk, shape)
            .clip(shape)
            .background(fill)
            .bkTopLine(bk)
            .border(bk.borderWidth, borderColor, shape)
    ) {
        Column(Modifier.padding(bk.cardPadding), content = content)
    }
}

/** شيبس حالة: حشو 4/8، 10/700 (`.chip`). */
@Composable
private fun BkChip(bk: Bk, t: BkType, text: String, tone: BkTone) {
    val shape = RoundedCornerShape(bk.chipRadius)
    Box(
        Modifier
            .clip(shape)
            .background(bk.chipFill(tone))
            .border(bk.borderWidth, bk.chipLine(tone), shape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text,
            style = TextStyle(fontSize = t.chip, fontWeight = FontWeight.Bold, color = bk.chipInk(tone)),
            maxLines = 1
        )
    }
}

/**
 * زرار الأكسنت (`.btn`): تعبئته وحبره وحدّه وظلّه من `Skin.button`.
 * الارتفاع 44dp مش 31: النموذج زرار ويب، والتطبيق بيفرض مساحة لمس مريحة.
 */
@Composable
private fun BkBtn(
    bk: Bk,
    t: BkType,
    text: String,
    modifier: Modifier = Modifier,
    tag: String? = null,
    onClick: () -> Unit
) {
    val btn = bk.skin.button
    val shape = RoundedCornerShape(bk.btnRadius)
    val fill = btn?.bg ?: bk.accent
    val ink = btn?.ink ?: bk.accentInk
    val edge = btn?.border
    Box(
        modifier
            .heightIn(min = 44.dp)
            .bkButtonShadow(btn, shape, bk.btnRadius)
            .clip(shape)
            .background(fill)
            .then(
                if (edge != null) Modifier.border(bk.borderWidth, edge, shape) else Modifier
            )
            .skinClickable { onClick() }
            .padding(horizontal = 14.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = TextStyle(fontSize = t.button, fontWeight = FontWeight.Bold, color = ink),
            maxLines = 1
        )
    }
}

/**
 * الزرار الشبح (`.btn-ghost`): تعبئة أكسنت ١٢٪ وحد ٣٠٪ وحبر أكسنت — قاعدة تانية في
 * النموذج، وحقل تالت في الثيم (`Skin.ghostButton`). `null` = نفس الوصفة من البالِت.
 */
@Composable
private fun BkGhost(
    bk: Bk,
    t: BkType,
    text: String,
    modifier: Modifier = Modifier,
    tag: String? = null,
    onClick: () -> Unit
) {
    val g = bk.skin.ghostButton
    val shape = RoundedCornerShape(bk.chipRadius)
    val fill = g?.bg ?: bk.accent.copy(alpha = 0.12f)
    val ink = g?.ink ?: bk.accent
    val edge = g?.border ?: bk.accent.copy(alpha = 0.30f)
    Box(
        modifier
            .heightIn(min = 34.dp)
            .clip(shape)
            .background(fill)
            .border(bk.borderWidth, edge, shape)
            .skinClickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = TextStyle(fontSize = t.mini, fontWeight = FontWeight.Bold, color = ink),
            maxLines = 1,
            softWrap = false
        )
    }
}

/** أول يوم في الأسبوع المعروض. */
private val BK_WEEK_START = DayOfWeek.SATURDAY

/** أقل سحبة تتحسب تقليب أسبوع. */
private val BK_SWIPE_MIN = 48.dp

/**
 * شريط الأسبوع (`.days` / `.day`): ٧ خانات بفرق ٥، في كل خانة اسم اليوم ورقمه.
 * المختار أكسنت كامل وحبره `accentInk` (الاسم ٧٠٪).
 *
 * السحب بيقلّب أسبوع على نفس يوم الأسبوع، وبينده على نفس `onPick` بتاع اختيار اليوم.
 * في العربي السحب لليمين = الأسبوع الجاي (الأيام ماشية من اليمين للشمال).
 */
@Composable
private fun BkWeekStrip(bk: Bk, t: BkType, day: LocalDate, onPick: (LocalDate) -> Unit) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val pick by rememberUpdatedState(onPick)
    val shownDay by rememberUpdatedState(day)
    val first = day.with(TemporalAdjusters.previousOrSame(BK_WEEK_START))
    val shape = RoundedCornerShape(bk.chipRadius)
    Row(
        Modifier
            .fillMaxWidth()
            .testTag("bookings_week")
            .pointerInput(rtl) {
                var total = 0f
                detectHorizontalDragGestures(
                    onDragStart = { total = 0f },
                    onDragEnd = {
                        if (abs(total) >= BK_SWIPE_MIN.toPx()) {
                            val forward = (total > 0f) == rtl
                            pick(shownDay.plusWeeks(if (forward) 1L else -1L))
                        }
                    }
                ) { change, amount ->
                    change.consume()
                    total += amount
                }
            },
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        repeat(7) { i ->
            val d = first.plusDays(i.toLong())
            val on = d == day
            Column(
                Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (on) bk.accent else bk.p.surface)
                    .border(bk.borderWidth, if (on) bk.accent else bk.line, shape)
                    .skinClickable { onPick(d) }
                    .semantics { selected = on }
                    .testTag("bookings_day_$i")
                    .padding(top = 7.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    Fmt.weekday(d),
                    style = TextStyle(
                        fontSize = t.dayWord,
                        color = if (on) bk.accentInk.copy(alpha = 0.70f) else bk.ink3
                    ),
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    d.dayOfMonth.toString(),
                    style = TextStyle(
                        fontSize = t.weekNum,
                        fontWeight = FontWeight.Bold,
                        color = if (on) bk.accentInk else bk.ink
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * حقل البحث (`.search`): أيقونة ١٨ + خانة، حشو 10/12، ونصف القطر `SkinShapes.button`
 * (النموذج: `.search` بياخد `--r-btn`). نفس العلامة `bookings_search` بتاعة الشاشة
 * الحالية عشان الفحوص على الجهاز تفضل شغالة.
 */
@Composable
private fun BkSearch(bk: Bk, t: BkType, query: String, onQuery: (String) -> Unit) {
    val shape = RoundedCornerShape(bk.btnRadius)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bk.cardFill)
            .border(bk.borderWidth, bk.line, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LineIcon(R.drawable.ic_search, 18, bk.ink2)
        BasicTextField(
            value = query,
            onValueChange = onQuery,
            singleLine = true,
            textStyle = TextStyle(color = bk.ink, fontSize = t.rowTitle),
            cursorBrush = SolidColor(bk.accent2),
            modifier = Modifier.weight(1f).testTag("bookings_search"),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            "بحث بالاسم أو رقم الموبايل",
                            style = TextStyle(fontSize = t.rowTitle, color = bk.ink3),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
            }
        )
    }
}

/** «مفيش حجوزات» — نفس نص الشاشة الحالية، بنفس حشو وسنتر النموذج (`.empty`). */
@Composable
private fun BkEmpty(bk: Bk, t: BkType, text: String) {
    Text(
        text,
        Modifier.fillMaxWidth().padding(20.dp),
        style = TextStyle(fontSize = t.rowTitle, color = bk.ink3),
        textAlign = TextAlign.Center
    )
}

/**
 * صف الحجز (`.appt-face` + `.queue-row`): بلوك الوقت على جنب بتعبئة أكسنت ١٢٪، والاسم
 * وتحته الخدمة والملاحظات والخصم، وشيبس الحالة والسعر. الضغط على الصف بيفتح قائمة
 * الأفعال — كل فعل بيظهر في حالته بس (نفس `BookingActionSheet`).
 *
 * «خلص» و«ملغي» باهتين (alpha 0.78) زي الشاشة الحالية، والفلوس مابتظهرش لغير
 * «الحسابات» (SPEC 3.2).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BkBookingRow(
    bk: Bk,
    t: BkType,
    state: AppState,
    booking: Booking,
    showDate: Boolean,
    canMoney: Boolean,
    onTap: () -> Unit
) {
    val ctx = LocalContext.current
    val dim = booking.status == BookingStatus.DONE || booking.status == BookingStatus.CANCELLED
    val phone = state.repo.patient(booking.patientId)?.phone ?: ""
    val noShow = booking.status == BookingStatus.CANCELLED && booking.cancelKind == BookingStatus.NO_SHOW
    val label = if (noShow) "لم يحضر" else BookingStatus.label(booking.status)
    val tone = when {
        noShow -> BkTone.BAD
        BookingStatus.waiting(booking.status) -> BkTone.WARN
        booking.status == BookingStatus.DONE -> BkTone.GOOD
        booking.status == BookingStatus.CANCELLED -> BkTone.BAD
        else -> BkTone.ACCENT
    }
    val shape = RoundedCornerShape(bk.cardRadius)
    val timeShape = RoundedCornerShape(bk.chipRadius)
    val meta = buildList {
        if (booking.serviceName.isNotBlank()) add(booking.serviceName)
        if (booking.note.isNotBlank()) add(booking.note)
        if (showDate) {
            add(Fmt.date(booking.date))
            if (phone.isNotBlank()) add(phone)
        }
        if (canMoney && booking.discount > 0.001) add("خصم " + Fmt.money(booking.discount))
        if (noShow) add("لم يحضر")
    }.joinToString(" · ")

    Box(
        Modifier
            .fillMaxWidth()
            .bkCardShadow(bk, shape)
            .clip(shape)
            .background(bk.cardFill)
            .bkTopLine(bk)
            .border(bk.borderWidth, bk.line, shape)
            .skinClickable { onTap() }
            .testTag("booking_row_" + booking.id)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                .alpha(if (dim) 0.78f else 1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // بلوك الوقت: ٥٨ عرض، تعبئة أكسنت ١٢٪، والوقت بحبر الأكسنت (`.appt-time`).
            Column(
                Modifier
                    .width(58.dp)
                    .clip(timeShape)
                    .background(bk.accent.copy(alpha = 0.12f))
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    Fmt.time(booking.at),
                    style = TextStyle(fontSize = t.time, fontWeight = FontWeight.Bold, color = bk.accent),
                    maxLines = 1,
                    softWrap = false
                )
                if (showDate) Text(
                    Fmt.date(booking.date),
                    style = TextStyle(fontSize = t.dayWord, color = bk.accent2),
                    maxLines = 1,
                    softWrap = false
                )
            }

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    booking.patientName,
                    style = TextStyle(fontSize = t.rowTitle, fontWeight = FontWeight.Bold, color = bk.ink),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (meta.isNotBlank()) Text(
                    meta,
                    style = TextStyle(fontSize = t.caption, color = bk.ink3),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BkChip(bk, t, label, tone)
                    // «السعر لسه» ≠ صفر: الحجز اللي اتكتب من جهاز مساعد سعره مش معروف.
                    if (canMoney && booking.pricePending) BkChip(bk, t, "السعر لسه", BkTone.WARN)
                    // **الصفر مايتكتبش** — زي الصفحة بالحرف (`app.js:3029`: السعر بيتعرض
                    // بس لو أكبر من صفر). حجز المتابعة سعره ٠ أصلاً، وطباعة «٠ ج.م» جنب
                    // اسم مريض دفع كانت بتقول إنه دفع صفر (٢/١). «السعر لسه» شيبس تانية.
                    if (canMoney && !booking.pricePending && booking.price > 0.0) Text(
                        Fmt.money(booking.price),
                        style = TextStyle(fontSize = t.money, fontWeight = FontWeight.Bold, color = bk.ink),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // واتساب على رقم المريض برسالة تذكير بالموعد — نفس قاعدة الصفحة (bookingWaText).
            if (Wa.number(phone).isNotEmpty()) Box(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .skinClickable {
                        val text = "أهلاً " + booking.patientName + "، تذكير بموعدك في " +
                            (state.repo.clinicName() ?: "") + " يوم " + Fmt.date(booking.date) +
                            " الساعة " + Fmt.time(booking.at) +
                            ". لو محتاج تغيّر الموعد كلمنا. شكراً 🙏"
                        Wa.intent(phone, text)?.let { intent ->
                            runCatching {
                                ctx.startActivity(
                                    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                    }
                    .padding(4.dp)
            ) {
                LineIcon(R.drawable.ic_chat, 18, bk.accent2, "واتساب")
            }
        }
    }
}

// ============================================================
// ٣) الشاشة
// ============================================================

/**
 * «الحجوزات» بشكل الثيم.
 *
 * نفس `state` الشاشة الحالية ونفس إجراءاتها — الشكل بس هو اللي بيتغيّر. النداء بيبقى
 * `ThemedBookingsScreen(state)` من `App.kt` عند الليدر، والافتراضي `LocalSkin.current`
 * فمفيش تمرير مطلوب.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemedBookingsScreen(state: AppState, skin: Skin = LocalSkin.current) {
    val p = LocalPalette.current
    val dark = p.bg.luminance() < 0.35f
    val bk = remember(skin, p, dark) { Bk(skin, p, dark) }
    val fontScale = LocalDensity.current.fontScale
    val t = remember(fontScale) { BkType(fontScale) }

    // نفس مصدر «النهاردة» بتاع الشاشة الحالية: الشاشة اللي واقفة على النهاردة بتتحرك
    // لوحدها بعد نص الليل، واللي الدكتور اختارلها يوم تبقى عليه.
    val shown = rememberShownDay()
    val day = shown.day
    val today = shown.today
    val setDay: (LocalDate) -> Unit = shown.pick

    var query by rememberSaveable { mutableStateOf("") }
    var refresh by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }

    // الفورم لازم يفضل مفتوح مع الدوران، وكل فتحة تبدأ بحقول نضيفة (`key(formSession)`).
    var formOpen by rememberSaveable { mutableStateOf(false) }
    var formSession by rememberSaveable { mutableStateOf(0) }
    var editing by remember { mutableStateOf<Booking?>(null) }
    var actionsFor by remember { mutableStateOf<Booking?>(null) }
    var cancelFor by remember { mutableStateOf<Booking?>(null) }
    var deleteFor by remember { mutableStateOf<Booking?>(null) }
    var checkoutFor by remember { mutableStateOf<Booking?>(null) }
    /** حجز بندفع عليه **بعد** ما اتخلص: الدفعة تتعلّق بنفس زيارة الحجز. */
    var payFor by remember { mutableStateOf<Booking?>(null) }

    // «حجز جديد» من الرئيسية: المطلوب الفورم نفسه، مش القايمة.
    LaunchedEffect(state.newBooking) {
        if (state.consumeNewBooking()) {
            editing = null
            formSession++
            formOpen = true
        }
    }

    val canBook = state.identity.can("book")
    val canCheckin = state.identity.can("checkin")
    val canMoney = state.identity.can("accounts")
    val canDelete = state.identity.can("delete")

    // المرآة مش observable: أي كتابة بتزوّد `state.revision`، والشاشة بتتقرا بيها.
    val rev = state.revision
    val dayList = remember(rev, refresh, day) {
        state.repo.bookingsOn(day).sortedBy { it.at }
    }
    val searching = query.trim().isNotEmpty()
    // البحث في كل الأيام زي الصفحة، مش في اليوم المعروض بس — بنفس مطابقة البحث
    // (`patientMatches`: الهمزة والتاء المربوطة و«ال» والأرقام العربية).
    val found = remember(rev, refresh, query) {
        val q = query.trim()
        if (q.isEmpty()) emptyList()
        else state.repo.bookings()
            .filter { b ->
                val patient = state.repo.patient(b.patientId)
                com.drbadr.myclinic.core.patientMatches(
                    q,
                    b.patientName.ifBlank { patient?.name ?: "" },
                    patient?.phone ?: ""
                )
            }
            .sortedWith(compareByDescending<Booking> { it.date }.thenBy { it.at })
    }

    val booked = dayList.count { it.status == BookingStatus.BOOKED }
    val waiting = dayList.count { BookingStatus.waiting(it.status) }
    val done = dayList.count { it.status == BookingStatus.DONE }
    val noShow = dayList.count {
        it.status == BookingStatus.CANCELLED && it.cancelKind == BookingStatus.NO_SHOW
    }
    val cancelled = dayList.count {
        it.status == BookingStatus.CANCELLED && it.cancelKind != BookingStatus.NO_SHOW
    }

    fun afterWrite(text: String) {
        state.bumpRevision()
        refresh++
        message = text
    }

    /**
     * الصف اللي على الشاشة ممكن يكون **اتشال من الصفحة** والمستمع لسه ماجاش (أو النت
     * واقع). الضغطة عليه ممنوع تكتب أي حاجة — الدكتور لازم يعرف إن الحجز اتشال.
     */
    fun goneFromCloud(id: String): Boolean {
        if (state.repo.bookings().any { it.id == id }) return false
        afterWrite("الحجز ده اتشال من الصفحة — اتشال من عندك")
        return true
    }

    // **الخلفية مش بتاعتي**: الشل بيرسم `GlassBackdrop`، فالشاشة شفافة.
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberKeptScroll("themed:bookings:1"))
                .screenBottomInset()
                .padding(
                    start = bk.bodySide,
                    end = bk.bodySide,
                    top = bk.bodyTop,
                    bottom = bk.bodyBottom
                )
        ) {
            // ---- العنوان + «+ حجز جديد» (`.screen-head`)
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "الحجوزات",
                        style = TextStyle(
                            fontSize = t.screenTitle,
                            fontWeight = FontWeight.Bold,
                            color = bk.ink
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (searching)
                            Ar.count(
                                found.size, "مفيش نتايج", "نتيجة واحدة", "نتيجتين",
                                "نتايج", "نتيجة"
                            ) + " في كل الأيام"
                        else Fmt.dayAndDate(day, today) + " · " + Ar.count(
                            dayList.size, "مفيش حجوزات", "حجز واحد", "حجزين", "حجوزات", "حجز"
                        ),
                        modifier = Modifier
                            .skinClickable { setDay(today) }
                            .testTag("bookings_today"),
                        style = TextStyle(fontSize = t.screenSub, color = bk.ink3),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BkBtn(bk, t, "+ حجز جديد", tag = "bookings_new") {
                    if (!canBook) {
                        state.refusal = refuse(
                            Guards.PERMISSION,
                            "مش ضمن صلاحياتك — الحجز صلاحية المدير. الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                            "تمام",
                            state.diag
                        )
                    } else if (!formOpen) {
                        // الفورم مفتوح خلاص: دوسة تانية مش فتحة جديدة.
                        editing = null
                        formSession++
                        formOpen = true
                    }
                }
            }

            Spacer(Modifier.height(bk.bodyGap))

            // ---- شريط الأسبوع (`.days`)
            BkWeekStrip(bk, t, day, setDay)

            // **زرار «النهاردة» ظاهر** (الدكتور ٢/١: «خليه الزرار»). الرجوع للنهاردة
            // مايبقاش معتمد على الدوس على سطر التاريخ — نص من غير حد ولا خلفية مش
            // باين إنه بيتدوس. الزرار بألوان الثيم زي باقي أزرار الشاشة (`BkGhost`)،
            // والدوس على السطر سايبه كطريقة تانية مش الطريقة الوحيدة.
            Spacer(Modifier.height(8.dp))
            val today = LocalDate.now()
            // **السابق / النهاردة / التالي** — زي الشاشة الأساسية. شريط الأسبوع
            // بيتنقّل أسبوع، والدول بيتنقلوا يوم: حد شالهم قبل كده من غير طلب،
            // والقاعدة إن مفيش حاجة تتشال من غير طلب.
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BkGhost(bk, t, "السابق", tag = "bookings_prev") { setDay(day.minusDays(1)) }
                BkGhost(bk, t, "النهاردة", tag = "bookings_today_btn") { setDay(today) }
                BkGhost(bk, t, "التالي", tag = "bookings_next") { setDay(day.plusDays(1)) }
            }

            Spacer(Modifier.height(8.dp))

            // ---- البحث في كل الأيام (`.search`)
            BkSearch(bk, t, query) { query = it }

            // ---- عدّادات الحالة، أو نتيجة البحث
            Spacer(Modifier.height(8.dp))
            if (searching) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BkChip(
                        bk, t,
                        "نتايج البحث في كل الأيام (" + found.size + ")",
                        BkTone.ACCENT
                    )
                    BkGhost(bk, t, "مسح البحث", tag = "bookings_clear") { query = "" }
                }
            } else {
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BkChip(bk, t, "$booked محجوز", BkTone.ACCENT)
                    BkChip(bk, t, "$waiting في الانتظار", BkTone.WARN)
                    BkChip(bk, t, "$done خلص", BkTone.GOOD)
                    if (noShow > 0) BkChip(bk, t, "$noShow لم يحضر", BkTone.BAD)
                    if (cancelled > 0) BkChip(bk, t, "$cancelled ملغي", BkTone.BAD)
                }
            }

            Spacer(Modifier.height(bk.bodyGap))

            // ---- القايمة
            val rows = if (searching) found else dayList
            if (rows.isEmpty()) {
                BkEmpty(
                    bk, t,
                    if (searching) "مفيش حجز بالاسم أو الرقم ده." else "مفيش حجوزات في اليوم ده"
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { b ->
                        BkBookingRow(
                            bk = bk,
                            t = t,
                            state = state,
                            booking = b,
                            showDate = searching,
                            canMoney = canMoney,
                            onTap = { actionsFor = b }
                        )
                    }
                }
            }
        }

        // الرسالة فوق المحتوى مش جواه: لو دخلت أول العمود، أي حفظ بيدز الليستة لتحت
        // والسطر اللي الدكتور لسه لامسه يختفي.
        if (message != null) {
            BkCard(
                bk,
                modifier = Modifier.align(Alignment.TopCenter).padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        message ?: "",
                        Modifier.weight(1f),
                        style = TextStyle(fontSize = t.rowTitle, color = bk.ink)
                    )
                    TextButton(onClick = { message = null }) {
                        Text("تمام", style = TextStyle(fontSize = t.label, color = bk.accent))
                    }
                }
            }
        }
    }

    // ============================================================
    // ٤) الحوارات — نفس حوارات الشاشة الحالية (وظيفة، مش شكل)
    // ============================================================

    if (formOpen) {
        // مفتاح الفتحة: فورم جديد = حالة جديدة. من غيره الحقول بترجع نص المحاولة اللي قبلها.
        key(formSession) {
            BookingFormDialog(
                state = state,
                day = day,
                editing = editing,
                onClose = { formOpen = false; editing = null },
                onSaved = { text ->
                    formOpen = false
                    editing = null
                    afterWrite(text)
                }
            )
        }
    }

    actionsFor?.let { b ->
        BookingActionSheet(
            state = state,
            booking = b,
            canCheckin = canCheckin,
            canDelete = canDelete,
            onClose = { actionsFor = null },
            onMove = { status, text ->
                actionsFor = null
                if (!goneFromCloud(b.id)) {
                    val receipt = state.repo.setBookingStatus(b.id, status)
                    afterWrite(
                        if (receipt.state == WriteState.FAILED) "الحجز ماتحركش — جرّب تاني" else text
                    )
                }
            },
            onCheckout = { actionsFor = null; checkoutFor = b },
            // دفعة تانية على نفس الحجز: بتتسجل على **نفس** الزيارة (`visitIdOf`).
            onPayment = { actionsFor = null; payFor = b },
            onEdit = { actionsFor = null; editing = b; formSession++; formOpen = true },
            onCancel = { actionsFor = null; cancelFor = b },
            onDelete = { actionsFor = null; deleteFor = b }
        )
    }

    cancelFor?.let { b ->
        CancelBookingDialog(
            booking = b,
            onClose = { cancelFor = null },
            onConfirm = { kind, text ->
                cancelFor = null
                if (!goneFromCloud(b.id)) {
                    val receipt = state.repo.setBookingStatus(b.id, BookingStatus.CANCELLED, kind)
                    afterWrite(if (receipt.state == WriteState.FAILED) "الإلغاء ماتسجلش — جرّب تاني" else text)
                }
            }
        )
    }

    deleteFor?.let { b ->
        DeleteBookingDialog(
            state = state,
            booking = b,
            onClose = { deleteFor = null },
            onDeleted = { text -> deleteFor = null; afterWrite(text) }
        )
    }

    checkoutFor?.let { b ->
        CheckoutDialog(
            state = state,
            booking = b,
            onClose = { checkoutFor = null },
            onDone = { text -> checkoutFor = null; afterWrite(text) }
        )
    }

    payFor?.let { b ->
        val patient = state.repo.patient(b.patientId)
        if (patient == null) {
            payFor = null
        } else {
            AddPaymentDialog(
                repo = state.repo,
                patient = patient,
                recordedBy = (state.identity as? IdentityState.Ready)?.email ?: "—",
                onDone = { text -> payFor = null; afterWrite(text) },
                onClose = { payFor = null },
                allowed = state.identity.can("accounts"),
                visitId = visitIdOf(b.id)
            )
        }
    }

    state.refusal?.let { r ->
        GlassAlertDialog(
            onDismissRequest = { state.refusal = null },
            title = { Text("محتاج حاجة كمان") },
            text = { Text(r.cause, style = TextStyle(fontSize = t.rowTitle)) },
            confirmButton = {
                Button(onClick = { state.refusal = null }) { Text(r.fixLabel) }
            }
        )
    }
}

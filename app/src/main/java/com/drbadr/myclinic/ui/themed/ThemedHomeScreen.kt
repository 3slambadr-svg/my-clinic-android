package com.drbadr.myclinic.ui.themed

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.NotifyAsk
import com.drbadr.myclinic.core.Wa
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.followUpAfterAttend
import com.drbadr.myclinic.core.followUpAfterMiss
import com.drbadr.myclinic.core.followupMissAllowed
import com.drbadr.myclinic.core.newId
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.Avatar
import com.drbadr.myclinic.ui.FOLLOW_UP_CANCEL_QUESTION
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.LineIcon
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.attendFollowUp
import com.drbadr.myclinic.ui.bookingDeleteLines
import com.drbadr.myclinic.ui.bookings.CheckoutDialog
import com.drbadr.myclinic.ui.cancelFollowUpNow
import com.drbadr.myclinic.ui.deleteBookingConfirmed
import com.drbadr.myclinic.ui.displayName
import com.drbadr.myclinic.ui.followUpUndoable
import com.drbadr.myclinic.ui.missFollowUp
import com.drbadr.myclinic.ui.moveBooking
import com.drbadr.myclinic.ui.openClinicWhatsApp
import com.drbadr.myclinic.ui.patients.NewPatientDialog
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.rememberToday
import com.drbadr.myclinic.ui.rescheduleFollowUp
import com.drbadr.myclinic.ui.restoreFollowUpToday
import com.drbadr.myclinic.ui.reminderText
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.SkinShadow
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.mixToward
import com.drbadr.myclinic.ui.skins.skinClickable
import java.time.Instant
import java.time.LocalDate

/**
 * الشاشة الرئيسية المثيمة — نسخة واحدة ترسم ستة ثيمات.
 *
 * **الوظيفة زي ما هي بالحرف، والشكل من النموذج.** كل رقم هنا مأخوذ من
 * `clinic-themes-prototype.html` (CSS النموذج نفسه) أو من `theme-design-spec.md`،
 * ومكتوب جنبه من فين. الألوان كلها من `Skin`/`Palette` — مفيش `Color(0x…)` في
 * الملف (بوابة S21).
 *
 * **أرقام اتقاست من الـCSS مباشرة** (مش من دماغي): `.hero` 84/min، حشو 16،
 * عنوان 18/700، تاريخ 11.5 · `.hero-btn` حشو 10/15، 12.5/700 · `.stats` فرق 10 ·
 * `.stat` حشو 11/12، فرق 2، تسمية 10.5، رقم 19/700 تباعد −0.2 ·
 * `.shortcuts` فرق 8 · `.shortcut` حشو 11/4/9، أيقونة 38، نص 10.5 ·
 * `.card` حشو 13، عنوان 13.5/700، فراغ 9 · `.queue-row` فرق 9، حشو 9/0،
 * دائرة 26 (11/700)، اسم 12.5/700، سطر 10.5 · `.chip` حشو 4/8، 10/700 ·
 * `.person` حشو 10/12، فرق 10، أفاتار 36 · `.btn` حشو 10/14، 12.5/700 ·
 * `.btn-mini` حشو 6/10، 11/700.
 *
 * **الحواف مش هنا:** كلها من `SkinShapes` (`card`/`button`/`chip`)، والسكينات
 * بتتولّد من المواصفة — فمفيش جدول أرقام تاني في الملف ده.
 *
 * **اللي مش في النموذج واتاخد من الشاشة الحالية (مش تخمين):**
 * - ارتفاع زرار الفعل 44dp: النموذج بيقول الشيبس 22، والشيبس مش زرار؛ التطبيق
 *   الحالي بيفرض 48 كأقل مساحة لمس، و44 وسط بيحافظ على الشكل والمساحة.
 * - وقت الحجز في صف الطابور (12/700) — النموذج مالوش وقت في الصف، والتطبيق عنده.
 * - نص «مفيش حجوزات النهاردة لسه.» وحالات الفراغ: نفس كلام الشاشة الحالية.
 *
 * **اللي اتنقل بترجمة مقصودة:**
 * - الخطوط بالـdp (`dp / fontScale`): مقاس خط النظام مابيكسرش الكروت (المواصفة §0/§7.10).
 * - `backdrop-filter` مالهاش مقابل على أندرويد 11: الشفافية + الحد + الظل الثابت
 *   هي البديل اللي المواصفة §7.1 بتقوله.
 * - `surface-3` مش موجودة في `Palette`: شيبس «خلص» بياخد `surface2`.
 * - حركة دخول الشاشة مش هنا: الشل هو اللي بيعملها، وSPEC 2.7 بيمنع ألفا < 0.35
 *   (النموذج بيقول 0→1).
 */

// ============================================================
// ١) التوكنز
// ============================================================

/**
 * جسم الشاشة من الثيم (`SkinShapes.bodyTop/bodySide/bodyBottom/bodyGap`):
 * 12/14/20 وفرق 12، و«هادي» 16/16/22 وفرق 16 — الأرقام في السكين مش هنا.
 */
private class ThBody(val top: Dp, val side: Dp, val bottom: Dp, val gap: Dp)

private fun bodyOf(skin: Skin): ThBody = ThBody(
    top = skin.shapes.bodyTop,
    side = skin.shapes.bodySide,
    bottom = skin.shapes.bodyBottom,
    gap = skin.shapes.bodyGap
)

/**
 * مقاسات الخط — **dp مش sp** (قاعدة العقد + §7.10). الرقم بيتقسم على `fontScale`
 * عشان تكبير خط النظام مايكبّرش الكروت. الأرقام من CSS النموذج نفسه.
 */
private class ThType(private val fontScale: Float) {
    private fun s(dp: Float): TextUnit = (dp / fontScale).sp
    val heroTitle = s(18f)
    val heroDate = s(11.5f)
    val cardTitle = s(13.5f)
    val rowTitle = s(12.5f)
    val personName = s(13f)
    val rowTime = s(12f)
    val label = s(10.5f)
    val hint = s(10.5f)
    val caption = s(10.5f)
    val chip = s(10f)
    val button = s(12.5f)
    val mini = s(11f)
    val link = s(11f)
    val statValue = s(19f)
    val bigMoney = s(21f)
    val num = s(11f)
    val statTracking = (-0.2f / fontScale).sp
}

/** دور اللون في الشاشة — كل دور بياخد تعبئته وحده من الثيم. */
private enum class Tone { NEUTRAL, GOOD, BAD, WARN, ACCENT }

/**
 * الثيم المحلول. كل لون في الشاشة بيخرج من هنا، فمفيش لون ثابت في المكوّنات.
 *
 * خريطة رموز المواصفة على البالِت:
 * page/bg ← `p.bg` · surface ← `p.surface` · surface-2 ← `p.surface2` ·
 * ink ← `p.text` · ink-2 ← `p.muted` · ink-3 ← `p.muted` بشفافية · line ← حد
 * الشعر في `SkinShapes` وإلا `p.line` · accent ← `p.primary` · accent-2 ←
 * `p.primaryDark` · good ← `p.ok` · bad ← `p.danger` · hero ← `Skin.hero`.
 */
private class Th(val skin: Skin, val p: Palette, val dark: Boolean) {
    /**
     * الحواف كلها من `SkinShapes` — مفيش جدول أرقام هنا.
     *
     * `button` اتضافت في `SkinShapes` (main 85a0a54fe) — الزر بياخدها، والشيبس
     * بياخد `chip`، لأن النموذج بيفرّق بينهم (الزجاجي: زر 18 وشيبس 14).
     */
    val cardRadius: Dp = skin.shapes.card
    val chipRadius: Dp = skin.shapes.chip
    val btnRadius: Dp = skin.shapes.button
    /** الهيرو = حافة الكارت في كل الثيمات (§3). */
    val heroRadius: Dp = skin.shapes.card
    val body = bodyOf(skin)
    val ink = p.text
    val ink2 = p.muted
    val ink3 = p.muted.copy(alpha = 0.72f)
    val line: Color = (if (dark) skin.shapes.hairlineDark ?: skin.shapes.hairline
    else skin.shapes.hairline) ?: p.line
    val accent = p.primary
    val accent2 = p.primaryDark
    val hero = if (dark) (skin.heroDark ?: skin.hero) else skin.hero
    /**
     * تعبئة الكارت من الثيم: السطح، ولو الثيم بيدموج أكسنت في السطح
     * (`Skin.cardFillMixAccent` — نيون ٨٪) بيتدموج هنا، والشفافية من
     * `Skin.cardFillAlpha` مضروبة في شفافية السطح الأصلية (مش مستبدلة بيها).
     */
    val cardFill: Color = mixToward(p.surface, p.accent, skin.cardFillMixAccent)
        .copy(alpha = p.surface.alpha * skin.cardFillAlpha)

    /** حد الكارت من الثيم: `SkinShapes.borderWidth` ولون حد الشعر (وإلا `p.line`). */
    val cardBorderWidth: Dp = skin.shapes.borderWidth
    val cardBorderColor: Color = line

    /**
     * ظل الكارت من الثيم نفسه (`Skin.cardShadow`)، مش جدول هنا.
     * `null` (هادي) = مفيش ظل · `cardStyle == HARD` (جريء) = ظل صلب بإزاحة.
     */
    val cardShadow: SkinShadow? = if (dark) skin.cardShadowDark ?: skin.cardShadow else skin.cardShadow
    val hardShadow: Boolean = skin.cardStyle == CardStyle.HARD


    fun role(tone: Tone): Color = when (tone) {
        Tone.NEUTRAL -> p.text
        Tone.GOOD -> p.ok
        Tone.BAD -> p.danger
        Tone.WARN -> p.warn
        Tone.ACCENT -> p.primary
    }

    /** تعبئة إحصائية: النموذج «سطح + دور 14%»، وجريء سطح صريح. */
    /**
     * تعبئة الإحصائية: النموذج «سطح + دور 14%».
     *
     * استثناء «جريء» (`cardStyle == HARD`): كروته سطح أبيض صريح بحد ملوّن
     * (`.t-brutal .stat.is-good { background: var(--surface) }`)، مش تعبئة ملوّنة.
     */
    fun statFill(tone: Tone): Color =
        if (skin.cardStyle == CardStyle.HARD || tone == Tone.NEUTRAL) p.surface
        else lerp(p.surface, role(tone), 0.14f)

    fun statLine(tone: Tone): Color =
        if (skin.cardStyle == CardStyle.HARD) role(tone)
        else if (tone == Tone.NEUTRAL) line
        else role(tone).copy(alpha = 0.45f)

    fun statInk(tone: Tone): Color =
        if (tone == Tone.NEUTRAL) ink else lerp(role(tone), ink, 0.22f)

    /** الشيبس: تعبئة 14–16%، حد 32–35%، ونص الدور ممزوج بالحبر (`.chip-*`). */
    fun chipFill(tone: Tone): Color =
        if (tone == Tone.NEUTRAL) p.surface2 else lerp(p.surface, role(tone), 0.15f)

    fun chipLine(tone: Tone): Color =
        if (tone == Tone.NEUTRAL) line.copy(alpha = 0.6f) else role(tone).copy(alpha = 0.34f)

    fun chipInk(tone: Tone): Color =
        if (tone == Tone.NEUTRAL) ink2 else lerp(role(tone), ink, 0.15f)

    /** سُمك حد الشيبس من الثيم كمان (`SkinShapes.borderWidth`). */
    val chipBorderWidth: Dp = skin.shapes.borderWidth
}

// ============================================================
// ٢) المكوّنات
// ============================================================

/**
 * ظل مموّه **جاهز** على bitmap، مخزّن بالمقاس واللون.
 *
 * ليه مش `BlurMaskFilter` على canvas الكومبوز: الفلتر ده مش مدعوم في الرسم المسرّع،
 * فكان هيترسم مستطيل صلب بلون الظل حوالين الكارت بدل تمويه. الرسم على bitmap
 * بـ`android.graphics.Canvas` (software) مدعوم دايمًا، وبيتعمل مرة واحدة لكل مقاس.
 */
private object CardShadow {
    /**
     * نص المقاس. التمويه ناعم فالتكبير عند اللصق مابيبانش، والذاكرة بتنزل ٤ أضعاف
     * (قرار الوالد ١/١ بعد ما قاس التكلفة).
     */
    private const val SCALE = 0.5f

    // **الصور بقت تتقفل فعليًا** (١/١، عطل «المدفوعات»): `cache.clear()` كان بيرمي
    // المرجع بس، والـBitmap ذاكرته **أصلية** مش محسوبة في heap الـJVM — فشارت
    // ٢٤ صورة × كل مقاس كارت على ٩ شاشات = ضغط ذاكرة بيوقف الـmain thread.
    //
    // السقف نزل ٢٤ → ٦، والمفتاح بقى مقرّب لـ٤px فالمقاسات المتقاربة تتشارك صورة.
    // وبنحتفظ بالـBitmap الأصلي جنب الـImageBitmap عشان نقدر نعمل `recycle`.
    private val cache = LinkedHashMap<String, Pair<android.graphics.Bitmap, androidx.compose.ui.graphics.ImageBitmap>>()

    /** هامش اللقطة حول الكارت: التمويه + الامتداد السالب + الإزاحة (على المحورين). */
    fun pad(blur: Float, spread: Float, dx: Float, dy: Float): Int =
        (blur * 2f + kotlin.math.abs(spread) + kotlin.math.abs(dx) + kotlin.math.abs(dy))
            .toInt().coerceAtLeast(1)

    fun of(
        w: Int, h: Int, radius: Float, blur: Float, spread: Float,
        dx: Float, dy: Float, color: Int
    ): androidx.compose.ui.graphics.ImageBitmap {
        // **٤px تقريب في المفتاح**: الكروت بتختلف بكسلات، وكل فرق بكسل كان بيولّد
        // صورة ظل جديدة. التقريب بيرجّع المتقارب لنفس الصورة.
        fun r(v: Int) = (v / 4) * 4
        val key = "${r(w)}|${r(h)}|${r(radius.toInt())}|${blur.toInt()}|${r(spread.toInt())}|" +
            "${dx.toInt()}|${dy.toInt()}|$color"
        cache[key]?.let { return it.second }
        val pad = pad(blur, spread, dx, dy)
        val bw = ((w + pad * 2) * SCALE).toInt().coerceAtLeast(1)
        val bh = ((h + pad * 2) * SCALE).toInt().coerceAtLeast(1)
        val bmp = android.graphics.Bitmap.createBitmap(
            bw, bh, android.graphics.Bitmap.Config.ARGB_8888
        )
        val canvas = android.graphics.Canvas(bmp)
        val paint = android.graphics.Paint().apply {
            this.color = color
            isAntiAlias = true
            maskFilter = android.graphics.BlurMaskFilter(
                (blur * SCALE).coerceAtLeast(0.1f), android.graphics.BlurMaskFilter.Blur.NORMAL
            )
        }
        // `spread` بيوسّع المستطيل (سالب بيضيّقه)، والإزاحات بتزحلقه — زي CSS.
        val l = (pad - spread + dx) * SCALE
        val t = (pad - spread + dy) * SCALE
        val r = (pad + w + spread + dx) * SCALE
        val b = (pad + h + spread + dy) * SCALE
        canvas.drawRoundRect(l, t, r, b, radius * SCALE, radius * SCALE, paint)
        val img = bmp.asImageBitmap()
        // **السقف ٦**، والقديم بيتشال من الكاش بس (من غير `recycle` هنا: ممكن يكون
        // لسه بيتـرسم على كارت في نفس الفريم، والـrecycle وقتها بترمي استثناء).
        // الـrecycle الحقيقي في `releaseAll` لما الشاشة تسيب.
        while (cache.size >= 6) {
            val first = cache.keys.firstOrNull() ?: break
            cache.remove(first)
        }
        cache[key] = bmp to img
        return img
    }

    /**
     * بينادى لما الشاشة تسيب. هنا مفيش رسم شغّال، فالـ`recycle` آمنة.
     * من غيرها الصور بتفضل محجوزة لحد ما الـGC يقرر — والضغط بيوصل قبل القرار.
     */
    fun releaseAll() {
        for ((_, pair) in cache) runCatching { pair.first.recycle() }
        cache.clear()
    }
}

/**
 * بيتنادى لما التطبيق يروح للخلفية — الشاشات مش على الشاشة، فمفيش رسم شغّال
 * بـ`recycle` (اللي كانت هتقع لو حد لسه بيرسم).
 */
internal fun releaseCardShadowCache() = CardShadow.releaseAll()

/** ظل الكارت: جريء مستطيل صلب بإزاحة (`.card-shadow: 5px 5px 0`)، وهادي بلا ظل. */
private fun Modifier.thCardShadow(th: Th, shape: Shape): Modifier {
    val sh = th.cardShadow ?: return this
    // **الأرقام من النموذج:** `x y blur spread color` — النموذج بيستخدم نفس الرقم للـx
    // والـy في معظم الثيمات، بس الجريء `5px 5px` فالتوكن بيحمل المحورين.
    return drawBehind {
        val w = size.width.toInt()
        val h = size.height.toInt()
        if (w <= 0 || h <= 0) return@drawBehind
        val r = th.cardRadius.toPx()
        val blur = sh.blur.dp.toPx()
        val spread = sh.spread.dp.toPx()
        val dx = sh.offsetX.dp.toPx()
        val dy = sh.offsetY.dp.toPx()
        val pad = CardShadow.pad(blur, spread, dx, dy)
        val img = CardShadow.of(w, h, r, blur, spread, dx, dy, sh.color.toArgb())
        val over = sh.over?.let { o ->
            val ob = o.blur.dp.toPx(); val os = o.spread.dp.toPx()
            val ox = o.offsetX.dp.toPx(); val oy = o.offsetY.dp.toPx()
            CardShadow.of(w, h, r, ob, os, ox, oy, o.color.toArgb()) to
                CardShadow.pad(ob, os, ox, oy)
        }
        drawIntoCanvas { canvas ->
            val outline = androidx.compose.ui.graphics.Path().apply {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        0f, 0f, size.width, size.height, r, r
                    )
                )
            }
            canvas.save()
            // الظل مابيرسمش تحت الكارت نفسه (CSS كده): الفرق بيقصّ الداخل.
            canvas.clipPath(outline, androidx.compose.ui.graphics.ClipOp.Difference)
            val full = androidx.compose.ui.unit.IntSize(w + pad * 2, h + pad * 2)
            drawImage(
                img,
                dstOffset = androidx.compose.ui.unit.IntOffset(-pad, -pad),
                dstSize = full
            )
            if (over != null) {
                val (oimg, opad) = over
                drawImage(
                    oimg,
                    dstOffset = androidx.compose.ui.unit.IntOffset(-opad, -opad),
                    dstSize = androidx.compose.ui.unit.IntSize(w + opad * 2, h + opad * 2)
                )
            }
            canvas.restore()
            // طبقة الحد `0 0 0 1px` (ذهبي غامق ونيون).
            val ring = sh.ring
            if (ring != null) {
                drawPath(
                    outline,
                    color = ring,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx())
                )
            }
        }
    }
}

/**
 * خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`).
 *
 * النموذج بيرسم `inset 0 1px 0` — **خط ثابت، مش لمعة بتتحرك** (قرار ١/١): الزجاجي
 * أبيض ٢٥٪، والذهبي ٦٪، والباقي `null` = مفيش خط.
 */
private fun Modifier.thSheen(th: Th): Modifier {
    val ink = th.skin.glass.cardTopLine ?: return this
    return drawBehind {
        drawRect(
            color = ink,
            topLeft = Offset.Zero,
            size = Size(size.width, 1.dp.toPx())
        )
    }
}

/** كارت: حشو الثيم (`SkinShapes.cardPadding` = 13)، حافة `--r-card`، حد وظل الثيم (`.card`). */
@Composable
private fun ThCard(
    th: Th,
    modifier: Modifier = Modifier,
    fill: Color = th.cardFill,
    borderColor: Color = th.cardBorderColor,
    borderWidth: Dp = th.cardBorderWidth,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(th.cardRadius)
    Box(
        modifier.fillMaxWidth()
            .thCardShadow(th, shape)
            .clip(shape)
            .background(fill)
            .thSheen(th)
            .border(borderWidth, borderColor, shape)
    ) {
        Column(Modifier.padding(th.skin.shapes.cardPadding), content = content)
    }
}

/** شيبس حالة: حشو 4/8، 10/700 (`.chip`). */
@Composable
private fun ThChip(th: Th, t: ThType, text: String, tone: Tone) {
    val shape = RoundedCornerShape(th.chipRadius)
    Box(
        Modifier
            .clip(shape)
            .background(th.chipFill(tone))
            .border(th.chipBorderWidth, th.chipLine(tone), shape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text,
            style = TextStyle(
                fontSize = t.chip,
                fontWeight = FontWeight.Bold,
                color = th.chipInk(tone)
            ),
            maxLines = 1
        )
    }
}

/**
 * زرار فعل مصغّر (`.btn-mini`): حشو 6/10، 11/700، حافة الشيبس.
 *
 * الارتفاع 44dp مش 22: الشيبس في النموذج علامة، وده زرار بيتداس (قاعدة التطبيق
 * الحالي: أقل مساحة لمس 48، و44 وسط بين الشكل والمساحة).
 */
@Composable
private fun ThMini(
    th: Th,
    t: ThType,
    text: String,
    tone: Tone,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(th.chipRadius)
    // **زرار الثيم** (`Skin.button` = `.btn` في النموذج) للدور الأكسنت: تعبئة الأكسنت
    // وحبره وحدّه وظلّه. أدوار الحالة (أخضر «حضر»/أحمر «لم يحضر») بتفضل من البالِت —
    // دي حالة، مش لون الثيم.
    val btn = th.skin.button
    val themeFilled = filled && tone == Tone.ACCENT && btn != null
    val fill = when {
        themeFilled -> btn!!.bg
        filled -> th.role(tone)
        else -> th.chipFill(tone)
    }
    val ink = when {
        themeFilled -> btn!!.ink
        filled -> th.p.onFill
        else -> th.chipInk(tone)
    }
    val edge = when {
        themeFilled -> btn!!.border ?: th.role(tone)
        filled -> th.role(tone)
        else -> th.chipLine(tone)
    }
    Box(
        modifier
            .heightIn(min = 44.dp)
            // ظل الزرار بشكله من الثيم (`skinButtonShadow`): توهج للذهبي/نيون،
            // وإزاحة صلبة لمرح/جريء — اللون لوحده مايوصفش الهندسة.
            .skinButtonShadow(if (themeFilled) btn else null, shape)
            .clip(shape)
            .background(if (enabled) fill else fill.copy(alpha = 0.35f))
            .border(th.chipBorderWidth, if (enabled) edge else edge.copy(alpha = 0.35f), shape)
            .skinClickable(enabled = enabled) { onClick() }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = TextStyle(
                fontSize = t.mini,
                fontWeight = FontWeight.Bold,
                color = if (enabled) ink else ink.copy(alpha = 0.45f)
            ),
            maxLines = 1
        )
    }
}

/** دائرة الرقم في الطابور: 26، أكسنت 18%، 11/700 (`.q-num`). */
@Composable
private fun ThNumCircle(th: Th, t: ThType, text: String) {
    Box(
        Modifier.size(26.dp).clip(RoundedCornerShape(50))
            .background(th.accent.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = TextStyle(fontSize = t.num, fontWeight = FontWeight.Bold, color = th.accent),
            maxLines = 1
        )
    }
}

/** مربع رقم في الرئيسية: تسمية 10.5، رقم 19/700، وشرح اختياري (`.stat`). */
@Composable
private fun ThStat(
    th: Th,
    t: ThType,
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    hint: String?,
    tone: Tone,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(th.cardRadius)
    Box(
        modifier
            .heightIn(min = 85.dp)
            .thCardShadow(th, shape)
            .clip(shape)
            .background(th.statFill(tone))
            .thSheen(th)
            .border(th.cardBorderWidth, th.statLine(tone), shape)
            .skinClickable { onClick() }
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                label,
                style = TextStyle(fontSize = t.label, color = th.ink2),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                value,
                style = TextStyle(
                    fontSize = t.statValue,
                    fontWeight = FontWeight.Bold,
                    color = th.statInk(tone),
                    letterSpacing = t.statTracking
                ),
                maxLines = 1
            )
            if (hint != null) Text(
                hint,
                style = TextStyle(fontSize = t.hint, color = th.ink3),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** زر اختصار: أيقونة 38 في مربع أكسنت 16%، والتسمية تحتها (`.shortcut`). */
@Composable
private fun ThShortcut(
    th: Th,
    t: ThType,
    modifier: Modifier = Modifier,
    icon: Int,
    label: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(th.cardRadius)
    val iconShape = RoundedCornerShape(th.btnRadius + 2.dp)
    Column(
        modifier
            .heightIn(min = 78.dp)
            .thCardShadow(th, shape)
            .clip(shape)
            .background(th.cardFill)
            .thSheen(th)
            .border(th.cardBorderWidth, th.cardBorderColor, shape)
            .skinClickable { onClick() }
            .padding(start = 4.dp, end = 4.dp, top = 11.dp, bottom = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier.size(38.dp).clip(iconShape)
                .background(th.accent.copy(alpha = 0.16f))
                .then(
                    // الذهبي بيرسم حد 35% حوالين مربع الأيقونة (`.t-gold .shortcut-ic`).
                    if (th.skin.shapes.hairline != null)
                        Modifier.border(1.dp, th.accent.copy(alpha = 0.35f), iconShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            LineIcon(icon, 20, th.accent)
        }
        Text(
            label,
            style = TextStyle(fontSize = t.label, color = th.ink2),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** كارت الترحيب: تدرّج الثيم + تحية + تاريخ + زرار «حجز جديد» (`.hero`). */
@Composable
private fun ThHero(th: Th, t: ThType, state: AppState, today: LocalDate) {
    val hero = th.hero
    val shape = RoundedCornerShape(th.heroRadius)
    val btnShape = RoundedCornerShape(th.btnRadius)
    val btnBg = th.skin.heroButton?.bg ?: th.accent2
    val btnInk = th.skin.heroButton?.ink ?: th.p.onFill
    val shadowInk = hero.shadow
    Box(
        Modifier.fillMaxWidth()
            .then(
                if (shadowInk != null) Modifier.shadow(
                    elevation = 14.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = if (th.dark) (hero.shadowDark ?: shadowInk) else shadowInk,
                    spotColor = if (th.dark) (hero.shadowDark ?: shadowInk) else shadowInk
                ) else Modifier
            )
            .clip(shape)
            .drawBehind {
                // زاوية الثيم (`SkinHero.angleDeg`): في CSS الزاوية من فوق وبتلف مع
                // عقارب الساعة، فاتجاه التدرّج = (sin θ, −cos θ). الطول = أطول مسافة
                // على الاتجاه ده جوه الصندوق، عشان التدرّج يغطيه كله (مش 1px).
                val rad = Math.toRadians(hero.angleDeg.toDouble())
                val dx = kotlin.math.sin(rad).toFloat()
                val dy = -kotlin.math.cos(rad).toFloat()
                val span = kotlin.math.abs(size.width * dx) + kotlin.math.abs(size.height * dy)
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawRect(
                    Brush.linearGradient(
                        listOfNotNull(hero.start, hero.mid, hero.end),
                        start = Offset(cx - dx * span / 2f, cy - dy * span / 2f),
                        end = Offset(cx + dx * span / 2f, cy + dy * span / 2f)
                    )
                )
            }
            // حد الهيرو من الثيم (`SkinHero.border`/`borderWidthDp`): ذهبي 1px أبيض
            // 28%، جريء 2px حبر، والباقي بدون.
            .then(
                hero.border?.let { Modifier.border(hero.borderWidthDp.dp, it, shape) }
                    ?: Modifier
            )
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 84.dp).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "أهلاً " + displayName(state),
                    style = TextStyle(
                        fontSize = t.heroTitle,
                        fontWeight = FontWeight.Bold,
                        color = hero.onHero
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    Fmt.date(today),
                    style = TextStyle(fontSize = t.heroDate, color = hero.dateInk),
                    maxLines = 1
                )
            }
            val hb = th.skin.heroButton
            Box(
                Modifier
                    // ظل الزرار من الثيم بشكله (`skinButtonShadow`) قبل القص عشان يبان بره.
                    .skinButtonShadow(hb, btnShape)
                    .clip(btnShape)
                    .background(btnBg)
                    .then(
                        if (hb?.border != null)
                            Modifier.border(1.dp, hb.border, btnShape) else Modifier
                    )
                    .skinClickable { state.openNewBooking() }
                    .padding(horizontal = 15.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LineIcon(R.drawable.ic_bookings, 16, btnInk)
                    Text(
                        "حجز جديد",
                        style = TextStyle(
                            fontSize = t.button,
                            fontWeight = FontWeight.Bold,
                            color = btnInk
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** عنوان كارت + لينك اختياري في الآخر (`.card-head`). */
@Composable
private fun ThCardHead(
    th: Th,
    t: ThType,
    title: String,
    link: String? = null,
    onLink: (() -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = TextStyle(fontSize = t.cardTitle, fontWeight = FontWeight.Bold, color = th.ink)
        )
        if (link != null && onLink != null) Box(
            Modifier.clip(RoundedCornerShape(8.dp)).skinClickable { onLink() }
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            Text(
                link,
                style = TextStyle(fontSize = t.link, fontWeight = FontWeight.Bold, color = th.accent)
            )
        }
    }
}

// ============================================================
// ٣) الشاشة
// ============================================================

/**
 * «الرئيسية» بشكل الثيم.
 *
 * نفس `state` الشاشة الحالية ونفس إجراءاتها — الشكل بس هو اللي بيتغيّر. النداء
 * بيبقى `ThemedHomeScreen(state)` من `Wiring.kt` (الليدر)، والافتراضي
 * `LocalSkin.current` فمفيش تمرير مطلوب.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemedHomeScreen(state: AppState, skin: Skin = LocalSkin.current) {
    val p = LocalPalette.current
    val dark = p.bg.luminance() < 0.35f
    val th = remember(skin, p, dark) { Th(skin, p, dark) }
    val fontScale = LocalDensity.current.fontScale
    val t = remember(fontScale) { ThType(fontScale) }

    // نفس مصدر «النهاردة» اللي شاشة الحجوزات بتستخدمه.
    val today = rememberToday()
    // المرآة مش observable، فالشاشة لازم تقرا `state.revision` (نفس سبب الشاشة الحالية).
    val rev = state.revision
    val bookings = remember(rev, today, state.repo) {
        state.repo.bookingsOn(today).filter { it.status != BookingStatus.CANCELLED }
    }
    val followUps = remember(rev, state.repo) {
        state.repo.followUps().filter { !it.done && !it.cancelled }
    }
    val money = Money(state.repo)
    // **الأرقام من الملخص الواحد** (٢/١): نفس إصلاح الرئيسية القديمة.
    val debts = state.moneySummary?.totalDebt
    // **مرة واحدة لكل تحديث، مش كل رسمة** (١/١): كانت بتلف على كل المرضى وتقرا
    // دفعات كل واحد في **كل recomposition** (مش جوه `remember`) — ودي كانت أغلى
    // حاجة في الرئيسية.
    val paymentsToday = remember(rev, today, state.repo) {
        state.repo.patients()
            .flatMap { state.repo.paymentsOf(it.id) }
            .filter { Fmt.date(it.at) == Fmt.date(today) }
    }
    val income = state.moneySummary?.today?.collected
    val followUpDebt = state.moneySummary?.debtInFollowUp
    val canMoney = state.identity.can("accounts")
    val canSeeMoney = state.identity.canSeeMoney()
    val ctx = LocalContext.current

    var bookingToDelete by remember { mutableStateOf<Booking?>(null) }
    var newPatientOpen by remember { mutableStateOf(false) }
    var cancelFollowUp by remember { mutableStateOf<FollowUp?>(null) }
    var editFollowUp by remember { mutableStateOf<FollowUp?>(null) }
    var checkoutFor by remember { mutableStateOf<Booking?>(null) }

    // **مفيش منطق هنا.** تحريك الحجز وأفعال المتابعة والمسح كلهم في
    // `ui/HomeActions.kt` — نفس الدوال اللي `HomeScreen` بينادي عليها، عشان
    // الإصلاح يوصل للشاشتين مرة واحدة.

    // **الخلفية مش بتاعتي، خالص.** الشل بيرسم `GlassBackdrop` حوالين الشاشة، وهو
    // اللي بيحوّل `Skin.bgGlow` لتدرّج الصفحة، وبيرجع لـ`p.bg` في الثيم اللي مالوش
    // توهج (`26fa4d1`). فالشاشة شفافة: مفيش توهج مرتين، ومفيش لون صفحة بيغطي تدرّج الشل.
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize()
                .verticalScroll(rememberKeptScroll("themed:home:1"))
                .screenBottomInset()
                .padding(
                    start = th.body.side,
                    end = th.body.side,
                    top = th.body.top,
                    bottom = th.body.bottom
                )
        ) {
            // ---- الإشعارات مطفية على الجهاز: نفس كارت الشاشة الحالية، بشكل الثيم.
            val notifOn = androidx.core.app.NotificationManagerCompat.from(ctx)
                .areNotificationsEnabled()
            val askNotif = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) {
                NotifyAsk.markAsked(ctx)
                state.bumpRevision()
            }
            if (!notifOn) {
                ThCard(
                    th,
                    fill = th.statFill(Tone.WARN),
                    borderColor = th.statLine(Tone.WARN)
                ) {
                    Text(
                        "فعّل الإشعارات على الجهاز ده",
                        style = TextStyle(
                            fontSize = t.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = th.ink
                        )
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "من غيرها مش هيوصلك تنبيه بحجز جديد ولا بمتابعة مستحقة.",
                        style = TextStyle(fontSize = t.caption, color = th.ink2)
                    )
                    Spacer(Modifier.height(9.dp))
                    ThMini(th, t, "اسمح بالإشعارات", Tone.ACCENT) {
                        val asked = NotifyAsk.askedBefore(ctx)
                        val rationale = NotifyAsk.canShowRationale(ctx as? android.app.Activity)
                        when {
                            NotifyAsk.openSettingsInsteadOfAsking(
                                android.os.Build.VERSION.SDK_INT, false, asked, rationale
                            ) -> NotifyAsk.openAppNotificationSettings(ctx)
                            android.os.Build.VERSION.SDK_INT >= 33 -> {
                                NotifyAsk.markAsked(ctx)
                                askNotif.launch(NotifyAsk.PERMISSION)
                            }
                            else -> NotifyAsk.openAppNotificationSettings(ctx)
                        }
                    }
                }
                Spacer(Modifier.height(th.body.gap))
            }

            // ---- كارت الترحيب
            ThHero(th, t, state, today)
            Spacer(Modifier.height(th.body.gap))

            // ---- أرقام النهاردة: ٢×٢ بفرق 10 (`.stats`)
            val waiting = bookings.count { BookingStatus.waiting(it.status) }
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThStat(
                    th, t, Modifier.weight(1f).fillMaxHeight(),
                    label = "حجوزات النهاردة",
                    value = bookings.size.toString(),
                    hint = if (bookings.isEmpty()) "مفيش حجز لسه"
                    else Ar.finished(bookings.count { it.status == BookingStatus.DONE }),
                    tone = Tone.NEUTRAL,
                    onClick = { state.open(Route.Bookings) }
                )
                ThStat(
                    th, t, Modifier.weight(1f).fillMaxHeight(),
                    label = "مستنيين الدكتور",
                    value = waiting.toString(),
                    hint = if (waiting == 0) "مفيش حد مستني"
                    else "$waiting في الانتظار · ${bookings.count { it.status == BookingStatus.IN_CHAIR }} في الكرسي",
                    tone = if (waiting > 0) Tone.WARN else Tone.NEUTRAL,
                    onClick = { state.open(Route.Bookings) }
                )
            }
            if (canMoney || canSeeMoney) {
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // «محصّل النهاردة» على أكسنت الثيم مش أخضر الحالة (قرار ١/١).
                    if (canMoney) ThStat(
                        th, t, Modifier.weight(1f).fillMaxHeight(),
                        label = "محصّل النهاردة",
                        value = income?.let { money.text(it) } ?: "…",
                        hint = if (paymentsToday.isEmpty()) "مفيش تحصيل لسه"
                        else Ar.payments(paymentsToday.size),
                        tone = Tone.ACCENT,
                        onClick = { state.open(Route.AccountsToday) }
                    )
                    if (canSeeMoney) ThStat(
                        th, t, Modifier.weight(1f).fillMaxHeight(),
                        label = "إجمالي المديونيات",
                        value = debts?.let { money.text(it) } ?: "…",
                        hint = if ((debts ?: 0L) > 0L) Ar.debtors(state.moneySummary?.rows?.count { it.debt > 0L } ?: 0)
                        else null,
                        tone = if ((debts ?: 0L) > 0L) Tone.BAD else Tone.NEUTRAL,
                        onClick = { state.open(Route.Accounts) }
                    )
                }
            }

            // ---- مديونيات المتابعات: كارت بعرض الشاشة تحت الأربعة (طلبه)
            if (canSeeMoney && (followUpDebt ?: 0L) > 0L) {
                Spacer(Modifier.height(th.body.gap))
                ThCard(
                    th,
                    fill = lerp(p.surface, p.accent, 0.14f),
                    borderColor = p.accent.copy(alpha = 0.34f)
                ) {
                    Text(
                        "إجمالي مديونيات المتابعات",
                        style = TextStyle(
                            fontSize = t.cardTitle,
                            fontWeight = FontWeight.Bold,
                            color = th.ink
                        )
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        followUpDebt?.let { money.text(it) } ?: "…",
                        style = TextStyle(
                            fontSize = t.bigMoney,
                            fontWeight = FontWeight.Bold,
                            color = th.ink
                        )
                    )
                }
            }

            // ---- اختصارات: أربع مربعات مستقلة بفرق 8 (`.shortcuts`)
            Spacer(Modifier.height(th.body.gap))
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThShortcut(
                    th, t, Modifier.weight(1f).fillMaxHeight(),
                    R.drawable.ic_bookings, "حجز جديد"
                ) {
                    state.openNewBooking()
                }
                ThShortcut(
                    th, t, Modifier.weight(1f).fillMaxHeight(),
                    R.drawable.ic_patients, "مريض جديد"
                ) {
                    newPatientOpen = true
                }
                ThShortcut(
                    th, t, Modifier.weight(1f).fillMaxHeight(),
                    R.drawable.ic_rx, "روشتة"
                ) {
                    state.open(Route.Prescriptions)
                }
                ThShortcut(
                    th, t, Modifier.weight(1f).fillMaxHeight(),
                    R.drawable.ic_receipt, "مصروف"
                ) {
                    state.open(Route.Expenses)
                }
            }

            // ---- طابور النهاردة
            Spacer(Modifier.height(th.body.gap))
            ThCard(th) {
                val inQueue = bookings.count { it.status != BookingStatus.DONE }
                ThCardHead(
                    th, t,
                    title = "طابور النهاردة" + if (inQueue > 0) " ($inQueue)" else "",
                    link = "عرض الكل",
                    onLink = { state.open(Route.Bookings) }
                )
                Spacer(Modifier.height(9.dp))
                if (bookings.isEmpty()) {
                    Text(
                        "مفيش حجوزات النهاردة لسه.",
                        style = TextStyle(fontSize = t.personName, color = th.ink2)
                    )
                    Spacer(Modifier.height(9.dp))
                    ThMini(th, t, "ضيف حجز", Tone.ACCENT) { state.openNewBooking() }
                } else {
                    bookings.filter { it.status != BookingStatus.DONE }
                        .sortedBy { it.at }
                        .forEachIndexed { index, b ->
                            if (index > 0) HorizontalDivider(
                                thickness = 1.dp,
                                color = th.line
                            )
                            val st = b.status
                            val sub = buildList {
                                if (b.isFollowUp) add("متابعة")
                                if (b.note.isNotBlank()) add(b.note)
                            }.joinToString(" · ")
                            val tone = when (st) {
                                BookingStatus.BOOKED -> Tone.ACCENT
                                BookingStatus.IN_CHAIR -> Tone.GOOD
                                BookingStatus.ARRIVED -> Tone.GOOD
                                else -> Tone.NEUTRAL
                            }
                            val next = when (st) {
                                BookingStatus.BOOKED -> "وصل" to BookingStatus.ARRIVED
                                BookingStatus.ARRIVED -> "دخل" to BookingStatus.IN_CHAIR
                                BookingStatus.IN_CHAIR -> "خلص" to BookingStatus.DONE
                                else -> null
                            }
                            val phone = state.repo.patient(b.patientId)?.phone ?: ""
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                ThNumCircle(th, t, (index + 1).toString())
                                Column(
                                    Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        b.patientName,
                                        style = TextStyle(
                                            fontSize = t.rowTitle,
                                            fontWeight = FontWeight.Bold,
                                            color = th.ink
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (sub.isNotBlank()) Text(
                                        sub,
                                        style = TextStyle(fontSize = t.caption, color = th.ink3),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    FlowRow(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            Fmt.time(b.at),
                                            style = TextStyle(
                                                fontSize = t.rowTime,
                                                fontWeight = FontWeight.Bold,
                                                color = th.accent2
                                            )
                                        )
                                        ThChip(th, t, BookingStatus.label(st), tone)
                                        if (next != null && state.identity.can("checkin")) ThMini(
                                            th, t, next.first, Tone.ACCENT
                                        ) {
                                            state.moveBooking(ctx, b, next.second)
                                                ?.let { checkoutFor = it }
                                        }
                                        if (Wa.number(phone).isNotEmpty()) Box(
                                            Modifier.clip(RoundedCornerShape(8.dp))
                                                .skinClickable {
                                                    Wa.intent(
                                                        phone,
                                                        "أهلاً " + b.patientName + "، عيادة " +
                                                            (state.repo.clinicName() ?: "") + " 👋"
                                                    )?.let { i ->
                                                        runCatching {
                                                            ctx.startActivity(
                                                                i.addFlags(
                                                                    android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                                .padding(4.dp)
                                        ) {
                                            LineIcon(R.drawable.ic_chat, 18, th.accent2, "واتساب")
                                        }
                                        if (state.identity.can("delete")) Box(
                                            Modifier.clip(RoundedCornerShape(8.dp))
                                                .skinClickable { bookingToDelete = b }
                                                .padding(4.dp)
                                        ) {
                                            LineIcon(R.drawable.ic_trash, 16, p.danger, "مسح")
                                        }
                                    }
                                }
                            }
                        }
                }
            }

            // ---- متابعات قريبة: مجمّعة بالتاريخ (النهاردة، وبعده الفايت، وبعده الجاي)
            Spacer(Modifier.height(th.body.gap))
            ThCard(th) {
                Text(
                    "متابعات قريبة (${followUps.size})",
                    style = TextStyle(
                        fontSize = t.cardTitle,
                        fontWeight = FontWeight.Bold,
                        color = th.ink
                    )
                )
                if (followUps.isEmpty()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "مفيش متابعات مسجلة.",
                        style = TextStyle(fontSize = t.personName, color = th.ink2)
                    )
                } else {
                    val byDate = followUps.groupBy { it.due }
                    val dates = buildList {
                        if (byDate.containsKey(today)) add(today)
                        addAll(byDate.keys.filter { it.isBefore(today) }.sortedDescending())
                        addAll(byDate.keys.filter { it.isAfter(today) }.sorted())
                    }
                    dates.forEach { d ->
                        val items = byDate[d].orEmpty()
                        val head = when {
                            d == today -> "النهاردة"
                            d == today.plusDays(1) -> "بكره"
                            d.isBefore(today) -> "متأخرة"
                            else -> Fmt.weekday(d)
                        }
                        Spacer(Modifier.height(9.dp))
                        Text(
                            "$head (${items.size})",
                            style = TextStyle(
                                fontSize = t.label,
                                fontWeight = FontWeight.Bold,
                                color = th.ink2
                            )
                        )
                        items.forEachIndexed { i, f ->
                            if (i > 0) HorizontalDivider(
                                modifier = Modifier.padding(vertical = 2.dp),
                                thickness = 1.dp,
                                color = th.line
                            )
                            val fuName = f.patientName.ifBlank {
                                state.repo.patient(f.patientId)?.name ?: ""
                            }
                            val canMiss = followupMissAllowed(f.due, today)
                            val dueTone = when {
                                f.due == today -> Tone.ACCENT
                                f.due.isBefore(today) -> Tone.BAD
                                else -> Tone.NEUTRAL
                            }
                            val dueText =
                                if (f.due == today) "النهاردة" else Fmt.dayAndDate(f.due, today)
                            // (نص, فلوس؟) — المبالغ بتتطبع بولد وبلون النص زي الشاشة الحالية.
                            val bits = buildList<Pair<String, Boolean>> {
                                add("الميعاد " + Fmt.date(f.due) to false)
                                f.prevDate?.takeIf { it != f.due }?.let {
                                    add("الميعاد الأصلي " + Fmt.date(it) to false)
                                }
                                if (f.note.isNotBlank()) add(f.note to false)
                                if (canSeeMoney) {
                                    val m = Money(state.repo)
                                    val charged = m.charges(f.patientId) - m.discountTotal(f.patientId)
                                    val paid = m.paid(f.patientId)
                                    val left = m.balance(f.patientId)
                                    if (charged > 0L) add("عليه " + m.text(charged) to true)
                                    if (paid > 0L) add("سدد " + m.text(paid) to true)
                                    if (left > 0L) add("فاضل " + m.text(left) to true)
                                }
                                if (f.due.isBefore(today)) add(Fmt.relativeDay(f.due, today) to false)
                                if (f.everyDays > 0) add(Ar.every(f.everyDays) to false)
                                if (f.missedCount > 0) add("غاب " + Ar.times(f.missedCount) to false)
                                if (f.rollCount > 0) add(
                                    "متحوّل من " + (f.origDate?.let { Fmt.date(it) } ?: "") +
                                        (if (f.rollCount > 1) " · اتأجل " + Ar.times(f.rollCount) else "")
                                        to false
                                )
                            }
                            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Avatar(fuName)
                                    Text(
                                        fuName,
                                        modifier = Modifier.weight(1f, fill = false),
                                        style = TextStyle(
                                            fontSize = t.personName,
                                            fontWeight = FontWeight.Bold,
                                            color = th.ink
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    ThChip(th, t, dueText, dueTone)
                                }
                                if (bits.isNotEmpty()) {
                                    val styled = buildAnnotatedString {
                                        bits.forEachIndexed { bi, bit ->
                                            if (bi > 0) append(" · ")
                                            if (bit.second) withStyle(
                                                SpanStyle(
                                                    color = th.ink,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            ) { append(bit.first) } else append(bit.first)
                                        }
                                    }
                                    Text(
                                        styled,
                                        style = TextStyle(fontSize = t.caption, color = th.ink3)
                                    )
                                }
                                if (!canMiss) Text(
                                    "الغياب بيتسجل يوم الميعاد · " + Fmt.date(f.due),
                                    style = TextStyle(fontSize = t.caption, color = th.ink3)
                                )
                                FlowRow(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // «حضر»: المريض يدخل الطابور والمتابعة بتقفل.
                                    ThMini(th, t, "حضر", Tone.GOOD) {
                                        state.attendFollowUp(f, fuName, today)
                                    }
                                    // «لم يحضر»: الغياب بيتسجل والميعاد بيرجع لليوم اللي بعده.
                                    ThMini(
                                        th, t, "لم يحضر", Tone.BAD,
                                        filled = false,
                                        enabled = canMiss
                                    ) {
                                        state.missFollowUp(ctx, f, today)
                                    }
                                    // «رجّعه النهاردة»: نفس شرط الشاشة الحالية (`followUpUndoable`).
                                    if (followUpUndoable(f, today)) ThMini(
                                        th, t, "رجّعه النهاردة", Tone.ACCENT, filled = false
                                    ) {
                                        state.restoreFollowUpToday(f, today)
                                    }
                                    ThMini(
                                        th, t, "إلغاء المتابعة", Tone.NEUTRAL, filled = false
                                    ) { cancelFollowUp = f }
                                    ThMini(th, t, "فتح", Tone.ACCENT, filled = false) {
                                        state.open(Route.PatientFile(f.patientId))
                                    }
                                    ThMini(
                                        th, t, "تعديل الميعاد", Tone.NEUTRAL, filled = false
                                    ) { editFollowUp = f }
                                }
                            }
                        }
                    }
                }
            }

            // ---- مديونيات متأخرة
            val overdueLimit = money.overdueThreshold()
            val overdueRows = if (canSeeMoney) {
                (state.moneySummary?.rows ?: emptyList())
                    .filter { it.debt > 0L && it.overdueDays >= overdueLimit }
                    .sortedByDescending { it.debt }
            } else emptyList()
            if (canSeeMoney && overdueRows.isNotEmpty()) {
                Spacer(Modifier.height(th.body.gap))
                ThCard(th) {
                    ThCardHead(
                        th, t,
                        title = "مديونيات متأخرة",
                        link = "عرض الكل",
                        onLink = { state.open(Route.Accounts) }
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "دي مديونيات عدّى عليها ${Ar.days(overdueLimit.toInt())} من غير سداد — ${overdueRows.size} مستنيين.",
                        style = TextStyle(fontSize = t.caption, color = th.ink3)
                    )
                    overdueRows.take(4).forEach { row ->
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Avatar(row.patient.name)
                            Column(Modifier.weight(1f)) {
                                Text(
                                    row.patient.name,
                                    style = TextStyle(
                                        fontSize = t.personName,
                                        fontWeight = FontWeight.Bold,
                                        color = th.ink
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "عليه ${money.text(row.balance)} · ${Ar.overdueByDays(row.overdueDays.toInt())}",
                                    style = TextStyle(fontSize = t.caption, color = p.danger),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            ThMini(th, t, "سداد", Tone.ACCENT, filled = false) {
                                state.open(Route.Accounts)
                            }
                            Box(
                                Modifier.clip(RoundedCornerShape(8.dp))
                                    .skinClickable {
                                        openClinicWhatsApp(
                                            ctx, row.patient.phone,
                                            reminderText(row.patient.name, money.text(row.balance))
                                        )
                                    }
                                    .padding(4.dp)
                            ) {
                                LineIcon(R.drawable.ic_chat, 18, th.accent2, "واتساب")
                            }
                        }
                    }
                }
            }
        }
    }

    // ============================================================
    // ٤) الحوارات — نفس حوارات الشاشة الحالية (وظيفة، مش شكل)
    // ============================================================

    // تأكيد إلغاء المتابعة
    val doomedFollowUp = cancelFollowUp
    if (doomedFollowUp != null) {
        GlassAlertDialog(
            onDismissRequest = { cancelFollowUp = null },
            // إلغاء المتابعة فعل هدّام — الحوار بيتلوّن أحمر (`e46300b`).
            destructive = true,
            title = { Text("إلغاء المتابعة") },
            text = {
                Text(
                    FOLLOW_UP_CANCEL_QUESTION,
                    style = TextStyle(fontSize = 13.5.sp, color = p.text)
                )
            },
            confirmButton = {
                Button(onClick = {
                    state.cancelFollowUpNow(doomedFollowUp)
                    cancelFollowUp = null
                }) { Text("الغي المتابعة") }
            },
            dismissButton = {
                TextButton(onClick = { cancelFollowUp = null }) { Text("رجوع") }
            }
        )
    }

    // تعديل الميعاد: تاريخ بإيده + ملاحظات
    val editingFu = editFollowUp
    if (editingFu != null) {
        var fuDate by remember(editingFu.id) { mutableStateOf(Fmt.date(editingFu.due)) }
        var fuNote by remember(editingFu.id) { mutableStateOf(editingFu.note) }
        var fuError by remember(editingFu.id) { mutableStateOf<String?>(null) }
        GlassAlertDialog(
            onDismissRequest = { editFollowUp = null },
            title = { Text("تعديل الميعاد — " + editingFu.patientName) },
            text = {
                Column {
                    OutlinedTextField(
                        value = fuDate,
                        onValueChange = { fuDate = it; fuError = null },
                        singleLine = true,
                        label = { Text("الميعاد الجاي (بتحدده بإيدك)") },
                        placeholder = {
                            Text("يوم/شهر/سنة مثال 16/12/2026", style = TextStyle(fontSize = 12.sp))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = fuNote,
                        onValueChange = { fuNote = it },
                        singleLine = true,
                        label = { Text("ملاحظات") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "الميعاد ده هو الميعاد الجاي بس — مفيش تكرار تلقائي.",
                        style = TextStyle(fontSize = 10.sp, color = p.muted)
                    )
                    fuError?.let { Text(it, style = TextStyle(fontSize = 10.sp, color = p.danger)) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val d = Fmt.day(fuDate)
                    if (d == null) {
                        fuError = "التاريخ بالشكل ده: يوم/شهر/سنة مثال 16/12/2026"
                    } else {
                        state.rescheduleFollowUp(editingFu, d, fuNote)
                        editFollowUp = null
                    }
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { editFollowUp = null }) { Text("إلغاء") }
            }
        )
    }

    // «مريض جديد»: ملف مريض بس، وبيفتح على ملفه بعد الحفظ
    if (newPatientOpen) NewPatientDialog(
        state = state,
        onClose = { newPatientOpen = false },
        onSaved = { pt ->
            newPatientOpen = false
            state.bumpRevision()
            state.open(Route.PatientFile(pt.id))
        }
    )

    // «خلص» من الطابور: شاشة الحساب نفسها
    checkoutFor?.let { b ->
        CheckoutDialog(
            state = state,
            booking = b,
            onClose = { checkoutFor = null },
            onDone = { text ->
                checkoutFor = null
                state.bumpRevision()
                android.widget.Toast.makeText(ctx, text, android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }

    // مسح حجز: نفس كلام الشاشة الحالية قبل المسح
    val doomed = bookingToDelete
    if (doomed != null) {
        val lines = bookingDeleteLines(state, doomed)
        GlassAlertDialog(
            onDismissRequest = { bookingToDelete = null },
            destructive = true,
            title = { Text("حذف الحجز") },
            text = {
                Column {
                    Text(
                        doomed.patientName + " — " + Fmt.date(doomed.date) + " · " + Fmt.time(doomed.at),
                        style = TextStyle(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = p.text
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    lines.forEach { line ->
                        Text(
                            line,
                            style = TextStyle(fontSize = 10.sp, color = p.muted)
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    state.deleteBookingConfirmed(doomed)
                    bookingToDelete = null
                }) { Text("امسح الحجز") }
            },
            dismissButton = {
                TextButton(onClick = { bookingToDelete = null }) { Text("رجوع") }
            }
        )
    }
}

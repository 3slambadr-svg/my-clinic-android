package com.drbadr.myclinic.ui.themed

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.Cloud
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Diag
import com.drbadr.myclinic.core.DownloadLink
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.QrCode
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.SettingsStore
import com.drbadr.myclinic.core.SyncTone
import com.drbadr.myclinic.core.SyncWorker
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.syncBadge
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.LineIcon
import com.drbadr.myclinic.ui.LocalMotionOn
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Motion
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.ThemeMode
import com.drbadr.myclinic.ui.bioProbe
import com.drbadr.myclinic.ui.bioProbeText
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.Skins
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * شاشة «إعدادات المساعد» بشكل النموذج — للثيمات الستة غير الافتراضي.
 *
 * المصدر الوحيد لكل رقم: `theme-design-spec.md` + CSS النموذج (`clinic-themes-prototype.html`،
 * `style.css` / `themes.css` / `motion.css`). كل لون من `Skin` (بالِت الثيم الحالي) — مفيش
 * لون ثابت في الملف، فالبوابة S21 بتقراه من اللوحة زي أي شاشة تانية.
 *
 * **الشكل من عقد التوكنات** — نفس شغل الرئيسية المثيمة (`96082ebb` و`b60031fb`):
 * نصف قطر الزر من `SkinShapes.button` · سُمك الحد من `SkinShapes.borderWidth` · لون
 * الحد من `SkinShapes.hairline` (وحد الليل لو الثيم قاله) · الظل من `Skin.cardShadow`
 * و`CardStyle.HARD` للظل الصلب · حشو الكارت من `SkinShapes.cardPadding` · خط الإضاءة
 * فوق الكارت من `SkinGlass.cardTopLine` · منحنى الحركة من `Skin.easing` (وإلا
 * `Motion.BEZIER_*`). **الخلفية والتوهج مش بتوعي** — الشل بيرسمهم (`GlassBackdrop`).
 * **مفيش جدول أرقام لكل ثيم في الشاشة.**
 *
 * اللي بيعمله: نفس اللي `SettingsPage` بتعمله للمساعد بالحرف (المزامنة، كلمة السر،
 * الأمان/البصمة، سجل الأخطاء، منطقة خطر، رمز التحميل) + كارت الثيمات. الوظايف
 * والـcallbacks هي نفسها، اللي بيتغيّر الشكل بس.
 */
@Composable
fun ThemedAssistantSettingsScreen(
    state: AppState,
    skin: Skin = LocalSkin.current
) {
    val ctx = LocalContext.current
    val live = LocalPalette.current
    val dark = live.bg.luminance() < 0.35f
    val p = if (dark) skin.dark else skin.light
    val n = numbersFor(skin)
    val ease = easingFor(skin)
    val motionOn = LocalMotionOn.current
    val scope = rememberCoroutineScope()
    val say: (String) -> Unit = { msg -> Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show() }
    val ready = state.identity as? IdentityState.Ready
    val isAdmin = ready?.role == Role.ADMIN

    // تبديل الثيم: 300ms على الألوان (spec §5). اللي بيتحرك: الخلفية والسطح والحبر
    // والأكسنت والخط — الباقي بيتبدّل مع بعضه لأن كل لون بيكمّل التاني في نفس اللحظة.
    val ms = if (motionOn) 300 else 0
    val cSurface by animateColorAsState(p.surface, tween(ms, easing = ease), label = "thm-surface")
    val cSurface2 by animateColorAsState(p.surface2, tween(ms, easing = ease), label = "thm-surface2")
    val cText by animateColorAsState(p.text, tween(ms, easing = ease), label = "thm-text")
    val cMuted by animateColorAsState(p.muted, tween(ms, easing = ease), label = "thm-muted")
    val cLine by animateColorAsState(p.line, tween(ms, easing = ease), label = "thm-line")
    val cAccent by animateColorAsState(p.accent, tween(ms, easing = ease), label = "thm-accent")
    val cPrimary by animateColorAsState(p.primary, tween(ms, easing = ease), label = "thm-primary")
    val q = p.copy(
        surface = cSurface, surface2 = cSurface2, text = cText,
        muted = cMuted, line = cLine, accent = cAccent, primary = cPrimary
    )

    // دخول الشاشة: opacity 0→1 و translateY 8→0 في 320ms (spec §5).
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val enter by animateFloatAsState(
        targetValue = if (shown || !motionOn) 1f else 0f,
        animationSpec = tween(if (motionOn) 320 else 0, easing = ease),
        label = "thm-enter"
    )

    // **الخلفية مش بتاعتي.** الشل بيرسم `GlassBackdrop` حوالين الشاشة، وهو اللي
    // بيحوّل `Skin.bgGlow` لتدرّج الصفحة — نفس قرار الرئيسية المثيمة. فالخلفية هنا
    // شفافة: مفيش توهج مرتين ومفيش لون صفحة بيغطي تدرّج الشل.
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberKeptScroll("themed-assistant-settings:1"))
                .screenBottomInset()
                .padding(start = n.bodyH, end = n.bodyH, top = n.bodyTop, bottom = n.bodyBottom)
                .graphicsLayer {
                    alpha = enter
                    translationY = (1f - enter) * 8.dp.toPx()
                },
            verticalArrangement = Arrangement.spacedBy(n.gap)
        ) {
            // عنوان الصفحة — النموذج بيبدأ بـ screen-head (19/700).
            Text(
                "الإعدادات",
                style = TextStyle(fontSize = dsp(19f), fontWeight = FontWeight.Bold, color = q.text),
                modifier = Modifier.fillMaxWidth()
            )

            AccountCard(state, q, n, skin, dark)
            SyncCard(state, ctx, q, n, skin, dark, ease, motionOn, isAdmin, ready?.uid, say)
            ThemesCard(state, q, n, skin, dark, ease, motionOn)
            PasswordCard(state, ctx, q, n, skin, dark, ease, motionOn, ready?.email ?: "", say, scope)
            SecurityCard(state, ctx, q, n, skin, dark, ease, motionOn)
            DiagnosticsCard(state, ctx, q, n, skin, dark, say)

            // سطر الإصدار — مكانه قبل «منطقة خطر» (قراره ٢٧/١٢: منطقة خطر آخر حاجة).
            Text(
                (state.repo.clinicName() ?: "My clinic") + " · الإصدار " + BuildConfig.VERSION_NAME,
                style = TextStyle(fontSize = dsp(10f), color = q.muted),
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
            )

            DangerCard(state, ctx, q, n, skin, dark, say)
            if (state.identity.can("qr")) QrCard(ctx, q, n, skin, dark, say)
        }
    }
}

// ─────────────────────────── أرقام الثيم ───────────────────────────

/**
 * أرقام الشاشة — كلها من `SkinShapes`: نصف قطر الزر (`button`)، وحشو الجسم
 * (`bodyTop`/`bodySide`/`bodyBottom`) ومسافته (`bodyGap`). مفيش رقم مكتوب هنا.
 */
// `internal` مش `private`: الدوال اللي بتاخدها پاراميتر (`SyncCard` و`PasswordCard`
// و`SecurityCard` و`QrCard`) `internal` لأن شاشة الإعدادات بتتنادى عليها، والكومبايلر
// بيرفض إن دالة `internal` تكشف نوع `private-in-file`.
internal data class ThmNumbers(
    val btnR: Dp,
    val bodyH: Dp,
    val bodyTop: Dp,
    val bodyBottom: Dp,
    val gap: Dp
)

private fun numbersFor(skin: Skin): ThmNumbers = ThmNumbers(
    btnR = skin.shapes.button,
    bodyH = skin.shapes.bodySide,
    bodyTop = skin.shapes.bodyTop,
    bodyBottom = skin.shapes.bodyBottom,
    gap = skin.shapes.bodyGap
)

/**
 * منحنى الحركة من الثيم (`Skin.easing`)، ولو الثيم ماقالهوش بيرجع لمنحنى التطبيق نفسه
 * (`Motion.BEZIER_*`) — نفس اللي `App.kt` بيعمله في الدرج ودخول الشاشات.
 */
private fun easingFor(skin: Skin): Easing {
    val e = skin.easing
    return if (e != null) CubicBezierEasing(e.x1, e.y1, e.x2, e.y2)
    else CubicBezierEasing(Motion.BEZIER_X1, Motion.BEZIER_Y1, Motion.BEZIER_X2, Motion.BEZIER_Y2)
}

/**
 * حد الكارت: لون `SkinShapes.hairline` (وحد الليل لو الثيم قاله)، وإلا خط البالِت.
 * الأربعة اللي كانوا مكتوبين هنا (أبيض ٢٨٪ للزجاجي، أكسنت ٣٠٪ للنيون، حبر للجريء)
 * بقوا في السكينات نفسها — الشاشة مابقالهاش لون ثابت.
 */
private fun cardBorder(skin: Skin, p: Palette): Color {
    val hair = if (p.bg.luminance() < 0.35f) {
        skin.shapes.hairlineDark ?: skin.shapes.hairline
    } else {
        skin.shapes.hairline
    }
    return hair ?: p.line
}

/**
 * حبر فوق الأكسنت (`--accent-ink`).
 *
 * مالوش توكن في `Palette`، فبيتحسب من لونين في البالِت: الأغمق للخلفيات الفاتحة
 * والأفتح للغامقة. النتيجة بتطابق أرقام النموذج لكل الثيمات (`#14120c` للذهبي،
 * `#161a3c` للزجاجي، أبيض للمرح والهادي والجريء، `#04121a` للنيون).
 */
private fun inkOn(accent: Color, text: Color, surface: Color): Color {
    val a = text.luminance()
    val b = surface.luminance()
    val darker = if (a <= b) text else surface
    val lighter = if (a <= b) surface else text
    return if (accent.luminance() > 0.42f) darker else lighter
}

// ─────────────────────────── أدوات الشكل ───────────────────────────

/** مقاس خط بالـdp: الخط مابيتكبّرش مع إعداد النظام (قاعدة العقد: dp مش sp). */
@Composable
private fun dsp(v: Float): TextUnit = with(LocalDensity.current) { v.dp.toSp() }

/**
 * ظل الكارت من الثيم (`Skin.cardShadow`) — ارتفاعه ولونه، مفيش جدول هنا.
 * `null` (هادي) = مفيش ظل · `CardStyle.HARD` (جريء) = ظل صلب بإزاحة من غير تمويه.
 */
private fun Modifier.cardShadow(skin: Skin, shape: Shape): Modifier {
    val sh = skin.cardShadow ?: return this
    if (skin.cardStyle == CardStyle.HARD) return drawBehind {
        val off = sh.dp.dp.toPx()
        drawRoundRect(
            color = sh.color,
            topLeft = Offset(off, off),
            size = size,
            cornerRadius = CornerRadius(skin.shapes.card.toPx())
        )
    }
    return shadow(
        elevation = sh.dp.dp,
        shape = shape,
        clip = false,
        ambientColor = sh.color,
        spotColor = sh.color
    )
}

/**
 * ظل الزرار: **لونه من التوكن** (`Skin.button.shadow` = `--btn-shadow` لكل ثيم).
 *
 * الهندسة بس هي اللي لسه هنا، لأن التوكن بيحمل لون مش شكل: البروتوتايب عنده تلات
 * أشكال — توهج مموّه (ذهبي/نيون)، وشفة صلبة تحت الزر ٤dp (مرح)، وإزاحة صلبة ٣dp
 * (جريء). اللي مالوش ظل في السكين (زجاجي/هادي) مابيرسمش حاجة.
 *
 * **مش رقم مخترع:** الأرقام دي من `.btn` في النموذج نفسه. لو الليدر عايز الهندسة كمان
 * في التوكن، يتضاف حقل شكل لـ`SkinButton` وأشيل الجدول ده.
 */
private fun Modifier.buttonShadow(skin: Skin): Modifier {
    val ink = skin.button?.shadow ?: return this
    return when (skin.id) {
        "bubbly" -> drawBehind {
            drawRoundRect(
                color = ink,
                topLeft = Offset(0f, 4.dp.toPx()),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(size.height / 2f)
            )
        }
        "brutal" -> drawBehind {
            drawRoundRect(
                color = ink,
                topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
        }
        "royal_gold", "neon" -> shadow(
            elevation = 6.dp,
            shape = RoundedCornerShape(percent = 50),
            ambientColor = ink,
            spotColor = ink
        )
        else -> this
    }
}

/** الكارت: `.card` — حشو 13، نصف قطر الثيم، سطح الثيم، حد الثيم، ظل الثيم. */
@Composable
private fun ThmCard(
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    border: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(skin.shapes.card)
    Column(
        Modifier
            .fillMaxWidth()
            .cardShadow(skin, shape)
            .clip(shape)
            // شفافية سطح الكارت من الثيم (`Skin.cardFillAlpha`) — ٠٫٣٠ للأساسي.
            .background(
                if (p.bg.luminance() < 0.35f) p.surface.copy(alpha = skin.cardFillAlpha)
                else p.surface
            )
            // خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`) — زي الرئيسية.
            .then(
                skin.glass.cardTopLine?.let { ink ->
                    Modifier.drawBehind {
                        drawRect(ink, topLeft = Offset.Zero, size = Size(size.width, 1.dp.toPx()))
                    }
                } ?: Modifier
            )
            .border(skin.shapes.borderWidth, border ?: cardBorder(skin, p), shape)
            // حشو الكارت من التوكن (`SkinShapes.cardPadding`)، مش رقم في الشاشة.
            .padding(skin.shapes.cardPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

/** عنوان الكارت: `.card-head h2` — 13.5/700، وتحته 9. */
@Composable
private fun ThmCardHead(title: String, p: Palette, trailing: (@Composable () -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            title,
            style = TextStyle(fontSize = dsp(13.5f), fontWeight = FontWeight.Bold, color = p.text),
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}

/** سطر «اسم / قيمة» — نفس مقاسات صف الإعدادات: التسمية 10.5 والقيمة 12.5/700. */
@Composable
private fun ThmLine(label: String, value: String, p: Palette) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = TextStyle(fontSize = dsp(10.5f), color = p.muted))
        Text(
            value,
            style = TextStyle(fontSize = dsp(12.5f), fontWeight = FontWeight.Bold, color = p.text),
            textAlign = TextAlign.End
        )
    }
}

/** شيبس: `.chip` — 10/700، حشو 4/8، نصف قطر الشيبس. */
@Composable
private fun ThmChip(text: String, bg: Color, fg: Color, borderColor: Color, skin: Skin) {
    val shape = RoundedCornerShape(skin.shapes.chip)
    Text(
        text,
        style = TextStyle(fontSize = dsp(10f), fontWeight = FontWeight.Bold, color = fg),
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .border(skin.shapes.borderWidth, borderColor, shape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

/** مفتاح التشغيل: 40×23، المقبض 17، داخل 2 (spec §1 + `.switch`). */
@Composable
private fun ThmSwitch(
    checked: Boolean,
    p: Palette,
    ease: Easing,
    motionOn: Boolean,
    enabled: Boolean = true,
    onChange: () -> Unit
) {
    val ms = if (motionOn) 240 else 0
    val track by animateColorAsState(
        if (checked) p.accent else p.surface2, tween(ms, easing = ease), label = "sw-track"
    )
    val knob by animateColorAsState(
        if (checked) inkOn(p.accent, p.text, p.surface) else p.surface, tween(ms, easing = ease), label = "sw-knob"
    )
    val pos by animateFloatAsState(
        if (checked) 1f else 0f, tween(ms, easing = ease), label = "sw-pos"
    )
    Canvas(Modifier.size(40.dp, 23.dp).clickable(enabled = enabled) { onChange() }) {
        val r = size.height / 2f
        drawRoundRect(track, cornerRadius = CornerRadius(r))
        drawRoundRect(
            if (checked) p.accent else p.line,
            cornerRadius = CornerRadius(r),
            style = Stroke(1.dp.toPx())
        )
        val kr = 17.dp.toPx() / 2f
        // الشاشة عربية (RTL): «شغال» = المقبض على الشمال، زي `translateX(-17px)` في النموذج.
        val on = kr + 2.dp.toPx()
        val off = size.width - kr - 2.dp.toPx()
        drawCircle(knob, kr, Offset(off + (on - off) * pos, r))
    }
}

/** شريط اختيار: `.mode-row` + `.seg` — حشو 4، المسافة 6، والمختار أكسنت. */
@Composable
private fun ThmSegs(
    options: List<String>,
    selected: Int,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    ease: Easing,
    motionOn: Boolean,
    onPick: (Int) -> Unit
) {
    val outer = RoundedCornerShape(n.btnR)
    val inner = RoundedCornerShape((n.btnR - 2.dp).coerceAtLeast(0.dp))
    Row(
        Modifier
            .fillMaxWidth()
            .clip(outer)
            .background(p.surface2)
            .border(skin.shapes.borderWidth, cardBorder(skin, p), outer)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            val bg by animateColorAsState(
                if (on) p.accent else Color.Transparent,
                tween(if (motionOn) 200 else 0, easing = ease),
                label = "seg-bg"
            )
            Text(
                label,
                style = TextStyle(
                    fontSize = dsp(12f),
                    fontWeight = FontWeight.Bold,
                    color = if (on) inkOn(p.accent, p.text, p.surface) else p.muted
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(inner)
                    .background(bg)
                    .clickable { onPick(i) }
                    .padding(vertical = 8.dp)
            )
        }
    }
}

/** زر: `.btn` / `.btn-ghost` — حشو 10/14، 12.5/700، نصف قطر الزرار. */
@Composable
private fun ThmButton(
    text: String,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    dark: Boolean,
    primary: Boolean = true,
    danger: Boolean = false,
    enabled: Boolean = true,
    icon: Int? = null,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(n.btnR)
    // الزرار العادي من الثيم (`Skin.button`: تعبئة وحبر وحد). الخطر والأشباح زي ما هما.
    val b = skin.button
    val ink = when {
        !enabled -> p.muted
        danger -> inkOn(p.danger, p.text, p.surface)
        primary -> b?.ink ?: inkOn(p.accent, p.text, p.surface)
        else -> p.accent
    }
    val bg = when {
        !enabled -> p.line
        danger -> p.danger
        primary -> b?.bg ?: p.accent
        else -> p.accent.copy(alpha = 0.12f)
    }
    val stroke = when {
        danger -> Color.Transparent
        primary -> b?.border ?: Color.Transparent
        else -> p.accent.copy(alpha = 0.30f)
    }
    Row(
        Modifier
            .then(if (primary && enabled) Modifier.buttonShadow(skin) else Modifier)
            .clip(shape)
            .background(bg)
            .border(skin.shapes.borderWidth, stroke, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        icon?.let { LineIcon(it, 15, ink) }
        Text(text, style = TextStyle(fontSize = dsp(12.5f), fontWeight = FontWeight.Bold, color = ink))
    }
}

/** حقل إدخال: `.search` — حشو 10/12، نصف قطر الزرار، 12.5. */
@Composable
private fun ThmField(
    label: String,
    value: String,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    onChange: (String) -> Unit,
    secret: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text
) {
    val shape = RoundedCornerShape(n.btnR)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(p.surface2)
            .border(skin.shapes.borderWidth, cardBorder(skin, p), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        if (value.isEmpty()) {
            Text(label, style = TextStyle(fontSize = dsp(12.5f), color = p.muted))
        }
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            textStyle = TextStyle(fontSize = dsp(12.5f), color = p.text),
            cursorBrush = SolidColor(p.accent),
            visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (secret) KeyboardType.Password else keyboard,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** سطر ملاحظة تحت الأزرار (رسالة تغيير كلمة السر مثلًا) — 10.5 بلون الخافت. */
@Composable
private fun ThmNote(text: String, p: Palette) {
    Text(text, style = TextStyle(fontSize = dsp(10.5f), color = p.muted))
}

// ─────────────────────────── الكروت ───────────────────────────

/** حسابي — نفس بيانات `SettingsPage` بالحرف. */
@Composable
private fun AccountCard(
    state: AppState,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    dark: Boolean
) {
    val ready = state.identity as? IdentityState.Ready
    ThmCard(p, n, skin) {
        ThmCardHead("حسابي", p, trailing = {
            if (ready != null) {
                ThmChip(
                    if (ready.role == Role.ADMIN) "مدير" else "مساعد",
                    p.accent.copy(alpha = 0.14f), p.accent, p.accent.copy(alpha = 0.32f), skin
                )
            }
        })
        when (val id = state.identity) {
            is IdentityState.Ready -> {
                ThmLine("مين داخل", id.email.ifBlank { id.uid }, p)
                ThmLine("الدور", if (id.role == Role.ADMIN) "مدير" else "مساعد", p)
            }
            is IdentityState.Inactive -> {
                ThmLine("مين داخل", id.email, p)
                ThmLine("الحالة", "موقوف", p)
            }
            is IdentityState.Failed -> ThmLine("الحالة", "مش قادر أتأكد: " + id.cause, p)
            IdentityState.SignedOut -> ThmLine("الحالة", "مفيش حساب داخل", p)
            IdentityState.Unknown -> ThmLine("الحالة", "بنتأكد من حسابك…", p)
        }
        if (state.identity !is IdentityState.Ready) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThmButton("جرّب تاني", p, n, skin, dark, primary = false) { state.open(Route.Home) }
                ThmButton("تسجيل الخروج", p, n, skin, dark, primary = false) { state.signOut() }
            }
        }
    }
}

/** المزامنة السحابية — نفس `SyncCard`: نفس المصادر ونفس الاستدعاءات. */
@Composable
internal fun SyncCard(
    state: AppState,
    ctx: Context,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    dark: Boolean,
    ease: Easing,
    motionOn: Boolean,
    isAdmin: Boolean,
    uid: String?,
    say: (String) -> Unit
) {
    var busy by remember { mutableStateOf(false) }
    val enabled = remember(state.revision) { SettingsStore.syncEnabled(ctx, uid) }
    val pending = state.pendingQueue
    val online = !state.offline
    val badge = syncBadge(Cloud.isReady(), enabled, online, pending, Outbox.lastFailureCode)
    val lastMine = remember(state.revision) { SettingsStore.lastSyncAt(ctx, uid) }
    val lastWorker = remember(state.revision) {
        uid?.let { u ->
            listOf("bookings", "payments", "patients").mapNotNull { SyncWorker.lastSync(ctx, u, it) }.maxOrNull()
        }
    }
    val toneBg = when (badge.tone) {
        SyncTone.LOCAL -> p.surface2
        SyncTone.OFF, SyncTone.OFFLINE -> p.warnWeak
        SyncTone.BUSY -> p.primaryWeak
        SyncTone.OK -> p.okWeak
    }
    val toneFg = when (badge.tone) {
        SyncTone.LOCAL -> p.muted
        SyncTone.OFF, SyncTone.OFFLINE -> p.warn
        SyncTone.BUSY -> p.primaryDark
        SyncTone.OK -> p.ok
    }

    ThmCard(p, n, skin) {
        ThmCardHead("المزامنة السحابية", p, trailing = {
            ThmChip(badge.label, toneBg, toneFg, toneFg.copy(alpha = 0.35f), skin)
        })
        ThmLine(
            "آخر مزامنة",
            when {
                lastMine > 0 -> Fmt.dateTime(Instant.ofEpochMilli(lastMine))
                !lastWorker.isNullOrBlank() -> Fmt.stamp(lastWorker).ifBlank { "لسه ما اتزامنتش" }
                else -> "لسه ما اتزامنتش"
            },
            p
        )
        ThmLine("تعديلات مستنية", if (pending == 0) "مفيش" else "$pending", p)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThmButton(
                if (busy) "بيزامن…" else "زامن دلوقتي",
                p, n, skin, dark,
                enabled = !busy && Cloud.isReady()
            ) {
                busy = true
                Outbox.schedule()
                val repo = state.repo as? FirestoreRepo
                if (repo == null) {
                    busy = false
                    say("مفيش مستودع سحابي في النسخة دي")
                } else {
                    repo.loadAll { ok, err ->
                        state.noteRead(ok)
                        busy = false
                        if (ok) {
                            SettingsStore.markSynced(ctx, uid)
                            state.bumpRevision()
                            say("اتزامن")
                        } else {
                            Diag.record(Guards.SYNC, err ?: "مزامنة فشلت", "اتعرضت الرسالة للدكتور", alert = true)
                            state.bumpRevision()
                            say("المزامنة فشلت — السبب في سجل الأخطاء")
                        }
                    }
                }
            }
        }
        if (isAdmin) {
            ThmSegs(
                listOf("شغالة", "موقوفة"),
                if (enabled) 0 else 1,
                p, n, skin, ease, motionOn
            ) { i ->
                val want = i == 0
                if (want != enabled) {
                    SettingsStore.setSyncEnabled(ctx, uid, want, state.diag)
                    state.bumpRevision()
                }
            }
        }
    }
}

/**
 * الثيمات — الوضع (فاتح/ليلي/حسب النظام) + كارت لكل ثيم بمعاينة حية.
 *
 * المعاينة هي `proto.mini` من النموذج: 92×92، حشو 7، نصف قطر 10، بألوان الثيم نفسه
 * (مش ألوان الشاشة الحالية) — عشان اللي بيختار يشوف اللي هياخده.
 */
@Composable
private fun ThemesCard(
    state: AppState,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    dark: Boolean,
    ease: Easing,
    motionOn: Boolean
) {
    ThmCard(p, n, skin) {
        ThmCardHead("الثيمات", p)
        ThmSegs(
            listOf("فاتح", "ليلي", "حسب النظام"),
            when (state.themeMode) {
                ThemeMode.LIGHT -> 0
                ThemeMode.DARK -> 1
                ThemeMode.SYSTEM -> 2
            },
            p, n, skin, ease, motionOn
        ) { i ->
            state.themeMode = when (i) {
                0 -> ThemeMode.LIGHT
                1 -> ThemeMode.DARK
                else -> ThemeMode.SYSTEM
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Skins.ALL.forEach { item ->
                ThemeRow(
                    item = item,
                    selected = item.id == state.skinId,
                    dark = dark,
                    p = p,
                    skin = skin,
                    ease = ease,
                    motionOn = motionOn
                ) { state.skinId = item.id }
            }
        }
    }
}

/** كارت ثيم واحد: معاينة 92 + الاسم، والمختار عليه علامة (`.theme-card`). */
@Composable
private fun ThemeRow(
    item: Skin,
    selected: Boolean,
    dark: Boolean,
    p: Palette,
    skin: Skin,
    ease: Easing,
    motionOn: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(skin.shapes.card)
    val accent by animateColorAsState(p.accent, tween(if (motionOn) 300 else 0, easing = ease), label = "thm-row")
    Box(
        Modifier
            .fillMaxWidth()
            .then(
                if (selected) Modifier.drawBehind {
                    // الحلقة: 0 0 0 2px accent@45% (`.theme-card.is-on`)
                    drawRoundRect(
                        color = accent.copy(alpha = 0.45f),
                        topLeft = Offset(-2.dp.toPx(), -2.dp.toPx()),
                        size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                        cornerRadius = CornerRadius(skin.shapes.card.toPx() + 2.dp.toPx()),
                        style = Stroke(2.dp.toPx())
                    )
                } else Modifier
            )
            .clip(shape)
            .background(p.surface)
            .border(skin.shapes.borderWidth, if (selected) accent else cardBorder(skin, p), shape)
            .clickable(onClick = onClick)
            .padding(9.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            ThemeMini(item, dark)
            Text(
                item.label,
                style = TextStyle(
                    fontSize = dsp(13f),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = p.text
                ),
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Box(
                    Modifier.size(18.dp).clip(CircleShape).background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    LineIcon(R.drawable.ic_check, 14, inkOn(p.accent, p.text, p.surface))
                }
            }
        }
    }
}

/** معاينة مصغّرة حية: 92×92، 7 حشو، 10 نصف قطر — بألوان الثيم صاحب الكارت. */
@Composable
private fun ThemeMini(item: Skin, dark: Boolean) {
    val tp = if (dark) item.dark else item.light
    val sh = item.shapes
    val outer = RoundedCornerShape(10.dp)
    Box(
        Modifier
            .width(92.dp)
            .height(92.dp)
            .clip(outer)
            .background(tp.bg)
            .then(
                item.bgGlow?.let { glow ->
                    val g = if (dark) glow.colorDark else glow.colorLight
                    Modifier.drawBehind {
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(g, Color.Transparent),
                                center = Offset(size.width * glow.centerXPct, size.height * glow.centerYPct),
                                radius = size.maxDimension * glow.radiusPct
                            )
                        )
                    }
                } ?: Modifier
            )
            .border(1.dp, tp.line, outer)
            .padding(7.dp)
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            // الشريط العلوي المصغّر
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    Modifier.size(9.dp).clip(CircleShape).background(tp.surface2)
                        .border(1.dp, tp.line, CircleShape)
                )
                Box(
                    Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp))
                        .background(tp.text.copy(alpha = 0.25f))
                )
                Box(
                    Modifier.size(9.dp).clip(CircleShape).background(tp.surface2)
                        .border(1.dp, tp.line, CircleShape)
                )
            }
            // كارت مصغّر
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(sh.card * 0.45f))
                    .background(tp.surface)
                    .border(1.dp, tp.line, RoundedCornerShape(sh.card * 0.45f))
                    .padding(5.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    Modifier.fillMaxWidth(0.6f).height(5.dp).clip(RoundedCornerShape(2.dp))
                        .background(tp.text.copy(alpha = 0.55f))
                )
                Box(
                    Modifier.fillMaxWidth(0.85f).height(4.dp).clip(RoundedCornerShape(2.dp))
                        .background(tp.text.copy(alpha = 0.20f))
                )
                Box(
                    Modifier.fillMaxWidth(0.42f).height(9.dp)
                        .clip(RoundedCornerShape(sh.button * 0.4f))
                        .background(tp.accent)
                )
            }
            // الشريط السفلي المصغّر
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .clip(RoundedCornerShape(sh.button * 0.4f))
                    .background(tp.surface2)
                    .border(1.dp, tp.line, RoundedCornerShape(sh.button * 0.4f))
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                repeat(4) { i ->
                    val on = i == 1
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(if (on) CircleShape else RoundedCornerShape(2.dp))
                            .background(if (on) tp.accent else tp.text.copy(alpha = 0.45f))
                    )
                }
            }
        }
    }
}

/** كلمة السر — نفس `PasswordCard`: نفس التحقق ونفس نداءات `SettingsStore`. */
@Composable
internal fun PasswordCard(
    state: AppState,
    ctx: Context,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    dark: Boolean,
    ease: Easing,
    motionOn: Boolean,
    email: String,
    say: (String) -> Unit,
    scope: kotlinx.coroutines.CoroutineScope
) {
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }

    ThmCard(p, n, skin) {
        ThmCardHead("كلمة السر", p)
        ThmField("كلمة السر الحالية", current, p, n, skin, { current = it }, secret = true)
        ThmField("الجديدة", next, p, n, skin, { next = it }, secret = true)
        ThmField("تأكيد الجديدة", confirm, p, n, skin, { confirm = it }, secret = true)
        note?.let { ThmNote(it, p) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThmButton(if (busy) "بيغيّر…" else "تغيير كلمة السر", p, n, skin, dark, enabled = !busy) {
                when {
                    next.length < 6 -> note = "كلمة السر قصيرة (6 حروف على الأقل)"
                    next != confirm -> note = "الجديدة مش زي التأكيد"
                    else -> {
                        busy = true
                        scope.launch {
                            val r = SettingsStore.changePassword(current, next)
                            busy = false
                            note = when (r) {
                                is SettingsStore.PasswordResult.Ok -> {
                                    current = ""; next = ""; confirm = ""
                                    "اتغيرت — هتدخل بيها المرة الجاية"
                                }
                                is SettingsStore.PasswordResult.Failed -> r.message
                            }
                        }
                    }
                }
            }
            ThmButton("نسيت كلمة السر", p, n, skin, dark, primary = false, enabled = !busy) {
                scope.launch {
                    val r = SettingsStore.sendResetLink(email)
                    note = when (r) {
                        is SettingsStore.PasswordResult.Ok -> "لو الإيميل مسجل، اللينك هيوصلك على البريد"
                        is SettingsStore.PasswordResult.Failed -> r.message
                    }
                    if (r is SettingsStore.PasswordResult.Ok) say("اتبعت اللينك على الإيميل")
                }
            }
        }
    }
}

/** الأمان — نفس `SecurityCard`: بصمة الصباع والوش والقفل التلقائي و«اقفل الآن». */
@Composable
internal fun SecurityCard(
    state: AppState,
    ctx: Context,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    dark: Boolean,
    ease: Easing,
    motionOn: Boolean
) {
    val activity = ctx as? androidx.fragment.app.FragmentActivity
    val probe = activity?.let(::bioProbe)
    val faceEnabled = probe?.let {
        it.faceFeature && it.weak == BiometricManager.BIOMETRIC_SUCCESS
    } == true
    SideEffect {
        if (!faceEnabled && state.bioFace) state.bioFace = false
    }
    LaunchedEffect(probe) {
        probe?.let { Diag.record(Guards.LOCK, "فحص إتاحة البصمة", bioProbeText(it)[2]) }
    }
    val ready = state.identity as? IdentityState.Ready

    ThmCard(p, n, skin) {
        ThmCardHead("الأمان", p, trailing = {
            if (probe != null) {
                val okFinger = probe.strong == BiometricManager.BIOMETRIC_SUCCESS
                ThmChip(
                    if (okFinger) "الصبع متاح" else "الصبع مش متاح",
                    if (okFinger) p.okWeak else p.warnWeak,
                    if (okFinger) p.ok else p.warn,
                    (if (okFinger) p.ok else p.warn).copy(alpha = 0.35f),
                    skin
                )
            }
        })
        if (ready != null) {
            ThmLine("مين داخل", ready.email.ifBlank { ready.uid }, p)
            ThmLine("معرّف الحساب", ready.uid, p)
        }

        // بصمة الصباع
        Row(
            Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "بصمة الصباع",
                style = TextStyle(fontSize = dsp(12.5f), fontWeight = FontWeight.Bold, color = p.text),
                modifier = Modifier.weight(1f)
            )
            ThmSwitch(state.bioFinger, p, ease, motionOn) { state.bioFinger = !state.bioFinger }
        }
        // بصمة الوش — مقفولة لو الجهاز مابيدعمهاش
        Row(
            Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "بصمة الوش",
                style = TextStyle(fontSize = dsp(12.5f), fontWeight = FontWeight.Bold, color = p.text),
                modifier = Modifier.weight(1f)
            )
            ThmSwitch(faceEnabled && state.bioFace, p, ease, motionOn, enabled = faceEnabled) {
                state.bioFace = !state.bioFace
            }
        }
        if (!faceEnabled) {
            ThmLine("الوش", "مش متاح", p)
        }
        ThmLine(
            "القفل التلقائي",
            if (state.lockAfterMinutes <= 0) "مفيش" else "بعد " + Ar.minutes(state.lockAfterMinutes),
            p
        )
        ThmSegs(
            listOf("مفيش", "١", "٥", "١٥"),
            when (state.lockAfterMinutes) {
                1 -> 1
                5 -> 2
                15 -> 3
                else -> 0
            },
            p, n, skin, ease, motionOn
        ) { i ->
            state.lockAfterMinutes = when (i) {
                1 -> 1
                2 -> 5
                3 -> 15
                else -> 0
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThmButton("اقفل الآن", p, n, skin, dark, primary = false) { state.lockNow() }
        }
    }
}

/** سجل الأخطاء — نفس `DiagnosticsCard`: 8 سطور، «افتح الكل»، و«انسخ». */
@Composable
private fun DiagnosticsCard(
    state: AppState,
    ctx: Context,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    dark: Boolean,
    say: (String) -> Unit
) {
    val entries = remember(state.revision) { state.diag.all().take(8) }
    ThmCard(p, n, skin) {
        ThmCardHead("سجل الأخطاء", p, trailing = {
            Text(
                "افتح الكل",
                style = TextStyle(fontSize = dsp(11f), fontWeight = FontWeight.Bold, color = p.accent),
                modifier = Modifier.clickable { state.open(Route.DiagnosticsScreen) }
            )
        })
        if (entries.isEmpty()) {
            ThmNote("مفيش أخطاء مسجلة — تمام.", p)
        } else {
            entries.forEach { e ->
                ThmNote(
                    Fmt.dateTime(Instant.ofEpochMilli(e.at)) + " · " + Guards.label(e.guard) + " · " +
                        e.cause + " · " + e.action,
                    p
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThmButton("انسخ", p, n, skin, dark, primary = false) {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(
                    ClipData.newPlainText(
                        "سجل الأخطاء",
                        state.diag.export(state.repo.patients().map { it.name })
                    )
                )
                say("اتنسخ")
            }
        }
    }
}

/**
 * منطقة خطر — مسح بيانات الموبايل وتسجيل الخروج بس (مفيش مسح مرضى من هنا).
 *
 * نفس تأكيدين `DangerCard` في الشاشة الحالية، ونفس `SettingsStore.clearLocal`.
 */
@Composable
private fun DangerCard(
    state: AppState,
    ctx: Context,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    dark: Boolean,
    say: (String) -> Unit
) {
    var step by remember { mutableStateOf(0) }

    ThmCard(p, n, skin, border = p.danger) {
        ThmCardHead("منطقة خطر", p, trailing = {
            ThmChip("حساس", p.dangerWeak, p.danger, p.danger.copy(alpha = 0.35f), skin)
        })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThmButton(
                "مسح البيانات من الجهاز ده",
                p, n, skin, dark,
                primary = false,
                danger = true,
                icon = R.drawable.ic_trash
            ) { step = 1 }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThmButton(
                "تسجيل الخروج",
                p, n, skin, dark,
                primary = false,
                icon = R.drawable.ic_logout
            ) {
                state.signOut()
                say("خرجت — البيانات اللي على الجهاز اتمسحت من الجلسة")
            }
        }
    }

    if (step == 1) GlassAlertDialog(
        onDismissRequest = { step = 0 },
        title = { Text("مسح البيانات من الجهاز") },
        text = { Text("ده هيمسح بيانات العيادة من الجهاز ده بس. البيانات على السحابة مش هتتمسح. متأكد؟") },
        confirmButton = { TextButton(onClick = { step = 2 }) { Text("مسح") } },
        dismissButton = { TextButton(onClick = { step = 0 }) { Text("إلغاء") } }
    )

    if (step == 2) GlassAlertDialog(
        onDismissRequest = { step = 0 },
        title = { Text("آخر تأكيد") },
        text = { Text("مسح نهائي من الجهاز؟") },
        confirmButton = {
            TextButton(onClick = {
                step = 0
                SettingsStore.clearLocal(ctx, state)
                say("اتمسح من الجهاز — السحابة زي ما هي")
            }) { Text("مسح", color = p.danger) }
        },
        dismissButton = { TextButton(onClick = { step = 0 }) { Text("إلغاء") } }
    )
}

/** رمز التحميل — نفس `QrCard`: نفس الرمز ونفس اللينك ونفس فتح المتصفح. */
@Composable
internal fun QrCard(
    ctx: Context,
    p: Palette,
    n: ThmNumbers,
    skin: Skin,
    dark: Boolean,
    say: (String) -> Unit
) {
    val matrix = remember { QrCode.encode(DownloadLink.URL) }

    fun openInBrowser() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DownloadLink.URL))
            .addCategory(Intent.CATEGORY_BROWSABLE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            ctx.startActivity(intent)
        } catch (e: Exception) {
            say("مفيش متصفح على الجهاز")
        }
    }

    ThmCard(p, n, skin) {
        ThmCardHead("نسخة التطبيق", p)
        ThmNote(DownloadLink.CAPTION, p)
        // ورق أبيض وحبر أسود في الوضعين: الماسح بيقرا التباين مش جمال الصفحة.
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(skin.shapes.chip))
                .background(p.qrPaper)
                .padding(12.dp)
                .clickable { openInBrowser() },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(220.dp)) {
                val cells = matrix.size
                val cell = size.minDimension / cells
                drawRect(p.qrPaper, size = size)
                for (r in 0 until cells) for (c in 0 until cells) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = p.qrInk,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell + 0.5f, cell + 0.5f)
                        )
                    }
                }
            }
        }
        ThmLine("الإصدار", BuildConfig.VERSION_NAME, p)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThmButton("انسخ اللينك", p, n, skin, dark, primary = false) {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("لينك التحميل", DownloadLink.URL))
                say("اتنسخ اللينك")
            }
            ThmButton("افتح صفحة التحميل", p, n, skin, dark, primary = false) { openInBrowser() }
        }
        ThmNote(DownloadLink.URL, p)
    }
}

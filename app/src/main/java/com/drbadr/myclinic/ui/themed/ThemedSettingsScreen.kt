package com.drbadr.myclinic.ui.themed

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.AlertLog
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.SettingsStore
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.FirstRunCard
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.LocalMotionOn
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Motion
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.ThemeMode
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.settings.BackupCard
import com.drbadr.myclinic.ui.settings.ClinicCard
import com.drbadr.myclinic.ui.settings.MedicinesCard
import com.drbadr.myclinic.ui.settings.PasswordCard
import com.drbadr.myclinic.ui.settings.QrCard
import com.drbadr.myclinic.ui.settings.SecurityCard
import com.drbadr.myclinic.ui.settings.ServicesCard
import com.drbadr.myclinic.ui.settings.SyncCard
import com.drbadr.myclinic.ui.settings.ThemeCard
import com.drbadr.myclinic.ui.settings.UsersCard
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.IconSet
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin

/**
 * شاشة «الإعدادات» بالشكل الجديد — للثيمات الستة، **مش** للثيم «أساسي».
 *
 * كل رقم في الملف ده مأخوذ من `clinic-themes-prototype.html` (الـCSS نفسه) أو من
 * المواصفة التنفيذية، والمرجع البصري هو صور مجلد `ref-settings` (٦ ثيمات × داكن وفاتح).
 * مفيش رقم من الدماغ، ومفيش أي لون ثابت مكتوب في الملف: كل لون جاي من `LocalPalette`
 * أو مشتق منه بالشفافية، فالثيم يفضل مصدر اللون الوحيد (بوابة S21).
 *
 * **الشكل من عقد التوكنات** — نفس شغل الرئيسية المثيمة (`96082ebb` و`b60031fb`):
 * الحواف من `SkinShapes.card`/`button`/`chip` · سُمك الحد من `SkinShapes.borderWidth` ·
 * لون الحد من `SkinShapes.hairline` (وحد الليل لو الثيم قاله) · الظل من
 * `Skin.cardShadow`، والظل الصلب بإزاحة من `CardStyle.HARD` · خط الإضاءة فوق الكارت
 * من `SkinGlass.cardTopLine` · منحنى الحركة من `Skin.easing` (وإلا `Motion.BEZIER_*`،
 * نفس منحنى التطبيق). **مفيش جدول أرقام لكل ثيم في الشاشة.**
 *
 * **الخلفية والتوهج مش بتوعي:** الشل بيرسم `GlassBackdrop`، وهو اللي بيحوّل
 * `Skin.bgGlow` لتدرّج الصفحة — نفس قرار الرئيسية المثيمة. الشاشة شفافة.
 *
 * **مفيش وظيفة اتشالت ومفيش منطق اتكتب مرتين.** الأقسام التسعة القديمة (المزامنة،
 * بيانات العيادة، كلمة السر، الأمان، المستخدمين والصلاحيات، الخدمات والأسعار، قائمة
 * الأدوية، الثيم، النسخ الاحتياطي) بتتنادى من نفس الـComposables بتاعتها في
 * `ui/settings/` — بنفس الـstate وبنفس الحوارات. اللي كتبته هنا هو **الشكل** بس:
 * الرأس، الكروت، الصفوف، المفتاح، الشيبس، والسهم.
 *
 * ## مطلوب من الليدر قبل ما الملف يتبني (سطر واحد لكل واحدة)
 *
 * `ui/settings/SettingsPage.kt` فيه ستة أقسام `private`، والملف ده بينادي عليهم:
 *
 * | السطر | التوقيع |
 * | --- | --- |
 * | 244 | `private fun SyncCard(state, ctx, isAdmin, uid, rev, say)` |
 * | 337 | `private fun ClinicCard(state, ctx, rev, say)` |
 * | 371 | `private fun PasswordCard(state, ctx, email, say, scope)` |
 * | 426 | `private fun SecurityCard(state, ctx, say)` |
 * | 512 | `private fun UsersCard(state, ctx, myUid, say)` |
 * | 709 | `private fun ServicesCard(state, ctx, rev, say, canEdit)` |
 *
 * المطلوب: `private` → `internal` (نفس الموديول، مفيش أي تغيير في الجسم). غير كده
 * الملف مش هيتبني. `ThemeCard` و`BackupCard` و`MedicinesCard` و`QrCard` عامّين خلاص.
 *
 * ## حاجات الشكل اللي مش في إيدي
 * - **كروم الكروت الجوّه**: الأقسام القديمة بترسم كارت من `SettingsCard` في
 *   `ui/settings/SettingsUi.kt:32` (نصف قطر 16 وحشو 16 وألوان البالِت). عشان تطلع
 *   بشكل المرجع، `SettingsCard` لازم تقرا `LocalShapes`/`LocalSkin` — تعديل في ملف
 *   الليدر مش في ملفي.
 * - **الخطوط**: `fontKey` لسه `"default"` لكل السكنات ومفيش `res/font`، فالشاشة
 *   بتطلع بخط التطبيق.
 */
@Composable
fun ThemedSettingsScreen(
    state: AppState,
    skin: Skin = LocalSkin.current
) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val radii = radiiFor(skin)
    val scope = rememberCoroutineScope()
    val ready = state.identity as? IdentityState.Ready
    val isAdmin = ready?.role == Role.ADMIN
    val canSettings = state.identity.can("settings")
    val canPrices = state.identity.can("prices")
    // «تقليل الحركة» بقت إعداد في التطبيق (٢/١): `state.motionOn`، والافتراضي شغال.
    // النظام لسه بيقترح (لو طالب تقليل، بنبدأ مقفولين)، والاختيار بتاعه بيلغي الاقتراح.
    val motionOn = state.motionOn
    // بيانات حقيقية: عدد التنبيهات اللي لسه ما اتقريتش، وعدد اللي في سجل الأخطاء.
    val unread = remember(state.revision) { AlertLog.all(ctx).count { !it.read } }
    val errors = remember(state.revision) { state.diag.all().size }
    // جسم الشاشة من التوكن (`SkinShapes.bodyTop/bodySide/bodyBottom/bodyGap`): 12/14/20
    // ومسافة 12، و«هادي» 16/16/22 ومسافة 16 — الأرقام في السكينات مش هنا.
    val cardGap = skin.shapes.bodyGap
    val bodyPad = PaddingValues(
        start = skin.shapes.bodySide,
        end = skin.shapes.bodySide,
        top = skin.shapes.bodyTop,
        bottom = skin.shapes.bodyBottom
    )
    // نفس رسائل الشاشة القديمة بالحرف (توست قصير).
    val say: (String) -> Unit = { msg -> com.drbadr.myclinic.ui.FloatToast.show(ctx, msg) }

    // **الخلفية مش بتاعتي.** الشل بيرسم `GlassBackdrop` حوالين الشاشة، وهو اللي
    // بيحوّل `Skin.bgGlow` لتدرّج الصفحة — نفس قرار الرئيسية المثيمة. فالخلفية هنا
    // شفافة: مفيش توهج مرتين ومفيش لون صفحة بيغطي تدرّج الشل.
    Box(Modifier.fillMaxSize()) {

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberKeptScroll("themed-settings:1"))
                .screenBottomInset()
                .padding(bodyPad),
            verticalArrangement = Arrangement.spacedBy(cardGap)
        ) {

            // ---------- رأس الشاشة ----------
            Column(Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 2.dp)) {
                Text(
                    "الإعدادات",
                    style = TextStyle(fontSize = dpText(19f), fontWeight = FontWeight.Bold, color = p.text)
                )
                Text(
                    "الشكل والحركة",
                    style = TextStyle(fontSize = dpText(11.5f), color = p.muted),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // ---------- ١) الشكل والحركة ----------
            ThemedCard(skin, radii) {
                // صف الثيم: ملخّص اللي مختار دلوقتي (الأيقونة + الاسم + عيّنات الألوان).
                // من غير سهم: مفيش شاشة ثيمات، المنتقي كارت تحت في نفس الشاشة.
                SettingRow(last = false) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RowIcon(skin, radii)
                        Column(Modifier.weight(1f)) {
                            Text(
                                "الثيم",
                                style = TextStyle(fontSize = dpText(12.5f), fontWeight = FontWeight.Bold, color = p.text)
                            )
                            Text(
                                skin.label + " · " + latinFor(skin.id),
                                style = TextStyle(fontSize = dpText(10.5f), color = p.muted)
                            )
                        }
                        Swatches()
                    }
                }

                // الوضع الداكن — نفس `state.dark` اللي الشاشة القديمة بتكتبه.
                ToggleRow(
                    title = "الوضع الداكن",
                    hint = "فاتح وداكن لكل ثيم",
                    checked = state.dark,
                    onChange = {
                        // الدوسة بتقلب اللي **ظاهر** دلوقتي مش قيمة المخزَّن، عشان لو
                        // الحالة «حسب النظام» الدوسة تعمل حاجة باينة على الشاشة.
                        state.themeMode = if (state.dark) ThemeMode.LIGHT else ThemeMode.DARK
                    },
                    radii = radii
                ) {
                    // الاختيار التالت اللي في الشاشة القديمة («حسب النظام») — من غير
                    // ما يضيع ورا مفتاح نهار/ليل.
                    SegChip(
                        text = "حسب النظام",
                        selected = state.themeMode == ThemeMode.SYSTEM,
                        radii = radii
                    ) { state.themeMode = ThemeMode.SYSTEM }
                }

                // تقليل الحركة: **مفتاح حقيقي** (٢/١، طلب الدكتور). قبل كده كان صف
                // معلومات بيعرض حالة النظام ومفيش طريقة تغيّره. الافتراضي: الحركات شغالة.
                ToggleRow(
                    title = "تقليل الحركة",
                    hint = "اقفله عشان الحركات تشتغل",
                    checked = !motionOn,
                    onChange = { reduce -> state.motionOn = !reduce },
                    radii = radii
                )

                // الإشعارات: صف رابط لشاشة الإشعارات، وبيعرض عدد الجديد.
                LinkRow(
                    title = "الإشعارات",
                    hint = if (unread > 0) "$unread جديد" else "مفيش جديد",
                    icon = { LinkIcon(skin, radii, R.drawable.ic_out_bell, R.drawable.ic_fill_bell, R.drawable.ic_two_bell) },
                    last = true
                ) { state.open(Route.Notifications) }
            }

            // ---------- ٢) الثيم ----------
            // نفس الكارت القديم (المنتقي) — الشكل جواه بيتظبط من `SettingsCard`.
            ThemeCard(state)

            // ---------- ٢ب) الإعداد الأولي ----------
            // نفس الصف بتاع الشاشة الافتراضية (`ui/FirstRunScreen.kt`) — دالة واحدة
            // للاتنين، فالشكلين مايختلفوش في المحتوى.
            FirstRunCard(state)

            // ---------- ٣) حسابي ----------
            AccountCard(state, skin, radii)

            // ---------- ٤) المزامنة السحابية ----------
            SyncCard(state, ctx, isAdmin, ready?.uid, state.revision, say)

            // ---------- ٥) بيانات العيادة (مدير) ----------
            if (isAdmin) ClinicCard(state, ctx, state.revision, say)

            // ---------- ٦) كلمة السر ----------
            PasswordCard(state, ctx, ready?.email ?: "", say, scope)

            // ---------- ٧) الأمان ----------
            SecurityCard(state, ctx, say)

            // ---------- ٨) المستخدمين والصلاحيات (مدير) ----------
            // مخفية عن المساعد بالكامل (الدكتور ١/١) — نفس قرار الشاشة الافتراضية.
            if (isAdmin) UsersCard(state, ctx, ready?.uid ?: "", say)

            // ---------- ٩) الخدمات والأسعار ----------
            // `canEdit` مش نفس `isAdmin || canPrices`: صلاحية `prices` بتشوف بس.
            // تظهر لكل حساب، والتعديل للمدير بس (الدكتور ١/١).
            ServicesCard(state, ctx, state.revision, say, canEdit = isAdmin)

            // ---------- ١٠) قائمة الأدوية ----------
            MedicinesCard(state, state.revision, say)

            // ---------- ١١) النسخ الاحتياطي والدرايف ----------
            // درايف والنسخ الاحتياطي: أدمن بس (جدول الدكتور ١/١).
            if (isAdmin) BackupCard(state)

            // ---------- ١٢) سجل الأخطاء ----------
            // نفس مفتاح الدرج (`settings`) زي الشاشة الافتراضية.
            ThemedCard(skin, radii) {
                LinkRow(
                    title = "سجل الأخطاء",
                    hint = if (errors == 0) "مفيش أخطاء" else "$errors",
                    icon = { LinkIcon(skin, radii, R.drawable.ic_out_alert, R.drawable.ic_fill_alert, R.drawable.ic_two_alert) },
                    last = true
                ) { state.open(Route.DiagnosticsScreen) }
            }

            // ---------- ١٣) الإصدار ----------
            // مكانه قبل «منطقة خطر» زي الشاشة القديمة (قرار الدكتور: منطقة خطر آخر حاجة).
            Text(
                (state.repo.clinicName() ?: "My clinic") + " · الإصدار " + BuildConfig.VERSION_NAME,
                style = TextStyle(fontSize = dpText(10f), color = p.muted),
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                textAlign = TextAlign.Center
            )

            // ---------- ١٤) منطقة خطر (مدير) ----------
            if (isAdmin) DangerCard(state, skin, radii)

            // ---------- ١٥) رمز التحميل — آخر الإعدادات، تحت «منطقة خطر» ----------
            if (state.identity.can("qr")) QrCard(ctx, say)
        }
    }
}

// =====================================================================================
// مقاسات النموذج
// =====================================================================================

/**
 * أنصاف الأقطار — من توكنات الثيم، مش من جدول هنا:
 * `--r-card` ← `SkinShapes.card` · `--r-btn` ← `SkinShapes.button` ·
 * `--r-chip` ← `SkinShapes.chip`.
 *
 * الثيمات بقت بتفرّق بين التلاتة (`85a0a54fe` ضافت `button`، و`96082ebb` خدت آخر
 * أرقام مثبّتة)، فأي رقم مكتوب هنا تاني بيبقى نسخة تانية من الحقيقة.
 */
private data class Radii(val card: Dp, val button: Dp, val chip: Dp)

private fun radiiFor(skin: Skin): Radii =
    Radii(skin.shapes.card, skin.shapes.button, skin.shapes.chip)

/** الاسم اللاتيني لكل ثيم — زي ما النموذج بيكتبه تحت الاسم العربي. */
private fun latinFor(id: String): String = when (id) {
    "royal_gold" -> "Royal Gold"
    "glass" -> "Glass"
    "bubbly" -> "Bubbly"
    "neon" -> "Neon"
    "minimal" -> "Minimal"
    "brutal" -> "Neo-Brutalism"
    else -> "Default"
}

/**
 * منحنى الحركة من الثيم (`Skin.easing`)، ولو الثيم ماقالهوش بيرجع لمنحنى التطبيق نفسه
 * (`Motion.BEZIER_*`) — نفس اللي `App.kt` بيعمله في الدرج ودخول الشاشات.
 *
 * `steps(3, end)` (المواصفة §7.3) مالهاش مقابل في Compose، و«جريء» في المواصفة
 * عنده منحنى `cubic-bezier` زي الباقي — فالخطّي اللي كان هنا اتشال.
 */
private fun easingFor(skin: Skin): Easing {
    val e = skin.easing
    return if (e != null) CubicBezierEasing(e.x1, e.y1, e.x2, e.y2)
    else CubicBezierEasing(Motion.BEZIER_X1, Motion.BEZIER_Y1, Motion.BEZIER_X2, Motion.BEZIER_Y2)
}

/** اللون داكن ولا فاتح؟ من إضاءة خلفية البالِت — مش من حالة الشاشة. */
private fun Color.luminance(): Float = 0.299f * red + 0.587f * green + 0.114f * blue

/** الخط بـdp مش sp (المواصفة §0): تحويل مباشر بغض النظر عن تكبير خط النظام. */
@Composable
private fun dpText(value: Float): TextUnit = with(LocalDensity.current) { value.dp.toSp() }

// =====================================================================================
// الكارت
// =====================================================================================

/**
 * الكارت: حافة `SkinShapes.card`، خلفية `surface`، وسُمك الحد ولونه وظله من الثيم.
 *
 * - **الحد:** `SkinShapes.borderWidth` (جريء ٢ والباقي ١) ولون `SkinShapes.hairline`
 *   (وحد الليل لو الثيم قاله)، وإلا خط البالِت. صفر جدول ألوان هنا.
 * - **الظل:** `Skin.cardShadow` — ارتفاعه ولونه من الثيم. `null` (هادي) = مفيش ظل،
 *   و`CardStyle.HARD` = ظل صلب بإزاحة من غير تمويه (`.card-shadow: 5px 5px 0`).
 * - **خط الإضاءة:** `SkinGlass.cardTopLine` — خط ١px ثابت فوق الكارت (الزجاجي والذهبي
 *   بس)، زي الرئيسية. مش لمعة بتتحرك.
 */
@Composable
private fun ThemedCard(
    skin: Skin,
    radii: Radii,
    borderColor: Color? = null,
    borderWidth: Dp = skin.shapes.borderWidth,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(radii.card)
    val hair = if (p.bg.luminance() < 0.35f) {
        skin.shapes.hairlineDark ?: skin.shapes.hairline
    } else {
        skin.shapes.hairline
    }
    val border = borderColor ?: (hair ?: p.line)
    // شفافية سطح الكارت من الثيم (`Skin.cardFillAlpha`): الستة ١ (سطح صريح)،
    // والأساسي ٠٫٣٠ = شكل التطبيق الحالي في الليل.
    val fill = if (p.bg.luminance() < 0.35f) p.surface.copy(alpha = p.surface.alpha * skin.cardFillAlpha) else p.surface
    val cardShadow = skin.cardShadow
    val hardShadow = skin.cardStyle == CardStyle.HARD

    Column(
        Modifier
            .fillMaxWidth()
            .then(
                when {
                    cardShadow == null -> Modifier
                    hardShadow -> Modifier.drawBehind {
                        val offX = cardShadow.offsetX.dp.toPx()
                        val offY = cardShadow.offsetY.dp.toPx()
                        drawRoundRect(
                            color = cardShadow.color,
                            topLeft = Offset(offX, offY),
                            size = size,
                            cornerRadius = CornerRadius(radii.card.toPx())
                        )
                    }
                    else -> Modifier.shadow(
                        elevation = cardShadow.blur.dp,
                        shape = shape,
                        clip = false,
                        ambientColor = cardShadow.color,
                        spotColor = cardShadow.color
                    )
                }
            )
            .clip(shape)
            .background(fill)
            .then(
                skin.glass.cardTopLine?.let { ink ->
                    Modifier.drawBehind {
                        drawRect(
                            color = ink,
                            topLeft = Offset.Zero,
                            size = Size(size.width, 1.dp.toPx())
                        )
                    }
                } ?: Modifier
            )
            .border(borderWidth, border, shape)
            // حشو الكارت من التوكن (`SkinShapes.cardPadding` = ١٣ للستة، ١٦ للأساسي) —
            // البروتوتايب هو الحكم: `.card { padding: 13px }` + `.setting-row { padding: 11px 0 }`.
            .padding(skin.shapes.cardPadding),
        content = content
    )
}

// =====================================================================================
// الصفوف
// =====================================================================================

/** خط فاصل تحت الصف — `border-bottom: 1px solid var(--line)` في النموذج. */
@Composable
private fun SettingRow(last: Boolean, content: @Composable () -> Unit) {
    val p = LocalPalette.current
    Column(
        Modifier.fillMaxWidth().then(
            if (last) Modifier else Modifier.drawBehind {
                val y = size.height - 1.dp.toPx() / 2f
                drawLine(
                    color = p.line,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }
        )
    ) { content() }
}

/**
 * صف بمفتاح: العنوان والشرح يمين، المفتاح شمال (RTL).
 * `padding: 11px 0`، المسافة 10، العنوان 12.5/700، الشرح 10.5 رمادي.
 */
@Composable
private fun ToggleRow(
    title: String,
    hint: String?,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    radii: Radii,
    last: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    val p = LocalPalette.current
    SettingRow(last) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { onChange(!checked) }
                .padding(vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = TextStyle(fontSize = dpText(12.5f), fontWeight = FontWeight.Bold, color = p.text)
                )
                if (hint != null) {
                    Text(hint, style = TextStyle(fontSize = dpText(10.5f), color = p.muted))
                }
            }
            trailing?.invoke()
            ThemedSwitch(checked = checked, onChange = onChange)
        }
    }
}

/** صف معلومات: عنوان وشرح، وقيمة على الشمال — من غير مفتاح (حاجة التطبيق بيعرضها مش بيغيّرها). */
@Composable
private fun InfoRow(title: String, hint: String?, value: String, valueInk: Color) {
    val p = LocalPalette.current
    SettingRow(last = false) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = TextStyle(fontSize = dpText(12.5f), fontWeight = FontWeight.Bold, color = p.text)
                )
                if (hint != null) {
                    Text(hint, style = TextStyle(fontSize = dpText(10.5f), color = p.muted))
                }
            }
            Text(
                value,
                style = TextStyle(fontSize = dpText(10.5f), fontWeight = FontWeight.Bold, color = valueInk)
            )
        }
    }
}

/** صف نصّي: عنوان على اليمين وقيمة على الشمال (زي «مين داخل»). */
@Composable
private fun ValueRow(label: String, value: String, last: Boolean = false) {
    val p = LocalPalette.current
    SettingRow(last) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = TextStyle(fontSize = dpText(10.5f), color = p.muted))
            Text(
                value,
                style = TextStyle(fontSize = dpText(12.5f), fontWeight = FontWeight.Bold, color = p.text)
            )
        }
    }
}

/** صف رابط: أيقونة + عنوان + شرح + سهم. */
@Composable
private fun LinkRow(
    title: String,
    hint: String?,
    icon: @Composable () -> Unit,
    last: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    SettingRow(last) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, onClick = onClick)
                .padding(vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            icon()
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = TextStyle(fontSize = dpText(12.5f), fontWeight = FontWeight.Bold, color = p.text)
                )
                if (hint != null) {
                    Text(hint, style = TextStyle(fontSize = dpText(10.5f), color = p.muted))
                }
            }
            Chevron()
        }
    }
}

/** مربع أيقونة الصف: 32×32، نصف قطره `--r-chip`، خلفية أكسنت 14٪، الأيقونة بلون الأكسنت. */
@Composable
private fun RowIcon(skin: Skin, radii: Radii) {
    val p = LocalPalette.current
    Box(
        Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(radii.chip))
            .background(p.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconFor(skin, R.drawable.ic_out_settings, R.drawable.ic_fill_settings, R.drawable.ic_two_settings)),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            colorFilter = ColorFilter.tint(p.primary)
        )
    }
}

/** أيقونة صف رابط بمجموعة الأيقونات اللي الثيم مختارها. */
@Composable
private fun LinkIcon(skin: Skin, radii: Radii, outline: Int, filled: Int, twoTone: Int) {
    val p = LocalPalette.current
    Box(
        Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(radii.chip))
            .background(p.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconFor(skin, outline, filled, twoTone)),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            colorFilter = ColorFilter.tint(p.primary)
        )
    }
}

/** مجموعة الأيقونات من الثيم: مفرّغة / مليانة / خطّين. */
internal fun iconFor(skin: Skin, outline: Int, filled: Int, twoTone: Int): Int = when (skin.icons.set) {
    IconSet.OUTLINE -> outline
    IconSet.FILLED -> filled
    IconSet.TWO_TONE -> twoTone
}

/** عيّنات ألوان الثيم (12×12، نصف قطر 3، المسافة 3) — زي النموذج.
 *  الـ٣dp ده مقاس رسم النموذج نفسه ومفيش له توكن؛ سيبه ٣ عشان «أساسي» يفضل بالبكسل. */
@Composable
private fun Swatches() {
    val p = LocalPalette.current
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(p.primary))
        Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(p.accent))
        Box(
            Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(p.surface2)
                .border(1.dp, p.line, RoundedCornerShape(3.dp))
        )
    }
}

/** السهم (16) — مسار النموذج نفسه، بيتعكس مع اتجاه القراية. */
@Composable
private fun Chevron() {
    val p = LocalPalette.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(
        Modifier
            .size(16.dp)
            .scale(scaleX = if (rtl) -1f else 1f, scaleY = 1f)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.minDimension / 24f
            val path = Path().apply {
                moveTo(9.6f * s, 6.2f * s)
                lineTo(15.4f * s, 12f * s)
                lineTo(9.6f * s, 17.8f * s)
            }
            drawPath(
                path = path,
                color = p.muted,
                style = Stroke(width = 1.7f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * المفتاح: 40×23، نصف قطره 99، حد 1px. المقبض 17 بمسافة 2، ولما يشتغل بيبقى بلون
 * الأكسنت وبيتحرك 19 (40 − 2 − 2 − 17) — نفس أرقام النموذج، والحركة 240ms.
 */
@Composable
private fun ThemedSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val motion = LocalMotionOn.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val travel = 19.dp
    val progress by animateDpAsState(
        targetValue = if (checked) travel else 0.dp,
        animationSpec = if (motion) tween(240, easing = easingFor(skin)) else tween(1),
        label = "themed-switch"
    )
    val knobX = (if (rtl) -2.dp else 2.dp) + (if (rtl) -progress else progress)
    // حافة الحباية من التوكن (`SkinShapes.toast` = ٩٩) — نفس رقم النموذج.
    val track = RoundedCornerShape(skin.shapes.toast)
    Box(
        Modifier
            .size(width = 40.dp, height = 23.dp)
            .clip(track)
            .background(if (checked) p.primary else p.surface2)
            .border(1.dp, if (checked) p.primary else p.line, track)
            .clickable { onChange(!checked) }
    ) {
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = knobX)
                .size(17.dp)
                .shadow(1.dp, CircleShape)
                .background(if (checked) p.onFill else p.surface, CircleShape)
        )
    }
}

/**
 * شيبس اختيار صغير (نفس `.seg` في النموذج) — للاختيار التالت في الوضع الداكن.
 *
 * شفاف بحد أكسنت لما يكون مش مختار (زي `.btn-ghost`)، ومليان لما يكون مختار. المليان
 * الدايم كان بيشد العين أكتر من المفتاح اللي جنبه، والصف كله عن الوضع الداكن مش عن
 * «حسب النظام».
 */
@Composable
private fun SegChip(text: String, selected: Boolean, radii: Radii, onClick: () -> Unit) {
    val p = LocalPalette.current
    Text(
        text,
        style = TextStyle(
            fontSize = dpText(10.5f),
            fontWeight = FontWeight.Bold,
            color = if (selected) p.onFill else p.primary
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(radii.button))
            .background(if (selected) p.primary else Color.Transparent)
            .border(1.dp, if (selected) p.primary else p.primary.copy(alpha = 0.40f), RoundedCornerShape(radii.button))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

/** زر (`.btn`): حشو 10/14، نصف قطر `--r-btn`، تعبئة أكسنت وحبره. */
@Composable
private fun ThemedButton(text: String, danger: Boolean, radii: Radii, onClick: () -> Unit) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    // الزرار العادي من الثيم (`Skin.button`: تعبئة وحبر وحد). زرار الخطر بيفضل بلون
    // الخطر — التوكن بيحكي `.btn` العادي مش `.btn-danger`.
    val b = skin.button
    val shape = RoundedCornerShape(radii.button)
    val fill = if (danger) p.danger else (b?.bg ?: p.primary)
    val ink = if (danger) p.onFill else (b?.ink ?: p.onFill)
    Text(
        text,
        style = TextStyle(fontSize = dpText(12.5f), fontWeight = FontWeight.Bold, color = ink),
        modifier = Modifier
            .clip(shape)
            .background(fill)
            .then(
                if (!danger && b?.border != null)
                    Modifier.border(skin.shapes.borderWidth, b.border, shape) else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    )
}

// =====================================================================================
// كروت كتبتها هنا (ملهاش Composable قديم بيتنادى)
// =====================================================================================

/**
 * «حسابي» — الشاشة القديمة كانت بترسمه inline جوه `SettingsPage` (سطور 118–146)،
 * فمفيش Composable بيتنادى. مفيش فيه منطق: بيقرا `state.identity` وبينادي
 * `state.open`/`state.signOut` بس — نفس النصوص ونفس الشروط بالحرف.
 */
@Composable
private fun AccountCard(state: AppState, skin: Skin, radii: Radii) {
    val p = LocalPalette.current
    ThemedCard(skin, radii) {
        Column(Modifier.fillMaxWidth().padding(top = 11.dp)) {
            Text(
                "حسابي",
                style = TextStyle(fontSize = dpText(12.5f), fontWeight = FontWeight.Bold, color = p.text)
            )
        }
        when (val id = state.identity) {
            is IdentityState.Ready -> {
                ValueRow("مين داخل", id.email.ifBlank { id.uid })
                ValueRow("الدور", if (id.role == Role.ADMIN) "مدير" else "مساعد")
                SettingRow(last = true) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "انت",
                            style = TextStyle(fontSize = dpText(10.5f), fontWeight = FontWeight.Bold, color = p.onFill),
                            modifier = Modifier
                                .clip(RoundedCornerShape(skin.shapes.toast))
                                .background(p.primary)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                        Text(
                            "الحساب ده هو اللي التطبيق بيكتب باسمه.",
                            style = TextStyle(fontSize = dpText(10.5f), color = p.muted)
                        )
                    }
                }
            }
            is IdentityState.Inactive -> {
                ValueRow("مين داخل", id.email)
                SettingRow(last = false) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "موقوف",
                            style = TextStyle(fontSize = dpText(10.5f), fontWeight = FontWeight.Bold, color = p.danger),
                            modifier = Modifier
                                .clip(RoundedCornerShape(skin.shapes.toast))
                                .background(p.dangerWeak)
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                NoteRow("حسابك لسه مش مفعّل. كلّم الدكتور يفعّله من الإعدادات ← المستخدمين والصلاحيات.")
                SignOutRow(state, radii)
            }
            is IdentityState.Failed -> {
                NoteRow("مش قادر أتأكد من حسابك: " + id.cause)
                SignOutRow(state, radii)
            }
            IdentityState.SignedOut -> {
                NoteRow("مفيش حساب داخل.")
                SignOutRow(state, radii)
            }
            IdentityState.Unknown -> {
                NoteRow("بنتأكد من حسابك…")
                SignOutRow(state, radii)
            }
        }
    }
}

@Composable
private fun NoteRow(text: String) {
    val p = LocalPalette.current
    SettingRow(last = false) {
        Text(
            text,
            style = TextStyle(fontSize = dpText(10.5f), color = p.muted),
            modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp)
        )
    }
}

/** زرّين «جرّب تاني» و«تسجيل الخروج» — نفس اللي الشاشة القديمة بتعرضه لما الحساب مش جاهز. */
@Composable
private fun SignOutRow(state: AppState, radii: Radii) {
    SettingRow(last = true) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemedButton("جرّب تاني", danger = false, radii = radii) { state.open(Route.Home) }
            ThemedButton("تسجيل الخروج", danger = true, radii = radii) { state.signOut() }
        }
    }
}

/**
 * قسم محتاج صلاحية: بيقول السبب وجنبه الزرار اللي بيصلّحه — ممنوع يختفي
 * (نفس `AdminSectionReason` القديمة، بشكل الثيم).
 */
@Composable
private fun ReasonCard(skin: Skin, radii: Radii, title: String, body: String?, state: AppState) {
    val p = LocalPalette.current
    ThemedCard(skin, radii) {
        Column(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title,
                style = TextStyle(fontSize = dpText(12.5f), fontWeight = FontWeight.Bold, color = p.text)
            )
            Text(
                body ?: ("الحساب ده مش مسموح له بـ«" + title + "». الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات."),
                style = TextStyle(fontSize = dpText(10.5f), color = p.muted)
            )
            ThemedButton("روح للرئيسية", danger = false, radii = radii) { state.open(Route.Home) }
        }
    }
}

/**
 * «منطقة خطر» — نفس الوظيفة اللي في الشاشة القديمة بالحرف: زرار، تأكيد، تأكيد تاني،
 * وبعدها `SettingsStore.clearLocal`. البيانات على السحابة مابتتمسحش.
 */
@Composable
private fun DangerCard(state: AppState, skin: Skin, radii: Radii) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    var step by remember { mutableStateOf(0) }

    // حد منطقة الخطر: سُمك الثيم نفسه (`SkinShapes.borderWidth`)، واللون خطر.
    ThemedCard(skin, radii, borderColor = p.danger) {
        Column(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "منطقة خطر",
                style = TextStyle(fontSize = dpText(12.5f), fontWeight = FontWeight.Bold, color = p.danger)
            )
            Text(
                "مسح البيانات من الجهاز ده (المرضى، الحجوزات، الحسابات). البيانات على السحابة مش هتتمسح.",
                style = TextStyle(fontSize = dpText(10.5f), color = p.muted)
            )
            ThemedButton("مسح البيانات من الجهاز ده", danger = true, radii = radii) { step = 1 }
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
                val cleared = SettingsStore.clearLocal(ctx, state)
                com.drbadr.myclinic.ui.FloatToast.show(
                    ctx,
                    if (cleared) "اتمسح من الجهاز — السحابة زي ما هي"
                    else "كاش العيادة ممسحش — اقفل التطبيق وافتحه وجرّب تاني"
                )
            }) { Text("مسح", color = p.danger) }
        },
        dismissButton = { TextButton(onClick = { step = 0 }) { Text("إلغاء") } }
    )
}

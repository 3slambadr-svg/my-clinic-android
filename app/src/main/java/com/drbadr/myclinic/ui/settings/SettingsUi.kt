package com.drbadr.myclinic.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.WeightBold
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.Skins
import com.drbadr.myclinic.ui.skins.skinClickable
import com.drbadr.myclinic.ui.themed.skinButtonShadow

/**
 * أدوات الشكل لشاشات الإعدادات والإشعارات والدخول.
 *
 * **الثيم الافتراضي بالحرف زي قبل الثيمات**: كارت (سطح + حد رفيع + نصف قطر 16 + حشو 16)،
 * عنوان سطر، شرح سطر واحد، شيب صغير. الأرقام دي هي اللي كانت مكتوبة هنا، ومحدش شايلها.
 *
 * **أي ثيم تاني** بياخد نفس نظام الرئيسية والمدفوعات: الحواف من `SkinShapes`
 * (`card`/`button`/`chip`)، سُمك الحد من `SkinShapes.borderWidth`، لونه من
 * `hairline`/`hairlineDark`، سطح الكارت من `CardStyle` + `Skin.cardFillAlpha`،
 * الظل من `Skin.cardShadow` (بالإزاحة لو `CardStyle.HARD`)، وخط الإضاءة العلوي
 * من `SkinGlass.cardTopLine`، وأزرار/شيبس من `Skin.button`/`ghostButton`.
 *
 * البوابة هي نفس بوابة الشاشات المتثيمة (`skin.id != Skins.DEFAULT_ID`)، فالشكل
 * الافتراضي مابيتغيّرش ولا بكسل — وده اللي بيخلي الشاشات القديمة (اللي بتقرا
 * الأدوات دي) تفضل زي ما هي.
 */

/** الوضع الليلي من اللوحة نفسها — نفس علامة الشاشات المتثيمة (٠٫٣٥ سطوع). */
private fun nightOf(p: Palette): Boolean = p.bg.luminance() < 0.35f

/** حد الشعرة: من الثيم، ولو الثيم ماقالش — خط اللوحة. */
private fun hairOf(skin: Skin, p: Palette, dark: Boolean): Color =
    (if (dark) skin.shapes.hairlineDark ?: skin.shapes.hairline else skin.shapes.hairline) ?: p.line

/** خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`) — `null` = مفيش. */
private fun Modifier.cardTopLine(skin: Skin): Modifier {
    val ink = skin.glass.cardTopLine ?: return this
    return drawBehind {
        drawRect(color = ink, topLeft = Offset.Zero, size = Size(size.width, 1.dp.toPx()))
    }
}

/** أي ثيم غير الافتراضي = الشكل المتثيم. الأساسي مابيتلمسش. */
private fun themedNow(skin: Skin): Boolean = skin.id != Skins.DEFAULT_ID

/**
 * مقاس نص جوه كروت الإعدادات.
 *
 * الثيم الافتراضي بيفضل على [TS] بالحرف (sp، بيتكبّر مع خط الموبايل زي الشاشات القديمة
 * اللي حواليه). أي ثيم تاني بيقيس بالـdp زي الشاشات المتثيمة (`dpText` في
 * `ThemedSettingsScreen` وغيره): 1dp = 1px على 390dp، والخط مايكبرش لوحده — وإلا نص
 * الإعدادات بيكبر ونص الرئيسية لأ على نفس الموبايل، وده بيبان مكسور.
 *
 * **على fontScale = 1 مفيش فرق ولا بكسل**: `dp.toSp()` بيقسم على `fontScale`،
 * فـ14dp = 14sp بالظبط (الاختبار `SettingsTextScaleTest` بيثبت الرقم ده).
 */
@Composable
internal fun cardText(size: TextUnit): TextUnit =
    if (LocalSkin.current.id == Skins.DEFAULT_ID) size
    else with(LocalDensity.current) { size.value.dp.toSp() }

/** مقاس بالـdp كنص — نفس قاعدة الشاشات المتثيمة. */
@Composable
private fun dpText(px: Float): TextUnit = with(LocalDensity.current) { px.dp.toSp() }

@Composable
fun SettingsCard(
    border: Color? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    // الأساسي: نفس الكارت القديم بالحرف (سطح صريح، 16، حد 1، حشو 16).
    if (!themedNow(skin)) {
        Column(
            modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .background(p.surface, RoundedCornerShape(16.dp))
                .border(1.dp, border ?: p.line, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
        return
    }
    val dark = nightOf(p)
    val shape = RoundedCornerShape(skin.shapes.card)
    val bw = skin.shapes.borderWidth
    val line = border ?: hairOf(skin, p, dark)
    // الزجاجي بيبان زجاج بس لو السطح شفاف شوية في الليل؛ المسطّح والصلب سطح مصمت.
    val fill = when (skin.cardStyle) {
        CardStyle.GLASS -> if (dark) p.surface.copy(alpha = p.surface.alpha * skin.cardFillAlpha) else p.surface
        else -> p.surface
    }
    val sh = skin.cardShadow
    val hard = sh != null && skin.cardStyle == CardStyle.HARD
    // الحشو الخارجي صفر: الشاشة المتثيمة بتحط حشو جسمها بنفسها (`SkinShapes.body*`)،
    // فحشو زيادة هنا بيخلي الكارت أضيق من كروت الرئيسية والمدفوعات.
    val card: @Composable () -> Unit = {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(fill)
                .cardTopLine(skin)
                .border(bw, line, shape)
                .padding(skin.shapes.cardPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) { content() }
    }
    // **النص اللي مالوش مقاس صريح كمان بالـdp تحت الثيم.** أي `Text` من غير `style`
    // بياخد `LocalTextStyle` (المتن 14sp) — فلو سبناه sp كان هيكبر لوحده وسط كارت
    // كل نصه بالـdp. الأساسي مابيتغيّرش.
    val body: @Composable () -> Unit = {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(fontSize = dpText(14f)),
            content = card
        )
    }
    if (hard && sh != null) {
        // ظل صلب بإزاحة (زي «جريء»): مستطيل بلون الظل متزح بمقدار الثيم، من غير تمويه.
        val offX = sh.offsetX.dp
        val offY = sh.offsetY.dp
        Box(modifier.fillMaxWidth().padding(end = offX, bottom = offY)) {
            Box(Modifier.matchParentSize().offset(offX, offY).background(sh.color, shape))
            body()
        }
    } else {
        Box(
            modifier
                .fillMaxWidth()
                .then(
                    if (sh != null) Modifier.shadow(
                        elevation = sh.blur.dp,
                        shape = shape,
                        clip = false,
                        ambientColor = sh.color,
                        spotColor = sh.color
                    ) else Modifier
                )
        ) { body() }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = TextStyle(fontSize = cardText(TS.cardHeading), fontWeight = WeightBold, color = LocalPalette.current.text))
}

@Composable
fun CardHint(text: String) {
    Text(
        text,
        style = TextStyle(fontSize = cardText(TS.secondary), color = LocalPalette.current.muted)
    )
}

@Composable
fun CardBody(text: String) {
    Text(
        text,
        style = TextStyle(fontSize = cardText(TS.body), color = LocalPalette.current.text)
    )
}

@Composable
fun Pill(text: String, bg: Color, fg: Color) {
    val skin = LocalSkin.current
    val radius = if (themedNow(skin)) skin.shapes.chip else 20.dp
    Text(
        text,
        style = TextStyle(fontSize = cardText(TS.pill), fontWeight = FontWeight.Bold, color = fg),
        modifier = Modifier
            .background(bg, RoundedCornerShape(radius))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

/** زر أساسي بعرض المحتوى. الافتراضي من القديم: تعبئة تركوازي، نص أبيض، نصف قطر 12. */
@Composable
fun PrimaryBtn(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    if (!themedNow(skin)) {
        Text(
            text,
            style = TextStyle(fontSize = cardText(TS.button), fontWeight = FontWeight.Bold, color = p.onFill),
            modifier = Modifier
                .background(if (enabled) p.primary else p.line, RoundedCornerShape(12.dp))
                .skinClickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
        return
    }
    // الزرار من الثيم: تعبئته وحبره وحده وظله (`Skin.button`) — زي شاشة المدفوعات.
    val btn = skin.button
    val shape = RoundedCornerShape(skin.shapes.button)
    val hard = skin.cardStyle == CardStyle.HARD
    val fill = if (!enabled) p.surface2 else btn?.bg ?: p.primary
    val ink = if (!enabled) p.muted else btn?.ink ?: p.onFill
    val edge = btn?.border ?: if (hard) p.text else Color.Transparent
    Text(
        text,
        style = TextStyle(fontSize = cardText(TS.button), fontWeight = FontWeight.Bold, color = ink),
        modifier = Modifier
            .skinButtonShadow(if (enabled) btn else null, shape)
            .clip(shape)
            .background(fill)
            .border(skin.shapes.borderWidth, edge, shape)
            .skinClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    )
}

/** زر ثانوي: سطح + حد. */
@Composable
fun GhostBtn(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    if (!themedNow(skin)) {
        Text(
            text,
            style = TextStyle(
                fontSize = cardText(TS.button),
                fontWeight = FontWeight.Bold,
                color = if (enabled) p.primaryDark else p.muted
            ),
            modifier = Modifier
                .background(p.surface, RoundedCornerShape(12.dp))
                .border(1.dp, p.line, RoundedCornerShape(12.dp))
                .skinClickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 9.dp)
        )
        return
    }
    // الزرار الشبح: توكنه في الثيم (`.btn-ghost` في النموذج)، وإلا حساب البالِت.
    val ghost = skin.ghostButton
    val shape = RoundedCornerShape(skin.shapes.button)
    val fill = ghost?.bg ?: p.surface
    val ink = if (enabled) ghost?.ink ?: p.primaryDark else p.muted
    val edge = ghost?.border ?: p.line
    Text(
        text,
        style = TextStyle(fontSize = cardText(TS.button), fontWeight = FontWeight.Bold, color = ink),
        modifier = Modifier
            .clip(shape)
            .background(fill)
            .border(skin.shapes.borderWidth, edge, shape)
            .skinClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    )
}

/** زر خطر: أحمر، للتأكيد النهائي بس. */
@Composable
fun DangerBtn(text: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val shape = RoundedCornerShape(if (themedNow(skin)) skin.shapes.button else 12.dp)
    Text(
        text,
        style = TextStyle(fontSize = cardText(TS.button), fontWeight = FontWeight.Bold, color = p.onFill),
        modifier = Modifier
            .clip(shape)
            .background(p.danger, shape)
            .skinClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    )
}

/** شريحة اختيار صغيرة (المظهر / شكل الحركة): مش كارت، نص صغير جوه حاجة صغيرة. */
@Composable
fun SegBtn(text: String, selected: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val themed = themedNow(skin)
    val radius = if (themed) skin.shapes.chip else 10.dp
    val shape = RoundedCornerShape(radius)
    Text(
        text,
        style = TextStyle(
            fontSize = cardText(TS.secondary),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (enabled && selected) p.primaryDark else p.muted
        ),
        modifier = Modifier
            .background(if (enabled && selected) p.primaryWeak else p.surface2, shape)
            .border(if (themed) skin.shapes.borderWidth else 1.dp, if (enabled && selected) p.primary else p.line, shape)
            .skinClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
    )
}

@Composable
fun Field(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = TextStyle(fontSize = cardText(TS.fieldLabel))) },
        singleLine = singleLine,
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun RowDivider() {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    if (!themedNow(skin)) {
        HorizontalDivider(color = p.line, thickness = 1.dp)
    } else {
        HorizontalDivider(
            color = hairOf(skin, p, nightOf(p)),
            thickness = skin.shapes.borderWidth
        )
    }
    Spacer(Modifier.height(2.dp))
}

@Composable
fun HeadRow(title: String, trailing: @Composable (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            title,
            style = TextStyle(fontSize = cardText(TS.cardHeading), fontWeight = WeightBold, color = LocalPalette.current.text),
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}

@Composable
fun Line(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = TextStyle(fontSize = cardText(TS.secondary), color = LocalPalette.current.muted))
        Text(
            value,
            style = TextStyle(fontSize = cardText(TS.secondary), fontWeight = WeightBold, color = LocalPalette.current.text)
        )
    }
}

@Composable
fun BodyText(text: String, color: Color = LocalPalette.current.text) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontSize = cardText(MaterialTheme.typography.bodyMedium.fontSize),
            color = color
        )
    )
}

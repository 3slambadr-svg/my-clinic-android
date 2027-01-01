package com.drbadr.myclinic.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.WeightBold
import com.drbadr.myclinic.ui.skins.skinClickable

/**
 * أدوات الشكل لشاشات الإعدادات والإشعارات والدخول — نفس مقاسات التطبيق القديم:
 * كارت (سطح + حد رفيع + نصف قطر 16 + حشو 16)، عنوان سطر، شرح سطر واحد، شيب صغير.
 * الملف ده بيتكتب مرة واحدة عشان التلات شاشات ما يختلفوش في الشكل.
 */

@Composable
fun SettingsCard(
    border: Color? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalPalette.current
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
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = TextStyle(fontSize = TS.cardHeading, fontWeight = WeightBold, color = LocalPalette.current.text))
}

@Composable
fun CardHint(text: String) {
    Text(
        text,
        style = TextStyle(fontSize = TS.secondary, color = LocalPalette.current.muted)
    )
}

@Composable
fun CardBody(text: String) {
    Text(
        text,
        style = TextStyle(fontSize = TS.body, color = LocalPalette.current.text)
    )
}

@Composable
fun Pill(text: String, bg: Color, fg: Color) {
    Text(
        text,
        style = TextStyle(fontSize = TS.pill, fontWeight = FontWeight.Bold, color = fg),
        modifier = Modifier
            .background(bg, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}

/** زر أساسي بعرض المحتوى. الشكل من القديم: تعبئة تركوازي، نص أبيض، نصف قطر 12. */
@Composable
fun PrimaryBtn(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    Text(
        text,
        style = TextStyle(fontSize = TS.button, fontWeight = FontWeight.Bold, color = p.onFill),
        modifier = Modifier
            .background(if (enabled) p.primary else p.line, RoundedCornerShape(12.dp))
            .skinClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    )
}

/** زر ثانوي: سطح + حد. */
@Composable
fun GhostBtn(text: String, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    Text(
        text,
        style = TextStyle(
            fontSize = TS.button,
            fontWeight = FontWeight.Bold,
            color = if (enabled) p.primaryDark else p.muted
        ),
        modifier = Modifier
            .background(p.surface, RoundedCornerShape(12.dp))
            .border(1.dp, p.line, RoundedCornerShape(12.dp))
            .skinClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    )
}

/** زر خطر: أحمر، للتأكيد النهائي بس. */
@Composable
fun DangerBtn(text: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    Text(
        text,
        style = TextStyle(fontSize = TS.button, fontWeight = FontWeight.Bold, color = p.onFill),
        modifier = Modifier
            .background(p.danger, RoundedCornerShape(12.dp))
            .skinClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    )
}

/** شريحة اختيار صغيرة (المظهر / شكل الحركة): مش كارت، نص صغير جوه حاجة صغيرة. */
@Composable
fun SegBtn(text: String, selected: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    val p = LocalPalette.current
    Text(
        text,
        style = TextStyle(
            fontSize = TS.secondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (enabled && selected) p.primaryDark else p.muted
        ),
        modifier = Modifier
            .background(if (enabled && selected) p.primaryWeak else p.surface2, RoundedCornerShape(10.dp))
            .border(1.dp, if (enabled && selected) p.primary else p.line, RoundedCornerShape(10.dp))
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
        label = { Text(label, style = TextStyle(fontSize = TS.fieldLabel)) },
        singleLine = singleLine,
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun RowDivider() {
    val p = LocalPalette.current
    HorizontalDivider(color = p.line, thickness = 1.dp)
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
            style = TextStyle(fontSize = TS.cardHeading, fontWeight = WeightBold, color = LocalPalette.current.text),
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}

@Composable
fun Line(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = TextStyle(fontSize = TS.secondary, color = LocalPalette.current.muted))
        Text(
            value,
            style = TextStyle(fontSize = TS.secondary, fontWeight = WeightBold, color = LocalPalette.current.text)
        )
    }
}

@Composable
fun BodyText(text: String, color: Color = LocalPalette.current.text) {
    Text(text, style = MaterialTheme.typography.bodyMedium.copy(color = color))
}

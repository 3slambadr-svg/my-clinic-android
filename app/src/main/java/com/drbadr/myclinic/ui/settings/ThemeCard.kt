package com.drbadr.myclinic.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.skins.LocalShapes
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.Skins
import com.drbadr.myclinic.ui.skins.skinClickable

/**
 * كارت «الثيم» — آخر الإعدادات قبل «منطقة خطر».
 *
 * أسماء بس: مفيش شرح ولا جملة تحت أي اسم (قرار الدكتور). كل ثيم بيتعرض بثلاث
 * دوائر من ألوانه (أساسي، أكسنت، خلفية) بالنمط اللي التطبيق شغال بيه دلوقتي —
 * فلو الجهاز ليلي بتشوف ألوان الثيم الليلية، ولو نهاري بتشوف النهارية.
 *
 * الاختيار بيتحفظ على الجهاز بمفتاح `theme_skin` (AppState.skinId)، والافتراضي
 * `default` = التطبيق الحالي زي ما هو.
 */
@Composable
fun ThemeCard(state: AppState) {
    val p = LocalPalette.current
    val dark = p.bg.luminance() < 0.35f
    val chip = LocalShapes.current.chip
    SettingsCard {
        SectionTitle("الثيم")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Skins.ALL.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { skin ->
                        SkinChoice(
                            modifier = Modifier.weight(1f),
                            skin = skin,
                            dark = dark,
                            selected = skin.id == state.skinId,
                            shape = chip
                        ) { state.skinId = skin.id }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SkinChoice(
    modifier: Modifier = Modifier,
    skin: Skin,
    dark: Boolean,
    selected: Boolean,
    shape: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    val current = LocalSkin.current
    val themed = current.id != Skins.DEFAULT_ID
    val palette = if (dark) skin.dark else skin.light
    val r = RoundedCornerShape(shape)
    // أي ثيم غير الافتراضي: سُمك الحد من الثيم (`SkinShapes.borderWidth`) وحلقة
    // الاختيار بالأكسنت زي منتقي الثيمات المتثيم — الأساسي بيفضل 1 / 1.5 زي ما كان.
    val edge = if (themed) current.shapes.borderWidth else if (selected) 1.5.dp else 1.dp
    val edgeColor = when {
        selected && themed -> p.accent
        selected -> p.primary
        else -> p.line
    }
    Column(
        modifier
            .clip(r)
            .background(if (selected) p.primaryWeak else p.surface2)
            .border(edge, edgeColor, r)
            .skinClickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(palette.primary, palette.accent, palette.bg).forEach { c ->
                Box(
                    Modifier
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(1.dp, p.line, CircleShape)
                )
            }
        }
        Text(
            skin.label,
            style = TextStyle(
                fontSize = cardText(TS.secondary),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) p.primaryDark else p.text
            ),
            maxLines = 1
        )
    }
}

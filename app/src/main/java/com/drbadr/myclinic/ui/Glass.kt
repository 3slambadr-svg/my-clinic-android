package com.drbadr.myclinic.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * الزجاج: طبقة مظهر، مش إعادة بناء.
 *
 * الترتيب اللي بيقرا كزجاج من غير ما نلمس ترتيب الشاشات ولا محتواها:
 *   1. خلفية ناعمة (تدرّج + بقعتين لونيتين) — الضباب الحقيقي عليها.
 *   2. الألواح فوقها شفافة بحد شعري رفيع.
 *
 * الضباب الحقيقي (RenderEffect) موجود من أندرويد 12. تحته بنستخدم نفس التدرّج الشفاف
 * والحد الشعري، والفرق في نعومة الخلفية مش في قراية النص — والبديل ده مابيكلفش حاجة
 * في الفريم، عشان الأجهزة القديمة زي فيفو V19 متتهزش.
 */
@Composable
fun GlassBackdrop(content: @Composable BoxScope.() -> Unit) {
    val p = LocalPalette.current
    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(p.bg, p.surface2, p.bg))
        )
    ) {
        // البقعتين: بيدّوا اللوح الشفاف حاجة يبان من وراها. من غيرهم الشفافية بتقرا
        // كلون مسطح ومش زجاج.
        // الليل مش نهار مقلوب: على الغامق البقع بتبقى دخانية دافية (عنبري) وعلى الفاتح
        // بيضاء بلمسة تركواز — نفس اللي في الفيديوين، والفرق في الإضاءة مش في الشكل.
        val dark = p.bg.luminance() < 0.35f
        val soft = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(72.dp) else Modifier
        Box(Modifier.fillMaxSize().then(soft)) {
            Box(
                Modifier.fillMaxWidth(0.95f).height(300.dp).offset(y = 40.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(p.primary.copy(alpha = if (dark) 0.20f else 0.30f), Color.Transparent)
                        ), RoundedCornerShape(50)
                    )
            )
            Box(
                Modifier.fillMaxWidth(0.85f).height(260.dp).align(Alignment.BottomEnd)
                    .offset(y = (-60).dp)
                    .background(
                        Brush.radialGradient(
                            listOf(p.accent.copy(alpha = if (dark) 0.34f else 0.26f), Color.Transparent)
                        ), RoundedCornerShape(50)
                    )
            )
        }
        content()
    }
}

/** لوح زجاج: تدرّج شفاف + حد شعري. نصف القطر والحد بيتحكموا من برّه. */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    tint: Color? = null,
    borderColor: Color? = null,
    topAlpha: Float = 0.86f,
    bottomAlpha: Float = 0.62f,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val base = tint ?: p.surface
    Box(
        modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(base.copy(alpha = topAlpha), base.copy(alpha = bottomAlpha))
                )
            )
            .border(0.8.dp, borderColor ?: p.line.copy(alpha = 0.55f), shape),
        content = content
    )
}

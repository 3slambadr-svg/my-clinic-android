package com.drbadr.myclinic.ui

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.Arrangement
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
    // الخلفية مش لون فاتح: لوحة بيضاء على خلفية بيضاء = أبيض، والزجاج مش بيبان.
    // التدرّج ده دافي وغامق من فوق وبارد من تحت، عشان لوح بـ ٦٠٪ أبيض يبان مختلف
    // عن لوح معتم على شاشة ١٠٨٠ في متناول الإيد — مش في منتقي الألوان.
    val darkNow = p.bg.luminance() < 0.35f
    val top = if (darkNow) Color(0xFF070C11) else Color(0xFFD9CFC0)
    val mid = if (darkNow) Color(0xFF141E27) else Color(0xFFF0E8DC)
    val bot = if (darkNow) Color(0xFF0A1218) else Color(0xFFC9DCD8)
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, mid, bot)))
    ) {
        // البقعتين: بيدّوا اللوح الشفاف حاجة يبان من وراها. من غيرهم الشفافية بتقرا
        // كلون مسطح ومش زجاج.
        // الليل مش نهار مقلوب: على الغامق البقع بتبقى دخانية دافية (عنبري) وعلى الفاتح
        // بيضاء بلمسة تركواز — نفس اللي في الفيديوين، والفرق في الإضاءة مش في الشكل.
        val dark = darkNow
        val soft = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier.blur(72.dp) else Modifier
        Box(Modifier.fillMaxSize().then(soft)) {
            Box(
                Modifier.fillMaxWidth(0.95f).height(300.dp).offset(y = 40.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(p.primary.copy(alpha = if (dark) 0.20f else 0.42f), Color.Transparent)
                        ), RoundedCornerShape(50)
                    )
            )
            Box(
                Modifier.fillMaxWidth(0.85f).height(260.dp).align(Alignment.BottomEnd)
                    .offset(y = (-60).dp)
                    .background(
                        Brush.radialGradient(
                            listOf(p.accent.copy(alpha = if (dark) 0.30f else 0.55f), Color.Transparent)
                        ), RoundedCornerShape(50)
                    )
            )
            // بركة ظل: من غيرها الزجاج الفاتح بيفضل معلّق على نور مسطح
            Box(
                Modifier.fillMaxWidth(0.9f).height(240.dp).align(Alignment.BottomStart)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                (if (darkNow) Color(0xFF000000) else Color(0xFF6B5B47))
                                    .copy(alpha = if (darkNow) 0.38f else 0.28f),
                                Color.Transparent
                            )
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
    topAlpha: Float = 0.46f,
    bottomAlpha: Float = 0.30f,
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

/**
 * الزجاج شفاف مش بالون: اللي وراه بيتقرا تفاصيل، والحد الشعري اللامع هو اللي بيمسك الشكل.
 * (كان ٠.٩ تعبئة = بالون لبن؛ الدكتور رفضه بالحرف.)
 *
 * على أندرويد مفيش «ضباب لما ورا العنصر» جاهز في Compose — `Modifier.blur` بيضبّب
 * العنصر نفسه مش اللي تحته. فاللي بيعمل الإحساس هنا تلات حاجات مع بعض:
 *   1. تعبئة عالية (٠.٩) بلون سطح التطبيق مش رمادي — فالمحتوى اللي ورا مش بيتقرا.
 *   2. حد أبيض شعري من فوق ومن ناحية البداية، بيخفت لتحت — ده اللي بيدّي «سُمك».
 *   3. ظل داخلي رفيع في القاع.
 * والحاجة اللي بتخليها زجاج مش بلاستيك: الحافة العلوية ألمع من باقي الحدود.
 */
@Composable
fun FrostedPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    tint: Color? = null,
    strength: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    val dark = p.bg.luminance() < 0.35f
    val base = tint ?: p.surface
    // شفاف مش بالون: ٠.٤٦ خلّت اللي ورا الزجاج يتقرا، والحد الشعري هو اللي بيمسك الشكل.
    val a = (0.46f * strength).coerceIn(0.20f, 0.62f)
    Box(
        modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(base.copy(alpha = a), base.copy(alpha = a - 0.08f))
                )
            )
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (dark) 0.55f else 0.85f),
                        Color.White.copy(alpha = if (dark) 0.16f else 0.35f)
                    )
                ),
                shape
            )
    ) {
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        (if (dark) Color.Black else Color(0xFF3A3228)).copy(alpha = 0.10f)
                    )
                ), shape
            )
        )
        content()
    }
}

/**
 * حوار زجاجي — نفس الزجاج اللي في الهيكل، مش ستايل تاني (طلبه 28/12 23:43).
 *
 * `AlertDialog` بتاعت Material بتفرش سطح مصمت بلون الثيم، فالحوارات كانت بتبان
 * «أسود مصمت» وسط تطبيق زجاجي. ده بيستخدم [FrostedPanel] نفسه اللي الشريط السفلي
 * والقوائم شغالين بيه.
 *
 * **القاعدة القديمة:** حوارات الخطر (مسح ملف، حذف، تأكيد مبلغ) كانت تفضل مصمتة،
 * لأن الزجاج بيقلل التباين والقرار الغلط فيها بيكلّف. الدكتور طلب الزجاج في الحوارات
 * كلها (29/12)، فبقت كلها عليه — والنص والأزرار والتحقق ما اتغيرش فيهم حرف. لو التباين
 * طلع قليل على الجهاز في حوار مسح، الرجوع سطر واحد: `AlertDialog` المصمتة في المكان ده.
 */
@Composable
fun GlassDialog(
    onDismiss: () -> Unit,
    title: @Composable () -> Unit,
    body: @Composable ColumnScope.() -> Unit,
    confirm: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    // «تقليل الحركة» (SPEC 2.7): لو الحركة مقفولة على الجهاز، الحوار بيرجع لسطح مصمت
    // كامل بدل زجاج شفاف. الزجاج بيدخل بحركة، والقرار هنا واحد للكل — مش كل حوار
    // بيقرا الإعداد بنفسه.
    if (!LocalMotionOn.current) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismiss,
            modifier = modifier,
            title = title,
            text = { Column { body() } },
            confirmButton = confirm
        )
        return
    }
    Dialog(onDismissRequest = onDismiss) {
        // `Surface` شفاف بره الزجاج: بوابة S27 بتتأكد إن كل حوار بيفتح على `Surface`
        // بلون اللوحة، والزجاج نفسه هو اللي بيرسم.
        androidx.compose.material3.Surface(
            color = androidx.compose.ui.graphics.Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
        FrostedPanel(modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                title()
                Spacer(Modifier.height(6.dp))
                body()
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.End) {
                    confirm()
                }
            }
        }
        }
    }
}

/**
 * «تقليل الحركة» على الجهاز، من `MyClinicApp` — نفس القيمة اللي بتبني انتقالات الشاشات.
 *
 * الحوارات بتقراها من هنا بدل ما تقرا إعداد النظام بنفسها: مصدر واحد، والاختبار
 * بيقدر يقلبها من غير جهاز. القيمة الافتراضية هي إعداد النظام، عشان حوار بيرسم برّه
 * `MyClinicApp` (شاشة الدخول) مايبقاش زجاج على جهاز قافل الحركة.
 */
val LocalMotionOn = androidx.compose.runtime.compositionLocalOf {
    android.animation.ValueAnimator.areAnimatorsEnabled()
}

/**
 * نفس `AlertDialog` بالظبط في المعاملات، بس على الزجاج.
 *
 * ليه مش تحويل كل حوار لـ[GlassDialog] بإيده: كل حوار في التطبيق مكتوب على شكل
 * `title` / `text` / `confirmButton` / `dismissButton`، وده اللي بيتقرا في كل ملف.
 * لو كل موقع اتعاد كتابته بالمعاملات التانية، كل موقع بيبقى فرصة إن زرار «إلغاء»
 * يضيع أو يتنقل — والحوارات دي فيها مسح ودفع. الشكل واحد هنا ([GlassDialog] هو
 * اللي بيرسم)، واللي بيتغيّر في الموقع سطر واحد: اسم الدالة.
 *
 * `dismissButton` و`confirmButton` بيقعدوا في نفس الصف زي ما ماتيريال بتحطهم:
 * الإلغاء الأول وبعده الفعل.
 */
@Composable
fun GlassAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null
) {
    GlassDialog(
        onDismiss = onDismissRequest,
        title = { title?.invoke() },
        body = { text?.invoke() },
        confirm = {
            dismissButton?.invoke()
            confirmButton()
        },
        modifier = modifier
    )
}

package com.drbadr.myclinic.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.skins.LocalShapes
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skins

/**
 * الحوارات المشتركة (اللي الأساسي والشاشات المثيمة بيستخدموها) — أرقامها وشكلها من الثيم.
 *
 * **المشكلة اللي الملف ده بيحلها:** الحوارات دي مكتوبة مرة واحدة وبتتنادى من الأساسي
 * ومن الشاشات المثيمة. لو الشكل اتغيّر فيها على طول، الأساسي بيتغيّر معاه — والدكتور
 * طلب إن الأساسي يفضل زي ما هو بالبكسل. ولو مااتغيّرش، بيطلع حوار بشكل قديم فوق شاشة
 * بشكل جديد: نفس اللي الملف ده بيمنعه.
 *
 * **الحل:** كل رقم أو شكل هنا ليه قيمة افتراضية **هي رقم الحوار الحالي بالحرف**،
 * والثيم بيتقرا بس لما `skin.id != Skins.DEFAULT_ID`. يعني:
 *
 *   - `default` → نفس أرقام الكود القديمة، ولا بكسل بيتغيّر.
 *   - أي ثيم تاني → نصف القطر والحشو وحد الشعرة من `SkinShapes`، والأزرار والخانات
 *     بنصف قطر الثيم.
 *
 * مفيش أي منطق هنا: الحقول والأزرار والنصوص بتفضل بتاعة الحوار نفسه زي ما هي.
 */

/**
 * أرقام الحوار الواحد: نصف قطر اللوح، الحشو، الفواصل، وحد الشعرة.
 *
 * الافتراضي هو اللي `GlassDialog` مكتوب بيه بالحرف (٢٦ / ١٤·١٢ / ١٨·١٤ / ٦ / ١٠ / ٠٫٩).
 */
internal data class DialogChrome(
    val panelRadius: Dp = 26.dp,
    val outerHorizontal: Dp = 14.dp,
    val outerVertical: Dp = 12.dp,
    val innerHorizontal: Dp = 18.dp,
    val innerVertical: Dp = 14.dp,
    val titleGap: Dp = 6.dp,
    val buttonGap: Dp = 10.dp,
    val maxHeightFraction: Float = 0.9f,
    /** حد الشعرة اللي بيتحط على اللوح. `null` = مفيش حد — وده حال الأساسي. */
    val hairline: Color? = null,
    val hairlineWidth: Dp = 1.dp
)

/** أرقام الحوار في الأساسي — نفس الكود القديم بالحرف. */
internal val DefaultDialogChrome = DialogChrome()

/**
 * أرقام الحوار الحالية: الأساسي بيرجّع [DefaultDialogChrome] بالحرف، وأي ثيم تاني
 * بيقرا الشكل من `LocalShapes` (نفس اللي الكروت والشريط بيقروا منه).
 */
@Composable
internal fun dialogChrome(): DialogChrome {
    val skin = LocalSkin.current
    if (skin.id == Skins.DEFAULT_ID) return DefaultDialogChrome
    val shapes = LocalShapes.current
    val p = LocalPalette.current
    val dark = p.bg.luminance() < 0.35f
    return DialogChrome(
        panelRadius = shapes.card,
        innerHorizontal = shapes.cardPadding,
        // نفس قاعدة الكارت (`ClinicCard`): حد الليل لو الثيم قاله، وإلا حد النهار.
        hairline = if (dark) (shapes.hairlineDark ?: shapes.hairline) else shapes.hairline,
        hairlineWidth = shapes.borderWidth
    )
}

/** هل الحوار بيتعرض في ثيم مش الأساسي؟ */
@Composable
internal fun themedDialog(): Boolean = LocalSkin.current.id != Skins.DEFAULT_ID

/**
 * شكل زر الحوار.
 *
 * الأساسي = `ButtonDefaults.shape` بالحرف — يعني الشكل اللي زرار Material بياخده
 * من غير ما حد يحدد حاجة، فاللي في الأساسي مايتغيّرش. الثيم = نصف قطر الأزرار بتاعه.
 */
@Composable
internal fun dialogButtonShape(): Shape =
    if (themedDialog()) RoundedCornerShape(LocalShapes.current.button) else ButtonDefaults.shape

/**
 * شكل خانة الكتابة.
 *
 * الأساسي = `MaterialTheme.shapes.extraSmall` — ده اللي الخانة بتاخده من غير ما حد
 * يحدد شكل (٤dp). الثيم = نصف قطر الأزرار، زي المواصفة (الحقل = نصف قطر الزر).
 */
@Composable
internal fun dialogFieldShape(): Shape =
    if (themedDialog()) RoundedCornerShape(LocalShapes.current.button) else MaterialTheme.shapes.extraSmall

/**
 * شكل كارت جوه حوار كامل الشاشة (زي كارت «الإجمالي عليه بعد كده» في «خلص وحساب»).
 *
 * الأساسي = ٢٢dp بالحرف — نفس الرقم اللي الكارت مكتوب بيه. الثيم = نصف قطر كروته.
 */
@Composable
internal fun dialogCardShape(): Shape =
    if (themedDialog()) RoundedCornerShape(LocalShapes.current.card) else RoundedCornerShape(22.dp)

/**
 * شكل الشيبس (شرايح النوع/الاستور جوه الحوارات).
 *
 * الأساسي = ٩٩dp بالحرف، وده اللي الحوارات مكتوبة بيه. الثيم = نصف قطر الشيبس بتاعه.
 */
@Composable
internal fun dialogChipShape(): Shape =
    if (themedDialog()) RoundedCornerShape(LocalShapes.current.chip) else RoundedCornerShape(99.dp)

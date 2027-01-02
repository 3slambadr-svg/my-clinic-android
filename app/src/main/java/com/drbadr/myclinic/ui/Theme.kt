package com.drbadr.myclinic.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import com.drbadr.myclinic.ui.skins.DefaultSkin
import com.drbadr.myclinic.ui.skins.LocalMotion
import com.drbadr.myclinic.ui.skins.LocalShapes
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

/**
 * الثيم: لوحة التطبيق القديم في **كل** دور لـ Material، مش تسعة أدوار وباقيها
 * على البنفسجي الافتراضي. أي شاشة بتقرا MaterialTheme.colorScheme بتاخد لون
 * من هنا، والشاشات الجديدة تقدر تقرا [LocalPalette] مباشرة.
 */
private fun schemeFrom(p: Palette, dark: Boolean) = if (dark) darkColorScheme(
    primary = p.primary,
    onPrimary = p.onFill,
    primaryContainer = p.primaryWeak,
    onPrimaryContainer = p.primaryDark,
    inversePrimary = p.primary,
    secondary = p.accent,
    onSecondary = p.onFill,
    secondaryContainer = p.primaryWeak,
    onSecondaryContainer = p.primaryDark,
    tertiary = p.accent,
    onTertiary = p.onFill,
    tertiaryContainer = p.accentWeak,
    onTertiaryContainer = p.accent,
    background = p.bg,
    onBackground = p.text,
    surface = p.surface,
    onSurface = p.text,
    surfaceVariant = p.surface2,
    onSurfaceVariant = p.muted,
    surfaceTint = p.primary,
    inverseSurface = p.text,
    inverseOnSurface = p.surface,
    error = p.danger,
    onError = p.onFill,
    errorContainer = p.dangerWeak,
    onErrorContainer = p.danger,
    outline = p.line,
    outlineVariant = p.line,
    scrim = Color(0x73060C12),
    surfaceBright = p.surface,
    surfaceDim = p.surface2,
    surfaceContainer = p.surface,
    surfaceContainerHigh = p.surface,
    surfaceContainerHighest = p.surface2,
    surfaceContainerLow = p.surface,
    surfaceContainerLowest = p.surface
) else lightColorScheme(
    primary = p.primary,
    onPrimary = p.onFill,
    primaryContainer = p.primaryWeak,
    onPrimaryContainer = p.primaryDark,
    inversePrimary = p.primary,
    secondary = p.accent,
    onSecondary = p.onFill,
    secondaryContainer = p.primaryWeak,
    onSecondaryContainer = p.primaryDark,
    tertiary = p.accent,
    onTertiary = p.onFill,
    tertiaryContainer = p.accentWeak,
    onTertiaryContainer = p.accent,
    background = p.bg,
    onBackground = p.text,
    surface = p.surface,
    onSurface = p.text,
    surfaceVariant = p.surface2,
    onSurfaceVariant = p.muted,
    surfaceTint = p.primary,
    inverseSurface = p.text,
    inverseOnSurface = p.surface,
    error = p.danger,
    onError = p.onFill,
    errorContainer = p.dangerWeak,
    onErrorContainer = p.danger,
    outline = p.line,
    outlineVariant = p.line,
    scrim = Color(0x73060C12),
    surfaceBright = p.surface,
    surfaceDim = p.surface2,
    surfaceContainer = p.surface,
    surfaceContainerHigh = p.surface,
    surfaceContainerHighest = p.surface2,
    surfaceContainerLow = p.surface,
    surfaceContainerLowest = p.surface
)

/** الخط بمقاسات التطبيق القديم. */
/** نفس الـTypography بخط الثيم. */
private fun Typography.withFamily(f: androidx.compose.ui.text.font.FontFamily): Typography =
    Typography(
        displayLarge = displayLarge.copy(fontFamily = f), displayMedium = displayMedium.copy(fontFamily = f),
        displaySmall = displaySmall.copy(fontFamily = f), headlineLarge = headlineLarge.copy(fontFamily = f),
        headlineMedium = headlineMedium.copy(fontFamily = f), headlineSmall = headlineSmall.copy(fontFamily = f),
        titleLarge = titleLarge.copy(fontFamily = f), titleMedium = titleMedium.copy(fontFamily = f),
        titleSmall = titleSmall.copy(fontFamily = f), bodyLarge = bodyLarge.copy(fontFamily = f),
        bodyMedium = bodyMedium.copy(fontFamily = f), bodySmall = bodySmall.copy(fontFamily = f),
        labelLarge = labelLarge.copy(fontFamily = f), labelMedium = labelMedium.copy(fontFamily = f),
        labelSmall = labelSmall.copy(fontFamily = f)
    )

private val ClinicType = Typography(
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 14.sp),
    bodyMedium = TextStyle(fontSize = 12.sp),
    bodySmall = TextStyle(fontSize = 11.sp),
    labelLarge = TextStyle(fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold),
    labelSmall = TextStyle(fontSize = 10.2.sp)
)

/** مقاسات الكَتلوج لأي ثيم غير الأساسي. */
private val CatalogType = Typography(
    titleLarge = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 13.5.sp),
    bodyMedium = TextStyle(fontSize = 12.sp),
    bodySmall = TextStyle(fontSize = 11.sp),
    labelLarge = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold),
    labelSmall = TextStyle(fontSize = 10.sp)
)

@Composable
fun MyClinicTheme(
    dark: Boolean = isSystemInDarkTheme(),
    // الثيم. الافتراضي هو التطبيق الحالي بالحرف (`DefaultSkin` = LightPalette/DarkPalette)،
    // فاللي مايختارش ثيم مابيشوفش أي فرق.
    skin: Skin = DefaultSkin,
    content: @Composable () -> Unit
) {
    // التطبيق عربي من أول شاشة لآخر شاشة (SPEC 1). الاتجاه هنا مفروض، مش متسايب على لغة
    // الموبايل: من غير السطر ده، على موبايل لغته إنجليزي الشريط السفلي بيتقلب (الرئيسية
    // تبقى على الشمال بدل اليمين) وكل صف فيه عربي ورقم بيتقلب معاه.
    val palette = if (dark) skin.dark else skin.light
    val themed = skin.id != DefaultSkin.id
    SideEffect { TS.catalog = themed }
    val type = if (themed) CatalogType else ClinicType
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalPalette provides palette,
        // الثيم كله بيتوزّع من هنا مرة واحدة: اللون (LocalPalette فوق)، والشكل،
        // والحركة. أي شاشة بتقرا من التلاتة دول بتتغيّر مع الثيم من غير ما تعرف عنه حاجة.
        LocalSkin provides skin,
        LocalShapes provides skin.shapes,
        LocalMotion provides skin.motion
    ) {
        MaterialTheme(
            colorScheme = schemeFrom(palette, dark),
            // **الخط من الثيم** (`Skin.fontKey`). `null` = خط التطبيق الحالي،
            // فالأساسي مايتغيّرش.
            typography = com.drbadr.myclinic.ui.skins.SkinFonts.text(skin)
                ?.let { type.withFamily(it) } ?: type
        ) {
            // لون النص الافتراضي جوه أي Surface. Surface بيحسب contentColorFor
            // من اللون اللي اتبنى بيه، وألواننا فيها شفافية فمش بتلاقي تطابق
            // فيرجع Color.Unspecified — وساعتها الافتراضي أسود، وأي Text مش
            // بيحدد لونه بيطلع أسود على خلفية غامقة. السطر ده بيورّث لون
            // اللوحة بدل الأسود في كل الـ ٣١ Surface في التطبيق.
            CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides palette.text,
                content = content
            )
        }
    }
}

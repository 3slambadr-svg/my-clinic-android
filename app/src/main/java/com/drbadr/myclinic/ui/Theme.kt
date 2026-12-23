package com.drbadr.myclinic.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp

// بالِت الصفحة: تركوازي غامق + ذهبي اللوجو + أسود.
val Teal = Color(0xFF0D9488)
val TealDark = Color(0xFF0B6E64)
val Gold = Color(0xFFD4A017)
val Ink = Color(0xFF0B0B0B)
val Paper = Color(0xFFF7F7F5)

private val LightScheme = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    secondary = Gold,
    onSecondary = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    error = Color(0xFFB3261E)
)

private val DarkScheme = darkColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    secondary = Gold,
    onSecondary = Ink,
    background = Ink,
    onBackground = Color(0xFFEDEDED),
    surface = Color(0xFF151515),
    onSurface = Color(0xFFEDEDED),
    error = Color(0xFFF2B8B5)
)

/** خط أكبر من المعتاد — الدكتور بيقرأ من الموبايل في العيادة. */
private val BigType = Typography(
    bodyLarge = TextStyle(fontSize = 18.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.SemiBold),
    labelLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
)

@Composable
fun MyClinicTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    // التطبيق عربي من أول شاشة لآخر شاشة (SPEC 1). الاتجاه هنا مفروض، مش متسايب على لغة
    // الموبايل: من غير السطر ده، على موبايل لغته إنجليزي الشريط السفلي بيتقلب (الرئيسية
    // تبقى على الشمال بدل اليمين) وكل صف فيه عربي ورقم بيتقلب معاه. الراوتر اللي شغّل
    // الـ gate لغته إنجليزي، فالشريط ظهر مقلوب هناك قبل ما يظهر على موبايله.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = if (dark) DarkScheme else LightScheme,
            typography = BigType,
            content = content
        )
    }
}

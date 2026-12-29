package com.drbadr.myclinic.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat

/**
 * أيقونات شريط الحالة وشريط التنقل تتبع **وضع التطبيق**، مش الثيم الثابت.
 *
 * ليه: التطبيق targetSdk 35، وعلى أندرويد 15 الـedge-to-edge مفروض و`statusBarColor`
 * و`navigationBarColor` بقوا **متجاهلين**. يعني الأيقونات هي الحاجة الوحيدة اللي بتقرر
 * إذا كان الشريط مقروء ولا لأ: نهار (خلفية فاتحة) = أيقونات غامقة، ليل = فاتحة.
 * قبل كده كان العلم مكتوب بالثابت `false` في `onCreate`، فالشاشة النهارية على أندرويد 15
 * كانت أيقوناتها فاتحة على خلفية فاتحة.
 *
 * [SideEffect] مش `LaunchedEffect`: العلم بيتظبط في نفس فريم الرسم، فمفيش فريم واحد
 * بأيقونات غلط لما الوضع يتغيّر والتطبيق مفتوح.
 */
@Composable
fun SystemBarIcons(dark: Boolean, background: androidx.compose.ui.graphics.Color? = null) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val activity = view.context.findActivity() ?: return@SideEffect
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
        // **شريط الحالة بلون التطبيق، مش أسود** (طلبه 28/12 23:44). على أندرويد 15
        // `statusBarColor` بقى متجاهل، فالمهم هو خلفية النافذة نفسها: اللي بيتحط هنا
        // هو اللي بيبان ورا الساعة والأيقونات. بيتغيّر مع الدارك/اللايت لأنه من اللوحة.
        background?.let { bg ->
            @Suppress("DEPRECATION")
            activity.window.statusBarColor = bg.toArgb()
            @Suppress("DEPRECATION")
            activity.window.navigationBarColor = bg.toArgb()
            activity.window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(bg.toArgb()))
            // **والـDecorView كمان.** مقاس على الإيميوليتور 29/12: التطبيق بقى ليل
            // والشريط فوق فضل أبيض. التطبيق edge-to-edge، فالشريط بيبان منه اللي
            // ورا المحتوى — وخلفية النافذة لوحدها مابتغطيهوش. الـDecorView بيغطي
            // النافذة كلها، فهو اللي بيلوّن الشريط فعلًا.
            activity.window.decorView.setBackgroundColor(bg.toArgb())
        }
    }
}

/** الكونتكست في Compose ممكن يكون ملفوف — بنفكّه لحد الـActivity. */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

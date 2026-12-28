package com.drbadr.myclinic.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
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
fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val activity = view.context.findActivity() ?: return@SideEffect
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

/** الكونتكست في Compose ممكن يكون ملفوف — بنفكّه لحد الـActivity. */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

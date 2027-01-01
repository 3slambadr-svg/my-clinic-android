package com.drbadr.myclinic.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.ui.skins.LocalShapes
import com.drbadr.myclinic.ui.skins.Skin
import kotlinx.coroutines.delay

/** لوجو الدكتور: ضرس بخط رفيع، ذهبي — نفس أيقونة التطبيق (`ic_tooth`). */
private val LOGO_TILE_DP = 112
private val LOGO_DP = 68

/** اسم التطبيق زي ما هو في `strings.xml` — إنجليزي بقراره (٢٢/١٢). */
private const val APP_NAME = "My clinic"

/**
 * السبلاش — شاشة الفتح: اللوجو واسم التطبيق على لون الثيم، بتختفي لوحدها أول ما
 * التطبيق يبقى جاهز يرسم.
 *
 * **ليه شاشة في التطبيق مش شاشة النظام:** سبلاش أندرويد ١٢+ بيتحكم فيه النظام
 * وبياخد أيقونة النظام وقيم ثابتة، ومابيتبعش ثيم التطبيق — يعني على تليفون الدكتور
 * كان هيطلع بشكل مختلف عن اللي اختاره. الشاشة دي بتترسم ببالِت الثيم المختار
 * (`LocalPalette`) وحوافه (`LocalShapes`)، فبتبان جزء من التطبيق مش حاجة قبله.
 *
 * **مش بتوقف الإقلاع:** المحتوى بيتبني تحتها من أول فريم، والسبلاش غطاء بيتشال —
 * مش شاشة انتظار بتأخّر قراية البيانات. المدة ٩٠٠ms عشان الشاشة تتنفّس، مش عشان
 * حد يستنى.
 *
 * **مابتترجعش مع لف الشاشة:** الحالة محفوظة (`rememberSaveable`)، فالدوران أو
 * تغيير الوضع مابيعيدش السبلاش على وش الدكتور وهو شغال.
 */
@Composable
fun SplashGate(
    dark: Boolean,
    skin: Skin,
    content: @Composable () -> Unit
) {
    var showing by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(SPLASH_MS)
        showing = false
    }
    Box(Modifier.fillMaxSize()) {
        // المحتوى بيتبني من أول لحظة — السبلاش فوقه، مش قبله.
        content()
        AnimatedVisibility(
            visible = showing,
            enter = EnterTransition.None,
            exit = fadeOut(tween(EXIT_MS))
        ) {
            MyClinicTheme(dark = dark, skin = skin) { SplashScreen() }
        }
    }
}

@Composable
private fun SplashScreen() {
    val p = LocalPalette.current
    val shapes = LocalShapes.current
    val motionOn = LocalMotionOn.current
    val ease = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    // اللوجو بيكبر من ٠٫٩٤ لـ١ وبيظهر مع بعض في ٤٢٠ms. «تقليل الحركة» = يظهر
    // على طول، زي أي حركة تانية في التطبيق.
    var entered by remember { mutableStateOf(!motionOn) }
    LaunchedEffect(Unit) { entered = true }
    val scale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.94f,
        animationSpec = tween(420, easing = ease),
        label = "splash-scale"
    )
    val fade by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(420, easing = ease),
        label = "splash-alpha"
    )

    val tile = RoundedCornerShape(shapes.card + 8.dp)
    val titleSize = with(LocalDensity.current) { 26.dp.toSp() }

    Box(
        // السبلاش بيغطي الشاشة كلها بلون الثيم — مش خلفية النافذة (#0B0B0B) اللي
        // كانت بتلمع قبل أول فريم في الوضع النهاري.
        Modifier.fillMaxSize().background(p.bg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = fade
            }
        ) {
            Box(
                Modifier
                    .size(LOGO_TILE_DP.dp)
                    .clip(tile)
                    .background(p.surface)
                    .border(shapes.borderWidth, p.line, tile),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_tooth),
                    contentDescription = null,
                    modifier = Modifier.size(LOGO_DP.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                APP_NAME,
                color = p.text,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = titleSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            )
        }
    }
}

/** مدة السبلاش قبل ما يبدأ يختفي، ومدة خفوت الخروج. */
private const val SPLASH_MS = 900L
private const val EXIT_MS = 320

package com.drbadr.myclinic.ui

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.view.View
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import kotlin.math.hypot

/**
 * تبديل الوضع (نهار/ليل) بيفتح **دايرة من مكان الزرار** وتاخد الشاشة كلها — زي تيليجرام.
 *
 * الطريقة: بناخد صورة من الشاشة **قبل** التبديل، وبعد ما اللوحة تتغيّر بنحط الصورة
 * القديمة فوق التطبيق ونقصّ منها دايرة بتكبر. اللي جوه الدايرة هو التطبيق الجديد،
 * واللي برّاها لسه الصورة القديمة — فالحَدَفة بتمشي على الشاشة بدل ما الشاشة ترمش.
 *
 * الحالة واحدة للتطبيق كله ([LocalThemeReveal]، بتتحط في `MyClinicApp`)، واللي عايز
 * يبدّل الوضع بيقول مكانه ([aim]) وبعدين بينادي [flip].
 *
 * **«تقليل الحركة» (SPEC 2.7):** لو الحركة مقفولة على الجهاز، أو الصورة فشلت، أو
 * الأبعاد لسه صفر — التبديل فوري زي الأول. الحركة عمرها ما تكون شرط للتبديل.
 */
@Stable
class ThemeRevealState {

    /** مركز الدايرة بمقاسات جذر الواجهة (نفس مقاسات [ThemeRevealOverlay]). */
    var center by mutableStateOf(Offset.Zero)
        private set

    /** 0 = لسه الصورة القديمة، 1 = التطبيق الجديد كله. */
    var progress by mutableStateOf(1f)

    /** صورة الشاشة القديمة — موجودة بس طول الحركة. */
    var shot by mutableStateOf<Bitmap?>(null)
        private set

    private var seq by mutableStateOf(0)

    /**
     * بيبدّل الوضع بحركة من [at] — مكان الزرار اللي اتضغط، **بيتبعت مع الضغطة**.
     *
     * قبل كده المكان كان بيتسجل من `onGloballyPositioned` لكل زرار، والآخر اللي
     * بيترسم هو اللي بيكسب: القمر في البار كان بياخد مكان المحفظة اللي جنبه
     * (حوالي ٩٠dp يمين)، والدرج المقفول كان بياخد مكانه هو كمان.
     *
     * بيرجع `false` لو ماعملش حاجة (حركة مقفولة أو مفيش صورة) — ساعتها اللي نادى
     * لازم يبدّل بنفسه.
     */
    /** مدة الحركة. الافتراضي ٤٣٠ مللي، وبتتغيّر للتصوير بس من إعداد نظام. */
    var durationMs by mutableStateOf(430)
        private set

    fun flip(view: View, state: AppState, at: Offset): Boolean {
        if (shot != null) return false
        if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return false
        val w = view.width
        val h = view.height
        if (w <= 0 || h <= 0) return false
        // **نص المقاس** (١/١، نفس قرار كاش الظل): صورة بحجم الشاشة الكامل = ~١٠ ميجا
        // على 1080×2280، والحركة دائرة بتكبر — التمويه/التكبير بيغطي فرق الحدة،
        // والذاكرة بتنزل ٤ أضعاف. الحركة نفسها ماتغيّرتش.
        val half = 0.5f
        val bw = (w * half).toInt().coerceAtLeast(1)
        val bh = (h * half).toInt().coerceAtLeast(1)
        val bmp = try {
            Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888).also {
                val c = AndroidCanvas(it)
                c.scale(half, half)
                view.draw(c)
            }
        } catch (e: Throwable) {
            // ذاكرة مش كفاية (جهاز قديم) — الحركة تتفوّت، والتبديل مايتفوّتش.
            null
        } ?: return false
        center = at
        durationMs = previewDurationMs(view.context)
        // اللوحة بتتغيّر بعد السطر ده، فاللقطة لازم تكون قبله.
        state.toggleDark()
        progress = 0f
        shot = bmp
        seq++
        return true
    }

    internal fun done() {
        shot?.recycle()
        shot = null
        progress = 1f
    }

    internal fun token(): Int = seq
}

val LocalThemeReveal = compositionLocalOf { ThemeRevealState() }

/**
 * مدة الحركة الفعلية: ٤٣٠ مللي دايمًا، إلا لو حد ظبّط `theme_reveal_ms` في إعدادات
 * النظام — ودي حاجة `adb` بس اللي يقدر يكتبها، مش المستخدم.
 *
 * ليه: `screenrecord` بيبعت فريم لما الشاشة تتغيّر بس، فحركة ٤٣٠ مللي بتخلص بين
 * فريمين والفيديو بيبان تبديل فوري. التصوير بيبطّأها مؤقتًا ويرجّعها — والتطبيق
 * اللي في إيد الدكتور مابيشوفش الإعداد ده أصلًا.
 */
private fun previewDurationMs(ctx: android.content.Context): Int {
    val v = try {
        android.provider.Settings.Global.getInt(ctx.contentResolver, "theme_reveal_ms", 0)
    } catch (e: Exception) {
        0
    }
    return if (v in 60..10_000) v else 430
}

/**
 * الصورة القديمة فوق التطبيق، ومنها بتتقصّ دايرة بتكبر لحد ما تختفي.
 *
 * لازم تتحط **بعد** المحتوى في الشجرة (فوقه) و**برّه** `MyClinicTheme` — هي مش
 * محتاجة لوحة، وكل اللي بترسمه لقطة قديمة.
 */
@Composable
fun ThemeRevealOverlay(reveal: ThemeRevealState) {
    val shot = reveal.shot ?: return
    val token = reveal.token()
    LaunchedEffect(token) {
        try {
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(durationMillis = reveal.durationMs, easing = FastOutSlowInEasing)
            ) { value, _ -> reveal.progress = value }
        } finally {
            reveal.done()
        }
    }
    Canvas(
        Modifier.fillMaxSize()
            // **اللقطة القديمة بتبلع اللمس.** من غير السطر ده، ضغطة في أول ٤٣٠ مللي
            // بتروح للتطبيق الجديد اللي هو لسه مش شايفه — في التطبيق ده ممكن تبقى
            // ضغطة على «حذف» أو على صف فلوس.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            }
    ) {
        val image = shot.asImageBitmap()
        val size = IntSize(this.size.width.toInt(), this.size.height.toInt())
        val maxRadius = hypot(this.size.width.toDouble(), this.size.height.toDouble()).toFloat()
        val radius = (maxRadius * reveal.progress).coerceIn(0.01f, maxRadius + 1f)
        // الدايرة اللي التطبيق الجديد بيبان فيها — الباقي لسه الصورة القديمة.
        val hole = Path().apply {
            addOval(Rect(center = reveal.center, radius = radius))
        }
        clipPath(hole, clipOp = ClipOp.Difference) {
            drawImage(image, dstSize = size)
        }
    }
}

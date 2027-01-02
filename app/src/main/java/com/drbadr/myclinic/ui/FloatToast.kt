package com.drbadr.myclinic.ui

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.skins.LocalShapes
import kotlinx.coroutines.delay

/**
 * التوست العائم — الرسالة القصيرة اللي بتطلع **فوق الشاشة** بدل توست أندرويد اللي
 * بيطلع تحت خالص بخط النظام ومابيتبعش ثيم التطبيق.
 *
 * **ليه مش `android.widget.Toast`:** توست النظام بيتحكم فيه النظام، مش التطبيق:
 * مكانه تحت، شكله من الثيم القديم، ومابياخدش حافة ولا ألوان ولا خط التطبيق — على
 * تليفون الدكتور بيمشي مع ثيم النظام مش مع التطبيق. وده كان بيخلي أي رسالة قصيرة
 * («اتنسخ»، «الحجز اتشال») تبان كأنها من تطبيق تاني.
 *
 * **الشكل من المواصفة** (`SPEC.md` ٢٫٢ و٢٫٤ و٢٫٧): حباية بلون النص على عكسه —
 * نهارًا غامقة بنص فاتح، وليلًا فاتحة بنص غامق — فوق التاب بار، بحشو ١٠×١٨،
 * ونص ١٤، وتدخل من تحت ١٦dp بحجم ٠٫٩٦ في ٣٠٠ms.
 *
 * **الحافة من الثيم** (`SkinShapes.toast` = ٩٩ في البروتوتايب)، والخط خط الثيم،
 * فالتوست بيتغيّر مع الثيم المختار زي أي حاجة تانية في الشاشة.
 *
 * **الاحتياط:** لو مفيش مضيف مركّب (الشاشة اتقفلت، أو الرسالة جاية من
 * `Application`/`Handler` برّه الشجرة) الرسالة بترجع لتوست النظام بدل ما تضيع.
 * الرسالة اللي مابتظهرش أسوأ من رسالة بشكل قديم.
 */
object FloatToast {

    /** رسالة واحدة في الوقت ده، و`id` بيتغيّر مع كل نداء عشان نفس النص يتقال تاني. */
    internal data class Note(val id: Long, val text: String, val long: Boolean)

    private var seq = 0L

    /** كام مضيف مركّب دلوقتي. صفر = مفيش شجرة، فالاحتياط هو توست النظام. */
    private var hosts = 0

    private val current = mutableStateOf<Note?>(null)

    /** اللي المضيف بيرسمه، أو `null` = مفيش رسالة. */
    internal val note: Note? get() = current.value

    /**
     * اعرض رسالة قصيرة. `long` = تفضل ٣٫٥ ثانية بدل ٢ (زي `LENGTH_LONG`).
     *
     * النداء آمن من أي خيط: حالة Compose بتتكتب من أي مكان، والمضيف بيرسم بعدها.
     */
    fun show(ctx: Context, text: String, long: Boolean = false) {
        if (hosts <= 0) {
            android.widget.Toast.makeText(
                ctx,
                text,
                if (long) android.widget.Toast.LENGTH_LONG else android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }
        seq += 1
        current.value = Note(seq, text, long)
    }

    internal fun attach() {
        hosts += 1
    }

    internal fun detach() {
        if (hosts > 0) hosts -= 1
        if (hosts == 0) current.value = null
    }

    /** بتتقفل من المؤقّت، وبس لو الرسالة اللي اتقفلت هي نفسها اللي على الشاشة. */
    internal fun dismiss(id: Long) {
        if (current.value?.id == id) current.value = null
    }
}

/** مدة الرسالة القصيرة — نفس إحساس `LENGTH_SHORT` بالثانية. */
private const val SHORT_MS = 2_000L
private const val LONG_MS = 3_500L

/** الدخول ٣٠٠ms والخروج ١٦٠ms (SPEC ٢٫٧). */
private const val ENTER_MS = 300
private const val EXIT_MS = 160

/** من تحت ١٦dp، وحجم ٠٫٩٦ في أول فريم. */
private const val RISE_DP = 16
private const val ENTER_SCALE = 0.96f

/** حشو الحباية ١٠×١٨ ونص ١٤ (SPEC ٢٫٤). */
private const val PAD_X_DP = 18
private const val PAD_Y_DP = 10
private const val TEXT_DP = 14

/**
 * المسافة من تحت: ٨dp حشو الشريط + ٦٠dp الحباية + ٢٢dp فوق التاب بار (SPEC ٢٫٤).
 * الحساب ده هو نفس هندسة `ClinicBottomBar`؛ لو الحباية اتحركت، الرقم ده يتحرك معاها.
 */
private const val LIFT_DP = 8 + 60 + 22

/**
 * مضيف التوست — سطر واحد في `MyClinicApp` جوه الثيم، فبيغطي كل الشاشات اللي تحته.
 *
 * **مش بيتحط في نافذة لوحده** (زي `Dialog`): نافذة تانية بتقفل اللمس عن الشاشة،
 * والتوست مالوش لازمة يوقف التطبيق. الصندوق هنا فارغ مالوش أي لمس، فالدوسة بتعدّي
 * للشاشة اللي تحته عادي.
 *
 * **الشاشة المقفولة مابتاخدش توست** (`locked`): الرسالة اللي بتوصل والتطبيق مقفول
 * مابتترسمش ومابتتبعتش لتوست النظام كمان — بتستنى، وأول ما يتفتح بتظهر بمدة كاملة.
 * السبب إن رسالة زي «اتنسخ» أو أي نص فيه اسم مريض أو مبلغ تبان على شاشة القفل
 * تبقى تسريب للي واقف جنبه.
 *
 * **الحوارات نافذة تانية:** `GlassAlertDialog` و`GlassDialog` بيتحطوا في نافذة
 * منفصلة فوق نافذة الـActivity، والتوست هنا في نافذة الـActivity — يعني توست بيطلع
 * والحوار مفتوح بيبقى **تحت** الحوار، و`zIndex` جوه نفس النافذة مابيغلبهوش. الحل
 * النضيف (إن التوست نفسه يبقى نافذة `Dialog` شفافة) بياخد اللمس من الحوار اللي
 * تحته، فاللي بيتقال من جوّه حوار مكانه الحوار نفسه، مش التوست.
 */
@Composable
fun FloatToastHost(locked: Boolean = false) {
    DisposableEffect(Unit) {
        FloatToast.attach()
        onDispose { FloatToast.detach() }
    }

    // المقفول = مفيش رسالة حيّة: المضيف بيرسم فاضي، والرسالة اللي وصلت بتفضل
    // محفوظة لحد ما القفل يتفتح (شوف `locked` في الـKDoc فوق).
    val note = if (locked) null else FloatToast.note
    val motionOn = LocalMotionOn.current
    // حالة الانتقال بتفضل موجودة: لما الرسالة تتشال الحباية بتخرج بحركة، مش بتختفي
    // في فريم واحد — وده اللي بيمنع «وميض» في آخر الرسالة.
    val visible = remember { MutableTransitionState(false) }
    var text by remember { mutableStateOf("") }

    // المفتاح فيه `locked`: لحظة الفتح بيعيد التشغيل، فالرسالة المستنية بتظهر بمدة
    // كاملة من أول الفتح — مش بتتحسب من وقت وصولها وهي متخبية.
    LaunchedEffect(note?.id, locked) {
        val shown = note
        if (shown == null) {
            visible.targetState = false
            return@LaunchedEffect
        }
        text = shown.text
        visible.targetState = true
        delay(if (shown.long) LONG_MS else SHORT_MS)
        FloatToast.dismiss(shown.id)
    }

    val p = LocalPalette.current
    val shape = RoundedCornerShape(LocalShapes.current.toast)
    val ease = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    val risePx = with(LocalDensity.current) { RISE_DP.dp.roundToPx() }
    val inkSize = with(LocalDensity.current) { TEXT_DP.dp.toSp() }

    // «تقليل الحركة»: بتظهر وبتختفي في فريم واحد، زي أي حركة تانية في التطبيق.
    val enter: EnterTransition = if (!motionOn) EnterTransition.None else
        fadeIn(tween(ENTER_MS, easing = ease)) +
            scaleIn(tween(ENTER_MS, easing = ease), initialScale = ENTER_SCALE) +
            slideInVertically(tween(ENTER_MS, easing = ease)) { risePx }
    val exit: ExitTransition = if (!motionOn) ExitTransition.None else
        fadeOut(tween(EXIT_MS)) + scaleOut(tween(EXIT_MS), targetScale = ENTER_SCALE)

    Box(
        Modifier
            .fillMaxSize()
            // **`zIndex` مش الترتيب:** المضيف بيتنادى أول حاجة جوه `MyClinicApp` (مع
            // حوار التحديث)، والشاشات بتترسم بعده — من غير الرقم ده التوست بيتغطى
            // بالشاشة اللي فوقه. الرقم عالي عن قصد: هو آخر حاجة تترسم في النافذة.
            .zIndex(10f)
            .navigationBarsPadding()
            .padding(bottom = LIFT_DP.dp, start = 14.dp, end = 14.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(visibleState = visible, enter = enter, exit = exit) {
            Box(
                Modifier
                    .widthIn(max = 420.dp)
                    .shadow(10.dp, shape)
                    .clip(shape)
                    // لون النص على عكسه: نهارًا غامق بنص فاتح، وليلًا فاتح بنص غامق
                    // (SPEC ٢٫٢). الشفافية ٠٫٩٤ عشان الحباية تفضل مقروءة فوق أي شاشة.
                    .background(p.text.copy(alpha = 0.94f))
                    .padding(horizontal = PAD_X_DP.dp, vertical = PAD_Y_DP.dp)
            ) {
                Text(
                    text,
                    color = p.bg,
                    textAlign = TextAlign.Center,
                    // الخط من الثيم (`MyClinicTheme` بيحط خط الـskin في الـtypography)،
                    // والمقاس من SPEC ٢٫٤ بـ`toSp` عشان الكثافة تتضرب مرة واحدة.
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = inkSize,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

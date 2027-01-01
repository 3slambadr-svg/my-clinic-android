package com.drbadr.myclinic.ui

import android.content.pm.PackageManager
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.PasswordGate
import kotlinx.coroutines.launch
import androidx.fragment.app.FragmentActivity
import com.drbadr.myclinic.core.BioArm
import com.drbadr.myclinic.core.Guards

/**
 * القفل: بصمة أو وش. القفل مش حكم صلاحيات — أي ضغطة تحته بتطلب فتح
 * وبتكمل للشاشة اللي المستخدم طلبها، مش بترفض.
 */
@Composable
fun LockScreen(state: AppState) {
    val ctx = LocalContext.current
    val activity = ctx as? FragmentActivity
    var message by remember { mutableStateOf<String?>(null) }
    var askingPassword by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val email = (state.identity as? IdentityState.Ready)?.email ?: ""

    // **الرجّة على الباسورد الغلط بس.** البوابة: الثيم بيطلبها (`SkinMotion.shakeOnError`)،
    // والحركة مش مقفولة في النظام، والثيم مش الافتراضي. `null` من الأول — الافتراضي
    // مابيتغيّرش ولا بكسل.
    val shakeSkin = com.drbadr.myclinic.ui.skins.LocalSkin.current
    val shakeOn = com.drbadr.myclinic.ui.skins.LocalMotion.current.shakeOnError &&
        com.drbadr.myclinic.ui.LocalMotionOn.current &&
        shakeSkin.id != com.drbadr.myclinic.ui.skins.Skins.DEFAULT_ID
    // الكثافة برّه لامدا الرسم: `LocalDensity.current` مش مسموح جوّه `.offset {}`.
    val shakeDensity = androidx.compose.ui.platform.LocalDensity.current.density
    var attempts by remember { mutableStateOf(0) }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(attempts) {
        if (attempts > 0 && shakeOn) {
            shake.snapTo(0f)
            shake.animateTo(1f, tween(360, easing = LinearEasing))
        }
    }

    // فتح واحد، بيتنادى من الزرار ومن مفتاح الدخول في الكيبورد.
    // على شاشة صغيرة الكيبورد بيغطي الزرار: كان الدكتور بيكتب الباسورد ومفيش حاجة يتدوس
    // عليها، فالتطبيق يفضل مقفول وهو معاه الباسورد الصح. الفحص لقط ده على شاشة ٧٦٨×١٢٨٠.
    val submit: () -> Unit = {
        if (!checking && password.isNotEmpty()) {
            checking = true
            scope.launch {
                val v = PasswordGate.verify(email, password)
                checking = false
                if (v.ok) {
                    // الباسورد الصح بيفتح البصمة للحساب ده من المرة الجاية (SPEC 249).
                    (state.identity as? IdentityState.Ready)?.let { BioArm.arm(ctx, it.uid) }
                    state.onUnlocked()
                } else {
                    message = v.message
                    password = ""
                    // الخطأ الوحيد اللي بيرجّع الشاشة: الباسورد الغلط.
                    attempts += 1
                }
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize()
                .offset {
                    // موجة مخمّدة: تبدأ قوية وتوقف. صفر لما الرجّة مقفولة.
                    val d = if (attempts > 0 && shakeOn) {
                        val v = shake.value
                        (kotlin.math.sin(v * Math.PI.toFloat() * 6f) * (1f - v) * 10f * shakeDensity).toInt()
                    } else 0
                    IntOffset(d, 0)
                }
                .imePadding().verticalScroll(rememberKeptScroll("lock:1")).screenEdgeInset().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("My clinic", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text("التطبيق مقفول", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            val pending = state.pendingAfterUnlock
            if (pending != null) {
                Text("هيفتح على: ${pending.title}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
            }
            // القيمة في متغير محلي: `bioMode` ليه getter مخصص، فالكوتلن مش بيعمل smart cast
            // على خاصية زي دي — والخطأ ده وقف البناء مرة.
            val bio = state.bioMode
            if (bio != null) Button(onClick = {
                if (activity == null) {
                    message = "مفيش بصمة ولا وش متسجل على الموبايل — ادخل بالباسورد"
                    com.drbadr.myclinic.core.Diag.record(
                        Guards.LOCK,
                        "القفل مالوش activity",
                        "اتعرضت رسالة مع طريق للباسورد",
                        alert = true
                    )
                } else {
                    promptBiometric(activity, bio, onOk = { state.onUnlocked() },
                        onFail = { why -> message = why })
                }
            }) { Text("افتح ببصمتك أو وشك") }

            message?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }

            // الباب التاني: باسورد الحساب نفسه. مفيش ضغطة بتفتح لوحدها —
            // الضغطة بتفتح خانة الباسورد، والخانة هي اللي بتفتح التطبيق.
            if (!askingPassword) {
                TextButton(onClick = { askingPassword = true; message = null }) {
                    Text("دخول بالباسورد")
                }
            } else {
                Spacer(Modifier.height(8.dp))
                // الزرار جنب الخانة، مش تحتها. على ٧٦٨×١٢٨٠ الكيبورد بيسيب أقل من المسافة اللي
                // الخانة والزرار محتاجينها تحت بعض، فالزرار بيطلع بره الشاشة — ومش موجود في
                // شجرة الـaccessibility خالص، يعني الدكتور بيكتب الباسورد الصح ومفيش حاجة يدوس
                // عليها (لقطة api34-small، الجولة ٥١٨٢٤٢٥٧٤٦٣). في صف واحد الاتنين بيتحلوا مع
                // بعض مهما كان ارتفاع الشاشة.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("باسورد الحساب") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        // `keyboardType = Password` مش تفصيلة: من غيره الكيبورد بيعامل الخانة
                        // كخانة نص عادية — بيعرض اقتراحات (GT | by | from في تشغيل البوابة)
                        // وبيصحّح تلقائيًا، يعني ممكن يغيّر الباسورد اللي الدكتور كتبه.
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { submit() })
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(enabled = !checking, onClick = submit) {
                        Text(if (checking) "بيتأكد…" else "دخول")
                    }
                }
            }
        }
    }
}

/**
 * اللي هنطلبه من النظام. الفرق بينهم مش شكلي:
 *
 * - [FINGER_ONLY] بيطلب `BIOMETRIC_STRONG`. الصباع بيتسجل strong على كل الأجهزة، والوش
 *   على معظمها weak — فالطلب ده **بيستبعد الوش فعلاً**.
 * - [FACE_ONLY] و[BOTH] بيطلبوا `BIOMETRIC_WEAK`، والفرق بينهم في الكلام اللي بنقوله بس.
 *   **مش قادرين نمنع الصباع في وضع الوش**: الاتنين بيتسجلوا في نفس الدرجة على معظم
 *   الأجهزة، فالنظام هيعرض الصباع برضه. الواجهة بتقول ده صراحةً بدل ما توعد بحاجة مش مضمونة.
 */
enum class BioMode { FINGER_ONLY, FACE_ONLY, BOTH }

data class BioProbe(val strong: Int, val weak: Int, val faceFeature: Boolean)

fun bioProbe(activity: FragmentActivity): BioProbe {
    val manager = BiometricManager.from(activity)
    return BioProbe(
        strong = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG),
        weak = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK),
        faceFeature = activity.packageManager.hasSystemFeature(PackageManager.FEATURE_FACE)
    )
}

/** نصوص فحص ثابتة، منفصلة عن قراءة النظام عشان تتختبر على JVM. */
fun bioProbeText(probe: BioProbe): List<String> = listOf(
    "الصبع: ${if (probe.strong == BiometricManager.BIOMETRIC_SUCCESS) "متاح" else "مش متاح"}",
    "الوش: ${when {
        !probe.faceFeature -> "مفيش كاميرا وش"
        probe.weak == BiometricManager.BIOMETRIC_SUCCESS -> "متاح"
        else -> "التليفون مش بيسمح للتطبيقات تستخدمه"
    }}",
    "(strong=${probe.strong} weak=${probe.weak} face=${probe.faceFeature})"
)

fun canUseBiometric(activity: FragmentActivity): Boolean {
    val mgr = BiometricManager.from(activity)
    return mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
        BiometricManager.BIOMETRIC_SUCCESS
}

/** هل الجهاز بيدعم الوضع المطلوب تحديداً (الصباع لوحده محتاج strong). */
fun canUseBiometric(activity: FragmentActivity, mode: BioMode): Boolean {
    val mgr = BiometricManager.from(activity)
    val kind = if (mode == BioMode.FINGER_ONLY) BiometricManager.Authenticators.BIOMETRIC_STRONG
    else BiometricManager.Authenticators.BIOMETRIC_WEAK
    return mgr.canAuthenticate(kind) == BiometricManager.BIOMETRIC_SUCCESS
}

fun promptBiometric(activity: FragmentActivity, onOk: () -> Unit, onFail: (String) -> Unit) =
    promptBiometric(activity, BioMode.BOTH, onOk, onFail)

fun promptBiometric(
    activity: FragmentActivity,
    mode: BioMode,
    onOk: () -> Unit,
    onFail: (String) -> Unit
) {
    if (!canUseBiometric(activity, mode)) {
        onFail(
            when (mode) {
                BioMode.FINGER_ONLY -> "مفيش بصمة صباع متسجلة على الموبايل — سجّلها من إعدادات الجهاز، أو ادخل بالباسورد"
                BioMode.FACE_ONLY -> "مفيش وش متسجل على الموبايل — سجّله من إعدادات الجهاز، أو ادخل بالباسورد"
                BioMode.BOTH -> "مفيش بصمة ولا وش متسجل على الموبايل — سجّل واحد منهم، أو ادخل بالباسورد"
            }
        )
        return
    }
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onOk()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onFail("مقدرتش أتأكد من البصمة أو الوش: $errString")
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("افتح My clinic")
        .setSubtitle("بصمة أو وش")
        .setNegativeButtonText("بالباسورد")
        .setAllowedAuthenticators(
            if (mode == BioMode.FINGER_ONLY) BiometricManager.Authenticators.BIOMETRIC_STRONG
            else BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
        .build()
    prompt.authenticate(info)
}

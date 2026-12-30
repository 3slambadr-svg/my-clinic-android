package com.drbadr.myclinic.ui

import android.content.Context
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
import androidx.compose.runtime.Composable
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
                }
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().imePadding().verticalScroll(rememberKeptScroll("lock:1")).screenEdgeInset().padding(24.dp),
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
            }) { Text(bioButtonLabel(bio)) }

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

fun bioProbe(context: Context): BioProbe {
    val manager = BiometricManager.from(context)
    return BioProbe(
        strong = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG),
        weak = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK),
        faceFeature = context.packageManager.hasSystemFeature(PackageManager.FEATURE_FACE)
    )
}

/** نصوص فحص ثابتة، منفصلة عن قراءة النظام عشان تتختبر على JVM. */
fun bioProbeText(probe: BioProbe): List<String> = listOf(
    "الصباع: ${if (probe.strong == BiometricManager.BIOMETRIC_SUCCESS) "متاح" else "مش متاح"}",
    "الوش للتطبيقات: ${when {
        probe.faceFeature && probe.weak == BiometricManager.BIOMETRIC_SUCCESS -> "متاح"
        probe.faceFeature -> "الجهاز بيعلنه والتطبيقات مش مسموحة له"
        probe.strong != BiometricManager.BIOMETRIC_SUCCESS -> "مش معلن، وهو المتاح (مفيش صباع)"
        else -> "الجهاز مابيديهوش للتطبيقات"
    }}",
    "(strong=${probe.strong} weak=${probe.weak} face=${probe.faceFeature})"
)

fun canUseBiometric(activity: FragmentActivity): Boolean {
    val mgr = BiometricManager.from(activity)
    return mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
        BiometricManager.BIOMETRIC_SUCCESS
}

/**
 * اللي بنطلبه من النظام، مفصول عن العرض عشان يتختبر على JVM من غير جهاز.
 *
 * `negative == null` مش اختيار شكلي: النظام بيرفض `setNegativeButtonText` مع
 * `DEVICE_CREDENTIAL` ويرمي استثناء، فالطلب اللي فيه رقم الجهاز لازم يبقى من غيره.
 */
data class BioPromptSpec(
    val allowed: Int,
    val title: String,
    val subtitle: String,
    val negative: String?
)

/**
 * هل الوش متاح للتطبيقات على الجهاز ده.
 *
 * أندرويد مابيدّيش سؤال «فيه وش متسجل؟» — اللي بيديه: هل الجهاز بيعلن كاميرا وش
 * (`FEATURE_FACE`)، وهل فيه بصمة weak. فأجهزة زي فيفو بتحجز الوش لنفسها ومابتعلنهوش
 * للتطبيقات: عندها صباع (strong) ومالهاش weak للوش → بنعتبر الوش مش متاح ونسكت.
 * والجهاز اللي مالوش صباع خالص (التاب) الوش عنده هو المتاح الوحيد → بنعتبره متاح
 * حتى لو ماعلنش، لأن مفيش حاجة تانية تفتح.
 */
fun faceUsableForApps(probe: BioProbe): Boolean =
    probe.faceFeature || probe.strong != BiometricManager.BIOMETRIC_SUCCESS

/**
 * الطلب النهائي من النظام، أو `null` لو مفيش حاجة تتطلب.
 *
 * - الصباع لوحده: `STRONG` زي ما هو — الأجهزة اللي فيها صباع مابتتغيرش.
 * - الوش / الاتنين وفيه weak: `WEAK` بس، فالسامسونج بيعرض اختيار «وش أو صباع» زي
 *   ما هو، والتاب بيعرض الوش.
 * - الوش / الاتنين ومفيش weak بس الجهاز متقفل برقم: `DEVICE_CREDENTIAL` — ده آخر
 *   طريق، وبيتعرض لما الوش class 1 (النظام مش بيسمح للتطبيقات تستخدمه).
 */
fun bioPromptSpec(mode: BioMode, weakOk: Boolean, deviceSecure: Boolean): BioPromptSpec? = when {
    mode == BioMode.FINGER_ONLY -> BioPromptSpec(
        allowed = BiometricManager.Authenticators.BIOMETRIC_STRONG,
        title = "افتح My clinic",
        subtitle = "بصمة الصباع",
        negative = "بالباسورد"
    )
    weakOk -> BioPromptSpec(
        allowed = BiometricManager.Authenticators.BIOMETRIC_WEAK,
        title = "افتح My clinic",
        subtitle = if (mode == BioMode.FACE_ONLY) "الوش" else "الوش أو الصباع",
        negative = "بالباسورد"
    )
    deviceSecure -> BioPromptSpec(
        allowed = BiometricManager.Authenticators.DEVICE_CREDENTIAL,
        title = "افتح My clinic",
        subtitle = "رقم فتح الموبايل",
        negative = null
    )
    else -> null
}

/** نص زرار الفتح: بيقول اللي الجهاز بيعمله فعلاً، مش الاتنين على طول. */
fun bioButtonLabel(mode: BioMode): String = when (mode) {
    BioMode.FINGER_ONLY -> "افتح ببصمة صباعك"
    BioMode.FACE_ONLY -> "افتح بوشك"
    BioMode.BOTH -> "افتح ببصمتك أو وشك"
}

/**
 * الوضع النهائي من المفتاحين + قراءة النظام.
 *
 * فيها إصلاح لجهاز اتقفل عليه الوش: تاب مافيهوش صباع، فحص الإعدادات فيه قال
 * «الوش مش متاح» فحفظ `bio_face=false`، وبعدها الوضع بقى صباع لوحده والصباع بيطلب
 * `STRONG` → «مفيش بصمة صباع مسجلة» على جهاز وشه شغال. لو الصباع مش متاح والوش
 * (أو رقم الجهاز) متاح، الوضع بيرجع للوش بدل ما يفضل مقفول.
 */
fun resolveBioMode(
    armed: Boolean,
    finger: Boolean,
    face: Boolean,
    strongOk: Boolean,
    weakOk: Boolean
): BioMode? {
    if (!armed) return null
    val fingerOk = finger && strongOk
    val faceOk = face || (!strongOk && weakOk)
    return when {
        fingerOk && faceOk -> BioMode.BOTH
        fingerOk -> BioMode.FINGER_ONLY
        faceOk -> BioMode.FACE_ONLY
        else -> null
    }
}

/** هل الجهاز بيدعم الوضع المطلوب تحديداً (الصباع لوحده محتاج strong). */
fun canUseBiometric(context: Context, mode: BioMode): Boolean {
    val probe = bioProbe(context)
    val spec = bioPromptSpec(
        mode,
        weakOk = probe.weak == BiometricManager.BIOMETRIC_SUCCESS,
        deviceSecure = deviceIsSecure(context)
    ) ?: return false
    return BiometricManager.from(context).canAuthenticate(spec.allowed) ==
        BiometricManager.BIOMETRIC_SUCCESS
}

/** الجهاز متقفل برقم/PIN/نمط؟ ده اللي بيسمح بـ`DEVICE_CREDENTIAL`. */
fun deviceIsSecure(context: Context): Boolean =
    (context.getSystemService(Context.KEYGUARD_SERVICE) as? android.app.KeyguardManager)
        ?.isDeviceSecure == true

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
    val spec = bioPromptSpec(
        mode,
        weakOk = bioProbe(activity).weak == BiometricManager.BIOMETRIC_SUCCESS,
        deviceSecure = deviceIsSecure(activity)
    ) ?: run {
        onFail(
            when (mode) {
                BioMode.FINGER_ONLY -> "مفيش بصمة صباع متسجلة على الموبايل — سجّلها من إعدادات الجهاز، أو ادخل بالباسورد"
                BioMode.FACE_ONLY -> "مفيش وش متسجل على الموبايل — سجّله من إعدادات الجهاز، أو ادخل بالباسورد"
                BioMode.BOTH -> "مفيش بصمة ولا وش متسجل على الموبايل — سجّل واحد منهم، أو ادخل بالباسورد"
            }
        )
        return
    }
    val builder = BiometricPrompt.PromptInfo.Builder()
        .setTitle(spec.title)
        .setSubtitle(spec.subtitle)
        .setAllowedAuthenticators(spec.allowed)
    // الزرار السلبي ممنوع مع رقم الجهاز — النظام بيرمي استثناء لو اتحطوا مع بعض.
    spec.negative?.let { builder.setNegativeButtonText(it) }
    val info = builder.build()
    prompt.authenticate(info)
}

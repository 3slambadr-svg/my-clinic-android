package com.drbadr.myclinic.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.drbadr.myclinic.ui.GlassAlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.AuthMessages
import com.drbadr.myclinic.core.BioArm
import com.drbadr.myclinic.core.Cloud
import com.drbadr.myclinic.core.CloudAuth
import com.drbadr.myclinic.core.IdentityReader
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.NewPasswordRules
import com.drbadr.myclinic.core.SettingsStore
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.WeightBold
import com.drbadr.myclinic.ui.settings.CardHint
import com.drbadr.myclinic.ui.settings.Field
import com.drbadr.myclinic.ui.settings.GhostBtn
import com.drbadr.myclinic.ui.settings.PrimaryBtn
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.drbadr.myclinic.ui.rememberKeptScroll

/**
 * شاشة الدخول — نسخة `LoginActivity.java` بالحرف (الترتيب والنصوص من `cloudLoginHTML()`
 * و`authErrorMsg()` في الصفحة):
 *
 *   الشعار · «عيادة دكتور محمود سعيد بدر» · «إدارة العيادة»
 *   «البريد الإلكتروني» · «كلمة السر» · «دخول»
 *   «مساعد جديد؟ اعمل حساب» · «نسيت كلمة السر»
 *   سطر الشرح، وسطر تحت خالص: «بياناتك على السحابة، ونسخة بتتعمل من الإعدادات.»
 *
 * والبصمة مش هنا: الجلسة المحفوظة بتفتح على القفل بالبصمة (SPEC §3.3)، وشاشة الإيميل
 * والباسورد بتظهر بس لما الجلسة مش موجودة أو انتهت أو الحساب موقوف.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SignInScreen(state: AppState) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var note by remember { mutableStateOf<String?>(null) }
    var showReset by remember { mutableStateOf(false) }
    var showSignup by remember { mutableStateOf(false) }

    // **قبل الدخول مفيش جلسة، و`state.repo` لسه `DemoRepo` — واسمه «عيادة تجريبية».**
    // يعني الدكتور كان بيشوف «عيادة تجريبية» على أول شاشة في تطبيقه هو، والـ`?:` اللي
    // تحت مكانش بيوصل لأنه مش null أصلاً. الاسم الحقيقي بييجي من مستند العيادة بعد
    // الدخول (`FirestoreRepo.clinicName`)، فالفرع ده للحالة اللي قبلها بس.
    val clinicName = if (state.identity is IdentityState.Ready) {
        state.repo.clinicName() ?: "عيادة دكتور محمود سعيد بدر"
    } else {
        "عيادة دكتور محمود سعيد بدر"
    }

    // رسالة الهوية: الحساب الموقوف واللي مش مربوط بالعيادة ليهم كلامهم من SPEC §3.1.
    val identityMessage = when (val i = state.identity) {
        is IdentityState.Inactive ->
            "حسابك لسه مش مفعّل. كلّم الدكتور يفعّله من الإعدادات ← المستخدمين والصلاحيات"
        is IdentityState.Failed -> i.cause
        else -> null
    }
    val mustSignOut = state.identity is IdentityState.Inactive

    // الخلفية من اللوحة، زي شاشة القفل: الشاشة دي بتترسم قبل الهيكل الزجاجي، فمن غير
    // السطر ده اللي بيبان هو `windowBackground` (#0B0B0B) — وفي النهار العنوان وسطرين
    // الشرح كانوا حبر غامق على أسود (2.70:1).
    Column(
        Modifier.fillMaxSize().background(p.bg).verticalScroll(rememberKeptScroll("signinscreen:1")).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // **نفس أيقونة اللانشر، مش رسمة متشابهة.** الأصل اللي بيطلع على شاشة
        // التليفون هو `@mipmap/ic_fg` على خلفية `@color/ic_bg` (الـadaptive icon
        // في `mipmap-anydpi-v26/ic_launcher.xml`). قبل كده كانت هنا `ic_tooth`،
        // رسمة تانية بنفس الفكرة — والدكتور طلب نفس الأصل بالحرف (28/12 23:31).
        androidx.compose.foundation.Image(
            painter = painterResource(R.mipmap.ic_fg),
            contentDescription = null,
            modifier = Modifier.size(72.dp)
                .clip(RoundedCornerShape(18.dp))
                // نفس خلفية أيقونة اللانشر من نفس المصدر (`@color/ic_bg`)، مش لون
                // مكتوب بالإيد — بوابة S21 بتمنع اللون الثابت اللي بيتجاهل اللوحة.
                .background(androidx.compose.ui.res.colorResource(R.color.ic_bg))
                .padding(6.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            clinicName,
            style = TextStyle(fontSize = TS.h2, fontWeight = WeightBold, color = p.text)
        )
        Text("إدارة العيادة", style = TextStyle(fontSize = TS.secondary, color = p.muted))
        Spacer(Modifier.height(18.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .background(p.surface, RoundedCornerShape(22.dp))
                .border(1.dp, p.line, RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Field("البريد الإلكتروني", email, { email = it; error = null }, KeyboardType.Email)
            Field("كلمة السر", password, { password = it; error = null }, password = true)

            if (busy) CardHint("بندخل…")
            (error ?: identityMessage)?.let {
                Text(it, style = TextStyle(fontSize = TS.secondary, color = p.danger))
            }
            note?.let { CardHint(it) }

            if (mustSignOut) {
                GhostBtn("تسجيل الخروج") { state.signOut() }
            } else {
                PrimaryBtn(
                    "دخول",
                    enabled = !busy && email.isNotBlank() && password.isNotBlank()
                ) {
                    busy = true
                    error = null
                    scope.launch {
                        error = signIn(email.trim(), password) { id ->
                            // الدخول بالإيميل والباسورد هو اللي بيفتح البصمة للحساب ده
                            // (SPEC 239/249) — مش أي حساب بيدخل الجهاز.
                            (id as? IdentityState.Ready)?.let { ready ->
                                // حساب مختلف عن اللي كان على الجهاز: تنضيف اللي قبله
                                // وكاش العيادة قبل ما المستودع الجديد يبدأ (مراجعة ١/١).
                                state.beginAccount(ready.uid)
                                BioArm.arm(ctx, ready.uid)
                            }
                            state.onSignedIn(id)
                        }
                        busy = false
                    }
                }
            }

            // الربطين في صف واحد بدون وزن: الأول بياخد اللي محتاجه والتاني بياخد
            // اللي فاضل — وعند 2.0 مفيش فاضل، فـ«نسيت كلمة السر» بتخرج بعرض صفر
            // ومش بتتداس. `FlowRow` بينزل التاني سطر لوحده؛ على 1.0 الشكل زي ما هو.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "مساعد جديد؟ اعمل حساب",
                    style = TextStyle(fontSize = TS.secondary, fontWeight = WeightBold, color = p.primaryDark),
                    modifier = Modifier.clickable { showSignup = true }.padding(vertical = 4.dp)
                )
                Text("·", style = TextStyle(fontSize = TS.secondary, color = p.muted))
                Text(
                    "نسيت كلمة السر",
                    style = TextStyle(fontSize = TS.secondary, fontWeight = WeightBold, color = p.primaryDark),
                    modifier = Modifier.clickable { showReset = true }.padding(vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        CardHint("الدخول بحسابك. لو معاك مساعد جديد، يفتح نفس الرابط ويعمل حساب من «مساعد جديد؟ اعمل حساب».")
        Spacer(Modifier.height(6.dp))
        CardHint("بياناتك على السحابة، ونسخة بتتعمل من الإعدادات.")
    }

    if (showReset) ResetDialog(
        initialEmail = email,
        onDismiss = { showReset = false },
        onSent = { msg -> note = msg; showReset = false }
    )

    if (showSignup) SignupDialog(
        onDismiss = { showSignup = false },
        onDone = { msg -> note = msg; showSignup = false }
    )
}

/**
 * دخول واحد. بترجع رسالة الخطأ أو `null` لو نجحت.
 * الأخطاء كلها جمل عربية واحدة مفهومة — ممنوع «حصل خطأ» من غير سبب (القديم: `authErrorMsg`).
 */
private suspend fun signIn(email: String, password: String, onReady: suspend (IdentityState) -> Unit): String? {
    if (email.isBlank()) return "اكتب الإيميل"
    if (password.isBlank()) return "اكتب كلمة السر"
    if (!Cloud.isReady()) return "محتاج نت عشان تدخل أول مرة — النسخة دي مش مربوطة بالسحابة"
    return try {
        val result = FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password).await()
        val user = result.user ?: return "الدخول رجع من غير حساب"
        val id = IdentityReader.load(user.uid, user.email ?: email)
        if (id is IdentityState.Ready) {
            onReady(id)
            null
        } else {
            // الهوية مش جاهزة (موقوف/مش مربوط/القراءة فشلت): الرسالة بتتقال والشاشة بتفضل.
            onReady(id)
            null
        }
    } catch (e: Exception) {
        // **مفيش تفريق بين «الإيميل مش مسجل» و«الباسورد غلط»** (مراجعة ١/١):
        // الرسالة القديمة كانت بتقول «الإيميل ده مش مسجل»، وده بيخلي شاشة الدخول أداة
        // تسأل: الإيميل ده له حساب في العيادة؟ الرسالة بقت واحدة للاتنين، والقرار
        // نفسه في [com.drbadr.myclinic.core.AuthMessages] عشان يتقاس في تست.
        AuthMessages.signIn(e.message ?: "")
    }
}

@Composable
private fun ResetDialog(initialEmail: String, onDismiss: () -> Unit, onSent: (String) -> Unit) {
    var mail by remember { mutableStateOf(initialEmail) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    GlassAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("استرجاع كلمة السر") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("اكتب إيميلك وهنبعتلك لينك تغيّر منه كلمة السر.")
                Field("الإيميل", mail, { mail = it }, KeyboardType.Email)
                err?.let { Text(it, style = TextStyle(fontSize = TS.secondary, color = LocalPalette.current.danger)) }
                if (busy) CardHint("بيبعت…")
            }
        },
        confirmButton = {
            TextButton(enabled = !busy, onClick = {
                busy = true
                err = null
                scope.launch {
                    when (val r = SettingsStore.sendResetLink(mail)) {
                        is SettingsStore.PasswordResult.Ok -> onSent("لو الإيميل مسجل، اللينك هيوصلك على البريد")
                        is SettingsStore.PasswordResult.Failed -> err = r.message
                    }
                    busy = false
                }
            }) { Text("ابعت اللينك") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

/**
 * «مساعد جديد؟ اعمل حساب» — بيعمل حساب Firebase، وبيكتب مستنده في `users` بحالة
 * `active: false` و`perms: {}` زي القديم بالحرف، وبعدها بيخرج عشان مايفضلش داخل
 * بحساب لسه ما اتفعلش. الدكتور بيلاقيه في «طلبات انضمام» ويوافق.
 */
@Composable
private fun SignupDialog(onDismiss: () -> Unit, onDone: (String) -> Unit) {
    val p = LocalPalette.current
    var name by remember { mutableStateOf("") }
    var mail by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    GlassAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("مساعد جديد؟ اعمل حساب") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Field("الاسم", name, { name = it })
                Field("الإيميل", mail, { mail = it }, KeyboardType.Email)
                Field("كلمة السر", pass, { pass = it }, password = true)
                Field("تأكيد كلمة السر", confirm, { confirm = it }, password = true)
                err?.let { Text(it, style = TextStyle(fontSize = TS.secondary, color = p.danger)) }
                CardHint("الحساب بيفضل موقوف لحد ما الدكتور يفعّله ويحدد صلاحياته.")
                if (busy) CardHint("بنعمل الحساب…")
            }
        },
        confirmButton = {
            TextButton(enabled = !busy, onClick = {
                // **نفس سياسة الباسورد الإجبارية** ([NewPasswordRules]): ٨ حروف +
                // حروف وأرقام. كان هنا شرط ٦ حروف بس، فالباسورد اللي الدكتور ظبّطه
                // على الشاشة الإجبارية كان بيتلف من حوار التسجيل (مراجعة ١/١).
                val policy = NewPasswordRules.problem("", pass, confirm)
                when {
                    name.isBlank() -> err = "اكتب اسمك"
                    mail.isBlank() -> err = "اكتب إيميلك"
                    policy != null -> err = policy
                    !Cloud.isReady() -> err = "محتاج نت عشان تعمل حساب"
                    else -> {
                        busy = true
                        err = null
                        scope.launch {
                            err = createAssistant(name.trim(), mail.trim(), pass) {
                                onDone("طلبك اتبعت — استنى الدكتور يفعّل الحساب")
                            }
                            busy = false
                        }
                    }
                }
            }) { Text("اعمل حساب") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

private suspend fun createAssistant(name: String, email: String, password: String, onOk: () -> Unit): String? {
    return try {
        val auth = FirebaseAuth.getInstance()
        val res = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = res.user?.uid ?: return "الحساب اتعمل بس مفيش معرّف — جرّب تدخل"
        // مستند العضوية: role مساعد، active=false، perms فاضية — الدكتور بس اللي بيفعّله.
        SettingsStore.createAssistantDoc(uid, email, name)
        auth.signOut()
        onOk()
        null
    } catch (e: Exception) {
        val raw = e.message ?: ""
        when {
            // الإيميل المستعمل: الحساب اتعمل ومش حاجة سرية، والمستخدم محتاج يعرف.
            raw.contains("already in use", true) -> "الإيميل ده معمول له حساب بالفعل"
            // الباسورد الضعيف ليه جملته هو: «مش عارفين ندخل» غلط في حوار تسجيل.
            raw.contains("weak", true) -> AuthMessages.WEAK
            else -> AuthMessages.signIn(raw)
        }
    }
}

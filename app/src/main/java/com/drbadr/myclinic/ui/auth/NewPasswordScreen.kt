package com.drbadr.myclinic.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.NewPasswordGate
import com.drbadr.myclinic.core.NewPasswordRules
import com.drbadr.myclinic.core.PasswordChange
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.settings.Field
import com.drbadr.myclinic.ui.settings.PrimaryBtn
import kotlinx.coroutines.launch

/**
 * «اعمل باسورد جديد» — **إجبارية، ومفيش زرار تخطّي** (طلب الدكتور ١/١ ٥:٠٢ ص).
 *
 * بتظهر لأي مستخدم أول ما يفتح التطبيق بعد التحديث، قبل أي شاشة تانية. الشروط في
 * [NewPasswordRules] (٨ حروف · حروف وأرقام · مختلف عن القديم · تأكيد)، والباسورد
 * بيتغيّر على حساب Firebase نفسه — مفيش هاش بيتخزن في التطبيق ولا في السحابة.
 *
 * الشكل نفس ليكود التطبيق: نفس الكارت ونفس الخانات (`Field`) ونفس الزرار
 * (`PrimaryBtn`) اللي شاشة الدخول بتستخدمهم.
 */
@Composable
fun NewPasswordScreen(
    email: String,
    uid: String,
    onDone: () -> Unit,
    onSkip: () -> Unit
) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var old by remember { mutableStateOf("") }
    var fresh by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    // المخرج بيظهر **بعد فشل مش باسورد قديم غلط** وبس (`PasswordChange.skipAllowed`).
    var canSkip by remember { mutableStateOf(false) }

    // **لوح زجاجي في نص الشاشة، مش صفحة** (الدكتور ١/١ ٥:٣٥ ص): «الصورة كانت صفحة
    // بيضا فاضية، مش شكل التطبيق». الخلفية بتتغطى بسحابة خفيفة، واللوح نفسه
    // `FrostedPanel` — نفس الزجاج اللي الشريط السفلي والقوايم والحوارات شغالة بيه.
    Box(
        Modifier.fillMaxSize().background(p.bg)
            // **بتبلع الدوس**: الأوفرلاي بقى فوق التطبيق الحقيقي، والتطبيق اللي تحته
            // لازم مايتدعش عليه وهو لسه ماعملش الباسورد.
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center
    ) {
        // سحابة خفيفة: بتقول «فوق المحتوى» من غير ما تبقى صفحة سودا.
        Box(
            Modifier.fillMaxSize()
                .background(p.text.copy(alpha = if (p.bg.luminance() < 0.35f) 0.32f else 0.14f))
        )
        com.drbadr.myclinic.ui.FrostedPanel(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp).widthIn(max = 460.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Text(
                    "اعمل باسورد جديد",
                    style = TextStyle(fontSize = TS.pageTitle, fontWeight = FontWeight.Bold, color = p.text)
                )
                Spacer(Modifier.height(14.dp))
                Field("الباسورد القديم", old, { old = it; error = null; canSkip = false }, password = true)
                Field("الباسورد الجديد", fresh, { fresh = it; error = null; canSkip = false }, password = true)
                Field("تأكيد الباسورد", confirm, { confirm = it; error = null; canSkip = false }, password = true)
                error?.let {
                    Spacer(Modifier.height(6.dp))
                    Text(it, style = TextStyle(fontSize = TS.secondary, color = p.danger))
                }
                // **مخرج لما التغيير يفشل لسبب مش باسورد قديم غلط** (١/١): الشاشة دي
                // إجبارية، ولما التغيير فشل قفلت العيادة كلها. المخرج ده مايفتحش باب
                // لحد مش عارف الباسورد، ومابيتحفظش — الشاشة بترجع في أول فتحة.
                if (canSkip) {
                    Spacer(Modifier.height(10.dp))
                    com.drbadr.myclinic.ui.settings.GhostBtn("غيّر بعدين") { onSkip() }
                }
                Spacer(Modifier.height(12.dp))
                PrimaryBtn(
                    "احفظ الباسورد",
                    enabled = !busy && old.isNotBlank() && fresh.isNotBlank() && confirm.isNotBlank()
                ) {
                    val problem = NewPasswordRules.problem(old, fresh, confirm)
                    if (problem != null) {
                        error = problem
                        return@PrimaryBtn
                    }
                    busy = true
                    error = null
                    scope.launch {
                        val res = PasswordChange.apply(email, old, fresh)
                        busy = false
                        if (res.ok) {
                            NewPasswordGate.markDone(ctx, uid)
                            // الشاشة بتختفي من قدامه ويدخل عادي (الدكتور ١/١ ٥:٣٥ ص).
                            onDone()
                        } else {
                            error = res.message
                            canSkip = res.canSkip
                        }
                    }
                }
            }
        }
    }
}

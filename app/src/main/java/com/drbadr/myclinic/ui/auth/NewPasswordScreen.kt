package com.drbadr.myclinic.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.NewPasswordGate
import com.drbadr.myclinic.core.NewPasswordRules
import com.drbadr.myclinic.core.PasswordChange
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.settings.CardHint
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
    onDone: () -> Unit
) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var old by remember { mutableStateOf("") }
    var fresh by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(p.bg)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 26.dp)
                .widthIn(max = 520.dp)
        ) {
            Text(
                "اعمل باسورد جديد",
                style = TextStyle(fontSize = TS.pageTitle, fontWeight = FontWeight.Bold, color = p.text)
            )
            Spacer(Modifier.height(6.dp))
            CardHint("لازم تغيّر باسوردك قبل ما تدخل. مفيش تخطّي.")

            Spacer(Modifier.height(16.dp))
            Box(
                Modifier.fillMaxWidth()
                    .background(p.surface, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Field("الباسورد القديم", old, { old = it; error = null }, password = true)
                    Field("الباسورد الجديد", fresh, { fresh = it; error = null }, password = true)
                    Field("تأكيد الباسورد", confirm, { confirm = it; error = null }, password = true)
                    CardHint("٨ حروف على الأقل · حروف وأرقام · مختلف عن القديم")
                    error?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, style = TextStyle(fontSize = TS.secondary, color = p.danger))
                    }
                    Spacer(Modifier.height(10.dp))
                    if (busy) CardHint("بنغيّر الباسورد…")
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
                                onDone()
                            } else {
                                error = res.message
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.drbadr.myclinic.ui

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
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

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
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
            Button(onClick = {
                if (activity == null) {
                    message = "مفيش بصمة متسجلة على الموبايل — ادخل بالباسورد"
                    state.diag.record(Guards.LOCK, "القفل مالوش activity", "اتعرضت رسالة مع طريق للباسورد")
                } else {
                    promptBiometric(activity, onOk = { state.onUnlocked() }, onFail = { why -> message = why })
                }
            }) { Text("افتح بالبصمة") }

            message?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = { state.onUnlocked() }) { Text("دخول بالباسورد") }
            }
        }
    }
}

fun canUseBiometric(activity: FragmentActivity): Boolean {
    val mgr = BiometricManager.from(activity)
    return mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
        BiometricManager.BIOMETRIC_SUCCESS
}

fun promptBiometric(activity: FragmentActivity, onOk: () -> Unit, onFail: (String) -> Unit) {
    if (!canUseBiometric(activity)) {
        onFail("مفيش بصمة متسجلة على الموبايل — سجّلها من إعدادات الجهاز، أو ادخل بالباسورد")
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
                onFail("مقدرتش أتأكد من البصمة: $errString")
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("افتح My clinic")
        .setSubtitle("بصمة أو وش")
        .setNegativeButtonText("بالباسورد")
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        .build()
    prompt.authenticate(info)
}

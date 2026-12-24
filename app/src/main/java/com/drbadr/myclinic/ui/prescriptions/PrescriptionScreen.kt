package com.drbadr.myclinic.ui.prescriptions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.Route

/**
 * شاشة الروشتات (SPEC 4.9): القايمة + «+ روشتة جديدة».
 * الورقة والطباعة في PrescriptionPrint.kt، والفورم في PrescriptionForm.kt.
 */
@Composable
fun PrescriptionsTab(state: AppState) {
    val ready = state.identity as? IdentityState.Ready
    if (ready == null || !ready.can("prescribe")) {
        RxRefused(state, ready)
        return
    }
    val all = state.repo.prescriptions().sortedByDescending { it.at }
    // الشاشات الفرعية (الفورم والورقة) بتتعرض جوه نفس التاب، عشان App.kt مايتلمسش.
    var notice by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("الروشتات", style = MaterialTheme.typography.titleLarge)
                Text("${all.size} روشتة", style = MaterialTheme.typography.bodyMedium)
            }
            Button(onClick = { notice = "روشتة جديدة بتبدأ باختيار المريض" }) { Text("+ روشتة جديدة") }
        }
        notice?.let {
            Text(it, Modifier.padding(horizontal = 14.dp), style = MaterialTheme.typography.bodyMedium)
        }
        if (all.isEmpty()) {
            RxEmpty("مفيش روشتات لسه. أول روشتة بتبدأ باختيار المريض.")
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(all, key = { it.id }) { rx ->
                    RxPlaceholderRow(
                        title = rx.patientName,
                        sub = Fmt.date(rx.at) + " · " + rx.lines.size + " دوا",
                        onOpen = { notice = "ورقة " + rx.patientName }
                    )
                }
            }
        }
    }
}

@Composable
fun RxPlaceholderRow(title: String, sub: String, onOpen: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(sub, style = MaterialTheme.typography.bodyMedium)
            }
            OutlinedButton(onClick = onOpen) { Text("فتح") }
        }
    }
}

@Composable
fun RxEmpty(text: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 34.dp)) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** الرفض بسبب الصلاحية: الشاشة بتفتح وتقول السبب وجنبه فعل (SPEC 3.2). */
@Composable
fun RxRefused(state: AppState, ready: IdentityState.Ready?) {
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("الروشتات", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "الحساب ده مش مسموح له بالروشتات. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات.",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(12.dp))
            if (ready != null && ready.role == Role.ADMIN) {
                Button(onClick = { state.open(Route.Settings) }) { Text("افتح الإعدادات ← المستخدمين") }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { state.open(Route.Home) }) { Text("روح للرئيسية") }
                    OutlinedButton(onClick = { state.open(Route.Settings) }) { Text("اطلب من الدكتور يفعّلها") }
                }
            }
        }
    }
}

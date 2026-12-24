package com.drbadr.myclinic.ui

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.can

/**
 * شاشة الروشتات (SPEC 4.9): القايمة + «+ روشتة جديدة»، والفورم والورقة جوه نفس التاب
 * عشان App.kt مايتلمسش. الطباعة من صف الروشتة ومن شاشة الروشتة نفسها (SPEC 8.3).
 */
@Composable
fun PrescriptionsTab(state: AppState) {
    val ready = state.identity as? IdentityState.Ready
    if (ready == null || !ready.can("prescribe")) {
        RxRefused(state, ready)
        return
    }
    val ctx = LocalContext.current
    val store = RxStore.of(state)
    val all = (store.added + state.repo.prescriptions().filter { it.id !in store.removed })
        .sortedByDescending { it.at }

    var picking by remember { mutableStateOf(false) }
    var formFor by remember { mutableStateOf<Patient?>(null) }
    var viewing by remember { mutableStateOf<Prescription?>(null) }
    var askDelete by remember { mutableStateOf<Prescription?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }

    val openView = viewing
    val openForm = formFor
    when {
        openView != null -> PrescriptionView(state, openView, onClose = { viewing = null })
        openForm != null -> PrescriptionForm(
            state = state,
            patient = openForm,
            onClose = { formFor = null },
            onSaved = { notice = it }
        )
        picking -> RxPatientPicker(
            patients = state.repo.patients(),
            onPick = { picking = false; formFor = it },
            onClose = { picking = false }
        )
        else -> Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("الروشتات", style = MaterialTheme.typography.titleLarge)
                    Text("${all.size} روشتة", style = MaterialTheme.typography.bodyMedium)
                }
                Button(onClick = { picking = true }) { Text("+ روشتة جديدة") }
            }
            notice?.let {
                Text(it, Modifier.padding(horizontal = 14.dp), style = MaterialTheme.typography.bodyMedium)
            }
            if (all.isEmpty()) {
                RxEmpty("مفيش روشتات لسه. أول روشتة بتبدأ باختيار المريض.")
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(all, key = { it.id }) { rx ->
                        RxListRow(
                            name = rx.patientName,
                            date = Fmt.date(rx.at),
                            count = rx.lines.count { it.drugEn.isNotBlank() },
                            firstDrug = rx.lines.firstOrNull { it.drugEn.isNotBlank() }?.drugEn ?: "من غير دوا",
                            onOpen = { viewing = rx },
                            onPrint = {
                                val notes = store.notesOf[rx.id] ?: ""
                                val patient = state.repo.patient(rx.patientId)
                                val sheet = RxPrintPage.pages(
                                    ctx, rx, patient, notes, state.repo as? ClinicInfo
                                )
                                RxPdf.print(ctx, sheet, "روشتة-${rx.patientName}", RxPrintPage.PX_W, RxPrintPage.PX_H)
                            },
                            onDelete = { askDelete = rx }
                        )
                    }
                }
            }
        }
    }

    askDelete?.let { rx ->
        AlertDialog(
            onDismissRequest = { askDelete = null },
            title = { Text("مسح الروشتة؟") },
            text = { Text("روشتة ${rx.patientName} هتتشال. مش هينفع ترجع تاني.") },
            confirmButton = {
                TextButton(onClick = {
                    store.delete(rx.id)
                    askDelete = null
                }) { Text("امسح") }
            },
            dismissButton = { TextButton(onClick = { askDelete = null }) { Text("رجوع") } }
        )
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

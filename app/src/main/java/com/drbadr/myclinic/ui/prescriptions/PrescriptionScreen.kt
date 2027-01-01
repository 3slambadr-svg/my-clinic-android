package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Fmt
import kotlinx.coroutines.launch
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.loadError
import com.drbadr.myclinic.ui.GlassAlertDialog

/**
 * شاشة الروشتات (SPEC 4.9): القايمة + «+ روشتة جديدة»، والفورم والورقة جوه نفس التاب
 * عشان App.kt مايتلمسش. الطباعة من صف الروشتة ومن شاشة الروشتة نفسها (SPEC 8.3).
 *
 * **القايمة من المستودع وحده.** قبل كده كانت `store.added + repo.prescriptions()`:
 * نفس الروشتة مرتين بنفس المفتاح في `LazyColumn`، والتطبيق بيقفل بعد «حفظ الروشتة».
 * والحذف بقى حذف حقيقي على السحابة (`deletePrescription`)، مش شيل من ليستة جلسة.
 */
@Composable
fun PrescriptionsTab(state: AppState) {
    val me = state.identity as? IdentityState.Ready
    if (me == null || !me.can("prescribe")) {
        RxRefused(state, me)
        return
    }
    val ctx = LocalContext.current
    val store = RxStore.of(state)
    // Route.PrescriptionsFor بيسيب معرّف المريض في state.rxPatient — التاب بيحترمه
    // ويفلتر عليه، و«اعرض الكل» بيرجّعه للقايمة كلها.
    val forPatient = state.rxPatient
    // حالة القراية: القايمة الفاضية معناها «مفيش روشتات» **بس** بعد ما القراية تخلص.
    // من غير الحارس ده الشاشة كانت بتقول «مفيش روشتات لسه» وهي لسه بتقرا، في أول
    // ثانية بعد الدخول (نفس اللي `AccountsScreen` بيمنعه).
    val loaded = state.repo.isReady()
    val failed = state.repo.loadError()
    val cantRead = state.repo.couldNotRead()
    val all = if (!loaded || cantRead) emptyList() else state.repo.prescriptions()
        .filter { forPatient == null || it.patientId == forPatient }
        .sortedByDescending { it.at }

    var picking by remember { mutableStateOf(false) }
    var formFor by remember { mutableStateOf<Patient?>(null) }
    var viewing by remember { mutableStateOf<Prescription?>(null) }
    var askDelete by remember { mutableStateOf<Prescription?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    val uiScope = rememberCoroutineScope()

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
            // اختيار المريض اللي هتتكتب له الروشتة: مش تصفح.
            patients = state.repo.patientsForLookup(),
            onPick = { picking = false; formFor = it },
            onClose = { picking = false }
        )
        else -> Column(Modifier.fillMaxSize()) {
            // نفس RxTab: عدّاد في الأول («مفيش روشتات» / «روشتة واحدة» / «N روشتة»)
            // وزرار «+ روشتة». العنوان في التوب بار، مش هنا.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (loaded && !cantRead) Ar.prescriptions(all.size) else "",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(onClick = { picking = true }) { Text("+ روشتة") }
            }
            if (forPatient != null) {
                val who = state.repo.patient(forPatient)?.name ?: ""
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "روشتات " + who,
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = { state.rxPatient = null }) { Text("اعرض الكل") }
                }
            }
            notice?.let {
                Text(it, Modifier.padding(horizontal = 14.dp), style = MaterialTheme.typography.bodyMedium)
            }
            if (!loaded || cantRead) {
                RxEmpty(
                    when {
                        failed != null -> "الروشتات ما اتحمّلتش من السحابة."
                        cantRead -> "مفيش نت ومفيش حاجة محفوظة على التليفون."
                        else -> "الروشتات بتتحمّل…"
                    }
                )
                if (failed != null || cantRead) TextButton(
                    onClick = { (state.repo as? FirestoreRepo)?.loadAll { _, _ -> state.bumpRevision() } },
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) { Text("جرّب تاني") }
            } else if (all.isEmpty()) {
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(all, key = { it.id }) { rx ->
                        RxListRow(
                            name = rx.patientName,
                            date = Fmt.date(rx.at),
                            count = rx.lines.count { it.drugEn.isNotBlank() },
                            firstDrug = rx.lines.firstOrNull { it.drugEn.isNotBlank() }?.drugEn ?: "",
                            canDelete = me.can("delete"),
                            onOpen = { viewing = rx },
                            onPrint = {
                                // الملاحظات من السجل نفسه — بقت بتتحفظ مع الروشتة في
                                // `addPrescription`، فمفيش نسخة تانية في الجلسة.
                                // السن من ملف المريض لو مسجّل، وإلا الخانة فاضية.
                                val age = state.repo.patient(rx.patientId)?.age
                                // نفس ورقته (هيدر العيادة المطبوع في الصورة) على A4 حقيقي،
                                // ورقة ورقة (ورقة A4 = 34.8 ميجا في الرام).
                                RxPdf.printRx(
                                    ctx = ctx,
                                    rx = rx,
                                    age = age,
                                    notes = rx.notes,
                                    onResult = { ok, why ->
                                        uiScope.launch {
                                            if (!ok) notice = "الطباعة ماحصلتش: " + (why ?: "سبب غير معروف")
                                        }
                                    }
                                )
                            },
                            onDelete = { askDelete = rx }
                        )
                    }
                }
            }
        }
    }

    askDelete?.let { rx ->
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { askDelete = null },
            title = { Text("تحذف الروشتة دي؟") },
            text = { Text("تحذف روشتة ${rx.patientName}؟") },
            confirmButton = {
                TextButton(onClick = {
                    notice = store.delete(state, rx.id)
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
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RxRefused(state: AppState, ready: IdentityState.Ready?) {
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("الروشتات", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "كتابة الروشتات مش من صلاحيات الحساب ده.",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(12.dp))
            if (ready != null && ready.role == Role.ADMIN) {
                Button(onClick = { state.open(Route.Settings) }) { Text("افتح الإعدادات ← المستخدمين") }
            } else {
                // زرارين في صف ثابت: التاني («اطلب من الدكتور يفعّلها») أطول من المساحة
                // اللي بيفضل بعد الأول عند 2.0، فكان بيتزنق لكلمة مقطوعة ومش مقروء.
                // `FlowRow` بينزله سطر لوحده — نفس اللي باقي الشاشات بتعمله.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { state.open(Route.Home) }) { Text("روح للرئيسية") }
                    OutlinedButton(onClick = { state.open(Route.Settings) }) { Text("اطلب من الدكتور يفعّلها") }
                }
            }
        }
    }
}

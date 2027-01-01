package com.drbadr.myclinic.ui.themed

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Drug
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Wa
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.core.drugPickerView
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.loadError
import com.drbadr.myclinic.core.patientMatches
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Palette
import androidx.compose.ui.graphics.Color
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.RxDraft
import com.drbadr.myclinic.ui.RxFile
import com.drbadr.myclinic.ui.RxPaper
import com.drbadr.myclinic.ui.RxPdf
import com.drbadr.myclinic.ui.RxShare
import com.drbadr.myclinic.ui.RxStore
import com.drbadr.myclinic.ui.RxText
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.skinClickable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * شاشة «الروشتة» بالثيمات الستة: `royal_gold` · `glass` · `bubbly` · `neon` · `minimal` · `brutal`.
 *
 * **الوظيفة زي ما هي بالحرف.** نفس الـstate ونفس الـcallbacks ونفس قواعد الحفظ
 * والطباعة والواتساب اللي في `PrescriptionsTab` / `PrescriptionForm` / `PrescriptionView`
 * / `RxPatientPicker` / `MedicinePicker` — اللي اتغيّر هو الرسم بس.
 *
 * **اعتماد واحد على الليدر:** زرار «حفظ الروشتة» بينادي `RxStore.saveDraft(...)`
 * (التوقيع مكتوب عند موضع النداء). الدالة دي لسه مش موجودة — الليدر بيطلّعها من
 * `PrescriptionForm` عشان منطق الحفظ يفضل مكان واحد. لحد ما تتضاف، الكومبايل
 * هيقف على الرمز ده وبس.
 *
 * **الأرقام كلها من مواصفة الثيمات** (`theme-design-spec.md` + CSS النموذج):
 * - جسم الشاشة: 12 فوق / 14 يمين وشمال / 20 تحت، والمسافة بين العناصر 12
 *   (هادي: 16/16/22 ومسافة 16).
 * - كارت: نصف القطر من `SkinShapes.card`، والحشو من `SkinShapes.cardPadding`،
 *   والحد من `SkinShapes.hairline` (وعرضه `borderWidth`)، والظل من `Skin.cardStyle`
 *   و`Skin.cardShadow` — يعني كل رقم بيتغيّر من الثيم نفسه، مفيش رقم مخترع هنا.
 * - زر: حشو 10/14، نص 12.5/700، نصف القطر = نصف قطر الحقل = `SkinShapes.chip`
 *   (المواصفة: «حقل الإدخال = نصف قطر الزر»).
 * - شيبس/صف: 4/8 و10/700.
 * - حقل: 10/12، خلفية `surface`، حد `line`، نص 12.5.
 *
 * **الخطوط بـdp مش sp** ([rxText] بتحوّل dp لـsp من كثافة الشاشة): تكبير خط النظام
 * مابيكسرش الكروت ولا الشيبس، وده شرط المواصفة (بند ١٠ في قسم ٧).
 *
 * **مفيش لون مكتوب هنا**: كل لون من `LocalPalette` (اللي بيتغذّى من `Skin.light` /
 * `Skin.dark`) أو من حقول `Skin`. بوابة `S21` هتفشل على أي `Color(0x…)`.
 *
 * **الثيم الافتراضي مش هنا**: `Skins.DEFAULT_ID` بيفضل على `PrescriptionsTab` الحالية
 * بالحرف، والتوصيل في `ui/themed/Wiring.kt` عند الليدر.
 */
@Composable
fun ThemedPrescriptionScreen(
    state: AppState,
    skin: Skin = LocalSkin.current
) {
    // الصلاحية: نفس بوابة `PrescriptionsTab` — الشاشة بتفتح وتقول السبب وجنبه فعل.
    val me = state.identity as? IdentityState.Ready
    if (me == null || !me.can("prescribe")) {
        ThemedRxRefused(state)
        return
    }

    val ctx = LocalContext.current
    val store = RxStore.of(state)
    // Route.PrescriptionsFor بيسيب معرّف المريض في state.rxPatient — التاب بيحترمه.
    val forPatient = state.rxPatient
    // عدّاد الكتابات: المرآة قايمة عادية مش observable، فمن غير القراية دي القايمة
    // مابتتحدّثش بعد الحفظ أو المسح (نفس `state.revision` في باقي الشاشات).
    val rev = state.revision
    val loaded = state.repo.isReady()
    val failed = state.repo.loadError()
    val cantRead = state.repo.couldNotRead()
    val all = remember(rev, forPatient, loaded, cantRead) {
        if (!loaded || cantRead) {
            emptyList()
        } else {
            state.repo.prescriptions()
                .filter { forPatient == null || it.patientId == forPatient }
                .sortedByDescending { it.at }
        }
    }

    var picking by remember { mutableStateOf(false) }
    var formFor by remember { mutableStateOf<Patient?>(null) }
    var viewing by remember { mutableStateOf<Prescription?>(null) }
    var askDelete by remember { mutableStateOf<Prescription?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    val uiScope = rememberCoroutineScope()

    val openView = viewing
    val openForm = formFor
    when {
        openView != null -> ThemedRxView(state = state, rx = openView, onClose = { viewing = null })
        openForm != null -> ThemedRxForm(
            state = state,
            patient = openForm,
            onClose = { formFor = null },
            onSaved = { notice = it }
        )
        picking -> ThemedRxPicker(
            patients = state.repo.patientsForLookup(),
            onPick = { picking = false; formFor = it },
            onClose = { picking = false }
        )
        else -> ThemedRxList(
            state = state,
            skin = skin,
            count = all.size,
            loaded = loaded,
            failed = failed,
            cantRead = cantRead,
            all = all,
            forPatient = forPatient,
            notice = notice,
            canDelete = me.can("delete"),
            onNew = { picking = true },
            onClearFilter = { state.rxPatient = null },
            onOpen = { viewing = it },
            onPrint = { rx ->
                // الملاحظات من السجل نفسه، والسن من ملف المريض لو مسجّل.
                val age = state.repo.patient(rx.patientId)?.age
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
            onDelete = { askDelete = it },
            onRetry = {
                (state.repo as? FirestoreRepo)?.loadAll { _, _ -> state.bumpRevision() }
            }
        )
    }

    askDelete?.let { rx ->
        GlassAlertDialog(
            onDismissRequest = { askDelete = null },
            // مسح الروشتة هدّام — الحوار بيتلوّن أحمر.
            destructive = true,
            title = { Text("تحذف الروشتة دي؟", style = rxText(13.5f, FontWeight.Bold)) },
            text = { Text("تحذف روشتة ${rx.patientName}؟", style = rxText(12.5f)) },
            confirmButton = {
                TextButton(onClick = {
                    notice = store.delete(state, rx.id)
                    askDelete = null
                }) { Text("امسح", style = rxText(12.5f, FontWeight.Bold)) }
            },
            dismissButton = {
                TextButton(onClick = { askDelete = null }) { Text("رجوع", style = rxText(12.5f)) }
            }
        )
    }
}

// =====================================================================================
// القايمة
// =====================================================================================

@Composable
private fun ThemedRxList(
    state: AppState,
    skin: Skin,
    count: Int,
    loaded: Boolean,
    failed: String?,
    cantRead: Boolean,
    all: List<Prescription>,
    forPatient: String?,
    notice: String?,
    canDelete: Boolean,
    onNew: () -> Unit,
    onClearFilter: () -> Unit,
    onOpen: (Prescription) -> Unit,
    onPrint: (Prescription) -> Unit,
    onDelete: (Prescription) -> Unit,
    onRetry: () -> Unit
) {
    val p = LocalPalette.current
    val bodyPad = bodyPadding()
    Column(Modifier.fillMaxSize()) {
        // هيدر الشاشة: العدّاد وزرار «+ روشتة». نفس اللي `RxTab` بتعمله، بالحشو
        // اللي في المواصفة (12 فوق / 14 على الجنب / 10 تحت) بدل 10/14.
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = bodyPad.side, end = bodyPad.side, top = bodyPad.top, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (loaded && !cantRead) Ar.prescriptions(count) else "",
                style = rxText(11f),
                color = p.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            RxPrimaryButton(text = "+ روشتة", skin = skin, onClick = onNew)
        }

        if (forPatient != null) {
            val who = state.repo.patient(forPatient)?.name ?: ""
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = bodyPad.side),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "روشتات " + who,
                    modifier = Modifier.weight(1f),
                    style = rxText(12.5f, FontWeight.Bold),
                    color = p.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                TextButton(onClick = onClearFilter) {
                    Text("اعرض الكل", style = rxText(12f, FontWeight.Bold), color = p.primary)
                }
            }
        }

        notice?.let {
            Text(
                text = it,
                modifier = Modifier.padding(horizontal = bodyPad.side, vertical = 4.dp),
                style = rxText(11f),
                color = p.muted
            )
        }

        when {
            !loaded || cantRead -> {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = bodyPad.side, vertical = 20.dp)
                ) {
                    Text(
                        text = when {
                            failed != null -> "الروشتات ما اتحمّلتش من السحابة."
                            cantRead -> "مفيش نت ومفيش حاجة محفوظة على التليفون."
                            else -> "الروشتات بتتحمّل…"
                        },
                        style = rxText(12f),
                        color = p.muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (failed != null || cantRead) {
                        Spacer(Modifier.height(10.dp))
                        RxGhostButton(
                            text = "جرّب تاني",
                            skin = skin,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onRetry
                        )
                    }
                }
            }
            all.isEmpty() -> {
                // نفس الشاشة الحالية: مفيش جسم لما القايمة فاضية — العدّاد فوق بيقول
                // «مفيش روشتات». مفيش نص زيادة اتضاف.
                Spacer(Modifier.height(4.dp))
            }
            else -> {
                LazyColumn(Modifier.fillMaxSize().screenBottomInset()) {
                    items(all, key = { it.id }) { rx ->
                        ThemedRxRow(
                            skin = skin,
                            name = rx.patientName,
                            date = Fmt.date(rx.at),
                            count = rx.lines.count { it.drugEn.isNotBlank() },
                            firstDrug = rx.lines.firstOrNull { it.drugEn.isNotBlank() }?.drugEn ?: "",
                            canDelete = canDelete,
                            onOpen = { onOpen(rx) },
                            onPrint = { onPrint(rx) },
                            onDelete = { onDelete(rx) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * صف الروشتة: أفاتار بحرف الاسم، الاسم، وتحته «التاريخ · دواء واحد/N أدوية · أول دوا»،
 * وجنبه «طباعة» وسلة (لصاحب صلاحية الحذف بس). الدوس على الصف بيفتح الروشتة.
 *
 * نفس أبعاد صف المريض في المواصفة: أفاتار 36، حشو 10/12، المسافة 10.
 */
@Composable
private fun ThemedRxRow(
    skin: Skin,
    name: String,
    date: String,
    count: Int,
    firstDrug: String,
    canDelete: Boolean,
    onOpen: () -> Unit,
    onPrint: () -> Unit,
    onDelete: () -> Unit
) {
    val p = LocalPalette.current
    ClinicCard(
        modifier = Modifier
            .skinClickable { onOpen() }
            .semantics { contentDescription = "فتح" }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(36.dp)
                    .background(p.primaryWeak, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.trim().take(1),
                    style = rxText(10.2f, FontWeight.Bold),
                    color = p.primaryDark,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(
                    text = name,
                    style = rxText(13f, FontWeight.Bold),
                    color = p.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = date + " · " + (if (count == 1) "دواء واحد" else "$count أدوية") +
                        if (firstDrug.isBlank()) "" else " · " + firstDrug,
                    style = rxText(10.5f),
                    color = p.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(onClick = onPrint) {
                Text(
                    text = "طباعة",
                    style = rxText(12f, FontWeight.Bold),
                    color = p.primary,
                    maxLines = 1,
                    softWrap = false
                )
            }
            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "مسح الروشتة",
                        tint = p.danger
                    )
                }
            }
        }
    }
}

// =====================================================================================
// اختيار المريض
// =====================================================================================

/**
 * أول خطوة في الروشتة: اختيار المريض (SPEC 4.9). بحث بالاسم أو بالتليفون بنفس مطابقة
 * الهيدر ([patientMatches])، والنتايج بتظهر وهو بيكتب، والدوس على المريض بيفتح الروشتة.
 */
@Composable
private fun ThemedRxPicker(
    patients: List<Patient>,
    onPick: (Patient) -> Unit,
    onClose: () -> Unit
) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val bodyPad = bodyPadding()
    var query by remember { mutableStateOf("") }
    val q = query.trim()
    val found = if (q.isEmpty()) patients else patients.filter {
        patientMatches(q, it.name, it.phone)
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberKeptScroll("themed-prescriptionpicker:1"))
            .screenBottomInset()
            .padding(start = bodyPad.side, end = bodyPad.side, top = bodyPad.top, bottom = bodyPad.bottom)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "اختار المريض",
                modifier = Modifier.weight(1f),
                style = rxText(19f, FontWeight.Bold),
                color = p.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            RxGhostButton(text = "إلغاء", skin = skin, onClick = onClose)
        }
        Spacer(Modifier.height(bodyPad.gap))
        RxField(
            value = query,
            onValueChange = { query = it },
            label = "اكتب اسم المريض أو رقم تليفونه",
            skin = skin,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(bodyPad.gap))
        if (found.isEmpty()) {
            Text(
                text = "مفيش مريض بالاسم أو الرقم ده",
                style = rxText(12f),
                color = p.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
            )
        } else {
            found.forEach { patient ->
                ClinicCard(modifier = Modifier.skinClickable { onPick(patient) }) {
                    Column {
                        Text(
                            text = patient.name,
                            style = rxText(13f, FontWeight.Bold),
                            color = p.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (patient.phone.isBlank()) "من غير رقم" else patient.phone,
                            style = rxText(10.5f),
                            color = p.muted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================================
// كتابة الروشتة
// =====================================================================================

/**
 * فورم الروشتة (SPEC 4.9): المريض، التاريخ، الأدوية، الملاحظات، الحفظ.
 *
 * **قواعد الحفظ زي `PrescriptionForm` بالحرف**: أول روشتة بتحفظ جرعة الدوا اللي لسه
 * من غير جرعة، والجرعة اللي في الروشتة هي اللي بتتطبع، والرسالة بتقول حالة الكتابة
 * الحقيقية (اتحفظت / على الجهاز / ماتحفظتش).
 */
@Composable
private fun ThemedRxForm(
    state: AppState,
    patient: Patient,
    onClose: () -> Unit,
    onSaved: (String) -> Unit = {}
) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val bodyPad = bodyPadding()
    val drafts = remember { mutableStateListOf(RxDraft("", "")) }
    var dateText by remember { mutableStateOf(Fmt.date(LocalDate.now())) }
    // اليوم اللي الفورم فتح عليه: الخانة اللي فضلت على «النهاردة» بتتحرك مع اليوم لو
    // الحفظ حصل بعد نص الليل.
    val openedOn = remember { LocalDate.now() }
    var notes by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var active by remember { mutableStateOf(0) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberKeptScroll("themed-prescriptionform:1"))
            .screenBottomInset()
            .padding(start = bodyPad.side, end = bodyPad.side, top = bodyPad.top, bottom = bodyPad.bottom)
    ) {
        Text(
            text = patient.name,
            style = rxText(19f, FontWeight.Bold),
            color = p.text,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (patient.phone.isBlank()) "المريض ملوش رقم مسجّل" else patient.phone,
            style = rxText(11f),
            color = p.muted,
            maxLines = 1
        )
        Spacer(Modifier.height(bodyPad.gap))

        ClinicCard {
            Column {
                RxField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = "التاريخ",
                    skin = skin,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))

                drafts.forEachIndexed { i, d ->
                    // نفس ترتيب الورقة: الرقم والاسم على الشمال والجرعة على اليمين.
                    // الصف بيتفرض LTR صريح، لأن في RTL أول عنصر بيقعد على اليمين فيتقلب.
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${i + 1}.",
                                modifier = Modifier.width(22.dp),
                                style = rxText(13f),
                                color = p.muted
                            )
                            // الخانتين جوّه الصف الـLTR: اللف بالـRtl بيخص الخانة نفسها
                            // (النص والمؤشر والليبل) — مكانها في الصف لسه بيحدده الـRow.
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                RxField(
                                    value = d.name,
                                    onValueChange = { d.name = it; active = i },
                                    label = "اسم الدواء",
                                    skin = skin,
                                    modifier = Modifier.weight(0.55f)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                RxField(
                                    value = d.dose,
                                    onValueChange = { d.dose = it },
                                    label = "الجرعة (مثال: قرص كل 8 ساعات)",
                                    skin = skin,
                                    modifier = Modifier.weight(0.45f)
                                )
                            }
                            // «مسح» بالكلمة والأيقونة زي الحالية بالحرف.
                            TextButton(onClick = {
                                if (drafts.size == 1) {
                                    d.name = ""
                                    d.dose = ""
                                } else {
                                    drafts.removeAt(i)
                                    // المؤشر كان بيفضل على رقم السطر القديم — الحذف
                                    // بيصلّح المؤشر معاه.
                                    active = when {
                                        active > i -> active - 1
                                        active >= drafts.size -> drafts.size - 1
                                        else -> active
                                    }
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = null,
                                    tint = p.danger
                                )
                                Text("مسح", style = rxText(11f), color = p.danger, maxLines = 1)
                            }
                        }
                    }
                    if (active == i) {
                        ThemedMedicinePicker(
                            state = state,
                            skin = skin,
                            query = d.name,
                            onPick = { m ->
                                // الجرعة بتتملا **لو الخانة فاضية بس** — الدوا اللي مالهوش
                                // جرعة محفوظة مايمسحش اللي الدكتور كتبه بإيده.
                                d.name = m.name
                                if (d.dose.isBlank()) d.dose = m.dose
                            }
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }

                Spacer(Modifier.height(2.dp))
                RxGhostButton(
                    text = "+ دواء",
                    skin = skin,
                    onClick = { drafts.add(RxDraft()) }
                )
            }
        }

        Spacer(Modifier.height(bodyPad.gap))
        ClinicCard {
            RxField(
                value = notes,
                onValueChange = { notes = it },
                label = "ملاحظات / تعليمات",
                skin = skin,
                singleLine = false,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RxPrimaryButton(
                text = "حفظ الروشتة",
                skin = skin,
                onClick = {
                    // **منطق الحفظ مكان واحد بس.** النسخة اللي كانت هنا (منقولة بالحرف من
                    // `PrescriptionForm`) اتشالت بقرار الليدر: `RxStore.saveDraft` هتتطلع من
                    // `PrescriptionForm` وتتنادى من الشاشتين، فالنسختين مايفترقوش بعدين.
                    //
                    // التوقيع المطلوب (جوه `RxStore` في `PrescriptionForm.kt`):
                    //   fun saveDraft(
                    //       state: AppState, patient: Patient, drafts: List<RxDraft>,
                    //       dateText: String, notes: String, openedOn: LocalDate,
                    //       onSaved: (String) -> Unit, onClose: () -> Unit
                    //   ): String   // الرسالة اللي تتعرض للدكتور
                    // والجسم هو نفسه اللي كان في `onClick` بتاع «حفظ الروشتة».
                    message = RxStore.of(state).saveDraft(
                        state = state,
                        patient = patient,
                        drafts = drafts,
                        dateText = dateText,
                        notes = notes,
                        openedOn = openedOn,
                        onSaved = onSaved,
                        onClose = onClose
                    )
                }
            )
            RxGhostButton(text = "إغلاق", skin = skin, onClick = onClose)
        }
        message?.let {
            Spacer(Modifier.height(10.dp))
            Text(text = it, style = rxText(11f), color = p.muted)
        }
    }
}

/**
 * قايمة الأدوية المحفوظة (SPEC 4.9): بتفلتر بالعربي وانت بتكتب، وكل دوا جنبه جرعته
 * المحفوظة، والدوس عليه بيحطه في الروشتة، ومسح الدوا بيسأل الأول.
 *
 * نفس منطق `MedicinePicker` بالحرف — بس صفوف مفصولة بخط رفيع جوه كارت الفورم،
 * مش كارت جوه كارت.
 */
@Composable
private fun ThemedMedicinePicker(
    state: AppState,
    skin: Skin,
    query: String,
    onPick: (Drug) -> Unit
) {
    val p = LocalPalette.current
    val store = RxStore.of(state)
    // القايمة في المستودع (ليستة عادية مش observable): من غير العدّادين دول الإضافة
    // والمسح مابيبانوش على الشاشة (P27).
    var localRev by remember { mutableStateOf(0) }
    val appRev = state.revision
    val all = remember(appRev, localRev) { store.medicines(state) }
    val view = drugPickerView(all, query)
    val q = view.typed
    val found = view.found
    var askDelete by remember { mutableStateOf<Drug?>(null) }
    var note by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxWidth().padding(top = 2.dp)) {
        if (found.isEmpty()) {
            Text(
                text = if (q.isEmpty()) "قائمة الأدوية فاضية لسه." else "مفيش دواء بالاسم ده في القايمة.",
                style = rxText(11f),
                color = p.muted,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        found.forEach { m ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(
                    Modifier
                        .weight(1f)
                        .skinClickable { onPick(m) }
                        .padding(vertical = 6.dp)
                ) {
                    Text(
                        text = if (m.active) m.name else m.name + " (متوقف)",
                        style = rxText(12.5f, FontWeight.Bold),
                        color = p.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = m.dose,
                        style = rxText(10.5f),
                        color = p.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { askDelete = m }) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "مسح الدواء",
                        tint = p.danger
                    )
                }
            }
            RxHairline()
        }
        // «+ إضافة» لما اللي مكتوب مش في القايمة — المطابقة بالتطبيع مش بالحرف.
        if (view.offerAdd) {
            RxGhostButton(
                text = "+ إضافة «$q» لقائمة الأدوية",
                skin = skin,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val r = store.addMedicine(state, q, "")
                    note = if (r.state == WriteState.FAILED) "الدوا ماتضافش — جرّب تاني"
                    else "الدوا اتضاف للقايمة"
                    // بعد الكتابة: القايمة تتقرا تاني والسطر يختفي والدوا يظهر في نفس
                    // اللحظة، وإلا الدكتور يدوس تاني ويبقى عندنا دوا مكرر.
                    localRev++
                    state.bumpRevision()
                }
            )
        }
        note?.let {
            Text(text = it, style = rxText(11f), color = p.muted)
        }
    }

    askDelete?.let { m ->
        GlassAlertDialog(
            onDismissRequest = { askDelete = null },
            // مسح الدوا من القايمة هدّام — الحوار بيتلوّن أحمر.
            destructive = true,
            title = { Text("تحذف الدواء ده؟", style = rxText(13.5f, FontWeight.Bold)) },
            text = {
                Text("تحذف «${m.name}» من قائمة الأدوية؟ مش هيرجع تاني.", style = rxText(12.5f))
            },
            confirmButton = {
                TextButton(onClick = {
                    val r = store.deleteMedicine(state, m.id)
                    note = if (r.state == WriteState.FAILED) "الدوا ماتمسحش — جرّب تاني" else "الدوا اتمسح"
                    askDelete = null
                    localRev++
                    state.bumpRevision()
                }) { Text("حذف", style = rxText(12.5f, FontWeight.Bold)) }
            },
            dismissButton = {
                TextButton(onClick = { askDelete = null }) { Text("إلغاء", style = rxText(12.5f)) }
            }
        )
    }
}

// =====================================================================================
// شاشة الروشتة نفسها (الورقة + الطباعة + واتساب)
// =====================================================================================

/**
 * شاشة الروشتة (SPEC 4.9): الورقة فوق، وتحت تلات أزرار بس — واتساب · نسخ · إغلاق.
 * الطباعة وحفظ PDF في هيدر الشاشة، مش أزرار زيادة في الصف.
 */
@Composable
private fun ThemedRxView(state: AppState, rx: Prescription, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val bodyPad = bodyPadding()

    // روشتة من غير أدوية = السجل جه من غير بنوده. ممنوع نعرض ورقة فاضية وتبان حقيقية.
    if (rx.lines.none { it.drugEn.isNotBlank() }) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(start = bodyPad.side, end = bodyPad.side, top = bodyPad.top, bottom = bodyPad.bottom)
        ) {
            Text(text = rx.patientName, style = rxText(16f, FontWeight.Bold), color = p.text)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "الروشتة مش محمّلة — السجل جه من غير أدويته، فالورقة مش هتتطبع فاضية.",
                style = rxText(13f),
                color = p.text
            )
            Spacer(Modifier.height(12.dp))
            RxPrimaryButton(text = "ارجع للقايمة", skin = skin, onClick = onClose)
        }
        return
    }

    val notes = rx.notes
    val patient: Patient? = state.repo.patient(rx.patientId)
    val age = patient?.age
    val pages = remember(rx.id, notes, age) { RxPaper.pages(ctx, rx, age = age, notes = notes) }
    var line by remember { mutableStateOf<String?>(null) }
    var missingBiz by remember { mutableStateOf(false) }
    var needsStorage by remember { mutableStateOf(false) }
    val uiScope = rememberCoroutineScope()

    // الأزرار قاعدة تحت على طول: الورقة بتسكرول جوه، والأزرار مابتسكرولش معاها.
    // `screenBottomInset` بيحجز الشريط العايم عشان الدوسة توصل (C26).
    Column(Modifier.fillMaxSize().screenBottomInset()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(
                    rememberKeptScroll("themed-prescriptionview:" + rx.id)
                )
                .padding(start = bodyPad.side, end = bodyPad.side, top = bodyPad.top)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = rx.patientName,
                    modifier = Modifier.weight(1f),
                    style = rxText(16f, FontWeight.Bold),
                    color = p.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                TextButton(onClick = {
                    // اللي بيتطبع هو ورقته نفسها على A4 حقيقي — نفس اللي بيتبعت
                    // على واتساب، مش ورقة بهيدر تاني.
                    RxPdf.printRx(
                        ctx = ctx,
                        rx = rx,
                        age = age,
                        notes = notes,
                        onResult = { ok, why ->
                            uiScope.launch {
                                if (!ok) line = "الطباعة ماحصلتش: " + (why ?: "سبب غير معروف")
                            }
                        }
                    )
                }) { Text("طباعة", style = rxText(12f, FontWeight.Bold), color = p.primary) }
                TextButton(onClick = {
                    line = "بيتجهز الـ PDF…"
                    uiScope.launch {
                        val res = runCatching {
                            withContext(Dispatchers.Default) {
                                val pdf = RxPdf.pdfFor(ctx, rx, age = age, notes = notes)
                                // اسم المريض مش في اسم الملف: التاريخ + معرّف قصير.
                                RxFile.savePdf(
                                    ctx, pdf,
                                    stamp = LocalDate.now().toString(),
                                    id = Integer.toHexString(rx.id.hashCode())
                                )
                            }
                        }
                        line = res.fold(
                            { "الـ PDF اتحفظ: ${it.name} — ${it.where}" },
                            { "الـ PDF ماتحفظش: " + (it.message ?: "سبب غير معروف") }
                        )
                    }
                }) { Text("حفظ PDF", style = rxText(12f, FontWeight.Bold), color = p.primary) }
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(skin.shapes.card))
                    .background(rxCardFill(p, skin))
                    .rxTopLine(skin)
            ) {
                Column {
                    pages.forEach { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "ورقة الروشتة",
                            modifier = Modifier.fillMaxWidth(),
                            contentScale = ContentScale.FillWidth
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            line?.let {
                Text(
                    text = it,
                    modifier = Modifier.padding(vertical = 4.dp),
                    style = rxText(11f),
                    color = p.muted
                )
            }
            if (missingBiz) {
                ClinicCard {
                    Column {
                        Text(
                            text = "واتساب بيزنس مش متسطب على التليفون — التطبيق بيفتح شات المريض " +
                                "عن طريق واتساب بيزنس بس، ومفيش أي رسالة اتبعتت",
                            style = rxText(13f),
                            color = p.text
                        )
                        Spacer(Modifier.height(8.dp))
                        RxPrimaryButton(
                            text = "رجوع",
                            skin = skin,
                            onClick = { missingBiz = false }
                        )
                    }
                }
            }
            if (needsStorage) {
                ClinicCard {
                    Column {
                        Text(
                            text = "التطبيق محتاج صلاحية التخزين عشان يحفظ الصورة في المعرض",
                            style = rxText(13f),
                            color = p.text
                        )
                        Spacer(Modifier.height(8.dp))
                        RxPrimaryButton(
                            text = "افتح إعدادات التطبيق",
                            skin = skin,
                            onClick = {
                                needsStorage = false
                                val i = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:" + ctx.packageName)
                                )
                                ctx.startActivity(i)
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = bodyPad.side, end = bodyPad.side, top = 6.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val hasNumber = Wa.number(patient?.phone ?: "").isNotEmpty()
            if (!hasNumber) {
                Text(
                    text = "المريض ملوش رقم مسجّل",
                    modifier = Modifier.weight(1f),
                    style = rxText(11f),
                    color = p.muted
                )
                RxGhostButton(
                    text = "ضيف رقم",
                    skin = skin,
                    onClick = { state.open(Route.PatientFile(rx.patientId)) }
                )
            } else {
                RxPrimaryButton(
                    text = "واتساب",
                    skin = skin,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        // يفتح شات المريض وبس (قراره 28/12 23:40): مفيش صورة، مفيش
                        // نص في الشات، مفيش نسخ تلقائي.
                        val intent = RxShare.chatIntent(patient?.phone ?: "")
                        if (intent == null) {
                            line = "رقم المريض مش صالح للإرسال — صحّحه من ملفه"
                        } else {
                            try {
                                ctx.startActivity(intent)
                            } catch (e: ActivityNotFoundException) {
                                missingBiz = true
                            } catch (e: Exception) {
                                line = "واتساب ماتفتحش: " + (e.message ?: e.javaClass.simpleName)
                            }
                        }
                    }
                )
            }
            RxGhostButton(
                text = "انسخ الروشتة",
                skin = skin,
                modifier = Modifier.weight(1f),
                onClick = {
                    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(
                        ClipData.newPlainText(
                            "روشتة",
                            RxText.forPatient(rx, notes, state.repo.clinicName(), state.repo.clinicPhone())
                        )
                    )
                    line = "الروشتة اتنسخت"
                }
            )
            RxGhostButton(
                text = "إغلاق",
                skin = skin,
                modifier = Modifier.weight(1f),
                onClick = onClose
            )
        }
    }
}

// =====================================================================================
// الرفض بسبب الصلاحية
// =====================================================================================

/** الرفض بسبب الصلاحية: الشاشة بتفتح وتقول السبب وجنبه فعل (SPEC 3.2). */
@Composable
private fun ThemedRxRefused(state: AppState) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val ready = state.identity as? IdentityState.Ready
    val bodyPad = bodyPadding()
    Column(
        Modifier
            .fillMaxSize()
            .padding(start = bodyPad.side, end = bodyPad.side, top = bodyPad.top)
    ) {
        ClinicCard {
            Column {
                Text(text = "الروشتات", style = rxText(16f, FontWeight.Bold), color = p.text)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "كتابة الروشتات مش من صلاحيات الحساب ده.",
                    style = rxText(13.5f),
                    color = p.text
                )
                Spacer(Modifier.height(12.dp))
                if (ready != null && ready.role == Role.ADMIN) {
                    RxPrimaryButton(
                        text = "افتح الإعدادات ← المستخدمين",
                        skin = skin,
                        onClick = { state.open(Route.Settings) }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RxPrimaryButton(
                            text = "روح للرئيسية",
                            skin = skin,
                            onClick = { state.open(Route.Home) }
                        )
                        RxGhostButton(
                            text = "اطلب من الدكتور يفعّلها",
                            skin = skin,
                            onClick = { state.open(Route.Settings) }
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================================
// المكوّنات المشتركة في الشاشة
// =====================================================================================

/**
 * حشو جسم الشاشة ومسافته من الثيم: `SkinShapes.bodyTop/bodySide/bodyBottom/bodyGap`
 * (12/14/20 وفاصل 12، و«هادي» 16/16/22 وفاصل 16 — من `.body` و`.t-minimal .body`).
 */
private class RxBodyPad(val top: Dp, val side: Dp, val bottom: Dp, val gap: Dp)

@Composable
private fun bodyPadding(): RxBodyPad {
    val s = LocalSkin.current.shapes
    return RxBodyPad(s.bodyTop, s.bodySide, s.bodyBottom, s.bodyGap)
}

/**
 * مقاس خط بوحدات dp مش sp.
 *
 * المواصفة بتقول: الخطوط بيكسل ثابت، وتكبير خط النظام بيكسر الشيبس والتاب. التحويل
 * هنا بيقسّم على `fontScale` فالنص بيفضل بنفس الحجم اللي في النموذج على أي جهاز.
 */
@Composable
private fun rxText(size: Float, weight: FontWeight = FontWeight.Normal): TextStyle {
    val density = LocalDensity.current
    return MaterialTheme.typography.bodyMedium.copy(
        fontSize = with(density) { size.dp.toSp() },
        lineHeight = with(density) { (size * 1.45f).dp.toSp() },
        fontWeight = weight
    )
}

/** خط شعري بين صفوف جوه الكارت — بلون `line` من اللوحة. */
@Composable
private fun RxHairline() {
    val p = LocalPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(p.line)
    )
}

/**
 * سطح الكارت: لون اللوحة بشفافيته مضروب في `Skin.cardFillAlpha` (١ للستة = اللوحة
 * بالحرف زي مرجع الرئيسية، و٠٫٣٠ للأساسي = شكل التطبيق الحالي).
 */
private fun rxCardFill(p: Palette, skin: Skin): Color =
    p.surface.copy(alpha = p.surface.alpha * skin.cardFillAlpha)

/**
 * ظل الزرار من الثيم (`SkinButton.shadow`) — لونه من التوكِن وارتفاعه ٨ زي زرار
 * الهيرو في مرجع الرئيسية. `null` = مفيش ظل.
 */
private fun Modifier.rxButtonShadow(color: Color?, shape: Shape): Modifier =
    if (color == null) this else this.shadow(
        elevation = 8.dp,
        shape = shape,
        clip = false,
        ambientColor = color,
        spotColor = color
    )

/**
 * خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`) — خط، مش لمعة بتتحرك.
 * `null` في الثيم = مفيش خط (وده حال خمسة من الستة).
 */
private fun Modifier.rxTopLine(skin: Skin): Modifier {
    val ink = skin.glass.cardTopLine ?: return this
    return drawBehind {
        drawRect(color = ink, topLeft = Offset.Zero, size = Size(size.width, 1.dp.toPx()))
    }
}

/**
 * الزرار الأساسي: حشو 10/14، نص 12.5/700، ونصف القطر `SkinShapes.button`.
 *
 * التعبئة والحبر والحد والظل من `Skin.button` (البروتوتيب `.btn`: `--accent` +
 * `--accent-ink` + `--btn-border` + `--btn-shadow`). `null` في الثيم = لون التطبيق
 * الحالي (`p.primary` وحبره) وظل مسطّح.
 */
@Composable
private fun RxPrimaryButton(
    text: String,
    skin: Skin,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    val b = skin.button
    val shape = RoundedCornerShape(skin.shapes.button)
    val ink = b?.ink ?: p.onFill
    Button(
        onClick = onClick,
        modifier = modifier.rxButtonShadow(b?.shadow, shape),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = b?.bg ?: p.primary,
            contentColor = ink
        ),
        border = b?.border?.let { BorderStroke(skin.shapes.borderWidth, it) },
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = rxText(12.5f, FontWeight.Bold),
            color = ink,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * الزرار الثانوي: تعبئة `primary` ١٢٪ وحد ٣٠٪ — نفس `.btn-ghost` في النموذج (نصف قطره
 * وظلّه من `.btn`، وتعبئته من صيغة `.btn-ghost` نفسها مش من `--accent`).
 */
@Composable
private fun RxGhostButton(
    text: String,
    skin: Skin,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    val b = skin.button
    val shape = RoundedCornerShape(skin.shapes.button)
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.rxButtonShadow(b?.shadow, shape),
        shape = shape,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = p.primary.copy(alpha = 0.12f),
            contentColor = p.primary
        ),
        border = BorderStroke(skin.shapes.borderWidth, p.primary.copy(alpha = 0.30f)),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = rxText(12.5f, FontWeight.Bold),
            color = p.primary,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * حقل إدخال: 10/12، نصف القطر = نصف قطر الزرار، خلفية `surface`، وحد `line`.
 * (المواصفة: «حقل البحث 10/12 ونصف قطره = نصف قطر الزر»، و«حقل الإدخال = نصف قطر الزر».)
 */
@Composable
private fun RxField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    skin: Skin,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    val p = LocalPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, style = rxText(10.5f), maxLines = 1) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        modifier = modifier,
        // «حقل الإدخال = نصف قطر الزر» في المواصفة، فالرقم من `SkinShapes.button`.
        shape = RoundedCornerShape(skin.shapes.button),
        textStyle = rxText(12.5f).copy(textDirection = TextDirection.Content),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = p.text,
            unfocusedTextColor = p.text,
            focusedContainerColor = p.surface,
            unfocusedContainerColor = p.surface,
            cursorColor = p.primary,
            focusedBorderColor = p.primary,
            unfocusedBorderColor = p.line,
            focusedLabelColor = p.primary,
            unfocusedLabelColor = p.muted
        )
    )
}

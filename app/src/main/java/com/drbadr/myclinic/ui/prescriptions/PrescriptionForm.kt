package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Drug
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.RxLine
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.arabicKey
import com.drbadr.myclinic.core.drugsAlphabetical
import com.drbadr.myclinic.core.newId
import com.drbadr.myclinic.core.followToday
import com.drbadr.myclinic.ui.AppState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** سطر تحرير: الاسم والجرعة، وهو نفسه اللي بيتحول لسطر في الروشتة. */
class RxDraft(name: String = "", dose: String = "") {
    var name by mutableStateOf(name)
    var dose by mutableStateOf(dose)
}

/**
 * فورم الروشتة (SPEC 4.9): المريض، التاريخ، الأدوية، الملاحظات، الحفظ.
 * المريض بييجي من اختيار المريض قبل الشاشة دي — مفيش مريض مختار = مفيش روشتة.
 */
@Composable
fun PrescriptionForm(
    state: AppState,
    patient: Patient,
    onClose: () -> Unit,
    onSaved: (String) -> Unit = {}
) {
    val drafts = remember { mutableStateListOf(RxDraft("", "")) }
    var dateText by remember { mutableStateOf(Fmt.date(LocalDate.now())) }
    // اليوم اللي الفورم فتح عليه: الروشتة بتتطبع بتاريخ من غير ساعة، فالخانة اللي
    // فضلت على «النهاردة» بتتحرك مع اليوم لو الحفظ حصل بعد نص الليل.
    val openedOn = remember { LocalDate.now() }
    var notes by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var active by remember { mutableStateOf(0) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("prescriptionform:1")).padding(14.dp)) {
        Text(patient.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            if (patient.phone.isBlank()) "المريض ملوش رقم مسجّل" else patient.phone,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = dateText,
            onValueChange = { dateText = it },
            label = { Text("التاريخ") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))

        drafts.forEachIndexed { i, d ->
            // نفس ترتيب الورقة: الرقم والاسم على الشمال والجرعة على اليمين.
            // الصف بيتفرض LTR صريح، لأن في RTL أول عنصر بيقعد على اليمين فيتقلب.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${i + 1}.", Modifier.width(26.dp), style = MaterialTheme.typography.bodyLarge)
                // الخانتين جوّه الصف الـLTR، فاتجاه الكتابة جواهم كان LTR كمان.
                // الجرعة اللي بتبدأ برقم — «1 قرص كل 8 ساعات» — كان الرقم بيتقذف على
                // أقصى الشمال (آخر السطر) وهي بتتكتب، والمؤشر بيقف في الناحية الغلط.
                // اللف بالـRtl بيخص الخانة نفسها (النص والمؤشر والليبل) — مكانها في
                // الصف لسه بيحدده الـRow، فالاسم فضل على الشمال والجرعة على اليمين.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    OutlinedTextField(
                        value = d.name,
                        onValueChange = { d.name = it; active = i },
                        label = { Text("اسم الدواء") },
                        singleLine = true,
                        modifier = Modifier.weight(0.55f)
                    )
                }
                Spacer(Modifier.width(6.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    OutlinedTextField(
                        value = d.dose,
                        onValueChange = { d.dose = it },
                        label = { Text("الجرعة (مثال: قرص كل 8 ساعات)") },
                        singleLine = true,
                        modifier = Modifier.weight(0.45f)
                    )
                }
                // «مسح» بالكلمة والأيقونة (SPEC 4.9): آخر سطر بيفضى نفسه ومابيختفيش
                TextButton(onClick = {
                    if (drafts.size == 1) { d.name = ""; d.dose = "" } else {
                        drafts.removeAt(i)
                        // المؤشر كان بيفضل على رقم السطر القديم: مسح السطر الأول كان
                        // بيسيب القايمة تحت السطر اللي بعده، ومسح آخر سطر كان بيسيب
                        // المؤشر بره القايمة. الحذف بيصلّح المؤشر معاه.
                        active = when {
                            active > i -> active - 1
                            active >= drafts.size -> drafts.size - 1
                            else -> active
                        }
                    }
                }) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                    Text("مسح", style = MaterialTheme.typography.bodyMedium)
                }
            }
            }
            if (active == i) {
                MedicinePicker(
                    state = state,
                    query = d.name,
                    onPick = { m ->
                        // SPEC 4.9: الجرعة بتتملا **لو الخانة فاضية بس**. قبل كده كانت
                        // بتتحط على أي حال، فالدوا اللي مالهوش جرعة محفوظة كان بيمسح
                        // اللي الدكتور كتبه بإيده.
                        d.name = m.name
                        if (d.dose.isBlank()) d.dose = m.dose
                    }
                )
            }
            Spacer(Modifier.height(6.dp))
        }

        OutlinedButton(onClick = { drafts.add(RxDraft()) }) { Text("+ دواء") }
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("ملاحظات / تعليمات") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // **الحفظ نفسه في `RxStore.saveDraft`** — الشاشة المتثيمة بتنادي نفس الدالة،
            // فمفيش نسختين من منطق الحفظ يفترقوا بعد أول تصليح.
            Button(onClick = {
                message = RxStore.of(state).saveDraft(
                    state = state, patient = patient, drafts = drafts.toList(),
                    dateText = dateText, notes = notes, openedOn = openedOn,
                    onSaved = onSaved, onClose = onClose
                )
            }) { Text("حفظ الروشتة") }
            OutlinedButton(onClick = onClose) { Text("إغلاق") }
        }
        message?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/**
 * يوم/شهر/سنة بالأرقام — عربية (٠-٩) أو لاتينية، بمسار [Fmt.day] الواحد اللي كل
 * الشاشات بتستعمله. قبل كده كان `toIntOrNull` هنا، فالجهاز اللي لغته عربي (جبورد
 * عربي بيكتب ٢٤/١٢/٢٠٢٦) كان التاريخ بيترفض و«التاريخ مش مفهوم» تطلع لرقم صح.
 * أي صيغة تانية بترجع null والسبب بيتقال للدكتور.
 */
internal fun parseInstant(text: String): Instant? =
    Fmt.day(text)?.atStartOfDay(ZoneId.systemDefault())?.toInstant()

/**
 * عمليات الروشتة وقايمة الأدوية — كلها على المستودع، ومفيش نسخة تانية في الجلسة.
 *
 * **المستودع هو اللي بيملك السجل بعد الحفظ.** قبل كده `RxStore` كان بيحط الروشتة
 * في ليستة `added` **وكمان** بيبعت الـ`repo.addPrescription` اللي بيحطها في ليسته،
 * والقايمة كانت بتجمع الاتنين: نفس السجل مرتين بنفس المفتاح، و`LazyColumn` بيرمي
 * `IllegalArgumentException: Key "rx-…" was already used` — التطبيق بيقفل بعد
 * «حفظ الروشتة». والحذف كان بيمسح من `added` بس، فالسجل يرجع بعد أي تحميل.
 *
 * وكمان قايمة الأدوية كانت ليستة في الجلسة (`medicines`)، مفيش قارئ ولا كاتب
 * لمجموعة `drugs` في السحابة: كل جرعة محفوظة كانت بتضيع مع أول خروج، والقايمة
 * اللي الدكتور بناها على الصفحة ماكانتش بتوصل للتطبيق.
 *
 * الرسالة اللي الدكتور بيقراها بعد الحفظ/المسح بتقول حالة الكتابة الحقيقية
 * (اتحفظت / على الجهاز مستنية النت / ماتحفظت) — ممنوع نقول «اتحفظت» وهي لسه.
 */
class RxStore private constructor() {

    fun add(state: AppState, p: Prescription, notes: String): String {
        val r = state.repo.addPrescription(p, notes)
        return when (r.state) {
            WriteState.ACKED -> "الروشتة اتحفظت"
            // «مستنية النت» كانت بتتقال والسحابة مقفولة بالحصة والنت سليم.
            WriteState.QUEUED -> "الروشتة اتحفظت على الجهاز. " +
                com.drbadr.myclinic.core.queuedLabel(com.drbadr.myclinic.core.Outbox.lastFailureCode)
            else -> "الروشتة ماتحفظتش — جرّب تاني"
        }
    }

    /**
     * **حفظ روشتة من شاشة** — الدالة الوحيدة اللي بتكتب روشتة من فورم.
     *
     * الشاشة العادية (`PrescriptionForm`) والشاشة المتثيمة بتنادوا نفس الدالة، والجسم ده
     * هو اللي كان جوه `onClick` بتاع «حفظ الروشتة» بالحرف: نفس التحقق من الدوا والتاريخ،
     * ونفس حفظ الجرعة على الدوا اللي لسه من غير جرعة، ونفس رسالة الحفظ الحقيقية.
     *
     * بترجّع الرسالة اللي الدكتور بيقراها (فاضي/تاريخ غلط/اتحفظت/ماتحفظتش).
     */
    fun saveDraft(
        state: AppState,
        patient: Patient,
        drafts: List<RxDraft>,
        dateText: String,
        notes: String,
        openedOn: LocalDate,
        onSaved: (String) -> Unit,
        onClose: () -> Unit
    ): String {
        val lines = drafts
            .filter { it.name.isNotBlank() }
            .map { RxLine(it.name.trim(), it.dose.trim()) }
        val at = parseInstant(dateText)?.let { raw ->
            val zone = ZoneId.systemDefault()
            followToday(raw.atZone(zone).toLocalDate(), openedOn, LocalDate.now())
                .atStartOfDay(zone).toInstant()
        }
        return when {
            lines.isEmpty() -> "ضيف دوا واحد على الأقل"
            at == null -> "التاريخ بالشكل ده: يوم/شهر/سنة مثال 16/12/2026"
            else -> {
                // أول روشتة بتحط جرعة لدوا لسه من غير جرعة بتحفظها عليه، عشان يكتبها
                // مرة واحدة بس. الجرعة اللي في الروشتة هي اللي بتتطبع.
                val store = RxStore.of(state)
                lines.forEach { line ->
                    val med = store.findMedicine(state, line.drugEn)
                    when {
                        med == null -> store.addMedicine(state, line.drugEn, line.doseAr)
                        med.dose.isBlank() && line.doseAr.isNotBlank() ->
                            store.updateMedicine(state, med.copy(dose = line.doseAr))
                    }
                }
                val saved = add(
                    state,
                    Prescription(
                        id = "rx-" + System.currentTimeMillis(),
                        patientId = patient.id,
                        patientName = patient.name,
                        at = at,
                        lines = lines
                    ),
                    notes
                )
                onSaved(saved)
                onClose()
                saved
            }
        }
    }

    fun delete(state: AppState, id: String): String {
        val r = state.repo.deletePrescription(id)
        // نفس صيغة المسح في باقي الشاشات (`ExpensesTab`: فشل = «ماتمسحش»، غير كده «اتمسح»).
        // «اتمسحت» هنا معناها اتمسحت من المرآة اللي الشاشة بتقرا منها، والمسح نفسه لو
        // الشبكة واقعة بيدخل الطابور ويروح لوحده — مش بنوعد بحاجة مش حاصلة.
        return when (r.state) {
            WriteState.FAILED -> "الروشتة ماتمسحتش — جرّب تاني"
            else -> "الروشتة اتمسحت"
        }
    }

    /**
     * قايمة الأدوية المحفوظة اللي بتفتح في خانة الدوا (ومنها شاشة الإعدادات) —
     * **بالترتيب الأبجدي** مش بترتيب المستندات ([drugsAlphabetical]).
     */
    fun medicines(state: AppState): List<Drug> = drugsAlphabetical(state.repo.drugs())

    /**
     * الدوا المحفوظ اللي اسمه زي ده — مطابقة عربية مش حرف بحرف، لأن «أوجمنتين»
     * و«اوجمنتين» دوا واحد، ومطابقة `equals` كانت بتعمل منهم سطرين في القايمة.
     */
    fun findMedicine(state: AppState, name: String): Drug? {
        val key = arabicKey(name)
        if (key.isEmpty()) return null
        return state.repo.drugs().firstOrNull { arabicKey(it.name) == key }
    }

    /**
     * إضافة دوا للقايمة — **مرة واحدة بالاسم**. دوسة تانية على «+ إضافة» (أو قايمة
     * قديمة على الشاشة) كانت بتعمل مستند جديد بمعرّف جديد، فالدوا الواحد بيبقى
     * سطرين في القايمة وسجلين في السحابة. الموجود بيتكتب عليه الجرعة لو جت جرعة،
     * وإلا مفيش كتابة أصلاً.
     */
    fun addMedicine(state: AppState, name: String, dose: String = ""): WriteReceipt {
        val clean = name.trim()
        if (clean.isBlank()) return WriteReceipt("drugs", "", WriteState.FAILED)
        val existing = findMedicine(state, clean)
        if (existing != null) {
            val wanted = dose.trim()
            if (wanted.isBlank() || existing.dose == wanted) {
                return WriteReceipt("drugs", existing.id, WriteState.ACKED)
            }
            return state.repo.updateDrug(existing.copy(dose = wanted))
        }
        val d = Drug(id = newId("dr"), name = clean, dose = dose.trim())
        return state.repo.addDrug(d)
    }

    fun updateMedicine(state: AppState, d: Drug): WriteReceipt = state.repo.updateDrug(d)

    fun deleteMedicine(state: AppState, id: String): WriteReceipt = state.repo.deleteDrug(id)

    companion object {
        fun of(state: AppState): RxStore {
            state.session.get<RxStore>("rx.store")?.let { return it }
            val store = RxStore()
            state.session.put("rx.store", store)
            return store
        }
    }
}

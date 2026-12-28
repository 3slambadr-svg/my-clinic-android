package com.drbadr.myclinic.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Wa

/** نص الروشتة — نسخة واحدة بس، «نسخ» والواتساب بياخدوا منها نفس الحاجة (SPEC 8.4). */
object RxText {
    /**
     * نفس شكل النص اللي في الصفحة (`rxText`، app.js:2746): «روشتة <اسم العيادة>»،
     * المريض، التاريخ، فاصل، الأدوية برقمها، الملاحظات، وفي الآخر «ت: <تليفون العيادة>».
     * اسم العيادة والتليفون بقوا بيوصلوا من مستند العيادة (`repo.clinicName()` /
     * `clinicPhone()`)، والرسالة دي بتروح لمريض — من غيرهم مش عارف مين بعتها.
     */
    fun forPatient(
        rx: Prescription,
        notes: String = "",
        clinicName: String? = null,
        clinicPhone: String? = null
    ): String = buildString {
        val head = clinicName?.trim().orEmpty()
        if (head.isNotBlank()) appendLine("روشتة $head")
        appendLine("المريض: ${rx.patientName}")
        appendLine("التاريخ: " + Fmt.date(rx.at))
        appendLine("— — — — —")
        appendLine(
            rx.lines.filter { it.drugEn.isNotBlank() }.mapIndexed { i, l ->
                val dose = l.doseAr.trim()
                "${i + 1}. ${l.drugEn.trim()}" + if (dose.isBlank()) "" else " — $dose"
            }.joinToString("\n")
        )
        if (notes.isNotBlank()) {
            appendLine()
            appendLine("ملاحظات: ${notes.trim()}")
        }
        val tel = clinicPhone?.trim().orEmpty()
        if (tel.isNotBlank()) {
            appendLine()
            appendLine("ت: $tel")
        }
    }.trim()
}


/**
 * شاشة الروشتة (SPEC 4.9): الورقة فوق، وتحتها تلات أزرار بس — واتساب · نسخ · إغلاق.
 * الطباعة من هنا (SPEC 8.3) في هيدر الشاشة، مش زرار رابع في الصف.
 */
@Composable
fun PrescriptionView(state: AppState, rx: Prescription, onClose: () -> Unit) {
    val ctx = LocalContext.current
    // روشتة من غير أدوية = السجل جه من غير بنوده. ممنوع نعرض ورقة فاضية وتبان روشتة
    // حقيقية: بنقول الحقيقة وجنبه طريق يرجع.
    if (rx.lines.none { it.drugEn.isNotBlank() }) {
        Column(Modifier.fillMaxSize().padding(14.dp)) {
            Text(rx.patientName, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "الروشتة مش محمّلة — السجل جه من غير أدويته، فالورقة مش هتتطبع فاضية.",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onClose) { Text("ارجع للقايمة") }
        }
        return
    }
    val notes = rx.notes
    val patient: Patient? = state.repo.patient(rx.patientId)
    // السن من ملف المريض لو مسجّل؛ مش مسجّل = الخانة فاضية (SPEC 8.1).
    val age = patient?.age
    val pages = remember(rx.id, notes, age) { RxPaper.pages(ctx, rx, age = age, notes = notes) }
    var line by remember { mutableStateOf<String?>(null) }
    val uiScope = rememberCoroutineScope()
    var missingBiz by remember { mutableStateOf(false) }
    var needsStorage by remember { mutableStateOf(false) }

    // الأزرار قاعدة تحت الشاشة على طول، زي أزرار الشيت في القديم («الروشتة جاهزة»):
    // الورقة بتسكرول جوه، والأزرار مابتسكرولش معاها — مش تحت الطية.
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberKeptScroll("prescriptionview:1"))) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // الاسم بياخد اللي فاضل بعد الزرارين (`weight`)، مش الأول. من غير وزن،
                // الاسم الطويل عند 2.0 بياخد الصف كله و«طباعة» و«حفظ PDF» بياخدوا
                // عرض صفر — يعني الزرارين موجودين في الشجرة ومش بيتداسوا. النص ما اتغيرش.
                Text(
                    rx.patientName,
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = {
                    // اللي بيتطبع هو ورقته نفسها (هيدر العيادة المطبوع في الصورة) على A4
                    // حقيقي — نفس اللي بيتبعت على واتساب، مش ورقة بهيدر تاني.
                    // ورقة ورقة: الورق مابيترسمش كله قبل الطباعة (ورقة A4 = 34.8 ميجا).
                    RxPdf.printRx(
                        ctx = ctx,
                        rx = rx,
                        age = age,
                        notes = notes,
                        // لو الطابعة رفضت أو الكتابة وقعت، الدكتور لازم يشوف السبب —
                        // قبل كده كان الفشل بيتكتب في اللوج وبس والزرار يبان شغال.
                        // النتيجة بترجع من خيط الطباعة: بنرجع بها على خيط الواجهة
                        onResult = { ok, why -> uiScope.launch { if (!ok) line = "الطباعة ماحصلتش: " + (why ?: "سبب غير معروف") } }
                    )
                }) { Text("طباعة") }
                // حفظ الملف نفسه: الطباعة بتسلم الملف للنظام، والنظام ممكن يرفض أو
                // مايلاقيش خدمة «حفظ كـ PDF» — ساعتها الدكتور مابيلاقيش حاجة. ده بيكتبه
                // بنفسه ويقول له مكانه.
                TextButton(onClick = {
                    line = "بيتجهز الـ PDF…"
                    uiScope.launch {
                        val res = runCatching {
                            withContext(Dispatchers.Default) {
                                val pdf = RxPdf.pdfFor(ctx, rx, age = age, notes = notes)
                                RxFile.savePdf(ctx, pdf, rx.patientName)
                            }
                        }
                        line = res.fold(
                            { "الـ PDF اتحفظ: ${it.name} — ${it.where}" },
                            { "الـ PDF ماتحفظش: " + (it.message ?: "سبب غير معروف") }
                        )
                    }
                }) { Text("حفظ PDF") }
            }
            Card(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
                Column {
                    pages.forEach { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "ورقة الروشتة",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            line?.let { Text(it, Modifier.padding(horizontal = 14.dp), style = MaterialTheme.typography.bodyMedium) }
            if (missingBiz) {
                Card(Modifier.fillMaxWidth().padding(14.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            "واتساب بيزنس مش متسطب على التليفون — التطبيق بيبعت من رقم العيادة عن طريق " +
                                "واتساب بزنس بس، ومفيش أي رسالة اتبعتت",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { missingBiz = false }) { Text("رجوع") }
                    }
                }
            }
            if (needsStorage) {
                Card(Modifier.fillMaxWidth().padding(14.dp)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            "التطبيق محتاج صلاحية التخزين عشان يحفظ الصورة في المعرض",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            needsStorage = false
                            val i = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:" + ctx.packageName)
                            )
                            ctx.startActivity(i)
                        }) { Text("افتح إعدادات التطبيق") }
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val hasNumber = Wa.number(patient?.phone ?: "").isNotEmpty()
            // **«انسخ الروشتة» بتلف على سطرين من 1.5 وفوق.**
            // الصف تلات أزرار بـ`weight(1f)` على عرض الشاشة: على 384dp كل زرار
            // ~113dp = 226px، وناقص حشو الزرار 12dp يفضل 202px للنص. الكلمة على 2.0
            // أطول من كده، و`maxLines = 1` + `softWrap = false` معناها قصّ حرف —
            // «انسخ الروشت» بدل «انسخ الروشتة». «إغلاق» كان مسموح له سطرين من الأول،
            // وده نفس الحل. على 1.0 و1.3 سطر واحد زي ما هو.
            val wrapButton = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f
            if (!hasNumber) {
                Text("المريض ملوش رقم مسجّل", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = { state.open(Route.PatientFile(rx.patientId)) }) { Text("ضيف رقم") }
            } else {
                Button(
                    modifier = Modifier.weight(1f),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    onClick = {
                        val saved = runCatching { RxGallery.save(ctx, pages, rx.patientName) }
                        if (saved.isFailure) {
                            needsStorage = true
                            line = "الصورة ماتحفظتش في المعرض: ${saved.exceptionOrNull()?.message}"
                        } else {
                            line = "الصورة اتحفظت في المعرض — دوس + في واتساب وارفقها"
                            // الرقم والباكدج من Wa لوحده (SPEC 8.4): واتساب بزنس العيادة بس،
                            // ومفيش chooser ومفيش ACTION_SEND ومفيش رجوع للواتساب الشخصي.
                            // RxShare هو اللي بيبني الـ intent: رقم دولي، نص متكوّد،
                            // وحزمة واتساب بيزنس. مفيش حزمة تانية في المسار ده.
                            val intent = RxShare.intent(
                                patient?.phone ?: "",
                                RxText.forPatient(rx, notes, state.repo.clinicName(), state.repo.clinicPhone())
                            )
                            if (intent == null) {
                                line = "رقم المريض مش صالح للإرسال — صحّحه من ملفه"
                            } else {
                                try {
                                    ctx.startActivity(intent)
                                } catch (e: ActivityNotFoundException) {
                                    missingBiz = true
                                } catch (e: Exception) {
                                    // روم بيرمي حاجة تانية غير ActivityNotFoundException:
                                    // من غير السطر ده التطبيق كان بيقفل بلا رسالة
                                    line = "واتساب ماتفتحش: " + (e.message ?: e.javaClass.simpleName)
                                }
                            }
                        }
                    }
                ) { Text("واتساب", maxLines = 1, softWrap = false) }
            }
            OutlinedButton(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp),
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
            ) {
                Text(
                    "انسخ الروشتة",
                    maxLines = if (wrapButton) 2 else 1,
                    softWrap = wrapButton,
                    textAlign = TextAlign.Center
                )
            }
            OutlinedButton(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                onClick = onClose
            ) { Text("إغلاق", maxLines = 2, textAlign = TextAlign.Center) }
        }
    }
}

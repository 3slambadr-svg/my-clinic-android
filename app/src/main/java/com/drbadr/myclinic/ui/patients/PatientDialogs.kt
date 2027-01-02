package com.drbadr.myclinic.ui.patients

import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.dialogButtonShape
import com.drbadr.myclinic.ui.dialogFieldShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** فراغ الحوارات — رقم واحد مسمّى بدل `DialogGap` مكتوب في كل سطر. */
private val DialogGap = DialogGap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.PlanStep
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.visitWriteRefusal
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.followToday
import com.drbadr.myclinic.ui.rememberToday
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.GlassBackdrop
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.rememberWriteAttempt
import java.time.Instant
import java.time.LocalDate
import com.drbadr.myclinic.ui.UnsavedChangesDialog
import com.drbadr.myclinic.ui.rememberDirtyGuard
import com.drbadr.myclinic.ui.screenEdgeInset

private fun newId(prefix: String): String = com.drbadr.myclinic.core.newId(prefix)

/**
 * بوابة الفلوس جوه الحوار نفسه، مش في الشاشة بس (SPEC 3.2: «كل فعل بيتحقق
 * في مكانه، مش في الشاشة»). اللي عنده «الحسابات» بيكمّل، وغيره بيشوف السبب.
 */
@Composable
internal fun MoneyRefusal(onClose: () -> Unit) {
    GlassAlertDialog(
        onDismissRequest = onClose,
        title = { Text("محتاج حاجة كمان") },
        text = { Text("الفلوس دي صلاحية المدير — الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات") },
        confirmButton = { TextButton(onClick = onClose) { Text("تمام") } }
    )
}

/** نص نتيجة الكتابة — بيتقال للدكتور زي ما هو، مش «تم». */
internal fun receiptLine(receipt: com.drbadr.myclinic.core.WriteReceipt): String = when (receipt.state) {
    WriteState.ACKED -> "اتحفظ"
    // نفس الجملة اللي في شاشة الدفعات: القفل على الحصة اليومية مش «النت واقف»،
    // والجملة القديمة كانت بتدوّر الدكتور على عطل في الشبكة مش موجود.
    WriteState.QUEUED -> com.drbadr.myclinic.core.queuedLabel(com.drbadr.myclinic.core.Outbox.lastFailureCode)
    WriteState.FAILED -> "متحفظش — جرّب تاني"
}

/**
 * «+ زيارة / خدمة»: خدمات من قايمة الأسعار بسعرها، وخصم اختياري —
 * نفس محرّر الخدمات في الصفحة (`svcEditorHTML` app.js:3556): الخدمات، خصم (اختياري)،
 * والسعر الإجمالي بعد الخصم. السعر المخزّن على الزيارة هو الصافي (`data-svc-net-input`)،
 * والخصم بيتحفظ في خانته — عشان كشف الحساب يطلع «الخدمات X − خصم Y».
 */
@Composable
fun AddVisitDialog(
    repo: ClinicRepo,
    patient: Patient,
    onDone: (String) -> Unit,
    onClose: () -> Unit,
    allowed: Boolean = true
) {
    if (!allowed) {
        MoneyRefusal(onClose)
        return
    }
    val services = repo.services().filter { it.active }
    val picked = remember { mutableStateOf(setOf<String>()) }
    var discText by remember { mutableStateOf("") }
    val gross = services.filter { it.id in picked.value }.sumOf { it.price }
    val disc = (numberOf(discText) ?: 0.0).coerceAtLeast(0.0)
    val net = Math.round(Math.max(0.0, gross - disc) * 100.0) / 100.0
    // الزيارة بتتحسب على حساب المريض: معرّف واحد للمحاولة، ودوسة تانية مش زيارة تانية.
    val attempt = rememberWriteAttempt("v")
    var saving by remember { mutableStateOf(false) }
    val guard = rememberDirtyGuard(
        emptySet<String>() to picked.value,
        "" to discText,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text("زيارة / خدمة") },
        text = {
            Column {
                if (services.isEmpty()) Text("مفيش خدمات في قايمة الأسعار لسه.")
                services.forEach { s ->
                    val on = s.id in picked.value
                    OutlinedButton(
                        shape = dialogButtonShape(),
                        onClick = {
                            picked.value = if (on) picked.value - s.id else picked.value + s.id
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    ) { Text((if (on) "✓ " else "") + s.name + " · " + Fmt.money(s.price)) }
                }
                // الخدمات · خصم (اختياري) · السعر الإجمالي بعد الخصم — ترتيب الصفحة
                Text("الخدمات: " + Fmt.money(gross), Modifier.padding(top = DialogGap))
                OutlinedTextField(
                    discText,
                    { discText = it },
                    label = { Text("خصم (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    shape = dialogFieldShape()
                )
                Text("السعر الإجمالي بعد الخصم: " + Fmt.money(net), Modifier.padding(top = 4.dp))
                // نفس سطر التوضيح اللي تحت المحرّر في الصفحة (svcRecalc)
                if (disc > 0.0) {
                    Text(
                        if (disc > gross)
                            "الخصم " + Fmt.money(disc) + " — " + Fmt.money(gross) +
                                " على الزيارة و" + Fmt.money(Math.round((disc - gross) * 100.0) / 100.0) +
                                " هتتخصم من حساب المريض القديم."
                        else
                            "الخدمات " + Fmt.money(gross) + " بعد خصم " + Fmt.money(disc) +
                                " = " + Fmt.money(net),
                        Modifier.padding(top = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalPalette.current.muted
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // معرّف الزيارة + حارس: الزيارة بتتحسب على المريض، فدوسة مزدوجة كانت
                // بتسجّل زيارتين وتضاعف اللي عليه.
                if (!attempt.begin()) return@TextButton
                saving = true
                val lines = services.filter { it.id in picked.value }
                    .map { VisitLine(it.id, it.name, it.price) }
                // الحارس المحلي: بيقول أي سبب بالاسم (بنود أكتر من الحد، كمية مش 1،
                // أو سعر مش من القايمة) قبل ما الكتابة تروح للسحابة وتترفض في صمت
                // والطابور يعيد للأبد. صاحب accounts مش داخل في الحارس.
                val draft = Visit(newId("v"), patient.id, Instant.now(), lines, discount = disc, priceOverride = net)
                val refusal = visitWriteRefusal(draft, services, allowed)
                if (lines.isEmpty()) {
                    attempt.end(); saving = false
                    onDone("اختار خدمة واحدة على الأقل")
                } else if (refusal != null) {
                    onDone(refusal)
                } else {
                    // الصافي هو اللي بيتخزّن كسعر الزيارة، والخصم في خانته
                    // نفس معرّف المحاولة: دوسة تانية على «حفظ» مش زيارة تانية.
                    repo.addVisit(draft.copy(id = attempt.id))
                    onDone("الزيارة اتسجلت")
                    onClose()
                }
            }, enabled = !saving) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

/**
 * «+ أضف للخطة» — خطوة في خطة علاج المريض.
 *
 * أقل شكل بيخلي الكارت حقيقي: السن (أو عامة) · الإجراء من قايمة الخدمات · ملاحظة
 * اختيارية. مفيش سعر ولا مبلغ هنا بالقصد — الفلوس مكانها الدفعات، والخطة خطة علاج
 * مش فاتورة.
 *
 * السن بييجي جاهز من خريطة الأسنان اللي فوق في ملف المريض لو فيه سن متحدد
 * (`initialTooth`)، والدكتور يقدر يغيّره أو يخليها عامة.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddPlanStepDialog(
    repo: ClinicRepo,
    patient: Patient,
    initialTooth: Int?,
    onDone: (String) -> Unit,
    onClose: () -> Unit
) {
    val services = repo.services().filter { it.active }
    var serviceId by remember { mutableStateOf("") }
    var toothText by remember { mutableStateOf(initialTooth?.toString() ?: "") }
    var general by remember { mutableStateOf(initialTooth == null) }
    var note by remember { mutableStateOf("") }
    // معرّف واحد للمحاولة: دوسة مزدوجة على «حفظ» مش خطوتين في الخطة.
    val attempt = rememberWriteAttempt("pl")
    var saving by remember { mutableStateOf(false) }
    val guard = rememberDirtyGuard(
        "" to serviceId,
        (initialTooth?.toString() ?: "") to toothText,
        "" to note,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text("خطوة في الخطة") },
        text = {
            Column {
                if (services.isEmpty()) {
                    Text("مفيش خدمات في قايمة الأسعار لسه — الخطة بتتكتب من خدمات القايمة.")
                } else {
                    // قايمة الخدمات ممكن تطول، فبتتحرك جوه حد أقصى للارتفاع بدل ما
                    // تدفن زراير الحفظ بره الشاشة.
                    Column(Modifier.heightIn(max = 200.dp).verticalScroll(rememberScrollState())) {
                        services.forEach { s ->
                            val on = s.id == serviceId
                            OutlinedButton(
                                shape = dialogButtonShape(),
                                onClick = { serviceId = if (on) "" else s.id },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) { Text((if (on) "✓ " else "") + s.name) }
                        }
                    }
                }
                OutlinedTextField(
                    toothText,
                    { toothText = it; general = it.isBlank() },
                    label = { Text("السن (فاضي = عامة)") },
                    singleLine = true,
                    enabled = !general,
                    modifier = Modifier.fillMaxWidth().padding(top = DialogGap).testTag("plan_tooth"),
                    shape = dialogFieldShape()
                )
                OutlinedButton(
                    shape = dialogButtonShape(),
                    onClick = { general = !general; if (general) toothText = "" },
                    modifier = Modifier.padding(top = 4.dp)
                ) { Text(if (general) "✓ عامة (مش على سن)" else "عامة (مش على سن)") }
                OutlinedTextField(
                    note,
                    { note = it },
                    label = { Text("ملاحظة (اختياري)") },
                    modifier = Modifier.fillMaxWidth().padding(top = DialogGap).testTag("plan_note"),
                    shape = dialogFieldShape()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (!attempt.begin()) return@TextButton
                val picked = services.firstOrNull { it.id == serviceId }
                if (picked == null) {
                    onDone("اختار الإجراء من قايمة الخدمات")
                    return@TextButton
                }
                val tooth = if (general || toothText.isBlank()) null else Fmt.latinDigits(toothText).trim().toIntOrNull()
                if (!general && toothText.isNotBlank() && (tooth == null || tooth !in 11..48)) {
                    onDone("رقم السن لازم يبقى من ١١ لـ٤٨، أو سيب الخانة فاضية لخطوة عامة")
                    return@TextButton
                }
                saving = true
                val r = repo.addPlanStep(
                    PlanStep(
                        id = attempt.id,
                        patientId = patient.id,
                        tooth = tooth,
                        serviceId = picked.id,
                        serviceName = picked.name,
                        addedAt = Instant.now(),
                        note = note.trim()
                    )
                )
                if (r.state == WriteState.FAILED) { attempt.end(); saving = false }
                onDone("الخطوة: " + receiptLine(r))
                onClose()
            }, enabled = !saving) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

/** «+ دفعة»: مبلغ وطريقة دفع، ومين سجّلها من الحساب الداخل. */
@Composable
fun AddPaymentDialog(
    repo: ClinicRepo,
    patient: Patient,
    recordedBy: String,
    onDone: (String) -> Unit,
    onClose: () -> Unit,
    allowed: Boolean = true,
    /**
     * الزيارة اللي الدفعة بتسددها. فاضية = دفعة على الحساب (من ملف المريض).
     * من حجز = [com.drbadr.myclinic.core.visitIdOf] عشان تبقى سطر جوه حساب الحجز.
     */
    visitId: String = ""
) {
    if (!allowed) {
        MoneyRefusal(onClose)
        return
    }
    var amount by rememberSaveable { mutableStateOf("") }
    var method by remember { mutableStateOf(PayMethod.CASH) }
    // معرّف الدفعة + حارس: الحوار ده كان بيولّد `newId("pay")` جوه الضغطة ومن غير أي
    // حارس — دوسة مزدوجة على «حفظ» كانت بتسجّل دفعتين.
    val attempt = rememberWriteAttempt("pay")
    var saving by remember { mutableStateOf(false) }
    val guard = rememberDirtyGuard(
        "" to amount,
        PayMethod.CASH to method,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text("دفعة") },
        text = {
            Column {
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("المبلغ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                PayMethodList(method) { method = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (!attempt.begin()) return@TextButton
                saving = true
                val v = Fmt.amount(amount)
                if (v == null || v <= 0.0) {
                    attempt.end(); saving = false
                    onDone("المبلغ لازم يبقى أكبر من صفر")
                } else {
                    val r = repo.addPayment(
                        Payment(
                            id = attempt.id, patientId = patient.id, amount = v,
                            method = method, at = Instant.now(), recordedBy = recordedBy,
                            visitId = visitId
                        )
                    )
                    onDone("الدفعة: " + receiptLine(r))
                    onClose()
                }
            }, enabled = !saving) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

/** «+ خصم»: مبلغ وملاحظة، والتاريخ يوم النهاردة زي الصفحة. */
@Composable
fun AddDiscountDialog(
    repo: ClinicRepo,
    patient: Patient,
    onDone: (String) -> Unit,
    onClose: () -> Unit,
    allowed: Boolean = true
) {
    if (!allowed) {
        MoneyRefusal(onClose)
        return
    }
    var amount by rememberSaveable { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    // نفس القاعدة على الخصم: معرّف واحد للمحاولة، ودوسة تانية مش خصم تاني.
    val attempt = rememberWriteAttempt("disc")
    var saving by remember { mutableStateOf(false) }
    val guard = rememberDirtyGuard(
        "" to amount,
        "" to note,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text("خصم") },
        text = {
            Column {
                OutlinedTextField(amount, { amount = it }, label = { Text("المبلغ") }, singleLine = true, shape = dialogFieldShape())
                OutlinedTextField(note, { note = it }, label = { Text("ملاحظة") }, singleLine = true, shape = dialogFieldShape())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (!attempt.begin()) return@TextButton
                saving = true
                val v = Fmt.amount(amount)
                if (v == null || v <= 0.0) {
                    attempt.end(); saving = false
                    onDone("المبلغ لازم يبقى أكبر من صفر")
                } else {
                    val now = Instant.now()
                    val r = repo.addDiscount(
                        Discount(
                            id = attempt.id,
                            patientId = patient.id,
                            amount = v,
                            // **ISO، مش dd/MM/yyyy.** القارئ (`discountInstant`) والتقارير
                            // وفلتر الفترة في الصفحة كلهم بيقروا ISO؛ الكتابة بالتنسيق
                            // المعروض كانت بتخلّي الخصم «تاريخه مش مفهوم» = ١٩٧٠.
                            date = LocalDate.now().toString(),
                            note = note.trim(),
                            createdAt = now.toString()
                        )
                    )
                    onDone("الخصم: " + receiptLine(r))
                    onClose()
                }
            }, enabled = !saving) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

/** «+ متابعة»: فترات القديم + تاريخ بإيدك، و everyDays عشان التكرار يفضل زي ما هو. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddFollowUpDialog(
    repo: ClinicRepo,
    patient: Patient,
    onDone: (String) -> Unit,
    onClose: () -> Unit
) {
    val today = rememberToday()
    // اليوم اللي الحوار فتح عليه: خانة «أو تاريخ» بتتولد «النهاردة»، فالحفظ بعد نص
    // الليل وهي لسه على يومها لازم يحسب الميعاد من اليوم الجديد مش من اللي فات.
    val openedOn = remember { LocalDate.now() }
    val presets = listOf(1 to "كل يوم", 2 to "يومين", 7 to "أسبوع", 15 to "15 يوم", 30 to "شهر")
    var days by remember { mutableStateOf(7) }
    // **الخانة بتتكتب لوحدها** (طلبه ٢٩/١٢ 18:34، وتوضيحه بعده): كانت بتفضل بقيمة
    // قديمة وسطر «الميعاد» بيقول تاريخ تاني، فالشاشة كانت بتوري تاريخين في نفس الوقت.
    // دلوقتي بتفتح **بتاريخ اليوم** — «عاوزه يكتب تاريخ اليوم جوا لحد م انا اعدل فيه،
    // اضغط على اي خيار» — وأول ما يدوس مدة بتتغيّر للتاريخ اللي هيطلع، ولو كتب بإيده
    // بيفضل زي ما كتبه لحد ما يدوس مدة تانية.
    var manual by remember { mutableStateOf(Fmt.date(today)) }
    // مفيش مدة مختارة والحوار فاتح: التاريخ اللي جوه هو النهاردة، فعلامة ✓ على «أسبوع»
    // كانت هتقول إن الميعاد 5/1 وهو مكتوب النهاردة.
    var picked by remember { mutableStateOf(false) }
    // و`days` بيفضل زي ما هو لو كتب بإيده، عشان `everyDays` (التكرار) مايتغيّرش من
    // غير ما يطلبه.
    // المتابعة سجل زيه زي أي سجل: معرّف واحد للمحاولة وحارس قبل الكتابة.
    // قبل كده كان `newId("fu")` جوه الضغطة، فدوسة مزدوجة على «حفظ» كانت بتسجّل
    // متابعتين، وكل واحدة بمعرّف مختلف — يعني الطابور كان بيشيل الاتنين كمان،
    // والاتنين يتكتبوا لما النت يرجع.
    val attempt = rememberWriteAttempt("fu")
    // والقفل: من أول ما الكتابة تبدأ لحد ما تخلص، الزرار مش بيتداس تاني.
    var saving by remember { mutableStateOf(false) }
    // القيمة اللي الحوار بيفتح عليها — والخانة بقت مليانة، فالمقارنة بتبدأ منها.
    val guard = rememberDirtyGuard(
        Fmt.date(today) to manual,
        7 to days,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text("متابعة") },
        text = {
            Column {
                // خمس فترات في صف واحد: على 1.0 بيسعوا، وعند 2.0 الكلمة بتضاعف
                // والزرار معاها — الصف الثابت كان بيقصّ اللي آخره (واللي بيتقصّ
                // مش بيتداس). `FlowRow` بينزلهم سطر جديد لما يخلصوا مساحة،
                // والترتيب والكلام زي ما هما.
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(DialogGap)
                ) {
                    presets.forEach { (d, label) ->
                        OutlinedButton(
                            shape = dialogButtonShape(), onClick = {
                            days = d
                            picked = true
                            manual = Fmt.date(today.plusDays(d.toLong()))
                        }) {
                            Text((if (picked && days == d) "✓ " else "") + label)
                        }
                    }
                }
                OutlinedTextField(
                    manual,
                    { manual = it; picked = false },
                    label = { Text("أو تاريخ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = DialogGap).testTag("followup_date"),
                    shape = dialogFieldShape()
                )
                // السطر بيقول الميعاد اللي هيتحفظ فعلًا: التاريخ اللي في الخانة لو
                // مقروء، وإلا المدة المختارة.
                Text(
                    "الميعاد: " + Fmt.date(parseDay(manual)?.let { followToday(it, openedOn, today) }
                        ?: today.plusDays(days.toLong())),
                    Modifier.padding(top = DialogGap)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (!attempt.begin()) return@TextButton
                saving = true
                val due = parseDay(manual)?.let { followToday(it, openedOn, today) }
                    ?: today.plusDays(days.toLong())
                val r = repo.addFollowUp(
                    FollowUp(
                        id = attempt.id,
                        patientId = patient.id,
                        patientName = patient.name,
                        due = due,
                        note = "",
                        everyDays = days
                    )
                )
                if (r.state == WriteState.FAILED) { attempt.end(); saving = false }
                onDone("المتابعة: " + receiptLine(r))
                onClose()
            }, enabled = !saving) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

/**
 * «تعديل الفلوس» — نسخة من الشاشة اللي في صفحة الويب، بنفس الترتيب والكلام العربي.
 *
 * الدكتور قال بالحرف: «انا عاوزه زي صفحة الويب في الشكل». فالحوار شاشة كاملة:
 * **التلات كروت** (خدمات الزيارة الحالية · متأخر من قبل · المتبقي عليه) و**كشف الحساب**
 * جوه الشاشة نفسها — زي الصفحة — وبعدهم «الزيارات (N)» بمبلغ قابل للتعديل، و«الخصومات (N)»
 * بتاريخها وسببها، و«المدفوعات (N)» بطريقتها، وسطر الجُمَل، والحفظ بيطبّق كل الشاشة مرة واحدة.
 *
 * والحوار القديم كان `visitsOf(patient.id).maxByOrNull { it.at }` — آخر زيارة وبس —
 * وبيملا حقلين بـ`remember` مرة واحدة: مريض عنده ٣٠٠ ج.م في الهيدر وآخر زيارة بصفر
 * كان الحوار بيقوله «0 ج.م» ومفيش رصيد ولا مدفوع ولا كشف حساب.
 */
@Composable
fun EditMoneyDialog(
    repo: ClinicRepo,
    patient: Patient,
    onDone: (String) -> Unit,
    onClose: () -> Unit,
    allowed: Boolean = true
) {
    if (!allowed) {
        MoneyRefusal(onClose)
        return
    }
    val p = LocalPalette.current
    val visits = repo.visitsOf(patient.id).sortedByDescending { it.at }
    val payments = repo.paymentsOf(patient.id).sortedByDescending { it.at }
    val discounts = repo.discountsOf(patient.id)
    val money = patientMoney(repo, patient.id)
    val rows = statementRows(repo, patient.id)

    var visitText by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var payText by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var payMethodEdit by remember { mutableStateOf<Map<String, PayMethod>>(emptyMap()) }
    var discText by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var methodOpenFor by remember { mutableStateOf<String?>(null) }
    var newPayment by remember { mutableStateOf("") }
    var newPayMethod by remember { mutableStateOf(PayMethod.CASH) }
    // اليوم اللي الحوار فتح عليه: خانتين الدفع والخصم بيتولدوا «النهاردة»، فاللي
    // بيفضل منهم على يومه والحفظ بعد نص الليل بيتسجل على اليوم الجديد.
    val openedOn = remember { LocalDate.now() }
    var newPayDate by remember { mutableStateOf(Fmt.date(LocalDate.now())) }
    var newDiscount by remember { mutableStateOf("") }
    var newDiscDate by remember { mutableStateOf(Fmt.date(LocalDate.now())) }
    var newDiscNote by remember { mutableStateOf("") }
    var gone by remember { mutableStateOf<Set<String>>(emptySet()) }
    var error by remember { mutableStateOf<String?>(null) }

    fun visitNow(v: Visit): Double = visitText[v.id]?.let { numberOf(it) } ?: (v.priceOverride ?: v.total)
    fun payNow(x: Payment): Double = payText[x.id]?.let { numberOf(it) } ?: x.amount
    fun discNow(d: Discount): Double = discText[d.id]?.let { numberOf(it) } ?: d.amount

    val servicesTotal = visits.sumOf { visitNow(it) }
    val paidTotal = payments.filter { it.id !in gone }.sumOf { payNow(it) }
    val discTotal = discounts.filter { it.id !in gone }.sumOf { discNow(it) }
    // **نفس عدّاد تاب «الخصومات» بالظبط.** التاب بيعدّ خصم الزيارة كمان، والحوار كان
    // بيعدّ خصومات الحساب بس — رقمين مختلفين لنفس الحاجة في نفس التطبيق (قراره ٢٩/١٢:
    // «الدكتور لو شاف رقمين مختلفين مش هيثق في ولا واحد»).
    val visitDiscs = visits.filter { com.drbadr.myclinic.core.Money.discountOf(it) > 0 }
    val balanceNow = Math.round((servicesTotal - paidTotal - discTotal) * 100.0) / 100.0

    fun plain(v: Double): String = if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()

    fun save() {
        val bad = visitText.values.any { numberOf(it) == null } ||
            payText.values.any { numberOf(it) == null } ||
            discText.values.any { numberOf(it) == null } ||
            (newDiscount.isNotBlank() && numberOf(newDiscount) == null) ||
            (newPayment.isNotBlank() && numberOf(newPayment) == null)
        if (bad) {
            error = "في مبلغ مش رقم — راجع الخانات"
            return
        }
        // ١) الزيارات: السعر الصافي بس. الخصم بيتحسب من البنود جوّه `reprice`،
        // فتمرير صفر هنا مابيمسحش خصم قايم — بيسيبه يتعاد حسابه.
        for ((id, text) in visitText) {
            val v = visits.firstOrNull { it.id == id } ?: continue
            val now = numberOf(text) ?: continue
            if (now != (v.priceOverride ?: v.total)) repo.setVisitPrice(id, now, 0.0)
        }
        // ٢) الدفعات: تعديل (مبلغ وطريقة) أو مسح
        for (x in payments) {
            if (x.id in gone) { repo.deletePayment(x.id); continue }
            val now = payNow(x)
            val method = payMethodEdit[x.id] ?: x.method
            if (now != x.amount || method != x.method) repo.editPayment(x.id, now, method)
        }
        // ٣) الخصومات: تعديل أو مسح
        for (d in discounts) {
            if (d.id in gone) { repo.deleteDiscount(d.id); continue }
            val now = discNow(d)
            if (now != d.amount) repo.editDiscount(d.id, now)
        }
        // ٤) الجديد: بتاريخ وطريقة وسبب، زي مودال الصفحة
        numberOf(newDiscount)?.takeIf { it > 0.0 }?.let { amount ->
            repo.addDiscount(
                Discount(
                    id = com.drbadr.myclinic.core.newId("d"),
                    patientId = patient.id,
                    amount = amount,
                    date = (Fmt.day(newDiscDate)?.let { followToday(it, openedOn, LocalDate.now()) }
                        ?: LocalDate.now()).toString(),
                    note = newDiscNote.trim(),
                    createdAt = Instant.now().toString()
                )
            )
        }
        numberOf(newPayment)?.takeIf { it > 0.0 }?.let { amount ->
            val day = Fmt.day(newPayDate)?.let { followToday(it, openedOn, LocalDate.now()) }
                ?: LocalDate.now()
            repo.addPayment(
                Payment(
                    id = com.drbadr.myclinic.core.newId("pay"),
                    patientId = patient.id,
                    amount = amount,
                    method = newPayMethod,
                    at = day.atTime(12, 0).atZone(java.time.ZoneId.systemDefault()).toInstant(),
                    recordedBy = ""
                )
            )
        }
        onDone("الفلوس: اتعدلت")
        onClose()
    }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = androidx.compose.ui.graphics.Color.Transparent) {
            GlassBackdrop {
                // **حافة الشريط + الكيبورد** (عيب أندرويد ١٥): الحوار كامل الشاشة
                // وحوافه مابيتاخدوش، فآخر حاجة فيه بتقعد تحت شريط التنقل.
                Column(
                    Modifier.fillMaxSize().imePadding().screenEdgeInset()
                        .verticalScroll(rememberScrollState()).padding(16.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "تعديل الفلوس — " + patient.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onClose) { Text("✕") }
                    }
                    Text(
                        "غيّر أي مبلغ من هنا — سعر الزيارة أو قيمة الدفعة — والرصيد بيتحسب من " +
                            "جديد لوحده. الرصيد دلوقتي: " + totalValueText(money) + ".",
                        style = MaterialTheme.typography.bodySmall
                    )
                    error?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = p.danger)
                    }

                    // ---- التلات كروت، زي الصفحة بالحرف
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(DialogGap)) {
                        Column(Modifier.weight(1f)) {
                            Text("خدمات الزيارة الحالية", style = MaterialTheme.typography.bodySmall)
                            Text(
                                Fmt.money(money.currentVisitNet) +
                                    (money.currentVisitDate?.let { " · " + Fmt.date(it) } ?: ""),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text("متأخر من قبل", style = MaterialTheme.typography.bodySmall)
                            Text(
                                if (money.carriedPiasters > 0L) Fmt.money(money.carried) else "مفيش",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text("المتبقي عليه", style = MaterialTheme.typography.bodySmall)
                            Text(totalValueText(money), style = MaterialTheme.typography.titleSmall)
                        }
                    }

                    // ---- كشف الحساب، جوه الشاشة
                    Text("كشف الحساب", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
                    if (rows.isEmpty()) {
                        Text("مفيش حركة لسه.", style = MaterialTheme.typography.bodySmall)
                    }
                    rows.takeLast(6).reversed().forEach { r ->
                        Text(
                            Fmt.date(r.at) + " · " + r.label + " · " + Fmt.money(r.amount) +
                                " · الرصيد بعدها " + Fmt.money(r.after),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    // ---- الزيارات
                    Text("الزيارات (" + visits.size + ")", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
                    visits.forEach { v ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                // **«خدمة» مش «خصم»** لزيارة من غير بنود: كانت بتتسمى خصم
                                // والزيارة مالهاش علاقة بالخصم (عيب من المراجعة).
                                Text(
                                    v.services.joinToString(" + ") { it.name }.ifBlank { "خدمة" },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(Fmt.date(v.at), style = MaterialTheme.typography.bodySmall)
                            }
                            OutlinedTextField(
                                value = visitText[v.id] ?: plain(v.priceOverride ?: v.total),
                                onValueChange = { visitText = visitText + (v.id to it); error = null },
                                singleLine = true,
                                modifier = Modifier.width(120.dp).testTag("money_visit_" + v.id)
                            )
                        }
                    }

                    // ---- الخصومات
                    Text("الخصومات (" + (discounts.count { it.id !in gone } + visitDiscs.size) + ")", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
                    if (discounts.none { it.id !in gone } && visitDiscs.isEmpty()) {
                        Text("مفيش خصومات", style = MaterialTheme.typography.bodySmall)
                    }
                    // خصومات الزيارات: بتتعرض زي التاب، وبتتعدّل من سعر الزيارة نفسها فوق.
                    visitDiscs.forEach { v ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("خصم على زيارة", style = MaterialTheme.typography.bodyMedium)
                                Text(Fmt.date(v.at), style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                com.drbadr.myclinic.core.Fmt.money(com.drbadr.myclinic.core.Money.discountOf(v) / 100.0),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    discounts.filter { it.id !in gone }.forEach { d ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(d.note.ifBlank { "خصم" }, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    com.drbadr.myclinic.core.discountDateText(d),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            OutlinedTextField(
                                value = discText[d.id] ?: plain(d.amount),
                                onValueChange = { discText = discText + (d.id to it); error = null },
                                singleLine = true,
                                modifier = Modifier.width(120.dp).testTag("money_discount_" + d.id)
                            )
                            TextButton(onClick = { gone = gone + d.id }) { Text("✕") }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DialogGap)) {
                        OutlinedTextField(
                            value = newDiscount,
                            onValueChange = { newDiscount = it; error = null },
                            singleLine = true,
                            label = { Text("خصم جديد") },
                            modifier = Modifier.weight(1f).testTag("money_new_discount")
                        )
                        OutlinedTextField(
                            value = newDiscDate,
                            onValueChange = { newDiscDate = it },
                            singleLine = true,
                            label = { Text("التاريخ") },
                            modifier = Modifier.weight(1f).testTag("money_new_discount_date")
                        )
                    }
                    OutlinedTextField(
                        value = newDiscNote,
                        onValueChange = { newDiscNote = it },
                        singleLine = true,
                        label = { Text("سبب الخصم") },
                        modifier = Modifier.fillMaxWidth().testTag("money_new_discount_note")
                    )

                    // ---- المدفوعات
                    Text("المدفوعات (" + payments.count { it.id !in gone } + ")", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
                    if (payments.none { it.id !in gone }) {
                        Text("مفيش مدفوعات لسه.", style = MaterialTheme.typography.bodySmall)
                    }
                    payments.filter { it.id !in gone }.forEach { x ->
                        val m = payMethodEdit[x.id] ?: x.method
                        Column(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("دفعة", style = MaterialTheme.typography.bodyMedium)
                                    Text(Fmt.date(x.at), style = MaterialTheme.typography.bodySmall)
                                }
                                OutlinedTextField(
                                    value = payText[x.id] ?: plain(x.amount),
                                    onValueChange = { payText = payText + (x.id to it); error = null },
                                    singleLine = true,
                                    modifier = Modifier.width(120.dp).testTag("money_payment_" + x.id)
                                )
                                TextButton(onClick = { gone = gone + x.id }) { Text("✕") }
                            }
                            // **طريقة الدفع لكل سطر** (الصفحة عندها القايمة كاملة، مش نص ثابت).
                            OutlinedButton(
                                onClick = { methodOpenFor = if (methodOpenFor == x.id) null else x.id },
                                modifier = Modifier.testTag("money_payment_method_" + x.id)
                            ) { Text("الطريقة: " + m.label, style = MaterialTheme.typography.bodySmall) }
                            if (methodOpenFor == x.id) {
                                PayMethodList(m) { picked -> payMethodEdit = payMethodEdit + (x.id to picked); methodOpenFor = null }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DialogGap)) {
                        OutlinedTextField(
                            value = newPayment,
                            onValueChange = { newPayment = it; error = null },
                            singleLine = true,
                            label = { Text("دفعة جديدة") },
                            modifier = Modifier.weight(1f).testTag("money_new_payment")
                        )
                        OutlinedTextField(
                            value = newPayDate,
                            onValueChange = { newPayDate = it },
                            singleLine = true,
                            label = { Text("التاريخ") },
                            modifier = Modifier.weight(1f).testTag("money_new_payment_date")
                        )
                    }
                    OutlinedButton(onClick = { methodOpenFor = if (methodOpenFor == "new") null else "new" }) {
                        Text("طريقة الدفعة الجديدة: " + newPayMethod.label, style = MaterialTheme.typography.bodySmall)
                    }
                    if (methodOpenFor == "new") {
                        PayMethodList(newPayMethod) { picked -> newPayMethod = picked; methodOpenFor = null }
                    }

                    // ---- سطر الجُمَل، وفيه الخصم
                    Text(
                        "الخدمات " + Fmt.money(servicesTotal) + " — المدفوع " + Fmt.money(paidTotal) +
                            " — الخصم " + Fmt.money(discTotal) + " — " +
                            (if (balanceNow > 0) "عليه " else if (balanceNow < 0) "له " else "") +
                            Fmt.money(Math.abs(balanceNow)),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                    Text(
                        "لو مختار تغيير الخدمة نفسها، امسح الزيارة من جدول الزيارات في الملف، وضيفها " +
                            "من جديد — ها يتعدل المبلغ بس، علامة ✕ على الدفعات والخصومات بتشيل السطر، " +
                            "والحفظ بيطبق كل اللي في الشاشة.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onClose, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                        Button(onClick = { save() }, modifier = Modifier.weight(1f).testTag("money_save")) {
                            Text("حفظ التعديلات")
                        }
                    }
                }
            }
        }
    }
}

/**
 * «تعديل دفعة»: المبلغ والطريقة على نفس المستند — زي الصفحة
 * (patchRec('payments',{amount,method}))، مش مسح وإعادة تسجيل.
 *
 * خطوتين مقصودتين: الحقول، وبعدها تأكيد بيسمّي القديم والجديد («من ٣٠٠ لـ ٥٠٠»).
 * التأكيد هو اللي بيخلي التعديل قرار الدكتور، مش رقم اتغيّر في سرّه.
 */
@Composable
fun EditPaymentDialog(
    repo: ClinicRepo,
    payment: Payment,
    onDone: (String) -> Unit,
    onClose: () -> Unit,
    allowed: Boolean = true
) {
    if (!allowed) {
        MoneyRefusal(onClose)
        return
    }
    // المبلغ بيتكتب بالأرقام اللاتينية عشان numberOf تقراه زي أي خانة تانية.
    var amountText by rememberSaveable {
        mutableStateOf(if (payment.amount % 1.0 == 0.0) payment.amount.toLong().toString() else payment.amount.toString())
    }
    var method by remember { mutableStateOf(payment.method) }
    var asking by remember { mutableStateOf(false) }
    val newAmount = numberOf(amountText)

    if (!asking) {
        val guard = rememberDirtyGuard(
            payment.amount to numberOf(amountText),
            payment.method to method,
        )
        GlassAlertDialog(
            onDismissRequest = { guard.close(onClose) },
            title = { Text("تعديل دفعة") },
            text = {
                Column {
                    Text("دفعة " + Fmt.money(payment.amount) + " · " + payment.method.label)
                    OutlinedTextField(amountText, { amountText = it }, label = { Text("المبلغ") }, singleLine = true, shape = dialogFieldShape())
                    PayMethodList(method) { method = it }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newAmount == null || newAmount <= 0.0) {
                        onDone("المبلغ لازم يبقى رقم أكبر من صفر")
                    } else {
                        asking = true
                    }
                }) { Text("كمّل") }
            },
            dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
        )
        UnsavedChangesDialog(guard) { onClose() }
        return
    }

    // خطوة التأكيد: بتسمّي القديم والجديد قبل ما تكتب حاجة.
    val moneyLine = "المبلغ: من " + Fmt.money(payment.amount) + " لـ " + Fmt.money(newAmount ?: payment.amount)
    val methodLine = if (method == payment.method) "الطريقة: " + method.label
        else "الطريقة: من " + payment.method.label + " لـ " + method.label
    GlassAlertDialog(
        onDismissRequest = { asking = false },
        title = { Text("تأكيد تعديل الدفعة") },
        text = { Column { Text(moneyLine); Text(methodLine) } },
        confirmButton = {
            TextButton(onClick = {
                val r = repo.editPayment(payment.id, newAmount ?: payment.amount, method)
                onDone("الدفعة: " + receiptLine(r))
                onClose()
            }) { Text("عدّل") }
        },
        dismissButton = { TextButton(onClick = { asking = false }) { Text("رجوع") } }
    )
}

/**
 * «تعديل خصم»: المبلغ بس، على نفس المستند — والخطوة التانية بتسمّي القديم والجديد
 * («من ١٠٠ لـ ١٥٠») قبل ما تكتب. السطر بيفضل مكانه في الكشف، لأن المسح وإعادة
 * التسجيل بيدّي الخصم تاريخ جديد.
 */
@Composable
fun EditDiscountDialog(
    repo: ClinicRepo,
    discount: Discount,
    onDone: (String) -> Unit,
    onClose: () -> Unit,
    allowed: Boolean = true
) {
    if (!allowed) {
        MoneyRefusal(onClose)
        return
    }
    var amountText by rememberSaveable {
        mutableStateOf(if (discount.amount % 1.0 == 0.0) discount.amount.toLong().toString() else discount.amount.toString())
    }
    var asking by remember { mutableStateOf(false) }
    val newAmount = numberOf(amountText)

    if (!asking) {
        val guard = rememberDirtyGuard(
            discount.amount to numberOf(amountText),
        )
        GlassAlertDialog(
            onDismissRequest = { guard.close(onClose) },
            title = { Text("تعديل خصم") },
            text = {
                Column {
                    Text("خصم " + Fmt.money(discount.amount))
                    OutlinedTextField(amountText, { amountText = it }, label = { Text("المبلغ") }, singleLine = true, shape = dialogFieldShape())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newAmount == null || newAmount <= 0.0) {
                        onDone("المبلغ لازم يبقى رقم أكبر من صفر")
                    } else {
                        asking = true
                    }
                }) { Text("كمّل") }
            },
            dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
        )
        UnsavedChangesDialog(guard) { onClose() }
        return
    }

    GlassAlertDialog(
        onDismissRequest = { asking = false },
        title = { Text("تأكيد تعديل الخصم") },
        text = { Text("المبلغ: من " + Fmt.money(discount.amount) + " لـ " + Fmt.money(newAmount ?: discount.amount)) },
        confirmButton = {
            TextButton(onClick = {
                val r = repo.editDiscount(discount.id, newAmount ?: discount.amount)
                onDone("الخصم: " + receiptLine(r))
                onClose()
            }) { Text("عدّل") }
        },
        dismissButton = { TextButton(onClick = { asking = false }) { Text("رجوع") } }
    )
}

/** رقم من نص مكتوب بالعربي أو اللاتيني، ومن غير «ج.م». */
internal fun numberOf(text: String): Double? = Fmt.amount(text)

/** تاريخ يوم/شهر/سنة بالأرقام — عربية أو لاتينية. */
internal fun parseDay(text: String): LocalDate? = Fmt.day(text)

/** «تعديل البيانات»: الاسم والتليفون والعنوان والملاحظة — استبدال لملف المريض نفسه. */
@Composable
fun EditPatientDialog(
    repo: ClinicRepo,
    patient: Patient,
    onDone: (String) -> Unit,
    onClose: () -> Unit
) {
    var name by remember { mutableStateOf(patient.name) }
    var phone by remember { mutableStateOf(patient.phone) }
    var address by remember { mutableStateOf(patient.address) }
    var note by remember { mutableStateOf(patient.note) }
    val guard = rememberDirtyGuard(
        patient.name to name,
        patient.phone to phone,
        patient.address to address,
        patient.note to note,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text("تعديل البيانات") },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text("الاسم") }, singleLine = true, shape = dialogFieldShape())
                OutlinedTextField(phone, { phone = it }, label = { Text("التليفون") }, singleLine = true, shape = dialogFieldShape())
                OutlinedTextField(address, { address = it }, label = { Text("العنوان") }, singleLine = true, shape = dialogFieldShape())
                OutlinedTextField(note, { note = it }, label = { Text("ملاحظة") }, singleLine = true, shape = dialogFieldShape())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isBlank()) {
                    onDone("الاسم مينفعش يفضل فاضي")
                } else {
                    val r = repo.updatePatient(
                        patient.copy(
                            name = name.trim(),
                            phone = phone.trim(),
                            address = address.trim(),
                            note = note.trim()
                        )
                    )
                    onDone("البيانات: " + receiptLine(r))
                    onClose()
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

/**
 * «مريض جديد» من الاختصارات في الشاشة الرئيسية: تسجيل ملف مريض **بس** — من غير حجز
 * ومن غير ما يدخل طابور النهاردة. نفس شاشة الصفحة بالحرف (`patientModal`،
 * app.js:3876-3889): الاسم (لازم)، الموبايل، العنوان (اختياري)، ملاحظات طبية.
 * وبعد الحفظ بتفتح ملف المريض زي الصفحة (`nav('patient', p.id)`، app.js:5981).
 *
 * **مش نفس «حجز جديد»**: «حجز جديد» بيعمل حجز في طابور النهاردة، وده بيسجّل ملف بس
 * — الفرق اللي الدكتور قاله بنفسه.
 */
@Composable
internal fun NewPatientDialog(
    state: AppState,
    onClose: () -> Unit,
    onSaved: (Patient) -> Unit
) {
    val p = LocalPalette.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    // المعرّف برّه الضغطة: دوسة تانية على «حفظ» بعد إعادة الرسم تكتب نفس المريض بدل
    // ما تعمل ملف تاني — نفس الدرس اللي في `rememberWriteAttemptFor`.
    val id = remember { newId("pat") }

    GlassAlertDialog(
        onDismissRequest = onClose,
        title = { Text("مريض جديد") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("الاسم") },
                    singleLine = true,
                    // العلامة دي مش تزيين: صفحة المرضى فيها خانة بحث فوق الفورم، والتست كان
                    // بيكتب في «أول خانة نص في الشجرة» = البحث، فخانة الاسم تفضل فاضية والحفظ
                    // يترفض — والتست يقول «المريض ماتسجلش» وهو اللي غلط.
                    modifier = Modifier.fillMaxWidth().testTag("new_patient_name")
                )
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الموبايل / واتساب") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("العنوان (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ملاحظات طبية") },
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = p.danger) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val clean = name.trim()
                if (clean.isEmpty()) {
                    error = "اكتب اسم المريض الأول"
                    return@TextButton
                }
                if (!state.identity.can("patients")) {
                    error = "تسجيل المرضى مش ضمن صلاحياتك — دي صلاحية المدير"
                    return@TextButton
                }
                val patient = Patient(
                    id = id,
                    name = clean,
                    phone = phone.trim(),
                    address = address.trim(),
                    note = note.trim()
                )
                // مفيش حجز ومفيش زيارة: ملف بس، زي الصفحة.
                val ok = runCatching { state.repo.addPatient(patient); true }.getOrDefault(false)
                if (!ok) {
                    error = "المريض ماتسجلش — جرّب تاني"
                    return@TextButton
                }
                state.bumpRevision()
                onSaved(patient)
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

/**
 * طرق الدفع تحت بعض، زرار بعرض الكارت في كل سطر — نفس شكل اختيار نوع الخدمة.
 * تسعة في صف واحد كانوا بيلفّوا على تلات سطور وأسماء زي «تحويل بنكي» كانت بتتقص.
 * القايمة بتتزحلق جوه الحوار لو مالقيتش مساحة.
 */
@Composable
private fun PayMethodList(selected: PayMethod, onPick: (PayMethod) -> Unit) {
    Column(
        Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(DialogGap)
    ) {
        PayMethod.entries.forEach { m ->
            OutlinedButton(onClick = { onPick(m) }, modifier = Modifier.fillMaxWidth()) {
                Text(
                    (if (m == selected) "✓ " else "") + m.label,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

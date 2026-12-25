package com.drbadr.myclinic.ui.patients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.LocalPalette
import java.time.Instant
import java.time.LocalDate

private fun newId(prefix: String): String = com.drbadr.myclinic.core.newId(prefix)

/**
 * بوابة الفلوس جوه الحوار نفسه، مش في الشاشة بس (SPEC 3.2: «كل فعل بيتحقق
 * في مكانه، مش في الشاشة»). اللي عنده «الحسابات» بيكمّل، وغيره بيشوف السبب.
 */
@Composable
private fun MoneyRefusal(onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("محتاج حاجة كمان") },
        text = { Text("الفلوس دي صلاحية المدير — الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات") },
        confirmButton = { TextButton(onClick = onClose) { Text("تمام") } }
    )
}

/** نص نتيجة الكتابة — بيتقال للدكتور زي ما هو، مش «تم». */
internal fun receiptLine(receipt: com.drbadr.myclinic.core.WriteReceipt): String = when (receipt.state) {
    WriteState.ACKED -> "اتحفظ"
    WriteState.QUEUED -> "هيتبعت لما النت يرجع"
    WriteState.FAILED -> "متحفظش — جرّب تاني"
}

/**
 * «+ زيارة / خدمة»: خدمات من قايمة الأسعار بسعرها، وخصم اختياري —
 * نفس محرّر الخدمات في الصفحة (`svcEditorHTML` app.js:3556): الخدمات، خصم (اختياري)،
 * والسعر الإجمالي بعد الخصم. السعر المخزّن على الزيارة هو الصافي (`data-svc-net-input`)،
 * والخصم بيتحفظ في خانته — عشان كشف الحساب يطلع «الخدمات X − خصم Y».
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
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
    // ملاحظات الزيارة — عمود «ملاحظات» في جدول الزيارات بالصفحة القديمة
    var notesText by remember { mutableStateOf("") }
    val gross = services.filter { it.id in picked.value }.sumOf { it.price }
    val disc = (numberOf(discText) ?: 0.0).coerceAtLeast(0.0)
    val net = Math.round(Math.max(0.0, gross - disc) * 100.0) / 100.0
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("زيارة / خدمة") },
        text = {
            // التاجات بتتشاف من uiautomator بس لو الشجرة بتصدّرها: فورم الحجز بيعمل كده
            // (`BookingsScreen.kt:1198`) والحوار ده مكانش — فخانة ليها تاج كانت بتبان
            // كأنها مش موجودة. نفس العلم، نفس التخطيط، ومفيش أي تغيير في الشكل.
            //
            // ماتشيلش السطر ده كضجيج: من غيره كل خانة في الحوار ده مش متلاقية بالاسم،
            // واللي بيقيس بيدوّر على خانة موجودة على الشاشة ومالقيهاش — اللي حصل فعلًا
            // النهارده. الـ`@OptIn` فوق الدالة مش اختياري: `testTagsAsResourceId` لسه
            // `ExperimentalComposeUiApi`، ومن غيره الترجمة بتقع (مش الاختبار).
            Column(Modifier.semantics { testTagsAsResourceId = true }) {
                if (services.isEmpty()) Text("مفيش خدمات في قايمة الأسعار لسه.")
                services.forEach { s ->
                    val on = s.id in picked.value
                    OutlinedButton(
                        onClick = {
                            picked.value = if (on) picked.value - s.id else picked.value + s.id
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    ) { Text((if (on) "✓ " else "") + s.name + " · " + Fmt.money(s.price)) }
                }
                // الخدمات · خصم (اختياري) · السعر الإجمالي بعد الخصم — ترتيب الصفحة
                Text("الخدمات: " + Fmt.money(gross), Modifier.padding(top = 6.dp))
                OutlinedTextField(
                    discText,
                    { discText = it },
                    label = { Text("خصم (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )
                Text("السعر الإجمالي بعد الخصم: " + Fmt.money(net), Modifier.padding(top = 4.dp))
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("ملاحظات (اختياري)") },
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp).testTag("visit_notes")
                )
                // نفس سطر التوضيح اللي تحت المحرّر في الصفحة (svcRecalc)
                if (disc > 0.0) {
                    Text(
                        if (disc > gross)
                            "الخصم " + Fmt.money(disc) + " — " + Fmt.money(gross) +
                                " على الزيارة و" + Fmt.money(Math.round((disc - gross) * 100.0) / 100.0) +
                                " هتتخصم من حساب المريض القديم."
                        else
                            "الخدمات " + Fmt.money(gross) + " − خصم " + Fmt.money(disc) +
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
                val lines = services.filter { it.id in picked.value }
                    .map { VisitLine(it.id, it.name, it.price) }
                if (lines.isEmpty()) {
                    onDone("اختار خدمة واحدة على الأقل")
                } else {
                    // الصافي هو اللي بيتخزّن كسعر الزيارة، والخصم في خانته
                    repo.addVisit(
                        Visit(
                            newId("v"), patient.id, Instant.now(), lines,
                            discount = disc, priceOverride = net, notes = notesText.trim()
                        )
                    )
                    onDone("الزيارة اتسجلت")
                    onClose()
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

/** «+ دفعة»: مبلغ وطريقة دفع، ومين سجّلها من الحساب الداخل. */
@Composable
fun AddPaymentDialog(
    repo: ClinicRepo,
    patient: Patient,
    recordedBy: String,
    onDone: (String) -> Unit,
    onClose: () -> Unit,
    allowed: Boolean = true
) {
    if (!allowed) {
        MoneyRefusal(onClose)
        return
    }
    var amount by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(PayMethod.CASH) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("دفعة") },
        text = {
            Column {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("المبلغ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                // كل طرق الدفع، أربعة في السطر — القديم بيعرضها كلها
                PayMethod.entries.chunked(4).forEach { row ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        row.forEach { m ->
                            OutlinedButton(onClick = { method = m }, modifier = Modifier.weight(1f)) {
                                Text(
                                    (if (m == method) "✓ " else "") + m.label,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = Fmt.amount(amount)
                if (v == null || v <= 0.0) {
                    onDone("المبلغ لازم يبقى أكبر من صفر")
                } else {
                    val r = repo.addPayment(Payment(newId("pay"), patient.id, v, method, Instant.now(), recordedBy))
                    onDone("الدفعة: " + receiptLine(r))
                    onClose()
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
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
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("خصم") },
        text = {
            Column {
                OutlinedTextField(amount, { amount = it }, label = { Text("المبلغ") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("ملاحظة") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = Fmt.amount(amount)
                if (v == null || v <= 0.0) {
                    onDone("المبلغ لازم يبقى أكبر من صفر")
                } else {
                    val now = Instant.now()
                    val r = repo.addDiscount(
                        Discount(
                            id = newId("disc"),
                            patientId = patient.id,
                            amount = v,
                            date = Fmt.date(now),
                            note = note.trim(),
                            createdAt = now.toString()
                        )
                    )
                    onDone("الخصم: " + receiptLine(r))
                    onClose()
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

/** «+ متابعة»: فترات القديم + تاريخ بإيدك، و everyDays عشان التكرار يفضل زي ما هو. */
@Composable
fun AddFollowUpDialog(
    repo: ClinicRepo,
    patient: Patient,
    onDone: (String) -> Unit,
    onClose: () -> Unit
) {
    val presets = listOf(1 to "كل يوم", 2 to "يومين", 7 to "أسبوع", 15 to "15 يوم", 30 to "شهر")
    var days by remember { mutableStateOf(7) }
    var manual by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("متابعة") },
        text = {
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    presets.forEach { (d, label) ->
                        OutlinedButton(onClick = { days = d }) {
                            Text((if (days == d) "✓ " else "") + label)
                        }
                    }
                }
                OutlinedTextField(
                    manual,
                    { manual = it },
                    label = { Text("أو تاريخ: 16/12/2026") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                )
                Text("الميعاد: " + Fmt.date(LocalDate.now().plusDays(days.toLong())), Modifier.padding(top = 6.dp))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val due = parseDay(manual) ?: LocalDate.now().plusDays(days.toLong())
                val r = repo.addFollowUp(
                    FollowUp(
                        id = newId("fu"),
                        patientId = patient.id,
                        patientName = patient.name,
                        due = due,
                        note = "",
                        everyDays = days
                    )
                )
                onDone("المتابعة: " + receiptLine(r))
                onClose()
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

/** «تعديل الفلوس» على آخر زيارة: السعر والخصم، استبدال بالسجل مش إضافة. */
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
    val visit = repo.visitsOf(patient.id).maxByOrNull { it.at }
    var price by remember { mutableStateOf(visit?.let { Fmt.money(it.priceOverride ?: it.total) } ?: "") }
    var discount by remember { mutableStateOf(visit?.discount?.takeIf { it > 0.0 }?.toString() ?: "") }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("تعديل الفلوس") },
        text = {
            Column {
                if (visit == null) {
                    Text("مفيش زيارة تتعدل — سجّل زيارة الأول.")
                } else {
                    OutlinedTextField(price, { price = it }, label = { Text("السعر بعد الخصم") }, singleLine = true)
                    OutlinedTextField(discount, { discount = it }, label = { Text("الخصم") }, singleLine = true)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (visit == null) {
                    onDone("مفيش زيارة تتعدل")
                } else {
                    val p = numberOf(price)
                    val d = numberOf(discount) ?: 0.0
                    if (p == null || p < 0.0) {
                        onDone("السعر لازم يبقى رقم")
                    } else {
                        val r = repo.setVisitPrice(visit.id, p, d)
                        onDone("الفلوس: " + receiptLine(r))
                        onClose()
                    }
                }
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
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
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("تعديل البيانات") },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text("الاسم") }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text("التليفون") }, singleLine = true)
                OutlinedTextField(address, { address = it }, label = { Text("العنوان") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("ملاحظة") }, singleLine = true)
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
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

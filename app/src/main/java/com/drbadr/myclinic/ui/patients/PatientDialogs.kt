package com.drbadr.myclinic.ui.patients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.visitWriteRefusal
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.rememberWriteAttempt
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
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("زيارة / خدمة") },
        text = {
            Column {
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
                // معرّف الزيارة + حارس: الزيارة بتتحسب على المريض، فدوسة مزدوجة كانت
                // بتسجّل زيارتين وتضاعف اللي عليه.
                if (!attempt.begin()) return@TextButton
                val lines = services.filter { it.id in picked.value }
                    .map { VisitLine(it.id, it.name, it.price) }
                // الحارس المحلي: بيقول أي سبب بالاسم (بنود أكتر من الحد، كمية مش 1،
                // أو سعر مش من القايمة) قبل ما الكتابة تروح للسحابة وتترفض في صمت
                // والطابور يعيد للأبد. صاحب accounts مش داخل في الحارس.
                val draft = Visit(newId("v"), patient.id, Instant.now(), lines, discount = disc, priceOverride = net)
                val refusal = visitWriteRefusal(draft, services, allowed)
                if (lines.isEmpty()) {
                    attempt.end()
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
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

/**
 * طرق الدفع في عمود واحد — كل طريقة في سطر لوحدها بعرض الحوار، زي اختيار الخدمة في
 * «+ زيارة / خدمة». مفيش `maxLines` ولا `softWrap = false`، فمفيش كلمة بتتقص:
 * «إنستاباي» و«فودافون كاش» و«اتصالات كاش» بيطلعوا كاملين.
 *
 * **والعمود بيتزحلق.** تسع طرق × ~48dp = 432dp — أطول من نص الشاشة على أصغر شاشة
 * بنشتغل عليها (384×592dp)، فمن غير سقف الحوار كان بيطلع بره الشاشة و«حفظ» تبقى
 * مش قابلة للوصول. السقف 220dp (حوالي أربع صفوف ونص) والباقي بيتسحب، فالحوار كله
 * بيفضل جوه الشاشة على أي مقاس.
 */
@Composable
private fun PayMethodList(method: PayMethod, onPick: (PayMethod) -> Unit) {
    Column(
        Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState())
    ) {
        PayMethod.entries.forEach { m ->
            OutlinedButton(
                onClick = { onPick(m) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
            ) { Text((if (m == method) "✓ " else "") + m.label) }
        }
    }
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
    // معرّف الدفعة + حارس: الحوار ده كان بيولّد `newId("pay")` جوه الضغطة ومن غير أي
    // حارس — دوسة مزدوجة على «حفظ» كانت بتسجّل دفعتين.
    val attempt = rememberWriteAttempt("pay")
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
                // كل طريقة دفع في سطر لوحدها — كانت أربعة في السطر بـ`weight(1f)`
                // و`softWrap = false`، فـ«إنستاباي» و«فودافون كاش» بيتقطعوا لنص كلمة.
                PayMethodList(method) { method = it }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (!attempt.begin()) return@TextButton
                val v = Fmt.amount(amount)
                if (v == null || v <= 0.0) {
                    attempt.end()
                    onDone("المبلغ لازم يبقى أكبر من صفر")
                } else {
                    val r = repo.addPayment(Payment(attempt.id, patient.id, v, method, Instant.now(), recordedBy))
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
    // نفس القاعدة على الخصم: معرّف واحد للمحاولة، ودوسة تانية مش خصم تاني.
    val attempt = rememberWriteAttempt("disc")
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
                if (!attempt.begin()) return@TextButton
                val v = Fmt.amount(amount)
                if (v == null || v <= 0.0) {
                    attempt.end()
                    onDone("المبلغ لازم يبقى أكبر من صفر")
                } else {
                    val now = Instant.now()
                    val r = repo.addDiscount(
                        Discount(
                            id = attempt.id,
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
    // المتابعة سجل زيه زي أي سجل: معرّف واحد للمحاولة وحارس قبل الكتابة.
    // قبل كده كان `newId("fu")` جوه الضغطة، فدوسة مزدوجة على «حفظ» كانت بتسجّل
    // متابعتين، وكل واحدة بمعرّف مختلف — يعني الطابور كان بيشيل الاتنين كمان،
    // والاتنين يتكتبوا لما النت يرجع.
    val attempt = rememberWriteAttempt("fu")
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
                if (!attempt.begin()) return@TextButton
                val due = parseDay(manual) ?: LocalDate.now().plusDays(days.toLong())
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
                // مفيش كتابة: الباب يتفتح تاني للمحاولة، ومش بنقول «اتسجلت».
                if (r.state == WriteState.FAILED) attempt.end()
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
    var amountText by remember {
        mutableStateOf(if (payment.amount % 1.0 == 0.0) payment.amount.toLong().toString() else payment.amount.toString())
    }
    var method by remember { mutableStateOf(payment.method) }
    var asking by remember { mutableStateOf(false) }
    val newAmount = numberOf(amountText)

    if (!asking) {
        AlertDialog(
            onDismissRequest = onClose,
            title = { Text("تعديل دفعة") },
            text = {
                Column {
                    Text("دفعة " + Fmt.money(payment.amount) + " · " + payment.method.label)
                    OutlinedTextField(amountText, { amountText = it }, label = { Text("المبلغ") }, singleLine = true)
                    // نفس القايمة العمودية: كان صف واحد فيه تسع أزرار من غير أوزان ولا
                    // لف، فالأزرار بتطلع بره عرض الحوار و«بطاقة» و«WE Pay» بيتقصّوا.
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
            dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
        )
        return
    }

    // خطوة التأكيد: بتسمّي القديم والجديد قبل ما تكتب حاجة.
    val moneyLine = "المبلغ: من " + Fmt.money(payment.amount) + " لـ " + Fmt.money(newAmount ?: payment.amount)
    val methodLine = if (method == payment.method) "الطريقة: " + method.label
        else "الطريقة: من " + payment.method.label + " لـ " + method.label
    AlertDialog(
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
    var amountText by remember {
        mutableStateOf(if (discount.amount % 1.0 == 0.0) discount.amount.toLong().toString() else discount.amount.toString())
    }
    var asking by remember { mutableStateOf(false) }
    val newAmount = numberOf(amountText)

    if (!asking) {
        AlertDialog(
            onDismissRequest = onClose,
            title = { Text("تعديل خصم") },
            text = {
                Column {
                    Text("خصم " + Fmt.money(discount.amount))
                    OutlinedTextField(amountText, { amountText = it }, label = { Text("المبلغ") }, singleLine = true)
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
            dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
        )
        return
    }

    AlertDialog(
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

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("مريض جديد") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("الاسم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الموبايل / واتساب") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("العنوان (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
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

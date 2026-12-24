package com.drbadr.myclinic.ui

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.isReady
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * المدفوعات — SPEC 4.6.
 *
 * فوق: تحصيل النهاردة وتحصيل الشهر (مبلغ وعدد). تحت: قايمة المدفوعات: التاريخ، المريض،
 * المبلغ، الطريقة، الملاحظة، ومين سجّلها.
 *
 * الدفعة بتتسجل على حساب المريض من غير خدمة، والمبلغ لازم أكبر من صفر.
 * كل الأرقام من `Money` — الشاشة مابتجمعش مبالغ بنفسها.
 */
@Composable
fun PaymentsScreen(state: AppState) {
    if (!state.identity.can("accounts")) {
        MoneyRefusal(state, "المدفوعات")
        return
    }

    val money = Money(state.repo)
    val today = LocalDate.now()
    var showNew by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }

    val ready = state.repo.isReady()
    val todayTotals = remember(refresh) { money.collectedOn(today) }
    val monthTotals = remember(refresh) { money.collectedThisMonth(today) }
    val rows = remember(refresh) {
        state.repo.patients()
            .flatMap { p -> state.repo.paymentsOf(p.id).map { p to it } }
            .sortedByDescending { (_, pay) -> pay.at }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 12.dp)) {
        if (message != null) {
            PaymentBox {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(message ?: "", style = MaterialTheme.typography.bodyLarge)
                    TextButton(onClick = { message = null }) { Text("تمام") }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showNew = true }, modifier = Modifier.weight(1f)) { Text("+ دفعة") }
            OutlinedButton(onClick = { refresh++ }, modifier = Modifier.weight(1f)) { Text("تحديث") }
        }

        PaymentBox {
            Text("تحصيل النهاردة", style = MaterialTheme.typography.titleMedium)
            Text(
                if (ready) money.text(todayTotals.collected) else "بيتحمّل",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(if (ready) "${todayTotals.payments} دفعة" else "بيتحمّل", style = MaterialTheme.typography.bodyMedium)
        }
        PaymentBox {
            Text("تحصيل الشهر", style = MaterialTheme.typography.titleMedium)
            Text(
                if (ready) money.text(monthTotals.collected) else "بيتحمّل",
                style = MaterialTheme.typography.titleLarge
            )
            Text(if (ready) "${monthTotals.payments} دفعة" else "بيتحمّل", style = MaterialTheme.typography.bodyMedium)
        }

        PaymentBox {
            Text("كل المدفوعات", style = MaterialTheme.typography.titleMedium)
            if (!ready) {
                Text("بيتحمّل", style = MaterialTheme.typography.bodyLarge)
            } else if (rows.isEmpty()) {
                Text("مفيش دفعات مسجلة لسه", style = MaterialTheme.typography.bodyLarge)
            } else {
                rows.forEach { (patient, pay) ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(patient.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(money.text(money.piasters(pay.amount)), style = MaterialTheme.typography.bodyLarge)
                        }
                        Text(
                            Fmt.dateTime(pay.at) + " • " + pay.method.label +
                                " • سجّلها: " + pay.recordedBy.ifBlank { "—" },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (pay.note.isNotBlank()) {
                            Text(pay.note, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }

    if (showNew) {
        PaymentDialog(
            state = state,
            presetPatientId = null,
            onDismiss = { showNew = false },
            onSaved = { msg ->
                showNew = false
                refresh++
                message = msg
            }
        )
    }
}

@Composable
private fun PaymentBox(content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) { Column(Modifier.padding(14.dp)) { content() } }
}

/**
 * حوار «+ دفعة»: المريض (بحث بالاسم أو الرقم)، المبلغ (بيبدأ بالباقي عليه، وفاضي لو مسدد)،
 * التاريخ، الطريقة، ملاحظة. المبلغ لازم أكبر من صفر، ومفيش دفعة من غير مريض (SPEC 4.6).
 */
@Composable
internal fun PaymentDialog(
    state: AppState,
    presetPatientId: String?,
    onDismiss: () -> Unit,
    onSaved: (String) -> Unit
) {
    val money = Money(state.repo)
    var query by remember { mutableStateOf("") }
    var patientId by remember { mutableStateOf(presetPatientId) }
    var amountText by remember { mutableStateOf("") }
    var amountTouched by remember { mutableStateOf(false) }
    var dateText by remember { mutableStateOf(Fmt.date(LocalDate.now())) }
    var method by remember { mutableStateOf(PayMethod.CASH) }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val patient = patientId?.let { state.repo.patient(it) }

    // المبلغ بيبدأ بالباقي عليه، ولو مسدد بيفضل فاضي.
    if (patient != null && !amountTouched && amountText.isBlank()) {
        val rest = money.balance(patient.id)
        if (rest > 0L) amountText = money.plainText(rest)
    }

    if (!state.identity.can("accounts")) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("تسجيل الدفعة") },
            text = { Text("الحساب ده مش مسموح له بتسجيل دفعة. الدكتور يقدر يفعّل «الحسابات» من الإعدادات ← المستخدمين والصلاحيات.") },
            confirmButton = { Button(onClick = onDismiss) { Text("تمام") } }
        )
        return
    }

    val matches = if (query.isBlank()) emptyList() else state.repo.patients()
        .filter { p -> p.name.contains(query.trim()) || digitsOf(p.phone).contains(digitsOf(query)) }
        .take(5)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("دفعة جديدة") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("الدفعة بتتسجل على حساب المريض، مش محتاجة زيارة ولا خدمة.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                if (patient == null) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("ابحث باسم المريض أو رقمه") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    matches.forEach { p ->
                        OutlinedButton(
                            onClick = {
                                patientId = p.id
                                amountTouched = false
                                amountText = ""
                                query = ""
                            },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        ) { Text(p.name + " · " + p.phone + " · " + money.owed(money.balance(p.id)), style = MaterialTheme.typography.bodyMedium) }
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(patient.name, style = MaterialTheme.typography.bodyLarge)
                        Text(money.owed(money.balance(patient.id)), style = MaterialTheme.typography.bodyLarge)
                    }
                    TextButton(onClick = {
                        patientId = null
                        amountText = ""
                        amountTouched = false
                    }) { Text("تغيير المريض") }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; amountTouched = true },
                    label = { Text("المبلغ") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("التاريخ (يوم/شهر/سنة)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text("الطريقة", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PayMethod.entries.forEach { m ->
                        if (m == method) Button(onClick = { method = m }) { Text(m.label, style = MaterialTheme.typography.bodyMedium) }
                        else OutlinedButton(onClick = { method = m }) { Text(m.label, style = MaterialTheme.typography.bodyMedium) }
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ملاحظة") },
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val pid = patientId
                if (pid == null) {
                    error = "اختار المريض"
                    return@Button
                }
                val amount = parseAmount(amountText)
                if (amount <= 0.0) {
                    error = "اكتب المبلغ"
                    return@Button
                }
                val date = parseDate(dateText)
                if (date == null) {
                    error = "التاريخ غلط — اكتبه زي 16/12/2026"
                    return@Button
                }
                val at: Instant = if (date == LocalDate.now()) Instant.now()
                else date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant()
                state.repo.addPayment(
                    Payment(
                        id = "pay" + System.currentTimeMillis(),
                        patientId = pid,
                        amount = amount,
                        method = method,
                        at = at,
                        recordedBy = recorderName(state),
                        note = note.trim()
                    )
                )
                onSaved("الدفعة اتسجلت")
            }) { Text("احفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

private fun digitsOf(value: String): String = value.filter { it.isDigit() }

private fun parseAmount(text: String): Double {
    val cleaned = text.trim()
        .replace("٫", ".")
        .replace(",", "")
        .map { c -> if (c in '٠'..'٩') ('0' + (c - '٠')) else c }
        .joinToString("")
    return cleaned.toDoubleOrNull() ?: 0.0
}

private fun parseDate(text: String): LocalDate? = try {
    LocalDate.parse(text.trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"))
} catch (e: Exception) {
    null
}

private fun recorderName(state: AppState): String = when (val i = state.identity) {
    is IdentityState.Ready -> if (i.role == Role.ADMIN) "د. محمود" else i.email
    else -> "—"
}

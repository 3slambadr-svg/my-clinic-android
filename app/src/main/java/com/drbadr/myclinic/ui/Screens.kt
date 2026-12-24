package com.drbadr.myclinic.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.DriveAuth
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Refusal
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.core.Visit
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
private fun CardBox(content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) { Column(Modifier.padding(14.dp)) { content() } }
}

@Composable
fun HomeScreen(state: AppState) {
    val today = LocalDate.now()
    val bookings = state.repo.bookingsOn(today)
    val followUps = state.repo.followUps()
    val debts = state.repo.patients().sumOf { state.repo.balance(it.id) }
    val income = state.repo.patients()
        .flatMap { state.repo.paymentsOf(it.id) }
        .filter { Fmt.date(it.at) == Fmt.date(today) }
        .sumOf { it.amount }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CardBox {
            Text("طابور النهاردة: ${bookings.size}", style = MaterialTheme.typography.titleMedium)
            bookings.take(3).forEach { Text("• ${it.patientName}", style = MaterialTheme.typography.bodyLarge) }
        }
        CardBox {
            Text("الدخل النهاردة", style = MaterialTheme.typography.titleMedium)
            Text(Fmt.money(income), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
        CardBox {
            Text("المديونيات", style = MaterialTheme.typography.titleMedium)
            Text(Fmt.money(debts), style = MaterialTheme.typography.titleLarge)
        }
        CardBox {
            Text("المتابعات القادمة", style = MaterialTheme.typography.titleMedium)
            followUps.take(5).forEach { f ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(f.patientName, style = MaterialTheme.typography.bodyLarge)
                    Text(Fmt.relativeDay(f.due, today), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        CardBox {
            Text("كل الشاشات", style = MaterialTheme.typography.titleMedium)
            val links = listOf(
                Route.Accounts, Route.Payments, Route.Expenses, Route.Supplies,
                Route.Prescriptions, Route.Reports, Route.Settings,
                Route.Notifications, Route.DiagnosticsScreen
            )
            links.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { r ->
                        OutlinedButton(onClick = { state.open(r) }, modifier = Modifier.weight(1f)) {
                            Text(r.title, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun BookingsScreen(state: AppState) {
    val today = LocalDate.now()
    var list by remember { mutableStateOf(state.repo.bookingsOn(today)) }
    var showNew by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showNew = true }) { Text("حجز جديد") }
            OutlinedButton(onClick = { list = state.repo.bookingsOn(today) }) { Text("تحديث") }
        }
        if (list.isEmpty()) {
            Text("مفيش حجوزات النهاردة", Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
        }
        LazyColumn(Modifier.fillMaxSize()) {
            items(list) { b ->
                CardBox {
                    Text(b.patientName, style = MaterialTheme.typography.titleMedium)
                    Text(Fmt.time(b.at), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { list = list.filterNot { it.id == b.id } }) { Text("حضر") }
                        OutlinedButton(onClick = { list = list.filterNot { it.id == b.id } }) { Text("لم يحضر") }
                        TextButton(onClick = { list = list.filterNot { it.id == b.id } }) { Text("إلغاء") }
                    }
                }
            }
        }
    }

    if (showNew) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text("حجز جديد") },
            text = {
                Column {
                    Text("الحجز = كشف. الخدمات بتتضاف وقت الدفع بعد العلاج.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    // القاعدة: الحجز بيبدأ من مريض موجود، و«مريض جديد» هو البديل —
                    // عشان الحجز مايقعش على مريض غلط بسبب اسم متشابه.
                    Text("اختار مريض موجود", style = MaterialTheme.typography.titleMedium)
                    val matches = state.repo.patients().filter { name.isBlank() || it.name.contains(name) }
                    matches.take(4).forEach { p ->
                        OutlinedButton(
                            onClick = { name = p.name; phone = p.phone },
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                        ) { Text(p.name + " · " + p.phone, style = MaterialTheme.typography.bodyMedium) }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("أو مريض جديد", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم المريض") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("التليفون") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isBlank()) {
                        state.refusal = refuse(Guards.DATA, "لازم تكتب اسم المريض", "اكتب الاسم", state.diag)
                    } else {
                        val existing = state.repo.patients().firstOrNull { it.name == name.trim() }
                        val p = existing ?: state.repo.addPatient(
                            Patient(id = "p" + System.currentTimeMillis(), name = name.trim(), phone = phone.trim())
                        )
                        val b = Booking(
                            id = "b" + System.currentTimeMillis(),
                            patientId = p.id,
                            patientName = p.name,
                            date = today,
                            at = Instant.now()
                        )
                        state.repo.addBooking(b)
                        list = state.repo.bookingsOn(today)
                        showNew = false
                    }
                }) { Text("احفظ") }
            },
            dismissButton = { TextButton(onClick = { showNew = false }) { Text("إلغاء") } }
        )
    }

    state.refusal?.let { r ->
        AlertDialog(
            onDismissRequest = { state.refusal = null },
            title = { Text("محتاج حاجة كمان") },
            text = { Text(r.cause) },
            confirmButton = { Button(onClick = { state.refusal = null }) { Text(r.fixLabel) } }
        )
    }
}

@Composable
fun PatientsScreen(state: AppState) {
    var query by remember { mutableStateOf("") }
    val patients = state.repo.patients().filter { query.isBlank() || it.name.contains(query) }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("ابحث عن مريض بالاسم") },
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        )
        LazyColumn(Modifier.fillMaxSize()) {
            items(patients) { p ->
                CardBox {
                    Row(
                        Modifier.fillMaxWidth().clickable { state.open(Route.PatientFile(p.id)) },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(p.name, style = MaterialTheme.typography.titleMedium)
                            Text(p.phone, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(Fmt.money(state.repo.balance(p.id)), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun PatientScreen(state: AppState, patientId: String) {
    val p = state.repo.patient(patientId)
    if (p == null) {
        Text("المريض مش موجود", Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
        return
    }
    var visits by remember { mutableStateOf(state.repo.visitsOf(patientId)) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CardBox {
            Text("ملف المريض", style = MaterialTheme.typography.titleMedium)
            Text(p.name, style = MaterialTheme.typography.titleLarge)
            Text(p.phone, style = MaterialTheme.typography.bodyLarge)
            Text(p.address, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Text("الرصيد: ${Fmt.money(state.repo.balance(patientId))}", style = MaterialTheme.typography.titleMedium)
        }
        CardBox {
            Text("الزيارات", style = MaterialTheme.typography.titleMedium)
            if (visits.isEmpty()) Text("مفيش زيارات", style = MaterialTheme.typography.bodyMedium)
            visits.forEach { v: Visit ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(Fmt.date(v.at), style = MaterialTheme.typography.bodyLarge)
                    Text(Fmt.money(v.total), style = MaterialTheme.typography.bodyLarge)
                }
                HorizontalDivider()
            }
        }
        CardBox {
            Text("الأفعال", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    state.diag.record("money-edit", "فتح تعديل الفلوس", "اتفتح الحوار")
                }) { Text("تعديل الفلوس") }
                OutlinedButton(onClick = {
                    // ممنوع نكتب دفعة بصفر: الصفحة بتعتبر أي صف في payments فلوس
                    // حقيقية، فالصفر ده كان بيبان في دفاتره كدفعة سجّلها الدكتور.
                    state.diag.record(
                        "settle", "«خلص الحساب» محتاج مسار تسوية حقيقي",
                        "مفيش دفعة اتكتبت — المسار لسه مش موجود"
                    )
                }) { Text("خلص الحساب") }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { state.open(Route.Patients) }) { Text("واتساب") }
                TextButton(onClick = {
                    state.repo.deletePatient(patientId)
                    state.open(Route.Patients)
                }) { Text("مسح ملف المريض") }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun AccountsScreen(state: AppState) {
    val rows = state.repo.patients().map { it to state.repo.balance(it.id) }.filter { it.second > 0 }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CardBox {
            Text("إجمالي المديونيات: ${Fmt.money(rows.sumOf { it.second })}", style = MaterialTheme.typography.titleMedium)
        }
        if (rows.isEmpty()) Text("مفيش مديونيات", Modifier.padding(16.dp))
        rows.forEach { (p, bal) ->
            CardBox {
                Row(Modifier.fillMaxWidth().clickable { state.open(Route.PatientFile(p.id)) }, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(p.name, style = MaterialTheme.typography.bodyLarge)
                    Text(Fmt.money(bal), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
fun PaymentsScreen(state: AppState) {
    val payments = state.repo.patients().flatMap { state.repo.paymentsOf(it.id) }.sortedByDescending { it.at }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CardBox {
            Text("إجمالي المدفوعات: ${Fmt.money(payments.sumOf { it.amount })}", style = MaterialTheme.typography.titleMedium)
        }
        payments.forEach { pay ->
            CardBox {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(state.repo.patient(pay.patientId)?.name ?: "—", style = MaterialTheme.typography.bodyLarge)
                        Text("${pay.method.label} • ${Fmt.dateTime(pay.at)}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(Fmt.money(pay.amount), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
fun ExpensesScreen(state: AppState) {
    val expenses = state.repo.expenses().sortedByDescending { it.at }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CardBox {
            Text("إجمالي المصروفات: ${Fmt.money(expenses.sumOf { it.amount })}", style = MaterialTheme.typography.titleMedium)
        }
        expenses.forEach { e ->
            CardBox {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(e.type, style = MaterialTheme.typography.bodyLarge)
                        Text(Fmt.date(e.at), style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(Fmt.money(e.amount), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
fun SuppliesScreen(state: AppState) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        state.repo.supplies().forEach { s ->
            CardBox {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.name, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        if (s.low) "قرب يخلص (${s.qty})" else "متاح (${s.qty})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (s.low) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun PrescriptionsScreen(state: AppState) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        state.repo.prescriptions().forEach { rx ->
            CardBox {
                Text(rx.patientName, style = MaterialTheme.typography.titleMedium)
                Text(Fmt.date(rx.at), style = MaterialTheme.typography.bodyMedium)
                // في صف RTL أول عنصر بيقعد على اليمين. ورقته: الرقم، اسم الدوا،
                // الجرعة — يعني الاسم على اليمين والجرعة على الشمال. الاسم إنجليزي
                // فاتجاهه LTR جوّه نفسه، وإلا الحروف بتتقلب.
                rx.lines.forEachIndexed { i, line ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${i + 1}.", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                line.drugEn,
                                style = MaterialTheme.typography.bodyLarge,
                                textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                            )
                        }
                        Text(line.doseAr, style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun ReportsScreen(state: AppState) {
    var period by remember { mutableStateOf("النهاردة") }
    val periods = listOf("النهاردة", "أسبوع", "شهر", "فترة مخصصة")
    val income = state.repo.patients().flatMap { state.repo.paymentsOf(it.id) }.sumOf { it.amount }
    val expenses = state.repo.expenses().sumOf { it.amount }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            periods.forEach { p ->
                if (p == period) Button(onClick = { period = p }) { Text(p, style = MaterialTheme.typography.bodyMedium) }
                else OutlinedButton(onClick = { period = p }) { Text(p, style = MaterialTheme.typography.bodyMedium) }
            }
        }
        CardBox {
            Text("الفترة: $period", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("الدخل", style = MaterialTheme.typography.bodyLarge); Text(Fmt.money(income), style = MaterialTheme.typography.bodyLarge)
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("المصروفات", style = MaterialTheme.typography.bodyLarge); Text(Fmt.money(expenses), style = MaterialTheme.typography.bodyLarge)
            }
            HorizontalDivider()
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("الصافي", style = MaterialTheme.typography.titleMedium)
                Text(Fmt.money(maxOf(0.0, income - expenses)), style = MaterialTheme.typography.titleMedium)
            }
        }
        CardBox {
            Text("الدخل بطريقة الدفع", style = MaterialTheme.typography.titleMedium)
            PayMethod.entries.forEach { m ->
                val total = state.repo.patients().flatMap { state.repo.paymentsOf(it.id) }.filter { it.method == m }.sumOf { it.amount }
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(m.label, style = MaterialTheme.typography.bodyLarge); Text(Fmt.money(total), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(state: AppState) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CardBox {
            Text("المظهر", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { state.dark = false }) { Text("فاتح") }
                Button(onClick = { state.dark = true }) { Text("غامق") }
            }
        }
        CardBox {
            Text("الأمان", style = MaterialTheme.typography.titleMedium)
            Text("القفل بالبصمة أو الوش", style = MaterialTheme.typography.bodyMedium)
            Button(onClick = { state.lockNow() }) { Text("اقفل الآن") }
        }
        CardBox {
            Text("المستخدمين والصلاحيات", style = MaterialTheme.typography.titleMedium)
            Text("تفعيل المساعدين وتحديد الشاشات — مربوط بمستند العيادة", style = MaterialTheme.typography.bodyMedium)
        }
        DriveBackupCard(state)
        CardBox {
            Text("قايمة الخدمات والأسعار", style = MaterialTheme.typography.titleMedium)
            state.repo.services().forEach { s ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.name, style = MaterialTheme.typography.bodyLarge); Text(Fmt.money(s.price), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        CardBox {
            TextButton(onClick = { state.open(Route.DiagnosticsScreen) }) { Text("سجل الأخطاء") }
            TextButton(onClick = { state.signOut() }) { Text("خروج") }
        }
    }
}

@Composable
fun NotificationsScreen(state: AppState) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CardBox {
            Text("التنبيهات", style = MaterialTheme.typography.titleMedium)
            Text(
                "التنبيه بيوصل والتطبيق مقفول، ونصه مافيهوش اسم مريض ولا مبلغ — التفاصيل بعد فك القفل.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun DiagnosticsScreen(state: AppState) {
    val entries = state.diag.all()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CardBox {
            Text("سجل الأخطاء", style = MaterialTheme.typography.titleMedium)
            Text("مفيش أي بيانات مريض في السجل — الأسماء والمبالغ بتتشال قبل التسجيل.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(state.diag.export(state.repo.patients().map { it.name }), style = MaterialTheme.typography.bodyMedium)
            if (entries.isEmpty()) Text("مفيش أخطاء مسجلة", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/**
 * النسخ الاحتياطي: الحالة الحقيقية للربط، وزرار ربط صريح.
 * مفيش ادعاء إن فيه نسخة — لو مش متوصل، الشاشة بتقول كده.
 */
@Composable
fun DriveBackupCard(state: AppState) {
    val ctx = LocalContext.current
    val activity = ctx as? FragmentActivity
    var line by remember { mutableStateOf(driveStatusLine(ctx)) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val consent = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        if (activity == null) return@rememberLauncherForActivityResult
        scope.launch {
            line = when (val st = DriveAuth.finish(activity, res.data)) {
                is DriveAuth.Step.Ok -> "درايف متوصل — النسخة بترفع كل 12 ساعة"
                is DriveAuth.Step.Failed -> st.why
                else -> "الربط ماتمّش — درايف لسه مش متوصل"
            }
            busy = false
        }
    }
    CardBox {
        Text("النسخ الاحتياطي", style = MaterialTheme.typography.titleMedium)
        Text(
            "Drive كل 12 ساعة • آخر 15 نسخة • الاسترجاع يعرض آخر 3",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(line, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        if (busy) {
            Text("بيتصل بجوجل…", style = MaterialTheme.typography.bodyMedium)
        } else {
            Button(onClick = {
                if (activity == null) {
                    line = "مش قادر أفتح شاشة الموافقة من هنا"
                } else {
                    busy = true
                    scope.launch {
                        when (val st = DriveAuth.request(activity)) {
                            is DriveAuth.Step.Ok -> { line = "درايف متوصل — النسخة بترفع كل 12 ساعة"; busy = false }
                            is DriveAuth.Step.NeedsConsent -> consent.launch(
                                IntentSenderRequest.Builder(st.intent.intentSender).build()
                            )
                            is DriveAuth.Step.Failed -> { line = st.why; busy = false }
                        }
                    }
                }
            }) {
                Text(if (DriveAuth.connected(ctx)) "إعادة ربط درايف" else "اربط درايف")
            }
        }
    }
}

private fun driveStatusLine(ctx: android.content.Context): String = when {
    DriveAuth.expired(ctx) -> "صلاحية Drive انتهت — اضغط لإعادة الربط"
    DriveAuth.connected(ctx) -> "درايف متوصل"
    else -> "درايف مش متوصل"
}

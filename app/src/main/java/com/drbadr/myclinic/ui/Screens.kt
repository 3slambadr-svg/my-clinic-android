package com.drbadr.myclinic.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.DriveAuth
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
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

/** الكارت بقى كارت التطبيق القديم: نصف قطر 16، حد 1dp، حشو 16، ارتفاع 4. */
@Composable
private fun CardBox(content: @Composable () -> Unit) {
    ClinicCard { content() }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(state: AppState) {
    val today = LocalDate.now()
    val bookings = state.repo.bookingsOn(today)
    val followUps = state.repo.followUps()
    // نفس رقم «إجمالي المديونيات» في الحسابات، من نفس الدالة.
    val debts = Money(state.repo).totalDebt()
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
            Text(Money(state.repo).text(debts), style = MaterialTheme.typography.titleLarge)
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
            // الأزرار بحجم كلامها، والكسر بين الأزرار مش جوه الكلمة: «المصروفات» كانت
            // بتطلع «المصروفا» + «ت» في أول شاشة بيفتحها كل يوم.
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                links.forEach { r ->
                    OutlinedButton(onClick = { state.open(r) }) {
                        Text(r.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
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
    // المرآة مش observable: أي كتابة بتزوّد `state.revision`، والشاشة بتتقرا بيها.
    var list by remember(state.revision) { mutableStateOf(state.repo.bookingsOn(today)) }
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
                        // نفس الحساب اللي شاشة الحسابات بتعرضه: Money.balance، ومريض
                        // مسدد بيقرا «مسدد» مش «٠ ج.م».
                        Text(
                            remember(state.revision) { val m = Money(state.repo); m.owed(m.balance(p.id)) },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PatientScreen(state: AppState, patientId: String) {
    // الشاشة نفسها في ui/patients/PatientScreen.kt — السطر ده بس عشان المسار القديم يفضل شغال.
    com.drbadr.myclinic.ui.patients.PatientFileScreen(state, patientId)
}



@Composable
fun ExpensesScreen(state: AppState) {
    val expenses = state.repo.expenses().sortedByDescending { it.at }
    var adding by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        CardBox {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("إجمالي المصروفات: ${Fmt.money(expenses.sumOf { it.amount })}", style = MaterialTheme.typography.titleMedium)
                Button(onClick = { adding = true }) { Text("+ مصروف") }
            }
        }
        if (adding) AddExpenseDialog(state) { adding = false }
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

/**
 * تسجيل مصروف: التصنيف والمبلغ والملاحظة. التاريخ هو النهاردة، زي زرار «+ مصروف»
 * في الصفحة — والحفظ بيرجع إيصال، فالشاشة بتقول «اتسجل» لما يتكتب فعلاً بس.
 */
@Composable
fun AddExpenseDialog(state: AppState, onClose: () -> Unit) {
    var category by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var line by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("مصروف جديد") },
        text = {
            Column {
                OutlinedTextField(value = category, onValueChange = { category = it },
                    label = { Text("التصنيف (كهربا، إيجار، مستلزمات…)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amount, onValueChange = { amount = it },
                    label = { Text("المبلغ") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it },
                    label = { Text("ملاحظة") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth())
                line?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = amount.trim().toDoubleOrNull()
                when {
                    category.isBlank() -> line = "اكتب التصنيف — المصروف من غير تصنيف مابينفعش"
                    v == null || v <= 0.0 -> line = "المبلغ لازم يبقى رقم أكبر من صفر"
                    else -> {
                        val now = java.time.Instant.now()
                        val r = state.repo.addExpense(
                            com.drbadr.myclinic.core.Expense(
                                "ex-" + now.toEpochMilli(), category.trim(), v, now, note.trim()
                            )
                        )
                        line = if (r.state == com.drbadr.myclinic.core.WriteState.FAILED)
                            "المصروف ماتسجلش — الحفظ مرفوض في النسخة دي"
                        else "المصروف اتسجل"
                        if (r.state != com.drbadr.myclinic.core.WriteState.FAILED) {
                            state.bumpRevision(); onClose()
                        }
                    }
                }
            }) { Text("احفظ") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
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
                rx.lines.forEach { line ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(line.drugEn, style = MaterialTheme.typography.bodyLarge)
                        Text(line.doseAr, style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

/** تاريخ مكتوب «يوم/شهر/سنة» — نفس اللي الدكتور بيكتبه، مش ISO. */
private fun parseDay(text: String): java.time.LocalDate? {
    val m = Regex("^\\s*(\\d{1,2})/(\\d{1,2})/(\\d{4})\\s*$").find(text) ?: return null
    return runCatching {
        java.time.LocalDate.of(m.groupValues[3].toInt(), m.groupValues[2].toInt(), m.groupValues[1].toInt())
    }.getOrNull()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsScreen(state: AppState) {
    var period by remember { mutableStateOf("النهاردة") }
    var fromText by remember { mutableStateOf("") }
    var toText by remember { mutableStateOf("") }
    val periods = listOf("النهاردة", "أسبوع", "شهر", "فترة مخصصة")
    val today = java.time.LocalDate.now()
    // نفس حقول التاريخ اللي الصفحة بتفلتر عليها: `date` في المدفوعات والمصروفات
    // والخصومات. قبل كده الأزرار مكنتش بتعمل حاجة والأرقام كانت من أول يوم في العيادة.
    val range: Pair<java.time.LocalDate, java.time.LocalDate>? = when (period) {
        "النهاردة" -> today to today
        "أسبوع" -> today.minusDays(6) to today
        "شهر" -> today.withDayOfMonth(1) to today
        else -> {
            val f = parseDay(fromText); val t = parseDay(toText)
            if (f != null && t != null && !t.isBefore(f)) f to t else null
        }
    }
    fun inRange(at: java.time.Instant): Boolean {
        val r = range ?: return false
        val d = java.time.LocalDate.ofInstant(at, java.time.ZoneId.systemDefault())
        return !d.isBefore(r.first) && !d.isAfter(r.second)
    }
    val payments = state.repo.patients().flatMap { state.repo.paymentsOf(it.id) }.filter { inRange(it.at) }
    val income = payments.sumOf { it.amount }
    val expenses = state.repo.expenses().filter { inRange(it.at) }.sumOf { it.amount }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // الأزرار بحجم كلامها وبتنزل سطر جديد لما تخلص المساحة — «فترة مخصصة» ماينفعش
        // تتقسم نصين («فترة مخص» + «صة») في الشاشة اللي الدكتور بيفتحها كل يوم.
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            periods.forEach { p ->
                if (p == period) Button(onClick = { period = p }) {
                    Text(p, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                }
                else OutlinedButton(onClick = { period = p }) {
                    Text(p, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                }
            }
        }
        if (period == "فترة مخصصة") CardBox {
            Text("الفترة المخصصة", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = fromText, onValueChange = { fromText = it },
                    label = { Text("من (يوم/شهر/سنة)") }, singleLine = true,
                    modifier = Modifier.weight(1f))
                OutlinedTextField(value = toText, onValueChange = { toText = it },
                    label = { Text("إلى (يوم/شهر/سنة)") }, singleLine = true,
                    modifier = Modifier.weight(1f))
            }
            if (range == null) Text(
                "اكتب التاريخين بصيغة يوم/شهر/سنة — لحد ما تكتبهم الأرقام تحت مش محسوبة على فترة.",
                style = MaterialTheme.typography.bodyMedium
            )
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
                // الصافي مابيتقصّش عند صفر: شهر مصروفه أكتر من دخله لازم يبان بسالب،
                // وإلا الشاشة بتقول «صفر» والحقيقة إنه خسر.
                Text(Fmt.money(income - expenses), style = MaterialTheme.typography.titleMedium)
            }
        }
        CardBox {
            Text("الدخل بطريقة الدفع", style = MaterialTheme.typography.titleMedium)
            PayMethod.entries.forEach { m ->
                val total = payments.filter { it.method == m }.sumOf { it.amount }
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
        if (BuildConfig.READ_ONLY) CardBox {
            Text("نسخة قراءة فقط", style = MaterialTheme.typography.titleMedium)
            Text(
                "التطبيق ده بيقرا بيانات عيادتك ومابيكتبش عليها. أي حفظ أو دفع أو مسح مرفوض، " +
                    "ومفيش أي حاجة بتتبعت للسحابة.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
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

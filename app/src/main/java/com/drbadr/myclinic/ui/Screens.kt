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
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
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
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.can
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
    val followUps = state.repo.followUps().filter { !it.done && !it.cancelled }
    // نفس رقم «إجمالي المديونيات» في الحسابات، من نفس الدالة.
    val debts = Money(state.repo).totalDebt()
    val paymentsToday = state.repo.patients()
        .flatMap { state.repo.paymentsOf(it.id) }
        .filter { Fmt.date(it.at) == Fmt.date(today) }
    val income = paymentsToday.sumOf { it.amount }
    // مديونيات المتابعات: أرصدة المرضى اللي لسه في متابعة — بتظهر هنا بس،
    // لأن المريض اللي في متابعة مش مديون لحد ما متابعته تتشال (قاعدة الصفحة).
    val followUpIds = followUps.map { it.patientId }.toSet()
    val followUpDebt = followUpIds.sumOf { id -> maxOf(0.0, state.repo.balance(id)) }
    val p = LocalPalette.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    // الحجز المفتوح على نافذة المسح — null يعني مفيش نافذة
    var bookingToDelete by remember { mutableStateOf<com.drbadr.myclinic.core.Booking?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // ---- الإشعارات: لو مطفية على الجهاز، الكارت بيقولها ويفتح إعدادات التطبيق
        val notifOn = remember {
            androidx.core.app.NotificationManagerCompat.from(ctx).areNotificationsEnabled()
        }
        if (!notifOn) ClinicCard(color = p.accentWeak, borderColor = p.accentLine) {
            Text("فعّل الإشعارات على الجهاز ده", style = TextStyle(fontSize = TS.h2, fontWeight = FontWeight.Bold, color = p.text))
            Text("من غيرها مش هيوصلك تنبيه بحجز جديد ولا بمتابعة مستحقة.", style = TextStyle(fontSize = TS.secondary, color = p.muted))
            Spacer(Modifier.height(6.dp))
            Button(onClick = {
                runCatching {
                    ctx.startActivity(
                        android.content.Intent(
                            android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS,
                            android.net.Uri.parse("package:" + ctx.packageName)
                        ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }) { Text("اسمح بالإشعارات") }
        }

        // ---- الهيرو: كارت بلون البراند، تحية وتاريخ وزرار «حجز جديد»
        // الهيرو في التطبيق القديم تدرّج ثابت (0F766E → 0B6B63) في الوضعين، مش لون البراند:
        // في الليل PRIMARY بيبقى تركواز فاتح والنص الأبيض عليه مش مقروء.
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp),
            shape = RoundedCornerShape(20.dp),
            color = androidx.compose.ui.graphics.Color.Transparent
        ) {
            Box(
                Modifier.background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(androidx.compose.ui.graphics.Color(0xFF0F766E), androidx.compose.ui.graphics.Color(0xFF0B6B63))
                    )
                )
            ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "أهلاً " + displayName(state),
                    style = TextStyle(fontSize = TS.hero, fontWeight = FontWeight.ExtraBold, color = p.onFill)
                )
                Text(
                    Fmt.date(today.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()),
                    style = TextStyle(fontSize = TS.heroDate, color = androidx.compose.ui.graphics.Color(0xFFD7F4F0))
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = p.onFill,
                    modifier = Modifier.clickable { state.open(Route.Bookings) }
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LineIcon(R.drawable.ic_bookings, 16, p.primaryDark)
                        Text(
                            "حجز جديد",
                            style = TextStyle(fontSize = TS.button, fontWeight = FontWeight.ExtraBold, color = p.primaryDark)
                        )
                    }
                }
            }
            }
        }

        // ---- ٢×٢: أرقام النهاردة بترتيب الصفحة (app.js:1919): حجوزات، مستنيين، محصّل، مديونيات.
        // «محصّل النهاردة» تحت «حجوزات النهاردة» زي التطبيق الأول.
        val waiting = bookings.count { com.drbadr.myclinic.core.BookingStatus.waiting(it.status) }
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
            HomeTile(
                Modifier.weight(1f), "حجوزات النهاردة", bookings.size.toString(),
                hint = if (bookings.isEmpty()) "مفيش حجز لسه" else "${bookings.count { it.status == com.drbadr.myclinic.core.BookingStatus.DONE }} خلصوا",
                tint = null, stroke = p.line, onClick = { state.open(Route.Bookings) }
            )
            HomeTile(
                Modifier.weight(1f), "مستنيين الدكتور", waiting.toString(),
                hint = if (waiting == 0) "مفيش حد مستني" else "$waiting في الانتظار · ${bookings.count { it.status == com.drbadr.myclinic.core.BookingStatus.IN_CHAIR }} في الكرسي",
                tint = if (waiting > 0) p.warnWeak else null,
                stroke = if (waiting > 0) p.warn else p.line,
                onClick = { state.open(Route.Bookings) }
            )
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
            // محصّل النهاردة دايمًا OK_WEAK بإطار OK — حتى لو صفر — زي الصفحة.
            HomeTile(
                Modifier.weight(1f), "محصّل النهاردة", Fmt.money(income),
                hint = if (paymentsToday.isEmpty()) "مفيش تحصيل لسه" else "${paymentsToday.size} دفعة",
                tint = p.okWeak, stroke = p.ok, onClick = { state.open(Route.Payments) }
            )
            HomeTile(
                Modifier.weight(1f), "إجمالي المديونيات", Money(state.repo).text(debts),
                hint = if (debts > 0.0) "${state.repo.patients().count { state.repo.balance(it.id) > 0.0 }} مريض عليهم فلوس" else null,
                tint = if (debts > 0.0) p.dangerWeak else null,
                stroke = if (debts > 0.0) p.danger else p.line,
                onClick = { state.open(Route.Accounts) }
            )
        }

        // ---- كارت الدهبي: مديونيات المتابعات
        if (followUpDebt > 0.0) ClinicCard(color = p.accentWeak, borderColor = p.accentLine) {
            Text("إجمالي مديونيات المتابعات", style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.text))
            Text(Fmt.money(followUpDebt), style = TextStyle(fontSize = TS.bigMoney, fontWeight = FontWeight.ExtraBold, color = p.text))
            Text(
                "${followUpIds.size} مرضى في المتابعة · بتتحسب في المديونيات أول ما تتشال متابعتهم",
                style = TextStyle(fontSize = TS.meta, color = p.muted)
            )
        }

        // ---- اختصارات: الأيقونات التلاتة، وتحتها سطر الصفحة نفسه (app.js:1937).
        ClinicCard {
            Text("اختصارات", style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShortcutTile(Modifier.weight(1f), R.drawable.ic_bookings, "حجز جديد") { state.open(Route.Bookings) }
                ShortcutTile(Modifier.weight(1f), R.drawable.ic_rx, "روشتة") { state.open(Route.Prescriptions) }
                ShortcutTile(Modifier.weight(1f), R.drawable.ic_receipt, "مصروف") { state.open(Route.Expenses) }
            }
            Text(
                "المريض الجديد بيتضاف من «حجز جديد» (اكتب اسمه ورقمه في الخانات) أو من صفحة المرضى.",
                Modifier.padding(top = 10.dp),
                style = TextStyle(fontSize = TS.meta, color = p.muted)
            )
        }

        // ---- طابور النهاردة: تحت الأرقام والاختصارات زي التطبيق الأول (app.js:1941).
        // السطر زي queueItem في الصفحة (app.js:1966-1980): الوقت، الاسم، الحالة، والزرار
        // اللي بيقدّم الحالة اللي بعدها — وصل ← دخل ← خلص. الحالة اللي خلصت بتخرج من الطابور.
        ClinicCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                val inQueue = bookings.count { it.status != com.drbadr.myclinic.core.BookingStatus.DONE }
                Text(
                    "طابور النهاردة" + if (inQueue > 0) " ($inQueue)" else "",
                    style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text)
                )
                TextButton(onClick = { state.open(Route.Bookings) }) { Text("كل الحجوزات", style = TextStyle(fontSize = TS.secondary, color = p.primaryDark)) }
            }
            if (bookings.isEmpty()) {
                Text("مفيش حجوزات النهاردة لسه.", style = TextStyle(fontSize = TS.body, color = p.muted))
                Spacer(Modifier.height(6.dp))
                Button(onClick = { state.open(Route.Bookings) }) { Text("ضيف حجز") }
            } else {
                bookings.filter { it.status != com.drbadr.myclinic.core.BookingStatus.DONE }
                    .sortedBy { it.at }.forEach { b ->
                        val st = b.status
                        // سطر واحد زي الصفحة: الوقت، الاسم، الحالة، الزرار اللي بيقدّم الحالة،
                        // وبعده أيقونتين. عمود الاسم هو اللي بياخد الفاضي — مفيش عرض ثابت،
                        // والسطر ما بيطلعش بره الشاشة.
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                Fmt.time(b.at),
                                style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.primaryDark)
                            )
                            Column(Modifier.weight(1f)) {
                                Text(b.patientName, style = TextStyle(fontSize = TS.body, color = p.text))
                                val sub = buildList {
                                    if (b.isFollowUp) add("متابعة")
                                    if (b.note.isNotBlank()) add(b.note)
                                }.joinToString(" · ")
                                if (sub.isNotBlank()) Text(sub, style = TextStyle(fontSize = TS.meta, color = p.muted))
                            }
                            val warnNow = com.drbadr.myclinic.core.BookingStatus.waiting(st)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (warnNow) p.warnWeak else p.surface2,
                                border = BorderStroke(1.dp, if (warnNow) p.warn else p.line)
                            ) {
                                Text(
                                    com.drbadr.myclinic.core.BookingStatus.label(st),
                                    Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = TextStyle(fontSize = TS.pill, color = p.text)
                                )
                            }
                            val next = when (st) {
                                com.drbadr.myclinic.core.BookingStatus.BOOKED -> "وصل" to com.drbadr.myclinic.core.BookingStatus.ARRIVED
                                com.drbadr.myclinic.core.BookingStatus.ARRIVED -> "دخل" to com.drbadr.myclinic.core.BookingStatus.IN_CHAIR
                                com.drbadr.myclinic.core.BookingStatus.IN_CHAIR -> "خلص" to com.drbadr.myclinic.core.BookingStatus.DONE
                                else -> null
                            }
                            if (next != null) TextButton(
                                onClick = {
                                    state.repo.setBookingStatus(b.id, next.second)
                                    state.bumpRevision()
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) { Text(next.first, style = TextStyle(fontSize = TS.pill, fontWeight = FontWeight.Bold, color = p.primaryDark)) }
                            // واتساب على رقم المريض، برسالة الصفحة نفسها (queueItem، app.js:1978)،
                            // على واتساب بزنس زي كل رسايل المرضى.
                            val phone = state.repo.patient(b.patientId)?.phone ?: ""
                            if (com.drbadr.myclinic.core.Wa.number(phone).isNotEmpty()) TextButton(
                                onClick = {
                                com.drbadr.myclinic.core.Wa.intent(
                                    phone,
                                    "أهلاً " + b.patientName + "، عيادة " + (state.repo.clinicName() ?: "") + " 👋"
                                )?.let { i ->
                                    runCatching { ctx.startActivity(i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }
                                }
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                            ) { Text("واتساب", style = TextStyle(fontSize = TS.pill, color = p.primaryDark)) }
                            // المسح بصلاحية `delete` بس، وبيسأل الأول (queueItem 1979)
                            if (state.identity.can("delete")) TextButton(
                                onClick = { bookingToDelete = b },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                            ) {
                                Text("مسح", style = TextStyle(fontSize = TS.pill, color = p.danger))
                            }
                        }
                    }
                val doneToday = bookings.count { it.status == com.drbadr.myclinic.core.BookingStatus.DONE }
                if (doneToday > 0) Text(
                    "$doneToday خلصوا النهاردة وخرجوا من الطابور — موجودين في «كل الحجوزات» وفي سجل المريض.",
                    style = TextStyle(fontSize = TS.meta, color = p.muted)
                )
            }
        }

        // ---- متابعات قريبة: مجمّعة بالتاريخ زي fuDayGroups في الصفحة (app.js:1862):
        // النهارده الأول، وبعده اللي فات (الأحدث الأول) وعليه «· متأخرة»، وبعده الجاي.
        ClinicCard {
            Text("متابعات قريبة (${followUps.size})", style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text))
            if (followUps.isEmpty()) {
                Text("مفيش متابعات مسجلة.", style = TextStyle(fontSize = TS.body, color = p.muted))
            } else {
                val byDate = followUps.groupBy { it.due }
                val dates = buildList {
                    if (byDate.containsKey(today)) add(today)
                    addAll(byDate.keys.filter { it.isBefore(today) }.sortedDescending())
                    addAll(byDate.keys.filter { it.isAfter(today) }.sorted())
                }
                dates.forEach { d ->
                    val items = byDate[d].orEmpty()
                    val head = when {
                        d == today -> "النهارده"
                        d == today.plusDays(1) -> "بكره"
                        else -> "%02d/%02d".format(d.dayOfMonth, d.monthValue)
                    } + if (d.isBefore(today)) " · متأخرة" else ""
                    Spacer(Modifier.height(8.dp))
                    Text("$head (${items.size})", style = TextStyle(fontSize = TS.meta, fontWeight = FontWeight.Bold, color = p.muted))
                    items.forEach { f ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text(f.patientName, style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text))
                            val bits = buildList {
                                if (f.note.isNotBlank()) add(f.note)
                                val bal = state.repo.balance(f.patientId)
                                if (bal > 0.0) add("عليه " + Money(state.repo).owed(Math.round(bal * 100)))
                                if (f.everyDays > 0) add(everyLabel(f.everyDays))
                                if (f.missedCount > 0) add("غاب ${f.missedCount} مرة")
                                if (f.rollCount > 0) add(
                                    "متحوّل من " + (f.origDate?.let { Fmt.date(it) } ?: "") +
                                        (if (f.rollCount > 1) " · اتأجل ${f.rollCount} مرات" else "")
                                )
                            }
                            if (bits.isNotEmpty()) Text(
                                bits.joinToString(" · "),
                                style = TextStyle(fontSize = TS.meta, color = p.muted)
                            )
                            FlowRow(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // «حضر»: الميعاد الجاي بعد المدة المتكررة. «لم يحضر»: الميعاد ينقل
                                // لبكره. «إلغاء المتابعة»: خلاص. نفس التلات أفعال في الصفحة
                                // (app.js:1726-1729، 5002-5034).
                                TextButton(onClick = {
                                    state.repo.addFollowUp(f.copy(done = true))
                                    if (f.everyDays > 0) {
                                        val nextDue = f.due.plusDays(f.everyDays.toLong())
                                        state.repo.addFollowUp(
                                            com.drbadr.myclinic.core.FollowUp(
                                                id = f.id + "-next-" + nextDue,
                                                patientId = f.patientId,
                                                patientName = f.patientName,
                                                due = nextDue,
                                                note = f.note,
                                                everyDays = f.everyDays
                                            )
                                        )
                                    }
                                    state.bumpRevision()
                                }) { Text("حضر", style = TextStyle(fontSize = TS.pill)) }
                                TextButton(onClick = {
                                    // «لم يحضر»: الميعاد ينقل لبكره، وعدّاد الغياب بيزيد — نفس
                                    // fuMissed في الصفحة (app.js:5046-5056).
                                    state.repo.addFollowUp(
                                        f.copy(due = today.plusDays(1), missedCount = f.missedCount + 1)
                                    )
                                    state.bumpRevision()
                                }) { Text("لم يحضر", style = TextStyle(fontSize = TS.pill)) }
                                TextButton(onClick = {
                                    state.repo.addFollowUp(f.copy(cancelled = true))
                                    state.bumpRevision()
                                }) { Text("إلغاء المتابعة", style = TextStyle(fontSize = TS.pill)) }
                                TextButton(onClick = { state.open(Route.PatientFile(f.patientId)) }) {
                                    Text("فتح", style = TextStyle(fontSize = TS.pill))
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- مديونيات متأخرة
        val debtors = state.repo.patients().map { it to state.repo.balance(it.id) }.filter { it.second > 0.0 }
            .sortedByDescending { it.second }
        if (debtors.isNotEmpty()) ClinicCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مديونيات متأخرة", style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text))
                TextButton(onClick = { state.open(Route.Accounts) }) { Text("عرض الكل", style = TextStyle(fontSize = TS.secondary, color = p.primaryDark)) }
            }
            debtors.take(4).forEach { (pat, bal) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(pat.name, style = TextStyle(fontSize = TS.body, color = p.text))
                    Text(
                        Money(state.repo).owed(Math.round(bal * 100)),
                        style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.danger)
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    // ---- مسح حجز: الكلام اللي في الصفحة قبل المسح بالحرف (deleteBookingModal، app.js:3692-3707).
    // المسح مابيتمش غير بعد ما يقول إيه اللي هيمشي وإيه اللي هيفضل — زيارة اتسجلت من الحجز
    // بتفضل لأنها حساب، ودفعاتها مابتتلمسش.
    val doomed = bookingToDelete
    if (doomed != null) {
        val pointing = state.repo.followUps().filter { it.bookingId == doomed.id }
        val fromFollowUp = pointing.firstOrNull()
        val visitsFromIt = state.repo.visitsOf(doomed.patientId).filter { it.bookingId == doomed.id }
        val paysOnThem = state.repo.paymentsOf(doomed.patientId).count { pay -> visitsFromIt.any { it.id == pay.visitId } }
        AlertDialog(
            onDismissRequest = { bookingToDelete = null },
            title = { Text("حذف الحجز") },
            text = {
                Column {
                    Text(
                        doomed.patientName + " — " + Fmt.date(doomed.date) + " · " + Fmt.time(doomed.at),
                        style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text)
                    )
                    Spacer(Modifier.height(8.dp))
                    if (fromFollowUp != null) {
                        Text(
                            "الصف ده جاي من متابعة" +
                                (if (fromFollowUp.note.isNotBlank()) " (" + fromFollowUp.note + ")" else "") +
                                " — لو مسحته: الحجز يتمسح من الطابور والعدّادات، والمتابعة ترجع لقايمة المتابعات مستحقة زي ما كانت.",
                            style = TextStyle(fontSize = TS.meta, color = p.muted)
                        )
                    } else {
                        Text(
                            "هيتمسح خالص: هيخرج من طابور النهاردة، ومن العدّادات، ومن التقارير.",
                            style = TextStyle(fontSize = TS.meta, color = p.muted)
                        )
                        if (pointing.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "ومعاه " + (if (pointing.size == 1) "متابعة واحدة" else "${pointing.size} متابعات") + " اتعملوا من الحجز ده.",
                                style = TextStyle(fontSize = TS.meta, color = p.muted)
                            )
                        }
                    }
                    if (visitsFromIt.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "الزيارة اللي اتسجلت منه بتفضل في سجل المريض — هي حساب، مش ميعاد." +
                                (if (paysOnThem > 0) " وفيه $paysOnThem دفعة متسجلة عليها، مش هتتمسح." else ""),
                            style = TextStyle(fontSize = TS.meta, color = p.muted)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("المريض ودفعاته ما بيتلمسوش.", style = TextStyle(fontSize = TS.meta, color = p.muted))
                }
            },
            confirmButton = {
                Button(onClick = {
                    state.repo.deleteBooking(doomed.id)
                    bookingToDelete = null
                    state.bumpRevision()
                }) { Text("امسح الحجز") }
            },
            dismissButton = {
                TextButton(onClick = { bookingToDelete = null }) { Text("رجوع") }
            }
        )
    }
}

/** «كل يوم / كل يومين / كل أسبوع / كل 15 يوم / كل شهر» — نفس fuEveryLabel في الصفحة (app.js:1671). */
private fun everyLabel(n: Int): String = when (n) {
    1 -> "كل يوم"
    2 -> "كل يومين"
    7 -> "كل أسبوع"
    15 -> "كل 15 يوم"
    30 -> "كل شهر"
    else -> "كل $n أيام"
}

/** مربع رقم في الصفحة الرئيسية: عنوان صغير، رقم كبير، وشرح اختياري. */
@Composable
private fun HomeTile(
    modifier: Modifier, label: String, value: String,
    hint: String?, tint: androidx.compose.ui.graphics.Color?,
    stroke: androidx.compose.ui.graphics.Color, onClick: () -> Unit
) {
    val p = LocalPalette.current
    Surface(
        modifier = modifier.padding(4.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = tint ?: p.surface,
        border = BorderStroke(1.dp, stroke)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = TextStyle(fontSize = TS.statLabel, color = p.muted))
            Text(value, style = TextStyle(fontSize = TS.statValue, fontWeight = FontWeight.ExtraBold, color = p.text))
            if (hint != null) Text(hint, style = TextStyle(fontSize = TS.statLabel, color = p.muted))
        }
    }
}

/** مربع اختصار: أيقونة فوق واسم تحتها. */
@Composable
private fun ShortcutTile(modifier: Modifier, icon: Int, label: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = p.surface,
        border = BorderStroke(1.dp, p.line)
    ) {
        Column(
            Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LineIcon(icon, 20, p.primaryDark)
            Text(label, style = TextStyle(fontSize = TS.secondary, color = p.text))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingsScreen(state: AppState) {
    val today = LocalDate.now()
    var day by remember { mutableStateOf(today) }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var q by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }
    // المرآة مش observable: أي كتابة بتزوّد `state.revision`، والشاشة بتتقرا بيها.
    var list by remember(state.revision, day) { mutableStateOf(state.repo.bookingsOn(day)) }
    val p = LocalPalette.current

    // البحث بيدوّر في كل الأيام زي الصفحة، مش في اليوم المعروض بس.
    val searched = if (q.isBlank()) emptyList() else state.repo.bookings().filter { b ->
        b.patientName.contains(q.trim(), true) ||
            (state.repo.patient(b.patientId)?.phone ?: "").contains(q.trim())
    }.sortedByDescending { it.at }

    val counts = mapOf(
        BookingStatus.BOOKED to list.count { it.status == BookingStatus.BOOKED },
        "waiting" to list.count { BookingStatus.waiting(it.status) },
        BookingStatus.DONE to list.count { it.status == BookingStatus.DONE },
        BookingStatus.NO_SHOW to list.count { it.status == BookingStatus.CANCELLED && it.cancelKind == BookingStatus.NO_SHOW },
        BookingStatus.CANCELLED to list.count { it.status == BookingStatus.CANCELLED && it.cancelKind != BookingStatus.NO_SHOW }
    )
    val shown = when (statusFilter) {
        null -> list
        "waiting" -> list.filter { BookingStatus.waiting(it.status) }
        BookingStatus.NO_SHOW -> list.filter { it.status == BookingStatus.CANCELLED && it.cancelKind == BookingStatus.NO_SHOW }
        BookingStatus.CANCELLED -> list.filter { it.status == BookingStatus.CANCELLED && it.cancelKind != BookingStatus.NO_SHOW }
        else -> list.filter { it.status == statusFilter }
    }.sortedBy { it.at }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showNew = true }) { Text("+ حجز جديد") }
            OutlinedButton(onClick = { list = state.repo.bookingsOn(day) }) { Text("تحديث") }
        }
        // شريط اليوم: مفيش عرض ثابت لحاجة — كل زرار بحجم كلامه.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TextButton(onClick = { day = day.minusDays(1) }) { Text("‹ اليوم السابق", maxLines = 1, softWrap = false, style = TextStyle(fontSize = TS.secondary)) }
            Text(
                Fmt.date(day.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()),
                style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text),
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { day = day.plusDays(1) }) { Text("اليوم التالي ›", maxLines = 1, softWrap = false, style = TextStyle(fontSize = TS.secondary)) }
        }
        if (day != today) Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            OutlinedButton(onClick = { day = today }) { Text("النهاردة") }
        }
        OutlinedTextField(
            value = q, onValueChange = { q = it },
            label = { Text("بحث بالاسم أو رقم الموبايل") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
        )
        // العدّادات الخمسة — كل واحد بحجم كلامه وبيلف سطر لو المساحة ضاقت.
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val chips = listOf(
                null to "الكل (${list.size})",
                BookingStatus.BOOKED to "محجوز (${counts[BookingStatus.BOOKED]})",
                "waiting" to "في الانتظار (${counts["waiting"]})",
                BookingStatus.DONE to "خلص (${counts[BookingStatus.DONE]})",
                BookingStatus.NO_SHOW to "لم يحضر (${counts[BookingStatus.NO_SHOW]})",
                BookingStatus.CANCELLED to "ملغي (${counts[BookingStatus.CANCELLED]})"
            )
            chips.forEach { (key, label) ->
                val on = statusFilter == key
                if (on) Button(onClick = { statusFilter = key }) {
                    Text(label, maxLines = 1, softWrap = false, style = TextStyle(fontSize = TS.pill))
                } else OutlinedButton(onClick = { statusFilter = key }) {
                    Text(label, maxLines = 1, softWrap = false, style = TextStyle(fontSize = TS.pill))
                }
            }
        }

        if (q.isNotBlank()) {
            Text("نتايج البحث في كل الأيام (${searched.size})", Modifier.padding(horizontal = 14.dp, vertical = 6.dp), style = TextStyle(fontSize = TS.meta, color = p.muted))
            searched.take(20).forEach { b -> BookingRow(state, b, onChanged = { list = state.repo.bookingsOn(day) }) }
        } else if (shown.isEmpty()) {
            Text("مفيش حجوزات في اليوم ده.", Modifier.padding(16.dp), style = TextStyle(fontSize = TS.body, color = p.muted))
        } else {
            shown.forEach { b -> BookingRow(state, b, onChanged = { list = state.repo.bookingsOn(day) }) }
        }
        Spacer(Modifier.height(12.dp))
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

/**
 * صف حجز: الوقت وحالته، الاسم، اللي عليه، والأفعال اللي حالته بتسمح بيها.
 * كل حاجة بحجم كلامها — مفيش عرض ثابت، لأن آخر تلات مشاكل على شاشاته كانت
 * عنصر بعرض ثابت اتزق بره الشاشة.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingRow(state: AppState, b: com.drbadr.myclinic.core.Booking, onChanged: () -> Unit) {
    val p = LocalPalette.current
    val bal = state.repo.balance(b.patientId)
    fun move(status: String, kind: String = "") {
        state.repo.setBookingStatus(b.id, status, kind)
        state.bumpRevision()
        onChanged()
    }
    ClinicCard {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(Fmt.time(b.at), style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.primaryDark))
                Text(
                    com.drbadr.myclinic.core.BookingStatus.label(b.status),
                    style = TextStyle(
                        fontSize = TS.meta,
                        color = when {
                            com.drbadr.myclinic.core.BookingStatus.waiting(b.status) -> p.warn
                            b.status == com.drbadr.myclinic.core.BookingStatus.DONE -> p.ok
                            b.status == com.drbadr.myclinic.core.BookingStatus.CANCELLED -> p.danger
                            else -> p.muted
                        }
                    )
                )
            }
            Text(b.patientName, style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text), modifier = Modifier.weight(1f))
            if (bal > 0.0) Text(
                Money(state.repo).owed(Math.round(bal * 100)),
                style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.danger)
            )
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            when (b.status) {
                com.drbadr.myclinic.core.BookingStatus.BOOKED -> {
                    Button(onClick = { move(com.drbadr.myclinic.core.BookingStatus.ARRIVED) }) { Text("وصل") }
                    OutlinedButton(onClick = { move(com.drbadr.myclinic.core.BookingStatus.CANCELLED, com.drbadr.myclinic.core.BookingStatus.NO_SHOW) }) { Text("لم يحضر") }
                    TextButton(onClick = { move(com.drbadr.myclinic.core.BookingStatus.CANCELLED) }) { Text("إلغاء") }
                }
                com.drbadr.myclinic.core.BookingStatus.ARRIVED -> {
                    Button(onClick = { move(com.drbadr.myclinic.core.BookingStatus.IN_CHAIR) }) { Text("دخل الكرسي") }
                    OutlinedButton(onClick = { move(com.drbadr.myclinic.core.BookingStatus.CANCELLED, com.drbadr.myclinic.core.BookingStatus.NO_SHOW) }) { Text("لم يحضر") }
                    TextButton(onClick = { move(com.drbadr.myclinic.core.BookingStatus.CANCELLED) }) { Text("إلغاء") }
                }
                com.drbadr.myclinic.core.BookingStatus.IN_CHAIR -> {
                    Button(onClick = { move(com.drbadr.myclinic.core.BookingStatus.DONE) }) { Text("خلص وحساب") }
                }
                com.drbadr.myclinic.core.BookingStatus.DONE -> Text(
                    "خلص", style = TextStyle(fontSize = TS.meta, color = p.ok)
                )
                else -> Text("ملغي", style = TextStyle(fontSize = TS.meta, color = p.danger))
            }
            TextButton(onClick = { state.open(Route.PatientFile(b.patientId)) }) { Text("فتح ملف") }
        }
    }
}

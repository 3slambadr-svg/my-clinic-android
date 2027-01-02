package com.drbadr.myclinic.ui.themed

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.MethodTotals
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.MonthMovement
import com.drbadr.myclinic.core.PayBucket
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.PeriodMovements
import com.drbadr.myclinic.core.PeriodPatientRow
import com.drbadr.myclinic.core.PeriodPatientTable
import com.drbadr.myclinic.core.PeriodPatients
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.loadError
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.MoneyRefusal
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.rememberToday
import com.drbadr.myclinic.ui.reports.DailyChart
import com.drbadr.myclinic.ui.reports.MonthChart
import com.drbadr.myclinic.ui.reports.MonthPickDialog
import com.drbadr.myclinic.ui.reports.daysWord
import com.drbadr.myclinic.ui.reports.monthLabel
import com.drbadr.myclinic.ui.reports.patientsWord
import com.drbadr.myclinic.ui.reports.visitsWord
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.iconFor
import com.drbadr.myclinic.ui.skins.skinClickable
import com.drbadr.myclinic.ui.screenBottomInset
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * شاشة «التقارير» بالشكل الجديد — مكوّنات نموذج الثيمات بمقاساته.
 *
 * **الوظيفة زي ما هي بالحرف**: نفس صلاحيات الشاشة القديمة، نفس الفلاتر (النهاردة/أسبوع/
 * شهر/فترة مخصصة)، منتقي الشهر، نفس الأرقام من [Money]، نفس الجداول والشارتات ونفس
 * أزرار «تحديث» و«شوف كل N دفعة». اللي اتغيّر هو الرسم بس.
 *
 * **الأرقام من المواصفة/النموذج**: حشو الكارت 13، رأس الكارت 13.5/700 ومسافة 9 تحته،
 * خلية الإحصائية 11/12 وعنوانها 10.5 ورقمها 19/700، الشيبس 4/8 و10/700، الزر 10/14
 * و12.5/700، الشبح أكسنت 12% بحد 30%، الصفوف فاصلها 1px. الألوان كلها من [Skin]/[Palette]
 * — مفيش لون ثابت في الملف (بوابة S21).
 *
 * **كل الشكل من عقد السكين** (`ui/skins/Skin.kt`): الحواف `SkinShapes.card`/`chip`/
 * `button` (الزر بقى `button` — اتضافت في العقد، ومفيش جدول أرقام هنا)، الحشو
 * `cardPadding`، الحد `borderWidth` + `hairline`، الظل `Skin.cardShadow`، خط الإضاءة
 * `SkinGlass.cardTopLine` — كلها جوّه `ClinicCard`. نطاقات التاريخ مقروءة زي ما هي
 * (القراية بس، مفيش منطق كتابة ولا حساب في الشاشة).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemedReportsScreen(state: AppState, skin: Skin = LocalSkin.current) {
    // التقارير: «reports» بتفتح الشاشة، و«الحسابات» بتفتح أرقامها — نفس بوابتين
    // الشاشة القديمة بالحرف (SPEC 3.2 و5.8).
    if (!state.identity.can("reports")) {
        MoneyRefusal(state, "التقارير")
        return
    }
    if (!state.identity.can("accounts")) {
        Column(
            Modifier.fillMaxSize()
                .verticalScroll(rememberKeptScroll("themedreports:0"))
                .screenBottomInset()
        ) {
            ClinicCard {
                Text(
                    "أرقام التقارير محتاجة صلاحية الحسابات",
                    style = TextStyle(fontSize = fs(13.5f), fontWeight = FontWeight.Bold, color = LocalPalette.current.text)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات.",
                    style = TextStyle(fontSize = fs(12f), color = LocalPalette.current.muted)
                )
            }
        }
        return
    }

    val p = LocalPalette.current
    var period by remember { mutableStateOf("النهاردة") }
    var fromText by remember { mutableStateOf("") }
    var toText by remember { mutableStateOf("") }
    val periods = listOf("النهاردة", "أسبوع", "شهر", "فترة مخصصة")
    val today = rememberToday()
    val customFrom = parseDayText(fromText)
    val customTo = parseDayText(toText)
    val customProblem: String? = when {
        customFrom != null && customTo != null && customTo.isBefore(customFrom) ->
            "تاريخ «إلى» قبل تاريخ «من» — اعكس التاريخين عشان الفترة تتحسب."
        customFrom == null || customTo == null ->
            "اكتب التاريخين بصيغة يوم/شهر/سنة — لحد ما تكتبهم الأرقام تحت مش محسوبة على فترة."
        else -> null
    }
    var monthEnd by remember { mutableStateOf(YearMonth.now()) }
    var monthPick by remember { mutableStateOf(false) }
    val range: Pair<LocalDate, LocalDate>? = when (period) {
        "النهاردة" -> today to today
        "أسبوع" -> today.minusDays(6) to today
        "شهر" -> monthEnd.atDay(1) to monthEnd.atEndOfMonth()
        else -> if (customFrom != null && customTo != null && !customTo.isBefore(customFrom)) {
            customFrom to customTo
        } else null
    }
    val periodLabel = when (period) {
        "أسبوع" -> "آخر 7 أيام"
        "شهر" -> monthLabel(monthEnd)
        else -> period
    }
    fun inRange(at: java.time.Instant): Boolean {
        val r = range ?: return false
        val d = at.atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        return !d.isBefore(r.first) && !d.isAfter(r.second)
    }
    val money = Money(state.repo)
    val ready = state.repo.isReady()
    val couldNotRead = state.repo.couldNotRead()
    val loadFailed = state.repo.loadError()
    val dataOk = ready && !couldNotRead && loadFailed == null
    val revision = state.revision
    var refreshTick by remember { mutableStateOf(0) }
    var paymentsExpanded by remember(period, range) { mutableStateOf(false) }

    val totals = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.periodTotals(range.first, range.second) else null
    }
    val payments = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (!dataOk || range == null) emptyList()
        else state.repo.patients().flatMap { state.repo.paymentsOf(it.id) }.filter { inRange(it.at) }
    }
    val movements = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.periodMovements(range.first, range.second) else null
    }
    val patientsIn = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.periodPatients(range.first, range.second) else null
    }
    val daily = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.dailySeries(range.first, range.second) else null
    }
    val months = remember(state.repo, revision, refreshTick, dataOk, monthEnd) {
        if (dataOk) money.monthSeries(today = monthEnd.atDay(1)) else emptyList()
    }
    // **الشهور القديمة بتتقرا لما الشاشة تفتح** (٢/١، من لقطة الدكتور): الرسم كان
    // بيطلع فاضي تمامًا — ولا عمود واحد — لأن الفتح العادي بيقرا الشهر الحالي بس،
    // فكل شهر قديم بيتعلّم «مش محمّل» والرسم بيرفض يرسمه. النتيجة: الجدول تحته
    // بيقول ٦١٨٥٠ والرسمة فاضية. هنا بنطلب المدى مرة واحدة، والرد بيزوّد الـrevision
    // فالشهور تتحمّل والرسم يتعيد لوحده.
    val monthsNeedData = months.any { !it.loaded }
    LaunchedEffect(monthsNeedData, monthEnd) {
        if (monthsNeedData && dataOk) {
            val oldest = months.minOfOrNull { it.month }
            if (oldest != null) {
                (state.repo as? FirestoreRepo)
                    ?.ensureRange(oldest.atDay(1), monthEnd.atEndOfMonth()) { state.bumpRevision() }
            }
        }
    }
    val patientTable = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.periodPatientTable(range.first, range.second) else null
    }
    val payers = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.payers(range.first, range.second) else emptyList()
    }
    val methods = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.methodTotals(range.first, range.second) else null
    }
    val registered = remember(state.repo, revision, dataOk) {
        if (dataOk) state.repo.patients().size else 0
    }
    val periodExpenses = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) state.repo.expenses().filter { inRange(it.at) } else emptyList()
    }

    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberKeptScroll("screens:5"))
            .screenBottomInset()
    ) {
        // ---- الفلاتر: شيبس النموذج، بتلفّ سطر جديد بدل ما تتقصّ ----
        PeriodFilterRow(
            periods = periods,
            period = period,
            onPick = { period = it },
            monthEnd = monthEnd,
            onPrev = { monthEnd = monthEnd.minusMonths(1) },
            onNext = { if (monthEnd < YearMonth.now()) monthEnd = monthEnd.plusMonths(1) },
            onOpenMonth = { monthPick = true }
        )
        if (period == "فترة مخصصة") {
            ClinicCard {
                Text(
                    "الفترة المخصصة",
                    style = TextStyle(fontSize = fs(13.5f), fontWeight = FontWeight.Bold, color = p.text)
                )
                Spacer(Modifier.height(9.dp))
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "النهاردة" to (today to today),
                        "إمبارح" to (today.minusDays(1) to today.minusDays(1)),
                        "آخر 7 أيام" to (today.minusDays(6) to today),
                        "آخر 30 يوم" to (today.minusDays(29) to today)
                    ).forEach { (label, r) ->
                        ThemedChip(
                            text = label,
                            selected = customFrom == r.first && customTo == r.second,
                            onClick = { fromText = Fmt.date(r.first); toText = Fmt.date(r.second) }
                        )
                    }
                }
                Spacer(Modifier.height(9.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fromText,
                        onValueChange = { fromText = it },
                        label = { Text("من (يوم/شهر/سنة)", style = TextStyle(fontSize = fs(10.5f))) },
                        singleLine = true,
                        shape = RoundedCornerShape(skin.shapes.button),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = toText,
                        onValueChange = { toText = it },
                        label = { Text("إلى (يوم/شهر/سنة)", style = TextStyle(fontSize = fs(10.5f))) },
                        singleLine = true,
                        shape = RoundedCornerShape(skin.shapes.button),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (customFrom != null && customTo != null && !customTo.isBefore(customFrom)) {
                    val days = (ChronoUnit.DAYS.between(customFrom, customTo) + 1).toInt()
                    Spacer(Modifier.height(9.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "من " + Fmt.date(customFrom) + " لـ " + Fmt.date(customTo),
                            style = TextStyle(fontSize = fs(12f), color = p.text)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            daysWord(days),
                            style = TextStyle(
                                fontSize = fs(10.5f),
                                fontWeight = FontWeight.Bold,
                                color = readable(blend(p.accent, p.surface, 0.14f), p.accent, p.text)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(skin.shapes.chip))
                                .background(blend(p.accent, p.surface, 0.14f))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
                if (customProblem != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(customProblem, style = TextStyle(fontSize = fs(11f), color = p.muted))
                }
            }
        } else if (range != null) {
            PeriodLine(label = periodLabel, from = range.first, to = range.second)
        }

        // ---- الحالات: بيقرا / مش محمّل / فترة مش محددة / مفيش بيانات ----
        when {
            !ready && loadFailed == null -> ClinicCard {
                Text("بيتحمّل…", style = TextStyle(fontSize = fs(12.5f), color = p.muted))
            }
            !dataOk -> ClinicCard {
                Text("المصروفات مش محمّلة، دوس تحديث", style = TextStyle(fontSize = fs(12.5f), color = p.text))
                Spacer(Modifier.height(9.dp))
                ThemedGhostButton(text = "تحديث", onClick = {
                    (state.repo as? FirestoreRepo)?.loadAll { _, _ -> state.bumpRevision() }
                    refreshTick++
                })
            }
            range == null || totals == null -> ClinicCard {
                Text(
                    "الفترة مش محددة — الأرقام مش محسوبة.",
                    style = TextStyle(fontSize = fs(12.5f), color = p.muted)
                )
            }
            movements != null && movements.total == 0 -> ClinicCard {
                Text("مفيش بيانات في الفترة دي", style = TextStyle(fontSize = fs(12.5f), color = p.muted))
            }
            else -> {
                val t = totals
                val r = range
                val n = patientsIn ?: PeriodPatients(0, 0)
                val m = movements ?: PeriodMovements(0, 0, 0, 0)

                // عدّاد المرضى: الأسبوع والشهر بس — زي الشاشة القديمة بالحرف.
                if (period == "أسبوع") {
                    PatientsCounter(count = n.patients, visits = n.visits, where = "في آخر 7 أيام")
                }
                if (period == "شهر") {
                    PatientsCounter(
                        count = n.patients,
                        visits = n.visits,
                        where = "في " + monthLabel(YearMonth.now()),
                        extra = "من " + Fmt.date(r.first) + " لـ " + Fmt.date(r.second)
                    )
                }

                // مرضى النهاردة واللي دفعوا النهاردة — كروت صفوف.
                if (period == "النهاردة") {
                    ClinicCard {
                        CardHead(
                            title = "مرضى النهاردة (" + (patientTable?.rows?.size ?: 0) + ")",
                            trailing = null
                        )
                        if (patientTable == null || patientTable.rows.isEmpty()) {
                            EmptyLine("محدش دخل النهاردة لسه.")
                        } else {
                            patientTable.rows.forEachIndexed { i, row ->
                                PatientRow(row = row, onClick = { state.open(Route.PatientFile(row.patientId)) })
                                if (i != patientTable.rows.lastIndex) RowDivider()
                            }
                        }
                    }
                    ClinicCard {
                        CardHead(
                            title = "اللي دفعوا النهاردة (" + payers.size + ")",
                            trailing = Money.textOf(t.collected),
                            trailingColor = p.ok
                        )
                        if (payers.isEmpty()) {
                            EmptyLine("مفيش مدفوعات النهاردة.")
                        } else {
                            payers.forEachIndexed { i, row ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .skinClickable { state.open(Route.PatientFile(row.patientId)) }
                                        .padding(vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            row.name,
                                            style = TextStyle(fontSize = fs(12.5f), fontWeight = FontWeight.Bold, color = p.text),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (row.count > 1) Text(
                                            Ar.payments(row.count),
                                            style = TextStyle(fontSize = fs(10.5f), color = p.muted)
                                        )
                                    }
                                    Text(
                                        Money.textOf(row.amount),
                                        style = TextStyle(fontSize = fs(12.5f), color = p.text, textDirection = TextDirection.Ltr)
                                    )
                                }
                                if (i != payers.lastIndex) RowDivider()
                            }
                        }
                    }
                }

                // ملخص الفترة: شبكة 2×2 زي `.stats` في النموذج.
                ThemedSectionTitle("ملخص الفترة")
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemedStatCell(
                        label = "مريض مختلف",
                        value = n.patients.toString(),
                        note = visitsWord(n.visits),
                        tone = StatTone.PLAIN,
                        modifier = Modifier.weight(1f)
                    )
                    ThemedStatCell(
                        label = "قيمة الخدمات",
                        value = money.text(t.charged),
                        note = "إجمالي الأسعار",
                        tone = StatTone.PLAIN,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemedStatCell(
                        label = "المحصّل",
                        value = money.text(t.collected),
                        note = Ar.payments(t.payments),
                        tone = StatTone.GOOD,
                        modifier = Modifier.weight(1f)
                    )
                    ThemedStatCell(
                        label = "المصروفات",
                        value = money.text(t.expenses),
                        note = Ar.count(m.expenses, "مفيش مصروفات", "مصروف واحد", "مصروفين", "مصروفات", "مصروف"),
                        tone = StatTone.BAD,
                        modifier = Modifier.weight(1f)
                    )
                }

                // صافي الكاش: كارت `.money-card` — أيقونة المحفظة ورقم كبير بالكلام.
                ClinicCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(skin.shapes.button + 2.dp))
                                .background(p.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(iconFor(R.drawable.ic_wallet, skin.icons.set)),
                                contentDescription = null,
                                tint = p.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("صافي الكاش", style = TextStyle(fontSize = fs(10.5f), color = p.muted))
                            Text(
                                Money.netText(t.netCash),
                                style = TextStyle(
                                    fontSize = fs(21f),
                                    fontWeight = FontWeight.Bold,
                                    color = if (t.netCash >= 0L) readable(p.surface, p.ok, p.text) else readable(p.surface, p.danger, p.text)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(
                        "المحصّل ناقص المصروفات",
                        style = TextStyle(fontSize = fs(10f), color = p.muted)
                    )
                }

                // الدخل بطريقة الدفع (في كل الفترات ما عدا المخصص) — زي القديم.
                if (period != "فترة مخصصة" && methods != null) {
                    ClinicCard {
                        CardHead(title = "الدخل بطريقة الدفع", trailing = null)
                        MethodRows(methods)
                    }
                }

                if (period == "فترة مخصصة") {
                    ClinicCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ThemedStatCell(
                                label = patientsWord(n.patients) + " " + (if (n.patients == 1) "دخل" else "دخلوا") + " العيادة في الفترة",
                                value = n.patients.toString(),
                                note = visitsWord(n.visits) + " · نفس المريض ممكن يتعد أكتر من مرة",
                                tone = StatTone.PLAIN,
                                modifier = Modifier.weight(1f)
                            )
                            ThemedStatCell(
                                label = "إجمالي المرضى المسجلين",
                                value = registered.toString(),
                                note = "كل المرضى على النظام — مش مرتبط بالفترة",
                                tone = StatTone.PLAIN,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (methods != null) {
                        ClinicCard {
                            CardHead(title = "الفلوس اللي دخلت العيادة", trailing = null)
                            MoneyInRows(methods)
                        }
                    }
                    ClinicCard {
                        CardHead(
                            title = "كل المرضى في الفترة (" + (patientTable?.rows?.size ?: 0) + ")",
                            trailing = money.text(t.charged),
                            trailingColor = p.accent
                        )
                        if (patientTable != null) PatientsTableView(patientTable)
                    }
                }

                // الشارت: «شهر» بياخد شهوره (رسم + جدول)، والباقي اليوم بيوم.
                if (period == "شهر") {
                    ClinicCard {
                        CardHead(title = "الإيرادات والمصروفات شهريًا", trailing = null)
                        MonthChart(months, monthEnd)
                        Spacer(Modifier.height(9.dp))
                        MonthTableView(months, monthEnd)
                    }
                    if (monthPick) {
                        MonthPickDialog(
                            end = monthEnd,
                            thisYear = YearMonth.now().year,
                            onPick = { monthEnd = it; monthPick = false },
                            onDismiss = { monthPick = false }
                        )
                    }
                } else if (daily != null) {
                    ClinicCard {
                        CardHead(
                            title = when (period) {
                                "النهاردة" -> "الحركة اليومية"
                                "أسبوع" -> "حركة الأسبوع يوم بيوم"
                                else -> "حركة الفترة يوم بيوم"
                            },
                            trailing = null
                        )
                        DailyChart(daily)
                    }
                }

                // المصروفات قبل المدفوعات — الترتيب مقصود في SPEC 4.10.
                ClinicCard {
                    CardHead(
                        title = if (period == "فترة مخصصة") {
                            "كل المصروفات (" + periodExpenses.size + ")"
                        } else {
                            "مصروفات الفترة"
                        },
                        trailing = null
                    )
                    ExpenseRows(periodExpenses)
                }

                ClinicCard {
                    CardHead(
                        title = (if (period == "فترة مخصصة") "كل المدفوعات" else "مدفوعات الفترة") +
                            " (" + payments.size + ")",
                        trailing = money.text(t.collected),
                        trailingColor = p.ok
                    )
                    PaymentsTableView(
                        rows = payments,
                        patientName = { id -> state.repo.patient(id)?.name ?: "" },
                        expanded = paymentsExpanded,
                        onExpand = { paymentsExpanded = !paymentsExpanded }
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

// =====================================================================================
// المكوّنات — كل واحد منها من عنصر في النموذج (card / stat / chip / btn / row)
// =====================================================================================

/** مقاس خط بوحدة dp: 1 CSS px = 1 dp، والنص مابيكبرش مع تكبير خط النظام (قاعدة العقد). */
@Composable
private fun fs(px: Float): TextUnit = with(LocalDensity.current) { px.dp.toSp() }

private enum class StatTone { PLAIN, GOOD, BAD }

/** حد الشعرة: من الثيم لو قاله، وإلا خط اللوحة — نفس قاعدة `ClinicCard`. */
@Composable
private fun hairline(skin: Skin, p: Palette): Color {
    val dark = relLum(p.bg) < 0.35f
    return (if (dark) skin.shapes.hairlineDark else skin.shapes.hairline) ?: p.line
}

private fun relLum(c: Color): Float {
    fun ch(v: Float): Float = if (v <= 0.03928f) v / 12.92f else ((v + 0.055f) / 1.055f).pow(2.4f)
    return 0.2126f * ch(c.red) + 0.7152f * ch(c.green) + 0.0722f * ch(c.blue)
}

/** نسبة التباين بين لونين — نفس حساب WCAG اللي بوابة S22 بتقيس بيه. */
private fun contrast(a: Color, b: Color): Float {
    val la = relLum(a)
    val lb = relLum(b)
    return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
}

/** خلط لونين بنسبة — بديل `color-mix()` اللي أندرويد مابيعرفهاش. */
private fun blend(a: Color, b: Color, partOfA: Float): Color = Color(
    red = a.red * partOfA + b.red * (1f - partOfA),
    green = a.green * partOfA + b.green * (1f - partOfA),
    blue = a.blue * partOfA + b.blue * (1f - partOfA),
    alpha = 1f
)

/**
 * الحبر المقروء على خلفية: لو اللون المفضّل تحت 4.5:1 بيتحول لحبر النص.
 * الأرقام المقاسة في تقرير التسليم — «الذهبي على الفاتح» كان 2.64 واتصلّح هنا.
 */
private fun readable(fill: Color, preferred: Color, fallback: Color): Color =
    if (contrast(preferred, fill) >= 4.5f) preferred else fallback

/** الحبر اللي بيتقرا على تعبئة: أنقى واحد من حبر اللوحة (مش لون ثابت — بوابة S21). */
private fun inkOn(bg: Color, p: Palette): Color {
    val candidates = listOf(p.onFill, p.text, p.bg)
    return candidates.maxByOrNull { contrast(it, bg) } ?: p.text
}

/** عنوان قسم فوق شبكة كروت (مش جوه كارت) — 13.5/700 زي `.card-head h2`. */
@Composable
private fun ThemedSectionTitle(text: String) {
    val p = LocalPalette.current
    Text(
        text,
        style = TextStyle(fontSize = fs(13.5f), fontWeight = FontWeight.Bold, color = p.text),
        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 2.dp)
    )
}

/** رأس الكارت: العنوان، وعلى الشمال شارة أو رقم — `.card-head` (مسافة 9 تحته). */
@Composable
private fun CardHead(title: String, trailing: String?, trailingColor: Color? = null) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            style = TextStyle(fontSize = fs(13.5f), fontWeight = FontWeight.Bold, color = p.text),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                trailing,
                style = TextStyle(
                    fontSize = fs(10.5f),
                    fontWeight = FontWeight.Bold,
                    color = readable(p.surface, trailingColor ?: p.accent, p.text),
                    textDirection = TextDirection.Ltr
                ),
                maxLines = 1
            )
        }
    }
    Spacer(Modifier.height(9.dp))
}

/** سطر «مفيش …» جوه كارت — `.empty` بس محاذي لليمين زي باقي الكروت. */
@Composable
private fun EmptyLine(text: String) {
    val p = LocalPalette.current
    Text(text, style = TextStyle(fontSize = fs(12f), color = p.muted))
}

/** فاصل الصفوف: 1px بلون الخط — `.queue-row` border-top. */
@Composable
private fun RowDivider() {
    val p = LocalPalette.current
    HorizontalDivider(color = p.line, thickness = 1.dp)
}

/**
 * خلية إحصائية — `.stat` في النموذج: حشو 11/12، عنوان 10.5، رقم 19/700، تعليق 10.
 * `GOOD`/`BAD` بياخدوا صبغة 14% وحد 45% من لون الحالة (زي `is-good`/`is-bad`).
 */
@Composable
private fun ThemedStatCell(
    label: String,
    value: String,
    note: String?,
    tone: StatTone,
    modifier: Modifier = Modifier
) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val shape = RoundedCornerShape(skin.shapes.card)
    val toneColor = when (tone) {
        StatTone.PLAIN -> null
        StatTone.GOOD -> p.ok
        StatTone.BAD -> p.danger
    }
    // الصبغة فوق خلفية الشاشة، فالحبر بيتقاس على الناتج مش على السطح المجرّد.
    val fill = if (toneColor != null) blend(toneColor, p.bg, 0.14f) else p.surface
    val edge = toneColor?.let { it.copy(alpha = 0.45f) } ?: hairline(skin, p)
    val labelInk = readable(fill, p.muted, p.text)
    // رقم الخلية الملوّنة = 78% لون الحالة + 22% حبر — نفس `color-mix` في `.stat.is-good`.
    val valueInk = toneColor?.let { blend(it, p.text, 0.78f) } ?: p.text
    Column(
        modifier
            .clip(shape)
            .background(fill)
            .border(skin.shapes.borderWidth, edge, shape)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    ) {
        Text(
            label,
            style = TextStyle(fontSize = fs(10.5f), color = labelInk),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            style = TextStyle(
                fontSize = fs(19f),
                fontWeight = FontWeight.Bold,
                color = valueInk,
                textDirection = TextDirection.Ltr
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (note != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                note,
                style = TextStyle(fontSize = fs(10f), color = labelInk),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * شيبس الفلترة — `.btn-mini` في النموذج (6/10، 11/700، نصف قطر الشيبس).
 * المختار تعبئة أكسنت بحبر محسوب، وغير المختار سطح بحد شعرة زي `.day`.
 */
@Composable
private fun ThemedChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val shape = RoundedCornerShape(skin.shapes.chip)
    // المختار: تعبئة أكسنت بحبر محسوب. غير المختار: سطح بحد شعرة وحبر خافت — زي `.day`
    // في النموذج. (الأكسنت كحبر على صبغة 12% طلع 2.26:1 في «ذهبي ملكي» نهارًا.)
    val fill = if (selected) p.accent else p.surface
    val ink = if (selected) inkOn(p.accent, p) else p.muted
    val edge = if (selected) p.accent else hairline(skin, p)
    Box(
        Modifier
            .clip(shape)
            .background(if (enabled) fill else fill.copy(alpha = 0.35f))
            .border(skin.shapes.borderWidth, if (enabled) edge else edge.copy(alpha = 0.35f), shape)
            .skinClickable(enabled = enabled, onClick = onClick)
            .heightIn(min = 32.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = TextStyle(
                fontSize = fs(11f),
                fontWeight = FontWeight.Bold,
                color = if (enabled) ink else ink.copy(alpha = 0.45f)
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}

/** زر شبح بعرض الكارت — `.btn-ghost`: أكسنت 12%، حد 30%، حبر أكسنت. */
@Composable
private fun ThemedGhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val shape = RoundedCornerShape(skin.shapes.button)
    // **الزرار الشبح من الثيم** (`Skin.ghostButton` = `.btn-ghost`): تعبئة أكسنت ١٢٪ ·
    // حد ٣٠٪ · حبر أكسنت. `null` = نفس الحساب القديم من البالِت.
    val gb = skin.ghostButton
    val fill = gb?.bg ?: blend(p.accent, p.surface, 0.12f)
    Box(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(fill)
            .border(skin.shapes.borderWidth, gb?.border ?: p.accent.copy(alpha = 0.30f), shape)
            .skinClickable(onClick = onClick)
            .heightIn(min = 40.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = TextStyle(
                fontSize = fs(12.5f),
                fontWeight = FontWeight.Bold,
                color = gb?.ink ?: readable(fill, p.accent, p.text)
            )
        )
    }
}

/**
 * صف الفلاتر: شيبس الفترات، ومعاها منتقي الشهر في نفس السطر لما تكون «شهر».
 *
 * نفس أزرار الشاشة القديمة (السابق / 7/2026 / التالي) بنفس الوظيفة: التنقّل حر لورا،
 * و«التالي» بيقف عند الشهر الحالي — المستقبل مش تقرير.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PeriodFilterRow(
    periods: List<String>,
    period: String,
    onPick: (String) -> Unit,
    monthEnd: YearMonth,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onOpenMonth: () -> Unit
) {
    FlowRow(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        periods.forEach { label ->
            ThemedChip(text = label, selected = label == period, onClick = { onPick(label) })
        }
        if (period == "شهر") {
            ThemedChip(text = "السابق", selected = false, onClick = onPrev)
            ThemedChip(text = monthLabel(monthEnd), selected = true, onClick = onOpenMonth)
            ThemedChip(
                text = "التالي",
                selected = false,
                onClick = onNext,
                enabled = monthEnd < YearMonth.now()
            )
        }
    }
}

/** سطر الفترة تحت الفلاتر: اسم الفترة وجنبه «من … لـ …» — `.screen-head p` بمقاس 11.5. */
@Composable
private fun PeriodLine(label: String, from: LocalDate, to: LocalDate) {
    val p = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = TextStyle(fontSize = fs(12.5f), fontWeight = FontWeight.Bold, color = p.text))
        Spacer(Modifier.width(8.dp))
        Text(
            "من " + Fmt.date(from) + " لـ " + Fmt.date(to),
            style = TextStyle(fontSize = fs(10.5f), color = p.muted)
        )
    }
}

/** عدّاد المرضى: رقم كبير بلون الأكسنت وجنبه الكلام — نفس محتوى الشاشة القديمة. */
@Composable
private fun PatientsCounter(count: Int, visits: Int, where: String, extra: String = "") {
    val p = LocalPalette.current
    ClinicCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                count.toString(),
                style = TextStyle(
                    fontSize = fs(21f),
                    fontWeight = FontWeight.Bold,
                    color = readable(p.surface, p.accent, p.text),
                    textDirection = TextDirection.Ltr
                )
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    patientsWord(count) + " " + (if (count == 1) "دخل" else "دخلوا") + " العيادة " + where,
                    style = TextStyle(fontSize = fs(12.5f), fontWeight = FontWeight.Bold, color = p.text)
                )
                Text(
                    visitsWord(visits) + (if (extra.isBlank()) "" else " · " + extra) + " · نفس المريض ممكن يتعد أكتر من مرة",
                    style = TextStyle(fontSize = fs(10f), color = p.muted)
                )
            }
        }
    }
}

/** صف مريض: الاسم، وتحته عمله في الفترة، وعلى الشمال سهم الدخول للملف. */
@Composable
private fun PatientRow(row: PeriodPatientRow, onClick: () -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .skinClickable(onClick = onClick)
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(blend(p.accent, p.surface, 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                row.name.trim().take(1),
                style = TextStyle(
                    fontSize = fs(11f),
                    fontWeight = FontWeight.Bold,
                    color = readable(blend(p.accent, p.surface, 0.18f), p.accent, p.text)
                )
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                row.name,
                style = TextStyle(fontSize = fs(12.5f), fontWeight = FontWeight.Bold, color = p.text),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                activityLabelOf(row),
                style = TextStyle(fontSize = fs(10.5f), color = p.muted),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text("‹", style = TextStyle(fontSize = fs(14f), color = p.muted, textDirection = TextDirection.Ltr))
    }
}

/** أربع خانات الدخل بطريقة الدفع، وبعدها أي طريقة تانية باسمها لو ليها مبلغ. */
@Composable
private fun MethodRows(totals: MethodTotals) {
    val p = LocalPalette.current
    val rows = listOf(PayBucket.CASH, PayBucket.INSTAPAY, PayBucket.WALLETS, PayBucket.BANK).map { bucket ->
        bucket.label to (totals.rows.firstOrNull { it.bucket == bucket }?.amount ?: 0L)
    } + totals.rows.filter { it.bucket == PayBucket.OTHER }.map { it.label to it.amount }
    rows.forEachIndexed { i, (label, amount) ->
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = TextStyle(fontSize = fs(12.5f), color = p.text), modifier = Modifier.weight(1f))
            Text(
                Money.textOf(amount),
                style = TextStyle(fontSize = fs(12.5f), color = p.text, textDirection = TextDirection.Ltr)
            )
        }
        if (i != rows.lastIndex) RowDivider()
    }
}

/** «الفلوس اللي دخلت العيادة»: كل طريقة بعددها ومبلغها، وصف الإجمالي في الآخر. */
@Composable
private fun MoneyInRows(totals: MethodTotals) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    totals.rows.forEach { row ->
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                row.label,
                style = TextStyle(fontSize = fs(12.5f), color = if (row.amount > 0L) p.text else p.muted),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (row.count > 0) Text(
                Ar.payments(row.count),
                style = TextStyle(fontSize = fs(10.5f), color = p.muted)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                Money.textOf(row.amount),
                style = TextStyle(
                    fontSize = fs(12.5f),
                    color = if (row.amount > 0L) p.text else p.muted,
                    textDirection = TextDirection.Ltr
                )
            )
        }
    }
    RowDivider()
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(skin.shapes.chip))
            .background(p.ok.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("الإجمالي", style = TextStyle(fontSize = fs(12.5f), fontWeight = FontWeight.Bold, color = p.text), modifier = Modifier.weight(1f))
        Text(Ar.payments(totals.count), style = TextStyle(fontSize = fs(10.5f), color = p.muted))
        Spacer(Modifier.width(8.dp))
        Text(
            Money.textOf(totals.amount),
            style = TextStyle(
                fontSize = fs(12.5f),
                fontWeight = FontWeight.Bold,
                color = readable(blend(p.ok, p.surface, 0.14f), p.ok, p.text),
                textDirection = TextDirection.Ltr
            )
        )
    }
}

/** جدول «كل المرضى في الفترة»: المريض / زيارات / خدمات / دفع / الباقي + صف الإجمالي. */
@Composable
private fun PatientsTableView(table: PeriodPatientTable) {
    val p = LocalPalette.current
    val rows = table.rows
    if (rows.isEmpty()) {
        EmptyLine("مفيش مرضى في الفترة دي.")
        return
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        ThemedHeadCell("المريض", 1.7f)
        ThemedHeadCell("زيارات", 0.65f)
        ThemedHeadCell("خدمات", 1f)
        ThemedHeadCell("دفع", 1f)
        ThemedHeadCell("الباقي", 1f)
    }
    RowDivider()
    rows.forEachIndexed { i, r ->
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                r.name,
                style = TextStyle(fontSize = fs(12f), color = p.text),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1.7f)
            )
            ThemedNumCell(r.visits.toString(), 0.65f)
            ThemedNumCell(Money.numOf(r.charged), 1f)
            ThemedNumCell(Money.numOf(r.paid), 1f)
            ThemedNumCell(
                Money.numOf(r.balance),
                1f,
                color = if (r.balance > 0L) readable(p.surface, p.danger, p.text) else p.text
            )
        }
        if (i != rows.lastIndex) RowDivider()
    }
    RowDivider()
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "الإجمالي",
            style = TextStyle(fontSize = fs(12f), fontWeight = FontWeight.Bold, color = p.text),
            modifier = Modifier.weight(1.7f)
        )
        ThemedNumCell(table.visits.toString(), 0.65f, color = p.text)
        ThemedNumCell(Money.numOf(table.charged), 1f, color = p.text)
        ThemedNumCell(Money.numOf(table.paid), 1f, color = p.text)
        ThemedNumCell(Money.numOf(table.balance), 1f, color = p.text)
    }
}

/** جدول الشهور: الشهر / إيراد / مصروف / ربح / مرضى. الربح أحمر والخسارة بكلمتها. */
@Composable
private fun MonthTableView(rows: List<MonthMovement>, currentMonth: YearMonth) {
    val p = LocalPalette.current
    if (rows.isEmpty()) {
        EmptyLine("مفيش شهور في الجدول.")
        return
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        ThemedHeadCell("الشهر", 1.15f)
        ThemedHeadCell("إيراد", 1f)
        ThemedHeadCell("مصروف", 1f)
        ThemedHeadCell("ربح", 1.35f)
        ThemedHeadCell("مرضى", 0.55f)
    }
    RowDivider()
    rows.forEachIndexed { i, m ->
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                monthLabel(m.month),
                style = TextStyle(
                    fontSize = fs(12f),
                    fontWeight = if (m.month == currentMonth) FontWeight.Bold else FontWeight.Normal,
                    color = p.text
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1.15f)
            )
            ThemedNumCell(Money.numOf(m.collected), 1f)
            ThemedNumCell(Money.numOf(m.expenses), 1f)
            ThemedNumCell(
                when {
                    m.profit > 0L -> Money.numOf(m.profit)
                    m.profit < 0L -> "خسارة " + Money.numOf(-m.profit)
                    else -> "0"
                },
                1.35f,
                color = if (m.profit != 0L) readable(p.surface, p.danger, p.text) else p.muted,
                ltr = false
            )
            ThemedNumCell(m.patients.toString(), 0.55f)
        }
        if (i != rows.lastIndex) RowDivider()
    }
}

/** مدفوعات الفترة: أول 8 صفوف وزرار «شوف كل N دفعة» — نفس قاعدة الشاشة القديمة. */
@Composable
private fun PaymentsTableView(
    rows: List<Payment>,
    patientName: (String) -> String,
    expanded: Boolean,
    onExpand: () -> Unit
) {
    val p = LocalPalette.current
    if (rows.isEmpty()) {
        EmptyLine("مفيش مدفوعات في الفترة دي.")
        return
    }
    val sorted = rows.sortedByDescending { it.at }
    val live = sorted.count { !it.isVoided }
    val shown = if (expanded) sorted else sorted.take(PAYMENTS_PREVIEW)
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        ThemedHeadCell("المريض", 1.6f)
        ThemedHeadCell("المبلغ", 1f)
        ThemedHeadCell("التاريخ", 1f)
    }
    RowDivider()
    shown.forEachIndexed { i, pay ->
        val amount = Money.piastersOf(pay.amount)
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                patientName(pay.patientId),
                style = TextStyle(fontSize = fs(12f), color = p.text),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1.6f)
            )
            ThemedNumCell(
                if (amount < 0L) "مردود " + Money.textOf(-amount) else Money.textOf(amount),
                1f,
                color = if (pay.isVoided) p.muted else null,
                ltr = amount >= 0L
            )
            ThemedNumCell(
                Fmt.date(pay.at) + if (pay.isVoided) " · ملغاة" else "",
                1f,
                color = p.muted,
                ltr = !pay.isVoided
            )
        }
        if (i != shown.lastIndex) RowDivider()
    }
    if (sorted.size > PAYMENTS_PREVIEW) {
        Spacer(Modifier.height(9.dp))
        ThemedGhostButton(
            text = if (expanded) "اعرض أقل" else "شوف كل $live دفعة",
            onClick = onExpand
        )
    }
}

/** مصروفات الفترة: النوع وتاريخه وملاحظته، والمبلغ على الشمال — الأحدث الأول. */
@Composable
private fun ExpenseRows(expenses: List<Expense>) {
    val p = LocalPalette.current
    if (expenses.isEmpty()) {
        EmptyLine("مفيش مصروفات في الفترة دي.")
        return
    }
    val rows = expenses.sortedByDescending { it.at }
    rows.forEachIndexed { i, e ->
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    e.type,
                    style = TextStyle(fontSize = fs(12.5f), fontWeight = FontWeight.Bold, color = p.text),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sub = buildList {
                    add(Fmt.date(e.at))
                    if (e.note.isNotBlank()) add(e.note)
                }.joinToString(" · ")
                Text(
                    sub,
                    style = TextStyle(fontSize = fs(10f), color = p.muted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val amount = Money.piastersOf(e.amount)
            Text(
                if (amount < 0L) "مردود " + Money.textOf(-amount) else Money.textOf(amount),
                style = TextStyle(
                    fontSize = fs(12.5f),
                    color = p.text,
                    textDirection = if (amount < 0L) TextDirection.Rtl else TextDirection.Ltr
                )
            )
        }
        if (i != rows.lastIndex) RowDivider()
    }
}

/** خانة عنوان في جدول — 10/400 بلون خافت زي `.card-head` تحت. */
@Composable
private fun RowScope.ThemedHeadCell(text: String, weight: Float) {
    val p = LocalPalette.current
    Text(
        text,
        style = TextStyle(fontSize = fs(10f), color = p.muted),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(weight)
    )
}

/** خانة رقم في جدول: بتصغّر لحد ما تدخل خانتها بدل ما تطلع على اللي جنبها. */
@Composable
private fun RowScope.ThemedNumCell(text: String, weight: Float, color: Color? = null, ltr: Boolean = true) {
    val p = LocalPalette.current
    val style = TextStyle(
        fontSize = fs(12f),
        color = color ?: p.text,
        textDirection = if (ltr) TextDirection.Ltr else TextDirection.Rtl
    )
    BoxWithConstraints(Modifier.weight(weight).clipToBounds()) {
        val room = constraints.maxWidth
        val measurer = rememberTextMeasurer()
        val size = remember(text, room, style) { fitTextSize(measurer, text, style, room) }
        Text(
            text,
            style = style.copy(fontSize = size),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            textAlign = if (ltr) TextAlign.End else TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** أصغر مقاس يدخل النص في عرض الخانة — بينزل نص نقطة لحد 8، وبعدها بيقص. */
private fun fitTextSize(
    measurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    style: TextStyle,
    roomPx: Int
): TextUnit {
    if (roomPx <= 0) return style.fontSize
    var value = style.fontSize.value
    while (value > 8f) {
        val w = measurer.measure(
            text = AnnotatedString(text),
            style = style.copy(fontSize = value.sp),
            maxLines = 1,
            softWrap = false
        ).size.width
        if (w <= roomPx) break
        value -= 0.5f
    }
    return value.sp
}

/**
 * تاريخ مكتوب «يوم/شهر/سنة» — نفس قراية الشاشة القديمة بالحرف
 * (`Screens.kt:1468 parseDay`)، والأرقام العربية بتتحوّل قبل الـregex.
 */
private fun parseDayText(text: String): LocalDate? {
    val m = Regex("^\\s*(\\d{1,2})/(\\d{1,2})/(\\d{4})\\s*$").find(Fmt.latinDigits(text)) ?: return null
    return runCatching {
        LocalDate.of(m.groupValues[3].toInt(), m.groupValues[2].toInt(), m.groupValues[1].toInt())
    }.getOrNull()
}

/**
 * سطر عمل المريض في الفترة — نفس صياغة الشاشة القديمة
 * (`ui/reports/ReportCards.kt:206 activityLabel`).
 */
private fun activityLabelOf(r: PeriodPatientRow): String {
    val out = ArrayList<String>()
    if (r.visits > 0) out.add(if (r.visits == 1) "زيارة" else "${r.visits} زيارات")
    if (r.visits == 0 && r.followups > 0) out.add("متابعة")
    if (r.discount > 0L) out.add("خصم " + Money.textOf(r.discount))
    if (r.paid > 0L) out.add("دفعة " + Money.textOf(r.paid))
    return out.take(2).joinToString(" · ")
}

private const val PAYMENTS_PREVIEW = 8

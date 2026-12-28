package com.drbadr.myclinic.ui.reports

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.MethodTotals
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.PayBucket
import com.drbadr.myclinic.core.MonthMovement
import com.drbadr.myclinic.core.PayerRow
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.PeriodPatientRow
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.max

/**
 * كروت التقارير اللي الصفحة فيها والتطبيق ماكانش فيها: سطر الفترة، عدّاد المرضى،
 * كارت «اللي دفعوا»، «الفلوس اللي دخلت العيادة»، وشارت الشهور.
 *
 * كل رقم جاي من `Money` جاهز — الكروت دي بتعرض ومابتجمعش (SPEC 5.1).
 */

/** سطر الفترة تحت الأزرار: «النهاردة» أو «آخر 7 أيام» وجنبه من/لـ (زي الصفحة). */
@Composable
fun PeriodLine(label: String, from: LocalDate, to: LocalDate) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = TextStyle(fontSize = TS.secondary, fontWeight = FontWeight.Bold, color = p.text)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "من " + Fmt.date(from) + " لـ " + Fmt.date(to),
            style = TextStyle(fontSize = TS.meta, color = p.muted)
        )
    }
}

/**
 * صافي الكاش كارت لوحده (SPEC 4.10): الرقم كبير وتحته المعادلة، وأخضر لما يكون موجب
 * وأحمر لما يكون سالب — الشهر اللي فيه خسارة لازم يبان خسارة.
 */
@Composable
fun CashNetCard(net: Long) {
    val p = LocalPalette.current
    val positive = net >= 0L
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (positive) p.okWeak else p.dangerWeak)
            .padding(14.dp)
    ) {
        Text("صافي الكاش", style = TextStyle(fontSize = TS.secondary, color = p.text))
        // الفلوس بالكلام مش بإشارة سالب: «زيادة» / «عجز» / «متصفّي».
        // التعريف الواحد في `Money.netText` — نفس الدالة اللي تذكير الأسبوع والشهر
        // بيستخدمها، عشان الشاشة والإشعار ما يبقوش صيغتين لنفس الكلام.
        Text(
            Money.netText(net),
            style = TextStyle(
                fontSize = TS.bigMoney,
                fontWeight = FontWeight.Bold,
                color = if (positive) p.ok else p.danger
            )
        )
        Text("المحصّل ناقص المصروفات", style = TextStyle(fontSize = TS.meta, color = p.muted))
    }
}

/**
 * عدّاد المرضى: الرقم الكبير وجنبه الكلام. الأسبوع بيقول «في آخر 7 أيام»، والشهر
 * «في ديسمبر» — زي الصفحة بالحرف. `visits` تحته لأن المريض بيتعدّ مرة والزيارات كلها.
 */
@Composable
fun PatientsCounterCard(count: Int, visits: Int, where: String, extra: String = "") {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(p.surface2)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            count.toString(),
            style = TextStyle(fontSize = TS.bigMoney, fontWeight = FontWeight.Bold, color = p.primary, textDirection = TextDirection.Ltr)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                patientsWord(count) + " " + (if (count == 1) "دخل" else "دخلوا") + " العيادة " + where,
                style = TextStyle(fontSize = TS.secondary, fontWeight = FontWeight.Bold, color = p.text)
            )
            Text(
                visitsWord(visits) + (if (extra.isBlank()) "" else " · " + extra) + " · نفس المريض ممكن يتعد أكتر من مرة",
                style = TextStyle(fontSize = TS.meta, color = p.muted)
            )
        }
    }
}

/** خليتين الفترة المخصصة: مريض الفترة، وإجمالي المرضى المسجلين على النظام. */
@Composable
fun PeriodPairCells(count: Int, visits: Int, registered: Int) {
    Row(Modifier.fillMaxWidth()) {
        ReportStat(
            patientsWord(count) + " " + (if (count == 1) "دخل" else "دخلوا") + " العيادة في الفترة",
            count.toString(),
            visitsWord(visits) + " · نفس المريض ممكن يتعد أكتر من مرة",
            Modifier.weight(1f)
        )
        ReportStat(
            "إجمالي المرضى المسجلين",
            registered.toString(),
            "كل المرضى على النظام — مش مرتبط بالفترة",
            Modifier.weight(1f)
        )
    }
}

/** «مرضى النهاردة»: اللي دخلوا الكرسي وخلصوا جلستهم، بسطر عمل إيه لكل واحد. */
@Composable
fun TodayPatientsCard(rows: List<PeriodPatientRow>, visits: Int, onOpen: (String) -> Unit) {
    val p = LocalPalette.current
    Text("مرضى النهاردة (${rows.size})", style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text))
    Text(
        "اللي دخلوا الكرسي وخلصوا جلستهم النهاردة · " + visitsWord(visits),
        style = TextStyle(fontSize = TS.meta, color = p.muted)
    )
    Spacer(Modifier.height(6.dp))
    if (rows.isEmpty()) {
        Text("محدش دخل النهاردة لسه.", style = TextStyle(fontSize = TS.secondary, color = p.muted))
        return
    }
    rows.forEachIndexed { i, r ->
        Row(
            Modifier.fillMaxWidth().clickable { onOpen(r.patientId) }.padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    r.name,
                    style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    activityLabel(r),
                    style = TextStyle(fontSize = TS.meta, color = p.muted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text("‹", style = TextStyle(fontSize = TS.secondary, color = p.muted, textDirection = TextDirection.Ltr))
        }
        // فاصل رفيع بين الصفوف — ومش بعد آخر صف (ده كان هيبان كخط تحت القايمة).
        if (i != rows.lastIndex) HorizontalDivider(color = p.line, thickness = 1.dp)
    }
}

/** سطر عمل المريض في الفترة — نفس ترتيب الصفحة: زيارات، متابعة، خصم، دفعة (أول اتنين). */
private fun activityLabel(r: PeriodPatientRow): String {
    val out = ArrayList<String>()
    if (r.visits > 0) out.add(if (r.visits == 1) "زيارة" else "${r.visits} زيارات")
    if (r.visits == 0 && r.followups > 0) out.add("متابعة")
    if (r.discount > 0L) out.add("خصم " + Money.textOf(r.discount))
    if (r.paid > 0L) out.add("دفعة " + Money.textOf(r.paid))
    return out.take(2).joinToString(" · ")
}

/** «اللي دفعوا النهاردة»: كل واحد ومجموعه، والإجمالي في شارة فوق. */
@Composable
fun TodayPayersCard(rows: List<PayerRow>, total: Long, onOpen: (String) -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("اللي دفعوا النهاردة (${rows.size})", style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text))
        Spacer(Modifier.weight(1f))
        Text(
            Money.textOf(total),
            style = TextStyle(fontSize = TS.meta, fontWeight = FontWeight.Bold, color = p.ok),
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(p.okWeak)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
    Spacer(Modifier.height(6.dp))
    if (rows.isEmpty()) {
        Text("مفيش مدفوعات النهاردة.", style = TextStyle(fontSize = TS.secondary, color = p.muted))
        return
    }
    rows.forEachIndexed { i, r ->
        Row(
            Modifier.fillMaxWidth().clickable { onOpen(r.patientId) }.padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    r.name,
                    style = TextStyle(fontSize = TS.body, color = p.text),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (r.count > 1) Text(
                    "${r.count} دفعات",
                    style = TextStyle(fontSize = TS.meta, color = p.muted)
                )
            }
            Text(
                Money.textOf(r.amount),
                style = TextStyle(fontSize = TS.body, color = p.text, textDirection = TextDirection.Ltr)
            )
        }
        // نفس قاعدة «مرضى النهاردة»: خط بين الصفوف ومش بعد آخر صف.
        if (i != rows.lastIndex) HorizontalDivider(color = p.line, thickness = 1.dp)
    }
}

/**
 * «الدخل بطريقة الدفع» — الكارت اللي الدكتور بيشوفه كل يوم في النهاردة/أسبوع/شهر.
 * أربع خانات دايمًا (كاش، إنستاباي، محافظ، تحويل بنكي) زي ما كانت، وأي طريقة
 * تانية بسطر باسمها لو ليها مبلغ. الفلوس بتتجمع في `Money.methodTotals`.
 */
@Composable
fun MethodBucketsCard(totals: MethodTotals) {
    val p = LocalPalette.current
    Text("الدخل بطريقة الدفع", style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text))
    Spacer(Modifier.height(4.dp))
    for (bucket in listOf(PayBucket.CASH, PayBucket.INSTAPAY, PayBucket.WALLETS, PayBucket.BANK)) {
        val row = totals.rows.firstOrNull { it.bucket == bucket }
        val amount = row?.amount ?: 0L
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(bucket.label, style = TextStyle(fontSize = TS.body, color = p.text), modifier = Modifier.weight(1f))
            Text(
                Money.textOf(amount),
                style = TextStyle(fontSize = TS.body, color = p.text, textDirection = TextDirection.Ltr)
            )
        }
    }
    // «أخرى» (زي البطاقة): سطر لكل طريقة باسمها، وبس لو ليها مبلغ في الفترة.
    totals.rows.filter { it.bucket == PayBucket.OTHER }.forEach { row ->
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(row.label, style = TextStyle(fontSize = TS.body, color = p.text), modifier = Modifier.weight(1f))
            Text(
                Money.textOf(row.amount),
                style = TextStyle(fontSize = TS.body, color = p.text, textDirection = TextDirection.Ltr)
            )
        }
    }
}

/**
 * «الفلوس اللي دخلت العيادة» (SPEC 4.10، في المخصص بس): كل طريقة في سطر بعدد
 * دفعاتها ومبلغها، وصف «الإجمالي»، وتحته السطر اللي بيقول إن ده اللي اتحصّل فعلًا
 * والمديونيات اللي ما اتدفعتش مش محسوبة.
 */
@Composable
fun MoneyInCard(totals: MethodTotals) {
    val p = LocalPalette.current
    Text("الفلوس اللي دخلت العيادة", style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text))
    Text(
        "كل طريقة دفع في سطر لوحدها. ده اللي اتحصّل فعلًا في الفترة — المديونيات اللي لسه ما اتدفعتش مش محسوبة هنا.",
        style = TextStyle(fontSize = TS.meta, color = p.muted)
    )
    Spacer(Modifier.height(6.dp))
    totals.rows.forEach { row ->
        Row(
            Modifier.fillMaxWidth().padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                row.label,
                style = TextStyle(fontSize = TS.body, color = if (row.amount > 0L) p.text else p.muted),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (row.count > 0) Text(
                Ar.payments(row.count),
                style = TextStyle(fontSize = TS.meta, color = p.muted)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                Money.textOf(row.amount),
                style = TextStyle(fontSize = TS.body, color = if (row.amount > 0L) p.text else p.muted, textDirection = TextDirection.Ltr)
            )
        }
    }
    HorizontalDivider(color = p.line)
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(p.okWeak)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("الإجمالي", style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text), modifier = Modifier.weight(1f))
        Text(Ar.payments(totals.count), style = TextStyle(fontSize = TS.meta, color = p.muted))
        Spacer(Modifier.width(8.dp))
        Text(
            Money.textOf(totals.amount),
            style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.ok, textDirection = TextDirection.Ltr)
        )
    }
}

/**
 * شارت الشهور فوق جدول العشر شهور: عمودين لكل شهر (إيراد ومصروف)، وأرقام الشهور
 * تحت الأعمدة زي الصفحة. الأرقام على المحور نسبة من أعلى شهر، مش مبلغ.
 */
@Composable
fun MonthChart(rows: List<MonthMovement>, currentMonth: YearMonth) {
    val p = LocalPalette.current
    if (rows.isEmpty()) {
        Text("مفيش شهور في الجدول.", style = TextStyle(fontSize = TS.secondary, color = p.muted))
        return
    }
    val maxValue = max(1L, rows.maxOf { max(it.collected, it.expenses) })
    Row(Modifier.fillMaxWidth()) {
        // محور النسب — نفس فكرة الصفحة (0/25/50/75/100%) بدل مبالغ على المحور.
        Column(Modifier.height(120.dp), verticalArrangement = Arrangement.SpaceBetween) {
            listOf("100%", "75%", "50%", "25%", "0%").forEach {
                Text(it, style = TextStyle(fontSize = TS.meta, color = p.muted, textDirection = TextDirection.Ltr))
            }
        }
        Spacer(Modifier.width(6.dp))
        BoxWithConstraints(Modifier.weight(1f)) {
            val slot = maxWidth / rows.size.toFloat()
            Column {
                Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                    val slotPx = size.width / rows.size
                    val barW = (slotPx * 0.32f).coerceAtLeast(1.5f)
                    val gap = 1.dp.toPx()
                    drawLine(
                        color = p.line,
                        start = Offset(0f, size.height - 1f),
                        end = Offset(size.width, size.height - 1f),
                        strokeWidth = 1.dp.toPx()
                    )
                    rows.forEachIndexed { i, m ->
                        val x = i * slotPx + slotPx * 0.18f
                        val revH = (m.collected.toFloat() / maxValue.toFloat()) * size.height
                        val expH = (m.expenses.toFloat() / maxValue.toFloat()) * size.height
                        if (revH > 0f) drawRect(p.primary, topLeft = Offset(x, size.height - revH), size = Size(barW, revH))
                        if (expH > 0f) drawRect(p.accent, topLeft = Offset(x + barW + gap, size.height - expH), size = Size(barW, expH))
                    }
                }
                Row(Modifier.fillMaxWidth().height(16.dp)) {
                    rows.forEach { m ->
                        Box(Modifier.width(slot), contentAlignment = Alignment.TopCenter) {
                            Text(
                                m.month.monthValue.toString(),
                                style = TextStyle(
                                    fontSize = TS.meta,
                                    fontWeight = if (m.month == currentMonth) FontWeight.Bold else FontWeight.Normal,
                                    color = if (m.month == currentMonth) p.primary else p.muted,
                                    textDirection = TextDirection.Ltr
                                )
                            )
                        }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        LegendSquare("إيراد", p.primary)
        LegendSquare("مصروف", p.accent)
    }
    Text("الأرقام تحت الأعمدة = رقم الشهر", style = TextStyle(fontSize = TS.meta, color = p.muted))
}

@Composable
private fun LegendSquare(label: String, color: Color) {
    val p = LocalPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.width(10.dp).height(10.dp)) {
            drawRect(color = color, size = Size(size.width, size.height))
        }
        Spacer(Modifier.width(5.dp))
        Text(label, style = TextStyle(fontSize = TS.meta, color = p.muted))
    }
}

/**
 * جدول مدفوعات الفترة: المريض / المبلغ / التاريخ، أول 8 صفوف وزرار «شوف كل N دفعة»
 * زي الصفحة — مش قايمة طويلة بتدفن باقي الشاشة.
 */
@Composable
fun PaymentsTable(rows: List<Payment>, patientName: (String) -> String, expanded: Boolean, onExpand: () -> Unit) {
    val p = LocalPalette.current
    if (rows.isEmpty()) {
        Text("مفيش مدفوعات في الفترة دي.", style = TextStyle(fontSize = TS.secondary, color = p.muted))
        return
    }
    val sorted = rows.sortedByDescending { it.at }
    val shown = if (expanded) sorted else sorted.take(PAYMENTS_PREVIEW)
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        HeadCell("المريض", 1.6f)
        HeadCell("المبلغ", 1f)
        HeadCell("التاريخ", 1f)
    }
    HorizontalDivider(color = p.line)
    shown.forEachIndexed { i, pay ->
        // الخط اللي تحت العناوين بيتكرر بين الصفوف، مش بعد آخر صف — نفس شكل قايمة المصروفات.
        if (i != shown.lastIndex) HorizontalDivider(color = p.line, thickness = 1.dp)
        val amount = Money.piastersOf(pay.amount)
        Row(
            Modifier.fillMaxWidth().padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                patientName(pay.patientId),
                style = TextStyle(fontSize = TS.secondary, color = p.text),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1.6f)
            )
            // مبلغ سالب في سجل قديم: «مردود 500» مش «−500».
            NumCell(
                if (amount < 0L) "مردود " + Money.textOf(-amount) else Money.textOf(amount),
                1f,
                ltr = amount >= 0L
            )
            NumCell(Fmt.date(pay.at), 1f, p.muted)
        }
    }
    if (sorted.size > PAYMENTS_PREVIEW) {
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = onExpand, modifier = Modifier.fillMaxWidth()) {
            Text(
                if (expanded) "اعرض أقل" else "شوف كل ${sorted.size} دفعة",
                style = TextStyle(fontSize = TS.secondary)
            )
        }
    }
}

private const val PAYMENTS_PREVIEW = 8

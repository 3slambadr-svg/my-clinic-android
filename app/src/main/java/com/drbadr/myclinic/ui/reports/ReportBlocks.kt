package com.drbadr.myclinic.ui.reports

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.DailySeries
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.MonthMovement
import com.drbadr.myclinic.core.PeriodPatientRow
import com.drbadr.myclinic.core.PeriodPatientTable
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS
import java.time.YearMonth
import kotlin.math.max
import com.drbadr.myclinic.ui.rememberKeptScroll

/**
 * كتل شاشة التقارير: خلية إحصائية، الشارت اليومي، جدول آخر 10 شهور، وجداول الفترة
 * المخصصة. كل رقم هنا جاي من `Money` جاهز — الكتل دي بتعرض ومابتجمعش (SPEC 5.1).
 *
 * الشكل من الصفحة (`viewReports` / `barChart` / `monthTable` في app.js): عمودين لكل يوم،
 * تحصيل بلون الـprimary ومصروفات بلون الـaccent، والشهور جدول مش رسم.
 */

// ---------- كلام عربي للأعداد (نفس صياغة الصفحة) ----------

fun patientsWord(n: Int): String =
    Ar.count(n, "مفيش مرضى", "مريض واحد", "مريضين مختلفين", "مرضى مختلفين", "مريض مختلف")

fun visitsWord(n: Int): String =
    Ar.count(n, "مفيش زيارات", "زيارة واحدة", "زيارتين", "زيارات", "زيارة")

fun daysWord(n: Int): String =
    Ar.count(n, "مفيش أيام", "يوم واحد", "يومين", "أيام", "يوم")

/**
 * «12/2026» — الشهر **رقم**، مش اسم.
 *
 * الدكتور قالها بنفسه أكتر من مرة: مابيعرفش أسماء الشهور وعايزها أرقام (٢٧/١٢ و٢٩/١٢).
 * الجدول كان بيكتب «ديسمبر 2026»، والشهر اللي جنبه في الرسم كان ١٢ — نفس الحاجة
 * مكتوبة بطريقتين على شاشة واحدة. الرقم بيوافق اللي في الرسم واللي في التواريخ
 * (29/12/2026) اللي بيستخدمها كل يوم.
 */
fun monthLabel(ym: YearMonth): String = ym.monthValue.toString() + "/" + ym.year

// ---------- خلية إحصائية ----------

/**
 * خلية واحدة في ملخص الفترة. `value` جاي منسّق من `Money` مش محسوب هنا.
 * `danger` للأرقام اللي ممكن تبقى سالبة (صافي الكاش والربح) — أحمر زي الصفحة.
 */
@Composable
fun ReportStat(
    label: String,
    value: String,
    hint: String? = null,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    ok: Boolean = false
) {
    val p = LocalPalette.current
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp)
    ) {
        Text(
            label,
            style = TextStyle(fontSize = TS.statLabel, color = p.muted),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            value,
            style = TextStyle(
                fontSize = TS.statValue,
                fontWeight = FontWeight.Bold,
                color = when {
                    danger -> p.danger
                    ok -> p.ok
                    else -> p.text
                }
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (hint != null) Text(
            hint,
            style = TextStyle(fontSize = TS.meta, color = p.muted),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ---------- الشارت اليومي ----------

/**
 * الشارت اليومي: عمودين لكل يوم (تحصيل ومصروفات)، وسطر تحت الشارت لو الفترة أطول
 * من اللي اترسم (SPEC 5.7). الأرقام فوق الشارت بتغطي الفترة كلها، فالسطر ده مش تفصيلة.
 *
 * الرسم بـCompose Canvas — مفيش مكتبة شارت في المشروع. العرض بيتمرّر أفقيًا لما الأيام
 * تزيد، وعرض اليوم مابينزلش تحت 26dp عشان العمودين يفضلوا باينين على شاشة صغيرة.
 */
@Composable
fun DailyChart(series: DailySeries) {
    val p = LocalPalette.current
    if (series.days.isEmpty()) {
        Text("مفيش أيام في الفترة دي.", style = TextStyle(fontSize = TS.secondary, color = p.muted))
        return
    }
    val maxValue = max(
        1L,
        series.days.maxOf { max(it.collected, it.expenses) }
    )
    // أرقام الأيام تحت المحور: كل يوم لو الفترة قصيرة، وإلا كل قد إيه — زي الصفحة.
    val labelEvery = if (series.days.size <= 14) 1 else (series.days.size + 9) / 10

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val slot = maxOf(26.dp, maxWidth / series.days.size.toFloat())
        val contentWidth = slot * series.days.size
        Column(Modifier.fillMaxWidth().horizontalScroll(rememberKeptScroll("reportblocks:1"))) {
            Canvas(Modifier.width(contentWidth).height(150.dp)) {
                val n = series.days.size
                val slotPx = size.width / n
                val barW = (slotPx * 0.36f).coerceAtLeast(1.5f)
                val gap = 1.dp.toPx()
                // خط الأرضية
                drawLine(
                    color = p.line,
                    start = Offset(0f, size.height - 1f),
                    end = Offset(size.width, size.height - 1f),
                    strokeWidth = 1.dp.toPx()
                )
                series.days.forEachIndexed { i, day ->
                    val x = i * slotPx + slotPx * 0.12f
                    val revH = (day.collected.toFloat() / maxValue.toFloat()) * size.height
                    val expH = (day.expenses.toFloat() / maxValue.toFloat()) * size.height
                    if (revH > 0f) drawRect(
                        color = p.primary,
                        topLeft = Offset(x, size.height - revH),
                        size = Size(barW, revH)
                    )
                    if (expH > 0f) drawRect(
                        color = p.accent,
                        topLeft = Offset(x + barW + gap, size.height - expH),
                        size = Size(barW, expH)
                    )
                }
            }
            Row(Modifier.width(contentWidth).height(16.dp)) {
                series.days.forEachIndexed { i, day ->
                    Box(Modifier.width(slot), contentAlignment = Alignment.TopCenter) {
                        if (i % labelEvery == 0) Text(
                            day.day.dayOfMonth.toString(),
                            style = TextStyle(fontSize = TS.meta, color = p.muted)
                        )
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        LegendDot("تحصيل", p.primary)
        LegendDot("مصروفات", p.accent)
    }
    if (series.clipped) {
        Spacer(Modifier.height(6.dp))
        Text(
            "الرسم بيوري أول ${series.days.size} يوم في الفترة بس — الأرقام فوق والفترة كاملة في الجداول.",
            style = TextStyle(fontSize = TS.meta, color = p.muted)
        )
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    val p = LocalPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.width(10.dp).height(10.dp)) {
            drawRect(color = color, size = Size(size.width, size.height))
        }
        Spacer(Modifier.width(5.dp))
        Text(label, style = TextStyle(fontSize = TS.meta, color = p.muted))
    }
}

// ---------- جدول آخر 10 شهور ----------

/**
 * آخر 10 شهور: الشهر / إيراد / مصروف / ربح / مرضى (SPEC 5.7). الربح ممكن يبقى سالب
 * وبيتعرض بالسالب وبالأحمر — الشهر اللي فيه خسارة لازم يبان خسارة.
 */
@Composable
fun MonthTable(rows: List<MonthMovement>, currentMonth: YearMonth) {
    val p = LocalPalette.current
    if (rows.isEmpty()) {
        Text("مفيش شهور في الجدول.", style = TextStyle(fontSize = TS.secondary, color = p.muted))
        return
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        HeadCell("الشهر", 1.15f)
        HeadCell("إيراد", 1f)
        HeadCell("مصروف", 1f)
        // «ربح»/«خسارة» جنب الرقم بتخلي الخانة أطول خانة في الجدول، فبتاخد وزن أكبر
        // — ومعاها بتصغير الخط في `NumCell`، مفيش رقم بيطلع على اللي جنبه.
        HeadCell("ربح", 1.35f)
        HeadCell("مرضى", 0.55f)
    }
    HorizontalDivider(color = p.line)
    rows.forEachIndexed { i, m ->
        // **الربح أحمر في الجدول كمان** (طلب الدكتور ٣١/١٢ ٨:٥٨: «الجدول فيه ربح أخضر —
        // خليه أحمر عشان يطابق العمود»). الخسارة أحمر برضه، والصفر رمادي.
        val profitColor = if (m.profit != 0L) p.danger else p.muted
        Row(
            Modifier.fillMaxWidth().padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                monthLabel(m.month),
                style = TextStyle(
                    fontSize = TS.secondary,
                    fontWeight = if (m.month == currentMonth) FontWeight.Bold else FontWeight.Normal,
                    color = p.text
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1.15f)
            )
            // **الشهر اللي بياناته مش محمّلة مابيعرضش أصفار.** الفتح العادي بيقرا
            // الشهر الحالي بس، و«0 / 0 / 0» في شهر قديم معناها «العيادة ماعملتش
            // حاجة» وهي في الحقيقة ماتقرتش. السطر بيقول «بيتحمّل» لحد ما الدكتور
            // يختار الشهر من المنتقي فوق، وساعتها الشهر بيتقري بالطلب.
            //
            // `if/else` مش `return`: كومبايلر كومپوز مابيسمحش بـ`return` جوّه لامدا
            // بترسم، وكان بيسقط (`Non-mapped local declaration` في IR lowering).
            if (!m.loaded) {
                Text(
                    "بيتحمّل…",
                    style = TextStyle(fontSize = TS.secondary, color = p.muted),
                    maxLines = 1,
                    modifier = Modifier.weight(3.9f)
                )
            } else {
                NumCell(Money.numOf(m.collected), 1f)
                NumCell(Money.numOf(m.expenses), 1f)
                // الربح **رقم بلونه، من غير كلمة** (طلبه ٢٩/١٢: «شيل ربح دي أصلاً»). الأخضر
                // بيقول إنه ربح، والكلمة كانت بتاكل مساحة الخانة وتزحمها.
                //
                // «خسارة» سايبها: هي اللي بتقول الإشارة. الرقم السالب بيتعرض مطلق، فلو
                // شيلت الكلمة كمان يبقى «300» أحمر ممكن يتقرا ٣٠٠ ليه — والفرق بين
                // ربح وخسارة مش تفصيلة في جدول فلوس.
                NumCell(
                    when {
                        m.profit > 0L -> Money.numOf(m.profit)
                        m.profit < 0L -> "خسارة " + Money.numOf(-m.profit)
                        else -> "0"
                    },
                    1.35f,
                    color = profitColor,
                    ltr = false
                )
                NumCell(m.patients.toString(), 0.55f)
            }
        }
        // فاصل رفيع بين الشهور — ومش بعد آخر شهر (مفيش صف إجمالي تحته هنا).
        if (i != rows.lastIndex) HorizontalDivider(color = p.line, thickness = 1.dp)
    }
}

@Composable
internal fun androidx.compose.foundation.layout.RowScope.HeadCell(text: String, weight: Float) {
    val p = LocalPalette.current
    Text(
        text,
        style = TextStyle(fontSize = TS.meta, color = p.muted),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(weight)
    )
}

@Composable
internal fun androidx.compose.foundation.layout.RowScope.NumCell(
    text: String,
    weight: Float,
    color: Color? = null,
    ltr: Boolean = true
) {
    val p = LocalPalette.current
    val style = TextStyle(
        // `ltr` للخانات الرقمية. الخانة اللي بتبدأ بكلمة عربية («خسارة 300»،
        // «مردود 500») بتتقري من اليمين، فممنوع تتفرض LTR وإلا الكلمة والرقم يتقلبوا.
        fontSize = TS.secondary,
        color = color ?: p.text,
        textDirection = if (ltr) TextDirection.Ltr else TextDirection.Rtl
    )
    // **ممنوع رقم يطلع بره خانته.** اللي كان بيحصل في صف ديسمبر: «خسارة 13,450» في
    // عمود بعرض ~٦٠dp، وCompose مابتقصّش الرسم على حدود التخطيط، فالكلمة والرقم كانوا
    // بيتفرشوا على الأعمدة اللي جنبهم — الأرقام التلاتة (20150 / 33600 / ربح) فوق بعض
    // (طلبه ٢٩/١٢). تلات حاجات مرة واحدة: `clipToBounds` كحد أدنى، ومحاذاة على حرف
    // الخانة في اتجاه القراءة، وتصغير الخط لحد ما الرقم يدخل — مش قصّه بنقط.
    BoxWithConstraints(Modifier.weight(weight).clipToBounds()) {
        val room = constraints.maxWidth
        val measurer = rememberTextMeasurer()
        val size = remember(text, room, style, measurer) { fitSize(measurer, text, style, room) }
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

/** أصغر مقاس خط بيدخل النص في عرض الخانة — بينزل نص نقطة لحد ٨، وبعدها بيقص. */
private fun fitSize(
    measurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    style: TextStyle,
    roomPx: Int
): androidx.compose.ui.unit.TextUnit {
    if (roomPx <= 0) return style.fontSize
    var sp = style.fontSize.value
    while (sp > 8f) {
        val w = measurer.measure(
            text = AnnotatedString(text),
            style = style.copy(fontSize = sp.sp),
            maxLines = 1,
            softWrap = false
        ).size.width
        if (w <= roomPx) break
        sp -= 0.5f
    }
    return sp.sp
}

// ---------- جدول المرضى في الفترة ----------

/**
 * «كل المرضى في الفترة» (SPEC 4.10): المريض / زيارات / قيمة الخدمات / دفع / الباقي،
 * والإجمالي في آخر صف. عمود «الباقي» رصيد الملف مش حساب الفترة — كان مكتوب في سطر
 * تحت الجدول، واتشال بقرار إسلام (28/12).
 */
@Composable
fun PatientsTable(table: PeriodPatientTable) {
    val p = LocalPalette.current
    val rows = table.rows
    if (rows.isEmpty()) {
        Text("مفيش مرضى في الفترة دي.", style = TextStyle(fontSize = TS.secondary, color = p.muted))
        return
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        HeadCell("المريض", 1.7f)
        HeadCell("زيارات", 0.65f)
        HeadCell("خدمات", 1f)
        HeadCell("دفع", 1f)
        HeadCell("الباقي", 1f)
    }
    HorizontalDivider(color = p.line)
    rows.forEachIndexed { i, r ->
        Row(
            Modifier.fillMaxWidth().padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                r.name,
                style = TextStyle(fontSize = TS.secondary, color = p.text),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1.7f)
            )
            NumCell(r.visits.toString(), 0.65f)
            NumCell(Money.numOf(r.charged), 1f)
            NumCell(Money.numOf(r.paid), 1f)
            NumCell(
                Money.numOf(r.balance),
                1f,
                color = if (r.balance > 0L) p.danger else p.text
            )
        }
        // فاصل رفيع بين صفوف المرضى — ومش بعد آخر صف، عشان مايبقاش خطين ورا بعض
        // قبل خط الإجمالي اللي تحت.
        if (i != rows.lastIndex) HorizontalDivider(color = p.line, thickness = 1.dp)
    }
    HorizontalDivider(color = p.line)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "الإجمالي",
            style = TextStyle(fontSize = TS.secondary, fontWeight = FontWeight.Bold, color = p.text),
            modifier = Modifier.weight(1.7f)
        )
        // الإجمالي محسوب في `Money.periodPatientTable` مش هنا (SPEC 5.1 / M13).
        NumCell(table.visits.toString(), 0.65f, color = p.text)
        NumCell(Money.numOf(table.charged), 1f, color = p.text)
        NumCell(Money.numOf(table.paid), 1f, color = p.text)
        NumCell(Money.numOf(table.balance), 1f, color = p.text)
    }
}

// ---------- مصروفات ومدفوعات الفترة ----------

/** مصروفات الفترة — الأحدث الأول، زي الصفحة. */
@Composable
fun PeriodExpenseList(expenses: List<Expense>) {
    val p = LocalPalette.current
    if (expenses.isEmpty()) {
        Text("مفيش مصروفات في الفترة دي.", style = TextStyle(fontSize = TS.secondary, color = p.muted))
        return
    }
    val rows = expenses.sortedByDescending { it.at }
    rows.forEachIndexed { i, e ->
        Row(
            Modifier.fillMaxWidth().padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    e.type,
                    style = TextStyle(fontSize = TS.secondary, color = p.text),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sub = buildList {
                    add(Fmt.date(e.at))
                    if (e.note.isNotBlank()) add(e.note)
                }.joinToString(" · ")
                Text(
                    sub,
                    style = TextStyle(fontSize = TS.meta, color = p.muted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val amount = Money.piastersOf(e.amount)
            Text(
                // مبلغ سالب (سجل قديم مكتوب غلط) بيتكتب «مردود X» مش «−X».
                if (amount < 0L) "مردود " + Money.textOf(-amount) else Money.textOf(amount),
                style = TextStyle(
                    fontSize = TS.secondary,
                    color = p.text,
                    textDirection = if (amount < 0L) TextDirection.Rtl else TextDirection.Ltr
                )
            )
        }
        // الخط الفاصل بين الصفوف: المدفوعات عندها واحد (`PaymentsScreen.kt:222`)
        // والمصروفات كانت من غيره، فالصفوف بتلزق في بعضها. مفيش خط تحت آخر صف.
        if (i != rows.lastIndex) HorizontalDivider(color = p.line, thickness = 1.dp)
    }
}

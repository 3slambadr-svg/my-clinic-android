package com.drbadr.myclinic.ui.patients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS

/**
 * حركة في كشف الحساب: التاريخ، البيان، المبلغ، والرصيد بعدها.
 *
 * [gross] و[discount] للزيارة بس: الصفحة بتحط تحت البيان سطر «الخدمات X − خصم Y»
 * (`led-sub` في app.js:2234) لما الزيارة عليها خصم، عشان تعرف الصافي ده جاي من إيه.
 */
class StatementRow(
    val at: java.time.Instant,
    val label: String,
    val amount: Double,
    val charge: Boolean,
    val after: Double,
    val gross: Double = 0.0,
    val discount: Double = 0.0
)

/**
 * كشف الحساب زي الصفحة: الزيارات بتحمّل، والمدفوعات والخصومات بتنزل، والرصيد
 * بيتحسب بعد كل سطر — «بيوريك فاضل كام بعد كل سطر». آخر ١٥ حركة بس هي اللي بتتعرض،
 * والأقدم بيتقال إنه موجود.
 */
fun statementRows(repo: ClinicRepo, patientId: String): List<StatementRow> {
    val moves = mutableListOf<Triple<java.time.Instant, Pair<String, Boolean>, Double>>()
    val visitExtra = HashMap<java.time.Instant, Pair<Double, Double>>()
    repo.visitsOf(patientId).forEach { v ->
        // بيان الزيارة في كشف الحساب = `recNames`: الأسماء بـ « + » (مش « · »)،
        // والتفصيل بالسعر تحتيه في سطر الخصم.
        val label = v.services.joinToString(" + ") { it.name }.ifBlank { "زيارة" }
        moves.add(Triple(v.at, label to true, v.priceOverride ?: v.total))
        visitExtra[v.at] = visitGross(v) to visitDiscount(v)
    }
    repo.paymentsOf(patientId).forEach { p ->
        val label = "دفعة · " + p.method.label
        moves.add(Triple(p.at, label to false, p.amount))
    }
    // الخصومات داخلة الحركات بتاريتها، بترتيب المستودع نفسه (تاريخ ثم createdAt) —
    // نفس ترتيب الصفحة، عشان «الرصيد بعدها» يطلع زي ورقه.
    // خصم تاريخه مش مفهوم مابيتشالش: `balance()` بيطرحه، فشيله كان بيخلّي آخر «الرصيد
    // بعدها» هنا مش هو رصيد الكارت. بيتحط ١٩٧٠ والسطر بيقول إن تاريخه مش مفهوم.
    repo.discountsOf(patientId).forEach { d ->
        val at = runCatching { java.time.Instant.parse(d.date) }.getOrNull()
            ?: runCatching { java.time.LocalDate.parse(d.date.take(10)).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant() }.getOrNull()
        val label = "خصم" + (if (d.note.isBlank()) "" else " · " + d.note)
        moves.add(Triple(
            at ?: java.time.Instant.EPOCH,
            (if (at == null) "$label · تاريخ مش مفهوم" else label) to false,
            d.amount
        ))
    }
    var running = 0.0
    return moves.sortedWith(compareBy({ it.first })).map { (at, pair, amount) ->
        running = Math.round((running + if (pair.second) amount else -amount) * 100.0) / 100.0
        val extra = if (pair.second) visitExtra[at] else null
        StatementRow(
            at, pair.first, amount, pair.second, running,
            gross = extra?.first ?: 0.0,
            discount = extra?.second ?: 0.0
        )
    }
}

/** المبلغ والوحدة: الوحدة أصغر وبـ muted، زي كروت الحسابات. */
@Composable
fun AmountText(amount: Double, charge: Boolean, bold: Boolean = false) {
    val p = LocalPalette.current
    val text = Fmt.money(Math.abs(amount))
    val unit = " ج.م"
    val number = if (text.endsWith(unit)) text.dropLast(unit.length) else text
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = (if (charge) "+" else "−") + number,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (charge) p.text else p.ok
        )
        Text(" ج.م", style = MaterialTheme.typography.labelSmall, color = p.muted)
    }
}

/**
 * كارت كشف الحساب: العنوان، بادج «عليه X»، الشرح، وجدول التاريخ · البيان · المبلغ ·
 * الرصيد بعدها. بيتنادى من الشاشة لما الحساب مسموح بس (صلاحية accounts).
 */
@Composable
fun PatientStatementCard(rows: List<StatementRow>, balance: Double) {
    val p = LocalPalette.current
    val shown = rows.takeLast(15)
    ClinicCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("كشف الحساب", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(
                // «عليه X» / «له X» / «مسدد» من `Money.owed` — نفس اللي كشف الحساب
                // التاني بيعمله. قبل كده الرصيد السالب (مريض دافع زيادة) كان بيتكتب
                // «مسدد»، يعني الشاشة بتقول للي دفع أكتر إنه خلص.
                text = Money.owedOf(Money.piastersOf(balance)),
                style = MaterialTheme.typography.labelSmall,
                color = if (balance > 0.001) p.danger else p.ok
            )
        }
        Text(
            "بيوريك فاضل كام بعد كل سطر",
            Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = p.muted
        )
        if (shown.isEmpty()) {
            Text(
                "مفيش حركة على الحساب لسه",
                Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = p.muted
            )
            return@ClinicCard
        }
        // رأس الجدول: التاريخ · البيان · المبلغ · الرصيد بعدها
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("التاريخ", Modifier.weight(0.9f), style = MaterialTheme.typography.labelSmall, color = p.muted)
            Text("البيان", Modifier.weight(1.8f), style = MaterialTheme.typography.labelSmall, color = p.muted)
            Text(
                "المبلغ", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall,
                color = p.muted, textAlign = TextAlign.End
            )
            Text(
                "الرصيد بعدها", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall,
                color = p.muted, textAlign = TextAlign.End
            )
        }
        shown.forEach { r ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    Fmt.date(r.at),
                    Modifier.weight(0.9f),
                    style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta)
                )
                Column(Modifier.weight(1.8f)) {
                    Text(r.label, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                    // سطر الخصم تحت البيان زي الصفحة: البنود إجماليها كام، والخصم كام
                    if (r.discount > 0.0) {
                        Text(
                            "الخدمات " + Fmt.money(r.gross) + " − خصم " + Fmt.money(r.discount),
                            style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                            color = p.muted
                        )
                    }
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    AmountText(r.amount, r.charge)
                }
                // الرصيد بعد كل سطر: بالسالب معناه «له»، وممنوع يطلع رقم من غير إشارة —
                // `Fmt.money` بياخد abs فكان 50 ليه و50 عليه بيقروا نفس الحاجة.
                Text(
                    Money.owedOf(Money.piastersOf(r.after)),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End
                )
            }
        }
        if (rows.size > shown.size) {
            Text(
                "آخر ${shown.size} حركة من ${rows.size}",
                Modifier.padding(top = 6.dp),
                style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                color = p.muted
            )
        }
    }
}

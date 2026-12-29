package com.drbadr.myclinic.ui.patients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS

/**
 * المبلغ والوحدة: الوحدة أصغر وبـ muted، زي كروت الحسابات.
 *
 * **مفيش + ولا − قبل المبلغ** (قاعدة الفلوس بالكلام): نوع السطر هو اللي بيقول
 * الاتجاه — زيارة بتحمّل، دفعة وخصم بينزلوا — واللون بيأكد. الشكل ده هو اللي
 * الصفحة بتعرضه، والاتنين لازم يقروا نفس الحاجة.
 */
@Composable
fun AmountText(amount: Double, charge: Boolean, bold: Boolean = false) {
    val p = LocalPalette.current
    val text = Fmt.money(Math.abs(amount))
    val unit = " ج.م"
    val number = if (text.endsWith(unit)) text.dropLast(unit.length) else text
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = number,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (charge) p.text else p.ok
        )
        Text(" ج.م", style = MaterialTheme.typography.labelSmall, color = p.muted)
    }
}

/**
 * كارت كشف الحساب: العنوان، بادج «عليه X»، وجدول **بعنوان يوم واحد** وتحته حركات اليوم
 * ده (البيان · المبلغ · الباقي)، بترتيبها الزمني — التاريخ مابيتكررش في كل سطر.
 * بيتنادى من الشاشة لما الحساب مسموح بس (صلاحية accounts).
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
        if (shown.isEmpty()) {
            Text(
                "مفيش حركة على الحساب لسه",
                Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = p.muted
            )
            return@ClinicCard
        }
        // **التاريخ مرة واحدة لكل يوم** (طلبه ٢٩/١٢): كان بيتكتب في أول كل سطر، فاليوم اللي
        // فيه زيارة ودفعة كان بيكرر نفس التاريخ مرتين أو تلاتة، وعمود التاريخ كان بياكل
        // عرض البيان. دلوقتي عنوان يوم واحد، وتحته حركات اليوم ده بترتيبها هي، ومفيش
        // عمود تاريخ خالص — العرض اللي كان فيه بقى للبيان.
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("البيان", Modifier.weight(2.6f), style = MaterialTheme.typography.labelSmall, color = p.muted)
            Text(
                "المبلغ", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall,
                color = p.muted, textAlign = TextAlign.End
            )
            // «الباقي» مش «الرصيد بعدها»: الدكتور طلب إن الدفع والخصم يقولوا دفع كام
            // والباقي كام — والكلمة في العنوان بتخلي السطر يقولها من غير رقمين مكررين.
            Text(
                "الباقي", Modifier.weight(1f), style = MaterialTheme.typography.labelSmall,
                color = p.muted, textAlign = TextAlign.End
            )
        }
        HorizontalDivider()
        // `groupBy` على النص المنسّق بتحافظ على ترتيب أول ظهور، والصفوف جاية بالترتيب
        // الزمني — فاليوم اللي بعد يوم، والحركة اللي بعد حركة، زي ما هما.
        shown.groupBy { Fmt.date(it.at) }.forEach { (day, dayRows) ->
            val dayDate = dayRows.first().at.atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            Text(
                day + " · " + Fmt.weekday(dayDate),
                Modifier.padding(top = 10.dp, bottom = 2.dp),
                style = androidx.compose.ui.text.TextStyle(
                    fontSize = TS.meta,
                    fontWeight = FontWeight.Bold,
                    color = p.text
                )
            )
            dayRows.forEach { r ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(2.6f)) {
                        Text(r.label, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                        // سطر الخصم تحت البيان زي الصفحة: البنود إجماليها كام، والخصم كام
                        if (r.discount > 0.0) {
                            Text(
                                "الخدمات " + Fmt.money(r.gross) + " بعد خصم " + Fmt.money(r.discount),
                                style = androidx.compose.ui.text.TextStyle(fontSize = TS.meta),
                                color = p.muted
                            )
                        }
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        AmountText(r.amount, r.charge)
                    }
                    // الباقي بعد كل سطر: بالسالب معناه «له»، وممنوع يطلع رقم من غير إشارة —
                    // `Fmt.money` بياخد abs فكان 50 ليه و50 عليه بيقروا نفس الحاجة.
                    Text(
                        Money.owedOf(Money.piastersOf(r.after)),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.End
                    )
                }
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

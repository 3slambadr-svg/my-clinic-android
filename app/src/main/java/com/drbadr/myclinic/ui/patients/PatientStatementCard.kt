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
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS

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

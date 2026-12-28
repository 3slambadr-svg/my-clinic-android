package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.couldNotRead

/**
 * كشف حساب المريض — SPEC 4.4.3 و5.2.
 *
 * آخر 15 سطر، كل سطر: التاريخ، البيان، المبلغ (+ للزيارة، − للدفع)، والرصيد بعدها.
 * الرصيد بيتكتب «عليه X» / «له X» / «مسدد» — ممنوع «−X» في أي مكان.
 * مجموع الحركات = آخر رصيد في الكشف = الرصيد في كارت ملف المريض، والاتنين من `Money`.
 */
@Composable
fun PatientStatement(state: AppState, patientId: String, modifier: Modifier = Modifier) {
    Card(
        modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text("كشف الحساب", style = MaterialTheme.typography.titleMedium)

            if (!state.identity.can("accounts")) {
                Text(
                    "كشف الحساب محتاج صلاحية «الحسابات». الحساب بيتسجل عند المدير.",
                    style = MaterialTheme.typography.bodyLarge
                )
                return@Column
            }
            if (!state.repo.isReady()) {
                Text("بيتحمّل", style = MaterialTheme.typography.bodyLarge)
                return@Column
            }
            // ملف مريض فاضي بسبب إننا ماقرأناش مش بسبب إنه مفيش حركة — الفرق ده
            // هو اللي بيمنع الدكتور إنه يسجل دفعة تاني على حساب شايفه صفر.
            if (state.repo.couldNotRead()) {
                Text(
                    "مفيش نت ومفيش حاجة محفوظة على التليفون — مش قادر أقرا الملف.",
                    style = MaterialTheme.typography.bodyLarge
                )
                return@Column
            }

            val money = Money(state.repo)
            val lines = money.statement(patientId, 15)
            val balance = money.balance(patientId)

            if (lines.isEmpty()) {
                Text("مفيش حركات على الحساب لسه", style = MaterialTheme.typography.bodyLarge)
            } else {
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    // 88+96+96 كانت بتسيب ~72dp للبيان على شاشة 384dp، فالسطر ينكسر حرفين
                    // حرفين. الأعمدة الرقمية بتاخد وزن أصغر والبيان بياخد الباقي.
                    Text("التاريخ", Modifier.weight(1.1f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("البيان", Modifier.weight(2.4f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("المبلغ", Modifier.weight(1.2f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("الرصيد", Modifier.weight(1.2f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider()
                lines.forEach { line ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(Fmt.date(line.at), Modifier.weight(1.1f), style = MaterialTheme.typography.bodyMedium)
                        Text(line.text, Modifier.weight(2.4f), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            // نوع السطر هو اللي بيقول الاتجاه (زيارة بتحمّل، دفعة/خصم بينزلوا)
                            // واللون بيأكد — مفيش «+» ولا «−» قبل المبلغ.
                            money.text(line.amount),
                            Modifier.weight(1.2f),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (line.charge) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
                        )
                        Text(money.owed(line.after), Modifier.weight(1.2f), style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("الرصيد", style = MaterialTheme.typography.titleMedium)
                Text(money.owed(balance), style = MaterialTheme.typography.titleMedium)
            }
            Text(
                "آخر 15 حركة. مجموع الحركات = الرصيد اللي فوق.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

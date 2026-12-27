package com.drbadr.myclinic.ui.patients

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Fmt

/** مربع فلوس: عنوان صغير، رقم كبير، وسطر تحت. الخلفية بتتلوّن بحالة الرقم. */
@Composable
fun MoneyTile(
    label: String,
    value: String,
    hint: String,
    tone: TileTone,
    modifier: Modifier = Modifier
) {
    Card(modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.titleMedium,
                color = if (tone == TileTone.DANGER) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface
            )
            Text(
                hint,
                Modifier.padding(top = 1.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start
            )
        }
    }
    // خلفية المربع بتتلوّن لما الشل يوفّر توكنز الحالة؛ دلوقتي الكارت بياخد سطحه من الثيم
}

enum class TileTone { PLAIN, OK, WARN, DANGER }

/** المربعات التلاتة بترتيب الصفحة: الحالية، متأخر من قبل، المتبقي عليه (بعرض السطر). */
@Composable
fun PatientMoneyTiles(money: PatientMoney) {
    val due = money.balance > 0.001
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MoneyTile(
            label = "خدمات الزيارة الحالية",
            value = Fmt.money(money.currentVisitNet),
            hint = money.currentVisitDate?.let { Fmt.date(it) } ?: "مفيش زيارة",
            tone = TileTone.PLAIN,
            modifier = Modifier.weight(1f)
        )
        MoneyTile(
            label = "متأخر من قبل",
            value = if (money.carried > 0.001) Fmt.money(money.carried) else "مفيش",
            hint = if (money.carried > 0.001) "باقي من زيارات قديمة" else "القديم كله متسدد",
            tone = if (money.carried > 0.001) TileTone.WARN else TileTone.OK,
            modifier = Modifier.weight(1f)
        )
    }
    Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        MoneyTile(
            label = if (money.balance >= 0.0) "المتبقي عليه" else "رصيد له",
            value = Fmt.money(Math.abs(money.balance)),
            // مريض دافع زيادة ليه «رصيد له»، واللمسة اللي تحته كانت بتقول «مسدد» —
            // يعني الشاشة تقول له في سطرين حاجتين مختلفتين. دلوقتي كل حالة ليها كلمة.
            hint = when {
                due -> "مطلوب تحصيله"
                money.balance < -0.001 -> "دفع زيادة"
                else -> "مسدد"
            },
            tone = if (due) TileTone.DANGER else TileTone.PLAIN
        )
    }
}

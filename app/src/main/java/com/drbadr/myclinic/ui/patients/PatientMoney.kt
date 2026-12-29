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

/** القيمة اللي معناها «مفيش حاجة»: مابيتكتبش تحتها كلام. */
private const val NOTHING = "مفيش"

/**
 * سطر الشرح اللي بيتعرض فعلاً. قاعدة واحدة لكل الخانات بدل شرط في كل كارت على حدة:
 * لو القيمة نفسها «مفيش»، مفيش سطر تحتها. الكلام اللي بيفضل هو اللي بيشرح رقم
 * («باقي من زيارات قديمة» جنب ٥٠٠)، مش اللي بيكرر كلمة.
 */
internal fun hintText(value: String, hint: String): String =
    if (value.trim() == NOTHING) "" else hint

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
            // قاعدة واحدة لكل الخانات: لو الرقم اللي بيتعرض هو «مفيش»، مفيش كلام
            // تحته خالص — «مفيش» + سطر بيقول نفس المعنى هي الكلمة مرتين.
            // والسطر بيتشال مش بيتسيب فاضي، عشان الخانة تقصر ومايفضلش فراغ تحتها.
            val shownHint = hintText(value, hint)
            if (shownHint.isNotBlank()) {
                Text(
                    shownHint,
                    Modifier.padding(top = 1.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
    // خلفية المربع بتتلوّن لما الشل يوفّر توكنز الحالة؛ دلوقتي الكارت بياخد سطحه من الثيم
}

enum class TileTone { PLAIN, OK, WARN, DANGER }

/**
 * المربعات التلاتة بترتيب الصفحة: الحالية، متأخر من قبل، إجمالي المبلغ على المريض
 * (بعرض السطر). التالتة هي مجموع الاتنين اللي فوق بعد المدفوعات والخصومات — اسم
 * ورقم بس، من غير سطر تحته.
 */
@Composable
fun PatientMoneyTiles(money: PatientMoney) {
    val due = money.balance > 0.001
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MoneyTile(
            // **العنوان بيقول اللي جواه.** الرقم ده `currentVisitNet` (الصافي بعد الخصم)،
            // مش مجموع الخدمات — والعنوان القديم كان بيقول «خدمات».
            label = "صافي الزيارة الحالية",
            // مريض ماعملش زيارة: الخانة بتقول «مفيش»، مش «0» ولا «مفيش زيارة» تحتها.
            value = if (money.hasVisits) Fmt.money(money.currentVisitNet) else NOTHING,
            hint = money.currentVisitDate?.let { Fmt.date(it) } ?: "مفيش زيارة",
            tone = TileTone.PLAIN,
            modifier = Modifier.weight(1f)
        )
        MoneyTile(
            label = "متأخر من قبل",
            value = if (money.carried > 0.001) Fmt.money(money.carried) else NOTHING,
            // السطر بيفضل لما يكون فيه رقم بيشرحه، وبيتشال لوحده لما القيمة «مفيش».
            hint = if (money.carried > 0.001) "باقي من زيارات قديمة" else "القديم كله متسدد",
            tone = if (money.carried > 0.001) TileTone.WARN else TileTone.OK,
            modifier = Modifier.weight(1f)
        )
    }
    Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        MoneyTile(
            // الاسم اللي بيتطلب بيه الرقم: «إجمالي المبلغ على المريض» — والرقم هو رصيد
            // الملف كله (الزيارة الحالية + اللي متأخر من قبل − المدفوع والخصم)، مش
            // الزيارة الحالية لوحدها. اسم ورقم بس، زي التلاتة اللي جنبه.
            label = if (money.balancePiasters >= 0L) "إجمالي المبلغ على المريض" else "رصيد له",
            value = totalValueText(money),
            hint = "",
            tone = if (due) TileTone.DANGER else TileTone.PLAIN
        )
    }
}

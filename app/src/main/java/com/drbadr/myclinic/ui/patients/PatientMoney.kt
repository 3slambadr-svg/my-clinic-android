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
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Visit

/**
 * أرقام ملف المريض — نفس تعريفات الصفحة (`app.js` 1552-1562، 2171-2193) حرفيًا،
 * مش استنتاج من عندنا. الفرق بين تعريف و«اللي يشبهه» هو إن رقمه يختلف عن ورقه.
 */
class PatientMoney(
    val currentVisitNet: Double,
    val currentVisitDate: java.time.Instant?,
    val carried: Double,
    val balance: Double,
    /** false لما القراءة لسه ناقصة — بنعرض فراغ مش رقم من نصف بيانات. */
    val ready: Boolean
) {
    val hasVisits: Boolean get() = currentVisitDate != null
}

/** مجموع بنود الزيارة قبل خصمها (recGross). */
private fun recGross(v: Visit): Double = v.services.sumOf { it.price * it.qty }

/** خصم الزيارة: خصمها المسجّل، أو الفرق بين بنودها وسعرها المخزّن (recDiscount). */
private fun recDiscount(v: Visit): Double {
    if (v.discount > 0.0) return v.discount
    val gross = recGross(v)
    val price = v.priceOverride ?: (gross - v.discount)
    val diff = gross - price
    return if (diff > 0.001) diff else 0.0
}

private fun r2(v: Double): Double = Math.round(v * 100.0) / 100.0

/**
 * بنود الزيارة زي `recItems` في الصفحة (app.js:3490): الاسم وسعره، من غير أي جمع.
 * الاسم الفاضي بيطلع «خدمة» — نفس اللي `recItemsHTML` بيعمله.
 */
fun visitItems(v: Visit): List<Pair<String, Double>> =
    v.services.map { (it.name.trim().ifBlank { "خدمة" }) to it.price }

/** مجموع بنود الزيارة قبل خصمها — `recGross`. */
fun visitGross(v: Visit): Double = recGross(v)

/** خصم الزيارة — `recDiscount`: المسجّل، أو الفرق بين بنودها وسعرها المخزّن. */
fun visitDiscount(v: Visit): Double = recDiscount(v)

/**
 * charges = مجموع `price` المخزّن على كل زيارة (مش مجموع بنودها).
 * paid = مجموع المدفوعات. fileDisc = خصومات الملف (خصم الزيارة مش منها).
 * bal = charges − paid − fileDisc.
 * curNet = بنود آخر زيارة − خصمها، والمدفوعات مش داخلة فيها.
 * olderNet = charges − curNet، والمدفوعات بتتخصم من الأقدم للأحدث،
 * فاللي بيفضل من القديم هو carried، محصور بين صفر والرصيد الكلي.
 */
fun patientMoney(repo: ClinicRepo, patientId: String): PatientMoney {
    val visits = repo.visitsOf(patientId).sortedBy { it.at }
    val charges = r2(visits.sumOf { it.priceOverride ?: it.total })
    val paid = r2(repo.paymentsOf(patientId).sumOf { it.amount })
    val fileDisc = r2(repo.discountsOf(patientId).sumOf { it.amount })
    val bal = r2(charges - paid - fileDisc)
    val cur = visits.lastOrNull()
    val curNet = if (cur == null) 0.0 else r2(recGross(cur) - recDiscount(cur))
    val olderNet = r2(charges - curNet)
    val carried = maxOf(0.0, minOf(bal, r2(olderNet - paid)))
    return PatientMoney(
        currentVisitNet = curNet,
        currentVisitDate = cur?.at,
        carried = carried,
        balance = bal,
        ready = true
    )
}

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

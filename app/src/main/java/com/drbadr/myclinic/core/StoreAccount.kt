package com.drbadr.myclinic.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * مصروف على حساب استور — «مصروف اليوم» بيتجمع من هنا.
 *
 * **ليه حقل على الاستور مش مجموعة جديدة:** قواعد فايربيز بتسمح بالكتابة في `stores`
 * لمن عنده صلاحية «المصروفات»، ومفيش مجموعة اسمها مصروفات الاستور مسموحة — مجموعة
 * جديدة كانت هتحتاج تعديل في `firestore.rules`، وده ملف ممنوع نلمسه. فالمصروفات
 * بتتخزن مصفوفة `buys` جوّه مستند الاستور نفسه.
 *
 * **وممنوع يتعدّد:** المصروف بيتكتب هنا وبس. مش بيتعمل له صف في «المصروفات»، ودفعة
 * الاستور هي الوحيدة اللي بتعمل مصروف (لأنها فلوس خارجة فعلًا).
 */
data class StoreBuy(
    val id: String,
    val amount: Double,
    val at: Instant
)

/**
 * أرقام كارت الاستور الخمسة — **بحساب اليوم** (تصحيح الدكتور ٣١/١٢ ٦:٥٤):
 *
 *  - [carried] «كان عليا»: الرصيد اللي فضل من قبل **بعد آخر دفعة**، وبيتجدد كل يوم —
 *    مش رقم الافتتاح المدفون. في مثاله: ٣١٣٥ − ٣٠٠٠ = ١٣٥.
 *  - [today] «مصروف اليوم»: مصروفات النهاردة بس، وبتتجمع على بعضها.
 *  - [total] «الإجمالي» = كان عليا + مصروف اليوم (٦٣٥).
 *  - [paid] «دفعت»: المدفوع **النهاردة** بس — عشان مايتخصمش مرتين.
 *  - [left] «يتبقى» = الإجمالي − دفعت.
 *
 * وأول ما اليوم يخلص: بكرة «كان عليا» = «يتبقى» بتاع النهاردة، ومصروف اليوم ودفعت
 * يبدأوا من صفر. ده معنى «الرصيد بيرحّل».
 *
 * كل الحساب بالقروش (`Money.piastersOf`) مش بـ`Double`.
 */
data class StoreTotals(
    val carried: Double,
    val today: Double,
    val total: Double,
    val paid: Double,
    val left: Double
)

object StoreAccount {

    /**
     * الحساب ليوم واحد. [opening] رقم الافتتاح المحفوظ على الاستور، و[buys] و[paid]
     * كلهم بتاريخهم — الأرقام بتتقسّم على «قبل النهاردة» و«النهاردة».
     *
     * مصروف أو دفعة بتاريخ بعد النهاردة مش بيتحسبوا في كارت النهاردة: دول بتوع يومهم.
     */
    fun of(
        opening: Double,
        buys: List<StoreBuy>,
        paid: List<Pair<Double, Instant>>,
        zone: ZoneId = ZoneId.systemDefault(),
        today: LocalDate = LocalDate.now(zone)
    ): StoreTotals {
        fun day(t: Instant): LocalDate = t.atZone(zone).toLocalDate()

        val openingP = Money.piastersOf(opening)
        var beforeP = 0L          // مصروفات قبل النهاردة
        var todayP = 0L           // مصروفات النهاردة
        for (b in buys) {
            val p = Money.piastersOf(b.amount)
            val d = day(b.at)
            when {
                d.isBefore(today) -> beforeP += p
                d.isEqual(today) -> todayP += p
                else -> Unit        // بكرة مش بتاع النهاردة
            }
        }
        var paidBeforeP = 0L
        var paidTodayP = 0L
        for ((amount, at) in paid) {
            val p = Money.piastersOf(amount)
            val d = day(at)
            when {
                d.isBefore(today) -> paidBeforeP += p
                d.isEqual(today) -> paidTodayP += p
                else -> Unit
            }
        }
        val carriedP = openingP + beforeP - paidBeforeP
        val totalP = carriedP + todayP
        return StoreTotals(
            carried = carriedP / 100.0,
            today = todayP / 100.0,
            total = totalP / 100.0,
            paid = paidTodayP / 100.0,
            left = (totalP - paidTodayP) / 100.0
        )
    }
}

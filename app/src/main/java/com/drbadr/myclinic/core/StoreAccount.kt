package com.drbadr.myclinic.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * مصروف على حساب استور — «مصروف اليوم» بيتجمع من هنا، والرصيد بيرحّل بيه.
 *
 * **ليه حقل على الاستور مش مجموعة جديدة:** قواعد فايربيز بتسمح بالكتابة في `stores`
 * لمن عنده صلاحية «المصروفات»، ومفيش مجموعة اسمها مصروفات الاستور مسموحة — مجموعة
 * جديدة كانت هتحتاج تعديل في `firestore.rules`، وده ملف ممنوع نلمسه. فالمصروفات
 * بتتخزن مصفوفة `buys` جوّه مستند الاستور نفسه.
 *
 * **وممنوع يتعدّد:** المصروف بيتكتب هنا وبس. مش بيتعمل له صف في «المصروفات»، ودفعة
 * الاستور هي الوحيدة اللي بتعمل مصروف (لأنها فلوس خارجة فعلًا). لو الدكتور سجّل
 * مصروف بنفسه في «المصروفات» كمان، الرصيد مابيقراش «المصروفات» أصلًا، فمفيش عدّ
 * مرتين (طلب الدكتور ٣١/١٢ ٦:٤٩).
 */
data class StoreBuy(
    val id: String,
    val amount: Double,
    val at: Instant
)

/**
 * أرقام كارت الاستور الخمسة: «كان عليا / مصروف اليوم / الإجمالي / دفعت / يتبقى».
 *
 * كل الحساب بالقروش (`Money.piastersOf`) مش بـ`Double`، عشان ٣١٣٥ + ٥٠٠ تطلع ٣٦٣٥
 * بالظبط مش ٣٦٣٥.٠٠٠٠٠٠١.
 */
data class StoreTotals(
    /** «كان عليا» — الرصيد اللي كان على الدكتور وقت ما الاستور اتضاف. */
    val opening: Double,
    /** «مصروف اليوم» — مصروفات النهاردة بس. */
    val today: Double,
    /** «الإجمالي» — كان عليا + كل المصروفات المرحّلة (ومصروف اليوم جزء منها). */
    val total: Double,
    /** «دفعت» — مجموع دفعات الاستور. */
    val paid: Double,
    /** «يتبقى» — الإجمالي − دفعت. سالب = دفع زيادة. */
    val left: Double
)

object StoreAccount {

    /**
     * الحساب ماشي يوم بيوم: الرصيد المتبقي بيفضل، مصروف كل يوم بيتضاف عليه، والدفعات
     * بتنخص منه. يعني «الإجمالي» = كان عليا + مجموع **كل** المصروفات لحد النهاردة،
     * و«مصروف اليوم» هو الجزء اللي تاريخه النهاردة.
     *
     * في أول يوم الاتنين بيتساووا (٣١٣٥ + ٥٠٠ = ٣٦٣٥)، وبعدها الإجمالي بيكبر ومصروف
     * اليوم بيفضل بتاع النهاردة بس — وده الفرق بين «رحّل» و«بدأ من الأول كل يوم».
     */
    fun of(
        opening: Double,
        buys: List<StoreBuy>,
        paid: Double,
        zone: ZoneId = ZoneId.systemDefault(),
        today: LocalDate = LocalDate.now(zone)
    ): StoreTotals {
        val openingP = Money.piastersOf(opening)
        val paidP = Money.piastersOf(paid)
        var allP = 0L
        var todayP = 0L
        for (b in buys) {
            val p = Money.piastersOf(b.amount)
            allP += p
            val day = b.at.atZone(zone).toLocalDate()
            if (day == today) todayP += p
        }
        val totalP = openingP + allP
        return StoreTotals(
            opening = openingP / 100.0,
            today = todayP / 100.0,
            total = totalP / 100.0,
            paid = paidP / 100.0,
            left = (totalP - paidP) / 100.0
        )
    }
}

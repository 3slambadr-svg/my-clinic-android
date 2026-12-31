package com.drbadr.myclinic

import com.drbadr.myclinic.core.StoreAccount
import com.drbadr.myclinic.core.StoreBuy
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * حساب كارت الاستور الخمسة أرقام **بحساب اليوم** (تصحيح الدكتور ٣١/١٢ ٦:٥٤):
 *
 *  - «كان عليا» = الرصيد اللي فضل من قبل بعد آخر دفعة، وبيتجدد كل يوم.
 *  - «مصروف اليوم» = مصروفات النهاردة، بتتجمع.
 *  - «الإجمالي» = كان عليا + مصروف اليوم.
 *  - «دفعت» = المدفوع النهاردة بس.
 *  - «يتبقى» = الإجمالي − دفعت. وبكرة «كان عليا» = «يتبقى» بتاع النهاردة.
 *
 * الحساب دالة نقية، فبيتفحص على الـJVM من غير جهاز. الشاشة بتعرض نفس الأرقام من
 * نفس الدالة — مفيش حساب تاني في الـComposable.
 */
class StoreAccountTest {

    private val zone = ZoneId.of("Africa/Cairo")
    private val today = LocalDate.of(2026, 12, 31)

    private fun at(y: Int, m: Int, d: Int, h: Int = 12): Instant =
        LocalDate.of(y, m, d).atTime(h, 0).atZone(zone).toInstant()

    private fun pay(v: Double, t: Instant) = v to t

    /**
     * مثال الدكتور بالحرف، اليوم اللي بعد الدفعة: كان عليا 3135، دفع 3000 قبل النهاردة،
     * فـ«كان عليا» النهاردة = **135** (مش 3135). مصروف النهاردة 500 → الإجمالي 635،
     * مدفوع النهاردة 0 → يتبقى 635.
     */
    @Test
    fun the_doctor_example_after_the_earlier_payment() {
        val t = StoreAccount.of(
            opening = 3135.0,
            buys = listOf(StoreBuy("b1", 500.0, at(2026, 12, 31))),
            paid = listOf(pay(3000.0, at(2026, 12, 28))),
            zone = zone, today = today
        )
        assertEquals(135.0, t.carried, 0.001)
        assertEquals(500.0, t.today, 0.001)
        assertEquals(635.0, t.total, 0.001)
        assertEquals(0.0, t.paid, 0.001)
        assertEquals(635.0, t.left, 0.001)
    }

    /** وبعد ما يدفع الـ635 النهاردة: «دفعت» 635، «يتبقى» 0، و«كان عليا» زي ما هي 135. */
    @Test
    fun paying_today_lowers_what_is_left_not_what_was_carried() {
        val t = StoreAccount.of(
            opening = 3135.0,
            buys = listOf(StoreBuy("b1", 500.0, at(2026, 12, 31))),
            paid = listOf(pay(3000.0, at(2026, 12, 28)), pay(635.0, at(2026, 12, 31))),
            zone = zone, today = today
        )
        assertEquals(135.0, t.carried, 0.001)
        assertEquals(500.0, t.today, 0.001)
        assertEquals(635.0, t.total, 0.001)
        assertEquals(635.0, t.paid, 0.001)
        assertEquals(0.0, t.left, 0.001)
    }

    /** وبكرة: «كان عليا» = «يتبقى» بتاع النهاردة (0)، ومصروف اليوم ودفعت بيبدأوا من صفر. */
    @Test
    fun the_next_day_starts_from_the_left_over() {
        val t = StoreAccount.of(
            opening = 3135.0,
            buys = listOf(StoreBuy("b1", 500.0, at(2026, 12, 31))),
            paid = listOf(pay(3000.0, at(2026, 12, 28)), pay(635.0, at(2026, 12, 31))),
            zone = zone, today = LocalDate.of(2027, 1, 1)
        )
        assertEquals(0.0, t.carried, 0.001)
        assertEquals(0.0, t.today, 0.001)
        assertEquals(0.0, t.total, 0.001)
        assertEquals(0.0, t.paid, 0.001)
        assertEquals(0.0, t.left, 0.001)
    }

    /** الرصيد بيرحّل: مصروف أمس بيدخل في «كان عليا» النهاردة، ومصروف النهاردة لوحده. */
    @Test
    fun yesterday_carries_into_what_was_owed() {
        val t = StoreAccount.of(
            opening = 3135.0,
            buys = listOf(
                StoreBuy("b1", 500.0, at(2026, 12, 30)),
                StoreBuy("b2", 200.0, at(2026, 12, 31))
            ),
            paid = listOf(pay(3000.0, at(2026, 12, 28))),
            zone = zone, today = today
        )
        assertEquals(635.0, t.carried, 0.001)   // 3135 + 500 − 3000
        assertEquals(200.0, t.today, 0.001)
        assertEquals(835.0, t.total, 0.001)
        assertEquals(835.0, t.left, 0.001)
    }

    /** كذا مصروف في نفس اليوم بيتجموعوا. */
    @Test
    fun every_purchase_today_adds_up() {
        val t = StoreAccount.of(
            opening = 0.0,
            buys = listOf(
                StoreBuy("b1", 100.0, at(2026, 12, 31, 9)),
                StoreBuy("b2", 250.5, at(2026, 12, 31, 14)),
                StoreBuy("b3", 49.5, at(2026, 12, 31, 20))
            ),
            paid = emptyList(),
            zone = zone, today = today
        )
        assertEquals(400.0, t.today, 0.001)
        assertEquals(400.0, t.total, 0.001)
    }

    /** القروش: ١٠٠.١٠ + ٢٠٠.٢٠ لازم تطلع ٣٠٠.٣٠ بالظبط، مش ٣٠٠.٢٩٩٩٩. */
    @Test
    fun piasters_do_not_drift() {
        val t = StoreAccount.of(
            opening = 0.1,
            buys = listOf(StoreBuy("b1", 200.20, at(2026, 12, 31))),
            paid = emptyList(),
            zone = zone, today = today
        )
        assertEquals(200.30, t.total, 0.0001)
    }

    /** الدفع الزيادة بيفضل سالب في الحساب، والشاشة هي اللي بتكتبه «دفعت زيادة». */
    @Test
    fun overpaying_stays_negative() {
        val t = StoreAccount.of(
            opening = 1000.0, buys = emptyList(), paid = listOf(pay(1200.0, at(2026, 12, 31))),
            zone = zone, today = today
        )
        assertEquals(-200.0, t.left, 0.001)
    }

    /** مصروف أو دفعة بتاريخ بعد النهاردة مش بتوع كارت النهاردة. */
    @Test
    fun tomorrow_is_not_todays_business() {
        val t = StoreAccount.of(
            opening = 100.0,
            buys = listOf(StoreBuy("b1", 50.0, at(2027, 1, 1))),
            paid = listOf(pay(10.0, at(2027, 1, 1))),
            zone = zone, today = today
        )
        assertEquals(100.0, t.carried, 0.001)
        assertEquals(0.0, t.today, 0.001)
        assertEquals(100.0, t.left, 0.001)
    }

    /**
     * **مفيش عدّ مرتين:** الحساب بيقرا مصروفات الاستور ودفعاته بس. مصروف في
     * «المصروفات» مش بيدخل هنا، حتى لو نفس المبلغ — `StoreAccount` مابتعرفش
     * «المصروفات» من الأصل، فالإدخال الوحيد اللي بيغيّر الرقم هو `buys` و`paid`.
     */
    @Test
    fun the_balance_reads_only_the_stores_own_records() {
        val without = StoreAccount.of(3135.0, emptyList(), emptyList(), zone, today)
        assertEquals(3135.0, without.left, 0.001)
        val withOne = StoreAccount.of(
            3135.0, listOf(StoreBuy("b1", 500.0, at(2026, 12, 31))), emptyList(), zone, today
        )
        assertEquals(3635.0, withOne.left, 0.001)
    }
}

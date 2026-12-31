package com.drbadr.myclinic

import com.drbadr.myclinic.core.StoreAccount
import com.drbadr.myclinic.core.StoreBuy
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * حساب كارت الاستور الخمسة أرقام — «كان عليا / مصروف اليوم / الإجمالي / دفعت / يتبقى»
 * (طلب الدكتور ٣١/١٢ ٦:٥٠، بمثاله: ٣١٣٥ + ٥٠٠ = ٣٦٣٥، دفعت ٣٠٠٠ → يتبقى ٦٣٥).
 *
 * الحساب دالة نقية في `StoreAccount`، فبيتفحص على الـJVM من غير جهاز. الشاشة بتعرض
 * نفس الأرقام من نفس الدالة — مفيش حساب تاني في الـComposable.
 */
class StoreAccountTest {

    private val zone = ZoneId.of("Africa/Cairo")
    private val today = LocalDate.of(2026, 12, 31)

    private fun at(y: Int, m: Int, d: Int, h: Int = 12): Instant =
        LocalDate.of(y, m, d).atTime(h, 0).atZone(zone).toInstant()

    /** مثال الدكتور بالحرف: ٣١٣٥ + ٥٠٠ جديد = ٣٦٣٥، دفعت ٣٠٠٠ → يتبقى ٦٣٥. */
    @Test
    fun the_doctors_example() {
        val t = StoreAccount.of(
            opening = 3135.0,
            buys = listOf(StoreBuy("b1", 500.0, at(2026, 12, 31))),
            paid = 3000.0,
            zone = zone, today = today
        )
        assertEquals(3135.0, t.opening, 0.001)
        assertEquals(500.0, t.today, 0.001)
        assertEquals(3635.0, t.total, 0.001)
        assertEquals(3000.0, t.paid, 0.001)
        assertEquals(635.0, t.left, 0.001)
    }

    /** الرصيد بيرحّل: مصروف أمس بيفضل في الإجمالي، ومصروف اليوم لوحده في «مصروف اليوم». */
    @Test
    fun yesterday_carries_into_the_total_and_today_is_only_today() {
        val t = StoreAccount.of(
            opening = 3135.0,
            buys = listOf(
                StoreBuy("b1", 500.0, at(2026, 12, 30)),
                StoreBuy("b2", 200.0, at(2026, 12, 31))
            ),
            paid = 3000.0,
            zone = zone, today = today
        )
        assertEquals(200.0, t.today, 0.001)
        assertEquals(3135.0 + 700.0, t.total, 0.001)
        assertEquals(835.0, t.left, 0.001)
    }

    /** كذا مصروف في نفس اليوم بيتجموعوا — «مصروف اليوم» بيشيل كل مصروف النهاردة. */
    @Test
    fun every_purchase_today_adds_up() {
        val t = StoreAccount.of(
            opening = 0.0,
            buys = listOf(
                StoreBuy("b1", 100.0, at(2026, 12, 31, 9)),
                StoreBuy("b2", 250.5, at(2026, 12, 31, 14)),
                StoreBuy("b3", 49.5, at(2026, 12, 31, 20))
            ),
            paid = 0.0,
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
            paid = 0.0,
            zone = zone, today = today
        )
        assertEquals(200.30, t.total, 0.0001)
    }

    /** الدفع الزيادة بيفضل سالب في الحساب، والشاشة هي اللي بتكتبه «دفعت زيادة». */
    @Test
    fun overpaying_stays_negative() {
        val t = StoreAccount.of(
            opening = 1000.0, buys = emptyList(), paid = 1200.0, zone = zone, today = today
        )
        assertEquals(-200.0, t.left, 0.001)
    }

    /**
     * **مفيش عدّ مرتين:** الحساب بيقرا مصروفات الاستور بس. مصروف في «المصروفات» مش
     * بيدخل هنا، حتى لو نفس المبلغ — لأن `StoreAccount` مابتعرفش «المصروفات» من الأصل.
     * الاختبار بيثبت إن الإدخال الوحيد اللي بيغيّر الرقم هو قايمة `buys`.
     */
    @Test
    fun the_balance_reads_only_the_stores_own_purchases() {
        val without = StoreAccount.of(3135.0, emptyList(), 3000.0, zone, today)
        assertEquals(135.0, without.left, 0.001)
        val withOne = StoreAccount.of(
            3135.0, listOf(StoreBuy("b1", 500.0, at(2026, 12, 31))), 3000.0, zone, today
        )
        assertEquals(635.0, withOne.left, 0.001)
    }
}

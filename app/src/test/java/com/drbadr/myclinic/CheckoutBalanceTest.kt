package com.drbadr.myclinic

import com.drbadr.myclinic.core.balanceAfter
import com.drbadr.myclinic.core.checkoutWrite
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * حساب شاشة الحساب: عليه من قبل + الخدمة − الخصم − المدفوع.
 *
 * الدكتور ٣٠/١٢: «في واحد دخل وكان المفروض يدفع فلوس، مش ظاهر لي عليه فلوس كم…
 * حطيت الفلوس اللي دفعها، وعملت له خصم ١٠٠ — اللي حطيتهم انحسبوا، بس الخصم ما اتحسبش».
 * التست ده بيثبّت الحساب بالحرف اللي طلبه:
 * **عليه ٥٠٠، خدمة ٢٠٠، خصم ١٠٠، دفع ١٠٠ → لسه عليه ٥٠٠.**
 */
class CheckoutBalanceTest {

    @Test
    fun the_doctor_s_example_adds_up() {
        // المطلوب على الخدمة: ٢٠٠ − خصم ١٠٠ = ١٠٠
        val w = checkoutWrite(price = 100.0, discount = 100.0, serviceGross = 200.0)
        assertEquals("الصافي بعد الخصم", 100.0, w.net, 0.001)
        // الرصيد: ٥٠٠ عليه + ١٠٠ مطلوب − ١٠٠ مدفوع = ٥٠٠
        assertEquals(
            "الباقي بعد الدفعة",
            500_00L,
            balanceAfter(before = 500_00L, charge = w.net, paid = 100.0)
        )
    }

    @Test
    fun a_discount_reduces_the_balance_not_the_payment() {
        val withDiscount = balanceAfter(0L, charge = 100.0, paid = 0.0)
        val withoutDiscount = balanceAfter(0L, charge = 200.0, paid = 0.0)
        assertEquals("الخصم بينزّل اللي عليه", 100_00L, withDiscount)
        assertEquals(200_00L, withoutDiscount)
    }

    @Test
    fun a_follow_up_with_no_price_puts_the_discount_on_the_account() {
        // حجز متابعة ماسعّرهاش حد: خانة السعر فاضية (٠)، الدكتور كتب خصم ١٠٠.
        // قبل الإصلاح: gross = p + d = ١٠٠، فالخصم كله جوّه زيارة قيمتها صفر → ضاع.
        // بعده: مفيش خدمة تتسعّر، فالخصم ١٠٠ على **حساب المريض**.
        val w = checkoutWrite(price = 0.0, discount = 100.0, serviceGross = 0.0)
        assertEquals("مفيش خصم زيارة على زيارة صفر", 0.0, w.visitDiscount, 0.001)
        assertEquals("صافي الزيارة صفر", 0.0, w.net, 0.001)
        assertEquals("الخصم كله على الحساب", 100.0, w.accountDiscount, 0.001)

        // وعليه ٥٠٠ من قبل، دفع ١٠٠، خصم ١٠٠ → لسه عليه ٣٠٠ (مش ٤٠٠).
        val after = balanceAfter(before = 500_00L, charge = w.net, paid = 100.0) - 100_00L
        assertEquals("الخصم بينزل الرصيد", 300_00L, after)
    }

    @Test
    fun the_same_rule_holds_on_the_account_payment_path() {
        // «دفعة على الحساب»: حجز سعره صفر (اتخلص قبل كده)، الدكتور بيدفع مبلغ وبيعمل خصم.
        // نفس المعادلة، ونفس الشرط: الخصم مايتوهش لما مفيش خدمة تتسعّر.
        val w = checkoutWrite(price = 0.0, discount = 150.0, serviceGross = 0.0)
        assertEquals(0.0, w.visitDiscount, 0.001)
        assertEquals("الخصم على الحساب", 150.0, w.accountDiscount, 0.001)
        // عليه ٤٠٠، دفع ٥٠، خصم ١٥٠ → لسه عليه ٢٠٠
        val after = balanceAfter(before = 400_00L, charge = w.net, paid = 50.0) - 150_00L
        assertEquals(200_00L, after)
    }

    @Test
    fun paying_more_than_due_leaves_a_credit() {
        // دفع ٣٠٠ على مطلوب ١٠٠ وعليه ٥٠ → يبقى له ١٥٠ (سالب = له، مش صفر)
        assertEquals(-150_00L, balanceAfter(before = 50_00L, charge = 100.0, paid = 300.0))
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.pricedFromList
import com.drbadr.myclinic.core.visitLineLimitRefusal
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * «الزيارة دي اتسعرت من القايمة؟» — الفاكت اللي القاعدة بتتحقق منه.
 *
 * الحالة اللي الملف ده موجود عشانها: زيارة بخدمتين بسعر القايمة كانت بترجع DENY
 * على القاعدة (اللي بتقرا `serviceId` واحد) والطابور بيعيد للأبد من غير ما حد
 * يشوف حاجة. الفحص هنا بيثبت إن الخدمتين بسعر القايمة = true، وإن أي رقم جاي من
 * بره القايمة = false — لأن `false` معناها الكتابة تترفض، وده الصح مش العيب.
 */
class VisitPricingTest {

    private val services = listOf(
        Service("s1", "حشو", 300.0),
        Service("s2", "تنظيف", 150.0),
        Service("s3", "خلع", 200.0)
    )

    private fun visit(
        lines: List<VisitLine>,
        discount: Double = 0.0,
        override: Double? = null
    ) = Visit("v1", "p1", Instant.parse("2026-12-26T10:00:00Z"), lines, discount, override)

    @Test
    fun two_services_at_list_price_is_priced_from_the_list() {
        val v = visit(listOf(VisitLine("s1", "حشو", 300.0), VisitLine("s2", "تنظيف", 150.0)))
        assertTrue("خدمتين بسعر القايمة", pricedFromList(v, services))
    }

    @Test
    fun one_service_at_list_price_is_priced_from_the_list() {
        val v = visit(listOf(VisitLine("s3", "خلع", 200.0)))
        assertTrue(pricedFromList(v, services))
    }

    @Test
    fun the_same_service_twice_at_list_price_is_still_from_the_list() {
        val v = visit(listOf(VisitLine("s2", "تنظيف", 150.0), VisitLine("s2", "تنظيف", 150.0)))
        assertTrue("مفيش رقم جاي من بره القايمة", pricedFromList(v, services))
    }

    @Test
    fun a_line_priced_above_the_list_is_not_from_the_list() {
        val v = visit(listOf(VisitLine("s1", "حشو", 300.0), VisitLine("s2", "تنظيف", 151.0)))
        assertFalse("جنيه زيادة على القايمة", pricedFromList(v, services))
    }

    @Test
    fun a_single_piaster_of_difference_is_not_from_the_list() {
        val v = visit(listOf(VisitLine("s1", "حشو", 300.01)))
        assertFalse("قرش واحد فرق = مش سعر القايمة", pricedFromList(v, services))
    }

    @Test
    fun a_service_that_is_not_in_the_list_is_not_from_the_list() {
        val v = visit(listOf(VisitLine("s9", "خدمة مش موجودة", 300.0)))
        assertFalse(pricedFromList(v, services))
    }

    @Test
    fun a_discount_is_not_from_the_list() {
        val v = visit(listOf(VisitLine("s1", "حشو", 300.0)), discount = 50.0)
        assertFalse("الخصم فلوس، ومين عنده accounts بس", pricedFromList(v, services))
    }

    @Test
    fun a_hand_written_price_is_not_from_the_list() {
        val v = visit(listOf(VisitLine("s1", "حشو", 300.0)), override = 250.0)
        assertFalse(pricedFromList(v, services))
    }

    @Test
    fun a_visit_with_no_lines_is_not_from_the_list() {
        val v = visit(emptyList())
        assertFalse("مفيش إثبات = false، والكتابة تترفض", pricedFromList(v, services))
    }

    @Test
    fun a_zero_priced_line_is_not_from_the_list() {
        val v = visit(listOf(VisitLine("s1", "حشو", 0.0)))
        assertFalse(pricedFromList(v, services))
    }
}

/** حد القاعدة: أربع بنود ALLOW وخمسة DENY — والحارس المحلي بيقول السبب بدل ما يخفي. */
class VisitLineLimitTest {

    @Test
    fun four_lines_without_accounts_is_allowed() {
        assertNull(visitLineLimitRefusal(4, hasAccounts = false))
    }

    @Test
    fun five_lines_without_accounts_is_refused_before_the_write() {
        val why = visitLineLimitRefusal(5, hasAccounts = false)
        assertNotNull("خمسة بنود = DENY في السحابة، فلازم تترفض هنا برسالة", why)
        assertTrue("الرسالة لازم تقول الحد", why!!.contains("4"))
        assertTrue("الرسالة لازم تقول العدد", why.contains("5"))
    }

    @Test
    fun the_owner_of_accounts_can_write_more_than_four() {
        assertNull("القاعدة بتسمح له مباشرة — منعه هنا كان هيبقى عيب", visitLineLimitRefusal(9, hasAccounts = true))
    }

    @Test
    fun one_line_is_allowed() {
        assertNull(visitLineLimitRefusal(1, hasAccounts = false))
    }
}

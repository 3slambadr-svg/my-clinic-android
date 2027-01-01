package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.bookingPriceKnown
import com.drbadr.myclinic.core.pendingPricePatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * الحجز اللي سعره «لسه مش معروف» (اتكتب من جهاز مساعد).
 *
 * المساعد مابيشوفش أسعار، فـ`serviceBrief` بترجّع صفر. القاعدة: صفر مخفي ≠ صفر حقيقي —
 * الحجز بيتحاسب بالسعر الحقيقي أول ما جهاز الدكتور يقراه، والتحصيل بيتوقف في الوقت ده.
 */
class PendingPriceTest {

    @Test
    fun an_unknown_price_writes_nothing() {
        assertNull("مفيش سعر لسه", pendingPricePatch("s1", "متابعة", null))
        assertNull("صفر مش سعر", pendingPricePatch("s1", "متابعة", 0.0))
    }

    @Test
    fun a_known_price_writes_the_whole_line_and_clears_the_flag() {
        val patch = pendingPricePatch("s1", "متابعة", 450.0)!!
        assertEquals(450.0, patch["price"])
        assertEquals(450.0, patch["serviceGross"])
        assertEquals(false, patch["pricePending"])
        @Suppress("UNCHECKED_CAST")
        val items = patch["items"] as List<Map<String, Any?>>
        assertEquals(1, items.size)
        assertEquals(450.0, items[0]["price"])
        assertEquals("متابعة", items[0]["name"])
    }

    @Test
    fun collection_waits_for_the_price() {
        val pending = booking(price = 0.0, pending = true)
        val known = booking(price = 450.0, pending = false)
        assertFalse("حجز مستني سعر مايتحصلش", bookingPriceKnown(pending))
        assertTrue("حجز سعره معروف بيتحصل", bookingPriceKnown(known))
    }

    private fun booking(price: Double, pending: Boolean) = Booking(
        id = "b1", patientId = "p1", patientName = "منى",
        date = LocalDate.of(2026, 12, 30), at = Instant.parse("2026-12-30T10:00:00Z"),
        serviceName = "متابعة", serviceId = "s1", price = price, pricePending = pending
    )
}

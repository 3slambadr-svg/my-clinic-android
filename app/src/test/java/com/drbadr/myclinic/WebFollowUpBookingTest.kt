package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.RowFields
import com.drbadr.myclinic.core.rowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * الحجز اللي الصفحة بتكتبه على «حضر» في المتابعات — بشكل المستند اللي `app.js:5061-5070`
 * بيكتبه بالحرف، من غير `followUp` خالص: الصفحة بتحط **معرّف مستند المتابعة** في
 * `fromFollowup`، والتطبيق كان بيقرا `followUp` بس، فالحجز كان بيوصل طابور النهاردة
 * حجز عادي من غير «متابعة».
 *
 * الاسم المتوقع مش تخمين: `app.js:4011` بيعتبر الحجز متابعة لو `!!b.fromFollowup`،
 * و`app.js:3736` بيرجّع مستند المتابعة بـ `db.followups.find(x => x.id === b.fromFollowup)`.
 */
class WebFollowUpBookingTest {

    private val today: LocalDate = LocalDate.now()

    /** نفس اللي `DocFields` بتعمله على مستند، من غير Firebase. */
    private class MapFields(private val m: Map<String, Any?>) : RowFields {
        override fun any(k: String): Any? = m[k]
        override fun has(k: String): Boolean = m.containsKey(k)
    }

    private fun booking(doc: Map<String, Any?>): Booking =
        rowOf("bookings", "bk-web", MapFields(doc)) as Booking

    @Test
    fun aFollowUpBookingTheWebPageWroteReadsAsAFollowUp() {
        val b = booking(
            mapOf(
                "patientId" to "p1", "patientName" to "نور", "phone" to "01000000003",
                "serviceId" to "", "serviceName" to "متابعة", "price" to 0.0,
                "date" to today.toString(), "time" to "16:00", "notes" to "",
                "status" to "arrived", "arrivedAt" to "2026-12-26T16:00:00Z",
                "fromFollowup" to "fu1", "createdAt" to "2026-12-26T16:00:00Z"
            )
        )
        assertTrue("a booking with fromFollowup is a follow-up (app.js:4011)", b.isFollowUp)
        assertEquals(BookingStatus.ARRIVED, b.status)
        assertEquals(today, b.date)
    }

    @Test
    fun aPlainBookingIsNotAFollowUp() {
        val b = booking(
            mapOf(
                "patientId" to "p1", "patientName" to "نور",
                "date" to today.toString(), "time" to "17:30", "price" to 300.0,
                "serviceName" to "حشو", "status" to "booked"
            )
        )
        assertFalse(b.isFollowUp)
    }

    /** حجز التطبيق بيكتب `followUp = true` و`fromFollowup = true` (بوليان) — لازم يفضل متابعة. */
    @Test
    fun aBookingTheAppWroteIsStillAFollowUp() {
        val b = booking(
            mapOf(
                "patientId" to "p1", "patientName" to "نور",
                "date" to today.toString(), "time" to "16:00",
                "serviceName" to "متابعة", "status" to "arrived",
                "followUp" to true, "fromFollowup" to true
            )
        )
        assertTrue(b.isFollowUp)
    }
}

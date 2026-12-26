package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.FollowupAttend
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * «حضر» لازم يعمل اللي الصفحة بتعمله: حجز «وصل» في طابور النهاردة مربوط بالمتابعة.
 */
class FollowupAttendTest {

    private val zone: ZoneId = ZoneId.of("Africa/Cairo")
    private val today: LocalDate = LocalDate.of(2026, 12, 26)
    private val now: Instant = today.atTime(17, 30).atZone(zone).toInstant()
    private val f = FollowUp(id = "f1", patientId = "p1", patientName = "أحمد محمود", due = today, everyDays = 30)

    private fun booking(
        id: String = "b1",
        patientId: String = "p1",
        date: LocalDate = today,
        status: String = BookingStatus.ARRIVED
    ) = Booking(
        id = id, patientId = patientId, patientName = "أحمد",
        date = date, at = now, status = status
    )

    @Test
    fun `attending a follow-up creates an arrived booking linked back to it`() {
        val b = FollowupAttend.booking("b1", f, "أحمد محمود", today, now, "s1", 0.0)
        assertEquals(BookingStatus.ARRIVED, b.status)
        assertEquals(today, b.date)
        assertEquals("f1", b.followUpId)
        assertEquals("متابعة", b.serviceName)
        assertEquals("الخدمة والفلوس وقت الحساب — مفيش دفع على الحجز", 0.0, b.price, 0.001)
    }

    @Test
    fun `a patient already in today's queue is not added twice`() {
        assertFalse(FollowupAttend.needsBooking(listOf(booking()), "p1", today))
    }

    @Test
    fun `a finished booking today does not block the queue entry`() {
        assertTrue(
            FollowupAttend.needsBooking(
                listOf(booking(status = BookingStatus.DONE)), "p1", today
            )
        )
    }

    @Test
    fun `a booking for another day or another patient does not block it`() {
        assertTrue(FollowupAttend.needsBooking(listOf(booking(date = today.minusDays(3))), "p1", today))
        assertTrue(FollowupAttend.needsBooking(listOf(booking(patientId = "p2")), "p1", today))
    }
}

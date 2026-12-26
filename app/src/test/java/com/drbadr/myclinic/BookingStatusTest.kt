package com.drbadr.myclinic

import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.WriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * حالات الحجز زي الصفحة: محجوز ← وصل ← في الكرسي ← خلص، أو ملغي (و«لم يحضر» إلغاء
 * بنوع). «مستنيين الدكتور» بيعدّ وصل + في الكرسي بس.
 */
class BookingStatusTest {

    private fun demo() = DemoRepo(LocalDate.of(2026, 12, 24), canBrowsePatients = true)

    @Test
    fun theStateNamesAreThePages() {
        assertEquals("محجوز", BookingStatus.label(BookingStatus.BOOKED))
        assertEquals("وصل / مستني", BookingStatus.label(BookingStatus.ARRIVED))
        assertEquals("في الكرسي", BookingStatus.label(BookingStatus.IN_CHAIR))
        assertEquals("خلص", BookingStatus.label(BookingStatus.DONE))
        assertEquals("ملغي", BookingStatus.label(BookingStatus.CANCELLED))
    }

    @Test
    fun aNewBookingStartsBooked() {
        val repo = demo()
        val b = repo.bookingsOn(LocalDate.of(2026, 12, 24)).first()
        assertEquals(BookingStatus.BOOKED, b.status)
    }

    @Test
    fun movingABookingThroughTheStates() {
        val repo = demo()
        val b = repo.bookingsOn(LocalDate.of(2026, 12, 24)).first()
        assertEquals(WriteState.QUEUED, repo.setBookingStatus(b.id, BookingStatus.ARRIVED).state)
        assertEquals(BookingStatus.ARRIVED, repo.bookingsOn(LocalDate.of(2026, 12, 24)).first { it.id == b.id }.status)
        assertTrue(BookingStatus.waiting(BookingStatus.ARRIVED))
        repo.setBookingStatus(b.id, BookingStatus.IN_CHAIR)
        assertTrue(BookingStatus.waiting(BookingStatus.IN_CHAIR))
        repo.setBookingStatus(b.id, BookingStatus.DONE)
        assertFalse(BookingStatus.waiting(BookingStatus.DONE))
    }

    @Test
    fun aNoShowIsACancellationWithItsKind() {
        val repo = demo()
        val b = repo.bookingsOn(LocalDate.of(2026, 12, 24)).first()
        repo.setBookingStatus(b.id, BookingStatus.CANCELLED, BookingStatus.NO_SHOW)
        val after = repo.bookingsOn(LocalDate.of(2026, 12, 24)).first { it.id == b.id }
        assertEquals(BookingStatus.CANCELLED, after.status)
        assertEquals(BookingStatus.NO_SHOW, after.cancelKind)
    }

    @Test
    fun anUnknownBookingFails() {
        val repo = demo()
        assertEquals(WriteState.FAILED, repo.setBookingStatus("nope", BookingStatus.ARRIVED).state)
    }
}

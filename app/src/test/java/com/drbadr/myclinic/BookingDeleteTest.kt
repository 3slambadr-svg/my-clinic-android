package com.drbadr.myclinic

import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.followUpToRestore
import com.drbadr.myclinic.core.restoredFollowUp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/**
 * القاعدة اللي في `core/BookingDelete.kt` — المكان الوحيد اللي فيها.
 *
 * `FirestoreRepo.deleteBooking` و`DemoRepo.deleteBooking` بقوا سطرين بينادوا على الدالتين
 * دول، فمفيش منطق في أي واحد فيهم يختلف عن التاني. `AttendBookingDeleteTest` بيغطي
 * مسار المستخدم على `DemoRepo`؛ الاختبار ده بيغطي القاعدة نفسها.
 */
class BookingDeleteTest {

    private val today = LocalDate.of(2026, 12, 26)

    private fun fu(
        id: String = "f1",
        due: LocalDate = today.plusDays(30),
        origDate: LocalDate? = null,
        bookingId: String = "",
        done: Boolean = false,
        cancelled: Boolean = false,
        missedCount: Int = 0,
        everyDays: Int = 30,
    ) = FollowUp(
        id = id, patientId = "p1", patientName = "أحمد محمود", due = due, note = "مراجعة",
        done = done, cancelled = cancelled, everyDays = everyDays,
        missedCount = missedCount, origDate = origDate, bookingId = bookingId,
    )

    @Test
    fun `the booking that carries the follow-up id returns that follow-up`() {
        val list = listOf(fu(id = "f1"))
        assertEquals("f1", followUpToRestore("b1", "f1", list)?.id)
    }

    @Test
    fun `a booking without the id still finds the follow-up by the reverse link`() {
        val list = listOf(fu(id = "f2", bookingId = "b1"))
        assertEquals("f2", followUpToRestore("b1", null, list)?.id)
        assertEquals("f2", followUpToRestore("b1", "", list)?.id)
    }

    @Test
    fun `a dangling id falls back to the reverse link`() {
        val list = listOf(fu(id = "f2", bookingId = "b1"))
        assertEquals("f2", followUpToRestore("b1", "gone", list)?.id)
    }

    @Test
    fun `a dangling id with no reverse link restores nothing`() {
        assertNull(followUpToRestore("b1", "gone", listOf(fu(id = "f2"))))
    }

    @Test
    fun `a plain booking restores nothing`() {
        assertNull(followUpToRestore("b1", null, listOf(fu(id = "f2"), fu(id = "f3"))))
    }

    @Test
    fun `it comes back on its original date, not the day he tapped حضر`() {
        val original = today.minusDays(2)
        val attended = fu(due = today.plusDays(30), origDate = original)
        val back = restoredFollowUp(attended, today)
        assertEquals("«زي ما كانت» = تاريخها الأصلي", original, back.due)
    }

    @Test
    fun `a follow-up attended before the stamp existed comes back on the booking date`() {
        val back = restoredFollowUp(fu(due = today.plusDays(30), origDate = null), today)
        assertEquals("مفيش أصل متسجل → تاريخ الحجز، مش تاريخ مخترع", today, back.due)
    }

    @Test
    fun `it comes back open and unlinked`() {
        val back = restoredFollowUp(fu(done = true, cancelled = true, bookingId = "b1", origDate = today.minusDays(2)), today)
        assertFalse(back.done)
        assertFalse(back.cancelled)
        assertEquals("الرابط العكسي بيتشال", "", back.bookingId)
    }

    @Test
    fun `the missed count and the interval are untouched`() {
        val back = restoredFollowUp(fu(missedCount = 2, everyDays = 15, origDate = today.minusDays(5)), today)
        assertEquals(2, back.missedCount)
        assertEquals(15, back.everyDays)
    }

    @Test
    fun `an explicit original date wins over the one on the record`() {
        val explicit = today.minusDays(9)
        val back = restoredFollowUp(fu(origDate = today.minusDays(2)), today, explicit)
        assertEquals(explicit, back.due)
    }
}

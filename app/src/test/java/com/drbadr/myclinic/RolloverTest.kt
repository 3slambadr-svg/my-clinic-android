package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.rolloverDue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * النقل التلقائي (`rolloverDue`) — قاعدة 20/12: الحجز أو المتابعة اللي فاتت ومحدش علّمها
 * بتتحوّل للنهاردة، وكل يوم تاني لو لسه محدش علّمها، **من غير غياب ومن غير فلوس**.
 *
 * الاختبارات دي على الدالة الخالصة: بتفشل لو الحجز مامشيش، أو لو الغياب اتعدّ، أو لو
 * `origDate` اتمسح في النقلة التانية.
 */
class RolloverTest {

    private val zone: ZoneId = ZoneId.of("Africa/Cairo")
    private val today: LocalDate = LocalDate.of(2026, 12, 26)
    private val yesterday: LocalDate = today.minusDays(1)
    private val at: Instant = today.atTime(LocalTime.of(0, 5)).atZone(zone).toInstant()

    private fun booking(
        id: String,
        day: LocalDate,
        status: String = BookingStatus.BOOKED,
        origDate: LocalDate? = null,
        rollCount: Int = 0,
    ) = Booking(
        id = id,
        patientId = "p-$id",
        patientName = "مريض $id",
        date = day,
        at = day.atTime(LocalTime.of(17, 0)).atZone(zone).toInstant(),
        isFollowUp = false,
        note = "",
        serviceName = "حشو",
        serviceId = "s1",
        price = 400.0,
        status = status,
        origDate = origDate,
        rollCount = rollCount,
    )

    private fun followUp(
        id: String,
        due: LocalDate,
        done: Boolean = false,
        cancelled: Boolean = false,
        origDate: LocalDate? = null,
        rollCount: Int = 0,
        missedCount: Int = 0,
    ) = FollowUp(
        id = id,
        patientId = "p-$id",
        patientName = "مريض $id",
        due = due,
        note = "مراجعة",
        done = done,
        cancelled = cancelled,
        everyDays = 2,
        missedCount = missedCount,
        rollCount = rollCount,
        origDate = origDate,
    )

    @Test
    fun `anUnmarkedBookingFromYesterdayMovesToTodayWithoutCountingAbsence`() {
        val r = rolloverDue(listOf(booking("b1", yesterday)), emptyList(), today, at)
        assertEquals("الحجز اللي فات ومحدش علّمه لازم يتحوّل", 1, r.bookings.size)
        val b = r.bookings.single()
        assertEquals(today, b.date)
        assertEquals("الحالة تفضل «محجوز» — مفيش غياب بيتسجل", BookingStatus.BOOKED, b.status)
        assertEquals(yesterday, b.origDate)
        assertEquals(yesterday, b.rollFrom)
        assertEquals(1, b.rollCount)
        assertEquals(at, b.rolledAt)
    }

    @Test
    fun `aBookingThatWasMarkedDoesNotMove`() {
        val marked = listOf(
            booking("done", yesterday, status = BookingStatus.DONE),
            booking("cancelled", yesterday, status = BookingStatus.CANCELLED),
            booking("noshow", yesterday, status = BookingStatus.NO_SHOW),
            booking("inchair", yesterday, status = BookingStatus.IN_CHAIR),
        )
        val r = rolloverDue(marked, emptyList(), today, at)
        assertTrue("اللي اتعلّم أو دخل الكرسي مالوش دعوة بالنقل", r.bookings.isEmpty())
    }

    @Test
    fun `todaysAndFutureBookingsStayWhereTheyAre`() {
        val r = rolloverDue(
            listOf(booking("t", today), booking("f", today.plusDays(3))),
            emptyList(), today, at,
        )
        assertTrue("مفيش نقل لليوم ولا لبكرة", r.bookings.isEmpty())
    }

    @Test
    fun `aFollowUpFromYesterdayMovesWithoutAddingToMissedCount`() {
        val r = rolloverDue(emptyList(), listOf(followUp("f1", yesterday)), today, at)
        assertEquals("المتابعة المفتوحة اللي فاتت لازم تتحوّل", 1, r.followUps.size)
        val f = r.followUps.single()
        assertEquals(today, f.due)
        assertEquals("الغياب مايتعدّش في النقل", 0, f.missedCount)
        assertEquals(yesterday, f.origDate)
        assertEquals(yesterday, f.rollFrom)
        assertEquals(1, f.rollCount)
        assertEquals(at, f.rolledAt)
    }

    @Test
    fun `aFollowUpThatWasClosedDoesNotMove`() {
        val r = rolloverDue(
            emptyList(),
            listOf(followUp("done", yesterday, done = true), followUp("cxl", yesterday, cancelled = true)),
            today, at,
        )
        assertTrue("المتابعة المقفولة أو الملغية مابتتحوّلش", r.followUps.isEmpty())
    }

    @Test
    fun `itRollsAgainTheNextDayAndKeepsTheOriginalDate`() {
        // يوم 26: اتحوّل من 25 لـ 26.
        val first = rolloverDue(listOf(booking("b1", yesterday)), emptyList(), today, at)
        // يوم 27: لسه محدش علّمه → يتحوّل تاني، والأصل يفضل 25.
        val tomorrow = today.plusDays(1)
        val at2 = tomorrow.atTime(LocalTime.of(0, 5)).atZone(zone).toInstant()
        val second = rolloverDue(first.bookings, emptyList(), tomorrow, at2)
        val b = second.bookings.single()
        assertEquals(tomorrow, b.date)
        assertEquals("الأصل بيتحفظ مرة واحدة ومابيتغيّرش", yesterday, b.origDate)
        assertEquals("آخر تاريخ قبل النقل", today, b.rollFrom)
        assertEquals("عدّاد النقل بيزيد كل يوم", 2, b.rollCount)
        assertEquals(at2, b.rolledAt)
    }

    @Test
    fun `anEmptyDayReportsNothingMoved`() {
        val r = rolloverDue(listOf(booking("b1", today)), emptyList(), today, at)
        assertTrue(r.isEmpty)
        assertEquals(0, r.count)
        assertNull("مفيش حجز اتحوّل، فمفيش أصل يتكتب", r.bookings.firstOrNull())
    }
}

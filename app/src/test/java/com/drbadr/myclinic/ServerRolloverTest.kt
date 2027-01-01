package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.ClinicSettings
import com.drbadr.myclinic.core.queueBookings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * الترحيل من السيرفر (١/١): العميل بيقرا بس، والسكريبت بينقل بتاريخ السيرفر.
 *
 * الاختبارات دي بتحرس الحاجة اللي بتكسر العيادة لو غلطت: **الحجز مايضيعش من الطابور**
 * لما السيرفر يتأخر. لو السكريبت وقف (تريجر اتفصل، حصة خلصت، السحابة وقعت)، الحجز
 * اللي امبارح بيفضل على تاريخه — والدالة دي هي اللي بتخليه يبان في طابور النهاردة.
 */
class ServerRolloverTest {

    private val today: LocalDate = LocalDate.of(2027, 1, 1)
    private val at: Instant = Instant.parse("2027-01-01T09:00:00Z")

    private fun b(id: String, date: LocalDate, status: String = BookingStatus.BOOKED, hour: Int = 10) =
        Booking(
            id = id, patientId = "p1", patientName = "مريض", date = date,
            at = at.plusSeconds(hour * 3600L), price = 200.0, status = status
        )

    // -------------------------------------------------- وضع العميل (زي الأول)

    @Test
    fun `with the server off the queue is today only, exactly as before`() {
        val all = listOf(b("a", today), b("b", today.minusDays(1)), b("c", today.minusDays(3)))
        val queue = queueBookings(today, all, includeOverdue = false)
        assertEquals("زي الأول بالحرف: النهاردة بس", listOf("a"), queue.map { it.id })
    }

    // -------------------------------------------------- وضع السيرفر

    @Test
    fun `with the server on, a booking the script has not reached yet still shows`() {
        // السكريبت وقف: الحجز لسه على إمبارح — لازم يفضل في الطابور
        val all = listOf(b("today1", today), b("yesterday", today.minusDays(1)))
        val queue = queueBookings(today, all, includeOverdue = true)
        assertEquals("النهاردة الأول، وبعده اللي فات", listOf("today1", "yesterday"), queue.map { it.id })
    }

    @Test
    fun `a week-long stall does not hide a single booking`() {
        val all = (1..7).map { b("d$it", today.minusDays(it.toLong())) }
        val queue = queueBookings(today, all, includeOverdue = true)
        assertEquals("كل اللي فات بيظهر", 7, queue.size)
        assertEquals("والأقدم الأول", "d7", queue.first().id)
    }

    @Test
    fun `bookings that were already handled are not dragged back into the queue`() {
        val all = listOf(
            b("done", today.minusDays(1), BookingStatus.DONE),
            b("arrived", today.minusDays(2), BookingStatus.ARRIVED),
            b("cancelled", today.minusDays(2), BookingStatus.CANCELLED),
            b("open", today.minusDays(1))
        )
        val queue = queueBookings(today, all, includeOverdue = true)
        assertEquals("المعلّم خلص خلاص، مايرجعش للطابور", listOf("open"), queue.map { it.id })
    }

    @Test
    fun `today's bookings keep their order and are not duplicated`() {
        val all = listOf(b("a", today, hour = 12), b("b", today, hour = 9), b("old", today.minusDays(1)))
        val queue = queueBookings(today, all, includeOverdue = true)
        assertEquals(3, queue.size)
        assertEquals("مفيش تكرار", queue.map { it.id }.distinct().size, queue.size)
    }

    // -------------------------------------------------- المفتاح نفسه

    @Test
    fun `the flag is off unless the clinic document turns it on`() {
        assertFalse("الافتراضي مقفول", ClinicSettings.from(null).rolloverOnServer)
        assertFalse(ClinicSettings.from(mapOf("name" to "العيادة")).rolloverOnServer)
        assertTrue(
            "جوه settings زي overdueDays",
            ClinicSettings.from(mapOf("settings" to mapOf("rolloverOnServer" to true))).rolloverOnServer
        )
        assertTrue(
            "وعلى المستوى الأول كمان",
            ClinicSettings.from(mapOf("rolloverOnServer" to true)).rolloverOnServer
        )
        assertFalse("قيمة مش بوليان = مقفول", ClinicSettings.from(mapOf("rolloverOnServer" to "true")).rolloverOnServer)
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.FollowUp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * الوعد اللي حوار مسح الحجز بيقول للدكتور: «والمتابعة ترجع لقايمة المتابعات مستحقة
 * زي ما كانت».
 *
 * «حضر» بيعمل حجز مربوط بالمتابعة بـ`fromFollowup` (معرّف المتابعة). قبل كده المسح
 * كان بيدوّر على `bookingId` على مستند المتابعة — وهو حقل «حضر» مابيكتبهوش — فالحجز
 * يتمسح والمتابعة تفضل مقدّمة، أي إن الوعد مكسور بصمت.
 */
class AttendBookingDeleteTest {

    private val zone: ZoneId = ZoneId.of("Africa/Cairo")
    private val today: LocalDate = LocalDate.of(2026, 12, 26)
    private val now: Instant = today.atTime(17, 30).atZone(zone).toInstant()

    private fun demo() = DemoRepo(today, canBrowsePatients = true)

    @Test
    fun `deleting the booking a follow-up created puts the follow-up back on its own date`() {
        val repo = demo()
        val originalDue = today.minusDays(2)
        repo.addFollowUp(
            FollowUp(id = "f1", patientId = "p1", patientName = "أحمد محمود", due = originalDue, everyDays = 30)
        )
        // «حضر» عمل الحجز وربطه بالمتابعة، وقدّم الميعاد — زي ما الشاشة بتعمل.
        repo.addBooking(
            Booking(
                id = "b1", patientId = "p1", patientName = "أحمد محمود",
                date = today, at = now, isFollowUp = true, serviceName = "متابعة",
                status = BookingStatus.ARRIVED, followUpId = "f1"
            )
        )
        // «حضر» بيقدّم الميعاد وبيسيب وراه تاريخه الأصلي (`origDate`) — من غيره مفيش
        // حاجة تقول المتابعة كانت مستحقة إمتى، والوعد «ترجع زي ما كانت» يبقى بلا معنى.
        repo.addFollowUp(
            repo.followUps().first { it.id == "f1" }
                .copy(due = today.plusDays(30), missedCount = 0, origDate = originalDue)
        )

        repo.deleteBooking("b1")

        val back = repo.followUps().firstOrNull { it.id == "f1" }
        assertTrue("المتابعة لازم ترجع لقايمة المتابعات", back != null)
        assertEquals("بترجع على تاريخها الأصلي مش على تاريخ الحجز", originalDue, back!!.due)
        assertEquals("ومش متعلمة إنها خلصت", false, back.done)
        assertEquals("ومش متلغية", false, back.cancelled)
    }
}

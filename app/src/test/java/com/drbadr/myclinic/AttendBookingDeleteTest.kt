package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.followUpAfterAttend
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
    fun `deleting the booking a follow-up created puts the follow-up back in today's list`() {
        val repo = demo()
        val originalDue = today.minusDays(2)
        // متابعة كانت مستحقة 26/12 واتنقلت قبل كده، فـ`origDate` متسجل.
        repo.addFollowUp(
            FollowUp(
                id = "f1", patientId = "p1", patientName = "أحمد محمود",
                due = today, everyDays = 30, origDate = originalDue
            )
        )
        // «حضر» عمل الحجز وربطه بالمتابعة — زي ما الشاشة بتعمل.
        repo.addBooking(
            Booking(
                id = "b1", patientId = "p1", patientName = "أحمد محمود",
                date = today, at = now, isFollowUp = true, serviceName = "متابعة",
                status = BookingStatus.ARRIVED, followUpId = "f1"
            )
        )
        // وقفل المتابعة على نفس مستندها (قراره 28/12): الميعاد و`origDate` مابتتلمسش.
        repo.addFollowUp(followUpAfterAttend(repo.followUps().first { it.id == "f1" }, now))
        assertTrue("«حضر» لازم يقفل المتابعة", repo.followUps().first { it.id == "f1" }.done)

        repo.deleteBooking("b1")

        val back = repo.followUps().firstOrNull { it.id == "f1" }
        assertTrue("المتابعة لازم ترجع لقايمة المتابعات", back != null)
        // **قراره ٢٩/١٢ 17:15**: بترجع بتاريخ النهاردة عشان تبقى قدامه في قايمة النهاردة،
        // والأصل (26/12) بيفضل على `origDate` وبيبان جنبها على الكارت.
        assertEquals("بترجع بتاريخ الحجز (النهاردة)", today, back!!.due)
        assertEquals("والأصل بيفضل مسجّل جنبها", originalDue, back.origDate)
        assertEquals("ومش متعلمة إنها خلصت", false, back.done)
        assertEquals("ومش متلغية", false, back.cancelled)
    }
}

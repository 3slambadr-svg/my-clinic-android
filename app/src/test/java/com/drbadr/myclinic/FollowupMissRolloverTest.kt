package com.drbadr.myclinic

import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.followUpAfterMiss
import com.drbadr.myclinic.core.rolloverDue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * «لم يحضر» بيرجّع الميعاد لليوم اللي بعده — طلب الدكتور ٢٩/١٢ ١٣:٣٧ («زي الأول»).
 *
 * قبل كده الغياب كان بيتسجل والميعاد ثابت (قرار ٢٨/١٢)، فالمتابعة تقعد في «متأخرة»
 * لحد ما هو يحدد ميعاد بإيده. والفخ اللي الاختبار ده بيحرسه: `rolledAt` لازم يتكتب في
 * نفس الـ`copy` — من غيرها الترحيل التلقائي (`rolloverDue`) كان هينقلها خطوة كمان في
 * نفس اليوم، فدوسة واحدة تبقى نقلتين.
 */
class FollowupMissRolloverTest {

    private val today: LocalDate = LocalDate.of(2026, 12, 29)
    private val at: Instant = Instant.parse("2026-12-29T10:37:00Z")

    private fun f(due: LocalDate) = FollowUp("f1", "p1", "مريض", due, "مراجعة")

    @Test
    fun `a miss moves the appointment one day and marks the day it moved`() {
        val after = followUpAfterMiss(f(today), today, at)
        assertEquals(today.plusDays(1), after.due)
        assertEquals(today, after.prevDate)
        assertEquals(today, after.missedOn)
        assertEquals(1, after.missedCount)
        assertEquals(FollowUp.MISSED, after.lastAction)
        assertEquals(at, after.lastActionAt)
        assertEquals(at, after.rolledAt)
        assertEquals(today, after.origDate)
    }

    @Test
    fun `the automatic rollover does not move it again the same day`() {
        val after = followUpAfterMiss(f(today), today, at)
        val roll = rolloverDue(emptyList(), listOf(after), today, at)
        assertTrue("مابيتنقلش تاني نفس اليوم", roll.followUps.isEmpty())
    }

    @Test
    fun `an overdue miss lands on the next day, not on today`() {
        val after = followUpAfterMiss(f(today.minusDays(3)), today, at)
        assertEquals(today.minusDays(2), after.due)
    }

    @Test
    fun `the original date is kept only the first time`() {
        val first = followUpAfterMiss(f(today), today, at)
        val second = followUpAfterMiss(first, today, at)
        assertEquals(today, second.origDate)
        assertEquals(today.plusDays(1), second.prevDate)
        assertEquals(2, second.missedCount)
    }
}

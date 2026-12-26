package com.drbadr.myclinic

import com.drbadr.myclinic.core.followupMissAllowed
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * الغياب قبل الميعاد ممنوع — نفس حكم الصفحة، والرقم بيتقارن كتاريخ مش كنص.
 */
class FollowupMissTest {

    private val today: LocalDate = LocalDate.of(2026, 12, 26)

    @Test
    fun `a future appointment cannot be marked as a miss`() {
        assertFalse(followupMissAllowed(today.plusDays(5), today))
    }

    @Test
    fun `today can be marked as a miss`() {
        assertTrue(followupMissAllowed(today, today))
    }

    @Test
    fun `an overdue appointment can be marked as a miss`() {
        assertTrue(followupMissAllowed(today.minusDays(9), today))
    }

    @Test
    fun `tomorrow is refused by one day, not by a string comparison`() {
        assertFalse(followupMissAllowed(today.plusDays(1), today))
    }
}

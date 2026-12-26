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

    /**
     * المقارنة على قيمة تاريخ مش على نص.
     *
     * ده مش اختبار لحالة النص: المدخلين `LocalDate` بالنوع، فمفيش «31/12/2026» يقدر
     * يوصل هنا أصلاً — المستند بيتقري بـ `localDate()` قبل كده. الاختبار بيثبت إن
     * الحكم على الترتيب الصح: يوم واحد بعد النهاردة مرفوض، وأي حاجة قبله مقبولة
     * مهما بعدت. (الصفحة بتقارن نصوص، فمحتاجة اختبار غير ISO — التطبيق لأ.)
     */
    @Test
    fun `the decision is on the date value, so one day ahead is refused and any past day passes`() {
        assertFalse(followupMissAllowed(today.plusDays(1), today))
        assertTrue(followupMissAllowed(today.minusDays(400), today))
    }
}

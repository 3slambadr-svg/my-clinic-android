package com.drbadr.myclinic

import com.drbadr.myclinic.core.LiveCost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * عدّاد تكلفة القراءة: بيعدّ اللي التطبيق عمله، وبيقول اسم المجموعة.
 *
 * الرقم ده هو أساس أي كلام عن الدلتا سينك، فلو العدّاد نفسه غلط كل نقاش بعده غلط.
 * الاختبار بيقفل الأرقام: ثلاث فتحات مستمع وقراية كاملة واحدة على «patients» تطلع
 * `patients attach=3 full=1` — و`reset` بترجّع صفر.
 */
class LiveCostTest {

    @Test
    fun countsAttachesAndFullReadsPerCollection() {
        LiveCost.reset()
        repeat(3) { LiveCost.attach("patients") }
        LiveCost.fullRead("patients")
        val line = LiveCost.line()
        assertTrue("السطر لازم يقول المجموعة وعدد الفتحات: $line", line.contains("patients attach=3 full=1"))
        assertEquals(3, LiveCost.attachTotal())
        assertEquals(1, LiveCost.fullTotal())
    }

    @Test
    fun resetStartsFromZero() {
        LiveCost.reset()
        LiveCost.attach("bookings")
        LiveCost.reset()
        assertEquals(0, LiveCost.attachTotal())
        assertEquals(0, LiveCost.fullTotal())
        assertTrue("من غير عمليات مفيش مجموعات في السطر", LiveCost.line() == "READS none")
    }
}

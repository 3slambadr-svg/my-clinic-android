package com.drbadr.myclinic

import com.drbadr.myclinic.core.ServicePrices
import com.drbadr.myclinic.core.UnpaidVisit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * «زيارة خلصت من غير دفع ومن غير متابعة» و«سعر خدمة اتغيّر» — القرار النقي.
 *
 * العيب اللي التستات دي بتحرسه: أول نسخة من إشعار الزيارة كانت بتتجدول من شاشة الحساب
 * على جهاز الدكتور بس، فالحالة اللي بتخسّر فلوس كل يوم — **المساعد** يسجّل الزيارة
 * بصفر فلوس — ماكانش بيتبعت عنها حاجة. دلوقتي القرار بيتاخد من بيانات السحابة على
 * جهاز المدير، ومين سجّل مش شرط.
 */
class UnpaidVisitTest {

    private val now = Instant.parse("2026-12-28T15:00:00Z")

    private fun row(id: String = "v1", patient: String = "p1", minutesAgo: Long = 60, followUp: Boolean = false) =
        UnpaidVisit.Row(id, patient, now.minusSeconds(minutesAgo * 60), followUp)

    @Test
    fun aVisitWithNoPaymentAndNoFollowUpIsDue() {
        assertEquals(1, UnpaidVisit.due(listOf(row()), emptySet(), emptySet(), now).size)
    }

    @Test
    fun aPaidVisitIsNotDue() {
        assertTrue(UnpaidVisit.due(listOf(row()), setOf("v1"), emptySet(), now).isEmpty())
    }

    @Test
    fun aPatientInFollowUpIsNotADebtor() {
        // قرار الدكتور ٢١/١٢: مريض في متابعة مش مدين. شرط، مش تحسين.
        assertTrue(UnpaidVisit.due(listOf(row()), emptySet(), setOf("p1"), now).isEmpty())
    }

    @Test
    fun aFollowUpVisitItselfIsNotMissingMoney() {
        assertTrue(UnpaidVisit.due(listOf(row(followUp = true)), emptySet(), emptySet(), now).isEmpty())
    }

    @Test
    fun theGracePeriodHolds() {
        assertTrue(
            "٢٩ دقيقة لسه جوه المهلة",
            UnpaidVisit.due(listOf(row(minutesAgo = 29)), emptySet(), emptySet(), now).isEmpty()
        )
        assertEquals(1, UnpaidVisit.due(listOf(row(minutesAgo = 31)), emptySet(), emptySet(), now).size)
        assertEquals(30L, UnpaidVisit.GRACE_MINUTES)
    }

    @Test
    fun theVisibleTextNamesThePatientAndPromisesNothing() {
        val title = UnpaidVisit.title("منى")
        val body = UnpaidVisit.body()
        assertTrue("الاسم في العنوان: $title", title.contains("منى"))
        assertFalse("رقم في نص الإشعار: $body", body.any { it.isDigit() })
        assertFalse("كلمة فلوس: $body", body.contains("ج.م"))
        assertFalse("سطر بيوعد بتفاصيل: $body", body.contains("افتح"))
        assertTrue(UnpaidVisit.detail("منى", now).first.contains("منى"))
    }

    @Test
    fun theFirstPriceSweepIsABaselineAndLaterChangesAreReported() {
        // أول فحص مابيقارنش: الجهاز الجديد مايعرفش الأسعار القديمة.
        assertTrue(ServicePrices.changed(emptyMap(), mapOf("s1" to 500.0)).isEmpty())
        assertEquals(
            listOf("s2"),
            ServicePrices.changed(mapOf("s1" to 500.0, "s2" to 300.0), mapOf("s1" to 500.0, "s2" to 350.0))
        )
        assertTrue(ServicePrices.changed(mapOf("s1" to 500.0), mapOf("s1" to 500.0, "s9" to 100.0)).isEmpty())
    }

    @Test
    fun thePriceNoticeHasNoAmountOnScreen() {
        val body = ServicePrices.body("سارة")
        assertFalse("رقم في نص الإشعار: $body", body.any { it.isDigit() })
        assertTrue("ومين غيّرها", body.contains("سارة"))
        assertTrue("المبلغ في سطر السجل", ServicePrices.detail("حشو", 500.0, "سارة").second.contains("ج.م"))
    }
}

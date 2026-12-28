package com.drbadr.myclinic

import com.drbadr.myclinic.core.OutboxStart
import com.drbadr.myclinic.core.QUOTA_PAUSE_MS
import com.drbadr.myclinic.core.outboxStart
import com.drbadr.myclinic.core.quotaExhausted
import com.drbadr.myclinic.core.quotaPauseFrom
import com.drbadr.myclinic.core.quotaPauseLeft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * القفل بالحصة اليومية: إمتى نجرّب تاني.
 *
 * قبل كده `RESOURCE_EXHAUSTED` كان بيتعامل زي «النت واقف»: البند يفضل في الطابور
 * (وده صح) والعامل يرجع `Result.retry()` (وده اللي بيضرب على حساب مقفول). كل كتابة
 * جديدة كمان بتضيف طلب بـbackoff من 30 ثانية، فالسحابة مقفولة والتطبيق بيحاول طول
 * اليوم — ومحاولة على حساب مقفول بتطوّل القفل نفسه.
 *
 * ## اللي الاختبار ده بيقيسه، واللي مابيقيسهوش
 * بيقيس **القرار**: إمتى القفل بيتفتح، وإن اللفة اللي بتوصل والقفل شغال مابتبعتش.
 * مابيقيسش توقيت WorkManager نفسه (إن الطلب المحجوز فعلاً مابيشتغلش قبل معاده):
 * ده محتاج جهاز أو `work-testing`، ومش متقاس هنا — ومسجّل صريح في تقرير التسليم.
 */
class QuotaPauseTest {

    private val t0 = 1_700_000_000_000L

    @Test
    fun onlyTheQuotaCodeLocksTheCloud() {
        assertTrue(quotaExhausted("RESOURCE_EXHAUSTED"))
        // «النت واقف» و«السيرفر مشغول» بيرجعوا لوحدهم، ومفيش سبب نقفلهم 45 دقيقة.
        assertFalse(quotaExhausted("UNAVAILABLE"))
        assertFalse(quotaExhausted("DEADLINE_EXCEEDED"))
        // الرفض النهائي بيتشال من الطابور، مش بيستنى.
        assertFalse(quotaExhausted("PERMISSION_DENIED"))
        assertFalse(quotaExhausted(null))
    }

    @Test
    fun thePauseIsMinutesNotSecondsAndNotUntilTomorrow() {
        val minutes = QUOTA_PAUSE_MS / 60_000L
        assertTrue(
            "القفل $minutes دقيقة: أقل من نص ساعة بيضرب على حساب مقفول، وأكتر من ساعة " +
                "بيسيب بيانات الدكتور على التليفون بعد ما السحابة تفتح",
            minutes in 30L..60L
        )
    }

    @Test
    fun theLockEndsExactlyOneWindowAfterTheRefusal() {
        val until = quotaPauseFrom(t0)
        assertEquals(t0 + QUOTA_PAUSE_MS, until)
        assertEquals(QUOTA_PAUSE_MS, quotaPauseLeft(until, t0))
        assertEquals(1L, quotaPauseLeft(until, until - 1))
        assertEquals(0L, quotaPauseLeft(until, until))
        assertEquals(0L, quotaPauseLeft(until, until + 5L * 60L * 60L * 1000L))
        assertEquals(0L, quotaPauseLeft(0L, t0))
    }

    @Test
    fun aRunThatArrivesDuringTheLockSendsNothing() {
        val until = quotaPauseFrom(t0)
        val start = outboxStart(until, t0 + 60_000L)
        assertTrue("اللفة دي هتبعت والسحابة مقفولة: $start", start is OutboxStart.Locked)
        assertEquals(QUOTA_PAUSE_MS - 60_000L, (start as OutboxStart.Locked).left)
    }

    @Test
    fun aRunAfterTheLockSends() {
        val until = quotaPauseFrom(t0)
        assertEquals(OutboxStart.Send, outboxStart(until, until))
        assertEquals(OutboxStart.Send, outboxStart(until, until + 1))
        // مفيش قفل أصلاً: أول كتابة بعد الإقلاع بتبعت عادي.
        assertEquals(OutboxStart.Send, outboxStart(0L, t0))
    }
}

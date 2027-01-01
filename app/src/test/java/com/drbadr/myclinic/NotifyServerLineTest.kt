package com.drbadr.myclinic

import com.drbadr.myclinic.core.NotifyHealth
import com.drbadr.myclinic.core.PushPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * سطر حالة الـpush اللي الشاشة والتقرير بيقراه.
 *
 * العيب اللي التستات دي بتقفله (١/١/٢٠٢٧): التطبيق كان بيسجّل آخر push وصل وآخر سبب
 * اتشال، ومحدش بيقراهم؛ والشاشة كانت بتقول «محتاج إعداد» بالثابت. فالسطر ده بقى هو
 * اللي بيقول الحقيقة، ولازم يفضل مقيس: الحالات التلاتة، والأحدث هو اللي بيتقال.
 */
class NotifyServerLineTest {

    /** وقت ثابت — الدالة بتاخد [now] من برّه، فمفيش ساعة جهاز في الحساب. */
    private val now = 1_800_000_000_000L

    private val minute = 60_000L
    private val hour = 3_600_000L
    private val day = 86_400_000L

    @Test
    fun nothingEverArrived() {
        assertEquals("لسه ما وصلش أي push", NotifyHealth.serverLine(0L, "", 0L, now))
        assertFalse(NotifyHealth.serverOk(0L, 0L))
    }

    @Test
    fun aPushThatArrivedSaysWhen() {
        assertEquals("واصل · آخر مرة قبل 3 دقايق", NotifyHealth.serverLine(now - 3 * minute, "", 0L, now))
        assertTrue(NotifyHealth.serverOk(now - 3 * minute, 0L))
    }

    @Test
    fun aDropAfterTheLastPushWins() {
        val push = now - hour
        val drop = now - minute
        assertEquals(
            "آخر push اتشال: الرسالة كانت لحساب تاني · قبل دقيقة",
            NotifyHealth.serverLine(push, PushPayload.DROP_OTHER_ACCOUNT, drop, now)
        )
        assertFalse(NotifyHealth.serverOk(push, drop))
    }

    @Test
    fun aPushAfterTheDropIsTheOneThatCounts() {
        val drop = now - hour
        val push = now - minute
        assertTrue(NotifyHealth.serverOk(push, drop))
        assertTrue(NotifyHealth.serverLine(push, PushPayload.DROP_DUPLICATE, drop, now).startsWith("واصل"))
    }

    @Test
    fun everyDropReasonHasWords() {
        assertEquals("مفيش حساب داخل على الجهاز", NotifyHealth.dropText(PushPayload.DROP_NOT_SIGNED_IN))
        assertEquals("الرسالة كانت لحساب تاني", NotifyHealth.dropText(PushPayload.DROP_OTHER_ACCOUNT))
        assertEquals("الحدث كان اتقال قبل كده", NotifyHealth.dropText(PushPayload.DROP_DUPLICATE))
        assertEquals("الرسالة جت من غير نص", NotifyHealth.dropText(PushPayload.DROP_EMPTY))
        assertEquals("فايربيز قال إن رسايل ضاعت", NotifyHealth.dropText("lost"))
    }

    @Test
    fun anUnknownReasonIsSaidAsItIs() {
        assertEquals("something-new", NotifyHealth.dropText("something-new"))
        assertTrue(NotifyHealth.serverLine(0L, "something-new", now, now).contains("something-new"))
    }

    @Test
    fun aDropWithNoPushBeforeItIsNotSilence() {
        assertEquals(
            "آخر push اتشال: فايربيز قال إن رسايل ضاعت · دلوقتي",
            NotifyHealth.serverLine(0L, "lost", now, now)
        )
    }

    @Test
    fun theAgeReadsInArabic() {
        assertTrue(NotifyHealth.serverLine(now - 30_000L, "", 0L, now).endsWith("دلوقتي"))
        assertTrue(NotifyHealth.serverLine(now - 2 * hour, "", 0L, now).endsWith("قبل ساعتين"))
        assertTrue(NotifyHealth.serverLine(now - 3 * day, "", 0L, now).endsWith("قبل 3 أيام"))
        // ساعة الجهاز ورا السيرفر: «قبل -3 دقايق» ممنوعة.
        assertEquals("واصل · آخر مرة دلوقتي", NotifyHealth.serverLine(now + 5 * minute, "", 0L, now))
    }
}

package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.QUOTA_PAUSE_MS
import com.drbadr.myclinic.core.queuedLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * القفل بالحصة على القرص: مابيروحش مع موت العملية، ومابياخدش الطابور معاه.
 *
 * [QuotaPauseTest] بيقيس القرار النقي. ده بيقيس الحالة اللي العامل بيلاقيها: القفل
 * بيتكتب في `SharedPreferences` قبل ما العملية تموت، والعامل الجديد بيقراه مع الإقلاع،
 * والطابور مابيتغيّرش — الكتابة تفضل `QUEUED` والجملة تفضل جملة الحصة.
 *
 * ## اللي مابيقيسهوش
 * توقيت WorkManager: إن الطلب المحجوز مابيشتغلش قبل معاده محتاج جهاز (أو `work-testing`).
 * اللي هنا بيضمن إن القرار اللي العامل بيبنى عليه موجود على القرص بعد موت العملية.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class OutboxQuotaPauseTest {

    private val t0 = 1_700_000_000_000L

    @Before
    fun setUp() {
        Outbox.init(RuntimeEnvironment.getApplication())
        Outbox.clear()
        Outbox.clearPause()
    }

    private fun prefs() = RuntimeEnvironment.getApplication()
        .getSharedPreferences("outbox", Context.MODE_PRIVATE)

    @Test
    fun aQuotaRefusalLocksTheCloudForOneWindow() {
        val until = Outbox.pauseForQuota(t0)
        assertEquals(t0 + QUOTA_PAUSE_MS, until)
        assertEquals(until, Outbox.pausedUntil)
        assertEquals(QUOTA_PAUSE_MS, Outbox.pauseRemaining(t0))
    }

    @Test
    fun theLockIsOnDiskBeforeTheProcessCanDie() {
        Outbox.pauseForQuota(t0)
        assertEquals(
            "القفل في الذاكرة بس — أول كتابة بعد موت العملية هتضرب على حساب مقفول",
            t0 + QUOTA_PAUSE_MS,
            prefs().getLong("paused_until", 0L)
        )
    }

    @Test
    fun aNewProcessReadsTheLockBack() {
        val until = t0 + QUOTA_PAUSE_MS
        Outbox.clearPause()
        // اللي سابته العملية اللي قبل كده على القرص.
        prefs().edit().putLong("paused_until", until).apply()
        Outbox.init(RuntimeEnvironment.getApplication())
        assertEquals(
            "العامل الجديد ماقراش القفل — هيفتح ويضرب على السحابة المقفولة",
            until,
            Outbox.pausedUntil
        )
    }

    @Test
    fun theQueueStaysWholeWhileTheCloudIsLocked() {
        Outbox.enqueue("payments", "pay1", mapOf("amount" to 300.0), "uid1")
        Outbox.enqueue("bookings", "bk1", mapOf("date" to "2026-12-28"), "uid1")
        Outbox.pauseForQuota(t0)

        assertEquals("القفل شال كتابة من الطابور", 2, Outbox.pendingCount("uid1"))
        assertTrue(Outbox.pendingIds("payments").contains("pay1"))
        assertTrue(Outbox.pendingIds("bookings").contains("bk1"))
        assertEquals(2, Outbox.all().size)
    }

    @Test
    fun theScreenStillSaysTheCloudIsClosedNotTheNetwork() {
        Outbox.noteFailure(IllegalStateException("quota"))
        assertEquals("IllegalStateException", Outbox.lastFailureCode)
        // الكود اللي فايربيز بترجّعه هو اللي بيغيّر الجملة — نفس مسار queuedLabel.
        assertEquals(
            "مستني السحابة تفتح — الحد اليومي خلص",
            queuedLabel("RESOURCE_EXHAUSTED")
        )
        assertTrue(queuedLabel("RESOURCE_EXHAUSTED") != queuedLabel(null))
    }

    @Test
    fun aSendThatGoesThroughClearsTheLock() {
        Outbox.pauseForQuota(t0)
        Outbox.noteSent()
        assertEquals(0L, Outbox.pausedUntil)
        assertEquals(0L, prefs().getLong("paused_until", 0L))
    }

    @Test
    fun anExpiredLockIsRemovedNotLeftOnDisk() {
        Outbox.pauseForQuota(t0)
        val after = t0 + QUOTA_PAUSE_MS
        assertEquals(0L, Outbox.pauseRemaining(after))
        Outbox.clearExpiredPause(after)
        assertEquals(0L, Outbox.pausedUntil)
        assertEquals(
            "علامة وقتها عدّى فضلت على القرص — لو الساعة رجعت شوية هتمنع محاولة من غير سبب",
            0L,
            prefs().getLong("paused_until", 0L)
        )
    }
}

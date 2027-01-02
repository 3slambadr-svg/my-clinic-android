package com.drbadr.myclinic

import com.drbadr.myclinic.core.MigrateCheck
import com.drbadr.myclinic.core.MigrateGate
import com.drbadr.myclinic.core.MigrateProbe
import com.drbadr.myclinic.core.MigrateProbes
import com.drbadr.myclinic.core.MigrateStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * بوابة «انقل للتطبيق الجديد» من غير جهاز ولا Firebase: الترتيب، والتوقف عند أول
 * أحمر، ومهلة الستين ثانية اللي بتبدأ من القراية الناجحة من السيرفر.
 *
 * اللي مش مقيس هنا ومكتوب صريح: القراية الحقيقية من السيرفر والطابور — دي في
 * [com.drbadr.myclinic.core.CloudMigrateProbes] ومحتاجة جهاز وشبكة.
 */
class MigrateGateTest {

    private class Fake(
        var account: MigrateProbe = MigrateProbe(true, "نفس الحساب"),
        var server: MigrateProbe = MigrateProbe(true, "السيرفر تمام"),
        var inFlight: MigrateProbe = MigrateProbe(true, "مفيش حاجة في الهوا"),
        var readable: MigrateProbe = MigrateProbe(true, "الطابور بيفك"),
        var empty: MigrateProbe = MigrateProbe(true, "الطابور فاضي"),
        var payments: MigrateProbe = MigrateProbe(true, "مفيش تعارض")
    ) : MigrateProbes {
        val calls = mutableListOf<MigrateCheck>()

        override suspend fun account(): MigrateProbe {
            calls += MigrateCheck.ACCOUNT
            return account
        }

        override suspend fun server(): MigrateProbe {
            calls += MigrateCheck.SERVER
            return server
        }

        override suspend fun drainWrites(budgetMs: Long): MigrateProbe {
            calls += MigrateCheck.IN_FLIGHT
            return inFlight
        }

        override fun queueReadable(): MigrateProbe {
            calls += MigrateCheck.QUEUE_READABLE
            return readable
        }

        override fun queueEmpty(): MigrateProbe {
            calls += MigrateCheck.QUEUE_EMPTY
            return empty
        }

        override fun payments(): MigrateProbe {
            calls += MigrateCheck.PAYMENTS
            return payments
        }
    }

    /** كل حاجة تمام: الستة أخضر، والترتيب هو ترتيب التعريف بالحرف. */
    @Test
    fun allSixGreenInOrder() = runBlocking {
        val f = Fake()
        val report = MigrateGate.run(f)
        assertEquals(MigrateCheck.values().toList(), f.calls)
        assertTrue(report.green)
        assertTrue(report.settled)
        assertFalse(report.timedOut)
        assertNull(report.firstRed)
        assertEquals(6, report.rows.size)
    }

    /** أول أحمر بيوقف اللي بعده، والباقي «متوقف» مش «أخضر». */
    @Test
    fun firstRedStopsTheRest() = runBlocking {
        val f = Fake(account = MigrateProbe(false, "آخر حساب فتح على الجهاز مش الحساب ده"))
        val report = MigrateGate.run(f)
        assertEquals(listOf(MigrateCheck.ACCOUNT), f.calls)
        assertFalse(report.green)
        assertTrue(report.settled)
        assertEquals(MigrateStatus.RED, report.rows[0].status)
        assertEquals("آخر حساب فتح على الجهاز مش الحساب ده", report.rows[0].detail)
        report.rows.drop(1).forEach { assertEquals(MigrateStatus.SKIPPED, it.status) }
        // «فاضي» مش «تمام»: صف متوقف مش أخضر.
        assertFalse(report.rows.all { it.status == MigrateStatus.GREEN })
    }

    /** السيرفر أحمر: مفيش أي فحص بعده بيتنفّذ (كلهم بيقروا منه). */
    @Test
    fun serverRedStopsBeforeTheReads() = runBlocking {
        val f = Fake(server = MigrateProbe(false, "السيرفر مش رادّ"))
        val report = MigrateGate.run(f)
        assertEquals(listOf(MigrateCheck.ACCOUNT, MigrateCheck.SERVER), f.calls)
        assertEquals(MigrateStatus.RED, report.rows[1].status)
        assertEquals(MigrateStatus.SKIPPED, report.rows[2].status)
    }

    /**
     * المهلة بتبدأ من القراية الناجحة: الساعة بتقفز ٦٠ ثانية بعد ما وقت القراية
     * يتسجّل، فالفحص اللي بعده بيلاقي صفر فاضل → أحمر بمهلة، ومفيش فحص بعده.
     */
    @Test
    fun timeoutAfterTheServerReadIsRedAndLeavesTheRest() = runBlocking {
        // النداء الأول هو اللي بيسجّل وقت القراية، والتاني هو اللي بيحسب الفاضل.
        var ticks = 0
        val clock = { if (ticks++ == 0) 10_000L else 70_000L }
        val f = Fake()
        val report = MigrateGate.run(f, clock = clock)
        assertEquals(listOf(MigrateCheck.ACCOUNT, MigrateCheck.SERVER), f.calls)
        assertTrue(report.timedOut)
        assertEquals(MigrateStatus.RED, report.rows[2].status)
        assertEquals(MigrateGate.TIMEOUT_TEXT, report.rows[2].detail)
        assertEquals(MigrateStatus.SKIPPED, report.rows[3].status)
        assertFalse(report.green)
    }

    /** المهلة مش من فتح الشاشة: ٥٩ ثانية عدّت والسيرفر لسه جديد = الفحص بيكمّل. */
    @Test
    fun timeoutDoesNotFireBeforeSixtySeconds() = runBlocking {
        var ticks = 0
        val clock = { if (ticks++ == 0) 10_000L else 69_000L }   // +٥٩ ثانية
        val f = Fake()
        val report = MigrateGate.run(f, clock = clock)
        assertEquals(6, f.calls.size)
        assertFalse(report.timedOut)
        assertTrue(report.green)
    }

    /** الطابور اللي فيه سجل بيوقف البوابة قبل ما توصل للدفعات. */
    @Test
    fun queueNotEmptyStopsBeforePayments() = runBlocking {
        val f = Fake(empty = MigrateProbe(false, "٣ سجل لسه ماطلعش للسحابة · ١ للحساب اللي فاتح"))
        val report = MigrateGate.run(f)
        assertFalse(f.calls.contains(MigrateCheck.PAYMENTS))
        assertEquals(MigrateStatus.RED, report.rows[4].status)
        assertEquals(MigrateStatus.SKIPPED, report.rows[5].status)
    }

    /** حساب المهلة نفسه: صفر قبل القراية، والعدد بالظبط بعدها. */
    @Test
    fun remainingCountsDownFromTheServerRead() {
        assertEquals(0L, MigrateGate.remainingMs(0L, 999_999L))
        assertEquals(MigrateGate.TIMEOUT_MS, MigrateGate.remainingMs(1_000L, 1_000L))
        assertEquals(1L, MigrateGate.remainingMs(1_000L, 60_999L))
        assertEquals(0L, MigrateGate.remainingMs(1_000L, 61_000L))
    }

    /** الشاشة بترسم الصفوف وهي بتتحرك: كل فحص بيتبلّغ عنه مش بعد ما الكل يخلص. */
    @Test
    fun stepsAreReportedWhileRunning() = runBlocking {
        val f = Fake()
        val seen = mutableListOf<Int>()
        MigrateGate.run(f, onStep = { seen += it.rows.count { r -> r.status == MigrateStatus.GREEN } })
        assertTrue(seen.isNotEmpty())
        // آخر تبليغ لازم يكون الستة كلهم أخضر.
        assertEquals(6, seen.last())
    }
}

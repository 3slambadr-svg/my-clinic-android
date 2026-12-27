package com.drbadr.myclinic

import com.drbadr.myclinic.core.PresenceBeat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * متى بيكتب التطبيق نبضة حضوره، وكام مرة في اليوم.
 *
 * الشروط من الدكتور ٢٧/١٢: الإيقاع ٢.٥ دقيقة، في المقدمة بس، ومفيش كتابة لو
 * مفيش تغيير. القرار كله في [PresenceBeat.shouldBeat]، فبيتقاس هنا من غير شبكة
 * ومن غير جهاز.
 */
class PresenceBeatTest {

    private val now = 1_800_000_000_000L

    @Test
    fun theFirstBeatAfterOpeningTheAppAlwaysWrites() {
        assertTrue(PresenceBeat.shouldBeat(lastWriteAt = 0L, now = now, wasOnline = null, online = true))
    }

    @Test
    fun aFreshBeatIsNotRewritten() {
        val justWrote = now - 60_000
        assertFalse(
            "نبضة عمرها دقيقة مش محتاجة تتكتب تاني، دي كتابة على الفاضي",
            PresenceBeat.shouldBeat(justWrote, now, wasOnline = true, online = true)
        )
    }

    @Test
    fun theBeatLandsExactlyOnTheWindow() {
        val edge = now - PresenceBeat.EVERY_MS
        assertTrue(PresenceBeat.shouldBeat(edge, now, wasOnline = true, online = true))
        assertFalse(PresenceBeat.shouldBeat(edge + 1, now, wasOnline = true, online = true))
    }

    @Test
    fun aStateChangeWritesImmediatelyEvenRightAfterABeat() {
        val justWrote = now - 5_000
        assertTrue(
            "قفل التطبيق لازم يتكتب على طول، مش يستنى الإيقاع",
            PresenceBeat.shouldBeat(justWrote, now, wasOnline = true, online = false)
        )
        assertTrue(PresenceBeat.shouldBeat(justWrote, now, wasOnline = false, online = true))
    }

    @Test
    fun theIntervalIsTheSameAsTheVisibleWindow() {
        assertEquals(150_000L, PresenceBeat.EVERY_MS)
        assertEquals(PresenceBeat.EVERY_MS, PresenceBeat.TICK_MS * 5)
    }

    /** الرقم اللي بيتقال للدكتور: ٨ ساعات في المقدمة = ١٩٢ كتابة، وتلات حسابات = ٥٧٦. */
    @Test
    fun eightHoursOfUseIs192WritesPerAccount() {
        assertEquals(192, PresenceBeat.writesPerDay(8))
        assertEquals(576, PresenceBeat.writesPerDay(8) * 3)
        assertTrue("لسه أقل من ٣٪ من حد فايربيز المجاني (٢٠٠٠٠ كتابة في اليوم)", 576 < 20_000 / 30)
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Presence
import com.drbadr.myclinic.core.PresenceText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * حالة كل حساب تحت اسمه في «المستخدمين والصلاحيات» — نفس منطق الصفحة بالحرف.
 *
 * اللي بيتقاس هنا تلات حالات بس، وكلها من `presenceText` في الصفحة:
 * مفيش مستند («لسه مفتحش التطبيق»)، نبضة جديدة («فاتح دلوقتي»)، ونبضة قديمة
 * (آخر ظهور بتاريخ ووقت حقيقيين). الوقت بيتكتب من `at` اللي في المستند، مش من
 * «دلوقتي» — حساب مقفول من ساعة مايتقالش عليه «فاتح».
 */
class PresenceTextTest {

    /** لحظة ثابتة: 27/12/2026 الساعة 19:00 بتوقيت القاهرة. */
    private val now = Instant.parse("2026-12-27T17:00:00Z").toEpochMilli()

    @Test
    fun noDocumentSaysHeNeverOpenedIt() {
        assertEquals("مش فاتح — لسه مفتحش التطبيق", PresenceText.label(null, now))
        assertEquals(
            "مستند بلا وقت مش «فاتح» — هو مستند ناقص",
            "مش فاتح — لسه مفتحش التطبيق",
            PresenceText.label(Presence(uid = "u1", online = true, atMillis = 0L), now)
        )
    }

    @Test
    fun aBeatInsideTheWindowIsOpenNow() {
        val p = Presence("u1", online = true, atMillis = now - 60_000)
        assertTrue(PresenceText.isLive(p, now))
        assertEquals("فاتح دلوقتي", PresenceText.label(p, now))
    }

    /** الحد نفسه: ٢.٥ دقيقة مسموحة، وأي حاجة بعدها لأ. */
    @Test
    fun theWindowIsTwoAndAHalfMinutes() {
        val edge = Presence("u1", online = true, atMillis = now - PresenceText.LIVE_WINDOW_MS)
        val past = Presence("u1", online = true, atMillis = now - PresenceText.LIVE_WINDOW_MS - 1)
        assertTrue("على الحد بالظبط لسه فاتح", PresenceText.isLive(edge, now))
        assertFalse("مليمتر بعد الحد مش فاتح", PresenceText.isLive(past, now))
        assertEquals(150_000L, PresenceText.LIVE_WINDOW_MS)
    }

    /** نبضة «مش فاتح» جديدة (قفل التطبيق) مش «فاتح دلوقتي» حتى لو عمرها ثانية. */
    @Test
    fun anExplicitOfflineBeatIsNeverOpenNow() {
        val p = Presence("u1", online = false, atMillis = now - 1_000)
        assertFalse(PresenceText.isLive(p, now))
        assertTrue(PresenceText.label(p, now).startsWith("مش فاتح أو مش متصل · آخر ظهور "))
    }

    /** آخر ظهور بيتكتب بالتاريخ والوقت اللي في المستند، 12 ساعة بـ ص/م. */
    @Test
    fun anOldBeatCarriesTheRealTimeNotTheCurrentOne() {
        val at = Instant.parse("2026-12-27T14:05:00Z").toEpochMilli()
        val label = PresenceText.label(Presence("u1", online = true, atMillis = at), now)
        assertEquals("مش فاتح أو مش متصل · آخر ظهور " + Fmt.dateTime(Instant.ofEpochMilli(at)), label)
        assertFalse("الوقت اللي في النص مش وقت دلوقتي", label.contains(Fmt.dateTime(Instant.ofEpochMilli(now))))
    }
}

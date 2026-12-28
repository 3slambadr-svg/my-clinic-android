package com.drbadr.myclinic

import com.drbadr.myclinic.core.SyncTone
import com.drbadr.myclinic.core.syncBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * شارة «المزامنة السحابية»: الحالة اللي بتتقال وامتى.
 *
 * العيب اللي التست ده بيثبته: الشارة كانت بتتحسب من `Cloud.isReady() && enabled` بس،
 * فكانت «☁️ متزامن» على تليفون النت واقف عليه — نفس الشكل بالحرف. الشكلين لازم
 * يختلفوا، واللي بيتسجل والنت واقع مايتقالش عليه «متزامن».
 */
class SyncBadgeTest {

    @Test
    fun noNetworkSaysNotConnectedEvenWhenCloudIsReadyAndSyncIsOn() {
        val b = syncBadge(cloudReady = true, enabled = true, online = false, pending = 0)
        assertEquals("مفيش شبكة = مش متصل", "⚠️ مش متصل", b.label)
        assertEquals(SyncTone.OFFLINE, b.tone)
    }

    @Test
    fun theTwoShapesAreDifferent() {
        val online = syncBadge(true, true, true, 0)
        val offline = syncBadge(true, true, false, 0)
        assertNotEquals("الشارة لازم تتغيّر مع الشبكة", online.label, offline.label)
        assertNotEquals(online.tone, offline.tone)
    }

    @Test
    fun networkUpAndNothingWaitingIsTheOnlySyncedState() {
        val b = syncBadge(true, true, true, 0)
        assertEquals("☁️ متزامن", b.label)
        assertEquals(SyncTone.OK, b.tone)
    }

    @Test
    fun waitingEditsAreNotCalledSynced() {
        val b = syncBadge(true, true, true, 3)
        assertEquals("فيه شغل مستني = بيزامن، مش متزامن", "⏳ بيزامن…", b.label)
        assertEquals(SyncTone.BUSY, b.tone)
        assertNotEquals("ممنوع «متزامن» وفيه تعديلات مستنية", "☁️ متزامن", b.label)
    }

    @Test
    fun offlineWinsOverWaitingEdits() {
        val b = syncBadge(true, true, false, 5)
        assertEquals("النت واقع الأول، والطابور بيتشرح في سطره", "⚠️ مش متصل", b.label)
    }

    @Test
    fun waitingCountTakesTheArabicForm() {
        assertEquals("تعديل واحد لسه على التليفون ومستني يطلع للسحابة.", syncBadge(true, true, true, 1).body)
        assertEquals("تعديلين لسه على التليفون ومستنيين يطلعوا للسحابة.", syncBadge(true, true, true, 2).body)
        assertEquals(
            "7 تعديلات لسه على التليفون ومستنية تطلع للسحابة.",
            syncBadge(true, true, true, 7).body
        )
        assertEquals(
            "11 تعديل لسه على التليفون ومستني يطلع للسحابة.",
            syncBadge(true, true, true, 11).body
        )
    }

    @Test
    fun aBuildWithoutCloudSaysLocalNotSynced() {
        val b = syncBadge(cloudReady = false, enabled = true, online = true, pending = 0)
        assertEquals("📱 محلي", b.label)
        assertEquals(SyncTone.LOCAL, b.tone)
    }

    @Test
    fun syncTurnedOffIsItsOwnState() {
        val b = syncBadge(cloudReady = true, enabled = false, online = true, pending = 2)
        assertEquals("موقوف", b.label)
        assertEquals(SyncTone.OFF, b.tone)
    }
}

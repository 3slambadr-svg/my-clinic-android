package com.drbadr.myclinic

import com.drbadr.myclinic.core.NotifyAsk
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * إذن الإشعارات: القرار النقي — إمتى نسأل، وإمتى نفتح إعدادات النظام.
 *
 * العيب اللي التستات دي بتقفله: الإذن ماكانش بيتطلب غير من زرار، فلو الدكتور ما داسش
 * عليه مفيش بانر بيظهر لأي نوع. وبعد رفضين، الزرار كان بينادي طلب ما بيسألش.
 */
class NotifyAskTest {

    @Test
    fun asksOnceOnAndroid13AndAboveAfterSignIn() {
        assertTrue(NotifyAsk.shouldAsk(33, granted = false, askedBefore = false, demo = false))
        assertTrue(NotifyAsk.shouldAsk(34, granted = false, askedBefore = false, demo = false))
    }

    @Test
    fun neverAsksTwiceOrWhenAlreadyGranted() {
        assertFalse(NotifyAsk.shouldAsk(33, granted = false, askedBefore = true, demo = false))
        assertFalse(NotifyAsk.shouldAsk(33, granted = true, askedBefore = false, demo = false))
    }

    @Test
    fun neverAsksBelowAndroid13() {
        assertFalse(NotifyAsk.shouldAsk(32, granted = false, askedBefore = false, demo = false))
    }

    @Test
    fun neverAsksOnTheDemoBuildTheLanesRun() {
        assertFalse(NotifyAsk.shouldAsk(34, granted = false, askedBefore = false, demo = true))
    }

    @Test
    fun theFirstEverAskIsNotMistakenForAPermanentRefusal() {
        // قبل أول طلب، shouldShowRequestPermissionRationale بترجع false برضه — والفرق
        // الوحيد هو «اتسأل قبل كده».
        assertFalse(
            NotifyAsk.openSettingsInsteadOfAsking(
                33, granted = false, askedBefore = false, canShowRationale = false
            )
        )
    }

    @Test
    fun aSecondRefusalOpensTheSystemSettingsInsteadOfAsking() {
        assertTrue(
            NotifyAsk.openSettingsInsteadOfAsking(
                33, granted = false, askedBefore = true, canShowRationale = false
            )
        )
    }

    @Test
    fun whileTheSystemStillShowsTheDialogWeKeepAsking() {
        assertFalse(
            NotifyAsk.openSettingsInsteadOfAsking(
                33, granted = false, askedBefore = true, canShowRationale = true
            )
        )
    }

    @Test
    fun grantedMeansNothingToDo() {
        assertFalse(
            NotifyAsk.openSettingsInsteadOfAsking(
                33, granted = true, askedBefore = true, canShowRationale = false
            )
        )
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.queuedLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * جملة الكتابة المستنية بتتبع سبب الفشل، مش سبب مفترض.
 *
 * «هيتبعت لما النت يرجع» كانت بتتقال حتى والسحابة مقفولة بالحصة والنت سليم — الدكتور
 * يدوّر على عطل في الإنترنت وهو مش موجود. الفحص ده بيثبت إن الكود اللي جاي من فايربيز
 * هو اللي بيغيّر الجملة.
 */
class QueuedLabelTest {

    @Test
    fun theDailyQuotaLockSaysTheCloudIsClosedNotTheNetwork() {
        assertEquals(
            "مستني السحابة تفتح — الحد اليومي خلص",
            queuedLabel("RESOURCE_EXHAUSTED")
        )
    }

    @Test
    fun anOrdinaryFailureStillSaysItWaitsForTheNetwork() {
        assertEquals("هيتبعت لما النت يرجع", queuedLabel("UNAVAILABLE"))
        assertEquals("هيتبعت لما النت يرجع", queuedLabel(null))
    }

    @Test
    fun theQuotaSentenceDoesNotPromiseTheNetworkIsTheProblem() {
        val quota = queuedLabel("RESOURCE_EXHAUSTED")
        assertTrue(
            "جملة القفل ممنوع تقول «النت»: النت سليم والسحابة هي المقفولة",
            !quota.contains("النت")
        )
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.Diagnostics
import com.drbadr.myclinic.core.Guards
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagnosticsTimingTest {
    @Test
    fun lockTimingSurvivesPrivacySanitizingAtRecordAndExport() {
        val diagnostics = Diagnostics()
        diagnostics.recordAutoLockTiming(elapsedMinutes = 10.5, thresholdMinutes = 5)

        val expected = "قفل تلقائي بعد 10.5 دقيقة في الخلفية (الحد 5)"
        assertEquals(expected, diagnostics.all().first().cause)
        assertTrue(diagnostics.export().contains(expected))
    }

    @Test
    fun ordinaryNumericCausesAreStillRedacted() {
        val diagnostics = Diagnostics()
        diagnostics.record(
            Guards.LOCK,
            "قفل تلقائي بعد 10.5 دقيقة في الخلفية (الحد 5)",
            "اتقفل"
        )

        val expected = "قفل تلقائي بعد [رقم] دقيقة في الخلفية (الحد [رقم])"
        assertEquals(expected, diagnostics.all().first().cause)
        assertFalse(diagnostics.export().contains("10.5"))
        assertFalse(diagnostics.export().contains("الحد 5"))
    }
}

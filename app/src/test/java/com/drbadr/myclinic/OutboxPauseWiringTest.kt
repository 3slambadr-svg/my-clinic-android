package com.drbadr.myclinic

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * السلكة: العامل بيسأل القفل **قبل** أي إرسال، والجدولة بتحترمه.
 *
 * [QuotaPauseTest] و[OutboxQuotaPauseTest] بيقيسوا القرار والحالة. مابيقيسوش إن العامل
 * فعلاً بيسأل قبل ما يبعت، ولا إن `schedule()` بتحجز بمعاد بدل ما تجدول دلوقتي — وده
 * بالظبط اللي بيرجّع العطل: دالة قفل صح ماحدش بينده عليها.
 *
 * فحص ستاتيكي زي [QueueLabelWiringTest]: بيقرا كود `Outbox.kt` نفسه، وبيفشل لو الترتيب
 * اتكسر أو الحجز اتحوّل لجدولة فورية.
 */
class OutboxPauseWiringTest {

    private fun source(): String {
        val candidates = listOf(
            File("app/src/main/java/com/drbadr/myclinic/core/Outbox.kt"),
            File("src/main/java/com/drbadr/myclinic/core/Outbox.kt")
        )
        val f = candidates.firstOrNull { it.isFile }
            ?: run { fail("مش لاقي Outbox.kt من ${File(".").absolutePath}"); error("unreachable") }
        return f.readText()
    }

    @Test
    fun theWorkerAsksTheGateBeforeItTouchesTheCloud() {
        val doWork = source().substringAfter("override suspend fun doWork()")
        val gate = doWork.indexOf("outboxStart(")
        val send = doWork.indexOf("Cloud.db()")
        assertTrue("العامل مابيسألش قفل الحصة خالص", gate >= 0)
        assertTrue("العامل بيبعت قبل ما يسأل القفل — القفل مالوش معنى", send > gate)
    }

    @Test
    fun aLockedRunIsBookedForItsTimeInsteadOfNow() {
        val schedule = source().substringAfter("fun schedule()").substringBefore("\n    }")
        assertTrue(
            "schedule() مش بتحجز بمعاد: الطلب بيتنفذ دلوقتي والسحابة مقفولة",
            schedule.contains("setInitialDelay(")
        )
        assertTrue(
            "الجدولة المحجوزة مش بتستبدل اللي قبلها — طلبات بتتراكم كل كتابة",
            schedule.contains("ExistingWorkPolicy.REPLACE")
        )
    }

    @Test
    fun aQuotaRefusalIsWhatSetsTheLock() {
        val doWork = source().substringAfter("override suspend fun doWork()")
        assertTrue(
            "مفيش `pauseForQuota()` في العامل: القفل عمره ما بيتسجل",
            doWork.contains("pauseForQuota()")
        )
        assertTrue(
            "القفل بيتسجل من غير ما يشوف كود الحصة",
            doWork.contains("quotaExhausted(")
        )
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.HealthCheck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * فحص الأعطال كل نص ساعة — القرار النقي.
 *
 * العيب اللي التستات دي بتقفله: النوع ده ماكانش موجود خالص. اللي كان موجود إشعارات
 * على مسار الفشل نفسه، وكلها بتسكت في الحالة اللي الفحص ده بيكتب عشانها: مفيش قراية،
 * أو مفيش نجاح للباكب، أو خطأ اتقال والإذن كان مقفول.
 */
class HealthCheckTest {

    private val now = 1_800_000_000_000L
    private val minute = 60_000L
    private val hour = 60L * minute

    private fun problems(
        signedIn: Boolean = true,
        online: Boolean = true,
        cloudAge: Long? = 2L * minute,
        backupAge: Long? = 2L * hour,
        errorFresh: Boolean = false,
        label: String = "المزامنة"
    ) = HealthCheck.problems(
        now = now,
        signedIn = signedIn,
        online = online,
        lastCloudReadAt = cloudAge?.let { now - it } ?: 0L,
        lastBackupOkAt = backupAge?.let { now - it } ?: 0L,
        errorFresh = errorFresh,
        lastErrorLabel = label
    )

    @Test
    fun aHealthyDeviceHasNothingToSay() {
        assertTrue(problems().isEmpty())
    }

    @Test
    fun signedOutMeansNothingToCheck() {
        assertTrue(problems(signedIn = false, cloudAge = 5L * hour, backupAge = 40L * hour).isEmpty())
    }

    @Test
    fun offlineIsNotBlamedOnTheCloud() {
        // النت مقطوع = مفيش قراية. «السحابة واقفة» هنا كذبة، وهي بالظبط اللي كانت
        // هتخلّي التنبيه مايتصدقش.
        val p = problems(online = false, cloudAge = 5L * hour)
        assertTrue(p.none { it.key == HealthCheck.CLOUD })
    }

    @Test
    fun noReadForHalfAnHourOnlineIsACloudProblem() {
        val p = problems(cloudAge = 40L * minute)
        assertEquals(1, p.count { it.key == HealthCheck.CLOUD })
    }

    @Test
    fun aFreshInstallIsNotAFault() {
        // 0 = لسه مفيش قراءة ولا نجاح: تثبيت جديد، مش عطل.
        assertTrue(problems(cloudAge = null, backupAge = null).isEmpty())
    }

    @Test
    fun aBackupThatStoppedSucceedingIsReported() {
        assertEquals(1, problems(backupAge = 27L * hour).count { it.key == HealthCheck.BACKUP })
        assertTrue(problems(backupAge = 25L * hour).none { it.key == HealthCheck.BACKUP })
    }

    @Test
    fun aFreshUnseenErrorIsReportedOnce() {
        val p = problems(errorFresh = true, label = "النسخ الاحتياطي")
        assertEquals(1, p.count { it.key == HealthCheck.ERRORS })
        assertTrue(p.first { it.key == HealthCheck.ERRORS }.body.contains("النسخ الاحتياطي"))
    }

    @Test
    fun theGapsKeepItFromBecomingNoise() {
        // نص ساعة تشغيل، وتلات تنبيهات ليهم فواصل مختلفة — مش تنبيه كل جولة.
        assertEquals(3L * hour, HealthCheck.CLOUD_GAP_MS)
        assertEquals(12L * hour, HealthCheck.BACKUP_GAP_MS)
        assertEquals(6L * hour, HealthCheck.ERROR_GAP_MS)
        assertEquals(25L * minute, HealthCheck.CLOUD_STALE_MS)
        assertEquals(26L * hour, HealthCheck.BACKUP_SILENT_MS)
    }
}

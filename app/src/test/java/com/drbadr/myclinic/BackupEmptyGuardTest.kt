package com.drbadr.myclinic

import com.drbadr.myclinic.core.BackupPayload
import com.drbadr.myclinic.core.DriveBackup
import com.drbadr.myclinic.core.TokenSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * حارس النسخة الفاضية.
 *
 * **الثغرة:** التطبيق كان بيرفع نسخة بصفر سجلات على درايف (قراية فشلت في صمت، أو
 * مستودع فاضي)، وبعد كل رفع بينادي `prune` اللي بيشيل الأقدم فوق الـ15 — يعني النسخة
 * الفاضية بتقفل مكان نسخة سليمة، و١٥ نسخة فاضية بتمسح تاريخ النسخ كله. الصفحة بترفض
 * النسخة دي (`backup.js`: `if (!total) skipped`) والتطبيق ماكانش.
 *
 * الفحص قبل أي طلب شبكة: مفيش فولدر بيتحل، ومفيش ملف بيتكتب، ومفيش `prune`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BackupEmptyGuardTest {

    private fun json(vararg pairs: Pair<String, Int>): String {
        val parts = pairs.map { (k, n) ->
            "\"" + k + "\":[" + (1..n).joinToString(",") { "{\"id\":\"x$it\"}" } + "]"
        }
        return "{" + parts.joinToString(",") + "}"
    }

    @Test
    fun an_empty_snapshot_counts_as_zero() {
        assertEquals(0, BackupPayload.recordsOf("{}"))
        assertEquals(0, BackupPayload.recordsOf(json("patients" to 0, "payments" to 0)))
    }

    @Test
    fun a_file_we_cannot_read_counts_as_zero_instead_of_throwing() {
        // الحارس اللي بيرمي هو حارس مابيشتغلش.
        assertEquals(0, BackupPayload.recordsOf("مش JSON خالص"))
        assertEquals(0, BackupPayload.recordsOf(""))
    }

    @Test
    fun a_real_snapshot_counts_its_records() {
        assertEquals(3, BackupPayload.recordsOf(json("patients" to 2, "payments" to 1)))
    }

    @Test
    fun an_empty_snapshot_is_never_uploaded_and_never_asks_for_a_token() {
        // التوكن بيتسأل عليه بعد الحارس بس. لو اتسأل، معناها إن الحارس مش قبل الرفع.
        var asked = false
        val tokens = object : TokenSource {
            override fun accessToken(): String? {
                asked = true
                return null
            }
        }
        val r = DriveBackup(tokens, null).backupNow(json("patients" to 0), "clinic-backup-empty.json")
        assertTrue("لازم يرفض", r is DriveBackup.Result.Err)
        assertEquals(
            "النسخة فاضية (٠ سجل) — مش بنرفع نسخة فاضية على درايف",
            (r as DriveBackup.Result.Err).cause
        )
        assertTrue("ممنوع أي طلب شبكة قبل الحارس", !asked)
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.BackupRestore
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.PayMethod
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant

/**
 * الإلغاء في النسخة الاحتياطية: **بيتقري** زي ما بيتكتب، والنسخ القديمة مابتتكسرش.
 *
 * `Drive.paymentsJson` بقى بيكتب `voidedAt` و`voidedBy` (٢٩/١٢)، لكن `BackupRestore`
 * كان بيبني `Payment` من غيرهم — فدفعة اتلغت بقرار تعارض ترجع **فلوس** على المريض
 * بعد أي استرجاع. طلب الدكتور: الحقلين يتحفظوا ويتقروا.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class VoidedBackupRestoreTest {

    private fun backup(withVoided: Boolean): String {
        val pay = JSONObject()
            .put("id", "payx").put("patientId", "px1").put("amount", 500)
            .put("method", PayMethod.CASH.label)
            .put("date", "2026-12-20T10:00:00Z").put("recordedBy", "د. محمود")
        if (withVoided) {
            pay.put("voidedAt", "2026-12-21T09:00:00Z").put("voidedBy", "د. محمود")
        }
        val root = JSONObject().put("version", 2)
            .put("patients", JSONArray().put(JSONObject().put("id", "px1").put("name", "مريض ملغى")))
            .put("payments", JSONArray().put(pay))
        return root.toString()
    }

    @Test
    fun `a voided payment restores as voided, not as money`() {
        val repo = DemoRepo(canBrowsePatients = true)
        val report = BackupRestore.apply(repo, backup(withVoided = true))
        val pay = repo.paymentsOf("px1").single()
        assertNotNull("الإلغاء رجع مع الدفعة — التقرير: " + report.summary(), pay.voidedAt)
        assertEquals("د. محمود", pay.voidedBy)
        assertTrue(pay.isVoided)
        assertEquals("ومش فلوس", 0L, Money(repo).paid("px1"))
    }

    @Test
    fun `an old backup without the field restores a normal payment`() {
        val repo = DemoRepo(canBrowsePatients = true)
        BackupRestore.apply(repo, backup(withVoided = false))
        val pay = repo.paymentsOf("px1").single()
        assertNull("مفيش إلغاء في نسخة قديمة", pay.voidedAt)
        assertEquals(50000L, Money(repo).paid("px1"))
    }

    @Test
    fun `the reader takes the two fields as written`() {
        val o = JSONObject()
            .put("voidedAt", "2026-12-21T09:00:00Z").put("voidedBy", "د. محمود")
        val back = BackupRestore.voidedOf(o)
        assertEquals(Instant.parse("2026-12-21T09:00:00Z"), back.first)
        assertEquals("د. محمود", back.second)
    }

    @Test
    fun `the restore keeps who recorded the payment, whichever name the file uses`() {
        // الكاتب بيكتب `by` (Drive.paymentsJson) — القاري كان بيقرا `recordedBy` وبس.
        val page = JSONObject().put("by", "د. محمود")
        assertEquals("د. محمود", BackupRestore.recordedByOf(page))
        // ونسخة قديمة كتبها التطبيق بالاسم التاني.
        val old = JSONObject().put("recordedBy", "منى (مساعد)")
        assertEquals("منى (مساعد)", BackupRestore.recordedByOf(old))
        // والاتنين مع بعض: `by` هو اللي بيكسب.
        val both = JSONObject().put("by", "د. محمود").put("recordedBy", "منى (مساعد)")
        assertEquals("د. محمود", BackupRestore.recordedByOf(both))
    }

    @Test
    fun `a line with no void fields reads back as not voided`() {
        assertNull(BackupRestore.voidedOf(JSONObject().put("id", "pay2")).first)
        // والحقل اللي شكله مش تاريخ بيتجاهل بدل ما يوقّع الاسترجاع كله.
        assertNull(BackupRestore.voidedOf(JSONObject().put("voidedAt", "مش تاريخ")).first)
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.RecordUpsert
import com.drbadr.myclinic.core.RestoreMerge
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.UpsertOutcome
import com.drbadr.myclinic.core.UpsertResult
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/**
 * دمج النسخة مع الوضع الحالي: تعديل بشرط الوقت، ومفيش كتابة فوق أحدث.
 *
 * اللي بيحرسه: السجل اللي النسخة أحدث منه بيتعدّل بـ`expectUpdatedAtBefore` (فلو حد
 * كتب بعده، السيرفر يرفض)، واللي عندنا أحدث بيتساب، واللي مالهوش وقت مفهوم بيتساب
 * بسبب — ومفيش أي مسح.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RestoreMergeTest {

    private fun doc(id: String, updatedAt: String?, name: String = "اسم"): JSONObject =
        JSONObject().put("id", id).put("name", name).apply { if (updatedAt != null) put("updatedAt", updatedAt) }

    private open class BaseRepo : ClinicRepo {
        override val canBrowsePatients: Boolean get() = true
        override fun patients(): List<Patient> = emptyList()
        override fun patient(id: String): Patient? = null
        override fun bookingsOn(date: LocalDate): List<Booking> = emptyList()
        override fun followUps(): List<FollowUp> = emptyList()
        override fun visitsOf(patientId: String): List<Visit> = emptyList()
        override fun paymentsOf(patientId: String): List<Payment> = emptyList()
        override fun services(): List<Service> = emptyList()
        override fun expenses(): List<Expense> = emptyList()
        override fun supplies(): List<Supply> = emptyList()
        override fun prescriptions(): List<Prescription> = emptyList()
        override fun addPatient(p: Patient): Patient = p
        override fun addBooking(b: Booking) {}
        override fun addPayment(p: Payment): WriteReceipt = WriteReceipt("payments", p.id, WriteState.ACKED)
        override fun addVisit(v: Visit) {}
        override fun deletePatient(id: String) {}
        override fun balance(patientId: String): Double = 0.0
    }

    private class UpsertRepo(private val outcome: UpsertOutcome) : BaseRepo(), RecordUpsert {
        val calls = mutableListOf<Triple<String, String, Long?>>()
        override suspend fun upsertRecord(
            collection: String,
            id: String,
            fields: Map<String, Any?>,
            expectUpdatedAtBefore: Long?
        ): UpsertResult {
            calls += Triple(collection, id, expectUpdatedAtBefore)
            return UpsertResult(outcome, expectUpdatedAtBefore)
        }
    }

    @Test
    fun a_newer_backup_record_is_an_update_with_the_time_we_saw() {
        val backup = mapOf("patients" to listOf(doc("p1", "2027-01-02T10:00:00Z")))
        val current = mapOf("patients" to listOf(doc("p1", "2027-01-01T10:00:00Z")))
        val plan = RestoreMerge.plan(backup, current)
        assertEquals(1, plan.size)
        assertEquals(RestoreMerge.Action.UPDATE, plan[0].action)
        assertTrue("لازم يبعت الوقت اللي شافه", plan[0].expectUpdatedAt != null)
    }

    @Test
    fun a_newer_cloud_record_is_left_alone() {
        val backup = mapOf("patients" to listOf(doc("p1", "2027-01-01T10:00:00Z")))
        val current = mapOf("patients" to listOf(doc("p1", "2027-01-02T10:00:00Z")))
        assertEquals(RestoreMerge.Action.SKIP_NEWER, RestoreMerge.plan(backup, current)[0].action)
    }

    @Test
    fun a_record_without_a_time_is_left_alone_with_a_reason() {
        val backup = mapOf("patients" to listOf(doc("p1", null)))
        val current = mapOf("patients" to listOf(doc("p1", "2027-01-02T10:00:00Z")))
        assertEquals(RestoreMerge.Action.SKIP_NO_TIME, RestoreMerge.plan(backup, current)[0].action)
    }

    @Test
    fun a_record_that_is_not_there_is_not_touched_by_the_merge() {
        // الإضافة مسار `BackupRestore.apply` — الدمج بيتكلم على الموجود بس.
        val backup = mapOf("patients" to listOf(doc("p9", "2027-01-02T10:00:00Z")))
        val current = mapOf("patients" to listOf(doc("p1", "2027-01-02T10:00:00Z")))
        assertTrue(RestoreMerge.plan(backup, current).isEmpty())
    }

    @Test
    fun a_conflict_writes_nothing_and_is_counted() = runBlocking {
        val repo = UpsertRepo(UpsertOutcome.CONFLICT)
        val backup = mapOf("patients" to listOf(doc("p1", "2027-01-02T10:00:00Z")))
        val current = mapOf("patients" to listOf(doc("p1", "2027-01-01T10:00:00Z")))
        val report = RestoreMerge.apply(repo, RestoreMerge.plan(backup, current), null, "k")
        assertEquals(0, report.updated)
        assertEquals(1, report.conflicts)
        assertEquals(1, repo.calls.size)
    }

    @Test
    fun a_repo_that_cannot_upsert_says_so_instead_of_pretending() = runBlocking {
        val repo = BaseRepo()
        val backup = mapOf("patients" to listOf(doc("p1", "2027-01-02T10:00:00Z")))
        val current = mapOf("patients" to listOf(doc("p1", "2027-01-01T10:00:00Z")))
        val report = RestoreMerge.apply(repo, RestoreMerge.plan(backup, current), null, "k")
        assertTrue(report.notSupported)
        assertTrue(report.line().contains("مش مدعوم"))
    }
}

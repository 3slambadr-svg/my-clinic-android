package com.drbadr.myclinic

import com.drbadr.myclinic.core.BackupCanon
import com.drbadr.myclinic.core.BackupCollectionCount
import com.drbadr.myclinic.core.BackupHashes
import com.drbadr.myclinic.core.BackupManifest
import com.drbadr.myclinic.core.BackupMoney
import com.drbadr.myclinic.core.BackupReader
import com.drbadr.myclinic.core.BackupRegistry
import com.drbadr.myclinic.core.BackupRestore
import com.drbadr.myclinic.core.BackupVerify
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.CollectionRead
import com.drbadr.myclinic.core.DocPages
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.PageRefused
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import kotlinx.coroutines.runBlocking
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
import java.time.LocalDate

/**
 * القراية الكاملة، وحد النسخة المقطوعة.
 *
 * **اللي بيحرسه:** مجموعة فيها ٢٥٠٠ سجل بتتقري **كلها** (مفيش سقف ٢٠٠٠)، والصفحة
 * اللي جاية من الكاش أو فيها كتابة معلّقة بتوقف القراية، والعدد اللي مايطابقش
 * بيفشل، والمعرّف المكرر بيفشل. وتاني حاجة: نسخة مقطوعة أو متغيّرة **مابتكتبش
 * ولا سجل**.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BackupReaderTest {

    /** مصدر صفحات مزيف: نفس اللي `BackupReader.readCollection` بيعمل عليه. */
    private class FakePages(
        override val label: String,
        private val docs: List<JSONObject>,
        private val countBefore: Int = docs.size,
        private val countAfter: Int = docs.size,
        private val refuse: String? = null
    ) : DocPages {
        var pages = 0
        var countCalls = 0

        override suspend fun serverCount(): Int {
            countCalls++
            return if (countCalls == 1) countBefore else countAfter
        }

        override suspend fun page(after: String?, size: Int): List<JSONObject> {
            refuse?.let { throw PageRefused(it) }
            pages++
            // **الصفحة الأولى `start = 0` وده مش «آخر الصفحات».** الفحص القديم كان
            // `start <= 0` فبيرجّع فاضي من أول صفحة، والقراية تخلص بصفر سجل —
            // وده كان بيخلّي كل تستات القراية تفشل بسبب الفيك مش بسبب الكود.
            val start = if (after == null) 0 else docs.indexOfFirst { it.optString("id") == after } + 1
            if (after != null && start <= 0) return emptyList()   // آخر مستند: مفيش اللي بعده
            if (start >= docs.size) return emptyList()
            return docs.subList(start, minOf(start + size, docs.size))
        }
    }

    private fun docs(n: Int, name: String = "visits"): List<JSONObject> =
        (0 until n).map { JSONObject().put("id", name + "-" + it).put("price", 100.0) }

    @Test
    fun more_than_two_thousand_records_are_all_read() = runBlocking {
        val src = FakePages("visits", docs(2500))
        val r = BackupReader.readCollection(src)
        assertTrue("لازم يقرا الكل: $r", r is CollectionRead.Ok)
        val ok = r as CollectionRead.Ok
        assertEquals(2500, ok.docs.size)
        assertEquals(2500, ok.count.count)
        // ٢٥٠٠ = ٥ صفحات كاملة (٥٠٠ × ٥) + صفحة فاضية بتقفل الحلقة — يعني مفيش سقف بيقطع.
        assertTrue("عدد الصفحات ${src.pages} مش متوقع", src.pages >= 5)
    }

    @Test
    fun a_duplicate_id_stops_the_read() = runBlocking {
        val list = docs(3).toMutableList()
        list[2] = JSONObject().put("id", "visits-0").put("price", 100.0)
        val r = BackupReader.readCollection(FakePages("visits", list))
        assertTrue(r is CollectionRead.Failed)
        assertTrue((r as CollectionRead.Failed).reason.contains("مكرر"))
    }

    @Test
    fun a_page_from_the_cache_stops_the_read() = runBlocking {
        val r = BackupReader.readCollection(FakePages("visits", docs(3), refuse = "الصفحة جاية من الكاش"))
        assertTrue(r is CollectionRead.Failed)
        assertTrue((r as CollectionRead.Failed).reason.contains("الكاش"))
    }

    @Test
    fun a_count_that_moves_under_us_stops_the_read() = runBlocking {
        val r = BackupReader.readCollection(FakePages("visits", docs(3), countBefore = 3, countAfter = 4))
        assertTrue(r is CollectionRead.Failed)
    }

    @Test
    fun fewer_documents_than_the_server_says_stops_the_read() = runBlocking {
        // السيرفر بيقول ٥ والموجود ٣ — والعدد **قبل وبعد** ٥ (مش ٣)، وإلا الفحص
        // بيقيس «العدد اتغيّر» مش «العدد مش مطابق».
        val r = BackupReader.readCollection(FakePages("visits", docs(3), countBefore = 5, countAfter = 5))
        assertTrue(r is CollectionRead.Failed)
        assertTrue((r as CollectionRead.Failed).reason.contains("اتقرا"))
    }

    // ---------- النسخة المقطوعة ----------

    private class CountingRepo : ClinicRepo {
        var writes = 0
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
        override fun addPatient(p: Patient): Patient { writes++; return p }
        override fun addBooking(b: Booking) { writes++ }
        override fun addPayment(p: Payment): WriteReceipt { writes++; return WriteReceipt("payments", p.id, WriteState.ACKED) }
        override fun addVisit(v: Visit) { writes++ }
        override fun deletePatient(id: String) { writes++ }
        override fun balance(patientId: String): Double = 0.0
    }

    private fun fileText(patientName: String = "مريض"): String {
        val docs = LinkedHashMap<String, List<JSONObject>>()
        BackupRegistry.COLLECTIONS.forEach { name ->
            docs[name] = if (name == "patients") listOf(JSONObject().put("id", "p1").put("name", patientName).put("phone", "0100"))
            else emptyList()
        }
        val body = JSONObject()
        body.put("version", 2)
        body.put("createdAt", "2027-01-02T12:00:00+02:00")
        BackupRegistry.COLLECTIONS.forEach { name ->
            val arr = JSONArray()
            docs[name].orEmpty().forEach { arr.put(it) }
            body.put(name, arr)
        }
        val counts = BackupRegistry.COLLECTIONS.map { n ->
            val c = docs[n].orEmpty().size
            BackupCollectionCount(n, c, c, c)
        }
        val m = BackupManifest(
            schemaVersion = BackupRegistry.SCHEMA_VERSION,
            appVersion = "1.0.0 (2389)",
            projectId = "test-project",
            clinicId = "clinics/main2",
            deviceId = "dev-1",
            backupId = "bk1",
            createdAtEpochMs = 1_767_350_400_000L,
            source = BackupManifest.SOURCE_SERVER,
            revisionStart = "rev-1",
            revisionEnd = "rev-1",
            collections = counts,
            totalDocs = counts.sumOf { it.count },
            docHashes = BackupHashes.ofCollections(docs),
            money = BackupMoney.piasters(docs),
            bodySha256 = BackupCanon.sha256(BackupCanon.of(body)),
            previousBackupId = null,
            previousCounts = emptyMap()
        )
        return BackupVerify.compose(m, body)
    }

    @Test
    fun a_truncated_backup_writes_nothing() {
        val repo = CountingRepo()
        val cut = fileText().substring(0, fileText().length / 2)
        val report = BackupRestore.apply(repo, cut)
        assertNotNull("لازم يقول إن الملف مش مفهوم", report.error)
        assertEquals("مفيش ولا كتابة", 0, repo.writes)
    }

    @Test
    fun a_tampered_backup_writes_nothing() {
        val repo = CountingRepo()
        val tampered = fileText().replace("\"مريض\"", "\"مريض تاني\"")
        val report = BackupRestore.apply(repo, tampered)
        assertNotNull("الملف اللي اتغيّر مابيترجعش", report.error)
        assertEquals("مفيش ولا كتابة", 0, repo.writes)
    }

    @Test
    fun a_verified_backup_still_restores() {
        val repo = CountingRepo()
        val report = BackupRestore.apply(repo, fileText())
        assertNull(report.error)
        assertEquals(1, repo.writes)
    }
}

/**
 * خطة الاسترجاع: اللي هيتضاف، واللي موجود وسايبه، والفروق.
 *
 * الدكتور بيقرر من الأرقام دي قبل ما يدوس «استرجع» — والخطة مابتكتبش حاجة.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RestorePlanTest {

    private class SeededRepo(private val existing: Patient) : ClinicRepo {
        override val canBrowsePatients: Boolean get() = true
        override fun patients(): List<Patient> = listOf(existing)
        override fun patient(id: String): Patient? = if (id == existing.id) existing else null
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

    @Test
    fun the_plan_counts_adds_and_leaves_existing_alone() {
        val root = JSONObject()
        val patients = JSONArray()
            .put(JSONObject().put("id", "p1").put("name", "مريض").put("phone", "0100"))
            .put(JSONObject().put("id", "p2").put("name", "مريض جديد").put("phone", "0111"))
        root.put("patients", patients)
        val repo = SeededRepo(Patient(id = "p1", name = "مريض", phone = "0100"))
        val plan = com.drbadr.myclinic.core.RestorePlan.build(repo, root)
        assertEquals(1, plan.addTotal)
        assertEquals(1, plan.existsTotal)
        assertTrue("مفيش فروق لما الاسم والتليفون زي ما هما", plan.differs.isEmpty())
        assertTrue(plan.line().contains("هيضيف 1"))
    }

    @Test
    fun a_changed_name_shows_up_as_a_named_difference() {
        val root = JSONObject()
        root.put(
            "patients",
            JSONArray().put(JSONObject().put("id", "p1").put("name", "اسم في النسخة").put("phone", "0100"))
        )
        val repo = SeededRepo(Patient(id = "p1", name = "الاسم عند الدكتور", phone = "0100"))
        val plan = com.drbadr.myclinic.core.RestorePlan.build(repo, root)
        assertEquals(listOf("patients/p1"), plan.differs)
    }
}

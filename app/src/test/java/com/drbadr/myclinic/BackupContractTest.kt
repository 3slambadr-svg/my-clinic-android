package com.drbadr.myclinic

import com.drbadr.myclinic.core.BackupCanon
import com.drbadr.myclinic.core.BackupCollectionCount
import com.drbadr.myclinic.core.BackupHashes
import com.drbadr.myclinic.core.BackupManifest
import com.drbadr.myclinic.core.BackupMoney
import com.drbadr.myclinic.core.BackupNaming
import com.drbadr.myclinic.core.BackupRegistry
import com.drbadr.myclinic.core.BackupRun
import com.drbadr.myclinic.core.BackupSyncState
import com.drbadr.myclinic.core.BackupTemp
import com.drbadr.myclinic.core.BackupVerify
import com.drbadr.myclinic.core.KeyValueStore
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * عقد النسخة الاحتياطية.
 *
 * الملف ده بيحرس الحاجات اللي لو اتكسرت النسخة تبقى «تقريبًا»: المانيفست أول مفتاح،
 * بصمة الجسم، هاش كل مستند، المجاميع بالقرش، الأعداد قبل وبعد، والاسم بالتوقيت
 * العالمي. وأهم واحد فيهم: **قايمة المجموعات** — مجموعة بتتكتب في الكود ومش في
 * القايمة معناها نسخة ناقصة بتتقري كاملة.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BackupContractTest {

    /** سجلات النسخة: كل مجموعة بعددها، ودفعة بمبلغ عشان المجاميع تبقى غير صفر. */
    private fun docsOf(vararg pairs: Pair<String, Int> = emptyArray()): Map<String, List<JSONObject>> {
        val wanted = if (pairs.isEmpty()) {
            BackupRegistry.COLLECTIONS.associateWith { if (it == "patients") 3 else 1 }
        } else {
            pairs.toMap()
        }
        val out = LinkedHashMap<String, List<JSONObject>>()
        BackupRegistry.COLLECTIONS.forEach { name ->
            val n = wanted[name] ?: 0
            val docs = ArrayList<JSONObject>(n)
            for (i in 0 until n) {
                val d = JSONObject()
                d.put("id", name + "-" + i)
                when (name) {
                    "patients" -> d.put("name", "مريض " + i).put("phone", "0100000000" + i)
                    "payments" -> d.put("amount", 150.5 + i).put("method", "نقدي")
                    "expenses" -> d.put("amount", 20.0)
                    "visits" -> d.put("price", 300.0).put("discount", 10.0)
                    "discounts" -> d.put("amount", 5.0)
                    "storePays" -> d.put("amount", 75.25)
                }
                docs += d
            }
            out[name] = docs
        }
        return out
    }

    private fun bodyOf(docs: Map<String, List<JSONObject>>): JSONObject {
        val body = JSONObject()
        body.put("version", 2)
        body.put("createdAt", "2027-01-02T12:00:00+02:00")
        BackupRegistry.COLLECTIONS.forEach { name ->
            val arr = JSONArray()
            docs[name].orEmpty().forEach { arr.put(it) }
            body.put(name, arr)
        }
        return body
    }

    private fun manifestOf(docs: Map<String, List<JSONObject>>, rev: String = "rev-1"): BackupManifest {
        val body = bodyOf(docs)
        val counts = BackupRegistry.COLLECTIONS.map { name ->
            val n = docs[name].orEmpty().size
            BackupCollectionCount(name, n, n, n)
        }
        return BackupManifest(
            schemaVersion = BackupRegistry.SCHEMA_VERSION,
            appVersion = "1.0.0 (2389)",
            projectId = "test-project",
            clinicId = "clinics/main2",
            deviceId = "dev-1",
            backupId = "bk1",
            createdAtEpochMs = 1_767_350_400_000L,
            source = BackupManifest.SOURCE_SERVER,
            revisionStart = rev,
            revisionEnd = rev,
            collections = counts,
            totalDocs = counts.sumOf { it.count },
            docHashes = BackupHashes.ofCollections(docs),
            money = BackupMoney.piasters(docs),
            bodySha256 = BackupCanon.sha256(BackupCanon.of(body)),
            previousBackupId = null,
            previousCounts = emptyMap()
        )
    }

    private fun goodFile(): String {
        val docs = docsOf()
        return BackupVerify.compose(manifestOf(docs), bodyOf(docs))
    }

    private fun reason(text: String): String =
        (BackupVerify.check(text) as? BackupVerify.Check.Failed)?.reason ?: ""

    @Test
    fun the_manifest_is_the_first_key_in_the_file() {
        val text = goodFile()
        assertTrue("الملف لازم يبدأ بالمانيفست", text.startsWith("{\"manifest\":{"))
        assertTrue("formatVersion أول حقل في المانيفست", text.startsWith("{\"manifest\":{\"formatVersion\":2"))
    }

    @Test
    fun a_well_formed_file_verifies_and_carries_its_counts() {
        val ok = BackupVerify.check(goodFile())
        assertTrue(ok is BackupVerify.Check.Ok)
        val m = (ok as BackupVerify.Check.Ok).manifest
        assertEquals(BackupRegistry.COLLECTIONS.size, m.collections.size)
        assertEquals(3, m.collections.first { it.name == "patients" }.count)
        // هاش لكل مستند، ومجاميع بالقرش.
        assertEquals(m.totalDocs, m.docHashes.size)
        assertTrue("المجاميع لازم تبقى موجودة", m.money.isNotEmpty())
        assertNotNull(BackupVerify.verified(goodFile()))
    }

    @Test
    fun changing_one_record_breaks_the_fingerprint() {
        val text = goodFile().replace("\"patients-0\"", "\"patients-0x\"")
        assertTrue(reason(text).contains("بصمة"))
    }

    @Test
    fun a_document_that_does_not_match_its_hash_is_named() {
        // الجسم زي ما هو (بصمته سليمة)، وهاش مستند واحد اتغيّر في المانيفست:
        // التحقق لازم يقول اسم المسار، مش «فيه اختلاف».
        val docs = docsOf()
        val m = manifestOf(docs)
        val tampered = m.copy(docHashes = m.docHashes + ("patients/patients-1" to "0".repeat(64)))
        val r = reason(BackupVerify.compose(tampered, bodyOf(docs)))
        assertTrue("السبب لازم يسمّي المستند: $r", r.contains("patients/patients-1"))
    }

    @Test
    fun money_off_by_one_piaster_is_refused() {
        val docs = docsOf()
        val m = manifestOf(docs)
        val short = m.copy(money = m.money + ("payments" to (m.money.getValue("payments") - 1L)))
        val r = reason(BackupVerify.compose(short, bodyOf(docs)))
        assertTrue("قرش واحد فرق لازم يبان: $r", r.contains("المجاميع"))
    }

    @Test
    fun a_count_that_disagrees_with_the_manifest_is_refused() {
        val docs = docsOf()
        val m = manifestOf(docs)
        val lying = m.copy(
            collections = m.collections.map {
                if (it.name == "patients") it.copy(count = 9, serverCountBefore = 9, serverCountAfter = 9) else it
            }
        )
        assertTrue(reason(BackupVerify.compose(lying, bodyOf(docs))).isNotBlank())
    }

    @Test
    fun a_file_without_a_manifest_is_not_a_verified_backup() {
        assertTrue(BackupVerify.check("{\"version\":2,\"patients\":[{\"id\":\"p1\"}]}") is BackupVerify.Check.Failed)
        assertNull(BackupVerify.verified("{\"version\":2}"))
    }

    @Test
    fun a_revision_that_moved_while_reading_is_refused() {
        val docs = docsOf()
        val moved = manifestOf(docs).copy(revisionEnd = "rev-2")
        assertTrue(BackupVerify.check(BackupVerify.compose(moved, bodyOf(docs))) is BackupVerify.Check.Failed)
    }

    @Test
    fun a_missing_collection_is_refused_before_any_write() {
        val docs = docsOf()
        val m = manifestOf(docs)
        val body = bodyOf(docs)
        body.remove("storePays")
        assertTrue(BackupVerify.check(BackupVerify.compose(m, body)) is BackupVerify.Check.Failed)
    }

    @Test
    fun the_file_name_is_utc_and_never_read_back() {
        val at = 1_798_471_200_000L
        val expected = "clinic-backup-" + DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.ROOT)
            .withZone(ZoneOffset.UTC).format(Instant.ofEpochMilli(at)) + ".json"
        assertEquals(expected, BackupNaming.fileName(at))
        assertTrue(BackupNaming.fileName(at).startsWith("clinic-backup-"))
        assertTrue(BackupNaming.fileName(at).endsWith(".json"))
    }

    @Test
    fun the_folder_is_pinned_by_id() {
        assertEquals("1ytc7XeeFVkLqX5j6Z7ZooS37T1PfrUJJ", BackupRegistry.FOLDER_ID)
    }

    @Test
    fun the_manifest_token_in_the_description_round_trips() {
        val docs = docsOf()
        val m = manifestOf(docs)
        val token = BackupRun.tokenOf(m)
        val back = BackupRun.manifestOf("نسخة احتياطية — 15 سجل · enc=json · manifest=b64:" + token)
        assertNotNull(back)
        assertEquals(m.bodySha256, back!!.bodySha256)
        assertEquals(m.collections.size, back.collections.size)
        // الوصف مابيشيلش الهاشات (سقف حجم درايف) — والعدّادات هي اللي بتتفيد منه.
        assertTrue(back.docHashes.isEmpty())
        assertNull(BackupRun.manifestOf("نسخة قديمة من غير مانيفست · enc=json"))
    }

    @Test
    fun the_temp_file_is_reopened_and_counted_before_upload() {
        val text = goodFile()
        val dir = File(RuntimeEnvironment.getApplication().cacheDir, "backup-test")
        dir.mkdirs()
        val checked = BackupTemp.writeAndReopen(dir, "bk1", text)
        assertNotNull(checked)
        // **عدد صريح `Int` مش `sumOf`.**
        // `sumOf { if (…) 3 else 1 }` بيترجم لـ`Long` في سياق معيّن، والـ`assertEquals`
        // ساعتها بيقارن `Long 15` بـ`Int 15` بـ`Object.equals` — و`15L != 15`، فالتست
        // بيفشل وهو صح. الرقم هنا `Int` من الطرفين.
        val expectedRecords = BackupRegistry.COLLECTIONS.size + 2 // المرضى ٣ بدل ١
        assertEquals(expectedRecords, checked!!.records)
        assertEquals(BackupCanon.sha256(text.toByteArray(Charsets.UTF_8)), checked.sha256)
        // ملف مقصوص مابيعدّيش: نفس الفحص اللي بيحصل على القرص.
        assertNull(BackupTemp.writeAndReopen(dir, "bk2", text.substring(0, text.length / 2)))
    }

    /** تخزين في الذاكرة — العقل في `core` مابيعرفش أندرويد ولا SharedPreferences. */
    private class MemStore : KeyValueStore {
        private val map = HashMap<String, Any>()
        override fun getString(key: String): String? = map[key] as? String
        override fun putString(key: String, value: String?) { if (value == null) map.remove(key) else map[key] = value }
        override fun getLong(key: String, fallback: Long): Long = map[key] as? Long ?: fallback
        override fun putLong(key: String, value: Long) { map[key] = value }
        override fun remove(key: String) { map.remove(key) }
        override fun clear() = map.clear()
    }

    @Test
    fun last_sync_is_kept_per_device() {
        val store = MemStore()
        BackupSyncState.clear(store)
        val a = BackupSyncState.deviceId(store)
        val m = manifestOf(docsOf())
        BackupSyncState.markSynced(store, a, "bk1", m, 1_700_000_000_000L)
        assertEquals(1_700_000_000_000L, BackupSyncState.lastSyncAt(store, a))
        assertEquals(0L, BackupSyncState.lastSyncAt(store, "جهاز-تاني"))
        assertEquals(a, BackupSyncState.deviceId(store))
        assertEquals("bk1", BackupSyncState.lastBackupId(store))
        assertNotNull(BackupSyncState.previousManifest(store))
        assertFalse(BackupSyncState.previousManifestBroken(store))
    }

    /**
     * **أهم اختبار في الملف:** أي `collection("...")` في كود التطبيق لازم تكون في
     * قايمة النسخة أو في [BackupRegistry.NON_CLINIC]. مجموعة اتكتبت في الكود ونسيوها
     * هنا = مجموعة بتتكتب وبتتقري في الشاشات ومش بتتنسخ، وده اللي ضيّع الاستورات
     * ودفعاتها قبل كده.
     */
    @Test
    fun every_collection_the_code_touches_is_in_the_registry() {
        val roots = listOf(
            File("src/main/java/com/drbadr/myclinic"),
            File("app/src/main/java/com/drbadr/myclinic")
        )
        val root = roots.firstOrNull { it.isDirectory }
        assertNotNull("مش لاقي كود التطبيق من مجلد التست", root)
        val pattern = Regex("collection\\(\"([A-Za-z0-9_]+)\"\\)")
        val found = linkedMapOf<String, MutableSet<String>>()
        root!!.walkTopDown().filter { it.isFile && it.name.endsWith(".kt") }.forEach { f ->
            pattern.findAll(f.readText()).forEach { m ->
                found.getOrPut(m.groupValues[1]) { mutableSetOf() }.add(f.name)
            }
        }
        val missing = found.filterKeys { it !in BackupRegistry.COLLECTIONS && it !in BackupRegistry.NON_CLINIC }
        assertTrue(
            "مجموعات في الكود ومش في عقد النسخة: " + missing.entries.joinToString(", ") { "${it.key} (${it.value.joinToString("/")})" },
            missing.isEmpty()
        )
        val unused = BackupRegistry.COLLECTIONS.filter { it !in found }
        assertTrue("مجموعات في العقد ومش مستخدمة في الكود: $unused", unused.isEmpty())
    }
}

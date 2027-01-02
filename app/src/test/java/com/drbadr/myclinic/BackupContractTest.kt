package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.BackupCanon
import com.drbadr.myclinic.core.BackupCollectionCount
import com.drbadr.myclinic.core.BackupManifest
import com.drbadr.myclinic.core.BackupNaming
import com.drbadr.myclinic.core.BackupRegistry
import com.drbadr.myclinic.core.BackupRun
import com.drbadr.myclinic.core.BackupSyncState
import com.drbadr.myclinic.core.BackupTemp
import com.drbadr.myclinic.core.BackupVerify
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
 * البصمة على الجسم، الأعداد قبل وبعد، والاسم بالتوقيت العالمي. وأهم واحد فيهم:
 * **قايمة المجموعات** — مجموعة بتتكتب في الكود ومش في القايمة معناها نسخة ناقصة
 * بتتقري كاملة.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BackupContractTest {

    private fun fullCounts(): List<BackupCollectionCount> =
        BackupRegistry.COLLECTIONS.map { BackupCollectionCount(it, if (it == "patients") 3 else 1, 1, 1) }

    private fun bodyOf(cs: List<BackupCollectionCount>): JSONObject {
        val body = JSONObject()
        body.put("version", 2)
        body.put("createdAt", "2027-01-02T12:00:00+02:00")
        cs.forEach { c ->
            val arr = JSONArray()
            for (i in 0 until c.count) arr.put(JSONObject().put("id", c.name + "-" + i))
            body.put(c.name, arr)
        }
        return body
    }

    private fun manifestOf(cs: List<BackupCollectionCount>, sha: String, rev: String = "rev-1"): BackupManifest =
        BackupManifest(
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
            collections = cs,
            totalDocs = cs.sumOf { it.count },
            bodySha256 = sha,
            previousBackupId = null,
            previousCounts = emptyMap()
        )

    private fun goodFile(): String {
        val cs = fullCounts()
        val body = bodyOf(cs)
        val sha = BackupCanon.sha256(BackupCanon.of(body))
        return BackupVerify.compose(manifestOf(cs, sha), body)
    }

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
        assertNotNull(BackupVerify.verified(goodFile()))
    }

    @Test
    fun changing_one_record_breaks_the_fingerprint() {
        // نفس المانيفست، وجسم اتغيّر — بصمة الجسم هي اللي بتمسك ده.
        val text = goodFile().replace("\"patients-0\"", "\"patients-0x\"")
        val r = BackupVerify.check(text)
        assertTrue(r is BackupVerify.Check.Failed)
        assertTrue((r as BackupVerify.Check.Failed).reason.contains("بصمة"))
    }

    @Test
    fun a_count_that_disagrees_with_the_manifest_is_refused() {
        val cs = fullCounts()
        val body = bodyOf(cs)
        val sha = BackupCanon.sha256(BackupCanon.of(body))
        // المانيفست بيقول ٩ مرضى والجسم فيه ٣ — بصمة سليمة على جسم، وأعداد كذّابة.
        val lying = manifestOf(cs.map { if (it.name == "patients") it.copy(count = 9, serverCountBefore = 9, serverCountAfter = 9) else it }, sha)
        val r = BackupVerify.check(BackupVerify.compose(lying, body))
        assertTrue(r is BackupVerify.Check.Failed)
    }

    @Test
    fun a_file_without_a_manifest_is_not_a_verified_backup() {
        val r = BackupVerify.check("{\"version\":2,\"patients\":[{\"id\":\"p1\"}]}")
        assertTrue(r is BackupVerify.Check.Failed)
        assertNull(BackupVerify.verified("{\"version\":2}"))
    }

    @Test
    fun a_revision_that_moved_while_reading_is_refused() {
        val cs = fullCounts()
        val body = bodyOf(cs)
        val sha = BackupCanon.sha256(BackupCanon.of(body))
        val moved = manifestOf(cs, sha).copy(revisionEnd = "rev-2")
        assertTrue(BackupVerify.check(BackupVerify.compose(moved, body)) is BackupVerify.Check.Failed)
    }

    @Test
    fun a_missing_collection_is_refused_before_any_write() {
        // المانيفست شايل الـ13، والجسم ناقص واحدة: الملف مش نسخة عيادة.
        val cs = fullCounts()
        val body = bodyOf(cs)
        body.remove("storePays")
        val sha = BackupCanon.sha256(BackupCanon.of(body))
        assertTrue(BackupVerify.check(BackupVerify.compose(manifestOf(cs, sha), body)) is BackupVerify.Check.Failed)
    }

    @Test
    fun the_file_name_is_utc_and_never_read_back() {
        // 2027-01-02T10:00:00Z
        val at = 1_798_471_200_000L
        val name = BackupNaming.fileName(at)
        val expected = "clinic-backup-" + DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.ROOT)
            .withZone(ZoneOffset.UTC).format(Instant.ofEpochMilli(at)) + ".json"
        assertEquals(expected, name)
        assertTrue(name.startsWith("clinic-backup-"))
        assertTrue(name.endsWith(".json"))
    }

    @Test
    fun the_folder_is_pinned_by_id() {
        assertEquals("1ytc7XeeFVkLqX5j6Z7ZooS37T1PfrUJJ", BackupRegistry.FOLDER_ID)
    }

    @Test
    fun the_manifest_token_in_the_description_round_trips() {
        val cs = fullCounts()
        val body = bodyOf(cs)
        val sha = BackupCanon.sha256(BackupCanon.of(body))
        val m = manifestOf(cs, sha)
        val token = BackupRun.tokenOf(m)
        val desc = "نسخة احتياطية — 15 سجل · enc=json · manifest=b64:" + token
        val back = BackupRun.manifestOf(desc)
        assertNotNull(back)
        assertEquals(m.bodySha256, back!!.bodySha256)
        assertEquals(m.collections.size, back.collections.size)
        assertNull(BackupRun.manifestOf("نسخة قديمة من غير مانيفست · enc=json"))
    }

    @Test
    fun the_temp_file_is_reopened_and_counted_before_upload() {
        val text = goodFile()
        val dir = File(RuntimeEnvironment.getApplication().cacheDir, "backup-test")
        dir.mkdirs()
        val checked = BackupTemp.writeAndReopen(dir, "bk1", text)
        assertNotNull(checked)
        assertEquals(BackupRegistry.COLLECTIONS.sumOf { c -> if (c == "patients") 3 else 1 }, checked!!.records)
        assertEquals(BackupCanon.sha256(text.toByteArray(Charsets.UTF_8)), checked.sha256)
        // ملف مقصوص مابيعدّيش: نفس الفحص اللي بيحصل على القرص.
        val cut = text.substring(0, text.length / 2)
        assertNull(BackupTemp.writeAndReopen(dir, "bk2", cut))
    }

    @Test
    fun last_sync_is_kept_per_device() {
        val ctx: Context = RuntimeEnvironment.getApplication()
        BackupSyncState.clear(ctx)
        val a = BackupSyncState.deviceId(ctx)
        val cs = fullCounts()
        val body = bodyOf(cs)
        val sha = BackupCanon.sha256(BackupCanon.of(body))
        BackupSyncState.markSynced(ctx, a, "bk1", manifestOf(cs, sha), 1_700_000_000_000L)
        assertEquals(1_700_000_000_000L, BackupSyncState.lastSyncAt(ctx, a))
        assertEquals(0L, BackupSyncState.lastSyncAt(ctx, "جهاز-تاني"))
        assertEquals(a, BackupSyncState.deviceId(ctx))
        assertEquals("bk1", BackupSyncState.lastBackupId(ctx))
        assertNotNull(BackupSyncState.previousManifest(ctx))
        assertFalse(BackupSyncState.previousManifestBroken(ctx))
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
        // والعكس: كل مجموعة في العقد لازم تكون موجودة فعلًا في الكود.
        val unused = BackupRegistry.COLLECTIONS.filter { it !in found }
        assertTrue("مجموعات في العقد ومش مستخدمة في الكود: $unused", unused.isEmpty())
    }
}

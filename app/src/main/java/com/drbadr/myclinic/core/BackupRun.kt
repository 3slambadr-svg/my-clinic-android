package com.drbadr.myclinic.core

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.io.File
import java.time.Instant
import java.util.Base64
import java.util.Locale

/**
 * النسخة الاحتياطية: من السيرفر، متحققة، ومرفوعة — أو مفيش نسخة وسبب مكتوب.
 *
 * الترتيب هنا مش تفاصيل: كل خطوة بتقفل باب نسخة ناقصة.
 *  ١) الطابور يتفلّش، والكتابات المعلّقة تخلص.
 *  ٢) revision قبل، قراية السيرفر، revision بعد — لازم يتطابقوا.
 *  ٣) كل مجموعة في [BackupRegistry] اتقرأت كاملة، والعدد قبل = بعد = اللي اتقرا.
 *  ٤) المانيفست السابق يتقري؛ لو مش مقروء = فشل، ولو عدّاد قلّ = وقف.
 *  ٥) ملف مؤقت على القرص، يتقفل ويتفتح تاني، والهاش والعدد يتأكدوا منه.
 *  ٦) رفع `.partial` على درايف، مقارنة الحجم وmd5، وبعدين rename.
 *
 * أي استثناء في أي خطوة = `Err` بسبب مكتوب. مفيش نسخة «تقريبًا».
 */
object BackupRun {

    sealed interface Outcome {
        data class Ok(
            val file: BackupFile,
            val manifest: BackupManifest,
            /** نفس اللي اتقرا من السيرفر — الاسترجاع بيقارن بيه من غير قراية تانية. */
            val docs: Map<String, List<JSONObject>>
        ) : Outcome
        data class Err(val cause: String, val retry: Boolean) : Outcome
    }

    /** المجموعات اللي الحذف الناعم شغال عليها — بس دول اللي «العدد قلّ» فيهم معناه ضياع. */
    private val SOFT_DELETE = listOf("bookings", "payments", "patients", "discounts", "followups")

    private const val OUTBOX_WAIT_MS = 60_000L

    /**
     * تجديد توكن درايف — بيدخله اللي برّه `core`.
     *
     * `DriveAuth` محتاج `Context` (Keystore وملفات)، فـ`core` مابيشيلهوش: بيوصله
     * القدرة على التجديد، مش السياق.
     */
    fun interface TokenRefresher {
        suspend fun renew(): Boolean
    }

    /** معلومات البناء اللي بتتكتب في المانيفست — بيدخلها اللي برّه `core`. */
    data class Env(val appVersion: String, val projectId: String, val clinicId: String)

    suspend fun once(
        db: FirebaseFirestore,
        store: KeyValueStore,
        cacheDir: File,
        env: Env,
        tokens: TokenSource,
        refresher: TokenRefresher,
        uid: String,
        /** الدكتور وافق صريح إن النسخة تتاخد والطابور لسه فيه حاجات. */
        allowPending: Boolean = false
    ): Outcome {
        val deviceId = BackupSyncState.deviceId(store)
        val clinic = env.clinicId

        // ---------- ١) الطابور ----------
        Outbox.schedule()
        val deadline = Instant.now().toEpochMilli() + OUTBOX_WAIT_MS
        while (!allowPending && Outbox.pendingCount(uid) > 0 && Instant.now().toEpochMilli() < deadline) delay(500)
        val pending = Outbox.pendingCount(uid)
        if (pending > 0 && !allowPending) {
            // **مفيش نسخة والطابور فيه حاجة لسه مطلعتش.** اللي على التليفون ومش على
            // السيرفر مش داخل في النسخة — ولو التليفون ضاع، ده اللي يضيع. الدكتور
            // بيشوف العدد وبيقرر: يستنى، أو يوافق صريح على نسخة من وضع السيرفر.
            return Outcome.Err("الطابور لسه فيه $pending عملية مطلعتش للسحابة — النسخة اتأجلت", retry = true)
        }
        // **`await()` بترجّع `Void` أي `null`.** فحص «النتيجة مش null» كان بيقول
        // «فشل» على نجاح، لأن النجاح نفسه null. العلامة بتتحدد بجوه البلوك.
        val flushed = runCatching {
            withTimeoutOrNull(10_000L) {
                db.waitForPendingWrites().await()
                true
            }
        }.getOrNull() == true
        if (!flushed && !allowPending) {
            return Outcome.Err("الكتابات المعلّقة ماخلصتش — النسخة اتأجلت", retry = true)
        }

        // ---------- ٢) revision قبل ----------
        val revBefore = BackupReader.revision(db, clinic)
            ?: return Outcome.Err("مقدرتش أقرا حالة السيرفر (revision)", retry = true)

        // ---------- ٣) القراية من السيرفر ----------
        val read = BackupReader.read(db, clinic)
        if (read is BackupReader.Read.Failed) {
            return Outcome.Err("القراية من السيرفر فشلت: ${read.reason}", retry = true)
        }
        val ok = read as BackupReader.Read.Ok

        val revAfter = BackupReader.revision(db, clinic)
            ?: return Outcome.Err("مقدرتش أقرا حالة السيرفر بعد القراية", retry = true)
        if (revAfter != revBefore) {
            return Outcome.Err("البيانات اتغيّرت أثناء القراية — النسخة اتأجلت", retry = true)
        }

        val counts = ok.counts
        val total = counts.sumOf { it.count }
        if (total <= 0) {
            // نفس حارس الرفع القديم: نسخة صفر سجل بتقفل مكان نسخة سليمة في التنضيف.
            return Outcome.Err("النسخة فاضية (٠ سجل) — مش بنرفع نسخة فاضية على درايف", retry = false)
        }

        // ---------- ٤) المانيفست السابق ----------
        val drive = DriveBackup(tokens, null)
        // الفولدر لازم يكون **ظاهر للحزمة دي** قبل أي رفع. صلاحية `drive.file`
        // مابتشوفش ملفات حزمة تانية، ولو الفولدر مش مرئي الرفع كله بيروح في فولدر
        // مجهول — الفحص هنا بيقولها بنص واضح بدل 404 مبهم بعد ساعات.
        when (val vis = drive.folderVisible()) {
            is DriveBackup.Result.Err -> return Outcome.Err(vis.cause, retry = vis.authFailed)
            is DriveBackup.Result.Ok -> Unit
        }
        val previous = previousOf(store, drive)
        if (previous is Previous.Unreadable) {
            return Outcome.Err("المانيفست السابق مش مقروء — النسخة اتأجلت", retry = true)
        }
        val prev = (previous as? Previous.Known)?.manifest
        val prevCounts = prev?.counts()
            ?: (previous as? Previous.CountsOnly)?.counts
            ?: emptyMap()
        val dropped = droppedCounts(prevCounts, counts.associate { it.name to it.count })
            .filterKeys { it in SOFT_DELETE }
        if (dropped.isNotEmpty()) {
            return Outcome.Err(
                "عدد المستندات قلّ: " + dropped.entries.joinToString(",") { "${it.key} ${it.value.first}<${it.value.second}" },
                retry = true
            )
        }

        // ---------- ٥) الملف ----------
        val now = ZonedDateTime.now(ZoneId.of("Africa/Cairo"))
        val createdAt = Instant.now().toEpochMilli()
        val body = JSONObject()
        body.put("version", 2)
        body.put("createdAt", now.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
        counts.forEach { c ->
            val arr = JSONArray()
            ok.collections[c.name]?.forEach { arr.put(it) }
            body.put(c.name, arr)
        }
        val bodySha = BackupCanon.sha256(BackupCanon.of(body))
        // الهاشات والمجاميع بتتحسب من نفس الجسم اللي هيتكتب — مش من المرآة.
        val docHashes = BackupHashes.ofCollections(ok.collections)
        val money = BackupMoney.piasters(ok.collections)
        val manifest = BackupManifest(
            schemaVersion = BackupRegistry.SCHEMA_VERSION,
            appVersion = env.appVersion,
            projectId = env.projectId,
            clinicId = clinic,
            deviceId = deviceId,
            backupId = newId("bk"),
            createdAtEpochMs = createdAt,
            source = BackupManifest.SOURCE_SERVER,
            revisionStart = revBefore,
            revisionEnd = revAfter,
            collections = counts,
            totalDocs = total,
            docHashes = docHashes,
            money = money,
            bodySha256 = bodySha,
            previousBackupId = prev?.backupId ?: BackupSyncState.lastBackupId(store),
            previousCounts = prevCounts
        )
        val fileText = BackupVerify.compose(manifest, body)
        val verified = BackupVerify.verified(fileText)
            ?: return Outcome.Err("الملف اللي اتبنى مش متحقق — مش هيترفع", retry = true)

        val checked = BackupTemp.writeAndReopen(cacheDir, manifest.backupId, fileText)
            ?: return Outcome.Err("الملف المؤقت مش مطابق بعد إعادة الفتح — مش هيترفع", retry = true)
        if (checked.sha256 != verified.sha256 || checked.records != total) {
            return Outcome.Err("الملف المؤقت اتغيّر على القرص — مش هيترفع", retry = true)
        }

        // ---------- ٦) الرفع ----------
        val description = descriptionOf(manifest, prevCounts)
        var tries = 0
        while (true) {
            when (val r = drive.uploadVerified(verified, description)) {
                is DriveBackup.Result.Ok -> {
                    BackupSyncState.markSynced(store, deviceId, manifest.backupId, manifest, Instant.now().toEpochMilli())
                    return Outcome.Ok(r.value, manifest, ok.collections)
                }
                is DriveBackup.Result.Err -> {
                    // التوكن المرفوض بيتجدد مرة واحدة؛ أي فشل تاني بيرجع بسببه.
                    if (!DriveTokenLife.retryAfterAuthFailure(r.authFailed, tries)) {
                        return Outcome.Err(r.cause, retry = true)
                    }
                    tries++
                    if (!refresher.renew()) {
                        return Outcome.Err("صلاحية درايف انتهت — بتتجدد لما التطبيق يتفتح", retry = false)
                    }
                }
            }
        }
    }

    // ---------- وصف النسخة: الصفحة بتقراه، والحارس بيتقارن بيه ----------

    private fun descriptionOf(m: BackupManifest, prevCounts: Map<String, Int>): String {
        val counts = m.counts()
        val per = counts.entries.joinToString(",") { "${it.key}:${it.value}" }
        val shrunk = counts.filter { (k, v) -> prevCounts[k] != null && v < prevCounts.getValue(k) && k !in SOFT_DELETE }
        val sb = StringBuilder()
        sb.append("نسخة احتياطية من التطبيق — ").append(m.totalDocs).append(" سجل")
        sb.append(" · enc=json")
        sb.append(" · sha256=").append(m.bodySha256.take(16))
        sb.append(" · per=").append(per)
        // نفس مفتاح الحارس القديم: أي قارئ لسه على الكود القديم بيلاقيه.
        sb.append(" · srv=").append(per)
        if (shrunk.isNotEmpty()) {
            sb.append(" · shrunk=").append(shrunk.entries.joinToString(",") { "${it.key}:${it.value}" })
        }
        sb.append(" · manifest=b64:").append(tokenOf(m))
        return sb.toString()
    }

    fun tokenOf(m: BackupManifest): String =
        Base64.getUrlEncoder().withoutPadding()
            .encodeToString(m.headJson().toString().toByteArray(Charsets.UTF_8))

    fun manifestOf(description: String?): BackupManifest? {
        if (description.isNullOrBlank()) return null
        val token = description.split("·").map { it.trim() }
            .firstOrNull { it.startsWith("manifest=b64:") }
            ?.removePrefix("manifest=b64:") ?: return null
        return runCatching {
            val json = String(Base64.getUrlDecoder().decode(token), Charsets.UTF_8)
            BackupManifest.fromJson(JSONObject(json))
        }.getOrNull()
    }

    /** عدّادات `srv=` من وصف نسخة قديمة (قبل المانيفست). */
    fun legacyCounts(description: String?): Map<String, Int> = parseSrvCounts(description)

    private sealed interface Previous {
        data class Known(val manifest: BackupManifest) : Previous
        data class CountsOnly(val counts: Map<String, Int>) : Previous
        /** في نسخة على درايف ومفيش منها مانيفست ولا عدّادات — مش أساس نقارن بيه. */
        object Unreadable : Previous
    }

    /**
     * النسخة السابقة: مانيفستها من وصف الملف على درايف، وإلا من ذاكرة الجهاز.
     *
     * الوصف هو المصدر: بيانات التطبيق ممكن تتمسح أو تتحوّل لجهاز تاني، والنسخة
     * اللي على درايف هي اللي بتفضل. ذاكرة الجهاز احتياطي لما الوصف مايتقريش.
     */
    private fun previousOf(store: KeyValueStore, drive: DriveBackup): Previous {
        val desc = runCatching { drive.newestDescription() }.getOrNull()
        manifestOf(desc)?.let { return Previous.Known(it) }
        val legacy = legacyCounts(desc)
        if (legacy.isNotEmpty()) return Previous.CountsOnly(legacy)
        if (BackupSyncState.previousManifestBroken(store)) return Previous.Unreadable
        BackupSyncState.previousManifest(store)?.let { return Previous.Known(it) }
        // **«مش مقروء» مش معناها «مفيش».** أحدث ملف ممكن يكون نسخة الصفحة (وصف
        // من غير مانيفست ومن غير عدّادات) — دي مفيش أساس نقارن بيه، مش فشل. الفشل
        // الحقيقي هو إن إحنا عارفين إننا عملنا نسخة متحققة قبل كده وأحدث ملف مش منها:
        // ساعتها في ملف على درايف مش زي اللي إحنا فاكرينه، والنسخة بتتأجل لحد ما حد يبص.
        if (BackupSyncState.lastBackupId(store) != null) return Previous.Unreadable
        return Previous.CountsOnly(emptyMap())
    }

    /** سطر واحد للدكتور: آخر نسخة على الجهاز ده إمتى. */
    fun lastSyncLine(store: KeyValueStore): String {
        val at = BackupSyncState.lastSyncAt(store, BackupSyncState.deviceId(store))
        if (at <= 0L) return "مفيش نسخة متحققة على الجهاز ده"
        return "آخر نسخة متحققة: " + Fmt.dateTime(Instant.ofEpochMilli(at))
    }

    internal fun sizeLine(bytes: Int): String = String.format(Locale.ROOT, "%d بايت", bytes)
}

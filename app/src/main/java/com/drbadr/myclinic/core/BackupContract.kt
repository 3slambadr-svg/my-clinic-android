package com.drbadr.myclinic.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.math.BigDecimal
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

/**
 * عقد النسخة الاحتياطية: المانيفست، بصمة الجسم، والتحقق.
 *
 * **المشكلة اللي الملف ده بيحلها:** النسخة كانت بتتحسب «ناجحة» بمجرد إن الرفع رجّع
 * ٢٠٠. مفيش حاجة في الملف نفسه بتقول: دي عيادة كاملة، من السيرفر مش من الكاش،
 * ومعمولة على أي إصدار من البيانات، ومحدش كتب فيها وهو لسه في الطابور. فنسخة ناقصة
 * (قراية من الكاش، أو مجموعة اتخطّت) كانت بتترفع، والقايمة تعرضها، والاسترجاع
 * يبني عليها — والعيب بيبان بعد ما حد يحتاجها.
 *
 * المانيفست بيحوّل النسخة من «ملف اتكتب» لـ**إثبات**: كل مجموعة بعددها من السيرفر
 * قبل وبعد، وrevision واحد في الأول والآخر، وبصمة SHA-256 على الجسم كله. اللي
 * مايطابقش بيترفض قبل أي كتابة، ومفيش استرجاع بيبدأ على ملف مش متحقق.
 */
object BackupRegistry {

    /** إصدار شكل الملف. ١ = النسخ القديمة اللي مفيهاش مانيفست. */
    const val FORMAT_VERSION = 2

    /** إصدار شكل السجلات جوه الملف. */
    const val SCHEMA_VERSION = 1

    /**
     * فولدر النسخ **مثبّت بالمعرّف**، مش بالاسم (٢/١).
     *
     * البحث بالاسم كان بيرجّع أول فولدر — وأول فولدر ممكن يكون واحد قديم فاضي
     * اتعمل بالغلط، فكل النسخ الجديدة تتدفن فيه ومحدش يشوفها في الفولدر اللي بيفتحه
     * من درايف. المعرّف مابيتغيّرش لو الاسم اتغيّر أو فيه فولدرين بنفس الاسم.
     */
    const val FOLDER_ID = "1ytc7XeeFVkLqX5j6Z7ZooS37T1PfrUJJ"

    const val NAME_PREFIX = "clinic-backup-"

    /** حجم صفحة القراية من السيرفر. */
    const val PAGE = 500

    /**
     * مجموعات العيادة اللي النسخة لازم تشيلها — **تلتاشر**.
     *
     * اللي في الكود ومش هنا = مجموعة بتتكتب ومش بتتنسخ، وده بالظبط اللي ضيّع
     * الاستورات ودفعاتها قبل كده. الاختبار `BackupContractTest` بيفشل لو ظهر
     * `collection("...")` في الكود مش في القايمة دي (أو في [NON_CLINIC]).
     */
    val COLLECTIONS: List<String> = listOf(
        "patients", "drugs", "services", "payments", "visits", "followups", "discounts",
        "expenses", "stores", "storePays", "supplies", "bookings", "prescriptions"
    )

    /** مجموعات في نفس قاعدة البيانات ومالهاش علاقة بعيادة الدكتور — مش في النسخة. */
    val NON_CLINIC: Set<String> = setOf("users", "presence", "devices")

    fun isClinic(name: String): Boolean = name in COLLECTIONS
}

/** عدد مجموعة واحدة في المانيفست: من السيرفر قبل القراية، وبعدها، واللي اتقرا. */
data class BackupCollectionCount(
    val name: String,
    val count: Int,
    val serverCountBefore: Int,
    val serverCountAfter: Int
)

/**
 * المانيفست — أول مفتاح في ملف النسخة.
 *
 * [source] دايمًا `server`: النسخة اللي جسمها مبني من قراية السيرفر. نسخة مبنية من
 * الكاش مابتدخلش العقد من الأصل.
 */
data class BackupManifest(
    val schemaVersion: Int,
    val appVersion: String,
    val projectId: String,
    val clinicId: String,
    val deviceId: String,
    val backupId: String,
    val createdAtEpochMs: Long,
    val source: String,
    val revisionStart: String,
    val revisionEnd: String,
    val collections: List<BackupCollectionCount>,
    val totalDocs: Int,
    /** `collection/id` → SHA-256 على الحقول والقيم. الإثبات، مش الملخص. */
    val docHashes: Map<String, String>,
    /** المجاميع المالية بالقرش لكل مجموعة (وبند الزيارة باسمه). */
    val money: Map<String, Long>,
    val bodySha256: String,
    val previousBackupId: String?,
    val previousCounts: Map<String, Int>
) {

    fun counts(): Map<String, Int> = collections.associate { it.name to it.count }

    /** المانيفست نفسه كـJSON، و`formatVersion` أول مفتاح فيه. */
    fun toJson(): JSONObject {
        val o = JSONObject()
        o.put("formatVersion", BackupRegistry.FORMAT_VERSION)
        o.put("schemaVersion", schemaVersion)
        o.put("appVersion", appVersion)
        o.put("projectId", projectId)
        o.put("clinicId", clinicId)
        o.put("deviceId", deviceId)
        o.put("backupId", backupId)
        o.put("createdAtEpochMs", createdAtEpochMs)
        o.put("source", source)
        o.put("revisionStart", revisionStart)
        o.put("revisionEnd", revisionEnd)
        val arr = JSONArray()
        collections.forEach { c ->
            arr.put(
                JSONObject()
                    .put("name", c.name)
                    .put("count", c.count)
                    .put("serverCountBefore", c.serverCountBefore)
                    .put("serverCountAfter", c.serverCountAfter)
            )
        }
        o.put("collections", arr)
        o.put("totalDocs", totalDocs)
        val hashes = JSONObject()
        docHashes.forEach { (k, v) -> hashes.put(k, v) }
        o.put("docHashes", hashes)
        val cash = JSONObject()
        money.forEach { (k, v) -> cash.put(k, v) }
        o.put("money", cash)
        o.put("bodySha256", bodySha256)
        if (previousBackupId != null) o.put("previousBackupId", previousBackupId)
        val prev = JSONObject()
        previousCounts.forEach { (k, v) -> prev.put(k, v) }
        o.put("previousCounts", prev)
        return o
    }

    /**
     * المانيفست من غير `docHashes` و`money` — ده اللي بيتكتب في وصف الملف على درايف.
     *
     * وصف درايف ليه سقف حجم، و٣٠٠٠ مستند = ٣٠٠٠ هاش مش هيدخلوا فيه. اللي محتاجينه
     * من الوصف هو العدّادات والنسخة السابقة (حارس «العدد قلّ») — والبصمة الكاملة
     * بتتحسب من الملف نفسه وقت التحقق.
     */
    fun headJson(): JSONObject = toJson().apply {
        remove("docHashes")
        remove("money")
    }

    companion object {
        const val SOURCE_SERVER = "server"

        /** `null` = المانيفست مش مفهوم أو إصداره مش ٢ — مش نسخة العقد دي. */
        fun fromJson(o: JSONObject?): BackupManifest? {
            if (o == null) return null
            if (o.optInt("formatVersion", 0) != BackupRegistry.FORMAT_VERSION) return null
            if (o.optString("source") != SOURCE_SERVER) return null
            val arr = o.optJSONArray("collections") ?: return null
            val list = ArrayList<BackupCollectionCount>(arr.length())
            for (i in 0 until arr.length()) {
                val c = arr.optJSONObject(i) ?: return null
                val name = c.optString("name")
                if (name.isBlank()) return null
                list += BackupCollectionCount(
                    name = name,
                    count = c.optInt("count", -1),
                    serverCountBefore = c.optInt("serverCountBefore", -1),
                    serverCountAfter = c.optInt("serverCountAfter", -1)
                )
            }
            val prevObj = o.optJSONObject("previousCounts")
            val prev = linkedMapOf<String, Int>()
            if (prevObj != null) {
                prevObj.keys().forEach { k -> prev[k] = prevObj.optInt(k, 0) }
            }
            val hashesObj = o.optJSONObject("docHashes")
            val hashes = linkedMapOf<String, String>()
            if (hashesObj != null) {
                hashesObj.keys().forEach { k -> hashes[k] = hashesObj.optString(k) }
            }
            val moneyObj = o.optJSONObject("money")
            val cash = linkedMapOf<String, Long>()
            if (moneyObj != null) {
                moneyObj.keys().forEach { k -> cash[k] = moneyObj.optLong(k, 0L) }
            }
            val sha = o.optString("bodySha256")
            if (sha.length != 64) return null
            return BackupManifest(
                schemaVersion = o.optInt("schemaVersion", 0),
                appVersion = o.optString("appVersion"),
                projectId = o.optString("projectId"),
                clinicId = o.optString("clinicId"),
                deviceId = o.optString("deviceId"),
                backupId = o.optString("backupId"),
                createdAtEpochMs = o.optLong("createdAtEpochMs", 0L),
                source = o.optString("source"),
                revisionStart = o.optString("revisionStart"),
                revisionEnd = o.optString("revisionEnd"),
                collections = list,
                totalDocs = o.optInt("totalDocs", -1),
                docHashes = hashes,
                money = cash,
                bodySha256 = sha,
                previousBackupId = o.optString("previousBackupId").ifBlank { null },
                previousCounts = prev
            )
        }
    }
}

/**
 * ترتيب ثابت للـJSON وبصمة SHA-256.
 *
 * **ليه مش بنهاش نص الملف زي ما هو:** الملف بيتقرا ويتكتب تاني (درايف، استرجاع،
 * صفحة)، وأي فرق في ترتيب المفاتيح أو في كتابة `5` بدل `5.0` كان بيخلّي البصمة
 * تختلف على نفس البيانات — وده كان هيخلي كل استرجاع يرفض ملف سليم. الترتيب
 * والأرقام بيتطبّعوا هنا مرة واحدة، فالبصمة بتتحسب على **المعنى** مش على التنسيق.
 */
object BackupCanon {

    fun of(o: JSONObject): String {
        val keys = o.keys().asSequence().toList().sorted()
        val sb = StringBuilder(o.length() * 32)
        sb.append('{')
        keys.forEachIndexed { i, k ->
            if (i > 0) sb.append(',')
            sb.append(JSONObject.quote(k)).append(':').append(value(o.opt(k)))
        }
        sb.append('}')
        return sb.toString()
    }

    fun of(a: JSONArray): String {
        val sb = StringBuilder(a.length() * 32)
        sb.append('[')
        for (i in 0 until a.length()) {
            if (i > 0) sb.append(',')
            sb.append(value(a.opt(i)))
        }
        sb.append(']')
        return sb.toString()
    }

    private fun value(v: Any?): String = when (v) {
        null, JSONObject.NULL -> "null"
        is JSONObject -> of(v)
        is JSONArray -> of(v)
        is String -> JSONObject.quote(v)
        is Boolean -> v.toString()
        is Number -> number(v)
        else -> JSONObject.quote(v.toString())
    }

    private fun number(n: Number): String {
        val d = n.toDouble()
        if (d.isNaN() || d.isInfinite()) return "0"
        // عدد صحيح بيتكتب من غير كسر: `5` مش `5.0`. قراية الملف بترجع Integer
        // للعدد الصحيح، فالاتنين لازم يطلعوا نفس النص.
        if (d == Math.floor(d) && Math.abs(d) < 1e15) return d.toLong().toString()
        return BigDecimal(n.toString()).stripTrailingZeros().toPlainString()
    }

    fun sha256(text: String): String = sha256(text.toByteArray(Charsets.UTF_8))

    fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { String.format(Locale.ROOT, "%02x", it) }

    fun md5(bytes: ByteArray): String =
        MessageDigest.getInstance("MD5").digest(bytes)
            .joinToString("") { String.format(Locale.ROOT, "%02x", it) }
}

/** اسم الملف: `clinic-backup-yyyyMMdd-HHmmss.json` بتوقيت UTC. */
object BackupNaming {

    private val STAMP: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.ROOT).withZone(ZoneOffset.UTC)

    /**
     * الاسم **بيتكوّن بس ومابيتقراش أبدًا**. الترتيب والقايمة بيعتمدوا على `modifiedTime`
     * والمانيفست، فلو الاسم اتغيّر أو اتقصّ مفيش حاجة بتتكسر.
     */
    fun fileName(createdAtEpochMs: Long): String =
        BackupRegistry.NAME_PREFIX + STAMP.format(Instant.ofEpochMilli(createdAtEpochMs)) + ".json"
}

/** النسخة المتحققة: النوع الوحيد اللي الرافع بيقبله. */
class VerifiedBackup(
    val manifest: BackupManifest,
    val body: String,
    val fileText: String,
    val bytes: ByteArray,
    val sha256: String
)

/** بناء الملف وفحصه — الاتنين على نفس الدالة عشان مايختلفوش. */
object BackupVerify {

    sealed interface Check {
        data class Ok(val manifest: BackupManifest, val body: JSONObject, val fileText: String) : Check
        data class Failed(val reason: String) : Check
    }

    /** جسم الملف: مفاتيح الصفحة نفسها، بترتيب ثابت. */
    fun compose(manifest: BackupManifest, body: JSONObject): String {
        val m = manifest.toJson().toString()
        val b = body.toString()
        require(b.startsWith("{") && b.endsWith("}")) { "الجسم مش كائن JSON" }
        // المانيفست **أول مفتاح** في الملف، والجسم بعده زي ما هو.
        return "{\"manifest\":" + m + "," + b.substring(1)
    }

    fun check(text: String): Check {
        val root = runCatching { JSONObject(text) }.getOrElse {
            return Check.Failed("الملف مش JSON صالح")
        }
        val manifest = BackupManifest.fromJson(root.optJSONObject("manifest"))
            ?: return Check.Failed("مفيش مانيفست سليم في الملف — نسخة مش متحققة")
        if (manifest.revisionStart.isBlank() || manifest.revisionStart != manifest.revisionEnd) {
            return Check.Failed("البيانات اتغيّرت أثناء القراية — النسخة مش متحققة")
        }
        val body = JSONObject(root.toString())
        body.remove("manifest")
        if (BackupCanon.sha256(BackupCanon.of(body)) != manifest.bodySha256) {
            return Check.Failed("بصمة الجسم مش مطابقة للمانيفست — الملف اتغيّر")
        }
        val names = manifest.collections.map { it.name }
        if (names != BackupRegistry.COLLECTIONS) {
            return Check.Failed("المانيفست مش شايل مجموعات العيادة الـ" + BackupRegistry.COLLECTIONS.size)
        }
        var total = 0
        manifest.collections.forEach { c ->
            val arr = body.optJSONArray(c.name)
                ?: return Check.Failed("مجموعة «${c.name}» مش في الملف")
            if (arr.length() != c.count) {
                return Check.Failed("«${c.name}»: المانيفست بيقول ${c.count} والملف فيه ${arr.length()}")
            }
            if (c.serverCountBefore != c.count || c.serverCountAfter != c.count) {
                return Check.Failed("«${c.name}»: عدد السيرفر مش مطابق لللي اتقرا")
            }
            total += c.count
        }
        if (total != manifest.totalDocs) {
            return Check.Failed("إجمالي السجلات ${manifest.totalDocs} مش مطابق للمجموع $total")
        }
        // **هاش كل مستند** — الإثبات، مش الملخص. أي مستند اتغيّر بيتسمى بمساره.
        if (manifest.docHashes.size != total) {
            return Check.Failed("المانيفست فيه ${manifest.docHashes.size} هاش لـ$total سجل")
        }
        val seen = HashSet<String>(total * 2)
        val colls = LinkedHashMap<String, List<JSONObject>>()
        BackupRegistry.COLLECTIONS.forEach { name ->
            val arr = body.optJSONArray(name) ?: return Check.Failed("مجموعة «$name» مش في الملف")
            val docs = ArrayList<JSONObject>(arr.length())
            for (i in 0 until arr.length()) {
                val d = arr.optJSONObject(i)
                    ?: return Check.Failed("«$name» سجل رقم ${i + 1} مش سجل صالح")
                val id = d.optString("id")
                if (id.isEmpty()) return Check.Failed("«$name»: سجل من غير معرّف")
                val path = BackupHashes.pathOf(name, id)
                if (!seen.add(path)) return Check.Failed("مسار مكرر في الملف: $path")
                val want = manifest.docHashes[path]
                    ?: return Check.Failed("مفيش هاش للمستند $path في المانيفست")
                if (want != BackupHashes.of(d)) {
                    return Check.Failed("المستند $path اتغيّر — الهاش مش مطابق للمانيفست")
                }
                docs += d
            }
            colls[name] = docs
        }
        if (seen.size != manifest.docHashes.size) {
            return Check.Failed("في هاشات في المانيفست من غير مستند في الملف")
        }
        // **المجاميع بالقرش** — العدّ والهاش مش كفاية لو مبلغ اتحوّل من سجل لسجل.
        val moneyDiff = BackupMoney.differences(manifest.money, BackupMoney.piasters(colls))
        if (moneyDiff.isNotEmpty()) {
            return Check.Failed("المجاميع المالية مش مطابقة: " + moneyDiff.take(3).joinToString("، "))
        }
        return Check.Ok(manifest, body, text)
    }

    /** النسخة المتحققة، أو `null` لو أي فحص فشل. */
    fun verified(text: String): VerifiedBackup? {
        val ok = check(text) as? Check.Ok ?: return null
        val bytes = text.toByteArray(Charsets.UTF_8)
        return VerifiedBackup(ok.manifest, BackupCanon.of(ok.body), text, bytes, BackupCanon.sha256(bytes))
    }
}

/**
 * آخر مزامنة **لكل جهاز**، والمانيفست السابق.
 *
 * الدكتور بيسأل «آخر نسخة إمتى؟» على التليفون اللي في إيده، مش على جهاز تاني شغّل
 * نسخة الشهر اللي فات. فالمفتاح فيه معرّف الجهاز، والقيمة وقت آخر **نجاح**.
 */
object BackupSyncState {

    private const val PREFS = "backup_contract"
    private const val K_DEVICE = "device_id"
    private const val K_SYNC = "last_sync_at"
    private const val K_BACKUP = "last_backup_id"
    private const val K_MANIFEST = "last_manifest"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** معرّف الجهاز: بيتولد مرة واحدة ويفضل. مش معرّف أندرويد العام. */
    fun deviceId(ctx: Context): String {
        val p = prefs(ctx)
        p.getString(K_DEVICE, null)?.takeIf { it.isNotBlank() }?.let { return it }
        val id = UUID.randomUUID().toString().replace("-", "").take(16)
        p.edit().putString(K_DEVICE, id).apply()
        return id
    }

    fun lastSyncAt(ctx: Context, deviceId: String): Long =
        prefs(ctx).getLong(K_SYNC + "_" + deviceId, 0L)

    fun lastBackupId(ctx: Context): String? =
        prefs(ctx).getString(K_BACKUP, null)?.takeIf { it.isNotBlank() }

    fun markSynced(ctx: Context, deviceId: String, backupId: String, manifest: BackupManifest, at: Long) {
        prefs(ctx).edit()
            .putLong(K_SYNC + "_" + deviceId, at)
            .putString(K_BACKUP, backupId)
            .putString(K_MANIFEST, manifest.toJson().toString())
            .apply()
    }

    /**
     * المانيفست السابق من ذاكرة الجهاز.
     *
     * `null` = مفيش سجل (أول نسخة على الجهاز، أو البيانات اتمسحت) — مش فشل.
     * الحارس الحقيقي على «العدّاد قلّ» بيفضل شغال من وصف النسخة على درايف، فمسح
     * بيانات التطبيق مش بيعطّل الحماية.
     */
    fun previousManifest(ctx: Context): BackupManifest? =
        runCatching { BackupManifest.fromJson(JSONObject(prefs(ctx).getString(K_MANIFEST, "{}") ?: "{}")) }
            .getOrNull()

    /** علامة إن المانيفست اللي على الجهاز بايظ — الفرق بين «مفيش» و«مش مقروء». */
    fun previousManifestBroken(ctx: Context): Boolean {
        val raw = prefs(ctx).getString(K_MANIFEST, null) ?: return false
        return runCatching { BackupManifest.fromJson(JSONObject(raw)) }.getOrNull() == null
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().clear().apply()
    }
}

/** ملف مؤقت بيتكتب ويتقرا تاني قبل الرفع — عشان مايتقالش «اتكتب» على ملف مش مكتوب. */
internal object BackupTemp {

    data class Checked(val bytes: ByteArray, val records: Int, val sha256: String)

    /**
     * يكتب الملف في الكاش، **يقفله ويعيد فتحه**، ويعدّ السطور والهاش من اللي اتقرا.
     *
     * اللي بيتقاس هو الملف اللي على القرص مش اللي في الذاكرة: لو الكتابة قصّت
     * (مساحة، أو العملية اتقتلت في النص) الهاش والعدد بيختلفوا هنا، قبل درايف.
     */
    fun writeAndReopen(dir: File, backupId: String, fileText: String): Checked? {
        return runCatching {
            val payload = File(dir, "backup-$backupId.json")
            val ledger = File(dir, "backup-$backupId.ids")
            payload.writeText(fileText, Charsets.UTF_8)
            ledger.writeText(ledgerOf(fileText), Charsets.UTF_8)
            val bytes = payload.readBytes()
            val reopened = payload.readText(Charsets.UTF_8)
            if (reopened != fileText) return@runCatching null
            val lines = ledger.readLines().filter { it.isNotBlank() }
            val verified = BackupVerify.check(reopened) as? BackupVerify.Check.Ok ?: return@runCatching null
            val seen = HashSet<String>()
            var total = 0
            BackupRegistry.COLLECTIONS.forEach { name ->
                val arr = verified.body.optJSONArray(name) ?: return@runCatching null
                total += arr.length()
                for (i in 0 until arr.length()) {
                    val id = arr.optJSONObject(i)?.optString("id").orEmpty()
                    if (id.isEmpty() || !seen.add(name + "/" + id)) return@runCatching null
                }
            }
            if (lines.size != total) return@runCatching null
            if (total != verified.manifest.totalDocs) return@runCatching null
            Checked(bytes, total, BackupCanon.sha256(bytes))
        }.getOrNull()
    }

    /** سطر لكل سجل — العدّ من الملف التاني بيقول إن السطور نفسها وصلت. */
    private fun ledgerOf(fileText: String): String {
        val root = runCatching { JSONObject(fileText) }.getOrNull() ?: return ""
        val sb = StringBuilder()
        BackupRegistry.COLLECTIONS.forEach { name ->
            val arr = root.optJSONArray(name) ?: return@forEach
            for (i in 0 until arr.length()) {
                val id = arr.optJSONObject(i)?.optString("id").orEmpty()
                sb.append(name).append('\t').append(id).append('\n')
            }
        }
        return sb.toString()
    }
}

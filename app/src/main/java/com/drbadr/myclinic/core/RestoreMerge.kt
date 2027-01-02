package com.drbadr.myclinic.core

import android.content.Context
import org.json.JSONObject
import java.time.Instant

/** نتيجة محاولة كتابة سجل واحد — نفس عقد `FirestoreRepo.upsertRecord`. */
enum class UpsertOutcome { CREATED, UPDATED, CONFLICT, SKIPPED, FAILED }

data class UpsertResult(
    val outcome: UpsertOutcome,
    val currentUpdatedAt: Long? = null,
    val message: String = ""
) {
    val wrote: Boolean get() = outcome == UpsertOutcome.CREATED || outcome == UpsertOutcome.UPDATED
}

/**
 * المستودع اللي بيعرف يكتب سجل بشرط «الوقت اللي شفته هو اللي في السحابة».
 *
 * العقد في ملف لوحده عن قصد: الاسترجاع بيشتغل مع أي مستودع بيطبّقه، ومش بيعرف
 * `FirestoreRepo` ولا بيعتمد عليه. لو المستودع مش بيطبّقه، الاسترجاع بيضيف الناقص
 * وبس (زي الأول) وبيقول كده — مش بيدّعي إنه عدّل.
 */
interface RecordUpsert {
    suspend fun upsertRecord(
        collection: String,
        id: String,
        fields: Map<String, Any?>,
        expectUpdatedAtBefore: Long?
    ): UpsertResult
}

/**
 * دمج النسخة مع الوضع الحالي: **إضافة وتعديل، ومفيش مسح، ومفيش كتابة فوق أحدث.**
 *
 * القرار لكل سجل:
 *  - مش موجود عندنا → الإضافة بيعملها `BackupRestore.apply` (مسار موجود بالفعل).
 *  - موجود، والنسخة أحدث منه → **تعديل** بشرط الوقت (`expectUpdatedAtBefore`).
 *  - موجود، وهو أحدث من النسخة → **سايب زي ما هو** (ده «مفيش كتابة فوق `updatedAt` أحدث»).
 *  - مفيش وقت في النسخة أو في السجل → سايب، وبسبب مكتوب.
 */
object RestoreMerge {

    enum class Action { UPDATE, SKIP_NEWER, SKIP_NO_TIME }

    data class Decision(
        val collection: String,
        val id: String,
        val fields: JSONObject,
        val expectUpdatedAt: Long?,
        val action: Action
    )

    data class Report(
        val updated: Int = 0,
        val conflicts: Int = 0,
        val skippedNewer: Int = 0,
        val skippedNoTime: Int = 0,
        val failed: Int = 0,
        val notSupported: Boolean = false
    ) {
        fun line(): String {
            if (notSupported) return "التعديل مش مدعوم في المستودع ده — اللي كان ناقص اتضاف، والموجود ماتلمسش"
            val parts = mutableListOf<String>()
            if (updated > 0) parts += "اتعدّل $updated"
            if (conflicts > 0) parts += "تعارض $conflicts (اتساب زي ما هو)"
            if (skippedNewer > 0) parts += "أحدث عندنا $skippedNewer"
            if (skippedNoTime > 0) parts += "من غير وقت $skippedNoTime"
            if (failed > 0) parts += "فشل $failed"
            return if (parts.isEmpty()) "مفيش سجل محتاج تعديل" else parts.joinToString(" · ")
        }
    }

    /** من نص الملف زي ما هو + الوضع الحالي اللي اتقرا من السيرفر. `null` = الملف مش مفهوم. */
    suspend fun of(
        repo: ClinicRepo,
        raw: String,
        current: Map<String, List<JSONObject>>,
        ctx: Context?,
        progressKey: String
    ): Report? {
        val root = runCatching { JSONObject(BackupEnvelope.unwrap(raw)) }.getOrNull() ?: return null
        val backup = LinkedHashMap<String, List<JSONObject>>()
        BackupRegistry.COLLECTIONS.forEach { name ->
            val arr = root.optJSONArray(name) ?: return@forEach
            val docs = ArrayList<JSONObject>(arr.length())
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { docs += it }
            backup[name] = docs
        }
        return apply(repo, plan(backup, current), ctx, progressKey)
    }

    /** قرار لكل سجل موجود في النسخة وفي السحابة — **دالة نقية** عشان تتختبر. */
    fun plan(
        backup: Map<String, List<JSONObject>>,
        current: Map<String, List<JSONObject>>
    ): List<Decision> {
        val out = ArrayList<Decision>()
        BackupRegistry.COLLECTIONS.forEach { name ->
            val now = current[name].orEmpty().associateBy { it.optString("id") }
            backup[name].orEmpty().forEach { rec ->
                if (rec.optBoolean("deleted", false)) return@forEach
                val id = rec.optString("id").trim()
                if (id.isEmpty()) return@forEach
                val have = now[id] ?: return@forEach
                val theirs = epochMsOf(rec)
                val ours = epochMsOf(have)
                if (theirs == null) {
                    out += Decision(name, id, rec, ours, Action.SKIP_NO_TIME)
                    return@forEach
                }
                if (ours != null && ours >= theirs) {
                    out += Decision(name, id, rec, ours, Action.SKIP_NEWER)
                    return@forEach
                }
                out += Decision(name, id, rec, ours, Action.UPDATE)
            }
        }
        return out
    }

    /**
     * ينفّذ التعديلات على دفعات ٤٠٠ مع ختم تقدّم.
     *
     * `expectUpdatedAtBefore` هو الوقت اللي شفناه في السحابة وقت القراية: لو حد كتب
     * بعدها، الـupsert بيرجع تعارض ومابيكتبش — يعني مفيش كتابة فوق تعديل أحدث.
     */
    suspend fun apply(
        repo: ClinicRepo,
        decisions: List<Decision>,
        ctx: Context?,
        progressKey: String
    ): Report {
        val upsert = repo as? RecordUpsert ?: return Report(notSupported = true)
        var updated = 0
        var conflicts = 0
        var skippedNewer = 0
        var skippedNoTime = 0
        var failed = 0
        var done = 0
        decisions.forEach { d ->
            when (d.action) {
                Action.SKIP_NEWER -> skippedNewer++
                Action.SKIP_NO_TIME -> skippedNoTime++
                Action.UPDATE -> {
                    val fields = fieldsOf(d.fields)
                    val r = runCatching {
                        upsert.upsertRecord(d.collection, d.id, fields, d.expectUpdatedAt)
                    }.getOrElse { UpsertResult(UpsertOutcome.FAILED, message = it.message.orEmpty()) }
                    when (r.outcome) {
                        UpsertOutcome.UPDATED, UpsertOutcome.CREATED -> updated++
                        UpsertOutcome.CONFLICT -> conflicts++
                        UpsertOutcome.SKIPPED -> skippedNewer++
                        UpsertOutcome.FAILED -> failed++
                    }
                }
            }
            done++
            RestoreProgress.tick(ctx, progressKey, done)
        }
        return Report(updated, conflicts, skippedNewer, skippedNoTime, failed)
    }

    /** حقول السجل زي ما هي، من غير `id` (المعرّف في مكانه في المسار). */
    fun fieldsOf(rec: JSONObject): Map<String, Any?> {
        val out = LinkedHashMap<String, Any?>()
        rec.keys().forEach { k ->
            if (k == "id") return@forEach
            val v = rec.opt(k)
            if (v == null || v == JSONObject.NULL) return@forEach
            out[k] = v
        }
        return out
    }

    /** وقت السجل بالملي ثانية UTC: نص ISO أو رقم. `null` = مفيش وقت مفهوم. */
    fun epochMsOf(rec: JSONObject): Long? {
        listOf("updatedAt", "createdAt", "date").forEach { key ->
            val v = rec.opt(key) ?: return@forEach
            when (v) {
                is Number -> return v.toLong()
                is String -> {
                    val s = v.trim()
                    if (s.isEmpty()) return@forEach
                    runCatching { return Instant.parse(s).toEpochMilli() }
                    runCatching { return java.time.OffsetDateTime.parse(s).toInstant().toEpochMilli() }
                    runCatching { return java.time.LocalDate.parse(s).atStartOfDay(java.time.ZoneId.of("Africa/Cairo")).toInstant().toEpochMilli() }
                }
            }
        }
        return null
    }
}

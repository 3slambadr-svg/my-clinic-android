package com.drbadr.myclinic.core

import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

/**
 * الاسترجاع: بيطبّق نسخة احتياطية على المستودع **من خلال كتابته**، مش بيلفّ على
 * التخزين ورا ظهره. يعني القواعد اللي في التطبيق (الرصيد، التكرار، الصلاحيات)
 * بتفضل هي اللي بتحكم.
 *
 * اللي بينكتب: المرضى والمدفوعات. كل سجل ليه id، والـ id اللي موجود بالفعل
 * بيتخطى — فالاسترجاع مرتين مش بيضاعف الحاجة.
 *
 * اللي **مش** بينكتب، وده مقصود: الزيارات. النسخة بتحفظ سعر الزيارة وخصمها،
 * مش بنود الخدمة اللي جوّاها. لو كتبنا زيارة من غير بنودها، الرصيد هيتحسب
 * صح والفاتورة هتطلع فاضية — وده أسوأ من إننا نقول الحقيقة. عشان كده
 * الزيارات بترجع في التقرير كـ«مستحيل استرجاعها بالشكل ده»، ومحتاجة نسخة
 * احتياطية إصدار 2 فيها بنود الخدمة.
 */
object BackupRestore {

    /**
     * علامة أي سجل داخل من نسخة. بتتكتب في `recordedBy` وبتظهر في شاشة الدفعات وفي حساب اليوم،
     * عشان دفعة مسترجعة مايبقاش شكلها زي دفعة اتاخدت في العيادة — وده اللي بيخلي استرجاع غلط
     * ظاهر بدل ما يكون ساكت.
     */
    const val RESTORE_MARK = "استرجاع"
    const val RESTORE_NOTE = "داخلة من نسخة احتياطية"

    /**
     * بصمة كل عملية استرجاع. بتتحط في `note` بتاع كل سجل العملية دي ضافته، والرجوع بيدوّر
     * على البصمة دي ويمسح السجلات اللي عليها بس. من غير البصمة، «رجوع» مابيقدرش يمسح حاجة،
     * لأن `apply` بيضيف بس ومابيستبدلش.
     */
    fun tagFor(runId: String) = "[" + RESTORE_MARK + " " + runId + "]"
    fun newRunId(): String = "r" + System.currentTimeMillis().toString(36)
    private fun hasTag(note: String, runId: String) = note.contains(tagFor(runId))

    data class Report(
        val written: Map<String, Int>,
        val skippedExisting: Map<String, Int>,
        val notRestorable: Map<String, String>,
        val error: String? = null,
        val runId: String = ""
    ) {
        fun summary(): String {
            if (error != null) return "الاسترجاع ماحصلش: $error"
            val parts = mutableListOf<String>()
            written.forEach { (k, v) -> if (v > 0) parts += "$k: $v" }
            if (parts.isEmpty()) parts += "مفيش سجل جديد"
            var s = "اتكتب " + parts.joinToString("، ")
            skippedExisting.forEach { (k, v) -> if (v > 0) s += " • $k موجود قبل كده: $v" }
            if (notRestorable.isNotEmpty()) {
                s += " • مش قادر أسترجع: " + notRestorable.entries.joinToString("، ") { "${it.key} (${it.value})" }
            }
            return s
        }
    }

    fun apply(repo: ClinicRepo, json: String, runId: String = newRunId()): Report {
        val root = try {
            JSONObject(json)
        } catch (e: Exception) {
            return Report(emptyMap(), emptyMap(), emptyMap(), "الملف مش JSON صالح", runId)
        }
        val version = root.optInt("version", 0)
        if (version != 1) {
            return Report(emptyMap(), emptyMap(), emptyMap(), "إصدار النسخة ($version) مش معروف", runId)
        }

        val written = linkedMapOf<String, Int>()
        val skipped = linkedMapOf<String, Int>()

        var w = 0; var s = 0
        val patients = root.optJSONArray("patients") ?: JSONArray()
        for (i in 0 until patients.length()) {
            val o = patients.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            if (id.isEmpty()) continue
            if (repo.patient(id) != null) { s++; continue }
            val pNote = o.optString("note").trim()
            repo.addPatient(
                Patient(
                    id = id,
                    name = o.optString("name"),
                    phone = o.optString("phone"),
                    address = o.optString("address"),
                    note = (if (pNote.isEmpty()) RESTORE_NOTE else RESTORE_NOTE + " · " + pNote) +
                        " " + tagFor(runId)
                )
            )
            w++
        }
        written["مرضى"] = w; skipped["مرضى"] = s

        w = 0; s = 0
        val payments = root.optJSONArray("payments") ?: JSONArray()
        val knownPatients = repo.patients().map { it.id }.toSet()
        for (i in 0 until payments.length()) {
            val o = payments.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val pid = o.optString("patientId").trim()
            if (id.isEmpty() || pid.isEmpty()) continue
            if (pid !in knownPatients) { s++; continue }          // مريض مش موجود — مفيش دفع يتيم
            // الطريقة بتتطابق بالاسم بالحرف. طريقة مش معروفة **مش** بتتحول كاش:
            // الدفعة بتتخطى وتتعدّ في «اتخطى» بسبب مكتوب، أحسن من رقم غلط في الحساب.
            val methodLabel = o.optString("method").trim()
            val method = PayMethod.entries.firstOrNull { it.label == methodLabel }
            if (method == null && methodLabel.isNotBlank()) {
                s++
                // السبب بيظهر في التقرير كسطر باسمه، مش رقم مبهم.
                val k = "مدفوعات (طريقة مش معروفة: $methodLabel)"
                skipped[k] = (skipped[k] ?: 0) + 1
                continue
            }
            val safeMethod = method ?: PayMethod.CASH
            val at = try { Instant.parse(o.optString("date")) } catch (e: Exception) { Instant.now() }
            // الاسم اللي جوه الملف بيتساب: الدفعة بتتسجل باسم «استرجاع» عشان تبان على حقيقتها.
            val origNote = o.optString("note").trim()
            repo.addPayment(
                Payment(
                    id = id,
                    patientId = pid,
                    amount = o.optDouble("amount", 0.0),
                    method = safeMethod,
                    at = at,
                    recordedBy = RESTORE_MARK,
                    note = (if (origNote.isEmpty()) RESTORE_NOTE else RESTORE_NOTE + " · " + origNote) +
                        " " + tagFor(runId)
                )
            )
            w++
        }
        written["مدفوعات"] = w; skipped["مدفوعات"] = s

        val notRestorable = linkedMapOf<String, String>()
        val visits = root.optJSONArray("visits")?.length() ?: 0
        if (visits > 0) notRestorable["زيارات"] = "$visits — النسخة مافيهاش بنود الخدمة"
        val fu = root.optJSONArray("followups")?.length() ?: 0
        if (fu > 0) notRestorable["متابعات"] = "$fu — محتاجة مسار كتابة لسه مش موجود"

        return Report(written, skipped, notRestorable, null, runId)
    }

    data class UndoReport(val removed: Map<String, Int>, val error: String? = null) {
        fun summary(): String {
            if (error != null) return "الرجوع ماحصلش: $error"
            val total = removed.values.sum()
            if (total == 0) return "مفيش حاجة اتشالت — مفيش سجل عليه بصمة الاستعادة دي"
            return "اتشال " + removed.entries.filter { it.value > 0 }
                .joinToString("، ") { it.key + ": " + it.value }
        }
    }

    /**
     * بيمسح اللي عملية استرجاع واحدة ضافته — بالبصمة بتاعتها، ومش أي حاجة تانية.
     * بيقعد على السجلات اللي على الجهاز (نفس اللي `apply` كتبه)، فلو المزامنة شغالة
     * الحذف بيروح السحابة زي أي حذف تاني.
     */
    fun undo(repo: ClinicRepo, runId: String): UndoReport {
        if (runId.isBlank()) return UndoReport(emptyMap(), "مفيش بصمة استرجاع")
        // الدفعات بتتقرا من المريض اللي هي عليه: المستودع مالوش قايمة دفعات كلها،
        // و`paymentsOf` هي الباب الوحيد لدفعات مريض.
        var p = 0
        repo.patients().forEach { pt ->
            repo.paymentsOf(pt.id).filter { hasTag(it.note, runId) }
                .forEach { repo.deletePayment(it.id); p++ }
        }
        var m = 0
        repo.patients().filter { hasTag(it.note, runId) }.forEach { repo.deletePatient(it.id); m++ }
        val out = linkedMapOf<String, Int>()
        out["مدفوعات"] = p
        out["مرضى"] = m
        return UndoReport(out)
    }
}

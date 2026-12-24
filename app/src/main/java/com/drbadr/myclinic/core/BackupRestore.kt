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

    data class Report(
        val written: Map<String, Int>,
        val skippedExisting: Map<String, Int>,
        val notRestorable: Map<String, String>,
        val error: String? = null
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

    fun apply(repo: ClinicRepo, json: String): Report {
        val root = try {
            JSONObject(json)
        } catch (e: Exception) {
            return Report(emptyMap(), emptyMap(), emptyMap(), "الملف مش JSON صالح")
        }
        val version = root.optInt("version", 0)
        if (version != 1) {
            return Report(emptyMap(), emptyMap(), emptyMap(), "إصدار النسخة ($version) مش معروف")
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
            repo.addPatient(
                Patient(
                    id = id,
                    name = o.optString("name"),
                    phone = o.optString("phone"),
                    address = o.optString("address"),
                    note = o.optString("note")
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
            repo.addPayment(
                Payment(
                    id = id,
                    patientId = pid,
                    amount = o.optDouble("amount", 0.0),
                    method = safeMethod,
                    at = at,
                    recordedBy = o.optString("recordedBy")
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

        return Report(written, skipped, notRestorable)
    }
}

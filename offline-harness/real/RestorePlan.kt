package com.drbadr.myclinic.core

import org.json.JSONObject

/**
 * خطة الاسترجاع قبل أي كتابة: إيه اللي هيتضاف، وإيه اللي موجود وسايبه، وفين فروق.
 *
 * الدكتور بيشوف الرقمين قبل ما يدوس «استرجع». الاسترجاع **مايمسحش** ومابيكتبش فوق
 * موجود — فاللي بيقرر هو: «النسخة دي فيها كام سجل مش عندي؟». والفروق بتتسمّى بمسارها
 * (`payments/xyz`) بدل «فيه اختلافات»: الدكتور يقدر يبص على السجل بعينه.
 */
object RestorePlan {

    data class Row(val add: Int, val exists: Int, val differ: List<String>)

    data class Plan(val rows: Map<String, Row>) {

        val addTotal: Int get() = rows.values.sumOf { it.add }
        val existsTotal: Int get() = rows.values.sumOf { it.exists }
        val differs: List<String> get() = rows.values.flatMap { it.differ }

        fun line(): String {
            val sb = StringBuilder("هيضيف ")
            sb.append(addTotal).append(" سجل")
            if (existsTotal > 0) {
                sb.append(" · ").append(existsTotal).append(" موجود قبل كده وهيفضل زي ما هو")
            }
            if (differs.isNotEmpty()) {
                sb.append(" · فروق في ").append(differs.size).append(": ")
                sb.append(differs.take(3).joinToString("، "))
                if (differs.size > 3) sb.append("…")
            }
            return sb.toString()
        }
    }

    /** من نص الملف زي ما هو (بيفك تغليف نسخة الصفحة كمان). `null` = الملف مش مفهوم. */
    fun of(repo: ClinicRepo, raw: String): Plan? = runCatching {
        build(repo, JSONObject(BackupEnvelope.unwrap(raw)))
    }.getOrNull()

    fun build(repo: ClinicRepo, root: JSONObject): Plan {
        val rows = linkedMapOf<String, Row>()

        fun bucket(
            name: String,
            ids: Set<String>,
            amounts: Map<String, Double> = emptyMap(),
            amountField: String = "amount"
        ) {
            val arr = root.optJSONArray(name) ?: return
            var add = 0
            var exists = 0
            val differ = ArrayList<String>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (o.optBoolean("deleted", false)) continue
                val id = o.optString("id").trim()
                if (id.isEmpty()) continue
                if (id !in ids) {
                    add++
                    continue
                }
                exists++
                val have = amounts[id] ?: continue
                val want = o.optDouble(amountField, 0.0)
                if (Math.round(have * 100.0) != Math.round(want * 100.0)) {
                    differ += name + "/" + id
                }
            }
            rows[name] = Row(add, exists, differ)
        }

        bucket("patients", repo.patients().map { it.id }.toSet())
        bucket("drugs", repo.drugs().map { it.id }.toSet())
        bucket("services", repo.services().map { it.id }.toSet())
        bucket("payments", repo.payments().map { it.id }.toSet(), repo.payments().associate { it.id to it.amount })
        bucket("visits", repo.visits().map { it.id }.toSet(), repo.visits().associate { it.id to it.total }, "price")
        bucket("followups", repo.followUps().map { it.id }.toSet())
        bucket("discounts", repo.discounts().map { it.id }.toSet(), repo.discounts().associate { it.id to it.amount })
        bucket("expenses", repo.expenses().map { it.id }.toSet(), repo.expenses().associate { it.id to it.amount })
        bucket("stores", repo.stores().map { it.id }.toSet())
        bucket("supplies", repo.supplies().map { it.id }.toSet())
        bucket("storePays", repo.allStorePays().map { it.id }.toSet(), repo.allStorePays().associate { it.id to it.amount })
        bucket("bookings", repo.bookings().map { it.id }.toSet())
        bucket("prescriptions", repo.prescriptions().map { it.id }.toSet())

        // المرضى: الاسم والتليفون هما اللي بيتغيّروا فعليًا بعد التسجيل.
        val patients = root.optJSONArray("patients")
        if (patients != null) {
            val differ = rows["patients"]?.differ.orEmpty().toMutableList()
            for (i in 0 until patients.length()) {
                val o = patients.optJSONObject(i) ?: continue
                val id = o.optString("id").trim()
                if (id.isEmpty() || o.optBoolean("deleted", false)) continue
                val p = repo.patient(id) ?: continue
                if (p.name != o.optString("name") || p.phone != o.optString("phone")) {
                    differ += "patients/" + id
                }
            }
            rows["patients"] = rows["patients"]?.copy(differ = differ.distinct()) ?: Row(0, 0, differ)
        }
        return Plan(rows)
    }
}

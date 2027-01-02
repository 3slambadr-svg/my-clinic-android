package com.drbadr.myclinic.core

import org.json.JSONObject
import java.math.BigDecimal

/**
 * هاش كل مستند، والمجاميع المالية بالقرش.
 *
 * **ليه هاش لكل مستند مش عدّ ومجموع بس:** العدّ والمجموع ملخصات — ممكن يفضلوا
 * زي ما هما وسجل اتغيّر جواه (مبلغ اتحوّل من دفعة لدفعة تانية، اسم اتغيّر، تاريخ
 * اتحرك)، أو مستند اتمسح وواحد زيه اتضاف. الهاش بيمسك الحالة نفسها، ولما يختلف
 * بيقول **اسم المستند** اللي اتغيّر — مش رقم مش مفهوم.
 *
 * الهاش بيتحسب على الترتيب الثابت ([BackupCanon]) فمابيتأثرش بترتيب المفاتيح ولا
 * بكتابة `5` بدل `5.0`.
 */
object BackupHashes {

    /** مسار المستند كما بيتكتب في المانيفست: `collection/id`. */
    fun pathOf(collection: String, id: String): String = collection + "/" + id

    fun of(doc: JSONObject): String = BackupCanon.sha256(BackupCanon.of(doc))

    /** كل مسارات ومستندات قراية واحدة: `collection/id` → هاش. */
    fun ofCollections(collections: Map<String, List<JSONObject>>): Map<String, String> {
        val out = LinkedHashMap<String, String>(collections.values.sumOf { it.size } * 2)
        collections.forEach { (name, docs) ->
            docs.forEach { d ->
                val id = d.optString("id")
                if (id.isNotEmpty()) out[pathOf(name, id)] = of(d)
            }
        }
        return out
    }

    /** نفس المستندين بنفس القيم؟ (مقارنة هاش، مش مقارنة نص.) */
    fun same(a: JSONObject, b: JSONObject): Boolean = of(a) == of(b)
}

/**
 * المجاميع المالية **بالقرش** (عدد صحيح).
 *
 * الجنيه اللي بيتكتب `150.0` مرة و`150` مرة تانية هو نفس الجنيه؛ و`150.00000001`
 * مش هو. التحويل لقرش بيحصل **لكل سجل** قبل الجمع، فالفروق الصغيرة مابتضيعش في
 * تقريب المجموع الكبير — والفرق بقرش واحد بيبان.
 */
object BackupMoney {

    /** حقل المبلغ لكل مجموعة، والحقول اللي بتتشال من الحساب لو السجل ملغي. */
    private val FIELDS: List<Triple<String, String, String?>> = listOf(
        Triple("payments", "amount", "voidedAt"),
        Triple("visits", "price", null),
        Triple("visits", "discount", null),
        Triple("discounts", "amount", null),
        Triple("expenses", "amount", null),
        Triple("storePays", "amount", null)
    )

    fun piasters(collections: Map<String, List<JSONObject>>): Map<String, Long> {
        val out = LinkedHashMap<String, Long>()
        FIELDS.forEach fields@{ (coll, field, voidField) ->
            val docs = collections[coll] ?: return@fields
            var sum = 0L
            docs.forEach doc@{ d ->
                if (voidField != null) {
                    val v = d.optString(voidField)
                    if (v.isNotBlank() && v != "null") return@doc
                }
                sum += piastersOf(d.opt(field))
            }
            val key = if (coll == "visits") coll + "." + field else coll
            out[key] = (out[key] ?: 0L) + sum
        }
        return out
    }

    /** مبلغ واحد بالقرش. النص الرقمي بيتقرا، وغير الرقم = صفر. */
    fun piastersOf(v: Any?): Long = when (v) {
        is Number -> Math.round(v.toDouble() * 100.0)
        is String -> runCatching { Math.round(BigDecimal(v.trim()).multiply(BigDecimal(100)).toDouble()) }.getOrDefault(0L)
        else -> 0L
    }

    /** الفرق بين مجموعتين، بالاسم والقرش. فاضي = متساويين. */
    fun differences(expected: Map<String, Long>, actual: Map<String, Long>): List<String> {
        val keys = (expected.keys + actual.keys).sorted()
        return keys.mapNotNull { k ->
            val a = expected[k] ?: 0L
            val b = actual[k] ?: 0L
            if (a == b) null else "$k: متوقع $a قرش، موجود $b"
        }
    }
}

/**
 * مقارنة قرايتين بنفس المعيار: **تسامح صفر**.
 *
 * مفيش مسار ناقص، مفيش مسار زايد، مفيش هاش مختلف، والمجاميع المالية متساوية بالقرش.
 * أي فرق بيرجع باسمه — `patients/p17` مش «٤ اختلافات».
 */
object BackupCompare {

    sealed interface Verdict {
        data class Same(val docs: Int, val money: Map<String, Long>) : Verdict
        data class Different(
            val missing: List<String>,
            val extra: List<String>,
            val changed: List<String>,
            val money: List<String>
        ) : Verdict {
            fun line(): String {
                val parts = mutableListOf<String>()
                if (missing.isNotEmpty()) parts += "ناقص ${missing.size}: " + missing.take(3).joinToString(", ")
                if (extra.isNotEmpty()) parts += "زايد ${extra.size}: " + extra.take(3).joinToString(", ")
                if (changed.isNotEmpty()) parts += "اتغيّر ${changed.size}: " + changed.take(3).joinToString(", ")
                if (money.isNotEmpty()) parts += "فلوس: " + money.take(3).joinToString(", ")
                return parts.joinToString(" · ")
            }
        }
    }

    fun compare(expected: Map<String, String>, actual: Map<String, String>): Verdict {
        val missing = expected.keys.filter { it !in actual }.sorted()
        val extra = actual.keys.filter { it !in expected }.sorted()
        val changed = expected.keys.filter { it in actual && expected[it] != actual[it] }.sorted()
        if (missing.isEmpty() && extra.isEmpty() && changed.isEmpty()) {
            return Verdict.Same(expected.size, emptyMap())
        }
        return Verdict.Different(missing, extra, changed, emptyList())
    }

    /** نفس المقارنة، ومعاها المجاميع المالية. */
    fun compare(
        expected: Map<String, String>,
        actual: Map<String, String>,
        expectedMoney: Map<String, Long>,
        actualMoney: Map<String, Long>
    ): Verdict {
        val docs = compare(expected, actual)
        val money = BackupMoney.differences(expectedMoney, actualMoney)
        if (docs is Verdict.Same && money.isEmpty()) return docs
        val base = docs as? Verdict.Different
        return Verdict.Different(
            missing = base?.missing ?: emptyList(),
            extra = base?.extra ?: emptyList(),
            changed = base?.changed ?: emptyList(),
            money = money
        )
    }
}

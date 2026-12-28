package com.drbadr.myclinic.core

import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate

/**
 * الاسترجاع: بيطبّق نسخة احتياطية على المستودع **من خلال كتابته**، مش بيلفّ على
 * التخزين ورا ظهره. يعني القواعد اللي في التطبيق (الرصيد، التكرار، الصلاحيات)
 * بتفضل هي اللي بتحكم.
 *
 * اللي بينكتب: المرضى والأدوية والمدفوعات والزيارات والمتابعات. كل سجل ليه id،
 * والـ id اللي موجود بالفعل بيتخطى — فالاسترجاع مرتين مش بيضاعف الحاجة.
 *
 * الزيارات كانت **مش** بتترجع، لأن النسخة القديمة (إصدار 1) بتحفظ سعر الزيارة
 * وخصمها من غير بنود الخدمة، وزيارة من غير بنودها بتطلع فاتورة فاضية. من
 * الإصدار 2 البنود بقت في النسخة، والزيارة بترجع كاملة. النسخة القديمة لسه
 * بتترجع، بس السعر لوحده، والتقرير بيقول كام زيارة رجعت من غير بنودها.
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

    fun apply(repo: ClinicRepo, raw: String): Report {
        // **أول حاجة: فك التغليف.** نسخة الصفحة على درايف مش JSON — دي base64 لجواه gzip
        // (شوف BackupEnvelope). قبل كده الملف كان بيترفض هنا قبل أي mapping، فنسخة
        // الصفحة مابترجعش خالص.
        val json = try {
            BackupEnvelope.unwrap(raw)
        } catch (e: BackupEnvelope.EnvelopeError) {
            return Report(emptyMap(), emptyMap(), emptyMap(), e.message ?: "الملف مش مفهوم")
        }
        val root = try {
            JSONObject(json)
        } catch (e: Exception) {
            return Report(emptyMap(), emptyMap(), emptyMap(), "الملف مش JSON صالح")
        }
        // **مفيش نص استرجاع:** شكل الملف بيتأكد قبل أول كتابة. الملف اللي شكله مش مفهوم
        // بيترفض كله، مش بيرجع نص عيادة.
        preflight(root)?.let { why ->
            return Report(emptyMap(), emptyMap(), emptyMap(), why)
        }
        val version = root.optInt("version", 0)
        // **النسخ اللي على Drive فعلاً هي الحقيقة، مش الكود.** ملف الصفحة مابيحطش
        // `version` خالص، وبيسمي بنود الزيارة `items` وتاريخ المتابعة `date`. النسخة
        // اللي من غير إصدار كانت بترجع «إصدار مش معروف» وترفض الملف كله قبل ما صف واحد
        // يتحرك — يعني إصلاح الكاتب (إصدار 2) بيحمي ملفات لسه ماتعملتش، ومابيحميش ولا
        // ملف من اللي هو عنده.
        val legacy = version == 0 && (root.has("patients") || root.has("payments") || root.has("visits"))
        if (!legacy && version != 1 && version != 2) {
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
                    note = o.optString("note").ifBlank { o.optString("notes") }
                )
            )
            w++
        }
        written["مرضى"] = w; skipped["مرضى"] = s

        // **قايمة الأدوية** (مجموعة `drugs`): كانت **مش** في النسخة ولا في الاسترجاع،
        // فالاسترجاع كان بيرجّع المرضى والفلوس ويسيب «قائمة الأدوية» فاضية — وكل جرعة
        // افتراضية محفوظة معاها. ونسخ التطبيق اللي اتكتبت قبل النهاردة مالهاش مفتاح
        // `drugs` خالص: المفتاح الغايب = صفر دوا، مش ملف بايظ.
        w = 0; s = 0
        val drugs = root.optJSONArray("drugs") ?: JSONArray()
        val knownDrugs = repo.drugs().map { it.id }.toMutableSet()
        for (i in 0 until drugs.length()) {
            val o = drugs.optJSONObject(i) ?: continue
            val name = o.optString("name").trim()
            val rawId = o.optString("id").trim()
            // الصفحة بتحفظ `id` مع كل دوا (`dr…`). اللي جاي من غير معرّف بياخد معرّف
            // مشتق من اسمه المطبيع، فإعادة الاسترجاع بتلاقي نفس السجل بدل ما تضيف نسخة تانية.
            val id = rawId.ifBlank { "dr" + arabicKey(name) }
            // سطر من غير اسم، أو اسم مالوش أي حرف/رقم فمعرّفه يبقى «dr» لوحده: مفيش دوا يتكتب.
            if (name.isEmpty() || (rawId.isEmpty() && id == "dr")) { s++; continue }
            if (id in knownDrugs) { s++; continue }
            val ok = runCatching {
                repo.addDrug(
                    Drug(
                        id = id,
                        name = name,
                        dose = o.optString("dose"),
                        price = o.optDouble("price", 0.0),
                        active = o.optBoolean("active", true)
                    )
                )
            }.isSuccess
            if (ok) { w++; knownDrugs += id } else s++
        }
        written["أدوية"] = w; skipped["أدوية"] = s

        // **قايمة الخدمات والأسعار** (مجموعة `services`): نفس اللي الصفحة بتكتبها
        // (`saveService`: `name`, `price`, `active`). من غيرها الاسترجاع بيرجّع المرضى
        // والفلوس والأدوية ويسيب أسعار العيادة على اللي هي عليه — أو فاضية خالص على
        // تليفون جديد. المفتاح الغايب = صفر خدمة، مش ملف بايظ.
        w = 0; s = 0
        val services = root.optJSONArray("services") ?: JSONArray()
        val knownServices = repo.services().map { it.id }.toMutableSet()
        for (i in 0 until services.length()) {
            val o = services.optJSONObject(i) ?: continue
            val name = o.optString("name").trim()
            val rawId = o.optString("id").trim()
            // نفس قاعدة الأدوية: معرّف مشتق من الاسم المطبيع عشان الاسترجاع التاني يلاقيه.
            val id = rawId.ifBlank { "sv" + arabicKey(name) }
            if (name.isEmpty() || (rawId.isEmpty() && id == "sv")) { s++; continue }
            if (id in knownServices) { s++; continue }
            val ok = runCatching {
                repo.addService(
                    Service(
                        id = id,
                        name = name,
                        price = o.optDouble("price", 0.0),
                        active = o.optBoolean("active", true),
                        // `order` بتحفظه الصفحة؛ الغايب = مفيش ترتيب، مش صفر.
                        order = if (o.has("order") && !o.isNull("order")) o.optDouble("order") else null
                    )
                )
            }.isSuccess
            if (ok) { w++; knownServices += id } else s++
        }
        written["خدمات"] = w; skipped["خدمات"] = s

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

        w = 0; s = 0
        var visitsNoLines = 0
        val visits = root.optJSONArray("visits") ?: JSONArray()
        val seenVisits = mutableSetOf<String>()
        for (i in 0 until visits.length()) {
            val o = visits.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val pid = o.optString("patientId").trim()
            if (id.isEmpty() || pid.isEmpty()) continue
            if (pid !in knownPatients) { s++; continue }
            if (id in seenVisits) { s++; continue }
            seenVisits += id
            // `services` (إصدار 2) أو `items` (ملف الصفحة) — نفس البنود باسمين.
            val linesJson = o.optJSONArray("services") ?: o.optJSONArray("items") ?: JSONArray()
            val lines = (0 until linesJson.length()).mapNotNull { k ->
                val l = linesJson.optJSONObject(k) ?: return@mapNotNull null
                VisitLine(
                    serviceId = l.optString("serviceId"),
                    name = l.optString("name"),
                    price = l.optDouble("price", 0.0),
                    qty = l.optInt("qty", 1)
                )
            }
            // زيارة الصفحة مالهاش بنود: فيها serviceName و price. من غير السطر ده
            // الزيارة بترجع بسعرها وبفاتورة فاضية. بنعمل بند واحد بالاسم والسعر —
            // نفس المبلغ بالحرف، والفاتورة بتبان.
            val pageLines = if (lines.isEmpty()) {
                val svcName = o.optString("serviceName").trim()
                if (svcName.isEmpty()) emptyList() else listOf(
                    VisitLine(
                        serviceId = o.optString("serviceId"),
                        name = svcName,
                        price = o.optDouble("price", 0.0),
                        qty = 1
                    )
                )
            } else lines
            if (pageLines.isEmpty()) visitsNoLines++
            val at = try { Instant.parse(o.optString("date")) } catch (e: Exception) { Instant.now() }
            val override = if (o.has("priceOverride") && !o.isNull("priceOverride")) o.optDouble("priceOverride") else null
            // صف واحد بايظ مايوقفش الاسترجاع كله.
            val ok = runCatching {
                repo.addVisit(
                    Visit(
                        id = id,
                        patientId = pid,
                        at = at,
                        services = pageLines,
                        discount = o.optDouble("discount", 0.0),
                        // من غير بنود، السعر الصافي هو اللي بيحفظ الحساب بالحرف.
                        priceOverride = override ?: if (pageLines.isEmpty()) o.optDouble("price", 0.0) else null,
                        isFollowUp = o.optBoolean("followUp", false),
                        bookingId = o.optString("bookingId")
                    )
                )
            }.isSuccess
            if (ok) w++ else { s++; seenVisits.remove(id) }
        }
        written["زيارات"] = w; skipped["زيارات"] = s

        w = 0; s = 0
        var fuWithoutClosure = 0
        var fuUnmapped = 0
        // **الخصومات**: الرصيد = الزيارات − المدفوعات − الخصومات، فنسخة من غير خصومات
        // بترجّع المرضى مديونين بأكتر من الحقيقة. الصفحة بتحفظها في discounts.
        w = 0; s = 0
        val discounts = root.optJSONArray("discounts") ?: JSONArray()
        val seenDiscounts = mutableSetOf<String>()
        for (i in 0 until discounts.length()) {
            val o = discounts.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val pid = o.optString("patientId").trim()
            if (id.isEmpty() || pid.isEmpty()) continue
            if (pid !in knownPatients) { s++; continue }
            if (id in seenDiscounts) { s++; continue }
            seenDiscounts += id
            val ok = runCatching {
                repo.addDiscount(
                    Discount(
                        id = id,
                        patientId = pid,
                        amount = o.optDouble("amount", 0.0),
                        date = o.optString("date"),
                        note = o.optString("note"),
                        createdAt = o.optString("createdAt")
                    )
                )
            }.isSuccess
            if (ok) w++ else { s++; seenDiscounts.remove(id) }
        }
        written["خصومات"] = w; skipped["خصومات"] = s

        val followups = root.optJSONArray("followups") ?: JSONArray()
        val seenFu = mutableSetOf<String>()
        for (i in 0 until followups.length()) {
            val o = followups.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val pid = o.optString("patientId").trim()
            if (id.isEmpty() || pid.isEmpty()) continue
            if (pid !in knownPatients) { s++; continue }
            if (id in seenFu) { s++; continue }
            seenFu += id
            // `due` (إصدار 2) أو `date` (ملف الصفحة).
            val dueText = o.optString("due").ifBlank { o.optString("date") }.trim().take(10)
            val due = try { LocalDate.parse(dueText) } catch (e: Exception) { fuUnmapped++; s++; continue }
            if (version < 2) fuWithoutClosure++
            val ok = runCatching {
                repo.addFollowUp(
                    FollowUp(
                        id = id,
                        patientId = pid,
                        patientName = o.optString("patientName"),
                        due = due,
                        note = o.optString("note"),
                        // ملف الصفحة بيقول الحالة بكلمة، وإصدار 2 بعلامتين.
                        done = o.optBoolean("done", false) || o.optString("status") == "done",
                        cancelled = o.optBoolean("cancelled", false) || o.optString("status") == "cancelled",
                        everyDays = o.optInt("everyDays", 0),
                        missedCount = o.optInt("missedCount", 0),
                        rollCount = o.optInt("rollCount", 0)
                    )
                )
            }.isSuccess
            if (ok) w++ else { s++; seenFu.remove(id) }
        }
        written["متابعات"] = w; skipped["متابعات"] = s

        // اللي لسه ناقص، بسبب مكتوب — مش رقم مبهم.
        val notRestorable = linkedMapOf<String, String>()
        // نسخة الصفحة بتحمل مجموعات التطبيق لسه مابيرجّعهاش. بنقول عددهم بالاسم
        // بدل ما يسيبوا من غير ما حد يعرف إنهم في الملف.
        for ((key, label) in listOf(
            "bookings" to "حجوزات",
            "expenses" to "مصروفات",
            "prescriptions" to "روشتات",
            "stores" to "استورات",
            "supplies" to "مستلزمات",
            "storePays" to "دفعات استورات"
        )) {
            val n = root.optJSONArray(key)?.length() ?: 0
            if (n > 0) notRestorable[label] = "$n في النسخة، والتطبيق لسه مابيرجّعهمش"
        }
        if (visitsNoLines > 0) {
            notRestorable["زيارات"] = "$visitsNoLines رجعت بالسعر من غير بنود الخدمة — النسخة القديمة مابتحفظهاش"
        }
        if (fuUnmapped > 0) {
            notRestorable["متابعات مرفوضة"] = "$fuUnmapped صف تاريخه مش مقروء في النسخة — اتخطى"
        }
        if (fuWithoutClosure > 0) {
            notRestorable["متابعات"] = "$fuWithoutClosure رجعت مفتوحة — النسخة القديمة مابتحفظش «خلصت/اتلغت»"
        }

        return Report(written, skipped, notRestorable)
    }

    /**
     * صفوف الأدوية في النسخة — نفس أسماء حقول مستند `drugs` عند الصفحة
     * (`name, dose, price, active`) ومعاهم `id` عشان الاسترجاع يعرف يمنع التكرار.
     *
     * الكاتب والقارئ في نفس المكان عن قصد: الهارنس بياخد المصفوفة دي ويرجّعها على
     * [apply]، فشكل الحقول مابيقدرش يختلف بين اللي بيكتب واللي بيقرا.
     */
    /**
     * صفوف الخدمات في النسخة — نفس أسماء حقول مستند `services` عند الصفحة
     * (`name, price, active`) ومعاهم `id`، و`order` لو الخدمة لها ترتيب.
     */
    /**
     * شكل الملف قبل أول كتابة: لازم يكون فيه مجموعة واحدة على الأقل من اللي بنعرفها،
     * وكل مصفوفة من دول لازم تكون سجلات (كائنات). بيرجّع سبب الرفض، أو null لو الملف
     * مفهوم. الرفض بيحصل قبل أي كتابة — عيادة نص مرجّعة أسوأ من عيادة زي ما هي.
     */
    private fun preflight(root: JSONObject): String? {
        val known = listOf(
            "patients", "drugs", "services", "payments", "visits", "followups", "discounts"
        )
        if (known.none { root.has(it) }) {
            return "الملف مش نسخة عيادة — مفيش فيه مرضى ولا مدفوعات ولا أي حاجة معروفة"
        }
        for (key in known) {
            val arr = root.optJSONArray(key) ?: continue
            for (i in 0 until arr.length()) {
                if (arr.optJSONObject(i) == null) {
                    return "الملف بايظ: " + key + " سجل رقم " + (i + 1) + " مش سجل صالح — مفيش أي حاجة اتكتبت"
                }
            }
        }
        return null
    }

    fun servicesJson(services: List<Service>): JSONArray {
        val arr = JSONArray()
        services.forEach { sv ->
            val o = JSONObject()
                .put("id", sv.id)
                .put("name", sv.name)
                .put("price", sv.price)
                .put("active", sv.active)
            if (sv.order != null) o.put("order", sv.order)
            arr.put(o)
        }
        return arr
    }

    fun drugsJson(drugs: List<Drug>): JSONArray {
        val arr = JSONArray()
        drugs.forEach { d ->
            arr.put(
                JSONObject()
                    .put("id", d.id)
                    .put("name", d.name)
                    .put("dose", d.dose)
                    .put("price", d.price)
                    .put("active", d.active)
            )
        }
        return arr
    }
}

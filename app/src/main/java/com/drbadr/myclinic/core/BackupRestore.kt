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
 * اللي بينكتب: كل مجموعات العيادة اللي الصفحة بتسترجعها — المرضى والأدوية والخدمات
 * والمدفوعات والزيارات والمتابعات والخصومات والمصروفات والاستورات ودفعاتها والمستلزمات
 * والحجوزات والروشتات (تلتاشر مجموعة، `BACKUP_COLLS` في backup.js). كل سجل ليه id،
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
        val error: String? = null,
        /** فشلت كتابتها — مش «موجودة قبل كده». الدكتور لازم يفرّق بين الاتنين. */
        val failed: Map<String, Int> = emptyMap()
    ) {
        fun summary(): String {
            if (error != null) return "الاسترجاع ماحصلش: $error"
            val parts = mutableListOf<String>()
            written.forEach { (k, v) -> if (v > 0) parts += "$k: $v" }
            if (parts.isEmpty()) parts += "مفيش سجل جديد"
            var s = "اتكتب " + parts.joinToString("، ")
            skippedExisting.forEach { (k, v) -> if (v > 0) s += " • $k موجود قبل كده: $v" }
            failed.forEach { (k, v) -> if (v > 0) s += " • $k فشل: $v" }
            if (notRestorable.isNotEmpty()) {
                s += " • مش قادر أسترجع: " + notRestorable.entries.joinToString("، ") { "${it.key} (${it.value})" }
            }
            return s
        }
    }

    /**
     * الإلغاء من سطر الدفعة في النسخة.
     *
     * الحقلين بيتكتبوا في `Drive.paymentsJson` من ٢٩/١٢، ومحدش كان بيقراهم هنا — يعني
     * النسخة كانت شايلة الحقيقة والاسترجاع بيضيّعها. الحقل اللي شكله مش تاريخ بيتجاهل
     * بدل ما يوقّع الاسترجاع كله، والغايب (نسخة قديمة) معناه «مش ملغاة».
     */
    /**
     * مين سجّل الدفعة من سطر النسخة.
     *
     * الكاتب في `Drive.paymentsJson` بيكتب `by` (نفس اسم الصفحة، `app.js:5815`)،
     * والقاري كان بيقرا `recordedBy` — فكل دفعة بترجع من نسخة كان «سجّلها» فيها فاضي.
     * بنقرا `by` الأول، وبعدها `recordedBy` عشان النسخ القديمة اللي التطبيق نفسه كتبها
     * بالاسم ده تفضل مقروءة.
     */
    fun recordedByOf(o: JSONObject): String {
        val by = if (o.has("by") && !o.isNull("by")) o.optString("by").trim() else ""
        if (by.isNotEmpty()) return by
        return if (o.has("recordedBy") && !o.isNull("recordedBy")) o.optString("recordedBy") else ""
    }

    fun voidedOf(o: JSONObject): Pair<Instant?, String> {
        val at = if (o.has("voidedAt") && !o.isNull("voidedAt"))
            runCatching { Instant.parse(o.optString("voidedAt")) }.getOrNull() else null
        val by = if (o.has("voidedBy") && !o.isNull("voidedBy")) o.optString("voidedBy") else ""
        return at to by
    }

    fun apply(repo: ClinicRepo, raw: String, store: KeyValueStore? = null): Report {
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
        // **الملف المتحقق بيتفحص كله قبل أول كتابة.**
        //
        // النسخة اللي فيها مانيفست بتحمل بصمة جسمها وأعدادها؛ لو أي حاجة منها
        // مش مطابقة، الملف اتغيّر في الطريق (درايف، نسخ ولصق، تحميل ناقص) —
        // والاسترجاع بيمسحه قبل ما يكتب حرف. النسخ القديمة (من غير مانيفست) لسه
        // بتتقري بقواعد `preflight` بس، عشان ملفات الصفحة والنسخ اللي قبل العقد.
        if (root.has("manifest")) {
            val verdict = BackupVerify.check(json)
            if (verdict is BackupVerify.Check.Failed) {
                return Report(emptyMap(), emptyMap(), emptyMap(), "النسخة مش متحققة: " + verdict.reason)
            }
        }
        // ختم التقدّم: استرجاع كبير بيتقتل في النص بيرجع يقول وصل لكام سجل،
        // وإعادة التشغيل آمنة لأن الموجود بيتخطى بمعرّفه.
        val progressKey = RestoreProgress.keyOf(raw)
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
        // بيتنادى بعد كل مجموعة: الختم بيتكتب على القرص كل ٤٠٠ سجل.
        fun note() = RestoreProgress.tick(store, progressKey, written.values.sum())
        val skipped = linkedMapOf<String, Int>()
        val failed = linkedMapOf<String, Int>()
        var f = 0

        // **الحذف الناعم مايترجعش** (قرار الدكتور ١/١): سجل معلّم `deleted:true` في
        // النسخة اتمسح بعدها بقرار — الاسترجاع مابيرجّعوش ومابيعرضوش. بنشيلهم من
        // الجذر مرة واحدة بدل ما نكرر الشرط في تلتاشر مجموعة.
        listOf(
            "patients", "drugs", "services", "payments", "visits", "discounts",
            "followups", "expenses", "stores", "supplies", "storePays", "bookings", "prescriptions"
        ).forEach { name ->
            val arr = root.optJSONArray(name) ?: return@forEach
            val kept = JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (o.optBoolean("deleted", false)) continue
                kept.put(o)
            }
            root.put(name, kept)
        }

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
                    note = o.optString("note").ifBlank { o.optString("notes") },
                    // خطة العلاج بترجع مع المريض نفسه (`dental.plan`). نسخة قديمة
                    // مالهاش الحقل ده = خطة فاضية، مش ملف بايظ.
                    plan = planOf(o.optJSONObject("dental"))
                )
            )
            w++
        }
        written["مرضى"] = w; skipped["مرضى"] = s
        note()

        // **قايمة الأدوية** (مجموعة `drugs`): كانت **مش** في النسخة ولا في الاسترجاع،
        // فالاسترجاع كان بيرجّع المرضى والفلوس ويسيب «قائمة الأدوية» فاضية — وكل جرعة
        // افتراضية محفوظة معاها. ونسخ التطبيق اللي اتكتبت قبل النهاردة مالهاش مفتاح
        // `drugs` خالص: المفتاح الغايب = صفر دوا، مش ملف بايظ.
        w = 0; s = 0; f = 0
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
            if (ok) { w++; knownDrugs += id } else f++
        }
        written["أدوية"] = w; skipped["أدوية"] = s; failed["أدوية"] = f
        note()

        // **قايمة الخدمات والأسعار** (مجموعة `services`): نفس اللي الصفحة بتكتبها
        // (`saveService`: `name`, `price`, `active`). من غيرها الاسترجاع بيرجّع المرضى
        // والفلوس والأدوية ويسيب أسعار العيادة على اللي هي عليه — أو فاضية خالص على
        // تليفون جديد. المفتاح الغايب = صفر خدمة، مش ملف بايظ.
        w = 0; s = 0; f = 0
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
            if (ok) { w++; knownServices += id } else f++
        }
        written["خدمات"] = w; skipped["خدمات"] = s; failed["خدمات"] = f
        note()

        w = 0; s = 0; f = 0
        val payments = root.optJSONArray("payments") ?: JSONArray()
        val knownPatients = repo.patients().map { it.id }.toSet()
        for (i in 0 until payments.length()) {
            val o = payments.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val pid = o.optString("patientId").trim()
            if (id.isEmpty() || pid.isEmpty()) continue
            if (pid !in knownPatients) { s++; continue }          // مريض مش موجود — مفيش دفع يتيم
            if (repo.paymentsOf(pid).any { it.id == id }) { s++; continue }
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
            // **التاريخ بيتقرا زي ما المستودع بيقراه، مش بـ`Instant.parse` وبس.**
            // الصفحة بتكتب `date: "2026-12-20"` (يوم من غير وقت)، و`Instant.parse`
            // بترمي عليها — فالاسترجاع كان بيحوّل تاريخ كل دفعة في نسخة الصفحة
            // للنهاردة، ويحرّك تحصيل الشهر كله. `instant()` بياخد اليوم كبداية يوم.
            val at = instant(o.optString("date")) ?: Instant.now()
            // **الإلغاء بيتقرا هنا** (طلب ٢٩/١٢): الكاتب في `Drive` بيكتب `voidedAt`
            // و`voidedBy`، والقاري ماكانش بيقراهم — فدفعة اتلغت بقرار تعارض ترجع
            // **فلوس** على المريض بعد أي استرجاع. النسخة القديمة مالهاش الحقل،
            // والغايب معناه «مش ملغاة».
            val voided = voidedOf(o)
            repo.addPayment(
                Payment(
                    id = id,
                    patientId = pid,
                    amount = o.optDouble("amount", 0.0),
                    method = safeMethod,
                    at = at,
                    recordedBy = recordedByOf(o),
                    voidedAt = voided.first,
                    voidedBy = voided.second
                )
            )
            w++
        }
        written["مدفوعات"] = w; skipped["مدفوعات"] = s
        note()

        w = 0; s = 0; f = 0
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
            if (repo.visitsOf(pid).any { it.id == id }) { s++; continue }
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
            // نفس قاعدة الدفعة: `date` عند الصفحة يوم من غير وقت، و`instant()` بتاخده
            // كبداية اليوم بدل ما ترمي وتكتب الزيارة بتاريخ النهاردة.
            val at = instant(o.optString("date")) ?: Instant.now()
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
            if (ok) w++ else { f++; seenVisits.remove(id) }
        }
        written["زيارات"] = w; skipped["زيارات"] = s; failed["زيارات"] = f
        note()

        w = 0; s = 0; f = 0
        var fuWithoutClosure = 0
        var fuUnmapped = 0
        // **الخصومات**: الرصيد = الزيارات − المدفوعات − الخصومات، فنسخة من غير خصومات
        // بترجّع المرضى مديونين بأكتر من الحقيقة. الصفحة بتحفظها في discounts.
        w = 0; s = 0; f = 0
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
            if (ok) w++ else { f++; seenDiscounts.remove(id) }
        }
        written["خصومات"] = w; skipped["خصومات"] = s; failed["خصومات"] = f
        note()

        val followups = root.optJSONArray("followups") ?: JSONArray()
        val seenFu = mutableSetOf<String>()
        for (i in 0 until followups.length()) {
            val o = followups.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val pid = o.optString("patientId").trim()
            if (id.isEmpty() || pid.isEmpty()) continue
            if (pid !in knownPatients) { s++; continue }
            if (id in seenFu) { s++; continue }
            if (repo.followUps().any { it.id == id }) { s++; continue }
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
            if (ok) w++ else { f++; seenFu.remove(id) }
        }
        written["متابعات"] = w; skipped["متابعات"] = s; failed["متابعات"] = f
        note()

        // ---- المصروفات ----
        // **دفعة الاستور مصروفها بيتعمل معاها** ([ClinicRepo.addStorePay] بيكتب
        // `expenses` بمعرّف `ex-<الدفعة>`). فالمصروف اللي الدفعة بتشاور عليه مايترجعش
        // لوحده، وإلا الفلوس تتحسب مرتين: مرة بالمصروف الأصلي ومرة بمصروف الدفعة.
        w = 0; s = 0; f = 0
        val expenses = root.optJSONArray("expenses") ?: JSONArray()
        val linkedExpenseIds = mutableSetOf<String>()
        val storePaysJson = root.optJSONArray("storePays") ?: JSONArray()
        for (i in 0 until storePaysJson.length()) {
            val o = storePaysJson.optJSONObject(i) ?: continue
            o.optString("expenseId").trim().takeIf { it.isNotEmpty() }?.let { linkedExpenseIds += it }
        }
        val seenExpenses = mutableSetOf<String>()
        for (i in 0 until expenses.length()) {
            val o = expenses.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            if (id.isEmpty() || id in seenExpenses) continue
            seenExpenses += id
            // مصروف دفعة استور: بيتعمل مع الدفعة نفسها تحت، مش هنا.
            if (id in linkedExpenseIds || o.optString("supplyPayId").isNotBlank()) { s++; continue }
            if (repo.expenses().any { it.id == id }) { s++; continue }
            val type = o.optString("category").ifBlank { o.optString("type") }.trim()
            val at = instant(o.optString("date")) ?: Instant.now()
            val ok = runCatching {
                repo.addExpense(Expense(id = id, type = type, amount = o.optDouble("amount", 0.0), at = at, note = o.optString("note")))
            }.isSuccess
            if (ok) w++ else f++
        }
        written["مصروفات"] = w; skipped["مصروفات"] = s; failed["مصروفات"] = f
        note()

        // ---- الاستورات ----
        w = 0; s = 0; f = 0
        val stores = root.optJSONArray("stores") ?: JSONArray()
        val knownStores = repo.stores().map { it.id }.toMutableSet()
        for (i in 0 until stores.length()) {
            val o = stores.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            if (id.isEmpty()) continue
            if (id in knownStores) { s++; continue }
            val ok = runCatching {
                repo.addStore(
                    Store(
                        id = id,
                        name = o.optString("name").trim(),
                        phone = o.optString("phone"),
                        opening = o.optDouble("opening", 0.0)
                    )
                )
            }.isSuccess
            if (ok) { w++; knownStores += id } else f++
        }
        written["استورات"] = w; skipped["استورات"] = s; failed["استورات"] = f
        note()

        // ---- المستلزمات ----
        // **آخر مجموعة كانت بتتبلع بصمت.** القسم ده كان بيكتب في «مش قادر أسترجع»
        // «مستلزمات: N في النسخة»، يعني الطلب اللي اتبعت للاستور كان بيرجع عيادة
        // مافيهاش طلباتها. `saveSupply` هو نفس مسار الحفظ عند الصفحة (app.js:6014):
        // استبدال بالمعرّف، والحالة والملاحظة ووقت الطلب بيتحفظوا زي ما هم.
        w = 0; s = 0; f = 0
        val suppliesJson = root.optJSONArray("supplies") ?: JSONArray()
        val knownSupplies = repo.supplies().map { it.id }.toMutableSet()
        for (i in 0 until suppliesJson.length()) {
            val o = suppliesJson.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val name = o.optString("name").trim()
            if (id.isEmpty() || name.isEmpty()) { s++; continue }
            if (id in knownSupplies) { s++; continue }
            val ok = runCatching {
                repo.saveSupply(
                    Supply(
                        id = id,
                        name = name,
                        qty = if (o.has("qty")) o.optInt("qty", 1) else 1,
                        minQty = if (o.has("minQty")) o.optInt("minQty", 0) else 0,
                        storeId = o.optString("storeId"),
                        status = o.optString("status").ifBlank { "need" },
                        orderedAt = o.optString("orderedAt"),
                        note = o.optString("note")
                    )
                )
            }.getOrNull()
            if (ok != null && ok.state != WriteState.FAILED) { w++; knownSupplies += id } else f++
        }
        written["مستلزمات"] = w; skipped["مستلزمات"] = s; failed["مستلزمات"] = f
        note()

        // ---- دفعات الاستورات ----
        // `addStorePay(attemptId = معرّف الصفحة)` هو اللي بيخلي الاسترجاع التاني يكتب نفس
        // المستند بدل ما يزوّد دفعة ومصروفها. الاستور لازم يكون موجود (اتكتب فوق).
        w = 0; s = 0; f = 0
        val seenPays = mutableSetOf<String>()
        for (i in 0 until storePaysJson.length()) {
            val o = storePaysJson.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val sid = o.optString("storeId").trim()
            if (id.isEmpty() || sid.isEmpty()) continue
            if (id in seenPays) continue
            seenPays += id
            if (sid !in knownStores) { s++; continue }
            if (repo.allStorePays().any { it.id == id }) { s++; continue }
            val r = runCatching {
                repo.addStorePay(
                    storeId = sid,
                    amount = o.optDouble("amount", 0.0),
                    date = o.optString("date").take(10),
                    note = o.optString("note"),
                    attemptId = id
                )
            }.getOrNull()
            if (r != null && r.state != WriteState.FAILED) w++ else f++
        }
        written["دفعات استورات"] = w; skipped["دفعات استورات"] = s; failed["دفعات استورات"] = f
        note()

        // ---- الحجوزات ----
        // طابور اليوم. الحجز مالوش معنى من غير مريضه، فالمريض اللي مارجعش بيتخطى الحجز.
        w = 0; s = 0; f = 0
        val bookings = root.optJSONArray("bookings") ?: JSONArray()
        val knownBookingIds = repo.bookings().map { it.id }.toMutableSet()
        for (i in 0 until bookings.length()) {
            val o = bookings.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val pid = o.optString("patientId").trim()
            if (id.isEmpty() || pid.isEmpty()) continue
            if (pid !in knownPatients) { s++; continue }
            if (id in knownBookingIds) { s++; continue }
            val day = try { LocalDate.parse(o.optString("date").take(10)) } catch (e: Exception) { s++; continue }
            // `date` + `time` هو العقد اللي الصفحة بتكتبه؛ والوقت اللي مش مقروء يبقى 12:00
            // زي `bookingInstant` في المستودع، مش صفر.
            val hhmm = o.optString("time").trim()
            val at = runCatching {
                val parts = hhmm.split(":")
                val h = parts[0].toInt(); val m = if (parts.size > 1) parts[1].toInt() else 0
                day.atTime(h, m).atZone(java.time.ZoneId.of("Africa/Cairo")).toInstant()
            }.getOrElse { day.atStartOfDay(java.time.ZoneId.of("Africa/Cairo")).toInstant() }
            val ok = runCatching {
                repo.addBooking(
                    Booking(
                        id = id,
                        patientId = pid,
                        patientName = o.optString("patientName").ifBlank { repo.patient(pid)?.name ?: "" },
                        date = day,
                        at = at,
                        isFollowUp = o.optBoolean("followUp") || o.optString("fromFollowup").isNotBlank(),
                        note = o.optString("notes").ifBlank { o.optString("note") },
                        serviceName = o.optString("serviceName"),
                        serviceId = o.optString("serviceId"),
                        price = o.optDouble("price", 0.0),
                        discount = o.optDouble("discount", 0.0)
                    )
                )
            }.isSuccess
            if (ok) { w++; knownBookingIds += id } else f++
        }
        written["حجوزات"] = w; skipped["حجوزات"] = s; failed["حجوزات"] = f
        note()

        // ---- الروشتات ----
        // بيانات طبية: روشتة من غير بنودها ورقة بيضة، والملاحظات بتتقرا من `notes`.
        w = 0; s = 0; f = 0
        val rxs = root.optJSONArray("prescriptions") ?: JSONArray()
        val knownRx = repo.prescriptions().map { it.id }.toMutableSet()
        for (i in 0 until rxs.length()) {
            val o = rxs.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val pid = o.optString("patientId").trim()
            if (id.isEmpty() || pid.isEmpty()) continue
            if (pid !in knownPatients) { s++; continue }
            if (id in knownRx) { s++; continue }
            val itemsJson = o.optJSONArray("items") ?: o.optJSONArray("lines") ?: JSONArray()
            val lines = (0 until itemsJson.length()).mapNotNull { k ->
                val l = itemsJson.optJSONObject(k) ?: return@mapNotNull null
                val nm = l.optString("name").ifBlank { l.optString("drug") }
                val dose = l.optString("dose").ifBlank { l.optString("doseAr") }
                if (nm.isBlank() && dose.isBlank()) null else RxLine(nm, dose, l.optInt("qty", 1))
            }
            val at = instant(o.optString("date").ifBlank { o.optString("createdAt") }) ?: Instant.now()
            val notes = o.optString("notes").ifBlank { o.optString("note") }
            val ok = runCatching {
                repo.addPrescription(
                    Prescription(
                        id = id,
                        patientId = pid,
                        patientName = o.optString("patientName").ifBlank { repo.patient(pid)?.name ?: "" },
                        at = at,
                        lines = lines,
                        notes = notes
                    ),
                    notes
                )
            }.isSuccess
            if (ok) { w++; knownRx += id } else f++
        }
        written["روشتات"] = w; skipped["روشتات"] = s; failed["روشتات"] = f
        note()

        // اللي لسه ناقص، بسبب مكتوب — مش رقم مبهم.
        val notRestorable = linkedMapOf<String, String>()
        if (visitsNoLines > 0) {
            notRestorable["زيارات"] = "$visitsNoLines رجعت بالسعر من غير بنود الخدمة — النسخة القديمة مابتحفظهاش"
        }
        if (fuUnmapped > 0) {
            notRestorable["متابعات مرفوضة"] = "$fuUnmapped صف تاريخه مش مقروء في النسخة — اتخطى"
        }
        if (fuWithoutClosure > 0) {
            notRestorable["متابعات"] = "$fuWithoutClosure رجعت مفتوحة — النسخة القديمة مابتحفظش «خلصت/اتلغت»"
        }

        RestoreProgress.finish(store, progressKey, written.values.sum())
        return Report(written, skipped, notRestorable, failed = failed)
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
            "patients", "drugs", "services", "payments", "visits", "followups", "discounts",
            "expenses", "stores", "storePays", "bookings", "prescriptions", "supplies"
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

    /**
     * `dental` → خطوات الخطة. نفس شكل [planFields] في المستودع، والقراءة هنا
     * بتتعامل مع النسخة اللي كتبها التطبيق (`dental.plan`) وبتتخطى أي سطر مالوش معرّف.
     */
    private fun planOf(dental: org.json.JSONObject?): List<PlanStep> {
        val arr = dental?.optJSONArray("plan") ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id").trim()
            if (id.isEmpty()) return@mapNotNull null
            PlanStep(
                id = id,
                patientId = "",
                tooth = if (o.has("tooth")) o.optInt("tooth").takeIf { it in 11..48 } else null,
                serviceId = o.optString("serviceId"),
                serviceName = o.optString("serviceName"),
                done = o.optBoolean("done", false),
                addedAt = instant(o.optString("date")) ?: Instant.now(),
                doneAt = instant(o.optString("doneAt")),
                note = o.optString("note")
            )
        }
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

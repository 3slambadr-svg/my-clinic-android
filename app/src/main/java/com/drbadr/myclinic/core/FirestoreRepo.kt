package com.drbadr.myclinic.core

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.WriteBatch
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.ui.ClinicInfo
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * الكتابة في نسخة القراءة فقط (البناء `readonly`). الاستثناء ده هو الرسالة اللي الشاشة
 * بتوريها، فبيسمّي البناء بالاسم. الرفض هنا في المستودع مش في زرار: أي شاشة تحاول تكتب
 * بترمي، حتى لو الزرار سايب مفتوح.
 */
class ReadOnlyWriteRefused(action: String) : IllegalStateException(
    "نسخة قراءة فقط (readonly): «$action» ممنوعة — البناء ده بيقرا بيانات العيادة ومابيكتبش عليها"
)

/**
 * مستودع البيانات على Firestore — نفس مجموعات الصفحة، ونفس أسماء الحقول وأنواعها:
 * التواريخ نص ISO، والفلوس أرقام.
 *
 * القراءة بتتملا في مرآة محلية (mirror) عشان الشاشات تقرا بشكل متزامن من غير
 * ما تستنى الشبكة، والكتابة بتروح للسحابة وبتتحدّث في المرآة على طول.
 *
 * **المرآة مختومة بـ uid**: أي بيانات اتحمّلت لحساب ممنوع ترد على حساب تاني.
 */
class FirestoreRepo(
    private val uid: String,
    private val readOnly: Boolean = BuildConfig.READ_ONLY,
    // «عرض المرضى»: الليستة والبحث. من غيرها `patients()` بترجع فاضية، وشاشة
    // المرضى بتقول السبب. الاختيار (حجز/روشتة) بيفضل شغّال من `patientsForLookup`.
    override val canBrowsePatients: Boolean = false
) : ClinicRepo, ClinicInfo {

    private val db: FirebaseFirestore get() = Cloud.db()

    companion object {
        /** تصنيف مصروف دفعة الاستور — نفس تصنيف الصفحة `SUPPLY_EXPENSE_CAT`. */
        const val SUPPLY_EXPENSE_CAT = "خامات ومستلزمات"
    }
    // lazy عشان نسخة القراءة فقط تقدر تتبني من غير Firebase أصلاً (اختبار الوحدة بيثبت الرفض).
    private val clinic by lazy { db.document(Cloud.CLINIC_PATH) }

    /** نسخة القراءة فقط: كل كتابة بترمي قبل ما تلمس المرآة أو السحابة أو الطابور. */
    private fun refuseWrite(action: String) {
        if (readOnly) throw ReadOnlyWriteRefused(action)
    }

    private var loaded = false
    var lastError: String? = null
        private set

    private val patientList = mutableListOf<Patient>()
    private val bookingList = mutableListOf<Booking>()
    private val visitList = mutableListOf<Visit>()
    private val paymentList = mutableListOf<Payment>()
    private val followUpList = mutableListOf<FollowUp>()
    private val serviceList = mutableListOf<Service>()
    private val expenseList = mutableListOf<Expense>()
    private val supplyList = mutableListOf<Supply>()
    private val storeList = mutableListOf<Store>()
    private val storePayList = mutableListOf<StorePay>()
    private val rxList = mutableListOf<Prescription>()
    /** خصم كما هو في مجموعة `discounts` — بالتاريخ والملاحظة، مش المبلغ بس. */
    private data class DiscountRec(
        val id: String, val patientId: String, val amount: Double,
        val date: String, val note: String, val createdAt: String
    )

    /** خصومات على مستوى الملف — الصفحة بتطرحها من الرصيد، والتطبيق ماكانش بيقراها. */
    private val discountList = mutableListOf<DiscountRec>()

    /** اللي اتكتب محلياً ولسه ما اتأكدش من السحابة. */
    val pendingWrites = mutableListOf<String>()

    /** حالة كل سجل على حدة — الشاشة بتعرض حالة السطر بتاعها، مش حالة عامة. */
    private val writeStates = mutableMapOf<String, WriteState>()
    private var overdueDaysCache: Long = 7L
    /** أنواع المصروفات اللي الدكتور ضافها — `expenseCats` على مستند العيادة. */
    private var expenseCatsCache: List<String> = emptyList()
    /** نص رسالة طلب المستلزمات — `supplyTemplate` على مستند العيادة. */
    private var supplyTemplateCache: String = ""
    private var clinicNameCache: String = ""
    private var clinicSubtitleCache: String = ""
    private var clinicHoursCache: String = ""
    private var clinicPhoneCache: String = ""
    private var clinicAddressCache: String = ""

    override fun isLoaded(): Boolean = loaded

    /** تحميل كل المجموعات. بترجع عدد اللي اتحمّل، أو -1 لو فشلت. */
    fun loadAll(onDone: (Boolean, String?) -> Unit) {
        val collections = listOf(
            "patients", "bookings", "visits", "payments", "followups", "discounts",
            "services", "expenses", "supplies", "prescriptions"
        )
        // مستند العيادة: إعداد واحد بنحتاجه (overdueDays). قراءة مستند واحد، مرة عند الفتح.
        clinic.get()
            .addOnSuccessListener { d ->
                clinicNameCache = str(d, "name")
                clinicSubtitleCache = str(d, "subtitle")
                clinicPhoneCache = str(d, "phone")
                clinicAddressCache = str(d, "address")
                clinicHoursCache = str(d, "hours")
                // `overdueDays` جوه `settings` في مستند العيادة، مش على المستوى الأول.
                val settings = d.get("settings") as? Map<*, *>
                val v = (settings?.get("overdueDays") as? Number)?.toLong()
                    ?: (d.get("overdueDays") as? Number)?.toLong()
                if (v != null && v > 0L) overdueDaysCache = v
                val cats = d.get("expenseCats") as? List<*>
                expenseCatsCache = cats?.mapNotNull { it as? String }?.filter { it.isNotBlank() }
                    ?: emptyList()
                supplyTemplateCache = str(d, "supplyTemplate").ifBlank {
                    (settings?.get("supplyTemplate") as? String) ?: ""
                }
            }
        var remaining = collections.size
        var failed: String? = null
        for (name in collections) {
            clinic.collection(name).limit(2000).get()
                .addOnSuccessListener { snap -> fill(name, snap.documents) }
                .addOnFailureListener { e -> if (failed == null) failed = "$name: ${e.message}" }
                .addOnCompleteListener {
                    remaining--
                    if (remaining == 0) {
                        loaded = failed == null
                        lastError = failed
                        onDone(failed == null, failed)
                    }
                }
        }
    }

    /**
     * تعبئة قايمة من السحابة — من غير ما تاكل اللي لسه في الطابور.
     *
     * ده كان سبب أخطر حاجة في التطبيق: دفعة اتسجلت والنت واقع، فهي في الطابور وظهرة على
     * الشاشة. أول ما النت يرجع، `loadAll` بيستبدل المرايا المحلية بالسحابة — والدفعة
     * تختفي من الشاشة وهي لسه في الطابور. الدكتور يسجلها تاني، والمرضى يتخصم منهم مرتين.
     *
     * القاعدة دلوقتي: اللي ليه كتابة في الطابور بيفضل على الشاشة، واللي ليه مسح في
     * الطابور بيتشال منها — مهما قال السحابة.
     */
    private fun fill(name: String, docs: List<DocumentSnapshot>) {
        val keep = snapshotPending(name)
        fillFromCloud(name, docs)
        restorePending(name, keep)
    }

    private fun snapshotPending(name: String): List<Any> {
        val ids = Outbox.pendingIds(name)
        if (ids.isEmpty()) return emptyList()
        return when (name) {
            "patients" -> patientList.filter { it.id in ids }
            "bookings" -> bookingList.filter { it.id in ids }
            "visits" -> visitList.filter { it.id in ids }
            "payments" -> paymentList.filter { it.id in ids }
            "followups" -> followUpList.filter { it.id in ids }
            "discounts" -> discountList.filter { it.id in ids }
            "services" -> serviceList.filter { it.id in ids }
            "expenses" -> expenseList.filter { it.id in ids }
            "supplies" -> supplyList.filter { it.id in ids }
            "prescriptions" -> rxList.filter { it.id in ids }
            else -> emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun restorePending(name: String, keep: List<Any>) {
        val deleted = Outbox.pendingDeletes(name)
        when (name) {
            "patients" -> {
                patientList.removeAll { it.id in deleted }
                keep.forEach { r -> r as Patient; if (patientList.none { it.id == r.id }) patientList.add(r) }
            }
            "bookings" -> {
                bookingList.removeAll { it.id in deleted }
                keep.forEach { r -> r as Booking; if (bookingList.none { it.id == r.id }) bookingList.add(r) }
            }
            "visits" -> {
                visitList.removeAll { it.id in deleted }
                keep.forEach { r -> r as Visit; if (visitList.none { it.id == r.id }) visitList.add(r) }
            }
            "payments" -> {
                paymentList.removeAll { it.id in deleted }
                keep.forEach { r -> r as Payment; if (paymentList.none { it.id == r.id }) paymentList.add(r) }
            }
            "followups" -> {
                followUpList.removeAll { it.id in deleted }
                keep.forEach { r -> r as FollowUp; if (followUpList.none { it.id == r.id }) followUpList.add(r) }
            }
            "discounts" -> {
                discountList.removeAll { it.id in deleted }
                keep.forEach { r -> r as DiscountRec; if (discountList.none { it.id == r.id }) discountList.add(r) }
            }
            "services" -> {
                serviceList.removeAll { it.id in deleted }
                keep.forEach { r -> r as Service; if (serviceList.none { it.id == r.id }) serviceList.add(r) }
            }
            "expenses" -> {
                expenseList.removeAll { it.id in deleted }
                keep.forEach { r -> r as Expense; if (expenseList.none { it.id == r.id }) expenseList.add(r) }
            }
            "supplies" -> {
                supplyList.removeAll { it.id in deleted }
                keep.forEach { r -> r as Supply; if (supplyList.none { it.id == r.id }) supplyList.add(r) }
            }
            "prescriptions" -> {
                rxList.removeAll { it.id in deleted }
                keep.forEach { r -> r as Prescription; if (rxList.none { it.id == r.id }) rxList.add(r) }
            }
        }
    }

    private fun fillFromCloud(name: String, docs: List<DocumentSnapshot>) {
        when (name) {
            "patients" -> {
                patientList.clear()
                docs.forEach { d ->
                    patientList.add(
                        Patient(
                            id = d.id,
                            name = str(d, "name"),
                            phone = str(d, "phone"),
                            address = str(d, "address"),
                            note = str(d, "notes").ifBlank { str(d, "note") }
                        )
                    )
                }
            }
            "bookings" -> {
                bookingList.clear()
                docs.forEach { d ->
                    bookingList.add(
                        Booking(
                            id = d.id,
                            patientId = str(d, "patientId"),
                            patientName = str(d, "patientName"),
                            date = localDate(str(d, "date")),
                            at = bookingInstant(str(d, "time"), str(d, "at"), str(d, "date")),
                            isFollowUp = bool(d, "followUp"),
                            note = str(d, "notes").ifBlank { str(d, "note") },
                            serviceName = str(d, "serviceName"),
                            price = num(d, "price"),
                            discount = num(d, "discount"),
                            serviceGross = num(d, "serviceGross"),
                            status = str(d, "status").ifBlank { BookingStatus.BOOKED },
                            cancelKind = str(d, "cancelKind")
                        )
                    )
                }
            }
            "visits" -> {
                visitList.clear()
                docs.forEach { d ->
                    // بنود الزيارة (`items` في SPEC 5.10) — من غيرها كشف الحساب بيفقد
                    // سطور الخدمات وأسعارها، والزيارة بتبان رقم واحد بدل ورقة.
                    val lines = mutableListOf<VisitLine>()
                    (d.get("items") as? List<*>)?.forEach { row ->
                        val m = row as? Map<*, *> ?: return@forEach
                        val nm = (m["name"] as? String) ?: ""
                        if (nm.isNotBlank()) lines.add(
                            VisitLine(
                                serviceId = (m["serviceId"] as? String) ?: "",
                                name = nm,
                                price = (m["price"] as? Number)?.toDouble() ?: 0.0,
                                qty = (m["qty"] as? Number)?.toInt() ?: 1
                            )
                        )
                    }
                    visitList.add(
                        Visit(
                            id = d.id,
                            patientId = str(d, "patientId"),
                            at = instant(str(d, "date")),
                            services = lines,
                            discount = num(d, "discount"),
                            priceOverride = if (d.contains("price")) num(d, "price") else null,
                            isFollowUp = bool(d, "followUp"),
                            notes = str(d, "notes"),
                            bookingId = str(d, "bookingId")
                        )
                    )
                }
            }
            "payments" -> {
                paymentList.clear()
                docs.forEach { d ->
                    paymentList.add(
                        Payment(
                            id = d.id,
                            patientId = str(d, "patientId"),
                            amount = num(d, "amount"),
                            method = methodOf(str(d, "method")),
                            at = instant(str(d, "date")),
                            recordedBy = str(d, "by").ifBlank { str(d, "recordedBy") },
                            note = str(d, "note"),
                            visitId = str(d, "visitId")
                        )
                    )
                }
            }
            "followups" -> {
                followUpList.clear()
                docs.forEach { d ->
                    followUpList.add(
                        FollowUp(
                            id = d.id,
                            patientId = str(d, "patientId"),
                            patientName = str(d, "patientName"),
                            due = localDate(str(d, "date").ifBlank { str(d, "due") }),
                            note = str(d, "notes").ifBlank { str(d, "note") },
                            done = bool(d, "done"),
                            cancelled = bool(d, "cancelled"),
                            everyDays = num(d, "everyDays").toInt(),
                            missedCount = num(d, "missedCount").toInt(),
                            rollCount = num(d, "rollCount").toInt(),
                            origDate = str(d, "origDate").takeIf { it.isNotBlank() }?.let { localDate(it) },
                            bookingId = str(d, "bookingId"),
                            closedAt = str(d, "closedAt")
                        )
                    )
                }
            }
            "discounts" -> {
                discountList.clear()
                docs.forEach { d ->
                    discountList.add(
                        DiscountRec(
                            d.id, str(d, "patientId"), num(d, "amount"),
                            str(d, "date"), str(d, "note"), str(d, "createdAt")
                        )
                    )
                }
            }
            "services" -> {
                serviceList.clear()
                docs.forEach { d ->
                    serviceList.add(Service(d.id, str(d, "name"), num(d, "price"), bool(d, "active", true)))
                }
            }
            "expenses" -> {
                expenseList.clear()
                docs.forEach { d ->
                    expenseList.add(Expense(d.id, str(d, "category").ifBlank { str(d, "type") }, num(d, "amount"), instant(str(d, "date"))))
                }
            }
            "supplies" -> {
                supplyList.clear()
                docs.forEach { d ->
                    supplyList.add(
                        Supply(
                            d.id, str(d, "name"), num(d, "qty").toInt(),
                            if (d.contains("minQty")) num(d, "minQty").toInt() else 0,
                            str(d, "storeId"), str(d, "status").ifBlank { "pending" },
                            str(d, "orderedAt")
                        )
                    )
                }
            }
            "prescriptions" -> {
                rxList.clear()
                docs.forEach { d ->
                    // البنود والملاحظات بتيجي مع الروشتة — روشتة فاضية بتطبع ورقة بيضة
                    // وبتبان روشتة سليمة، وده أسوأ من الرفض.
                    val items = mutableListOf<RxLine>()
                    val arr = d.get("items") as? List<*>
                    arr?.forEach { row ->
                        val m = row as? Map<*, *> ?: return@forEach
                        val nm = (m["name"] as? String) ?: (m["drug"] as? String) ?: ""
                        val dose = (m["dose"] as? String) ?: (m["doseAr"] as? String) ?: ""
                        if (nm.isNotBlank() || dose.isNotBlank()) items.add(RxLine(nm, dose))
                    }
                    rxList.add(
                        Prescription(
                            d.id, str(d, "patientId"), str(d, "patientName"),
                            instant(str(d, "date").ifBlank { str(d, "createdAt") }),
                            items,
                            str(d, "notes").ifBlank { str(d, "note") }
                        )
                    )
                }
            }
        }
    }

    private fun str(d: DocumentSnapshot, k: String): String = (d.get(k) as? String) ?: ""
    private fun num(d: DocumentSnapshot, k: String): Double = (d.get(k) as? Number)?.toDouble() ?: 0.0
    private fun bool(d: DocumentSnapshot, k: String, def: Boolean = false): Boolean = (d.get(k) as? Boolean) ?: def

    private fun localDate(s: String): LocalDate =
        runCatching { LocalDate.parse(s.take(10)) }.getOrDefault(LocalDate.now())

    private fun instant(s: String): Instant =
        runCatching { Instant.parse(s) }
            .recoverCatching { localDate(s).atStartOfDay(ZoneId.systemDefault()).toInstant() }
            .getOrDefault(Instant.now())

    /**
     * وقت الحجز من المستند. `date` + `time` هو العقد المشترك: الصفحة بتكتبهم وبس،
     * والتطبيق بيكتبهم مع `at` كمان. فلو `time` موجود هو اللي بيحكم — `at` ممكن يبقى
     * قديم لما الصفحة تعدّل الوقت وماتلمسوش، و`date` لوحده بيرجّع 12 بالليل لحجز
     * الصفحة كتبته من غير `at`. الاتنين كانوا بيخلّوا حجز 5:30 يبان 12:00 في التطبيق.
     */
    private fun bookingInstant(time: String, iso: String, date: String): Instant {
        val d = localDate(date)
        val m = Regex("^(\\d{1,2}):(\\d{2})").find(Fmt.latinDigits(time.trim()))
        if (m != null) {
            val h = m.groupValues[1].toIntOrNull() ?: -1
            val mi = m.groupValues[2].toIntOrNull() ?: -1
            if (h in 0..23 && mi in 0..59) {
                return d.atTime(h, mi).atZone(ZoneId.systemDefault()).toInstant()
            }
        }
        if (iso.isNotBlank()) return instant(iso)
        return d.atStartOfDay(ZoneId.systemDefault()).toInstant()
    }

    /** الوقت ممكن يكون ISO كامل، أو «HH:mm» زي ما الصفحة بتكتب، أو مفيش. */
    private fun instantOrTime(iso: String, time: String, date: String): Instant {
        if (iso.isNotBlank()) return instant(iso)
        val d = localDate(date)
        val m = Regex("^(\\d{1,2}):(\\d{2})").find(com.drbadr.myclinic.core.Fmt.latinDigits(time.trim()))
        if (m != null) {
            val h = m.groupValues[1].toIntOrNull() ?: 0
            val mi = m.groupValues[2].toIntOrNull() ?: 0
            return d.atTime(h, mi).atZone(ZoneId.systemDefault()).toInstant()
        }
        return d.atStartOfDay(ZoneId.systemDefault()).toInstant()
    }

    private fun dayOf(i: Instant): String =
        i.atZone(ZoneId.systemDefault()).toLocalDate().toString()

    private fun hhmm(i: Instant): String {
        val t = i.atZone(ZoneId.systemDefault()).toLocalTime()
        // Locale.US is load-bearing, not cosmetic. java.util.Formatter localises digits, so on
        // his ar-EG phone this wrote «٠٢:٣٠» into the `time` field of every booking — a field the
        // web page shares, and one instantOrTime reads back with a \d regex that cannot match
        // ٠-٩. The booking then came back at midnight, silently, for both apps.
        return String.format(java.util.Locale.US, "%02d:%02d", t.hour, t.minute)
    }

    /**
     * قراءة طريقة الدفع: **مطابقة الاسم بالحرف الأول**، وبعدها بس المطابقة التقريبية
     * للمستندات القديمة اللي اتكتبت قبل التسع طرق. من غير كده «فودافون كاش» بترجع
     * «محفظة»، و«اتصالات/أورنج/WE Pay/بطاقة» بترجع «كاش» — رقم غلط في التقارير.
     */
    private fun methodOf(s: String): PayMethod {
        val exact = PayMethod.entries.firstOrNull { it.label == s.trim() }
        if (exact != null) return exact
        return fuzzyMethodOf(s)
    }

    private fun fuzzyMethodOf(s: String): PayMethod = when {
        s.contains("إنستا") || s.contains("insta", true) -> PayMethod.INSTAPAY
        // المحافظ والكارت لازم يتقروا بالاسم اللي اتكتبوا بيه، مش يتحولوا كاش —
        // دفعة فودافون كاش بتظهر كاش في التقارير معناها رقم غلط.
        s.contains("فودافون") || s.contains("vodafone", true) -> PayMethod.VODAFONE_CASH
        s.contains("اتصالات") || s.contains("etisalat", true) -> PayMethod.ETISALAT_CASH
        s.contains("أورنج") || s.contains("اورنج") || s.contains("orange", true) -> PayMethod.ORANGE_CASH
        s.contains("we pay", true) || s.contains("we_pay", true) -> PayMethod.WE_PAY
        s.contains("بطاق") || s.contains("فيزا") || s.contains("card", true) || s.contains("visa", true) -> PayMethod.CARD
        s.contains("محفظ") || s.contains("wallet", true) -> PayMethod.WALLET
        s.contains("تحويل") || s.contains("بنك") || s.contains("bank", true) -> PayMethod.BANK
        else -> PayMethod.CASH
    }

    // ---------- القراءة ----------
    override fun patients(): List<Patient> =
        if (canBrowsePatients) patientList.toList() else emptyList()

    override fun patientsForLookup(): List<Patient> = patientList.toList()
    override fun patient(id: String): Patient? = patientList.firstOrNull { it.id == id }
    override fun bookingsOn(date: LocalDate): List<Booking> = bookingList.filter { it.date == date }
    override fun bookings(): List<Booking> = bookingList.toList()
    override fun followUps(): List<FollowUp> =
        followUpList
            // الصفحة مابتكتبش `patientName` على المتابعة — بتحل الاسم من ملف المريض.
            // فالمتابعة اللي جاية منها بتيجي من غير اسم، وكانت بتظهر فاضية في التطبيق.
            .map { f ->
                if (f.patientName.isBlank()) f.copy(patientName = patient(f.patientId)?.name ?: "") else f
            }
            .sortedBy { it.due }
    override fun visitsOf(patientId: String): List<Visit> = visitList.filter { it.patientId == patientId }
    override fun paymentsOf(patientId: String): List<Payment> = paymentList.filter { it.patientId == patientId }
    override fun services(): List<Service> = serviceList.toList()
    override fun expenses(): List<Expense> = expenseList.toList()
    override fun supplies(): List<Supply> = supplyList.toList()
    override fun prescriptions(): List<Prescription> = rxList.toList()

    override fun addPrescription(p: Prescription, notes: String): WriteReceipt {
        refuseWrite("حفظ روشتة")
        val rec = if (p.notes == notes) p else p.copy(notes = notes)
        rxList.removeAll { it.id == rec.id }
        rxList.add(rec)
        return write("prescriptions", rec.id, mapOf(
            "patientId" to rec.patientId,
            "patientName" to rec.patientName,
            "date" to dayOf(rec.at),
            "createdAt" to rec.at.toString(),
            "notes" to notes,
            // نفس أسماء الحقول اللي القارئ بيدوّر عليها (name / dose) —
            // لو اختلفت، الروشتة بتتحفظ وترجع فاضية.
            "items" to rec.lines.map { mapOf("name" to it.drugEn, "dose" to it.doseAr) },
            "updatedBy" to uid,
            "updatedAt" to Instant.now().toString()
        ))
    }

    /**
     * الرصيد بنفس قاعدة الصفحة: الزيارات − المدفوعات − **الخصومات**.
     * والمريض اللي لسه في متابعة مش مديون (زي `inFollowup` عند الصفحة) —
     * من غير القاعدتين دول، شاشتين في نفس العيادة بيقولوا رقمين مختلفين.
     */
    /**
     * الرصيد = الزيارات − المدفوعات − الخصومات (SPEC 5.2)، وممكن يبقى سالب «له».
     *
     * كان بيرجّع صفر لأي مريض في متابعة، وقص عند صفر. النتيجة: الرئيسية بتحسب
     * «مديونيات المتابعات» من الدالة دي فبتطلع صفر دايمًا، والكارت اللي الدكتور طلبه
     * مابيظهرش أبدًا. «مش مديون» معناها `Money.debt` = 0، مش الرصيد = 0.
     */
    override fun balance(patientId: String): Double {
        val visits = visitList.filter { it.patientId == patientId }.sumOf { it.total }
        val paid = paymentList.filter { it.patientId == patientId }.sumOf { it.amount }
        val discounts = discountList.filter { it.patientId == patientId }.sumOf { it.amount }
        return visits - paid - discounts
    }

    /** خصومات المريض بترتيب الصفحة: التاريخ، وبعده وقت الإنشاء. */
    override fun discountsOf(patientId: String): List<Discount> =
        discountList.filter { it.patientId == patientId }
            .sortedWith(compareBy({ it.date }, { it.createdAt }))
            .map { Discount(it.id, it.patientId, it.amount, it.date, it.note, it.createdAt) }

    override fun clinicOverdueDays(): Long = overdueDaysCache

    // الحقل الفاضي بيرجع null، مش نص فاضي: الورقة بتشيله بدل ما تطبع سطر فاضي.
    override fun clinicName(): String? = clinicNameCache.ifBlank { null }
    override fun clinicSubtitle(): String? = clinicSubtitleCache.ifBlank { null }
    override fun clinicPhone(): String? = clinicPhoneCache.ifBlank { null }
    override fun clinicAddress(): String? = clinicAddressCache.ifBlank { null }
    override fun clinicHours(): String? = clinicHoursCache.ifBlank { null }

    override fun writeState(collection: String, id: String): WriteState =
        writeStates["$collection/$id"] ?: if (pendingWrites.contains("$collection/$id")) WriteState.QUEUED else WriteState.ACKED

    override fun retryWrite(collection: String, id: String) {
        refuseWrite("إعادة إرسال $collection/$id")
        val key = "$collection/$id"
        writeStates[key] = WriteState.QUEUED
        Outbox.schedule()
    }

    /** بيمسح المرآة والطابور — الحساب اللي خرج مابيسيبش كتاباته لحساب تاني. */
    fun reset() {
        patientList.clear(); bookingList.clear(); visitList.clear(); paymentList.clear()
        followUpList.clear(); serviceList.clear(); expenseList.clear(); supplyList.clear()
        rxList.clear(); discountList.clear(); storeList.clear(); storePayList.clear()
        pendingWrites.clear(); writeStates.clear()
        loaded = false; lastError = null
        Outbox.parkForSignOut()
    }

    // ---------- الكتابة ----------
    // كل كتابة: تحديث المرآة على طول (الشاشة تتحرك فوراً)، وكتابة على السحابة
    // بحقول محددة بس (merge) — مش المستند كله، عشان ما نمسحش حقول الصفحة.
    override fun addPatient(p: Patient): Patient {
        refuseWrite("إضافة مريض")
        patientList.removeAll { it.id == p.id }
        patientList.add(p)
        write("patients", p.id, mapOf(
            // الصفحة بتقرا `notes` — `note` لوحدها ملاحظة طبية بتضيع على الطرفين.
            "name" to p.name, "phone" to p.phone, "address" to p.address, "notes" to p.note,
            "createdAt" to p.createdAt.toString(), "updatedBy" to uid,
            "updatedAt" to Instant.now().toString()
        ))
        return p
    }

    /**
     * تعديل بيانات مريض موجود. استبدال بالمعرّف وكتابة الحقول اللي الشاشة بتعدّلها بس
     * (merge)، عشان ما نمسحش حقول الصفحة التانية زي `createdAt`. مريض مش موجود = فشل.
     */
    override fun updatePatient(p: Patient): WriteReceipt {
        refuseWrite("تعديل بيانات مريض")
        val idx = patientList.indexOfFirst { it.id == p.id }
        if (idx < 0) return WriteReceipt("patients", p.id, WriteState.FAILED)
        patientList[idx] = p
        // `update()` زي الحجز: مريض اتمسح من الصفحة مايرجعش ملف فاضي باسم ورقم تليفون بس.
        return patchExisting("patients", p.id, mapOf(
            "name" to p.name, "phone" to p.phone, "address" to p.address, "notes" to p.note,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { patientList.removeAll { it.id == p.id } }
    }

    /** مصروف — نفس حقول الصفحة: `category` (مش `type`)، `amount`، `date` يوم، `note`. */
    /** حالة الحجز — نفس قيم الصفحة (`booked` / `arrived` / `inchair` / `done` / `cancelled`). */
    override fun setBookingStatus(id: String, status: String, cancelKind: String): WriteReceipt {
        refuseWrite("تغيير حالة حجز")
        val idx = bookingList.indexOfFirst { it.id == id }
        if (idx < 0) return WriteReceipt("bookings", id, WriteState.FAILED)
        bookingList[idx] = bookingList[idx].copy(status = status, cancelKind = cancelKind)
        val fields = mutableMapOf<String, Any?>(
            "status" to status,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )
        if (cancelKind.isNotBlank()) fields["cancelKind"] = cancelKind
        if (status == BookingStatus.ARRIVED) fields["arrivedAt"] = Instant.now().toString()
        if (status == BookingStatus.DONE) fields["doneAt"] = Instant.now().toString()
        // `update()` مش `set(merge)`: الحجز اللي اتمسح من الصفحة كان بيتكتب تاني كسجل
        // فاضي فيه الحالة بس — مريض «وصل» وهو مجاش، ومن غير اسم ولا ميعاد ولا سعر.
        return patchExisting("bookings", id, fields) { bookingList.removeAll { it.id == id } }
    }

    override fun deleteExpense(id: String): WriteReceipt {
        refuseWrite("مسح مصروف")
        val existed = expenseList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("expenses", id, WriteState.FAILED)
        val key = "expenses/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("expenses", id)
        clinic.collection("expenses").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("expenses", id, queuedRev) }
            .addOnFailureListener { e ->
                writeStates[key] = WriteState.QUEUED
                // المسح فشل → بيتسجل في الطابور، مش بيختفي: السجل كان بيرجع
                // في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("expenses", id, uid)
                Outbox.schedule()
                lastError = "حذف مصروف $id فشل: ${e.message}"
            }
        return WriteReceipt("expenses", id, writeStates[key] ?: WriteState.QUEUED)
    }

    override fun expenseCats(): List<String> = expenseCatsCache

    /**
     * كتابة أنواع المصروفات على مستند العيادة — نفس `patchClinic({expenseCats})` في
     * الصفحة: حقل واحد على `clinics/main2`، فبيوصل لكل الأجهزة زي باقي الإعدادات.
     */
    private fun writeExpenseCats(list: List<String>, action: String): WriteReceipt {
        refuseWrite(action)
        expenseCatsCache = list
        val key = "clinic/expenseCats"
        writeStates[key] = WriteState.QUEUED
        clinic.set(mapOf("expenseCats" to list), com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED }
            .addOnFailureListener { e ->
                writeStates[key] = WriteState.QUEUED
                lastError = "$action فشل: ${e.message}"
            }
        return WriteReceipt("clinic", "expenseCats", writeStates[key] ?: WriteState.QUEUED)
    }

    override fun addExpenseCat(name: String): WriteReceipt {
        val clean = name.trim()
        if (clean.isBlank()) return WriteReceipt("clinic", "expenseCats", WriteState.FAILED)
        if (expenseCatsCache.any { it == clean }) return WriteReceipt("clinic", "expenseCats", WriteState.ACKED)
        return writeExpenseCats(expenseCatsCache + clean, "إضافة نوع مصروف")
    }

    override fun removeExpenseCat(name: String): WriteReceipt {
        val clean = name.trim()
        if (expenseCatsCache.none { it == clean }) return WriteReceipt("clinic", "expenseCats", WriteState.ACKED)
        return writeExpenseCats(expenseCatsCache.filter { it != clean }, "شيل نوع مصروف")
    }

    override fun addExpense(e: Expense): WriteReceipt {
        refuseWrite("تسجيل مصروف")
        expenseList.removeAll { it.id == e.id }
        expenseList.add(e)
        return write("expenses", e.id, mapOf(
            "category" to e.type, "amount" to e.amount, "date" to dayOf(e.at),
            "note" to e.note, "createdAt" to e.at.toString(),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
    }

    override fun addBooking(b: Booking) {
        refuseWrite("حجز جديد")
        bookingList.removeAll { it.id == b.id }
        bookingList.add(b)
        write("bookings", b.id, mapOf(
            "patientId" to b.patientId, "patientName" to b.patientName,
            "date" to b.date.toString(), "time" to hhmm(b.at), "at" to b.at.toString(),
            "status" to b.status, "phone" to (patient(b.patientId)?.phone ?: ""),
            "price" to b.price, "serviceName" to b.serviceName, "discount" to b.discount,
            "serviceGross" to b.serviceGross,
            "notes" to b.note, "createdAt" to Instant.now().toString(),
            "followUp" to b.isFollowUp, "fromFollowup" to b.isFollowUp,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
    }

    /**
     * تعديل حجز: نفس حقول التعديل بس، و`createdAt` مابيتكتبش عشان التعديل مايمسحش
     * تاريخ إنشاء الحجز. الـ`set(merge)` بيسيب أي حقل تاني في المستند (زي `items`)
     * زي ما هو، فالتعديل مش بيمسح حاجة الصفحة كتبتها.
     */
    override fun updateBooking(b: Booking): WriteReceipt {
        refuseWrite("تعديل حجز")
        val idx = bookingList.indexOfFirst { it.id == b.id }
        if (idx < 0) return WriteReceipt("bookings", b.id, WriteState.FAILED)
        bookingList[idx] = b
        // البنود بتتكتب مع السعر: الصفحة بتحسب إجمالي الحجز من `items` (recGross)، فسعر
        // اتغيّر هنا و`items` فضلت زي ما هي = الحجز بيتحسب عليها بمبلغ تاني خالص.
        val gross = if (b.serviceGross > 0.0) b.serviceGross else b.price + b.discount
        return patchExisting("bookings", b.id, mapOf(
            "patientId" to b.patientId, "patientName" to b.patientName,
            "date" to b.date.toString(), "time" to hhmm(b.at), "at" to b.at.toString(),
            "price" to b.price, "serviceName" to b.serviceName, "discount" to b.discount,
            "serviceGross" to gross,
            "items" to listOf(
                mapOf("serviceId" to "", "name" to b.serviceName, "price" to gross, "qty" to 1)
            ),
            "notes" to b.note, "phone" to (patient(b.patientId)?.phone ?: ""),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { bookingList.removeAll { it.id == b.id } }
    }

    /**
     * المرآة بتتحدث **بالاستبدال بالمعرّف**، مش بالإضافة. إعادة المحاولة بتبعت نفس
     * المعرّف، فالإضافة العمياء كانت بتخلي الدفعة تظهر مرتين على الشاشة ومستند واحد في السحابة.
     */
    override fun addPayment(p: Payment): WriteReceipt {
        refuseWrite("تسجيل دفعة")
        // نفس البوابة اللي في النسخة التجريبية: مبلغ مش صالح أو دفعة مكررة مابتتكتبش.
        paymentRefusal(p)?.let { cause ->
            lastError = "دفعة مرفوضة: $cause"
            return WriteReceipt("payments", p.id, WriteState.FAILED)
        }
        paymentList.removeAll { it.id == p.id }
        paymentList.add(p)
        return write("payments", p.id, mapOf(
            "patientId" to p.patientId, "amount" to p.amount, "method" to p.method.label,
            // `date` يوم بس «YYYY-MM-DD»: الصفحة بتفلتر نصياً `d >= from && d <= to`،
            // فأي وقت جوه النص بيخلي الدفعة مستحيلة الظهور في نفس يومها.
            "date" to dayOf(p.at), "createdAt" to p.at.toString(),
            "visitId" to p.visitId,
            "by" to p.recordedBy, "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
    }

    /**
     * تعديل دفعة في مكانها: `amount` و`method` بس، على نفس المستند.
     *
     * مش مسح وإعادة تسجيل: الإعادة بتدّي الدفعة `id` جديد و`date` بتاع النهارده،
     * فبتنقل فلوس من يوم ليوم وبتفكّ `visitId` بتاع الزيارة. `patchExisting`
     * بيكتب الحقول المذكورة بس، فالباقي (date, createdAt, visitId, by) مايتلمسش.
     * و`editedAt`/`editedBy` بيسيبوا أثر إن الرقم اتغيّر ومين غيّره.
     */
    override fun editPayment(id: String, amount: Double, method: PayMethod): WriteReceipt {
        refuseWrite("تعديل دفعة")
        val idx = paymentList.indexOfFirst { it.id == id }
        if (idx < 0) {
            lastError = "دفعة $id مش موجودة"
            return WriteReceipt("payments", id, WriteState.FAILED)
        }
        if (amount <= 0) {
            lastError = "دفعة مرفوضة: المبلغ لازم يكون أكبر من صفر"
            return WriteReceipt("payments", id, WriteState.FAILED)
        }
        val old = paymentList[idx]
        val now = Instant.now()
        paymentList[idx] = old.copy(amount = amount, method = method, editedAt = now)
        return patchExisting("payments", id, mapOf(
            "amount" to amount, "method" to method.label,
            "editedAt" to now.toString(), "editedBy" to uid,
            "updatedBy" to uid, "updatedAt" to now.toString()
        )) { paymentList[idx] = old }
    }

    override fun deletePayment(id: String): WriteReceipt {
        refuseWrite("مسح دفعة")
        paymentList.removeAll { it.id == id }
        val key = "payments/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("payments", id)
        clinic.collection("payments").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("payments", id, queuedRev) }
            .addOnFailureListener { e ->
                writeStates[key] = WriteState.QUEUED
                // المسح فشل → بيتسجل في الطابور، مش بيختفي: السجل كان بيرجع
                // في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("payments", id, uid)
                Outbox.schedule()
                lastError = "حذف دفعة $id فشل: ${e.message}"
            }
        return WriteReceipt("payments", id, writeStates[key] ?: WriteState.QUEUED)
    }

    /**
     * مسح زيارة: الزيارة والدفعات المربوطة بيها في **دفعة واحدة**، عشان مايحصلش نص مسح —
     * زيارة اتشالت ودفعاتها لسه في السحابة، أو العكس. «اسيب الدفعات» معناها `visitId`
     * بتتفضّى في نفس الدفعة، مش مسحها.
     */
    override fun deleteVisit(id: String, withPayments: Boolean): WriteReceipt {
        refuseWrite("مسح زيارة")
        val exists = visitList.any { it.id == id }
        if (!exists) return WriteReceipt("visits", id, WriteState.FAILED)
        val linked = paymentList.filter { it.visitId == id }
        // دفعة لسه في الطابور (اتسجلت من غير نت): السحابة ماشافتهاش، فمسحها في الدفعة
        // بيمسح مستند مش موجود — والطابور يبعت الإنشاء بعدها، فترجع دفعة يتيمة على زيارة
        // ممسوحة. الطابور بيتظبط بالقرار اللي الدكتور اختاره **قبل** أي نتيجة من السحابة،
        // ومش بيتساب لنجاح الدفعة يقرر.
        val queuedIds = Outbox.pendingIds("payments").toSet()
        val queuedLinked = linked.filter { queuedIds.contains(it.id) }
        val inCloud = linked.filter { !queuedIds.contains(it.id) }
        queuedLinked.forEach { p ->
            if (withPayments) {
                Outbox.enqueueDelete("payments", p.id, uid)
            } else {
                Outbox.enqueue("payments", p.id, mapOf("visitId" to ""), uid, patch = true)
            }
        }
        if (queuedLinked.isNotEmpty()) Outbox.schedule()
        // المرآة بتتظبط في نفس اللحظة: الشاشة والرصيد بيتحسبوا من هنا
        visitList.removeAll { it.id == id }
        if (withPayments) {
            paymentList.removeAll { it.visitId == id }
        } else {
            paymentList.forEachIndexed { i, p ->
                if (p.visitId == id) paymentList[i] = p.copy(visitId = "")
            }
        }
        val key = "visits/$id"
        writeStates[key] = WriteState.QUEUED
        val batch = db.batch()
        batch.delete(clinic.collection("visits").document(id))
        inCloud.forEach { p ->
            val ref = clinic.collection("payments").document(p.id)
            if (withPayments) batch.delete(ref) else batch.update(ref, "visitId", "")
        }
        batch.commit()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED }
            .addOnFailureListener { e ->
                lastError = "مسح الزيارة $id فشل: ${e.message}"
                writeStates[key] = WriteState.QUEUED
                // الطابور: الزيارة والدفعات بنفس القرار اللي اختاره الدكتور
                Outbox.enqueueDelete("visits", id, uid)
                inCloud.forEach { p ->
                    if (withPayments) {
                        Outbox.enqueueDelete("payments", p.id, uid)
                    } else {
                        Outbox.enqueue("payments", p.id, mapOf("visitId" to ""), uid, patch = true)
                    }
                }
                Outbox.schedule()
            }
        return WriteReceipt("visits", id, writeStates[key] ?: WriteState.QUEUED)
    }

    override fun addVisit(v: Visit) {
        refuseWrite("تسجيل زيارة")
        visitList.removeAll { it.id == v.id }
        visitList.add(v)
        write("visits", v.id, mapOf(
            "patientId" to v.patientId, "price" to v.total, "discount" to v.discount,
            "date" to dayOf(v.at), "createdAt" to v.at.toString(),
            "bookingId" to v.bookingId,
            // `items` زي الصفحة بالحرف (SPEC 5.10): البنود قبل الخصم، و`price` الصافي.
            "items" to v.services.map {
                mapOf("serviceId" to it.serviceId, "name" to it.name, "price" to it.price, "qty" to it.qty)
            },
            "notes" to v.notes,
            "followUp" to v.isFollowUp, "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
    }

    /**
     * مسح حجز — نفس مسار `deleteBookingNow` في الصفحة (`app.js:3710-3730`):
     * الحجز بيتشال، والمتابعات اللي اتعملت منه بتتشال، لكن المتابعة اللي الحجز جاء منها
     * بترجع مستحقة زي ما كانت (بتاريخ الحجز، مش خلصت ومش متلغية، ومن غير رابط)،
     * والزيارة اللي اتسجلت منه بتفضل لأنها حساب — بيتشال منها رقم الحجز بس عشان
     * مايفضلش صف بيشاور على ممسوح. الدفعات مابتتلمسش خالص: الدفعة على المريض مش على الميعاد.
     */
    override fun deleteBooking(id: String): WriteReceipt {
        refuseWrite("مسح حجز")
        val b = bookingList.firstOrNull { it.id == id }
            ?: return WriteReceipt("bookings", id, WriteState.FAILED)
        val fromFollowUp = followUpList.firstOrNull { it.bookingId == id }
        if (fromFollowUp != null) {
            val back = fromFollowUp.copy(due = b.date, done = false, cancelled = false, bookingId = "")
            followUpList[followUpList.indexOf(fromFollowUp)] = back
            patchExisting("followups", back.id, mapOf(
                "date" to back.due.toString(), "done" to false, "cancelled" to false,
                "bookingId" to "", "updatedBy" to uid, "updatedAt" to Instant.now().toString()
            )) { followUpList.removeAll { it.id == back.id } }
        } else {
            followUpList.filter { it.bookingId == id }.forEach { f ->
                followUpList.removeAll { it.id == f.id }
                val fk = "followups/${f.id}"
                writeStates[fk] = WriteState.QUEUED
                val queuedRevF = Outbox.revOf("followups", f.id)
                clinic.collection("followups").document(f.id).delete()
                    .addOnSuccessListener { writeStates[fk] = WriteState.ACKED; Outbox.removeIfUnchanged("followups", f.id, queuedRevF) }
                    .addOnFailureListener { e ->
                        writeStates[fk] = WriteState.QUEUED
                        lastError = "حذف متابعة ${f.id} فشل: ${e.message}"
                    }
            }
        }
        visitList.filter { it.bookingId == id }.forEach { v ->
            visitList[visitList.indexOf(v)] = v.copy(bookingId = "")
            patchExisting("visits", v.id, mapOf(
                "bookingId" to "", "updatedBy" to uid, "updatedAt" to Instant.now().toString()
            )) { visitList.removeAll { it.id == v.id } }
        }
        bookingList.removeAll { it.id == id }
        val key = "bookings/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("bookings", id)
        clinic.collection("bookings").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("bookings", id, queuedRev) }
            .addOnFailureListener { e ->
                writeStates[key] = WriteState.QUEUED
                // المسح فشل → بيتسجل في الطابور، مش بيختفي: السجل كان بيرجع
                // في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("bookings", id, uid)
                Outbox.schedule()
                lastError = "حذف حجز $id فشل: ${e.message}"
            }
        return WriteReceipt("bookings", id, writeStates[key] ?: WriteState.QUEUED)
    }

    /**
     * خصم على حساب المريض. الحقول نفس اللي الصفحة بتكتبها في `discounts`:
     * `{patientId, amount, date, note}` مع `createdAt`. `date` يوم بس «YYYY-MM-DD»
     * لأن فلتر الفترة في الصفحة بيقارن النص `d.date >= from`.
     */
    override fun addDiscount(d: Discount): WriteReceipt {
        refuseWrite("تسجيل خصم")
        val created = d.createdAt.ifBlank { Instant.now().toString() }
        val day = d.date.ifBlank { dayOf(Instant.now()) }
        discountList.removeAll { it.id == d.id }
        discountList.add(DiscountRec(d.id, d.patientId, d.amount, day, d.note, created))
        return write("discounts", d.id, mapOf(
            "patientId" to d.patientId, "amount" to d.amount,
            "date" to day, "note" to d.note, "createdAt" to created,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
    }

    /**
     * تعديل مبلغ خصم في مكانه: amount بس على نفس المستند، مع أثر التعديل.
     * المسح وإعادة التسجيل بيدّي الخصم id جديد ويحرّك date/createdAt،
     * فالسطر بيفضل مكانه في الكشف.
     */
    override fun editDiscount(id: String, amount: Double): WriteReceipt {
        refuseWrite("تعديل خصم")
        val idx = discountList.indexOfFirst { it.id == id }
        if (idx < 0) {
            lastError = "خصم $id مش موجود"
            return WriteReceipt("discounts", id, WriteState.FAILED)
        }
        if (amount <= 0) {
            lastError = "خصم مرفوض: المبلغ لازم يكون أكبر من صفر"
            return WriteReceipt("discounts", id, WriteState.FAILED)
        }
        val old = discountList[idx]
        val now = Instant.now()
        discountList[idx] = old.copy(amount = amount)
        return patchExisting("discounts", id, mapOf(
            "amount" to amount,
            "editedAt" to now.toString(), "editedBy" to uid,
            "updatedBy" to uid, "updatedAt" to now.toString()
        )) { discountList[idx] = old }
    }

    override fun deleteDiscount(id: String): WriteReceipt {
        refuseWrite("مسح خصم")
        discountList.removeAll { it.id == id }
        val key = "discounts/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("discounts", id)
        clinic.collection("discounts").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("discounts", id, queuedRev) }
            .addOnFailureListener { e ->
                writeStates[key] = WriteState.QUEUED
                // المسح فشل → بيتسجل في الطابور، مش بيختفي: السجل كان بيرجع
                // في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("discounts", id, uid)
                Outbox.schedule()
                lastError = "حذف خصم $id فشل: ${e.message}"
            }
        return WriteReceipt("discounts", id, writeStates[key] ?: WriteState.QUEUED)
    }

    /**
     * متابعة. الحقول زي مجموعة `followups` عند الصفحة:
     * `{patientId, date, note, everyDays, done, cancelled}` — و`patientName` كمان عشان
     * شاشة المتابعات في التطبيق بتقراه من السجل نفسه.
     */
    override fun addFollowUp(f: FollowUp): WriteReceipt {
        refuseWrite("تسجيل متابعة")
        // الصفحة بتقرا التكرار بـ `Number(f.everyDays) || 2`، فالصفر عندها = «كل يومين».
        // التطبيق مابيعملش متابعة «مرة واحدة» من أي شاشة، فبنكتب نفس الافتراضي بدل ما
        // نكتب صفر يبقى له معنى تاني على الطرف التاني.
        val repeated = if (f.everyDays > 0) f else f.copy(everyDays = 2)
        // وقت القفل بيتكتب مع القفل: من غيره عدّاد التأخير مابيعرفش يبدأ من يوم القفل (SPEC 5.6).
        val stamped = if ((repeated.done || repeated.cancelled) && repeated.closedAt.isBlank()) repeated.copy(closedAt = Instant.now().toString()) else repeated
        // موجود قبل كده = تعديل على مستند قايم (تمرير متابعة، قفل) → `update()`.
        // جديد = إنشاء. الفرق مهم: التعديل على مستند اتمسح من الصفحة مايعملوش سجل جديد.
        val existed = followUpList.any { it.id == stamped.id }
        followUpList.removeAll { it.id == stamped.id }
        followUpList.add(stamped)
        val f = stamped
        val fuFields = mapOf(
            "patientId" to f.patientId, "patientName" to f.patientName,
            "date" to f.due.toString(), "note" to f.note,
            "everyDays" to f.everyDays, "done" to f.done, "cancelled" to f.cancelled,
            "missedCount" to f.missedCount, "rollCount" to f.rollCount,
            "origDate" to (f.origDate?.toString() ?: ""),
            "bookingId" to f.bookingId, "closedAt" to f.closedAt,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )
        return if (existed) patchExisting("followups", f.id, fuFields) { followUpList.removeAll { it.id == f.id } }
        else write("followups", f.id, fuFields)
    }

    /**
     * «تعديل الفلوس»: استبدال بالمعرّف، مش إضافة. الإضافة كانت بتعمل خصم مزدوج
     * وتزحزح كل «الرصيد بعدها». مفيش زيارة بالمعرّف = فشل صريح.
     */
    override fun setVisitPrice(visitId: String, price: Double, discount: Double): WriteReceipt {
        refuseWrite("تعديل فلوس زيارة")
        val idx = visitList.indexOfFirst { it.id == visitId }
        if (idx < 0) return WriteReceipt("visits", visitId, WriteState.FAILED)
        val updated = reprice(visitList[idx], price, discount)
        visitList[idx] = updated
        return patchExisting("visits", visitId, mapOf(
            "price" to updated.total, "discount" to discount,
            // البنود بتتكتب كمان: المبلغ الجديد ممكن يزوّد على أول بند، و`items` هو
            // اللي بيخلي مجموع العمود = الكارت.
            "items" to updated.services.map {
                mapOf("serviceId" to it.serviceId, "name" to it.name, "price" to it.price, "qty" to it.qty)
            },
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { visitList.removeAll { it.id == visitId } }
    }

    // ---------- المستلزمات والاستورات ----------

    override fun stores(): List<Store> = storeList.toList()

    override fun storePaysOf(storeId: String): List<StorePay> =
        storePayList.filter { it.storeId == storeId }.sortedBy { it.at }

    /**
     * قراءة الاستورات ودفعاتها — مرة واحدة عند فتح شاشة المستلزمات.
     * مش جزء من `loadAll`: التطبيق بيفتح على الرئيسية، وسحب مجموعتين زيادة مع كل فتحة
     * بياكل من حصة فايربيز اليومية من غير ما حد يطلب.
     */
    override fun loadStores(onDone: (Boolean) -> Unit) {
        var left = 2
        var ok = true
        val done: (Boolean) -> Unit = { one ->
            if (!one) ok = false
            left--
            if (left == 0) onDone(ok)
        }
        clinic.collection("stores").get()
            .addOnSuccessListener { snap ->
                storeList.clear()
                snap.documents.forEach { d ->
                    storeList.add(Store(d.id, str(d, "name"), str(d, "phone"), num(d, "opening")))
                }
                done(true)
            }
            .addOnFailureListener { e -> lastError = "قراءة الاستورات فشلت: ${e.message}"; done(false) }
        clinic.collection("storePays").get()
            .addOnSuccessListener { snap ->
                storePayList.clear()
                snap.documents.forEach { d ->
                    storePayList.add(
                        StorePay(
                            d.id, str(d, "storeId"), num(d, "amount"), instant(str(d, "date")),
                            str(d, "note"), str(d, "expenseId").ifBlank { null }
                        )
                    )
                }
                done(true)
            }
            .addOnFailureListener { e -> lastError = "قراءة دفعات الاستورات فشلت: ${e.message}"; done(false) }
    }

    override fun addStore(s: Store): WriteReceipt {
        refuseWrite("إضافة استور")
        storeList.removeAll { it.id == s.id }
        storeList.add(s)
        return write("stores", s.id, mapOf(
            "name" to s.name, "phone" to s.phone, "opening" to s.opening,
            "createdAt" to Instant.now().toString(),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
    }

    /**
     * دفعة استور = مصروف مربوط بيها. نفس `addStorePay` عند الصفحة (app.js 4633):
     * `storePays` + `expenses` بتصنيف «خامات ومستلزمات»، وبعدها `expenseId` على الدفعة.
     */
    override fun addStorePay(storeId: String, amount: Double, date: String, note: String): WriteReceipt {
        refuseWrite("تسجيل دفعة استور")
        val store = storeList.firstOrNull { it.id == storeId }
            ?: return WriteReceipt("storePays", "", WriteState.FAILED)
        if (amount <= 0.0) return WriteReceipt("storePays", "", WriteState.FAILED)
        val now = Instant.now()
        val day = date.ifBlank { dayOf(now) }
        val payId = "sp-" + now.toEpochMilli()
        val expId = "ex-" + now.toEpochMilli()
        val expNote = "دفعة لاستور ${store.name}" + if (note.isNotBlank()) " — $note" else ""
        storePayList.add(StorePay(payId, storeId, amount, now, note, expId))
        expenseList.add(Expense(expId, SUPPLY_EXPENSE_CAT, amount, now, expNote))
        write("storePays", payId, mapOf(
            "storeId" to storeId, "amount" to amount, "date" to day, "note" to note,
            "createdAt" to now.toString(), "expenseId" to expId,
            "updatedBy" to uid, "updatedAt" to now.toString()
        ))
        write("expenses", expId, mapOf(
            "category" to SUPPLY_EXPENSE_CAT, "amount" to amount, "date" to day,
            "note" to expNote, "supplyPayId" to payId, "createdAt" to now.toString(),
            "updatedBy" to uid, "updatedAt" to now.toString()
        ))
        return WriteReceipt("storePays", payId, WriteState.QUEUED)
    }

    override fun deleteStorePay(id: String): WriteReceipt {
        refuseWrite("مسح دفعة استور")
        val pay = storePayList.firstOrNull { it.id == id }
            ?: return WriteReceipt("storePays", id, WriteState.FAILED)
        storePayList.removeAll { it.id == id }
        // المصروف بيمسح معاها. مصروف بيفضل بعد مسح الدفعة = مبلغ في حساباته اتدفعش.
        pay.expenseId?.let { exId ->
            expenseList.removeAll { it.id == exId }
            clinic.collection("expenses").document(exId).delete()
        }
        val key = "storePays/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("storePays", id)
        clinic.collection("storePays").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("storePays", id, queuedRev) }
            .addOnFailureListener { e ->
                writeStates[key] = WriteState.QUEUED
                // المسح فشل → بيتسجل في الطابور، مش بيختفي: السجل كان بيرجع
                // في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("storePays", id, uid)
                Outbox.schedule()
                lastError = "حذف دفعة استور $id فشل: ${e.message}"
            }
        return WriteReceipt("storePays", id, writeStates[key] ?: WriteState.QUEUED)
    }

    override fun markSupplyOrdered(itemId: String, at: Instant): WriteReceipt {
        refuseWrite("طلب مستلزمات")
        val idx = supplyList.indexOfFirst { it.id == itemId }
        if (idx < 0) return WriteReceipt("supplies", itemId, WriteState.FAILED)
        supplyList[idx] = supplyList[idx].copy(status = "ordered", orderedAt = at.toString())
        return patchExisting("supplies", itemId, mapOf(
            "status" to "ordered", "orderedAt" to at.toString(),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { supplyList.removeAll { it.id == itemId } }
    }

    override fun saveSupply(s: Supply): WriteReceipt {
        refuseWrite("حفظ صنف مستلزمات")
        val idx = supplyList.indexOfFirst { it.id == s.id }
        if (idx >= 0) supplyList[idx] = s else supplyList.add(s)
        val supplyFields = mapOf(
            "name" to s.name, "qty" to s.qty, "minQty" to s.minQty, "storeId" to s.storeId,
            "status" to s.status, "orderedAt" to s.orderedAt,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )
        return if (idx >= 0) patchExisting("supplies", s.id, supplyFields) { supplyList.removeAll { it.id == s.id } }
        else write("supplies", s.id, supplyFields)
    }

    override fun deleteSupply(id: String): WriteReceipt {
        refuseWrite("مسح صنف مستلزمات")
        val existed = supplyList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("supplies", id, WriteState.FAILED)
        val key = "supplies/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("supplies", id)
        clinic.collection("supplies").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("supplies", id, queuedRev) }
            .addOnFailureListener { e ->
                writeStates[key] = WriteState.QUEUED
                // المسح فشل → بيتسجل في الطابور، مش بيختفي: السجل كان بيرجع
                // في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("supplies", id, uid)
                Outbox.schedule()
                lastError = "حذف صنف $id فشل: ${e.message}"
            }
        return WriteReceipt("supplies", id, writeStates[key] ?: WriteState.QUEUED)
    }

    override fun deleteStore(id: String): WriteReceipt {
        refuseWrite("مسح استور")
        val existed = storeList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("stores", id, WriteState.FAILED)
        val key = "stores/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("stores", id)
        clinic.collection("stores").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("stores", id, queuedRev) }
            .addOnFailureListener { e ->
                writeStates[key] = WriteState.QUEUED
                // المسح فشل → بيتسجل في الطابور، مش بيختفي: السجل كان بيرجع
                // في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("stores", id, uid)
                Outbox.schedule()
                lastError = "حذف استور $id فشل: ${e.message}"
            }
        return WriteReceipt("stores", id, writeStates[key] ?: WriteState.QUEUED)
    }

    override fun supplyTemplate(): String = supplyTemplateCache

    override fun setSupplyStore(itemId: String, storeId: String): WriteReceipt {
        refuseWrite("نقل مستلزمات")
        val idx = supplyList.indexOfFirst { it.id == itemId }
        if (idx < 0) return WriteReceipt("supplies", itemId, WriteState.FAILED)
        supplyList[idx] = supplyList[idx].copy(storeId = storeId)
        return patchExisting("supplies", itemId, mapOf(
            "storeId" to storeId,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { supplyList.removeAll { it.id == itemId } }
    }

    override fun setSupplyStatus(itemId: String, status: String): WriteReceipt {
        refuseWrite("تغيير حالة مستلزم")
        val idx = supplyList.indexOfFirst { it.id == itemId }
        if (idx < 0) return WriteReceipt("supplies", itemId, WriteState.FAILED)
        supplyList[idx] = supplyList[idx].copy(status = status)
        return patchExisting("supplies", itemId, mapOf(
            "status" to status,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { supplyList.removeAll { it.id == itemId } }
    }

    override fun deletePatient(id: String) {
        refuseWrite("مسح ملف مريض")
        // الـ ids من المرآة **قبل** ما تتشال: لو القراءة من السحابة فشلت (ومن غير نت
        // بتفشل دايمًا)، دي الوسيلة الوحيدة اللي نعرف بيها دفعاته وحجوزاته عشان
        // تتسجل في الطابور. قبل كده المسح كان بيقول FAILED ومايدخلش الطابور خالص:
        // المريض يختفي من الشاشة، ويفضل في السحابة بفلوسه، ويرجع في أول تحميل.
        val linkedIds: Map<String, List<String>> = mapOf(
            "bookings" to bookingList.filter { it.patientId == id }.map { it.id },
            "visits" to visitList.filter { it.patientId == id }.map { it.id },
            "payments" to paymentList.filter { it.patientId == id }.map { it.id },
            "discounts" to discountList.filter { it.patientId == id }.map { it.id },
            "prescriptions" to rxList.filter { it.patientId == id }.map { it.id },
            "followups" to followUpList.filter { it.patientId == id }.map { it.id }
        )
        patientList.removeAll { it.id == id }
        visitList.removeAll { it.patientId == id }
        paymentList.removeAll { it.patientId == id }
        bookingList.removeAll { it.patientId == id }
        followUpList.removeAll { it.patientId == id }
        rxList.removeAll { it.patientId == id }
        // المسح الحقيقي: دفعة واحدة على المريض وكل مجموعاته المرتبطة — زي
        // `deletePatientFull` في الصفحة. قبل كده كان بيقول «اتمسح» وهو مابيمسحش
        // حاجة من السحابة، فالمريض بيرجع في أول تحميل.
        discountList.removeAll { it.patientId == id }
        val batch: WriteBatch = db.batch()
        val links = listOf("bookings", "visits", "payments", "discounts", "prescriptions", "followups")
        val key = "delete:$id"
        pendingWrites.add(key)
        writeStates["patients/$id"] = WriteState.QUEUED
        // نجيب مستندات المريض من كل مجموعة الأول، بعدين نمسحهم كلهم في دفعة واحدة
        var pending = links.size + 1
        var failure: String? = null
        fun done() {
            pending--
            if (pending > 0) return
            if (failure != null) {
                // القراءة نفسها فشلت (أغلب الوقت: مفيش نت). المسح بيتسجل في الطابور
                // وينفّذ لما الشبكة ترجع — نفس اللي بيعمله مسح الدفعة والحجز.
                lastError = failure
                pendingWrites.remove(key)
                queuePatientDeletes(id, linkedIds)
                return
            }
            batch.commit()
                .addOnSuccessListener {
                    pendingWrites.remove(key)
                    writeStates["patients/$id"] = WriteState.ACKED
                }
                .addOnFailureListener { e ->
                    lastError = "مسح ملف $id فشل: ${e.message}"
                    pendingWrites.remove(key)
                    queuePatientDeletes(id, linkedIds)
                }
        }
        clinic.collection("patients").document(id).get()
            .addOnSuccessListener { batch.delete(it.reference); done() }
            .addOnFailureListener { failure = "قراءة المريض فشلت: ${it.message}"; done() }
        links.forEach { c ->
            clinic.collection(c).whereEqualTo("patientId", id).get()
                .addOnSuccessListener { snap -> snap.documents.forEach { batch.delete(it.reference) }; done() }
                .addOnFailureListener { e -> failure = "قراءة $c فشلت: ${e.message}"; done() }
        }
    }

    /**
     * مسح مريض كامل بيتسجل في الطابور: المريض نفسه + كل سجل مرتبط بيه من المرآة.
     * الحالة QUEUED مش FAILED — «هيتنفّذ لما الشبكة ترجع» هي الحقيقة.
     */
    private fun queuePatientDeletes(id: String, linked: Map<String, List<String>>) {
        writeStates["patients/$id"] = WriteState.QUEUED
        Outbox.enqueueDelete("patients", id, uid)
        linked.forEach { (collection, ids) ->
            ids.forEach { childId -> Outbox.enqueueDelete(collection, childId, uid) }
        }
        Outbox.schedule()
    }

    /**
     * تعديل سجل **موجود**. `update()` بقصد مش `set(merge)`: `set` بيعمل المستند لو مش
     * موجود، فسجل اتمسح على الصفحة كان بيرجع من التطبيق كسجل ناقص (حالة بس، من غير
     * صاحبه ولا ميعاده ولا سعره). لو المستند مش موجود: السجل بيتشال من المرآة،
     * والنتيجة FAILED، ومابيتحطش في الطابور عشان مايتخلقش بعد شوية.
     */
    private fun patchExisting(collection: String, id: String, fields: Map<String, Any?>, onMissing: () -> Unit): WriteReceipt {
        refuseWrite("تعديل $collection/$id")
        val key = "$collection/$id"
        val clean = fields.entries.filter { it.value != null }.associate { it.key to it.value!! }
        pendingWrites.add(key)
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقها. لو كتابة أحدث دخلت الطابور قبل ما النجاح ده
        // يرجع، البند الجديد بيسب مكانه — مش بيتشال مع نسخة قديمة.
        val queuedRev = Outbox.revOf(collection, id)
        clinic.collection(collection).document(id).update(clean)
            .addOnSuccessListener {
                pendingWrites.remove(key)
                writeStates[key] = WriteState.ACKED
                // مفيش بند وقت الكتابة (queuedRev = -1)؟ أي بند يظهر بعد كده أحدث مننا،
                // فمابنمسحهوش. قبل كده الفرع ده كان بيمسح بلا شرط.
                if (queuedRev >= 0) Outbox.removeIfUnchanged(collection, id, queuedRev)
            }
            .addOnFailureListener { e ->
                pendingWrites.remove(key)
                val missing = e is com.google.firebase.firestore.FirebaseFirestoreException &&
                    e.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.NOT_FOUND
                if (missing && Outbox.pendingIds(collection).contains(id)) {
                    // مفيش مستند في السحابة لسه لأن إنشاءه نفسه في الطابور (اتعمل والتطبيق
                    // أوفلاين). التعديل بيتضم لبند الإنشاء — `Outbox.enqueue` بيدمج — فلما
                    // الطابور يمشي السجل بيتكتب كامل بحالته الجديدة، مش حالة على الفاضي.
                    writeStates[key] = WriteState.QUEUED
                    Outbox.enqueue(collection, id, clean, uid, patch = true)
                    Outbox.schedule()
                } else if (missing) {
                    writeStates[key] = WriteState.FAILED
                    lastError = "$collection/$id مش موجود في السحابة — اتشال من الشاشة"
                    onMissing()
                } else {
                    writeStates[key] = WriteState.QUEUED
                    Outbox.enqueue(collection, id, clean, uid, patch = true)
                    Outbox.schedule()
                    lastError = "تعديل $collection/$id فشل — اتحفظ في الطابور: ${e.message}"
                }
            }
        return WriteReceipt(collection, id, WriteState.QUEUED)
    }

    /**
     * الكتابة: المرآة على طول، وبعدين السحابة.
     * نجحت = ACKED. فشلت = السجل بيتخزن في الطابور الدائم ويتبعت لما النت يرجع.
     */
    private fun write(collection: String, id: String, fields: Map<String, Any?>): WriteReceipt {
        refuseWrite("كتابة $collection/$id")
        val key = "$collection/$id"
        val clean = fields.filterValues { it != null }
        pendingWrites.add(key)
        writeStates[key] = WriteState.QUEUED
        val queuedRevW = Outbox.revOf(collection, id)
        clinic.collection(collection).document(id)
            .set(clean, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                pendingWrites.remove(key)
                writeStates[key] = WriteState.ACKED
                if (queuedRevW >= 0) Outbox.removeIfUnchanged(collection, id, queuedRevW)
            }
            .addOnFailureListener { e ->
                pendingWrites.remove(key)
                writeStates[key] = WriteState.QUEUED
                Outbox.enqueue(collection, id, clean, uid)
                Outbox.schedule()
                lastError = "كتابة $collection/$id فشلت — اتحفظت في الطابور: ${e.message}"
            }
        return WriteReceipt(collection, id, WriteState.QUEUED)
    }

}

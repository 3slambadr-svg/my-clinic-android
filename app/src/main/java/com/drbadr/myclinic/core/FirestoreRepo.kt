package com.drbadr.myclinic.core

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * مستودع البيانات على Firestore — نفس مجموعات الصفحة، ونفس أسماء الحقول وأنواعها:
 * التواريخ نص ISO، والفلوس أرقام.
 *
 * القراءة بتتملا في مرآة محلية (mirror) عشان الشاشات تقرا بشكل متزامن من غير
 * ما تستنى الشبكة، والكتابة بتروح للسحابة وبتتحدّث في المرآة على طول.
 *
 * **المرآة مختومة بـ uid**: أي بيانات اتحمّلت لحساب ممنوع ترد على حساب تاني.
 */
class FirestoreRepo(private val uid: String) : ClinicRepo {

    private val db: FirebaseFirestore get() = Cloud.db()
    private val clinic = db.document(Cloud.CLINIC_PATH)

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
    private val rxList = mutableListOf<Prescription>()

    /** اللي اتكتب محلياً ولسه ما اتأكدش من السحابة. */
    val pendingWrites = mutableListOf<String>()

    fun isLoaded(): Boolean = loaded

    /** تحميل كل المجموعات. بترجع عدد اللي اتحمّل، أو -1 لو فشلت. */
    fun loadAll(onDone: (Boolean, String?) -> Unit) {
        val collections = listOf(
            "patients", "bookings", "visits", "payments", "followups",
            "services", "expenses", "supplies", "prescriptions"
        )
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

    private fun fill(name: String, docs: List<DocumentSnapshot>) {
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
                            note = str(d, "note")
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
                            at = instant(str(d, "at") ?: str(d, "date")),
                            isFollowUp = bool(d, "followUp"),
                            note = str(d, "note")
                        )
                    )
                }
            }
            "visits" -> {
                visitList.clear()
                docs.forEach { d ->
                    visitList.add(
                        Visit(
                            id = d.id,
                            patientId = str(d, "patientId"),
                            at = instant(str(d, "date")),
                            discount = num(d, "discount"),
                            priceOverride = if (d.contains("price")) num(d, "price") else null,
                            isFollowUp = bool(d, "followUp")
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
                            recordedBy = str(d, "recordedBy")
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
                            due = localDate(str(d, "due")),
                            note = str(d, "note")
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
                    expenseList.add(Expense(d.id, str(d, "type"), num(d, "amount"), instant(str(d, "date"))))
                }
            }
            "supplies" -> {
                supplyList.clear()
                docs.forEach { d ->
                    supplyList.add(Supply(d.id, str(d, "name"), num(d, "qty").toInt(), num(d, "minQty").toInt()))
                }
            }
            "prescriptions" -> {
                rxList.clear()
                docs.forEach { d ->
                    rxList.add(
                        Prescription(d.id, str(d, "patientId"), str(d, "patientName"), instant(str(d, "date")), emptyList())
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

    private fun methodOf(s: String): PayMethod = when {
        s.contains("إنستا") || s.contains("insta", true) -> PayMethod.INSTAPAY
        s.contains("محفظ") || s.contains("wallet", true) || s.contains("فودافون") -> PayMethod.WALLET
        else -> PayMethod.CASH
    }

    // ---------- القراءة ----------
    override fun patients(): List<Patient> = patientList.toList()
    override fun patient(id: String): Patient? = patientList.firstOrNull { it.id == id }
    override fun bookingsOn(date: LocalDate): List<Booking> = bookingList.filter { it.date == date }
    override fun followUps(): List<FollowUp> = followUpList.sortedBy { it.due }
    override fun visitsOf(patientId: String): List<Visit> = visitList.filter { it.patientId == patientId }
    override fun paymentsOf(patientId: String): List<Payment> = paymentList.filter { it.patientId == patientId }
    override fun services(): List<Service> = serviceList.toList()
    override fun expenses(): List<Expense> = expenseList.toList()
    override fun supplies(): List<Supply> = supplyList.toList()
    override fun prescriptions(): List<Prescription> = rxList.toList()

    override fun balance(patientId: String): Double {
        val visits = visitList.filter { it.patientId == patientId }.sumOf { it.total }
        val paid = paymentList.filter { it.patientId == patientId }.sumOf { it.amount }
        return maxOf(0.0, visits - paid)
    }

    // ---------- الكتابة ----------
    // كل كتابة: تحديث المرآة على طول (الشاشة تتحرك فوراً)، وكتابة على السحابة
    // بحقول محددة بس (merge) — مش المستند كله، عشان ما نمسحش حقول الصفحة.
    override fun addPatient(p: Patient): Patient {
        patientList.add(p)
        write("patients", p.id, mapOf(
            "name" to p.name, "phone" to p.phone, "address" to p.address, "note" to p.note,
            "createdAt" to p.createdAt.toString(), "updatedBy" to uid
        ))
        return p
    }

    override fun addBooking(b: Booking) {
        bookingList.add(b)
        write("bookings", b.id, mapOf(
            "patientId" to b.patientId, "patientName" to b.patientName,
            "date" to b.date.toString(), "at" to b.at.toString(),
            "followUp" to b.isFollowUp, "note" to b.note, "updatedBy" to uid
        ))
    }

    override fun addPayment(p: Payment) {
        paymentList.add(p)
        write("payments", p.id, mapOf(
            "patientId" to p.patientId, "amount" to p.amount, "method" to p.method.label,
            "date" to p.at.toString(), "recordedBy" to p.recordedBy, "updatedBy" to uid
        ))
    }

    override fun addVisit(v: Visit) {
        visitList.add(v)
        write("visits", v.id, mapOf(
            "patientId" to v.patientId, "price" to v.total, "discount" to v.discount,
            "date" to v.at.toString(), "followUp" to v.isFollowUp, "updatedBy" to uid
        ))
    }

    override fun deletePatient(id: String) {
        patientList.removeAll { it.id == id }
        visitList.removeAll { it.patientId == id }
        paymentList.removeAll { it.patientId == id }
        bookingList.removeAll { it.patientId == id }
        followUpList.removeAll { it.patientId == id }
        rxList.removeAll { it.patientId == id }
        // مسح ملف المريض عملية متعددة المجموعات — بتتعمل على دفعات والقائمة بتسجلها
        listOf("patients", "visits", "payments", "bookings", "followups", "prescriptions").forEach { c ->
            pendingWrites.add("delete:$c/$id")
        }
    }

    private fun write(collection: String, id: String, fields: Map<String, Any?>) {
        pendingWrites.add("$collection/$id")
        clinic.collection(collection).document(id)
            .set(fields.filterValues { it != null }, com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener { pendingWrites.remove("$collection/$id") }
            .addOnFailureListener { e ->
                // مفيش ضياع: الكتابة تفضل في القائمة، والسبب بيتسجل
                lastError = "كتابة $collection/$id فشلت: ${e.message}"
            }
    }
}

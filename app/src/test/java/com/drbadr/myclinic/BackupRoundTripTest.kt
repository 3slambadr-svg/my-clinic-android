package com.drbadr.myclinic

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import com.drbadr.myclinic.core.BackupPayload
import com.drbadr.myclinic.core.BackupRestore
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.Drug
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.RxLine
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Store
import com.drbadr.myclinic.core.StorePay
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * النسخة الاحتياطية: اللي بيتكتب لازم يبقى اللي العيادة كلها، واللي بيتقرا لازم
 * يحافظ على اليوم اللي في الملف.
 *
 * السبب: الصفحة بتسترجع بـ`planRestore` (backup.js:66) — بتحط كل سجل في النسخة
 * **وبتمسح** كل مستند مش موجود فيها. فنسخة ناقصة مجموعة واحدة مش «نسخة أقل»،
 * دي مسح لبيانات العيادة. والفحص هنا بيعدّ التلتاشر مجموعة اللي في
 * `BACKUP_COLLS` عند الصفحة، مش اللي التطبيق بيعرف يرجّعهم بس.
 */
// org.json في الـJVM بيرمي «not mocked» إلا لو Robolectric ركّب نسخته.
// الفحص ده بيقرا ويكتب خريطة المستندات نفسها اللي الصفحة بتقراها، فمحتاج
// JSONObject حقيقي — من غير الـrunner الفحوصات دي بتفشل على أداة مش على كود.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BackupRoundTripTest {

    /** مستودع في الذاكرة: بيحفظ اللي اتحفظ زي ما هو، وبيعدّ الكتابات. */
    private class MemRepo : ClinicRepo {
        val patients = mutableListOf<Patient>()
        val visits = mutableListOf<Visit>()
        val payments = mutableListOf<Payment>()
        val discounts = mutableListOf<Discount>()
        val followUps = mutableListOf<FollowUp>()
        val services = mutableListOf<Service>()
        val drugs = mutableListOf<Drug>()
        val expenses = mutableListOf<Expense>()
        val stores = mutableListOf<Store>()
        val storePays = mutableListOf<StorePay>()
        val supplies = mutableListOf<Supply>()
        val bookings = mutableListOf<Booking>()
        val prescriptions = mutableListOf<Prescription>()

        override val canBrowsePatients: Boolean get() = true

        override fun patients(): List<Patient> = patients.toList()
        override fun patient(id: String): Patient? = patients.firstOrNull { it.id == id }
        override fun bookingsOn(date: LocalDate): List<Booking> = bookings.filter { it.date == date }
        override fun bookings(): List<Booking> = bookings.toList()
        override fun followUps(): List<FollowUp> = followUps.toList()
        override fun visitsOf(patientId: String): List<Visit> = visits.filter { it.patientId == patientId }
        override fun paymentsOf(patientId: String): List<Payment> = payments.filter { it.patientId == patientId }
        override fun payments(): List<Payment> = payments.toList()
        override fun services(): List<Service> = services.toList()
        override fun drugs(): List<Drug> = drugs.toList()
        override fun expenses(): List<Expense> = expenses.toList()
        override fun supplies(): List<Supply> = supplies.toList()
        override fun prescriptions(): List<Prescription> = prescriptions.toList()
        override fun stores(): List<Store> = stores.toList()
        override fun allStorePays(): List<StorePay> = storePays.toList()
        override fun discountsOf(patientId: String): List<Discount> =
            discounts.filter { it.patientId == patientId }.sortedWith(compareBy({ it.date }, { it.createdAt }))

        override fun balance(patientId: String): Double =
            visits.filter { it.patientId == patientId }.sumOf { it.total } -
                payments.filter { it.patientId == patientId }.sumOf { it.amount } -
                discounts.filter { it.patientId == patientId }.sumOf { it.amount }

        override fun addPatient(p: Patient): Patient { patients.add(p); return p }
        override fun addBooking(b: Booking) { bookings.add(b) }
        override fun addVisit(v: Visit) { visits.add(v) }
        override fun addPayment(p: Payment): WriteReceipt {
            payments.removeAll { it.id == p.id }
            payments.add(p)
            return WriteReceipt("payments", p.id, WriteState.ACKED)
        }
        override fun addDrug(d: Drug) = WriteReceipt("drugs", d.id, WriteState.ACKED).also { drugs.add(d) }
        override fun addService(sv: Service) = WriteReceipt("services", sv.id, WriteState.ACKED).also { services.add(sv) }
        override fun addExpense(e: Expense) = WriteReceipt("expenses", e.id, WriteState.ACKED).also { expenses.add(e) }
        override fun addDiscount(d: Discount) = WriteReceipt("discounts", d.id, WriteState.ACKED).also { discounts.add(d) }
        override fun addFollowUp(f: FollowUp) = WriteReceipt("followups", f.id, WriteState.ACKED).also { followUps.add(f) }
        override fun addStore(s: Store) = WriteReceipt("stores", s.id, WriteState.ACKED).also { stores.add(s) }
        override fun addStorePay(storeId: String, amount: Double, date: String, note: String, attemptId: String): WriteReceipt {
            val id = attemptId.ifBlank { "sp" + storePays.size }
            storePays.add(StorePay(id, storeId, amount, atNoon(date), note, "ex-" + id))
            return WriteReceipt("storePays", id, WriteState.ACKED)
        }
        override fun saveSupply(s: Supply) = WriteReceipt("supplies", s.id, WriteState.ACKED).also { supplies.add(s) }
        override fun addPrescription(p: Prescription, notes: String) =
            WriteReceipt("prescriptions", p.id, WriteState.ACKED).also { prescriptions.add(p) }
        override fun deletePatient(id: String) { patients.removeAll { it.id == id } }
    }

    companion object {
        /**
         * الظهر بتوقيت **القاهرة**، مش بتوقيت الماكينة.
         *
         * الكاتب بيحوّل الساعة للقاهرة عمدًا (`Drive.clockOf` — الصفحة بتقرا ساعة
         * العيادة)، فالفحص اللي بيبني الظهر بتوقيت الرَنَر كان بيقيس توقيت الـCI
         * مش سلوك التطبيق: على رَنَر UTC الظهر بيطلع ١٤:٠٠، والتوقّع «12:00» بيسقط
         * على أداة مش على كود (رن `52520848906`).
         */
        private fun atNoon(day: String): Instant =
            LocalDate.parse(day.take(10)).atTime(12, 0)
                .atZone(ZoneId.of("Africa/Cairo")).toInstant()

        private fun fullRepo(): MemRepo {
            val r = MemRepo()
            r.patients.add(Patient("p1", "أحمد", "0100", "دمنهور", "ملاحظة المريض", atNoon("2026-11-01")))
            r.services.add(Service("s1", "حشو", 500.0, true, 1.0))
            r.drugs.add(Drug("d1", "Augmentin 1g", "قرص كل ١٢ ساعة", 90.0, true))
            r.visits.add(
                Visit(
                    "v1", "p1", atNoon("2026-12-20"),
                    listOf(VisitLine("s1", "حشو", 500.0, 1)), 50.0, null, false, "bk1"
                )
            )
            r.payments.add(Payment("pay1", "p1", 400.0, PayMethod.CASH, atNoon("2026-12-20"), "د. محمود", "مع الزيارة", "v1"))
            r.discounts.add(Discount("dsc1", "p1", 50.0, "2026-12-20", "خصم", "2026-12-20T10:00:00Z"))
            r.followUps.add(FollowUp("f1", "p1", "أحمد", LocalDate.of(2027, 1, 20), "متابعة حشو", everyDays = 30))
            r.expenses.add(Expense("ex1", "كهربا", 300.0, atNoon("2026-12-21"), "فاتورة"))
            r.stores.add(Store("st1", "ديب دنت", "0100000", 250.0))
            r.storePays.add(StorePay("sp1", "st1", 200.0, atNoon("2026-12-22"), "دفعة", "ex-sp1"))
            r.supplies.add(Supply("su1", "قفازات", 2, 5, "st1", "need", "", "مقاس M"))
            r.bookings.add(
                Booking(
                    "bk1", "p1", "أحمد", LocalDate.of(2026, 12, 20),
                    atNoon("2026-12-20"), isFollowUp = false, note = "حجز",
                    serviceName = "حشو", serviceId = "s1", price = 500.0, status = "done"
                )
            )
            r.prescriptions.add(
                Prescription("rx1", "p1", "أحمد", atNoon("2026-12-20"), listOf(RxLine("Augmentin 1g", "قرص")), "بعد الأكل")
            )
            return r
        }
    }

    // ------------------------------------------------------------------ 1

    @Test
    fun an_app_backup_carries_every_collection_the_page_restores() {
        val json = JSONObject(BackupPayload.build(fullRepo(), "2026-12-29T13:00:00+02:00"))
        // نفس `BACKUP_COLLS` عند الصفحة (backup.js:12) — تلتاشر مجموعة، مفيش واحدة ناقصة.
        val expected = listOf(
            "services", "drugs", "patients", "bookings", "visits", "payments", "expenses",
            "prescriptions", "followups", "discounts", "stores", "supplies", "storePays"
        )
        expected.forEach { key ->
            assertTrue("النسخة مافيهاش «$key» — استرجاعها من الصفحة بيمسح المجموعة دي", json.has(key))
            assertEquals("«$key» لازم تيجي مصفوفة", 1, json.getJSONArray(key).length())
        }
    }

    @Test
    fun the_app_writes_the_pages_field_names_not_its_own() {
        val json = JSONObject(BackupPayload.build(fullRepo(), "2026-12-29T13:00:00+02:00"))
        // كل سطر هنا اسم حقل الصفحة بالحرف؛ اللي مكتوب باسم التطبيق لوحده بيوصل للصفحة فاضي.
        val patient = json.getJSONArray("patients").getJSONObject(0)
        assertTrue("ملاحظة المريض بتتكتب `notes` زي الصفحة", patient.has("notes"))
        val pay = json.getJSONArray("payments").getJSONObject(0)
        assertTrue("مين سجّل الدفعة بيتكتب `by` زي الصفحة", pay.has("by"))
        assertEquals("د. محمود", pay.getString("by"))
        val visit = json.getJSONArray("visits").getJSONObject(0)
        assertTrue("بنود الزيارة بتتكتب `items` زي الصفحة", visit.has("items"))
        assertEquals(450.0, visit.getDouble("price"), 0.001)
        val fu = json.getJSONArray("followups").getJSONObject(0)
        assertTrue("ميعاد المتابعة بيتكتب `date` زي الصفحة", fu.has("date"))
        val booking = json.getJSONArray("bookings").getJSONObject(0)
        assertEquals("2026-12-20", booking.getString("date"))
        assertEquals("12:00", booking.getString("time"))
        val exp = json.getJSONArray("expenses").getJSONObject(0)
        assertTrue("تصنيف المصروف بيتكتب `category` زي الصفحة", exp.has("category"))
    }

    // ------------------------------------------------------------------ 2

    @Test
    fun restoring_an_app_backup_on_an_empty_phone_brings_the_whole_clinic_back() {
        val json = BackupPayload.build(fullRepo(), "2026-12-29T13:00:00+02:00")
        val fresh = MemRepo()
        val report = BackupRestore.apply(fresh, json)
        assertEquals("مفيش سبب رفض", null, report.error)
        assertTrue("مفيش مجموعة اتبلعت كـ«مش قادر أسترجع»: ${report.notRestorable}", report.notRestorable.isEmpty())
        assertEquals(1, fresh.patients.size)
        assertEquals(1, fresh.visits.size)
        assertEquals(1, fresh.payments.size)
        assertEquals(1, fresh.discounts.size)
        assertEquals(1, fresh.followUps.size)
        assertEquals(1, fresh.services.size)
        assertEquals(1, fresh.drugs.size)
        assertEquals(1, fresh.expenses.size)
        assertEquals(1, fresh.stores.size)
        assertEquals(1, fresh.storePays.size)
        assertEquals("المستلزمات كانت آخر مجموعة مابترجعش", 1, fresh.supplies.size)
        assertEquals(1, fresh.bookings.size)
        assertEquals(1, fresh.prescriptions.size)
        assertEquals("دفعة الاستور بترجع بمصروفها المربوط", "ex-sp1", fresh.storePays[0].expenseId)
        assertEquals("الزيارة بترجع ببنودها", "حشو", fresh.visits[0].services[0].name)
    }

    // ------------------------------------------------------------------ 3

    @Test
    fun a_page_backup_keeps_the_day_it_was_recorded_not_the_day_of_the_restore() {
        // نسخة الصفحة: `date` يوم من غير وقت. قبل التصليح `Instant.parse` كانت بترمي
        // على الشكل ده، فالاسترجاع كان بيكتب كل دفعة وزيارة بتاريخ النهاردة — وكل
        // أرقام الشهر تتحرك من غير ما حد يلمس حاجة.
        val page = """
            {
              "patients":[{"id":"p1","name":"أحمد","phone":"0100","address":"دمنهور","notes":""}],
              "payments":[{"id":"pay1","patientId":"p1","amount":400,"method":"كاش","date":"2026-12-20","by":"د. محمود"}],
              "visits":[{"id":"v1","patientId":"p1","date":"2026-12-20","items":[{"serviceId":"s1","name":"حشو","price":500,"qty":1}],"discount":50,"price":450}],
              "expenses":[{"id":"ex1","category":"كهربا","amount":300,"date":"2026-12-21"}],
              "prescriptions":[{"id":"rx1","patientId":"p1","patientName":"أحمد","date":"2026-12-20","items":[{"name":"Augmentin 1g","dose":"قرص"}],"notes":""}]
            }
        """.trimIndent()
        val repo = MemRepo()
        repo.patients.add(Patient("p1", "أحمد"))
        val report = BackupRestore.apply(repo, page)
        assertEquals(null, report.error)
        val day = ZoneId.systemDefault().let { zone ->
            LocalDate.of(2026, 12, 20).atStartOfDay(zone).toInstant()
        }
        assertEquals("الدفعة على يومها", day, repo.payments[0].at)
        assertEquals("الزيارة على يومها", day, repo.visits[0].at)
        assertEquals("الروشتة على يومها", day, repo.prescriptions[0].at)
        assertEquals("المصروف على يومه", day.plusSeconds(86400), repo.expenses[0].at)
        assertNotNull("الزيارة بترجع بسعرها الصافي", repo.visits[0].priceOverride ?: repo.visits[0].total)
    }

    @Test
    fun a_backup_with_a_collection_that_is_not_a_record_is_refused_before_anything_is_written() {
        val broken = """{"patients":[{"id":"p1","name":"أحمد"}],"expenses":["مش سجل"]}"""
        val repo = MemRepo()
        val report = BackupRestore.apply(repo, broken)
        assertNotNull("الملف البايظ بيترفض برسالة", report.error)
        assertTrue("ومفيش مريض اتكتب قبل الرفض", repo.patients.isEmpty())
        assertFalse("الرسالة بتقول السبب", report.error!!.isBlank())
    }
}

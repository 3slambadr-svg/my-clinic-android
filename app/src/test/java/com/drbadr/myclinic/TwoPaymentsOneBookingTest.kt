package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.newId
import com.drbadr.myclinic.core.visitIdOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * دفعتين على نفس الحجز = سطرين، والمدفوع مجموعهما.
 *
 * الدكتور ٣٠/١٢: الصفحة من 1.0.33 بتعمل كده (200+300 على زيارة 500 → مدفوع 500
 * وسطرين)، والتطبيق المفروض يطابقها. القاعدة اللي بتحميها: **كل دفعة سجل لوحدها
 * بمعرّفها**، ومفيش دفعة تتبلع.
 *
 * اللي بيتقاس هنا على [DemoRepo] (اللي بيمرّر نفس قواعد المستودع الحقيقي):
 *  - معرّفين دفعتين متولّدين بنفس الطريقة (`newId("pay")`) مابيتساووش أبدًا —
 *    المعرّف الثابت `"pay" + booking.id` كان بيخلي التانية تمسح الأولى،
 *  - الدفعتين بيتسجلوا كسطرين، والمدفوع = مجموعهما، والرصيد بيصفّر،
 *  - إعادة إرسال نفس المعرّف (شبكة بتعيد) مابتضيفش سطر تالت.
 */
class TwoPaymentsOneBookingTest {

    private val at: Instant = Instant.parse("2026-12-30T10:00:00Z")
    // معرّفات مش من عالم العرض: `DemoRepo` بيبدأ بمرضى وزيارات جاهزة، فرقم زي "p1"
    // كان بيخلط بيانات العرض بحساب التست (والرصيد ماكانش بيصفّر).
    private val pid = "tp-patient"
    private val bookingId = "tp-book1"
    private val visitId = visitIdOf(bookingId)

    private fun repo(): DemoRepo {
        val repo = DemoRepo(canBrowsePatients = true)
        repo.addPatient(Patient(id = pid, name = "منى"))
        repo.addVisit(
            Visit(
                id = visitId,
                patientId = pid,
                at = at,
                services = listOf(VisitLine(serviceId = "s1", name = "كشف", price = 500.0)),
                bookingId = bookingId
            )
        )
        return repo
    }

    private fun payment(id: String, amount: Double, by: String) = Payment(
        id = id,
        patientId = pid,
        amount = amount,
        method = PayMethod.CASH,
        at = at,
        recordedBy = by,
        note = "حساب الحجز",
        visitId = visitId
    )

    @Test
    fun the_second_payment_lands_on_the_same_visit_as_the_checkout() {
        // المسارين (خلاص الحجز، و«دفعة على الحساب» من نفس الحجز) لازم يحسبوا نفس المعرّف،
        // وإلا الدفعة التانية بتتعلّق بزيارة مش موجودة ومابتظهرش في حساب الحجز.
        assertEquals("v" + bookingId, visitIdOf(bookingId))
        val repo = repo()
        repo.addPayment(payment(newId("pay"), 200.0, "سارة"))            // من الخلاص
        repo.addPayment(payment(newId("pay"), 300.0, "د. محمود"))         // من «دفعة على الحساب»
        val onTheVisit = repo.paymentsOf(pid).filter { it.visitId == visitIdOf(bookingId) }
        assertEquals("الاتنين على نفس الزيارة", 2, onTheVisit.size)
        assertEquals(500.0, onTheVisit.sumOf { it.amount }, 0.001)
    }

    @Test
    fun two_payment_ids_are_never_the_same() {
        val ids = (1..2000).map { newId("pay") }
        assertEquals("معرّفات مكررة: كل دفعة لازم معرّف لوحده", ids.size, ids.toSet().size)
        assertNotEquals(newId("pay"), newId("pay"))
    }

    @Test
    fun two_payments_on_one_booking_are_two_lines_that_add_up() {
        val repo = repo()
        // مصدرين مختلفين: ٢٠٠ من جهاز، و٣٠٠ من جهاز تاني.
        repo.addPayment(payment(newId("pay"), 200.0, "سارة"))
        repo.addPayment(payment(newId("pay"), 300.0, "د. محمود"))

        val lines = repo.paymentsOf(pid).filter { it.visitId == visitId }
        assertEquals("السطور لازم تكون اتنين", 2, lines.size)
        assertEquals("المدفوع = مجموع الدفعتين", 500.0, lines.sumOf { it.amount }, 0.001)
        assertEquals("الرصيد بيصفّر لما المدفوع يساوي الزيارة", 0.0, repo.balance(pid), 0.001)
        assertTrue("الملغاة مش بتتحسب — مفيش دفعة ملغاة هنا", lines.none { it.voidedAt != null })
    }

    @Test
    fun resending_the_same_payment_id_does_not_add_a_third_line() {
        val repo = repo()
        val id = newId("pay")
        repo.addPayment(payment(id, 200.0, "سارة"))
        repo.addPayment(payment(id, 200.0, "سارة"))   // الشبكة أعادت نفس الطلب
        repo.addPayment(payment(newId("pay"), 300.0, "د. محمود"))

        val lines = repo.paymentsOf(pid).filter { it.visitId == visitId }
        assertEquals("إعادة نفس المعرّف مش سطر جديد", 2, lines.size)
        assertEquals(500.0, lines.sumOf { it.amount }, 0.001)
    }
}

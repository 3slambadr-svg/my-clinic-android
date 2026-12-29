package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.applyRollover
import com.drbadr.myclinic.core.rolloverDue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * التحويل التلقائي بيكتب **حقول التحويل بس**، واللي الكتابة عليه اترفضت مايتحسبش.
 *
 * [RolloverTest] بيحكم على `rolloverDue` لوحده (إيه اللي بيتحوّل). الملف ده بيحكم على
 * الكتابة: `applyRollover` بيمشي على `rollBooking` — الحقول الخمسة اللي الصفحة بتكتبها
 * (`app.js:1856-1866`) — مش على الكتابة الكاملة اللي بترجّع حجز متمسوح وبتمسح `createdAt`
 * وبتلغي حالة «وصل». وسجل اترفض (مستند مش موجود في السحابة) مايدخلش عدد الإشعار، عشان
 * الرسالة تقول عدد اللي اتحوّل مش عدد اللي حاولنا.
 *
 * والمتابعات مالهاش ترحيل أصلًا (قراره 28/12)، فـ`applyRollover` مابيكتبش عليها ولا حرف.
 */
class RolloverPatchTest {

    private val today = LocalDate.of(2026, 12, 27)
    private val yesterday = today.minusDays(1)
    private val at = today.atStartOfDay().toInstant(ZoneOffset.UTC)

    private fun booking(id: String, date: LocalDate, status: String = BookingStatus.BOOKED) = Booking(
        id = id, patientId = "p1", patientName = "منى", date = date,
        at = date.atTime(10, 0).toInstant(ZoneOffset.UTC), status = status, price = 300.0
    )

    private fun followUp(id: String, due: LocalDate) =
        FollowUp(id = id, patientId = "p1", patientName = "منى", due = due, everyDays = 7, missedCount = 2)

    /**
     * مستودع فاضي إلا من مسار التحويل: بيرفض المعرّفات اللي في [refused] (زي مستند اتمسح
     * من الصفحة) وبيسجّل اللي عدّى.
     */
    private fun fakeRepo(
        refused: Set<String> = emptySet(),
        applied: MutableList<String> = mutableListOf(),
        /** دفعات مسجّلة على الحجز — الكتابة الكاملة بتمسحها، والـpatch بيسيبها. */
        payments: MutableMap<String, Double> = mutableMapOf(),
    ) =
        object : ClinicRepo {
            override fun patients(): List<Patient> = emptyList()
            override fun patient(id: String): Patient? = null
            override fun bookingsOn(date: LocalDate): List<Booking> = emptyList()
            override fun followUps(): List<FollowUp> = emptyList()
            override fun visitsOf(patientId: String): List<Visit> = emptyList()
            override fun paymentsOf(patientId: String): List<Payment> = emptyList()
            override fun services(): List<Service> = emptyList()
            override fun expenses(): List<Expense> = emptyList()
            override fun supplies(): List<Supply> = emptyList()
            override fun prescriptions(): List<Prescription> = emptyList()
            override fun balance(patientId: String): Double = 0.0
            override fun addPatient(p: Patient): Patient = p
            override fun addBooking(b: Booking) {
                applied += "FULL:" + b.id
                // ده اللي بيحصل في السحابة: المستند كله بيتكتب، فأي دفعة مسجّلة عليه بتتمسح.
                payments.remove(b.id)
            }
            override fun addPayment(p: Payment): WriteReceipt = WriteReceipt("payments", p.id, WriteState.FAILED)
            override fun addVisit(v: Visit) {}
            override fun deletePatient(id: String) {}
            override fun rollBooking(b: Booking): WriteReceipt {
                if (b.id in refused) return WriteReceipt("bookings", b.id, WriteState.FAILED)
                applied += b.id
                return WriteReceipt("bookings", b.id, WriteState.QUEUED)
            }
            override fun rollFollowUp(f: FollowUp): WriteReceipt {
                if (f.id in refused) return WriteReceipt("followups", f.id, WriteState.FAILED)
                applied += f.id
                return WriteReceipt("followups", f.id, WriteState.QUEUED)
            }
        }

    @Test
    fun theMoveCarriesThePageFieldsAndNothingElse() {
        val stale = booking("b1", yesterday)
        val roll = rolloverDue(listOf(stale), emptyList(), today, at)
        val moved = roll.bookings.single()

        assertEquals("التاريخ بقى النهاردة", today, moved.date)
        assertEquals("التاريخ الأصلي بيتحفظ مرة واحدة", yesterday, moved.origDate)
        assertEquals("واللي كان قبل النقل", yesterday, moved.rollFrom)
        assertEquals("والعدد زاد واحد", 1, moved.rollCount)
        assertEquals("ووقت النقل اتسجل", at, moved.rolledAt)
        assertEquals("الحالة مابتتلمسش — التحويل تاريخ بس", BookingStatus.BOOKED, moved.status)
        assertEquals("والسعر مابتتلمسش", 300.0, moved.price, 0.0)
    }

    @Test
    fun applyRolloverWritesThroughThePatchNotAFullWrite() {
        val applied = mutableListOf<String>()
        val repo = fakeRepo(applied = applied)
        val roll = rolloverDue(listOf(booking("b1", yesterday)), listOf(followUp("f1", yesterday)), today, at)
        val moved = applyRollover(repo, roll)

        // `count` = حجوزات + متابعات، والاتنين بقوا بيتحولوا.
        assertEquals("الحجز والمتابعة اتحوّلوا", 2, moved.count)
        assertEquals("حجز واحد", 1, moved.bookings.size)
        // ٢٩/١٢: المتابعة بقت بتنقل مع الحجز عبر `rollFollowUp` — نفس مسار الكتابة
        // اللي الصفحة بتستخدمه. الفحص القديم كان بيثبّت القاعدة اللي اتلغت (المتابعة
        // مالهاش ترحيل)، فاتغيّر هو كمان مع القاعدة، مش عشان يبقى أخضر.
        assertEquals("والمتابعة اتنقلت معاه", 1, moved.followUps.size)
        assertEquals("الاتنين عدّوا من مسار الكتابة المحدود، مفيش كتابة كاملة", listOf("b1", "f1"), applied)
        assertTrue("مفيش FULL في السجل", applied.none { it.startsWith("FULL:") })
    }

    @Test
    fun aRecordTheCloudRefusedIsNotCountedInTheNotice() {
        val repo = fakeRepo(refused = setOf("b-gone"))
        val roll = rolloverDue(
            listOf(booking("b-ok", yesterday), booking("b-gone", yesterday)),
            emptyList(), today, at
        )
        val moved = applyRollover(repo, roll)

        assertEquals("واحد بس اللي اتحوّل فعلاً", 1, moved.count)
        assertEquals("والتاني (متمسوح من الصفحة) مش في الإشعار", "b-ok", moved.bookings.single().id)
    }

    @Test
    fun aPaymentRecordedOnTheBookingSurvivesTheRollover() {
        // الحجز ده عليه دفعة ٥٠٠ مسجّلة. الـrollover بيلف كل يوم لوحده.
        // الكتابة الكاملة (addBooking) بتبعت المستند كله فبتمسح الدفعة؛ الـpatch بيكتب
        // الحقول الخمسة بس. الاختبار ده أحمر على النسخة اللي بتكتب كامل — وهو السبب
        // اللي خلّى الكتابة تتحوّل لـpatch من الأصل.
        val payments = mutableMapOf("b1" to 500.0)
        val repo = fakeRepo(payments = payments)
        val roll = rolloverDue(listOf(booking("b1", yesterday)), emptyList(), today, at)

        applyRollover(repo, roll)

        assertEquals(
            "الدفعة اللي على الحجز اتمسحت في التحويل — كتابة كاملة على مستند عليه فلوس",
            500.0, payments["b1"] ?: 0.0, 0.0
        )
    }

    @Test
    fun aSecondPassFindsNothingLeftToMove() {
        val first = rolloverDue(listOf(booking("b1", yesterday)), emptyList(), today, at)
        val second = rolloverDue(first.bookings, emptyList(), today, at)
        assertTrue("التحويل مش بيتكرر في نفس اليوم", second.isEmpty)
    }
}

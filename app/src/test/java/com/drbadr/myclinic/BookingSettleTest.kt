package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.checkoutWrite
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/**
 * «خلص» بيكتب سعر الحجز النهائي — نفس اللي الصفحة بتعمله (`app.js:7655`:
 * `patchRec('bookings', b.id, { ..., price: price })`).
 *
 * ليه ده مهم (٢/١): حجز المتابعة بيتعمل بسعر **صفر** (`HomeActions.attendFollowUp`)،
 * والفلوس بتتسجل على الزيارة وقت الحساب. التطبيق كان مابيكتبش السعر على الحجز، فكارت
 * الحجز بيفضل يقول **٠ ج.م** لمريض اتحاسب ٩٠٠ — والصفحة بتقول ٩٠٠ لنفس الحجز.
 *
 * الكتابة بتلمس **الفلوس بس** (`price`، `discount`، `serviceGross`): الاسم والبنود
 * اللي الصفحة كتبتها مابتتلمسش — عشان كده `settleBookingMoney` مش `updateBooking`.
 */
class BookingSettleTest {

    private val today = LocalDate.of(2026, 12, 23)

    private fun booking(id: String, price: Double = 0.0) = Booking(
        id = id,
        patientId = "p1",
        patientName = "نهى لبيب بدر",
        date = today,
        at = today.atTime(17, 13).atZone(ZoneId.systemDefault()).toInstant(),
        isFollowUp = true,
        serviceName = "متابعة",
        price = price
    )

    /** (١) حجز متابعة سعره ٠ → اتحاسب ٩٠٠ → الحجز بياخد ٩٠٠ والاسم زي ما هو. */
    @Test
    fun aFollowUpBookingPricedZeroTakesTheFinalPriceAndKeepsItsName() {
        val repo = DemoRepo()
        repo.addBooking(booking("bk1"))
        val w = checkoutWrite(price = 900.0, discount = 0.0, serviceGross = 900.0)
        val receipt = repo.settleBookingMoney("bk1", w.net, w.visitDiscount, 900.0)
        assertEquals(WriteState.QUEUED, receipt.state)
        val after = repo.bookings().single { it.id == "bk1" }
        assertEquals("السعر النهائي على الحجز", 900.0, after.price, 0.001)
        assertEquals("الإجمالي قبل الخصم", 900.0, after.serviceGross, 0.001)
        assertEquals("اسم الخدمة مااتلمسش", "متابعة", after.serviceName)
    }

    /** (٤) حجز عليه خصم: الحجز بياخد نفس الصافي والخصم اللي الصفحة بتكتبهم. */
    @Test
    fun aDiscountedBookingTakesTheSameNetAndDiscountThePageWrites() {
        val repo = DemoRepo()
        repo.addBooking(booking("bk2", price = 500.0))
        val w = checkoutWrite(price = 400.0, discount = 100.0, serviceGross = 500.0)
        repo.settleBookingMoney("bk2", w.net, w.visitDiscount, 500.0)
        val after = repo.bookings().single { it.id == "bk2" }
        assertEquals("الصافي بعد الخصم زي الصفحة", 400.0, after.price, 0.001)
        assertEquals(100.0, after.discount, 0.001)
        assertEquals(500.0, after.serviceGross, 0.001)
    }

    /** (٣) حجز خدمة سعره ٥٠٠ ولسه ما اتحاسبش → السعر مايتغيّرش. */
    @Test
    fun aBookingThatWasNotSettledKeepsItsPrice() {
        val repo = DemoRepo()
        repo.addBooking(booking("bk3", price = 500.0))
        assertEquals(500.0, repo.bookings().single { it.id == "bk3" }.price, 0.001)
    }

    /** حجز مش موجود = فشل صريح، مش كتابة صامتة. */
    @Test
    fun settlingABookingThatIsGoneFails() {
        val repo = DemoRepo()
        val receipt = repo.settleBookingMoney("nope", 900.0, 0.0, 900.0)
        assertEquals(WriteState.FAILED, receipt.state)
    }
}

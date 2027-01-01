package com.drbadr.myclinic

import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.bookingRollFields
import com.drbadr.myclinic.core.followUpRollFields
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * الترحيل المتزامن: جهازين على نفس المستند مايقدّموش الحجز مرتين.
 *
 * القاعدة اللي الملف ده بيحكم عليها: القرار بيتاخد من **المستند اللي في السحابة**
 * ([bookingRollFields] و[followUpRollFields]) مش من مرآة الجهاز. الاختبار بيمثّل
 * جهازين بمرآتين مختلفتين فوق "سحابة" واحدة: الأول بيكتب، والتاني بيقرا اللي اتكتب
 * وبعدها بيقرر — وده بالظبط اللي بيحصل في فايرستور لما الـtransaction بيتعاد بعد تعارض.
 *
 * (الاختبار مش بينادي Firebase خالص: الدالتين خالصين، والحارس نفسه بيتقاس على الكود
 * الحقيقي في `offline-harness` — سيناريو R1/R2.)
 */
class RolloverConcurrencyTest {

    private val today = LocalDate.of(2026, 12, 29)
    private val at = Instant.parse("2026-12-29T08:00:00Z")
    private val zone: ZoneId = ZoneOffset.UTC

    /** المستند زي ما هو مخزّن في السحابة: نصوص وأرقام، مش كائنات الموديل. */
    private fun cloud(
        date: LocalDate?,
        origDate: LocalDate? = null,
        rollCount: Int = 0,
        status: String? = BookingStatus.BOOKED,
        rolledAt: Instant? = null
    ) = mapOf(
        "date" to date?.toString(),
        "origDate" to origDate?.toString(),
        "rollCount" to rollCount,
        "status" to status,
        "rolledAt" to rolledAt?.toString()
    )

    private fun decideBooking(doc: Map<String, Any?>, day: LocalDate) = bookingRollFields(
        storedDate = doc["date"]?.toString()?.takeIf { it.isNotBlank() }?.let(LocalDate::parse),
        storedOrigDate = doc["origDate"]?.toString()?.takeIf { it.isNotBlank() }?.let(LocalDate::parse),
        storedRollCount = (doc["rollCount"] as? Number)?.toInt() ?: 0,
        storedStatus = doc["status"]?.toString(),
        today = day,
        at = at
    )

    /** تطبيق كتابة على "السحابة" — نفس اللي الـtransaction بيعمله: الحقول المكتوبة بس. */
    private fun apply(doc: MutableMap<String, Any?>, write: Map<String, Any?>?) {
        write?.forEach { (k, v) -> doc[k] = v }
    }

    @Test
    fun `two devices with the same stale mirror move the booking once`() {
        // الحجز في السحابة ٢٨/١٢، والجهازين الاتنين عندهم نفس المرآة القديمة.
        val server = cloud(LocalDate.of(2026, 12, 28)).toMutableMap()

        // الجهاز الأول: مرآته ٢٨، والقرار من السحابة → يكتب ٢٩ مرة واحدة.
        val first = decideBooking(server, today)
        assertNotNull("الجهاز الأول لازم يكتب النقلة", first)
        assertEquals("2026-12-29", first!!["date"])
        assertEquals(1, first["rollCount"])
        apply(server, first)

        // الجهاز التاني: مرآته لسه ٢٨ (ماعندهوش النقلة)، بس القرار من السحابة اللي فيها ٢٩.
        val second = decideBooking(server, today)
        assertNull("الجهاز التاني مالوش حاجة يكتبها — النقلة حصلت", second)
        assertEquals("التاريخ مايتقدّمش يوم تاني", "2026-12-29", server["date"])
        assertEquals("العدّاد مايزيدش مرتين", 1, server["rollCount"])
    }

    @Test
    fun `two devices that both think today is tomorrow still move the booking once`() {
        // جهازين ساعاتهم متقدمة يوم (توقيت مختلف أو ساعة متظبطة غلط): الأول بيحرّك
        // الحجز لليوم اللي هما شايفينه، والتاني بيقرا السحابة فمايلاقيش حاجة يعملها.
        //
        // اللي الحارس **مش** بيمنعه: جهاز واحد بساعته الغلط يقدر يقدّم الحجز ليومه هو.
        // ده حد النقلة نفسها («اللي فات بيتحوّل للنهاردة») مش تكرار — والحارس شغلته
        // إن جهازين مايضاعفوش اليوم، وإن مفيش كتابة ترجّع ورا.
        val server = cloud(LocalDate.of(2026, 12, 28)).toMutableMap()
        val ahead = today.plusDays(1)
        val first = decideBooking(server, ahead)
        assertNotNull(first)
        assertEquals("2026-12-30", first!!["date"])
        apply(server, first)

        val second = decideBooking(server, ahead)
        assertNull("جهاز تاني بنفس اليوم مايزوّدش يوم كمان", second)
        assertEquals("2026-12-30", server["date"])
        assertEquals(1, server["rollCount"])
    }

    @Test
    fun `a device whose clock is a day behind never moves the booking backwards`() {
        // السحابة اتقدّمت خلاص (٢٩)، والجهاز اللي ساعته ٢٨ بيحاول يرحّل.
        val server = cloud(LocalDate.of(2026, 12, 29)).toMutableMap()
        val behind = decideBooking(server, today.minusDays(1))
        assertNull("عمر النقلة ما ترجّع حجز ورا", behind)
        assertEquals("2026-12-29", server["date"])
    }

    @Test
    fun `a booking already marked is not rolled`() {
        for (status in listOf(BookingStatus.ARRIVED, BookingStatus.DONE, BookingStatus.CANCELLED, "no_show")) {
            val server = cloud(LocalDate.of(2026, 12, 28), status = status).toMutableMap()
            assertNull("«$status» مالوش دعوة بالنقلة", decideBooking(server, today))
            assertEquals("2026-12-28", server["date"])
        }
    }

    @Test
    fun `an unreadable stored date is left alone`() {
        val server = cloud(date = null).toMutableMap()
        assertNull("تاريخ مش مقروء مايتخمّنش", decideBooking(server, today))
        assertNull(server["date"])
    }

    @Test
    fun `the first roll keeps the original date and every later roll keeps it too`() {
        val server = cloud(LocalDate.of(2026, 12, 27)).toMutableMap()
        apply(server, decideBooking(server, today))
        assertEquals("الأصل بيتحفظ أول مرة", "2026-12-27", server["origDate"])
        assertEquals("2026-12-27", server["rollFrom"])
        // يوم تاني: نفس الحجز لسه «محجوز» وفات.
        apply(server, decideBooking(server, today.plusDays(1)))
        assertEquals("الأصل مايتغيّرش في النقلة التانية", "2026-12-27", server["origDate"])
        assertEquals("2026-12-29", server["rollFrom"])
        assertEquals(2, server["rollCount"])
    }

    // ---------------------------------------------------------------- المتابعات

    private fun decideFollowUp(doc: Map<String, Any?>, day: LocalDate) = followUpRollFields(
        storedDue = doc["date"]?.toString()?.takeIf { it.isNotBlank() }?.let(LocalDate::parse),
        storedOrigDate = doc["origDate"]?.toString()?.takeIf { it.isNotBlank() }?.let(LocalDate::parse),
        storedRollCount = (doc["rollCount"] as? Number)?.toInt() ?: 0,
        storedRolledAt = doc["rolledAt"]?.toString()?.takeIf { it.isNotBlank() }?.let(Instant::parse),
        storedDone = doc["done"] == true,
        storedCancelled = doc["cancelled"] == true,
        today = day,
        at = at,
        zone = zone
    )

    private fun cloudFollowUp(due: LocalDate, rolledAt: Instant? = null, done: Boolean = false, cancelled: Boolean = false) =
        mutableMapOf<String, Any?>(
            "date" to due.toString(),
            "origDate" to null,
            "rollCount" to 0,
            "rolledAt" to rolledAt?.toString(),
            "done" to done,
            "cancelled" to cancelled
        )

    @Test
    fun `two devices move a follow-up one day, not two`() {
        val server = cloudFollowUp(LocalDate.of(2026, 12, 28))
        val first = decideFollowUp(server, today)
        assertNotNull(first)
        assertEquals("خطوة يوم واحد", "2026-12-29", first!!["date"])
        apply(server, first)

        // الجهاز التاني شايف ٢٨ في مرايته، بس القرار من السحابة: ٢٩ + rolledAt النهاردة.
        val second = decideFollowUp(server, today)
        assertNull("نقلة واحدة في اليوم", second)
        assertEquals("2026-12-29", server["date"])
        assertEquals(1, server["rollCount"])
    }

    @Test
    fun `a follow-up that missed a week steps one day per day`() {
        val server = cloudFollowUp(LocalDate.of(2026, 12, 20))
        apply(server, decideFollowUp(server, today))
        assertEquals("مش قفزة لليوم", "2026-12-21", server["date"])
        // نفس اليوم تاني: مفيش خطوة تانية.
        assertNull(decideFollowUp(server, today))
        // بكرة: خطوة واحدة كمان.
        apply(server, decideFollowUp(server, today.plusDays(1)))
        assertEquals("2026-12-22", server["date"])
    }

    @Test
    fun `a follow-up marked done or cancelled is not rolled`() {
        val done = cloudFollowUp(LocalDate.of(2026, 12, 28), done = true)
        val cancelled = cloudFollowUp(LocalDate.of(2026, 12, 28), cancelled = true)
        assertNull(decideFollowUp(done, today))
        assertNull(decideFollowUp(cancelled, today))
        assertEquals("2026-12-28", done["date"])
    }

    @Test
    fun `a follow-up already rolled today is left alone even by a device that never saw it`() {
        val server = cloudFollowUp(LocalDate.of(2026, 12, 28), rolledAt = at)
        assertNull("rolledAt النهاردة = اتنقلت خلاص", decideFollowUp(server, today))
    }
}

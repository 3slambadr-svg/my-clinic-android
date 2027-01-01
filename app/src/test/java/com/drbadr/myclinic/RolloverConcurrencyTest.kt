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

/**
 * «الترحيل بيقدّم يومين» — الحارس اللي بيمنعه (المراجعة الأمنية ١/١، البند ج).
 *
 * الشكل اللي كان بيحصل: كل جهاز بيرحّل لوحده بعلامة **محلية**، والكتابة كانت `update`
 * بتاريخ محسوب على **مرآة الجهاز**. جهازين على نفس الحجز/المتابعة = كتابتين على نفس
 * المستند، وواحد منهم بيكتب تاريخ من مرآة قديمة (فيرجع ورا) أو خطوة زيادة.
 *
 * دلوقتي القرار بيتاخد من **المستند اللي في السحابة** جوه transaction، والدالتين اللي
 * تحت هما القرار ده بالظبط: مدخلاتهم الحقول المخزّنة، ومخرجهم الحقول اللي تتكتب أو
 * `null` (يعني مفيش كتابة). الاختبارات دي بتشغّل **نفس الدالة** اللي الـtransaction
 * بيناديها — مش نسخة منها.
 */
class RolloverConcurrencyTest {

    private val zone: ZoneId = ZoneId.of("Africa/Cairo")

    /** ١/١/٢٠٢٧ الساعة ١٢:٠٥ بالليل بتوقيت القاهرة. */
    private val at: Instant = Instant.parse("2026-12-31T22:05:00Z")
    private val today: LocalDate = LocalDate.of(2027, 1, 1)

    // ---------------------------------------------------------------- الحجز

    @Test
    fun `two devices advance the same booking exactly once`() {
        // الجهاز الأول: السحابة لسه على إمبارح.
        val first = bookingRollFields(
            storedDate = LocalDate.of(2026, 12, 31),
            storedOrigDate = null,
            storedRollCount = 0,
            storedStatus = BookingStatus.BOOKED,
            today = today,
            at = at
        )
        assertNotNull("الحجز اللي فات يومه لازم يتنقل", first)
        assertEquals("2027-01-01", first!!["date"])
        assertEquals(1, first["rollCount"])
        assertEquals("2026-12-31", first["rollFrom"])

        // الجهاز التاني: بيقرا اللي الأول كتبه (تاريخ النهاردة + العدّاد ١) ⇒ مفيش كتابة.
        val second = bookingRollFields(
            storedDate = today,
            storedOrigDate = LocalDate.of(2026, 12, 31),
            storedRollCount = 1,
            storedStatus = BookingStatus.BOOKED,
            today = today,
            at = at.plusSeconds(2)
        )
        assertNull("جهازين على نفس الحجز مايقدّموهوش مرتين", second)
    }

    @Test
    fun `a device whose clock is behind never moves the booking backwards`() {
        // السحابة على ١/١ والجهاز فاكر إن النهاردة ٣١/١٢: الكتابة القديمة كانت بتحسب
        // التاريخ من المرآة، فبترجّع الحجز ورا. دلوقتي مفيش كتابة خالص.
        val written = bookingRollFields(
            storedDate = LocalDate.of(2027, 1, 1),
            storedOrigDate = null,
            storedRollCount = 1,
            storedStatus = BookingStatus.BOOKED,
            today = LocalDate.of(2026, 12, 31),
            at = at
        )
        assertNull(written)
    }

    @Test
    fun `a booking that was already attended is not rolled`() {
        for (status in listOf("arrived", "chair", "done", "cancelled")) {
            assertNull(
                "الحجز «$status» مالوش دعوة بالترحيل",
                bookingRollFields(LocalDate.of(2026, 12, 31), null, 0, status, today, at)
            )
        }
    }

    @Test
    fun `an unreadable stored date is not replaced by a guess`() {
        assertNull(bookingRollFields(null, null, 0, BookingStatus.BOOKED, today, at))
    }

    // ------------------------------------------------------------ المتابعة

    @Test
    fun `a follow-up moves one day, not to today`() {
        val moved = followUpRollFields(
            storedDue = LocalDate.of(2026, 12, 25),
            storedOrigDate = null,
            storedRollCount = 0,
            storedRolledAt = null,
            storedDone = false,
            storedCancelled = false,
            today = today,
            at = at,
            zone = zone
        )
        assertEquals("خطوة يوم واحد (قرار ٢٩/١٢)", "2026-12-26", moved!!["date"])
        assertEquals(1, moved["rollCount"])
    }

    @Test
    fun `two devices move the same follow-up exactly once in a day`() {
        val first = followUpRollFields(
            LocalDate.of(2026, 12, 31), null, 0, null, false, false, today, at, zone
        )
        assertNotNull(first)
        assertEquals("2027-01-01", first!!["date"])

        // التاني بيقرا اللي في السحابة: تاريخ ١/١ و`rolledAt` النهاردة ⇒ مفيش كتابة.
        val second = followUpRollFields(
            storedDue = LocalDate.of(2027, 1, 1),
            storedOrigDate = LocalDate.of(2026, 12, 31),
            storedRollCount = 1,
            storedRolledAt = at,
            storedDone = false,
            storedCancelled = false,
            today = today,
            at = at.plusSeconds(3),
            zone = zone
        )
        assertNull("خمس فتحات للتطبيق في يوم مايبقوش خمس نقلات", second)
    }

    @Test
    fun `a stale mirror does not rewind a follow-up the cloud already moved`() {
        // المرآة القديمة فاكرة ٢٠/١٢؛ السحابة وصلت ٥/١. الكتابة من المرآة كانت بترجّعها
        // لـ٢١/١٢ — «ميعاد رجع ورا» بالظبط.
        val written = followUpRollFields(
            storedDue = LocalDate.of(2027, 1, 5),
            storedOrigDate = LocalDate.of(2026, 12, 20),
            storedRollCount = 6,
            storedRolledAt = null,
            storedDone = false,
            storedCancelled = false,
            today = today,
            at = at,
            zone = zone
        )
        assertNull(written)
    }

    @Test
    fun `a done or cancelled follow-up is left alone`() {
        assertNull(
            followUpRollFields(LocalDate.of(2026, 12, 31), null, 0, null, true, false, today, at, zone)
        )
        assertNull(
            followUpRollFields(LocalDate.of(2026, 12, 31), null, 0, null, false, true, today, at, zone)
        )
    }

    @Test
    fun `a follow-up that was already moved today is not moved again by the same device`() {
        assertNull(
            followUpRollFields(LocalDate.of(2026, 12, 31), null, 1, at, false, false, today, at.plusSeconds(5), zone)
        )
    }
}

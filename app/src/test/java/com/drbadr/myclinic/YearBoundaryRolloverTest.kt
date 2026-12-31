package com.drbadr.myclinic

import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.followToday
import com.drbadr.myclinic.core.followUpAfterMiss
import com.drbadr.myclinic.core.followupMissAllowed
import com.drbadr.myclinic.core.rolloverDue
import com.drbadr.myclinic.core.stampForEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * حدود السنة: **31/12/2026 → 1/1/2027**.
 *
 * العيادة شغالة لآخر الليل، والسنة بتتقفل والتطبيق مفتوح. اللي بيتقاس هنا هو كل حاجة
 * بتقارن يوم بيوم عبر الحد ده: الترحيل التلقائي للحجوزات والمتابعات، غياب اتسجل قبل
 * نص الليل، «النهاردة» وهي بتتقلب، وختم الوقت على دفعة اتفتح فورمها قبل الحد واتحفظ بعده.
 *
 * كله على الدوال الخالصة: مفيش مستودع ومفيش ساعة حقيقية ومفيش جهاز — الوقت بيدخل كوسيط،
 * فالتست بيحكم على اليوم اللي بيتحسب، مش على اليوم اللي بيتشغل فيه.
 */
class YearBoundaryRolloverTest {

    private val zone: ZoneId = ZoneId.systemDefault()

    /** آخر يوم في 2026 — يوم عادي، بس آخر يوم في السنة. */
    private val newYearsEve: LocalDate = LocalDate.of(2026, 12, 31)
    private val dayBefore: LocalDate = LocalDate.of(2026, 12, 30)

    /** أول يوم في 2027. */
    private val newYear: LocalDate = LocalDate.of(2027, 1, 1)

    private fun at(day: LocalDate, hour: Int, minute: Int = 0): Instant =
        day.atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant()

    /** 00:05 يوم 1/1 — أول جولة ترحيل بعد ما السنة اتقلبت. */
    private val justAfterNewYear: Instant = at(newYear, 0, 5)

    private fun booking(
        id: String,
        day: LocalDate,
        status: String = BookingStatus.BOOKED,
        origDate: LocalDate? = null,
        rollFrom: LocalDate? = null,
        rollCount: Int = 0,
        rolledAt: Instant? = null,
    ) = Booking(
        id = id,
        patientId = "p-$id",
        patientName = "مريض $id",
        date = day,
        at = at(day, 17),
        isFollowUp = false,
        note = "",
        serviceName = "حشو",
        serviceId = "s1",
        price = 400.0,
        status = status,
        origDate = origDate,
        rollFrom = rollFrom,
        rollCount = rollCount,
        rolledAt = rolledAt,
    )

    private fun followUp(
        id: String,
        due: LocalDate,
        done: Boolean = false,
        cancelled: Boolean = false,
        origDate: LocalDate? = null,
        rollCount: Int = 0,
        rolledAt: Instant? = null,
    ) = FollowUp(
        id = id,
        patientId = "p-$id",
        patientName = "مريض $id",
        due = due,
        note = "مراجعة",
        done = done,
        cancelled = cancelled,
        everyDays = 2,
        rollCount = rollCount,
        origDate = origDate,
        rolledAt = rolledAt,
    )

    // ------------------------------------------------ الحجوزات

    /**
     * حجز 31/12 محدش علّمه → بيتحوّل لـ 1/1/2027، **بنفس القاعدة** اللي في وسط السنة:
     * التاريخ بيتغيّر، والحالة تفضل «محجوز»، والأصل بيتحفظ، ومفيش غياب ومفيش فلوس.
     */
    @Test
    fun aBookingLeftUnmarkedOnNewYearsEveMovesIntoTheNewYear() {
        val r = rolloverDue(listOf(booking("b1", newYearsEve)), emptyList(), newYear, justAfterNewYear)

        assertEquals("الحجز اللي فات ومحدش علّمه لازم يتحوّل", 1, r.bookings.size)
        val b = r.bookings.single()
        assertEquals("بيتحوّل لأول يوم في السنة الجديدة", newYear, b.date)
        assertEquals("الحالة تفضل «محجوز» — مفيش غياب بيتسجل", BookingStatus.BOOKED, b.status)
        assertEquals("الأصل (31/12) بيتحفظ", newYearsEve, b.origDate)
        assertEquals("واللي كان قبل النقل هو 31/12", newYearsEve, b.rollFrom)
        assertEquals(1, b.rollCount)
        assertEquals(justAfterNewYear, b.rolledAt)
        assertEquals("وسنة التاريخ الجديدة 2027 مش 2026", 2027, b.date.year)
    }

    /**
     * النقلة بتتكرر كل يوم لو محدش علّم — والسنة مش حاجز: اللي اتحوّل 30/12 → 31/12
     * بيتحوّل تاني 1/1، والأصل (30/12) بيفضل زي ما هو مش بيتكتب من جديد.
     */
    @Test
    fun aBookingAlreadyRolledOnNewYearsEveRollsAgainOnNewYearsDay() {
        val first = rolloverDue(
            listOf(booking("b1", dayBefore)),
            emptyList(),
            newYearsEve,
            at(newYearsEve, 0, 5),
        ).bookings.single()
        assertEquals(newYearsEve, first.date)

        val second = rolloverDue(listOf(first), emptyList(), newYear, justAfterNewYear).bookings.single()

        assertEquals(newYear, second.date)
        assertEquals("الأصل بيتحفظ مرة واحدة ومابيتغيّرش", dayBefore, second.origDate)
        assertEquals("آخر تاريخ قبل النقل = 31/12", newYearsEve, second.rollFrom)
        assertEquals("عدّاد النقل بيزيد عبر الحد", 2, second.rollCount)
    }

    /**
     * **الحجز بيتحوّل لـ«النهاردة»** (قاعدة 20/12) — فحجز قديم كام يوم ورا بيتلمّ في
     * 1/1 مرة واحدة. ده عكس المتابعة اللي بتتحرك خطوة واحدة، والفرق ده مقصود.
     */
    @Test
    fun aBookingLeftOverFromBeforeTheHolidayJumpsToNewYearsDay() {
        val longAgo = LocalDate.of(2026, 12, 20)
        val b = rolloverDue(listOf(booking("b1", longAgo)), emptyList(), newYear, justAfterNewYear)
            .bookings.single()

        assertEquals("الحجز بيتلمّ على النهاردة", newYear, b.date)
        assertEquals("والأصل = 20/12", longAgo, b.origDate)
        assertEquals(1, b.rollCount)
    }

    /** الحجز اللي في السنة الجديدة مابيتسحبش لورا — الترحيل بيحرّك اللي فات بس. */
    @Test
    fun aBookingDatedInTheNewYearStaysPut() {
        val r = rolloverDue(
            listOf(booking("today", newYear), booking("later", newYear.plusDays(2))),
            emptyList(),
            newYear,
            justAfterNewYear,
        )
        assertTrue("مفيش نقل لحجز 1/1 ولا 3/1", r.bookings.isEmpty())
    }

    // ------------------------------------------------ المتابعات

    /**
     * متابعة مستحقة 31/12 ولسه مفتوحة → بتتنقل **يوم واحد** لـ 1/1/2027 (مش «النهاردة»
     * ومش قافزة لآخر السنة)، وبتعدّي الحد وهي محافظة على أصلها.
     */
    @Test
    fun anOpenFollowUpDueOnNewYearsEveMovesOneDayIntoTheNewYear() {
        val r = rolloverDue(emptyList(), listOf(followUp("f1", newYearsEve)), newYear, justAfterNewYear)

        assertEquals(1, r.followUps.size)
        val f = r.followUps.single()
        assertEquals("خطوة واحدة: 31/12 → 1/1", newYear, f.due)
        assertEquals(newYearsEve, f.origDate)
        assertEquals(1, f.rollCount)
        assertEquals("الترحيل مابيسجّلش غياب", 0, f.missedCount)
    }

    /**
     * **المتابعة بتتحرك خطوة واحدة، مش لـ«النهاردة»** (قراره ٢٩/١٢: «جات الساعة ١٢ انت
     * نقلتهم كذا يوم»). متابعة من 20/12 لسه مفتوحة، والتطبيق فتح 1/1 → بتبقى 21/12،
     * **مش** 1/1. من غير التست ده، «+1 يوم» و«النهاردة» بيبانوا نفس الحاجة في أي حالة
     * ميعادها امبارح — والفرق بيظهر بالظبط في اللي فات أيام.
     */
    @Test
    fun aFollowUpLeftOverFromBeforeTheHolidayMovesOneStepNotToNewYearsDay() {
        val longAgo = LocalDate.of(2026, 12, 20)
        val f = rolloverDue(emptyList(), listOf(followUp("f1", longAgo)), newYear, justAfterNewYear)
            .followUps.single()

        assertEquals("خطوة واحدة بس: 20/12 → 21/12", LocalDate.of(2026, 12, 21), f.due)
        assertTrue("ومابتقفزش على 1/1", f.due != newYear)
        assertEquals("والأصل 20/12", longAgo, f.origDate)
    }

    /**
     * «مرة واحدة في اليوم» والحد بين السنتين: `rolledAt` بتاع 31/12 **مش** بيمنع نقلة
     * 1/1 — اليوم اتغيّر. والنقلة التانية في نفس 1/1 هي اللي بتتمنع.
     */
    @Test
    fun theOncePerDayGuardResetsAtTheYearBoundaryAndHoldsInsideTheNewDay() {
        val rolledOnEve = rolloverDue(
            emptyList(),
            listOf(followUp("f1", dayBefore)),
            newYearsEve,
            at(newYearsEve, 0, 5),
        ).followUps.single()
        assertEquals(newYearsEve, rolledOnEve.due)

        val rolledOnNewYear = rolloverDue(
            emptyList(),
            listOf(rolledOnEve),
            newYear,
            justAfterNewYear,
        )
        assertEquals("يوم جديد = نقلة جديدة", 1, rolledOnNewYear.followUps.size)
        assertEquals(newYear, rolledOnNewYear.followUps.single().due)
        assertEquals("والأصل لسه 30/12", dayBefore, rolledOnNewYear.followUps.single().origDate)

        val againSameDay = rolloverDue(
            emptyList(),
            rolledOnNewYear.followUps,
            newYear,
            at(newYear, 0, 40),
        )
        assertTrue("نفس اليوم: مفيش نقلة تانية", againSameDay.followUps.isEmpty())
    }

    /**
     * «لم يحضر» اتسجل 31/12 الساعة 23:50: الميعاد بيرجع لـ 1/1/2027، والغياب بيتسجل،
     * و`rolledAt` بيتكتب في نفس الحركة — فالترحيل التلقائي ماينقلهاش تاني لا 31/12 ولا
     * 1/1 (الميعاد بقى النهاردة أصلاً).
     */
    @Test
    fun aMissMarkedOnNewYearsEvePutsTheFollowUpOnNewYearsDayAndDoesNotMoveItAgain() {
        val lateOnEve = at(newYearsEve, 23, 50)
        val missed = followUpAfterMiss(followUp("f1", newYearsEve), newYearsEve, lateOnEve)

        assertEquals("الميعاد الجديد = 1/1/2027", newYear, missed.due)
        assertEquals(1, missed.missedCount)
        assertEquals("يوم الغياب = 31/12", newYearsEve, missed.missedOn)
        assertEquals("واللي كان قبل الغياب = 31/12", newYearsEve, missed.prevDate)
        assertEquals(FollowUp.MISSED, missed.lastAction)
        assertEquals("العلامة بتتكتب في نفس الحركة", lateOnEve, missed.rolledAt)

        assertTrue(
            "نفس اليوم (31/12): الترحيل مابيزوّدش نقلة على الغياب",
            rolloverDue(emptyList(), listOf(missed), newYearsEve, at(newYearsEve, 23, 55)).followUps.isEmpty()
        )
        assertTrue(
            "و1/1: ميعادها بقى النهاردة — مفيش نقلة كمان",
            rolloverDue(emptyList(), listOf(missed), newYear, justAfterNewYear).followUps.isEmpty()
        )
    }

    /**
     * الغياب ممنوع قبل الميعاد — والحد بين السنتين هو الحالة اللي بيفرق فيها:
     * 31/12 ميقدرش يسجّل غياب على ميعاد 1/1/2027.
     */
    @Test
    fun absenceCannotBeMarkedAcrossTheYearBoundaryBeforeItsDay() {
        assertFalse(
            "31/12 ميقدرش يسجّل غياب على ميعاد 1/1",
            followupMissAllowed(due = newYear, today = newYearsEve)
        )
        assertTrue(
            "يوم الميعاد نفسه مسموح",
            followupMissAllowed(due = newYearsEve, today = newYearsEve)
        )
        assertTrue(
            "وبعد ما السنة اتقلبت، غياب 31/12 مسموح",
            followupMissAllowed(due = newYearsEve, today = newYear)
        )
    }

    // ------------------------------------------------ «النهاردة» والوقت

    /**
     * الشاشة اللي واقفة على «النهاردة» 31/12 لازم تتحرك لـ 1/1 لوحدها — من غير ما
     * الدكتور يعمل حاجة. واليوم اللي اختاره بنفسه (3/2026) مابيتاخدش منه.
     */
    @Test
    fun aScreenStandingOnNewYearsEveFollowsTheClockIntoTheNewYear() {
        assertEquals(
            "الشاشة على «النهاردة» بتتحرك مع اليوم الجديد",
            newYear,
            followToday(shown = newYearsEve, seenToday = newYearsEve, nowToday = newYear)
        )
        val chosen = LocalDate.of(2026, 3, 10)
        assertEquals(
            "يوم اختاره الدكتور بنفسه بيفضل مكانه",
            chosen,
            followToday(shown = chosen, seenToday = newYearsEve, nowToday = newYear)
        )
    }

    /**
     * فورم دفعة اتفتح 31/12 الساعة 23:58 والدكتور دوس «حفظ» 1/1 الساعة 00:03:
     * الحركة بتتسجل **بوقتها الحقيقي** (00:03 يوم 1/1) — مش 31/12 الساعة 12 الظهر.
     * وده اللي بيمنع كاش الليلة إنه يقع في تقرير السنة اللي خلصت.
     */
    @Test
    fun aFormOpenedBeforeMidnightStampsTheNewYearWhenSavedAfterIt() {
        val savedAt = at(newYear, 0, 3)

        assertEquals(
            "الخانة كانت على «النهاردة» (31/12) → الختم = لحظة الحفظ في 1/1",
            savedAt,
            stampForEntry(chosen = newYearsEve, openedOn = newYearsEve, now = savedAt, zone = zone)
        )

        val chosenByHand = dayBefore
        assertEquals(
            "تاريخ مكتوب بالإيد بيفضل على يومه بالساعة 12 الظهر",
            at(chosenByHand, 12),
            stampForEntry(chosen = chosenByHand, openedOn = newYearsEve, now = savedAt, zone = zone)
        )
    }
}

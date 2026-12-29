package com.drbadr.myclinic

import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.followToday
import com.drbadr.myclinic.core.stampForEntry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * حدود نص الليل في **الكتابة**: الفورم اللي بيتفتح قبل 12 ويتحفظ بعدها.
 *
 * العيادة شغالة لآخر الليل، فالحالة دي مش نظرية: فورم دفعة اتفتح 23:58 يوم 29، الدكتور
 * دوس «حفظ» 00:03 يوم 30. القاعدة القديمة (`if (date == LocalDate.now())`) كانت بتسجّل
 * الحركة **29/12 الساعة 12 الظهر** — يوم غلط في تقرير اليوم، وساعة غلط في السطر.
 *
 * التوقيت هنا **Africa/Cairo** صريح في كل نداء، والجهاز نفسه بيتثبّت على القاهرة كمان
 * (`Fmt` بيرسم بساعة الجهاز)، فاللي بيتقاس هو القاعدة مش ماكينة التشغيل.
 */
class MidnightSaveTest {

    private val cairo: ZoneId = ZoneId.of("Africa/Cairo")
    private var machineZone: java.util.TimeZone? = null

    @Before
    fun pinTheClinicZone() {
        machineZone = java.util.TimeZone.getDefault()
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Africa/Cairo"))
    }

    @After
    fun restoreTheMachineZone() {
        machineZone?.let { java.util.TimeZone.setDefault(it) }
    }

    /** 00:03 يوم 30/12 بتوقيت القاهرة. */
    private val threeMinutesPastMidnight = Instant.parse("2026-12-29T22:03:00Z")

    @Test
    fun aFormOpenedAt2358AndSavedAt0003RecordsTheNewDayWithTheRealTime() {
        val stamp = stampForEntry(
            chosen = LocalDate.of(2026, 12, 29),   // الخانة اتولدت «النهاردة» قبل نص الليل
            openedOn = LocalDate.of(2026, 12, 29),
            now = threeMinutesPastMidnight,
            zone = cairo
        )
        assertEquals("اللحظة نفسها", threeMinutesPastMidnight, stamp)
        assertEquals("اليوم الجديد", "30/12/2026 12:03\u00A0ص", Fmt.dateTime(stamp))
    }

    @Test
    fun theOldRuleWouldHavePutItAtNoonYesterday() {
        // نفس التعبير القديم، عشان الفرق يبقى موثّق في التيست نفسه مش في كلام.
        val old = LocalDate.of(2026, 12, 29).atTime(12, 0).atZone(cairo).toInstant()
        val now = stampForEntry(LocalDate.of(2026, 12, 29), LocalDate.of(2026, 12, 29), threeMinutesPastMidnight, cairo)
        assertEquals("القديم: 12 الظهر امبارح", "29/12/2026 12:00\u00A0م", Fmt.dateTime(old))
        assertNotEquals("الجديد لازم يختلف عن القديم", old, now)
        assertEquals("الفرق 12 ساعة و3 دقايق", 12 * 60 + 3, (now.epochSecond - old.epochSecond) / 60)
    }

    @Test
    fun aBackdatedEntryStaysOnTheDayHePicked() {
        val stamp = stampForEntry(
            chosen = LocalDate.of(2026, 12, 20),   // الدكتور كتب تاريخ قديم بنفسه
            openedOn = LocalDate.of(2026, 12, 29),
            now = Instant.parse("2026-12-29T08:00:00Z"),
            zone = cairo
        )
        assertEquals("20/12/2026 12:00\u00A0م", Fmt.dateTime(stamp))
    }

    @Test
    fun aFormOpenedAndSavedOnTheSameDayUsesTheRealMoment() {
        val now = Instant.parse("2026-12-29T08:00:00Z")   // 10:00 القاهرة
        val stamp = stampForEntry(LocalDate.of(2026, 12, 29), LocalDate.of(2026, 12, 29), now, cairo)
        assertEquals(now, stamp)
        assertEquals("29/12/2026 10:00\u00A0ص", Fmt.dateTime(stamp))
    }

    @Test
    fun aFormLeftOpenAcrossTwoMidnightsRecordsTheDayItWasSaved() {
        val stamp = stampForEntry(
            chosen = LocalDate.of(2026, 12, 29),
            openedOn = LocalDate.of(2026, 12, 29),
            now = Instant.parse("2026-12-30T22:30:00Z"),   // 00:30 يوم 31 القاهرة
            zone = cairo
        )
        assertEquals("31/12/2026 12:30\u00A0ص", Fmt.dateTime(stamp))
    }

    @Test
    fun theFollowUpDayFollowsMidnightToo() {
        // «+ متابعة»: خانة «أو تاريخ» بتتولد النهاردة، والميعاد بيتحسب منها.
        val typed = LocalDate.of(2026, 12, 29)
        assertEquals("2026-12-30", followToday(typed, LocalDate.of(2026, 12, 29), LocalDate.of(2026, 12, 30)).toString())
        // وتاريخ اختاره الدكتور بيفضل على يومه
        assertEquals("2026-12-20", followToday(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 29), LocalDate.of(2026, 12, 30)).toString())
    }

    @Test
    fun thePrescriptionDayFollowsMidnightToo() {
        // الروشتة بتتطبع بتاريخ من غير ساعة: اليوم بس اللي بيهم.
        val day = followToday(LocalDate.of(2026, 12, 29), LocalDate.of(2026, 12, 29), LocalDate.of(2026, 12, 30))
        assertEquals("2026-12-30", day.toString())
        val backdated = followToday(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 29), LocalDate.of(2026, 12, 30))
        assertEquals("2026-12-20", backdated.toString())
    }

    @Test
    fun theDayIsStillCairoWhenThePhoneIsOnAnotherZone() {
        // اللحظة نفسها، والمنطقة بتيجي من النداء: الحكم بيتحسب بمنطقة العيادة.
        val stamp = stampForEntry(LocalDate.of(2026, 12, 29), LocalDate.of(2026, 12, 29), threeMinutesPastMidnight, cairo)
        assertEquals("2026-12-30", stamp.atZone(cairo).toLocalDate().toString())
        assertEquals("2026-12-29", stamp.atZone(ZoneId.of("UTC")).toLocalDate().toString())
    }
}

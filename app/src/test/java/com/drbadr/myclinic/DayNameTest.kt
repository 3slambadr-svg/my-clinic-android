package com.drbadr.myclinic

import com.drbadr.myclinic.core.Fmt
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

/**
 * «اليوم اللي عليه الدور وتاريخه قصاده» — شارة الميعاد في متابعات قريبة (طلبه ٢٨/١٢).
 *
 * اليوم بالعربي جاي من جدول في `Fmt` مش من `getDisplayName`، والتاريخ أرقام على طول
 * حتى على موبايل لغته عربي: «الأحد 27/12/2026» مش «الأحد ٢٧/١٢/٢٠٢٦».
 */
class DayNameTest {

    private var was: Locale = Locale.getDefault()

    @Before
    fun phoneInArabic() {
        Locale.setDefault(Locale("ar", "EG"))
    }

    @After
    fun restoreLocale() {
        Locale.setDefault(was)
    }

    @Test
    fun theSevenDaysAreTheArabicOnesTheDoctorWrites() {
        assertEquals("السبت", Fmt.weekday(LocalDate.of(2026, 12, 26)))
        assertEquals("الأحد", Fmt.weekday(LocalDate.of(2026, 12, 27)))
        assertEquals("الاثنين", Fmt.weekday(LocalDate.of(2026, 12, 28)))
        assertEquals("الثلاثاء", Fmt.weekday(LocalDate.of(2026, 12, 29)))
        assertEquals("الأربعاء", Fmt.weekday(LocalDate.of(2026, 12, 30)))
        assertEquals("الخميس", Fmt.weekday(LocalDate.of(2026, 12, 31)))
        assertEquals("الجمعة", Fmt.weekday(LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun dayAndDateKeepsTheDateAsNumbers() {
        val today = LocalDate.of(2026, 12, 28)
        assertEquals("النهاردة 28/12/2026", Fmt.dayAndDate(today, today))
        assertEquals("بكره 29/12/2026", Fmt.dayAndDate(today.plusDays(1), today))
        assertEquals("الأحد 27/12/2026", Fmt.dayAndDate(LocalDate.of(2026, 12, 27), today))
        // يوم و شهر برقم واحد بيتكتبوا بصفر قدامهم — نفس `Fmt.date` في باقي الشاشات.
        assertEquals("الاثنين 04/01/2027", Fmt.dayAndDate(LocalDate.of(2027, 1, 4), today))
    }
}

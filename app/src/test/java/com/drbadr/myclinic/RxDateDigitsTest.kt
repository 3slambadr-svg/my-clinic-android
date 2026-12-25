package com.drbadr.myclinic

import com.drbadr.myclinic.ui.parseInstant
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

/**
 * تاريخ الروشتة بيتكتب من لوحة مفاتيح عربية: «٢٤/١٢/٢٠٢٦».
 * قبل الإصلاح كان `toIntOrNull` في `parseInstant` بيرفضه، فالفورم كان بيقول
 * «التاريخ مش مفهوم» لرقم صح — نفس عطل المبالغ بالظبط، بس على خانة التاريخ.
 */
class RxDateDigitsTest {

    private var was: Locale = Locale.getDefault()

    @Before
    fun phoneInArabic() {
        Locale.setDefault(Locale("ar", "EG"))
    }

    @After
    fun restoreLocale() {
        Locale.setDefault(was)
    }

    private fun at(y: Int, m: Int, d: Int) =
        LocalDate.of(y, m, d).atStartOfDay(ZoneId.systemDefault()).toInstant()

    @Test
    fun arabicDigitsDateIsRead() {
        assertEquals(at(2026, 12, 24), parseInstant("٢٤/١٢/٢٠٢٦"))
    }

    @Test
    fun latinDigitsDateIsRead() {
        assertEquals(at(2026, 12, 24), parseInstant("24/12/2026"))
        assertEquals(at(2026, 12, 24), parseInstant(" 24/12/2026 "))
    }

    @Test
    fun impossibleAndJunkDatesAreRefused() {
        assertNull(parseInstant("٣١/٢/٢٠٢٦"))
        assertNull(parseInstant("مش تاريخ"))
        assertNull(parseInstant("24-12-2026"))
    }
}

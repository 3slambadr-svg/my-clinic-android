package com.drbadr.myclinic

import com.drbadr.myclinic.core.Fmt
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

/**
 * موبايله لغته عربي، ولغة الجهاز بتغيّر حاجتين في التطبيق:
 *
 * 1. `String.format` و`"...".format` بيرجّعوا أرقام عربية (٠١٢٣٤٥٦٧٨٩) — فالتاريخ والوقت
 *    بيطلعوا «٠٢/٠١» بدل «02/01»، وخانة الوقت اللي بتتكتب على السحابة بتبقى «٠٢:٣٠».
 * 2. `toDoubleOrNull` مابيقراش الأرقام العربيـة خالص، فمبلغ مكتوب من لوحة مفاتيح عربية
 *    كان بيترفض بـ«المبلغ لازم أكبر من صفر».
 *
 * الاختبار ده بيثبّت الحالتين على لغة الجهاز الحقيقية (ar-EG) بدل ما يثق في اللابتوب.
 */
class LocaleDigitsTest {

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
    fun twoDigitNumberIsLatinUnderArabicLocale() {
        assertEquals("05", Fmt.two(5))
        assertEquals("12", Fmt.two(12))
        assertEquals("02/01", Fmt.two(2) + "/" + Fmt.two(1))
    }

    @Test
    fun dateAndMoneyStayLatinUnderArabicLocale() {
        assertEquals("02/01/2026", Fmt.date(LocalDate.of(2026, 1, 2)))
        assertEquals("1,250 ج.م", Fmt.money(1250.0))
        assertEquals("1,250.50 ج.م", Fmt.money(1250.5))
    }

    @Test
    fun amountWrittenInArabicDigitsIsRead() {
        assertEquals(50.0, Fmt.amount("٥٠")!!, 0.001)
        assertEquals(50.5, Fmt.amount("٥٠٫٥")!!, 0.001)
        assertEquals(200.0, Fmt.amount("٢٠٠ ج.م")!!, 0.001)
        assertEquals(50.0, Fmt.amount(" ٥٠ ")!!, 0.001)
    }

    @Test
    fun amountWrittenInLatinDigitsIsRead() {
        assertEquals(50.0, Fmt.amount("50")!!, 0.001)
        assertEquals(1250.0, Fmt.amount("1,250")!!, 0.001)
        assertEquals(50.25, Fmt.amount("50.25")!!, 0.001)
        assertNull(Fmt.amount(""))
        assertNull(Fmt.amount("مفيش"))
    }

    @Test
    fun dayWrittenInEitherDigitSetIsRead() {
        assertEquals(LocalDate.of(2026, 12, 24), Fmt.day("24/12/2026"))
        assertEquals(LocalDate.of(2026, 12, 24), Fmt.day("٢٤/١٢/٢٠٢٦"))
        assertEquals(LocalDate.of(2026, 12, 24), Fmt.day(" 24/12/2026 "))
        assertNull(Fmt.day("31/2/2026"))
        assertNull(Fmt.day("مش تاريخ"))
    }

    @Test
    fun persianDigitsAreReadToo() {
        // ۵۰ بالخط الفارسي — نفس اللوحة بتوصلها لو الجهاز مضبوط على فارسي.
        assertEquals(50.0, Fmt.amount("۵۰")!!, 0.001)
    }
}

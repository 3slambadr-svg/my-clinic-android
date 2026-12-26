package com.drbadr.myclinic

import com.drbadr.myclinic.core.followToday
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/**
 * «النهاردة» وهي بتتحرك — الدكتور بيشتغل بعد نص الليل.
 *
 * الشاشة كانت بتاخد اليوم مرة واحدة عند أول رسم (`var day by remember { mutableStateOf(today) }`)
 * وماتغيّروش أبدًا: حجز يتاخد والساعة ١٢:٣٠ بيروح في طابور يوم فات، والدكتور مش شايفه
 * لحد ما يدوس على التاريخ.
 *
 * [followToday] هي القاعدة اللي بتحل ده: الشاشة اللي واقفة على النهاردة تتحرك مع اليوم
 * الجديد، واللي الدكتور اختارلها يوم تاني تفضل على اللي اختاره.
 */
class TodayRuleTest {

    private val day26 = LocalDate.of(2026, 12, 26)
    private val day27 = LocalDate.of(2026, 12, 27)
    private val day20 = LocalDate.of(2026, 12, 20)

    @Test
    fun `a screen standing on today moves into the new day`() {
        assertEquals(day27, followToday(shown = day26, seenToday = day26, nowToday = day27))
    }

    @Test
    fun `the app coming back from the background hours later lands on the new day`() {
        // اتصوّر: الشاشة اتفتحت يوم ٢٤، والتطبيق رجع من الخلفية يوم ٢٧.
        val seen = LocalDate.of(2026, 12, 24)
        assertEquals(day27, followToday(shown = seen, seenToday = seen, nowToday = day27))
    }

    @Test
    fun `a screen the doctor moved to another date stays there`() {
        assertEquals(day20, followToday(shown = day20, seenToday = day26, nowToday = day27))
    }

    @Test
    fun `nothing moves while the day is the same`() {
        assertEquals(day26, followToday(shown = day26, seenToday = day26, nowToday = day26))
        assertEquals(day20, followToday(shown = day20, seenToday = day26, nowToday = day26))
    }

    @Test
    fun `a booking taken just after midnight lands on the new day`() {
        // الحجز بيتاخد بتاريخ `nowToday` (rememberToday) — والطابور بيقرا نفس القيمة،
        // فالسطر ده هو اللي بيضمن إن الحجز يبان من غير ما يدوس على تاريخ.
        val justAfterMidnight = day27
        val queueDay = followToday(shown = day26, seenToday = day26, nowToday = justAfterMidnight)
        assertEquals("الطابور بقى على اليوم الجديد", day27, queueDay)
        assertEquals("والحجز اللي اتاخد بعد نص الليل على نفس اليوم", justAfterMidnight, queueDay)
    }
}

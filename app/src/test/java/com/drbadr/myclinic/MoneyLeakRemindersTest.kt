package com.drbadr.myclinic

import com.drbadr.myclinic.core.DayNumbers
import com.drbadr.myclinic.core.PeriodNumbers
import com.drbadr.myclinic.core.Reminders
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * الفلوس في إشعار جهاز **من غير صلاحية «الحسابات»**.
 *
 * القاعدة اللي الدكتور قالها ٢٣/١٢ و٢٥/١٢، ومكتوبة في `Identity.kt` عند
 * `canSeeMoney`: اللي مش عنده «الحسابات» ولا «شوف الأسعار والأرصدة» مابيشوفش
 * رقم فلوس خالص — مش صفر، مش شرطة، ومش في شجرة الوصول.
 *
 * `Reminders.evening` بتاخد `accountsAllowed` وبتستخدمها في تذكير المديونيات
 * **بس**: تقرير اليوم والأسبوع والشهر بيتضافوا بعدها من غير ما يسألوا. يعني
 * تليفون مساعد مالوش «الحسابات» بيوصله «محصّل النهاردة ١٢٥٠ ج.م» في إشعار،
 * والرقم ده مالوش لازمة عنده أصلاً — هو مالوش شغل في الحسابات.
 *
 * التستات دي بتفشل على الشجرة الحالية، وده المقصود منها.
 */
class MoneyLeakRemindersTest {

    private val cairo: ZoneId = ZoneId.of("Africa/Cairo")

    private fun at(y: Int, m: Int, d: Int, h: Int): ZonedDateTime =
        LocalDateTime.of(y, m, d, h, 0).atZone(cairo)

    // 24/12/2026 خميس · 26/12 سبت · 1/12/2026 تلات (أول الشهر)
    private val thursday = at(2026, 12, 24, 21)
    private val saturday = at(2026, 12, 26, 21)
    private val firstOfMonth = at(2026, 12, 1, 21)

    private fun List<com.drbadr.myclinic.core.Reminder>.withMoney(): Int =
        count { it.body.contains("ج.م") }

    @Test
    fun the_daily_report_carries_no_money_without_accounts() {
        val day = DayNumbers(collected = "1,250 ج.م", bookings = 8, waiting = 2)
        val out = Reminders.evening(thursday, emptyList(), emptyList(), false, null, null) +
            Reminders.night(false, thursday.toLocalDate(), day)
        assertEquals(
            "جهاز من غير «الحسابات» ماينفعش يوصله مبلغ في إشعار",
            0,
            out.withMoney()
        )
    }

    @Test
    fun the_weekly_report_carries_no_money_without_accounts() {
        val week = PeriodNumbers(
            LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 26),
            "9,000 ج.م", "2,000 ج.م", "7,000 ج.م"
        )
        val out = Reminders.evening(saturday, emptyList(), emptyList(), false, week, null)
        assertEquals(
            "تقرير الأسبوع على جهاز من غير «الحسابات» ماينفعش فيه مبلغ",
            0,
            out.withMoney()
        )
    }

    @Test
    fun the_monthly_report_carries_no_money_without_accounts() {
        val month = PeriodNumbers(
            LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30),
            "9,000 ج.م", "2,000 ج.م", "7,000 ج.م"
        )
        val out = Reminders.evening(firstOfMonth, emptyList(), emptyList(), false, null, month)
        assertEquals(
            "تقرير الشهر على جهاز من غير «الحسابات» ماينفعش فيه مبلغ",
            0,
            out.withMoney()
        )
    }
}

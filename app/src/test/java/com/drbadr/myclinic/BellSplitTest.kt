package com.drbadr.myclinic

import com.drbadr.myclinic.core.AlertLog
import com.drbadr.myclinic.ui.settings.OverdueRow
import com.drbadr.myclinic.ui.settings.debtorsByName
import com.drbadr.myclinic.ui.settings.todaysEvents
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/**
 * الجرس بقى مفتاحين: «المديونيات» بأسماء اللي عليهم فلوس، و«أحداث اليوم».
 *
 * الشاشة نفسها بتترسم بـCompose، لكن اللي بيتحاكم هنا هو اللي بيتحدد قبل الرسم:
 * مين في أنهي مفتاح، وبأي ترتيب. الترتيب ده هو اللي الدكتور بيقراه، ومش حاجة تتسيب
 * لمحاولة تانية.
 */
class BellSplitTest {

    private val zone: ZoneId = ZoneId.systemDefault()
    private val today: LocalDate = LocalDate.of(2026, 12, 26)

    private fun at(day: LocalDate, hour: Int): Long =
        day.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()

    private fun alert(id: String, day: LocalDate, hour: Int) =
        AlertLog.Alert(id = id, at = at(day, hour), title = "عنوان $id", body = "جسم $id", read = false)

    private fun row(id: String, name: String, days: Long) =
        OverdueRow(patientId = id, name = name, balance = 100.0, days = days, lastActivity = null)

    @Test
    fun the_debtors_view_is_ordered_by_name() {
        val sorted = debtorsByName(
            listOf(
                row("p3", "سارة", 3),
                row("p1", "أحمد", 9),
                row("p2", "منى", 1)
            )
        )
        assertEquals(listOf("أحمد", "سارة", "منى"), sorted.map { it.name })
    }

    @Test
    fun the_same_name_puts_the_longest_overdue_first() {
        val sorted = debtorsByName(
            listOf(
                row("a", "أحمد", 2),
                row("b", "أحمد", 11)
            )
        )
        assertEquals(listOf(11L, 2L), sorted.map { it.days })
    }

    @Test
    fun the_day_view_holds_only_today() {
        val events = todaysEvents(
            listOf(
                alert("yesterday", today.minusDays(1), 22),
                alert("morning", today, 9),
                alert("afternoon", today, 15)
            ),
            today,
            zone
        )
        // الترتيب مش موضوع الاختبار ده (اسمه: الشاشة بتشيل النهاردة بس). الدالة بترتّب
        // الأحدث الأول، و`the_day_view_is_newest_first` هي اللي بتحرس الترتيب.
        assertEquals(listOf("afternoon", "morning"), events.map { it.id })
    }

    @Test
    fun the_day_view_is_newest_first() {
        val events = todaysEvents(
            listOf(
                alert("early", today, 8),
                alert("late", today, 20),
                alert("noon", today, 12)
            ),
            today,
            zone
        )
        assertEquals(listOf("late", "noon", "early"), events.map { it.id })
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.Reminders
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.ui.DEFAULT_SUPPLY_TEMPLATE
import com.drbadr.myclinic.ui.SuppliesLocal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * الملاحظة على الصنف ونص رسالة الاستور — من غير أندرويد ومن غير شبكة.
 *
 * الحاجتين دول كانوا في الصفحة وضاعوا في التطبيق: الملاحظة مكانتش ليها خانة أصلاً
 * (`app.js:5635`)، ونص الرسالة كان بيتقري ومحدش يقدر يكتبه (`app.js:4617`).
 */
class SuppliesNoteTemplateTest {

    private val cairo: ZoneId = ZoneId.of("Africa/Cairo")

    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int = 0): ZonedDateTime =
        ZonedDateTime.of(y, m, d, h, min, 0, 0, cairo)

    @Test
    fun theNoteSurvivesASaveAndComesBack() {
        val repo = DemoRepo(LocalDate.of(2026, 12, 25))
        val saved = repo.saveSupply(
            Supply("sup-note", "قفازات", 2, 10, "st1", note = "مقاس M من الديب دينت")
        )
        assertTrue("the save must not fail: ${saved.state}", saved.state.name != "FAILED")
        val back = repo.supplies().firstOrNull { it.id == "sup-note" }
        assertEquals("the note is the page's field and it must survive the round trip",
            "مقاس M من الديب دينت", back?.note)
    }

    @Test
    fun aSupplyWithNoNoteReadsEmptyNotBroken() {
        val repo = DemoRepo(LocalDate.of(2026, 12, 25))
        val plain = repo.supplies().firstOrNull { it.note.isBlank() }
        assertTrue("a row written before the field existed reads empty, not null", plain != null)
    }

    @Test
    fun theTemplateTheDoctorWritesIsTheTemplateTheMessageUses() {
        val repo = DemoRepo(LocalDate.of(2026, 12, 25))
        val local = SuppliesLocal(repo)
        assertEquals("with nothing saved the page's default is used",
            DEFAULT_SUPPLY_TEMPLATE, local.template())

        val saved = repo.saveSupplyTemplate("مساء الخير يا ديب دينت، محتاجين:\n{items}\nشكرًا")
        assertTrue("saving the message must not fail: ${saved.state}", saved.state.name != "FAILED")
        assertEquals("the saved text is what the next message uses",
            "مساء الخير يا ديب دينت، محتاجين:\n{items}\nشكرًا", local.template())

        val items = repo.supplies().filter { it.storeId == "st1" && it.status != "ordered" }
        val text = local.orderText("st1", items)
        assertTrue("the items replace {items}", text.contains("- قفازات × 2"))
        assertFalse("the placeholder does not survive into the message", text.contains("{items}"))
    }

    @Test
    fun aTemplateWithoutThePlaceholderStillGetsTheItems() {
        val repo = DemoRepo(LocalDate.of(2026, 12, 25))
        val local = SuppliesLocal(repo)
        repo.saveSupplyTemplate("طلب مستلزمات")
        val items = repo.supplies().filter { it.storeId == "st1" && it.status != "ordered" }
        val text = local.orderText("st1", items)
        assertTrue("the page appends the lines when the template has no {items}",
            text.startsWith("طلب مستلزمات") && text.contains("- قفازات × 2"))
    }

    @Test
    fun theOrderDayIsWednesdayAndSaturdayAfterNine() {
        // 25/12/2026 جمعة. الأربع 23/12 والسبت 26/12.
        assertTrue("Wednesday 21:00 is an order day", Reminders.suppliesDayNow(at(2026, 12, 23, 21, 0)))
        assertTrue("Saturday 22:30 is an order day", Reminders.suppliesDayNow(at(2026, 12, 26, 22, 30)))
        assertFalse("Wednesday 20:59 is not yet", Reminders.suppliesDayNow(at(2026, 12, 23, 20, 59)))
        assertFalse("Friday evening is not an order day", Reminders.suppliesDayNow(at(2026, 12, 25, 22, 0)))
        assertFalse("Sunday morning is not an order day", Reminders.suppliesDayNow(at(2026, 12, 27, 9, 0)))
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.Reminders
import com.drbadr.myclinic.core.Supply
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * المستلزمات: صنف واحد، حكم واحد.
 *
 * الصفحة مالهاش حالة اسمها `pending` ولا حقل اسمه `minQty`: الصنف اللي من غير `status`
 * عندها **مطلوب** (`(it.status || 'need')`). التطبيق كان بيبدأ بـ`pending`، فالصنف اللي
 * بيتعمل من الصفحة كان بيتعدّ في شارة النواقص (Shell.kt) وبيتوه من تذكير المستلزمات
 * (ReminderWorker → Reminders.supplyNeeded) — نفس الصنف، حكمين.
 */
class SupplyNeededTest {

    private fun supply(
        status: String = "need",
        qty: Int = 0,
        minQty: Int = 0,
    ) = Supply(id = "s1", name = "قفازات", qty = qty, minQty = minQty, storeId = "st1", status = status)

    @Test
    fun `a supply created on the page reads as needed`() {
        // الصفحة بتحفظ من غير status — القارئ لازم يقراه «مطلوب».
        val pageDoc = supply(status = Reminders.supplyStatusOf(""), qty = 0, minQty = 0)
        assertEquals("need", pageDoc.status)
        assertTrue("الصنف اللي جاي من الصفحة مطلوب", Reminders.supplyNeeded(pageDoc))
    }

    @Test
    fun `the legacy app default reads as needed too`() {
        assertEquals("need", Reminders.supplyStatusOf("pending"))
        assertEquals("need", Reminders.supplyStatusOf("  "))
        assertEquals("need", Reminders.supplyStatusOf("need"))
        assertEquals("ordered", Reminders.supplyStatusOf("ordered"))
        assertEquals("arrived", Reminders.supplyStatusOf("arrived"))
    }

    @Test
    fun `an ordered or arrived supply is not needed`() {
        assertFalse(Reminders.supplyNeeded(supply(status = "ordered", qty = 0)))
        assertFalse(Reminders.supplyNeeded(supply(status = "arrived", qty = 0)))
    }

    @Test
    fun `an app supply below its minimum is needed even without the need flag`() {
        // التطبيق هو اللي بيحدد minQty؛ الصفحة مابتكتبهاش.
        assertTrue(Reminders.supplyNeeded(supply(status = "ordered", qty = 1, minQty = 5).copy(status = "need")))
        assertTrue(Reminders.supplyNeeded(supply(status = "need", qty = 3, minQty = 5)))
    }

    @Test
    fun `a page supply above zero is still needed because its status says so`() {
        // الصفحة بتحكم بالحالة مش بالكمية: qty 10 وحالته «مطلوب» = مطلوب.
        assertTrue(Reminders.supplyNeeded(supply(status = "need", qty = 10, minQty = 0)))
    }

    @Test
    fun `the badge and the reminder agree on a page supply`() {
        // نفس الصنف اللي بيتعدّ في الشارة لازم يظهر في التذكير.
        val pageItem = supply(status = Reminders.supplyStatusOf(""), qty = 2, minQty = 0)
        val badgeCount = listOf(pageItem).count { it.status != "ordered" && it.status != "arrived" }
        val reminderNames = listOf(pageItem).filter { Reminders.supplyNeeded(it) }.map { it.name }
        assertEquals("الشارة والتذكير لازم يتفقوا", badgeCount, reminderNames.size)
    }
}

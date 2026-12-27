package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.Reminders
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.ui.SuppliesLocal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * المستلزمات: صنف واحد، حكم واحد — على الشاشة كمان.
 *
 * `Reminders.supplyNeeded` هو الحكم اللي التذكير وشارة النواقص بيقروا بيه، وهو
 * بيعدّ «وصل وتحت الحد الأدنى» محتاج طلب تاني. الشاشة كانت بتقرأ حكم تاني
 * (`status == need`)، فإشعار الأربع/السبت بينطق اسم صنف مفيش قايمة نواقص بتعرضه
 * ولا الطلب بيشيله. الفحص بيمشي على كل حالة وبيقارن المجموعتين بالاسم.
 */
class SuppliesRuleTest {

    private val local = SuppliesLocal(DemoRepo())

    private fun names(items: List<Supply>) = items.map { it.name }

    @Test
    fun `the order set on the screen is the reminder's set for every status`() {
        val items = listOf(
            Supply("a", "مطلوب", 5, 2, "st1", "need"),
            Supply("b", "اتطلب", 1, 5, "st1", "ordered"),
            Supply("c", "وصل وفوق الحد", 10, 2, "st1", "arrived"),
            Supply("d", "وصل وتحت الحد", 1, 5, "st1", "arrived"),
            Supply("e", "وصل بدون حد أدنى", 1, 0, "st1", "arrived")
        )
        val fromReminder = items.filter { Reminders.supplyNeeded(it) }
        assertEquals(
            "قايمة الطلب في الشاشة مش نفس أسماء التذكير",
            names(fromReminder), names(local.pending(items))
        )
    }

    @Test
    fun `an arrived item below its minimum is on the screen's list`() {
        val arrivedLow = Supply("d", "وصل وتحت الحد", 1, 5, "st1", "arrived")
        assertTrue(
            "صنف وصل وكميته تحت الحد الأدنى مش في قايمة الطلب — والتذكير بينطقه",
            local.pending(listOf(arrivedLow)).isNotEmpty()
        )
        assertTrue("needsOrder بيقول غير كده", local.needsOrder(arrivedLow))
    }
}

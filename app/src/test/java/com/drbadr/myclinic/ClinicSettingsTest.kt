package com.drbadr.myclinic

import com.drbadr.myclinic.core.ClinicSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * قراية مستند العيادة (`clinics/main2`) — نفس القراية اللي `loadAll` بيعملها مرة عند
 * الفتح، واللي المستمع اللحظي (`watchClinic`) بيعملها مع كل تغيير.
 *
 * ليه التست ده: `expenseCats` حقل على المستند، مش مجموعة. المجموعات كلها ليها مستمع
 * لحظي، والمستند ماكانش ليه — فالدكتور يضيف نوع مصروف على تليفونه وتليفون المساعد
 * يفضل شايف القايمة القديمة لحد ما التطبيق يتقفل ويتفتح (نفس عائلة «الدوا بيتمسح
 * ومابيوصلش»). اللي بيتقاس هنا: القراية نفسها — بما فيها إن المستند اللي مالوش
 * `expenseCats` بيرجّع قايمة فاضية مش قايمة قديمة.
 */
class ClinicSettingsTest {

    @Test
    fun `the clinic fields are read as they are written`() {
        val v = ClinicSettings.from(
            mapOf(
                "name" to "عيادة دكتور محمود",
                "subtitle" to "عيادة أسنان",
                "phone" to "01500771404",
                "address" to "ابودره",
                "hours" to "3 م - 12 ص"
            )
        )
        assertEquals("عيادة دكتور محمود", v.name)
        assertEquals("عيادة أسنان", v.subtitle)
        assertEquals("01500771404", v.phone)
        assertEquals("ابودره", v.address)
        assertEquals("3 م - 12 ص", v.hours)
    }

    @Test
    fun `the doctor's expense types arrive, and the fixed ones are not stored twice`() {
        val v = ClinicSettings.from(
            mapOf("expenseCats" to listOf("أدوات تعقيم", "سفر", "", "رواتب", 42))
        )
        assertEquals(listOf("أدوات تعقيم", "سفر"), v.expenseCats)
    }

    @Test
    fun `a document with no expenseCats means no types, not yesterday's types`() {
        assertEquals(emptyList<String>(), ClinicSettings.from(mapOf("name" to "العيادة")).expenseCats)
        assertEquals(emptyList<String>(), ClinicSettings.from(null).expenseCats)
        assertEquals(emptyList<String>(), ClinicSettings.from(mapOf("expenseCats" to null)).expenseCats)
    }

    @Test
    fun `overdueDays comes from settings first, then the top level`() {
        assertEquals(15L, ClinicSettings.from(mapOf("settings" to mapOf("overdueDays" to 15))).overdueDays)
        assertEquals(7L, ClinicSettings.from(mapOf("overdueDays" to 7)).overdueDays)
        assertEquals(7L, ClinicSettings.from(
            mapOf("settings" to mapOf("overdueDays" to 7), "overdueDays" to 30)
        ).overdueDays)
    }

    @Test
    fun `a missing or silly overdueDays leaves the old value alone`() {
        // null معناها «ماتغيّرش اللي عندك»، مش «صفر».
        assertNull(ClinicSettings.from(mapOf("name" to "x")).overdueDays)
        assertNull(ClinicSettings.from(mapOf("settings" to mapOf("overdueDays" to 0))).overdueDays)
        assertNull(ClinicSettings.from(mapOf("overdueDays" to -3)).overdueDays)
    }

    @Test
    fun `the supply template falls back to the nested settings field`() {
        assertEquals("قالب", ClinicSettings.from(mapOf("supplyTemplate" to "قالب")).supplyTemplate)
        assertEquals("مخزن", ClinicSettings.from(
            mapOf("settings" to mapOf("supplyTemplate" to "مخزن"))
        ).supplyTemplate)
    }
}

package com.drbadr.myclinic

import com.drbadr.myclinic.core.Drug
import com.drbadr.myclinic.core.drugPickerView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * P27 — سطر «+ إضافة «...» لقائمة الأدوية» في الروشتة.
 *
 * العطل اللي التستر شافه: «الصف بيتعرض، والدوا مابيوصلش». السبب إن القايمة كانت
 * بتتقري من المستودع من غير أي حالة Compose بتتقرا معاها، فالإضافة بتتم في السحابة
 * والشاشة مابتتعملش من جديد — السطر بيفضل معروض والدوا ما بيظهرش.
 *
 * الفحص هنا بيقيس الحكم نفسه اللي الشاشة بتقراه ([drugPickerView]): امتى يتعرض
 * سطر الإضافة، وامتى يختفي، وهل الدوا الجديد بيظهر في القايمة اللي بتترسم.
 */
class DrugPickerTest {

    private fun drug(name: String, dose: String = "") = Drug(id = "dr-" + name, name = name, dose = dose)

    @Test
    fun the_add_row_is_offered_for_a_name_that_is_not_saved() {
        val view = drugPickerView(listOf(drug("Augmentin 1g")), "أوجمنتين")
        assertTrue("الدوا مش في القايمة → السطر يتعرض", view.offerAdd)
        assertEquals("مفيش دواء مطابق", 0, view.found.size)
    }

    /**
     * الحالة اللي كانت بتكسر: بعد الإضافة القايمة بتبقى فيها الدوا، فالسطر لازم
     * يختفي والدوا يظهر. قبل الإصلاح القايمة على الشاشة كانت بتفضل نسخة قديمة،
     * فالسطر يفضل معروض والدوا ما يظهرش.
     */
    @Test
    fun the_add_row_disappears_and_the_drug_shows_once_it_lands() {
        val before = drugPickerView(emptyList(), "أوجمنتين")
        assertTrue(before.offerAdd)

        // ده اللي المستودع بيرجّعه بعد الإضافة (القراية التانية بعد الكتابة).
        val after = drugPickerView(listOf(drug("أوجمنتين", "قرص كل 8 ساعات")), "أوجمنتين")
        assertFalse("الدوا بقى موجود → ممنوع سطر الإضافة", after.offerAdd)
        assertEquals("الدوا لازم يظهر في القايمة اللي بتترسم", 1, after.found.size)
        assertEquals("قرص كل 8 ساعات", after.found[0].dose)
    }

    @Test
    fun the_same_drug_with_another_hamza_does_not_offer_add() {
        // «أوجمنتين» و«اوجمنتين» دوا واحد — سطر الإضافة كان بيظهر جنبه لو الفرق همزة.
        val view = drugPickerView(listOf(drug("أوجمنتين")), "اوجمنتين")
        assertFalse(view.offerAdd)
        assertEquals(1, view.found.size)
    }

    @Test
    fun a_blank_query_never_offers_add() {
        val view = drugPickerView(listOf(drug("Augmentin 1g")), "   ")
        assertFalse("خانة فاضية = مفيش سطر إضافة", view.offerAdd)
        assertEquals("الخانة الفاضية بتعرض القايمة كلها", 1, view.found.size)
        assertEquals("", view.typed)
    }

    @Test
    fun the_picker_still_filters_by_any_part_of_the_name() {
        val all = listOf(drug("Augmentin 1g"), drug("Panadol"), drug("أوجمنتين 625"), drug("أوجمنتين 1g"))
        assertEquals(
            "«اوجمنتين» بلا همزة بيلاقي الاتنين المكتوبين بهمزة",
            2,
            drugPickerView(all, "اوجمنتين").found.size
        )
        assertEquals("مطابقة بالحروف اللاتينية زي ما هي", 1, drugPickerView(all, "pana").found.size)
        assertEquals("الخانة الفاضية = كل القايمة", 4, drugPickerView(all, "").found.size)
    }
}

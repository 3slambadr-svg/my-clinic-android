package com.drbadr.myclinic

import com.drbadr.myclinic.core.ExpenseCats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * أنواع المصروفات: القايمة الثابتة، واللي الدكتور ضافه، والنوع اللي اتشال.
 *
 * الشرط اللي الدكتور طلبه (SPEC 4.7): «أنواع المصروفات تتضاف بـ+»، والأنواع اللي
 * ضافها هو بس هي اللي بتنشال، والمصروفات المسجلة بالنوع ده مابتتأثرش.
 *
 * والتست ده بيقيس الحالتين اللي كانوا بيغلطوا في التطبيق قبل الإصلاح:
 *  - مصروف نوعه اتشال من القايمة → الحوار ماكانش بيعرض نوعه خالص.
 *  - مصروف نوعه فاضي → الحفظ كان بيحوّله لأول نوع في القايمة («خامات ومستلزمات»)
 *    بدل «أخرى» اللي في الصفحة.
 */
class ExpenseCatsTest {

    /** نفس `EXPENSE_CATS` في الصفحة (app.js:2437) — بالحرف وبالترتيب. */
    private val pageFixed = listOf(
        "خامات ومستلزمات", "رواتب", "إيجار", "كهربا ومياه",
        "صيانة أجهزة", "إنترنت وتليفون", "مواصلات", "أخرى"
    )

    @Test
    fun `the eight fixed types are the eight on the page, in the same order`() {
        assertEquals(pageFixed, ExpenseCats.FIXED)
    }

    @Test
    fun `the fixed eight come first and the added ones after them`() {
        val shown = ExpenseCats.shown(listOf("أدوات تعقيم", "سفر"))
        assertEquals(pageFixed + listOf("أدوات تعقيم", "سفر"), shown)
    }

    @Test
    fun `what is stored drops blanks, duplicates and the fixed names`() {
        val stored = ExpenseCats.stored(
            listOf("  أدوات تعقيم ", "أدوات تعقيم", "", "   ", "رواتب", "سفر")
        )
        // الثابتة مش بتتحفظ على المستند: موجودة في الكود على كل الأجهزة.
        assertEquals(listOf("أدوات تعقيم", "سفر"), stored)
    }

    @Test
    fun `a type that was deleted still shows in the dialog and stays on its expense`() {
        // الدكتور ضاف «أدوات تعقيم»، سجّل مصروف عليها، وبعدين شالها من القايمة.
        val customAfterDelete = emptyList<String>()
        val chips = ExpenseCats.forEditing(customAfterDelete, "أدوات تعقيم")
        assertTrue("النوع اللي اتشال لازم يفضل في حوار المصروف", "أدوات تعقيم" in chips)
        assertEquals("ولازم يفضل آخر واحد، مش يتخلط بالثابتة", "أدوات تعقيم", chips.last())
        // والحفظ مابيغيّرش النوع
        assertEquals("أدوات تعقيم", ExpenseCats.forSaving("أدوات تعقيم"))
        // ومابيتكررش لو النوع لسه موجود في القايمة
        assertEquals(1, ExpenseCats.forEditing(listOf("أدوات تعقيم"), "أدوات تعقيم").count { it == "أدوات تعقيم" })
    }

    @Test
    fun `a blank type is other, not the first type in the list`() {
        assertEquals(ExpenseCats.OTHER, ExpenseCats.forSaving(""))
        assertEquals(ExpenseCats.OTHER, ExpenseCats.forSaving("   "))
        // العيب القديم: `cats.firstOrNull()` كان بيحوّل الفاضي لـ«خامات ومستلزمات».
        assertFalse(ExpenseCats.forSaving("") == ExpenseCats.FIXED.first())
        assertEquals("أخرى", ExpenseCats.OTHER)
    }

    @Test
    fun `a blank type does not add a blank chip`() {
        assertEquals(pageFixed, ExpenseCats.forEditing(emptyList(), ""))
        assertEquals(pageFixed, ExpenseCats.forEditing(emptyList(), "   "))
    }

    @Test
    fun `a type that is already fixed is not added twice as a chip`() {
        val chips = ExpenseCats.forEditing(listOf("سفر"), "رواتب")
        assertEquals(pageFixed + listOf("سفر"), chips)
    }
}

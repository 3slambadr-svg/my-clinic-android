package com.drbadr.myclinic

import com.drbadr.myclinic.core.Drug
import com.drbadr.myclinic.core.drugsAlphabetical
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * ترتيب قايمة الأدوية (SPEC 4.9): أبجدي، مش ترتيب المستندات.
 *
 * المستودع بيرجّع `dr_dg1, dr_dg10, dr_dg11, dr_dg2…` — يعني «Augmentin» ممكن تبقى
 * تحت 40 دوا. الفحص ده بيمسك الترتيب من الدالة اللي الشاشة بتنادي عليها، مش من الشاشة.
 */
class DrugsOrderTest {

    private fun d(id: String, name: String) = Drug(id = id, name = name)

    @Test
    fun theListIsAlphabeticalNotDocumentOrder() {
        val stored = listOf(
            d("dr_dg1", "Panadol Extra"),
            d("dr_dg10", "augmentin 1g"),
            d("dr_dg11", "Brufen 600mg"),
            d("dr_dg2", "Flagyl 500mg")
        )
        assertEquals(
            listOf("augmentin 1g", "Brufen 600mg", "Flagyl 500mg", "Panadol Extra"),
            drugsAlphabetical(stored).map { it.name }
        )
    }

    @Test
    fun arabicNamesSortInArabicLetterOrder() {
        val stored = listOf(d("1", "فيتامين سي"), d("2", "أوجمنتين"), d("3", "بانادول"))
        assertEquals(
            listOf("أوجمنتين", "بانادول", "فيتامين سي"),
            drugsAlphabetical(stored).map { it.name }
        )
    }

    @Test
    fun spacesAroundTheNameDoNotMoveTheRow() {
        val stored = listOf(d("1", "  Zithromax  "), d("2", "Augmentin"))
        assertEquals(
            listOf("Augmentin", "Zithromax"),
            drugsAlphabetical(stored).map { it.name.trim() }
        )
    }

    @Test
    fun theSameNameKeepsItsOrder() {
        // ترتيب مستقر: الدواين اللي اسمهم واحد مايتبادلوش بين رسمة ورسمة.
        // Brufen الأول لأنه أبجديًا قبل flagyl، وبعديه a قبل b لأن الترتيب مستقر.
        val stored = listOf(d("a", "Flagyl"), d("b", "flagyl"), d("c", "Brufen"))
        assertEquals(listOf("c", "a", "b"), drugsAlphabetical(stored).map { it.id })
    }
}

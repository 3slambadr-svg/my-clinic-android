package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.RxLine
import com.drbadr.myclinic.core.arabicKey
import com.drbadr.myclinic.core.drugPickerView
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.RxStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Instant

/**
 * P27 من غير شاشة: الرحلة كاملة على المستودع — إضافة دوا، قراية القايمة اللي
 * الشاشة بترسمها، مسحه، وإيه اللي بيفضل بعد ما تقفل الشاشة وتفتحها تاني.
 *
 * «تقفل وتفتح» هنا = `AppState` جديد فوق **نفس** المستودع: الجلسة بتتبدّل
 * (`RxStore.of` بيعمل store جديد) والمستودع هو اللي بيفضل. لو الدوا كان في الجلسة
 * كان هيختفي، ولو المستودع هو اللي بيملكه بيفضل.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RxDrugJourneyTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    private fun freshState() = AppState(demo = true, appContext = ctx())

    /** نفس اللي الشاشة بتعمله: تقرا القايمة من المستودع وتمرّرها على [drugPickerView]. */
    private fun shown(state: AppState, query: String) =
        drugPickerView(RxStore.of(state).medicines(state), query)

    @Test
    fun adding_a_drug_lands_in_the_repository_and_shows_in_the_picker() {
        val state = freshState()
        val store = RxStore.of(state)

        store.addMedicine(state, "أوجمنتين", "قرص كل 8 ساعات")

        val view = shown(state, "أوجمنتين")
        assertEquals("الدوا الجديد لازم يظهر في القايمة", 1, view.found.size)
        assertFalse("وسطر الإضافة يختفي", view.offerAdd)
        assertEquals("قرص كل 8 ساعات", view.found[0].dose)
        assertTrue(
            "والسجل في المستودع (مجموعة drugs) مش في ذاكرة الشاشة",
            state.repo.drugs().any { arabicKey(it.name) == arabicKey("أوجمنتين") }
        )
    }

    /**
     * دوسة تانية على السطر (أو قايمة قديمة على الشاشة) ممنوع تعمل دوا تاني:
     * كل دوسة كانت بتاخد معرّف جديد، فالدوا الواحد يبقى سطرين وسجلين.
     */
    @Test
    fun adding_the_same_name_twice_keeps_one_drug() {
        val state = freshState()
        val store = RxStore.of(state)

        store.addMedicine(state, "أوجمنتين", "قرص كل 8 ساعات")
        store.addMedicine(state, "اوجمنتين", "")

        val same = state.repo.drugs().filter { arabicKey(it.name) == arabicKey("أوجمنتين") }
        assertEquals("دوا واحد بالاسم ده، مش اتنين", 1, same.size)
        assertEquals("الجرعة اللي اتكتبت أول مرة مابتتمسحش", "قرص كل 8 ساعات", same[0].dose)
        assertEquals(1, shown(state, "أوجمنتين").found.size)
    }

    @Test
    fun the_drug_survives_closing_and_reopening_the_screen() {
        val state = freshState()
        RxStore.of(state).addMedicine(state, "أوجمنتين", "قرص كل 8 ساعات")

        // قفل الشاشة وفتحها تاني: جلسة جديدة، نفس المستودع.
        val reopened = AppState(demo = true, initialRepo = state.repo)
        val view = shown(reopened, "أوجمنتين")
        assertEquals("الدوا بيفضل بعد إعادة الفتح", 1, view.found.size)
        assertFalse(view.offerAdd)
    }

    @Test
    fun deleting_removes_it_from_the_repository_and_it_does_not_come_back() {
        val state = freshState()
        val store = RxStore.of(state)
        store.addMedicine(state, "أوجمنتين", "قرص كل 8 ساعات")
        val saved = store.findMedicine(state, "أوجمنتين")
        assertNotNull(saved)

        val said = store.deleteMedicine(state, saved!!.id)

        assertTrue("الرسالة لازم تقول الحقيقة: ${said.state}", said.state != com.drbadr.myclinic.core.WriteState.FAILED)
        assertNull(
            "الدوا الممسوح ممنوع يرجع من المستودع",
            state.repo.drugs().firstOrNull { it.id == saved.id }
        )
        val reopened = AppState(demo = true, initialRepo = state.repo)
        assertEquals("ولا بعد إعادة فتح الشاشة", 0, shown(reopened, "أوجمنتين").found.size)
        assertTrue("والسطر بيرجع يتعرض لأن الاسم مش في القايمة", shown(reopened, "أوجمنتين").offerAdd)
    }

    /**
     * حذف سطر دوا من الروشتة نفسها: اللي بيتحفظ هو السطور اللي فاضلة بس،
     * والسجل واحد (نفس المعرّف) مش سجل جديد.
     */
    @Test
    fun a_removed_line_does_not_come_back_when_the_prescription_is_saved_again() {
        val state = freshState()
        val store = RxStore.of(state)
        val two = Prescription(
            id = "rx-9", patientId = "p1", patientName = "أحمد محمود",
            at = Instant.parse("2026-12-27T09:00:00Z"),
            lines = listOf(RxLine("Augmentin 1g", "قرص كل 12 ساعة"), RxLine("Panadol", "قرص عند اللزوم"))
        )
        store.add(state, two, "")

        // الدكتور مسح السطر التاني وحفظ تاني.
        store.add(state, two.copy(lines = two.lines.dropLast(1)), "")

        val saved = state.repo.prescriptions().filter { it.id == "rx-9" }
        assertEquals("سجل واحد مش اتنين", 1, saved.size)
        assertEquals("السطر الممسوح مابيرجعش", 1, saved[0].lines.size)
        assertEquals("Augmentin 1g", saved[0].lines[0].drugEn)
    }
}

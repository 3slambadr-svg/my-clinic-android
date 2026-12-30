package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.ui.ScrollMemory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * ملف المريض: **إزاحة مريض ماتتنقلش لمريض تاني**.
 *
 * اللي كان بيحصل: شاشة ملف المريض كان ليها مفتاح واحد (`patientscreen:3`) لكل المرضى.
 * الدكتور يزحلق لتحت في ملف «أ»، يرجع للمرضى، يفتح ملف «ب» — و«ب» بيفتح على نفس
 * الإزاحة، فاسم «ب» وزرار «مسح الملف بالكامل» فوق بره الشاشة ولازم يزحلق لفوق.
 * مقاس من artifact الران 52690059211 (C09r2): الشاشة فتحت والهيدر كله غايب.
 *
 * الإصلاح: المفتاح فيه معرّف المريض ([ScrollMemory.keyFor])، وكل ملف بيبدأ من أوله.
 * الرجوع **لنفس** المريض لسه بيرجّع مكانه — ده الغرض الأصلي من الذاكرة.
 *
 * اللي هنا: منطق المفاتيح والإزاحة. اللي مش هنا: إن الشاشة بترسم من فوق فعلًا —
 * ده محتاج لين أجهزة.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class PatientScrollKeyTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    private fun prefs() = ctx().getSharedPreferences("clinic", Context.MODE_PRIVATE)

    private fun key(id: String?) = ScrollMemory.keyFor("patientscreen:3", id)

    @Before
    fun reset() {
        ScrollMemory.bind(ctx(), null)
        ScrollMemory.forgetInProcessState()
    }

    /** مفتاحين لمريضين مختلفين = إزاحتين مختلفتين، مش واحدة. */
    @Test
    fun twoPatientsDoNotShareOneOffset() {
        assertNotEquals(key("p-ahmed"), key("p-mona"))
    }

    /**
     * السيناريو اللي الدكتور طلبه: أ → سكرول لتحت → رجوع → ب → الشاشة من فوق.
     */
    @Test
    fun aNewPatientFileStartsAtTheTop() {
        ScrollMemory.bind(ctx(), "uid-doctor")

        // ملف «أ»: الدكتور زحلق لتحت.
        ScrollMemory.put(key("p-ahmed"), 900)
        assertEquals(900, ScrollMemory.recall(key("p-ahmed")))

        // ملف «ب» أول مرة: مفيش إزاحة، يعني الشاشة من فوق.
        assertEquals(0, ScrollMemory.recall(key("p-mona")))
    }

    /** الرجوع لنفس المريض بيرجّع مكانه — الغرض الأصلي مالوش لازمة يتكسر. */
    @Test
    fun goingBackToTheSamePatientKeepsThePlace() {
        ScrollMemory.bind(ctx(), "uid-doctor")
        ScrollMemory.put(key("p-ahmed"), 640)

        assertEquals(640, ScrollMemory.recall(key("p-ahmed")))
    }

    /** والعملية اتقتلت واتفتحت من اللانشر: «ب» لسه من فوق، «أ» لسه في مكانه. */
    @Test
    fun afterAFullRestartTheNewPatientIsStillAtTheTop() {
        ScrollMemory.bind(ctx(), "uid-doctor")
        ScrollMemory.put(key("p-ahmed"), 900)

        ScrollMemory.forgetInProcessState()
        ScrollMemory.bind(ctx(), "uid-doctor")

        assertEquals(0, ScrollMemory.recall(key("p-mona")))
        assertEquals(900, ScrollMemory.recall(key("p-ahmed")))
    }

    /** المفتاح الأساسي محفوظ زي ما هو، فمفيش شاشة بتفقد ذاكرتها بسبب التغيير. */
    @Test
    fun aMissingIdFallsBackToThePlainKey() {
        assertEquals("patientscreen:3", key(null))
        assertEquals("patientscreen:3", key(""))
        assertEquals("patientscreen:3", key("   "))
        assertEquals("patientscreen:3@p-ahmed", key("p-ahmed"))
    }

    /** إزاحة «أ» على الجهاز بتتكتب بمفتاحه هو، مش بمفتاح الشاشة القديم. */
    @Test
    fun theDiskRowIsPerPatient() {
        ScrollMemory.bind(ctx(), "uid-doctor")
        ScrollMemory.put(key("p-ahmed"), 900)

        assertEquals("uid-doctor|900", prefs().getString("scroll:patientscreen:3@p-ahmed", null))
        assertEquals(null, prefs().getString("scroll:patientscreen:3", null))
    }

    /** الروشتة: كل روشتة بتبدأ من أولها — مش على إزاحة الروشتة اللي قبلها. */
    @Test
    fun aNewPrescriptionStartsAtTheTop() {
        ScrollMemory.bind(ctx(), "uid-doctor")
        val a = ScrollMemory.keyFor("prescriptionview:1", "rx-ahmed-1")
        val b = ScrollMemory.keyFor("prescriptionview:1", "rx-mona-1")

        ScrollMemory.put(a, 1200)

        assertEquals(1200, ScrollMemory.recall(a))
        assertEquals(0, ScrollMemory.recall(b))
    }

    /** تابات ملف المريض: تمرير أفقي لمريض ماتنقلش لمريض تاني. */
    @Test
    fun thePatientTabsDoNotShareOneOffset() {
        ScrollMemory.bind(ctx(), "uid-doctor")
        val a = ScrollMemory.keyFor("patienttabs:1", "p-ahmed")
        val b = ScrollMemory.keyFor("patienttabs:1", "p-mona")

        ScrollMemory.put(a, 220)

        assertEquals(220, ScrollMemory.recall(a))
        assertEquals(0, ScrollMemory.recall(b))
    }

    /** والشاشات التانية اللي مالهاش عنصر متغيّر سايبة زي ما هي. */
    @Test
    fun aScreenWithNoItemKeepsItsPlainKey() {
        assertEquals("screens:1", ScrollMemory.keyFor("screens:1", null))
        assertEquals("paymentsscreen:1", ScrollMemory.keyFor("paymentsscreen:1", ""))
    }
}

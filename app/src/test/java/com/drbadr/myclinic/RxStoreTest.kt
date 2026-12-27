package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.RxLine
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.RxStore
import org.junit.Assert.assertEquals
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
 * مسار حفظ الروشتة وحذفها وقايمة الأدوية — الطبقة اللي كان فيها العطل مش الشكل.
 *
 * **الحفظ:** كان `RxStore.add` بيحط الروشتة في ليستة الجلسة (`added`) **وكمان** في
 * المستودع، والقايمة بتجمع الاتنين: نفس المعرّف مرتين، و`LazyColumn(key = it.id)`
 * بيرمي `IllegalArgumentException` والتطبيق بيقفل بعد «حفظ الروشتة». الفحص هنا
 * بيقيس اللي بيخلي الـ`LazyColumn` يعيش: المعرّفات في قايمة الشاشة فريدة، والسجل
 * واحد في المستودع.
 *
 * **الحذف:** كان بيشيل من ليستة الجلسة بس، والسجل بيرجع في أول تحميل. الفحص بيقيس
 * إنه اتشال من المستودع نفسه — وده اللي تاب الروشتات في ملف المريض بيقرا منه.
 *
 * **الأدوية:** كانت ليستة في الذاكرة، مفيش قارئ ولا كاتب لمجموعة `drugs`. الفحص
 * بيقيس إن الإضافة بقت تروح للمستودع، والمطابقة بتتجاهل الهمزة (نفس تطبيع البحث).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RxStoreTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    private fun rx(id: String, name: String = "أحمد محمود") = Prescription(
        id = id,
        patientId = "p1",
        patientName = name,
        at = Instant.parse("2026-12-27T09:00:00Z"),
        lines = listOf(RxLine("Augmentin 1g", "قرص كل 12 ساعة")),
        notes = "بعد الأكل"
    )

    @Test
    fun savingLeavesOneRowPerPrescription() {
        val state = AppState(demo = true, appContext = ctx())
        val store = RxStore.of(state)
        val p = rx("rx-1")

        store.add(state, p, p.notes)

        val mine = state.repo.prescriptions().filter { it.id == p.id }
        assertEquals("الروشتة لازم تبقى سجل واحد في المستودع، مش اتنين", 1, mine.size)
        // نفس شرط الـ LazyColumn: المفاتيح اللي بترسم لازم تكون فريدة، وإلا الشاشة بترمي.
        val keys = state.repo.prescriptions().map { it.id }
        assertEquals("مفتاحين زي بعض في القايمة = التطبيق بيقفل", keys.size, keys.toSet().size)
        assertEquals("الملاحظات بتتحفظ مع الروشتة", "بعد الأكل", mine.first().notes)
    }

    @Test
    fun deletingRemovesItFromTheRepositoryNotJustTheScreen() {
        val state = AppState(demo = true, appContext = ctx())
        val store = RxStore.of(state)
        store.add(state, rx("rx-2"), "ملاحظة")

        val said = store.delete(state, "rx-2")

        assertTrue("الرسالة لازم تقول الحقيقة: $said", said.contains("اتمسحت"))
        assertNull(
            "الروشتة اللي اتمسحت ممنوع ترجع من المستودع (وهو اللي ملف المريض بيقرا منه)",
            state.repo.prescriptions().firstOrNull { it.id == "rx-2" }
        )
    }

    @Test
    fun drugsLiveInTheRepositoryAndMatchWithoutHamza() {
        val state = AppState(demo = true, appContext = ctx())
        val store = RxStore.of(state)

        store.addMedicine(state, "أوجمنتين", "قرص كل 8 ساعات")

        val saved = store.findMedicine(state, "اوجمنتين")
        assertNotNull("الدوا اللي اتضاف لازم يتلاقى بالهمزة وبغيرها", saved)
        assertEquals("قرص كل 8 ساعات", saved!!.dose)
        assertTrue(
            "قايمة الأدوية لازم تيجي من المستودع (مجموعة drugs) مش من ذاكرة الشاشة",
            state.repo.drugs().any { it.name == "أوجمنتين" }
        )

        store.deleteMedicine(state, saved.id)
        assertNull(
            "الدوا الممسوح ممنوع يرجع",
            state.repo.drugs().firstOrNull { it.id == saved.id }
        )
    }
}

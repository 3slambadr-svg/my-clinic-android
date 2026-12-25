package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.WriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * «تعديل البيانات»: بيعدّل الملف اللي موجود، ومابيعملش ملف تاني.
 * الإضافة بنفس الاسم كانت بتقسّم الزيارات والفلوس على مريضين.
 */
class UpdatePatientTest {

    private fun demo() = DemoRepo(LocalDate.of(2026, 12, 24), canBrowsePatients = true)

    @Test
    fun editingAPatientReplacesTheSameRecord() {
        val repo = demo()
        val before = repo.patients().size
        val old = repo.patient("p1")!!
        val edited = old.copy(name = "أحمد محمود علي", phone = "01111111111", address = "دمنهور", note = "حساسية")
        val receipt = repo.updatePatient(edited)
        assertEquals(WriteState.QUEUED, receipt.state)
        assertEquals("مفيش مريض جديد", before, repo.patients().size)
        val after = repo.patient("p1")!!
        assertEquals("أحمد محمود علي", after.name)
        assertEquals("01111111111", after.phone)
        assertEquals("دمنهور", after.address)
        assertEquals("حساسية", after.note)
        assertEquals("تاريخ الفتح مابيتغيرش", old.createdAt, after.createdAt)
    }

    @Test
    fun thePatientsMoneySurvivesTheEdit() {
        val repo = demo()
        val balanceBefore = repo.balance("p1")
        repo.updatePatient(repo.patient("p1")!!.copy(name = "اسم تاني"))
        assertEquals(balanceBefore, repo.balance("p1"), 0.001)
    }

    @Test
    fun editingAPatientThatIsNotThereFailsInsteadOfCreatingOne() {
        val repo = demo()
        val before = repo.patients().size
        val receipt = repo.updatePatient(Patient("nope", "حد مش موجود", "01000000000"))
        assertEquals(WriteState.FAILED, receipt.state)
        assertEquals(before, repo.patients().size)
        assertTrue(repo.patient("nope") == null)
    }
}

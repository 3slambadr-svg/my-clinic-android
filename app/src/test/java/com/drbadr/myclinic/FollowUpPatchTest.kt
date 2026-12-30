package com.drbadr.myclinic

import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.FollowUpWrite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * المتابعة بتتكتب **بحقول محددة**، مش بنسخة الجهاز كلها.
 *
 * العيب (الدكتور ٣٠/١٢): جهاز بنسخة قديمة كان بيرجّع تاريخ قديم و`done = false` فوق
 * اللي على السحابة، فسجل «ايه سعد» رجع 18/12. اللي هنا: الحقول اللي **اتغيّرت فعلاً**
 * هي اللي بتتكتب؛ الباقي مابيتلمسش.
 */
class FollowUpPatchTest {

    private val today = LocalDate.of(2026, 12, 30)
    private val old = LocalDate.of(2026, 12, 18)
    private val now = Instant.parse("2026-12-30T10:00:00Z").toString()

    private fun fu(
        due: LocalDate = today,
        done: Boolean = false,
        note: String = "",
        rollCount: Int = 0,
        prevDate: LocalDate? = null
    ) = FollowUp(
        id = "f1", patientId = "p1", patientName = "ايه سعد", due = due,
        note = note, done = done, rollCount = rollCount, prevDate = prevDate
    )

    /** مفيش تغيير: مفيش ولا حقل بيانات بيتكتب — بس وقت التعديل ومين عدّل. */
    @Test
    fun anUnchangedFollowUpWritesNoDataFields() {
        val base = fu(due = today, prevDate = old)
        val next = base.copy()
        val intended = FollowUpWrite.changed(base, next, "uid-doc", now)

        assertFalse("مفيش تغيير حقيقي", FollowUpWrite.hasRealChange(intended))
        assertEquals(setOf("updatedBy", "updatedAt"), intended.keys)
        assertNull("التاريخ القديم مايتكتبش", intended["date"])
        assertNull("rollCount مايتكتبش", intended["rollCount"])
        assertNull("prevDate مايتكتبش", intended["prevDate"])
    }

    /** التاريخ القديم على جهاز قديم مايرجعش فوق السحابة لو الجهاز ماغيّرش التاريخ. */
    @Test
    fun aStaleDeviceDoesNotCarryTheOldDateBack() {
        // الجهاز شايف 18/12، والسحابة بقت 30/12 — الجهاز بس بيعلّم «حضر».
        val base = fu(due = old)
        val next = base.copy(done = true, closedAt = "2026-12-30T10:00:00Z")
        val intended = FollowUpWrite.changed(base, next, "uid-doc", now)

        assertTrue(FollowUpWrite.hasRealChange(intended))
        assertEquals(true, intended["done"])
        assertNull("تاريخ الجهاز القديم مش جزء من الكتابة", intended["date"])
    }

    /** اللي اتغيّر فعلاً بيتكتب، وبالقيمة الجديدة. */
    @Test
    fun aRealEditWritesOnlyTheFieldsThatMoved() {
        val base = fu(due = today, note = "")
        val next = base.copy(due = LocalDate.of(2027, 1, 5), note = "يجي بدري")
        val intended = FollowUpWrite.changed(base, next, "uid-doc", now)

        assertEquals("2027-01-05", intended["date"])
        assertEquals("يجي بدري", intended["note"])
        assertNull("done ماتغيّرش", intended["done"])
        assertNull("rollCount ماتغيّرش", intended["rollCount"])
    }

    /** أساس المقارنة: قيم الجهاز في نفس الحقول بس. */
    @Test
    fun theBaseCarriesOnlyTheFieldsWeAreAboutToWrite() {
        val base = fu(due = old, rollCount = 2)
        val keys = setOf("date", "rollCount")
        val values = FollowUpWrite.baseOf(base, keys)

        assertEquals(setOf("date", "rollCount"), values.keys)
        assertEquals("2026-12-18", values["date"])
        assertEquals(2, values["rollCount"])
    }

    /** الإنشاء بيكتب كل الحقول — مفيش نسخة قبلها. */
    @Test
    fun aNewFollowUpCarriesEveryField() {
        val fields = FollowUpWrite.fields(fu(), "uid-doc", now)
        for (k in listOf("patientId", "patientName", "date", "note", "done", "cancelled",
            "missedCount", "rollCount", "origDate", "rollFrom", "rolledAt", "bookingId",
            "closedAt", "lastAction", "lastActionAt", "missedOn", "prevDate", "updatedBy", "updatedAt")) {
            assertTrue("ناقص $k", fields.containsKey(k))
        }
    }
}

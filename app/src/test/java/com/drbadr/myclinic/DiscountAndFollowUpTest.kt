package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.WriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * الخصم والمتابعة وتعديل فلوس الزيارة — على النسخة التجريبية، من غير Firebase.
 *
 * اللي بيتثبت هنا هو اللي الشاشة بتعتمد عليه: الخصم بينزل الرصيد وبيرجع بترتيب الصفحة
 * (تاريخ ثم وقت إنشاء)، ومسحه بيرجّع الرصيد، وتعديل الزيارة **بيستبدل** مش بيضيف،
 * والمتابعة بتتحفظ بدورتها.
 */
class DiscountAndFollowUpTest {

    private fun demo() = DemoRepo(LocalDate.of(2026, 12, 24), canBrowsePatients = true)

    @Test
    fun aDiscountLowersTheBalanceAndKeepsThePagesOrder() {
        val repo = demo()
        val before = repo.balance("p1")
        val receipt = repo.addDiscount(
            Discount("d1", "p1", 50.0, "2026-12-24", "خصم", "2026-12-24T10:00:00Z")
        )
        assertEquals(WriteState.QUEUED, receipt.state)
        assertEquals("الخصم بينزل الرصيد", before - 50.0, repo.balance("p1"), 0.001)

        repo.addDiscount(Discount("d2", "p1", 25.0, "2026-12-20", "", "2026-12-20T09:00:00Z"))
        val dates = repo.discountsOf("p1").map { it.date }
        assertEquals("ترتيب الصفحة: الأقدم الأول", listOf("2026-12-20", "2026-12-24"), dates)
    }

    @Test
    fun deletingADiscountPutsTheBalanceBack() {
        val repo = demo()
        val before = repo.balance("p1")
        repo.addDiscount(Discount("d1", "p1", 50.0, "2026-12-24", "", ""))
        val receipt = repo.deleteDiscount("d1")
        assertEquals(WriteState.QUEUED, receipt.state)
        assertEquals(before, repo.balance("p1"), 0.001)
        assertTrue(repo.discountsOf("p1").isEmpty())
    }

    @Test
    fun deletingADiscountThatIsNotThereFailsInsteadOfPretending() {
        val repo = demo()
        assertEquals(WriteState.FAILED, repo.deleteDiscount("nope").state)
    }

    @Test
    fun editingAVisitPriceReplacesItInsteadOfAddingOne() {
        val repo = demo()
        val countBefore = repo.visitsOf("p1").size
        val balanceBefore = repo.balance("p1")
        val receipt = repo.setVisitPrice("v1", 500.0, 0.0)
        assertEquals(WriteState.QUEUED, receipt.state)
        assertEquals("التعديل مش بيضيف زيارة", countBefore, repo.visitsOf("p1").size)
        assertEquals(balanceBefore + 100.0, repo.balance("p1"), 0.001)
    }

    @Test
    fun editingAVisitThatIsNotThereFails() {
        val repo = demo()
        assertEquals(WriteState.FAILED, repo.setVisitPrice("nope", 100.0, 0.0).state)
    }

    @Test
    fun aFollowUpIsWrittenWithItsInterval() {
        val repo = demo()
        val due = LocalDate.of(2026, 12, 31)
        val receipt = repo.addFollowUp(
            FollowUp("f9", "p1", "أحمد محمود", due, "مراجعة", everyDays = 7)
        )
        assertEquals(WriteState.QUEUED, receipt.state)
        val saved = repo.followUps().firstOrNull { it.id == "f9" }
        assertTrue("المتابعة لازم تتحفظ", saved != null)
        assertEquals(due, saved!!.due)
        assertEquals("الدورة لازم تفضل معاها", 7, saved.everyDays)
    }
}

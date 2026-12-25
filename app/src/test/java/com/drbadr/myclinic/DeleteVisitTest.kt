package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.WriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * مسح زيارة: الصفحة القديمة بتسأل الدكتور سؤالين (`deleteVisitModal`، app.js:3638-3658) —
 * «امسح الزيارة والدفعات» ولا «امسح الزيارة واسيب الدفعات». الاتنين لازم يسيبوا حساب
 * المريض صح: الأول بيشيل الزيارة والفلوس اللي عليها، والتاني بيشيل الزيارة بس وبيسيب
 * الفلوس في الحساب من غير ما تفضل مربوطة بزيارة ممسوحة.
 *
 * الاختبار ده بيقيس الرقم اللي الدكتور بيشوفه (الرصيد) مش بس الليستات، لأن الغلطة اللي
 * بتوجع هنا هي غلطة حساب: زيارة اتشالت ودفعتها فضلت معلّقة، أو العكس.
 */
class DeleteVisitTest {

    private fun repoWithVisitAndPayment(): DemoRepo {
        val repo = DemoRepo(LocalDate.of(2026, 12, 25))
        val at = Instant.now()
        // زيارة 400 ودفعة 150 عليها: الرصيد بيزيد 400 وينقص 150
        repo.addVisit(
            Visit("vtest", "p1", at, listOf(VisitLine("s2", "حشو", 400.0)), priceOverride = 400.0)
        )
        repo.addPayment(
            Payment("paytest", "p1", 150.0, PayMethod.CASH, at, "test", visitId = "vtest")
        )
        return repo
    }

    @Test
    fun deleting_the_visit_takes_its_payments() {
        val repo = repoWithVisitAndPayment()
        val before = repo.balance("p1")
        assertEquals("the fixture must be worth 450 on the account", 450.0, before, 0.001)

        val receipt = repo.deleteVisit("vtest", withPayments = true)

        assertEquals(WriteState.QUEUED, receipt.state)
        assertTrue(
            "the visit must be gone",
            repo.visitsOf("p1").none { it.id == "vtest" }
        )
        assertTrue(
            "the payment that paid it must be gone with it",
            repo.paymentsOf("p1").none { it.id == "paytest" }
        )
        // 400 زيارة و150 دفعة اتشالوا مع بعض: الرصيد بينزل 250، مش 400 ومش 150
        assertEquals(200.0, repo.balance("p1"), 0.001)
    }

    @Test
    fun keeping_the_payments_leaves_the_money_on_the_account() {
        val repo = repoWithVisitAndPayment()

        val receipt = repo.deleteVisit("vtest", withPayments = false)

        assertEquals(WriteState.QUEUED, receipt.state)
        assertTrue("the visit must be gone", repo.visitsOf("p1").none { it.id == "vtest" })
        val kept = repo.paymentsOf("p1").firstOrNull { it.id == "paytest" }
        assertTrue("the payment must stay on the account", kept != null)
        assertEquals(
            "a payment may not point at a visit that no longer exists",
            "", kept!!.visitId
        )
        // الزيارة بس اللي اتشالت: الرصيد بينزل 400، والدفعة 150 لسه محسوبة
        assertEquals(50.0, repo.balance("p1"), 0.001)
    }

    @Test
    fun deleting_a_visit_that_is_not_there_fails_instead_of_pretending() {
        val repo = DemoRepo(LocalDate.of(2026, 12, 25))
        val receipt = repo.deleteVisit("nope", withPayments = true)
        assertEquals(
            "a repository that deleted nothing must say so",
            WriteState.FAILED, receipt.state
        )
    }
}

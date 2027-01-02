package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.SnapshotRepo
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/**
 * **الملخص الواحد لازم يقول نفس أرقام الدوال القديمة بالحرف** (٢/١).
 *
 * الشاشات بقت تقرا من `Money.summary` بدل `totalDebt` · `collectedOn` ·
 * `collectedThisMonth` · `debtInFollowUp` · `overdueRows` · `rows`. الاختبار ده هو
 * الإثبات إن الرقم اللي الدكتور بيشوفه ماتغيّرش، وإن `SnapshotRepo` (اللي بيشتغل
 * على ثريد تاني) بيقرا نفس الحاجة.
 */
class MoneySummaryTest {

    private val today: LocalDate = LocalDate.now()

    @Test
    fun summary_matches_the_functions_it_replaced() {
        val repo = DemoRepo(canBrowsePatients = true)
        val money = Money(repo)
        val s = money.summary(today)

        assertEquals(money.totalDebt(today), s.totalDebt)
        assertEquals(money.debtInFollowUp(today), s.debtInFollowUp)
        assertEquals(money.collectedOn(today), s.today)
        assertEquals(money.collectedThisMonth(today), s.month)
        assertEquals(money.overdueRows(today), s.overdue)
        assertEquals(money.rows(today), s.rows)
    }

    @Test
    fun snapshot_repo_reads_the_same_numbers() {
        val repo = DemoRepo(canBrowsePatients = true)
        val direct = Money(repo).summary(today)
        val snapshot = Money(SnapshotRepo(repo)).summary(today)
        assertEquals(direct, snapshot)
    }
}

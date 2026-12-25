package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Store
import com.drbadr.myclinic.core.WriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * دفعات الاستور والمستلزمات — القاعدة اللي الصفحة بتحفظها: الدفعة بتيجي مع مصروف
 * بتصنيف «خامات ومستلزمات»، ومسح الدفعة بيمسح مصروفها. مصروف بيفضل لوحده = مبلغ في
 * حساباته اتدفعش.
 */
class StoreWriterTest {

    private fun demo() = DemoRepo(LocalDate.of(2026, 12, 24), canBrowsePatients = true)

    @Test
    fun aStorePaymentWritesItsExpense() {
        val repo = demo()
        val expensesBefore = repo.expenses().size
        val receipt = repo.addStorePay("st1", 300.0, "2026-12-24", "قفازات")
        assertEquals(WriteState.QUEUED, receipt.state)

        val pays = repo.storePaysOf("st1")
        assertEquals(1, pays.size)
        assertEquals(300.0, pays[0].amount, 0.001)
        assertTrue("الدفعة لازم تشاور على مصروفها", pays[0].expenseId != null)

        val expenses = repo.expenses()
        assertEquals("مصروف واحد اتضاف", expensesBefore + 1, expenses.size)
        val exp = expenses.first { it.id == pays[0].expenseId }
        assertEquals(FirestoreRepo.SUPPLY_EXPENSE_CAT, exp.type)
        assertEquals(300.0, exp.amount, 0.001)
        assertTrue("المصروف بيقول اسم الاستور", exp.note.contains("استور النور"))
    }

    @Test
    fun deletingAStorePaymentTakesItsExpenseWithIt() {
        val repo = demo()
        val expensesBefore = repo.expenses().size
        val receipt = repo.addStorePay("st1", 300.0, "2026-12-24", "")
        val pay = repo.storePaysOf("st1").first()

        val deleted = repo.deleteStorePay(pay.id)
        assertEquals(WriteState.QUEUED, deleted.state)
        assertTrue(repo.storePaysOf("st1").isEmpty())
        assertEquals("المصروف بيمسح مع الدفعة", expensesBefore, repo.expenses().size)
        assertTrue(repo.expenses().none { it.id == pay.expenseId })
        assertEquals(WriteState.QUEUED, receipt.state)
    }

    @Test
    fun aPaymentForAnUnknownStoreFailsAndWritesNothing() {
        val repo = demo()
        val expensesBefore = repo.expenses().size
        assertEquals(WriteState.FAILED, repo.addStorePay("nope", 100.0, "", "").state)
        assertEquals(expensesBefore, repo.expenses().size)
    }

    @Test
    fun aZeroPaymentIsRefused() {
        val repo = demo()
        assertEquals(WriteState.FAILED, repo.addStorePay("st1", 0.0, "", "").state)
    }

    @Test
    fun sendingTheOrderMarksTheItemOrdered() {
        val repo = demo()
        val item = repo.supplies().first()
        val at = Instant.parse("2026-12-24T10:00:00Z")
        assertEquals(WriteState.QUEUED, repo.markSupplyOrdered(item.id, at).state)
        val after = repo.supplies().first { it.id == item.id }
        assertEquals("ordered", after.status)
        assertEquals(at.toString(), after.orderedAt)
    }

    @Test
    fun movingAnItemToAnotherStoreSticks() {
        val repo = demo()
        val item = repo.supplies().first()
        assertEquals(WriteState.QUEUED, repo.setSupplyStore(item.id, "st2").state)
        assertEquals("st2", repo.supplies().first { it.id == item.id }.storeId)
    }

    @Test
    fun aStoreIsWrittenAndReadBack() {
        val repo = demo()
        assertEquals(WriteState.QUEUED, repo.addStore(Store("st9", "استور تجريبي", "01000000019", 500.0)).state)
        assertTrue(repo.stores().any { it.id == "st9" })
    }
}

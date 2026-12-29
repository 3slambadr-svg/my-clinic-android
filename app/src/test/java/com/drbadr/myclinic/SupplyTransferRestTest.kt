package com.drbadr.myclinic

import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.ui.supplyTransferRest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * «نقل الباقي للمحل التاني»: اللي بيتنقل هو أصناف الاستور اللي حالتها مش «وصل» بس،
 * والأصناف اللي وصلت أو اللي في استور تاني أو اللي من غير استور مابيتلمسوش.
 */
class SupplyTransferRestTest {

    private fun item(id: String, store: String, status: String) =
        Supply(id = id, name = id, qty = 1, minQty = 0, storeId = store, status = status)

    @Test
    fun restIsEverythingNotArrivedInThatStore() {
        val items = listOf(
            item("a", "s1", "need"),
            item("b", "s1", "ordered"),
            item("c", "s1", "arrived"),
            item("d", "s2", "need"),
            item("e", "", "need")
        )
        assertEquals(listOf("a", "b"), supplyTransferRest(items, "s1").map { it.id })
        assertEquals(listOf("d"), supplyTransferRest(items, "s2").map { it.id })
    }

    @Test
    fun nothingToMoveWhenTheStoreHasOnlyArrivedItems() {
        assertEquals(0, supplyTransferRest(listOf(item("a", "s1", "arrived")), "s1").size)
    }

    @Test
    fun nothingToMoveForAStoreWithNoItems() {
        assertEquals(0, supplyTransferRest(listOf(item("a", "s1", "need")), "s9").size)
    }
}

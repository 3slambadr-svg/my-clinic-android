package com.drbadr.myclinic

import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.SupplyMove
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * النقل بإرادة (app.js:5461): الاستور بيتغيّر، الحالة بترجع «مطلوب»، تاريخ الإرسال
 * بيتفضّى، والاستور اللي اتساب بيتسجل في `movedFrom` مع وقت النقل.
 *
 * اللي بيتقفل هنا: صنف فضل شايل تاريخ إرسال قديم بعد ما رجع «مطلوب» عند استور تاني،
 * فالسطر بيقول «اتبعت 29/12» على صنف لسه ما اتبعتش للاستور الجديد.
 */
class SupplyMoveTest {

    private val item = Supply(
        id = "s1", name = "قفازات", qty = 2, minQty = 5, storeId = "st1",
        status = "ordered", orderedAt = "2026-12-29T09:00:00Z", note = "مقاس M"
    )

    @Test
    fun movingClearsTheSendDateAndRecordsWhereItCameFrom() {
        val after = SupplyMove.applied(item, "st2", "2026-12-29T11:00:00Z")
        assertEquals("st2", after.storeId)
        assertEquals("need", after.status)
        assertEquals("", after.orderedAt)
        assertEquals("st1", after.movedFrom)
        assertEquals("2026-12-29T11:00:00Z", after.movedAt)
    }

    @Test
    fun movingKeepsWhatTheItemIs() {
        val after = SupplyMove.applied(item, "st2", "2026-12-29T11:00:00Z")
        assertEquals("s1", after.id)
        assertEquals("قفازات", after.name)
        assertEquals(2, after.qty)
        assertEquals(5, after.minQty)
        assertEquals("مقاس M", after.note)
    }

    @Test
    fun theWrittenFieldsAreTheSameFiveThePageWrites() {
        assertEquals(
            mapOf(
                "storeId" to "st2",
                "status" to "need",
                "orderedAt" to "",
                "movedFrom" to "st1",
                "movedAt" to "2026-12-29T11:00:00Z"
            ),
            SupplyMove.fields("st2", "st1", "2026-12-29T11:00:00Z")
        )
    }

    @Test
    fun movingToNoStoreStillClearsTheSendDate() {
        val after = SupplyMove.applied(item, "", "2026-12-29T11:00:00Z")
        assertEquals("", after.storeId)
        assertEquals("", after.orderedAt)
        assertEquals("st1", after.movedFrom)
    }
}

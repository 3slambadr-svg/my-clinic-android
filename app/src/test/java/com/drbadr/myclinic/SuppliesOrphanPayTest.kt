package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.Store
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.SuppliesLocal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * دفعة استور لازم يفضل لها طريق بعد ما الاستور يتشال.
 *
 * `deleteStore` بيمسح مستند الاستور وبس: الدفعات بتفضل في `storePays` ومصروفاتها
 * بتفضل في `expenses` — وده صح، الفلوس اتدفعت فعلاً. الغلط كان إن كل طريق للدفعة
 * بيمر على كارت استور (`SuppliesLocal.pays` كانت بتلف على `stores()`)، فالدفعة
 * تبقى موجودة في الحسابات ومفيش شاشة توصلها، ولا طريق تمسحها لو اتسجلت غلط.
 *
 * الفحص بيمشي المسار كامل: استور جديد → دفعة → مسح الاستور → الدفعة لسه مقروءة
 * ولسه معروضة تحت «دفعات استورات اتشالت».
 */
class SuppliesOrphanPayTest {

    @Test
    fun `a payment outlives its store and stays reachable`() {
        val repo = DemoRepo()
        val local = SuppliesLocal(repo)
        repo.addStore(Store("st9", "استور مؤقت", "01000000099", 500.0))
        val receipt = repo.addStorePay("st9", 200.0, "2026-12-27", "قفازات")
        assertEquals(WriteState.QUEUED, receipt.state)
        assertEquals("الدفعة ماتسجلتش أصلاً", 1, local.paysOf("st9").size)
        assertTrue("استور جديد ومعاه دفعة اتعدّى كيتيم", local.orphanPays().isEmpty())

        repo.deleteStore("st9")

        assertEquals("الاستور لسه موجود", 0, local.stores.count { it.id == "st9" })
        assertEquals(
            "الدفعة اختفت مع الاستور — فلوس مدفوعة مفيش طريق ليها",
            1, local.pays.size
        )
        assertEquals("الدفعة مش تحت «دفعات استورات اتشالت»", 1, local.orphanPays().size)
        assertEquals(200.0, local.orphanPays().first().amount, 0.001)
        assertEquals(
            "سجل الدفعة بقى مش مقروء بعد ما الاستور اتشال",
            1, local.paysOf("st9").size
        )
    }
}

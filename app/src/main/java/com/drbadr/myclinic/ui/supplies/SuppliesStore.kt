package com.drbadr.myclinic.ui

import com.drbadr.myclinic.core.Supply
import java.time.Instant

/** استور: اسم + رقم واتساب + رصيد افتتاحي «كان عليا» (SPEC ح2). */
class StoreDoc(
    val id: String,
    var name: String,
    var whatsapp: String,
    var opening: Double
)

/** دفعة للاستور (SPEC ح8): مبلغ + تاريخ. */
class StorePay(val id: String, val storeId: String, val amount: Double, val at: Instant)

/**
 * مكان النواقص والاستورات اللي بتتكتب من الشاشة.
 *
 * المستودع (ClinicRepo) فيه الأصناف بكمياتها وحدها الأدنى، ومفيهوش استورات ولا دفعات
 * ولا حالة «اتطلب/وصل»، فالسطور دي بتعيش في الجلسة (مختومة بـ uid، وبتتمسح مع الخروج)
 * لحد ما المستودع ياخد الحقول دي. أي رقم هنا ممنوع يتعرض كأنه محفوظ على السحابة.
 */
class SuppliesLocal private constructor() {
    val stores = mutableListOf<StoreDoc>()
    val pays = mutableListOf<StorePay>()
    /** الأصناف اللي اتعلمت «مطلوب». */
    val requested = mutableSetOf<String>()
    /** الأصناف اللي وصلت — بتتشال من قايمة النواقص. */
    val arrived = mutableSetOf<String>()
    /** استور كل صنف. الصنف اللي من غير استور بيظهر في «من غير استور». */
    val storeOf = mutableMapOf<String, String>()
    /** سجل النقل بين الاستورات: «اتنقل من X لـ Y». */
    val moves = mutableListOf<String>()

    fun needsOrder(item: Supply): Boolean = item.low && item.id !in arrived

    fun requestedItems(items: List<Supply>): List<Supply> =
        items.filter { it.id in requested && it.id !in arrived }

    /** الرصيد = الافتتاحي − الدفعات. مابيطبعش سالب: الزيادة بتتكتب «دفعت زيادة X». */
    fun balance(storeId: String): Double {
        val store = stores.firstOrNull { it.id == storeId } ?: return 0.0
        return store.opening - pays.filter { it.storeId == storeId }.sumOf { it.amount }
    }

    fun addStore(name: String, whatsapp: String, opening: Double): StoreDoc {
        val s = StoreDoc("store-" + System.currentTimeMillis(), name, whatsapp, opening)
        stores.add(s)
        return s
    }

    fun addPay(storeId: String, amount: Double, at: Instant) {
        pays.add(StorePay("sp-" + System.currentTimeMillis(), storeId, amount, at))
    }

    fun deletePay(id: String) {
        pays.removeAll { it.id == id }
    }

    fun move(supplyName: String, from: String?, to: String?) {
        moves.add("اتنقل من ${from ?: "من غير استور"} لـ ${to ?: "من غير استور"}: $supplyName")
    }

    companion object {
        fun of(state: AppState): SuppliesLocal {
            state.session.get<SuppliesLocal>("supplies.local")?.let { return it }
            val local = SuppliesLocal()
            state.session.put("supplies.local", local)
            return local
        }
    }
}

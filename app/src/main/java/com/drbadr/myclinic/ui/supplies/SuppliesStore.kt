package com.drbadr.myclinic.ui

import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.WriteReceipt
import java.time.Instant

/** استور كما بتعرضه الشاشة: اسم + رقم واتساب + رصيد افتتاحي «كان عليا». */
class StoreDoc(
    val id: String,
    val name: String,
    val whatsapp: String,
    val opening: Double
)

/** دفعة للاستور كما بتعرضها الشاشة: مبلغ + تاريخ. */
class StorePay(val id: String, val storeId: String, val amount: Double, val at: Instant)

/**
 * كل اللي شاشة المستلزمات بتقراه وبتكتبه — من المستودع، مش من الجلسة.
 *
 * قبل كده كانت الاستورات والدفعات وحالة «اتطلب/وصل» بتعيش في الذاكرة وبتتمسح مع الخروج،
 * وكان مكتوب في الشاشة نفسها «الحفظ الدائم لسه مش موصول». دلوقتي كل رقم هنا بيتكتب في
 * فايربيز: الاستور في `stores`، الدفعة في `storePays` ومعاها مصروفها في `expenses`،
 * وحالة البند على مستند المستلزم في `supplies` — نفس اللي الصفحة بتحفظه.
 */
class SuppliesLocal(private val repo: ClinicRepo) {

    val stores: List<StoreDoc>
        get() = repo.stores().map { StoreDoc(it.id, it.name, it.phone, it.opening) }

    /** كل الدفعات — للعرض بس؛ الحساب بيتعمل لكل استور لوحده في [balance]. */
    val pays: List<StorePay>
        get() = repo.stores().flatMap { repo.storePaysOf(it.id) }
            .map { StorePay(it.id, it.storeId, it.amount, it.at) }

    fun balance(storeId: String): Double {
        val store = repo.stores().firstOrNull { it.id == storeId } ?: return 0.0
        return store.opening - repo.storePaysOf(storeId).sumOf { it.amount }
    }

    /** البند محتاج طلب: تحت الحد الأدنى ولسه ما وصلش. */
    fun needsOrder(item: Supply): Boolean = item.low && item.status != "arrived"

    /** «اتطلب» = حالته `ordered` عند الصفحة. */
    fun requestedItems(items: List<Supply>): List<Supply> = items.filter { it.status == "ordered" }

    /** «وصل» = حالته `arrived`. */
    fun arrivedItems(items: List<Supply>): List<Supply> = items.filter { it.status == "arrived" }

    fun storeOf(item: Supply): String? = item.storeId.ifBlank { null }

    fun request(item: Supply): WriteReceipt = repo.setSupplyStatus(item.id, "ordered")

    fun requestAll(items: List<Supply>) { items.forEach { request(it) } }

    fun arrive(item: Supply): WriteReceipt = repo.setSupplyStatus(item.id, "arrived")

    fun arriveAll(items: List<Supply>) { items.forEach { arrive(it) } }

    fun setStore(item: Supply, storeId: String?): WriteReceipt =
        repo.setSupplyStore(item.id, storeId ?: "")

    fun addStore(name: String, whatsapp: String, opening: Double): WriteReceipt =
        repo.addStore(
            com.drbadr.myclinic.core.Store("store-" + System.currentTimeMillis(), name, whatsapp, opening)
        )

    fun addPay(storeId: String, amount: Double, at: Instant): WriteReceipt =
        repo.addStorePay(storeId, amount, java.time.LocalDate.ofInstant(at, java.time.ZoneId.systemDefault()).toString(), "")

    fun deletePay(id: String): WriteReceipt = repo.deleteStorePay(id)

    /** قراءة الاستورات ودفعاتها مرة واحدة عند فتح الشاشة — مش مع فتح التطبيق. */
    fun load(onDone: () -> Unit) = repo.loadStores { onDone() }

    companion object {
        fun of(state: AppState): SuppliesLocal = SuppliesLocal(state.repo)
    }
}

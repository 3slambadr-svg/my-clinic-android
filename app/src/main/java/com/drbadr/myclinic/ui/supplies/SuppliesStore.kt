package com.drbadr.myclinic.ui

import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Reminders
import com.drbadr.myclinic.core.Store
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/** استور كما بتعرضه الشاشة: اسم + رقم واتساب + رصيد افتتاحي «كان عليا» + مصروفاته. */
class StoreDoc(
    val id: String,
    val name: String,
    val whatsapp: String,
    val opening: Double,
    /** مصروفات الاستور — منها «مصروف اليوم» ورحّل الرصيد. */
    val buys: List<com.drbadr.myclinic.core.StoreBuy> = emptyList()
)

/** دفعة للاستور كما بتعرضها الشاشة: مبلغ + تاريخ. */
class StorePay(val id: String, val storeId: String, val amount: Double, val at: Instant)

/**
 * حالات الصنف — نفس `SUPPLY_STATUS` في الصفحة (app.js:4347): مطلوب / اتطلب / وصل.
 * الحالة هي اللي بتحدد مكان الصنف في الشاشة، مش الكمية.
 */
enum class SupplyState(val key: String, val label: String) {
    NEED("need", "مطلوب"),
    ORDERED("ordered", "اتطلب"),
    ARRIVED("arrived", "وصل");

    companion object {
        fun of(status: String): SupplyState = when (status) {
            "ordered" -> ORDERED
            "arrived" -> ARRIVED
            else -> NEED
        }
    }
}

/**
 * نتيجة كتابة في حوار: `null` = الكتابة اترمت (نسخة قراءة فقط)، و`FAILED` = المستودع
 * رفضها. الاتنين **فشل**؛ النجاح هو `ACKED` أو `QUEUED` بس.
 *
 * الحوارات كانت بتقول `ok = true` بعد النداء من غير ما تقرا الإيصال، فـ«حفظ» في
 * حوار النقص الجديد أو الاستور الجديد كان بيقول «اتضاف» والصنف/الاستور مش محفوظ.
 * القاعدة هنا واحدة عشان الحوارين مايفترقوش تاني.
 */
fun saveFailed(receipt: WriteReceipt?): Boolean = receipt == null || receipt.state == WriteState.FAILED

/** نص رسالة الطلب الافتراضي — نفس `SUPPLY_TEMPLATE_DEFAULT` (app.js:4352). */
const val DEFAULT_SUPPLY_TEMPLATE = "مساء الخير، عايز أطلب:\n{items}\nشكرًا"

/**
 * كل اللي شاشة المستلزمات بتقراه وبتكتبه — من المستودع، مش من الجلسة.
 *
 * فايربيز: الاستور في `stores`، الدفعة في `storePays` ومعاها مصروفها في `expenses`،
 * والصنف في `supplies` بحالته (`status`) — نفس اللي الصفحة بتحفظه.
 */
class SuppliesLocal(private val repo: ClinicRepo) {

    val stores: List<StoreDoc>
        get() = repo.stores().map { StoreDoc(it.id, it.name, it.phone, it.opening, it.buys) }

    /**
     * كل الدفعات — للعرض بس؛ الحساب بيتعمل لكل استور لوحده.
     *
     * من `allStorePays` مش من لفة على الاستورات: دفعة استور اتمسح مالهاش كارت، وكانت
     * بتختفي من الشاشة خلاص وهي لسه في «المصروفات» — فلوس مدفوعة مفيش طريق ليها.
     */
    val pays: List<StorePay>
        get() = repo.allStorePays()
            .map { StorePay(it.id, it.storeId, it.amount, it.at) }
            .sortedByDescending { it.at }

    /** دفعات استور اتشال — لسه محسوبة في المصروفات، ومحتاجة تبان عشان تتشال أو تتحسب. */
    fun orphanPays(): List<StorePay> =
        pays.filter { p -> stores.none { it.id == p.storeId } }

    fun paysOf(storeId: String): List<StorePay> =
        pays.filter { it.storeId == storeId }.sortedByDescending { it.at }

    /** «دفعت» — مجموع دفعات الاستور. */
    fun paid(storeId: String): Double = repo.storePaysOf(storeId).sumOf { it.amount }

    /**
     * الأرقام الخمسة بتاعة الكارت — الحساب كله في [StoreAccount.of]، دالة نقية بتتفحص
     * على الـJVM. الشاشة بتعرض، والحساب مكان واحد.
     *
     * «الإجمالي» = كان عليا + كل المصروفات (الرحّل)، و«مصروف اليوم» = اللي تاريخه
     * النهاردة بس. أول يوم الاتنين بيتساووا، وبعدها الإجمالي بيكبر والرصيد بيرحّل.
     */
    fun totals(storeId: String, zone: java.time.ZoneId = java.time.ZoneId.systemDefault(),
               today: java.time.LocalDate = java.time.LocalDate.now(zone)): com.drbadr.myclinic.core.StoreTotals {
        val store = repo.stores().firstOrNull { it.id == storeId }
        // الدفعات بتاريخها: «دفعت» في الكارت مدفوع **النهاردة** بس، واللي قبل النهاردة
        // بينزل من «كان عليا». مجموع واحد من غير تواريخ كان بيخصم المدفوع مرتين.
        val pays = repo.storePaysOf(storeId).map { it.amount to it.at }
        return com.drbadr.myclinic.core.StoreAccount.of(
            store?.opening ?: 0.0, store?.buys ?: emptyList(), pays, zone, today
        )
    }

    /**
     * «يتبقى» = الإجمالي − دفعت. سالب يعني دفع زيادة، والشاشة بتكتبها كده مش بعلامة سالب.
     */
    fun left(storeId: String): Double = totals(storeId).left

    /** «مصروف اليوم» — مصروفات النهاردة بس. */
    fun todaySpend(storeId: String): Double = totals(storeId).today

    /** «الإجمالي» — كان عليا + المصروفات المرحّلة. */
    fun total(storeId: String): Double = totals(storeId).total

    /** تسجيل مصروف على الاستور — مش مصروف في «المصروفات»، عشان مايتحسبش مرتين. */
    fun addBuy(storeId: String, amount: Double, date: String): WriteReceipt =
        repo.addStoreBuy(storeId, amount, date)

    fun storeName(id: String): String = stores.firstOrNull { it.id == id }?.name ?: ""

    /** أصناف استور واحد. */
    fun itemsOf(all: List<Supply>, storeId: String): List<Supply> = all.filter { it.storeId == storeId }

    /** «أصناف من غير استور»: استورهم اتشال، أو ملهمش استور من الأصل. */
    fun orphans(all: List<Supply>): List<Supply> =
        all.filter { it.storeId.isBlank() || stores.none { s -> s.id == it.storeId } }

    /**
     * «مطلوب طلبه» — وده **نفس** حكم `Reminders.supplyNeeded` بالحرف، مش حكم تاني.
     *
     * كان `status == need` بس، والتذكير وشارة النواقص بيقروا `Reminders.supplyNeeded`
     * اللي بيزوّد عليه «وصل وتحت الحد الأدنى». النتيجة: إشعار الأربع/السبت بينطق اسم
     * صنف مفيش قايمة نواقص بتعرضه، والصنف مش في الطلب كمان. دلوقتي الاتنين بيقروا من
     * مكان واحد: العدّاد، وزرار الطلب، ونص رسالة الواتساب، والتذكير، والشارة.
     */
    fun pending(items: List<Supply>): List<Supply> =
        items.filter { Reminders.supplyNeeded(it) }

    fun ordered(items: List<Supply>): List<Supply> =
        items.filter { SupplyState.of(it.status) == SupplyState.ORDERED }

    fun arrived(items: List<Supply>): List<Supply> =
        items.filter { SupplyState.of(it.status) == SupplyState.ARRIVED }

    /** البند محتاج طلب — نفس الحكم الواحد، مفيش تعريف تالت. */
    fun needsOrder(item: Supply): Boolean = Reminders.supplyNeeded(item)

    fun saveItem(s: Supply): WriteReceipt = repo.saveSupply(s)

    fun deleteItem(id: String): WriteReceipt = repo.deleteSupply(id)

    /** إضافة أو تعديل استور — نفس `store` عند الصفحة: استبدال بالمعرّف. */
    fun saveStore(id: String?, name: String, phone: String, opening: Double): WriteReceipt =
        repo.addStore(Store(id ?: ("store-" + System.currentTimeMillis()), name, phone, opening))

    fun deleteStore(id: String): WriteReceipt = repo.deleteStore(id)

    /** «اتطلب» — الصفحة بتسجّل معاه وقت الإرسال (`orderedAt`). */
    fun request(item: Supply): WriteReceipt = repo.markSupplyOrdered(item.id, Instant.now())

    fun requestAll(items: List<Supply>) { items.forEach { request(it) } }

    fun arrive(item: Supply): WriteReceipt = repo.setSupplyStatus(item.id, "arrived")

    fun arriveAll(items: List<Supply>) { items.forEach { arrive(it) } }

    /** «رجّعه مطلوب» من قسم «وصل خلاص». */
    fun back(item: Supply): WriteReceipt = repo.setSupplyStatus(item.id, "need")

    fun setStore(item: Supply, storeId: String): WriteReceipt = repo.setSupplyStore(item.id, storeId)

    /**
     * الصنف بيمشي مع استور اتشال — مسار مسح الاستور (`app.js:5473`): بيتغيّر الاستور بس،
     * والحالة وتاريخ الإرسال بيفضلوا زي ما هما. النقل **بإرادة** حاجة تانية ([setStore]).
     */
    fun carryOver(item: Supply, storeId: String): WriteReceipt =
        saveItem(item.copy(storeId = storeId, movedFrom = item.storeId, movedAt = Instant.now().toString()))

    fun addPay(
        storeId: String, amount: Double, at: Instant,
        note: String = "", attemptId: String = ""
    ): WriteReceipt =
        repo.addStorePay(
            storeId, amount,
            at.atZone(ZoneId.systemDefault()).toLocalDate().toString(), note.trim(),
            attemptId
        )

    fun deletePay(id: String): WriteReceipt = repo.deleteStorePay(id)

    /**
     * قراءة الاستورات ودفعاتها مرة واحدة عند فتح الشاشة — مش مع فتح التطبيق.
     *
     * **بترجّع نجحت ولا لأ**، والشاشة محتاجة الرقم ده: قايمة فاضية من المستودع
     * معناها حاجتين مختلفتين — «مفيش استورات» و«القراية فشلت». من غير الإشارة دي
     * الاتنين بيتكتبوا «0 استور» على الشاشة، والدكتور مايعرفش يفرّق.
     */
    fun load(onDone: (Boolean) -> Unit) = repo.loadStores(onDone)

    /** نص رسالة الطلب: `supplyTemplate` من مستند العيادة، والافتراضي زي الصفحة (SPEC ح11). */
    fun template(): String = repo.supplyTemplate().ifBlank { DEFAULT_SUPPLY_TEMPLATE }

    /** حفظ نص الرسالة على مستند العيادة — زي الترس في الصفحة (app.js:5665). */
    fun saveTemplate(text: String): WriteReceipt = repo.saveSupplyTemplate(text)

    /**
     * رسالة الطلب لاستور واحد — نفس `supplyMessage` في الصفحة (app.js:4383):
     * الأصناف اللي حالتها «مطلوب» بس، سطر لكل صنف «- الاسم × الكمية»،
     * والنص بيتحط مكان `{items}`.
     */
    fun orderText(storeId: String, items: List<Supply>): String {
        val lines = pending(items).joinToString("\n") { "- ${it.name} × ${it.qty}" }
        val t = template()
        return (if (t.contains("{items}")) t.replace("{items}", lines) else t + "\n" + lines).trim()
    }

    companion object {
        fun of(state: AppState): SuppliesLocal = SuppliesLocal(state.repo)

        /**
         * «التنبيه الجاي» — الأربع والسبت 9 بالليل، نفس `supplyNextText` (app.js:4404).
         * النهاردة نفسه بيتحسب لو الساعة لسه قبل 9.
         */
        fun nextReminderText(now: ZonedDateTime = ZonedDateTime.now()): String {
            for (i in 0..7) {
                val d = now.plusDays(i.toLong())
                val dow = d.dayOfWeek.value // 1 = الاثنين … 7 = الأحد
                if ((dow == 3 || dow == 6) && (i > 0 || d.hour < 21)) {
                    val day = if (dow == 3) "الأربع" else "السبت"
                    return day + " " + com.drbadr.myclinic.core.Fmt.date(d.toLocalDate()) +
                        " الساعة 9 بالليل"
                }
            }
            return "الأربع والسبت الساعة 9 بالليل"
        }
    }
}

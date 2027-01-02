package com.google.firebase.firestore

import com.google.android.gms.tasks.Task

/**
 * مصدر القراية — زي الـSDK بالحرف.
 *
 * موجود عشان التطبيق بقى يقرا `Source.CACHE` الأول (٢٩/١٢: «البيانات المتخزنة على
 * الجهاز ترسم في الخلفية قبل ما الشبكة ترد»). من غير الستب ده الهارنس مابيكومپايلش
 * خالص، والسيناريو اللي بيتقاس (فتحة بالطيران مقفول) ماكانش ليه وجود في الفيك.
 */
enum class Source { DEFAULT, SERVER, CACHE }

class FirebaseFirestoreException(m: String, val code: Code = Code.UNKNOWN) : Exception(m) {
    /**
     * نفس الشكل اللي التطبيق بيقرا منه: `e.code == FirebaseFirestoreException.Code.NOT_FOUND`.
     * القايمة كاملة زي الـ SDK الحقيقي: الكود بيصنّف الرد النهائي من المؤقت بالكود،
     * فـ stub ناقص بيخلّي ملف المنتج مابيكومپايلش (وده اللي حصل مع Refusal.kt).
     */
    enum class Code {
        OK, CANCELLED, UNKNOWN, INVALID_ARGUMENT, DEADLINE_EXCEEDED, NOT_FOUND,
        ALREADY_EXISTS, PERMISSION_DENIED, RESOURCE_EXHAUSTED, FAILED_PRECONDITION,
        ABORTED, OUT_OF_RANGE, UNIMPLEMENTED, INTERNAL, UNAVAILABLE, DATA_LOSS,
        UNAUTHENTICATED
    }
}

/** The whole "cloud" the test talks to. */
object FakeServer {
    enum class Mode { ONLINE, PENDING, ERROR }
    @Volatile var mode = Mode.ONLINE
    val docs = linkedMapOf<String, MutableMap<String, Any?>>()
    /** المستمعين اللي اتفتحوا — الفحص بيسأل «اتفتح مستمع ولا لأ»، مش «وصل حدث ولا لأ». */
    val listeners = mutableListOf<ListenerRegistration>()
    /** المستندات اللي السحابة لسه شايفة كتابتها معلّقة (بالمسار الكامل). الفحص بيحط فيها
     *  مستند بعينه عشان `metadata.hasPendingWrites()` تقدر تقول true ليه و false لغيره. */
    val pendingDocs = mutableSetOf<String>()
    val log = mutableListOf<String>()
    // `cache` بيتفضّى مع `docs`: الفحص بيستدعي `reset` عشان يبدأ جهاز نضيف، ولو الكاش
    // عاش بعده كانت الفتحة الجديدة بتقرا بيانات سيناريو قديم — وده اللي وقّع
    // `restart_after_failed_load` (صف من سيناريو سابق بان «مؤكد» وهو مش موجود أصلاً).
    fun reset() { docs.clear(); cache.clear(); log.clear(); listeners.clear(); pendingDocs.clear(); mode = Mode.ONLINE }

    /** عدد المستندات تحت مسار مجموعة — اللي `AggregateQuery` بيرجّعه. */
    fun count(prefix: String): Long = docs.keys.count { it.startsWith("$prefix/") }.toLong()

    /** بينده مستمع بالحالة الحالية — الـ SDK بيعمل ده لوحده، والفيك محتاج حد يقول له. */
    fun fire(reg: ListenerRegistration) {
        reg.docCb?.let { cb ->
            when (mode) {
                Mode.ERROR -> cb(null, FirebaseFirestoreException("UNAVAILABLE: Unable to resolve host"))
                else -> cb(documentSnapshot(reg.path), null)
            }
            return
        }
        val cb = reg.cb ?: return
        when (mode) {
            Mode.ERROR -> cb(null, FirebaseFirestoreException("UNAVAILABLE: Unable to resolve host"))
            else -> cb(snapshot(reg.path, reg.field, reg.min), null)
        }
    }

    /** مستند واحد بالحالة الحالية — للمستمع على مستند (مستند العيادة). */
    fun documentSnapshot(path: String): DocumentSnapshot =
        DocumentSnapshot(path.substringAfterLast('/'), docs[path], DocumentReference(path))

    /**
     * تغيير من عميل تاني: كل مستمع مفتوح على المجموعة بيتنادى بالحالة الجديدة،
     * زي ما السحابة بتعمل لما حد يكتب من جهاز تاني.
     */
    fun notify(prefix: String) {
        listeners.filter { it.active && it.path == prefix }.forEach { fire(it) }
    }

    /**
     * الكاش المحلي: آخر حالة الجهاز عرفها، وبيعيش بعد ما الشبكة تقطع.
     *
     * بيتحدّث مع كل قراية/كتابة ناجحة عبر السيرفر. `Source.CACHE` بيقرا منه هو،
     * مش من `docs` — عشان الفحص يفرّق بين «الجهاز عنده» و«السيرفر رد».
     */
    val cache = mutableMapOf<String, Map<String, Any?>>()

    /** بعد أي نجاح من السيرفر: الجهاز بقى عارف السطر ده. */
    private fun remember(path: String) {
        val d = docs[path]
        if (d == null) cache.remove(path) else cache[path] = d
    }

    fun snapshotFrom(
        map: Map<String, Map<String, Any?>>,
        prefix: String,
        field: String? = null,
        min: Any? = null,
        max: Any? = null,
        eqField: String? = null,
        eqValue: Any? = null,
        fromCache: Boolean = false
    ): QuerySnapshot = QuerySnapshot(
        map.filterKeys { it.startsWith("$prefix/") }
            .filter { (_, d) -> inRange(d, field, min, max) && matches(d, eqField, eqValue) }
            .map { (p, d) -> DocumentSnapshot(p.substringAfterLast('/'), d, DocumentReference(p)) },
        fromCache
    )

    fun snapshot(
        prefix: String,
        field: String? = null,
        min: Any? = null,
        max: Any? = null,
        eqField: String? = null,
        eqValue: Any? = null
    ): QuerySnapshot = QuerySnapshot(
        docs.filterKeys { it.startsWith("$prefix/") }
            .filter { (_, d) -> inRange(d, field, min, max) && matches(d, eqField, eqValue) }
            .map { (p, d) -> DocumentSnapshot(p.substringAfterLast('/'), d, DocumentReference(p)) }
    )

    /**
     * نافذة الاستعلام: نفس اللي فايرستور بيعمله على حقل نصي — مقارنة نصية.
     * من غير السطر ده، المستمع على نافذة بيرجع المجموعة كلها في الهارنس، والفحص
     * بيقول «النافذة شغالة» وهو ماقاسهاش.
     */
    private fun inRange(d: Map<String, Any?>, field: String?, min: Any?, max: Any? = null): Boolean {
        if (field == null) return true
        if (min == null && max == null) return true
        val v = d[field] ?: return false
        if (min != null && v.toString() < min.toString()) return false
        // الحد الأعلى **حصري** زي `whereLessThan`: آخر يوم في الفترة بيتقرا بـ
        // `date < (آخر يوم + ١)`.
        if (max != null && v.toString() >= max.toString()) return false
        return true
    }

    /** `whereEqualTo` — المستند اللي مالوش الحقل مش مطابق، زي فايرستور. */
    private fun matches(d: Map<String, Any?>, eqField: String?, eqValue: Any?): Boolean {
        if (eqField == null) return true
        val v = d[eqField] ?: return false
        return v.toString() == eqValue.toString()
    }

    private fun check(v: Any?) {
        when (v) {
            is org.json.JSONArray -> throw IllegalArgumentException("Invalid data. Unsupported type: org.json.JSONArray")
            is org.json.JSONObject -> throw IllegalArgumentException("Invalid data. Unsupported type: org.json.JSONObject")
            is List<*> -> v.forEach { check(it) }
            is Map<*, *> -> v.values.forEach { check(it) }
        }
    }

    fun set(path: String, fields: Map<String, Any?>): Task<Void?> {
        val t = Task<Void?>()
        when (mode) {
            // Firestore offline persistence: the write sits in the local queue, the Task never completes.
            Mode.PENDING -> {}
            Mode.ERROR -> t.fail(FirebaseFirestoreException("UNAVAILABLE: Unable to resolve host"))
            Mode.ONLINE -> try {
                fields.values.forEach { check(it) }
                docs.getOrPut(path) { linkedMapOf() }.putAll(fields)
                remember(path)
                log.add("SET $path keys=${fields.keys}")
                t.succeed(null)
            } catch (e: Exception) { t.fail(e) }
        }
        return t
    }

    /**
     * `update()` — تعديل مستند **موجود**. Firestore بيرفض التعديل لو المستند مش موجود
     * (NOT_FOUND)، وبيرفض كمان لو المستند فيه حقل مش موجود. التاني مش بيحصل في التطبيق
     * لأنه بيكتب حقول بيعرفها، فبنمثّل الأول بس — وده اللي عليه فحص W5.
     */
    fun update(path: String, fields: Map<String, Any?>): Task<Void?> {
        val t = Task<Void?>()
        when (mode) {
            Mode.PENDING -> {}
            Mode.ERROR -> t.fail(FirebaseFirestoreException("UNAVAILABLE: Unable to resolve host"))
            Mode.ONLINE -> {
                val doc = docs[path]
                if (doc == null) {
                    t.fail(FirebaseFirestoreException("NOT_FOUND: no entity to update: $path", FirebaseFirestoreException.Code.NOT_FOUND))
                } else {
                    try {
                        fields.values.forEach { check(it) }
                        doc.putAll(fields)
                        log.add("UPD $path keys=${fields.keys}")
                        remember(path)
                        t.succeed(null)
                    } catch (e: Exception) { t.fail(e) }
                }
            }
        }
        return t
    }

    fun delete(path: String): Task<Void?> {
        val t = Task<Void?>()
        when (mode) {
            Mode.PENDING -> {}
            Mode.ERROR -> t.fail(FirebaseFirestoreException("UNAVAILABLE: Unable to resolve host"))
            Mode.ONLINE -> { docs.remove(path); remember(path); log.add("DEL $path"); t.succeed(null) }
        }
        return t
    }

    /**
     * قواعد فايرستور بترفض القراية (PERMISSION_DENIED) — مش نت مقطوع. الفرق مهم:
     * الأولى نهائية على الجهاز ده، والتانية بتتصلح لوحدها.
     */
    var denyReads = false

    /** مسارات بعينها مرفوضة، عشان يتقاس تليفون المساعد وسكريبت المدير في نفس الرحلة. */
    val denyPaths = mutableSetOf<String>()

    fun read(path: String, source: Source = Source.DEFAULT): Task<DocumentSnapshot> {
        val t = Task<DocumentSnapshot>()
        // الكاش محلي: بيرد في أي وضع شبكة، ومابيسألش السيرفر.
        if (source == Source.CACHE) {
            log.add("CACHE-DOC $path")
            t.succeed(DocumentSnapshot(path.substringAfterLast('/'), cache[path], DocumentReference(path)))
            return t
        }
        if (denyReads || path in denyPaths) {
            log.add("DENIED $path")
            t.fail(FirebaseFirestoreException("PERMISSION_DENIED: no", FirebaseFirestoreException.Code.PERMISSION_DENIED))
            return t
        }
        when (mode) {
            Mode.PENDING -> {}
            Mode.ERROR -> t.fail(FirebaseFirestoreException("UNAVAILABLE: Unable to resolve host"))
            Mode.ONLINE -> { log.add("GET $path"); remember(path); t.succeed(DocumentSnapshot(path.substringAfterLast('/'), docs[path], DocumentReference(path))) }
        }
        return t
    }

    fun <T> transaction(block: (Transaction) -> T): Task<T> {
        val t = Task<T>()
        when (mode) {
            Mode.PENDING -> {}
            Mode.ERROR -> t.fail(FirebaseFirestoreException("UNAVAILABLE"))
            Mode.ONLINE -> {
                val tx = Transaction()
                val out = block(tx)
                tx.commit()
                t.succeed(out)
            }
        }
        return t
    }

    fun query(
        prefix: String,
        field: String? = null,
        min: Any? = null,
        max: Any? = null,
        eqField: String? = null,
        eqValue: Any? = null,
        source: Source = Source.DEFAULT
    ): Task<QuerySnapshot> {
        val t = Task<QuerySnapshot>()
        // الكاش الأول: بيرد في أي وضع شبكة، ومابيسجّلش قراية سيرفر في اللوج.
        if (source == Source.CACHE) {
            log.add("CACHE-Q $prefix")
            t.succeed(snapshotFrom(cache, prefix, field, min, max, eqField, eqValue, fromCache = true))
            return t
        }
        when (mode) {
            Mode.PENDING -> {}
            Mode.ERROR -> t.fail(FirebaseFirestoreException("UNAVAILABLE: Unable to resolve host"))
            Mode.ONLINE -> {
                log.add(
                    "Q $prefix" +
                        (if (field != null && min != null) " where $field >= $min" else "") +
                        (if (field != null && max != null) " and $field < $max" else "") +
                        (if (eqField != null) " where $eqField == $eqValue" else "")
                )
                docs.forEach { (p, _) -> remember(p) }
                t.succeed(snapshot(prefix, field, min, max, eqField, eqValue))
            }
        }
        return t
    }
}

class FirebaseFirestore private constructor() {
    companion object {
        private val I = FirebaseFirestore()
        fun getInstance(): FirebaseFirestore = I
    }
    fun document(path: String): DocumentReference = DocumentReference(path)
    fun collection(path: String): CollectionReference = CollectionReference(path)
    fun batch(): WriteBatch = WriteBatch()

    /**
     * transaction: بيقرا الحالة الحالية، بينادي البلوك، وبعدين بينفّذ الكتابات.
     *
     * ليه موجود: كتابة الدفعة بقت في transaction (٢٩/١٢) عشان جهازين مايمسحوش بعض.
     * من غير الستب ده الهارنس مابيكومپايلش خالص — وده اللي حصل على `3daf295`.
     * الفيك مش بيعمل تعارض حقيقي: بيقرا ثم بيكتب، زي السيرفر اللي ماعليهوش زحمة.
     */
    fun <T> runTransaction(block: (Transaction) -> T): Task<T> = FakeServer.transaction(block)

    /**
     * `waitForPendingWrites()` — النسخة الاحتياطية بتستناها قبل ما تقرا، عشان
     * الكتابات المعلّقة تبقى على السيرفر. الستب بيرجّع «خلصت» على طول، والفحص
     * بيقيس قرار الكود مش شبكة فايربيز.
     */
    fun waitForPendingWrites(): Task<Void?> = Task<Void?>().apply { succeed(null) }
}

class DocumentReference(val path: String) {
    val id: String get() = path.substringAfterLast('/')
    val reference: DocumentReference get() = this
    fun collection(name: String): CollectionReference = CollectionReference("$path/$name")
    fun set(fields: Map<String, Any?>, options: SetOptions): Task<Void?> = FakeServer.set(path, fields)
    /** الاستبدال الكامل — نفس `set(Object)` في الـSDK الحقيقي (بدون `merge`). */
    fun set(fields: Map<String, Any?>): Task<Void?> = FakeServer.set(path, fields)
    fun update(fields: Map<String, Any?>): Task<Void?> = FakeServer.update(path, fields)
    /**
     * المجموعة اللي فيها المستند — بيتحسب من المسار نفسه (`a/b/c/d` → `a/b/c`).
     * محتاجة في كتابة التعارض: مستند جنب الدفعة على نفس المسار.
     */
    val parent: CollectionReference
        get() = CollectionReference(path.substringBeforeLast('/'))

    fun get(): Task<DocumentSnapshot> = FakeServer.read(path)
    fun get(source: Source): Task<DocumentSnapshot> = FakeServer.read(path, source)
    fun delete(): Task<Void?> = FakeServer.delete(path)
    /**
     * مستمع على مستند واحد — زي الـSDK بالحرف: بيسجّل، وبيبعت الحالة الحالية على طول.
     * المجموعات كان ليها مستمع والمستند ماكانش ليه، فالتطبيق ماكانش يقدر يسمع تغيير
     * على مستند العيادة (`expenseCats`) جاي من جهاز تاني.
     */
    fun addSnapshotListener(l: (DocumentSnapshot?, Exception?) -> Unit): ListenerRegistration {
        val reg = ListenerRegistration(path, docCb = l)
        FakeServer.listeners.add(reg)
        FakeServer.fire(reg)
        return reg
    }
}

class CollectionReference(val path: String) {
    fun whereGreaterThan(field: String, value: Any?): Query = Query(path, field, value)
    fun whereGreaterThanOrEqualTo(field: String, value: Any?): Query = Query(path, field, value)
    fun orderBy(field: String, direction: Query.Direction): Query = Query(path, field)
    /** الترتيب بمسار المستند — نفس الـSDK. */
    fun orderBy(fieldPath: FieldPath): Query = Query(path)
    fun document(id: String): DocumentReference = DocumentReference("$path/$id")
    fun limit(n: Long): Query = Query(path)
    fun get(): Task<QuerySnapshot> = FakeServer.query(path)
    fun get(source: Source): Task<QuerySnapshot> = FakeServer.query(path, source = source)
    /**
     * `whereEqualTo` — الفيك كان بيهمل القيمة خالص، فالاستعلام بيرجع المجموعة كلها
     * والفحص يعدّي وهو ماقاسش الفلترة. اتصلّح مع قراية ملف المريض بالطلب
     * (`ensurePatientHistory`): لو الفلتر مش شغال، ملف مريض بياخد سجلات مرضى تانيين.
     */
    fun whereEqualTo(field: String, value: Any?): Query = Query(path, eqField = field, eqValue = value)

    /**
     * `count()` — الاستعلام التجميعي اللي `FirestoreRepo.serverCount` بيستخدمه لحارس
     * «عدد المستندات مايقلّش» في النسخة الاحتياطية. من غير الستب ده الهارنس ما بيكومبايلش
     * (٤ يناير: `unresolved reference 'count'` في `real/FirestoreRepo.kt`).
     */
    fun count(): AggregateQuery = AggregateQuery(path)
}

/** نتيجة `count()` — التطبيق بيقرا `.count` منها بعد `.await()`. */
class AggregateQuerySnapshot(val count: Long)

/** نفس `AggregateSource` في الـSDK: التطبيق بيطلب SERVER عشان العدد يبقى من السحابة. */
enum class AggregateSource { DEFAULT, SERVER, CACHE }

class AggregateQuery(private val path: String) {
    /**
     * العدد = عدد المستندات اللي تحت المسار في الفيك. مفيش فلتر هنا لأن النداء الوحيد
     * في التطبيق بيعدّ مجموعة كاملة.
     */
    fun get(source: AggregateSource = AggregateSource.DEFAULT): Task<AggregateQuerySnapshot> {
        val t = Task<AggregateQuerySnapshot>()
        if (source == AggregateSource.CACHE) FakeServer.log.add("CACHE-COUNT $path")
        else FakeServer.log.add("COUNT $path")
        t.succeed(AggregateQuerySnapshot(FakeServer.count(path)))
        return t
    }
}

/**
 * `FieldPath.documentId()` — الـSDK الحقيقي عنده الكلاس ده، والنسخة الاحتياطية
 * بتقرا المجموعة مرتبة بمعرّف المستند عشان تقدر تقسّمها صفحات بـ`startAfter`.
 */
class FieldPath {
    companion object {
        fun documentId(): FieldPath = FieldPath()
    }
}

class Query(
    val path: String,
    val field: String? = null,
    val min: Any? = null,
    /** الحد الأعلى (`whereLessThan`) — مدى تاريخ ليه طرفين، زي `ensureRange`. */
    val max: Any? = null,
    val eqField: String? = null,
    val eqValue: Any? = null
) {
    enum class Direction { ASCENDING, DESCENDING }
    fun whereGreaterThan(field: String, value: Any?): Query = Query(path, field, value, max, eqField, eqValue)
    fun whereGreaterThanOrEqualTo(field: String, value: Any?): Query = Query(path, field, value, max, eqField, eqValue)
    /**
     * `whereLessThan` — فايرستور بيسمح بشرطين عدم مساواة على **نفس الحقل**، وده
     * اللي التطبيق بيستخدمه لقراية فترة (`date >= من` و`date < آخر يوم + ١`).
     */
    fun whereLessThan(field: String, value: Any?): Query = Query(path, field, min, value, eqField, eqValue)
    fun whereEqualTo(field: String, value: Any?): Query = Query(path, field, min, max, field, value)
    fun orderBy(field: String, direction: Direction): Query = this
    /** الترتيب بمسار المستند — زي الـSDK: `orderBy(FieldPath.documentId())`. */
    fun orderBy(fieldPath: FieldPath): Query = this
    /**
     * `startAfter` — الصفحة اللي بعد مستند معيّن. النسخة الاحتياطية بتقرا ٥٠٠ في
     * الصفحة، فمن غير الدالة دي مفيش قراية كاملة أصلاً.
     */
    fun startAfter(vararg values: Any?): Query = this
    fun limit(n: Long): Query = this
    fun get(): Task<QuerySnapshot> = FakeServer.query(path, field, min, max, eqField, eqValue)
    fun get(source: Source): Task<QuerySnapshot> = FakeServer.query(path, field, min, max, eqField, eqValue, source)
    /**
     * زي الـ SDK بالحرف: بيسجّل، **وبيبعت الحالة الحالية على طول** (مش يستنى تغيير)،
     * وبعدها كل تغيير بيوصل بـ `FakeServer.notify`. النسخة القديمة كانت بتسجّل بس
     * ومابتندهش خالص — فمستمع مكسور كان بيعدّي.
     */
    fun addSnapshotListener(l: (QuerySnapshot?, Exception?) -> Unit): ListenerRegistration {
        val reg = ListenerRegistration(path, l, field = field, min = min)
        FakeServer.listeners.add(reg)
        FakeServer.fire(reg)
        return reg
    }
}

class ListenerRegistration(
    val path: String,
    val cb: ((QuerySnapshot?, Exception?) -> Unit)? = null,
    val docCb: ((DocumentSnapshot?, Exception?) -> Unit)? = null,
    /** نافذة المستمع — الفحص بيحتاج يعرف إن المستمع اللي اتفتح بيقرا نافذة مش المجموعة. */
    val field: String? = null,
    val min: Any? = null
) {
    @Volatile var active = true
    fun remove() { active = false }
}

class DocumentChange(val type: Type, val document: DocumentSnapshot) {
    enum class Type { ADDED, MODIFIED, REMOVED }
}

/** رأي السحابة في المستند: معلّق ولا متأكد. الستب بيقول «مفيش كتابة معلّقة عند السحابة»
 *  دايماً — التعديل المعلّق في الفحص بييجي من الطابور (Outbox) مش من هنا. */
class SnapshotMetadata(val pendingWrites: Boolean = false, val fromCache: Boolean = false) {
    fun hasPendingWrites(): Boolean = pendingWrites

    /**
     * خاصية مش دالة، وده مقصود: `SnapshotMetadata` في الـSDK الحقيقي كلاس **Java**،
     * فـ`isFromCache()` بتظهر في كوتلن كخاصية `.isFromCache`. الستب لما كان بيعرّفها
     * `fun` كان بيخلّي كود التطبيق اللي بيقول `.isFromCache` مايتجمّعش هنا وهو صح
     * على الـSDK الحقيقي — يعني الستب كان بيقول للتطبيق إنه غلط وهو مش غلط.
     * (offline-harness#256 على a99a702: `function invocation 'isFromCache()' expected`.)
     */
    val isFromCache: Boolean get() = fromCache
}

class DocumentSnapshot(val id: String, private val data: Map<String, Any?>?, val reference: DocumentReference) {
    val metadata: SnapshotMetadata get() = SnapshotMetadata(pendingWrites = FakeServer.pendingDocs.contains(reference.path))
    fun exists(): Boolean = data != null
    fun get(k: String): Any? = data?.get(k)
    /** زي الـSDK: الخريطة كلها مرة واحدة (القراية الموحّدة في `ClinicSettings`). */
    fun getData(): Map<String, Any?>? = data
    fun getString(k: String): String? = data?.get(k) as? String
    fun getBoolean(k: String): Boolean? = data?.get(k) as? Boolean
    fun contains(k: String): Boolean = data?.containsKey(k) == true
}

class QuerySnapshot(val documents: List<DocumentSnapshot>, val fromCache: Boolean = false) {
    /**
     * `fromCache` بقى ليه معنى حقيقي (٢٩/١٢): `Source.CACHE` بيرجّع `true`،
     * وقراية السيرفر بترجّع `false`. اللي لسه **مش** في الفيك: كاش فاضي على
     * تليفون مالوش نت خالص من أول مرة — الفيك بيبدأ بكاش فاضي فعلاً، فالحالة
     * دي بتتقاس لما الفحص يشغّل الهارنس من غير أي قراية سيرفر قبله.
     */
    val metadata: SnapshotMetadata get() = SnapshotMetadata(fromCache = fromCache)
    /** زي الـSDK: `isEmpty()` بتظهر في كوتلن كخاصية. */
    val isEmpty: Boolean get() = documents.isEmpty()
    fun size(): Int = documents.size
    val documentChanges: List<DocumentChange> get() = emptyList()
}

class WriteBatch {
    private val deletes = mutableListOf<String>()
    fun delete(ref: DocumentReference): WriteBatch { deletes.add(ref.path); return this }
    fun commit(): Task<Void?> {
        val t = Task<Void?>()
        when (FakeServer.mode) {
            FakeServer.Mode.PENDING -> {}
            FakeServer.Mode.ERROR -> t.fail(FirebaseFirestoreException("UNAVAILABLE"))
            FakeServer.Mode.ONLINE -> { deletes.forEach { FakeServer.docs.remove(it) }; t.succeed(null) }
        }
        return t
    }
}

/**
 * الـtransaction في الفيك: القراية من نفس الحالة اللي في الذاكرة، والكتابة بتتنفّذ
 * بعد ما البلوك يخلص. `FieldValue` هنا مجرد علامة — الفيك مابيمثّلش طوابع وقت.
 */
class Transaction {
    private val pending = mutableListOf<() -> Unit>()
    fun get(ref: DocumentReference): DocumentSnapshot = FakeServer.documentSnapshot(ref.path)
    fun set(ref: DocumentReference, fields: Map<String, Any?>) {
        pending.add { FakeServer.set(ref.path, fields) }
    }

    /**
     * `tx.update` — **تحديث جزئي** زي السيرفر بالحرف: الحقول المذكورة بس بتتغيّر.
     *
     * محتاجة في كتابة الترحيل (١/١): `rollGuarded` بيقرا المستند جوه الـtransaction
     * ويكتب حقول النقلة بس. من غيرها الهارنس مابيكومپايلش، والفرق بين `set` و`update`
     * هنا مش شكلي: `set` بيمسح باقي الحقول، والترحيل كان هيضيّع فلوس الحجز.
     */
    fun update(ref: DocumentReference, fields: Map<String, Any>) {
        pending.add { FakeServer.update(ref.path, fields) }
    }
    internal fun commit() { pending.forEach { it() } }
}

/**
 * `FieldValue.serverTimestamp()` — في الفيك علامة فاضية. الهارنس مابيمثّلش طوابع
 * وقت من السيرفر، وأي كود بيقراها بيقرا `null`.
 *
 * مكانها هنا مش في `firebase.kt`: الكود بينادي عليها بالاسم الكامل
 * `com.google.firebase.firestore.FieldValue`، والملف التاني في باكدج تاني.
 */
class FieldValue private constructor() {
    companion object {
        fun serverTimestamp(): FieldValue = FieldValue()
    }
}

class SetOptions private constructor() {
    companion object { fun merge(): SetOptions = SetOptions() }
}

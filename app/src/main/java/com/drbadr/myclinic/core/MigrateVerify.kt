package com.drbadr.myclinic.core

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

/**
 * التحقق الكامل قبل مسح التطبيق القديم: **التليفون زي السيرفر بالمستند**، مش بالعدّ
 * ولا بالملخص.
 *
 * **ليه هاش مش عدّاد:** العدّاد والمجاميع ملخصات — مجموع فلوس متساوي ممكن يخفي
 * مستند ناقص ومستند زيادة بنفس المبلغ، و«١٢٠ دفعة» مش بتقول إن الدفعة رقم ٤٧ لسه
 * على التليفون بقيمة قديمة. البصمة (SHA-256 للحقول والقيم **بأنواعها**) هي الإثبات:
 * أي بايت مختلف في أي مستند بيغيّر البصمة.
 *
 * **القراية من السيرفر كلها صفحات.** السقف القديم (`LOAD_LIMIT` = ٢٠٠٠) كان بيقصّ
 * المجموعة في صمت — نفس عيب النسخة الاحتياطية اللي اتصلح ٢/١. هنا: كل صفحة
 * بـ`startAfter` لحد ما الصفحة تيجي أقل من الحجم، ولو عدّى سقف الأمان بنقول
 * **فشل**، مش «خلص».
 *
 * **التسامح صفر:** أي مسار ناقص أو زايد أو ببصمة مختلفة = أحمر، والشاشة بتسمّي
 * المسار بالاسم. مفيش «تقريبًا» ولا «العدّ متساوي».
 */

/** مستند كان في طابور القديم وقت فتح البوابة — لازم يبان على السيرفر بنفس القيم. */
data class QueuedDoc(
    val collection: String,
    val id: String,
    val fields: Map<String, Any?>,
    val delete: Boolean = false
)

enum class DiffKind(val title: String) {
    /** على التليفون ومش على السيرفر — ده اللي بيموت لو اتمسح التطبيق. */
    MISSING_ON_SERVER("ناقص على السيرفر"),

    /** على السيرفر ومش على التليفون — يا إما التليفون ما قراش المجموعة، يا إما فيه سجل غريب. */
    EXTRA_ON_SERVER("على السيرفر ومش على التليفون"),

    /** الاتنين موجودين والقيم مختلفة. */
    HASH_DIFFERS("قيمه مختلفة"),

    /** مجموعة موجودة على السيرفر ومحمّلة صفر على التليفون: مقدرناش نقارنها. */
    NOT_COMPARABLE("مش محمّلة على التليفون — مقدرتش أقارنها"),

    /** سجل الطابور مش على السيرفر خالص. */
    QUEUED_MISSING("سجل من الطابور مش على السيرفر"),

    /** سجل الطابور على السيرفر بقيم مختلفة. */
    QUEUED_DIFFERS("سجل من الطابور على السيرفر بقيم مختلفة")
}

data class DocDiff(val path: String, val kind: DiffKind, val detail: String = "") {
    override fun toString(): String =
        kind.title + ": " + path + (if (detail.isBlank()) "" else " — " + detail)
}

data class VerifyReport(
    val localDocs: Int,
    val serverDocs: Int,
    val localMoney: Long,
    val serverMoney: Long,
    val diffs: List<DocDiff>,
    val pages: Int,
    val collections: Int
) {
    /** الشرط الوحيد للنجاح: مفيش ولا فرق، والفلوس متساوية بالقرش. */
    val clean: Boolean get() = diffs.isEmpty() && localMoney == serverMoney
}

/**
 * بصمة المستند: تمثيل واحد ثابت للحقول والقيم **بأنواعها**، وبعده SHA-256.
 *
 * النوع جزء من البصمة: `3` (Long) و`"3"` (String) مش نفس الحاجة، و`2027-01-01`
 * كنص مش نفس `Timestamp`. المفاتيح بتترتب، فترتيب الخريطة مش بيفرق.
 */
object MigrateDigest {

    private val MONEY_FIELDS: Map<String, List<String>> = mapOf(
        "payments" to listOf("amount"),
        "expenses" to listOf("amount"),
        "discounts" to listOf("amount"),
        "visits" to listOf("price", "discount", "priceOverride"),
        "bookings" to listOf("price", "discount", "serviceGross"),
        "storePays" to listOf("amount")
    )

    fun canonical(data: Map<String, Any?>): String {
        val b = StringBuilder()
        b.append('{').append(data.size).append('|')
        data.keys.sorted().forEach { k ->
            b.append('s').append(k.length).append(':').append(k).append('=')
            b.append(typed(data[k])).append(';')
        }
        return b.append('}').toString()
    }

    fun hash(data: Map<String, Any?>): String {
        val md = MessageDigest.getInstance("SHA-256")
        val out = md.digest(canonical(data).toByteArray(Charsets.UTF_8))
        val hex = StringBuilder(out.size * 2)
        for (byte in out) {
            val v = byte.toInt() and 0xFF
            if (v < 16) hex.append('0')
            hex.append(Integer.toHexString(v))
        }
        return hex.toString()
    }

    /** مجموع الفلوس اللي في المستند — بالقرش، بنفس تحويل التطبيق (`Money.piastersOf`). */
    fun moneyOf(collection: String, data: Map<String, Any?>): Long {
        val fields = MONEY_FIELDS[collection] ?: return 0L
        var sum = 0L
        for (f in fields) {
            val v = data[f]
            if (v is Number) sum += Money.piastersOf(v.toDouble())
        }
        return sum
    }

    /** كل قيمة بنوعها. أي نوع مش معروف بيتكتب باسمه — مش بيتشال في صمت. */
    fun typed(v: Any?): String = when (v) {
        null -> "z"
        is Boolean -> if (v) "b1" else "b0"
        is Int -> "i" + v
        is Long -> "i" + v
        is Short -> "i" + v
        is Double -> "d" + java.lang.Double.doubleToLongBits(v)
        is Float -> "d" + java.lang.Double.doubleToLongBits(v.toDouble())
        is String -> "s" + v.length + ":" + v
        is Timestamp -> "t" + v.seconds + "." + v.nanoseconds
        is GeoPoint -> "g" + v.latitude + "," + v.longitude
        is Blob -> "x" + v.toBytes().size + ":" + v.toBytes().joinToString(",")
        is DocumentReference -> "r" + v.path
        is List<*> -> "l" + v.size + "[" + v.joinToString("") { typed(it) + "," } + "]"
        is Map<*, *> -> "m" + v.size + "{" + v.entries.sortedBy { it.key.toString() }
            .joinToString("") { typed(it.key) + "=" + typed(it.value) + "," } + "}"
        else -> "u" + v.javaClass.name + ":" + v.toString()
    }
}

object MigrateVerify {

    /** حجم الصفحة. أصغر من سقف فايربيج بكتير، ومش سقف للمجموعة نفسها. */
    const val PAGE = 300L

    /**
     * سقف أمان لعدد الصفحات (١٢٠ ألف مستند). اللي يتخطاه **فشل** مش «خلص»:
     * سقف بيقصّ في صمت هو نفس العيب اللي بنصلحه.
     */
    const val MAX_PAGES = 400

    /** المجموعات اللي بتتقارن: كل اللي التطبيق بيحمّله + حساب الاستورات. */
    val COLLECTIONS: List<String> = PENDING_COLLECTIONS + listOf("stores", "storePays")

    /**
     * بيقرا المجموعة كلها من المصدر المطلوب، صفحة ورا صفحة.
     *
     * بيرجّع خريطة `path -> الحقول`، وعدد الصفحات اللي اتقرت.
     */
    suspend fun readAll(
        db: FirebaseFirestore,
        collection: String,
        source: Source
    ): Pair<Map<String, Map<String, Any?>>, Int> = readPages { afterId ->
        var q: Query = db.collection(collection).orderBy(FieldPath.documentId()).limit(PAGE)
        // الترتيب على `documentId` نفسه، فالدور بيتبني على المعرّف مش على لقطة
        // كاملة — نفس النتيجة وأرخص، وبيخلّي منطق الصفحات نفسه يتقاس بلا فايربيج.
        if (afterId != null) q = q.startAfter(afterId)
        val snap = q.get(source).await()
        snap.documents.map { it.reference.path to it.data.orEmpty() }
    }

    /**
     * منطق الصفحات لوحده: بيسأل عن صفحة، ولو رجعت أقل من [pageSize] يبقى خلص،
     * ولو عدّى [MAX_PAGES] **بيفشل** بدل ما يرجّع نص المجموعة.
     *
     * منفصل عن فايربيج عن قصد: ده المكان اللي كان فيه السقف الصامت (٢٠٠٠)، ولازم
     * يتقاس على JVM بلا شبكة (شوف `MigrateGateTest`).
     */
    internal suspend fun readPages(
        pageSize: Int = PAGE.toInt(),
        page: suspend (afterId: String?) -> List<Pair<String, Map<String, Any?>>>
    ): Pair<Map<String, Map<String, Any?>>, Int> {
        val out = LinkedHashMap<String, Map<String, Any?>>()
        var pages = 0
        var after: String? = null
        while (true) {
            val got = page(after)
            pages++
            for ((path, data) in got) out[path] = data
            if (got.size < pageSize) break
            if (pages >= MAX_PAGES) {
                throw IllegalStateException(
                    "القراية عدّت " + MAX_PAGES + " صفحة — مش هأكد على قراية ناقصة"
                )
            }
            after = got.last().first.substringAfterLast('/')
        }
        return out to pages
    }

    /**
     * التحقق كله: السيرفر (قراية جديدة، كل الصفحات) ضد التليفون (كاش فايربيج — نفس
     * اللي التطبيق شايفه)، وبعدها سجلات الطابور، وبعدها الفلوس.
     *
     * [onProgress] بيتنادى باسم المجموعة اللي بتتقرا — الشاشة بتعرضه، والقراية ممكن
     * تاخد دقيقة على نت ضعيف.
     */
    suspend fun verify(
        db: FirebaseFirestore,
        collections: List<String> = COLLECTIONS,
        queued: List<QueuedDoc> = emptyList(),
        onProgress: (String) -> Unit = {}
    ): VerifyReport {
        val diffs = mutableListOf<DocDiff>()
        var localCount = 0
        var serverCount = 0
        var localMoney = 0L
        var serverMoney = 0L
        var pages = 0
        // مفتاح قصير `collection/id` لسجلات الطابور — من غير بحث خطّي على كل مستند.
        val serverByShort = HashMap<String, Map<String, Any?>>()

        for (c in collections) {
            onProgress("بيقرا " + c + " من السيرفر")
            val (server, serverPages) = readAll(db, c, Source.SERVER)
            pages += serverPages
            serverCount += server.size
            for ((path, data) in server) {
                serverByShort[c + "/" + path.substringAfterLast('/')] = data
            }
            serverMoney += server.values.sumOf { MigrateDigest.moneyOf(c, it) }

            onProgress("بيقارن " + c)
            val (local, localPages) = readAll(db, c, Source.CACHE)
            pages += localPages
            localCount += local.size
            localMoney += local.values.sumOf { MigrateDigest.moneyOf(c, it) }

            if (local.isEmpty() && server.isNotEmpty()) {
                // مفيش حاجة نقارنها: «صفر على التليفون» مش دليل إن التليفون فاضي،
                // ممكن المجموعة عمرها ما اتقرت عليه. بنقولها صريحة بدل ما نعدّيها.
                diffs += DocDiff(c, DiffKind.NOT_COMPARABLE, server.size.toString() + " مستند على السيرفر")
                continue
            }
            for ((path, s) in server) {
                val l = local[path]
                if (l == null) {
                    diffs += DocDiff(path, DiffKind.MISSING_ON_SERVER)
                } else if (MigrateDigest.hash(l) != MigrateDigest.hash(s)) {
                    diffs += DocDiff(path, DiffKind.HASH_DIFFERS, changedFields(l, s))
                }
            }
            for (path in local.keys) {
                if (!server.containsKey(path)) diffs += DocDiff(path, DiffKind.EXTRA_ON_SERVER)
            }
        }

        // سجلات الطابور: المعرّف لازم يبقى على السيرفر بالقيم اللي اتسجلت بيه.
        for (q in queued) {
            val path = q.collection + "/" + q.id
            val serverDoc = serverByShort[q.collection + "/" + q.id]
            if (q.delete) {
                if (serverDoc != null) {
                    diffs += DocDiff(path, DiffKind.QUEUED_DIFFERS, "المسح لسه ماوصلش للسيرفر")
                }
                continue
            }
            if (serverDoc == null) {
                diffs += DocDiff(path, DiffKind.QUEUED_MISSING)
                continue
            }
            val bad = q.fields.keys.filter { k ->
                k != Outbox.DELETE && !sameValue(q.fields[k], serverDoc[k])
            }
            if (bad.isNotEmpty()) {
                diffs += DocDiff(path, DiffKind.QUEUED_DIFFERS, bad.joinToString(", "))
            }
        }

        return VerifyReport(
            localDocs = localCount,
            serverDocs = serverCount,
            localMoney = localMoney,
            serverMoney = serverMoney,
            diffs = diffs,
            pages = pages,
            collections = collections.size
        )
    }

    /** الحقول اللي اختلفت — عشان الشاشة تسمّي السبب مش تقول «بصمة مختلفة» وبس. */
    fun changedFields(local: Map<String, Any?>, server: Map<String, Any?>): String {
        val keys = (local.keys + server.keys).sorted()
        val bad = keys.filter { MigrateDigest.typed(local[it]) != MigrateDigest.typed(server[it]) }
        return if (bad.isEmpty()) "" else bad.joinToString(", ")
    }

    /**
     * مقارنة قيمة من الطابور (JSON: نص/رقم/بولين/خريطة) بقيمة من السيرفر (أنواع
     * فايربيج). الأرقام بتتقارن كأرقام — `3` في JSON و`3.0` في فايربيج نفس القيمة.
     */
    fun sameValue(queued: Any?, server: Any?): Boolean {
        if (queued == null && server == null) return true
        if (queued is Number && server is Number) return queued.toDouble() == server.toDouble()
        if (queued is Boolean && server is Boolean) return queued == server
        if (queued is String && server is String) return queued == server
        if (queued is Map<*, *> && server is Map<*, *>) {
            if (queued.size != server.size) return false
            return queued.keys.all { k -> sameValue(queued[k], server[k]) }
        }
        if (queued is List<*> && server is List<*>) {
            if (queued.size != server.size) return false
            return queued.indices.all { i -> sameValue(queued[i], server[i]) }
        }
        return MigrateDigest.typed(queued) == MigrateDigest.typed(server)
    }
}

package com.drbadr.myclinic.core

import com.google.firebase.Timestamp
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

/** صفحة مرفوضة بسببها: من الكاش، أو فيها كتابة معلّقة، أو السيرفر رفض. */
internal class PageRefused(val reason: String) : Exception(reason)

/**
 * مصدر صفحات مجموعة واحدة — عشان حلقة القراية تبقى قابلة للتست من غير فايربيج.
 *
 * اللي بيتستدعى في التطبيق هو [BackupReader.FsPages]؛ التست بيحط مصدر مزيف بيرجّع
 * آلاف السجلات وبيتأكد إن الحلقة بتقرا الكل، وبتوقف على المعرّف المكرر، وبتفشل
 * لما العدد على السيرفر مايطابقش.
 */
internal interface DocPages {
    val label: String

    /** عدد المستندات على السيرفر (`AggregateSource.SERVER`) — `null` = مش مقروء. */
    suspend fun serverCount(): Int?

    /** صفحة من السيرفر بعد [after] (`null` = الأولى). لازم ترمي [PageRefused] لو مش من السيرفر. */
    suspend fun page(after: String?, size: Int): List<JSONObject>
}

internal sealed interface CollectionRead {
    data class Ok(val docs: List<JSONObject>, val count: BackupCollectionCount) : CollectionRead
    data class Failed(val reason: String) : CollectionRead
}

/**
 * القراية للنسخة الاحتياطية: **من السيرفر بس، صفحة صفحة، والعدد متأكَّد قبل وبعد.**
 *
 * **المشكلة اللي بيحلها:** القراية القديمة كانت `get()` على المجموعة من من غير `Source`،
 * وفايرستور بترجّع الكاش فورًا وتقول «تم». فالباكب كان بيبني نسخة من اللي على
 * التليفون ويقول نجح — والتليفون اللي لسه مافتحش الشهر ده عنده نص البيانات. وكمان
 * كان في سقف صامت (٢٠٠٠ / ٢٠٠٠٠): مجموعة عدّت السقف كانت بتتقص والنسخة تتكتب ناقصة.
 *
 * القاعدة هنا: أي شك = فشل. مفيش نسخة نص.
 */
object BackupReader {

    sealed interface Read {
        data class Ok(
            val collections: Map<String, List<JSONObject>>,
            val counts: List<BackupCollectionCount>
        ) : Read

        data class Failed(val reason: String) : Read
    }

    /**
     * بصمة حالة البيانات على السيرفر: عدد كل مجموعة + آخر `updatedAt` فيها.
     *
     * بتتقري **قبل** القراية وبعدها. لو اختلفت، يعني حد كتب في العيادة والتليفون
     * بيقرا — والنسخة بتبقى خليط من لحظتين. النسخة دي بتتأجل، مش بتترفع.
     */
    suspend fun revision(db: FirebaseFirestore, clinicPath: String): String? {
        val parts = ArrayList<String>(BackupRegistry.COLLECTIONS.size)
        for (name in BackupRegistry.COLLECTIONS) {
            val ref = db.document(clinicPath).collection(name)
            val count = runCatching {
                ref.count().get(AggregateSource.SERVER).await().count
            }.getOrNull() ?: return null
            val top = runCatching {
                ref.orderBy("updatedAt", Query.Direction.DESCENDING).limit(1)
                    .get(Source.SERVER).await()
                    .documents.firstOrNull()?.getString("updatedAt").orEmpty()
            }.getOrNull() ?: return null
            parts += name + ":" + count + ":" + top
        }
        return BackupCanon.sha256(parts.joinToString("|"))
    }

    /** كل مجموعة من السيرفر. أي مجموعة تفشل = [Read.Failed]. */
    suspend fun read(db: FirebaseFirestore, clinicPath: String): Read {
        val clinic: DocumentReference = db.document(clinicPath)
        val collections = linkedMapOf<String, List<JSONObject>>()
        val counts = ArrayList<BackupCollectionCount>(BackupRegistry.COLLECTIONS.size)
        for (name in BackupRegistry.COLLECTIONS) {
            when (val r = readCollection(FsPages(clinic.collection(name), name))) {
                is CollectionRead.Failed -> return Read.Failed(r.reason)
                is CollectionRead.Ok -> {
                    collections[name] = r.docs
                    counts += r.count
                }
            }
        }
        return Read.Ok(collections, counts)
    }

    /**
     * حلقة القراية: `count()` قبل، صفحات بـ`startAfter(آخر معرّف)`، `count()` بعد.
     *
     * **مفيش أي سقف غير [BackupRegistry.PAGE] (حجم الصفحة).** المجموعة اللي فيها
     * ٢٥٠٠ سجل بتتقري ٢٥٠٠ — ده اللي التست بيقيسه.
     */
    internal suspend fun readCollection(src: DocPages): CollectionRead {
        val before = src.serverCount()
            ?: return CollectionRead.Failed("«${src.label}»: عدد السيرفر مش مقروء")
        val docs = ArrayList<JSONObject>(before)
        val ids = HashSet<String>(before * 2)
        var last: String? = null
        while (true) {
            val page = try {
                src.page(last, BackupRegistry.PAGE)
            } catch (e: PageRefused) {
                return CollectionRead.Failed("«${src.label}»: ${e.reason}")
            } catch (e: Exception) {
                return CollectionRead.Failed("«${src.label}»: القراية من السيرفر فشلت (${e.message ?: "خطأ"})")
            }
            if (page.isEmpty()) break
            for (d in page) {
                val id = d.optString("id")
                if (id.isEmpty()) {
                    return CollectionRead.Failed("«${src.label}»: سجل من غير معرّف")
                }
                if (!ids.add(id)) {
                    return CollectionRead.Failed("«${src.label}»: معرّف مكرر «$id» — القراية لفت على نفسها")
                }
                docs += d
            }
            last = page.last().optString("id")
            // صفحة أقل من الحجم المطلوب = دي آخر صفحة.
            if (page.size < BackupRegistry.PAGE) break
        }
        val after = src.serverCount()
            ?: return CollectionRead.Failed("«${src.label}»: عدد السيرفر مش مقروء بعد القراية")
        if (before != after) {
            return CollectionRead.Failed("«${src.label}»: العدد على السيرفر اتغيّر أثناء القراية ($before ← $after)")
        }
        if (docs.size != before) {
            return CollectionRead.Failed("«${src.label}»: اتقرا ${docs.size} من $before على السيرفر")
        }
        return CollectionRead.Ok(docs, BackupCollectionCount(src.label, docs.size, before, after))
    }

    /** المصدر الحقيقي: مجموعة على السيرفر. */
    internal class FsPages(
        private val ref: CollectionReference,
        override val label: String
    ) : DocPages {

        override suspend fun serverCount(): Int? = runCatching {
            ref.count().get(AggregateSource.SERVER).await().count.toInt()
        }.getOrNull()

        override suspend fun page(after: String?, size: Int): List<JSONObject> {
            var q = ref.orderBy(FieldPath.documentId()).limit(size.toLong())
            if (after != null) q = q.startAfter(after)
            val snap = q.get(Source.SERVER).await()
            if (snap.metadata.isFromCache) {
                throw PageRefused("الصفحة جاية من الكاش — النسخة مش من السيرفر")
            }
            if (snap.metadata.hasPendingWrites()) {
                throw PageRefused("فيه كتابة لسه معلّقة — النسخة مش من السيرفر")
            }
            return snap.documents.map { documentJson(it) }
        }
    }

    /** مستند السيرفر كـJSON بنفس أسماء حقوله، ومعاه `id`. */
    fun documentJson(d: DocumentSnapshot): JSONObject {
        val o = JSONObject()
        o.put("id", d.id)
        val data = d.getData() ?: return o
        data.forEach { (k, v) -> o.put(k, any(v)) }
        return o
    }

    private fun any(v: Any?): Any = when (v) {
        null -> JSONObject.NULL
        is Timestamp -> v.toDate().toInstant().toString()
        is Date -> v.toInstant().toString()
        is Map<*, *> -> {
            val o = JSONObject()
            v.forEach { (k, vv) -> o.put(k.toString(), any(vv)) }
            o
        }
        is List<*> -> {
            val a = JSONArray()
            v.forEach { item -> a.put(any(item)) }
            a
        }
        is DocumentReference -> v.path
        else -> v
    }
}

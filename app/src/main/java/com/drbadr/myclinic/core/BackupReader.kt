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

/**
 * القراية للنسخة الاحتياطية: **من السيرفر بس، صفحة صفحة، والعدد متأكَّد قبل وبعد.**
 *
 * **المشكلة اللي بيحلها:** القراية القديمة كانت `get()` على المجموعة من غير `Source`،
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
     *
     * التكلفة: ٢٦ استعلام تجميع/صف واحد (رخيصة جدًا) مش قراية كل المستندات مرتين.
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

    /**
     * كل مجموعة: `count()` من السيرفر، وبعدين صفحات ٥٠٠ بـ`startAfter(آخر معرّف)`.
     *
     * كل صفحة لازم تكون **من السيرفر** (`!isFromCache`) و**مفيهاش كتابة معلّقة**
     * (`!hasPendingWrites`) — وإلا الصفحة دي مش صورة السيرفر.
     */
    suspend fun read(db: FirebaseFirestore, clinicPath: String): Read {
        val collections = linkedMapOf<String, List<JSONObject>>()
        val counts = ArrayList<BackupCollectionCount>(BackupRegistry.COLLECTIONS.size)
        val clinic: DocumentReference = db.document(clinicPath)
        for (name in BackupRegistry.COLLECTIONS) {
            val ref = clinic.collection(name)
            val before = serverCount(ref) ?: return Read.Failed("«$name»: عدد السيرفر مش مقروء")
            val docs = ArrayList<JSONObject>()
            val ids = HashSet<String>()
            var last: String? = null
            while (true) {
                var q = ref.orderBy(FieldPath.documentId()).limit(BackupRegistry.PAGE.toLong())
                if (last != null) q = q.startAfter(last)
                val snap = runCatching { q.get(Source.SERVER).await() }.getOrElse { e ->
                    return Read.Failed("«$name»: القراية من السيرفر فشلت (${e.message ?: "خطأ"})")
                }
                if (snap.metadata.isFromCache) {
                    return Read.Failed("«$name»: الصفحة جاية من الكاش — النسخة مش من السيرفر")
                }
                if (snap.metadata.hasPendingWrites) {
                    return Read.Failed("«$name»: فيه كتابة لسه معلّقة — النسخة مش من السيرفر")
                }
                if (snap.isEmpty) break
                for (d in snap.documents) {
                    if (!ids.add(d.id)) {
                        return Read.Failed("«$name»: معرّف مكرر «${d.id}» — القراية لفت على نفسها")
                    }
                    docs += documentJson(d)
                }
                last = snap.documents.last().id
                if (snap.documents.size < BackupRegistry.PAGE) break
            }
            val after = serverCount(ref) ?: return Read.Failed("«$name»: عدد السيرفر مش مقروء بعد القراية")
            if (before != after) {
                return Read.Failed("«$name»: العدد على السيرفر اتغيّر أثناء القراية ($before ← $after)")
            }
            if (docs.size != before) {
                return Read.Failed("«$name»: اتقرا ${docs.size} من $before على السيرفر")
            }
            collections[name] = docs
            counts += BackupCollectionCount(name, docs.size, before, after)
        }
        return Read.Ok(collections, counts)
    }

    private suspend fun serverCount(ref: CollectionReference): Int? = runCatching {
        ref.count().get(AggregateSource.SERVER).await().count.toInt()
    }.getOrNull()

    /** مستند السيرفر كـJSON بنفس أسماء حقوله، ومعاه `id`. */
    fun documentJson(d: DocumentSnapshot): JSONObject {
        val o = JSONObject()
        o.put("id", d.id)
        val data = d.data ?: return o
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

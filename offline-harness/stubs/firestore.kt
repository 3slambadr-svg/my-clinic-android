package com.google.firebase.firestore

import com.google.android.gms.tasks.Task

class FirebaseFirestoreException(m: String) : Exception(m)

/** The whole "cloud" the test talks to. */
object FakeServer {
    enum class Mode { ONLINE, PENDING, ERROR }
    @Volatile var mode = Mode.ONLINE
    val docs = linkedMapOf<String, MutableMap<String, Any?>>()
    val log = mutableListOf<String>()
    fun reset() { docs.clear(); log.clear(); mode = Mode.ONLINE }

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
                log.add("SET $path keys=${fields.keys}")
                t.succeed(null)
            } catch (e: Exception) { t.fail(e) }
        }
        return t
    }

    fun delete(path: String): Task<Void?> {
        val t = Task<Void?>()
        when (mode) {
            Mode.PENDING -> {}
            Mode.ERROR -> t.fail(FirebaseFirestoreException("UNAVAILABLE: Unable to resolve host"))
            Mode.ONLINE -> { docs.remove(path); log.add("DEL $path"); t.succeed(null) }
        }
        return t
    }

    fun read(path: String): Task<DocumentSnapshot> {
        val t = Task<DocumentSnapshot>()
        when (mode) {
            Mode.PENDING -> {}
            Mode.ERROR -> t.fail(FirebaseFirestoreException("UNAVAILABLE: Unable to resolve host"))
            Mode.ONLINE -> t.succeed(DocumentSnapshot(path.substringAfterLast('/'), docs[path], DocumentReference(path)))
        }
        return t
    }

    fun query(prefix: String): Task<QuerySnapshot> {
        val t = Task<QuerySnapshot>()
        when (mode) {
            Mode.PENDING -> {}
            Mode.ERROR -> t.fail(FirebaseFirestoreException("UNAVAILABLE: Unable to resolve host"))
            Mode.ONLINE -> {
                val docsOut = docs.filterKeys { it.startsWith("$prefix/") }
                    .map { (p, d) -> DocumentSnapshot(p.substringAfterLast('/'), d, DocumentReference(p)) }
                t.succeed(QuerySnapshot(docsOut))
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
}

class DocumentReference(val path: String) {
    val id: String get() = path.substringAfterLast('/')
    val reference: DocumentReference get() = this
    fun collection(name: String): CollectionReference = CollectionReference("$path/$name")
    fun set(fields: Map<String, Any?>, options: SetOptions): Task<Void?> = FakeServer.set(path, fields)
    fun get(): Task<DocumentSnapshot> = FakeServer.read(path)
    fun delete(): Task<Void?> = FakeServer.delete(path)
}

class CollectionReference(val path: String) {
    fun document(id: String): DocumentReference = DocumentReference("$path/$id")
    fun limit(n: Long): Query = Query(path)
    fun get(): Task<QuerySnapshot> = FakeServer.query(path)
    fun whereEqualTo(field: String, value: Any?): Query = Query(path, field)
}

class Query(val path: String, val field: String? = null) {
    fun limit(n: Long): Query = Query(path, field)
    fun get(): Task<QuerySnapshot> = FakeServer.query(path)
}

class DocumentSnapshot(val id: String, private val data: Map<String, Any?>?, val reference: DocumentReference) {
    fun exists(): Boolean = data != null
    fun get(k: String): Any? = data?.get(k)
    fun getString(k: String): String? = data?.get(k) as? String
    fun getBoolean(k: String): Boolean? = data?.get(k) as? Boolean
    fun contains(k: String): Boolean = data?.containsKey(k) == true
}

class QuerySnapshot(val documents: List<DocumentSnapshot>)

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

class SetOptions private constructor() {
    companion object { fun merge(): SetOptions = SetOptions() }
}

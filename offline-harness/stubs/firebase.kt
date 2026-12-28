package com.google.android.gms.tasks

class Task<T> {
    private var done = false
    private var value: T? = null
    private var err: Exception? = null
    private val ok = mutableListOf<(T) -> Unit>()
    private val bad = mutableListOf<(Exception) -> Unit>()

    fun succeed(v: T) { done = true; value = v; ok.toList().forEach { it(v) } }
    fun fail(e: Exception) { done = true; err = e; bad.toList().forEach { it(e) } }

    @Suppress("UNCHECKED_CAST")
    fun addOnSuccessListener(l: (T) -> Unit): Task<T> {
        if (done && err == null) l(value as T) else ok.add(l); return this
    }
    fun addOnFailureListener(l: (Exception) -> Unit): Task<T> {
        if (done && err != null) l(err!!) else bad.add(l); return this
    }
    fun addOnCompleteListener(l: () -> Unit): Task<T> {
        if (done) l() else { ok.add { l() }; bad.add { l() } }; return this
    }
}


/**
 * `FieldValue.serverTimestamp()` — في الفيك علامة فاضية. الهارنس مابيمثّلش طوابع
 * وقت من السيرفر، وأي كود بيقراها بيقرا `null` زي مستند لسه ماتكتبش.
 */
class FieldValue private constructor() {
    companion object {
        fun serverTimestamp(): FieldValue = FieldValue()
    }
}

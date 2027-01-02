package com.drbadr.myclinic.core


/**
 * تقدّم الاسترجاع، محفوظ كل ٤٠٠ سجل.
 *
 * **ليه:** استرجاع عيادة كاملة ممكن يكون آلاف السجلات. لو العملية اتقتلت في النص
 * (مكالمة، النظام قتل التطبيق، البطارية)، اللي اتكتب بيفضل مكتوب — بس الدكتور
 * كان بيشوف «الاسترجاع ماحصلش» من غير ما يعرف إن نص البيانات رجعت، فيعيد من الأول
 * أو يفتكر إن حاجة ضاعت. الختم ده بيخلّي الاسترجاع يقول «وصلت لكذا سجل».
 *
 * **والأمان:** إعادة التشغيل آمنة لأن كل سجل بيتكتب بمعرّفه والموجود بيتخطى — فالسجل
 * اللي اتكتب قبل القتل مش بيتكتب تاني ولا بيتضاعف.
 */
object RestoreProgress {

    /** اسم ملف التفضيلات — التنفيذ الحقيقي برّه `core`. */
    const val PREFS_NAME = "restore_progress"
    private const val STEP = 400

    /** مفتاح التشغيلة: النسخة نفسها (بصمتها) — مش الوقت. */
    fun keyOf(raw: String): String = BackupCanon.sha256(raw).take(16)

    fun records(store: KeyValueStore?, key: String): Int =
        store?.getLong(key, 0L)?.toInt() ?: 0

    /** بيتنادى مع كل سجل؛ بيتكتب على القرص كل [STEP] سجل بس (مش ٤٠٠ كتابة). */
    fun tick(store: KeyValueStore?, key: String, written: Int) {
        if (store == null || written % STEP != 0) return
        store.putLong(key, written.toLong())
    }

    fun finish(store: KeyValueStore?, key: String, written: Int) {
        store ?: return
        store.putLong(key, written.toLong())
    }

    fun clear(store: KeyValueStore?, key: String) {
        store?.remove(key)
    }

    /** سطر للدكتور: «اتكتب قبل كده في محاولة سابقة». */
    fun resumeLine(store: KeyValueStore?, key: String): String? {
        val n = records(store, key)
        return if (n > 0) "المحاولة اللي قبل كده كتبت $n سجل — اللي موجود بيتخطى ومابيتكتبش مرتين" else null
    }
}

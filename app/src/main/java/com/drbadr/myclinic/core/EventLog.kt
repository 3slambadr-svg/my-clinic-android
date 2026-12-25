package com.drbadr.myclinic.core

import android.content.Context
import com.google.firebase.firestore.DocumentSnapshot

/**
 * مفتاح كل حدث اتقال خلاص — عشان نفس الحجز ما يجيش مرتين.
 *
 * بقى ليه لازمتين دلوقتي: المستمع اللحظي ([EventFeed]) والمزامنة كل ربع ساعة
 * ([SyncWorker]) بيشوفوا نفس المستند، ولو كل واحد نبّه لوحده هو هيشوف نفس الحجز
 * مرتين — مرة في ثانية ومرة بعد ربع ساعة.
 *
 * المفتاح هو نفسه اللي في SPEC 12.1: `<collection>:<docId>:<createdAt>`.
 */
object EventLog {

    private const val PREFS = "clinic_event_log"
    private const val K_SEEN = "seen"
    private const val KEEP = 200

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun key(collection: String, docId: String, createdAt: String): String =
        collection + ":" + docId + ":" + createdAt

    fun key(collection: String, doc: DocumentSnapshot): String =
        key(collection, doc.id, doc.getString("createdAt") ?: doc.getString("updatedAt") ?: "")

    fun wasSeen(ctx: Context, key: String): Boolean = load(ctx).contains(key)

    fun markSeen(ctx: Context, key: String) {
        val all = load(ctx).toMutableList()
        if (all.contains(key)) return
        all.add(key)
        while (all.size > KEEP) all.removeAt(0)
        prefs(ctx).edit().putString(K_SEEN, all.joinToString("\n")).apply()
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().remove(K_SEEN).apply()
    }

    private fun load(ctx: Context): List<String> {
        val raw = prefs(ctx).getString(K_SEEN, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").filter { it.isNotBlank() }
    }
}

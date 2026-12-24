package com.drbadr.myclinic.core

import android.content.Context
import java.time.ZonedDateTime

/**
 * اللي اتبعت خلاص — عشان نفس التذكير ما ييجيش مرتين.
 *
 * في التطبيق القديم كان اسمه `SentLog` بنفس الفكرة (آخر 200 مفتاح). المفتاح بيتحسب
 * من الحاجة اللي التذكير بيتكلم عنها (تاريخ اليوم، علامة تأخير المريض، شهر التقرير)،
 * فإعادة تشغيل نفس الجولة — أو فتح التطبيق بعد ما المنبّه فات — مابتكررش الإشعار.
 */
object ReminderLog {

    private const val PREFS = "clinic_reminder_log"
    private const val K_SENT = "sent"
    private const val KEEP = 200

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun wasSent(ctx: Context, key: String): Boolean = load(ctx).containsKey(key)

    fun markSent(ctx: Context, key: String, at: ZonedDateTime) {
        val all = load(ctx)
        all[key] = at.toInstant().toEpochMilli()
        while (all.size > KEEP) all.remove(all.keys.first())
        save(ctx, all)
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().remove(K_SENT).apply()
    }

    private fun load(ctx: Context): LinkedHashMap<String, Long> {
        val raw = prefs(ctx).getString(K_SENT, "") ?: ""
        val out = LinkedHashMap<String, Long>()
        for (line in raw.split("\n")) {
            if (line.isBlank()) continue
            val cut = line.lastIndexOf('\t')
            if (cut <= 0) continue
            out[line.substring(0, cut)] = line.substring(cut + 1).toLongOrNull() ?: 0L
        }
        return out
    }

    private fun save(ctx: Context, all: Map<String, Long>) {
        val text = all.entries.joinToString("\n") { it.key + "\t" + it.value }
        prefs(ctx).edit().putString(K_SENT, text).apply()
    }
}

package com.drbadr.myclinic.platform

import com.drbadr.myclinic.core.KeyValueStore

/**
 * نفس شكل `platform/PrefsStore.kt` بالحرف، بذاكرة بدل SharedPreferences.
 *
 * مكانه في الستبات مش في `real/` لأنه غلاف أندرويد: العقل في `core/` بيسأل عن
 * [KeyValueStore]، والتنفيذ الحقيقي بيتحقن من برّه. الهارنس بيشتغل على JVM، فبيحقن ده.
 */
class PrefsStore(val ctx: android.content.Context, val name: String) : KeyValueStore {
    private val map = HashMap<String, Any>()
    override fun getString(key: String): String? = map[key] as? String
    override fun putString(key: String, value: String?) { if (value == null) map.remove(key) else map[key] = value }
    override fun getLong(key: String, fallback: Long): Long = map[key] as? Long ?: fallback
    override fun putLong(key: String, value: Long) { map[key] = value }
    override fun remove(key: String) { map.remove(key) }
    override fun clear() = map.clear()
}

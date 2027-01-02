package com.drbadr.myclinic.platform

import android.content.Context
import com.drbadr.myclinic.core.KeyValueStore

/**
 * التنفيذ الحقيقي لـ[KeyValueStore] على SharedPreferences.
 *
 * مكانه هنا مش في `core/` عن قصد (قاعدة الدكتور ٢/١): العقل يفضل من غير أندرويد،
 * والشاشات هي اللي بتعرف السياق. الاسم بييجي من ثابت في `core` عشان الفحص الساكن
 * (S32) يفضل شايف كل ملف تفضيلات ومصنّفه.
 */
class PrefsStore(ctx: Context, name: String) : KeyValueStore {

    private val prefs = ctx.applicationContext.getSharedPreferences(name, Context.MODE_PRIVATE)

    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String?) {
        prefs.edit().apply { if (value == null) remove(key) else putString(key, value) }.apply()
    }

    override fun getLong(key: String, fallback: Long): Long = prefs.getLong(key, fallback)

    override fun putLong(key: String, value: Long) {
        prefs.edit().putLong(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }
}

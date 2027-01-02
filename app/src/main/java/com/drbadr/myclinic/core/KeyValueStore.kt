package com.drbadr.myclinic.core

/**
 * تخزين مفاتيح وقيم — **من غير أندرويد**.
 *
 * «العقل» في `core/` بيمشي على قاعدة الدكتور (٢/١): مفيش `import android.*`، ومفيش
 * `Context` في التوقيعات العامة، عشان لو جاء آيفون بعدين تبقى الشاشات بس اللي تتغيّر.
 * التطبيق بيحقن تنفيذ حقيقي (SharedPreferences) من برّه `core`، والتست بيحقن تنفيذ
 * في الذاكرة — والمنطق مايفرقش.
 */
interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String?)
    fun getLong(key: String, fallback: Long): Long
    fun putLong(key: String, value: Long)
    fun remove(key: String)
    fun clear()
}

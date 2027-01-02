package android.content

interface SharedPreferences {
    /**
     * `getAll()` الحقيقي. `Outbox.slots` بيمر على `p.all.keys` عشان يلاقي الخانات
     * الجانبية — من غير الخاصية دي الهارنس مابيتجمّعش خالص (٣ يناير: ١٧ خطأ
     * `unresolved reference 'all'` في `real/Outbox.kt:253`).
     */
    val all: Map<String, Any?>
    fun getString(key: String, def: String?): String?
    fun getBoolean(key: String, def: Boolean): Boolean
    fun getLong(key: String, def: Long): Long
    fun getInt(key: String, def: Int): Int
    fun contains(key: String): Boolean
    fun edit(): Editor
    interface Editor {
        fun putString(k: String, v: String?): Editor
        fun putBoolean(k: String, v: Boolean): Editor
        fun putInt(k: String, v: Int): Editor
        fun putLong(k: String, v: Long): Editor
        fun remove(k: String): Editor
        fun clear(): Editor
        fun apply()
        fun commit(): Boolean
    }
}

class MemPrefs : SharedPreferences {
    val map = linkedMapOf<String, Any?>()
    override val all: Map<String, Any?> get() = map.toMap()
    override fun getString(key: String, def: String?): String? = map[key] as? String ?: def
    override fun getBoolean(key: String, def: Boolean): Boolean = map[key] as? Boolean ?: def
    override fun getLong(key: String, def: Long): Long = map[key] as? Long ?: def
    override fun getInt(key: String, def: Int): Int = map[key] as? Int ?: def
    override fun contains(key: String): Boolean = map.containsKey(key)
    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private val ops = linkedMapOf<String, Any?>()
        private val dels = mutableListOf<String>()
        override fun putString(k: String, v: String?) = apply { ops[k] = v }
        override fun putBoolean(k: String, v: Boolean) = apply { ops[k] = v }
        override fun putInt(k: String, v: Int) = apply { ops[k] = v }
        override fun putLong(k: String, v: Long) = apply { ops[k] = v }
        override fun remove(k: String) = apply { dels.add(k) }
        override fun clear() = apply { dels.addAll(map.keys) }
        override fun apply() { dels.forEach { map.remove(it) }; ops.forEach { (k, v) -> map[k] = v } }
        override fun commit(): Boolean { apply(); return true }
    }
}

open class Context {
    /** النسخة الاحتياطية بتكتب ملف مؤقت في الكاش قبل الرفع. */
    val cacheDir: java.io.File get() = java.io.File(System.getProperty("java.io.tmpdir") ?: "/tmp")
    private val prefs = mutableMapOf<String, MemPrefs>()

    /**
     * الشبكة اللي النظام بيردّ بيها على `getSystemService`. `null` (الافتراضي) = الجهاز
     * مابيردّش عن الشبكة خالص، و`NetWatch.online` بترجع false — فالسيناريوهات القديمة
     * مابتعملش أي نداء خارجي، والسيناريو اللي بيقيس النبضة بيحط شبكة بعينها.
     */
    var connectivity: android.net.ConnectivityManager? = null

    val applicationContext: Context get() = this
    fun getSharedPreferences(name: String, mode: Int): SharedPreferences = prefs.getOrPut(name) { MemPrefs() }
    fun raw(name: String): MemPrefs = prefs.getOrPut(name) { MemPrefs() }
    fun getSystemService(name: String): Any? = when (name) {
        CONNECTIVITY_SERVICE -> connectivity
        else -> null
    }
    companion object {
        const val MODE_PRIVATE = 0
        const val CONNECTIVITY_SERVICE = "connectivity"
    }
}

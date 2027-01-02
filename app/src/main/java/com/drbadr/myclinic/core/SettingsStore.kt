package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.time.Instant

/**
 * SettingsStore — كل اللي شاشة الإعدادات بتكتبه، في مكان واحد.
 *
 * المصدر: التطبيق القديم `SettingsPage.java` (كل نص وكل حمولة منقولة منه بالحرف):
 *   - بيانات العيادة  → مستند العيادة `clinics/main2` (name / phone / address / hours)
 *   - المستخدمين      → `clinics/main2/users/{uid}` (active / perms / role)
 *   - الخدمات         → `clinics/main2/services/{id}` (name / price / active)
 *   - الموافقة على مساعد → active:true + العشرة مفاتيح، منها 4 بس true
 *     (book, checkin, patients, prescribe) — نفس `approvalPayload()` في القديم.
 *
 * قاعدتان محفوظتان هنا حرفيًا من القديم:
 *   1. مفيش كتابة من غير `Cloud.isReady()` — النسخة التجريبية مالهاش سحابة، والكتابة
 *      عليها بترمي. الشاشة بتقول «السحابة مش مربوطة» بدل ما تكدب.
 *   2. الكتابة اللي بتفشل بتروح للطابور (Outbox) وبترجع `QUEUED` مش `FAILED` —
 *      الشاشة بتقول الحقيقة: «محفوظة على الجهاز وهتتبعت».
 */
object SettingsStore {

    /** المفاتيح العشرة بترتيبها ونصوصها من `SettingsPage.PERMS` (app.js:232-245)،
     *  وعليهم الحادي عشر اللي الدكتور قرره 25/12: شوف الأسعار والأرصدة من غير
     *  تسجيل فلوس. المفتاح ده مش في الصفحة لسه، وبيبدأ مقفول لكل مساعد. */
    val PERMS: List<Pair<String, String>> = listOf(
        "book" to "الحجز وتعديل المواعيد",
        "checkin" to "تسجيل الحضور والانتظار",
        "patients" to "عرض المرضى وملفاتهم",
        "accounts" to "الحسابات والمدفوعات والمديونيات",
        "reports" to "التقارير والأرباح",
        "prices" to "عرض الخدمات والأسعار",
        "expenses" to "المصروفات",
        "prescribe" to "كتابة الروشتات",
        "delete" to "حذف البيانات",
        "settings" to "الإعدادات والمستخدمين",
        // مفتاح جديد (طلبه ٣٠/١٢): رمز التحميل يظهر للمساعد ولا لأ. مقفول افتراضيًا —
        // مش في ASSISTANT_TRUE، فالمساعد مايشوفش الأيقونة ولا الرمز غير لما الدكتور يفتحه.
        "qr" to "إظهار رمز التحميل",
        // مفتاح ٢/١: تعديل خريطة الأسنان وخطة العلاج. مقفول افتراضيًا — مش في
        // ASSISTANT_TRUE، فالمساعد بيقرا الخريطة بس، والدكتور بيفتحه له لوحده.
        // قاعدة فايربيج بتفرضه كمان: أي طلب فيه `dental` لازم معاه المفتاح ده.
        Perms.DENTAL_EDIT to "تعديل خريطة الأسنان وخطة العلاج",
        Perms.MONEY_VIEW to "شوف الأسعار والأرصدة (من غير تسجيل فلوس)"
    )

    /** المفاتيح اللي بتتحط true لما المدير يوافق على طلب انضمام (`ASSISTANT_TRUE`). */
    private val ASSISTANT_TRUE = setOf("book", "checkin", "patients", "prescribe")

    /** عضو واحد زي ما هو مكتوب في `users/{uid}`. */
    data class Member(
        val uid: String,
        val email: String,
        val name: String,
        val role: String,
        val active: Boolean,
        val perms: Map<String, Boolean>
    ) {
        val isAdmin: Boolean get() = role == "admin"
    }

    // ------------------------------------------------------------------ إعدادات الجهاز

    private const val PREFS = "clinic_settings"
    /** مستند العيادة نفسه: «clinics/main2» — بند الطابور بمعرّف حقيقي، مش فاضي. */
    private const val CLINIC_DOC_COLLECTION = "clinics"
    private const val CLINIC_DOC_ID = "main2"

    private const val K_SYNC = "sync_enabled"      // لكل حساب: sync_enabled_<uid>
    private const val K_LAST_SYNC = "last_sync_at" // لكل حساب

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** المزامنة شغالة افتراضيًا — الإيقاف قرار صريح من المدير، مش حالة مبدئية. */
    fun syncEnabled(ctx: Context, uid: String?): Boolean =
        prefs(ctx).getBoolean(K_SYNC + "_" + (uid ?: "—"), true)

    fun setSyncEnabled(ctx: Context, uid: String?, on: Boolean, diag: Diagnostics? = null) {
        // القرار بيتحفظ الأول — الجدولة بعده محاولة، مش شرط.
        prefs(ctx).edit().putBoolean(K_SYNC + "_" + (uid ?: "—"), on).apply()
        // `SyncSchedule.ensure` بيحرس نفسه في النسخة التجريبية والقراءة فقط، لكن
        // `cancel` بينادي `WorkManager.getInstance` من غير حارس، فأي عملية الـ WorkManager
        // لسه ما اتظبطش فيها (اختبار وحدة، أو عملية اتقتلت قبل التهيئة) كانت بتوقع الدكتور
        // بدل ما توقف المزامنة.
        //
        // والفشل هنا **مش بيتسكت عنه**: القرار اتحفظ فوق فالمزامنة مش هتضيع، لكن سطر في
        // سجل الأخطاء بالسبب هو الفرق بين عطل بيتصلح ومزامنة واقفة أسبوع من غير ما حد يعرف.
        val failure = runCatching {
            if (on) SyncSchedule.ensure(ctx) else SyncSchedule.cancel(ctx)
        }.exceptionOrNull()
        if (failure != null) {
            diag?.record(
                Guards.SYNC,
                "جدولة المزامنة فشلت: " + (failure.message ?: failure.javaClass.simpleName),
                if (on) "المزامنة اتسجلت شغالة، والجدولة ماحصلتش" else "المزامنة اتسجلت موقوفة"
            )
        }
    }

    fun lastSyncAt(ctx: Context, uid: String?): Long =
        prefs(ctx).getLong(K_LAST_SYNC + "_" + (uid ?: "—"), 0L)

    fun markSynced(ctx: Context, uid: String?) {
        prefs(ctx).edit().putLong(K_LAST_SYNC + "_" + (uid ?: "—"), System.currentTimeMillis()).apply()
    }

    /**
     * «مسح البيانات من الجهاز ده» — بتمسح النسخة المحلية والطابور والسجل، ومابتلمسش
     * السحابة. النص ده مكتوب في الشاشة قبل الزرار: «البيانات على السحابة مش هتتمسح».
     */
    fun clearLocal(ctx: Context, state: com.drbadr.myclinic.ui.AppState): Boolean {
        Outbox.parkForSignOut()
        state.diag.clear()
        // الزر بيقول «امسح البيانات من الجهاز ده»، وسجل التنبيهات على الجهاز ده.
        // من غير السطر ده شارة الدرج بتفضل بعد المسح، والوعد يبقى ناقص.
        AlertLog.clear(ctx)
        (state.repo as? FirestoreRepo)?.reset()
        // **الكاش على القرص كمان** (جرد ١/١ ٥:٠٥ ص): `reset()` بيمسح الذاكرة بس،
        // والزر بيقول «امسح البيانات من الجهاز ده» — لازم يبقى ده صح.
        // **ونتيجة المسح بتترجع، مش بتتاكل** (٢/١): الزر بيقول «اتمسح» — لو الكاش
        // ممسحش، الشاشة لازم تقول كده بدل ما توعد بوعد مش صحيح.
        val cacheCleared = runCatching {
            kotlinx.coroutines.runBlocking { Cloud.wipeLocalCache() }
        }.isSuccess
        val p = prefs(ctx)
        // قرار المزامنة بيفضل بعد المسح، لكل حساب — مش لحساب الجلسة بس.
        //
        // قبل كده كنا بنحفظ قرار الحساب اللي داخل بس، ولو الجلسة مقفولة (uid=null)
        // المسح كان بيطير قرار كل الحسابات، والمزامنة ترجع شغالة لوحدها عند أول
        // دخول. ده مش قرار الدكتور: المزامنة بتاكل من حصة Firebase بتاعته، والرجوع
        // الصامت بتاعها بعد مسح هو بالظبط اللي ممنوع يحصل من غير ما يطلبه.
        // Map<String, Any> بصراحة: `p.all` بترجع Map<String, ?>، وputAll بتاعة
        // الـ Editor مش عارفة تستنتج النوع منها — النسخة الأولى من السطر ده مابنتش.
        val keepSync = p.all.filter { it.key.startsWith(K_SYNC) }
        p.edit().clear().apply()
        if (keepSync.isNotEmpty()) {
            // كتابة مفتاح مفتاح، مش putAll: نوعها بيتبني هنا بالكود، فمفيش استنتاج نوع
            // يفشل. القيم نفسها Boolean (قرار المزامنة)، والباقي متساب لأي نوع جاي.
            val e = p.edit()
            keepSync.forEach { (key, value) ->
                when (value) {
                    is Boolean -> e.putBoolean(key, value)
                    is String -> e.putString(key, value)
                    is Int -> e.putInt(key, value)
                    is Long -> e.putLong(key, value)
                    is Float -> e.putFloat(key, value)
                    else -> Unit
                }
            }
            e.apply()
        }
        state.bumpRevision()
        return cacheCleared
    }

    /**
     * تنضيف إعدادات الحساب من ملف `clinic_settings` — **من غير قرارات المزامنة**.
     *
     * بيتنادى من [SessionWipe] عند الخروج وعند دخول حساب تاني. اسم العيادة والتليفون
     * والمواعيد بتاعة الحساب اللي كان داخل، وقرار «المزامنة شغالة/واقفة» بتاع الجهاز
     * وصاحبه (نفس السبب اللي مكتوب في [clearLocal]).
     */
    fun forgetAccountPrefs(ctx: Context) {
        val p = prefs(ctx)
        val keep = p.all.filterKeys { it.startsWith(K_SYNC) }
        p.edit().clear().apply()
        if (keep.isEmpty()) return
        val e = p.edit()
        for ((key, value) in keep) {
            when (value) {
                is Boolean -> e.putBoolean(key, value)
                is String -> e.putString(key, value)
                is Int -> e.putInt(key, value)
                is Long -> e.putLong(key, value)
                is Float -> e.putFloat(key, value)
                else -> Unit
            }
        }
        e.apply()
    }

    // ------------------------------------------------------------------ قراءة المستخدمين

    /**
     * قايمة الأعضاء للمدير بس — والرفض بيتقال قبل أي قراءة.
     *
     * السبب (١/١): قاعدة `users` بقت «أدمن أو صاحب المستند»، وقواعد Firestore مش فلاتر.
     * يعني قراءة المجموعة كلها من حساب مساعد مش بترجع له مستنداته — بترجع
     * PERMISSION_DENIED للاستعلام كله، والشاشة كانت هتقول «القراءة فشلت» بدل ما تقول
     * الحقيقة: القايمة دي للمدير. الكارت أصلاً مابيترسمش لغير المدير
     * (`SettingsPage.kt`)، والحاجز ده بيمنع أي باب جديد يفتح الاستعلام من غير ما يسأل.
     *
     * `null` = مسموح. الدالة نقية عشان تتقاس من غير Firebase.
     */
    fun membersRefusal(isAdmin: Boolean): String? =
        if (isAdmin) null else "قايمة المستخدمين والصلاحيات للمدير بس"

    /**
     * كل الأعضاء من `clinics/main2/users`. `null` + سبب = القراءة فشلت، والشاشة بتقول
     * السبب — ممنوع تعرض «مفيش مستخدمين» لما اللي حصل إن القراءة فشلت.
     */
    fun loadMembers(isAdmin: Boolean, onDone: (List<Member>?, String?) -> Unit) {
        membersRefusal(isAdmin)?.let { why ->
            onDone(null, why)
            return
        }
        if (!Cloud.isReady()) {
            onDone(null, "السحابة مش مربوطة في النسخة دي")
            return
        }
        Cloud.db().document(Cloud.CLINIC_PATH).collection("users").get()
            .addOnSuccessListener { snap ->
                val list = snap.documents.map { d ->
                    val raw = d.get("perms") as? Map<*, *>
                    Member(
                        uid = d.id,
                        email = (d.getString("email") ?: "").trim(),
                        name = (d.getString("name") ?: d.getString("label") ?: "").trim(),
                        role = (d.getString("role") ?: "").trim(),
                        active = d.getBoolean("active") ?: false,
                        perms = raw?.entries
                            ?.filter { it.key is String }
                            ?.associate { (it.key as String) to (it.value == true) }
                            ?: emptyMap()
                    )
                }.sortedWith(compareBy({ if (it.isAdmin) 0 else 1 }, { it.email }))
                onDone(list, null)
            }
            .addOnFailureListener { e -> onDone(null, e.message ?: "القراءة فشلت") }
    }

    /**
     * حضور الحسابات — `clinics/main2/presence/{uid}` = `{online, at}`، اللي الصفحة
     * بتكتبه من ١٨/١٢. **قراءة واحدة** للكوليكشن لما كارت المستخدمين يتحمّل (مستند
     * صغير لكل حساب)، مفيش listener ومفيش كتابة: التطبيق لسه مابيكتبش حضوره.
     */
    /**
     * حضور الحسابات — **مستمع**، مش قراءة مرة واحدة.
     *
     * ليه: النقطة الخضرا في شاشة المستخدمين بتحسب «فاتح دلوقتي» من عمر آخر نبضة
     * (٢.٥ دقيقة). لما الخريطة كانت بتتقرا بـ`get()` مرة واحدة عند فتح الشاشة، الساعة
     * كانت بتتحرك والخريطة لأ — فبعد دقيقتين ونص **كل المساعدين بيبقوا حمرا وهم
     * فاتحين**، والنقطة كانت بتتصحح بس بالخروج والرجوع للشاشة.
     *
     * التكلفة: لقطة واحدة لكل نبضة. النبضة كل ٢.٥ دقيقة لكل جهاز فاتح، فده أرخص من
     * قراءة الكارت كله، وبيشتغل على المدير بس (الشاشة دي للمدير).
     *
     * بيرجّع المستمع عشان الشاشة تشيله في `onDispose` — مستمع بيفضل شغال بعد ما
     * الشاشة تقفل = قراءات على الفاضي.
     */
    fun watchPresence(
        onChange: (Map<String, Presence>, String?) -> Unit
    ): com.google.firebase.firestore.ListenerRegistration? {
        if (!Cloud.isReady()) {
            onChange(emptyMap(), "السحابة مش مربوطة في النسخة دي")
            return null
        }
        return Cloud.db().document(Cloud.CLINIC_PATH).collection("presence")
            .addSnapshotListener { snap, e ->
                if (e != null || snap == null) {
                    onChange(emptyMap(), e?.message ?: "القراءة فشلت")
                    return@addSnapshotListener
                }
                val map = snap.documents.associate { d ->
                    d.id to Presence(
                        uid = d.id,
                        online = d.getBoolean("online") ?: false,
                        atMillis = d.getTimestamp("at")?.toDate()?.time ?: 0L,
                        screen = d.getString("screen").orEmpty()
                    )
                }
                onChange(map, null)
            }
    }

    // ------------------------------------------------------------------ كتابة بيانات العيادة

    fun saveClinic(
        name: String,
        phone: String,
        address: String,
        hours: String,
        onDone: (WriteReceipt, String?) -> Unit
    ) {
        // معرّف حقيقي بدل "" — البند اللي في الطابور بمعرّف فاضي كان العامل بيرفضه
        // ويمسحه قبل الإرسال، فتغيير إعدادات العيادة من غير نت كان بيضيع في صمت.
        // «clinics/main2» هو نفس مستند العيادة اللي باقي الكود بيقراه.
        write(
            CLINIC_DOC_COLLECTION,
            CLINIC_DOC_ID,
            linkedMapOf(
                "name" to name.trim(),
                "phone" to phone.trim(),
                "address" to address.trim(),
                "hours" to hours.trim()
            ),
            onDone
        )
    }

    // ------------------------------------------------------------------ الخدمات والأسعار

    fun saveService(
        id: String,
        name: String,
        price: Double,
        active: Boolean,
        onDone: (WriteReceipt, String?) -> Unit
    ) {
        val docId = id.ifBlank { "sv-" + System.currentTimeMillis() }
        write(
            "services",
            docId,
            linkedMapOf(
                "name" to name.trim(), "price" to price, "active" to active,
                // **مين عدّل**: من غير السطر ده تغيير السعر مالوش صاحب، والإشعار
                // اللي بيقول «مين غيّر» ماكانش هيعرف يقول. (`write` بيكتب updatedAt بس.)
                "updatedBy" to (FirebaseAuth.getInstance().currentUser?.uid ?: "")
            ),
            onDone
        )
    }

    fun deleteService(id: String, onDone: (Boolean, String?) -> Unit) = deleteDoc("services", id, onDone)

    // ------------------------------------------------------------------ المستخدمين

    fun setUserActive(uid: String, active: Boolean, onDone: (WriteReceipt, String?) -> Unit) {
        write("users", uid, linkedMapOf("active" to active), onDone)
    }

    fun savePermissions(
        uid: String,
        perms: Map<String, Boolean>,
        onDone: (WriteReceipt, String?) -> Unit
    ) {
        val full = linkedMapOf<String, Any?>()
        for ((key, _) in PERMS) full[key] = perms[key] == true
        write("users", uid, linkedMapOf("perms" to full), onDone)
    }

    /** الموافقة على طلب انضمام — نفس `approvalPayload()` في القديم بالحرف. */
    fun approveUser(uid: String, onDone: (WriteReceipt, String?) -> Unit) {
        val perms = linkedMapOf<String, Any?>()
        for ((key, _) in PERMS) perms[key] = ASSISTANT_TRUE.contains(key)
        write("users", uid, linkedMapOf("active" to true, "perms" to perms), onDone)
    }

    fun removeUser(uid: String, onDone: (Boolean, String?) -> Unit) = deleteDoc("users", uid, onDone)

    /**
     * مستند مساعد جديد — نفس حمولة القديم بالحرف: `role: assistant`، `active: false`،
     * `perms: {}`. بيتكتب **قبل** الخروج، لأن قواعد Firestore بتربط الكتابة بالحساب
     * اللي بيكتب: بعد الخروج مفيش صلاحية.
     */
    suspend fun createAssistantDoc(uid: String, email: String, name: String) {
        if (!Cloud.isReady()) return
        val body = linkedMapOf<String, Any?>(
            "email" to email,
            "name" to name,
            "role" to "assistant",
            "active" to false,
            "perms" to emptyMap<String, Boolean>(),
            "createdAt" to Instant.now().toString()
        )
        runCatching {
            Cloud.db().document(Cloud.CLINIC_PATH).collection("users").document(uid)
                .set(body, SetOptions.merge()).await()
        }
    }

    /**
     * **اسم المستخدم على مستند العضوية.** (طلبه ٢٩/١٢ ٢٣:١٤)
     *
     * الحساب اللي اتعمل من الصفحة مستنده فيه الإيميل بس، فتنبيه النشاط كان بيقول
     * «مساعد» بدل اسمه: `presence.name` بياخد `who.name` من هنا، و`EventPoster.userName`
     * بيقرا نفس الحقل. حقل واحد بيتكتب مرة، والتلاتة يقرّوه.
     */
    suspend fun setUserName(uid: String, name: String) {
        if (!Cloud.isReady() || uid.isBlank()) return
        runCatching {
            Cloud.db().document(Cloud.CLINIC_PATH).collection("users").document(uid)
                .set(mapOf("name" to name.trim()), SetOptions.merge()).await()
        }
    }

    // ------------------------------------------------------------------ كلمة السر

    sealed interface PasswordResult {
        data object Ok : PasswordResult
        data class Failed(val message: String) : PasswordResult
    }

    /**
     * شرط الباسورد الجديد — **سياسة واحدة** ([NewPasswordRules]) للشاشة الإجبارية
     * وللتغيير من الإعدادات. قبل كده الإعدادات كانت بتقبل ٦ حروف بس، والتسجيل كمان،
     * فاللي الدكتور ظبّطه على الشاشة الإجبارية كان بيتلف من باب تاني (مراجعة ١/١).
     *
     * `null` = سليم. الدالة نقية عشان تتقاس من غير Firebase.
     */
    fun changeProblem(current: String, next: String, confirm: String = next): String? =
        NewPasswordRules.problem(current, next, confirm)

    /** تغيير كلمة السر: تأكيد بالباسورد الحالي الأول، وبعدها التغيير. */
    suspend fun changePassword(current: String, next: String): PasswordResult {
        // السياسة قبل أي نداء شبكة: الباسورد الضعيف مابيوصلش لفايربيز أصلاً.
        changeProblem(current, next, next)?.let { return PasswordResult.Failed(it) }
        val auth = try { Cloud.auth() } catch (e: Exception) {
            return PasswordResult.Failed("السحابة مش مربوطة في النسخة دي")
        }
        val user = auth.currentUser
            ?: return PasswordResult.Failed("مفيش حساب داخل — ادخل الأول")
        val email = user.email ?: return PasswordResult.Failed("الحساب مالوش إيميل")
        if (current.isBlank()) return PasswordResult.Failed("اكتب كلمة السر الحالية")
        return try {
            user.reauthenticate(EmailAuthProvider.getCredential(email, current)).await()
            user.updatePassword(next).await()
            PasswordResult.Ok
        } catch (e: Exception) {
            PasswordResult.Failed(passwordError(e.message ?: ""))
        }
    }

    /**
     * لينك الاسترجاع.
     *
     * **الإيميل غير المسجل مش خطأ:** فايربيز بترفضه بـ`user-not-found`، والرد عليه
     * بخطأ معناه إن الشاشة بقت أداة تقول مين له حساب في العيادة. الشاشة أصلاً بتوعد
     * بـ«لو الإيميل مسجل، اللينك هيوصلك»، فالمسجل وغير المسجل بياخدوا نفس الرد.
     */
    suspend fun sendResetLink(email: String): PasswordResult {
        val auth = try { Cloud.auth() } catch (e: Exception) {
            return PasswordResult.Failed("السحابة مش مربوطة في النسخة دي")
        }
        if (email.isBlank()) return PasswordResult.Failed("اكتب الإيميل الأول")
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            PasswordResult.Ok
        } catch (e: Exception) {
            val raw = e.message ?: ""
            // `null` = اتعامل كإنه اتبعت (نفس الرد للمسجل وغير المسجل).
            AuthMessages.resetLink(raw)?.let { return PasswordResult.Failed(it) }
            PasswordResult.Ok
        }
    }

    /**
     * كود Firebase → جملة عربية واحدة مفهومة.
     *
     * الرسائل نفسها بقت في [AuthMessages]: نسخة واحدة للدخول والتغيير والاسترجاع،
     * ومفيش فرع بيرجّع «الإيميل ده مش مسجل» (ده كان تسريب وجود الحساب).
     */
    fun passwordError(raw: String): String = AuthMessages.change(raw)

    // ------------------------------------------------------------------ المحرّك

    /**
     * كتابة واحدة: سحابة أولاً، ولو فشلت → الطابور. بترجع إيصال عشان الشاشة تقول
     * الحقيقة («اتحفظت» أو «متحفظتش وهتتبعت»)، ومش بتقول «اتحفظت» قبل ما السحابة ترد.
     */
    private fun write(
        collection: String,
        id: String,
        fields: Map<String, Any?>,
        onDone: (WriteReceipt, String?) -> Unit
    ) {
        if (BuildConfig.READ_ONLY) {
            onDone(WriteReceipt(collection, id, WriteState.FAILED), "نسخة قراءة فقط — الكتابة ممنوعة")
            return
        }
        if (!Cloud.isReady()) {
            onDone(WriteReceipt(collection, id, WriteState.FAILED), "السحابة مش مربوطة في النسخة دي")
            return
        }
        val clean = fields.filterValues { it != null }
        val now = Instant.now().toString()
        val body = LinkedHashMap<String, Any?>(clean)
        body["updatedAt"] = now
        val doc = if (id.isBlank() || (collection == CLINIC_DOC_COLLECTION && id == CLINIC_DOC_ID)) {
            Cloud.db().document(Cloud.CLINIC_PATH)
        } else Cloud.db().document(Cloud.CLINIC_PATH).collection(collection).document(id)
        doc.set(body, SetOptions.merge())
            .addOnSuccessListener {
                Outbox.remove(collection, id)
                onDone(WriteReceipt(collection, id, WriteState.ACKED), null)
            }
            .addOnFailureListener { e ->
                // رفض نهائي: مفيش معنى للطابور، ومفيش معنى نقول «هتتبعت».
                if (terminalRefusal(e)) {
                    onDone(
                        WriteReceipt(collection, id, WriteState.FAILED),
                        "السيرفر رفض الكتابة (${refusalCode(e)}) — مش هتتبعت"
                    )
                    return@addOnFailureListener
                }
                // الختم بـ uid الحساب الحالي: الطابور بيتبعت للحساب اللي كتبه بس.
                val who = runCatching { Cloud.auth().currentUser?.uid }.getOrNull() ?: ""
                Outbox.enqueue(collection, id, body, who)
                Outbox.schedule()
                onDone(
                    WriteReceipt(collection, id, WriteState.QUEUED),
                    "متحفظتش على السحابة — محفوظة على الجهاز وهتتبعت: ${e.message}"
                )
            }
    }

    private fun deleteDoc(collection: String, id: String, onDone: (Boolean, String?) -> Unit) {
        if (BuildConfig.READ_ONLY) { onDone(false, "نسخة قراءة فقط — المسح ممنوع"); return }
        if (!Cloud.isReady()) { onDone(false, "السحابة مش مربوطة في النسخة دي"); return }
        if (id.isBlank()) { onDone(false, "مفيش معرّف"); return }
        Cloud.db().document(Cloud.CLINIC_PATH).collection(collection).document(id).delete()
            .addOnSuccessListener { onDone(true, null) }
            .addOnFailureListener { e -> onDone(false, e.message ?: "المسح فشل") }
    }
}

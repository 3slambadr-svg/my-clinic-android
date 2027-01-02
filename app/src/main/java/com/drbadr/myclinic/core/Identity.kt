package com.drbadr.myclinic.core

import com.drbadr.myclinic.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * الهوية والصلاحيات.
 *
 * القاعدة الحاكمة: السلطة مصدرها اتنين بس — مستند العيادة بيسمّي الحساب ownerUid،
 * أو مستند العضوية بيقول admin و active. مفيش سلطة من غياب حاجة.
 */
enum class Role { ADMIN, ASSISTANT }

/** مستند العيادة: clinics/main2 — الحقول اللي بنستخدمها. */
/**
 * مستند العيادة `clinics/main2` — نفس أسماء الحقول اللي في الصفحة:
 * `name` و`phone` و`address` و`hours`، و`overdueDays` جوه `settings`.
 * الأسماء دي بتتكتب في رسالة الواتساب، فمصدرها الصفحة مش تخمين.
 */
data class ClinicDoc(
    val ownerUid: String?,
    val name: String = "",
    val subtitle: String = "",
    val phone: String = "",
    val address: String = "",
    val hours: String = ""
)

/** مستند العضوية: clinics/main2/users/{uid} */
data class Membership(
    val uid: String,
    val email: String,
    val role: Role?,
    val active: Boolean,
    val perms: Map<String, Boolean>,
    /** اسم صاحب الحساب زي ما هو مكتوب في `users/{uid}`. فاضي = نرجع للإيميل. */
    val name: String = ""
)

/**
 * الاسم اللي الهيدر بيكتبه: اسم المستند، ولو فاضي الإيميل.
 *
 * الدالة هنا مش في `Shell.kt` عشان تتفحص باختبار وحدة من غير Activity — القاعدة
 * (اسم حقيقي بتاع الحساب، ومفيش اسم حد تاني) هي اللي بتتفحص، مش الرسم.
 */
fun displayNameOf(id: IdentityState.Ready): String = id.name.ifBlank { id.email }

sealed interface IdentityState {
    /** لسه بتتحدد — الشاشة بتعرض هيكل تحميل، ممنوع أي بيانات مريض. */
    data object Unknown : IdentityState
    data object SignedOut : IdentityState
    data class Ready(
        val uid: String,
        val email: String,
        val role: Role,
        val perms: Map<String, Boolean>,
        /** اسم اللي داخل — ده اللي الهيدر بيكتبه. فاضي = الهيدر بيرجع للإيميل. */
        val name: String = ""
    ) : IdentityState
    /** الحساب موجود بس مش مفعّل من الدكتور. */
    data class Inactive(val email: String) : IdentityState
    /** مفيش عضوية، أو الدور مش معروف. */
    data class Failed(val cause: String) : IdentityState
}

object Identity {

    /**
     * قراءة الهوية: مستندين بس. ممنوع تدخل هنا أي مجموعة مرضى، وممنوع أي بوابة
     * (عدّاد قراءات، انتظار تحميل، مزامنة مقفولة) توقفها.
     */
    fun resolve(clinic: ClinicDoc?, member: Membership?, uid: String? = null): IdentityState {
        // المالك مرساته مستند العيادة نفسه: `ownerUid` كفاية عشان ياخد عيادته،
        // فمستند عضويته لو اتمسح مايقفلوش بره عيادته (SPEC 3.1: الرفض ده لغير المالك).
        //
        // و`uid` هنا مش تفصيلة: من غيرها «مفيش مستند عضوية» كان معناه «مدير» لأي حد،
        // لأن الدالة مش عارفة مين اللي بيسأل. السلطة ممنوع تيجي من غياب حاجة — لازم
        // اللي بيسأل يكون هو نفسه الـ`ownerUid` عشان الغياب يبقى سلطة.
        val ownerUid = clinic?.ownerUid
        val me = member?.uid ?: uid
        val isOwner = !ownerUid.isNullOrBlank() && me != null && me == ownerUid
        if (member == null) {
            if (isOwner) {
                return IdentityState.Ready(me.orEmpty(), "", Role.ADMIN, emptyMap(), clinic?.name.orEmpty())
            }
            return IdentityState.Failed("مفيش مستند عضوية للحساب ده في العيادة")
        }
        // صاحب العيادة بيتعرّف عليه من مستند العيادة، وده مرساة موجودة.
        // عضوياته هو شخصياً لو فيها active=false مش بتقفله بره عيادته —
        // والقرار ده بيتسجل في السجل، مش بيتنفذ بصمت.
        if (!member.active && !isOwner) {
            return IdentityState.Inactive(member.email)
        }
        val role = when {
            isOwner -> Role.ADMIN
            member.role == Role.ADMIN -> Role.ADMIN
            member.role == Role.ASSISTANT -> Role.ASSISTANT
            else -> return IdentityState.Failed("دور الحساب مش معروف — لازم الدكتور يحدده")
        }
        return IdentityState.Ready(member.uid, member.email, role, member.perms, member.name)
    }
}

/**
 * قراءة الهوية من السحابة: **قراءتين بس** عند الفتح.
 *   1. مستند العيادة `clinics/main2` — عشان `ownerUid` (واسم العيادة للطباعة).
 *   2. مستند العضوية `clinics/main2/users/{uid}` — الدور والصلاحيات.
 * مفيش مستند عضوية = رفض صريح، ممنوع الرجوع لصلاحية مدير.
 * والدور بيتطابق بالاسم بالحرف: دور مش معروف = رفض، مش افتراض.
 */
object IdentityReader {

    /** سبب فشل القراءة: الشبكة مش عارفة توصل، ولا السحابة قالت «لأ»؟ */
    const val NET_PREFIX = "مش عارفين نقرا"

    /**
     * السحابة قالت «لأ»: صلاحية مسحوبة، أو حساب مش مصدَّق. ده **رد**، مش انقطاع.
     * قبل كده الاتنين كانوا بيرجعوا بنفس النص، و`looksLikeNetwork` كان بيقرا
     * الرفض على إنه انقطاع، فالتطبيق كان بيفتح بآخر هوية محفوظة — يعني مساعد
     * الدكتور لما يتشال من الكونسول كان جهازه يفضل فاتح العيادة بالحجوزات
     * والمرضى والفلوس. سحب الصلاحية اللي مابيتنفّذش أسوأ من إنه مايتسحبش.
     */
    const val DENIED_PREFIX = "السحابة رفضت الصلاحية"

    /**
     * الأكواد اللي معناها «السحابة قالت لأ» - بالاسم، مش بالـenum.
     *
     * السبب إن الدالة دي بتتقاس على JVM عادي: بناء `FirebaseFirestoreException`
     * في تست وحدة بيفشل بـ`ExceptionInInitializerError` (شوف
     * acceptance#641: خمس فشلات، كلها من السطر اللي كان بيبني الاستثناء).
     * فالقاعدة نفسها (أنهي كود = رفض) بتتقال بالاسم، وبتتقاس؛ والتحويل من
     * الاستثناء للكود سطر واحد بيتجمّع مع التطبيق.
     */
    internal fun isDeniedCode(name: String?): Boolean =
        name == "PERMISSION_DENIED" || name == "UNAUTHENTICATED"

    /** الرد اللي مالوش علاقة بالشبكة بيتقال صريح، والباقي انقطاع. */
    fun causePrefix(e: Throwable): String {
        var t: Throwable? = e
        var depth = 0
        while (t != null && depth < 6) {
            val code = (t as? FirebaseFirestoreException)?.code
            if (isDeniedCode(code?.name)) return DENIED_PREFIX
            t = t.cause
            depth++
        }
        return NET_PREFIX
    }

    suspend fun load(uid: String, email: String): IdentityState {
        val clinicRef = Cloud.db().document(Cloud.CLINIC_PATH)
        val clinicSnap = try {
            clinicRef.get().await()
        } catch (e: Exception) {
            return IdentityState.Failed(
                "${causePrefix(e)} بيانات العيادة: ${e.message ?: "سبب غير معروف"}"
            )
        }
        val clinic = clinicOf(clinicSnap)
        val memberSnap = try {
            clinicRef.collection("users").document(uid).get().await()
        } catch (e: Exception) {
            return IdentityState.Failed(
                "${causePrefix(e)} صلاحيات الحساب: ${e.message ?: "سبب غير معروف"}"
            )
        }
        return stateOf(uid, email, clinic, memberOf(uid, email, memberSnap))
    }

    /** مستند العيادة من لقطة — نفس الحقول اللي كانت بتتقرا جوه [load]. */
    fun clinicOf(snap: com.google.firebase.firestore.DocumentSnapshot): ClinicDoc = ClinicDoc(
        ownerUid = snap.getString("ownerUid"),
        name = snap.getString("name").orEmpty(),
        subtitle = snap.getString("subtitle").orEmpty(),
        phone = snap.getString("phone").orEmpty(),
        address = snap.getString("address").orEmpty(),
        hours = snap.getString("hours").orEmpty()
    )

    /**
     * الحقول الخام لمستند العضوية → [Membership]. قواعد القراية كلها هنا، في مكان واحد.
     *
     * الدالة دي بتتاخد بالقيم مش باللقطة عشان تتفحص باختبار وحدة من غير Firestore،
     * والمستمع اللحظي بيعدّي عليها هو كمان — مصدرين، محلّل واحد.
     */
    fun memberOf(
        uid: String,
        email: String,
        exists: Boolean,
        role: String?,
        active: Boolean?,
        permsRaw: Map<*, *>?,
        memberEmail: String?,
        name: String?,
        label: String?
    ): Membership? {
        if (!exists) return null
        val roleValue = when (role.orEmpty().trim()) {
            "admin" -> Role.ADMIN
            "assistant" -> Role.ASSISTANT
            else -> null            // مش معروف = رفض في Identity.resolve، مش مدير
        }
        val perms = permsRaw
            ?.mapNotNull { (k, v) -> (k as? String)?.let { key -> key to (v == true) } }
            ?.toMap()
            ?: emptyMap()
        return Membership(
            uid = uid,
            email = memberEmail ?: email,
            role = roleValue,
            active = active ?: false,
            perms = perms,
            // نفس اللي شاشة «المستخدمين والصلاحيات» بتقراه (`SettingsStore.Member`):
            // `name` و`label` بديلين في الصفحة، فبنقرا الاتنين.
            name = (name ?: label ?: "").trim()
        )
    }

    /** نفس [memberOf] من لقطة Firestore — نفس الحقول، ونفس الترتيب، مفيش نسخة تانية. */
    fun memberOf(
        uid: String,
        email: String,
        snap: com.google.firebase.firestore.DocumentSnapshot
    ): Membership? = memberOf(
        uid = uid,
        email = email,
        exists = snap.exists(),
        role = snap.getString("role"),
        active = snap.getBoolean("active"),
        permsRaw = snap.get("perms") as? Map<*, *>,
        memberEmail = snap.getString("email"),
        name = snap.getString("name"),
        label = snap.getString("label")
    )

    /**
     * الهوية من مستند العيادة ومستند العضوية بعد ما اتقراوا.
     *
     * مسار واحد: [load] (قراية شبكة عند الدخول) و[MembershipWatch] (لقطة لحظية)
     * بيعملوا الحساب من هنا، فمفيش نسخة تانية من قواعد الهوية.
     */
    fun stateOf(uid: String, email: String, clinic: ClinicDoc, member: Membership?): IdentityState {
        if (member == null) {
            // المالك: مستند العيادة بيديله السلطة، فمستند عضويته مش شرط وجوده.
            val owner = clinic.ownerUid
            if (!owner.isNullOrBlank() && owner == uid) {
                return IdentityState.Ready(uid, email, Role.ADMIN, emptyMap(), clinic.name)
            }
            return IdentityState.Failed("الحساب ده متفعّلش في العيادة — كلّم الدكتور يضيفه")
        }
        return Identity.resolve(clinic, member, uid)
    }
}

/**
 * مستمع لحظي على مستند العضوية: الصلاحية اللي بتتغيّر من جهاز الدكتور بتوصل **وهو فاتح**.
 *
 * الدكتور ٣٠/١٢ ٠٢:٣٧: «لما بفعل للمساعد صلاحيه مثلا الإعدادات وهو في التطبيق مش بتشتغل
 * غير لما يقفله ويفتحه. طيب لو شلتها برضو مش بتتشال غير لما يقفل التطبيق».
 * السبب: [IdentityReader.load] بتقرا مرة واحدة عند الدخول، ومفيش مستمع على المستند.
 *
 * كل تغيير بيتحسب من **نفس اللقطة** اللي وصلت، عن طريق [IdentityReader.stateOf] و
 * [IdentityReader.memberOf] — نفس الدالة اللي [load] بيستخدمها، فمفيش نسخة تانية
 * من قواعد القراءة (مصدرين، محلّل واحد).
 */
object MembershipWatch {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var reg: ListenerRegistration? = null

    /** مستند العيادة، مقروء مرة واحدة وبعدها بيفضل هنا: اللقطة بتخص مستند العضوية بس. */
    private var clinic: ClinicDoc? = null
    private var watchedUid = ""

    fun start(uid: String, email: String, onChange: (IdentityState) -> Unit) {
        stop()
        if (uid.isBlank()) return
        watchedUid = uid
        reg = runCatching {
            Cloud.db().document(Cloud.CLINIC_PATH).collection("users").document(uid)
                .addSnapshotListener { snap, err ->
                    if (err != null || snap == null) return@addSnapshotListener
                    val mine = snap
                    scope.launch {
                        // اللقطة بتحمل كل حقول العضوية، فالتغيير بيتحسب من غير أي قراية
                        // شبكة تانية. قبل كده كان كل تغيير بيعيد `load` (قرايتين)،
                        // والتأخير فيهم هو اللي كان بيخلي الصلاحية تبان مش لحظية.
                        val c = clinic ?: clinicOnce()
                        if (c == null) {
                            // العيادة نفسها مش مقروءة: نفس مسار الدخول بالحرف.
                            onChange(IdentityReader.load(uid, email))
                            return@launch
                        }
                        if (watchedUid != uid) return@launch
                        val member = IdentityReader.memberOf(uid, email, mine)
                        onChange(IdentityReader.stateOf(uid, email, c, member))
                    }
                }
        }.getOrNull()
    }

    /** قراية العيادة مرة واحدة (أول تغيير بس). فشلها = نرجع لمسار [IdentityReader.load]. */
    private suspend fun clinicOnce(): ClinicDoc? = try {
        val snap = Cloud.db().document(Cloud.CLINIC_PATH).get().await()
        IdentityReader.clinicOf(snap).also { clinic = it }
    } catch (e: Exception) {
        null
    }

    fun stop() {
        runCatching { reg?.remove() }
        reg = null
        clinic = null
        watchedUid = ""
    }
}

/**
 * آخر هوية سليمة، محفوظة على الجهاز.
 *
 * القراءة الحقيقية بتحتاج نت: `IdentityReader.load` بتقرا مستند العيادة ومستند العضوية.
 * من غير نت بترجع Failed، والتطبيق كان بيقف بره العيادة — والدكتور اللي في العيادة من
 * غير نت مابيقدرش يشوف مرضاه، وده أسوأ من إنه يفتح بآخر صلاحيات معروفة.
 *
 * **مش بديل عن القراءة**: بتُستخدم بس لما القراءة تفشل بسبب الشبكة، ومش لما تفشل لأن
 * الحساب مش متفعّل — الحساب المشال لازم يتقفل، مش يفتح بالنسخة القديمة.
 */
object IdentityCache {

    private const val PREFS = "identity_cache"

    private fun prefs(ctx: android.content.Context) =
        ctx.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)

    /**
     * الاسم محفوظ **على الجهاز** كمان.
     *
     * `firestore.rules` بتمنع غير الأدمن من تعديل مستنده، فالمساعد بياخد
     * PERMISSION_DENIED على `setUserName`، والاسم ما بيتحفظش في السحابة — فحوار «اسمك إيه؟»
     * بيرجع كل فتحة (شكوى الدكتور ٢٠:٠١: «كل ما يدخل يطلب يدخل اسمه»). الاسم بيتحفظ هنا
     * كمان، والقراءة بتستخدمه لما السحابة ترجع اسم فاضي.
     */
    fun saveName(ctx: android.content.Context, uid: String, name: String) {
        if (uid.isBlank() || name.isBlank()) return
        // الاسم بيتخزن مشفّر زي باقي الكاش: ده اسم مريض/طبيب ومعرّف حساب، ومفيش سبب
        // يقع نص عادي جنب باقي الحاجة المشفّرة.
        EncryptedPrefs.write(ctx, prefs(ctx), "name:" + uid, name.trim(),
            EncryptedPrefs.KeystoreSealer, false)
    }

    fun nameOf(ctx: android.content.Context, uid: String): String? =
        EncryptedPrefs.read(ctx, prefs(ctx), "name:" + uid, EncryptedPrefs.KeystoreSealer)
            ?.takeIf { it.isNotBlank() }

    fun save(ctx: android.content.Context, id: IdentityState.Ready) {
        val perms = org.json.JSONObject()
        id.perms.forEach { (k, v) -> perms.put(k, v) }
        val obj = org.json.JSONObject()
            .put("uid", id.uid)
            .put("email", id.email)
            .put("name", id.name)
            .put("role", if (id.role == Role.ADMIN) "admin" else "assistant")
            .put("perms", perms)
            .put("at", System.currentTimeMillis())
        EncryptedPrefs.write(ctx, prefs(ctx), id.uid, obj.toString(),
            EncryptedPrefs.KeystoreSealer, false)
    }

    fun load(ctx: android.content.Context, uid: String): IdentityState.Ready? {
        val raw = EncryptedPrefs.read(ctx, prefs(ctx), uid, EncryptedPrefs.KeystoreSealer) ?: return null
        return try {
            val obj = org.json.JSONObject(raw)
            val perms = mutableMapOf<String, Boolean>()
            obj.optJSONObject("perms")?.let { p ->
                p.keys().forEach { k -> perms[k] = p.optBoolean(k, false) }
            }
            IdentityState.Ready(
                uid = obj.optString("uid", uid),
                email = obj.optString("email", ""),
                role = if (obj.optString("role") == "admin") Role.ADMIN else Role.ASSISTANT,
                perms = perms,
                name = obj.optString("name", "")
            )
        } catch (e: Exception) {
            null
        }
    }

    /**
     * فشل القراءة سببه الشبكة، مش رفض من العيادة.
     *
     * بترجع true لسبب الانقطاع بس. الرفض (`DENIED_PREFIX`) مابيرجعش true،
     * فالكاش مابيستخدمش لما السحابة تكون قالت «لأ» — الحساب المسحوب بيتقفل.
     */
    fun looksLikeNetwork(cause: String): Boolean =
        cause.startsWith(IdentityReader.NET_PREFIX) && !cause.startsWith(IdentityReader.DENIED_PREFIX)
}

/**
 * البوابة اللي قبل أي قراية للعيادة.
 *
 * القراية الكاملة (المرضى والحجوزات والدفعات) ممنوعة قبل ما الهوية تبقى `Ready`:
 * حساب اتوقف أو اتمسح، أو لسه مش معروف، مابيسحبش بيانات عيادة على جهازه —
 * ولو الجلسة لسه شغالة من قبل ما يتوقف. `Resolving` مش سبب للقراية، و`Failed`
 * و`Inactive` مش سببين ليها برضه.
 */
fun IdentityState.mayLoadClinic(): Boolean = this is IdentityState.Ready

/**
 * القرار الواحد اللي AppState بينادي عليه: نبدأ جلسة عيادة للحالة دي ولا لأ.
 *
 * mayLoadClinic كانت صح ومالهاش ولا نداء، فالتطبيق ماكانش مقفول فعلاً: كل باب
 * كان بيسأل is IdentityState.Ready بنفسه. الدالة دي هي نفس القاعدة، بس باسم
 * اللي بيسأل — وأي باب جديد بينادي عليها بدل ما يكتب الشرط من جديد.
 */
fun shouldStartSession(state: IdentityState): Boolean = state.mayLoadClinic()

/**
 * عضوية مفعّلة — للشغل اللي بيشتغل والتطبيق مقفول (المزامنة والباكب).
 *
 * قراية واحدة بس لمستند العضوية، ومفيش قراية لبيانات مرضى. `admin` بيفتح
 * (المالك اللي مستند عضويته `admin`)، وأي فشل قراية معناه «مش مفعّل» — الشغل
 * بيتأجل دورة، ومابيتحوّلش لقراية بيانات.
 */
object MembershipGate {

    suspend fun active(uid: String): Boolean = try {
        val snap = Cloud.db().document(Cloud.CLINIC_PATH)
            .collection("users").document(uid).get().await()
        snap.exists() && ((snap.getBoolean("active") ?: false) || snap.getString("role") == "admin")
    } catch (e: Exception) {
        false
    }

    /** الدكتور بس هو اللي بيعمل نسخة احتياطية: النسخة بتخرج من الجهاز. */
    suspend fun isAdmin(uid: String): Boolean = try {
        val snap = Cloud.db().document(Cloud.CLINIC_PATH)
            .collection("users").document(uid).get().await()
        snap.exists() && snap.getString("role") == "admin"
    } catch (e: Exception) {
        false
    }

    /**
     * مفتاح «عرض المرضى» من مستند العضوية — للعمال اللي بيبنوا مستودعهم بنفسهم
     * (النسخ الاحتياطي والتذكيرات) ومالهمش هوية في الذاكرة.
     * أي فشل في القراية = منع.
     */
    /**
     * «فلوس للقراية» من مستند العضوية — لنفس سبب [canBrowsePatients]: المستمع اللحظي
     * بيشتغل من الخدمة الدايمة اللي مالهاش هوية في الذاكرة، والمستودع بيتبني في الشغل
     * الخلفي من غير `actor`. أي فشل في القراية = منع.
     */
    suspend fun canSeeMoney(uid: String): Boolean = try {
        val snap = Cloud.db().document(Cloud.CLINIC_PATH)
            .collection("users").document(uid).get().await()
        val perms = snap.get("perms") as? Map<*, *>
        snap.exists() && (
            snap.getString("role") == "admin" ||
                perms?.get("accounts") == true ||
                perms?.get(Perms.MONEY_VIEW) == true
            )
    } catch (e: Exception) {
        false
    }

    suspend fun canBrowsePatients(uid: String): Boolean = try {
        val snap = Cloud.db().document(Cloud.CLINIC_PATH)
            .collection("users").document(uid).get().await()
        val perms = snap.get("perms") as? Map<*, *>
        snap.exists() && (snap.getString("role") == "admin" || perms?.get("patients") == true)
    } catch (e: Exception) {
        false
    }
}

/**
 * الصلاحية اللي الشاشة بتحتاجها — **من غير أي كود أندرويد** عشان تتفحص لوحدها.
 *
 * الدكتور ٣٠/١٢ ٠٢:٣٧: «لما بفعل للمساعد صلاحيه وهو في التطبيق مش بتشتغل غير لما
 * يقفله ويفتحه… ولو قفلتها تتلغي وهو فاتح… ممكن يشوف التقارير لو أنا عملتها وعايز
 * أشيله». الصلاحية كانت بتتقرا **مرة واحدة** عند الدخول، فالتغيير كان بيستنى إعادة
 * فتح. الدالة دي هي اللي بتقرر: الشاشة اللي هو واقف عليها مسموحة للهوية الجديدة ولا لأ.
 *
 * `null` = شاشة مالهاش صلاحية خاصة (الرئيسية، الحجوزات، التنبيهات، سجل الأخطاء).
 * و`patients` هي صلاحية الأساس: من غيرها مفيش ملف مريض ولا قايمة مرضى.
 */
fun permForRoute(routeId: String): String? = when (routeId) {
    "patients", "patient" -> "patients"
    // «الفواتير» صلاحيتها زي المدفوعات والحسابات: من غير `accounts` الشاشة بتتقفل
    // والمساعد اللي واقف عليها بيرجع للرئيسية زي المدفوعات بالحرف.
    "accounts", "accounts-today", "payments", "invoices", "finance" -> "accounts"
    "expenses" -> "expenses"
    "reports" -> "reports"
    // الإعدادات مفتوحة لأي حساب (١/١) — الإخفاء بقى على الصفوف جوه الشاشة.
    "settings" -> null
    "diagnostics" -> null
    "qr" -> "qr"
    "prescriptions" -> "prescribe"
    else -> null
}

/**
 * الشاشة دي لازم تتقفل في وشه دلوقتي؟
 *
 * بيتسأل لما الهوية تتغيّر (مستند العضوية اتعدّل من جهاز الدكتور). الإلغاء بيقفل
 * الشاشة **ويرجع للرئيسية**، مش يخبي زرار ويسيب البيانات معروضة.
 */
fun mustLeave(identity: IdentityState, routeId: String): Boolean {
    val perm = permForRoute(routeId) ?: return false
    return !identity.can(perm)
}

/** الصلاحية: الدكتور دايماً كامل. المساعد باللي اتحدد له بس. */
fun IdentityState.can(perm: String): Boolean = when (this) {
    is IdentityState.Ready -> role == Role.ADMIN || perms[perm] == true
    else -> false
}

/**
 * أسماء مفاتيح الصلاحيات اللي ليها اسم ثابت في الكود.
 *
 * العشرة اللي في شاشة الصلاحيات (SettingsStore.PERMS)، والحادي عشر اللي الدكتور
 * قرره 25/12: المساعد يشوف أسعار الخدمات وأرصدة المرضى من غير ما يقدر يسجّل فلوس.
 * المفتاح بيبدأ مقفول لكل مساعد (approvalPayload بيدّي 4 مفاتيح بس)، والدكتور
 * بيفتحه لكل مساعد لوحده من شاشة الصلاحيات.
 */
object Perms {
    const val MONEY_VIEW = "money_view"

    /**
     * تعديل خريطة الأسنان وخطة العلاج (٢/١). مقفول لكل مساعد افتراضيًا، والدكتور
     * دايمًا معاه (`can` بترجّع `true` للـadmin قبل ما تبص على المفاتيح). القاعدة
     * المنشورة على فايربيج بتطلبه مع أي طلب فيه الحقل `dental`، فالسيرفر بيفرضه
     * كمان — مش الشاشة بس.
     */
    const val DENTAL_EDIT = "dentalEdit"
}

/**
 * فلوس للقراية بس: أسعار وأرصدة.
 *
 * `accounts` بتفتح القراية **والكتابة** (دفعة، خصم، تعديل فلوس، كشف حساب).
 * `money_view` بتفتح القراية بس: الأسعار والأرصدة. أي حد مش عنده واحدة منهم
 * مابيشوفش رقم فلوس خالص — مش صفر، مش شرطة، ومش في شجرة الوصول (SPEC 3.2).
 */
fun IdentityState.canSeeMoney(): Boolean =
    can("accounts") || can(Perms.MONEY_VIEW)

/** رفض واحد، فيه السبب والفعل اللي يصلّحه. مفيش رفض من غير الاتنين. */
data class Refusal(
    val guard: String,
    val cause: String,
    val fixLabel: String
)

/**
 * الطريق الوحيد للرفض. كل رفض بيسجل اسم البوابة، عشان الثغرة ماتختبيش ورا رسالة مبهمة.
 */
fun refuse(guard: String, cause: String, fixLabel: String, diag: Diagnostics? = null): Refusal {
    diag?.record(guard = guard, cause = cause, action = "اتعرض للمستخدم مع فعل: $fixLabel")
    return Refusal(guard, cause, fixLabel)
}

/** آخر حالة سليمة — عشان الـ crash يرجع لآخر شاشة مش لشِل فاضي. */
data class LastGoodState(val uid: String?, val routeId: String)

/**
 * الجلسة: كل حاجة متخزنة مؤقتاً مختومة بـ uid. مفيش حاجة اتحسبت لحساب ترد على حساب تاني.
 */
class Session {
    var uid: String? = null
        private set
    private val cache = mutableMapOf<String, Pair<String, Any>>()

    fun signIn(uid: String) {
        if (this.uid != uid) cache.clear()
        this.uid = uid
    }

    fun <T : Any> put(key: String, value: T) {
        val owner = uid ?: return
        cache[key] = owner to value
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> get(key: String): T? {
        val owner = uid ?: return null
        val entry = cache[key] ?: return null
        return if (entry.first == owner) entry.second as T else null
    }

    /** الخروج: كل حاجة تتمسح، مش بس الموديل. */
    fun reset() {
        cache.clear()
        uid = null
    }
}

/**
 * سجل التشخيص: الوقت، المكان (اسم البوابة)، السبب، واللي التطبيق عمله.
 * ممنوع أي بيانات مريض — أي اسم أو مبلغ بيتشال قبل التسجيل.
 */
class Diagnostics(private val max: Int = 200) {

    data class Entry(
        val at: Long,
        val guard: String,
        val cause: String,
        val action: String,
        val account: String,
        val preserveCauseNumbers: Boolean = false
    )

    private val entries = ArrayDeque<Entry>()

    fun record(guard: String, cause: String, action: String, account: String = "—") {
        recordInternal(guard, cause, action, account, preserveCauseNumbers = false)
    }

    /** الرقمين هنا بيانات توقيت آمنة، مش مبلغ أو معرّف مريض. */
    fun recordAutoLockTiming(elapsedMinutes: Double, thresholdMinutes: Int) {
        val elapsed = String.format(java.util.Locale.US, "%.1f", elapsedMinutes)
        recordInternal(
            Guards.LOCK,
            "قفل تلقائي بعد $elapsed دقيقة في الخلفية (الحد $thresholdMinutes)",
            "اتقفل",
            "—",
            preserveCauseNumbers = true
        )
    }

    private fun recordInternal(
        guard: String,
        cause: String,
        action: String,
        account: String,
        preserveCauseNumbers: Boolean
    ) {
        entries.addFirst(
            Entry(
                at = System.currentTimeMillis(),
                guard = guard,
                cause = sanitizeInternal(
                    arabicCause(cause), emptyList(), redactNumbers = !preserveCauseNumbers
                ),
                action = sanitize(action),
                account = account,
                preserveCauseNumbers = preserveCauseNumbers
            )
        )
        while (entries.size > max) entries.removeLast()
    }

    fun all(): List<Entry> = entries.toList()

    fun clear() = entries.clear()

    /** نص واحد جاهز يتبعت في رسالة واحدة. */
    fun export(patientNames: List<String> = emptyList()): String {
        if (entries.isEmpty()) return "مفيش أخطاء مسجلة"
        return entries.joinToString("\n") { e ->
            val when_ = Fmt.dateTime(java.time.Instant.ofEpochMilli(e.at))
            val cause = sanitizeInternal(
                e.cause, patientNames, redactNumbers = !e.preserveCauseNumbers
            )
            "$when_ | ${e.guard} | $cause | ${sanitize(e.action, patientNames)} | ${e.account}"
        }
    }

    /** شيل أسماء المرضى وأي مبلغ قبل ما السطر يتكتب أو يتبعت. */
    fun sanitize(text: String, patientNames: List<String> = emptyList()): String =
        sanitizeInternal(text, patientNames, redactNumbers = true)

    private fun sanitizeInternal(
        text: String,
        patientNames: List<String>,
        redactNumbers: Boolean
    ): String {
        var out = text
        for (name in patientNames) {
            if (name.length >= 2) out = out.replace(name, "[اسم]")
        }
        if (redactNumbers) out = Regex("\\d+(\\.\\d+)?").replace(out, "[رقم]")
        return out
    }
}

/** أسماء البوابات — كل رفض بيسجل واحدة منها، عشان مفيش رسالة مبهمة. */
object Guards {
    const val IDENTITY = "identity"
    const val SYNC = "sync"
    const val NETWORK = "network"
    const val PERMISSION = "permission"
    const val LOCK = "lock"
    const val DATA = "data"
    const val SCREEN = "screen"

    /** كراش اتقفل بيه التطبيق (٢/١). */
    const val CRASH = "crash"

    /**
     * اسم البوابة اللي بيتكتب في سجل الأخطاء — بالعربي.
     *
     * الكود (`lock`, `BACKUP`, `sync`) لغة الكود ومكانه في السطور اللي فوق، لكنه كان
     * بيترسم في الشاشة زي ما هو: الدكتور كان بيفتح «سجل الأخطاء» ويلاقي `BACKUP` و
     * `LOCK` وسط كلام عربي. الاسم اللي بيتعرض بيتترجم هنا مرة واحدة، والكود ما بيتغيرش
     * عشان أي حاجة بتقارن عليه.
     */
    fun label(code: String): String = when (code.trim().lowercase()) {
        CRASH -> "التطبيق قفل"
        IDENTITY -> "الهوية"
        SYNC -> "المزامنة"
        NETWORK -> "الشبكة"
        PERMISSION -> "الصلاحية"
        LOCK -> "القفل"
        DATA -> "البيانات"
        SCREEN -> "الشاشة"
        "backup" -> "النسخ الاحتياطي"
        "notify" -> "الإشعارات"
        "notification" -> "الإشعارات"
        "reminder" -> "التذكيرات"
        "reminders" -> "التذكيرات"
        "payments" -> "الدفعات"
        "outbox" -> "الطابور"
        "cloud" -> "السحابة"
        // الكود بين القوسين عن قصد: السجل بيتقرا وقت التشخيص، والكود هو اللي
        // بيدوّر بيه. القوسين بيفرّقوه عن الكلام العربي، فمش بيتقري كإنجليزي.
        else -> "بوابة غير معروفة (" + code.trim() + ")"
    }
}

/**
 * سبب الخطأ بالعربي — السجل اللي الدكتور بيقراه مش دفتر أخطاء للمبرمج.
 *
 * الأكواد اللي بتيجي من فايربيز (`UNAVAILABLE`, `PERMISSION_DENIED`, …) بتترجم للسبب
 * اللي بيهم الدكتور: الشبكة، الصلاحية، الجلسة. أي إنجليزي تاني بيتحول لـ«خطأ تقني»،
 * والكود القصير لوحده (`UNAVAILABLE`) هو الحاجة الوحيدة اللي بتفضل لاتينية — كود مش
 * كلام. النص العربي اللي جاي أصلاً (كل اللي بينادوا `record` في التطبيق) بيعدي زي
 * ما هو.
 */
fun arabicCause(raw: String): String {
    val t = raw.trim()
    if (t.isEmpty()) return "سبب غير معروف"
    val low = t.lowercase()
    fun has(vararg keys: String) = keys.any { low.contains(it) }
    val known = when {
        has("unavailable", "network", "timeout", "failed to connect", "unknownhost",
            "connection") -> "الشبكة قطعت أو السيرفر ماردّش"
        has("permission_denied", "permission denied", "insufficient permissions") -> "مفيش صلاحية على السحابة"
        has("unauthenticated", "auth", "credential", "token") -> "الجلسة انتهت — محتاج تدخل تاني"
        has("not_found", "not found", "no document") -> "الحاجة مش موجودة على السحابة"
        has("deadline", "timed out") -> "السحابة اتأخرت في الرد"
        has("resource_exhausted", "quota", "too many requests") -> "تجاوزنا الحد المسموح مؤقتًا"
        has("invalid_argument", "invalid") -> "البيانات اللي اتبعتت مرفوضة"
        has("already exists") -> "الحاجة موجودة بالفعل"
        else -> null
    }
    if (known != null) return known
    // مفيش ترجمة معروفة: لو فيه كلام لاتيني، بنقول إنه خطأ تقني ونسيب الكود لو الكود
    // نفسه حاجة زي UNAVAILABLE. العربي اللي مالوش كلام لاتيني بيعدي.
    if (Regex("[A-Za-z]{3,}").containsMatchIn(t)) {
        val code = Regex("\\b[A-Z][A-Z0-9_]{2,}\\b").find(t)?.value
        return if (code != null) "خطأ تقني ($code)" else "خطأ تقني غير متوقع"
    }
    return t
}


/**
 * باب الباسورد اللي تحت القفل — بيتأكد من حساب Firebase نفسه،
 * مش من هاش متخزن جوه التطبيق. النسخة التجريبية ليها باسورد موثّق
 * ومستحيل توصل للمشروع الحقيقي لأن مفاتيح السحابة فيها فاضية.
 */
object PasswordGate {

    data class Verdict(val ok: Boolean, val message: String?)

    suspend fun verify(email: String, password: String): Verdict {
        if (password.isBlank()) return Verdict(false, "اكتب الباسورد")
        if (BuildConfig.DEMO_MODE) {
            return if (password == BuildConfig.DEMO_PASSWORD) Verdict(true, null)
            else Verdict(false, "الباسورد غلط — التطبيق لسه مقفول")
        }
        if (email.isBlank()) return Verdict(false, "مش عارف الحساب — التطبيق لسه مقفول")
        return try {
            val auth = FirebaseAuth.getInstance()
            val before = auth.currentUser?.uid
            val res = auth.signInWithEmailAndPassword(email, password).await()
            val after = res.user?.uid
            if (after != null && after == before) Verdict(true, null)
            else Verdict(false, "الباسورد غلط — التطبيق لسه مقفول")
        } catch (e: Exception) {
            // رسالة واحدة، من غير تفاصيل ومن غير أي حاجة عن مريض.
            Verdict(false, "مش قادر أتأكد من الباسورد دلوقتي — محتاج نت، والتطبيق لسه مقفول")
        }
    }
}

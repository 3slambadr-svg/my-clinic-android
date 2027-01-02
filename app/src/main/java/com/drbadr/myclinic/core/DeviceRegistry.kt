package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.time.Instant

/**
 * تسجيل الجهاز عشان التنبيه يوصله — ده اللي كان ناقص خالص (SPEC 12.6).
 *
 * من غيره: المُرسل ماعندهوش عنوان يبعت عليه، فأي شغل على نص الإشعار وقنواته
 * بيبقى شغل على ورق. التسجيل بيحصل بعد الدخول، وبيتشال عند الخروج.
 *
 * اللي بيتكتب: `clinics/main2/devices/{uid}_{بصمة التوكن}` وفيه
 * `uid, token, role, active, platform, appVersion, lastSeen`.
 * التوكن نفسه مايتكتبش في اسم المستند — البصمة بتكفي عشان نلاقي المستند ونمسحه.
 *
 * ودور الحساب بيتحفظ على الجهاز كمان: التذكيرات بتستخدمه عشان تعرف تعرض تفاصيل
 * الدفعة (دكتور) ولا اسم ومبلغ بس (مساعد). دور مش معروف = مساعد، يعني أضيق نسخة.
 */
object DeviceRegistry {

    private const val PREFS = "clinic_device"
    private const val K_TOKEN = "token"
    private const val K_UID = "uid"
    private const val K_ROLE = "role"
    private const val K_ROLE_EXACT = "role_exact"
    private const val K_ACCOUNTS = "accounts"
    private const val K_SEEN = "seen"
    private const val RESEND_AFTER_MS = 24L * 60L * 60L * 1000L
    private const val K_WARNED = "warned_app_id"
    private const val K_WARNED_DEVICE = "warned_device"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun docId(uid: String, token: String): String = uid + "_" + fingerprint(token)

    /** بصمة قصيرة من التوكن — 16 حرف، مفيش توكن خام في اسم مستند. */
    fun fingerprint(token: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(token.toByteArray())
        val hex = StringBuilder()
        for (b in bytes) hex.append(String.format(java.util.Locale.US, "%02x", b))
        return hex.substring(0, 16)
    }

    fun role(ctx: Context): Role {
        val p = prefs(ctx)
        // الدور اللي جه من الهوية ([rememberRole]) أدق من اللي جه من التسجيل: `register`
        // بيكتب «مساعد» لما قراية مستند العضوية تفشل، والهوية عمرها مابتخمّن.
        when (p.getString(K_ROLE_EXACT, "")) {
            "admin" -> return Role.ADMIN
            "assistant" -> return Role.ASSISTANT
        }
        return if (p.getString(K_ROLE, "") == "admin") Role.ADMIN else Role.ASSISTANT
    }

    /**
     * دور الجهاز من الهوية نفسها.
     *
     * [role] بيتقرا كمان في [register]، بس التسجيل محتاج توكن إشعارات وشبكة، والهوية
     * بتوصل قبل كده. الإشعارات اللي للمدير بس ([NotifyGate]) محتاجة تعرف الجهاز ده
     * بتاع مين من غير قراية زيادة، فأدق مصدر بيتحفظ هنا.
     */
    fun rememberRole(ctx: Context, role: Role) {
        val text = if (role == Role.ADMIN) "admin" else "assistant"
        val p = prefs(ctx)
        if (p.getString(K_ROLE_EXACT, "") == text) return
        p.edit().putString(K_ROLE_EXACT, text).apply()
    }

    fun canSeeAccounts(ctx: Context): Boolean = prefs(ctx).getBoolean(K_ACCOUNTS, false)

    /**
     * صلاحية «الحسابات» من الهوية نفسها — **مش** من تسجيل الإشعارات.
     *
     * العيب اللي السطر ده بيقفله: [canSeeAccounts] افتراضيه false، وكان بيتكتب في
     * مكان واحد بس: جوه [register]، بعد ما توكن FCM ينجح. فبناء مالوش توكن (أو جهاز
     * فشل فيه التوكن مرة واحدة) كان `canSeeAccounts` بيفضل false **على تليفون
     * الدكتور نفسه**، وتذكيرات المديونيات وتقرير اليوم/الأسبوع/الشهر ماكانتش بتتبعت
     * أبدًا — لأن [ReminderSchedule] بيحرس عليهم بالفلاج ده (ReminderWorker.kt:131).
     *
     * الهوية بتوصل قبل أي شبكة إشعارات وبتحمل نفس القاعدة (admin، أو perms["accounts"])،
     * فبقت هي المصدر. التسجيل بيفضل يكتبها كمان لما يقرا العضوية بنجاح، والقيمة
     * واحدة في الحالتين.
     */
    fun rememberAccounts(ctx: Context, allowed: Boolean) {
        val p = prefs(ctx)
        if (p.getBoolean(K_ACCOUNTS, false) == allowed) return
        p.edit().putBoolean(K_ACCOUNTS, allowed).apply()
    }

    fun cachedToken(ctx: Context): String = prefs(ctx).getString(K_TOKEN, "") ?: ""

    /**
     * حساب الجلسة على الجهاز ده، من غير قراية من السحابة.
     *
     * [Notify] بيستعمله عشان يرفض push اتبعت لحساب تاني: الخدمة بتشتغل والتطبيق مقفول،
     * فمفيش وقت لانتظار FirebaseAuth ترجّع المستخدم. الـprefs بتتكتب عند الدخول
     * وبتتمسح عند الخروج، فهي أسرع وأصدق مصدر متاح في اللحظة دي.
     */
    fun cachedUid(ctx: Context): String = prefs(ctx).getString(K_UID, "") ?: ""

    /**
     * مراقبة الجلسة: دخول = تسجيل، خروج = تنضيف كامل.
     * اللي بيتنادى من `MainActivity` — والمراقب بيلقط الخروج من أي مكان في التطبيق،
     * فمفيش مسار خروج بينسى التنضيف.
     */
    fun install(ctx: Context) {
        if (BuildConfig.READ_ONLY || !Cloud.configured) return
        if (!Cloud.init(ctx)) return
        val auth = try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            return
        }
        auth.addAuthStateListener { a ->
            val app = ctx.applicationContext ?: ctx
            val user = a.currentUser
            CoroutineScope(Dispatchers.IO).launch {
                if (user == null) {
                    unregister(app)
                } else {
                    // تسجيل الجهاز بس. المستمع والجدولة بيتعملوا من `AppState` لما الهوية
                    // تطلع `Ready` — الجلسة لوحدها مش دليل عضوية، وحساب اتوقف جلسة جهازه
                    // لسه شغالة. كان هنا `EventFeed.start` و`ReminderSchedule.ensure`
                    // لأي حساب داخل، فكانوا بيفتحوا قراية العيادة من غير عضوية.
                    register(app, user.uid)
                }
            }
        }
    }

    /** قراءة التوكن وكتابة مستند الجهاز. آمنة للنداء المتكرر: بتتخطى لو مسجّل من أقل من يوم. */
    suspend fun register(ctx: Context, uid: String) {
        if (!Cloud.isReady()) return
        // `Cloud.configured` بيتأكد من المفتاح ومعرّف المشروع بس. معرّف التطبيق لو ناقص
        // أو بتاع الويب، كل حاجة بتبان مضبوطة وبعدين FCM مايديش توكن — فشل ساكت.
        if (!fcmReady()) {
            warnOnce(ctx)
            return
        }
        val p = prefs(ctx)
        val known = p.getString(K_TOKEN, "") ?: ""
        val sameAccount = p.getString(K_UID, "") == uid
        val fresh = System.currentTimeMillis() - p.getLong(K_SEEN, 0L) < RESEND_AFTER_MS
        if (known.isNotBlank() && sameAccount && fresh) return

        val token = try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            // مفيش توكن = مفيش تسجيل. والسبب بيتكتب، مش بيتخبى.
            AlertLog.record(
                ctx,
                "الإشعارات الفورية مش متظبطة",
                "التطبيق ماقدرش ياخد توكن من فايربيز (" + (e.message ?: e.javaClass.simpleName) +
                    ") — التنبيهات بتوصلك من المزامنة لحد ما يتظبط"
            )
            return
        }
        if (token.isBlank()) return

        var roleText = "assistant"
        var active = false
        try {
            val snap = Cloud.db().document(Cloud.CLINIC_PATH).collection("users").document(uid).get().await()
            roleText = snap.getString("role").orEmpty().ifBlank { "assistant" }
            active = snap.getBoolean("active") ?: false
            val perms = snap.get("perms") as? Map<*, *>
            val accounts = roleText == "admin" || perms?.get("accounts") == true
            p.edit().putBoolean(K_ACCOUNTS, accounts).apply()
        } catch (e: Exception) {
            // مش قادرين نقرا العضوية دلوقتي: **مابنكتبش الفلاج**. كان بيكتب false،
            // وده كان بيمسح قيمة صح كتبتها الهوية ([rememberAccounts]) بسبب فشل
            // قراية واحد — والتذكيرات المالية تقف يوم كامل من غير سبب ظاهر.
            // القيمة القديمة أصدق من «مش مسموح» مخترعة من فشل شبكة.
        }
        if (roleText == "admin") active = true

        // التوكن والدور بيتحفظوا مهما حصل، الكاش بيهم محتاجهم.
        // **`K_SEEN` مش معاهم.** هو اللي بيقول «الجهاز ده مسجّل»، وكان بيتكتب قبل
        // الكتابة على السيرفر — فالرفض كان بيخلي التوكن «طازة» 24 ساعة، يعني
        // `register` مايعيدش المحاولة في الفتحة الجاية، والمستند مايتكتبش أبداً.
        // ده بالظبط اللي خلّى التنبيهات مش بتوصل والتطبيق قافل، من غير سبب ظاهر.
        p.edit()
            .putString(K_TOKEN, token)
            .putString(K_UID, uid)
            .putString(K_ROLE, roleText)
            .apply()

        try {
            Cloud.db().document(Cloud.CLINIC_PATH).collection("devices")
                .document(docId(uid, token))
                .set(
                    mapOf(
                        "uid" to uid,
                        "token" to token,
                        "role" to roleText,
                        "active" to active,
                        "platform" to "android",
                        "appVersion" to BuildConfig.VERSION_NAME,
                        "lastSeen" to Instant.now().toString(),
                        // الـworker بيقرا المستند ده عشان يبعت الـpush: بيفلتر
                        // `active` + `role` + `accounts`، ومحتاج `updatedAt` عشان
                        // يعرف التوكن ده اتحدّث إمتى.
                        "updatedAt" to Instant.now().toString(),
                        "accounts" to (roleText == "admin" || canSeeAccounts(ctx))
                    ),
                    SetOptions.merge()
                )
                .await()
            // المستند اتكتب فعلاً — دلوقتي بس الجهاز «مسجّل».
            p.edit().putLong(K_SEEN, System.currentTimeMillis()).apply()
        } catch (e: Exception) {
            // مفيش «مسجّل»، فالفتحة الجاية بتعيد المحاولة بدل ما تسكت 24 ساعة.
            p.edit().remove(K_SEEN).apply()
            warnDeviceOnce(ctx, e)
        }
    }

    /** سبب فشل تسجيل الجهاز بيتقال مرة واحدة لكل سبب، مش بيتخبى في `catch` فاضي. */
    private fun warnDeviceOnce(ctx: Context, e: Exception) {
        val p = prefs(ctx)
        val why = e.message ?: e.javaClass.simpleName
        if (p.getString(K_WARNED_DEVICE, "") == why) return
        p.edit().putString(K_WARNED_DEVICE, why).apply()
        AlertLog.record(
            ctx,
            "الإشعارات الفورية مش متسجلة على السيرفر",
            "مستند الجهاز ماتكتبش ($why). التنبيهات هتوصلك من المزامنة، " +
                "والتطبيق هيعيد المحاولة في كل فتحة لحد ما تنجح."
        )
    }

    /**
     * الخروج: توكن ممسوح + إشعارات ملغية + سجل ممسوح + مؤشر ممسوح.
     * جهاز مسجّل خروج مابيوصلوش تنبيه — وإلا اللي ماسك الموبايل بعده بيشوف «حجز جديد».
     *
     * مستند الجهاز في السحابة بيتشال من ناحية المُرسل لما FCM يرجّع UNREGISTERED،
     * لأن القواعد مابتسمحش بحذف مستند بعد خروج الحساب.
     */
    suspend fun unregister(ctx: Context) {
        val had = prefs(ctx).getString(K_TOKEN, "").orEmpty().isNotBlank()
        if (had) {
            try {
                FirebaseMessaging.getInstance().deleteToken().await()
            } catch (e: Exception) {
                // الشبكة وقعت: التوكن هيفضل حي لحد ما الجولة الجاية تحاول تاني.
            }
        }
        prefs(ctx).edit().clear().apply()
        EventFeed.stop()
        // الخروج بيمسح الجلسة: مفيش خدمة دايمة على حساب مافيش.
        ClinicLiveService.stop(ctx)
        EventLog.clear(ctx)
        ReminderSchedule.cancel(ctx)
        // الترحيل كمان: من غير حساب مفيش قراية ولا كتابة، والصحوة الساعية تفضل
        // تفشل كل ساعة على الفاضي.
        RolloverSchedule.cancel(ctx)
        // الفحص الدوري كمان: من غير حساب مفيش حاجة تتفحص، وتنبيهاته للمدير بس.
        HealthSchedule.cancel(ctx)
        SweepSchedule.cancel(ctx)
        ServicePrices.clear(ctx)
        NotificationCenter.cancelAll(ctx)
        AlertLog.clear(ctx)
        ReminderLog.clear(ctx)
        NotifyHealth.clear(ctx)
        SyncWorker.clear(ctx)
    }

    /** معرّف تطبيق أندرويد لازم يكون بصيغة `1:…:android:…`، مش معرّف الويب. */
    fun fcmReady(): Boolean = Cloud.configured && BuildConfig.FB_APP_ID.contains(":android:")

    private fun warnOnce(ctx: Context) {
        val p = prefs(ctx)
        if (p.getBoolean(K_WARNED, false)) return
        p.edit().putBoolean(K_WARNED, true).apply()
        AlertLog.record(
            ctx,
            "الإشعارات الفورية مش متظبطة",
            "معرّف تطبيق أندرويد في إعدادات البناء ناقص أو بتاع الويب — التنبيهات بتوصلك من المزامنة كل ربع ساعة لحد ما يتظبط"
        )
    }

    /** توكن جديد من FCM — بيتنادى من [Notify.onNewToken]. */
    fun onToken(ctx: Context, token: String) {
        if (token.isBlank() || !Cloud.isReady()) return
        val uid = prefs(ctx).getString(K_UID, "") ?: return
        if (uid.isBlank()) return
        // التوكن القديم بيتساب في الكاش عمدًا: [register] بتقارنه بالجديد، ولو مسحناه
        // هنا كانت هتفتكره «طازة» وتتخطى الكتابة.
        prefs(ctx).edit().putLong(K_SEEN, 0L).apply()
        CoroutineScope(Dispatchers.IO).launch { register(ctx, uid) }
    }
}

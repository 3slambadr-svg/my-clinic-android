package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/**
 * تغيير باسورد الحساب من **حساب Firebase نفسه** (طلب الدكتور ١/١ ٥:٠٢ ص).
 *
 * مفيش هاش ومفيش `salt` في أي مستند: `updatePassword` على المستخدم الحالي، وقبلها
 * `reauthenticate` بالباسورد القديم — فايربيز بيرفض تغيير الباسورد من غير تأكيد قريب،
 * وده كمان اللي بيخلي «ميكونش نفس القديم» مقيس على الحساب الحقيقي مش على نص في الجهاز.
 */
object PasswordChange {

    data class Result(val ok: Boolean, val message: String?)

    suspend fun apply(email: String, old: String, fresh: String): Result {
        if (BuildConfig.DEMO_MODE) return Result(true, null)
        return try {
            val auth = FirebaseAuth.getInstance()
            val user = auth.currentUser ?: return Result(false, "مش عارف الحساب — اقفل التطبيق وافتحه تاني")
            if (email.isNotBlank()) {
                user.reauthenticate(EmailAuthProvider.getCredential(email, old)).await()
            }
            user.updatePassword(fresh).await()
            Result(true, null)
        } catch (e: Exception) {
            Result(false, arabic(e))
        }
    }

    /** رسالة واحدة بالعربي، من غير أي تفاصيل تقنية ومن غير أي حاجة عن مريض. */
    private fun arabic(e: Exception): String {
        val code = (e as? com.google.firebase.auth.FirebaseAuthException)?.errorCode ?: ""
        val raw = e.message ?: ""
        return when {
            code.contains("wrong-password") || code.contains("invalid-credential") ||
                raw.contains("wrong-password") || raw.contains("INVALID_LOGIN_CREDENTIALS") ->
                "الباسورد القديم غلط"
            code.contains("weak-password") -> "الباسورد الجديد ضعيف — جرّب واحد أقوى"
            code.contains("network") || raw.contains("network") -> "محتاج نت عشان الباسورد يتغيّر"
            code.contains("too-many-requests") -> "محاولات كتير — استنى شوية وجرّب تاني"
            else -> "مقدرتش أغيّر الباسورد دلوقتي — جرّب تاني"
        }
    }
}

/**
 * علامة «عمل باسورد جديد» **مع الحساب في السحابة**، مش على الجهاز (الدكتور ١/١ ٥:٣٧ ص):
 * كانت في `SharedPreferences`، فلو عمل الباسورد من التطبيق الويب كان لسه بيطلبه منه،
 * والعكس. الحقل واحد في الاتنين: `pwdv2` في `clinics/main2/users/{uid}`.
 *
 * - **قراءة:** من المستند (Firestore بيرجّع آخر قيمة معروفة من الكاش لو النت مقطوع).
 *   لو المستند مش مقروء أصلاً، بترجع `null` — والشاشة **مابتظهرش** (مابنقفلش قدامه
 *   عشان النت وقع)، وبنسيب آخر قيمة محفوظة على الجهاز كاحتياطي.
 * - **كتابة:** `pwdv2: true` على مستند صاحب الحساب. لو القواعد رفضت (المساعد مابيقدرش
 *   يعدّل مستنده)، بنسجّل العلامة على الجهاز كمان عشان الشاشة ماترجعش له في كل فتحة.
 */
object NewPasswordGate {

    private const val PREFS = "clinic_pwd_v2"
    private const val FIELD = "pwdv2"

    /**
     * **لقطة بس.** نسخة الديمو بتتخطى البوابة (مفيش حساب Firebase)، فالهارنس ماكانش
     * يقدر يصوّر الشاشة فوق التطبيق الحقيقي. الاختبار بيشغّلها، وبيطفّيها في `finally`.
     * مالهاش أي أثر برّه الديمو.
     */
    @Volatile
    var forceForShot: Boolean = false

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun doc(uid: String) = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        .document(Cloud.CLINIC_PATH).collection("users").document(uid)

    /** آخر قيمة معروفة على الجهاز — احتياطي لما السحابة ماتردش. */
    fun localDone(ctx: Context, uid: String): Boolean = prefs(ctx).getBoolean("done_$uid", false)

    /**
     * `true` = عمل باسورد جديد · `false` = لسه · `null` = مش عارف (مستند مش مقروء).
     * `null` بيتحسب «مايتقفلش قدامه».
     */
    suspend fun done(uid: String): Boolean? {
        if (BuildConfig.DEMO_MODE) return true
        return try {
            val snap = doc(uid).get().await()
            if (!snap.exists()) return null
            snap.getBoolean(FIELD) == true
        } catch (e: Exception) {
            null
        }
    }

    suspend fun markDone(ctx: Context, uid: String) {
        prefs(ctx).edit().putBoolean("done_$uid", true).apply()
        if (BuildConfig.DEMO_MODE) return
        try {
            doc(uid).update(FIELD, true).await()
        } catch (e: Exception) {
            // القواعد رفضت (مساعد مابيعدّلش مستنده) أو النت وقع: العلامة على الجهاز
            // بتفضل، والويب هيقرا `pwdv2` من المستند لما الأدمن/صاحبه يكتبها.
        }
    }
}

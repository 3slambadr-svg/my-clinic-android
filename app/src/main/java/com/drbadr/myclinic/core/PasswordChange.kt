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
 * علامة «عمل باسورد جديد» **على الجهاز**، مش في السحابة (قرار الوالد ١/١ ٥:٠٣ ص):
 * كتابة حقل في مستند `users` كانت هتحتاج صلاحية كتابة على المستند وممكن تصطدم بقواعد
 * Firestore، والقواعد ملف ممنوع نلمسه.
 */
object NewPasswordGate {

    private const val PREFS = "clinic_pwd_v2"

    fun done(ctx: Context, uid: String): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("done_$uid", false)

    fun markDone(ctx: Context, uid: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("done_$uid", true).apply()
    }
}

package com.drbadr.myclinic.core

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * ربط درايف: خطوة واحدة صريحة، بضغطة منه، بصلاحية drive.file بس.
 *
 * مش بنلمّس حساب جوجل من ورا ظهره: التطبيق بيدخل بالإيميل والباسورد بتاعه،
 * ومفيش أي ضمان إن فيه حساب جوجل على الموبايل. عشان كده فيه زرار
 * «اربط درايف» في الإعدادات ← النسخ الاحتياطي، وده اللي بيطلب الصلاحية.
 *
 * drive.file يعني التطبيق يشوف الملفات اللي هو نفسه عملها — مش باقي الدرايف.
 * لو حصل خلل في التطبيق، مايقدرش يقرا حاجة تانية.
 *
 * الحالة بتتخزن: متوصل ولا لأ، وآخر مرة اتجددت الصلاحية. ولما الصلاحية
 * تنتهي، الشاشة بتقول «صلاحية Drive انتهت — اضغط لإعادة الربط» بنفس كلام
 * الصفحة، والباكب بيسجّل «درايف مش متوصل» ويرجع retry — مش بينجح بالكلام.
 */
class DriveAuth(private val ctx: Context) : TokenSource {

    companion object {
        const val SCOPE = "https://www.googleapis.com/auth/drive.file"
        private const val PREFS = "drive-connection"
        private const val K_TOKEN = "access_token"
        private const val K_EXPIRES = "expires_at"
        private const val K_LAST_OK = "last_ok"

        fun connected(c: Context): Boolean = prefs(c).getString(K_TOKEN, null) != null
        fun lastRefresh(c: Context): Long = prefs(c).getLong(K_LAST_OK, 0L)

        /** الصلاحية انتهت ومحتاجة إعادة ربط من المستخدم. */
        fun expired(c: Context): Boolean {
            val p = prefs(c)
            val tok = p.getString(K_TOKEN, null)
            return tok != null && p.getLong(K_EXPIRES, 0L) in 1..System.currentTimeMillis()
        }

        fun disconnect(c: Context) = prefs(c).edit().clear().apply()

        private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        fun save(c: Context, token: String, expiresAtMs: Long) {
            prefs(c).edit()
                .putString(K_TOKEN, token)
                .putLong(K_EXPIRES, expiresAtMs)
                .putLong(K_LAST_OK, System.currentTimeMillis())
                .apply()
        }

        /**
         * يطلب الصلاحية. لو جوجل رجّع resolution (شاشة موافقة)، بيرجّعها
         * للواجهة تفتحها، وبعدين finish() بتكمّل. مفيش تخمين ومفيش توكن وهمي.
         */
        suspend fun request(activity: Activity): Step = suspendCancellableCoroutine { cont ->
            val req = AuthorizationRequest.Builder()
                .setRequestedScopes(listOf(Scope(SCOPE)))
                .build()
            Identity.getAuthorizationClient(activity)
                .authorize(req)
                .addOnCompleteListener { task ->
                    if (!cont.isActive) return@addOnCompleteListener
                    cont.resume(
                        if (task.isSuccessful && task.result != null) step(activity, task.result)
                        else Step.Failed(task.exception?.message ?: "مقدرتش أوصل لجوجل")
                    )
                }
        }

        suspend fun finish(activity: Activity, data: Intent?): Step = suspendCancellableCoroutine { cont ->
            Identity.getAuthorizationClient(activity)
                .getAuthorizationResultFromIntent(data)
                .addOnCompleteListener { task ->
                    if (!cont.isActive) return@addOnCompleteListener
                    cont.resume(
                        if (task.isSuccessful && task.result != null) step(activity, task.result)
                        else Step.Failed(task.exception?.message ?: "مقدرتش أكمّل الربط")
                    )
                }
        }

        private fun step(activity: Activity, r: AuthorizationResult): Step {
            if (r.hasResolution()) {
                val pi = r.pendingIntent ?: return Step.Failed("مفيش شاشة موافقة")
                return Step.NeedsConsent(pi)
            }
            val tok = r.accessToken
                ?: return Step.Failed("جوجل مارجّعتش توكن — التطبيق مش متوصل بدرايف")
            // الصلاحية بتعيش ساعة تقريباً؛ بنخزن وقت انتهائها عشان الشاشة
            // تعرف تقول «انتهت» بدل ما تحاول وترجع فاضي من غير سبب.
            val exp = System.currentTimeMillis() + 50 * 60 * 1000L
            save(activity, tok, exp)
            return Step.Ok
        }
    }

    sealed interface Step {
        data object Ok : Step
        data class NeedsConsent(val intent: android.app.PendingIntent) : Step
        data class Failed(val why: String) : Step
    }

    override fun accessToken(): String? {
        val p = prefs(ctx)
        val tok = p.getString(K_TOKEN, null) ?: return null
        val exp = p.getLong(K_EXPIRES, 0L)
        if (exp in 1..System.currentTimeMillis()) return null   // انتهت — محتاجة إعادة ربط
        return tok
    }
}

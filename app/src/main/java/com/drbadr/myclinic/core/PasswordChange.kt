package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

/**
 * تغيير باسورد الحساب من **حساب Firebase نفسه** (طلب الدكتور ١/١ ٥:٠٢ ص).
 *
 * مفيش هاش ومفيش `salt` في أي مستند: `updatePassword` على المستخدم الحالي، وقبلها
 * `reauthenticate` بالباسورد القديم — فايربيز بيرفض تغيير الباسورد من غير تأكيد قريب،
 * وده كمان اللي بيخلي «ميكونش نفس القديم» مقيس على الحساب الحقيقي مش على نص في الجهاز.
 */
object PasswordChange {

    /**
     * [canSkip] = مسموح يعدّي من غير ما يغيّر، **لما الفشل مش باسورد قديم غلط**.
     * القفل الكامل وقّف العيادة ١/١: الشاشة إجبارية، ومالهاش مخرج، والتغيير فشل.
     */
    data class Result(val ok: Boolean, val message: String?, val canSkip: Boolean = false)

    suspend fun apply(email: String, old: String, fresh: String): Result {
        if (BuildConfig.DEMO_MODE) return Result(true, null)
        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser ?: return Result(false, "مش عارف الحساب — اقفل التطبيق وافتحه تاني")
        // **الإيميل من الحساب نفسه لو الهوية مالهاش إيميل** (١/١، الدكتور اتحبس على
        // شاشة الباسورد). `Identity.resolve` بيرجّع لصاحب العيادة إيميل فاضي
        // (`Ready(uid, "", …)`) لما ميكونش له مستند عضوية، والشرط القديم كان بيتخطى
        // الـreauthenticate عشان كده — فـ`updatePassword` بترجع `requires-recent-login`
        // والرسالة العامة «مقدرتش أغيّر الباسورد دلوقتي» هي اللي بتظهر، من غير مخرج.
        val mail = mailFor(email, user.email)
        return try {
            reauth(user, mail, old)
            try {
                user.updatePassword(fresh).await()
            } catch (e: Exception) {
                // الجلسة قديمة رغم التأكيد الأول: تأكيد تاني ومحاولة واحدة أخيرة.
                if (!recentLogin(e)) throw e
                reauth(user, mail, old)
                user.updatePassword(fresh).await()
            }
            Result(true, null)
        } catch (e: Exception) {
            // **كود الخطأ الحقيقي في سجل التطبيق** (١/١): الرسالة اللي بيشوفها الدكتور
            // عربية ومختصرة بالقصد، والكود كان بيتشال — فالسؤال «إيه اللي حصل بالظبط»
            // مكانش ليه جواب غير التخمين.
            Diag.record(Guards.IDENTITY, codeOf(e), "تغيير الباسورد فشل")
            Result(false, arabic(e), canSkip = skipAllowed(codeOf(e), e.message ?: ""))
        }
    }

    /**
     * الإيميل اللي بيتأكد بيه: **إيميل الهوية، وإلا إيميل الحساب نفسه**.
     *
     * صاحب العيادة من غير مستند عضوية بياخد `Ready(uid, "", …)` من [Identity.resolve]،
     * فإيميل الهوية بيبقى فاضي — والشرط القديم كان بيتخطى الـreauthenticate عشان كده.
     */
    fun mailFor(identityEmail: String?, accountEmail: String?): String =
        (identityEmail ?: "").ifBlank { accountEmail ?: "" }

    /**
     * المخرج مسموح إلا لما الفشل معناه «الباسورد القديم غلط» — ساعتها الباب يتقفل،
     * لأن المخرج بقى طريقة لدخول حد مش عارف الباسورد.
     */
    fun skipAllowed(code: String, raw: String = ""): Boolean = !isWrongPassword(code, raw)

    /**
     * «الباسورد القديم غلط» بأي شكل من الأشكال اللي فايربيز بيرجّعها.
     *
     * **الشرطة والشرطة السفلية مش نفس الحاجة:** `FirebaseAuthException.errorCode` بيرجّع
     * `ERROR_WRONG_PASSWORD` بشرطة سفلية، والكود كان بيقارن بـ`wrong-password` بشرطة.
     * يعني كل مقارنة في الملف ده كانت بتفشل، وكل خطأ كان بيقع على الرسالة العامة
     * «مقدرتش أغيّر الباسورد دلوقتي» — وده اللي الدكتور والمساعد شافوه (١/١).
     */
    private fun isWrongPassword(code: String, raw: String): Boolean =
        has(code, "wrong_password") || has(code, "invalid_credential") ||
            has(raw, "wrong_password") || has(raw, "invalid_login_credentials")

    /** مقارنة مشتركة: حروف صغيرة، والشرطة والشرطة السفلية والمسافة زي بعض. */
    private fun norm(s: String): String =
        s.lowercase().replace('-', '_').replace(' ', '_')

    private fun has(hay: String, needle: String): Boolean = norm(hay).contains(norm(needle))

    /** كود Firebase زي ما هو، أو نص الاستثناء لو مفيش كود — للسجل مش للشاشة. */
    private fun codeOf(e: Exception): String {
        val code = (e as? com.google.firebase.auth.FirebaseAuthException)?.errorCode ?: ""
        return if (code.isNotBlank()) code else (e.message ?: e.javaClass.simpleName)
    }

    /** تأكيد الهوية بالباسورد القديم. إيميل فاضي = مفيش تأكيد ممكن، والمحاولة بتكمل. */
    private suspend fun reauth(user: FirebaseUser, mail: String, old: String) {
        if (mail.isBlank()) return
        user.reauthenticate(EmailAuthProvider.getCredential(mail, old)).await()
    }

    private fun recentLogin(e: Exception): Boolean = isOldSession(codeOf(e), e.message ?: "")

    /** الجلسة قديمة بأي شكل فايربيز بيقوله. */
    private fun isOldSession(code: String, raw: String): Boolean =
        has(code, "requires_recent_login") || has(raw, "requires_recent_login") ||
            has(raw, "credential_too_old_login_again")

    /** رسالة واحدة بالعربي، من غير أي تفاصيل تقنية ومن غير أي حاجة عن مريض. */
    private fun arabic(e: Exception): String = messageFor(codeOf(e), e.message ?: "")

    /** نفس الرسالة من كود ونص — دالة نقية عشان تتقاس في تست. */
    fun messageFor(code: String, raw: String = ""): String {
        return when {
            isWrongPassword(code, raw) -> "الباسورد القديم غلط"
            has(code, "weak_password") -> "الباسورد الجديد ضعيف — جرّب واحد أقوى"
            has(code, "network") || has(raw, "network") -> "محتاج نت عشان الباسورد يتغيّر"
            has(code, "too_many_requests") -> "محاولات كتير — استنى شوية وجرّب تاني"
            // **قبل كده كانت بتقع على الرسالة العامة**، والسبب الحقيقي كان بيتشال:
            // الجلسة القديمة بترجع `requires-recent-login` ومحتاجة خروج ودخول، مش «جرّب تاني».
            isOldSession(code, raw) -> "الجلسة قديمة — اعمل خروج وادخل تاني وجرّب"
            has(code, "operation_not_allowed") || has(code, "user_disabled") ->
                "تغيير الباسورد مش متاح على الحساب ده"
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

    /**
     * «غيّر بعدين» اتضغط في الفتحة دي. **مش على القرص بالقصد**: الشاشة ترجع في أول
     * فتحة جديدة، والقفل مايتحوّلش لإعداد دائم من ضغطة واحدة.
     */
    @Volatile
    var deferred: Boolean = false

    /** قرار ظهور الشاشة — دالة نقية عشان تتقاس في تست من غير Firebase. */
    fun shouldShow(cloud: Boolean?, localDone: Boolean, deferred: Boolean): Boolean = when (cloud) {
        true -> false
        null -> false
        false -> !localDone && !deferred
    }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // **من `Cloud.db()` مش `getInstance()`** (٢/١): أثناء مسح الكاش ممنوع أي حد يلمس
    // المثيل — الخزنة بترمي `CloudNotReady` بدل ما تكسر المسح.
    private fun doc(uid: String) = Cloud.db()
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

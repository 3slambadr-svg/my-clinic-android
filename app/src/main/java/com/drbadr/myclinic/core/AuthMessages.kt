package com.drbadr.myclinic.core

/**
 * نصوص أخطاء الدخول والباسورد — **مكان واحد، وقاعدة واحدة**.
 *
 * القاعدة اللي الملف ده موجود عشانها (مراجعة أمان ١/١): **مفيش رسالة تقول إن الإيميل
 * ده له حساب**. قبل كده كان `SignInScreen` بيرجّع «الإيميل ده مش مسجل» لما فايربيز
 * يقول `no user record`، و`SettingsStore.passwordError` نفس الحاجة — و`sendResetLink`
 * بيمرّ عليها كمان، فشاشة «نسيت كلمة السر» كانت بتقول له إن الإيميل مش مسجل. يعني أي
 * حد معاه التطبيق يقدر يسأل: «الإيميل ده له حساب في العيادة؟» وياخد جواب.
 *
 * الرسالة الصح واحدة للاتنين: «الإيميل أو كلمة السر غلط». المستخدم اللي بيغلط في
 * الإيميل أو في الباسورد مش محتاج يعرف أنهي واحد غلط، واللي بيسأل مش بياخد جواب.
 *
 * **وليه دالة مش ثابت (const):** الأخطاء بتيجي من فايربيز بنصوص مختلفة
 * (`no user record`, `INVALID_LOGIN_CREDENTIALS`, `password is invalid`)، والقرار
 * (أنهي نص = رسالة إيه) بيتقاس في تست من غير Firebase — زي [PasswordChange.messageFor].
 */
object AuthMessages {

    /** الإيميل مش معروف **أو** الباسورد غلط: رسالة واحدة، مفيش تفريق. */
    const val WRONG = "الإيميل أو كلمة السر غلط"

    /** فشل مالوش سبب مفهوم للمستخدم: رسالة واحدة من غير نص فايربيز الخام. */
    const val GENERIC = "مش عارفين ندخل دلوقتي — جرّب تاني"

    const val NO_NET = "مفيش نت — جرب تاني"
    const val TOO_MANY = "محاولات كتير — استنى شوية"
    const val BAD_EMAIL = "الإيميل مش صحيح"

    /**
     * رسالة الباسورد الضعيف — **بسياسة التطبيق مش بسياسة فايربيز**.
     *
     * فايربيز بتقبل ٦ حروف، والتطبيق بيطلب ٨ + حروف وأرقام ([NewPasswordRules]).
     * النص القديم كان بيقول «٦ حروف على الأقل» ويوعد بقاعدة أضعف من اللي بنفرضها.
     */
    const val WEAK = "الباسورد ضعيف — ٨ حروف على الأقل، وحروف وأرقام"

    /**
     * تطبيع قبل المقارنة: حروف صغيرة، والشرطة والشرطة السفلية والمسافة زي بعض.
     *
     * **ده مش تفصيلة:** فايربيز بترجّع الكود مرة `too-many-requests` ومرة
     * `TOO_MANY_ATTEMPTS_TRY_LATER`، ومرة `ERROR_INVALID_CREDENTIAL` — والمقارنة
     * بالشرطة لوحدها كانت بتفوّت الحالتين وتخليهم «خطأ غير معروف». اتلقطت بتشغيل
     * الدالة نفسها على الأكواد الحقيقية، مش بالقراية.
     */
    private fun norm(raw: String): String =
        raw.lowercase().replace('-', '_').replace(' ', '_')

    private fun has(raw: String, vararg needles: String): Boolean {
        val t = norm(raw)
        return needles.any { t.contains(norm(it)) }
    }

    /** الإيميل مش موجود؟ ده بالظبط اللي ممنوع يتقال. */
    private fun unknownAccount(raw: String): Boolean = has(
        raw,
        "user_not_found", "user-not-found", "no user record",
        "invalid_login_credentials", "invalid_credential",
        "wrong_password", "password_is_invalid", "password is invalid",
        "invalid_password", "email_not_found"
    )

    private fun network(raw: String): Boolean = has(raw, "network", "timeout", "unavailable")
    private fun tooMany(raw: String): Boolean =
        has(raw, "too_many", "too_many_requests", "too_many_attempts", "TOO_MANY_ATTEMPTS_TRY_LATER")
    private fun badEmail(raw: String): Boolean = has(raw, "invalid_email", "invalid-email", "badly formatted")

    /**
     * خطأ دخول (شاشة الدخول). **مفيش فرع بيرجّع «مش مسجل»** — ده اللي بيتقاس في التست.
     */
    fun signIn(raw: String): String = when {
        network(raw) -> NO_NET
        tooMany(raw) -> TOO_MANY
        badEmail(raw) -> BAD_EMAIL
        // الإيميل مش موجود والباسورد غلط: نفس الجملة بالقصد.
        unknownAccount(raw) -> WRONG
        else -> GENERIC
    }

    /**
     * خطأ طلب لينك الاسترجاع. `null` = **اتعامل كإنه اتبعت**.
     *
     * فايربيز بترفض الإيميل غير المسجل بـ`user-not-found`، والرد عليه بخطأ معناه
     * تسريب وجود الحساب. الشاشة أصلاً بتقول «لو الإيميل مسجل، اللينك هيوصلك»، فالرد
     * الصحيح هو نفس الرد للمسجل وغير المسجل.
     */
    fun resetLink(raw: String): String? = when {
        network(raw) -> NO_NET
        tooMany(raw) -> TOO_MANY
        badEmail(raw) -> BAD_EMAIL
        unknownAccount(raw) -> null
        else -> null
    }

    /**
     * خطأ تغيير الباسورد من جوه الحساب. هنا «الباسورد القديم غلط» **مسموح** يتقال:
     * اللي بيسأل داخل أصلاً على حسابه، ومفيش حد تاني بياخد المعلومة دي.
     */
    fun change(raw: String): String = when {
        has(raw, "wrong_password", "wrong-password", "password is invalid",
            "invalid_credential", "invalid-credential") -> "كلمة السر الحالية غلط"
        has(raw, "weak_password", "weak-password") -> WEAK
        network(raw) -> NO_NET
        tooMany(raw) -> TOO_MANY
        has(raw, "requires_recent_login", "requires-recent-login", "credential_too_old") ->
            "محتاج تأكيد حديث — اقفل التطبيق وافتحه، وادخل بالباسورد، وبعدها غيّرها"
        has(raw, "operation_not_allowed", "user_disabled") ->
            "تغيير الباسورد مش متاح على الحساب ده"
        else -> "مقدرتش أغيّر الباسورد دلوقتي — جرّب تاني"
    }
}

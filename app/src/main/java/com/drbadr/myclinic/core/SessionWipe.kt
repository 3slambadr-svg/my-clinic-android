package com.drbadr.myclinic.core

import android.content.Context

/**
 * تنضيف الجهاز من بيانات الحساب — عند الخروج، وعند دخول حساب تاني على نفس التليفون.
 *
 * **المشكلة اللي الملف ده بيقفلها (مراجعة أمان ١/١):** `AppState.signOut` كان بيقفل
 * الجلسة ويمسح المرآة من الذاكرة، لكن على القرص كان بيفضل:
 *  - **توكن درايف** (مفتاح يكتب في درايف الدكتور) — في `SecretVault` و`drive-connection`.
 *  - **`identity_cache`**: إيميل الحساب واسمه وصلاحياته.
 *  - **أسماء مرضى ومبالغ** في `clinic_payment_conflicts` (تعارضات الدفع) و
 *    `clinic_reminder_fallback` (تذكيرات محسوبة) و`clinic_alerts` (نصوص التنبيهات،
 *    وفيه تنبيهات المسح بتحمل اسم المريض في عنوانها).
 *  - وماركرات وعدّادات تخص الحساب (`clinic_device`، `clinic_rollover`، `sync`، …).
 *
 * **اللي مابيتلمسش بالقصد:**
 *  - **الطابور ([Outbox])**: فيه دفعات اتاخدت من مرضى ولسه ماطلعتش السحابة. مسحه =
 *    ضياع فلوس، وهو مشفّر عند الراحة أصلاً. (بيتحرس في `OutboxSignOutTest`.)
 *  - **بيانات العيادة نفسها (كاش Firestore)**: الدكتور بيرجع بنفس الحساب وبيقعد شغال
 *    من غير نت، والكاش بيتنضّف لما **حساب تاني** يدخل ([onSessionStart] بترجّع true
 *    وساعتها `AppState` بينادي `Cloud.wipeLocalCache`)، أو لما هو نفسه يدوس
 *    «امسح البيانات من الجهاز ده».
 *  - **إعدادات الجهاز**: الثيم، القفل بعد كام دقيقة، خدمة التنبيهات، وقرار المزامنة
 *    لكل حساب (`sync_enabled_<uid>`) — دي بتاعة التليفون مش بتاعة الحساب.
 *
 * القرار (أنهي ملف يتنضّف وأنهي يتساب) في [ACCOUNT_PREFS] و[KEEP_IN_CLINIC_PREFS]،
 * والدالة اللي بتتنفّذ [wipeAccount] بتقرا منهم — فالتست بيقيس القرار والتنفيذ مع بعض.
 */
object SessionWipe {

    /** ملف صغير بيحفظ آخر حساب فتح على الجهاز، عشان نعرف «حساب تاني» لما يدخل. */
    private const val PREFS_ACCOUNT = "clinic_account"
    private const val K_LAST_UID = "last_uid"

    /**
     * ملفات `SharedPreferences` كلها بتاعة الحساب: تتفرّغ بالكامل.
     *
     * كل اسم هنا له سبب مكتوب جنبه، ومفيش اسم بيدخل «للاحتياط»: الملف اللي فيه إعداد
     * بتاع التليفون (زي `clinic` و`clinic_live`) مش هنا.
     */
    val ACCOUNT_PREFS: List<String> = listOf(
        // الهوية: إيميل + اسم + دور + صلاحيات.
        "identity_cache",
        // نصوص التنبيهات اللي وصلت الجهاز (وفيها أسماء مرضى في تنبيهات المسح).
        "clinic_alerts",
        // اختبار الإشعارات: معرّف الاختبار ووقته و«وصل ولا لأ» بتاع الحساب اللي عمله.
        "clinic_push_probe",
        // مفاتيح «اتبعت خلاص» للتذكيرات (فيها معرّفات مرضى وتواريخ).
        "clinic_reminder_log",
        // التذكيرات المحسوبة للجولة الجاية: أسماء مرضى ومبالغ.
        "clinic_reminder_fallback",
        // معرّفات الإشعارات اللي اتقالت (منع التكرار).
        "clinic_notif_ids",
        // مفاتيح أحداث اتقالت.
        "clinic_event_log",
        // تعارضات الدفع: أسماء مرضى ومبالغ ومين سجّل إيه.
        "clinic_payment_conflicts",
        // آخر أسعار الخدمات اللي الجهاز شافها (أسعار العيادة، مش بتاعة التليفون).
        "clinic_service_prices",
        // تسجيل الجهاز ودور الحساب وصلاحية الفلوس.
        "clinic_device",
        // تاريخ آخر ترحيل — بيخص الحساب اللي عمله.
        "clinic_rollover",
        // صحّة التنبيهات والشغل الخلفي.
        "clinic_health",
        "clinic_notify_health",
        "clinic_notify_ask",
        "upload_alert",
        // حاجز تكرار إشعارات الحالة — وفيه مفاتيح بتسمّي مبالغ («عليه ٣٠٠»).
        "clinic_notify_gate",
        // حاجز تكرار بلاغات الأعطال للسحابة.
        "clinic_diag_cloud",
        // تواريخ آخر مزامنة لكل مجموعة.
        "sync",
        // اتصال درايف: التوكن نفسه في SecretVault، وده اللي حواليه (انتهاء، أخطاء، موافقة).
        "drive-connection",
        // معرّف فولدر النسخ على درايف.
        "drive_backup",
        // **`clinic_pwd_v2` مش هنا بالقصد.** مافيهوش بيانات مرضى — بولين `done_<uid>` بس.
        // مسحه معناه إن المساعد اللي القواعد رفضت تكتب علامته في السحابة يرجع له
        // «غيّر الباسورد» بعد كل خروج.
    )

    /** المفاتيح اللي بتتشال من ملف `clinic` (ثيم/قفل/إزاحة شاشات في نفس الملف). */
    val CLEARED_IN_CLINIC_PREFS: List<String> = listOf("last_route")

    /** بادئة مفاتيح إزاحة التمرير في نفس الملف — كلها بتاعة الحساب. */
    const val SCROLL_PREFIX = "scroll:"

    /** ملف إعدادات العيادة: بيتفرّغ ما عدا قرارات المزامنة (بتاعة الجهاز/الحساب). */
    const val SETTINGS_PREFS = "clinic_settings"

    /** بادئة مفاتيح قرار المزامنة اللي بتفضل بعد التنضيف. */
    const val KEEP_PREFIX = "sync_enabled"

    /**
     * تنضيف كل حاجة بتاعة الحساب. **بيتنفّذ عند الخروج وعند دخول حساب مختلف.**
     *
     * كل خطوة في `runCatching`: فشل تنضيف ملف مايوقفش الباقي ولا يوقف الخروج نفسه.
     */
    fun wipeAccount(ctx: Context) {
        // ١. مفتاح درايف: التوكن + اللي حواليه. `disconnect` بتمسح الاتنين.
        runCatching { DriveAuth.disconnect(ctx) }
        // ٢. باقي الملفات.
        for (name in ACCOUNT_PREFS) {
            runCatching {
                ctx.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().apply()
            }
        }
        // ٣. ملف `clinic`: إزاحة الشاشة وآخر مسار بس، الثيم والقفل بيفضلوا.
        runCatching {
            val p = ctx.getSharedPreferences("clinic", Context.MODE_PRIVATE)
            val e = p.edit()
            for (key in CLEARED_IN_CLINIC_PREFS) e.remove(key)
            for (key in p.all.keys) if (key.startsWith(SCROLL_PREFIX)) e.remove(key)
            e.apply()
        }
        // ٤. إعدادات العيادة: الاسم والتليفون والمواعيد بتاعة حساب، وقرار المزامنة لأ.
        runCatching { SettingsStore.forgetAccountPrefs(ctx) }
        // ٥. الإزاحات في الذاكرة (لو العملية دي هي نفسها اللي شغالة).
        runCatching { com.drbadr.myclinic.ui.ScrollMemory.clear() }
    }

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS_ACCOUNT, Context.MODE_PRIVATE)

    /** آخر حساب فتح على الجهاز، أو `""` لو مفيش (جهاز جديد أو بعد تحديث). */
    fun lastAccount(ctx: Context): String =
        prefs(ctx).getString(K_LAST_UID, "").orEmpty()

    fun rememberAccount(ctx: Context, uid: String) {
        if (uid.isBlank()) return
        prefs(ctx).edit().putString(K_LAST_UID, uid).apply()
    }

    /**
     * حساب جديد فتح على الجهاز: ينضّف اللي فاضل من اللي قبله؟
     *
     * `true` = **ده حساب مختلف** عن آخر حساب، وساعتها بس `AppState` بيمسح كاش العيادة
     * كمان. أول دخول على جهاز جديد (`lastAccount` فاضي) مش «تغيير حساب»: مفيش حاجة
     * قديمة تتنضّف، ومفيش سبب نمسح كاش لسه ملك حد.
     */
    fun isAccountChange(lastUid: String, uid: String): Boolean =
        lastUid.isNotBlank() && uid.isNotBlank() && lastUid != uid

    /**
     * بيتنادى بعد كل دخول ناجح. بينضّف لو الحساب اتغيّر، ويسجّل الحساب الحالي.
     *
     * **مابيمسحش كاش العيادة بنفسه:** القرار ده في `AppState` لأنه محتاج يوقف
     * المرآة والمستمعين الأول (`Cloud.wipeLocalCache` بتعمل `terminate`).
     */
    fun onSessionStart(ctx: Context, uid: String): Boolean {
        val changed = isAccountChange(lastAccount(ctx), uid)
        if (changed) wipeAccount(ctx)
        rememberAccount(ctx, uid)
        return changed
    }
}

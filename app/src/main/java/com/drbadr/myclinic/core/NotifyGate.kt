package com.drbadr.myclinic.core

import android.content.Context

/**
 * بوابة الإشعارات اللي بتخص المدير: مين مسموح له يشوفها.
 *
 * ليه ملف لوحده: كل التنبيهات الجديدة (تعديل ملف مريض، خصم، مسح ملف، حضور المساعد،
 * خطأ في التطبيق، سحابة أو درايف مش متزامنين، بيانات لسه ماطلعتش) ليها نفس الشرط
 * الأول: **المدير بس**. دي نظرة على شغل العيادة وعلى جهاز المساعد، والمساعد مالوش
 * دعوة بيها — كلامه ٢٨/١٢ إن التنبيهات دي كلها تروح للمدير.
 *
 * الشرط التاني (كام مرة تتقال) بيتضاف هنا في [once] مع التنبيهات اللي بتتكرر مع كل
 * جولة مزامنة؛ الأحداث اللي ليها معرّف ثابت (تعديل، خصم، مسح) مابتحتاجوش.
 */
object NotifyGate {

    /**
     * الجهاز ده بتاع المدير؟
     *
     * الدور بيتحفظ على الجهاز من الهوية عند الدخول ([DeviceRegistry.rememberRole])،
     * فالسؤال ده مابيكلّفش قراية من السحابة. ودور مش معروف = «مش مدير» — أضيق نسخة،
     * زي [DeviceRegistry.role] بالحرف.
     */
    fun isManager(ctx: Context): Boolean = DeviceRegistry.role(ctx) == Role.ADMIN

    private const val PREFS = "clinic_notify_gate"

    /** التشفير: المفاتيح نفسها فيها مبالغ («عليه ٣٠٠»)، فبتتخزن مشفّرة زي الطابور. */
    internal var sealer: EncryptedPrefs.Sealer = EncryptedPrefs.KeystoreSealer

    /**
     * إشعار حالة بيتكرر مع كل جولة (مزامنة فشلت، درايف مش بيرفع، بيانات مستنية):
     * مرة كل [gapMs] لكل مفتاح، والمدير بس.
     *
     * بيرجّع true لو الإشعار خرج فعلًا. والتوقيت بيتسجل **قبل** الإشعار: لو الإشعار
     * نفسه اتلغى (إذن مقفول) الحالة اتسجلت برضه، فمفيش محاولة كل ثانية.
     */
    fun once(
        ctx: Context,
        key: String,
        gapMs: Long,
        title: String,
        body: String,
        route: String,
        details: List<Pair<String, String>> = emptyList()
    ): Boolean {
        if (!isManager(ctx)) return false
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        // **المفتاح اللي مش بيتفك = «مفيش وقت محفوظ»، مش «مفيش إشعار».**
        // الاتجاه الآمن هنا إن التنبيه يتقال تاني (مرة زيادة أهون من عطل صامت)،
        // والأصل المشفّر بيتحفظ جانبًا قبل أي كتابة فوقه ([EncryptedPrefs.planWrite]).
        val last = EncryptedPrefs.readResult(ctx, p, key, sealer).text?.toLongOrNull() ?: 0L
        if (last > 0L && now - last < gapMs) return false
        EncryptedPrefs.write(ctx, p, key, now.toString(), sealer, false)
        NotificationCenter.reminder(ctx, key, title, body, route, details)
        return true
    }

    /**
     * الحالة رجعت طبيعية (مزامنة نجحت، الطابور فضى): أول فشل بعدها يبلّغ من جديد.
     * من غير المسحة دي كان أول عطل بيلوّث الصامت لآخر اليوم.
     */
    fun clear(ctx: Context, key: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(key).apply()
    }

    /**
     * **مسحة الجهاز عند الخروج / تبديل الحساب.**
     *
     * التنبيه بيتخزن بمفتاحه (وقت آخر مرة اتقال) عشان مايتكررش — والنص اللي جنبه فيه
     * مبالغ: «عليه ٣٠٠»، «محصّل النهاردة»، «دفعة ٣٠٠». فحساب خرج من التطبيق بيسيب
     * على نفس التليفون سطور فيها فلوس، واللي بيدخل بعده — مساعد ممنوع من «الحسابات» —
     * يقدر يقراها من الـSharedPreferences.
     *
     * المسحة هنا مش في شاشة: كل مسار خروج بيمرّ على `AppState.signOut`، وده اللي
     * بيضمن إن مفيش مسار بيتنسى.
     */
    fun clearAll(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}

package com.drbadr.myclinic.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.Duration
import java.time.ZonedDateTime

/**
 * شبكة أمان لتذكيرات اليوم لما الشبكة تكون مقطوعة.
 *
 * المشكلة: `ReminderWorker` شغّال كل ٢٤ ساعة على ميعاد ثابت. لو النت مقطوع الساعة ٩
 * بالليل، الشغل مابيجريش، والمحاولة اللي بعدها بكرة ٩ بالليل — يعني تذكير النهاردة
 * **ضايع**، مش متأخر. والمزامنة والباكب استناهم صح (شغلهم محتاج نت أصلاً)، إنما
 * التذكير لأ.
 *
 * الحل: كل جولة ناجحة بتحسب كمان اللي هيحتاجه الميعاد الجاي (بـ`dueReminders` نفسها،
 * بس بميعاد مستقبلي) وبتخزنه. لو الجولة اللي بعدها فشلت في القراية، بنبعت المخزّن
 * **بعلامة إنه قديم** بدل ما نبعت ولا حاجة.
 *
 * الحد: لو المخزّن أقدم من ٢٤ ساعة مش بنبعته. تذكير قديم بيسمّي مريض غلط أسوأ من
 * مفيش تذكير.
 */
object ReminderFallback {

    private const val PREFS = "clinic_reminder_fallback"
    private const val K_LIST = "pending"
    private const val K_AT = "computed_at"
    const val MAX_AGE_HOURS = 24L

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** التشفير: نفس مفتاح الطابور. التست بيحط واحد بسيط؛ التنفيذ الحقيقي Keystore. */
    internal var sealer: EncryptedPrefs.Sealer = EncryptedPrefs.KeystoreSealer

    @Volatile
    private var reportedUnreadable = false

    /**
     * النسخة المحسوبة فيها أسماء مرضى ومبالغ («عليه ٣٠٠»)، فبقت مشفّرة عند الراحة زي
     * الطابور. المشفّر اللي مش بيفك بيتحفظ جانبًا و**مايتمسحش**، والقراءة بتقول
     * «مش مقروء» بدل ما تقول «مفيش تذكيرات» — والفرق بينهم هو اللي بيخلّي الدكتور
     * يعرف إن التذكير النهاردة ضاع بدل ما يفكر إن مفيش حاجة مستحقة.
     */
    private fun noteUnreadable(ctx: Context) {
        if (reportedUnreadable) return
        reportedUnreadable = true
        runCatching {
            AlertLog.record(
                ctx,
                "تذكيرات محسوبة مابنقدرش نقراها",
                "النسخة اللي على التليفون مشفّرة ومفتاحها مش بيفكها — الأصل محفوظ، والتذكير بيتحسب من جديد لما الشبكة ترجع."
            )
        }
    }

    /** فيه نسخة محسوبة على الجهاز مشفّرة ومش بتتفك؟ */
    fun unreadable(ctx: Context): Boolean =
        EncryptedPrefs.readResult(ctx, prefs(ctx), K_LIST, sealer).unreadable

    /** بعد جولة ناجحة: خزّن اللي هيحتاجه الميعاد الجاي. */
    fun remember(
        ctx: Context,
        reminders: List<Reminder>,
        computedAt: ZonedDateTime
    ) {
        val arr = JSONArray()
        for (r in reminders) {
            val d = JSONArray()
            for ((k, v) in r.details) d.put(JSONObject().put("k", k).put("v", v))
            arr.put(
                JSONObject()
                    .put("key", r.key).put("title", r.title).put("body", r.body)
                    .put("route", r.route).put("details", d)
            )
        }
        val p = prefs(ctx)
        EncryptedPrefs.write(ctx, p, K_LIST, arr.toString(), sealer, false)
        EncryptedPrefs.write(ctx, p, K_AT, computedAt.toString(), sealer, false)
    }

    /** الجولة فشلت: ابعت المخزّن لو لسه حديث، ومعلّم إنه من آخر تحديث. */
    fun replay(ctx: Context, now: ZonedDateTime): Int {
        val p = prefs(ctx)
        val list = EncryptedPrefs.readResult(ctx, p, K_LIST, sealer)
        if (list.unreadable) {
            noteUnreadable(ctx)
            return 0
        }
        val raw = list.text ?: return 0
        val atText = EncryptedPrefs.readResult(ctx, p, K_AT, sealer).text ?: return 0
        val at = runCatching { ZonedDateTime.parse(atText) }.getOrNull() ?: return 0
        val age = Duration.between(at, now)
        if (age.toHours() >= MAX_AGE_HOURS) {
            AlertLog.record(
                ctx,
                "تذكير النهاردة ضاع",
                "الشبكة مقطوعة من ${age.toHours()} ساعة، وآخر تذكير محسوب أقدم من الحد " +
                    "(${MAX_AGE_HOURS} ساعة) — مفيش تذكير اتبعت."
            )
            return 0
        }
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return 0
        // **الصلاحية بتتسأل وقت الإرسال، مش وقت التخزين.** التذكيرات المخزنة اتحسبت
        // على جهاز وكان فيه «الحسابات» ساعتها؛ لو الصلاحية اتشالت بعد كده، النسخة
        // القديمة كانت بتتبعت بأرقامها — مبلغ على جهاز مساعد مالوش حسابات.
        val accounts = DeviceRegistry.canSeeAccounts(ctx)
        var sent = 0
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val key = o.optString("key")
            if (key.isBlank() || ReminderLog.wasSent(ctx, key)) continue
            if (!accounts && isMoneyRoute(o.optString("route"))) continue
            val details = mutableListOf<Pair<String, String>>()
            val d = o.optJSONArray("details")
            if (d != null) for (j in 0 until d.length()) {
                val kv = d.optJSONObject(j) ?: continue
                details.add(kv.optString("k") to kv.optString("v"))
            }
            val stamp = "آخر تحديث قبل ${age.toHours()} ساعة — الشبكة مقطوعة"
            NotificationCenter.reminder(
                ctx, key, o.optString("title"),
                o.optString("body") + "\n" + stamp,
                o.optString("route"), details
            )
            ReminderLog.markSent(ctx, key, now)
            sent++
        }
        AlertLog.record(
            ctx,
            "تذكيرات من آخر تحديث",
            "الشبكة مقطوعة، واتبعت $sent تذكير من آخر نسخة محسوبة قبل ${age.toHours()} ساعة."
        )
        return sent
    }

    /**
     * التذكيرات اللي فيها أرقام فلوس: المديونيات (الحسابات) والتقارير اليومية
     * والأسبوعية والشهرية. المستلزمات والمتابعات مالهمش علاقة بالفلوس.
     */
    internal fun isMoneyRoute(route: String): Boolean = route == "accounts" || route == "reports"

    /** جولة فشلت وقبلها ماكانش فيه حاجة مخزّنة. */
    fun recordFailure(ctx: Context, why: String) {
        AlertLog.record(ctx, "تذكير النهاردة ماجاش", why)
    }
}

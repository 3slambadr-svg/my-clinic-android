package com.drbadr.myclinic.core

import android.content.Context
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

/**
 * «اتنقل» — قاعدة **المفتاح الواحد**: بعد ما الجهاز ينتقل للتطبيق الجديد، التطبيق
 * القديم على الجهاز ده مابيكتبش تاني.
 *
 * **ليه دي أخطر حاجة في النقل كله:** لو الاتنين كتبوا في نفس الوقت، آخر واحد بيكسب.
 * يعني حجز اتعدّل في القديم بعد ما الجديد شاف النسخة الصح بيرجع لقيمة قديمة، ودفعة
 * اتسجلت في الجديد بتتمسح من مستند كتبه القديم. مفيش تعارض بيتحل بعد كده، لأن
 * الكتابة مش تعارض — هي ببساطة آخر قيمة وصلت.
 *
 * **العلامة بتتحط في مكانين:** على الجهاز (هي اللي بتوقف الكتابة على التليفون ده)،
 * وعلى مستند الجهاز في السيرفر (عشان الجديد والمدير يعرفوا إن القديم على الجهاز ده
 * اتقفل — وده اللي بيمنع إن حد يفتح القديم تاني ويكتب). وفورًا بعدها بيتلغي توكن
 * الإشعارات: جهاز «اتنقل» مابيوصلوش تنبيهين لنفس الحجز من نسختين.
 *
 * **مفيش مسار بيحط العلامة قبل تحقق أخضر.** [mark] بترفض تتنفّذ لو [verified] مش
 * `true`، والنداء الوحيد اللي في التطبيق ([com.drbadr.myclinic.ui.MigrateGateScreen])
 * بينده بعد ما كل الفحوصات تبقى خضرا. ولو حاجة في النص فشلت، العلامة المحلية
 * بتتحط برضه — الأسوأ إن القديم يفضل يكتب، مش إن العلامة تضيع.
 */
object MigrateHandoff {

    private const val PREFS = "clinic_handoff"
    private const val K_MOVED = "moved"
    private const val K_AT = "at"
    private const val K_UID = "uid"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /**
     * الجهاز ده «اتنقل»؟
     *
     * بتتقري من القرص في كل كتابة — مفيش نسخة في الذاكرة: الكتابة اللي بتعدّي بعد
     * العلامة هي بالظبط اللي القاعدة دي موجودة تمنعها، فالسؤال لازم يكون من الأصل.
     */
    fun moved(ctx: Context): Boolean =
        runCatching { prefs(ctx).getBoolean(K_MOVED, false) }.getOrDefault(false)

    /** وقت العلامة، أو صفر. */
    fun movedAt(ctx: Context): Long =
        runCatching { prefs(ctx).getLong(K_AT, 0L) }.getOrDefault(0L)

    data class MarkResult(
        /** العلامة المحلية — دي اللي بتوقف الكتابة. */
        val local: Boolean,
        /** مستند الجهاز على السيرفر. `false` معناه العلامة على التليفون بس. */
        val server: Boolean,
        /** توكن الإشعارات اتلغى (أو مكانش فيه توكن أصلاً). */
        val tokenRevoked: Boolean,
        val why: String = ""
    )

    /**
     * تحط العلامة: السيرفر الأول، وبعدها المحلي، وبعدها إلغاء توكن الإشعارات.
     *
     * الترتيب مقصود: **لو السيرفر وقع، العلامة المحلية بتتحط برضه** — أمان البيانات
     * على التليفون أهم من إن السيرفر يعرف. والعكس ممنوع: مفيش علامة سيرفر من غير
     * علامة محلية، وإلا يبقى فيه جهاز السيرفر شايفه مقفول وهو لسه بيكتب.
     *
     * `suspend` لأن كتابة السيرفر وإلغاء التوكن شبكة. مابتترميش استثناءات: كل خطوة
     * في `runCatching` ونتيجتها في [MarkResult].
     */
    suspend fun mark(ctx: Context, uid: String?, verified: Boolean): MarkResult {
        if (!verified) {
            // حارس مش تشريف: نداء غلط هنا معناها نسخة قديمة بتتقفل قبل التأكد إن
            // اللي عليها وصل السيرفر — وده فقد بيانات، مش خطأ في الشاشة.
            Diag.record(Guards.DATA, "اتنقل: اترفضت قبل التحقق", "العلامة ماحطتش")
            return MarkResult(local = false, server = false, tokenRevoked = false, why = "التحقق مش أخضر")
        }

        val token = runCatching { DeviceRegistry.cachedToken(ctx) }.getOrDefault("")
        val server = if (token.isNotBlank() && !uid.isNullOrBlank() && Cloud.configured) {
            runCatching {
                Cloud.db().document(Cloud.CLINIC_PATH).collection("devices")
                    .document(DeviceRegistry.docId(uid, token))
                    .set(
                        mapOf(
                            "moved" to true,
                            "movedAt" to System.currentTimeMillis(),
                            // الجهاز مابقاش بياخد شغل: العلامة دي هي اللي بتمنعه
                            // من الاستقبال لو حد بص على مستنداته.
                            "active" to false
                        ),
                        SetOptions.merge()
                    ).await()
                true
            }.getOrDefault(false)
        } else false

        val local = runCatching {
            prefs(ctx).edit()
                .putBoolean(K_MOVED, true)
                .putLong(K_AT, System.currentTimeMillis())
                .putString(K_UID, uid.orEmpty())
                .commit()
        }.getOrDefault(false)

        // التوكن بعد العلامة: [DeviceRegistry.unregister] بيمسح التوكن وبيوقف الخدمة
        // والمستمعين والجداول — وده اللي بيمنع تنبيهين لنفس الحجز من نسختين.
        val revoked = runCatching { DeviceRegistry.unregister(ctx); true }.getOrDefault(false)

        Diag.record(
            Guards.DATA,
            "اتنقل: العلامة اتحطت",
            "محلي=" + local + " سيرفر=" + server + " توكن=" + revoked
        )
        return MarkResult(local = local, server = server, tokenRevoked = revoked)
    }
}

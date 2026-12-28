package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.SetOptions
import java.util.UUID

/**
 * «بيانات لسه ماطلعتش للسحابة» — نفس التنبيه اللي على التليفون، بس مكتوب في السحابة.
 *
 * ليه: التنبيه ده كان بيتولد جوه التطبيق وبس ([Outbox.checkStuck])، فالدكتور يعرفه لو
 * فتح التطبيق. سكريبت تلجرام بيقرا Firestore، فمستحيل يشوف تنبيه اتكتب على التليفون
 * ومالوش مستند في السحابة. الملف ده هو المستند الناقص.
 *
 * **الشكل هو نفسه شكل أحداث [Audit] بالحرف** — `kind` و`at` و`byUid` و`by` و`session`
 * و`seq` و`screen` و`targetId` و`targetName` و`note` — وفي نفس المجموعة
 * `clinics/main2/audit`. الفرق الوحيد إن معرّف المستند ثابت لكل «حلقة» بدل ما يكون
 * متسلسل، عشان إعادة الكتابة تستبدل نفس المستند بدل ما تعمل مستند جديد.
 * (`UploadAlertTest` بيتأكد إن اسم المجموعة لسه زي `Audit.COLLECTION`.)
 *
 * **الطابور نفسه مابيتلمسش هنا خالص.** مفيش `Outbox.enqueue`، مفيش `Outbox.schedule`،
 * مفيش محاولة رفع تانية: قراية عدّاد الطابور وعمر أقدم بند، وبعدين كتابة واحدة على
 * Firestore. الكتابة دي مش بند في الطابور، فمابتظهرش في عدّاد «N تسجيل» اللي على
 * الشاشة ومابتغيّرش إعادة المحاولة ولا الـbackoff.
 *
 * **ومرة واحدة لكل حلقة.** الحلقة = الطابور واقف بسبب فشل الرفع، من أول ما يعدّي
 * عتبة [STUCK_MS] لحد ما الطابور يتفضّى. أول ما يتفضّى، [reset] بيمسح العلامة،
 * فالفشل اللي بعده بيقول من جديد. يعني المحاولات المتكررة كل ٣٠ ثانية وكل ربع ساعة
 * جوه نفس الحلقة مابتكتبش ولا مستند واحد زيادة.
 *
 * **ومفيش اسم مريض ومفيش مبلغ**: اللي بيتكتب عدّ البنود وعمر أقدمها وبس — نفس نص
 * التنبيه المحلي بالحرف. والمساعد اللي مالوش «الحسابات» مالوش علاقة: الحدث مافيهوش
 * فلوس أصلاً، وقرايته على جهاز المدير زي باقي [Audit].
 */
object UploadAlert {

    /** نوع الحدث — اللي سكريبت تلجرام بيتعرف عليه. */
    const val KIND = "upload_pending"

    /**
     * نفس مجموعة [Audit] بالحرف.
     *
     * الحرف متكرر عن قصد مش سهو: [Audit] مش من الملفات اللي الهارنس الأوفلاين
     * بيجمّعها، فأي إشارة ليه من هنا بتوقف الكومبايلر على unresolved reference.
     * اللي بيمنع الانحراف إن `UploadAlertTest` بيتأكد إن الاتنين لسه نفس القيمة.
     */
    const val COLLECTION = "audit"

    private const val PREFS = "upload_alert"
    private const val K_EPISODE = "episode"

    /**
     * أقل مدة تخلّي الطابور «واقف»: نفس عتبة [Outbox.checkStuck] بالحرف.
     *
     * أقل من كده مش مشكلة، ده محاولة فشلت واللي بعدها نجح. والتنبيه المحلي
     * بيستنى نفس الـ١٥ دقيقة، فالاتنين بيقولوا في نفس اللحظة.
     */
    internal const val STUCK_MS = 15L * 60L * 1000L

    /**
     * الحلقة دي اتقالت خلاص؟ دالة نقية عشان تتقاس من غير جهاز.
     *
     * [episode] هو معرّف الحلقة اللي اتكتبت ومحفوظ على القرص. فاضي = مفيش حلقة
     * مفتوحة، فالحدث يتكتب. مش فاضي = نفس الحلقة، فمفيش كتابة تانية.
     */
    internal fun shouldWrite(pending: Int, ageMs: Long, episode: String): Boolean =
        pending > 0 && ageMs >= STUCK_MS && episode.isBlank()

    /** سطر التفاصيل: عدد البنود وعمر أقدمها. مفيش اسم ومفيش مبلغ. */
    internal fun line(pending: Int, minutes: Long): String =
        pending.toString() + " تسجيل لسه على التليفون · أقدمهم من " + minutes + " دقيقة"

    /** معرّف مستند الحلقة: ثابت لكل حلقة، فإعادة الكتابة بتستبدل مش بتكرر. */
    internal fun docId(uid: String, episode: String): String = uid + "_up_" + episode

    /**
     * بيتنادى من [Outbox.checkStuck] بنفس اللحظة اللي الدكتور بيتقال له فيها على
     * التليفون. كل الشروط (العدّاد، والعتبة) بتتأكد هنا كمان، فمش مهم مين نادى.
     */
    fun onStuck(
        ctx: Context,
        pending: Int,
        ageMs: Long,
        now: Long = System.currentTimeMillis()
    ) {
        if (BuildConfig.READ_ONLY) return
        if (pending <= 0) {
            reset(ctx)
            return
        }
        if (ageMs < STUCK_MS) return
        // السحابة مش متظبطة أو مفيش جلسة: مفيش مكان يتكتب فيه، ومفيش علامة تتحط —
        // الحلقة تفضل مفتوحة، وأول ما السحابة تبقى جاهزة الحدث يتكتب.
        if (!Cloud.init(ctx)) return
        val uid = uid() ?: return
        val p = prefs(ctx)
        val open = p.getString(K_EPISODE, "") ?: ""
        if (!shouldWrite(pending, ageMs, open)) return
        // العلامة قبل الكتابة، زي [Audit] و[EventLog]: الحلقة اللي اتقالت مابتتقالش
        // تاني حتى لو الكتابة نفسها فشلت. الفشل بيتسجل في سجل الأخطاء (تحت)، والتنبيه
        // المحلي على التليفون شغال في الحالتين — مش هنضرب السحابة كل ربع ساعة.
        val episode = newEpisode(now)
        p.edit().putString(K_EPISODE, episode).apply()
        write(ctx, uid, episode, pending, ageMs / 60_000L)
    }

    /**
     * الطابور اتفضّى: الحلقة خلصت.
     *
     * من غير المسحة دي كانت العلامة تفضل على القرص للأبد، والفشل اللي بعدها (يوم أو
     * شهر) مايتقالش خالص، لأن التطبيق فاكر إنه قاله.
     */
    fun reset(ctx: Context) {
        val p = prefs(ctx)
        if ((p.getString(K_EPISODE, "") ?: "").isBlank()) return
        p.edit().remove(K_EPISODE).apply()
    }

    private fun write(ctx: Context, uid: String, episode: String, pending: Int, minutes: Long) {
        val fields: Map<String, Any> = mapOf(
            "kind" to KIND,
            "at" to System.currentTimeMillis(),
            "byUid" to uid,
            // مفيش اسم شخص في الحدث: هو عن بيانات واقفة على تليفون، مش عن حد عمل حاجة.
            // اللي عايز يعرف التليفون يقرا `byUid` من `users`.
            "by" to "",
            "session" to episode,
            // الحلقة بتتكتب مرة واحدة، فالرقم ثابت — `seq` هنا للشكل بس.
            "seq" to 1,
            "screen" to "",
            "targetId" to "",
            "targetName" to "",
            "note" to line(pending, minutes)
        )
        try {
            Cloud.db().document(Cloud.CLINIC_PATH).collection(COLLECTION)
                .document(docId(uid, episode))
                .set(fields, SetOptions.merge())
                .addOnFailureListener { e ->
                    Diag.record(
                        "UPLOAD",
                        "حدث «بيانات مطرفعتش» مااتكتبش",
                        e.message ?: e.javaClass.simpleName
                    )
                }
        } catch (e: Exception) {
            Diag.record(
                "UPLOAD",
                "حدث «بيانات مطرفعتش» مااتكتبش",
                e.message ?: e.javaClass.simpleName
            )
        }
    }

    private fun prefs(ctx: Context): android.content.SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun uid(): String? = try {
        FirebaseAuth.getInstance().currentUser?.uid?.takeIf { it.isNotBlank() }
    } catch (e: Exception) {
        null
    }

    /** معرّف الحلقة: عشوائي، ومحدود الطول عشان اسم المستند يفضل مقروء. */
    private fun newEpisode(now: Long): String =
        java.lang.Long.toString(now, 36) + "-" +
            UUID.randomUUID().toString().replace("-", "").take(6)
}

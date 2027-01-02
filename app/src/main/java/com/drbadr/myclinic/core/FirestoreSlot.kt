package com.drbadr.myclinic.core

/**
 * خزنة المثيل الواحد لـFirestore — والمسح بيتحكم فيها.
 *
 * **العيب اللي الملف ده بيقفله (٢/١ ٢٠٢٧):** `Cloud.wipeLocalCache` كان بينادي
 * `db().terminate()` وبعده `db().clearPersistence()`.
 *
 * القياس على SDK 25.1.1 (اللي BOM 33.7.0 بيثبّته، وهو اللي في الكاتالوج) قال:
 * `terminate()` بتشيل المثيل من سجل `FirestoreMultiDbComponent`، فالـ`getInstance()`
 * اللي بعدها **بتبني مثيل جديد شغال** — يعني المثيل مش بيموت، والكتابة اللي بعده
 * بتتقبل. (المرجع القديم لوحده هو اللي بيموت: أي كتابة عليه بترمي
 * `IllegalStateException: The client has already been terminated`.)
 *
 * **بس نفس القياس طلّع العيب الحقيقي:** `clearPersistence()` بترمي
 * `Persistence cannot be cleared while the firestore instance is running` لو أي حد
 * لمس المثيل الجديد قبلها. والوركرز (`SyncWorker`, `EventPoster`, `ReminderWorker`,
 * `UnpaidVisitWatch`, `Audit`, `Identity`, `PasswordChange`) بينادوا `Cloud.db()` من
 * ثريدات تانية في نفس اللحظة — فالمسح كان بيسقط في السكوت، وكاش الحساب اللي قبله
 * (مرضى ودفعات) يفضل على الجهاز بعد ما التطبيق يقول «اتنضف».
 *
 * القواعد اللي الكلاس ده بيفرضها:
 *  ١) مثيل واحد بس، و[get] هي الباب الوحيد ليه.
 *  ٢) أثناء المسح [get] **مابتبنيش** مثيل: بترمي [CloudNotReady]. الوركر بيوقف
 *     (ويكمّل في محاولته الجاية) بدل ما يلمس المثيل ويكسر المسح.
 *  ٣) المسح بيمسح **قبل** ما ينشر المثيل. لو حد سبقه ولمس المرشح، بيقتله ويجرب
 *     واحد جديد — بعدد محاولات محدود.
 *  ٤) لو المسح مافشلش: **مفيش مثيل بينشر**، والخطأ بيفضل محفوظ فـ[get] تفضل ترمي
 *     لحد ما العملية تتقفل وتفتح. ممنوع حد يعلن «اتنضف» وهو ما اتنضفش.
 */
class CloudNotReady(message: String, cause: Throwable? = null) : IllegalStateException(message, cause)

internal class FirestoreSlot<T>(
    private val fresh: () -> T,
    private val attempts: Int = 3,
) {

    private val lock = Any()

    @Volatile
    private var instance: T? = null

    /** مسح شغال دلوقتي: ممنوع أي حد يبني مثيل. */
    @Volatile
    private var wiping = false

    /** آخر مسح فشل: ممنوع نبني مثيل والكاش القديم لسه على الجهاز. */
    @Volatile
    private var failure: Throwable? = null

    /** المثيل الحالي، وبتبني واحد أول مرة بس. */
    fun get(): T {
        instance?.let { return it }
        synchronized(lock) {
            instance?.let { return it }
            failure?.let {
                throw CloudNotReady(
                    "كاش الحساب اللي قبله لسه على الجهاز — المسح مافشلش. اقفل التطبيق وافتحه تاني",
                    it
                )
            }
            if (wiping) {
                throw CloudNotReady("بيتمسح كاش الحساب اللي قبله دلوقتي — استنى لحظة")
            }
            return fresh().also { instance = it }
        }
    }

    /**
     * يمسح المثيل الحالي ويبني واحد منضّف وينشره.
     *
     * بترجع عدد المحاولات اللي احتاجتها. **بترمي** [CloudNotReady] لو المسح ماحصلش —
     * مفيش «نجحت» كاذبة.
     */
    suspend fun wipe(terminate: suspend (T) -> Unit, clear: suspend (T) -> Unit): Int {
        var held: T? = null
        synchronized(lock) {
            held = instance
            instance = null
            wiping = true
            failure = null
        }
        try {
            // المثيل القديم بيتقفل؛ لو كان ميت أصلاً (مسح تاني) ده مش خطأ.
            (held as T?)?.let { runCatching { terminate(it) } }

            var last: Throwable? = null
            for (attempt in 1..attempts) {
                val candidate = fresh()
                val cleared = runCatching { clear(candidate) }
                if (cleared.isSuccess) {
                    synchronized(lock) {
                        instance = candidate
                        wiping = false
                    }
                    return attempt
                }
                // حد لمس المرشح قبل التنضيف (مثيل اتبنى واشتغل في النص): اقتله وجرّب واحد جديد.
                last = cleared.exceptionOrNull()
                runCatching { terminate(candidate) }
            }

            val cause = last ?: IllegalStateException("المسح فشل من غير سبب")
            synchronized(lock) {
                failure = cause
                wiping = false
            }
            throw CloudNotReady(
                "كاش الحساب اللي قبله لسه على الجهاز — المسح فشل. اقفل التطبيق وافتحه تاني",
                cause
            )
        } catch (t: Throwable) {
            synchronized(lock) { wiping = false }
            throw t
        }
    }
}

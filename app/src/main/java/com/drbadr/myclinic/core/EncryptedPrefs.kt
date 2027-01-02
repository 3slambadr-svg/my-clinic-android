package com.drbadr.myclinic.core

import android.content.Context
import android.content.SharedPreferences

/**
 * تخزين على الجهاز **مشفّر عند الراحة**، مع ترحيل آمن من النص العادي.
 *
 * المشكلة اللي الملف ده بيحلها (جرد الأمان ١/١): `Outbox` و`IdentityCache` كانوا
 * بيكتبوا JSON نص صريح في `SharedPreferences`، والتطبيق ده فيه فلوس وزيارات وبيانات
 * مرضى. أي حد يشوف تخزين التطبيق (جهاز مسروق، نسخة احتياطية للتطبيق، روت) يقرا
 * كل حاجة.
 *
 * **القاعدتان اللي الملف كله مبني عليهم:**
 *
 * ١. **الفك الفاشل مايمسحش حاجة أبدًا.** `SecretVault.get` بتمسح القيمة لما الفك يفشل،
 *    وده صح لتوكن درايف (توكن بايظ أسوأ من مفيش توكن) وغلط تمامًا لطابور فيه دفعة
 *    اتاخدت من مريض. هنا: المشفّر اللي مش بيفك بيتحفظ **جانبًا** مرة واحدة
 *    (`<key>.unreadable`) والقيمة الأصلية بتفضل مكانها.
 *
 * ٢. **الترحيل بيتحقق قبل ما يتكتب.** النص القديم بيتشفّر، وبيتفك تاني، ولو اللي رجع
 *    هو نفسه بالحرف بنكتب المشفّر. لو الفك رجّع أي حاجة تانية — النص بيفضل زي ما هو.
 *
 * اللي بيتقاس في التستات هو [plan] — دالة نقية على النص، من غير `SharedPreferences`
 * ومن غير Keystore. الـI/O حواليها تلات سطور.
 */
object EncryptedPrefs {

    /** البادئة اللي بتقول «القيمة دي مشفّرة». اللي مالهاش بادئة = نص قديم. */
    const val PREFIX = "v1:"

    /** اللاحقة اللي المشفّر اللي مش بيفك بيتحفظ تحتها، عشان مايتوهش. */
    const val SIDE_SUFFIX = ".unreadable"

    /** تشفير نص. التنفيذ الحقيقي [KeystoreSealer]؛ التست بيحط واحد بسيط. */
    interface Sealer {
        /** بيرجّع النص المشفّر، أو null لو التشفير مش متاح. */
        fun seal(plain: String): String?

        /** بيرجّع النص الأصلي، أو null لو المفتاح مش بيفكه. */
        fun open(blob: String): String?
    }

    /**
     * القرار: إيه اللي القارئ يشوفه، وإيه اللي يتكتب تاني، وإيه اللي يتحفظ جانبًا.
     *
     * مفيش فيه حقل «امسح» — **بالقصد**. مافيش مسار في الملف ده بيمسح قيمة.
     */
    data class Plan(
        /** اللي القارئ بيستخدمه، أو null لو مفيش حاجة مقروءة. */
        val text: String?,
        /** لو مش null: يتكتب مكان القيمة الأصلية (ترحيل اتحقق منه). */
        val rewrite: String?,
        /** لو مش null: يتحفظ تحت `<key>.unreadable` (مرة واحدة، لو مش موجود). */
        val sideCopy: String?,
        /** المشفّر موجود بس مش بيفك — القارئ لازم يعرف إن فيه حاجة ضاعت. */
        val unreadable: Boolean
    )

    /**
     * يقرر مصير قيمة مخزّنة. **دالة نقية**: نفس المدخلات = نفس المخرجات، ومفيش أي أثر.
     */
    fun plan(raw: String?, sealer: Sealer): Plan {
        // مفيش قيمة: مفيش حاجة نعملها.
        if (raw == null) return Plan(null, null, null, false)

        if (raw.startsWith(PREFIX)) {
            val body = raw.substring(PREFIX.length)
            val plain = sealer.open(body)
            if (plain != null) return Plan(plain, null, null, false)
            // مشفّر ومش بيفك (مفتاح اتغير، أو البيانات اتلخبطت): بنحفظ نسخة جانبية
            // عشان مايتوهش، والقيمة الأصلية بتفضل مكانها.
            return Plan(null, null, raw, true)
        }

        // نص قديم (قبل التشفير): بنشفّره، و**بنتحقق** إنه بيفك لنفس النص قبل ما نكتب.
        val sealed = sealer.seal(raw)
        if (sealed != null && sealer.open(sealed) == raw) {
            return Plan(raw, PREFIX + sealed, null, false)
        }
        // التشفير مش متاح أو مش مضمون: النص بيفضل زي ما هو. **مابنضيّعش بيانات
        // عشان نبقى مشفّرين.**
        return Plan(raw, null, null, false)
    }

    /**
     * يقرا قيمة، ويعمل الترحيل لو لزم. بيرجّع النص أو null.
     *
     * ملاحظة: لو القيمة مشفّرة ومش بتفك، بيرجّع null **وبيسيب القيمة مكانها** —
     * اللي بينادي بيتعامل مع «مفيش» زي ما هو متعوّد، والبيانات لسه على الجهاز.
     */
    /**
     * نتيجة قراءة: النص، **وهل اللي على الجهاز مشفّر ومش بيفك**.
     *
     * «مفيش قيمة» و«فيه قيمة بس مابنقدرش نقراها» حاجتين مختلفتين، وكل اللي بيقرا
     * من المخزن ده لازم يفرّق بينهم: الأولانية طبيعية، والتانية معناها إن فيه بيانات
     * على الجهاز محتاجة حد يبص عليها — مش إن مفيش حاجة.
     */
    data class ReadResult(val text: String?, val unreadable: Boolean)

    fun readResult(ctx: Context?, p: SharedPreferences?, key: String, sealer: Sealer?): ReadResult {
        if (p == null) return ReadResult(null, false)
        val raw = runCatching { p.getString(key, null) }.getOrNull() ?: return ReadResult(null, false)
        val pl = plan(raw, sealer ?: NoSealer)
        pl.sideCopy?.let { side ->
            runCatching {
                if (!p.contains(key + SIDE_SUFFIX)) {
                    p.edit().putString(key + SIDE_SUFFIX, side).apply()
                }
            }
        }
        pl.rewrite?.let { next -> runCatching { p.edit().putString(key, next).apply() } }
        return ReadResult(pl.text, pl.unreadable)
    }

    fun read(ctx: Context?, p: SharedPreferences?, key: String, sealer: Sealer?): String? =
        readResult(ctx, p, key, sealer).text

    /**
     * قرار الكتابة: إيه اللي يتحفظ جانبًا **قبل** ما القيمة الأصلية تتغطّى، وإيه اللي يتكتب.
     *
     * **ليه ده موجود:** [plan] بتحمي القراءة — بتقرا المشفّر اللي مش بيفك، بتحفظه
     * جانبًا، وبترجّع «مفيش». لكن **الكتابة** كانت بتحط قيمة جديدة فوق المفتاح من غير
     * ما تقرا اللي عليه أصلًا: `IdentityCache.save` (ومسار حفظ تاني) بيكتب من غير
     * `read` قبله، فالمشفّر اللي مش بيفك كان بيتغطّى ويفضل منه صفر حاجة — نفس الحاجة
     * اللي [Plan.sideCopy] موجود عشانها، بس من الباب التاني.
     *
     * دالة نقية: نفس المدخلات = نفس المخرجات، ومفيش I/O.
     */
    data class WritePlan(
        /** لو مش null: يتكتب تحت `<key>.unreadable` (مرة واحدة) قبل الكتابة. */
        val sideCopy: String?,
        /** القيمة اللي بتتكتب مكان القيمة الأصلية. */
        val value: String
    )

    /**
     * يقرر الكتابة. **دالة نقية.**
     *
     * الأصل اللي على القرص بيتحفظ جانبًا في حالة واحدة بس: إنه مشفّر **ومش بيفك** —
     * يعني الدليل الوحيد على اللي كان مكتوب، وكتابة فوقه = مسح. المشفّر اللي بيفك
     * مالوش لازمة (نفس النص هيتكتب)، والنص القديم كذلك (هو هو اللي بيتشفّر).
     */
    fun planWrite(existing: String?, plain: String, sealer: Sealer?): WritePlan {
        val sealed = sealer?.seal(plain)
        val value = if (sealed != null) PREFIX + sealed else plain
        val sideCopy = if (existing != null && existing.startsWith(PREFIX) &&
            sealer?.open(existing.substring(PREFIX.length)) == null
        ) existing else null
        return WritePlan(sideCopy, value)
    }

    /** يحط النسخة الجانبية في المحرّر، مرة واحدة بس: اللي موجود بالفعل مايتكتبش فوقه. */
    private fun keepSideCopy(
        p: SharedPreferences,
        e: SharedPreferences.Editor,
        key: String,
        side: String?
    ) {
        if (side == null) return
        val present = runCatching { p.contains(key + SIDE_SUFFIX) }.getOrDefault(false)
        if (!present) e.putString(key + SIDE_SUFFIX, side)
    }

    /**
     * يكتب نص، مشفّر لو التشفير متاح. بيرجّع false لو الكتابة نفسها فشلت.
     *
     * `sync = true` بيستنى القرص (زي ما `Outbox` بيعمل مع الدفعات).
     */
    fun write(
        ctx: Context?,
        p: SharedPreferences?,
        key: String,
        plain: String,
        sealer: Sealer?,
        sync: Boolean
    ): Boolean {
        if (p == null) return false
        val existing = runCatching { p.getString(key, null) }.getOrNull()
        val plan = planWrite(existing, plain, sealer)
        val e = p.edit()
        keepSideCopy(p, e, key, plan.sideCopy)
        e.putString(key, plan.value)
        return runCatching { if (sync) e.commit() else { e.apply(); true } }.getOrDefault(false)
    }

    /**
     * محرّر جاهز على القيمة المشفّرة، للنداءات اللي محتاجة تقرر بنفسها `commit()` من `apply()`.
     *
     * `Outbox.persist` بتستنى القرص للدفعات (`commit`) وماتستناش لغيرها، فالقرار
     * لازم يفضل عندها — والتشفير يحصل قبله مرة واحدة، وبنفس حارس [planWrite].
     */
    fun editFor(
        p: SharedPreferences,
        key: String,
        plain: String,
        sealer: Sealer?
    ): SharedPreferences.Editor {
        val existing = runCatching { p.getString(key, null) }.getOrNull()
        val plan = planWrite(existing, plain, sealer)
        val e = p.edit()
        keepSideCopy(p, e, key, plan.sideCopy)
        return e.putString(key, plan.value)
    }

    /** لما مفيش تشفير متاح: كل حاجة تفشل، فالكتابة تبقى نص عادي والقراءة تقرا القديم. */
    object NoSealer : Sealer {
        override fun seal(plain: String): String? = null
        override fun open(blob: String): String? = null
    }

    /**
     * التنفيذ الحقيقي: مفتاح AES-GCM في Android Keystore عبر [SecretVault].
     *
     * `appCtx` بيتحط مرة واحدة من `Outbox.init` (أول حاجة بتلمس التخزين في التطبيق).
     */
    object KeystoreSealer : Sealer {
        @Volatile
        private var appCtx: Context? = null

        fun install(ctx: Context) {
            appCtx = ctx.applicationContext
        }

        override fun seal(plain: String): String? = appCtx?.let { SecretVault.sealText(it, plain) }

        override fun open(blob: String): String? = appCtx?.let { SecretVault.openText(it, blob) }
    }
}

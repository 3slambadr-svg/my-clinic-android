package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

/**
 * سجل الأحداث اللي **مستندها نفسه مابيشيلش الخبر**: مسح ملف مريض، ومسح حجز، ومسح دفعة.
 *
 * المشكلة: المريض لما بيتمسح، المستند اللي كان بيقول مين عدّله بيختفي معاه. المستمع
 * على `patients` بيشوف «اتشال» وبس — مفيش اسم ولا صاحب، ومستند ممسوح مابيتقراش من
 * نفسه. فالمدير مايعرفش مين مسح.
 *
 * الحل: الجهاز اللي بيمسح بيكتب مستند صغير في مجموعة `audit` **قبل** المسح، وفيه
 * مين عملها واسم الملف. جهاز المدير بيقرا المجموعة دي ([AuditFeed]) ويحوّلها لإشعار.
 *
 * ليه مش حدث زي الحجز: الحجز بيتشاف بعد ما يتكتب، والمسح مابيسيبش حاجة تتشاف.
 * والمجموعة صغيرة بطبعها: مستند لكل مسح، من غير أي صورة أو نسخة من بيانات العيادة —
 * الاسم والحدث وبس.
 *
 * **اللي مابيتكتبش هنا عمدًا: أي مبلغ** — واسم المريض في حدث المسح بيتسجل في سجل
 * التنبيهات المحلي على جهاز المدير، مش في نص الإشعار (SPEC 12.3).
 */
object Audit {

    /** مجموعة السجل: `clinics/main2/audit/{uid}_{session}_{seq}`. */
    const val COLLECTION = "audit"

    const val KIND_SCREEN = "screen"
    const val KIND_DELETE = "patient_delete"

    /**
     * مسح حجز ومسح دفعة: قبل كده ماكانش ليهم أي أثر خالص — الحذف بيتم على طول،
     * ومفيش مستند بيفضل يقول إنه حصل ولا مين عمله. الدكتور طلب ٢٨/١٢ يعرف.
     */
    const val KIND_BOOKING_DELETE = "booking_delete"
    const val KIND_PAYMENT_DELETE = "payment_delete"

    /**
     * خطأ في التطبيق — الحدث اللي كان بيتكتب على التليفون بس.
     *
     * التنبيه «خطأ في التطبيق» بيتولّد جوه الجهاز ([Diag]) ومابيوصلش السحابة،
     * فسكريبت تلجرام ماكانش بيشوفه. الحدث ده بيكتبه في نفس المجموعة بنفس الحقول،
     * فبيوصل زي باقي التنبيهات.
     */
    const val KIND_ERROR = "app_error"

    private val seq = AtomicInteger(0)

    /**
     * معرّف الجلسة: عشوائي لكل فتحة تطبيق.
     *
     * ليه: «الانتقال» معناه حاجة حصلت في جلسة معيّنة. من غيره، نفس الشاشة في فتحة
     * تانية كانت هتبان نفس الحدث، وإعادة الإرسال كانت هتخلي الإشعار القديم يرجع.
     */
    private val session: String by lazy { UUID.randomUUID().toString().replace("-", "").take(10) }

    fun sessionId(): String = session

    fun nextSeq(): Int = seq.incrementAndGet()

    /**
     * بيكتب حدث في السجل. بيرجّع معرّف المستند، أو null لو ماحصلش كتابة.
     *
     * مابيرميش استثناء أبدًا: السجل ده **ملحق** بالعملية اللي بيوصفها. لو الكتابة
     * فشلت (شبكة، أو قاعدة بترفض المجموعة)، العملية نفسها (المسح، الانتقال) لازم
     * تكمّل — والسبب بيتسجل في سجل الأخطاء عشان يبان.
     */
    fun write(
        kind: String,
        who: IdentityState.Ready?,
        targetId: String = "",
        targetName: String = "",
        screen: String = "",
        /**
         * سطر تفصيلي في السجل — المبلغ في مسح الدفعة مثلاً. **بيتقرا على جهاز
         * المدير بس** ([AuditFeed] بيبدأ للمدير)، فالمساعد مايشوفهوش ولا في إشعار
         * ولا في سجل، زي باقي قواعد الفلوس.
         */
        note: String = ""
    ): String? {
        if (who == null) return null
        if (BuildConfig.READ_ONLY) return null
        if (!Cloud.isReady()) return null
        val n = nextSeq()
        val id = who.uid + "_" + session + "_" + n
        val doc = fields(
            kind = kind,
            uid = who.uid,
            by = who.name.ifBlank { who.email },
            session = session,
            seq = n,
            at = System.currentTimeMillis(),
            targetId = targetId,
            targetName = targetName,
            screen = screen,
            note = note
        )
        return put(id, doc, alertOnFailure = true, reason = "audit-" + kind)
    }

    /**
     * خطأ في التطبيق — نفس مستند السجل ونفس الحقول بالحرف، عشان سكريبت السحابة اللي
     * بيقرا المجموعة دي يبعته على تلجرام زي باقي التنبيهات.
     *
     * **زيادة، مش بديل:** السجل المحلي ([Diag]) والإشعار بيفضلوا زي ما هما، والكتابة
     * دي بتحصل بعدهم. فشلها مابيرجعش استثناء ومابيمنعش أي حاجة.
     *
     * اللي بيتكتب: كود البوابة (`SYNC`, `AUDIT`, `LOCK`...) في `targetId`، واسمها
     * بالعربي في `targetName`. **مفيش سبب ومفيش تفاصيل** — نص الخطأ ممكن يكون فيه اسم
     * مريض أو رقم، والمسموح في الإشعار اسم البوابة وبس (SPEC 12.3).
     *
     * [by] فاضي مسموح: الاسم من الهوية المحفوظة على الجهاز، ولو مش موجودة بنكتب الحدث
     * من غير اسم بدل ما نبلعه. غياب الاسم مش سبب لضياع الخطأ.
     */
    fun writeError(uid: String, by: String, guard: String, label: String): String? {
        if (uid.isBlank()) return null
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return null
        if (!Cloud.isReady()) return null
        val n = nextSeq()
        val id = uid + "_" + session + "_" + n
        return put(
            id,
            errorFields(
                uid = uid,
                by = by,
                session = session,
                seq = n,
                at = System.currentTimeMillis(),
                guard = guard,
                label = label
            ),
            // **مابينبّهش لو فشل:** الخطأ نفسه هو اللي بيكتب الحدث ده، والتنبيه على فشل
            // الكتابة كان بيرجع لنفس الدالة من [Diag.record] تاني — لفّة مالهاش آخر.
            alertOnFailure = false,
            reason = "audit-error"
        )
    }

    /**
     * الحقول المشتركة لكل حدث في السجل — **مصدر واحد للشكل**.
     *
     * كل حدث (انتقال، مسح، خطأ) بياخد نفس المستند بالحرف: نفس الأسماء ونفس الأنواع.
     * القارئ في السحابة بيتعامل مع مجموعة واحدة، فحدث ناقص حقل أو زايد حقل كان هيبان
     * عنده بشكل مختلف.
     */
    internal fun fields(
        kind: String,
        uid: String,
        by: String,
        session: String,
        seq: Int,
        at: Long,
        targetId: String = "",
        targetName: String = "",
        screen: String = "",
        note: String = ""
    ): Map<String, Any> = mapOf(
        "kind" to kind,
        "at" to at,
        "byUid" to uid,
        "by" to by,
        "session" to session,
        "seq" to seq,
        "screen" to screen,
        "targetId" to targetId,
        "targetName" to targetName,
        "note" to note
    )

    /** حدث الخطأ: نفس [fields] بالحرف، والفروق في القيم بس. */
    internal fun errorFields(
        uid: String,
        by: String,
        session: String,
        seq: Int,
        at: Long,
        guard: String,
        label: String
    ): Map<String, Any> = fields(
        kind = KIND_ERROR,
        uid = uid,
        by = by,
        session = session,
        seq = seq,
        at = at,
        // كود البوابة واسمها العربي في نفس مكان اللي اتمسح في حدث المسح. الانتقال
        // مابيتكتبش، ومفيش سطر تفصيلي.
        targetId = guard,
        targetName = label
    )

    /**
     * الكتابة نفسها — واحدة للاتنين، فالفرق بينهم في الحقول بس.
     *
     * **والنبضة بعد ما الكتابة تنجح** ([InstantPoll]): سكريبت تلجرام بيعدّي على
     * `clinics/main2` كل دقيقة، فحدث المساعد كان بيوصل متأخر دقيقة كاملة (السجل
     * بيقول ٢٣:٥٨ والرسالة ٠٠:٠٢:٣١). الصفحة بتنادي السكريبت بعد كل كتابة، والتطبيق
     * كان بيكتب وماينداش. النداء هنا على `addOnSuccessListener` — يعني بعد ما المستند
     * يوصل السحابة فعلاً، ومش قبل كده: نداء على كتابة فشلت كان هيخلّي السكريبت يعدّي
     * على حاجة لسه مش موجودة، ويستنى المؤقت بعدها.
     *
     * والنداء مابيستناش ومابيرميش: `ping` بتعمل `launch` وبس، وكل استثناء بيتلقط
     * جوّاها. الكتابة مش عارفة إن النداء موجود.
     */
    private fun put(
        id: String,
        doc: Map<String, Any>,
        alertOnFailure: Boolean,
        reason: String
    ): String? {
        return try {
            Cloud.db().document(Cloud.CLINIC_PATH).collection(Audit.COLLECTION).document(id)
                .set(doc, SetOptions.merge())
                .addOnSuccessListener { InstantPoll.ping(reason) }
                .addOnFailureListener { e -> noteFailure(e, alertOnFailure) }
            id
        } catch (e: Exception) {
            noteFailure(e, alertOnFailure)
            null
        }
    }

    private fun noteFailure(e: Exception, alert: Boolean) {
        Diag.record(
            "AUDIT",
            "سجل التنبيهات مااتكتبش",
            e.message ?: e.javaClass.simpleName,
            alert = alert
        )
    }
}

/**
 * قارئ السجل — على جهاز المدير بس: مستند في `audit` ← إشعار.
 *
 * ليه مستمع مش قراية دورية: التنبيه لازم يوصل في حدود ثانية زي الحجوزات، ومفيش
 * سيرفر يبعته (الخطة المجانية، ومفيش Cloud Functions). المستمع بيقرا **الجديد بس**
 * (آخر ساعة، `limit(50)`) — مش سحب كامل، ومفيش قراية وهو مقطوع.
 *
 * والتكرار: [EventLog] بيمسك معرّف كل مستند اتقال، فإعادة اللقطة (فتح التطبيق،
 * رجوع الشبكة) مابتكرّرش إشعار.
 */
object AuditFeed {

    /**
     * نافذة القراءة: آخر ٢٤ ساعة.
     *
     * كانت ساعة، والسجل المتأخر أكتر من كده كان بيتكتب ومابيتحولش لإشعار — والتليفون
     * بيفضل مركون فترات طويلة، فمسح ملف الساعة ٥ العصر ماكانش بيوصل لما الدكتور يفتح
     * التطبيق بكره الصبح.
     *
     * التكلفة: الاستعلام `limit(50)`، فأقصى قراية ٥٠ مستند في كل مرة يتفتح فيها
     * التطبيق (أو يرجع النت) — مش في كل فتحة شاشة. النافذة الأوسع مابتزوّدش الحد
     * الأقصى، بس بتخلي الوصول ليه أكتر. ٥٠ × عشر فتحات = ٥٠٠ قراية في اليوم مقابل
     * سقف ٥٠ ألف.
     *
     * والانتقالات القديمة مابتنبّهش برضه ([FRESH_SCREEN_MS]) — اللي بيستفيد من النافذة
     * الأوسع هو **المسح**، مش حركة المساعدين.
     */
    private const val WINDOW_MS = 24L * 60L * 60L * 1000L

    /**
     * الانتقالات الأقدم من كده مابتنبّهش لما التطبيق يتفتح.
     *
     * «هو فين دلوقتي» غير «كان فين من ساعة»: فتحة التطبيق بعد ساعتين مش معناها عشرين
     * إشعار عن مساعد بيتنقل. المسح لأ — ده بيوصل مهما اتأخر.
     */
    private const val FRESH_SCREEN_MS = 10L * 60L * 1000L

    private var reg: ListenerRegistration? = null

    @Volatile
    private var running = false

    /**
     * `ownerUid` بتاع مستند العيادة — **صاحب العيادة مابيتقالوش على نفسه**، من أي جهاز
     * ومن أي واجهة (التطبيق أو الصفحة).
     *
     * الحاجة اللي كشفته (٣٠/١٢ ٠٢:٣٢): الدكتور عمل أكشن بنفسه ووصلته إشعارات فيها
     * «المساعد في التطبيق» والسطر «انا · التقارير». الحدث مكتوب من **الصفحة** (التطبيق
     * ما بيكتبش «انا» في أي مكان — `Audit.write` بيكتب `who.name`، ولو فاضي الإيميل)،
     * و`byUid` اللي كتبته مش uid جهازه، فشرط «اللي عمله صاحب الجهاز مابيتقالوش» اللي
     * تحت مامسكش الحدث. الشرط هنا بيسأل سؤال تاني: **مين صاحب العيادة**، مش مين صاحب
     * الجهاز ده.
     */
    @Volatile
    private var ownerUid = ""

    fun start(ctx: Context, uid: String) {
        if (running) return
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        if (!Cloud.isReady() || uid.isBlank()) return
        // المدير بس: ده شغل جهاز الدكتور، والمساعد مالوش دعوة بيه.
        if (!NotifyGate.isManager(ctx)) return
        running = true
        val app = ctx.applicationContext ?: ctx
        // صاحب العيادة: قراية واحدة عند البدء، مش مع كل حدث.
        runCatching {
            Cloud.db().document(Cloud.CLINIC_PATH).get()
                .addOnSuccessListener { d -> ownerUid = d.getString("ownerUid").orEmpty() }
        }
        val since = System.currentTimeMillis() - WINDOW_MS
        var first = true
        reg = Cloud.db().document(Cloud.CLINIC_PATH).collection(Audit.COLLECTION)
            .whereGreaterThan("at", since)
            .orderBy("at", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                // أول لقطة = اللي حصل والتطبيق مقفول. الانتقالات فيها بتتحاسب
                // بالعمر ([FRESH_SCREEN_MS])، والمسح بيتقال مهما كان قديم.
                val baseline = first
                first = false
                for (change in snap.documentChanges) {
                    if (change.type == DocumentChange.Type.REMOVED) continue
                    post(app, uid, change.document, baseline)
                }
            }
    }

    fun stop() {
        reg?.remove()
        reg = null
        running = false
    }

    /**
     * اسم اللي عمل الحدث زي ما يتحط في الإشعار.
     *
     * «انا» و«أنا» و"I"/"me" مش أسماء — دي لافتة «أنا» اللي الصفحة بتحطها للمستخدم
     * الحالي. الإشعار اللي بيقول «انا · التقارير» مالوش معنى على تليفون الدكتور
     * (الصورة ٣٠/١٢ ٠٢:٣٢)، فبدل ما نبعتها بنقول «صاحب العيادة». والاسم الفاضي =
     * «مساعد» زي الأول.
     */
    internal fun who(by: String): String {
        // **الاسم زي ما هو في حساب المستخدم** (الدكتور ٣٠/١٢ ٠٥:٤٧: «الاشعار بيجي…
        // المفروض ده المساعد اللي اسمه انا… دلوقتي بتيجي صاحب العيادة. فظبط دي»).
        // التحويل لـ«صاحب العيادة» اللي كان هنا هو اللي رجّع العيب: الإشعار بقى بيقول
        // الدور بدل الاسم. مفيش أي تحويل تاني — الفاضي بس هو اللي بيبقى «مساعد».
        val t = by.trim()
        return if (t.isBlank()) "مساعد" else t
    }

    private fun post(ctx: Context, uid: String, doc: DocumentSnapshot, baseline: Boolean) {
        val byUid = doc.getString("byUid").orEmpty()
        // اللي عمله صاحب الجهاز ده مابيتقالوش على نفسه.
        if (byUid.isBlank() || byUid == uid) return
        // **وصاحب العيادة كمان**، من أي جهاز ومن أي واجهة: فعله هو مش محتاج إشعار
        // يعدّي على تليفونه. الحدث اللي جاي من الصفحة `byUid` بتاعه مش uid التليفون،
        // فالشرط اللي فوق بيسيبه يعدّي.
        if (ownerUid.isNotBlank() && byUid == ownerUid) return
        val at = doc.getLong("at") ?: return
        val key = EventLog.key(Audit.COLLECTION, doc.id, at.toString())
        if (EventLog.wasSeen(ctx, key)) return
        // العلامة قبل الإشعار: نفس قاعدة [EventFeed]، والحدث اللي بيتقال مابيتقالش مرتين.
        EventLog.markSeen(ctx, key)
        val kind = doc.getString("kind").orEmpty()
        val by = who(doc.getString("by").orEmpty())
        when (kind) {
            Audit.KIND_SCREEN -> {
                val screen = doc.getString("screen").orEmpty()
                if (screen.isBlank()) return
                if (baseline && System.currentTimeMillis() - at > FRESH_SCREEN_MS) return
                // اسم المساعد واسم الشاشة — مش اسم مريض ومش مبلغ (SPEC 12.3).
                NotificationCenter.reminder(
                    ctx, key,
                    "المساعد في التطبيق",
                    by + " · " + screen,
                    "notifications",
                    listOf(("انتقل: " + by) to screen)
                )
            }
            Audit.KIND_DELETE, Audit.KIND_BOOKING_DELETE, Audit.KIND_PAYMENT_DELETE -> {
                // النص كله في [AuditText] عشان يتفحص من غير جهاز: العنوان فيه إيه
                // اللي اتمسح واسمه، والسطر فيه مين مسحه. المبلغ (مسح دفعة) بيفضل في
                // سطر السجل المحلي — رقم فلوس مش لازم يعدّي في نص إشعار.
                val name = doc.getString("targetName").orEmpty()
                val note = doc.getString("note").orEmpty()
                val detail = AuditText.detail(kind, name, by, note)
                NotificationCenter.reminder(
                    ctx, key,
                    AuditText.title(kind, name),
                    AuditText.body(by),
                    "notifications",
                    listOf(detail)
                )
            }
        }
    }
}

/**
 * نص إشعار المسح — دالة واحدة بره أي كود أندرويد، عشان يتفحص باختبار وحدة.
 *
 * **«مسح ملف — منى» / «مسحه سارة»** (طلبه 28/12 23:34: الإشعار يقول إيه اللي حصل
 * ومين عمله). كان «ملف مريض اتمسح» والاسم في السجل بس. والمبلغ في مسح الدفعة بيفضل
 * في سطر السجل المحلي — رقم فلوس مش لازم يعدّي في نص إشعار.
 */
object AuditText {

    fun title(kind: String, name: String): String {
        val what = when (kind) {
            Audit.KIND_DELETE -> "مسح ملف"
            Audit.KIND_BOOKING_DELETE -> "مسح حجز"
            Audit.KIND_PAYMENT_DELETE -> "مسح دفعة"
            else -> "مسح"
        }
        return what + " — " + name.ifBlank { "من غير اسم" }
    }

    /** جسم الإشعار اللي بيبان على الشاشة: مين مسح. مفيش اسم = السطر بيتشال. */
    fun body(by: String): String = if (by.isBlank()) "" else "مسحه " + by

    /** سطر السجل المحلي: إيه اللي اتمسح، ومين، والمبلغ لو كان دفعة. */
    fun detail(kind: String, targetName: String, by: String, note: String): Pair<String, String> {
        val what = when (kind) {
            Audit.KIND_DELETE -> "ملف مريض اتمسح"
            Audit.KIND_BOOKING_DELETE -> "حجز اتمسح"
            Audit.KIND_PAYMENT_DELETE -> "دفعة اتمسحت"
            else -> "حدث"
        }
        val name = targetName.ifBlank { "من غير اسم" }
        val tail = when {
            by.isBlank() -> note
            note.isBlank() -> "مسحه: " + by
            else -> note + " · مسحه: " + by
        }
        return (what + ": " + name) to tail
    }
}

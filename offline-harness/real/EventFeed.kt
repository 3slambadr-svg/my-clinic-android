package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * المسار السريع: مستمع لحظي على السحابة، طول ما فيه حاجة مخلّية العملية عايشة.
 *
 * ليه ده مش FCM: مشروع العيادة على الخطة المجانية، وإرسال FCM محتاج Cloud Functions
 * على Blaze = بطاقة وفلوس، وهو رافض ده. المستمع بيقرا نفس قاعدة البيانات اللي
 * الصفحة بتكتب فيها، فالتنبيه بيوصل في حدود ثانية من غير أي سيرفر ومن غير أي حساب دفع.
 *
 * **الحقل اللي بنسأل عليه: `createdAt`، مش `updatedAt`.** ده مش تفضيل، ده الفرق بين
 * تنبيه وتنبيه مابيوصلش أبدًا:
 *  - الصفحة (`clinic-app/app.js`) بتكتب في كل حجز ودفعة `createdAt` وبس — مفيش
 *    `updatedAt` خالص (`addRec` في app.js، و`Cloud.write` في firebase-sync.js
 *    بيكتب السجل زي ما هو).
 *  - Firestore مابيرجّعش في استعلام مدى أي مستند مالوش الحقل اللي بتسأل عليه.
 *  - يعني كل حجز ودفعة اتسجلوا على الصفحة كانوا مستحيل يوصلوا، والخدمة الدايمة شغالة
 *    والتنبيهات صامتة — اللي الدكتور شافه بالحرف.
 *
 * والتعديل (`updatedAt`) ليه مستمع تاني، بغذّي الشاشة وبس ومابينبّهش: التعديل مش حدث
 * جديد (SPEC 12.1)، بس الشاشة لازم تشوفه.
 *
 * واللي بيمنع التكرار: أول لقطة من المستمع **مابتقولش حاجة** — بتتاخد كأساس.
 * والحدث بيتسجل في [EventLog]، فلو المزامنة شافته بعدين مش هتنبّه عليه تاني.
 *
 * التكلفة: أول لقطة ≤ 50 مستند لكل مجموعة، وبعدها قراية واحدة لكل حدث. فتح التطبيق عشر
 * مرات في اليوم ≈ 1000 قراية، والسقف المجاني 50,000 في اليوم.
 */
object EventFeed {

    /**
     * الحقل اللي بنسأل عليه «إيه الجديد» — اللي الصفحة والتطبيق بيكتبوه الاتنين.
     * مصدر واحد للحقيقة: [SyncWorker] بيسأل على نفس الحقل، ولو اتغيّر هنا لازم يتغيّر هناك.
     */
    const val EVENT_FIELD = "createdAt"

    /**
     * حقل التعديل. المستمع اللي على البُعد ده بيغذّي الشاشة بس من غير تنبيه، لكن
     * [SyncWorker] بيسأل على **نفس الحقل** للمرضى في الخلفية (تعديل المساعد لازم يوصل
     * والمدير مش فاتح التطبيق) — فالحقل هنا واحد للاتنين.
     */
    internal const val CHANGE_FIELD = "updatedAt"

    /**
     * هامش أمان على العلامة. الطوابع الزمنية بتيجي من ساعتين مختلفتين (التليفون والصفحة)
     * وبأطوال كسر مختلفة، فمقارنة نصية بينها ممكن تقلب على حدود الثانية. الهامش بيمنع
     * حدث إنه يعدي، و[EventLog] بيمنع الهامش إنه يطلع تنبيه مكرر.
     */
    private const val LOOKBACK_SECONDS = 120L

    /**
     * كل تغيير بيوصل من المستمع — للشاشة، مش للإشعار.
     *
     * المستمع ده كان بيسجل إشعار للحجز الجديد وخلاص، والمرآة (اللي الشاشات بتقرا
     * منها) مبتتغيّرش غير بقراية كاملة. فدفعة اتسجلت على الصفحة تفضل مش موجودة
     * على التليفون، والدكتور يقرا رصيد قديم. النداء ده بيروح لـ[AppState.onLiveChange]
     * اللي بيحط المستند في المرآة — مستند واحد لكل تغيير، وهو نفسه اللي المستمع
     * قراه خلاص، فمفيش قراية زيادة.
     */
    var onChange: ((String, DocumentChange) -> Unit)? = null

    /**
     * اللي بيتابع لحظياً — **اللي بيحرّك فلوس بس**.
     *
     * `bookings` و`payments` كانوا الاتنين، والرصيد اللي على التليفون بيتغيّر كمان من
     * `visits` (الكشف بيتسجّل كزيارة، وهي اللي بتزوّد المستحق) ومن `discounts` (بتقلّله).
     * يعني مساعد سجّل كشف على الصفحة كان الدكتور يقرا رصيد قديم على التليفون، وهو قاعد
     * على الشاشة — نفس الغلطة اللي المستمع اتعمل عشانها، بس من باب تاني.
     *
     * المرضى والمتابعات **بره القايمة عن قصد**: مش بيحرّكوا رصيد، وبيتعدلوا قليل،
     * وكل مجموعة متابَعة بتكلّف لقطة أولى + قراية لكل تغيير على حساب الدكتور.
     *
     * التكلفة محسوبة: `attach` بيستعلم بنطاق `since` (آخر مزامنة ناقص ١٢٠ ثانية،
     * والمزامنة كل ١٥ دقيقة) وبسقف `limit(50)` — مش لقطة كاملة. الزيادة دي أسوأ حالة
     * ١٠٠ قراية لكل فتحة تطبيق (٥٠ + ٥٠)، والواقعي ٥-١٠، وفي اليوم أقل من ١٥٠ عادةً
     * مقابل سقف ٥٠ ألف.
     */
    private val WATCHED = listOf("bookings", "payments", "visits", "discounts")

    /**
     * اللي بنتابع **تعديلاته** كحدث: ملف المريض.
     *
     * ده كان بره القايمة عن قصد (التكلفة)، والدكتور طلبه صريح ٢٨/١٢: «لو المساعد عدّل
     * ملف مريض أعرف». الاستعلام بنفس شكل الباقي (من آخر مزامنة، `limit(50)`)، والمرضى
     * بيتعدلوا قليل، فالتكلفة قراية لكل تعديل — مش سحب كامل.
     *
     * والتعديل مابيتسجّلش بمفتاح `createdAt` زي الحجز: المريض الواحد بيتعدّل عشر مرات،
     * والمفتاح لازم يتغيّر مع كل تعديل، فهو `updatedAt`.
     */
    private const val EDITED = "patients"


    private val registrations = mutableListOf<ListenerRegistration>()

    @Volatile
    private var running = false

    /**
     * آخر حساب ربطنا عليه — إعادة الربط بعد أي خطأ بتحتاجه من غير ما نستنى `onResume`.
     */
    @Volatile
    private var lastUid: String = ""

    /**
     * **المستمع واقع دلوقتي** (خطأ من فايرستور، أو صلاحية اتسحبت، أو نت وقع).
     *
     * ليه ده موجود: كان الخطأ بيرجع من الكولباك بـ`return` و`running` بيفضل `true`،
     * فـ[isLive] بتقول «شغال» و[SyncWorker] بيتخطى جولته كلها — المستمع ميت، وشبكة
     * الأمان مقفولة، والدكتور شايف «آخر مزامنة» قديمة ومش فاهم ليه. دلوقتي الواقع
     * هو اللي بيتقال: واقع = `isLive()` false = الجولة ترجع تشتغل.
     */
    @Volatile
    private var degraded = false

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var retryJob: Job? = null

    /**
     * آخر حساب اتأكدت عضويته في العملية دي. الفحص بيتكرر مرة لكل تشغيل، مش مع كل
     * رجوع للمقدمة — `start` بتتنادى من `onResume`، وقراية مستند عضوية كل مرة
     * بتبقى قراءات على الفاضي. ولما التطبيق يتقفل ويتفتح، الهوية بتتقرا من جديد
     * فالفحص بيرجع معاها.
     */
    @Volatile
    private var verifiedUid: String? = null

    /**
     * المستمع بيبدأ لعضوية مفعّلة، مش لجلسة.
     *
     * كان بيبدأ من `DeviceRegistry` لأي حساب داخل، فجهاز مساعد اتوقف كان بيفضل
     * يفتح مستمعين على الحجوزات والدفعات، ويقرا اسم المريض من `EventPoster`،
     * ويبعت إشعارات — من غير أي قراية للعضوية. الفحص بقى هنا عند الباب نفسه،
     * فمش مهم مين بينادي.
     */
    fun start(ctx: Context, uid: String) {
        if (running) return
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        if (!Cloud.isReady() || uid.isBlank()) return
        val app = ctx.applicationContext ?: ctx
        lastUid = uid
        CoroutineScope(Dispatchers.IO).launch {
            if (verifiedUid != uid) {
                if (!gateWithRetry(app, uid)) return@launch
                verifiedUid = uid
            }
            if (running) return@launch
            running = true
            // المدفوعات والخصومات مابيتعلّقوش لحساب مش من حقه يقراهم. المستمع بيسحب
            // المستندات نفسها — مش بيعرض رقم — فإخفاء الرقم في الشاشة ماكانش بيمنع
            // إن الدفعات تبقى على تليفون المساعد. `visits` كمان: فيها السعر جوه المستند.
            val canMoney = MembershipGate.canSeeMoney(uid)
            for (name in WATCHED) {
                if (!canMoney && (name == "visits" || name == "payments" || name == "discounts")) continue
                // **ومستند الحجز نفسه مابيتسحبش على تليفونه.** فيه `price` و`items[].price`،
                // والمستمع بيسحب المستند كامل. الحساب اللي من غير «الحسابات» بيسمع على
                // `bookingBrief` — نفس الحجز بلا فلوس — والاسم والميعاد اللي الإشعار
                // محتاجهم موجودين فيه.
                val read = if (!canMoney && name == "bookings") "bookingBrief" else name
                attach(app, uid, read, EVENT_FIELD, notify = true)
                attach(app, uid, read, CHANGE_FIELD, notify = false)
            }
            // تعديلات ملفات المرضى + سجل الأحداث (مسح ملف، انتقال بين الشاشات):
            // للمدير بس. جهاز المساعد مالوش لازمة يقرا حاجة عشان يبلّغ عنها المدير —
            // الإشعار بيطلع على جهاز المدير نفسه.
            if (NotifyGate.isManager(app)) {
                attach(app, uid, EDITED, CHANGE_FIELD, notify = true, edits = true)
                AuditFeed.start(app, uid)
            }
        }
    }

    /**
     * من الخدمة الدايمة.
     *
     * الخدمة بتخلّي العملية عايشة، والنظام لما يقتلها بيرجّعها لوحدها (START_STICKY)
     * من غير أي `Activity`: مفيش `onResume` هيتنادى، فالمستمع كان بيفضل مقطوع
     * والشريط بيقول «العيادة شغالة». النداء ده هو اللي بيرجّعه.
     */
    fun startFromService(ctx: Context) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        // الخدمة بتبدأ العملية من غير Activity، فمفيش حاجة بتنادي `Cloud.init`
        // على المسار ده: `ready` بيفضل false، و`AuthGate` بترجع «مش متظبط»,
        // والدالة دي بترجع قبل ما تربط أي مستمع — والشريط يقول «العيادة شغالة».
        // لو التهيئة فشلت، `Cloud.init` بترجع قبل ما تلمس أي حاجة (أول سطر فيها
        // `if (!configured) return false`) — فمفيش half-state، والرجوع هنا بيمنع
        // ربط مستمع على سحابة مش متظبطة.
        if (!Cloud.init(ctx)) return
        val uid = when (val a = AuthGate.current()) {
            is CloudAuth.SignedIn -> a.uid
            else -> return
        }
        start(ctx, uid)
    }

    /** المستمعين شغالين دلوقتي؟ (بيسأل `SyncWorker`: الجولة مالهاش لازمة وهم شغالين.) */
    fun isLive(): Boolean = running && !degraded

    /**
     * العضوية اتأكدت؟ بمهلة قصيرة ومحاولتين كمان قبل ما نسيب المستمع ما يتربطش.
     *
     * قبل كده كانت محاولة واحدة: نت وقع في اللحظة دي = مفيش مستمع لحد `onResume`
     * اللي بعده، واللي ممكن يكون بعد ساعات. والحساب الموقوف بيرجع `false` برضه،
     * فالمحاولتين الزيادة مش بيكلفوا غير قراءة واحدة كل مرة.
     */
    private suspend fun gateWithRetry(ctx: Context, uid: String): Boolean {
        for (waitMs in GATE_RETRY_MS) {
            if (waitMs > 0L) delay(waitMs)
            if (MembershipGate.active(uid)) return true
            if (running) return false
        }
        NotifyHealth.listenerError(ctx, "العضوية ما اتأكدتش — المستمع مش مربوط")
        return false
    }

    /**
     * خطأ من المستمع: بنسجّل، وبنحاول نربط تاني بعد شوية بدل ما نفضل «شغالين» وإحنا واقعين.
     *
     * إعادة الربط واحدة في المرة (`retryJob`) عشان خمس مستمعين واقعين مايعملوش خمس
     * محاولات متزامنة، والمحاولة نفسها بتنادي `stop()` الأول فنمسح أي مستمع فاضل.
     */
    private fun markDegraded(ctx: Context, what: String) {
        degraded = true
        NotifyHealth.listenerError(ctx, what)
        if (retryJob?.isActive == true) return
        retryJob = scope.launch {
            delay(RETRY_MS)
            val uid = lastUid
            if (uid.isBlank()) return@launch
            stop()
            start(ctx, uid)
        }
    }

    fun stop() {
        for (r in registrations) r.remove()
        registrations.clear()
        AuditFeed.stop()
        running = false
    }

    /**
     * مهلة تأكيد العضوية: صفر (محاولة فورًا)، وبعدها ٨ ثواني، وبعدها ٢٥.
     * أطول من كده يعني المستمع قاعد ساكت والتطبيق شغال — أسوأ من محاولة زيادة.
     */
    private val GATE_RETRY_MS = longArrayOf(0L, 8_000L, 25_000L)

    /** إعادة الربط بعد خطأ. ٣٠ ثانية: أقل من دورة المزامنة (١٥ دقيقة) بكثير. */
    private const val RETRY_MS = 30_000L

    /** نقطة البداية: علامة المزامنة، ومعاها هامش الأمان. */
    internal fun sinceFrom(mark: String?): String {
        if (mark.isNullOrBlank()) return Instant.now().toString()
        val at = try {
            Instant.parse(mark)
        } catch (e: Exception) {
            return Instant.now().toString()
        }
        return at.minusSeconds(LOOKBACK_SECONDS).toString()
    }

    /**
     * [edits] = الحدث هو **التعديل** نفسه، مش السجل الجديد: أي تغيير على المستند بيتحوّل
     * لتنبيه (إلا اللي عمله صاحب الجهاز ده)، والمفتاح بيشيل وقت التعديل.
     */
    private fun attach(
        ctx: Context,
        uid: String,
        collection: String,
        field: String,
        notify: Boolean,
        edits: Boolean = false
    ) {
        // نفس علامة المزامنة: المستمع بيمشي من نفس النقطة، فمفيش حدث بيعدي مرتين.
        val since = sinceFrom(SyncWorker.lastSync(ctx, uid, collection))
        var first = true
        val reg = Cloud.db().document(Cloud.CLINIC_PATH).collection(collection)
            .whereGreaterThan(field, since)
            .orderBy(field, Query.Direction.ASCENDING)
            .limit(50)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) {
                    // **الخطأ مابيسكتش** (١/١): قبل كده كان `return` وخلاص — `running`
                    // يفضل true، و`isLive()` تكدب، و`SyncWorker` يتخطى جولته.
                    if (error != null) {
                        markDegraded(ctx, collection + ": " + (error.javaClass.simpleName))
                    }
                    return@addSnapshotListener
                }
                // قراية وصلت: المسار سليم تاني، والجولة مالهاش لازمة وهو شغال.
                degraded = false
                // أول لقطة = اللي موجود خلاص. مفيش إشعار عليها، وإلا كل فتحة تطبيق
                // كانت هتفجّر كل حجوزات النهاردة.
                //
                // لكن الشاشة بتتغذّى من الأول لقطة كمان: لما يرجع التطبيق من الخلفية،
                // اللقطة دي هي اللي فيها اللي اتغيّر وهو بره — وهي بالظبط اللي كان
                // بيضيع قبل كده.
                val baseline = first
                if (first) {
                    first = false
                    // الحقيقة اللي الشاشة بتعرضها: قراءة وصلت فعلاً، مش إذن مفتوح.
                    NotifyHealth.check(ctx, if (notify) "المستمع" else "المستمع · تعديلات")
                }
                for (change in snap.documentChanges) {
                    onChange?.invoke(collection, change)
                    if (!notify) continue
                    if (edits) {
                        // المستند اللي اتمسح مابيتحسبش هنا: المسح ليه سجله هو
                        // ([Audit])، لأن المستند الممسوح مابيتشافش من نفسه.
                        if (change.type == DocumentChange.Type.REMOVED) continue
                        val doc = change.document
                        // اللي عدّل بنفسه مابيتنبّهش على نفسه، واللي مالوش `updatedBy`
                        // (الصفحة مابتكتبهوش) مابنخمّنش مين عمله — فمفيش إشعار.
                        // تخمين هنا معناه إشعار للدكتور عن تعديله هو من الصفحة.
                        val by = doc.getString("updatedBy").orEmpty()
                        if (by.isBlank() || by == uid) continue
                        val key = EventLog.key(collection, doc.id, doc.getString("updatedAt").orEmpty())
                        if (EventLog.wasSeen(ctx, key)) continue
                        EventLog.markSeen(ctx, key)
                        CoroutineScope(Dispatchers.IO).launch { EventPoster.post(ctx, collection, doc) }
                        continue
                    }
                    // أول لقطة = اللي موجود خلاص. مفيش إشعار عليها، وإلا كل فتحة تطبيق
                    // كانت هتفجّر كل حجوزات النهاردة.
                    if (baseline) continue
                    // حجز جديد بس. تعديل مبلغ بعد كده مش حدث جديد (SPEC 12.1).
                    if (change.type != DocumentChange.Type.ADDED) continue
                    val doc = change.document
                    val key = EventLog.key(collection, doc)
                    if (EventLog.wasSeen(ctx, key)) continue
                    EventLog.markSeen(ctx, key)
                    CoroutineScope(Dispatchers.IO).launch { EventPoster.post(ctx, collection, doc) }
                }
            }
        registrations.add(reg)
    }
}

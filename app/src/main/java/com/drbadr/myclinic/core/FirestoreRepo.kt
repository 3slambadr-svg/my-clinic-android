package com.drbadr.myclinic.core

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.WriteBatch
import org.json.JSONArray
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.ui.ClinicInfo
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * الكتابة في نسخة القراءة فقط (البناء `readonly`). الاستثناء ده هو الرسالة اللي الشاشة
 * بتوريها، فبيسمّي البناء بالاسم. الرفض هنا في المستودع مش في زرار: أي شاشة تحاول تكتب
 * بترمي، حتى لو الزرار سايب مفتوح.
 */
class ReadOnlyWriteRefused(action: String) : IllegalStateException(
    "نسخة قراءة فقط (readonly): «$action» ممنوعة — البناء ده بيقرا بيانات العيادة ومابيكتبش عليها"
)

/**
 * مستودع البيانات على Firestore — نفس مجموعات الصفحة، ونفس أسماء الحقول وأنواعها:
 * التواريخ نص ISO، والفلوس أرقام.
 *
 * القراءة بتتملا في مرآة محلية (mirror) عشان الشاشات تقرا بشكل متزامن من غير
 * ما تستنى الشبكة، والكتابة بتروح للسحابة وبتتحدّث في المرآة على طول.
 *
 * **المرآة مختومة بـ uid**: أي بيانات اتحمّلت لحساب ممنوع ترد على حساب تاني.
 */
class FirestoreRepo(
    private val uid: String,
    private val readOnly: Boolean = BuildConfig.READ_ONLY,
    // «عرض المرضى»: الليستة والبحث. من غيرها `patients()` بترجع فاضية، وشاشة
    // المرضى بتقول السبب. الاختيار (حجز/روشتة) بيفضل شغّال من `patientsForLookup`.
    override val canBrowsePatients: Boolean = false,
    /**
     * قاعدة البيانات اللي المستودع بيقرا ويكتب فيها. الافتراضي هو الافتراضي
     * (`Cloud.db()`) وده اللي التطبيق بيشتغل عليه.
     *
     * الاختبارات بتديها مثيل من تطبيق فايربيز **باسمه**
     * (`FirebaseApp.initializeApp(ctx, options, name)`): الافتراضي في نفس اللين ممكن
     * يكون اتفتح على المشروع الحقيقي من `MainActivity` أو من تست تاني قبله، وساعتها
     * `FirebaseFirestore.getInstance()` بترجع المشروع الحقيقي — والتست بيقيس حاجة
     * تانية خالص وهو فاكر إنه بيقيس الطابور.
     */
    private val injectedDb: FirebaseFirestore? = null,
    /**
     * صاحب الجلسة اللي بيكتب — للتنبيهات اللي بتخص المدير بس ([Audit]).
     *
     * المستودع بيعرف الـ`uid` وبس، ومستند السجل محتاج **اسم** اللي عمل الحاجة عشان
     * الدكتور يقرا «مين»، والاسم ده موجود في الهوية. مستودع بيتعمل في الشغل الخلفي
     * (نسخة/تذكير) بيتبني من غير هوية، ومالوش مسح ملفات مريض أصلاً.
     */
    private val actor: IdentityState.Ready? = null,
    /**
     * «فلوس للقراية» لما المستودع بيتبني **من غير هوية في الذاكرة** — الشغل الخلفي
     * (`ReminderWorker`، `BackupWorker`) اللي بيشتغل والتطبيق مقفول.
     *
     * **ليه ده موجود:** [readableCollections] كانت بتفهم `actor == null` على إنه
     * «شغل خلفي، والاتنين للمدير أصلًا» — وده كان غلط في حالة التذكيرات: العامل
     * بيشتغل على تليفون المساعد كمان (شرطه عضوية مفعّلة بس)، فكان بينزّل
     * `payments` و`expenses` و`discounts` و`visits` في كاش فايرستور على جهاز مساعد
     * مالوش «الحسابات». نفس الثغرة اللي اتقفلت في الشاشات، راجعة من باب الشغل الخلفي.
     *
     * `null` = السلوك القديم (مسموح)، عشان المستودعات اللي بتتبني في التستات
     * والهارنس ماتتغيّرش. أي نداء جديد من غير `actor` **لازم** يحددها.
     */
    private val canSeeMoney: Boolean? = null,
    /**
     * سياق التطبيق — عشان سجل التعارض يتكتب على القرص (`PaymentConflicts`) والتنبيه
     * يطلع من جهاز المدير. بيتحط من `AppState`؛ الاختبارات اللي بتبني المستودع لوحدها
     * بتسيبه فاضي، وساعتها التعارض بيتسجل في `lastConflict` بس.
     */
    private val appContext: android.content.Context? = null
) : ClinicRepo, ClinicInfo, RecordUpsert {

    private val db: FirebaseFirestore get() = injectedDb ?: Cloud.db()

    companion object {
        /** تصنيف مصروف دفعة الاستور — نفس تصنيف الصفحة `SUPPLY_EXPENSE_CAT`. */
        const val SUPPLY_EXPENSE_CAT = "خامات ومستلزمات"
    }
    // lazy عشان نسخة القراءة فقط تقدر تتبني من غير Firebase أصلاً (اختبار الوحدة بيثبت الرفض).
    private val clinic by lazy { db.document(Cloud.CLINIC_PATH) }

    /** نسخة القراءة فقط: كل كتابة بترمي قبل ما تلمس المرآة أو السحابة أو الطابور. */
    private fun refuseWrite(action: String) {
        if (readOnly) throw ReadOnlyWriteRefused(action)
    }

    /**
     * السيرفر ردّ رد نهائي: الصلاحيات رفضت، أو الطلب نفسه غلط.
     *
     * إعادة المحاولة مش هتغيّر الكلمة، فالسجل بيتعلّم FAILED وبيقول الحقيقة، والبند
     * مابيدخلش الطابور — دخوله كان معناه إعادة محاولة للأبد على تليفونه.
     */
    private fun refusedForGood(key: String, e: Exception): Boolean {
        if (!terminalRefusal(e)) return false
        writeStates[key] = WriteState.FAILED
        lastError = "$key مرفوضة من السيرفر (${refusalCode(e)}) — مش هتتبعت"
        return true
    }

    private var loaded = false
    var lastError: String? = null
        private set

    /**
     * عدد السجلات اللي تاريخها مش مفهوم في آخر تحميل. صفر = كل التواريخ اتقرت.
     *
     * قبل كده النص اللي مايتقراش كان بياخد تاريخ النهاردة بهدوء، فسجل قديم كان بيطلع
     * في نص الكشف كأنه النهاردة. دلوقتي بيتحفظ ١٩٧٠ (واضح إنه غلط) والعدد ده بيطلع في
     * شريط فوق الشاشات — السجل بيفضل باين، والغلط بيبان.
     */
    var unreadableDates: Int = 0
        private set

    /**
     * المجموعات اللي السحابة رفضتها (`permission-denied`) في آخر قراية.
     *
     * مش فشل: دي مجموعات مش من حق الحساب ده، والقراية الباقية سليمة. بتتسجل عشان
     * التشخيص يقول «إيه اللي مش ليك» بدل ما الشاشة تقول «القراية ناقصة» على الكل.
     */
    val deniedCollections = mutableSetOf<String>()

    private val patientList = mutableListOf<Patient>()

    /**
     * **فهرس المرضى** (١/١، عطل «المدفوعات» اللي قفل التطبيق عند الفتح):
     * `patient(id)` كانت `firstOrNull` — لفة على كل المرضى لكل نداء، وبتتنادى
     * لكل صف في المدفوعات والرئيسية والتقارير **جوه الرسمة**. مع بيانات سنين ده
     * O(الصفوف × المرضى) على الـmain thread = التطبيق بيقف قبل أول فريم.
     *
     * الفهرس بيتبني أول طلب وبس، وبيتلغى (null) عند أي تعديل على القايمة —
     * الإلغاء رخيص، وإعادة البناء مرة واحدة بعد كده.
     */
    private var patientIndex: Map<String, Patient>? = null

    /** بيتنادى بعد أي تعديل على `patientList` — الفهرس بيتبني تاني عند أول قراية. */
    private fun invalidatePatientIndex() { patientIndex = null }
    private val bookingList = mutableListOf<Booking>()
    private val visitList = mutableListOf<Visit>()
    private val paymentList = mutableListOf<Payment>()
    private val followUpList = mutableListOf<FollowUp>()
    private val serviceList = mutableListOf<Service>()
    private val expenseList = mutableListOf<Expense>()
    private val supplyList = mutableListOf<Supply>()
    private val storeList = mutableListOf<Store>()
    private val storePayList = mutableListOf<StorePay>()
    private val rxList = mutableListOf<Prescription>()
    /** قايمة الأدوية المحفوظة — مجموعة `drugs`، نفس اللي الصفحة بتقراها وتكتبها. */
    private val drugList = mutableListOf<Drug>()
    /** خصومات على مستوى الملف — الصفحة بتطرحها من الرصيد، والتطبيق ماكانش بيقراها. */
    private val discountList = mutableListOf<DiscountRec>()

    /** اللي اتكتب محلياً ولسه ما اتأكدش من السحابة. */
    val pendingWrites = mutableListOf<String>()

    /**
     * آخر مستند جاي من السحابة لكل سجل ليه شغل في الطابور — أساس الدمج: بند الطابور
     * بيتحط فوقه. مقصور على اللي في الطابور، مش كل المستندات.
     */
    private val cloudDocs = mutableMapOf<String, Map<String, DocumentSnapshot>>()

    /**
     * المستمعين المفتوحين على نوافذ القراءة. المرآة كانت بتتقري مرة واحدة عند الدخول،
     * فحجز اتشال على الصفحة كان يفضل في الطابور، والدفعة تتأخر لحد «زامن» — والاتنين
     * بيوصلوا دلوقتي مع كل تغيير.
     */
    private val liveRegistrations = mutableListOf<ListenerRegistration>()

    /**
     * التطبيق في الخلفية؟ (`SPEC 6`: التطبيق في الخلفية = صفر مستمعين، صفر قراءات.)
     *
     * المرآة بتفضل زي ما هي — اللي في الطابور عليها، والشاشات بتقرا منها وهي أوفلاين.
     * اللي بيتقفل هو الشبكة، مش البيانات.
     */
    private var livePaused = false

    /**
     * بيتنادى لما المرآة تتغير من برّه — الشاشة بتعيد الرسم بـ `bumpRevision`.
     * لما يتحط، والمرآة تكون محمّلة، المستمعين بيتفتحوا على طول.
     */
    var onLiveChange: (() -> Unit)? = null
        set(value) { field = value; attachLive() }

    /** التطبيق رجع للمقدمة: المستمعين بيتفتحوا تاني على نفس النوافذ. */
    fun resumeLive() {
        livePaused = false
        attachLive()
    }

    /**
     * التطبيق رايح للخلفية: المستمعين بيتقفلوا، والقراءات بتقف.
     *
     * أول ما يرجع، أول لقطة في كل نافذة هي اللي بتصلّح الشاشة: اللي اتضاف واللي
     * اتغيّر واللي اتمسح وهو بره (شوف [pruneWindow]) — من غير قراية كاملة.
     */
    fun pauseLive() {
        livePaused = true
        stopLive()
    }

    /**
     * يفتح نوافذ المستمع ويرجّع دالة إغلاق — للـ`callbackFlow` في [ClinicLive].
     *
     * الفرق عن [resumeLive]: ده مابيسيبش المستمعين مفتوحين بعد ما الشاشة تقفل.
     */
    fun openLive(onChange: () -> Unit): () -> Unit {
        if (readOnly) return {}
        onLiveChange = onChange
        livePaused = false
        attachLive()
        return {
            onLiveChange = null
            stopLive()
        }
    }

    /** المستمعين مفتوحين دلوقتي؟ الشاشة بتقرر: تعتمد عليهم ولا تعمل قراية كاملة. */
    fun liveAttached(): Boolean = liveRegistrations.isNotEmpty()

    /**
     * مستمع لحظي على **نوافذ** القراءة، مش على المجموعات كاملة.
     *
     * الفرق مش تجميل. مستمع على مجموعة كاملة بيدفع قراية لكل مستند في نتيجته عند
     * كل فتحة: ١١ مجموعة × سقف ٢٠٠٠ = لحد ٢٢٠٠٠ قراءة في الفتحة الواحدة، والسقف
     * المجاني ٥٠٠٠٠ في اليوم للتطبيق والصفحة مع بعض. النافذة بتحصر النتيجة في اللي
     * الشاشات بتشتغل عليه فعلاً (يوم/شهر)، فالثمن مابيكبرش مع تاريخ العيادة.
     */
    private fun attachLive() {
        if (readOnly) return
        if (onLiveChange == null) return
        if (livePaused) return
        if (liveRegistrations.isNotEmpty()) return
        // مفيش مرآة بعد: `loadAll` هتنادي تاني لما تخلص بنجاح.
        if (!loaded) return
        for (w in liveWindows()) {
            LiveCost.attach(w.name)
            val reg = liveQuery(w).addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                applyLiveWindow(w, snap)
                // السحابة ردّت فعلًا: «القراية من الكاش بس» مابقتش صحيحة، وسطر
                // «مش قادر أقرا» (`Money.couldNotRead`) لازم يقفل وهو شايف صفوف حقيقية.
                if (!snap.metadata.isFromCache) fromCacheOnly = false
                onLiveChange?.invoke()
            }
            liveRegistrations.add(reg)
        }
    }

    /** بداية نافذة المستمع: أول الشهر لو النافذة شهرية، وإلا «النهاردة − الأيام». */
    private fun windowStart(w: LiveWindow): LocalDate? =
        if (w.fromMonthStart) openStart(w.name) else w.days?.let { LocalDate.now().minusDays(it) }

    /** الاستعلام اللي بيتفتح للمجموعة: النافذة لو لها تاريخ، وكله لو المجموعة صغيرة. */
    private fun liveQuery(w: LiveWindow): Query {
        // **النافذة، مش الدلتا.** جربنا `whereGreaterThan(updatedAt, lastSync)` وكان
        // صح نظريًا وأخف بكتير (١١ قراية بدل ٣٠٩)، لكنه بيسقط مستند واحد مهم:
        // المستند اللي **مالوش** `updatedAt`. فايرستور مابيرجّعش في استعلام مدى أي
        // مستند ناقص الحقل — يعني دفعة اتسجلت من الصفحة أو من جهاز قديم قبل الختم
        // كانت مش هتوصل للشاشة أبدًا، والهيئة أثبتتها: `live.payment_reaches_the_open_screen`
        // رجع فاضي.
        //
        // والنافذة صح في الحالتين: بتغطي اللي اتعمل في المدى مهما كان حقوله. اللي
        // بيوفّر القراءات هو إن المستمع مابيتفتحش غير والشاشة موجودة ([ClinicLive])،
        // مش إن الاستعلام أضيق.
        val from = windowStart(w)?.toString()
        return if (w.field != null && from != null) {
            clinic.collection(w.name).whereGreaterThanOrEqualTo(w.field, from).limit(2000)
        } else {
            clinic.collection(w.name).limit(2000)
        }
    }

    /**
     * لقطة من مستمع نافذة: بتحط اللي في السحابة، وبتشيل اللي السحابة مابقاش فيها.
     *
     * **الشيل هو نص الشغل.** أول لقطة بعد الرجوع من الخلفية مابتجيبش «حذف» — بتحط
     * الحاضر بس. فحجز اتمسح على الصفحة والتطبيق في الخلفية كان يفضل على الشاشة،
     * والدكتور يدوس عليه ويكتبه تاني من غير مريض. عشان كده أي صف في المرآة جوه
     * النافذة ومش موجود في اللقطة بيتشال — والنافذة هي اللي بتحدد المدى، فتاريخ
     * العيادة بره النافذة مابيتلمسش.
     */
    private fun applyLiveWindow(w: LiveWindow, snap: com.google.firebase.firestore.QuerySnapshot) {
        val docs = snap.documents
        // لقطة من الكاش المحلي ممكن تكون ناقصة: الشيل بيتأجل لحد ما السحابة ترد،
        // وإلا صف حقيقي يختفي من الشاشة ثانية ويرجع — واللي بيشوفه الدكتور غلط.
        if (!snap.metadata.isFromCache) pruneWindow(w, docs.map { it.id }.toHashSet())
        val queued = Outbox.pendingIds(w.name)
        if (queued.isNotEmpty()) {
            // أساس الدمج للي في الطابور: أحدث مستند شافته السحابة، عشان بند الطابور
            // يتحط فوقه هو مش فوق مستند من تحميل فات.
            cloudDocs[w.name] = cloudDocs[w.name].orEmpty() +
                docs.filter { it.id in queued }.associateBy { it.id }
        }
        docs.forEach { d ->
            // حذف ناعم: المستند موجود بس معلّم `deleted` — الصف بيتشال من الشاشة.
            if (d.getBoolean("deleted") == true) {
                removeRows(w.name, setOf(d.id))
                loadedIds[w.name]?.remove(d.id)
                return@forEach
            }
            val key = "${w.name}/${d.id}"
            cloudPending[key] = d.metadata.hasPendingWrites()
            rowOf(w.name, d.id, DocFields(d), onUnreadableDate = { unreadableDates++ })
                ?.let { mergeRow(w.name, it) }
            loadedIds[w.name]?.add(d.id)
        }
        overlayPending(w.name)
    }

    /**
     * اللي جوه النافذة ومش في اللقطة بيتشال من المرآة.
     *
     * الشرط على **تاريخ الصف نفسه** مش على المجموعة: صف بره النافذة مابيتشالش أبداً،
     * لأن السحابة مااتسألتش عنه أصلاً. و`localDate` بتقرا ISO بس، فأي صف داخل
     * النافذة هنا ليه نفس شكل الحقل اللي الاستعلام سأل عليه — يعني الشيل مابيوقعش
     * على صف تاريخه بصيغة تانية (ده بيتقرا ١٩٧٠ ويفضل بره النافذة، ومابيتلمسش).
     */
    private fun pruneWindow(w: LiveWindow, ids: Set<String>) {
        val from = windowStart(w) ?: return
        val fromInstant = from.atStartOfDay(ZoneId.systemDefault()).toInstant()
        when (w.name) {
            "bookings", BOOKING_BRIEF -> bookingList.removeAll { it.id !in ids && it.date >= from }
            "followups" -> followUpList.removeAll { it.id !in ids && it.due >= from }
            "visits" -> visitList.removeAll { it.id !in ids && it.at >= fromInstant }
            // صف تاريخه مش مقروء (١٩٧٠) بره النافذة، فكان مايتشالش أبدًا: المستند
            // اتمسح من السحابة وفضل على التليفون. التاريخ المجهول بيتشال لو مش في اللقطة.
            "payments" -> paymentList.removeAll {
                it.id !in ids && (it.at >= fromInstant || it.at == unknownTime)
            }
            "discounts" -> discountList.removeAll {
                it.id !in ids && (localDate(it.date) ?: unknownDay) >= from
            }
            "prescriptions" -> rxList.removeAll { it.id !in ids && it.at >= fromInstant }
            "expenses" -> expenseList.removeAll { it.id !in ids && it.at >= fromInstant }
            "patients" -> { patientList.removeAll { it.id !in ids && it.createdAt >= fromInstant }; invalidatePatientIndex() }
        }
    }

    /** الخروج أو تبديل الحساب: المستمعين بيتقفلوا — حساب تاني مابيسمعش لحساب قبله. */
    private fun stopLive() {
        liveRegistrations.forEach { runCatching { it.remove() } }
        liveRegistrations.clear()
    }
    /**
     * اللي نزل فعلًا في آخر تحميل ناجح لكل مجموعة. ده الدليل الوحيد اللي بيسمح لسطر
     * يقول «اتحفظ»: المستند موجود في تحميل نجح، ومفيش عليه شغل في الطابور، والسحابة
     * ماقالتش إنه معلّق. من غير الدليل ده السطر بيقول «هيتبعت لما النت يرجع» — أدق
     * من ادعاء إن السحابة خدته.
     */
    private val loadedIds = mutableMapOf<String, MutableSet<String>>()

    /**
     * كام صف جه من الكاش في آخر تحميل، لكل مجموعة.
     *
     * **مش إحصائية للعرض** — ده الحارس اللي بيمنع قراية السيرفر للمجموعات اللي ليها
     * مستمع: صفر معناها «الجهاز ده لسه ماشافش تاريخ العيادة»، وساعتها القراية الكاملة
     * لازم تحصل. أكبر من صفر معناها إن المستمع يكفي (شوف [loadFromServer]).
     */
    private val cacheRowsByName = mutableMapOf<String, Int>()
    /** عدّ كل مجموعة من **السيرفر** في القراية الكاملة — بيتطبع في logcat وبيتقارن بالنسخة. */
    private val serverRowsByName = mutableMapOf<String, Int>()

    /** حالة كل سجل على حدة — الشاشة بتعرض حالة السطر بتاعها، مش حالة عامة. */
    private val writeStates = mutableMapOf<String, WriteState>()

    /**
     * اللي السحابة نفسها قالت عنه إنه لسه معلّق، لكل مستند شوفناه في تحميل.
     *
     * `true` = المستند جه من الكاش ومعاه كتابة محلية لسه ما وصلتش السحابة
     * (`SnapshotMetadata.hasPendingWrites`). الكتابة دي مش في طابور التطبيق: التطبيق
     * ما شافش استثناء، فما عملش `Outbox.enqueue` — فبعد موت العملية الذاكرة بتموت
     * والطابور فاضي، والسطر كان بيقرا ACKED ويكتب «اتحفظ» على حاجة السحابة نفسها
     * بتقول إنها لسه ما وصلتهاش. ده اللي بيخلي الخريطة دي موجودة.
     */
    private val cloudPending = mutableMapOf<String, Boolean>()
    private var overdueDaysCache: Long = 7L
    /** `settings.rolloverOnServer` — الترحيل من السيرفر (١/١). */
    private var rolloverOnServerCache: Boolean = false
    /** أنواع المصروفات اللي الدكتور ضافها — `expenseCats` على مستند العيادة. */
    private var expenseCatsCache: List<String> = emptyList()
    /** نص رسالة طلب المستلزمات — `supplyTemplate` على مستند العيادة. */
    private var supplyTemplateCache: String = ""
    private var clinicNameCache: String = ""
    private var clinicSubtitleCache: String = ""
    private var clinicHoursCache: String = ""
    private var clinicPhoneCache: String = ""
    private var clinicAddressCache: String = ""

    fun isLoaded(): Boolean = loaded

    /**
     * القراية دي جت من الكاش المحلي كله — يعني ممكن تكون ناقصة.
     *
     * `loaded` بيقول «مفيش قراية رمت استثناء»، وده مش نفس السؤال اللي الشاشة بتسأله.
     * فايرستور بيرد على `get()` من الكاش المحلي بنجاح من غير ما يوصل سيرفر، فمن غير
     * العلم ده: تليفون من غير نت وكاش فاضي = `loaded = true` و`failed = null` وقوايم
     * فاضية — والدكتور يقراها «عيادتي فاضية» مش «مش قادر أقرا».
     *
     * ومابتغيّرش `loaded` بقصد: `MainActivity` بيقف على `isLoaded()`، وتحويلها لـfalse
     * هنا كان بيحوّل القايمة الفاضية لشاشة تحميل مابتنتهيش — أسوأ من العيب.
     */
    @Volatile
    var fromCacheOnly: Boolean = false
        private set

    /** عدد الصفوف اللي رجعت من السحابة/الكاش في آخر `loadAll` — من غير اللي في الطابور. */
    @Volatile
    var readRows: Int = 0
        private set

    /** مستند العيادة: مستمع لحظي واحد لكل مستودع. */
    private var clinicWatch: ListenerRegistration? = null

    /**
     * إعدادات العيادة بتتحدّث **لحظياً** من مستند العيادة — مش عند فتح التطبيق بس.
     *
     * اللي كان بيحصل: `loadAll` بيقرا المستند مرة واحدة، فالدكتور يضيف نوع مصروف أو
     * يشيله على تليفونه، وتليفون المساعد (أو التليفون التاني) يفضل شايف القايمة القديمة
     * لحد ما التطبيق يتقفل ويتفتح. المجموعات كلها ليها مستمع لحظي ([watchLive])،
     * والمستند نفسه ماكانش ليه. ده نفس عائلة عيب «الدوا بيتمسح ومابيوصلش».
     *
     * التكلفة: مستند واحد — قراية واحدة عند الربط، وقراية لكل تغيير على المستند.
     * والربط مرة واحدة لكل مستودع، فالنداء التاني مابيعملش مستمع تاني.
     */
    fun watchClinic(onChanged: () -> Unit) {
        if (clinicWatch != null) return
        clinicWatch = clinic.addSnapshotListener { d, error ->
            // مستند مش موجود أو قراية فاشلة = مفيش تغيير: ممنوع نمسح إعدادات شغالة.
            if (error != null || d == null || !d.exists()) return@addSnapshotListener
            applyClinic(ClinicSettings.from(d.getData()))
            onChanged()
        }
    }

    /** نفس اللي `loadAll` بيعمله بالمستند: الإعدادات بس، والهوية مالهاش دعوة هنا. */
    private fun applyClinic(v: ClinicSettings) {
        clinicNameCache = v.name
        clinicSubtitleCache = v.subtitle
        clinicPhoneCache = v.phone
        clinicAddressCache = v.address
        clinicHoursCache = v.hours
        if (v.overdueDays != null) overdueDaysCache = v.overdueDays
        rolloverOnServerCache = v.rolloverOnServer
        expenseCatsCache = v.expenseCats
        supplyTemplateCache = v.supplyTemplate
    }

    /** تحميل كل المجموعات. بترجع عدد اللي اتحمّل، أو -1 لو فشلت. */
    /**
     * المجموعات اللي الحساب ده مسموح يقراها.
     *
     * الشاشات كانت بتخفي الرقم، والقراية كانت بتنزّل كل حاجة: تليفون المساعد كان فيه
     * المدفوعات والمصروفات والخصومات في الكاش، ومستمع شغال عليها — فإخفاء الرقم في
     * الـUI ماكانش حدّ أمني. الحد هو اللي بيتقرا.
     *
     * `visits` مش هنا **بالقصد**: قايمة زيارات النهاردة والطابور شغل المساعد نفسه.
     * و`actor == null` معناها شغل خلفي (نسخة احتياطية أو تذكيرات)، والاتنين للمدير
     * أصلًا، فبياخدوا القايمة كلها.
     */
    private fun readableCollections(): List<String> = collectionsForMoney(moneyAllowed())

    /**
     * نوافذ المستمع اللحظي للحساب اللي فاتح دلوقتي.
     *
     * نفس قاعدة [readableCollections]: من غير «الحسابات» مفيش مستمع على `bookings`
     * ولا على المجموعات المالية — المستمع بيسحب المستندات نفسها، مش بيعرض رقم.
     */
    private fun liveWindows(): List<LiveWindow> = windowsForMoney(moneyAllowed())

    /** الفلوس للقراية: الهوية الحيّة الأول، وبعدها اللي الشغل الخلفي قاله. */
    private fun moneyAllowed(): Boolean = moneyAllowedFor(actor, canSeeMoney)

    /**
     * الفتح العادي: **الشهر الحالي بس** من الجداول اللي ليها تاريخ.
     *
     * الدكتور ٣١/١٢: حصة فايرستور خلصت والإشعارات وقفت. الحساب اللي كان بيحصل:
     * كل فتحة كانت بتقرا كل مجموعة لحد ٢٠٠٠ مستند — ١١ مجموعة = لحد ٢٢٠٠٠ قراية
     * في الفتحة، والسقف المجاني ٥٠٠٠٠ في اليوم للتطبيق والصفحة مع بعض. الشاشات
     * اللي بتشتغل على النهاردة مش محتاجة ٢٠٢٥ عشان ترسم النهاردة.
     *
     * اللي بيتقرا هنا: المرضى (سجل المرضى كامل — هو فهرس البحث والأسماء وكل رقم)،
     * والشهر الحالي من الحجوزات والزيارات والدفعات والخصومات والمصروفات والروشتات،
     * والمتابعات بنافذتها، والخدمات والأدوية والمستلزمات (مجموعات صغيرة).
     *
     * اللي **مش** هنا وبيتقري بالطلب: تقرير فترة قديمة ([ensureRange])، وملف مريض
     * قديم ([ensurePatientHistory]). و[loadFull] للعمال اللي بيبنوا حاجة من كل التاريخ.
     *
     * والزيارات والدفعات والخصومات بتفضل كاملة: الرصيد والمديونية بيتحسبوا من كل
     * التاريخ، مش من الشهر ([MONTH_SCOPED_FIELDS] فيه السبب).
     */
    fun loadAll(onDone: (Boolean, String?) -> Unit) = load(full = false, onDone = onDone)

    /**
     * القراية الكاملة لكل المجموعات — **للعمال بس** (النسخة الاحتياطية والتذكيرات).
     *
     * ليه مش للفتح: نسخة احتياطية من الشهر الحالي بس بتمسح تاريخ العيادة عند
     * الاسترجاع، ومديونية محسوبة من شهر واحد بتقول رقم أقل من الحقيقة في صمت.
     * الاتنين أسوأ من قراية غالية.
     */
    /**
     * قراية كاملة **من السيرفر**، والنجاح معناه إن كل المجموعات اتقرأت.
     *
     * ٢ يناير ٢٠٢٧: كان بينادي نفس `load` بتاعة الشاشة، واللي بيرجّع نجاح عند
     * **الكاش** قبل ما السيرفر يرد — فالباكب كان بيبني النسخة من اللي على الجهاز
     * ويقول تم. دلوقتي الإشارة بتيجي من مرحلة السيرفر بس، وأي مجموعة تفشل =
     * فشل، والنسخة مابتتعملش.
     */
    fun loadFull(onDone: (Boolean, String?) -> Unit) =
        load(full = true, onDone = onDone)

    /**
     * قراية كاملة، والرد **من مرحلة السيرفر بس** — للنسخة الاحتياطية لوحدها.
     *
     * التذكيرات (`ReminderWorker`) بتفضل على `loadFull`: تذكير مبني على الكاش
     * أحسن من تذكير مستني نت وحش في العيادة (قرار الأب ٢/١ ١٣:٢٣).
     */
    fun loadFullFromServer(onDone: (Boolean, String?) -> Unit) =
        load(full = true, onDone = onDone, reportOnServer = true)

    private fun load(
        full: Boolean,
        onDone: (Boolean, String?) -> Unit,
        reportOnServer: Boolean = false
    ) {
        unreadableDates = 0
        deniedCollections.clear()
        cacheRowsByName.clear()
        serverRowsByName.clear()
        val collections = readableCollections()
        // مستند العيادة: إعداداته بتتقري مرة عند الفتح، وبتحدّث لحظياً من `watchClinic`.
        clinic.get().addOnSuccessListener { d -> applyClinic(ClinicSettings.from(d.getData())) }

        // ---- ١) **الكاش أولًا.** الدكتور ٢٩/١٢: «عاوز البيانات المتخزنة على الجهاز
        // وترسم في الخلفية، بحيث ميبانش حاجة فاضية أول ما أفتح». قبل كده كان
        // `get()` عادي، وده بيروح للسيرفر الأول ويستنى — فنت ضعيف = شاشة أصفار.
        // `Source.CACHE` بترجع اللي على الجهاز فورًا ومن غير أي شبكة.
        var reported = false
        var cacheLeft = collections.size
        var cacheRows = 0
        if (collections.isEmpty()) {
            loaded = true
            onDone(true, null)
            reported = true
        }
        for (name in collections) {
            loadQuery(name, full).get(Source.CACHE)
                .addOnSuccessListener { snap ->
                    cacheRows += snap.documents.size
                    cacheRowsByName[name] = snap.documents.size
                    fill(name, snap.documents, snap.metadata.isFromCache)
                }
                .addOnCompleteListener {
                    cacheLeft--
                    if (cacheLeft == 0 && !reported) {
                        // الشاشة جاهزة باللي في الجهاز — من غير ما تستنى ولا ثانية شبكة.
                        loaded = true
                        readRows = cacheRows
                        fromCacheOnly = true
                        PENDING_COLLECTIONS.forEach { overlayPending(it) }
                        // **اللي طالب سيرفر مايتجاوبش من الكاش.** `reported` بيتقفل
                        // عشان مرحلة السيرفر هي اللي ترد، ومحدش يرد مرتين.
                        if (!reportOnServer) onDone(true, null)
                        reported = true
                        // ---- ٢) والسحابة في الخلفية، من غير أي مؤشر ظاهر.
                        loadFromServer(collections, cacheRows, full, if (reportOnServer) onDone else null)
                    }
                }
        }
    }

    /**
     * المرحلة التانية: القراية من السحابة بعد ما الشاشة بقت على الشاشة.
     *
     * مابتناديش `onDone` تاني: الشاشة جاهزة خلاص، واللي بيحصل هنا إن القوايم بتتملّى
     * والـrevision بيزيد، فالشاشة تتحدّث لوحدها من غير ما ترجع لأصفار ولا تعرض «بيحمّل».
     */
    private fun loadFromServer(
        collections: List<String>,
        rowsBefore: Int,
        full: Boolean,
        onDone: ((Boolean, String?) -> Unit)? = null
    ) {
        // **المجموعة اللي ليها مستمع مابتتقراش تاني من السيرفر.**
        //
        // الدكتور ٣٠/١٢: حصة فايرستور خلصت ٠٩:٠٠. السبب الأكبر إن كل فتحة كانت بتقرا
        // نفس المستندات **مرتين**: مرة هنا (`get()` على المجموعة)، ومرة في أول لقطة من
        // المستمع اللي بيتفتح بعد `loaded` — نفس النافذة ونفس المستندات.
        //
        // **الحارس:** لو الكاش فاضي للمجموعة دي (جهاز جديد أو أول تشغيل بعد مسح
        // البيانات) القراية الكاملة بتفضل. المستمع بيسحب **نافذته بس** (مرضى ١٤ يوم،
        // حجوزات ٧…)، فمن غير القراية دي جهاز جديد كان هيشوف آخر أسبوعين بس من تاريخ
        // العيادة. الكاش اللي فيه صفوف معناه إن التاريخ موجود على الجهاز خلاص، والنافذة
        // هي اللي بتتحدّث — وهي اللي الشاشات بتشتغل عليها.
        val listened = liveWindows().map { it.name }.toSet()
        val skip = collections.filter {
            skipServerRead(it, listened, cacheRowsByName, onLiveChange != null)
        }.toSet()
        var remaining = collections.size
        var failed: String? = null
        var anyFromServer = false
        var rows = rowsBefore
        for (name in collections) {
            if (name in skip) {
                // المستمع شايلها: اللي على الجهاز هو اللي عندنا، وبنعلّمه بنفس النطاق.
                markLoaded(name, if (full) null else openStart(name))
                remaining--
                continue
            }
            LiveCost.fullRead(name)
            loadQuery(name, full).get()
                .addOnSuccessListener { snap ->
                    if (!snap.metadata.isFromCache) anyFromServer = true
                    // **الوصول للسقف معناه إن فيه سجلات ماتقريتش.** النسخة الاحتياطية
                    // بتبني من اللي اتقرا، فنسخة ناقصة تتحسب كاملة أسوأ من مفيش نسخة.
                    if (full && snap.documents.size >= FULL_READ_LIMIT && failed == null) {
                        failed = "$name: أكبر من سقف القراية الكاملة ($FULL_READ_LIMIT) — النسخة مش هتتعمل"
                    }
                    rows += snap.documents.size
                    serverRowsByName[name] = snap.documents.size
                    fill(name, snap.documents, snap.metadata.isFromCache)
                    // **النطاق اللي اتقرا هو اللي بيتعلّم محمّل.** القراية الكاملة
                    // بتغطي كل التاريخ؛ قراية الشهر بتغطي من أول الشهر لآخره بس،
                    // فأي طلب لتاريخ أقدم بيروح للسحابة (شوف `ensureRange`).
                    markLoaded(name, if (full) null else openStart(name))
                }
                .addOnFailureListener { e ->
                    val denied = (e as? FirebaseFirestoreException)?.code ==
                        FirebaseFirestoreException.Code.PERMISSION_DENIED
                    if (denied) {
                        deniedCollections.add(name)
                    } else if (failed == null) {
                        failed = "$name: ${e.message}"
                    }
                }
                .addOnCompleteListener {
                    remaining--
                    if (remaining == 0) {
                        loaded = failed == null
                        readRows = rows
                        fromCacheOnly = failed == null && !anyFromServer
                        lastError = failed
                        if (full) {
                            // **عدّ كل مجموعة من السيرفر، في logcat** (طلب الأب ٢/١):
                            // ده اللي بيتقارن بعدّ فايربيج الحقيقي من غير ما حد يدخل
                            // حسابه. نفس الأعداد بتتخزن في وصف النسخة (`per=`).
                            val line = readableCollections().joinToString(" ") { n ->
                                "$n=" + (serverRowsByName[n] ?: 0)
                            }
                            android.util.Log.i("MyClinicCounts", "SERVER_COUNTS " + line)
                        }
                        onDone?.invoke(failed == null, failed)
                        if (failed != null || fromCacheOnly) PENDING_COLLECTIONS.forEach { overlayPending(it) }
                        if (failed == null) attachLive()
                        // الشاشة تتحدّث بنفسها — مفيش حاجة تبان للمستخدم.
                        onLiveChange?.invoke()
                    }
                }
        }
    }

    // ---------- النطاق: إيه اللي محمّل، وإيه اللي بيتقري بالطلب ----------

    /** أول يوم في الشهر الحالي — بداية نافذة الفتح العادي. */
    private fun monthStart(): LocalDate = LocalDate.now().withDayOfMonth(1)

    /**
     * بداية النطاق لمجموعة: أول الشهر، أو أبعد منه لو المجموعة ليها شغل بيعدّي
     * حدود الشهر ([MONTH_SCOPED_LOOKBACK]).
     */
    private fun openStart(name: String): LocalDate {
        val days = MONTH_SCOPED_LOOKBACK[name] ?: 0L
        val earlier = LocalDate.now().minusDays(days)
        val m = monthStart()
        return if (earlier.isBefore(m)) earlier else m
    }

    /**
     * استعلام القراية لمجموعة: الشهر الحالي، أو كله.
     *
     * المجموعات اللي مالهاش تاريخ (`patients` و`services` و`drugs` و`supplies`)
     * بتتقري كاملة في الحالتين: المرضى هو فهرس البحث والأسماء، ومحاولة تقصيره على
     * الشهر كانت هتخلي البحث عن مريض قديم مايلاقيهوش، وكل رقم فلوس بيتحسب على
     * ملفاته يبقى أقل من الحقيقة.
     */
    private fun loadQuery(name: String, full: Boolean): Query {
        val base = clinic.collection(name)
        val field = MONTH_SCOPED_FIELDS[name]
        if (full) return base.limit(FULL_READ_LIMIT)
        if (field == null) return base.limit(LOAD_LIMIT)
        return base.whereGreaterThanOrEqualTo(field, openStart(name).toString()).limit(LOAD_LIMIT)
    }

    /**
     * النطاقات اللي اتقرت من السحابة فعلًا، لكل مجموعة — بداية ونهاية.
     *
     * الغرض واحد: الشاشة تسأل «الفترة دي محمّلة؟» قبل ما تعرض رقم. رقم محسوب على
     * شهر مش محمّل بيطلع صفر، والصفر في تقرير فلوس معناه «العيادة ماعملتش حاجة» —
     * والحقيقة إن الشاشة ماقرأتش (SPEC 4.5 و5.7).
     */
    private val loadedRanges = mutableMapOf<String, MutableList<Pair<LocalDate, LocalDate>>>()

    /** مجموعات بيتقري لها تاريخ دلوقتي — الشاشة بتقول «بيتحمّل» وهي مش فاضية. */
    private val historyPending = mutableSetOf<String>()

    /** آخر سبب فشل في قراية تاريخ بالطلب. `null` = مفيش فشل. */
    @Volatile
    var historyError: String? = null
        private set

    /** فيه قراية تاريخ شغالة دلوقتي؟ */
    fun historyLoading(): Boolean = synchronized(loadedRanges) { historyPending.isNotEmpty() }

    /** علّم إن [name] اتقرا من [from] (أو كل التاريخ لو `null`) لآخر الزمن. */
    private fun markLoaded(name: String, from: LocalDate?) {
        val lo = from ?: LocalDate.MIN
        synchronized(loadedRanges) {
            val list = loadedRanges.getOrPut(name) { mutableListOf() }
            list.add(lo to LocalDate.MAX)
            // دمج المتجاورين: (شهر) + (من ١/١ لآخر الشهر) = مدى واحد، والطلب التالي
            // مايقراش تاني حاجة اتقرت.
            val merged = mutableListOf<Pair<LocalDate, LocalDate>>()
            for (r in list.sortedBy { it.first }) {
                val last = merged.lastOrNull()
                val lastEnd = last?.second
                val nextDay = if (lastEnd == null || lastEnd == LocalDate.MAX) lastEnd else lastEnd.plusDays(1)
                if (last != null && nextDay != null && !r.first.isAfter(nextDay)) {
                    merged[merged.lastIndex] = last.first to maxOf(last.second, r.second)
                } else merged.add(r)
            }
            loadedRanges[name] = merged
        }
    }

    /** [name] مغطّي للفترة [from]..[to] بالكامل؟ */
    private fun covers(name: String, from: LocalDate, to: LocalDate): Boolean {
        if (name !in readableCollections()) return true
        if (MONTH_SCOPED_FIELDS[name] == null) return true
        val list = synchronized(loadedRanges) { loadedRanges[name].orEmpty().toList() }
        return list.any { !it.first.isAfter(from) && !it.second.isBefore(to) }
    }

    /**
     * الفترة دي محمّلة من السحابة؟ الشاشة بتسأل قبل ما تعرض رقم.
     * `false` معناها «بيتحمّل»، مش «صفر».
     */
    fun coversRange(from: LocalDate, to: LocalDate): Boolean =
        MONTH_SCOPED_FIELDS.keys.all { covers(it, from, to) }

    /**
     * تاريخ فترة قديمة — بالطلب.
     *
     * بيقرا **الفترة المطلوبة بس** من كل مجموعة ليها تاريخ، وبيحطها في المرآة من غير
     * ما يمسح الشهر المحمّل. الاستعلام بمدى تاريخ مش بقراية المجموعة كلها: تقرير
     * مارس بيقرا مارس، مش ٢٠٢٤ و٢٠٢٥ و٢٠٢٦.
     *
     * ولو الفترة متغطية خلاص، بيرجع فورًا من غير أي قراية.
     */
    fun ensureRange(from: LocalDate, to: LocalDate, onDone: (Boolean) -> Unit = {}) {
        if (!loaded || to.isBefore(from)) { onDone(false); return }
        val names = MONTH_SCOPED_FIELDS.keys.filter { it in readableCollections() }
        var left = names.size
        if (left == 0) { onDone(true); return }
        var failed = false
        for (name in names) {
            ensureRangeFor(name, from, to) { ok ->
                if (!ok) failed = true
                left--
                if (left == 0) onDone(!failed)
            }
        }
    }

    /**
     * تاريخ فترة مجموعة واحدة — بالطلب.
     *
     * فيه استخدام بيسأل عن مجموعة واحدة: البحث في الحجوزات محتاج حجوزات كل الأيام،
     * ومش محتاج مصروفات ولا روشتات. قراية الأربعة مع بعض كانت بتقرا تاريخ مالوش
     * لازمة في اللحظة دي.
     */
    fun ensureRangeFor(
        collection: String,
        from: LocalDate,
        to: LocalDate,
        onDone: (Boolean) -> Unit = {}
    ) {
        if (!loaded || to.isBefore(from) || collection !in readableCollections()) { onDone(false); return }
        if (covers(collection, from, to)) { onDone(true); return }
        val field = MONTH_SCOPED_FIELDS[collection] ?: run { onDone(true); return }
        historyError = null
        var ok = false
        synchronized(loadedRanges) { historyPending.add(collection) }
        clinic.collection(collection)
            .whereGreaterThanOrEqualTo(field, from.toString())
            .whereLessThan(field, to.plusDays(1).toString())
            .limit(LOAD_LIMIT)
            .get()
            .addOnSuccessListener { snap ->
                fillHistory(collection, snap.documents)
                markLoaded(collection, from)
                ok = true
            }
            .addOnFailureListener { e ->
                historyError = "$collection: ${e.message}"
            }
            .addOnCompleteListener {
                synchronized(loadedRanges) { historyPending.remove(collection) }
                onLiveChange?.invoke()
                onDone(ok)
            }
    }

    /** مجموعة واحدة مغطّية للفترة دي؟ (البحث بيسأل عن الحجوزات لوحدها.) */
    fun coversCollection(collection: String, from: LocalDate, to: LocalDate): Boolean =
        covers(collection, from, to)

    /**
     * ملف مريض قديم — بالطلب.
     *
     * المرضى عندهم تاريخ: مريض اتسجل سنة ٢٠٢٤ زيارة ٢٠٢٦ ليه ملف، وزياراته ودفعاته
     * القديمة مش محمّلة. من غير السطر ده، ملفه بيفتح ويقول «مفيش زيارات» — وهو عنده.
     * القراية على `patientId` بترجّع كل سجلاته بغض النظر عن تاريخها.
     */
    fun ensurePatientHistory(patientId: String, onDone: (Boolean) -> Unit = {}) {
        if (!loaded || patientId.isBlank()) { onDone(false); return }
        if (synchronized(loadedRanges) { patientId in patientHistory }) { onDone(true); return }
        val names = PATIENT_HISTORY_COLLECTIONS.filter { it in readableCollections() }
        var left = names.size + 1
        var failed = false
        fun done() {
            left--
            if (left == 0) {
                if (!failed) synchronized(loadedRanges) { patientHistory.add(patientId) }
                onLiveChange?.invoke()
                onDone(!failed)
            }
        }
        clinic.collection("patients").document(patientId).get()
            .addOnSuccessListener { d ->
                if (d.exists()) rowOf("patients", patientId, DocFields(d))?.let { mergeRow("patients", it) }
            }
            .addOnFailureListener { failed = true }
            .addOnCompleteListener { done() }
        for (name in names) {
            clinic.collection(name).whereEqualTo("patientId", patientId).limit(LOAD_LIMIT).get()
                .addOnSuccessListener { snap -> fillHistory(name, snap.documents) }
                .addOnFailureListener { failed = true }
                .addOnCompleteListener { done() }
        }
    }

    /** ملفات المرضى اللي اتقريت بالطلب — عشان مايتقريش مرتين. */
    private val patientHistory = mutableSetOf<String>()

    /** ملف المريض ده اتقري كامل؟ (الشاشة بتسأل قبل ما تقول «مفيش زيارات».) */
    fun patientHistoryReady(patientId: String): Boolean {
        if (patientId in patientHistory) return true
        // المريض الجديد (اتسجل بعد أول الشهر) زيارة كلها محمّلة أصلًا من الفتح.
        val p = patient(patientId) ?: return false
        return !p.createdAt.isBefore(monthStartInstant())
    }

    private fun monthStartInstant(): Instant =
        monthStart().atStartOfDay(ZoneId.systemDefault()).toInstant()

    /**
     * صفوف تاريخ جاية بالطلب: بتتحط في المرآة من غير ما تمسح حاجة.
     *
     * `fill` بيمسح المجموعة قبل التعبئة لأن السحابة هي اللي بتحكم على النطاق اللي
     * اتقرا. هنا النطاق هو الطلب نفسه، والمسح كان هيمسح الشهر المحمّل وكل تاريخ
     * اتقرا قبل كده — فالتعبئة إضافة وتحديث بس.
     */
    private fun fillHistory(name: String, docs: List<DocumentSnapshot>) {
        docs.forEach { d ->
            cloudPending["$name/${d.id}"] = d.metadata.hasPendingWrites()
            rowOf(name, d.id, DocFields(d), onUnreadableDate = { unreadableDates++ })
                ?.let { mergeRow(name, it) }
            loadedIds[name]?.add(d.id)
        }
        overlayPending(name)
    }

    /**
     * تعبئة قايمة من السحابة، وبعدها اللي في الطابور فوقها.
     *
     * ده كان سبب أخطر حاجة في التطبيق: دفعة اتسجلت والنت واقع، فهي في الطابور وظهرة على
     * الشاشة. أول ما النت يرجع، `loadAll` بيستبدل المرايا المحلية بالسحابة — والدفعة
     * تختفي من الشاشة وهي لسه في الطابور. الدكتور يسجلها تاني، والمرضى يتخصم منهم مرتين.
     *
     * القاعدة دلوقتي: السحابة الأول، وبعدها الطابور فوقها — واللي ليه مسح في الطابور
     * بيتشال منها. مهما قال السحابة.
     */
    private fun fill(name: String, docs: List<DocumentSnapshot>, fromCache: Boolean = false) {
        // قبل أي حاجة: السحابة بتقول رأيها في كل مستند — معلّق ولا متأكد. الرأي ده
        // بيعيش في `cloudPending` عشان يفضل صح بعد ما الذاكرة تموت.
        docs.forEach { d ->
            val key = "$name/${d.id}"
            cloudPending[key] = d.metadata.hasPendingWrites()
        }
        fillFromCloud(name, docs, fromCache)
        overlayPending(name)
    }

    /**
     * اللي في الطابور بيتحط على الشاشة — من بند الطابور نفسه، مش من المرآة.
     *
     * بعد إعادة التشغيل (أو من غير كاش) المرآة فاضية، فالبص على المرآة ماكانش بيلاقي
     * حاجة تتشال ولا تتضاف: الدفعة تختفي من الشاشة والطابور لسه شايلها. التحويل من
     * بند الطابور لصف هو اللي بيخلي الشغل المعلّق باين بعد أي فتحة.
     *
     * بيشتغل في مسارين: بعد كل تحميل ناجح (`fill`)، ولما التحميل يفشل خالص (`loadAll`) —
     * عشان عيادة من غير نت تبان فيها شغله، مش عيادة فاضية.
     */
    private fun overlayPending(name: String) {
        // المسح اللي في الطابور بيتشال من المرآة: السجل الممسوح ممنوع يرجع من السحابة
        // قبل ما الطابور يمشي.
        removeRows(name, Outbox.pendingDeletes(name))
        // بند محفوظ لحساب تاني (الخروج بيسيب الطابور) مش شغل الدكتور اللي فاتح دلوقتي.
        val mine = Outbox.all().filter { it.optString("uid") == uid }
        outboxRows(name, mine, cloudDocs[name].orEmpty()).forEach { mergeRow(name, it) }
    }

    /**
     * صفوف السحابة في المرآة.
     *
     * التحويل هو نفسه اللي بيقرا بند الطابور (`rowOf`) — أسماء الحقول مش مكتوبة في
     * مكانين. والمستندات اللي ليها شغل في الطابور بتتحفظ كأساس للدمج: بند الطابور
     * بيتحط **فوق** المستند مش بدله، عشان تعديل حالة اتسجل والشبكة واقعة مايبقاش
     * حجز من غير اسم ولا سعر.
     */
    private fun fillFromCloud(name: String, docs: List<DocumentSnapshot>, fromCache: Boolean = false) {
        val queued = Outbox.pendingIds(name)
        cloudDocs[name] = if (queued.isEmpty()) emptyMap()
            else docs.filter { it.id in queued }.associateBy { it.id }
        if (fromCache) {
            // **لقطة الكاش مابتستبدلش المرآة.** الكاش المحلي ممكن يكون ناقص (مستندات
            // ماتقريتش بعد، أو اتشالت من الكاش مع إنها لسه على السحابة)، فالمسح قبل
            // التعبئة كان بيمسح صفوف حقيقية من الشاشة — وده اللي بيحصل مع `loadAll`
            // لما الجهاز يقرا من الكاش الأول. الكاش بيضيف ويحدّث بس، والسحابة اللي
            // بتمسح (لما الرد مش من الكاش).
            loadedIds[name] = (loadedIds[name].orEmpty() + docs.map { it.id }).toMutableSet()
        } else {
            loadedIds[name] = docs.map { it.id }.toMutableSet()
            clearRows(name)
        }
        docs.forEach { d ->
            rowOf(name, d.id, DocFields(d), onUnreadableDate = { unreadableDates++ })
                ?.let { mergeRow(name, it) }
        }
    }

    /** المرآة بتتصفّر للمجموعة اللي جاية من السحابة، قبل ما تتعبى. */
    private fun clearRows(name: String) {
        when (name) {
            "patients" -> { patientList.clear(); invalidatePatientIndex() }
            "bookings", BOOKING_BRIEF -> bookingList.clear()
            "visits" -> visitList.clear()
            "payments" -> paymentList.clear()
            "followups" -> followUpList.clear()
            "discounts" -> discountList.clear()
            "services", SERVICE_BRIEF -> serviceList.clear()
            "expenses" -> expenseList.clear()
            "supplies" -> supplyList.clear()
            "prescriptions" -> rxList.clear()
            "drugs", DRUG_BRIEF -> drugList.clear()
            "stores" -> storeList.clear()
            "storePays" -> storePayList.clear()
        }
    }

    /** اللي ليه مسح في الطابور بيتشال من المرآة — مهما كانت السحابة لسه شايلاه. */
    private fun removeRows(name: String, ids: Set<String>) {
        if (ids.isEmpty()) return
        when (name) {
            "patients" -> { patientList.removeAll { it.id in ids }; invalidatePatientIndex() }
            "bookings", BOOKING_BRIEF -> bookingList.removeAll { it.id in ids }
            "visits" -> visitList.removeAll { it.id in ids }
            "payments" -> paymentList.removeAll { it.id in ids }
            "followups" -> followUpList.removeAll { it.id in ids }
            "discounts" -> discountList.removeAll { it.id in ids }
            "services", SERVICE_BRIEF -> serviceList.removeAll { it.id in ids }
            "expenses" -> expenseList.removeAll { it.id in ids }
            "supplies" -> supplyList.removeAll { it.id in ids }
            "prescriptions" -> rxList.removeAll { it.id in ids }
            "drugs", DRUG_BRIEF -> drugList.removeAll { it.id in ids }
            "stores" -> storeList.removeAll { it.id in ids }
            "storePays" -> storePayList.removeAll { it.id in ids }
        }
    }

    /**
     * مستند واحد اتغير على السيرفر والتطبيق مفتوح: بيتحط في المرآة مكان نظيره.
     *
     * ده اللي بيخلي الشاشة تتحرك وهو قاعد عليها. قبل كده مفيش طريق بيوصل تغيير من
     * عميل تاني للمرآة غير قراية كاملة، والقراية الكاملة بتقرا كل مستندات العيادة؛
     * المستند اللي وصل من المستمع مدفوع تمنه مرة واحدة (قراية واحدة)، فتحويله لصف
     * هو كل التكلفة.
     *
     * `overlayPending` بعد كل مستند: اللي في الطابور فوق السحابة دايماً — نفس قاعدة
     * `fill` — وإلا دفعة لسه ما اترفعتش تختفي من الشاشة أول ما السحابة ترد.
     */
    fun applyLiveDoc(name: String, doc: DocumentSnapshot) {
        if (name !in PENDING_COLLECTIONS || !loaded) return
        val key = "$name/${doc.id}"
        cloudPending[key] = doc.metadata.hasPendingWrites()
        val row = rowOf(name, doc.id, DocFields(doc), onUnreadableDate = { unreadableDates++ })
        if (row == null) {
            removeRows(name, setOf(doc.id))
            loadedIds[name]?.remove(doc.id)
        } else {
            mergeRow(name, row)
            loadedIds[name]?.add(doc.id)
        }
        overlayPending(name)
    }

    /** مستند اتمسح على السيرفر: بيتشال من المرآة، وإلا الدكتور يفتحه ويكتبه تاني. */
    fun removeLiveDoc(name: String, id: String) {
        if (name !in PENDING_COLLECTIONS) return
        removeRows(name, setOf(id))
        loadedIds[name]?.remove(id)
        overlayPending(name)
    }

    /**
     * صف واحد في المرآة: بيستبدل اللي بنفس المعرّف (بند الطابور أحدث من السحابة)،
     * وبيتضاف لو مش موجود. استبدال مش إضافة: نفس الدفعة مرتين على الشاشة كانت
     * هتتحسب مرتين في الرصيد.
     */
    private fun mergeRow(name: String, row: Any) {
        when (name) {
            "patients" -> { val r = row as Patient; patientList.removeAll { it.id == r.id }; patientList.add(r); invalidatePatientIndex() }
            "bookings", BOOKING_BRIEF -> { val r = row as Booking; bookingList.removeAll { it.id == r.id }; bookingList.add(r) }
            "visits" -> { val r = row as Visit; visitList.removeAll { it.id == r.id }; visitList.add(r) }
            "payments" -> { val r = row as Payment; paymentList.removeAll { it.id == r.id }; paymentList.add(r) }
            "followups" -> { val r = row as FollowUp; followUpList.removeAll { it.id == r.id }; followUpList.add(r) }
            "discounts" -> { val r = row as DiscountRec; discountList.removeAll { it.id == r.id }; discountList.add(r) }
            "services", SERVICE_BRIEF -> { val r = row as Service; serviceList.removeAll { it.id == r.id }; serviceList.add(r) }
            "expenses" -> { val r = row as Expense; expenseList.removeAll { it.id == r.id }; expenseList.add(r) }
            "supplies" -> { val r = row as Supply; supplyList.removeAll { it.id == r.id }; supplyList.add(r) }
            "prescriptions" -> { val r = row as Prescription; rxList.removeAll { it.id == r.id }; rxList.add(r) }
            "drugs", DRUG_BRIEF -> { val r = row as Drug; drugList.removeAll { it.id == r.id }; drugList.add(r) }
            "stores" -> { val r = row as Store; storeList.removeAll { it.id == r.id }; storeList.add(r) }
            "storePays" -> { val r = row as StorePay; storePayList.removeAll { it.id == r.id }; storePayList.add(r) }
        }
    }

    private fun str(d: DocumentSnapshot, k: String): String = (d.get(k) as? String) ?: ""
    private fun num(d: DocumentSnapshot, k: String): Double = (d.get(k) as? Number)?.toDouble() ?: 0.0
    private fun bool(d: DocumentSnapshot, k: String, def: Boolean = false): Boolean = (d.get(k) as? Boolean) ?: def

    /**
     * وقت الحجز من المستند. `date` + `time` هو العقد المشترك: الصفحة بتكتبهم وبس،
     * والتطبيق بيكتبهم مع `at` كمان. فلو `time` موجود هو اللي بيحكم — `at` ممكن يبقى
     * قديم لما الصفحة تعدّل الوقت وماتلمسوش، و`date` لوحده بيرجّع 12 بالليل لحجز
     * الصفحة كتبته من غير `at`. الاتنين كانوا بيخلّوا حجز 5:30 يبان 12:00 في التطبيق.
     */

    /** الوقت ممكن يكون ISO كامل، أو «HH:mm» زي ما الصفحة بتكتب، أو مفيش. */
    private fun instantOrTime(iso: String, time: String, date: String): Instant {
        if (iso.isNotBlank()) return instant(iso) ?: unknownInstant("bookings.at") { unreadableDates++ }
        val d = localDate(date) ?: unknownDate("bookings.date") { unreadableDates++ }
        val m = Regex("^(\\d{1,2}):(\\d{2})").find(com.drbadr.myclinic.core.Fmt.latinDigits(time.trim()))
        if (m != null) {
            val h = m.groupValues[1].toIntOrNull() ?: 0
            val mi = m.groupValues[2].toIntOrNull() ?: 0
            return d.atTime(h, mi).atZone(ZoneId.systemDefault()).toInstant()
        }
        return d.atStartOfDay(ZoneId.systemDefault()).toInstant()
    }

    private fun dayOf(i: Instant): String =
        i.atZone(ZoneId.systemDefault()).toLocalDate().toString()

    private fun hhmm(i: Instant): String {
        val t = i.atZone(ZoneId.systemDefault()).toLocalTime()
        // Locale.US is load-bearing, not cosmetic. java.util.Formatter localises digits, so on
        // his ar-EG phone this wrote «٠٢:٣٠» into the `time` field of every booking — a field the
        // web page shares, and one instantOrTime reads back with a \d regex that cannot match
        // ٠-٩. The booking then came back at midnight, silently, for both apps.
        return String.format(java.util.Locale.US, "%02d:%02d", t.hour, t.minute)
    }

    /**
     * قراءة طريقة الدفع: **مطابقة الاسم بالحرف الأول**، وبعدها بس المطابقة التقريبية
     * للمستندات القديمة اللي اتكتبت قبل التسع طرق. من غير كده «فودافون كاش» بترجع
     * «محفظة»، و«اتصالات/أورنج/WE Pay/بطاقة» بترجع «كاش» — رقم غلط في التقارير.
     */

    // ---------- القراءة ----------
    /**
     * عدد المستندات **على السيرفر** (تجميع، مش قراية مستندات).
     *
     * الفايرستور بيحاسب التجميع بقراية لكل ١٠٠٠ فهرس، فالسؤال ده رخيص جدًا —
     * وده اللي بيخلّي «عدد المستندات مايقلّش» حارس عملي في كل نسخة.
     *
     * بيرجّع `null` لو الاستعلام فشل: الفشل مش صفر، وماينفعش يوقف نسخة.
     */
    suspend fun serverCount(name: String): Int? = runCatching {
        clinic.collection(name)
            .count()
            .get(com.google.firebase.firestore.AggregateSource.SERVER)
            .await()
            .count
            .toInt()
    }.getOrNull()

    override fun patients(): List<Patient> =
        if (canBrowsePatients) patientList.toList() else emptyList()

    override fun patientsForLookup(): List<Patient> = patientList.toList()
    override fun patient(id: String): Patient? {
        val idx = patientIndex ?: patientList.associateBy { it.id }.also { patientIndex = it }
        return idx[id]
    }
    override fun bookingsOn(date: LocalDate): List<Booking> = bookingList.filter { it.date == date }
    override fun bookings(): List<Booking> = bookingList.toList()
    override fun followUps(): List<FollowUp> =
        followUpList
            // الصفحة مابتكتبش `patientName` على المتابعة — بتحل الاسم من ملف المريض.
            // فالمتابعة اللي جاية منها بتيجي من غير اسم، وكانت بتظهر فاضية في التطبيق.
            .map { f ->
                if (f.patientName.isBlank()) f.copy(patientName = patient(f.patientId)?.name ?: "") else f
            }
            .sortedBy { it.due }
    override fun visitsOf(patientId: String): List<Visit> = visitList.filter { it.patientId == patientId }
    override fun paymentsOf(patientId: String): List<Payment> = paymentList.filter { it.patientId == patientId }
    override fun payments(): List<Payment> = paymentList.toList()
    /**
     * الخدمات بترتيب الصفحة، مش بترتيب المستندات.
     *
     * السحابة بترجع المجموعة بترتيب الـid، والـid عشوائي — فالخدمات كانت بتطلع
     * بترتيب مختلف كل ما الدكتور يضيف واحدة. الصفحة بتفرز بـ`SERVICE_ORDER`
     * (`orderedServices()` في app.js)، والفرز بقى هنا في المستودع عشان كل شاشة
     * (الإعدادات، الحجز، الحساب) تشوف نفس الترتيب من غير ما كل واحدة تفرز لوحدها.
     */
    override fun services(): List<Service> = ServiceOrder.ordered(serviceList)
    override fun expenses(): List<Expense> = expenseList.toList()
    override fun supplies(): List<Supply> = supplyList.toList()
    override fun prescriptions(): List<Prescription> = rxList.toList()

    override fun drugs(): List<Drug> = drugList.toList()

    override fun addService(sv: Service): WriteReceipt {
        refuseWrite("حفظ خدمة")
        serviceList.removeAll { it.id == sv.id }
        serviceList.add(sv)
        // نفس حقول `saveService` في SettingsStore — الاسم والسعر والحالة، والترتيب
        // لو الخدمة لها واحد (الصفحة بتحفظه).
        val fields = linkedMapOf<String, Any?>("name" to sv.name, "price" to sv.price, "active" to sv.active)
        if (sv.order != null) fields["order"] = sv.order
        val receipt = write("services", sv.id, fields)
        // النسخة اللي بلا سعر: قايمة الخدمات نفسها فيها أسعار، والمساعد محتاج الأسماء
        // عشان يحجز — مش الأرقام.
        write(SERVICE_BRIEF, sv.id, serviceBriefFields(sv))
        return receipt
    }

    override fun addDrug(d: Drug): WriteReceipt {
        refuseWrite("حفظ دوا")
        drugList.removeAll { it.id == d.id }
        drugList.add(d)
        val receipt = write("drugs", d.id, drugFields(d))
        write(DRUG_BRIEF, d.id, drugBriefFields(d))
        return receipt
    }

    override fun updateDrug(d: Drug): WriteReceipt {
        val idx = drugList.indexOfFirst { it.id == d.id }
        if (idx < 0) return WriteReceipt("drugs", d.id, WriteState.FAILED)
        val old = drugList[idx]
        drugList[idx] = d
        // `update()` مش `set(merge)`: التعديل على مستند قايم، ولو المستند اتمسح من
        // الصفحة مايتعملش سجل جديد بنفس المعرّف — بيتشال من الشاشة زي أي تعديل على سجل مش موجود.
        val receipt = patchExisting("drugs", d.id, drugFields(d)) { drugList[idx] = old }
        patchExisting(DRUG_BRIEF, d.id, drugBriefFields(d)) { }
        return receipt
    }

    /**
     * حقول مستند الدوا — نفس أسماء وأشكال الصفحة (`drugModal` / `drug` في `app.js`):
     * `name`, `dose`, `price` (رقم), `active` (بولين).
     */
    /** نسخة الخدمة بلا سعر — اللي بيقراها جهاز من غير «الحسابات». */
    internal fun serviceBriefFields(sv: Service): Map<String, Any?> {
        val f = linkedMapOf<String, Any?>("name" to sv.name, "active" to sv.active)
        if (sv.order != null) f["order"] = sv.order
        return f
    }

    /** نسخة الدوا بلا سعر. */
    internal fun drugBriefFields(d: Drug): Map<String, Any?> = mapOf(
        "name" to d.name,
        "dose" to d.dose,
        "active" to d.active
    )

    private fun drugFields(d: Drug): Map<String, Any?> = mapOf(
        "name" to d.name,
        "dose" to d.dose,
        "price" to d.price,
        "active" to d.active,
        "updatedBy" to uid,
        "updatedAt" to Instant.now().toString()
    )

    override fun deleteDrug(id: String): WriteReceipt {
        refuseWrite("مسح دوا")
        val existed = drugList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("drugs", id, WriteState.FAILED)
        val key = "drugs/$id"
        writeStates[key] = WriteState.QUEUED
        val queuedRev = Outbox.revOf("drugs", id)
        clinic.collection("drugs").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("drugs", id, queuedRev) }
            .addOnFailureListener { e ->
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                // المسح فشل (ومش رفض نهائي) → بيتسجل في الطابور، مش بيختفي:
                // الدوا كان بيرجع في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("drugs", id, uid)
                Outbox.schedule()
                lastError = "حذف دوا $id فشل: ${e.message}"
            }
        return WriteReceipt("drugs", id, writeState("drugs", id))
    }

    override fun deletePrescription(id: String): WriteReceipt {
        refuseWrite("مسح روشتة")
        val existed = rxList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("prescriptions", id, WriteState.FAILED)
        val key = "prescriptions/$id"
        writeStates[key] = WriteState.QUEUED
        val queuedRev = Outbox.revOf("prescriptions", id)
        clinic.collection("prescriptions").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("prescriptions", id, queuedRev) }
            .addOnFailureListener { e ->
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                Outbox.enqueueDelete("prescriptions", id, uid)
                Outbox.schedule()
                lastError = "حذف روشتة $id فشل: ${e.message}"
            }
        return WriteReceipt("prescriptions", id, writeState("prescriptions", id))
    }

    override fun addPrescription(p: Prescription, notes: String): WriteReceipt {
        refuseWrite("حفظ روشتة")
        val rec = if (p.notes == notes) p else p.copy(notes = notes)
        rxList.removeAll { it.id == rec.id }
        rxList.add(rec)
        return write("prescriptions", rec.id, mapOf(
            "patientId" to rec.patientId,
            "patientName" to rec.patientName,
            "date" to dayOf(rec.at),
            "createdAt" to rec.at.toString(),
            "notes" to notes,
            // نفس أسماء الحقول اللي القارئ بيدوّر عليها (name / dose) —
            // لو اختلفت، الروشتة بتتحفظ وترجع فاضية.
            "items" to rec.lines.map { mapOf("name" to it.drugEn, "dose" to it.doseAr) },
            "updatedBy" to uid,
            "updatedAt" to Instant.now().toString()
        ))
    }

    /**
     * خطة العلاج بتعيش **جوه مستند المريض** في الحقل `dental`، مش في مجموعة لوحدها.
     *
     * ده قرار الدكتور (١/١) اللي قواعد السحابة مكتوبة عليه: `dental` هو الحقل اللي
     * بيحمل خريطة الأسنان وخطة العلاج، وكتابته محتاجة مفتاح `dentalEdit`. وله فايدة
     * عملية هنا: الخطة بتوصل مع ملف المريض نفسه — نفس القراية، نفس الكاش، نفس
     * الشغل أوفلاين، ونفس النسخة الاحتياطية. مجموعة جديدة كانت هتحتاج قواعد جديدة
     * تتنشر على السحابة الأول، وأي كتابة عليها كانت هتترفض قبل كده.
     */
    override fun planStepsOf(patientId: String): List<PlanStep> =
        planOrdered(patient(patientId)?.plan.orEmpty().map { it.copy(patientId = patientId) })

    /**
     * كتابة الخطة: `dental.plan` بس، بـ`set(merge)`.
     *
     * `merge` مقصود — الخريطة بتندمج والـ**مصفوفة بتستبدل**، فحقل `dental.teeth`
     * (خريطة الأسنان) اللي بيتكتب من مكان تاني بيفضل زي ما هو، والخطة هي اللي بتتغير.
     * و`update()` كانت هتستبدل الـ`dental` كله وتسيب الأسنان تروح.
     */
    private fun writePlan(patientId: String, steps: List<PlanStep>): WriteReceipt {
        val idx = patientList.indexOfFirst { it.id == patientId }
        if (idx < 0) return WriteReceipt("patients", patientId, WriteState.FAILED)
        val ordered = planOrdered(steps)
        patientList[idx] = patientList[idx].copy(plan = ordered)
        invalidatePatientIndex()
        // `alert = false`: تعديل الخطة مش حدث يستاهل تنبيه «ملف المريض اتعدّل» —
        // الدكتور بيعملها بنفسه على تليفونه، والتنبيه على شغله هو ضوضاء بتبطّل التنبيه
        // الأصلي قيمته. أي تعديل تاني على الملف بينبّه زي ما هو.
        return write(
            "patients", patientId,
            mapOf("dental" to mapOf("plan" to planFields(ordered))),
            alert = false
        )
    }

    override fun addPlanStep(s: PlanStep): WriteReceipt {
        refuseWrite("إضافة خطوة خطة")
        val cur = patient(s.patientId) ?: return WriteReceipt("patients", s.patientId, WriteState.FAILED)
        // استبدال بالمعرّف: الخطوة اللي في الطابور مايتكررش لما النت يرجع.
        return writePlan(s.patientId, cur.plan.filter { it.id != s.id } + s)
    }

    override fun setPlanStepDone(id: String, done: Boolean, at: Instant): WriteReceipt {
        refuseWrite("تعليم خطوة خطة")
        val cur = patientList.firstOrNull { p -> p.plan.any { it.id == id } }
            ?: return WriteReceipt("patients", "", WriteState.FAILED)
        val next = cur.plan.map {
            if (it.id == id) it.copy(done = done, doneAt = if (done) at else null) else it
        }
        return writePlan(cur.id, next)
    }

    /**
     * الرصيد بنفس قاعدة الصفحة: الزيارات − المدفوعات − **الخصومات**.
     * والمريض اللي لسه في متابعة مش مديون (زي `inFollowup` عند الصفحة) —
     * من غير القاعدتين دول، شاشتين في نفس العيادة بيقولوا رقمين مختلفين.
     */
    /**
     * الرصيد = الزيارات − المدفوعات − الخصومات (SPEC 5.2)، وممكن يبقى سالب «له».
     *
     * كان بيرجّع صفر لأي مريض في متابعة، وقص عند صفر. النتيجة: الرئيسية بتحسب
     * «مديونيات المتابعات» من الدالة دي فبتطلع صفر دايمًا، والكارت اللي الدكتور طلبه
     * مابيظهرش أبدًا. «مش مديون» معناها `Money.debt` = 0، مش الرصيد = 0.
     */
    override fun balance(patientId: String): Double {
        val visits = visitList.filter { it.patientId == patientId }.sumOf { it.total }
        // **الملغاة مش فلوس** (٢٩/١٢): الدفعة بتفضل في المستند، وبتخرج من الرصيد زي ما
        // خرجت من `Money.paid`. من غير السطر ده الرصيد هنا بيقول إن المريض دفع، والكارت
        // اللي جنبه (اللي بيقرا من `paid`) بيقول إنه لسه عليه — نفس الشاشة، رقمين.
        val paid = paymentList.filter { it.patientId == patientId && !it.isVoided }.sumOf { it.amount }
        val discounts = discountList.filter { it.patientId == patientId }.sumOf { it.amount }
        return visits - paid - discounts
    }

    /** خصومات المريض بترتيب الصفحة: التاريخ، وبعده وقت الإنشاء. */
    /** كل الزيارات اللي على الجهاز — التقارير بتجمع منها مش من قايمة المرضى. */
    override fun visits(): List<Visit> = visitList.toList()

    /** كل الخصومات اللي على الجهاز — نفس السبب. */
    override fun discounts(): List<Discount> = discountList
        .sortedWith(compareBy({ it.date }, { it.createdAt }))
        .map { Discount(it.id, it.patientId, it.amount, it.date, it.note, it.createdAt) }

    override fun discountsOf(patientId: String): List<Discount> =
        discountList.filter { it.patientId == patientId }
            .sortedWith(compareBy({ it.date }, { it.createdAt }))
            .map { Discount(it.id, it.patientId, it.amount, it.date, it.note, it.createdAt) }

    override fun clinicOverdueDays(): Long = overdueDaysCache

    override fun clinicRolloverOnServer(): Boolean = rolloverOnServerCache

    // الحقل الفاضي بيرجع null، مش نص فاضي: الورقة بتشيله بدل ما تطبع سطر فاضي.
    override fun clinicName(): String? = clinicNameCache.ifBlank { null }
    override fun clinicSubtitle(): String? = clinicSubtitleCache.ifBlank { null }
    override fun clinicPhone(): String? = clinicPhoneCache.ifBlank { null }
    override fun clinicAddress(): String? = clinicAddressCache.ifBlank { null }
    override fun clinicHours(): String? = clinicHoursCache.ifBlank { null }

    /**
     * حالة السطر: **الطابور الأول**.
     *
     * `writeStates` عايش في الذاكرة وبيموت مع التطبيق، والطابور بيفضل على الجهاز. بعد
     * إعادة التشغيل السطر اللي لسه مابعتش كان بيقرا ACKED (مفيش حالة محفوظة) — يعني
     * «اتسجل» وهو لسه في الطابور. دلوقتي اللي في الطابور = QUEUED، واللي ليه مسح في
     * الطابور = QUEUED برضه، والباقي من الذاكرة.
     */
    override fun writeState(collection: String, id: String): WriteState {
        val key = "$collection/$id"
        if (Outbox.pendingIds(collection).contains(id)) return WriteState.QUEUED
        if (Outbox.pendingDeletes(collection).contains(id)) return WriteState.QUEUED
        if (pendingWrites.contains(key)) return WriteState.QUEUED
        // حالة الجلسة دي أولاً: هي الأدق، لأنها من نتيجة الكتابة نفسها.
        writeStates[key]?.let { return it }
        // بعد إعادة التشغيل: السحابة قالت إن الكتابة لسه معلّقة → QUEUED.
        if (cloudPending[key] == true) return WriteState.QUEUED
        // شوفناه في تحميل ومكانش معلّق → السحابة أكدته.
        if (cloudPending[key] == false) return WriteState.ACKED
        // الدليل التاني: المستند كان في تحميل نجح للمجموعة دي. ده «اتحفظ» بحق.
        if (loadedIds[collection]?.contains(id) == true) return WriteState.ACKED
        // مش عارفين حاجة عنه: التحميل فشل أو المستند مش في المرآة. «اتحفظ» ادعاء،
        // و«مستنية تتبعت» مش ادعاء — بنقول التانية.
        return WriteState.QUEUED
    }

    /**
     * **الطابور مرة واحدة للشاشة كلها.**
     *
     * [writeState] بتقرا `Outbox.pendingIds` و`Outbox.pendingDeletes` في كل نداء، وكل
     * قراية منهم بتفك تشفير الطابور (Keystore). الشاشة اللي بترسم سطر لكل دفعة كانت
     * بتعمل ٢ × عدد السطور قراية **وانت بتفتحها**، وبتعيدها مع كل رسمة. ١٢٠ دفعة =
     * ~٢٤٠ قراية و~٤٨٠ فك تشفير على الـmain thread. هنا القراية مرة واحدة، والحكم
     * لكل سطر بنفس ترتيب [writeState] بالحرف.
     */
    override fun writeStatesOf(collection: String, ids: List<String>): Map<String, WriteState> {
        if (ids.isEmpty()) return emptyMap()
        val pending = Outbox.pendingIds(collection)
        val deletes = Outbox.pendingDeletes(collection)
        val out = HashMap<String, WriteState>(ids.size * 2)
        for (id in ids) {
            val key = "$collection/$id"
            val session = writeStates[key]
            out[id] = when {
                pending.contains(id) || deletes.contains(id) -> WriteState.QUEUED
                pendingWrites.contains(key) -> WriteState.QUEUED
                session != null -> session
                cloudPending[key] == true -> WriteState.QUEUED
                cloudPending[key] == false -> WriteState.ACKED
                loadedIds[collection]?.contains(id) == true -> WriteState.ACKED
                else -> WriteState.QUEUED
            }
        }
        return out
    }

    override fun retryWrite(collection: String, id: String) {
        refuseWrite("إعادة إرسال $collection/$id")
        val key = "$collection/$id"
        writeStates[key] = WriteState.QUEUED
        Outbox.schedule()
    }

    /** بيمسح المرآة والطابور — الحساب اللي خرج مابيسيبش كتاباته لحساب تاني. */
    fun reset() {
        patientList.clear(); bookingList.clear(); visitList.clear(); paymentList.clear(); invalidatePatientIndex()
        followUpList.clear(); serviceList.clear(); expenseList.clear(); supplyList.clear()
        rxList.clear(); discountList.clear(); storeList.clear(); storePayList.clear()
        pendingWrites.clear(); writeStates.clear(); loadedIds.clear()
        stopLive()
        loaded = false; lastError = null; unreadableDates = 0
        Outbox.parkForSignOut()
        InstantPoll.forget()
    }

    // ---------- الكتابة ----------
    // كل كتابة: تحديث المرآة على طول (الشاشة تتحرك فوراً)، وكتابة على السحابة
    // بحقول محددة بس (merge) — مش المستند كله، عشان ما نمسحش حقول الصفحة.
    override fun addPatient(p: Patient): Patient {
        refuseWrite("إضافة مريض")
        patientList.removeAll { it.id == p.id }
        patientList.add(p)
        invalidatePatientIndex()
        val fields = mutableMapOf<String, Any?>(
            // الصفحة بتقرا `notes` — `note` لوحدها ملاحظة طبية بتضيع على الطرفين.
            "name" to p.name, "phone" to p.phone, "address" to p.address, "notes" to p.note,
            "createdAt" to p.createdAt.toString(), "updatedBy" to uid,
            "updatedAt" to Instant.now().toString()
        )
        // مريض جاي بخطة علاج (استرجاع نسخة احتياطية): الخطة بتتكتب معاه في `dental`
        // في نفس الإنشاء. من غير السطر ده الاسترجاع بيرجّع الملف فاضي من خطته.
        if (p.plan.isNotEmpty()) {
            fields["dental"] = mapOf("plan" to planFields(planOrdered(p.plan)))
        }
        write("patients", p.id, fields)
        // النبضة: سكريبت تلجرام يعدّي دلوقتي بدل ما يستنى مؤقته (core/InstantPoll.kt).
        // بعد الحفظ، مش قبله، ومابتستناش رد — الكتابة خلصت خلاص.
        InstantPoll.ping("patient-new")
        return p
    }

    /**
     * تعديل بيانات مريض موجود. استبدال بالمعرّف وكتابة الحقول اللي الشاشة بتعدّلها بس
     * (merge)، عشان ما نمسحش حقول الصفحة التانية زي `createdAt`. مريض مش موجود = فشل.
     */
    override fun updatePatient(p: Patient): WriteReceipt {
        refuseWrite("تعديل بيانات مريض")
        val idx = patientList.indexOfFirst { it.id == p.id }
        if (idx < 0) return WriteReceipt("patients", p.id, WriteState.FAILED)
        patientList[idx] = p
        invalidatePatientIndex()
        // `update()` زي الحجز: مريض اتمسح من الصفحة مايرجعش ملف فاضي باسم ورقم تليفون بس.
        val receipt = patchExisting("patients", p.id, mapOf(
            "name" to p.name, "phone" to p.phone, "address" to p.address, "notes" to p.note,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { patientList.removeAll { it.id == p.id }; invalidatePatientIndex() }
        InstantPoll.ping("patient-edit")
        return receipt
    }

    /** مصروف — نفس حقول الصفحة: `category` (مش `type`)، `amount`، `date` يوم، `note`. */
    /** حالة الحجز — نفس قيم الصفحة (`booked` / `arrived` / `inchair` / `done` / `cancelled`). */
    override fun setBookingStatus(id: String, status: String, cancelKind: String): WriteReceipt {
        refuseWrite("تغيير حالة حجز")
        val idx = bookingList.indexOfFirst { it.id == id }
        if (idx < 0) return WriteReceipt("bookings", id, WriteState.FAILED)
        bookingList[idx] = bookingList[idx].copy(status = status, cancelKind = cancelKind)
        val fields = mutableMapOf<String, Any?>(
            "status" to status,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )
        if (cancelKind.isNotBlank()) fields["cancelKind"] = cancelKind
        if (status == BookingStatus.ARRIVED) fields["arrivedAt"] = Instant.now().toString()
        if (status == BookingStatus.DONE) fields["doneAt"] = Instant.now().toString()
        // `update()` مش `set(merge)`: الحجز اللي اتمسح من الصفحة كان بيتكتب تاني كسجل
        // فاضي فيه الحالة بس — مريض «وصل» وهو مجاش، ومن غير اسم ولا ميعاد ولا سعر.
        val receipt = patchExisting("bookings", id, fields) { bookingList.removeAll { it.id == id } }
        // الحالة بتتغيّر في نسخة المساعد كمان: من غيرها طابوره بيفضل على «محجوز»
        // والمريض واقف قدامه.
        patchExisting(BOOKING_BRIEF, id, mapOf(
            "status" to status,
            "cancelKind" to cancelKind,
            "updatedAt" to Instant.now().toString()
        )) { }
        InstantPoll.ping("booking-status")
        return receipt
    }

    override fun deleteExpense(id: String): WriteReceipt {
        refuseWrite("مسح مصروف")
        val existed = expenseList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("expenses", id, WriteState.FAILED)
        val key = "expenses/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("expenses", id)
        clinic.collection("expenses").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("expenses", id, queuedRev) }
            .addOnFailureListener { e ->
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                // المسح فشل (ومش رفض نهائي) → بيتسجل في الطابور، مش بيختفي: السجل
                // كان بيرجع في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("expenses", id, uid)
                Outbox.schedule()
                lastError = "حذف مصروف $id فشل: ${e.message}"
            }
        return WriteReceipt("expenses", id, writeState("expenses", id))
    }

    override fun expenseCats(): List<String> = expenseCatsCache

    /**
     * كتابة أنواع المصروفات على مستند العيادة — نفس `patchClinic({expenseCats})` في
     * الصفحة: حقل واحد على `clinics/main2`، فبيوصل لكل الأجهزة زي باقي الإعدادات.
     */
    private fun writeExpenseCats(list: List<String>, action: String): WriteReceipt {
        refuseWrite(action)
        expenseCatsCache = list
        val key = "clinic/expenseCats"
        writeStates[key] = WriteState.QUEUED
        clinic.set(mapOf("expenseCats" to list), com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED }
            .addOnFailureListener { e ->
                // رفض نهائي = FAILED، مش QUEUED أبدي على كتابة مالهاش طابور.
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                lastError = "$action فشل: ${e.message}"
            }
        return WriteReceipt("clinic", "expenseCats", writeState("clinic", "expenseCats"))
    }

    override fun addExpenseCat(name: String): WriteReceipt {
        val clean = name.trim()
        if (clean.isBlank()) return WriteReceipt("clinic", "expenseCats", WriteState.FAILED)
        if (expenseCatsCache.any { it == clean }) return WriteReceipt("clinic", "expenseCats", WriteState.ACKED)
        return writeExpenseCats(expenseCatsCache + clean, "إضافة نوع مصروف")
    }

    override fun removeExpenseCat(name: String): WriteReceipt {
        val clean = name.trim()
        if (expenseCatsCache.none { it == clean }) return WriteReceipt("clinic", "expenseCats", WriteState.ACKED)
        return writeExpenseCats(expenseCatsCache.filter { it != clean }, "شيل نوع مصروف")
    }

    override fun addExpense(e: Expense): WriteReceipt {
        refuseWrite("تسجيل مصروف")
        expenseList.removeAll { it.id == e.id }
        expenseList.add(e)
        return write("expenses", e.id, mapOf(
            "category" to e.type, "amount" to e.amount, "date" to dayOf(e.at),
            "note" to e.note, "createdAt" to e.at.toString(),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
    }

    override fun addBooking(b: Booking) {
        refuseWrite("حجز جديد")
        bookingList.removeAll { it.id == b.id }
        bookingList.add(b)
        val now = Instant.now()
        val phone = patient(b.patientId)?.phone ?: ""
        write("bookings", b.id, bookingFields(b, phone, hhmm(b.at), uid, now))
        // **النسخة اللي بلا فلوس بتتكتب مع كل حجز، في نفس اللحظة.** لو اتكتبت بعدين
        // (أو من الصفحة بس)، فيه وقت بيبقى فيه حجز بلا brief — والمساعد على الشاشة
        // اللي بتقرا الـbrief بس بيشوف طابور ناقص من غير ما يعرف ليه.
        write(BOOKING_BRIEF, b.id, bookingBriefFields(b, phone, hhmm(b.at), now))
        InstantPoll.ping(
            "booking-new",
            InstantPollEvent.booking(
                id = b.id,
                at = now.toString(),
                by = uid,
                patient = patient(b.patientId)?.name ?: b.patientName,
                service = b.serviceName,
                amount = b.price,
                time = hhmm(b.at)
            )
        )
    }

    /**
     * تعديل حجز: نفس حقول التعديل بس، و`createdAt` مابيتكتبش عشان التعديل مايمسحش
     * تاريخ إنشاء الحجز. الـ`set(merge)` بيسيب أي حقل تاني في المستند (زي `items`)
     * زي ما هو، فالتعديل مش بيمسح حاجة الصفحة كتبتها.
     */
    override fun updateBooking(b: Booking): WriteReceipt {
        refuseWrite("تعديل حجز")
        val idx = bookingList.indexOfFirst { it.id == b.id }
        if (idx < 0) return WriteReceipt("bookings", b.id, WriteState.FAILED)
        bookingList[idx] = b
        // البنود بتتكتب مع السعر: الصفحة بتحسب إجمالي الحجز من `items` (recGross)، فسعر
        // اتغيّر هنا و`items` فضلت زي ما هي = الحجز بيتحسب عليها بمبلغ تاني خالص.
        val gross = if (b.serviceGross > 0.0) b.serviceGross else b.price + b.discount
        val receipt = patchExisting("bookings", b.id, mapOf(
            "patientId" to b.patientId, "patientName" to b.patientName,
            "date" to b.date.toString(), "time" to hhmm(b.at), "at" to b.at.toString(),
            "price" to b.price, "serviceName" to b.serviceName, "serviceId" to b.serviceId,
        // علامة صريحة في الداتا: صفر مخفي (المساعد) مش صفر حقيقي.
        "pricePending" to b.pricePending,
            "discount" to b.discount,
            "serviceGross" to gross,
            "items" to listOf(
                mapOf("serviceId" to b.serviceId, "name" to b.serviceName, "price" to gross, "qty" to 1)
            ),
            "notes" to b.note, "phone" to (patient(b.patientId)?.phone ?: ""),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { bookingList.removeAll { it.id == b.id } }
        // نفس الحقول بلا فلوس في نسخة المساعد.
        patchExisting(BOOKING_BRIEF, b.id, mapOf(
            "patientId" to b.patientId, "patientName" to b.patientName,
            "date" to b.date.toString(), "time" to hhmm(b.at), "at" to b.at.toString(),
            "serviceName" to b.serviceName, "serviceId" to b.serviceId,
            "notes" to b.note, "phone" to (patient(b.patientId)?.phone ?: ""),
            "updatedAt" to Instant.now().toString()
        )) { }
        InstantPoll.ping("booking-edit")
        return receipt
    }

    /**
     * تعديل حجز من غير صلاحية «الحسابات» — **الفلوس مابتتلمسش**.
     *
     * المساعد بياخد الحجز من `BOOKING_BRIEF` اللي مافيهوش فلوس، فـ`price` عنده صفر؛ ولو
     * التعديل كتب السعر، مستند الحجز الحقيقي كان بيبقى بـ`price = 0` والحجز يتلغي من حساب
     * المريض (والدين يطلع غلط). عشان كده الحفظ ده **مايبعتش** `price` ولا `discount` ولا
     * `serviceGross` ولا `items`: الـ`patch` بيسيب اللي في المستند زي ما هو، ودي نفس فكرة
     * `rollBooking` اللي بيكتب الحقول اللي اتغيرت بس.
     *
     * والـbrief بيتكتب زي أي تعديل: المساعد التاني لازم يشوف الاسم والميعاد الجديد.
     */
    override fun updateBookingKeepingMoney(b: Booking): WriteReceipt {
        refuseWrite("تعديل حجز")
        val idx = bookingList.indexOfFirst { it.id == b.id }
        if (idx < 0) return WriteReceipt("bookings", b.id, WriteState.FAILED)
        bookingList[idx] = b
        val receipt = patchExisting("bookings", b.id, mapOf(
            "patientId" to b.patientId, "patientName" to b.patientName,
            "date" to b.date.toString(), "time" to hhmm(b.at), "at" to b.at.toString(),
            "serviceName" to b.serviceName, "serviceId" to b.serviceId,
            "notes" to b.note, "phone" to (patient(b.patientId)?.phone ?: ""),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { bookingList.removeAll { it.id == b.id } }
        patchExisting(BOOKING_BRIEF, b.id, mapOf(
            "patientId" to b.patientId, "patientName" to b.patientName,
            "date" to b.date.toString(), "time" to hhmm(b.at), "at" to b.at.toString(),
            "serviceName" to b.serviceName, "serviceId" to b.serviceId,
            "notes" to b.note, "phone" to (patient(b.patientId)?.phone ?: ""),
            "updatedAt" to Instant.now().toString()
        )) { }
        InstantPoll.ping("booking-edit")
        return receipt
    }

    /**
     * سعر الحجز بعد «خلص» — الحقول التلاتة بس: `price` و`discount` و`serviceGross`.
     *
     * الصفحة بتكتب السعر النهائي على الحجز وقت الحساب (`app.js:7655`)، والتطبيق كان
     * بيسيبه زي ما هو: حجز متابعة بـ٠ بيتحاسب ٩٠٠ والكارت بيفضل يقول ٠ (٢/١).
     * [updateBooking] مابينفعش هنا — بيكتب `items` من خدمة واحدة ويمسح بنود الصفحة.
     */
    override fun settleBookingMoney(id: String, price: Double, discount: Double, gross: Double): WriteReceipt {
        refuseWrite("تسجيل سعر حجز")
        val idx = bookingList.indexOfFirst { it.id == id }
        if (idx < 0) return WriteReceipt("bookings", id, WriteState.FAILED)
        bookingList[idx] = bookingList[idx].copy(
            price = price, discount = discount, serviceGross = gross, pricePending = false
        )
        val receipt = patchExisting("bookings", id, mapOf(
            "price" to price, "discount" to discount, "serviceGross" to gross,
            // السعر بقى معروف: علامة «السعر لسه» كانت بتفضل على الحجز بعد الحساب، والكارت
            // بيفضل يخبّي الرقم اللي لسه اتكتب.
            "pricePending" to false,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { bookingList.removeAll { it.id == id } }
        InstantPoll.ping("booking-settle")
        return receipt
    }

    /**
     * نقل حجز للنهاردة (rollover) — **الحقول اللي النقل بيغيّرها بس**.
     *
     * ليه مش [addBooking]: الكتابة الكاملة بتبعت المستند كله، فأي دفعة أو تعديل حد
     * تاني كتبه على نفس الحجز في نفس اللحظة بيتمسح. والـrollover بيلف كل يوم لوحده،
     * فده مش احتمال نادر — ده مسح صامت لفلوس بيتكرر كل ليلة.
     */
    override fun rollBooking(b: Booking): WriteReceipt {
        refuseWrite("نقل حجز")
        val idx = bookingList.indexOfFirst { it.id == b.id }
        if (idx < 0) return WriteReceipt("bookings", b.id, WriteState.FAILED)
        val before = bookingList[idx]
        bookingList[idx] = b
        return rollGuarded(
            collection = "bookings",
            id = b.id,
            ping = "rollover-booking",
            decide = { snap ->
                bookingRollFields(
                    storedDate = localDate(snap.getString("date") ?: ""),
                    storedOrigDate = localDate(snap.getString("origDate") ?: ""),
                    storedRollCount = (snap.get("rollCount") as? Number)?.toInt() ?: 0,
                    storedStatus = snap.getString("status"),
                    today = b.date,
                    at = Instant.now()
                )?.plus(
                    mapOf("updatedBy" to uid, "updatedAt" to Instant.now().toString())
                )
            },
            onCloudState = { snap ->
                // جهاز تاني سبقنا: المرآة بتاخد اللي في السحابة، مش تخمين الجهاز.
                val i = bookingList.indexOfFirst { it.id == b.id }
                if (i >= 0) {
                    val cur = bookingList[i]
                    bookingList[i] = cur.copy(
                        date = localDate(snap.getString("date") ?: "") ?: cur.date,
                        origDate = localDate(snap.getString("origDate") ?: "") ?: cur.origDate,
                        rollFrom = localDate(snap.getString("rollFrom") ?: "") ?: cur.rollFrom,
                        rollCount = (snap.get("rollCount") as? Number)?.toInt() ?: cur.rollCount,
                        rolledAt = instant(snap.getString("rolledAt") ?: "") ?: cur.rolledAt
                    )
                }
            },
            onWrote = {
                // نسخة المساعد بلا فلوس: الاسم والميعاد بس، زي الأول بالحرف.
                val moved = bookingList.firstOrNull { it.id == b.id } ?: b
                patchExisting(BOOKING_BRIEF, b.id, mapOf(
                    "date" to moved.date.toString(),
                    "time" to hhmm(moved.at), "at" to moved.at.toString(),
                    "origDate" to (moved.origDate?.toString() ?: ""),
                    "rollFrom" to (moved.rollFrom?.toString() ?: ""),
                    "updatedAt" to Instant.now().toString()
                )) { }
            },
            onMissing = { bookingList.removeAll { it.id == b.id } },
            onFail = { bookingList[idx] = before }
        )
    }

    /**
     * نقل متابعة للنهاردة — نفس سبب [rollBooking]: الكتابة الكاملة (`addFollowUp`)
     * بتبعت المستند كله فبتمسح أي تعديل حد تاني كتبه على المتابعة. هنا الحقول الخمسة بس.
     */
    override fun rollFollowUp(f: FollowUp): WriteReceipt {
        refuseWrite("نقل متابعة")
        val idx = followUpList.indexOfFirst { it.id == f.id }
        if (idx < 0) return WriteReceipt("followups", f.id, WriteState.FAILED)
        val before = followUpList[idx]
        followUpList[idx] = f
        val zone = ZoneId.systemDefault()
        // اليوم اللي النقلة محسوبة له هو `f.due` — اللي `rolloverDue` حسبه من يوم الترحيل —
        // **مش** يوم مشتق من `rolledAt` في منطقة الجهاز. الاشتقاق التاني كان بيقسم النقلة
        // على يومين لما الوقت يبقى قريب من منتصف الليل: ١٢:٠٥ بالقاهرة = ٢٢:٠٥ UTC امبارح،
        // فجافا الهارنس (UTC) كانت بتقول «السحابة مش ورا» والمتابعة ماتتنقلش خالص
        // (`roll.two_devices.followup_date` = 2026-12-31). على تليفونه المنطقة قاهرة،
        // فالاشتقاق كان بيوافق اليوم بالغلط — يعني العيب كان مستخبي ورا التطابق ده.
        val at = f.rolledAt ?: Instant.now()
        val today = f.due
        return rollGuarded(
            collection = "followups",
            id = f.id,
            ping = "rollover-followup",
            decide = { snap ->
                followUpRollFields(
                    storedDue = localDate(snap.getString("date") ?: ""),
                    storedOrigDate = localDate(snap.getString("origDate") ?: ""),
                    storedRollCount = (snap.get("rollCount") as? Number)?.toInt() ?: 0,
                    storedRolledAt = instant(snap.getString("rolledAt") ?: ""),
                    storedDone = snap.getBoolean("done") == true,
                    storedCancelled = snap.getBoolean("cancelled") == true,
                    today = today,
                    at = at,
                    zone = zone
                )?.plus(
                    mapOf("updatedBy" to uid, "updatedAt" to Instant.now().toString())
                )
            },
            onCloudState = { snap ->
                val i = followUpList.indexOfFirst { it.id == f.id }
                if (i >= 0) {
                    val cur = followUpList[i]
                    followUpList[i] = cur.copy(
                        due = localDate(snap.getString("date") ?: "") ?: cur.due,
                        origDate = localDate(snap.getString("origDate") ?: "") ?: cur.origDate,
                        rollFrom = localDate(snap.getString("rollFrom") ?: "") ?: cur.rollFrom,
                        rollCount = (snap.get("rollCount") as? Number)?.toInt() ?: cur.rollCount,
                        rolledAt = instant(snap.getString("rolledAt") ?: "") ?: cur.rolledAt
                    )
                }
            },
            onMissing = { followUpList.removeAll { it.id == f.id } },
            onFail = { followUpList[idx] = before },
            onWrote = { }
        )
    }

    /**
     * كتابة نقل واحدة تحت حارس **قارن-ثم-اكتب**.
     *
     * الشكل: transaction بتقرا المستند، [decide] بيقول الحقول اللي تتكتب أو `null`،
     * والكتابة بتقع جوه نفس الـtransaction — فلو جهاز تاني كتب بين القراية والكتابة،
     * فايرستور بيعيد البلوك، و[decide] بيشوف اللي اتكتب ويطلّع `null`. يعني مفيش كتابة
     * بتعتمد على مرآة الجهاز وهي بتتكتب.
     *
     * **الفشل مايتحطّش في الطابور.** بند النقل في الطابور بيشيل تاريخ محسوب على مرآة
     * الجهاز، وده بالظبط اللي بيعمل القفزة؛ النقلة مش إدخال من الدكتور، فهي بتتحسب من
     * جديد من السحابة في الجولة الجاية (علامة «اترحّل النهاردة» بتتشال، والجولة كل ساعة).
     */
    private fun rollGuarded(
        collection: String,
        id: String,
        ping: String,
        decide: (DocumentSnapshot) -> Map<String, Any?>?,
        onCloudState: (DocumentSnapshot) -> Unit,
        onMissing: () -> Unit,
        onFail: () -> Unit,
        // بعد النجاح: نسخة المساعد للحجز، ومفيش للمتابعة.
        onWrote: () -> Unit
    ): WriteReceipt {
        val key = "$collection/$id"
        pendingWrites.add(key)
        writeStates[key] = WriteState.QUEUED
        val queuedRev = Outbox.revOf(collection, id)
        val ref = clinic.collection(collection).document(id)
        var seen: DocumentSnapshot? = null
        db.runTransaction { tx ->
            val snap = tx.get(ref)
            seen = snap
            when {
                !snap.exists() ->
                    // الإنشاء نفسه لسه في الطابور: تاريخه بيتكتب مع الإنشاء.
                    if (Outbox.pendingIds(collection).contains(id)) RollOutcome.PENDING_CREATE
                    else RollOutcome.MISSING
                else -> {
                    val fields = decide(snap)
                    if (fields == null) RollOutcome.ALREADY
                    else {
                        @Suppress("UNCHECKED_CAST")
                        tx.update(ref, fields.filterValues { it != null } as Map<String, Any>)
                        RollOutcome.WROTE
                    }
                }
            }
        }
            .addOnSuccessListener { outcome ->
                pendingWrites.remove(key)
                when (outcome) {
                    RollOutcome.WROTE -> {
                        writeStates[key] = WriteState.ACKED
                        if (queuedRev >= 0) Outbox.removeIfUnchanged(collection, id, queuedRev)
                        onWrote()
                        InstantPoll.ping(ping)
                    }
                    RollOutcome.ALREADY -> {
                        // النقلة حصلت خلاص — على الجهاز ده أو على غيره. المرآة بتتظبط على
                        // اللي في السحابة عشان الشاشة ماتفضلش تقول تاريخ تاني.
                        seen?.let(onCloudState)
                        writeStates[key] = WriteState.ACKED
                        InstantPoll.ping(ping)
                    }
                    RollOutcome.PENDING_CREATE -> {
                        // مفيش كتابة: الإنشاء لسه مابعتش، والنقلة بتتحسب من جديد بعد ما يوصل.
                        onFail()
                        writeStates[key] = WriteState.QUEUED
                        appContext?.let { RolloverSchedule.clearDone(it) }
                    }
                    RollOutcome.MISSING -> {
                        writeStates[key] = WriteState.FAILED
                        lastError = "$collection/$id مش موجود في السحابة — اتشال من الشاشة"
                        onMissing()
                    }
                }
            }
            .addOnFailureListener { e ->
                pendingWrites.remove(key)
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.FAILED
                lastError = "نقل $collection/$id فشل — الجولة الجاية بتحسب من السحابة: ${e.message}"
                onFail()
                // الفشل مايتحطّش في الطابور (تاريخ محسوب على المرآة = القفزة نفسها)،
                // فبدله بنشيل علامة «اترحّل النهاردة» عشان الجولة الجاية تعيد.
                appContext?.let { RolloverSchedule.clearDone(it) }
            }
        return WriteReceipt(collection, id, writeState(collection, id))
    }

    /**
     * المرآة بتتحدث **بالاستبدال بالمعرّف**، مش بالإضافة. إعادة المحاولة بتبعت نفس
     * المعرّف، فالإضافة العمياء كانت بتخلي الدفعة تظهر مرتين على الشاشة ومستند واحد في السحابة.
     */
    override fun addPayment(p: Payment): WriteReceipt {
        refuseWrite("تسجيل دفعة")
        // نفس البوابة اللي في النسخة التجريبية: مبلغ مش صالح أو دفعة مكررة مابتتكتبش.
        paymentRefusal(p)?.let { cause ->
            lastError = "دفعة مرفوضة: $cause"
            return WriteReceipt("payments", p.id, WriteState.FAILED)
        }
        paymentList.removeAll { it.id == p.id }
        paymentList.add(p)
        val receipt = writePaymentGuarded(p.id, mapOf(
            "patientId" to p.patientId, "amount" to p.amount, "method" to p.method.label,
            // `date` يوم بس «YYYY-MM-DD»: الصفحة بتفلتر نصياً `d >= from && d <= to`،
            // فأي وقت جوه النص بيخلي الدفعة مستحيلة الظهور في نفس يومها.
            "date" to dayOf(p.at), "createdAt" to p.at.toString(),
            "visitId" to p.visitId,
            "by" to p.recordedBy, "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
        InstantPoll.ping(
            "payment-new",
            InstantPollEvent.payment(
                id = p.id,
                at = p.at.toString(),
                by = p.recordedBy,
                patient = patient(p.patientId)?.name ?: "",
                amount = p.amount,
                method = p.method.label
            )
        )
        return receipt
    }

    /**
     * تعديل دفعة في مكانها: `amount` و`method` بس، على نفس المستند.
     *
     * مش مسح وإعادة تسجيل: الإعادة بتدّي الدفعة `id` جديد و`date` بتاع النهارده،
     * فبتنقل فلوس من يوم ليوم وبتفكّ `visitId` بتاع الزيارة. `patchExisting`
     * بيكتب الحقول المذكورة بس، فالباقي (date, createdAt, visitId, by) مايتلمسش.
     * و`editedAt`/`editedBy` بيسيبوا أثر إن الرقم اتغيّر ومين غيّره.
     */
    override fun editPayment(id: String, amount: Double, method: PayMethod): WriteReceipt {
        refuseWrite("تعديل دفعة")
        val idx = paymentList.indexOfFirst { it.id == id }
        if (idx < 0) {
            lastError = "دفعة $id مش موجودة"
            return WriteReceipt("payments", id, WriteState.FAILED)
        }
        if (amount <= 0) {
            lastError = "دفعة مرفوضة: المبلغ لازم يكون أكبر من صفر"
            return WriteReceipt("payments", id, WriteState.FAILED)
        }
        val old = paymentList[idx]
        val now = Instant.now()
        paymentList[idx] = old.copy(amount = amount, method = method, editedAt = now)
        val receipt = patchExisting("payments", id, mapOf(
            "amount" to amount, "method" to method.label,
            "editedAt" to now.toString(), "editedBy" to uid,
            "updatedBy" to uid, "updatedAt" to now.toString()
        )) { paymentList[idx] = old }
        InstantPoll.ping("payment-edit")
        return receipt
    }

    /**
     * إلغاء بقرار: الكتابة **patch** على حقول الإلغاء بس.
     *
     * ليه patch مش `addPayment`: مسار الدفعة بيمرّ على transaction بيقارن المبلغ،
     * والمبلغ هنا **مش بيتغيّر** — فلو مشينا من هناك، الـtransaction يقول «خلاص متسجلة»
     * وحقول الإلغاء ماتوصلش للسحابة أبدًا. والحقول اللي بتتكتب هنا مش مبلغ، فمفيش
     * التفاف على حارس التعارض.
     */
    override fun voidPayment(id: String, by: String): WriteReceipt {
        refuseWrite("إلغاء دفعة")
        val idx = paymentList.indexOfFirst { it.id == id }
        if (idx < 0) {
            lastError = "دفعة $id مش موجودة"
            return WriteReceipt("payments", id, WriteState.FAILED)
        }
        val old = paymentList[idx]
        val now = Instant.now()
        paymentList[idx] = old.copy(voidedAt = now, voidedBy = by)
        return patchExisting("payments", id, mapOf(
            "voidedAt" to now.toString(),
            "voidedBy" to by,
            "updatedBy" to uid, "updatedAt" to now.toString()
        )) { paymentList[idx] = old }
    }

    override fun deletePayment(id: String): WriteReceipt {
        refuseWrite("مسح دفعة")
        // قبل الشيل: بعد `removeAll` مفيش حاجة تقول اسم المريض ولا المبلغ.
        val gone = paymentList.firstOrNull { it.id == id }
        Audit.write(
            Audit.KIND_PAYMENT_DELETE,
            actor,
            targetId = id,
            targetName = patientList.firstOrNull { it.id == gone?.patientId }?.name.orEmpty(),
            // المبلغ في سطر السجل (جهاز المدير بس) — مش في نص الإشعار.
            note = gone?.let { Fmt.money(it.amount) }.orEmpty()
        )
        paymentList.removeAll { it.id == id }
        val key = "payments/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("payments", id)
        clinic.collection("payments").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("payments", id, queuedRev) }
            .addOnFailureListener { e ->
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                // المسح فشل (ومش رفض نهائي) → بيتسجل في الطابور، مش بيختفي: السجل
                // كان بيرجع في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("payments", id, uid)
                Outbox.schedule()
                lastError = "حذف دفعة $id فشل: ${e.message}"
            }
        InstantPoll.ping("payment-delete")
        return WriteReceipt("payments", id, writeState("payments", id))
    }

    override fun addVisit(v: Visit) {
        refuseWrite("تسجيل زيارة")
        visitList.removeAll { it.id == v.id }
        visitList.add(v)
        write("visits", v.id, mapOf(
            "patientId" to v.patientId, "price" to v.total, "discount" to v.discount,
            "date" to dayOf(v.at), "createdAt" to v.at.toString(),
            "bookingId" to v.bookingId,
            // `items` زي الصفحة بالحرف (SPEC 5.10): البنود قبل الخصم، و`price` الصافي.
            //
            // **زيارة بسعر صفر من غير «الحسابات»** (المراجع ١/١ ٦:٠٧ ص): القواعد
            // (`pricedFromList`) بتقبل الزيارة الصفرية بس لو `serviceId` فاضي
            // و`items[0].serviceId` فاضي كمان. قبل كده البند كان بيروح بـ`serviceId`
            // بتاع الخدمة، والسحابة كانت بترفض الزيارة كلها — يعني المساعد مايقدرش
            // يسجّل متابعة. الاسم والسعر بيفضلوا، اللي بيتشال هو معرّف الخدمة بس.
            "items" to v.services.map {
                val keepId = v.total > 0.0 || moneyAllowed()
                mapOf(
                    "serviceId" to (if (keepId) it.serviceId else ""),
                    "name" to it.name, "price" to it.price, "qty" to it.qty
                )
            },
            "followUp" to v.isFollowUp,
            // الفاكت اللي القاعدة بتتحقق منه بدل ما تخمّن سعر من `items[0]`:
            // الزيارة دي اتسعرت من القايمة بالحرف؟ الكاتب هو الوحيد اللي يعرف،
            // والفحص في `pricedFromList` في core. خدمتين بسعر القايمة = true.
            "pricedFromList" to pricedFromList(v, services()),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
    }

    /**
     * مسح حجز — نفس مسار `deleteBookingNow` في الصفحة (`app.js:3710-3730`):
     * الحجز بيتشال، والمتابعات اللي اتعملت منه بتتشال، لكن المتابعة اللي الحجز جاء منها
     * بترجع مستحقة زي ما كانت (بتاريخ الحجز، مش خلصت ومش متلغية، ومن غير رابط)،
     * والزيارة اللي اتسجلت منه بتفضل لأنها حساب — بيتشال منها رقم الحجز بس عشان
     * مايفضلش صف بيشاور على ممسوح. الدفعات مابتتلمسش خالص: الدفعة على المريض مش على الميعاد.
     */
    override fun deleteBooking(id: String): WriteReceipt {
        refuseWrite("مسح حجز")
        val b = bookingList.firstOrNull { it.id == id }
            ?: return WriteReceipt("bookings", id, WriteState.FAILED)
        // السجل **قبل** المسح: الحجز لما يتمسح مابيسيبش مستند يتشاف، وده المكان الوحيد
        // اللي المدير يعرف منه إنه اتمسح ومين مسحه. زي مسح ملف المريض بالحرف.
        Audit.write(
            Audit.KIND_BOOKING_DELETE,
            actor,
            targetId = id,
            targetName = patientList.firstOrNull { it.id == b.patientId }?.name.orEmpty()
        )
        // القاعدة نفسها في `core/BookingDelete.kt` — نفس الدالتين اللي `DemoRepo` بينادي عليهم،
        // عشان مسار المسح مايبقاش ليه نسختين يقدروا يختلفوا.
        val fromFollowUp = followUpToRestore(id, b.followUpId, followUpList)
        if (fromFollowUp != null) {
            val back = restoredFollowUp(fromFollowUp, b.date)
            followUpList[followUpList.indexOf(fromFollowUp)] = back
            patchExisting("followups", back.id, mapOf(
                "date" to back.due.toString(), "done" to false, "cancelled" to false,
                "bookingId" to "", "updatedBy" to uid, "updatedAt" to Instant.now().toString()
            )) { followUpList.removeAll { it.id == back.id } }
        } else {
            followUpList.filter { it.bookingId == id }.forEach { f ->
                followUpList.removeAll { it.id == f.id }
                val fk = "followups/${f.id}"
                writeStates[fk] = WriteState.QUEUED
                val queuedRevF = Outbox.revOf("followups", f.id)
                clinic.collection("followups").document(f.id).delete()
                    .addOnSuccessListener { writeStates[fk] = WriteState.ACKED; Outbox.removeIfUnchanged("followups", f.id, queuedRevF) }
                    .addOnFailureListener { e ->
                        if (refusedForGood(fk, e)) return@addOnFailureListener
                        writeStates[fk] = WriteState.QUEUED
                        // المسح كان بيضيع: الشاشة قالت «اتمسح» والسحابة لسه فيها السجل.
                        Outbox.enqueueDelete("followups", f.id, uid)
                        Outbox.schedule()
                        lastError = "حذف متابعة ${f.id} فشل — اتسجل في الطابور: ${e.message}"
                    }
            }
        }
        visitList.filter { it.bookingId == id }.forEach { v ->
            visitList[visitList.indexOf(v)] = v.copy(bookingId = "")
            patchExisting("visits", v.id, mapOf(
                "bookingId" to "", "updatedBy" to uid, "updatedAt" to Instant.now().toString()
            )) { visitList.removeAll { it.id == v.id } }
        }
        bookingList.removeAll { it.id == id }
        val key = "bookings/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("bookings", id)
        clinic.collection("bookings").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("bookings", id, queuedRev) }
            .addOnFailureListener { e ->
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                // المسح فشل (ومش رفض نهائي) → بيتسجل في الطابور، مش بيختفي: السجل
                // كان بيرجع في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("bookings", id, uid)
                Outbox.schedule()
                lastError = "حذف حجز $id فشل: ${e.message}"
            }
        // نسخة المساعد بتتمسح مع الحجز: مستند brief بلا حجز = صف شبح في طابوره.
        run {
            val bkey = "$BOOKING_BRIEF/$id"
            writeStates[bkey] = WriteState.QUEUED
            val briefRev = Outbox.revOf(BOOKING_BRIEF, id)
            clinic.collection(BOOKING_BRIEF).document(id).delete()
                .addOnSuccessListener {
                    writeStates[bkey] = WriteState.ACKED
                    Outbox.removeIfUnchanged(BOOKING_BRIEF, id, briefRev)
                }
                .addOnFailureListener { e ->
                    if (refusedForGood(bkey, e)) return@addOnFailureListener
                    writeStates[bkey] = WriteState.QUEUED
                    Outbox.enqueueDelete(BOOKING_BRIEF, id, uid)
                    Outbox.schedule()
                }
        }
        InstantPoll.ping("booking-delete")
        return WriteReceipt("bookings", id, writeState("bookings", id))
    }

    /**
     * خصم على حساب المريض. الحقول نفس اللي الصفحة بتكتبها في `discounts`:
     * `{patientId, amount, date, note}` مع `createdAt`. `date` يوم بس «YYYY-MM-DD»
     * لأن فلتر الفترة في الصفحة بيقارن النص `d.date >= from`.
     */
    override fun addDiscount(d: Discount): WriteReceipt {
        refuseWrite("تسجيل خصم")
        val created = d.createdAt.ifBlank { Instant.now().toString() }
        val day = d.date.ifBlank { dayOf(Instant.now()) }
        discountList.removeAll { it.id == d.id }
        discountList.add(DiscountRec(d.id, d.patientId, d.amount, day, d.note, created))
        val receipt = write("discounts", d.id, mapOf(
            "patientId" to d.patientId, "amount" to d.amount,
            "date" to day, "note" to d.note, "createdAt" to created,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
        InstantPoll.ping("discount-new")
        return receipt
    }

    /**
     * تعديل مبلغ خصم في مكانه: amount بس على نفس المستند، مع أثر التعديل.
     * المسح وإعادة التسجيل بيدّي الخصم id جديد ويحرّك date/createdAt،
     * فالسطر بيفضل مكانه في الكشف.
     */
    override fun editDiscount(id: String, amount: Double): WriteReceipt {
        refuseWrite("تعديل خصم")
        val idx = discountList.indexOfFirst { it.id == id }
        if (idx < 0) {
            lastError = "خصم $id مش موجود"
            return WriteReceipt("discounts", id, WriteState.FAILED)
        }
        if (amount <= 0) {
            lastError = "خصم مرفوض: المبلغ لازم يكون أكبر من صفر"
            return WriteReceipt("discounts", id, WriteState.FAILED)
        }
        val old = discountList[idx]
        val now = Instant.now()
        discountList[idx] = old.copy(amount = amount)
        val receipt = patchExisting("discounts", id, mapOf(
            "amount" to amount,
            "editedAt" to now.toString(), "editedBy" to uid,
            "updatedBy" to uid, "updatedAt" to now.toString()
        )) { discountList[idx] = old }
        InstantPoll.ping("discount-edit")
        return receipt
    }

    override fun deleteDiscount(id: String): WriteReceipt {
        refuseWrite("مسح خصم")
        discountList.removeAll { it.id == id }
        val key = "discounts/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("discounts", id)
        clinic.collection("discounts").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("discounts", id, queuedRev) }
            .addOnFailureListener { e ->
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                // المسح فشل (ومش رفض نهائي) → بيتسجل في الطابور، مش بيختفي: السجل
                // كان بيرجع في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("discounts", id, uid)
                Outbox.schedule()
                lastError = "حذف خصم $id فشل: ${e.message}"
            }
        InstantPoll.ping("discount-delete")
        return WriteReceipt("discounts", id, writeState("discounts", id))
    }

    /**
     * متابعة. الحقول زي مجموعة `followups` عند الصفحة:
     * `{patientId, date, note, everyDays, done, cancelled}` — و`patientName` كمان عشان
     * شاشة المتابعات في التطبيق بتقراه من السجل نفسه.
     */
    override fun addFollowUp(f: FollowUp): WriteReceipt {
        refuseWrite("تسجيل متابعة")
        // التكرار بقى مالوش وجود من ٢٨/١٢: «الميعاد الجاي هو اللي يحدده بإيده كل مرة»،
        // والصفحة بعد باتشها مابقتش تقرا `everyDays` ولا بتكتبه. فالصفر بيتكتب زي ما هو.
        // (التحويل القديم لـ٢ كان عشان `Number(f.everyDays) || 2` في الصفحة اللايف؛ الصفحة
        // اللي فيها `|| 2` لسه هي اللايف لحد ما تنشر، فمينفعش التطبيق يطلع قبلها.)
        val repeated = f
        // وقت القفل بيتكتب مع القفل: من غيره عدّاد التأخير مابيعرفش يبدأ من يوم القفل (SPEC 5.6).
        val stamped = if ((repeated.done || repeated.cancelled) && repeated.closedAt.isBlank()) repeated.copy(closedAt = Instant.now().toString()) else repeated
        // موجود قبل كده = تعديل على مستند قايم (تمرير متابعة، قفل) → `update()`.
        // جديد = إنشاء. الفرق مهم: التعديل على مستند اتمسح من الصفحة مايعملوش سجل جديد.
        val existed = followUpList.any { it.id == stamped.id }
        followUpList.removeAll { it.id == stamped.id }
        followUpList.add(stamped)
        val f = stamped
        val fuFields = mapOf(
            "patientId" to f.patientId, "patientName" to f.patientName,
            "date" to f.due.toString(), "note" to f.note,
            "everyDays" to f.everyDays, "done" to f.done, "cancelled" to f.cancelled,
            "missedCount" to f.missedCount, "rollCount" to f.rollCount,
            "origDate" to (f.origDate?.toString() ?: ""),
            "rollFrom" to (f.rollFrom?.toString() ?: ""),
            "rolledAt" to (f.rolledAt?.toString() ?: ""),
            "bookingId" to f.bookingId, "closedAt" to f.closedAt,
            // نفس الحقلين اللي الصفحة بتكتبهم مع «حضر» و«لم يحضر» (`app.js:5213`، 5242).
            // من غيرهم المتابعة اللي حضرت من التطبيق مش بتتعدّ في تقرير الصفحة أصلًا.
            "lastAction" to f.lastAction,
            "lastActionAt" to (f.lastActionAt?.toString() ?: ""),
            // نفس الحقلين اللي الصفحة بتكتبهم مع الغياب (`app.js:5245`). من غير
            // `missedOn` الصفحة مابتقدرش تعرض «رجّعه النهاردة» لغياب اتسجل من التطبيق.
            "missedOn" to (f.missedOn?.toString() ?: ""),
            "prevDate" to (f.prevDate?.toString() ?: ""),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )
        return if (existed) patchExisting("followups", f.id, fuFields) { followUpList.removeAll { it.id == f.id } }
        else write("followups", f.id, fuFields)
    }

    /**
     * «تعديل الفلوس»: استبدال بالمعرّف، مش إضافة. الإضافة كانت بتعمل خصم مزدوج
     * وتزحزح كل «الرصيد بعدها». مفيش زيارة بالمعرّف = فشل صريح.
     */
    override fun setVisitPrice(visitId: String, price: Double, discount: Double): WriteReceipt {
        refuseWrite("تعديل فلوس زيارة")
        val idx = visitList.indexOfFirst { it.id == visitId }
        if (idx < 0) return WriteReceipt("visits", visitId, WriteState.FAILED)
        val updated = reprice(visitList[idx], price, discount)
        visitList[idx] = updated
        return patchExisting("visits", visitId, mapOf(
            // الخصم اللي `reprice` حسبه، مش الرقم اللي اتقال في الحوار: السعر المخزّن
            // هو الصافي، فالخصم لازم يفضل = البنود − السعر وإلا المستند بيقول رقمين.
            "price" to updated.total, "discount" to updated.discount,
            // البنود بتتكتب كمان: المبلغ الجديد ممكن يزوّد على أول بند، و`items` هو
            // اللي بيخلي مجموع العمود = الكارت.
            "items" to updated.services.map {
                mapOf("serviceId" to it.serviceId, "name" to it.name, "price" to it.price, "qty" to it.qty)
            },
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { visitList.removeAll { it.id == visitId } }
    }

    // ---------- المستلزمات والاستورات ----------

    override fun stores(): List<Store> = storeList.toList()

    override fun storePaysOf(storeId: String): List<StorePay> =
        storePayList.filter { it.storeId == storeId }.sortedBy { it.at }

    override fun allStorePays(): List<StorePay> = storePayList.toList()

    /**
     * قراءة الاستورات ودفعاتها — مرة واحدة عند فتح شاشة المستلزمات.
     * مش جزء من `loadAll`: التطبيق بيفتح على الرئيسية، وسحب مجموعتين زيادة مع كل فتحة
     * بياكل من حصة فايربيز اليومية من غير ما حد يطلب.
     */
    override fun loadStores(onDone: (Boolean) -> Unit) {
        var left = 2
        var ok = true
        val done: (Boolean) -> Unit = { one ->
            if (!one) ok = false
            left--
            if (left == 0) onDone(ok)
        }
        // نفس مسار `fill`: السحابة الأول وبعدها اللي في الطابور. الاستورات ودفعاتها
        // مش جزء من `loadAll` (بتتقري عند فتح شاشتها)، فمن غير السطرين دول دفعة استور
        // اتسجلت والشبكة واقعة كانت تختفي بعد إعادة التشغيل وهي لسه في الطابور.
        clinic.collection("stores").get()
            .addOnSuccessListener { snap -> fill("stores", snap.documents, snap.metadata.isFromCache); done(true) }
            .addOnFailureListener { e ->
                lastError = "قراءة الاستورات فشلت: ${e.message}"
                overlayPending("stores")
                done(false)
            }
        clinic.collection("storePays").get()
            .addOnSuccessListener { snap -> fill("storePays", snap.documents, snap.metadata.isFromCache); done(true) }
            .addOnFailureListener { e ->
                lastError = "قراءة دفعات الاستورات فشلت: ${e.message}"
                overlayPending("storePays")
                done(false)
            }
    }

    override fun addStore(s: Store): WriteReceipt {
        refuseWrite("إضافة استور")
        storeList.removeAll { it.id == s.id }
        storeList.add(s)
        return write("stores", s.id, mapOf(
            "name" to s.name, "phone" to s.phone, "opening" to s.opening,
            "createdAt" to Instant.now().toString(),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
    }

    /**
     * مصروف على حساب الاستور — بيضاف لمصفوفة `buys` على مستند الاستور.
     *
     * **مش مصروف في «المصروفات»**: الدفعة هي الفلوس الخارجة، والمصروف ده اللي اتأخر على
     * الدكتور. الكتابة على `stores` مسموحة لمن عنده صلاحية المصروفات، فمفيش مجموعة
     * جديدة ومفيش لمس لـ`firestore.rules`.
     */
    override fun addStoreBuy(storeId: String, amount: Double, date: String): WriteReceipt {
        refuseWrite("تسجيل مصروف استور")
        val store = storeList.firstOrNull { it.id == storeId }
            ?: return WriteReceipt("stores", storeId, WriteState.FAILED)
        if (amount <= 0.0) return WriteReceipt("stores", storeId, WriteState.FAILED)
        val at = runCatching { Instant.parse(date) }.getOrNull() ?: Instant.now()
        val buy = StoreBuy("buy-" + System.currentTimeMillis(), amount, at)
        val updated = Store(store.id, store.name, store.phone, store.opening, store.buys + buy)
        storeList.removeAll { it.id == storeId }
        storeList.add(updated)
        return write("stores", storeId, mapOf(
            "name" to updated.name, "phone" to updated.phone, "opening" to updated.opening,
            "buys" to updated.buys.map {
                mapOf("id" to it.id, "amount" to it.amount, "date" to it.at.toString())
            },
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        ))
    }

    /**
     * دفعة استور = مصروف مربوط بيها. نفس `addStorePay` عند الصفحة (app.js 4633):
     * `storePays` + `expenses` بتصنيف «خامات ومستلزمات»، وبعدها `expenseId` على الدفعة.
     */
    override fun addStorePay(
        storeId: String,
        amount: Double,
        date: String,
        note: String,
        attemptId: String
    ): WriteReceipt {
        refuseWrite("تسجيل دفعة استور")
        val store = storeList.firstOrNull { it.id == storeId }
            ?: return WriteReceipt("storePays", "", WriteState.FAILED)
        if (amount <= 0.0) return WriteReceipt("storePays", "", WriteState.FAILED)
        val now = Instant.now()
        val day = date.ifBlank { dayOf(now) }
        // المعرّف من المحاولة لما تيجي: نفس المحاولة بتكتب نفس المستند، ومصروفها معاها.
        // من غيرها المعرّف كان من الساعة — دوسة تانية بعد 100 مللي بتاخد رقم تاني.
        val payId = if (attemptId.isNotBlank()) attemptId else "sp-" + now.toEpochMilli()
        val expId = if (attemptId.isNotBlank()) "ex-" + attemptId else "ex-" + now.toEpochMilli()
        val expNote = "دفعة لاستور ${store.name}" + if (note.isNotBlank()) " — $note" else ""
        storePayList.add(StorePay(payId, storeId, amount, now, note, expId))
        expenseList.add(Expense(expId, SUPPLY_EXPENSE_CAT, amount, now, expNote))
        write("storePays", payId, mapOf(
            "storeId" to storeId, "amount" to amount, "date" to day, "note" to note,
            "createdAt" to now.toString(), "expenseId" to expId,
            "updatedBy" to uid, "updatedAt" to now.toString()
        ))
        write("expenses", expId, mapOf(
            "category" to SUPPLY_EXPENSE_CAT, "amount" to amount, "date" to day,
            "note" to expNote, "supplyPayId" to payId, "createdAt" to now.toString(),
            "updatedBy" to uid, "updatedAt" to now.toString()
        ))
        return WriteReceipt("storePays", payId, writeState("storePays", payId))
    }

    override fun deleteStorePay(id: String): WriteReceipt {
        refuseWrite("مسح دفعة استور")
        val pay = storePayList.firstOrNull { it.id == id }
            ?: return WriteReceipt("storePays", id, WriteState.FAILED)
        storePayList.removeAll { it.id == id }
        // المصروف بيمسح معاها. مصروف بيفضل بعد مسح الدفعة = مبلغ في حساباته اتدفعش.
        pay.expenseId?.let { exId ->
            expenseList.removeAll { it.id == exId }
            clinic.collection("expenses").document(exId).delete()
        }
        val key = "storePays/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("storePays", id)
        clinic.collection("storePays").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("storePays", id, queuedRev) }
            .addOnFailureListener { e ->
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                // المسح فشل (ومش رفض نهائي) → بيتسجل في الطابور، مش بيختفي: السجل
                // كان بيرجع في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("storePays", id, uid)
                Outbox.schedule()
                lastError = "حذف دفعة استور $id فشل: ${e.message}"
            }
        return WriteReceipt("storePays", id, writeState("storePays", id))
    }

    override fun markSupplyOrdered(itemId: String, at: Instant): WriteReceipt {
        refuseWrite("طلب مستلزمات")
        val idx = supplyList.indexOfFirst { it.id == itemId }
        if (idx < 0) return WriteReceipt("supplies", itemId, WriteState.FAILED)
        supplyList[idx] = supplyList[idx].copy(status = "ordered", orderedAt = at.toString())
        return patchExisting("supplies", itemId, mapOf(
            "status" to "ordered", "orderedAt" to at.toString(),
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { supplyList.removeAll { it.id == itemId } }
    }

    override fun saveSupply(s: Supply): WriteReceipt {
        refuseWrite("حفظ صنف مستلزمات")
        val idx = supplyList.indexOfFirst { it.id == s.id }
        if (idx >= 0) supplyList[idx] = s else supplyList.add(s)
        val supplyFields = mapOf(
            "name" to s.name, "qty" to s.qty, "minQty" to s.minQty, "storeId" to s.storeId,
            "status" to s.status, "orderedAt" to s.orderedAt, "note" to s.note,
            "movedFrom" to s.movedFrom, "movedAt" to s.movedAt,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )
        return if (idx >= 0) patchExisting("supplies", s.id, supplyFields) { supplyList.removeAll { it.id == s.id } }
        else write("supplies", s.id, supplyFields)
    }

    override fun deleteSupply(id: String): WriteReceipt {
        refuseWrite("مسح صنف مستلزمات")
        val existed = supplyList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("supplies", id, WriteState.FAILED)
        val key = "supplies/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("supplies", id)
        clinic.collection("supplies").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("supplies", id, queuedRev) }
            .addOnFailureListener { e ->
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                // المسح فشل (ومش رفض نهائي) → بيتسجل في الطابور، مش بيختفي: السجل
                // كان بيرجع في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("supplies", id, uid)
                Outbox.schedule()
                lastError = "حذف صنف $id فشل: ${e.message}"
            }
        return WriteReceipt("supplies", id, writeState("supplies", id))
    }

    override fun deleteStore(id: String): WriteReceipt {
        refuseWrite("مسح استور")
        val existed = storeList.removeAll { it.id == id }
        if (!existed) return WriteReceipt("stores", id, WriteState.FAILED)
        val key = "stores/$id"
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقه: لو كتابة أحدث دخلت الطابور في نفس
        // اللحظة، بتفضل مكانها بدل ما تتشال مع نجاح الكتابة القديمة.
        val queuedRev = Outbox.revOf("stores", id)
        clinic.collection("stores").document(id).delete()
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED; Outbox.removeIfUnchanged("stores", id, queuedRev) }
            .addOnFailureListener { e ->
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                // المسح فشل (ومش رفض نهائي) → بيتسجل في الطابور، مش بيختفي: السجل
                // كان بيرجع في أول تحميل بعد ما الشاشة قالت «اتمسح».
                Outbox.enqueueDelete("stores", id, uid)
                Outbox.schedule()
                lastError = "حذف استور $id فشل: ${e.message}"
            }
        return WriteReceipt("stores", id, writeState("stores", id))
    }

    override fun supplyTemplate(): String = supplyTemplateCache

    /**
     * حفظ نص رسالة المستلزمات على مستند العيادة — نفس `patchClinic({supplyTemplate})` عند
     * الصفحة (app.js:5665): حقل واحد، فبيوصل لكل الأجهزة، والاسم واحد فالصفحة والتطبيق
     * بيقروا نص بعض.
     */
    override fun saveSupplyTemplate(text: String): WriteReceipt {
        refuseWrite("حفظ نص رسالة المستلزمات")
        val clean = text.trim()
        supplyTemplateCache = clean
        val key = "clinic/supplyTemplate"
        writeStates[key] = WriteState.QUEUED
        clinic.set(mapOf("supplyTemplate" to clean), com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener { writeStates[key] = WriteState.ACKED }
            .addOnFailureListener { e ->
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                lastError = "حفظ نص رسالة المستلزمات فشل: ${e.message}"
            }
        return WriteReceipt("clinic", "supplyTemplate", writeState("clinic", "supplyTemplate"))
    }

    override fun setSupplyStore(itemId: String, storeId: String): WriteReceipt {
        refuseWrite("نقل مستلزمات")
        val idx = supplyList.indexOfFirst { it.id == itemId }
        if (idx < 0) return WriteReceipt("supplies", itemId, WriteState.FAILED)
        // النقل مش تغيير استور وبس: الحالة بترجع «مطلوب»، وتاريخ الإرسال بيتفضّى
        // (تاريخ قديم على صنف «مطلوب» بيتقرا غلط)، والاستور اللي اتساب بيتسجل.
        // الحكم كله في `SupplyMove` عشان المسارين مايفترقوش.
        val at = Instant.now().toString()
        val from = supplyList[idx].storeId
        supplyList[idx] = SupplyMove.applied(supplyList[idx], storeId, at)
        // `updatedBy` / `updatedAt` مع كل كتابة زي باقي المستودع — `patchExisting` مابيضيفهمش.
        val fields = SupplyMove.fields(storeId, from, at) + mapOf(
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )
        return patchExisting("supplies", itemId, fields) { supplyList.removeAll { it.id == itemId } }
    }

    override fun setSupplyStatus(itemId: String, status: String): WriteReceipt {
        refuseWrite("تغيير حالة مستلزم")
        val idx = supplyList.indexOfFirst { it.id == itemId }
        if (idx < 0) return WriteReceipt("supplies", itemId, WriteState.FAILED)
        supplyList[idx] = supplyList[idx].copy(status = status)
        return patchExisting("supplies", itemId, mapOf(
            "status" to status,
            "updatedBy" to uid, "updatedAt" to Instant.now().toString()
        )) { supplyList.removeAll { it.id == itemId } }
    }

    override fun deletePatient(id: String) {
        refuseWrite("مسح ملف مريض")
        // النبضة على النية: المسح نفسه async (قراية + دفعة)، والحدث اللي بيتنبّه عليه
        // هو الطلب. لو فشل، السجل بيدخل الطابور والمؤقت بيلقطه بعد كده.
        InstantPoll.ping("patient-delete")
        // سجل المسح **قبل** المسح. المريض لما يتمسح مابيسيبش مستند يتشاف، فده المكان
        // الوحيد اللي المدير يعرف منه مين مسح وأنهي ملف. بيتكتب قبل أي حاجة تتحرك،
        // ولو المسح نفسه فشل السجل بيفضل — إشعار عن مسح ماحصلش أهون من مسح بلا إشعار.
        // **كل مسح، مش مسح المساعد بس.** كان محروس على `role == ASSISTANT`، فمسح
        // الدكتور نفسه ماكانش بيتسجل — والدكتور طلب ٢٨/١٢ إنه يتسجل كمان. جهاز
        // الدكتور ما بيبلّغوش عن نفسه في [AuditFeed]، فالسطر بيفيد السجل مش الإشعار.
        Audit.write(
            Audit.KIND_DELETE,
            actor,
            targetId = id,
            targetName = patientList.firstOrNull { it.id == id }?.name.orEmpty()
        )
        // الـ ids من المرآة **قبل** ما تتشال: لو القراءة من السحابة فشلت (ومن غير نت
        // بتفشل دايمًا)، دي الوسيلة الوحيدة اللي نعرف بيها دفعاته وحجوزاته عشان
        // تتسجل في الطابور. قبل كده المسح كان بيقول FAILED ومايدخلش الطابور خالص:
        // المريض يختفي من الشاشة، ويفضل في السحابة بفلوسه، ويرجع في أول تحميل.
        val linkedIds: Map<String, List<String>> = mapOf(
            "bookings" to bookingList.filter { it.patientId == id }.map { it.id },
            "visits" to visitList.filter { it.patientId == id }.map { it.id },
            "payments" to paymentList.filter { it.patientId == id }.map { it.id },
            "discounts" to discountList.filter { it.patientId == id }.map { it.id },
            "prescriptions" to rxList.filter { it.patientId == id }.map { it.id },
            "followups" to followUpList.filter { it.patientId == id }.map { it.id }
        )
        patientList.removeAll { it.id == id }
        invalidatePatientIndex()
        visitList.removeAll { it.patientId == id }
        paymentList.removeAll { it.patientId == id }
        bookingList.removeAll { it.patientId == id }
        followUpList.removeAll { it.patientId == id }
        rxList.removeAll { it.patientId == id }
        // المسح الحقيقي: دفعة واحدة على المريض وكل مجموعاته المرتبطة — زي
        // `deletePatientFull` في الصفحة. قبل كده كان بيقول «اتمسح» وهو مابيمسحش
        // حاجة من السحابة، فالمريض بيرجع في أول تحميل.
        discountList.removeAll { it.patientId == id }
        val batch: WriteBatch = db.batch()
        val links = listOf("bookings", "visits", "payments", "discounts", "prescriptions", "followups")
        val key = "delete:$id"
        pendingWrites.add(key)
        writeStates["patients/$id"] = WriteState.QUEUED
        // نجيب مستندات المريض من كل مجموعة الأول، بعدين نمسحهم كلهم في دفعة واحدة
        var pending = links.size + 1
        var failure: String? = null
        var failureCause: Exception? = null
        fun done() {
            pending--
            if (pending > 0) return
            if (failure != null) {
                // رفض نهائي (صلاحيات/طلب غلط): مفيش معنى لتسجيله في الطابور، كان هيفضل
                // يتبعت للأبد والشاشة تقول «هيتنفّذ».
                val cause = failureCause
                if (cause != null && terminalRefusal(cause)) {
                    writeStates["patients/$id"] = WriteState.FAILED
                    lastError = "مسح ملف $id مرفوض من السيرفر (${refusalCode(cause)}) — مش هيتنفّذ"
                    pendingWrites.remove(key)
                    return
                }
                // القراءة نفسها فشلت (أغلب الوقت: مفيش نت). المسح بيتسجل في الطابور
                // وينفّذ لما الشبكة ترجع — نفس اللي بيعمله مسح الدفعة والحجز.
                lastError = failure
                pendingWrites.remove(key)
                queuePatientDeletes(id, linkedIds)
                return
            }
            batch.commit()
                .addOnSuccessListener {
                    pendingWrites.remove(key)
                    writeStates["patients/$id"] = WriteState.ACKED
                }
                .addOnFailureListener { e ->
                    pendingWrites.remove(key)
                    if (terminalRefusal(e)) {
                        writeStates["patients/$id"] = WriteState.FAILED
                        lastError = "مسح ملف $id مرفوض من السيرفر (${refusalCode(e)}) — مش هيتنفّذ"
                        return@addOnFailureListener
                    }
                    lastError = "مسح ملف $id فشل: ${e.message}"
                    queuePatientDeletes(id, linkedIds)
                }
        }
        clinic.collection("patients").document(id).get()
            .addOnSuccessListener { batch.delete(it.reference); done() }
            .addOnFailureListener { failure = "قراءة المريض فشلت: ${it.message}"; failureCause = it; done() }
        links.forEach { c ->
            clinic.collection(c).whereEqualTo("patientId", id).get()
                .addOnSuccessListener { snap -> snap.documents.forEach { batch.delete(it.reference) }; done() }
                .addOnFailureListener { e -> failure = "قراءة $c فشلت: ${e.message}"; failureCause = e; done() }
        }
    }

    /**
     * مسح مريض كامل بيتسجل في الطابور: المريض نفسه + كل سجل مرتبط بيه من المرآة.
     * الحالة QUEUED مش FAILED — «هيتنفّذ لما الشبكة ترجع» هي الحقيقة.
     */
    private fun queuePatientDeletes(id: String, linked: Map<String, List<String>>) {
        writeStates["patients/$id"] = WriteState.QUEUED
        Outbox.enqueueDelete("patients", id, uid)
        linked.forEach { (collection, ids) ->
            ids.forEach { childId -> Outbox.enqueueDelete(collection, childId, uid) }
        }
        Outbox.schedule()
    }

    /**
     * تعديل سجل **موجود**. `update()` بقصد مش `set(merge)`: `set` بيعمل المستند لو مش
     * موجود، فسجل اتمسح على الصفحة كان بيرجع من التطبيق كسجل ناقص (حالة بس، من غير
     * صاحبه ولا ميعاده ولا سعره). لو المستند مش موجود: السجل بيتشال من المرآة،
     * والنتيجة FAILED، ومابيتحطش في الطابور عشان مايتخلقش بعد شوية.
     */
    private fun patchExisting(collection: String, id: String, fields: Map<String, Any?>, onMissing: () -> Unit): WriteReceipt {
        refuseWrite("تعديل $collection/$id")
        val key = "$collection/$id"
        val clean = alertable(collection, fields.entries.filter { it.value != null }.associate { it.key to it.value!! })
        pendingWrites.add(key)
        writeStates[key] = WriteState.QUEUED
        // نسخة البند اللي بنكتب فوقها. لو كتابة أحدث دخلت الطابور قبل ما النجاح ده
        // يرجع، البند الجديد بيسب مكانه — مش بيتشال مع نسخة قديمة.
        val queuedRev = Outbox.revOf(collection, id)
        clinic.collection(collection).document(id).update(clean)
            .addOnSuccessListener {
                pendingWrites.remove(key)
                writeStates[key] = WriteState.ACKED
                // مفيش بند وقت الكتابة (queuedRev = -1)؟ أي بند يظهر بعد كده أحدث مننا،
                // فمابنمسحهوش. قبل كده الفرع ده كان بيمسح بلا شرط.
                if (queuedRev >= 0) Outbox.removeIfUnchanged(collection, id, queuedRev)
            }
            .addOnFailureListener { e ->
                pendingWrites.remove(key)
                val missing = e is com.google.firebase.firestore.FirebaseFirestoreException &&
                    e.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.NOT_FOUND
                if (missing && Outbox.pendingIds(collection).contains(id)) {
                    // مفيش مستند في السحابة لسه لأن إنشاءه نفسه في الطابور (اتعمل والتطبيق
                    // أوفلاين). التعديل بيتضم لبند الإنشاء — `Outbox.enqueue` بيدمج — فلما
                    // الطابور يمشي السجل بيتكتب كامل بحالته الجديدة، مش حالة على الفاضي.
                    writeStates[key] = WriteState.QUEUED
                    Outbox.enqueue(collection, id, clean, uid, patch = true)
                    Outbox.schedule()
                } else if (missing) {
                    writeStates[key] = WriteState.FAILED
                    lastError = "$collection/$id مش موجود في السحابة — اتشال من الشاشة"
                    onMissing()
                } else {
                    if (refusedForGood(key, e)) return@addOnFailureListener
                    writeStates[key] = WriteState.QUEUED
                    Outbox.enqueue(collection, id, clean, uid, patch = true)
                    Outbox.schedule()
                    lastError = "تعديل $collection/$id فشل — اتحفظ في الطابور: ${e.message}"
                }
            }
        return WriteReceipt(collection, id, writeState(collection, id))
    }

    /**
     * آخر تعارض دفعة اتكتب من المسار المباشر — للاختبارات وللشاشة.
     *
     * السجل الرسمي على القرص (`PaymentConflicts`)، وده نسخة الذاكرة عشان التست يقدر
     * يشوف اللي حصل من غير ما يقرا SharedPreferences.
     */
    @Volatile
    var lastConflict: PaymentConflict? = null
        private set

    /**
     * **كتابة الدفعة من المسار المباشر — بنفس حارس الطابور.**
     *
     * قبل كده `addPayment` كانت بتنادي `write()` = `set(merge)`: مفيش transaction،
     * فدفعتين على نفس المعرّف بمبلغين مختلفين كان التاني بيمسح الأول في صمت. الحارس
     * كان في `OutboxWorker` بس — يعني أونلاين، وهو الحالة الغالبة، مكنش شغال خالص.
     * (اتقاس ٢٩/١٢: الطابور بيفضل فاضي في الأوفلاين لأن فايرستور هو اللي بيكتب،
     * فالحارس كان غايب في الحالتين.)
     *
     * الفشل (نت واقف) بيدخل الطابور زي الأول، والـworker بينادي نفس الدالة.
     */
    private fun writePaymentGuarded(id: String, rawFields: Map<String, Any?>): WriteReceipt {
        // نفس اللي كان `write()` بيعمله: الحقول الفاضية ماتتكتبش.
        val fields = rawFields.filterValues { it != null }
        val key = "payments/$id"
        pendingWrites.add(key)
        writeStates[key] = WriteState.QUEUED
        val queuedRev = Outbox.revOf("payments", id)
        writePaymentOnce(db, clinic.collection("payments").document(id), id, fields)
            .addOnSuccessListener { result ->
                pendingWrites.remove(key)
                val outcome = result.first
                val conflict = result.second
                writeStates[key] = WriteState.ACKED
                if (conflict != null) {
                    lastConflict = conflict
                    // **السؤال بيتسجل قبل ما الشاشة ترسم.** من غير كده الدكتور يشوف
                    // الرقم القديم ومحدش يسأله، والدفعة التانية تضيع بلا قرار.
                    appContext?.let { ctx ->
                        PaymentConflicts.add(ctx, conflict)
                        NotifyGate.once(
                            ctx,
                            "conflict:" + id,
                            6L * 60L * 60L * 1000L,
                            "دفعة متعارضة",
                            "دفعة اتسجلت على نفس الحجز بمبلغ مختلف من جهاز تاني — راجع الحسابات",
                            "accounts"
                        )
                    }
                    lastError = "دفعة متعارضة على نفس المستند — اتسجلت في السجل، والمبلغ الأصلي ما اتغيّرش"
                }
                if (outcome == PaymentOutcome.WROTE || outcome == PaymentOutcome.ALREADY || outcome == PaymentOutcome.CONFLICT) {
                    if (queuedRev >= 0) Outbox.removeIfUnchanged("payments", id, queuedRev)
                }
                onLiveChange?.invoke()
            }
            .addOnFailureListener { e ->
                pendingWrites.remove(key)
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                Outbox.enqueue("payments", id, fields, uid)
                Outbox.schedule()
                lastError = "كتابة payments/$id فشلت — اتحفظت في الطابور: ${e.message}"
            }
        return WriteReceipt("payments", id, writeState("payments", id))
    }

    /**
     * الكتابة: المرآة على طول، وبعدين السحابة.
     * نجحت = ACKED. فشلت = السجل بيتخزن في الطابور الدائم ويتبعت لما النت يرجع.
     */
    /**
     * `notified:false` على كل كتابة في مجموعات التنبيه.
     *
     * الـworker بيبعت التنبيه ويعلّم `true`. لو النداء فشل (نت مقطوع، الـworker
     * واقع)، السقّاطة في السكريبت بتلقط المستند لأنه لسه `false`. المستند اللي
     * مالوش الحقل مابيرجعش في استعلام السقّاطة — وده المقصود: السجلات القديمة
     * مابتفلّقش تلجرام عند أول تشغيل.
     */
    private fun alertable(
        collection: String,
        fields: Map<String, Any?>,
        alert: Boolean = true
    ): Map<String, Any?> {
        // **`updatedAt` على كل كتابة** — هو مفتاح المزامنة التفاضلية. مستند من غير
        // الختم ده مستحيل يظهر في استعلام `updatedAt > lastSync`، يعني تعديله مايوصلش
        // لأي جهاز تاني غير بالقراية الكاملة.
        val stamped = fields + ("updatedAt" to Instant.now().toString())
        // `alert = false` للكتابة اللي مش حدث يستاهل تنبيه (تعديل خطة العلاج من الدكتور
        // نفسه — المساعدين أصلًا مش قادرين يعدّلوها). التنبيه بيتبني على `notified:false`،
        // فغيابه معناه «مفيش تنبيه» — والمستند بيسيب علامته القديمة زي ما هي.
        return if (alert && collection in ALERT_COLLECTIONS) stamped + ("notified" to false) else stamped
    }

    /**
     * **رفع سجل واحد من نسخة احتياطية — بشرط، مش بالعافية.**
     *
     * الاسترجاع كان بيكتب فوق أي مستند بنفس المعرّف. النتيجة: نسخة قديمة بتمسح شغل
     * اتعمل بعدها، ومحدش يعرف. الدالة دي بتاخد «آخر تعديل متوقع» وبترفض تكتب لو
     * الموجود في السحابة اتغيّر بعده.
     *
     * القواعد:
     *  - مش موجود → بيتعمل.
     *  - موجود و`expectUpdatedAtBefore` = وقت آخر تعديل اللي في السحابة → بيتحدّث.
     *  - موجود والقيمة مختلفة → **تعارض**، ومفيش كتابة.
     *  - موجود و`expectUpdatedAtBefore == null` → **يتخطى**، ومفيش كتابة (مفيش دليل
     *    إن اللي عندنا أحدث، والموجود في السحابة هو الحقيقة).
     *
     * الوقت بالملي ثانية (UTC). `updatedAt` في السحابة مكتوب نص ISO، وبيقبل كمان
     * `Timestamp` ورقم — عشان النسخ الاحتياطية القديمة والجديدة الاتنين يتقروا.
     *
     * **مابيلمسش المرآة في الذاكرة**: بعد الاسترجاع اللي بينادي يعمل `loadAll`
     * (أو `reload`) — المرايا لكل مجموعة، والدالة دي عامة عن قصد.
     *
     * الاستخدام: `val r = repo.upsertRecord("payments", id, fields, expect)`.
     */
    override suspend fun upsertRecord(
        collection: String,
        id: String,
        fields: Map<String, Any?>,
        expectUpdatedAtBefore: Long?
    ): UpsertResult {
        refuseWrite("استرجاع $collection/$id")
        val doc = clinic.collection(collection).document(id)
        val clean = fields.filterValues { it != null }
        return try {
            val snap = doc.get().await()
            if (!snap.exists()) {
                // مستند جديد: الختمين مع بعض. `createdAt` مفتاح المزامنة التفاضلية،
                // ومستند مسترجع من غيره مايشوفهوش أي جهاز تاني (نفس عيب المستلزمات).
                val stamp = Instant.now().toString()
                val create = alertable(collection, clean + ("createdAt" to (clean["createdAt"] ?: stamp)))
                doc.set(create, com.google.firebase.firestore.SetOptions.merge()).await()
                return UpsertResult(UpsertOutcome.CREATED, stampMillis(stamp))
            }
            // `get(...)` مش `data[...]`: `data` خاص في `DocumentSnapshot` (والستب بيحترم
            // ده)، و`get` هي الواجهة العامة في الاتنين.
            val current = stampMillis(snap.get("updatedAt"))
            if (expectUpdatedAtBefore == null) {
                return UpsertResult(
                    UpsertOutcome.SKIPPED, current,
                    "المستند موجود في السحابة، ومفيش وقت متوقع — ماتكتبش فوقه"
                )
            }
            if (current != expectUpdatedAtBefore) {
                return UpsertResult(
                    UpsertOutcome.CONFLICT, current,
                    "المستند اتغيّر في السحابة بعد النسخة: المتوقع $expectUpdatedAtBefore والموجود $current"
                )
            }
            doc.set(alertable(collection, clean), com.google.firebase.firestore.SetOptions.merge()).await()
            UpsertResult(UpsertOutcome.UPDATED, current)
        } catch (e: Exception) {
            UpsertResult(UpsertOutcome.FAILED, null, e.message ?: e.javaClass.simpleName)
        }
    }

    /** `updatedAt` من أي شكل: نص ISO، أو `Timestamp` بتاع فايرستور، أو رقم ملي ثانية. */
    private fun stampMillis(v: Any?): Long? = when (v) {
        null -> null
        is com.google.firebase.Timestamp -> v.toDate().time
        is Number -> v.toLong()
        is String -> runCatching { Instant.parse(v).toEpochMilli() }.getOrNull()
            ?: runCatching { java.time.OffsetDateTime.parse(v).toInstant().toEpochMilli() }.getOrNull()
        else -> null
    }

    private fun write(
        collection: String,
        id: String,
        fields: Map<String, Any?>,
        /** `false` = كتابة مابتعملش تنبيه (شوف [alertable]). */
        alert: Boolean = true
    ): WriteReceipt {
        refuseWrite("كتابة $collection/$id")
        val key = "$collection/$id"
        val clean = fields.filterValues { it != null }
        pendingWrites.add(key)
        writeStates[key] = WriteState.QUEUED
        val queuedRevW = Outbox.revOf(collection, id)
        clinic.collection(collection).document(id)
            .set(alertable(collection, clean, alert), com.google.firebase.firestore.SetOptions.merge())
            .addOnSuccessListener {
                pendingWrites.remove(key)
                writeStates[key] = WriteState.ACKED
                if (queuedRevW >= 0) Outbox.removeIfUnchanged(collection, id, queuedRevW)
            }
            .addOnFailureListener { e ->
                pendingWrites.remove(key)
                if (refusedForGood(key, e)) return@addOnFailureListener
                writeStates[key] = WriteState.QUEUED
                Outbox.enqueue(collection, id, clean, uid)
                Outbox.schedule()
                lastError = "كتابة $collection/$id فشلت — اتحفظت في الطابور: ${e.message}"
            }
        return WriteReceipt(collection, id, writeState(collection, id))
    }

}

/**
 * المجموعات اللي المرآة بتعرضها من السحابة — وهي نفسها اللي ممكن يكون فيها شغل لسه في
 * الطابور. مصدر واحد للاتنين: قايمة `loadAll` وقايمة الشغل المعلّق.
 */
/**
 * نافذة مستمع: مجموعة، وحقل التاريخ اللي بتتقاس بيه، وقد إيه لورا.
 *
 * `field = null` معناها المجموعة كلها — للمجموعات الصغيرة اللي بتتعدل نادراً
 * (خدمات، أدوية، مستلزمات).
 */
internal data class LiveWindow(
    val name: String,
    val field: String?,
    val days: Long?,
    /**
     * النافذة بتبدأ من أول الشهر الحالي بدل «النهاردة − [days]».
     *
     * الفتح العادي بيقرا الشهر الحالي، فالمستمع لازم يغطي نفس النطاق بالظبط: نافذة
     * أضيق منه بتسيب صفوف محمّلة من غير تحديث، ونافذة أوسع منه بتقرا تاريخ مش
     * محمّل في كل لقطة. والاتنين في الشهر نفسه.
     */
    val fromMonthStart: Boolean = false
)

/**
 * اللي بيتابع لحظياً والتطبيق في المقدمة — **بنوافذ، مش مجموعات كاملة**.
 *
 * ليه نوافذ: مستمع المجموعة كاملة بيدفع قراية لكل مستند في نتيجته في كل فتحة،
 * والـ١١ مجموعة مع بعض توصل ٢٢٠٠٠ قراءة في الفتحة الواحدة (السقف المجاني كله
 * ٥٠٠٠٠ في اليوم، والصفحة بتقرا من نفس المشروع). النافذة بتخلي الثمن على قد
 * الشغل الحاصل مش على قد تاريخ العيادة.
 *
 * المقاسات: الشاشات اللي بتتحرك لحظياً هي قايمة النهاردة والفلوس والملفات —
 * أسبوع للحجوزات والزيارات والدفعات والخصومات والروشتات (تقارير الشهر بتتقري
 * كاملة عند الفتح)، شهرين للمتابعات (المتأخرة بتفضل باينة)، ١٤ يوم للمرضى الجدد،
 * و٤٠ يوم للمصروفات. اللي بره النافذة بيتحدّث في القراية الكاملة (الإقلاع + كل
 * ٦ ساعات) — ومكتوب في `docs/LIVE-REFRESH.md` بالحرف.
 */
/**
 * **نسخة الحجز بلا فلوس.** مستند تاني لكل حجز، فيه اللي المساعد محتاجه (الاسم والميعاد
 * والحالة والخدمة) ومن غير `price` ولا `discount` ولا `serviceGross` ولا `items[].price`.
 *
 * ليه مجموعة تانية ومش «نشيل السعر من الشاشة»: فايرستور مابيقدرش يمنع حقل جوه مستند —
 * المستند كله بيتقري أو مابيتقريش. فأي إخفاء على الشاشة بيسيب الرقم في الرام وعلى القرص.
 */
internal const val BOOKING_BRIEF = "bookingBrief"

/** نفس الفكرة لقايمة الخدمات: الاسم والحالة والترتيب بلا `price`. */
internal const val SERVICE_BRIEF = "serviceBrief"

/** ونفسها للأدوية: الاسم والجرعة والحالة بلا `price`. */
internal const val DRUG_BRIEF = "drugBrief"

internal val LIVE_WINDOWS = listOf(
    // النوافذ الشهرية = نفس نطاق الفتح العادي بالحرف (`MONTH_SCOPED_FIELDS`)، عشان
    // المستمع يغطي اللي محمّل: أوسع منه بيقرا تاريخ مش محمّل في كل لقطة، وأضيق منه
    // بيسيب صفوف محمّلة من غير تحديث.
    LiveWindow("bookings", "date", 7, fromMonthStart = true),
    LiveWindow("followups", "date", 60),
    // الزيارات والدفعات والخصومات: الرصيد بيتحسب من كل التاريخ، فالنافذة ٧ أيام
    // زي ما كانت، والتاريخ القديم بيتحدّث في القراية الكاملة.
    LiveWindow("visits", "date", 7),
    LiveWindow("payments", "date", 7),
    LiveWindow("discounts", "date", 7),
    LiveWindow("prescriptions", "date", 7, fromMonthStart = true),
    LiveWindow("expenses", "date", 40, fromMonthStart = true),
    LiveWindow("patients", "createdAt", 14),
    LiveWindow("services", null, null),
    LiveWindow("drugs", null, null),
    LiveWindow("supplies", null, null)
)

/**
 * المجموعات اللي الفتح العادي بيقرا منها **الشهر الحالي بس**، والحقل اللي النطاق
 * بيتقاس بيه، وكام يوم قبل الشهر لازم تفضل داخل النطاق.
 *
 * ليه دول بالتحديد: كل واحدة فيهم «سجل يوميات» — بتتعرض أو بتتحسب على فترة (يوم،
 * شهر، فترة مخصصة)، فمش لازم تاريخ العيادة كله عند الفتح. واللي بيطلب فترة قديمة
 * بياخدها بالطلب (`ensureRange`).
 *
 * واللي **مش** هنا (بالقصد):
 *  - `visits` و`payments` و`discounts`: دول الرصيد. الرصيد = كل الزيارات − كل
 *    الدفعات − كل الخصومات، مفيش جزء منه «الشهر الحالي». لو اتقروا على شهر، كل
 *    مريض دفع السنة اللي فاتت يظهر مديون، والمديونية الكلية تطلع أكبر من الحقيقة —
 *    وده رقم أقل/أكبر من الحقيقة في صمت، وهو أسوأ من أي رقم.
 *  - `patients`: سجل المرضى كامل — هو فهرس البحث والأسماء، ومريض قديم بيتفتح ملفه
 *    بالطلب (`ensurePatientHistory`) لكن **البحث عنه** لازم يلاقيه من غير ما
 *    يطلب حاجة.
 *  - `services` و`drugs` و`supplies`: مجموعات صغيرة وبتتعدل نادراً.
 */
internal val MONTH_SCOPED_FIELDS = mapOf(
    "bookings" to "date",
    "followups" to "date",
    "prescriptions" to "date",
    "expenses" to "date"
)

/**
 * كام يوم قبل أول الشهر يفضل محمّل لكل مجموعة.
 *
 * `bookings` مش صفر بالقصد: الحجز اللي فات يومه ولسه مأخدش قرار بيتحوّل للنهاردة
 * (rollover)، وأول يوم في الشهر لازم يشوف آخر الشهر اللي فات — وإلا حجوزات ليلة
 * رأس السنة تفضل مركونة في يومها القديم من غير ما حد يعرف. والمتابعة ٦٠ يوم لأن
 * المتأخرة بتفضل باينة.
 */
internal val MONTH_SCOPED_LOOKBACK = mapOf(
    "bookings" to 45L,
    "followups" to 60L,
    "prescriptions" to 0L,
    "expenses" to 0L
)

/** المجموعات اللي ملف المريض القديم بيتقري منها بالطلب (الباقي محمّل أصلًا). */
internal val PATIENT_HISTORY_COLLECTIONS = listOf("prescriptions", "bookings")

/** سقف القراية في الاستعلام الواحد — نفس السقف اللي كان في كل قراية قبل كده. */
/**
 * **عدّاد تكلفة القراءة** (٢ يناير ٢٠٢٧، بعد مراجعة الدلتا).
 *
 * السؤال اللي محتاج رقم: مين اللي بيكلّف فعلًا — التطبيق ولا الصفحة ولا `SyncWorker`؟
 * من غير رقم، أي قرار عن الدلتا بيتاخد بالتخمين. العدّاد ده بيسجّل حاجتين لكل مجموعة:
 * كام مرة فتحنا مستمع (`attach`)، وكام مرة قرينا المجموعة كلها (`full`).
 *
 * **اللي بيقيسه ومواطنه:** عدد العمليات اللي التطبيق نفسه عملها، مش عدد المستندات
 * اللي فايربيج حاسب عليها فلوس. التاني محتاج مقاييس السيرفر، وده مش متاح من هنا.
 * الرقم ده بيقول «التطبيق بيعيد الاشتراك كام مرة» — وده اللي بيحرّك الفاتورة لما
 * المستمع بيتفتح على نافذة فيها ٣٠٩ مستندات.
 */
object LiveCost {
    private val attaches = java.util.concurrent.ConcurrentHashMap<String, Int>()
    private val fulls = java.util.concurrent.ConcurrentHashMap<String, Int>()

    fun attach(collection: String) { attaches.merge(collection, 1) { a, b -> a + b } }
    fun fullRead(collection: String) { fulls.merge(collection, 1) { a, b -> a + b } }

    fun reset() { attaches.clear(); fulls.clear() }

    fun line(): String {
        val names = (attaches.keys + fulls.keys).sorted()
        if (names.isEmpty()) return "READS none"
        return "READS " + names.joinToString(" ") { n ->
            "$n attach=${attaches[n] ?: 0} full=${fulls[n] ?: 0}"
        }
    }

    fun attachTotal(): Int = attaches.values.sum()
    fun fullTotal(): Int = fulls.values.sum()
}

internal const val LOAD_LIMIT = 2000L

/**
 * سقف القراية الكاملة (النسخة الاحتياطية والتذكيرات).
 *
 * ٢ يناير ٢٠٢٧: السقف كان ٢٠٠٠ للاتنين، **وصامت** — مجموعة عدّت ٢٠٠٠ كانت بتتقص
 * والنسخة تتكتب ناقصة وتتحسب كاملة. ده خطر فقد بيانات مش مشكلة أداء.
 * الرقم ده أعلى بكتير من حجم العيادة (١٠١ مريض / ١٨٤ زيارة / ١٢٠ دفعة)، ولو
 * اتخطى بنعتبر القراية **فاشلة** بدل ما نبني نسخة ناقصة.
 */
internal const val FULL_READ_LIMIT = 20000L

/** المجموعات اللي تنبيهها بيمشي على مسار الدفع (worker + سقّاطة السكريبت). */
internal val ALERT_COLLECTIONS = setOf("bookings", "payments", "patients", "discounts", "followups")

internal val PENDING_COLLECTIONS = listOf(
    "patients", "bookings", "visits", "payments", "followups", "discounts",
    "services", "expenses", "supplies", "prescriptions", "drugs"
)

/**
 * المجموعات اللي فيها فلوس. اللي مالوش «الحسابات» مايقراهاش — ولا هوية في الذاكرة
 * ولا مفيش: نفس المجموعات اللي الشاشات بتخفيها.
 */
internal val MONEY_COLLECTIONS = setOf("visits", "payments", "discounts", "expenses")

/**
 * قرار «فلوس للقراية» لمستودع: الهوية الحيّة الأول (هي الحقيقة)، وبعدها اللي الشغل
 * الخلفي قاله، وبعدها السلوك القديم (مسموح) — عشان مفيش مستودع قديم يتغيّر تحته.
 */
internal fun moneyAllowedFor(actor: IdentityState.Ready?, explicit: Boolean?): Boolean =
    actor?.canSeeMoney() ?: explicit ?: true

/** المجموعات اللي المستودع بيقراها، بالفلوس أو من غيرها (نسخ بلا أسعار). */
internal fun collectionsForMoney(money: Boolean): List<String> =
    if (money) PENDING_COLLECTIONS
    else PENDING_COLLECTIONS.filter { it !in MONEY_COLLECTIONS }.map {
        when (it) {
            "bookings" -> BOOKING_BRIEF
            "services" -> SERVICE_BRIEF
            "drugs" -> DRUG_BRIEF
            else -> it
        }
    }

/** نوافذ المستمع اللحظي، بنفس قاعدة [collectionsForMoney]. */
internal fun windowsForMoney(money: Boolean): List<LiveWindow> =
    if (money) LIVE_WINDOWS
    else LIVE_WINDOWS.filter { it.name !in MONEY_COLLECTIONS }.map {
        when (it.name) {
            "bookings" -> LiveWindow(BOOKING_BRIEF, it.field, it.days)
            "services" -> LiveWindow(SERVICE_BRIEF, it.field, it.days)
            "drugs" -> LiveWindow(DRUG_BRIEF, it.field, it.days)
            else -> it
        }
    }

/** خصم كما هو في مجموعة `discounts` — بالتاريخ والملاحظة، مش المبلغ بس. */
internal data class DiscountRec(
    val id: String, val patientId: String, val amount: Double,
    val date: String, val note: String, val createdAt: String
)

/**
 * حقل من مصدره: مستند في السحابة، أو بند في الطابور، أو الاتنين مع بعض.
 *
 * التحويل لصف واحد لكل الحالات — عشان أسماء الحقول ماتتكتبش في نسختين تختلفوا مع الوقت
 * (وده اللي بيخلي دفعة في الطابور تظهر بمبلغ صفر أو بمريض تاني).
 */
internal interface RowFields {
    fun any(k: String): Any?
    fun has(k: String): Boolean
    fun str(k: String): String = (any(k) as? String) ?: ""
    fun num(k: String): Double = (any(k) as? Number)?.toDouble() ?: 0.0
    fun bool(k: String, def: Boolean = false): Boolean = (any(k) as? Boolean) ?: def
}

private class DocFields(private val d: DocumentSnapshot) : RowFields {
    override fun any(k: String): Any? = d.get(k)
    override fun has(k: String): Boolean = d.contains(k)
}

/** بند الطابور فوق مستند السحابة: اللي في الطابور هو الأحدث، والباقي من المستند. */
private class QueuedOverDoc(private val doc: DocumentSnapshot?, private val fields: JSONObject) : RowFields {
    override fun any(k: String): Any? = if (fields.has(k)) fields.opt(k) else doc?.get(k)
    override fun has(k: String): Boolean = fields.has(k) || doc?.contains(k) == true
}

/** عنصر جوه `items` (بنود زيارة أو روشتة) — Map من السحابة أو JSONObject من الطابور. */
private class ItemFields(raw: Any?) : RowFields {
    private val obj: JSONObject? = raw as? JSONObject
    private val map: Map<*, *>? = raw as? Map<*, *>
    override fun any(k: String): Any? = if (obj != null) (if (obj.has(k)) obj.opt(k) else null) else map?.get(k)
    override fun has(k: String): Boolean = if (obj != null) obj.has(k) else map?.containsKey(k) == true
}

private fun itemRows(v: Any?): List<*> = when (v) {
    is List<*> -> v
    is JSONArray -> (0 until v.length()).map { v.opt(it) }
    else -> emptyList<Any>()
}

/**
 * نتيجة كتابة النقل جوه الـtransaction ([FirestoreRepo.rollGuarded]).
 *
 * - `WROTE`: المستند كان محتاج النقلة، واتكتبت.
 * - `ALREADY`: السحابة فيها النقلة خلاص (جهاز تاني سبق، أو نفس الجهاز تاني مرة).
 * - `PENDING_CREATE`: المستند مش في السحابة لسه لأن إنشاؤه نفسه في الطابور.
 * - `MISSING`: مش في السحابة ومش في الطابور — يعني اتمسح من مكان تاني.
 */
private enum class RollOutcome { WROTE, ALREADY, PENDING_CREATE, MISSING }

/**
 * تاريخ، أو null لو النص مش تاريخ.
 *
 * قبل كده كان بيرجع تاريخ النهاردة لما النص مايتقراش: سجل قديم كان بيظهر النهاردة،
 * وسطر خصم كان بيتشال من الكشف خالص. «مش عارف» لازم تفضل «مش عارف» — النداء اللي
 * مش قادر يقرا التاريخ لازم يعرف إنه مش قادر، مش يستلم بديل بهدوء.
 */
internal fun localDate(s: String): LocalDate? =
    runCatching { LocalDate.parse(s.take(10)) }.getOrNull()

internal fun instant(s: String): Instant? {
    runCatching { Instant.parse(s) }.getOrNull()?.let { return it }
    return localDate(s)?.atStartOfDay(ZoneId.systemDefault())?.toInstant()
}

/** اللي بيتحفظ مكان تاريخ مش مفهوم: ١٩٧٠ — مستحيل حد يفتكره تاريخ حجز حقيقي. */
internal val unknownDay: LocalDate = LocalDate.of(1970, 1, 1)
internal val unknownTime: Instant = Instant.EPOCH

internal fun unknownDate(what: String, note: () -> Unit): LocalDate { note(); return unknownDay }
internal fun unknownInstant(what: String, note: () -> Unit): Instant { note(); return unknownTime }

internal fun bookingInstant(time: String, iso: String, date: String): Instant? {
    val d = localDate(date)
    val m = Regex("^(\\d{1,2}):(\\d{2})").find(Fmt.latinDigits(time.trim()))
    // الساعة لوحدها مالهاش معنى من غير يوم: لو اليوم مش مفهوم بنروح لـ`at`، ولو
    // `at` كمان مش مفهوم النداء بياخد ١٩٧٠ ويعدّ السجل. مش بنخترع يوم.
    if (m != null && d != null) {
        val h = m.groupValues[1].toIntOrNull() ?: -1
        val mi = m.groupValues[2].toIntOrNull() ?: -1
        if (h in 0..23 && mi in 0..59) {
            return d.atTime(h, mi).atZone(ZoneId.systemDefault()).toInstant()
        }
    }
    if (iso.isNotBlank()) return instant(iso)
    return d?.atStartOfDay(ZoneId.systemDefault())?.toInstant()
}

internal fun methodOf(s: String): PayMethod {
    val exact = PayMethod.entries.firstOrNull { it.label == s.trim() }
    if (exact != null) return exact
    return fuzzyMethodOf(s)
}


private fun fuzzyMethodOf(s: String): PayMethod = when {
    s.contains("إنستا") || s.contains("insta", true) -> PayMethod.INSTAPAY
    // المحافظ والكارت لازم يتقروا بالاسم اللي اتكتبوا بيه، مش يتحولوا كاش —
    // دفعة فودافون كاش بتظهر كاش في التقارير معناها رقم غلط.
    s.contains("فودافون") || s.contains("vodafone", true) -> PayMethod.VODAFONE_CASH
    s.contains("اتصالات") || s.contains("etisalat", true) -> PayMethod.ETISALAT_CASH
    s.contains("أورنج") || s.contains("اورنج") || s.contains("orange", true) -> PayMethod.ORANGE_CASH
    s.contains("we pay", true) || s.contains("we_pay", true) -> PayMethod.WE_PAY
    s.contains("بطاق") || s.contains("فيزا") || s.contains("card", true) || s.contains("visa", true) -> PayMethod.CARD
    s.contains("محفظ") || s.contains("wallet", true) -> PayMethod.WALLET
    s.contains("تحويل") || s.contains("بنك") || s.contains("bank", true) -> PayMethod.BANK
    else -> PayMethod.CASH
}

/**
 * مستند أو بند طابور → صف المرآة. نفس أسماء الحقول اللي الصفحة والتطبيق بيكتبوها،
 * ومكان واحد بس لكل مجموعة.
 */
internal fun rowOf(
    collection: String,
    id: String,
    f: RowFields,
    /** بيتنده لما تاريخ في المستند مايتقراش. المستودع بيعدّهم؛ الاختبار بيسيبها فاضية. */
    onUnreadableDate: () -> Unit = {}
): Any? {
    // جسم بلوك مش تعبير: فرع `payments` بيرجع `null` للمستند الناقص، و`return` ممنوع
    // في جسم تعبير (الهارنس مسكها: `returns are prohibited for functions with an expression body`).
    return when (collection) {
    "patients" -> Patient(
        id = id,
        name = f.str("name"),
        phone = f.str("phone"),
        address = f.str("address"),
        note = f.str("notes").ifBlank { f.str("note") },
        // `createdAt` الغايب معناه «مش عارف»، مش «دلوقتي». ده مش تجميل: مستمع المرضى
        // بيسأل على نافذة (`createdAt >= النهاردة-14`)، و`pruneWindow` بتشيل من المرآة
        // كل صف «جوه النافذة» ومش في اللقطة. القيمة الافتراضية في الموديل
        // (`Patient.createdAt = Instant.now()`) كانت بتحط كل مريض مستنده مالوش
        // `createdAt` **جوه** النافذة ، والاستعلام مابيرجّعهوش أصلاً (فايرستور
        // مابيرجّعش مستند مالوش الحقل في استعلام مدى)، فاللقطة الأولى كانت بتمسحه من
        // المرآة، و`patients()` تبقى فاضية، وكل رقم فلوس في الرئيسية يبقى صفر.
        // ده بالحرف اللي وقع في رن 52315439310: «the home still shows 0 ج.م».
        // `unknownTime` (١٩٧٠) بيسيبه بره النافذة: بيتحدّث في القراية الكاملة، زي أي
        // سجل أقدم من النافذة.
        createdAt = instant(f.str("createdAt")) ?: unknownTime,
        // السن من المستند لو موجود (نص أو رقم)، وإلا فاضي — والورقة بتسيب خانته فاضية.
        age = f.str("age").ifBlank {
            if (f.has("age")) f.num("age").toLong().takeIf { it > 0L }?.toString() ?: "" else ""
        },
        // خطة العلاج جوه `dental.plan` (قرار الدكتور ١/١ وقواعد السحابة مكتوبة عليه).
        // المستند اللي مالوش `dental` (كل المرضى القدام) بيرجع خطة فاضية — مش خطأ.
        plan = planOf(f.any("dental"))
    )
    "bookings" -> Booking(
        id = id,
        patientId = f.str("patientId"),
        patientName = f.str("patientName"),
        date = localDate(f.str("date")) ?: unknownDate("$collection/$id.date", onUnreadableDate),
        at = bookingInstant(f.str("time"), f.str("at"), f.str("date"))
            ?: unknownInstant("$collection/$id.at", onUnreadableDate),
        isFollowUp = f.bool("followUp") || f.str("fromFollowup").isNotBlank(),
        // معرّف المتابعة من المستند: الصفحة بتكتبه في `fromFollowup`، والتطبيق
        // القديم كان بيكتب boolean في نفس الحقل — «true»/«false» مش معرّف.
        followUpId = f.str("fromFollowup").let { v ->
            if (v == "true" || v == "false") "" else v
        },
        note = f.str("notes").ifBlank { f.str("note") },
        serviceName = f.str("serviceName"),
        serviceId = f.str("serviceId"),
        price = f.num("price"),
        // مستند قديم من غير العلامة = سعره حقيقي (السلوك القديم). العلامة بتتكتب
        // بس لما الحجز يتولد من جهاز مابيشوفش أسعار.
        pricePending = f.bool("pricePending", false),
        discount = f.num("discount"),
        serviceGross = f.num("serviceGross"),
        status = f.str("status").ifBlank { BookingStatus.BOOKED },
        cancelKind = f.str("cancelKind"),
        origDate = f.str("origDate").takeIf { it.isNotBlank() }
            ?.let { localDate(it) ?: unknownDate("$collection/$id.origDate", onUnreadableDate) },
        rollFrom = f.str("rollFrom").takeIf { it.isNotBlank() }
            ?.let { localDate(it) ?: unknownDate("$collection/$id.rollFrom", onUnreadableDate) },
        rollCount = f.num("rollCount").toInt(),
        rolledAt = f.str("rolledAt").takeIf { it.isNotBlank() }
            ?.let { instant(it) ?: unknownInstant("$collection/$id.rolledAt", onUnreadableDate) }
    )
    // **نسخة المساعد**: نفس الحجز من غير أي رقم فلوس. السعر صفر عن قصد — الشاشات
    // اللي بتعرض فلوس مقفولة على «الحسابات» أصلًا، والرقم مش موجود في المستند.
    BOOKING_BRIEF -> Booking(
        id = id,
        patientId = f.str("patientId"),
        patientName = f.str("patientName"),
        date = localDate(f.str("date")) ?: unknownDate("$collection/$id.date", onUnreadableDate),
        at = bookingInstant(f.str("time"), f.str("at"), f.str("date"))
            ?: unknownInstant("$collection/$id.at", onUnreadableDate),
        isFollowUp = f.bool("followUp") || f.str("fromFollowup").isNotBlank(),
        followUpId = f.str("fromFollowup").let { v ->
            if (v == "true" || v == "false") "" else v
        },
        note = f.str("notes").ifBlank { f.str("note") },
        serviceName = f.str("serviceName"),
        serviceId = f.str("serviceId"),
        price = 0.0,
        discount = 0.0,
        serviceGross = 0.0,
        status = f.str("status").ifBlank { BookingStatus.BOOKED },
        cancelKind = f.str("cancelKind"),
        origDate = f.str("origDate").takeIf { it.isNotBlank() }
            ?.let { localDate(it) ?: unknownDate("$collection/$id.origDate", onUnreadableDate) },
        rollFrom = f.str("rollFrom").takeIf { it.isNotBlank() }
            ?.let { localDate(it) ?: unknownDate("$collection/$id.rollFrom", onUnreadableDate) }
    )
    "visits" -> {
        // بنود الزيارة (`items` في SPEC 5.10) — من غيرها كشف الحساب بيفقد سطور الخدمات.
        val lines = mutableListOf<VisitLine>()
        itemRows(f.any("items")).forEach { raw ->
            val m = ItemFields(raw)
            val nm = m.str("name")
            if (nm.isNotBlank()) lines.add(
                VisitLine(
                    serviceId = m.str("serviceId"),
                    name = nm,
                    price = m.num("price"),
                    qty = if (m.has("qty")) m.num("qty").toInt() else 1
                )
            )
        }
        Visit(
            id = id,
            patientId = f.str("patientId"),
            at = instant(f.str("date")) ?: unknownInstant("$collection/$id.date", onUnreadableDate),
            services = lines,
            discount = f.num("discount"),
            priceOverride = if (f.has("price")) f.num("price") else null,
            isFollowUp = f.bool("followUp"),
            bookingId = f.str("bookingId")
        )
    }
    "payments" -> {
        // **مستند ناقص مش دفعة.** مستند فيه `alerted` وبس (من غير `date` ومن غير
        // `amount`) كان بيتقرا دفعة بتاريخ ١٩٧٠: بيرسم صف غلط، وبيطلع شريط أحمر
        // للدكتور، وبيوقّع صفحة الحسابات على الويب. القارئ بيتجاهله من أصله — مش
        // بيتصلّح بالتاريخ النهاردة، ومش بيتحسب في أي رقم.
        if (f.str("date").isBlank() || !f.has("amount")) return null
        Payment(
        id = id,
        patientId = f.str("patientId"),
        amount = f.num("amount"),
        method = methodOf(f.str("method")),
        at = instant(f.str("date")) ?: unknownInstant("$collection/$id.date", onUnreadableDate),
        recordedBy = f.str("by").ifBlank { f.str("recordedBy") },
        note = f.str("note"),
        visitId = f.str("visitId"),
        voidedAt = instant(f.str("voidedAt")),
        voidedBy = f.str("voidedBy")
    )
    }
    "followups" -> FollowUp(
        id = id,
        patientId = f.str("patientId"),
        patientName = f.str("patientName"),
        due = localDate(f.str("date").ifBlank { f.str("due") })
            ?: unknownDate("$collection/$id.date", onUnreadableDate),
        note = f.str("notes").ifBlank { f.str("note") },
        done = f.bool("done"),
        cancelled = f.bool("cancelled"),
        everyDays = f.num("everyDays").toInt(),
        missedCount = f.num("missedCount").toInt(),
        rollCount = f.num("rollCount").toInt(),
        origDate = f.str("origDate").takeIf { it.isNotBlank() }
            ?.let { localDate(it) ?: unknownDate("$collection/$id.origDate", onUnreadableDate) },
        rollFrom = f.str("rollFrom").takeIf { it.isNotBlank() }
            ?.let { localDate(it) ?: unknownDate("$collection/$id.rollFrom", onUnreadableDate) },
        rolledAt = f.str("rolledAt").takeIf { it.isNotBlank() }
            ?.let { instant(it) ?: unknownInstant("$collection/$id.rolledAt", onUnreadableDate) },
        bookingId = f.str("bookingId"),
        closedAt = f.str("closedAt"),
        // «حضر / لم يحضر / رجّعه» — الصفحة بتكتبهم وبتعدّ بيهم في التقرير، فالتطبيق
        // بيقراهم زي أي حقل تاني في المستند مش بيفترضهم.
        lastAction = f.str("lastAction"),
        lastActionAt = f.str("lastActionAt").takeIf { it.isNotBlank() }
            ?.let { instant(it) ?: unknownInstant("$collection/$id.lastActionAt", onUnreadableDate) },
        // `missedOn` و`prevDate` بيتكتبوا مع «لم يحضر» في الصفحة (`app.js:5245`)،
        // و`missedOn` هو اللي بيخلي «رجّعه النهاردة» يظهر عندها.
        missedOn = f.str("missedOn").takeIf { it.isNotBlank() }
            ?.let { localDate(it) ?: unknownDate("$collection/$id.missedOn", onUnreadableDate) },
        prevDate = f.str("prevDate").takeIf { it.isNotBlank() }
            ?.let { localDate(it) ?: unknownDate("$collection/$id.prevDate", onUnreadableDate) }
    )
    "discounts" -> DiscountRec(
        id, f.str("patientId"), f.num("amount"), f.str("date"), f.str("note"), f.str("createdAt")
    )
    "services" -> Service(
        id, f.str("name"), f.num("price"), f.bool("active", true),
        // `order` ممكن مايكونش موجود في مستند قديم — و`null` مش صفر، لأن صفر ترتيب
        // حقيقي والغياب معناه «مالهاش ترتيب» ([ServiceOrder]).
        if (f.has("order")) f.num("order") else null
    )
    "drugs" -> Drug(id, f.str("name"), f.str("dose"), f.num("price"), f.bool("active", true))
    SERVICE_BRIEF -> Service(
        id, f.str("name"), 0.0, f.bool("active", true),
        if (f.has("order")) f.num("order") else null
    )
    DRUG_BRIEF -> Drug(id, f.str("name"), f.str("dose"), 0.0, f.bool("active", true))
    "expenses" -> Expense(
        id, f.str("category").ifBlank { f.str("type") }, f.num("amount"),
        instant(f.str("date")) ?: unknownInstant("$collection/$id.date", onUnreadableDate)
    )
    "supplies" -> Supply(
        id, f.str("name"), f.num("qty").toInt(),
        if (f.has("minQty")) f.num("minQty").toInt() else 0,
        f.str("storeId"), Reminders.supplyStatusOf(f.str("status")), f.str("orderedAt"),
        // الاسم زي الصفحة: `note` (app.js:5635). صف قديم مالوش الحقل بيقرا فاضي، مش بيرمي.
        note = f.str("note"),
        // حركة النقل (app.js:5461) — صف قديم مالوش الحقلين بيقرا فاضي زي `note`.
        movedFrom = f.str("movedFrom"), movedAt = f.str("movedAt")
    )
    "prescriptions" -> {
        // البنود والملاحظات بتيجي مع الروشتة — روشتة فاضية بتطبع ورقة بيضة.
        val items = mutableListOf<RxLine>()
        itemRows(f.any("items")).forEach { raw ->
            val m = ItemFields(raw)
            val nm = m.str("name").ifBlank { m.str("drug") }
            val dose = m.str("dose").ifBlank { m.str("doseAr") }
            if (nm.isNotBlank() || dose.isNotBlank()) items.add(RxLine(nm, dose))
        }
        Prescription(
            id, f.str("patientId"), f.str("patientName"),
            instant(f.str("date").ifBlank { f.str("createdAt") })
                ?: unknownInstant("$collection/$id.date", onUnreadableDate),
            items,
            f.str("notes").ifBlank { f.str("note") }
        )
    }
    // الاستورات ودفعاتها بتتقري لوحدها (`loadStores`) مش مع `loadAll`، وليها نفس
    // المسار: السحابة الأول وبعدها الطابور.
    "stores" -> Store(
        id, f.str("name"), f.str("phone"), f.num("opening"),
        // مصروفات الاستور: مصفوفة على المستند. الصفوف القديمة مالهاش الحقل ده،
        // فبترجع قايمة فاضية والكارت بيقول «مصروف اليوم: 0».
        itemRows(f.any("buys")).mapNotNull { raw ->
            val b = ItemFields(raw)
            val amount = b.num("amount")
            if (amount <= 0.0) return@mapNotNull null
            StoreBuy(
                b.str("id").ifBlank { "buy-" + b.str("date") },
                amount,
                instant(b.str("date")) ?: unknownInstant("stores/$id.buys.date", onUnreadableDate)
            )
        }
    )
    "storePays" -> StorePay(
        id, f.str("storeId"), f.num("amount"),
        instant(f.str("date")) ?: unknownInstant("$collection/$id.date", onUnreadableDate),
        f.str("note"), f.str("expenseId").ifBlank { null }
    )
    else -> null
}
}

/**
 * بند من الطابور → صف في المرآة. دالة نقية: مابتقراش الطابور ولا بتلمس المرآة،
 * فمسار التحميل الفاشل (`overlayPending`) والاختبار بيقروا نفس التحويل بالظبط.
 *
 * `cloud` هو آخر مستند لكل معرّف من السحابة: بند الطابور بيتحط فوقه، عشان تعديل حالة
 * اتسجل والشبكة واقعة مايبقاش حجز من غير اسم ولا سعر.
 */
internal fun outboxRows(
    collection: String,
    items: List<JSONObject>,
    cloud: Map<String, DocumentSnapshot> = emptyMap()
): List<Any> = items.mapNotNull { item ->
    if (item.optString("collection") != collection) return@mapNotNull null
    val fields = item.optJSONObject("fields") ?: JSONObject()
    // التومبستون مش صف: العَلم على البند نفسه، والبنود القديمة شايلاه جوّه fields.
    if (item.optBoolean(Outbox.DELETE) || fields.optBoolean(Outbox.DELETE)) return@mapNotNull null
    val id = item.optString("id")
    if (id.isBlank()) return@mapNotNull null
    rowOf(collection, id, QueuedOverDoc(cloud[id], fields))
}


/**
 * مستند الحجز زي ما بيتكتب في `bookings/{id}` — في مكان واحد.
 *
 * ليه دالة لوحدها: الحجز كان بيتكتب مرتين بقايمتين مختلفتين (إنشاء وتعديل)، والإنشاء
 * كان ناسي `items`. والصفحة بتحسب إجمالي الحجز من `items` (`recGross`)، وبعدين بتخصم
 * `discount` تاني (`recNet`). التطبيق بيخزّن `price` **صافي بعد الخصم**، فمستند من غير
 * `items` إجماليه = الصافي، والخصم بيتخصم مرتين: خدمة بـ500 وخصم 100 كانت بتتحصّل 300
 * على الصفحة بدل 400. الرقم ده متأكد منه بتشغيل `app.js` نفسه (web-oracle).
 *
 * `items[].price` لازم يكون **قبل** الخصم (`serviceGross`)، و`price` يفضل الصافي.
 */
/**
 * حقول [BOOKING_BRIEF]: نفس حقول الحجز **بدون فلوس**.
 *
 * أي حقل جديد يتضاف للحجز وبيبان للمساعد لازم يتضاف هنا كمان؛ اللي بيتضاف هنا بالغلط
 * بسعر بيبان على تليفونه، واللي بيتنسي هنا بيختفي من طابوره.
 */
internal fun bookingBriefFields(
    b: Booking,
    phone: String,
    time: String,
    now: java.time.Instant
): Map<String, Any?> = mapOf(
    "patientId" to b.patientId, "patientName" to b.patientName,
    "date" to b.date.toString(), "time" to time, "at" to b.at.toString(),
    "status" to b.status, "phone" to phone,
    "serviceId" to b.serviceId, "serviceName" to b.serviceName,
    "notes" to b.note, "createdAt" to now.toString(),
    "followUp" to b.isFollowUp,
    "fromFollowup" to (if (b.followUpId.isNotBlank()) b.followUpId else b.isFollowUp),
    "origDate" to (b.origDate?.toString() ?: ""),
    "rollFrom" to (b.rollFrom?.toString() ?: ""),
    "updatedAt" to now.toString()
)

/**
 * خطوات الخطة بشكلها في مستند المريض (`dental.plan`) — الكاتب والقارئ في مكان واحد،
 * عشان أسماء الحقول ما تختلفش بين اللي بيكتب واللي بيقرا.
 *
 * السن بيتكتب **بس** لو الخطوة على سن: الخطوة العامة مالهاش الحقل خالص، وغياب
 * الحقل هو اللي بيقول «عامة» — مش صفر، لأن صفر مش رقم سن في نظام FDI.
 */
internal fun planFields(steps: List<PlanStep>): List<Map<String, Any?>> = steps.map { s ->
    val o = mutableMapOf<String, Any?>(
        "id" to s.id,
        "serviceId" to s.serviceId,
        "serviceName" to s.serviceName,
        "done" to s.done,
        "date" to s.addedAt.toString(),
        "doneAt" to (s.doneAt?.toString() ?: ""),
        "note" to s.note
    )
    if (s.tooth != null) o["tooth"] = s.tooth
    o
}

/**
 * `dental` → خطوات الخطة. بتقرا من السحابة (`Map`) ومن الطابور (`JSONObject`)،
 * وبتتخطى السطر اللي مالوش معرّف أو مالوش اسم إجراء وملاحظة — سطر فاضي في كارت
 * طبي أسوأ من سطر ناقص.
 */
private fun planOf(dental: Any?): List<PlanStep> {
    val raw = when (dental) {
        is JSONObject -> dental.opt("plan")
        is Map<*, *> -> dental["plan"]
        else -> null
    }
    return itemRows(raw).mapNotNull { row ->
        val m = ItemFields(row)
        val id = m.str("id")
        val name = m.str("serviceName").ifBlank { m.str("service") }
        val note = m.str("note")
        if (id.isBlank() || (name.isBlank() && note.isBlank())) return@mapNotNull null
        PlanStep(
            id = id,
            patientId = "",
            // السن لازم يبقى في نطاق FDI (11..48)؛ أي رقم تاني (صفر من حقل null
            // قديم، أو نص غلط) معناه «مفيش سن» مش سن رقم صفر.
            tooth = (m.any("tooth") as? Number)?.toInt()?.takeIf { it in 11..48 },
            serviceId = m.str("serviceId"),
            serviceName = name,
            done = m.bool("done"),
            addedAt = instant(m.str("date")) ?: unknownTime,
            doneAt = instant(m.str("doneAt")),
            note = note
        )
    }
}

internal fun bookingFields(
    b: Booking,
    phone: String,
    time: String,
    by: String,
    now: java.time.Instant
): Map<String, Any?> {
    val gross = if (b.serviceGross > 0.0) b.serviceGross else b.price + b.discount
    val items: List<Map<String, Any?>> =
        if (gross > 0.0 || b.serviceName.isNotBlank()) {
            listOf(mapOf("serviceId" to b.serviceId, "name" to b.serviceName, "price" to gross, "qty" to 1))
        } else emptyList()
    return mapOf(
        "patientId" to b.patientId, "patientName" to b.patientName,
        "date" to b.date.toString(), "time" to time, "at" to b.at.toString(),
        "status" to b.status, "phone" to phone,
        "price" to b.price, "serviceName" to b.serviceName, "serviceId" to b.serviceId,
        "discount" to b.discount,
        "serviceGross" to gross,
        "items" to items,
        "notes" to b.note, "createdAt" to now.toString(),
        "followUp" to b.isFollowUp,
        // معرّف المتابعة زي الصفحة بالحرف؛ لو مفيش رابط بنكتب boolean زي الأول.
        "fromFollowup" to (if (b.followUpId.isNotBlank()) b.followUpId else b.isFollowUp),
        "origDate" to (b.origDate?.toString() ?: ""),
        "rollFrom" to (b.rollFrom?.toString() ?: ""),
        "rollCount" to b.rollCount,
        "rolledAt" to (b.rolledAt?.toString() ?: ""),
        "updatedBy" to by, "updatedAt" to now.toString()
    )
}

/**
 * المجموعة دي تتخطى قراية السيرفر في المرحلة ٢؟
 *
 * دالة نقية (مش محتاجة أندرويد ولا فايرستور) عشان الفحص يقيس القرار نفسه. التخطي
 * بيحصل بس لو التلاتة كلهم صح:
 *  - **ليها مستمع** (`listened`): لو لأ، مفيش حاجة تانية بتجيب المجموعة.
 *  - **والكاش فيها صفوف**: صفر معناها جهاز جديد ماشافش تاريخ العيادة، والمستمع
 *    بيسحب نافذته بس (مرضى ١٤ يوم) — فمن غير القراية دي المريض القديم ماكانش يظهر.
 *  - **والمستمع فعلًا هيتفتح** (`liveWired`): شاشة/فحص من غير مستمعين (زيه زي
 *    الهارنس) لازم تفضل تقرا من السيرفر، وإلا البيانات مابتتحدّثش خالص.
 */
internal fun skipServerRead(
    name: String,
    listened: Set<String>,
    cacheRows: Map<String, Int>,
    liveWired: Boolean
): Boolean = liveWired && name in listened && (cacheRows[name] ?: 0) > 0

/** نتيجة [FirestoreRepo.upsertRecord] — مفيش استثناءات، الحالة بتترجع. */
enum class UpsertOutcome { CREATED, UPDATED, CONFLICT, SKIPPED, FAILED }

/**
 * [currentUpdatedAt] = اللي في السحابة دلوقتي (ملي ثانية)، أو `null` لو المستند
 * مالوش `updatedAt` أو مش موجود.
 */
data class UpsertResult(
    val outcome: UpsertOutcome,
    val currentUpdatedAt: Long?,
    val message: String = ""
) {
    /** اتكتب فعلًا؟ (إنشاء أو تعديل) — الباقي كله «مفيش كتابة». */
    val wrote: Boolean get() = outcome == UpsertOutcome.CREATED || outcome == UpsertOutcome.UPDATED
}

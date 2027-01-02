package com.drbadr.myclinic.core

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import java.time.Instant
import java.util.concurrent.TimeUnit

/**
 * المزامنة في الخلفية — «التطبيق حي حتى وهو مقفول» (كلامه، 24/12 04:46).
 *
 * القواعد، وكلها من كلامه هو:
 *  - **مفيش تحميل كامل.** كل مجموعة بتتقرأ **بالجديد بس**: مستندات `createdAt` أحدث من
 *    آخر مزامنة محفوظة للمجموعة دي. تحميل تسع مجموعات كل ربع ساعة كان هيحرق حصة القراءة
 *    اليومية، وده اللي طلب صراحة إنه مايتكررش.
 *  - **الحقل اللي بنسأل عليه `createdAt` مش `updatedAt`.** الصفحة — اللي هو والمساعد
 *    بيسجلوا فيها — بتكتب `createdAt` على كل حجز ودفعة و`updatedAt` خالص مابيكتبهوش
 *    (`app.js` / `firebase-sync.js`). وFirestore مابيرجّعش في استعلام مدى مستند مالوش
 *    الحقل اللي بتسأل عليه، فالسؤال على `updatedAt` كان معناه إن كل حدث من الصفحة
 *    مستحيل يوصل. الحدث الجديد هو السجل الجديد، فالحقل الصح هو تاريخ الإنشاء.
 *  - **آخر مزامنة مابيتقدمش لو الجولة فشلت.** جولة فاشلة بتقدّم العلامة = سجلات بتضيع
 *    بصمت، وده أسوأ من إشعار متأخر.
 *  - **مابيشتغلش والتطبيق مفتوح** — الشاشة بتقرأ بنفسها، ومفيش داعي لقراءة تانية.
 *  - **ساكت لو مفيش جديد**، ولما يبقى فيه جديد بيقول إيه اللي حصل بالظبط.
 *
 * والتنبيه على حجز أو دفعة بس (SPEC 12.1): تعديل مريض أو روشتة مش حدث يستاهل شاشة.
 * الاسم والمبلغ بيتسجلوا في السجل المحلي ورا القفل ([EventDetails])، والإشعار نفسه
 * مافيهوش غير «حجز جديد — سجّله: [اسم المساعد]» ([NotifyText]).
 */
class SyncWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    companion object {
        /** المجموعات اللي بنتابعها — نفس مجموعات الصفحة. */
        val COLLECTIONS = listOf(
            "bookings", "payments", "patients", "visits", "expenses",
            "supplies", "followups", "discounts", "prescriptions"
        )
        private const val PREFS = "sync"

        /** مفتاح إشعار «السحابة مش متزامنة»، وفاصله: مرة في الساعة. */
        internal const val KEY_CLOUD = "cloud"
        private const val CLOUD_GAP_MS = 60L * 60L * 1000L

        /**
         * اسم المجموعة اللي بيتقال في سجل الأخطاء لتعديلات المرضى — مش مجموعة في
         * السحابة، ده استعلام تاني على نفس المجموعة بحقل تاني.
         */
        private const val PATIENTS_EDITED = "patients.updatedAt"

        /**
         * علامة تعديلات المرضى — مفتاح لوحده، مش `created:`.
         *
         * العلامتين مالهمش نفس المعنى: `created:` بتقول «آخر ملف اتعمل»، ودي بتقول
         * «آخر تعديل شفناه». خلطهم معناه إما تعديل يعدي أو كل التاريخ القديم ينبّه مرة.
         */
        private const val KEY_EDITED = "edited:"

        fun lastPatientEdit(ctx: Context, uid: String): String? =
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_EDITED + uid, null)

        fun setPatientEdit(ctx: Context, uid: String, at: String) {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_EDITED + uid, at).apply()
        }

        // المفتاح بيتغيّر مع الحقل: علامة قديمة اتحسبت على `updatedAt` مالهاش معنى
        // على `createdAt`، وخلطهم معناه إما حدث يعدي أو كل التاريخ القديم ينبّه مرة واحدة.
        private const val KEY = "created:"

        // العلامة مختومة بـ uid: علامات حساب ممنوع تحكم على حساب تاني.
        private fun key(uid: String, collection: String) = KEY + uid + ":" + collection

        fun lastSync(ctx: Context, uid: String, collection: String): String? =
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key(uid, collection), null)

        fun setLastSync(ctx: Context, uid: String, collection: String, at: String) {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(key(uid, collection), at).apply()
        }

        /** كل العلامات بتتصفّر لما الحساب يتغيّر — حساب تاني مالوش علامات حساب قبله. */
        fun clear(ctx: Context) {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        }
    }

    override suspend fun doWork(): Result {
        // نسخة القراءة فقط مالهاش مزامنة: الفحص الدوري ده قراءات على حسابه، ومالوش لازمة
        // في بناء بيقرا بس.
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return Result.success()
        if (!Cloud.configured) return Result.success()
        Cloud.init(applicationContext)
        // مفيش جلسة = مفيش قراءة. العملية بتترجع تاني لما يفتح التطبيق ويسجل دخول.
        val signedIn = AuthGate.current() as? CloudAuth.SignedIn ?: return Result.retry()
        // التطبيق مفتوح: الشاشة بتقرأ بنفسها، ومفيش قراءة تانية من غير داعي.
        // التطبيق مفتوح **والمستمع شغال** = الشاشة بتقرأ بنفسها، فمفيش قراية تانية من غير داعي.
        // ولو المستمع واقع (`isLive()` بقت false) الجولة بتشتغل حتى والتطبيق مفتوح:
        // قبل كده كان الشرط `Foreground.active` لوحده، فمستمع ميت + تطبيق مفتوح = صمت تام.
        if (Foreground.active && EventFeed.isLive()) return Result.success()

        // **والمستمعين شغالين في الخلفية كمان** (خدمة المقدمة `ClinicLiveService`
        // بتخلّي التطبيق عايش): المستمع بيسحب نفس اللي الجولة بتسحبه، فالجولة كانت
        // قراية مكررة كل ١٥ دقيقة — لحد ٦ استعلامات × ٥٠ مستند.
        //
        // العلامة بتتقدم لوقت الجولة، لأن المستمع كان شايف من العلامة القديمة لحد
        // دلوقتي (وأول لقطة بعد أي انقطاع بترجّع النافذة كلها). يعني لما التطبيق
        // يقفل، الجولة اللي بعدها مابتبعتش موجة أحداث قديمة اتبعتت خلاص.
        if (EventFeed.isLive()) {
            val now = Instant.now().toString()
            for (name in COLLECTIONS) setLastSync(applicationContext, signedIn.uid, name, now)
            return Result.success()
        }

        // العضوية المفعّلة شرط: جلسة Firebase على الجهاز مش دليل إن الحساب لسه في العيادة.
        // حساب اتوقف أو اتمسح مابيسحبش مرضى ولا دفعات، ومفيش إشعارات باسمه.
        if (!MembershipGate.active(signedIn.uid)) return Result.success()

        val clinic = Cloud.db().document(Cloud.CLINIC_PATH)
        val runAt = Instant.now().toString()
        val found = mutableMapOf<String, List<DocumentSnapshot>>()
        // المجموعات اللي قريت بنجاح — هي بس اللي علامتها بتتقدم.
        val read = mutableListOf<String>()
        // عدد المجموعات اللي كان ليها علامة، يعني اللي اتقرت فعلاً. صفر = أول جولة.
        var attempted = 0
        // المجموعات اللي قرايتها فشلت في الجولة دي — أساس إشعار «السحابة مش متزامنة».
        val failed = mutableListOf<String>()

        // مجموعات الفلوس مابتتطلبش لحساب القواعد بترفضها له — وإلا كل جولة «فشلت».
        val canMoney = MembershipGate.canSeeMoney(signedIn.uid)
        for (name in COLLECTIONS) {
            if (!canMoney && name in listOf("visits", "payments", "discounts", "expenses")) continue
            val mark = lastSync(applicationContext, signedIn.uid, name)
            if (mark == null) {
                // أول جولة: بتثبت العلامة بس، مفيش قراية ومفيش حدث.
                read.add(name)
                continue
            }
            attempted++
            // نفس نقطة البداية اللي المستمع بيمشي منها، بنفس هامش الأمان.
            val since = EventFeed.sinceFrom(mark)
            val snap = try {
                clinic.collection(name)
                    .whereGreaterThan(EventFeed.EVENT_FIELD, since)
                    .orderBy(EventFeed.EVENT_FIELD, Query.Direction.ASCENDING)
                    .limit(50)
                    .get()
                    .await()
            } catch (e: Exception) {
                // **مجموعة واحدة مالهاش توقف التنبيهات كلها.** كان `break` + `retry`:
                // أي مجموعة تفشل (صلاحية، شبكة، استعلام) كانت بتمنع كل حجز ودفعة في
                // الجولة دي، والجولة اللي بعدها من نفس النقطة — يعني صمت دايم ومفيش
                // سبب ظاهر. بنسجّل ونكمل، وعلامتها هي بس اللي مابتتقدمش.
                Diag.record("SYNC", "قراءة $name فشلت", e.message.orEmpty())
                failed.add(name)
                continue
            }
            if (snap.size() > 0) found[name] = snap.documents
            read.add(name)
        }

        // تعديلات ملفات المرضى — الاستعلام التاني اللي بيقفل الفجوة.
        //
        // `patients` فوق بتتقرا بـ`createdAt`: ملف مريض قديم اتعدّل مايجيش في القراية دي
        // خالص. والمستمع اللحظي بيغطي التعديل والتطبيق مفتوح بس (أو في الربع ساعة اللي
        // بعد آخر مزامنة). يعني مساعد عدّل ملف من الصفحة والمدير مش فاتح التطبيق كان
        // الإشعار يضيع — وده بالظبط اللي الدكتور طلبه.
        //
        // فاستعلام تاني على `updatedAt`، بنفس شكل الباقي (من العلامة ناقص الهامش،
        // `limit(50)`): قراية واحدة كل ربع ساعة، والمدير بس.
        val patientEdits = mutableListOf<DocumentSnapshot>()
        // العلامة تتحرك (أول جولة أو قراية نجحت) — و`editOk` معناها «قراية نجحت فعلًا»،
        // عشان جولة كل مجموعاتها وقعت وقراية المرضى نجحت ماتتحسبش جولة فاشلة.
        var editedRead = false
        var editOk = false
        if (NotifyGate.isManager(applicationContext)) {
            val editMark = lastPatientEdit(applicationContext, signedIn.uid)
            if (editMark == null) {
                // أول جولة: العلامة تتثبت بس، مفيش قراية ومفيش حدث.
                editedRead = true
            } else {
                attempted++
                val snap = try {
                    clinic.collection("patients")
                        .whereGreaterThan(EventFeed.CHANGE_FIELD, EventFeed.sinceFrom(editMark))
                        .orderBy(EventFeed.CHANGE_FIELD, Query.Direction.ASCENDING)
                        .limit(50)
                        .get()
                        .await()
                } catch (e: Exception) {
                    Diag.record("SYNC", "قراءة تعديلات المرضى فشلت", e.message.orEmpty())
                    failed.add(PATIENTS_EDITED)
                    null
                }
                if (snap != null) {
                    if (snap.size() > 0) patientEdits.addAll(snap.documents)
                    editedRead = true
                    editOk = true
                }
            }
        }

        // «السحابة مش متزامنة»: الجولة دي فيها قراية فشلت، فالأرقام اللي على التليفون
        // ممكن تكون أقدم من السحابة. قبل كده كان الفشل بيتسجل في سجل الأخطاء وبس —
        // الدكتور شايف التطبيق شغال ومحدش بيقوله إنه مش متزامن.
        //
        // والمرة: مفتاح واحد، مرة في الساعة، وبيرجع يبلّغ أول ما الجولة تنجح وتفشل
        // تاني ([NotifyGate.clear]). من غير كده كان يوم شبكة وحشة = ٩٦ إشعار.
        if (failed.isNotEmpty()) {
            NotifyGate.once(
                applicationContext,
                KEY_CLOUD,
                CLOUD_GAP_MS,
                "السحابة مش متزامنة",
                "قراية " + failed.size + " مجموعة فشلت — الأرقام اللي على التليفون ممكن تكون قديمة",
                "diagnostics"
            )
        } else {
            NotifyGate.clear(applicationContext, KEY_CLOUD)
        }

        // كل الاستعلامات اللي اتحاولت وقعت = جولة فاشلة، إعادة محاولة.
        // جزء ناجح = بنكمّل بيه، والعلامات بتتقدم للمجموعات اللي قريت بس.
        if (attempted > 0 && read.isEmpty() && !editOk) return Result.retry()

        // العلامة بتتقدم للمجموعات اللي قريت، وبعد القراية مش قبلها.
        for (name in read) setLastSync(applicationContext, signedIn.uid, name, runAt)
        if (editedRead) setPatientEdit(applicationContext, signedIn.uid, runAt)

        // قراءة كاملة نجحت: دي الحقيقة اللي الشاشة بتعرضها.
        NotifyHealth.check(applicationContext, "المزامنة")

        // تعديلات المرضى بتتبعت الأول: مسارها مختلف عن الحجوزات والدفعات (حدث لكل
        // تعديل، مش لكل سجل جديد).
        postPatientEdits(patientEdits, signedIn.uid)

        // الخصم كمان: `discounts` في [EventFeed.WATCHED] ومستمع التطبيق المفتوح
        // بيبلّغ عنه، فلو المزامنة مابلّغتش عنه كان بيضيع لما التطبيق مقفول.
        val events = found.filterKeys { it == "bookings" || it == "payments" || it == "discounts" }
        if (events.isEmpty()) return Result.success()   // مفيش جديد: مفيش إشعار

        postEvents(events)
        return Result.success()
    }

    /**
     * تعديل ملف مريض — من نفس مسار المستمع اللحظي ([EventPoster])، وبنفس مفتاح
     * [EventLog] بالحرف: `patients:<id>:<updatedAt>`. يعني التعديل اللي اتقال والتطبيق
     * مفتوح مايتقالش تاني من هنا، والعكس.
     *
     * واللي عدّله صاحب الجهاز ده مايتقالش، واللي مالوش `updatedBy` (سجل قديم أو تعديل
     * من صفحة قديمة) مايتخمّنش صاحبه — فمفيش إشعار بدل إشعار غلط.
     */
    private suspend fun postPatientEdits(docs: List<DocumentSnapshot>, uid: String) {
        val ctx = applicationContext
        for (doc in docs) {
            val by = doc.getString("updatedBy").orEmpty()
            if (by.isBlank() || by == uid) continue
            val key = EventLog.key("patients", doc.id, doc.getString(EventFeed.CHANGE_FIELD).orEmpty())
            if (EventLog.wasSeen(ctx, key)) continue
            EventLog.markSeen(ctx, key)
            EventPoster.post(ctx, "patients", doc)
        }
    }

    /**
     * حدث لكل حجز ودفعة — من نفس المسار اللي المستمع اللحظي بيستخدمه ([EventPoster])،
     * ومفتاح [EventLog] بيمنع نفس الحدث إنه يتقال مرتين: مرة من المستمع والتطبيق مفتوح،
     * ومرة من هنا بعد ما يتقفل.
     */
    private suspend fun postEvents(found: Map<String, List<DocumentSnapshot>>) {
        val ctx = applicationContext
        for (entry in found) {
            for (doc in entry.value) {
                val key = EventLog.key(entry.key, doc)
                if (EventLog.wasSeen(ctx, key)) continue
                EventLog.markSeen(ctx, key)
                EventPoster.post(ctx, entry.key, doc)
            }
        }
    }
}

/** هل التطبيق في المقدمة؟ المزامنة مابتحصلش وهو مفتوح. */
object Foreground {
    @Volatile
    var active: Boolean = false
}

/**
 * جدولة المزامنة: كل 15 دقيقة، وده أقل فاصل بيسمح بيه أندرويد.
 *
 * المقايضة مكتوبة هنا بالكلام الصريح: «التطبيق حي وهو مقفول» معناها فحص دوري، وأندرويد
 * مابيسمحش بيه أسرع من كل ربع ساعة. كل جولة = 10 استعلامات (استعلام فاضي بيتحسب قراءة
 * واحدة)، يعني أقل حاجة حوالي 960 قراءة في اليوم لو الشغل شغال على طول. الجدولة بتتحط
 * بس لما يبقى فيه حساب مسجّل (MainActivity)، وبتتشال عند الخروج.
 */
object SyncSchedule {

    const val NAME = "clinic-sync-15m"

    fun ensure(ctx: Context) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        val req = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun cancel(ctx: Context) {
        // نفس حارس ensure بالحرف. من غير السطر ده، نسخة العرض (DEMO_MODE) بتنادي
        // WorkManager مش متهيّأ — وده كان بيرمي IllegalStateException في الاختبار
        // وفي أي مسار بيوقف المزامنة على نسخة مافهاش Worker.
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        WorkManager.getInstance(ctx).cancelUniqueWork(NAME)
    }
}

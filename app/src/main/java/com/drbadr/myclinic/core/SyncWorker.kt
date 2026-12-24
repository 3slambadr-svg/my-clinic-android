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
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/**
 * المزامنة في الخلفية — «التطبيق حي حتى وهو مقفول» (كلامه، 24/12 04:46).
 *
 * القواعد، وكلها من كلامه هو:
 *  - **مفيش تحميل كامل.** كل مجموعة بتتقرأ **بالجديد بس**: مستندات `updatedAt` أحدث من
 *    آخر مزامنة محفوظة للمجموعة دي. تحميل تسع مجموعات كل ربع ساعة كان هيحرق حصة القراءة
 *    اليومية، وده اللي طلب صراحة إنه مايتكررش.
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
        private const val KEY = "last:"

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
        if (Foreground.active) return Result.success()

        val clinic = Cloud.db().document(Cloud.CLINIC_PATH)
        val runAt = Instant.now().toString()
        var failed: String? = null
        val found = mutableMapOf<String, List<DocumentSnapshot>>()

        for (name in COLLECTIONS) {
            val since = lastSync(applicationContext, signedIn.uid, name) ?: continue   // أول جولة: بتثبت العلامة بس
            val snap = try {
                clinic.collection(name)
                    .whereGreaterThan("updatedAt", since)
                    .orderBy("updatedAt", Query.Direction.ASCENDING)
                    .limit(50)
                    .get()
                    .await()
            } catch (e: Exception) {
                failed = "$name: ${e.message}"
                break
            }
            if (snap.size() > 0) found[name] = snap.documents
        }

        if (failed != null) {
            // ممنوع نقدّم العلامة. الجولة الجاية بتحاول من نفس النقطة.
            Diagnostics().record("SYNC", "مزامنة فشلت", failed)
            return Result.retry()
        }

        // العلامة بتتقدم **بعد** ما كل الاستعلامات نجحت، مش قبلها.
        for (name in COLLECTIONS) setLastSync(applicationContext, signedIn.uid, name, runAt)

        val events = found.filterKeys { it == "bookings" || it == "payments" }
        if (events.isEmpty()) return Result.success()   // مفيش جديد: مفيش إشعار

        postEvents(events)
        return Result.success()
    }

    /**
     * حدث لكل حجز ودفعة. الإشعار نصه مسموح، والسجل بياخد التفاصيل:
     * اسم المريض والمبلغ ومين سجّلها — الدكتور بيشوف التفاصيل، والمساعد اسم ومبلغ بس.
     */
    private suspend fun postEvents(found: Map<String, List<DocumentSnapshot>>) {
        val ctx = applicationContext
        val role = DeviceRegistry.role(ctx)

        for (doc in found["bookings"].orEmpty()) {
            val by = text(doc, "by").ifBlank { text(doc, "recordedBy") }
            val name = text(doc, "patientName").ifBlank { patientName(text(doc, "patientId")) }
            val details = EventDetails.booking(
                name = name,
                day = day(text(doc, "date")),
                time = text(doc, "time"),
                service = text(doc, "serviceName"),
                by = by
            )
            NotificationCenter.event(ctx, NotifyText.KIND_BOOKING, by, details, "bookings")
        }

        for (doc in found["payments"].orEmpty()) {
            val by = text(doc, "by").ifBlank { text(doc, "recordedBy") }
            val name = patientName(text(doc, "patientId"))
            val details = EventDetails.payment(
                role = role,
                name = name,
                paid = money(doc.get("amount")),
                method = text(doc, "method"),
                by = by
            )
            NotificationCenter.event(ctx, NotifyText.KIND_PAYMENT, by, details, "accounts")
        }
    }

    private fun text(doc: DocumentSnapshot, key: String): String = doc.getString(key).orEmpty()

    /** التاريخ في المستند «YYYY-MM-DD»، والعرض «dd/MM/yyyy» زي كل التطبيق. */
    private fun day(raw: String): String {
        if (raw.isBlank()) return ""
        val parsed = try {
            LocalDate.parse(raw)
        } catch (e: Exception) {
            return raw
        }
        return Fmt.date(parsed)
    }

    private fun money(raw: Any?): String {
        val value = (raw as? Number)?.toDouble() ?: 0.0
        return Fmt.money(value)
    }

    /** الدفعة مابتحملش اسم المريض في المستند — قراية واحدة للمريض، ومش أكتر. */
    private suspend fun patientName(id: String): String {
        if (id.isBlank()) return ""
        return try {
            Cloud.db().document(Cloud.CLINIC_PATH).collection("patients").document(id)
                .get().await().getString("name").orEmpty()
        } catch (e: Exception) {
            ""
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
        WorkManager.getInstance(ctx).cancelUniqueWork(NAME)
    }
}

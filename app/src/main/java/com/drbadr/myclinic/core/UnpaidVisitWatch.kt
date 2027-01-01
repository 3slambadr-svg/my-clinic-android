package com.drbadr.myclinic.core

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.drbadr.myclinic.BuildConfig
import kotlinx.coroutines.tasks.await
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * زيارة خلصت من غير دفع ومن غير متابعة — إشعار للمدير.
 *
 * الطلب (الدكتور، ٢٨/١٢): مريض حضر، الزيارة اتسجلت، مفيش دفعة، ومفيش متابعة. الفلوس
 * بتضيع من غير ما حد ياخد باله، لأن الشاشة قالت «تم».
 *
 * **ومين بيسجّل مش شرط.** الحالة اللي بتخسّر فلوس كل يوم هي المساعد: مسار المساعد
 * بيسجّل الزيارة بصفر فلوس (هو مش شايف الفلوس أصلاً)، فمفيش «دفعة» ومفيش حد بيسأل.
 * فالإشعار **مابيتبعتش من الشاشة اللي سجّلت** — بيتبعت من جهاز المدير، من فحص على
 * بيانات السحابة، عشان يوصل مهما كان اللي سجّل ومهما كان التطبيق مقفول.
 *
 * والفحص نفسه في [SweepWorker] كل نص ساعة، ومعاه فحص أسعار الخدمات.
 */
object UnpaidVisit {

    /** المهلة قبل الإشعار: الحساب ممكن يتكتب على مرحلتين (زيارة ثم دفعة). */
    const val GRACE_MINUTES = 30L

    /** زيارة النهاردة اللي محتاجة تنبيه. */
    data class Row(
        val id: String,
        val patientId: String,
        val at: Instant,
        val isFollowUp: Boolean
    )

    /**
     * الزيارات اللي لسه محتاجة إشعار.
     *
     * [paidVisitIds] = الزيارات اللي عليها دفعة (من `payments.visitId`).
     * [patientsInFollowUp] = المرضى اللي ليهم متابعة مفتوحة مستحقة النهاردة أو بعدها.
     *
     * وشرط المتابعة **شرط مش تحسين**: مريض في متابعة مش مدين (قرار الدكتور ٢١/١٢).
     * والزيارة اللي هي نفسها متابعة (`isFollowUp`) مش «فلوس ضايعة».
     */
    fun due(
        visits: List<Row>,
        paidVisitIds: Set<String>,
        patientsInFollowUp: Set<String>,
        now: Instant,
        graceMinutes: Long = GRACE_MINUTES
    ): List<Row> = visits.filter { v ->
        !v.isFollowUp &&
            v.id !in paidVisitIds &&
            v.patientId !in patientsInFollowUp &&
            Duration.between(v.at, now).toMinutes() >= graceMinutes
    }

    /**
     * **الاسم في العنوان** (قراره 28/12 23:34: كل إشعار يقول إيه ومين). الاسم كان
     * بيتقرا من مستند المريض وبعدين يترمي في سطر السجل، والشاشة تقول «افتح الحسابات».
     */
    fun title(name: String): String = "زيارة من غير دفع — " + name.ifBlank { "من غير اسم" }

    /** اللي بيبان على الشاشة: إيه اللي حصل. مفيش سطر بيوعد بتفاصيل. */
    fun body(): String = "مفيش دفعة اتسجلت ومفيش متابعة"

    /** سطر السجل المحلي على جهاز المدير: الاسم واليوم. */
    fun detail(patientName: String, at: Instant): Pair<String, String> {
        val name = patientName.ifBlank { "من غير اسم" }
        val day = Fmt.date(at.atZone(ZoneId.systemDefault()).toLocalDate())
        return ("زيارة من غير دفع: " + name) to ("يوم " + day)
    }
}

/**
 * أسعار الخدمات: الفحص بيقارن السعر اللي في السحابة بآخر سعر شافه جهاز المدير.
 *
 * ليه مقارنة مش «updatedAt»: **الصفحة مابتكتبش `updatedBy`** (ومش مضمون إنها بتكتب
 * `updatedAt`) في مستند الخدمة، فمستمع على `updatedAt` كان بيعدّي تعديلات الصفحة —
 * والدكتور بيعدّل الأسعار من الصفحة. السعر نفسه هو الحقيقة اللي تهم، فبنقارنه.
 *
 * أول فحص = خط أساس بس (مفيش إشعار): الجهاز الجديد مايعرفش الأسعار القديمة، والتنبيه
 * على كل خدمة موجودة أول مرة بيبقى ضوضاء مش خبر.
 */
/**
 * اسم المريض من **الكاش المحلي** الأول.
 *
 * قراية مستند لكل زيارة من السيرفر كانت أغلى بند في الجولة دي (٣٥٠+ قراءة كل ٣٠
 * دقيقة). الاسم عمره ما بيتغيّر في الزيارة الواحدة، والجهاز بيراه أول ما بيفتح
 * التطبيق. الكاش بيغطي الحالة العادية بـ**صفر قراءات**؛ والسيرفر بيتسأل بس لو
 * المستند مش على الجهاز (جهاز جديد، أو مريض اتضاف من الصفحة).
 */
private suspend fun patientName(
    clinic: com.google.firebase.firestore.CollectionReference,
    patientId: String
): String {
    if (patientId.isBlank()) return ""
    val cached = runCatching {
        clinic.document(patientId).get(com.google.firebase.firestore.Source.CACHE).await()
    }.getOrNull()
    val fromCache = cached?.takeIf { it.exists() }?.getString("name").orEmpty()
    if (fromCache.isNotBlank()) return fromCache
    return runCatching {
        clinic.document(patientId).get().await().getString("name").orEmpty()
    }.getOrDefault("")
}

object ServicePrices {

    private const val PREFS = "clinic_service_prices"
    private const val K_PRICES = "prices"
    private const val K_CHECKED_AT = "checked_at"
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    /**
     * JSON مش نص مفصول: كل قراءة نص لرقم في التطبيق ده لازم تعدّي على مُطبّع أرقام
     * (تليفون مصري بيكتب ٠-٩)، و`JSONObject` بيقرا الرقم زي ما اتكتب — والسعر هنا
     * بيتكتب بواحد، مش بإيد حد.
     */
    fun load(ctx: Context): Map<String, Double> {
        val raw = prefs(ctx).getString(K_PRICES, "{}").orEmpty()
        val obj = runCatching { org.json.JSONObject(raw) }.getOrNull() ?: return emptyMap()
        val out = mutableMapOf<String, Double>()
        for (key in obj.keys()) {
            val price = obj.optDouble(key, -1.0)
            if (price >= 0.0) out[key] = price
        }
        return out
    }

    /** فحص الأسعار جاي دلوقتي؟ مرة كل ٢٤ ساعة، ومش قبل أول فحص. */
    fun dueForCheck(ctx: Context): Boolean =
        dueForCheck(prefs(ctx).getLong(K_CHECKED_AT, 0L), System.currentTimeMillis())

    /** القرار نفسه بلا سياق — عشان يتقاس لوحده. */
    fun dueForCheck(lastChecked: Long, now: Long): Boolean = now - lastChecked >= DAY_MS

    fun markChecked(ctx: Context) {
        prefs(ctx).edit().putLong(K_CHECKED_AT, System.currentTimeMillis()).apply()
    }

    fun save(ctx: Context, prices: Map<String, Double>) {
        val obj = org.json.JSONObject()
        for ((id, price) in prices) runCatching { obj.put(id, price) }
        prefs(ctx).edit().putString(K_PRICES, obj.toString()).apply()
    }

    /** الخدمات اللي سعرها اتغيّر فعلاً. [previous] فاضي = أول فحص، مفيش مقارنة. */
    fun changed(previous: Map<String, Double>, current: Map<String, Double>): List<String> {
        if (previous.isEmpty()) return emptyList()
        return current.keys.filter { id ->
            val before = previous[id] ?: return@filter false
            before != current[id]
        }
    }

    fun title(): String = "سعر خدمة اتغيّر"

    /** مفيش مبلغ في النص: المبلغ في سطر السجل على جهاز المدير. */
    fun body(by: String): String =
        if (by.isBlank()) "اتغيّر من الصفحة أو من جهاز تاني — افتح الأسعار"
        else "غيّرها: " + by + " — افتح الأسعار"

    fun detail(name: String, price: Double, by: String): Pair<String, String> {
        val who = if (by.isBlank()) "مش معروف مين" else by
        return ("خدمة: " + name.ifBlank { "من غير اسم" }) to ("السعر دلوقتي " + Fmt.money(price) + " · " + who)
    }

    fun clear(ctx: Context) {
        prefs(ctx).edit().remove(K_PRICES).apply()
    }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

/**
 * الفحص الدوري على جهاز المدير: الزيارات اللي من غير دفع، وأسعار الخدمات.
 *
 * كل نص ساعة، وأربع استعلامات بس، وعلى جهاز المدير وحده:
 *  - زيارات النهاردة (`date == today`) — الحقل اللي الصفحة والتطبيق بيكتبوه.
 *  - دفعات النهاردة → معرّفات الزيارات اللي عليها فلوس.
 *  - متابعات مستحقة النهاردة أو بعدها، مفتوحة → المرضى اللي مش مدينين.
 *  - الخدمات كلها (كوليكشن صغير) → مقارنة بالسعر المخزّن.
 *
 * **مابيقراش `createdAt`** زي المستمع: تاريخ الزيارة ممكن يكون النهاردة الساعة ١٢
 * واتسجلت ٢، فالاستعلام على `createdAt` كان بيعدّيها. وبيشتغل والتطبيق مقفول،
 * وبيشوف شغل المساعد والصفحة زي شغل الدكتور.
 */
class SweepWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return Result.success()
        val app = applicationContext
        if (!NotifyGate.isManager(app)) return Result.success()
        if (!Cloud.init(app)) return Result.success()
        if (AuthGate.current() !is CloudAuth.SignedIn) return Result.success()

        return try {
            val clinic = Cloud.db().document(Cloud.CLINIC_PATH)
            val today = LocalDate.now()
            val todayText = today.toString()

            val visitDocs = clinic.collection("visits")
                .whereEqualTo("date", todayText).limit(50).get().await().documents
            val paidVisitIds = clinic.collection("payments")
                .whereEqualTo("date", todayText).limit(100).get().await().documents
                .map { it.getString("visitId").orEmpty() }
                .filter { it.isNotBlank() }
                .toSet()
            val followUpPatients = clinic.collection("followups")
                .whereGreaterThanOrEqualTo("date", todayText).limit(100).get().await().documents
                .filter { d ->
                    val done = d.getBoolean("done") ?: false
                    val cancelled = d.getBoolean("cancelled") ?: false
                    !done && !cancelled
                }
                .mapNotNull { it.getString("patientId") }
                .toSet()

            val rows = visitDocs.mapNotNull { d ->
                val at = runCatching { Instant.parse(d.getString("createdAt").orEmpty()) }.getOrNull()
                    ?: return@mapNotNull null
                UnpaidVisit.Row(
                    id = d.id,
                    patientId = d.getString("patientId").orEmpty(),
                    at = at,
                    isFollowUp = d.getBoolean("followUp") ?: false
                )
            }
            for (v in UnpaidVisit.due(rows, paidVisitIds, followUpPatients, Instant.now())) {
                val name = patientName(clinic.collection("patients"), v.patientId)
                // مفتاح الزيارة: إشعار واحد لكل زيارة، مهما دار الفحص.
                NotifyGate.once(
                    app,
                    "unpaid:" + v.id,
                    Long.MAX_VALUE / 4,
                    UnpaidVisit.title(name),
                    UnpaidVisit.body(),
                    "accounts",
                    listOf(UnpaidVisit.detail(name, v.at))
                )
            }

            // أسعار الخدمات: نفس الفحص، **بس مرة في اليوم**.
            //
            // الدكتور ٣٠/١٢: حصة فايرستور خلصت. الجولة دي كل ٣٠ دقيقة، وكانت بتقرا
            // لحد ٢٠٠ مستند خدمة كل مرة = ~٩٦٠٠ قراءة في اليوم على حاجة **بتتغيّر
            // بالسنة**. الأسعار بتتقرا مرة كل ٢٤ ساعة؛ اللي بينهم بيقارن على المحفوظ.
            val servicesDue = ServicePrices.dueForCheck(app)
            val services = if (servicesDue) {
                clinic.collection("services").limit(200).get().await().documents
            } else {
                emptyList()
            }
            val current = services.mapNotNull { d ->
                val price = (d.get("price") as? Number)?.toDouble() ?: return@mapNotNull null
                d.id to price
            }.toMap()
            val previous = ServicePrices.load(app)
            if (servicesDue) ServicePrices.markChecked(app)
            for (id in ServicePrices.changed(previous, current)) {
                val doc = services.firstOrNull { it.id == id } ?: continue
                val byUid = doc.getString("updatedBy").orEmpty()
                if (byUid.isNotBlank() && byUid == me()) continue
                val by = if (byUid.isBlank()) "" else userName(app, byUid)
                NotifyGate.once(
                    app,
                    "price:" + id + ":" + current[id],
                    Long.MAX_VALUE / 4,
                    ServicePrices.title(),
                    ServicePrices.body(by),
                    "settings",
                    listOf(ServicePrices.detail(doc.getString("name").orEmpty(), current[id] ?: 0.0, by))
                )
            }
            ServicePrices.save(app, current)

            // **الحجوزات اللي سعرها لسه مش معروف** (اتكتبت من جهاز مساعد، والمساعد
            // مابيشوفش أسعار). الجهاز ده بتاع المدير، فبيقرا السعر الحقيقي من
            // `services/{id}` وبيحطه على الحجز — وبيشيل العلامة. من غير كده الزيارة
            // بتتحاسب بصفر والفلوس بتضيع في صمت.
            val pending = clinic.collection("bookings")
                .whereEqualTo("pricePending", true).limit(50).get().await().documents
            if (pending.isNotEmpty()) {
                val priced = clinic.collection("services").limit(200).get().await().documents
                    .mapNotNull { d ->
                        val price = (d.get("price") as? Number)?.toDouble() ?: return@mapNotNull null
                        d.id to price
                    }.toMap()
                for (doc in pending) {
                    val serviceId = doc.getString("serviceId").orEmpty()
                    val patch = pendingPricePatch(
                        serviceId, doc.getString("serviceName").orEmpty(), priced[serviceId]
                    ) ?: continue
                    runCatching {
                        doc.reference.set(
                            patch + mapOf(
                                "priceFilledAt" to java.time.Instant.now().toString(),
                                "priceFilledBy" to me()
                            ),
                            com.google.firebase.firestore.SetOptions.merge()
                        ).await()
                    }.onFailure { Diag.record("SWEEP", "سعر حجز ماتكتبش", it.message ?: "") }
                }
            }
            Result.success()
        } catch (e: Exception) {
            Diag.record("SWEEP", "الفحص الدوري فشل", e.message ?: e.javaClass.simpleName)
            Result.retry()
        }
    }

    private fun me(): String = runCatching { Cloud.auth().currentUser?.uid.orEmpty() }.getOrDefault("")

    // القواعد (١/١ ٦:٠٢ ص) بتسمح للأدمن يقرا `users/{uid}` — فالأدمن بيجيب الاسم،
    // والمساعد بيسيبه فاضي (القواعد بترفض له، والرفض كان بيوقّع الإشعار كله).
    // نفس تصليح `EventPoster.userName` بالحرف.
    private suspend fun userName(ctx: Context, uid: String): String = try {
        val mine = Cloud.auth().currentUser
        if (mine != null && mine.uid == uid) (mine.displayName ?: "").trim()
        else if (DeviceRegistry.role(ctx) == Role.ADMIN) {
            Cloud.db().document(Cloud.CLINIC_PATH).collection("users").document(uid)
                .get().await().getString("name").orEmpty()
        } else ""
    } catch (e: Exception) {
        ""
    }
}

/** الجدولة: كل نص ساعة، من غير شرط شبكة، على جهاز المدير. */
object SweepSchedule {

    const val NAME = "clinic-sweep-30m"

    fun ensure(ctx: Context) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        val req = PeriodicWorkRequestBuilder<SweepWorker>(30, TimeUnit.MINUTES)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun cancel(ctx: Context) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        WorkManager.getInstance(ctx).cancelUniqueWork(NAME)
    }
}

package com.drbadr.myclinic.core

import android.content.Context
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.tasks.await
import java.time.Instant
import java.time.LocalDate

/**
 * تنبيه واحد لحجز أو دفعة — من مستند السحابة، سواء جه من المستمع اللحظي
 * ([EventFeed]) أو من المزامنة ([SyncWorker]).
 *
 * النص المسموح من [NotifyText]، والتفاصيل (اسم ومبلغ ومين سجّل) في السجل المحلي
 * من [EventDetails] — الدكتور بيشوف التفاصيل، والمساعد اسم ومبلغ بس.
 *
 * وفيه كمان الأحداث اللي **للمدير بس** (٢٨/١٢): تعديل ملف مريض وخصم. الاتنين
 * مابيوصلوش لجهاز مساعد، واسم المريض والمبلغ فيهم بيتسجلوا في السجل المحلي مش في
 * نص الإشعار — نفس قاعدة الحجز والدفعة بالحرف (SPEC 12.3، فحص S12).
 */
object EventPoster {

    suspend fun post(ctx: Context, collection: String, doc: DocumentSnapshot) {
        val role = DeviceRegistry.role(ctx)
        // المبلغ بيبان للي معاه صلاحية «الحسابات» — المدير دايمًا، والمساعد لو المفتاح معاه.
        val canSeeMoney = role == Role.ADMIN || DeviceRegistry.canSeeAccounts(ctx)
        when (collection) {
            "bookings" -> {
                val by = text(doc, "by").ifBlank { text(doc, "recordedBy") }
                val name = text(doc, "patientName").ifBlank { patientName(ctx, text(doc, "patientId")) }
                val details = EventDetails.booking(
                    canSeeMoney = canSeeMoney,
                    name = name,
                    day = day(text(doc, "date")),
                    time = text(doc, "time"),
                    service = text(doc, "serviceName"),
                    by = by,
                    price = money(doc.get("price"))
                )
                NotificationCenter.event(ctx, NotifyText.KIND_BOOKING, by, details, "bookings")
                noteLatency(ctx, doc)
                alertWorker(
                    AlertText.booking(
                        name = name,
                        service = text(doc, "serviceName"),
                        price = num(doc, "price"),
                        discount = num(doc, "discount"),
                        time = text(doc, "time"),
                        date = text(doc, "date"),
                        by = by
                    ),
                    collection, doc.id
                )
            }
            "payments" -> {
                // **اللي سجّل الدفعة مابيتنبّهش على دفعة نفسه.** قبل كده مفيش أي مقارنة
                // هنا خالص، فالدكتور كان بيوصله إشعار على كل دفعة بيسجلها بنفسه كأن
                // حد تاني عملها. المقارنة **بالـuid** (`updatedBy` اللي `FirestoreRepo`
                // بيكتبه مع كل دفعة) مش بالاسم: الاسم ممكن يتكرر أو يتغيّر، والاسم في
                // `by` هو اسم اللي سجّل مش معرّفه.
                //
                // و`updatedBy` فاضي = الدفعة جاية من الصفحة ومش عارفين كاتبها — بنبعت
                // بدل ما نبلع إشعار حقيقي. غياب الدليل مش دليل.
                val authorUid = text(doc, "updatedBy")
                if (authorUid.isNotBlank() && authorUid == me()) return
                val by = text(doc, "by").ifBlank { text(doc, "recordedBy") }
                val name = patientName(ctx, text(doc, "patientId"))
                val details = EventDetails.payment(
                    canSeeMoney = canSeeMoney,
                    name = name,
                    paid = money(doc.get("amount")),
                    method = text(doc, "method"),
                    by = by
                )
                NotificationCenter.event(ctx, NotifyText.KIND_PAYMENT, by, details, "accounts")
                noteLatency(ctx, doc)
                alertWorker(
                    AlertText.payment(
                        name = name,
                        amount = num(doc, "amount"),
                        method = text(doc, "method"),
                        date = text(doc, "date"),
                        by = by
                    ),
                    collection, doc.id
                )
            }
            // ملف مريض اتعدّل أو اتعمل: **للمدير بس**. اسم اللي في الإشعار هو اسم
            // المساعد اللي عدّل، مش اسم المريض — نص الإشعار ممنوع يشيل اسم مريض
            // (SPEC 12.3، وفحص S12)، والاسم بيتسجل في السجل المحلي ورا القفل.
            "patients" -> if (role == Role.ADMIN) patientEdited(ctx, doc)
            // خصم: للمدير بس، والمبلغ في السجل المحلي مش في الإشعار.
            "discounts" -> if (role == Role.ADMIN) discountAdded(ctx, doc)
        }
    }

    /**
     * مساعد حطّ خصم — الدكتور يعرف الاسم والمبلغ ومين في الإشعار نفسه
     * (طلبه 28/12 23:34: «خصم — الاسم / المبلغ · سجّله فلان»).
     *
     * المفتاح معرّف الخصم نفسه: الخصم بيتسجّل مرة واحدة، وإعادة قراءته (من المستمع
     * أو من المزامنة) مابتكرّرش الإشعار — [EventLog] بيمنعها قبل كده، والمفتاح
     * الثابت بيمنع الشريط إنه يمتلي لو اتعاد.
     */
    /**
     * نفس نص الإشعار المحلي (من [NotifyText]، مصدر واحد) بيتحول لتنبيه لحظي على
     * الـWorker. الفشل مالوش أي أثر على الحفظ: [WorkerPost] بتعمل `launch` وبترجع،
     * ولو فشلت بتروح للسكريبت زي الأول.
     */
    private fun alertWorker(text: String, collection: String, id: String) {
        if (text.isBlank()) return
        WorkerPost.post(text, collection, id)
    }

    /** رقم من المستند — غير صالح أو مش موجود = `null` (مش صفر). */
    private fun num(doc: DocumentSnapshot, key: String): Double? {
        val v = (doc.get(key) as? Number)?.toDouble() ?: return null
        return if (v.isFinite()) v else null
    }

    /**
     * قياس «الكتابة → الإشعار ظهر»: من `createdAt` بتاع المستند لحد لحظة العرض.
     *
     * لو الحدث اتسجل على نفس التليفون (وهو اللي بيقيسه الدكتور: يسجّل حجز ويستنى
     * التنبيه) فالرقم ده هو المسافة الحقيقية من الحفظ للتنبيه، من غير ساعة تانية
     * ولا تخمين. الطابع اللي مش ISO-8601 (مكتوب بإيد أو من مصدر قديم) بيتجاهل.
     */
    private fun noteLatency(ctx: Context, doc: DocumentSnapshot) {
        val at = text(doc, "createdAt").ifBlank { text(doc, "updatedAt") }
        val t = runCatching { Instant.parse(at).toEpochMilli() }.getOrNull() ?: return
        NotifyHealth.recordLatency(ctx, System.currentTimeMillis() - t)
    }

    private suspend fun discountAdded(ctx: Context, doc: DocumentSnapshot) {
        // الخصم اللي سجّله هو بنفسه مابيتقالوش على نفسه، واللي مالوش `updatedBy`
        // (الصفحة مابتكتبهوش) مابنخمّنش صاحبه — فمفيش إشعار بدل إشعار غلط.
        val byUid = text(doc, "updatedBy")
        if (byUid.isBlank() || byUid == me()) return
        val by = userName(ctx, byUid)
        val name = patientName(ctx, text(doc, "patientId"))
        val amount = money(doc.get("amount"))
        // **العنوان فيه الاسم، والسطر فيه المبلغ ومين** (طلبه 28/12 23:34). الاسم
        // مكانه العنوان زي كل نصوص التطبيق — قبل كده كان «خصم جديد» والاسم في السطر.
        val title = "خصم — " + name.ifBlank { "على حساب" }
        val body = listOf(amount, if (by.isBlank()) "" else "سجّله " + by)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        NotificationCenter.reminder(
            ctx,
            "disc:" + doc.id,
            title,
            body,
            "accounts",
            listOf(title to amount),
            // الخصم فلوس: مابيتعرضش على شاشة القفل (طلب ٢/١ ١٥:٥٢).
            money = true
        )
        alertWorker(
            AlertText.discount(name, num(doc, "amount"), text(doc, "date")),
            "discounts", doc.id
        )
    }

    /**
     * مساعد عدّل ملف مريض (أو عمله) — **«تعديل ملف — منى» / «عدّله سارة»**
     * (طلبه 28/12 23:34)، و«ملف جديد — منى» / «عمله سارة» للملف الجديد.
     *
     * **إيه اللي اتغيّر مش معروف هنا:** اللي واصل هو الحالة الجديدة بس، من غير نسخة
     * قديمة نقارن بيها — فالسطر بيقول اللي يعرفه (مين) وبس، بدل ما يخمّن.
     */
    private suspend fun patientEdited(ctx: Context, doc: DocumentSnapshot) {
        val by = userName(ctx, text(doc, "updatedBy"))
        val name = text(doc, "name")
        val fresh = isNew(text(doc, "createdAt"), text(doc, "updatedAt"))
        val title = (if (fresh) "ملف جديد — " else "تعديل ملف — ") + name.ifBlank { "من غير اسم" }
        val body = when {
            by.isBlank() -> ""
            fresh -> "عمله " + by
            else -> "عدّله " + by
        }
        val line = (if (fresh) "أضاف ملف: " else "عدّل ملف: ") + name.ifBlank { "من غير اسم" }
        NotificationCenter.reminder(
            ctx,
            "pat:" + doc.id + ":" + text(doc, "updatedAt"),
            title,
            body,
            "patients",
            listOf(line to ("سجّله: " + by).trim())
        )
        alertWorker(
            if (fresh) AlertText.patientNew(name) else AlertText.patientEdit(name),
            "patients", doc.id
        )
    }

    /**
     * اسم صاحب الحساب من مستند عضويته — **قراية واحدة** لكل حساب في عمر العملية.
     * المستند نفسه اللي شاشة المستخدمين بتقراه، ومابيتقراش غير لما يبقى فيه حدث
     * بيخصه.
     */
    private suspend fun userName(ctx: Context, uid: String): String {
        if (uid.isBlank() || !Cloud.isReady()) return ""
        names[uid]?.let { return it }
        // القواعد (١/١ ٦:٠٢ ص) بتسمح بقراءة `users/{uid}` **للأدمن** أو لصاحب المستند.
        // فالأدمن بيقرا وبيجيب الاسم — والاسم ده هو «سجّله فلان» / «عدّله فلان» اللي
        // الدكتور طلبه ٢٨/١٢، وكان اختفى لما القراءة اتشالت كلها (31e62e98).
        // المساعد مابيقراش: القواعد بترفض له، والرفض كان بيوقّع الإشعار كله — فبيسيب
        // الاسم فاضي زي دلوقتي، ومحدش بياخد permission-denied.
        return try {
            val mine = Cloud.auth().currentUser
            if (mine != null && mine.uid == uid) {
                val n = (mine.displayName ?: "").trim()
                if (n.isNotBlank()) { names[uid] = n; return n }
            }
            if (DeviceRegistry.role(ctx) == Role.ADMIN) {
                val n = Cloud.db().document(Cloud.CLINIC_PATH).collection("users")
                    .document(uid).get().await().getString("name").orEmpty()
                if (n.isNotBlank()) { names[uid] = n; return n }
            }
            ""
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * ملف جديد ولا تعديل؟ في الإنشاء `createdAt` و`updatedAt` بيتكتبوا في نفس اللحظة،
     * فالفارق بينهم أقل من ثواني. أي فشل في القراءة = «تعديل» — الوصف الأعم، ومابيوعدش
     * بحاجة غلط.
     */
    private fun isNew(created: String, updated: String): Boolean {
        if (created.isBlank()) return false
        if (updated.isBlank()) return true
        return try {
            val c = Instant.parse(created)
            val u = Instant.parse(updated)
            Math.abs(u.toEpochMilli() - c.toEpochMilli()) < 5_000L
        } catch (e: Exception) {
            false
        }
    }

    /** أسماء الحسابات اللي شفناها في العملية دي — مفتاحها uid. */
    private val names = java.util.concurrent.ConcurrentHashMap<String, String>()

    /** حساب الجهاز ده — عشان الأحداث اللي عملها هو نفسه ماتتبلّغش له. */
    private fun me(): String = try {
        if (Cloud.isReady()) Cloud.auth().currentUser?.uid.orEmpty() else ""
    } catch (e: Exception) {
        ""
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
        val value = (raw as? Number)?.toDouble() ?: return ""
        // Missing or invalid numbers must not become a plausible zero, and a negative
        // value must not be shown as positive because Money.textOf formats absolute value.
        if (!value.isFinite()) return ""
        // صفر مش «0 ج.م»: الحجز اللي مالوش سعر مايقولش صفر — بيقول مفيش سعر.
        if (value == 0.0) return ""
        // والسالب بيتكتب بعلامته، مش موجب (إشعار خصم).
        if (value < 0.0) return "-" + Fmt.money(-value)
        return Fmt.money(value)
    }

    /** الدفعة مابتحملش اسم المريض في المستند — قراية واحدة للمريض، ومش أكتر. */
    private suspend fun patientName(ctx: Context, id: String): String {
        if (id.isBlank() || !Cloud.isReady()) return ""
        return try {
            Cloud.db().document(Cloud.CLINIC_PATH).collection("patients").document(id)
                .get().await().getString("name").orEmpty()
        } catch (e: Exception) {
            ""
        }
    }
}

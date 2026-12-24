package com.drbadr.myclinic.core

import android.content.Context
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

/**
 * تنبيه واحد لحجز أو دفعة — من مستند السحابة، سواء جه من المستمع اللحظي
 * ([EventFeed]) أو من المزامنة ([SyncWorker]).
 *
 * النص المسموح من [NotifyText]، والتفاصيل (اسم ومبلغ ومين سجّل) في السجل المحلي
 * من [EventDetails] — الدكتور بيشوف التفاصيل، والمساعد اسم ومبلغ بس.
 */
object EventPoster {

    suspend fun post(ctx: Context, collection: String, doc: DocumentSnapshot) {
        val role = DeviceRegistry.role(ctx)
        when (collection) {
            "bookings" -> {
                val by = text(doc, "by").ifBlank { text(doc, "recordedBy") }
                val name = text(doc, "patientName").ifBlank { patientName(ctx, text(doc, "patientId")) }
                val details = EventDetails.booking(
                    name = name,
                    day = day(text(doc, "date")),
                    time = text(doc, "time"),
                    service = text(doc, "serviceName"),
                    by = by
                )
                NotificationCenter.event(ctx, NotifyText.KIND_BOOKING, by, details, "bookings")
            }
            "payments" -> {
                val by = text(doc, "by").ifBlank { text(doc, "recordedBy") }
                val name = patientName(ctx, text(doc, "patientId"))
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

    private fun money(raw: Any?): String = Fmt.money((raw as? Number)?.toDouble() ?: 0.0)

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

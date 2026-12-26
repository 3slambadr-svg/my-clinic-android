package com.drbadr.myclinic.core

import java.time.Instant
import java.time.LocalDate

/**
 * «حضر» على متابعة = المريض يدخل طابور النهاردة، زي الصفحة بالحرف (`fuAttended`).
 *
 * الصفحة بتعمل حاجتين مع بعض: بتسجّل حجز `arrived` مربوط بالمتابعة (`fromFollowup`)،
 * وبتقدّم المتابعة نفسها. التطبيق كان بيعمل التانية بس، فالمتابعة تتقدّم والمريض
 * مايظهرش في الطابور خالص.
 */
object FollowupAttend {

    /** في حجز حي للمريض النهاردة؟ الصفحة مابتكريش حجز تاني لو فيه واحد. */
    fun needsBooking(existing: List<Booking>, patientId: String, today: LocalDate): Boolean =
        existing.none { b ->
            b.patientId == patientId && b.date == today &&
                b.status != BookingStatus.DONE && b.status != BookingStatus.CANCELLED
        }

    /**
     * الحجز اللي «حضر» بيعمله: من غير خدمة ومن غير دفع — الخدمة والفلوس بيتسجلوا
     * وقت الحساب — ومربوط بالمتابعة بـ[Booking.followUpId] عشان الحساب يسدّد باقي
     * المتابعة بدل ما يحاسبها مرتين، ومسح الحجز يرجّعها.
     */
    fun booking(
        id: String,
        f: FollowUp,
        patientName: String,
        today: LocalDate,
        now: Instant,
        serviceId: String,
        servicePrice: Double
    ): Booking = Booking(
        id = id,
        patientId = f.patientId,
        patientName = patientName,
        date = today,
        at = now,
        isFollowUp = true,
        note = f.note,
        serviceName = "متابعة",
        serviceId = serviceId,
        price = servicePrice,
        status = BookingStatus.ARRIVED,
        followUpId = f.id
    )
}

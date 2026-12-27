package com.drbadr.myclinic.core

import java.time.Instant
import java.time.LocalDate

/**
 * المواعيد اللي فاتت ومحدش علّمها — الصفحة بتحوّلها للنهاردة لوحدها (`app.js:1792-1838`).
 *
 * القاعدة (كلامه 20/12): الحجز اللي فضل «محجوز» ومحدش علّمه حضر/لم يحضر، والمتابعة اللي
 * فضلت مفتوحة وتاريخها فات — الاتنين بيتحوّلوا للنهاردة، وكل يوم تاني لو لسه محدش علّمهم.
 * **من غير غياب ومن غير فلوس**: مفيش `missedCount` بيزيد هنا، ومفيش زيارة ومفيش دفعة.
 *
 * اللي بيتكتب زي الصفحة بالحرف: `date` = النهاردة، `origDate` = أول تاريخ (بيتحفظ مرة
 * واحدة ومابيتغيّرش)، `rollFrom` = التاريخ اللي كان قبل النقل ده، `rollCount` +1، و`rolledAt`
 * = وقت النقل. الدالة **خالصة**: بتاخد القوايم وبترجّع السجلات الجديدة، مابتلمسش مستودع
 * ولا سحابة — عشان تتحاكم في اختبار من غير جهاز.
 */
data class Rollover(
    val bookings: List<Booking> = emptyList(),
    val followUps: List<FollowUp> = emptyList(),
) {
    val count: Int get() = bookings.size + followUps.size
    val isEmpty: Boolean get() = count == 0

    /** نص الإشعار زي `rollNotifText` في الصفحة: الحجوزات والمتابعات بالعدد. */
    fun text(): String = buildList {
        if (bookings.isNotEmpty()) add(if (bookings.size == 1) "حجز واحد" else "${bookings.size} حجوزات")
        if (followUps.isNotEmpty()) add(if (followUps.size == 1) "متابعة واحدة" else "${followUps.size} متابعات")
    }.joinToString(" و")
}

fun rolloverDue(
    bookings: List<Booking>,
    followUps: List<FollowUp>,
    today: LocalDate,
    at: Instant,
): Rollover {
    val movedBookings = mutableListOf<Booking>()
    for (b in bookings) {
        // «محجوز» بس: اللي وصل أو دخل الكرسي أو خلص أو اتلغى مالوش دعوة — زي الصفحة.
        if (b.status != BookingStatus.BOOKED) continue
        if (!b.date.isBefore(today)) continue
        val old = b.date
        movedBookings.add(
            b.copy(
                date = today,
                origDate = b.origDate ?: old,
                rollFrom = old,
                rollCount = b.rollCount + 1,
                rolledAt = at
            )
        )
    }
    val movedFollowUps = mutableListOf<FollowUp>()
    for (f in followUps) {
        if (f.done || f.cancelled) continue
        if (!f.due.isBefore(today)) continue
        val old = f.due
        movedFollowUps.add(
            f.copy(
                due = today,
                origDate = f.origDate ?: old,
                rollFrom = old,
                rollCount = f.rollCount + 1,
                rolledAt = at
            )
        )
    }
    return Rollover(movedBookings, movedFollowUps)
}

/** بيكتب نتيجة [rolloverDue] في المستودع، وبيرجّع عدد اللي اتحوّل. */
fun applyRollover(repo: ClinicRepo, roll: Rollover): Rollover {
    // اللي السحابة رفضته مش بيتحسب في الإشعار: الإشعار بيقول اللي اتحوّل فعلًا.
    val movedBookings = roll.bookings.filter { repo.rollBooking(it).state != WriteState.FAILED }
    val movedFollowUps = roll.followUps.filter { repo.rollFollowUp(it).state != WriteState.FAILED }
    return Rollover(movedBookings, movedFollowUps)
}

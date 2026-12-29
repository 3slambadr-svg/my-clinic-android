package com.drbadr.myclinic.core

import java.time.Instant
import java.time.LocalDate

/**
 * المواعيد اللي فاتت ومحدش علّمها — **الحجوزات بس**.
 *
 * القاعدة القديمة (20/12) لسه شغالة على الحجز: اللي فضل «محجوز» ومحدش علّمه حضر/لم يحضر
 * بيتحوّل للنهاردة، وكل يوم تاني لو لسه محدش علّمه. **من غير غياب ومن غير فلوس**: مفيش
 * `missedCount` بيزيد هنا، ومفيش زيارة ومفيش دفعة.
 *
 * **المتابعات خرجت من الترحيل (قراره 28/12):** الميعاد الجاي بيحدده هو بإيده كل مرة،
 * والمتابعة اللي فات يومها بتفضل مكانها في القايمة «متأخرة» لحد ما يحدد ميعاد جديد أو
 * يشيلها — مابتتنقلش لبكره لوحدها. [followUps] فاضية دايمًا، وسايبينها في الشكل عشان
 * مسار الكتابة ([applyRollover]) والإشعار ([RolloverNotify]) ما يتغيّروش.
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
    // المتابعات مالهاش ترحيل (قراره 28/12): الميعاد الجاي بيتحدد بإيده كل مرة، واللي فات
    // يومها بيفضل في القايمة «متأخرة» لحد ما يحدد ميعاد أو يشيلها. الحلقة اللي كانت هنا
    // بتنقل `due` للنهاردة وتزوّد `rollCount` — اتشالت. `followUps` بتتاخد في التوقيع وبس
    // (نفس نداء الشاشة)، واللي بيرجع منها فاضي عشان الشكل ما يتغيّرش.
    return Rollover(movedBookings)
}

/**
 * حارس «الحدث الواحد مرة واحدة» بين الشاشة والشغل الخلفي.
 *
 * `rolloverNow` (الشاشة) و`ReminderWorker.rolloverWith` (الخلفية) ممكن يمسكوا نفس
 * الحاجة في نفس الثانية، فيتكتب سطرين في السجل ويتقال إشعارين لحدث واحد.
 *
 * **الحارس مش جوه [applyRollover] عن قصد.** `applyRollover` بيكتب اللي يتقاله وبس،
 * والاختبارات بتحكم عليه لوحده؛ حارس جواه بيبلع نداءات اختبارات مختلفة بتشتغل في نفس
 * الجافا (ده اللي وقّع `RolloverPatchTest`). فالمنع هنا، عند اللي بينادي.
 */
object RolloverOnce {
    private var lastSignature: String? = null
    private var lastAt = 0L

    /** `true` = أول مرة للحدث ده في الخمس ثواني اللي فاتوا. */
    fun begin(roll: Rollover): Boolean {
        if (roll.isEmpty) return false
        val signature = roll.bookings.joinToString(",") { it.id }
        val now = System.currentTimeMillis()
        if (signature == lastSignature && now - lastAt < 5_000L) return false
        lastSignature = signature
        lastAt = now
        return true
    }
}

/** بيكتب نتيجة [rolloverDue] في المستودع، وبيرجّع عدد اللي اتحوّل. */
fun applyRollover(repo: ClinicRepo, roll: Rollover): Rollover {
    // اللي السحابة رفضته مش بيتحسب في الإشعار: الإشعار بيقول اللي اتحوّل فعلًا.
    // والمتابعات مش داخلة هنا خالص (قراره 28/12): الترحيل حجوزات بس.
    val movedBookings = roll.bookings.filter { repo.rollBooking(it).state != WriteState.FAILED }
    return Rollover(movedBookings)
}

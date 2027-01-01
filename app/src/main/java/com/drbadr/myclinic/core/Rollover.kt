package com.drbadr.myclinic.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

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
    // **المتابعة تتنقل يوم واحد بالظبط، مرة واحدة في اليوم** (قراره ٢٩/١٢: «اللي انا
    // محضرتهمش امبارح يتنقلو تلقائي للنهارده… لو محضرش في اليوم المحدد بيتنقل لليوم اللي
    // بعده»). كانت متشالة خالص (قرار ٢٨/١٢)، والنتيجة إن قسم «متأخرة» قعد على 28/12
    // والنهارده 29/12 — ١٢ متابعة مابيتحركوش.
    //
    // `due + 1` مش `today`: «النهاردة» بتنقل اللي فات بأسبوع لآخر يوم في نقلة واحدة،
    // وده اللي اشتكى منه («جات الساعة ١٢ انت نقلتهم كذا يوم»). +١ يوم معناها إن كل يوم
    // بيعدّي بيفضل خطوة واحدة ورا، مش قافز.
    //
    // **ومرة واحدة في اليوم**: `rolledAt` هو العلامة. من غيرها كل فتحة للتطبيق كانت
    // هتنقل نفس المتابعة خطوة كمان، فاليوم اللي فيه خمس فتحات = خمس نقلات.
    val todayZone = at.atZone(ZoneId.systemDefault()).toLocalDate()
    val movedFollowUps = mutableListOf<FollowUp>()
    for (f in followUps) {
        if (f.done || f.cancelled) continue
        if (!f.due.isBefore(today)) continue
        val rolledToday = f.rolledAt?.atZone(ZoneId.systemDefault())?.toLocalDate() == todayZone
        if (rolledToday) continue
        val old = f.due
        movedFollowUps.add(
            f.copy(
                due = old.plusDays(1),
                origDate = f.origDate ?: old,
                rollFrom = old,
                rollCount = f.rollCount + 1,
                rolledAt = at
            )
        )
    }
    return Rollover(movedBookings, movedFollowUps)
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
        // البصمة فيها الحجوزات **والمتابعات**: المتابعة بقت بتتنقل هي كمان، والبصمة اللي
        // على الحجوزات بس كانت بتخلّي نقلتين مختلفتين — واحدة لمتابعة وواحدة لحجز —
        // يتقالوا حدث واحد لو حصلوا في نفس الخمس ثواني.
        val signature = (roll.bookings.map { "b:" + it.id } + roll.followUps.map { "f:" + it.id })
            .sorted()
            .joinToString(",")
        val now = System.currentTimeMillis()
        if (signature == lastSignature && now - lastAt < 5_000L) return false
        lastSignature = signature
        lastAt = now
        return true
    }
}

/**
 * قرار النقلة على **المستند اللي في السحابة**، مش على مرآة الجهاز.
 *
 * ليه: كل جهاز بيرحّل لوحده بعلامة محلية ([RolloverSchedule.doneToday])، والكتابة كانت
 * `update` بتواريخ محسوبة على مرآة الجهاز من غير أي فحص لما في السحابة. جهازين (أو جهاز
 * مرآته قديمة) = كتابتين على نفس المستند: واحد بيرجّع العدّاد وصاحبه بيكتب تاريخ أقدم
 * فيرجع الحجز ورا، ومتابعة تتقدّم خطوتين. ده شكل «حجوزات بتقفز» اللي الدكتور شكا منه ٢٩/١٢.
 *
 * الحل: الحكم بيتاخد من المستند نفسه **جوه transaction** ([bookingRollFields] و
 * [followUpRollFields] تحت)، والكتابة بتقع بس لو المستند لسه محتاجها. تاني جهاز بيقرا
 * اللي الأول كتبه، فقراره بيطلع «مفيش حاجة تتكتب» بدل ما يكتب فوقه.
 *
 * الدالتين دول **خالصين** (مفيش Firebase ومفيش وقت من الساعة): مدخلاتهم هي الحقول
 * المخزّنة، ومخرجهم الحقول اللي تتكتب أو `null` — عشان يتحاكموا في تست من غير جهاز.
 */

/**
 * حجز: بيتنقل للنهاردة لو لسه «محجوز» وتاريخه في السحابة فات.
 *
 * `null` معناه **مفيش كتابة**: السحابة فيها النقلة خلاص (تاريخ النهاردة أو بعده)، أو
 * الحجز اتعلّم (وصل/في الكرسي/خلص/ملغي)، أو تاريخه مش مقروء — وساعتها مانخمّنش تاريخ
 * بدال اللي مش مقروء.
 *
 * والتاريخ بياخد `today` **بس** لو اللي في السحابة أقدم منه: الكتابة عمرها ما بترجّع
 * حجز ورا، حتى لو ساعة الجهاز اللي بيكتب متأخرة.
 */
internal fun bookingRollFields(
    storedDate: LocalDate?,
    storedOrigDate: LocalDate?,
    storedRollCount: Int,
    storedStatus: String?,
    today: LocalDate,
    at: Instant,
): Map<String, Any?>? {
    if (storedStatus != null && storedStatus != BookingStatus.BOOKED) return null
    if (storedDate == null) return null
    if (!storedDate.isBefore(today)) return null
    return mapOf(
        "date" to today.toString(),
        "origDate" to (storedOrigDate ?: storedDate).toString(),
        "rollFrom" to storedDate.toString(),
        "rollCount" to storedRollCount + 1,
        "rolledAt" to at.toString()
    )
}

/**
 * متابعة: خطوة **يوم واحد** من تاريخ السحابة، ومرة واحدة في اليوم.
 *
 * `+1` مش `today` زي الحجز (قراره ٢٩/١٢: المتابعة اللي فاتت أسبوع بتفضل خطوة ورا كل يوم،
 * مش بتقفز لليوم في نقلة واحدة). والـ`rolledAt` المخزّن هو علامة «اتنقلت النهاردة»:
 * جهاز تاني بيقراه فيطلع قراره `null`، فاليوم اللي فيه خمس فتحات مايبقاش خمس نقلات.
 *
 * **`today` هنا هو اليوم اللي النقلة محسوبة له** — اللي `rolloverDue` اشتغل عليه — مش يوم
 * بيتحسب تاني من ساعة الجهاز. الحارس بتاع «مرة واحدة في اليوم» بيقارن يوم `rolledAt`
 * المخزّن مع يوم `at` بتاع **نفس** النقلة، والاتنين بيتقاسوا بنفس المنطقة، فمفيش يومين
 * مختلفين لنقلة واحدة.
 */
internal fun followUpRollFields(
    storedDue: LocalDate?,
    storedOrigDate: LocalDate?,
    storedRollCount: Int,
    storedRolledAt: Instant?,
    storedDone: Boolean,
    storedCancelled: Boolean,
    today: LocalDate,
    at: Instant,
    zone: ZoneId,
): Map<String, Any?>? {
    if (storedDone || storedCancelled) return null
    if (storedDue == null) return null
    if (!storedDue.isBefore(today)) return null
    if (storedRolledAt?.atZone(zone)?.toLocalDate() == at.atZone(zone).toLocalDate()) return null
    return mapOf(
        "date" to storedDue.plusDays(1).toString(),
        "origDate" to (storedOrigDate ?: storedDue).toString(),
        "rollFrom" to storedDue.toString(),
        "rollCount" to storedRollCount + 1,
        "rolledAt" to at.toString()
    )
}

/**
 * طابور الرئيسية: حجوزات النهاردة، **ومعاهم اللي فات ومحدش علّمه** في وضع «الترحيل من السيرفر».
 *
 * ليه محتاجينها: لما العميل يبطل يرحّل، الترحيل بقى مسؤولية سكريبت السيرفر. لو السكريبت
 * وقف (تريجر اتفصل، الحصة خلصت، السحابة وقعت)، الحجز اللي امبارح كان هيختفي من الطابور
 * خالص — الدكتور يفتح الصبح يلاقي الطابور فاضي ومريض واقف. الدالة دي بتخلي الحجز الفايت
 * يفضل ظاهر لحد ما حد يعلّمه أو السيرفر يلحقه.
 *
 * **بترجّع النهاردة الأول** (بترتيب الوقت)، وبعدهم الفايت (الأقدم الأول) — عشان اللي
 * واقف دلوقتي مايتزحلقش لتحت. المعلّم (وصل/في الكرسي/خلص/ملغي) مابيتضافش: اللي فات
 * ومتعلّم خلص خلاص، ومابيرجعش للطابور.
 */
fun queueBookings(
    today: LocalDate,
    bookings: List<Booking>,
    includeOverdue: Boolean
): List<Booking> {
    val todayList = bookings.filter { it.date == today }
    if (!includeOverdue) return todayList
    val overdue = bookings.filter {
        it.status == BookingStatus.BOOKED && it.date.isBefore(today)
    }
    return todayList + overdue.sortedWith(compareBy({ it.date }, { it.at }))
}

/** بيكتب نتيجة [rolloverDue] في المستودع، وبيرجّع عدد اللي اتحوّل. */
fun applyRollover(repo: ClinicRepo, roll: Rollover): Rollover {
    // اللي السحابة رفضته مش بيتحسب في الإشعار: الإشعار بيقول اللي اتحوّل فعلًا.
    // **والمتابعات بقت بتنزل معاه** (قرار ٢٩/١٢): `rollFollowUp` هي مسار الكتابة اللي
    // الصفحة بتستخدمه لنفس النقلة (تاريخ + عدّاد + الأصل)، فمفيش كتابة جديدة بتخترع.
    val movedBookings = roll.bookings.filter { repo.rollBooking(it).state != WriteState.FAILED }
    val movedFollowUps = roll.followUps.filter { repo.rollFollowUp(it).state != WriteState.FAILED }
    return Rollover(movedBookings, movedFollowUps)
}

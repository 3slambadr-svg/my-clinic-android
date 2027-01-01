package com.drbadr.myclinic.ui

import android.content.Context
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.followUpAfterAttend
import com.drbadr.myclinic.core.followUpAfterMiss
import com.drbadr.myclinic.core.followupMissAllowed
import com.drbadr.myclinic.core.newId
import java.time.Instant
import java.time.LocalDate

/**
 * إجراءات الرئيسية — **مكان واحد، والشاشتين بتنادي عليه**.
 *
 * قبل كده كانت ستة بلوكات مكتوبة جوه `HomeScreen` نفسه، والنسخة المثيمة
 * (`ui/themed/ThemedHomeScreen.kt`) اضطرت تنسخها. النسختين بيفترقوا أول ما حاجة
 * تتصلح في واحدة — وده بالظبط اللي الدكتور شكا منه («حاجة تتصلح وحاجة تبوظ»).
 *
 * القاعدة: **المنطق هنا، والشكل في الشاشة.** مفيش أي Compose في الملف ده، فأي
 * إصلاح في الكتابة بيوصل للشاشتين مرة واحدة، والاختبار بيقدر ينده عليه من غير
 * محاكي (زيه زي `followUpAfterAttend` في الكور).
 *
 * كل دالة بترجّع اللي الشاشة محتاجة تعمله (تفتح حساب، تعرض حوار) — مش بتقرر
 * مكانه. وكل الرسايل النصية اللي بتتقال للمستخدم مكانها هنا كمان، عشان مايبقاش
 * في جملتين مختلفتين لنفس الحالة.
 */

/** توست قصير — الرسالة نفسها بتتقال من الشاشتين. */
private fun toast(ctx: Context, text: String) {
    android.widget.Toast.makeText(ctx, text, android.widget.Toast.LENGTH_SHORT).show()
}

// ---- ١) تحريك حالة الحجز (وصل ← دخل ← خلص)

/**
 * بيقدّم الحجز خطوة. **بيرجّع الحجز اللي لازم يتفتح له الحساب** لما الحالة الجاية
 * `done`، وغير كده `null`.
 *
 * الحالة بتتقرا من المرآة مش من الصف المرسوم: الصف ممكن يكون قديم (اتحرك من
 * الصفحة، أو المستمع لسه ماجاش)، والخطوة بتتحسب من حالة قديمة فترجّع الحجز لورا.
 */
internal fun AppState.moveBooking(ctx: Context, b: Booking, next: String): Booking? {
    val fresh = repo.bookings().firstOrNull { it.id == b.id }
    if (fresh == null) {
        bumpRevision()
        toast(ctx, "الحجز اتشال — الصف بيتشال")
        return null
    }
    if (fresh.status != b.status) {
        bumpRevision()
        toast(ctx, "الحجز اتغيّر من مكان تاني — الصف اتحدّث")
        return null
    }
    // «خلص» بيفتح شاشة الحساب، مش بيحوّل الحالة وخلاص: التحويل المباشر كان بيسيب
    // الزيارة والفلوس مش مسجّلة.
    if (next == BookingStatus.DONE) return fresh
    val ok = runCatching {
        repo.setBookingStatus(b.id, next).state != WriteState.FAILED
    }.getOrDefault(false)
    bumpRevision()
    if (!ok) toast(ctx, "الحجز ماتحركش — جرّب تاني")
    return null
}

// ---- ٢) متابعة حضرت

/**
 * «حضر»: المريض يدخل طابور النهاردة على طول بحجز «وصل» جاي من المتابعة، والمتابعة
 * **بتقفل** — مابيتقدّمش ميعادها ومابيتعملش لها واحدة جديدة، لأن الميعاد الجاي
 * بيحدده الدكتور بإيده (قراره ٢٨/١٢).
 */
internal fun AppState.attendFollowUp(f: FollowUp, patientName: String, today: LocalDate) {
    val live = repo.bookingsOn(today).firstOrNull {
        it.patientId == f.patientId &&
            it.status != BookingStatus.DONE &&
            it.status != BookingStatus.CANCELLED
    }
    if (live == null) {
        val fuService = repo.services().firstOrNull { it.name == "متابعة" }
        // المساعد مابيشوفش أسعار (`serviceBrief` بترجّع صفر)، فالحجز بيتكتب **من غير
        // سعر معروف** بدل ما يتكتب بصفر مخفي: جهاز الدكتور بيملّي السعر بعدين.
        val priceKnown = fuService != null && fuService.price > 0.0
        repo.addBooking(
            Booking(
                id = newId("bk"),
                patientId = f.patientId,
                patientName = patientName,
                date = today,
                at = Instant.now(),
                isFollowUp = true,
                note = f.note,
                serviceName = "متابعة",
                price = if (priceKnown) fuService!!.price else 0.0,
                pricePending = !priceKnown,
                status = BookingStatus.ARRIVED,
                // الرابط اللي بيخلّي مسح الحجز يرجّع المتابعة، والحساب يسدّد باقيها.
                followUpId = f.id
            )
        )
    } else if (live.status == BookingStatus.BOOKED) {
        repo.setBookingStatus(live.id, BookingStatus.ARRIVED)
    }
    // القفل بيتكتب على **نفس** مستند المتابعة (upsert بالمعرّف): `done` مع
    // `lastAction` و`lastActionAt` زي الصفحة بالحرف — من غيرهم التقرير مابيعرفش
    // إن المريض حضر (SPEC 5.7 / M9). الحكم نفسه في `followUpAfterAttend`.
    repo.addFollowUp(followUpAfterAttend(f, Instant.now()))
    bumpRevision()
}

// ---- ٣) متابعة غابت

/**
 * «لم يحضر»: الغياب بيتسجل **والميعاد بيرجع لليوم اللي بعده**، وقبل يوم الميعاد
 * ممنوع (نفس قاعدة الصفحة) — والسبب بيتقال على الشاشة، مش توست تحت.
 */
internal fun AppState.missFollowUp(ctx: Context, f: FollowUp, today: LocalDate) {
    if (!followupMissAllowed(f.due, today)) {
        toast(ctx, "الميعاد لسه ${com.drbadr.myclinic.core.Fmt.date(f.due)} — الغياب بيتسجل يوم الميعاد")
        return
    }
    // النقلة نفسها في `followUpAfterMiss`: `due + 1`، و`prevDate` التاريخ القديم،
    // و`rolledAt` في نفس الـ`copy` عشان الترحيل التلقائي ماينقلهاش خطوة تانية.
    repo.addFollowUp(followUpAfterMiss(f, today, Instant.now()))
    bumpRevision()
}

/** «رجّعه النهاردة» مسموح بس لو غياب اتسجل النهاردة والميعاد اتنقل لبكره. */
internal fun followUpUndoable(f: FollowUp, today: LocalDate): Boolean =
    !f.done && !f.cancelled &&
        f.lastAction == FollowUp.MISSED &&
        f.missedOn == today && f.due.isAfter(today)

/** بترجّع التاريخ للنهاردة وتنقّص عدّاد الغياب، وتشيل علامة الترحيل معاها. */
internal fun AppState.restoreFollowUpToday(f: FollowUp, today: LocalDate) {
    repo.addFollowUp(
        f.copy(
            due = today,
            missedCount = maxOf(0, f.missedCount - 1),
            lastAction = FollowUp.RESTORED,
            lastActionAt = Instant.now(),
            missedOn = null,
            prevDate = null,
            // **العلامة بتتشال مع الرجوع**: `rolledAt` بتاعة «لم يحضر» كانت هتخلّي
            // الترحيل التلقائي يتخطى المتابعة النهاردة وهي راجعة على النهاردة.
            rolledAt = null
        )
    )
    bumpRevision()
}

// ---- ٤) إلغاء المتابعة وتعديل الميعاد

/** سؤال الإلغاء — جملة واحدة، مكان واحد (الصفحة بتسأل قبل ما تلغي). */
internal const val FOLLOW_UP_CANCEL_QUESTION =
    "تلغي المتابعة دي؟ مش هتظهر تاني في متابعات قريبة."

internal fun AppState.cancelFollowUpNow(f: FollowUp) {
    repo.addFollowUp(f.copy(cancelled = true))
    bumpRevision()
}

/** «تعديل الميعاد»: الميعاد الجاي بس — مفيش تكرار تلقائي. */
internal fun AppState.rescheduleFollowUp(f: FollowUp, due: LocalDate, note: String) {
    repo.addFollowUp(f.copy(due = due, note = note.trim()))
    bumpRevision()
}

// ---- ٥) مسح حجز

internal fun AppState.deleteBookingConfirmed(b: Booking) {
    repo.deleteBooking(b.id)
    bumpRevision()
}

/**
 * كلام حوار «حذف الحجز» — بيتحسب من البيانات، واللي بيفضل واللي بيمشي.
 *
 * المهم اللي الحوار بيقوله: الصف لو جاي من متابعة، المتابعة بترجع لقايمة المتابعات
 * بتاريخ النهاردة وميعادها الأصلي يفضل مكتوب عليها؛ والزيارة اللي اتسجلت منه
 * بتفضل في سجل المريض لأنها حساب مش ميعاد، ودفعاتها مابتتمسحش.
 */
internal fun bookingDeleteLines(state: AppState, b: Booking): List<String> {
    val fromFollowUp = state.repo.followUps().firstOrNull { it.id == b.followUpId }
        ?: state.repo.followUps().firstOrNull { it.bookingId == b.id }
    val visitsFromIt = state.repo.visitsOf(b.patientId).filter { it.bookingId == b.id }
    val paysOnThem = state.repo.paymentsOf(b.patientId)
        .count { pay -> visitsFromIt.any { it.id == pay.visitId } }
    val out = mutableListOf<String>()
    out += if (fromFollowUp != null) {
        "الصف ده جاي من متابعة" +
            (if (fromFollowUp.note.isNotBlank()) " (" + fromFollowUp.note + ")" else "") +
            " — لو مسحته: الحجز يتمسح من الطابور والعدّادات، والمتابعة ترجع لقايمة المتابعات" +
            " بتاريخ النهاردة، وميعادها الأصلي يفضل مكتوب عليها."
    } else {
        "هيتمسح خالص: هيخرج من طابور النهاردة، ومن العدّادات، ومن التقارير."
    }
    if (visitsFromIt.isNotEmpty()) {
        out += "الزيارة اللي اتسجلت منه بتفضل في سجل المريض — هي حساب، مش ميعاد." +
            (if (paysOnThem > 0) " وفيه " + Ar.count(
                paysOnThem, "مفيش دفعات", "دفعة واحدة متسجلة",
                "دفعتين متسجلتين", "دفعات متسجلة", "دفعة متسجلة"
            ) + " عليها، مش هتتمسح." else "")
    }
    out += "المريض ودفعاته ما بيتلمسوش."
    return out
}

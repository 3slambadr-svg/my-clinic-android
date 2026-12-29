package com.drbadr.myclinic.core

import java.time.Instant
import java.time.LocalDate

/**
 * «لم يحضر» مسموح بس يوم الميعاد أو بعده.
 *
 * الصفحة بترفض الغياب قبل الميعاد (`app.js:5158`: `if (f.date && f.date > t) return toast(...)`)،
 * والتطبيق كان بينقل الميعاد لبكره ويزوّد عدّاد الغياب من غير أي شرط — يعني مريض لسه
 * جاي بكره كان بيتسجل غايب النهاردة. الرقمين هنا `LocalDate` فالمقارنة على القيمة،
 * مش على نص تاريخ بيعتمد إنه ISO.
 */
fun followupMissAllowed(due: LocalDate, today: LocalDate): Boolean = !due.isAfter(today)

/**
 * «لم يحضر»: الغياب بيتسجل، **والميعاد بيرجع لليوم اللي بعده**.
 *
 * طلب الدكتور ٢٩/١٢ ١٣:٣٧: «لم يحضر يرجّع المتابعة لليوم اللي بعده زي الأول». قبل كده
 * كان الغياب بيتسجل والميعاد ثابت (قرار ٢٨/١٢)، فالمتابعة تقعد في «متأخرة» لحد ما هو
 * يحدد ميعاد بإيده — واللي كان بيخلي القايمة تتكدس.
 *
 * `rolledAt` **بيتكتب في نفس الـ`copy`** عن قصد: `rolloverDue` بيتخطى أي متابعة
 * `rolledAt` بتاعتها النهاردة (`Rollover.kt`)، فمن غيرها الترحيل التلقائي كان هينقلها
 * خطوة تانية في نفس اليوم — «لم يحضر» مرة واحدة تبقى نقلتين.
 *
 * `prevDate` هو التاريخ اللي كان قبل النقل (نفس اللي بتكتبه الصفحة)، و`origDate`
 * بيتثبت أول مرة بس عشان «مسح الحجز» يرجّع المتابعة على أصلها.
 */
fun followUpAfterMiss(f: FollowUp, today: LocalDate, at: Instant): FollowUp = f.copy(
    due = f.due.plusDays(1),
    prevDate = f.due,
    missedCount = f.missedCount + 1,
    missedOn = today,
    lastAction = FollowUp.MISSED,
    lastActionAt = at,
    rolledAt = at,
    origDate = f.origDate ?: f.due
)

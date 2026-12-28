package com.drbadr.myclinic.core

import java.time.Instant

/**
 * «حضر» — الميعاد الجاي بيحدده هو بإيده كل مرة (قراره 28/12، على التطبيق).
 *
 * فالحضور مابيقدّمش الميعاد ومابيعملش متابعة جديدة: **نفس المستند** بيتقفل — `done` مع
 * `lastAction`/`lastActionAt` زي الصفحة (`app.js:5213`) — فالمتابعة بتخرج من قايمة
 * المتابعات ومن الترحيل، والزيارة بتفضل في ملف المريض.
 *
 * `due` و`origDate` و`everyDays` و`missedCount` مابتتلمسش: `everyDays` بقى مجرد أزرار
 * تحديد ميعاد في شاشة الدفع (كل أسبوع = +7 لما يدوس)، مش دورة بتتكرر لوحدها. و`origDate`
 * بيفضل زي ما هو عشان «مسح الحجز يرجّع المتابعة» يفضل على نفس اللي كان متسجل.
 */
fun followUpAfterAttend(f: FollowUp, at: Instant): FollowUp = f.copy(
    done = true,
    lastAction = FollowUp.ATTENDED,
    lastActionAt = at,
    // «مسح الحجز» بيرجّع المتابعة على `origDate`. لو ماتسجّلش قبل الحضور، بيتثبت هنا على
    // تاريخها الأصلي بدل ما ترجع على النهاردة — غلطة ضغطة واحدة مايصحّش تنقل متابعة
    // متأخرة ٣ أيام للنهاردة. (سطر واحد، من طلب وكيل المتابعة.)
    origDate = f.origDate ?: f.due
)

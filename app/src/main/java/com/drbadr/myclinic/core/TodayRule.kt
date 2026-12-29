package com.drbadr.myclinic.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * «النهاردة» وهي بتتحرك — الشاشة اللي واقفة على النهاردة لازم تفضل على النهاردة.
 *
 * الدكتور بيشتغل بعد نص الليل. الشاشة كانت بتاخد اليوم مرة واحدة عند أول رسم
 * (`var day by remember { mutableStateOf(today) }`) وماتغيّروش أبدًا، فكل حجز يتاخد بعد
 * نص الليل كان بيروح في طابور يوم فات، والدكتور مش شايفه لحد ما يدوس على التاريخ.
 *
 * القاعدة: لو الشاشة كانت واقفة على «النهاردة» وقت آخر مرة شفنا فيها الساعة، تتحرك مع
 * اليوم الجديد. ولو الدكتور اختار يوم تاني بنفسه، تفضل على اللي اختاره — الحركة دي
 * ماتاخدش منه اختياره.
 *
 * [shown] اليوم المعروض، [seenToday] اللي كانت الشاشة فاكرة إنه النهاردة، [nowToday]
 * النهاردة دلوقتي.
 */
fun followToday(shown: LocalDate, seenToday: LocalDate, nowToday: LocalDate): LocalDate =
    if (shown == seenToday) nowToday else shown

/**
 * نفس القاعدة على **الكتابة**: اللحظة اللي بتتسجل على حركة.
 *
 * الفورم بياخد تاريخه الافتراضي وقت ما بيتفتح، والعيادة شغالة لآخر الليل: فورم دفعة
 * اتفتح 23:58 يوم 29، الدكتور دوس «حفظ» 00:03 يوم 30. الخانة لسه 29، والقديم كان
 * بيقارنها بـ`LocalDate.now()` وقت الحفظ — فبتقع على فرع «تاريخ مخصوص» وتتسجل
 * **29/12 الساعة 12 الظهر**: كاش الليلة في تقرير امبارح، وساعة الحركة غلط.
 *
 * القاعدة هي هي [followToday]: خانة فضلت على «النهاردة» اللي فاتت بتتحرك مع الوقت
 * الحقيقي، وتاريخ اختاره الدكتور بنفسه بيفضل على يومه بالساعة 12 الظهر (عُرف التطبيق
 * في التسجيل بتاريخ مخصوص).
 *
 * [chosen] اللي في الخانة، [openedOn] اليوم اللي الفورم فتح عليه، [now] لحظة الحفظ.
 */
fun stampForEntry(
    chosen: LocalDate,
    openedOn: LocalDate,
    now: Instant,
    zone: ZoneId = ZoneId.systemDefault()
): Instant {
    val today = now.atZone(zone).toLocalDate()
    val day = followToday(chosen, openedOn, today)
    return if (day == today) now else day.atTime(12, 0).atZone(zone).toInstant()
}

package com.drbadr.myclinic.core

import java.time.LocalDate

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

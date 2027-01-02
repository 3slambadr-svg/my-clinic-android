package com.drbadr.myclinic.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.delay
import java.time.LocalDate

/**
 * «النهاردة» اللي بتتحرك لوحدها — مصدر واحد للشاشات اللي بتعرض طابور النهاردة.
 *
 * الشاشة كانت بتاخد اليوم مرة واحدة عند أول رسم، فالدكتور اللي بيشتغل بعد نص الليل كان
 * بياخد حجز والساعة ١٢:٣٠ ويروح في طابور امبارح. الحاجة دي بتتغيّر في تلات حالات:
 *  - التطبيق رجع من الخلفية (`ON_RESUME`) — ده اللي بيحصل لما يقفل الشاشة ويفتحها بعد ساعة.
 *  - الشاشة مفتوحة والساعة عدّت نص الليل — فحص كل دقيقة.
 *  - أي إعادة رسم عادية.
 */
@Composable
fun rememberToday(): LocalDate {
    var today by remember { mutableStateOf(LocalDate.now()) }

    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) today = LocalDate.now()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    // شاشة مفتوحة والساعة عدّت نص الليل: من غير الفحص ده اليوم بيفضل زي ما هو لحد ما
    // يحصل أي حاجة تانية تعيد الرسم. الدقيقة كافية — اليوم مش حاجة بتتغيّر في ثانية.
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            val now = LocalDate.now()
            if (now != today) today = now
        }
    }
    return today
}

/**
 * توقيت الشاشة المعروضة اللي بيفضل ماشي مع اليوم — بيستخدم [rememberToday] و[followToday]:
 * الشاشة اللي واقفة على النهاردة تتحرك لوحدها، واللي الدكتور اختارلها يوم تاني تفضل عليه.
 */
class ShownDay(val day: LocalDate, val today: LocalDate, val pick: (LocalDate) -> Unit)

@Composable
fun rememberShownDay(): ShownDay {
    val nowToday = rememberToday()
    // **اليوم المختار بيتحفظ عبر دوران الشاشة/الرجوع للتاب** (٢/١): كان `remember`،
    // فالدكتور يدوس «التالي» كذا مرة، يروح تاب تاني ويرجع → يرجع للنهاردة. التاريخ
    // بيتخزن نص ISO (Bundle مابيعرفش LocalDate).
    var shownIso by rememberSaveable { mutableStateOf(nowToday.toString()) }
    val shown: LocalDate = runCatching { LocalDate.parse(shownIso) }.getOrDefault(nowToday)
    var seenToday by remember { mutableStateOf(nowToday) }
    // التحرّك في تأثير، مش في وسط الرسم: الكتابة على حالة أثناء التركيب بتعمل إعادة رسم
    // في نص التركيب، والتأثير ده بيشتغل مرة كل ما «النهاردة» تتغيّر.
    LaunchedEffect(nowToday) {
        if (seenToday != nowToday) {
            shownIso = com.drbadr.myclinic.core.followToday(shown, seenToday, nowToday).toString()
            seenToday = nowToday
        }
    }
    return ShownDay(
        day = shown,
        today = nowToday,
        pick = { picked: LocalDate -> shownIso = picked.toString(); seenToday = nowToday }
    )
}

package com.drbadr.myclinic.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable

/**
 * ذاكرة الإزاحة — **بره الـComposition**.
 *
 * `rememberSaveable` لوحدها مابتكفيش: هي بتغطي إعادة إنشاء النشاط/العملية عن طريق
 * saved instance state، **مش** عنصر اتشال من الـComposition. وشاشة القفل في
 * `App.kt:1235` هي `if (state.locked) LockScreen(state) else …` — يعني الشاشة بتخرج
 * من التركيب وهي بتتقفل. فقفل ٥ دقايق وفتح تاني كان بيرجّع الشاشة لأولها، وده بالظبط
 * اللي الدكتور طلبه.
 *
 * فالحفظ بقى في مكانين، وكل واحد بيغطي حالة تانية:
 *
 *  - **الخريطة دي** (في الذاكرة): بتتكتب في `onDispose` لما الشاشة تخرج من التركيب
 *    وبتتقرا لما ترجع. بتغطي **القفل** وفتحه، والتنقل لشاشة تانية والرجوع، وهي نفس
 *    فكرة `last_route` اللي في `AppState`.
 *  - **`rememberSaveable`**: بيدخل في `SavedStateRegistry` بتاع النشاط، وبيغطي
 *    **إعادة إنشاء العملية** (التطبيق بيتقتل وهو في الخلفية)، و**دوران الشاشة**،
 *    و**تغيير حجم الشاشة/الخط** اللي بيعيد بناء النشاط.
 *
 * اللي مش مغطى: مفيش — الحد الوحيد إن الخريطة عايشة مع العملية، وده مقصود؛ الحالة
 * اللي بتعيش أطول من العملية هي بتاعة `rememberSaveable`.
 */
object ScrollMemory {

    private val offsets = mutableMapOf<String, Int>()

    fun of(key: String): Int = offsets[key] ?: 0

    fun put(key: String, px: Int) {
        // صفر = مفيش حاجة تستاهل تتحفظ؛ بنشيل المفتاح بدل ما نكوّم خرايط فاضية.
        if (px <= 0) offsets.remove(key) else offsets[key] = px
    }

    /** الخروج من الحساب: مفيش إزاحة حساب بتفضل لحساب تاني على نفس الجهاز. */
    fun clear() = offsets.clear()
}

/**
 * حالة تمرير بتفضل مع القفل، ودوران الشاشة، وتغيير حجمها، وإعادة إنشاء العملية.
 *
 * [key] ثابت لكل شاشة (زي `"bookings:0"`): الإزاحة بتتحفظ عليه، فلما الشاشة ترجع
 * بتلاقي إزاحتها هي مش إزاحة شاشة تانية.
 */
@Composable
fun rememberKeptScroll(key: String): ScrollState {
    val fromMemory = remember(key) { ScrollMemory.of(key) }
    val state = rememberSaveable(key, saver = ScrollState.Saver) { ScrollState(fromMemory) }
    DisposableEffect(key) {
        onDispose { ScrollMemory.put(key, state.value) }
    }
    return state
}

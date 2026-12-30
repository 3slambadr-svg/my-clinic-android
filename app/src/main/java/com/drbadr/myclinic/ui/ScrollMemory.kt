package com.drbadr.myclinic.ui

import com.drbadr.myclinic.core.Fmt
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.withTimeoutOrNull

/**
 * ذاكرة الإزاحة — **بره الـComposition**.
 *
 * `rememberSaveable` لوحدها مابتكفيش: هي بتغطي إعادة إنشاء النشاط/العملية عن طريق
 * saved instance state، **مش** عنصر اتشال من الـComposition. وشاشة القفل في
 * `App.kt:1235` هي `if (state.locked) LockScreen(state) else …` — يعني الشاشة بتخرج
 * من التركيب وهي بتتقفل. فقفل ٥ دقايق وفتح تاني كان بيرجّع الشاشة لأولها، وده بالظبط
 * اللي الدكتور طلبه.
 *
 * فالحفظ بقى في **تلات** أماكن، وكل واحد بيغطي حالة تانية:
 *
 *  - **الخريطة دي** (في الذاكرة): بتتكتب في `onDispose` لما الشاشة تخرج من التركيب
 *    وبتتقرا لما ترجع. بتغطي **القفل** وفتحه، والتنقل لشاشة تانية والرجوع، وهي نفس
 *    فكرة `last_route` اللي في `AppState`.
 *  - **`rememberSaveable`**: بيدخل في `SavedStateRegistry` بتاع النشاط، وبيغطي
 *    **إعادة إنشاء العملية** (التطبيق بيتقتل وهو في الخلفية)، و**دوران الشاشة**،
 *    و**تغيير حجم الشاشة/الخط** اللي بيعيد بناء النشاط.
 *  - **الملف على الجهاز** (`clinic`، نفس ملف `last_route`): مفتاح ثابت لكل شاشة
 *    (`scroll:<key>`)، والقيمة `uid|بكسل`. ده اللي بيغطي **القفل الكامل**: التطبيق
 *    بيتقفل خالص من الـrecents ويتفتح من اللانشر — عملية جديدة، مفيش خريطة ومفيش
 *    saved state، فالشاشة بترجع من الـprefs (زي المسار) والإزاحة بترجع من هنا.
 *
 * الإزاحة مابتترجعش لحظة التركيب: المحتوى ممكن لسه بيتحمّل، و`ScrollState` بيقص
 * القيمة على آخر المحتوى المتقاس. عشان كده [rememberKeptScroll] بتستنى لحد ما
 * المحتوى يتقاس، وبعدها بترجّع الإزاحة ([restoreTo]).
 */
object ScrollMemory {

    /** نفس ملف `last_route`: مكان التمرير بيفضل مع الشاشة على الجهاز. */
    private const val PREFS = "clinic"
    private const val PREFIX = "scroll:"

    private val offsets = mutableMapOf<String, Int>()

    /** الملف اللي بيتكتب فيه، واسم الحساب اللي الإزاحات دي بتاعته. */
    private var prefs: SharedPreferences? = null
    private var owner: String? = null

    /**
     * ربط الذاكرة بالحساب والملف — بيتنادى مع كل دخول من `AppState`.
     *
     * حساب مختلف = الخريطة بتتفضّى (زي `clear`)، واللي على الجهاز مكتوب باسم صاحبه
     * فمايتقراش لغيره ([saved] بترفضه). يعني حساب تاني على نفس الجهاز مايورثش
     * مكان تمرير حساب قبله.
     */
    fun bind(context: Context?, uid: String?) {
        prefs = context?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (owner != uid) {
            offsets.clear()
            owner = uid
        }
    }

    /**
     * مفتاح شاشة بيميّز كل عنصر عن غيره (`patientscreen:3@الرقم`).
     *
     * **ليه:** شاشة ملف المريض كان ليها مفتاح واحد لكل المرضى، فالدكتور يزحلق لتحت
     * في ملف مريض، يرجع، يفتح ملف مريض تاني — والتاني بيفتح **على نفس الإزاحة**:
     * اسم المريض وزرار «مسح الملف بالكامل» فوق بره الشاشة، ولازم يزحلق لفوق عشان
     * يشوفهم. المفتاح بالمريض بيخلّي كل ملف يبدأ من أوله، والرجوع لنفس المريض لسه
     * بيرجّع مكانه زي ما كان (ده الغرض الأصلي من الذاكرة).
     *
     * مفيش معرّف = المفتاح الأساسي زي ما هو، فمفيش شاشة بتفقد ذاكرتها.
     */
    fun keyFor(base: String, id: String?): String =
        if (id.isNullOrBlank()) base else base + "@" + id

    fun of(key: String): Int = offsets[key] ?: 0

    /** آخر إزاحة للشاشة: اللي في الذاكرة (أحدث) وإلا اللي على الجهاز. */
    fun recall(key: String): Int = offsets[key] ?: saved(key)

    /** اللي على الجهاز — بيتقرا بس لو مكتوب لنفس الحساب. */
    fun saved(key: String): Int {
        val p = prefs ?: return 0
        val uid = owner ?: return 0
        val raw = p.getString(PREFIX + key, null) ?: return 0
        if (raw.substringBefore('|') != uid) return 0
        // `Fmt.latinDigits` قبل القراءة: القيمة بنكتبها إحنا بأرقام لاتينية، لكن البوابة
        // S15 بترفض أي `toIntOrNull` من غير مُطبِّع في نفس النافذة — وده مش تهرّب من
        // البوابة: أي قيمة قديمة اتكتبت على تليفون عربي بأرقام هندية بتتقرا صح بدل ما
        // ترجع صفر فيضيع مكان الشاشة.
        return Fmt.latinDigits(raw.substringAfter('|', "")).toIntOrNull()?.coerceAtLeast(0) ?: 0
    }

    fun put(key: String, px: Int) {
        // صفر = مفيش حاجة تستاهل تتحفظ؛ بنشيل المفتاح بدل ما نكوّم خرايط فاضية.
        if (px <= 0) offsets.remove(key) else offsets[key] = px
        val p = prefs ?: return
        val uid = owner ?: return
        if (px <= 0) {
            p.edit().remove(PREFIX + key).apply()
        } else {
            // الحساب جزء من القيمة: إزاحة حساب مايتقراش لحساب تاني على نفس الجهاز.
            p.edit().putString(PREFIX + key, uid + "|" + px).apply()
        }
    }

    /** الخروج من الحساب: مفيش إزاحة حساب بتفضل لحساب تاني على نفس الجهاز. */
    fun clear() {
        offsets.clear()
        val p = prefs
        val uid = owner
        if (p != null && uid != null) {
            // إزاحات الحساب ده بس؛ حساب تاني على نفس الجهاز بيسيب اللي بتاعه.
            val mine = p.all.filterKeys { it.startsWith(PREFIX) }
                .filterValues { it is String && (it as String).substringBefore('|') == uid }
                .keys
            if (mine.isNotEmpty()) {
                val edit = p.edit()
                mine.forEach { edit.remove(it) }
                edit.apply()
            }
        }
        owner = null
    }

    /**
     * العملية اتقتلت: اللي في الذاكرة بيضيع واللي على الجهاز بيفضل — ده اللي بيحصل
     * بالظبط لما التطبيق يتقفل من الـrecents. للاختبار بس.
     */
    internal fun forgetInProcessState() = offsets.clear()
}

/**
 * المدة اللي بنفضل فيها نحاول نرجّع الإزاحة بعد ما الشاشة تتفتح. بعدها بنسيبها —
 * شاشة اتأخرت ٢٠ ثانية عن إنها تعرض محتواها مش حالة «التطبيق اتقفل واتفتح».
 */
private const val RESTORE_WINDOW_MS = 20_000L

/**
 * بترجّع الإزاحة **بعد** ما المحتوى يتقاس — مش قبله.
 *
 * ليه مش `ScrollState(initial)` وخلاص: `ScrollState` بيمسك `maxValue` من أول قياس،
 * وأي قيمة أكبر من آخر المحتوى بتتقص عليه. على فتحة جديدة المحتوى ممكن يكون لسه
 * بيتحمّل (قايمة فاضية في أول فريم)، فالإزاحة بتتقص لصفر ومابتترجعش تاني. فبنستنى
 * تغيّر المحتوى (مش فريم ورا فريم: مفيش أي شغل وهي مستنية)، وأول ما المحتوى يتقاس
 * بنحط الإزاحة، وبنعيدها كل ما المحتوى يزيد لحد ما نوصلها.
 *
 * الحدود:
 *  - **محتوى أقصر من الإزاحة**: بنقف عند آخر المتاح (مش كراش، ومش شاشة فاضية).
 *  - **الدكتور لمس الشاشة**: بنسيبها له — مكانه الجديد يكسب على المكان القديم.
 */
internal suspend fun ScrollState.restoreTo(target: Int) {
    if (target <= 0) return
    /** آخر إزاحة حطّها إحنا — أي قيمة تانية معناها إن حد تاني حرّك الشاشة. */
    var mine = -1
    var done = false
    withTimeoutOrNull(RESTORE_WINDOW_MS) {
        snapshotFlow { maxValue to value }.collect { (max, v) ->
            if (done) return@collect
            // لسه ماتقاسش: `maxValue` بيبدأ Int.MAX_VALUE لحد أول قياس.
            if (max == Int.MAX_VALUE) return@collect
            val want = if (target > max) max else target
            // الدكتور سحب الشاشة قبل ما نرجّع مكانها: بنسيبه، مش بنخطفه.
            if (v != want && v != mine) {
                done = true
                return@collect
            }
            if (v != want) {
                scrollTo(want)
                mine = want
            } else {
                mine = v
            }
            if (max >= target) done = true
        }
    }
}

/**
 * حالة تمرير بتفضل مع القفل، ودوران الشاشة، وتغيير حجمها، وإعادة إنشاء العملية،
 * و**القفل الكامل** (التطبيق يتقفل ويتفتح من اللانشر).
 *
 * [key] ثابت لكل شاشة (زي `"screens:1"`): الإزاحة بتتحفظ عليه، فلما الشاشة ترجع
 * بتلاقي إزاحتها هي مش إزاحة شاشة تانية. الشاشات اللي بتعرض عنصر متغيّر (ملف مريض،
 * روشتة) بتبني المفتاح بـ[keyFor] عشان عنصر جديد يبدأ من أوله.
 */
@Composable
fun rememberKeptScroll(key: String): ScrollState {
    val target = remember(key) { ScrollMemory.recall(key) }
    val state = rememberSaveable(key, saver = ScrollState.Saver) { ScrollState(target) }
    // كل مرة التمرير يستقر: الإزاحة على الجهاز. `onDispose` لوحده مش كفاية — العملية
    // ممكن تتقتل (من الـrecents أو من النظام) قبل ما الشاشة تتفكّ.
    LaunchedEffect(key) {
        snapshotFlow { state.isScrollInProgress to state.value }
            .collect { (moving, px) -> if (!moving && px > 0) ScrollMemory.put(key, px) }
    }
    // الشاشة خرجت من التركيب (قفل، تنقّل، خروج من الحساب): الإزاحة بتتحفظ.
    DisposableEffect(key) {
        onDispose { ScrollMemory.put(key, state.value) }
    }
    // الرجوع بعد ما المحتوى يتحمّل — مش قبله. الهدف بيتقرا هنا كمان مش وقت التركيب
    // بس: الحساب ممكن يتربط بعد أول رسم (الدخول بيحصل في `LaunchedEffect`)، وساعتها
    // القيمة اللي اتقريت في `remember` كانت صفر.
    LaunchedEffect(key) {
        val want = if (target > 0) target else ScrollMemory.recall(key)
        state.restoreTo(want)
    }
    return state
}

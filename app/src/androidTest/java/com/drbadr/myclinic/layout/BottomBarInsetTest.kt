package com.drbadr.myclinic.layout

import androidx.compose.ui.semantics.SemanticsProperties
// getOrNull ممتدة من androidx.compose.ui.semantics، والملف ده بيستخدمها في قراءة
// الـ contentDescription — من غير الاستيراد الملف مابيكومبايلش خالص، وده كان
// بيمنع لين الجهاز كله من إنه يبدأ (مش اختبار أحمر، كومبايل إيرور).
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * الشريط السفلي بقى طبقة فوق المحتوى (1748a42) والشاشات لسه بتحجز 20–24dp بس،
 * فآخر سطر في الإعدادات والإشعارات وسجل الأخطاء بيقعد تحت الحباية.
 *
 * الاختبار ده بينزل لآخر الليستة وينادي: آخر سطر لازم يخلص **فوق** أول حرف في الشريط.
 * الشريط بيتقاس من حدود الحباية نفسها (`bottom-bar-pill`، Shell.kt:608) — مرجع حقيقي
 * بدل ما كان بياخد أقل `top` من أي عقدة نصها اسم تاب، وده كان بيلمّ صفوف الدرج المقفول
 * (برّه النافذة يمين) ويرجّع ٠، فأي صف كان بيفشل مهما كان مظبوط.
 *
 * أول تشغيل على الجهاز (run 51728856154) فشل في الأربعة، والسبب كان في الاختبار نفسه:
 * الدرج بيفضل مفتوح بعد ما تختار شاشة منه، فرووس الدرج («اقفل الآن»، «خروج») هي اللي
 * اتقاست على إنها آخر سطر — مش ليستة الإعدادات. دلوقتي الاختبار بيتأكد إن الدرج مقفول
 * قبل ما يقيس، وبيسجّل «متقاسش» بدل ما يدّعي حاجة عن الشاشة اللي تحته.
 */
@RunWith(AndroidJUnit4::class)
class BottomBarInsetTest : LayoutTestBase() {

    private val tabs = listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد")

    /** صفوف موجودة في الدرج بس — مش محتوى الشاشة اللي بيتقاس. */
    private val drawerOnly = listOf("اقفل الآن", "خروج", "الوضع الليلي", "الوضع النهاري")

    /**
     * كل صفوف الدرج، مش التلاتة اللي في آخره بس.
     *
     * العيب اللي الأرقام دي جابتها (رن #403): «آخر صف» اتقاس على إنه «الإعدادات» عند
     * 579dp والشريط بيبدأ عند 524dp على شاشة 640dp. «الإعدادات» مش صف في شاشة
     * الإعدادات، وهو الصف الـ11 في الدرج. يعني القياس كان على **الدرج** مش على الشاشة:
     * الفحص القديم كان بيعرف إن الدرج مفتوح من «اقفل الآن» و«خروج» و«الوضع الليلي»،
     * ودول آخر تلات صفوف وبيقعوا تحت الطية على الشاشة القصيرة — فالدرج كان مفتوح
     * والفحص شايفه مقفول. القايمة الكاملة بتشيل الاعتماد على آخر تلاتة.
     *
     * بقت سجل مش شرط: النصوص دي بتفضل في الشجرة والدرج مقفول، فالسؤال «فيه عقدة منهم؟»
     * مالوش جواب. الشرط بقى شكل شيت الدرج ([drawerIsOpen]).
     */
    @Suppress("unused")
    private val drawerRows = listOf(
        "الرئيسية", "الحجوزات", "المرضى", "الحسابات", "المصروفات",
        "مستلزمات العيادة", "الروشتات", "التقارير", "الإشعارات", "الإعدادات",
        "سجل الأخطاء", "الوضع الليلي", "الوضع النهاري", "اقفل الآن", "خروج"
    )

    /**
     * أعلى نقطة في الشريط — من حدود الحباية نفسها (`bottom-bar-pill`، Shell.kt:608).
     *
     * **قبل كده كان بيرجّع ٠.** كان بياخد أقل `top` من أي عقدة نصها (أو وصفها) اسم تاب،
     * وصفوف الدرج المقفول شايلة نفس الكلمات وقاعدة فوق خالص (برّه النافذة يمين، و
     * `boundsInRoot` مش مقصوصة) — فأي صف منهم كان بيتقرا «أعلى نقطة في الشريط»، والرسالة
     * بقت «the bar starts at 0.0dp» وكل صف بيفشل مهما كان مظبوط. الحباية ليها تاج،
     * فبتتقري من التاج: مرجع حقيقي، مش صفر ومش ثابت مكتوب في التست.
     *
     * لو التاج مش موجود بترجّع null، والكولر بيسجّل `problem` صريح — مفيش صفر كاذب.
     */
    private fun pillTopPx(): Float? {
        val nodes = runCatching {
            rule.onAllNodesWithTag("bottom-bar-pill", useUnmergedTree = true).fetchSemanticsNodes()
        }.getOrDefault(emptyList())
        return nodes.minByOrNull { it.boundsInRoot.top }?.boundsInRoot?.top
    }

    /**
     * الدرج مفتوح؟ بس بالشكل، مش بالنص.
     *
     * «اقفل الآن» و«خروج» موجودين في الدرج **وفي شاشة الإعدادات وشاشة الإشعارات نفسهم**
     * (SettingsPage.kt:419، Screens.kt:979 و996). فالسؤال «في عقدة بنص من نصوص الدرج؟»
     * كان بيجاوب «الدرج مفتوح» والشاشة هي اللي مفتوحة، وبعدها [closeDrawerIfOpen] بتدوس
     * «رجوع» على شاشة مش درج — فالـActivity بتتقفل. ده اللي #274 قاله بنفسه:
     * «shot inset-settings-no-bar: could not write the frame (Cannot run onActivity since
     * Activity has been destroyed already)»، والـdigest فاضي لأن مفيش شجرة أصلًا.
     *
     * الدرج شيت عرضه 270dp ملزوق في حرف الشاشة (RTL: اليمين)، فالمقاس هو اللي بيفرّق بينه
     * وبين زرار بنفس الاسم جوه كارت في صفحة.
     */
    /**
     * الدرج مفتوح؟ سؤال واحد: شيت الدرج جوّه النافذة ولا لأ ([drawerSheetOnScreen]).
     *
     * **الشرط القديم كان بيمنع القياس، مش بيقيسه.** كان بيسأل: فيه عقدة من نصوص الدرج
     * عند `left >= win.w - 270dp`؟ وشيت الدرج **المقفول** بيتزح برّه النافذة على اليمين
     * و`boundsInRoot` مش مقصوصة (LayoutTestBase: عمود [onCanvas])، يعني صفوفه — ومنها
     * «خروج» و«اقفل الآن» اللي مش مربوطين بـ`labelsAlpha` — بتقعد عند `left >= win.w`
     * والشرط بيتحقق. النتيجة: الأربع تستات دي كانت بتدخل
     * `skippedStep("the drawer stayed open…")` كل مرة من غير ما تقيس شاشة واحدة،
     * والرسالة كانت بتتهم التطبيق في حاجة ماحصلتش.
     *
     * وده كمان اللي كان بيخلي [closeDrawerIfOpen] تدوس «رجوع» على شاشة مش درج.
     */
    private fun drawerIsOpen(): Boolean = drawerSheetOnScreen()

    /** الدرج بيتقفل بـ«رجوع» زي أي طبقة فوق الشاشة. */
    private fun closeDrawerIfOpen() {
        if (!drawerIsOpen()) return
        pressBack()
        rule.waitForIdle()
        Thread.sleep(400)
    }

    /** نصوص الشاشة دلوقتي، مرتبة — بتتقارن قبل خطوة وبعدها، مش بتتفترض. */
    private fun visibleDigest(): List<String> =
        flatten().map { textOf(it) }.filter { it.isNotBlank() }.sorted()

    /**
     * بينزل لآخر الليستة وبيقف لما الشاشة مابقاش بتتحرك.
     *
     * الأربعتاشر سحبة الثابتة كانت بتتدفع كاملة حتى على شاشة مافتحتش (٦٥ ثانية في
     * #258 على 55abb884)، وفي نفس الوقت مابتضمنش إنها وصلت الآخر على شاشة طويلة.
     * الوقوف على «مابقاش في جديد» بيقيس الحاجة الصح ويكلّف اللي تستحقه بس.
     */
    private fun scrollToBottom(times: Int = 14) {
        var previous = ""
        var still = 0
        repeat(times) {
            runCatching { rule.onAllNodes(isRoot())[0].performTouchInput { swipeUp() } }
            rule.waitForIdle()
            Thread.sleep(120)
            val now = visibleDigest().joinToString("\u0001")
            still = if (now == previous) still + 1 else 0
            previous = now
            if (still >= 2) return
        }
    }

    private fun lastRowAboveTheBar(screen: String, marker: String, open: () -> Boolean) {
        // اللي على الشاشة قبل ما نفتح حاجة. المقارنة بيه بعد الفتح بتقول إن الفتح
        // حصل فعلًا، بدل ما نفترضه.
        val before = visibleDigest()
        if (!open()) {
            skippedStep(screen, "the screen never opened")
            return
        }
        rule.waitForIdle()
        closeDrawerIfOpen()
        if (drawerIsOpen()) {
            skippedStep(screen, "the drawer stayed open, so the screen under it was not measured")
            return
        }
        // الدوسة على صف درج تحت الشاشة بتضيع بصمت: في #258 (55abb884) صف «الإعدادات»
        // اتلقى بـbounds 0x0 على 1.0 و2.0، الدوسة مشيت في الهوا، والاختبار قاس
        // الشاشة اللي كانت قبلها وقال «there is no bottom bar» — حكم على شاشة
        // مافتحتش. السؤال بقى: الشاشة اتغيّرت فعلًا ولا لأ؟ وده اللي بيتقاس هنا.
        // الشاشة اللي اتفتحت هي اللي فيها نصها، مش «الشجرة اتغيّرت».
        // القياس على الدرج كان بيعدّي من هنا لأن الدرج بيفتح وبيتقفل فيغيّر الشجرة.
        if (marker !in visibleDigest()) {
            shot("inset-" + screen.replace(' ', '_') + "-wrong-screen")
            skippedStep(
                screen,
                "«$marker» مش على الشاشة بعد فتح «$screen» — الصف اللي اتفتح " +
                    "مادخلش الشاشة، ومفيش حاجة عن «$screen» اتقاست"
            )
            return
        }
        if (visibleDigest() == before) {
            // صورة قبل الحكم: «الشاشة مافتحتش» من غير صورة بتخلّي اللي بعدها يبدأ من الصفر.
            shot("inset-" + screen.replace(' ', '_') + "-never-opened")
            skippedStep(
                screen,
                "the drawer row changed nothing on screen, so «$screen» was never opened — " +
                    "the row is below the fold in the drawer and the tap did not land, so " +
                    "nothing about this screen was measured"
            )
            return
        }
        scrollToBottom()
        val pillTop = pillTopPx()
        if (pillTop == null) {
            // الشريط بيتعرض على كل مسار مفتوح (App.kt:737: `if (!state.locked) ClinicBottomBar`)،
            // فغيابه على شاشة مفتوحة حكم على التطبيق، مش «متقاسش». لو الشاشة مافتحتش،
            // الشرط اللي فوق هو اللي بيقول كده — فمفيش طريق يخلط الاتنين تاني.
            // الشاشة اللي مافيهاش ولا نص: الصورة هي اللي بتقول إنها بيضاء ولا اتقفلت ولا إيه.
            // الصورة نفسها جزء من الحكم: في #273 مافيش سطر SHOT خالص في اللوج ولا ملف في
            // الدليل، ومحدش يعرف إذا كانت اتاخدت ولا لأ. الحكم بقى بيقول مسارها أو فشلها.
            val frame = shot("inset-" + screen.replace(' ', '_') + "-no-bar")
            val onScreen = visibleDigest()
            // شاشة فاضية تمامًا مش «شريط ناقص»: يا الـActivity اتقفلت يا الشجرة اتقرأت بعد
            // ما الشاشة مشيت. الحكمين مختلفين، والرسالة لازم تفرّق بينهم.
            if (onScreen.isEmpty()) {
                problem(
                    "$screen: nothing at all is on the screen — no text nodes — so the missing " +
                        "bar is not a bar verdict: the Activity is gone or the tree was read " +
                        "after the screen left. (frame: " + (frame ?: "NOT TAKEN") + ")"
                )
                return
            }
            problem(
                "$screen: the bottom bar's pill (`bottom-bar-pill`, Shell.kt:608) is not on the " +
                    "screen that is open, so its top edge was never read and nothing about the " +
                    "inset was measured. The bar is drawn on every unlocked route (App.kt:737). " +
                    "Texts on screen: " + onScreen.take(8).joinToString(" | ") +
                    " (frame: " + (frame ?: "NOT TAKEN") + ")"
            )
            return
        }
        val density = config().densityDpi / 160f
        val content = flatten().filter {
            textOf(it).isNotBlank() && textOf(it) !in tabs && textOf(it) !in drawerOnly
        }
        val last = content.maxByOrNull { it.boundsInRoot.bottom }
        if (last == null) {
            skippedStep(screen, "no rows at all")
            return
        }
        val b = last.boundsInRoot
        val winH = (window() as? WindowRead.Measured)?.h
        log(
            "INSET $screen font=${config().fontScale} lastRow=«${textOf(last)}» " +
                "lastBottom=${b.bottom / density}dp pillTop=${pillTop / density}dp " +
                "window=${winH?.let { "${it / density}dp" } ?: "NOT MEASURED"}"
        )
        if (b.bottom > pillTop) {
            problem(
                "$screen at font ${config().fontScale}: the last row «${textOf(last)}» ends at " +
                    "${b.bottom / density}dp and the bottom bar starts at ${pillTop / density}dp — " +
                    "the row is under the bar and cannot be read or tapped"
            )
        }
        shot("inset-" + screen.replace(' ', '_'))
    }

    @Test
    fun settingsLastRowIsNotUnderTheBarAtFont1() {
        setFontScale(1.0f)
        lastRowAboveTheBar("settings", "حسابي") { fromDrawer("الإعدادات") }
        finish("settings, font 1.0")
    }

    @Test
    fun settingsLastRowIsNotUnderTheBarAtFont2() {
        setFontScale(2.0f)
        lastRowAboveTheBar("settings", "حسابي") { fromDrawer("الإعدادات") }
        finish("settings, font 2.0")
    }

    @Test
    fun notificationsLastRowIsNotUnderTheBarAtFont2() {
        setFontScale(2.0f)
        // الماركر لازم يطابق نص على الشاشة **بالحرف**: `visibleDigest()` بيقارن نصوص كاملة،
        // ومفيش على الصفحة نص بالظبط «حالة الإشعارات والإعدادات». اللي موجود زرار مطوي
        // نصه «حالة الإشعارات والإعدادات ‹» (NotificationsPage.kt:134)، والـ`SectionTitle` بنفس الاسم
        // مابيتعرضش غير لما الكارت يتفتح (:173). فالماركر القديم كان بيقول «مش على الشاشة»
        // والصفحة مفتوحة.
        lastRowAboveTheBar("notifications", "حالة الإشعارات والإعدادات ‹") { fromDrawer("الإشعارات") }
        finish("notifications, font 2.0")
    }

    @Test
    fun errorLogLastRowIsNotUnderTheBarAtFont2() {
        setFontScale(2.0f)
        lastRowAboveTheBar("error log", "سجل الأخطاء") { fromDrawer("سجل الأخطاء") }
        finish("error log, font 2.0")
    }
}

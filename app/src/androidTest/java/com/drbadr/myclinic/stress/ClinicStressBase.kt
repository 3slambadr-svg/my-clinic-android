package com.drbadr.myclinic.stress

import android.content.res.Configuration
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.Lifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.MainActivity
import org.junit.Rule

/**
 * القاعدة المشتركة لاختبارات «المقاطعة والضغط السريع».
 *
 * كل حاجة هنا بتتحقق من برّه التطبيق: شجرة الـ semantics (اللي المستخدم بيشوفها)،
 * مش أي حاجة التطبيق بيقولها عن نفسه. والأرقام بتتقري من عدّادات الشاشة نفسها
 * («N محجوز»، «N دفعة مسجلة») لأنها أرقام مفردة وواضحة، مش عدّ لصفوف ممكن تطلع
 * برّه الشاشة.
 *
 * الأسماء كلها من كود التطبيق نفسه — مفيش اسم مخترع هنا:
 *   «+ حجز جديد» و«حفظ الحجز» و«إلغاء»     BookingsScreen.kt
 *   booking_patient_search / booking_new_name / checkout_paid / payment_amount / payment_patient
 *   «N محجوز» و«N خلص»                    BookingsScreen.kt (StatusCount)
 *   «N دفعة مسجلة»                        PaymentsScreen.kt
 *   «المزيد» ثم «المدفوعات»               Shell.kt (الدرج) و paths.json
 */
open class ClinicStressBase {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    // ---------------------------------------------------------------- reading the screen

    /** كل النصوص والأوصاف اللي على الشاشة الآن. */
    protected fun texts(): List<String> {
        val out = mutableListOf<String>()
        val nodes = runCatching { rule.onAllNodes(anything()).fetchSemanticsNodes() }.getOrDefault(emptyList())
        for (n in nodes) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { out.add(it.text) }
            n.config.getOrNull(SemanticsProperties.ContentDescription)?.forEach { out.add(it) }
        }
        return out
    }

    protected fun anything(): SemanticsMatcher = SemanticsMatcher("أي عقدة") { true }

    /**
     * عدد القراءات اللي فشلت. `exists` بترجّع false لما القراءة تفشل — وده معناه
     * «مفيش» و«مقدرتش أقرا» بقوا نفس الحاجة. العدّاد بيفرّق بينهم، وwaitFormClosed
     * بتستخدمه عشان تقول «الفورم شكله مقفول بس القراءة فشلت» بدل ما تعدّي بصمت.
     */
    protected var semanticsReadFailures: Int = 0
        private set

    protected fun exists(m: SemanticsMatcher): Boolean =
        try {
            rule.onAllNodes(m).fetchSemanticsNodes().isNotEmpty()
        } catch (t: Throwable) {
            semanticsReadFailures++
            false
        }

    protected fun count(m: SemanticsMatcher): Int =
        runCatching { rule.onAllNodes(m).fetchSemanticsNodes().size }.getOrDefault(0)

    // ---------------------------------------------------------------- waiting on the condition

    /**
     * قراءة صريحة للشجرة: true/false لو قريت، وnull لو **القراءة نفسها** فشلت.
     *
     * [exists] بترجّع false لما القراءة تفشل، فـ«مش موجودة» و«مقدرتش أقرا» بيبقوا نفس
     * الحاجة. الانتظار على شرط لازم يفرّق بينهم: الفشل مش إجابة، فبنعيد القراءة بدل ما
     * نحسبها «اختفت».
     */
    protected fun readable(m: SemanticsMatcher): Boolean? =
        try {
            rule.onAllNodes(m).fetchSemanticsNodes().isNotEmpty()
        } catch (t: Throwable) {
            semanticsReadFailures++
            null
        }

    /**
     * بيستنى لحد ما [condition] تبقى صح، وبيرجّع آخر نتيجة. **مابيرميش**: اللي بينادي هو
     * اللي بيقرر إيه معنى الفشل، عشان الرسالة تبقى بتاعة التست مش بتاعة الـ framework.
     *
     * [pollMs] مش مدة انتظار — دي المسافة بين قراءتين. اللي بيحدد النجاح هو الشرط، واللي
     * بيحدد الفشل هو [timeoutMs] لوحده. فالسقف مش بيبطّأ أي حاجة ناجحة: أول قراءة تحقق
     * الشرط بترجّع على طول. وعلشان كده السقف هنا واسع — الفشل بس هو اللي بيدفع تمنه.
     */
    protected fun awaitCondition(timeoutMs: Long, pollMs: Long = POLL_MS, condition: () -> Boolean): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return true
            Thread.sleep(pollMs)
        }
        return condition()
    }

    /** العقدة ظهرت في الشجرة. لو ماظهرتش، رسالة التست هي اللي بتطلع. */
    protected fun awaitShown(m: SemanticsMatcher, timeoutMs: Long = ACTION_SETTLE_MS, message: () -> String) {
        if (!awaitCondition(timeoutMs) { readable(m) == true }) throw AssertionError(message())
    }

    /** العقدة اختفت من الشجرة. قراءة فاشلة مش «اختفت» — بنعيد لحد ما نقرا غيابها فعلاً. */
    protected fun awaitGone(m: SemanticsMatcher, timeoutMs: Long = ACTION_SETTLE_MS, message: () -> String) {
        if (!awaitCondition(timeoutMs) { readable(m) == false }) throw AssertionError(message())
    }

    /**
     * انتقال لشاشة: [m] لازم تظهر خلال [timeoutMs]، وإلا [HarnessTimeout] **بالصورة**:
     * الشرط اللي فشل، والسقف، وكل اللي كان على الشاشة في آخر لحظة.
     *
     * ليه مش `rule.waitUntil` مباشرة: التشغيل 52329306533 (api34-small) رمى
     * «Condition still not satisfied after 15000 ms» سبع مرات على نفس الشجرة، وولا
     * واحدة منهم قالت الشاشة كانت إيه — فالسؤال «ده التست ولا التطبيق؟» مابقاش له
     * جواب من اللوج. السقف نفسه مش الحكم: اللي بعده هو اللي بيحكم.
     */
    protected fun awaitScreen(m: SemanticsMatcher, what: String, timeoutMs: Long = NAV_SETTLE_MS) {
        if (!awaitCondition(timeoutMs) { readable(m) == true }) {
            throw HarnessTimeout(
                "«$what» ماظهرتش خلال ${timeoutMs / 1000} ثانية. " +
                    "اللي على الشاشة دلوقتي: ${texts().take(25)}"
            )
        }
    }

    /** نفس [awaitScreen] لكن على نص جوه الشاشة، مش على عقدة بعينها. */
    protected fun awaitScreenText(needle: String, what: String, timeoutMs: Long = NAV_SETTLE_MS) {
        if (!awaitCondition(timeoutMs) { texts().any { it.contains(needle) } }) {
            throw HarnessTimeout(
                "«$what» (نص فيه «$needle») ماظهرش خلال ${timeoutMs / 1000} ثانية. " +
                    "اللي على الشاشة دلوقتي: ${texts().take(25)}"
            )
        }
    }

    /** حوار «فيه بيانات مش محفوظة» (`UnsavedChanges.kt:60`) — الشرط اللي تستات المقاطعة بتقيسه. */
    protected fun unsavedDialog(): SemanticsMatcher = hasText(UNSAVED)

    /**
     * العدد استقر على [expected] في قراءتين ورا بعض.
     *
     * `formSession++` مع `key(formSession)` في BookingsScreen (سطر 258 و391) بيعيدا بناء
     * حوار الحجز من أوله في **كل** دوسة على «+ حجز جديد». يعني الدوسة المزدوجة بتدمّر
     * `booking_patient_search` وتبنيها تاني، وفيه لحظة العقدة فيها مش موجودة. قراءة العدد
     * في اللحظة دي بترجّع صفر — والتقرير بيقول «صفر فورم» بدل «فورمين».
     *
     * الاستقرار هنا مش وقت: العدد نفسه لازم يتكرر في قراءتين. و[expected] مش تنازل عن
     * الحكم: لو العدد النهائي ٢ (فورمين متكدسين) الشرط مابيتحققش، واللي بينادي بيقرا ٢
     * ويقولها في رسالته.
     */
    protected fun awaitStableCount(
        m: SemanticsMatcher,
        expected: Int = 1,
        timeoutMs: Long = ACTION_SETTLE_MS
    ): Boolean {
        var last = -1
        return awaitCondition(timeoutMs) {
            val now = count(m)
            val ok = now == expected && now == last
            last = now
            ok
        }
    }

    /** عدّاد الشاشة: «3 محجوز» → 3. بيرمي لو العدّاد مش موجود، بدل ما يرجّع صفر كاذب. */
    protected fun counter(word: String): Int {
        val all = texts()
        val re = Regex("""^(\d+)\s*""" + Regex.escape(word) + """$""")
        for (t in all) {
            val norm = normaliseDigits(t).trim()
            val m = re.find(norm)
            if (m != null) return m.groupValues[1].toInt()
        }
        throw AssertionError("مفيش عدّاد «N $word» على الشاشة. اللي موجود: ${all.take(40)}")
    }

    private fun normaliseDigits(s: String): String {
        val sb = StringBuilder(s.length)
        for (ch in s) {
            sb.append(
                when (ch) {
                    in '\u0660'..'\u0669' -> '0' + (ch - '\u0660')   // ٠١٢٣٤٥٦٧٨٩
                    in '\u06F0'..'\u06F9' -> '0' + (ch - '\u06F0')   // ۰۱۲۳۴۵۶۷۸۹
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    // ---------------------------------------------------------------- moving around

    private fun homeVisible(): Boolean =
        texts().any { it.contains("حجوزات النهاردة") || it.contains("طابور النهاردة") }

    /**
     * الرئيسية. التطبيق بيفتح عليها؛ الاسمين موجودين في paths.json (homeAnchor و C08).
     * ولو إحنا على شاشة تانية (المدفوعات مثلاً) بترجع من الشريط الأول — الانتظار لوحده
     * على شاشة مش الرئيسية بيخلّي الاختبار يفشل بسبب مكانه، مش بسبب التطبيق.
     */
    protected fun openHome() {
        if (!homeVisible()) {
            val homeTab = rule.onAllNodes(hasText("الرئيسية") and hasClickAction())
            if (runCatching { homeTab.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)) {
                homeTab.onLast().performClick()
                rule.waitForIdle()
            }
        }
        if (!awaitCondition(NAV_SETTLE_MS) { homeVisible() }) {
            throw HarnessTimeout(
                "«الرئيسية» ماظهرتش خلال ${NAV_SETTLE_MS / 1000} ثانية. " +
                    "اللي على الشاشة دلوقتي: ${texts().take(25)}"
            )
        }
    }

    /**
     * تاب الشريط السفلي. الشريط فيه التسمية كـ text وكـ contentDescription جوه عنصر
     * قابل للضغط، وصفحة المحتوى ممكن يكون فيها نفس الكلمة كعنوان مش قابل للضغط —
     * فالمطابقة على (نص + فعل ضغط) وبعدين آخر واحد في الشجرة (الشريط بيتكوّن بعد المحتوى).
     */
    protected fun tapTab(label: String) {
        val hits = rule.onAllNodes(hasText(label) and hasClickAction())
        awaitScreen(hasText(label) and hasClickAction(), "تاب «$label» في الشريط السفلي")
        hits.onLast().performClick()
        rule.waitForIdle()
    }

    protected fun openBookings() {
        openHome()
        tapTab("الحجوزات")
        awaitScreen(hasTestTag("bookings_new"), "شاشة الحجوزات («+ حجز جديد»)")
    }

    /** «المزيد» تاب بيفتح شاشة فيها كل الشاشات، وبعدها اسم الشاشة (paths.json: money.navPayments). */
    protected fun openMoreRow(label: String) {
        openHome()
        tapTab("المزيد")
        val hit = rule.onAllNodes(hasText(label) and hasClickAction())
        awaitScreen(hasText(label) and hasClickAction(), "صف «$label» في «المزيد»")
        hit.onLast().performClick()
        rule.waitForIdle()
    }

    protected fun openPayments() {
        openMoreRow("المدفوعات")
        // «دفعة مسجلة» مش على الشاشة غير لما العدد يوصل 11 (`Ar.paymentsRecorded`)،
        // والبذرة فيها دفعتين («دفعتين مسجلتين») — فالانتظار ده كان بيخلص تايم أوت قبل
        // ما الاختبار يفتح الحوار أصلاً، وده كان بيوقف اختبارين الفلوس الاتنين من أول سطر.
        // زرار «+ دفعة» موجود على الشاشة في كل الأحوال، وهو اللي الخطوة اللي بعده بتدوس عليه.
        awaitScreen(hasText("+ دفعة") and hasClickAction(), "زرار «+ دفعة» في شاشة المدفوعات", timeoutMs = 20_000)
    }

    /**
     * «N دفعة مسجلة» مش الصيغة الوحيدة. التطبيق بيعدّ بالعربي الصح
     * (`Ar.paymentsRecorded`): صفر «مفيش دفعات مسجلة»، واحد «دفعة واحدة مسجلة»،
     * اتنين «دفعتين مسجلتين»، 3..10 «N دفعات مسجلة»، 11+ «N دفعة مسجلة».
     * القارئ القديم كان بيدوّر على الصيغة الأخيرة بس — والبذرة فيها دفعتين، فكان
     * بيرمي قبل ما الاختبار يلمس التطبيق أصلاً.
     */
    protected fun paymentsCount(): Int = countWithForms(
        zero = "مفيش دفعات مسجلة",
        one = "دفعة واحدة مسجلة",
        two = "دفعتين مسجلتين",
        few = "دفعات مسجلة",
        many = "دفعة مسجلة"
    )

    /** عدّاد بأشكاله الخمسة، زي ما الشاشة بتكتبه بالظبط. */
    protected fun countWithForms(zero: String, one: String, two: String, few: String, many: String): Int {
        val all = texts().map { normaliseDigits(it).trim() }
        if (all.any { it == zero }) return 0
        if (all.any { it == one }) return 1
        if (all.any { it == two }) return 2
        for (t in all) {
            Regex("""^(\d+)\s+""" + Regex.escape(few) + """$""").find(t)?.let { return it.groupValues[1].toInt() }
            Regex("""^(\d+)\s+""" + Regex.escape(many) + """$""").find(t)?.let { return it.groupValues[1].toInt() }
        }
        throw AssertionError("مفيش عدّاد بأي صيغة من «$few». اللي موجود: ${all.take(40)}")
    }

    // ---------------------------------------------------------------- the booking form

    protected fun openBookingForm() {
        onNodeWithTagSafe("bookings_new").performClick()
        awaitScreen(hasTestTag("booking_patient_search"), "فورم الحجز (خانة البحث)")
    }

    /**
     * بيختار المريض المزروع في النسخة التجريبية (أحمد محمود / 01000000001) من خانة
     * البحث. الاختبار مش بيكتب عربي (مفيش IME عربي مضمون على كل lane)، فبيكتب الرقم —
     * والفورم بيبحث بالرقم كمان (bmatch في BookingsScreen.kt).
     */
    protected fun pickPatient(phone: String = PATIENT_PHONE, name: String = PATIENT) {
        onNodeWithTagSafe("booking_patient_search").performTextInput(phone)
        val row = rule.onAllNodes(suggestionOf(name))
        awaitScreen(suggestionOf(name), "اقتراح «$name» تحت خانة البحث")
        row.onFirst().performClick()
        rule.waitForIdle()
    }

    /** صف الاقتراح بيكتب «الاسم · الرقم · الرصيد» في نص واحد — وده اللي بيميزه عن صف في الليستة. */
    private fun suggestionOf(name: String) = SemanticsMatcher("اقتراح «$name ·»") { node ->
        node.texts().any { it.contains("$name ·") }
    }

    protected fun SemanticsNode.texts(): List<String> =
        config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty()

    protected fun saveBookingOnce() {
        // مفيش performScrollTo: زرار «حفظ الحجز» في صف مثبّت **برّه** العمود اللي بيتسحب،
        // وperformScrollTo بترمي AssertionError لما مفيش أب بيتسحب.
        rule.onAllNodes(hasText("حفظ الحجز") and hasClickAction()).onFirst().performClick()
        rule.waitForIdle()
    }

    /**
     * حوار الحجز مفتوح؟ **خانة البحث لوحدها مش دليل**: بمجرد ما المريض يتختار الخانة
     * بتتشال وبيتحل مكانها «المريض: …» (BookingsScreen.kt)، فغيابها كان بيقول «الفورم
     * قفل» والفورم لسه مفتوح. الفورم بيبقى فيه اسم المريض الجديد في كل حالاته.
     */
    protected fun formOpen(): Boolean =
        exists(hasTestTag("booking_new_name")) || exists(hasTestTag("booking_patient_search"))

    /** حوار الحجز بيقفل بعد الحفظ؛ الاختبار بيستنى اختفاء الفورم نفسه. */
    protected fun waitFormClosed(timeoutMs: Long = 15_000): Boolean {
        val failuresBefore = semanticsReadFailures
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (!formOpen()) {
                // «مقفول» مقبولة بس لو القراءة نجحت. لو قراءة فشلت في الطريق،
                // الاحتمال إننا مش قادرين نقرا — وده مش نفس إن الفورم قفل.
                if (semanticsReadFailures > failuresBefore) {
                    // فشل حقيقي مش ملاحظة: «مقفول» اللي جاية من قراءة فاشلة مش نتيجة.
                    throw AssertionError(
                        "الفورم شكله مقفول، بس ${semanticsReadFailures - failuresBefore} قراءة " +
                            "للسيمانتكس فشلت في الطريق — يعني «مقفول» هنا ممكن تكون «مقدرتش أقرا»."
                    )
                }
                return true
            }
            Thread.sleep(200)
            rule.waitForIdle()
        }
        return false
    }

    /**
     * خروج من الفورم بمفتاح الرجوع زي المستخدم.
     *
     * الكيبورد بياخد أول رجوع لما خانة تكون في التركيز (زي أي تطبيق أندرويد)، فالمستخدم
     * بيدوس تاني. ده مش تسهيل للاختبار: الشرط اللي بنقيسه (الفورم بيتقفل ومفيش حجز شبح)
     * زي ما هو.
     */
    protected fun backOutOfForm(maxPresses: Int = 4) {
        // الكيبورد بياكل الرجوع: اللوج من #185 بيوري KEYCODE_BACK واصل للـIME
        // (HIDE_SOFT_INPUT_BY_BACK_KEY / onFinishInputView) والدوسة اللي وصلت
        // لـViewRootImpl هي التالتة. فالحد فوق اتنين مش تسامح — دي الحقيقة اللي
        // اللوج بيقولها، والرجوع اللي بياكله الكيبورد مش رجوع للتطبيق.
        // وبنحاول نقفل الكيبورد الأول عشان أول رجوع يفضل للفورم. مفيش espresso في
        // المشروع (الاعتماد مش موجود، والترجمة فشلت بسببه)، فبنستخدم إجراء الـIME
        // على أول خانة نص. لو الخانة مالهاش إجراء، runCatching بيسيبها والحلقة
        // بسقف ٤ هي اللي بتضمن الوصول.
        runCatching { rule.onAllNodes(hasSetTextAction()).onFirst().performImeAction() }
        rule.waitForIdle()
        var presses = 0
        while (presses < maxPresses && formOpen()) {
            pressBack()
            presses++
            // بعد كل دوسة بنستنى **أثرها هي**: الفورم يقفل، أو الحارس يسأل. من غير كده
            // الدوسة اللي بعدها بتروح للشاشة اللي ورا الحوار لو الحوار قفل من الدوسة اللي
            // فاتت — والحلقة بسقف ٤ تبقى بتدوس على حاجة تانية خالص.
            //
            // المدة الثابتة (١.٥ ثانية) كانت بتعمل الحاجة دي بالظبط على lane سريع، وعلى
            // lane بطيء كانت بتدوس تاني قبل ما الفورم يقفل — فالدوسة الزيادة بتوصل للليستة.
            // الشرط هنا مش «وقت عدّى»: هو إن الدوسة إما أثرت أو بلعها الكيبورد.
            val acted = awaitCondition(PRESS_SETTLE_MS) { exists(unsavedDialog()) || !formOpen() }
            if (acted) break
        }
    }

    // ---------------------------------------------------------------- the payment dialog

    protected fun openPaymentDialog() {
        rule.onAllNodes(hasText("+ دفعة") and hasClickAction()).onFirst().performScrollTo().performClick()
        awaitScreen(hasTestTag("payment_amount"), "حوار الدفعة (خانة المبلغ)")
    }

    /** المريض + المبلغ. الطريقة بتفضل زي ما هي (كاش) — الاختبار مش بيسأل عن الطريقة. */
    protected fun fillPayment(amount: String, phone: String = PATIENT_PHONE, name: String = PATIENT) {
        if (exists(hasTestTag("payment_patient"))) {
            onNodeWithTagSafe("payment_patient").performTextInput(phone)
            val row = rule.onAllNodes(suggestionOf(name))
            awaitScreen(suggestionOf(name), "اقتراح «$name» تحت خانة المريض")
            row.onFirst().performClick()
            rule.waitForIdle()
        }
        onNodeWithTagSafe("payment_amount").performTextReplacement(amount)
        rule.waitForIdle()
    }

    protected fun paymentDialogOpen(): Boolean = exists(hasTestTag("payment_amount"))

    // ---------------------------------------------------------------- «خلص وحساب»

    protected fun bookingRows(): SemanticsMatcher = SemanticsMatcher("صف حجز") { node ->
        node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("booking_row_") == true
    }

    /** صف حجز لمريض بالاسم — الصفوف مترتبة بالساعة، فمش مضمون إن آخر واحد هو الجديد. */
    protected fun bookingRowOf(name: String): SemanticsMatcher = SemanticsMatcher("صف حجز «$name»") { node ->
        node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("booking_row_") == true &&
            node.texts().any { it.contains(name) }
    }

    /**
     * بيفتح «خلص وحساب» على أول حجز مفتوح في طابور النهاردة.
     *
     * الصفوف بتتفتح واحد ورا التاني لأن الطابور فيه حالات كتير (خلص/ملغي/لم يحضر)،
     * والبند «خلص وحساب» بيظهر بس على حجز لسه مفتوح (BookingsScreen.kt:665).
     * بيرجع false ومعاه اللي كان على الشاشة لو مفيش حجز مفتوح — مش بيعدّي كأنه نجح.
     */
    protected fun openCheckout(): Boolean {
        val rows = count(bookingRows())
        if (rows == 0) return false
        for (i in 0 until minOf(rows, 6)) {
            rule.onAllNodes(bookingRows())[i].performScrollTo().performClick()
            rule.waitForIdle()
            val item = rule.onAllNodes(hasText("خلص وحساب") and hasClickAction())
            if (runCatching { item.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)) {
                item.onFirst().performClick()
                awaitScreen(hasTestTag("checkout_paid"), "حوار «خلص وحساب»")
                return true
            }
            closeIfOpen()
        }
        return false
    }

    /** يقفل أي حوار مفتوح بالضغط على زرار الإلغاء بتاعه (مش بمفتاح رجوع، عشان ده اختبار لوحده). */
    protected fun closeIfOpen() {
        for (label in listOf("إلغاء", "إغلاق")) {
            val hits = rule.onAllNodes(hasText(label) and hasClickAction())
            if (runCatching { hits.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)) {
                hits.onLast().performClick()
                rule.waitForIdle()
                return
            }
        }
    }

    // ---------------------------------------------------------------- interruption

    /** مفتاح رجوع حقيقي على النافذة اللي في المقدمة (الحوار نافذة لوحده). */
    protected fun pressBack() {
        InstrumentationRegistry.getInstrumentation()
            .sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        rule.waitForIdle()
    }

    /**
     * مقاس نافذة النشاط دلوقتي (عرض, طول)، أو null لو مقدرناش نقراه.
     * بيتقرا على الـ UI thread لأن المقاس بيتغيّر فيه.
     */
    private fun windowSize(): Pair<Int, Int>? = runCatching {
        var size: Pair<Int, Int>? = null
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val v = rule.activity.window?.decorView
            if (v != null && v.width > 0 && v.height > 0) size = v.width to v.height
        }
        size
    }.getOrNull()

    /**
     * الاتجاه اللي التطبيق شايفه دلوقتي، أو null لو الشاشة لسه في نص التغيير.
     *
     * بنقارن التنين: `configuration` بتتغيّر قبل ما الـ layout يتعمل بالمقاس الجديد، فلو
     * ادّيناها لوحدها ممكن نقرا شجرة قديمة ونحسبها بعد الدوران. ولما المقاس مايتقراش
     * أصلاً بنمشي على الـ configuration بدل ما نعلّق التست.
     */
    private fun orientationNow(): Int? {
        val configured = runCatching { rule.activity.resources.configuration.orientation }.getOrNull()
            ?: return null
        val size = windowSize() ?: return configured
        val measured =
            if (size.first > size.second) Configuration.ORIENTATION_LANDSCAPE
            else Configuration.ORIENTATION_PORTRAIT
        return if (measured == configured) configured else null
    }

    /**
     * دوران حقيقي للشاشة: الحساس مقفول والاتجاه بيتغيّر، زي ما الإيد بتلف الموبايل.
     *
     * `settings put system user_rotation` بيرجع فورًا؛ الاتجاه نفسه بيتغيّر بعدها لما
     * النظام يوصّل التغيير للنشاط. الانتظار هنا على **الدوران نفسه** مش على وقت:
     *   - `configuration` النشاط بقت الاتجاه المطلوب، و
     *   - نافذة النشاط اتقاست بالمقاس الجديد (العرض أكبر من الطول في الأفقي والعكس)، و
     *   - الشجرة اتقرت تاني وطلعت فيها نصوص (مش في نص إعادة الرسم).
     * التلاتة دول حاجة واحدة اسمها «الدوران خلص»، وولا واحدة منهم بتقول إن الفورم عاش —
     * ده اللي التست بيقيسه بعد كده، فالتأكيد بيفضل تأكيد.
     *
     * قبل كده كان `Thread.sleep(2_500)`: تخمين. على lane مشغول الدوران بياخد أكتر منه
     * (`results/driver.log` فيه أول شاشة بتفتح في 27421 مللي ثانية)، فالتست كان بيقرا
     * الشجرة القديمة — فورم مش موجود — ويقول «الدوران ضيّع الفورم». ده اللي كان بيطلّع
     * `rotationMidFormKeepsTheFormAndItsText` أحمر مرة وأخضر مرة على نفس الشجرة.
     */
    protected fun rotateTo(landscape: Boolean) {
        val target =
            if (landscape) Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT
        val ui = InstrumentationRegistry.getInstrumentation().uiAutomation
        ui.executeShellCommand("settings put system accelerometer_rotation 0").close()
        ui.executeShellCommand("settings put system user_rotation ${if (landscape) 1 else 0}").close()
        val settled = awaitCondition(ROTATION_SETTLE_MS) {
            orientationNow() == target && texts().isNotEmpty()
        }
        if (!settled) {
            throw AssertionError(
                "الشاشة مااتلفّتش على ${if (landscape) "الأفقي" else "الرأسي"} خلال " +
                    "${ROTATION_SETTLE_MS / 1000} ثانية (النظام بيقول دلوقتي: ${orientationNow()}). " +
                    "ده عيب في الـ lane مش حكم على التطبيق: الدوران ماحصلش أصلاً، فالفورم ماتقاسش."
            )
        }
        rule.waitForIdle()
    }

    /**
     * رجوع الشاشة للرأسي وتشغيل الحساس تاني. بيتنادى في `finally`، فمابيرميش ومابيسيبش
     * خطوة تعتمد على اللي قبلها: لو الرجوع مااتأكدش، الحساس بيتشغّل برضه — وإلا التست
     * اللي بعده يبدأ بشاشة أفقي ويفشل بسبب التست اللي قبله.
     *
     * الانتظار على الرجوع للرأسي نفسه مش على ثانية ثابتة: تشغيل الحساس قبل ما الشاشة
     * ترجع ممكن يلفّها تاني حسب آخر قراءة للحساس.
     */
    protected fun restoreRotation() {
        val ui = InstrumentationRegistry.getInstrumentation().uiAutomation
        runCatching { ui.executeShellCommand("settings put system user_rotation 0").close() }
        runCatching {
            awaitCondition(RESTORE_SETTLE_MS) {
                runCatching { rule.activity.resources.configuration.orientation }.getOrNull() ==
                    Configuration.ORIENTATION_PORTRAIT
            }
        }
        runCatching { ui.executeShellCommand("settings put system accelerometer_rotation 1").close() }
    }

    /** التطبيق بيروح للخلفية ويرجع، من غير ما العملية تموت. */
    protected fun backgroundFor(ms: Long) {
        rule.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        Thread.sleep(ms)
        rule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        rule.waitForIdle()
    }

    // ---------------------------------------------------------------- odds and ends

    /** قراءة خانة بالـ tag، أو null لو الخانة نفسها مش موجودة (الشاشة اتغيرت). */
    protected fun textOfTag(tag: String): String? = runCatching {
        val node = rule.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().firstOrNull() ?: return null
        node.config.getOrNull(SemanticsProperties.EditableText)?.text
            ?: node.texts().firstOrNull()
    }.getOrNull()

    protected fun onNodeWithTagSafe(tag: String) = rule.onAllNodes(hasTestTag(tag)).onFirst()

    companion object {
        const val PATIENT = "أحمد محمود"
        const val PATIENT_PHONE = "01000000001"

        /** نص حوار الحارس — `UnsavedChanges.kt:60`. اسم واحد لكل التستات. */
        const val UNSAVED = "فيه بيانات مش محفوظة"

        /**
         * المسافة بين قراءتين في أي انتظار على شرط. **مش مدة انتظار**: دي بس كل قد إيه
         * بنبص تاني. اللي بيحدد النجاح هو الشرط، واللي بيحدد الفشل هو السقف.
         */
        private const val POLL_MS = 100L

        /**
         * سقف «دوسة/ضغطة تاخد أثرها». سقف فشل مش انتظار: أول قراءة تحقق الشرط بترجّع
         * على طول، فالسقف مش بيبطّأ التست الناجح.
         */
        const val ACTION_SETTLE_MS = 10_000L

        /**
         * سقف «دوسة رجوع واحدة تاخد أثرها» — أقل من [ACTION_SETTLE_MS] عن قصد: الدوسة اللي
         * بياكلها الكيبورد مابتغيّرش حاجة، فانتظار طويل عليها بيعطّل الحلقة اللي بتعيد
         * الدوسة. الأثر الحقيقي (حوار يظهر، فورم يقفل) تغيير حالة في التطبيق، مش شغل شبكة.
         */
        const val PRESS_SETTLE_MS = 3_000L

        /**
         * سقف «الشاشة توصل» — مش رقم مزاج، ومش نفس رقم كل انتقال.
         *
         * الـ١٥ ثانية القديمة كانت **أقل من التكلفة المقاسة للّينة نفسها**:
         * `results/driver.log` بيقول أول شاشة بتفتح في 27421 مللي ثانية (C08) و25381
         * في الدورة التانية (C08r2) على نفس الـrunner. و`ROTATION_SETTLE_MS` هنا
         * 30 ثانية لنفس السبب بالحرف. يعني الاختبار كان بيحكم على شاشة قبل ما التطبيق
         * يخلص رسمها، ويقول «التطبيق بطيء» وهو بيقيس عدّته.
         *
         * **السقف مش الحكم.** اللي بعده هو اللي بيحكم: لو الشاشة وصلت في ٣ ثواني،
         * الانتظار بيرجع في ٣ ثواني. الزيادة دي بتكلّف وقت الفشل بس — واللي بيدفع
         * تمنه هو التشغيل الأحمر، مش التشغيل الأخضر.
         */
        const val NAV_SETTLE_MS = 30_000L

        /** سقف «الدوران خلص». واسع لأن الـ lane نفسه بطيء (أول شاشة بتفتح في ٢٧ ثانية). */
        const val ROTATION_SETTLE_MS = 30_000L

        /** سقف رجوع الشاشة للرأسي في `restoreRotation`. تنظيف، فمش مستاهل يعلّق التست. */
        private const val RESTORE_SETTLE_MS = 10_000L
    }
}

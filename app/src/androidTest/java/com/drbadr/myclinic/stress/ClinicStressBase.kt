package com.drbadr.myclinic.stress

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
import java.io.File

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
        rule.waitUntil(timeoutMillis = 30_000) { homeVisible() }
    }

    /**
     * تاب الشريط السفلي. الشريط فيه التسمية كـ text وكـ contentDescription جوه عنصر
     * قابل للضغط، وصفحة المحتوى ممكن يكون فيها نفس الكلمة كعنوان مش قابل للضغط —
     * فالمطابقة على (نص + فعل ضغط) وبعدين آخر واحد في الشجرة (الشريط بيتكوّن بعد المحتوى).
     */
    protected fun tapTab(label: String) {
        val hits = rule.onAllNodes(hasText(label) and hasClickAction())
        rule.waitUntil(timeoutMillis = 15_000) { runCatching { hits.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false) }
        hits.onLast().performClick()
        rule.waitForIdle()
    }

    /**
     * ملف التشخيص في `files/layout-evidence` — نفس المجلد اللي `gate/device-lane.sh` بيسحبه
     * من الجهاز، فبيوصل الـartifact زي `results/layout/layout-evidence/bookings-dump.txt`.
     *
     * ليه ملف مش `println`: `testLogging.showStandardStreams` مش مفتوح في اللين، فالسطر
     * اللي على stdout بيضيع — والتشخيص اللي بيضيع بيسيب السؤال مفتوح زي ما هو.
     */
    private fun dump(text: String) {
        runCatching {
            val dir = File(
                InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
                "layout-evidence"
            )
            dir.mkdirs()
            File(dir, "bookings-dump.txt").appendText(text.trimEnd() + "\n")
        }
    }

    /**
     * اللي على الشاشة دلوقتي، بالحرف: النصوص، التاجات، وآخر مسار اتسجّل.
     *
     * المسار بيتقري من الـprefs (`clinic` ← `last_route` = "uid|route")، اللي
     * `AppState.open()` بيكتبه مع كل انتقال — `MainActivity.appState` خاص مش بيتقري
     * من التست، والـprefs هي الطريق اللي مش محتاج لمس كود التطبيق. (كتابة `apply()`
     * غير متزامنة، فالسطر ده دليل مش إثبات.)
     */
    private fun screenDump(): String {
        val tags = runCatching {
            rule.onAllNodes(anything(), useUnmergedTree = true).fetchSemanticsNodes()
                .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }
        }.getOrDefault(emptyList())
        val route = runCatching {
            InstrumentationRegistry.getInstrumentation().targetContext
                .getSharedPreferences("clinic", android.content.Context.MODE_PRIVATE)
                .getString("last_route", null) ?: "—"
        }.getOrDefault("—")
        return "last_route=$route texts=${texts()} tags=$tags"
    }

    protected fun openBookings() {
        openHome()
        tapTab("الحجوزات")
        // الحكاية في ملف، قبل الانتظار وبعده: `bookings_new` في BookingsScreen.kt:262 على
        // الزرار نفسه، وهو عقدة `clickable` (حدود دمج) وشايل تاجها — فالبحث في الشجرة
        // المدموجة سايبه زي ما هو. الملف هو اللي هيقول: إحنا على الحجوزات والتاج موجود
        // (يبقى توقيت)، ولا على شاشة تانية (يبقى تنقّل)، ولا شاشة فشل (App.kt:948).
        dump("BOOKINGS before wait: " + screenDump())
        try {
            rule.waitUntil(timeoutMillis = 15_000) { exists(hasTestTag("bookings_new")) }
        } catch (t: Throwable) {
            dump("BOOKINGS after 15s: " + screenDump())
            throw t
        }
    }

    /** «المزيد» تاب بيفتح شاشة فيها كل الشاشات، وبعدها اسم الشاشة (paths.json: money.navPayments). */
    protected fun openMoreRow(label: String) {
        openHome()
        tapTab("المزيد")
        val hit = rule.onAllNodes(hasText(label) and hasClickAction())
        rule.waitUntil(timeoutMillis = 15_000) { runCatching { hit.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false) }
        hit.onLast().performClick()
        rule.waitForIdle()
    }

    protected fun openPayments() {
        openMoreRow("المدفوعات")
        // «دفعة مسجلة» مش على الشاشة غير لما العدد يوصل 11 (`Ar.paymentsRecorded`)،
        // والبذرة فيها دفعتين («دفعتين مسجلتين») — فالانتظار ده كان بيخلص تايم أوت قبل
        // ما الاختبار يفتح الحوار أصلاً، وده كان بيوقف اختبارين الفلوس الاتنين من أول سطر.
        // زرار «+ دفعة» موجود على الشاشة في كل الأحوال، وهو اللي الخطوة اللي بعده بتدوس عليه.
        rule.waitUntil(timeoutMillis = 20_000) { exists(hasText("+ دفعة") and hasClickAction()) }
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
        rule.waitUntil(timeoutMillis = 15_000) { exists(hasTestTag("booking_patient_search")) }
    }

    /**
     * بيختار المريض المزروع في النسخة التجريبية (أحمد محمود / 01000000001) من خانة
     * البحث. الاختبار مش بيكتب عربي (مفيش IME عربي مضمون على كل lane)، فبيكتب الرقم —
     * والفورم بيبحث بالرقم كمان (bmatch في BookingsScreen.kt).
     */
    protected fun pickPatient(phone: String = PATIENT_PHONE, name: String = PATIENT) {
        onNodeWithTagSafe("booking_patient_search").performTextInput(phone)
        val row = rule.onAllNodes(suggestionOf(name))
        rule.waitUntil(timeoutMillis = 15_000) { runCatching { row.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false) }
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
            // بعد كل دوسة بنستنى لحد ١.٥ ثانية الفورم يقفل. من غير الانتظار ده،
            // الدوسة اللي بعدها بتروح للشاشة اللي ورا الحوار لو الحوار قفل من
            // الدوسة اللي فاتت — والحلقة بسقف ٤ تبقى بتدوس على حاجة تانية خالص.
            if (waitFormClosed(1_500)) break
        }
    }

    // ---------------------------------------------------------------- the payment dialog

    protected fun openPaymentDialog() {
        rule.onAllNodes(hasText("+ دفعة") and hasClickAction()).onFirst().performScrollTo().performClick()
        rule.waitUntil(timeoutMillis = 15_000) { exists(hasTestTag("payment_amount")) }
    }

    /** المريض + المبلغ. الطريقة بتفضل زي ما هي (كاش) — الاختبار مش بيسأل عن الطريقة. */
    protected fun fillPayment(amount: String, phone: String = PATIENT_PHONE, name: String = PATIENT) {
        if (exists(hasTestTag("payment_patient"))) {
            onNodeWithTagSafe("payment_patient").performTextInput(phone)
            val row = rule.onAllNodes(suggestionOf(name))
            rule.waitUntil(timeoutMillis = 15_000) { runCatching { row.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false) }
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
                rule.waitUntil(timeoutMillis = 15_000) { exists(hasTestTag("checkout_paid")) }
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

    /** دوران حقيقي للشاشة: الحساس مقفول والاتجاه بيتغيّر، زي ما الإيد بتلف الموبايل. */
    protected fun rotateTo(landscape: Boolean) {
        val ui = InstrumentationRegistry.getInstrumentation().uiAutomation
        ui.executeShellCommand("settings put system accelerometer_rotation 0").close()
        ui.executeShellCommand("settings put system user_rotation ${if (landscape) 1 else 0}").close()
        Thread.sleep(2_500)
        rule.waitForIdle()
    }

    protected fun restoreRotation() {
        runCatching {
            val ui = InstrumentationRegistry.getInstrumentation().uiAutomation
            ui.executeShellCommand("settings put system user_rotation 0").close()
            Thread.sleep(1_000)
            ui.executeShellCommand("settings put system accelerometer_rotation 1").close()
        }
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
    }
}

package com.drbadr.myclinic.stress

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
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

    protected fun exists(m: SemanticsMatcher): Boolean =
        runCatching { rule.onAllNodes(m).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)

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

    protected fun openBookings() {
        openHome()
        tapTab("الحجوزات")
        rule.waitUntil(timeoutMillis = 15_000) { exists(hasTestTag("bookings_new")) }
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
        // علامة الشاشة «تحصيل النهاردة» — نص ثابت. عنوان عدد الدفعات بيتغيّر صيغته مع
        // العدد (core/Ar.kt)، فمينفعش يكون هو البوابة: أول نسخة كانت بتستنى
        // «دفعة مسجلة» حرفيًا، والبذرة فيها دفعتين يعني «دفعتين مسجلتين» — فالاختبارين
        // بتوع الدفع كانوا بيموتوا قبل أي دوسة.
        try {
            rule.waitUntil(timeoutMillis = 20_000) { texts().any { it.contains("تحصيل النهاردة") } }
        } catch (e: ComposeTimeoutException) {
            // المهلة لما تفشل لازم تقول الشاشة كانت فين، مش بس إنها عدّت: الحوار لسه مفتوح؟
            // شاشة فاضية؟ لسه على القائمة؟ الرسالة دي هي اللي كشفت إن الغلط كان في النص اللي
            // بنستناه والشاشة كانت مفتوحة ومليانة صفوف.
            val onScreen = runCatching { texts().take(40) }.getOrElse { listOf("<no compose hierarchy: ${it.message}>") }
            throw AssertionError(
                "شاشة المدفوعات مافتحتش في 20 ثانية — اللي على الشاشة: $onScreen", e
            )
        }
    }

    /**
     * عدد الدفعات المسجلة، من عنوان الصندوق.
     *
     * التطبيق بيعدّ بالعربي بخمس حالات (`core/Ar.kt` → `paymentsRecorded`):
     *   «مفيش دفعات مسجلة» · «دفعة واحدة مسجلة» · «دفعتين مسجلتين» ·
     *   «3 دفعات مسجلة» · «11 دفعة مسجلة».
     * القارئ القديم كان بيدور على «N دفعة مسجلة» بس، يعني الحالة اللي فوق ١١ —
     * وكان بيرمي على أي عدد تاني. الغلط كان في القارئ مش في التطبيق.
     */
    protected fun paymentsCount(): Int {
        val all = texts().map { normaliseDigits(it).trim() }
        for (t in all) {
            if (t.contains("مفيش دفعات مسجلة")) return 0
            if (t.contains("دفعة واحدة مسجلة")) return 1
            if (t.contains("دفعتين مسجلتين")) return 2
            Regex("""^(\d+)\s+دفعات مسجلة$""").find(t)?.let { return it.groupValues[1].toInt() }
            Regex("""^(\d+)\s+دفعة مسجلة$""").find(t)?.let { return it.groupValues[1].toInt() }
        }
        throw AssertionError("مفيش عدّاد دفعات على الشاشة. اللي موجود: ${all.take(30)}")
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

    /**
     * تدوس على عنصر، وبتحاول تودّيه للشاشة الأول لو هو جوه ليستة بتتسحب.
     *
     * `performScrollTo()` بترمي استثناء لو العنصر مش جوه حاوية بتتسحب — وأزرار
     * «حفظ الحجز» و«احفظ» و«حفظ» قاعدين في صف مثبّت تحت الحوار، برّه الـ scrollable.
     * أول نسخة كانت بتناديها على كل عنصر، فالاختبارات اللي بتنادي عليها كانت بتفشل
     * قبل ما تدوس أصلاً. الغلط كان في القارئ مش في التطبيق.
     */
    protected fun tapControl(m: SemanticsMatcher, last: Boolean = false) {
        val nodes = rule.onAllNodes(m)
        rule.waitUntil(timeoutMillis = 15_000) {
            runCatching { nodes.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
        val target = if (last) nodes.onLast() else nodes.onFirst()
        runCatching { target.performScrollTo() }
        target.performClick()
    }

    protected fun saveBookingOnce() {
        tapControl(hasText("حفظ الحجز") and hasClickAction())
        rule.waitForIdle()
    }

    /** حوار الحجز بيقفل بعد الحفظ؛ الاختبار بيستنى اختفاء خانة البحث. */
    protected fun waitFormClosed(timeoutMs: Long = 15_000): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (!exists(hasTestTag("booking_patient_search"))) return true
            Thread.sleep(200)
            rule.waitForIdle()
        }
        return false
    }

    // ---------------------------------------------------------------- the payment dialog

    protected fun openPaymentDialog() {
        tapControl(hasText("+ دفعة") and hasClickAction())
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
            val row = rule.onAllNodes(bookingRows())[i]
            runCatching { row.performScrollTo() }
            row.performClick()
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

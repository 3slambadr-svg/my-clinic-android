package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AccountsScreen
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.HomeScreen
import com.drbadr.myclinic.ui.PaymentsScreen
import com.drbadr.myclinic.ui.ReportsScreen
import com.drbadr.myclinic.ui.bookings.BookingsPage
import com.drbadr.myclinic.ui.expenses.ExpensesTab
import com.drbadr.myclinic.ui.patients.PatientFileScreen
import com.drbadr.myclinic.ui.patients.PatientTabs
import com.drbadr.myclinic.ui.settings.SettingsPage
import com.drbadr.myclinic.ui.SuppliesTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * «انا»: المساعد اللي عنده **الحجز وتسجيل الحضور بس**.
 *
 * الدكتور هو المدير، و«انا» مساعد مفعّل بمفتاحين: `book` و`checkin`، ومفيش عنده
 * `accounts` ولا `expenses` ولا `reports` ولا `patients` ولا `settings` ولا `discount`
 * ولا `delete` ولا `prices` ولا `prescribe`. المصفوفة دي بتقيس الست الممنوعين
 * على المساعد ده بالذات، من الشاشات الحقيقية اللي التطبيق بيروح لها.
 *
 * القاعدة اللي بتتحكم: `IdentityState.can()` — الدكتور `role == ADMIN` وبالتالي
 * كل حاجة، والمساعد `perms[key] == true` بس. فالمصفوفة هنا مابتختبرش الشاشة،
 * بتختبر إن الشاشة سألت.
 *
 * وملاحظة على الحارس نفسه: «انا» مالوش مفتاح «المرضى»، فملف المريض **مش بيتفتح**
 * أصلاً — الشاشة بترجع كارت «مش مسموح» قبل ما ترسم أي زرار فلوس. فاختبار كان
 * بيدوس على «+ دفعة» لـ«انا» كان بيدوس على زرار التطبيق مش بيرسمه أصلاً،
 * ويرمي «could not find any node» قبل ما يقيس حاجة. اللي بيتقاس دلوقتي:
 * الملف مقفول لـ«انا» بسبب، والحارس التاني (يفتح الملف ومفتاح الفلوس مقفول)
 * بيتقاس على حساب بيفتح الملف فعلاً — وده اللي بيشغّل `refuseMoney`.
 */
@RunWith(AndroidJUnit4::class)
class AssistantBookCheckinTest {

    @get:Rule
    val rule = createComposeRule()

    /**
     * مفاتيح «انا» بالحرف — مفيش مفتاح زايد ومفيش مفتاح ناقص.
     *
     * مكتوبة كلها صريحة `false` مش سايبة، عشان لو حد ضاف مفتاح للماب بعدين
     * الاختبار يبان إنه اتغيّر، مش يورّث سلطة بالغلط.
     */
    private val ana = mapOf(
        "book" to true,
        "checkin" to true,
        "patients" to false,
        "accounts" to false,
        "money_view" to false,
        "expenses" to false,
        "reports" to false,
        "settings" to false,
        "prices" to false,
        "prescribe" to false,
        "delete" to false
    )

    private fun ana(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready(
            uid = "u-ana",
            email = "ana@clinic.test",
            role = Role.ASSISTANT,
            perms = ana
        )
    }

    private fun doctor(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap())
    }

    private companion object {
        /** سقف ظهور الشجرة. واسع عن قصد: بيتدفع تمنه في التشغيل الفاشل بس. */
        const val TREE_SETTLE_MS = 10_000L
    }

    private fun render(content: @Composable () -> Unit) {
        rule.setContent { MaterialTheme { content() } }
        rule.waitForIdle()
        // «No compose hierarchies found in the app» is Compose saying the host activity had
        // no composition yet — it is not a statement about the screen. It hit
        // `the_doctor_still_sees_everything` in run 52329306533 on api34-small, once in three
        // runs of one tree, and it was the whole difference between the small lane's
        // assertions=4 and assertions=5. Every assertion in this class reads the tree, so
        // wait for the tree to exist before reading it.
        rule.waitUntil(TREE_SETTLE_MS) { treeReadable() }
    }

    /** الشجرة اتقرت فعلًا (مش «مفيش عقد») — نفس تمييز [readable] في ClinicStressBase. */
    private fun treeReadable(): Boolean = runCatching {
        rule.onAllNodes(SemanticsMatcher("أي عقدة") { true }).fetchSemanticsNodes()
        true
    }.getOrDefault(false)

    /** أي رقم فلوس = نص فيه «ج.م». صفر معناه مفيش رقم ظاهر. */
    private fun money(): Int =
        rule.onAllNodesWithText("ج.م", substring = true).fetchSemanticsNodes().size

    private fun nodes(text: String): Int =
        rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    // ------------------------------------------------------------ ١) الحسابات

    @Test
    fun ana_cannot_open_accounts() {
        render { AccountsScreen(ana()) }
        assertEquals("الحسابات مقفولة لـ«انا»", 0, money())
        assertTrue("وبتقول السبب", nodes("مش مسموح") > 0)
    }

    @Test
    fun ana_cannot_open_todays_collections() {
        render { AccountsScreen(ana(), todayMode = true) }
        assertEquals("مدفوعات النهاردة مقفولة", 0, money())
    }

    @Test
    fun ana_cannot_open_the_payments_screen() {
        render { PaymentsScreen(ana()) }
        assertEquals("شاشة المدفوعات مقفولة", 0, money())
    }

    // ------------------------------------------------------------ ٢) المدفوعات

    // ------------------------------------------------------------ ٣) الخصومات

    /**
     * الحارس التاني: حساب بيفتح ملف المريض (عنده «المرضى») ومفتاح الفلوس مقفول.
     * هنا الأزرار بتترسم وبتضغط، والضغط لازم يرفض ويقول السبب — من غير ما يفتح حوار.
     */
    private fun fileWithoutMoney(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready(
            uid = "u-file",
            email = "file@clinic.test",
            role = Role.ASSISTANT,
            perms = mapOf("patients" to true, "checkin" to true)
        )
    }

    @Test
    fun without_the_money_key_a_payment_from_the_file_is_refused() {
        val s = fileWithoutMoney()
        val before = s.repo.paymentsOf("p1").size
        render { PatientFileScreen(s, "p1") }
        assertTrue("الزرار مرسوم للي بيفتح الملف", nodes("+ دفعة") > 0)
        rule.onNodeWithText("+ دفعة").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals("مفيش دفعة اتسجلت", before, s.repo.paymentsOf("p1").size)
        assertEquals("حوار الدفعة مفتحش", 0, nodes("حفظ"))
        assertTrue("والرفض اتسجل بسبب", s.refusal != null)
    }

    @Test
    fun without_the_money_key_a_discount_is_refused() {
        val s = fileWithoutMoney()
        val before = s.repo.discountsOf("p1").size
        render { PatientFileScreen(s, "p1") }
        assertTrue("الزرار مرسوم للي بيفتح الملف", nodes("+ خصم") > 0)
        rule.onNodeWithText("+ خصم").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals("مفيش خصم اتسجل", before, s.repo.discountsOf("p1").size)
        assertEquals("حوار الخصم مفتحش", 0, nodes("حفظ"))
        assertTrue("والرفض اتسجل بسبب", s.refusal != null)
    }

    @Test
    fun without_the_money_key_editing_money_is_refused() {
        val s = fileWithoutMoney()
        render { PatientFileScreen(s, "p1") }
        assertTrue("الزرار مرسوم للي بيفتح الملف", nodes("تعديل الفلوس") > 0)
        rule.onNodeWithText("تعديل الفلوس").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals("حوار تعديل الفلوس مفتحش", 0, nodes("السعر بعد الخصم"))
        assertTrue("والرفض اتسجل بسبب", s.refusal != null)
    }

    @Test
    fun ana_sees_no_amounts_in_the_payments_tab() {
        val s = ana()
        val p = s.repo.patient("p1")!!
        render { PatientTabs(s, p, "payments", {}) }
        assertEquals("تاب المدفوعات: مفيش مبالغ", 0, money())
    }

    @Test
    fun ana_sees_no_amounts_in_the_discounts_tab() {
        val s = ana()
        val p = s.repo.patient("p1")!!
        render { PatientTabs(s, p, "discounts", {}) }
        assertEquals("تاب الخصومات: مفيش مبالغ", 0, money())
    }

    // ------------------------------------------------------------ ٤) المصروفات

    @Test
    fun ana_cannot_open_expenses() {
        render { ExpensesTab(ana()) }
        assertTrue("المصروفات مقفولة", nodes("مش مسموح") > 0)
    }

    @Test
    fun ana_cannot_open_supplies() {
        render { SuppliesTab(ana()) }
        assertTrue("المستلزمات مقفولة", nodes("مش مسموح") > 0)
    }

    // ------------------------------------------------------------ ٥) التقارير

    @Test
    fun ana_cannot_open_reports() {
        render { ReportsScreen(ana()) }
        assertEquals("التقارير: مفيش رقم فلوس", 0, money())
        assertTrue("وبتقول السبب", nodes("مش مسموح") > 0)
    }

    // ------------------------------------------------------------ ٦) الإعدادات

    /**
     * الإعدادات بتفتح لكل حساب بقصد (SPEC 4.12: جواها اللي بيصلّح الرفض)،
     * فالممنوع هو أقسامها الإدارية مش الشاشة.
     */
    @Test
    fun ana_settings_opens_but_the_admin_sections_are_closed() {
        render { SettingsPage(ana()) }
        assertTrue("قسم المستخدمين مقفول بسبب", nodes("الحساب ده مش مسموح له بـ«المستخدمين والصلاحيات»") > 0)
        assertTrue("قسم الخدمات مقفول بسبب", nodes("الحساب ده مش مسموح له بـ«الخدمات والأسعار»") > 0)
        assertEquals("بيانات العيادة مش ظاهرة", 0, nodes("بيانات العيادة"))
        assertTrue("مفتاح المزامنة مش ليه، وبيسيب نص الدكتور", nodes("الدكتور يقدر يشغّلها أو يوقفها") > 0)
    }

    /** كارت الاسترجاع بيكتب على المرضى والفلوس، فمش من حق «انا» — بيتقفل وبيقول السبب. */
    @Test
    fun ana_cannot_restore_or_export_a_backup() {
        render { SettingsPage(ana()) }
        // الشاشة بترفض الكارت وبتقول اسمه — «ممنوع يختفي» — فعدّ الاسم بيلقط الرفض نفسه
        // (SectionTitle + الجملة) وبيقرا رفض صح على إنه كارت مفتوح. اللي بيتقاس
        // هو أزرار الكارت: تصدير واستيراد. نفس اللي بيقيسه C32 في settings-lane.
        assertEquals("النسخ الاحتياطي والاسترجاع مقفول: مفيش تصدير", 0, nodes("تصدير نسخة"))
        assertEquals("النسخ الاحتياطي والاسترجاع مقفول: مفيش استيراد", 0, nodes("استيراد نسخة"))
        assertTrue("وبيقول السبب", nodes("مش مسموح له") > 0)
    }

    /** قايمة الأدوية بيانات مشتركة، ومفتاحها مفتاح الخدمات والأسعار. */
    @Test
    fun ana_cannot_edit_the_medicine_list() {
        render { SettingsPage(ana()) }
        assertEquals("قايمة الأدوية للقراية بس", 0, nodes("+ دوا"))
    }

    /**
     * الحالة اللي كانت بتقفل التطبيق: مساعد عنده «الإعدادات» بس من غير «المرضى».
     * الكارت كان بينادي `BackupPayload.build` جوه coroutine، والـ`require` بيرمي،
     * والاستثناء من غير معالج بيقفل التطبيق. دلوقتي بيقول السبب وبيقفل الكارت.
     */
    @Test
    fun settings_granted_without_patients_refuses_the_backup_instead_of_closing_the_app() {
        val s = AppState(demo = true).apply {
            identity = IdentityState.Ready(
                "u-ana-settings", "ana2@clinic.test", Role.ASSISTANT,
                mapOf("settings" to true, "patients" to false, "accounts" to false)
            )
        }
        render { SettingsPage(s) }
        assertTrue("بيقول السبب", nodes("مش مسموح له بيها") > 0)
        assertEquals("ومفيش زرار نسخة دلوقتي", 0, nodes("نسخة دلوقتي"))
    }

    /**
     * والطرف التاني: الدكتور في نسخة الـdemo لازم يشوف الكارت عادي. المستودع المخترع
     * بيقول `canBrowsePatients = false` للكل، فلو البوابة كانت على العلم مش على
     * الهوية كان كارت الدكتور هيبقى رفض في الـdemo — والفحص هيبقى أخضر على شاشة غلط.
     */
    @Test
    fun the_doctor_still_gets_the_backup_card() {
        render { SettingsPage(doctor()) }
        assertTrue("زرار النسخة موجود للدكتور", nodes("نسخة دلوقتي") > 0)
        assertEquals("ومفيش رفض", 0, nodes("مش مسموح له بيها"))
    }

    /**
     * الحساب الوحيد اللي البوابتين بيختلفوا عليه: مساعد عنده «المرضى» بس مش مدير.
     * الكارت للدكتور بس زي `BackupWorker` بالحرف (`MembershipGate.isAdmin`)،
     * فالكارت مايعرضش زرار الشغل في الخلفية بيرفضه.
     */
    @Test
    fun a_non_admin_with_the_patients_key_still_does_not_get_the_backup_card() {
        val s = AppState(demo = true).apply {
            identity = IdentityState.Ready(
                "u-assist-patients", "assist@clinic.test", Role.ASSISTANT,
                mapOf("patients" to true, "settings" to true, "accounts" to true)
            )
        }
        render { SettingsPage(s) }
        assertEquals("مفيش زرار نسخة لغير المدير", 0, nodes("نسخة دلوقتي"))
        assertTrue("وبيقول السبب", nodes("مش مسموح له بيها") > 0)
    }

    // ------------------------------------------------------------ ٧) ملف المريض

    /** «انا» معندهاش «المرضى»، فملف المريض مقفول — واختيار المريض للحجز لسه شغال. */
    @Test
    fun ana_cannot_open_a_patient_file_without_the_patients_key() {
        render { PatientFileScreen(ana(), "p1") }
        assertEquals("ملف المريض مقفول من غير مفتاح المرضى", 0, nodes("أحمد محمود"))
        assertTrue("وبيقول السبب", nodes("مش مسموح") > 0)
        assertEquals("ومفيش زرار دفعة", 0, nodes("+ دفعة"))
        assertEquals("ومفيش زرار خصم", 0, nodes("+ خصم"))
        assertEquals("ومفيش تعديل فلوس", 0, nodes("تعديل الفلوس"))
    }

    // ------------------------------------------------------------ ٨) اللي مسموح له

    @Test
    fun ana_can_still_work_the_queue() {
        render { BookingsPage(ana()) }
        assertTrue("«حجز جديد» شغال", nodes("+ حجز جديد") > 0)
    }

    /**
     * الاختيار مش القراية: المساعد لازم يقدر يختار مريض موجود عشان يحجزه،
     * وده `patientsForLookup` مش `patients()`. لو البوابة اتوسّعت للملف ده كمان،
     * الحجز بيتقفل في وش المساعد وده يكسر شغله.
     */
    @Test
    fun ana_can_still_pick_a_patient_to_book() {
        render { BookingsPage(ana()) }
        rule.onNodeWithText("+ حجز جديد").performClick()
        rule.waitForIdle()
        assertTrue(
            "اختيار المريض لسه شغال في فورم الحجز",
            nodes("اسم المريض") + nodes("اختار مريض موجود") + nodes("ابحث") > 0
        )
    }

    @Test
    fun ana_home_shows_no_money_but_still_shows_the_queue() {
        render { HomeScreen(ana()) }
        assertEquals("الرئيسية: مفيش رقم فلوس", 0, money())
        assertTrue("حجوزات النهاردة لسه ظاهرة", nodes("حجوزات النهاردة") > 0)
    }

    @Test
    fun the_doctor_still_sees_everything() {
        render { AccountsScreen(doctor()) }
        assertTrue("الدكتور بيفتح الحسابات بأرقامها", money() > 0)
    }
}

package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
import com.drbadr.myclinic.ui.expenses.ExpensesTab
import com.drbadr.myclinic.ui.HomeScreen
import com.drbadr.myclinic.ui.ReportsScreen
import com.drbadr.myclinic.ui.bookings.BookingsPage
import com.drbadr.myclinic.ui.patients.PatientFileScreen
import com.drbadr.myclinic.ui.patients.PatientTabs
import com.drbadr.myclinic.ui.PrescriptionsTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * مصفوفة الصلاحيات على جهاز حقيقي: الدكتور × المساعد × كل فعل فيه فلوس.
 *
 * كل اختبار بيعرض شاشة التطبيق الحقيقية بحالة حساب حقيقية (نفس العشرة مفاتيح اللي في
 * مستند العضوية)، وبيتحقق من حاجتين مع بعض:
 *   1. اللي مش مسموح له مايقدرش يعمل الفعل — ولا حتى يوصله، ومفيش رقم فلوس على شاشته.
 *   2. اللي مسموح له لسه بيعرف يعمل شغله — الشاشة بتفتح والحوار بيفتح.
 *
 * القياس من بره الشاشة نفسها: النص اللي على الشاشة هو الحكم، مش أي علم جوه الكود.
 * فلوس في التطبيق بتتكتب بصيغة «1,250 ج.م» (Fmt.money)، فالغياب بيتقاس على «ج.م».
 *
 * الهويات: الدكتور صلاحياته كاملة بحكم الدور (Identity.can)، والمساعد هو الحساب
 * الحقيقي في العيادة: patients + book + checkin + prescribe، وكل الفلوس مقفولة.
 */
@RunWith(AndroidJUnit4::class)
class PermissionMatrixTest {

    @get:Rule
    val rule = createComposeRule()

    /** صلاحيات المساعد الحقيقي في العيادة — من مستند العضوية بتاعه. */
    private val liveAssistant = mapOf(
        "patients" to true,
        "book" to true,
        "checkin" to true,
        "prescribe" to true,
        // الدكتور فعّل للمساعد ده المصروفات والحسابات من شاشة الصلاحيات.
        "accounts" to true,
        "expenses" to true
    )

    private fun state(role: Role, perms: Map<String, Boolean>): AppState {
        val s = AppState(demo = true)
        s.identity = IdentityState.Ready(
            uid = if (role == Role.ADMIN) "u-doctor" else "u-assistant",
            email = if (role == Role.ADMIN) "doctor@clinic.test" else "assistant@clinic.test",
            role = role,
            perms = perms
        )
        return s
    }

    private fun doctor(): AppState = state(Role.ADMIN, emptyMap())

    private fun assistant(extra: Map<String, Boolean> = emptyMap()): AppState =
        state(Role.ASSISTANT, liveAssistant + extra)

    /**
     * مساعد من غير أي صلاحية فلوس.
     *
     * `assistant()` بيمثل المساعد الحقيقي، والدكتور فعّله له `accounts` و`expenses`
     * من شاشة الصلاحيات — فكل اختبار «مفيش فلوس» لازم يشيل المنح صراحةً، وإلا
     * بيقيس مساعد عنده فلوس ويفشل بحق.
     */
    private fun assistantNoMoney(): AppState =
        assistant(mapOf("accounts" to false, "expenses" to false, "money_view" to false))

    private fun render(content: @Composable () -> Unit) {
        rule.setContent { MaterialTheme { content() } }
        rule.waitForIdle()
    }

    /** كل نص فيه «ج.م» على الشاشة. صفر = مفيش رقم فلوس ظاهر. */
    private fun moneyOnScreen(): Int =
        rule.onAllNodesWithText("ج.م", substring = true).fetchSemanticsNodes().size

    private fun nodesWith(text: String): Int =
        rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    // ---------------------------------------------------------------- الرئيسية

    @Test
    fun doctor_home_shows_the_money_tiles() {
        render { HomeScreen(doctor()) }
        assertTrue("الدكتور لازم يشوف فلوس الرئيسية", moneyOnScreen() > 0)
    }

    @Test
    fun assistant_home_shows_no_money_at_all() {
        render { HomeScreen(assistantNoMoney()) }
        assertEquals("مساعد من غير حسابات: مفيش رقم فلوس على الرئيسية", 0, moneyOnScreen())
    }

    @Test
    fun assistant_home_with_the_prices_toggle_shows_balances() {
        render { HomeScreen(assistant(mapOf("money_view" to true))) }
        assertTrue("المفتاح مفتوح: الأرصدة بتظهر", moneyOnScreen() > 0)
    }

    @Test
    fun assistant_home_still_shows_the_non_money_tiles() {
        render { HomeScreen(assistant()) }
        assertTrue("حجوزات النهاردة لسه ظاهرة", nodesWith("حجوزات النهاردة") > 0)
    }

    // ---------------------------------------------------------------- ملف المريض

    @Test
    fun assistant_patient_file_shows_no_money() {
        val s = assistantNoMoney()
        render { PatientFileScreen(s, "p1") }
        // الملف نفسه لازم يكون فتح: ملف مش موجود كمان مافيهوش فلوس.
        assertTrue("ملف المريض لازم يفتح", nodesWith("ملف المريض") > 0)
        assertEquals("ملف المريض للمساعد: مفيش أرصدة ولا كشف حساب", 0, moneyOnScreen())
    }

    @Test
    fun assistant_patient_file_shows_the_patient() {
        val s = assistant()
        render { PatientFileScreen(s, "p1") }
        assertTrue("اسم المريض لازم يظهر", nodesWith("أحمد محمود") > 0)
    }

    @Test
    fun assistant_cannot_record_a_payment_from_the_patient_file() {
        val s = assistantNoMoney()
        val before = s.repo.paymentsOf("p1").size
        render { PatientFileScreen(s, "p1") }
        rule.onNodeWithText("+ دفعة").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals("مفيش دفعة اتسجلت", before, s.repo.paymentsOf("p1").size)
        assertEquals("حوار الدفعة مفتحش", 0, nodesWith("حفظ"))
        assertTrue("لازم يبان سبب الرفض", nodesWith("محتاج حاجة كمان") > 0)
    }

    @Test
    fun assistant_cannot_add_a_discount() {
        val s = assistantNoMoney()
        val before = s.repo.discountsOf("p1").size
        render { PatientFileScreen(s, "p1") }
        rule.onNodeWithText("+ خصم").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals("مفيش خصم اتسجل", before, s.repo.discountsOf("p1").size)
        assertEquals("حوار الخصم مفتحش", 0, nodesWith("حفظ"))
        assertTrue("لازم يبان سبب الرفض", nodesWith("محتاج حاجة كمان") > 0)
    }

    @Test
    fun assistant_cannot_edit_money() {
        val s = assistantNoMoney()
        render { PatientFileScreen(s, "p1") }
        rule.onNodeWithText("تعديل الفلوس").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals("حوار تعديل الفلوس مفتحش", 0, nodesWith("السعر بعد الخصم"))
        assertTrue("لازم يبان سبب الرفض", nodesWith("محتاج حاجة كمان") > 0)
    }

    @Test
    fun assistant_cannot_add_a_priced_visit() {
        val s = assistantNoMoney()
        val before = s.repo.visitsOf("p1").size
        render { PatientFileScreen(s, "p1") }
        rule.onNodeWithText("+ زيارة / خدمة").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals("مفيش زيارة بسعر اتسجلت", before, s.repo.visitsOf("p1").size)
        assertEquals("حوار الزيارة مفتحش", 0, nodesWith("حفظ"))
        assertTrue("لازم يبان سبب الرفض", nodesWith("محتاج حاجة كمان") > 0)
    }

    @Test
    fun doctor_can_record_a_payment() {
        val s = doctor()
        render { PatientFileScreen(s, "p1") }
        rule.onNodeWithText("+ دفعة").performScrollTo().performClick()
        rule.waitForIdle()
        assertTrue("حوار الدفعة لازم يفتح للدكتور", nodesWith("حفظ") > 0)
    }

    // ---------------------------------------------------------------- التابات

    @Test
    fun assistant_payments_tab_shows_no_amounts() {
        val s = assistantNoMoney()
        val p = s.repo.patient("p1")!!
        render { PatientTabs(s, p, "payments", {}) }
        assertEquals("تاب المدفوعات: مفيش مبالغ", 0, moneyOnScreen())
        assertTrue("التاب بيقول السبب", nodesWith("محتاجة صلاحية الحسابات") > 0)
    }

    @Test
    fun assistant_visits_tab_shows_no_prices() {
        val s = assistantNoMoney()
        val p = s.repo.patient("p1")!!
        render { PatientTabs(s, p, "visits", {}) }
        assertEquals("تاب الزيارات: مفيش أسعار", 0, moneyOnScreen())
        assertTrue("الخدمة نفسها لسه ظاهرة", nodesWith("حشو") > 0)
    }

    @Test
    fun doctor_payments_tab_shows_amounts() {
        val s = doctor()
        val p = s.repo.patient("p1")!!
        render { PatientTabs(s, p, "payments", {}) }
        assertTrue("الدكتور لازم يشوف المبالغ", moneyOnScreen() > 0)
    }

    // ---------------------------------------------------------------- الشاشات المقفولة

    @Test
    fun assistant_cannot_open_accounts() {
        render { AccountsScreen(assistantNoMoney()) }
        assertEquals("شاشة الحسابات مقفولة", 0, moneyOnScreen())
        assertTrue("وبتقول السبب", nodesWith("مش مسموح") > 0)
    }

    @Test
    fun assistantWithoutTheGrantCannotOpenExpenses() {
        // الشاشة اللي التطبيق بيروح لها فعلاً هي ExpensesTab، مش ExpensesScreen
        // القديمة اللي مكانت متوصّلة بأي Route. الاختبار كان بيرندر شاشة ميتة.
        render { ExpensesTab(assistant(mapOf("accounts" to false, "expenses" to false))) }
        assertTrue("شاشة المصروفات مقفولة", nodesWith("مش مسموح") > 0)
    }

    @Test
    fun assistantWithTheGrantSeesExpenses() {
        render { ExpensesTab(assistant()) }
        assertEquals("المساعد اللي الدكتور فعّله يشوف المصروفات", 0, nodesWith("مش مسموح"))
    }

    @Test
    fun assistant_cannot_open_reports() {
        render { ReportsScreen(assistant()) }
        assertEquals("التقارير مقفولة للمساعد", 0, moneyOnScreen())
        assertTrue("وبتقول السبب", nodesWith("مش مسموح") > 0)
    }

    /**
     * التقارير بأرقامها — على فترة فيها أرقام.
     *
     * الشاشة بتفتح على «النهاردة»، والفيكستشر (DemoRepo) بيحط الدفعات قبل يومين
     * و٩ أيام والمصروفات قبل يوم و٥ أيام: مجموع النهاردة صفر، والشاشة بتقول
     * «مفيش بيانات في الفترة دي» — وهي صح (SPEC 4.10). الفحص كان بيقرا السطر ده
     * «مفيش أرقام» ويفشل للأبد: أحمر على dc3048a4 و672a9be5 قبل خط الفواصل أصلاً.
     * الإصلاح في الفيكستشر مش في الحكم: حركة النهاردة بتتزرع في المستودع اللي
     * الشاشة بتقرا منه، وبعدها «النهاردة» فيها رقم حقيقي.
     */
    @Test
    fun doctor_opens_reports_with_numbers() {
        val s = doctor()
        s.repo.addPayment(
            com.drbadr.myclinic.core.Payment(
                "pay-today", "p1", 200.0, com.drbadr.myclinic.core.PayMethod.CASH,
                java.time.Instant.now(), "د. محمود"
            )
        )
        s.bumpRevision()
        render { ReportsScreen(s) }
        assertTrue(
            "الدكتور بيفتح التقارير بأرقامها — في يوم فيه حركة",
            moneyOnScreen() > 0
        )
    }

    @Test
    fun assistant_without_prescribe_is_refused() {
        render { PrescriptionsTab(assistant(mapOf("prescribe" to false))) }
        assertTrue("الروشتات مقفولة", nodesWith("مش من صلاحيات") > 0)
    }

    @Test
    fun assistant_with_prescribe_opens_the_prescriptions() {
        render { PrescriptionsTab(assistant()) }
        // الغياب لوحده بيعدّي على شاشة فاضية: لازم يبان زرار الروشتة نفسه.
        assertTrue("زرار الروشتة الجديدة لازم يبان", nodesWith("+ روشتة") > 0)
        assertEquals("الروشتات مفتوحة للي عنده الصلاحية", 0, nodesWith("مش من صلاحيات"))
    }

    // ---------------------------------------------------------------- الحجوزات

    @Test
    fun assistant_can_start_a_booking() {
        render { BookingsPage(assistant()) }
        rule.onNodeWithText("+ حجز جديد").performClick()
        rule.waitForIdle()
        assertEquals("حوار الحجز لازم يفتح للمساعد", 0, nodesWith("مش ضمن صلاحياتك"))
        assertTrue("الحوار فتح", nodesWith("اسم المريض") + nodesWith("اختار مريض موجود") > 0)
    }
}

package com.drbadr.myclinic.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.settings.SettingsPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * **صفحة إعدادات واحدة، والصفوف الإدارية مخفية عن المساعد** (قرار الدكتور ١/١).
 *
 * القاعدة اللي بيقيسها التست، بالحرف من كلامه: «منطقة الخطر والصلاحيات والحاجات
 * التانية دي أوافق أنا عليها، تظهر بصلاحية. بس من غير كده متظهرش».
 *
 * - ظاهر لكل حساب: كلمة السر · الأمان (البصمة والوجه) · المزامنة · الإشعارات.
 * - أدمن بس: بيانات العيادة · المستخدمين والصلاحيات · درايف والنسخ الاحتياطي ·
 *   منطقة الخطر.
 * - بالصلاحية `prices`: إدارة الخدمات والأسعار · إدارة الأدوية.
 *
 * التست بيقرا النص اللي على الشاشة، مش أي علم جوه الكود — فلو الصف اترسم بأي طريقة
 * (كارت رمادي «مش مسموح» زي الأول، أو صف حقيقي) هيتحسب ظاهر. ده بالقصد: الدكتور
 * طلب **مفيش صف خالص**، مش صف بيقول رفض.
 */
@RunWith(AndroidJUnit4::class)
class SettingsRowsPermissionTest {

    @get:Rule
    val rule = createComposeRule()

    /** صلاحيات المساعد الحقيقي في العيادة (نفس اللي في PermissionMatrixTest). */
    private val liveAssistant = mapOf(
        "patients" to true,
        "book" to true,
        "checkin" to true,
        "prescribe" to true,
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

    private fun render(content: @Composable () -> Unit) {
        rule.setContent { MaterialTheme { content() } }
        rule.waitForIdle()
    }

    private fun nodesWith(text: String): Int =
        rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    // ------------------------------------------------------------ ظاهر للكل

    @Test
    fun assistant_sees_password_security_sync_notifications() {
        render { SettingsPage(assistant()) }
        assertTrue("كلمة السر لازم تظهر للمساعد", nodesWith("كلمة السر") > 0)
        assertTrue("الأمان والبصمة لازم يظهروا للمساعد", nodesWith("الأمان") > 0)
        assertTrue("المزامنة لازم تظهر للمساعد", nodesWith("المزامنة") > 0)
        assertTrue("الإشعارات لازم تظهر للمساعد", nodesWith("الإشعارات") > 0)
    }

    // ------------------------------------------------------------ مخفي عن المساعد

    @Test
    fun assistant_does_not_see_admin_rows_at_all() {
        render { SettingsPage(assistant()) }
        assertEquals("بيانات العيادة للمدير بس", 0, nodesWith("بيانات العيادة"))
        assertEquals("المستخدمين والصلاحيات للمدير بس", 0, nodesWith("المستخدمين والصلاحيات"))
        assertEquals("درايف والنسخ الاحتياطي للمدير بس", 0, nodesWith("النسخ الاحتياطي"))
        assertEquals("منطقة الخطر للمدير بس", 0, nodesWith("منطقة خطر"))
        // مفيش كارت رفض مكانهم: الدكتور طلب صف مخفي، مش صف بيقول «مش مسموح».
        assertEquals("مفيش كارت «مش مسموح» مكان الصفوف المخفية", 0, nodesWith("مش مسموح له"))
    }

    /**
     * **الخدمات والأسعار والأدوية بتتشاف لكل حساب، والتعديل للمدير بس**
     * (الدكتور ١/١: «`prices` مش بقى يظهر/يختفي — بقى قراية/تعديل»).
     */
    @Test
    fun assistant_sees_services_and_medicines_without_edit_buttons() {
        render { SettingsPage(assistant()) }
        assertTrue("القايمة لازم تبان للمساعد", nodesWith("الخدمات والأسعار") > 0)
        assertTrue("الأدوية لازم تبان للمساعد", nodesWith("قائمة الأدوية") > 0)
        assertEquals("زرار «+ خدمة» للمدير بس", 0, nodesWith("+ خدمة"))
        assertEquals("زرار «+ دوا» للمدير بس", 0, nodesWith("+ دوا"))
    }

    @Test
    fun assistant_sees_error_log() {
        render { SettingsPage(assistant()) }
        assertTrue("سجل الأخطاء لكل الحسابات", nodesWith("سجل الأخطاء") > 0)
    }

    // ------------------------------------------------------------ الأدمن زي ما هو

    @Test
    fun doctor_sees_every_row() {
        render { SettingsPage(doctor()) }
        assertTrue("كلمة السر", nodesWith("كلمة السر") > 0)
        assertTrue("الأمان", nodesWith("الأمان") > 0)
        assertTrue("المزامنة", nodesWith("المزامنة") > 0)
        assertTrue("الإشعارات", nodesWith("الإشعارات") > 0)
        assertTrue("بيانات العيادة", nodesWith("بيانات العيادة") > 0)
        assertTrue("المستخدمين والصلاحيات", nodesWith("المستخدمين والصلاحيات") > 0)
        assertTrue("النسخ الاحتياطي", nodesWith("النسخ الاحتياطي") > 0)
        assertTrue("الخدمات والأسعار", nodesWith("الخدمات والأسعار") > 0)
        assertTrue("قائمة الأدوية", nodesWith("قائمة الأدوية") > 0)
        assertTrue("منطقة خطر", nodesWith("منطقة خطر") > 0)
    }

    // ------------------------------------------------------------ الصلاحية بتفتح الصف

    @Test
    fun prices_perm_does_not_open_admin_rows() {
        render { SettingsPage(assistant(mapOf("prices" to true))) }
        assertEquals("`prices` مابتفتحش منطقة الخطر", 0, nodesWith("منطقة خطر"))
        assertEquals("`prices` مابتفتحش المستخدمين", 0, nodesWith("المستخدمين والصلاحيات"))
        assertEquals("`prices` مابتفتحش النسخ الاحتياطي", 0, nodesWith("النسخ الاحتياطي"))
    }
}

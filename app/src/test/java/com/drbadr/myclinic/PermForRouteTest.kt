package com.drbadr.myclinic

import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.mustLeave
import com.drbadr.myclinic.core.permForRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الصلاحية اللي بتتغيّر والمساعد فاتح: الشاشة اللي مابقاش مسموح لها بتتقفل في وشه.
 *
 * الدكتور ٣٠/١٢ ٠٢:٣٧: «لو قفلتها تتلغي وهو فاتح… ممكن يشوف التقارير لو أنا عملتها
 * وعايز أشيله».
 */
class PermForRouteTest {

    private fun assistant(vararg on: String) = IdentityState.Ready(
        uid = "uid-a", email = "a@y", role = Role.ASSISTANT,
        perms = on.associateWith { true }, name = "منى"
    )

    @Test
    fun everyScreenThatNeedsAPermissionNamesIt() {
        assertEquals("reports", permForRoute("reports"))
        // تعديل مقصود (٢ يناير ٢٠٢٧): «الإعدادات» مابقتش مفتاح شاشة. قرار الدكتور ١/١
        // إنها مفتوحة لأي حساب والصفوف اللي للمدير بس هي اللي بتختفي جوه الصفحة،
        // فالسطر ده اتنقل لـ`screensWithoutAPermissionAreLeftAlone`.

        assertEquals("accounts", permForRoute("accounts"))
        assertEquals("accounts", permForRoute("accounts-today"))
        assertEquals("accounts", permForRoute("payments"))
        // **الفواتير** (٢/١): نفس صلاحية المدفوعات. من غير السطر ده، مساعد واقف على
        // الفواتير واتشالت منه صلاحية الحسابات كان يفضل عليها (`mustLeave` مش بتعرفها).
        assertEquals("accounts", permForRoute("invoices"))
        assertEquals("expenses", permForRoute("expenses"))
        assertEquals("patients", permForRoute("patients"))
        assertEquals("patients", permForRoute("patient"))
        assertEquals("prescribe", permForRoute("prescriptions"))
    }

    @Test
    fun screensWithoutAPermissionAreLeftAlone() {
        assertNull(permForRoute("home"))
        assertNull(permForRoute("bookings"))
        assertNull(permForRoute("notifications"))
        assertNull(permForRoute("diagnostics"))
        // تعديل مقصود (٢ يناير ٢٠٢٧): الإعدادات زي سجل الأخطاء — مفتوحة لأي حساب
        // (قرار الدكتور ١/١)، والحجب بيحصل على الصفوف جوه `SettingsPage`.
        assertNull(permForRoute("settings"))
        assertFalse(mustLeave(assistant(), "home"))
    }

    @Test
    fun takingReportsAwayClosesTheReportsScreen() {
        val before = assistant("reports", "patients")
        val after = assistant("patients")
        assertFalse(mustLeave(before, "reports"))
        assertTrue(mustLeave(after, "reports"))
    }

    @Test
    fun givingAPermissionDoesNotCloseAnything() {
        assertFalse(mustLeave(assistant("patients", "reports"), "reports"))
    }

    @Test
    fun theDoctorKeepsEverything() {
        val doctor = IdentityState.Ready("uid-d", "d@y", Role.ADMIN, emptyMap(), "د. محمود")
        assertFalse(mustLeave(doctor, "reports"))
        assertFalse(mustLeave(doctor, "settings"))
    }

    @Test
    fun aStoppedAccountLeavesEveryGuardedScreen() {
        assertTrue(mustLeave(IdentityState.Inactive("موقوف"), "reports"))
        assertTrue(mustLeave(IdentityState.SignedOut, "patients"))
    }
}

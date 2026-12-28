package com.drbadr.myclinic

import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.moreScreenRoutes
import com.drbadr.myclinic.ui.perm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «المزيد» بتعرض شاشات الحساب بس.
 *
 * العطل اللي الاختبار ده بيقيس: الليسته كانت `listOf` ثابتة بتترسم زي ما هي، فالمساعد
 * كان بيفتح «المزيد» ويلاقي الحسابات والمصروفات والتقارير والإعدادات وسجل الأخطاء —
 * سايت منهم بيفتح على شاشة رفض. الدرج والشريط السفلي كانوا بيتفلتروا، ودي كانت الوحيدة
 * اللي مابتسألش. الفلتر بقى دالة عادية ([moreScreenRoutes]) عشان يتقاس من غير جهاز.
 */
class MoreScreenPermissionTest {

    /** مفاتيح المساعد الافتراضية اللي `approveUser` بيديها. */
    private val assistant = setOf("book", "checkin", "patients", "prescribe")

    private fun shown(keys: Set<String>) = moreScreenRoutes { keys.contains(it) }

    @Test
    fun assistantSeesOnlyWhatHeCanOpen() {
        val list = shown(assistant)
        assertTrue("الروشتات معاه", list.contains(Route.Prescriptions))
        assertTrue("الإشعارات مفتوحة", list.contains(Route.Notifications))
        listOf(
            Route.Home, Route.Bookings, Route.Patients, Route.Reports,
            Route.Accounts, Route.AccountsToday, Route.Payments, Route.Expenses,
            Route.Supplies, Route.Settings, Route.DiagnosticsScreen
        ).forEach { r ->
            assertFalse("«${r.title}» مش المفروض تظهر في شاشة المزيد", list.contains(r))
        }
    }

    @Test
    fun assistantKeepsTheOpenScreens() {
        assertEquals(listOf(Route.Notifications), shown(assistant).filter { it.perm == null })
    }

    /** الدكتور مدير: الباقي في نفس الترتيب، من غير الأربع المتكررة. */
    @Test
    fun adminSeesOnlyRemainingScreensInOrder() {
        assertEquals(
            listOf(
                Route.Accounts, Route.AccountsToday, Route.Payments,
                Route.Expenses, Route.Supplies, Route.Prescriptions,
                Route.Notifications, Route.DiagnosticsScreen, Route.Settings
            ),
            moreScreenRoutes { true }
        )
    }

    /** حساب مالوش أي مفتاح: الإشعارات بس لأنها مفتوحة للجميع. */
    @Test
    fun anAccountWithNoKeysStillHasNotifications() {
        assertEquals(listOf(Route.Notifications), shown(emptySet()))
    }

    /**
     * كل مسار في الليستة عنده قرار صلاحية مكتوب. لو حد ضاف مسار جديد ومقالش صلاحيته،
     * الـ `when` في [com.drbadr.myclinic.ui.perm] مش هيكومبايل أصلاً — والفحص ده بيمسك
     * الحالة التانية: مسار بيحتاج صلاحية واتكتب `null` بالغلط.
     */
    @Test
    fun onlyNotificationsAreOpenToEveryone() {
        val open = moreScreenRoutes { true }.filter { it.perm == null }
        assertEquals(listOf(Route.Notifications), open)
    }
}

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
        // الحجوزات والمرضى مش في «المزيد» من ٢٩/١٢ (مكانهم الشريط السفلي)، فالفحص
        // بقيس اللي لسه موجود منها: الروشتات — وبيتأكد إن المحجوب لسه محجوب.
        assertTrue("الروشتات معاه", list.contains(Route.Prescriptions))
        // تعديل مقصود (٢ يناير ٢٠٢٧): «الإعدادات» و«سجل الأخطاء» اتشالوا من قايمة
        // المحجوب — قرار الدكتور ١/١ إن الإعدادات مفتوحة لأي حساب (الحجب على الصفوف
        // جوه الصفحة)، وسجل الأخطاء شاشة مالهاش مفتاح في `permForRoute`.
        listOf(
            Route.Accounts, Route.AccountsToday, Route.Payments, Route.Invoices, Route.Expenses,
            Route.Supplies, Route.Reports
        ).forEach { r ->
            assertFalse("«${r.title}» مش من صلاحياته ومش المفروض تظهر", list.contains(r))
        }
    }

    @Test
    fun assistantKeepsTheOpenScreens() {
        // «الرئيسية» مش في «المزيد» من ٢٩/١٢ (مكانها الشريط السفلي). تعديل مقصود
        // (٢ يناير ٢٠٢٧): المفتوح للكل بقى تلاتة — الإشعارات، سجل الأخطاء، والإعدادات
        // (قرار الدكتور ١/١: الإعدادات لأي حساب والحجب على الصفوف جوه الصفحة).
        assertEquals(
            listOf(Route.Notifications, Route.DiagnosticsScreen, Route.Settings),
            shown(assistant).filter { it.perm == null }
        )
    }

    /** الدكتور مدير: كل حاجة، بنفس الترتيب، والإعدادات آخر واحدة (SPEC 130). */
    @Test
    fun adminSeesEveryScreenInOrder() {
        val all = moreScreenRoutes { true }
        // ١٤ − ٤ (الرئيسية · الحجوزات · المرضى · التقارير) = ١٠ صفوف في «المزيد».
        // الرقم زاد واحد (٢/١) لأن «الفواتير» دخلت القايمة بعد المدفوعات.
        assertEquals(10, all.size)
        assertEquals(Route.Settings, all.last())
    }

    /** حساب مالوش أي مفتاح: الرئيسية والإشعارات بس، مش ليستة فاضية. */
    @Test
    fun anAccountWithNoKeysStillSeesNotifications() {
        // تعديل مقصود (٢ يناير ٢٠٢٧): نفس السبب — الإعدادات وسجل الأخطاء مفتوحين
        // لأي حساب (قرار الدكتور ١/١)، فالحساب بلا مفاتيح بيشوف التلاتة.
        assertEquals(
            listOf(Route.Notifications, Route.DiagnosticsScreen, Route.Settings),
            shown(emptySet())
        )
    }

    /**
     * كل مسار في الليستة عنده قرار صلاحية مكتوب. لو حد ضاف مسار جديد ومقالش صلاحيته،
     * الـ `when` في [com.drbadr.myclinic.ui.perm] مش هيكومبايل أصلاً — والفحص ده بيمسك
     * الحالة التانية: مسار بيحتاج صلاحية واتكتب `null` بالغلط.
     */
    @Test
    fun onlyNotificationsIsOpenToEveryone() {
        // تعديل مقصود (٢ يناير ٢٠٢٧): الاسم فضل زي ما هو للتاريخ، والواقع بقى تلات
        // شاشات بلا مفتاح: الإشعارات، سجل الأخطاء، والإعدادات (قرار الدكتور ١/١).
        val open = moreScreenRoutes { true }.filter { it.perm == null }
        assertEquals(listOf(Route.Notifications, Route.DiagnosticsScreen, Route.Settings), open)
    }
}

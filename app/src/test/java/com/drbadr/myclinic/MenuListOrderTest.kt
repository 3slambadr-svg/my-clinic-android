package com.drbadr.myclinic

import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.moreScreenRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ترتيب ليستة «المزيد» (اللي بتفتح من ☰ ومن تاب «المزيد») للدكتور.
 *
 * القاعدة اللي اتقالت ٢٧/١٢: «الإعدادات آخر حاجة». و«سجل الأخطاء» قبلها، مش بعدها.
 * الاختبار بيقيس [moreScreenRoutes] نفسها — الدالة اللي الشاشة بترسم منها.
 */
class MenuListOrderTest {

    @Test
    fun settingsIsTheLastRow() {
        assertEquals(Route.Settings, moreScreenRoutes { true }.last())
    }

    @Test
    fun diagnosticsSitsRightBeforeSettings() {
        val all = moreScreenRoutes { true }
        assertEquals(Route.DiagnosticsScreen, all[all.size - 2])
    }

    @Test
    fun noRouteIsListedTwice() {
        // «الرئيسية» كانت أول عنصر لحد ٢٩/١٢، لما اتشالت من «المزيد» مع الحجوزات
        // والمرضى والتقارير (مكانهم الشريط السفلي). اللي بيتقاس دلوقتي: مفيش تكرار
        // ومفيش قايمة فاضية — القاعدة القديمة «الرئيسية الأول» اتغيّرت بقرار.
        val all = moreScreenRoutes { true }
        assertTrue("ليستة «المزيد» فاضية", all.isNotEmpty())
        val ids = all.map { it.id }
        assertEquals("مسار مكرر في الليستة: $ids", ids.size, ids.distinct().size)
    }

    /**
     * صفين بنفس الاسم = اللي الدكتور شافه في اللقطة («الحسابات» مكتوبة مرتين).
     * الاتنين كانوا بيفتحوا نفس الشاشة، فالغلط كان في الاسم. ده اللي بيمنع رجوعه.
     */
    @Test
    fun noTwoRowsCarryTheSameName() {
        val titles = moreScreenRoutes { true }.map { it.title }
        assertEquals("صفين بنفس الاسم في الليستة: $titles", titles.size, titles.distinct().size)
    }

    @Test
    fun theTwoAccountsRowsAreNamedDifferently() {
        assertEquals("الحسابات", Route.Accounts.title)
        assertEquals("حسابات النهاردة", Route.AccountsToday.title)
    }

    @Test
    fun everyRowHasATitleToShow() {
        moreScreenRoutes { true }.forEach {
            assertTrue("مسار من غير عنوان مش هيتقرا: ${it.id}", it.title.isNotBlank())
        }
    }
}

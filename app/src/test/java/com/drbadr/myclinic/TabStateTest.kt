package com.drbadr.myclinic

import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.TabState
import com.drbadr.myclinic.ui.moreScreenRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * مفاتيح حالة التابات (`ui/TabState.kt`): مين بيرجع بحالته لما الدكتور يرجع له، ومين لأ.
 *
 * اللي هنا: القرار اللي `Box2` بيبني عليه (`SaveableStateProvider` بمفتاح). اللي مش هنا:
 * إن الحالة نفسها بترجع فعلًا بعد رسم وتبديل تاب — ده بيتقاس على جهاز، والمفتاح هو
 * الحاجة الوحيدة اللي الكود بيقررها.
 */
class TabStateTest {

    /** الشريط السفلي: أربع تابات، وكل واحدة لازم ترجع بحالتها. */
    @Test
    fun theBottomBarTabsKeepTheirState() {
        listOf(Route.Home, Route.Bookings, Route.Patients, Route.Reports).forEach {
            assertEquals("تاب ${it.id} مش محتفظ بحالته", it.id, TabState.keyFor(it))
        }
    }

    /**
     * كل شاشة في «المزيد» بترجع بحالتها كمان. من غير السطر ده تاب بيرجع وتاب لأ،
     * والفرق بينهم مالهوش سبب ظاهر للدكتور.
     */
    @Test
    fun everyScreenInMoreKeepsItsState() {
        moreScreenRoutes { true }.forEach {
            assertNotNull("مفيش مفتاح حفظ للشاشة ${it.id} اللي في «المزيد»", TabState.keyFor(it))
        }
    }

    /** المفتاح = `id` الوجهة: نفس اللي الحركة بتعتبره شاشة واحدة (`contentKey`). */
    @Test
    fun theKeyIsTheRouteId() {
        assertEquals("accounts", TabState.keyFor(Route.Accounts))
        assertEquals("accounts-today", TabState.keyFor(Route.AccountsToday))
        assertEquals("settings", TabState.keyFor(Route.Settings))
    }

    /**
     * ملف المريض مابيرجعش بحالة الملف اللي قبله: كل الملفات بنفس الـ`id` (`patient`)،
     * فمفتاح واحد كان هينقل بحث/إزاحة مريض لمريض تاني — نفس العطل اللي
     * `ScrollMemory.keyFor` بيحلّه للإزاحة.
     */
    @Test
    fun aPatientFileStartsFresh() {
        assertNull(TabState.keyFor(Route.PatientFile("p-1")))
        assertNull(TabState.keyFor(Route.PatientFile("p-2")))
    }

    /** روشتات مريض واحد مابتورّثش تاب الروشتات: الـ`id` واحد، والحالتين مختلفتين. */
    @Test
    fun aPatientsPrescriptionsDoNotInheritThePrescriptionsTab() {
        assertEquals("prescriptions", TabState.keyFor(Route.Prescriptions))
        assertNull(TabState.keyFor(Route.PrescriptionsFor("p-1")))
    }
}

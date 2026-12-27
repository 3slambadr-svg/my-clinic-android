package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * آخر شاشة: التطبيق بيرجع للي كان فيه بعد ما يتقفل (طلب الدكتور في 22/12).
 *
 * اللي هنا: المفتاح اللي بيتحفظ، والقرار اللي `restoreRoute` بتاخده لما الشاشة ترجع.
 * اللي مش هنا: إن العملية نفسها اتقتلت ورجعت — ده بيتقاس على جهاز، والمفتاح هو نفس
 * اللي الشاشة بتقراه في `restoreSession` فالحالتين بيعدّوا من نفس الدالة.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RouteMemoryTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    private fun prefs() = ctx().getSharedPreferences("clinic", Context.MODE_PRIVATE)

    /** ملف مريض اتفتح، التطبيق اتقفل، اتفتح تاني: بيرجع لنفس الملف — بالمعرّف. */
    @Test
    fun aPatientFileReopensOnTheSamePatient() {
        val first = AppState(demo = true, appContext = ctx())
        first.start()
        first.open(Route.PatientFile("p-77"))

        val second = AppState(demo = true, appContext = ctx())
        second.start()
        second.restoreRoute()

        assertEquals(Route.PatientFile("p-77"), second.route)
    }

    /** مسار بيتحفظ على الحساب: حساب تاني على نفس الجهاز مايورثش شاشته. */
    @Test
    fun anotherAccountDoesNotInheritTheScreen() {
        val first = AppState(demo = true, appContext = ctx())
        first.start()
        first.open(Route.Reports)

        // المفتاح اللي على الجهاز اتحفظ لحساب تاني — زي ما يحصل لو حد دخل بباسوره.
        prefs().edit().putString("last_route", "uid-someone-else|reports").commit()

        val second = AppState(demo = true, appContext = ctx())
        second.start()
        second.restoreRoute()

        assertEquals(Route.Home, second.route)
        assertNull("المفتاح بيتشال، مايفضلش يجرّب كل فتحة", prefs().getString("last_route", null))
    }

    /** مفتاح مش مفهوم (نسخة أقدم، أو مسار اتشال): الرئيسية، مش شاشة عشوائية. */
    @Test
    fun anUnknownKeyOpensNothing() {
        val s = AppState(demo = true, appContext = ctx())
        s.start()
        prefs().edit().putString("last_route", "demo-owner|lab").commit()

        s.restoreRoute()

        assertEquals(Route.Home, s.route)
    }
}

package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * مسار القفل: الضغط تحت القفل، والفك.
 *
 * الفحص ده بيقيس الحتة اللي كان فيها العطل الحقيقي: الفتح لازم يمر من `onUnlocked`،
 * لأن دي الدالة الوحيدة اللي بتطبّق `pendingAfterUnlock`. `AutoUnlock` في App.kt كان
 * بيحط `locked = false` على طول، فالفتح بالبصمة كان بيرمي الشاشة اللي الدكتور دوس عليها
 * (SPEC §3.3 و REQUIREMENTS #6).
 *
 * اللي مش هنا: مفيش قياس لشكل الشاشة ولا لمحفّز البصمة نفسه (محتاج جهاز). اللي هنا
 * منطق الحالة اللي المحفّز بينده.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LockFlowTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    /** دوس على شاشة والقفل شغال، وبعدين افتح: لازم توصل للشاشة اللي دوس عليها. */
    @Test
    fun unlockingLandsOnTheScreenTappedUnderTheLock() {
        val s = AppState(demo = true, appContext = ctx())
        s.start()
        s.lockNow()
        assertTrue(s.locked)

        s.open(Route.Patients)
        assertEquals("القفل سجّل الشاشة المطلوبة", Route.Patients, s.pendingAfterUnlock)
        assertEquals("والتطبيق لسه مقفول على شاشته", Route.Home, s.route)

        // نفس النداء اللي مسار البصمة ومسار الباسورد لازم ينادوه
        s.onUnlocked()

        assertFalse("التطبيق اتفتح", s.locked)
        assertEquals("ووصل للشاشة اللي اتطلبت، مش للرئيسية", Route.Patients, s.route)
        assertNull("والطلب المستني اتنفّذ واتشال", s.pendingAfterUnlock)
    }

    /** مسار فيه معامل (روشتات مريض) بيتطبق كمان، مش المسارات الفاضية بس. */
    @Test
    fun unlockingKeepsTheRouteParameter() {
        val s = AppState(demo = true, appContext = ctx())
        s.start()
        s.lockNow()
        val target = Route.PrescriptionsFor("p-42")
        s.open(target)
        s.onUnlocked()
        assertEquals(target, s.route)
        assertEquals("فلتر المريض بيتحدد من المسار", "p-42", s.rxPatient)
    }

    /**
     * من غير ضغطة تحت القفل: الشاشة اللي اتقفل عليها هي اللي بترجع.
     *
     * **التوقع ده اتغيّر بعد ما الدكتور قال (٢٢–٢٣/١٢) «يفتح على نفس الشاشة وآخر مكان كان
     * واقف فيه».** قبل كده كان `lockNow` بيحط `locked = true` وبس، والفحص كان بيتأكد إن
     * مفيش حاجة مستنية. دلوقتي القفل بيسجّل شاشته، فالتطبيق بيرجع لها.
     */
    @Test
    fun unlockingWithNothingTappedReturnsToTheScreenItWasLockedOn() {
        val s = AppState(demo = true, appContext = ctx())
        s.start()
        s.open(Route.Patients)
        s.lockNow()
        assertEquals("القفل سجّل الشاشة اللي هو واقف عليها", Route.Patients, s.pendingAfterUnlock)
        s.onUnlocked()
        assertFalse(s.locked)
        assertEquals("ورجع لها بعد الفتح", Route.Patients, s.route)
        assertNull(s.pendingAfterUnlock)
    }

    /** والقفل من الرئيسية بيرجع للرئيسية — مفيش انتقال مخترع. */
    @Test
    fun lockingFromHomeReturnsToHome() {
        val s = AppState(demo = true, appContext = ctx())
        s.start()
        s.lockNow()
        s.onUnlocked()
        assertFalse(s.locked)
        assertEquals(Route.Home, s.route)
        assertNull(s.pendingAfterUnlock)
    }

    /**
     * القفل بعد فتح: `lockNow` بيقفل تاني، والضغطة اللي بعدها بتتسجل من جديد.
     * اللي مش متقاس هنا: مؤقّت الخلفية (`onForeground`/`onBackground`) — بيعتمد على
     * ساعة النظام، والقياس بتاعه على جهاز.
     */
    @Test
    fun lockNowLocksAgainAndTakesTheNextRequest() {
        val s = AppState(demo = true, appContext = ctx())
        s.start()
        s.onUnlocked()
        assertFalse(s.locked)

        s.lockNow()
        assertTrue(s.locked)
        s.open(Route.Notifications)
        assertEquals(Route.Notifications, s.pendingAfterUnlock)
        s.onUnlocked()
        assertEquals(Route.Notifications, s.route)
    }

    @Test
    fun assigningAnAlreadyEnabledFaceSettingDoesNotDuplicateItsLog() {
        val context = ctx()
        context.getSharedPreferences("clinic", Context.MODE_PRIVATE).edit()
            .putBoolean("bio_face", false)
            .commit()
        val s = AppState(demo = true, appContext = context)
        s.start()
        s.diag.clear()

        s.bioFace = true
        s.bioFace = true
        s.bioFace = true

        val enableEntries = s.diag.all().filter { it.cause == "اتشغّل الفتح ببصمة الوش" }
        assertEquals(1, enableEntries.size)
    }
}

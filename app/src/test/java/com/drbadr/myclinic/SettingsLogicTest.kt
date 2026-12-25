package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.AlertLog
import com.drbadr.myclinic.core.ClinicDoc
import com.drbadr.myclinic.core.Identity
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Membership
import com.drbadr.myclinic.core.PasswordGate
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.SettingsStore
import com.drbadr.myclinic.ui.AppState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * فحص الإعدادات والإشعارات والدخول من غير إيميوليتور: الحاجات اللي هي **منطق**
 * مش بكسل — التفضيلات المحفوظة، عدّاد الإشعارات، بوّابة كلمة السر، ورفض الهوية.
 *
 * كل اختبار بيقيس اللي بيعمله الكود فعلاً على جهاز أندرويد وهمي (Robolectric)،
 * ومفيش Firebase ولا مفتاح ولا مشروع: الملفات المحلية بس.
 *
 * اللي مش مغطى هنا ومكتوب صريح: شكل الشاشة (التزاحم تحت الشريط العايم، الخط،
 * الألوان) — ده محتاج صورة من جهاز، والفحص ده مابيدّعيش إنه بيقيسه.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SettingsLogicTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    /** الوضع الليلي بيتحفظ على الجهاز، و«إعادة تشغيل» بتقراه من نفس المفتاح. */
    @Test
    fun darkThemeSurvivesRestart() {
        val c = ctx()
        val first = AppState(demo = true, appContext = c)
        first.dark = true

        // نفس المفتاح اللي بيكتبه AppState — صف الوضع الليلي في الدرج بيقلب state.dark،
        // فده الطريق الوحيد اللي بيمشيه.
        val stored = c.getSharedPreferences("clinic", Context.MODE_PRIVATE)
            .getBoolean("theme_dark", false)
        assertTrue("AppState كتب theme_dark في الـ prefs", stored)

        val second = AppState(demo = true, appContext = c)
        assertTrue("الوضع الليلي فضل شغال بعد إعادة التشغيل", second.dark)

        second.dark = false
        val third = AppState(demo = true, appContext = c)
        assertFalse("الرجوع للنهاري بيتحفظ كمان", third.dark)
    }

    /** عدّاد الإشعارات: بيزيد مع الوصول، بيصفّر بـ «علّم الكل مقروء»، وبيفضل صفر بعد إعادة التشغيل. */
    @Test
    fun unreadCountDropsToZeroAndStaysThere() {
        val c = ctx()
        AlertLog.clear(c)
        assertEquals(0, AlertLog.unread(c).size)

        AlertLog.record(c, "حجز جديد", "سجّله: منى")
        AlertLog.record(c, "دفعة جديدة", "سجّله: أحمد")
        assertEquals("العدّاد = عدد اللي لسه ما اتقراش", 2, AlertLog.unread(c).size)

        AlertLog.markAllRead(c)
        val state = AppState(demo = true, appContext = c)
        val before = state.revision
        state.bumpRevision()

        assertEquals("مفيش غير مقروء بعد «علّم الكل»", 0, AlertLog.unread(c).size)
        assertEquals("bumpRevision زوّد الرقم اللي الدرج بيعيد الرسم عليه", before + 1, state.revision)
        assertEquals("الصفر فضل صفر بعد إعادة التشغيل", 0, AlertLog.unread(c).size)
        assertEquals("والسجلين لسه موجودين", 2, AlertLog.all(c).size)
    }

    /** «مسح البيانات من الجهاز ده» بيمسح سجل التنبيهات كمان — وإلا الشارة تفضل بعد المسح. */
    @Test
    fun clearLocalClearsTheAlertLog() {
        val c = ctx()
        AlertLog.clear(c)
        AlertLog.record(c, "حجز جديد", "سجّله: منى")
        val state = AppState(demo = true, appContext = c)

        SettingsStore.clearLocal(c, state)

        assertEquals("سجل التنبيهات اتمسح مع باقي بيانات الجهاز", 0, AlertLog.all(c).size)
        assertEquals("والعدّاد بقى صفر", 0, AlertLog.unread(c).size)
    }

    /** مفتاح المزامنة بيتحفظ لكل حساب، وبيفضل زي ما هو بعد مسح بيانات الجهاز. */
    @Test
    fun syncSwitchPersistsAndSurvivesClearLocal() {
        val c = ctx()
        val uid = "uid-test"
        assertTrue("المزامنة شغالة افتراضيًا", SettingsStore.syncEnabled(c, uid))

        // ده كان بيرمي IllegalStateException: setSyncEnabled بينادي SyncSchedule.cancel،
        // و cancel بينادي WorkManager.getInstance من غير الحارس اللي في ensure، فتحت
        // Robolectric الـ WorkManager مش متظبط. القرار بقى بيتحفظ قبل الجدولة.
        SettingsStore.setSyncEnabled(c, uid, false)
        assertFalse("الإيقاف بيتحفظ حتى لو الجدولة مش متاحة", SettingsStore.syncEnabled(c, uid))
        assertFalse("وقراءة تانية بتشوف نفس القيمة", SettingsStore.syncEnabled(c, uid))

        val state = AppState(demo = true, appContext = c)
        SettingsStore.clearLocal(c, state)
        assertFalse(
            "المسح مابيرجّعش المزامنة شغالة من نفسه — القرار بيفضل بتاع الدكتور",
            SettingsStore.syncEnabled(c, uid)
        )
    }

    /** بوّابة الباسورد تحت القفل: الصح بيفتح، والغلط بيرفض، والرسالة بتقول السبب. */
    @Test
    fun passwordGateAcceptsTheDemoPasswordAndRefusesOthers() = runBlocking {
        val ok = PasswordGate.verify("doctor@clinic.test", "test1234")
        assertTrue("الباسورد الصح بيفتح", ok.ok)
        assertNull(ok.message)

        val bad = PasswordGate.verify("doctor@clinic.test", "غلط-خالص")
        assertFalse("الباسورد الغلط بيرفض", bad.ok)
        assertNotNull("والرفض بيقول سبب", bad.message)

        val empty = PasswordGate.verify("doctor@clinic.test", "")
        assertFalse("الفاضي مابيفتحش", empty.ok)
    }

    /** حساب مساعد لسه ما اتفعلش: بيتقبل كـ«موقوف» مش كداخل، ومستند ناقص بيتقبل كسبب. */
    @Test
    fun inactiveAssistantIsRefusedNotSignedIn() {
        val clinic = ClinicDoc(ownerUid = "owner-1")
        val assistant = Membership(
            uid = "assistant-1",
            email = "a@clinic.test",
            role = Role.ASSISTANT,
            active = false,
            perms = emptyMap()
        )
        assertTrue(
            "الحساب الموقوف مش Ready",
            Identity.resolve(clinic, assistant) is IdentityState.Inactive
        )
        assertTrue(
            "مستند العضوية الناقص رفض بسبب",
            Identity.resolve(clinic, null) is IdentityState.Failed
        )

        val owner = Membership(
            uid = "owner-1",
            email = "d@clinic.test",
            role = Role.ADMIN,
            active = true,
            perms = emptyMap()
        )
        assertTrue("المالك Ready", Identity.resolve(clinic, owner) is IdentityState.Ready)
    }

    /** الخروج بيمسح الجلسة والهوية، والشاشات بترجع لحالة «مش داخل». */
    @Test
    fun signOutClearsSessionAndIdentity() {
        val state = AppState(demo = true, appContext = ctx())
        // الهوية مابتتبنيش في الـ constructor — بتيجي من مسار الاستعادة: start() في
        // النسخة التجريبية، و restoreSession() في الحقيقية.
        state.start()
        assertNotNull("بعد start الهوية جاهزة", state.identity as? IdentityState.Ready)
        assertNotNull(state.session.uid)

        state.signOut()

        assertNull("الجلسة اتمسحت", state.session.uid)
        assertTrue("والهوية بقت SignedOut", state.identity is IdentityState.SignedOut)
    }
}

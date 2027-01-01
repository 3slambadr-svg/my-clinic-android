package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.AlertLog
import com.drbadr.myclinic.core.DeviceRegistry
import com.drbadr.myclinic.core.DriveAuth
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.PaymentConflict
import com.drbadr.myclinic.core.PaymentConflicts
import com.drbadr.myclinic.core.ReminderLog
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.ServicePrices
import com.drbadr.myclinic.core.SessionWipe
import com.drbadr.myclinic.core.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.ZonedDateTime

/**
 * اللي بيفضل على الجهاز بعد الخروج — وبعد دخول حساب تاني.
 *
 * **العيب اللي الملف ده بيحرسه (مراجعة أمان ١/١):** الخروج كان بيقفل الجلسة ويمسح
 * المرآة من الذاكرة، وعلى القرص كان بيفضل توكن درايف (مفتاح يكتب في درايف الدكتور)،
 * وكاش هوية، وأسماء مرضى ومبالغ في تعارضات الدفع والتذكيرات ونصوص التنبيهات.
 *
 * **واللي ممنوع يتمسح كمان متقاس هنا:** الطابور (فيه دفعات اتاخدت ومش وصلت السحابة)،
 * وإعدادات التليفون (الثيم والقفل)، وقرار المزامنة — دي مش بتاعة الحساب.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SessionWipeTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    private fun prefs(name: String) = ctx().getSharedPreferences(name, Context.MODE_PRIVATE)

    @Before
    fun setUp() {
        Outbox.init(ctx())
        Outbox.clear()
        SessionWipe.wipeAccount(ctx())
        prefs("clinic_account").edit().clear().apply()
    }

    // ------------------------------------------------------------ اللي بيتنضّف

    @Test
    fun theIdentityCacheIsGoneAfterSignOut() {
        // إيميل الحساب واسمه وصلاحياته.
        prefs("identity_cache").edit().putString("uid-doc", "{\"uid\":\"uid-doc\"}").apply()
        assertTrue(prefs("identity_cache").all.isNotEmpty())

        SessionWipe.wipeAccount(ctx())

        assertTrue("كاش الهوية فضل على الجهاز بعد الخروج", prefs("identity_cache").all.isEmpty())
    }

    @Test
    fun theDriveKeyIsGoneAfterSignOut() {
        // توكن درايف: مفتاح يكتب في درايف الدكتور، وكان بيفضل بعد الخروج.
        DriveAuth.save(ctx(), "ya29.fake-token", System.currentTimeMillis() + 3_600_000)
        assertTrue(DriveAuth.granted(ctx()))

        SessionWipe.wipeAccount(ctx())

        assertFalse("درايف لسه متوصل بعد الخروج", DriveAuth.connected(ctx()))
        assertFalse("علامة الموافقة على درايف فضلت", DriveAuth.granted(ctx()))
        assertTrue(prefs("drive-connection").all.isEmpty())
        assertTrue("معرّف فولدر النسخ فضل", prefs("drive_backup").all.isEmpty())
    }

    @Test
    fun thePaymentConflictsAreGone() {
        // أسماء مرضى + مبالغ + مين سجّل إيه.
        PaymentConflicts.add(
            ctx(),
            PaymentConflict(
                conflictDocId = "c1",
                paymentId = "pay1",
                patientId = "p1",
                patientName = "مريض تجريبي",
                bookingId = "bk1",
                visitId = "v1",
                amountA = 30_000,
                byA = "منى",
                atA = 1_700_000_000_000,
                amountB = 50_000,
                byB = "سارة",
                atB = 1_700_000_100_000
            )
        )
        assertTrue(PaymentConflicts.all(ctx()).isNotEmpty())

        SessionWipe.wipeAccount(ctx())

        assertTrue("تعارضات الدفع (أسماء ومبالغ) فضلت بعد الخروج", PaymentConflicts.all(ctx()).isEmpty())
    }

    @Test
    fun theAlertTextsAreGone() {
        // عنوان تنبيه المسح فيه اسم المريض: «مسح ملف — منى».
        AlertLog.record(ctx(), "مسح ملف — مريض تجريبي", "مسحه: سارة")
        assertTrue(AlertLog.all(ctx()).isNotEmpty())

        SessionWipe.wipeAccount(ctx())

        assertTrue("نصوص التنبيهات فضلت على الجهاز", AlertLog.all(ctx()).isEmpty())
    }

    @Test
    fun theReminderKeysAndFallbackAreGone() {
        ReminderLog.markSent(ctx(), "fu:p1:2027-01-01", ZonedDateTime.now())
        assertTrue(ReminderLog.wasSent(ctx(), "fu:p1:2027-01-01"))
        // التذكيرات المحسوبة للجولة الجاية: أسماء مرضى ومبالغ.
        prefs("clinic_reminder_fallback").edit().putString("pending", "[{\"title\":\"مريض تجريبي\"}]").apply()

        SessionWipe.wipeAccount(ctx())

        assertFalse("مفاتيح التذكيرات فضلت", ReminderLog.wasSent(ctx(), "fu:p1:2027-01-01"))
        assertTrue("التذكيرات المحسوبة فضلت", prefs("clinic_reminder_fallback").all.isEmpty())
    }

    @Test
    fun theDeviceRoleAndMoneyFlagAreGone() {
        DeviceRegistry.rememberRole(ctx(), Role.ADMIN)
        DeviceRegistry.rememberAccounts(ctx(), true)
        assertTrue(DeviceRegistry.canSeeAccounts(ctx()))

        SessionWipe.wipeAccount(ctx())

        assertFalse("صلاحية الفلوس فضلت على الجهاز لحساب مش موجود", DeviceRegistry.canSeeAccounts(ctx()))
        assertEquals(Role.ASSISTANT, DeviceRegistry.role(ctx()))
    }

    @Test
    fun theClinicPricesAndSyncStampsAreGone() {
        ServicePrices.save(ctx(), mapOf("sv1" to 300.0))
        prefs("sync").edit().putString("uid-doc|patients", "2027-01-01T10:00:00Z").apply()

        SessionWipe.wipeAccount(ctx())

        assertTrue("أسعار الخدمات فضلت", ServicePrices.load(ctx()).isEmpty())
        assertTrue("تواريخ المزامنة فضلت", prefs("sync").all.isEmpty())
    }

    @Test
    fun theClinicCardAndTheLastRouteAreGoneButTheLookStays() {
        val clinic = prefs("clinic")
        clinic.edit()
            .putString("theme_mode", "DARK")
            .putInt("lock_after_minutes", 5)
            .putString("last_route", "patient")
            .putString("scroll:patientscreen:p1|uid-doc", "400")
            .apply()

        SessionWipe.wipeAccount(ctx())

        // الحساب: المسار وإزاحة الشاشة.
        assertFalse(clinic.contains("last_route"))
        assertFalse(clinic.contains("scroll:patientscreen:p1|uid-doc"))
        // التليفون: الشكل والقفل بيتفضلوا.
        assertEquals("DARK", clinic.getString("theme_mode", null))
        assertTrue("قفل الشاشة فضل", clinic.getInt("lock_after_minutes", 0) == 5)
    }

    @Test
    fun theClinicSettingsGoButTheSyncDecisionStays() {
        SettingsStore.setSyncEnabled(ctx(), "uid-doc", false)
        SettingsStore.markSynced(ctx(), "uid-doc")
        assertTrue(prefs("clinic_settings").contains("last_sync_at_uid-doc"))

        SessionWipe.wipeAccount(ctx())

        assertFalse("وقت آخر مزامنة فضل", prefs("clinic_settings").contains("last_sync_at_uid-doc"))
        assertFalse(
            "قرار المزامنة بتاع الحساب اتطيّر — الرجوع الصامت للمزامنة ممنوع",
            SettingsStore.syncEnabled(ctx(), "uid-doc")
        )
        assertTrue(prefs("clinic_settings").contains("sync_enabled_uid-doc"))
    }

    // ------------------------------------------------------------ اللي ممنوع يتمسح

    @Test
    fun theOutboxSurvives() {
        // دفعة اتاخدت من مريض ومش وصلت السحابة: مسحها = فلوس ضاعت.
        Outbox.enqueue("payments", "pay1", mapOf("amount" to 300.0), "uid-doc")
        assertEquals(1, Outbox.pendingCount())

        SessionWipe.wipeAccount(ctx())

        assertEquals("الطابور اتمسح مع الخروج — الدفعة اللي ماطلعتش ضاعت", 1, Outbox.pendingCount())
        assertTrue(Outbox.pendingIds("payments").contains("pay1"))
    }

    // ------------------------------------------------------------ حساب تاني على نفس الجهاز

    @Test
    fun theFirstSignInOnADeviceIsNotAnAccountChange() {
        // جهاز جديد: مفيش حاجة قديمة تتنضّف، ومفيش سبب نمسح كاش لسه ملك حد.
        assertFalse(SessionWipe.isAccountChange("", "uid-doc"))
        assertFalse(SessionWipe.onSessionStart(ctx(), "uid-doc"))
        assertEquals("uid-doc", SessionWipe.lastAccount(ctx()))
    }

    @Test
    fun theSameAccountComingBackDoesNotWipe() {
        SessionWipe.onSessionStart(ctx(), "uid-doc")
        prefs("clinic_alerts").edit().putString("list", "[]").apply()

        assertFalse("نفس الحساب اتعامل كإنه حساب تاني", SessionWipe.onSessionStart(ctx(), "uid-doc"))
    }

    @Test
    fun aDifferentAccountOnTheSameDeviceWipes() {
        SessionWipe.onSessionStart(ctx(), "uid-doc")
        AlertLog.record(ctx(), "حجز جديد", "سجّله: منى")
        prefs("identity_cache").edit().putString("uid-doc", "{}").apply()

        val changed = SessionWipe.onSessionStart(ctx(), "uid-assistant")

        assertTrue("حساب تاني دخل من غير أي تنضيف", changed)
        assertTrue(AlertLog.all(ctx()).isEmpty())
        assertTrue(prefs("identity_cache").all.isEmpty())
        assertEquals("uid-assistant", SessionWipe.lastAccount(ctx()))
    }
}

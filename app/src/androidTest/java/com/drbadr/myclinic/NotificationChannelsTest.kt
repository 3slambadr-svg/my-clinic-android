package com.drbadr.myclinic

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.NotificationCenter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * **القنوات بتهز فعلًا على تثبيت نظيف** — العيب اللي الدكتور شافه على جهازين
 * (٣١/١٢ ٥:٠٣: سطر الفيبريشن بيقول «مقفول»).
 *
 * السبب: القنوات اتكريت قبل ما إذن `VIBRATE` يدخل الـmanifest، وأندرويد بيقفل إعدادات
 * القناة بعد إنشائها. فالحل قنوات بمعرّف جديد (`bookings_v2` / `payments_v2`)
 * بتتكريت بـ`enableVibration(true)`، والقديمة بتتمسح.
 *
 * **ليه التستات القديمة مالقفتهوش:** `MoreScreenNoLockRowTest` كان بيتأكد إن *سطر*
 * «الفيبريشن» موجود على الشاشة، مش إن القناة نفسها مفعّلة. والحكم كان بيتقري من
 * `shouldVibrate()` على جهاز الإيموليتور اللي القناة عليه اتكريت في نفس الجلسة —
 * مش على جهاز القناة عليه من نسخة قديمة. الفرق ده هو العيب كله.
 *
 * التست هنا بيمسح القنوات الأول، فبيحاكي **تثبيت نظيف** بغض النظر عن حالة الجهاز.
 */
@RunWith(AndroidJUnit4::class)
class NotificationChannelsTest {

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext
    private val mgr: NotificationManager
        get() = ctx.getSystemService(NotificationManager::class.java)

    private fun wipe() {
        listOf(
            NotificationCenter.CHANNEL_BOOKINGS,
            NotificationCenter.CHANNEL_PAYMENTS,
            NotificationCenter.CHANNEL_SYSTEM,
            NotificationCenter.CHANNEL_BOOKINGS_OLD,
            NotificationCenter.CHANNEL_PAYMENTS_OLD,
            NotificationCenter.CHANNEL_SYSTEM_OLD
        ).forEach { runCatching { mgr.deleteNotificationChannel(it) } }
    }

    /** العيب نفسه: **كل** قنوات التنبيه لازم ترجع `shouldVibrate() == true` من غير تدخل. */
    @Test
    fun all_alert_channels_vibrate_on_a_clean_install() {
        wipe()
        NotificationCenter.ensureChannels(ctx)

        val bookings = mgr.getNotificationChannel(NotificationCenter.CHANNEL_BOOKINGS)
        val payments = mgr.getNotificationChannel(NotificationCenter.CHANNEL_PAYMENTS)
        val alerts = mgr.getNotificationChannel(NotificationCenter.CHANNEL_SYSTEM)
        assertNotNull("قناة الحجوزات ماتكريتش", bookings)
        assertNotNull("قناة الدفعات ماتكريتش", payments)
        assertNotNull("قناة تنبيهات العيادة ماتكريتش", alerts)
        assertTrue("قناة الحجوزات مش مهززة — enableVibration مش واصل", bookings!!.shouldVibrate())
        assertTrue("قناة الدفعات مش مهززة — enableVibration مش واصل", payments!!.shouldVibrate())
        // طلب الدكتور ٣١/١٢ ٥:٣٤: «فعّله على جميع الإشعارات» — تنبيهات العيادة كمان.
        assertTrue("قناة تنبيهات العيادة مش مهززة — enableVibration مش واصل", alerts!!.shouldVibrate())
        // وأهمية عالية: الاهتزاز على الصامت بيتحكم فيها كمان.
        assertEquals(NotificationManager.IMPORTANCE_HIGH, bookings.importance)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, payments.importance)
        // تنبيهات العيادة تفضل DEFAULT: طلب الهز بس، مش تغيير الأهمية.
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, alerts.importance)
    }

    /** القديمة بتتمسح — مفيش قناتين في إعدادات الموبايل. */
    @Test
    fun the_old_channels_are_deleted() {
        wipe()
        // نكريت القديمة الأول كأنها من نسخة سابقة. من غير السطرين دول التست بيثبت
        // إن القديمة «مش موجودة» — وده كان هيكون صح حتى لو الكود مانسحهاش أبدًا،
        // لأن اللي مسحها كان الـwipe فوق. الشرط المسبق هو اللي يخلي الحكم على الكود.
        NotificationChannel(
            NotificationCenter.CHANNEL_BOOKINGS_OLD, "الحجوزات", NotificationManager.IMPORTANCE_HIGH
        ).let { mgr.createNotificationChannel(it) }
        NotificationChannel(
            NotificationCenter.CHANNEL_PAYMENTS_OLD, "الدفعات", NotificationManager.IMPORTANCE_HIGH
        ).let { mgr.createNotificationChannel(it) }
        NotificationChannel(
            NotificationCenter.CHANNEL_SYSTEM_OLD, "تنبيهات العيادة", NotificationManager.IMPORTANCE_DEFAULT
        ).let { mgr.createNotificationChannel(it) }
        assertNotNull(
            "الشرط المسبق فشل: القناة القديمة ماتكريتش قبل النداء، فالتست مش بيقيس حاجة",
            mgr.getNotificationChannel(NotificationCenter.CHANNEL_BOOKINGS_OLD)
        )
        assertNotNull(
            "الشرط المسبق فشل: القناة القديمة ماتكريتش قبل النداء، فالتست مش بيقيس حاجة",
            mgr.getNotificationChannel(NotificationCenter.CHANNEL_PAYMENTS_OLD)
        )
        assertNotNull(
            "الشرط المسبق فشل: القناة القديمة ماتكريتش قبل النداء، فالتست مش بيقيس حاجة",
            mgr.getNotificationChannel(NotificationCenter.CHANNEL_SYSTEM_OLD)
        )

        NotificationCenter.ensureChannels(ctx)

        assertNull("القناة القديمة «bookings» لسه موجودة — ensureChannels مانسحهاش", mgr.getNotificationChannel(NotificationCenter.CHANNEL_BOOKINGS_OLD))
        assertNull("القناة القديمة «payments» لسه موجودة — ensureChannels مانسحهاش", mgr.getNotificationChannel(NotificationCenter.CHANNEL_PAYMENTS_OLD))
        assertNull("القناة القديمة «system» لسه موجودة — ensureChannels مانسحهاش", mgr.getNotificationChannel(NotificationCenter.CHANNEL_SYSTEM_OLD))
    }

    /** والإذن نفسه: من غيره النظام مابيهزّش مهما كان في القناة. */
    @Test
    fun the_app_holds_the_vibrate_permission() {
        assertEquals(
            "إذن VIBRATE مش متدي — الإشعارات مش هتهز",
            PackageManager.PERMISSION_GRANTED,
            ctx.checkSelfPermission(Manifest.permission.VIBRATE)
        )
    }
}

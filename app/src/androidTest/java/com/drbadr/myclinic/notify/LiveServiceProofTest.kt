package com.drbadr.myclinic.notify

import android.app.NotificationManager
import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.ClinicLiveService
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * الخدمة الدايمة: بتشتغل، وإشعارها بيقول «العيادة شغالة» وبس.
 *
 * اللي بيتقاس هنا: إن الإشعار موجود بنصه بالظبط، وإنه **مفيهوش أي بيانات مريض** —
 * ده إشعار بيتشاف على شاشة القفل، وأي حد بيشيل الموبايل بيقراه.
 */
@RunWith(AndroidJUnit4::class)
class LiveServiceProofTest {

    private val ctx: Context = InstrumentationRegistry.getInstrumentation().targetContext

    /** نفس تجهيز نسخة الـ CI. على demo مابتلمسش حاجة. */
    @Before
    fun prepareTheLiveWorld() {
        LiveProofSetup.prepare()
    }

    @Test
    fun thePermanentNotificationSaysOnlyThatTheClinicIsRunning() {
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        var found: android.app.Notification? = null
        for (i in 0 until 40) {
            found = mgr.activeNotifications.firstOrNull { it.id == ClinicLiveService.NOTIF_ID }?.notification
            if (found != null) break
            Thread.sleep(250)
        }
        val n = found
        assertTrue(
            "مفيش إشعار خدمة دايمة (id=${ClinicLiveService.NOTIF_ID}) — الخدمة مش شغالة، " +
                "فالليسنر بيقطع مع أول خروج من الشاشة. الموجود: " +
                mgr.activeNotifications.joinToString { "${it.id}" },
            n != null
        )
        val extras = n!!.extras
        val title = extras.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(android.app.Notification.EXTRA_TEXT)?.toString().orEmpty()
        val all = "$title · $text"
        println("LIVE|title=$title|text=$text|flags=${n.flags}")
        assertTrue("عنوان الإشعار لازم يكون «العيادة شغالة» — لقيت: «$title»", title.contains("العيادة شغالة"))
        // مفيش بيانات مريض: مفيش أرقام ولا «دفعت» ولا «متبقي» ولا اسم.
        assertTrue("الإشعار فيه أرقام — ده بيتشاف على شاشة القفل: «$all»", !all.any { it.isDigit() })
        assertTrue("الإشعار فيه كلمة فلوس — ممنوع على شاشة القفل: «$all»", !all.contains("دفع") && !all.contains("متبق"))
    }
}

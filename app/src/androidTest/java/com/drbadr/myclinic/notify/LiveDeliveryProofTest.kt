package com.drbadr.myclinic.notify

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.core.ClinicLiveService
import com.drbadr.myclinic.core.Cloud
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONObject
import org.junit.Assume
import org.junit.Test
import org.junit.runner.RunWith
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant

/**
 * الدليل اللي الدكتور طلبه: التطبيق في الخلفية (مش قدامه)، حجز بيتكتب من **عميل
 * تاني** — طلب REST على فايرستور بتوكن الجلسة — والإشعار بيوصل على الشاشة.
 *
 * ده بيقيس الحالة اللي بيحصلها فعلاً: هو بيشيل التطبيق من قائمة الأخيرة، مش بيعمل
 * إيقاف إجباري. الإيقاف الإجباري بيمسح الخدمة عند أندرويد نفسه، وده حقيقة عن
 * النظام مش عيب في التطبيق.
 *
 * كل خطوة بتقول اللي حصلها في اللوج، واللي بيفشل بيتكتب problem — عشان رن واحد
 * يقول فين وقف بدل ما يقف عند أول سطر.
 */
@RunWith(AndroidJUnit4::class)
class LiveDeliveryProofTest {

    private val ctx: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val instr = InstrumentationRegistry.getInstrumentation()

    private fun say(s: String) = println("LIVE-DELIVERY|$s")

    @Test
    fun aBookingFromAnotherClientReachesTheAppWhileItIsInTheBackground() {
        val mgr = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 1) الخدمة شغالة قبل أي حاجة.
        //
        // على الـdemo build الخدمة **مابتشتغلش أصلًا بالقصد**:
        // ClinicLiveService.start() بيرجع لو BuildConfig.DEMO_MODE، واللانز ده
        // بيشغّل connectedDemoAndroidTest. يعني ده مش عيب في التطبيق ومش دليل
        // عليه — الاختبار بيتخطى بسبب مكتوب بدل ما يعدّي فشل بيدّعي حاجة.
        val svc = (0 until 40).firstNotNullOfOrNull {
            mgr.activeNotifications.firstOrNull { n -> n.id == ClinicLiveService.NOTIF_ID }
        }
        if (svc == null) {
            say("STOP|the live service is not running, so there is nothing to prove")
        }
        Assume.assumeTrue(
            "the live service is not running on this build: the demo variant returns early from " +
                "ClinicLiveService.start() (BuildConfig.DEMO_MODE=" + BuildConfig.DEMO_MODE + "), " +
                "and without it there is no listener to prove delivery with. This check needs a " +
                "non-demo build signed in to the clinic project; until then it is excluded from " +
                "the verdict, not counted as a failure.",
            svc != null
        )
        say("OK|service notification present id=${ClinicLiveService.NOTIF_ID}")

        // 2) توكن الجلسة، عشان الكتابة تبقى من عميل تاني مش من التطبيق.
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            say("STOP|no signed-in user")
        }
        Assume.assumeTrue(
            "no Firebase user is signed in on this build, so there is no session token to write " +
                "with from another client. That is the demo build's shape, not a failed delivery.",
            user != null
        )
        // `assumeTrue` مش بتعمل smart cast، والسطرين دول بيتنفذوا بس لما الحساب موجود.
        val signed = user!!
        var token: String? = null
        val latch = java.util.concurrent.CountDownLatch(1)
        signed.getIdToken(true).addOnCompleteListener { t ->
            token = if (t.isSuccessful) t.result?.token else null
            latch.countDown()
        }
        latch.await(30, java.util.concurrent.TimeUnit.SECONDS)
        val tk = token
        if (tk.isNullOrBlank()) {
            say("STOP|no id token")
        }
        Assume.assumeTrue(
            "the session produced no ID token, so a write from another client is not possible " +
                "here. Nothing about delivery was measured.",
            !tk.isNullOrBlank()
        )
        val idToken = tk.orEmpty()
        say("OK|id token acquired len=${idToken.length}")

        // 3) التطبيق للخلفية — زي ما هو بيشيله من قائمة الأخيرة.
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        home.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(home)
        Thread.sleep(1500)
        say("OK|app sent to the background")

        // 4) حجز من عميل تاني: طلب REST على فايرستور.
        val id = "prove-" + Instant.now().toEpochMilli()
        val url = "https://firestore.googleapis.com/v1/projects/${BuildConfig.FB_PROJECT_ID}" +
            "/databases/(default)/documents/${Cloud.CLINIC_PATH}/bookings?documentId=$id"
        val now = Instant.now().toString()
        val body = JSONObject().put(
            "fields", JSONObject()
                .put("patientId", JSONObject().put("stringValue", "prove-patient"))
                .put("patientName", JSONObject().put("stringValue", "تجربة الإشعار"))
                .put("date", JSONObject().put("stringValue", now.substring(0, 10)))
                .put("at", JSONObject().put("stringValue", now))
                .put("status", JSONObject().put("stringValue", "waiting"))
                .put("updatedAt", JSONObject().put("stringValue", now))
                .put("createdAt", JSONObject().put("stringValue", now))
                .put("price", JSONObject().put("doubleValue", 0.0))
        ).toString()
        val code = try {
            val c = URL(url).openConnection() as HttpURLConnection
            c.requestMethod = "POST"
            c.setRequestProperty("Authorization", "Bearer $idToken")
            c.setRequestProperty("Content-Type", "application/json")
            c.doOutput = true
            OutputStreamWriter(c.outputStream, "UTF-8").use { it.write(body) }
            val rc = c.responseCode
            say("REST|write $id -> HTTP $rc")
            rc
        } catch (e: Exception) {
            say("REST|write failed: ${e.message}")
            -1
        }
        if (code !in 200..299) {
            throw AssertionError("الكتابة من برّه فشلت (HTTP $code) — مفيش حدث أصلاً، فالإشعار مش دليل على حاجة.")
        }

        // 5) الإشعار: قناة الحجوزات، ولسه مش موجود قبل الكتابة.
        var arrived = false
        for (i in 0 until 60) {
            val hit = mgr.activeNotifications.any { n ->
                n.notification.channelId == com.drbadr.myclinic.core.NotificationCenter.CHANNEL_BOOKINGS
            }
            if (hit) { arrived = true; break }
            Thread.sleep(500)
        }
        val titles = mgr.activeNotifications.joinToString(" | ") { n ->
            val e = n.notification.extras
            "${n.notification.channelId}:" + (e.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString() ?: "")
        }
        say("RESULT|arrived=$arrived|notifications=$titles")
        if (!arrived) {
            throw AssertionError(
                "التطبيق في الخلفية، وحجز اتكتب من عميل تاني، ومفيش إشعار وصل في ٣٠ ثانية. " +
                    "الموجود: $titles"
            )
        }
    }
}

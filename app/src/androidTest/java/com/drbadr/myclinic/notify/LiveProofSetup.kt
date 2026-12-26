package com.drbadr.myclinic.notify

import android.content.Context
import android.content.Intent
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.MainActivity
import com.drbadr.myclinic.core.ClinicLiveService
import com.drbadr.myclinic.core.Cloud
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * اللي بيجهّز عالم نسخة الـ CI (`citest`) قبل أي قياس إشعار.
 *
 * الفرق بينها وبين اللانة التجريبية (demo): الديمو مالهاش سحابة أصلاً — مفيش
 * FirebaseApp، ومفيش حساب، والخدمة الدايمة بترجع من أول سطر (`DEMO_MODE`)،
 * فالاختبارات دي بتتخطّى. وهنا بقى فيه سحابة، لكنها **مؤقتة**: إيميوليتور على
 * جهاز الـ CI، أو مشروع معرّفه بيبدأ بـ`ci-`. مفيش أي احتمال إنها تكون عيادة.
 *
 * وكل خطوة هنا بتقول اللي حصلها في اللوج، عشان رن واحد يقول فين وقف.
 */
object LiveProofSetup {

    /** نسخة CI بتتكلم مع سحابة مؤقتة؟ لو لأ، الاختبارات تسيب سلوكها القديم. */
    fun isCi(): Boolean = BuildConfig.CI_BACKEND.isNotBlank()

    private fun say(s: String) = println("LIVE-SETUP|$s")

    /**
     * بيتنادى من `@Before` في اختبارات الإشعار. مابيعملش أي حاجة على demo،
     * فمسار البوابة زي ما هو.
     */
    fun prepare() {
        if (!isCi()) return
        val instr = InstrumentationRegistry.getInstrumentation()
        val ctx: Context = instr.targetContext

        // 1) فايربيز بالخيارات اللي في النسخة دي. في وضع الإيميوليتور، Cloud.init
        //    بتحوّل كل طلب للإيميوليتور بنفسها.
        val ready = Cloud.init(ctx)
        say("cloud-init=$ready backend=${BuildConfig.CI_BACKEND} project=${BuildConfig.FB_PROJECT_ID}")

        // 2) صلاحية الإشعارات: نفس اللي التطبيق بيطلبها من الدكتور. هنا مفيش حد
        //    قدام الجهاز يدوس «اسمح»، فبنمنحها من الأداة. من غيرها الخدمة الدايمة
        //    بتشتغل وإشعارها مابيبانش، والاختبار هيفشل على صلاحية مش على عيب.
        runCatching {
            instr.uiAutomation
                .executeShellCommand("pm grant ${ctx.packageName} android.permission.POST_NOTIFICATIONS")
                .close()
        }
        say("post-notifications granted (attempted)")

        // 3) حساب الـ CI. ده الحساب الوحيد في العالم المؤقت.
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser == null) {
            val latch = CountDownLatch(1)
            var problem: String? = null
            auth.signInWithEmailAndPassword(BuildConfig.CI_EMAIL, BuildConfig.CI_PASSWORD)
                .addOnCompleteListener { t ->
                    if (!t.isSuccessful) problem = t.exception?.message ?: "unknown"
                    latch.countDown()
                }
            val done = latch.await(60, TimeUnit.SECONDS)
            say("sign-in done=$done problem=${problem ?: "none"}")
            check(done && auth.currentUser != null) {
                "مقدرتش أدخل بحساب الـ CI: ${problem ?: "timeout"} — العالم المؤقت مش جاهز، " +
                    "والقياس اللي بعده مالوش معنى."
            }
        }
        say("uid-ready=${auth.currentUser?.uid?.isNotBlank() == true}")

        // 4) التطبيق نفسه لازم يفتح: الليسنر والخدمة الدايمة بيبدأوا مع الهوية
        //    الجاهزة (`App.scheduleBackgroundWork`)، مش مع الاختبار.
        val open = Intent(ctx, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(open)
        Thread.sleep(4000)
        ClinicLiveService.start(ctx)
        Thread.sleep(1500)
        say("app opened, live service start requested")
    }
}

package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.Cloud
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * **المسح على SDK Firestore الحقيقي** (٢/١ ٢٠٢٧).
 *
 * القياس اللي اتاخد قبل التعديل على النسخة اللي التطبيق مثبّت عليها
 * (`firebase-firestore:25.1.1` من BOM 33.7.0):
 *  - `terminate()` بتشيل المثيل من سجل `FirestoreMultiDbComponent`، فالـ`getInstance()`
 *    اللي بعدها **بتبني مثيل جديد شغال**.
 *  - الكتابة على **المرجع القديم** بترمي `IllegalStateException: The client has already
 *    been terminated` — مش بتترمي في الطابور بالسكوت.
 *  - `clearPersistence()` على مثيل لسه محدش لمسه بتنجح، وبعدها الكتابة بتتقبل.
 *
 * التست ده بيثبت نفس الحكاية على الكود بعد التعديل: بعد `Cloud.wipeLocalCacheUnguarded`،
 * `Cloud.db()` بترجع مثيل **مختلف وشغال**، والكتابة عليه بتتقبل مش بترمي.
 *
 * **اللي مش هنا:** «الكتابة توصل السيرفر». ده محتاج جهاز وشبكة ومشروع فايربيج حقيقي،
 * وبيتقاس في لين الجهاز في الـCI — مش في تست JVM.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CloudWipeRearmFirestoreTest {

    @Before
    fun setUp() {
        val ctx: Context = RuntimeEnvironment.getApplication()
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(
                ctx,
                FirebaseOptions.Builder()
                    // مشروع وهمي: المعرّف بيبدأ بـdemo، ومفيش مفاتيح حقيقية في أي مكان.
                    .setApplicationId("1:123456789:android:wipe-rearm")
                    .setApiKey("demo-key")
                    .setProjectId("demo-wipe-rearm")
                    .build()
            )
        }
    }

    @Test
    fun the_wipe_hands_out_a_different_live_instance() = runBlocking {
        val before = Cloud.db()
        // مثيل اشتغل فعلاً: الكتابة اللي بتتقبل من غير ما ترمي.
        before.collection("probe").document("before").set(mapOf("v" to 1))

        val attempts = Cloud.wipeLocalCacheUnguarded()
        assertTrue("المسح احتاج " + attempts + " محاولة", attempts >= 1)

        val after = Cloud.db()
        assertNotSame("المسح رجّع نفس المثيل الميت", before, after)
        assertSame("مثيلين في نفس اللحظة", after, Cloud.db())
    }

    @Test
    fun a_write_on_the_wiped_instance_is_accepted_not_refused() = runBlocking {
        val before = Cloud.db()
        before.collection("probe").document("warm").set(mapOf("v" to 1))
        Cloud.wipeLocalCacheUnguarded()
        val after = Cloud.db()

        // المرجع القديم ميت: الكتابة عليه بترمي فورًا (مش بتترمي في الطابور).
        val onOld = runCatching { before.collection("probe").document("x").set(mapOf("v" to 2)) }
        assertTrue(
            "المرجع القديم مابقاش يرمي — الافتراض اللي الملف ده مبني عليه اتغيّر",
            onOld.exceptionOrNull() is IllegalStateException
        )

        // المثيل اللي `Cloud.db()` بتديه بعد المسح بيقبل الكتابة.
        val task = after.collection("probe").document("y").set(mapOf("v" to 3))
        val done = runCatching { Tasks.await(task, 5, TimeUnit.SECONDS) }
        if (done.isFailure && done.exceptionOrNull() !is java.util.concurrent.TimeoutException) {
            fail("الكتابة بعد المسح اترفضت: " + done.exceptionOrNull())
        }
    }
}

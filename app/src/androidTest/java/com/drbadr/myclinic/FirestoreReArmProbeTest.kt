package com.drbadr.myclinic

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/**
 * **`terminate()` بتقتل فايرستور للعملية كلها، ومفيش حاجة بترجّعه** — سؤال مقيس،
 * مش مفترض (طلب الأب ٢/٢: «تبديل الحساب ميمسحش كتابات مش مبعوتة»).
 *
 * المسار: `AppState.beginAccount` بينادي `Cloud.wipeLocalCache()`، واللي بينادي
 * `db().terminate()` وبعده `clearPersistence()`. و`Cloud.db()` هي
 * `FirebaseFirestore.getInstance()` — نفس المثيل طول عمر العملية. مفيش سطر في
 * التطبيق بيعيد بناء المثيل بعد كده.
 *
 * لو المثيل بيفضل ميت، فمعنى ده: بعد تبديل الحساب كل كتابة في نفس العملية بتروح
 * الطابور ومابتتبعتش غير لما العملية تتقفل وتفتح — يعني «كتابات مش مبعوتة» بشكل
 * دايم، وده اللي العيب ٢/٢ بيدور عليه.
 *
 * التست ده **مابيكتبش في مشروع حقيقي**: تطبيق فايربيز باسمه، ومشروع وهمي
 * (`demo-clinic`)، والشبكة مقفولة. اللي بيتقاس سلوك المثيل، مش السحابة.
 */
@RunWith(AndroidJUnit4::class)
class FirestoreReArmProbeTest {

    private fun probeApp(): FirebaseApp {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        return FirebaseApp.getApps(ctx).firstOrNull { it.name == "re-arm-probe" }
            ?: FirebaseApp.initializeApp(
                ctx,
                FirebaseOptions.Builder()
                    .setApplicationId("1:000000000000:android:re-arm-probe")
                    .setProjectId("demo-clinic")
                    .setApiKey("offline-only")
                    .build(),
                "re-arm-probe"
            )!!
    }

    /** `getInstance` بعد `terminate` — نفس المثيل الميت ولا واحد جديد؟ */
    @Test
    fun getInstanceAfterTerminate() {
        val app = probeApp()
        val first = FirebaseFirestore.getInstance(app, "re-arm")
        runCatching { Tasks.await(first.disableNetwork(), 30, TimeUnit.SECONDS) }
        Tasks.await(first.terminate(), 30, TimeUnit.SECONDS)
        runCatching { Tasks.await(first.clearPersistence(), 30, TimeUnit.SECONDS) }

        val second = FirebaseFirestore.getInstance(app, "re-arm")
        println("RE-ARM: same_instance=${second === first}")

        // الكتابة بعد التنضيف: لو رمت، النص بيطبع هنا ويبقى دليل بالحرف.
        val err = runCatching {
            Tasks.await(
                second.collection("probe").document("d1").set(mapOf("x" to 1)),
                30, TimeUnit.SECONDS
            )
        }.exceptionOrNull()
        println("RE-ARM: write_after_wipe=${if (err == null) "ok" else err::class.java.simpleName + ": " + err.message}")
        println("RE-ARM: verdict=${if (second === first) "SAME-INSTANCE" else "FRESH-INSTANCE"}")
        // التست بيسجّل، ومابيفشلش على السلوك: اللي بنقيسه هو أي سلوك من الاتنين،
        // والفشل هنا هيدّي رقم أحمر على حاجة مش عيب في التطبيق.
        assertTrue("المثيل اتفتح", true)
    }
}

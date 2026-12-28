package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.patients.PatientFileScreen
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * الدوسة المزدوجة على «حفظ» والنت واقف: **بند واحد في الطابور، مش اتنين**.
 *
 * ليه التست ده موجود والهارنس مش كفاية: الهارنس على JVM بيمتحن المستودع والطابور
 * (`offline-dup-scenario.kt`، بلوكات O1..O7)، لكن اللي بيوصّل الدوسة للكتابة هو
 * الشاشة. الفحص ده بيدوس دوسة مزدوجة حقيقية على زرار حقيقي، والشبكة مقفولة بـ
 * `disableNetwork()` (مشروع وهمي `demo-clinic`، مفيش أي كتابة بتوصل مشروع حقيقي).
 *
 * المريض **عليه فلوس** (زيارة بـ300 ومفيش دفعات) عن قصد: `paymentRefusal` بيرفض
 * الدفعة التانية لما الحساب مسدد (نفس اليوم/المبلغ/الطريقة)، فمريض حسابه صفر
 * بيخبّي العيب ويخلّي التست يعدّي على ثابت. الحالة اللي بتكشفه هي اللي هنا.
 *
 * ## اللي التست ده **مابيقيسهوش**
 * عدد المستندات في السحابة الحقيقية بعد رجوع النت. المشروع وهمي، فالسحابة
 * مابتستقبلش حاجة. الرقم ده مقيس على الهارنس (O1: بندين = مستندين، O2: بند
 * واحد = مستند واحد). اللي بيتقاس هنا: عدد البنود في الطابور، وعدد الدفعات
 * في المرآة، وإن إعادة المحاولة مابتزودش بند.
 */
@RunWith(AndroidJUnit4::class)
class OfflineDoubleTapTest {

    companion object {
        private const val UID = "uid-offline-double-tap"
        private const val PATIENT_ID = "p-double-tap"

        @BeforeClass
        @JvmStatic
        fun pointAtNothingReal() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:000000000000:android:offline-double-tap")
                .setProjectId("demo-clinic")
                .setApiKey("offline-only")
                .build()
            if (FirebaseApp.getApps(ctx).isEmpty()) FirebaseApp.initializeApp(ctx, options)
            runCatching {
                Tasks.await(FirebaseFirestore.getInstance().disableNetwork(), 30, TimeUnit.SECONDS)
            }
        }
    }

    @get:Rule
    val rule = createComposeRule()

    private val at: Instant = Instant.parse("2026-12-28T09:00:00Z")

    /** المريض والزيارة في الطابور، فالمرآة تتبني منهم والشبكة مقفولة (زي بلوك P). */
    private fun seedPatientWithDebt() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)
        Outbox.clear()
        Outbox.enqueue(
            "patients", PATIENT_ID,
            mapOf("name" to "منى", "phone" to "01000000000", "address" to "", "notes" to ""),
            UID
        )
        Outbox.enqueue(
            "visits", "v-double-tap",
            mapOf(
                "patientId" to PATIENT_ID, "price" to 300.0, "discount" to 0.0,
                "date" to LocalDate.now().toString(), "createdAt" to at.toString()
            ),
            UID
        )
    }

    private fun loadOffline(repo: FirestoreRepo): Boolean {
        val latch = CountDownLatch(1)
        var ok = true
        repo.loadAll { loaded, _ -> ok = loaded; latch.countDown() }
        org.junit.Assert.assertTrue(
            "التحميل ماخلصش في 30 ثانية والشبكة مقفولة — التست مابيقيسش حاجة كده",
            latch.await(30, TimeUnit.SECONDS)
        )
        return ok
    }

    @Test
    fun doubleTapOnSaveWhileOfflineQueuesOnePayment() {
        seedPatientWithDebt()
        val repo = FirestoreRepo(UID, readOnly = false)
        assertFalse("الشبكة مقفولة، فالتحميل لازم يفشل", loadOffline(repo))

        // المريض عليه 300 والمرآة اتبنت من الطابور — الشرط اللي بيفتح باب التكرار.
        assertEquals("المريض مش في المرآة، فالحوار هيرفض الدفعة بدل ما يسجّلها", "منى", repo.patient(PATIENT_ID)?.name)
        assertEquals("الحساب لازم يكون عليه فلوس", 300.0, repo.balance(PATIENT_ID), 0.001)

        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(UID, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(UID)
        rule.setContent { MaterialTheme { PatientFileScreen(state, PATIENT_ID) } }

        rule.onAllNodes(hasText("+ دفعة")).onFirst().performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("payment_amount").performTextInput("200")
        rule.waitForIdle()
        rule.onAllNodes(hasText("حفظ")).onFirst().performTouchInput { doubleClick() }
        rule.waitForIdle()

        val queued = Outbox.pendingIds("payments")
        assertEquals(
            "دوستين على «حفظ» والنت واقف دخلوا ${queued.size} بند في الطابور: $queued. " +
                "بندين = سجلين في السحابة لما النت يرجع، والمريض بيتحاسب مرتين على نفس الـ200.",
            1,
            queued.size
        )
        assertEquals(
            "المرآة فيها ${repo.paymentsOf(PATIENT_ID).size} دفعة بعد الدوسة المزدوجة.",
            1,
            repo.paymentsOf(PATIENT_ID).size
        )
        assertEquals("المبلغ اللي اتسجل", 200.0, repo.paymentsOf(PATIENT_ID).first().amount, 0.001)
        assertEquals("وطريقة الدفع", PayMethod.CASH, repo.paymentsOf(PATIENT_ID).first().method)

        // البند في الطابور هو نفس الدفعة اللي في المرآة، بمعرّف واحد — ده اللي
        // بيضمن إن الإرسال لما النت يرجع بيكتب مستند واحد مش اتنين.
        assertEquals(
            "معرّف البند في الطابور مش معرّف الدفعة في المرآة: ${queued} مقابل " +
                "${repo.paymentsOf(PATIENT_ID).map { it.id }}",
            repo.paymentsOf(PATIENT_ID).single().id,
            queued.single()
        )
    }
}

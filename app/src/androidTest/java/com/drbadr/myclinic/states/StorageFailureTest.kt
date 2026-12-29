package com.drbadr.myclinic.states

import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.PaymentsScreen
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * **القرص رفض الكتابة** — هل الدكتور بيعرف؟
 *
 * قبل إصلاح ٢٩/١٢ كان `Outbox.persist` بترمي نتيجة `commit()` و`enqueue` ترجّع `Unit`:
 * الكتابة تفشل في صمت، والشاشة تقول «مستني يتبعت»، وبعد قفل التليفون الشغل يضيع.
 * الإصلاح (`Outbox.kt` على `9dd831a`): `persist` ترجّع النتيجة، `enqueue` ترجّع
 * Boolean، و`lastPersistFailed` بتحمل الفشل، و`PaymentWriteLine` في `PaymentsScreen`
 * بيكتب «الكتابة على التليفون فشلت — راجع مساحة الجهاز» بالأحمر.
 *
 * الاختبار ده بيقيس **الإصلاح على جهاز**: يخلي القرص يرفض فعلًا، يشوف الطابور بيرجّع
 * فشل، وبعدها يشوف النص على صف الدفعة. شرطين قبل أي حكم (ولو فشلوا: LANE PROBLEM):
 *   أ. الكتابة المباشرة على ملف الطابور بتفشل بعد المنع.
 *   ب. `Outbox.enqueue` نفسها بترجّع false والبند مش في الملف.
 */
class StorageFailureTest {

    companion object {
        private const val UID = "uid-storage"
        private const val PATIENT_ID = "p-storage"
        private const val PATIENT = "منى"
        private const val PHONE = "01000000000"
        private const val DISK_FAILED_TEXT = "الكتابة على التليفون فشلت"
    }

    @get:Rule
    val rule = createComposeRule()

    private fun texts(): List<String> {
        val out = mutableListOf<String>()
        val nodes = runCatching {
            rule.onAllNodes(SemanticsMatcher("أي عقدة") { true }).fetchSemanticsNodes()
        }.getOrDefault(emptyList())
        for (n in nodes) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { out.add(it.text) }
            n.config.getOrNull(SemanticsProperties.ContentDescription)?.forEach { out.add(it) }
        }
        return out
    }

    /** انتظار على شرط — الكلاس ده مابيرثش `ClinicStressBase` (مالوش Activity)، فبيدّي نفسه واحد. */
    private fun awaitCondition(timeoutMs: Long, pollMs: Long = 150L, condition: () -> Boolean): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return true
            Thread.sleep(pollMs)
        }
        return condition()
    }

    private fun shot(name: String): String? = runCatching {
        val bmp: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return null
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "stress").apply { mkdirs() }
        val f = File(dir, "$name.png")
        FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        f.absolutePath
    }.getOrNull()

    @Test
    fun aFailedDiskWriteReachesThePaymentRow() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            FirebaseApp.initializeApp(
                ctx,
                FirebaseOptions.Builder()
                    .setApplicationId("1:000000000000:android:storage")
                    .setProjectId("demo-clinic")
                    .setApiKey("offline-only")
                    .build()
            )
        }
        Outbox.init(ctx)
        Outbox.clear()

        // ---- القرص شغال: مريض وزيارة ودفعة على الطابور، والمرآة بتتبني منهم ----
        // «payments» مش «patients»: الدفعات بتتكتب بـ`commit()` (متزامن)، فالسؤال
        // «هي على القرص؟» ليه جواب في اللحظة نفسها. `apply()` غير متزامن، والقراية
        // المباشرة بعده كانت هتقول «مش على القرص» وهي لسه بتروح — وده كان هيدّي
        // LANE PROBLEM كاذب.
        Outbox.enqueue(
            "patients", PATIENT_ID,
            mapOf("name" to PATIENT, "phone" to PHONE, "address" to "", "notes" to ""), UID
        )
        assertTrue(
            "LANE PROBLEM: الطابور ماكتبش دفعة على القرص وهو شغال — مفيش فشل يتقاس بعدها",
            Outbox.enqueue("payments", "pay-warm", mapOf("amount" to 1.0), UID) &&
                awaitCondition(5_000) { QueueFile.text().contains("pay-warm") }
        )
        Outbox.enqueue(
            "visits", "v-storage",
            mapOf(
                "patientId" to PATIENT_ID, "price" to 300.0, "discount" to 0.0,
                "date" to LocalDate.now().toString(), "createdAt" to Instant.parse("2026-12-28T09:00:00Z").toString()
            ),
            UID
        )
        Outbox.enqueue(
            "payments", "pay-storage",
            mapOf("patientId" to PATIENT_ID, "amount" to 200.0, "method" to "كاش", "createdAt" to Instant.parse("2026-12-28T09:05:00Z").toString()),
            UID
        )

        val repo = FirestoreRepo(UID, readOnly = false)
        val latch = CountDownLatch(1)
        repo.loadAll { _, _ -> latch.countDown() }
        latch.await(45, TimeUnit.SECONDS)

        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(UID, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(UID)
        rule.setContent { MaterialTheme { PaymentsScreen(state) } }
        rule.waitForIdle()
        assertTrue(
            "صف الدفعة مش على الشاشة قبل ما نمنع القرص — الاختبار ماقاسش حاجة. " +
                "اللي على الشاشة: " + texts().take(25),
            texts().any { it.contains(PATIENT) }
        )
        shot("storage-before")

        val dir = File(ctx.applicationInfo.dataDir, "shared_prefs")
        val file = QueueFile.file()
        val wasWritable = dir.canWrite()
        val fileWasWritable = file.canWrite()
        try {
            dir.setWritable(false, false)
            file.setWritable(false, false)

            // (أ) الكتابة المباشرة بترفض.
            val direct = runCatching {
                FileOutputStream(file, true).use { it.write("x".toByteArray()) }
                true
            }.getOrDefault(false)
            if (direct) {
                throw AssertionError(
                    "LANE PROBLEM: الكتابة المباشرة على ملف الطابور نجحت بعد المنع " +
                        "(canWrite=" + file.canWrite() + ") — مفيش فشل كتابة يتقاس."
                )
            }

            // (ب) الطابور نفسه بيرجّع فشل.
            val ok = Outbox.enqueue("payments", "pay-blocked", mapOf("amount" to 200.0), UID)
            if (ok || QueueFile.text().contains("pay-blocked")) {
                throw AssertionError(
                    "LANE PROBLEM: الطابور كتب بند بعد المنع (enqueue رجعت $ok) — " +
                        "الفشل اللي الاختبار محتاجه ماحصلش. الملف: «" + QueueFile.text().take(200) + "»"
                )
            }
            assertTrue("lastPersistFailed لسه false بعد فشل كتابة", Outbox.lastPersistFailed)

            // ---- الشاشة ----
            state.bumpRevision()
            rule.waitForIdle()
            val shown = awaitCondition(15_000) { texts().any { it.contains(DISK_FAILED_TEXT) } }
            shot("storage-after")
            assertTrue(
                "الطابور عارف إن الكتابة فشلت (`lastPersistFailed=true`, `enqueue=false`) " +
                    "وصف الدفعة **مش** بيقولها للدكتور. اللي على الشاشة: " + texts().take(30),
                shown
            )
        } finally {
            file.setWritable(fileWasWritable, false)
            dir.setWritable(wasWritable, false)
        }
    }
}

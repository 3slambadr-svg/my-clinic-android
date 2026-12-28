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
import com.drbadr.myclinic.ui.patients.PatientFileScreen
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
 * التخزين بيفشل (مساحة خلصت، أو مجلد التطبيق مابقاش بيتكتب فيه).
 *
 * القاعدة: **الدفعة إما تبقى على القرص، أو الدكتور يتقاله إنها ماحصلتش.** «اتحفظت» وهي
 * مش على القرص هي أسوأ حالة في التطبيق كله: المريض مشي، والشغل مش موجود.
 *
 * إزاي بنخلي الكتابة تفشل من غير `root`: بنمنع الكتابة على مجلد `shared_prefs` بتاع
 * التطبيق (نفس الـuid، فمسموح). وفيه شرطين قبل الحكم، والاتنين لو فشلوا الاختبار
 * بيقول LANE PROBLEM بدل ما يحكم على التطبيق:
 *   أ. الطابور بيكتب على القرص فعلًا في الإعداد ده (بند تجريبي بيتكتب ويتقرا من الملف).
 *   ب. الكتابة بترفض فعلًا بعد منعها (ملف تجريبي بيفشل).
 *
 * **بيشتغل على `FirestoreRepo`**: البناء التجريبي بيفتح بـ`DemoRepo` اللي مالوش طابور،
 * فقياس «الملف اتكتب ولا لأ» عليه بيقيس حاجة تانية.
 */
class StorageFailureTest {

    companion object {
        private const val UID = "uid-storage"
        private const val PATIENT_ID = "p-storage"
        private const val PATIENT = "منى"
        private const val PHONE = "01000000000"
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

    private fun shot(name: String): String? = runCatching {
        val bmp: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return null
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "stress").apply { mkdirs() }
        val f = File(dir, "$name.png")
        FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        f.absolutePath
    }.getOrNull()

    @Test
    fun aPaymentThatCannotReachTheDiskIsNeverSilent() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        // تطبيق فايربيز واحد بس في العملية: AirplaneTest بيعمل الـDEFAULT، والتاني بيرمي
        // «FirebaseApp name [DEFAULT] already exists!» — وده كان فشل هارنس مش فشل تطبيق.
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
        Outbox.enqueue(
            "patients", PATIENT_ID,
            mapOf("name" to PATIENT, "phone" to PHONE, "address" to "", "notes" to ""),
            UID
        )
        Outbox.enqueue(
            "visits", "v-storage",
            mapOf(
                "patientId" to PATIENT_ID, "price" to 300.0, "discount" to 0.0,
                "date" to LocalDate.now().toString(), "createdAt" to Instant.parse("2026-12-28T09:00:00Z").toString()
            ),
            UID
        )

        val repo = FirestoreRepo(UID, readOnly = false)
        val latch = CountDownLatch(1)
        repo.loadAll { _, _ -> latch.countDown() }
        latch.await(45, TimeUnit.SECONDS)

        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(UID, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(UID)
        rule.setContent { MaterialTheme { PatientFileScreen(state, PATIENT_ID) } }
        rule.waitForIdle()

        // (أ) الطابور بيكتب على القرص فعلًا في الإعداد ده.
        Outbox.enqueue("payments", "pay-probe", mapOf("amount" to 1.0), UID)
        if (!QueueFile.has("payments")) {
            throw AssertionError(
                "LANE PROBLEM: الطابور ماكتبش بند على القرص أصلًا (ملف الطابور: «" +
                    QueueFile.text().take(200) + "»)، فمفيش فشل كتابة يتقاس هنا."
            )
        }
        Outbox.clear()

        val prefsDir = File(ctx.applicationInfo.dataDir, "shared_prefs")
        val wasWritable = prefsDir.canWrite()
        try {
            prefsDir.setWritable(false, false)
            // (ب) الكتابة بترفض فعلًا.
            val probe = File(prefsDir, "stress-probe.txt")
            val probeWrote = runCatching { probe.writeText("x"); true }.getOrDefault(false)
            runCatching { probe.delete() }
            if (probeWrote) {
                throw AssertionError(
                    "LANE PROBLEM: مجلد shared_prefs لسه بيقبل الكتابة بعد منعها، فالفشل اللي " +
                        "الاختبار محتاجه ماحصلش — مفيش حكم على التطبيق من التشغيل ده."
                )
            }

            val filled = PaymentPath.openAndFill(rule, "200")
            if (!filled) {
                throw AssertionError(
                    "زرار «+ دفعة» مافتحش حوار الدفعة. اللي على الشاشة: " + texts().take(30)
                )
            }
            PaymentPath.save(rule)
            Thread.sleep(2_000)

            val onDisk = QueueFile.has("payments")
            val told = texts().any {
                it.contains("فشل") || it.contains("مش قادر") || it.contains("مرفوض") ||
                    it.contains("ماحصلش") || it.contains("مساحة")
            }
            shot("storage-write-failed")
            assertTrue(
                "الكتابة على القرص فشلت، والدفعة مش في ملف الطابور («" + QueueFile.text().take(200) +
                    "»)، ومفيش أي كلمة للدكتور على الشاشة — «اتحفظت» وهي ضايعة. " +
                    "اللي على الشاشة: " + texts().take(30),
                onDisk || told
            )
        } finally {
            prefsDir.setWritable(wasWritable, false)
        }
    }
}

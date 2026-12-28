package com.drbadr.myclinic.states

import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.Outbox
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * الكتابة على القرص بتفشل — والدفعة اللي التطبيق بيعدّها «مستنية تتبعت» بتضيع في صمت.
 *
 * ## ليه الاختبار ده على الطابور مش على الشاشة
 * الدفعة بتتكتب على السحابة الأول، والبند بيدخل الطابور **بس لما الكتابة تفشل**
 * (`FirestoreRepo.write`: `addOnFailureListener` ← `Outbox.enqueue`). يعني الطابور هو
 * الملجأ الأخير لما السحابة ترفض أو النت يقطع في نص الكتابة. وإمتى يفشل الطابور نفسه؟
 * لما القرص مايقبلش كتابة (مساحة خلصت) — وده اللي بنعمله هنا.
 *
 * الاختبار بيسأل سؤال واحد: **لما الطابور مايقدرش يكتب، حد بيعرف؟** الجواب من الكود:
 * `Outbox.persist` بترمي نتيجة `commit()` (`Outbox.kt:169-173`)، و`enqueue` بترجع
 * `Unit` (`Outbox.kt:182`). يعني اللي بينادي مايقدرش يعرف، والمرآة والشاشة بتفضل
 * بتقول «مستني يتبعت». الاختبار بيوري الأثر على القرص: `pendingIds` بتقول «فيه»
 * (الذاكرة) والملف فاضي — وبعد ما التليفون يقفل، اللي في الذاكرة بيروح.
 *
 * ## شرطين قبل الحكم (لو فشلوا: LANE PROBLEM، مش عيب تطبيق)
 * أ. الطابور بيكتب على القرص فعلًا في الإعداد ده.
 * ب. الكتابة بترفض فعلًا بعد منعها.
 */
class StorageFailureTest {

    companion object {
        private const val UID = "uid-storage"
    }

    private fun queueDir(): File = File(
        InstrumentationRegistry.getInstrumentation().targetContext.applicationInfo.dataDir,
        "shared_prefs"
    )

    private fun probeStillWritable(dir: File): Boolean {
        val probe = File(dir, "stress-probe.txt")
        val wrote = runCatching { probe.writeText("x"); true }.getOrDefault(false)
        runCatching { probe.delete() }
        return wrote
    }

    @Test
    fun aPaymentThatCannotReachTheDiskIsNeverSilent() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)
        Outbox.clear()

        // (أ) الطابور بيكتب على القرص فعلًا.
        Outbox.enqueue("payments", "pay-good", mapOf("amount" to 1.0), UID)
        if (!QueueFile.has("payments")) {
            throw AssertionError(
                "LANE PROBLEM: الطابور ماكتبش بند على القرص أصلًا (الملف: «" +
                    QueueFile.text().take(200) + "»)، فمفيش فشل كتابة يتقاس هنا."
            )
        }
        Outbox.clear()

        val dir = queueDir()
        val wasWritable = dir.canWrite()
        try {
            dir.setWritable(false, false)
            // (ب) الكتابة بترفض فعلًا.
            if (probeStillWritable(dir)) {
                throw AssertionError(
                    "LANE PROBLEM: مجلد shared_prefs لسه بيقبل الكتابة بعد منعها، فالفشل اللي " +
                        "الاختبار محتاجه ماحصلش — مفيش حكم على التطبيق من التشغيل ده."
                )
            }

            Outbox.enqueue("payments", "pay-lost", mapOf("amount" to 200.0), UID)

            val onDisk = QueueFile.has("payments")
            val inMemory = Outbox.pendingIds("payments").contains("pay-lost")
            assertTrue(
                "القرص رفض الكتابة، والدفعة **مش** على القرص، والتطبيق مش عارف: " +
                    "`Outbox.pendingIds` بتقول إنها في الطابور ($inMemory) والملف فاضي، " +
                    "و`persist` بترمي نتيجة `commit()` و`enqueue` بترجع `Unit` — يعني اللي " +
                    "بينادي مايقدرش يقول للدكتور إنها ماحفظتش. الشاشة بتفضل «مستني يتبعت»، " +
                    "وبعد قفل التليفون اللي في الذاكرة بيروح. الملف: «" +
                    QueueFile.text().take(200) + "»",
                onDisk
            )
        } finally {
            dir.setWritable(wasWritable, false)
        }
    }
}

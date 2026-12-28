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
        val file = QueueFile.file()
        val wasWritable = dir.canWrite()
        val fileWasWritable = file.canWrite()
        try {
            // منع المجلد لوحده **مش كفاية**: الملف اللي موجود أصلًا بيفضل قابل للكتابة،
            // فالكتابة بتنجح والاختبار يعدّي وهو ماقاسش فشل. لازم الملف نفسه كمان.
            dir.setWritable(false, false)
            file.setWritable(false, false)
            // (ب) الكتابة بترفض فعلًا. أول حاجة: كتابة مباشرة على نفس الملف — لو دي
            // نجحت، فالمنع نفسه مأخدش، ومفيش معنى لأي حكم بعد كده.
            val direct = runCatching {
                java.io.FileOutputStream(file, true).use { it.write("x".toByteArray()) }
                true
            }.getOrDefault(false)
            if (direct) {
                throw AssertionError(
                    "LANE PROBLEM: الكتابة المباشرة على ملف الطابور نجحت بعد منع المجلد والملف " +
                        "(canWrite=" + file.canWrite() + ") — المنع مأخدش على الجهاز ده، " +
                        "فمفيش فشل كتابة يتقاس."
                )
            }
            // وتاني: على مستوى الطابور نفسه، بمعرّف البند مش بوجود المجموعة.
            Outbox.enqueue("payments", "pay-probe", mapOf("amount" to 1.0), UID)
            if (QueueFile.text().contains("pay-probe")) {
                throw AssertionError(
                    "LANE PROBLEM: الطابور كتب بند «pay-probe» على القرص بعد المنع، " +
                        "فالفشل اللي الاختبار محتاجه ماحصلش. الملف: «" +
                        QueueFile.text().take(300) + "»"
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
            file.setWritable(fileWasWritable, false)
            dir.setWritable(wasWritable, false)
        }
    }
}

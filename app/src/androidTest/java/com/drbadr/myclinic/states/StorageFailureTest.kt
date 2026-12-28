package com.drbadr.myclinic.states

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.Outbox
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * التخزين بيفشل (مساحة خلصت، أو مجلد التطبيق مابقاش بيتكتب فيه).
 *
 * القاعدة اللي بيقيسها: **الدفعة إما تبقى على القرص، أو الدكتور يتقاله إنها ماحصلتش.**
 * الحالتين بس. «اتحفظت» وهي مش على القرص هي أسوأ حالة في التطبيق كله: المريض مشي،
 * والشغل مش موجود.
 *
 * إزاي بنخلي الكتابة تفشل من غير `root`: بنمنع الكتابة على مجلد `shared_prefs` بتاع
 * التطبيق (نفس الـuid، فمسموح)، وبنتأكد الأول إن الكتابة فعلًا بترفض — وإلا الاختبار
 * بيقول LANE PROBLEM بدل ما يحكم على التطبيق.
 */
class StorageFailureTest : StatesBase() {

    @Test
    fun aPaymentThatCannotReachTheDiskIsNeverSilent() {
        openPayments()
        openPaymentDialog()
        fillPayment("200")

        Outbox.init(InstrumentationRegistry.getInstrumentation().targetContext)
        Outbox.clear()

        val prefsDir = File(
            InstrumentationRegistry.getInstrumentation().targetContext.applicationInfo.dataDir,
            "shared_prefs"
        )
        assertTrue("مجلد التفضيلات مش موجود أصلًا — الاختبار ماقدرش يخلق الفشل", prefsDir.exists())
        val wasWritable = prefsDir.canWrite()
        try {
            prefsDir.setWritable(false, false)
            val probe = File(prefsDir, "stress-probe.txt")
            val probeWrote = runCatching { probe.writeText("x"); true }.getOrDefault(false)
            runCatching { probe.delete() }
            if (probeWrote) {
                throw AssertionError(
                    "LANE PROBLEM: مجلد shared_prefs لسه بيقبل الكتابة بعد منعها، فالفشل اللي " +
                        "الاختبار محتاجه ماحصلش — مفيش حكم على التطبيق من التشغيل ده."
                )
            }

            rule.onAllNodes(hasText("احفظ") or hasText("تسجيل الدفعة"))
                .onFirst().performClick()
            rule.waitForIdle()

            val queued = Outbox.pendingIds("payments")
            val told = texts().any {
                it.contains("فشل") || it.contains("مش قادر") || it.contains("مرفوض") ||
                    it.contains("ماحصلش") || it.contains("تاني")
            }
            shot("storage-write-failed")
            assertTrue(
                "الكتابة على القرص فشلت، والدفعة مش في الطابور ($queued)، ومفيش أي كلمة للدكتور " +
                    "على الشاشة — «اتحفظت» وهي ضايعة. اللي على الشاشة: " + texts().take(30),
                queued.isNotEmpty() || told
            )
        } finally {
            prefsDir.setWritable(wasWritable, false)
        }
    }
}

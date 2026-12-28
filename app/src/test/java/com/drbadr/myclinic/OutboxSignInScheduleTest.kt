package com.drbadr.myclinic

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * الدخول بيجدول الطابور اللي فضل من جلسة فاتت.
 *
 * الطابور بيحترم الخروج ([OutboxSignOutTest]) وبيفضل على القرص — بس مكنش فيه حاجة
 * بتجدوله لما نفس الحساب يدخل تاني: `Outbox.schedule()` بتتنادى من الكتابات بس
 * (FirestoreRepo) ومن زرار «زامن دلوقتي». يعني مساعد خرج ورديته وفي الطابور دفعتين
 * يرجع الصبح، يدخل، ويقعد يتفرّج على العيادة — والشغل واقف لحد أول كتابة جديدة.
 *
 * ## ليه فحص على المصدر مش تشغيل
 * `Outbox.schedule()` بتنادي `WorkManager.getInstance()`، والـWorkManager مش متهيّأ
 * في تستات الـJVM هنا (نفس السبب اللي مكتوب في `ReminderWorker.kt`: `signOut` اتغيّر
 * عشان الاختبار كان بيقع عليه). تشغيل السطر ده محتاج `work-testing` أو جهاز؛ اللي
 * هنا بيثبت **السلكة**: الدخول بيوصل لـ`Outbox.schedule()`، والحارس بيخلّيه لما يبقى
 * فيه شغل فعلاً. السلوك نفسه (إن النداء بيحجز لفة إرسال) متقاس في الهارنس.
 */
class OutboxSignInScheduleTest {

    private fun file(rel: String): File {
        val candidates = listOf(File("app/src/main/java/$rel"), File("src/main/java/$rel"))
        return candidates.firstOrNull { it.isFile }
            ?: run { fail("مش لاقي $rel من ${File(".").absolutePath}"); error("unreachable") }
    }

    /** جسم دالة واحدة: من سطر التوقيع لحد أول قوس قفل على عمود المسافة بتاعها. */
    private fun body(src: String, signature: String): String =
        src.substringAfter(signature).substringBefore("\n    }")

    @Test
    fun signingInSchedulesTheQueueThatWasLeftBehind() {
        val app = file("com/drbadr/myclinic/ui/App.kt").readText()
        val work = body(app, "private fun scheduleBackgroundWork(uid: String)")
        assertTrue(
            "الدخول مابيجدولش الطابور: شغل جلسة فاتت بيقعد لحد أول كتابة جديدة",
            work.contains("Outbox.schedule()")
        )
        assertTrue(
            "الجدولة بتتنادى على طول لكل دخول حتى لو مفيش حاجة مستنية — لفة فاضية كل مرة",
            work.contains("Outbox.pendingCount(uid) > 0")
        )
    }

    @Test
    fun bothWaysInReachTheScheduler() {
        val app = file("com/drbadr/myclinic/ui/App.kt").readText()
        assertTrue(
            "الدخول الجديد مابيعدّيش على scheduleBackgroundWork",
            body(app, "fun onSignedIn(id: IdentityState)").contains("scheduleBackgroundWork(")
        )
        assertTrue(
            "الجلسة المحفوظة (فتح التطبيق بعد قفل) مابتعّدش على scheduleBackgroundWork",
            body(app, "suspend fun restoreSession()").contains("scheduleBackgroundWork(")
        )
    }
}

package com.drbadr.myclinic.core

import java.time.Instant

/**
 * حضور حساب واحد — **نفس مستند الصفحة بالحرف**، مش حقل جديد:
 * `clinics/main2/presence/{uid}` = `{ uid, name, email, online, at }`.
 *
 * الصفحة بتكتبه من `firebase-sync.js` (`presenceBeat`): نبضة كل دقيقة والتطبيق مفتوح
 * وقبل ما تختفي الصفحة، وبتقراه في شاشة المستخدمين من ١٨/١٢. التطبيق هنا **بيقرا بس**:
 * مستندات الحضور اللي الصفحة كتبتها موجودة في السحابة أصلاً، ومفيش أي كتابة جديدة
 * ولا حقل مخترع — لحد ما تكلفة النبضة (كتابة في الدقيقة لكل جهاز مفتوح) تتقرر.
 *
 * [atMillis] = 0 يعني «مفيش معلومة»، ومابتتخمنش: النص بيقول «لسه مفتحش التطبيق».
 */
data class Presence(
    val uid: String,
    val online: Boolean,
    val atMillis: Long,
    /**
     * الشاشة اللي هو عليها دلوقتي — حقل زيادة على اللي الصفحة بتكتبه، وبتكتبه نبضة
     * التطبيق ([PresenceHeartbeat]). الصفحة مابتقراهوش ومابتلمسوش، فمفيش تعارض:
     * الصفحة بتكتب الحضور بـmerge، والحقل ده بيفضل زي ما هو.
     */
    val screen: String = ""
)

object PresenceText {

    /**
     * الحد اللي بعده الحساب مش «فاتح دلوقتي»: ٢.٥ دقيقة (150000ms).
     *
     * نفس رقم الصفحة: `wirePresence` بتحسب النقطة الخضرا بـ`(Date.now() - info.at) <= 150000`.
     * الصفحة كانت بتكتب النص «فاتح دلوقتي» لحد دقيقتين والنقطة خضرا لحد ٢.٥ — فرق
     * نص دقيقة بين نقطة خضرا ونص بيقول «مش فاتح». هنا الحد واحد للاتنين.
     */
    const val LIVE_WINDOW_MS: Long = 150_000L

    /** الحساب فاتح دلوقتي: النبضة الأخيرة لسه جوه الحد وقايل `online`. */
    fun isLive(p: Presence?, now: Long): Boolean =
        p != null && p.atMillis > 0 && p.online && now - p.atMillis <= LIVE_WINDOW_MS

    /**
     * النص اللي بيتكتب تحت الاسم. نفس تلات حالات الصفحة (`presenceText`):
     * مفيش معلومة / فاتح دلوقتي / آخر ظهور بتاريخ ووقت.
     */
    fun label(p: Presence?, now: Long): String = when {
        p == null || p.atMillis <= 0 -> "مش فاتح — لسه مفتحش التطبيق"
        // «فاتح دلوقتي · الحجوزات»: الدكتور طلب يعرف الشاشة كمان (٢٨/١٢).
        isLive(p, now) -> if (p.screen.isBlank()) "فاتح دلوقتي" else "فاتح دلوقتي · " + p.screen
        // **«أو مش متصل» مش زيادة في الكلام.** نبضة قديمة معناها حاجتين: التطبيق مقفول،
        // أو فاتح والنت مقطوع فالكتابة فشلت (PresenceHeartbeat.kt:84-88 بتسكت عن الفشل).
        // النص القديم كان بيقول «مش فاتح» — وده ادّعاء عن المساعد مش معلوم.
        else -> "مش فاتح أو مش متصل · آخر ظهور " + Fmt.dateTime(Instant.ofEpochMilli(p.atMillis))
    }
}

/**
 * قواعد النبضة اللي التطبيق بيكتبها، من غير أي شبكة: القرار هنا والكتابة في
 * [PresenceHeartbeat]. الحد هو حد الظهور نفسه، فمفيش رقمين يختلفوا.
 */
object PresenceBeat {

    /** الإيقاع = حد الظهور (٢.٥ دقيقة). نبضة أقدم من كده معناها «مش فاتح». */
    const val EVERY_MS: Long = PresenceText.LIVE_WINDOW_MS

    /** الفحص كل ٣٠ ثانية، والكتابة لما يبقى عدّى الإيقاع بس. */
    const val TICK_MS: Long = 30_000L

    /**
     * هل نكتب نبضة دلوقتي؟ تلات حالات بس: أول نبضة بعد ما التطبيق يفتح
     * (`lastWriteAt <= 0`)، تغيّر الحالة (فاتح ← مش فاتح أو العكس)، وعدّى الإيقاع.
     * غير كده **مفيش كتابة**: النبضة اللي لسه حديثة مش محتاجة تتكتب تاني.
     */
    fun shouldBeat(lastWriteAt: Long, now: Long, wasOnline: Boolean?, online: Boolean): Boolean =
        wasOnline != online || lastWriteAt <= 0L || now - lastWriteAt >= EVERY_MS

    /**
     * عدد الكتابات المتوقعة في يوم واحد لحساب واحد شغال `hours` ساعة في المقدمة.
     * الرقم ده هو اللي بيتقال للدكتور قبل ما نوافق على الكتابة.
     */
    fun writesPerDay(hours: Int): Int = (hours * 60L * 60_000L / EVERY_MS).toInt()
}

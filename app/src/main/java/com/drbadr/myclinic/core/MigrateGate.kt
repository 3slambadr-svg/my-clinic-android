package com.drbadr.myclinic.core

import kotlinx.coroutines.withTimeoutOrNull

/**
 * بوابة «انقل للتطبيق الجديد» — الفحوصات اللي بتتأكد إن مفيش حاجة هتضيع قبل ما
 * الدكتور يمسح التطبيق القديم.
 *
 * **ليه البوابة دي موجودة أصلاً:** التطبيق القديم شايل على التليفون حاجتين مش موجودين
 * في السحابة — الطابور (`Outbox`، دفعات اتاخدت من مرضى ولسه ماطلعتش) وسجل تعارضات
 * الدفع. مسح التطبيق بيمسحهم معاه، ومحدش بيعرف إنهم كانوا موجودين. الشاشة دي مش
 * رفاهية: هي آخر لحظة نقدر نقول فيها «اتأكدت» قبل المسح.
 *
 * **قاعدة الشاشة:** كل فحص بيطلع أخضر أو أحمر بسببه. **أول أحمر بيوقف اللي بعده**
 * (والباقي بيتكتب «متوقف») — لأن الفحص اللي بعده بيبني على اللي قبله: لو الحساب غلط،
 * «الطابور فاضي» على الحساب الغلط مش معلومة.
 *
 * **ومفيش مسح ولا خروج في أي مسار هنا.** أسوأ حاجة بتحصل إن الشاشة تقول «مش آمن»
 * وتسيب كل حاجة زي ما هي. ده مقصود: الرفض بيمسح المحتوى في مسارات تانية، والشاشة دي
 * آخر مسار، فممنوع تمسح.
 */

/** الفحوصات الستة بترتيب التنفيذ. الترتيب نفسه جزء من العقد. */
enum class MigrateCheck(val title: String) {
    /** ١) الحساب اللي فاتح هو نفسه آخر حساب على الجهاز، وعضويته نشطة **من السيرفر**. */
    ACCOUNT("الحساب الصح"),

    /** ٢) السيرفر بيرد: قراية من `Source.SERVER` بتنجح. */
    SERVER("السيرفر متاح"),

    /** ٣) مفيش كتابة Firestore لسه في الهوا (`waitForPendingWrites`). */
    IN_FLIGHT("مفيش حاجة في الهوا"),

    /** ٤) الطابور بيفك تشفيره، ومفيش نسخة جانبية غير مقروءة. */
    QUEUE_READABLE("الطابور مقروء"),

    /** ٥) `pendingCount` = صفر **لكل المستخدمين** على التليفون، مش المسجّل بس. */
    QUEUE_EMPTY("الطابور فاضي"),

    /** ٦) مفيش دفعة متعارضة، ومفيش سجل السحابة رفضته ولسه على الجهاز. */
    PAYMENTS("الدفعات")
}

enum class MigrateStatus { WAITING, RUNNING, GREEN, RED, SKIPPED }

/** صف واحد في الشاشة: الفحص، حالته، والسبب بالعربي (بيتعرض تحت اسم الفحص). */
data class MigrateRow(
    val check: MigrateCheck,
    val status: MigrateStatus,
    val detail: String = ""
)

/** نتيجة الفحص كله. [green] مش «مفيش أحمر»: لازم كل صف يبقى أخضر فعلاً. */
data class MigrateReport(
    val rows: List<MigrateRow>,
    val timedOut: Boolean = false
) {
    val green: Boolean get() = rows.isNotEmpty() && rows.all { it.status == MigrateStatus.GREEN }

    /** خلص (مفيش صف لسه بيستنى أو بيشتغل) — سواء أخضر أو أحمر. */
    val settled: Boolean get() = rows.none {
        it.status == MigrateStatus.WAITING || it.status == MigrateStatus.RUNNING
    }

    val firstRed: MigrateRow? get() = rows.firstOrNull { it.status == MigrateStatus.RED }
}

/** نتيجة فحص واحد. [ok] أخضر، وغير كده أحمر، و[detail] السبب اللي بيتعرض. */
data class MigrateProbe(val ok: Boolean, val detail: String)

/**
 * مصدر نتايج الفحص — واجهة عشان الشاشة تتقاس على JVM من غير Firebase ولا جهاز
 * (`MigrateGateTest`). التنفيذ الحقيقي [CloudMigrateProbes].
 */
interface MigrateProbes {
    suspend fun account(): MigrateProbe
    suspend fun server(): MigrateProbe

    /** استنى الكتابات اللي في الهوا لحد [budgetMs]، وبعدها قول أخضر أو أحمر. */
    suspend fun drainWrites(budgetMs: Long): MigrateProbe
    fun queueReadable(): MigrateProbe
    fun queueEmpty(): MigrateProbe
    fun payments(): MigrateProbe
}

object MigrateGate {

    /**
     * مهلة الفحص كله، **بتبدأ من القراية الناجحة من السيرفر** مش من فتح الشاشة.
     *
     * ليه من السيرفر: قبل كده مفيش معلومة حقيقية عن الشبكة، ولو النت مقطوع كان
     * العدّاد بيخلص واحنا لسه بنحاول نوصل. القراية الناجحة هي أول لحظة بنعرف فيها
     * إن اللي إحنا شايفينه مش صورة قديمة — منها بقى للفحوصات اللي بعدها ٦٠ ثانية،
     * وبعدها أحمر.
     */
    const val TIMEOUT_MS = 60_000L

    /** نص الأحمر لما المهلة تخلص. واحد في مكان واحد عشان الشاشة والتست يقروا نفسه. */
    const val TIMEOUT_TEXT = "عدّت ٦٠ ثانية من غير ما الفحص يخلص — جرّب تاني"

    /** نص الصفوف اللي ماتفحصتش لأن اللي قبلها طلع أحمر. */
    const val SKIPPED_TEXT = "متوقف — اللي فوق أحمر"

    fun rows(): List<MigrateRow> = MigrateCheck.values().map { MigrateRow(it, MigrateStatus.WAITING) }

    /**
     * كم فاضل من المهلة. `serverReadAt` = صفر معناها «لسه مفيش قراية ناجحة»،
     * وساعتها الفاضل صفر (أي فحص بيحتاج قراية قبلها مش هيتنفّذ).
     */
    fun remainingMs(serverReadAt: Long, now: Long): Long =
        if (serverReadAt <= 0L) 0L else (serverReadAt + TIMEOUT_MS - now).coerceAtLeast(0L)

    /**
     * بينفّذ الفحوصات بالترتيب، وبيبلّغ [onStep] بعد كل تغيير عشان الشاشة ترسم
     * الصفوف وهي بتتحرك (الفحص ممكن ياخد ٦٠ ثانية، والشاشة السايبة بتبان واقفة).
     */
    suspend fun run(
        probes: MigrateProbes,
        clock: () -> Long = { System.currentTimeMillis() },
        onStep: (MigrateReport) -> Unit = {}
    ): MigrateReport {
        val rows = rows().toMutableList()
        var serverReadAt = 0L
        var timedOut = false
        var stopped = false
        fun emit() = onStep(MigrateReport(rows.toList(), timedOut))
        emit()

        for ((i, check) in MigrateCheck.values().withIndex()) {
            if (stopped) {
                rows[i] = rows[i].copy(status = MigrateStatus.SKIPPED, detail = SKIPPED_TEXT)
                emit()
                continue
            }
            rows[i] = rows[i].copy(status = MigrateStatus.RUNNING, detail = "")
            emit()

            val got: MigrateProbe? = when (check) {
                MigrateCheck.ACCOUNT -> probes.account()
                MigrateCheck.SERVER -> probes.server().also { if (it.ok) serverReadAt = clock() }
                else -> {
                    val left = remainingMs(serverReadAt, clock())
                    if (left <= 0L) null
                    else withTimeoutOrNull(left) {
                        when (check) {
                            MigrateCheck.IN_FLIGHT -> probes.drainWrites(left)
                            MigrateCheck.QUEUE_READABLE -> probes.queueReadable()
                            MigrateCheck.QUEUE_EMPTY -> probes.queueEmpty()
                            else -> probes.payments()
                        }
                    }
                }
            }

            // `null` = المهلة خلصت والفحص مااخلصش. ده مش نفس «أحمر بسبب»: الشاشة
            // بتقول للدكتور إن ده وقته خلص، وإن حاجة من اللي فاتت لسه مش متأكدين منها.
            if (got == null) {
                timedOut = true
                rows[i] = rows[i].copy(status = MigrateStatus.RED, detail = TIMEOUT_TEXT)
                emit()
                stopped = true
                continue
            }
            rows[i] = rows[i].copy(
                status = if (got.ok) MigrateStatus.GREEN else MigrateStatus.RED,
                detail = got.detail
            )
            emit()
            if (!got.ok) stopped = true
        }
        return MigrateReport(rows.toList(), timedOut)
    }
}

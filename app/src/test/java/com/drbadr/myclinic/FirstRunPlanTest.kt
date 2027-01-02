package com.drbadr.myclinic

import com.drbadr.myclinic.core.FirstRunEvidence
import com.drbadr.myclinic.core.FirstRunPlan
import com.drbadr.myclinic.core.FirstRunStep
import com.drbadr.myclinic.core.Probe
import com.drbadr.myclinic.core.StepStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * **قرار شاشة «أول مرة» من غير جهاز** — القاعدة اللي الدكتور طلبها بالحرف
 * (٢ يناير ٢٠٢٧): «كل خطوة تتأكد بنفسها إنها نجحت … وتقول «تم» لما تنجح. لو مش قادر
 * يتأكد، يقول الحقيقة مش «تم» كدب»، و«لو اتقفلت صلاحية، التطبيق يفضل شغال ويقول
 * إيه اللي مش هيشتغل».
 *
 * والفحص نفسه تلات احتمالات (`OK / BLOCKED / UNKNOWN`) مش `true/false`، والاختبار
 * بيقيس التلاتة: التمييز بين «مقفول» و«مش عارف» هو اللي بيمنع «تم» كدب.
 */
class FirstRunPlanTest {

    /** موبايل جديد: كل حاجة مقفولة، والتشغيل التلقائي مش معروف (زي ما هو دايمًا). */
    private val fresh = FirstRunEvidence(
        notifications = Probe.BLOCKED,
        channel = Probe.BLOCKED,
        delivery = Probe.BLOCKED,
        battery = Probe.BLOCKED,
        background = Probe.BLOCKED,
        autostart = Probe.UNKNOWN,
        biometricUsable = false,
        biometricHardware = true,
        lock = false,
        drive = Probe.BLOCKED,
        theme = Probe.BLOCKED
    )

    /** كل اللي بيتأكد منه النظام مفتوح؛ التشغيل التلقائي بيفضل «مش معروف». */
    private val everything = FirstRunEvidence(
        notifications = Probe.OK,
        channel = Probe.OK,
        delivery = Probe.OK,
        battery = Probe.OK,
        background = Probe.OK,
        autostart = Probe.UNKNOWN,
        biometricUsable = true,
        biometricHardware = true,
        lock = true,
        drive = Probe.OK,
        theme = Probe.OK
    )

    private fun noneSkipped(step: FirstRunStep) = false

    // ------------------------------------------------------------ الترتيب

    /** الترتيب اللي الدكتور قاله: إشعارات ← قناة ← بطارية ← قيود خلفية ← autostart. */
    @Test
    fun order_isTheDoctorsOrder() {
        assertEquals(
            listOf(
                FirstRunStep.NOTIFICATIONS,
                FirstRunStep.CHANNEL,
                FirstRunStep.DELIVERY,
                FirstRunStep.BATTERY,
                FirstRunStep.BACKGROUND,
                FirstRunStep.AUTOSTART,
                FirstRunStep.LOCK,
                FirstRunStep.DRIVE,
                FirstRunStep.THEME
            ),
            FirstRunPlan.STEPS
        )
    }

    // ------------------------------------------------------------ الحالة

    @Test
    fun newDevice_everyBlockedStepIsMissing() {
        // تمانية مقفولة، والتشغيل التلقائي «مش معروف» — فمش «ناقص».
        assertEquals(8, FirstRunPlan.missing(fresh, ::noneSkipped).size)
        assertFalse(FirstRunPlan.missing(fresh, ::noneSkipped).contains(FirstRunStep.AUTOSTART))
    }

    /**
     * **الإذن مفتوح والقناة مقفولة مش «تم».** دي الحالة اللي الدكتور طلبها صريحة:
     * «الإشعارات مش مكتومة (channel importance / areNotificationsEnabled)».
     */
    @Test
    fun permissionOpenButChannelMuted_isNotDone() {
        val half = fresh.copy(notifications = Probe.OK, channel = Probe.BLOCKED)
        assertEquals(StepStatus.DONE, FirstRunPlan.status(FirstRunStep.NOTIFICATIONS, half, false))
        assertEquals(StepStatus.MISSING, FirstRunPlan.status(FirstRunStep.CHANNEL, half, false))
        assertTrue(FirstRunPlan.missing(half, ::noneSkipped).contains(FirstRunStep.CHANNEL))
    }

    /** القناة لسه ماتعملتش: `UNKNOWN` — مش «تم» ومش «ناقص». */
    @Test
    fun channelNotCreatedYet_isUnknown() {
        val notYet = fresh.copy(notifications = Probe.OK, channel = Probe.UNKNOWN)
        assertEquals(StepStatus.UNKNOWN, FirstRunPlan.status(FirstRunStep.CHANNEL, notYet, false))
        assertFalse(FirstRunPlan.missing(notYet, ::noneSkipped).contains(FirstRunStep.CHANNEL))
        assertTrue(FirstRunPlan.unverified(notYet, ::noneSkipped).contains(FirstRunStep.CHANNEL))
    }

    @Test
    fun everythingVerified_leavesNothingMissing() {
        assertTrue(FirstRunPlan.missing(everything, ::noneSkipped).isEmpty())
    }

    /**
     * **اللي اتاخد فعلًا بيتعلّم ✓، واللي اتقفل بيرجع ناقص لوحده.** مفيش حاجة
     * بتتمسح من التخزين، والحالة بتتغيّر لأن القراءة من النظام مش من العلامة.
     */
    @Test
    fun revokedPermission_comesBackAsMissing() {
        val granted = fresh.copy(notifications = Probe.OK, channel = Probe.OK)
        assertEquals(StepStatus.DONE, FirstRunPlan.status(FirstRunStep.NOTIFICATIONS, granted, false))

        val revoked = granted.copy(notifications = Probe.BLOCKED)
        assertEquals(StepStatus.MISSING, FirstRunPlan.status(FirstRunStep.NOTIFICATIONS, revoked, false))
        assertTrue(FirstRunPlan.missing(revoked, ::noneSkipped).contains(FirstRunStep.NOTIFICATIONS))
    }

    @Test
    fun revokedBatteryExemption_comesBackAsMissing() {
        val free = fresh.copy(battery = Probe.OK)
        assertEquals(StepStatus.DONE, FirstRunPlan.status(FirstRunStep.BATTERY, free, false))
        assertEquals(
            StepStatus.MISSING,
            FirstRunPlan.status(FirstRunStep.BATTERY, free.copy(battery = Probe.BLOCKED), false)
        )
    }

    @Test
    fun backgroundRestriction_isItsOwnStep() {
        val restricted = fresh.copy(background = Probe.BLOCKED)
        assertEquals(StepStatus.MISSING, FirstRunPlan.status(FirstRunStep.BACKGROUND, restricted, false))
        assertEquals(
            StepStatus.DONE,
            FirstRunPlan.status(FirstRunStep.BACKGROUND, restricted.copy(background = Probe.OK), false)
        )
    }

    @Test
    fun skippedStep_staysVisibleButIsNotMissing() {
        val skipped = { s: FirstRunStep -> s == FirstRunStep.NOTIFICATIONS }
        assertEquals(StepStatus.SKIPPED, FirstRunPlan.status(FirstRunStep.NOTIFICATIONS, fresh, true))
        assertFalse(FirstRunPlan.missing(fresh, skipped).contains(FirstRunStep.NOTIFICATIONS))
        // ولسه ظاهرة: الحالة مش DONE، فهي في الشاشة وفي العداد.
        assertEquals(7, FirstRunPlan.missing(fresh, skipped).size)
    }

    /** خطوة اتخطّت بعدين اتعملت: النظام بيغلب التخطي، والنتيجة ✓. */
    @Test
    fun skippedThenDone_readsAsDone() {
        val granted = fresh.copy(notifications = Probe.OK)
        assertEquals(StepStatus.DONE, FirstRunPlan.status(FirstRunStep.NOTIFICATIONS, granted, true))
    }

    /** موبايل من غير بصمة: «مش متاح على الجهاز»، مش «ناقص» على الدكتور. */
    @Test
    fun noBiometricHardware_isUnavailableNotMissing() {
        val noReader = fresh.copy(biometricHardware = false, biometricUsable = false)
        assertEquals(StepStatus.UNAVAILABLE, FirstRunPlan.status(FirstRunStep.LOCK, noReader, false))
        assertFalse(FirstRunPlan.missing(noReader, ::noneSkipped).contains(FirstRunStep.LOCK))
    }

    /** فيه قارئ ومالوش بصمة متسجلة: الخطوة ناقصة، والزرار بيفتح شاشة التسجيل. */
    @Test
    fun readerWithoutEnrolment_isMissing() {
        val notEnrolled = fresh.copy(biometricHardware = true, biometricUsable = false)
        assertEquals(StepStatus.MISSING, FirstRunPlan.status(FirstRunStep.LOCK, notEnrolled, false))
    }

    // ------------------------------------------------------------ اختبار التوصيل

    /**
     * **الإذن والقناة مفتوحين ومفيش اختبار توصيل = لسه ناقص.** ده اللي الملف كله
     * موجود عشانه: الإذن والقناة كانوا مفتوحين والتنبيهات واقفة.
     */
    @Test
    fun delivery_isMissingUntilARealPushArrived() {
        val ready = fresh.copy(notifications = Probe.OK, channel = Probe.OK, delivery = Probe.BLOCKED)
        assertEquals(StepStatus.MISSING, FirstRunPlan.status(FirstRunStep.DELIVERY, ready, false))
        assertTrue(FirstRunPlan.missing(ready, ::noneSkipped).contains(FirstRunStep.DELIVERY))

        val arrived = ready.copy(delivery = Probe.OK)
        assertEquals(StepStatus.DONE, FirstRunPlan.status(FirstRunStep.DELIVERY, arrived, false))
    }

    /** اختبار توصيل فشل بعد نجاح سابق بيرجّع الخطوة ناقصة — القياس بيتقال زي ما هو. */
    @Test
    fun deliveryFailingAgain_comesBackAsMissing() {
        val arrived = fresh.copy(delivery = Probe.OK)
        assertEquals(
            StepStatus.MISSING,
            FirstRunPlan.status(FirstRunStep.DELIVERY, arrived.copy(delivery = Probe.BLOCKED), false)
        )
    }

    // ------------------------------------------------------------ اللي مفيش تأكيد ليه

    /**
     * **التشغيل التلقائي مابيقولش «تم» أبدًا.** مفيش API بيقول إنه اتفعّل، فحالته
     * «مش متأكد» حتى بعد ما شاشته تتفتح — والحكم عند الدكتور.
     */
    @Test
    fun autostart_neverClaimsDone() {
        FirstRunPlan.STEPS.filter { it == FirstRunStep.AUTOSTART }.forEach { _ ->
            assertEquals(StepStatus.UNKNOWN, FirstRunPlan.status(FirstRunStep.AUTOSTART, fresh, false))
            assertEquals(StepStatus.UNKNOWN, FirstRunPlan.status(FirstRunStep.AUTOSTART, everything, false))
        }
        assertTrue(FirstRunPlan.unverified(fresh, ::noneSkipped).contains(FirstRunStep.AUTOSTART))
        // ومش «ناقص» كمان: مفيش حاجة نقول للدكتور إنها لسه ما اتعملتش وإحنا مش عارفين.
        assertFalse(FirstRunPlan.missing(fresh, ::noneSkipped).contains(FirstRunStep.AUTOSTART))
    }

    /** الدكتور يقدر يقول «مش دلوقتي» على الخطوة اللي مالهاش تأكيد، فتخرج من العداد. */
    @Test
    fun autostart_canBeSkipped() {
        val skipped = { s: FirstRunStep -> s == FirstRunStep.AUTOSTART }
        assertEquals(StepStatus.SKIPPED, FirstRunPlan.status(FirstRunStep.AUTOSTART, fresh, true))
        assertFalse(FirstRunPlan.unverified(fresh, skipped).contains(FirstRunStep.AUTOSTART))
    }

    // ------------------------------------------------------------ الفتح مرة واحدة

    @Test
    fun opensOnFirstLaunch() {
        assertTrue(
            FirstRunPlan.shouldOpenOnLaunch(fresh, ::noneSkipped, seen = false, demo = false, locked = false)
        )
    }

    @Test
    fun doesNotOpenTwice() {
        assertFalse(
            FirstRunPlan.shouldOpenOnLaunch(fresh, ::noneSkipped, seen = true, demo = false, locked = false)
        )
    }

    /** البناء التجريبي بتاع اللينز مايفتحهاش — نفس سبب `NotifyAsk.shouldAsk`. */
    @Test
    fun doesNotOpenInTheDemoBuild() {
        assertFalse(
            FirstRunPlan.shouldOpenOnLaunch(fresh, ::noneSkipped, seen = false, demo = true, locked = false)
        )
    }

    @Test
    fun doesNotOpenBehindTheLock() {
        assertFalse(
            FirstRunPlan.shouldOpenOnLaunch(fresh, ::noneSkipped, seen = false, demo = false, locked = true)
        )
    }

    /** كل حاجة خالصة: مفيش شاشة تفتح على «كله تمام» — ولا حتى عشان «مش متأكد». */
    @Test
    fun doesNotOpenWhenNothingIsMissing() {
        assertFalse(
            FirstRunPlan.shouldOpenOnLaunch(everything, ::noneSkipped, seen = false, demo = false, locked = false)
        )
    }

    @Test
    fun doesNotOpenWhenOnlySkippedStepsRemain() {
        val skippedAll = { _: FirstRunStep -> true }
        assertFalse(
            FirstRunPlan.shouldOpenOnLaunch(fresh, skippedAll, seen = false, demo = false, locked = false)
        )
    }

    // ------------------------------------------------------------ الكلام

    @Test
    fun everyStepSaysWhatBreaksWithoutIt() {
        FirstRunPlan.STEPS.forEach { step ->
            assertTrue(
                "الخطوة ${step.id} من غير جملة «إيه اللي مش هيشتغل»",
                FirstRunPlan.consequence(step).isNotBlank()
            )
            assertTrue("الخطوة ${step.id} من غير عنوان", step.title.isNotBlank())
            assertTrue("الخطوة ${step.id} من غير شرح سطر", step.why.isNotBlank())
        }
    }

    @Test
    fun rowHintCountsWhatIsDoneWhatIsLeftAndWhatCannotBeVerified() {
        val two = fresh.copy(notifications = Probe.OK, channel = Probe.OK)
        assertEquals("خلصت 2 من 9 — فاضل 6، و1 مش قادر أتأكد منه.", FirstRunPlan.rowHint(two, ::noneSkipped))
        assertEquals(
            "خلصت 8 من 9 — وفيه 1 مش قادر أتأكد منه.",
            FirstRunPlan.rowHint(everything, ::noneSkipped)
        )
        assertEquals("خلصت 0 من 9 — فاضل 8، و1 مش قادر أتأكد منه.", FirstRunPlan.rowHint(fresh, ::noneSkipped))
    }

    @Test
    fun everyStatusHasText() {
        StepStatus.values().forEach { assertTrue(FirstRunPlan.statusText(it).isNotBlank()) }
    }
}

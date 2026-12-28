package com.drbadr.myclinic.stress

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * المقاطعة: رجوع في نص الفورم، دوران الشاشة في نص الفورم وفي نص الحوار،
 * والتطبيق في الخلفية وبنسيبه شوية وبعدين نرجع.
 *
 * **اللي مش هنا، وبيده سبب:** قتل التطبيق (سحب المهمة من قايمة التطبيقات) في نص كتابة
 * مش ممكن يتقاس من جوه التطبيق — الاختبار بيشتغل في نفس العملية، فقتل العملية بيقتل
 * الاختبار نفسه قبل ما يقول أي حاجة. الحالتين دول (اتقتل وهو بيكتب، واتقتل والفورم
 * نصّه مكتوب) لازم يتقاسوا من برّه العملية: من شغّال ADB (زي gate/drive.py) أو من
 * lane بيدوس `am force-stop` في نص الثانية اللي بعد الحفظ. مش مسجلين هنا كـ pass.
 *
 * **كل انتظار هنا على الشرط اللي التست بيقيسه، مش على وقت.** `waitForIdle` بتستنى
 * الرسم يستقر — مش بتستنى الحوار يظهر ولا الفورم يقفل — فالقراءة اللي بعدها كانت
 * بتسبق الحالة، والتست يطلع أحمر مرة وأخضر مرة على نفس الشجرة. الانتظار دلوقتي على
 * العقدة نفسها: «فيه بيانات مش محفوظة» ظهرت، أو الفورم اختفى.
 */
class InterruptionTest : ClinicStressBase() {

    /**
     * الدوسة الأخيرة هي اللي بتحكم على التطبيق، فبتاخد سقف أطول قبل ما نقول «ماسألش».
     * السقف مش انتظار: أول قراءة تلاقي الحوار بترجّع على طول.
     */
    private val lastPressSettleMs = 10_000L

    /**
     * دوسات رجوع ورا بعض لحد ما حوار «فيه بيانات مش محفوظة» يظهر (الكيبورد بياكل الأولى).
     *
     * كل دوسة بنستنى **أثرها** بدل ما نقرا فورًا: الحوار ظهر (اللي بنقيسه)، أو الفورم
     * قفل من غير سؤال (فشل فوري — السؤال مالوش لازمة، بنرجّع false على طول). لو مفيش
     * ولا واحد، الدوسة بلعها الكيبورد وبنعيد.
     */
    private fun backUntilConfirm(maxPresses: Int = 3): Boolean {
        var presses = 0
        while (presses < maxPresses) {
            pressBack()
            presses++
            val window = if (presses == maxPresses) lastPressSettleMs else PRESS_SETTLE_MS
            awaitCondition(window) { exists(unsavedDialog()) || !formOpen() }
            if (exists(unsavedDialog())) return true
            if (!formOpen()) return false
        }
        return exists(unsavedDialog())
    }

    @Test
    fun backOnEmptyFormClosesItAtOnce() {
        openBookings()
        val before = counter("محجوز")

        openBookingForm()
        // الفورم لازم يكون مفتوح قبل ما ندوس رجوع. لو مافتحش، الدوسة بتقيس حاجة
        // تانية خالص وwaitFormClosed بترجع true على فورم مقفول أصلاً — يعني
        // الاختبار يعدّي وهو ماقاسش حاجة.
        assertTrue(
            "فورم الحجز مافتحش، فالرجوع ده ماقاسش الفورم. الاختبار بيقيس الفورم مش نفسه.",
            formOpen()
        )

        // فورم فاضي: الرجوع يقفل على طول، من غير سؤال. السؤال على فورم فاضي
        // إزعاج — الدكتور ماعنده حاجة يخاف عليها.
        backOutOfForm()
        assertTrue(
            "مفتاح الرجوع على فورم فاضي ماقفلهوش، أو سأل سؤال مالوش لازمة. الفورم لسه " +
                "على الشاشة بعد دوسات الرجوع.",
            waitFormClosed(10_000)
        )
        assertEquals(
            "الرجوع على فورم فاضي سجل حجز: «محجوز» $before → ${counter("محجوز")}.",
            before,
            counter("محجوز")
        )
    }

    @Test
    fun backOnHalfFilledFormAsksAndContinueKeepsTheText() {
        openBookings()
        val before = counter("محجوز")

        openBookingForm()
        pickPatient()
        rule.onAllNodes(hasTestTag("booking_new_name")).onFirst().performTextInput("777")
        rule.waitForIdle()
        assertTrue(
            "فورم الحجز مافتحش، فالرجوع ده ماقاسش الفورم. الاختبار بيقيس الفورم مش نفسه.",
            formOpen()
        )

        // نصّه متكتب: الرجوع بيسأل. قبل الإصلاح كان بيقفل ويرمي الاسم والرقم
        // اللي الدكتور كتبهم قدام المريض.
        assertTrue(
            "الرجوع على فورم فيه اسم ورقم ماسألش: مفيش «فيه بيانات مش محفوظة» بعد ٣ دوسات " +
                "رجوع، والفورم " + (if (formOpen()) "لسه مفتوح (اتقفل من غير سؤال برضه؟)" else "اتقفل"),
            backUntilConfirm()
        )

        // «كمّل»: الفورم يفضل مفتوح، والنص مكانه.
        rule.onAllNodes(hasText("كمّل") and hasClickAction()).onFirst().performClick()
        awaitGone(unsavedDialog()) { "حوار «فيه بيانات مش محفوظة» فضل على الشاشة بعد «كمّل»." }
        assertTrue("«كمّل» قفل الفورم — المفروض يرجّع الدكتور للفورم زي ما هو.", formOpen())
        assertEquals(
            "«كمّل» رجّع الفورم بس ضيّع اللي مكتوب: خانة الاسم فيها «${textOfTag("booking_new_name")}» مش «777».",
            "777",
            textOfTag("booking_new_name")
        )

        // «قفل»: يقفل ومفيش حجز شبح.
        assertTrue(
            "بعد «كمّل»، الرجوع التاني ماسألش تاني — يعني السؤال مرة واحدة بس.",
            backUntilConfirm()
        )
        rule.onAllNodes(hasText("قفل") and hasClickAction()).onFirst().performClick()
        assertTrue(
            "«قفل» في حوار البيانات المش محفوظة ماقفلش الفورم.",
            waitFormClosed(10_000)
        )
        assertEquals(
            "القفل بعد السؤال سجل حجز برضه: «محجوز» $before → ${counter("محجوز")}. " +
                "ده سجل شبح — المستخدم مادوسش حفظ.",
            before,
            counter("محجوز")
        )

        // والفورم لما يتفتح تاني لازم يفتح فاضي: نص المحاولة اللي اتلغت مش ملك الحجز الجاي.
        openBookingForm()
        // بنستنى الخانة نفسها بدل ما نقرا في نفس لحظة الفتح: القراءة الفورية كانت
        // بترجّع null لأن الخانة لسه ماترسمتش، و«null = فاضي» كانت بتعدّي التست من
        // غير ما تقيس حاجة.
        awaitShown(hasTestTag("booking_new_name")) {
            "الفورم اتفتح تاني من غير خانة الاسم (booking_new_name) — مش قادر أقول إنه فاضي ولا لأ."
        }
        // و`key(formSession)` بيعيد بناء الحوار في كل فتحة، فبنستنى العدد يستقر كمان —
        // وإلا بنقرا في نص إعادة البناء و«null» بتتقرا «فاضي».
        awaitStableCount(hasTestTag("booking_new_name"), expected = 1)
        val name = textOfTag("booking_new_name")
        val search = textOfTag("booking_patient_search")
        assertTrue(
            "الفورم اتفتح تاني وفيه نص المحاولة القديمة (الاسم: «$name»، البحث: «$search»). " +
                "الحجز الجاي ممكن يتسجل على مريض المستخدم ماختارهوش المرة دي.",
            name.isNullOrBlank() && search.isNullOrBlank()
        )
    }

    @Test
    fun cancelOnHalfFilledFormAsksAndContinueKeepsTheText() {
        openBookings()
        val before = counter("محجوز")

        openBookingForm()
        pickPatient()
        rule.onAllNodes(hasTestTag("booking_new_name")).onFirst().performTextInput("888")
        rule.waitForIdle()
        assertTrue(
            "فورم الحجز مافتحش، فدوسة «إلغاء» دي ماقاستش الفورم.",
            formOpen()
        )

        // «إلغاء» جنب «حفظ» — دوسة غلط واحدة على فورم فيه اسم ورقم مريض.
        rule.onAllNodes(hasText("إلغاء") and hasClickAction()).onFirst().performClick()
        awaitShown(unsavedDialog()) {
            "«إلغاء» على فورم فيه اسم ورقم قفل من غير سؤال: مفيش «فيه بيانات مش محفوظة»، " +
                "والفورم " + (if (formOpen()) "لسه مفتوح" else "اتقفل والاسم ضاع")
        }

        rule.onAllNodes(hasText("كمّل") and hasClickAction()).onFirst().performClick()
        awaitGone(unsavedDialog()) { "حوار «فيه بيانات مش محفوظة» فضل بعد «كمّل» (بعد «إلغاء»)." }
        assertTrue("«كمّل» بعد «إلغاء» قفل الفورم.", formOpen())
        assertEquals(
            "«كمّل» بعد «إلغاء» رجّع الفورم وضيّع النص: «${textOfTag("booking_new_name")}» مش «888».",
            "888",
            textOfTag("booking_new_name")
        )

        // وبعدين «إلغاء» تاني و«قفل»: يقفل ومفيش حجز شبح.
        rule.onAllNodes(hasText("إلغاء") and hasClickAction()).onFirst().performClick()
        awaitShown(unsavedDialog()) {
            "«إلغاء» التاني ماسألش — يعني السؤال مرة واحدة بس."
        }
        rule.onAllNodes(hasText("قفل") and hasClickAction()).onFirst().performClick()
        assertTrue("«قفل» بعد «إلغاء» ماقفلش الفورم.", waitFormClosed(10_000))
        assertEquals(
            "الإلغاء بعد السؤال سجل حجز: «محجوز» $before → ${counter("محجوز")}.",
            before,
            counter("محجوز")
        )
    }

    @Test
    fun cancelOnHalfFilledPaymentAsksAndKeepsTheAmount() {
        openPayments()
        openPaymentDialog()
        rule.onAllNodes(hasTestTag("payment_amount")).onFirst().performTextReplacement("64")
        rule.waitForIdle()

        // «إلغاء» على دفعة فيها مبلغ: الدكتور بياخد فلوس من مريض وبيتصل تليفون.
        rule.onAllNodes(hasTestTag("payment_cancel")).onFirst().performClick()
        awaitShown(unsavedDialog()) {
            "«إلغاء» على شاشة دفعة فيها مبلغ قفل من غير سؤال: مفيش «فيه بيانات مش محفوظة»، " +
                "والمبلغ " + (if (exists(hasTestTag("payment_amount"))) "لسه على الشاشة" else "ضاع")
        }

        rule.onAllNodes(hasText("كمّل") and hasClickAction()).onFirst().performClick()
        awaitGone(unsavedDialog()) { "حوار «فيه بيانات مش محفوظة» فضل بعد «كمّل» على شاشة الدفعة." }
        assertTrue("«كمّل» قفل شاشة الدفعة.", exists(hasTestTag("payment_amount")))
        assertEquals(
            "«كمّل» رجّع الشاشة وضيّع المبلغ: «${textOfTag("payment_amount")}» مش «64».",
            "64",
            textOfTag("payment_amount")
        )

        rule.onAllNodes(hasTestTag("payment_cancel")).onFirst().performClick()
        awaitShown(unsavedDialog()) {
            "«إلغاء» التاني ماسألش — يعني السؤال مرة واحدة بس."
        }
        rule.onAllNodes(hasText("قفل") and hasClickAction()).onFirst().performClick()
        awaitGone(hasTestTag("payment_amount")) { "«قفل» ماقفلش شاشة الدفعة." }
        assertTrue(
            "«قفل» ماقفلش شاشة الدفعة.",
            !exists(hasTestTag("payment_amount"))
        )
    }

    @Test
    fun rotationMidFormKeepsTheFormAndItsText() {
        openBookings()
        openBookingForm()
        pickPatient()
        rule.onAllNodes(hasTestTag("booking_new_name")).onFirst().performTextInput("2468")
        rule.waitForIdle()

        var landscapeOpen = false
        var landscapeText: String? = null
        var portraitOpen = false
        var portraitText: String? = null
        try {
            // rotateTo بترجع بعد ما الدوران نفسه يخلص (اتجاه + مقاس + شجرة مقروءة).
            // الحكم على الفورم بعدها هو اللي بيقيس التطبيق.
            rotateTo(landscape = true)
            landscapeOpen = exists(hasTestTag("booking_new_name"))
            landscapeText = textOfTag("booking_new_name")
            rotateTo(landscape = false)
            portraitOpen = exists(hasTestTag("booking_new_name"))
            portraitText = textOfTag("booking_new_name")
        } finally {
            restoreRotation()
        }

        assertTrue(
            "دوران الشاشة والفورم مفتوح قفله: مفتوح في الأفقي=$landscapeOpen، " +
                "ورجع في الرأسي=$portraitOpen، والنص في الأفقي=«$landscapeText». " +
                "لفة إيد واحدة بترمي كل اللي المستخدم كتبه.",
            landscapeOpen && portraitOpen
        )
        assertEquals(
            "الفورم عاش الدوران ونصه ماضاعش: في الأفقي «$landscapeText» وفي الرأسي «$portraitText» " +
                "(المكتوب «2468»).",
            "2468",
            portraitText
        )
    }

    @Test
    fun rotationMidPaymentDialogKeepsTheAmount() {
        openPayments()
        openPaymentDialog()
        rule.onAllNodes(hasTestTag("payment_amount")).onFirst().performTextReplacement("64")
        rule.waitForIdle()

        var landscapeOpen = false
        var landscapeAmount: String? = null
        var portraitOpen = false
        var portraitAmount: String? = null
        try {
            rotateTo(landscape = true)
            landscapeOpen = exists(hasTestTag("payment_amount"))
            landscapeAmount = textOfTag("payment_amount")
            rotateTo(landscape = false)
            portraitOpen = exists(hasTestTag("payment_amount"))
            portraitAmount = textOfTag("payment_amount")
        } finally {
            restoreRotation()
        }

        assertTrue(
            "دوران الشاشة وحوار الدفعة مفتوح قفله: مفتوح في الأفقي=$landscapeOpen، " +
                "ورجع في الرأسي=$portraitOpen، والمبلغ في الأفقي=«$landscapeAmount». " +
                "دفعة نصّها مكتوب بتضيع بلفة إيد.",
            landscapeOpen && portraitOpen
        )
        assertEquals(
            "الحوار عاش الدوران ومبلغه ماضاعش: في الأفقي «$landscapeAmount» وفي الرأسي " +
                "«$portraitAmount» (المكتوب «64»).",
            "64",
            portraitAmount
        )
    }

    @Test
    fun backgroundedWithUnsavedInputKeepsIt() {
        openBookings()
        openBookingForm()
        pickPatient()
        rule.onAllNodes(hasTestTag("booking_new_name")).onFirst().performTextInput("1357")
        rule.waitForIdle()

        // الـ ٤ ثواني دي مقصودة: هي المدة اللي بنقيسها (التطبيق قعد بره بره ٤ ثواني).
        // الرجوع منها مش تخمين: moveToState(RESUMED) بترجع بعد ما النشاط يبقى RESUMED فعلاً.
        backgroundFor(4_000)

        val open = exists(hasTestTag("booking_new_name"))
        val text = textOfTag("booking_new_name")
        assertTrue(
            "التطبيق راح الخلفية ورجع والفورم اتقفل (مفتوح=$open). الرجوع من الخلفية مش " +
                "إلغاء — اللي المستخدم بيكتبه لازم يلاقيه.",
            open
        )
        assertEquals(
            "التطبيق راح الخلفية ورجع والفورم فتح بنص ناقص: «$text» بدل «1357».",
            "1357",
            text
        )
    }
}

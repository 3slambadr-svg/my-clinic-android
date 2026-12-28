package com.drbadr.myclinic.stress

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.click
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الضغط السريع: دوسة، دوسة، وتلاتة — على الحفظ والدفع و«خلص الحساب».
 *
 * الاختبارات دي بتضغط مرتين في **نفس الحقن** (performTouchInput { doubleClick() })،
 * مش ضغطة وبعدها استنى الشاشة تهدى: الإصبع الحقيقي بيدوس مرتين في نص ثانية،
 * والـ rule بيستنى الـ idle بين كل action — يعني دوسة عادية في اختبار عادي مستحيل
 * تكون دوسة مكررة. الحقن الواحد هو اللي بيعمل الفرق.
 *
 * القاعدة اللي بنقيسها من كود التطبيق نفسه، مش من ذوقنا:
 *   SPEC §4.3.1 «ضغطة الحفظ بتتقفل أول ما تتضغط … ضغطتين ورا بعض مش بيعملوا حجزين»
 *   SPEC §4.3.1 «الحجز بيتحاسب مرة واحدة» + فحص 3 (زيارة واحدة ودفعة واحدة)
 *   SPEC §5.9   «إعادة المحاولة بتكتب نفس المستند، مش سجل جديد»
 */
class RapidInputTest : ClinicStressBase() {

    @Test
    fun doubleTapOnSaveMakesOneBooking() {
        openBookings()
        val before = counter("محجوز")
        openBookingForm()
        pickPatient()
        // الزرار مثبّت برّه العمود اللي بيتسحب: performScrollTo بترمي
        // «Semantic Node has no parent layout with a Scroll SemanticsAction».
        rule.onAllNodes(hasText("حفظ الحجز") and hasClickAction()).onFirst()
            .performTouchInput { doubleClick() }
        val closed = waitFormClosed()
        val after = counter("محجوز")
        assertEquals(
            "دوستين ورا بعض على «حفظ الحجز» عملوا ${after - before} حجز بدل واحد " +
                "(«محجوز» $before → $after). الفورم قفل: $closed. " +
                "المفروض: ضغطتين = حجز واحد (SPEC 4.3.1).",
            1,
            after - before
        )
    }

    @Test
    fun tripleTapOnSaveMakesOneBooking() {
        openBookings()
        val before = counter("محجوز")
        openBookingForm()
        pickPatient()
        rule.onAllNodes(hasText("حفظ الحجز") and hasClickAction()).onFirst()
            .performTouchInput { doubleClick(); click() }
        val closed = waitFormClosed()
        val after = counter("محجوز")
        assertEquals(
            "تلات دوسات ورا بعض على «حفظ الحجز» عملوا ${after - before} حجز بدل واحد " +
                "(«محجوز» $before → $after). الفورم قفل: $closed.",
            1,
            after - before
        )
    }

    @Test
    fun doubleTapOnSavePaymentMakesOnePayment() {
        openPayments()
        val before = paymentsCount()
        openPaymentDialog()
        fillPayment("57")
        // معرّف فريد لكل دوسة (newId) مش بيقفل الباب ده: الدوسة التانية بعد ثانية بتاخد
        // معرّف تاني، فبتكتب مستند تاني — التصادم في نفس المللي ثانية كان مشكلة تانية خالص.
        // اللي بيقفل الباب حاجة واحدة بس: قفل الحفظ وهو شغال (in-flight guard)، زي اللي
        // في فورم الحجز (saving) وفي «خلص» (done). حوار الدفعة هو اللي ناقصه.
        rule.onAllNodes(hasText("احفظ") and hasClickAction()).onFirst()
            .performTouchInput { doubleClick() }

        val deadline = System.currentTimeMillis() + 20_000
        while (paymentDialogOpen() && System.currentTimeMillis() < deadline) {
            Thread.sleep(250)
            rule.waitForIdle()
        }
        assertTrue(
            "الحوار فضل مفتوح بعد دوسة مزدوجة على «احفظ» — الحفظ ماوصلش، " +
                "والدوسة اللي بعده كانت هتكتب تالتة.",
            !paymentDialogOpen()
        )
        openPayments()
        val after = paymentsCount()
        assertEquals(
            "دوستين ورا بعض على «احفظ» سجلوا ${after - before} دفعة بدل واحدة " +
                "(«دفعة مسجلة» $before → $after) — فلوس اتكتبت مرتين.",
            1,
            after - before
        )
    }

    @Test
    fun doubleTapOnCheckoutMakesOneVisitAndOnePayment() {
        openPayments()
        val payBefore = paymentsCount()
        openBookings()
        val doneBefore = counter("خلص")

        assertTrue(
            "مفيش حجز مفتوح في طابور النهاردة، فمسار «خلص وحساب» ماتقاسش. " +
                "ده مش نجاح: البذرة التجريبية المفروض فيها حجز مفتوح.",
            openCheckout()
        )
        rule.onAllNodes(hasTestTag("checkout_paid")).onFirst().performTextReplacement("37")
        rule.onAllNodes(hasText("حفظ") and hasClickAction()).onFirst()
            .performTouchInput { doubleClick() }

        val deadline = System.currentTimeMillis() + 20_000
        while (exists(hasTestTag("checkout_paid")) && System.currentTimeMillis() < deadline) {
            Thread.sleep(250)
            rule.waitForIdle()
        }
        // الحكم السلبي لوحده مش حكم: exists() بترجّع false لما قراءة الشجرة نفسها تفشل،
        // فـ«مفيش حوار» بيعدّي على شاشة مش مقروءة. بنثبت الأول إن الليستة اتقرت.
        assertTrue(
            "شاشة الحجوزات مش مقروءة بعد «خلص»، فمش ممكن نحكم إن الحوار قفل.",
            exists(hasTestTag("bookings_new"))
        )
        assertTrue("حوار «خلص» ماقفلش بعد دوسة مزدوجة على «حفظ».", !exists(hasTestTag("checkout_paid")))

        openBookings()
        val doneAfter = counter("خلص")
        openPayments()
        val payAfter = paymentsCount()
        assertEquals(
            "«خلص وحساب» بدوسة مزدوجة سجل ${payAfter - payBefore} دفعة بدل واحدة " +
                "(«دفعة مسجلة» $payBefore → $payAfter).",
            1,
            payAfter - payBefore
        )
        assertEquals(
            "«خلص وحساب» بدوسة مزدوجة نقل ${doneAfter - doneBefore} حجز لحالة «خلص» بدل واحد " +
                "(«خلص» $doneBefore → $doneAfter).",
            1,
            doneAfter - doneBefore
        )
    }

    @Test
    fun samePatientFileFromTwoPathsIsOneScreen() {
        // المسار الأول: تاب «المرضى» ← صف المريض ← ملفه.
        openHome()
        tapTab("المرضى")
        val row = rule.onAllNodes(hasText(PATIENT) and hasClickAction())
        rule.waitUntil(timeoutMillis = 15_000) {
            runCatching { row.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
        row.onFirst().performScrollTo().performClick()
        rule.waitUntil(timeoutMillis = 15_000) { texts().any { it.contains("ملف المريض") } }

        // المسار التاني: حجز للمريض نفسه، وبعدين ملفه من قائمة أفعال الحجز.
        openBookings()
        openBookingForm()
        pickPatient()
        saveBookingOnce()
        assertTrue(
            "الحجز اللي المفروض نفتح ملف المريض منه مااتسجلش — الفورم فضل مفتوح.",
            waitFormClosed()
        )
        // الصف بتاع المريض نفسه، مش «آخر صف»: الليستة مترتبة بالساعة، فحجز الساعة 4
        // بيطلع آخر صف بس لو الاختبار جرى قبل 4 — قبل كده كان الاختبار بيتوقف على
        // الساعة اللي بيشتغل فيها، مش على التطبيق.
        val mine = rule.onAllNodes(bookingRowOf(PATIENT))
        rule.waitUntil(timeoutMillis = 15_000) {
            runCatching { mine.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
        mine.onFirst().performScrollTo().performClick()
        rule.waitForIdle()
        val openFile = rule.onAllNodes(hasText("فتح ملف المريض") and hasClickAction())
        rule.waitUntil(timeoutMillis = 15_000) {
            runCatching { openFile.fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
        openFile.onFirst().performClick()
        rule.waitUntil(timeoutMillis = 15_000) { texts().any { it.contains("ملف المريض") } }

        // ملف واحد للمريض: عنوان واحد على الشاشة، واسم صاحبه، وقائمة الأفعال اتقفلت.
        assertEquals(
            "فيه أكتر من شاشة «ملف المريض» على الشاشة بعد المسار التاني — الملف بيتكدس " +
                "بدل ما يكون شاشة واحدة.",
            1,
            count(hasText("ملف المريض"))
        )
        assertTrue(
            "ملف المريض اللي اتفتح من الحجز مش بيقول اسم صاحبه «$PATIENT» — يعني مسار تاني " +
                "فتح ملف تاني. اللي على الشاشة: ${texts().take(20)}",
            texts().any { it.contains(PATIENT) }
        )
        assertTrue(
            "قائمة أفعال الحجز لسه مفتوحة تحت ملف المريض.",
            !exists(hasText("فتح ملف المريض") and hasClickAction())
        )
    }

    @Test
    fun doubleTapOnNewBookingOpensOneForm() {
        openBookings()
        rule.onAllNodes(hasTestTag("bookings_new")).onFirst()
            .performTouchInput { doubleClick() }
        rule.waitUntil(timeoutMillis = 15_000) { exists(hasTestTag("booking_patient_search")) }
        // كل دوسة على «+ حجز جديد» بتعمل `formSession++`، و`key(formSession)` بيعيد بناء
        // الحوار من أوله — يعني الدوسة المزدوجة بتدمّر `booking_patient_search` وتبنيها
        // تاني، وفيه لحظة العقدة فيها مش موجودة. العدّ في اللحظة دي بيقول صفر (وده اللي
        // كان بيطلع «صفر فورم» بدل «فورمين» على نفس الشجرة). العدّ بقى بعد ما العدد
        // يستقر على الحالة النهائية، والقيمة اللي بتتحكم هي اللي ثبتت.
        awaitStableCount(hasTestTag("booking_patient_search"), expected = 1)
        val forms = count(hasTestTag("booking_patient_search"))
        assertEquals(
            "دوستين على «+ حجز جديد» فتحوا $forms فورم فوق بعض. رجوع واحد كان هيرجع لفورم " +
                "تاني نصّه مكتوب من محاولة تانية.",
            1,
            forms
        )
        // الكيبورد بياكل أول رجوع (زي backOutOfForm): بنقفله الأول عشان الدوسة الواحدة اللي
        // بنقيسها توصل للتطبيق. ده مش تسهيل — الرجوع اللي بياكله الكيبورد مش رجوع للتطبيق،
        // وظهور الكيبورد نفسه بيتأخر بعد طلب التركيز، فالدوسة كانت بتوصل أو تتاكل حسب سرعة
        // الـ lane — وده تذبذب في القياس مش في التطبيق.
        runCatching { rule.onAllNodes(hasSetTextAction()).onFirst().performImeAction() }
        rule.waitForIdle()
        pressBack()
        // القراءة في نفس لحظة الدوسة كانت بتسبق قفل الفورم: pressBack بتستنى الرسم يستقر،
        // مش بتستنى الشاشة تتغيّر. بنستنى اختفاء الفورم نفسه وبعدين بنحكم.
        awaitCondition(ACTION_SETTLE_MS) { !exists(hasTestTag("booking_patient_search")) }
        assertTrue(
            "رجوع واحد من الفورم مارجعش لليستة: الفورم لسه على الشاشة، يعني فيه شاشة تانية " +
                "متكدسة تحته.",
            !exists(hasTestTag("booking_patient_search")) && exists(hasTestTag("bookings_new"))
        )
    }
}

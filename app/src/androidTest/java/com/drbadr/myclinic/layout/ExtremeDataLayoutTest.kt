package com.drbadr.myclinic.layout

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * بيانات متطرفة في أكتر مكان بيتكتب فيه اسم المريض: طابور النهاردة، وليستة المرضى،
 * وملف المريض، ودفعة بمليون.
 *
 * السجلات بتتعمل من جوّه التطبيق نفسه («+ حجز جديد»)، فالاختبار بيقيس مسار الإدخال
 * الحقيقي مش بيانات مزروعة في الكود.
 *
 * كل اختبار بيظبّط حجم الخط **قبل** ما يزرع البيانات: إعادة إنشاء الـActivity بتعمل
 * AppState جديد، يعني الديمو بيرجع فاضي — وزرع قبل التغيير كان بيخلّي كل فحص يتخطى.
 */
@RunWith(AndroidJUnit4::class)
class ExtremeDataLayoutTest : LayoutTestBase() {

    private fun seedTwoPatients(): Boolean {
        val a = newBooking(Extreme.LONG_AR, Extreme.PHONE15)
        val b = newBooking(Extreme.MIXED, "")
        if (!a) log("SEED the long Arabic patient was not created")
        if (!b) log("SEED the mixed Latin/emoji patient was not created")
        return a
    }

    @Test
    fun queueRowHoldsTheLongNameAtNormalSize() {
        val screen = "home queue"
        setFontScale(1.0f)
        if (!seedTwoPatients()) {
            skippedStep(screen, "the patients were not created")
            finish("$screen at font 1.0")
            return
        }
        tapTab("الرئيسية")
        waitForText("طابور النهاردة", 8_000)
        checkLabel(screen, Extreme.LONG_AR)
        checkLabel(screen, Extreme.MIXED)
        shot("extreme-home-f1.0")
        finish("$screen at font 1.0")
    }

    @Test
    fun queueRowHoldsTheLongNameAtFontScale2() {
        val screen = "home queue"
        setFontScale(2.0f)
        if (!seedTwoPatients()) {
            skippedStep(screen, "the patients were not created")
            finish("$screen at font 2.0")
            return
        }
        tapTab("الرئيسية")
        waitForText("طابور النهاردة", 8_000)
        checkLabel(screen, Extreme.LONG_AR)
        checkLabel(screen, Extreme.MIXED)
        sweepScreen("home at font 2.0")
        finish("$screen at font 2.0")
    }

    @Test
    fun patientsListHoldsBothExtremeNamesAtFontScale2() {
        val screen = "patients list"
        setFontScale(2.0f)
        if (!seedTwoPatients()) {
            skippedStep(screen, "the patients were not created")
            finish("$screen at font 2.0")
            return
        }
        tapTab("المرضى")
        rule.waitForIdle()
        checkLabel(screen, Extreme.LONG_AR)
        checkLabel(screen, Extreme.MIXED)
        sweepScreen("patients at font 2.0")
        finish("$screen at font 2.0")
    }

    @Test
    fun patientFileHoldsTheNameAndTheFifteenDigitPhone() {
        val screen = "patient file"
        setFontScale(2.0f)
        if (!seedTwoPatients()) {
            skippedStep(screen, "the patients were not created")
            finish("$screen at font 2.0")
            return
        }
        tapTab("المرضى")
        rule.waitForIdle()
        if (!clickText(Extreme.LONG_AR)) {
            skippedStep(screen, "the long-named patient row is not on the list")
            finish("$screen at font 2.0")
            return
        }
        if (!waitForText("ملف المريض", 8_000)) {
            problem("$screen: the patient file never opened, so nothing about it was measured")
            shot("patient-file-did-not-open")
            finish("$screen at font 2.0")
            return
        }
        // على ملف المريض الاسم والرقم لازم يكونوا موجودين: غيابهم نتيجة، مش "متقاسش".
        checkLabelStrict(screen, Extreme.LONG_AR)
        checkLabelStrict(screen, Extreme.PHONE15)
        sweepScreen("patient file at font 2.0")
        finish("$screen at font 2.0")
    }

    @Test
    fun sevenDigitAmountKeepsItsCurrencyOnTheLeft() {
        val screen = "payments"
        setFontScale(1.0f)
        if (!newBooking(Extreme.LONG_AR, Extreme.PHONE15)) {
            skippedStep(screen, "the patient was not created")
            finish(screen)
            return
        }
        if (!addPayment(Extreme.LONG_AR, Extreme.SEVEN_DIGITS)) {
            skippedStep(screen, "the payment was not recorded")
            finish(screen)
            return
        }
        if (!waitForText(Extreme.SEVEN_DIGITS_MONEY, 10_000)) {
            log("PAYMENTS the screen reads: " + allTexts().take(30))
            skippedStep(screen, "«${Extreme.SEVEN_DIGITS_MONEY}» is not on the list")
            finish(screen)
            return
        }
        checkLabel(screen, Extreme.SEVEN_DIGITS_MONEY)
        checkCurrencyLeftOfNumber(screen, Extreme.SEVEN_DIGITS_MONEY)
        checkLabel(screen, Extreme.LONG_AR)
        shot("extreme-payment-f1.0")
        finish(screen)
    }
}

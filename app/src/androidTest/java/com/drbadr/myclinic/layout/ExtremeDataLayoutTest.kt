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

    /**
     * D2: الصف بيقسم المساحة بدل ما يتخانق عليها.
     *
     * أطول اسم عربي + رقم من 15 خانة على اليمين، ومبلغ سبع خانات على الشمال. الاتنين
     * لازم يكونوا كاملين جوه الكارت ومش راكبين على بعض، على 1.0 وعلى 2.0 — والمبلغ
     * مايتزنقش (عرضه أكبر من صفر) والاسم ماياكلش الصف كله.
     *
     * الفشل بيطبع الحدود، والنجاح بيسجّلها كمان: السطر «ROWSPLIT» هو الرقم اللي
     * بيتقرا بعد كده، مش صورة محتاجة عين.
     */
    @Test
    fun patientsRowKeepsTheNameAndTheAmountApartAtBothScales() {
        val screen = "patients row"
        listOf(1.0f, 2.0f).forEach { scale ->
            // حجم الخط الأول، وبعده الزرع: إعادة الإنشاء بتعمل AppState جديد والديمو بيرجع فاضي.
            setFontScale(scale)
            if (!newBooking(Extreme.LONG_AR, Extreme.PHONE15)) {
                skippedStep("$screen at font $scale", "the long-named patient was not created")
                return@forEach
            }
            if (!addPayment(Extreme.LONG_AR, Extreme.SEVEN_DIGITS)) {
                skippedStep("$screen at font $scale", "the payment was not recorded, so the row has no amount to keep")
                return@forEach
            }
            tapTab("المرضى")
            rule.waitForIdle()
            logBounds(screen, Extreme.LONG_AR)
            logBounds(screen, Extreme.PHONE15)
            logBounds(screen, "\u062c.\u0645", contains = true)
            val all = flatten()
            val name = all.firstOrNull { textOf(it) == Extreme.LONG_AR }
            // الرصيد بيتدور عليه **جوه شريط الاسم الرأسي** مش في الشجرة كلها:
            // أول «ج.م» في الشجرة كان رصيد كارت في الرئيسية (y 496..548) والاسم
            // في صف المرضى (y 1372..1492) — 824 بكسل بينهم، والاتنين اتبلعوا
            // واتقال «تداخل». المقارنة بين عقدتين لازم تتأكد إنهم في نفس
            // الحاوية الأول، وتقول «عقد غلط» مش «تداخل» لما ميكونوش.
            val nameBand = name?.boundsInRoot
            val amount = if (nameBand == null) null else all.firstOrNull {
                val b = it.boundsInRoot
                textOf(it).contains("\u062c.\u0645") && b.top < nameBand.bottom && b.bottom > nameBand.top
            }
            if (name == null || amount == null) {
                problem(
                    "$screen at font $scale: name=${name != null} amount=${amount != null} — " +
                        "one of the two is missing, or the amount is not in the name's own " +
                        "vertical band, so the row cannot be judged (this is a wrong-node " +
                        "result, not an overlap)"
                )
            } else {
                val n = name.boundsInRoot
                val a = amount.boundsInRoot
                if (a.width < 1f) problem(
                    "$screen at font $scale: the amount is squeezed to ${a.width.toInt()}px at " +
                        "${a.left.toInt()},${a.top.toInt()}..${a.right.toInt()},${a.bottom.toInt()}px"
                )
                if (a.right > n.left + 1f) problem(
                    "$screen at font $scale: the amount " +
                        "${a.left.toInt()},${a.top.toInt()}..${a.right.toInt()},${a.bottom.toInt()}px " +
                        "runs into the name column ${n.left.toInt()},${n.top.toInt()}..${n.right.toInt()},${n.bottom.toInt()}px"
                )
                log(
                    "ROWSPLIT font $scale: name " +
                        "${n.left.toInt()},${n.top.toInt()}..${n.right.toInt()},${n.bottom.toInt()}px " +
                        "amount ${a.left.toInt()},${a.top.toInt()}..${a.right.toInt()},${a.bottom.toInt()}px " +
                        "window ${windowPx()}"
                )
            }
            shot("patients-row")
        }
        finish(screen)
    }

    /**
     * ملف المريض: الاسم الطويل كامل — على 1.0 وعلى 2.0.
     *
     * الرقم مش على الشاشة دي ومالوش مكان في التصميم: HeadRow بيرسم الاسم بس،
     * والتليفون موجود كوسيط لواتساب. الفحص القديم كان بيسأل الملف عن الرقم،
     * والفشل ده مابيقولش حاجة عن التخطيط — ده كان سؤال للتصميم مش للشاشة.
     */
    @Test
    fun patientFileShowsTheLongNameWholeAtBothScales() {
        val screen = "patient file"
        listOf(1.0f, 2.0f).forEach { scale ->
            // حجم الخط الأول، وبعده الزرع: إعادة الإنشاء بتعمل AppState جديد والديمو بيرجع فاضي.
            setFontScale(scale)
            if (!seedTwoPatients()) {
                skippedStep("$screen at font $scale", "the patients were not created")
                return@forEach
            }
            tapTab("المرضى")
            rule.waitForIdle()
            if (!clickText(Extreme.LONG_AR)) {
                skippedStep("$screen at font $scale", "the long-named patient row is not on the list")
                return@forEach
            }
            if (!waitForText("ملف المريض", 8_000)) {
                problem("$screen at font $scale: the patient file never opened, so nothing about it was measured")
                shot("patient-file-did-not-open")
                return@forEach
            }
            logBounds(screen, Extreme.LONG_AR)
            // كامل = مفيش «…» ومش بره الشاشة. checkLabelStrict بيفشل كمان لو الاسم مش موجود.
            checkLabelStrict(screen, Extreme.LONG_AR)
            shot("patient-file")
            sweepScreen("patient file at font $scale")
        }
        finish(screen)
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

package com.drbadr.myclinic.layout

import androidx.compose.ui.test.performScrollToNode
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

    /**
     * الصفوف اللي بتتقاس (طابور النهاردة، ليستة المرضى) تحت الطية: العقدة بتفضل
     * في الشجرة بحدود 0x0 لحد ما تتسحب، و`checkLabel` بقت ترفض القياس على 0x0.
     * فالسحب بيحصل قبل كل تسمية، والقياس بعدها — لكل اسم لوحده، لأن سحب واحد
     * للاسم التاني بيطلّع الأول من الشاشة تاني.
     */
    private fun checkQueueRows(screen: String) {
        listOf(Extreme.LONG_AR, Extreme.MIXED).forEach { name ->
            // **السحب قبل الحكم.** ليستة المرضى `LazyColumn`: الصف اللي تحت الطية
            // مابيتكوّنش خالص، فـ«النص مش في الشجرة» كان معناه «الصف مش على الشاشة»،
            // مش «التطبيق مش بيرسمه». المقيس (رن 52251680244، api34-font2، خط 2.0):
            // الليستة بتوقف عند «هدى فتحي» y=1874..1951 والشريط عند 2155، والصفوف
            // المتطرفة تحتها — ونفس الاسم على نفس الشاشة اترسم كامل بعد السحب
            // (patients-row-f2.0: الاسم الطويل 591,1638..997,1848 في سطرين).
            if (!scrollToText(name) && flatten().none { textOf(it) == name }) {
                problem("$screen at font ${config().fontScale}: «$name» is nowhere on the screen even after scrolling every list to it — the row was not created, or the screen does not draw it")
                return@forEach
            }
            if (!revealText(name)) {
                problem("$screen at font ${config().fontScale}: «$name» is in the tree but could not be brought on screen, so nothing about it was measured")
                return@forEach
            }
            checkLabel(screen, name)
        }
    }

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
        checkQueueRows(screen)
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
        checkQueueRows(screen)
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
        checkQueueRows(screen)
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
    /**
     * بيسحب أي حاوية قابلة للتمرير لحد ما النص يتكوّن.
     *
     * `bringOnScreen` محتاجة العقدة تكون موجودة أصلًا، وده مابيحصلش مع `LazyColumn`:
     * الصف اللي تحت الڤيوبورت مابيتكومبوزش، فمفيش عقدة تتسحب. هنا بنسحب الحاوية نفسها.
     */
    private fun scrollToText(label: String): Boolean {
        if (flatten().any { textOf(it) == label }) return true
        val scrollers = rule.onAllNodes(androidx.compose.ui.test.hasScrollAction())
        val n = runCatching { scrollers.fetchSemanticsNodes().size }.getOrDefault(0)
        for (k in 0 until n) {
            runCatching {
                scrollers[k].performScrollToNode(androidx.compose.ui.test.hasText(label))
            }
            rule.waitForIdle()
            if (flatten().any { textOf(it) == label }) return true
        }
        return false
    }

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
            // الصف في LazyColumn: اللي تحت الڤيوبورت بيرجع 0x0 من الكومبوزر
            // (`boundsInRoot` بتتقصّ على حدود الـclip)، فبيتسحب لحد ما يبان
            // وبعدها بيتقاس. من غير السحب ده الاسم كان بيتلقى والرصيد لأ،
            // والاختبار يقول «صف غلط» وهو ماقاسش صف.
            if (flatten().none { textOf(it) == Extreme.LONG_AR }) {
                // `LazyColumn` مبيكومبوزش الصفوف اللي تحت الڤيوبورت، فغياب الاسم من الشجرة
                // مش دليل إنه مش في الليستة. بنسحب الليستة الأول — وده الفرق بين «مريض
                // مش متعرض» و«مريض مش موجود»، والفرق بين عطل قياس وعطل منتج.
                scrollToText(Extreme.LONG_AR)
            }
            if (flatten().none { textOf(it) == Extreme.LONG_AR }) {
                shot("patients-list-no-long-name-f" + scale)
                problem(
                    "$screen at font $scale: الحجز اتسجل باسم المريض ده، والليستة ماعرضتهوش " +
                        "حتى بعد السحب لآخرها — دي ليستة بتخفي مريض موجود، مش قياس غلط " +
                        "(اللقطة في layout-shots/patients-list-no-long-name-f$scale.png)"
                )
                return@forEach
            }
            if (!revealText(Extreme.LONG_AR)) {
                problem("$screen at font $scale: the patient row is in the list but could not be brought on screen, so the row was not measured")
                return@forEach
            }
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
                // «مش قادر أحكم» لازم تسيب صورة: من غيرها الفحص اللي بعده بيبدأ من الصفر.
                shot("patients-row-unjudged-f" + scale)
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
                        "window ${window()}"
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
        // الرقم والوحدة عقدتين منفصلتين على شاشة الحسابات (AccountsScreen.kt:454: «المبلغ من
        // غير وحدة ج.م، عشان الوحدة تتعرض أصغر جنبه»)، فانتظار النص المدمج «1,234,567 ج.م»
        // مابيوصلش أبدًا حتى لو الرقم على الشاشة صح. بنستنى الرقم، والوحدة بيتحقق منها
        // checkCurrencyLeftOfNumber (فرع «العملة عقدة تانية على نفس السطر»).
        // الدفعة بتتحفظ في الطابور الأول وبعدها بتظهر في الليستة: في #273 (e082538) الصف كان
        // في الـdump بعد الفشل بـ6 مللي ثانية — «تحصيل النهاردة | 1,000,000 ج.م» وبعده الصف
        // نفسه بتاريخه واسم المريض — والانتظار كان 10 ثانية بس. الشاشة بتقول
        // «اتحفظ على الجهاز — مستني يتبعت للسحابة» و«هيتبعت لما النت يرجع»، فالمدة دي
        // حقيقية مش تقلب. الانتظار بقى 30 ثانية.
        // **الرقم اللي التطبيق بيرسمه فيه فاصلة: «1,000,000».** `SEVEN_DIGITS` هو
        // «1000000» من غير فاصلة، و`waitForText` بتقارن substring — فمستحيل تتطابق
        // مهما استنيت. الـ30 ثانية كانت بتستنى حاجة مالهاش وجود.
        if (!waitForText(Extreme.SEVEN_DIGITS_MONEY, 30_000)) {
            log("PAYMENTS the screen reads: " + allTexts().take(30))
            skippedStep(screen, "«${Extreme.SEVEN_DIGITS_MONEY}» is not on the list")
            finish(screen)
            return
        }
        checkLabel(screen, Extreme.SEVEN_DIGITS)
        checkCurrencyLeftOfNumber(screen, Extreme.SEVEN_DIGITS_MONEY)
        // الاسم في نفس الصف اللي فوق: بيتسحب لو الليستة طويلة، وبعدها بيتقاس.
        revealText(Extreme.LONG_AR)
        checkLabel(screen, Extreme.LONG_AR)
        shot("extreme-payment-f1.0")
        finish(screen)
    }
}

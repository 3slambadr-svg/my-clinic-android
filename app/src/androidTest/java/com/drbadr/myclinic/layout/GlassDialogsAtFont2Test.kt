package com.drbadr.myclinic.layout

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.PaymentConflict
import com.drbadr.myclinic.core.PaymentConflicts
import org.junit.Test
import org.junit.runner.RunWith

/**
 * حوارات الزجاج على خط ٢.٠: مفيش نص مرسوم فوق نص، ومفيش زر برة الشاشة.
 *
 * السبب: حوار «دفعة متعارضة» على خط ٢.٠ كان بيبان فيه سطر الوقت بس من كروت المبلغين،
 * والشرح مرسوم فوقهم — والسقف اللي كان على جسم الحوار هو السبب (اتنقل على اللوح في
 * `Glass.kt`). السقف ده مش بتاع حوار التعارض لوحده: كل حوار زجاج بيعدّي من نفس البوابة،
 * فأي حوار فيه جسم طويل بيتأثر بيه.
 *
 * الفحص بيقيس حاجتين على الشاشة نفسها، مش على نيّة الكود:
 * - **التراكب**: مستطيلات النصوص اللي على الشاشة ماب تتقاطعش (الابن جوه الأب مش تراكب).
 * - **الوصول**: زرار الحوار («حفظ»، «الدفعتين صح»، «بعدين») مستطيله جوه حدود الشاشة.
 *
 * والصورة بتتاخد **قبل أي سحبة**: لو الفحص سحب الأول، الصورة بتورّي نتيجة السحب مش
 * لحظة الفتح، واللي بيتحاكم عليه هو لحظة الفتح.
 */
@RunWith(AndroidJUnit4::class)
class GlassDialogsAtFont2Test : LayoutTestBase() {

    private data class Txt(val text: String, val rect: Rect)

    private fun textsOnScreen(): List<Txt> = flatten().mapNotNull { n ->
        val t = textOf(n).trim()
        if (t.isEmpty()) return@mapNotNull null
        val r = runCatching { n.boundsInRoot }.getOrNull() ?: return@mapNotNull null
        if (r.width <= 1f || r.height <= 1f) null else Txt(t, r)
    }

    /**
     * نصوص **جوه طبقة الحوار** بس.
     *
     * الحوار نافذة تانية، والشاشة اللي وراه لسه مرسومة وليها حدودها. مقارنة الاتنين
     * مع بعض بتطلع «تراكب» لكل حاجة في الحوار — وده اللي حصل على `2546c84`: كل
     * الأزواج كانت بين طبقة الحوار والشاشة اللي وراها («ملف المريض» × «200 ج.م»).
     * الفحص بيقف على الجذر اللي فيه مرساة الحوار.
     */
    private fun textsInDialog(anchorTag: String): List<Txt> {
        val anchor = rule.onAllNodesWithTag(anchorTag).fetchSemanticsNodes().firstOrNull()
            ?: return emptyList()
        val out = mutableListOf<Txt>()
        fun walk(n: SemanticsNode) {
            val t = textOf(n).trim()
            val r = runCatching { n.boundsInRoot }.getOrNull()
            if (t.isNotEmpty() && r != null && r.width > 1f && r.height > 1f) out.add(Txt(t, r))
            n.children.forEach { walk(it) }
        }
        // **لأعلى الأب، مش `anchor.root`.** `root` بترجع `RootForTest` (مش عقدة)،
        // وكومبايل الرن ٥٢٤٤١٨٣٤٦٧٦ وقع عليها بالنص:
        // `Argument type mismatch: actual type is 'RootForTest?', but 'SemanticsNode' was expected`.
        var top = anchor
        while (top.parent != null) top = top.parent!!
        walk(top)
        return out
    }

    private fun contains(outer: Rect, inner: Rect): Boolean =
        outer.left <= inner.left + 1f && outer.top <= inner.top + 1f &&
            outer.right >= inner.right - 1f && outer.bottom >= inner.bottom - 1f

    /**
     * تراكب = مستطيلين بيتقاطعوا، ومحدش فيهم جوه التاني، والنصين مختلفين.
     *
     * الابن جوه الأب مش تراكب: عقدة قابلة للدوس بتشيل نص ابنها في نفس المكان، وده
     * الشكل الطبيعي للشجرة مش عيب على الشاشة.
     */
    private fun checkNoOverlap(what: String, anchorTag: String? = null) {
        val nodes = if (anchorTag == null) textsOnScreen() else textsInDialog(anchorTag)
        val bad = mutableListOf<String>()
        for (i in nodes.indices) for (j in i + 1 until nodes.size) {
            val a = nodes[i]
            val b = nodes[j]
            if (a.text == b.text) continue
            val cut = a.rect.intersect(b.rect)
            if (cut.width <= 2f || cut.height <= 2f) continue
            if (contains(a.rect, b.rect) || contains(b.rect, a.rect)) continue
            bad.add("«${a.text.take(22)}» × «${b.text.take(22)}»")
        }
        if (bad.isNotEmpty()) {
            problem("$what: نص مرسوم فوق نص — " + bad.take(5).joinToString(" · "))
        } else {
            log("$what: ${nodes.size} نص على الشاشة، مفيش تراكب")
        }
    }

    private fun checkReachable(what: String, label: String) {
        val win = windowPxOrFail(what) ?: return
        val n = textsOnScreen().firstOrNull { it.text == label }
            ?: textsOnScreen().firstOrNull { it.text.contains(label) }
            ?: run {
                problem("$what: «$label» مش على الشاشة — الحوار مافتحش أو الزر مش موجود، فمفيش حكم")
                return
            }
        val r = n.rect
        if (r.top < -1f || r.bottom > win.second + 1f || r.left < -1f || r.right > win.first + 1f) {
            problem(
                "$what: «$label» برة الشاشة — " +
                    "(${r.left.toInt()},${r.top.toInt()} → ${r.right.toInt()},${r.bottom.toInt()}) " +
                    "والشاشة ${win.first}x${win.second}"
            )
        } else {
            log("$what: «$label» جوه الشاشة — (${r.left.toInt()},${r.top.toInt()} → ${r.right.toInt()},${r.bottom.toInt()})")
        }
    }

    /**
     * مستطيل الزر مش صفر.
     *
     * الرن `52434867170` طبع «حفظ» جوه حوار تعديل الفلوس بـ`Rect.fromLTRB(0,0,0,0)`:
     * الحوار مفتوح ومحتواه مش متعمله layout، فالدوسة مابتوصلش والحفظ بيضيع. المستطيل
     * الصفري هو الفحص اللي بيمسك ده — «النص موجود» مش كفاية.
     */
    private fun checkLaidOut(what: String, label: String) {
        val nodes = rule.onAllNodesWithText(label).fetchSemanticsNodes()
        if (nodes.isEmpty()) {
            problem("$what: «$label» مش موجود — الحوار مافتحش، فمفيش حاجة تتقاس")
            return
        }
        val r = nodes.first().boundsInRoot
        log("$what: «$label» rect=(${r.left.toInt()},${r.top.toInt()} → ${r.right.toInt()},${r.bottom.toInt()})")
        if (r.width <= 1f || r.height <= 1f) {
            problem(
                "$what: «$label» مستطيله ${r.width.toInt()}x${r.height.toInt()} — " +
                    "الحوار مفتوح ومحتواه مش متعمله layout، فالدوسة مابتوصلش"
            )
        }
    }

    private fun moneyDialog(scale: Float) {
        val what = "حوار تعديل الفلوس على خط $scale"
        if (!setFontScale(scale)) {
            finish("$what (اتخطى: مقاس الخط ماتغيرش)")
            return
        }
        // **نفس الدوسات اللي في `EditMoneySaveTest` بالحرف.** النسخة اللي كانت هنا
        // بتفتح الملف بـ`clickText` وبعدين تستنى «حفظ» كنص، والرن ٥٢٤٤٣٨٣٧١٠٤ طلع
        // «الحوار مافتحش» — وفي نفس اللانة `EditMoneySaveTest` حفظ السعر والخصم وطلع
        // الإيصال، يعني الحوار بيفتح. الفرق كان في المسار مش في التطبيق.
        waitForHome()
        if (!tapTab("المرضى")) {
            problem("$what: تاب «المرضى» ماتداسش")
            restoreDevice()
            finish(what)
            return
        }
        runCatching {
            rule.onAllNodesWithText("أحمد محمود").onFirst().performScrollTo().performClick()
        }.onFailure { log("$what: الدوس على «أحمد محمود» فشل (${it.message})") }
        rule.waitForIdle()
        val tapped = runCatching {
            rule.onAllNodesWithText("تعديل الفلوس").onFirst().performScrollTo().performClick()
        }
        if (tapped.isFailure) {
            problem("$what: «تعديل الفلوس» ماتداسش (${tapped.exceptionOrNull()?.message})")
            restoreDevice()
            finish(what)
            return
        }
        if (waitForTag("money_save")) {
            shot("money-dialog-font$scale")
            checkLaidOut(what, "حفظ")
            checkNoOverlap(what, "money_save")
        } else {
            problem("$what: حوار تعديل الفلوس مافتحش (مفيش money_save)")
        }
        restoreDevice()
        finish(what)
    }

    @Test
    fun theMoneyDialogAtFont1() = moneyDialog(1.0f)

    @Test
    fun theMoneyDialogAtFont2() = moneyDialog(2.0f)

    private fun openExpenses(what: String): Boolean {
        waitForHome()
        // **التاب الأول، والدرج بديل.** على `2546c84` الفحص كله وقع عند «الدرج
        // مافتحش» قبل الحوار خالص — يعني قاس شاشة مش موجودة. «المصروفات» تاب في
        // الشريط السفلي على المقاس الصغير، فالدوس عليه أضمن من فتح الدرج.
        if (!tapTab("المصروفات")) {
            if (!openDrawer()) {
                problem("$what: مفيش تاب «المصروفات» والدرج مافتحش — مفيش شاشة تتقاس")
                return false
            }
            if (!tapDrawerRow("المصروفات")) {
                problem("$what: «المصروفات» مش في الدرج")
                return false
            }
        }
        if (!waitForText("+ مصروف جديد")) {
            problem("$what: شاشة المصروفات مافتحتش (مفيش «+ مصروف جديد»)")
            return false
        }
        return true
    }

    private fun expenseDialog(scale: Float) {
        val what = "حوار المصروف على خط $scale"
        if (!setFontScale(scale)) {
            finish("$what (اتخطى: مقاس الخط ماتغيرش)")
            return
        }
        if (openExpenses(what)) {
            if (clickText("+ مصروف جديد")) {
                if (waitForText("حفظ")) {
                    // الصورة الأولى: لحظة الفتح، قبل أي سحبة.
                    shot("expense-dialog-font${scale}")
                    checkNoOverlap(what, "money_save")
                    checkReachable(what, "حفظ")
                } else {
                    problem("$what: «حفظ» مظهرش — الحوار مافتحش")
                }
            } else {
                problem("$what: «+ مصروف جديد» ماتداسش")
            }
        }
        restoreDevice()
        finish(what)
    }

    @Test
    fun theExpenseDialogAtFont1() = expenseDialog(1.0f)

    @Test
    fun theExpenseDialogAtFont2() = expenseDialog(2.0f)

    @Test
    fun theExpenseDialogAtFont13() = expenseDialog(1.3f)

    /**
     * حوار التعارض: بيزرع تعارض حقيقي للمريض `p1` («أحمد محمود») ويفتح ملفه من التطبيق.
     *
     * مفيش route ولا زرار: `PatientScreen` بيقرا السجل المحلي ويرسم الحوار لوحده، فالفحص
     * بيمشي زي الدكتور بالظبط — المرضى، المريض، الحوار.
     */
    private fun conflictDialog(scale: Float) {
        val what = "حوار التعارض على خط $scale"
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        PaymentConflicts.clear(ctx)
        val now = System.currentTimeMillis()
        PaymentConflicts.add(
            ctx,
            PaymentConflict(
                conflictDocId = "pay1-conflict-$now",
                paymentId = "pay1",
                patientId = "p1",
                patientName = "أحمد محمود",
                bookingId = "",
                visitId = "v1",
                amountA = 20_000L,
                byA = "منى (مساعد)",
                atA = now - 3_600_000L,
                amountB = 30_000L,
                byB = "د. محمود",
                atB = now,
                bookingLabel = ""
            )
        )
        if (!setFontScale(scale)) {
            PaymentConflicts.clear(ctx)
            finish("$what (اتخطى: مقاس الخط ماتغيرش)")
            return
        }
        waitForHome()
        if (tapTab("المرضى")) {
            if (clickText("أحمد محمود")) {
                if (waitForTag("conflict.both")) {
                    // الصورة قبل أي سحبة: الحكم على لحظة الفتح.
                    shot("conflict-dialog-font$scale")
                    checkNoOverlap(what, "conflict.both")
                    checkReachable(what, "الدفعتين صح")
                    checkReachable(what, "احتفظ بالأول")
                    checkReachable(what, "احتفظ بالتاني")
                    checkReachable(what, "بعدين")
                } else {
                    problem("$what: الحوار مافتحش (مفيش conflict.both) — مفيش حاجة تتقاس")
                }
            } else {
                problem("$what: «أحمد محمود» مش في ليستة المرضى")
            }
        } else {
            problem("$what: تاب «المرضى» ماتداسش")
        }
        PaymentConflicts.clear(ctx)
        restoreDevice()
        finish(what)
    }

    @Test
    fun theConflictDialogAtFont1() = conflictDialog(1.0f)

    @Test
    fun theConflictDialogAtFont2() = conflictDialog(2.0f)

    @Test
    fun theNewPatientDialogAtFont2() {
        val what = "حوار المريض الجديد على خط ٢.٠"
        if (!setFontScale(2.0f)) {
            finish("$what (اتخطى: مقاس الخط ماتغيرش)")
            return
        }
        waitForHome()
        if (clickText("مريض جديد")) {
            if (waitForTag("new_patient_name")) {
                shot("patient-dialog-font2")
                checkNoOverlap(what, "new_patient_name")
                checkReachable(what, "حفظ")
            } else {
                problem("$what: الحوار مافتحش (مفيش خانة الاسم)")
            }
        } else {
            problem("$what: «مريض جديد» مش على الرئيسية")
        }
        restoreDevice()
        finish(what)
    }
}

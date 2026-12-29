package com.drbadr.myclinic.layout

import androidx.compose.ui.geometry.Rect
import androidx.test.ext.junit.runners.AndroidJUnit4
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

    /**
     * نص على الشاشة، ومعه رقم النافذة اللي اتقاس فيها.
     *
     * `boundsInRoot` إحداثياته على جذر نافذته، مش على الشاشة: عقدة في نافذة الحوار
     * رقمها يبدأ من حال الحوار. مقارنة عقدة من الحوار بعقدة من الشاشة اللي وراه
     * بتقارن مكانين مختلفين، والحوار مغطّي الشاشة — وده اللي بيطلّع «نص مرسوم فوق
     * نص» على خط 1.3 في حوار المصروف: «+ مصروف جديد» اللي على الشاشة × شريحة النوع
     * اللي في الحوار، و«خامات ومستلزمات» اللي في كارت الأنواع × «ملاحظات» في الحوار.
     */
    private data class Txt(val text: String, val rect: Rect, val root: Int)

    private fun textsOnScreen(): List<Txt> = flattenPerRoot().flatMapIndexed { root, group ->
        group.mapNotNull { n ->
            val t = textOf(n).trim()
            if (t.isEmpty()) return@mapNotNull null
            val r = runCatching { n.boundsInRoot }.getOrNull() ?: return@mapNotNull null
            if (r.width <= 1f || r.height <= 1f) null else Txt(t, r, root)
        }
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
    private fun checkNoOverlap(what: String) {
        val nodes = textsOnScreen()
        val bad = mutableListOf<String>()
        for (i in nodes.indices) for (j in i + 1 until nodes.size) {
            val a = nodes[i]
            val b = nodes[j]
            if (a.text == b.text) continue
            // نافذتين مختلفتين = إحداثيين مختلفين. الحوار فوق الشاشة، ومش تراكب.
            if (a.root != b.root) continue
            val cut = a.rect.intersect(b.rect)
            if (cut.width <= 2f || cut.height <= 2f) continue
            if (contains(a.rect, b.rect) || contains(b.rect, a.rect)) continue
            bad.add("«${a.text.take(22)}» × «${b.text.take(22)}»")
        }
        if (bad.isNotEmpty()) {
            problem("$what: نص مرسوم فوق نص — " + bad.take(5).joinToString(" · "))
        } else {
            log("$what: ${nodes.size} نص على الشاشة في ${roots().size} نافذة، مفيش تراكب")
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

    private fun openExpenses(what: String): Boolean {
        waitForHome()
        if (!openDrawer()) {
            problem("$what: الدرج مافتحش — مفيش شاشة مصروفات تتقاس")
            return false
        }
        if (!tapDrawerRow("المصروفات")) {
            problem("$what: «المصروفات» مش في الدرج")
            return false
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
                    checkNoOverlap(what)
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
                checkNoOverlap(what)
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

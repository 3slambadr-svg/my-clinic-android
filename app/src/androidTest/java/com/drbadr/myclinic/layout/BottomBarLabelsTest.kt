package com.drbadr.myclinic.layout

import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * البار السفلي: الكلمات الخمسة اللي الدكتور بيقراها.
 *
 * الحاجة اللي الملف ده موجود عشانها: التشغيل ٨٩ طلع «LAYOUTCHECK PASS every bottom
 * tab at font 2.0» وفي نفس اللوج «الرئيسية» و«الحجوزات» مقطوعين عند ٢.٠. التقطيع
 * كان بيتسجل في اللوج ومش بيتأكّد، فالشاشة بقت خضرا وهي مقطوعة. السويت الأخضر على
 * البار مكانش بيثبت حاجة، وده العيب اللي الملف ده بيقفله.
 *
 * والأرقام اللي تحت مش مخترعة: دي عرض التسميات الخمسة على pixel5 عند ١.٠، مقاسة
 * من الـsidecar في التشغيل ٨٩. الخمسة لازم يفضلوا زي ما هم بالظبط — أي إصلاح
 * بيغيّر رقم منهم بيبقى إصلاح غلط حتى لو المقطوع اتصلّح.
 */
@RunWith(AndroidJUnit4::class)
class BottomBarLabelsTest : LayoutTestBase() {

    private val tabs = listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد")

    /** الشاشة اللي اتقاست عليها الأرقام: 393x777dp (pixel5). */
    private val baselineScreen = "393x777dp"

    /** عرض كل تسمية عند ١.٠ زي ما اتقاس في التشغيل ٨٩ على pixel5. */
    private val baseline = linkedMapOf(
        "الرئيسية" to 95,
        "الحجوزات" to 108,
        "المرضى" to 82,
        "التقارير" to 77,
        "المزيد" to 61
    )

    /**
     * تسميات البار هي أوطى حاجة على الشاشة بنفس النص.
     *
     * الأول كنت بفلتر بـ`top >= 0.86 * window`، وده فشل على 384x592: البار كان
     * موجود والتسميات موجودة، والفلتر شالهم كلهم فطلعوا «مش على الشاشة» — لوكيتور
     * مش بيلاقي حاجة، وده نفس العيب اللي بنشتكي منه في مكان تاني. الأوطى بالنص
     * مش محتاج أي حساب ارتفاع.
     */
    private fun tabLabelHits(label: String) = barLabelNodes(label)

    @Test
    fun theFiveLabelsAtFontOneAreTheOnesWeMeasured() {
        setFontScale(1.0f)
        // بعد تغيير مقياس الخط (و`recreate`) الشجرة بتبدأ فاضية وبتترسم بعدها: القياس
        // بيستنى سكونها، مش ٤٠٠ms. على جهاز بيفتح شاشته في ٢٧ ثانية الرقم ده تخمين.
        settleScreen("five labels at font 1.0")
        val comparable = screenDp() == baselineScreen
        var compared = 0
        tabs.forEach { label ->
            val hits = tabLabelHits(label)
            if (hits.isEmpty()) {
                problem("bar at ${screenDp()} font 1.0: «$label» is nowhere in the bottom bar")
                return@forEach
            }
            val n = hits.first()
            val w = n.boundsInRoot.width.toInt()
            val h = n.boundsInRoot.height.toInt()
            log("BARWIDTH font=1.0 ${screenDp()} «$label» w=$w h=$h expected=${baseline[label]}")
            // الأرقام دي متقاسة على pixel5 (393x777dp). على شاشة تانية العرض بيختلف لسبب
            // مش عيب، فبنطبع الرقم وبنقول بصوت عالي إن المقارنة ماحصلتش على اللانة دي —
            // بدل ما كل تسمية تعمل تخطي لوحدها واللانة تفضل «PASS» من غير ما حد ياخد باله.
            if (!comparable) return@forEach
            compared++
            if (w != baseline[label]) {
                problem(
                    "bar at ${screenDp()} font 1.0: «$label» is ${w}px wide, and it measured " +
                        "${baseline[label]}px in run 89 — a fix that moves a 1.0 width is the wrong fix"
                )
            }
        }
        if (!comparable) {
            skippedStep(
                "the font-1.0 width comparison on the whole bar",
                "the baseline was measured on $baselineScreen and this lane is ${screenDp()}; " +
                    "the five widths are printed above but none of them was compared",
                required = false
            )
        } else {
            log("BARWIDTH compared $compared of ${tabs.size} labels against the $baselineScreen baseline")
        }
        finish("the five bottom-bar labels at font 1.0")
    }

    /**
     * عند 2.0 كلمة واحدة (النشطة) — كاملة وجوّه الحباية — وأربع أيقونات ليها وصف.
     *
     * الفحص ده كان بيطلب الخمس كلمات على 2.0، والتطبيق بيرسم واحدة بالتصميم
     * (Shell.kt: `degraded`). «المزيد» كانت بتطلع «nowhere in the bottom bar» لأن
     * التاب ده عند 2.0 أيقونة بس — الفشل كان على تصميم مقصود، ومكانش فيه أي حكم
     * على الأيقونة اللي الدكتور بيدوس عليها فعلاً. الحكم الجديد أقوى: الكلمة الوحيدة
     * كاملة وجوّه الحباية، والخمس أيقونات ليها وصف.
     */
    @Test
    fun theFiveLabelsAtFontTwoAreNotCut() {
        setFontScale(2.0f)
        settleScreen("five labels at font 2.0")
        val pill = pillBounds(tabs)
        if (pill == null) log("PILL-UNKNOWN font 2.0: no common ancestor for the five icons — window only")
        val drawn = tabs.filter { barLabelNodes(it).isNotEmpty() }
        log("BARCUT font=2.0 ${screenDp()} drawn=${drawn.size} $drawn")
        if (drawn.size != 1) {
            problem("bar at ${screenDp()} font 2.0: exactly one word is drawn at this scale; found ${drawn.size}: $drawn")
        }
        drawn.forEach { checkBarLabel(it, pill, "bar") }
        tabs.forEach { l ->
            val icon = runCatching {
                rule.onAllNodesWithContentDescription(l, useUnmergedTree = true).fetchSemanticsNodes()
            }.getOrDefault(emptyList())
            if (icon.isEmpty()) {
                problem("bar at ${screenDp()} font 2.0: «$l» has no icon a screen reader can name")
            }
        }
        finish("the bar at font 2.0: one whole word, five reachable icons")
    }

}

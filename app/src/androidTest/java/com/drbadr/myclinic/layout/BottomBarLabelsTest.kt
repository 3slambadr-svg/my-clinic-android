package com.drbadr.myclinic.layout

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
    private fun tabLabelHits(label: String) = flatten()
        .filter { textOf(it) == label }
        .sortedByDescending { it.boundsInRoot.top }

    @Test
    fun theFiveLabelsAtFontOneAreTheOnesWeMeasured() {
        setFontScale(1.0f)
        rule.waitForIdle()
        Thread.sleep(400)
        tabs.forEach { label ->
            val hits = tabLabelHits(label)
            if (hits.isEmpty()) {
                problem("bar at ${screenDp()} font 1.0: «$label» is nowhere in the bottom bar")
                return@forEach
            }
            val n = hits.first()
            val w = n.boundsInRoot.width.toInt()
            val h = n.boundsInRoot.height.toInt()
            val layout = layoutOfNode(n)
            val ellipsized = layout != null && (0 until layout.lineCount).any { layout.isLineEllipsized(it) }
            val overflowH = layout?.didOverflowHeight == true
            log(
                "BARWIDTH font=1.0 ${screenDp()} «$label» w=$w h=$h expected=${baseline[label]} " +
                    "lines=${layout?.lineCount ?: -1} ellipsized=$ellipsized overflowH=$overflowH"
            )
            // القطع عيب على أي شاشة، مش على pixel5 بس: ده الثابت اللي بيتقاس هنا.
            // قبل كده كان الاختبار بيتخطى أي شاشة مش 393x777dp، يعني الشاشة اللي
            // بتقطع (384x640 عند 1.3) كانت بتعدّي من غير ما حد يبصلها.
            if (ellipsized || overflowH) {
                problem(
                    "bar at ${screenDp()} font 1.0: «$label» is cut — a tab whose word is cut " +
                        "is a tab the doctor cannot read, on any screen"
                )
            }
            // الأرقام دي متقاسة على pixel5 (393x777dp). على شاشة تانية العرض بيختلف
            // لسبب مش عيب، فبنطبع الرقم وبنسيب مقارنة العرض للشاشة اللي اتقاس عليها.
            if (screenDp() != "393x777dp") {
                skippedStep("«$label» width baseline at font 1.0 on ${screenDp()}", "the baseline was measured on 393x777dp")
                return@forEach
            }
            if (w != baseline[label]) {
                problem(
                    "bar at ${screenDp()} font 1.0: «$label» is ${w}px wide, and it measured " +
                        "${baseline[label]}px in run 89 — a fix that moves a 1.0 width is the wrong fix"
                )
            }
        }
        finish("the five bottom-bar labels at font 1.0")
    }

    @Test
    fun theFiveLabelsAtFontTwoAreNotCut() {
        setFontScale(2.0f)
        rule.waitForIdle()
        Thread.sleep(400)
        tabs.forEach { label ->
            val hits = tabLabelHits(label)
            if (hits.isEmpty()) {
                problem("bar at ${screenDp()} font 2.0: «$label» is nowhere in the bottom bar")
                return@forEach
            }
            val n = hits.first()
            val b = n.boundsInRoot
            val layout = layoutOfNode(n)
            val ellipsized = layout != null && (0 until layout.lineCount).any { layout.isLineEllipsized(it) }
            // عرض النص مقابل القيد اللي اتحط فيه (wants)، والارتفاع كمان:
            // didOverflowHeight فضل صادق على الشجرة اللي فيها الإصلاح (صفر سطر
            // «taller» على البار) وعلى اللي مفيهاش (تسميتين) — فده اللي بيتسأل.
            val wantW = layout?.multiParagraph?.width?.toInt() ?: -1
            // `multiParagraph.width` هو قيد التخطيط مش عرض النص، فالمقارنة دي
            // مابتفيرش أبداً (size.width == القيد على أي Text متقيّد). سايبها
            // مسجّلة عشان العمى ده يبان، واللي بيحكم فعلاً هو ellipsized/overflowH.
            val overflow = layout != null && wantW > 0 && layout.size.width > wantW + 1
            val overflowH = layout?.didOverflowHeight == true
            log(
                "BARCUT font=2.0 ${screenDp()} «$label» w=${b.width.toInt()} h=${b.height.toInt()} " +
                    "box=${layout?.size?.width ?: -1}x${layout?.size?.height ?: -1} " +
                    "lines=${layout?.lineCount ?: -1} ellipsized=$ellipsized overflowW=$overflow overflowH=$overflowH wants=$wantW"
            )
            if (ellipsized || overflow || overflowH) {
                problem(
                    "bar at ${screenDp()} font 2.0: «$label» is cut — a tab whose word is cut " +
                        "is a tab the doctor cannot read"
                )
            }
        }
        finish("the five bottom-bar labels at font 2.0")
    }
}

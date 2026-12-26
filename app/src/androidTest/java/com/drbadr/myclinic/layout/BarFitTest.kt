package com.drbadr.myclinic.layout

import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * قياس البار السفلي: كل كلمة عايزة كام dp، وبتاخد كام، والأربع حلول بتوفر كام.
 *
 * مفيش حكم هنا على شكل — الأرقام هي الحكم. كل سطر بيبدأ بـ`BARFIT` وبينزل في
 * `layout-report.log`، والصورة جنبه من `shot()`.
 *
 * الأرقام مش تقديرية:
 * - «بتاخد» = `TextLayoutResult.layoutInput.constraints.maxWidth` للعقدة اللي
 *   التطبيق راسمها فعلاً، مش حساب من الكود.
 * - «عايزة» = `TextMeasurer` بنفس الـresolver بتاع خطوط التطبيق ونفس الكثافة
 *   ونفس 11sp، من غير أي قيد عرض (`softWrap = false`, `maxLines = 1`). يعني نفس
 *   الحرف اللي الدكتور شايفه، مش تخمين.
 *
 * الاختبار ده مابيغيّرش حاجة ومابيصلّحش حاجة: بيقيس ويسجّل.
 */
@RunWith(AndroidJUnit4::class)
class BarFitTest : LayoutTestBase() {

    /** الخمسة بأسمائهم الحالية على الليد، بالترتيب. */
    private val labels = listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد")

    /** نسبة تقريبية: الأيقونة 19dp + تسمية 11sp في عمود واحد، والفاصل 6+6dp. */
    private fun measureAt(scale: Float) {
        if (!setFontScale(scale)) return
        if (!waitForText("طابور النهاردة", 20_000)) {
            skippedStep("home at font $scale", "the home screen never appeared")
            return
        }
        rule.waitForIdle()
        val dens = config().densityDpi / 160f
        val fs = config().fontScale
        val d = Density(dens, fs)
        val tm = TextMeasurer(createFontFamilyResolver(rule.activity), d, LayoutDirection.Rtl)

        log("BARFIT ---- font=$fs density=${config().densityDpi} screen=${screenDp()} ----")

        var seen = 0
        labels.forEach { label ->
            val nodes = flatten().filter { textOf(it) == label }
            if (nodes.isEmpty()) {
                // عند 2.0 ممكن تكون الكلمة اتقصّت لدرجة إن نصها في الشجرة مش كامل
                log("BARFIT font=$fs label=«$label» NOT-IN-TREE")
                return@forEach
            }
            seen++
            val n = nodes.minByOrNull { it.boundsInRoot.bottom }!!
            val lay = layoutOfNode(n)
            val getsPx = lay?.layoutInput?.constraints?.maxWidth ?: -1
            val ellipsized = lay?.isLineEllipsized(0) ?: false
            val overflowW = lay?.didOverflowWidth ?: false
            val needsBold = tm.measure(
                AnnotatedString(label),
                TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                maxLines = 1, softWrap = false
            ).size.width
            val needsNormal = tm.measure(
                AnnotatedString(label),
                TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Normal),
                maxLines = 1, softWrap = false
            ).size.width
            log(
                "BARFIT font=$fs label=«$label» " +
                    "gets=${fmt(getsPx / dens)}dp nodeW=${fmt(n.boundsInRoot.width / dens)}dp " +
                    "needsBold=${fmt(needsBold / dens)}dp needsNormal=${fmt(needsNormal / dens)}dp " +
                    "ellipsized=$ellipsized overflowW=$overflowW " +
                    "spToFit=${fmt(spToFit(getsPx, needsBold))}sp"
            )
        }
        if (seen == 0) problem("font $fs: none of the five labels was found in the tree")

        // مقاس الخلية الحقيقي: أوسع عمود تاب في الشجرة.
        val cellPx = flatten()
            .filter { textOf(it) in labels }
            .maxOfOrNull { it.boundsInRoot.width } ?: -1f
        val pillPx = cellPx * labels.size
        log(
            "BARFIT font=$fs cell~${fmt(cellPx / dens)}dp pill~${fmt(pillPx / dens)}dp " +
                "items=${labels.size}"
        )
        // الأربع حلول، بنفس الكلمات، على نفس المقاس.
        val cellDp = cellPx / dens
        log("BARFIT font=$fs A_selectedOnly: the active word still gets ${fmt(cellDp)}dp — " +
            "fits only if needs<=gets above")
        log("BARFIT font=$fs B_lessPadding: bar padding 6+6dp over 5 items buys " +
            "${fmt(12f / labels.size)}dp per item -> ${fmt(cellDp + 12f / labels.size)}dp")
        log("BARFIT font=$fs D_fourTabs: cell ${fmt(cellDp * labels.size / 4f)}dp " +
            "(+${fmt(cellDp * labels.size / 4f - cellDp)}dp per item), one destination leaves the bar")
        shot("barfit")
    }

    /** أكبر حجم خط (sp) بيدخل في العرض ده، بنسبة الخط الحالي. */
    private fun spToFit(getsPx: Int, needsBoldPx: Int): Float {
        if (getsPx <= 0 || needsBoldPx <= 0) return -1f
        return 11f * (getsPx.toFloat() / needsBoldPx.toFloat())
    }

    private fun fmt(v: Float): String = String.format(java.util.Locale.US, "%.1f", v)

    @Test
    fun theFiveLabelsAtOne() {
        measureAt(1.0f)
        finish("bar fit, font 1.0")
    }

    @Test
    fun theFiveLabelsAtOnePointThree() {
        measureAt(1.3f)
        finish("bar fit, font 1.3")
    }

    @Test
    fun theFiveLabelsAtTwo() {
        measureAt(2.0f)
        finish("bar fit, font 2.0")
    }

    // ---------------------------------------------------------------- الحراسة
    // E: عند 1.0 و1.3 الشريط لازم يفضل زي ما هو بالحرف — الخمس كلمات موجودة ومفيش
    // واحدة مقصوصة. ده الحارس اللي بيخلّي «ماتأثرش على التجربة» صحيح بعد ما كلنا نمشي.

    private fun barIsWholeAt(scale: Float) {
        if (!setFontScale(scale)) {
            finish("bar whole, font $scale")
            return
        }
        if (!waitForText("طابور النهاردة", 20_000)) {
            skippedStep("home at font $scale", "the home screen never appeared")
            finish("bar whole, font $scale")
            return
        }
        rule.waitForIdle()
        labels.forEach { label ->
            val nodes = flatten().filter { textOf(it) == label }
            if (nodes.isEmpty()) {
                problem("font $scale: «$label» is not in the bar at all")
                return@forEach
            }
            val n = nodes.minByOrNull { it.boundsInRoot.bottom }!!
            clipped(n)?.let { problem("font $scale: «$label» is cut — $it") }
        }
        finish("bar whole, font $scale")
    }

    @Test
    fun theBarIsWholeAtOne() = barIsWholeAt(1.0f)

    @Test
    fun theBarIsWholeAtOnePointThree() = barIsWholeAt(1.3f)

    /** 2.0: كلمة واحدة بس اللي بتترسم (النشط)، ومش مقصوصة، والأربعة أيقونات لسه بتوصل. */
    @Test
    fun onlyTheActiveTabCarriesItsWordAtTwo() {
        if (!setFontScale(2.0f)) {
            finish("active label only, font 2.0")
            return
        }
        if (!waitForText("طابور النهاردة", 20_000)) {
            skippedStep("home at font 2.0", "the home screen never appeared")
            finish("active label only, font 2.0")
            return
        }
        rule.waitForIdle()
        val present = labels.filter { l -> flatten().any { textOf(it) == l } }
        if (present.size != 1) {
            problem("at 2.0 exactly one label must be drawn; found ${present.size}: $present")
        } else {
            val n = flatten().first { textOf(it) == present[0] }
            clipped(n)?.let { problem("the active word «${present[0]}» is still cut: $it") }
        }
        // «المزيد» أيقونة بس عند 2.0 — ولازم تفضل بتفتح ليستة الشاشات.
        val more = rule.onAllNodesWithContentDescription("المزيد").fetchSemanticsNodes()
        if (more.isEmpty()) {
            problem("at 2.0 «المزيد» has no icon with a content description, so a screen reader cannot reach it")
        } else {
            rule.onAllNodesWithContentDescription("المزيد")[0].performClick()
            rule.waitForIdle()
            if (!waitForText("اقفل الآن", 6_000)) {
                problem("tapping the «المزيد» icon at 2.0 did not open the screens list")
            }
        }
        finish("active label only, font 2.0")
    }
}

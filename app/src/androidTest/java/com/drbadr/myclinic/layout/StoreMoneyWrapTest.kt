package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.ui.StoreMoneyBlock
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * «كان عليا / دفعت / يتبقى» على شاشة صغيرة بخط 2.0 — الرقم اللي بيفتح الشاشة عشانه.
 *
 * `StoreMoneyBlock` كان `Row` بتلات خلايا بعرضهم الطبيعي و٢٨dp فواصل. على كارت
 * عرضه الداخلي ~٣٣٠dp وبخط 2.0 الخلية الواحدة بتعدّي ١٤٠dp، فالتالتة كانت بتاخد
 * الفتات: عمود بعرض كام نقطة، الرقم بيتكتب حرف في كل سطر ويتقصّ. والتالتة هي
 * «يتبقى» بالظبط.
 *
 * الفحص بيقيس الرسم نفسه مش الكود: بيعرض البلوك في صندوق ٣٣٠dp بخط 2.0 وبيسأل
 * `TextLayoutResult` بتاع كل نص — عدد السطور وتجاوز العرض — وبعدّ السطور لازم
 * تبقى ١ لكل رقم، وكل نص جوه الصندوق. ده مش اختبار وحدة: ده قياس على جهاز
 * بخط النظام الحقيقي.
 *
 * **الصورة بتتاخد قبل أول حكم** (كانت بعد الـassertions، فكانت عمرها ما اتكتبت)،
 * وكل نص بيطبع أرقامه قبل ما يتحكم عليه، في `layout-report.log` كمان.
 */
@RunWith(AndroidJUnit4::class)
class StoreMoneyWrapTest {

    @get:Rule
    val rule = createComposeRule()

    private val opening = 1200.0
    private val paid = 300.0
    private val left = 900.0

    private fun layoutOf(n: SemanticsNode): TextLayoutResult? = runCatching {
        val action = n.config.getOrNull(SemanticsActions.GetTextLayoutResult) ?: return null
        val out = mutableListOf<TextLayoutResult>()
        action.action?.invoke(out)
        out.firstOrNull()
    }.getOrNull()

    /** الأرقام بتتطبع وب تتكتب في `layout-report.log` اللي اللينة بتقراه — قبل أي حكم. */
    private fun emit(line: String) {
        println(line)
        runCatching {
            val dir = File(
                InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
                "layout-evidence"
            )
            dir.mkdirs()
            File(dir, "layout-report.log").appendText(line + "\n")
        }
    }

    private fun deviceFontScale(): Float =
        runCatching {
            InstrumentationRegistry.getInstrumentation().targetContext.resources.configuration.fontScale
        }.getOrDefault(-1f)

    private fun assertWhole(text: String, maxWidthPx: Float) {
        val fontScale = rule.density.fontScale
        val deviceFont = deviceFontScale()
        val nodes = rule.onAllNodesWithText(text, substring = false).fetchSemanticsNodes()
        if (nodes.isEmpty()) {
            emit("WRAP money text=«$text» NODES=0 fontScale=$fontScale deviceFontScale=$deviceFont maxWidthPx=$maxWidthPx")
        }
        nodes.forEachIndexed { i, n ->
            val b = n.boundsInRoot
            val l = layoutOf(n)
            // الفلاج ضد المرسوم: `didOverflowWidth` بيقول «النص أوسع من القيد»، و
            // `hasVisualOverflow` بيقول «فيه حاجة اتقصّت فعلاً في الرسم». لو الأول true
            // والتاني false، يبقى الفلاج بيتكلم عن قياس سابق مش عن المرسوم.
            val flagVsDraw = if (l != null && l.didOverflowWidth && !l.hasVisualOverflow) {
                "FLAG-DISAGREES-THE-DRAW"
            } else {
                "-"
            }
            emit(
                "WRAP money text=«$text» node=${i + 1}/${nodes.size} fontScale=$fontScale " +
                    "deviceFontScale=$deviceFont maxWidthPx=$maxWidthPx " +
                    "bounds=${b.left},${b.top}..${b.right},${b.bottom} (${b.width}x${b.height}) " +
                    "lineCount=${l?.lineCount ?: -1} didOverflowWidth=${l?.didOverflowWidth} " +
                    "hasVisualOverflow=${l?.hasVisualOverflow} " +
                    "flagVSDraw=$flagVsDraw " +
                    "didOverflowHeight=${l?.didOverflowHeight} " +
                    "textW=${l?.size?.width ?: -1} textH=${l?.size?.height ?: -1} " +
                    "constraintMaxW=${l?.layoutInput?.constraints?.maxWidth ?: -1}"
            )
        }
        assertTrue("«$text» مش على الشاشة أصلاً (maxWidthPx=$maxWidthPx fontScale=$fontScale)", nodes.isNotEmpty())
        nodes.forEach { n ->
            val b = n.boundsInRoot
            assertTrue(
                "«$text» مساحته ${b.width}x${b.height} — مش مرسوم " +
                    "(bounds=${b.left},${b.top}..${b.right},${b.bottom} fontScale=$fontScale)",
                b.width > 1f && b.height > 1f
            )
            assertTrue(
                "«$text» خارج صندوق الكارت: right=${b.right} > $maxWidthPx " +
                    "(bounds=${b.left},${b.top}..${b.right},${b.bottom} fontScale=$fontScale deviceFontScale=$deviceFont)",
                b.right <= maxWidthPx + 1f
            )
            val l = layoutOf(n)
            if (l == null) {
                assertTrue("«$text» مفيش له text layout — مش مقيس (bounds=${b.width}x${b.height})", false)
                return@forEach
            }
            assertTrue(
                "«$text» اتكتب في ${l.lineCount} سطر جوه خلية ضيقة — الرقم اتقصّ " +
                    "(fontScale=$fontScale deviceFontScale=$deviceFont, bounds=${b.left},${b.top}..${b.right},${b.bottom}, " +
                    "maxWidthPx=$maxWidthPx, textW=${l.size.width}, constraintMaxW=${l.layoutInput.constraints.maxWidth}, " +
                    "didOverflowWidth=${l.didOverflowWidth})",
                l.lineCount == 1
            )
            assertTrue(
                "«$text» تجاوز عرض خليته " +
                    "(didOverflowWidth=${l.didOverflowWidth}, lineCount=${l.lineCount}, textW=${l.size.width}, " +
                    "constraintMaxW=${l.layoutInput.constraints.maxWidth}, maxWidthPx=$maxWidthPx, " +
                    "bounds=${b.left},${b.top}..${b.right},${b.bottom}, fontScale=$fontScale, deviceFontScale=$deviceFont)",
                !l.didOverflowWidth
            )
        }
    }

    private fun frame(name: String) {
        runCatching {
            rule.waitForIdle()
            Thread.sleep(350)
            // `?: return` already proved it is not null; the declared type was the nullable one,
            // so the compress below was a nullable call and the gate stopped on it.
            val bmp: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
                ?: return
            val dir = File(
                InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
                "layout-evidence/layout-shots"
            )
            dir.mkdirs()
            FileOutputStream(File(dir, name + ".png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            emit("SHOT money name=$name file=${File(dir, name + ".png").absolutePath}")
        }.onFailure { emit("SHOT-FAILED money name=$name ${it.message}") }
    }

    @Test
    fun theThreeMoneyCellsAreWholeAtFontScale2() {
        rule.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
                MaterialTheme {
                    Box(Modifier.width(330.dp)) {
                        StoreMoneyBlock(opening = opening, paid = paid, left = left)
                    }
                }
            }
        }
        rule.waitForIdle()
        val maxWidthPx = with(rule.density) { 330.dp.toPx() }

        // **الصورة قبل أي حكم.** قبل كده كانت بعد الـassertions، والتست بيفشل في أول
        // واحدة — فالصورة عمرها ما اتكتبت، والحكم الأحمر كان من غير دليل من الشاشة.
        frame("supplies-money-f2.0-330dp")
        emit(
            "WRAP money scene=store-money fontScale=${rule.density.fontScale} " +
                "deviceFontScale=${deviceFontScale()} density=${rule.density.density} maxWidthPx=$maxWidthPx"
        )

        listOf("كان عليا", "دفعت", "يتبقى").forEach { assertWhole(it, maxWidthPx) }
        listOf(Fmt.money(opening), Fmt.money(paid), Fmt.money(left)).forEach { assertWhole(it, maxWidthPx) }
    }
}

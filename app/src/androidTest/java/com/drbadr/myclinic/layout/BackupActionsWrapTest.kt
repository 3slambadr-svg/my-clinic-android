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
import com.drbadr.myclinic.ui.settings.BackupActionsRow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * أزرار النسخ الاحتياطي بالعرض، مش حرف تحت حرف.
 *
 * اللي الدكتور بعته: «استيراد نسخة» في كارت «النسخ الاحتياطي والاسترجاع» اتكتبت
 * بالطول — حرف في كل سطر. السبب إن الصف كان `Row`: التلات أزرار على سطر واحد،
 * وأول اتنين خدوا عرضهم الطبيعي، والتالت خد اللي فاضل (عمود بعرض كام نقطة).
 *
 * الفحص بيقيس الرسم نفسه: بيعرض الصف في صندوق بعرض كارت الإعدادات (٣٣٠dp) عند خط
 * 1.0 و2.0، وبيسأل `TextLayoutResult` بتاع كل زرار — السطور لازم تبقى ١ ومفيش تجاوز.
 * قبل الإصلاح التالت بيطلع ٩-١١ سطر.
 *
 * **الصورة بتتاخد قبل أي حكم**، وكل نص بيطبع أرقامه (bounds، عدد السطور، التجاوز،
 * عرض الصندوق، ومقاس الخط الفعلي) قبل الـassert — عشان الحكم الأحمر يبقى معاه دليل
 * من الشاشة والأرقام اللي اتقال عليها، مش رسالة من غير صورة.
 */
@RunWith(AndroidJUnit4::class)
class BackupActionsWrapTest {

    @get:Rule
    val rule = createComposeRule()

    /** عرض الكارت الداخلي على شاشة ٣٦٠dp — نفس الصندوق اللي `StoreMoneyWrapTest` بيقيس عليه. */
    private val cardWidth = 330.dp

    private val labels = listOf("استرجاع نسخة", "تصدير نسخة (JSON)", "استيراد نسخة")

    private fun render(fontScale: Float) {
        rule.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = fontScale)) {
                MaterialTheme {
                    Box(Modifier.width(cardWidth)) {
                        BackupActionsRow(
                            restoreLabel = "استرجاع نسخة",
                            restoreEnabled = true,
                            onRestore = {},
                            onExport = {},
                            onImport = {}
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
    }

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

    /** الصورة بتتاخد قبل أي assert: صورة مالهاش أرقام أنفع من أرقام مالهاش صورة. */
    private fun frame(name: String) {
        runCatching {
            rule.waitForIdle()
            Thread.sleep(350)
            val bmp: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
                ?: return
            val dir = File(
                InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
                "layout-evidence/layout-shots"
            )
            dir.mkdirs()
            FileOutputStream(File(dir, name + ".png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            emit("SHOT backup name=$name file=${File(dir, name + ".png").absolutePath}")
        }.onFailure { emit("SHOT-FAILED backup name=$name ${it.message}") }
    }

    private fun layoutOf(n: SemanticsNode): TextLayoutResult? = runCatching {
        val action = n.config.getOrNull(SemanticsActions.GetTextLayoutResult) ?: return null
        val out = mutableListOf<TextLayoutResult>()
        action.action?.invoke(out)
        out.firstOrNull()
    }.getOrNull()

    private fun deviceFontScale(): Float =
        runCatching {
            InstrumentationRegistry.getInstrumentation().targetContext.resources.configuration.fontScale
        }.getOrDefault(-1f)

    /**
     * [maxLines] = 1 عند الخط العادي: الزرار كلمة واحدة بالعرض. وعند 2.0 بنسمح بسطرين
     * (الكلام بيتقسم عند المسافة، وده مش العطل) — العطل كان ١٠ سطور وأكتر، حرف في كل
     * سطر، والفحص بيمسك الاتنين.
     */
    private fun assertWhole(label: String, fontScale: Float, maxLines: Int) {
        val maxWidthPx = with(rule.density) { cardWidth.toPx() }
        val deviceFont = deviceFontScale()
        val nodes = rule.onAllNodesWithText(label, substring = false).fetchSemanticsNodes()
        if (nodes.isEmpty()) {
            emit(
                "WRAP backup label=«$label» NODES=0 fontScale=$fontScale deviceFontScale=$deviceFont " +
                    "maxWidthPx=$maxWidthPx cardWidthDp=${cardWidth.value} — not in the tree at all"
            )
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
                "WRAP backup label=«$label» node=${i + 1}/${nodes.size} fontScale=$fontScale " +
                    "deviceFontScale=$deviceFont maxWidthPx=$maxWidthPx cardWidthDp=${cardWidth.value} " +
                    "bounds=${b.left},${b.top}..${b.right},${b.bottom} (${b.width}x${b.height}) " +
                    "lineCount=${l?.lineCount ?: -1} didOverflowWidth=${l?.didOverflowWidth} " +
                    "hasVisualOverflow=${l?.hasVisualOverflow} " +
                    "flagVSDraw=$flagVsDraw " +
                    "didOverflowHeight=${l?.didOverflowHeight} " +
                    "textW=${l?.size?.width ?: -1} textH=${l?.size?.height ?: -1} " +
                    "constraintMaxW=${l?.layoutInput?.constraints?.maxWidth ?: -1} maxLines=$maxLines"
            )
        }
        assertTrue("«$label» مش على الشاشة أصلاً عند خط $fontScale (maxWidthPx=$maxWidthPx)", nodes.isNotEmpty())
        nodes.forEach { n ->
            val b = n.boundsInRoot
            assertTrue(
                "«$label» مساحته ${b.width}x${b.height} — مش مرسوم " +
                    "(bounds=${b.left},${b.top}..${b.right},${b.bottom} maxWidthPx=$maxWidthPx fontScale=$fontScale)",
                b.width > 1f && b.height > 1f
            )
            val l = layoutOf(n)
            if (l == null) {
                assertTrue("«$label» مفيش له text layout — مش مقيس (bounds=${b.width}x${b.height})", false)
                return@forEach
            }
            assertTrue(
                "«$label» اتكتب في ${l.lineCount} سطر جوه ${cardWidth.value.toInt()}dp — " +
                    "الحرف تحت الحرف (خط $fontScale، deviceFontScale=$deviceFont, " +
                    "bounds=${b.left},${b.top}..${b.right},${b.bottom}, maxWidthPx=$maxWidthPx, " +
                    "textW=${l.size.width}, constraintMaxW=${l.layoutInput.constraints.maxWidth}, " +
                    "didOverflowWidth=${l.didOverflowWidth})",
                l.lineCount <= maxLines
            )
            assertTrue(
                "«$label» تجاوز عرض الصندوق عند خط $fontScale " +
                    "(didOverflowWidth=${l.didOverflowWidth}, lineCount=${l.lineCount}, " +
                    "textW=${l.size.width}, constraintMaxW=${l.layoutInput.constraints.maxWidth}, " +
                    "maxWidthPx=$maxWidthPx, bounds=${b.left},${b.top}..${b.right},${b.bottom}, " +
                    "deviceFontScale=$deviceFont)",
                !l.didOverflowWidth
            )
        }
    }

    @Test
    fun theThreeBackupButtonsAreWholeAtFontScale1() {
        render(1f)
        frame("backup-actions-f1.0-330dp")
        labels.forEach { assertWhole(it, 1f, maxLines = 1) }
    }

    @Test
    fun theThreeBackupButtonsAreWholeAtFontScale2() {
        render(2f)
        frame("backup-actions-f2.0-330dp")
        labels.forEach { assertWhole(it, 2f, maxLines = 2) }
    }
}

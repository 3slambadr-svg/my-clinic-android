package com.drbadr.myclinic.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import android.graphics.Bitmap
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.FileOutputStream
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.ui.settings.BackupActionsRow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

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
 * **الشرط على العرض اتغيّر، مش العتبة:** كان `!didOverflowWidth`، وده flag من **آخر
 * قياس** للنص مش من الرسم النهائي — و`FlowRow` بيقيس الطفل على الفاضي اللي فاضل في
 * السطر قبل ما ينقله لسطر جديد، فالقياس الضيّق بيسيب العَلَم مرفوع والنص مرسوم عريض
 * جوه الصندوق. الشرط دلوقتي هندسي: المساحة المرسومة (boundsInRoot) جوه صندوق الكارت.
 * والأرقام كلها بتتطبع من [measureText] عشان الحكم يبقى على أرقام.
 */
@RunWith(AndroidJUnit4::class)
class BackupActionsWrapTest {

    @get:Rule
    val rule = createComposeRule()

    /** عرض الكارت الداخلي على شاشة ٣٦٠dp — نفس الصندوق اللي `StoreMoneyWrapTest` بيقيس عليه. */
    private val cardWidth = 330.dp

    private val labels = listOf("استرجاع نسخة", "تصدير نسخة (JSON)", "استيراد نسخة")

    /** صورة قبل أي حكم — التست بيفشل في أول assert، فالصورة لازم تكون اتكتبت قبله. */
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
        }.onFailure {
            println("SHOT-FAILED backup name=$name ${it.message}")
        }
    }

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

    /**
     * [maxLines] = 1 عند الخط العادي: الزرار كلمة واحدة بالعرض. وعند 2.0 بنسمح بسطرين
     * (الكلام بيتقسم عند المسافة، وده مش العطل) — العطل كان ١٠ سطور وأكتر، حرف في كل
     * سطر، والفحص بيمسك الاتنين.
     */
    private fun assertWhole(label: String, fontScale: Float, maxLines: Int) {
        val nodes = rule.onAllNodesWithText(label, substring = false).fetchSemanticsNodes()
        assertTrue("«$label» مش على الشاشة أصلاً عند خط $fontScale", nodes.isNotEmpty())
        val boxRight = with(rule.density) { cardWidth.toPx() }
        nodes.forEach { n ->
            val b = n.boundsInRoot
            assertTrue("«$label» مساحته ${b.width}x${b.height} — مش مرسوم", b.width > 1f && b.height > 1f)
            val l = measureText(n, "«$label»@$fontScale", fontScale)
            if (l == null) {
                assertTrue("«$label» مفيش له text layout — مش مقيس", false)
                return@forEach
            }
            assertTrue(
                "«$label» اتكتب في ${l.lineCount} سطر جوه ${cardWidth.value.toInt()}dp — " +
                    "الحرف تحت الحرف (خط $fontScale)",
                l.lineCount <= maxLines
            )
            // العرض بالمساحة المرسومة، مش بـ`didOverflowWidth` — السبب مكتوب فوق.
            assertTrue(
                "«$label» خارج صندوق الكارت عند خط $fontScale: right=${b.right} > $boxRight",
                b.right <= boxRight + 1f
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

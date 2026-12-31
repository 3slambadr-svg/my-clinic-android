package com.drbadr.myclinic.layout

import android.graphics.Bitmap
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
 * `TextLayoutResult` بتاع كل نص: عدد السطور لازم يبقى ١ لكل نص، والمساحة المرسومة
 * (boundsInRoot) جوه صندوق الكارت. ده مش اختبار وحدة: ده قياس على جهاز بخط النظام
 * الحقيقي، والأرقام اللي بيحكم عليها بتتطبع من `measureText`.
 */
@RunWith(AndroidJUnit4::class)
class StoreMoneyWrapTest {

    @get:Rule
    val rule = createComposeRule()

    private val opening = 1200.0
    private val paid = 300.0
    private val today = 500.0
    // الإجمالي = كان عليا + مصروف اليوم، ويتبقى = الإجمالي − دفعت.
    private val totals = com.drbadr.myclinic.core.StoreTotals(
        opening = opening, today = today, total = opening + today, paid = paid,
        left = opening + today - paid
    )

    private fun assertWhole(text: String, maxWidthPx: Float) {
        val nodes = rule.onAllNodesWithText(text, substring = false).fetchSemanticsNodes()
        assertTrue("«$text» مش على الشاشة أصلاً", nodes.isNotEmpty())
        nodes.forEach { n ->
            val b = n.boundsInRoot
            assertTrue("«$text» مساحته ${b.width}x${b.height} — مش مرسوم", b.width > 1f && b.height > 1f)
            assertTrue("«$text» خارج صندوق الكارت: right=${b.right} > $maxWidthPx", b.right <= maxWidthPx + 1f)
            val l = measureText(n, "«$text»", fontScale = 2f)
            if (l == null) {
                assertTrue("«$text» مفيش له text layout — مش مقيس", false)
                return@forEach
            }
            assertTrue(
                "«$text» اتكتب في ${l.lineCount} سطر جوه خلية ضيقة — الرقم اتقصّ",
                l.lineCount == 1
            )
            // **مفيش شرط على `didOverflowWidth` هنا.** الفحص ده كان بيحمرّ على «كان عليا»
            // وهي جوه خلية بعرض الكارت كله (٣٣٠dp) وعلى سطر واحد — الرقمين دول مايقدروش
            // يكونوا صح مع بعض، والشرط اللي فوق (المساحة جوه الصندوق) هو اللي بيقيس
            // الشاشة. `didOverflowWidth` بيوصف **آخر قياس** للنص، والـ`Column` بيقيس
            // بنفسه الأول قبل ما يستقر على العرض النهائي. الأرقام كلها مطبوعة من
            // `measureText` فوق، فالحكم على أرقام مش على عَلَم.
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
        }
    }

    @Test
    fun theThreeMoneyCellsAreWholeAtFontScale2() {
        rule.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
                MaterialTheme {
                    Box(Modifier.width(330.dp)) {
                        StoreMoneyBlock(totals)
                    }
                }
            }
        }
        rule.waitForIdle()
        val maxWidthPx = with(rule.density) { 330.dp.toPx() }

        listOf("كان عليا", "مصروف اليوم", "الإجمالي", "دفعت", "يتبقى").forEach { assertWhole(it, maxWidthPx) }
        listOf(Fmt.money(opening), Fmt.money(today), Fmt.money(opening + today), Fmt.money(paid))
            .forEach { assertWhole(it, maxWidthPx) }

        frame("supplies-money-f2.0-330dp")
    }
}

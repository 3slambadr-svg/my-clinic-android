package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.StoreTotals
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.StoreMoneyBlock
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * كارت الاستور بالأرقام الخمسة — «كان عليا / مصروف اليوم / الإجمالي / دفعت / يتبقى»
 * (طلب الدكتور ٣١/١٢ ٦:٥٠، ومثاله: ٣١٣٥ + ٥٠٠ = ٣٦٣٥، دفعت ٣٠٠٠ → يتبقى ٦٣٥).
 *
 * التست بيرسم الكارت بالأرقام دي **وياخد صورة** — الدكتور طلب يشوف الكارت قبل الرفع،
 * والصورة بتتحفظ في `filesDir/store-card-today.png` وبيسحبها الـprobe.
 */
@RunWith(AndroidJUnit4::class)
class StoreCardTodayTest {

    @get:Rule
    val rule = createComposeRule()

    private fun shot(name: String) {
        val dir = InstrumentationRegistry.getInstrumentation().targetContext.filesDir
        runCatching {
            val bmp: Bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
            FileOutputStream(File(dir, "$name.png")).use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            File(dir, "$name.status.txt").writeText("ok ${bmp.width}x${bmp.height}")
        }.onFailure { e ->
            File(dir, "$name.status.txt").writeText("failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    private fun card(t: StoreTotals) {
        rule.setContent {
            MyClinicTheme(dark = false) {
                // **خلفية حقيقية**: الكارت في التطبيق بيقعد على سطح الشاشة. من غير خلفية،
                // الصورة بتطلع شفافة والأرقام الغامقة بتتقري على أسود — صورة مش بتتورّى.
                Box(
                    Modifier.width(330.dp)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.medium,
                        tonalElevation = 1.dp
                    ) {
                        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                "استور النور",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            StoreMoneyBlock(t)
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        listOf("كان عليا", "مصروف اليوم", "الإجمالي", "دفعت", "يتبقى").forEach { label ->
            val n = rule.onAllNodesWithText(label, substring = false).fetchSemanticsNodes()
            assertTrue("«$label» مش على الكارت", n.isNotEmpty())
        }
    }

    private fun has(value: String) {
        val n = rule.onAllNodesWithText(value, substring = false).fetchSemanticsNodes()
        assertTrue("الرقم «$value» مش على الكارت", n.isNotEmpty())
    }

    /**
     * الصورة اللي الدكتور طلبها — مثال «٣١٣٥ ودفعت ٣٠٠٠ يبقى اللي عليا ١٣٥»:
     * كان عليا 135 · مصروف اليوم 500 · الإجمالي 635 · دفعت 0 · يتبقى 635.
     */
    @Test
    fun the_card_on_the_day_of_the_purchase() {
        card(StoreTotals(carried = 135.0, today = 500.0, total = 635.0, paid = 0.0, left = 635.0))
        listOf("135 ج.م", "500 ج.م", "635 ج.م").forEach { has(it) }
        has("0 ج.م")
        shot("store-card-today")
    }

    /** وبعد ما يدفع الـ635 النهاردة: دفعت 635، يتبقى 0، وكان عليا زي ما هي 135. */
    @Test
    fun the_card_after_paying_today() {
        card(StoreTotals(carried = 135.0, today = 500.0, total = 635.0, paid = 635.0, left = 0.0))
        listOf("135 ج.م", "500 ج.م", "635 ج.م").forEach { has(it) }
        shot("store-card-after-pay")
    }

    /** وبكرة: كان عليا = يتبقى بتاع النهاردة (0)، ومصروف اليوم ودفعت من صفر. */
    @Test
    fun the_card_the_next_day() {
        card(StoreTotals(carried = 0.0, today = 0.0, total = 0.0, paid = 0.0, left = 0.0))
        shot("store-card-next-day")
    }
}

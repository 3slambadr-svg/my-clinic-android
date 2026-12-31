package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.captureToImage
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

    /** الأرقام الخمسة ظاهرة على الكارت، وكل واحد بنصه العربي. */
    @Test
    fun the_store_card_shows_the_five_numbers() {
        val t = StoreTotals(
            opening = 3135.0, today = 500.0, total = 3635.0, paid = 3000.0, left = 635.0
        )
        rule.setContent {
            MyClinicTheme(dark = false) {
                Box(Modifier.width(330.dp).padding(12.dp)) { StoreMoneyBlock(t) }
            }
        }
        rule.waitForIdle()

        listOf("كان عليا", "مصروف اليوم", "الإجمالي", "دفعت", "يتبقى").forEach { label ->
            val n = rule.onAllNodesWithText(label, substring = false).fetchSemanticsNodes()
            assertTrue("«$label» مش على الكارت", n.isNotEmpty())
        }
        listOf("3,135 ج.م", "500 ج.م", "3,635 ج.م", "3,000 ج.م", "635 ج.م").forEach { v ->
            val n = rule.onAllNodesWithText(v, substring = false).fetchSemanticsNodes()
            assertTrue("الرقم «$v» مش على الكارت", n.isNotEmpty())
        }
        shot("store-card-today")
    }
}

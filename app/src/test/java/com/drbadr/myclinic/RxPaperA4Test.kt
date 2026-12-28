package com.drbadr.myclinic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.RxLine
import com.drbadr.myclinic.ui.RxPaper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant

/**
 * الورقة اللي بتتطبع (SPEC 8.3): **زي طباعة الصفحة بالظبط**.
 *
 * الصفحة بتطبع الورقة على A4 ممدودة على الورقة كلها — `@media print` في `styles.css`:
 * `.rx-sheet-page{width:210mm;height:297mm}` و`.rx-sheet-page img{width:100%;height:100%}`.
 * يعني مفيش شريط أبيض على الجناب، والفوتر الأسود اللي في الورقة بيلزق في حرف الورقة.
 *
 * التطبيق كان بيحط الورقة بنسبها في نص الورقة (204.4×297 جوّه 210×297)، فبيطلع شريط
 * أبيض 2.79 مم على كل جنب. الفحص ده بيقيس بكسل في الفوتر اللي في الورقة نفسها (أسود
 * من أولها لآخرها)، مش لون متوقع من الكود — عشان لو الورقة نفسها مالقيتش، الفحص
 * يقول «مش بيقيس حاجة» بدل ما يعدّي.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "ar-rEG-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RxPaperA4Test {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    private fun rx(drugs: Int = 6) = Prescription(
        id = "rx-1",
        patientId = "p-1",
        patientName = "أحمد محمود",
        at = Instant.parse("2026-12-24T09:00:00Z"),
        lines = (1..drugs).map { RxLine("Drug number $it 500mg", "قرص كل ٨ ساعات") },
        notes = ""
    )

    /** بكسل 2040 في ورقة 1409×2047 = سطر الفوتر الأسود اللي بيعدّي على الورقة كلها. */
    private fun footerY(bmp: Bitmap): Int = Math.round(2040f / 2047f * bmp.height)

    private fun dark(bmp: Bitmap, x: Int, y: Int): Boolean {
        val p = bmp.getPixel(x, y)
        return Color.red(p) + Color.green(p) + Color.blue(p) < 150
    }

    @Test
    fun theSheetIsA4() {
        val sheet = RxPaper.a4Page(ctx, rx(), null, "", 0, 300)
        assertEquals("عرض الورقة مش 210 مم عند 300dpi", 2480, sheet.width)
        assertEquals("طول الورقة مش 297 مم عند 300dpi", 3508, sheet.height)
    }

    @Test
    fun thePaperFillsTheSheetLikeThePage() {
        val paper = RxPaper.letterhead(ctx)
        val yPaper = footerY(paper)
        assertTrue(
            "فوتر الورقة مش أسود على الشمال — الفحص مش بيقيس حاجة",
            dark(paper, 0, yPaper) && dark(paper, paper.width - 1, yPaper)
        )

        val sheet = RxPaper.a4Page(ctx, rx(), null, "", 0, 300)
        val y = footerY(sheet)
        // الشريط الأبيض القديم كان 33 بكسل على كل جنب. الصفحة مابتسيبش ولا بكسل.
        assertTrue("شريط أبيض على شمال الورقة — الورقة مش ممدودة على الورقة كلها", dark(sheet, 0, y))
        assertTrue("شريط أبيض على يمين الورقة — الورقة مش ممدودة على الورقة كلها", dark(sheet, sheet.width - 1, y))

        val white = (0 until sheet.width).count { !dark(sheet, it, y) }
        assertEquals("في $white بكسل مش أسود في سطر الفوتر — الورقة مش مليانة العرض", 0, white)
    }

    @Test
    fun theScreenPaperStaysTheLetterheadSize() {
        // الورقة اللي على الشاشة واللي بتتبعت على واتساب مالهاش دعوة بالـA4 (SPEC 8.6):
        // 1409×2047 بنسبها. التمدد بتاع الطباعة مابيوصلش لها.
        val pages = RxPaper.pages(ctx, rx(), null, "")
        assertEquals(1, pages.size)
        assertEquals(1409, pages[0].width)
        assertEquals(2047, pages[0].height)
    }
}

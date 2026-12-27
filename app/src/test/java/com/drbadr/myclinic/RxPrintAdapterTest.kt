package com.drbadr.myclinic

import android.content.Context
import android.os.ParcelFileDescriptor
import android.print.PageRange
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.RxLine
import com.drbadr.myclinic.ui.RxPages
import com.drbadr.myclinic.ui.RxPaper
import com.drbadr.myclinic.ui.RxPdf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Instant

/**
 * مسار الطباعة نفسه، مش شكل الورقة: الطابعة بتطلب ورق، والأدابتر بيرد ملف.
 *
 * الفحص بيمسك `RxPdf.writePages` — اللي `onWrite` بينده — ويديله نفس اللي أندرويد
 * بيديه: مدى صفحات مطلوب، و`ParcelFileDescriptor` على ملف حقيقي. وبعدين بيقرا الملف
 * اللي اتكتب ويحكم عليه: PDF، عدد الصفحات قد اللي اتطلب بالظبط، ومقاس A4.
 *
 * ليه ده مش تكرار: «الـ PDF مش بينزل على الجهاز» مش بيتشخص من الشاشة. اللي بيحدد
 * إذا كان الملف بيتكتب ولا لأ هو الرد على `onWrite`، وده اللي بيتقاس هنا.
 * (الاختبار مابيعملش `WriteResultCallback` — كونستركتوره مقفول على حزمة أندرويد.)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "ar-rEG-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RxPrintAdapterTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    private fun rx(drugs: Int): Prescription = Prescription(
        id = "rx-1",
        patientId = "p-1",
        patientName = "أحمد محمود",
        at = Instant.parse("2026-12-24T09:00:00Z"),
        lines = (1..drugs).map { RxLine("Drug number $it 500mg", "قرص كل ٨ ساعات") },
        notes = ""
    )

    private fun write(rx: Prescription, ranges: Array<PageRange>?, into: File): Array<PageRange> {
        val pfd = ParcelFileDescriptor.open(
            into,
            ParcelFileDescriptor.MODE_CREATE or
                ParcelFileDescriptor.MODE_READ_WRITE or
                ParcelFileDescriptor.MODE_TRUNCATE
        )
        return RxPdf.writePages(
            pages = ranges,
            destination = pfd,
            signal = null,
            render = { i, dpi -> RxPaper.a4Page(ctx, rx, null, "", i, dpi) },
            pageCount = RxPaper.pageCount(ctx, rx),
            pxW = RxPaper.A4_W_PX,
            pxH = RxPaper.A4_H_PX,
            dpi = 300
        )
    }

    @Test
    fun theSpoolersRequestIsWhatGetsWritten() {
        // null = كله
        assertEquals(listOf(0, 1, 2), RxPages.wanted(null, 3))
        // ALL_PAGES = كله
        assertEquals(listOf(0, 1), RxPages.wanted(arrayOf(PageRange.ALL_PAGES), 2))
        // مدى بعينه = المدى ده بس
        assertEquals(listOf(1), RxPages.wanted(arrayOf(PageRange(1, 1)), 3))
        // مدى بره آخر ورقة بيتقص
        assertEquals(listOf(2), RxPages.wanted(arrayOf(PageRange(2, 9)), 3))
        // أكتر من مدى: الاتنين بالترتيب
        assertEquals(
            listOf(0, 2),
            RxPages.wanted(arrayOf(PageRange(2, 2), PageRange(0, 0)), 3)
        )
        // مفيش ورق خالص
        assertEquals(emptyList<Int>(), RxPages.wanted(null, 0))
    }

    @Test
    fun theRangesComeBackInTheShapeTheSpoolerSent() {
        val r = RxPages.rangesOf(listOf(0, 1, 2, 5))
        assertEquals(2, r.size)
        assertEquals(0, r[0].start)
        assertEquals(2, r[0].end)
        assertEquals(5, r[1].start)
        assertEquals(5, r[1].end)
        assertEquals(0, RxPages.rangesOf(emptyList()).size)
    }

    @Test
    fun theFileThatLandsIsAnA4PdfWithTheSheetOnIt() {
        val rx = rx(2)
        assertEquals(1, RxPaper.pageCount(ctx, rx))
        val out = File.createTempFile("rx-print", ".pdf")
        val written = write(rx, arrayOf(PageRange.ALL_PAGES), out)
        assertEquals("مفيش رد للطابعة إن الورق اتكتب", 1, written.size)
        assertEquals(0, written[0].start)
        assertEquals(0, written[0].end)

        val pdf = out.readBytes()
        assertTrue("الملف اللي نزل مش PDF (${pdf.size} بايت)", pdf.size > 1000)
        val text = String(pdf, Charsets.ISO_8859_1)
        assertTrue("مش PDF", text.startsWith("%PDF-1.4"))
        assertTrue("عدد الصفحات في الملف مش ١", text.contains("/Count 1"))
        assertTrue("مقاس الصفحة في الملف مش A4", text.contains("/MediaBox [0 0 595.20 841.92]"))
        assertTrue("مفيش صورة جوه الـ PDF — صفحة فاضية", text.contains("/DCTDecode"))
        out.delete()
    }

    @Test
    fun askingForTheSecondPageWritesOnlyTheSecondPage() {
        val rx = rx(13) // ورقتين
        assertEquals(2, RxPaper.pageCount(ctx, rx))
        val out = File.createTempFile("rx-print-p2", ".pdf")
        val written = write(rx, arrayOf(PageRange(1, 1)), out)
        assertEquals(1, written.size)
        assertEquals("الورقة اللي اتكتبت مش التانية", 1, written[0].start)
        assertEquals(1, written[0].end)
        val text = String(out.readBytes(), Charsets.ISO_8859_1)
        assertTrue("الملف فيه أكتر من صفحة والطابعة طلبت واحدة", text.contains("/Count 1"))
        out.delete()
    }

    @Test
    fun aBrokenRenderThrowsWithTheReasonInsteadOfWritingAnEmptyFile() {
        val rx = rx(2)
        val out = File.createTempFile("rx-print-fail", ".pdf")
        val pfd = ParcelFileDescriptor.open(
            out,
            ParcelFileDescriptor.MODE_CREATE or
                ParcelFileDescriptor.MODE_READ_WRITE or
                ParcelFileDescriptor.MODE_TRUNCATE
        )
        try {
            RxPdf.writePages(
                pages = arrayOf(PageRange.ALL_PAGES),
                destination = pfd,
                signal = null,
                render = { _, _ -> throw IllegalStateException("الورقة باظت") },
                pageCount = 1,
                pxW = RxPaper.A4_W_PX,
                pxH = RxPaper.A4_H_PX,
                dpi = 300
            )
            fail("الورقة باظت والكتابة مارجعتش خطأ — الطابعة كانت هتاخد ملف فاضي")
        } catch (e: IllegalStateException) {
            assertNotNull(e.message)
            assertTrue("رسالة الفشل مش فيها السبب: ${e.message}", e.message!!.contains("الورقة باظت"))
        }
        assertEquals("ملف فاضي اتساب على الجهاز", 0L, out.length())
        out.delete()
    }

    @Test
    fun aSheetThatRunsOutOfMemoryIsReprintedAtTwoHundredDpi() {
        val rx = rx(2)
        val calls = mutableListOf<Int>()
        val out = File.createTempFile("rx-print-oom", ".pdf")
        val pfd = ParcelFileDescriptor.open(
            out,
            ParcelFileDescriptor.MODE_CREATE or
                ParcelFileDescriptor.MODE_READ_WRITE or
                ParcelFileDescriptor.MODE_TRUNCATE
        )
        val written = RxPdf.writePages(
            pages = arrayOf(PageRange.ALL_PAGES),
            destination = pfd,
            signal = null,
            render = { i, dpi ->
                calls.add(dpi)
                if (dpi == 300) throw OutOfMemoryError("الرام خلصت")
                RxPaper.a4Page(ctx, rx, null, "", i, dpi)
            },
            pageCount = 1,
            pxW = RxPaper.A4_W_PX,
            pxH = RxPaper.A4_H_PX,
            dpi = 300
        )
        assertEquals("مفيش محاولة على الدقة الأقل", listOf(300, 200), calls)
        assertEquals(1, written.size)
        val text = String(out.readBytes(), Charsets.ISO_8859_1)
        // الصورة اتكتبت بمقاس 200 (1654×2339) — والورقة نفسها فضلت A4
        assertTrue("الصورة مش بمقاس 200 نقطة: " + text.substringAfter("/Width ").take(6), text.contains("/Width 1654"))
        assertTrue("طول الصورة مش 2339", text.contains("/Height 2339"))
        assertTrue("الورقة مابقتش A4 بعد الرجوع", text.contains("/MediaBox [0 0 595.20 841.92]"))
        // نسيبه في build/rx-proof عشان الملف اللي طلع بالرجوع يتفتح ويتشاف بعينه
        val keep = File("build/rx-proof")
        keep.mkdirs()
        out.copyTo(File(keep, "oom-fallback.pdf"), overwrite = true)
        out.delete()
    }

    @Test
    fun ifTwoHundredDpiAlsoFailsTheReasonIsReportedAndNothingIsWritten() {
        val out = File.createTempFile("rx-print-oom2", ".pdf")
        val pfd = ParcelFileDescriptor.open(
            out,
            ParcelFileDescriptor.MODE_CREATE or
                ParcelFileDescriptor.MODE_READ_WRITE or
                ParcelFileDescriptor.MODE_TRUNCATE
        )
        try {
            RxPdf.writePages(
                pages = arrayOf(PageRange.ALL_PAGES),
                destination = pfd,
                signal = null,
                render = { _, _ -> throw OutOfMemoryError("الرام خلصت") },
                pageCount = 1,
                pxW = RxPaper.A4_W_PX,
                pxH = RxPaper.A4_H_PX,
                dpi = 300
            )
            fail("الدقة الأقل فشلت كمان والكتابة مارجعتش خطأ")
        } catch (e: IllegalStateException) {
            assertTrue(
                "الرسالة مش بتقول إن الذاكرة هي السبب: ${e.message}",
                e.message!!.contains("الذاكرة")
            )
        }
        assertEquals("ملف فاضي اتساب على الجهاز", 0L, out.length())
        out.delete()
    }
}

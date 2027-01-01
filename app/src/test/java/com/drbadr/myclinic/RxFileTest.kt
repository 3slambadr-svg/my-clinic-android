package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.RxLine
import com.drbadr.myclinic.ui.RxFile
import com.drbadr.myclinic.ui.RxPdf
import com.drbadr.myclinic.ui.RxPaper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
 * «الـ PDF مش بينزل» — المسار اللي بيحل المسألة من غير خدمة الطباعة.
 *
 * الطباعة بتسلم الملف للنظام، والنظام هو اللي بيحفظ. لو الجهاز ماعندهوش خدمة
 * «حفظ كـ PDF» أو الحفظ اتلغى، مفيش ملف. [RxFile.savePdf] بيكتب الملف بنفسه،
 * والفحص ده بيتأكد إن الملف اتكتب فعلاً على القرص بالبايت اللي جواه، وإن الاسم
 * والمسار اللي بيترجعوا للشاشة حقيقيين.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "ar-rEG-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RxFileTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun theFileNameIsTheStampAndTheIdAndNeverThePatientName() {
        // القاعدة اتغيّرت (جرد الخصوصية ١/١ ٥:٠٥ ص): الاسم بقى «روشتة-<التاريخ>-<المعرّف>.pdf»
        // من غير اسم المريض، لأن مجلد التنزيلات برّه صندوق التطبيق وأي مدير ملفات بيشوفه.
        assertEquals("روشتة-20270101-1200-rx-1.pdf", RxFile.fileName("20270101-1200", "rx-1"))
        // الحروف اللي تكسر اسم ملف بتتشال
        assertEquals("روشتة-20270101-ab.pdf", RxFile.fileName("2027/01/01", "a:b"))
        assertEquals("روشتة-20270101-rx9.pdf", RxFile.fileName("2027/01/01", "rx9"))
        // الاسم مافيهوش أي حرف من اسم المريض حتى لو المعرّف فاضي
        val n = RxFile.fileName("20270101-1200", "rx-77")
        assertFalse(n.contains("أحمد"))
        assertTrue(n.endsWith(".pdf"))
    }

    @Test
    fun thePdfIsBuiltForTheWholePrescriptionAndIsA4() {
        val rx = Prescription(
            id = "rx-1",
            patientId = "p-1",
            patientName = "أحمد محمود",
            at = Instant.parse("2026-12-24T09:00:00Z"),
            lines = (1..3).map { RxLine("Drug number $it 500mg", "قرص كل ٨ ساعات") },
            notes = "بلاش مياه غازية"
        )
        val pdf = RxPdf.pdfFor(ctx, rx, age = null, notes = "بلاش مياه غازية")
        assertTrue("الملف فاضي", pdf.size > 1000)
        val text = String(pdf, Charsets.ISO_8859_1)
        assertTrue("مش PDF", text.startsWith("%PDF-1.4"))
        assertTrue("عدد الصفحات مش ١", text.contains("/Count 1"))
        assertTrue("مش A4", text.contains("/MediaBox [0 0 595.20 841.92]"))
        assertTrue("مفيش صورة جوه الملف", text.contains("/DCTDecode"))
        assertEquals(1, RxPaper.pageCount(ctx, rx))
    }

    @Test
    fun theFileIsWrittenToTheDiskAndTheScreenIsToldWhere() {
        val rx = Prescription(
            id = "rx-1",
            patientId = "p-1",
            patientName = "أحمد محمود",
            at = Instant.parse("2026-12-24T09:00:00Z"),
            lines = listOf(RxLine("Drug number 1 500mg", "قرص كل ٨ ساعات")),
            notes = ""
        )
        val pdf = RxPdf.pdfFor(ctx, rx, age = null, notes = "")
        val saved = RxFile.savePdf(ctx, pdf, stamp = "2026-12-24", id = "ab12cd34")
        // **اسم المريض مش في اسم الملف** (جرد الخصوصية ١/١ ٥:٠٥ ص): المجلد عام
        // (التنزيلات/My clinic)، فأي اسم مريض فيه بيتشير مع الملف.
        assertEquals("روشتة-2026-12-24-ab12cd34.pdf", saved.name)
        assertTrue("اسم المريض داخل في اسم الملف", !saved.name.contains("أحمد"))
        assertTrue("مكان الحفظ مش متحدد: '${saved.where}'", saved.where.isNotBlank())

        // الملف لازم يكون موجود على القرص بالبايت اللي جواه — مش رد بس
        val path = if (saved.uri != null) null else File(saved.where)
        if (path != null) {
            assertTrue("الملف مش موجود على القرص: ${saved.where}", path.isFile)
            assertTrue("الملف اللي على القرص مش هو الـ PDF", path.length() == pdf.size.toLong())
            assertEquals("%PDF", String(path.readBytes().take(4).toByteArray()))
            path.delete()
        }
    }

    @Test
    fun anEmptyPdfIsRefusedWithAReason() {
        try {
            RxFile.savePdf(ctx, ByteArray(0), stamp = "2026-12-24", id = "ab12cd34")
            fail("ملف فاضي اتحفظ — الدكتور هيدوّر على ملف مش موجود")
        } catch (e: IllegalStateException) {
            assertTrue("الرسالة مش بتقول السبب: ${e.message}", e.message!!.contains("فاضي"))
        }
    }
}

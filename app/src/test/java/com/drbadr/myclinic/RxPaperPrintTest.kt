package com.drbadr.myclinic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextPaint
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.RxLine
import com.drbadr.myclinic.ui.RxPaper
import com.drbadr.myclinic.ui.RxPdf
import com.drbadr.myclinic.ui.RxShare
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.time.Instant

/**
 * ورقة الروشتة نفسها، لا مجرد «اتولد PDF».
 *
 * الفحص بيقرا البكسلات اللي اتكلمت على الورقة: اسم الدوا على الشمال، الجرعة على اليمين
 * في نفس السطر، الخط الرفيع تحتهم، التاريخ في خانته بعد ما غطينا المطبوع، الملاحظات
 * في آخر ورقة بس، والدوا مابيتقطعش بين ورقتين. وبعدها بيبني الـ PDF اللي بيتطبع فعلاً
 * ويتأكد إنه A4، صفحة لكل ورقة، وصورة على كل صفحة.
 *
 * ليه ده مش تكرار لفحص الأرقام: اللي بيترسم هنا هو نفس Skia اللي على التليفون
 * (Robolectric في وضع الرسام الحقيقي، NATIVE)، فالسؤال اللي بيتجاوب هو «التليفون
 * بيرسم الورقة صح؟» — مش «الأرقام في الكود صح؟». ده الفرق بين الاتنين.
 *
 * الصور وملف الـ PDF بيتكتبوا في build/rx-proof/ عشان تتشاف بالعين.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "ar-rEG-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RxPaperPrintTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    private val at: Instant = Instant.parse("2026-12-24T09:00:00Z")

    private fun rx(vararg lines: Pair<String, String>, notes: String = "") = Prescription(
        id = "rx-1",
        patientId = "p-1",
        patientName = "أحمد محمود",
        at = at,
        lines = lines.map { RxLine(it.first, it.second) },
        notes = notes
    )

    /** عدد البكسلات الغامقة في مستطيل — الرسم نفسه، مش النص. */
    private fun inkIn(b: Bitmap, x0: Int, y0: Int, x1: Int, y1: Int): Int {
        var n = 0
        var y = y0.coerceAtLeast(0)
        val yEnd = y1.coerceAtMost(b.height)
        while (y < yEnd) {
            var x = x0.coerceAtLeast(0)
            val xEnd = x1.coerceAtMost(b.width)
            while (x < xEnd) {
                val c = b.getPixel(x, y)
                val l = (Color.red(c) + Color.green(c) + Color.blue(c)) / 3
                if (l < 150) n++
                x += 2
            }
            y += 2
        }
        return n
    }

    /** أول وآخر بكسل فيه حبر في مستطيل: [x0, x1, y0, y1] أو null لو مفيش حبر. */
    private fun inkBox(b: Bitmap, x0: Int, y0: Int, x1: Int, y1: Int): IntArray? {
        var minX = Int.MAX_VALUE
        var maxX = -1
        var minY = Int.MAX_VALUE
        var maxY = -1
        for (y in y0 until minOf(y1, b.height)) {
            for (x in x0 until minOf(x1, b.width)) {
                val c = b.getPixel(x, y)
                val l = (Color.red(c) + Color.green(c) + Color.blue(c)) / 3
                if (l < 150) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        return if (maxX < 0) null else intArrayOf(minX, maxX, minY, maxY)
    }

    private fun proofDir(): File = File("build/rx-proof").apply { mkdirs() }

    private fun dump(name: String, pages: List<Bitmap>) {
        pages.forEachIndexed { i, b ->
            val out = ByteArrayOutputStream()
            b.compress(Bitmap.CompressFormat.JPEG, 92, out)
            FileOutputStream(File(proofDir(), "$name-${i + 1}.jpg")).use { it.write(out.toByteArray()) }
        }
    }

    private fun sheet(vararg lines: Pair<String, String>, notes: String = ""): List<Bitmap> {
        val pages = RxPaper.pages(ctx, rx(*lines, notes = notes), age = null, notes = notes)
        dump("paper", pages)
        return pages
    }

    @Test
    fun everyDrugGetsOneRowWithTheDoseOnTheSameLineAtTheRight() {
        val page = sheet(
            "Amoxicillin 500mg" to "قرص كل ٨ ساعات",
            "Brufen 600mg" to "قرص بعد الأكل",
            "Chlorhexidine mouthwash" to "غرغرة مرتين في اليوم"
        )[0]
        // START_Y = 712 و ROW_H = 138 في rx-canvas.js — نفس الأرقام هنا
        listOf(712, 850, 988).forEachIndexed { i, y ->
            val name = inkIn(page, 330, y - 40, 700, y + 10)
            val dose = inkIn(page, 900, y, 1240, y + 40)
            assertTrue("الصف ${i + 1}: مفيش اسم دوا على الشمال (بكسلات: $name)", name > 40)
            assertTrue("الصف ${i + 1}: مفيش جرعة على اليمين في نفس السطر (بكسلات: $dose)", dose > 30)
        }
        // فوق أول صف مفيش أي حاجة من رسمتنا. الورقة المطبوعة نفسها ليها كلام مطبوع فوق،
        // فالمرجع ورقة تانية بنفس المقاس من غير أي دوا — لو رسمتنا طلعت فوق الصف
        // الاتنين يختلفوا، ولو مطلعناش حاجة يبقوا زي بعض بالبكسل.
        val empty = RxPaper.pages(ctx, rx(), age = null, notes = "")[0]
        assertEquals(
            "حاجة من رسمتنا طلعت فوق أول صف",
            inkIn(empty, 330, 470, 1240, 645),
            inkIn(page, 330, 470, 1240, 645)
        )
    }

    @Test
    fun theDateIsWrittenInItsBoxOverThePrintedOne() {
        val page = sheet("Amoxicillin 500mg" to "قرص كل ٨ ساعات")[0]
        // الصندوق اللي في الورقة: 596..1142 عرضًا، 498..596 طولًا. بيتغطى أبيض وبعدين يتكتب.
        // جوه الصندوق: البياض على الشمال يعني المطبوع القديم اتغطى، والحبر اللي في النص
        // هو تاريخنا. الحبر كله لازم يقع بين ٦٩٠ و١٠٠٠ — أوسع من كده معناه إن حاجة
        // من الورقة المطبوعة فضلت باينة.
        assertEquals("المطبوع القديم لسه باين على شمال الصندوق", 0, inkIn(page, 600, 500, 686, 594))
        val box = inkBox(page, 596, 498, 1142, 596)
        assertNotNull("مفيش تاريخ مكتوب في الصندوق خالص", box)
        assertTrue("التاريخ بدأ قبل ٦٩٠: ${box!![0]}", box[0] >= 690)
        assertTrue("التاريخ خلص بعد ١٠٣٠ (حد الصندوق ١١٤٢ ووراه لافتة الورقة): ${box[1]}", box[1] <= 1030)
    }

    @Test
    fun aLongDoseWrapsBelowItsOwnLineAndNeverRunsUnderTheName() {
        val page = sheet(
            "Amoxicillin 500mg" to "قرص كل ٨ ساعات بعد الأكل لمدة عشرة أيام كاملة مع كوب ميه كبير"
        )[0]
        val y = 712
        assertTrue("السطر الأول من الجرعة مش مرسوم", inkIn(page, 900, y, 1240, y + 40) > 30)
        assertTrue("الجرعة الطويلة ماتلفّتش لسطر تاني", inkIn(page, 900, y + 44, 1240, y + 84) > 20)
        // السطر التاني مالوش دعوة بالاسم: مكانه من ٧٠٠ وجاي
        assertEquals(
            "السطر التاني من الجرعة دخل تحت اسم الدوا",
            0,
            inkIn(page, 330, y + 44, 700, y + 84)
        )
    }

    @Test
    fun thirteenDrugsGoOnTwoSheetsWithTheNotesOnTheLastOneOnly() {
        val drugs = (1..13).map { "Drug number $it 500mg" to "قرص كل ٨ ساعات" }
        val pages = sheet(*drugs.toTypedArray(), notes = "بلاش مياه غازية")
        assertEquals("عدد الورق غلط — ١٣ دوا على ٧ صفوف في الورقة = ورقتين", 2, pages.size)
        // ديل الورقة المطبوعة فيه كلام مطبوع، فالفحص بيقارن الورقتين ببعض مش بالصفر
        val firstPageFooter = inkIn(pages[0], 330, 1690, 1240, 1780)
        val lastPageFooter = inkIn(pages[1], 330, 1690, 1240, 1780)
        assertTrue(
            "الملاحظات مش في آخر ورقة: آخر ورقة $lastPageFooter بكسلة، واللي قبلها $firstPageFooter",
            lastPageFooter > firstPageFooter + 20
        )
    }

    @Test
    fun theSheetThatGoesToThePrinterIsA4AndThePdfHasOnePagePerSheet() {
        // ١٣ دوا = ورقتين. الفحص بيتأكد من عدد صفحات الـ PDF نفسه، مش من الدالة
        // اللي رسمت الورق — عشان مايتكسرش لو الرسم اتقسم على ورقة ورقة.
        val drugs = (1..13).map { "Drug number $it 500mg" to "قرص كل ٨ ساعات" }
        val rx = rx(*drugs.toTypedArray())
        val a4 = (0 until RxPaper.pageCount(ctx, rx)).mapNotNull { RxPaper.a4Page(ctx, rx, null, "", it) }
        assertEquals("الورق اللي رايح للطابعة مش ورقتين", 2, a4.size)
        a4.forEachIndexed { i, b ->
            assertEquals("عرض الورقة ${i + 1} مش A4 عند 300 دقة", RxPaper.A4_W_PX, b.width)
            assertEquals("طول الورقة ${i + 1} مش A4 عند 300 دقة", RxPaper.A4_H_PX, b.height)
        }
        // الورقة في نص A4: بياض على الجناب، والطباعة في النص
        assertEquals("في كلام على حرف الورقة الشمال", 0, inkIn(a4[0], 0, 0, 30, a4[0].height))
        assertTrue(
            "الورقة نفسها مش على A4",
            inkIn(a4[0], 100, 100, a4[0].width - 100, a4[0].height - 100) > 500
        )
        dump("a4", a4)

        val jpegs = a4.map { b ->
            val out = ByteArrayOutputStream()
            b.compress(Bitmap.CompressFormat.JPEG, 93, out)
            out.toByteArray()
        }
        val pdf = RxPdf.build(jpegs, RxPaper.A4_W_PX, RxPaper.A4_H_PX, 300f)
        val text = String(pdf, Charsets.ISO_8859_1)
        assertTrue("مش PDF", text.startsWith("%PDF-1.4"))
        assertTrue(
            "عدد صفحات الـ PDF مش قد الورق: " + text.substringAfter("/Count ").take(3),
            text.contains("/Count 2")
        )
        assertEquals(
            "مش كل صفحة معلنة A4 (595.2×841.92 نقطة)",
            2,
            Regex("/MediaBox \\[0 0 595\\.20 841\\.92\\]").findAll(text).count()
        )
        // كل قفزة في الـ xref لازم تقع على أول «N 0 obj» بتاعها — xref غلط = ملف مش بيفتح
        val xref = text.substringAfter("xref\n0 ")
        // أول سطرين في الـ xref هما «0 16» و«0000000000 65535 f» (الكائن الحر) — مش كائنات
        xref.lines().drop(2).takeWhile { it.length > 18 }.forEachIndexed { i, line ->
            val off = line.trim().split(" ")[0].toIntOrNull()
            assertNotNull("قفزة xref مش رقم في السطر ${i + 1}", off)
            assertTrue(
                "قفزة xref ${i + 1} مش على كائن: ${text.substring(off!!, minOf(off + 12, text.length))}",
                text.substring(off, minOf(off + 20, text.length)).contains("0 obj")
            )
        }
        FileOutputStream(File(proofDir(), "roshtta.pdf")).use { it.write(pdf) }
    }

    @Test
    fun theLetterheadIsOnTheSheetAndNotABlankTopThird() {
        val page = sheet("Amoxicillin 500mg" to "قرص كل ٨ ساعات")[0]
        // الورقة بتتحمّل بـ getIdentifier؛ لو الصورة مش موجودة الورقة بترجع بيضا،
        // وكل فحوص البكسلات تحتها هتعدي على ورقة فاضية — فالفحص ده بيمنع ده.
        val header = inkIn(page, 0, 0, page.width, 420)
        assertTrue(
            "التلت العلوي من الورقة فاضي — rx_letterhead مش موجودة أو مش بتتحمّل (بكسلات: $header)",
            header > 2000
        )
        assertEquals("عرض الورقة مش 1409 زي rx-canvas.js", 1409, page.width)
        assertEquals("طول الورقة مش 2047 زي rx-canvas.js", 2047, page.height)
    }

    @Test
    fun theNameIsDrawnInCairoAndNotTheSystemFallback() {
        // الخط القديم كان بيرجع لخط النظام في صمت. الملفين لازم يكونوا في الـ assets،
        // وعرض الاسم المرسوم لازم يبقى قريب من قياس نفس الخط — لو رجع لخط تاني العرض يفرق.
        val bold = Typeface.createFromAsset(ctx.assets, "fonts/Cairo-Bold.ttf")
        val regular = Typeface.createFromAsset(ctx.assets, "fonts/Cairo-Regular.ttf")
        assertNotNull("Cairo-Bold مش في assets", bold)
        assertNotNull("Cairo-Regular مش في assets", regular)
        val page = sheet("Amoxicillin 500mg" to "قرص كل ٨ ساعات")[0]
        val box = inkBox(page, 330, 660, 800, 735)
        assertNotNull("اسم الدوا مش مرسوم في أول صف خالص", box)
        val drawn = (box!![1] - box[0]).toFloat()
        val cairo = TextPaint().apply { textSize = 44f; typeface = Typeface.create(bold, Typeface.BOLD_ITALIC) }
        val expected = cairo.measureText("1. Amoxicillin 500mg")
        val off = kotlin.math.abs(drawn - expected) / expected
        assertTrue(
            "عرض الاسم على الورقة $drawn والقياس بخط Cairo $expected — فرق ${(off * 100).toInt()}٪، " +
                "يعني الورقة بترسم بخط تاني (fallback) مش Cairo",
            off < 0.30f
        )
    }

    @Test
    fun theWhatsappButtonOpensWhatsappBusinessAndNeverThePersonalApp() {
        // الفحص على RxShare — نفس الدالة اللي الزرار بينده عليها، مش على الطبقة اللي تحتها
        val intent = RxShare.intent("01000000001", "روشتة عيادة")
        assertNotNull("مفيش intent خالص", intent)
        assertEquals("الروشتة بتفتح واتساب عادي بدل بيزنس", "com.whatsapp.w4b", intent!!.`package`)
        val url = intent.data.toString()
        assertTrue("رقم المريض مش بصيغة دولية: $url", url.startsWith("https://wa.me/201000000001?text="))
        assertTrue("النص فيه مسافة خام، مش متكوّد: $url", !url.contains(" "))
        assertNull("مريض من غير رقم طلع له intent", RxShare.intent("", "روشتة"))
        assertNull("رقم ناقص طلع له intent", RxShare.intent("12345", "روشتة"))
    }
}

package com.drbadr.myclinic.ui

import android.content.Context
import android.graphics.Bitmap
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import com.drbadr.myclinic.core.Prescription
import java.io.ByteArrayOutputStream
import java.util.Locale

/**
 * الطباعة (SPEC 8.3): PDF التطبيق بيعمله بنفسه، وصفحة لكل ورقة، ومقاس الصفحة
 * نسبة الورقة نفسها — من غير قص ومن غير تمديد ومن غير هوامش زيادة، ومفيش صفحة فاضية.
 */
object RxPdf {

    /** PDF فيه صورة الورقة زي ما هي (JPEG/DCTDecode) — مفيش أي إعادة رسم جوه الـ PDF. */
    fun build(jpegs: List<ByteArray>, pxW: Int, pxH: Int, dpi: Float = 300f): ByteArray =
        build(jpegs, pxW, pxH, dpi, jpegs.map { pxW to pxH })

    /**
     * نفس الـ PDF، بس بمقاس صورة حقيقي لكل ورقة.
     *
     * الورقة اللي بتتطبع A4 دايمًا (`pxW/pxH` بتحسب مقاس الصفحة بالنقاط)، لكن الصورة
     * جواها ممكن تكون أقل دقة لما الذاكرة تضيق. قاموس الصورة في الـ PDF لازم يقول
     * المقاس الحقيقي للـ JPEG اللي جواه — مقاس غلط معناه صورة مشوهة أو ملف قارئ
     * بيرفضه، وده بالظبط اللي بيخلي «الملف مش بينزل» أو بينزل مش مقروء.
     */
    fun build(
        jpegs: List<ByteArray>,
        pxW: Int,
        pxH: Int,
        dpi: Float,
        imageSizes: List<Pair<Int, Int>>
    ): ByteArray {
        val w = pxW * 72f / dpi
        val h = pxH * 72f / dpi
        val out = ByteArrayOutputStream()
        val offsets = HashMap<Int, Int>()
        fun put(s: String) = out.write(s.toByteArray(Charsets.ISO_8859_1))
        put("%PDF-1.4\n%\u00E2\u00E3\u00CF\u00D3\n")
        val n = jpegs.size
        val pageIds = jpegs.indices.map { 3 + it * 3 }
        offsets[1] = out.size()
        put("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n")
        offsets[2] = out.size()
        put("2 0 obj\n<< /Type /Pages /Kids [${pageIds.joinToString(" ") { "$it 0 R" }}] /Count $n >>\nendobj\n")
        jpegs.forEachIndexed { i, jpeg ->
            val pid = 3 + i * 3
            val cid = pid + 1
            val iid = pid + 2
            offsets[pid] = out.size()
            put(
                "$pid 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 ${num(w)} ${num(h)}] " +
                    "/Resources << /XObject << /Im0 $iid 0 R >> >> /Contents $cid 0 R >>\nendobj\n"
            )
            val content = "q\n${num(w)} 0 0 ${num(h)} 0 0 cm\n/Im0 Do\nQ\n"
            offsets[cid] = out.size()
            put("$cid 0 obj\n<< /Length ${content.length} >>\nstream\n$content endstream\nendobj\n")
            offsets[iid] = out.size()
            val (iw, ih) = imageSizes.getOrElse(i) { pxW to pxH }
            put(
                "$iid 0 obj\n<< /Type /XObject /Subtype /Image /Width $iw /Height $ih " +
                    "/ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length ${jpeg.size} >>\nstream\n"
            )
            out.write(jpeg)
            put("\nendstream\nendobj\n")
        }
        val xref = out.size()
        val total = 3 + n * 3
        put("xref\n0 $total\n0000000000 65535 f \n")
        for (k in 1 until total) put(String.format(Locale.US, "%010d 00000 n \n", offsets[k] ?: 0))
        put("trailer\n<< /Size $total /Root 1 0 R >>\nstartxref\n$xref\n%%EOF\n")
        return out.toByteArray()
    }

    private fun num(v: Float): String = String.format(Locale.US, "%.2f", v)

    /**
     * طباعة روشتة من أي شاشة — قايمة الروشتات، ملف المريض، وشاشة الروشتة.
     *
     * الورق والاسم والدقة في مكان واحد: قبل كده كل شاشة كانت بتعيد تركيب نفس
     * النداء، وواحدة منها بتنسى السن أو الملاحظات فبتطبع ورقة ناقصة.
     * [age] فاضي = خانة السن تفضل فاضية (SPEC 8.1: ممنوع رقم مخترع).
     */
    fun printRx(
        ctx: Context,
        rx: Prescription,
        age: String?,
        notes: String,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ): Boolean = print(
        ctx = ctx,
        pageCount = RxPaper.pageCount(ctx, rx),
        render = { i, dpi -> RxPaper.a4Page(ctx, rx, age = age, notes = notes, index = i, dpi = dpi) },
        jobName = "روشتة-${rx.patientName}",
        pxW = RxPaper.A4_W_PX,
        pxH = RxPaper.A4_H_PX,
        dpi = 300,
        onResult = onResult
    )

    /**
     * بيطبع ورقة ورقة (SPEC 8.3). الجهاز اللي مفيهوش طابعة أندرويد بيوري «حفظ كـ PDF».
     *
     * [pageCount] عدد الورق، و[render] بيرسم ورقة واحدة بالرقم بتاعها. الورقة مش
     * بتترسم هنا: الطباعة بتنده على [render] جوّه [RxPrintAdapter.onWrite] على خيط
     * خلفي، ورقة ورقة، وبعد ما تتضغط لـ JPEG بتتحرّر. قبل كده الورق كله كان بيترسم
     * على خيط الواجهة قبل الطباعة — الشاشة بتتجمّد وورقة A4 = 34.8 ميجا في الرام.
     */
    fun print(
        ctx: Context,
        pageCount: Int,
        render: (Int, Int) -> Bitmap,
        jobName: String,
        pxW: Int = RxPaper.W,
        pxH: Int = RxPaper.H,
        dpi: Int = 300,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ): Boolean {
        if (pageCount <= 0) return false
        val manager = ctx.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
        // مقاس الصفحة من البكسل ÷ الدقة: 2480×3508 عند 300 = A4 بالظبط (8.27×11.69 بوصة)
        val milW = (pxW / dpi.toFloat() * 1000f).toInt()
        val milH = (pxH / dpi.toFloat() * 1000f).toInt()
        // مقاس مخصّص مش مضمون: خدمة «حفظ كـ PDF» بتاخد مقاساتها من قايمة ورقها، ولو
        // المقاس مش فيها بترجع Letter — وده اللي حصل: الصفحة طلعت 612×792 pt (Letter)
        // والورقة A4، فالطباعة كانت هتطلع متوسطة على ورق A4. الورقة اللي بتتطبع A4
        // (2480×3508 عند 300 دقة = نسبة A4 بالظبط)، فبنعلن ISO_A4 صريح.
        val a4 = PrintAttributes.MediaSize.ISO_A4
        val sameAsA4 = kotlin.math.abs(milW - a4.widthMils) < 30 && kotlin.math.abs(milH - a4.heightMils) < 30
        val media = if (sameAsA4) a4 else PrintAttributes.MediaSize("rx", "روشتة", milW, milH)
        val attrs = PrintAttributes.Builder()
            .setMediaSize(media)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()
        android.util.Log.i(
            "RxPrint",
            "print media=${if (sameAsA4) "ISO_A4" else media.id} ${media.widthMils}x${media.heightMils} mils, " +
                "image=${pxW}x$pxH at $dpi dpi, pages=$pageCount"
        )
        manager.print(jobName, RxPrintAdapter(render, pageCount, pxW, pxH, dpi, onResult), attrs)
        return true
    }

    /**
     * بيبني الـ PDF ويكتبه في المقبض اللي الطابعة بيديه، وبيرجع الورق اللي اتكتب فعلاً.
     *
     * مفصولة عن [PrintDocumentAdapter] عشان تتنادى وتتقاس لوحدها: أندرويد بيدي
     * `WriteResultCallback` بكونستركتر مقفول على الحزمة بتاعته، فاختبار مابيقدرش
     * يعمل واحد. اللي بيتقاس هنا هو اللي بيحدد إذا كان الملف بينزل ولا لأ.
     *
     * بترمي استثناء لو حاجة وقعت — اللي بينده هو اللي بيبلغ الطابعة والشاشة.
     */
    /** أقل دقة بنرجع لها لما الذاكرة تضيق — راجع [RxPaper.a4Page]. */
    const val FALLBACK_DPI = 200

    fun writePages(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        signal: CancellationSignal?,
        render: (Int, Int) -> Bitmap,
        pageCount: Int,
        pxW: Int,
        pxH: Int,
        dpi: Int
    ): Array<PageRange> {
        signal?.throwIfCanceled()
        // الورق اللي الطابعة طلبته بالظبط — مش كله على طول
        val wanted = RxPages.wanted(pages, pageCount)
        if (wanted.isEmpty()) throw IllegalStateException("الطابعة طلبت ورق مش موجود")
        // ورقة ورقة: نرسم، نضغط، نحرّر — الرام فيها ورقة واحدة في أي لحظة
        val sizes = ArrayList<Pair<Int, Int>>(wanted.size)
        val fellBack = ArrayList<Int>()
        val jpegs = collectJpegs(render, wanted, dpi, signal, sizes, fellBack)
        if (fellBack.isNotEmpty()) {
            // مفيش رجوع صامت لدقة أقل: السطر ده هو اللي بيقول في الجولة الجاية
            // الورقة طلعت على أي مقاس.
            android.util.Log.w(
                "RxPrint",
                "pages ${fellBack.joinToString()} printed at ${FALLBACK_DPI}dpi after OutOfMemoryError at ${dpi}dpi"
            )
        }
        val pdf = build(jpegs, pxW, pxH, dpi.toFloat(), sizes)
        // AutoCloseOutputStream هو اللي بيقفل الملف بالطريقة اللي أندرويد بيتوقعها.
        ParcelFileDescriptor.AutoCloseOutputStream(destination).use { out ->
            out.write(pdf)
            out.flush()
        }
        android.util.Log.i(
            "RxPrint",
            "pdf bytes written: ${pdf.size} for pages ${wanted.joinToString()}" +
                if (fellBack.isEmpty()) "" else ", ${fellBack.size} of them at ${FALLBACK_DPI}dpi"
        )
        return RxPages.rangesOf(wanted)
    }


    /**
     * نفس الورق اللي بيتطبع، بس كملف جوه التطبيق — لزرار «حفظ PDF».
     *
     * ليه ده موجود والطباعة موجودة: الطباعة بتسلم الملف لخدمة الطباعة في النظام،
     * والملف بعد كده في إيد النظام (مكان الحفظ، الإشعار، والصلاحيات). لو الجهاز
     * ماعندهوش خدمة «حفظ كـ PDF» أو رفضت الحفظ، الدكتور مش لاقي حاجة خالص. المسار
     * ده بيكتب الملف بنفسه، فبيوصل مهما كان الجهاز.
     */
    fun pdfFor(ctx: Context, rx: Prescription, age: String?, notes: String): ByteArray {
        val count = RxPaper.pageCount(ctx, rx)
        if (count <= 0) throw IllegalStateException("مفيش ورقة تترسم في الروشتة")
        val render: (Int, Int) -> Bitmap = { i, dpi -> RxPaper.a4Page(ctx, rx, age, notes, i, dpi) }
        val sizes = ArrayList<Pair<Int, Int>>(count)
        val fellBack = ArrayList<Int>()
        val jpegs = collectJpegs(render, (0 until count).toList(), 300, null, sizes, fellBack)
        return build(jpegs, RxPaper.A4_W_PX, RxPaper.A4_H_PX, 300f, sizes)
    }

    /** بيرسم الورق المطلوب ويضغطه، ويرجع مع كل صورة مقاسها الحقيقي. */
    private fun collectJpegs(
        render: (Int, Int) -> Bitmap,
        wanted: List<Int>,
        dpi: Int,
        signal: CancellationSignal?,
        sizes: MutableList<Pair<Int, Int>>,
        fellBack: MutableList<Int>
    ): List<ByteArray> {
        val jpegs = ArrayList<ByteArray>(wanted.size)
        for (i in wanted) {
            signal?.throwIfCanceled()
            val bmp = renderSheet(render, i, dpi, fellBack)
            val bytes = ByteArrayOutputStream()
            val ok = bmp.compress(Bitmap.CompressFormat.JPEG, 93, bytes)
            sizes.add(bmp.width to bmp.height)
            bmp.recycle()
            if (!ok) throw IllegalStateException("الورقة ${i + 1} ماتحولتش لصورة")
            jpegs.add(bytes.toByteArray())
        }
        return jpegs
    }

    /**
     * ورقة واحدة، وبمقاس أصغر لو الذاكرة رفضت المقاس الكبير.
     *
     * أندرويد بيرمي `OutOfMemoryError` من `createBitmap` لما الرام تخلص — وهي مش
     * استثناء عادي، فبتتلقط هنا بالذات. محاولة واحدة بس على الدقة الأقل: محاولتين
     * على نفس المقاس معناها إن الشغل هيعلّق أطول والنتيجة نفسها.
     */
    private fun renderSheet(
        render: (Int, Int) -> Bitmap,
        index: Int,
        dpi: Int,
        fellBack: MutableList<Int>
    ): Bitmap {
        return try {
            render(index, dpi)
        } catch (e: OutOfMemoryError) {
            if (dpi <= FALLBACK_DPI) {
                throw IllegalStateException(
                    "الورقة ${index + 1} مش عارفة تترسم: الذاكرة خلصت حتى عند ${FALLBACK_DPI} نقطة",
                    e
                )
            }
            android.util.Log.w(
                "RxPrint",
                "page ${index + 1}: OutOfMemoryError at ${dpi}dpi, retrying at ${FALLBACK_DPI}dpi"
            )
            val smaller = try {
                render(index, FALLBACK_DPI)
            } catch (e2: OutOfMemoryError) {
                throw IllegalStateException(
                    "الورقة ${index + 1} مش عارفة تترسم: الذاكرة خلصت عند $dpi و$FALLBACK_DPI نقطة",
                    e2
                )
            }
            fellBack.add(index)
            smaller
        }
    }
}

/**
 * الورق اللي الطابعة طلبته بالظبط.
 *
 * `onWrite` بيوصله الورق المطلوب: `null` = كله، أو مدى صفحات (اللي بيحصل لما الدكتور
 * يغيّر مقاس الورق أو عدد النسخ في شاشة الطباعة). الكود القديم كان بيرسم الورق كله
 * وبيرد `ALL_PAGES` دايمًا، وده مخالف للعقد: الطابعة بتبني الـ PDF من الورق اللي
 * طلبته هي، فممكن يطلع ملف مش على المقاس اللي في إيدها أو مفيش ملف خالص.
 */
internal object RxPages {

    /** أرقام الورق المطلوبة، بالترتيب، من غير تكرار وواقفة عند آخر ورقة موجودة. */
    fun wanted(pages: Array<out PageRange>?, count: Int): List<Int> {
        if (count <= 0) return emptyList()
        if (pages.isNullOrEmpty()) return (0 until count).toList()
        if (pages.any { it == PageRange.ALL_PAGES }) return (0 until count).toList()
        val out = sortedSetOf<Int>()
        for (r in pages) {
            if (r.start < 0 || r.end < r.start) continue
            for (i in r.start..r.end) if (i < count) out.add(i)
        }
        return out.toList()
    }

    /** نفس الأرقام مرجوعة لشكل مدى: [0,1,2,5] -> (0,2) و(5,5). */
    fun rangesOf(indices: List<Int>): Array<PageRange> {
        if (indices.isEmpty()) return emptyArray()
        val out = ArrayList<PageRange>()
        var start = indices.first()
        var prev = start
        for (i in indices.drop(1)) {
            if (i == prev + 1) {
                prev = i
            } else {
                out.add(PageRange(start, prev))
                start = i
                prev = i
            }
        }
        out.add(PageRange(start, prev))
        return out.toTypedArray()
    }
}

/** بيرسم الورق ويكتب الـ PDF على الخيط الخلفي اللي أندرويد بيديه للطباعة. */
internal class RxPrintAdapter(
    private val render: (Int, Int) -> Bitmap,
    private val pageCount: Int,
    private val pxW: Int,
    private val pxH: Int,
    private val dpi: Int,
    private val onResult: (Boolean, String?) -> Unit = { _, _ -> }
) : PrintDocumentAdapter() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onLayout(
        old: PrintAttributes?,
        new: PrintAttributes?,
        signal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: android.os.Bundle?
    ) {
        android.util.Log.i("RxPrint", "layout: $pageCount page(s), ${pxW}x$pxH px")
        val info = PrintDocumentInfo.Builder("روشتة.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_PHOTO)
            .setPageCount(pageCount)
            .build()
        callback.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        signal: CancellationSignal?,
        callback: WriteResultCallback
    ) {
        scope.launch {
            android.util.Log.i(
                "RxPrint",
                "onWrite: ${pages?.joinToString() ?: "all"} range(s), " +
                    "dest stat=${runCatching { destination.statSize }.getOrDefault(-1L)}"
            )
            try {
                val written = RxPdf.writePages(pages, destination, signal, render, pageCount, pxW, pxH, dpi)
                callback.onWriteFinished(written)
                onResult(true, null)
            } catch (e: Exception) {
                // الخطأ بيتكتب بنوعه ورسالته: السجل ده هو اللي هيتبعت من موبايله لو الطابعة علّقت
                android.util.Log.e(
                    "RxPrint",
                    "print write failed: ${e.javaClass.simpleName}: ${e.message} " +
                        "(pages=$pageCount, px=${pxW}x$pxH, dpi=$dpi)",
                    e
                )
                runCatching { callback.onWriteFailed(e.message ?: "الكتابة وقفت قبل ما تخلص") }
                onResult(false, e.message ?: e.javaClass.simpleName)
            }
        }
    }

    override fun onFinish() {
        scope.cancel()
    }
}

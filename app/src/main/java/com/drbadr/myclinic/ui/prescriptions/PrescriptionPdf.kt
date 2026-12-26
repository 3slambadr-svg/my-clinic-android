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
import java.io.ByteArrayOutputStream
import java.util.Locale

/**
 * الطباعة (SPEC 8.3): PDF التطبيق بيعمله بنفسه، وصفحة لكل ورقة، ومقاس الصفحة
 * نسبة الورقة نفسها — من غير قص ومن غير تمديد ومن غير هوامش زيادة، ومفيش صفحة فاضية.
 */
object RxPdf {

    /** PDF فيه صورة الورقة زي ما هي (JPEG/DCTDecode) — مفيش أي إعادة رسم جوه الـ PDF. */
    fun build(jpegs: List<ByteArray>, pxW: Int, pxH: Int, dpi: Float = 300f): ByteArray {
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
            put(
                "$iid 0 obj\n<< /Type /XObject /Subtype /Image /Width $pxW /Height $pxH " +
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
        render: (Int) -> Bitmap,
        jobName: String,
        pxW: Int = RxPaper.W,
        pxH: Int = RxPaper.H,
        dpi: Int = 300
    ): Boolean {
        if (pageCount <= 0) return false
        val manager = ctx.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
        // مقاس الصفحة من البكسل ÷ الدقة: 2480×3508 عند 300 = A4 بالظبط (8.27×11.69 بوصة)
        // لو الطابعة علّقت وهي بتستقبل الشغل (واي فاي أو بلوتوث، والورقة 17 ميجا)،
        // أول حاجة تتجرب دقة 200 للشغل ده — مش إعادة تصميم الورقة.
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
            "print media=${if (sameAsA4) "ISO_A4" else media.id} ${media.widthMils}x${media.heightMils} mils, image=${pxW}x$pxH at $dpi dpi, pages=$pageCount"
        )
        manager.print(jobName, RxPrintAdapter(render, pageCount, pxW, pxH, dpi), attrs)
        return true
    }
}

/** بيرسم الورق ويكتب الـ PDF على الخيط الخلفي اللي أندرويد بيديه للطباعة. */
private class RxPrintAdapter(
    private val render: (Int) -> Bitmap,
    private val pageCount: Int,
    private val pxW: Int,
    private val pxH: Int,
    private val dpi: Int
) : PrintDocumentAdapter() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onLayout(
        old: PrintAttributes?,
        new: PrintAttributes?,
        signal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: android.os.Bundle?
    ) {
        // سطر واحد بيقول إن التطبيق استلم الشغل: من غيره بنفضل نخمّن هل الشغل وصل ولا لأ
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
            android.util.Log.i("RxPrint", "onWrite: ${pages?.size ?: 0} range(s), dest stat=${runCatching { destination.statSize }.getOrDefault(-1L)}")
            try {
                signal?.throwIfCanceled()
                // ورقة ورقة: نرسم، نضغط، نحرّر — الرام فيها ورقة واحدة في أي لحظة
                val jpegs = ArrayList<ByteArray>(pageCount)
                for (i in 0 until pageCount) {
                    signal?.throwIfCanceled()
                    val bmp = render(i)
                    val bytes = ByteArrayOutputStream()
                    val ok = bmp.compress(Bitmap.CompressFormat.JPEG, 93, bytes)
                    bmp.recycle()
                    if (!ok) throw IllegalStateException("الورقة ${i + 1} ماتحولتش لصورة")
                    jpegs.add(bytes.toByteArray())
                }
                val pdf = RxPdf.build(jpegs, pxW, pxH, dpi.toFloat())
                // AutoCloseOutputStream هو اللي بيقفل الملف بالطريقة اللي أندرويد بيتوقعها.
                // FileOutputStream على الـ descriptor نفسه بيقفل المقبض تحت إيد الـ spooler،
                // وده اللي بيخلي الشغل «يخلص» من غير ملف.
                ParcelFileDescriptor.AutoCloseOutputStream(destination).use { out ->
                    out.write(pdf)
                    out.flush()
                }
                android.util.Log.i("RxPrint", "pdf bytes written: ${pdf.size}")
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                // الخطأ بيتكتب بنوعه ورسالته: السجل ده هو اللي هيتبعت من موبايله لو الطابعة علّقت
                android.util.Log.e(
                    "RxPrint",
                    "print write failed: ${e.javaClass.simpleName}: ${e.message} " +
                        "(pages=$pageCount, px=${pxW}x$pxH, dpi=$dpi)",
                    e
                )
                callback.onWriteFailed(e.message ?: "الكتابة وقفت قبل ما تخلص")
            }
        }
    }

    override fun onFinish() {
        scope.cancel()
    }
}

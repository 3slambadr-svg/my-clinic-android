package com.drbadr.myclinic.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Prescription
import java.util.Locale

/**
 * ورقة الروشتة — نفس رسمة الصفحة (`rx-canvas.js` في ريبو clinic-app)، رقم برقم.
 * ده المرجع: الورقة فيها الهيدر واللوجو وحرف الـ R والخطوط، والتطبيق **مش بيرسم هيدر
 * ولا لوجو ولا عنوان ولا تليفون**. اللي بيرسمه بس: اسم المريض، السن، التاريخ، الأدوية،
 * الملاحظات، ورقم الصفحة. أي هيدر بيتضاف هنا بيتطبع مرتين.
 */
object RxPaper {
    const val W = 1409
    const val H = 2047
    private const val INK = 0xFF16232B.toInt()
    private const val RULE = 0x8C967E4A.toInt()
    private const val PAGE_NO = 0xFF7A7A7A.toInt()
    private const val AR = "ar"

    // أرقام rx-canvas.js زي ما هي (بكسل على 1409×2047)
    private const val ROW_LEFT = 330f
    private const val ROW_RIGHT = 1240f
    private const val NAME_SIZE = 44f
    private const val DOSE_SIZE = 34f
    private const val ROW_H = 138f
    private const val DOSE_LINE_H = 44f
    private const val START_Y = 712f
    private const val MAX_BLOCK_H = 1010f

    fun letterhead(ctx: Context): Bitmap {
        val id = ctx.resources.getIdentifier("rx_letterhead", "drawable", ctx.packageName)
        val raw = if (id != 0) BitmapFactory.decodeResource(ctx.resources, id) else null
        val sized = when {
            raw == null -> Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
                .apply { eraseColor(Color.WHITE) }
            raw.width == W && raw.height == H -> raw
            else -> Bitmap.createScaledBitmap(raw, W, H, true)
        }
        return sized.copy(Bitmap.Config.ARGB_8888, true) ?: sized
    }

    /**
     * خط الورقة: Cairo من `assets/fonts` (نفس خط الصفحة)، وإلا خط النظام.
     *
     * الملفين بقوا في الريبو فعلاً (`app/src/main/assets/fonts/Cairo-Regular.ttf`
     * و`Cairo-Bold.ttf`). قبل كده النداء كان جوّه `runCatching` ومفيش مجلد `assets`
     * أصلاً، فالورقة كانت بتطلع بخط النظام والتطبيق ساكت — يعني بيقول في الكود إنه
     * بيرسم بـCairo وهو مش بيرسم. لو الملف اختفى تاني، السطر بيتكتب في لوج النظام
     * بالاسم (مش سكوت)، والورقة بتطلع بخط النظام عشان ماتطلعش فاضية.
     *
     * الوجه بيتختار من الملف نفسه (Bold / Regular)، واللي بنطلبه من أندرويد هو
     * **الميل بس**: لو طلبنا BOLD على ملف عريض أصلاً، أندرويد بيعرّض فوق العريض
     * والاسم بيطلع أتخن من اللي في الصفحة. وCairo مالوش وجه مائل، فالميل بيتعمل
     * على الوجه اللي فوقه زي ما الـ canvas بيعمله بالظبط.
     */
    private val faces = java.util.concurrent.ConcurrentHashMap<Boolean, Typeface>()

    private fun typeface(ctx: Context, bold: Boolean, italic: Boolean): Typeface {
        val base = faces.getOrPut(bold) {
            val file = if (bold) "fonts/Cairo-Bold.ttf" else "fonts/Cairo-Regular.ttf"
            val cairo = runCatching { Typeface.createFromAsset(ctx.assets, file) }.getOrNull()
            if (cairo == null) {
                android.util.Log.e("RxPaper", "خط الورقة مش موجود: assets/$file — الورقة هتطلع بخط النظام")
                Typeface.SANS_SERIF
            } else cairo
        }
        return Typeface.create(base, if (italic) Typeface.ITALIC else Typeface.NORMAL)
    }

    private fun paint(ctx: Context, size: Float, bold: Boolean = false, italic: Boolean = false): TextPaint {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
        p.textSize = size
        p.color = INK
        p.textLocale = Locale(AR)
        p.typeface = typeface(ctx, bold, italic)
        return p
    }

    /** لفّ النص على عرض معيّن، كلمة كلمة — نفس wrapText في الصفحة. */
    private fun wrap(text: String, p: TextPaint, maxW: Float): List<String> {
        val words = text.split(" ").filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        val lines = mutableListOf<String>()
        var cur = ""
        for (w in words) {
            val t = if (cur.isEmpty()) w else "$cur $w"
            if (cur.isNotEmpty() && p.measureText(t) > maxW) { lines.add(cur); cur = w } else cur = t
        }
        if (cur.isNotEmpty()) lines.add(cur)
        return lines
    }

    private class Row(
        val label: String,
        val namePaint: TextPaint,
        val dosePaint: TextPaint,
        val doseLines: List<String>,
        val height: Float
    )

    private fun row(ctx: Context, index: Int, drugEn: String, doseAr: String): Row {
        val label = "${index + 1}. ${drugEn.trim()}"
        val availAll = ROW_RIGHT - ROW_LEFT
        var size = NAME_SIZE
        var p = paint(ctx, size, bold = true, italic = true)
        p.textLocale = Locale.US
        while (size > 26f && p.measureText(label) > availAll * 0.60f) {
            size -= 2f
            p = paint(ctx, size, bold = true, italic = true)
            p.textLocale = Locale.US
        }
        val nameW = p.measureText(label)
        // عرض الجرعة بيعتمد على عرض الاسم — زي الصفحة بالظبط
        val doseMax = maxOf(240f, availAll - nameW - 60f)
        val dosePaint = paint(ctx, DOSE_SIZE)
        val doseLines = wrap(doseAr.trim(), dosePaint, doseMax)
        val h = ROW_H + maxOf(0, doseLines.size - 1) * DOSE_LINE_H
        return Row(label, p, dosePaint, doseLines, h)
    }

    /** التاريخ المطبوع: 16 / 12 / 2026 — بمسافة حوالين الشرطة، مش 16/12/2026 ملزوقة. */
    fun dateSpaced(at: java.time.Instant): String = Fmt.date(at).replace("/", " / ")

    /**
     * تقسيم الأدوية على الورق — نفس `paginate` في الصفحة: بنحسب ارتفاع كل سطر
     * الأول، وبعدين بنقطع قبل ما السطر الجديد يعدّي سعة الورقة. ممنوع دوا يتقطع
     * بين ورقتين، عشان كده التقطيع على حدود السطور مش على ارتفاع ثابت.
     */
    private fun layout(ctx: Context, rx: Prescription): List<List<Row>> {
        val rows = rx.lines
            .filter { it.drugEn.isNotBlank() }
            .mapIndexed { i, l -> row(ctx, i, l.drugEn, l.doseAr) }
        val split = mutableListOf<MutableList<Row>>()
        var current = mutableListOf<Row>()
        var used = 0f
        for (r in rows) {
            if (used + r.height > MAX_BLOCK_H && current.isNotEmpty()) {
                split.add(current); current = mutableListOf(); used = 0f
            }
            current.add(r); used += r.height
        }
        split.add(current)
        return split
    }

    /**
     * عدد ورق الطباعة من غير ما نرسم ورقة واحدة. الطباعة محتاجة الرقم ده قبل
     * ما ترسم (PrintDocumentInfo)، ورسم الورق كله مقدمًا هو اللي كان بياكل الرام.
     */
    fun pageCount(ctx: Context, rx: Prescription): Int = layout(ctx, rx).size

    /** الورق الناتج: ورقة لكل صفحة، بنفس مقاس الورقة. ممنوع دوا يتقطع بين ورقتين. */
    fun pages(
        ctx: Context,
        rx: Prescription,
        age: String?,
        notes: String,
        scale: Float = 1f
    ): List<Bitmap> {
        val split = layout(ctx, rx)
        val base = letterhead(ctx)
        return split.mapIndexed { i, pageRows ->
            drawPage(ctx, base, rx, age, notes, pageRows, i, split.size, scale)
        }
    }

    private fun drawPage(
        ctx: Context,
        base: Bitmap,
        rx: Prescription,
        age: String?,
        notes: String,
        rows: List<Row>,
        page: Int,
        total: Int,
        scale: Float = 1f
    ): Bitmap {
        // بنرسم على مقاس الورقة مضروب في scale، والقلم بيتحرك في إحداثيات rx-canvas.js
        // زي ما هي — كده الطباعة بتطلع بنفس الشكل بس بدقة أعلى (نص حاد مش صورة مكبّرة).
        val w = (W * scale).toInt()
        val h = (H * scale).toInt()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawBitmap(
            base, null, RectF(0f, 0f, w.toFloat(), h.toFloat()),
            Paint(Paint.FILTER_BITMAP_FLAG)
        )
        c.scale(scale, scale)

        // الاسم: محاذي يمين عند 1120، أساس 468
        val nameP = paint(ctx, 46f, bold = true)
        nameP.textAlign = Paint.Align.RIGHT
        c.drawText(rx.patientName, 1120f, 468f, nameP)

        // السن في خانته لو مسجّل؛ مش مسجّل = الخانة فاضية، ممنوع رقم مخترع
        if (!age.isNullOrBlank()) {
            val ageP = paint(ctx, 40f, bold = true)
            ageP.textAlign = Paint.Align.RIGHT
            ageP.textLocale = Locale.US
            c.drawText(age, 436f, 468f, ageP)
        }

        // التاريخ: نغطي المطبوع في الورقة الأول، وبعدين نكتب تاريخنا في نص المستطيل
        c.drawRect(596f, 498f, 596f + 546f, 498f + 98f, Paint().apply { color = Color.WHITE })
        val dateP = paint(ctx, 46f, bold = true)
        dateP.textAlign = Paint.Align.CENTER
        dateP.textLocale = Locale.US
        c.drawText(dateSpaced(rx.at), 868f, 574f, dateP)

        // لوحة بيضا تحت الأدوية عشان الخطوط المطبوعة في الورقة ماتلغبطش النص
        if (rows.isNotEmpty()) {
            val blockH = rows.sumOf { it.height.toDouble() }.toFloat()
            val panel = Paint().apply { color = Color.WHITE; alpha = (0.92f * 255).toInt() }
            c.drawRect(ROW_LEFT - 14f, START_Y - 62f, ROW_RIGHT + 14f, START_Y - 62f + blockH + 6f, panel)
        }

        val rule = Paint().apply { color = RULE; strokeWidth = 1.6f }
        var y = START_Y
        for (r in rows) {
            // الاسم الإنجليزي من الشمال، LTR لوحده
            c.drawText(r.label, ROW_LEFT, y, r.namePaint)
            // الجرعة العربي من اليمين، على نفس السطر (أساس +34)
            val doseP = r.dosePaint
            doseP.textAlign = Paint.Align.RIGHT
            r.doseLines.forEachIndexed { i, ln ->
                c.drawText(ln, ROW_RIGHT, y + 34f + i * DOSE_LINE_H, doseP)
            }
            val n = maxOf(1, r.doseLines.size)
            val ry = y + 34f + (n - 1) * DOSE_LINE_H + 30f
            c.drawLine(ROW_LEFT, ry, ROW_RIGHT, ry, rule)
            y += r.height
        }

        // الملاحظات: آخر صفحة بس، آخر سطر عند 1730، واللي فوقه بيطلع لفوق 44 لكل سطر
        if (notes.isNotBlank() && page == total - 1) {
            val notesP = paint(ctx, DOSE_SIZE)
            notesP.textAlign = Paint.Align.RIGHT
            val lines = wrap("ملاحظات: " + notes.trim(), notesP, ROW_RIGHT - ROW_LEFT)
            lines.forEachIndexed { i, ln ->
                c.drawText(ln, ROW_RIGHT, 1730f - (lines.size - 1 - i) * DOSE_LINE_H, notesP)
            }
        }

        if (total > 1) {
            val pageP = paint(ctx, 28f)
            pageP.color = PAGE_NO
            pageP.textAlign = Paint.Align.LEFT
            c.drawText("صفحة ${page + 1} من $total", 90f, 1752f, pageP)
        }
        return bmp
    }

    // ---- الطباعة على A4 ----

    const val A4_W_PX = 2480   // 210mm × 300dpi
    const val A4_H_PX = 3508   // 297mm × 300dpi

    /**
     * ورقة طباعة واحدة (صفحة رقم [index]): نفس ورقة الواتساب بالظبط (هيدر العيادة
     * المطبوع في الصورة، من غير أي هيدر مرسوم فوقه)، بس على ورقة A4 حقيقية
     * 2480×3508 عند 300dpi، والورقة بتتملى على الورقة كلها **زي طباعة الصفحة**:
     * كود الطباعة في الصفحة (`@media print` في `styles.css`) بيمدّد الصورة على
     * 210×297 بالظبط، ومابيسيبش شريط أبيض على الجناب.
     *
     * الرسم بيتم على مقاس الطباعة نفسه (مش تكبير صورة)، فالنص بيطلع حاد.
     *
     * **ورقة واحدة في المرة، مش الورق كله**: ورقة A4 عند 300dpi = 34.8 ميجا في
     * الرام. روشتة 3 ورق كانت بتترسم كلها قبل الطباعة = 105 ميجا، وده اللي بيوقف
     * الطباعة على تليفونه قبل أول بايت. اللي بيطبع بينده على الدالة دي ورقة ورقة.
     */
    /**
     * ورقة A4 جاهزة للطباعة عند دقة معيّنة.
     *
     * [dpi] مش تزيين: 300 هي الافتراضي، و200 هي اللي بتتنادى لما الذاكرة تضيق
     * (ورقة 300 = 34.8 ميجا، وورقة 200 = 15.5 ميجا). الورقة المصدر أصلها 1409×2047،
     * فـ200 بتكبّرها 1.14 مرة و300 بتكبّرها 1.7 مرة — يعني 200 مش أوضح ولا أوحش
     * بفرق يبان على ورق، بس نص الرام.
     */
    fun a4Page(
        ctx: Context,
        rx: Prescription,
        age: String?,
        notes: String,
        index: Int,
        dpi: Int = 300
    ): Bitmap {
        val split = layout(ctx, rx)
        val i = index.coerceIn(0, split.size - 1)
        val w = Math.round(210f * dpi / 25.4f)
        val h = Math.round(297f * dpi / 25.4f)
        val scale = h / H.toFloat()
        val base = letterhead(ctx)
        val inner = drawPage(ctx, base, rx, age, notes, split[i], i, split.size, scale)
        base.recycle()
        val sheet = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(sheet)
        c.drawColor(Color.WHITE)
        // الورقة بتتمدّد على الورقة كلها زي طباعة الصفحة. قبل كده كانت بتتحط بنسبها
        // في نص الورقة، فكان بيطلع شريط أبيض 2.8 مم يمين وشمال — والصفحة مابتعملش
        // كده (`.rx-sheet-page img{width:100%;height:100%}` بتملا الورقة). الطباعة
        // اللي في إيد الدكتور لازم تطلع زي اللي شافها على الشاشة وفي الصفحة.
        c.drawBitmap(
            inner, null, RectF(0f, 0f, w.toFloat(), h.toFloat()),
            Paint(Paint.FILTER_BITMAP_FLAG)
        )
        inner.recycle()
        return sheet
    }

    /** مقاس ورقة A4 بالبكسل عند دقة معيّنة — نفس الحساب اللي في [a4Page]. */
    fun a4WidthPx(dpi: Int): Int = Math.round(210f * dpi / 25.4f)
    fun a4HeightPx(dpi: Int): Int = Math.round(297f * dpi / 25.4f)
}

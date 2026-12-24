package com.drbadr.myclinic.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Prescription
import java.util.Locale

/**
 * ورقة الروشتة (SPEC 8.1 و8.2) — الرسم على ورقته الحقيقية.
 *
 * الورقة نفسها فيها الهيدر واللوجو وحرف الـ R والخطوط، فالتطبيق **مش بيرسم هيدر
 * ولا لوجو ولا عنوان ولا تليفون**. اللي بيرسمه بس: اسم المريض، السن، التاريخ،
 * الأدوية، الملاحظات، ورقم الصفحة. أي هيدر بيتضاف هنا بيتطبع مرتين.
 *
 * كل الإحداثيات كسور من عرض/طول الورقة (1409×2047) مش بكسل ثابت، عشان تفضل صح
 * على أي شاشة وأي كثافة.
 */
object RxPaper {
    const val W = 1409
    const val H = 2047
    private const val INK = 0xFF16232B.toInt()
    private const val RULE = 0x8C967E4A.toInt()
    private const val ARABIC = "ar"

    // الكسور من جدول SPEC 8.1
    private const val NAME_X = 0.795f
    private const val AGE_X = 0.309f
    private const val HEAD_BASE = 0.229f
    private const val DATE_BOX_X = 0.423f
    private const val DATE_BOX_Y = 0.243f
    private const val DATE_BOX_W = 0.388f
    private const val DATE_BOX_H = 0.048f
    private const val DATE_X = 0.616f
    private const val DATE_BASE = 0.280f
    private const val COL_X = 0.234f
    private const val COL_END = 0.880f
    private const val FIRST_BASE = 0.348f
    private const val BLOCK_MAX = 0.493f
    private const val LINE_H = 0.0674f
    private const val DOSE_EXTRA = 0.0215f
    private const val NAME_SIZE = 0.0312f
    private const val DOSE_SIZE = 0.0241f
    private const val PANEL_X = 0.2243f
    private const val PANEL_Y = 0.3175f
    private const val PANEL_W = 0.6657f
    private const val NOTES_BASE = 0.845f
    private const val PAGE_NO_X = 0.064f
    private const val PAGE_NO_BASE = 0.856f

    /** الورق: صورته الحقيقية لو موجودة، وإلا ورقة بيضا بنفس المقاس (من غير أي هيدر مرسوم). */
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

    private fun paint(size: Float, bold: Boolean = false, italic: Boolean = false): TextPaint {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
        p.textSize = size
        p.color = INK
        p.textLocale = Locale(ARABIC)
        p.typeface = Typeface.create(
            Typeface.SANS_SERIF,
            if (bold && italic) Typeface.BOLD_ITALIC else if (bold) Typeface.BOLD else Typeface.NORMAL
        )
        return p
    }

    /** نص واحد بيتحول لبلوك ملفوف: الجرعة العربي بتلف على عرض عمود الأدوية. */
    private fun wrap(text: String, p: TextPaint, width: Int): StaticLayout =
        StaticLayout.Builder
            .obtain(text, 0, text.length, p, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(false)
            .build()

    private class Line(
        val number: Int,
        val name: String,
        val namePaint: TextPaint,
        val dose: StaticLayout,
        val height: Int,
        val baseline: Float
    )

    /** سطر واحد: الرقم + الاسم على الشمال (LTR)، والجرعة على اليمين، والخط الرفيع تحته. */
    private fun line(index: Int, drugEn: String, doseAr: String): Line {
        val columnW = (COL_END - COL_X) * W
        var size = NAME_SIZE * W
        val name = drugEn.trim()
        var p = paint(size, bold = true, italic = true)
        p.textLocale = Locale.US
        while (p.measureText("${index + 1}. $name") > columnW * 0.60f && size > 26f) {
            size -= 2f
            p = paint(size, bold = true, italic = true)
            p.textLocale = Locale.US
        }
        val dose = wrap(doseAr.trim(), paint(DOSE_SIZE * W), columnW.toInt())
        val extra = (dose.lineCount - 1) * (DOSE_EXTRA * H)
        return Line(index + 1, name, p, dose, (LINE_H * H + extra).toInt(), 0f)
    }

    /** التاريخ المطبوع: 16 / 12 / 2026 — بمسافة حوالين الشرطة، مش 16/12/2026 ملزوقة. */
    fun dateSpaced(at: java.time.Instant): String = Fmt.date(at).replace("/", " / ")

    /**
     * الورق الناتج: ورقة لكل صفحة، بمقاس الورقة بالظبط. الأدوية بتتقسم على الورق
     * بحد أقصى 1010 بكسل للبلوك، وممنوع دوا يتقطع بين ورقتين.
     */
    fun pages(ctx: Context, rx: Prescription, age: String?, notes: String): List<Bitmap> {
        val lines = rx.lines
            .filter { it.drugEn.isNotBlank() }
            .mapIndexed { i, l -> line(i, l.drugEn, l.doseAr) }
        val capacity = (BLOCK_MAX * H).toInt()
        val split = mutableListOf<MutableList<Line>>()
        var current = mutableListOf<Line>()
        var used = 0
        for (l in lines) {
            if (used + l.height > capacity && current.isNotEmpty()) {
                split.add(current); current = mutableListOf(); used = 0
            }
            current.add(l); used += l.height
        }
        split.add(current)
        val base = letterhead(ctx)
        return split.mapIndexed { i, pageLines -> drawPage(base, rx, age, notes, pageLines, i, split.size) }
    }

    private fun drawPage(
        base: Bitmap,
        rx: Prescription,
        age: String?,
        notes: String,
        lines: List<Line>,
        page: Int,
        total: Int
    ): Bitmap {
        val bmp = base.copy(Bitmap.Config.ARGB_8888, true) ?: base
        val c = Canvas(bmp)
        val colX = COL_X * W
        val colEnd = COL_END * W
        val columnW = colEnd - colX

        if (lines.isNotEmpty()) {
            val h = lines.sumOf { it.height }.coerceAtMost((BLOCK_MAX * H).toInt())
            val panel = Paint().apply { color = Color.WHITE; alpha = (0.92f * 255).toInt() }
            c.drawRect(PANEL_X * W, PANEL_Y * H, PANEL_X * W + PANEL_W * W, PANEL_Y * H + h + 6f, panel)
        }

        // التاريخ: نغطي المطبوع في الورقة الأول، وبعدين نكتب تاريخنا في نص المستطيل
        val box = Paint().apply { color = Color.WHITE }
        c.drawRect(
            DATE_BOX_X * W, DATE_BOX_Y * H,
            DATE_BOX_X * W + DATE_BOX_W * W, DATE_BOX_Y * H + DATE_BOX_H * H, box
        )
        val dateP = paint(46f, bold = true)
        dateP.textAlign = Paint.Align.CENTER
        dateP.textLocale = Locale.US
        c.drawText(dateSpaced(rx.at), DATE_X * W, DATE_BASE * H, dateP)

        val nameP = paint(46f, bold = true)
        nameP.textAlign = Paint.Align.RIGHT
        c.drawText(rx.patientName, NAME_X * W, HEAD_BASE * H, nameP)

        // السن في خانته لو مسجّل؛ مش مسجّل = الخانة فاضية، ممنوع رقم مخترع
        if (!age.isNullOrBlank()) {
            val ageP = paint(40f, bold = true)
            ageP.textAlign = Paint.Align.RIGHT
            ageP.textLocale = Locale.US
            c.drawText(age, AGE_X * W, HEAD_BASE * H, ageP)
        }

        val rule = Paint().apply { color = RULE; strokeWidth = 1.6f }
        var y = FIRST_BASE * H
        for (l in lines) {
            c.drawText("${l.number}. ${l.name}", colX, y, l.namePaint)
            c.save()
            c.translate(colX, y - l.dose.getLineBaseline(0))
            l.dose.draw(c)
            c.restore()
            val ruleY = y + (l.dose.lineCount - 1) * (DOSE_EXTRA * H) + 18f
            c.drawLine(colX, ruleY, colEnd, ruleY, rule)
            y += l.height
        }

        if (page == total - 1 && notes.isNotBlank()) {
            val layout = wrap(notes.trim(), paint(34f), columnW.toInt())
            c.save()
            c.translate(colX, NOTES_BASE * H - layout.getLineBaseline(layout.lineCount - 1))
            layout.draw(c)
            c.restore()
        }

        if (total > 1) {
            val p = paint(28f)
            p.textAlign = Paint.Align.LEFT
            c.drawText("صفحة ${page + 1} من $total", PAGE_NO_X * W, PAGE_NO_BASE * H, p)
        }
        return bmp
    }
}

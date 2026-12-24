package com.drbadr.myclinic.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Prescription
import java.util.Locale

/**
 * بيانات العيادة اللي بتتطبع في هيدر الطباعة. المستودع بيوفرها لما تبقى موجودة؛
 * الحقل اللي مش موجود بيتشال من الورقة، ممنوع نكتب اسم أو رقم من دماغنا.
 */
/**
 * بيانات العيادة من المستودع. المستودع بقى فيه الحقول دي بنفسه (clinicName …)،
 * فالورقة بتقراها منه مباشرة بدل ما تحتاج المستودع ينفّذ واجهة تانية.
 */
fun clinicInfoOf(repo: com.drbadr.myclinic.core.ClinicRepo): ClinicInfo = object : ClinicInfo {
    override fun clinicName(): String? = repo.clinicName()
    override fun clinicSubtitle(): String? = repo.clinicSubtitle()
    override fun clinicAddress(): String? = repo.clinicAddress()
    override fun clinicPhone(): String? = repo.clinicPhone()
    override fun clinicHours(): String? = repo.clinicHours()
}

interface ClinicInfo {
    fun clinicName(): String?
    fun clinicSubtitle(): String?
    fun clinicAddress(): String?
    fun clinicPhone(): String?
    fun clinicHours(): String?
}

/**
 * مسار «طباعة» — نفس اللي بيطلع من زرار الطباعة في الصفحة (`app.js printRx`):
 * هيدر العيادة (الاسم والعنوان والتليفون والمواعيد)، سطر المريض والتاريخ،
 * جدول # / الدوا / الجرعة، الملاحظات، وفي الآخر اسم العيادة و«التوقيع».
 *
 * ده مسار تاني غير صورة الورقة (rx-canvas.js) اللي بتتبعت على واتساب: الصورة على ورقته
 * اللي فيها الهيدر مطبوع، والطباعة ورقة عادية بجدول. الاتنين مقصودين.
 */
object RxPrintPage {
    /** مقاس التصميم بوحدات A4 عند 150 (1240×1754). */
    const val W = 1240
    const val H = 1754
    /**
     * الرسم بيطلع بمقاس 2× = 2480×3508 = A4 عند 300 نقطة/بوصة، عشان الطباعة تطلع نضيفة
     * مش ناعمة. الصفحة في الـ PDF بتتحسب من البكسل ÷ 300، فبتطلع A4 بالظبط.
     */
    const val SCALE = 2
    const val PX_W = W * SCALE
    const val PX_H = H * SCALE
    /**
     * الهامش: 12 مم من كل ناحية (71 وحدة تصميم عند 150 دقة). الطابعات الرخيصة
     * مابتطبعش جوّه ~5 مم من حد الورقة، فالاسم والعنوان كانوا هيتقصّوا على طابعته.
     */
    private const val M = 71f
    private const val INK = 0xFF0F1B24.toInt()
    private const val MUTED = 0xFF5C6B77.toInt()
    private const val LINE = 0xFFDDE5EA.toInt()

    private fun paint(ctx: Context, size: Float, bold: Boolean = false, muted: Boolean = false): TextPaint {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
        p.textSize = size
        p.color = if (muted) MUTED else INK
        p.textLocale = Locale("ar")
        p.typeface = Typeface.create(
            runCatching { Typeface.createFromAsset(ctx.assets, if (bold) "fonts/Cairo-Bold.ttf" else "fonts/Cairo-Regular.ttf") }
                .getOrNull() ?: Typeface.SANS_SERIF,
            if (bold) Typeface.BOLD else Typeface.NORMAL
        )
        return p
    }

    private fun wrap(text: String, p: TextPaint, maxW: Float): List<String> {
        val words = text.split(" ").filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        val out = mutableListOf<String>()
        var cur = ""
        for (w in words) {
            val t = if (cur.isEmpty()) w else "$cur $w"
            if (cur.isNotEmpty() && p.measureText(t) > maxW) { out.add(cur); cur = w } else cur = t
        }
        if (cur.isNotEmpty()) out.add(cur)
        return out
    }

    private class Row(
        val num: String,
        val name: List<String>,
        val dose: List<String>,
        val h: Float,
        val namePaint: TextPaint
    )

    fun pages(ctx: Context, rx: Prescription, patient: Patient?, notes: String, info: ClinicInfo?): List<Bitmap> {
        val doseP = paint(ctx, 26f)
        val nameCol = 560f
        val rows = rx.lines.filter { it.drugEn.isNotBlank() }.mapIndexed { i, l ->
            // اسم الدوا بيصغر لو أطول من عموده، ومابيعديش على عمود الجرعة —
            // نفس قاعدة ورقته (الاسم بيصغر ومابيعديش على حاجة).
            var size = 26f
            var nP = paint(ctx, size)
            while (size > 20f && l.drugEn.trim().split(" ").any { nP.measureText(it) > nameCol }) {
                size -= 2f
                nP = paint(ctx, size)
            }
            val name = wrap(l.drugEn.trim(), nP, nameCol)
            val dose = wrap(l.doseAr.trim(), doseP, 400f)
            val lines = maxOf(name.size, dose.size, 1)
            Row("${i + 1}", name, dose, lines * 34f + 20f, nP)
        }
        // الهامش السفلي + سطر التوقيع + مكان الملاحظات: الجدول ماينزلش تحتهم
        val capacity = H - 560f
        val split = mutableListOf<MutableList<Row>>()
        var cur = mutableListOf<Row>()
        var used = 0f
        for (r in rows) {
            if (used + r.h > capacity && cur.isNotEmpty()) { split.add(cur); cur = mutableListOf(); used = 0f }
            cur.add(r); used += r.h
        }
        split.add(cur)
        return split.mapIndexed { i, pageRows -> draw(ctx, rx, patient, notes, info, pageRows, i, split.size) }
    }

    private fun draw(
        ctx: Context,
        rx: Prescription,
        patient: Patient?,
        notes: String,
        info: ClinicInfo?,
        rows: List<Row>,
        page: Int,
        total: Int
    ): Bitmap {
        // ورقة بيضا من غير شفافية: RGB_565 بياخد نص الذاكرة (17 ميجا للصفحة بدل 34).
        // دي 16 بت لون: النص الأسود على الأبيض مابيعملش تدرّج، لكن لو اتضاف أي عنصر دهبي
        // على ورقة الطباعة، لازم يتشاف تاني على الورق مش يتفترض إنه تمام.
        val bmp = Bitmap.createBitmap(PX_W, PX_H, Bitmap.Config.RGB_565)
        bmp.eraseColor(Color.WHITE)
        val c = Canvas(bmp)
        // كل الأرقام تحت بوحدات التصميم، والتكبير بيحصل هنا مرة واحدة
        c.scale(SCALE.toFloat(), SCALE.toFloat())
        val rule = Paint().apply { color = LINE; strokeWidth = 1.5f }

        // هيدر العيادة: عمودين ثابتين — الاسم يمين، والعنوان والتليفون والمواعيد شمال.
        // كل واحد بيتلف جوّه نصه، فالعنوان الطويل مايدفعش في الاسم.
        val half = (W - 2 * M) / 2f - 16f
        val name = info?.clinicName()?.takeIf { it.isNotBlank() }
        var ny = M + 34f
        if (name != null) {
            val h = paint(ctx, 34f, bold = true)
            h.textAlign = Paint.Align.RIGHT
            wrap(name, h, half).forEach { ln ->
                c.drawText(ln, W - M, ny, h)
                ny += 40f
            }
        }
        info?.clinicSubtitle()?.takeIf { it.isNotBlank() }?.let {
            val p = paint(ctx, 20f, muted = true)
            p.textAlign = Paint.Align.RIGHT
            wrap(it, p, half).forEach { ln ->
                c.drawText(ln, W - M, ny, p)
                ny += 26f
            }
        }
        val contactP = paint(ctx, 20f, muted = true)
        contactP.textAlign = Paint.Align.LEFT
        var cy = M + 24f
        val contactLines = mutableListOf<String>()
        info?.clinicAddress()?.takeIf { it.isNotBlank() }?.let { contactLines.addAll(wrap(it, contactP, half)) }
        info?.clinicPhone()?.takeIf { it.isNotBlank() }?.let { contactLines.add("ت: $it") }
        info?.clinicHours()?.takeIf { it.isNotBlank() }?.let { contactLines.add(it) }
        contactLines.forEach { line ->
            c.drawText(line, M, cy, contactP)
            cy += 28f
        }
        val headerBottom = maxOf(ny + 6f, cy + 10f)
        c.drawLine(M, headerBottom, W - M, headerBottom, rule)

        // المريض والتاريخ
        val meta = paint(ctx, 28f, bold = true)
        meta.textAlign = Paint.Align.RIGHT
        val metaY = headerBottom + 52f
        c.drawText("المريض: ${rx.patientName}", W - M, metaY, meta)
        val dateP = paint(ctx, 28f, bold = true)
        dateP.textAlign = Paint.Align.LEFT
        dateP.textLocale = Locale.US
        c.drawText("التاريخ: " + Fmt.date(rx.at), M, metaY, dateP)
        if (patient != null && patient.phone.isNotBlank()) {
            val p = paint(ctx, 20f, muted = true)
            p.textAlign = Paint.Align.LEFT
            c.drawText(patient.phone, M, metaY + 30f, p)
        }

        // جدول # / الدوا / الجرعة — في RTL عمود الرقم على اليمين
        val right = W - M
        // عمود الرقم على اليمين زي عنوانه بالظبط، وبعده الدوا، والجرعة على الشمال
        val colNumRight = right
        val colNameRight = right - 110f
        val colDoseRight = right - 700f
        val tableTop = metaY + 76f
        val head = paint(ctx, 24f, bold = true)
        head.textAlign = Paint.Align.RIGHT
        c.drawText("رقم", colNumRight, tableTop, head)
        c.drawText("الدوا", colNameRight, tableTop, head)
        c.drawText("الجرعة", colDoseRight, tableTop, head)
        c.drawLine(M, tableTop + 16f, right, tableTop + 16f, rule)
        var y = tableTop + 52f
        for (r in rows) {
            val numP = paint(ctx, 26f)
            numP.textAlign = Paint.Align.RIGHT
            numP.textLocale = Locale.US
            c.drawText(r.num, colNumRight, y, numP)
            r.namePaint.textAlign = Paint.Align.RIGHT
            r.name.forEachIndexed { i, ln -> c.drawText(ln, colNameRight, y + i * 34f, r.namePaint) }
            val dP = paint(ctx, 26f)
            dP.textAlign = Paint.Align.RIGHT
            r.dose.forEachIndexed { i, ln -> c.drawText(ln, colDoseRight, y + i * 34f, dP) }
            y += r.h
            c.drawLine(M, y - 8f, right, y - 8f, rule)
        }

        if (notes.isNotBlank() && page == total - 1) {
            val p = paint(ctx, 24f)
            p.textAlign = Paint.Align.RIGHT
            val lines = wrap("ملاحظات: " + notes.trim(), p, W - 2 * M)
            lines.forEachIndexed { i, ln -> c.drawText(ln, right, y + 40f + i * 32f, p) }
        }

        // التوقيع واسم العيادة فوق الهامش السفلي، ورقم الصفحة في النص على نفس السطر
        val footY = H - M
        val sign = paint(ctx, 24f, muted = true)
        sign.textAlign = Paint.Align.LEFT
        c.drawText("التوقيع", M, footY, sign)
        if (name != null) {
            val p = paint(ctx, 24f, bold = true)
            p.textAlign = Paint.Align.RIGHT
            c.drawText(name, right, footY, p)
        }
        if (total > 1) {
            val p = paint(ctx, 20f, muted = true)
            p.textAlign = Paint.Align.CENTER
            c.drawText("صفحة ${page + 1} من $total", W / 2f, footY, p)
        }
        return bmp
    }
}

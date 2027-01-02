package com.drbadr.myclinic.ui.skins

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.ui.LocalPalette

/*
 * أيقونات الكَتلوج بمساراتها، وتتبني وقت التشغيل عشان السُمك والتعبئة يبقوا من الثيم.
 * الفيكتور في XML سُمكه مرسوم جواه ومابيتغيّرش، فده البديل. **الأساسي مابيعديش من هنا.**
 * الأيقونات اللي مالهاش مقابل في الكَتلوج واخدة مسارات `ic_out_*` بتاعتنا.
 */

private class Glyph(
    val fill: List<String> = emptyList(),
    val line: List<String> = emptyList(),
    val dots: List<String> = emptyList(),
    val mouthFlat: String? = null,
    val mouthSmile: String? = null
)

private val HOME = Glyph(
    fill = listOf("M11.3 2.7a1.1 1.1 0 0 1 1.4 0l7.6 6.3c.3.2.5.6.5 1v9.5a1.5 1.5 0 0 1-1.5 1.5h-4.6v-5.6H9.3v5.6H4.7a1.5 1.5 0 0 1-1.5-1.5V10c0-.4.2-.8.5-1Z")
)

private val CALENDAR = Glyph(
    fill = listOf("M6.4 4.4h11.2A2.4 2.4 0 0 1 20 6.8v12a2.4 2.4 0 0 1-2.4 2.4H6.4A2.4 2.4 0 0 1 4 18.8v-12a2.4 2.4 0 0 1 2.4-2.4Z"),
    line = listOf("M8 2.6v3.6M16 2.6v3.6M4 9.8h16"),
    dots = listOf("M7.55 13.4a1.05 1.05 0 1 0 2.1 0a1.05 1.05 0 1 0 -2.1 0Z", "M10.95 13.4a1.05 1.05 0 1 0 2.1 0a1.05 1.05 0 1 0 -2.1 0Z", "M14.35 13.4a1.05 1.05 0 1 0 2.1 0a1.05 1.05 0 1 0 -2.1 0Z", "M7.55 17.1a1.05 1.05 0 1 0 2.1 0a1.05 1.05 0 1 0 -2.1 0Z", "M10.95 17.1a1.05 1.05 0 1 0 2.1 0a1.05 1.05 0 1 0 -2.1 0Z")
)

private val FACE = Glyph(
    fill = listOf("M12 2.6a9.4 9.4 0 1 1 0 18.8 9.4 9.4 0 0 1 0-18.8Z"),
    dots = listOf("M7.8 10.1a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0Z", "M14 10.1a1.1 1.1 0 1 0 2.2 0a1.1 1.1 0 1 0 -2.2 0Z"),
    mouthFlat = "M8.6 14.6h6.8",
    mouthSmile = "M8.4 13.6c.9 1.7 2.2 2.5 3.6 2.5s2.7-.8 3.6-2.5"
)

private val WALLET = Glyph(
    fill = listOf("M3.8 9.6A2.6 2.6 0 0 1 6.4 7h11.2a2.6 2.6 0 0 1 2.6 2.6v7a2.6 2.6 0 0 1-2.6 2.6H6.4a2.6 2.6 0 0 1-2.6-2.6Z"),
    line = listOf("M3.8 10.6h16.4", "M20.2 14h-2.4"),
    dots = listOf("M16.25 14a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0 -2.3 0Z")
)

private val BELL = Glyph(
    fill = listOf("M12 3a6.2 6.2 0 0 0-6.2 6.2v3.3l-1.5 3.2a.9.9 0 0 0 .8 1.3h13.8a.9.9 0 0 0 .8-1.3l-1.5-3.2V9.2A6.2 6.2 0 0 0 12 3Z"),
    line = listOf("M9.6 19.7a2.6 2.6 0 0 0 4.8 0"),
    dots = listOf("M11.1 6.6a0.9 0.9 0 1 0 1.8 0a0.9 0.9 0 1 0 -1.8 0Z")
)

private val SEARCH = Glyph(
    line = listOf("M11 4.4a6.6 6.6 0 1 0 0 13.2 6.6 6.6 0 0 0 0-13.2Z", "M15.8 15.8 20 20")
)

private val MENU = Glyph(
    line = listOf("M4 7h16M4 12h16M4 17h11")
)

private val MOON = Glyph(
    line = listOf("M20 13.6A8.4 8.4 0 0 1 10.4 4a8.5 8.5 0 1 0 9.6 9.6Z")
)

private val SLIDERS = Glyph(
    line = listOf("M4 7.6h7M17.2 7.6H20M4 12h2.8M10 12h10M4 16.4h9M19.4 16.4H20"),
    dots = listOf("M13 7.6a2.1 2.1 0 1 0 4.2 0a2.1 2.1 0 1 0 -4.2 0Z", "M5.3 12a2.1 2.1 0 1 0 4.2 0a2.1 2.1 0 1 0 -4.2 0Z", "M14.6 16.4a2.1 2.1 0 1 0 4.2 0a2.1 2.1 0 1 0 -4.2 0Z")
)

private val RECEIPT = Glyph(
    fill = listOf("M5.4 3.6h13.2a1 1 0 0 1 1 1v15.1a.8.8 0 0 1-1.2.7l-2.4-1.4-2.4 1.4a.8.8 0 0 1-.8 0l-2.4-1.4-2.4 1.4a.8.8 0 0 1-1.2-.7V4.6a1 1 0 0 1 1-1Z"),
    line = listOf("M8.6 8.2h6.8M8.6 12h6.8M8.6 15.8h4")
)

private val CLOCK = Glyph(
    line = listOf("M12 3.4a8.6 8.6 0 1 0 0 17.2 8.6 8.6 0 0 0 0-17.2Z", "M12 7.4V12l3.2 2")
)

private val USER = Glyph(
    fill = listOf("M12 3.2a4.4 4.4 0 1 1 0 8.8 4.4 4.4 0 0 1 0-8.8Z", "M4.2 20.4a7.8 7.8 0 0 1 15.6 0 .8.8 0 0 1-.8.8H5a.8.8 0 0 1-.8-.8Z")
)

private val TOOTH = Glyph(
    fill = listOf("M12 2.9c-1.7 0-2.5.7-3.9.7-1.4 0-2.4-.4-3.2.9-1 1.5-.8 4-.2 6.4.5 2 .7 3.4.9 5.3.2 2 .7 4.4 2.1 4.4 1.5 0 1.5-2.7 1.9-4.6.2-1.1 1-1.9 2.4-1.9s2.2.8 2.4 1.9c.4 1.9.4 4.6 1.9 4.6 1.4 0 1.9-2.4 2.1-4.4.2-1.9.4-3.3.9-5.3.6-2.4.8-4.9-.2-6.4-.8-1.3-1.8-.9-3.2-.9-1.4 0-2.2-.7-3.9-.7Z")
)

private val CHECK = Glyph(
    line = listOf("M4.8 12.4 9.6 17.2 19.2 7.2")
)

private val CLOSE = Glyph(
    line = listOf("M6.4 6.4 17.6 17.6M17.6 6.4 6.4 17.6")
)

private val PLUS = Glyph(
    line = listOf("M12 5.2v13.6M5.2 12h13.6")
)

private val ALERT = Glyph(
    line = listOf("M12 3.4 21 20.2H3z", "M12 9.4v5", "M12 17.2h.01")
)

private val BOX = Glyph(
    line = listOf("M12 3 3 7.6v8.8L12 21l9-4.6V7.6z", "M3 7.6 12 12.2l9-4.6M12 12.2V21")
)

private val CHART = Glyph(
    line = listOf("M5.6 20.3V11.4M12 20.3V4.4M18.4 20.3V14.2", "M3 20.3h18")
)

private val CHAT = Glyph(
    line = listOf("M3.4 20.8 7.39 17.38A7.8 7.8 0 1 0 4.63 12.08Z")
)

private val LOGOUT = Glyph(
    line = listOf("M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4", "M16 17l5-5-5-5", "M21 12H9")
)

private val PAYMENTS = Glyph(
    line = listOf("M5.6 6H18.4A2.6 2.6 0 0 1 21 8.6V15.8A2.6 2.6 0 0 1 18.4 18.4H5.6A2.6 2.6 0 0 1 3 15.8V8.6A2.6 2.6 0 0 1 5.6 6Z", "M3 10.2h18", "M6.6 15.4h4")
)

private val RX = Glyph(
    line = listOf("M12.15 19.35L19.35 12.15A5.3 5.3 0 0 0 11.85 4.65L4.65 11.85A5.3 5.3 0 0 0 12.15 19.35Z", "M8.25 8.25 15.75 15.75")
)

private val TRASH = Glyph(
    line = listOf("M3.4 6.4h17.2", "M8.6 6.4V4.6c0-.7.6-1.3 1.3-1.3h4.2c.7 0 1.3.6 1.3 1.3v1.8", "M18.6 6.4v12.4c0 1-.8 1.8-1.8 1.8H7.2c-1 0-1.8-.8-1.8-1.8V6.4", "M10.2 10.4v6M13.8 10.4v6")
)

private val LOCAL_ONLY = setOf(
    R.drawable.ic_alert,
    R.drawable.ic_box,
    R.drawable.ic_chart,
    R.drawable.ic_chat,
    R.drawable.ic_logout,
    R.drawable.ic_payments,
    R.drawable.ic_rx,
    R.drawable.ic_trash,
)

/** وضع الفاتح: شمس بدل القمر. */
private val SUN = Glyph(
    line = listOf(
        "M12 7.6a4.4 4.4 0 1 0 0 8.8 4.4 4.4 0 0 0 0-8.8Z",
        "M12 2.4v2M12 19.6v2M2.4 12h2M19.6 12h2M5.2 5.2l1.4 1.4M17.4 17.4l1.4 1.4M18.8 5.2l-1.4 1.4M6.6 17.4 5.2 18.8"
    )
)

private val GLYPHS: Map<Int, Glyph> = mapOf(
    R.drawable.ic_home to HOME,
    R.drawable.ic_bookings to CALENDAR,
    R.drawable.ic_patients to FACE,
    R.drawable.ic_wallet to WALLET,
    R.drawable.ic_bell to BELL,
    R.drawable.ic_search to SEARCH,
    R.drawable.ic_search2 to SEARCH,
    R.drawable.ic_menu to MENU,
    R.drawable.ic_moon to MOON,
    R.drawable.ic_settings to SLIDERS,
    R.drawable.ic_receipt to RECEIPT,
    R.drawable.ic_clock to CLOCK,
    R.drawable.ic_account to USER,
    R.drawable.ic_tooth to TOOTH,
    R.drawable.ic_check to CHECK,
    R.drawable.ic_close to CLOSE,
    R.drawable.ic_plus to PLUS,
    R.drawable.ic_add to PLUS,
    R.drawable.ic_alert to ALERT,
    R.drawable.ic_box to BOX,
    R.drawable.ic_chart to CHART,
    R.drawable.ic_chat to CHAT,
    R.drawable.ic_logout to LOGOUT,
    R.drawable.ic_payments to PAYMENTS,
    R.drawable.ic_rx to RX,
    R.drawable.ic_trash to TRASH,
)

/** `--icon-sw` لكل ثيم. */
private fun strokeOf(skinId: String): Float = when (skinId) {
    "glass" -> 1.35f
    "minimal" -> 1.5f
    "neon" -> 1.6f
    "brutal" -> 1.9f
    "bubbly" -> 2.2f
    else -> 1.7f
}

private fun ImageVector.Builder.shape(d: String, fill: Color?, stroke: Color?, sw: Float) {
    addPath(
        pathData = addPathNodes(d),
        pathFillType = PathFillType.NonZero,
        fill = fill?.let { SolidColor(it) },
        stroke = stroke?.let { SolidColor(it) },
        strokeLineWidth = if (stroke == null) 0f else sw,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    )
}

/**
 * رسام أيقونة الثيم بألوانه جاهزة (اللي بيرسمه لازم مايحطش tint).
 * [hole] = `--icon-dot` في المرح والجريء (لون السطح). `null` = مفيش نسخة من هنا.
 */
@Composable
fun catalogPainter(id: Int, skinId: String, selected: Boolean, ink: Color, hole: Color): Painter? {
    // نفس قياس «ليل» اللي الهيدر بيستخدمه.
    val day = LocalPalette.current.bg.luminance() >= 0.35f
    val painter = (if (id == R.drawable.ic_moon && day) SUN else GLYPHS[id])
        // أيقونة من غير جسم يتملى: في الثيم المليان بتفضل على `ic_fill_*` بتاعتها.
        ?.takeUnless { (skinId == "bubbly" || skinId == "brutal") && id in LOCAL_ONLY }
        ?.let { glyph ->
        val solidTheme = skinId == "bubbly" || skinId == "brutal"
        val filled = solidTheme || (skinId == "minimal" && selected)
        val sw = strokeOf(skinId)
        val dot = if (solidTheme) hole else ink
        val vector = remember(glyph, skinId, selected, ink, hole) {
            ImageVector.Builder(
                defaultWidth = 24.dp, defaultHeight = 24.dp,
                viewportWidth = 24f, viewportHeight = 24f
            ).apply {
                glyph.fill.forEach {
                    if (filled) shape(it, ink, null, sw) else shape(it, null, ink, sw)
                }
                glyph.line.forEach { shape(it, null, ink, sw) }
                val mouth = if (selected) glyph.mouthSmile else glyph.mouthFlat
                if (mouth != null) shape(mouth, null, ink, sw)
                glyph.dots.forEach { shape(it, dot, null, sw) }
            }.build()
        }
        rememberVectorPainter(vector)
    }
    return if (painter != null && id == R.drawable.ic_bell) shakingBell(painter) else painter
}

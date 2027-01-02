package com.drbadr.myclinic.ui.skins

import androidx.compose.ui.graphics.Color

/** أرقام `.tabbar` / `.tab.is-on` من `catalog-themes-prototype.html` — CSS px = dp. */
internal class BarLook(
    val navBg: Color,
    val line: Color,
    val ink: Color,
    val selected: Color
)

internal fun lookOf(id: String, dark: Boolean): BarLook = when (id) {
    "royal_gold" -> if (dark) BarLook(Color(0xF0121116), Color(0x38E0B85C), Color(0xFF837C72), Color(0xFFE0B85C))
    else BarLook(Color(0xF5FFFDF7), Color(0x3DA67C1F), Color(0xFF948B7B), Color(0xFFA67C1F))
    "glass" -> if (dark) BarLook(Color(0x1AFFFFFF), Color(0x38FFFFFF), Color(0xFF8D95BD), Color(0xFFCFE0FF))
    else BarLook(Color(0x99FFFFFF), Color(0x385A6EC8), Color(0xFF8A90B3), Color(0xFF4F6BFF))
    "bubbly" -> if (dark) BarLook(Color(0xFF2B1C32), Color(0x2EFFC94A), Color(0xFF9B8494), Color.White)
    else BarLook(Color.White, Color(0x29FF6B57), Color(0xFFB09287), Color.White)
    "neon" -> if (dark) BarLook(Color(0xF0090910), Color(0x4722E1FF), Color(0xFF6C8090), Color(0xFF22E1FF))
    else BarLook(Color.White, Color(0x471478C8), Color(0xFF7B88A6), Color(0xFF22E1FF))
    "minimal" -> if (dark) BarLook(Color(0xFF1E1E16), Color(0x24EFECE2), Color(0xFF7C786C), Color(0xFFC3D48A))
    else BarLook(Color.White, Color(0x1F2B2A26), Color(0xFF9A958A), Color(0xFF5F6F3A))
    "brutal" -> if (dark) BarLook(Color(0xFF1C1C1C), Color(0xFFF7F5EC), Color(0xFF96938A), Color(0xFF0F0F0F))
    else BarLook(Color.White, Color(0xFF0F0F0F), Color(0xFF6A6A6A), Color(0xFF0F0F0F))
    else -> if (dark) BarLook(Color(0xF5090C0F), Color(0x14FFFFFF), Color(0xFF6C7A79), Color(0xFFE0B85C))
    else BarLook(Color(0xF7FFFFFF), Color(0x1F0B5F58), Color(0xFF8B9A97), Color(0xFF0D9488))
}

/** ألوان ثابتة في الكَتلوج للوضعين. */
internal object Bar {
    val GLASS_EDGE = Color(0x4DFFFFFF)
    val GOLD_BAR_SHADOW = Color(0xE6E0B85C)
    val GLASS_BAR_SHADOW = Color(0xCC14143C)
    val BUBBLY_BAR_SHADOW = Color(0x14000000)
    val NEON_BAR_SHADOW = Color(0x9922E1FF)
    val NEON_BAR_LINE = Color(0x7322E1FF)
    val NEON_LABEL_GLOW = Color(0xB322E1FF)
    val BUBBLY_LIP = Color(0xFF8C3B30)
    val BUBBLY_ACCENT = Color(0xFFFF6B57)
    val BRUTAL_YELLOW = Color(0xFFFFD400)
    val NEON_ACCENT = Color(0xFF22E1FF)
    val GOLD_ACCENT = Color(0xFFE0B85C)
    val GOLD_RING = Color(0xA6E0B85C)
    val GLASS_ON = Color(0x33FFFFFF)
    val GLASS_RING = Color(0x73FFFFFF)
}

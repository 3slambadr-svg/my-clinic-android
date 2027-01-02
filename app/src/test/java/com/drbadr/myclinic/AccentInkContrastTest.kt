package com.drbadr.myclinic

import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.contrastRatio
import com.drbadr.myclinic.ui.inkOn
import com.drbadr.myclinic.ui.skins.Skins
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * حبر الأكسنت لازم يبان فوق الأكسنت — في الثمانية، نهار وليل.
 *
 * العيب اللي الدكتور شافه (٢ يناير): رقم اليوم المختار في شريط الأيام كان ذهبي على
 * ذهبي في royal_gold ومش باين. السبب إن `accentInk` كان افتراضيًا `= accent`، ومفيش
 * ثيم واحد بيحدده — يعني العيب كان في الثمانية كلهم، والشاشة اللي كشفته كانت مجرد
 * أول واحدة بيبان فيها.
 */
class AccentInkContrastTest {

    /** النص العادي محتاج ٤.٥:١ على الأقل (WCAG AA). */
    private val minText = 4.5f

    private fun check(skinId: String, mode: String, p: Palette) {
        val ratio = contrastRatio(p.accent, p.accentInk)
        assertTrue(
            "الثيم «$skinId» ($mode): حبر الأكسنت مش مقروء فوق الأكسنت — تباين $ratio:1 " +
                "(accent=${p.accent.value.toString(16)}, accentInk=${p.accentInk.value.toString(16)})",
            ratio >= minText
        )
    }

    @Test
    fun everyThemeAccentInkIsReadableOnAccent() {
        assertTrue("لازم يبقى فيه ٨ ثيمات", Skins.ALL.size >= 8)
        Skins.ALL.forEach { s ->
            check(s.id, "نهار", s.light)
            check(s.id, "ليل", s.dark)
        }
    }

    @Test
    fun inkOnPicksTheHigherContrastSide() {
        // ذهبي فاتح → حبر غامق. غامق → حبر فاتح. ومستحيل يرجع نفس اللون.
        val gold = androidx.compose.ui.graphics.Color(0xFFE0B85C)
        val darkBg = androidx.compose.ui.graphics.Color(0xFF101418)
        assertTrue("الذهبي المفروض ياخد حبر غامق", contrastRatio(gold, inkOn(gold)) >= 4.5f)
        assertTrue("الغامق المفروض ياخد حبر فاتح", contrastRatio(darkBg, inkOn(darkBg)) >= 4.5f)
        assertTrue("الحبر مينفعش يساوي الخلفية", inkOn(gold) != gold && inkOn(darkBg) != darkBg)
    }
}

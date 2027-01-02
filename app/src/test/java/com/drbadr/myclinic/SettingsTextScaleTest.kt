package com.drbadr.myclinic

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * نص كروت الإعدادات تحت الثيم: بالـdp مش بالـsp.
 *
 * السبب: الشاشات المتثيمة (الرئيسية، المدفوعات، التقارير) بتقيس الخط بالـdp
 * (`size.dp.toSp()`)، فالخط مايكبرش مع إعداد خط الموبايل. كروت الإعدادات كانت
 * بالـsp، فلو الدكتور كبّر خط الموبايل كان نص الإعدادات بيكبر ونص الرئيسية لأ —
 * الشاشتين جنب بعض بيبانوا مكسورين.
 *
 * الاختبار ده بيقيس الحاجتين اللي القرار كله متوقف عليهم، من غير جهاز ومن غير
 * كومبايل واجهة:
 *   ١. على fontScale = ١ **مفيش فرق ولا بكسل**: 14dp = 14sp بالظرف.
 *   ٢. على fontScale = ١٫٣ الـdp بيفضل بنفس البكسل، والـsp بيكبر — يعني التحويل
 *      بيعمل اللي اتعمل عشانه.
 *
 * (التحويل نفسه في `ui/settings/SettingsUi.kt` — `cardText`.)
 */
class SettingsTextScaleTest {

    /** نفس المقاسات اللي في `TS` واللي بتستخدمها كروت الإعدادات. */
    private val sizes = listOf(10.5f, 11f, 12f, 12.5f, 14f, 14.5f, 16f)

    @Test
    fun atNormalFontScaleDpAndSpAreTheSameSize() {
        val normal = Density(density = 2.75f, fontScale = 1f)
        sizes.forEach { px ->
            val asDp = with(normal) { px.dp.toSp().value }
            assertEquals(
                "$px dp لازم يساوي $px sp على fontScale = ١ — يعني الشكل الافتراضي مابيتغيّرش",
                px,
                asDp,
                0.0001f
            )
            assertEquals(
                "$px dp و$px sp لازم يكونوا نفس البكسل على fontScale = ١",
                with(normal) { px.sp.toPx() },
                with(normal) { px.dp.toPx() },
                0.0001f
            )
        }
    }

    @Test
    fun aBiggerSystemFontDoesNotGrowThemedCardText() {
        val normal = Density(density = 2.75f, fontScale = 1f)
        val big = Density(density = 2.75f, fontScale = 1.3f)

        // الـdp: نفس البكسل مهما كان خط الموبايل.
        assertEquals(
            "الـdp مايكبرش مع خط الموبايل",
            with(normal) { 14.dp.toPx() },
            with(big) { 14.dp.toPx() },
            0.0001f
        )
        // والـsp بيكبر — ده اللي التحويل بيشيله.
        val spNormal = with(normal) { 14.sp.toPx() }
        val spBig = with(big) { 14.sp.toPx() }
        assertTrue(
            "الـsp المفروض يكبر مع fontScale (كان $spNormal وبقى $spBig)",
            spBig > spNormal
        )
    }
}

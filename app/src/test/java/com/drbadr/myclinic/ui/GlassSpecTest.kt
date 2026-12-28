package com.drbadr.myclinic.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الزجاج: الأرقام اللي الصور والفحص الساكن بيقيسوا عليها.
 *
 * الاختبار هنا مش بيدور على «الشكل حلو» — ده بيتشاف في `gate/glass_preview.py`.
 * اللي بيتقيس هو القواعد اللي غلطة فيها بترجّع لوح شفاف (اللي الدكتور رفضه):
 * الضباب موجود، والتلوين جوه المدى، والظل موجود، واللمعة في وقتها، ولما الحركة
 * تتقفل اللوح بيقع على مصمت مش على مكسور.
 */
class GlassSpecTest {

    private fun between(v: Float, lo: Float, hi: Float) = v >= lo - 0.0001f && v <= hi + 0.0001f

    @Test
    fun veilSitsBetween72And80InBothModes() {
        assertTrue("تلوين النهار ${GlassSpec.veil(false)}", between(GlassSpec.veil(false), 0.72f, 0.80f))
        assertTrue("تلوين الليل ${GlassSpec.veil(true)}", between(GlassSpec.veil(true), 0.72f, 0.80f))
    }

    @Test
    fun darkPanelIsLiftedNotBlack() {
        // الليل مش أسود: `glassVeil` الليلي (1C2126) أفتح من خلفية التطبيق (0B1117).
        // الاختبار بيقيس الأرقام اللي بتفرق: التلوين فوق النص مش ١ (مش مصمت) ومش
        // أقل من ٠٫٧٢ (ده اللي كان بيخلي اللي ورا يتقرا).
        val dark = GlassSpec.plan(dark = true, instant = false)
        assertTrue("الليل مصمت", dark.veil < 1f)
        assertTrue("الليل شفاف زيادة", dark.veil >= 0.72f)
    }

    @Test
    fun openingCapturesFrostOnceAndRunsTheSheen() {
        val plan = GlassSpec.plan(dark = false, instant = false)
        assertTrue("الفتحة مالهاش ضباب", plan.frost)
        assertTrue("اللمعة ${plan.sheenMs}ms", plan.sheenMs in 150..200)
        assertTrue("الظل ${plan.shadowDp}dp", plan.shadowDp in 20..24)
    }

    @Test
    fun reduceMotionFallsBackToASolidPanelNotABrokenOne() {
        for (dark in listOf(false, true)) {
            val plan = GlassSpec.plan(dark = dark, instant = true)
            assertFalse("تقليل الحركة لسه بيلقط ضباب", plan.frost)
            assertEquals("تقليل الحركة مش مصمت", 1f, plan.veil, 0.0001f)
            assertEquals("تقليل الحركة لسه بيلمع", 0, plan.sheenMs)
        }
    }

    @Test
    fun shadowIsTwentyEightPercentBlackAround22dp() {
        assertEquals(0.28f, GlassSpec.SHADOW_ALPHA, 0.02f)
        assertTrue(GlassSpec.SHADOW_DP in 20..24)
    }

    @Test
    fun captureIsQuarterScaleAndBlurredOnce() {
        assertEquals(0.25f, GlassSpec.CAPTURE_SCALE, 0.0001f)
        assertTrue("مفيش ضباب", GlassSpec.BLUR_RADIUS > 0)
    }

    @Test
    fun strengthNeverPushesTheVeilOutOfTheGlassRange() {
        assertEquals(0.60f, GlassSpec.veil(false, strength = 0.1f), 0.0001f)
        assertEquals(0.86f, GlassSpec.veil(false, strength = 4f), 0.0001f)
    }
}

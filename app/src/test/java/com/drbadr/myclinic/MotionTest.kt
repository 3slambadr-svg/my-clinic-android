package com.drbadr.myclinic

import com.drbadr.myclinic.ui.DrawerMotion
import com.drbadr.myclinic.ui.Motion
import com.drbadr.myclinic.ui.MotionKind
import com.drbadr.myclinic.ui.ScreenKind
import com.drbadr.myclinic.ui.ScreenMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الحركة (SPEC 2.7): الشروط اللي الدكتور حددها، مقاسة على القرار مش على الإحساس.
 *
 * اللي هنا: إن الانتقال مايأخّرش البيانات، وإن رقم الفلوس ماينزلقش، وإن دوسة رجوع
 * في نص انتقال ماتسيبش شاشة نص مرسومة، وإن الدرج بيعرض صفوفه من أول فريم.
 * اللي مش هنا: إن الحركة نفسها شكلها حلو — ده بيتقاس على جهاز، والقرار اللي بيتقاس
 * هنا هو اللي بيرسمها (`App.kt` / `Box2`).
 */
class MotionTest {

    private fun plan(from: ScreenKind?, to: ScreenKind, back: Boolean = false, instant: Boolean = false) =
        Motion.plan(from = from, to = to, back = back, instant = instant)

    /**
     * **الدرج مابيتصغّرش وهو بيقفل.** القفل كان بيرجّع القصّ لـ٠٫٣٠، والمنحنى
     * بيسرّع الأول فاللوح بيبقى نص عرضه في أول ٦٤ms وهو لسه بيتزحلق بره — يعني
     * «بيتصغّر وهو بيقفل». المرجع: زحلقة بره بعرضه الكامل، والتوسيع عند الفتح بس.
     */
    @Test
    fun theDrawerDoesNotShrinkWhileItCloses() {
        val m = Motion.drawer()
        assertEquals(
            "الفتح بيتوسّع لعرضه الكامل",
            m.revealTo, Motion.drawerReveal(Motion.DrawerPhase.OPENING, m), 0f
        )
        assertEquals(
            "القفل بعرضه الكامل — بيتزحلق بره مش بيتقصّ",
            1f, Motion.drawerReveal(Motion.DrawerPhase.CLOSING, m), 0f
        )
        assertEquals(
            "المقفول مابيرسمش حاجة — كان بيسيب ٣٠٪ من الشريط ظاهر بعد الإغلاق",
            0f, Motion.drawerReveal(Motion.DrawerPhase.CLOSED, m), 0f
        )
        assertEquals(
            "وتسمياته ماتخفتش وهو بيقفل",
            1f, Motion.drawerLabels(Motion.DrawerPhase.CLOSING, m), 0f
        )
        assertEquals(m.labelsFrom, Motion.drawerLabels(Motion.DrawerPhase.CLOSED, m), 0f)
        assertTrue(Motion.drawerViolations(m).isEmpty())
    }

    /** كارت المريض بيفتح على الملف: بيكبر من الكارت، ماينزلقش من برّه الشاشة. */
    @Test
    fun thePatientCardOpensIntoTheFileInsteadOfSliding() {
        val m = plan(ScreenKind.OTHER, ScreenKind.PATIENT_FILE)
        assertEquals(MotionKind.OPEN_FROM_CARD, m.kind)
        assertEquals(0, m.enterSlideDp)
        assertTrue("بيكبر من الكارت", m.enterScale < 1f)
        assertTrue("وبيترسم من أول فريم", m.enterAlpha >= Motion.ALPHA_FLOOR)
        assertEquals(emptyList<String>(), Motion.violations(m, ScreenKind.PATIENT_FILE))
    }

    /** رقم الفلوس ماينزلقش على أي شاشة فيها إجمالي — لا في الدخول ولا في الرجوع. */
    @Test
    fun theMoneyTotalNeverSlidesIn() {
        val moneyScreens = ScreenKind.values().filter { it.showsMoney }
        assertTrue("فيه شاشات فلوس", moneyScreens.isNotEmpty())
        for (to in moneyScreens) {
            for (from in ScreenKind.values()) {
                for (back in listOf(false, true)) {
                    val m = plan(from, to, back = back)
                    assertEquals("انزلاق على $to", 0, m.enterSlideDp)
                    assertEquals(emptyList<String>(), Motion.violations(m, to))
                }
            }
        }
    }

    /** البيانات ظاهرة في أول فريم على كل انتقال — مفيش شاشة بتدخل من صفر شفافية. */
    @Test
    fun dataIsOnScreenInTheFirstFrame() {
        for (from in ScreenKind.values()) {
            for (to in ScreenKind.values()) {
                val m = plan(from, to)
                assertTrue(
                    "$from → $to بيدخل بألفا ${m.enterAlpha}",
                    m.enterAlpha >= Motion.ALPHA_FLOOR
                )
            }
        }
    }

    /** دوسة رجوع في نص انتقال: اللي بعدها بيترسم كامل، من غير حركة ناقصة. */
    @Test
    fun aBackPressMidTransitionDrawsTheNextScreenWhole() {
        for (to in ScreenKind.values()) {
            val m = plan(ScreenKind.PATIENT_FILE, to, back = true, instant = true)
            assertEquals(MotionKind.NONE, m.kind)
            assertEquals(0, m.durationMs)
            assertEquals(1f, m.enterAlpha)
            assertEquals(1f, m.enterScale)
            assertEquals(0, m.enterSlideDp)
            assertEquals(emptyList<String>(), Motion.violations(m, to))
        }
    }

    /** «تقليل الحركة» على الجهاز: كل حاجة فورية (SPEC 2.7). */
    @Test
    fun reduceMotionTurnsEveryTransitionInstant() {
        for (from in ScreenKind.values()) {
            for (to in ScreenKind.values()) {
                assertEquals(MotionKind.NONE, plan(from, to, instant = true).kind)
            }
        }
        assertEquals(0, Motion.drawer(instant = true).durationMs)
    }

    /** أول رسم: مفيش حركة، الشاشة بتظهر كاملة. */
    @Test
    fun theFirstScreenIsNotAnimated() {
        assertEquals(MotionKind.NONE, plan(null, ScreenKind.HOME).kind)
    }

    /** مفيش حركة أطول من ٣٥٠ms، ولا واحدة بتعدّي على قاعدة من القواعد. */
    @Test
    fun everyTransitionRespectsTheRules() {
        for (from in ScreenKind.values()) {
            for (to in ScreenKind.values()) {
                for (back in listOf(false, true)) {
                    for (instant in listOf(false, true)) {
                        val m = plan(from, to, back = back, instant = instant)
                        assertEquals(
                            "$from → $to (back=$back, instant=$instant)",
                            emptyList<String>(),
                            Motion.violations(m, to)
                        )
                        assertTrue(m.durationMs <= Motion.MAX_MS)
                    }
                }
            }
        }
    }

    /** الرجوع بالعكس: نفس الحركة، جهة معاكسة (SPEC 2.7). */
    @Test
    fun goingBackSlidesTheOtherWay() {
        val forward = plan(ScreenKind.OTHER, ScreenKind.OTHER)
        val back = plan(ScreenKind.OTHER, ScreenKind.OTHER, back = true)
        assertEquals(MotionKind.SLIDE, forward.kind)
        assertEquals(Motion.SLIDE_DP, forward.enterSlideDp)
        assertEquals(-forward.direction, back.direction)
    }

    /** الدرج: الشريط بيتوسّع، والتسميات ظاهرة من أول فريم، ومفيش تأخير. */
    @Test
    fun theDrawerShowsItsRowsFromTheFirstFrame() {
        val d = Motion.drawer()
        assertEquals(emptyList<String>(), Motion.drawerViolations(d))
        assertTrue("الشريط بيبدأ ضيق", d.revealFrom < 1f)
        assertEquals(1f, d.revealTo)
        assertTrue("التسميات مش مستنية الشريط يخلص", d.labelsFrom >= Motion.ALPHA_FLOOR)
        assertEquals(0, d.labelsDelayMs)
        assertTrue(d.durationMs <= Motion.MAX_MS)
    }

    /**
     * القواعد بتكشف الحركة القديمة — مش أي حركة.
     *
     * الحركة اللي كانت في الشجرة قبل الباتش: انزلاق جزء من العرض على كل الشاشات،
     * وألفا من صفر، في ٢٢٠ms. الاختبار لازم يرفضها، وإلا يبقى بيوافق على أي حاجة.
     */
    @Test
    fun theOldTransitionIsRejectedByTheseRules() {
        val old = ScreenMotion(
            kind = MotionKind.SLIDE,
            durationMs = 220,
            enterAlpha = 0f,          // الشاشة بتدخل وهي مش ظاهرة
            enterScale = 1f,
            enterSlideDp = 34,        // w/12 على شاشة ٤٠٨
            direction = 1,
            exitMs = 200,
            exitAlpha = 0f,
            exitSlideDp = 17
        )
        val home = Motion.violations(old, ScreenKind.HOME)
        assertTrue("رقم الفلوس بينزلق: $home", home.any { it.contains("بينزلق") })
        assertTrue("والبيانات مش ظاهرة في أول فريم: $home", home.any { it.contains("أول فريم") })

        val file = Motion.violations(old, ScreenKind.PATIENT_FILE)
        assertTrue("الكارت مش بيفتح، بينزلق: $file", file.any { it.contains("بينزلق") })

        val oldDrawer = DrawerMotion(
            revealFrom = 0.30f, revealTo = 1f,
            labelsFrom = 0f, labelsTo = 1f,
            durationMs = 260, labelsDelayMs = 130
        )
        val drawer = Motion.drawerViolations(oldDrawer)
        assertTrue("التسميات متأخرة: $drawer", drawer.any { it.contains("متأخرة") })
        assertTrue("ومستنية ١٣٠ms: $drawer", drawer.any { it.contains("مستنية") })
    }
}

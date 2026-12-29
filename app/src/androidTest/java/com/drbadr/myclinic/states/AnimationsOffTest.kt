package com.drbadr.myclinic.states

import android.animation.ValueAnimator
import org.junit.AfterClass
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.BeforeClass
import org.junit.Test

/**
 * جهاز الحركة مقفولة فيه (إعدادات المطوّر: Animation scale = off، أو «تقليل الحركة»).
 *
 * ليه ده مش تفصيلة: التطبيق نفسه بيقرا `ValueAnimator.areAnimatorsEnabled()`
 * (`App.kt:1077`) وبيبطّل الحركة على الأساس ده. لو أي شاشة بتستنى نهاية حركة قبل ما
 * تعرض نفسها، فالجهاز ده بيشوف شاشة فاضية أو زرار مابيعملش حاجة — وده بالظبط شكوى
 * «الزرار مابيفتحش» اللي اتكررت في النسخة القديمة.
 *
 * الاختبار بيمشي على الشاشات كلها والحركة مقفولة، وبيحكم من الشاشة نفسها.
 */
class AnimationsOffTest : StatesBase() {

    companion object {
        private fun scale(name: String, value: String) {
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
                .uiAutomation.executeShellCommand("settings put global " + name + " " + value).close()
        }

        @BeforeClass
        @JvmStatic
        fun turnAnimationsOff() {
            scale("animator_duration_scale", "0")
            scale("transition_animation_scale", "0")
            scale("window_animation_scale", "0")
        }

        @AfterClass
        @JvmStatic
        fun turnAnimationsBackOn() {
            scale("animator_duration_scale", "1")
            scale("transition_animation_scale", "1")
            scale("window_animation_scale", "1")
        }
    }

    @Test
    fun everyScreenStillOpensWithAnimatorsDisabled() {
        // الشرط الأول: الجهاز فعلاً في الحالة اللي بنقيسها. لو الإعداد ماتطبّقش، الفشل
        // ده عيب في اللانة مش في التطبيق — والرسالة بتقول كده.
        val off = awaitCondition(10_000) { !ValueAnimator.areAnimatorsEnabled() }
        if (!off) fail("LANE PROBLEM: animator scale stayed on (areAnimatorsEnabled=true) — this lane did not enter the state, so nothing here is an app verdict")

        openHome()
        shot("anim-off-home")

        // التابات: كل واحدة لازم تفتح بشاشتها.
        val tabs = listOf("الحجوزات" to "bookings_new", "المرضى" to null, "التقارير" to null)
        for ((label, tag) in tabs) {
            val before = signature()
            tapTab(label)
            awaitScreenChanged("تاب «$label» والحركة مقفولة", before)
            if (tag != null) {
                if (!awaitCondition(NAV_SETTLE_MS) { exists(androidx.compose.ui.test.hasTestTag(tag)) }) {
                    throw AssertionError("تاب «$label» فتح بس «$tag» مش موجود — والحركة مقفولة")
                }
            }
            shot("anim-off-tab-" + label.hashCode())
        }

        // الدرج وشاشاته: الفتح نفسه حركة في `Motion.drawer(instant = !motionOn)`،
        // فلو الفتح اتعلّق على حركة، الشاشة دي أول اللي هتبوظ.
        for (label in drawerScreens) {
            val before = signature()
            openMoreRow(label)
            awaitScreenChanged("«$label» من «المزيد» والحركة مقفولة", before)
            shot("anim-off-" + label.hashCode())
            pressBack()
            awaitHome("«$label» والحركة مقفولة")
        }
        assertTrue("الرئيسية رجعت بعد كل الشاشات والحركة مقفولة", homeShown())
    }
}

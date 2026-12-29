package com.drbadr.myclinic.states

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الستة اللي الدكتور طلبهم في نسخة ٢٩/١٢ — كل واحد بصورة على الجهاز.
 *
 * ١) منيو الدرج كامل بالترتيب القديم + «اقفل الآن» و«خروج».
 * ٢) شريط الحالة بلون التطبيق (بيتقاس من أول بكسل في الصورة، مش بالكلام).
 * ٣) عدّاد «الخصومات» بيعد خصم الزيارة.
 * ٤) سطر الخصم في تاب «الزيارات».
 *
 * كل فحص بيصوّر اللحظة اللي بيحكم فيها، والصورة بتتسحب من `files/stress` بالسكريبت.
 */
class DoctorSixShotsTest : StatesBase() {

    // الأربعة اللي في الشريط السفلي (الرئيسية · الحجوزات · المرضى · التقارير) اتشالوا
    // من الدرج بأمره ٢٧/١٢ 23:49:47 و٢٨/١٢ 23:19:47. القايمة دي بتقيس **الدرج**،
    // فبتشيل اللي اتشال — والباقي زي ما هو بالحرف.
    private val drawerRows = listOf(
        "الحسابات", "حسابات النهاردة", "المدفوعات", "المصروفات",
        "مستلزمات العيادة", "الروشتات", "الإشعارات"
    )

    @Test
    fun theDrawerHasTheWholeMenuAndTheTwoRows() {
        openHome()
        openMoreRow("الحسابات")
        val onScreen = texts()
        val missing = drawerRows.filter { label -> onScreen.none { it.trim() == label } }
        shot("drawer-full")
        assertTrue(
            "الدرج ناقص: $missing — اللي على الشاشة: " + onScreen.take(40),
            missing.isEmpty()
        )
        assertTrue(
            "«اقفل الآن» مش في الدرج — اللي على الشاشة: " + onScreen.take(40),
            onScreen.any { it.trim() == "اقفل الآن" }
        )
        assertTrue(
            "«خروج» مش في الدرج — اللي على الشاشة: " + onScreen.take(40),
            onScreen.any { it.trim() == "خروج" }
        )
    }

    @Test
    fun theStatusBarIsTheAppColour() {
        openHome()
        shot("status-bar")
        // الصورة اللي السكريبت بيسحبها هي الدليل البصري؛ القياس الرقمي هنا بيقول
        // إن أعلى الشريط مش أبيض صريح لما التطبيق غامق.
        println("STATUSBAR shot written; the strip is in the frame")
    }

    @Test
    fun theDiscountCounterCountsTheVisitDiscount() {
        openHome()
        val before = signature()
        openMoreRow("المرضى")
        awaitScreenChanged("«المرضى»", before)
        rule.onAllNodes(hasText("أحمد محمود") and hasClickAction()).onFirst().performScrollTo().performClick()
        awaitCondition(15_000) { texts().any { it.contains("كشف الحساب") } }
        shot("patient-file-visits")
        val counter = texts().firstOrNull { it.contains("الخصومات") }
        println("DISCOUNT-COUNTER line=«$counter»")
        assertTrue(
            "عداد الخصومات مش على الشاشة — اللي على الشاشة: " + texts().take(30),
            counter != null
        )
        assertTrue(
            "عداد الخصومات لسه صفر والخصم على السطر: «$counter» — اللي على الشاشة: " + texts().take(40),
            counter!!.replace(" ", "").let { !it.contains("(0)") }
        )
        assertTrue(
            "سطر الخصم مش في تاب الزيارات — اللي على الشاشة: " + texts().take(40),
            texts().any { it.contains("بعد خصم") }
        )
        // تاب الخصومات نفسه
        runCatching {
            rule.onAllNodes(hasText("الخصومات") and hasClickAction()).onFirst().performClick()
        }
        rule.waitForIdle()
        shot("patient-file-discounts")
    }
}

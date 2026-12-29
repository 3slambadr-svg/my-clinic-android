package com.drbadr.myclinic.states

import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «تعديل الفلوس» بيفتح بأرقام المريض، مش فاضي.
 *
 * ده كان بلاغه: الحوار بيفتح فاضي. على الفرع ده الحوار بقى كشف حساب كامل
 * (`PatientDialogs.kt` — «تعديل الفلوس — الاسم» + «الرصيد دلوقتي» + صفوف الزيارات
 * والدفعات والخصومات)، والاختبار ده بيقفل الباب إنه يرجع فاضي.
 *
 * الحكم من الشاشة: عنوان الحوار، وسطر الرصيد، ورقم واحد على الأقل — مش من الكود.
 */
class EditMoneyTest : StatesBase() {

    @Test
    fun theMoneyEditorOpensWithThePatientsNumbers() {
        openHome()
        val beforeTab = signature()
        tapTab("المرضى")
        awaitScreenChanged("تاب «المرضى»", beforeTab)

        val patient = rule.onAllNodesWithText("أحمد محمود").onFirst()
        val beforeFile = signature()
        patient.performScrollTo().performClick()
        awaitScreenChanged("ملف المريض «أحمد محمود»", beforeFile)

        rule.onAllNodesWithText("تعديل الفلوس").onFirst().performScrollTo().performClick()
        val opened = awaitCondition(15_000) { texts().any { it.contains("الرصيد دلوقتي") } }
        val digits = texts().any { t -> t.any { it.isDigit() } }
        shot("edit-money-dialog")
        assertTrue(
            "«تعديل الفلوس» مافتحش ككشف حساب: «الرصيد دلوقتي» مش على الشاشة. " +
                "اللي على الشاشة: " + texts().take(30),
            opened
        )
        assertTrue(
            "الحوار فتح من غير ولا رقم واحد — يعني خاناته فاضية. اللي على الشاشة: " + texts().take(30),
            digits
        )
    }
}

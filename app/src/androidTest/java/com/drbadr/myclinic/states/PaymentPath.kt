package com.drbadr.myclinic.states

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput

/**
 * طريق الدفعة اللي المستخدم بيمشيه من **ملف المريض**: «+ دفعة» ← خانة «المبلغ» ← «حفظ».
 *
 * ليه مش شاشة المدفوعات: حوارها بيبدأ بخانة بحث عن المريض، والبحث هناك بيرشّح من
 * `repo.patients()`؛ القياس بقى بيدور على المريض بدل ما يدور على الدفعة. ملف المريض
 * بيبدأ من المريض أصلًا — زي `AddPaymentDialog` في `PatientDialogs.kt`.
 *
 * الخانة بتتختار بـ`hasSetTextAction` لأنها الخانة الوحيدة في الحوار (مالهاش testTag)،
 * والحفظ بـ«حفظ». الاتنين أسماء من الكود، مش مخترعة.
 */
object PaymentPath {

    fun openAndFill(rule: ComposeTestRule, amount: String): Boolean {
        val tapped = runCatching {
            rule.onAllNodes(hasText("+ دفعة")).onFirst().performClick()
        }.isSuccess
        if (!tapped) return false
        rule.waitForIdle()
        val field = runCatching {
            rule.waitUntil(15_000) {
                rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
            }
        }.isSuccess
        if (!field) return false
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(amount)
        rule.waitForIdle()
        return true
    }

    fun save(rule: ComposeTestRule) {
        rule.onAllNodes(hasText("حفظ") and hasClickAction()).onFirst().performClick()
        rule.waitForIdle()
    }
}

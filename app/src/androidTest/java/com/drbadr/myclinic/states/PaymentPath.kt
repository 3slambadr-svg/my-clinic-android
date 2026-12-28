package com.drbadr.myclinic.states

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement

/**
 * نفس طريق الدفعة اللي المستخدم بيمشيه، بأسماء الخانات اللي في `PaymentsScreen.kt`
 * (`payment_patient`، `payment_amount`) وزرار الحفظ (`احفظ`) — نفس اللي `MoneyTapTest`
 * بيدوس عليه. البيرجع `false` معناه الحوار مافتحش، ومش بيرمي: اللي بينادي هو اللي
 * بيقرر إيه معنى الفشل، وبيكتب الشاشة في الرسالة.
 */
object PaymentPath {

    fun openAndFill(rule: ComposeTestRule, patient: String, phone: String, amount: String): Boolean {
        val tapped = runCatching {
            rule.onAllNodes(hasText("+ دفعة")).onFirst().performClick()
        }.isSuccess
        if (!tapped) return false
        rule.waitForIdle()
        val dialog = runCatching {
            rule.waitUntil(15_000) {
                rule.onAllNodes(hasTestTag("payment_amount")).fetchSemanticsNodes().isNotEmpty()
            }
        }.isSuccess
        if (!dialog) return false
        rule.onNodeWithTag("payment_patient").performTextInput(phone)
        rule.waitForIdle()
        runCatching {
            rule.onAllNodes(hasText(patient + " ·", substring = true)).onFirst().performClick()
        }
        rule.waitForIdle()
        rule.onNodeWithTag("payment_amount").performTextReplacement(amount)
        rule.waitForIdle()
        return true
    }

    fun save(rule: ComposeTestRule) {
        rule.onAllNodes(hasText("احفظ") and hasClickAction()).onFirst().performClick()
        rule.waitForIdle()
    }
}

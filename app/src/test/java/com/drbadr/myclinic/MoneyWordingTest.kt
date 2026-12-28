package com.drbadr.myclinic

import com.drbadr.myclinic.core.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * المبلغ اللي ممكن يطلع سالب بيتكتب بالكلام مش بالإشارة.
 *
 * `Money.textOf` بياخد `abs`، فأي سالب بيطلع رقم موجب من غير أي كلمة. `netText`
 * (زيادة/عجز/متصفّي) متحان في `RemindersTest`، والفحص ده بيغطي التانيين:
 * صافي الزيارة (سطر خصم قديم) وحساب الاستور.
 */
class MoneyWordingTest {

    @Test
    fun aNegativeVisitNetReadsAsADiscountLineNotAPrice() {
        assertEquals("خصم 1,000 ج.م", Money.visitNetText(-100_000L))
        assertEquals("800 ج.م", Money.visitNetText(80_000L))
        assertEquals("0 ج.م", Money.visitNetText(0L))
    }

    @Test
    fun theStoreCellSwitchesItsLabelNotOnlyItsNumber() {
        assertEquals("دفعت زيادة" to "500 ج.م", Money.storeLeftText(-50_000L))
        assertEquals("يتبقى" to "500 ج.م", Money.storeLeftText(50_000L))
        assertEquals("يتبقى" to "0 ج.م", Money.storeLeftText(0L))
    }

    @Test
    fun noneOfTheseTextsStartsWithASign() {
        for (p in listOf(-120_000L, -1L, 0L, 1L, 120_000L)) {
            val all = listOf(
                Money.visitNetText(p),
                Money.netText(p),
                Money.storeLeftText(p).first,
                Money.storeLeftText(p).second
            )
            for (text in all) {
                assertFalse("علامة قبل مبلغ: «$text»", text.startsWith("+") || text.startsWith("−") || text.startsWith("-"))
            }
        }
    }
}

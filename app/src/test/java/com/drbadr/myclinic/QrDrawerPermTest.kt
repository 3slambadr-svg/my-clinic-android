package com.drbadr.myclinic

import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.mustLeave
import com.drbadr.myclinic.core.permForRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * صلاحية «رمز التحميل» = `qr`، مش `settings`.
 *
 * الدكتور ٣٠/١٢ ١:١٨: «هو مش بيفتح الإعدادات للمساعدين خالص، فكارت الرمز اللي في آخر
 * الإعدادات مش هيتشاف» — المطلوب صف في الدرج تحت «خروج» بصلاحية `qr` لوحدها.
 *
 * اللي بيتقاس هنا هو الحارس اللي الدرج بيستخدمه (`state.identity.can(perm)`) وحارس
 * الشاشة (`permForRoute` + `mustLeave`)، على حساب زي محمود بالحرف: `qr = true`
 * و`settings = false`. الرسم نفسه بيتصوّر في `AssistantQrDrawerTest` على الجهاز.
 */
class QrDrawerPermTest {

    private val mahmoud = mapOf(
        "book" to true, "checkin" to true, "patients" to true,
        "accounts" to false, "money_view" to false, "expenses" to false,
        "reports" to false, "settings" to false, "prescribe" to false,
        "qr" to true, "backup" to false, "users" to false
    )

    private fun assistant(perms: Map<String, Boolean>) = IdentityState.Ready(
        uid = "u-mahmoud", email = "mahmoud@clinic.test", role = Role.ASSISTANT, perms = perms
    )

    @Test
    fun the_qr_screen_asks_for_qr_and_nothing_else() {
        assertEquals("qr", permForRoute("qr"))
    }

    @Test
    fun an_assistant_with_qr_and_no_settings_reaches_the_qr_screen() {
        val id = assistant(mahmoud)
        assertTrue("الدرج بيظهر الصف بـ can(\"qr\")", id.can("qr"))
        assertFalse("الحساب ده مش عليه settings", id.can("settings"))
        assertFalse("شاشة الرمز مش محتاجة settings", mustLeave(id, "qr"))
        // تعديل مقصود (٢ يناير ٢٠٢٧): كان بيتأكد إن «الإعدادات» مقفولة عليه. قرار
        // الدكتور ١/١ إن الإعدادات مفتوحة لأي حساب، والمفتاح `settings` بقى بيتحكم
        // في الصفوف جوه الصفحة مش في الشاشة نفسها — فالسطر بقى بيتأكد من ده.
        assertFalse("«الإعدادات» مفتوحة لأي حساب (قرار ١/١)", mustLeave(id, "settings"))
    }

    @Test
    fun without_qr_the_screen_closes_even_for_the_doctor() {
        // الدكتور مدير، فبيدخل كل حاجة — والصف بيظهر له. اللي بيتقاس هنا المساعد:
        val id = assistant(mahmoud + ("qr" to false))
        assertFalse(id.can("qr"))
        assertTrue(mustLeave(id, "qr"))
    }
}

package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.DeviceRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * صلاحية «الحسابات» اللي بتفتح تذكيرات الفلوس (مديونيات، تقرير اليوم/الأسبوع/الشهر).
 *
 * العيب اللي التستات دي بتقفله: الفلاج كان بيتكتب في مكان واحد بس، جوه
 * `DeviceRegistry.register`، **بعد** ما توكن FCM ينجح. يعني على بناء التوكن فيه بيفشل
 * كان بيفضل false على تليفون الدكتور، وتذكيرات ٩ بالليل ماكانتش تتبعت أبدًا.
 */
@RunWith(RobolectricTestRunner::class)
class AccountsFlagTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    @Test
    fun theDefaultIsStillClosed() {
        // النهاردة كده، ولازم يفضل كده: مفيش قيمة = أضيق نسخة.
        assertFalse(DeviceRegistry.canSeeAccounts(ctx()))
    }

    @Test
    fun theIdentityCanOpenItWithoutAnyToken() {
        DeviceRegistry.rememberAccounts(ctx(), true)
        assertTrue(DeviceRegistry.canSeeAccounts(ctx()))
    }

    @Test
    fun itFollowsTheIdentityBothWays() {
        DeviceRegistry.rememberAccounts(ctx(), true)
        DeviceRegistry.rememberAccounts(ctx(), false)
        assertFalse(DeviceRegistry.canSeeAccounts(ctx()))
    }

    @Test
    fun anAssistantWithoutAccountsStaysClosed() {
        DeviceRegistry.rememberAccounts(ctx(), false)
        assertFalse(DeviceRegistry.canSeeAccounts(ctx()))
    }
}

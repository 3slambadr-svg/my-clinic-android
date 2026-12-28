package com.drbadr.myclinic

import com.drbadr.myclinic.core.ReminderFallback
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * شبكة أمان التذكيرات: التذكير المخزّن بيتسأل عن الصلاحية **وقت الإرسال**.
 *
 * العيب اللي التستات دي بتقفله: `ReminderFallback` بيخزن التذكيرات المحسوبة (وفيها
 * أسماء ومبالغ) في تفضيلات الجهاز، وبيرجع يبعتها لما القراءة تفشل — من غير ما يسأل
 * إذا كان الجهاز لسه مسموح له بالفلوس. جهاز اتشالت منه «الحسابات» كان بيوصله
 * «محصّل النهاردة …» من نسخة قديمة.
 */
class ReminderFallbackTest {

    @Test
    fun onlyTheAccountsAndReportsRoutesCarryMoney() {
        assertTrue(ReminderFallback.isMoneyRoute("accounts"))
        assertTrue(ReminderFallback.isMoneyRoute("reports"))
        assertFalse("المستلزمات أصناف، مش فلوس", ReminderFallback.isMoneyRoute("supplies"))
        assertFalse(ReminderFallback.isMoneyRoute("home"))
        assertFalse(ReminderFallback.isMoneyRoute("notifications"))
        assertFalse(ReminderFallback.isMoneyRoute(""))
    }

    @Test
    fun theReplayAsksForThePermissionBeforeSending() {
        // فحص سلكة: السؤال لازم يكون جوه replay نفسها، مش في مكان تاني بيتنادى بعدها.
        val f = listOf(
            "src/main/java/com/drbadr/myclinic/core/ReminderFallback.kt",
            "app/src/main/java/com/drbadr/myclinic/core/ReminderFallback.kt"
        ).map { File(it) }.firstOrNull { it.isFile }
            ?: error("مش لاقي ReminderFallback.kt")
        val src = f.readText()
        val start = src.indexOf("fun replay(")
        assertTrue("مفيش replay", start >= 0)
        val body = src.substring(start)
        assertTrue("replay مابتسألش عن canSeeAccounts", body.contains("canSeeAccounts("))
        assertTrue("ومابتستخدمش isMoneyRoute", body.contains("isMoneyRoute("))
        assertTrue(
            "السؤال قبل الإرسال",
            body.indexOf("isMoneyRoute(") < body.indexOf("NotificationCenter.reminder(")
        )
    }
}

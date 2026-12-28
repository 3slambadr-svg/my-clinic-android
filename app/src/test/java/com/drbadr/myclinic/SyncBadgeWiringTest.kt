package com.drbadr.myclinic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * الفحص الستاتيكي لحالة الشبكة على الشاشة: منين الشارة والشريط بياخدوا رأيهم؟
 *
 * العيب اللي اتصلح ٢٨/١٢: شارة «المزامنة السحابية» كانت `when { !Cloud.isReady() …;
 * !enabled …; else -> Pill("☁️ متزامن") }` — يعني «متزامن» معناها «الإعدادات موجودة
 * والمفتاح مفتوح»، مش «فيه شبكة». والشريط اللي فوق كان بيعتمد على `offline` بتتحط
 * مرة واحدة عند فتح التطبيق ومابتنطفيش لما النت يرجع.
 *
 * زي [PendingLabelWiringTest]: بيقرا الملفات المصدرية، من غير أندرويد ومن غير شبكة.
 * بيفشل لو الشارة رجعت ثابتة أو لو العلم رجع يتحدد مرة واحدة — مش لو الملف اتعمله
 * reformat.
 */
class SyncBadgeWiringTest {

    private fun source(rel: String): String {
        val candidates = listOf(rel, "app/$rel")
        for (c in candidates) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    private fun settings(): String =
        source("src/main/java/com/drbadr/myclinic/ui/settings/SettingsPage.kt")

    private fun app(): String = source("src/main/java/com/drbadr/myclinic/ui/App.kt")

    private fun flat(s: String): String = s.replace(Regex("\\s+"), " ").trim()

    @Test
    fun theBadgeIsComputedFromTheLiveNetworkAndTheLiveQueue() {
        val src = flat(settings())
        assertTrue(
            "الشارة لازم تتمرر على حالة الشبكة الحقيقية وحالة الطابور الحية",
            // الشارة بقت بتاخد سبب آخر فشل كمان: «بيزامن…» والسحابة مقفولة بالحصة
            // كانت بتقول للدكتور إن فيه شغل جاري. نفس الشرط، ومعاه الكود.
            src.contains("syncBadge(Cloud.isReady(), enabled, online, pending,") &&
                src.contains("Outbox.lastFailureCode")
        )
        assertTrue(
            "حالة الشبكة في الكارت من علم التطبيق اللي بيتحدّث من النظام",
            src.contains("val online = !state.offline")
        )
        assertTrue(
            "«تعديلات مستنية» من عدّاد الحالة اللي الشريط بيقراه، مش حساب مرة واحدة عند الفتح",
            src.contains("val pending = state.pendingQueue")
        )
    }

    @Test
    fun noHardcodedSyncedPillIsLeftBehind() {
        val src = flat(settings())
        assertFalse(
            "ممنوع شارة «متزامن» ثابتة في الشاشة: النص كله بييجي من syncBadge",
            src.contains("Pill(\"☁️ متزامن\"")
        )
        assertFalse(
            "وممنوع حساب الطابور من Outbox.size() في الكارت — بيفضل على رقمه القديم",
            src.contains("Outbox.size()")
        )
    }

    @Test
    fun theNetworkFlagIsLiveNotSetOnceAtStartup() {
        val src = flat(app())
        assertTrue(
            "التطبيق بيسجّل متابعة الشبكة مرة واحدة ويعرّف العلم منها",
            src.contains("state.watchNetwork(") && src.contains("NetWatch.watch(")
        )
        assertFalse(
            "ممنوع العلم يتحدد بقيمة ثابتة عند فتح التطبيق: `offline = true` في مسار الهوية " +
                "كانت بتفضل مكتوبة بعد ما النت يرجع",
            src.contains("offline = true") || src.contains("offline = false")
        )
        assertTrue(
            "والشريط اللي فوق لسه بيقرا نفس العلم",
            src.contains("if (state.offline && !state.locked)")
        )
    }

    @Test
    fun theAppAsksForTheNetworkStatePermission() {
        val man = source("src/main/AndroidManifest.xml")
        assertTrue(
            "من غير ACCESS_NETWORK_STATE سؤال «فيه نت؟» بيرجع مفيش دايمًا",
            man.contains("android.permission.ACCESS_NETWORK_STATE")
        )
    }
}

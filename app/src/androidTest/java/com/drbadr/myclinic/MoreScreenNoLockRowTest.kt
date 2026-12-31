package com.drbadr.myclinic

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MoreScreen
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.settings.NotificationsPage
import com.drbadr.myclinic.ui.settings.SettingsPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * طلب الدكتور ٣١/١٢ ٣:٣٥ بالصورة: «شيل قفل وخروج اللي فوق دي من هنا بس» — صف
 * «اقفل الآن / خروج» في أول شاشة «المزيد».
 *
 * الشرط اللي مع الطلب: **ماتسيبش الدكتور من غير طريقة يخرج من الحساب.** فالاختبار
 * بيقيس الاتنين مع بعض: الصف مشي من «المزيد»، والفعلين لسه موجودين في
 * الإعدادات ← الأمان (`SecurityCard` في `ui/settings/SettingsPage.kt`).
 *
 * والدرج المنسحب (`Shell.kt`) مالمسناهوش — فيه «اقفل الآن» و«خروج» زي ما هما،
 * و`states/DoctorSixShotsTest` بيحرسهم.
 */
@RunWith(AndroidJUnit4::class)
class MoreScreenNoLockRowTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap())
    }

    private fun render(content: @Composable () -> Unit) {
        rule.setContent { MyClinicTheme(dark = true) { content() } }
        rule.waitForIdle()
        await("الشجرة تتكوّن", TREE_SETTLE_MS) { treeReadable() }
    }

    private fun treeReadable(): Boolean = runCatching {
        rule.onAllNodes(SemanticsMatcher("أي عقدة") { true }).fetchSemanticsNodes()
        true
    }.getOrDefault(false)

    private fun await(label: String, ms: Long, cond: () -> Boolean) {
        val ok = runCatching { rule.waitUntil(ms) { cond() } }.isSuccess
        if (!ok) {
            throw AssertionError("انتظار «$label» خلص من غير نتيجة بعد ${ms}ms. اللي على الشاشة: " + visibleTexts())
        }
    }

    private fun visibleTexts(): String = runCatching {
        rule.onAllNodes(SemanticsMatcher("أي عقدة") { true }).fetchSemanticsNodes()
            .mapNotNull { node -> node.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") }
            .filter { it.isNotBlank() }
            .joinToString(" | ")
            .ifBlank { "(مفيش نص في الشجرة)" }
    }.getOrDefault("(الشجرة مش مقروءة)")

    private fun nodes(text: String): Int =
        rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    private fun exact(text: String): Int =
        rule.onAllNodesWithText(text, substring = false).fetchSemanticsNodes().size

    // ------------------------------------------------------------------ ١

    /** العيب نفسه: الصف مشي، والشاشة الباقية زي ما هي. */
    @Test
    fun the_more_screen_has_no_lock_or_signout_row() {
        render { MoreScreen(doctor()) }

        assertEquals("«اقفل الآن» لسه في «المزيد»", 0, exact("اقفل الآن"))
        assertEquals("«خروج» لسه في «المزيد»", 0, exact("خروج"))
        // الصفوف نفسها مااتلمستش: الإعدادات آخر صف زي ما كانت.
        assertTrue("«الإعدادات» لسه في القايمة", nodes("الإعدادات") > 0)
        assertTrue("و«الحسابات» كمان", nodes("الحسابات") > 0)

        shot("more-screen")
    }

    // ------------------------------------------------------------------ ٢

    /** الشرط: الخروج والقفل لسه موجودين في الإعدادات ← الأمان. */
    @Test
    fun settings_still_has_lock_and_signout() {
        render { SettingsPage(doctor()) }

        assertTrue("«اقفل الآن» لسه في الإعدادات", nodes("اقفل الآن") > 0)
        assertTrue("«تسجيل الخروج» لسه في الإعدادات", nodes("تسجيل الخروج") > 0)
    }

    // ------------------------------------------------------------------ ٣

    /**
     * سطر «الفيبريشن: مفعّل/مقفول» في شاشة التنبيهات (طلبه ٣١/١٢ ٣:٣٧) — والصورة معاه.
     *
     * السطر جوّه كارت الحالة المطوي، فالتست بيفتحه الأول. والحكم مش على لون السطر:
     * المطلوب إنه **يوجد**، وإنه بيقرا من القناة اللي على الجهاز مش من الكود.
     */
    @Test
    fun the_notifications_page_shows_the_vibration_line() {
        render { NotificationsPage(doctor()) }

        assertEquals("السطر مش موجود قبل ما الكارت يتفتح", 0, nodes("الفيبريشن"))
        rule.onAllNodesWithText("حالة الإشعارات والإعدادات", substring = true)[0].performClick()
        await("سطر الفيبريشن", 20_000L) { nodes("الفيبريشن") > 0 }
        assertTrue("السطر ظاهر", nodes("الفيبريشن") > 0)

        shot("notifications-screen")
    }

    // ------------------------------------------------------------------ صورة

    private fun shot(name: String) {
        val dir = InstrumentationRegistry.getInstrumentation().targetContext.filesDir
        runCatching {
            val bmp = rule.onRoot().captureToImage().asAndroidBitmap()
            File(dir, "$name.png").outputStream().use { out ->
                bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
            }
            File(dir, "$name.status.txt").writeText("ok ${bmp.width}x${bmp.height}")
        }.onFailure { e ->
            File(dir, "$name.status.txt").writeText("failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    private companion object {
        const val TREE_SETTLE_MS = 45_000L
    }
}

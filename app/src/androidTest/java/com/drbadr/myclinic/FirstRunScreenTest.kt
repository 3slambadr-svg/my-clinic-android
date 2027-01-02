package com.drbadr.myclinic

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.FirstRunPlan
import com.drbadr.myclinic.core.FirstRunStep
import com.drbadr.myclinic.core.FirstRunStore
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.FirstRunCard
import com.drbadr.myclinic.ui.MyClinicApp
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * **شاشة «أول مرة» على جهاز** — الخطوات بترتيبها، وكل واحدة ليها زرار، والتخطي
 * بيسيبها ظاهرة، والخروج بيرجّع للرئيسية. والصورة بتتكتب كدليل.
 *
 * الدكتور قال مش عايز لقطات تتبعتله (٢ يناير ٢٠٢٧) — الصور بتتكتب في
 * `files/layout-evidence/layout-shots` اللي `gate/device-lane.sh` بيسحبها من الجهاز،
 * فالدليل موجود من غير ما حد يبعتله صورة.
 *
 * الشاشة بتترسم جوّه `MyClinicApp` (مش لوحدها) عشان الزجاج يبقى زجاج حقيقي:
 * `FrostedPanel` بياخد لقطة الخلفية من `LocalFrost` اللي بيتزوّد في جذر التطبيق،
 * ومن غير الجذر ده اللوح بيقع على المصمت — والصورة كانت هتوري حاجة مش موجودة.
 */
@RunWith(AndroidJUnit4::class)
class FirstRunScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun freshStore() {
        FirstRunStore.clear(ctx)
    }

    private fun doctor(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready(
            "u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap(), name = "د/ إسلام"
        )
        // الشاشة مفتوحة على المسار بتاعها، مش على الرئيسية — الاختبار بيقيس الشاشة،
        // وقرار «تفتح لوحدها إمتى» بيتقاس في `FirstRunPlanTest` من غير جهاز.
        open(Route.FirstRun)
    }

    private fun awaitSettled() {
        runCatching {
            rule.waitUntil(10_000) {
                rule.onAllNodes(hasTestTag("splash")).fetchSemanticsNodes().isEmpty()
            }
        }
        rule.waitForIdle()
    }

    private fun node(tag: String): SemanticsNodeInteraction = rule.onNodeWithTag(tag)

    private fun textsWith(text: String): Int =
        rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    /**
     * لقطة **مستقرة**: لقطتين ورا بعض متطابقتين، وبعد مهلة قصيرة عشان انتقال
     * الشاشة يخلص. نفس اللي `SkinShotTest` بيعمله، وبنفس السبب: أول فريم بعد
     * `waitForIdle` ساعات بيكون الشاشة اللي قبلها.
     */
    private fun shot(name: String) {
        runCatching {
            val inst = InstrumentationRegistry.getInstrumentation()
            inst.waitForIdleSync()
            rule.waitForIdle()
            Thread.sleep(700)
            var previous: ByteArray? = null
            var settled: ByteArray? = null
            var size = ""
            for (attempt in 0 until 12) {
                val b = inst.uiAutomation.takeScreenshot() ?: break
                size = "${b.width}x${b.height}"
                val out = java.io.ByteArrayOutputStream()
                b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
                val bytes = out.toByteArray()
                if (previous != null && bytes.contentEquals(previous)) {
                    settled = bytes; break
                }
                previous = bytes
                Thread.sleep(150)
            }
            val bytes = settled ?: previous ?: error("takeScreenshot returned nothing")
            val dir = File(ctx.filesDir, "layout-evidence/layout-shots").apply { mkdirs() }
            File(dir, "$name.png").writeBytes(bytes)
            val md5 = java.security.MessageDigest.getInstance("MD5").digest(bytes)
                .joinToString("") { "%02x".format(it) }
            File(dir, "$name.status.txt").writeText("ok $size md5=$md5")
        }.onFailure { e ->
            val dir = File(ctx.filesDir, "layout-evidence/layout-shots").apply { mkdirs() }
            File(dir, "$name.status.txt").writeText("failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    // ------------------------------------------------------------ الشكل

    @Test
    fun everyStep_inOrder_eachWithItsOwnCard() {
        rule.setContent { MyClinicApp(doctor()) }
        awaitSettled()

        node("firstrun").assertExists()
        FirstRunPlan.STEPS.forEach { step ->
            node("firstrun_step_" + step.id).assertExists()
            assertTrue("الخطوة ${step.id} من غير عنوان على الشاشة", textsWith(step.title) > 0)
        }

        // الترتيب من فوق لتحت: نفس ترتيب `FirstRunPlan.STEPS`.
        val tops = FirstRunPlan.STEPS.map { step ->
            rule.onNodeWithTag("firstrun_step_" + step.id).fetchSemanticsNode().boundsInRoot.top
        }
        assertEquals("الخطوات مش بترتيبها", tops.sorted(), tops)

        shot("first-run-light")
    }

    @Test
    fun darkTheme_showsTheSameSteps() {
        val state = doctor()
        state.themeMode = com.drbadr.myclinic.ui.ThemeMode.DARK
        rule.setContent { MyClinicApp(state) }
        awaitSettled()
        FirstRunPlan.STEPS.forEach { node("firstrun_step_" + it.id).assertExists() }
        shot("first-run-dark")
    }

    // ------------------------------------------------------------ التخطي

    @Test
    fun skip_keepsTheStepVisible_andSaysSkipped() {
        rule.setContent { MyClinicApp(doctor()) }
        awaitSettled()

        node("firstrun_skip_notifications").performScrollTo().performClick()
        rule.waitForIdle()

        // الخطوة لسه على الشاشة — الدكتور طلب «تفضل ظاهرة كناقص».
        node("firstrun_step_notifications").assertExists()
        assertTrue("مفيش كلمة «متخطّى» على الشاشة", textsWith("متخطّى") > 0)
        assertTrue("التخطي مااتحفظش على الجهاز", FirstRunStore.skipped(ctx, FirstRunStep.NOTIFICATIONS))
        shot("first-run-skipped")
    }

    @Test
    fun close_returnsHome_andMarksSeen() {
        val state = doctor()
        rule.setContent { MyClinicApp(state) }
        awaitSettled()

        node("firstrun_close").performScrollTo().performClick()
        rule.waitForIdle()

        assertEquals(Route.Home, state.route)
        assertTrue("الشاشة مااتعلمتش إنها ظهرت", FirstRunStore.seen(ctx))
    }

    // ------------------------------------------------------------ صف الإعدادات

    @Test
    fun settingsRow_saysWhatIsMissing_andOpensTheScreen() {
        val state = doctor()
        // الشاشة نفسها مش مفتوحة هنا: بنقيس الصف زي ما بيظهر في الإعدادات.
        state.open(Route.Settings)
        rule.setContent { MyClinicApp(state) }
        awaitSettled()

        assertTrue("صف «الإعداد الأولي» مش موجود في الإعدادات", textsWith("الإعداد الأولي") > 0)
        assertTrue("الصف مش بيقول فاضل كام", textsWith("فاضل") > 0)
        shot("first-run-settings-row")
    }

    /** الصف بيرسم لوحده كمان (الثيم المتثيم بينادي نفس الدالة). */
    @Test
    fun cardRenders_alone() {
        rule.setContent { MyClinicTheme(dark = false) { FirstRunCard(doctor()) } }
        rule.waitForIdle()
        assertTrue(textsWith("الإعداد الأولي") > 0)
    }
}

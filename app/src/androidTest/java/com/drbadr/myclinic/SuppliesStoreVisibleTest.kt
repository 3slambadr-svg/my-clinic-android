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
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Store
import com.drbadr.myclinic.core.StorePay
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.SuppliesTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * عيب الدكتور ٣١/١٢ ١:٤٦: «الاستور مش بيظهر غير لما اعمل إضافة ناقص جديد».
 *
 * السبب (من الكود، مش تخمين): الاستورات ودفعاتها **مش** جزء من `loadAll` — بيتقروا
 * مرة واحدة عند فتح الشاشة (`FirestoreRepo.loadStores`) عشان حصة فايربيز، يعني أول
 * فريم بيترسم بقايمة فاضية بحق. والرد كان بيتاخد بـ`local.load { }` — إمضاء فاضي:
 * المستودع بيتلي ومفيش أي حالة Compose بتتغيّر، فالشاشة بتفضل على الفريم الأول
 * («0 استور» ومفيش كارت استور) لحد ما حاجة تانية في الشاشة تعمل recomposition —
 * وأسهل حاجة تعملها هي إن الدكتور يضيف نقص، فيقفل الحوار و`newItem` بترجع false.
 *
 * فالاختبار بيحاكي المستودع الحقيقي بالحرف: `stores()` فاضية لحد ما `loadStores`
 * ترد، والرد بييجي **بعد** أول فريم. ومالوش أي لمسة: مفيش ضغط ولا كتابة قبل ما
 * نتأكد إن الاستور ظهر — ده معنى «قبل أي إضافة».
 */
@RunWith(AndroidJUnit4::class)
class SuppliesStoreVisibleTest {

    @get:Rule
    val rule = createComposeRule()

    /**
     * مستودع زي فايربيز في الحاجة الوحيدة اللي بتفرق: القراية بتخلص بعد الفريم الأول.
     *
     * `DemoRepo` نفسه بيتهيّأ وعنده استورات من أول لحظة، فلو استخدمته زي ما هو الاختبار
     * هيبقى أخضر على الشاشة المكسورة كمان — الشاشة كانت بتعرض استورات الديمو على طول
     * لأنها في الذاكرة. اللي بيتحاكي هنا هو الترتيب: فاضي → رد → رسم.
     */
    private class LateStores(private val inner: DemoRepo) : ClinicRepo by inner {
        private var landed = false
        private var waiting: ((Boolean) -> Unit)? = null

        /** عدد مرات القراية — زرار «جرّب تاني» لازم يزوّدها. */
        var loads = 0
            private set

        override fun stores(): List<Store> = if (landed) inner.stores() else emptyList()

        override fun storePaysOf(storeId: String): List<StorePay> =
            if (landed) inner.storePaysOf(storeId) else emptyList()

        override fun allStorePays(): List<StorePay> = if (landed) inner.allStorePays() else emptyList()

        override fun loadStores(onDone: (Boolean) -> Unit) {
            loads++
            waiting = onDone
        }

        /** الرد وصل بنجاح، زي مستمع فايربيز على الـmain. */
        fun land() {
            landed = true
            val w = waiting
            waiting = null
            w?.invoke(true)
        }

        /** الرد رجع فشل (شبكة/صلاحية) — الاستورات لسه مش معروفة. */
        fun fail() {
            val w = waiting
            waiting = null
            w?.invoke(false)
        }
    }

    private fun doctor(repo: ClinicRepo): AppState = AppState(demo = true, initialRepo = repo).apply {
        identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap())
    }

    private fun lateRepo(): LateStores = LateStores(DemoRepo(canBrowsePatients = true))

    private fun render(content: @Composable () -> Unit) {
        // **بثيم التطبيق، مش MaterialTheme عريانة.** الصورة اللي بتطلع من الاختبار
        // هي اللي بتتبعت للدكتور، وبلون MaterialTheme الافتراضي الشاشة بتطلع رمادي
        // فاتح ومش شبه شاشته خالص (رن 52872232187). `dark = true` زي وضعه.
        rule.setContent { MyClinicTheme(dark = true) { content() } }
        rule.waitForIdle()
        // «No compose hierarchies found in the app» معناها إن الشجرة لسه ماتكوّنتش،
        // مش إن الشاشة فاضية — نفس الحارس اللي في AssistantBookCheckinTest.
        //
        // والمهلة واسعة عن قصد: أول اختبار في الصنف بيدفع تمن أول نشاط على إيميوليتور
        // بارد (رن 52865383593: الاختبار ده بالذات وقع على ١٠ ثواني، والتاني والتالت
        // عدّوا بنفس الشجرة). والرسالة بتقول **مستني إيه** — عشان الفشل الجاي مايتخمّنش.
        await("الشجرة تتكوّن", TREE_SETTLE_MS) { treeReadable() }
    }

    /**
     * انتظار باسم. `waitUntil` لوحدها بترمي «Condition still not satisfied» من غير ما
     * تقول مستنية إيه، وكان الفشل بيتقري على إنه عيب في التطبيق وهو مهلة في الأداة.
     */
    private fun await(label: String, ms: Long, cond: () -> Boolean) {
        val ok = runCatching { rule.waitUntil(ms) { cond() } }.isSuccess
        if (!ok) {
            throw AssertionError("انتظار «$label» خلص من غير نتيجة بعد ${ms}ms. اللي على الشاشة: " + visibleTexts())
        }
    }

    /** كل النصوص اللي في الشجرة، عشان الفشل يقول اللي شافه بنفسه. */
    private fun visibleTexts(): String = runCatching {
        rule.onAllNodes(SemanticsMatcher("أي عقدة") { true }).fetchSemanticsNodes()
            .mapNotNull { node -> node.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") }
            .filter { it.isNotBlank() }
            .joinToString(" | ")
            .ifBlank { "(مفيش نص في الشجرة)" }
    }.getOrDefault("(الشجرة مش مقروءة)")

    private fun treeReadable(): Boolean = runCatching {
        rule.onAllNodes(SemanticsMatcher("أي عقدة") { true }).fetchSemanticsNodes()
        true
    }.getOrDefault(false)

    private fun nodes(text: String): Int =
        rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    /** مطابقة تامة: «0 استور» مش هتعدّي على «2 استور». */
    private fun exact(text: String): Int =
        rule.onAllNodesWithText(text, substring = false).fetchSemanticsNodes().size

    // ------------------------------------------------------------------ ١

    /**
     * الاختبار اللي بيقيس العيب نفسه: من غير أي لمسة، والاستور لازم يبان.
     * قبل الإصلاح كان بيفضل «0 استور» للأبد.
     */
    @Test
    fun the_store_shows_up_without_adding_anything() {
        val repo = lateRepo()
        val state = doctor(repo)
        render { SuppliesTab(state) }

        // ١) لسه بتقرا: مفيش «0 استور» على الشاشة. الصفر هنا كذب، مش معلومة.
        assertTrue(
            "الشاشة لازم تقول إنها بتقرا، مش صفر استور (اللي على الشاشة: " +
                rule.onAllNodesWithText("استور", substring = true).fetchSemanticsNodes().size + " عقدة)",
            nodes("بيقرا الاستورات…") > 0
        )
        assertEquals("مايقولش «0 استور» وهو لسه بيقرا", 0, exact("0 استور"))

        // ٢) الرد وصل — زي فايربيز، من غير ما حد يلمس حاجة.
        rule.runOnUiThread { repo.land() }

        await("كارت الاستور يترسم بعد القراية", STORE_SETTLE_MS) { nodes("استور النور") > 0 }
        assertTrue("كارت الاستور الأول ظهر", nodes("استور النور") > 0)
        assertTrue("وكارت الاستور التاني كمان", nodes("استور الشفاء") > 0)
        assertTrue("والعدّاد بقى 2 مش 0", exact("2 استور") > 0)
        assertEquals("والعدّاد القديم مابقاش موجود", 0, exact("0 استور"))
        assertTrue("وزرار «+ استور جديد» مرسوم", nodes("+ استور جديد") > 0)

        shot("supplies-fixed")
    }

    // ------------------------------------------------------------------ ٢

    /** القراية اللي فشلت مش زي «مفيش استورات»: لازم تقول السبب وتدّي طريق لإعادة المحاولة. */
    @Test
    fun a_failed_read_says_so_and_offers_a_retry() {
        val repo = lateRepo()
        val state = doctor(repo)
        render { SuppliesTab(state) }

        rule.runOnUiThread { repo.fail() }

        await("سطر فشل القراية", STORE_SETTLE_MS) { nodes("الاستورات ماقريتش") > 0 }
        assertTrue("بتقول إن القراية فشلت", nodes("الاستورات ماقريتش") > 0)
        assertEquals("ومش بتقول صفر استور", 0, exact("0 استور"))
        assertTrue("وفي زرار «جرّب تاني»", nodes("جرّب تاني") > 0)

        val before = repo.loads
        rule.onAllNodesWithText("جرّب تاني", substring = false)[0].performClick()
        rule.waitForIdle()
        assertEquals("الزرار بيقرا تاني فعلًا", before + 1, repo.loads)
    }

    // ------------------------------------------------------------------ ٣

    /**
     * والطرف التاني: لو المستودع رد فورًا (زي الديمو) الشاشة مابتقولش «بيقرا…» للأبد،
     * وبتعرض الاستورات في نفس الفريم. حارس ضد إصلاح بيكسر الحالة المتزامنة.
     */
    @Test
    fun an_instant_read_shows_the_stores_and_leaves_no_loading_line() {
        val state = doctor(DemoRepo(canBrowsePatients = true))
        render { SuppliesTab(state) }

        assertTrue("الاستور ظاهر", nodes("استور النور") > 0)
        assertTrue("والعدّاد 2", exact("2 استور") > 0)
        assertEquals("ومفيش سطر «بيقرا» عالق", 0, nodes("بيقرا الاستورات…"))
    }

    // ------------------------------------------------------------------ صورة

    /**
     * صورة الشاشة بعد الإصلاح — للدكتور، مش حكم.
     *
     * لو الجهاز ماقدرش ياخد الصورة الاختبار **مايفشلش** بسببها: الحكم هو التأكيدات
     * فوق. بنكتب ملف حالة عشان اللي بيقرا الدليل يعرف إن الصورة مش موجودة ليه.
     */
    private fun shot(name: String) {
        // **`filesDir` مش `getExternalFilesDir`**: الأول رجع null على الإيموليتور في رن
        // 52868676590 (التلاتة طلعوا `shot=no`)، فالصورة ماتسحبتش. المجلد الداخلي
        // بيتسحب بـ`adb exec-out run-as` — نفس الطريق اللي اللينز بتسحب بيه الدليل.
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
        /**
         * سقف ظهور الشجرة. واسع عن قصد: بيتدفع تمنه في التشغيل الفاشل بس.
         * ١٠ ثواني كانت قليلة على أول نشاط في إيميوليتور بارد (رن 52865383593).
         */
        const val TREE_SETTLE_MS = 45_000L
        /** سقف رسم الكارت بعد ما القراية ترد: قراية محلية، مش شبكة. */
        const val STORE_SETTLE_MS = 20_000L
    }
}

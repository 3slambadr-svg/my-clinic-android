package com.drbadr.myclinic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicApp
import com.drbadr.myclinic.ui.skins.Skins
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * **صورة لكل ثيم** (الدكتور ١/١ ٦:٢٨ ص): الرئيسية + الإعدادات وكارت الثيم، ستة ثيمات،
 * على نفس الجهاز ونفس الإعدادات عشان الفرق بينهم يبان حقيقي مش صور متطابقة.
 *
 * بيترسم `MyClinicApp` كامل (ديمو + بيانات) — مش كارت الثيم لوحده — لأن المطلوب
 * «الشكل اللي الدكتور هيشوفه»، ومكتوب في `filesDir` عشان اللينة تسحبها بـ`run-as`.
 */
@RunWith(AndroidJUnit4::class)
class SkinShotTest {

    @get:Rule
    val rule = createComposeRule()

    /** آخر صورة اتكتبت — اللقطة الجديدة لازم تختلف عنها (الشاشات هنا مختلفة بالضرورة). */
    private var lastShot: ByteArray? = null

    private fun doctor(): AppState = AppState(demo = true).apply {
        // **اسم مش فاضي**: `App.kt` بيفتح حوار «اسمك إيه؟» لما `name` يبقى فاضي،
        // والحوار ده كان بيقعد فوق كل صورة — كل الصور طلعت شاشة الإعدادات + الحوار.
        identity = IdentityState.Ready(
            "u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap(), name = "د/ إسلام"
        )
    }

    /**
     * لقطة **مستقرة**: `takeScreenshot` بياخد آخر فريم اتقدّم للشاشة، و`waitForIdleSync`
     * بيرجع وCompose لسه مابعتش الفريم الجديد — فكل لقطة كانت بتطلع الشاشة اللي **قبلها**
     * (وده اللي خلّى `royal_gold-home` نسخة بالبايت من `default-settings`، و`neon-settings`
     * صورة رئيسية). الحل: ناخد لقطات ورا بعض لحد ما لقطتين متتاليتين يتطابقوا — ساعتها
     * الشاشة قفلت فعلًا — ونكتب الأخيرة.
     */
    private fun shot(name: String, elapsedMs: Long? = null) {
        runCatching {
            val inst = InstrumentationRegistry.getInstrumentation()
            inst.waitForIdleSync()
            rule.waitForIdle()
            val png = android.graphics.Bitmap.CompressFormat.PNG
            // **مهلة قبل ما نبدأ نصطاد الفريم المستقر.** الانتقال بين الشاشات بيرسم
            // أنيميشن، ولقطتين متطابقتين وسط الأنيميشن بيبقوا «مستقرين» وهما لسه نص
            // الطريق: `glass-home` طلعت فيها بقايا الشاشة اللي قبلها في الشريط السفلي.
            Thread.sleep(700)
            var previous: ByteArray? = null
            var settled: ByteArray? = null
            var size = ""
            for (attempt in 0 until 12) {
                val b = inst.uiAutomation.takeScreenshot() ?: break
                size = "${b.width}x${b.height}"
                val out = java.io.ByteArrayOutputStream()
                b.compress(png, 100, out)
                val bytes = out.toByteArray()
                // **ومش نفس اللقطة اللي قبلها.** قاعدة «لقطتين متطابقتين» لوحدها بتقفل
                // على فريم قديم ساكن: `royal_gold-settings` طلعت نسخة بالبايت من
                // `royal_gold-home` لأن الشاشة الجديدة كانت لسه ماتقدّمتش. كل لقطة هنا
                // شاشة مختلفة عن اللي قبلها، فالتطابق معناه «لسه ماشوفناش الجديدة».
                val sameAsLastShot = bytes.contentEquals(lastShot)
                if (previous != null && bytes.contentEquals(previous) && !sameAsLastShot) {
                    settled = bytes; break
                }
                previous = bytes
                Thread.sleep(150)
            }
            val bytes = settled ?: previous ?: error("takeScreenshot returned nothing")
            lastShot = bytes
            val dir = inst.targetContext.filesDir
            File(dir, "$name.png").writeBytes(bytes)
            val md5 = java.security.MessageDigest.getInstance("MD5").digest(bytes)
                .joinToString("") { "%02x".format(it) }
            File(dir, "$name.status.txt").writeText(
                "ok $size md5=$md5" + (elapsedMs?.let { " ms=$it" } ?: "")
            )
        }.onFailure { e ->
            val dir = InstrumentationRegistry.getInstrumentation().targetContext.filesDir
            File(dir, "$name.status.txt").writeText("failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    /**
     * **لقطة بعد السكرول لآخر الليستة** (٢ يناير ٢٠٢٧): سؤال الأب كان «هل آخر صف بيدخل
     * تحت الشريط السفلي؟». التصميم بيخلي المحتوى يعدّي تحت الشريط والحجز جوه السكرول،
     * فلقطة أعلى الليستة بتبان مقصوصة وهي مش عيب. اللقطة دي بتحسم: لو آخر صف طلع فوق
     * الشريط يبقى التصميم شغال؛ لو فضل تحته يبقى عيب حقيقي.
     */
    /** **مافيش لقطة وشاشة الفتح لسه ظاهرة** (٢ يناير ٢٠٢٧): شاشة الفتح ساكنة،
     *  وكاشف «فريمين متطابقين» كان بيعتبرها شاشة مستقرة ويكتبها مكان الشاشة. */
    private fun waitForSplashGone() {
        runCatching {
            rule.waitUntil(10_000) {
                rule.onAllNodes(androidx.compose.ui.test.hasTestTag("splash"))
                    .fetchSemanticsNodes().isEmpty()
            }
        }
    }

    private fun scrollToEndAndShoot(name: String) {
        runCatching {
            repeat(8) {
                rule.onAllNodes(androidx.compose.ui.test.hasScrollAction())[0]
                    .performTouchInput { swipeUp() }
                rule.waitForIdle()
            }
        }
        shot(name)
    }

    @Test
    fun everySkinShootsHomeAndSettings() {
        val skins = Skins.ALL
        assertTrue("مفيش ثيمات", skins.isNotEmpty())
        // **`setContent` مرة واحدة لكل تست.** النسخة القديمة كانت بتناديها جوه الحلقة
        // (و`setContent { }` في الآخر)، وCompose بيرمي `IllegalStateException: Cannot call
        // setContent twice per test!` — وده اللي وقّع `one-probe` (17 تست، 1 فاشل) وخلّى
        // صور الثيمات متنزلش خالص.
        //
        // `state.skinId` نفسه `mutableStateOf` جوه `AppState`، فتغييره بيعيد الرسم من غير
        // ما نبني المحتوى تاني.
        // **امسح صور التشغيلات القديمة الأول.** الجهاز بييجي بلقطة فيها ملفات من رَنات
        // سابقة، والسحب بياخد كل PNG في `filesDir` — فالآرتيفاكت كان فيه صور بأسماء
        // ثيمات قديمة (clinical_blue/daylight/…) وصورة اسمها «royal_gold-home» وهي
        // شاشة الإعدادات. الصور كانت بتوصل غلط مش ناقصة.
        runCatching {
            InstrumentationRegistry.getInstrumentation().targetContext.filesDir
                .listFiles()
                ?.filter { it.name.endsWith(".png") || it.name.endsWith(".status.txt") }
                ?.forEach { it.delete() }
        }
        val state = doctor()
        rule.setContent { MyClinicApp(state) }
        rule.waitForIdle()
        waitForSplashGone()
        for (skin in skins) {
            state.skinId = skin.id
            // **زمن الرئيسية** — من `open(Home)` لحد ما الشاشة تستقر واللقطة تتكتب.
            // بيتسجل في `skin-<id>-home.status.txt` كـ`ms=`، عشان مقارنة «قبل/بعد»
            // الضباب على الكروت تبقى رقم من نفس الهارنس مش إحساس.
            val homeStarted = System.nanoTime()
            state.open(com.drbadr.myclinic.ui.Route.Home)
            waitForSplashGone()
            rule.waitForIdle()
            // **نتأكد إننا على الرئيسية فعلًا** قبل اللقطة. `open` بيغيّر المسار، بس
            // الشاشة اللي بتترسم بتتأكد من نص موجود فيها — من غير كده الصورة بتطلع
            // للشاشة اللي قبلها ومحدش يعرف.
            // **`runCatching` بالقصد**: لو النص اتغيّر في ثيم، الصورة تفضل تتاخد
            // (والانتظار بيدّي الفرصة للفريم يقفل) بدل ما التست يفشل على نص.
            // **بدون `runCatching`**: الصورة اللي بتطلع لشاشة تانية أسوأ من تست أحمر —
            // الأحمر بيقول الحقيقة، والصورة الغلط بتوصل للدكتور. لو النص مش موجود، التست
            // بيفشل ومحدش بيشحن صورة مضلّلة.
            rule.waitUntil(10_000) {
                rule.onAllNodesWithText("حجوزات النهاردة").fetchSemanticsNodes().isNotEmpty()
            }
            shot("skin-" + skin.id + "-home", (System.nanoTime() - homeStarted) / 1_000_000)
            // الإعدادات: فيها كارت الثيم
            state.open(com.drbadr.myclinic.ui.Route.Settings)
            rule.waitForIdle()
            rule.waitUntil(10_000) {
                rule.onAllNodesWithText("الثيم").fetchSemanticsNodes().isNotEmpty()
            }
            shot("skin-" + skin.id + "-settings")
            scrollToEndAndShoot("skin-" + skin.id + "-settings-end")
            // **باقي الشاشات الخمس** (٢ يناير ٢٠٢٧): المدفوعات، «المزيد»، والمواعيد.
            // كل واحدة بنص موجود فيها فعلًا، ولو النص مش موجود التست بيفشل بدل ما
            // تطلع صورة لشاشة تانية.
            state.open(com.drbadr.myclinic.ui.Route.Payments)
            rule.waitForIdle()
            rule.waitUntil(10_000) {
                rule.onAllNodesWithText("+ دفعة").fetchSemanticsNodes().isNotEmpty()
            }
            shot("skin-" + skin.id + "-payments")
            scrollToEndAndShoot("skin-" + skin.id + "-payments-end")

            // «المزيد» مش مسار — بيتفتح بعلم على الحالة (`state.moreOpen`)، والمفتاح
            // اللي بيميّزها عن غيرها هو صف «الفواتير» اللي مابيظهرش في شاشة تانية.
            state.moreOpen = true
            rule.waitForIdle()
            rule.waitUntil(10_000) {
                rule.onAllNodesWithText("الفواتير").fetchSemanticsNodes().isNotEmpty()
            }
            shot("skin-" + skin.id + "-more")
            scrollToEndAndShoot("skin-" + skin.id + "-more-end")
            state.moreOpen = false
            rule.waitForIdle()

            // **«المالية»** (٢ يناير ٢٠٢٧): تاب واحد جواه تابين فرعيين. اللقطة دي
            // بتأكد إن التابين ظاهرين وإن الفواتير هي الافتراضية.
            state.open(com.drbadr.myclinic.ui.Route.Finance)
            rule.waitForIdle()
            rule.waitUntil(10_000) {
                rule.onAllNodesWithText("الفواتير").fetchSemanticsNodes().isNotEmpty()
            }
            shot("skin-" + skin.id + "-finance")

            state.open(com.drbadr.myclinic.ui.Route.Bookings)
            rule.waitForIdle()
            rule.waitUntil(10_000) {
                rule.onAllNodesWithText("الحجوزات").fetchSemanticsNodes().isNotEmpty()
            }
            shot("skin-" + skin.id + "-bookings")
            scrollToEndAndShoot("skin-" + skin.id + "-bookings-end")

            // **ليل**: نفس الشاشة بنفس الثيم في الوضع الليلي — الظل الليلي أرقامه
            // مختلفة في النموذج، فالمقارنة بتحتاجه. الأساسي مستثنى بقصد.
            // **النهار والليل لكل الثمانية** (طلب الدكتور ١/١: ٢٤ لقطة = ٨ ثيمات ×
            // نهار وليل). كان الأساسي مستثنى؛ بقى داخل زي الباقي عشان المقارنة تبقى
            // كاملة، ومحدش يقول «الأساسي مش متصوّر في الليل».
            run {
                state.dark = true
                state.open(com.drbadr.myclinic.ui.Route.Home)
                rule.waitForIdle()
                rule.waitUntil(10_000) {
                    rule.onAllNodesWithText("حجوزات النهاردة").fetchSemanticsNodes().isNotEmpty()
                }
                shot("skin-" + skin.id + "-home-dark")
                state.dark = false
                state.open(com.drbadr.myclinic.ui.Route.Settings)
                rule.waitForIdle()
            }
        }
    }

    /**
     * **أيقونات شريط النظام بتتبع لون الشريط، مش لون الصفحة** (شكوى الدكتور ٢/١).
     *
     * اللي كان بيحصل: العلم بيتحسب من `dark` = سواد **الصفحة**، وستة ثيمات شريطها
     * غامق في الوضع النهاري كمان. في الذهبي نهارًا: صفحة كريمي، شريط أسود، وأيقونات
     * غامقة عليه — اللي في صورته بالحرف.
     *
     * التست بيقرا العلم من **النافذة** نفسها (مش من الشاشة) في تلات حالات، وبيقيس
     * إن اللون اللي بيتحط معتم:
     *   ١. الأساسي نهارًا — الشريط فاتح (0xF4F6F8) → أيقونات غامقة.
     *   ٢. الأساسي ليلًا — الشريط غامق → أيقونات فاتحة.
     *   ٣. ذهبي نهارًا — الصفحة كريمي والشريط أسود → أيقونات **فاتحة** (ده اللي كان مكسور).
     *
     * والتبديل بيحصل في نفس الـcomposition (بعد `waitForIdle` مباشرة، من غير إعادة
     * تشغيل التطبيق) — وده اللي بيغطي طلب «لحظيًا».
     */
    @Suppress("DEPRECATION")
    @Test
    fun theSystemBarIconsFollowTheBarNotThePage() {
        val state = doctor()
        var hostView: android.view.View? = null
        rule.setContent {
            MyClinicApp(state)
            val v = androidx.compose.ui.platform.LocalView.current
            androidx.compose.runtime.SideEffect { hostView = v }
        }
        rule.waitForIdle()
        val view = hostView ?: error("مفيش View من الـcomposition")
        var ctx: android.content.Context? = view.context
        while (ctx is android.content.ContextWrapper && ctx !is android.app.Activity) {
            ctx = ctx.baseContext
        }
        val window = (ctx as? android.app.Activity)?.window ?: error("مفيش Activity")
        fun lightIcons(): Boolean =
            androidx.core.view.WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars

        // ١) الأساسي نهارًا.
        state.skinId = Skins.DEFAULT_ID
        state.dark = false
        rule.waitForIdle()
        assertTrue("الأساسي نهارًا: الشريط فاتح فلازم أيقونات غامقة", lightIcons())
        assertEquals(
            "الأساسي نهارًا: لون شريط الحالة لازم يكون معتم",
            255, android.graphics.Color.alpha(window.statusBarColor)
        )

        // ٢) الأساسي ليلًا — من غير restart، بس بتغيير الوضع.
        state.dark = true
        rule.waitForIdle()
        assertFalse("الأساسي ليلًا: الشريط غامق فلازم أيقونات فاتحة", lightIcons())

        // ٣) ذهبي نهارًا: الشريط غامق والصفحة فاتحة — الأيقونات تتبع الشريط.
        state.dark = false
        state.skinId = "royal_gold"
        rule.waitForIdle()
        assertFalse("ذهبي نهارًا: الشريط أسود فلازم أيقونات فاتحة", lightIcons())
        assertEquals(
            "ذهبي نهارًا: لون شريط الحالة لازم يكون معتم",
            255, android.graphics.Color.alpha(window.statusBarColor)
        )
    }

}

package com.drbadr.myclinic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * «مفيش طريق يتخطى شاشة الباسورد الجديد» — التلات طرق اللي في الطلب، كل واحدة ووين بتتقاس:
 *
 *  ١) **الرجوع (back):** الشاشة بتتحسب قبل أي `BackHandler` في `App.kt`. يعني مفيش
 *     معالج رجوع مركّب وهي على الشاشة؛ دوسة الرجوع بتقفل التطبيق، وأول ما يتفتح تاني
 *     الحاجز لسه مقفول (ده مقيس على Robolectric في `NewPasswordGateTest`).
 *  ٢) **الـdeep link:** الـ`AndroidManifest.xml` مالوش أي `android:scheme`، والـ`MainActivity`
 *     مالهاش غير فلتر `MAIN`/`LAUNCHER` واحد. يعني مفيش intent من برّه التطبيق بيفتح
 *     مسار جواه أصلًا — مفيش لينك يتخطى بيه.
 *  ٣) **إعادة التشغيل:** العلامة على الجهاز، ومش بتتكتب غير من نجاح الشاشة
 *     (`NewPasswordGateTest`).
 *
 * الملف ده بيقيس **بنية** الملفات (نصها) مش سلوك وقت تشغيل، وده مكتوب هنا صريح عشان
 * محدش يقرا الأخضر على إنه أكبر من كده: الفحص على الجهاز هو اللي بيغطي اللي فاضل.
 */
class NewPasswordNoBypassTest {

    private fun src(rel: String): String {
        val f = listOf(File(rel), File("app/$rel")).firstOrNull { it.isFile }
            ?: error("مش لاقي $rel — التست بيتشغّل من جذر الموديول (app/)")
        return f.readText()
    }

    // ── ٢) مفيش deep link ───────────────────────────────────────────────

    @Test
    fun the_manifest_declares_no_deep_link() {
        val manifest = src("src/main/AndroidManifest.xml")
        assertFalse(
            "أي android:scheme في الـmanifest = intent من برّه يقدر يفتح التطبيق على مسار",
            Regex("android:scheme").containsMatchIn(manifest)
        )
    }

    @Test
    fun the_only_way_in_is_the_launcher() {
        val manifest = src("src/main/AndroidManifest.xml")
        val activity = Regex(
            "<activity\\b[^>]*android:name=\"\\.MainActivity\".*?</activity>",
            RegexOption.DOT_MATCHES_ALL
        ).find(manifest)?.value ?: error("مش لاقي MainActivity في الـmanifest")

        assertEquals(
            "MainActivity ليها فلتر واحد بس",
            1,
            Regex("<intent-filter>").findAll(activity).count()
        )
        assertTrue("الفلتر هو MAIN", activity.contains("android.intent.action.MAIN"))
        assertTrue("الفلتر هو LAUNCHER", activity.contains("android.intent.category.LAUNCHER"))
        assertFalse("مفيش <data> جوه فلتر النشاط", Regex("<data\\b").containsMatchIn(activity))
    }

    // ── ١) الرجوع: الشاشة قبل أي معالج رجوع ─────────────────────────────

    @Test
    fun the_gate_is_decided_before_any_back_handling() {
        val app = src("src/main/java/com/drbadr/myclinic/ui/App.kt")
        val gate = app.indexOf("NewPasswordGate.done(")
        val back = app.indexOf("BackHandler(")
        assertTrue("الحاجز مش موجود في App.kt", gate > 0)
        assertTrue("مفيش BackHandler في App.kt", back > 0)
        assertTrue(
            "الحاجز لازم يتحسب قبل أي BackHandler — وإلا الرجوع يشيل الشاشة",
            gate < back
        )
    }

    @Test
    fun the_gate_returns_before_the_shell_is_drawn() {
        val app = src("src/main/java/com/drbadr/myclinic/ui/App.kt")
        val gate = app.indexOf("NewPasswordGate.done(")
        val screen = app.indexOf("NewPasswordScreen(", gate)
        val after = app.indexOf("return@MyClinicTheme", screen)
        assertTrue("الشاشة مش مركّبة بعد الحاجز", screen > gate)
        assertTrue("الشاشة لازم ترجع قبل ما الشل يترسم", after > screen)
        // الرجوع بعد الشاشة على طول: مفيش شاشة تانية بتترسم بينهم.
        assertTrue(
            "بين الشاشة والرجوع كود كتير — أكيد حاجة بتترسم قبل الرجوع",
            after - screen < 400
        )
    }

    // ── ٥) الشاشة نفسها مالها تخطّي ────────────────────────────────────

    @Test
    fun the_screen_takes_no_skip_or_dismiss_callback() {
        val file = src("src/main/java/com/drbadr/myclinic/ui/auth/NewPasswordScreen.kt")
        val sig = Regex("fun NewPasswordScreen\\s*\\(([^)]*)\\)", RegexOption.DOT_MATCHES_ALL)
            .find(file)?.groupValues?.get(1)
            ?: error("مش لاقي توقيع NewPasswordScreen")

        val params = sig.split(",")
            .map { it.substringBefore(":").trim() }
            .filter { it.isNotEmpty() }
        assertEquals(
            "الشاشة بتاخد الإيميل والـuid وإنها خلصت — ومفيش دالة تخطّي/إلغاء",
            listOf("email", "uid", "onDone"),
            params
        )
    }

    @Test
    fun the_screen_has_no_back_handler_and_no_skip_button() {
        val file = src("src/main/java/com/drbadr/myclinic/ui/auth/NewPasswordScreen.kt")
        assertFalse("الشاشة مركّبة BackHandler — الرجوع يبقى طريق تخطّي", file.contains("BackHandler"))
        assertFalse("الشاشة فيها زرار تخطّي", file.contains("تخطّي\"") || file.contains("تخطي\""))
        assertTrue("الشاشة لازم تقول للمستخدم إن مفيش تخطّي", file.contains("مفيش تخطّي"))
    }
}

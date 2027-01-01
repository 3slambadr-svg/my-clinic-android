package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ThemeMode
import com.drbadr.myclinic.ui.skins.DefaultSkin
import com.drbadr.myclinic.ui.skins.Skins
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * حفظ الثيم — من غير إيميوليتور، لأنه منطق مش بكسل: إيه اللي بيتحفظ، وإيه اللي
 * التطبيق بيقراه بعد ما يتقفل ويتفتح، وإيه اللي بيحصل لو المفتاح المحفوظ بايظ.
 *
 * المفتاح `theme_skin`، والقيمة معرّف من `Skins.ALL`. الافتراضي (مفيش اختيار) هو
 * `default` = التطبيق زي ما هو. الاختيار عايش جنب `theme_mode` (نهار/ليل/حسب النظام)
 * ومابيلمسوش.
 *
 * **اللي مش مقاس هنا:** إن الشاشة بترسم الثيم فعلًا — ده محتاج إطار جهاز، والاختبار
 * ده مابيدّعيش إنه بيقيسه. اللي بيتقاس إن الاختيار بيتحفظ وبيوصل لـ`state.skin` بعد
 * إعادة التشغيل، وده اللي الشجرة بترسم بيه.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ThemeSkinSaveTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    private fun prefs() = ctx().getSharedPreferences("clinic", Context.MODE_PRIVATE)

    private fun freshInstall() {
        prefs().edit().clear().commit()
    }

    /** تنصيب جديد: مفيش اختيار محفوظ، فالتطبيق بيمشي على الثيم الافتراضي. */
    @Test
    fun `a fresh install shows the default theme`() {
        freshInstall()
        val s = AppState(demo = true, appContext = ctx())

        assertEquals("من غير اختيار = الافتراضي", Skins.DEFAULT_ID, s.skinId)
        assertSame("والثيم نفسه هو كائن الافتراضي", DefaultSkin, s.skin)
        assertSame("وبالِت النهار بتاع التطبيق الحالي", com.drbadr.myclinic.ui.LightPalette, s.skin.light)
        assertNull("مفيش مفتاح محفوظ في تنصيب جديد", prefs().getString("theme_skin", null))
    }

    /** اختيار ثيم بيتحفظ، وبيتقرا تاني بعد إعادة التشغيل. */
    @Test
    fun `choosing a theme is saved and read back after a restart`() {
        freshInstall()
        val target = Skins.ALL.first { it.id != Skins.DEFAULT_ID }

        val first = AppState(demo = true, appContext = ctx())
        first.skinId = target.id

        assertEquals("الاختيار اتكتب في المفتاح الصح", target.id, prefs().getString("theme_skin", null))
        assertEquals("والحالة اتغيّرت في نفس اللحظة", target.id, first.skinId)

        // إعادة تشغيل: كائن جديد بيقرا من القرص.
        val second = AppState(demo = true, appContext = ctx())
        assertEquals("الاختيار رجع بعد إعادة التشغيل", target.id, second.skinId)
        assertSame("والثيم اللي الشجرة بترسم بيه هو المحفوظ", target, second.skin)
        assertSame("وبالِته هي اللي بتوصل للشاشات", target.light, second.skin.light)
    }

    /**
     * كل ثيم في القايمة بيتحفظ ويرجع — مفيش ثيم بيضيع في الحفظ.
     *
     * اللوب على `Skins.ALL` مش على أسماء: الثيم السابع اللي بيتضاف بكرة بيتغطى
     * بالاختبار ده من غير ما حد يلمسه.
     */
    @Test
    fun `every theme in the catalog can be chosen and survives a restart`() {
        freshInstall()
        Skins.ALL.forEach { skin ->
            AppState(demo = true, appContext = ctx()).skinId = skin.id

            assertEquals(
                "الثيم «${skin.id}» مش هو اللي اتحفظ",
                skin.id,
                prefs().getString("theme_skin", null)
            )
            val afterRestart = AppState(demo = true, appContext = ctx())
            assertEquals("الثيم «${skin.id}» مارجعش بعد إعادة التشغيل", skin.id, afterRestart.skinId)
            assertSame("الثيم «${skin.id}» رجع ككائن تاني", skin, afterRestart.skin)
        }
    }

    /** الرجوع للافتراضي بيتحفظ كاختيار صريح، مش بمسح المفتاح. */
    @Test
    fun `going back to the default is saved too`() {
        freshInstall()
        val other = Skins.ALL.first { it.id != Skins.DEFAULT_ID }
        val s = AppState(demo = true, appContext = ctx())
        s.skinId = other.id
        s.skinId = Skins.DEFAULT_ID

        assertEquals(Skins.DEFAULT_ID, prefs().getString("theme_skin", null))
        val afterRestart = AppState(demo = true, appContext = ctx())
        assertEquals("رجع للافتراضي وبيفضل عليه", Skins.DEFAULT_ID, afterRestart.skinId)
        assertSame(DefaultSkin, afterRestart.skin)
    }

    /** مفتاح بايظ أو معرّف من نسخة قديمة: الافتراضي، مش كراش ولا شاشة بيضا. */
    @Test
    fun `an unknown saved id falls back to the default`() {
        freshInstall()
        listOf("nope", "", "royal-gold", "الثيم").forEach { bad ->
            prefs().edit().putString("theme_skin", bad).commit()
            val s = AppState(demo = true, appContext = ctx())
            assertEquals("المعرّف «$bad» لازم يرجع للافتراضي", Skins.DEFAULT_ID, s.skinId)
            assertSame(DefaultSkin, s.skin)
        }
    }

    /** ونفس الحكاية لو المعرّف الغلط جه من الكود مش من القرص. */
    @Test
    fun `an unknown id written through the setter is stored as the default`() {
        freshInstall()
        val s = AppState(demo = true, appContext = ctx())
        s.skinId = "nope"

        assertEquals(Skins.DEFAULT_ID, s.skinId)
        assertEquals("القرص بيتكتب فيه الافتراضي، مش القيمة الغلط", Skins.DEFAULT_ID, prefs().getString("theme_skin", null))
    }

    /** الثيم والوضع الليلي حاجتين منفصلتين: مفتاحين، ومفيش واحد بيلمس التاني. */
    @Test
    fun `the theme and the night mode are saved separately`() {
        freshInstall()
        val other = Skins.ALL.first { it.id != Skins.DEFAULT_ID }
        val s = AppState(demo = true, appContext = ctx())

        s.themeMode = ThemeMode.DARK
        s.skinId = other.id

        assertEquals("الوضع الليلي اتحفظ", "dark", prefs().getString("theme_mode", null))
        assertEquals("الثيم اتحفظ", other.id, prefs().getString("theme_skin", null))

        s.themeMode = ThemeMode.SYSTEM
        assertEquals("تغيير الوضع مابيمسحش الثيم", other.id, prefs().getString("theme_skin", null))
        assertEquals("والحالة لسه على الثيم", other.id, s.skinId)

        s.skinId = Skins.DEFAULT_ID
        assertEquals("تغيير الثيم مابيمسحش الوضع", "system", prefs().getString("theme_mode", null))
        assertEquals("والحالة لسه على الوضع", ThemeMode.SYSTEM, s.themeMode)
    }

    /** بعد إعادة التشغيل الاتنين بيرجعوا مع بعض، كل واحد من مفتاحه. */
    @Test
    fun `both choices come back together after a restart`() {
        freshInstall()
        val other = Skins.ALL.last()
        val first = AppState(demo = true, appContext = ctx())
        first.themeMode = ThemeMode.LIGHT
        first.skinId = other.id

        val second = AppState(demo = true, appContext = ctx())
        assertEquals("الوضع رجع", ThemeMode.LIGHT, second.themeMode)
        assertEquals("والثيم رجع", other.id, second.skinId)
        assertTrue("الثيم اللي رجع هو نفسه اللي اتحفظ", second.skin === other)
    }

    /** من غير سياق تطبيق (معاينة أو هارنس) الاختيار بيعيش في الذاكرة ومابيكسرش. */
    @Test
    fun `without an app context the choice lives in memory and does not crash`() {
        freshInstall()
        val s = AppState(demo = true)
        assertEquals("البداية افتراضي", Skins.DEFAULT_ID, s.skinId)

        val other = Skins.ALL.first { it.id != Skins.DEFAULT_ID }
        s.skinId = other.id
        assertEquals("الاختيار في الذاكرة", other.id, s.skinId)
        assertSame(other, s.skin)
        assertNull("ومفيش حاجة اتكتبت على القرص", prefs().getString("theme_skin", null))
    }
}

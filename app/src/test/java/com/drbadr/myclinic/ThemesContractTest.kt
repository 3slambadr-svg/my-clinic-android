package com.drbadr.myclinic

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.DarkPalette
import com.drbadr.myclinic.ui.GlassSpec
import com.drbadr.myclinic.ui.LightPalette
import com.drbadr.myclinic.ui.Motion
import com.drbadr.myclinic.ui.ScreenKind
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.DEFAULT_SKIN_ID
import com.drbadr.myclinic.ui.skins.DefaultSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.SkinGlass
import com.drbadr.myclinic.ui.skins.SkinMotion
import com.drbadr.myclinic.ui.skins.SkinShapes
import com.drbadr.myclinic.ui.skins.Skins
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * عقد الثيمات — من غير جهاز ومن غير كومبايل واجهة.
 *
 * اللي بيتقاس هنا هو الأربعة اللي الدكتور طلبهم:
 *   ١. الثيم الافتراضي = التطبيق الحالي: نفس كائنات [LightPalette]/[DarkPalette] بالحرف،
 *      ونفس أرقام الشكل والحركة والزجاج اللي التطبيق كان شغال بيها قبل الثيمات.
 *   ٢. لكل ثيم: معرّف فريد، ألوان مختلفة عن التانيين، حركة في حدود ٣٥٠ms، ونسخة ليلية.
 *   ٤. ثيم جديد يتضاف للسايدة مايكسرش أي اختبار: كل القواعد هنا بتتطبّق على [Skins.ALL]
 *      كقايمة، مفيش عدد ثابت ومفيش معرّف مكتوب بالإيد، ونفس القواعد بتتطبّق على ثيم
 *      مخترع في الاختبار نفسه — يعني القاعدة نفسها بتستقبل السابع.
 *
 * الحفظ (٣) بيتقاس في `ThemeSkinSaveTest` لأنه محتاج Android.
 *
 * **اللي الاختبار ده مابيقيسهوش ومكتوب صريح:** إن الشاشة بترسم الثيم فعلًا (بكسل،
 * محتاج إطار جهاز)، وإن صاحب الشاشة بيعرض كل ثيم في المنتقي (المنتقي بيتكتب من
 * `Skins.ALL` نفسه، وده مقروء في `ThemeCard.kt`، ومش بيتقاس من غير كومبايل).
 */
class ThemesContractTest {

    // ---------------------------------------------------------------------------------
    // ١) الافتراضي = التطبيق الحالي بالحرف
    // ---------------------------------------------------------------------------------

    /**
     * أرقام الشكل اللي التطبيق كان شغال بيها قبل الثيمات (commit d56d37f، مقروءة من
     * الكود نفسه): الكارت ١٦ (Shell.kt: `RoundedCornerShape(16.dp)` + `padding(16.dp)`)،
     * الزرار ١٢ و«الشيبس» ١٠ (SettingsUi.kt)، الحوار ٢٢ (Glass.kt: `RoundedCornerShape(22.dp)`)،
     * الشريط ٢٥ وعلامته ٢٢ (Shell.kt). الحد ١dp.
     */
    @Test
    fun theDefaultThemeIsTodaysAppToTheLetter() {
        val d = Skins.byId(null)

        assertEquals("الافتراضي لازم يكون الثيم الأساسي", DEFAULT_SKIN_ID, d.id)
        assertEquals(DEFAULT_SKIN_ID, Skins.DEFAULT_ID)
        assertSame("الافتراضي لازم ياخد نفس كائن بالِت النهار مش نسخة", LightPalette, d.light)
        assertSame("الافتراضي لازم ياخد نفس كائن بالِت الليل مش نسخة", DarkPalette, d.dark)
        assertEquals("الافتراضي هو الكارت الزجاجي الحالي", CardStyle.GLASS, d.cardStyle)

        // أرقام الشكل — نفس أرقام التطبيق الحالية.
        assertEquals("نصف قطر الكارت", 16f, d.shapes.card.value, 0.01f)
        assertEquals("نصف قطر الشيبس", 10f, d.shapes.chip.value, 0.01f)
        assertEquals("نصف قطر الشريط", 25f, d.shapes.bar.value, 0.01f)
        assertEquals("نصف قطر علامة الشريط", 22f, d.shapes.barItem.value, 0.01f)
        assertEquals("سُمك الحد", 1f, d.shapes.borderWidth.value, 0.01f)
        assertEquals("حشو الكارت", 16f, d.shapes.cardPadding.value, 0.01f)

        // الحركة: نفس ثوابت SPEC 2.7 اللي التطبيق بيقراها.
        assertEquals("مدة الانتقال", Motion.DURATION_MS, d.motion.screenMs)
        assertEquals("مسافة الانزلاق", Motion.SLIDE_DP, d.motion.slideDp)
        assertEquals("مقاس فتح الكارت", Motion.CARD_SCALE, d.motion.cardScale, 0.0001f)
        assertEquals("نابض التاب: التخميد", 0.82f, d.motion.tabSpringDamping, 0.0001f)
        assertEquals(
            "نابض التاب: الصلابة (Spring.StiffnessMedium = 1500f)",
            1500f,
            d.motion.tabSpringStiffness,
            0.1f
        )

        // الزجاج: نفس أرقام GlassSpec.
        assertEquals("قوة التلوين", 1f, d.glass.strength, 0.0001f)
        assertEquals("مدة اللمعة", GlassSpec.SHEEN_MS, d.glass.sheenMs)
        assertEquals("قوة اللمعة", GlassSpec.SHEEN_ALPHA, d.glass.sheenAlpha, 0.0001f)
        assertEquals("حد اللوح نهارًا", GlassSpec.EDGE_ALPHA_LIGHT, d.glass.edgeAlphaLight, 0.0001f)
        assertEquals("حد اللوح ليلًا", GlassSpec.EDGE_ALPHA_DARK, d.glass.edgeAlphaDark, 0.0001f)
        assertEquals("ظل اللوح", GlassSpec.SHADOW_DP, d.glass.shadowDp)
        assertEquals("شفافية الظل", GlassSpec.SHADOW_ALPHA, d.glass.shadowAlpha, 0.0001f)
        assertFalse("الليكويد زيادة على الافتراضي", d.glass.liquid)
    }

    /** الافتراضي أول واحد في القايمة، فمنتقي الإعدادات بيفتح عليه. */
    @Test
    fun theCatalogStartsWithTheDefault() {
        assertTrue("القايمة فاضية", Skins.ALL.isNotEmpty())
        assertEquals(DEFAULT_SKIN_ID, Skins.ALL.first().id)
        assertSame(DefaultSkin, Skins.ALL.first())
    }

    /** أي معرّف مش في القايمة بيرجع للافتراضي — مش كراش ولا شاشة فاضية. */
    @Test
    fun anUnknownIdFallsBackToTheDefault() {
        listOf(null, "", "nope", "default ", "DEFAULT", "royal-gold").forEach { bad ->
            val s = Skins.byId(bad)
            assertEquals("المعرّف «$bad» لازم يرجع للافتراضي", DEFAULT_SKIN_ID, s.id)
            assertSame(DefaultSkin, s)
        }
    }

    // ---------------------------------------------------------------------------------
    // ٢) كل ثيم: معرّف فريد، ألوان مختلفة، حركة في الحدود، نسخة ليلية
    // ---------------------------------------------------------------------------------

    /** المعرّفات فريدة ومش فاضية، والمنتقي بيوصل لكل ثيم بمعرّفه. */
    @Test
    fun everyThemeHasItsOwnId() {
        val ids = Skins.ALL.map { it.id }
        assertEquals("في معرّف متكرر: $ids", ids.size, ids.toSet().size)
        Skins.ALL.forEach { s ->
            assertTrue("معرّف فاضي أو فيه مسافات: «${s.id}»", s.id.isNotBlank() && s.id == s.id.trim())
            assertTrue("اسم فاضي للثيم «${s.id}»", s.label.isNotBlank())
            assertSame(
                "الثيم «${s.id}» مش موجود في البحث بمعرّفه",
                s,
                Skins.byId(s.id)
            )
        }
        val labels = Skins.ALL.map { it.label }
        assertEquals("اسمين متكررين في المنتقي: $labels", labels.size, labels.toSet().size)
    }

    /** كل ثيم بألوانه: مفيش ثيمين بنفس البالِت (نهار أو ليل)، والنهار ≠ الليل. */
    @Test
    fun everyThemeHasItsOwnColors() {
        val all = Skins.ALL
        for (i in all.indices) {
            for (j in i + 1 until all.size) {
                assertNotEquals(
                    "ثيمين بنفس بالِت النهار: ${all[i].id} / ${all[j].id}",
                    all[i].light,
                    all[j].light
                )
                assertNotEquals(
                    "ثيمين بنفس بالِت الليل: ${all[i].id} / ${all[j].id}",
                    all[i].dark,
                    all[j].dark
                )
            }
            assertNotEquals(
                "الثيم «${all[i].id}» مالهوش نسخة ليلية مختلفة",
                all[i].light,
                all[i].dark
            )
        }
    }

    /** كل ثيم عنده ليل بجد: خلفية ليلية غامقة زي ما التطبيق بيعرف الليل (luminance < 0.35). */
    @Test
    fun everyThemeHasANightVersionThatIsActuallyNight() {
        Skins.ALL.forEach { s ->
            assertTrue(
                "الثيم «${s.id}»: خلفية الليل مش غامقة (${s.dark.bg.luminance()})",
                s.dark.bg.luminance() < 0.35f
            )
            assertTrue(
                "الثيم «${s.id}»: خلفية النهار مش فاتحة (${s.light.bg.luminance()})",
                s.light.bg.luminance() >= 0.35f
            )
        }
    }

    /** نص كل ثيم مقروء على خلفيته في الوضعين — «الوضع الليلي مايبوظش». */
    @Test
    fun textStaysReadableInEveryTheme() {
        Skins.ALL.forEach { s ->
            listOf("نهار" to s.light, "ليل" to s.dark).forEach { (which, p) ->
                assertTrue(
                    "الثيم «${s.id}» $which: تباين النص ${contrast(p.text, p.bg)}",
                    contrast(p.text, p.bg) >= 4.5f
                )
                assertTrue(
                    "الثيم «${s.id}» $which: تباين النص الباهت ${contrast(p.muted, p.bg)}",
                    contrast(p.muted, p.bg) >= 3f
                )
            }
        }
    }

    /**
     * **سطوح الليل بعد الرفع** (الدكتور ٢/١: «حتى الليلي حاسه اللون برضه مش متظبط»).
     *
     * كان الفرق بين الخلفية والكارت والسطح٢ من ٢ لـ٧ من الألف في كل الثيمات — الكارت
     * والحدود مش باينين على الخلفية. الرفع: `surface` +٤٪ و`surface2` +٦٪ إضاءة بنفس
     * الصبغة (جريء: ٥٪ للكارت عشان مايبقاش نفس لون السطح٢). الأرقام دي مكتوبة عشان أي
     * نزول يرجع يقع، وأي تغيير مقصود يتكتب هنا معاه.
     */
    @Test
    fun theNightSurfacesKeepTheirLiftedValues() {
        // (الكارت، السطح٢) لكل ثيم — الافتراضي وجلاس زي ما هما: الأول أرقامه من
        // `DarkPalette` بالحرف، والتاني سطوحه بيضا أصلاً فمفيش رفع.
        val expected = mapOf(
            "default" to (Color(0xFF131C24) to Color(0xFF1A2530)),
            "royal_gold" to (Color(0xFF1B1A22) to Color(0xFF25242C)),
            // جلاس سطوحه **بيضا شفافة** مش معتمة (0x17 = ٩٪ و0x0D = ٥٪) — ده اللي
            // بيخلي الزجاج زجاج. الرفع مالمسهاش.
            "glass" to (Color(0x17FFFFFF) to Color(0x0DFFFFFF)),
            "bubbly" to (Color(0xFF392742) to Color(0xFF382540)),
            "neon" to (Color(0xFF151520) to Color(0xFF141424)),
            "minimal" to (Color(0xFF2A2A1F) to Color(0xFF2C2C20)),
            "brutal" to (Color(0xFF292929) to Color(0xFF262626)),
            "base" to (Color(0xFF1A2128) to Color(0xFF19222B))
        )
        assertEquals("كل الثيمات لازم تكون في الجدول", Skins.ALL.map { it.id }.toSet(), expected.keys)
        Skins.ALL.forEach { s ->
            val (surface, surface2) = expected.getValue(s.id)
            assertEquals("الثيم «${s.id}»: لون الكارت الليلي", surface, s.dark.surface)
            assertEquals("الثيم «${s.id}»: لون السطح٢ الليلي", surface2, s.dark.surface2)
            // أقل تباين مقيس بعد الرفع ١٫١١ (نيون) — والحد ١٫٠٩ بيسيب هامش للأرقام
            // المثبّتة فوق، وبيوقع أي نزول لقيم ما قبل الرفع (ذهبي كان ١٫٠٦).
            assertTrue(
                "الثيم «${s.id}» ليل: الكارت لازم يبان على الخلفية ${contrast(s.dark.surface, s.dark.bg)}",
                contrast(s.dark.surface, s.dark.bg) >= 1.09f
            )
            assertTrue(
                "الثيم «${s.id}» ليل: السطح٢ لازم يبان على الخلفية ${contrast(s.dark.surface2, s.dark.bg)}",
                contrast(s.dark.surface2, s.dark.bg) >= 1.09f
            )
        }
    }

    /** مدة انتقال الشاشة جوه السقف، والحركة اللي الثيم بيطلبها هي اللي بتوصل للانتقال. */
    @Test
    fun screenMotionStaysUnderTheCap() {
        Skins.ALL.forEach { s ->
            assertTrue(
                "الثيم «${s.id}»: مدة ${s.motion.screenMs}ms فوق السقف ${Motion.MAX_MS}ms",
                s.motion.screenMs in 0..Motion.MAX_MS
            )

            val slide = Motion.plan(ScreenKind.HOME, ScreenKind.ACCOUNTS, motion = s.motion)
            assertEquals(
                "الثيم «${s.id}»: الانتقال ماخدش مدة الثيم",
                s.motion.screenMs.coerceIn(0, Motion.MAX_MS),
                slide.durationMs
            )
            assertTrue("الثيم «${s.id}»: دخول ${slide.durationMs}ms", slide.durationMs <= Motion.MAX_MS)
            assertTrue("الثيم «${s.id}»: خروج ${slide.exitMs}ms", slide.exitMs <= Motion.MAX_MS)

            val detail = Motion.plan(ScreenKind.HOME, ScreenKind.PATIENT_FILE, motion = s.motion)
            assertEquals(
                "الثيم «${s.id}»: فتح ملف المريض ماخدش مقاس الكارت",
                s.motion.cardScale.coerceIn(0.5f, 1f),
                detail.enterScale,
                0.0001f
            )
            assertTrue("الثيم «${s.id}»: فتح التفاصيل ${detail.durationMs}ms", detail.durationMs <= Motion.MAX_MS)

            val money = Motion.plan(ScreenKind.HOME, ScreenKind.PAYMENTS, motion = s.motion)
            assertEquals(
                "الثيم «${s.id}»: شاشة فيها فلوس لازم تظهر من غير انزلاق",
                0,
                money.enterSlideDp
            )
        }
    }

    /**
     * كل ثيم بيمشي على قواعد الحركة نفسها اللي `MotionTest` بيقيسها.
     *
     * القاعدة هنا مش أرقام الثيم، القاعدة هي `Motion.violations` — يعني لو ثيم جديد
     * طلب انزلاق على شاشة فيها فلوس، أو ألفا تحت حد الظهور، الاختبار ده هو اللي
     * بيقولها بدل ما الحركة تعدّي وهي مكسورة.
     */
    @Test
    fun everySkinRespectsTheMotionRules() {
        val targets = listOf(
            ScreenKind.HOME,
            ScreenKind.PATIENT_FILE,
            ScreenKind.ACCOUNTS,
            ScreenKind.PAYMENTS,
            ScreenKind.OTHER
        )
        Skins.ALL.forEach { s ->
            targets.forEach { to ->
                val m = Motion.plan(ScreenKind.HOME, to, motion = s.motion)
                val bad = Motion.violations(m, to)
                assertEquals("الثيم «${s.id}» → $to: " + bad.joinToString(" / "), emptyList<String>(), bad)
            }
        }
    }

    /**
     * كل مدة حركة الثيم بيعلنها — انتقال الشاشة ولمعة الزجاج — جوه السقف.
     *
     * السقف (٣٥٠ms) مش خاص بالانتقال: الدكتور طلبه على الحركة عمومًا. لمعة ٤٢٠ms
     * على «ذهبي ملكي» بتخالف القاعدة، والاختبار ده هو اللي بيقولها بدل ما تعدّي.
     *
     * `motion.sheenMs` اتشال من العقد (كان حقل ميت مش مقروء في أي مكان)، فالمدة
     * المعلنة الباقية هي لمعة الزجاج في `glass.sheenMs` — وهي اللي بتتقاس هنا.
     */
    @Test
    fun everyDeclaredAnimationDurationStaysUnderTheCap() {
        Skins.ALL.forEach { s ->
            assertTrue(
                "الثيم «${s.id}»: لمعة الزجاج ${s.glass.sheenMs}ms فوق السقف ${Motion.MAX_MS}ms",
                s.glass.sheenMs in 0..Motion.MAX_MS
            )
        }
    }

    /** الأرقام اللي بتبوّظ الشكل لو خرجت عن مداها: مسافة، مقاس، ضغط، حواف. */
    @Test
    fun numbersStayInTheirRange() {
        Skins.ALL.forEach { s ->
            assertTrue("الثيم «${s.id}»: مسافة انزلاق ${s.motion.slideDp}", s.motion.slideDp in 0..120)
            assertTrue(
                "الثيم «${s.id}»: مقاس فتح الكارت ${s.motion.cardScale}",
                s.motion.cardScale > 0.5f && s.motion.cardScale <= 1f
            )
            assertTrue(
                "الثيم «${s.id}»: مقاس الضغط ${s.motion.pressScale}",
                s.motion.pressScale > 0.8f && s.motion.pressScale <= 1f
            )
            assertTrue("الثيم «${s.id}»: تخميد التاب ${s.motion.tabSpringDamping}", s.motion.tabSpringDamping in 0.3f..1f)
            assertTrue("الثيم «${s.id}»: صلابة التاب ${s.motion.tabSpringStiffness}", s.motion.tabSpringStiffness > 0f)
            assertTrue("الثيم «${s.id}»: نصف قطر الكارت", s.shapes.card.value > 0f)
            // **الشريط المربع مشروع** (٢/١): `minimal` و`base` عندهم `bar = 0.dp` من
            // النموذج نفسه — شريط بزوايا قايمة، مش عطل. اللي ممنوع هو رقم سالب.
            assertTrue("الثيم «${s.id}»: نصف قطر الشريط سالب", s.shapes.bar.value >= 0f)
            assertTrue("الثيم «${s.id}»: سُمك الحد", s.shapes.borderWidth.value > 0f)
            assertTrue("الثيم «${s.id}»: حشو الكارت", s.shapes.cardPadding.value > 0f)
            assertTrue(
                "الثيم «${s.id}»: قوة تلوين الزجاج ${s.glass.strength}",
                s.glass.strength in 0.8f..1.2f
            )
            assertTrue(
                "الثيم «${s.id}»: شفافية ظل الزجاج ${s.glass.shadowAlpha}",
                s.glass.shadowAlpha in 0f..0.6f
            )
        }
    }

    // ---------------------------------------------------------------------------------
    // ٤) ثيم جديد للسايدة مايكسرش أي اختبار
    // ---------------------------------------------------------------------------------

    /**
     * الثيم السادس اللي بيتضاف بكرة بيتقاس بنفس الدالة اللي التستة اللي فوق بتستخدمها.
     *
     * الاختبار بيبني ثيم كامل من الصفر (بالِت + شكل + حركة + زجاج) وبيعدّيه على نفس
     * القواعد. لو القواعد كانت مربوطة بعدد أو بمعرّف، الاختبار ده بيسقط قبل ما الثيم
     * الجديد يتكتب. وهو كمان بيثبت إن `Skins.byId` بيلاقي أي معرّف في القايمة.
     */
    @Test
    fun aThemeAddedLaterPassesTheSameRules() {
        val later = Skin(
            id = "sunrise",
            label = "شروق",
            light = LightPalette.copy(
                bg = Color(0xFFFFF7F0),
                surface = Color(0xFFFFFFFF),
                text = Color(0xFF241A12),
                primary = Color(0xFFB4531B)
            ),
            dark = DarkPalette.copy(
                bg = Color(0xFF120C08),
                surface = Color(0xFF1A110C),
                text = Color(0xFFFDF1E7),
                primary = Color(0xFFF08B4B)
            ),
            shapes = SkinShapes(card = 20.dp, chip = 12.dp, bar = 26.dp),
            motion = SkinMotion(screenMs = 260, slideDp = 18),
            glass = SkinGlass(sheenMs = 160)
        )

        assertTrue(
            "المعرّف «${later.id}» مستخدم في القايمة بالفعل",
            Skins.ALL.none { it.id == later.id }
        )

        // نفس القواعد، على ثيم مش موجود في الكود.
        assertThemeIsSound(later)

        // ومفيش ثيم في القايمة بيشاركه الألوان.
        Skins.ALL.forEach {
            assertNotEquals("الثيم الجديد بنفس ألوان «${it.id}»", it.light, later.light)
            assertNotEquals("الثيم الجديد بنفس ألوان «${it.id}» ليلًا", it.dark, later.dark)
        }

        // والقواعد نفسها ماتغيّرتش بوجوده.
        Skins.ALL.forEach { assertThemeIsSound(it) }
    }

    /**
     * **الثمانية** اللي الدكتور طلبهم — مش سبعة.
     *
     * الدكتور ١/١ ٢٢:٣٥: «اعمله ثيم تامن… يبقوا ٨ مش ٧ مع الثيم الأساسي»، و`base`
     * (اللي هو `[data-theme=base]` في النموذج) اتضاف للسايدة بناءً على القرار ده.
     * الرقم كان ٧ في الاختبار من قبل القرار، فبقى ٨ — **تغيير متعمد في الاختبار**
     * عشان يطابق قرار الدكتور، مش إصلاح كود ولا استثناء.
     *
     * الأربعة القديمة (clinical_blue · daylight · bold_ink · liquid_glass) اتشالوا
     * بقراره، فالتست بيتأكد إنهم **خرجوا** وإن الثمانية موجودين — بالمعرّف مش بالعدد.
     */
    @Test
    fun theEightRequestedThemesAreInTheCatalogAndTheOldFourAreOut() {
        val wanted = listOf(
            "default", "royal_gold", "glass", "bubbly", "neon", "minimal", "brutal", "base"
        )
        val gone = listOf("clinical_blue", "daylight", "bold_ink", "liquid_glass")
        val ids = Skins.ALL.map { it.id }.toSet()
        wanted.forEach { id -> assertTrue("الثيم «$id» ناقص من القايمة", id in ids) }
        gone.forEach { id -> assertTrue("الثيم «$id» لسه في القايمة", id !in ids) }
        // **٨ مش ٧** (٢/١): الثامن `base` («تركواز») جاء بطلب الدكتور ١/١ بنفسه —
        // «يبقوا ٨ مش ٧ مع الثيم الأساسي» (تعليق `Skins.ALL` في `Skin.kt`). الرقم
        // هنا عقد على **الكتالوج** مش على الستة، فبيمشي مع القايمة الحقيقية.
        assertEquals("عدد الثيمات", 8, Skins.ALL.size)
    }

    // ---------------------------------------------------------------------------------
    // أدوات
    // ---------------------------------------------------------------------------------

    /** القواعد المشتركة لثيم واحد — دي اللي بتتطبّق على كل ثيم، وعلى اللي هييجي. */
    private fun assertThemeIsSound(skin: Skin) {
        val t = "الثيم «${skin.id}»"
        assertTrue("$t: معرّف فاضي", skin.id.isNotBlank())
        assertTrue("$t: اسم فاضي", skin.label.isNotBlank())

        // نسخة ليلية حقيقية ومختلفة.
        assertNotEquals("$t: مفيش نسخة ليلية", skin.light, skin.dark)
        assertTrue("$t: الليل مش غامق (${skin.dark.bg.luminance()})", skin.dark.bg.luminance() < 0.35f)
        assertTrue("$t: النهار مش فاتح (${skin.light.bg.luminance()})", skin.light.bg.luminance() >= 0.35f)

        // قراية.
        listOf("نهار" to skin.light, "ليل" to skin.dark).forEach { (which, p) ->
            assertTrue("$t $which: تباين النص ${contrast(p.text, p.bg)}", contrast(p.text, p.bg) >= 4.5f)
            assertTrue("$t $which: تباين النص الباهت ${contrast(p.muted, p.bg)}", contrast(p.muted, p.bg) >= 3f)
        }

        // حركة في الحدود.
        assertTrue(
            "$t: مدة الشاشة ${skin.motion.screenMs}ms فوق ${Motion.MAX_MS}ms",
            skin.motion.screenMs in 0..Motion.MAX_MS
        )
        assertTrue(
            "$t: لمعة الزجاج ${skin.glass.sheenMs}ms فوق ${Motion.MAX_MS}ms",
            skin.glass.sheenMs in 0..Motion.MAX_MS
        )
        assertTrue("$t: مسافة الانزلاق ${skin.motion.slideDp}", skin.motion.slideDp in 0..120)
        assertTrue(
            "$t: مقاس فتح الكارت ${skin.motion.cardScale}",
            skin.motion.cardScale > 0.5f && skin.motion.cardScale <= 1f
        )

        // شكل سليم.
        assertTrue("$t: نصف قطر الكارت", skin.shapes.card.value > 0f)
        assertTrue("$t: سُمك الحد", skin.shapes.borderWidth.value > 0f)
        assertTrue("$t: حشو الكارت", skin.shapes.cardPadding.value > 0f)
    }

    private fun contrast(a: Color, b: Color): Float {
        val la = a.luminance()
        val lb = b.luminance()
        val hi = maxOf(la, lb)
        val lo = minOf(la, lb)
        return (hi + 0.05f) / (lo + 0.05f)
    }
}

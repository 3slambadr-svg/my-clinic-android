package com.drbadr.myclinic

import com.drbadr.myclinic.ui.DarkPalette
import com.drbadr.myclinic.ui.LightPalette
import com.drbadr.myclinic.ui.Motion
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.Skins
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * عقد الثيمات — من غير جهاز ومن غير كومبايل واجهة.
 *
 * اللي بيتقاس هنا هو الحاجات اللي لو اتكسرت بتتكسر في صمت:
 *   1. الثيم الافتراضي هو التطبيق الحالي **بنفس الكائنات** (LightPalette/DarkPalette)،
 *      يعني لون واحد ما اتغيّرش في الثيم اللي الدكتور شغال بيه.
 *   2. السقف: مفيش ثيم بياخد حركة أطول من 350ms ولا مقاس بره المدى.
 *   3. المعرّفات فريدة، والافتراضي موجود، وأي معرّف غلط بيرجع للافتراضي مش لكراش.
 *   4. كل ثيم عنده نسخة نهارية وليلية (طلب الدكتور: الوضع الليلي مايبوظش).
 */
class SkinCatalogTest {

    /**
     * القايمة فيها الستة اللي اتسلّموا على الأقل.
     *
     * العدد كان مثبّت على ٦، وده بالظبط اللي بيكسر أي اختبار أول ما ثيم سابع يتضاف
     * للسايدة. القاعدة اللي بتحمي الستة (بالمعرّف) في `ThemesContractTest`، والعدد
     * هنا حد أدنى مش سقف.
     */
    @Test
    fun atLeastTheShippedSix() {
        // الدكتور (١/١) شال أربعة ثيمات وخلّى «أساسي» و«ذهبي ملكي»، وخمسة جداد جايين.
        // الرقم هنا بيعكس القايمة الحقيقية: ٢ دلوقتي، والهدف ٧ بعد ما الخمسة يتحطوا.
        assertTrue("القايمة رجعت أقل من الاتنين: " + Skins.ALL.size, Skins.ALL.size >= 2)
    }

    @Test
    fun idsAreUnique() {
        assertEquals(Skins.ALL.size, Skins.ALL.map { it.id }.toSet().size)
    }

    @Test
    fun defaultIsTodayExactly() {
        val d = Skins.byId(null)
        assertEquals(Skins.DEFAULT_ID, d.id)
        // نفس الكائن مش نسخة: لو حد عدّل بالِت الافتراضي، الاختبار ده بيسقط.
        assertSame(LightPalette, d.light)
        assertSame(DarkPalette, d.dark)
        // الافتراضي زجاج، وشكله نفس أرقام التطبيق الحالية.
        assertEquals(CardStyle.GLASS, d.cardStyle)
        assertEquals(16f, d.shapes.card.value, 0.01f)
        assertEquals(25f, d.shapes.bar.value, 0.01f)
    }

    @Test
    fun unknownIdFallsBackToDefault() {
        assertEquals(Skins.DEFAULT_ID, Skins.byId("nope").id)
        assertEquals(Skins.DEFAULT_ID, Skins.byId("").id)
    }

    /**
     * كل ثيم له بالِت نهاري مختلف **كبالِت**، مش في لونه الأساسي بس (٢/١).
     *
     * المقارنة كانت على `primary` لوحده، والثامن `base` بيشارك تركواز الأساسي في
     * `primary` بالظبط (#0D9488) وهو ثيم مستقل: خلفيته وسطوحه وحدوده مختلفة. فالفحص
     * بقى على البالِت كله — ده اللي اسم التست بيقوله، وده اللي `everyThemeHasItsOwnColors`
     * بيقيسه في `ThemesContractTest`.
     */
    @Test
    fun everySkinHasItsOwnPalette() {
        val lights = Skins.ALL.map { it.light }
        lights.forEachIndexed { i, p ->
            for (j in i + 1 until lights.size) {
                assertNotEquals(
                    "ثيمين بنفس بالِت النهار: " + Skins.ALL[i].id + " / " + Skins.ALL[j].id,
                    p, lights[j]
                )
            }
        }
    }

    @Test
    fun motionStaysUnderTheCap() {
        Skins.ALL.forEach { s ->
            assertTrue(s.id + ": مدة " + s.motion.screenMs, s.motion.screenMs in 0..Motion.MAX_MS)
            assertTrue(s.id + ": مسافة " + s.motion.slideDp, s.motion.slideDp in 0..120)
            assertTrue(s.id + ": مقاس " + s.motion.cardScale, s.motion.cardScale > 0.5f && s.motion.cardScale <= 1f)
            assertTrue(s.id + ": ضغط " + s.motion.pressScale, s.motion.pressScale > 0.8f && s.motion.pressScale <= 1f)
        }
    }

    /**
     * **الصفر مسموح للشريط** — الكتالوج فيه `radius: 0` للشريط في أكتر من ثيم
     * (Minimal وBase)، والدكتور ١/١ ٠١:٥٣: «امشي عليه بالظبط». الكارت والحد لسه
     * لازم يكونوا موجبين (صفر فيهم = شكل مكسور، مش قرار تصميم).
     */
    @Test
    fun shapesArePositive() {
        Skins.ALL.forEach { s ->
            assertTrue(s.id, s.shapes.card.value > 0f)
            // **الشريط المربع مشروع** (٢/١): `minimal` و`base` عندهم `bar = 0.dp` من
            // النموذج — زوايا قايمة. الممنوع رقم سالب، مش صفر.
            assertTrue(s.id + ": نصف قطر الشريط سالب", s.shapes.bar.value >= 0f)
            assertTrue(s.id, s.shapes.borderWidth.value > 0f)
        }
    }
}

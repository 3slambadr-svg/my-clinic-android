package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.ui.ScrollMemory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * مكان التمرير على الجهاز: الفجوة اللي كانت — التطبيق يتقفل خالص من الـrecents
 * ويتفتح من اللانشر، فالشاشة بترجع من الـprefs والإزاحة تبدأ من الأول.
 *
 * اللي هنا: الطبقة اللي على الجهاز لوحدها (`ScrollMemory`). اللي مش هنا: إن الإزاحة
 * بتترجع **بعد** ما المحتوى يتحمّل — ده في `ScrollMemoryTest` على الجهاز، لأن
 * الانتظار ده في `ScrollState` نفسه.
 *
 * «العملية اتقتلت» هنا = [ScrollMemory.forgetInProcessState]، وهو بالظبط اللي بيحصل:
 * الخريطة اللي في الذاكرة بتضيع، والملف بيفضل.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ScrollMemoryDiskTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    private fun prefs() = ctx().getSharedPreferences("clinic", Context.MODE_PRIVATE)

    /** الذاكرة object عايش مع الـJVM كله: بنبدأ كل اختبار من غير حساب ولا إزاحة. */
    @Before
    fun reset() {
        ScrollMemory.bind(ctx(), null)
        ScrollMemory.forgetInProcessState()
    }

    /** فتحة جديدة بعد قفل كامل: الإزاحة بترجع من الملف، مش من الذاكرة. */
    @Test
    fun theOffsetComesBackInANewProcess() {
        ScrollMemory.bind(ctx(), "uid-doctor")
        ScrollMemory.put("screens:1", 540)

        // العملية اتقتلت: مفيش ذاكرة، والملف زي ما هو.
        ScrollMemory.forgetInProcessState()
        assertEquals(0, ScrollMemory.of("screens:1"))

        ScrollMemory.bind(ctx(), "uid-doctor")
        assertEquals(540, ScrollMemory.recall("screens:1"))
    }

    /** حساب تاني على نفس الجهاز مايورثش مكان تمرير حساب قبله. */
    @Test
    fun anotherAccountDoesNotInheritTheOffset() {
        ScrollMemory.bind(ctx(), "uid-doctor")
        ScrollMemory.put("screens:1", 540)

        ScrollMemory.forgetInProcessState()
        ScrollMemory.bind(ctx(), "uid-assistant")

        assertEquals(0, ScrollMemory.recall("screens:1"))
    }

    /** الخروج: إزاحات الحساب ده بتتشال من الملف، وحساب تاني بيسيب اللي بتاعه. */
    @Test
    fun signingOutClearsThisAccountsOffsetsOnly() {
        ScrollMemory.bind(ctx(), "uid-doctor")
        ScrollMemory.put("screens:1", 540)
        ScrollMemory.put("bookingsscreen:1", 220)

        ScrollMemory.bind(ctx(), "uid-assistant")
        ScrollMemory.put("paymentsscreen:1", 100)

        ScrollMemory.bind(ctx(), "uid-doctor")
        ScrollMemory.clear()

        assertNull("إزاحة الدكتور اتشالت", prefs().getString("scroll:screens:1", null))
        assertNull("والتانية كمان", prefs().getString("scroll:bookingsscreen:1", null))
        // حساب المساعد لسه على حاله.
        assertEquals("uid-assistant|100", prefs().getString("scroll:paymentsscreen:1", null))
        assertEquals(0, ScrollMemory.recall("screens:1"))
    }

    /** صفر = مفيش حاجة تستاهل تتحفظ: المفتاح بيتشال بدل ما يفضل رقم قديم. */
    @Test
    fun aZeroOffsetLeavesNothingBehind() {
        ScrollMemory.bind(ctx(), "uid-doctor")
        ScrollMemory.put("screens:1", 540)
        ScrollMemory.put("screens:1", 0)

        assertNull(prefs().getString("scroll:screens:1", null))
        assertEquals(0, ScrollMemory.recall("screens:1"))
    }

    /** قيمة خربانة على الجهاز (نسخة أقدم/كتابة ناقصة): صفر، مش كراش. */
    @Test
    fun garbageOnDiskIsZeroNotACrash() {
        ScrollMemory.bind(ctx(), "uid-doctor")
        prefs().edit().putString("scroll:screens:1", "uid-doctor|abc").commit()
        assertEquals(0, ScrollMemory.recall("screens:1"))

        prefs().edit().putString("scroll:screens:1", "بلا مفتاح").commit()
        assertEquals(0, ScrollMemory.recall("screens:1"))
    }

    /** مفيش حساب مربوط: الحفظ في الذاكرة بس، ومفيش كتابة على ملف حد تاني. */
    @Test
    fun withNoAccountNothingIsWrittenToDisk() {
        ScrollMemory.bind(ctx(), null)
        ScrollMemory.put("screens:1", 540)

        assertEquals(540, ScrollMemory.of("screens:1"))
        assertNull(prefs().getString("scroll:screens:1", null))
    }
}

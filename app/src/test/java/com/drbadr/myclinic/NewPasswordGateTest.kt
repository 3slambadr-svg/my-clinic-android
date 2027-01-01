package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.NewPasswordGate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * علامة «عمل باسورد جديد» — الجهاز هو اللي بيفتكرها، واللي بيتقاس هنا هو
 * إن الشاشة **بتفضل تطلع** لحد ما الباسورد يتغيّر فعلًا، وإن حساب مش بيفتح حساب.
 *
 * الشاشة بتتقفل بـ`NewPasswordGate.done(ctx, uid)`، والقرار ده على الجهاز (مش في
 * فايرستور) عشان مفيش لمس لقواعد Firestore. النتيجة: إعادة تشغيل التطبيق أو رجوع
 * من الشاشة مش بيعملوا علامة — العلامة بتتكتب من نجاح تغيير الباسورد بس.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class NewPasswordGateTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    @Test
    fun a_fresh_device_asks_for_a_new_password() {
        assertFalse("جهاز لسه ما عملش باسورد جديد لازم يشوف الشاشة",
            NewPasswordGate.done(ctx(), "u-doctor"))
    }

    @Test
    fun finishing_the_screen_marks_this_account_only() {
        val c = ctx()
        NewPasswordGate.markDone(c, "u-doctor")
        assertTrue(NewPasswordGate.done(c, "u-doctor"))
        assertFalse("حساب تاني على نفس الجهاز (مساعد) لازم يشوف الشاشة",
            NewPasswordGate.done(c, "u-assistant"))
    }

    @Test
    fun reopening_the_app_before_finishing_asks_again() {
        val c = ctx()
        // «إعادة تشغيل» = قراءة جديدة من نفس التفضيلات المحفوظة على الجهاز.
        val afterRestart = c.getSharedPreferences("clinic_pwd_v2", Context.MODE_PRIVATE)
        assertFalse("مفيش علامة = الشاشة تطلع تاني بعد أي فتح",
            afterRestart.getBoolean("done_u-doctor", false))
        assertFalse(NewPasswordGate.done(c, "u-doctor"))
    }

    @Test
    fun finishing_survives_a_restart() {
        val c = ctx()
        NewPasswordGate.markDone(c, "u-doctor")
        val afterRestart = c.getSharedPreferences("clinic_pwd_v2", Context.MODE_PRIVATE)
        assertTrue("العلامة على الجهاز، فبتفضل بعد إعادة التشغيل",
            afterRestart.getBoolean("done_u-doctor", false))
    }

    @Test
    fun clearing_the_app_data_asks_again() {
        val c = ctx()
        NewPasswordGate.markDone(c, "u-doctor")
        c.getSharedPreferences("clinic_pwd_v2", Context.MODE_PRIVATE).edit().clear().commit()
        assertFalse("مسح بيانات التطبيق بيرجّع الشاشة — وده مقبول: مش بيدخل العيادة",
            NewPasswordGate.done(c, "u-doctor"))
    }

    @Test
    fun the_only_way_to_mark_it_is_finishing_the_screen() {
        // الحاجز مالوش دالة تفتحه من غير تغيير الباسورد (زي unlock/skip/reset).
        val names = NewPasswordGate::class.java.declaredMethods
            .filter { !it.isSynthetic }
            .map { it.name }
            .toSet()
        assertEquals("دوال الحاجز: done و markDone وبس", setOf("done", "markDone"), names)
    }
}

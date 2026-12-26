package com.drbadr.myclinic.lock

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.BioArm
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.BioMode
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * المفتاحين اللي في الإعدادات ← «الأمان»: كل واحد بيغيّر اللي بنطلبه من النظام فعلاً.
 *
 * `BiometricStateTest` بيقيس مين مسموح له (التسليح). ده بيقيس حاجة تانية: إن
 * «بصمة الصباع» و«بصمة الوش» مش زينة — كل واحد فيهم بيغيّر `bioMode`، و`bioMode`
 * هو اللي بيروح لـ`setAllowedAuthenticators` في `promptBiometric`.
 *
 * بيقيس الـgetter الحقيقي على AppState، مش نسخة من المنطق.
 */
@RunWith(AndroidJUnit4::class)
class BioSwitchTest {

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext
    private val uid = "uid-switch-test"
    private lateinit var state: AppState

    @Before
    fun setUp() {
        BioArm.disarm(ctx)
        state = AppState(demo = true, appContext = ctx)
        state.session.signIn(uid)
    }

    @After
    fun tearDown() {
        BioArm.disarm(ctx)
    }

    @Test
    fun bothOnAsksForBoth() {
        BioArm.arm(ctx, uid)
        state.bioFinger = true
        state.bioFace = true
        assertEquals("المفتاحين مفتوحين لازم BOTH", BioMode.BOTH, state.bioMode)
    }

    @Test
    fun fingerOnlyAsksForAStrongFingerCheck() {
        BioArm.arm(ctx, uid)
        state.bioFinger = true
        state.bioFace = false
        assertEquals(
            "الصباع لوحده لازم FINGER_ONLY — وده اللي بيطلب strong فبيستبعد الوش",
            BioMode.FINGER_ONLY, state.bioMode
        )
    }

    @Test
    fun faceOnlyAsksForAFaceCheck() {
        BioArm.arm(ctx, uid)
        state.bioFinger = false
        state.bioFace = true
        assertEquals("الوش لوحده لازم FACE_ONLY", BioMode.FACE_ONLY, state.bioMode)
    }

    @Test
    fun bothOffLeavesThePasswordAsTheOnlyWayIn() {
        BioArm.arm(ctx, uid)
        state.bioFinger = false
        state.bioFace = false
        assertNull(
            "المفتاحين مقفولين لازم null — يعني مفيش بصمة خالص، والباسورد بس. " +
                "ده الطريق الوحيد اللي بيضمن إن الشاشة مش بتتقفل على صاحبها.",
            state.bioMode
        )
    }

    @Test
    fun anUnarmedAccountGetsNoBiometricsWhateverTheSwitchesSay() {
        // الحساب ده مادخلش باسوره على الجهاز، فحتى لو المفتاحين مفتوحين مفيش بصمة.
        BioArm.disarm(ctx)
        state.bioFinger = true
        state.bioFace = true
        assertNull(
            "حساب مش مسلّح ماينفعش يورث بصمة الحساب اللي قبله، حتى والمفتاحين مفتوحين",
            state.bioMode
        )
    }
}

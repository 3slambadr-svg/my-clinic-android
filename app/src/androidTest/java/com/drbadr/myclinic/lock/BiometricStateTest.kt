package com.drbadr.myclinic.lock

import androidx.biometric.BiometricManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.BioArm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * حالة فتح البصمة على الجهاز اللي بنقيس عليه — الأرقام اللي بتقرر إذا كان
 * الاختبار اللي بيصور الشاشة يقدر يشتغل أصلاً.
 *
 * ده مش بديل عن اختبار الشاشة: ده بيسجّل الحقائق (مسجّل بصمة ولا لأ، وأنهي نوع
 * مصادقة الجهاز بيقبل) عشان لما الشاشة تتقاس يبقى معروف على أي جهاز اتقاست.
 */
@RunWith(AndroidJUnit4::class)
class BiometricStateTest {

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun whatTheDeviceCanAuthenticate() {
        val mgr = BiometricManager.from(ctx)
        val strong = mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        val weak = mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        println(
            "BIOSTATE strong=$strong (${name(strong)}) weak=$weak (${name(weak)}) " +
                "sdk=${android.os.Build.VERSION.SDK_INT} device=${android.os.Build.MODEL}"
        )
        // مفيش assert على النتيجة: الجهاز ممكن مايكونش فيه بصمة، وده نتيجة مش فشل.
        // اللي مش مسموح إننا نقول «الشاشة اتقاست» واحنا مش عارفين الجهاز يقدر ولا لأ.
    }

    @Test
    fun biometricsAreArmedForOneAccountOnly() {
        val a = "uid-test-a"
        val b = "uid-test-b"
        BioArm.disarm(ctx)
        assertFalse("بعد disarm مفيش حساب مسموح له", BioArm.armedFor(ctx, a))
        BioArm.arm(ctx, a)
        assertTrue("الحساب اللي دخل باسوره هو اللي مسموح له", BioArm.armedFor(ctx, a))
        assertFalse("حساب تاني ماينفعش يورث بصمة الحساب اللي قبله", BioArm.armedFor(ctx, b))
        BioArm.disarm(ctx)
        assertFalse("الخروج بيمسح البصمة", BioArm.armedFor(ctx, a))
    }

    @Test
    fun anEmptyAccountNeverArmsAnything() {
        BioArm.disarm(ctx)
        BioArm.arm(ctx, "   ")
        assertEquals("معرّف فاضي مش بيسلّح حاجة", false, BioArm.armedFor(ctx, ""))
        BioArm.disarm(ctx)
    }

    private fun name(code: Int) = when (code) {
        BiometricManager.BIOMETRIC_SUCCESS -> "SUCCESS"
        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "NO_HARDWARE"
        BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "HW_UNAVAILABLE"
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "NONE_ENROLLED"
        BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> "SECURITY_UPDATE_REQUIRED"
        BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED -> "UNSUPPORTED"
        BiometricManager.BIOMETRIC_STATUS_UNKNOWN -> "UNKNOWN"
        else -> "code=$code"
    }
}

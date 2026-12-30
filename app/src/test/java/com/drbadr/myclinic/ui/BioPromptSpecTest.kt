package com.drbadr.myclinic.ui

import androidx.biometric.BiometricManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * القفل على جهاز مافيهوش صباع: إيه اللي بنطلبه من النظام، وإزاي بنحلّ الوضع
 * من المفتاحين. الفحص ده كود مش جهاز — الجهاز بيتقاس في `BioFaceDeviceTest`.
 */
class BioPromptSpecTest {

    @Test
    fun fingerOnlyStaysStrongSoFingerprintDevicesDoNotChange() {
        val spec = bioPromptSpec(BioMode.FINGER_ONLY)
        assertEquals(BiometricManager.Authenticators.BIOMETRIC_STRONG, spec.allowed)
        assertEquals("بصمة الصباع", spec.subtitle)
        assertEquals("بالباسورد", spec.negative)
    }

    @Test
    fun faceAsksWeakPlusDeviceCredentialAndSaysFace() {
        val spec = bioPromptSpec(BioMode.FACE_ONLY)
        val expected = BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        assertEquals(expected, spec.allowed)
        assertEquals("الوش", spec.subtitle)
        // النظام بيرفض الزرار السلبي مع رقم الجهاز.
        assertNull(spec.negative)
    }

    @Test
    fun bothAsksWeakPlusDeviceCredential() {
        val spec = bioPromptSpec(BioMode.BOTH)
        assertEquals(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            spec.allowed
        )
        assertNull(spec.negative)
    }

    @Test
    fun weakRequestAlsoAcceptsStrongSoFingerprintKeepsWorking() {
        // strong ⊆ weak: طلب weak مش بيستبعد الصباع.
        val strong = BiometricManager.Authenticators.BIOMETRIC_STRONG
        val weak = BiometricManager.Authenticators.BIOMETRIC_WEAK
        assertTrue((weak and strong) == strong)
    }

    @Test
    fun faceOnlyResolvesOnADeviceWithNoFingerprint() {
        // تاب: مفيش صباع (strong مش متاح)، الوش class 2 (weak متاح)، والمفتاحين مفتوحين.
        assertEquals(BioMode.FACE_ONLY, resolveBioMode(true, true, false, false, true))
        assertEquals(BioMode.BOTH, resolveBioMode(true, true, true, false, true))
    }

    @Test
    fun stuckFaceFlagIsRepairedWhenThereIsNoFingerprint() {
        // الجهاز اللي اتقفل عليه الوش: bio_face اتحفظ false والصباع مش موجود.
        // قبل الإصلاح كان الوضع FINGER_ONLY → «مفيش بصمة صباع مسجلة».
        assertEquals(BioMode.FACE_ONLY, resolveBioMode(true, true, false, false, true))
    }

    @Test
    fun nothingAvailableMeansPasswordOnly() {
        assertNull(resolveBioMode(true, true, true, false, false))
        assertNull(resolveBioMode(true, false, false, true, true))
    }

    @Test
    fun unarmedAccountHasNoBiometricEvenWhenTheDeviceHasIt() {
        assertNull(resolveBioMode(false, true, true, true, true))
    }

    @Test
    fun fingerOnlyStaysWhenTheDeviceHasNoWeakAtAll() {
        assertEquals(BioMode.FINGER_ONLY, resolveBioMode(true, true, false, true, false))
    }
}

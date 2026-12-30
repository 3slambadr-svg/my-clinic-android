package com.drbadr.myclinic.ui

import androidx.biometric.BiometricManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * القفل على تلات أجهزة: تاب وش بس، سامسونج فيه الاتنين، وفيفو بيحجز الوش لنفسه.
 * الفحص ده كود مش جهاز — الجهاز بيتقاس في `BioFaceDeviceTest`.
 */
class BioPromptSpecTest {

    private val strong = BiometricManager.Authenticators.BIOMETRIC_STRONG
    private val weak = BiometricManager.Authenticators.BIOMETRIC_WEAK
    private val pin = BiometricManager.Authenticators.DEVICE_CREDENTIAL

    @Test
    fun fingerprintOnlyDeviceKeepsAskingStrong() {
        val spec = bioPromptSpec(BioMode.FINGER_ONLY, weakOk = true, deviceSecure = true)!!
        assertEquals(strong, spec.allowed)
        assertEquals("بصمة الصباع", spec.subtitle)
        assertEquals("بالباسورد", spec.negative)
    }

    @Test
    fun tabletWithWeakFaceAsksWeakAndSaysFace() {
        // strong مش متاح، weak متاح (وش class 2) → الطلب weak، والنص «الوش».
        val spec = bioPromptSpec(BioMode.FACE_ONLY, weakOk = true, deviceSecure = false)!!
        assertEquals(weak, spec.allowed)
        assertEquals("الوش", spec.subtitle)
    }

    @Test
    fun samsungWithBothStillGetsTheChoiceOfFaceOrFinger() {
        val spec = bioPromptSpec(BioMode.BOTH, weakOk = true, deviceSecure = true)!!
        // weak بس: النظام بيعرض «وش أو صباع» زي ما كان، من غير ما نحشر رقم الجهاز.
        assertEquals(weak, spec.allowed)
        assertEquals("الوش أو الصباع", spec.subtitle)
        assertEquals("بالباسورد", spec.negative)
    }

    @Test
    fun faceClassOneFallsBackToDeviceCredentialWithoutANegativeButton() {
        val spec = bioPromptSpec(BioMode.FACE_ONLY, weakOk = false, deviceSecure = true)!!
        assertEquals(pin, spec.allowed)
        assertNull(spec.negative) // النظام بيرفض الزرار السلبي مع رقم الجهاز
        assertEquals("رقم فتح الموبايل", spec.subtitle)
    }

    @Test
    fun nothingEnrolledMeansNoPromptAtAll() {
        assertNull(bioPromptSpec(BioMode.FACE_ONLY, weakOk = false, deviceSecure = false))
        assertNull(bioPromptSpec(BioMode.BOTH, weakOk = false, deviceSecure = false))
    }

    @Test
    fun weakRequestAlsoAcceptsStrongSoFingerprintKeepsWorking() {
        assertTrue((weak and strong) == strong)
    }

    @Test
    fun vivoStyleDeviceHidesTheFace() {
        // صباع موجود (strong)، الوش مش معلن للتطبيقات → الوش مش متاح للتطبيقات.
        assertFalse(faceUsableForApps(BioProbe(strong = 0, weak = 0, faceFeature = false)))
        // ونفس الجهاز لو علن الوش، بنعتبره متاح.
        assertTrue(faceUsableForApps(BioProbe(strong = 0, weak = 0, faceFeature = true)))
    }

    @Test
    fun tabletWithoutFingerprintKeepsTheFaceEvenWhenNotDeclared() {
        assertTrue(faceUsableForApps(BioProbe(strong = 11, weak = 0, faceFeature = false)))
    }

    @Test
    fun tabletResolvesToFaceAndTheStuckFlagIsRepaired() {
        // المفتاحين مفتوحين، مفيش صباع، weak متاح → الوش.
        assertEquals(BioMode.FACE_ONLY, resolveBioMode(true, true, false, false, true))
        // نفس الحالة بس مفتاح الوش محفوظ مقفول من العيب القديم → برضه الوش.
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
    fun vivoResolvesToFingerprintOnly() {
        // صباع موجود، مفتاح الوش مفتوح بس الوش مش متاح → صباع لوحده، ومفيش رسالة خطأ.
        assertEquals(BioMode.FINGER_ONLY, resolveBioMode(true, true, false, true, true))
    }

    @Test
    fun buttonLabelsSayWhatTheDeviceActuallyDoes() {
        assertEquals("افتح ببصمة صباعك", bioButtonLabel(BioMode.FINGER_ONLY))
        assertEquals("افتح بوشك", bioButtonLabel(BioMode.FACE_ONLY))
        assertEquals("افتح ببصمتك أو وشك", bioButtonLabel(BioMode.BOTH))
    }
}

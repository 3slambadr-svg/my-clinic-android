package com.drbadr.myclinic.lock

import android.app.Activity
import android.graphics.Bitmap
import androidx.biometric.BiometricManager
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.MainActivity
import com.drbadr.myclinic.ui.BioMode
import com.drbadr.myclinic.ui.canUseBiometric
import com.drbadr.myclinic.ui.deviceIsSecure
import com.drbadr.myclinic.ui.promptBiometric
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * القفل على جهاز **من غير بصمة صباع متسجلة** — نفس حالة تاب الدكتور: النظام بيرفض
 * `BIOMETRIC_STRONG` (وبالتالي «مفيش بصمة صباع مسجلة» في الوضع القديم).
 *
 * اللي بيتقاس هنا: إن التطبيق مابيرجعش برسالة فشل، وإن النظام بيفتح شاشة الفتح فعلاً
 * على الجهاز ده. **مش** وش حقيقي: الإيمولاتور مابيسجّلش وش class 2، فالشاشة اللي
 * بتطلع هي رقم الجهاز — وهي آخر طريق في `bioPromptSpec`. طلب الوش نفسه (weak) بيتقاس
 * في `BioPromptSpecTest`.
 */
@RunWith(AndroidJUnit4::class)
class BioFaceDeviceTest {

    private val inst = InstrumentationRegistry.getInstrumentation()
    private val ctx = inst.targetContext

    private fun shell(cmd: String) {
        inst.uiAutomation.executeShellCommand(cmd).use { pfd ->
            java.io.FileInputStream(pfd.fileDescriptor).use { it.readBytes() }
        }
    }

    private fun saveShot(name: String) {
        val dir = File(ctx.filesDir, "layout-evidence/bio").apply { mkdirs() }
        val bmp: Bitmap = inst.uiAutomation.takeScreenshot()
        FileOutputStream(File(dir, name)).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        println("SHOT-BIO $name ${bmp.width}x${bmp.height} -> ${File(dir, name).absolutePath}")
    }

    @Test
    fun lockOpensOnADeviceWithNoFingerprint() {
        val mgr = BiometricManager.from(ctx)
        val strong = mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        val weak = mgr.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
        println("BIOSTATE strong=$strong weak=$weak device=${android.os.Build.MODEL}")

        // رقم جهاز، عشان يبقى فيه طريق فتح لما مفيش بصمة متسجلة.
        shell("locksettings set-pin 1234")
        val secure = deviceIsSecure(ctx)
        println("BIOSTATE deviceSecure=$secure")

        if (strong == BiometricManager.BIOMETRIC_SUCCESS) {
            println("BIOSTATE الصباع متسجل على الجهاز ده — الحالة اللي بنقيسها مش متاحة هنا")
            return
        }

        // ده اللي التطبيق بيستخدمه فعلاً للوش على جهاز مافيهوش صباع.
        assertTrue(
            "على جهاز مافيهوش صباع، طريق الوش/رقم الجهاز لازم يكون متاح",
            canUseBiometric(ctx, BioMode.FACE_ONLY)
        )

        val failed = java.util.concurrent.atomic.AtomicReference<String?>(null)
        val done = CountDownLatch(1)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { act: Activity ->
                promptBiometric(act, BioMode.FACE_ONLY, onOk = { done.countDown() }, onFail = {
                    failed.set(it); done.countDown()
                })
            }
            // شاشة النظام بتحتاج لحظة تظهر.
            Thread.sleep(3500)
            val root = inst.uiAutomation.rootInActiveWindow
            val pkg = root?.packageName?.toString() ?: "?"
            println("BIOSTATE activeWindow=$pkg")
            saveShot("bio-face-no-fingerprint.png")
            assertNull("التطبيق رجّع رسالة فشل بدل ما يفتح شاشة النظام: ${failed.get()}", failed.get())
            assertTrue(
                "شاشة النظام مش ظاهرة — النافذة اللي قدام هي: $pkg",
                pkg != ctx.packageName
            )
        }
        shell("locksettings clear --old 1234")
        assertEquals("مفيش فتح حصل من غير تدخل", 1L, done.count)
    }
}

package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.ui.LightPalette
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.settings.QrCard
import androidx.compose.runtime.CompositionLocalProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * صورة كارت رمز التحميل — من نفس الكود اللي الشاشة بترسمه، على JVM من غير إيمولاتور.
 *
 * الصورة بتتحفظ في `app/build/reports/qr-shots/qr-card.png` والـworkflow بيرفعها.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rEG-w411dp-h891dp-xxhdpi")
class QrShotTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun the_qr_card_renders_and_is_saved_as_a_picture() {
        compose.setContent {
            CompositionLocalProvider(LocalPalette provides LightPalette) {
                androidx.compose.foundation.layout.Box(
                    Modifier.fillMaxWidth().background(LightPalette.bg).padding(12.dp)
                ) {
                    QrCard(LocalContext.current) { }
                }
            }
        }
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/reports/qr-shots").apply { mkdirs() }
        FileOutputStream(File(dir, "qr-card.png")).use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}

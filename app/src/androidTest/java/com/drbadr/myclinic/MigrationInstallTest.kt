package com.drbadr.myclinic

import android.content.pm.PackageInstaller
import android.os.SystemClock
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.bridge.MigrationBridge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * **السؤال الوحيد اللي البانر كله متوقف عليه:** هل النظام بيفتح مثبّته لحزمة **تانية**
 * غير حزمة التطبيق اللي بيطلب التثبيت؟
 *
 * الإجابة مش رأي — النظام بيرد. الاختبار بيدفع APK حقيقي لحزمة مختلفة للجلسة، وبيستنى
 * رد النظام: `STATUS_PENDING_USER_ACTION` معناها «شاشة التأكيد جاهزة»، وده اللي بيخلي
 * التثبيت يكمل. أي رد تاني (`STATUS_FAILURE_*`) معناه الطريق ده مقفول ولازم يتغيّر.
 *
 * **الحزمة اللي بتتجرّب:** مش لازم تكون `com.drbadr.myclinic.app` نفسها — أي حزمة
 * تانية مبنية من نفس المشروع بتثبت نفس السؤال (هل النظام بيفتح لحزمة مختلفة؟).
 * الـworkflow بيبني `clinic` (اسمها `com.drbadr.myclinic.clinic`) ويدفعها للجهاز،
 * والاختبار بياخد مسارها من الـarguments:
 *
 * ```
 * adb shell am instrument -w \
 *   -e class com.drbadr.myclinic.MigrationInstallTest \
 *   -e targetApk /data/local/tmp/bridge-target.apk \
 *   -e targetPackage com.drbadr.myclinic.clinic \
 *   com.drbadr.myclinic.demo.test/androidx.test.runner.AndroidJUnitRunner
 * ```
 */
@RunWith(AndroidJUnit4::class)
class MigrationInstallTest {

    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext
    private val args = InstrumentationRegistry.getArguments()

    private val apkPath = args.getString("targetApk") ?: "/data/local/tmp/bridge-target.apk"
    private val targetPkg = args.getString("targetPackage") ?: "com.drbadr.myclinic.clinic"

    @Test
    fun theSystemInstallerOpensForADifferentPackage() {
        val apk = File(apkPath)
        assertTrue(
            "مفيش APK للحزمة التانية على الجهاز ($apkPath) — الـworkflow لازم يدفعه قبل الاختبار",
            apk.exists() && apk.length() > 0L
        )

        // (١) الحزمة اللي جوه الملف — من الـAPK نفسه مش من اسمه.
        val inside = MigrationBridge.archivePackage(ctx, apk)
        assertNotNull("مش قادر أقرا حزمة الملف — الملف مش APK سليم", inside)
        // بعد التحقق فوق، الحزمة مش `null` — المتغير المحلي ده بيخلي المترجم عارف كده.
        val pkg = inside!!
        assertEquals("الملف اللي على الجهاز مش للحزمة المتفق عليها", targetPkg, pkg)
        assertNotEquals(
            "الاختبار بلا معنى لو الملف نفس حزمة التطبيق الشغّال",
            ctx.packageName, pkg
        )
        Log.i(TAG, "under test=${ctx.packageName} target=$pkg version=${MigrationBridge.archiveVersionCode(ctx, apk)}")

        // (٢) التحقق: الحزمة الصح بتعدي، وأي حزمة تانية بتترفض.
        val whyBad = MigrationBridge.verifyApk(ctx, apk, pkg, 0L)
        assertNull("التحقق رفض ملف سليم: $whyBad", whyBad)
        assertNotNull(
            "التحقق قبل حزمة غلط — ده معناه إن الحارس مش بيفحص الحزمة أصلًا",
            MigrationBridge.verifyApk(ctx, apk, "com.example.not.the.new.package", 0L)
        )

        // (٣) الجلسة على الحزمة التانية.
        MigrationBridge.lastStatus = -999
        MigrationBridge.lastPendingIntent = null
        assertTrue(
            "الجلسة مااتفتحتش: " + MigrationBridge.lastResult,
            MigrationBridge.install(ctx, apk, pkg)
        )

        // (٤) رد النظام.
        val started = SystemClock.elapsedRealtime()
        while (MigrationBridge.lastStatus == -999 && SystemClock.elapsedRealtime() - started < 90_000L) {
            SystemClock.sleep(500L)
        }
        val status = MigrationBridge.lastStatus
        Log.i(TAG, "system verdict status=$status detail=${MigrationBridge.lastResult}")

        assertEquals(
            "النظام ماردّش على الجلسة في ٩٠ ثانية — مفيش إثبات إن المثبّت بيفتح",
            PackageInstaller.STATUS_PENDING_USER_ACTION, status
        )

        // (٥) الشاشة اللي النظام جاهّزها لازم تكون موجودة فعلًا على الجهاز.
        val ui = MigrationBridge.lastPendingIntent
        assertNotNull("STATUS_PENDING_USER_ACTION من غير Intent — مفيش شاشة تتعرض", ui)
        val handlers = ctx.packageManager.queryIntentActivities(ui!!, 0)
        assertTrue(
            "شاشة التأكيد مش موجودة على الجهاز (مفيش activity بتستجيب للـIntent)",
            handlers.isNotEmpty()
        )
        val owners = handlers.map { it.activityInfo.packageName }.distinct()
        Log.i(TAG, "confirm screen resolves to: $owners")
        assertTrue(
            "شاشة التأكيد طلعت من التطبيق نفسه مش من مثبّت النظام: $owners",
            owners.none { it == ctx.packageName }
        )

        // تنضيف: الجلسة ماتفضلش معلّقة على شاشة الإيميوليتور.
        runCatching { ctx.packageManager.packageInstaller.abandonSession(MigrationBridge.lastSessionId) }
    }

    private companion object {
        const val TAG = "MigrationInstallTest"
    }
}

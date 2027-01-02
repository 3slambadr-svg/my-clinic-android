package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.drbadr.myclinic.bridge.BridgeRelease
import com.drbadr.myclinic.core.DownloadProgress
import com.drbadr.myclinic.core.DownloadText
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.bridge.MigrationBridge
import com.drbadr.myclinic.ui.skins.LocalShapes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * بانر «فيه تطبيق جديد» — بينقل الدكتور من الحزمة القديمة للحزمة الجديدة
 * `com.drbadr.myclinic.app`.
 *
 * **مرة واحدة بس:** بيتسجّل رقم النسخة اللي اتقفل عليها، ومابيرجعش غير لو المنشور
 * بقى أحدث منه. ولو الحزمة الجديدة مركّبة، مابيظهرش خالص.
 *
 * **مش `AppUpdateHost`:** ده مسار تاني بالكامل — ملف نسخة تاني
 * (`app-version-app.json`)، تحقق مختلف (الحزمة لازم تكون **الجديدة** مش الحالية)،
 * وتثبيت مختلف (جلسة على الحزمة الجديدة). الحوار ده بيبقى جنب حوار التحديث العادي
 * ومابيتلغيش معاه.
 *
 * **النص مقصود بالحرف:** «التطبيق الجديد هيتثبّت جنب القديم. بعد ما تتطمن إن كل
 * حاجة وصلت، امسح القديم.» — عشان مايفتكرش إن دي نسخة بتستبدل اللي عنده، فيخاف يدوس.
 *
 * **المقاسات من الكتالوج** (S38): مفيش رقم مكتوب بالإيد هنا — الحشو والمسافات
 * من `SkinShapes`، والخطوط من `TS`.
 */
@Composable
fun MigrationBannerHost(
    manifestUrl: String = MigrationBridge.MANIFEST_URL,
    /** للصور والتستات بس: بانر بقيم ثابتة من غير أي شبكة. الإنتاج بيعدّي `null`. */
    overrideRelease: BridgeRelease? = null
) {
    val context = LocalContext.current
    val shapes = LocalShapes.current
    var release by remember { mutableStateOf(overrideRelease) }
    var dismissed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    /** عدد الكتابات اللي لسه في الطابور — `null` يعني لسه بيتقرا. */
    var outboxWaiting by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) {
        outboxWaiting = withContext(Dispatchers.IO) { Outbox.pendingCount() }
    }
    var error by remember { mutableStateOf<String?>(null) }
    var progress by remember { mutableStateOf<DownloadProgress?>(null) }
    var downloaded by remember { mutableStateOf<File?>(null) }
    var handed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    var resumeTick by remember { mutableStateOf(0) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) resumeTick++ }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }

    // فحص عند الإقلاع وعند كل رجوع للتطبيق — صامت تمامًا لو مفيش ملف أو مفيش نت.
    LaunchedEffect(resumeTick, dismissed) {
        if (dismissed || overrideRelease != null || release != null) return@LaunchedEffect
        val found = withContext(Dispatchers.IO) { MigrationBridge.fetch(manifestUrl) } ?: return@LaunchedEffect
        val installed = withContext(Dispatchers.IO) { MigrationBridge.isInstalled(context) }
        if (MigrationBridge.shouldShow(MigrationBridge.seenVersion(context), found.versionCode, installed)) {
            release = found
        }
    }

    val info = release ?: return

    fun close() {
        MigrationBridge.markSeen(context, info.versionCode)
        dismissed = true
        release = null
    }

    Dialog(
        onDismissRequest = { if (!busy) close() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // `Surface` شفاف بره الزجاج: بوابة S27 بتتأكد إن كل حوار بيفتح على `Surface`
        // بلون اللوحة، والزجاج نفسه هو اللي بيرسم (نفس مسار `GlassDialog`).
        androidx.compose.material3.Surface(
            color = androidx.compose.ui.graphics.Color.Transparent,
            modifier = Modifier.fillMaxSize()
        ) {
        Box(
            Modifier.fillMaxSize().navigationBarsPadding().padding(shapes.cardPadding),
            contentAlignment = Alignment.BottomCenter
        ) {
            FrostedPanel(
                modifier = Modifier.fillMaxWidth().testTag("migration_banner")
            ) {
                Column(Modifier.padding(shapes.cardPadding)) {
                    Text(
                        "فيه تطبيق جديد",
                        style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.height(shapes.chip))
                    Text(
                        "التطبيق الجديد هيتثبّت جنب القديم. بعد ما تتطمن إن كل حاجة وصلت، امسح القديم.",
                        style = TextStyle(fontSize = TS.body, color = LocalPalette.current.muted),
                        modifier = Modifier.testTag("migration_text")
                    )
                    // **«مفيش حاجة مستنية تطلع»** (٢/١): الدكتور بيسأل قبل ما ينقل «بياناتي
                    // هتروح؟». اللي مش بيروح مع الحزمة الجديدة هو **الطابور المحلي** —
                    // كتابات اتحفظت على الجهاز ولسه ما وصلتش للسحابة، وصندوق الحزمة
                    // القديمة مابيتنقلش. فالرقم ده بيتقال بالحرف، مش يتخمّن.
                    //
                    // القراية على `Dispatchers.IO`: `pendingCount` بتقرا ملف على القرص،
                    // والقراية في التركيب بتحبس الفريم.
                    val waiting = outboxWaiting
                    if (waiting != null) {
                        Text(
                            if (waiting == 0) "مفيش حاجة مستنية تطلع — كل حاجة وصلت للسحابة."
                            else "فيه $waiting حاجة لسه مستنية تطلع للسحابة — استنى لما تخلص قبل ما تنقل.",
                            style = TextStyle(
                                fontSize = TS.secondary,
                                color = if (waiting == 0) LocalPalette.current.ok else LocalPalette.current.danger
                            ),
                            modifier = Modifier.testTag("migration_outbox")
                        )
                    }
                    Text(
                        "النسخة " + info.versionName.ifBlank { info.versionCode.toString() },
                        style = TextStyle(fontSize = TS.secondary, color = LocalPalette.current.muted)
                    )
                    if (busy) {
                        Spacer(Modifier.height(shapes.chip))
                        val pr = progress
                        val fraction = if (pr != null && pr.total > 0L) {
                            (pr.done.toFloat() / pr.total.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier.fillMaxWidth().testTag("migration_progress")
                        )
                        Spacer(Modifier.height(shapes.chip))
                        Text(
                            if (pr != null) DownloadText.line(pr) else "بينزّل…",
                            style = TextStyle(fontSize = TS.secondary, color = LocalPalette.current.muted)
                        )
                    }
                    if (downloaded != null && !busy) {
                        Spacer(Modifier.height(shapes.chip))
                        Text(
                            if (handed) "شاشة التثبيت اتفتحت — كمّل منها."
                            else "التنزيل خلص والملف سليم.",
                            style = TextStyle(
                                fontSize = TS.secondary,
                                color = if (handed) LocalPalette.current.ok else LocalPalette.current.muted
                            ),
                            modifier = Modifier.testTag("migration_state")
                        )
                    }
                    if (error != null) {
                        Spacer(Modifier.height(shapes.chip))
                        Text(
                            error!!,
                            style = TextStyle(fontSize = TS.secondary, color = LocalPalette.current.danger),
                            modifier = Modifier.testTag("migration_error")
                        )
                    }
                    Spacer(Modifier.height(shapes.bodyGap))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { if (!busy) close() },
                            modifier = Modifier.testTag("migration_later")
                        ) { Text("مش دلوقتي", style = TextStyle(fontSize = TS.button)) }
                        Spacer(Modifier.height(shapes.chip))
                        Button(
                            onClick = {
                                // (١) إذن التثبيت من مصادر غير معروفة — من غير إذن، الجلسة
                                // بتترفض صامتة والزرار بيبان كأنه ماداسش.
                                if (!MigrationBridge.canInstall(context)) {
                                    error = "التطبيق محتاج إذن التثبيت مرة واحدة — هنفتحلك الشاشة، فعّل «السماح» وارجع دوس تاني."
                                    runCatching { context.startActivity(MigrationBridge.unknownSourcesIntent(context)) }
                                    return@Button
                                }
                                busy = true
                                error = null
                                scope.launch {
                                    val apk = MigrationBridge.apkFile(context)
                                    val why = withContext(Dispatchers.IO) {
                                        MigrationBridge.download(context, info, apk) { pr -> progress = pr }
                                    }
                                    if (why != null) {
                                        busy = false
                                        error = why
                                        return@launch
                                    }
                                    val bad = withContext(Dispatchers.IO) {
                                        MigrationBridge.verifyApk(
                                            context, apk, info.packageName, info.versionCode.toLong()
                                        )
                                    }
                                    if (bad != null) {
                                        busy = false
                                        error = bad
                                        runCatching { apk.delete() }
                                        return@launch
                                    }
                                    downloaded = apk
                                    // (٢) الجلسة على الحزمة الجديدة. لو مااتفتحتش (نادرة)،
                                    // خطة تانية بـIntent — مع إنها فشلت قبل كده هنا.
                                    val opened = withContext(Dispatchers.Main) {
                                        MigrationBridge.install(context, apk, info.packageName) ||
                                            MigrationBridge.openInstaller(context, apk)
                                    }
                                    busy = false
                                    if (opened) {
                                        handed = true
                                        MigrationBridge.markSeen(context, info.versionCode)
                                    } else {
                                        error = "المثبّت مافتحش — " + MigrationBridge.lastResult
                                    }
                                }
                            },
                            modifier = Modifier.testTag("migration_install"),
                            enabled = !busy
                        ) {
                            Text(
                                when {
                                    busy -> "بينزّل…"
                                    downloaded != null -> "تثبيت"
                                    else -> "تنزيل وتثبيت"
                                },
                                style = TextStyle(fontSize = TS.button, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

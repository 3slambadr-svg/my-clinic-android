package com.drbadr.myclinic.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.core.AppUpdate
import com.drbadr.myclinic.core.AppUpdateCheck
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * «فيه نسخة جديدة» — الحوار اللي بيشوفه الدكتور والمساعد عند الإقلاع وعند الرجوع للتطبيق.
 *
 * طلب الدكتور ٣٠/١٢ ١٩:٥١. مش مربوط بصلاحية: ده تحديث، مش بيانات.
 * - مفيش إجبار: «بعدين» موجودة.
 * - الشبكة لو وقعت أو الملف مش راجع: **صامت**.
 * - التنزيل بيتحقق من الـmd5 قبل ما يفتح المثبّت؛ لو غلط الملف بيتمسح ويقول «مش سليم».
 */
@Composable
fun AppUpdateHost(
    currentVersionCode: Int = BuildConfig.VERSION_CODE,
    /** للصور والتستات بس: حوار بقيم ثابتة من غير أي شبكة. الإنتاج بيعدّي `null`. */
    overrideInfo: AppUpdate? = null
) {
    val context = LocalContext.current
    var available by remember { mutableStateOf<AppUpdate?>(overrideInfo) }
    var later by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var downloaded by remember { mutableStateOf<File?>(null) }
    var job by remember { mutableStateOf<Job?>(null) }

    suspend fun check() {
        if (later || overrideInfo != null) return
        val info = withContext(Dispatchers.IO) { AppUpdateCheck.fetch() } ?: return
        if (AppUpdateCheck.isNewer(currentVersionCode, info.versionCode)) available = info
    }

    // الفحص عند الإقلاع، وبعد كده **مرة مع كل رجوع للمقدمة** (مش كل شوية).
    var resumeTick by remember { mutableStateOf(0) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) resumeTick++
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    LaunchedEffect(resumeTick) { check() }

    val info = available ?: return
    val scope = rememberCoroutineScope()
    // **خطوتين وزرار واحد** (فويسه ١٩:٥٢): «تحميل» → بينزّل ويتحقق → «تثبيت» → شاشة أندرويد.
    // و«إلغاء» متاح **أثناء** التنزيل، والفحص اللي في الطريق بيتلغي لو داس «بعدين».
    GlassAlertDialog(
        onDismissRequest = { if (!busy) { later = true; available = null } },
        title = {
            // الدكتور ٣٠/١٢ ٢٠:٥٨: «عمله لما يظهر يكون بشكل زجاجي» — والزجاج هنا هو
            // `FrostedPanel` نفسه اللي شاشة الدفع بتستخدمه (GlassDialog)، مش حوار أبيض.
            Text("فيه نسخة جديدة من التطبيق", style = TextStyle(fontSize = TS.hero, fontWeight = FontWeight.Bold))
        },
        text = {
            Column {
                // **الأرقام كبيرة** — بيتقرا وهو واقف في العيادة، مش بيدوّر على رقم صغير.
                Text(
                    "النسخة الجديدة " + info.versionName.ifBlank { info.versionCode.toString() },
                    style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "اللي عندك " + currentVersionCode,
                    style = TextStyle(fontSize = TS.body, color = LocalPalette.current.muted)
                )
                if (busy) {
                    Spacer(Modifier.height(10.dp))
                    // الشريط جوّه الكارت نفسه، مش نافذة تانية فوقه.
                    LinearProgressIndicator(Modifier.fillMaxWidth().testTag("update_progress"))
                    Spacer(Modifier.height(6.dp))
                    Text("بينزّل…", style = TextStyle(fontSize = TS.body, color = LocalPalette.current.muted))
                }
                if (downloaded != null) {
                    Spacer(Modifier.height(6.dp))
                    Text("التنزيل خلص والملف سليم — دوس تثبيت.", style = TextStyle(fontSize = TS.secondary, color = LocalPalette.current.ok))
                }
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error!!, style = TextStyle(fontSize = TS.secondary, color = LocalPalette.current.danger))
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (busy) { job?.cancel(); busy = false; error = "التنزيل اتلغى" }
                    else { later = true; available = null }
                },
                modifier = Modifier.height(46.dp).testTag("update_later")
            ) { Text(if (busy) "إلغاء" else "بعدين", style = TextStyle(fontSize = TS.button)) }
        },
        confirmButton = {
            val ready = downloaded
            Button(
                onClick = {
                    if (ready != null) {
                        // لو المثبّت مافتحش، الملف **مايتمسحش** والمستخدم يشوف السبب —
                        // بدل ما الزرار يبان كأنه ماداسش.
                        val opened = installApk(context, ready)
                        if (!opened) {
                            error = "مش قادر أفتح شاشة التثبيت — جرّب تاني"
                            return@Button
                        }
                        // **الملف مايتمسحش هنا.** المثبّت عملية تانية بتقرا الملف بعد ما
                        // `startActivity` ترجع، فالمسح في اللحظة دي بيخلّيه يقرا ملف
                        // مش موجود ويقول «There was a problem parsing the package» —
                        // رن 52840820902 على api30 وapi33، والملف نفسه كان سليم قبل
                        // المسح (التطبيق قراه وقارن الحزمة والتوقيع والرقم).
                        // بيتشال في أول تنزيل جديد (بيتكتب فوقه) أو لما التطبيق يتحدّث.
                        downloaded = null
                    } else {
                        busy = true
                        error = null
                        job = scope.launch(Dispatchers.IO) {
                            // `filesDir` مش `cacheDir`: الكاش ممكن يتمسح بين التنزيل والتثبيت.
                            val dir = File(context.filesDir, "updates")
                            val apk = File(dir, "my-clinic.apk")
                            val why = AppUpdateCheck.download(info.url, info.md5, info.size, apk)
                            val verify = if (why == null) AppUpdateCheck.verifyApk(context, apk, currentVersionCode) else why
                            withContext(Dispatchers.Main) {
                                busy = false
                                if (verify == null) downloaded = apk else {
                                    error = verify
                                    runCatching { apk.delete() }
                                }
                            }
                        }
                    }
                },
                // زرار واضح: ارتفاع ثابت وخط أكبر — الزجاج مايبلعش الزرار.
                modifier = Modifier
                    .height(46.dp)
                    .testTag(if (ready != null) "update_install" else "update_download"),
                enabled = !busy
            ) {
                Text(
                    when {
                        busy -> "بينزّل…"
                        ready != null -> "تثبيت"
                        else -> "تحميل"
                    },
                    style = TextStyle(fontSize = TS.button, fontWeight = FontWeight.Bold)
                )
            }
        }
    )
}

/**
 * يفتح المثبّت، أو يوديه على «تثبيت تطبيقات مجهولة» لو الإذن مقفول.
 *
 * **بترجع `false` لما مايفتحش، مش بتسكت.** `runCatching` من غير تقرير خلّى عيب حقيقي
 * (مسار الـFileProvider مش مطابق لمكان الملف) يبان كأن الزرار ماداسش: رن 52822487457،
 * دوس «تثبيت» ومافيش أي حاجة بتحصل ومفيش أي رسالة.
 */
fun installApk(context: Context, apk: File): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        !context.packageManager.canRequestPackageInstalls()
    ) {
        return runCatching {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + context.packageName))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }.isSuccess
    }
    return runCatching {
        val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".updates", apk)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        // **الـClipData مش تجميل.** من غيرها إذن القراءة مش بيوصل للمثبّت في بعض
        // الإصدارات، فالمثبّت بيفتح ويقرا صفر بايت ويقول «There was a problem parsing
        // the package» — والملف نفسه سليم (التطبيق قراه بـ`PackageManager` وقارن
        // الحزمة والتوقيع والرقم). ده اللي حصل في رن 52838698766 على api30 وapi33.
        intent.clipData = android.content.ClipData.newRawUri("apk", uri)
        context.startActivity(intent)
    }.isSuccess
}

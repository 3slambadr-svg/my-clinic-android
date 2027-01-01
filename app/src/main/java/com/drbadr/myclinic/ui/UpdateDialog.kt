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
import com.drbadr.myclinic.core.DownloadProgress
import com.drbadr.myclinic.core.DownloadText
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
    // تقدّم التنزيل اللي بيتعرض للدكتور: نسبة + ميجا + سرعة (طلبه ٣١/١٢ ٣:٤٠).
    var progress by remember { mutableStateOf<DownloadProgress?>(null) }
    // **الإلغاء الحقيقي:** `job.cancel()` مابيقطعش `input.read`، فالتنزيل بيسأل على
    // العلم ده جوّه اللوب كل ٣٢ كيلو (ملاحظة المراجع ٣١/١٢ ٣:٤٤).
    val cancelFlag = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
    // **«إيقاف» مش «إلغاء»** (قرار الدكتور ٣١/١٢ ٣:٤٦): التنزيل بيقف والجزء بيتحفظ،
    // والزرار بيبقى «استئناف» لما يرجع.
    var paused by remember { mutableStateOf(false) }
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

    /**
     * **ملف كامل من مرة فاتت = مفيش تنزيل** (طلبه ٣١/١٢ ٣:٤٠): لو نزّل وقفل الحوار
     * قبل التثبيت ورجع، الملف لسه في `filesDir` ومتحقق منه، فالزرار بيبقى «تثبيت»
     * على طول. الفحص على الـIO مش على الـmain: قراية ١٤ ميجا مش شغل واجهة.
     */
    LaunchedEffect(info.url, info.md5) {
        if (downloaded != null) return@LaunchedEffect
        val apk = File(File(context.filesDir, "updates"), "my-clinic.apk")
        val ok = withContext(Dispatchers.IO) {
            // **نفس حراسة التنزيل بالحرف**: الحجم والـmd5 **و**`verifyApk` (الحزمة
            // والتوقيع ورقم أعلى). ملف في `filesDir` اسمه my-clinic.apk مش دليل إنه
            // تحديث سليم — الحجم والهاش لوحدهم مايضمنوش مين كتب الملف.
            apk.exists() && info.size > 0L && apk.length() == info.size &&
                AppUpdateCheck.md5OfFile(apk) == info.md5.lowercase() &&
                AppUpdateCheck.verifyApk(context, apk, currentVersionCode) == null
        }
        if (ok) {
            downloaded = apk
            return@LaunchedEffect
        }
        // جزء محفوظ من مرة فاتت؟ يبقى الحوار بيفتح على «استئناف» ومعاه اللي اتنزّل.
        val part = AppUpdateCheck.partFile(apk, info.md5)
        val have = if (part.exists()) part.length() else 0L
        if (have > 0L) {
            progress = DownloadProgress(have, info.size, 0)
            paused = true
        }
    }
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
                // **الصيغة اللي الدكتور طلبها ١/١ بالحرف:** الاسم **والرقم** في سطر
                // واحد، وبعديه «عندك دلوقتي: <رقم>». قبل كده كان «النسخة الجديدة»
                // من غير نقطتين، والاسم لوحده من غير الرقم — والدكتور شاف السطر
                // وماعرفش النسخة الجديدة رقمها كام.
                //
                // الرقم بيتحط مرة واحدة بس: لو الاسم أصلاً جواه الرقم
                // (`1.0.0 (2212)`) مانكرّرهوش، ولو الاسم فاضي بنعرض الرقم لوحده.
                val newName = info.versionName.trim()
                val code = info.versionCode.toString()
                val newLabel = when {
                    newName.isEmpty() -> code
                    newName.contains(code) -> newName
                    else -> "$newName ($code)"
                }
                Text(
                    "النسخة الجديدة: " + newLabel,
                    style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold),
                    modifier = Modifier.testTag("update_new_version")
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "عندك دلوقتي: " + currentVersionCode,
                    style = TextStyle(fontSize = TS.body, color = LocalPalette.current.muted),
                    modifier = Modifier.testTag("update_current_version")
                )
                // **حجم التحديث قبل التنزيل** (طلب الدكتور ١/١): كان بيبان أثناء التنزيل
                // بس، فمش عارف هو بينزّل إيه. `info.size` من `app-version.json`.
                if (info.size > 0L) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "حجم التحديث: " + DownloadText.mega(info.size) + " ميجا",
                        style = TextStyle(fontSize = TS.body, color = LocalPalette.current.muted),
                        modifier = Modifier.testTag("update_size")
                    )
                }
                if (busy) {
                    Spacer(Modifier.height(10.dp))
                    // الشريط جوّه الكارت نفسه، مش نافذة تانية فوقه — وبقى **محدَّد**:
                    // بيمتلئ بنسبة اللي اتنزّل، مش بيلف على الفاضي.
                    val pr = progress
                    val fraction = if (pr != null && pr.total > 0L) {
                        (pr.done.toFloat() / pr.total.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth().testTag("update_progress")
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (pr != null) DownloadText.line(pr) else "بينزّل…",
                        style = TextStyle(fontSize = TS.body, color = LocalPalette.current.muted),
                        modifier = Modifier.testTag("update_progress_text")
                    )
                }
                if (paused && !busy) {
                    val pr = progress
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (pr != null && pr.total > 0L) {
                            "متوقف — نزّلت " + DownloadText.mega(pr.done) + " من " + DownloadText.mega(pr.total) + " ميجا"
                        } else "متوقف — التنزيل هيكمّل من نفس المكان",
                        style = TextStyle(fontSize = TS.secondary, color = LocalPalette.current.muted),
                        modifier = Modifier.testTag("update_paused")
                    )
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
                    if (busy) {
                        // **إيقاف:** العلم بيتقرا جوّه لوب التنزيل فالاتصال بيتقطع فعلًا،
                        // والجزء بيفضل على القرص — مش إلغاء ومش «بيقف في الخلفية».
                        cancelFlag.set(true)
                        job?.cancel()
                        busy = false
                        paused = true
                        error = null
                    }
                    else { later = true; available = null }
                },
                modifier = Modifier.height(46.dp).testTag("update_later")
            ) { Text(if (busy) "إيقاف" else "بعدين", style = TextStyle(fontSize = TS.button)) }
        },
        confirmButton = {
            val ready = downloaded
            Button(
                shape = dialogButtonShape(),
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
                        paused = false
                        progress = null
                        cancelFlag.set(false)
                        job = scope.launch(Dispatchers.IO) {
                            // `filesDir` مش `cacheDir`: الكاش ممكن يتمسح بين التنزيل والتثبيت.
                            val dir = File(context.filesDir, "updates")
                            val apk = File(dir, "my-clinic.apk")
                            // التقدّم بيتبعت من قلب التنزيل، والملف الناقص بيفضل `.part`
                            // فالضغطة الجاية بتكمّل بـRange بدل ما تبدأ من الأول.
                            val why = AppUpdateCheck.download(
                                url = info.url,
                                expectMd5 = info.md5,
                                expectSize = info.size,
                                dest = apk,
                                cancelled = { cancelFlag.get() }
                            ) { pr -> progress = pr }
                            val verify = if (why == null) AppUpdateCheck.verifyApk(context, apk, currentVersionCode) else why
                            withContext(Dispatchers.Main) {
                                busy = false
                                if (verify == null) downloaded = apk else {
                                    // **ملف مش سليم = مايتمسحش الـ`.part`**: ده مكان
                                    // الاستكمال. اللي بيتمسح هو الـAPK المرفوض بس.
                                    error = verify
                                    runCatching { if (apk.exists() && AppUpdateCheck.md5OfFile(apk) != info.md5.lowercase()) apk.delete() }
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
                        paused -> "استئناف"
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
    // **جلسة `PackageInstaller` مش `ACTION_VIEW`.** المسار القديم (FileProvider + شاشة
    // المثبّت) فشل على api30 وapi33 أربع مرات: «There was a problem parsing the package»
    // والملف نفسه سليم. الجلسة بتسلّم البايتات للنظام مباشرة.
    return com.drbadr.myclinic.core.UpdateInstaller.install(context, apk)
}

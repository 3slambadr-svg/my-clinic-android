package com.drbadr.myclinic.ui.settings

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.drbadr.myclinic.core.BackupEnvelope
import com.drbadr.myclinic.core.BackupFile
import com.drbadr.myclinic.core.BackupPayload
import com.drbadr.myclinic.core.BackupRestore
import com.drbadr.myclinic.core.BackupRun
import com.drbadr.myclinic.core.BackupSyncState
import com.drbadr.myclinic.core.BackupVerify
import com.drbadr.myclinic.core.DriveAuth
import com.drbadr.myclinic.core.DriveBackup
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.RestoreMerge
import com.drbadr.myclinic.core.RestorePlan
import com.drbadr.myclinic.core.RestoreProgress
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Cloud
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.SettingsStore
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.platform.PrefsStore
import org.json.JSONObject
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.WeightBold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * صف أزرار «استرجاع نسخة / تصدير نسخة / استيراد نسخة».
 *
 * كان `Row`، والزرار التالت بياخد اللي فاضل من العرض: على تليفونه فضل له عمود
 * بعرض كام نقطة، ف«استيراد نسخة» اتكتبت حرف تحت حرف. `FlowRow` بيفرد الأزرار
 * سطر ورا سطر وكل زرار بياخد عرضه الطبيعي، زي أي زرار تاني في الكارت.
 *
 * الدالة مفرودة برّه الكارت عشان تتقاس في اختبار عرض على صندوق بعرض الكارت
 * (`BackupActionsWrapTest`) — نفس طريقة `StoreMoneyBlock`.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BackupActionsRow(
    restoreLabel: String,
    restoreEnabled: Boolean,
    onRestore: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GhostBtn(restoreLabel, enabled = restoreEnabled) { onRestore() }
        GhostBtn("تصدير نسخة (JSON)") { onExport() }
        GhostBtn("استيراد نسخة") { onImport() }
    }
}

/**
 * «النسخ الاحتياطي والاسترجاع» — SPEC §7، بكارت واحد جوه الإعدادات.
 *
 * اللي الكارت بيعمله بالنص من المواصفة:
 *   - حالة الربط بتبان («مش متوصل» / «متوصل» / «الصلاحية انتهت») وجنبها زرار الربط.
 *   - «نسخة دلوقتي» بترفع ملف بنفس اسم الصفحة `clinic-backup-YYYYMMDDHH.json`.
 *   - الاسترجاع بيعرض **آخر 3 نسخ** بس، كل واحدة بتاريخها وحجمها وعدد سجلاتها،
 *     والنسخة الفاضية بتظهر «فاضية» ومابتترجعش.
 *   - قبل أي كتابة: ملخص «هيتم استرجاع: …»، وجملة واحدة بتقول اللي بيحصل فعلًا:
 *     «اللي في النسخة بيتضاف عندك، واللي موجود بالفعل بيتخطى. مفيش حاجة بتتمسح.»
 *     (الجملة القديمة «الزيارات مش هترجع…» كانت شرط SPEC 775/776 لحد ما الحمولة تبقى
 *     إصدار 2 وفيه بنود كل زيارة، والشرط ده اتحقق، فبقت كلام بيخوّف من غير سبب.)
 *   - بعد الاسترجاع: «رجوع للوضع قبل الاستعادة» من نسخة بتتعمل قبل الكتابة.
 *   - لو المزامنة موقوفة: «الاسترجاع حصل على الجهاز ده، والمزامنة موقوفة، فالصفحة مش
 *     هتشوفه لحد ما تشغّلها».
 *   - تصدير واستيراد يدوي بنفس الصيغة.
 */
@Composable
fun BackupCard(state: AppState) {
    // النسخة بتبني من `patients()`، فحساب مش مسموح له بقراية المرضى مالوش نسخة
    // (`BackupPayload.build` بيرمي `require`). قبل كده كان الرفض بيحصل جوه
    // `scope.launch` — استثناء من غير معالج بيقفل التطبيق بدل ما يقول السبب.
    // الرفض دلوقتي في الشاشة، بنفس الجملة اللي في `require`.
    // الكارت ده للدكتور بس، وده نفس الشرط اللي `BackupWorker` بيمشي عليه
    // (`MembershipGate.isAdmin`) — كارت مايعرضش حاجة الشغل في الخلفية بيرفضها.
    // وعلم المستودع شرط تاني مش نفس الشرط: `BackupPayload.build` بيرمي `require`
    // عليه، فلو حساب مدير وصل بعلم مقفول الكارت بيقفل بدل ما يبان زرار بيرمي.
    val admin = (state.identity as? IdentityState.Ready)?.role == Role.ADMIN
    if (!admin || !state.repo.canBrowsePatients) {
        SettingsCard {
            SectionTitle("النسخ الاحتياطي والاسترجاع")
            CardBody(
                "النسخة الاحتياطية بتتعمل من تليفون الدكتور بس — الحساب ده مش مسموح له بيها. " +
                    "النسخة كلها بتتبني من ملفات المرضى، فمحتاجة حساب مدير عنده «عرض المرضى»."
            )
        }
        return
    }

    val ctx = LocalContext.current
    val p = LocalPalette.current
    val activity = ctx as? FragmentActivity
    val scope = rememberCoroutineScope()

    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    var files by remember { mutableStateOf<List<Restorable>?>(null) }
    var showList by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<Restorable?>(null) }
    var pendingImport by remember { mutableStateOf<String?>(null) }
    var preRestore by remember { mutableStateOf<String?>(null) }
    var rev by remember { mutableStateOf(0) }
    var askPending by remember { mutableStateOf(false) }
    // **اللي اتكتب على التليفون ولسه ماطلعش للسحابة.** النسخة بتاخد من السيرفر بس،
    // فالسطر ده هو الفرق بين «نسخة كاملة» و«نسخة ناقصة اللي في الطابور».
    val pendingNow = remember(rev, state.session.uid) {
        state.session.uid?.let { Outbox.pendingCount(it) } ?: 0
    }

    // **نفس مسار الباكب التلقائي بالظبط** — مش مسار تاني بيبني حمولة من الذاكرة.
    // الزرار اليدوي كان بيبني JSON من المرآة ويرفعه من غير مانيفست ولا تحقق.
    val startBackup: (Boolean) -> Unit = { allowPending ->
        busy = true
        scope.launch {
            val uid = state.session.uid
            if (uid == null) {
                busy = false
                note = "مفيش حساب مسجّل — مفيش نسخة"
                return@launch
            }
            val res = withContext(Dispatchers.IO) {
                // **تجديد قبل الرفع اليدوي كمان.** التوكن بيعيش ساعة، والزرار
                // ده بيتداس بعد ما التطبيق يفضل مفتوح ساعات.
                DriveAuth.ensure(ctx)
                val store = PrefsStore(ctx, BackupSyncState.PREFS_NAME)
                val env = BackupRun.Env(
                    appVersion = BuildConfig.VERSION_NAME,
                    projectId = BuildConfig.FB_PROJECT_ID,
                    clinicId = BuildConfig.CLINIC_PATH
                )
                val refresher = BackupRun.TokenRefresher {
                    DriveAuth.invalidate(ctx)
                    DriveAuth.renew(ctx)
                }
                runCatching {
                    BackupRun.once(
                        db = Cloud.db(),
                        store = store,
                        cacheDir = ctx.cacheDir,
                        env = env,
                        tokens = DriveAuth(ctx),
                        refresher = refresher,
                        uid = uid,
                        allowPending = allowPending
                    )
                }.getOrElse { BackupRun.Outcome.Err(it.message ?: "فشل غير متوقع", false) }
            }
            busy = false
            note = when (res) {
                is BackupRun.Outcome.Ok ->
                    "اتعملت نسخة متحققة: " + Fmt.dateTime(java.time.Instant.ofEpochMilli(res.manifest.createdAtEpochMs))
                is BackupRun.Outcome.Err -> "النسخة ماحصلتش: " + res.cause
            }
            rev++
        }
    }

    // الحالة بتتقري من الجهاز، وبتتحدّث بعد أي محاولة أو تجديد.
    var driveRev by remember { mutableStateOf(0) }
    val connected = remember(driveRev) { DriveAuth.connected(ctx) }
    val expired = remember(driveRev) { DriveAuth.expired(ctx) }
    val driveState = remember(driveRev) { DriveAuth.state(ctx) }
    val status = remember(driveRev) { driveStatusLine(ctx) }
    val lastError = remember(driveRev) { DriveAuth.lastError(ctx) }
    // رسالة جوجل الخام: بتتخزن عشان تتقرا زي ما هي (السجل بيشيل الأرقام)،
    // ومابتتعرضش لو كانت أصلاً جوّه سطر الخطأ — عشان ميبقاش نفس الكلام مرتين.
    val lastRaw = remember(driveRev) { DriveAuth.lastErrorRaw(ctx) }

    // الصلاحية بتعيش ساعة والموافقة بتعيش. جوجل بتدّي توكن جديد لنفس الموافقة
    // من غير أي شاشة، فبنجدده هنا كل ما الشاشة تفتح — بدل ما نطلب منه يضغط
    // «إعادة ربط» كل ساعة، وبدل ما الباكب يلاقي التوكن منتهي كل مرة.
    LaunchedEffect(Unit) {
        if (DriveAuth.granted(ctx) && DriveAuth.state(ctx) != DriveAuth.State.CONNECTED) {
            val ok = withContext(Dispatchers.IO) { DriveAuth.renew(ctx) }
            if (ok) driveRev++
        }
    }

    val consent = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        if (activity == null) return@rememberLauncherForActivityResult
        scope.launch {
            val step = DriveAuth.finish(activity, res.data)
            note = when (step) {
                is DriveAuth.Step.Ok -> "درايف متوصل"
                is DriveAuth.Step.Failed -> step.why
                else -> "الربط ماتمّش — درايف لسه مش متوصل"
            }
            busy = false
            rev++
            driveRev++
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val json = BackupPayload.build(state.repo, ZonedDateTime.now(ZoneId.of("Africa/Cairo")).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                    true
                }.getOrDefault(false)
            }
            note = if (ok) "اتصدّرت نسخة على الجهاز" else "التصدير ماحصلش — جرّب تاني"
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
            }
            if (text.isNullOrBlank()) {
                note = "مقدرتش أقرا الملف"
            } else {
                val counts = runCatching { BackupPayload.inspect(text) }.getOrNull()
                if (counts == null) {
                    note = "الملف مش نسخة مفهومة — مفيش أي تغيير في البيانات"
                } else {
                    pendingImport = text
                }
            }
        }
    }

    SettingsCard {
        HeadRow("النسخ الاحتياطي والاسترجاع") {
            Pill(if (connected && !expired) "متوصل" else "مش متوصل",
                if (connected && !expired) p.okWeak else p.warnWeak,
                if (connected && !expired) p.ok else p.warn)
        }
        Line("حالة الربط", status)
        // السبب بيفضل مكتوب تحت الحالة، مش بيختفي مع أول تنقّل: قبل كده كان
        // الفشل بيطلع سطر «10: » من جوجل، وده اللي كان بيخلي الزرار يبان مابيعملش حاجة.
        if (lastError != null && !connected) CardHint("آخر محاولة: $lastError")
        if (lastRaw != null && !connected && !lastError.orEmpty().contains(lastRaw)) {
            CardHint("رد جوجل بالحرف: $lastRaw")
        }
        if (driveState == DriveAuth.State.BLOCKED) {
            CardHint("النسخ على الموبايل (تصدير واستيراد) شغال زي ما هو — الناقص هو الرفع على درايف.")
        }
        note?.let { CardHint(it) }
        if (busy) CardHint("بيتصل بجوجل…")

        // **العدد ظاهر، مش مخبّي.** الدكتور بيسأل «النسخة دي فيها كل حاجة؟» — والجواب
        // الصح إنه يشوف الطابور قبل ما يدوس.
        CardHint(
            if (pendingNow > 0) "فيه $pendingNow عملية لسه مطلعتش للسحابة — مش هتدخل في النسخة"
            else "كل حاجة مطلعة للسحابة ✓"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn(if (connected) "إعادة ربط درايف" else "اربط درايف", enabled = !busy) {
                if (activity == null) {
                    note = "مش قادر أفتح شاشة الموافقة من هنا"
                } else {
                    busy = true
                    scope.launch {
                        when (val st = DriveAuth.request(activity)) {
                            is DriveAuth.Step.Ok -> { note = "درايف متوصل"; busy = false; rev++; driveRev++ }
                            is DriveAuth.Step.NeedsConsent -> consent.launch(
                                IntentSenderRequest.Builder(st.intent.intentSender).build()
                            )
                            is DriveAuth.Step.Failed -> { note = st.why; busy = false; driveRev++ }
                        }
                    }
                }
            }
            GhostBtn("نسخة دلوقتي", enabled = !busy && connected && !expired) {
                if (pendingNow > 0) {
                    // **مفيش نسخة قبل قرار صريح.** الطابور فيه حاجات مش على السيرفر،
                    // والنسخة دي مش هتشيلها. الدكتور بيختار: يستنى، أو يوافق.
                    askPending = true
                } else {
                    startBackup(false)
                }
            }
        }

        BackupActionsRow(
            restoreLabel = if (showList) "إخفاء النسخ" else "استرجاع نسخة",
            restoreEnabled = !busy && connected && !expired,
            onRestore = {
                showList = !showList
                if (showList && files == null) {
                    busy = true
                    scope.launch {
                        val loaded = withContext(Dispatchers.IO) {
                            val drive = DriveBackup(DriveAuth(ctx), ctx)
                            when (val r = drive.restorable()) {
                                is DriveBackup.Result.Ok -> r.value.map { f ->
                                    val json = when (val d = drive.download(f.id)) {
                                        is DriveBackup.Result.Ok -> d.value
                                        is DriveBackup.Result.Err -> null
                                    }
                                    Restorable(
                                        id = f.id,
                                        name = f.name,
                                        size = f.size,
                                        modifiedTime = f.modifiedTime,
                                        records = json?.let { runCatching { BackupPayload.inspect(it) }.getOrNull() },
                                        json = json,
                                        // **الملف اللي فيه مانيفست ومش مطابق مايتعرضش كنسخة تتحقق.**
                                        // النسخة القديمة (من غير مانيفست) لسه بتتعرض وتشتغل —
                                        // دي ملفات الصفحة والنسخ اللي قبل العقد.
                                        verified = json?.let { j ->
                                            runCatching { JSONObject(BackupEnvelope.unwrap(j)) }
                                                .getOrNull()?.let { root ->
                                                    if (root.has("manifest")) {
                                                        BackupVerify.check(j) is BackupVerify.Check.Ok
                                                    } else {
                                                        null
                                                    }
                                                }
                                        }
                                    )
                                }
                                is DriveBackup.Result.Err -> null
                            }
                        }
                        busy = false
                        if (loaded == null) {
                            note = "مقدرتش أجيب النسخ من درايف"
                        } else {
                            files = loaded
                            if (loaded.isEmpty()) note = "مفيش نسخ على درايف لسه"
                        }
                    }
                }
            },
            onExport = { exportLauncher.launch("clinic-backup-now.json") },
            onImport = { importLauncher.launch(arrayOf("application/json")) }
        )

        if (showList) {
            val list = files
            when {
                list == null -> CardHint("بنجيب النسخ…")
                list.isEmpty() -> CardHint("مفيش نسخ على درايف لسه.")
                else -> list.forEach { f ->
                    RowDivider()
                    val empty = (f.records?.values?.sum() ?: 0) == 0
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            // اسم ملف النسخة فيه الساعة 24 («clinic-backup-2026122718.json»)
                            // فمابيتعرضش للدكتور. اللي بيتعرض وقت النسخة نفسه بـ ص/م.
                            Text(
                                Fmt.stamp(f.modifiedTime).ifBlank { "نسخة على درايف" },
                                style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text)
                            )
                            CardHint(
                                (f.size / 1024).toString() + " ك.ب · " +
                                    if (empty) "فاضية" else recordLine(f.records ?: emptyMap()) +
                                    when (f.verified) {
                                        true -> " · متحققة ✓"
                                        false -> " · مش متحققة — مش هتترجع"
                                        null -> ""
                                    }
                            )
                        }
                        if (!empty && f.json != null && f.verified != false) {
                            GhostBtn("استرجاع") { pending = f }
                        }
                    }
                }
            }
        }

        if (preRestore != null) {
            GhostBtn("رجوع للوضع قبل الاستعادة") {
                val json = preRestore
                if (json != null) {
                    val report = BackupRestore.apply(state.repo, json)
                    note = report.summary()
                    preRestore = null
                    state.bumpRevision()
                }
            }
        }

    }

    if (askPending) {
        GlassAlertDialog(
            onDismissRequest = { askPending = false },
            title = { Text("فيه عمليات لسه مطلعتش") },
            text = {
                // **مفيش مقاس مكتوب بالإيد** (S38): العمود من غير `spacedBy`،
                // والمسافة من نفس تنسيق النص اللي فوقه.
                Column {
                    Text(
                        "فيه $pendingNow عملية اتكتبت على التليفون ولسه ماطلعتش للسحابة. " +
                            "النسخة بتاخد اللي على السيرفر بس — الحاجات دي مش هتكون فيها، " +
                            "ولو التليفون ضاع هتضيع."
                    )
                    Text(
                        "الأحسن تستنى لحد ما النت يرجع والطابور يفضى.",
                        style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    askPending = false
                    startBackup(true)
                }) { Text("خد النسخة زي ما هي") }
            },
            dismissButton = {
                TextButton(onClick = { askPending = false }) { Text("استنى") }
            }
        )
    }

    val target = pending
    if (target != null) {
        val counts = target.records ?: emptyMap()
        // **التغييرات قبل أي كتابة.** الخطة بتتحسب من الملف نفسه ومن اللي عند الدكتور
        // دلوقتي: كام هيتضاف، وكام موجود وسايبه، وفين فروق في الفلوس بتسمّى بمسارها.
        val plan = remember(target.id) { RestorePlan.of(state.repo, target.json.orEmpty()) }
        GlassAlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("استرجاع نسخة " + Fmt.stamp(target.modifiedTime).ifBlank { "من درايف" }) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("هيتم استرجاع: " + recordLine(counts))
                    plan?.let {
                        Text(
                            it.line(),
                            style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text)
                        )
                    }
                    // الجملة القديمة («الزيارات مش هترجع من النسخة دي») كانت شرط SPEC 776
                    // **لحد** ما الحمولة تبقى إصدار 2 وفيه بنود كل زيارة. الشرط ده اتحقق،
                    // والاسترجاع بقى بيضيف اللي في النسخة ومايمسحش حاجة — فالجملة القديمة
                    // بقت تخوّف الدكتور من غير سبب. اللي مكتوب دلوقتي هو اللي بيحصل: كل سجل
                    // بيتكتب بالـid، والموجود بيتخطى، ومفيش أي مسح في `BackupRestore`.
                    Text(
                        "اللي في النسخة بيتضاف عندك، واللي موجود بالفعل بيتخطى. مفيش حاجة بتتمسح.",
                        style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text)
                    )
                    Text("الحسابات والصلاحيات مش بتتلمس.")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val json = target.json
                    pending = null
                    if (json == null) {
                        note = "الملف مش مقروء — مفيش أي تغيير"
                        return@TextButton
                    }
                    // **نسخة متحققة من الوضع الحالي قبل أي كتابة.**
                    //
                    // النسخة اللي في الذاكرة كانت بتتبني من المرآة وبتموت مع العملية —
                    // يعني الاسترجاع بيبدأ والتليفون مالوش نسخة على درايف للوضع اللي
                    // كان عليه. دلوقتي لو النسخة دي ماتعملتش، الاسترجاع مايبدأش.
                    busy = true
                    scope.launch {
                        val uid = state.session.uid
                        val gate = if (uid == null) {
                            BackupRun.Outcome.Err("مفيش حساب مسجّل", false)
                        } else {
                            withContext(Dispatchers.IO) {
                                DriveAuth.ensure(ctx)
                                val store = PrefsStore(ctx, BackupSyncState.PREFS_NAME)
                                val env = BackupRun.Env(
                                    appVersion = BuildConfig.VERSION_NAME,
                                    projectId = BuildConfig.FB_PROJECT_ID,
                                    clinicId = BuildConfig.CLINIC_PATH
                                )
                                val refresher = BackupRun.TokenRefresher {
                                    DriveAuth.invalidate(ctx)
                                    DriveAuth.renew(ctx)
                                }
                                runCatching {
                                    BackupRun.once(
                                        db = Cloud.db(),
                                        store = store,
                                        cacheDir = ctx.cacheDir,
                                        env = env,
                                        tokens = DriveAuth(ctx),
                                        refresher = refresher,
                                        uid = uid
                                    )
                                }.getOrElse { BackupRun.Outcome.Err(it.message ?: "فشل غير متوقع", false) }
                            }
                        }
                        busy = false
                        if (gate !is BackupRun.Outcome.Ok) {
                            note = "مفيش استرجاع: لازم نسخة متحققة من الوضع الحالي الأول — " +
                                (gate as BackupRun.Outcome.Err).cause +
                                "\n" + BackupRun.lastSyncLine(PrefsStore(ctx, BackupSyncState.PREFS_NAME))
                            return@launch
                        }
                        preRestore = BackupPayload.build(
                            state.repo,
                            ZonedDateTime.now(ZoneId.of("Africa/Cairo")).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                        )
                        val report = BackupRestore.apply(state.repo, json, PrefsStore(ctx, RestoreProgress.PREFS_NAME))
                        var msg = report.summary()
                        // **«مفيش استرجاع» لازم يبقى معاها النسخة اللي قبلها.**
                        // الملف اللي مش متحقق مابيلمسش حاجة، والدكتور لازم يعرف على
                        // طول آخر نسخة متحققة عنده عشان يرجع لها.
                        if (report.error != null) {
                            msg += "\n" + BackupRun.lastSyncLine(PrefsStore(ctx, BackupSyncState.PREFS_NAME))
                        } else {
                            // التعديل على الموجود: مفيش مسح، ومفيش كتابة فوق أحدث،
                            // والكتابة بشرط الوقت اللي اتقرا من السيرفر.
                            RestoreMerge.of(state.repo, json, gate.docs, PrefsStore(ctx, RestoreProgress.PREFS_NAME), RestoreProgress.keyOf(json))
                                ?.let { msg += "\n" + it.line() }
                            // **المرآة بتتحدّث من السيرفر بعد الاسترجاع.** الكتابة
                            // بتحصل في السحابة، والشاشات بتقرا من المرآة — من غير
                            // القراية دي الدكتور بيسيب الشاشة ويرجع يلاقي نفس الأرقام
                            // القديمة ويحسب إن الاسترجاع ماحصلش.
                            (state.repo as? FirestoreRepo)?.loadAll { _, _ -> state.bumpRevision() }
                        }
                        RestoreProgress.resumeLine(PrefsStore(ctx, RestoreProgress.PREFS_NAME), RestoreProgress.keyOf(json))?.let { msg += "\n" + it }
                        if (!SettingsStore.syncEnabled(ctx, state.session.uid)) {
                            msg += "\nالاسترجاع حصل على الجهاز ده، والمزامنة موقوفة، فالصفحة مش هتشوفه لحد ما تشغّلها"
                        }
                        note = msg
                        state.bumpRevision()
                    }
                }) { Text("استرجع") }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("إلغاء") } }
        )
    }

    val imported = pendingImport
    if (imported != null) {
        val counts = runCatching { BackupPayload.inspect(imported) }.getOrNull() ?: emptyMap()
        GlassAlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("استيراد نسخة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("هيتم استرجاع: " + recordLine(counts))
                    // نفس جملة الاسترجاع من درايف: إضافة وتخطي، ومفيش مسح.
                    Text(
                        "اللي في النسخة بيتضاف عندك، واللي موجود بالفعل بيتخطى. مفيش حاجة بتتمسح.",
                        style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingImport = null
                    preRestore = BackupPayload.build(
                        state.repo,
                        ZonedDateTime.now(ZoneId.of("Africa/Cairo")).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                    )
                    val report = BackupRestore.apply(state.repo, imported, PrefsStore(ctx, RestoreProgress.PREFS_NAME))
                    note = report.summary()
                    state.bumpRevision()
                }) { Text("استرجع") }
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text("إلغاء") } }
        )
    }
}

private data class Restorable(
    val id: String,
    val name: String,
    val size: Long,
    val modifiedTime: String,
    val records: Map<String, Int>?,
    val json: String?,
    /** `true` متحققة · `false` فيها مانيفست ومش مطابقة · `null` نسخة قديمة من غير مانيفست. */
    val verified: Boolean? = null
)

/** «حالة الربط» بكلام الشاشة — والحالة اللي مش من عند الدكتور بتقولها بصراحة. */
private fun driveStatusLine(ctx: Context): String = when (DriveAuth.state(ctx)) {
    DriveAuth.State.CONNECTED -> "متوصل"
    DriveAuth.State.EXPIRED -> "متوصل قبل كده — الصلاحية انتهت وبتتجدد لوحدها"
    DriveAuth.State.BLOCKED -> "مش متاح في النسخة دي — إعداد جوجل للتطبيق ناقص"
    DriveAuth.State.NOT_CONNECTED -> "مش متوصل"
}

/** «12 مريض، 40 حجز، 60 دفعة» — نفس شكل الملخص اللي في المواصفة. */
private fun recordLine(counts: Map<String, Int>): String {
    val labels = listOf(
        "patients" to "مريض",
        "drugs" to "دوا",
        "services" to "خدمة",
        "payments" to "دفعة",
        "visits" to "زيارة",
        "followups" to "متابعة",
        "discounts" to "خصم",
        "expenses" to "مصروف",
        "stores" to "استور",
        "storePays" to "دفعة استور",
        "bookings" to "حجز",
        "prescriptions" to "روشتة",
        "supplies" to "مستلزم"
    )
    val parts = labels.mapNotNull { (key, label) ->
        val n = counts[key] ?: 0
        if (n > 0) "$n $label" else null
    }
    return if (parts.isEmpty()) "مفيش سجلات" else parts.joinToString("، ")
}

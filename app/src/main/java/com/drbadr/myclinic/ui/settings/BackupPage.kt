package com.drbadr.myclinic.ui.settings

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.drbadr.myclinic.core.BackupFile
import com.drbadr.myclinic.core.BackupPayload
import com.drbadr.myclinic.core.BackupRestore
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.DriveAuth
import com.drbadr.myclinic.core.DriveBackup
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.SettingsStore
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
 * «النسخ الاحتياطي والاسترجاع» — SPEC §7، بكارت واحد جوه الإعدادات.
 *
 * اللي الكارت بيعمله بالنص من المواصفة:
 *   - حالة الربط بتبان («مش متوصل» / «متوصل» / «الصلاحية انتهت») وجنبها زرار الربط.
 *   - «نسخة دلوقتي» بترفع ملف بنفس اسم الصفحة `clinic-backup-YYYYMMDDHH.json`.
 *   - الاسترجاع بيعرض **آخر 3 نسخ** بس، كل واحدة بتاريخها وحجمها وعدد سجلاتها،
 *     والنسخة الفاضية بتظهر «فاضية» ومابتترجعش.
 *   - قبل أي كتابة: ملخص «هيتم استرجاع: …»، والجملة بالحرف «الزيارات مش هترجع من
 *     النسخة دي، الخدمات مش متسجلة فيها»، وعدد الزيارات اللي هتتخطى، وبعدها موافقة.
 *   - بعد الاسترجاع: «رجوع للوضع قبل الاستعادة» من نسخة بتتعمل قبل الكتابة.
 *   - لو المزامنة موقوفة: «الاسترجاع حصل على الجهاز ده، والمزامنة موقوفة، فالصفحة مش
 *     هتشوفه لحد ما تشغّلها».
 *   - تصدير واستيراد يدوي بنفس الصيغة.
 */
@Composable
fun BackupCard(state: AppState) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    val activity = ctx as? FragmentActivity
    val scope = rememberCoroutineScope()
    // دفاع تاني جوه الكارت: الاسترجاع والاستيراد بيكتبوا بيانات، والتصدير بيطلّع نسخة كاملة
    // من العيادة على الجهاز — التلاتة للمدير بس، حتى لو الكارت اتعرض لحد تاني في يوم.
    val isAdmin = (state.identity as? IdentityState.Ready)?.role == Role.ADMIN

    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    var files by remember { mutableStateOf<List<Restorable>?>(null) }
    var showList by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<Restorable?>(null) }
    var pendingImport by remember { mutableStateOf<String?>(null) }
    var preRestore by remember { mutableStateOf<String?>(null) }
    var restoreRun by remember { mutableStateOf<String?>(null) }
    var rev by remember { mutableStateOf(0) }

    val connected = DriveAuth.connected(ctx)
    val expired = DriveAuth.expired(ctx)
    val status = when {
        expired -> "صلاحية درايف انتهت، اضغط لإعادة الربط"
        connected -> "متوصل"
        else -> "مش متوصل"
    }

    val consent = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        if (activity == null) return@rememberLauncherForActivityResult
        scope.launch {
            val step = DriveAuth.finish(activity, res.data)
            note = when (step) {
                is DriveAuth.Step.Ok -> "درايف متوصل — النسخة بترفع لوحدها كل 12 ساعة"
                is DriveAuth.Step.Failed -> step.why
                else -> "الربط ماتمّش — درايف لسه مش متوصل"
            }
            busy = false
            rev++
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
        CardHint("درايف كل 12 ساعة · آخر 15 نسخة · الاسترجاع بيعرض آخر 3.")
        Line("حالة الربط", status)
        note?.let { CardHint(it) }
        if (busy) CardHint("بيتصل بجوجل…")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn(if (connected) "إعادة ربط درايف" else "اربط درايف", enabled = !busy) {
                if (activity == null) {
                    note = "مش قادر أفتح شاشة الموافقة من هنا"
                } else {
                    busy = true
                    scope.launch {
                        when (val st = DriveAuth.request(activity)) {
                            is DriveAuth.Step.Ok -> { note = "درايف متوصل"; busy = false; rev++ }
                            is DriveAuth.Step.NeedsConsent -> consent.launch(
                                IntentSenderRequest.Builder(st.intent.intentSender).build()
                            )
                            is DriveAuth.Step.Failed -> { note = st.why; busy = false }
                        }
                    }
                }
            }
            GhostBtn("نسخة دلوقتي", enabled = !busy && connected && !expired) {
                busy = true
                scope.launch {
                    val stamp = ZonedDateTime.now(ZoneId.of("Africa/Cairo"))
                        .format(DateTimeFormatter.ofPattern("yyyyMMddHH"))
                    val json = BackupPayload.build(
                        state.repo,
                        ZonedDateTime.now(ZoneId.of("Africa/Cairo")).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                    )
                    val res = withContext(Dispatchers.IO) {
                        DriveBackup(DriveAuth(ctx)).backupNow(json, "clinic-backup-$stamp.json")
                    }
                    busy = false
                    note = when (res) {
                        is DriveBackup.Result.Ok<BackupFile> -> "اتعملت نسخة: " + res.value.name
                        is DriveBackup.Result.Err -> "النسخة ماحصلتش: " + res.cause
                    }
                    rev++
                }
            }
        }

        if (isAdmin) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn(if (showList) "إخفاء النسخ" else "استرجاع نسخة", enabled = !busy && connected && !expired) {
                showList = !showList
                if (showList && files == null) {
                    busy = true
                    scope.launch {
                        val loaded = withContext(Dispatchers.IO) {
                            val drive = DriveBackup(DriveAuth(ctx))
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
                                        json = json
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
            }
            GhostBtn("تصدير نسخة (JSON)") {
                exportLauncher.launch("clinic-backup-now.json")
            }
            GhostBtn("استيراد نسخة") { importLauncher.launch(arrayOf("application/json")) }
        }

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
                            Text(
                                f.name,
                                style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text)
                            )
                            CardHint(
                                f.modifiedTime.take(16).replace("T", " ") + " · " +
                                    (f.size / 1024) + " ك.ب · " +
                                    if (empty) "فاضية" else recordLine(f.records ?: emptyMap())
                            )
                        }
                        if (!empty && f.json != null) {
                            GhostBtn("استرجاع") { pending = f }
                        }
                    }
                }
            }
        }

        if (restoreRun != null) {
            // الرجوع بيمسح اللي الاستعادة دي ضافته بالبصمة بتاعتها — مش بيعيد تطبيق نسخة،
            // لأن التطبيق بيضيف بس ومابيستبدلش، فإعادة التطبيق مكانت بتمسح حاجة.
            GhostBtn("امسح اللي الاستعادة دي ضافته") {
                val run = restoreRun
                if (run != null) {
                    val report = BackupRestore.undo(state.repo, run)
                    note = report.summary()
                    restoreRun = null
                    preRestore = null
                    state.bumpRevision()
                }
            }
        }

        CardHint("النسخة فيها المرضى والحجوزات والزيارات والمدفوعات والمصروفات والمستلزمات والروشتات — ومفيش فيها المستخدمين ولا الصلاحيات.")
    }

    val target = pending
    if (target != null) {
        val counts = target.records ?: emptyMap()
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("استرجاع " + target.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("هيضيف من النسخة دي: " + recordLine(counts))
                    Text("اللي موجود على الجهاز مش هيتلمس — الاسترجاع بيضيف بس، ومابيستبدلش.")
                    Text("أي دفعة تدخل من هنا بتتسجل باسم «استرجاع» عشان تبان إنها مش دفعة اتاخدت في العيادة.")
                    Text(
                        "الزيارات مش هترجع من النسخة دي، الخدمات مش متسجلة فيها",
                        style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.danger)
                    )
                    Text("هتتخطى " + (counts["visits"] ?: 0) + " زيارة، ومفيش زيارة ناقصة هتتكتب.")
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
                    // نسخة قبل الكتابة: بيها بس نقدر نرجع للوضع اللي كان.
                    preRestore = BackupPayload.build(
                        state.repo,
                        ZonedDateTime.now(ZoneId.of("Africa/Cairo")).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                    )
                    val run = BackupRestore.newRunId()
                    restoreRun = run
                    val report = BackupRestore.apply(state.repo, json, run)
                    var msg = report.summary()
                    if (!SettingsStore.syncEnabled(ctx, state.session.uid)) {
                        msg += "\nالاسترجاع حصل على الجهاز ده، والمزامنة موقوفة، فالصفحة مش هتشوفه لحد ما تشغّلها"
                    }
                    note = msg
                    state.bumpRevision()
                }) { Text("استرجع") }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("إلغاء") } }
        )
    }

    val imported = pendingImport
    if (imported != null) {
        val counts = runCatching { BackupPayload.inspect(imported) }.getOrNull() ?: emptyMap()
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("استيراد نسخة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("هيضيف من النسخة دي: " + recordLine(counts))
                    Text("اللي موجود على الجهاز مش هيتلمس — الاسترجاع بيضيف بس، ومابيستبدلش.")
                    Text("أي دفعة تدخل من هنا بتتسجل باسم «استرجاع» عشان تبان إنها مش دفعة اتاخدت في العيادة.")
                    Text(
                        "الزيارات مش هترجع من النسخة دي، الخدمات مش متسجلة فيها",
                        style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.danger)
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
                    val run = BackupRestore.newRunId()
                    restoreRun = run
                    val report = BackupRestore.apply(state.repo, imported, run)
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
    val json: String?
)

/** «12 مريض، 40 حجز، 60 دفعة» — نفس شكل الملخص اللي في المواصفة. */
private fun recordLine(counts: Map<String, Int>): String {
    val labels = listOf(
        "patients" to "مريض",
        "payments" to "دفعة",
        "visits" to "زيارة",
        "followups" to "متابعة"
    )
    val parts = labels.mapNotNull { (key, label) ->
        val n = counts[key] ?: 0
        if (n > 0) "$n $label" else null
    }
    return if (parts.isEmpty()) "مفيش سجلات" else parts.joinToString("، ")
}

package com.drbadr.myclinic.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.CloudMigrateProbes
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.MigrateExport
import com.drbadr.myclinic.core.MigrateGate
import com.drbadr.myclinic.core.MigrateHandoff
import com.drbadr.myclinic.core.MigrateReport
import com.drbadr.myclinic.core.MigrateRow
import com.drbadr.myclinic.core.MigrateStatus
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.skins.LocalShapes
import com.drbadr.myclinic.ui.settings.GhostBtn
import com.drbadr.myclinic.ui.settings.PrimaryBtn
import kotlinx.coroutines.launch

/**
 * شاشة «انقل للتطبيق الجديد» — بوابة في التطبيق القديم، **مش صفحة معلومات**.
 *
 * الشغل كله في [MigrateGate] (الفحوصات والمهلة) و[MigrateFreeze] (التجميد والتصدير).
 * اللي هنا بيعرض النتيجة بس وبيسمح بمحاولة تانية. **مفيش زرار خروج من الحساب ولا
 * مسح بيانات على الشاشة دي**، ومقصود: أسوأ حاجة تحصل إنها تقول «مش آمن» وتسيب كل
 * حاجة زي ما هي. مسح كاش أو خروج هنا معناه إن آخر نسخة من الطابور تروح.
 *
 * الشكل: نفس ليكود التطبيق — لوح زجاجي (`FrostedPanel`) فوق سحابة خفيفة، مش صفحة
 * بيضا (نفس قرار شاشة «اعمل باسورد جديد» ١/١).
 */
@Composable
fun MigrateGateScreen(state: AppState) {
    val p = LocalPalette.current
    // المقاسات من كتالوج الثيم (S38): مفيش رقم dp مكتوب بالإيد في الشاشة.
    val shapes = LocalShapes.current
    val ctx = LocalContext.current
    val uid = state.session.uid
    val dark = p.bg.luminance() < 0.35f
    val admin = (state.identity as? IdentityState.Ready)?.role == Role.ADMIN

    var report by remember { mutableStateOf(MigrateReport(MigrateGate.rows())) }
    var running by remember { mutableStateOf(true) }
    var attempt by remember { mutableStateOf(0) }
    var note by remember { mutableStateOf<String?>(null) }
    // التحقق الكامل بيقرا العيادة كلها — بنقول هو واقف على أنهي مجموعة.
    var progress by remember { mutableStateOf<String?>(null) }
    // «اتنقل»: العلامة اللي بتقفل الكتابة على الجهاز ده (قاعدة المفتاح الواحد).
    var marked by remember { mutableStateOf(MigrateHandoff.moved(ctx)) }
    var markNote by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    // الفحص بيبدأ لوحده عند الفتح، وبيعيد من الأول مع كل «جرّب تاني».
    LaunchedEffect(attempt, uid) {
        running = true
        note = null
        progress = null
        report = MigrateGate.run(
            probes = CloudMigrateProbes(ctx, uid, onProgress = { progress = it }),
            onStep = { report = it }
        )
        running = false
    }

    // الرجوع بيقفل الشاشة ويرجّع الشغل — مش بيخرج من التطبيق ولا بيمسح حاجة.
    androidx.activity.compose.BackHandler(enabled = true) { state.closeMigrateGate() }

    Box(
        Modifier.fillMaxSize().background(p.bg)
            // بتبلع الدوس: الشاشة دي فوق التطبيق، واللي تحتها ممنوع يتلمس.
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.fillMaxSize()
                .background(p.text.copy(alpha = if (dark) 0.32f else 0.14f))
        )
        FrostedPanel(
            Modifier.fillMaxWidth().padding(horizontal = shapes.bodySide)
        ) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = shapes.bodySide, vertical = shapes.cardPadding)
            ) {
                Text(
                    "انقل للتطبيق الجديد",
                    style = TextStyle(fontSize = TS.pageTitle, fontWeight = FontWeight.Bold, color = p.text)
                )
                Spacer(Modifier.height(shapes.bodyGap / 2))
                Text(
                    "التطبيق الجديد بيتثبّت جنب القديم. الشاشة دي بتتأكد إن كل حاجة على " +
                        "السيرفر قبل ما تمسح القديم — واللي على التليفون بس هو اللي بيضيع.",
                    style = TextStyle(fontSize = TS.secondary, color = p.muted)
                )
                Spacer(Modifier.height(shapes.bodyGap))

                report.rows.forEach { row ->
                    GateRow(row, progress)
                    Spacer(Modifier.height(shapes.bodyGap / 2))
                }

                Spacer(Modifier.height(shapes.bodyGap / 4))
                Verdict(report, running)
                Spacer(Modifier.height(shapes.bodyGap))

                // **الخطوة اللي بعد الأخضر.** الزرار ده مابيظهرش غير لما كل الفحوصات
                // تبقى خضرا، و`MigrateHandoff.mark` بترفض تتنفّذ لو `verified` مش true —
                // يعني مفيش مسار بيقفل القديم قبل ما التحقق يعدّي.
                if (report.green && !running) {
                    PrimaryBtn(
                        if (marked) "الجهاز اتنقل ✓" else "اتنقلت — اقفل القديم",
                        enabled = !marked
                    ) {
                        scope.launch {
                            val r = MigrateHandoff.mark(ctx, uid, verified = report.green)
                            marked = r.local
                            markNote = when {
                                r.local && r.server ->
                                    "العلامة على التليفون وعلى السيرفر، وتوكن الإشعارات اتلغى. " +
                                        "القديم بقى للقراءة بس — امسحه بعد ما تتطمن على الجديد."
                                r.local ->
                                    "العلامة على التليفون، والسيرفر مااتأكدش. القديم بقى للقراءة بس."
                                else -> "مقدرتش أحط العلامة — جرّب تاني."
                            }
                        }
                    }
                    markNote?.let {
                        Spacer(Modifier.height(shapes.bodyGap / 2))
                        Text(it, style = TextStyle(fontSize = TS.meta, color = p.muted))
                    }
                    Spacer(Modifier.height(shapes.bodyGap))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    PrimaryBtn("جرّب تاني", enabled = !running) { attempt++ }
                    Spacer(Modifier.width(shapes.bodyGap / 2))
                    GhostBtn("رجوع") { state.closeMigrateGate() }
                }

                // **آخر باب للمدير**: لو حد مش قادر يسجّل دخول، العناصر لازم تطلع من
                // الجهاز ده بصورتها قبل أي مسح. الزرار للمدير بس — النص فيه أسماء
                // مرضى ومبالغ.
                if (admin && !running && !report.green) {
                    Spacer(Modifier.height(shapes.bodyGap / 2))
                    GhostBtn("صدّر العناصر كنص") {
                        note = export(ctx, uid)
                    }
                }
                note?.let {
                    Spacer(Modifier.height(shapes.bodyGap / 2))
                    Text(it, style = TextStyle(fontSize = TS.meta, color = p.primaryDark))
                }

                Spacer(Modifier.height(shapes.bodyGap))
                Text(
                    "الشاشة دي بتجمّد التطبيق وهي مفتوحة: مفيش إدخال جديد، والخدمة " +
                        "والمهام المجدولة واقفة. طابور الرفع بيفضل شغال.",
                    style = TextStyle(fontSize = TS.meta, color = p.muted)
                )
            }
        }
    }
}

/** صف فحص واحد: علامة الحالة + اسمه + سبب النتيجة. */
@Composable
private fun GateRow(row: MigrateRow, progress: String? = null) {
    val p = LocalPalette.current
    val shapes = LocalShapes.current
    val color: Color = when (row.status) {
        MigrateStatus.GREEN -> p.ok
        MigrateStatus.RED -> p.danger
        MigrateStatus.RUNNING -> p.primary
        else -> p.muted
    }
    // الحروف اللي بتترسم على كل جهاز: ✓ مستخدمة في التطبيق أصلاً، و× من الخط الأساسي.
    val mark = when (row.status) {
        MigrateStatus.GREEN -> "✓"
        MigrateStatus.RED -> "×"
        MigrateStatus.RUNNING -> "…"
        MigrateStatus.SKIPPED -> "–"
        MigrateStatus.WAITING -> "•"
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            Modifier.size(shapes.barItem).clip(CircleShape).background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(mark, style = TextStyle(fontSize = TS.secondary, fontWeight = FontWeight.Bold, color = color))
        }
        Spacer(Modifier.width(shapes.bodyGap / 2))
        Column(Modifier.weight(1f)) {
            Text(
                row.check.title,
                style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.SemiBold, color = p.text)
            )
            // الصف الشغال بيقول هو واقف على إيه (القراية الكاملة بتاخد وقت).
            val line = if (row.status == MigrateStatus.RUNNING && progress != null) progress else row.detail
            if (line.isNotBlank()) {
                Spacer(Modifier.height(shapes.borderWidth * 2))
                Text(line, style = TextStyle(fontSize = TS.meta, color = p.muted))
            }
        }
    }
}

/** الحكم النهائي: أخضر يعني آمن تنقل، وأحمر يعني لأ — والسبب مكتوب. */
@Composable
private fun Verdict(report: MigrateReport, running: Boolean) {
    val p = LocalPalette.current
    val shapes = LocalShapes.current
    val red = report.firstRed
    val (title, body) = when {
        running -> "بيفحص…" to "سبعة فحوصات بالترتيب. الطابور بيفضل شغال وهي بتفحص."
        report.green -> "تمام — مفيش حاجة هتضيع" to
            "افتح التطبيق الجديد، ادخل بنفس الحساب، واتطمن على بياناتك. بعدها امسح القديم."
        report.timedOut -> "مش آمن تنقل دلوقتي" to
            "الفحص عدّى ٦٠ ثانية من غير ما يخلص. مفيش حاجة اتمسحت ومفيش خروج — جرّب تاني لما النت يستقر."
        red != null -> "مش آمن تنقل دلوقتي" to red.detail
        else -> "مش آمن تنقل دلوقتي" to "الفحص ماخلصش — جرّب تاني."
    }
    val bg = when {
        running -> p.surface2
        report.green -> p.okWeak
        else -> p.dangerWeak
    }
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(shapes.button)).background(bg).padding(shapes.bodyGap)
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(
                title,
                style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text)
            )
            Spacer(Modifier.height(shapes.bodyGap / 4))
            Text(body, style = TextStyle(fontSize = TS.secondary, color = p.text))
        }
    }
}

/**
 * تصدير العناصر: بينسخ النص ويفتح مشاركة. الاتنين — النسخ بيفضل شغال لو مفيش تطبيق
 * بيستقبل المشاركة، والمشاركة أسرع لو فيه واتساب.
 */
private fun export(ctx: Context, uid: String?): String {
    val text = MigrateExport.text(ctx, uid)
    val copied = runCatching {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("طابور النقل", text))
        cm != null
    }.getOrDefault(false)
    runCatching {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        ctx.startActivity(
            Intent.createChooser(send, "ابعت نسخة الطابور").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
    return if (copied) "اتنسخ — الصقه في واتساب أو في ملف" else "مقدرتش أنسخه — جرّب تاني"
}

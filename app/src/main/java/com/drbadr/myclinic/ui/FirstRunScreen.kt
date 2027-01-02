package com.drbadr.myclinic.ui

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.drbadr.myclinic.core.DriveAuth
import com.drbadr.myclinic.core.FirstRunEvidence
import com.drbadr.myclinic.core.FirstRunPlan
import com.drbadr.myclinic.core.FirstRunStep
import com.drbadr.myclinic.core.FirstRunStore
import com.drbadr.myclinic.core.FirstRunSystem
import com.drbadr.myclinic.core.NotifyAsk
import com.drbadr.myclinic.core.PushProbe
import com.drbadr.myclinic.core.StepStatus
import com.drbadr.myclinic.ui.skins.LocalShapes
import com.drbadr.myclinic.ui.skins.skinClickable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * **شاشة «أول مرة»** — الدكتور ٢ يناير ٢٠٢٧: «أول ما التطبيق يفتح يطلب ده»، خطوة
 * خطوة وبالترتيب: إذن الإشعارات ← مش مكتومة ← البطارية ← القيود في الخلفية ←
 * التشغيل التلقائي ← وبعدهم القفل ودرايف والثيم.
 *
 * **وكل خطوة بتتأكد بنفسها.** الشاشة مابتقولش «تم» لأن الدكتور داس؛ بتقولها لما ترجع
 * تقرا الحقيقة من النظام ([FirstRunSystem]) وتلاقيها اتفتحت فعلًا. الرجوع من أي
 * شاشة نظام بيعيد القراءة (`ON_RESUME`)، والقراءة اللي لسه مقفولة بتتقال بالحرف:
 * «لسه مش متظبّط» + إيه اللي مش هيشتغل. واللي مفيش طريقة نتأكد منه (التشغيل
 * التلقائي) بيقول «مش متأكد» مش «تم».
 *
 * التصميم زجاج التطبيق نفسه (`FrostedPanel` + لوحة الثيم + `TS` + `LocalShapes`)،
 * مش شاشة إعدادات عادية.
 */
/**
 * مهلة اختبار التوصيل: دقيقتين زي ما الدكتور قال، وعليها هامش صغير عشان آخر قراية
 * تلحق تتنفّذ قبل ما الشاشة تحكم.
 */
private const val PROBE_WAIT_MS = 130_000L

@Composable
fun FirstRunScreen(state: AppState) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    val activity = ctx as? FragmentActivity
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val shapes = LocalShapes.current

    var rev by remember { mutableStateOf(0) }
    var note by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    // الخطوة اللي شاشة نظام اتفتحت لها — بيتأكد منها أول ما الدكتور يرجع.
    var awaiting by remember { mutableStateOf<FirstRunStep?>(null) }
    // اختبار التوصيل: حالته بتتقري من [PushProbe] — الشاشة مش بتحتفظ بنسخة. 

    fun freshEvidence(): FirstRunEvidence =
        FirstRunSystem.evidence(ctx, lockOn = state.bioMode != null)

    fun verify(step: FirstRunStep) {
        val now = freshEvidence()
        note = when (FirstRunPlan.status(step, now, FirstRunStore.skipped(ctx, step))) {
            StepStatus.DONE -> "تم: ${step.title}"
            StepStatus.UNKNOWN -> "مش قادر أتأكد من جوه التطبيق — بص على الشاشة اللي فتحت بنفسك."
            StepStatus.UNAVAILABLE -> "الخطوة دي مش موجودة على الجهاز ده."
            else -> "لسه مش متظبّط — ${FirstRunPlan.consequence(step)}"
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                rev++
                awaiting?.let { step ->
                    awaiting = null
                    verify(step)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val ev = remember(rev, state.revision, state.bioMode, state.themeMode) { freshEvidence() }
    val skipped: (FirstRunStep) -> Boolean = { step -> FirstRunStore.skipped(ctx, step) }
    val statuses = FirstRunPlan.statuses(ev, skipped)
    val missing = FirstRunPlan.missing(ev, skipped)

    /**
     * **الاستماع على نتيجة الاختبار.** الدكتور بيقفل التطبيق ويسحب الشاشة، فالشاشة
     * دي مش موجودة وقت وصول الإشعار — اللي بيسجّل الوصول هو [Notify] على مستند
     * `pushProbes/{id}`. اللي هنا بيسأل السحابة كل ٥ ثواني (`refresh`) لحد ما الحالة
     * تخرج من «مستني»، وبعدها بيقول اللي اتأكد منه بس.
     */
    val deliveryState = remember(rev, state.revision) { PushProbe.state(ctx) }

    LaunchedEffect(deliveryState) {
        val waiting = deliveryState as? PushProbe.State.Waiting ?: return@LaunchedEffect
        val deadline = waiting.at + PROBE_WAIT_MS
        while (System.currentTimeMillis() < deadline) {
            delay(5_000)
            PushProbe.refresh(ctx)
            val now = PushProbe.state(ctx)
            if (now !is PushProbe.State.Waiting) {
                note = when (now) {
                    is PushProbe.State.Delivered -> "وصل ✓ — الإشعار رجع على التليفون ده."
                    else -> "مش متأكد — الإشعار ماجاش في دقيقتين. لو شفت إشعار على شاشة " +
                        "الموبايل، يبقى جه من مسار النظام مش من التطبيق: ده إعداد في السيرفر مش في التليفون."
                }
                rev++
                return@LaunchedEffect
            }
        }
        // المهلة خلصت والحالة لسه «مستني»: بنسأل مرة أخيرة، ولو لسه، الحكم «مش متأكد».
        PushProbe.refresh(ctx)
        note = "مش متأكد — الإشعار ماجاش في دقيقتين. التليفون ده محتاج إعداد زيادة."
        rev++
    }

    // رجع للشاشة بعد ما قفل التطبيق: لو الاختبار لسه معلّق، بنسأل عنه مرة.
    LaunchedEffect(Unit) {
        if (PushProbe.state(ctx) is PushProbe.State.Waiting) {
            PushProbe.refresh(ctx)
            rev++
        }
    }

    // ---------- إذن الإشعارات: النتيجة بترجع من النظام نفسه ----------
    val askNotif = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // مش بنصدّق القيمة اللي رجعت: بنقرا الإذن من النظام تاني.
        rev++
        verify(FirstRunStep.NOTIFICATIONS)
    }

    // ---------- درايف: نفس مسار شاشة النسخ الاحتياطي بالحرف ----------
    val consent = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        val act = activity ?: return@rememberLauncherForActivityResult
        scope.launch {
            val step = DriveAuth.finish(act, res.data)
            busy = false
            rev++
            note = when {
                DriveAuth.connected(ctx) -> "تم: ربط درايف"
                step is DriveAuth.Step.Failed -> step.why
                else -> "الربط ماتمّش — درايف لسه مش متوصل"
            }
        }
    }

    /** فتح شاشة نظام لخطوة، وتسجيل إننا مستنيين نرجع منها عشان نتأكد. */
    fun openFor(step: FirstRunStep, intent: android.content.Intent) {
        awaiting = step
        if (!FirstRunSystem.open(ctx, intent)) {
            awaiting = null
            note = "مقدرتش أفتح الشاشة دي على الجهاز ده."
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberKeptScroll("firstrun:1"))
            .screenBottomInset()
            .padding(
                start = shapes.bodySide,
                end = shapes.bodySide,
                top = shapes.bodyTop,
                bottom = shapes.bodyBottom
            )
            .testTag("firstrun"),
        verticalArrangement = Arrangement.spacedBy(shapes.bodyGap)
    ) {

        // ---------- العنوان ----------
        FrostedPanel(
            Modifier.fillMaxWidth().testTag("firstrun_head"),
            shape = RoundedCornerShape(shapes.card)
        ) {
            Column(Modifier.padding(shapes.cardPadding), verticalArrangement = Arrangement.spacedBy(shapes.tightGap)) {
                Text(
                    "خلّينا نجهّز التطبيق",
                    style = TextStyle(fontSize = TS.pageTitle, fontWeight = WeightBold, color = p.text)
                )
                Text(
                    "كل خطوة بتتأكد لوحدها. اللي مش عايزه دلوقتي سيبه — هيفضل ظاهر في الإعدادات.",
                    style = TextStyle(fontSize = TS.secondary, color = p.muted)
                )
                Text(
                    FirstRunPlan.rowHint(ev, skipped),
                    style = TextStyle(fontSize = TS.meta, fontWeight = WeightBold, color = p.primaryDark)
                )
            }
        }

        note?.let { msg ->
            FrostedPanel(Modifier.fillMaxWidth(), shape = RoundedCornerShape(shapes.chip)) {
                Text(
                    msg,
                    style = TextStyle(fontSize = TS.secondary, color = p.text),
                    modifier = Modifier.padding(horizontal = shapes.chipPadX, vertical = shapes.chipPadY)
                )
            }
        }

        // ---------- الخطوات، بالترتيب ----------
        FirstRunPlan.STEPS.forEachIndexed { index, step ->
            val status = statuses[step] ?: StepStatus.MISSING
            StepCard(
                number = index + 1,
                step = step,
                status = status,
                actionLabel = actionLabel(step, ev, status),
                onAction = {
                    when (step) {
                        FirstRunStep.NOTIFICATIONS -> {
                            val asked = NotifyAsk.askedBefore(ctx)
                            val rationale = NotifyAsk.canShowRationale(activity)
                            when {
                                // اترفض مرتين: أندرويد مابيسألش تاني، فالزرار بيفتح الإعدادات.
                                NotifyAsk.openSettingsInsteadOfAsking(
                                    Build.VERSION.SDK_INT, false, asked, rationale
                                ) -> openFor(step, FirstRunSystem.notificationIntent(ctx))
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                                    NotifyAsk.markAsked(ctx)
                                    askNotif.launch(NotifyAsk.PERMISSION)
                                }
                                // أندرويد ١٢ وأقدم: مفيش إذن يتطلب — اللي بيتقفل هو
                                // إشعارات التطبيق نفسها، وشاشتها هي الحل.
                                else -> openFor(step, FirstRunSystem.notificationIntent(ctx))
                            }
                        }

                        FirstRunStep.CHANNEL -> openFor(step, FirstRunSystem.notificationIntent(ctx))

                        FirstRunStep.DELIVERY -> {
                            if (!busy) {
                                busy = true
                                scope.launch {
                                    // `start` هي اللي بتولّد المعرّف وتبعت — مفيش توليد
                                    // للبرّه. اللي بيرجع سبب عربي جاهز، أو null = بدأ.
                                    val err = PushProbe.start(ctx)
                                    busy = false
                                    note = if (err == null) {
                                        "اتبعت. اقفل التطبيق (اسحبه من التطبيقات) واقفل الشاشة، واستنى دقيقتين."
                                    } else {
                                        err
                                    }
                                    rev++
                                }
                            }
                        }

                        FirstRunStep.BATTERY -> openFor(step, FirstRunSystem.batteryIntent(ctx))

                        // قيود الخلفية مالهاش شاشة مخصوصة في النظام؛ أقرب حاجة هي شاشة
                        // التطبيق نفسها، ومنها «البطارية» و«البيانات».
                        FirstRunStep.BACKGROUND -> openFor(step, FirstRunSystem.appDetailsIntent(ctx))

                        FirstRunStep.AUTOSTART -> {
                            if (FirstRunSystem.openAutostart(ctx)) {
                                FirstRunStore.markOpened(ctx, step)
                                rev++
                                note = "فتحت شاشة التشغيل التلقائي. مفيش طريقة أتأكد من جوه التطبيق — بص عليها بنفسك."
                            } else {
                                note = "مقدرتش أفتح شاشة التشغيل التلقائي على الجهاز ده."
                            }
                        }

                        FirstRunStep.LOCK -> {
                            when {
                                ev.lock && ev.biometricUsable -> note = "القفل بالبصمة شغال."
                                ev.biometricUsable -> {
                                    state.bioFinger = true
                                    if (ev.biometricHardware) state.bioFace = true
                                    rev++
                                    verify(step)
                                }
                                ev.biometricHardware -> openFor(step, FirstRunSystem.enrollIntent())
                                else -> note = "الموبايل ده مافيهوش قارئ بصمة — القفل هيفضل بالباسورد."
                            }
                        }

                        FirstRunStep.DRIVE -> {
                            if (activity == null) {
                                note = "مش قادر أفتح شاشة الموافقة من هنا."
                            } else if (!busy) {
                                busy = true
                                scope.launch {
                                    when (val st = DriveAuth.request(activity)) {
                                        is DriveAuth.Step.Ok -> {
                                            busy = false
                                            rev++
                                            verify(step)
                                        }
                                        is DriveAuth.Step.NeedsConsent -> consent.launch(
                                            IntentSenderRequest.Builder(st.intent.intentSender).build()
                                        )
                                        is DriveAuth.Step.Failed -> {
                                            busy = false
                                            rev++
                                            note = st.why
                                        }
                                    }
                                }
                            }
                        }

                        FirstRunStep.THEME -> {
                            state.themeMode = ThemeMode.SYSTEM
                            rev++
                            verify(step)
                        }
                    }
                },
                onSkip = {
                    FirstRunStore.setSkipped(ctx, step, true)
                    rev++
                },
                extra = {
                    if (step == FirstRunStep.DELIVERY) {
                        val line = when (deliveryState) {
                            is PushProbe.State.Delivered -> "وصل ✓ على التليفون ده."
                            is PushProbe.State.Waiting ->
                                "مستني — بدأ " + com.drbadr.myclinic.core.Fmt.dateTime(
                                    java.time.Instant.ofEpochMilli(deliveryState.at)
                                )
                            else -> FirstRunSystem.deliveryNote(ctx)
                        }
                        Text(line, style = TextStyle(fontSize = TS.meta, color = p.muted))
                    }
                    if (step == FirstRunStep.THEME) {
                        Row(horizontalArrangement = Arrangement.spacedBy(shapes.gap)) {
                            ThemeChip("فاتح", state.themeMode == ThemeMode.LIGHT) {
                                state.themeMode = ThemeMode.LIGHT; rev++
                            }
                            ThemeChip("ليلي", state.themeMode == ThemeMode.DARK) {
                                state.themeMode = ThemeMode.DARK; rev++
                            }
                            ThemeChip("زي الموبايل", state.themeMode == ThemeMode.SYSTEM) {
                                state.themeMode = ThemeMode.SYSTEM; rev++
                            }
                        }
                    }
                }
            )
        }

        // ---------- الخروج ----------
        FrostedPanel(Modifier.fillMaxWidth(), shape = RoundedCornerShape(shapes.card)) {
            Column(Modifier.padding(shapes.cardPadding), verticalArrangement = Arrangement.spacedBy(shapes.gap)) {
                Text(
                    if (missing.isEmpty()) "مفيش حاجة ناقصة — التطبيق جاهز."
                    else "فاضل ${missing.size} من ${FirstRunPlan.STEPS.size}. هيفضلوا ظاهرين في الإعدادات ← الإعداد الأولي.",
                    style = TextStyle(fontSize = TS.body, color = p.text)
                )
                PrimaryChip("خلصت", tag = "firstrun_close") {
                    FirstRunStore.markSeen(ctx)
                    state.open(Route.Home)
                }
            }
        }

    }
}

/** نص الزرار الأساسي لكل خطوة — بيقول الفعل اللي هيحصل، مش «التالي». */
private fun actionLabel(step: FirstRunStep, ev: FirstRunEvidence, status: StepStatus): String =
    when (step) {
        FirstRunStep.NOTIFICATIONS -> if (status == StepStatus.DONE) "اتفتح ✓" else "اسمح بالإشعارات"
        FirstRunStep.CHANNEL -> if (status == StepStatus.DONE) "مفتوحة ✓" else "افتح الإشعارات"
        FirstRunStep.DELIVERY -> when (status) {
            StepStatus.DONE -> "وصل ✓"
            else -> "اختبر التوصيل"
        }
        FirstRunStep.BATTERY -> if (status == StepStatus.DONE) "متظبّط ✓" else "اسمح بالتشغيل في الخلفية"
        FirstRunStep.BACKGROUND -> if (status == StepStatus.DONE) "مفيش قيود ✓" else "افتح إعدادات التطبيق"
        FirstRunStep.AUTOSTART -> if (status == StepStatus.DONE) "تم ✓" else "افتح شاشة التشغيل التلقائي"
        FirstRunStep.LOCK -> when {
            ev.lock && ev.biometricUsable -> "شغال ✓"
            !ev.biometricHardware -> "مفيش بصمة على الجهاز"
            !ev.biometricUsable -> "سجّل بصمتك"
            else -> "فعّل القفل بالبصمة"
        }
        FirstRunStep.DRIVE -> if (status == StepStatus.DONE) "متوصل ✓" else "اربط درايف"
        FirstRunStep.THEME -> if (status == StepStatus.DONE) "مختار ✓" else "اختار الثيم"
    }

@Composable
private fun StepCard(
    number: Int,
    step: FirstRunStep,
    status: StepStatus,
    actionLabel: String,
    onAction: () -> Unit,
    onSkip: () -> Unit,
    extra: @Composable () -> Unit
) {
    val p = LocalPalette.current
    val shapes = LocalShapes.current
    val done = status == StepStatus.DONE
    FrostedPanel(
        Modifier.fillMaxWidth().testTag("firstrun_step_" + step.id),
        shape = RoundedCornerShape(shapes.card)
    ) {
        Column(Modifier.padding(shapes.cardPadding), verticalArrangement = Arrangement.spacedBy(shapes.gap)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // رقم الخطوة: دايرة صغيرة بلون اللوحة، مش أيقونة من مكتبة.
                Box(
                    Modifier
                        .width(shapes.badge)
                        .height(shapes.badge)
                        .background(if (done) p.okWeak else p.primaryWeak, CircleShape)
                        .border(shapes.borderWidth, if (done) p.ok else p.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (done) "✓" else number.toString(),
                        style = TextStyle(
                            fontSize = TS.meta,
                            fontWeight = FontWeight.Bold,
                            color = if (done) p.ok else p.primaryDark
                        )
                    )
                }
                Spacer(Modifier.width(shapes.gap))
                Text(
                    step.title,
                    style = TextStyle(fontSize = TS.cardHeading, fontWeight = WeightBold, color = p.text),
                    modifier = Modifier.weight(1f)
                )
                StatusPill(status)
            }
            Text(
                step.why,
                style = TextStyle(fontSize = TS.secondary, color = p.muted)
            )
            // «إيه اللي مش هيشتغل» بيظهر بس لما تكون الخطوة ناقصة فعلًا. مش هيشتغل
            // وهي شغالة كلام بيقلّل من قيمة الكلام لما يبقى صح.
            if (status == StepStatus.MISSING) {
                Text(
                    FirstRunPlan.consequence(step),
                    style = TextStyle(fontSize = TS.meta, color = p.warn)
                )
            }
            extra()
            Row(horizontalArrangement = Arrangement.spacedBy(shapes.gap), verticalAlignment = Alignment.CenterVertically) {
                PrimaryChip(
                    actionLabel,
                    enabled = !done && status != StepStatus.UNAVAILABLE,
                    tag = "firstrun_do_" + step.id,
                    onClick = onAction
                )
                if (status == StepStatus.MISSING || status == StepStatus.UNKNOWN) {
                    GhostChip("مش دلوقتي", tag = "firstrun_skip_" + step.id, onClick = onSkip)
                }
            }
        }
    }
}

@Composable
private fun StatusPill(status: StepStatus) {
    val p = LocalPalette.current
    val shapes = LocalShapes.current
    var bg = p.surface2
    var fg = p.muted
    when (status) {
        StepStatus.DONE -> { bg = p.okWeak; fg = p.ok }
        StepStatus.MISSING -> { bg = p.warnWeak; fg = p.warn }
        StepStatus.SKIPPED -> { bg = p.surface2; fg = p.muted }
        StepStatus.UNAVAILABLE -> { bg = p.surface2; fg = p.muted }
        StepStatus.UNKNOWN -> { bg = p.infoWeak; fg = p.info }
    }
    Text(
        FirstRunPlan.statusText(status),
        style = TextStyle(fontSize = TS.pill, fontWeight = FontWeight.Bold, color = fg),
        modifier = Modifier
            .background(bg, RoundedCornerShape(LocalShapes.current.chip))
            .padding(horizontal = shapes.chipPadX, vertical = shapes.tightGap)
    )
}

/** الزر الأساسي: تعبئة تركوازي ونص بحبر التعبئة — نفس لغة أزرار التطبيق. */
@Composable
private fun PrimaryChip(
    text: String,
    enabled: Boolean = true,
    tag: String? = null,
    onClick: () -> Unit
) {
    val p = LocalPalette.current
    val shapes = LocalShapes.current
    Text(
        text,
        style = TextStyle(fontSize = TS.button, fontWeight = FontWeight.Bold, color = p.onFill),
        modifier = Modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .background(if (enabled) p.primary else p.line, RoundedCornerShape(LocalShapes.current.button))
            .skinClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = shapes.chipPadX, vertical = shapes.chipPadY)
    )
}

@Composable
private fun GhostChip(text: String, tag: String? = null, onClick: () -> Unit) {
    val p = LocalPalette.current
    val shapes = LocalShapes.current
    Text(
        text,
        style = TextStyle(fontSize = TS.secondary, fontWeight = FontWeight.Bold, color = p.primaryDark),
        modifier = Modifier
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .background(p.surface, RoundedCornerShape(LocalShapes.current.button))
            .border(LocalShapes.current.borderWidth, p.line, RoundedCornerShape(LocalShapes.current.button))
            .skinClickable(onClick = onClick)
            .padding(horizontal = shapes.chipPadX, vertical = shapes.chipPadY)
    )
}

@Composable
private fun ThemeChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    val shapes = LocalShapes.current
    Text(
        text,
        style = TextStyle(
            fontSize = TS.secondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) p.primaryDark else p.text
        ),
        modifier = Modifier
            .background(if (selected) p.primaryWeak else p.surface2, RoundedCornerShape(LocalShapes.current.chip))
            .border(LocalShapes.current.borderWidth, if (selected) p.primary else p.line, RoundedCornerShape(LocalShapes.current.chip))
            .skinClickable(onClick = onClick)
            .padding(horizontal = shapes.chipPadX, vertical = shapes.chipPadY)
    )
}

/**
 * صف «الإعداد الأولي» في الإعدادات — الشاشة بتظهر مرة واحدة، وبعدها المدخل بيبقى
 * الصف ده. الحالة بتتقري من النظام كل مرة الصفحة تترسم، فلو صلاحية اتقفلت من
 * إعدادات الموبايل الصف بيقول «ناقص» من نفسه.
 */
@Composable
internal fun FirstRunCard(state: AppState) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    val ev = remember(state.revision, state.bioMode) {
        FirstRunSystem.evidence(ctx, lockOn = state.bioMode != null)
    }
    val skipped: (FirstRunStep) -> Boolean = { step -> FirstRunStore.skipped(ctx, step) }
    val missing = FirstRunPlan.missing(ev, skipped)
    FrostedPanel(Modifier.fillMaxWidth(), shape = RoundedCornerShape(LocalShapes.current.card)) {
        Column(Modifier.padding(LocalShapes.current.cardPadding), verticalArrangement = Arrangement.spacedBy(LocalShapes.current.gap)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "الإعداد الأولي",
                    style = TextStyle(fontSize = TS.cardHeading, fontWeight = WeightBold, color = p.text),
                    modifier = Modifier.weight(1f)
                )
                StatusPill(if (missing.isEmpty()) StepStatus.DONE else StepStatus.MISSING)
            }
            Text(
                FirstRunPlan.rowHint(ev, skipped),
                style = TextStyle(fontSize = TS.secondary, color = p.muted)
            )
            GhostChip("افتح الإعداد الأولي") { state.open(Route.FirstRun) }
        }
    }
}

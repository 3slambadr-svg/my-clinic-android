package com.drbadr.myclinic.ui.dental

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.runtime.CompositionLocalProvider
import com.drbadr.myclinic.core.DentalArch
import com.drbadr.myclinic.core.DentalRecord
import com.drbadr.myclinic.core.DentalStore
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.ToothPlanStep
import com.drbadr.myclinic.core.ToothCondition
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.LocalMotionOn
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.SkinShapes
import com.drbadr.myclinic.ui.TS
import java.time.Instant

/*
 * خريطة الأسنان وخطة العلاج — كارت في ملف المريض، وكل الأرقام من النموذج.
 *
 * 1 CSS px = 1 dp: السن ٢٦ ارتفاع، المختار 1.5× وحواليه حلقة inset -3/-2 بنصف قطر ٦
 * وحد ١٫٥، الانحناء `round(((i−7.5)/7.5)² × 9)` وسالب في الصف السفلي، شريط الخطة ٨px
 * بتدرّج أكسنت-٢ → أكسنت بانتقال ٣٨٠ms، والسن في صف الخطة بيتملى من تحت لفوق بانتقال
 * ٤٠٠ms لما الخطوة تخلص.
 *
 * **العرض مش ٢١dp ثابت** زي النموذج: النموذج `flex` بيضغط ١٦ سنة في عرض الكارت، و٢١
 * ثابتة × ١٦ = ٣٣٦dp مابتفيش في كارت عرضه ~٣٠٤dp. الوزن بيقسّم المتاح، والارتفاع
 * ٢٦ زي النموذج بالحرف.
 *
 * **مفيش لون ثابت هنا** (بوابة S21): الحالات الخمسة بتاخد أدوارها من `Palette` بنفس
 * ربط شاشة الثيمات (سليمة=أخضر، تسوس=تحذير، حشو=معلومات، عصب=أكسنت، تركيبة=براند)،
 * والرمز (دايرة/مثلث/مربع/معيّن/نجمة) بيفرّق بينهم لو لونين اتقاربوا.
 *
 * **البيانات من المستند** (`patients/{id}.dental`) عن طريق [DentalStore]، ومفيش حالة
 * مخترعة: المريض اللي مالوش خريطة بيطلع ٣٢ سنة سليمة، والحالة اللي التطبيق مايعرفهاش
 * بتتعدّ وتتقال، مابتترسمش.
 */

/** مسارات الرمز زي `SHAPES` في النموذج (viewBox 24×24). */
private enum class ToothShape(val d: String) {
    CIRCLE("M12 4.6a7.4 7.4 0 1 1 0 14.8 7.4 7.4 0 0 1 0-14.8Z"),
    TRIANGLE("M12 4.2 20.2 19H3.8Z"),
    SQUARE("M5.2 5.2h13.6v13.6H5.2Z"),
    DIAMOND("M12 3.4 20.6 12 12 20.6 3.4 12Z"),
    STAR("M12 3.2l2.6 5.6 6.1.8-4.5 4.3 1.1 6.1L12 17.1 6.7 20l1.1-6.1-4.5-4.3 6.1-.8Z")
}

/** شكل السنة نفسه (viewBox 24×26) زي `<path>` في `Tooth`. */
private const val TOOTH_D =
    "M12 1.6c-1.8 0-2.6.7-4.1.7-1.5 0-2.5-.4-3.3 1-1 1.6-.9 4.2-.3 6.7.5 2.1.8 3.6 1 5.6" +
        ".2 2.1.7 4.7 2.2 4.7 1.6 0 1.6-2.9 2-4.9.2-1.2 1-2 2.5-2s2.3.8 2.5 2c.4 2 .4 4.9 2 4.9" +
        " 1.5 0 2-2.6 2.2-4.7.2-2 .5-3.5 1-5.6.6-2.5.7-5.1-.3-6.7-.8-1.4-1.8-1-3.3-1-1.5 0-2.3-.7-4.1-.7Z"

/** شكل السنة في صفوف الخطة (viewBox 24×24) زي `PlanTooth`. */
private const val PLAN_TOOTH_D =
    "M12 2.9c-1.7 0-2.5.7-3.9.7-1.4 0-2.4-.4-3.2.9-1 1.5-.8 4-.2 6.4.5 2 .7 3.4.9 5.3" +
        ".2 2 .7 4.4 2.1 4.4 1.5 0 1.5-2.7 1.9-4.6.2-1.1 1-1.9 2.4-1.9s2.2.8 2.4 1.9c.4 1.9.4 4.6 1.9 4.6" +
        " 1.4 0 1.9-2.4 2.1-4.4.2-1.9.4-3.3.9-5.3.6-2.4.8-4.9-.2-6.4-.8-1.3-1.8-.9-3.2-.9-1.4 0-2.2-.7-3.9-.7Z"

private fun ToothCondition.shape(): ToothShape = when (this) {
    ToothCondition.HEALTHY -> ToothShape.CIRCLE
    ToothCondition.CARIES -> ToothShape.TRIANGLE
    ToothCondition.FILLING -> ToothShape.SQUARE
    ToothCondition.ROOT -> ToothShape.DIAMOND
    ToothCondition.CROWN -> ToothShape.STAR
}

/** أدوار اللوحة اللي الكارت بيستخدمها — مكان واحد، زي `Tf` في شاشة الثيمات. */
private class DentalInk(val p: Palette, val sh: SkinShapes) {
    val accent: Color get() = p.primary
    val accent2: Color get() = p.accent
    val surface2: Color get() = p.surface2
    val ink: Color get() = p.text
    val ink2: Color get() = p.muted
    val line: Color get() = p.line
    val solidInk: Color get() = p.glassSheen
    val good: Color get() = p.ok

    fun of(c: ToothCondition): Color = when (c) {
        ToothCondition.HEALTHY -> p.ok
        ToothCondition.CARIES -> p.warn
        ToothCondition.FILLING -> p.info
        ToothCondition.ROOT -> p.accent
        ToothCondition.CROWN -> p.primary
    }
}

@Composable
private fun ink(): DentalInk {
    val p = LocalPalette.current
    val sh = LocalSkin.current.shapes
    return remember(p, sh) { DentalInk(p, sh) }
}

@Composable
private fun rememberPath(d: String): Path = remember(d) { PathParser().parsePathString(d).toPath() }

/**
 * كارت خريطة الأسنان وخطة العلاج كامل.
 *
 * بيقرا الحقل `dental` من مستند المريض لما يترسم، وبيكتب عليه لوحده لما الدكتور
 * يغيّر حالة سنة أو ملاحظة أو يخلّص خطوة. التعديل محتاج [DentalStore.PERM_EDIT]
 * (الدكتور دايمًا معاه)، وغير كده الكارت بيقرا ويعرض ويقول السبب والفعل.
 */
@Composable
fun DentalCard(state: AppState, patientId: String, modifier: Modifier = Modifier) {
    val t = ink()
    val ready = state.identity as? IdentityState.Ready
    val canEdit = ready != null && ready.can(DentalStore.PERM_EDIT)
    val uid = ready?.uid ?: ""

    var loaded by remember(patientId) { mutableStateOf<DentalStore.Load?>(null) }
    var busy by remember(patientId) { mutableStateOf(false) }
    var selected by remember(patientId) { mutableStateOf<Int?>(null) }
    var notice by remember(patientId) { mutableStateOf<String?>(null) }

    // القراية بالطلب: الخريطة مش في مرآة المستودع (شوف `DentalStore`)، فبتتقري لما
    // الملف يتفتح. أي فشل ليه سبب مكتوب والشاشة بتقوله.
    LaunchedEffect(patientId) { loaded = DentalStore.load(patientId) }

    val record = ((loaded as? DentalStore.Load.Ok)?.record ?: DentalRecord.EMPTY).withGeneratedPlan()

    // الحفظ: الشاشة بتعرض الجديد على طول، والسحابة بترد في `onDone`. لو السيرفر رفض،
    // الشاشة بترجع للي كان — «اتحفظ» على تغيير مرفوض أسوأ من إنه مايحصلش.
    fun save(next: DentalRecord) {
        if (!canEdit) {
            state.refusal = refuse(
                Guards.PERMISSION,
                "تعديل خريطة الأسنان محتاج صلاحية «تعديل خريطة الأسنان». الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                "تمام",
                state.diag
            )
            return
        }
        if (busy) return
        val before = record
        loaded = DentalStore.Load.Ok(next)
        notice = null
        busy = true
        DentalStore.save(patientId, next, uid) { writeState, why ->
            busy = false
            when (writeState) {
                WriteState.ACKED -> Unit
                WriteState.QUEUED -> notice = "الخريطة اتحفظت على الجهاز وهتطلع للسحابة أول ما النت يرجع"
                WriteState.FAILED -> {
                    loaded = DentalStore.Load.Ok(before)
                    state.refusal = refuse(
                        Guards.DATA,
                        why ?: "حفظ خريطة الأسنان فشل",
                        "تمام",
                        state.diag
                    )
                }
            }
        }
    }

    Column(modifier) {
        // ---- خريطة الأسنان ----
        ClinicCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("خريطة الأسنان", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Pill(if (canEdit) "اضغط على سنة" else "قراية بس")
            }
            when (val l = loaded) {
                null -> Text(
                    "بنجيب خريطة الأسنان…",
                    Modifier.padding(top = t.sh.space8),
                    style = MaterialTheme.typography.bodyMedium,
                    color = t.ink2
                )
                is DentalStore.Load.Failed -> Text(
                    l.cause,
                    Modifier.padding(top = t.sh.space8),
                    style = MaterialTheme.typography.bodyMedium,
                    color = t.ink2
                )
                is DentalStore.Load.Ok -> {
                    val teeth = l.record.teeth
                    Legend(t)
                    Arch(
                        teeth = teeth.mapValues { it.value.state },
                        selected = selected,
                        upper = true,
                        onSelect = { selected = it }
                    )
                    Arch(
                        teeth = teeth.mapValues { it.value.state },
                        selected = selected,
                        upper = false,
                        onSelect = { selected = it }
                    )
                    Details(
                        selected = selected,
                        record = l.record,
                        canEdit = canEdit,
                        busy = busy,
                        onState = { c ->
                            selected?.let { n ->
                                save(l.record.withTooth(n, c, l.record.tooth(n).note, Instant.now()))
                            }
                        },
                        onNote = { note ->
                            selected?.let { n ->
                                save(l.record.withTooth(n, l.record.tooth(n).state, note, Instant.now()))
                            }
                        }
                    )
                    if (l.record.unreadable > 0) {
                        Text(
                            "في ${l.record.unreadable} حالة في المستند مش مفهومة — مابتعرضش بدل ما تتعرض غلط",
                            Modifier.padding(top = t.sh.space8),
                            style = MaterialTheme.typography.bodySmall,
                            color = t.ink2
                        )
                    }
                }
            }
        }

        // ---- خطة العلاج ----
        ClinicCard {
            val ratio by animateFloatAsState(
                targetValue = record.ratio,
                animationSpec = if (LocalMotionOn.current) tween(380) else tween(1),
                label = "dental-plan-bar"
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("خطة العلاج", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Pill((ratio * 100f).toInt().toString() + "%")
            }
            Spacer(Modifier.height(t.sh.chip))
            // شريط ٨px بتدرّج أكسنت-٢ → أكسنت.
            Box(
                Modifier.fillMaxWidth().height(t.sh.space8).clip(RoundedCornerShape(percent = 50))
                    .background(t.surface2)
            ) {
                Box(
                    Modifier.fillMaxWidth(ratio.coerceIn(0f, 1f)).height(t.sh.space8)
                        .clip(RoundedCornerShape(percent = 50))
                        .background(Brush.horizontalGradient(listOf(t.accent2, t.accent)))
                )
            }
            if (record.plan.isEmpty()) {
                Text(
                    "مفيش خطة علاج مسجلة للمريض ده",
                    Modifier.padding(top = t.sh.bodyGap),
                    style = MaterialTheme.typography.bodySmall,
                    color = t.ink2
                )
            } else {
                Column(Modifier.padding(top = t.sh.bodyGap), verticalArrangement = Arrangement.spacedBy(t.sh.bodyGap)) {
                    record.plan.forEach { step ->
                        // الخطوة المولّدة من السن مالهاش «مسح»: بتختفي لما حالة السن
                        // تتغيّر. «مسح» للخطوات اللي الدكتور كتبها بإيده بس.
                        val remove: (() -> Unit)? = if (canEdit && !DentalRecord.isAutoStep(step.id)) {
                            { save(record.removeStep(step.id)) }
                        } else {
                            null
                        }
                        StepRow(
                            step = step,
                            enabled = canEdit && !busy,
                            onToggle = { save(record.withStep(step.id, !step.done, Instant.now())) },
                            onRemove = remove
                        )
                    }
                }
                if (ratio >= 1f) {
                    Text(
                        "الخطة خلصت",
                        Modifier.fillMaxWidth().padding(top = t.sh.chip),
                        style = MaterialTheme.typography.bodySmall,
                        color = t.good,
                        textAlign = TextAlign.Center
                    )
                }
            }
            if (canEdit) {
                AddStep(
                    tooth = selected,
                    busy = busy,
                    onAdd = { title ->
                        save(
                            record.addStep(
                                title,
                                at = Instant.now(),
                                tooth = selected ?: 0
                            )
                        )
                    }
                )
            }
            notice?.let {
                Text(
                    it,
                    Modifier.padding(top = t.sh.space8),
                    style = MaterialTheme.typography.bodySmall,
                    color = t.ink2
                )
            }
        }
    }
}

/** `.legend-item`: رمز ١١ ولونه، وتحته اسم الحالة. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend(t: DentalInk) {
    FlowRow(
        Modifier.fillMaxWidth().padding(top = t.sh.space8, bottom = t.sh.chip),
        horizontalArrangement = Arrangement.spacedBy(t.sh.chip),
        verticalArrangement = Arrangement.spacedBy(t.sh.space6)
    ) {
        ToothCondition.entries.forEach { c ->
            val path = rememberPath(c.shape().d)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(t.sh.space11)) {
                    val s = size.minDimension / 24f
                    scale(s, s, pivot = Offset.Zero) { drawPath(path, color = t.of(c)) }
                }
                Spacer(Modifier.width(t.sh.space4))
                Text(c.label, style = TextStyle(fontSize = TS.statLabel, color = t.ink2))
            }
        }
    }
}

/**
 * صف الأسنان: ١٦ سنة بترتيب FDI من الشمال لليمين (ltr) وانحناء 0→9.
 *
 * المسافة بين الصفين ١٨dp: الطرفين بيتقربوا من بعض ٩dp لكل صف، فالمسافة دي هي اللي
 * بتمنع إن السنة في آخر الصف تلبس اللي قصادها.
 */
@Composable
private fun Arch(
    teeth: Map<Int, ToothCondition>,
    selected: Int?,
    upper: Boolean,
    onSelect: (Int) -> Unit
) {
    val sh = ink().sh
    val numbers = if (upper) DentalArch.UPPER else DentalArch.LOWER
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = if (upper) sh.space9 else sh.space0, bottom = if (upper) sh.space0 else sh.space9),
            horizontalArrangement = Arrangement.spacedBy(sh.borderWidth)
        ) {
            numbers.forEachIndexed { index, number ->
                val curve = DentalArch.curve(index)
                Tooth(
                    number = number,
                    condition = teeth[number] ?: ToothCondition.HEALTHY,
                    selected = selected == number,
                    curve = if (upper) curve else -curve,
                    onSelect = { onSelect(number) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
    if (upper) Spacer(Modifier.height(sh.archGap))
}

/**
 * سنة واحدة: الشكل بلون حالتها، والرمز جواها، والانحناء، والمختارة بتكبر ١٫٥
 * وحواليها حلقة (`inset -3 -2`، نصف قطر ٦، حد ١٫٥).
 */
@Composable
private fun Tooth(
    number: Int,
    condition: ToothCondition,
    selected: Boolean,
    curve: Int,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val t = ink()
    val toothPath = rememberPath(TOOTH_D)
    val symbol = rememberPath(condition.shape().d)
    val fill = t.of(condition)
    Box(
        modifier
            .height(t.sh.toothHeight)
            .zIndex(if (selected) 1f else 0f)
            // السن بتتقرا في شجرة الشاشة باسمها وحالتها، فاختبار الجهاز بيلاقيها بالنص
            // مش بالبكسل.
            .semantics { contentDescription = "سنة $number ${condition.label}" }
            .graphicsLayer {
                translationY = curve.dp.toPx()
                val s = if (selected) 1.5f else 1f
                scaleX = s
                scaleY = s
            }
            .clickable(onClick = onSelect)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val sx = size.width / 24f
            val sy = size.height / 26f
            if (selected) {
                val ix = t.sh.toothRingInsetX.toPx()
                val iy = t.sh.toothRingInsetY.toPx()
                drawRoundRect(
                    color = t.accent,
                    topLeft = Offset(-ix, -iy),
                    size = Size(size.width + ix * 2f, size.height + iy * 2f),
                    cornerRadius = CornerRadius(t.sh.space6.toPx()),
                    style = Stroke(width = t.sh.toothRingWidth.toPx())
                )
            }
            scale(sx, sy, pivot = Offset.Zero) {
                drawPath(toothPath, color = fill)
                drawPath(toothPath, color = t.solidInk.copy(alpha = 0.45f), style = Stroke(width = 0.7f))
                translate(6f, 7f) {
                    scale(0.5f, 0.5f, pivot = Offset.Zero) {
                        drawPath(symbol, color = t.solidInk)
                    }
                }
            }
        }
    }
}

/**
 * `.tooth-detail`: إطار متقطّع على `surface-2`، رقم السنة ٢٤×٢٤، الملاحظة، وسجل بكل
 * تاريخ.
 *
 * **الزرارين اللي مش في النموذج:** صف الحالات وخانة الملاحظة. النموذج بيوري الحالة
 * والملاحظة والتاريخ، ومابيقولش إزاي بيتكتبوا — ومن غيرهم الخريطة بتتعرض ومابتتسجلش.
 * دول أصغر حاجة بتخليها تشتغل، وبيروحوا لصاحب القرار لو عايز شكل تاني.
 */
@Composable
private fun Details(
    selected: Int?,
    record: DentalRecord,
    canEdit: Boolean,
    busy: Boolean,
    onState: (ToothCondition) -> Unit,
    onNote: (String) -> Unit
) {
    val t = ink()
    val shape = RoundedCornerShape(t.sh.chip)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = t.sh.bodyGap)
            .clip(shape)
            .background(t.surface2)
            .drawBehind {
                drawRoundRect(
                    color = t.line,
                    cornerRadius = CornerRadius(t.sh.chip.toPx()),
                    style = Stroke(
                        width = t.sh.borderWidth.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(t.sh.space4.toPx(), t.sh.space4.toPx()))
                    )
                )
            }
            .padding(horizontal = t.sh.space11, vertical = t.sh.chip)
    ) {
        if (selected == null) {
            Text(
                "اختار سنة من الخريطة تشوف حالتها وتاريخ علاجها",
                style = TextStyle(fontSize = TS.meta, color = t.ink2)
            )
            return@Column
        }
        val tooth = record.tooth(selected)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(t.sh.toothNumberBox).clip(RoundedCornerShape(percent = 50)).background(t.line.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text(selected.toString(), style = TextStyle(fontSize = TS.meta, fontWeight = FontWeight.Bold, color = t.ink))
            }
            Spacer(Modifier.width(t.sh.space8))
            val mark = rememberPath(tooth.state.shape().d)
            Canvas(Modifier.size(t.sh.bodyGap)) {
                val s = size.minDimension / 24f
                scale(s, s, pivot = Offset.Zero) { drawPath(mark, color = t.of(tooth.state)) }
            }
            Spacer(Modifier.width(t.sh.space5))
            Text(
                tooth.state.label,
                style = TextStyle(fontSize = TS.meta, fontWeight = FontWeight.Bold, color = t.of(tooth.state))
            )
        }

        if (canEdit) {
            // الحالات الخمسة بنفس رموز المفتاح: الضغط بيسجل الحالة بملاحظتها الحالية.
            Row(
                Modifier.fillMaxWidth().padding(top = t.sh.space8).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(t.sh.space6)
            ) {
                ToothCondition.entries.forEach { c ->
                    val path = rememberPath(c.shape().d)
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(if (c == tooth.state) t.of(c).copy(alpha = 0.16f) else Color.Transparent)
                            .border(
                                t.sh.borderWidth,
                                if (c == tooth.state) t.of(c) else t.line,
                                RoundedCornerShape(percent = 50)
                            )
                            .clickable(enabled = !busy) { onState(c) }
                            .padding(horizontal = t.sh.space8, vertical = t.sh.space5),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Canvas(Modifier.size(t.sh.space9)) {
                            val s = size.minDimension / 24f
                            scale(s, s, pivot = Offset.Zero) { drawPath(path, color = t.of(c)) }
                        }
                        Spacer(Modifier.width(t.sh.space4))
                        Text(c.label, style = TextStyle(fontSize = TS.statLabel, color = t.ink))
                    }
                }
            }
            NoteField(
                key = selected,
                value = tooth.note,
                enabled = !busy,
                onSave = onNote
            )
        } else if (tooth.note.isNotBlank()) {
            Text(
                tooth.note,
                Modifier.padding(top = t.sh.space6),
                style = TextStyle(fontSize = TS.secondary, color = t.ink2)
            )
        }

        if (tooth.history.isEmpty()) {
            Text(
                "مفيش علاج مسجل على السنة دي",
                Modifier.padding(top = t.sh.space4),
                style = TextStyle(fontSize = TS.meta, color = t.ink2)
            )
        } else {
            Column(Modifier.padding(top = t.sh.space6), verticalArrangement = Arrangement.spacedBy(t.sh.space3)) {
                tooth.history.forEach { e ->
                    Row {
                        Text(
                            Fmt.date(e.at),
                            style = TextStyle(fontSize = TS.statLabel, fontWeight = FontWeight.Bold, color = t.accent2)
                        )
                        Spacer(Modifier.width(t.sh.space8))
                        Text(
                            if (e.note.isBlank()) e.state.label else e.state.label + " · " + e.note,
                            style = TextStyle(fontSize = TS.statLabel, color = t.ink2)
                        )
                    }
                }
            }
        }

        if (!canEdit) {
            Text(
                "تعديل خريطة الأسنان محتاج صلاحية «تعديل خريطة الأسنان» — الدكتور يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                Modifier.padding(top = t.sh.space8),
                style = TextStyle(fontSize = TS.statLabel, color = t.ink2)
            )
        }
    }
}

/** خانة الملاحظة: بتتحفظ لما الدكتور يدوس «حفظ»، والكتابة على سنة تانية بتبدأ من ملاحظتها. */
@Composable
private fun NoteField(key: Int?, value: String, enabled: Boolean, onSave: (String) -> Unit) {
    val t = ink()
    var draft by remember(key) { mutableStateOf(value) }
    // القيمة اللي جاية من السحابة بتغلب المسودة لو اتغيّرت (جهاز تاني عدّل).
    LaunchedEffect(key, value) { if (value != draft) draft = value }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = t.sh.space8)
            .clip(RoundedCornerShape(t.sh.space8))
            .background(t.surface2)
            .border(t.sh.borderWidth, t.line, RoundedCornerShape(t.sh.space8))
            .padding(horizontal = t.sh.chip, vertical = t.sh.space8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = draft,
            onValueChange = { draft = it },
            enabled = enabled,
            singleLine = true,
            textStyle = TextStyle(fontSize = TS.secondary, color = t.ink),
            cursorBrush = SolidColor(t.accent),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box {
                    if (draft.isEmpty()) {
                        Text(
                            "ملاحظة على السنة",
                            style = TextStyle(fontSize = TS.secondary, color = t.ink2)
                        )
                    }
                    inner()
                }
            }
        )
        if (draft != value) {
            Text(
                "حفظ",
                Modifier
                    .clickable(enabled = enabled) { onSave(draft) }
                    .padding(start = t.sh.space8),
                style = TextStyle(fontSize = TS.secondary, fontWeight = FontWeight.Bold, color = t.accent2)
            )
        }
    }
}

/** صف خطوة: مربع الصح، العنوان والتاريخ، وسنة الخطة اللي بتتملى من تحت لفوق. */
@Composable
private fun StepRow(step: ToothPlanStep, enabled: Boolean, onToggle: () -> Unit, onRemove: (() -> Unit)?) {
    val t = ink()
    val shape = RoundedCornerShape(t.sh.chip)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(t.surface2)
            .border(t.sh.borderWidth, t.line, shape)
            .clickable(enabled = enabled, onClick = onToggle)
            .padding(horizontal = t.sh.chip, vertical = t.sh.space8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(t.sh.bodyBottom)
                .clip(RoundedCornerShape(t.sh.space6))
                .background(if (step.done) t.good else Color.Transparent)
                .border(t.sh.toothRingWidth, if (step.done) t.good else t.ink2.copy(alpha = 0.6f), RoundedCornerShape(t.sh.space6)),
            contentAlignment = Alignment.Center
        ) {
            if (step.done) {
                Text("✓", style = TextStyle(fontSize = TS.meta, color = t.solidInk))
            }
        }
        Spacer(Modifier.width(t.sh.space9))
        Column(Modifier.weight(1f)) {
            Text(
                step.title,
                style = TextStyle(
                    fontSize = TS.secondary,
                    fontWeight = FontWeight.SemiBold,
                    color = if (step.done) t.ink2 else t.ink
                )
            )
            Text(
                if (step.done) (step.doneAt?.let { Fmt.date(it) } ?: "خلصت") else "لسه",
                style = TextStyle(fontSize = TS.statLabel, color = t.ink2)
            )
        }
        if (onRemove != null) {
            Text(
                "مسح",
                Modifier.clickable(enabled = enabled) { onRemove() }.padding(horizontal = t.sh.space6),
                style = TextStyle(fontSize = TS.statLabel, color = t.ink2)
            )
        }
        Spacer(Modifier.width(t.sh.space4))
        PlanTooth(ratio = if (step.done) 1f else 0.15f)
    }
}

/**
 * `PlanTooth`: شكل السنة، وتعبئته من تحت لفوق بنسبة الإنجاز.
 *
 * الانتقال ٤٠٠ms زي النموذج — لما الخطوة تخلص السن بيتملى من تحت (y/height) مش
 * بيتلوّن مرة واحدة.
 */
@Composable
private fun PlanTooth(ratio: Float) {
    val t = ink()
    val path = rememberPath(PLAN_TOOTH_D)
    val filled by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = if (LocalMotionOn.current) tween(400) else tween(1),
        label = "dental-plan-tooth"
    )
    Canvas(Modifier.size(t.sh.toothHeight)) {
        val s = size.minDimension / 24f
        scale(s, s, pivot = Offset.Zero) {
            drawPath(path, color = t.accent.copy(alpha = 0.55f), style = Stroke(width = 1.5f))
            clipPath(path) {
                val h = 24f * filled
                drawRect(color = t.accent, topLeft = Offset(0f, 24f - h), size = Size(24f, h))
            }
        }
    }
}

/** إضافة خطوة: عنوان + السن المختارة من الخريطة (أو من غير سنة). */
@Composable
private fun AddStep(tooth: Int?, busy: Boolean, onAdd: (String) -> Unit) {
    val t = ink()
    var open by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    if (!open) {
        Text(
            "+ خطوة",
            Modifier
                .padding(top = t.sh.chip)
                .clickable(enabled = !busy) { open = true }
                .padding(vertical = t.sh.space4),
            style = TextStyle(fontSize = TS.secondary, fontWeight = FontWeight.Bold, color = t.accent2)
        )
        return
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = t.sh.chip)
            .clip(RoundedCornerShape(t.sh.space8))
            .background(t.surface2)
            .border(t.sh.borderWidth, t.line, RoundedCornerShape(t.sh.space8))
            .padding(horizontal = t.sh.chip, vertical = t.sh.space8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = title,
            onValueChange = { title = it },
            singleLine = true,
            textStyle = TextStyle(fontSize = TS.secondary, color = t.ink),
            cursorBrush = SolidColor(t.accent),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box {
                    if (title.isEmpty()) {
                        Text(
                            if (tooth != null) "خطوة على سنة $tooth" else "خطوة جديدة",
                            style = TextStyle(fontSize = TS.secondary, color = t.ink2)
                        )
                    }
                    inner()
                }
            }
        )
        Text(
            "أضف",
            Modifier
                .clickable(enabled = !busy && title.isNotBlank()) {
                    onAdd(title)
                    title = ""
                    open = false
                }
                .padding(start = t.sh.space8),
            style = TextStyle(fontSize = TS.secondary, fontWeight = FontWeight.Bold, color = t.accent2)
        )
        Text(
            "إلغاء",
            Modifier
                .clickable { open = false; title = "" }
                .padding(start = t.sh.space8),
            style = TextStyle(fontSize = TS.statLabel, color = t.ink2)
        )
    }
}

/** شيب صغير زي `.pill` — العدّاد والنسبة. */
@Composable
private fun Pill(text: String) {
    val t = ink()
    Text(
        text,
        Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(t.surface2)
            .padding(horizontal = t.sh.space8, vertical = t.sh.space3),
        style = TextStyle(fontSize = TS.statLabel, color = t.ink2)
    )
}

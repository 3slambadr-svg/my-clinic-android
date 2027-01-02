package com.drbadr.myclinic.ui.themed

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.loadError
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.LocalMotionOn
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.MoneyRefusal
import com.drbadr.myclinic.ui.Motion
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.PaymentDialog
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.rememberToday
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.skinClickable
import java.time.Instant
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

/**
 * «الفواتير» بشكل النموذج — ملف واحد بيغطي الستة ثيمات.
 *
 * **الأرقام من النموذج نفسه** (`clinic-themes-prototype.html`، `themes.css`/`style.css`)،
 * و1 CSS px = 1 dp:
 *
 * | العنصر | الحشو | المسافة | الخط |
 * | --- | --- | --- | --- |
 * | جسم الشاشة | 12 فوق / 14 يمين وشمال / 20 تحت | 12 | — |
 * | رأس الشاشة | 2 فوق وتحت | 10 | 19/700 · 11.5 خافت |
 * | كارت | `SkinShapes.cardPadding` | 12 جوّه كارت الفلوس | 13.5/700 |
 * | صف الفاتورة | 9 فوق وتحت / 11 يمين وشمال | 8 (و9 جوه الصف) | 12.5/700 · 10 خافت |
 * | شيبس | 4 / 8 | 4 | 10/700 · أيقونة 13 |
 * | زرار مصغّر | 6 / 10 | 4 | 11/700 · أيقونة 15 |
 * | كارت الفلوس | — | 12 · فاصل 1px | رقم 21/700 · عنوان 10.5 · خانة 14 |
 * | شارة المحفظة | 44×44 | — | أيقونة 26 |
 *
 * **الترتيب** زي النموذج بالحرف: رأس (عنوان + عدد الفواتير المستحقة) ← كارت الفلوس
 * (محصل النهاردة + مستحق/إجمالي) ← صفوف الفواتير (رقم · اسم وخدمة · مبلغ · شيبس
 * «مدفوع» · «بدون حساب» أو زرار «تسجيل دفع»).
 *
 * **الحركة:** دخول الشاشة 320ms (شفافية + 8dp من تحت)، وعملة الفاتورة تطير للمحفظة
 * في 460ms على قوس، والمحفظة تنبض 1 ← 1.45 ← 0.92 ← 1. «تقليل الحركة» بيوقف الاتنين.
 *
 * **الوظيفة** من بيانات التطبيق نفسها: `Money` بتحسب المبالغ، والزيارات هي الفواتير،
 * والزرار بيفتح نفس `PaymentDialog` اللي شاشة المدفوعات بتفتحه — مفيش منطق فلوس هنا.
 *
 * **الشكل من التوكنات مش من أرقام هنا:** الحواف `SkinShapes` (`card`/`chip`/`button`)،
 * حشو الكارت `cardPadding`، الحد `borderWidth` + `hairline`، الظل `Skin.cardShadow`،
 * خط الإضاءة العلوي `SkinGlass.cardTopLine`، سطح الكارت `Skin.cardFillAlpha`،
 * والحركة `Skin.easing` + `SkinMotion`. كل لون من `Palette`.
 */
@Composable
fun ThemedInvoicesScreen(
    state: AppState,
    skin: Skin = LocalSkin.current
) {
    // نفس بوابة شاشة الحسابات: الفلوس دي صلاحية المدير، والرفض بيقول السبب.
    if (!state.identity.can("accounts")) {
        MoneyRefusal(state, "الفواتير")
        return
    }

    val p = LocalPalette.current
    val dark = p.bg.luminance() < 0.35f
    val money = Money(state.repo)
    val today = rememberToday()
    val motionOn = LocalMotionOn.current
    val ease = remember(skin) { skinEase(skin) }
    val scope = rememberCoroutineScope()

    var refresh by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    var paying by remember { mutableStateOf<Invoice?>(null) }

    val ready = state.repo.isReady()
    val failed = state.repo.loadError()
    val unreadable = state.repo.couldNotRead()

    // الفواتير = سطر لكل مريض دخل النهاردة. القراية من `patients()` زي شاشة الحسابات
    // بالحرف، ومربوطة بـ`revision` عشان أي دفعة تتسجل تعيد حساب الصف.
    val invoices = remember(state.revision, refresh, ready, today) {
        if (ready) todaysInvoices(state, money, today) else emptyList()
    }
    // مجاميع النهاردة من `Money` — الشاشة مابتجمعش مبالغ بنفسها.
    val totals = remember(state.revision, refresh, ready, today) {
        if (ready) money.periodTotals(today, today) else null
    }
    val collected = totals?.collected ?: 0L
    // «مستحق» = اللي لسه على مرضى النهاردة في حساباتهم، و«إجمالي» = فواتير النهاردة —
    // الاتنين من `Money`، ومش `charged − collected` (اللي كان بيطلع صفر والصفوف لسه عليها
    // فلوس، ٢/١).
    val dayTotals = remember(state.revision, refresh, ready, today) {
        if (ready) money.invoiceDayTotals(today) else null
    }
    val due = dayTotals?.due ?: 0L
    val total = dayTotals?.total ?: 0L
    val dueCount = invoices.count { it.due > 0L }

    // ---- حركة العملة: من الزرار اللي اتداس للمحفظة ----
    val fly = remember { Animatable(0f) }
    val pulse = remember { Animatable(1f) }
    var flyFrom by remember { mutableStateOf(Offset.Zero) }
    var walletAt by remember { mutableStateOf(Offset.Zero) }
    var boxAt by remember { mutableStateOf(Offset.Zero) }

    // **ألفا الدخول مالهاش تنزل تحت `Motion.ALPHA_FLOOR`** (SPEC 2.7: ٠٫٣٥ → ١، مش ٠ → ١)،
    // والمدة مقصوصة على `Motion.MAX_MS` زي أي انتقال تاني في التطبيق.
    val enter = remember { Animatable(if (motionOn) Motion.ALPHA_FLOOR else 1f) }
    LaunchedEffect(Unit) {
        if (motionOn) {
            enter.animateTo(
                1f,
                tween(skin.motion.screenMs.coerceAtMost(Motion.MAX_MS), easing = ease)
            )
        }
    }

    // رسالة الحفظ بتختفي لوحدها — توست مش كارت بيفضل في نص الشاشة.
    LaunchedEffect(message) {
        if (message != null) {
            kotlinx.coroutines.delay(4000)
            message = null
        }
    }

    Box(Modifier.fillMaxSize().onGloballyPositioned { boxAt = it.boundsInRoot().topLeft }) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberKeptScroll("themedinvoices:1"))
                .screenBottomInset()
                .padding(
                    start = skin.shapes.bodySide,
                    end = skin.shapes.bodySide,
                    top = skin.shapes.bodyTop,
                    bottom = skin.shapes.bodyBottom
                )
                .graphicsLayer {
                    alpha = enter.value
                    translationY = (1f - enter.value) * 8.dp.toPx()
                }
        ) {
            ScreenHead(dueCount = dueCount, p = p)

            Spacer(Modifier.height(skin.shapes.bodyGap))

            MoneyCard(
                skin = skin,
                dark = dark,
                p = p,
                collected = collected,
                due = due,
                total = total,
                money = money,
                pulse = pulse.value,
                onWallet = { walletAt = it }
            )

            Spacer(Modifier.height(skin.shapes.bodyGap))

            when {
                failed != null || unreadable -> StateCard(
                    skin = skin,
                    dark = dark,
                    text = if (unreadable) {
                        "مفيش نت ومفيش حاجة محفوظة على التليفون.\nاتأكد من النت وجرّب تاني."
                    } else {
                        "الفواتير ما اتحمّلتش من السحابة.\nاتأكد من النت وجرّب تاني."
                    },
                    action = "جرّب تاني",
                    onAction = { refresh++ }
                )

                !ready -> StateCard(
                    skin = skin,
                    dark = dark,
                    text = "بيتم التحميل…",
                    action = null,
                    onAction = {}
                )

                invoices.isEmpty() -> StateCard(
                    skin = skin,
                    dark = dark,
                    text = "مفيش فواتير النهاردة لسه.",
                    action = null,
                    onAction = {}
                )

                else -> invoices.forEachIndexed { index, invoice ->
                    InvoiceLine(
                        invoice = invoice,
                        skin = skin,
                        dark = dark,
                        money = money,
                        onOpen = { state.open(Route.PatientFile(invoice.patient.id)) },
                        onPay = { from ->
                            flyFrom = from
                            paying = invoice
                        }
                    )
                    if (index != invoices.lastIndex) Spacer(Modifier.height(INVOICE_GAP.dp))
                }
            }
        }

        // العملة الطايرة — فوق كل حاجة، وبتتحرك على transform بس.
        if (motionOn && fly.value > 0.001f) {
            val lift = with(LocalDensity.current) { 26.dp.toPx() }
            val pop = with(LocalDensity.current) { 8.dp.toPx() }
            val from = flyFrom - boxAt
            val to = walletAt - boxAt
            val dx = to.x - from.x
            val dy = to.y - from.y
            val t = fly.value
            val x = from.x + dx * t
            // قوس النموذج: تصعد 8px الأول، وبعدين تعبر وتنزل — مش خط مستقيم.
            val arc = -lift * sin(PI.toFloat() * t) - pop * (1f - t)
            val y = from.y + dy * (0.2f + 0.8f * t) + arc
            val scale = if (t < 0.15f) lerpF(0.6f, 1f, t / 0.15f) else lerpF(1f, 0.45f, (t - 0.15f) / 0.85f)
            val alpha = if (t < 0.15f) t / 0.15f else lerpF(1f, 0.15f, (t - 0.15f) / 0.85f)
            Box(
                Modifier
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .size(COIN.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .clip(CircleShape)
                    .background(p.accent),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .border(2.dp, accentInk(p, dark), CircleShape)
                )
            }
        }

        // توست الحفظ — الحافة من الثيم (`SkinShapes.toast`)، و100dp من تحت (رقم النموذج).
        val toast = message
        if (toast != null) {
            Box(Modifier.fillMaxSize().padding(bottom = TOAST_FROM_BOTTOM.dp), contentAlignment = Alignment.BottomCenter) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(skin.shapes.toast))
                        .background(p.text.copy(alpha = 0.94f))
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(
                        toast,
                        fontSize = dpText(11.5f),
                        color = p.bg,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    val target = paying
    if (target != null) {
        PaymentDialog(
            state = state,
            presetPatientId = target.patient.id,
            onDismiss = { paying = null },
            onSaved = { msg ->
                paying = null
                refresh++
                message = msg
                if (motionOn) {
                    scope.launch {
                        fly.snapTo(0f)
                        fly.animateTo(1f, tween(COIN_MS, easing = ease))
                        fly.snapTo(0f)
                        // نبضة المحفظة لما العملة توصل: 1 ← 1.45 ← 0.92 ← 1.
                        pulse.snapTo(1f)
                        pulse.animateTo(1.45f, tween(120, easing = ease))
                        pulse.animateTo(0.92f, tween(180, easing = ease))
                        pulse.animateTo(1f, tween(160, easing = ease))
                    }
                }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// أرقام النموذج
// ---------------------------------------------------------------------------

/** صفوف الفواتير: المسافة 8، والحشو 9 فوق وتحت و11 يمين وشمال. */
private const val INVOICE_GAP = 8
private const val INVOICE_PAD_V = 9
private const val INVOICE_PAD_H = 11
private const val ROW_GAP = 8
private const val MAIN_GAP = 9

/** الخطوط — dp مش sp، فمقاس خط النظام مابيكسرش الكروت. */
private const val HEAD_TITLE = 19f
private const val HEAD_SUB = 11.5f
private const val MONEY_LABEL = 10.5f
private const val MONEY_BIG = 21f
private const val SPLIT_LABEL = 10f
private const val SPLIT_VALUE = 14f
private const val INV_NUM = 10f
private const val INV_NAME = 12.5f
private const val INV_SERVICE = 10f
private const val INV_AMOUNT = 12.5f
private const val CHIP_TEXT = 10f
private const val MINI_TEXT = 11f
private const val CARD_TEXT = 12.5f

/** شارة المحفظة 44×44 وأيقونتها 26؛ العملة 26؛ ومدة طيرانها 460ms. */
private const val BADGE = 44
private const val BADGE_ICON = 26
private const val COIN = 26
// طيران العملة: سقف التطبيق `Motion.MAX_MS` — مفيش حركة أطول منه (SPEC 2.7).
private const val COIN_MS = Motion.MAX_MS
private const val CHECK_ICON = 13
private const val PAY_ICON = 15
private const val TOAST_FROM_BOTTOM = 100

/**
 * فاتورة النهاردة لمريض واحد: فاتورة اليوم + اللي لسه على حسابه كله.
 *
 * **سطر لكل مريض، مش لكل زيارة** (٢/١): الدكتور بيحصّل من الشاشة دي، والرقم اللي بيهمّه
 * هو اللي لسه على المريض — «عليه ٧٠٠ قديم + ٩٠٠ النهاردة − دفع ٧٠٠ = ٩٠٠» — مش صافي
 * الزيارة لوحدها. الحساب كله في `Money` (`dayNet` و`dueOf`)، والشاشة بتعرض.
 */
private data class Invoice(
    val patient: Patient,
    /** مجموع صافي زيارات النهاردة بالقروش — «فاتورة النهاردة». */
    val amount: Long,
    /** اللي لسه على المريض في حسابه كله بالقروش — صفر معناها «مدفوع». */
    val due: Long,
    /** أسماء خدمات النهاردة، و«خدمة» لو مفيش بنود. */
    val service: String,
    val at: Instant
)

/**
 * فواتير النهاردة من بيانات التطبيق: سطر لكل مريض دخل النهاردة.
 *
 * **مفيش رقم فاتورة في التطبيق** (النموذج بيعرض `#1042`). الخانة بتعرض **وقت أول زيارة**
 * بدل الرقم: هو معرّف حقيقي وموجود، والنهاردة كلها في نفس اليوم فالتاريخ مايفرّقش.
 */
private fun todaysInvoices(state: AppState, money: Money, today: LocalDate): List<Invoice> {
    val day = Fmt.date(today)
    return state.repo.patients().mapNotNull { patient ->
        val visits = state.repo.visitsOf(patient.id).filter { Fmt.date(it.at) == day }
        if (visits.isEmpty()) return@mapNotNull null
        Invoice(
            patient = patient,
            amount = money.dayNet(patient.id, today),
            due = money.dueOf(patient.id),
            service = visits.flatMap { it.services }
                .joinToString(" + ") { it.name }
                .ifBlank { "خدمة" },
            at = visits.minOf { it.at }
        )
    }.sortedByDescending { it.at }
}

// ---------------------------------------------------------------------------
// الأجزاء
// ---------------------------------------------------------------------------

/** «الفواتير» و«3 فواتير مستحقة» — عنوان 19/700 وتحته 11.5 خافت. */
@Composable
private fun ScreenHead(dueCount: Int, p: Palette) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "الفواتير",
                fontSize = dpText(HEAD_TITLE),
                fontWeight = FontWeight.Bold,
                color = p.text
            )
            Text(
                Ar.count(
                    dueCount,
                    "مفيش فواتير مستحقة",
                    "فاتورة واحدة مستحقة",
                    "فاتورتين مستحقتين",
                    "فواتير مستحقة",
                    "فاتورة مستحقة"
                ),
                modifier = Modifier.padding(top = 2.dp),
                fontSize = dpText(HEAD_SUB),
                color = p.muted
            )
        }
    }
}

/**
 * كارت الفلوس: المحصل النهاردة (21/700) وشارة المحفظة، وتحته فاصل، وخانتين:
 * مستحق وإجمالي.
 */
@Composable
private fun MoneyCard(
    skin: Skin,
    dark: Boolean,
    p: Palette,
    collected: Long,
    due: Long,
    total: Long,
    money: Money,
    pulse: Float,
    onWallet: (Offset) -> Unit
) {
    InvoiceCard(skin = skin, dark = dark, p = p) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // شارة المحفظة: 44×44، أكسنت 16%، أيقونة 26. النبضة على transform بس.
            Box(
                Modifier
                    .size(BADGE.dp)
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                    }
                    .clip(RoundedCornerShape(skin.shapes.button + 2.dp))
                    .background(p.accent.copy(alpha = 0.16f))
                    .onGloballyPositioned { onWallet(it.boundsInRoot().center) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_wallet),
                    contentDescription = null,
                    modifier = Modifier.size(BADGE_ICON.dp),
                    tint = p.accent
                )
            }
            Column {
                Text("محصل النهاردة", fontSize = dpText(MONEY_LABEL), color = p.muted)
                Text(
                    Money.numOf(collected) + " ج.م",
                    fontSize = dpText(MONEY_BIG),
                    fontWeight = FontWeight.Bold,
                    color = p.text
                )
            }
        }

        // الفاصل + الخانتين (النموذج: حد 1px فوق الخانتين وحشو 10).
        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .height(1.dp)
                .background(p.line)
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SplitCell("مستحق", Money.numOf(due), p, Modifier.weight(1f))
            // الاسم «فواتير النهاردة» مش «إجمالي»: جنبه «محصل النهاردة» و«مستحق» من حسابات
            // مختلفة (كاش النهاردة / أرصدة المرضى)، فـ«إجمالي» كانت بتقول إن ٧٠٠ + ٩٠٠ = ٩٠٠
            // (٢/١). الأرقام زي ما هي — الاسم بس.
            SplitCell("فواتير النهاردة", Money.numOf(total), p, Modifier.weight(1f))
        }
    }
}

@Composable
private fun SplitCell(label: String, value: String, p: Palette, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, fontSize = dpText(SPLIT_LABEL), color = p.muted)
        Text(
            value + " ج.م",
            fontSize = dpText(SPLIT_VALUE),
            fontWeight = FontWeight.Bold,
            color = p.text
        )
    }
}

/**
 * صف فاتورة: الرقم/الوقت، الاسم والخدمة، المبلغ، وبعدهم شيبس «مدفوع» أو «بدون حساب»
 * أو زرار «تسجيل دفع». الصف كله بيفتح ملف المريض (زي النموذج)، والزرار لوحده بيسجل الدفعة.
 */
@Composable
private fun InvoiceLine(
    invoice: Invoice,
    skin: Skin,
    dark: Boolean,
    money: Money,
    onOpen: () -> Unit,
    onPay: (Offset) -> Unit
) {
    val p = LocalPalette.current
    // «مدفوع» معناها الحساب كله اتسدد — مش «الزيارة دي صافيها صفر» (٢/١).
    val paid = invoice.due <= 0L
    // فاتورة النهاردة صفر والحساب مش عليه حاجة: مفيش مبلغ اتقفل، فالسطر «بدون حساب»
    // بلون محايد مش شارة خضرا (٢/١). «مدفوع» بتفضل لما يكون فيه فاتورة بفلوس اتقفلت.
    val noBill = paid && invoice.amount <= 0L
    val shape = RoundedCornerShape(skin.shapes.card)
    var payAt by remember { mutableStateOf(Offset.Zero) }

    InvoiceCard(skin = skin, dark = dark, p = p, padding = 0.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = INVOICE_PAD_H.dp, vertical = INVOICE_PAD_V.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ROW_GAP.dp)
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .clip(shape)
                    .skinClickable(motion = skin.motion, onClick = onOpen),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MAIN_GAP.dp)
            ) {
                Text(
                    Fmt.time(invoice.at),
                    fontSize = dpText(INV_NUM),
                    color = p.muted,
                    maxLines = 1
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        invoice.patient.name,
                        fontSize = dpText(INV_NAME),
                        fontWeight = FontWeight.Bold,
                        color = p.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        invoice.service,
                        fontSize = dpText(INV_SERVICE),
                        color = p.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    // اللي لسه على المريض لما يختلف عن فاتورة النهاردة (دين قديم أو دفعة
                    // جزئية): الرقم اللي بيتحصّل عليه لازم يبان في السطر (٢/١).
                    if (invoice.due > 0L && invoice.due != invoice.amount) {
                        Text(
                            "عليه " + Money.numOf(invoice.due) + " ج.م",
                            fontSize = dpText(INV_SERVICE),
                            color = p.danger,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    Money.numOf(invoice.amount) + " ج.م",
                    fontSize = dpText(INV_AMOUNT),
                    fontWeight = FontWeight.Bold,
                    // المدفوع مكتوب بلون خافت — الرقم موجود، والحالة هي اللي بتتكلم.
                    color = if (paid) p.muted else p.text,
                    maxLines = 1
                )
            }

            if (noBill) {
                NoBillChip(skin = skin, p = p)
            } else if (paid) {
                PaidChip(skin = skin, p = p)
            } else {
                PayButton(
                    skin = skin,
                    p = p,
                    dark = dark,
                    onPlaced = { payAt = it },
                    onClick = { onPay(payAt) }
                )
            }
        }
    }
}

/**
 * شيبس حالة السطر — نفس المقاس بالحرف للحالتين، واللون بس هو اللي بيفرق:
 * «مدفوع» أخضر (`ok`) بأيقونة صح، و«بدون حساب» محايد (`muted`) من غير أيقونة.
 *
 * خلفية 16%، حد 35%، ونص اللون ممزوج بالحبر — نفس أرقام النموذج في الحالتين.
 */
@Composable
private fun MoneyChip(skin: Skin, p: Palette, text: String, tint: Color, icon: Int?) {
    val ink = lerp(tint, p.text, 0.15f)
    val shape = RoundedCornerShape(skin.shapes.chip)
    Row(
        Modifier
            .clip(shape)
            .background(tint.copy(alpha = 0.16f))
            .border(skin.shapes.borderWidth, tint.copy(alpha = 0.35f), shape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(CHECK_ICON.dp),
                tint = ink
            )
        }
        Text(text, fontSize = dpText(CHIP_TEXT), fontWeight = FontWeight.Bold, color = ink, maxLines = 1)
    }
}

/** شيبس «مدفوع»: فيه مبلغ اتقفل والحساب اتسدد. */
@Composable
private fun PaidChip(skin: Skin, p: Palette) =
    MoneyChip(skin = skin, p = p, text = "مدفوع", tint = p.ok, icon = R.drawable.ic_check)

/**
 * شيبس «بدون حساب»: زيارة صفر مفيش عليها فلوس. **لون محايد مش أخضر** — «مدفوع» بتوعد
 * إن فيه مبلغ اتقفل، والسطر ده مفيش فيه مبلغ من الأصل (٢/١).
 */
@Composable
private fun NoBillChip(skin: Skin, p: Palette) =
    MoneyChip(skin = skin, p = p, text = "بدون حساب", tint = p.muted, icon = null)

/**
 * زرار «تسجيل دفع»: `.btn` في النموذج — حشو 6/10، أيقونة 15.
 *
 * التعبئة والحبر والحد والظل من `Skin.button` (اللي متملّي من `--accent` +
 * `--accent-ink` + `--btn-border` + `--btn-shadow`). `null` = لون التطبيق الحالي.
 */
@Composable
private fun PayButton(
    skin: Skin,
    p: Palette,
    dark: Boolean,
    onPlaced: (Offset) -> Unit,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(skin.shapes.button)
    val btn = skin.button
    val fill = btn?.bg ?: p.accent
    val ink = btn?.ink ?: accentInk(p, dark)
    Row(
        Modifier
            .onGloballyPositioned { onPlaced(it.boundsInRoot().center) }
            // ظل الزرار من الثيم قبل القص عشان يبان بره (نفس ما الرئيسية بتعمل).
            // ظل الزرار بشكله من الثيم (`skinButtonShadow`): توهج للذهبي/نيون،
            // إزاحة صلبة لجريء، شفة لبابلّي — مش `shadow(8.dp)` بلون بس.
            .skinButtonShadow(btn, shape)
            .clip(shape)
            .background(fill)
            .then(
                if (btn != null && btn.border != null)
                    Modifier.border(skin.shapes.borderWidth, btn.border, shape) else Modifier
            )
            .skinClickable(motion = skin.motion, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_payments),
            contentDescription = null,
            modifier = Modifier.size(PAY_ICON.dp),
            tint = ink
        )
        Text("تسجيل دفع", fontSize = dpText(MINI_TEXT), fontWeight = FontWeight.Bold, color = ink, maxLines = 1)
    }
}

/** كارت الشاشة: نفس شكل الكارت في الثيم — زجاج، مسطّح، أو بظل صلب بإزاحة. */
@Composable
private fun InvoiceCard(
    skin: Skin,
    dark: Boolean,
    p: Palette,
    modifier: Modifier = Modifier,
    padding: Dp = skin.shapes.cardPadding,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(skin.shapes.card)
    val edge = (if (dark) skin.shapes.hairlineDark else skin.shapes.hairline) ?: p.line
    // الزجاجي بيبان زجاج بس لو السطح شفاف شوية؛ المسطّح والجريء سطح مصمت.
    val surface = when (skin.cardStyle) {
        CardStyle.GLASS -> p.surface.copy(alpha = if (dark) p.surface.alpha * skin.cardFillAlpha else 1f)
        else -> p.surface
    }
    val base = modifier.fillMaxWidth()
    // **الظل من الثيم** (`Skin.cardShadow`): ارتفاعه ولونه، مش جدول هنا.
    // `null` (هادي) = مفيش ظل · `CardStyle.HARD` (جريء) = ظل صلب بإزاحة بدون تمويه.
    val shadowSpec = skin.cardShadow
    val shaded = when {
        shadowSpec == null -> base
        skin.cardStyle == CardStyle.HARD -> base.drawBehind {
            val offX = shadowSpec.offsetX.dp.toPx()
        val offY = shadowSpec.offsetY.dp.toPx()
            drawRoundRect(
                color = shadowSpec.color,
                topLeft = Offset(offX, offY),
                size = size,
                cornerRadius = CornerRadius(skin.shapes.card.toPx(), skin.shapes.card.toPx())
            )
        }
        else -> base.shadow(
            elevation = shadowSpec.blur.dp,
            shape = shape,
            clip = false,
            ambientColor = shadowSpec.color,
            spotColor = shadowSpec.color
        )
    }
    Box(
        shaded
            .clip(shape)
            .background(surface, shape)
            .themedTopLine(skin)
            .border(skin.shapes.borderWidth, edge, shape)
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}

/** حالة الشاشة (تحميل / خطأ / فاضي) في كارت بنفس الشكل — زي أي كارت تاني. */
@Composable
private fun StateCard(
    skin: Skin,
    dark: Boolean,
    text: String,
    action: String?,
    onAction: () -> Unit
) {
    val p = LocalPalette.current
    InvoiceCard(skin = skin, dark = dark, p = p) {
        Text(text, fontSize = dpText(CARD_TEXT), color = p.text)
        if (action != null) {
            Text(
                action,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(skin.shapes.chip))
                    .skinClickable(motion = skin.motion, onClick = onAction),
                fontSize = dpText(MINI_TEXT),
                fontWeight = FontWeight.Bold,
                color = p.primary
            )
        }
    }
}

// ---------------------------------------------------------------------------
// مساعدات
// ---------------------------------------------------------------------------

/**
 * خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`).
 *
 * النموذج بيرسمه `inset 0 1px 0` — سطر واحد رفيع على الحرف العلوي، مش لمعة بتتحرك.
 * `null` = مفيش خط، وده حال خمسة ثيمات.
 */
private fun Modifier.themedTopLine(skin: Skin): Modifier {
    val ink = skin.glass.cardTopLine ?: return this
    return drawBehind {
        drawLine(
            color = ink,
            start = Offset(0f, 0.5.dp.toPx()),
            end = Offset(size.width, 0.5.dp.toPx()),
            strokeWidth = 1.dp.toPx()
        )
    }
}

/** مقاس خط بالـdp: `fontScale` مش بيكبّر الكروت. */
@Composable
private fun dpText(value: Float): TextUnit =
    with(LocalDensity.current) { value.dp.toSp() }

/** حبر فوق الأكسنت: غامق على الأكسنت الفاتح، وأبيض على الغامق. */
private fun accentInk(p: Palette, dark: Boolean): Color =
    if (p.accent.luminance() > 0.30f) (if (dark) p.bg else p.text) else p.onFill

private fun lerpF(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction.coerceIn(0f, 1f)

/** منحنى الثيم — نفس `--ease` في النموذج. */
private fun skinEase(skin: Skin): Easing {
    val e = skin.easing ?: return CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
    return CubicBezierEasing(e.x1, e.y1, e.x2, e.y2)
}

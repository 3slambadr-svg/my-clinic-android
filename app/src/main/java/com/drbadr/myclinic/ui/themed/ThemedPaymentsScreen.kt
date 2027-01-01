package com.drbadr.myclinic.ui.themed

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.PaymentConflicts
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.loadError
import com.drbadr.myclinic.core.patientMatches
import com.drbadr.myclinic.core.stampForEntry
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.PaymentResult
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.UnsavedChangesDialog
import com.drbadr.myclinic.ui.recordPayment
import com.drbadr.myclinic.ui.rememberDirtyGuard
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.rememberToday
import com.drbadr.myclinic.ui.rememberWriteAttempt
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.screenEdgeInset
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.iconFor
import com.drbadr.myclinic.ui.skins.skinClickable
import com.drbadr.myclinic.ui.writeLabel
import com.drbadr.myclinic.ui.writeStateOf
import com.drbadr.myclinic.ui.writeStatesOf
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.delay

/**
 * «المدفوعات» بالشكل الجديد — ملف واحد، والشاشة الحالية مالمساهاش.
 *
 * الشكل من نموذج «الفواتير»: كارت الأرقام فوق (رقم كبير + رقمين تحته)، وتحته صفوف
 * كل واحدة كارت لوحدها: الاسم وسطره، المبلغ، والشيبس. كل الأرقام من المواصفة
 * المرفقة (`theme-design-spec`)، وكل لون من [Palette] أو من حقول [Skin].
 *
 * **الوظيفة زي ما هي بالحرف:** نفس الـstate، ونفس الإجراءات: دفعة جديدة، التقرير،
 * تحديث، مسح دفعة (بتأكيد)، «جرّب تاني» للكتابة اللي فشلت، وسطور الحالة (اتحفظ /
 * في الطابور / متعارضة / القرص رفض) بنفس جملها. اللي بيتغيّر الشكل بس.
 *
 * **مفيش زرار جديد:** النموذج فيه «تسجيل دفع» جوه كل صف فاتورة؛ الشاشة دي صفوفها
 * دفعات اتسجلت خلاص، فالإجراء الموجود فيها هو «+ دفعة» فوق — والصف مافيهوش زرار
 * تحصيل. الحاجة دي مذكورة في تقرير التسليم.
 */

// ---- أرقام المواصفة (CSS px = dp على 390dp) ----
private const val TITLE_DP = 19f        // عنوان شاشة 19/700
/** عدد الصفوف في الصفحة الواحدة من قايمة المدفوعات (٢/١). */
private const val PAGE_SIZE = 40

private const val HERO_NUM_DP = 21f     // مبلغ كبير 21/700
private const val CARD_TITLE_DP = 13.5f // عنوان كارت 13.5/700
private const val ROW_TITLE_DP = 13f    // عنوان صف 12.5–13/700
private const val BODY_DP = 13.5f       // جسم 13.5/400
private const val LABEL_DP = 10.5f      // تسمية 10.5–11/400
private const val CAPTION_DP = 10f      // تعليق 10/400
private const val CHIP_DP = 10f         // شيبس 10/700
private const val UNIT_DP = 12f         // «ج.م» جنب الرقم

// ---- حشو المواصفة ----
private val ROW_PAD_V = 9.dp            // صف فاتورة: 9 عمودي / 11 أفقي
private val ROW_PAD_H = 11.dp
private val ROW_MIN_H = 54.dp           // ارتفاع صف الفاتورة ~54

/** الوضع الليلي من اللوحة نفسها: الخلفية الغامقة علامة مؤكدة، مش تخمينًا. */
private fun isDarkOf(p: Palette): Boolean = p.bg.luminance() < 0.5f

/**
 * الخط بالـdp: `Dp.toSp()` بيقسم على `fontScale`، فالنتيجة على الشاشة = نفس رقم
 * الـdp مهما كان مقاس خط النظام. ده شرط العقد: «الخطوط بـdp مش sp» — الشيبس
 * والأرقام في كارت الفلوس مابتتكسرش لما الدكتور يكبّر خط الموبايل.
 */
@Composable
private fun fs(size: Float): TextUnit = with(LocalDensity.current) { size.dp.toSp() }

@Composable
private fun tStyle(size: Float, weight: FontWeight, color: Color): TextStyle =
    TextStyle(fontSize = fs(size), fontWeight = weight, color = color, lineHeight = fs(size + 4f))

/**
 * لون حد الشعرة: من الثيم، ولو الثيم ماقالش، خط اللوحة.
 *
 * (كان فوقه هنا جدول `buttonRadius` لكل ثيم — اتشال، لأن `SkinShapes` بقى فيه حقل
 * للزرار (`button`) وكل ثيم بياخد رقمه من السكين نفسه.)
 */
private fun hairlineOf(skin: Skin, p: Palette, dark: Boolean): Color =
    (if (dark) skin.shapes.hairlineDark ?: skin.shapes.hairline else skin.shapes.hairline) ?: p.line

/**
 * خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`) — البروتوتايب بيرسمه
 * `inset 0 1px 0`: سطر واحد رفيع على الحرف العلوي، مش لمعة بتتحرك.
 */
private fun Modifier.themedTopLine(skin: Skin): Modifier {
    val ink = skin.glass.cardTopLine ?: return this
    return drawBehind {
        drawRect(color = ink, topLeft = Offset.Zero, size = Size(size.width, 1.dp.toPx()))
    }
}

/**
 * كارت الثيم.
 *
 * طريقة الرسم من [CardStyle]: زجاج/ناعم = ظل من الثيم وحد شعرة، مسطّح = حد من غير
 * ظل، صلب = حد تقيل وظل بإزاحة (زي «جريء»). **الظل والحواف وسُمك الحد كلهم من
 * التوكنز** (`Skin.cardShadow` · `shapes.card` · `shapes.borderWidth`) زي الرئيسية
 * المتثيمة — مفيش جدول أرقام ولا ألوان في الملف.
 */
@Composable
private fun ThemedCard(
    skin: Skin,
    modifier: Modifier = Modifier,
    radius: Dp = skin.shapes.card,
    padding: Dp = skin.shapes.cardPadding,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalPalette.current
    val dark = isDarkOf(p)
    val shape = RoundedCornerShape(radius)
    val borderColor = hairlineOf(skin, p, dark)
    val bw = skin.shapes.borderWidth
    // الزجاجي بيبان زجاج بس لو السطح شفاف شوية؛ المسطّح والجريء سطح مصمت.
    val surface = when (skin.cardStyle) {
        CardStyle.GLASS -> p.surface.copy(alpha = if (dark) p.surface.alpha * skin.cardFillAlpha else 1f)
        else -> p.surface
    }
    val sh = skin.cardShadow
    val hard = skin.cardStyle == CardStyle.HARD
    if (hard && sh != null) {
        // الظل الصلب بيتزح بمقدار الثيم (`Skin.cardShadow`) لبرّه، فالحاوية بتسيب له المساحة.
        val offX = sh.offsetX.dp
        val offY = sh.offsetY.dp
        Box(modifier.padding(end = offX, bottom = offY)) {
            Box(Modifier.matchParentSize().offset(offX, offY).background(sh.color, shape))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(surface)
                    .themedTopLine(skin)
                    .border(bw, borderColor, shape)
                    .padding(padding),
                content = content
            )
        }
    } else {
        Column(
            modifier
                .then(
                    if (sh != null) Modifier.shadow(
                        elevation = sh.blur.dp,
                        shape = shape,
                        clip = false,
                        ambientColor = sh.color,
                        spotColor = sh.color
                    ) else Modifier
                )
                .clip(shape)
                .background(surface)
                .themedTopLine(skin)
                .border(bw, borderColor, shape)
                .padding(padding),
            content = content
        )
    }
}

/** شكل الزرار في الشاشة: مليان بالأكسنت، أو شفاف بحد، أو أحمر. */
private enum class PayBtnKind { FILL, GHOST, DANGER }

/**
 * زرار الثيم: نصف القطره من الثيم (`shapes.button`)، والضغط بإحساس الثيم
 * (`skinClickable`)، والحد من `shapes.borderWidth` — فالحد التقيل بتاع «جريء»
 * (2dp) جاي من التوكن، مش من رقم مكتوب هنا.
 */
@Composable
private fun ThemedButton(
    skin: Skin,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: PayBtnKind = PayBtnKind.FILL,
    enabled: Boolean = true,
    maxLines: Int = 1
) {
    val p = LocalPalette.current
    val btn = skin.button
    val shape = RoundedCornerShape(skin.shapes.button)
    val hard = skin.cardStyle == CardStyle.HARD
    val bg = when (kind) {
        PayBtnKind.FILL -> if (!enabled) p.surface2 else btn?.bg ?: p.primary
        PayBtnKind.GHOST -> Color.Transparent
        PayBtnKind.DANGER -> Color.Transparent
    }
    val ink = when (kind) {
        PayBtnKind.FILL -> if (!enabled) p.muted else btn?.ink ?: p.onFill
        PayBtnKind.GHOST -> p.text
        PayBtnKind.DANGER -> p.danger
    }
    val borderColor = when {
        kind == PayBtnKind.FILL -> btn?.border ?: if (hard) p.text else Color.Transparent
        hard -> p.text
        kind == PayBtnKind.GHOST -> p.line
        else -> p.danger.copy(alpha = 0.45f)
    }
    // ظل الزرار من `Skin.button`. شكل الظل (تمويه/إزاحة) لسه مفيش له توكن،
    // فبيترسم `shadow(8.dp)` زي الرئيسية و«الفواتير»؛ هندسة `--btn-shadow`
    // في النموذج (٣px في «جريء» مثلًا) مستنية `ButtonShadow`.
    Box(
        modifier
            .then(
                Modifier.skinButtonShadow(if (kind == PayBtnKind.FILL) btn else null, shape)
            )
            .clip(shape)
            .background(bg)
            .border(skin.shapes.borderWidth, borderColor, shape)
            .skinClickable(enabled = enabled, onClick = onClick)
            .defaultMinSize(minHeight = 40.dp)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = tStyle(BODY_DP, FontWeight.Bold, ink),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** شيبس الحالة — نفس مقاسات المواصفة: حشو 4/8، خط 10/700، ونصف قطر الشيبس. */
@Composable
private fun ThemedChip(
    skin: Skin,
    label: String,
    bg: Color,
    border: Color,
    ink: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .clip(RoundedCornerShape(skin.shapes.chip))
            .background(bg)
            .border(skin.shapes.borderWidth, border, RoundedCornerShape(skin.shapes.chip))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(label, style = tStyle(CHIP_DP, FontWeight.Bold, ink), maxLines = 1)
    }
}

/** المبلغ والوحدة: الرقم بالحجم الكبير و«ج.م» أصغر جنبه — نفس قاعدة الشاشات. */
@Composable
private fun AmountText(
    money: Money,
    piasters: Long,
    amountDp: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val text = money.text(piasters)
    val unit = " ج.م"
    val amount = if (text.endsWith(unit)) text.dropLast(unit.length) else text
    Row(modifier, verticalAlignment = Alignment.Bottom) {
        Text(amount, style = tStyle(amountDp, FontWeight.Bold, color), maxLines = 1)
        Text(unit, style = tStyle(UNIT_DP, FontWeight.Bold, color), maxLines = 1)
    }
}

/**
 * الشاشة.
 *
 * التوقيع زي الشاشة الحالية بالحرف: `state` بس — مفيش callbacks جديدة، ومفيش
 * منطق جديد. `skin` افتراضيًا اللي في الشجرة.
 */
@Composable
fun ThemedPaymentsScreen(
    state: AppState,
    skin: Skin = LocalSkin.current
) {
    val p = LocalPalette.current
    val dark = isDarkOf(p)
    // «هادي» جسمه أوسع (16/16/22 والمسافة 16) — من `shapes.body*` نفسه.
    val sidePad = skin.shapes.bodySide
    val topPad = skin.shapes.bodyTop
    val gap = skin.shapes.bodyGap

    // نفس بوابة الشاشة الحالية: المساعد من غير «الحسابات» بيشوف نفس السطر.
    if (!state.identity.can("accounts")) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            ThemedCard(skin) {
                Text("الفلوس دي صلاحية المدير", style = tStyle(16f, FontWeight.Bold, p.text))
                Spacer(Modifier.height(6.dp))
                Text(
                    "المدفوعات والمبالغ مش بتظهر للمساعدين — نفس قاعدة صفحة الويب.",
                    style = tStyle(BODY_DP, FontWeight.Normal, p.muted)
                )
            }
        }
        return
    }

    val money = Money(state.repo)
    val today = rememberToday()
    var showNew by rememberSaveable { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }
    var checks by remember { mutableStateOf(0) }
    var deleting by remember { mutableStateOf<Pair<String, String>?>(null) }

    val ready = state.repo.isReady()
    val failed = state.repo.loadError()
    val couldNotRead = state.repo.couldNotRead()
    val todayTotals = remember(state.revision, refresh) { money.collectedOn(today) }
    val monthTotals = remember(state.revision, refresh) { money.collectedThisMonth(today) }
    // **خريطة مرضى مرة واحدة، مش بحث لكل دفعة** (١/١، عطل «المدفوعات»):
    // `repo.patient(id)` = `patientList.firstOrNull { it.id == id }` — **لفة كاملة على
    // كل المرضى لكل نداء**. الشاشة كانت بتناديها **مرة لكل دفعة**، يعني
    // O(الدفعات × المرضى) **على الـmain thread جوه الرسمة**. مع بيانات سنين
    // (دفعات كتير × مرضى كتير) ده بيقفل الواجهة — وده اللي الدكتور شافه: «يقف
    // ويقطع ويقفل». الخريطة بتخلّيها O(الدفعات + المرضى).
    val rows = remember(state.revision, refresh) {
        val byId = state.repo.patients().associateBy { it.id }
        state.repo.payments()
            .map { pay -> byId[pay.patientId] to pay }
            .sortedByDescending { (_, pay) -> pay.at }
    }

    // **حالة الكتابة لكل السطور بنداء واحد** (٢/١). كانت `writeStateOf` بتتنادى مرة لكل
    // صف **جوه الرسم**، وكل نداء بيفك تشفير الطابور مرتين (`pendingIds` + `pendingDeletes`):
    // ١٢٠ دفعة = ~٢٤٠ قراية و~٤٨٠ فك تشفير Keystore على الـmain thread وانت بتفتح
    // الشاشة، وبتتكرر مع كل رسمة. الخريطة بتتحسب مرة واحدة لكل تغيير، والصفوف بتقرا منها.
    val writeStates = remember(state.revision, refresh, checks) {
        writeStatesOf(state.repo, "payments", rows.map { it.second.id })
    }

    // **التعارضات مرة واحدة للشاشة** (٢/١): كانت `PaymentConflicts.all(context)` بتتنادى
    // جوه كل صف — ١٢٠ قراية SharedPreferences و١٢٠ `JSONArray` لنفس النص. الخريطة هنا
    // بتتحسب مرة، والصفوف بتسأل منها.
    val context = LocalContext.current
    // كم صف معروض دلوقتي — ٤٠ في المرة.
    var shown by rememberSaveable { mutableStateOf(PAGE_SIZE) }
    val conflictIds = remember(state.revision) {
        PaymentConflicts.all(context).mapTo(HashSet()) { it.paymentId }
    }
    val recorded = rows.count { !it.second.isVoided }

    // نفس مراجعة الكتابة اللي في الطابور: كام مرة محدودة وبعدها بتقف لوحدها.
    LaunchedEffect(refresh, checks) {
        val pending = rows.count { (_, pay) -> writeStates[pay.id] != WriteState.ACKED }
        if (pending > 0 && checks < 6) {
            delay(2500)
            checks++
            refresh++
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberKeptScroll("themed-payments:1"))
            .screenBottomInset()
            .padding(bottom = skin.shapes.bodyBottom)
            .testTag("payments_list")
    ) {
        // عنوان الشاشة وسطرها التحتي — نفس مكان العنوان في النموذج.
        Column(Modifier.fillMaxWidth().padding(start = sidePad, end = sidePad, top = topPad)) {
            Text("المدفوعات", style = tStyle(TITLE_DP, FontWeight.Bold, p.text))
            Spacer(Modifier.height(2.dp))
            Text(
                if (ready) Ar.paymentsRecorded(recorded) else "…",
                style = tStyle(LABEL_DP, FontWeight.Normal, p.muted)
            )
        }

        Spacer(Modifier.height(gap))

        // الإجراءات اللي على الشاشة من الأول: دفعة جديدة · التقرير · تحديث.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = sidePad),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemedButton(skin, "+ دفعة", onClick = { showNew = true }, modifier = Modifier.weight(1f))
            ThemedButton(skin, "التقرير", onClick = { state.open(Route.Reports) }, modifier = Modifier.weight(1f), kind = PayBtnKind.GHOST)
            ThemedButton(skin, "تحديث", onClick = { refresh++ }, modifier = Modifier.weight(1f), kind = PayBtnKind.GHOST)
        }

        Spacer(Modifier.height(gap))

        // كارت الأرقام: رقم كبير (محصل النهاردة) وتحته رقمين — زي كارت «الفواتير».
        ThemedCard(skin, modifier = Modifier.fillMaxWidth().padding(horizontal = sidePad)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("محصل النهاردة", style = tStyle(LABEL_DP, FontWeight.Normal, p.muted))
                    Spacer(Modifier.height(2.dp))
                    if (ready) {
                        AmountText(money, todayTotals.collected, HERO_NUM_DP, p.text)
                    } else {
                        Text("…", style = tStyle(HERO_NUM_DP, FontWeight.Bold, p.text))
                    }
                }
                // دايرة الأيقونة 38 — أيقونة بس، من غير أي كلام جنبها.
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(p.primaryWeak),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(iconFor(R.drawable.ic_wallet, skin.icons.set)),
                        contentDescription = null,
                        tint = p.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = hairlineOf(skin, p, dark))
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("دفعات النهاردة", style = tStyle(LABEL_DP, FontWeight.Normal, p.muted))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (ready) Ar.payments(todayTotals.payments) else "…",
                        style = tStyle(CARD_TITLE_DP, FontWeight.Bold, p.text),
                        maxLines = 1
                    )
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("تحصيل الشهر", style = tStyle(LABEL_DP, FontWeight.Normal, p.muted))
                    Spacer(Modifier.height(2.dp))
                    if (ready) {
                        AmountText(money, monthTotals.collected, CARD_TITLE_DP, p.text)
                        Text(
                            Ar.payments(monthTotals.payments),
                            style = tStyle(CAPTION_DP, FontWeight.Normal, p.muted),
                            maxLines = 1
                        )
                    } else {
                        Text("…", style = tStyle(CARD_TITLE_DP, FontWeight.Bold, p.text))
                    }
                }
            }
        }

        if (message != null) {
            Spacer(Modifier.height(gap))
            ThemedCard(skin, modifier = Modifier.fillMaxWidth().padding(horizontal = sidePad)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        message ?: "",
                        style = tStyle(BODY_DP, FontWeight.Normal, p.text),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    ThemedButton(skin, "تمام", onClick = { message = null }, kind = PayBtnKind.GHOST)
                }
            }
        }

        // حالة البيانات: تحميل / فشل / «مفيش نت ومفيش حاجة محفوظة» — بنفس جملها.
        if (!ready || couldNotRead) {
            Spacer(Modifier.height(gap))
            ThemedCard(skin, modifier = Modifier.fillMaxWidth().padding(horizontal = sidePad)) {
                Text(
                    when {
                        failed != null -> "البيانات ما اتحمّلتش من السحابة.\nاتأكد من النت وجرّب تاني."
                        couldNotRead -> "مفيش نت ومفيش حاجة محفوظة على التليفون.\nاتأكد من النت وجرّب تاني."
                        else -> "بيتم التحميل…"
                    },
                    style = tStyle(BODY_DP, FontWeight.Normal, if (failed != null || couldNotRead) p.danger else p.text)
                )
                if (failed != null || couldNotRead) {
                    Spacer(Modifier.height(8.dp))
                    ThemedButton(skin, "جرّب تاني", onClick = { refresh++ }, kind = PayBtnKind.GHOST)
                }
                if (rows.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "اللي مستني يتبعت — لسه ما وصلش للسحابة",
                        style = tStyle(CARD_TITLE_DP, FontWeight.Bold, p.text)
                    )
                }
            }
        } else if (rows.isEmpty()) {
            Spacer(Modifier.height(gap))
            ThemedCard(skin, modifier = Modifier.fillMaxWidth().padding(horizontal = sidePad)) {
                Text("مفيش دفعات مسجلة", style = tStyle(BODY_DP, FontWeight.Normal, p.text))
            }
        }

        // الصفوف: مجمّعة يوم بيوم زي الشاشة الحالية، وكل صف كارت لوحده زي النموذج.
        // **٤٠ في المرة** (٢/١): ١٢٠ صف بيتعملوا في أول فريم = أثقل حاجة في الشاشة.
        // الصفحة الأولى ٤٠، و«شوف المزيد» بتزيد ٤٠. الرقم في `rememberSaveable` عشان
        // مايرجعش لـ٤٠ لو الجهاز اتلف.
        var lastDay = ""
        rows.take(shown).forEach { (patient, pay) ->
            val day = Fmt.date(pay.at)
            if (day != lastDay) {
                lastDay = day
                Text(
                    day,
                    style = tStyle(LABEL_DP, FontWeight.Bold, p.muted),
                    modifier = Modifier.padding(start = sidePad + 2.dp, end = sidePad + 2.dp, top = 10.dp, bottom = 2.dp)
                )
            }
            ThemedPaymentRow(
                state = state,
                skin = skin,
                money = money,
                sidePad = sidePad,
                patientName = patient?.name ?: "—",
                pay = pay,
                write = writeStates[pay.id] ?: writeStateOf(state.repo, "payments", pay.id),
                conflicted = conflictIds.contains(pay.id),
                onRetry = { state.bumpRevision(); refresh++ },
                onDelete = { deleting = pay.id to (patient?.name ?: "—") }
            )
        }
        if (rows.size > shown) {
            Spacer(Modifier.height(10.dp))
            ThemedButton(
                skin,
                "عرض دفعات أقدم (" + (rows.size - shown) + ")",
                onClick = { shown += PAGE_SIZE },
                modifier = Modifier.fillMaxWidth().padding(horizontal = sidePad),
                kind = PayBtnKind.GHOST
            )
        }
    }

    val pendingDelete = deleting
    if (pendingDelete != null) {
        ThemedDeleteDialog(
            skin = skin,
            patientName = pendingDelete.second,
            onDismiss = { deleting = null },
            onConfirm = {
                val receipt = state.repo.deletePayment(pendingDelete.first)
                deleting = null
                state.bumpRevision()
                refresh++
                // ممنوع نقول «اتمسحت» قبل ما السطر يختفي فعلًا من المرآة.
                val stillThere = state.repo.patients().any { pt ->
                    state.repo.paymentsOf(pt.id).any { it.id == pendingDelete.first }
                }
                message = when {
                    stillThere -> "الدفعة ماتمسحتش — المستودع مارجعش تأكيد المسح"
                    receipt.state == WriteState.ACKED -> "الدفعة اتمسحت"
                    else -> "اتمسحت من الجهاز — والمسح مستني يتبعت"
                }
            }
        )
    }

    if (showNew) {
        ThemedPaymentDialog(
            state = state,
            skin = skin,
            presetPatientId = null,
            onDismiss = { showNew = false },
            onSaved = { msg ->
                showNew = false
                refresh++
                message = msg
            }
        )
    }
}

/**
 * صف دفعة واحدة.
 *
 * الشكل: الاسم وسطره (التاريخ · الطريقة · مين سجّلها) على اليمين، والمبلغ والشيبس
 * على الشمال — زي صف الفاتورة في النموذج. والسطر التاني بيظهر بس لما يكون فيه
 * حاجة تقال: الملاحظة، وحالة الكتابة، و«جرّب تاني»، والمسح.
 */
@Composable
private fun ThemedPaymentRow(
    state: AppState,
    skin: Skin,
    money: Money,
    sidePad: Dp,
    patientName: String,
    pay: Payment,
    write: WriteState,
    conflicted: Boolean,
    onRetry: () -> Unit,
    onDelete: () -> Unit
) {
    val p = LocalPalette.current
    val diskFailed = Outbox.lastPersistFailed && write != WriteState.ACKED
    val queuedNow = write != WriteState.ACKED

    val statusText = when {
        conflicted -> "متعارضة — راجع"
        diskFailed -> "الكتابة على التليفون فشلت — راجع مساحة الجهاز"
        else -> writeLabel(write)
    }
    val statusInk = when {
        conflicted || diskFailed -> p.danger
        write == WriteState.ACKED -> p.muted
        write == WriteState.QUEUED -> p.warn
        else -> p.danger
    }
    val showStatus = conflicted || diskFailed || write != WriteState.ACKED
    val canDelete = state.identity.can("delete")

    val meta = Fmt.dateTime(pay.at) + " · " + pay.method.label + " · سجّلها: " + pay.recordedBy.ifBlank { "—" }

    ThemedCard(
        skin = skin,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = sidePad, vertical = 5.dp)
            .semantics(mergeDescendants = true) {
                if (queuedNow) testTag = "queued_row"
            },
        // صف الفاتورة في النموذج: `.invoice { border-radius: var(--r-card) }` —
        // حافة الكارت مش حافة الشيبس.
        radius = skin.shapes.card,
        padding = 0.dp
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = ROW_MIN_H)
                .padding(horizontal = ROW_PAD_H, vertical = ROW_PAD_V)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        patientName,
                        style = tStyle(ROW_TITLE_DP, FontWeight.Bold, p.text),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        meta,
                        style = tStyle(CAPTION_DP, FontWeight.Normal, p.muted),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (pay.note.isNotBlank()) {
                        Text(
                            pay.note,
                            style = tStyle(CAPTION_DP, FontWeight.Normal, p.muted),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    // المبلغ ليه مكانه على أي خط: العلامة على صندوق حواليه.
                    Box(Modifier.testTag("row_amount")) {
                        AmountText(
                            money = money,
                            piasters = money.piasters(pay.amount),
                            amountDp = CARD_TITLE_DP,
                            color = if (pay.isVoided) p.muted else p.text
                        )
                    }
                    if (pay.isVoided) {
                        Spacer(Modifier.height(4.dp))
                        ThemedChip(
                            skin = skin,
                            label = "ملغاة",
                            bg = p.surface2,
                            border = p.line,
                            ink = p.muted
                        )
                    } else if (write == WriteState.ACKED && !conflicted && !diskFailed) {
                        Spacer(Modifier.height(4.dp))
                        ThemedChip(
                            skin = skin,
                            label = "اتحفظ",
                            bg = p.okWeak,
                            border = p.ok.copy(alpha = 0.4f),
                            ink = p.ok
                        )
                    }
                }
                // المسح بصلاحية `delete` وبيسأل الأول — أيقونة سلة في طرف الصف،
                // من غير أي كلام جنبها.
                if (canDelete) {
                    Spacer(Modifier.width(4.dp))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .skinClickable(onClick = onDelete)
                            .padding(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(iconFor(R.drawable.ic_trash, skin.icons.set)),
                            contentDescription = "مسح",
                            tint = p.danger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // سطر الحالة بيظهر بس لما يكون فيه حاجة تقال: في الطابور، فشلت،
            // متعارضة، أو القرص رفض. «اتحفظ» شيبس فوق — زي «مدفوع» في النموذج.
            if (showStatus) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        statusText,
                        style = tStyle(CAPTION_DP, FontWeight.Normal, statusInk),
                        modifier = Modifier.weight(1f),
                        maxLines = 2
                    )
                    // «جرّب تاني» بيبعت نفس المعرّف — نفس إجراء الشاشة الحالية.
                    if (write == WriteState.FAILED) {
                        Spacer(Modifier.width(6.dp))
                        ThemedButton(skin, "جرّب تاني", onClick = {
                            state.repo.retryWrite("payments", pay.id)
                            onRetry()
                        }, kind = PayBtnKind.GHOST)
                    }
                }
            }
        }
    }
}

/**
 * تأكيد المسح — نفس الجملة ونفس إجراء الشاشة الحالية.
 *
 * على `GlassAlertDialog` زي حوار حذف الدفعة في «الحسابات» وحوارات الرئيسية المتثيمة:
 * نفس اللوح، و`destructive = true` بيعلّم الحوار إنه بيمسح حاجة. الكارت اليدوي اللي
 * كان هنا (`Surface` + `shapes.card`) ماكانش بياخد `cardStyle` ولا خط الإضاءة.
 */
@Composable
private fun ThemedDeleteDialog(
    skin: Skin,
    patientName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val p = LocalPalette.current
    GlassAlertDialog(
        onDismissRequest = onDismiss,
        destructive = true,
        title = { Text("مسح الدفعة", style = tStyle(16f, FontWeight.Bold, p.text)) },
        text = {
            Text(
                "الدفعة هتتشال من حساب " + patientName + ". متأكد؟",
                style = tStyle(BODY_DP, FontWeight.Normal, p.text)
            )
        },
        confirmButton = {
            ThemedButton(skin, "احذف", onClick = onConfirm, kind = PayBtnKind.DANGER)
        },
        dismissButton = {
            ThemedButton(skin, "إلغاء", onClick = onDismiss, kind = PayBtnKind.GHOST)
        }
    )
}

/** حقل إدخال بشكل الثيم: نفس `OutlinedTextField` (فوكس وكيبورد وشكل الحقل)، بلون الثيم. */
@Composable
private fun ThemedField(
    skin: Skin,
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    val p = LocalPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, style = tStyle(CAPTION_DP, FontWeight.Normal, p.muted)) },
        modifier = modifier,
        singleLine = singleLine,
        shape = RoundedCornerShape(skin.shapes.button),
        textStyle = tStyle(BODY_DP, FontWeight.Normal, p.text)
    )
}

/**
 * حوار «+ دفعة» بشكل الثيم — نفس الخانات ونفس الحفظ بالحرف.
 *
 * المريض (بحث بالاسم أو الموبايل)، خدمة/متابعة، الزيارة اللي عليها باقي، المبلغ،
 * طريقة الدفع، التاريخ، الملاحظات، «دفع السعر كله»، والحفظ/الإلغاء. المبلغ لازم
 * أكبر من صفر، وممنوع «اتحفظ» قبل تأكيد الكتابة — كله زي الشاشة الحالية.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
internal fun ThemedPaymentDialog(
    state: AppState,
    skin: Skin,
    presetPatientId: String?,
    onDismiss: () -> Unit,
    onSaved: (String) -> Unit
) {
    val p = LocalPalette.current
    val money = Money(state.repo)
    val focus = LocalFocusManager.current
    var closedAfterSave by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var patientId by rememberSaveable { mutableStateOf(presetPatientId) }
    var amountText by rememberSaveable { mutableStateOf("") }
    val openedOn = rememberSaveable { LocalDate.now().toString() }
    var dateText by rememberSaveable { mutableStateOf(Fmt.date(LocalDate.parse(openedOn))) }
    var method by remember { mutableStateOf(PayMethod.CASH) }
    var note by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val attempt = rememberWriteAttempt("pay")
    var saving by rememberSaveable { mutableStateOf(false) }

    val patient = patientId?.let { state.repo.patient(it) }

    val unpaidVisits = patientId?.let { money.unpaidVisits(it) } ?: emptyList()
    val inFollowup = patientId != null && state.repo.followUps()
        .any { it.patientId == patientId && !it.done && !it.cancelled }
    var serviceMode by remember(patientId) {
        mutableStateOf(patientId != null && !inFollowup && unpaidVisits.isNotEmpty())
    }
    var visitId by remember(patientId) { mutableStateOf(unpaidVisits.firstOrNull()?.id ?: "") }

    if (!state.identity.can("accounts")) {
        Dialog(onDismissRequest = onDismiss) {
            Surface(color = p.surface, contentColor = p.text, shape = RoundedCornerShape(skin.shapes.card)) {
                Column(Modifier.padding(16.dp)) {
                    Text("دفعة جديدة", style = tStyle(16f, FontWeight.Bold, p.text))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "الحساب ده مش مسموح له بتسجيل دفعة. الدكتور يقدر يفعّل «الحسابات» من الإعدادات ← المستخدمين والصلاحيات.",
                        style = tStyle(BODY_DP, FontWeight.Normal, p.text)
                    )
                    Spacer(Modifier.height(12.dp))
                    ThemedButton(skin, "تمام", onClick = onDismiss, kind = PayBtnKind.GHOST)
                }
            }
        }
        return
    }

    if (closedAfterSave) return

    fun save() {
        if (saving) return
        if (patientId == null) {
            error = "اختار المريض"
            return
        }
        val date = payDateOf(dateText)
        if (date == null) {
            error = "التاريخ مش مفهوم — اكتبه زي 16/12/2026"
            return
        }
        val raw = amountText.trim()
        val amount = payAmountOf(raw)
        val problem = when {
            raw.isEmpty() -> "اكتب المبلغ"
            amount == 0.0 -> "المبلغ لازم أكبر من صفر"
            amount < 0.0 -> "المبلغ بالسالب مش دفعة — اكتب مبلغ موجب"
            !Money.isValidAmount(amount) -> "المبلغ أكبر من " + Money.textOf(Money.MAX_PIAASTERS) + " — راجع الرقم"
            else -> null
        }
        if (problem != null) {
            error = problem
            return
        }
        val at: Instant = stampForEntry(date, LocalDate.parse(openedOn), Instant.now())
        val chosenVisit = if (serviceMode) {
            unpaidVisits.firstOrNull { it.id == visitId } ?: unpaidVisits.firstOrNull()
        } else null
        val finalNote = when {
            chosenVisit != null -> note.trim().ifEmpty { "مع الزيارة" }
            note.trim().isEmpty() && inFollowup -> "متابعة"
            else -> note.trim()
        }
        if (!attempt.begin()) return
        saving = true
        when (val result = recordPayment(
            state, patientId, amount, method, at, finalNote, chosenVisit?.id ?: "",
            paymentId = attempt.id
        )) {
            is PaymentResult.Refused -> {
                error = result.cause
                attempt.end()
                saving = false
            }
            is PaymentResult.Recorded -> {
                focus.clearFocus()
                state.bumpRevision()
                closedAfterSave = true
                onSaved(
                    if (result.state == WriteState.ACKED) "الدفعة اتسجلت"
                    else "اتحفظ على الجهاز — مستني يتبعت للسحابة"
                )
            }
        }
    }

    val matches = if (query.isBlank()) emptyList() else state.repo.patients()
        .filter { pt -> patientMatches(query, pt.name, pt.phone) }
        .take(5)

    val guard = rememberDirtyGuard(
        (presetPatientId ?: "") to (patientId ?: ""),
        "" to query,
        "" to amountText,
        Fmt.date(LocalDate.parse(openedOn)) to dateText,
        PayMethod.CASH to method,
        "" to note,
    )

    val dialogNavBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Dialog(
        onDismissRequest = { guard.close(onDismiss) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(Modifier.fillMaxSize(), color = p.bg, contentColor = p.text) {
            Column(Modifier.fillMaxSize().imePadding().padding(bottom = dialogNavBottom + 8.dp)) {
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberKeptScroll("themed-payments:2"))
                        .screenEdgeInset()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .semantics { testTagsAsResourceId = true }
                ) {
                    Text("دفعة جديدة", style = tStyle(TITLE_DP, FontWeight.Bold, p.text))
                    Spacer(Modifier.height(6.dp))
                    error?.let {
                        Text(it, style = tStyle(BODY_DP, FontWeight.Normal, p.danger))
                        Spacer(Modifier.height(8.dp))
                    }
                    if (patient == null) {
                        Text(
                            "الدفعة بتتسجل على الحساب من غير خدمة.",
                            style = tStyle(CAPTION_DP, FontWeight.Normal, p.muted)
                        )
                        Spacer(Modifier.height(8.dp))
                        ThemedField(
                            skin = skin,
                            value = query,
                            onChange = { query = it },
                            label = "ابحث بالاسم أو الموبايل",
                            modifier = Modifier.fillMaxWidth().testTag("payment_patient")
                        )
                        matches.forEach { pt ->
                            Spacer(Modifier.height(4.dp))
                            ThemedButton(
                                skin = skin,
                                label = pt.name + " · " + pt.phone + " · " + money.owed(money.balance(pt.id)),
                                onClick = {
                                    patientId = pt.id
                                    amountText = ""
                                    query = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                kind = PayBtnKind.GHOST,
                                maxLines = 2
                            )
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(patient.name, style = tStyle(BODY_DP, FontWeight.Bold, p.text))
                            Text(money.owed(money.balance(patient.id)), style = tStyle(BODY_DP, FontWeight.Normal, p.text))
                        }
                        ThemedButton(
                            skin = skin,
                            label = "تغيير المريض",
                            onClick = {
                                patientId = null
                                amountText = ""
                            },
                            kind = PayBtnKind.GHOST
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ThemedButton(
                                skin = skin,
                                label = "خدمة",
                                onClick = { serviceMode = true; focus.clearFocus() },
                                modifier = Modifier.weight(1f),
                                kind = if (serviceMode) PayBtnKind.FILL else PayBtnKind.GHOST
                            )
                            ThemedButton(
                                skin = skin,
                                label = "متابعة",
                                onClick = { serviceMode = false; focus.clearFocus() },
                                modifier = Modifier.weight(1f),
                                kind = if (serviceMode) PayBtnKind.GHOST else PayBtnKind.FILL
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            when {
                                serviceMode -> "الدفعة بتتربط بالزيارة اللي لسه عليها فلوس."
                                inFollowup -> "المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة."
                                else -> "الدفعة بتتسجل على الحساب من غير خدمة."
                            },
                            style = tStyle(CAPTION_DP, FontWeight.Normal, p.muted)
                        )
                        if (serviceMode) {
                            Spacer(Modifier.height(6.dp))
                            if (unpaidVisits.isEmpty()) {
                                Text("مفيش زيارة عليها باقي", style = tStyle(CAPTION_DP, FontWeight.Normal, p.muted))
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    unpaidVisits.forEach { v ->
                                        val label = v.services.joinToString(" + ") { it.name }.ifBlank { "خدمة" } +
                                            " — " + Fmt.date(v.at)
                                        ThemedButton(
                                            skin = skin,
                                            label = label,
                                            onClick = { visitId = v.id; focus.clearFocus() },
                                            kind = if (v.id == visitId) PayBtnKind.FILL else PayBtnKind.GHOST
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (serviceMode) {
                        val chosen = unpaidVisits.firstOrNull { it.id == visitId }
                        val visitRemaining = chosen?.let { money.visitRemaining(it) } ?: 0L
                        val acct = patient?.let { money.balance(it.id) } ?: 0L
                        if (visitRemaining > 0L && acct != visitRemaining) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "عليه في الزيارة " + money.text(visitRemaining) +
                                    " · على الحساب " + money.owed(acct),
                                style = tStyle(CAPTION_DP, FontWeight.Normal, p.muted)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    val remaining = patient?.let { money.balance(it.id) } ?: 0L
                    ThemedField(
                        skin = skin,
                        value = amountText,
                        onChange = { amountText = it },
                        label = "المبلغ",
                        modifier = Modifier.fillMaxWidth().testTag("payment_amount")
                    )
                    if (remaining > 0L) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "المتبقي عليه " + money.text(remaining),
                                style = tStyle(CAPTION_DP, FontWeight.Normal, p.muted)
                            )
                            ThemedButton(
                                skin = skin,
                                label = "دفع السعر كله",
                                onClick = { amountText = money.plainText(remaining) },
                                kind = PayBtnKind.GHOST
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("طريقة الدفع", style = tStyle(CARD_TITLE_DP, FontWeight.Bold, p.text))
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PayMethod.entries.forEach { m ->
                            ThemedButton(
                                skin = skin,
                                label = m.label,
                                onClick = { method = m; focus.clearFocus() },
                                kind = if (m == method) PayBtnKind.FILL else PayBtnKind.GHOST
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    ThemedField(
                        skin = skin,
                        value = dateText,
                        onChange = { dateText = it },
                        label = "التاريخ بالشكل ده: يوم/شهر/سنة مثال 16/12/2026",
                        modifier = Modifier.fillMaxWidth().testTag("payment_date")
                    )
                    Spacer(Modifier.height(8.dp))
                    ThemedField(
                        skin = skin,
                        value = note,
                        onChange = { note = it },
                        label = "ملاحظات",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false
                    )
                }
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemedButton(
                        skin = skin,
                        label = "إلغاء",
                        onClick = { guard.close(onDismiss) },
                        modifier = Modifier.weight(1f).testTag("payment_cancel"),
                        kind = PayBtnKind.GHOST
                    )
                    ThemedButton(
                        skin = skin,
                        label = if (saving) "بيتحفظ…" else "احفظ",
                        onClick = { save() },
                        modifier = Modifier.weight(2f),
                        enabled = !saving
                    )
                }
            }
        }
    }

    UnsavedChangesDialog(guard) { onDismiss() }
}

/** نفس قراية المبلغ في الشاشة الحالية: فاصلة عشرية وأرقام عربية، والغلط = صفر. */
private fun payAmountOf(text: String): Double {
    val cleaned = text.trim()
        .replace("٫", ".")
        .replace(",", "")
        .map { c -> if (c in '٠'..'٩') ('0' + (c - '٠')) else c }
        .joinToString("")
    return cleaned.toDoubleOrNull() ?: 0.0
}

private fun payDateOf(text: String): LocalDate? = Fmt.day(text)

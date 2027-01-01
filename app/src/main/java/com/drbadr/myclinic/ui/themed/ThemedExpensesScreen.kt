package com.drbadr.myclinic.ui.themed

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.expenses.ExpenseCatDialog
import com.drbadr.myclinic.ui.expenses.ExpenseDialog
import com.drbadr.myclinic.ui.expenses.monthTextOf
import com.drbadr.myclinic.ui.expenses.parseMonthText
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.iconFor
import com.drbadr.myclinic.ui.skins.skinClickable
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * «المصروفات» بالشكل الجديد — الشاشة نفسها بوظايفها بالحرف، والرسم بس هو اللي بيتغيّر.
 *
 * **مصدر كل رقم:** `docs/screen-contract.md` (التوقيع الموحّد) و`theme-design-spec-e46b3210.md`
 * (التوكنز لكل ثيم). الأرقام هنا مكتوبة في المواصفة كـCSS px على شاشة 390px، و1px = 1dp،
 * فكل مقاس في الملف ده dp منقول زي ما هو. مفيش رقم واحد من دماغي.
 *
 * **الوظيفة ما اتغيّرتش:** نفس الـstate، ونفس الـcallbacks، ونفس الحوارات
 * ([ExpenseDialog] / [ExpenseCatDialog] / [GlassAlertDialog])، ونفس شروط الصلاحية
 * («المصروفات» + «الفلوس» مع بعض) ونفس سطور الحالة والكتابة.
 *
 * **اللون كله من الثيم:** مفيش `Color(0x…)` في الملف (بوابة S21)، ولا فرع على اسم ثيم.
 * اللي بيفرّق بين الستة هو حقول [Skin] نفسها:
 *  - `shapes.card` / `chip` / `button` / `borderWidth` → الحواف وسُمك الحد.
 *  - `shapes.hairline` / `hairlineDark` → لون خط الشعر.
 *  - `cardStyle` → GLASS / FLAT / SOFT / HARD (الكارت والزرار).
 *  - `light` / `dark` → كل حبر وتعبئة.
 *  - `icons.set` → مجموعة الأيقونات (مفرّغة / مليانة / خطين).
 *
 * **الخط بـdp مش sp** (قاعدة العقد): [SkinType] بيحوّل الـdp لـ`TextUnit` بالقسمة على
 * `fontScale`، فالنتيجة على الشاشة = نفس رقم المواصفة بالظبط، وتكبير خط النظام مايكسرش
 * الكروت.
 *
 * الشاشة دي **مش** مسجّلة في التوصيل المركزي (`ui/themed/Wiring.kt`) — ده ملف حد تاني.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemedExpensesScreen(
    state: AppState,
    skin: Skin = LocalSkin.current
) {
    val p = LocalPalette.current
    // النهار/الليل من اللوحة نفسها، زي `Glass.kt` و`Screens.kt` بالحرف — مش من إعداد
    // النظام، عشان مفتاح الوضع الداكن في التطبيق بيفصل عن إعداد الموبايل.
    val dark = p.bg.luminance() < 0.35f
    val shapes = skin.shapes
    val hair = if (dark) (shapes.hairlineDark ?: shapes.hairline) else shapes.hairline
    val t = SkinType(LocalDensity.current)

    // نفس الحارس بالحرف: «المصروفات» بتفتح الشاشة و«الفلوس» بتفتح أرقامها. الشرط ده
    // بيضيّق مش بيوسّع.
    if (!state.identity.can("expenses") || !state.identity.canSeeMoney()) {
        ThemedExpensesRefusal(state = state, p = p, t = t, skin = skin, hair = hair)
        return
    }

    val canDelete = state.identity.can("delete")
    val today = LocalDate.now()
    var month by remember { mutableStateOf(YearMonth.of(today.year, today.monthValue)) }
    var monthText by remember { mutableStateOf(monthTextOf(month)) }
    var monthBad by remember { mutableStateOf(false) }
    // الدوران مايقفلش الحوار (نفس سبب `rememberSaveable` في الشاشة القديمة).
    var addOpen by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Expense?>(null) }
    var catOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<Expense?>(null) }
    var confirmDeleteCat by remember { mutableStateOf<String?>(null) }
    var newCat by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    val custom = remember(state.revision) {
        com.drbadr.myclinic.core.ExpenseCats.stored(state.repo.expenseCats())
    }
    val cats = com.drbadr.myclinic.core.ExpenseCats.shown(custom)

    val all = remember(state.revision) { state.repo.expenses() }
    val inMonth = remember(all, month) {
        all.filter { YearMonth.from(it.at.atZone(ZoneId.systemDefault())) == month }
            .sortedByDescending { it.at }
    }
    // المبالغ بالقروش زي كل رقم فلوس في التطبيق (SPEC 5.1): الإجمالي لازم يطابق
    // مجموع اللي تحته بالظبط.
    val total = inMonth.sumOf { Money.piastersOf(it.amount) }
    val byCat = remember(inMonth) {
        inMonth.groupBy { it.type.ifBlank { "أخرى" } }
            .map { (k, v) -> k to v.sumOf { Money.piastersOf(it.amount) } }
            .sortedByDescending { it.second }
    }

    // **حالة الكتابة لكل سطر بنداء واحد** (٢/١): `writeState` بتفك تشفير الطابور مرتين
    // في كل نداء (Keystore)، وكانت بتتنادى مرة لكل مصروف جوه الرسم. الخريطة بتتحسب
    // مرة واحدة لكل تغيير، والسطور بتقرا منها.
    val writes = remember(state.revision, inMonth) {
        state.repo.writeStatesOf("expenses", inMonth.map { it.id })
    }

    // جسم الشاشة: 12 فوق / 14 يمين وشمال / 20 تحت، والمسافة بين الكروت 12 (المواصفة §1).
    // الكارت نفسه (ClinicCard) هو اللي بيحط 14/7 حواليه، فالباقي هنا بس.
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberKeptScroll("expenses:themed:1"))
            .padding(top = shapes.bodyTop, bottom = shapes.bodyBottom)
    ) {
        message?.let { line ->
            ThemedMessageCard(line = line, onClose = { message = null }, p = p, t = t, skin = skin, hair = hair)
        }

        // «+ مصروف جديد» فوق، زي الشاشة القديمة بالحرف.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = shapes.bodySide, vertical = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            ThemedButton(
                label = "+ مصروف جديد",
                onClick = { addOpen = true },
                p = p, t = t, skin = skin, hair = hair, primary = true
            )
        }

        // كارت الشهر: خانة شهر/سنة + إجمالي الشهر.
        ClinicCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("الشهر", style = t.s(10.5f, FontWeight.Normal, p.muted))
                    Spacer(Modifier.height(4.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = monthText,
                            onValueChange = { text ->
                                monthText = text
                                val parsed = parseMonthText(text)
                                if (parsed != null) {
                                    month = parsed
                                    monthBad = false
                                } else {
                                    monthBad = text.isNotBlank()
                                }
                            },
                            singleLine = true,
                            // نصف قطر الحقل = نصف قطر الزرار (المواصفة §1).
                            shape = RoundedCornerShape(shapes.button),
                            textStyle = t.s(13.5f, FontWeight.Normal, p.text),
                            placeholder = { Text("12/2026", style = t.s(13f, FontWeight.Normal, p.muted)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (monthBad) {
                        Text(
                            "الشهر بالشكل ده: شهر/سنة مثال 12/2026",
                            style = t.s(10.5f, FontWeight.Normal, p.danger)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("إجمالي الشهر", style = t.s(10.5f, FontWeight.Normal, p.muted))
                    Spacer(Modifier.height(2.dp))
                    // «مبلغ كبير» في المواصفة: 21 / 700، تباعد -0.2.
                    Text(Money.textOf(total), style = t.s(21f, FontWeight.Bold, p.text, -0.2f))
                }
            }
        }

        // أنواع المصروفات + «+ نوع».
        ClinicCard {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("أنواع المصروفات", style = t.s(13.5f, FontWeight.Bold, p.text))
                ThemedButton(
                    label = "+ نوع",
                    onClick = { catOpen = true },
                    p = p, t = t, skin = skin, hair = hair, primary = false
                )
            }
            Spacer(Modifier.height(9.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                cats.forEach { c ->
                    val isCustom = c !in com.drbadr.myclinic.core.ExpenseCats.FIXED
                    ThemedChip(
                        label = c,
                        custom = isCustom,
                        onRemove = if (isCustom) ({ confirmDeleteCat = c }) else null,
                        p = p, t = t, skin = skin, hair = hair
                    )
                }
            }
        }

        // حسب النوع.
        ClinicCard {
            Text("حسب النوع", style = t.s(13.5f, FontWeight.Bold, p.text))
            Spacer(Modifier.height(6.dp))
            if (byCat.isEmpty()) {
                Text("مفيش مصروفات الشهر ده.", style = t.s(12f, FontWeight.Normal, p.muted))
            } else {
                byCat.forEach { (cat, value) ->
                    val pct = if (total > 0L) {
                        Math.round(value.toDouble() / total.toDouble() * 100).toInt().coerceIn(0, 100)
                    } else 0
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(cat, style = t.s(12.5f, FontWeight.Normal, p.text), modifier = Modifier.weight(1f))
                        Text(Money.textOf(value), style = t.s(12.5f, FontWeight.Bold, p.text))
                    }
                    // شريط النسبة: 6dp، حافته من الثيم (`shapes.toast` = ٩٩) — المسار سطح 2،
                    // والامتلاء أكسنت.
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(shapes.toast))
                            .background(p.surface2)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(pct / 100f)
                                .fillMaxHeight()
                                .background(p.accent)
                        )
                    }
                }
            }
        }

        // آخر المصروفات.
        ClinicCard {
            Text("آخر المصروفات", style = t.s(13.5f, FontWeight.Bold, p.text))
            if (inMonth.isEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text("مفيش مصروفات مسجلة.", style = t.s(12f, FontWeight.Normal, p.muted))
            } else {
                inMonth.forEachIndexed { index, e ->
                    if (index > 0) ThemedDivider(p = p, hair = hair, width = shapes.borderWidth)
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                e.type.ifBlank { "أخرى" },
                                style = t.s(13f, FontWeight.Bold, p.text)
                            )
                            Text(
                                Fmt.date(e.at) + if (e.note.isBlank()) "" else " · " + e.note,
                                style = t.s(11f, FontWeight.Normal, p.muted)
                            )
                            ThemedWriteLine(
                                state = state,
                                expenseId = e.id,
                                write = writes[e.id] ?: state.repo.writeState("expenses", e.id),
                                p = p,
                                t = t
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(Fmt.money(e.amount), style = t.s(13f, FontWeight.Bold, p.text))
                        // أيقونتان بحجم 20 داخل مربع لمس 34 (المواصفة §1: أيقونة 20–22).
                        // مش `IconButton`: هو بيفرض 48dp لمس، فالسطر يطول عن 54.
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).skinClickable { editing = e },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(iconFor(R.drawable.ic_edit, skin.icons.set)),
                                contentDescription = "تعديل المصروف",
                                tint = p.muted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (canDelete) {
                            Box(
                                Modifier.size(34.dp).clip(CircleShape).skinClickable { confirmDelete = e },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(iconFor(R.drawable.ic_trash, skin.icons.set)),
                                    contentDescription = "مسح المصروف",
                                    tint = p.danger,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (addOpen) {
        ExpenseDialog(
            state = state,
            cats = cats,
            editing = null,
            pick = newCat,
            onClose = { addOpen = false; newCat = null },
            onAddCat = { catOpen = true },
            onSaved = { line -> message = line; addOpen = false; newCat = null }
        )
    }
    editing?.let { rec ->
        ExpenseDialog(
            state = state,
            cats = cats,
            editing = rec,
            pick = newCat,
            onClose = { editing = null; newCat = null },
            onAddCat = { catOpen = true },
            onSaved = { line -> message = line; editing = null; newCat = null }
        )
    }
    if (catOpen) {
        ExpenseCatDialog(
            state = state,
            existing = cats,
            onClose = { catOpen = false },
            onSaved = { name, line -> message = line; catOpen = false; newCat = name }
        )
    }

    confirmDelete?.let { rec ->
        GlassAlertDialog(
            onDismissRequest = { confirmDelete = null },
            // مسح مصروف فعل هدّام — زرار الفعل بيتلوّن بالخطر.
            destructive = true,
            title = { Text("حذف المصروف") },
            text = { Text("تحذف المصروف ده؟") },
            confirmButton = {
                TextButton(onClick = {
                    val r = runCatching { state.repo.deleteExpense(rec.id) }.getOrNull()
                    state.bumpRevision()
                    message = when {
                        r == null -> "البناء ده قراءة فقط — مفيش مسح"
                        r.state == WriteState.FAILED -> "المصروف ماتمسحش — جرّب تاني"
                        else -> "المصروف اتمسح"
                    }
                    confirmDelete = null
                }) { Text("امسح") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("إلغاء") } }
        )
    }

    confirmDeleteCat?.let { name ->
        GlassAlertDialog(
            onDismissRequest = { confirmDeleteCat = null },
            // شيل نوع من القايمة فعل هدّام.
            destructive = true,
            title = { Text("شيل النوع") },
            text = { Text("تشيل نوع «$name» من القايمة؟ المصروفات المسجلة بيه مش هتتأثر.") },
            confirmButton = {
                TextButton(onClick = {
                    val r = runCatching { state.repo.removeExpenseCat(name) }.getOrNull()
                    state.bumpRevision()
                    message = if (r == null) "البناء ده قراءة فقط — مفيش حفظ" else "النوع اتشال من القايمة"
                    confirmDeleteCat = null
                }) { Text("شيله") }
            },
            dismissButton = { TextButton(onClick = { confirmDeleteCat = null }) { Text("إلغاء") } }
        )
    }
}

/**
 * الخط بـdp: `fontSize` في Compose لازم يكون `TextUnit`، و`sp` بيتضاعف مع
 * `fontScale` بتاع النظام. القسمة على `fontScale` بتخلي المقاس النهائي على الشاشة
 * = نفس رقم المواصفة بالـdp، وده اللي العقد بيطلبه («الخطوط بـdp مش sp»).
 */
private class SkinType(private val d: Density) {
    fun s(
        sizeDp: Float,
        weight: FontWeight = FontWeight.Normal,
        color: Color = Color.Unspecified,
        spacingDp: Float = 0f
    ): TextStyle {
        val scale = d.fontScale.coerceAtLeast(0.1f)
        return TextStyle(
            fontSize = (sizeDp / scale).sp,
            fontWeight = weight,
            color = color,
            letterSpacing = (spacingDp / scale).sp
        )
    }
}

/**
 * الزرار: نصف قطره `shapes.button` (المواصفة: 14 / 99 / 18 / 999 / 6 / 10 / 2).
 *
 * - `primary = true` → تعبئة `primary` وحبر `onFill` (زي «+ مصروف جديد»).
 * - `primary = false` → تعبئة `surface2` بحد شعرة (زي «+ نوع» و«تمام»).
 * - ثيم `HARD` (جريء): حد `borderWidth` بلون الحبر وظل صلب بإزاحة، والحد
 *   على الزرارين.
 * الظل بياخد لونه وارتفاعه من `Skin.cardShadow` (مفيش توكن لظل الزرار لوحده).
 * مفيش أي لون مكتوب هنا: كله من اللوحة.
 */
@Composable
private fun ThemedButton(
    label: String,
    onClick: () -> Unit,
    p: Palette,
    t: SkinType,
    skin: Skin,
    hair: Color?,
    primary: Boolean
) {
    val shapes = skin.shapes
    val hard = skin.cardStyle == CardStyle.HARD
    val btn = skin.button
    val shape = RoundedCornerShape(shapes.button)
    val fill = if (primary) btn?.bg ?: p.primary else p.surface2
    val ink = if (primary) btn?.ink ?: p.onFill else p.text
    val edge = when {
        primary -> btn?.border ?: if (hard) p.text else p.primary
        hard -> p.text
        else -> hair ?: p.line
    }
    // ظل الزرار من `Skin.button`. شكل الظل (تموّيه/إزاحته) لسه مفيش له توكن، فبيترسم
    // `shadow(8.dp)` زي الرئيسية و«الفواتير»؛ هندسة `--btn-shadow` في النموذج
    // (٣px في «جريء» مثلًا) مستنية `ButtonShadow`.
    Box(
        Modifier
            .then(
                Modifier.skinButtonShadow(if (primary) btn else null, shape)
            )
            .clip(shape)
            .background(fill)
            .border(shapes.borderWidth, edge, shape)
            .skinClickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = t.s(12.5f, FontWeight.Bold, ink))
    }
}

/**
 * شيبس النوع: نصف قطره `shapes.chip`، حشو 4/8، خط 10/700 (المواصفة §1).
 * النوع اللي الدكتور ضافه بياخد تلوين الأكسنت 16% وحد 30% (خلطة المواصفة §2)،
 * والثابت بياخد السطح 2 وحد الشعرة. «×» بيسأل قبل الشيل — زي الشاشة القديمة.
 */
@Composable
private fun ThemedChip(
    label: String,
    custom: Boolean,
    onRemove: (() -> Unit)?,
    p: Palette,
    t: SkinType,
    skin: Skin,
    hair: Color?
) {
    val shape = RoundedCornerShape(skin.shapes.chip)
    val fill = if (custom) p.accent.copy(alpha = 0.16f) else p.surface2
    val edge = if (custom) p.accent.copy(alpha = 0.30f) else (hair ?: p.line)
    Row(
        Modifier
            .clip(shape)
            .background(fill)
            .border(skin.shapes.borderWidth, edge, shape)
            .padding(
                start = 8.dp,
                end = if (onRemove == null) 8.dp else 2.dp,
                top = 4.dp,
                bottom = 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = t.s(10f, FontWeight.Bold, p.text))
        if (onRemove != null) {
            Box(
                Modifier.skinClickable(onClick = onRemove).padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "×",
                    style = t.s(12f, FontWeight.Bold, p.danger),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** سطر الحالة اللي فوق («المصروف اتحفظ») — نفس الشاشة القديمة: كارت ونص وزرار «تمام». */
@Composable
private fun ThemedMessageCard(
    line: String,
    onClose: () -> Unit,
    p: Palette,
    t: SkinType,
    skin: Skin,
    hair: Color?
) {
    ClinicCard {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(line, style = t.s(13.5f, FontWeight.Normal, p.text), modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            ThemedButton(
                label = "تمام",
                onClick = onClose,
                p = p, t = t, skin = skin, hair = hair, primary = false
            )
        }
    }
}

/** فاصل 1dp بلون خط الشعر — بيقعد بين صفوف «آخر المصروفات» بس. */
@Composable
private fun ThemedDivider(p: Palette, hair: Color?, width: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(width)
            .background(hair ?: p.line)
    )
}

/**
 * حالة كتابة المصروف على سطره — نفس قاعدة الشاشة القديمة: ممنوع السطر يقول
 * «اتحفظ» قبل تأكيد السحابة، وممنوع يختفي وهو لسه في الطابور.
 */
@Composable
private fun ThemedWriteLine(state: AppState, expenseId: String, write: WriteState, p: Palette, t: SkinType) {
    if (write != WriteState.ACKED) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                if (write == WriteState.FAILED) "متحفظش، جرّب تاني"
                else com.drbadr.myclinic.core.queuedLabel(com.drbadr.myclinic.core.Outbox.lastFailureCode),
                style = t.s(
                    10.5f,
                    FontWeight.Normal,
                    if (write == WriteState.FAILED) p.danger else p.primary
                )
            )
            if (write == WriteState.FAILED) {
                TextButton(onClick = {
                    state.repo.retryWrite("expenses", expenseId)
                    state.bumpRevision()
                }) { Text("جرّب تاني", style = t.s(10.5f, FontWeight.Bold, p.primary)) }
            }
        }
    }
}

/**
 * الشاشة لغير المسموح له: سبب حقيقي + فعل + زرار (SPEC 3.2). نفس الرفض بالحرف،
 * بالشكل الجديد.
 */
@Composable
private fun ThemedExpensesRefusal(
    state: AppState,
    p: Palette,
    t: SkinType,
    skin: Skin,
    hair: Color?
) {
    val refusal = remember {
        refuse(
            Guards.PERMISSION,
            "الحساب ده مش مسموح له بشاشة المصروفات. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
            "روح للرئيسية",
            state.diag
        )
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberKeptScroll("expenses:themed:2"))
            .padding(top = skin.shapes.bodyTop, bottom = skin.shapes.bodyBottom)
    ) {
        ClinicCard {
            Text("مش مسموح", style = t.s(13.5f, FontWeight.Bold, p.danger))
            Spacer(Modifier.height(8.dp))
            Text(refusal.cause, style = t.s(13.5f, FontWeight.Normal, p.text))
            Spacer(Modifier.height(12.dp))
            ThemedButton(
                label = refusal.fixLabel,
                onClick = { state.open(Route.Home) },
                p = p, t = t, skin = skin, hair = hair, primary = true
            )
        }
    }
}

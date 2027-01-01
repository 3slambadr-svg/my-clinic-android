package com.drbadr.myclinic.ui.themed

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.patientMatches
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.LineIcon
import com.drbadr.myclinic.ui.LocalMotionOn
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.Palette
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.patients.NewPatientDialog
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.Skin
import com.drbadr.myclinic.ui.skins.skinClickable

/**
 * شاشة «المرضى» المثيمة — ملف واحد، ومفيش أي تعديل في أي ملف تاني.
 *
 * **الوظيفة هي وظيفة [com.drbadr.myclinic.ui.PatientsScreen] بالحرف**: نفس الـstate،
 * نفس البحث، نفس الرفض عند غياب صلاحية «عرض المرضى»، نفس زر «مريض جديد» اللي بيفتح
 * نفس الحوار (`NewPatientDialog` — مش نسخة تانية)، ونفس الفتح على ملف المريض.
 * اللي اتغيّر الشكل بس.
 *
 * **مصدر كل رقم:**
 * - المسافات والمقاسات: `theme-design-spec.md` §1 (صف مريض 10/12، فاصل 10، ارتفاع ~56،
 *   أفاتار 36؛ شيبس 4/8 و10/700؛ حقل بحث 10/12 و12.5؛ عنوان شاشة 19/700؛ تعليق 11.5)
 *   و§3 لكل ثيم (حواف الكارت/الشيبس).
 * - الشكل التفصيلي: CSS النموذج `clinic-themes-prototype.html` (`.person`, `.avatar`,
 *   `.person-main`, `.people`, `.search`, `.chip*`, `.screen-head`, `.empty`) —
 *   القايمة فيها `gap: 8px` والصف `padding: 10px 12px` و`border-radius: var(--r-card)`.
 * - الحركة: `@keyframes smileStretch` (٤٠٠ms، ١→١٫٥ عند ٤٥٪→١) و`.mouth-flat/.mouth-smile`
 *   (تبديل ٢٢٠ms) من نفس الملف.
 * - الألوان: **مفيش لون واحد مكتوب هنا.** كلها من `LocalPalette` وحقول `Skin` (بوابة S21).
 *
 * **اللي مش قابل للنقل (مذكور في التقرير، مش مخترع هنا):**
 * 1. الخطوط السبعة (Readex Pro، Tajawal، Baloo، IBM Plex، Alexandria، Changa) مش في
 *    التطبيق: `SkinFonts` مش موجود، وكل الـskins بتقول `fontKey = "default"`. الشاشة
 *    بتستخدم خط التطبيق.
 * 2. `backdrop-filter: blur()` في «زجاجي» مالوش مقابل (المواصفة §7.1 نفسها بتقول
 *    البديل: خلفية شبه شفافة + حد). السطح هنا `p.surface` زي باقي التطبيق.
 * 3. في «ذهبي ملكي» الوضع الليلي النموذج بيحوّل شيبس «مسدد» لشيبس مفرّغ بالذهبي
 *    (`.t-gold[data-mode=dark] .chip-ok`)، وفي «جريء» الشيبس بحد 2px، وفي «نيون»
 *    الكارت لونه `surface` ممزوج ٨٪ أكسنت — التلاتة دول محتاجين حقول في `Skin`
 *    (زي `chipOutline`/`cardTint`) مش موجودة، فالشاشة بتقرا المتاح: الشيبس بلون
 *    `ok`/`danger` من البالِت، وحد الشيبس = `shapes.borderWidth` (٢ في «جريء» ✓).
 * 4. نصف قطر حقل البحث = `SkinShapes.button` (المواصفة: `.search` بياخد `--r-btn`).
 *    اتصلح بعد ما `button` اتضافت لـ`SkinShapes` في main (85a0a54fe).
 * 5. جسم الشاشة من `SkinShapes.bodyTop/bodySide/bodyBottom/bodyGap` — «هادي» 16/16/22
 *    وفاصل 16، والباقي 12/14/20 وفاصل 12 (اتضافت في main `555818d8`).
 * 6. «دخول الشاشة 320ms» مش هنا: `App.kt` بيعمل انتقال الشاشات بـ`Motion.plan` +
 *    `SkinMotion.slideDp` — تكراره هنا كان هيبقى حركتين على نفس الشاشة.
 * 7. ابتسامة أيقونة المرضى في النموذج على **تاب الشريط السفلي**، والشريط ملك
 *    `Shell.kt` (ممنوع ألمسه). عشان كده الابتسامة متسلّمة هنا كـ[ThemedPatientsFaceIcon]
 *    جاهزة للتركيب في التاب بسطر واحد.
 */
@Composable
@Suppress("UNUSED_PARAMETER")
fun ThemedPatientsScreen(state: AppState, skin: Skin = LocalSkin.current) {
    if (!state.identity.can("patients")) {
        ThemedPatientsRefusal(state)
        return
    }
    var query by remember { mutableStateOf("") }
    var newPatientOpen by remember { mutableStateOf(false) }
    // المرآة مش observable: مريض اتسجل من هنا لازم يظهر في الليستة على طول.
    val rev = state.revision
    val canMoney = state.identity.canSeeMoney()

    // الصفوف بتتحسب مرة مع كل كتابة، مش في كل إعادة رسم.
    val base = remember(rev, canMoney) {
        val money = Money(state.repo)
        state.repo.patients().map { pt ->
            PtRow(
                id = pt.id,
                name = pt.name,
                phone = pt.phone,
                meta = ptMeta(state.repo, pt),
                balance = if (canMoney) money.balance(pt.id) else 0L
            )
        }
    }
    // نفس مطابقة البحث بتاعة التوب بار (`patientMatches`): الهمزة والتاء المربوطة و«ال»
    // والأرقام العربية — بالاسم أو بالرقم.
    val rows = remember(base, query) {
        if (query.isBlank()) base else base.filter { patientMatches(query, it.name, it.phone) }
    }
    // العدد في العنوان هو كل الملفات (زي النموذج)، مش نتيجة البحث.
    val total = base.size

    // حشو الجسم ومسافته من الثيم (`SkinShapes.body*`) — «هادي» أوسع من الستة.
    val shapes = LocalSkin.current.shapes
    LazyColumn(
        Modifier.fillMaxSize().screenBottomInset(),
        contentPadding = PaddingValues(
            start = shapes.bodySide,
            end = shapes.bodySide,
            top = shapes.bodyTop,
            bottom = shapes.bodyBottom
        ),
        // فاصل الصفوف ٨ من `.people { gap: 8px }` في النموذج — مش مسافة جسم الشاشة.
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // العنوان + البحث في عنصر واحد: المسافة بينهم ١٢ (فاصل جسم الشاشة)، والـ٤
        // الزيادة تحت بتخلّي المسافة بين البحث وأول صف ١٢ كمان (8 من ترتيب الليستة).
        item(key = "head") {
            Column(
                Modifier.fillMaxWidth().padding(bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(shapes.bodyGap)
            ) {
                PtHead(count = total, onNewPatient = { newPatientOpen = true })
                PtSearch(query = query, onQuery = { query = it })
            }
        }
        // الرسالة بتظهر لما البحث مالقاش حد — زي النموذج. عيادة لسه مافيهاش مرضى
        // بتفضل ليستة فاضية زي الشاشة القديمة بالحرف، مش رسالة بتقول «مفيش بالاسم ده»
        // من غير ما حد يبحث.
        if (rows.isEmpty() && query.isNotBlank()) {
            item(key = "empty") { PtEmpty() }
        } else {
            items(rows, key = { it.id }) { row ->
                PtPerson(
                    row = row,
                    canMoney = canMoney,
                    onClick = { state.open(Route.PatientFile(row.id)) }
                )
            }
        }
    }

    // نفس الفورم اللي في «المرضى» القديمة والرئيسية — مش نسخة تانية.
    if (newPatientOpen) {
        NewPatientDialog(
            state = state,
            onClose = { newPatientOpen = false },
            onSaved = { pt ->
                newPatientOpen = false
                state.bumpRevision()
                state.open(Route.PatientFile(pt.id))
            }
        )
    }
}

/** صف جاهز للرسم: كل اللي الشاشة محتاجاه، محسوب مرة واحدة لكل مراجعة. */
private data class PtRow(
    val id: String,
    val name: String,
    val phone: String,
    val meta: String,
    val balance: Long
)

/**
 * السطر الصغير تحت الاسم: «34 سنة · آخر زيارة 28/12/2026» زي النموذج، ببيانات التطبيق.
 *
 * السن حقل موجود في السجل (قراية بس، وكتير من الملفات مالهاش سن)، وآخر زيارة من
 * `visitsOf`. لو الاتنين مش موجودين بيرجع لرقم التليفون — نفس اللي الشاشة القديمة
 * بتعرضه — عشان الصف مايفضلش فاضي والمعلومة ماتضيعش.
 */
private fun ptMeta(repo: ClinicRepo, pt: Patient): String {
    val parts = ArrayList<String>(2)
    val age = pt.age.trim()
    if (age.isNotEmpty()) parts.add(age + " سنة")
    val last = repo.visitsOf(pt.id).maxOfOrNull { it.at }
    if (last != null) parts.add("آخر زيارة " + Fmt.date(last))
    if (parts.isEmpty()) return pt.phone
    return parts.joinToString(" · ")
}

/** العنوان: «المرضى» + عدد الملفات + زر «مريض جديد» (أيقونة، من غير شرح نصي). */
@Composable
private fun PtHead(count: Int, onNewPatient: () -> Unit) {
    val p = LocalPalette.current
    val d = LocalDensity.current
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "المرضى",
                color = p.text,
                fontSize = 19f.dpText(d),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "$count ملفات مفتوحة",
                color = p.muted,
                fontSize = 11.5f.dpText(d),
                maxLines = 1
            )
        }
        PtIconButton(icon = R.drawable.ic_plus, desc = "مريض جديد", onClick = onNewPatient)
    }
}

/** زر أيقونة دائري 34: نفس `.icon-btn` (34×34، دائرة، سطح + حد الكارت). */
@Composable
private fun PtIconButton(icon: Int, desc: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    val shapes = LocalSkin.current.shapes
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(p.surface)
            .border(shapes.borderWidth, ptHair(shapes.hairline, shapes.hairlineDark, p), CircleShape)
            .skinClickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        LineIcon(icon, 20, p.muted, desc)
    }
}

/** حقل البحث: أيقونة 18 + خانة، حشو 10/12، ونصف القطر `SkinShapes.button` (`.search` = `--r-btn`). */
@Composable
private fun PtSearch(query: String, onQuery: (String) -> Unit) {
    val p = LocalPalette.current
    val d = LocalDensity.current
    val shapes = LocalSkin.current.shapes
    val shape = RoundedCornerShape(shapes.button)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(p.surface)
            .border(shapes.borderWidth, ptHair(shapes.hairline, shapes.hairlineDark, p), shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LineIcon(R.drawable.ic_search, 18, p.muted)
        BasicTextField(
            value = query,
            onValueChange = onQuery,
            singleLine = true,
            textStyle = TextStyle(color = p.text, fontSize = 12.5f.dpText(d)),
            cursorBrush = SolidColor(p.primaryDark),
            // علامة ثابتة للفحوص: نفس اللي الشاشة القديمة بتحطها، والـdump مابيحملش
            // resource-id ولا tag غير ده.
            modifier = Modifier.weight(1f).testTag("patients_search"),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            "ابحث باسم المريض",
                            color = p.muted,
                            fontSize = 12.5f.dpText(d),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
            }
        )
    }
}

/** صف مريض: أفاتار 36 + الاسم والسطر الصغير + الشيبس. */
@Composable
private fun PtPerson(row: PtRow, canMoney: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    val d = LocalDensity.current
    PtCard(onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PtAvatar(row.name)
            Column(Modifier.weight(1f)) {
                Text(
                    row.name,
                    color = p.text,
                    fontSize = 13f.dpText(d),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (row.meta.isNotBlank()) {
                    Text(
                        row.meta,
                        color = p.muted,
                        fontSize = 10.5f.dpText(d),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            // الفلوس للي عنده «الحسابات» أو «شوف الأسعار والأرصدة» بس — نفس شرط
            // الشاشة القديمة. من غير الصلاحية مفيش شيبس خالص، مش شيبس فاضي.
            if (canMoney) PtChip(row.balance)
        }
    }
}

/** أفاتار: دائرة 36، خلفية أكسنت ١٨٪، الحرف الأول. */
@Composable
private fun PtAvatar(name: String) {
    val p = LocalPalette.current
    val d = LocalDensity.current
    val letter = name.trim().take(1)
    Box(
        Modifier.size(36.dp).clip(CircleShape).background(p.accent.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            letter,
            color = p.accent,
            fontSize = 14f.dpText(d),
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

/**
 * الشيبس: «350 ج.م» للمستحق، «مسدد» للمسدد، «له X» للرصيد السالب.
 *
 * الأرقام كلها من `Money.textOf` (نفس تنسيق التطبيق)، والحبر خلطة ٨٥٪ لون الحالة +
 * ١٥٪ حبر الصفحة — نفس `color-mix(bad 85%, ink)` اللي في النموذج، محسوبة في الكود
 * عشان مفيش لون ثابت في الملف.
 */
@Composable
private fun PtChip(balance: Long) {
    val p = LocalPalette.current
    val d = LocalDensity.current
    val shapes = LocalSkin.current.shapes
    val due = balance > 0L
    val tint = if (due) p.danger else p.ok
    val label = when {
        due -> Money.textOf(balance)
        balance < 0L -> "له " + Money.textOf(-balance)
        else -> "مسدد"
    }
    val shape = RoundedCornerShape(shapes.chip)
    Row(
        Modifier
            .clip(shape)
            .background(tint.copy(alpha = if (due) 0.14f else 0.16f))
            .border(shapes.borderWidth, tint.copy(alpha = if (due) 0.32f else 0.35f), shape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = ptMix(tint, p.text, 0.85f),
            fontSize = 10f.dpText(d),
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false
        )
    }
}

/** «مفيش مريض بالاسم ده» — نفس نص النموذج، بنفس الحشو والسنتر. */
@Composable
private fun PtEmpty() {
    val p = LocalPalette.current
    val d = LocalDensity.current
    Text(
        "مفيش مريض بالاسم ده",
        Modifier.fillMaxWidth().padding(20.dp),
        color = p.muted,
        fontSize = 12f.dpText(d),
        textAlign = TextAlign.Center
    )
}

/**
 * كارت الصف بمادة الثيم.
 *
 * `CardStyle` هو اللي بيقول الشكل: GLASS = سطح + حد شعرة + ظل الثيم، FLAT = سطح + حد
 * من غير ظل، HARD = حد `borderWidth` تقيل (لون `hairline` بتاع الثيم) + ظل صلب بإزاحة
 * الثيم من غير تمويه (جريء).
 * الظل نفسه من `Skin.cardShadow` (`null` = مفيش ظل)، والحد من `borderWidth` + `hairline`،
 * وخط الإضاءة العلوي من `SkinGlass.cardTopLine` — مفيش رقم ظل ولا حد مكتوب هنا.
 * نفس مفردات `ClinicCard` في `Shell.kt`، بس بحشو الصف (10/12) بدل حشو الكارت العام —
 * الصف مش كارت محتوى، ومايتحطّش جوه كارت تاني.
 */
@Composable
private fun PtCard(onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val p = LocalPalette.current
    val skin = LocalSkin.current
    val shapes = skin.shapes
    val shape = RoundedCornerShape(shapes.card)
    val hard = skin.cardStyle == CardStyle.HARD
    val edge = ptHair(shapes.hairline, shapes.hairlineDark, p)
    // الظل من الثيم نفسه (`Skin.cardShadow`)، مش رقم هنا: `null` (هادي) = مفيش ظل،
    // و«جريء» مستطيل صلب بإزاحة الثيم من غير تمويه.
    val shadow = skin.cardShadow
    Box(
        Modifier
            .fillMaxWidth()
            .then(
                if (hard && shadow != null) Modifier.drawBehind {
                    val offX = shadow.offsetX.dp.toPx()
                        val offY = shadow.offsetY.dp.toPx()
                    drawRoundRect(
                        color = shadow.color,
                        topLeft = Offset(offX, offY),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(shapes.card.toPx(), shapes.card.toPx())
                    )
                } else Modifier
            )
            .then(
                if (hard || shadow == null) Modifier else Modifier.shadow(
                    elevation = shadow.blur.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = shadow.color,
                    spotColor = shadow.color
                )
            )
            .clip(shape)
            .background(ptCardFill(p, skin))
            .ptTopLine(skin)
            .border(shapes.borderWidth, edge, shape)
            .then(if (onClick != null) Modifier.skinClickable { onClick() } else Modifier)
    ) {
        content()
    }
}

/**
 * سطح الكارت: لون اللوحة بشفافيته مضروب في `Skin.cardFillAlpha` (١ للستة = اللوحة
 * بالحرف زي مرجع الرئيسية، و٠٫٣٠ للأساسي = شكل التطبيق الحالي).
 */
private fun ptCardFill(p: Palette, skin: Skin): Color =
    p.surface.copy(alpha = p.surface.alpha * skin.cardFillAlpha)

/**
 * خط الإضاءة الثابت فوق الكارت (`SkinGlass.cardTopLine`).
 *
 * النموذج بيرسمه `inset 0 1px 0` — **خط ثابت، مش لمعة بتتحرك**: الزجاجي أبيض ٢٥٪،
 * والذهبي ٦٪، والباقي `null` = مفيش خط.
 */
private fun Modifier.ptTopLine(skin: Skin): Modifier {
    val ink = skin.glass.cardTopLine ?: return this
    return drawBehind {
        drawRect(color = ink, topLeft = Offset.Zero, size = Size(size.width, 1.dp.toPx()))
    }
}

/** حد الشعرة: من الثيم لو قاله، وإلا خط اللوحة. الليل بياخد نسخته لو الثيم قالها. */
private fun ptHair(light: Color?, dark: Color?, p: Palette): Color {
    val isDark = p.bg.luminance() < 0.35f
    val fromSkin = if (isDark) (dark ?: light) else light
    return fromSkin ?: p.line
}

/** خلطة لونين بنسبة [wa] للأول — بديل `color-mix()` اللي أندرويد مابيعرفهاش. */
private fun ptMix(a: Color, b: Color, wa: Float): Color = Color(
    red = a.red * wa + b.red * (1f - wa),
    green = a.green * wa + b.green * (1f - wa),
    blue = a.blue * wa + b.blue * (1f - wa),
    alpha = a.alpha * wa + b.alpha * (1f - wa)
)

/**
 * مقاس الخط بالـdp مش بالـsp (قاعدة الدكتور: تكبير خط النظام بيكسر الكروت).
 *
 * **التحويل الصح:** `dp.toSp()` — لأنه هو اللي بيقسم على `fontScale` وبيسيب الكثافة
 * لمكان واحد. الصيغة اللي كانت هنا (`(dp × density / fontScale).sp`) كانت بتضرب في
 * الكثافة **مرتين**: مرة بإيدها، ومرة لما `sp` بيتحول لبكسل وقت الرسم — فالنص بيطلع
 * `density²` بدل `density`. على جهاز كثافته ٢٫٥ ده معناه عنوان 19sp يتّرسم ١١٩px بدل
 * ٤٧px — وده اللي الدكتور شافه على تليفونه: «الشاشة مش متناسقة مع باقي التطبيق».
 *
 * كل شاشة تانية في التطبيق بتستخدم `dp.toSp()`، والفحص في البوابة بيمنع رجوع الصيغة
 * القديمة (`gate/static_checks.py`).
 */
private fun Float.dpText(density: Density): TextUnit =
    with(density) { this@dpText.dp.toSp() }

/**
 * رفض الصلاحية — نفس نص وزر الشاشة القديمة (SPEC 3.2: الشاشة تفضل وتقول السبب).
 */
@Composable
private fun ThemedPatientsRefusal(state: AppState) {
    val p = LocalPalette.current
    val d = LocalDensity.current
    val refusal = remember {
        refuse(
            Guards.PERMISSION,
            "الحساب ده مش مسموح له بشاشة المرضى. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
            "روح للرئيسية",
            state.diag
        )
    }
    val shapes = LocalSkin.current.shapes
    Column(
        Modifier.fillMaxSize().screenBottomInset().padding(
            start = shapes.bodySide,
            end = shapes.bodySide,
            top = shapes.bodyTop,
            bottom = shapes.bodyBottom
        ),
        verticalArrangement = Arrangement.spacedBy(shapes.bodyGap)
    ) {
        PtCard {
            Column(Modifier.fillMaxWidth().padding(shapes.cardPadding)) {
                Text(
                    "مش مسموح",
                    color = p.text,
                    fontSize = 13.5f.dpText(d),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    refusal.cause,
                    Modifier.padding(top = 8.dp),
                    color = p.text,
                    fontSize = 13.5f.dpText(d)
                )
                TextButton(onClick = { state.open(Route.Home) }) { Text(refusal.fixLabel) }
            }
        }
    }
}

/**
 * أيقونة «المرضى» بالابتسامة — اللي في النموذج على تاب الشريط السفلي.
 *
 * الرسم من `ICONS.face` في النموذج: دايرة ٢٤×٢٤ (r = ٩٫٤، سُمك ١٫٧)، عينين نقطتين،
 * وفم **خط** (`mouthFlat`) بيتحول **لابتسامة** (`mouthSmile`) عند الاختيار، والفم
 * بيتمط ١ ← ١٫٥ ← ١ في ٤٠٠ms (`@keyframes smileStretch`: ٤٥٪ عند ١٫٥).
 * تبديل الخط/الابتسامة ٢٢٠ms زي `.mouth-flat/.mouth-smile` في النموذج.
 *
 * **مش مستخدمة جوه الشاشة**: التاب في `Shell.kt` وممنوع يتلمس. الشاشة بتسلّمها جاهزة،
 * والتركيب سطر واحد عند الليدر: `ThemedPatientsFaceIcon(selected = tab == Route.Patients)`.
 */
@Composable
fun ThemedPatientsFaceIcon(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    tint: Color = LocalPalette.current.accent
) {
    val motionOn = LocalMotionOn.current
    val ease = ptEase(LocalSkin.current)
    // مطّ الفم: 1 → 1.5 → 1 في 400ms. الحركة مقفولة = يفضل 1 ومفيش أنيميشن.
    val stretch = remember { Animatable(1f) }
    LaunchedEffect(selected) {
        stretch.snapTo(1f)
        if (selected && motionOn) {
            stretch.animateTo(1.5f, tween(durationMillis = 180, easing = ease))
            stretch.animateTo(1f, tween(durationMillis = 220, easing = ease))
        }
    }
    // الخط ← الابتسامة: 220ms زي النموذج.
    val smile by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(durationMillis = if (motionOn) 220 else 1, easing = ease),
        label = "patients-face-mouth"
    )
    Canvas(modifier.size(size)) {
        val k = this.size.minDimension / 24f
        val stroke = 1.7f * k
        // الدايرة
        drawCircle(
            color = tint,
            radius = 9.4f * k,
            center = Offset(12f * k, 12f * k),
            style = Stroke(width = stroke)
        )
        // العينين
        drawCircle(tint, radius = 1.1f * k, center = Offset(8.9f * k, 10.1f * k))
        drawCircle(tint, radius = 1.1f * k, center = Offset(15.1f * k, 10.1f * k))
        // الفم: مطّ حوالين مركزه (≈ 12, 15.1) زي transform-origin: center في النموذج.
        withTransform({
            scale(1f, stretch.value, pivot = Offset(12f * k, 15.1f * k))
        }) {
            if (smile < 1f) {
                drawLine(
                    color = tint.copy(alpha = (1f - smile) * tint.alpha),
                    start = Offset(8.6f * k, 14.6f * k),
                    end = Offset(15.4f * k, 14.6f * k),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
            if (smile > 0f) {
                val mouth = Path().apply {
                    moveTo(8.4f * k, 13.6f * k)
                    cubicTo(9.3f * k, 15.3f * k, 10.6f * k, 16.1f * k, 12f * k, 16.1f * k)
                    cubicTo(13.4f * k, 16.1f * k, 14.7f * k, 15.3f * k, 15.6f * k, 13.6f * k)
                }
                drawPath(
                    path = mouth,
                    color = tint.copy(alpha = smile * tint.alpha),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
    }
}

/**
 * منحنى الثيم: `SkinEasing` (cubic-bezier من المواصفة) → `Easing`.
 * الثيمات الحالية مابتقولش منحنى (`easing = null`)، فالافتراضي هو منحنى النموذج
 * `cubic-bezier(0.33, 1, 0.68, 1)`.
 */
private fun ptEase(skin: Skin): Easing {
    val e = skin.easing ?: return CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
    return CubicBezierEasing(e.x1, e.y1, e.x2, e.y2)
}

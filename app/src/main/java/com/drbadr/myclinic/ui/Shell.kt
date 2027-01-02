package com.drbadr.myclinic.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.AlertLog
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.skins.CardStyle
import com.drbadr.myclinic.ui.skins.LocalMotion
import com.drbadr.myclinic.ui.skins.LocalShapes
import com.drbadr.myclinic.ui.skins.LocalSkin
import com.drbadr.myclinic.ui.skins.iconPulse
import com.drbadr.myclinic.ui.skins.bellBadgeBounce
import com.drbadr.myclinic.ui.skins.skinClickable

/**
 * الهيكل: الهيدر، الشريط السفلي، الدرج، والكارت — كلهم من التطبيق القديم بالحرف.
 * المقاسات والألوان من Skin.java وTopBar.java وactivity_main.xml.
 */

/**
 * الكارت: نصف قطر 16، حد 1dp، حشو 16، ارتفاع 4dp.
 *
 * **النهار والليل مسارين، مش لون واحد بمتغيّر.** الليل زي ما هو بالحرف (سطح ٣٠٪ + حد
 * أبيض ٠٫٣ + ظل ٤dp). النهار كان بيطلع مستطيل فاتح حواليه إطار فاضي: التعبئة ٣٠٪ أبيض
 * فوق ظل أسود ٤dp، فالظل بيبان من ورا التعبئة الشفافة كحلقة غامقة **جوه** حدود الكارت،
 * والوسط الفاتح بيقرا مستطيل سايب إطار — والحلقة دي هي اللي بتخلي الكارت مش زجاج
 * (طلب الدكتور ٢٩/١٢: «محتاج يكبر شوية، والزاوية تبقى مدورة، ويتناسق مع الشكل الزجاجي»).
 * في الليل الظل أسود على تعبئة غامقة، فمابيبانش — وده اللي خلّى الليل مظبوط.
 *
 * النهار بقى بنفس مفردات الزجاج اللي في [FrostedPanel]: تلوين بيغطي الكارت من حرفه
 * لحرفه بنفس نصف القطر، حد مرسوم **فوق** التلوين (مش تحته زي `Surface`)، غشاء إضاءة
 * فوق، وخط سُمك تحت، وظل خفيف بدل الأسود التقيل. من غير لقطة ضباب: الكروت جوه ليستة
 * بتتمرّر، ولقطة لكل كارت على كل فريم = شغل على تليفونه من غير مقابل.
 */
@Composable
fun ClinicCard(
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color? = null,
    borderColor: androidx.compose.ui.graphics.Color? = null,
    content: @Composable () -> Unit
) {
    val p = LocalPalette.current
    val dark = p.bg.luminance() < 0.35f
    val skin = LocalSkin.current
    val shapes = skin.shapes
    // **قبل الفرعين**: الفرع غير الزجاجي بيقراه، وكان معرّف في مسار الزجاج بس
    // (كومبايل 53137154694: Unresolved reference 'hair' في 159 و162).
    val hair = if (dark) (shapes.hairlineDark ?: shapes.hairline) else shapes.hairline
    // ---- ثيمات مش زجاج ----
    // الكارت الزجاجي هو مسار التطبيق الحالي بالحرف (تحت). الثيمات التانية ليها
    // مادة تانية: مسطح بحد رفيع، أو سطح بظل ناعم، أو حد تقيل بظل صلب بإزاحة.
    // كله من `SkinShapes` و`Skin.cardStyle` — مفيش شاشة اتعرفت على ثيم بالاسم.
    if (skin.cardStyle != CardStyle.GLASS) {
        val shape = RoundedCornerShape(shapes.card)
        val hard = skin.cardStyle == CardStyle.HARD
        Box(
            modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp)
                .drawBehind {
                    if (hard) {
                        // ظل صلب بإزاحة: مستطيل مدوّر بلون الحد، من غير أي تمويه.
                        val off = 4.dp.toPx()
                        drawRoundRect(
                            color = p.line,
                            topLeft = Offset(off, off),
                            size = Size(size.width, size.height),
                            cornerRadius = CornerRadius(shapes.card.toPx(), shapes.card.toPx())
                        )
                    }
                }
                .shadow(
                    // **ظل الكارت من الثيم** (`Skin.cardShadow`): ارتفاعه ولونه.
                    // `null` = نفس ظل اليوم (٨ لعريض، صفر لغيره).
                    elevation = skin.cardShadow?.blur?.dp
                        ?: if (skin.cardStyle == CardStyle.SOFT) 8.dp else 0.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = skin.cardShadow?.color ?: p.glassShadow.copy(alpha = 0.10f),
                    spotColor = skin.cardShadow?.color ?: p.glassShadow.copy(alpha = 0.10f)
                )
                .clip(shape)
                .background(color ?: p.surface)
                .then(if (skin.glass.cardTopLine != null) Modifier.drawBehind { cardTopLine(skin.glass.cardTopLine!!) } else Modifier)
                .then(
                    // **حد الشعرة من الثيم** على الكارت المصمت كمان، مش على الزجاج بس.
                    // `null` = نفس الحد القديم (`p.line`).
                    if (hard || skin.cardStyle == CardStyle.FLAT || hair != null)
                        Modifier.border(
                            shapes.borderWidth,
                            borderColor ?: hair ?: p.line,
                            shape
                        )
                    else Modifier
                )
        ) {
            Column(Modifier.padding(shapes.cardPadding)) { content() }
        }
        return
    }
    if (dark) {
        Surface(
            // **خط الإضاءة العلوي في الليل كمان.** المسار الليلي كان `Surface` وبس،
            // والنهاري بيرسم `SkinGlass.cardTopLine`، والستة كلهم `cardStyle = GLASS` —
            // يعني في الليل كل كروت `ClinicCard` كانت من غير الخط، والشكل بيختلف بين
            // النهار والليل في نفس الشاشة.
            modifier = modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp)
                .then(
                    skin.glass.cardTopLine?.let { line ->
                        Modifier.drawBehind { cardTopLine(line) }
                    } ?: Modifier
                ),
            shape = RoundedCornerShape(shapes.card),
            // الزجاج: نفس الكارت ونفس الحشو ونفس نصف القطر — الشفافية والحد الشعري بس هما
            // اللي اتغيروا، فالخلفية الناعمة بتبان من ورا الكارت.
            // شفافية السطح الليلي من الثيم (`Skin.cardFillAlpha`) — ٠٫٣٠ = شكل اليوم.
            // **مضروبة في شفافية السطح الأصلية، مش مستبدلة بيها**: سطح الزجاج الغامق
            // `0x17FFFFFF` أصلًا شفاف، و`copy(alpha = 1f)` عليه كان بيطلّع كارت أبيض
            // مصمت في الليل.
            // سطح الكارت: لو الثيم بيدموج أكسنت في السطح (`cardFillMixAccent`، نيون ٨٪)
            // بيدموجه هنا — بدل ما كل شاشة تعمل المزج بنفسها أو تفرّع على المعرّف.
            color = (
                color ?: com.drbadr.myclinic.ui.skins.mixToward(
                    p.surface, p.accent, skin.cardFillMixAccent
                )
            ).copy(alpha = p.surface.alpha * skin.cardFillAlpha),
            // المحتوى جوّه الكارت بيتلوّن من هنا. من غير السطر ده Surface بيسيب
            // LocalContentColor على الأسود الافتراضي، فأي Text مش بيحدد لونه
            // بيطلع أسود على كارت غامق — ودي أول ملاحظة في الوضع الليلي.
            contentColor = p.text,
            border = BorderStroke(0.9.dp, (borderColor ?: Color.White).copy(alpha = 0.30f)),
            shadowElevation = 4.dp
        ) {
            Column(Modifier.padding(shapes.cardPadding)) { content() }
        }
        return
    }
    val shape = RoundedCornerShape(shapes.card)
    val base = color ?: p.surface
    val veil = GlassSpec.CARD_VEIL_LIGHT
    val shadowColor = p.glassShadow.copy(alpha = GlassSpec.CARD_SHADOW_ALPHA)
    // **حد الشعرة من الثيم** (`SkinShapes.hairline`) — وبيطبّق على مسار الزجاج كمان،
    // مش على الكارت المصمت بس. `null` = نفس الحد القديم بالحرف.
    val edge = borderColor ?: hair ?: p.glassEdge
    val edgeAlpha = when {
        borderColor != null -> GlassSpec.CARD_EDGE_TINTED
        hair != null -> 1f
        else -> GlassSpec.CARD_EDGE_LIGHT
    }
    val edgeWidth = if (hair != null) shapes.borderWidth else 1.dp
    Box(
        modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp)
            .shadow(
                // ظل الكارت من الثيم لو حدده (`Skin.cardShadow`)، وإلا ظل الزجاج.
                elevation = skin.cardShadow?.blur?.dp ?: GlassSpec.CARD_SHADOW_DP.dp,
                shape = shape,
                clip = false,
                ambientColor = skin.cardShadow?.color ?: shadowColor,
                spotColor = skin.cardShadow?.color ?: shadowColor
            )
            .clip(shape)
            .drawBehind {
                // ١) التلوين: من حرف الكارت لحرفه، مقصوص على نصف قطره — مفيش إطار فاضي.
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(base.copy(alpha = veil), base.copy(alpha = veil - GlassSpec.VEIL_STEP))
                    ),
                    size = size
                )
                // ٢) غشاء الإضاءة على السطح العلوي.
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(p.glassSheen.copy(alpha = GlassSpec.TOP_OVERLAY), Color.Transparent)
                    ),
                    size = Size(size.width, size.height * 0.45f)
                )
                // ٣) خط السُمك في القاع.
                drawLine(
                    color = p.glassFoot.copy(alpha = GlassSpec.FOOT_ALPHA),
                    start = Offset(0f, size.height - 1.dp.toPx()),
                    end = Offset(size.width, size.height - 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
                // ٤) خط الإضاءة الثابت أعلى الكارت (`SkinGlass.cardTopLine`) — `inset 0 1px 0`
                // في البروتوتايب، مش لمعان متحرك.
                skin.glass.cardTopLine?.let { cardTopLine(it) }
            }
            .drawWithContent {
                drawContent()
                // الحد فوق المحتوى وعلى نفس الشكل: الحلقة اللي الدكتور شافها كانت ظل
                // بيدخل جوه الكارت، مش خط مرسوم على حرفه.
                drawOutline(
                    outline = shape.createOutline(size, layoutDirection, this),
                    color = edge.copy(alpha = edgeAlpha),
                    style = Stroke(width = edgeWidth.toPx())
                )
            }
    ) {
        Column(Modifier.padding(shapes.cardPadding)) { content() }
    }
}

/**
 * خط الإضاءة الثابت أعلى الكارت (`SkinGlass.cardTopLine`).
 *
 * البروتوتايب بيرسمه `inset 0 1px 0` — سطر واحد رفيع على الحرف العلوي، مش لمعان على
 * الكارت. بيترسم فوق الكارت المقصوص، فالحواف المدوّرة بتقصّه لوحدها.
 */
private fun DrawScope.cardTopLine(color: Color) {
    drawLine(
        color = color,
        start = Offset(0f, 0.5.dp.toPx()),
        end = Offset(size.width, 0.5.dp.toPx()),
        strokeWidth = 1.dp.toPx()
    )
}

/**
 * ارتفاع الشريط العايم — الرقم الوحيد اللي بيتقاس منه.
 *
 * الشريط من 1748a42 وهو فوق المحتوى (overlay) مش في خانه لوحده، فآخر سطر في أي
 * ليستة بيقعد تحته ومش بيتوصل له. الحل مش رقم في كل شاشة: كل ليستة بتاخد
 * [screenBottomInset]، والرقم هنا بيتغيّر مرة واحدة لو الشريط اتغيّر.
 */
val BarHeight = 104.dp

/**
 * عدّاد بيتحرّك لما سجل التنبيهات يتغيّر من أي حتة — حتى من خدمة الإشعارات
 * اللي مالهاش AppState. الشارة في الدرج بتقرا الاتنين: [AppState.revision]
 * وده.
 */
object AlertSignal {
    var version by androidx.compose.runtime.mutableStateOf(0)
}

/**
 * مسافة صغيرة تحت المحتوى القابل للتمرير.
 *
 * كانت BarHeight (١٠٤dp) لما كان المحتوى بيعدي تحت الشريط. بعد ما المحتوى نفسه
 * بقى يقف فوق الشريط، الـ١٠٤dp دول بقوا فراغ ميت في آخر كل ليستة — فالرقم الكبير
 * اتنقل للمكان الصح: على صندوق المحتوى في App.kt، واللي فضل هنا تنفّس بسيط.
 */
fun Modifier.overBarInset(): Modifier =
    // ليستة بتترسم **فوق** الشريط العايم (الدرج) مش جوه صندوق المحتوى اللي App.kt
    // بيحجز له BarHeight. المساحة هنا = ارتفاع الشريط + حافة النظام + تنفّس ٨dp،
    // وكلها من [BarHeight] نفسه عشان الرقمين مايفترقوش لو الشريط اتغيّر.
    navigationBarsPadding().padding(bottom = BarHeight + 8.dp)

fun Modifier.screenBottomInset(): Modifier =
    // **المحتوى بيعدّي تحت البار، والحجز بقى جوه الـscroll** (طلبه ٢٩/١٢ ٢٢:١٢:
    // «المحتوى يعدّي تحت البار — مفيش حجز مساحة على الشاشة، وbottom padding جوه
    // الـscroll بس عشان آخر صف يوصل»). الشل مابيحجزش حاجة خلاص، فأي ليستة جواه
    // لازم تحجز بنفسها: ارتفاع الشريط + حافة النظام + تنفّس ٨dp، عشان آخر صف
    // يتسكرول لحد فوق الكبسولة وميفضلش مستحيل توصله. نفس رقم [overBarInset].
    navigationBarsPadding().padding(bottom = BarHeight + 8.dp)

/**
 * الحافة اللي مش محتاجة تحجز الشريط: شاشة القفل والحوارات كاملة الشاشة.
 *
 * دي بتغطي الشريط (أو مالهاش شريط)، فحجز ١٠٤dp جواها كان هيبعد المحتوى عن تحت من
 * غير سبب. الرقم هنا حافة النظام + تنفّس ٨dp وبس.
 */
fun Modifier.screenEdgeInset(): Modifier =
    navigationBarsPadding().padding(bottom = 8.dp)

/**
 * أيقونة بلون من اللوحة، ومجموعة الثيم.
 *
 * **المجموعة بتتحوّل هنا في مكان واحد** ([iconFor]): النداءات كلها بتفضل بتقول
 * `R.drawable.ic_x`، والثيم بيختار `ic_out_*` / `ic_fill_*` / `ic_two_*`.
 *
 * [selected] بتلف الأيقونة بالزاوية اللي الثيم بيحددها (`selectedRotationDeg`) —
 * الأيقونة المختارة في الشريط هي اللي بتاخدها، والباقي بيفضل زي ما هو.
 */
@Composable
fun LineIcon(
    id: Int,
    size: Int,
    tint: androidx.compose.ui.graphics.Color,
    desc: String? = null,
    selected: Boolean = false
) {
    val skin = LocalSkin.current
    val icons = skin.icons
    // **الأساسي بياخد أيقوناته الأصلية** (`ic_*`). كان بياخد `ic_out_*` لأن
    // `IconSet.OUTLINE` هي الافتراضي، و١٧ من ١٨ أيقونة مساراتها مختلفة — يعني
    // شكل التطبيق الحالي اتغيّر من غير ما حد يطلب.
    val drawable = if (skin.id == com.drbadr.myclinic.ui.skins.Skins.DEFAULT_ID) id
    else com.drbadr.myclinic.ui.skins.iconFor(
        id,
        if (skin.id == "bubbly" || skin.id == "brutal") com.drbadr.myclinic.ui.skins.IconSet.FILLED else icons.set
    )
    // سُمك الخط والتعبئة من الثيم، بمسارات الكَتلوج (`CatalogIcons.kt`).
    val catalog = if (skin.id == com.drbadr.myclinic.ui.skins.Skins.DEFAULT_ID) null
    else com.drbadr.myclinic.ui.skins.catalogPainter(
        id, skin.id, selected, tint, LocalPalette.current.surface
    )
    Icon(
        painter = catalog ?: painterResource(id = drawable),
        contentDescription = desc,
        tint = if (catalog != null) Color.Unspecified else tint,
        modifier = Modifier
            .size(size.dp)
            .iconPulse(selected)
            .graphicsLayer {
                rotationZ = if (selected) icons.selectedRotationDeg else 0f
            }
    )
}

/**
 * اسم اللي داخل، من مستند عضويته هو — مش نص ثابت.
 *
 * كان «د. محمود» مكتوب في الكود، فأي حساب تاني داخل كان الهيدر بيقول عليه د. محمود
 * (والمساعد بإيميله حتى لو ليه اسم). الاسم بقى بييجي من `users/{uid}.name` عبر
 * [IdentityState.Ready.name]، ولو المستند مالوش اسم بنرجع للإيميل — وهو حاجة حقيقية
 * بتخص الحساب، مش اسم حد تاني.
 */
fun displayName(state: AppState): String = when (val i = state.identity) {
    is IdentityState.Ready -> com.drbadr.myclinic.core.displayNameOf(i)
    else -> ""
}

/** الدور تحت الاسم (SPEC 138): «مدير» أو «مساعد». */
fun roleLabel(state: AppState): String = when (val i = state.identity) {
    is IdentityState.Ready -> if (i.role == Role.ADMIN) "مدير" else "مساعد"
    else -> ""
}

/**
 * الهيدر: 60dp، خلفية surface، خط سفلي 1dp. من اليمين للشمال: همبرجر · الاسم والدور ·
 * البحث · وفي الآخر (الشمال) القمر والجرس والمحفظة مع بعض — بترتيب [HEAD_ACTIONS].
 */
@Composable
fun ClinicHeader(state: AppState, onMenu: () -> Unit) {
    val p = LocalPalette.current
    // نفس القياس اللي في Glass.kt و`ClinicBottomBar`: الليل هو لوحة خلفيتها أقل من ٠٫٣٥ سطوع.
    val dark = p.bg.luminance() < 0.35f
    var q by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    // الخانة اتفتحت وخدت فوكس ولا لأ. من غير العلم ده، أول فريم بعد الدوسة على «بحث»
    // بيجيب `isFocused = false` (الخانة لسه مااتفوّكستش — الفوكس بيتطلب بعد ١٢٠ مللي
    // عشان الأنيميشن)، و`onFocusChanged` كان بيرجّع `expanded = false` في نفس الفريم:
    // الخانة تفتح وتقفل قبل ما حد يشوفها. ده سبب «مفيش عقدة SetText» في ١٩ تست.
    var hadFocus by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    // **الخانة بتقفل لما تسيبه، بكل الطرق.** SPEC 4.4.2: «الخروج من البحث (رجوع، أو
    // ضغط بره، أو مسح الكلام) بيرجّع الخانة أيقونة تاني — ممنوع تفضل مفتوحة».
    // الرجوع كان بيمشي في التطبيق والخانة مفتوحة فوق الشاشة الجديدة، والرحلة اللي
    // بتتغيّر (دوسة على تاب تحت) كانت بتسيبها مفتوحة كمان. الرجوع هنا بيقفل البحث
    // بس ومابيخرجش من الشاشة، والفوكس بيتشال عشان الخانة ماترجعش تتفتح لوحدها.
    androidx.activity.compose.BackHandler(enabled = expanded) {
        expanded = false
        q = ""
        hadFocus = false
        focusManager.clearFocus()
        keyboard?.hide()
    }
    LaunchedEffect(state.route) {
        if (expanded) {
            expanded = false
            q = ""
            hadFocus = false
        }
    }
    // المرضى بس، وبالدالة اللي التطبيق كله بيستخدمها: `PatientSearch` بتطبّع الهمزة
    // والتاء المربوطة و«ال» التعريف والأرقام العربية، وبتقدّم اللي اسمه بيبدأ بالكلمة.
    // كان هنا `contains` بالحرف، فـ«احمد» ماكانش بيلاقي «أحمد» — والدالة كانت موجودة
    // ومفيش حد بينادي عليها.
    val canSearchPatients = state.identity.can("patients")
    val results = if (q.isBlank() || !canSearchPatients || state.readFailed) emptyList()
    else com.drbadr.myclinic.core.PatientSearch.patients(state.repo.patients(), q)
    Column(
        // **آخر ارتفاع الهيدر** — بكسل في إحداثيات الجذر. الجذر بيستخدمه في مراقب
        // اللمس: أي ضغطة تحته وهي الخانة مفتوحة = «ضغط بره» في SPEC 4.4.2.
        Modifier.onGloballyPositioned { state.headerBottomPx = it.boundsInRoot().bottom }
    ) {
        // **خلفية الهيدر من الثيم، وشريط الحالة بياخد نفس اللون.**
        //
        // الدكتور ١/١ (بصورة من تليفونه): «الشريط اللي في البطارية والساعة فوق أسود عن
        // التطبيق. لازم يتحسب كأنه جزء من التطبيق». السبب إن `SystemBarIcons` كانت
        // **مفيش حد بينادي عليها**، فالنافذة فضلت بلونها الافتراضي (أسود).
        // النموذج: `--bar-bg` بشفافية ٠٫٩٢–٠٫٩٦ (ذهبي `rgba(246,241,231,.94)`،
        // جريء `#ffffff`)، مش ٠٫٥٨. الافتراضي (`barBg = null`) زي ما هو بالحرف.
        val headerBgRaw = (if (dark) (LocalSkin.current.barBgDark ?: LocalSkin.current.barBg)
        else LocalSkin.current.barBg) ?: p.surface.copy(alpha = p.surface.alpha * 0.58f)
        // **الشريط معتم فوق لون الصفحة**، مش شفاف: اللي وراه خلفية النافذة (سودا)،
        // فـ`barBg` بشفافية ٠٫٩٠ كان بيطلع رمادي غامق مختلف عن التطبيق — وده بالحرف
        // اللي في صورة الدكتور ٢/١ (شريط رمادي فوق صفحة كريمي). نفس قاعدة الحباية
        // تحت: `compositeOver(p.bg)` بيدّي اللون اللي العين شايفاه، معتم.
        val headerBg = headerBgRaw.compositeOver(p.bg)
        // **حبر الهيدر من سطوع الشريط، مش من سطوع الصفحة.** ستة ثيمات شريطها غامق
        // في الوضع النهاري كمان (ذهبي/جريء/نيون/بابلِي/مينيمال)، فكان الاسم
        // والأيقونات بيسودّوا على شريط أسود — نفس اللي شافه الدكتور. القرار هنا من
        // سطوع تعبئة الشريط، والحبر من بالِت الثيم الغامق لما الشريط غامق
        // (نفس منطق `barInk` بتاع الشريط السفلي بالحرف).
        val headerDark = headerBg.luminance() < 0.35f
        val ink = if (headerDark) LocalSkin.current.dark else p
        com.drbadr.myclinic.ui.SystemBarIcons(
            dark = headerDark,
            background = headerBg,
            navigationDark = dark,
            navigationBackground = p.bg
        )
        Surface(color = headerBg, shadowElevation = 0.dp) {
            Row(
                // أندرويد 15 (targetSdk 35) بيمدد السطح تحت شريط الحالة: من غير
                // الحجز ده زرار القائمة بيتغطى بشريط النظام والضغطة بتروحله.
                // تحت 35 الشريط محجوز من النظام، والقيمة بتبقى صفر.
                // ارتفاع أدنى ٦٠ مش ارتفاع ثابت: الاسم والدور تحت بعض، وعند 2.0 الاتنين
                // محتاجين أكتر من ٦٠ — والارتفاع الثابت كان بيقص «مدير» من فوق
                // (paragraph=296x60 في صندوق 73x45). الصندوق بيكبر، والخط مابيصغرش.
                Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 60.dp).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                AnimatedVisibility(
                    visible = !expanded,
                    enter = fadeIn(tween(180)) + expandHorizontally(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkHorizontally(tween(220))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(28.dp).clickable { onMenu() }, contentAlignment = Alignment.Center) {
                            LineIcon(R.drawable.ic_menu, 16, ink.text, "القائمة")
                        }
                        // الاسم وتحته الدور (SPEC 138). العمود محدود العرض عشان الاسم
                        // الطويل ما يزقّش أيقونة البحث بره الشاشة — الإيميل بيوصل ٢٥ حرف.
                        Column(Modifier.widthIn(max = 148.dp)) {
                            Text(
                                displayName(state),
                                // حبر الهيدر = توكن `onHeader` جوه تبديل البالِت (`ink`).
                                // `onHeader` بيحل «اسم غامق على شريط غامق» في خمس ثيمات
                                // (main)، و`ink` بيبدّل للبالِت الغامق لما الشريط يبقى غامق
                                // (panel-alpha) — الاتنين محتاجين، فبناخد التوكن من البالِت الصح.
                style = TextStyle(fontSize = TS.brand, fontWeight = FontWeight.Bold, color = ink.onHeader),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            val role = roleLabel(state)
                            if (role.isNotBlank()) {
                                Text(
                                    role,
                                    style = TextStyle(fontSize = TS.meta, color = ink.onHeader.copy(alpha = 0.78f)),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                // البحث: مقفول = أيقونة صغيرة لوحدها. تتلمس → بتتفتح وتكبر خانة،
                // تسيبها (أو تتقفل بـ ✕) → ترجع أيقونة. الحركة هي اللي بتقول إنها بتتفتح.
                val focus = remember { androidx.compose.ui.focus.FocusRequester() }
                LaunchedEffect(expanded) {
                    // العلم اللي الجذر بيقراه — بيتكتب قبل تأخير الفوكس، وإلا الضغطة
                    // في أول ١٢٠ مللي تبان «بره بحث» والخانة لسه مفتوحة.
                    state.searchOpen = expanded
                    if (expanded) {
                        kotlinx.coroutines.delay(120)
                        focus.requestFocus()
                    } else {
                        // القفل بيرجع مع القفل: العلم بيتصفّر لما الخانة تتقفل، وإلا
                        // الفتحة التانية بتلاقي `hadFocus = true` من الفتحة الأولى
                        // وتقع في نفس السباق.
                        hadFocus = false
                    }
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    if (!expanded) {
                        Box(
                            Modifier.size(42.dp).clip(RoundedCornerShape(50))
                                // **زجاج، مش قرص مصمت** (شكوى الدكتور ٢/١: «دايرة البحث
                                // رمادية مصمتة، مش زجاج زي باقي الشاشة»). على شريط غامق
                                // الغشاء بقى من حبر الشريط بشفافية ١٠٪ + حد شعري لامع —
                                // نفس منطق زجاج الشاشة، ومفيش تعبئة معتمة. على شريط فاتح
                                // (الأساسي نهارًا) الشكل القديم زي ما هو بالحرف.
                                .background(
                                    if (headerBg.luminance() < 0.35f) ink.text.copy(alpha = 0.10f)
                                    else p.surface2.copy(alpha = 0.72f)
                                )
                                // الحد الأبيض ٠٫٥٥ حد زجاج على خانة فاتحة. على الغامق بيقرا
                                // حلقة بيضا حوالين أيقونة صغيرة، فبيخف لحد لامع بدل ما يتشال:
                                // نفس الشكل، إضاءة الليل.
                                .border(
                                    0.9.dp,
                                    if (headerBg.luminance() < 0.35f) Color.White.copy(alpha = 0.22f)
                                    else Color.White.copy(alpha = 0.55f),
                                    RoundedCornerShape(50)
                                )
                                .clickable { expanded = true },
                            contentAlignment = Alignment.Center
                        ) {
                            LineIcon(R.drawable.ic_search, 18, ink.muted, "بحث")
                        }
                    } else {
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp),
                            shape = RoundedCornerShape(com.drbadr.myclinic.ui.skins.LocalShapes.current.chip),
                            tint = p.surface2,
                            topAlpha = 0.55f,
                            bottomAlpha = 0.40f
                        ) {
                            // **fillMaxSize هنا كانت بتخلي صف نتايج البحث ارتفاعه صفر.**
                            // الجلاس بانل ارتفاعه `heightIn(min = 42.dp)` بس، والـRow جواه
                            // بـfillMaxSize كانت بتاخد أقصى ارتفاع متاح — وهو ارتفاع النافذة
                            // كله. فالهدّر كله (Surface) بقى بارتفاع الشاشة، وSurface النتايج
                            // اللي تحته اتقاس على صفر: العقدة في الشجرة ومساحتها 0×0
                            // (اتقاس بمسبار: Rect(0,0,0,0) للصف، والهيدر 1233×2673).
                            // العرض بس، والارتفاع من المحتوى/الحد الأدنى.
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LineIcon(R.drawable.ic_search, 18, p.muted)
                                // الكبسولة كلها بتفتح الكتابة. خانة النص نفسها بتاخد ~٢٤dp من
                                // فوق، والباقي من الكبسولة (٤٢dp) كان بيتداس على الفاضي —
                                // والدكتور بيقول «البحث مش شغال» وهو بيدوس في نص الكبسولة.
                                // اللمس في أي حتة منها بيركّز على الخانة وبيفتح الكيبورد.
                                val fieldClick = remember { MutableInteractionSource() }
                                Box(
                                    Modifier.weight(1f).clickable(
                                        interactionSource = fieldClick,
                                        indication = null
                                    ) {
                                        focus.requestFocus()
                                        keyboard?.show()
                                    }
                                ) {
                                    if (q.isEmpty()) {
                                        Text(
                                            // البحث بيرجّع مرضى بس (الحجز والدوا مكانهم شاشاتهم)،
                                            // فالخانة تقول كده بدل ما توعد بحاجة مش موجودة.
                                            "ابحث عن مريض بالاسم أو الرقم",
                                            style = TextStyle(fontSize = 17.sp, color = p.muted),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            // **في نص الخانة** (طلبه 29/12 00:18): كان
                                            // ملزوق في ناحية العدسة وسايب فراغ كبير على
                                            // الناحية التانية، فالشكل بيبان مكسور.
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    BasicTextField(
                                        value = q,
                                        onValueChange = { q = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            fontSize = 17.sp,
                                            color = p.text,
                                            // نفس مكان الوقوف: اللي بيكتب بيكمّل في نص
                                            // الخانة، مش ينط من ناحية لناحية.
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        ),
                                        cursorBrush = SolidColor(p.primaryDark),
                                        modifier = Modifier.fillMaxWidth()
                                            .focusRequester(focus)
                                            .onFocusChanged {
                                                // الإغلاق بعد ما الخانة تكون اتفتحت فعلًا:
                                                // «فقدت الفوكس» قبل ما تاخده مش سبب نقفل.
                                                if (it.isFocused) hadFocus = true
                                                // **بأي كلام، مش بس وهي فاضية.** الشرط كان
                                                // كمان `q.isBlank()`، فاللي بيكتب «احمد»
                                                // ويسيب الخانة كانت تفضل مفتوحة على الشاشة
                                                // (SPEC 4.4.2: «ممنوع تفضل مفتوحة»). القفل
                                                // بيمشي بنفس طريق الـ✕ بالحرف — الخانة
                                                // أيقونة تاني، والكلام بيتشال، فالنتايج
                                                // ماتفضلش معلّقة تحت الهيدر وهو مقفول.
                                                else if (hadFocus) {
                                                    expanded = false
                                                    q = ""
                                                    hadFocus = false
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
                if (expanded) {
                    Box(
                        Modifier.sizeIn(minWidth = 32.dp, minHeight = 32.dp).clickable {
                            q = ""
                            expanded = false
                            keyboard?.hide()
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✕", style = TextStyle(fontSize = 16.sp, color = ink.muted))
                    }
                }
                // أزرار نهاية الهيدر — الشمال في RTL: القمر والجرس والمحفظة **مع بعض**،
                // بنفس ترتيب [HEAD_ACTIONS] اللي `HeadBarOrderTest` بيقيسه. مابيتحركوش
                // لما البحث يتفتح: الاسم والهمبرجر هما اللي بيختفوا، والخانة بتاخد
                // اللي فضل — فالأزرار بتفضل في مكانها اللي اتعوّد عليه.
                //
                // **زرار التحديث مش هنا وممنوع يرجع** — اتشال بقراره ٢٥/١٢، والبحث في
                // الهيدر بيعمل اللي كان بيعمله (بيقرا من السحابة لما ترجع للتطبيق).
                val ctx = LocalContext.current
                val unread = remember(state.revision, AlertSignal.version) { AlertLog.unread(ctx).size }
                // فلوس النهاردة من **نفس المصدر** اللي كارت «محصّل النهاردة» في الرئيسية
                // بيقرا منه بالحرف: `Money.collectedToday`، ومكتوبة بنفس `Money.text`.
                // لو اتنين حسبوا الرقم ده كل واحد بطريقته، أي فرق بينهم بيبان للدكتور
                // كتناقض بين الهيدر والرئيسية.
                val todayMoney = remember(state.revision) { Money.collectedToday(state.repo) }
                // والخانة وقت الكتابة: الأزرار بتختفي مع الاسم والهمبرجر، والخانة بتاخد
                // البار. الأرقام على 384dp: وهي مقفولة الخانة بتاخد ~90dp عند الخط 1.0
                // و~200dp عند 2.0 (الأزرار التلاتة 124dp لوحدها)، وبعد ما تختفي بتاخد
                // ~335dp في الحالتين. «بحث كبير في النص» مايتحققش وهي محشورة في 90dp.
                // الأزرار بترجع زي ما هي أول ما تتقفل، ومفيش حاجة اتشالت من الشاشة.
                AnimatedVisibility(
                    visible = !expanded,
                    enter = fadeIn(tween(180)) + expandHorizontally(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkHorizontally(tween(220))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        HEAD_ACTIONS.forEach { action ->
                            // مكان الزرار على الشاشة: الدايرة بتفتح من هنا. **مكان كل
                            // زرار لوحده** — اللي بيتقاس هو اللي بيتضغط، مش آخر واحد
                            // اترسم (القمر كان بياخد مكان المحفظة اللي جنبه).
                            val reveal = LocalThemeReveal.current
                            val view = androidx.compose.ui.platform.LocalView.current
                            var at by androidx.compose.runtime.remember(action) {
                                androidx.compose.runtime.mutableStateOf(Offset.Zero)
                            }
                            // **مفيش `clip` على الصندوق اللي شايل الشارة.** القصّ الدايري
                            // على 40dp كان بيقطع ركن الشارة فوق يمين، فالرقم يبان ناقص
                            // (شكوى الدكتور 28/12 23:27: «الرقم مش بيبان كامل»). القصّ
                            // اتنقل جوه على زرار الأيقونة نفسه، والشارة بترسم على الصندوق.
                            Box(
                                Modifier.size(44.dp)
                                    .onGloballyPositioned { at = it.boundsInRoot().center }
                                    .clickable {
                                    when (action) {
                                        HeadAction.MOON -> if (!reveal.flip(view, state, at)) state.toggleDark()
                                        HeadAction.BELL -> state.open(Route.Notifications)
                                        HeadAction.WALLET -> state.open(Route.Accounts)
                                    }
                                },
                                contentAlignment = Alignment.Center
                            ) {
                                LineIcon(
                                    when (action) {
                                        // **شمس في النهار، قمر في الليل** (قرار الأب ٢/١):
                                        // الهيدر كان بيرسم قمر الساعة ١٢ الظهر في الثيم
                                        // الافتراضي. الرسمة واحدة في الاتنين — نفس مسارات
                                        // SUN في الكتالوج — فمفيش شكلين لنفس الزر.
                                        HeadAction.MOON ->
                                            if (state.dark) R.drawable.ic_moon else R.drawable.ic_sun
                                        HeadAction.BELL -> R.drawable.ic_bell
                                        HeadAction.WALLET -> R.drawable.ic_wallet
                                    },
                                    20,
                                    if (action == HeadAction.MOON && state.dark) ink.primaryDark else ink.muted,
                                    action.desc
                                )
                                // **شارة برقم، مش نقطة.** الجرس: عدد الإشعارات اللي مش مقروءة
                                // (نفس مصدر الدرج: AlertLog). المحفظة: محصّل النهاردة، نفس رقم
                                // كارت الرئيسية.
                                // صفر مابيرسمش حاجة. والرقم بيتقاس قبل ما يتعرض: لو مش داخل
                                // في مساحة الأيقونة بالحرف اللي التطبيق بيرسمه بيه، الشارة
                                // بترجع نقطة بدل رقم مقصوص — رقم مقصوص أسوأ من نقطة.
                                val badge = when (action) {
                                    // **الرقم كامل، من غير سقف** (طلبه 28/12 23:40): كان
                                    // بيتقصّر على «9+» والرقم الحقيقي مايبانش.
                                    HeadAction.BELL -> if (unread > 0) unread.toString() else null
                                    // الرقم بس من غير «ج.م»: الشارة مش سطر فلوس، والنص
                                    // الطويل كان بياخد مساحة الأيقونة كلها.
                                    // **الشارة دي فلوس**: محصّل النهاردة. الشارة كانت
                                    // بتترسم لكل الحسابات — مساعد من غير «الحسابات» كان
                                    // بيشوف إجمالي اللي اتلمّ في الهيدر من غير ما يفتح
                                    // أي شاشة. الزرار بيفضل (بيفتح الحسابات وبقول السبب)،
                                    // والرقم بس هو اللي بيتقفل.
                                    HeadAction.WALLET -> if (state.identity.canSeeMoney() && todayMoney > 0L)
                                        badgeMoney(todayMoney) else null
                                    else -> null
                                }
                                if (badge != null) {
                                    // نطّة العدّاد: مرة واحدة لما الرقم يتغيّر، و`bellBadgeBounce`
                                    // بترجع `this` على الثيم الأساسي (مالهاش حركة أصلاً).
                                    NumberBadge(
                                        badge, p.danger, p.onFill,
                                        Modifier.align(Alignment.TopEnd).then(
                                            if (action == HeadAction.BELL) Modifier.bellBadgeBounce(badge)
                                            else Modifier
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        // نتايج البحث تحت الهيدر، كارت عريض.
        if (results.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                shape = RoundedCornerShape(com.drbadr.myclinic.ui.skins.LocalShapes.current.card),
                color = p.surface,
                border = BorderStroke(1.dp, p.line),
                shadowElevation = 6.dp
            ) {
                Column(Modifier.padding(vertical = 6.dp)) {
                    results.forEach { pt ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                q = ""
                                state.open(Route.PatientFile(pt.id))
                            }.padding(horizontal = 14.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(pt.name, style = TextStyle(fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = p.text))
                            Text(pt.phone, style = TextStyle(fontSize = 12.sp, color = p.muted))
                        }
                    }
                }
            }
        }
        // قايمة فاضية ليها معنيين، والدكتور محتاج يفرّق بينهم: «مفيش مريض بالاسم ده»
        // و«مش قادر أقرا». من غير السطر ده البحث الفاضي شكله خانة ميتة.
        // **تلات حالات ممنوع يبانوا زي بعض.** `canSearchPatients` بترجع false لأي هوية
        // مش Ready، فالبحث كان بيفضل ساكت خالص وهو لسه بيحمّل الهوية أو بعد فشل قراية —
        // نفس شكل «مفيش مريض بالاسم ده» بالظبط، والدكتور يفتكر إن الاسم مش موجود.
        // الحالات: (١) الهوية لسه بتتحمّل أو فشلت، (٢) القراية نفسها فشلت،
        // (٣) قراية ناجحة ومفيش مطابقة — ودي الوحيدة اللي تقول «مفيش مريض».
        if (q.isNotBlank() && results.isEmpty()) {
            // **تلات حالات، تلات جمل مختلفة — ومفتاح ناقص مش قراية فاشلة.**
            // الخلط بينهم كان بيرجّع «مش قادر أقرا» للمساعد اللي معندوش صلاحية
            // «المرضى»، وده كلام غلط: هو مش بيحاول يقرا أصلاً.
            val msg = when {
                state.identity !is IdentityState.Ready -> "مش قادر أقرا المرضى دلوقتي — جرّب تاني"
                !canSearchPatients -> "مالكش صلاحية تشوف المرضى"
                state.readFailed -> "مش قادر أقرا المرضى دلوقتي — جرّب تاني"
                else -> "مفيش مريض بالاسم أو الرقم ده"
            }
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                shape = RoundedCornerShape(com.drbadr.myclinic.ui.skins.LocalShapes.current.card),
                color = p.surface,
                border = BorderStroke(1.dp, p.line),
                shadowElevation = 6.dp
            ) {
                Text(
                    msg,
                    style = TextStyle(fontSize = 13.5.sp, color = p.muted),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(0.8.dp).background(p.line.copy(alpha = 0.45f)))
    }
}

/**
 * رقم الشارة، مختصر لما يكبر.
 *
 * الشارة في الهيدر عرضها محدود (جنب أيقونة ٢٠dp)، و«1,000,000» عند 7 خانات طلعت
 * **بره الشاشة** ومقطوعة: قياس تشغيل 52649416937 على إطار bidi-money-f1.0 —
 * index 8 at x=5.0 بعد 63.0، والنص مقصوص عند حرف الشاشة الشمال.
 * الرقم الكامل لسه في كارت «تحصيل النهاردة» (1,000,000 ج.م على سطر واحد) وفي
 * شاشة الحسابات، فالشارة بتقول المقدار: 1M / 1.2M / 999,999.
 */
internal fun badgeMoney(pounds: Long): String {
    if (pounds < 1_000_000L) return Money.textOf(pounds).substringBefore(" ")
    val tenths = (pounds + 50_000L) / 100_000L
    val whole = tenths / 10L
    val frac = tenths % 10L
    return if (frac == 0L) whole.toString() + "M" else whole.toString() + "." + frac + "M"
}

/**
 * شارة رقم صغيرة في ركن الأيقونة (الجرس/المحفظة).
 *
 * **الرقم بيتقاس قبل ما يتعرض.** مقاسه 9sp، ولو النص مش داخل في عرض الأيقونة
 * (40dp ناقص الهامش) بالخط اللي التطبيق بيرسم بيه فعلاً — عند تقيل الخط 2.0 مثلاً —
 * بترجع نقطة 7dp زي الأول. رقم مقصوص بالنقط أو رقم طالع بره الأيقونة أسوأ من نقطة:
 * الأول بيوعد برقم مش مقروء، والتاني بيتداخل مع الأيقونة اللي جنبه.
 */

@Composable
private fun NumberBadge(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    ink: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold)
    // **الرقم بيترسم دايمًا، ومابيتحولش لنقطة.** قبل كده لو النص مش داخل في 30dp
    // الشارة بقت نقطة 7dp — الدكتور شاف نقطة حمرا مكان الرقم وسمّاها «الرقم مش بيبان
    // كامل». الحل: الشارة بتاخد عرضها، والقصّ الدايري على الأيقونة اتشال من الصندوق
    // اللي شايلها، فبتطلع كاملة فوق يمين.
    Box(
        modifier.padding(top = 1.dp, end = 1.dp)
            .heightIn(min = 14.dp)
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(horizontal = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        // الحبر من اللوحة (`p.onFill`: أبيض نهارًا، #131C24 ليلًا) — الأبيض الثابت
        // كان بيكسر بوابة S21 ويبقى غير مقروء على أحمر الليل.
        Text(text, style = style, color = ink, maxLines = 1)
    }
}

/** الشريط السفلي: 50dp، خمسة عناصر، الأيقونة 19 والتسمية 10.2، النشط غامق وملوّن. */
@Composable
fun ClinicBottomBar(
    state: AppState,
    current: Route,
    onMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalPalette.current
    data class Item(val route: Route?, val label: String, val icon: Int, val perm: String? = null)
    // الشريط السفلي في الصفحة بيتفلتر بنفس الصلاحيات (app.js:1437: navItems = ROUTES
    // .filter(can)) — تاب «التقارير» مش بيظهر للي مالوش «reports».
    val items = listOf(
        Item(Route.Home, "الرئيسية", R.drawable.ic_home),
        Item(Route.Bookings, "الحجوزات", R.drawable.ic_bookings, "book"),
        Item(Route.Patients, "المرضى", R.drawable.ic_patients, "patients"),
        // **«المالية» بعد المرضى** (٢ يناير ٢٠٢٧): ترتيب الأب بالحرف
        // الرئيسية · الحجوزات · المرضى · المالية · التقارير · المزيد.
        // (كانت مكان «الفواتير» تاني تاب؛ الترتيب هو اللي اتغيّر، مش المحتوى.)
        Item(Route.Finance, "المالية", R.drawable.ic_payments, "accounts"),
        Item(Route.Reports, "التقارير", R.drawable.ic_chart, "reports"),
        Item(null, "المزيد", R.drawable.ic_menu)
    ).filter { item -> item.perm?.let { state.identity.can(it) } ?: true }
    // سبعة ثيمات الكَتلوج ليهم شكلهم. الأساسي بيكمّل تحت زي ما هو بالحرف.
    if (LocalSkin.current.id != com.drbadr.myclinic.ui.skins.Skins.DEFAULT_ID) {
        ThemedBottomBar(
            items.map { item ->
                BarTab(item.label, item.icon, item.route != null && item.route.id == current.id) {
                    val route = item.route
                    if (route == null) onMore() else state.open(route)
                }
            },
            modifier
        )
        return
    }
    // الشريط الزجاجي: نفس الارتفاع ونفس الخمسة عناصر ونفس الترتيب. اللي بيتحرك هو
    // مستطيل خفيف تحت التاب النشط، بينزلق بينهم في ٢٦٠ مللي ثانية بدل ما يقفز —
    // نفس إحساس الفيديو من غير ما الشريط نفسه يتحرك من مكانه.
    val activeIdx = items.indexOfFirst { it.route != null && it.route.id == current.id }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val slide by animateFloatAsState(
        targetValue = if (activeIdx < 0) -1f else activeIdx.toFloat(),
        // نابض بكتلة: بيوصل وبيستقر، مش بيرتد ورا الهدف
        // نابض التاب من الثيم: «جريء» بيقف مكانه فورًا، والليكويد بينط أكتر.
        // الافتراضي = نفس رقم الشريط الحالي (0.82 / StiffnessMedium) بالحرف.
        animationSpec = com.drbadr.myclinic.ui.skins.tabSpring(LocalMotion.current),
        label = "nav-pill"
    )
    // شريط عايم: حباية بحواف مدورة، مسافة من اليمين والشمال وتحت، والخمس أيقونات
    // قريبة من بعض جوه الحباية مش موزّعة على الشاشة. المؤشر الزجاجي بينزلق بينهم
    // زي شريط الآيفون، والتسميات تحت الأيقونات زي ما هي.
    // **عرض الحباية من المساحة اللي الشريط واقف فيها، مش من عرض الشاشة.**
    // `screenWidthDp` هو عرض الشاشة كلها، مش المساحة اللي الشريط واقف فيها: النافذة
    // ممكن تكون أضيق من الشاشة (insets، بار جانبي، تقسيم الشاشة)، فالحباية كانت
    // بتتقاس على رقم أكبر من مكانها والتسمية النشطة تطلع بره الحد (اتشاف على
    // api34-font2: x من ١١١٦ لـ١٢٩٤ في نافذة ٧٦٨ بكسل). ملاحظة: `screenWidthDp`
    // **مش** بيتغيّر مع تقيل الخط — كان مكتوب هنا غلط. المقاس مش هو اللي بيتغيّر،
    // المكان اللي الشريط واقف فيه هو اللي أضيق.
    // `maxWidth` هنا هو نفسه اللي الشريط بيتقاس بيه، فالحباية مابتعديش النافذة.
    val dark = p.bg.luminance() < 0.35f
    BoxWithConstraints(modifier.fillMaxWidth().navigationBarsPadding()) {
    val pillW = minOf((maxWidth - 28.dp).coerceAtLeast(0.dp), 340.dp)
    // **الحجاب الضبابي اتشال، والمساحة فضلت** (طلبه ٢٩/١٢: «شيل المساحة الضبابية اللي
    // فوقهم دي خالص»). الـ١٠٤dp دول هما اللي بيدّوا الشريط ارتفاعه وبيخلّوا المحتوى يقف
    // فوقه — من غيرهم الحباية بتنزل وتاخد من مساحة الليستة، و`BottomBarInsetTest` وقع
    // على الخط ٢.٠ بالظبط كده: «آخر صف 826.9dp والشريط يبدأ 777».
    // فالصندوق رجع **فاضي**: نفس الارتفاع، صفر رسم. مفيش تدرّج ولا لون ولا هالة.
    Box(
        Modifier.fillMaxWidth().height(104.dp).align(Alignment.BottomCenter)
    )
    Column(
        // **الحباية بتقعد في آخر الـ104dp مش في أولها.** الصندوق ١٠٤dp (ده الفيد اللي
        // بيموّه آخر المحتوى)، والحباية ٦٠dp كانت بتبدأ عند ١٨ وتخلص عند ٧٨ — يعني
        // تحتها ٢٦dp فراغ ميت جوه نفس الصندوق، وبعده حافة النظام. الدكتور شاف الفراغ
        // ده وقال «ينزل لتحت شوية».
        // النزول هنا **جوه نفس الصندوق**: `BarHeight` و`navigationBarsPadding` زي ما
        // هما، فمفيش inset اتغيّر ومفيش حجز محتوى اتغيّر — الحباية بس اتحركت ١٨dp
        // لتحت، والفراغ تحتها بقى ٨dp + حافة النظام.
        Modifier.fillMaxWidth().align(Alignment.BottomCenter)
            .padding(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // الحباية: زجاج سائل — تلوين خفيف من ألوان التطبيق، حد لامع (سبيكولار) بيلمع
        // من فوق وأطرافه، وظل داخلي تحت. الأيقونات بيضاء عشان تبان على أي لون وراها.
        Box(
            modifier = Modifier.width(pillW).height(60.dp).testTag("bottom-bar-pill")
        ) {
            // ---- **لون واحد مسطّح جوه الحباية** (طلبه ٢٩/١٢ ٢١:٠١: «الحزء الضبابي
            // اللي فوق الأيقونات متشلش لسه»). كان جوه الحباية طبقتين ورا بعض: ڤيل أبيض
            // شفاف ٠٫٥٨ فوق اللي وراها، وتحتيه تدرّج أسود رأسي ٢٪ فوق → ٧٫٢٪ تحت.
            // الڤيل هو اللي بيدّي الإحساس اللبني (الحباية مش سودة ولا أبيض صريح)،
            // والتدرّج هو اللي بيرسم فرق سطوع من فوق لتحت. القياس على إطار 2f3b9c531
            // (عمود ٥٤٠، جوه الحباية من ٢١٦٢ لـ٢٣٣٦): ٢٢٤ فوق و١٩٧ تحت = ٢٧ مستوى
            // فرق جوه الحباية نفسها، وده اللي بيقرا «حاجز ضبابي» فوق الأيقونات.
            // الاتنين اتشالوا. الحباية بقت **لون واحد معتم**، والزجاج فضل في الحافة
            // بس (الحد ١٫٢dp اللي تحت) — مش في تعبئة فوق الأيقونات.
            //   نهار E4E7E3: أفتح من الصفحة اللي وراها (٢٠٥–٢٠٩) فتبان سطح فوقها،
            //   ومش أبيض عشان التسميات والأيقونات تفضل مقروءة.
            //   ليل 1C2126: نفس لون الڤيل القديم بالظبط، معتم من غير تدرّج.
            // تعبئة الحباية من الثيم. الافتراضي هو نفس اللونين بالحرف.
            val barSkin = LocalSkin.current.bar
            // **خلفية الشريط من الثيم** (`barBg`/`barBgDark`) — أو تعبئة الحباية لو
            // الثيم ماحددش. `null` في الاتنين = اللونين القديمين بالحرف.
            // **التعبئة بتترسم معتمة فوق لون الصفحة** (١/١): كل الثيمات بتحط تعبئة
            // شبه معتمة (royal_gold 0xF0، نيون 0xE6، بابلِي 0xEB، مينيمال 0xF5،
            // الأساسي 0xF0، جلاس 0x99) — يعني ~٦٪ من اللي وراها بيبان. الكروت بتعدي
            // من تحت الشريط (ده التصميم)، فصف المريض اللي بعده كان بيطلّ من جوه
            // الحباية: «وصل» والاسم وأيقونة الحذف باينين فوق التابات. اتشاف في
            // لقطات ١/١ على جلاس/نيون/بابلِي/مينيمال/royal_gold.
            //
            // `compositeOver(p.bg)` بيدّي **نفس اللون اللي العين شايفاه دلوقتي** على
            // صفحة فاضية، بس معتم — فاللون ماراحش، والمحتوى اللي ورا اختفى. الافتراضي
            // تعبئته معتمة أصلاً، فمابيتغيّرش ولا بكسل.
            val pillFillRaw = when {
                dark -> barSkin.pillFillDark ?: LocalSkin.current.barBgDark
                    ?: com.drbadr.myclinic.ui.skins.DEFAULT_PILL_FILL_DARK
                else -> barSkin.pillFill ?: LocalSkin.current.barBg
                    ?: com.drbadr.myclinic.ui.skins.DEFAULT_PILL_FILL
            }
            val pillFill = pillFillRaw.compositeOver(p.bg)
            // **الشريط بيقيس نفسه، مش الصفحة.** ستة ثيمات عندهم شريط غامق في الوضع
            // النهاري كمان (`barBg` أسود/غامق على صفحة فاتحة). الحبر كان بيتاخد من
            // `dark` = سواد **الصفحة**، فالتابات الغير نشطة كانت بتطلع بحبر غامق على
            // شريط أسود — مش مقروءة خالص في royal_gold وbrutal ونيون. القرار بقى من
            // سطوع تعبئة الشريط نفسه، والحبر من بالِت الثيم الغامق لما الشريط غامق.
            // الأساسي: تعبئته E4E7E3 نهارًا (فاتحة → نفس المسار القديم بالحرف)،
            // و1C2126 ليلًا (غامقة → بالِت الليل، وهو نفسه `p` في الليل) — يعني
            // الشكل الحالي مابيتغيّرش ولا بكسل.
            val barDark = pillFill.luminance() < 0.35f
            val barInk = if (barDark) LocalSkin.current.dark else p

            // ---- **الظل اتشال خالص** (طلبه ٢٩/١٢، رابع مرة: «في شريط ضبابي فوق الأيقون»).
            // كان ١٢dp ثم ٢dp، والهالة فضلت. الطبقة كانت بترسم ظل الحباية **برّاها**
            // (قصّ `ClipOp.Difference`)، وأي ظل على خلفية فاتحة بيقرا ضباب مش عمق.
            // الحباية معتمة وحدها لامع، فمفيش حاجة محتاجة ظل عشان تفصلها عن اللي وراها.
            Box(
                Modifier.matchParentSize()
                .clip(RoundedCornerShape(LocalShapes.current.bar))
                // الزجاج غامق ملوّن مش أبيض: الأيقونات البيضاء لازم تلاقي حاجة تغمق وراها،
                // وده اللي في الفيديو — الحباية بتاخد لون المحتوى اللي تحتها وبتغمقه.
                // الزجاج محايد: مفيش صبغة من ألوان التطبيق خالص. لون واحد من غير
                // درجة، واللي وراه هو اللي بيدي اللون. ده اللي شال الأخضر.
                // وفي الليل اللون مرفوع (1C2126) مش أسود: الأسود على صفحة سودا
                // بيبان خرم مش لوح — الشريط لازم يبان سطح فوق الصفحة.
                // **لون واحد، مش تدرّج.** التدرّج الأبيض ٠٫٥٠→٠٫٦٢ كان بيرسم فرق
                // سطوع أفقي جوه الحباية عند سطر التسميات — ده الشريط اللي الدكتور شايفه.
                // بلاطة واحدة بلون واحد مالهاش حافة أفقية جواها، فمفيش شريط يتكوّن أصلاً.
                .background(pillFill)
                // **الحافة البيضا هي «الشريط» اللي الدكتور شايفه.** القياس على الإطار:
                // الصف عند ٢٢٦٨ = ٢٤٥٫٨، وجيرانه ٢١٩ و١٧٦. أبيض ٠٫٧٥ فوق خلفية ٢٢٣ =
                // ٢٤٧ — الرقم نفسه. يعني الشريط مش خلفية ورا التسميات، هو حافة الحباية.
                // ٠٫٢٨ بترجّعه لحد لامع (≈٢٣٢) بدل شريط أبيض، والفرق ينزل من ١٩ لخمسة.
                .border(
                    1.2.dp,
                    androidx.compose.ui.graphics.Color.White.copy(alpha = if (dark) 0.30f else 0.28f),
                    // الأساسي حدّه ٢٦ وقصّه ٢٥ (`SkinShapes.barBorder`) — بالبكسل زي ما كان.
                    RoundedCornerShape(LocalShapes.current.barBorder ?: LocalShapes.current.bar)
                )
        ) {
            BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 6.dp).testTag("bottom-bar")) {
                val cell = maxWidth / items.size
                // ---- E: بيتقاس قبل ما يتقرر ----------------------------------
                // القرار مش على مقياس الخط ولا على عرض الشاشة: بنقيس الكلمات الخمسة
                // بالخط اللي التطبيق بيرسمه بيه (11sp، وبالتقيل bold لأنه أسوأ حالة)
                // ونقارنها بالخلية. لو كلهم بيدخلوا، الشريط زي ما هو بالحرف — ده اللي
                // بيخلّي 1.0 و1.3 مايتغيّروش ولا بيكسل. لو واحد مايدخلش، التاب النشط
                // بس بياخد عرض كلمته (بحد أقصى 40% من الشريط) والباقي أيقونات.
                val measurer = androidx.compose.ui.text.rememberTextMeasurer()
                val density = androidx.compose.ui.platform.LocalDensity.current
                val labelStyle = TextStyle(fontSize = LocalSkin.current.bar.labelSp.sp, fontWeight = FontWeight.Bold)
                val needsPx = items.map { it ->
                    measurer.measure(
                        androidx.compose.ui.text.AnnotatedString(it.label),
                        labelStyle,
                        maxLines = 1,
                        softWrap = false
                    ).size.width
                }
                val cellPx = with(density) { cell.toPx() }
                val allFit = needsPx.all { it <= cellPx }
                val degraded = !allFit
                val cap = maxWidth * 0.40f
                val activeNeedsDp = with(density) {
                    (needsPx.getOrNull(activeIdx) ?: 0).toDp()
                }
                // الحد مش زينة: كلمة أطول من 40% بتتقص بنقط، مش بتزقّ الأربع أيقونات
                // بره الشريط. من غير الحد ده، كلمة واحدة طويلة بتفضّي البار.
                val activeW = minOf(activeNeedsDp, cap)
                // **هامش حرف الحباية للتسمية النشطة.** الحباية حرفها مدوّر 26dp، والقوس
                // بيسحب من العرض كل ما الكلمة تنزل تحت. الكلمة النشطة كانت بتاخد عرضها
                // بالظبط وخلاص، فكانت بتقعد ملزوقة في حرف الحباية والقوس بيعدّي على آخر
                // حرف فيها: على api34-font2 (تشغيل ٥٢٢٥١٦٨٠٢٤٤) آخر حبر في «الرئيسية»
                // كان على ٣٫٧px من حد الحباية، وعلى 1.0 على ٤٤٫٧px — يعني الحرف بيلتقي
                // في خط الحافة. الهامش ده بيدّي الكلمة مسافة من الحرف على الناحيتين،
                // فالتاب النشط أي كان مكانه (الرئيسية على اليمين أو المزيد على الشمال)
                // مايلزقش في القوس.
                // 12dp مش رقم مزاج: قوس 26dp على حباية 60dp بيسحب ~10dp من العرض عند
                // آخر سطر من الكلمة على 2.0.
                val edge = 12.dp
                val activeColW = minOf(activeW + edge * 2, maxWidth)
                val restW = if (items.size > 1) (maxWidth - activeColW) / (items.size - 1) else maxWidth
                val widths = items.indices.map { i ->
                    if (!degraded || activeIdx < 0) cell else if (i == activeIdx) activeColW else restW
                }
                val xOf: (Int) -> androidx.compose.ui.unit.Dp = { i ->
                    widths.take(i.coerceIn(0, widths.size)).fold(0.dp) { a, b -> a + b }
                }
                if (activeIdx >= 0 && slide >= 0f) {
                    val ai = activeIdx.coerceIn(0, widths.size - 1)
                    // المؤشر بيفضل على عرض الكلمة نفسها، مش على عرض عمودها الواسع
                    // بالهامش: المؤشر الأوسع من الكلمة بيبان إطار فاضي حواليها.
                    val indW = (if (degraded) activeW else cell) * 0.86f
                    val x0 = if (degraded) xOf(ai) + (widths[ai] - indW) / 2f
                    else cell * slide + (cell - indW) / 2f
                    // نصف قطر الحباية من الثيم، **مقروء هنا مش جوه الرسم**:
                    // `drawWithContent { }` لامدا DrawScope مش @Composable، وقراية
                    // `LocalShapes.current` جواها مش مسموحة (خطأ كومبايل: @Composable
                    // invocations can only happen from the context of a @Composable
                    // function — اتقفل على acceptance 817581ba).
                    val barR = LocalShapes.current.bar
                    // **هالة التاب النشط من الثيم** — مقروءة هنا زي `barR`، لأن
                    // `drawWithContent` لامدا DrawScope مش @Composable.
                    val haloInk = LocalSkin.current.bar.halo
                    val haloAlpha = LocalSkin.current.bar.haloAlpha
                    // خط قاع الشريط من الثيم، مقروء برّه الـDrawScope.
                    val footLineColor = (LocalSkin.current.bar.footLine ?: Color(0xFF7A5C15))
                        .copy(alpha = if (dark) 0.40f else 0.32f)
                    Box(
                        Modifier.testTag("bottom-bar-indicator")
                            .graphicsLayer {
                            // translationX على طبقة الرسم: البلاطة بتتحرك من غير ما
                            // الخمس أيقونات تتعاد قياسها كل فريم
                            translationX = (if (rtl) maxWidth - x0 - indW else x0).toPx()
                        }
                            .width(indW).height(50.dp).align(Alignment.CenterStart)
                            // زجاج سائل، مش أبيض مصمت: الأبيض ٠٫٩٤ على حباية فاتحة
                            // كان بيختفي خالص — يعني التاب المفتوح مالهوش مؤشر باين،
                            // واللي الدكتور شافه وكان بيسأل عنه هو أثر اللمسة (مربع
                            // رمادي بحواف حادة) مش المؤشر. اللي بيفضل بيقرا كزجاج
                            // بعد طلب ٢٩/١٢: صبغة ذهبية **مسطّحة** (نفس لون أيقونة
                            // التاب المفتوح) + حد لامع رفيع من فوق + حافة غامقة تحت.
                            // **الظل الـ١٤dp اتشال** (طلبه ٢٩/١٢ ٢١:٠١: «أي طبقة باهتة فوق
                            // الأيقونات»). الظل ده كان بيت رسم **جوه** الحباية حوالين المؤشر
                            // (clip=false) — هالة ذهبية ١٤dp حوالين تاب بارتفاع ٥٠dp جوه
                            // حباية ٦٠dp، يعني بالظبط شريط باهت فوق الأيقونات. أي ظل على
                            // خلفية فاتحة بيقرا ضباب مش عمق.
                            .clip(RoundedCornerShape(barR))
                            // **الزجاج على حباية فاتحة بيبقى أغمق، مش أفتح.**
                            // القياس على الإطار: الحباية 238 واللون اللي كان بيترسم 246.6 —
                            // ٨ وحدات فرق. أبيض على أبيض مابيتشافش مهما زوّدت ألفا.
                            // فالبلاطة بقت صبغة دافية **أغمق** من الحباية (حوالي −11 فوق
                            // و−27 تحت) وتحتها حد فاتح من فوق وحافة غامقة من تحت.
                            // **لون واحد، مش تدرّج** (نفس الطلب). كان تدرّج من A67F26 ٠٫١٦
                            // لـ7F6119 ٠٫٢٤ — فرق ٨ وحدات ألفا بيرسم خط أفقي جوه المؤشر.
                            // بلاطة واحدة 8F6F20 بـ٠٫٢٠ نهارًا و٠٫٣٩ ليلًا = نفس متوسط
                            // السطوع اللي كان، من غير أي تدرّج.
                            // **من الثيم** (مراجعة الثيمات ١/١ ٦:٢٧ ص): كانت أرقام مكتوبة،
                            // فكل الثيمات الجديدة كانت بترث ذهبي واحد. القيمة الافتراضية في
                            // `SkinBarColors` هي نفس الرقم القديم بالحرف، فالافتراضي مابيتغيّرش.
                            .background(
                                // **تعبئة الشريط من الثيم بشفافيتها، مش ألفا ثابتة.**
                                // الألفا الثابتة (٠٫٢٠ نهارًا) كانت بتخلي تعبئة الثيم الغامقة
                                // تفضل غامقة في الوضعين — والنموذج فاتح نهارًا (ذهبي
                                // `rgba(246,241,231,.94)`، مرح ونيون `#FFFFFF`). الافتراضي
                                // (مفيش توكن) زي ما هو بالحرف: ٠٫٣٩ ليلًا و٠٫٢٠ نهارًا.
                                run {
                                    val barSkin = LocalSkin.current.bar
                                    val themed = if (dark) barSkin.pillFillDark else barSkin.pillFill
                                    themed ?: barSkin.pill.copy(alpha = if (dark) 0.39f else 0.20f)
                                }
                            )
                            // **حافة الزجاج هي اللي بتتقري، مش الشفافية.** خط فاتح من فوق
                            // وخط غامق من تحت على نفس الكبسولة: العين بتشوف الاتنين وتقول
                            // «زجاج». الأبيض ٠٫٩٤ على حباية فاتحة كان بيختفي — الشكل كان
                            // صح والمادة مش باينة، وده اللي الدكتور شافه في الإطارات.
                            .drawWithContent {
                                // **الهالة قبل الأيقونات وفوق تعبئة الكبسولة.**
                                // النموذج بيرسمها `radial-gradient(120% 100% at 50% 0%,
                                // accent 26%, transparent 75%)` جوه التاب، فبتقرا كنور
                                // حوالين الأيقونة. التطبيق كان بيرسم لون واحد مسطّح،
                                // وده الفرق اللي الدكتور شافه (٤٣→١٨ مقابل ٢٦ ثابت).
                                if (haloInk != null) {
                                    drawRect(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                haloInk.copy(alpha = haloAlpha),
                                                Color.Transparent
                                            ),
                                            center = Offset(size.width / 2f, 0f),
                                            radius = size.width * 1.2f
                                        ),
                                        size = size
                                    )
                                }
                                drawContent()
                                // نصف قطر الكبسولة نفسه (`shapes.bar`)، مش رقم ثابت:
                                // الحافة كانت بتقف مكانها لما القصّة تتغيّر مع الثيم.
                                val r = (barR / 2).toPx()
                                drawLine(
                                    color = Color.White.copy(alpha = if (dark) 0.55f else 0.98f),
                                    start = Offset(r, 1.2.dp.toPx()),
                                    end = Offset(size.width - r, 1.2.dp.toPx()),
                                    strokeWidth = 1.8.dp.toPx()
                                )
                                drawLine(
                                    // **خط قاع الشريط من الثيم** — القيمة بتتقرا **برّه**
                                    // `drawWithContent` (DrawScope مش Composable؛ نفس الغلطة
                                    // اللي في 927-931 مع `barR`).
                                    color = footLineColor,
                                    start = Offset(r, size.height - 1.6.dp.toPx()),
                                    end = Offset(size.width - r, size.height - 1.6.dp.toPx()),
                                    strokeWidth = 1.6.dp.toPx()
                                )
                            }
                            .border(
                                1.2.dp,
                                Color.White.copy(alpha = if (dark) 0.42f else 0.96f),
                                RoundedCornerShape(barR)
                            )
                    )
                }
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    items.forEachIndexed { i, item ->
                        val route = item.route
                        val label = item.label
                        val icon = item.icon
                        val active = route != null && route.id == current.id
                        Column(
                            // أثر اللمسة بيتقصّ على نفس الكبسولة: كان بيترسم مستطيل
                            // بحواف حادة حول الأيقونة، وده اللي الدكتور شافه وسأل عنه —
                            // مش المؤشر. القصّ ده بيخليه جزء من الزجاج مش صندوق وراه.
                            (if (degraded) Modifier.width(widths[i]) else Modifier.weight(1f))
                                .clip(RoundedCornerShape(LocalShapes.current.barItem))
                                // **الضغطة من الثيم** (`skinClickable`): تصغير أو نزول حسب
                                // `SkinMotion.press`. الثيم الافتراضي بيرجع لـ`clickable` العادي
                                // جوّه الدالة نفسها، فالشكل الحالي مابيتغيّرش.
                                .skinClickable {
                                    if (route == null) onMore() else state.open(route)
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // الذهبي الغامق A67F26 على الكبسولة البيضاء: 3.24:1
                            // على أسوأ قياس، والحد للرسومات 3:1. الذهبي الفاتح
                            // E8C77A على الأبيض بيسقط لـ1.9، فمينفعش هنا.
                            // **كبسولة مليانة حوالين التاب النشط** (الثيم اللي بيطلبها):
                            // الموك-أب فيها دائرة ذهبية مليانة، والمنفّذ كان بيلوّن الأيقونة بس.
                            val pillColor = if (dark) (LocalSkin.current.bar.activePillDark ?: LocalSkin.current.bar.activePill)
                            else LocalSkin.current.bar.activePill
                            val pillInk = if (dark) (LocalSkin.current.bar.activePillInkDark ?: LocalSkin.current.bar.activePillInk)
                            else LocalSkin.current.bar.activePillInk
                            val pillBorder = if (dark) (LocalSkin.current.bar.activePillBorderDark ?: LocalSkin.current.bar.activePillBorder)
                            else LocalSkin.current.bar.activePillBorder
                            val ink = if (active) (pillInk ?: (if (dark) (LocalSkin.current.bar.iconInkDark ?: p.accent) else LocalSkin.current.bar.iconInkLight))
                            else barInk.iconInk
                            // مقاس الأيقونة من الثيم (`SkinIcons.sizeDp`)، والافتراضي ١٩.
                            val iconSize = if (degraded && !active) 22
                            else LocalSkin.current.icons.sizeDp
                            if (active && pillColor != null) {
                                // الكبسولة: ٦٠×٣٦ بوحدات التصميم (الموك-أب ٦٠×٥٧ في شريط أطول
                                // من شريطنا)، نصف قطرها نص ارتفاعها، تعبئة + حد 1px.
                                val capsule = RoundedCornerShape(50)
                                Box(
                                    Modifier
                                        .width(LocalShapes.current.tabPillWidthDp.dp)
                                        .height(LocalShapes.current.tabPillHeightDp.dp)
                                        .background(pillColor, capsule)
                                        .then(
                                            if (pillBorder != null)
                                                Modifier.border(1.dp, pillBorder, capsule)
                                            else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    LineIcon(icon, iconSize, ink, label, selected = active)
                                }
                            } else {
                                LineIcon(
                                // أيقونة لوحدها من غير كلمة بتكبر شوية عشان تفضل مقاس إصبع
                                icon, iconSize,
                                // والذهبي الغامق على كبسولة الليل = 4.65:1 للأيقونة، والتسمية
                                // 2.96:1 — تحت حد القراية. ففي الليل بياخد ذهبي اللوحة.
                                ink,
                                label,
                                selected = active
                            )
                            }
                            // **التسمية بتترسم لكل التابات، على كل مقاس خط** (طلبه ٢٩/١٢:
                            // «أيقونة من غير كلمة مش عارف أنا فين»). قبل كده كان
                            // `if (!degraded || active)` — في الوضع المصغّر التسمية
                            // للتاب النشط بس، والأربعة التانية أيقونات بلا كلمة.
                            Text(
                                label,
                                // في الوضع المصغّر العمود أوسع من الكلمة بـ2×edge، والنص
                                // مسقوف على عرض كلمته فبيتوسّط والهامش بيطلع من الناحيتين
                                // (شرحه عند `edge`).
                                // **القصّ على عرض العمود نفسه، مش على عرض التاب النشط.**
                                // كان `widthIn(max = activeW)` للخمسة: التسمية الغير نشطة
                                // كانت بتتقص على عرض كلمة التاب النشط. عند 2.0 «الحجوزات»
                                // (بتاخد ٥٩dp) جنب «الرئيسية» النشطة (٥٩dp) بتطلع «الحجو...»
                                // لما العمود أضيق من كلمتها، والقياس في تشغيل 52649416937:
                                // paragraph=118x49 box=118x49 node=118x49 ellipsized=true.
                                // النشط بس هو اللي بيتقصّ على `activeW` (هامش الحرفين ليه)،
                                // والباقي على عموده `widths[i]` = restW.
                                modifier = when {
                                    !degraded -> Modifier
                                    i == activeIdx -> Modifier.widthIn(max = activeW)
                                    else -> Modifier.widthIn(max = widths[i])
                                },
                                style = TextStyle(
                                    // 11sp بدل 10.2: القراية على 3.7:1 كانت متعبة في
                                    // آخر الشيفت. (TextUnit + TextUnit مالهاش جمع،
                                    // فالقيمة مكتوبة صريحة.)
                                    fontSize = if (degraded) 9.sp else 11.sp,
                                    // التسمية النشطة ذهبي غامق على الكبسولة البيضاء:
                                    // 5.08:1 على أسوأ قياس. وغير النشطة بحبر الثيم
                                    // نفسه — الجدار اللي بيضمن إن الخلفية مهما كانت
                                    // مش بتنزل بالتسمية تحت 5.47.
                                    // وفي الليل الكبسولة غامقة (١C2126)، ونفس الذهبي الغامق
                                    // بينزل عليها لـ2.96:1: كلمة 11sp مش بتتقرا. فالليل
                                    // بياخد ذهبي اللوحة D9B25C = 8.09:1 على نفس الكبسولة.
                                    color = if (active) (if (dark) (LocalSkin.current.bar.labelInkDark ?: p.accent) else LocalSkin.current.bar.labelInkLight)
                                    else barInk.text,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                ),
                                maxLines = 1,
                                // قص الحرف في نصه أسوأ من تصغيره: عند 1.8× كان
                                // الحرف بيتقطع. النقط بتبان، والقطع لأ.
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            }
        }
    }
    }
}

/** صف في الدرج: أيقونة 23 + تسمية 16.5، والنشط خلفية primary_weak ونص غامق. */
@Composable
fun DrawerRow(
    state: AppState,
    route: Route,
    icon: Int,
    label: String,
    onPick: (Route) -> Unit,
    badge: Int = 0,
    labelsAlpha: Float = 1f
) {
    val p = LocalPalette.current
    // نصف قطر الصف من الثيم — كان ١٢ مثبّت.
    val chip = com.drbadr.myclinic.ui.skins.LocalShapes.current.chip
    val active = state.route.id == route.id
    Row(
        Modifier.fillMaxWidth()
            .padding(vertical = 4.dp)
            // الصف النشط: نفس لون التطبيق، بس شفاف بحد شعري زي الفيديو بدل تعبئة مسطحة
            .background(
                if (active) p.primaryWeak.copy(alpha = 0.85f)
                else androidx.compose.ui.graphics.Color.Transparent,
                RoundedCornerShape(chip)
            )
            .then(
                if (active) Modifier.border(
                    0.8.dp, p.primary.copy(alpha = 0.35f), RoundedCornerShape(chip)
                ) else Modifier
            )
            .clickable { onPick(route) }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LineIcon(icon, 23, if (active) p.primaryDark else p.muted)
        if (labelsAlpha > 0.02f) {
            Text(
                label,
                style = TextStyle(
                    fontSize = TS.drawerItem,
                    color = if (active) p.primaryDark else p.text,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                ),
                modifier = Modifier.alpha(labelsAlpha)
            )
        }
        // العدد اللي كان على الجرس فوق بقى هنا: نفس الرقم، نفس المصدر (AlertLog)،
        // ومش عدّاد تاني ممكن يختلف عنه.
        if (badge > 0 && labelsAlpha > 0.5f) {
            Spacer(Modifier.weight(1f))
            Badge(containerColor = p.danger, contentColor = p.onFill) {
                Text(if (badge > 99) "99+" else "$badge", fontSize = 9.sp)
            }
        }
    }
}

/** جسم الدرج: 270dp، ترتيب التطبيق القديم، وفي الآخر اسم اللي داخل وزرار خروج. */
@Composable
fun DrawerBody(state: AppState, labelsAlpha: Float = 1f, onPick: (Route) -> Unit) {
    val p = LocalPalette.current
    // الدرج لازم يتسحب: على شاشة قصيرة أو خط كبير «اقفل الآن» و«خروج» كانوا بيقعوا بره
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberKeptScroll("shell:1")).overBarInset()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 14.dp)
    ) {
        if (labelsAlpha > 0.02f) {
            Text(
                displayName(state),
                // حبر الهيدر من البالِت (`onHeader`) مش `text`: خمس ثيمات شريطها غامق
                // في النهار، وكان الاسم غامق على غامق.
                style = TextStyle(fontSize = TS.brand, fontWeight = FontWeight.Bold, color = p.onHeader),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    .alpha(labelsAlpha)
            )
        } else {
            Spacer(Modifier.height(14.dp))
        }
        // نفس ROUTE_PERM في الصفحة القديمة (app.js:1366): الصف اللي صلاحيته مش معاه
        // مابيظهرش في الدرج أصلاً. قبل كده المساعد كان بيشوف «الحسابات» و«التقارير»
        // وبيدوسها فيلاقي شاشة بتقول له مش مسموح — عنصر قايمة بيوعد بحاجة مش موجودة.
        fun allowed(perm: String?): Boolean = perm == null || state.identity.can(perm)
        // الرئيسية · الحجوزات · المرضى · التقارير اتشالوا من الدرج بأمره (27/12 23:49:
        // «شيل منها الرئيسية · الحجوزات · المرضي · التقارير» — «اللي انا قولته شيله
        // والباقي سيبه»). الأربعة دول في الشريط السفلي أصلًا، ووجودهم مرتين في نفس
        // الشاشة كان بيلخبطه. التنقّل ليهم زي ما هو من الشريط.
        // **الأربعة اللي في الشريط السفلي مش في الدرج** (قراره ٢٧/١٢ 23:49:47:
        // «شيل منها الرئيسية · الحجوزات · المرضي · التقارير»، وبعدها ٢٨/١٢ 23:19:47:
        // «كنت قايلك تشيل من هنا كذا خيار وانت مشلتهمش»). التنقّل ليهم من الشريط
        // السفلي زي ما هو — الدرج مالوش دعوة بيهم. باقي الصفوف زي ما هي بالحرف.
        if (allowed("accounts")) DrawerRow(state, Route.Accounts, R.drawable.ic_wallet, "الحسابات", onPick, labelsAlpha = labelsAlpha)
        if (allowed("accounts")) DrawerRow(state, Route.AccountsToday, R.drawable.ic_wallet, "حسابات النهاردة", onPick, labelsAlpha = labelsAlpha)
        if (allowed("accounts")) DrawerRow(state, Route.Payments, R.drawable.ic_payments, "المدفوعات", onPick, labelsAlpha = labelsAlpha)
        if (allowed("accounts")) DrawerRow(state, Route.Invoices, R.drawable.ic_payments, "الفواتير", onPick, labelsAlpha = labelsAlpha)
        if (allowed("expenses")) DrawerRow(state, Route.Expenses, R.drawable.ic_receipt, "المصروفات", onPick, labelsAlpha = labelsAlpha)
        // شارة النواقص على «مستلزمات العيادة» في يوم الطلب بس — زي `supplyNavBadgeHTML`
        // في الصفحة (app.js:4432). نفس العد اللي الشاشة بتعرضه: اللي حالته «محتاج».
        //
        // المفتاح يوم+ساعة مش `state.revision`: الشارة اللي بتفضل على حالها لما الساعة
        // تعدّي ٩ بالليل أسوأ من شارة مش موجودة — الدكتور بيثق فيها وهي بتقول مفيش
        // نواقص. يوم وساعة بيتغيّروا لوحدهم، فأول رسم بعد ٩ بيحسبها من جديد.
        val clockNow = java.time.ZonedDateTime.now()
        val suppliesDue = remember(state.revision, clockNow.dayOfWeek, clockNow.hour) {
            if (!com.drbadr.myclinic.core.Reminders.suppliesDayNow(clockNow)) 0
            else state.repo.supplies().count { it.status != "ordered" && it.status != "arrived" }
        }
        if (allowed("expenses")) DrawerRow(
            state, Route.Supplies, R.drawable.ic_box, "مستلزمات العيادة", onPick,
            badge = suppliesDue, labelsAlpha = labelsAlpha
        )
        if (allowed("prescribe")) DrawerRow(state, Route.Prescriptions, R.drawable.ic_rx, "الروشتات", onPick, labelsAlpha = labelsAlpha)
        // LocalContext.current قراية composable، مش تنفع جوه remember — فبتتقرا بره
        val ctx = LocalContext.current
        val unread = remember(state.revision, AlertSignal.version) { AlertLog.unread(ctx).size }
        DrawerRow(state, Route.Notifications, R.drawable.ic_bell, "الإشعارات", onPick, badge = unread, labelsAlpha = labelsAlpha)
        // الترتيب من SPEC 130 (الإعدادات آخر واحدة) والحجب من خريطة الصلاحيات — الاتنين
        // لازم يفضلوا: «سجل الأخطاء» قبلها، والاتنين بيتحجبوا بنفس المفتاح.
        // سجل الأخطاء لكل الحسابات (الدكتور ١/١: «يظهر عند الاتنين»).
        DrawerRow(state, Route.DiagnosticsScreen, R.drawable.ic_alert, "سجل الأخطاء", onPick, labelsAlpha = labelsAlpha)
        // **الإعدادات لكل الحسابات** (الدكتور ١/١): المساعد محتاج يغيّر كلمة السر
        // والبصمة ويشوف التزامن والإشعارات. الصفوف الإدارية جوه الشاشة هي المخفية.
        DrawerRow(state, Route.Settings, R.drawable.ic_settings, "الإعدادات", onPick, labelsAlpha = labelsAlpha)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
        Spacer(Modifier.height(8.dp))
        // الوضع الليلي: كان قمر صغير فوق في البار، وبقى صف هنا زي صف «Night mode» في
        // الفيديو — نفس التبديل، بس في مكان بيبان ومش مزحوم.
        val drawerReveal = LocalThemeReveal.current
        val drawerView = androidx.compose.ui.platform.LocalView.current
        var drawerAt by androidx.compose.runtime.remember {
            androidx.compose.runtime.mutableStateOf(Offset.Zero)
        }
        Row(
            Modifier.fillMaxWidth()
                .onGloballyPositioned { drawerAt = it.boundsInRoot().center }
                .clickable { if (!drawerReveal.flip(drawerView, state, drawerAt)) state.toggleDark() }
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                if (state.dark) "☀️" else "🌙",
                style = TextStyle(fontSize = 17.sp, color = p.text)
            )
            Text(
                if (state.dark) "الوضع النهاري" else "الوضع الليلي",
                style = TextStyle(fontSize = TS.drawerItem, color = p.text),
                modifier = Modifier.weight(1f)
            )
            // مفتاح صغير: مقبضه بيتحرك بالنعومة بدل ما يقفز
            val on by animateFloatAsState(
                if (state.dark) 1f else 0f,
                tween(220, easing = FastOutSlowInEasing),
                label = "night-switch"
            )
            Box(
                Modifier.width(40.dp).height(22.dp).clip(RoundedCornerShape(50))
                    .background(
                        if (state.dark) p.primary.copy(alpha = 0.75f)
                        else p.line.copy(alpha = 0.55f)
                    )
                    .border(0.8.dp, p.line.copy(alpha = 0.7f), RoundedCornerShape(50))
            ) {
                Box(
                    Modifier.offset(x = (2 + 18 * on).dp).align(Alignment.CenterStart)
                        .size(18.dp).clip(RoundedCornerShape(50)).background(p.surface)
                )
            }
        }
        // **«اقفل الآن» و«خروج» رجعوا** (٢٩/١٢): الدكتور طلبهم بنفس الصورة القديمة
        // بعد ما كان طلب شيلهم (٢٨/١٢ ٢٣:٢٤).
        //
        // **القفل بيرجع للشاشة اللي هو واقف عليها، مش للرئيسية.** السطر القديم كان
        // `lockNow(); onPick(Route.Home)`، و`open(Home)` والتطبيق مقفول بيحط
        // `pendingAfterUnlock = Home` فوق الشاشة اللي `lockNow` حفظها للتو — فاللي
        // بيفتح بيلاقي الرئيسية مهما كان واقف فين. اتقاس على api35-pixel7
        // (لينز ٥٣٠٢٥٧٣٧٨٩٤، C28): القفل من تاب «المرضى» وبعد الفتح الرئيسية.
        // `onPick(state.route)` بيقفل الدرج بس — نفس المسار، فالحفظ بيفضل صح.
        // «خروج» بيفضل يودّي الرئيسية: الحساب بيتغيّر، مفيش شاشة قديمة ترجع.
        Row(
            Modifier.fillMaxWidth().clickable { state.lockNow(); onPick(state.route) }.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LineIcon(R.drawable.ic_logout, 23, p.muted)
            Text("اقفل الآن", style = TextStyle(fontSize = TS.drawerItem, color = p.text))
        }
        Row(
            Modifier.fillMaxWidth().clickable { state.signOut(); onPick(Route.Home) }.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LineIcon(R.drawable.ic_logout, 23, p.danger)
            Text("خروج", style = TextStyle(fontSize = TS.drawerItem, color = p.danger))
        }
        // رمز التحميل — تحت «خروج» مباشرة (طلبه ٣٠/١٢). أيقونة بس، بنفس مقاس أيقونات
        // القايمة، في مربّع بحواف مدوّرة. محتاجة صلاحية «إظهار رمز التحميل»، فالمساعد
        // اللي المفتاح مقفول عنده مايشوفهاش خالص.
        if (allowed("qr")) {
            Row(
                Modifier.fillMaxWidth().clickable { onPick(Route.QrDownload) }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QrGlyph(23, p.text)
                Text("رمز التحميل", style = TextStyle(fontSize = TS.drawerItem, color = p.text))
            }
        }
    }
}

/**
 * أيقونة رمز التحميل في الدرج: مربّع بحواف مدوّرة جواه مربّعات QR — مرسومة، مش
 * صورة، فمفيش ملف جديد في الـres ومابتفقدش حدّتها على أي مقاس.
 */
@Composable
private fun QrGlyph(side: Int, tint: androidx.compose.ui.graphics.Color) {
    val d = side.dp
    androidx.compose.foundation.Canvas(Modifier.size(d)) {
        val s = size.minDimension
        val u = s / 9f
        drawRoundRect(
            color = tint,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(u * 2f, u * 2f),
            size = size,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = u)
        )
        // التلات مربّعات بتاعة التحديد + مربّع صغير: شكل رمز QR من بعيد.
        fun cell(r: Int, c: Int) = drawRect(
            color = tint,
            topLeft = androidx.compose.ui.geometry.Offset(u * (1.6f + c * 1.8f), u * (1.6f + r * 1.8f)),
            size = androidx.compose.ui.geometry.Size(u * 1.5f, u * 1.5f)
        )
        cell(0, 0); cell(0, 2); cell(2, 0); cell(1, 1); cell(2, 2)
    }
}

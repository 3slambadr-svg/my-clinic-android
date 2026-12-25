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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.AlertLog
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role

/**
 * الهيكل: الهيدر، الشريط السفلي، الدرج، والكارت — كلهم من التطبيق القديم بالحرف.
 * المقاسات والألوان من Skin.java وTopBar.java وactivity_main.xml.
 */

/** الكارت: نصف قطر 16، حد 1dp، حشو 16، ارتفاع 4dp. */
@Composable
fun ClinicCard(
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color? = null,
    borderColor: androidx.compose.ui.graphics.Color? = null,
    content: @Composable () -> Unit
) {
    val p = LocalPalette.current
    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp),
        shape = RoundedCornerShape(16.dp),
        // الزجاج: نفس الكارت ونفس الحشو ونفس نصف القطر — الشفافية والحد الشعري بس هما
        // اللي اتغيروا، فالخلفية الناعمة بتبان من ورا الكارت.
        color = (color ?: p.surface).copy(alpha = 0.30f),
        // المحتوى جوّه الكارت بيتلوّن من هنا. من غير السطر ده Surface بيسيب
        // LocalContentColor على الأسود الافتراضي، فأي Text مش بيحدد لونه
        // بيطلع أسود على كارت غامق — ودي أول ملاحظة في الوضع الليلي.
        contentColor = p.text,
        border = BorderStroke(0.9.dp, (borderColor ?: Color.White).copy(alpha = 0.30f)),
        shadowElevation = 4.dp
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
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
fun Modifier.screenBottomInset(): Modifier = padding(bottom = 8.dp)

/** أيقونة من طقم الخط القديم، بسمك 1.7 ولون من اللوحة. */
@Composable
fun LineIcon(id: Int, size: Int, tint: androidx.compose.ui.graphics.Color, desc: String? = null) {
    Icon(
        painter = painterResource(id = id),
        contentDescription = desc,
        tint = tint,
        modifier = Modifier.size(size.dp)
    )
}

/** اسم اللي داخل: المدير باسمه، والمساعد بإيمهيله. مفيش اسم ثابت لحساب حد تاني. */
fun displayName(state: AppState): String = when (val i = state.identity) {
    is IdentityState.Ready -> if (i.role == Role.ADMIN) "د. محمود" else i.email
    else -> ""
}

/**
 * الهيدر: 60dp، خلفية surface، خط سفلي 1dp، من اليمين: همبرجر · الاسم · بحث · أربع أيقونات.
 */
@Composable
fun ClinicHeader(state: AppState, onMenu: () -> Unit) {
    val p = LocalPalette.current
    var q by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val results = if (q.isBlank() || !state.identity.can("patients")) emptyList()
    else state.repo.patients()
        .filter { it.name.contains(q, true) || it.phone.contains(q) }
        .take(6)
    Column {
        Surface(color = p.surface.copy(alpha = 0.58f), shadowElevation = 0.dp) {
            Row(
                // أندرويد 15 (targetSdk 35) بيمدد السطح تحت شريط الحالة: من غير
                // الحجز ده زرار القائمة بيتغطى بشريط النظام والضغطة بتروحله.
                // تحت 35 الشريط محجوز من النظام، والقيمة بتبقى صفر.
                Modifier.fillMaxWidth().statusBarsPadding().height(60.dp).padding(horizontal = 6.dp),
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
                            LineIcon(R.drawable.ic_menu, 16, p.text, "القائمة")
                        }
                        Text(
                            displayName(state),
                            style = TextStyle(fontSize = TS.brand, fontWeight = FontWeight.Bold, color = p.text),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                // البحث: مقفول = أيقونة صغيرة لوحدها. تتلمس → بتتفتح وتكبر خانة،
                // تسيبها (أو تتقفل بـ ✕) → ترجع أيقونة. الحركة هي اللي بتقول إنها بتتفتح.
                val focus = remember { androidx.compose.ui.focus.FocusRequester() }
                LaunchedEffect(expanded) {
                    if (expanded) {
                        kotlinx.coroutines.delay(120)
                        focus.requestFocus()
                    }
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    if (!expanded) {
                        Box(
                            Modifier.size(42.dp).clip(RoundedCornerShape(50))
                                .background(p.surface2.copy(alpha = 0.72f))
                                .border(0.9.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
                                .clickable { expanded = true },
                            contentAlignment = Alignment.Center
                        ) {
                            LineIcon(R.drawable.ic_search, 18, p.muted, "بحث")
                        }
                    } else {
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 42.dp),
                            shape = RoundedCornerShape(12.dp),
                            tint = p.surface2,
                            topAlpha = 0.55f,
                            bottomAlpha = 0.40f
                        ) {
                            Row(
                                Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LineIcon(R.drawable.ic_search, 18, p.muted)
                                Box(Modifier.weight(1f)) {
                                    if (q.isEmpty()) {
                                        Text(
                                            "ابحث عن مريض، رقم، حجز، دين، دواء…",
                                            style = TextStyle(fontSize = 17.sp, color = p.muted),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = q,
                                        onValueChange = { q = it },
                                        singleLine = true,
                                        textStyle = TextStyle(fontSize = 17.sp, color = p.text),
                                        cursorBrush = SolidColor(p.primaryDark),
                                        modifier = Modifier.fillMaxWidth()
                                            .focusRequester(focus)
                                            .onFocusChanged {
                                                if (!it.isFocused && q.isBlank()) expanded = false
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
                        Text("✕", style = TextStyle(fontSize = 16.sp, color = p.muted))
                    }
                }
            }
        }
        // نتايج البحث تحت الهيدر، كارت عريض.
        if (results.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                shape = RoundedCornerShape(16.dp),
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
        Box(Modifier.fillMaxWidth().height(0.8.dp).background(p.line.copy(alpha = 0.45f)))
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
    data class Item(val route: Route?, val label: String, val icon: Int)
    val items = listOf(
        Item(Route.Home, "الرئيسية", R.drawable.ic_home),
        Item(Route.Bookings, "الحجوزات", R.drawable.ic_bookings),
        Item(Route.Patients, "المرضى", R.drawable.ic_patients),
        Item(Route.Reports, "التقارير", R.drawable.ic_chart),
        Item(null, "المزيد", R.drawable.ic_menu)
    )
    // الشريط الزجاجي: نفس الارتفاع ونفس الخمسة عناصر ونفس الترتيب. اللي بيتحرك هو
    // مستطيل خفيف تحت التاب النشط، بينزلق بينهم في ٢٦٠ مللي ثانية بدل ما يقفز —
    // نفس إحساس الفيديو من غير ما الشريط نفسه يتحرك من مكانه.
    val activeIdx = items.indexOfFirst { it.route != null && it.route.id == current.id }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val slide by animateFloatAsState(
        targetValue = if (activeIdx < 0) -1f else activeIdx.toFloat(),
        // نابض بكتلة: بيوصل وبيستقر، مش بيرتد ورا الهدف
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.82f,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
        ),
        label = "nav-pill"
    )
    // شريط عايم: حباية بحواف مدورة، مسافة من اليمين والشمال وتحت، والخمس أيقونات
    // قريبة من بعض جوه الحباية مش موزّعة على الشاشة. المؤشر الزجاجي بينزلق بينهم
    // زي شريط الآيفون، والتسميات تحت الأيقونات زي ما هي.
    val w = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp
    val pillW = minOf(w - 28.dp, 340.dp)
    Box(modifier.fillMaxWidth().navigationBarsPadding()) {
    // حجاب متلاشي تحت الحباية: المحتوى بيتقطع ورا شفافية مش عند حافة حادة،
    // والحباية بتقعد في مسافة فاضية — بدل ما الكارت يبان مقصوص تحت الطبة.
    Box(
        Modifier.fillMaxWidth().height(104.dp).align(Alignment.BottomCenter).background(
            Brush.verticalGradient(
                listOf(
                    p.bg.copy(alpha = 0f),
                    p.bg.copy(alpha = 0.18f),
                    p.bg.copy(alpha = 0.34f)
                )
            )
        )
    )
    Column(
        Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // الحباية: زجاج سائل — تلوين خفيف من ألوان التطبيق، حد لامع (سبيكولار) بيلمع
        // من فوق وأطرافه، وظل داخلي تحت. الأيقونات بيضاء عشان تبان على أي لون وراها.
        Box(
            modifier = Modifier.width(pillW).height(60.dp)
                .clip(RoundedCornerShape(26.dp))
                // الزجاج غامق ملوّن مش أبيض: الأيقونات البيضاء لازم تلاقي حاجة تغمق وراها،
                // وده اللي في الفيديو — الحباية بتاخد لون المحتوى اللي تحتها وبتغمقه.
                .background(
                    Brush.verticalGradient(
                        // الحباية زجاج مصنفر بلون التطبيق، بس خفيف: كانت
                        // primaryDark على 0.44 فطلعت أخضر-أبيض مصمّت. الصبغة
                        // بتفضل (هي اللي بتقول إن ده شريط التطبيق) والضباب
                        // بيقل، واللمعة في الحد الشعري مش في المساحة.
                        listOf(
                            p.primaryDark.copy(alpha = 0.20f),
                            androidx.compose.ui.graphics.Color(0xFF0B1016).copy(alpha = 0.55f)
                        )
                    )
                )
                .border(
                    1.5.dp,
                    Brush.verticalGradient(
                        listOf(
                            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.55f),
                            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.18f),
                            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.35f)
                        )
                    ),
                    RoundedCornerShape(26.dp)
                )
        ) {
            // حجاب تحت التسميات: الزجاج شفاف (وهو المطلوب)، فالكلام اللي بيعدي وراه
            // بيقعد في نفس مكان التسميات ومحدش بيقرا. الحجاب ده بيغمّق نطاق التسميات
            // بس — فوقه فاضي تماماً، فالكروت لسه بتتبان من ورا الحباية.
            // ده مش زيادة تعتيم على المادة: المادة زي ما هي، والطبقة اللي تحت الكلام
            // هي اللي اتغيرت. وعلى 29/30 هو نفسه بالظبط، عشان مايبقاش عندنا تصميمين.
            Box(
                Modifier.matchParentSize().background(
                    // الأرقام دي مقاسة على إطار حقيقي: الأيقونات والتسميات على مادة
                    // فاتحة كانت 3.7:1، والمطلوب 4.5. فالتغميض بيبدأ قبل الأيقونات
                    // مش قبل التسميات — الأيقونات كانت في النص الشفاف ومستفادتش حاجة.
                    // الشريط العلوي والحواف المدورة لسه شفافة تماماً: ده اللي بيخليه
                    // زجاج مش لوح غامق.
                    // الرامب بيخلص عند ٢٨٪: الأيقونات بتبدأ عند ١٢٪ والتسميات لحد ٥٠٪،
                    // فالرامب اللي كان بيخلص عند ٥٠٪ كان متأخر — نص التسمية كان لسه
                    // على مادة شفافة. النطاق العلوي البسيط فضل شفاف فالزجاج لسه زجاج.
                    Brush.verticalGradient(
                        0.00f to androidx.compose.ui.graphics.Color.Transparent,
                        0.10f to androidx.compose.ui.graphics.Color.Transparent,
                        0.28f to androidx.compose.ui.graphics.Color(0xFF070C11).copy(alpha = 0.68f),
                        0.86f to androidx.compose.ui.graphics.Color(0xFF070C11).copy(alpha = 0.68f),
                        1.00f to androidx.compose.ui.graphics.Color(0xFF070C11).copy(alpha = 0.76f)
                    ), RoundedCornerShape(26.dp)
                )
            )
            BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 6.dp)) {
                val cell = maxWidth / items.size
                if (activeIdx >= 0 && slide >= 0f) {
                    val indW = cell * 0.86f
                    val x0 = cell * slide + (cell - indW) / 2f
                    Box(
                        Modifier
                            .graphicsLayer {
                            // translationX على طبقة الرسم: البلاطة بتتحرك من غير ما
                            // الخمس أيقونات تتعاد قياسها كل فريم
                            translationX = (if (rtl) maxWidth - x0 - indW else x0).toPx()
                        }
                            .width(indW).height(50.dp).align(Alignment.CenterStart)
                            // المؤشر طبقة زجاج تانية أقوى درجة من الحباية نفسها
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        // المؤشر قرص غامق خفيف مش زجاج أبيض: الأبيض
                                        // كان بيرفع الخلية النشطة لـ#828F8E فيطلع
                                        // الذهبي 2.08:1 فوق المطلوب. الغامق ده
                                        // بيدي 3.79 على نفس الأيقونة ونفس الشكل.
                                        androidx.compose.ui.graphics.Color(0xFF070C11).copy(alpha = 0.14f),
                                        androidx.compose.ui.graphics.Color(0xFF070C11).copy(alpha = 0.06f)
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        // حد المؤشر بينزل مع تعتيم القرص: أبيض 0.55
                                        // على قرص غامق بيبان كخرم، والذهبي على الحد
                                        // ده 1.46:1 — أضعف من الذهبي على القرص نفسه.
                                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.30f),
                                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.10f)
                                    )
                                ),
                                RoundedCornerShape(20.dp)
                            )
                    )
                }
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    items.forEach { item ->
                        val route = item.route
                        val label = item.label
                        val icon = item.icon
                        val active = route != null && route.id == current.id
                        Column(
                            Modifier.weight(1f).clickable {
                                if (route == null) onMore() else state.open(route)
                            },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // الذهبي الرسمي C19A3E بيقيس 3.01:1 على أسوأ خلفية حقيقية
                            // (الحباية فوق بلاطة «اختصارات» بيضة) — تحت 3:1 المطلوبة
                            // للرسومات. فالأيقونة النشطة بتاخد ذهبي أفتح E8C77A:
                            // 4.86 على نفس الخلفية، من غير أي شكل جديد. الذهبي الرسمي
                            // فضل زي ما هو في كل حاجة تانية في التطبيق.
                            LineIcon(
                                icon, 19,
                                if (active) androidx.compose.ui.graphics.Color(0xFFE8C77A)
                                else androidx.compose.ui.graphics.Color.White,
                                label
                            )
                            Text(
                                label,
                                style = TextStyle(
                                    // 11sp بدل 10.2: القراية على 3.7:1 كانت متعبة في
                                    // آخر الشيفت. (TextUnit + TextUnit مالهاش جمع،
                                    // فالقيمة مكتوبة صريحة.)
                                    fontSize = 11.sp,
                                    // التسمية النشطة بيضاء: الذهبي على التركواز 1.7:1 —
                                    // أضعف تسمية في الشريط وهي اللي بتقول إنت فين
                                    // التسمية النشطة بيضاء في الوضعين: p.text في
                                    // النهاري غامق على حباية غامقة (1.9:1).
                                    color = if (active) androidx.compose.ui.graphics.Color.White
                                    else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.92f),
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
    val active = state.route.id == route.id
    Row(
        Modifier.fillMaxWidth()
            .padding(vertical = 4.dp)
            // الصف النشط: نفس لون التطبيق، بس شفاف بحد شعري زي الفيديو بدل تعبئة مسطحة
            .background(
                if (active) p.primaryWeak.copy(alpha = 0.85f)
                else androidx.compose.ui.graphics.Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .then(
                if (active) Modifier.border(
                    0.8.dp, p.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp)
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
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).screenBottomInset()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 14.dp)
    ) {
        if (labelsAlpha > 0.02f) {
            Text(
                displayName(state),
                style = TextStyle(fontSize = TS.brand, fontWeight = FontWeight.Bold, color = p.text),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    .alpha(labelsAlpha)
            )
        } else {
            Spacer(Modifier.height(14.dp))
        }
        DrawerRow(state, Route.Home, R.drawable.ic_home, "الرئيسية", onPick, labelsAlpha = labelsAlpha)
        DrawerRow(state, Route.Bookings, R.drawable.ic_bookings, "الحجوزات", onPick, labelsAlpha = labelsAlpha)
        DrawerRow(state, Route.Patients, R.drawable.ic_patients, "المرضى", onPick, labelsAlpha = labelsAlpha)
        DrawerRow(state, Route.Accounts, R.drawable.ic_wallet, "الحسابات", onPick, labelsAlpha = labelsAlpha)
        DrawerRow(state, Route.Expenses, R.drawable.ic_receipt, "المصروفات", onPick, labelsAlpha = labelsAlpha)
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
        DrawerRow(
            state, Route.Supplies, R.drawable.ic_box, "مستلزمات العيادة", onPick,
            badge = suppliesDue, labelsAlpha = labelsAlpha
        )
        DrawerRow(state, Route.Prescriptions, R.drawable.ic_rx, "الروشتات", onPick, labelsAlpha = labelsAlpha)
        DrawerRow(state, Route.Reports, R.drawable.ic_chart, "التقارير", onPick, labelsAlpha = labelsAlpha)
        // LocalContext.current قراية composable، مش تنفع جوه remember — فبتتقرا بره
        val ctx = LocalContext.current
        val unread = remember(state.revision, AlertSignal.version) { AlertLog.unread(ctx).size }
        DrawerRow(state, Route.Notifications, R.drawable.ic_bell, "الإشعارات", onPick, badge = unread, labelsAlpha = labelsAlpha)
        DrawerRow(state, Route.Settings, R.drawable.ic_settings, "الإعدادات", onPick, labelsAlpha = labelsAlpha)
        DrawerRow(state, Route.DiagnosticsScreen, R.drawable.ic_alert, "سجل الأخطاء", onPick, labelsAlpha = labelsAlpha)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
        Spacer(Modifier.height(8.dp))
        // الوضع الليلي: كان قمر صغير فوق في البار، وبقى صف هنا زي صف «Night mode» في
        // الفيديو — نفس التبديل، بس في مكان بيبان ومش مزحوم.
        Row(
            Modifier.fillMaxWidth().clickable { state.toggleDark() }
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
        Row(
            Modifier.fillMaxWidth().clickable { state.lockNow(); onPick(Route.Home) }.padding(horizontal = 14.dp, vertical = 13.dp),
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
    }
}

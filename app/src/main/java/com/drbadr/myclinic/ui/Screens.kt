package com.drbadr.myclinic.ui

import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.luminance
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.material3.Surface
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.DriveAuth
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.ui.skins.skinClickable
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.loadError
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.patientMatches
import com.drbadr.myclinic.core.PayBucket
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Refusal
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.PeriodMovements
import com.drbadr.myclinic.core.PeriodPatients
import com.drbadr.myclinic.ui.reports.CashNetCard
import com.drbadr.myclinic.ui.reports.DailyChart
import com.drbadr.myclinic.ui.reports.MonthChart
import com.drbadr.myclinic.ui.reports.MonthPickDialog
import com.drbadr.myclinic.ui.reports.MonthPicker
import com.drbadr.myclinic.ui.reports.MethodBucketsCard
import com.drbadr.myclinic.ui.reports.MonthTable
import com.drbadr.myclinic.ui.reports.MoneyInCard
import com.drbadr.myclinic.ui.reports.PatientsCounterCard
import com.drbadr.myclinic.ui.reports.PatientsTable
import com.drbadr.myclinic.ui.reports.PaymentsTable
import com.drbadr.myclinic.ui.reports.PeriodExpenseList
import com.drbadr.myclinic.ui.reports.PeriodLine
import com.drbadr.myclinic.ui.reports.PeriodPairCells
import com.drbadr.myclinic.ui.reports.ReportStat
import com.drbadr.myclinic.ui.reports.TodayPatientsCard
import com.drbadr.myclinic.ui.reports.TodayPayersCard
import com.drbadr.myclinic.ui.reports.daysWord
import com.drbadr.myclinic.ui.reports.monthLabel
import com.drbadr.myclinic.ui.reports.visitsWord
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.launch

/** الكارت بقى كارت التطبيق القديم: نصف قطر 16، حد 1dp، حشو 16، ارتفاع 4. */
/** «عليه» و«سدد» و«فاضل» بيتبنوا في سطر الميتا، والعلامة دي بتخلّي القارئ يعرفهم */
internal const val MONEY_MARK = "\u0001"

@Composable
private fun CardBox(content: @Composable () -> Unit) {
    ClinicCard { content() }
}

/**
 * زرار فعل في سطر أو في كارت: شكل زرار، وطوله 48dp على الأقل.
 *
 * «دخل/خلص» في طابور النهاردة والكلمات الأربعة في المتابعات كانوا `TextButton` بخط
 * 12sp وحشو أفقي 6dp — كلام أخضر وسط الكارت، مش زرار. الدكتور قال إنهم مش واضحين
 * ومش بيتداسوا. الشكل هنا بيقرا كزرار من غير ما يغيّر الكلمة ولا الفعل اللي وراه.
 */
@Composable
internal fun ActionChip(
    text: String,
    onClick: () -> Unit,
    ink: androidx.compose.ui.graphics.Color,
    fill: androidx.compose.ui.graphics.Color,
    line: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    /**
     * زرار مش هينفّذ حاجة دلوقتي: بيبان باقت وبلا دوسة.
     *
     * «لم يحضر» قبل يوم الميعاد كان بيبان زرار شغال وبيرمي Toast بس — الدكتور
     * مش بيشوف التوست، فبيقول «مش شغال». الزرار اللي بيرفض دوسة لازم يبان إنه
     * مش متاح، والسبب يتكتب على الكارت نفسه.
     */
    enabled: Boolean = true
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (enabled) fill else fill.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, if (enabled) line else line.copy(alpha = 0.35f)),
        modifier = modifier.heightIn(min = 48.dp).then(
            if (enabled) Modifier.clickable(onClick = onClick) else Modifier
        )
    ) {
        Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
            Text(
                text,
                style = TextStyle(
                    fontSize = TS.button,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) ink else ink.copy(alpha = 0.45f)
                )
            )
        }
    }
}

/**
 * شارة الميعاد على كارت المتابعة — أبرز حاجة على الكارت (طلبه ٢٨/١٢ 16:13).
 *
 * تلات حالات، وكل واحدة بلون ومقاس مختلفين عشان تتفرّق من غير ما تتقرا:
 * - **النهاردة**: تعبئة [Palette.primaryDark] وحبر [Palette.onFill]، 16sp ExtraBold
 *   — أكبر نص في الكارت وأقواه. التعبئة الغامقة مع `onFill` هي الزوج اللي اللوحة
 *   معرّفاه للحبر فوق تعبئة تركوازي (نفس زوج الزر الممتلئ)، فبيعدّي نهار وليل.
 * - **بكره واللي بعده**: [Palette.primaryWeak] و[Palette.primaryDark] وإطار شعري،
 *   12sp Bold — أهدى من النهاردة، ومقروءة على الكارت. «بكره 29/12/2026» كلمة
 *   اليوم وتاريخه، وأي يوم بعده اسم يومه وتاريخه.
 * - **فات**: [Palette.dangerWeak] و[Palette.danger] — نفس زوج «متأخرة» اللي
 *   سطر المديونيات بيستخدمه.
 *
 * النص أرقام على طول (`dd/MM/yyyy`)، واسم اليوم مسموح — طلبه بالحرف: «اليوم اللي
 * عليه الدور وتاريخه قصاده». مفيش `maxLines`: الشارة بتلف بدل ما تتقصّ، والقصّ
 * هو اللي بيضايق الدكتور على خط ×2.
 */
@Composable
internal fun DueBadge(due: LocalDate, today: LocalDate, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val isToday = due == today
    val late = due.isBefore(today)
    val fill = when {
        isToday -> p.primaryDark
        late -> p.dangerWeak
        else -> p.primaryWeak
    }
    val ink = when {
        isToday -> p.onFill
        late -> p.danger
        else -> p.primaryDark
    }
    val edge = when {
        isToday -> p.primaryDark
        late -> p.danger.copy(alpha = 0.45f)
        else -> p.primary.copy(alpha = 0.45f)
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = fill,
        border = BorderStroke(1.dp, edge),
        modifier = modifier
    ) {
        Text(
            // الشارة بتقول اليوم كامل: «النهاردة» / «بكره 29/12/2026» /
            // «الاثنين 04/01/2027». «النهاردة» لوحدها عن قصد: بكلمة واحدة هي أوسع
            // إشارة في الكارت، وإضافة التاريخ ليها بتخلي الحباية 303.8dp عند ×2
            // من 311dp متاحين، يعني بتلف جوّاها على شاشة 384dp. رقم اليوم مش محتاج
            // تاريخ عشان يتعرف.
            text = if (isToday) "النهاردة" else Fmt.dayAndDate(due, today),
            style = TextStyle(
                fontSize = if (isToday) TS.h2 else TS.secondary,
                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Bold,
                color = ink
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(state: AppState) {
    // نفس مصدر «النهاردة» اللي شاشة الحجوزات بتستخدمه — الحجز اللي بيتاخد بعد نص الليل
    // بيتكتب بتاريخ النهاردة الجديدة، والطابور بيقراها من نفس المصدر.
    val today = rememberToday()
    // «حجوزات النهاردة» وطابور النهاردة زي `todayBookings()` في الصفحة (`app.js:1694`):
    // حجوزات النهاردة اللي مش ملغية. الكارت والطابور كانوا بيعدّوا الملغي وبيعرضوه
    // بشارة «ملغي» في الطابور، والصفحة بتشيله من الاتنين.
    // **المرآة مش observable، والشاشة لازم تقرا `state.revision`.**
    // المستودع بيحفظ في قايمة عادية، فكل كتابة بتزوّد `revision` (AppState:520-529)
    // والشاشات اللي بتحتاج تشوف الكتابة بتقراه (BookingsScreen:167، AccountsScreen:95،
    // PatientTabs:63). الرئيسية كانت الشاشة الوحيدة اللي بتكتب ومابتقراهوش: زرار
    // الطابور وأفعال المتابعة بيكتبوا ويجوّزوا العدّاد، ومفيش حاجة في الرسم بتتغيّر —
    // فالصف بيفضل على حالته والدوسة تبان ميتة، والمستودع بيتقدّم في كل دوسة من غير
    // ما حد شايف. ده اللي الدكتور شافه: «مش شغالين».
    val rev = state.revision
    val bookings = remember(rev, today, state.repo) {
        state.repo.bookingsOn(today).filter {
            it.status != com.drbadr.myclinic.core.BookingStatus.CANCELLED
        }
    }
    val followUps = remember(rev, state.repo) {
        state.repo.followUps().filter { !it.done && !it.cancelled }
    }
    // نفس رقم «إجمالي المديونيات» في الحسابات، من نفس الدالة.
    val money = Money(state.repo)
    val debts = money.totalDebt()
    val paymentsToday = state.repo.patients()
        .flatMap { state.repo.paymentsOf(it.id) }
        .filter { Fmt.date(it.at) == Fmt.date(today) }
    // التحصيل من `Money` (قروش) مش مجموع Double في الشاشة: ١٫٠٠٥ كانت بتتعرض «١ ج.م» هنا
    // و«١٫٠١ ج.م» في شاشة المدفوعات (SPEC 5.1).
    // نفس الدالة اللي شارة المحفظة في الهيدر بتنادي عليها — رقم واحد مش رقمين.
    val income = money.collectedToday(today)
    // مديونيات المتابعات: أرصدة المرضى اللي لسه في متابعة — بتظهر هنا بس،
    // لأن المريض اللي في متابعة مش مديون لحد ما متابعته تتشال (قاعدة الصفحة).
    // مديونيات المتابعات من `Money.debtInFollowUp` — نفس الرقم اللي في شاشة الحسابات.
    // الحساب القديم كان `repo.balance` اللي بيرجّع صفر لأي مريض في متابعة، فالكارت
    // اللي الدكتور طلبه ماكانش بيظهر أبدًا.
    val followUpDebt = money.debtInFollowUp(today)
    val p = LocalPalette.current
    // فلوس الرئيسية: «محصّل النهاردة» دخل، فبيفضل على «الحسابات» بس. الأرصدة
    // والمديونيات بتتعرض للي عنده «الحسابات» أو «شوف الأسعار والأرصدة».
    // اللي معندوش ولا واحدة مابيشوفش رقم فلوس هنا خالص (SPEC 3.2).
    val canMoney = state.identity.can("accounts")
    val canSeeMoney = state.identity.canSeeMoney()
    val ctx = androidx.compose.ui.platform.LocalContext.current
    // الحجز المفتوح على نافذة المسح — null يعني مفيش نافذة
    var bookingToDelete by remember { mutableStateOf<com.drbadr.myclinic.core.Booking?>(null) }
    // «مريض جديد»: فورم تسجيل ملف بس — مش حجز. الفرق اللي الدكتور قاله بنفسه.
    var newPatientOpen by remember { mutableStateOf(false) }
    // المتابعة اللي على وشك تتلغي — الصفحة بتسأل قبل ما تلغي (`app.js:5264`).
    var cancelFollowUp by remember { mutableStateOf<com.drbadr.myclinic.core.FollowUp?>(null) }
    // «تعديل الميعاد»: نفس مودال الصفحة (`followupModal`) — تاريخ وملاحظات.
    var editFollowUp by remember { mutableStateOf<com.drbadr.myclinic.core.FollowUp?>(null) }
    // «خلص» من الطابور بيمشي على نفس مسار شاشة الحجوزات: بيفتح شاشة الحساب، مش بيحوّل
    // الحالة لـ`done` وخلاص. التحويل المباشر كان بيسيب الزيارة والفلوس مش مسجّلة —
    // نفس العيب اللي اتصلح في BookingsScreen:602.
    var checkoutFor by remember { mutableStateOf<com.drbadr.myclinic.core.Booking?>(null) }
    // حركة الحالة: الكتابة بترجع تقرير، واللي مااتحركش بيقول إنه مااتحركش. الزرار اللي
    // بيسكت على فشل أسوأ من زرار ميت، وده اللي الدكتور واقف قدامه.
    fun moveBooking(b: com.drbadr.myclinic.core.Booking, next: String) {
        // الحالة من المرآة مش من الصف المرسوم: الصف ممكن يكون قديم (اتحرك من الصفحة، أو
        // المستمع لسه ماجاش)، والخطوة بتتحسب من حالة قديمة فترجّع الحجز لورا.
        val fresh = state.repo.bookings().firstOrNull { it.id == b.id }
        if (fresh == null) {
            state.bumpRevision()
            android.widget.Toast.makeText(
                ctx, "الحجز اتشال — الصف بيتشال", android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (fresh.status != b.status) {
            state.bumpRevision()
            android.widget.Toast.makeText(
                ctx, "الحجز اتغيّر من مكان تاني — الصف اتحدّث", android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (next == com.drbadr.myclinic.core.BookingStatus.DONE) { checkoutFor = fresh; return }
        val ok = runCatching {
            state.repo.setBookingStatus(b.id, next).state != com.drbadr.myclinic.core.WriteState.FAILED
        }.getOrDefault(false)
        state.bumpRevision()
        if (!ok) android.widget.Toast.makeText(
            ctx, "الحجز ماتحركش — جرّب تاني", android.widget.Toast.LENGTH_SHORT
        ).show()
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("screens:1")).screenBottomInset()) {
        // ---- الإشعارات: لو مطفية على الجهاز، الكارت بيقولها ويفتح إعدادات التطبيق
        val notifOn = androidx.core.app.NotificationManagerCompat.from(ctx).areNotificationsEnabled()
        // الإذن نفسه كان بيتطلب من صفحة الإشعارات بس، والكارت ده بيفتح إعدادات
        // النظام على طول: على أندرويد 13 اللي لسه ماتطلبش الإذن، الإعدادات مابتوريهوش
        // إنه محتاج يسمح، فالكارت بيبقى طريق مسدود. بنطلب هنا الأول، وبنفتح
        // الإعدادات لما الطلب يترفض.
        val askNotif = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // أي طلب من أي مكان معناه «اتسأل»: القرار بعد كده بيفرّق بين «لسه ما
            // سألناش» و«ممنوع نهائيًا»، ومن غير العلامة دي كان هيفضل يفتح الإعدادات.
            com.drbadr.myclinic.core.NotifyAsk.markAsked(ctx)
            state.bumpRevision()
        }
        if (!notifOn) ClinicCard(color = p.accentWeak, borderColor = p.accentLine) {
            Text("فعّل الإشعارات على الجهاز ده", style = TextStyle(fontSize = TS.h2, fontWeight = FontWeight.Bold, color = p.text))
            Text("من غيرها مش هيوصلك تنبيه بحجز جديد ولا بمتابعة مستحقة.", style = TextStyle(fontSize = TS.secondary, color = p.muted))
            Spacer(Modifier.height(6.dp))
            Button(onClick = {
                val asked = com.drbadr.myclinic.core.NotifyAsk.askedBefore(ctx)
                val rationale = com.drbadr.myclinic.core.NotifyAsk.canShowRationale(ctx as? android.app.Activity)
                when {
                    // ممنوع نهائيًا (اترفض مرتين): النظام مش هيسأل تاني، فبيفتح الإعدادات.
                    com.drbadr.myclinic.core.NotifyAsk.openSettingsInsteadOfAsking(
                        android.os.Build.VERSION.SDK_INT, false, asked, rationale
                    ) -> com.drbadr.myclinic.core.NotifyAsk.openAppNotificationSettings(ctx)
                    android.os.Build.VERSION.SDK_INT >= 33 -> {
                        com.drbadr.myclinic.core.NotifyAsk.markAsked(ctx)
                        askNotif.launch(com.drbadr.myclinic.core.NotifyAsk.PERMISSION)
                    }
                    else -> com.drbadr.myclinic.core.NotifyAsk.openAppNotificationSettings(ctx)
                }
            }) { Text("اسمح بالإشعارات") }
        }

        // ---- الهيرو: كارت بلون البراند، تحية وتاريخ وزرار «حجز جديد»
        // الهيرو في التطبيق القديم تدرّج ثابت (0F766E → 0B6B63) في الوضعين، مش لون البراند:
        // في الليل PRIMARY بيبقى تركواز فاتح والنص الأبيض عليه مش مقروء.
        // **الهيرو بيقرا من الثيم** (`Skin.hero`): التدرّج وحبره ونصف قطره. الافتراضي هو
        // نفس الأخضر المكتوب هنا قبل كده بالحرف (0F766E → 0B6B63)، فمفيش تغيير بصري.
        //
        // **القراية قبل الـSurface**: الـSurface كان بياخد `RoundedCornerShape(20.dp)`
        // مثبّت، وSurface بيقصّ محتواه على شكله — فنصف قطر الثيم (royal ٢٢، glass ٢٤،
        // bubbly ٣٠) كان بيتقصّ على ٢٠ ومحدش شايفه. الشكل بقى من الثيم للاتنين.
        val skinNow = com.drbadr.myclinic.ui.skins.LocalSkin.current
        val darkNow = p.bg.luminance() < 0.35f
        val hero = if (darkNow) (skinNow.heroDark ?: skinNow.hero) else skinNow.hero
        val heroShape = RoundedCornerShape(hero.radiusDp.dp)
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 7.dp),
            shape = heroShape,
            color = androidx.compose.ui.graphics.Color.Transparent
        ) {
            Box(
                Modifier
                    // ظل/وهج ناعم تحت الكارت — في الليل بيبقى وهج أفتح مش ظل غامق.
                    .then(
                        // ظل الهيرو من الثيم. الافتراضي مالوش ظل — التطبيق القديم ماكانش فيه.
                        hero.shadow?.let { sh ->
                            Modifier.shadow(
                                elevation = 12.dp,
                                shape = heroShape,
                                clip = false,
                                ambientColor = if (darkNow) (hero.shadowDark ?: sh) else sh,
                                spotColor = if (darkNow) (hero.shadowDark ?: sh) else sh
                            )
                        } ?: Modifier
                    )
                    // **حد الهيرو من الثيم** (`SkinHero.border`): ذهبي أبيض ٢٨٪ ١px،
                    // جريء ٢px بلون الحبر، الباقي مفيش. الأساسي `transparent` في النموذج.
                    .then(
                        hero.border?.let { Modifier.border(hero.borderWidthDp.dp, it, heroShape) }
                            ?: Modifier
                    )
                    .clip(heroShape)
                    // **التدرّج بمحطاته وزاويته من الثيم، ومقاسه من الصندوق نفسه.**
                    // أول نسخة كانت بتحسب الاتجاه كمتجه وحدة (١ بكسل) — Compose بيقرا
                    // `start`/`end` **بالبكسل**، فالتدرّج كان بيخلص بعد بكسل والباقي
                    // Clamp = لون واحد. الاتجاه هنا مضروب في نصف القطر الفعلي.
                    .drawBehind {
                        val rad = Math.toRadians(hero.angleDeg.toDouble())
                        val dx = kotlin.math.sin(rad).toFloat()
                        val dy = -kotlin.math.cos(rad).toFloat()
                        val half = kotlin.math.hypot(size.width.toDouble(), size.height.toDouble()).toFloat() / 2f
                        val c = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                        drawRect(
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOfNotNull(hero.start, hero.mid, hero.end),
                                start = androidx.compose.ui.geometry.Offset(c.x - dx * half, c.y - dy * half),
                                end = androidx.compose.ui.geometry.Offset(c.x + dx * half, c.y + dy * half),
                                tileMode = androidx.compose.ui.graphics.TileMode.Clamp
                            ),
                            size = size
                        )
                    }
                    // شريط اللمعة فوق التدرّج وتحت النص (drawBehind بيترسم فوق الخلفية
                    // وتحت المحتوى)، مركزه ٥٢٪ من العرض زي الموك-أب.
                    .drawBehind {
                        if (hero.sheenAlpha > 0f) {
                            val bandW = hero.sheenWidthDp.dp.toPx()
                            val cx = size.width * hero.sheenCenterPct
                            drawRect(
                                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(
                                        androidx.compose.ui.graphics.Color.Transparent,
                                        hero.sheen.copy(alpha = hero.sheenAlpha),
                                        androidx.compose.ui.graphics.Color.Transparent
                                    ),
                                    start = androidx.compose.ui.geometry.Offset(cx - bandW, 0f),
                                    end = androidx.compose.ui.geometry.Offset(cx + bandW, size.height)
                                ),
                                size = size
                            )
                        }
                    }
            ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    "أهلاً " + displayName(state),
                    // أبيض في الوضعين، مش onFill: الهيرو تدرّجه ثابت غامق في النهار والليل،
                    // وonFill بيقلب غامق في الليل — فالتحية كانت 2.70 على آخر التدرّج.
                    // أبيض = 5.47 عند أول التدرّج و6.37 عند آخره.
                    style = TextStyle(fontSize = TS.hero, fontWeight = FontWeight.ExtraBold,
                        color = hero.onHero)
                )
                Text(
                    Fmt.date(today.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()),
                    style = TextStyle(fontSize = TS.heroDate, color = hero.dateInk)
                )
                Spacer(Modifier.height(10.dp))
                // **زرار الهيرو من الثيم** (`Skin.heroButton`): تعبئته وحبره وحده وظله.
                // `null` = نفس الزرار اللي الدكتور شايفه دلوقتي (`onFill` وحبر `primaryDark`).
                val hb = skinNow.heroButton
                val hbShape = RoundedCornerShape(50)
                Surface(
                    shape = hbShape,
                    color = hb?.bg ?: p.onFill,
                    border = hb?.border?.let { BorderStroke(1.dp, it) },
                    modifier = Modifier
                        .then(
                            hb?.shadow?.let {
                                Modifier.shadow(4.dp, hbShape, ambientColor = it, spotColor = it)
                            } ?: Modifier
                        )
                        .clickable { state.openNewBooking() }
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LineIcon(R.drawable.ic_bookings, 16, hb?.ink ?: p.primaryDark)
                        Text(
                            "حجز جديد",
                            style = TextStyle(fontSize = TS.button, fontWeight = FontWeight.ExtraBold, color = hb?.ink ?: p.primaryDark)
                        )
                    }
                }
            }
            }
        }

        // ---- ٢×٢: أرقام النهاردة بترتيب الصفحة (app.js:1919): حجوزات، مستنيين، محصّل، مديونيات.
        // «محصّل النهاردة» تحت «حجوزات النهاردة» زي التطبيق الأول.
        val waiting = bookings.count { com.drbadr.myclinic.core.BookingStatus.waiting(it.status) }
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
            HomeTile(
                Modifier.weight(1f), "حجوزات النهاردة", bookings.size.toString(),
                hint = if (bookings.isEmpty()) "مفيش حجز لسه" else Ar.finished(bookings.count { it.status == com.drbadr.myclinic.core.BookingStatus.DONE }),
                tint = null, stroke = p.line, onClick = { state.open(Route.Bookings) }
            )
            HomeTile(
                Modifier.weight(1f), "مستنيين الدكتور", waiting.toString(),
                hint = if (waiting == 0) "مفيش حد مستني" else "$waiting في الانتظار · ${bookings.count { it.status == com.drbadr.myclinic.core.BookingStatus.IN_CHAIR }} في الكرسي",
                tint = if (waiting > 0) p.warnWeak else null,
                stroke = if (waiting > 0) p.warn else p.line,
                onClick = { state.open(Route.Bookings) }
            )
        }
        if (canMoney || canSeeMoney) Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
            // محصّل النهاردة دايمًا OK_WEAK بإطار OK — حتى لو صفر — زي الصفحة.
            if (canMoney) HomeTile(
                Modifier.weight(1f), "محصّل النهاردة", money.text(income),
                hint = if (paymentsToday.isEmpty()) "مفيش تحصيل لسه" else Ar.payments(paymentsToday.size),
                // **أكسنت الثيم مش أخضر الحالة** (قرار الأب ١/١): الكارت ده أبرز كارت في
                // الرئيسية، ولما يفضل أخضر في كل ثيم بيخلّي الثيم يبان لون واحد. المعنى
                // لسه مقروء من النص («مفيش تحصيل لسه» / «٣ دفعات»)، و`ok` فاضل للحالة.
                tint = p.primaryWeak, stroke = p.primary, onClick = { state.open(Route.AccountsToday) }
            )
            if (canSeeMoney) HomeTile(
                Modifier.weight(1f), "إجمالي المديونيات", money.text(debts),
                hint = if (debts > 0L) Ar.debtors(money.rows(today).count { it.debt > 0L }) else null,
                tint = if (debts > 0L) p.dangerWeak else null,
                stroke = if (debts > 0L) p.danger else p.line,
                onClick = { state.open(Route.Accounts) }
            )
        }

        // ---- كارت الدهبي: مديونيات المتابعات
        if (canSeeMoney && followUpDebt > 0L) ClinicCard(color = p.accentWeak, borderColor = p.accentLine) {
            Text("إجمالي مديونيات المتابعات", style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = p.text))
            Text(money.text(followUpDebt), style = TextStyle(fontSize = TS.bigMoney, fontWeight = FontWeight.ExtraBold, color = p.text))
            // السطر اللي تحت («٢ مرضى في المتابعة · بتتحسب…») اتشال بطلب الدكتور:
            // «شيلها ملهاش لزمة». الإجمالي نفسه فضل زي ما هو.
        }

        // ---- اختصارات: حجز جديد · مريض جديد · روشتة · مصروف — والسطر اللي كان
        // تحتهم اتشال بطلبه.
        ClinicCard {
            Text("اختصارات", style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShortcutTile(Modifier.weight(1f).fillMaxHeight(), R.drawable.ic_bookings, "حجز جديد") { state.openNewBooking() }
                // «مريض جديد» جنب «حجز جديد»: بيسجّل ملف المريض وخلاص، من غير ما يدخل
                // طابور النهاردة. الصفحة عندها نفس الزرارين بنفس الفرق (`patientModal`).
                ShortcutTile(Modifier.weight(1f).fillMaxHeight(), R.drawable.ic_patients, "مريض جديد") { newPatientOpen = true }
                ShortcutTile(Modifier.weight(1f).fillMaxHeight(), R.drawable.ic_rx, "روشتة") { state.open(Route.Prescriptions) }
                ShortcutTile(Modifier.weight(1f).fillMaxHeight(), R.drawable.ic_receipt, "مصروف") { state.open(Route.Expenses) }
            }
        }

        // ---- طابور النهاردة: تحت الأرقام والاختصارات زي التطبيق الأول (app.js:1941).
        // السطر زي queueItem في الصفحة (app.js:1966-1980): الوقت، الاسم، الحالة، والزرار
        // اللي بيقدّم الحالة اللي بعدها — وصل ← دخل ← خلص. الحالة اللي خلصت بتخرج من الطابور.
        ClinicCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                val inQueue = bookings.count { it.status != com.drbadr.myclinic.core.BookingStatus.DONE }
                Text(
                    "طابور النهاردة" + if (inQueue > 0) " ($inQueue)" else "",
                    style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text)
                )
                TextButton(onClick = { state.open(Route.Bookings) }) { Text("كل الحجوزات", style = TextStyle(fontSize = TS.secondary, color = p.primaryDark)) }
            }
            if (bookings.isEmpty()) {
                Text("مفيش حجوزات النهاردة لسه.", style = TextStyle(fontSize = TS.body, color = p.muted))
                Spacer(Modifier.height(6.dp))
                Button(onClick = { state.openNewBooking() }) { Text("ضيف حجز") }
            } else {
                bookings.filter { it.status != com.drbadr.myclinic.core.BookingStatus.DONE }
                    .sortedBy { it.at }.forEach { b ->
                        val st = b.status
                        // سطر واحد زي الصفحة: الوقت، الاسم، الحالة، الزرار اللي بيقدّم الحالة،
                        // وبعده أيقونتين. عمود الاسم هو اللي بياخد الفاضي — مفيش عرض ثابت،
                        // والسطر ما بيطلعش بره الشاشة.
                        // **الاسم بياخد الشريط كله، مش عمود بين الوقت والحالة.**
                        // على خط 2.0 الوقت والقرص والزرار والأيقونتين كانوا بياكلوا العرض،
                        // وعمود الاسم يفضل أضيق من أطول كلمة — فالكلمة تتكسر حرف في سطر:
                        // «محمود» بقت م/ح/م/و/د نازلة. الإطار اللي الدكتور شافه.
                        // دلوقتي: الاسم سطر لوحده بعرض الشريط، وتحته سطر الوقت والحالة.
                        // الإعداد نفسه على 1.0 و2.0.
                        //
                        // **٤ سطور مش ٢، والرقم مقيس مش متخمّن.** اسم
                        // `Extreme.LONG_AR` (٧٠ حرف) بعرض 648px على خط 2.0 (56px em)
                        // بياخد ١٩٨٥px = **٤ سطور**، أطولهم 620px (٤٪ فراغ)؛ وعلى
                        // 1.0 بياخد سطرين بالظبط (647px من 648px). يعني ٢ كان بيقصّ
                        // على 2.0 (وده اللي القياس طلعه: overflowH=true)، و٣ كان
                        // هيفضل يقصّ — ٤ هو أول رقم بيسيب الاسم كامل على المقياسين.
                        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            Text(
                                b.patientName,
                                Modifier.fillMaxWidth(),
                                style = TextStyle(fontSize = TS.body, color = p.text),
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = buildList {
                                if (b.isFollowUp) add("متابعة")
                                if (b.note.isNotBlank()) add(b.note)
                            }.joinToString(" · ")
                            // سطر «متابعة · ملاحظة»: على 2.0 الوقت والقرص والزرار والأيقونتين
                            // بياكلوا العرض، والعمود الفاضل بيبقى أضيق من أطول كلمة — «حساسية»
                            // طلعت بنقط في عمود ٢٠dp (رن 52397345812، api34-font2:
                            // paragraph=20x492، node=20x115، ellipsized=true). اللي كان ناقص
                            // مش سقف السطور: العمود نفسه كان بيتعصر. من 1.5 وفوق السطر بياخد
                            // عرض الشريط لوحده، والوقت والحالة والأزرار بيلفّوا في FlowRow
                            // بدل ما يتزاحموا. تحت 1.5 الشكل زي ما هو بالحرف.
                            val wideFont = LocalDensity.current.fontScale >= 1.5f
                            val timeText: @Composable () -> Unit = {
                                Text(
                                    Fmt.time(b.at),
                                    style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.primaryDark)
                                )
                            }
                            val warnNow = com.drbadr.myclinic.core.BookingStatus.waiting(st)
                            val statusPill: @Composable () -> Unit = {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (warnNow) p.warnWeak else p.surface2,
                                    border = BorderStroke(1.dp, if (warnNow) p.warn else p.line)
                                ) {
                                    Text(
                                        com.drbadr.myclinic.core.BookingStatus.label(st),
                                        Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = TextStyle(fontSize = TS.pill, color = p.text)
                                    )
                                }
                            }
                            val next = when (st) {
                                com.drbadr.myclinic.core.BookingStatus.BOOKED -> "وصل" to com.drbadr.myclinic.core.BookingStatus.ARRIVED
                                com.drbadr.myclinic.core.BookingStatus.ARRIVED -> "دخل" to com.drbadr.myclinic.core.BookingStatus.IN_CHAIR
                                com.drbadr.myclinic.core.BookingStatus.IN_CHAIR -> "خلص" to com.drbadr.myclinic.core.BookingStatus.DONE
                                else -> null
                            }
                            // الحالة اللي جنبه (الشريط الدهبي) **علامة مش زرار**: مالهاش
                            // دوسة، وكانت أكتر حاجة بتشبه الزرار في السطر. اللي بيتداس هو
                            // الزرار الملوّن ده — وصل ← دخل ← خلص.
                            val advance: @Composable () -> Unit = {
                                if (next != null && state.identity.can("checkin")) ActionChip(
                                    text = next.first,
                                    ink = p.onFill,
                                    fill = p.primaryDark,
                                    line = p.primaryDark,
                                    onClick = { moveBooking(b, next.second) }
                                )
                            }
                            // واتساب على رقم المريض، برسالة الصفحة نفسها (queueItem، app.js:1978)،
                            // على واتساب بزنس زي كل رسايل المرضى.
                            val phone = state.repo.patient(b.patientId)?.phone ?: ""
                            // أيقونتين زي الصفحة (queueItem، app.js:1978-1979): واتساب ومسح.
                            // أيقونة مش كلمة، عشان عمود الاسم ياخد المساحة والاسم مايتكسرش.
                            val chatIcon: @Composable () -> Unit = {
                                if (com.drbadr.myclinic.core.Wa.number(phone).isNotEmpty()) Box(
                                    Modifier.clickable {
                                        com.drbadr.myclinic.core.Wa.intent(
                                            phone,
                                            "أهلاً " + b.patientName + "، عيادة " + (state.repo.clinicName() ?: "") + " 👋"
                                        )?.let { i ->
                                            runCatching { ctx.startActivity(i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }
                                        }
                                    }.padding(4.dp)
                                ) { LineIcon(R.drawable.ic_chat, 18, p.primaryDark, "واتساب") }
                            }
                            val trashIcon: @Composable () -> Unit = {
                                if (state.identity.can("delete")) Box(
                                    Modifier.clickable { bookingToDelete = b }.padding(4.dp)
                                ) { LineIcon(R.drawable.ic_trash, 16, p.danger, "مسح") }
                            }
                            if (wideFont) {
                                // السطر لوحده بعرض الشريط، وبلا سقف سطور: النص اللي بيتقصّ
                                // بالنقط هو نفس العيب بشكل تاني.
                                if (sub.isNotBlank()) Text(
                                    sub,
                                    Modifier.fillMaxWidth(),
                                    style = TextStyle(fontSize = TS.meta, color = p.muted),
                                    maxLines = Int.MAX_VALUE,
                                    overflow = TextOverflow.Ellipsis
                                )
                                FlowRow(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    timeText()
                                    statusPill()
                                    advance()
                                    chatIcon()
                                    trashIcon()
                                }
                            } else {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    timeText()
                                    if (sub.isNotBlank()) Text(
                                        sub, Modifier.weight(1f),
                                        style = TextStyle(fontSize = TS.meta, color = p.muted),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    ) else Spacer(Modifier.weight(1f))
                                    statusPill()
                                    advance()
                                    chatIcon()
                                    trashIcon()
                                }
                            }
                        }       // Column: الاسم فوقهم
                    }
            }
        }

        // ---- متابعات قريبة: مجمّعة بالتاريخ زي fuDayGroups في الصفحة (app.js:1862):
        // النهارده الأول، وبعده اللي فات (الأحدث الأول) وعليه «· متأخرة»، وبعده الجاي.
        ClinicCard {
            Text("متابعات قريبة (${followUps.size})", style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text))
            if (followUps.isEmpty()) {
                Text("مفيش متابعات مسجلة.", style = TextStyle(fontSize = TS.body, color = p.muted))
            } else {
                val byDate = followUps.groupBy { it.due }
                val dates = buildList {
                    if (byDate.containsKey(today)) add(today)
                    addAll(byDate.keys.filter { it.isBefore(today) }.sortedDescending())
                    addAll(byDate.keys.filter { it.isAfter(today) }.sorted())
                }
                dates.forEach { d ->
                    val items = byDate[d].orEmpty()
                    // التاريخ بقى في شارة كل كارت (٢٨/١٢)، فالهيدر بيتجمّع باليوم
                    // مش بالتاريخ: «النهاردة (2)» / «بكره (1)» / «الاثنين (1)» /
                    // «متأخرة (1)». كتابة التاريخ هنا كانت بتخليه يتكتب مرتين في نفس
                    // الكارت، و«جاي» لكل حاجة جايّة كانت بتخلي يومين ورا بعض بنفس
                    // العنوان من غير ما حد يفرق بينهم.
                    val head = when {
                        d == today -> "النهاردة"
                        d == today.plusDays(1) -> "بكره"
                        d.isBefore(today) -> "متأخرة"
                        else -> Fmt.weekday(d)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("$head (${items.size})", style = TextStyle(fontSize = TS.meta, fontWeight = FontWeight.Bold, color = p.muted))
                    items.forEachIndexed { i, f ->
                        // فاصل بين كل مريض واللي بعده: الكروت كانت ملزوقة في بعض،
                        // والدكتور مش عارف فين بيخلص الشخص وفين يبدأ التاني.
                        if (i > 0) HorizontalDivider(
                            Modifier.padding(vertical = 6.dp),
                            thickness = 0.8.dp,
                            color = p.line.copy(alpha = 0.75f)
                        )
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            // الصفحة مابتكتبش `patientName` على مستند المتابعة (`app.js:6029`)،
                            // فالمتابعة اللي جاية من الصفحة كانت بتطلع في التطبيق من غير اسم.
                            // الاسم بيتقرا من سجل المريض زي ما الصفحة بتعمله.
                            val fuName = f.patientName.ifBlank {
                                state.repo.patient(f.patientId)?.name ?: ""
                            }
                            // الميعاد بقى أبرز حاجة على الكارت (طلبه ٢٨/١٢ 16:13): شارة
                            // جانب الاسم على الخط العادي، وتحته على خط ×2 — على 2.0
                            // «الاثنين 04/01/2027» لوحدها ~٢٠٣dp (مقيسة بخط أندرويد
                            // العربي) والاسم محتاج سطره كامل. نفس فكرة StoreMoneyBlock
                            // في المستلزمات: الشكل بيتغيّر مع مقاس الخط، مش مع العرض.
                            val wideFont = LocalDensity.current.fontScale >= 1.5f
                            if (wideFont) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(fuName, style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text))
                                    DueBadge(f.due, today, Modifier.padding(top = 4.dp))
                                }
                            } else {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        fuName,
                                        // `fill = false`: الاسم القصير ياخد عرضه بس
                                        // والشارة تلزق جنبه، والطويل يلف وياخد الباقي
                                        // والشارة تفضل في الآخر.
                                        modifier = Modifier.weight(1f, fill = false),
                                        style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text)
                                    )
                                    DueBadge(f.due, today)
                                }
                            }
                            val canMiss = com.drbadr.myclinic.core.followupMissAllowed(f.due, today)
                            val bits = buildList {
                                // الميعاد نفسه مكتوب بالنص: شارة «النهاردة» مابتقولش التاريخ،
                                // واللي تحت الكارت كان «متحوّل من 18/12 · اتأجل 4 مرات» —
                                // فالدكتور مايعرفش الميعاد إمتى (طلبه 28/12 23:19).
                                add("الميعاد " + Fmt.date(f.due))
                                // التاريخ الأصلي معلومة، مش مكان: المتابعة بترجع
                                // النهاردة (قرار ٢٩/١٢) وأصلها بيفضل مكتوب جانبها.
                                f.prevDate?.takeIf { it != f.due }?.let {
                                    add("الميعاد الأصلي " + Fmt.date(it))
                                }
                                if (f.note.isNotBlank()) add(f.note)
                                // **تلات أرقام بدل رقم واحد** (طلبه ٢٩/١٢): «عليه» اللي
                                // اتطلب منه، «سدد» اللي دفع، «فاضل» اللي لسه. الرقم الواحد
                                // كان بيقول الفاضل بس، فالدكتور مايعرفش من الشاشة لو
                                // المريض دفع حاجة ولا لأ.
                                //
                                // العرض بس: نفس دوال `Money` اللي الكارت كان بيقرا منها.
                                // «عليه» = المستحق بعد الخصم (`charges − discountTotal`)
                                // عشان «عليه − سدد = فاضل» يطلع صح بالعين؛ لو حطيت
                                // `charges` قبل الخصم كان الفرق بين الرقمين هيبان خصم
                                // مش موجود.
                                if (canSeeMoney) {
                                    val m = Money(state.repo)
                                    val charged = m.charges(f.patientId) - m.discountTotal(f.patientId)
                                    val paid = m.paid(f.patientId)
                                    val left = m.balance(f.patientId)
                                    if (charged > 0L) add(MONEY_MARK + "عليه " + m.text(charged))
                                    if (paid > 0L) add(MONEY_MARK + "سدد " + m.text(paid))
                                    if (left > 0L) add(MONEY_MARK + "فاضل " + m.text(left))
                                }
                                // الميعاد مابقاش يتنقل لوحده (قراره 28/12)، فالمتابعة اللي
                                // فات يومها بتفضل في القايمة — لازم يبان فات عليها قد إيه.
                                if (f.due.isBefore(today)) add(Fmt.relativeDay(f.due, today))
                                if (f.everyDays > 0) add(Ar.every(f.everyDays))
                                if (f.missedCount > 0) add("غاب " + Ar.times(f.missedCount))
                                if (f.rollCount > 0) add(
                                    "متحوّل من " + (f.origDate?.let { Fmt.date(it) } ?: "") +
                                        (if (f.rollCount > 1) " · اتأجل " + Ar.times(f.rollCount) else "")
                                )
                            }
                            if (bits.isNotEmpty()) {
                                // **المبلغ بوزن ولون مختلفين** (طلبه ٢٩/١٢): التلات أرقام
                                // كانت بنفس ستايل «الميعاد» و«غاب ٢ مرات»، فعينه مالقيتهمش.
                                // كل بند عليه علامة داخلية `MONEY_MARK`، واللي عليه العلامة
                                // بيتطبع بولد وبلون النص الأساسي — والباقي زي ما هو.
                                val metaStyle = TextStyle(fontSize = TS.meta, color = p.muted)
                                val moneyStyle = TextStyle(
                                    fontSize = TS.meta, color = p.text, fontWeight = FontWeight.Bold
                                )
                                val styled = buildAnnotatedString {
                                    bits.forEachIndexed { i, b ->
                                        if (i > 0) append(" · ")
                                        if (b.startsWith(MONEY_MARK)) {
                                            withStyle(SpanStyle(color = moneyStyle.color, fontWeight = moneyStyle.fontWeight)) {
                                                append(b.removePrefix(MONEY_MARK))
                                            }
                                        } else append(b)
                                    }
                                }
                                Text(styled, style = metaStyle)
                            }
                            // السبب على الكارت، مش Toast تحت: «لم يحضر» قبل يوم الميعاد
                            // ممنوع (نفس قاعدة الصفحة)، والزرار بيبان مقفول فوق.
                            if (!canMiss) Text(
                                "الغياب بيتسجل يوم الميعاد · " + Fmt.date(f.due),
                                style = TextStyle(fontSize = TS.meta, color = p.muted)
                            )
                            FlowRow(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // «حضر»: المريض يدخل الطابور والمتابعة بتقفل. «لم يحضر»: غياب
                                // من غير نقل. «إلغاء المتابعة»: خلاص. (قراره 28/12: الميعاد
                                // الجاي بيتحدد بإيده كل مرة، مفيش تقديم تلقائي.)
                                ActionChip(
                                    text = "حضر",
                                    ink = p.onFill, fill = p.ok, line = p.ok,
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    onClick = {
                                    // «حضر»: المريض يدخل طابور النهاردة على طول بحجز «وصل» جاي
                                    // من المتابعة (زي `app.js:5002-5034`)، والمتابعة **بتقفل**
                                    // — مابيتقدّمش ميعادها ومابيتعملش لها واحدة جديدة، لأن الميعاد
                                    // الجاي بيحدده هو بإيده (قراره 28/12).
                                    val repo = state.repo
                                    val live = repo.bookingsOn(today).firstOrNull {
                                        it.patientId == f.patientId &&
                                            it.status != com.drbadr.myclinic.core.BookingStatus.DONE &&
                                            it.status != com.drbadr.myclinic.core.BookingStatus.CANCELLED
                                    }
                                    if (live == null) {
                                        val fuService = repo.services().firstOrNull { it.name == "متابعة" }
                                        // المساعد مابيشوفش أسعار (`serviceBrief` بترجّع صفر)،
                                        // فالحجز بيتكتب **من غير سعر معروف** بدل ما يتكتب
                                        // بصفر مخفي: جهاز الدكتور بيملّي السعر بعدين،
                                        // والتحصيل بيتوقف لحد ما يتكتب.
                                        val priceKnown = fuService != null && fuService.price > 0.0
                                        repo.addBooking(
                                            com.drbadr.myclinic.core.Booking(
                                                id = com.drbadr.myclinic.core.newId("bk"),
                                                patientId = f.patientId,
                                                patientName = fuName,
                                                date = today,
                                                at = Instant.now(),
                                                isFollowUp = true,
                                                note = f.note,
                                                serviceName = "متابعة",
                                                price = if (priceKnown) fuService!!.price else 0.0,
                                                pricePending = !priceKnown,
                                                status = com.drbadr.myclinic.core.BookingStatus.ARRIVED,
                                                // الرابط اللي بيخلّي مسح الحجز يرجّع المتابعة،
                                                // والحساب يسدّد باقيها بدل ما يحاسبها مرتين.
                                                followUpId = f.id
                                            )
                                        )
                                    } else if (live.status == com.drbadr.myclinic.core.BookingStatus.BOOKED) {
                                        repo.setBookingStatus(live.id, com.drbadr.myclinic.core.BookingStatus.ARRIVED)
                                    }
                                    // القفل بيتكتب على **نفس** مستند المتابعة (upsert
                                    // بالمعرّف)، مش مستند جديد: `done` مع `lastAction`
                                    // و`lastActionAt` زي الصفحة بالحرف (`app.js:5213`) — من
                                    // غيرهم التقرير مابيعرفش إن المريض حضر (SPEC 5.7 / M9).
                                    // الحكم نفسه في `followUpAfterAttend` عشان يتفحص.
                                    repo.addFollowUp(
                                        com.drbadr.myclinic.core.followUpAfterAttend(f, Instant.now())
                                    )
                                    state.bumpRevision()
                                    }
                                )
                                // «لم يحضر» بيكتب غياب على ميعاد — أحمر وإطاره أحمر، عشان
                                // مايتلخبطش مع «حضر» اللي جنبه وهو اللي بيدخّل المريض الطابور.
                                ActionChip(
                                    text = "لم يحضر",
                                    ink = p.danger, fill = p.dangerWeak, line = p.danger,
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    enabled = canMiss,
                                    onClick = {
                                    // «لم يحضر»: الغياب بيتسجل **والميعاد بيرجع لليوم اللي بعده**
                                    // (طلبه ٢٩/١٢ ١٣:٣٧: «زي الأول»). قبل كده كان الغياب بيتسجل
                                    // والميعاد ثابت، فالمتابعة تقعد «متأخرة» لحد ما يحدد ميعاد
                                    // بإيده. وقبل الميعاد ممنوع: الصفحة بترفض (app.js:5158)،
                                    // والحكم في `followupMissAllowed` والمقارنة على تاريخ مش نص.
                                    if (!com.drbadr.myclinic.core.followupMissAllowed(f.due, today)) {
                                        android.widget.Toast.makeText(
                                            ctx,
                                            "الميعاد لسه ${Fmt.date(f.due)} — الغياب بيتسجل يوم الميعاد",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        // النقلة نفسها في `followUpAfterMiss` (زي
                                        // `followUpAfterAttend`): `due + 1`، و`prevDate` التاريخ
                                        // القديم، و`rolledAt` في نفس الـ`copy` عشان الترحيل
                                        // التلقائي ماينقلهاش خطوة تانية نفس اليوم. الحكم في الكور
                                        // عشان يتفحص من غير أندرويد.
                                        state.repo.addFollowUp(
                                            com.drbadr.myclinic.core.followUpAfterMiss(f, today, Instant.now())
                                        )
                                        state.bumpRevision()
                                    }
                                    }
                                )
                                // الإلغاء بيسأل الأول زي الصفحة: دوسة غلط على كلمة جنب
                                // «حضر» كانت بتشيل متابعة المريض من غير رجعة.
                                // «رجّعه النهاردة»: نفس شرط الصفحة (`fuUndoable`) — غياب
                                // اتسجل النهاردة والميعاد اتنقل لبكره. بترجّع التاريخ
                                // للنهاردة وتنقّص عدّاد الغياب.
                                val undoable = !f.done && !f.cancelled &&
                                    f.lastAction == com.drbadr.myclinic.core.FollowUp.MISSED &&
                                    f.missedOn == today && f.due.isAfter(today)
                                if (undoable) ActionChip(
                                    text = "رجّعه النهاردة",
                                    ink = p.primaryDark, fill = p.primaryWeak, line = p.line,
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    onClick = {
                                        state.repo.addFollowUp(
                                            f.copy(
                                                due = today,
                                                missedCount = maxOf(0, f.missedCount - 1),
                                                lastAction = com.drbadr.myclinic.core.FollowUp.RESTORED,
                                                lastActionAt = Instant.now(),
                                                missedOn = null,
                                                prevDate = null,
                                                // **العلامة بتتشال مع الرجوع**: `rolledAt` بتاعة
                                                // «لم يحضر» كانت هتخلّي الترحيل التلقائي يتخطى
                                                // المتابعة النهاردة وهي راجعة على النهاردة —
                                                // يعني «رجّعه» تبقى نص رجوع.
                                                rolledAt = null
                                            )
                                        )
                                        state.bumpRevision()
                                    }
                                )
                                ActionChip(
                                    text = "إلغاء المتابعة",
                                    ink = p.text, fill = p.surface2, line = p.line,
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    onClick = { cancelFollowUp = f }
                                )
                                ActionChip(
                                    text = "فتح",
                                    ink = p.primaryDark, fill = p.primaryWeak, line = p.line,
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    onClick = { state.open(Route.PatientFile(f.patientId)) }
                                )
                                // «تعديل الميعاد»: الزرار اللي الصفحة بتديه للغياب اللي لسه
                                // جاي — من غيره الميعاد مابيتغيّرش غير من الصفحة.
                                ActionChip(
                                    text = "تعديل الميعاد",
                                    ink = p.text, fill = p.surface2, line = p.line,
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    onClick = { editFollowUp = f }
                                )
                            }
                        }
                    }
                }
            }
        }

        // ---- مديونيات متأخرة
        // الصفحة القديمة بتسمّي الكارت «متأخرين» وتحط فيه اللي عدّى عليهم overdueDays
        // من غير سداد بس، ومعه عدد الأيام والكام واحد وزرارين: «سداد» وواتساب
        // (app.js:1770-1790). الكارت هنا كان بيحط كل اللي عليهم فلوس تحت عنوان
        // «متأخرة» — اللي عليه 100 من امبارح مش متأخر، والرقم اللي فوق العنوان
        // كان بيقول حاجة غير اللي تحته.
        val overdueLimit = money.overdueThreshold()
        val overdueRows = if (canSeeMoney) {
            money.rows().filter { it.debt > 0L && it.overdueDays >= overdueLimit }
                .sortedByDescending { it.debt }
        } else emptyList()
        if (canSeeMoney && overdueRows.isNotEmpty()) ClinicCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مديونيات متأخرة", style = TextStyle(fontSize = TS.cardHeading, fontWeight = FontWeight.Bold, color = p.text))
                TextButton(onClick = { state.open(Route.Accounts) }) { Text("عرض الكل", style = TextStyle(fontSize = TS.secondary, color = p.primaryDark)) }
            }
            Text(
                "دي مديونيات عدّى عليها ${Ar.days(overdueLimit.toInt())} من غير سداد — ${overdueRows.size} مستنيين.",
                style = TextStyle(fontSize = TS.meta, color = p.muted)
            )
            overdueRows.take(4).forEach { row ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Avatar(row.patient.name)
                    Column(Modifier.weight(1f)) {
                        Text(row.patient.name, style = TextStyle(fontSize = TS.body, color = p.text))
                        Text(
                            "عليه ${money.text(row.balance)} · ${Ar.overdueByDays(row.overdueDays.toInt())}",
                            style = TextStyle(fontSize = TS.meta, color = p.danger)
                        )
                    }
                    // «سداد» في الصفحة بيفتح حوار الدفعة على المريض ده. الرئيسية هنا
                    // مالهاش حوار دفعة، فبيفتح «الحسابات» اللي فيها نفس الصف بنفس
                    // الزرار — لحد ما يتحوّل لمسار «حسابات + المريض ده» (شوف README).
                    TextButton(onClick = { state.open(Route.Accounts) }) {
                        Text("سداد", style = TextStyle(fontSize = TS.pill, color = p.primaryDark))
                    }
                    WhatsAppButton(onClick = {
                        openClinicWhatsApp(
                            ctx, row.patient.phone,
                            reminderText(row.patient.name, money.text(row.balance))
                        )
                    })
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }

    // ---- تأكيد إلغاء المتابعة: نفس سؤال الصفحة بالحرف (`app.js:5264`).
    val doomedFollowUp = cancelFollowUp
    if (doomedFollowUp != null) {
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { cancelFollowUp = null },
            title = { Text("إلغاء المتابعة") },
            text = {
                Text(
                    "تلغي المتابعة دي؟ مش هتظهر تاني في متابعات قريبة.",
                    style = TextStyle(fontSize = TS.body, color = p.text)
                )
            },
            confirmButton = {
                Button(onClick = {
                    state.repo.addFollowUp(doomedFollowUp.copy(cancelled = true))
                    cancelFollowUp = null
                    state.bumpRevision()
                },
                    shape = dialogButtonShape()) { Text("الغي المتابعة") }
            },
            dismissButton = {
                TextButton(onClick = { cancelFollowUp = null }) { Text("رجوع") }
            }
        )
    }

    // ---- «تعديل الميعاد»: نفس مودال الصفحة (`followupModal`): تاريخ بإيده + ملاحظات.
    // ده الزرار اللي بيحل حالة «ميعاد لسه جاي» من غير ما نلمس قاعدة الغياب.
    val editingFu = editFollowUp
    if (editingFu != null) {
        var fuDate by remember(editingFu.id) { mutableStateOf(Fmt.date(editingFu.due)) }
        var fuNote by remember(editingFu.id) { mutableStateOf(editingFu.note) }
        var fuError by remember(editingFu.id) { mutableStateOf<String?>(null) }
        GlassAlertDialog(
            onDismissRequest = { editFollowUp = null },
            title = { Text("تعديل الميعاد — " + editingFu.patientName) },
            text = {
                Column {
                    OutlinedTextField(
                        value = fuDate,
                        onValueChange = { fuDate = it; fuError = null },
                        singleLine = true,
                        label = { Text("الميعاد الجاي (بتحدده بإيدك)") },
                        placeholder = { Text("يوم/شهر/سنة مثال 16/12/2026", style = TextStyle(fontSize = TS.secondary)) },
                        modifier = Modifier.fillMaxWidth().testTag("fu_date"),
                        shape = dialogFieldShape()
                    )
                    OutlinedTextField(
                        value = fuNote,
                        onValueChange = { fuNote = it },
                        singleLine = true,
                        label = { Text("ملاحظات") },
                        modifier = Modifier.fillMaxWidth().testTag("fu_note"),
                        shape = dialogFieldShape()
                    )
                    Text(
                        "الميعاد ده هو الميعاد الجاي بس — مفيش تكرار تلقائي.",
                        style = TextStyle(fontSize = TS.meta, color = p.muted)
                    )
                    fuError?.let { Text(it, style = TextStyle(fontSize = TS.meta, color = p.danger)) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val d = Fmt.day(fuDate)
                    if (d == null) {
                        fuError = "التاريخ بالشكل ده: يوم/شهر/سنة مثال 16/12/2026"
                    } else {
                        state.repo.addFollowUp(editingFu.copy(due = d, note = fuNote.trim()))
                        editFollowUp = null
                        state.bumpRevision()
                    }
                },
                    shape = dialogButtonShape()) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { editFollowUp = null }) { Text("إلغاء") }
            }
        )
    }

    // ---- «مريض جديد»: ملف مريض بس، وبيفتح على ملفه زي الصفحة بعد الحفظ.
    if (newPatientOpen) com.drbadr.myclinic.ui.patients.NewPatientDialog(
        state = state,
        onClose = { newPatientOpen = false },
        onSaved = { pt ->
            newPatientOpen = false
            state.bumpRevision()
            state.open(Route.PatientFile(pt.id))
        }
    )

    // ---- «خلص» من الطابور: نفس شاشة الحساب اللي شاشة الحجوزات بتفتحها، عشان الزيارة
    // والفلوس يتسجلوا. التحويل المباشر لـ`done` كان بيخرج الحجز من الطابور من غير حساب.
    checkoutFor?.let { b ->
        com.drbadr.myclinic.ui.bookings.CheckoutDialog(
            state = state,
            booking = b,
            onClose = { checkoutFor = null },
            onDone = { text ->
                checkoutFor = null
                state.bumpRevision()
                android.widget.Toast.makeText(ctx, text, android.widget.Toast.LENGTH_SHORT).show()
            }
        )
    }

    // ---- مسح حجز: الكلام اللي في الصفحة قبل المسح بالحرف (deleteBookingModal، app.js:3692-3707).
    // المسح مابيتمش غير بعد ما يقول إيه اللي هيمشي وإيه اللي هيفضل — زيارة اتسجلت من الحجز
    // بتفضل لأنها حساب، ودفعاتها مابتتلمسش.
    val doomed = bookingToDelete
    if (doomed != null) {
        // **بندوّر بالطريقة اللي «حضر» بيكتب بيها فعلًا.** «حضر» بيحط معرّف المتابعة
        // على **الحجز** (`followUpId`)، ومابيكتبش `bookingId` على المتابعة — فالبحث
        // القديم (`followUps.filter { it.bookingId == doomed.id }`) كان بيرجع فاضي
        // دايمًا، والحوار يقول «حجز عادي» ويخبّي الوعد اللي المسح بيعمله فعلًا.
        val fromFollowUp = state.repo.followUps().firstOrNull { it.id == doomed.followUpId }
            ?: state.repo.followUps().firstOrNull { it.bookingId == doomed.id }
        val visitsFromIt = state.repo.visitsOf(doomed.patientId).filter { it.bookingId == doomed.id }
        val paysOnThem = state.repo.paymentsOf(doomed.patientId).count { pay -> visitsFromIt.any { it.id == pay.visitId } }
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { bookingToDelete = null },
            title = { Text("حذف الحجز") },
            text = {
                Column {
                    Text(
                        doomed.patientName + " — " + Fmt.date(doomed.date) + " · " + Fmt.time(doomed.at),
                        style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text)
                    )
                    Spacer(Modifier.height(8.dp))
                    if (fromFollowUp != null) {
                        Text(
                            "الصف ده جاي من متابعة" +
                                (if (fromFollowUp.note.isNotBlank()) " (" + fromFollowUp.note + ")" else "") +
                                // **القاعدة اتغيّرت ٢٩/١٢ 17:15**: بترجع بتاريخ النهاردة
                                // والأصل جنبه — الجملة القديمة («مستحقة زي ما كانت») بقت
                                // تقول حاجة والتطبيق بيعمل حاجة تانية.
                                " — لو مسحته: الحجز يتمسح من الطابور والعدّادات، والمتابعة ترجع لقايمة المتابعات بتاريخ النهاردة، وميعادها الأصلي يفضل مكتوب عليها.",
                            style = TextStyle(fontSize = TS.meta, color = p.muted)
                        )
                    } else {
                        Text(
                            "هيتمسح خالص: هيخرج من طابور النهاردة، ومن العدّادات، ومن التقارير.",
                            style = TextStyle(fontSize = TS.meta, color = p.muted)
                        )
                    }
                    if (visitsFromIt.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "الزيارة اللي اتسجلت منه بتفضل في سجل المريض — هي حساب، مش ميعاد." +
                                (if (paysOnThem > 0) " وفيه " + Ar.count(paysOnThem, "مفيش دفعات", "دفعة واحدة متسجلة", "دفعتين متسجلتين", "دفعات متسجلة", "دفعة متسجلة") + " عليها، مش هتتمسح." else ""),
                            style = TextStyle(fontSize = TS.meta, color = p.muted)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("المريض ودفعاته ما بيتلمسوش.", style = TextStyle(fontSize = TS.meta, color = p.muted))
                }
            },
            confirmButton = {
                Button(onClick = {
                    state.repo.deleteBooking(doomed.id)
                    bookingToDelete = null
                    state.bumpRevision()
                },
                    shape = dialogButtonShape()) { Text("امسح الحجز") }
            },
            dismissButton = {
                TextButton(onClick = { bookingToDelete = null }) { Text("رجوع") }
            }
        )
    }
}

/** مربع رقم في الصفحة الرئيسية: عنوان صغير، رقم كبير، وشرح اختياري. */
@Composable
internal fun HomeTile(
    modifier: Modifier, label: String, value: String,
    hint: String?, tint: androidx.compose.ui.graphics.Color?,
    stroke: androidx.compose.ui.graphics.Color, onClick: () -> Unit
) {
    val p = LocalPalette.current
    Surface(
        modifier = modifier.padding(4.dp).clickable { onClick() },
        // نصف القطر من الثيم (`SkinShapes.card`) — كان ١٦ مثبّت.
        shape = RoundedCornerShape(com.drbadr.myclinic.ui.skins.LocalShapes.current.card),
        color = tint ?: p.surface,
        border = BorderStroke(1.dp, stroke)
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = TextStyle(fontSize = TS.statLabel, color = p.muted))
            Text(value, style = TextStyle(fontSize = TS.statValue, fontWeight = FontWeight.ExtraBold, color = p.text))
            if (hint != null) Text(hint, style = TextStyle(fontSize = TS.statLabel, color = p.muted))
        }
    }
}

/** مربع اختصار: أيقونة فوق واسم تحتها. */
@Composable
internal fun ShortcutTile(modifier: Modifier, icon: Int, label: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    Surface(
        // الضغطة بإحساس الثيم (تصغير أو إزاحة). نفس `clickable` بالظبط + transform.
        modifier = modifier.skinClickable { onClick() },
        // نصف القطر من الثيم (`SkinShapes.button`) — كان ١٤ مثبّت.
        shape = RoundedCornerShape(com.drbadr.myclinic.ui.skins.LocalShapes.current.button),
        color = p.surface,
        border = BorderStroke(1.dp, p.line)
    ) {
        Column(
            Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LineIcon(icon, 20, p.primaryDark)
            Text(label, style = TextStyle(fontSize = TS.secondary, color = p.text))
        }
    }
}

@Composable
fun BookingsScreen(state: AppState) {
    // الشاشة نفسها في ui/bookings/BookingsScreen.kt — السطر ده بس عشان المسار في App.kt
    // يفضل شغال زي ما هو، وApp.kt مش من حقنا نلمسه.
    com.drbadr.myclinic.ui.bookings.BookingsPage(state)
}

@Composable
fun PatientsScreen(state: AppState) {
    // «عرض المرضى وملفاتهم»: المفتاح بقى بيمنع الليستة نفسها. الشاشة بتفضل مفتوحة
    // وبتقول السبب (SPEC 3.2) — مش ليستة فاضية بتدّي انطباع إن العيادة مافيهاش مرضى.
    if (!state.identity.can("patients")) {
        val refusal = remember {
            refuse(
                Guards.PERMISSION,
                "الحساب ده مش مسموح له بشاشة المرضى. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                "روح للرئيسية",
                state.diag
            )
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("screens:2")).padding(16.dp)) {
            CardBox {
                Text("مش مسموح", style = MaterialTheme.typography.titleMedium)
                Text(refusal.cause, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyLarge)
                Button(
                    onClick = { state.open(Route.Home) },
                    modifier = Modifier.padding(top = 12.dp)
                ) { Text(refusal.fixLabel) }
            }
        }
        return
    }
    var query by remember { mutableStateOf("") }
    var newPatientOpen by remember { mutableStateOf(false) }
    val pal = LocalPalette.current
    // المرآة مش observable: مريض اتسجل من هنا لازم يظهر في الليستة على طول، فالشاشة
    // بتقرا العدّاد زي باقي الشاشات اللي بتكتب.
    val rev = state.revision
    // الصفحة القديمة بتدور بالاسم أو بالرقم (app.js:2113): الدكتور على المكتب
    // بيلاقي المريض برقم الموبايل اللي في الواتساب، مش بالاسم بالظبط.
    val patients = remember(rev, query) {
        // نفس مطابقة الهيدر بالحرف (`patientMatches`): الهمزة والتاء المربوطة و«ال»
        // التعريف والأرقام العربية. كان هنا `contains` بالحرف، فخانة البحث في شاشة
        // المرضى كانت بتقول «مفيش حد» على مريض موجود — نفس العطل اللي اتصلح في
        // التوب بار، وفضل هنا.
        state.repo.patients().filter { query.isBlank() || patientMatches(query, it.name, it.phone) }
    }

    Column(Modifier.fillMaxSize()) {
        // العنوان وزرار «+ مريض جديد» زي الصفحة (`app.js:2140`): العنوان يمين والزرار
        // شماله، ممتلئ. الزرار بيفتح **نفس** فورم «مريض جديد» اللي في الرئيسية —
        // تسجيل ملف بس، من غير حجز ومن غير طابور. مدخلين لفورم واحد.
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("المرضى", style = TextStyle(fontSize = TS.pageTitle, fontWeight = FontWeight.Bold, color = pal.text))
            Surface(
                shape = RoundedCornerShape(50),
                color = pal.primaryDark,
                modifier = Modifier.heightIn(min = 48.dp).clickable { newPatientOpen = true }
            ) {
                Box(Modifier.padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "+ مريض جديد",
                        style = TextStyle(fontSize = TS.button, fontWeight = FontWeight.Bold, color = pal.onFill)
                    )
                }
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("ابحث عن مريض بالاسم أو الرقم") },
            // علامة ثابتة للفحوص: الـdump بتاع البوابة مابيحملش resource-id ولا tag،
            // فالمقبض الوحيد على الخانة دي كان نص الليبل — ونص الليبل بيتغيّر
            // («ابحث عن مريض بالاسم» بقى «…أو الرقم») والفحص بيسقط معاه.
            modifier = Modifier.fillMaxWidth().padding(12.dp).testTag("patients_search")
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            // آخر مريض في الليستة لازم يعرف يطلع فوق الشريط العايم
            // الصندوق اللي حوالينا (App.kt) حاجز BarHeight أصلاً — كان
            // بيتحسب مرتين فآخر الليستة بتخلص في 208dp فراغ.
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 0.dp)
        ) {
            items(patients) { p ->
                CardBox {
                    // الصف بيقسم المساحة بدل ما يتخانق عليها: الرصيد بيتقاس الأول
                    // بعرضه هو، والاسم والتليفون بياخدوا اللي فاضل. من غير weight كان
                    // الاسم الطويل بياخد الصف كله والرصيد بيتزنق، أو العكس — وعلى
                    // خط 2.0 كان الاسم بيطلع 101dp بس والرقم بيتقص. maxLines و
                    // ellipsis بيمنعوا الصف إنه يطول لثلاث سطور ويوطّي اللي بعده،
                    // و softWrap = false بيمنع رقم من 15 خانة إنه يتكسر في نصه.
                    Row(
                        Modifier.fillMaxWidth().clickable { state.open(Route.PatientFile(p.id)) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            // **الاسم على 2.0 بيلف على قد ما يحتاج.** الصف بيدي الاسم
                            // 437px على 1.0 (BOUNDS، رن 52043504865)، والاسم الطويل
                            // (70 حرف) على 2.0 محتاج 4 سطور في 648px — يعني في 437px
                            // أكتر من السقف 2 اللي كان بيقصّه بالنقط. السقف بيفضل 2
                            // تحت 1.5 عشان الصف مايطولش ويوطّي اللي بعده، وده اللي
                            // مكتوب فوق.
                            val nameWrapAll = androidx.compose.ui.platform.LocalDensity.current.fontScale >= 1.5f
                            Text(
                                p.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = if (nameWrapAll) Int.MAX_VALUE else 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                p.phone,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        // نفس الحساب اللي شاشة الحسابات بتعرضه: Money.balance، ومريض
                        // مسدد بيقرا «مسدد» مش «٠ ج.م».
                        // فلوس: الرصيد بيظهر للي عنده «الحسابات» أو «شوف الأسعار والأرصدة» بس.
                        // الفاصل جوه الشرط: من غير فلوس مفيش فراغ 8dp معلّق على الشمال.
                        if (state.identity.canSeeMoney()) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                remember(state.revision) { val m = Money(state.repo); m.owed(m.balance(p.id)) },
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }

    // نفس الفورم اللي في الرئيسية — مش نسخة تانية.
    if (newPatientOpen) com.drbadr.myclinic.ui.patients.NewPatientDialog(
        state = state,
        onClose = { newPatientOpen = false },
        onSaved = { pt ->
            newPatientOpen = false
            state.bumpRevision()
            state.open(Route.PatientFile(pt.id))
        }
    )
}

@Composable
fun PatientScreen(state: AppState, patientId: String) {
    // الشاشة نفسها في ui/patients/PatientScreen.kt — السطر ده بس عشان المسار القديم يفضل شغال.
    com.drbadr.myclinic.ui.patients.PatientFileScreen(state, patientId)
}





/**
 * تسجيل مصروف: التصنيف والمبلغ والملاحظة. التاريخ هو النهاردة، زي زرار «+ مصروف»
 * في الصفحة — والحفظ بيرجع إيصال، فالشاشة بتقول «اتسجل» لما يتكتب فعلاً بس.
 */
@Composable
fun AddExpenseDialog(state: AppState, onClose: () -> Unit) {
    var category by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var line by remember { mutableStateOf<String?>(null) }
    // معرّف المصروف + حارس: نفس قاعدة حوار المصروف في شاشة المصروفات.
    val attempt = rememberWriteAttempt("ex")
    var saving by remember { mutableStateOf(false) }
    val guard = rememberDirtyGuard(
        "" to category,
        "" to amount,
        "" to note,
    )
    GlassAlertDialog(
        onDismissRequest = { guard.close(onClose) },
        title = { Text("مصروف جديد") },
        text = {
            Column {
                OutlinedTextField(value = category, onValueChange = { category = it },
                    label = { Text("التصنيف (كهربا، إيجار، مستلزمات…)") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = dialogFieldShape())
                OutlinedTextField(value = amount, onValueChange = { amount = it },
                    label = { Text("المبلغ") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = dialogFieldShape())
                OutlinedTextField(value = note, onValueChange = { note = it },
                    label = { Text("ملاحظة") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = dialogFieldShape())
                line?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // نفس القاعدة: معرّف واحد للمحاولة، ودوسة مزدوجة مش مصروفين.
                if (!attempt.begin()) return@TextButton
                saving = true
                val v = Fmt.amount(amount)
                when {
                    category.isBlank() -> { attempt.end(); saving = false; line = "اكتب التصنيف — المصروف من غير تصنيف مابينفعش" }
                    v == null || v <= 0.0 -> { attempt.end(); saving = false; line = "المبلغ لازم يبقى رقم أكبر من صفر" }
                    else -> {
                        val now = java.time.Instant.now()
                        val r = state.repo.addExpense(
                            com.drbadr.myclinic.core.Expense(
                                attempt.id, category.trim(), v, now, note.trim()
                            )
                        )
                        line = if (r.state == com.drbadr.myclinic.core.WriteState.FAILED)
                            "المصروف ماتسجلش — الحفظ مرفوض في النسخة دي"
                        else "المصروف اتسجل"
                        if (r.state != com.drbadr.myclinic.core.WriteState.FAILED) {
                            state.bumpRevision(); onClose()
                        }
                    }
                }
            }, enabled = !saving) { Text("احفظ") }
        },
        dismissButton = { TextButton(onClick = { guard.close(onClose) }) { Text("إلغاء") } }
    )
    UnsavedChangesDialog(guard) { onClose() }
}

@Composable
fun PrescriptionsScreen(state: AppState) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("screens:3")).screenBottomInset()) {
        state.repo.prescriptions().forEach { rx ->
            CardBox {
                Text(rx.patientName, style = MaterialTheme.typography.titleMedium)
                Text(Fmt.date(rx.at), style = MaterialTheme.typography.bodyMedium)
                rx.lines.forEach { line ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(line.drugEn, style = MaterialTheme.typography.bodyLarge)
                        Text(line.doseAr, style = MaterialTheme.typography.bodyMedium)
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

/** تاريخ مكتوب «يوم/شهر/سنة» — نفس اللي الدكتور بيكتبه، مش ISO. */
internal fun parseDay(text: String): java.time.LocalDate? {
    // الأرقام العربيـة بتتحوّل قبل الـ regex: `\d` في Java مابيطابقش ٠-٩،
    // فتاريخ مكتوب من لوحة مفاتيح عربية كان بيترفض على إنه «مش مفهوم».
    val m = Regex("^\\s*(\\d{1,2})/(\\d{1,2})/(\\d{4})\\s*$").find(Fmt.latinDigits(text)) ?: return null
    return runCatching {
        java.time.LocalDate.of(m.groupValues[3].toInt(), m.groupValues[2].toInt(), m.groupValues[1].toInt())
    }.getOrNull()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsScreen(state: AppState) {
    // التقارير: «reports» بتفتح الشاشة، و«الحسابات» بتفتح أرقامها (SPEC 3.2 و5.8).
    // من غير «reports» الشاشة بتقول السبب ومابتتقفلش، ومن غير «الحسابات» بتفتح
    // بسطر واحد — مش أرقام مخفية ورا صفر.
    if (!state.identity.can("reports")) {
        MoneyRefusal(state, "التقارير")
        return
    }
    if (!state.identity.can("accounts")) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("screens:4")).padding(16.dp)) {
            CardBox {
                Text("أرقام التقارير محتاجة صلاحية الحسابات", style = MaterialTheme.typography.titleMedium)
                Text(
                    "الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        return
    }
    var period by remember { mutableStateOf("النهاردة") }
    var fromText by remember { mutableStateOf("") }
    var toText by remember { mutableStateOf("") }
    val periods = listOf("النهاردة", "أسبوع", "شهر", "فترة مخصصة")
    val today = rememberToday()
    // «فترة مخصصة»: التاريخين مطلوبين، والمعكوسين ليهم رسالتهم. قبل كده `من` بعد
    // `إلى` كان بيخلي الفترة `null` — كل الأرقام أصفار — والسطر بيطلب منه يكتب
    // تاريخين هو كاتبهم بالفعل، فمفيش حاجة تقول له إنه عكسهم.
    val customFrom = parseDay(fromText)
    val customTo = parseDay(toText)
    val customProblem: String? = when {
        customFrom != null && customTo != null && customTo.isBefore(customFrom) ->
            "تاريخ «إلى» قبل تاريخ «من» — اعكس التاريخين عشان الفترة تتحسب."
        customFrom == null || customTo == null ->
            "اكتب التاريخين بصيغة يوم/شهر/سنة — لحد ما تكتبهم الأرقام تحت مش محسوبة على فترة."
        else -> null
    }
    // نفس حقول التاريخ اللي الصفحة بتفلتر عليها: `date` في المدفوعات والمصروفات
    // والخصومات. قبل كده الأزرار مكنتش بتعمل حاجة والأرقام كانت من أول يوم في العيادة.
    // **الشهر اللي الدكتور بيختاره** (طلبه ١/١ ١٢:٠٧ ص): كان «شهر» معناه الشهر الحالي
    // وبس، ومكانش فيه طريق يغيّر السنة من الفلاتر. الاختيار ده بيمشي على `range`
    // (فكل الكروت) وعلى الرسمة والجدول. الافتراضي الشهر الحالي من ساعة الجهاز.
    var monthEnd by remember { mutableStateOf(YearMonth.now()) }
    var monthPick by remember { mutableStateOf(false) }
    val range: Pair<java.time.LocalDate, java.time.LocalDate>? = when (period) {
        "النهاردة" -> today to today
        "أسبوع" -> today.minusDays(6) to today
        // «شهر» = الشهر الميلادي كامل، من أوله لآخره — نفس تعريف «إجمالي الشهر»
        // في تبويب المصروفات. كان «من أول الشهر للنهاردة»، فمصروف بتاريخ لسه جاي في
        // نفس الشهر كان بيظهر في المصروفات ومش في التقرير: رقمين لنفس الشهر في نفس
        // اليوم، والالتباس في كلمة «شهر» هو اللي بيخلي الدكتور يقول «الأرقام مش مظبوطة».
        // **«شهر» بقى الشهر اللي الدكتور بيختاره، مش الشهر الحالي** (طلبه ١/١ ١٢:٠٧ ص:
        // «عاوز أقدر أغيّر السنة من هنا من الشهر»). كل الكروت اللي فوق بتقرا من `range`،
        // فبتمشي ورا الاختيار هي كمان — مش الرسمة والجدول بس.
        "شهر" -> monthEnd.atDay(1) to monthEnd.atEndOfMonth()
        else -> if (customFrom != null && customTo != null && !customTo.isBefore(customFrom)) customFrom to customTo else null
    }
    // عنوان الفترة زي الصفحة بالحرف («آخر 7 أيام» مش «أسبوع»).
    val periodLabel = when (period) {
        "أسبوع" -> "آخر 7 أيام"
        "شهر" -> monthLabel(monthEnd)
        else -> period
    }
    fun inRange(at: java.time.Instant): Boolean {
        val r = range ?: return false
        // `LocalDate.ofInstant` is API 34. On Android 10 it does not exist and the call throws
        // NoSuchMethodError: the reports tab crashed on API 29 and passed on API 34 for exactly
        // that reason (logcat: "No static method ofInstant(Ljava/time/Instant;Ljava/time/ZoneId;)"
        // at ReportsScreen$inRange). atZone/toLocalDate exist on every level java.time ships on.
        val d = at.atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        return !d.isBefore(r.first) && !d.isAfter(r.second)
    }
    val money = Money(state.repo)
    // القراية ممكن تكون لسه ماجتش، أو جت كلها من الكاش المحلي من غير صف واحد.
    // الحالتين مش «مفيش فلوس»: تقرير بيقول «الدخل 0» في يوم شغل معناه إن العيادة
    // ماعملتش حاجة، والحقيقة إن الشاشة ماقرأتش (SPEC 4.5 و5.7). `AccountsScreen`
    // بتحرس أرقامها كده من الأول؛ التقارير كانت الوحيدة اللي بتطبع أصفار.
    val ready = state.repo.isReady()
    val couldNotRead = state.repo.couldNotRead()
    val loadFailed = state.repo.loadError()
    val dataOk = ready && !couldNotRead && loadFailed == null
    // كل رقم من `Money` — الشاشة بتعرض ومابتجمعش (SPEC 5.1 و5.7). «قيمة الخدمات»
    // رقم تاني غير الدخل: اللي **اتعمل** في الفترة، مش اللي اتدفع (SPEC 4.10).
    // المفاتيح دي كمان هي اللي بتخلي أي كتابة أو ضغطة «تحديث» ترجّع الأرقام تتحسب.
    val revision = state.revision
    var refreshTick by remember { mutableStateOf(0) }
    // «شوف كل N دفعة» بترجع مقفولة لما الفترة تتغير — قايمة مفتوحة من فترة تانية
    // بتخلي الشاشة تفتح على 98 سطر بدل ملخص.
    var paymentsExpanded by remember(period, range) { mutableStateOf(false) }
    // **الشهر اللي الرسمة والجدول بياخدوه** (طلب الدكتور ٣١/١٢ ١١:٣٦ م): التنقّل كان
    // مستحيل — آخر ١٠ شهور تنتهي بالنهاردة وبس. الافتراضي الشهر الحالي، والتنقّل حر
    // لورا (أي سنة)، و«التالي» بيقف عند الشهر الحالي.

    val totals = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.periodTotals(range.first, range.second) else null
    }
    val payments = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (!dataOk || range == null) emptyList()
        else state.repo.patients().flatMap { state.repo.paymentsOf(it.id) }.filter { inRange(it.at) }
    }
    val movements = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.periodMovements(range.first, range.second) else null
    }
    val patientsIn = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.periodPatients(range.first, range.second) else null
    }
    val daily = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.dailySeries(range.first, range.second) else null
    }
    val months = remember(state.repo, revision, refreshTick, dataOk, monthEnd) {
        if (dataOk) money.monthSeries(today = monthEnd.atDay(1)) else emptyList()
    }
    val patientTable = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.periodPatientTable(range.first, range.second) else null
    }
    val payers = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.payers(range.first, range.second) else emptyList()
    }
    val methods = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) money.methodTotals(range.first, range.second) else null
    }
    val registered = remember(state.repo, revision, dataOk) {
        if (dataOk) state.repo.patients().size else 0
    }
    val periodExpenses = remember(state.repo, revision, refreshTick, range, dataOk) {
        if (dataOk && range != null) state.repo.expenses().filter { inRange(it.at) } else emptyList()
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("screens:5")).screenBottomInset()) {
        // الأزرار بحجم كلامها وبتنزل سطر جديد لما تخلص المساحة — «فترة مخصصة» ماينفعش
        // تتقسم نصين («فترة مخص» + «صة») في الشاشة اللي الدكتور بيفتحها كل يوم.
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            periods.forEach { p ->
                if (p == period) Button(onClick = { period = p }) {
                    Text(p, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                }
                else OutlinedButton(onClick = { period = p }) {
                    Text(p, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                }
            }
            // **منتقي الشهر والسنة في نفس صف الفلاتر** (طلبه ١/١ ١٢:٠٧ و١٢:١٢): نفس
            // الأزرار ونفس المسافات، وكل الكروت تحت بتتحرك مع الاختيار.
            if (period == "شهر") {
                MonthPicker(
                    end = monthEnd,
                    canNext = monthEnd < YearMonth.now(),
                    onPrev = { monthEnd = monthEnd.minusMonths(1) },
                    onNext = { if (monthEnd < YearMonth.now()) monthEnd = monthEnd.plusMonths(1) },
                    onOpen = { monthPick = true }
                )
            }
        }

        if (period == "فترة مخصصة") CardBox {
            Text("الفترة المخصصة", style = MaterialTheme.typography.titleMedium)
            // اختصارات الفترة (SPEC 4.10): تختار اليوم أو الفترة بضغطة بدل ما تكتب
            // تاريخين. الصفحة بتعرضهم فوق حقول التاريخ بنفس الترتيب.
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "النهاردة" to (today to today),
                    "إمبارح" to (today.minusDays(1) to today.minusDays(1)),
                    "آخر 7 أيام" to (today.minusDays(6) to today),
                    "آخر 30 يوم" to (today.minusDays(29) to today)
                ).forEach { (label, r) ->
                    val on = customFrom == r.first && customTo == r.second
                    if (on) Button(onClick = { fromText = Fmt.date(r.first); toText = Fmt.date(r.second) }) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                    } else OutlinedButton(onClick = { fromText = Fmt.date(r.first); toText = Fmt.date(r.second) }) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = fromText, onValueChange = { fromText = it },
                    label = { Text("من (يوم/شهر/سنة)") }, singleLine = true,
                    modifier = Modifier.weight(1f))
                OutlinedTextField(value = toText, onValueChange = { toText = it },
                    label = { Text("إلى (يوم/شهر/سنة)") }, singleLine = true,
                    modifier = Modifier.weight(1f))
            }
            // الفترة المختارة نفسها + عدد أيامها شامل الطرفين — الرقم اللي بيتأكد بيه
            // إن التاريخين اللي كتبهم هما اللي في دماغه، قبل ما يقرا أي رقم تحتهم.
            if (customFrom != null && customTo != null && !customTo.isBefore(customFrom)) {
                val days = (ChronoUnit.DAYS.between(customFrom, customTo) + 1).toInt()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "من " + Fmt.date(customFrom) + " لـ " + Fmt.date(customTo),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        daysWord(days),
                        style = TextStyle(fontSize = TS.meta, color = LocalPalette.current.primary),
                        modifier = Modifier
                            .clip(RoundedCornerShape(com.drbadr.myclinic.ui.skins.LocalShapes.current.chip))
                            .background(LocalPalette.current.primaryWeak)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            if (customProblem != null) Text(
                customProblem,
                style = MaterialTheme.typography.bodyMedium
            )
        } else if (range != null) {
            PeriodLine(periodLabel, range.first, range.second)
        }
        // الأرقام ممنوعة قبل القراية (SPEC 4.5 و5.7)، وممنوعة على فترة مش محددة:
        // «0» في الحالتين بتقول «مفيش فلوس» والشاشة مش عارفة.
        when {
            // لسه بيقرا: مفيش فشل ولا كاش-بس، بس البيانات ماجتش.
            !ready && loadFailed == null -> CardBox {
                Text("بيتحمّل…", style = MaterialTheme.typography.bodyMedium)
            }
            !dataOk -> CardBox {
                // نص SPEC 5.7 بالحرف.
                Text("المصروفات مش محمّلة، دوس تحديث", style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = {
                    // «تحديث» بيقرا تاني بجد — مجرد زيادة عدّاد للرسم كانت هتخلي الزرار ميت.
                    (state.repo as? FirestoreRepo)?.loadAll { _, _ -> state.bumpRevision() }
                    refreshTick++
                }) { Text("تحديث") }
            }
            range == null || totals == null -> CardBox {
                Text(
                    "الفترة مش محددة — الأرقام مش محسوبة.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            // SPEC 4.10: مفيش بيانات = سطر واحد، ممنوع جدول فاضي. والصفر مش هو
            // «مفيش حركة»: الصفر معناه فيه قراية ومجموعها صفر، والسطر ده معناه مفيش
            // ولا حركة في الفترة. عشان كده الحكم على عدد الحركات مش على الأرقام.
            movements != null && movements.total == 0 -> CardBox {
                Text("مفيش بيانات في الفترة دي", style = MaterialTheme.typography.bodyMedium)
            }
            else -> {
                val t = totals
                val r = range
                val n = patientsIn ?: PeriodPatients(0, 0)
                val m = movements ?: PeriodMovements(0, 0, 0, 0)
                // كارت عدّاد المرضى: الأسبوع والشهر بس (النهاردة ليه قايمته، والمخصص
                // ليه الخليتين بتاعته) — زي الصفحة بالحرف.
                if (period == "أسبوع") CardBox {
                    PatientsCounterCard(n.patients, n.visits, "في آخر 7 أيام")
                }
                if (period == "شهر") CardBox {
                    PatientsCounterCard(
                        n.patients, n.visits, "في " + monthLabel(YearMonth.now()),
                        extra = "من " + Fmt.date(r.first) + " لـ " + Fmt.date(r.second)
                    )
                }
                if (period == "النهاردة") {
                    CardBox {
                        TodayPatientsCard(patientTable?.rows ?: emptyList(), n.visits) { id ->
                            state.open(Route.PatientFile(id))
                        }
                    }
                    CardBox {
                        TodayPayersCard(payers, t.collected) { id -> state.open(Route.PatientFile(id)) }
                    }
                }
                // SPEC 4.10: أربع خلايا — مريض مختلف، قيمة الخدمات، المحصّل،
                // المصروفات — وتحتها صافي الكاش في كارته. الخلية الأولى بتعدّ من نفس
                // مصدر الجداول (`Money.periodPatients`)، فالرقم فوق بيطابق القايمة اللي تحته.
                CardBox {
                    Text("ملخص الفترة", style = MaterialTheme.typography.titleMedium)
                    Row(Modifier.fillMaxWidth()) {
                        ReportStat(
                            "مريض مختلف",
                            n.patients.toString(),
                            visitsWord(n.visits),
                            Modifier.weight(1f)
                        )
                        ReportStat(
                            "قيمة الخدمات",
                            money.text(t.charged),
                            "إجمالي الأسعار",
                            Modifier.weight(1f)
                        )
                    }
                    Row(Modifier.fillMaxWidth()) {
                        ReportStat(
                            "المحصّل",
                            money.text(t.collected),
                            Ar.payments(t.payments),
                            Modifier.weight(1f),
                            ok = true
                        )
                        ReportStat(
                            "المصروفات",
                            money.text(t.expenses),
                            Ar.count(
                                m.expenses,
                                "مفيش مصروفات",
                                "مصروف واحد",
                                "مصروفين",
                                "مصروفات",
                                "مصروف"
                            ),
                            Modifier.weight(1f)
                        )
                    }
                }
                CardBox { CashNetCard(t.netCash) }
                // «الدخل بطريقة الدفع» في كل الفترات زي ما كان — الدكتور بيشوفه كل يوم،
                // وشيله تغيير مالوش طلب منه. في المخصص بيظهر معاه كارت «الفلوس اللي دخلت العيادة».
                if (period != "فترة مخصصة" && methods != null) CardBox { MethodBucketsCard(methods) }
                if (period == "فترة مخصصة") {
                    CardBox {
                        PeriodPairCells(n.patients, n.visits, registered)
                    }
                    if (methods != null) CardBox { MoneyInCard(methods) }
                    CardBox {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "كل المرضى في الفترة (${patientTable?.rows?.size ?: 0})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                money.text(t.charged),
                                style = TextStyle(fontSize = TS.meta, color = LocalPalette.current.primary),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(com.drbadr.myclinic.ui.skins.LocalShapes.current.chip))
                                    .background(LocalPalette.current.primaryWeak)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        if (patientTable != null) PatientsTable(patientTable)
                    }
                }
                // الشارت: «شهر» بياخد شهوره (رسم + جدول)، والباقي بياخد اليوم بيوم.
                if (period == "شهر") {
                    CardBox {
                        Text("الإيرادات والمصروفات شهريًا", style = MaterialTheme.typography.titleMedium)
                        MonthChart(months, monthEnd)
                        Spacer(Modifier.height(6.dp))
                        MonthTable(months, monthEnd)
                    }
                    if (monthPick) {
                        MonthPickDialog(
                            end = monthEnd,
                            thisYear = YearMonth.now().year,
                            onPick = { monthEnd = it; monthPick = false },
                            onDismiss = { monthPick = false }
                        )
                    }
                } else if (daily != null) {
                    CardBox {
                        Text(
                            when (period) {
                                "النهاردة" -> "الحركة اليومية"
                                "أسبوع" -> "حركة الأسبوع يوم بيوم"
                                else -> "حركة الفترة يوم بيوم"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        DailyChart(daily)
                    }
                }
                // المصروفات قبل المدفوعات — الترتيب مقصود في SPEC 4.10.
                CardBox {
                    Text(
                        if (period == "فترة مخصصة") "كل المصروفات (${periodExpenses.size})" else "مصروفات الفترة",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    PeriodExpenseList(periodExpenses)
                }
                CardBox {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            (if (period == "فترة مخصصة") "كل المدفوعات" else "مدفوعات الفترة") + " (${payments.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            money.text(t.collected),
                            style = TextStyle(fontSize = TS.meta, fontWeight = FontWeight.Bold, color = LocalPalette.current.ok)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    PaymentsTable(
                        rows = payments,
                        patientName = { id -> state.repo.patient(id)?.name ?: "" },
                        expanded = paymentsExpanded,
                        onExpand = { paymentsExpanded = !paymentsExpanded }
                    )
                }
            }
        }
    }
}

@Composable
// مهجور: الشاشة الحقيقية في ui/settings/SettingsPage.kt — المسار بيوصلها هي.
// السطر ده بيتشال بعد ما الشاشة تبقى خضرا على الأجهزة، مش قبل كده.
fun SettingsScreen(state: AppState) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("screens:6")).screenBottomInset()) {
        if (BuildConfig.READ_ONLY) CardBox {
            Text("نسخة قراءة فقط", style = MaterialTheme.typography.titleMedium)
            Text(
                "التطبيق ده بيقرا بيانات عيادتك ومابيكتبش عليها. أي حفظ أو دفع أو مسح مرفوض، " +
                    "ومفيش أي حاجة بتتبعت للسحابة.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        CardBox {
            Text("المظهر", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { state.dark = false }) { Text("فاتح") }
                Button(onClick = { state.dark = true }) { Text("غامق") }
            }
        }
        CardBox {
            Text("الأمان", style = MaterialTheme.typography.titleMedium)
            Text("القفل بالبصمة أو الوش", style = MaterialTheme.typography.bodyMedium)
            Button(onClick = { state.lockNow() }) { Text("اقفل الآن") }
        }
        CardBox {
            Text("المستخدمين والصلاحيات", style = MaterialTheme.typography.titleMedium)
            Text("تفعيل المساعدين وتحديد الشاشات — مربوط بمستند العيادة", style = MaterialTheme.typography.bodyMedium)
        }
        DriveBackupCard(state)
        CardBox {
            Text("قايمة الخدمات والأسعار", style = MaterialTheme.typography.titleMedium)
            state.repo.services().forEach { s ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.name, style = MaterialTheme.typography.bodyLarge); Text(Fmt.money(s.price), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        CardBox {
            TextButton(onClick = { state.open(Route.DiagnosticsScreen) }) { Text("سجل الأخطاء") }
            TextButton(onClick = { state.signOut() }) { Text("خروج") }
        }
    }
}

@Composable
// مهجور: الشاشة الحقيقية في ui/settings/NotificationsPage.kt.
fun NotificationsScreen(state: AppState) {
    // الشاشة الحقيقية في ui/settings/NotificationsPage — نسخة شاشة التطبيق القديم:
    // غير المقروء، والمتأخرات ورا صلاحية الحسابات، «علّم الكل مقروء»، وكارت الحالة
    // بالإذن و«جرّب إشعار» و«زامن دلوقتي». المسار Route.Notifications بيوصل هنا،
    // فالمكان ده هو اللي كان بيخلي الشاشة كارت فاضي.
    com.drbadr.myclinic.ui.settings.NotificationsPage(state)
}

@Composable
// مهجور: الشاشة الحقيقية في ui/settings/DiagnosticsPage.kt.
fun DiagnosticsScreen(state: AppState) {
    val entries = state.diag.all()
    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("screens:7")).screenBottomInset()) {
        CardBox {
            Text("سجل الأخطاء", style = MaterialTheme.typography.titleMedium)
            Text("مفيش أي بيانات مريض في السجل — الأسماء والمبالغ بتتشال قبل التسجيل.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(state.diag.export(state.repo.patients().map { it.name }), style = MaterialTheme.typography.bodyMedium)
            if (entries.isEmpty()) Text("مفيش أخطاء مسجلة", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/**
 * النسخ الاحتياطي: الحالة الحقيقية للربط، وزرار ربط صريح.
 * مفيش ادعاء إن فيه نسخة — لو مش متوصل، الشاشة بتقول كده.
 */
@Composable
fun DriveBackupCard(state: AppState) {
    val ctx = LocalContext.current
    val activity = ctx as? FragmentActivity
    var line by remember { mutableStateOf(driveStatusLine(ctx)) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val consent = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        if (activity == null) return@rememberLauncherForActivityResult
        scope.launch {
            line = when (val st = DriveAuth.finish(activity, res.data)) {
                is DriveAuth.Step.Ok -> "درايف متوصل — النسخة بترفع كل 12 ساعة"
                is DriveAuth.Step.Failed -> st.why
                else -> "الربط ماتمّش — درايف لسه مش متوصل"
            }
            busy = false
        }
    }
    CardBox {
        Text("النسخ الاحتياطي", style = MaterialTheme.typography.titleMedium)
        Text(
            "Drive كل 12 ساعة • آخر 15 نسخة • الاسترجاع يعرض آخر 3",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(6.dp))
        Text(line, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        if (busy) {
            Text("بيتصل بجوجل…", style = MaterialTheme.typography.bodyMedium)
        } else {
            Button(onClick = {
                if (activity == null) {
                    line = "مش قادر أفتح شاشة الموافقة من هنا"
                } else {
                    busy = true
                    scope.launch {
                        when (val st = DriveAuth.request(activity)) {
                            is DriveAuth.Step.Ok -> { line = "درايف متوصل — النسخة بترفع كل 12 ساعة"; busy = false }
                            is DriveAuth.Step.NeedsConsent -> consent.launch(
                                IntentSenderRequest.Builder(st.intent.intentSender).build()
                            )
                            is DriveAuth.Step.Failed -> { line = st.why; busy = false }
                        }
                    }
                }
            }) {
                Text(if (DriveAuth.connected(ctx)) "إعادة ربط درايف" else "اربط درايف")
            }
        }
    }
}

private fun driveStatusLine(ctx: android.content.Context): String = when {
    DriveAuth.expired(ctx) -> "صلاحية Drive انتهت — اضغط لإعادة الربط"
    DriveAuth.connected(ctx) -> "درايف متوصل"
    else -> "درايف مش متوصل"
}

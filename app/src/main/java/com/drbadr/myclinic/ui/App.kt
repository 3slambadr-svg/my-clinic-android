package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.core.BioArm
import com.drbadr.myclinic.core.SessionWipe
import com.drbadr.myclinic.core.ClinicDoc
import com.drbadr.myclinic.core.ClinicLive
import com.drbadr.myclinic.core.ClinicLiveService
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.DeviceRegistry
import com.drbadr.myclinic.core.Diagnostics
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Identity
import com.drbadr.myclinic.core.IdentityCache
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.SettingsStore
import com.drbadr.myclinic.core.LastGoodState
import com.drbadr.myclinic.core.Membership
import com.drbadr.myclinic.core.MembershipWatch
import com.drbadr.myclinic.core.mustLeave
import com.drbadr.myclinic.core.shouldStartSession
import com.drbadr.myclinic.core.Refusal
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Session
import com.drbadr.myclinic.core.unreadableDates
import com.drbadr.myclinic.core.HealthSchedule
import com.drbadr.myclinic.core.SweepSchedule
import com.drbadr.myclinic.core.QueueWatch
import com.drbadr.myclinic.core.queueBanner
import com.drbadr.myclinic.core.SyncSchedule
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.tasks.await
import com.drbadr.myclinic.core.AuthGate
import com.drbadr.myclinic.core.Cloud
import com.drbadr.myclinic.core.CloudAuth
import com.drbadr.myclinic.core.IdentityReader
import com.drbadr.myclinic.core.EventFeed
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.BackupSchedule
import com.drbadr.myclinic.core.ReminderSchedule
import com.drbadr.myclinic.core.ScreenBeat
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.ui.expenses.ExpensesTab
import com.drbadr.myclinic.ui.auth.SignInScreen
import com.drbadr.myclinic.ui.settings.DiagnosticsPage
import com.drbadr.myclinic.ui.settings.NotificationsPage
import com.drbadr.myclinic.ui.settings.QrDownloadPage
import com.drbadr.myclinic.ui.settings.SettingsPage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.FirebaseNetworkException

/**
 * المسارات: sealed + when شامل. مستحيل يتكتب مسار مش موجود،
 * لأن الـ when لازم يغطي كل حالة ولا الكومبايلر يرفض.
 */
sealed interface Route {
    val id: String
    val title: String

    /** عنوان الصفحة اللي بيتطبع فوق المحتوى — التطبيق القديم بيطبع عنوان أطول من
     *  اسم الزرار في القايمة (الحسابات في القايمة، «الحسابات والمديونيات» فوق الصفحة). */
    val pageHead: String? get() = null

    data object Home : Route {
        override val id = "home"; override val title = "الرئيسية"
    }
    data object Bookings : Route {
        override val id = "bookings"; override val title = "الحجوزات"
    }
    data object Patients : Route {
        override val id = "patients"; override val title = "المرضى"
    }
    data class PatientFile(val patientId: String) : Route {
        override val id = "patient"
        override val title = "ملف المريض"
    }
    data object Accounts : Route {
        override val id = "accounts"; override val title = "الحسابات"
        override val pageHead = "الحسابات والمديونيات"
    }
    /**
     * الحسابات في وضع «النهاردة» — اللي بيوصلها مربّع «محصّل النهاردة» في الرئيسية.
     * نفس الشاشة، بس بالبطاقة والفلاتر اللي في الصفحة الأصلية لوضع النهاردة.
     */
    data object AccountsToday : Route {
        // اسمها كان «الحسابات» زي [Accounts]، فالليستة كانت بتعرض الصف مرتين بنفس
        // الاسم (شكله عطل، وهو فعلاً عطل في الاسم مش في الوجهة: الاتنين بيفتحوا
        // `AccountsScreen`، والتانية على فلتر النهاردة). الاسم بقى بيقول الفرق.
        override val id = "accounts-today"; override val title = "حسابات النهاردة"
        override val pageHead = "الحسابات والمديونيات"
    }
    data object Payments : Route {
        override val id = "payments"; override val title = "المدفوعات"
    }
    /** «الفواتير» — تاب أساسي في الشريط السفلي (نموذج الدكتور)، مش جوه التقارير. */
    data object Invoices : Route {
        override val id = "invoices"; override val title = "الفواتير"
    }
    /**
     * **«المالية»** (٢ يناير ٢٠٢٧، قرار الأب): تاب واحد في الشريط السفلي، جواه تابين
     * فرعيين: الفواتير والمدفوعات. قبل كده كان تاب «الفواتير» لوحده، والمدفوعات
     * مدفونة في «المزيد».
     */
    data object Finance : Route {
        override val id = "finance"; override val title = "المالية"
    }
    data object Expenses : Route {
        override val id = "expenses"; override val title = "المصروفات"
    }
    data object Supplies : Route {
        override val id = "supplies"; override val title = "مستلزمات العيادة"
    }
    data object Prescriptions : Route {
        override val id = "prescriptions"; override val title = "الروشتات"
    }

    /**
     * روشتات مريض واحد، من ملفه. المسار موجود عشان ملف المريض يقدر يفتح الروشتات
     * بتاعته؛ الشاشة نفسها بتقرا المريض من [AppState.rxPatient] — صاحبها مش محتاج
     * يلمس App.kt عشان يضيف الفلتر.
     */
    data class PrescriptionsFor(val patientId: String) : Route {
        override val id = "prescriptions"; override val title = "الروشتات"
    }
    data object Reports : Route {
        override val id = "reports"; override val title = "التقارير"
    }
    data object Settings : Route {
        override val id = "settings"; override val title = "الإعدادات"
    }
    /** رمز التحميل — طلبه ٣٠/١٢: أيقونة في الدرج تحت «خروج» + الرمز آخر الإعدادات. */
    data object QrDownload : Route {
        override val id = "qr"; override val title = "رمز التحميل"
    }
    /**
     * **«الإعداد الأولي»** (٢ يناير ٢٠٢٧): شاشة أول مرة بخطواتها. بتظهر لوحدها أول
     * فتح، وبعد كده مدخلها صف في الإعدادات. الشاشة في `ui/FirstRunScreen.kt`،
     * والقرار والقراءة من النظام في `core/FirstRun.kt`.
     */
    data object FirstRun : Route {
        override val id = "firstrun"; override val title = "الإعداد الأولي"
    }
    data object Notifications : Route {
        override val id = "notifications"; override val title = "التنبيهات"
    }
    data object DiagnosticsScreen : Route {
        override val id = "diagnostics"; override val title = "سجل الأخطاء"
    }
}

/**
 * المظهر: نهار، ليل، أو زي الموبايل.
 *
 * التالت هو اللي الدكتور طلبه: يقلّب الموبايل على الليل بعد المغرب والتطبيق يمشي وراه.
 * مخزّن بمفتاح نصّي مش boolean — الـboolean مابيعرفش يفرّق بين «نهار» و«مش متحدّد».
 */
enum class ThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun of(key: String?): ThemeMode? = values().firstOrNull { it.key == key }
    }
}
/**
 * الصلاحية اللي كل شاشة محتاجاها — نفس `ROUTE_PERM` في الصفحة القديمة (app.js:1401)
 * ونفس اللي الدرج (Shell.kt) والشريط السفلي بيتفلتروا بيه.
 *
 * ليه هنا و`when` شامل مش خرايط في كل مكان: «المزيد» كانت المكان الوحيد اللي مابيسألش
 * عن الصلاحية، فالمساعد كان بيشوف الحسابات والتقارير والإعدادات ويدوسها فيلاقي شاشة
 * رفض. الـ`when` على sealed interface بيخلّي الكومبايلر يرفض أي مسار جديد من غير قرار
 * صلاحية — يعني الغلطة دي مستحيل تتكرر بمسار جديد.
 *
 * `null` يعني شاشة مفتوحة لأي حساب: الرئيسية والإشعارات.
 */
val Route.perm: String?
    get() = when (this) {
        Route.Home, Route.Notifications -> null
        Route.Bookings -> "book"
        Route.Patients, is Route.PatientFile -> "patients"
        Route.Accounts, Route.AccountsToday, Route.Payments, Route.Invoices, Route.Finance -> "accounts"
        Route.Expenses, Route.Supplies -> "expenses"
        Route.Prescriptions, is Route.PrescriptionsFor -> "prescribe"
        Route.Reports -> "reports"
        // **الإعدادات مفتوحة لأي حساب** (الدكتور ١/١): صفحة واحدة للمدير والمساعد،
        // والصفوف اللي بيتحكم فيها المدير بس هي اللي بتختفي (SettingsPage). سجل
        // الأخطاء فضل على مفتاح `settings` — ده سجل تقني مش إعداد شخصي.
        Route.Settings -> null
        Route.DiagnosticsScreen -> null
        Route.QrDownload -> "qr"
        // الإعداد الأولي مفتوح لأي حساب: خطواته على الجهاز ده، مش على العيادة.
        Route.FirstRun -> null
    }

/** حالة التطبيق. كل حاجة بتتقرأ من هنا، ومفيش حالة مخبّية في شاشة. */
class AppState(
    val demo: Boolean,
    initialRepo: ClinicRepo = DemoRepo(canBrowsePatients = true),
    // للجدولة بس: مزامنة الخلفية بتتحط لما يبقى فيه حساب، وبتتشال لما يخرج.
    private val appContext: android.content.Context? = null
) {

    /**
     * عدّاد الكتابات. المرآة المحلية قائمة عادية مش observable، فأي كتابة بتنجح
     * مابتخليش Compose يعيد الرسم — والشاشة بتفضل بأرقام قديمة (رصيد مالوش، ودفعة
     * اتسجلت ومش ظاهرة). كل كتابة بتزوّد الرقم ده، والشاشات بتقراه في الذاكرة.
     */
    var revision by mutableStateOf(0)
        private set

    /**
     * **ملخص الفلوس: رقم واحد لكل الشاشات** (٢/١). بيتحسب في الخلفية على
     * [com.drbadr.myclinic.core.SnapshotRepo] بمفتاح [revision] — يعني **مرة واحدة
     * لكل تغيير**، مش أربع لفات جوه كل رسمة على الـmain thread. `null` = لسه بيتحسب،
     * والشاشة بتقول «…».
     */
    var moneySummary by mutableStateOf<com.drbadr.myclinic.core.MoneySummary?>(null)
        private set

    /** آخر `revision` اتجاله ملخص — عشان شاشتين مايحسبوش نفس الحاجة في نفس اللحظة. */
    private var summaryRevision = Int.MIN_VALUE

    suspend fun loadMoneySummary(today: java.time.LocalDate) {
        val rev = revision
        if (rev == summaryRevision) return
        summaryRevision = rev
        // النسخة على الـmain: قوايم المستودع `mutableListOf` مش thread-safe، فقراءتها من
        // ثريد تاني وسَط تحديث من السحابة كانت هتفتح عطل جديد. الحساب كله بعدها بره الـmain.
        val snap = com.drbadr.myclinic.core.SnapshotRepo(repo)
        val fresh = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            com.drbadr.myclinic.core.Money(snap).summary(today)
        }
        // لو حصل تغيير وهو بيحسب، النتيجة دي قديمة — سيبها للنداء الجاي.
        if (rev == revision) moneySummary = fresh else summaryRevision = Int.MIN_VALUE
    }

    /**
     * سكوب للحاجات اللي مالهاش علاقة بعمر الشاشة — زي مسح كاش السحابة وقت الخروج
     * (`Cloud.wipeLocalCache` suspend). مش `GlobalScope` ومش Thread خام.
     */
    private val appScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO
    )

    init {
        // **الطابور بيعرف الشاشة لما القرص يرفض.** من غير الربط ده، `lastPersistFailed`
        // بيتغيّر والصفوف بتفضل تقول «هيتبعت لما النت يرجع» — ده اللي اتقاس على
        // الجهاز (٢٩/١٢). الربط هنا مش في `Outbox` عشان الهارنس يفضل بلا Compose.
        com.drbadr.myclinic.core.Outbox.onPersistFailed = { bumpRevision() }
    }

    /**
     * آخر نقطة لمس على الشاشة، نسبة من عرضها وارتفاعها.
     *
     * ملف المريض بيتفتح **من النقطة اللي الدكتور داس عليها**، مش من نص الشاشة:
     * `scaleIn` من غير `transformOrigin` بيكبّر من المركز، فالكارت اللي في آخر
     * القايمة كان بيفتح بتكبير جايب من النص — «تكبير عام» مش «الكارت فتح على
     * الملف». النسبة بتتحسب من مقاس الشاشة لحظة اللمس، والافتراضي نص الشاشة.
     */
    var tapOrigin by mutableStateOf(androidx.compose.ui.graphics.TransformOrigin.Center)
        internal set

    /**
     * التوب بار فاتح على البحث؟ — جذر التطبيق بيقفل الفوكس لما الدكتور يدوس بره الخانة.
     * SPEC 4.4.2: «الخروج من البحث (رجوع، أو ضغط بره، أو مسح الكلام) بيرجّع الخانة
     * أيقونة تاني». الرجوع وتغيير الشاشة وفقدان الفوكس كانوا متغطيين، والضغط في أي
     * حتة تانية من الشاشة ماكانش بيوصل للخانة أصلاً — فكانت بتفضل مفتوحة.
     */
    var searchOpen by mutableStateOf(false)
        internal set

    /** آخر ارتفاع للتوب بار بالبكسل في إحداثيات الجذر — اللي تحته «بره البحث». */
    var headerBottomPx by mutableStateOf(0f)
        internal set

    /** بتتنده من مراقب اللمس في جذر التطبيق، في مرحلة Initial — قبل أي `clickable`. */
    internal fun noteTap(x: Float, y: Float, w: Float, h: Float) {
        if (w > 0f && h > 0f) {
            tapOrigin = androidx.compose.ui.graphics.TransformOrigin(
                (x / w).coerceIn(0f, 1f),
                (y / h).coerceIn(0f, 1f)
            )
        }
    }

    /**
     * المستودع بيتغيّر بعد الدخول: قبل الدخول مفيش مستودع سحابي أصلاً، فمستحيل
     * شاشة تقرا بيانات عيادة من غير جلسة.
     */
    private var repoState by mutableStateOf<ClinicRepo>(initialRepo)

    /**
     * المستودع. لما يبقى سحابي، بيتعلّق بمستمع لحظي: أي تغيير من جهاز تاني (حجز اتشال
     * على الصفحة، دفعة اتاخدت هناك) بيوصل للمرآة، والعدّاد بيعيد رسم الشاشة. قبل كده
     * القراءة كانت مرة واحدة عند الدخول، والشاشة تفضل على صورة قديمة لحد «زامن».
     */
    var repo: ClinicRepo
        get() = repoState
        set(value) {
            repoState = value
            (value as? FirestoreRepo)?.let { r ->
                r.onLiveChange = { bumpRevision() }
            }
        }

    init {
        // المستودع اللي بيتحقن في الاختبارات (واللي بيتبنى قبل الشاشة) بيمشي من نفس الباب.
        (initialRepo as? FirestoreRepo)?.let { r ->
            r.onLiveChange = { onLiveChangeBump() }
            // **والمستمعين بيتفتحوا هنا كمان.** `attachLive` بيرجع من غير ما يعمل حاجة
            // لو `onLiveChange` لسه null — والاختبار بيعمل `loadOrFail()` قبل ما
            // `AppState` يتولّد، فالمستمعين ماكانوش بيتفتحوا خالص: الصفحة اللي مفتوحة
            // مابتشوفش دفعة اتاخدت من جهاز تاني (اتقاس على الجهاز ٢٩/١٢،
            // `LiveRefreshTest.aPaymentTakenOnAnotherClientReachesTheOpenScreen`).
            r.resumeLive()
        }
    }

    /**
     * النداء اللحظي ممكن يوصل قبل ما الكائن يخلص بناء ، والنداء ده بيمسك حالة لسه مش موجودة.
     *
     * `onLiveChange` بيتحط في الـ`init` اللي فوق، و`FirestoreRepo` بياخده ويفتح المستمعين
     * على طول (الـsetter بينادي `attachLive`). المستمع بيرد على الخيط الرئيسي، و`AppState`
     * في الاختبارات بيتبنى على خيط التست ، فالرد ممكن يوصل والكائن لسه نصّه مبني.
     * و`badDates` و`pendingQueue` بيتعملوا بعد الـ`init` ده، فالنداء وقتها بيمسك
     * `MutableState` فاضي: `FATAL EXCEPTION: main`، NullPointerException في
     * `AppState.setBadDates` من `bumpRevision` (device-tests 52175895675 و 52190551479
     * و 52201757409 ، اللوج في فرع `evidence-layout`).
     *
     * فالتغيير اللي بيوصل بدري بيتسجل هنا ويتنفّذ مرة واحدة بعد آخر `init` في الكلاس،
     * بدل ما التطبيق يموت أو التغيير يضيع. القفل بين الخيطين عشان الحالة تبان للاتنين.
     */
    private val liveBumpLock = Any()
    private var constructed = false
    private var liveBumpPending = false

    private fun onLiveChangeBump() {
        val runNow = synchronized(liveBumpLock) {
            if (constructed) {
                true
            } else {
                liveBumpPending = true
                false
            }
        }
        if (runNow) bumpRevision()
    }

    // نفس السجل اللي الخدمات بتكتب فيه، مش نسخة الواجهة لوحدها.
    val diag = com.drbadr.myclinic.core.Diag.instance
    val session = Session()

    var identity by mutableStateOf<IdentityState>(IdentityState.Unknown)
    var route by mutableStateOf<Route>(Route.Home)
    var locked by mutableStateOf(false)
    /**
     * مفيش شبكة دلوقتي — من النظام، وبتتحدّث مع كل تغيير في الاتصال.
     *
     * قبل كده كانت بتتحط **مرة واحدة** جوه `restoreSession` (لما الهوية تتقري من
     * الكاش لأن الشبكة وقعت)، ومفيش حاجة بترجّعها: النت يرجع والشريط اللي فوق كل
     * الشاشات يفضل بيقول «مفيش نت — بتبص على آخر نسخة محفوظة» وهو غلط. الحقل بقى
     * مصدره `NetWatch`، والشريط ده وشارة المزامنة في الإعدادات بيقروا منه الاتنين —
     * مصدر واحد للحقيقة، مش نسختين.
     */
    var offline by mutableStateOf(false)
        private set

    /**
     * يبدأ متابعة الشبكة للتطبيق كله، وبيرجّع دالة بتوقّفها.
     *
     * المتابعة واحدة على مستوى التطبيق مش على مستوى الشاشة: الشريط فوق ظاهر في كل
     * الشاشات، ولو كل واحدة سجّلت مستمعها يبقى فيه عشر مستمعين بيقولوا نفس الحاجة.
     */
    fun watchNetwork(ctx: android.content.Context): () -> Unit {
        offline = !com.drbadr.myclinic.core.NetWatch.online(ctx)
        return com.drbadr.myclinic.core.NetWatch.watch(ctx) { online -> offline = !online }
    }

    var pendingAfterUnlock by mutableStateOf<Route?>(null)
    /**
     * المظهر: نهار / ليل / **حسب النظام** — التالت ده اللي الدكتور طلبه.
     *
     * بيتحفظ على الجهاز بمفتاح `theme_mode`، والحفظ في الـ setter نفسه لأن شاشة
     * الإعدادات بتكتب `themeMode` مباشرة — أي كتابة لازم تتحفظ.
     *
     * النسخ اللي قبل كده كانت بتحفظ boolean واحد (`theme_dark`)، فاللي اختار قبل
     * التحديث بيفضل على اختياره: مفيش `theme_mode` ومفيش `theme_dark` = تنصيب جديد،
     * والتنصيب الجديد بيمشي على الموبايل.
     */
    private var themeModeState by mutableStateOf(readThemeMode())

    private fun readThemeMode(): ThemeMode {
        val prefs = appContext?.getSharedPreferences("clinic", android.content.Context.MODE_PRIVATE)
            ?: return ThemeMode.SYSTEM
        ThemeMode.of(prefs.getString("theme_mode", null))?.let { return it }
        if (prefs.contains("theme_dark")) {
            return if (prefs.getBoolean("theme_dark", false)) ThemeMode.DARK else ThemeMode.LIGHT
        }
        return ThemeMode.SYSTEM
    }

    var themeMode: ThemeMode
        get() = themeModeState
        set(value) {
            themeModeState = value
            appContext?.getSharedPreferences("clinic", android.content.Context.MODE_PRIVATE)
                ?.edit()
                ?.putString("theme_mode", value.key)
                // المفتاح القديم بيتكتب كمان: نسخة أقدم على نفس الجهاز (أو تراجع للخلف)
                // لازم تلاقي اختيار واضح، مش ترجع لافتراضي تاني.
                ?.putBoolean("theme_dark", value == ThemeMode.DARK)
                ?.apply()
        }

    /**
     * الثيم (skin). مفتاح منفصل عن `theme_mode` — الوضع (نهار/ليل/حسب النظام) حاجة،
     * والثيم حاجة تانية، وأي واحد فيهم بيتغيّر من غير ما يلمس التاني.
     *
     * الافتراضي `default` = التطبيق الحالي بالحرف. أي معرّف مش معروف (نسخة قديمة،
     * مفتاح بايظ) بيرجع للافتراضي في `Skins.byId` — مش شاشة بيضا ولا كراش.
     */
    private var skinIdState by mutableStateOf(readSkinId())

    private fun readSkinId(): String {
        val prefs = appContext?.getSharedPreferences("clinic", android.content.Context.MODE_PRIVATE)
        return com.drbadr.myclinic.ui.skins.Skins.byId(prefs?.getString("theme_skin", null)).id
    }

    var skinId: String
        get() = skinIdState
        set(value) {
            val id = com.drbadr.myclinic.ui.skins.Skins.byId(value).id
            skinIdState = id
            appContext?.getSharedPreferences("clinic", android.content.Context.MODE_PRIVATE)
                ?.edit()
                ?.putString("theme_skin", id)
                ?.apply()
        }

    /** الثيم اللي الشجرة بترسم بيه دلوقتي. */
    val skin: com.drbadr.myclinic.ui.skins.Skin
        get() = com.drbadr.myclinic.ui.skins.Skins.byId(skinIdState)

    /**
     * الحركات شغالة؟ (٢/١، طلب الدكتور: «أنا عايز حركات»).
     *
     * قبل كده كان `LocalMotionOn` بياخد `ValueAnimator.areAnimatorsEnabled` بس —
     * يعني حالة نظام الموبايل، مفيش مفتاح في التطبيق والشاشة كانت بتعرضها كحالة.
     * دلوقتي: إعداد بيتحفظ، الافتراضي **شغال**، ولو النظام طالب تقليل حركة
     * (خيارات المطوّر أو إمكانية الوصول) بنبدأ مقفولين — **اقتراح مش قرار**،
     * وأول ما الدكتور يختار بنمشي على اختياره.
     */
    private var motionOnState by mutableStateOf(readMotionOn())

    private fun readMotionOn(): Boolean {
        val prefs = appContext?.getSharedPreferences("clinic", android.content.Context.MODE_PRIVATE)
        prefs?.let { if (it.contains("reduce_motion")) return !it.getBoolean("reduce_motion", false) }
        return android.animation.ValueAnimator.areAnimatorsEnabled()
    }

    var motionOn: Boolean
        get() = motionOnState
        set(value) {
            motionOnState = value
            appContext?.getSharedPreferences("clinic", android.content.Context.MODE_PRIVATE)
                ?.edit()
                ?.putBoolean("reduce_motion", !value)
                ?.apply()
        }

    /**
     * آخر قيمة لليل عند الموبايل نفسه — جذر الواجهة بيحدّثها كل رسم من
     * `isSystemInDarkTheme()`. مخزّنة هنا عشان الشاشات اللي بتقرا [dark] (صف الوضع
     * الليلي في الدرج، شيبس الإعدادات) تبقى متطابقة مع اللوحة المرسومة.
     */
    private var systemDarkState by mutableStateOf(false)
    var systemDark: Boolean
        get() = systemDarkState
        set(value) { systemDarkState = value }

    /** الوضع الفعلي للوحة: اختيار الدكتور، و«حسب النظام» بيمشي على [system]. */
    fun darkFor(system: Boolean): Boolean = when (themeModeState) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> system
    }

    /**
     * القفل التلقائي بعد كام دقيقة في الخلفية. صفر = مفيش قفل تلقائي.
     *
     * بيتحفظ على الجهاز زي الوضع الليلي: لو ضاع مع كل فتحة، الدكتور اللي ظبّطه الصبح
     * هيلاقيه رجع تاني بعد الغدا. والقيمة بالدقايق عشان الفحص يقدر يجرّبها في دقيقة.
     *
     * الافتراضي **٥ دقايق** — ده اللي الدكتور قاله بنفسه، مش اختيار مننا. الشيبس
     * (مفيش / ١ / ٥ / ١٥) لسه موجودة عشان يقدر يوقّفه أو يقرّبه.
     */
    private var lockAfterState by mutableStateOf(
        appContext?.getSharedPreferences("clinic", android.content.Context.MODE_PRIVATE)
            ?.getInt("lock_after_minutes", 5) ?: 5
    )
    var lockAfterMinutes: Int
        get() = lockAfterState
        set(value) {
            lockAfterState = value.coerceIn(0, 120)
            appContext?.getSharedPreferences("clinic", android.content.Context.MODE_PRIVATE)
                ?.edit()?.putInt("lock_after_minutes", lockAfterState)?.apply()
        }

    /**
     * البصمة أو الوش: مفتاح على الجهاز ده، شغال من الأول.
     *
     * اللي بيتقفل هو **عرض** الطلب مش التحقق نفسه: النظام هو اللي بيعرض اللي متسجل على
     * الجهاز (صباع أو وش أو الاتنين)، فالسويتش ده معناه «من غير ما أسألني كل مرة».
     */
    private fun prefs() =
        appContext?.getSharedPreferences("clinic", android.content.Context.MODE_PRIVATE)

    /**
     * ذاكرة التمرير بتتعلّق بالحساب: مكان كل شاشة بيتحفظ في نفس ملف `last_route`
     * وباسم الحساب اللي فتحه. بيتنادى مع كل دخول (من غير كده الإزاحات بتفضل في
     * الذاكرة بس، وفتحة جديدة بتبدأ من أول الشاشة).
     */
    private fun bindScrollOwner() = ScrollMemory.bind(appContext, session.uid)

    private var fingerState by mutableStateOf(prefs()?.getBoolean("bio_finger", true) ?: true)
    private var faceState by mutableStateOf(prefs()?.getBoolean("bio_face", true) ?: true)

    /** بصمة الصباع — مفتاح لوحده، زي ما الدكتور طلب. */
    var bioFinger: Boolean
        get() = fingerState
        set(value) {
            if (fingerState == value) return
            fingerState = value
            prefs()?.edit()?.putBoolean("bio_finger", value)?.apply()
            diag.record(Guards.LOCK, if (value) "اتشغّل الفتح ببصمة الصباع" else "اتقفل الفتح ببصمة الصباع",
                "الوضع دلوقتي: ${bioMode ?: "الباسورد بس"}")
        }

    /** بصمة الوش — مفتاح لوحده. */
    var bioFace: Boolean
        get() = faceState
        set(value) {
            if (faceState == value) return
            faceState = value
            prefs()?.edit()?.putBoolean("bio_face", value)?.apply()
            diag.record(Guards.LOCK, if (value) "اتشغّل الفتح ببصمة الوش" else "اتقفل الفتح ببصمة الوش",
                "الوضع دلوقتي: ${bioMode ?: "الباسورد بس"}")
        }

    /**
     * اللي هنطلبه من النظام، من المفتاحين. `null` يعني مفيش بصمة خالص — الباسورد بس.
     *
     * الصباع لوحده بيتطلب strong، فالوش (weak على معظم الأجهزة) بيتستبعد فعلاً. الوش لوحده
     * بيتطلب weak، وده **مش بيمنع الصباع** على الأجهزة اللي بتسجّل الاتنين في نفس الدرجة —
     * الواجهة بتقول ده، والكود مابيوعدش بيه.
     */
    val bioMode: BioMode?
        get() = when {
            // البصمة مفتوحة للحساب اللي كتب باسوره آخر مرة بس (SPEC 239). من غير
            // السطر ده حساب تاني كان بيورث فتح بصمة الحساب اللي قبله.
            !BioArm.armedFor(appContext, session.uid) -> null
            bioFinger && bioFace -> BioMode.BOTH
            bioFinger -> BioMode.FINGER_ONLY
            bioFace -> BioMode.FACE_ONLY
            else -> null
        }

    private var backgroundedAt = 0L

    /** التطبيق راح للخلفية: بنسجّل الوقت بس. القفل نفسه بيحصل عند الرجوع. */
    fun onBackground() {
        backgroundedAt = System.currentTimeMillis()
    }

    /**
     * رجع من الخلفية: لو عدّى الوقت المظبوط، بيتقفل.
     *
     * القفل مش بيتنفّذ وهو في الخلفية عن قصد — تطبيق في الخلفية مش قدام حد، واللي بيفرق
     * إنه يلاقيه مقفول لما يرجع. ولو مفيش حساب داخل، مفيش حاجة تتقفل.
     */
    fun onForeground() {
        // فيه كتابات قاعدة على التليفون؟ بيتقال هنا كمان لأن العامل اللي بيبعتها شرطه
        // إن فيه شبكة — يعني بالظبط لما الشبكة تكون مقطوعة مابيشتغلش، والدكتور يقعد
        // يوم كامل بيدخل بيانات وهو فاكر إنها اتزامنت.
        appContext?.let { Outbox.checkStuck(it) }
        val after = lockAfterMinutes
        val since = backgroundedAt
        backgroundedAt = 0L
        if (after <= 0 || since <= 0L) return
        val minutes = (System.currentTimeMillis() - since) / 60000.0
        if (minutes >= after && identity is IdentityState.Ready && !locked) {
            locked = true
            diag.recordAutoLockTiming(minutes, after)
        }
    }

    var dark: Boolean
        get() = darkFor(systemDarkState)
        set(value) { themeMode = if (value) ThemeMode.DARK else ThemeMode.LIGHT }

    fun toggleDark() { dark = !dark }
    var refusal by mutableStateOf<Refusal?>(null)
    var lastGood by mutableStateOf(LastGoodState(null, Route.Home.id))
    var moreOpen by mutableStateOf(false)

    /**
     * الحوار اللي ماسك مفتاح الرجوع دلوقتي، أو `null`.
     *
     * الرجوع كان بياخد قراره من غير ما يعرف إن فيه حوار مفتوح: على شاشة الحجوزات
     * `canGoBack` بتفضل true، فدوسة رجوع على فورم نصّه مكتوب كانت بتنقل الشاشة
     * والفورم لسه فوقها — حوار فوق شاشة تانية، والدكتور شايف شاشة مش اللي طلبها.
     * الحوار بيسجّل نفسه هنا وهو مفتوح وبيشيل نفسه لما يتقفل، فالقرار في
     * [com.drbadr.myclinic.core.backStep] بيعرف مين ماسك الدوسة. اللي بيرجع `false`
     * معناها «مش شغلتي» والتطبيق يكمل زي الأول.
     */
    var modalBack: (() -> Boolean)? by mutableStateOf<(() -> Boolean)?>(null)

    /** عمق مسار التفاصيل — للقرار بس؛ المسار نفسه مقفول جوه الشاشة. */
    val trailDepth: Int get() = trail.size

    /**
     * «حجز جديد» من برّه شاشة الحجوزات: الطلب معناه الفورم نفسه، مش قايمة الحجوزات.
     *
     * الرئيسية بتحط العلم وتفتح الحجوزات، والشاشة بتقراه مرة واحدة وتصفّره — فالدخول
     * على الحجوزات بعد كده ما بيفتحش فورم من غير ما حد يطلبه. القفل بيأخر الفتح،
     * والعلم بيفضل مستني لحد ما الشاشة ترسم.
     */
    var newBooking by mutableStateOf(false)
        private set

    fun openNewBooking() {
        newBooking = true
        open(Route.Bookings)
    }

    /** قراءة لمرة واحدة: الشاشة اللي فتحت الفورم بتمسح الطلب بعد ما تنفّذه. */
    fun consumeNewBooking(): Boolean {
        if (!newBooking) return false
        newBooking = false
        return true
    }

    /**
     * مسار الرجوع: الشاشات اللي فتح منها تفاصيل، بالترتيب.
     *
     * التطبيق كله مكانش فيه أي معالجة لمفتاح الرجوع: مفيش `BackHandler` ولا
     * `onBackPressed` في أي ملف. يعني من أي شاشة، دوسة الرجوع كانت بتقفل النشاط
     * نفسه (التطبيق كله) بدل ما ترجّعه للشاشة اللي كان فيها. المسار ده هو اللي
     * بيخلّي الرجوع يرجع للحقيقة: من ملف المريض بيرجع للحجوزات لو جه منها، وللبحث
     * لو جه منه.
     */
    private val trail = androidx.compose.runtime.mutableStateListOf<Route>()

    /** فيه حاجة يرجع لها؟ (شاشة تفاصيل قبل دي، أو شاشة غير الرئيسية، أو «المزيد») */
    val canGoBack: Boolean get() = trail.isNotEmpty() || moreOpen || route != Route.Home

    /**
     * الشاشات اللي الرجوع منها بيرجع لمكانه: ملف المريض وروشتاته.
     *
     * مش كل انتقال بيتحفظ: التنقل بين التابات مش «دخلت جوّه حاجة». لو حفظنا كل
     * انتقال، الرجوع من الرئيسية كان بيرجّعه للحجوزات — وهو مش طالب ده. الرجوع من
     * تاب بيروح للرئيسية، والرجوع من الرئيسية بيقفل التطبيق زي أي تطبيق.
     */
    private fun isDetail(r: Route): Boolean =
        r is Route.PatientFile || r is Route.PrescriptionsFor

    // ---- آخر شاشة: التطبيق بيرجع للي كان فيه بعد ما يتقفل ----
    /**
     * الشاشة اللي كان فيها بتتحفظ على الجهاز مع كل انتقال، وبترجع بعد القفل لما
     * التطبيق يتفتح تاني (طلب الدكتور في 22/12).
     *
     * `Route.id` لوحده مش مفتاح صالح: «الروشتات» و«روشتات مريض» ليهم نفس الـid، وملف
     * المريض محتاج معرّف المريض معاه. فالمفتاح بيتكتب هنا صريح، واللي مش مفهوم بيرجع
     * null — مسار مجهول مايتفتحش.
     */
    private fun routeKey(r: Route): String = when (r) {
        Route.Home -> "home"
        Route.Bookings -> "bookings"
        Route.Patients -> "patients"
        is Route.PatientFile -> "patient:" + r.patientId
        Route.Accounts -> "accounts"
        Route.AccountsToday -> "accounts-today"
        Route.Payments -> "payments"
        Route.Invoices -> "invoices"
        Route.Finance -> "finance"
        Route.Expenses -> "expenses"
        Route.Supplies -> "supplies"
        Route.Prescriptions -> "prescriptions"
        is Route.PrescriptionsFor -> "rx:" + r.patientId
        Route.Reports -> "reports"
        Route.Settings -> "settings"
        Route.Notifications -> "notifications"
        Route.DiagnosticsScreen -> "diagnostics"
        Route.QrDownload -> "qr"
        Route.FirstRun -> "firstrun"
    }

    private fun routeFromKey(key: String): Route? {
        val head = key.substringBefore(':')
        val arg = key.substringAfter(':', "")
        return when (head) {
            "home" -> Route.Home
            "bookings" -> Route.Bookings
            "patients" -> Route.Patients
            "accounts" -> Route.Accounts
            "accounts-today" -> Route.AccountsToday
            "payments" -> Route.Payments
            "invoices" -> Route.Invoices
            "finance" -> Route.Finance
            "expenses" -> Route.Expenses
            "supplies" -> Route.Supplies
            "prescriptions" -> Route.Prescriptions
            "reports" -> Route.Reports
            "settings" -> Route.Settings
            "notifications" -> Route.Notifications
            "diagnostics" -> Route.DiagnosticsScreen
            "qr" -> Route.QrDownload
            "firstrun" -> Route.FirstRun
            "patient" -> arg.takeIf { it.isNotBlank() }?.let { Route.PatientFile(it) }
            "rx" -> arg.takeIf { it.isNotBlank() }?.let { Route.PrescriptionsFor(it) }
            else -> null
        }
    }

    private fun saveRoute(r: Route) {
        // الحساب جزء من القيمة: مسار محفوظ لحساب مايتفتحش لحساب تاني على نفس الجهاز.
        val uid = session.uid ?: return
        prefs()?.edit()?.putString("last_route", uid + "|" + routeKey(r))?.apply()
    }

    /**
     * إعادة فتح آخر شاشة — بتتنادى مرة واحدة بعد ما الهوية تطلع `Ready`.
     *
     * بتسيب المسار لو حاجة تانية اختارته: التطبيق اللي اتفتح من إشعار وصل هنا
     * والمسار متسجّل بالفعل، والإشعار بيكسب — مش الشاشة اللي كان سايبها امبارح.
     *
     * وبتمشي على [open]، و`open` نفسه بيحوّل لـ`pendingAfterUnlock` والتطبيق مقفول —
     * يعني القفل بيفتح الأول وبعدين الشاشة بترجع. مفيش طريق حوالين القفل.
     *
     * والصلاحية بتتقاس قبل الفتح: شاشة اتفتحت بحساب مالوش مفتاحها بترجع للرئيسية
     * بدل ما تفتح على «مش مسموح».
     *
     * `internal` مش `private` عشان `RouteMemoryTest` يقيس القرار ده من غير جهاز —
     * نفس اللي اتعمل في `moreScreenRoutes`.
     */
    internal fun restoreRoute() {
        if (route != Route.Home) return
        val saved = prefs()?.getString("last_route", null) ?: return
        // **حارس دورة الموت** (١/١): الدكتور كان التطبيق بيفتح على «المدفوعات»،
        // والشاشة دي كانت بتوقف التطبيق قبل أول فريم — فكل فتحة كانت بتموت في
        // نفس المكان، والتطبيق بقى **مش قابل للاستخدام خالص** لحد ما يمسح البيانات.
        //
        // العلامة `route_pending` بتتكتب مع كل تنقلة وبتتمسح لما التطبيق يستقر
        // (شوف `markRouteSettled`). لو لقيناها **موجودة** وقت الفتح، معناها إن
        // الفتحة اللي فاتت ماتت وهي على الشاشة دي → بنفتح على الرئيسية بدل ما
        // نكرّر نفس الموت. الشاشة نفسها لسه متاحة من «المزيد» — اللي بيتغيّر هو
        // إن التطبيق مايقفلش نهائي على شاشة واحدة.
        val pending = prefs()?.getString("route_pending", null)
        if (pending != null && pending == saved) {
            prefs()?.edit()?.remove("route_pending")?.remove("last_route")?.apply()
            return
        }
        val owner = saved.substringBefore('|')
        val key = saved.substringAfter('|', "")
        if (owner != session.uid) {
            prefs()?.edit()?.remove("last_route")?.apply()
            return
        }
        val target = routeFromKey(key) ?: return
        val perm = target.perm
        if (perm != null && !identity.can(perm)) {
            prefs()?.edit()?.remove("last_route")?.apply()
            return
        }
        open(target)
    }

    /**
     * التطبيق استقر على الشاشة دي — امسح علامة الحارس.
     *
     * بيتنادى من `MainActivity.onStop` (٢/١)، مش بعد تأخير من التنقل: التعليق
     * (ANR) مش بيوصل لـ`onStop`، فعلامة الشاشة اللي علّقت بتفضل — وده اللي بيخلّي
     * الحارس يفرّق بين «شاشة عاشت» و«شاشة وقعت».
     */
    fun markRouteSettled() {
        prefs()?.edit()?.remove("route_pending")?.apply()
    }

    /** المريض اللي الروشتات مفتوحة عليه — `null` يعني الشاشة بتعرض الكل. */
    var rxPatient by mutableStateOf<String?>(null)


    /**
     * عدد السجلات اللي تاريخها مش مفهوم في آخر تحميل. بيتحدّث لما التحميل يخلص —
     * المرآة قايمة عادية مش observable، فالشريط لازم يقرا حالة Compose تتغيّر.
     */
    var badDates by mutableStateOf(0)

    /**
     * عدد السجلات اللي محفوظة على الجهاز ولسه ماطلعتش للسحابة، للحساب اللي فاتح دلوقتي.
     *
     * الطابور نفسه في `Outbox` (مش observable)، فالرقم بيتحسب هنا ويتخزّن في حالة
     * Compose عشان الشريط يعيد الرسم. بيتحدّث مع كل كتابة (`bumpRevision`) ومع كل
     * تغيير في الطابور (`Outbox.onChange`) — الأول بيغطي اللي بيسجّل، والتاني بيغطي
     * اللحظة اللي الطابور فيها بيطلع للسحابة.
     */
    var pendingQueue by mutableStateOf(0)
        private set

    /** يحسب العدّاد من الطابور. حساب واحد في مكان واحد — الشريط مابيعدّش بنفسه. */
    fun refreshQueue() {
        pendingQueue = session.uid?.let { Outbox.pendingCount(it) } ?: 0
    }

    /**
     * آخر قراية من السحابة فشلت.
     *
     * ليه في الحالة مش في المستودع: قايمة فاضية من المستودع معناها حاجتين مختلفتين —
     * «مفيش مرضى» و«مش قادر أقرا». المستودع عنده `lastError` بس مش observable، والشاشة
     * محتاجة تقراها في Compose. البحث في الهيدر بيكتب سطر بالعربي بدل ما يفضل فاضي.
     */
    var readFailed by mutableStateOf(false)

    /**
     * أول قراية من السحابة خلصت بنجاح.
     *
     * قبلها الليستة فاضية لأنها لسه ماجتش — مش لأن مفيش. التطبيق بقى بيرجع لملف
     * المريض اللي كان مفتوح بعد إعادة الفتح، والقراية بتخلص بعده؛ من غير العلم ده
     * الشاشة كانت بتقول «المريض مش موجود» على مريض موجود.
     */
    var loadedOnce by mutableStateOf(false)
        private set

    /** تسجيل نتيجة قراية: الهيدر بيفرّق بيها بين «مفيش» و«مش قادر أقرا». */
    fun noteRead(ok: Boolean) { readFailed = !ok; if (ok) loadedOnce = true }

    fun bumpRevision() {
        revision++
        badDates = repo.unreadableDates()
        // كل كتابة بتعدّل الطابور، والعدّاد لازم يتحرّك معاها في نفس اللحظة.
        refreshQueue()
    }

    /**
     * التحويل التلقائي: الحجز اللي فضل «محجوز» ومحدش علّمه بيتحوّل للنهاردة، زي الصفحة
     * بالحرف (`app.js:1792-1838`).
     *
     * من غير غياب ومن غير فلوس: مفيش `missedCount` بيزيد هنا، ومفيش زيارة ومفيش دفعة.
     * والكتابة **patch** للحقول الخمسة بس، مش المستند كله — التحويل بيلف كل يوم لوحده،
     * والكتابة الكاملة كانت بتمسح أي دفعة مسجّلة على نفس الحجز.
     *
     * **المتابعات مالهاش ترحيل** (قراره 28/12): ميعادها الجاي بيحدده بإيده، واللي فات
     * يومها بيفضل في القايمة «متأخرة» لحد ما يحدد ميعاد أو يشيلها.
     *
     * بيرجّع عدد اللي اتحوّل فعلًا (اللي السحابة رفضته مش بيتحسب).
     */
    fun rolloverNow(): Int {
        if (!identity.can("book")) return 0
        // **الترحيل من السيرفر** (١/١): الشاشة مابتحسبش «النهاردة» من ساعة التليفون.
        // سكريبت السيرفر بينقل بتاريخه هو، والعميل بيقرا اللي اتكتب. من غير الحارس ده
        // كان كل جهاز هيرحّل لوحده تاني جنب السيرفر — وهو نفس السبب اللي فتح البند.
        if (repo.clinicRolloverOnServer()) return 0
        val now = java.time.Instant.now()
        val today = java.time.LocalDate.now()
        val roll = com.drbadr.myclinic.core.rolloverDue(repo.bookings(), repo.followUps(), today, now)
        if (roll.isEmpty) {
            // مفيش حاجة فايتة النهاردة: الـWorker مالهوش شغل، والعلامة بتوفر عليه قراية
            // العيادة كلها عشان يتأكد من نفس الحاجة.
            appContext?.let { com.drbadr.myclinic.core.RolloverSchedule.markDone(it, today.toString()) }
            return 0
        }
        // الشغل الخلفي ممكن يكون مسك نفس الحدث في نفس الثانية — سطر واحد، إشعار واحد.
        val moved = if (com.drbadr.myclinic.core.RolloverOnce.begin(roll)) {
            com.drbadr.myclinic.core.applyRollover(repo, roll)
        } else com.drbadr.myclinic.core.Rollover()
        // الإشعار اللي الدكتور طلبه ٢٠/١٢ (وكان كود ميت: `RolloverNotify.show` مالهاش
        // نداء في التطبيق كله). بيتنادى هنا مرة واحدة بعد ما الكتابة تنجح، عشان
        // «المواعيد اتحوّلت» مايتقالش قبل ما تتحوّل فعلاً.
        // المفتاح الثابت جوه [RolloverNotify] بيخليها إشعار واحد بيحل محل نفسه بدل
        // ما الشريط يتملي كل ما التطبيق يتفتح.
        appContext?.let { com.drbadr.myclinic.core.RolloverNotify.show(it, moved) }
        // العلامة بتتكتب بس لو كله اتحوّل: اللي السحابة رفضته لسه فايت، والـWorker
        // لازم تبقى له فرصة تانية النهاردة.
        if (moved.count == roll.count) {
            appContext?.let { com.drbadr.myclinic.core.RolloverSchedule.markDone(it, today.toString()) }
        }
        bumpRevision()
        return moved.count
    }

    /**
     * تغيير وصل من المستمع اللحظي (EventFeed) والتطبيق مفتوح: بيتحط في المرآة على
     * طول.
     *
     * ده اللي بيخلي الشاشة تتغيّر وهي قدامه. قبل كده كان المستمع بيسجل إشعار وخلاص،
     * والمرآة مبتتغيّرش غير بقراية كاملة عند الرجوع للتطبيق — يعني الدفعة اللي
     * المساعد سجلها على الصفحة تفضل مش موجودة على التليفون، والدكتور يقرا رصيد قديم.
     * التكلفة مستند واحد لكل تغيير (المستمع نفسه هو اللي قراه).
     */
    fun onLiveChange(name: String, change: com.google.firebase.firestore.DocumentChange) {
        val r = repo as? FirestoreRepo ?: return
        when (change.type) {
            com.google.firebase.firestore.DocumentChange.Type.REMOVED ->
                r.removeLiveDoc(name, change.document.id)
            else -> r.applyLiveDoc(name, change.document)
        }
        bumpRevision()
    }

    /**
     * البداية: الهوية من مستندين بس، ومفيش بوابة تقدر توقفها.
     * لو القراءة فشلت، بنعيد المحاولة في الخلفية والشاشة بتفضل قابلة للاستخدام.
     */
    fun start() {
        if (demo) {
            identity = resolveIdentity()
            (identity as? IdentityState.Ready)?.let {
                session.signIn(it.uid)
                bindScrollOwner()
            }
            return
        }
        // النسخة الحقيقية: الهوية مش معروفة لحد ما نسأل السحابة. مفيش صلاحية من الفاضي.
        identity = when (val a = AuthGate.current()) {
            is CloudAuth.SignedIn -> IdentityState.Unknown     // restoreSession بتقراها
            CloudAuth.SignedOut -> IdentityState.SignedOut
            CloudAuth.NotConfigured -> IdentityState.Failed("إعدادات السحابة مش موجودة في النسخة دي")
            is CloudAuth.Failed -> IdentityState.Failed(a.cause)
        }
    }

    /** أول إشارة من فايربيز عن حالة الدخول، وبعد ٦ ثواني بنمشي باللي عندنا. */
    private suspend fun awaitSignedIn(): CloudAuth = try {
        withTimeoutOrNull(6_000) {
            if (!Cloud.isReady()) return@withTimeoutOrNull CloudAuth.NotConfigured
            suspendCancellableCoroutine<CloudAuth> { cont ->
                val fa = Cloud.auth()
                // `addAuthStateListener` بترجع `Unit` مش المستمع — `val reg = ...` كانت
                // `Unit`، والكومبايلر رفض تمريرها لـ`removeAuthStateListener`.
                val listener = object : FirebaseAuth.AuthStateListener {
                    override fun onAuthStateChanged(a: FirebaseAuth) {
                        val u = a.currentUser
                        if (cont.isActive) {
                            runCatching { fa.removeAuthStateListener(this) }
                            cont.resume(if (u == null) CloudAuth.SignedOut else CloudAuth.SignedIn(u.uid, u.email ?: ""))
                        }
                    }
                }
                fa.addAuthStateListener(listener)
                cont.invokeOnCancellation { runCatching { fa.removeAuthStateListener(listener) } }
            }
        } ?: AuthGate.current()
    } catch (t: Throwable) {
        AuthGate.current()
    }

    /** محاولة تانية واحدة للقراية، وبعدها الحالة النهائية بتوصل للشاشة. */
    private suspend fun retryIdentity(a: CloudAuth.SignedIn): IdentityState {
        delay(3_000)
        return try {
            withTimeout(20_000) { IdentityReader.load(a.uid, a.email) }
        } catch (t: Throwable) {
            IdentityState.Failed("مش قادر أقرا الصلاحيات — جرّب تاني")
        }
    }

    /** جلسة محفوظة من مرة فاتت: التوكن بيشتغل من غير ما يكتب باسورد تاني. */
    suspend fun restoreSession() {
        // **`authStateChanges` مش `currentUser`:** فايربيز بيسترجع الجلسة المحفوظة بعد
        // الإقلاع بلحظة، و`currentUser` وقتها بيرجع null → التطبيق يقول `SignedOut` غلط
        // ويطلب من اللي داخل يعيد الدخول. بنستنى أول إشارة (بمهلة) وبعدها نقرا.
        val a = awaitSignedIn()
        if (a !is CloudAuth.SignedIn) {
            identity = IdentityState.SignedOut
            return
        }
        // **مهلة على القراية:** من غيرها شبكة ميتة = `Unknown` للأبد = «بندخل…» أبدية،
        // وده أسوأ من العيب الأصلي.
        val live = try {
            kotlinx.coroutines.withTimeout(20_000) { IdentityReader.load(a.uid, a.email) }
        } catch (t: Throwable) {
            IdentityState.Failed("مش قادر أقرا الصلاحيات — جرّب تاني")
        }
        var id = live
        if (live is IdentityState.Failed) {
            // مسار خروج حقيقي: محاولة تانية بعد ٣ ثواني، وبعدها الحالة تتقال للشاشة
            // (`Failed` → شاشة الدخول مع زر «جرّب تاني») — مش سبينر أبدي.
            id = retryIdentity(a)
        }
        // `as?` مش `is`: الهارنس بيتأكد إن بوابة الجلسة كلها بتمر من `shouldStartSession`
        // ومفيش شرط `is Ready` مكتوب في المكان ده — والقراءة دي مش بوابة، دي حفظ/قراية اسم.
        val readyId = id as? IdentityState.Ready
        if (readyId != null) {
            appContext?.let { IdentityCache.save(it, readyId) }
        } else if (id is IdentityState.Failed && IdentityCache.looksLikeNetwork(id.cause)) {
            // الشبكة وقعت: بنفتح بآخر هوية معروفة بدل ما نقف بره العيادة. الرفض الحقيقي
            // (حساب مش متفعّل، أو مش عضو) مابيستخدمش الكاش — ده لازم يتقفل.
            val cached = appContext?.let { IdentityCache.load(it, a.uid) }
            if (cached != null) {
                id = cached
                diag.record(Guards.IDENTITY, "مفيش نت: فتحنا بآخر هوية محفوظة", "شغال على آخر نسخة")
            }
        }
        identity = id
        // الاسم اللي اتكتب على الجهاز قبل كده: السحابة بترجع فاضي للمساعد لأن القاعدة
        // بتمنع كتابته، فبدون السطر ده الحوار بيرجع كل فتحة.
        if (readyId != null && readyId.name.isBlank()) {
            appContext?.let { c -> IdentityCache.nameOf(c, readyId.uid) }?.let { local ->
                identity = readyId.copy(name = local)
            }
        }
        if (shouldStartSession(identity)) {
            val ready = id as IdentityState.Ready
            // **التنضيف الأول، وبعده الكتابة.** `beginAccount` بينضّف `clinic_device`
            // (`SessionWipe`)، فلو نادى بعد السطرين اللي تحت كانوا بيتكتبوا ويتمسحوا في
            // نفس اللحظة: الدور بيرجع ASSISTANT افتراضي وصلاحية الفلوس false، ومش بيرجعوا
            // غير لما `register()` ينجح وده محتاج نت وتوكن — يعني جهاز المدير كان بيفقد
            // إشعارات المدير وتذكيرات المديونيات بعد تبديل الحساب.
            // المسح فشل = مفيش جلسة تفتح على كاش حساب قديم. الشاشة بتقول السبب.
            try {
                beginAccount(ready.uid)
            } catch (t: Throwable) {
                identity = IdentityState.Failed(
                    "مش قادر أنضّف بيانات الحساب اللي قبله — اقفل التطبيق وافتحه تاني"
                )
                return
            }
            // دور الجهاز من الهوية: الإشعارات اللي للمدير بس ([NotifyGate]) بتسأل عليه،
            // ومن غير قراية زيادة ولا انتظار لتسجيل الإشعارات.
            appContext?.let { DeviceRegistry.rememberRole(it, ready.role) }
            // صلاحية الفلوس من الهوية، مش من تسجيل الإشعارات: تذكيرات ٩ بالليل
            // (مديونيات وتقارير) بتقراها، وكانت مربوطة بنجاح توكن FCM.
            appContext?.let { DeviceRegistry.rememberAccounts(it, ready.can("accounts")) }
            session.signIn(ready.uid)
            bindScrollOwner()
            if (repo !is FirestoreRepo) {
                val r = FirestoreRepo(ready.uid, canBrowsePatients = ready.can("patients"), actor = ready, appContext = appContext)
                repo = r
                r.loadAll { ok, _ -> noteRead(ok); badDates = r.unreadableDates(); rolloverNow() }
                // **مستمع واحد لمستند العيادة، مش اتنين** (١/١): كان السطر ده مكرر
                // حرفيًا — مستمع Firestore زيادة على `clinic`، يعني قراية زيادة على
                // كل تغيير وإعادة رسم كاملة. المستند بيتغيّر من الأجهزة التانية
                // (أنواع المصروفات وغيرها) فالمستمع لازم يفضل — بس واحد.
                r.watchClinic { bumpRevision() }
            }
            watchMembership()
            scheduleBackgroundWork(id.uid)
            locked = true
            // القفل اتحط، والمسار المحفوظ بيتحوّل لـ`pendingAfterUnlock` — يعني
            // الشاشة بترجع بعد الفتح، مش قبله.
            restoreRoute()
            bumpRevision()
        }
    }

    /**
     * الصلاحيات بتتغيّر وهي فاتحة.
     *
     * الدكتور ٣٠/١٢ ٠٢:٣٧: «لما بفعل للمساعد صلاحيه… مش بتشتغل غير لما يقفله ويفتحه…
     * ولو قفلتها تتلغي وهو فاتح… ممكن يشوف التقارير لو أنا عملتها وعايز أشيله».
     * [MembershipWatch] بيسمع على مستند العضوية، وهنا بنتصرف في التغيير:
     *  - الهوية بتتحدّث في الحال (فكل شاشة بتقرا `can(...)` بتتغيّر من غير إعادة فتح)،
     *  - والشاشة اللي هو واقف عليها لو مابقاش مسموح لها **بتتقفل ويرجع للرئيسية**
     *    ([mustLeave]) — البيانات اللي كانت معروضة بتتمسح مع الشاشة، مش بس الزرار بيختفي،
     *  - والحساب لو اتوقف ([IdentityState.Inactive]) بيخرج لشاشة الدخول.
     */
    fun watchMembership() {
        val now = identity
        if (now !is IdentityState.Ready) return
        val ctx = appContext ?: return
        MembershipWatch.start(now.uid, now.email) { fresh ->
            when (fresh) {
                is IdentityState.Ready -> {
                    val same = fresh.role == (identity as? IdentityState.Ready)?.role &&
                        fresh.perms == (identity as? IdentityState.Ready)?.perms
                    if (same) return@start
                    identity = fresh
                    DeviceRegistry.rememberRole(ctx, fresh.role)
                    DeviceRegistry.rememberAccounts(ctx, fresh.can("accounts"))
                    diag.record(Guards.IDENTITY, "الصلاحيات اتغيّرت", "الحساب: " + fresh.role.name)
                    if (mustLeave(fresh, route.id)) {
                        diag.record(Guards.IDENTITY, "الصلاحية اتشالت — الشاشة اتقفلت", route.title)
                        open(Route.Home)
                    }
                    bumpRevision()
                }
                else -> {
                    // الحساب اتوقف أو العضوية اتشالت: بره العيادة في الحال.
                    identity = fresh
                    MembershipWatch.stop()
                    bumpRevision()
                }
            }
        }
    }

    /**
     * **حساب مختلف على نفس الجهاز: تنضيف اللي قبله قبل ما يبدأ.**
     *
     * بينضّف بيانات الحساب ([SessionWipe.wipeAccount]) و**كاش العيادة**. الكاش تحديداً
     * مهم هنا: قراية Firestore من الكاش المحلي مابتعدّيش على قواعد السحابة، فمن غير
     * المسح كان حساب تاني يقدر يقرا مرضى ودفعات حساب قبله وهو أوفلاين.
     *
     * `suspend` عن قصد: `Cloud.wipeLocalCache` بيعمل `terminate` قبل `clearPersistence`،
     * ولازم يخلص قبل ما المستودع الجديد يبدأ يقرا.
     *
     * بترجع `true` لو نضّفت (يعني الحساب اتغيّر).
     */
    suspend fun beginAccount(uid: String): Boolean {
        val c = appContext ?: return false
        val previous = SessionWipe.lastAccount(c)
        if (!SessionWipe.onSessionStart(c, uid)) return false
        diag.record(Guards.IDENTITY, "حساب تاني دخل على الجهاز", "اتمسح كاش الحساب اللي قبله")
        // **المسح بيتأكد قبل أي حاجة تانية (٢/١ ٢٠٢٧):** `clearPersistence()` بتفشل لو
        // أي حد لمس المثيل الجديد قبلها، وكان الفشل بيتاكل في `runCatching` والحساب
        // بيفتح على كاش الحساب اللي قبله — مرضى ودفعات. دلوقتي الفشل بيطلع فوق،
        // والحساب مايتفتحش، والماركر بيرجع لصاحبه عشان المحاولة الجاية تمسح تاني.
        try {
            com.drbadr.myclinic.core.Cloud.wipeLocalCache()
        } catch (t: Throwable) {
            SessionWipe.rememberAccount(c, previous)
            diag.record(Guards.IDENTITY, "كاش الحساب اللي قبله ممسحش", "الحساب ماتفتحش — " + (t.message ?: ""))
            throw t
        }
        (repo as? FirestoreRepo)?.reset()
        repo = DemoRepo(canBrowsePatients = true)
        return true
    }

    /** بعد دخول ناجح: الجلسة، والمستودع الحقيقي، والقراءات اللي الشاشة الأولى محتاجاها. */
    fun onSignedIn(id: IdentityState) {
        identity = id
        if (!shouldStartSession(id)) return
        val ready = id as IdentityState.Ready
        appContext?.let { DeviceRegistry.rememberRole(it, ready.role) }
        // نفس السبب اللي فوق: الفلاج بيتكتب من الهوية قبل أي شبكة إشعارات.
        appContext?.let { DeviceRegistry.rememberAccounts(it, ready.can("accounts")) }
        session.signIn(ready.uid)
        bindScrollOwner()
        val r = FirestoreRepo(ready.uid, canBrowsePatients = ready.can("patients"), actor = ready, appContext = appContext)
        repo = r
        r.loadAll { ok, _ -> noteRead(ok); badDates = r.unreadableDates(); rolloverNow() }
        // بقى فيه حساب مفعّل: دلوقتي بس يبقى فيه حاجة تتزامن وتتنسخ وتتفكّر.
        scheduleBackgroundWork(ready.uid)
        locked = true
        route = Route.Home
        bumpRevision()
    }

    /**
     * الشغل اللي بيشتغل والتطبيق مقفول — بيتجدول بعد ما الهوية تطلع `Ready` بس،
     * مش بعد ما الجلسة تبقى موجودة: عضوية موقوفة معناها مفيش قراية ولا رفع.
     */
    /**
     * رجوع التطبيق للمقدمة: المستمع اللحظي بيرجع، وبرضه بعد `Ready` بس.
     * `MainActivity` بتناديها من `onResume` وهي مش عارفة حاجة عن الصلاحيات.
     */
    fun resumeEventFeed() {
        val ctx = appContext ?: return
        if (!shouldStartSession(identity)) return
        val ready = identity as IdentityState.Ready
        EventFeed.start(ctx, ready.uid)
        // الخدمة الدايمة: بتخلّي العملية عايشة فالليسنر مابيقطعش. الدكتور وافق على
        // الإشعار الدايم بنصه، وأندرويد ١٥ بيحدّها ٦ ساعات لكل ٢٤ — والعدّاد بيرجع
        // كل مرة التطبيق يرجع للمقدمة.
        ClinicLiveService.start(ctx)
    }

    private fun scheduleBackgroundWork(uid: String) {
        val ctx = appContext ?: return
        SyncSchedule.ensure(ctx)
        ReminderSchedule.ensure(ctx)
        // الترحيل من غير ما التطبيق يتفتح: صحوة كل ساعة، بتحرسها علامة اليوم
        // فمابتعملش قراية كاملة غير مرة واحدة في اليوم.
        com.drbadr.myclinic.core.RolloverSchedule.ensure(ctx)
        BackupSchedule.ensure(ctx)
        // **درايف بيتجدد مع أول فتحة تطبيق** (١/١): التوكن ساعة، والتجديد كان
        // بيتنادى من شاشة النسخ الاحتياطي بس — والدكتور مابيفتحهاش، فالباكب كل
        // ١٢ ساعة كان بيلاقي توكن منتهي ويقول «درايف مش متوصل». النداء رخيص:
        // بيرجع فوراً لو فيه توكن صالح أو مفيش موافقة أصلاً.
        appScope.launch {
            runCatching { com.drbadr.myclinic.core.DriveAuth.renew(ctx) }
                .onFailure { diag.record("DRIVE", "تجديد درايف عند فتح التطبيق فشل", it.message.orEmpty()) }
        }
        // صحوة محلية من غير شرط شبكة: بتقول إن فيه شغل مستني حتى والتطبيق مقفول
        // والنت واقف. باقي الشغل كله بشرط `CONNECTED`، يعني في الحالة دي مفيش حاجة
        // بتشتغل والإشعار مايجيش غير لما يفتح التطبيق.
        QueueWatch.ensure(ctx)
        // فحص الأعطال كل نص ساعة: بيقول لما السحابة مابقاش حد بيقراها، أو الباكب
        // مابقاش بينجح، أو فيه خطأ مااتقالش — الحاجات اللي مالهاش مسار فشل بيبلّغ.
        HealthSchedule.ensure(ctx)
        // فحص نص ساعة على بيانات السحابة: زيارة من غير دفع، وسعر خدمة اتغيّر.
        // على جهاز المدير بس، وبيشتغل والتطبيق مقفول.
        SweepSchedule.ensure(ctx)
        // بعد الدخول: طابور الحساب اللي داخل بيتجدول لوحده. من غير السطر ده، شغل
        // اتحفظ والسحابة مقفولة (أو مساعد خرج) بيفضل واقف لحد أول كتابة جديدة —
        // `SyncWorker` الدوري مابيلمسش `Outbox` خالص.
        //
        // الحارس على الحساب اللي داخل بس: مفيش لفة فاضية كل دخول، ومفيش جدولة
        // لطابور حساب تاني على الجهاز. و`Outbox.schedule()` هي **نفس** الدالة اللي
        // فيها فحص قفل الحصة، فالدخول وقت القفل مابيبعتش حاجة.
        if (Outbox.pendingCount(uid) > 0) Outbox.schedule()
        // المستمع اللحظي كمان: `DeviceRegistry` بقى بيسجّل الجهاز بس، والبدء هنا
        // عشان مايبدأش من جلسة من غير عضوية.
        EventFeed.start(ctx, uid)
        // **والخدمة الدايمة معاه** (١/١): قبل كده كانت بتتشغّل من `resumeEventFeed`
        // بس، ودي محروسة بـ`shouldStartSession(identity)`. وعند الإقلاع بجلسة محفوظة
        // الهوية بتبقى `Unknown` وقت الـ`onResume`، فالجلسة كلها كانت بتمشي بمستمع
        // **من غير خدمة تحميه**: أول ما الشاشة تقفل، النظام يقتل العملية، والمستمع
        // يموت، والإشعارات ترجع للمؤقت كل دقيقة — وده بالحرف «كان لحظي وبقى لأ».
        ClinicLiveService.start(ctx)
    }

    fun resolveIdentity(): IdentityState {
        // في النسخة التجريبية: الدكتور الحقيقي بمعرّفه الحقيقي، وبيانات مخترعة.
        // قيم نسخة العرض بس (resolveIdentity مابتتنادى غير جوه if (demo)).
        // كانت أقواس مكانها فاضي، وبتظهر حرفياً في الإعدادات ← «مين داخل» في كل
        // صورة بنبعتها. القيمة دي مقروءة وواضح إنها تجريبية.
        val ownerUid = "demo-owner"
        val clinic = ClinicDoc(ownerUid)
        val member = Membership(
            uid = ownerUid,
            email = "doctor@clinic.demo",
            role = Role.ADMIN,
            active = true,
            perms = emptyMap(),
            // الهيدر بيكتب الاسم ده. القيمة دي هي اللي كانت مكتوبة في الكود قبل كده،
            // ومكانها الصح هنا — في حساب العرض، مش في رسم الهيدر.
            name = "د. محمود"
        )
        return Identity.resolve(clinic, member)
    }

    /** أي انتقال بين الشاشات بيمر من هنا. القفل بيطلب فتح ويفتح الشاشة، مش بيرفض. */
    fun open(target: Route) {
        // القفل مش بيرفض: بيسجّل الشاشة المطلوبة ويرجع لها بعد الفتح.
        if (locked) {
            moreOpen = false
            pendingAfterUnlock = target
            return
        }
        moreOpen = false
        // فلتر الروشتات بيتحدد من المسار، ويتشال مع أي انتقال تاني — وإلا الشاشة تفضل
        // مقيّدة بمريض قديم من غير ما حد يطلب.
        rxPatient = (target as? Route.PrescriptionsFor)?.patientId
        // الشاشة اللي هو فيها دلوقتي بتتحفظ قبل ما يفتح تفاصيل (ملف مريض، روشتاته).
        // نفس الشاشة مش بتتحفظ مرتين ورا بعض.
        if (isDetail(target) && route != target) {
            if (trail.lastOrNull() != route) trail.add(route)
            // سقف: مسار طويل بلا نهاية مش مستخدم، والذاكرة أولى.
            while (trail.size > 20) trail.removeAt(0)
        }
        route = target
        lastGood = LastGoodState(session.uid, target.id)
        saveRoute(target)
        // علامة «فاتح على الشاشة دي» — الحارس بيقراها في الفتحة الجاية.
        prefs()?.edit()?.putString("route_pending", "${session.uid}|${target.id}")?.apply()
    }

    /**
     * مفتاح الرجوع: بيقفل اللي فوق الأول، وبعدين بيرجع للشاشة اللي كان فيها،
     * وبعدين للرئيسية، وبعدين يسيب النظام يقفل التطبيق.
     *
     * بيرجع `false` لما يبقى مفيش حاجة يرجع لها — ساعتها النظام يعمل اللي بيعمله
     * أي تطبيق، مش إحنا نقفله بدل ما نرجع.
     */
    fun back(): Boolean {
        if (moreOpen) { moreOpen = false; return true }
        val previous = trail.removeLastOrNull()
        if (previous != null) {
            rxPatient = (previous as? Route.PrescriptionsFor)?.patientId
            route = previous
            lastGood = LastGoodState(session.uid, previous.id)
            saveRoute(previous)
            return true
        }
        // مش شاشة تفاصيل: الرجوع من أي تاب بيروح للرئيسية، ومن الرئيسية بيقفل.
        if (route != Route.Home) {
            rxPatient = null
            route = Route.Home
            lastGood = LastGoodState(session.uid, Route.Home.id)
            saveRoute(Route.Home)
            return true
        }
        return false
    }

    fun onUnlocked() {
        locked = false
        val next = pendingAfterUnlock
        pendingAfterUnlock = null
        if (next != null) open(next)
    }

    /**
     * القفل من جوه التطبيق.
     *
     * **الشاشة اللي هو واقف عليها بتتحفظ وترجع بعد الفتح** (طلب الدكتور ٢٢–٢٣/١٢:
     * «يفتح على نفس الشاشة وآخر مكان كان واقف فيه»). قبل كده كان بيحط `locked = true`
     * وبس، فبعد الفتح كان بيرجع للرئيسية، وشاشة القفل كانت بتقول «هيفتح على: الرئيسية»
     * حتى وهو واقف على المرضى — الاتنين كانوا بيقولوا حاجة والتطبيق بيعمل حاجة تانية.
     *
     * موضع الـscroll مش محتاج حفظ هنا: الشاشة مابتتقفلش، والـ`ScrollMemory` بترجّع
     * الإزاحة بنفس المفتاح لما الشاشة تترسم تاني.
     */
    fun lockNow() {
        pendingAfterUnlock = route
        locked = true
    }

    /**
     * بوابة «انقل للتطبيق الجديد» مفتوحة؟
     *
     * الشاشة بترسم بدل التطبيق كله ([MyClinicApp])، والشغل بيتوقّف وقت الفتح مش
     * وقت الرسم: `openMigrateGate` بتجمّد الأول، فاللي بيوصل للشاشة بيقيس تطبيقًا
     * واقف فعلاً.
     */
    var migrateGate by mutableStateOf(false)
        private set

    /**
     * فتح البوابة: التجميد الأول (خدمة ومهام مجدولة)، **والطابور بيفضل شغال**.
     *
     * مفيش شرط على `identity` هنا: الشاشة نفسها أول فحص فيها هو «الحساب الصح»،
     * ولو مفيش حساب بتقولها حمرا بسببها بدل ما البوابة تختفي في صمت.
     */
    fun openMigrateGate() {
        if (migrateGate) return
        migrateGate = true
        appContext?.let { c ->
            runCatching { com.drbadr.myclinic.core.MigrateFreeze.engage(c) }
                .onFailure { diag.record(Guards.DATA, "بوابة النقل: التجميد فشل", it.message.orEmpty()) }
        }
    }

    /**
     * رجوع من البوابة: الشغل يرجع زي ما كان.
     *
     * **مفيش مسح كاش ولا خروج من الحساب في أي مسار هنا** (قاعدة الشاشة): الخروج
     * بيمسح بيانات الحساب، والمسح هو اللي البوابة موجودة تمنعه.
     */
    fun closeMigrateGate() {
        if (!migrateGate) return
        migrateGate = false
        val uid = session.uid
        appContext?.let { c ->
            runCatching { com.drbadr.myclinic.core.MigrateFreeze.release(c, uid) }
                .onFailure { diag.record(Guards.DATA, "بوابة النقل: رجوع الشغل فشل", it.message.orEmpty()) }
        }
    }

    fun signOut() {
        // **توكن الإشعارات بيمشي مع الخروج** (SPEC 12.6، وطلب ٢/١): توكن حي بعد
        // الخروج معناه «حجز جديد» بيظهر للي ماسك الموبايل بعده. `releaseDevice`
        // بتعمل `launch` وبترجع، فمفيش شبكة على خيط الواجهة.
        appContext?.let { c -> runCatching { com.drbadr.myclinic.core.DeviceRegistry.releaseDevice(c) } }
        // مفيش حساب: مفيش مزامنة ولا باكب ولا تذكيرات على الفاضي.
        appContext?.let { c ->
            // الخروج مابيوقفش على WorkManager: لو الجدولة مش متظبطة (أو
            // الاختبار شغال من غيرها) الاستثناء ده كان بيوقف signOut كله
            // — SettingsLogicTest.signOutClearsSessionAndIdentity كانت بتقع
            // بـIllegalStateException عند السطر ده بالظبط.
            runCatching { SyncSchedule.cancel(c) }
                .onFailure { diag.record(Guards.LOCK, "signOut: إلغاء المزامنة فشل", it.message.orEmpty()) }
            runCatching { ReminderSchedule.cancel(c) }
                .onFailure { diag.record(Guards.LOCK, "signOut: إلغاء التذكيرات فشل", it.message.orEmpty()) }
            runCatching { com.drbadr.myclinic.core.RolloverSchedule.cancel(c) }
                .onFailure { diag.record(Guards.LOCK, "signOut: إلغاء الترحيل فشل", it.message.orEmpty()) }
            // **تنضيف اللي بيسرّب من الجهاز** (مراجعة أمان ١/١): توكن درايف، كاش الهوية،
            // ونصوص فيها أسماء مرضى ومبالغ (`clinic_payment_conflicts`،
            // `clinic_reminder_fallback`، `clinic_alerts`). التفاصيل في [SessionWipe].
            //
            // **وكاش العيادة (Firestore) مابيتلمسش هنا بالقصد:** الدكتور بيخرج ويدخل
            // بنفس الحساب وبيكمّل شغل من غير نت، والكاش بيتنضّف لما **حساب تاني** يدخل
            // (`SessionWipe.onSessionStart`)، أو لما هو يدوس «امسح البيانات من الجهاز ده».
            // قبل كده كان بيتنضّف مع كل خروج (جرد الخصوصية ١/١) — القرار اتغيّر ١/١
            // ١٦:٣٥: بيانات العيادة تفضل ما دام نفس الحساب هو اللي بيرجع.
            runCatching { SessionWipe.wipeAccount(c) }
            runCatching { BackupSchedule.cancel(c) }
                .onFailure { diag.record(Guards.LOCK, "signOut: إلغاء النسخ الاحتياطي فشل", it.message.orEmpty()) }
        }
        session.reset()
        // الخروج بيقفل البصمة كمان: الحساب اللي بعده يدخل باسوره مرة (SPEC 239).
        BioArm.disarm(appContext)
        diag.clear()
        // **وسجل التنبيهات كمان.** نصوص التنبيهات المالية بتتخزن على الجهاز عشان
        // ماتتكررش، فحساب بيدخل بعد الخروج كان يقرا مبالغ مش من حقه (مراجعة ٢٩/١٢).
        appContext?.let { c -> runCatching { com.drbadr.myclinic.core.NotifyGate.clearAll(c) } }
        // **والمستمعين كمان.** `EventFeed` و`MembershipWatch` و`AuditFeed` كانوا بيتقفلوا
        // على مسارات تانية (الخدمة الأمامية، تغيير الجهاز، المقدمة) — **مش على الخروج**.
        // يعني حساب بيخرج والمستمعين لسه شغالين: مستندات العيادة بتفضل توصل للتطبيق
        // بعد ما حد خرج، وده عكس بند «البيانات بعد الخروج» اللي اتقفل في المراجعة.
        // القفل هنا مش في الواجهة، لأن الخروج بيتنادى من أكتر من مكان.
        runCatching { EventFeed.stop() }
            .onFailure { diag.record(Guards.LOCK, "signOut: إيقاف الأحداث فشل", it.message.orEmpty()) }
        runCatching { com.drbadr.myclinic.core.MembershipWatch.stop() }
            .onFailure { diag.record(Guards.LOCK, "signOut: إيقاف العضوية فشل", it.message.orEmpty()) }
        runCatching { com.drbadr.myclinic.core.AuditFeed.stop() }
            .onFailure { diag.record(Guards.LOCK, "signOut: إيقاف سجل الأحداث فشل", it.message.orEmpty()) }
        // المرآة والطابور بيتفضّوا: حساب خارج مابيسيبش كتاباته ولا بياناته لحساب تاني.
        (repo as? FirestoreRepo)?.reset()
        Outbox.parkForSignOut()
        repo = DemoRepo(canBrowsePatients = true)
        identity = IdentityState.SignedOut
        route = Route.Home
        // حساب خارج مابيسيبش مسار رجوع لحساب تاني.
        trail.clear()
        prefs()?.edit()?.remove("last_route")?.apply()
        // إزاحات الشاشات كمان: حساب خارج مابيسيبش مكان تمرير لحساب تاني.
        ScrollMemory.clear()
        locked = false
    }

    // **آخر عضو في الكلاس، ومقصود.** الـ`init` بيتنفّذ بترتيب ظهوره بين الحقول، فده
    // بيشتغل بعد ما كل `mutableStateOf` فوقه اتعمل ، أول لحظة يبقى فيها نداء المستمع
    // اللحظي على `bumpRevision` آمن. أي حقل جديد لازم يتكتب **قبل** السطر ده.
    init {
        val pending = synchronized(liveBumpLock) {
            constructed = true
            liveBumpPending.also { liveBumpPending = false }
        }
        if (pending) bumpRevision()
    }
}

/**
 * غلاف كل شاشة: استثناء في البناء ممنوع يخلي شاشة فاضية.
 * محاولة تانية تلقائية، وبعدها رسالة فيها السبب وطريق للخروج.
 */
@Composable
fun ScreenHost(name: String, state: AppState, content: @Composable () -> Unit) {
    // Compose مابيسمحش بـ try/catch حوالين composables، فالأخطاء بتتلقط في طبقة البيانات
    // وكل شاشة بتعرض حالتها: تحميل / فاضي بسبب / جاهز. الشاشة الفاضية ممنوعة.
    content()
}

/** شاشة فشلت: السبب + طريق للخروج. بتستخدمها الشاشات لما البيانات نفسها تفشل. */
@Composable
fun ScreenError(name: String, cause: String, state: AppState) {
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(8.dp))
                Text("حصل خطأ في الشاشة دي", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            Text("السبب: $cause", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Row {
                Button(onClick = { state.open(Route.Home) }) { Text("ارجع للرئيسية") }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = {
                    state.diag.record(Guards.SCREEN, "المستخدم بعت سجل الشاشة $name", "اتفتح سجل الأخطاء")
                    state.open(Route.DiagnosticsScreen)
                }) { Text("ابعت السجل") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyClinicApp(state: AppState, systemDark: Boolean = isSystemInDarkTheme()) {
    // «حسب النظام» بياخد قيمة الموبايل من هنا كل رسم: لما الوضع يتغيّر والتطبيق مفتوح،
    // الـComposition بتتبني تاني واللوحة بتتغيّر معاها — مش محتاج يقفله ويفتحه.
    val dark = state.darkFor(systemDark)
    SideEffect { state.systemDark = systemDark }
    // **ملخص الفلوس مرة واحدة لكل تغيير، بره الـmain thread** (٢/١): الرئيسية والحسابات
    // والمدفوعات كانوا بيلفّوا على كل تاريخ العيادة أربع مرات جوه الرسمة قبل أول فريم.
    val moneyToday = rememberToday()
    LaunchedEffect(state.revision, state.repo) { state.loadMoneySummary(moneyToday) }
    // أيقونات شريط الحالة والتنقل تتبع الوضع (نهار = غامقة، ليل = فاتحة) وبتتحدّث
    // مع تغييره والتطبيق مفتوح — على أندرويد 15 دي الحاجة الوحيدة اللي بتحدد إذا
    // كان الشريط مقروء، لأن ألوانه بقت متجاهلة.
    // ولون الشريط من اللوحة كمان، فبيتغيّر مع الوضع زي باقي الشاشة.
    // اللوحة بتتحسب هنا صريحة، مش من `LocalPalette.current`: السطر ده والـBox اللي
    // تحت بيترسموا **برّه** `MyClinicTheme` (المزوّد جوه)، فـ`LocalPalette.current`
    // هنا لسه على قيمته الافتراضية = اللوحة النهارية. النتيجة كانت شريط حالة
    // `#F5F6F8` فوق تطبيق `#0C171D` في الوضع الليلي (صورة الدكتور ٢٩/١٢، مقيسة:
    // صفوف ٠-١٢٠ = 245,246,248 وصف ١٣٠ = 12,23,29). نفس التعبير اللي الثيم بيستخدمه.
    val rootPalette = if (dark) DarkPalette else LightPalette
    SystemBarIcons(dark, background = rootPalette.bg)
    // «تقليل الحركة» (SPEC 2.7): لو الحركة مقفولة على الجهاز — خيارات المطوّر أو
    // إعدادات إمكانية الوصول — كل حاجة فورية. بتتقري كل مرة التطبيق يرجع للشاشة،
    // لأن الإعداد بيتغيّر والتطبيق شغال.
    // الإعداد من `state` (٢/١): بقى مفتاح في الإعدادات، مش حالة النظام بس.
    val motionOn = state.motionOn
    // حاوية واحدة فوق التطبيق كله: اللقطة القديمة بتترسم فوقه طول حركة تبديل الوضع.
    val themeReveal = androidx.compose.runtime.remember { ThemeRevealState() }
    // **الشريط اللي فوق بلون التطبيق، من غير ما نعتمد على النافذة.** الدكتور بعت
    // سكرين شوت ٢٩/١٢: شريط الحالة أبيض والتطبيق غامق. التطبيق edge-to-edge، فالشريط
    // بيبان منه اللي *ورا* المحتوى — وخلفية النافذة لوحدها مش كفاية على كل الأجهزة.
    // الصندوق ده بيغطي الشاشة كلها بلون اللوحة، فمهما كانت خلفية النافذة، اللي تحت
    // الساعة والأيقونات هو لون التطبيق.
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxSize().background(rootPalette.bg)
    ) {
    // «تقليل الحركة» بيوصل للحوارات من هنا كمان: الحوار بيترسم في نافذة تانية بس
    // الـCompositionLocal بيعدي معاه، فمفيش حوار بيقرا الإعداد بنفسه.
    // اللقطة اللي الزجاج بيضبّبها: شجرة الـView بتاعت التطبيق، مش الشاشة (Frost.kt).
    // بتتزوّد من هنا عشان الحوارات — اللي بتفتح في نافذة لوحدها — تلاقي نفس اللقطة
    // وتضبّب الليسته اللي وراها، مش محتوى الحوار نفسه.
    val frostRoot = androidx.compose.ui.platform.LocalView.current
    val frost = androidx.compose.runtime.remember(frostRoot) { FrostCapture(frostRoot) }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalThemeReveal provides themeReveal,
        LocalMotionOn provides motionOn,
        LocalFrost provides frost
    ) {
    // **الاتنين مع بعض**: الثيم بيتقرا من الحالة (`skin`)، وحوار التحديث بيفضل جوّه الثيم.
    MyClinicTheme(dark = dark, skin = state.skin) {
        // تحديث من جوّه التطبيق: حوار واحد، للدكتور والمساعد، مش مربوط بصلاحية.
        // بيقرا `download/app-version.json` عند الإقلاع وعند كل رجوع للمقدمة.
        com.drbadr.myclinic.ui.AppUpdateHost()
        // جسر الحزمة الجديدة (`com.drbadr.myclinic.app`): بانر مرة واحدة، مسار منفصل
        // تمامًا عن حوار التحديث — ده بينقل المستخدم لتطبيق تاني مركّب جنب القديم.
        com.drbadr.myclinic.ui.MigrationBannerHost()
        // التوست العائم (ui/FloatToast.kt): الرسائل القصيرة بتطلع جوه التطبيق بثيمه،
        // مش توست النظام اللي بيطلع تحت خالص ومابيتبعش ألوان التطبيق ولا خطه.
        // والتطبيق مقفول = مفيش توست على الشاشة خالص.
        FloatToastHost(locked = state.locked)
        // حالة الشبكة: مستمع واحد للتطبيق كله، والشريط اللي فوق وشارة المزامنة بيقروا
        // منها الاتنين. بيتشال لما الشاشة تقفل، ومايتسجّلش تاني مع كل رسم.
        val netCtx = androidx.compose.ui.platform.LocalContext.current
        DisposableEffect(netCtx) {
            val stop = state.watchNetwork(netCtx)
            onDispose { stop() }
        }
        // إذن الإشعارات (SPEC 12.7): مرة واحدة، بعد أول دخول ناجح — مش لما الدكتور
        // يلاقي كارت ويقرر. من غير الإذن مفيش بانر بيظهر لأي نوع، والسجل بيتكتب عادي،
        // فالصمت كان بيبان كأن التطبيق مش بيبعت بدل إنه مش مسموح له.
        val notifCtx = androidx.compose.ui.platform.LocalContext.current
        val askNotif = androidx.activity.compose.rememberLauncherForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
        ) { state.bumpRevision() }
        LaunchedEffect(state.identity) {
            if (state.identity is com.drbadr.myclinic.core.IdentityState.Ready) {
                // **«الإعداد الأولي» قبل أي حوار إذن** (٢ يناير ٢٠٢٧: «أول ما التطبيق
                // يفتح يطلب ده»). الشاشة فيها خطوة الإشعارات نفسها بزر وشرح، فسؤال
                // النظام بيطلع من هناك — مش حوار فوق شاشة لسه بتشرح.
                val frEv = com.drbadr.myclinic.ui.FirstRunSystem.evidence(
                    notifCtx, lockOn = state.bioMode != null
                )
                val frSkipped = { s: com.drbadr.myclinic.core.FirstRunStep ->
                    com.drbadr.myclinic.ui.FirstRunStore.skipped(notifCtx, s)
                }
                if (com.drbadr.myclinic.core.FirstRunPlan.shouldOpenOnLaunch(
                        frEv, frSkipped,
                        com.drbadr.myclinic.ui.FirstRunStore.seen(notifCtx),
                        state.demo, state.locked
                    )
                ) {
                    // العلامة قبل الفتح: لو التطبيق قفل قبل ما الشاشة تترسم، ما
                    // تتفتحش كل مرة من غير ما حد يشوفها.
                    com.drbadr.myclinic.ui.FirstRunStore.markSeen(notifCtx)
                    state.open(Route.FirstRun)
                    return@LaunchedEffect
                }
            }
            if (state.identity is com.drbadr.myclinic.core.IdentityState.Ready &&
                com.drbadr.myclinic.core.NotifyAsk.shouldAsk(
                    android.os.Build.VERSION.SDK_INT,
                    com.drbadr.myclinic.core.NotifyAsk.granted(notifCtx),
                    com.drbadr.myclinic.core.NotifyAsk.askedBefore(notifCtx),
                    state.demo
                )
            ) {
                // العلامة قبل الطلب: لو النظام ما عرضش الحوار (ممنوع نهائيًا) ما نفضلش
                // نطلب كل فتحة، والزرار بقى بيفتح الإعدادات.
                com.drbadr.myclinic.core.NotifyAsk.markAsked(notifCtx)
                askNotif.launch(com.drbadr.myclinic.core.NotifyAsk.PERMISSION)
            }
        }
        // جلسة محفوظة: التوكن بيفتح التطبيق من غير باسورد، والهوية بتتقرا بقراءتين.
        LaunchedEffect(Unit) {
            // سجل التنبيهات بيتكتب من خدمة الإشعارات كمان؛ الشارة في الدرج بتتعلّم
            // بالتغيير ده بدل ما تستنى حد يفتح شاشة.
            com.drbadr.myclinic.core.AlertLog.onChange = { AlertSignal.version++ }
            // المستمع اللحظي بقى يغذّي الشاشة كمان، مش الإشعارات بس: التغيير اللي
            // بيحصل من الصفحة أو من تليفون تاني بيتحط في المرآة والشاشة تتغيّر وهو
            // قاعد عليها، بدل ما يستنى يقفل التطبيق ويفتحه.
            com.drbadr.myclinic.core.EventFeed.onChange = { name, change ->
                state.onLiveChange(name, change)
            }
            // الطابور بيتغيّر من غير كتابة من الشاشة كمان: العامل بيبعته والسحابة
            // بتاخده. من غير الربط ده الشريط بيفضل بيقول «فيه ٥ سجلات» بعد ما اتبعتوا.
            Outbox.onChange = { state.refreshQueue() }
            state.refreshQueue()
            if (!state.demo) state.restoreSession()
        }
        // القفل التلقائي بيتقاس من دورة حياة الشاشة، مش من مؤقّت شغال في الخلفية:
        // التطبيق مابيصرفش بطارية وهو مقفول، ولسه بيعرف عدّى قد إيه.
        //
        // **القراية الكاملة إمتى:** عند الإقلاع (اللي `restoreSession` بيعمله)، وبعد كده
        // كل ٦ ساعات على الأكثر — مش مع كل رجوع للتطبيق.
        //
        // السبب رقم مش ذوق: `loadAll` بتقرا كل مجموعة لحد ٢٠٠٠ مستند (١١ مجموعة = لحد
        // ٢٢٠٠٠ قراءة)، والرجوع للتطبيق عشرين مرة في اليوم كان معناه مئات الآلاف من
        // القراءات مقابل ٥٠٠٠٠ في اليوم على المجاني — نفس اللي حرق حصة الدكتور مرة
        // وخلى التطبيق القديم يتسد. الطريق الأساسي بقى المستمع اللحظي بنوافذ
        // (`FirestoreRepo.attachLive`)، والقراية الكاملة استثناء: الإقلاع، وكل ٦ ساعات،
        // و«زامن» اليدوي من الإعدادات.
        //
        // والبديل المؤقت لسه موجود لما المستمعين مايفتحوش (بناء قراءة فقط، أو المرآة
        // لسه مامحمّلة): ساعتها الرجوع بيقرا بفاصل دقيقتين زي الأول — لأن من غير مستمع
        // مفيش حاجة تانية بتحدّث الشاشة.
        val lastFullReadAt = remember { java.util.concurrent.atomic.AtomicLong(System.currentTimeMillis()) }
        val lastFallbackReadAt = remember { java.util.concurrent.atomic.AtomicLong(0L) }
        val refresh = { ->
            val now = System.currentTimeMillis()
            (state.repo as? FirestoreRepo)?.let { r ->
                // المستمعين اللي اتقفلوا في الخلفية بيتفتحوا هنا، وأول لقطة في كل
                // نافذة هي اللي بتحط اللي اتغيّر وهو بره وتشيل اللي اتمسح.
                val full = now - lastFullReadAt.get() >= 6 * 60 * 60 * 1000L
                val fallback = !r.liveAttached() && now - lastFallbackReadAt.get() >= 120_000L
                if (full || fallback) {
                    lastFullReadAt.set(now)
                    lastFallbackReadAt.set(now)
                    r.loadAll { ok, _ -> state.noteRead(ok); state.bumpRevision(); state.rolloverNow() }
                }
            }
        }
        val lifecycleOwner = LocalLifecycleOwner.current
        // **المستمع اللحظي مربوط بالشاشة، مش بالعملية.**
        //
        // `ClinicLive.windows` بيفتح نوافذ المستمع لما حد يجمعه، وبـ`awaitClose`
        // بيقفلهم لما آخر جامع يمشي. و`WhileSubscribed(5_000)` بيدي ٥ ثواني سماح
        // (تنقّل بين شاشات مش إعادة اشتراك)، و`repeatOnLifecycle(STARTED)` بيوقف
        // الجمع مع `ON_STOP` — يعني صفر قراءات والتطبيق مقفول.
        LaunchedEffect(state.repo) {
            val liveRepo = state.repo as? FirestoreRepo ?: return@LaunchedEffect
            val live = ClinicLive.windows(liveRepo)
                .stateIn(this, SharingStarted.WhileSubscribed(5_000), Unit)
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                live.collect { state.bumpRevision() }
            }
        }
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_STOP -> {
                        state.onBackground()
                        // **صور الظل بتتقفل والتطبيق بيروح للخلفية** (١/١): دي ذاكرة
                        // أصلية (~١٠٠ كيلو للصورة)، وكانت بتفضل محجوزة لحد ما الـGC
                        // يقرر — والضغط بيوصل قبل القرار. هنا مفيش شاشة بترسم.
                        com.drbadr.myclinic.ui.themed.releaseCardShadowCache()
                        // **تسجيل تكلفة القراءة** وقت الخلفية: سطر واحد في logcat فيه
                        // كام مستمع اتفتح وكام قراية كاملة لكل مجموعة. الرقم ده هو
                        // أساس أي نقاش عن الدلتا — من غيره القرار بالتخمين.
                        android.util.Log.i("MyClinicReads", com.drbadr.myclinic.core.LiveCost.line())
                        // المستمعين بيتقفلوا من `ClinicLive` (الـflow بيتلغى مع
                        // `repeatOnLifecycle`) — مفيش إغلاق بالإيد هنا.
                    }
                    Lifecycle.Event.ON_START -> {
                        state.onForeground()
                        // التحويل بيلف مع الرجوع للتطبيق: الصفحة بتحوّل لوحدها كل يوم.
                        state.rolloverNow()
                        // رجوع للتطبيق: المستمعين بيفتحوا تاني، وقراية كاملة بس لو
                        // عدّى ٦ ساعات. مش مؤقّت شغال.
                        refresh()
                        // إعداد الحركة بقى في `state` (٢/١) — مش بيتكتب من هنا،
                        // والشاشة بتقراه منه على طول. النظام لسه بيقترح في `readMotionOn`
                        // لما مفيش اختيار محفوظ.
                    }
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }


        // **شاشة الفتح المشروطة** (٢ يناير ٢٠٢٧، قرار الأب): مش ثانية ثابتة.
        // بتختفي أول ما التطبيق يبقى جاهز (الهوية خرجت من `Unknown`)، وبسقف
        // **١٠٠٠ms** لو التجهيز اتأخر — عشان مفيش انتظار أطول من كده.
        // الحالة مرفوعة هنا مش جوه الـ`if`، عشان الـ`remember` مايبقاش شرطي.
        var splashDone by remember { mutableStateOf(false) }
        val bootReady = state.identity !is IdentityState.Unknown
        LaunchedEffect(bootReady) { if (bootReady) splashDone = true }
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(1000)
            splashDone = true
        }
        // **قياس شاشة الفتح من جوه التطبيق** (طلب الدكتور ٢/١: «اتأكد من كل حاجة»).
        // من `Process.getStartElapsedRealtime` (أول ما العملية بدأت) لحد اللحظة اللي
        // السبلاش بتختفي فيها — يعني الزمن اللي الدكتور بيشوفه فعلًا. الرقم بيتطبع
        // في logcat بسطر واحد، والهارنس بيقراه ويكتبه في `numbers.txt`؛ القياس من
        // برّه بـ`uiautomator` كان بيقول «ماشوفتهاش» لأن الشجرة بتاخد وقت أطول من
        // عمر السبلاش نفسه.
        LaunchedEffect(splashDone) {
            if (splashDone) {
                val ms = android.os.SystemClock.elapsedRealtime() -
                    android.os.Process.getStartElapsedRealtime()
                android.util.Log.i("MyClinicSplash", "SPLASH_MS=$ms")
            }
        }
        if (!splashDone) {
            Splash()
            return@MyClinicTheme
        }

        val signedIn = shouldStartSession(state.identity)
        if (!signedIn) {
            // **`Unknown` مش «مش داخل»** (صورة المساعد ٢٠:٠١: «كل ما يدخل يطلب يدخل اسمه»).
            // عند الإقلاع بجلسة محفوظة الحالة بتبقى `Unknown` لحد ما `restoreSession`
            // تخلص قراية مستندين، والشاشة كانت بتتحوّل لشاشة الإيميل والباسورد في الوقت
            // ده — فالمساعد بيلاقي نفسه بيكتب بياناته كل فتحة، وهو داخل أصلًا.
            // شاشة الدخول تفضل للحالة اللي ربنا قال عليها `SignedOut` بس.
            if (state.identity is IdentityState.Unknown) {
                ResumingSession()
                return@MyClinicTheme
            }
            SignInScreen(state)
            return@MyClinicTheme
        }

        // **باسورد جديد إجباري** (طلب الدكتور ١/١ ٥:٠٢ ص): أي مستخدم داخل لازم يعمل
        // باسورد جديد قبل ما يشوف أي شاشة، ومفيش زرار تخطّي. العلامة على الجهاز
        // (`NewPasswordGate`) — مفيش كتابة في Firestore ومفيش لمس للقواعد.
        // النسخة التجريبية مستثناة: الهارنس بيدخل من غير حساب Firebase أصلاً.
        // `pwdTick` بيتقرا في الشرط عشان الشاشة تختفي أول ما الباسورد يتغيّر (العلامة
        // بتتكتب على القرص، والـrecomposition محتاج حالة تتغيّر).
        var pwdTick by remember { mutableStateOf(0) }
        val gateCtx = androidx.compose.ui.platform.LocalContext.current
        val readyNow = state.identity as? IdentityState.Ready
        // **العلامة بقت في السحابة مع الحساب** (`pwdv2` في مستند المستخدم، الدكتور
        // ١/١ ٥:٣٧ ص): لو عمل الباسورد من التطبيق، الويب مايطلبهوش، والعكس. القراءة
        // async، و`null` (مستند مش مقروء / نت وقع) = **مابنقفلش قدامه**.
        var pwdNeeded by remember(readyNow?.uid) { mutableStateOf(false) }
        // «غيّر بعدين» اتضغط: الشاشة تختفي في الفتحة دي، وبترجع في أول فتحة جديدة.
        var pwdSkipped by remember(readyNow?.uid) { mutableStateOf(false) }
        LaunchedEffect(readyNow?.uid, pwdTick) {
            val r = readyNow ?: return@LaunchedEffect
            val cloud = com.drbadr.myclinic.core.NewPasswordGate.done(r.uid)
            // القرار في دالة نقية في الكور عشان يتقاس في تست (`shouldShow`).
            pwdNeeded = com.drbadr.myclinic.core.NewPasswordGate.shouldShow(
                cloud,
                com.drbadr.myclinic.core.NewPasswordGate.localDone(gateCtx, r.uid),
                pwdSkipped || com.drbadr.myclinic.core.NewPasswordGate.deferred
            )
        }
        if (readyNow != null && !BuildConfig.DEMO_MODE && pwdNeeded) {
            com.drbadr.myclinic.ui.auth.NewPasswordScreen(
                email = readyNow.email,
                uid = readyNow.uid,
                onDone = { pwdTick++ },
                onSkip = {
                    com.drbadr.myclinic.core.NewPasswordGate.deferred = true
                    pwdSkipped = true
                    pwdTick++
                }
            )
            return@MyClinicTheme
        }

        // **بوابة «انقل للتطبيق الجديد»** (٢/١): شاشة كاملة بدل التطبيق كله — مش
        // حوار فوقه. الشغل اتجمّد وقت الفتح ([AppState.openMigrateGate])، والطابور
        // بيفضل شغال. مفيش خروج من الحساب ولا مسح بيانات جواها، ومقصود: آخر نسخة
        // من الطابور على التليفون هي اللي بنتأكد منها.
        if (state.migrateGate) {
            com.drbadr.myclinic.ui.MigrateGateScreen(state)
            return@MyClinicTheme
        }

        // كل انتقال بين الشاشات بيتقال: نبضة الحضور بتعرف الدكتور «هو فين دلوقتي»،
        // والمساعد بياخد سطر في سجل الأحداث بيطلّع إشعار عند المدير — كلامه ٢٨/١٢:
        // «وكل شاشه المساعد يدخلها في التطبيق تعرفني بيها». القفل مابيتقالش: شاشة
        // القفل مش انتقال.
        LaunchedEffect(state.route.toString(), state.locked) {
            val ready = state.identity as? IdentityState.Ready
            if (ready != null && !state.locked) {
                ScreenBeat.enter(ready, state.route.toString(), state.route.title)
            }
        }

        // البصمة الأول، زي التطبيق القديم: لو الجهاز بيقدر والقفل شغال، المحفّز بيتفتح
        // لوحده قبل أي حاجة تبان. لو مفيش بصمة متسجلة أو المحفّز وقع، الدكتور بيرجع
        // لشاشة الباسورد — مفيش قفل على عيادته.
        AutoUnlock(state)

        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        // الحركة اللي اتقاطعت: دوسة رجوع في نص انتقال بتخلي اللي بعدها يترسم كامل
        // من غير حركة — شاشة نص مرسومة ممنوعة. العلم بيفضل شغال مدة الانتقال وبعدها
        // الحركة ترجع طبيعية، فالانتقال اللي اتقاطع ما بيكملش على شاشة مقطوعة.
        var settle by remember { mutableStateOf(false) }
        LaunchedEffect(settle) {
            if (settle) {
                kotlinx.coroutines.delay(Motion.DURATION_MS.toLong() + 80L)
                settle = false
            }
        }

        // مفتاح الرجوع، مرة واحدة للتطبيق كله. الترتيب: الحوار اللي ماسك الدوسة،
        // وبعده الدرج، وبعده المسار، وبعده الخروج — كله من `core/BackStep.kt`.
        // قبل كده مفيش `BackHandler` في أي ملف، فكل دوسة رجوع من أي شاشة كانت
        // بتقفل التطبيق؛ وبعد ما اتضاف، الحوارات ماكانتش داخلة في القرار خالص،
        // فالرجوع على فورم مفتوح كان بينقل الشاشة والفورم لسه فوقها.
        //
        // **الدرج اللي لسه بيتحرك = مفتوح.** `isOpen` لوحده بيبقى false طول ما الدرج
        // بيدخل (بيتغيّر لما يستقر)، فدوسة رجوع في نص الفتح كانت بتروح للتطبيق:
        // التطبيق بيقفل والدرج نصّه على الشاشة.
        val drawerUp = drawerState.isOpen || drawerState.targetValue == DrawerValue.Open
        // القرار كله من `core/BackStep.kt` — مكان واحد، ومقيس في الهارنس (سيناريو U).
        // **الحوار الأول**: فورم الحجز مفتوح = الدوسة له، الشاشة ماتتحركش. ده اللي كان
        // ناقص: `canGoBack` بتفضل true على شاشة الحجوزات، فالرجوع كان بينقل الشاشة
        // والفورم لسه فوقها.
        val step = com.drbadr.myclinic.core.backStep(
            modalOwnsBack = state.modalBack != null,
            drawerUp = drawerUp,
            trailDepth = state.trailDepth,
            aboveHome = state.moreOpen || state.route != Route.Home
        )
        androidx.activity.compose.BackHandler(enabled = step != com.drbadr.myclinic.core.BackStep.EXIT) {
            when (step) {
                // الحارس بيسأل «فيه بيانات مش محفوظة» أو يقفل — والاتنين من الفورم نفسه.
                com.drbadr.myclinic.core.BackStep.MODAL -> {
                    if (state.modalBack?.invoke() != true) { settle = true; state.back() }
                }
                com.drbadr.myclinic.core.BackStep.DRAWER -> scope.launch { drawerState.close() }
                com.drbadr.myclinic.core.BackStep.DETAIL,
                com.drbadr.myclinic.core.BackStep.HOME -> {
                    settle = true
                    state.back()
                }
                com.drbadr.myclinic.core.BackStep.EXIT -> Unit
            }
        }

        // القفل لازم يبقى حدود حقيقية: الدرج بيترسم فوق المحتوى، وكان بيفتح بالسحب من
        // الحرف والقفل شغال — يعني اللي ماسك التليفون كان بيقرا اسم الحساب وعدّاد
        // الإشعارات ويطلع من الحساب بضغطة، من غير الباسورد. القفل بيقفل السحب، ولو
        // الدرج كان مفتوح لحظة القفل (قفل تلقائي والتطبيق في الخلفية) بيتقفل هو كمان.
        LaunchedEffect(state.locked) {
            if (state.locked) drawerState.close()
        }
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !state.locked,
            drawerContent = {
                // الدرج زي الفيديو: بيفتح من شريط أيقونات ضيق وبيتوسّع بنعومة، والتسميات
                // بتظهر مع التوسيع. القفل بيتم عكسي.
                //
                // **`targetValue` مش `isOpen`:** الاتنين بيتغيّروا في وقتين مختلفين،
                // والتوسيع كان مربوط بالتاني — يعني الحركة كانت بتبدأ بعد ما الدرج
                // يخلص دخول، والتسميات كانت بتستنى كمان (تأخير ١٣٠ms).
                val open = drawerState.targetValue == DrawerValue.Open
                val dm = Motion.drawer(instant = !motionOn)
                // منحنى الحركة من الثيم (`Skin.easing`). `null` = منحنى اليوم بالحرف.
                val skinEase = com.drbadr.myclinic.ui.skins.LocalSkin.current.easing
                val drawerEase = androidx.compose.animation.core.CubicBezierEasing(
                    skinEase?.x1 ?: Motion.BEZIER_X1, skinEase?.y1 ?: Motion.BEZIER_Y1,
                    skinEase?.x2 ?: Motion.BEZIER_X2, skinEase?.y2 ?: Motion.BEZIER_Y2
                )
                val maxW = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp
                val sheetW = minOf(320.dp, maxW * 0.86f)
                // **قصّ مش `scaleX`.** اللوح عرضه ثابت من الأول، واللي بيتغيّر هو قد
                // إيه منه بيترسم: الشريط بيتوسّع، والصفوف مقاسها الطبيعي من أول فريم.
                // `scaleX` كان بيضغط الصف نفسه (عرض ٣٠٪ = حروف مضغوطة)، والحل القديم
                // كان تأخير التسميات لحد ما يتوسّع — يعني البيانات بتظهر متأخرة.
                // **الفتح هو الحركة الوحيدة.** القفل بيزحلق اللوح بره بعرضه الكامل
                // (زي المرجع)، والقصّ بيتصفّر بعد ما يخرج خالص عشان الفتحة الجاية
                // تبدأ من ٣٠٪. الحساب كله في `Motion.drawerReveal/drawerLabels`.
                val phase = when {
                    open -> Motion.DrawerPhase.OPENING
                    drawerState.currentValue == DrawerValue.Closed -> Motion.DrawerPhase.CLOSED
                    else -> Motion.DrawerPhase.CLOSING
                }
                val opening = dm.durationMs > 0 && phase == Motion.DrawerPhase.OPENING
                val reveal by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = Motion.drawerReveal(phase, dm),
                    animationSpec = if (opening) {
                        androidx.compose.animation.core.tween(dm.durationMs, easing = drawerEase)
                    } else {
                        androidx.compose.animation.core.snap<Float>()
                    },
                    label = "drawer-reveal"
                )
                val labels by androidx.compose.animation.core.animateFloatAsState(
                    targetValue = Motion.drawerLabels(phase, dm),
                    animationSpec = if (opening) {
                        androidx.compose.animation.core.tween(
                            dm.durationMs,
                            delayMillis = dm.labelsDelayMs,
                            easing = drawerEase
                        )
                    } else {
                        androidx.compose.animation.core.snap<Float>()
                    },
                    label = "drawer-labels"
                )
                val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
                    androidx.compose.ui.unit.LayoutDirection.Rtl
                ModalDrawerSheet(
                    modifier = Modifier.width(sheetW).drawWithContent {
                        // القصّ على اللوح نفسه (الخلفية والحدود والصفوف) — مش على
                        // الصندوق اللي جواه، وإلا الخلفية تفضل عرض الشاشة كلها.
                        val visible = size.width * reveal.coerceIn(0.02f, 1f)
                        clipRect(
                            left = if (rtl) size.width - visible else 0f,
                            top = 0f,
                            right = if (rtl) size.width else visible,
                            bottom = size.height
                        ) {
                            this@drawWithContent.drawContent()
                        }
                    },
                    // **سطح الثيم زي ما هو، من غير أي استبدال للشفافية.**
                    //
                    // الدرج كان `surface.copy(alpha = 0.97f)` — و`copy(alpha=)` **بتستبدل**
                    // الشفافية، وسطح الزجاجي الغامق أبيض ٩٪، فالقايمة كانت بتطلع **أبيض
                    // مصمت** والنص عليها أبيض (صورة الدكتور). وبعد كده `compositeOver(bg)`
                    // صلّحت القراية بس خلّت اللوح مصمت — والدكتور طلب القايمة تبقى **زجاج
                    // زي التطبيق**. فالسطح دلوقتي هو سطح الثيم بشفافيته: الزجاجي بيبان
                    // وراه مصنفر، والباقي (سطوحهم مصمتة أصلاً) زي ما هم.
                    drawerContainerColor = LocalPalette.current.surface,
                    drawerShape = androidx.compose.foundation.shape.RoundedCornerShape(
                        topEnd = 26.dp, bottomEnd = 26.dp
                    )
                ) {
                    Box(
                        Modifier.fillMaxSize().border(
                            1.dp,
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                // حد الدرج الأبيض ٠٫٨٠ هو حد لوح فاتح. على الغامق بيبقى خط
                                // نور على الحرف، فبيخف لنفس نسبة FrostedPanel (٠٫٣٠ ← ٠٫١٠).
                                listOf(
                                    androidx.compose.ui.graphics.Color.White.copy(alpha = if (dark) 0.30f else 0.80f),
                                    androidx.compose.ui.graphics.Color.White.copy(alpha = if (dark) 0.10f else 0.25f)
                                )
                            ),
                            androidx.compose.foundation.shape.RoundedCornerShape(
                                topEnd = 26.dp, bottomEnd = 26.dp
                            )
                        )
                    ) {
                        DrawerBody(state, labelsAlpha = labels) { r ->
                            // الصف في الدرج كان بيقفل الدرج وخلاص: onPick كانت لامدا واحدة
                            // من غير المسار، فسبعة شاشات مالهاش طريق من الدرج أصلاً.
                            scope.launch { drawerState.close() }
                            state.open(r)
                        }
                    }
                }
            }
        ) {
            // الخلفية الناعمة بتحت الأعمدة كلها: من غيرها الشفافية بتقرا لون مسطح،
            // والألواح الزجاجية مش هتلاقي حاجة تبان من وراها.
            val focusRoot = androidx.compose.ui.platform.LocalFocusManager.current
            Box(
                Modifier.fillMaxSize().pointerInput(Unit) {
                    // **اللمس بيتقرا في مرحلة Initial**، قبل ما أي `clickable` يستهلكه.
                    // النقطة دي هي أصل حركة «الكارت فتح على الملف» — من غيرها الشاشة
                    // بتكبر من نصها والحركة مالهاش علاقة بالكارت اللي اتلمس.
                    awaitPointerEventScope {
                        while (true) {
                            val e = awaitPointerEvent(PointerEventPass.Initial)
                            val ch = e.changes.firstOrNull() ?: continue
                            if (ch.pressed) {
                                // **دوسة بره الخانة بتقفل البحث** (SPEC 4.4.2): الفوكس
                                // بيتشال، و`onFocusChanged` في الهيدر بيقفل الخانة
                                // ويرجّعها أيقونة. اللي فوق الحد ده هو الهيدر نفسه
                                // (والكارت اللي تحته)، فالنتايج مش بتتقفل وهي بتتداس.
                                if (state.searchOpen && ch.position.y > state.headerBottomPx) {
                                    focusRoot.clearFocus()
                                }
                                state.noteTap(
                                    ch.position.x, ch.position.y,
                                    size.width.toFloat(), size.height.toFloat()
                                )
                            }
                        }
                    }
                }
            ) {
            GlassBackdrop {
            Column(
                Modifier.fillMaxSize().navigationBarsPadding()
            ) {
                // نسخة القراءة فقط: الشريط ده فوق كل شاشة، مش مخبّى في الإعدادات.
                if (BuildConfig.READ_ONLY) Surface(color = LocalPalette.current.primaryWeak) {
                    Text(
                        "نسخة قراءة فقط — بتشوف بياناتك ومابتكتبش عليها",
                        style = TextStyle(fontSize = TS.secondary, color = LocalPalette.current.primaryDark),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                // مفيش هيدر والقفل شغال: خانة البحث كانت بتفضل شغالة فوق شاشة القفل،
                // وأي كتابة فيها بتفضل ظاهرة على الشاشة — الباسورد اتكتب فيها مرة.
                if (!state.locked) ClinicHeader(state, onMenu = { scope.launch { drawerState.open() } })
                // شريط رفيع لما التطبيق يبقى شغال على آخر نسخة محفوظة: الدكتور لازم يعرف
                // إن اللي قدامه مش آخر حاجة على السيرفر، بدل ما يفتكره ويبني عليه.
                if (state.offline && !state.locked) {
                    Text(
                        "مفيش نت — بتبص على آخر نسخة محفوظة على الجهاز",
                        Modifier.fillMaxWidth()
                            .background(LocalPalette.current.warnWeak)
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        style = TextStyle(fontSize = TS.meta, color = LocalPalette.current.text)
                    )
                }
                // شغل لسه في الطابور: السطر اللي اتكتب بيقول حالته لوحده، والسطر ده
                // بيعدّهم كلهم. اللي بيسجّل ١٥ مريض والنت واقع مابيعرفش من الشاشة إن
                // ولا واحد طلع — ولو قفل التطبيق أو خرج من الحساب يفتكر إنه خلص.
                // شريط مش نافذة: الدكتور بيكمّل شغله، والسطر بيفضل في وشه لحد ما يطلع.
                queueBanner(state.pendingQueue)?.let { line ->
                    if (!state.locked) Text(
                        line,
                        Modifier.fillMaxWidth()
                            .background(LocalPalette.current.warnWeak)
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        style = TextStyle(fontSize = TS.meta, color = LocalPalette.current.text)
                    )
                }
                // سجلات تاريخها مش مفهوم: السطر بيتعرض بتاريخ ١٩٧٠ ومكتوب عليه إن
                // تاريخه مش مفهوم، والشريط ده بيقول للدكتور إن فيه سجلات محتاجة تصحيح —
                // بدل ما تاريخ النهاردة يتحط عليها بهدوء والسجل يبان كأنه جديد.
                // **المساعد مابيشوفش تشخيص تقني** (صورة ٢٠:٠١: «١ سجل فيه تاريخ مش مفهوم
                // — بيتعرضوا بتاريخ ١٧٧٠»). الشريط بقى للدكتور بس — هو اللي يقدر يصلّح —
                // وبجملة عادية من غير أرقام تاريخ ولا كلمة «مش مفهوم».
                val canFixDates = state.identity.can("settings") || state.identity is IdentityState.Ready &&
                    (state.identity as IdentityState.Ready).role == com.drbadr.myclinic.core.Role.ADMIN
                if (state.badDates > 0 && !state.locked && canFixDates) {
                    Text(
                        if (state.badDates == 1) "سجل واحد تاريخه محتاج تصحيح"
                        else state.badDates.toString() + " سجلات تواريخها محتاجة تصحيح",
                        Modifier.fillMaxWidth()
                            .background(LocalPalette.current.dangerWeak)
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        style = TextStyle(fontSize = TS.meta, color = LocalPalette.current.text)
                    )
                }
                // المحتوى بيقف فوق الشريط بدل ما يعدي تحته: الشريط شفاف (وهو المطلوب)،
                // ولو كارت بكلامه عدّى وراه، التسميات والكلام بيتخانقوا ومحدش بيقرا.
                // الشفافية باينة من الخلفية الناعمة، والكروت مابتعديش وراه غير وهي بتتحرك.
                // شاشة القفل من غير شريط سفلي خالص (الدكتور وافق): القفل وجهة واحدة،
                // مش خمس تابات، والشريط كان بياكل المساحة اللي خانة الباسورد وزرار
                // الدخول محتاجينها على ٧٦٨×١٢٨٠. المساحة اللي كان محجوزة له بترجع
                // للقفل، مش تفضل فاضية تحته.
                // **مفيش حجز تحت خلاص** (طلبه ٢٩/١٢ ٢٢:١٢: «المحتوى يعدّي تحت البار،
                // مفيش حجز مساحة على الشاشة»). المحتوى بيملا الشاشة، والبار عايم فوقه،
                // والحجز اللي بيمنع آخر صف إنه يضيع بقى **جوه الـscroll**
                // ([screenBottomInset]). الحجز على الشاشة (١٠٤dp قبل كده، ٧٦dp بعده)
                // هو اللي كان بيعمل شريط الخلفية اللي الدكتور سمّاه «ضباب فوق البار».
                Column(Modifier.weight(1f)) {
                    // عنوان الصفحة لو الشاشة ليها واحد مختلف عن اسمها في القايمة.
                    state.route.pageHead?.let { head ->
                        Text(
                            head,
                            style = TextStyle(
                                fontSize = TS.pageTitle,
                                fontWeight = FontWeight.Bold,
                                color = LocalPalette.current.text
                            ),
                            modifier = Modifier.fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 2.dp)
                        )
                    }
                    // القفل بيتعرض مكان المحتوى، مش فوق التطبيق: الشريط السفلي بيفضل شغال،
                    // والضغطة تحت القفل بتبقى «الشاشة المطلوبة» وبعد البصمة التطبيق بيفتح عليها.
                    if (state.locked) LockScreen(state)
                    else if (state.moreOpen) MoreScreen(state)
                    else Box2(state, instantMotion = settle || !motionOn)
                }
                // «المزيد» بتفتح ليستة الشاشات زي التطبيق القديم، مش الدرج: الدرج على زرار
                // القائمة. الاتنين بيعملوا نفس الحاجة بس الليسته هي اللي الدكتور متعوّد عليها.
            }
            }
            // الشريط فوق المحتوى: الكروت بتعدي من تحته بدل ما ١٠٤dp تتخصم من كل ليستة
            // ومش موجود على شاشة القفل: الشريط بياخد من المساحة اللي خانة الباسورد
            // وزرار الدخول محتاجينها (على 768x1280 الخانة كانت تحت الحباية)، وكمان
            // بيقول للي ماسك التليفون إيه اللي جوه التطبيق — وشاشة القفل شغلها إنها
            // ماتقولش حاجة.
            // الشريط بيتعرض تحت القفل: الضغط على تاب تحت القفل بيسجّل الشاشة
            // المطلوبة وبعد الفتح بيروحلها (SPEC 3.3). الهيدر بس هو اللي
            // بيفضل مخفي — هو اللي شايل الاسم والإيميل.
            // **الشريط بيختفي وقت الكتابة** (٢ يناير ٢٠٢٧، قرار الأب): الكيبورد
            // بيفتح والشريط العايم بيقعد فوقه ويغطّي خانة الإدخال أو زرار الحفظ.
            // `isImeVisible` بيقرا حافة النظام، ومفيش أي حالة مخبّية.
            // `isImeVisible` مش موجودة في نسخة Compose اللي عندنا (bom 2024.10.01)،
            // فبنقرا ارتفاع حافة الكيبورد نفسه — نفس المعلومة من نفس الحافة.
            val imeUp = androidx.compose.foundation.layout.WindowInsets.ime
                .getBottom(androidx.compose.ui.platform.LocalDensity.current) > 0
            if (!state.locked && !imeUp) ClinicBottomBar(
                state, state.route,
                // «المزيد» مش Route فمش بتمر من open(): من غير الشرط ده كانت
                // بتفتح ليستة الشاشات فوق شاشة القفل.
                onMore = { if (!state.locked) state.moreOpen = true },
                modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
            )
            }
        }
    }
    // **اسم المستخدم لو ناقص** (طلبه ٢٩/١٢ ٢٣:١٤): الحساب اللي اتعمل من الصفحة
    // مستنده فيه الإيميل بس، فتنبيه النشاط كان بيقول «مساعد» بدل الاسم. سؤال واحد
    // عند أول دخول، وبعدها الاسم بيتكتب على مستند العضوية والتنبيهات بتقراه.
    // **ده مش باب، ومكتوب بشكل يبان إنه مش باب.** البوابة اللي بتقرر مين يعدّي هي
    // `shouldStartSession` فوق (سطر ~١٢٨٦) وبتتنفّذ قبل أي شاشة. اللي هنا: حوار بيترسم
    // بعد ما البوابة عدّت، وبيبان بس لما الحساب موجود واسمه لسه فاضي. مفيش `return`
    // ومفيش شرط دخول — التضييق النوعي بيحصل عند النداء، والحوار بياخد الهوية جاهزة.
    if (!state.locked) {
        val who = state.identity
        if (who is IdentityState.Ready && who.name.isBlank()) NamePrompt(state, who)
    }
    // برّه `MyClinicTheme` عن قصد: بترسم لقطة قديمة، مش بتقرا لوحة.
    ThemeRevealOverlay(themeReveal)

    // **علامة الحارس بتتمسح لما التطبيق يخرج، مش بعد وقت** (٢/١): كانت بتتمسح بعد
    // ٢.٥ ثانية من أي تنقلة، فلو الشاشة علّقت أطول من كده كانت العلامة تتمسح قبل ما
    // التطبيق يقع — والحارس مايلاقيش حاجة، وده اللي الدكتور شافه («الحارس مبقاش
    // يشتغل»). النداء بقى في `MainActivity.onStop()`: الخروج الطبيعي = الشاشة عاشت،
    // والقتل أو التعليق = مفيش `onStop` والعلامة تفضل، فالفتحة الجاية تبدأ من الرئيسية.
    }
    }
}

/**
 * ليستة «المزيد» بصلاحيات الحساب اللي فاتحها — نفس اللي الدرج بيعرضه (Shell.kt).
 *
 * دالة عادية مش جوه الـ composable عشان تتقاس من غير جهاز: القايمة كانت بتتعرض
 * كاملة لأي حساب، فالمساعد كان بيدوس «الحسابات» و«التقارير» و«الإعدادات» ويلاقي
 * شاشة رفض. الفلتر في مكان واحد، والاختبار بيقيسه (MoreScreenPermissionTest).
 */
fun moreScreenRoutes(can: (String) -> Boolean): List<Route> = listOf(
    // الرئيسية · الحجوزات · المرضى · التقارير **مش هنا** (قراره ٢٧/١٢ 23:49:47 و٢٨/١٢
    // 23:19:47): مكانهم الشريط السفلي، ووجودهم في «المزيد» كان بيلخبطه — قالها تلات
    // مرات. الدرج المنسحب (Shell.kt) اتشالوا منه قبل كده، وصفحة «المزيد» دي هي اللي
    // بيفتحها من تاب «المزيد»، وكانت لسه فيهم.
    Route.Accounts, Route.AccountsToday, Route.Payments, Route.Invoices,
    Route.Expenses, Route.Supplies, Route.Prescriptions,
    Route.Notifications, Route.DiagnosticsScreen, Route.Settings
).filter { r -> r.perm?.let(can) ?: true }

/** «المزيد»: كل الشاشات اللي حسابك يقدر يفتحها، بترتيب الصفحة، والإعدادات آخر حاجة. */
@Composable
fun MoreScreen(state: AppState) {
    val all = moreScreenRoutes { state.identity.can(it) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("app:1")).screenBottomInset().padding(12.dp)) {
        // **صف «اقفل الآن / خروج» اتشال من هنا** (طلب الدكتور ٣١/١٢ ٣:٣٥، بالصورة:
        // «شيل قفل وخروج اللي فوق دي من هنا بس»). كانوا فوق خالص عشان مايقعوش بره
        // الشاشة، ودلوقتي مكانهم الإعدادات ← الأمان (`SecurityCard`): فيها
        // «اقفل الآن» و«تسجيل الخروج» بنفس الفعل — والدرج المنسحب لسه فيه الاتنين
        // كمان. اتأكدت من الاتنين قبل الشيل، والتطبيق مااتسابش من غير طريق للخروج.
        // خط الليستة كان `bodyLarge` (14sp) بلون Material الافتراضي: أصغر من أي قايمة
        // تانية في التطبيق (الدرج 16.5sp) وباهت على الزجاج. الدكتور ٢٧/١٢: «الخط محتاج
        // يكبر ويكون اوضح شويه زي اللي قولت عليهم قبل كدا» — فبقى نفس مقاس الدرج
        // [TS.drawerItem]، وبحبر النص [LocalPalette.text] مش لون الـprimary، وبوزن أثقل.
        val p = LocalPalette.current
        all.forEach { r ->
            OutlinedButton(
                onClick = { state.moreOpen = false; state.open(r) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text(
                    r.title,
                    style = TextStyle(
                        fontSize = TS.drawerItem,
                        fontWeight = FontWeight.SemiBold,
                        color = p.text
                    )
                )
            }
        }
    }
}

/** نوع الشاشة اللي الحركة بتتقرر عليه (`Motion.kt`). */
internal fun screenKindOf(r: Route): ScreenKind = when (r) {
    Route.Home -> ScreenKind.HOME
    is Route.PatientFile -> ScreenKind.PATIENT_FILE
    is Route.PrescriptionsFor -> ScreenKind.RX_OF_PATIENT
    Route.Accounts -> ScreenKind.ACCOUNTS
    Route.AccountsToday -> ScreenKind.ACCOUNTS_TODAY
    Route.Payments -> ScreenKind.PAYMENTS
    Route.Reports -> ScreenKind.REPORTS
    Route.Expenses -> ScreenKind.EXPENSES
    Route.Supplies -> ScreenKind.SUPPLIES
    else -> ScreenKind.OTHER
}

/** توزيع الشاشات — when شامل على sealed، مفيش مسار ميت. */
@Composable
fun Box2(state: AppState, instantMotion: Boolean = false) {
    val r = state.route
    // **حالة الشاشات بتتحفظ بين التنقلات** (١/١، شكوى التقطيع): `AnimatedContent`
    // بيتبني بـ`contentKey = route.id`، فكل تنقلة **بتفك الشاشة القديمة وتبني الجديدة
    // من الصفر** — كل `rememberSaveable` (الفلاتر، التاب المفتوح، نص البحث، موضع
    // التمرير المحفوظ) بيرجع لأوله، والقراية من المخزن بتتعاد. `SaveableStateHolder`
    // بيرجّع حالة كل مسار زي ما كانت، زي `NavHost` بالظبط.
    //
    // **مش بيمنع إعادة البناء** — بيمنع ضياع الحالة. تقليل الشغل نفسه بييجي من
    // تقليل القراءات والمستمعين، وده شغل منفصل.
    val screenStates = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    // مسافة الانزلاق بالبكسل مرة واحدة، مش جوه الحركة: `transitionSpec` مش composable
    // فمابيقراش الكثافة.
    // مسافة الانزلاق من الثيم: ثيم «جريء» بيمشي على صفر (ظهور بدون انزلاق)،
    // والباقي بيمشي على مسافة التطبيق الحالية أو أقل.
    val skinMotion = com.drbadr.myclinic.ui.skins.LocalMotion.current
    val slidePx = with(androidx.compose.ui.platform.LocalDensity.current) {
        skinMotion.slideDp.dp.roundToPx()
    }
    // منحنى الحركة من الثيم (`Skin.easing`) — نفس اللي في الدرج.
    val skinEase = com.drbadr.myclinic.ui.skins.LocalSkin.current.easing
    val ease = androidx.compose.animation.core.CubicBezierEasing(
        skinEase?.x1 ?: Motion.BEZIER_X1, skinEase?.y1 ?: Motion.BEZIER_Y1,
        skinEase?.x2 ?: Motion.BEZIER_X2, skinEase?.y2 ?: Motion.BEZIER_Y2
    )
    // الشاشات بتدخل بدل ما تظهر فجأة.
    //
    // `AnimatedContent` بيكوّن الشاشة الجديدة في أول فريم وبيحرّكها فوق القديمة،
    // فالحركة مابتأخّرش أي بيانات: اللي بيتحرك هو الطبقة، مش القراية. القرار كله
    // في `Motion.plan` (أرقام SPEC 2.7) والاختبار بيقيسه من غير جهاز.
    androidx.compose.animation.AnimatedContent(
        targetState = r,
        contentKey = { it.id },
        transitionSpec = {
            val from = screenKindOf(initialState)
            val to = screenKindOf(targetState)
            // الرجوع من شاشة تفاصيل بيتعكس في الاتجاه (SPEC 2.7: «الرجوع بالعكس»).
            val back = from.isDetail && !to.isDetail
            val m = Motion.plan(from = from, to = to, back = back, instant = instantMotion, motion = skinMotion)
            val enter: androidx.compose.animation.EnterTransition = when (m.kind) {
                // مفيش حركة: الشاشة بترسم كاملة في أول فريم.
                MotionKind.NONE -> androidx.compose.animation.EnterTransition.None
                // ملف المريض بيفتح من الكارت: بيكبر، مش بينزلق.
                MotionKind.OPEN_FROM_CARD -> androidx.compose.animation.fadeIn(
                    animationSpec = androidx.compose.animation.core.tween(m.durationMs, easing = ease),
                    initialAlpha = m.enterAlpha
                ) + androidx.compose.animation.scaleIn(
                    animationSpec = androidx.compose.animation.core.tween(m.durationMs, easing = ease),
                    initialScale = m.enterScale,
                    // **من النقطة اللي اتلمست**، مش من مركز الشاشة: دي الحركة اللي
                    // الدكتور بيحكم بيها («كارت المريض وهو بيفتح على الملف»).
                    transformOrigin = state.tapOrigin
                )
                // شاشة فيها رقم فلوس: الشفافية بس — الرقم في مكانه من أول فريم.
                MotionKind.FADE -> androidx.compose.animation.fadeIn(
                    animationSpec = androidx.compose.animation.core.tween(m.durationMs, easing = ease),
                    initialAlpha = m.enterAlpha
                )
                MotionKind.SLIDE -> androidx.compose.animation.fadeIn(
                    animationSpec = androidx.compose.animation.core.tween(m.durationMs, easing = ease),
                    initialAlpha = m.enterAlpha
                ) + androidx.compose.animation.slideInHorizontally(
                    animationSpec = androidx.compose.animation.core.tween(m.durationMs, easing = ease)
                ) { m.direction * slidePx }
            }
            val exit: androidx.compose.animation.ExitTransition = when (m.kind) {
                MotionKind.NONE -> androidx.compose.animation.ExitTransition.None
                MotionKind.SLIDE -> androidx.compose.animation.fadeOut(
                    animationSpec = androidx.compose.animation.core.tween(m.exitMs)
                ) + androidx.compose.animation.slideOutHorizontally(
                    animationSpec = androidx.compose.animation.core.tween(m.exitMs)
                ) { -m.direction * slidePx / 2 }
                else -> androidx.compose.animation.fadeOut(
                    animationSpec = androidx.compose.animation.core.tween(m.exitMs)
                )
            }
            // **مفيش `sizeTransform`.** مقاس الحاوية المتحرك كان بيعيد قياس الشاشة
            // الجديدة وهي داخلة، والشاشة اللي في نص الحركة كانت بتتقص على المقاس
            // الوسيط — ده «الشاشة النص مرسومة» بعينه.
            //
            // البناء مباشر مش `togetherWith` + تعديل: `sizeTransform` سيتّرها internal
            // في مكتبة Compose، والـconstructor هو الطريق العمومي الوحيد لـnull.
            androidx.compose.animation.ContentTransform(enter, exit, 0f, null)
        },
        label = "screen"
    ) { target ->
        ScreenHost(target.id, state) {
          screenStates.SaveableStateProvider(target.id) {
            // **بوابة واحدة لكل الشاشات المتثيمة**: الثيم الافتراضي بيروح للشاشات القديمة
            // بالحرف، وأي ثيم تاني بيروح للنسخة المتثيمة. مفيش شاشة بتعرف نفسها بالاسم.
            val themed = com.drbadr.myclinic.ui.skins.LocalSkin.current.id !=
                com.drbadr.myclinic.ui.skins.Skins.DEFAULT_ID
            when (target) {
                // **الرئيسية المتثيمة** لما فيه ثيم مختار. الافتراضي بيروح للشاشة القديمة
                // بالحرف — نفس بوابة كل الشاشات المتثيمة التانية (`skin.id != DEFAULT_ID`).
                Route.Home ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedHomeScreen(state)
                    else HomeScreen(state)
                Route.Bookings ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedBookingsScreen(state)
                    else BookingsScreen(state)
                Route.Patients ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedPatientsScreen(state)
                    else PatientsScreen(state)
                is Route.PatientFile ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedPatientFileScreen(state, target.patientId)
                    else PatientScreen(state, target.patientId)
                Route.Accounts ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedAccountsScreen(state)
                    else AccountsScreen(state)
                Route.AccountsToday ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedAccountsScreen(state, todayMode = true)
                    else AccountsScreen(state, todayMode = true)
                // **الشاشة القديمة هي اللي بتشتغل** (قرار الدكتور ٢/١): «طالما قلت
                // هي نسخة جديدة من الشاشة دي فرجّع له النسخة القديمة». الشاشة
                // المتثيمة الجديدة (`ThemedPaymentsScreen`) بتقع على بياناته
                // الحقيقية، والقديمة شغالة عنده من شهور. الملف **مش متمسوح** —
                // بيتصلّح لما يبقى معانا الـtrace، وساعتها التوجيه يرجع.
                Route.Payments -> PaymentsScreen(state)
                // **الفواتير على كل الثيمات** (٢/١): الثيم الافتراضي كان بيفتح شاشة
                // المدفوعات مكانها — يعني تاب «الفواتير» بيودّي لمكان تاني. الشاشة
                // الوحيدة المكتوبة هي المتثيمة، وبتقرا اللوحة من `LocalSkin`، فبتشتغل
                // على الأساسي كمان. مفيش TODO هنا: ده السلوك المطلوب.
                Route.Invoices -> com.drbadr.myclinic.ui.themed.ThemedInvoicesScreen(state)
                // «المالية»: تابين فرعيين جوه شاشة واحدة.
                Route.Finance -> com.drbadr.myclinic.ui.FinanceScreen(state)
                Route.Expenses ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedExpensesScreen(state)
                    else ExpensesTab(state)
                // الشاشة المبنية (استورات، رصيد كل استور، الطلب والوصول، رسالة الواتساب،
                // دفعات الاستور بمصروفها) هي اللي بتفتح — كانت ميتة والقايمة القديمة هي اللي بتظهر.
                Route.Supplies ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedSuppliesScreen(state)
                    else SuppliesTab(state)
                Route.Prescriptions ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedPrescriptionScreen(state)
                    else PrescriptionsTab(state)
                is Route.PrescriptionsFor ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedPrescriptionScreen(state)
                    else PrescriptionsTab(state)
                Route.Reports ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedReportsScreen(state)
                    else ReportsScreen(state)
                Route.Settings ->
                    if (themed) com.drbadr.myclinic.ui.themed.ThemedSettingsScreen(state)
                    else SettingsPage(state)
                Route.QrDownload -> QrDownloadPage(state)
                Route.Notifications -> NotificationsPage(state)
                Route.DiagnosticsScreen -> DiagnosticsPage(state)
                Route.FirstRun -> FirstRunScreen(state)
            }
          }
        }
    }
}

@Composable
// مهجور: شاشة الدخول الحقيقية في ui/auth/SignInScreen.kt — MyClinicApp بيستخدمها.
// السطر ده بيتشال بعد ما الشاشة تبقى خضرا على الأجهزة.
fun LoginScreen(state: AppState) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    // رسالة الشاشة: رفض الهوية (مفيش عضوية/دور مش معروف) بيتقال زي ما هو.
    val identityMessage = when (val i = state.identity) {
        is IdentityState.Inactive -> "حسابك لسه مش مفعّل. كلّم الدكتور يفعّله من الإعدادات"
        is IdentityState.Failed -> i.cause
        IdentityState.SignedOut -> null
        else -> null
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("app:2")).screenBottomInset().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("My clinic", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text("عيادة دكتور محمود سعيد بدر", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; error = null },
            label = { Text("الإيميل") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth().testTag("signin_email")
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; error = null },
            label = { Text("الباسورد") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth().testTag("signin_password")
        )
        Spacer(Modifier.height(16.dp))

        val shown = error ?: identityMessage
        if (shown != null) {
            Text(shown, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(10.dp))
        }
        if (busy) Text("بندخل…", style = MaterialTheme.typography.bodyMedium)

        Button(
            enabled = !busy && email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth().testTag("signin_button"),
            onClick = {
                busy = true
                error = null
                scope.launch {
                    // مفيش باسورد بيتخزن: Firebase بس هو اللي بيعرف الباسورد، والتوكن هو الجلسة.
                    val failure = try {
                        val result = Cloud.auth().signInWithEmailAndPassword(email.trim(), password).await()
                        val user = result.user
                        if (user == null) {
                            "الدخول رجع من غير حساب"
                        } else {
                            val id = IdentityReader.load(user.uid, user.email ?: email.trim())
                            if (shouldStartSession(id)) {
                                state.beginAccount(user.uid)
                                state.onSignedIn(id)
                                null
                            } else {
                                state.identity = id
                                null
                            }
                        }
                    } catch (e: Exception) {
                        // الشاشة دي مهجورة، لكن النسخة القديمة من الرسائل كانت لسه بتقول
                        // «مفيش حساب بالإيميل ده» — نفس التسريب اللي اتصلّح في
                        // `ui/auth/SignInScreen`. نسخة واحدة للرسائل، ومفيش فرع بيعلن
                        // وجود حساب (مراجعة ١/١).
                        com.drbadr.myclinic.core.AuthMessages.signIn(e.message ?: "")
                    }
                    error = failure
                    busy = false
                }
            }
        ) { Text("دخول") }
    }
}


/** بيفتح محفّز البصمة لوحده أول ما الشاشة تتقفل. */
@Composable
private fun AutoUnlock(state: AppState) {
    val activity = androidx.compose.ui.platform.LocalContext.current as? androidx.fragment.app.FragmentActivity
    var asked by remember { mutableStateOf(false) }
    LaunchedEffect(state.locked, state.identity) {
        if (!state.locked || asked) return@LaunchedEffect
        if (activity == null) return@LaunchedEffect
        val mode = state.bioMode ?: return@LaunchedEffect
        if (!canUseBiometric(activity, mode)) return@LaunchedEffect
        asked = true
        // الفتح من هنا لازم يمر بنفس مسار فتح الباسورد: `onUnlocked` هو اللي بيطبّق
        // `pendingAfterUnlock`. السطر القديم كان بيحط `locked = false` على طول، فاللي
        // دوس على شاشة تحت القفل وفتح بالبصمة كان بيوصل للرئيسية بدل الشاشة اللي طلبها —
        // عكس SPEC §3.3 و REQUIREMENTS #6. المسارين بقوا واحد.
        promptBiometric(activity, mode, onOk = { state.onUnlocked() }, onFail = { /* الباسورد زي ما هو */ })
    }
}

/**
 * سؤال الاسم مرة واحدة.
 *
 * بيظهر بس لما الهوية تبقى [IdentityState.Ready] واسمها فاضي — يعني الحساب موجود
 * والصلاحيات اتقرت، الناقص هو الاسم بس. الحفظ بيكتب `name` على مستند العضوية
 * (`SettingsStore.setUserName`)، وبعده:
 *  - `PresenceHeartbeat` بيبعت `who.name` في نبضة الحضور (اسم المساعد في تنبيه النشاط)،
 *  - و`EventPoster.userName` بيقرا نفس الحقل لسطر `by` في السجل.
 * يعني كتابة واحدة، والتلاتة بيقروا منها.
 *
 * حقل واحد ونص عربي وزر واحد: مفيش أي تغيير تاني في مسار الدخول.
 */
@Composable
private fun NamePrompt(state: AppState, ready: IdentityState.Ready) {
    val p = LocalPalette.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var text by remember(ready.uid) { mutableStateOf("") }
    var saving by remember(ready.uid) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    GlassAlertDialog(
        onDismissRequest = { /* مفيش إغلاق: الاسم مطلوب عشان التنبيهات تقول مين */ },
        title = { Text("اسمك إيه؟") },
        text = {
            Column {
                Text(
                    "الاسم ده هو اللي بيظهر في تنبيهات نشاط المساعدين وفي سطر «بواسطة» في السجل.",
                    style = TextStyle(fontSize = TS.meta, color = p.muted)
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text("الاسم") },
                    modifier = Modifier.fillMaxWidth().testTag("name_prompt_field")
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = text.isNotBlank() && !saving,
                onClick = {
                    val name = text.trim()
                    if (name.isBlank()) return@TextButton
                    saving = true
                    scope.launch {
                        // على الجهاز الأول: قاعدة السحابة بتمنع غير الأدمن، فالاسم لازم
                        // يبقى محفوظ محليًا وإلا الحوار بيرجع كل فتحة.
                        IdentityCache.saveName(ctx, ready.uid, name)
                        SettingsStore.setUserName(ready.uid, name)
                        // الهوية في الذاكرة: الهيدر والتنبيهات بيقروا منها على طول.
                        state.identity = ready.copy(name = name)
                        state.bumpRevision()
                        saving = false
                    }
                }
            ) { Text(if (saving) "بيتحفظ…" else "حفظ") }
        }
    )
}

/**
 * «بندخل…» — الشاشة اللي بتقف مكان شاشة الدخول **بس** لما الجلسة المحفوظة لسه بتتحل.
 *
 * مفيش فيها ولا خانة: اللي داخل مش محتاج يكتب حاجة، واللي مش داخل هيتحوّل لشاشة الدخول
 * في أول ما القراية تقول `SignedOut`. مفيش بيانات ولا أرقام — الشكل بس.
 */
/**
 * **شاشة الفتح** (٢ يناير ٢٠٢٧): الشعار واسم العيادة على خلفية اللوحة.
 *
 * مفيش فيها مؤقّت ولا لمس: مدة عرضها بتتحدد من اللي برّا (`App` بيشيلها أول ما
 * الهوية تتحل، وبسقف ١٠٠٠ms). النسخة القديمة كان فيها `pointerInput` بياكل أول
 * دوسة، وكانت ثابتة ١١٥٠ms — الاتنين اتشالوا.
 */
@Composable
fun Splash() {
    val p = LocalPalette.current
    androidx.compose.foundation.layout.Box(
        // **تاج للاختبار**: الصور كانت بتصطاد شاشة الفتح لأن فريمين متطابقين
        // (شاشة ساكنة) بيخلّوا كاشف «استقرّت الشاشة» يكتبها. الاختبار بقى
        // بيستنى التاج ده يختفي قبل أي لقطة.
        Modifier.fillMaxSize().background(p.bg).testTag("splash"),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(com.drbadr.myclinic.R.mipmap.ic_fg),
                contentDescription = null,
                modifier = Modifier.size(88.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(22.dp))
                    .background(androidx.compose.ui.res.colorResource(com.drbadr.myclinic.R.color.ic_bg))
                    .padding(8.dp)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                "عيادة د. محمود بدر",
                style = TextStyle(fontSize = TS.h2, fontWeight = FontWeight.Bold, color = p.text)
            )
        }
    }
}

@Composable
fun ResumingSession() {
    val p = LocalPalette.current
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxSize().background(p.bg).testTag("resuming_session"),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            androidx.compose.material3.CircularProgressIndicator(color = p.primary)
            Spacer(Modifier.height(12.dp))
            Text("بندخل…", style = TextStyle(fontSize = TS.body, color = p.muted))
        }
    }
}

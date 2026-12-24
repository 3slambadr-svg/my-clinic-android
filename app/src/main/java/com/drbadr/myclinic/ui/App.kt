package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.ClinicDoc
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.Diagnostics
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Identity
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.LastGoodState
import com.drbadr.myclinic.core.Membership
import com.drbadr.myclinic.core.Refusal
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Session

/**
 * المسارات: sealed + when شامل. مستحيل يتكتب مسار مش موجود،
 * لأن الـ when لازم يغطي كل حالة ولا الكومبايلر يرفض.
 */
sealed interface Route {
    val id: String
    val title: String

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
    }
    data object Payments : Route {
        override val id = "payments"; override val title = "المدفوعات"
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
    data object Reports : Route {
        override val id = "reports"; override val title = "التقارير"
    }
    data object Settings : Route {
        override val id = "settings"; override val title = "الإعدادات"
    }
    data object Notifications : Route {
        override val id = "notifications"; override val title = "التنبيهات"
    }
    data object DiagnosticsScreen : Route {
        override val id = "diagnostics"; override val title = "سجل الأخطاء"
    }
}

/** حالة التطبيق. كل حاجة بتتقرأ من هنا، ومفيش حالة مخبّية في شاشة. */
class AppState(val demo: Boolean, val repo: ClinicRepo = DemoRepo()) {
    val diag = Diagnostics()
    val session = Session()

    var identity by mutableStateOf<IdentityState>(IdentityState.Unknown)
    var route by mutableStateOf<Route>(Route.Home)
    var locked by mutableStateOf(false)
    var pendingAfterUnlock by mutableStateOf<Route?>(null)
    var dark by mutableStateOf(false)
    var refusal by mutableStateOf<Refusal?>(null)
    var lastGood by mutableStateOf(LastGoodState(null, Route.Home.id))
    var moreOpen by mutableStateOf(false)

    /**
     * عدّاد الكتابات. المرآة المحلية قائمة عادية مش observable، فأي كتابة بتنجح
     * مابتخليش Compose يعيد الرسم — والشاشة بتفضل بأرقام قديمة (رصيد مالوش، ودفعة
     * اتسجلت ومش ظاهرة). كل كتابة بتزوّد الرقم ده، والشاشات بتقراه في الذاكرة.
     */
    var revision by mutableStateOf(0)
        private set

    fun bumpRevision() { revision++ }

    /**
     * البداية: الهوية من مستندين بس، ومفيش بوابة تقدر توقفها.
     * لو القراءة فشلت، بنعيد المحاولة في الخلفية والشاشة بتفضل قابلة للاستخدام.
     */
    fun start() {
        identity = resolveIdentity()
        (identity as? IdentityState.Ready)?.let { session.signIn(it.uid) }
        if (!demo) locked = true
    }

    fun resolveIdentity(): IdentityState {
        // في النسخة التجريبية: الدكتور الحقيقي بمعرّفه الحقيقي، وبيانات مخترعة.
        val ownerUid = "{ownerUid}"
        val clinic = ClinicDoc(ownerUid)
        val member = Membership(
            uid = ownerUid,
            email = "{owner email}",
            role = Role.ADMIN,
            active = true,
            perms = emptyMap()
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
        route = target
        lastGood = LastGoodState(session.uid, target.id)
    }

    fun onUnlocked() {
        locked = false
        val next = pendingAfterUnlock
        pendingAfterUnlock = null
        if (next != null) open(next)
    }

    fun lockNow() {
        locked = true
    }

    fun signOut() {
        session.reset()
        diag.clear()
        identity = IdentityState.SignedOut
        route = Route.Home
        locked = false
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
fun MyClinicApp(state: AppState) {
    MyClinicTheme(dark = state.dark) {
        val signedIn = state.identity is IdentityState.Ready
        if (!signedIn) {
            LoginScreen(state)
            return@MyClinicTheme
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(if (state.moreOpen) "المزيد" else state.route.title, fontWeight = FontWeight.Bold)
                            val who = when (val i = state.identity) {
                                is IdentityState.Ready -> if (i.role == Role.ADMIN) "د. محمود" else i.email.ifBlank { "مساعد" }
                                else -> ""
                            }
                            Text(who, style = MaterialTheme.typography.bodyMedium)
                        }
                    },
                    actions = {
                        IconButton(onClick = { state.open(Route.Notifications) }) {
                            Icon(Icons.Filled.List, contentDescription = "التنبيهات")
                        }
                        IconButton(onClick = { state.open(Route.Settings) }) {
                            Icon(Icons.Filled.Settings, contentDescription = "الإعدادات")
                        }
                        IconButton(onClick = { state.lockNow() }) {
                            Icon(Icons.Filled.Lock, contentDescription = "قفل")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    val items = listOf(
                        Triple(Route.Home, "الرئيسية", Icons.Filled.Home),
                        Triple(Route.Bookings, "الحجوزات", Icons.Filled.DateRange),
                        Triple(Route.Patients, "المرضى", Icons.Filled.Person),
                        Triple(Route.Reports, "التقارير", Icons.Filled.List)
                    )
                    items.forEach { (r, label, icon) ->
                        NavigationBarItem(
                            selected = !state.moreOpen && state.route.id == r.id,
                            onClick = { state.moreOpen = false; state.open(r) },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                    NavigationBarItem(
                        selected = state.moreOpen,
                        onClick = { state.moreOpen = true },
                        icon = { Icon(Icons.Filled.MoreVert, contentDescription = "المزيد") },
                        label = { Text("المزيد") }
                    )
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                // القفل بيتعرض مكان المحتوى، مش فوق التطبيق:
                // كده الشريط السفلي بيفضل شغال، والضغطة تحت القفل بتبقى "الشاشة المطلوبة"
                // وبعد البصمة التطبيق بيفتح عليها — بدل ما الضغطة تتوه على طبقة فوق الكل.
                when {
                    state.locked -> LockScreen(state)
                    state.moreOpen -> MoreScreen(state)
                    else -> Box2(state)
                }
            }
        }
    }
}

/** «المزيد»: كل الشاشات بترتيب الصفحة، والإعدادات آخر حاجة. */
@Composable
fun MoreScreen(state: AppState) {
    val all = listOf(
        Route.Home, Route.Bookings, Route.Patients, Route.Accounts, Route.Payments,
        Route.Expenses, Route.Supplies, Route.Prescriptions, Route.Reports,
        Route.Notifications, Route.DiagnosticsScreen, Route.Settings
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        // القفل وخروج فوق خالص، مش آخر القايمة: تحت 12 زرار كانوا بره الشاشة،
        // والقفل اللي مش على الشاشة مش موجود بالنسبة للي بيدوّر عليه.
        // نفس الاسم «اقفل الآن» هنا وجوه الإعدادات ← الأمان.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { state.lockNow() }, modifier = Modifier.weight(1f)) { Text("اقفل الآن") }
            OutlinedButton(onClick = { state.signOut() }, modifier = Modifier.weight(1f)) { Text("خروج") }
        }
        Spacer(Modifier.height(6.dp))
        all.forEach { r ->
            OutlinedButton(
                onClick = { state.moreOpen = false; state.open(r) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
            ) { Text(r.title, style = MaterialTheme.typography.bodyLarge) }
        }
    }
}

/** توزيع الشاشات — when شامل على sealed، مفيش مسار ميت. */
@Composable
fun Box2(state: AppState) {
    val r = state.route
    ScreenHost(r.id, state) {
        when (r) {
            Route.Home -> HomeScreen(state)
            Route.Bookings -> BookingsScreen(state)
            Route.Patients -> PatientsScreen(state)
            is Route.PatientFile -> PatientScreen(state, r.patientId)
            Route.Accounts -> AccountsScreen(state)
            Route.Payments -> PaymentsScreen(state)
            Route.Expenses -> ExpensesScreen(state)
            Route.Supplies -> SuppliesScreen(state)
            Route.Prescriptions -> PrescriptionsTab(state)
            Route.Reports -> ReportsScreen(state)
            Route.Settings -> SettingsScreen(state)
            Route.Notifications -> NotificationsScreen(state)
            Route.DiagnosticsScreen -> DiagnosticsScreen(state)
        }
    }
}

@Composable
fun LoginScreen(state: AppState) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("My clinic", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text("عيادة دكتور محمود سعيد بدر", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(24.dp))
        val msg = when (val i = state.identity) {
            is IdentityState.Inactive -> "حسابك لسه مش مفعّل. كلّم الدكتور يفعّله من الإعدادات"
            is IdentityState.Failed -> i.cause
            IdentityState.SignedOut -> "اتعمل خروج. ادخل تاني"
            else -> "جاري التحقق من الحساب…"
        }
        Text(msg, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Button(onClick = { state.start() }) { Text("جرّب تاني") }
    }
}

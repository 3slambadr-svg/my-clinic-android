package com.drbadr.myclinic.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.drbadr.myclinic.ui.FirstRunCard
import com.drbadr.myclinic.ui.GlassAlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.biometric.BiometricManager
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.BuildConfig
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.AlertLog
import com.drbadr.myclinic.core.Cloud
import com.drbadr.myclinic.core.Diag
import com.drbadr.myclinic.core.DownloadLink
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.ui.BioMode
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.QrCode
import com.drbadr.myclinic.core.Presence
import com.drbadr.myclinic.core.PresenceText
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.SettingsStore
import com.drbadr.myclinic.core.SyncTone
import com.drbadr.myclinic.core.SyncWorker
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.syncBadge
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ThemeMode
import com.drbadr.myclinic.ui.bioProbe
import com.drbadr.myclinic.ui.bioProbeText
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.screenBottomInset
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.WeightBold
import com.drbadr.myclinic.core.Drug
import com.drbadr.myclinic.ui.RxStore
import kotlinx.coroutines.launch
import java.time.Instant
import com.drbadr.myclinic.ui.rememberKeptScroll

/**
 * شاشة «الإعدادات» — آخر تاب، والقاعدة الحاكمة من SPEC §4.12:
 *
 *   تاب الإعدادات بيفتح **دايمًا**، حتى لو الهوية لسه بتتحدد أو باقي الشاشات مرفوضة،
 *   لأن جواه الحاجة اللي بتصلّح الرفض (المزامنة، سجل الأخطاء، الخروج). الأقسام اللي
 *   محتاجة مدير بتظهر «بنتأكد من حسابك…» لحد ما الهوية تستقر، وبعدها تفتح أو تقول
 *   السبب وجنبه زرار يصلّحه.
 *
 * الترتيب والكلام من التطبيق القديم (`SettingsPage.java`) و`SPEC §4.12`، وبفرق واحد
 * مقصود: قسم «الإشعارات» اتشال من الإعدادات بقراره 23/12 — الإشعارات شاشة مستقلة.
 */
@Composable
fun SettingsPage(state: AppState) {
    val ctx = LocalContext.current
    val p = LocalPalette.current
    val ready = state.identity as? IdentityState.Ready
    val isAdmin = ready?.role == Role.ADMIN
    val canPrices = state.identity.can("prices")
    val canSettings = state.identity.can("settings")
    val rev = state.revision
    val scope = rememberCoroutineScope()

    // دالة واحدة للرسائل السريعة. نوعها (String) -> Unit عشان تتبعت للكروت زي ما هي.
    val say: (String) -> Unit = { msg -> com.drbadr.myclinic.ui.FloatToast.show(ctx, msg) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("settingspage:1")).screenBottomInset()) {

        // ---------- 1) حسابي ----------
        SettingsCard {
            SectionTitle("حسابي")
            when (val id = state.identity) {
                is IdentityState.Ready -> {
                    Line("مين داخل", id.email.ifBlank { id.uid })
                    Line("الدور", if (id.role == Role.ADMIN) "مدير" else "مساعد")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Pill("انت", p.primaryWeak, p.primaryDark)
                        Spacer(Modifier.height(0.dp))
                    }
                    CardHint("الحساب ده هو اللي التطبيق بيكتب باسمه.")
                }
                is IdentityState.Inactive -> {
                    Line("مين داخل", id.email)
                    Row { Pill("موقوف", p.dangerWeak, p.danger) }
                    CardHint("حسابك لسه مش مفعّل. كلّم الدكتور يفعّله من الإعدادات ← المستخدمين والصلاحيات.")
                }
                is IdentityState.Failed -> {
                    CardHint("مش قادر أتأكد من حسابك: ${id.cause}")
                }
                IdentityState.SignedOut -> CardHint("مفيش حساب داخل.")
                IdentityState.Unknown -> CardHint("بنتأكد من حسابك…")
            }
            if (state.identity !is IdentityState.Ready) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GhostBtn("جرّب تاني") { state.open(Route.Home) }
                    GhostBtn("تسجيل الخروج") { state.signOut() }
                }
            }
        }

        // ---------- 2) المزامنة السحابية ----------
        SyncCard(state, ctx, isAdmin, ready?.uid, rev, say)

        // ---------- 3) بيانات العيادة (مدير) ----------
        if (isAdmin) ClinicCard(state, ctx, rev, say)

        // ---------- 4) المظهر ----------
        SettingsCard {
            SectionTitle("المظهر")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SegBtn("☀️ فاتح", state.themeMode == ThemeMode.LIGHT) { state.themeMode = ThemeMode.LIGHT }
                SegBtn("🌙 ليلي", state.themeMode == ThemeMode.DARK) { state.themeMode = ThemeMode.DARK }
            }
            // «حسب النظام» في سطر لوحده: تلات شيبس في سطر واحد بتتقص عند خط 2.0
            // (الفحص بيمشي على الإعدادات بالخط الكبير).
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SegBtn("📱 حسب النظام", state.themeMode == ThemeMode.SYSTEM) { state.themeMode = ThemeMode.SYSTEM }
            }
        }

        // ---------- 5) كلمة السر ----------
        PasswordCard(state, ctx, ready?.email ?: "", say, scope)

        // ---------- 6) الأمان ----------
        SecurityCard(state, ctx, say)

        // ---------- 6ب) الإشعارات ----------
        // الدكتور ١/١: «يعرف الإشعارات شغالة إزاي؟» — الحالة من النظام نفسه، والمدخل
        // لشاشة الإشعارات اللي فيها زرار السماح. متاح لكل حساب.
        NotificationsCard(state)

        // ---------- 6ج) الإعداد الأولي (٢ يناير ٢٠٢٧) ----------
        // الشاشة بتظهر مرة واحدة أول فتح، وبعدها المدخل بيبقى الصف ده. الحالة بتتقري
        // من النظام كل مرة، فلو صلاحية اتقفلت من إعدادات الموبايل الصف بيقول «ناقص».
        FirstRunCard(state)

        // ---------- 7) المستخدمين والصلاحيات (مدير) ----------
        // **مخفية عن المساعد بالكامل** (الدكتور ١/١): «المفروض تكون صفحة الإعدادات
        // عند المساعدين والمدير واحد، بس ميظهرش عن المساعدين الحاجات اللي المفروض
        // يتحكم فيها المدير». قبل كده كانت بتظهر كارت رمادي «مش مسموح» — يعني الصف
        // موجود والمساعد بيدوسه فيلاقي رفض. دلوقتي مفيش صف خالص.
        if (isAdmin) UsersCard(state, ctx, ready?.uid ?: "", say)

        // ---------- 8) الخدمات والأسعار ----------
        // **الخدمات والأسعار تظهر لكل حساب، والتعديل للمدير بس** (الدكتور ١/١):
        // «`prices` مش بقى يظهر/يختفي — بقى قراية/تعديل». فالمفتاح ما بقاش بوابة
        // ظهور؛ الإضافة والتعديل والحذف هي اللي بتتحجب (`canEdit = isAdmin`).
        ServicesCard(state, ctx, rev, say, canEdit = isAdmin)

        // **كارت الأدوية لصاحب مفتاح `settings` بس** (٢ يناير ٢٠٢٧، قرار الأب بعد
        // فحص S17: «المساعد مش المفروض يشوف قايمة الأدوية وأسعارها من الإعدادات»).
        // كان بيترسم لكل حساب (تعليق ١/١: «القايمة بتتشاف والإضافة للمدير») — وده
        // اللي الفحص الساكن مسكه: `assistant_reach_is_gated`.
        if (isAdmin || canSettings) MedicinesCard(state, rev, say)

        // ---------- 9) قائمة الأدوية (فوق، مع الخدمات والأسعار) ----------

        // ---------- 10) النسخ الاحتياطي والاسترجاع ----------
        // النسخ الاحتياطي والاسترجاع: الكارت ده بيقرا العيادة كلها ويرفعها، والاسترجاع
        // بيكتب على المرضى والحجوزات والدفعات والمصروفات. مش لكل حساب.
        // **درايف والنسخ الاحتياطي: أدمن بس** (قرار الدكتور ١/١ في جدول الصلاحيات:
        // «درايف والنسخ الاحتياطي — أدمن»). قبل كده كان `isAdmin || canSettings`،
        // يعني مساعد عنده مفتاح `settings` كان بيشوف الرفع والاسترجاع.
        if (isAdmin) BackupCard(state)

        // ---------- 11) سجل الأخطاء ----------
        // نفس مفتاح الدرج (`settings`): قبل كده الكارت كان بيترسم لكل حساب بينما
        // الصف في الدرج محجوب بنفس المفتاح — تناقض بين مكانين لنفس الصلاحية.
        // **سجل الأخطاء لكل الحسابات** (الدكتور ١/١: «يظهر عند الاتنين»).
        DiagnosticsCard(state, ctx, say)

        // ---------- 11ب) رمز التحميل: **اتشال من هنا** ----------
        // الدكتور ٣٠/١٢ 12:12: «الكيو ار في الاعدادات مرتين مش مره وحده شيل وحده منهم».
        // كان بيتنده مرتين: هنا، وتاني في آخر الصفحة تحت «منطقة خطر». فضل اللي في
        // الآخر زي ما طلب، واللي هنا اتشال من الجذر — مش مخفي ورا شرط.
        // (كارت تالت موجود في صفحة «رمز التحميل» اللي بتفتح من الدرج — دي شاشة تانية
        // مش الإعدادات، ومطلوبة.)

        // ---------- 12) الإصدار ----------
        // سطر الإصدار كان **بعد** «منطقة خطر»، فالقسم ده ماكانش آخر حاجة في الشاشة.
        // قراره ٢٧/١٢: «منطقة خطر آخر حاجة ومفيش بعدها حاجة» — فالسطر طلع فوقها.
        // اتنقل، ماتشالش: الإصدار لسه معروض زي ما هو.
        Text(
            (state.repo.clinicName() ?: "My clinic") + " · الإصدار " + BuildConfig.VERSION_NAME,
            style = TextStyle(fontSize = TS.secondary, color = p.muted),
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
        )

        // ---------- 13) الثيم ----------
        // الدكتور عايز «منطقة خطر» تفضل آخر حاجة، والثيمات تتحط قبلها مباشرة.
        // الكارت بيتبني من `Skins.ALL` لوحده، فإضافة ثيم مابتلمسش السطر ده.
        ThemeCard(state)

        // ---------- 14) منطقة خطر (مدير) — آخر كارت، مفيش بعده حاجة ----------
        if (isAdmin) DangerCard(state, ctx, say)

        // ---------- 14) رمز التحميل — آخر الإعدادات، تحت «منطقة خطر» (طلبه ٣٠/١٢) ----------
        // محتاج صلاحية «إظهار رمز التحميل»: الدكتور دايماً، والمساعد لما الدكتور يفتحها له.
        if (state.identity.can("qr")) QrCard(ctx, say)
    }
}

/**
 * الإشعارات: حالتها الحقيقية على الجهاز + مدخلها.
 *
 * الحالة بتتقرا من النظام (`areNotificationsEnabled` + إذن POST_NOTIFICATIONS على
 * أندرويد ١٣+)، مش من قيمة محفوظة في التطبيق — عشان تبقى حقيقة الجهاز اللي واقف
 * قدامه، زي ما الدكتور طلب: «الإشعارات: حالتها + زرار تشغيلها».
 *
 * مفيش منطق إذن مكرر هنا: زرار السماح وتفاصيله في `NotificationsPage` وحدها.
 */
@Composable
internal fun NotificationsCard(state: AppState) {
    val ctx = LocalContext.current
    val allowed = androidx.core.app.NotificationManagerCompat.from(ctx).areNotificationsEnabled() &&
        (android.os.Build.VERSION.SDK_INT < 33 ||
            androidx.core.content.ContextCompat.checkSelfPermission(
                ctx, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED)
    SettingsCard {
        SectionTitle("الإشعارات")
        Line("الإشعارات على الجهاز", if (allowed) "شغالة ✅" else "مقفولة ⛔")
        CardHint(
            if (allowed) "التنبيهات بتوصل حتى لو التطبيق مقفول."
            else "مقفولة من إعدادات الموبايل — افتحها من الشاشة اللي تحت."
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn(if (allowed) "افتح الإشعارات" else "شغّل الإشعارات") {
                state.open(Route.Notifications)
            }
        }
    }
}

/** قسم محتاج مدير: بيقول السبب وجنبه الزرار اللي بيصلّحه — ممنوع يختفي. */
@Composable
private fun AdminSectionReason(state: AppState, name: String) {
    val p = LocalPalette.current
    SettingsCard {
        SectionTitle(name)
        CardBody("الحساب ده مش مسموح له بـ«$name». الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات.")
        GhostBtn("روح للرئيسية") { state.open(Route.Home) }
    }
}

@Composable
internal fun SyncCard(
    state: AppState,
    ctx: Context,
    isAdmin: Boolean,
    uid: String?,
    rev: Int,
    say: (String) -> Unit
) {
    val p = LocalPalette.current
    var busy by remember { mutableStateOf(false) }
    val enabled = remember(rev) { SettingsStore.syncEnabled(ctx, uid) }
    // «تعديلات مستنية» من نفس العدّاد اللي الشريط بيقراه (`state.pendingQueue`)، مش
    // حساب تاني من `Outbox` بيتحسب مرة واحدة عند فتح الشاشة: الكارت كان بيفضل على
    // رقمه القديم بعد ما الطابور يتفضّى، وكان بيعدّ بنود حسابات تانية مع حساب الدكتور.
    val pending = state.pendingQueue
    // حالة الشبكة من النظام، ومصدرها واحد للتطبيق كله (`state.offline` بيتحدّث من
    // مستمع واحد في `MyClinicApp`) — مش من آخر مزامنة ناجحة ولا من فتحة التطبيق.
    val online = !state.offline
    // السبب بيتقرا من الطابور: الشارة كانت بتقول «بيزامن…» والسحابة مقفولة بالحصة،
    // والكارت بيقول «مستني يطلع» من غير ما يقول ليه.
    val badge = syncBadge(Cloud.isReady(), enabled, online, pending, com.drbadr.myclinic.core.Outbox.lastFailureCode)
    val lastMine = remember(rev) { SettingsStore.lastSyncAt(ctx, uid) }
    val lastWorker = remember(rev) {
        uid?.let { u ->
            listOf("bookings", "payments", "patients").mapNotNull {
                SyncWorker.lastSync(ctx, u, it)
            }.maxOrNull()
        }
    }

    SettingsCard {
        HeadRow("المزامنة السحابية") {
            // اللون والنص من `syncBadge` — نفس الحالة اللي بتتشرح في السطر اللي تحتها.
            val tone = when (badge.tone) {
                SyncTone.LOCAL -> Pair(p.surface2, p.muted)
                SyncTone.OFF -> Pair(p.warnWeak, p.warn)
                SyncTone.OFFLINE -> Pair(p.warnWeak, p.warn)
                SyncTone.BUSY -> Pair(p.primaryWeak, p.primaryDark)
                SyncTone.OK -> Pair(p.okWeak, p.ok)
            }
            Pill(badge.label, tone.first, tone.second)
        }
        Line("آخر مزامنة", when {
            lastMine > 0 -> Fmt.dateTime(Instant.ofEpochMilli(lastMine))
            !lastWorker.isNullOrBlank() -> Fmt.stamp(lastWorker).ifBlank { "لسه ما اتزامنتش" }
            else -> "لسه ما اتزامنتش"
        })
        Line("تعديلات مستنية", if (pending == 0) "مفيش" else "$pending")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn(if (busy) "بيزامن…" else "زامن دلوقتي", enabled = !busy && Cloud.isReady()) {
                busy = true
                Outbox.schedule()
                val repo = state.repo as? FirestoreRepo
                if (repo == null) {
                    busy = false
                    say("مفيش مستودع سحابي في النسخة دي")
                } else {
                    repo.loadAll { ok, err ->
                        state.noteRead(ok)
                        busy = false
                        if (ok) {
                            SettingsStore.markSynced(ctx, uid)
                            state.bumpRevision()
                            say("اتزامن")
                        } else {
                            // دوسة «زامن دلوقتي» فشلت: الدكتور طلبها بنفسه، فبيتبلّغ
                            // بالرسالة اللي قدامه وكمان بإشعار — لو الشاشة اتقفل وهو
                            // مش واخد باله، الفشل مايتوهش.
                            com.drbadr.myclinic.core.Diag.record(
                                Guards.SYNC,
                                err ?: "مزامنة فشلت",
                                "اتعرضت الرسالة للدكتور",
                                alert = true
                            )
                            state.bumpRevision()
                            say("المزامنة فشلت — السبب في سجل الأخطاء")
                        }
                    }
                }
            }
        }
        if (isAdmin) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SegBtn("شغالة", enabled) { if (!enabled) { SettingsStore.setSyncEnabled(ctx, uid, true, state.diag); state.bumpRevision() } }
                SegBtn("موقوفة", !enabled) { if (enabled) { SettingsStore.setSyncEnabled(ctx, uid, false, state.diag); state.bumpRevision() } }
            }
        } else {
            CardHint("الدكتور يقدر يشغّلها أو يوقفها.")
        }
    }
}

@Composable
internal fun ClinicCard(state: AppState, ctx: Context, rev: Int, say: (String) -> Unit) {
    var name by remember(rev) { mutableStateOf(state.repo.clinicName() ?: "") }
    var phone by remember(rev) { mutableStateOf(state.repo.clinicPhone() ?: "") }
    var address by remember(rev) { mutableStateOf(state.repo.clinicAddress() ?: "") }
    var hours by remember(rev) { mutableStateOf(state.repo.clinicHours() ?: "") }
    var note by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }

    SettingsCard {
        SectionTitle("بيانات العيادة")
        Field("اسم العيادة", name, { name = it })
        Field("التليفون", phone, { phone = it }, KeyboardType.Phone)
        Field("العنوان", address, { address = it })
        Field("المواعيد", hours, { hours = it })
        note?.let { CardHint(it) }
        PrimaryBtn(if (busy) "بيحفظ…" else "حفظ بيانات العيادة", enabled = !busy && name.isNotBlank()) {
            if (name.isBlank()) { say("اكتب اسم العيادة"); return@PrimaryBtn }
            busy = true
            SettingsStore.saveClinic(name, phone, address, hours) { receipt, err ->
                busy = false
                note = when (receipt.state) {
                    WriteState.ACKED -> "اتحفظت على السحابة"
                    else -> err ?: "متحفظتش"
                }
                if (receipt.state == WriteState.ACKED) {
                    (state.repo as? FirestoreRepo)?.loadAll { ok, _ -> state.noteRead(ok); state.bumpRevision() }
                }
                state.bumpRevision()
            }
        }
    }
}

@Composable
internal fun PasswordCard(
    state: AppState,
    ctx: Context,
    email: String,
    say: (String) -> Unit,
    scope: kotlinx.coroutines.CoroutineScope
) {
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }

    SettingsCard {
        SectionTitle("كلمة السر")
        Field("كلمة السر الحالية", current, { current = it }, password = true)
        Field("الجديدة", next, { next = it }, password = true)
        Field("تأكيد الجديدة", confirm, { confirm = it }, password = true)
        note?.let { CardHint(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryBtn(if (busy) "بيغيّر…" else "تغيير كلمة السر", enabled = !busy) {
                // **نفس سياسة الشاشة الإجبارية** — كانت هنا ٦ حروف بس (مراجعة ١/١).
                val problem = SettingsStore.changeProblem(current, next, confirm)
                when {
                    problem != null -> note = problem
                    else -> {
                        busy = true
                        scope.launch {
                            val r = SettingsStore.changePassword(current, next)
                            busy = false
                            note = when (r) {
                                is SettingsStore.PasswordResult.Ok -> {
                                    current = ""; next = ""; confirm = ""
                                    "اتغيرت — هتدخل بيها المرة الجاية"
                                }
                                is SettingsStore.PasswordResult.Failed -> r.message
                            }
                        }
                    }
                }
            }
            GhostBtn("نسيت كلمة السر", enabled = !busy) {
                scope.launch {
                    val r = SettingsStore.sendResetLink(email)
                    note = when (r) {
                        is SettingsStore.PasswordResult.Ok -> "لو الإيميل مسجل، اللينك هيوصلك على البريد"
                        is SettingsStore.PasswordResult.Failed -> r.message
                    }
                    if (r is SettingsStore.PasswordResult.Ok) say("اتبعت اللينك على الإيميل")
                }
            }
        }
    }
}

@Composable
internal fun SecurityCard(state: AppState, ctx: Context, say: (String) -> Unit) {
    val p = LocalPalette.current
    val activity = ctx as? androidx.fragment.app.FragmentActivity
    val probe = activity?.let(::bioProbe)
    val faceEnabled = probe?.let {
        it.faceFeature && it.weak == BiometricManager.BIOMETRIC_SUCCESS
    } == true
    val faceReason = when {
        probe == null -> "مش قادرين نفحص القفل دلوقتي"
        !probe.faceFeature -> "مفيش كاميرا وش"
        probe.weak != BiometricManager.BIOMETRIC_SUCCESS ->
            "التليفون مش بيسمح للتطبيقات تستخدمه"
        else -> null
    }
    SideEffect {
        if (!faceEnabled && state.bioFace) state.bioFace = false
    }
    LaunchedEffect(probe) {
        probe?.let {
            Diag.record(Guards.LOCK, "فحص إتاحة البصمة", bioProbeText(it)[2])
        }
    }
    val ready = state.identity as? IdentityState.Ready

    SettingsCard {
        SectionTitle("الأمان")
        if (probe != null) {
            val probeLines = bioProbeText(probe)
            CardBody(probeLines[0])
            CardBody(probeLines[1])
            CardHint(probeLines[2])
        } else {
            CardHint("مش قادرين نفحص دعم البصمة على الجهاز دلوقتي.")
        }
        if (ready != null) {
            Line("مين داخل", ready.email.ifBlank { ready.uid })
            Line("معرّف الحساب", ready.uid)
        }
        // مفتاحين زي ما الدكتور طلب. والفرق بينهم مش شكلي، فالكارت بيقول الحقيقة:
        // الصباع لوحده بيتطلب strong فالوش بيتستبعد فعلاً؛ الوش لوحده بيتطلب weak،
        // والصباع بيتسجل في نفس الدرجة على معظم الأجهزة فالنظام هيعرضه برضه.
        Line("بصمة الصباع", if (state.bioFinger) "شغال" else "مقفول")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SegBtn("شغال", state.bioFinger) { state.bioFinger = true }
            SegBtn("مقفول", !state.bioFinger) { state.bioFinger = false }
        }
        Line("بصمة الوش", if (faceEnabled && state.bioFace) "شغال" else "مقفول")
        if (!faceEnabled) CardHint("الوش مش متاح: $faceReason")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SegBtn("شغال", faceEnabled && state.bioFace, enabled = faceEnabled) {
                state.bioFace = true
            }
            SegBtn("مقفول", !faceEnabled || !state.bioFace, enabled = faceEnabled) {
                state.bioFace = false
            }
        }
        CardHint(
            when (state.bioMode) {
                null -> "مفيش بصمة — الدخول بالباسورد بس."
                BioMode.FINGER_ONLY -> "هيطلب صباع بس. الوش مش هيفتح، لأننا بنطلب تحقق قوي والوش على معظم الأجهزة مش كده."
                BioMode.FACE_ONLY -> "هيفتح بالوش — وممكن يفتح بالصباع كمان، لأن الموبايل بيسجّل الاتنين في نفس الدرجة. مش قادرين نمنع الصباع لوحده."
                BioMode.BOTH -> "هيفتح باللي متسجل على الجهاز ده — صباع أو وش أو الاتنين."
            }
        )
        // القفل التلقائي: بيتقاس من وقت الخلفية، و«مفيش» هو الافتراضي — مفيش قفل
        // بيحصل من غير ما الدكتور يختاره.
        Line("القفل التلقائي",
            if (state.lockAfterMinutes <= 0) "مفيش"
            else "بعد ${Ar.minutes(state.lockAfterMinutes)} في الخلفية")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SegBtn("مفيش", state.lockAfterMinutes <= 0) { state.lockAfterMinutes = 0 }
            SegBtn("١", state.lockAfterMinutes == 1) { state.lockAfterMinutes = 1 }
            SegBtn("٥", state.lockAfterMinutes == 5) { state.lockAfterMinutes = 5 }
            SegBtn("١٥", state.lockAfterMinutes == 15) { state.lockAfterMinutes = 15 }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn("اقفل الآن") { state.lockNow() }
            GhostBtn("تسجيل الخروج") {
                state.signOut()
                say("خرجت — البيانات اللي على الجهاز اتمسحت من الجلسة")
            }
        }
    }
}

@Composable
internal fun UsersCard(state: AppState, ctx: Context, myUid: String, say: (String) -> Unit) {
    val p = LocalPalette.current
    var members by remember { mutableStateOf<List<SettingsStore.Member>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableStateOf(0) }
    // حضور كل حساب زي ما الصفحة بتكتبه: `clinics/main2/presence/{uid}` = {online, at}.
    // مستمع (شوف تحت)، من غير أي كتابة من التطبيق.
    var presence by remember { mutableStateOf<Map<String, Presence>>(emptyMap()) }
    var presenceError by remember { mutableStateOf<String?>(null) }
    // الساعة اللي النص بيعتمد عليها: «فاتح دلوقتي» بتبقى كذب لو ماحدش أعاد حسابها،
    // فبتتحرك كل ٢٠ ثانية — نفس `wirePresence.timer` في الصفحة.
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    var showAdd by remember { mutableStateOf(false) }
    var permsFor by remember { mutableStateOf<SettingsStore.Member?>(null) }
    var removeFor by remember { mutableStateOf<SettingsStore.Member?>(null) }
    var note by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(reload, Cloud.isReady()) {
        // الكارت ده للمدير بس (`if (isAdmin)` عند الرسم)، والقايمة نفسها محمية كمان
        // في `loadMembers` — أي باب جديد يفتح الاستعلام من غير ما يسأل بياخد رفض مفهوم
        // بدل PERMISSION_DENIED من السحابة.
        val admin = (state.identity as? IdentityState.Ready)?.role == Role.ADMIN
        SettingsStore.loadMembers(admin) { list, err ->
            members = list
            error = err
        }
    }

    // الحضور مستمع مش قراءة مرة واحدة: قراءة واحدة كانت بتخلي النقطة تحمر بعد
    // دقيقتين ونص وهي على الشاشة، لأن الخريطة نفسها ماكانتش بتتحدث مع النبضات.
    // بيتشال لما الشاشة تقفل، عشان مايفضلش مستمع شغال من غير قارئ.
    DisposableEffect(Cloud.isReady()) {
        val reg = SettingsStore.watchPresence { map, err ->
            presence = map
            presenceError = err
        }
        onDispose { reg?.remove() }
    }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(20_000)
            nowMs = System.currentTimeMillis()
        }
    }

    fun afterWrite(receipt: com.drbadr.myclinic.core.WriteReceipt, err: String?) {
        note = when (receipt.state) {
            WriteState.ACKED -> "اتحفظ"
            else -> err ?: "متحفظش — محفوظ على الجهاز وهيتعاد"
        }
        reload++
        state.bumpRevision()
    }

    val all = members
    val pending = all?.filter { !it.isAdmin && !it.active } ?: emptyList()

    SettingsCard {
        HeadRow("المستخدمين والصلاحيات") { GhostBtn("+ مساعد") { showAdd = true } }
        when {
            error != null -> CardBody("القراءة فشلت: $error")
            all == null -> CardHint("بنجيب المستخدمين…")
            all.isEmpty() -> CardHint("مفيش مستخدمين لسه.")
            else -> {
                all.forEach { m ->
                    RowDivider()
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                (m.name.ifBlank { m.email }).ifBlank { m.uid },
                                style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text)
                            )
                            CardHint(m.email.ifBlank { m.uid })
                            // تحت الاسم بس — قراره ٢٧/١٢: «علامه تبين فاتح او لا واخر
                            // ظهور ليه». نفس نقطة الصفحة: خضرا لو فاتح، حمرا لو لأ،
                            // وجنبها النص. المستند نفسه اللي الصفحة بتكتبه، مفيش حقل
                            // جديد ومفيش كتابة من التطبيق — فحضور اللي داخل من التطبيق
                            // لسه «مفتحش» لحد ما يتقرر تكلفة النبضة.
                            val info = presence[m.uid]
                            val live = PresenceText.isLive(info, nowMs)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(7.dp).clip(RoundedCornerShape(50))
                                        .background(if (live) p.ok else p.danger)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    PresenceText.label(info, nowMs),
                                    style = TextStyle(
                                        fontSize = TS.secondary,
                                        color = if (live) p.ok else p.muted
                                    )
                                )
                            }
                        }
                        Pill(if (m.isAdmin) "مدير" else "مساعد", if (m.isAdmin) p.primaryWeak else p.surface2, if (m.isAdmin) p.primaryDark else p.text)
                        if (!m.isAdmin && !m.active) {
                            Spacer(Modifier.padding(horizontal = 3.dp))
                            Pill("موقوف", p.dangerWeak, p.danger)
                        }
                    }
                    if (!m.isAdmin) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GhostBtn("الصلاحيات") { permsFor = m }
                            if (m.uid != myUid) {
                                GhostBtn(if (m.active) "إيقاف" else "تفعيل") {
                                    SettingsStore.setUserActive(m.uid, !m.active) { r, e -> afterWrite(r, e) }
                                }
                                GhostBtn("مسح") { removeFor = m }
                            }
                        }
                    }
                }
            }
        }
        note?.let { CardHint(it) }
        // فشل قراءة الحضور مايخفيش المستخدمين: بيقول الحقيقة في سطر واحد بدل ما
        // يسيب النقطة الحمرا تقول «مش فاتح» عن حد مش معروف حالته.
        if (presenceError != null && all?.isNotEmpty() == true) {
            CardHint("مش قادر أقرا حضور المستخدمين دلوقتي — الحالة اللي تحت مش معروفة.")
        }
        if (pending.isNotEmpty()) {
            CardHint("فيه ${pending.size} طلب انضمام مستني موافقتك فوق.")
        }
    }

    if (showAdd) GlassAlertDialog(
        onDismissRequest = { showAdd = false },
        title = { Text("إضافة مساعد") },
        text = {
            Text(
                "في الوضع السحابي، المساعد بيعمل حسابه بنفسه:\n\n" +
                    "1. ابعتهوله لينك التطبيق.\n" +
                    "2. يفتحه ويختار «مساعد جديد؟ اعمل حساب» ويكتب اسمه وإيميله وكلمة سر.\n" +
                    "3. هتلاقيه هنا تحت «طلبات انضمام» وتوافق عليه وتحدد صلاحياته."
            )
        },
        confirmButton = { TextButton(onClick = { showAdd = false }) { Text("تمام") } }
    )

    permsFor?.let { m ->
        var checked by remember(m.uid) {
            mutableStateOf(SettingsStore.PERMS.associate { it.first to (m.perms[it.first] == true) })
        }
        GlassAlertDialog(
            onDismissRequest = { permsFor = null },
            title = { Text("صلاحيات " + (m.name.ifBlank { m.email })) },
            text = {
                // **مفيش تمرير هنا** (كراش ٢٩/١٢ ٢٢:٥٠): `GlassDialog` بيلف جسم الحوار
                // في `verticalScroll` بنفسه (Glass.kt:453)، والتمرير التاني جوه الأول
                // بيرجّع `IllegalStateException: layout state is not idle before measure
                // starts` وبيقفل العملية. التمرير واحد، وبيكون بتاع الحوار.
                Column {
                    SettingsStore.PERMS.forEach { (key, label) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = checked[key] == true,
                                onCheckedChange = { on -> checked = checked + (key to on) }
                            )
                            Text(label, style = TextStyle(fontSize = TS.body))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    permsFor = null
                    SettingsStore.savePermissions(m.uid, checked) { r, e -> afterWrite(r, e) }
                }) { Text("حفظ الصلاحيات") }
            },
            dismissButton = { TextButton(onClick = { permsFor = null }) { Text("إلغاء") } }
        )
    }

    removeFor?.let { m ->
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { removeFor = null },
            title = { Text("مسح المستخدم") },
            text = { Text("تمسح ${m.name.ifBlank { m.email }} من العيادة؟ مش هيشوف بياناتها، ولو دخل تاني هيطلب انضمام من جديد.") },
            confirmButton = {
                TextButton(onClick = {
                    removeFor = null
                    SettingsStore.removeUser(m.uid) { ok, err ->
                        note = if (ok) "اتمسح" else (err ?: "ماتمسحش")
                        reload++
                        state.bumpRevision()
                    }
                }) { Text("مسح") }
            },
            dismissButton = { TextButton(onClick = { removeFor = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
/**
 * [canEdit] مش نفس [isAdmin || canPrices] اللي بتنادي عليها: صلاحية `prices` بتشوف
 * بس. القواعد مابتسمحش لغير المدير يكتب `/services`، فزرار «+ خدمة» والقفلة على
 * الصف كانوا بيعرضوا تعديل مستحيل — نجاح كاذب على شاشة أسعار.
 */
internal fun ServicesCard(
    state: AppState,
    ctx: Context,
    rev: Int,
    say: (String) -> Unit,
    canEdit: Boolean
) {
    val p = LocalPalette.current
    val services = remember(rev) { state.repo.services() }
    var edit by remember { mutableStateOf<Service?>(null) }
    var adding by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }

    SettingsCard {
        HeadRow("الخدمات والأسعار") { if (canEdit) GhostBtn("+ خدمة") { adding = true } }
        if (services.isEmpty()) {
            CardHint("مفيش خدمات لسه — دوس «+ خدمة».")
        } else {
            services.forEach { s ->
                RowDivider()
                Row(
                    Modifier.fillMaxWidth().clickable(enabled = canEdit) { edit = s },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        s.name,
                        style = TextStyle(fontSize = TS.body, color = p.text),
                        modifier = Modifier.weight(1f)
                    )
                    if (!s.active) {
                        Pill("متوقف", p.surface2, p.muted)
                        Spacer(Modifier.padding(horizontal = 3.dp))
                    }
                    Text(
                        Fmt.money(s.price),
                        style = TextStyle(fontSize = TS.body, fontWeight = WeightBold, color = p.text)
                    )
                }
            }
        }
        note?.let { CardHint(it) }
    }

    val target = edit
    if (adding || target != null) {
        // معرّف الخدمة الجديدة بيتولد مرة واحدة مع فتح الحوار، مش جوّه الضغطة.
        // قبل كده `saveService("")` كان بياخد `System.currentTimeMillis()` وقت الكتابة،
        // فضغطتين على «حفظ» قبل ما الحوار يتشال من الشجرة بيعملوا خدمتين بنفس الاسم،
        // والفرق بينهم ميلي ثانية في المعرّف. الخدمة مش عملية ليها «محاولة» زي الدفعة،
        // فمعرّف ثابت للحوار كفاية: نفس المعرّف = نفس المستند، والتانية بتكتب فوق الأولى.
        val newServiceId = remember(target) { "sv-" + System.currentTimeMillis() }
        var name by remember(target) { mutableStateOf(target?.name ?: "") }
        var price by remember(target) { mutableStateOf(target?.let { Fmt.money(it.price) } ?: "") }
        var active by remember(target) { mutableStateOf(target?.active ?: true) }
        GlassAlertDialog(
            onDismissRequest = { adding = false; edit = null },
            title = { Text(if (target == null) "خدمة جديدة" else "تعديل الخدمة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field("اسم الخدمة", name, { name = it })
                    Field("السعر", price, { price = it }, KeyboardType.Decimal)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = active, onCheckedChange = { active = it })
                        Text("شغالة", style = TextStyle(fontSize = TS.body))
                    }
                    CardHint("الخدمة «المتوقفة» بتفضل في تاريخ المرضى، وبتختفي من القوايم الجديدة.")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = com.drbadr.myclinic.core.Fmt.amount(price)
                    if (name.isBlank()) { note = "اكتب اسم الخدمة"; return@TextButton }
                    if (value == null) { note = "السعر مش رقم"; return@TextButton }
                    val id = target?.id ?: newServiceId
                    adding = false; edit = null
                    SettingsStore.saveService(id, name, value, active) { r, e ->
                        note = if (r.state == WriteState.ACKED) "اتحفظت" else (e ?: "متحفظتش")
                        state.bumpRevision()
                        (state.repo as? FirestoreRepo)?.loadAll { ok, _ -> state.noteRead(ok); state.bumpRevision() }
                    }
                }) { Text("حفظ") }
            },
            dismissButton = {
                Row {
                    if (target != null) TextButton(onClick = {
                        val id = target.id
                        edit = null
                        SettingsStore.deleteService(id) { ok, e ->
                            note = if (ok) "اتمسحت" else (e ?: "ماتمسحتش")
                            state.bumpRevision()
                            (state.repo as? FirestoreRepo)?.loadAll { ok, _ -> state.noteRead(ok); state.bumpRevision() }
                        }
                    }) { Text("مسح", color = p.danger) }
                    TextButton(onClick = { adding = false; edit = null }) { Text("إلغاء") }
                }
            }
        )
    }
}

/**
 * قايمة الأدوية — نفس قايمة الصفحة (`drugs` في السحابة).
 *
 * عشان الكارت يتقاس في اختبار (زي `StoreMoneyBlock`)، الدالة مش `private`.
 *
 * [rev] هو عدّاد الشاشة (`AppState.revision`) — مش عدّاد جوّا الكارت.
 *
 * العطل اللي ده بيقفله: القايمة مش observable، فالكارت بياخد نسخة وقت الرسم وخلاص.
 * قبل كده الكارت كان بيقرا مرة واحدة بعدّاده الخاص، وأي قراية جديدة من السحابة
 * (دوا اتضاف من الصفحة، أو تحميل خلص بعد ما الكارت اترسم) مكانتش توصل له أبداً:
 * الشاشة تفضل فاضية والقايمة في السحابة مليانة، والدكتور يفتكر إنها اتشالت.
 */
@Composable
fun MedicinesCard(state: AppState, rev: Int, say: (String) -> Unit) {
    val p = LocalPalette.current
    val store = RxStore.of(state)
    var edit by remember { mutableStateOf<Drug?>(null) }
    var adding by remember { mutableStateOf(false) }
    // الدوا اللي مستني تأكيد المسح. المسح نفسه مابيحصلش غير بعد «حذف».
    var askDelete by remember { mutableStateOf<Drug?>(null) }
    // تعديل من الكارت نفسه (إضافة/مسح) لازم يعيد القراية على طول قبل ما الشاشة تعيد الرسم.
    var localRev by remember { mutableStateOf(0) }
    // وهي بقت في السحابة (`drugs`) — نفس القايمة اللي في الروشتة، مش ليستة في الجلسة.
    val list = remember(rev, localRev) { store.medicines(state) }

    SettingsCard {
        HeadRow("قائمة الأدوية") { GhostBtn("+ دوا") { adding = true } }
        if (list.isEmpty()) {
            CardHint("ضيف الأدوية والجرعات اللي بتستخدمها كتير عشان تختارها بسرعة في الروشتة.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                list.forEach { m ->
                    val label = if (m.dose.isBlank()) m.name else m.name + " · " + m.dose
                    Text(
                        label,
                        style = TextStyle(fontSize = TS.secondary, color = p.primaryDark),
                        modifier = Modifier
                            .background(p.primaryWeak, RoundedCornerShape(20.dp))
                            .clickable { edit = m }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }

    val target = edit
    if (adding || target != null) {
        var name by remember(target) { mutableStateOf(target?.name ?: "") }
        var dose by remember(target) { mutableStateOf(target?.dose ?: "") }
        GlassAlertDialog(
            onDismissRequest = { adding = false; edit = null },
            title = { Text(if (target == null) "دوا جديد" else "تعديل الدوا") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field("اسم الدوا", name, { name = it })
                    Field("الجرعة", dose, { dose = it })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isBlank()) { say("اكتب اسم الدوا"); return@TextButton }
                    val r = if (target == null) store.addMedicine(state, name, dose)
                    else store.updateMedicine(state, target.copy(name = name.trim(), dose = dose.trim()))
                    say(
                        when (r.state) {
                            com.drbadr.myclinic.core.WriteState.ACKED -> "الدوا اتحفظ"
                            com.drbadr.myclinic.core.WriteState.QUEUED -> "الدوا اتحفظ على الجهاز. " +
                                com.drbadr.myclinic.core.queuedLabel(com.drbadr.myclinic.core.Outbox.lastFailureCode)
                            else -> "الدوا ماتحفظش — جرّب تاني"
                        }
                    )
                    adding = false; edit = null
                    localRev++
                    state.bumpRevision()
                }) { Text("حفظ") }
            },
            dismissButton = {
                Row {
                    if (target != null) TextButton(onClick = {
                        // المسح بيسأل الأول، زي الصفحة («تحذف الدواء ده من القائمة؟»).
                        // قبل كده الدوسة دي كانت بتمسح الدوا على طول — والقايمة دي نفسها
                        // اللي في الروشتة وعلى كل الأجهزة، فمسحة بالغلط بتوصل للكل.
                        askDelete = target
                        edit = null
                        adding = false
                    }) { Text("مسح", color = p.danger) }
                    TextButton(onClick = { adding = false; edit = null }) { Text("إلغاء") }
                }
            }
        )
    }

    askDelete?.let { d ->
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { askDelete = null },
            title = { Text("تحذف الدواء ده؟") },
            text = { Text("«${d.name}» هيتشال من قائمة الأدوية، ومش هيرجع تاني.") },
            confirmButton = {
                TextButton(onClick = {
                    val r = store.deleteMedicine(state, d.id)
                    say(
                        if (r.state == com.drbadr.myclinic.core.WriteState.FAILED) "الدوا ماتمسحش — جرّب تاني"
                        else "الدوا اتمسح"
                    )
                    askDelete = null
                    localRev++
                    state.bumpRevision()
                }) { Text("حذف", color = p.danger) }
            },
            dismissButton = { TextButton(onClick = { askDelete = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun DiagnosticsCard(state: AppState, ctx: Context, say: (String) -> Unit) {
    val p = LocalPalette.current
    val entries = remember(state.revision) { state.diag.all().take(8) }
    SettingsCard {
        HeadRow("سجل الأخطاء") {
            GhostBtn("افتح الكل") { state.open(Route.DiagnosticsScreen) }
        }
        if (entries.isEmpty()) {
            CardHint("مفيش أخطاء مسجلة — تمام.")
        } else {
            entries.forEach { e ->
                // نفس اللي «افتح الكل» بيعمله (DiagnosticsPage): البوابة بتتعرض باسمها
                // العربي مش بكودها. الكارت ده كان بيطبع `sync` و`lock` وسط كلام عربي
                // والسطر اللي تحته بيقول «المزامنة» — نفس السجل، لغتين.
                CardHint(
                    Fmt.dateTime(Instant.ofEpochMilli(e.at)) + " · " + Guards.label(e.guard) + " · " + e.cause +
                        " · " + e.action
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn("انسخ") {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("سجل الأخطاء", state.diag.export(state.repo.patients().map { it.name })))
                say("اتنسخ")
            }
        }
    }
}

@Composable
private fun DangerCard(state: AppState, ctx: Context, say: (String) -> Unit) {
    val p = LocalPalette.current
    var step by remember { mutableStateOf(0) }

    SettingsCard(border = p.danger) {
        SectionTitle("منطقة خطر")
        CardBody("مسح البيانات من الجهاز ده (المرضى، الحجوزات، الحسابات). البيانات على السحابة مش هتتمسح.")
        DangerBtn("مسح البيانات من الجهاز ده") { step = 1 }
    }

    if (step == 1) GlassAlertDialog(
        destructive = true,
        onDismissRequest = { step = 0 },
        title = { Text("مسح البيانات من الجهاز") },
        text = { Text("ده هيمسح بيانات العيادة من الجهاز ده بس. البيانات على السحابة مش هتتمسح. متأكد؟") },
        confirmButton = { TextButton(onClick = { step = 2 }) { Text("مسح") } },
        dismissButton = { TextButton(onClick = { step = 0 }) { Text("إلغاء") } }
    )

    if (step == 2) GlassAlertDialog(
        destructive = true,
        onDismissRequest = { step = 0 },
        title = { Text("آخر تأكيد") },
        text = { Text("مسح نهائي من الجهاز؟") },
        confirmButton = {
            TextButton(onClick = {
                step = 0
                val cleared = SettingsStore.clearLocal(ctx, state)
                say(
                    if (cleared) "اتمسح من الجهاز — السحابة زي ما هي"
                    else "كاش العيادة ممسحش — اقفل التطبيق وافتحه وجرّب تاني"
                )
            }) { Text("مسح", color = p.danger) }
        },
        dismissButton = { TextButton(onClick = { step = 0 }) { Text("إلغاء") } }
    )
}

/**
 * رمز QR للتحميل — طلب الدكتور ٣٠/١٢.
 *
 * الرمز بيتولّد من [DownloadLink.URL] جوه التطبيق (أوفلاين)، واللينك بيتفتح في
 * **المتصفح** مش جوه التطبيق: `ACTION_VIEW` بـ`CATEGORY_BROWSABLE`، فالتنزيل
 * بيشتغل زي أي لينك في المتصفح.
 */
@Composable
fun QrCard(ctx: Context, say: (String) -> Unit) {
    val p = LocalPalette.current
    // مرة واحدة لكل شاشة: التوليد حساب مش رسم.
    val matrix = remember { QrCode.encode(DownloadLink.URL) }

    fun openInBrowser() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DownloadLink.URL))
            .addCategory(Intent.CATEGORY_BROWSABLE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            ctx.startActivity(intent)
        } catch (e: Exception) {
            say("مفيش متصفح على الجهاز")
        }
    }

    SettingsCard {
        SectionTitle("نسخة التطبيق")
        CardBody(DownloadLink.CAPTION)
        Spacer(Modifier.height(8.dp))
        // خلفية بيضا والرمز أسود: الماسح بيقرا التباين ده، ومش بيتغيّر مع الوضع الليلي.
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(p.qrPaper)
                .padding(12.dp)
                .clickable { openInBrowser() },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(220.dp)) {
                val n = matrix.size
                val cell = size.minDimension / n
                drawRect(p.qrPaper, size = size)
                for (r in 0 until n) for (c in 0 until n) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = p.qrInk,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell + 0.5f, cell + 0.5f)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        CardBody("الإصدار " + BuildConfig.VERSION_NAME)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn("انسخ اللينك") {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("لينك التحميل", DownloadLink.URL))
                say("اتنسخ اللينك")
            }
            GhostBtn("افتح صفحة التحميل") { openInBrowser() }
        }
        Text(
            DownloadLink.URL,
            style = TextStyle(fontSize = TS.secondary, color = p.muted),
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
        )
    }
}

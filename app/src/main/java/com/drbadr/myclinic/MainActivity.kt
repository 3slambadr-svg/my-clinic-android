package com.drbadr.myclinic

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.fragment.app.FragmentActivity
import com.drbadr.myclinic.core.Cloud
import com.drbadr.myclinic.core.ClinicLiveService
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.DeviceRegistry
import com.drbadr.myclinic.core.EventFeed
import com.drbadr.myclinic.core.Foreground
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.NotificationCenter
import com.drbadr.myclinic.core.PresenceHeartbeat
import com.drbadr.myclinic.core.ReminderSchedule
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicApp
import com.drbadr.myclinic.ui.NotificationRoutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

/**
 * السقالة: الكود ده اتكتب قبل ما المواصفات تخلص، وهو **مش** المواصفات منفّذة.
 * الناقص فيه: حالات الكرسي (محجوز ← وصل ← في الكرسي ← خلص)، الـ8 طرق دفع،
 * التخزين المحلي أولاً، مفاتيح الصلاحيات العشرة، ومسار التنبيهات data-only.
 * المرجع الحقيقي هو SPEC.md، ولو حصل تعارض فالمواصفات هي الصح.
 */
class MainActivity : FragmentActivity() {

    private var appState: AppState? = null
    private val io = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var lastCatchUp = 0L

    override fun onResume() {
        super.onResume()
        Foreground.active = true
        startEventFeed()
        catchUpReminders()
        // نبضة الحضور: في المقدمة بس، وإيقاعها ٢.٥ دقيقة (نفس حد الظهور في
        // `PresenceBeat`). الهوية بتتقرا في كل نبضة لأنها ممكن تكون لسه بتتحل.
        PresenceHeartbeat.start(io) { appState?.identity as? IdentityState.Ready }
    }

    override fun onPause() {
        super.onPause()
        Foreground.active = false
        PresenceHeartbeat.stop()
        // المستمع بيفضل مربوط طول ما الخدمة الدايمة شغالة: الخدمة هي اللي بتحمي العملية
        // من القتل، وربطه من `onResume` وبس كان معناه إن الشريط يقول «العيادة شغالة»
        // ومفيش مستمع شغال — اللي الدكتور شافه. لو الخدمة مقفولة، المزامنة كل ربع ساعة
        // هي الغطاء زي الأول.
        if (!ClinicLiveService.enabled(this)) EventFeed.stop()
    }

    /**
     * **رحلة القياس** (٢/١): تنقّل بين تابات الشريط في الاتجاهين، وبيسجّل فريمات كل
     * نقلة لوحدها في اللوج بسطر `JANK|...`. بتشتغل بـ`-e tour true` في البناء التجريبي.
     */
    private fun startTour(state: AppState) {
        io.launch {
            kotlinx.coroutines.delay(5000)
            if (state.locked) {
                android.util.Log.i(JankProbe.TAG, "TOUR|skipped-locked")
                return@launch
            }
            val forward = listOf(
                com.drbadr.myclinic.ui.Route.Bookings,
                com.drbadr.myclinic.ui.Route.Patients,
                com.drbadr.myclinic.ui.Route.Reports,
                com.drbadr.myclinic.ui.Route.Settings,
                com.drbadr.myclinic.ui.Route.Home
            )
            val back = listOf(
                com.drbadr.myclinic.ui.Route.Settings,
                com.drbadr.myclinic.ui.Route.Reports,
                com.drbadr.myclinic.ui.Route.Patients,
                com.drbadr.myclinic.ui.Route.Bookings,
                com.drbadr.myclinic.ui.Route.Home
            )
            for (r in forward + back) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    JankProbe.begin("to-${r.id}")
                    state.open(r)
                }
                kotlinx.coroutines.delay(2500)
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { JankProbe.end() }
            }
            android.util.Log.i(JankProbe.TAG, "TOUR|done")
        }
    }

    /**
     * **الحارس بيتقفل هنا** (٢/١): علامة `route_pending` بتتكتب مع كل تنقلة، وكانت
     * بتتمسح بعد ٢.٥ ثانية من التنقلة نفسها. لو الشاشة علّقت (ANR) أطول من كده،
     * العلامة كانت تتمسح قبل ما التطبيق يقع، والحارس مايلاقيش حاجة. `onStop` مش
     * بيتنادى لو العملية اتقتلت أو علّقت — يعني العلامة تفضل، والفتحة الجاية من الرئيسية.
     */
    override fun onStop() {
        super.onStop()
        appState?.markRouteSettled()
    }

    /**
     * الإشعار اللي اتضغط بيوصل هنا مرة واحدة (singleTop + onNewIntent).
     * المسار بيتفتح على طول لو التطبيق مفتوح، وبيروح للقفل لو مقفول —
     * الضغط مابيعملش refresh ومابيلغيش حاجة شغالة (SPEC 12.8).
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openFromNotification(intent)
    }

    private fun openFromNotification(intent: Intent?) {
        val id = intent?.getStringExtra(NotificationCenter.EXTRA_ROUTE) ?: return
        intent.removeExtra(NotificationCenter.EXTRA_ROUTE)
        val target = NotificationRoutes.of(id) ?: return
        appState?.open(target)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // edge-to-edge على **كل** النسخ، مش على أندرويد 15 بس.
        //
        // من targetSdk 35 النظام بيفرضه على 35، وقبل كده لأ: يعني نفس الكود كان
        // بيدي هندسة مختلفة — `statusBarsPadding()` و`navigationBarsPadding()`
        // بيرجّعوا 0 على 29–34 وأرقام حقيقية على 35، فالهيدر بيطول وكل ليستة بتاخد
        // مسافة زيادة تحت على 35 بس. النداء ده بيوحّد السلوك، وبيخلي أرقام لينة
        // api34 توصف api35.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // القنوات قبل أي push (SPEC 12.7) — التطبيق كمان بيعملها في Application.onCreate،
        // والنداء هنا زيادة آمنة لو الإشعار وصل والنشاط لسه بيقوم.
        NotificationCenter.ensureChannels(applicationContext)

        // السحابة ب تتظبط بس لو فيه إعدادات (مش في الريبو) وده مش بناء تجريبي.
        if (!BuildConfig.DEMO_MODE) Cloud.init(applicationContext)

        // مفيش مستودع سحابي قبل الهوية: جلسة Firebase مش دليل عضوية، وحساب اتوقف
        // لسه جلسة جهازه شغالة. المستودع الحقيقي بيتعمل في `restoreSession`/`onSignedIn`
        // لما الهوية تطلع `Ready` بس — يعني بعد ما مستند العضوية يتقرا ويلاقيه مفعّل.
        // **قياس بس** (٢/١): في البناء التجريبي وحده، `-e demoSeed 100` بيزرع مرضى
        // و`-e skin glass` بيفتح بثيم معيّن — عشان القياس على المحاكي ما يحتاجش حساب
        // الدكتور. في البناء الحقيقي الاتنين بيتجاهلوا تمامًا.
        val demoSeed = if (BuildConfig.DEMO_MODE) intent.getIntExtra("demoSeed", 0) else 0
        val repo: ClinicRepo = DemoRepo(canBrowsePatients = true, seedPatients = demoSeed)

        // تسجيل الجهاز للتنبيهات + التنضيف عند الخروج. المراقب بيلقط الحالتين،
        // فالخروج من أي شاشة بينضّف التوكن والسجل.
        DeviceRegistry.install(applicationContext)

        // نسخة القراءة فقط: الكتابة بترمي من المستودع، والرمية دي متوقعة. بدل ما التطبيق
        // يقفل في إيده، بنقول له السبب ونكمّل. أي استثناء تاني بيمشي زي ما هو.
        // **كل كراش بيتسجّل في «سجل الأخطاء»** (٢/١): حدّ الأخطاء بيمسك اللي بيحصل
        // جوه الرسم، وده بيمسك اللي بيحصل في كوروتين أو ثريد تاني — الاتنين مطلوبين
        // عشان السبب يوصل من جهاز الدكتور مش من تخمين.
        val previousCrash = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            runCatching {
                com.drbadr.myclinic.core.Diag.record(
                    guard = com.drbadr.myclinic.core.Guards.CRASH,
                    cause = "${e.javaClass.simpleName}: ${e.message ?: ""} " +
                        "[الشاشة: ${runCatching { appState?.route?.id }.getOrNull() ?: "—"}] @ " +
                        e.stackTrace.take(12).joinToString(" ← ") {
                            "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}"
                        },
                    action = "التطبيق قفل — الأثر محفوظ"
                )
            }
            if (BuildConfig.READ_ONLY && e is com.drbadr.myclinic.core.ReadOnlyWriteRefused) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    android.widget.Toast.makeText(applicationContext, e.message ?: "نسخة قراءة فقط", android.widget.Toast.LENGTH_LONG).show()
                }
            }
            previousCrash?.uncaughtException(t, e)
        }

        // الباكب والمزامنة والتذكيرات مابيتجدولوش هنا: جلسة مسجّلة مش عضوية مفعّلة.
        // الجدولة بتحصل في `AppState` بعد ما الهوية تطلع `Ready` (وبتتشال عند الخروج).

        val state = AppState(demo = BuildConfig.DEMO_MODE, initialRepo = repo, appContext = applicationContext)
        appState = state
        if (BuildConfig.DEMO_MODE) {
            intent.getStringExtra("skin")?.let { state.skinId = it }
            // **قياس الفريمات** (٢/١): المراقب بيتسطّب في البناء التجريبي بس.
            JankProbe.attach(window)
            if (intent.getBooleanExtra("tour", false)) startTour(state)
        }

        // فتح التطبيق من إشعار: الشاشة المطلوبة تتحدد قبل الرسم.
        openFromNotification(intent)

        // شريط الحالة أسود في الوضعين مع أيقونات فاتحة، زي التطبيق القديم (Skin.statusBar).
        //
        // اتشال: مع edge-to-edge اللون ده بقى متجاهل على أندرويد 15، والثابت ده كان
        // بيثبّت الأيقونات فاتحة على شاشة نهارية فاتحة. الأيقونات بقت تتبع وضع
        // التطبيق في `SystemBarIcons` (ui/SystemBars.kt)، وبتتحدّث لما الوضع يتغيّر.

        setContent {
            LaunchedEffect(Unit) { state.start() }
            MyClinicApp(state)
        }
    }

    /**
     * المسار السريع: مستمع لحظي والتطبيق مفتوح بس. اختيار «مش في الخلفية» مقصود —
     * خدمة في المقدمة ممنوعة (SPEC 15.3)، ومستمع في الخلفية بيقتله أندرويد وبيستهلك
     * بطارية قبل ما يقتله.
     */
    private fun startEventFeed() {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        // الـActivity مابتبدأش قراية ولا مستمع: `AppState` هو اللي بيقرر، وبعد `Ready` بس.
        appState?.resumeEventFeed()
    }

    /**
     * اللي فات من تذكيرات النهاردة بيتقال أول ما التطبيق يتفتح (زي التطبيق القديم).
     * بيشتغل على المستودع المفتوح بالفعل، فمفيش قراية زيادة، ومرة كل نص ساعة بالكتير.
     */
    private fun catchUpReminders() {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        val state = appState ?: return
        val repo = state.repo
        if (repo !is FirestoreRepo) return
        // لسه مفيش بيانات متحمّلة: الحساب على أرقام فاضية كان هيبعت «0 متابعة»
        // ويسجّلها كمبعوتة، والتذكير الحقيقي مايجيش بعدها.
        if (!repo.isLoaded()) return
        val now = System.currentTimeMillis()
        if (now - lastCatchUp < 30L * 60L * 1000L) return
        lastCatchUp = now
        io.launch { ReminderSchedule.tickWith(applicationContext, repo, ZonedDateTime.now()) }
    }
}

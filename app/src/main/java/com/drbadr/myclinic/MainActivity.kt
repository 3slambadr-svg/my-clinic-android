package com.drbadr.myclinic

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.fragment.app.FragmentActivity
import com.drbadr.myclinic.core.AuthGate
import com.drbadr.myclinic.core.BackupSchedule
import com.drbadr.myclinic.core.Cloud
import com.drbadr.myclinic.core.CloudAuth
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.DeviceRegistry
import com.drbadr.myclinic.core.EventFeed
import com.drbadr.myclinic.core.Foreground
import com.drbadr.myclinic.core.NotificationCenter
import com.drbadr.myclinic.core.ReminderSchedule
import com.drbadr.myclinic.core.SyncSchedule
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
    }

    override fun onPause() {
        super.onPause()
        Foreground.active = false
        // التطبيق راح للخلفية: المستمع بيتشال، والمزامنة كل ربع ساعة هي اللي بتغطي.
        EventFeed.stop()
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
        super.onCreate(savedInstanceState)

        // القنوات قبل أي push (SPEC 12.7) — التطبيق كمان بيعملها في Application.onCreate،
        // والنداء هنا زيادة آمنة لو الإشعار وصل والنشاط لسه بيقوم.
        NotificationCenter.ensureChannels(applicationContext)

        // السحابة ب تتظبط بس لو فيه إعدادات (مش في الريبو) وده مش بناء تجريبي.
        val cloudOn = !BuildConfig.DEMO_MODE && Cloud.init(applicationContext)
        val signedIn = AuthGate.current() as? CloudAuth.SignedIn
        val repo: ClinicRepo =
            if (cloudOn && signedIn != null) FirestoreRepo(signedIn.uid) else DemoRepo()

        // أول تحميل: بيملا المرآة المحلية في الخلفية، والشاشات بتقرا منها.
        (repo as? FirestoreRepo)?.loadAll { _, _ -> }

        // تسجيل الجهاز للتنبيهات + التنضيف عند الخروج. المراقب بيلقط الحالتين،
        // فالخروج من أي شاشة بينضّف التوكن والسجل.
        DeviceRegistry.install(applicationContext)

        // نسخة القراءة فقط: الكتابة بترمي من المستودع، والرمية دي متوقعة. بدل ما التطبيق
        // يقفل في إيده، بنقول له السبب ونكمّل. أي استثناء تاني بيمشي زي ما هو.
        if (BuildConfig.READ_ONLY) {
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { t, e ->
                if (e is com.drbadr.myclinic.core.ReadOnlyWriteRefused) {
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        android.widget.Toast.makeText(applicationContext, e.message ?: "نسخة قراءة فقط", android.widget.Toast.LENGTH_LONG).show()
                    }
                } else previous?.uncaughtException(t, e)
            }
        }

        // النسخة الاحتياطية كل 12 ساعة — بتتظبط مرة واحدة، والجدولة بتفضل موجودة.
        BackupSchedule.ensure(applicationContext)

        // المزامنة في الخلفية: «التطبيق حي حتى وهو مقفول» معناها فحص دوري كل 15 دقيقة،
        // وده أقل فاصل بيسمح بيه أندرويد. بتتجدول بس لما يبقى فيه حساب مسجّل — مفيش حساب
        // يعني مفيش حاجة تتزامن، ومفيش قراءات على الفاضي. الخروج بيلغيها (AppState.signOut).
        if (cloudOn && signedIn != null) SyncSchedule.ensure(applicationContext)

        // التذكيرات اليومية (متابعات 12:00، ومستلزمات/مديونيات/تقرير 21:00).
        if (cloudOn && signedIn != null) ReminderSchedule.ensure(applicationContext)

        val state = AppState(demo = BuildConfig.DEMO_MODE, initialRepo = repo, appContext = applicationContext)
        appState = state

        // فتح التطبيق من إشعار: الشاشة المطلوبة تتحدد قبل الرسم.
        openFromNotification(intent)

        // شريط الحالة أسود في الوضعين مع أيقونات فاتحة، زي التطبيق القديم (Skin.statusBar).
        window.statusBarColor = android.graphics.Color.BLACK
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = false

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
        val signedIn = AuthGate.current() as? CloudAuth.SignedIn ?: return
        EventFeed.start(applicationContext, signedIn.uid)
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

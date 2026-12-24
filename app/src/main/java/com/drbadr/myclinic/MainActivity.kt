package com.drbadr.myclinic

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
import com.drbadr.myclinic.core.Foreground
import com.drbadr.myclinic.core.SyncSchedule
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicApp

/**
 * السقالة: الكود ده اتكتب قبل ما المواصفات تخلص، وهو **مش** المواصفات منفّذة.
 * الناقص فيه: حالات الكرسي (محجوز ← وصل ← في الكرسي ← خلص)، الـ8 طرق دفع،
 * التخزين المحلي أولاً، مفاتيح الصلاحيات العشرة، ومسار التنبيهات data-only.
 * المرجع الحقيقي هو SPEC.md، ولو حصل تعارض فالمواصفات هي الصح.
 */
class MainActivity : FragmentActivity() {

    override fun onResume() {
        super.onResume()
        Foreground.active = true
    }

    override fun onPause() {
        super.onPause()
        Foreground.active = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // السحابة ب تتظبط بس لو فيه إعدادات (مش في الريبو) وده مش بناء تجريبي.
        val cloudOn = !BuildConfig.DEMO_MODE && Cloud.init(applicationContext)
        val signedIn = AuthGate.current() as? CloudAuth.SignedIn
        val repo: ClinicRepo =
            if (cloudOn && signedIn != null) FirestoreRepo(signedIn.uid) else DemoRepo()

        // أول تحميل: بيملا المرآة المحلية في الخلفية، والشاشات بتقرا منها.
        (repo as? FirestoreRepo)?.loadAll { _, _ -> }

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

        val state = AppState(demo = BuildConfig.DEMO_MODE, initialRepo = repo, appContext = applicationContext)

        // شريط الحالة أسود في الوضعين مع أيقونات فاتحة، زي التطبيق القديم (Skin.statusBar).
        window.statusBarColor = android.graphics.Color.BLACK
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = false

        setContent {
            LaunchedEffect(Unit) { state.start() }
            MyClinicApp(state)
        }
    }
}

package com.drbadr.myclinic

import android.app.Application
import com.drbadr.myclinic.core.Diag
import com.drbadr.myclinic.core.InstantPoll
import com.drbadr.myclinic.core.WorkerPost
import com.drbadr.myclinic.core.NotificationCenter

/**
 * القنوات بتتعمل هنا قبل أي push (SPEC 12.7).
 *
 * لو القناة اتعملت وقت أول إشعار، أول إشعار ممكن ييجي والتطبيق مقفول ومفيش قناة —
 * وأندرويد 8+ بيرمي الإشعار ده في الأرض من غير ما يقول حد.
 */
class MyClinicApp : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationCenter.ensureChannels(this)
        // سجل الأخطاء بيطلع إشعار للمدير: من غير السياق ده كان بيسجل وبس، والعطل
        // بيوصل للدكتور زي ما الشبكة مقطوعة — مش زي ما التطبيق واقع.
        Diag.attach(this)
        // النبضة اللحظية لسكريبت تلجرام (core/InstantPoll.kt): محتاجة السياق عشان تعرف
        // فيه نت دلوقتي ولا لأ. من غير السطر ده كل نداء بيعدّي في صمت — والتنبيه بيرجع
        // يستنى مؤقت الدقيقة زي ما كان.
        InstantPoll.attach(this)
        // الوسيط اللحظي (/alert على الـWorker): نفس فكرة النبضة، بس بيرسل نص التنبيه
        // جاهز بدل ما يستنى السكريبت يعدّي.
        WorkerPost.attach(this)
    }
}

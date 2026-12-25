package com.drbadr.myclinic

import android.app.Application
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
    }
}

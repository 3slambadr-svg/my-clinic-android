package com.drbadr.myclinic.core

import android.content.Context
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * المسار السريع: مستمع لحظي على السحابة والتطبيق مفتوح.
 *
 * ليه ده مش FCM: مشروع العيادة على الخطة المجانية، وإرسال FCM محتاج Cloud Functions
 * على Blaze = بطاقة وفلوس، وهو رافض ده. المستمع بيقرا نفس قاعدة البيانات اللي
 * الصفحة بتكتب فيها، فالتنبيه بيوصل في حدود ثانية من غير أي سيرفر ومن غير أي حساب دفع.
 *
 * **بس والتطبيق مفتوح.** الاختيار ده مقصود:
 *  - خدمة في المقدمة ممنوعة في المواصفات (SPEC 15.3) — إشعار دايم في الشريط وبطارية.
 *  - مستمع في الخلفية أندرويد بيقتله، وقبل ما يقتله بياكل بطارية على قناة مفتوحة.
 *  - والتطبيق مقفول فيه المزامنة كل ربع ساعة ([SyncWorker])، فهي الغطاء.
 *
 * واللي بيمنع التكرار: أول لقطة من المستمع **مابتقولش حاجة** — بتتاخد كأساس.
 * والحدث بيتسجل في [EventLog]، فلو المزامنة شافته بعدين مش هتنبّه عليه تاني.
 *
 * التكلفة: أول لقطة ≤ 50 مستند لكل مجموعة (مستندات اتغيرت من آخر مزامنة)، وبعدها
 * قراية واحدة لكل حدث. فتح التطبيق عشر مرات في اليوم ≈ 1000 قراية، والسقف المجاني
 * 50,000 في اليوم.
 */
object EventFeed {

    private val WATCHED = listOf("bookings", "payments")
    private val registrations = mutableListOf<ListenerRegistration>()
    private var running = false

    fun start(ctx: Context, uid: String) {
        if (running) return
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        if (!Cloud.isReady() || uid.isBlank()) return
        running = true
        val app = ctx.applicationContext ?: ctx
        for (name in WATCHED) attach(app, uid, name)
    }

    fun stop() {
        for (r in registrations) r.remove()
        registrations.clear()
        running = false
    }

    private fun attach(ctx: Context, uid: String, collection: String) {
        // نفس علامة المزامنة: المستمع بيمشي من نفس النقطة، فمفيش حدث بيعدي مرتين.
        val since = SyncWorker.lastSync(ctx, uid, collection) ?: Instant.now().toString()
        var first = true
        val reg = Cloud.db().document(Cloud.CLINIC_PATH).collection(collection)
            .whereGreaterThan("updatedAt", since)
            .orderBy("updatedAt", Query.Direction.ASCENDING)
            .limit(50)
            .addSnapshotListener { snap, error ->
                if (error != null || snap == null) return@addSnapshotListener
                // أول لقطة = اللي موجود خلاص. مفيش إشعار عليها، وإلا كل فتحة تطبيق
                // كانت هتفجّر كل حجوزات النهاردة.
                if (first) {
                    first = false
                    return@addSnapshotListener
                }
                for (change in snap.documentChanges) {
                    // حجز جديد بس. تعديل مبلغ بعد كده مش حدث جديد (SPEC 12.1).
                    if (change.type != DocumentChange.Type.ADDED) continue
                    val doc = change.document
                    val key = EventLog.key(collection, doc)
                    if (EventLog.wasSeen(ctx, key)) continue
                    EventLog.markSeen(ctx, key)
                    CoroutineScope(Dispatchers.IO).launch { EventPoster.post(ctx, collection, doc) }
                }
            }
        registrations.add(reg)
    }
}

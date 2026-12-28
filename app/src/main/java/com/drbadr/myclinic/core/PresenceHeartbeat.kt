package com.drbadr.myclinic.core

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * نبضة الحضور: نفس مستند الصفحة بالحرف، `clinics/main2/presence/{uid}` =
 * `{uid, name, email, online, at}`، بنفس الاسم اللي `firebase-sync.js` بيكتبه عشان
 * الصفحة والتطبيق يتقروا من مكان واحد.
 *
 * الشروط اللي الدكتور حددها ٢٧/١٢، وكلها في [PresenceBeat.shouldBeat]:
 *   - الإيقاع ٢.٥ دقيقة، نفس حد الظهور.
 *   - التطبيق في المقدمة بس: [start] من `onResume` و[stop] من `onPause`،
 *     و`stop` بيكتب «مش فاتح» مرة واحدة.
 *   - مفيش كتابة لو مفيش تغيير: نبضة لسه حديثة مش بتتكتب تاني.
 *
 * التكلفة: ١٩٢ كتابة لكل حساب في ٨ ساعات (`PresenceBeat.writesPerDay(8)`).
 */
object PresenceHeartbeat {

    private var job: Job? = null
    private var lastAt = 0L
    private var lastOnline: Boolean? = null
    private var lastWho: IdentityState.Ready? = null

    /** الشاشة اللي هو عليها دلوقتي — بتتكتب في المستند مع كل نبضة. */
    @Volatile
    private var screen: String = ""

    /**
     * انتقال بين شاشة وشاشة: الحقل بيتغيّر، والنبضة الجاية بتكتبه على طول.
     *
     * من غير `lastAt = 0` كان المستند يفضل يقول الشاشة القديمة لحد النبضة الجاية
     * (٢.٥ دقيقة)، والدكتور يفتح شاشة المستخدمين ويلاقي المساعد في مكانه القديم.
     */
    fun screenChanged(name: String) {
        if (name.isBlank() || name == screen) return
        screen = name
        lastAt = 0L
    }

    /** التطبيق بقى في المقدمة: لوب بيسأل كل [PresenceBeat.TICK_MS] ويكتب لو لزم. */
    fun start(scope: CoroutineScope, who: () -> IdentityState.Ready?) {
        if (job?.isActive == true) return
        job = scope.launch {
            while (true) {
                beat(who(), online = true)
                delay(PresenceBeat.TICK_MS)
            }
        }
    }

    /** التطبيق راح للخلفية: نبضة «مش فاتح» مرة واحدة، واللوب بيقف. */
    fun stop() {
        job?.cancel()
        job = null
        beat(lastWho, online = false)
    }

    private fun beat(who: IdentityState.Ready?, online: Boolean) {
        if (who == null || !Cloud.isReady()) return
        val now = System.currentTimeMillis()
        if (!PresenceBeat.shouldBeat(lastAt, now, lastOnline, online)) return
        lastWho = who
        lastAt = now
        lastOnline = online
        try {
            Cloud.db().document(Cloud.CLINIC_PATH).collection("presence").document(who.uid)
                .set(
                    mapOf(
                        "uid" to who.uid,
                        "name" to who.name,
                        "email" to who.email,
                        "online" to online,
                        "screen" to screen,
                        "at" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
        } catch (e: Exception) {
            // الحضور مش بيانات عيادة: فشل الكتابة مايوقعش أي حاجة، وبنعيد المحاولة
            // في النبضة اللي بعدها.
            lastAt = 0L
        }
    }
}

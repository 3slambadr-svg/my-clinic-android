package com.drbadr.myclinic.core

import com.drbadr.myclinic.BuildConfig

/**
 * الشاشة اللي المساعد واقف عليها دلوقتي.
 *
 * الدكتور طلبها ٢٨/١٢ بنصه: «وكل شاشه المساعد يدخلها في التطبيق تعرفني بيها في اشعار كل
 * ما ينتقل» — يعني إشعار **عند كل انتقال**، فيه اسم المساعد واسم الشاشة الجديدة، مش
 * إشعار أول ما يفتح بس.
 *
 * الطريق: جهاز المساعد بيكتب سطر في [Audit] عند كل انتقال، وجهاز المدير بيقرا السجل
 * ([AuditFeed]) ويطلّع الإشعار. الكتابة على جهاز المساعد نفسه عشان لو النت فصل
 * والانتقال وصل متأخر، مايتكررش إشعار قديم لما يرجع.
 *
 * وكمان نبضة الحضور ([PresenceHeartbeat]): `screen` في مستند الحضور بيتحدّث على طول،
 * فالدكتور يشوف المساعد فين دلوقتي في شاشة المستخدمين، مش آخر مكان كان فيه.
 */
object ScreenBeat {

    /** آخر (جلسة، شاشة) اتقالوا — منع تكرار لما نفس الشاشة تترسم تاني. */
    private var lastSession = ""
    private var lastRoute = ""

    /**
     * [route] هوية الشاشة (`Route.toString()`)، و[screen] اسمها اللي بيتقال.
     *
     * الفرق بينهم مش تفصيل: ملفين مرضى مختلفين ليهم نفس الاسم «ملف المريض» وهوية
     * مختلفة، فالانتقال بينهم انتقال وياخد إشعار — لكن فتح القفل على نفس الشاشة
     * مابياخدش، لأن الهوية ما اتغيرتش.
     *
     * اللي **مش** انتقال: الحوارات والشيت اللي جوه نفس الشاشة (فورم الحجز، شيت
     * الإجراءات) والدرج — مالهاش `Route`، فمابتوصلهوش أصلاً. شاشة القفل كمان مش
     * انتقال.
     */
    fun enter(who: IdentityState.Ready, route: String, screen: String) {
        if (BuildConfig.DEMO_MODE || BuildConfig.READ_ONLY) return
        if (screen.isBlank() || route.isBlank()) return
        PresenceHeartbeat.screenChanged(screen)
        if (who.role != Role.ASSISTANT) return
        val session = Audit.sessionId()
        // نفس الشاشة في نفس الجلسة مش انتقال: القفل بيتفتح، الشاشة بتترسم تاني،
        // والدكتور مش محتاج إشعار إنه لسه مكانه.
        if (session == lastSession && route == lastRoute) return
        lastSession = session
        lastRoute = route
        Audit.write(Audit.KIND_SCREEN, who, screen = screen)
    }
}
